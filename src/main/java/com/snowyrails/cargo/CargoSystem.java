package com.snowyrails.cargo;

import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Aurora cargo: 2x2x2 HP 100. Bandit hits -8, zero HP = instant loss. */
public final class CargoSystem {

    private CargoSystem() {}

    public static void hitCargo(ServerLevel level, TrainSavedData data) {
        if (data.cargoHp <= 0) {
            return;
        }
        data.cargoHp = Math.max(0, data.cargoHp - (float) (double) com.snowyrails.config.SnowyRailsConfig.SERVER.cargoHitDamage.get());
        // visual feedback: the core pulse reacts through the block entity
        level.playSound(null, BlockPos.containing(data.exactTrainX + 17.5D, 67, 0.5D),
                net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_BREAK, net.minecraft.sounds.SoundSource.BLOCKS,
                0.8F, 0.7F);
        if (data.cargoHp <= 0 && !data.lossQueued) {
            data.lossQueued = true;
        }
        data.setDirty();
    }

    /** Kept for API compatibility: the cargo has no blockstate HP, only the shared pool. */
    public static void refreshCargoBlock(ServerLevel level, TrainSavedData data) {
    }

    public static boolean isCargoPos(BlockPos pos) {
        for (var part : TrainLayout.CARGO_PARTS) {
            if (Math.abs(pos.getX() - part.x) < 0.6D
                    && Math.abs(pos.getY() - (com.snowyrails.world.WorldGenMath.FLOOR_Y + part.y)) < 0.6D
                    && Math.abs(pos.getZ() - part.z) < 0.6D) {
                return true;
            }
        }
        return false;
    }

    /** Parked cargo: nothing to refresh (shared HP pool only). */
    public static void refreshParked(ServerLevel level, TrainSavedData data) {
    }
}
