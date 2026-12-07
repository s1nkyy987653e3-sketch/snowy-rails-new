package com.snowyrails.client;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.cutscene.CutscenePaths;
import com.snowyrails.network.Packets;
import com.snowyrails.train.ClientTrainState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Client cutscene runtime: input freeze, letterbox, subtitles from
 * assets/snowyrails/lang/narrator.json, credits roll after the final scene.
 */
public final class CutsceneClient {

    private CutsceneClient() {}

    public static boolean creditsActive;
    public static int creditsTimer;

    public static void start(Packets.StartCutscenePacket packet) {
        String[] parts = packet.id().split("\\|");
        ClientTrainState.cutsceneId = parts[0];
        ClientTrainState.cutsceneDuration = parts.length > 1 ? Integer.parseInt(parts[1]) : 400;
        ClientTrainState.cutsceneLine = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
        ClientTrainState.cutsceneGateX = parts.length > 3 ? Double.parseDouble(parts[3]) : 0.0D;
        ClientTrainState.cutsceneTick = 0;
        ClientTrainState.cutsceneActive = true;
        ClientTrainState.cutsceneTrainX = packet.trainX();
        creditsActive = false;
        creditsTimer = 0;
    }

    public static void clientTick(Minecraft mc) {
        if (ClientTrainState.cutsceneActive) {
            ClientTrainState.cutsceneTick++;
            // freeze local input without touching xo/yo/zo
            if (mc.player != null && mc.player.input != null) {
                mc.player.input.up = false;
                mc.player.input.down = false;
                mc.player.input.left = false;
                mc.player.input.right = false;
                mc.player.input.jumping = false;
                mc.player.input.shiftKeyDown = false;
            }
            if (ClientTrainState.cutsceneTick >= ClientTrainState.cutsceneDuration) {
                ClientTrainState.cutsceneActive = false;
                if ("final".equals(ClientTrainState.cutsceneId)) {
                    creditsActive = true;
                    creditsTimer = 15 * 20;
                }
            }
        } else if (creditsActive) {
            creditsTimer--;
            if (creditsTimer <= 0) {
                creditsActive = false;
            }
        }
    }

    /** ViewportEvent.ComputeCameraAngles hook. */
    public static boolean applyCameraAngles(double camX, double camY, double camZ,
                                            net.minecraft.client.Camera camera, float partialTick,
                                            double[] yawPitchOut) {
        if (!ClientTrainState.cutsceneActive) {
            return false;
        }
        double t = Math.min(1.0D, (double) ClientTrainState.cutsceneTick
                / Math.max(1, ClientTrainState.cutsceneDuration));
        Vec3 look = CutscenePaths.look(ClientTrainState.cutsceneId, ClientTrainState.cutsceneTrainX,
                ClientTrainState.cutsceneGateX, t);
        double dx = look.x - camX;
        double dy = look.y - camY;
        double dz = look.z - camZ;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        double yaw = Math.toDegrees(Math.atan2(-dx, dz));
        double pitch = Math.toDegrees(Math.atan2(-dy, horiz));
        yawPitchOut[0] = yaw;
        yawPitchOut[1] = pitch;
        return true;
    }

    /** Letterbox + subtitle + credits, drawn over the GUI. */
    public static void render(GuiGraphics g, Font font, int width, int height) {
        if (ClientTrainState.cutsceneActive) {
            int bar = Math.max(24, height / 10);
            g.fill(0, 0, width, bar, 0xFF000000);
            g.fill(0, height - bar, width, height, 0xFF000000);

            double t = (double) ClientTrainState.cutsceneTick
                    / Math.max(1, ClientTrainState.cutsceneDuration);
            if (t >= 0.65D && t <= 0.97D) {
                String line = narratorLine(ClientTrainState.cutsceneId, ClientTrainState.cutsceneLine);
                if (line != null && !line.isEmpty()) {
                    drawSubtitle(g, font, width, height, line);
                }
            }
        } else if (creditsActive) {
            g.fill(0, 0, width, height, 0xE0000000);
            List<String> lines = creditsLines();
            int lineH = font.lineHeight + 2;
            int total = lines.size() * lineH;
            int startY = (height - total) / 2;
            int i = 0;
            for (String line : lines) {
                int color = line.startsWith("*") ? 0xFFFFC24D : 0xFFE8EEF4;
                String text = line.startsWith("*") ? line.substring(1) : line;
                g.drawCenteredString(font, text, width / 2, startY + i * lineH, color);
                i++;
            }
        }
    }

    private static void drawSubtitle(GuiGraphics g, Font font, int width, int height, String line) {
        List<FormattedCharSequence> wrapped = font.split(Component.literal(line), width - 160);
        int lineH = font.lineHeight + 1;
        int baseY = height - Math.max(40, height / 8) - wrapped.size() * lineH;
        int i = 0;
        for (FormattedCharSequence seq : wrapped) {
            int w = font.width(seq);
            g.fill(width / 2 - w / 2 - 6, baseY + i * lineH - 2,
                    width / 2 + w / 2 + 6, baseY + i * lineH + font.lineHeight + 1, 0x99000000);
            g.drawCenteredString(font, seq, width / 2, baseY + i * lineH, 0xFFE8EEF4);
            i++;
        }
    }

    private static List<String> creditsLines() {
        List<String> lines = new ArrayList<>();
        lines.add("*SNOWY RAILS");
        lines.add("\u0413\u043e\u043b\u043e\u0432\u043d\u044b\u0439 \u0434\u0438\u0440\u0438\u0436\u0430\u0431\u043b\u0435\u0440");
        lines.add("\u041f\u043e\u0435\u0437\u0434 \u0441\u043e\u0431\u0440\u0430\u043d \u0438 \u0434\u043e\u0431\u0435\u0433 \u0434\u043e \u043a\u043e\u043d\u0446\u0430 \u0441\u0432\u0435\u0442\u0430");
        lines.add("");
        lines.add("\u0421\u0435\u0440\u0434\u0446\u0435 \u0410\u0432\u0440\u043e\u0440\u044b \u0432 \u0431\u0435\u0437\u043e\u043f\u0430\u0441\u043d\u043e\u0441\u0442\u0438");
        lines.add("\u0412\u044b\u0436\u0438\u0432\u0448\u0438\u0435 \u0436\u0434\u0443\u0442 \u0432 \u043c\u0430\u0441\u0442\u0435\u0440\u0441\u043a\u043e\u043c \u0430\u043d\u0433\u0430\u0440\u0435");
        lines.add("\u041a\u043e\u0442 \u0441\u043e\u0433\u0440\u0435\u043b \u0441\u0432\u0435\u0442");
        lines.add("");
        lines.add("*\u041c\u043e\u0434 \u0441\u043e\u0437\u0434\u0430\u043d \u0434\u043b\u044f Minecraft 1.20.1 / Forge 47.3.0");
        return lines;
    }

    /** Read narrator.json lines for the given scene. */
    private static String narratorLine(String scene, int index) {
        var json = com.snowyrails.client.ClientResources.narrator();
        var arr = json.get(scene);
        if (arr == null || arr.isEmpty()) {
            return null;
        }
        return arr.get(Math.floorMod(index, arr.size()));
    }
}
