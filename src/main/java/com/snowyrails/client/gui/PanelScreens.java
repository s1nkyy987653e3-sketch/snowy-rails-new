package com.snowyrails.client.gui;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.train.ClientTrainState;
import com.snowyrails.train.TrainInteract;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Virtual cabinet panels drawn when the crosshair targets a panel:
 * frosted/riveted look per the style reference (photo 9).
 */
public final class PanelScreens {

    private PanelScreens() {}

    private static final ResourceLocation LEVER_PANEL =
            new ResourceLocation("snowyrails", "textures/gui/panel_lever.png");
    private static final ResourceLocation ENGINE_PANEL =
            new ResourceLocation("snowyrails", "textures/gui/panel_engine.png");

    public static void render(GuiGraphics g, Font font, int width, int height) {
        if (ClientTrainState.cutsceneActive || !ClientTrainState.assembled) {
            return;
        }
        TrainInteract.Panel panel = ClientTrainState.crosshairPanel;
        if (panel == TrainInteract.Panel.NONE) {
            return;
        }
        double scale = SnowyRailsConfig.CLIENT.hudScale.get();
        int size = (int) Math.round(150 * scale);
        int x = width - size - 12;
        int y = height / 2 - size / 2;

        if (panel == TrainInteract.Panel.ENGINE) {
            g.blit(ENGINE_PANEL, x, y, 0, 0, size, size, 256, 256);
            int tx = x + 16;
            int ty = y + 24;
            int color = 0xFFE8EEF4;
            g.drawString(font, "\u0422\u041e\u041f\u041b\u0418\u0412\u041e: "
                    + ClientTrainState.fuelTicks / 20 + " \u0441", tx, ty, color, false);
            ty += 14;
            g.drawString(font, "\u0418\u0417\u041d\u041e\u0421: "
                    + Math.round(ClientTrainState.wearPercent) + "%", tx, ty, color, false);
            ty += 14;
            String state = ClientTrainState.engineRunning
                    ? "\u0420\u0410\u0411\u041e\u0422\u0410\u0415\u0422"
                    : "\u0421\u0422\u041e\u041f";
            int stateColor = ClientTrainState.engineRunning ? 0xFF9BD46B : 0xFFFF6B4A;
            g.drawString(font, state, tx, ty, stateColor, false);
            ty += 18;
            g.drawString(font, "\u0423\u0413\u041b\u042c \u25c0  \u0416\u0415\u041b\u0415\u0417\u041e \u25c0",
                    tx, ty, 0xFFB9C6D4, false);
            ty += 12;
            g.drawString(font, "\u0417\u0410\u0416\u0410\u0422\u042c \u041f\u0420\u0410\u0412\u0423\u042f \u043a\u043d\u043e\u043f\u043a\u0443",
                    tx, ty, 0x99B9C6D4, false);
        } else {
            g.blit(LEVER_PANEL, x, y, 0, 0, size, size, 256, 256);
            boolean throttle = panel == TrainInteract.Panel.THROTTLE;
            String title = throttle ? "\u0413\u0410\u0417" : "\u0422\u041e\u0420\u041c\u041e\u0417";
            g.drawCenteredString(font, title, x + size / 2, y + 18, 0xFFE8EEF4);
            float speed = ClientTrainState.velocity;
            String speedLine = String.format("%.1f \u043c/\u0441", speed);
            g.drawCenteredString(font, speedLine, x + size / 2, y + size - 40, 0xFF7DA0B8);
            g.drawCenteredString(font, "\u25c0  \u25b6", x + size / 2, y + size - 24, 0x99E8EEF4);
        }
    }
}
