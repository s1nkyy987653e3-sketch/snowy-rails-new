package com.snowyrails.world;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainAssembler;
import com.snowyrails.train.TrainLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Run reset on death/respawn: disassemble, clear the corridor
 * (z +/-corridorHalfWidth, y >= 64), restore rails/embankment, re-place lobby,
 * train and stations for the new seed offset, then runSeedOffset++ and progress reset.
 */
public final class ResetManager {

    private ResetManager() {}

    public static void onRespawn(ServerLevel level, ServerPlayer player) {
        TrainSavedData data = TrainSavedData.get(level);
        if (!data.resetPending) {
            return;
        }
        data.resetPending = false;
        reset(level, data);
        level.playSound(null, player.blockPosition(),
                SoundEvents.NOTE_BLOCK_CHIME.value(),
                SoundSource.MASTER, 1.0F, 0.6F);
    }

    public static void reset(ServerLevel level, TrainSavedData data) {
        long seed = WorldGenContext.worldSeed();

        // 1. stop and disassemble the train wherever it is
        data.engineRunning = false;
        data.engineEverRun = false;
        data.hiddenDeathTicks = 0;
        data.engineHoldTicks = 0;
        data.throttle = 0.0F;
        data.brake = 0.0F;
        data.velocityBps = 0.0F;
        if (data.trainAssembled) {
            TrainAssembler.disassemble(level, data, true);
        }

        // 2. clear the corridor: y >= 64, z within +/- corridorHalfWidth
        int half = SnowyRailsConfig.SERVER.corridorHalfWidth.get();
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-1_000_000, 64, -half),
                new BlockPos(1_000_000, 255, half))) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir()) {
                level.setBlock(pos.immutable(), Blocks.AIR.defaultBlockState(), 2);
            }
        }

        // 3. restore plain, embankment, rails and sleepers (mirrors worldgen)
        int end = (int) Math.max(10_000, data.lastMaxDistanceX + 128);
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState rail = Blocks.RAIL.defaultBlockState();
        BlockState sleeper = Blocks.OAK_PLANKS.defaultBlockState();
        for (int dx = 0; dx <= end; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean track = WorldGenMath.onTrack(dz);
                level.setBlock(new BlockPos(dx, WorldGenMath.PLAIN_Y, dz),
                        track ? gravel : snow, 2);
                if (track) {
                    level.setBlock(new BlockPos(dx, WorldGenMath.EMBANK_TOP_Y, dz), gravel, 2);
                }
            }
            level.setBlock(new BlockPos(dx, WorldGenMath.RAIL_Y, -1), rail, 2);
            level.setBlock(new BlockPos(dx, WorldGenMath.RAIL_Y, 1), rail, 2);
            if (Math.floorMod(dx, 2) == 0) {
                level.setBlock(new BlockPos(dx, WorldGenMath.RAIL_Y, 0), sleeper, 2);
            } else {
                level.setBlock(new BlockPos(dx, WorldGenMath.RAIL_Y, 0), Blocks.AIR.defaultBlockState(), 2);
            }
        }

        // 4. re-place the start lobby
        for (int wx = StationBuilder.LOBBY_MIN_X; wx <= StationBuilder.LOBBY_MAX_X; wx++) {
            for (int wz = StationBuilder.LOBBY_MIN_Z; wz <= StationBuilder.LOBBY_MAX_Z; wz++) {
                for (int wy = 63; wy <= 72; wy++) {
                    BlockState st = StationBuilder.lobbyAt(wx, wy, wz);
                    if (st != null && !st.isAir()) {
                        level.setBlock(new BlockPos(wx, wy, wz), st, 2);
                    }
                }
            }
        }

        // 5. re-place the parked train
        for (TrainLayout.Placed placed : TrainLayout.blocks()) {
            BlockPos pos = new BlockPos(placed.dx(), WorldGenMath.FLOOR_Y + placed.dy(), placed.dz());
            level.setBlock(pos, placed.state(), 2);
        }

        // 6. re-place stations at the NEW seed positions (before runSeedOffset++)
        int sectors = data.stationPlan == null ? 0 : data.stationPlan.length;
        for (int i = 0; i < sectors; i++) {
            int planned = data.stationPlan[i];
            int sx = WorldGenMath.stationX(seed, i, data.runSeedOffset);
            long variant = WorldGenMath.sectorSeed(seed, i, data.runSeedOffset);
            if (planned == 5) {
                rebuild(level, sx, 0, planned, variant,
                        -1, StationBuilder.DEPOT_LEN, -StationBuilder.DEPOT_HALF_Z,
                        StationBuilder.DEPOT_HALF_Z, 64, StationBuilder.DEPOT_ROOF_Y);
            } else if (planned == 4) {
                rebuild(level, sx, 0, planned, variant, -45, 45, -26, 26, 64, 84);
            } else {
                int cz = WorldGenMath.stationZ(seed, i, planned, data.runSeedOffset);
                if (planned == 1) {
                    rebuild(level, sx, cz, planned, variant, -5, 5, -4, 4, 64, 67);
                } else if (planned == 2) {
                    rebuild(level, sx, cz, planned, variant, -8, 8, -6, 6, 64, 78);
                } else {
                    rebuild(level, sx, cz, planned, variant, -45, 45, -26, 26, 64, 78);
                }
            }
        }

        // 7. progress reset + new seed offset
        data.resetProgress();
        data.runSeedOffset++;
        data.exactTrainX = WorldGenMath.START_X;
        data.lastMaxDistanceX = WorldGenMath.START_X;
        data.stopHoldTicks = 0;
        data.panelHitCounter = 0;
        data.enginePanel = 0;
        data.setDirty();
        StationDirector.reset();

        for (ServerPlayer player : level.players()) {
            com.snowyrails.network.Packets.sendTrainState(player, data);
            com.snowyrails.network.Packets.sendEngineState(player, data);
            com.snowyrails.network.Packets.sendBlocks(player, data);
        }
    }

    private static void rebuild(ServerLevel level, int sx, int cz, int planned, long variant,
                                int fromX, int toX, int fromZ, int toZ, int fromY, int toY) {
        long s = variant;
        for (int wx = sx + fromX; wx <= sx + toX; wx++) {
            for (int wz = cz + fromZ; wz <= cz + toZ; wz++) {
                for (int wy = fromY; wy <= toY; wy++) {
                    BlockState st = switch (planned) {
                        case 1 -> StationBuilder.hutAt(sx, cz, wx, wy, wz);
                        case 2 -> StationBuilder.khAt(sx, cz, s, wx, wy, wz);
                        case 3 -> StationBuilder.cityAt(sx, cz, s, wx, wy, wz);
                        case 4 -> StationBuilder.yetiYardAt(sx, s, wx, wy, wz);
                        default -> StationBuilder.depotAt(sx, wx, wy, wz);
                    };
                    BlockPos pos = new BlockPos(wx, wy, wz);
                    if (st == null) {
                        continue;
                    }
                    if (st.isAir()) {
                        if (level.getBlockState(pos).canOcclude()) {
                            level.setBlock(pos, st, 2);
                        }
                    } else {
                        level.setBlock(pos, st, 2);
                    }
                }
            }
        }
    }
}
