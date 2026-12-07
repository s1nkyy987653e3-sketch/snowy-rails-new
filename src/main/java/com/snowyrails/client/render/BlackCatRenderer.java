package com.snowyrails.client.render;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.client.model.BlackCatModel;
import com.snowyrails.entity.BlackCatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BlackCatRenderer extends MobRenderer<BlackCatEntity, BlackCatModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SnowyRailsMod.MODID, "textures/entity/black_cat.png");

    public BlackCatRenderer(EntityRendererProvider.Context context) {
        super(context, new BlackCatModel(context.bakeLayer(ModModelLayers.BLACK_CAT)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(BlackCatEntity entity) {
        return TEXTURE;
    }
}
