package com.snowyrails.train;

import com.snowyrails.block.SofaBlock;
import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Parked <-> contraption conversion.
 * assemble(): snapshot every block, spawn the entity, re-seat players and the cat, clear the world.
 * disassemble(): wait stopHoldTicks at zero speed, snap X, preload chunks, restore blocks quietly.
 */
public final class TrainAssembler {

    private TrainAssembler() {}

    public static AABB trainBox(TrainSavedData data) {
        double x0 = data.exactTrainX;
        return new AABB(x0, WorldGenMathY.FLOOR_Y, -1.0D,
                x0 + TrainLayout.LEN, WorldGenMathY.FLOOR_Y + TrainLayout.HEIGHT, 2.0D);
    }

    private static final class WorldGenMathY {
        static final int FLOOR_Y = com.snowyrails.world.WorldGenMath.FLOOR_Y;
    }

    // ---------------------------------------------------------------- assemble

    public static TrainContraptionEntity assemble(ServerLevel level, TrainSavedData data) {
        if (data.trainAssembled) {
            return findEntity(level, data);
        }
        data.trainOrigin = new BlockPos((int) Math.round(data.exactTrainX),
                com.snowyrails.world.WorldGenMath.FLOOR_Y, 0);
        BlockPos origin = data.trainOrigin;

        ListTag blocks = new ListTag();
        for (int dx = 0; dx < TrainLayout.LEN; dx++) {
            for (int dy = 0; dy < TrainLayout.HEIGHT; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    CompoundTag entry = new CompoundTag();
                    entry.putInt("dx", dx);
                    entry.putInt("dy", dy);
                    entry.putInt("dz", dz);
                    entry.put("state", NbtUtils.writeBlockState(state));
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be != null) {
                        CompoundTag beTag = be.saveWithFullMetadata();
                        beTag.remove("x");
                        beTag.remove("y");
                        beTag.remove("z");
                        entry.put("be", beTag);
                    }
                    blocks.add(entry);

                    Clearable.tryClear(be);
                    level.removeBlockEntity(pos);
                    level.removeBlock(pos, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
        data.savedTrainBlocks = blocks;

        TrainContraptionEntity train = new TrainContraptionEntity(level, data);
        train.setPos(data.exactTrainX, origin.getY(), origin.getZ());
        level.addFreshEntity(train);
        data.entityUUID = train.getUUID();

        // Re-seat sitting players and the black cat before the blocks vanish.
        for (ServerPlayer player : level.players()) {
            if (SofaBlock.isSitting(player)) {
                Vec3 seat = seatWorld(data, player);
                player.setPos(seat.x, seat.y, seat.z);
                player.startRiding(train, true);
            }
        }
        for (Entity entity : level.getEntitiesOfClass(Entity.class, trainBox(data))) {
            if (entity instanceof com.snowyrails.entity.BlackCatEntity cat) {
                Vec3 catPos = catWorld(data);
                cat.setPos(catPos.x, catPos.y, catPos.z);
                cat.startRiding(train, true);
                cat.setSleeping(true);
            }
        }

        data.trainAssembled = true;
        data.stopHoldTicks = 0;
        data.setDirty();
        return train;
    }

    // ---------------------------------------------------------------- disassemble

    public static boolean canDisassemble(ServerLevel level, TrainSavedData data) {
        return data.trainAssembled && Math.abs(data.velocityBps) < 0.001F && data.stopHoldTicks >= SnowyRailsConfig.SERVER.stopHoldTicks.get();
    }

    public static void disassemble(ServerLevel level, TrainSavedData data, boolean instant) {
        if (!data.trainAssembled) {
            return;
        }
        if (!instant && !canDisassemble(level, data)) {
            return;
        }
        // snap X to the grid
        data.exactTrainX = Math.round(data.exactTrainX);
        BlockPos origin = new BlockPos((int) data.exactTrainX,
                com.snowyrails.world.WorldGenMath.FLOOR_Y, 0);
        data.trainOrigin = origin;

        // Preload every chunk under the footprint
        int x0 = origin.getX() - 1;
        int x1 = origin.getX() + TrainLayout.LEN + 1;
        int z0 = -2;
        int z1 = 2;
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                level.getChunk(cx, cz);
            }
        }

        // Return riders first
        TrainContraptionEntity train = findEntity(level, data);
        if (train != null) {
            for (Entity passenger : List.copyOf(train.getPassengers())) {
                passenger.stopRiding();
                if (passenger instanceof ServerPlayer player) {
                    Vec3 seat = seatWorld(data, player);
                    player.setPos(seat.x, seat.y, seat.z);
                } else if (passenger instanceof com.snowyrails.entity.BlackCatEntity cat) {
                    Vec3 catPos = catWorld(data);
                    cat.setPos(catPos.x, catPos.y, catPos.z);
                    cat.setSleeping(true);
                }
            }
            train.discard();
        }

        // Restore blocks quietly
        for (int i = 0; i < data.savedTrainBlocks.size(); i++) {
            CompoundTag entry = data.savedTrainBlocks.getCompound(i);
            int dx = entry.getInt("dx");
            int dy = entry.getInt("dy");
            int dz = entry.getInt("dz");
            BlockState state = NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(),
                    entry.getCompound("state"));
            if (state.isAir()) {
                continue;
            }
            BlockPos pos = origin.offset(dx, dy, dz);
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            if (entry.contains("be", Tag.TAG_COMPOUND)) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be != null) {
                    be.load(entry.getCompound("be"));
                    be.setChanged();
                }
            }
        }

        // Stand everyone on the floor
        for (ServerPlayer player : level.players()) {
            if (trainBox(data).inflate(1.0D).contains(player.position())) {
                double relX = player.getX() - origin.getX();
                player.setPos(origin.getX() + relX, origin.getY() + TrainLayout.STAND_FLOOR_OFFSET, player.getZ());
                player.resetFallDistance();
                player.setOnGround(true);
            }
        }

        data.trainAssembled = false;
        data.entityUUID = null;
        data.stopHoldTicks = 0;
        data.velocityBps = 0.0F;
        data.setDirty();
    }

    // ---------------------------------------------------------------- helpers

    public static TrainContraptionEntity findEntity(ServerLevel level, TrainSavedData data) {
        AABB box = trainBox(data).inflate(12.0D);
        for (TrainContraptionEntity entity : level.getEntitiesOfClass(TrainContraptionEntity.class, box)) {
            if (data.entityUUID == null || entity.getUUID().equals(data.entityUUID)) {
                return entity;
            }
        }
        return null;
    }

    public static Vec3 seatWorld(TrainSavedData data, Player player) {
        net.minecraft.nbt.CompoundTag tag = player.getPersistentData();
        if (tag.contains("snowyrails_sit", Tag.TAG_COMPOUND)) {
            net.minecraft.nbt.CompoundTag sit = tag.getCompound("snowyrails_sit");
            return new Vec3(sit.getDouble("x"), sit.getDouble("y"), sit.getDouble("z"));
        }
        Vec3 local = SofaBlock.seatLocal();
        return new Vec3(data.exactTrainX + local.x,
                com.snowyrails.world.WorldGenMath.FLOOR_Y + local.y,
                local.z);
    }

    public static Vec3 catWorld(TrainSavedData data) {
        Vec3 local = TrainLayout.CAT_LOCAL;
        return new Vec3(data.exactTrainX + local.x,
                com.snowyrails.world.WorldGenMath.FLOOR_Y + local.y,
                local.z);
    }

    /** Local offset of a passenger relative to the train origin, captured on first ride. */
    public static Vec3 captureLocalOffset(Entity rider, double baseX, double baseY, double baseZ) {
        return new Vec3(rider.getX() - baseX, rider.getY() - baseY, rider.getZ() - baseZ);
    }

    public static List<UUID> passengersOf(TrainContraptionEntity train) {
        List<UUID> list = new ArrayList<>();
        for (Entity e : train.getPassengers()) {
            list.add(e.getUUID());
        }
        return list;
    }
}
