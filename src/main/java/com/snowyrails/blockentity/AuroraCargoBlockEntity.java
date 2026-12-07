package com.snowyrails.blockentity;

import com.snowyrails.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * The glowing blue core of the Heart of Aurora: light, pulsing steam and dust.
 */
public class AuroraCargoBlockEntity extends BlockEntity {

    public static final DustParticleOptions BLUE_DUST = new DustParticleOptions(new Vec3(0.25D, 0.65D, 1.0D), 1.4F);

    private int pulse;

    public AuroraCargoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AURORA.get(), pos, state);
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) {
            return;
        }
        pulse++;
        if (level instanceof ServerLevel serverLevel && pulse % 8 == 0) {
            serverLevel.sendParticles(BLUE_DUST,
                    worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D,
                    3, 0.35D, 0.35D, 0.35D, 0.01D);
            if (pulse % 40 == 0) {
                serverLevel.sendParticles(ParticleTypes.CLOUD,
                        worldPosition.getX() + 0.5D, worldPosition.getY() + 0.95D, worldPosition.getZ() + 0.5D,
                        4, 0.2D, 0.05D, 0.2D, 0.01D);
            }
        }
    }

    /** 0..1 pulse phase for the renderer. */
    public float getPulse(float partialTick) {
        float t = (pulse + partialTick) / 20.0F;
        return 0.5F + 0.5F * (float) Math.sin(t * Math.PI * 2.0D);
    }
}
