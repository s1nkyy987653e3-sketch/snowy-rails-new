package com.snowyrails.block;

import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The sofa in car 3. Right click to sit; sneak to stand up.
 * Sitting players (and the black cat) survive train assembly by riding the contraption.
 */
public class SofaBlock extends Block {

    public SofaBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        TrainSavedData data = TrainSavedData.get((net.minecraft.server.level.ServerLevel) level);
        if (data.trainAssembled) {
            // On the move the sofa is reached through the virtual raycast (TrainInteractPacket).
            return InteractionResult.CONSUME;
        }
        if (player.isShiftKeyDown()) {
            clearSit(player);
            return InteractionResult.CONSUME;
        }
        if (isSitting(player)) {
            return InteractionResult.CONSUME;
        }
        setSit(player, pos, state);
        player.sendSystemMessage(Component.translatable("msg.snowyrails.sit_down"), true);
        return InteractionResult.CONSUME;
    }

    public static boolean isSitting(Player player) {
        CompoundTag tag = player.getPersistentData();
        return tag.contains("snowyrails_sit");
    }

    public static void setSit(Player player, BlockPos sofaPos, BlockState state) {
        CompoundTag tag = player.getPersistentData();
        CompoundTag sit = new CompoundTag();
        sit.putDouble("x", sofaPos.getX() + 0.5D);
        sit.putDouble("y", sofaPos.getY() + 0.6D);
        sit.putDouble("z", sofaPos.getZ() + 0.5D);
        tag.put("snowyrails_sit", sit);
        player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
    }

    public static void clearSit(Player player) {
        player.getPersistentData().remove("snowyrails_sit");
        if (player.getPose() == net.minecraft.world.entity.Pose.CROUCHING) {
            player.setPose(net.minecraft.world.entity.Pose.STANDING);
        }
    }

    /** Local (train-space) seat position relative to the train origin. */
    public static Vec3 seatLocal() {
        return TrainLayout.SOFA_SEAT_LOCAL;
    }
}
