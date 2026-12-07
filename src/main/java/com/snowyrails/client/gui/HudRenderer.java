package com.snowyrails.client.gui;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.train.ClientTrainState;
import com.snowyrails.train.TrainInteract;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * HUD: custom crosshair (6 styles), fuel/wear gauges, cold snowflake,
 * custom red cracked boss bar, frost vignette (ADD blend).
 */
public final class HudRenderer {

    private HudRenderer() {}

    private static final ResourceLocation FROST = new ResourceLocation("snowyrails", "textures/gui/frost_vignette.png");
    private static final ResourceLocation SNOWFLAKE = new ResourceLocation("snowyrails", "textures/gui/snowflake.png");
    private static final ResourceLocation BOSS_FILL = new ResourceLocation("snowyrails", "textures/gui/boss_bar_fill.png");
    private static final ResourceLocation GAUGE_FUEL = new ResourceLocation("snowyrails", "textures/gui/gauge_fuel.png");
    private static final ResourceLocation GAUGE_WEAR = new ResourceLocation("snowyrails", "textures/gui/gauge_wear.png");

    public static void render(GuiGraphics g, Font font, int width, int height) {
        if (ClientTrainState.cutsceneActive) {
            return;
        }
        boolean hud = ClientTrainState.assembled;

        if (hud) {
            renderGauges(g, width, height);
        }
        renderSnowflake(g, font, width, height);
        renderCrosshair(g, width, height);
        renderBossBar(g, font, width);
        renderFrost(g, width, height);
    }

    private static void renderGauges(GuiGraphics g, int width, int height) {
        double scale = SnowyRailsConfig.CLIENT.hudScale.get();
        int size = (int) Math.round(48 * scale);
        int x = width + SnowyRailsConfig.CLIENT.gaugeX.get();
        int y = height + SnowyRailsConfig.CLIENT.gaugeY.get();
        int fuelFrame = Math.round(ClientTrainState.fuelFraction() * 20.0F);
        int wearFrame = Math.round(ClientTrainState.wearFraction() * 20.0F);
        g.blit(GAUGE_FUEL, x, y, fuelFrame * 48, 0, size, size, 21 * 48, 48);
        g.blit(GAUGE_WEAR, x + size + 4, y, wearFrame * 48, 0, size, size, 21 * 48, 48);
    }

    private static void renderSnowflake(GuiGraphics g, Font font, int width, int height) {
        if (!SnowyRailsConfig.CLIENT.showColdBar.get()) {
            return;
        }
        int frozen = ClientTrainState.frozenTicks;
        int remaining = ClientTrainState.coldRemaining;
        int max = Math.max(1, ClientTrainState.coldMax);
        boolean freezing = frozen > 0;
        boolean cold = remaining < max;
        if (!freezing && !cold) {
            return;
        }
        float severity = freezing ? 1.0F : 1.0F - (remaining / (float) max);
        int alpha = (int) (severity * 255.0F);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha / 255.0F);
        g.blit(SNOWFLAKE, width - 30, 6, 0, 0, 24, 24, 24, 24);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        String pct = Math.round((1.0F - severity) * 100.0F) + "%";
        g.drawCenteredString(font, pct, width - 18, 32, freezing ? 0xFF7DA0B8 : 0x997DA0B8);
    }

    private static void renderCrosshair(GuiGraphics g, int width, int height) {
        int type = SnowyRailsConfig.CLIENT.crosshairType.get();
        double scale = SnowyRailsConfig.CLIENT.hudScale.get();
        if (ClientTrainState.crosshairPanel != TrainInteract.Panel.NONE) {
            scale *= 1.35D;
        }
        int size = (int) Math.round(32 * scale);
        ResourceLocation rl = new ResourceLocation("snowyrails", "textures/gui/crosshair_" + type + ".png");
        int cx = width / 2;
        int cy = height / 2;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale((float) scale, (float) scale, 1.0F);
        g.blit(rl, -16, -16, 0, 0, 32, 32, 32, 32);
        g.pose().popPose();
    }

    private static void renderBossBar(GuiGraphics g, Font font, int width) {
        if (!ClientTrainState.yetiBarVisible) {
            return;
        }
        int barW = 182;
        int x = (width - barW) / 2;
        int y = 12;
        int fill = Math.max(0, Math.min(barW, Math.round(barW * ClientTrainState.yetiBarProgress)));
        if (fill > 0) {
            g.blit(BOSS_FILL, x, y, 0, 0, fill, 16, barW, 16);
        }
        g.drawCenteredString(font, ClientTrainState.yetiBarName, width / 2, y + 18, 0xFFFF3B30);
    }

    private static void renderFrost(GuiGraphics g, int width, int height) {
        int frozen = ClientTrainState.frozenTicks;
        int remaining = ClientTrainState.coldRemaining;
        int max = Math.max(1, ClientTrainState.coldMax);
        float severity;
        if (frozen > 0) {
            severity = 1.0F;
        } else if (remaining < max) {
            severity = 1.0F - (remaining / (float) max);
        } else {
            severity = 0.0F;
        }
        if (severity <= 0.01F) {
            return;
        }
        float alpha = severity * SnowyRailsConfig.CLIENT.frostAlphaMax.floatValue();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.blendFuncSeparate(
                com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,
                com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE,
                com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE,
                com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(0.75F, 0.88F, 1.0F, alpha);
        g.blit(FROST, 0, 0, 0, 0, width, height, 256, 256);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }
}
