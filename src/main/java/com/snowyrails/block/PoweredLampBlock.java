package com.snowyrails.block;

import com.snowyrails.blockentity.LampBlockEntity;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

/**
 * Lamp whose light comes from its LIT state.
 * Train lamps follow the engine: lit while running, fading/flickering while the hidden
 * death timer counts down, dead afterwards. World lamps are always on.
 */
public class PoweredLampBlock extends Block implements EntityBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final boolean enginePowered;

    public PoweredLampBlock(boolean enginePowered, int light, Properties props) {
        super(props.lightLevel(state -> state.getValue(LIT) ? light : 0));
        this.enginePowered = enginePowered;
        registerDefaultState(stateDefinition.any().setValue(LIT, !enginePowered));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return enginePowered ? new LampBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!enginePowered || level.isClientSide) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof LampBlockEntity lamp && lvl.getGameTime() % 10 == 0) {
                lamp.syncLight(st);
            }
        };
    }

    /** Whether a train lamp should be lit right now (engine state + hidden fade). */
    public static boolean lampShouldBeLit(TrainSavedData data, long gameTime) {
        if (data.engineRunning) {
            return true;
        }
        if (data.engineEverRun) {
            // Fading emergency flicker while the hidden timer runs.
            return (gameTime / 20) % 2 == 0;
        }
        return false;
    }
}
