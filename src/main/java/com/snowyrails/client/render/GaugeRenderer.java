package com.snowyrails.client.render;

import com.snowyrails.block.GaugeBlock;
import com.snowyrails.blockentity.GaugeBlockEntity;
import com.snowyrails.train.ClientTrainState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * 3D manometers: the dial face comes from the block model, the animated needle is drawn here.
 * Left gauge = fuel (amber), right gauge = wear (cracked, frosted glass).
 */
public class GaugeRenderer implements BlockEntityRenderer<GaugeBlockEntity> {

    public GaugeRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GaugeBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        renderStatic(be.getKind(), partialTick, pose, buffers);
    }

    public static void renderStatic(GaugeBlock.Kind kind, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        float frac = kind == GaugeBlock.Kind.FUEL
                ? ClientTrainState.fuelFraction()
                : ClientTrainState.wearFraction();
        // sweep: 210 degrees (empty, lower-left) -> -30 degrees (full, lower-right), 90 = up
        float angle = (float) Math.toRadians(210.0 - 240.0 * frac);
        float r;
        float g;
        float b;
        if (kind == GaugeBlock.Kind.FUEL) {
            r = 1.0F;
            g = 0.72F;
            b = 0.25F;
        } else {
            r = 0.75F;
            g = 0.9F;
            b = 1.0F;
        }
        pose.pushPose();
        RenderUtil.needle(pose, buffers, 0.5F, 0.5F, 0.52F, angle, 0.34F, r, g, b, 1.0F);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(GaugeBlockEntity be) {
        return true;
    }
}
