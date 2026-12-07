package com.snowyrails.client;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.client.gui.HudRenderer;
import com.snowyrails.client.gui.PanelScreens;
import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.network.ModNetwork;
import com.snowyrails.network.Packets;
import com.snowyrails.train.ClientTrainState;
import com.snowyrails.train.TrainInteract;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** All client-side Forge-bus events: input, HUD, cutscene camera, fog. */
@Mod.EventBusSubscriber(modid = SnowyRailsMod.MODID, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        CutsceneClient.clientTick(mc);
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (mc.screen == null && ClientTrainState.assembled && !ClientTrainState.cutsceneActive) {
            TrainInteract.Panel panel = TrainInteract.targetPanel(mc);
            ClientTrainState.crosshairPanel = panel;
            // hold right-click on the engine panel for restartHoldTicks
            if (panel == TrainInteract.Panel.ENGINE && mc.options.keyUse.isDown()) {
                ModNetwork.CHANNEL.sendToServer(new Packets.TrainInteractPacket(
                        com.snowyrails.train.TrainLayout.ACT_ENGINE, 0, 0, 0));
            }
        } else {
            ClientTrainState.crosshairPanel = TrainInteract.Panel.NONE;
        }
    }

    @SubscribeEvent
    public static void onMouseClick(InputEvent.MouseButton.Pre event) {
        if (event.getAction() != com.mojang.blaze3d.platform.InputConstants.PRESS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null) {
            return;
        }
        if (!ClientTrainState.assembled || ClientTrainState.cutsceneActive) {
            return;
        }
        TrainInteract.Panel panel = TrainInteract.targetPanel(mc);
        int button = event.getButton();
        float delta = button == 0 ? 0.25F : button == 1 ? -0.25F : 0.0F;
        if (delta == 0.0F) {
            return;
        }
        switch (panel) {
            case THROTTLE -> ModNetwork.CHANNEL.sendToServer(new Packets.ThrottlePacket(delta));
            case BRAKE -> ModNetwork.CHANNEL.sendToServer(new Packets.BrakePacket(delta));
            default -> {
            }
        }
    }

    @SubscribeEvent
    public static void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientTrainState.cutsceneActive) {
            event.setCanceled(true);
            return;
        }
        if (event.getOverlay() == net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.CROSSHAIR.type()) {
            event.setCanceled(true); // custom crosshair
        }
        if (ClientTrainState.yetiBarVisible
                && event.getOverlay() == net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.BOSS_EVENT_PROGRESS.type()) {
            event.setCanceled(true); // custom red cracked bar
        }
    }

    @SubscribeEvent
    public static void onGuiPost(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        var g = event.getGuiGraphics();
        var font = mc.font;
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        HudRenderer.render(g, font, w, h);
        PanelScreens.render(g, font, w, h);
        CutsceneClient.render(g, font, w, h);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        double[] out = new double[]{event.getYaw(), event.getPitch()};
        if (CutsceneClient.applyCameraAngles(event.getCamera().getPosition().x,
                event.getCamera().getPosition().y, event.getCamera().getPosition().z,
                event.getCamera(), event.getPartialTick(), out)) {
            event.setYaw((float) out[0]);
            event.setPitch((float) out[1]);
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (ClientTrainState.cutsceneActive && "death".equals(ClientTrainState.cutsceneId)) {
            event.setNearPlaneDistance(0.02F);
            event.setFarPlaneDistance(0.4F);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (ClientTrainState.cutsceneActive && "death".equals(ClientTrainState.cutsceneId)) {
            event.setRed(1.0F);
            event.setGreen(1.0F);
            event.setBlue(1.0F);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (ClientTrainState.cutsceneActive) {
            event.setCanceled(true);
        }
    }
}
