package com.snowyrails.train;

import com.snowyrails.world.WorldGenMath;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Virtual raycast: which cabinet panel is the crosshair pointing at. */
public final class TrainInteract {

    public enum Panel { THROTTLE, BRAKE, ENGINE, NONE }

    private TrainInteract() {}

    public static Panel targetPanel(Minecraft mc) {
        if (!ClientTrainState.assembled || mc.hitResult == null) {
            return Panel.NONE;
        }
        if (!(mc.hitResult instanceof EntityHitResult ehr)
                || !(ehr.getEntity() instanceof TrainContraptionEntity)) {
            return Panel.NONE;
        }
        Vec3 hit = ehr.getLocation();
        double lx = hit.x - ClientTrainState.exactX;
        double ly = hit.y - WorldGenMath.FLOOR_Y;
        double lz = hit.z;
        if (near(lx, ly, lz, TrainLayout.THROTTLE_POS)) {
            return Panel.THROTTLE;
        }
        if (near(lx, ly, lz, TrainLayout.BRAKE_POS)) {
            return Panel.BRAKE;
        }
        if (near(lx, ly, lz, TrainLayout.ENGINE_POS)) {
            return Panel.ENGINE;
        }
        return Panel.NONE;
    }

    private static boolean near(double lx, double ly, double lz, int[] pos) {
        return Math.abs(lx - pos[0] - 0.5D) < 1.4D
                && Math.abs(ly - pos[1] - 0.5D) < 1.4D
                && Math.abs(lz - pos[2] - 0.5D) < 1.6D;
    }
}
