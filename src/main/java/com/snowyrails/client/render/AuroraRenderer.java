package com.snowyrails.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.snowyrails.blockentity.AuroraCargoBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Pulsing blue core of the Heart of Aurora: additive glow box + steam handled server side.
 */
public class AuroraRenderer implements BlockEntityRenderer<AuroraCargoBlockEntity> {

    public static final ResourceLocation GLOW_TEX =
            new ResourceLocation("snowyrails", "textures/block/aurora_glow.png");

    public AuroraRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AuroraCargoBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        renderStatic(partialTick, pose, buffers, be.getPulse(partialTick));
    }

    public static void renderStatic(float partialTick, PoseStack pose, MultiBufferSource buffers) {
        float pulse = 0.5F + 0.5F * (float) Math.sin((System.currentTimeMillis() % 2000L) / 2000.0 * Math.PI * 2.0);
        renderStatic(partialTick, pose, buffers, pulse);
    }

    public static void renderStatic(float partialTick, PoseStack pose, MultiBufferSource buffers, float pulse) {
        float a = 0.28F + 0.45F * pulse;
        pose.pushPose();
        RenderUtil.box(pose, buffers, RenderType.entityTranslucentEmissive(GLOW_TEX), GLOW_TEX,
                0.08F, 0.08F, 0.08F, 0.92F, 0.92F, 0.92F,
                0.35F, 0.7F, 1.0F, a);
        pose.popPose();
    }
}
