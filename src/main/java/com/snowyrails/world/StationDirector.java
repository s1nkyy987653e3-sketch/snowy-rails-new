package com.snowyrails.world;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.entity.BanditEntity;
import com.snowyrails.entity.SurvivorEntity;
import com.snowyrails.entity.YetiEntity;
import com.snowyrails.item.ClothItem;
import com.snowyrails.registry.ModBlocks;
import com.snowyrails.registry.ModEntities;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.Set;

/**
 * Sector director: bandit waves (loot by planned level, difficulty by effective
 * level), Yeti, depot survivors, final cutscene trigger, boss bar feed.
 * Stations 2 and 3 are gated by clothing through data.effectiveLevel().
 */
public final class StationDirector {

    private static final Set<Integer> LOOT_ASSIGNED = new HashSet<>();
    private static final Set<Integer> WAVES_SPAWNED = new HashSet<>();
    private static boolean yetiSpawned;
    private static boolean depotSpawned;

    private StationDirector() {}

    public static void tick(ServerLevel level, TrainSavedData data) {
        if ("final".equals(data.activeCutscene)) {
            return;
        }
        long seed = WorldGenContext.worldSeed();
        int sectors = data.stationPlan == null ? 0 : data.stationPlan.length;
        for (ServerPlayer player : level.players()) {
            for (int i = 0; i < sectors; i++) {
                handleSector(level, data, player, i, seed);
            }
        }

        // final cutscene: the train rolls through the depot gate
        if (!data.finalQueued && !data.depotReached && data.trainAssembled) {
            long gateX = WorldGenMath.stationX(seed, sectors - 1, data.runSeedOffset);
            if (data.exactTrainX + TrainLayout.LEN >= gateX) {
                data.finalQueued = true;
                data.setDirty();
            }
        }

        // boss bar feed every 10 ticks
        if (level.getGameTime() % 10 == 0) {
            YetiEntity yeti = findYeti(level);
            boolean visible = yeti != null;
            float progress = visible ? yeti.getHealth() / yeti.getMaxHealth() : 0.0F;
            for (ServerPlayer player : level.players()) {
                com.snowyrails.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), 
                        new com.snowyrails.network.Packets.BossBarPacket(visible, progress,
                                "\u041b\u0415\u0414\u042f\u041d\u041e\u0419 \u0413\u0418\u0413\u0410\u041d\u0422"));
            }
        }
    }

    private static void handleSector(ServerLevel level, TrainSavedData data, ServerPlayer player,
                                     int sector, long seed) {
        int planned = data.stationPlan[sector];
        int effective = data.effectiveLevel(sector);
        int sx = WorldGenMath.stationX(seed, sector, data.runSeedOffset);

        if (planned == 5) {
            handleDepot(level, data, player, sx);
            return;
        }
        if (planned == 4) {
            handleYeti(level, data, player, sx);
            return;
        }

        int banditRange = SnowyRailsConfig.SERVER.banditSpawnDistance.get();
        if (Math.abs(player.getX() - sx) > banditRange) {
            return;
        }
        int cz = WorldGenMath.stationZ(seed, sector, effective, data.runSeedOffset);

        if (LOOT_ASSIGNED.add(sector)) {
            assignLoot(level, sx, cz, planned, data, sector);
        }
        if (WAVES_SPAWNED.add(sector)) {
            spawnWave(level, data, sx, cz, effective);
        }
    }

    private static void assignLoot(ServerLevel level, int sx, int cz, int plannedLevel,
                                   TrainSavedData data, int sector) {
        int radius = plannedLevel == 1 ? 24 : 40;
        Set<BlockPos> containers = new HashSet<>();
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(sx - radius, 62, cz - 48),
                new BlockPos(sx + radius, 84, cz + 48))) {
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof ChestBlock
                    || state.is(net.minecraft.world.level.BarrelBlock.class)) {
                containers.add(pos.immutable());
            }
        }
        if (containers.isEmpty()) {
            return;
        }
        ResourceLocation table;
        if (sector == 0) {
            table = new ResourceLocation("snowyrails", "chests/station_t1");
        } else if (sector == 2) {
            table = new ResourceLocation("snowyrails", "chests/station_t2");
        } else if (sector == 6) {
            table = new ResourceLocation("snowyrails", "chests/station_t3");
        } else if (plannedLevel >= 3) {
            table = new ResourceLocation("snowyrails", "chests/station_t3");
        } else if (plannedLevel == 2) {
            table = new ResourceLocation("snowyrails", "chests/station_t2");
        } else {
            table = new ResourceLocation("snowyrails", "chests/station_t1");
        }
        RandomSource random = RandomSource.create(WorldGenContext.worldSeed() ^ sx * 31L);
        for (BlockPos pos : containers) {
            if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest) {
                chest.setLootTable(table, random.nextLong());
            }
        }
    }

    private static void spawnWave(ServerLevel level, TrainSavedData data, int sx, int cz, int effective) {
        var cfg = SnowyRailsConfig.SERVER;
        RandomSource random = RandomSource.create(WorldGenContext.worldSeed() ^ sx * 17L ^ data.runSeedOffset);
        int countMin;
        int countMax;
        if (effective >= 3) {
            countMin = cfg.l3CountMin.get();
            countMax = cfg.l3CountMax.get();
        } else if (effective == 2) {
            countMin = cfg.l2CountMin.get();
            countMax = cfg.l2CountMax.get();
        } else {
            countMin = cfg.l1CountMin.get();
            countMax = cfg.l1CountMax.get();
        }
        int count = countMin + random.nextInt(Math.max(1, countMax - countMin + 1));
        int vandals = 0;
        if (effective >= 2) {
            vandals = cfg.vandalMin.get()
                    + random.nextInt(Math.max(1, cfg.vandalMax.get() - cfg.vandalMin.get() + 1));
            vandals = Math.min(vandals, count);
        }
        int ranged = effective == 2 ? Math.min(cfg.l2Ranged.get(), count) : 0;

        int spawnDistance = cfg.banditSpawnDistance.get();
        int offset = spawnDistance / 2;
        for (int i = 0; i < count; i++) {
            BanditEntity bandit = ModEntities.BANDIT.get().create(level);
            if (bandit == null) {
                continue;
            }
            bandit.setStationLevel(effective);
            bandit.setVandal(i < vandals);
            bandit.setRanged(i < ranged);
            double bx = sx - offset + (i * 7) - count * 3;
            double bz = cz + (i % 2 == 0 ? 1 : -1) * (4 + i * 2);
            bandit.setPos(bx, 64.0D, bz);
            bandit.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(bx, 64, bz)),
                    MobSpawnType.EVENT, null, null);
            level.addFreshEntity(bandit);
        }
    }

    private static void handleYeti(ServerLevel level, TrainSavedData data, ServerPlayer player, int sx) {
        if (data.yetiDead || yetiSpawned) {
            return;
        }
        if (Math.abs(player.getX() - sx) > 80) {
            return;
        }
        yetiSpawned = true;
        YetiEntity yeti = ModEntities.YETI.get().create(level);
        if (yeti != null) {
            yeti.setPos(sx, 64.0D, 0.0D);
            yeti.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(sx, 64, 0)),
                    MobSpawnType.EVENT, null, null);
            level.addFreshEntity(yeti);
        }
    }

    private static void handleDepot(ServerLevel level, TrainSavedData data, ServerPlayer player, int sx) {
        if (depotSpawned) {
            return;
        }
        if (Math.abs(player.getX() - sx) > 100) {
            return;
        }
        depotSpawned = true;
        for (int i = 0; i < 4; i++) {
            SurvivorEntity survivor = ModEntities.SURVIVOR.get().create(level);
            if (survivor != null) {
                double px = sx + 20 + i * 6;
                double pz = (i % 2 == 0 ? 1 : -1) * (3 + i);
                survivor.setPos(px, 64.0D, pz);
                survivor.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(px, 64, pz)),
                        MobSpawnType.EVENT, null, null);
                level.addFreshEntity(survivor);
            }
        }
    }

    private static YetiEntity findYeti(ServerLevel level) {
        for (YetiEntity yeti : level.getEntitiesOfClass(YetiEntity.class,
                new AABB(-100000, 40, -200, 100000, 120, 200), e -> e.isAlive())) {
            return yeti;
        }
        return null;
    }

    /** Reset the director's per-run state (called by ResetManager). */
    public static void reset() {
        LOOT_ASSIGNED.clear();
        WAVES_SPAWNED.clear();
        yetiSpawned = false;
        depotSpawned = false;
    }
}
