package com.snowyrails.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Train bunk: sets the respawn point and keeps inventory on death.
 */
public class TrainBedBlock extends Block {

    public TrainBedBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.CONSUME;
        }
        sp.setRespawnPosition(serverLevel.dimension(), pos, sp.getYRot(), false, true);
        serverLevel.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, serverLevel);
        sp.setHealth(sp.getMaxHealth());
        sp.sendSystemMessage(Component.translatable("msg.snowyrails.bed_set"), true);
        return InteractionResult.CONSUME;
    }
}
