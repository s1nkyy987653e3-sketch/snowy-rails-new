package com.snowyrails.client.render;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.client.model.HumanoidModel;
import com.snowyrails.entity.SurvivorEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SurvivorRenderer extends MobRenderer<SurvivorEntity, HumanoidModel<SurvivorEntity>> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SnowyRailsMod.MODID, "textures/entity/survivor.png");

    public SurvivorRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModModelLayers.SURVIVOR), 1.0F), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(SurvivorEntity entity) {
        return TEXTURE;
    }
}
