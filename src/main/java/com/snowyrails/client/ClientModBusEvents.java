package com.snowyrails.client;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.client.render.AuroraRenderer;
import com.snowyrails.client.render.BanditRenderer;
import com.snowyrails.client.render.BlackCatRenderer;
import com.snowyrails.client.render.BoulderRenderer;
import com.snowyrails.client.render.GaugeRenderer;
import com.snowyrails.client.render.SurvivorRenderer;
import com.snowyrails.client.render.ModModelLayers;
import com.snowyrails.client.render.TrainContraptionRenderer;
import com.snowyrails.client.render.YetiRenderer;
import com.snowyrails.registry.ModBlockEntities;
import com.snowyrails.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SnowyRailsMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModBusEvents {

    private ClientModBusEvents() {}

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.BLACK_CAT,
                com.snowyrails.client.model.BlackCatModel::createLayer);
        event.registerLayerDefinition(ModModelLayers.BANDIT,
                () -> com.snowyrails.client.model.HumanoidModel.createLayer());
        event.registerLayerDefinition(ModModelLayers.SURVIVOR,
                () -> com.snowyrails.client.model.HumanoidModel.createLayer());
        event.registerLayerDefinition(ModModelLayers.YETI,
                com.snowyrails.client.model.YetiModel::createLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TRAIN.get(), TrainContraptionRenderer::new);
        event.registerEntityRenderer(ModEntities.BLACK_CAT.get(), BlackCatRenderer::new);
        event.registerEntityRenderer(ModEntities.BANDIT.get(), BanditRenderer::new);
        event.registerEntityRenderer(ModEntities.YETI.get(), YetiRenderer::new);
        event.registerEntityRenderer(ModEntities.SURVIVOR.get(), SurvivorRenderer::new);
        event.registerEntityRenderer(ModEntities.BOULDER.get(), BoulderRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GAUGE.get(), GaugeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.AURORA.get(), AuroraRenderer::new);
    }
}
