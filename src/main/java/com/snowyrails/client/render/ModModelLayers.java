package com.snowyrails.client.render;

import com.snowyrails.SnowyRailsMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class ModModelLayers {

    private ModModelLayers() {}

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(SnowyRailsMod.MODID, name), "main");
    }

    public static final ModelLayerLocation BLACK_CAT = layer("black_cat");
    public static final ModelLayerLocation BANDIT = layer("bandit");
    public static final ModelLayerLocation SURVIVOR = layer("survivor");
    public static final ModelLayerLocation YETI = layer("yeti");
}
