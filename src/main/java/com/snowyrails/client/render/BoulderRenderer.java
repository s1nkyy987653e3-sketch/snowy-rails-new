package com.snowyrails.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.snowyrails.SnowyRailsMod;
import com.snowyrails.entity.BoulderEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Rolling boulder: a chunky textured cube. */
public class BoulderRenderer extends EntityRenderer<BoulderEntity> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SnowyRailsMod.MODID, "textures/entity/boulder.png");

    public BoulderRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(BoulderEntity entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        pose.translate(0.0D, 0.35D, 0.0D);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(entity.tickCount * 6.0F));
        RenderUtil.box(pose, buffers, RenderType.entitySolid(TEXTURE), TEXTURE,
                -0.45F, -0.45F, -0.45F, 0.45F, 0.45F, 0.45F,
                0.85F, 0.88F, 0.92F, 1.0F);
        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(BoulderEntity entity) {
        return TEXTURE;
    }
}
