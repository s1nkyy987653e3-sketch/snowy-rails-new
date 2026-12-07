package com.snowyrails.block;

import com.snowyrails.blockentity.AuroraCargoBlockEntity;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * HEART OF AURORA - the 2x2x2 thermocore container bolted into car 2.
 * Unbreakable by players, cannot be removed; bandits and vandals damage its shared HP pool.
 */
public class AuroraCargoBlock extends Block implements EntityBlock {

    public AuroraCargoBlock(Properties props) {
        super(props);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // The cargo may never be removed by hand.
        if (level instanceof ServerLevel) {
            player.sendSystemMessage(Component.translatable("msg.snowyrails.cargo_locked"), true);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return -1.0F; // unbreakable
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AuroraCargoBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof AuroraCargoBlockEntity cargo) {
                cargo.tick();
            }
        };
    }

    /** Applies damage to the shared cargo HP pool. Returns true if the cargo was destroyed. */
    public static boolean damageCargo(ServerLevel level, float amount) {
        TrainSavedData data = TrainSavedData.get(level);
        if (data.cargoHP <= 0.0F) {
            return true;
        }
        data.cargoHP = Math.max(0.0F, data.cargoHP - amount);
        data.setDirty();
        return data.cargoHP <= 0.0F;
    }
}
