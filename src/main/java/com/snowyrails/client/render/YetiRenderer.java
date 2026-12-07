package com.snowyrails.client.render;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.client.model.YetiModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class YetiRenderer extends MobRenderer<Mob, YetiModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SnowyRailsMod.MODID, "textures/entity/yeti.png");

    public YetiRenderer(EntityRendererProvider.Context context) {
        super(context, new YetiModel(context.bakeLayer(ModModelLayers.YETI)), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(Mob entity) {
        return TEXTURE;
    }
}
