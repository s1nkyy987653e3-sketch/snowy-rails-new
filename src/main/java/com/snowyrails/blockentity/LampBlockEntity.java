package com.snowyrails.blockentity;

import com.snowyrails.block.PoweredLampBlock;
import com.snowyrails.registry.ModBlockEntities;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Keeps an engine-powered lamp's LIT state in sync with the engine. */
public class LampBlockEntity extends BlockEntity {

    public LampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAMP.get(), pos, state);
    }

    public void syncLight(BlockState state) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        TrainSavedData data = TrainSavedData.get(serverLevel);
        boolean lit = PoweredLampBlock.lampShouldBeLit(data, serverLevel.getGameTime());
        if (state.hasProperty(PoweredLampBlock.LIT) && state.getValue(PoweredLampBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(PoweredLampBlock.LIT, lit), 2);
            setChanged();
        }
    }
}
