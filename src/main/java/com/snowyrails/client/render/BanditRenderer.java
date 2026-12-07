package com.snowyrails.client.render;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.client.model.HumanoidModel;
import com.snowyrails.entity.BanditEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BanditRenderer extends MobRenderer<BanditEntity, HumanoidModel<BanditEntity>> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SnowyRailsMod.MODID, "textures/entity/bandit.png");

    public BanditRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModModelLayers.BANDIT), 1.0F), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(BanditEntity entity) {
        return TEXTURE;
    }
}
