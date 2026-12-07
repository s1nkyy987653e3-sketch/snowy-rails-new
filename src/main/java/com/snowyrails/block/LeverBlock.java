package com.snowyrails.block;

import com.snowyrails.engine.EngineSystem;
import com.snowyrails.network.ModNetwork;
import com.snowyrails.network.Packets;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Interactive cab lever. Right click raises the value by 0.25, left click lowers it.
 * Works both parked (real block) and on the move (virtual raycast -> TrainInteractPacket).
 */
public class LeverBlock extends Block {

    public enum Mode { THROTTLE, BRAKE }

    public static final BooleanProperty PULLED = BlockStateProperties.POWERED;
    private final Mode mode;

    public LeverBlock(Mode mode, Properties props) {
        super(props);
        this.mode = mode;
        registerDefaultState(stateDefinition.any()
                .setValue(HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.NORTH)
                .setValue(PULLED, false));
    }

    public Mode getMode() {
        return mode;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, PULLED);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            boolean up = !player.isShiftKeyDown();
            ModNetwork.CHANNEL.sendToServer(mode == Mode.THROTTLE
                    ? new Packets.ThrottlePacket(up ? 0.25F : -0.25F)
                    : new Packets.BrakePacket(up ? 0.25F : -0.25F));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    /** Server side value change applied from lever / console / interact packet. */
    public static void applyLever(ServerPlayer player, Mode mode, float delta) {
        TrainSavedData data = TrainSavedData.get(player.serverLevel());
        if (mode == Mode.THROTTLE) {
            data.throttle = clamp01(data.throttle + delta);
            if (data.throttle > 0.0F && !data.trainAssembled) {
                EngineSystem.tryAssemble(player.serverLevel(), data);
            }
        } else {
            data.brake = clamp01(data.brake + delta);
        }
        // parked lever visual
        if (!data.trainAssembled && player.level() instanceof net.minecraft.server.level.ServerLevel level) {
            int lx = mode == Mode.THROTTLE ? 3 : 4;
            net.minecraft.core.BlockPos leverPos = new net.minecraft.core.BlockPos(
                    lx, com.snowyrails.world.WorldGenMath.FLOOR_Y + 1, -1);
            BlockState st = level.getBlockState(leverPos);
            if (st.getBlock() instanceof LeverBlock) {
                boolean pulled = mode == Mode.THROTTLE ? data.throttle > 0.0F : data.brake > 0.0F;
                if (st.getValue(PULLED) != pulled) {
                    level.setBlock(leverPos, st.setValue(PULLED, pulled), 3);
                }
            }
        }
        data.setDirty();
        ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new Packets.TrainStatePacket(data.exactTrainX, data.velocityBps, data.trainAssembled));
    }

    public static float clamp01(float v) {
        return Math.max(0.0F, Math.min(1.0F, v));
    }

    /** Lerped visual angle for the model. */
    public static float visualAngle(BlockState state) {
        return state.getValue(PULLED) ? 1.0F : 0.0F;
    }
}
