package com.snowyrails.blockentity;

import com.snowyrails.block.GaugeBlock;
import com.snowyrails.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * State holder for the 3D manometers. Values are read from the synced engine packet on the client
 * and from SavedData on the server; nothing is stored here except the gauge kind.
 */
public class GaugeBlockEntity extends BlockEntity {

    private GaugeBlock.Kind kind;

    public GaugeBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, GaugeBlock.Kind.FUEL);
    }

    public GaugeBlockEntity(BlockPos pos, BlockState state, GaugeBlock.Kind kind) {
        super(ModBlockEntities.GAUGE.get(), pos, state);
        this.kind = kind;
    }

    public GaugeBlock.Kind getKind() {
        return kind;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("kind", kind.name());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("kind")) {
            try {
                kind = GaugeBlock.Kind.valueOf(tag.getString("kind"));
            } catch (IllegalArgumentException ignored) {
                kind = GaugeBlock.Kind.FUEL;
            }
        }
    }
}
