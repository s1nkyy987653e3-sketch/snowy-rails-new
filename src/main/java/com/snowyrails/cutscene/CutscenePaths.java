package com.snowyrails.cutscene;

import com.snowyrails.train.TrainLayout;
import com.snowyrails.world.StationBuilder;
import com.snowyrails.world.WorldGenMath;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Camera paths for the two cutscene scenes, shared by server and client. */
public final class CutscenePaths {

    private CutscenePaths() {}

    public static Vec3 camera(String scene, double trainX, double gateX, double t) {
        if ("final".equals(scene)) {
            double gx = gateX;
            List<Vec3> points = List.of(
                    new Vec3(gx - 20.0D, 73.0D, 15.0D),
                    new Vec3(gx - 6.0D, 69.5D, 9.0D),
                    new Vec3(gx + 6.0D, 67.8D, 5.5D),
                    new Vec3(gx + 22.0D, 67.2D, 3.0D),
                    new Vec3(gx + 42.0D, 67.0D, 1.5D));
            return CatmullRom.point(points, t);
        }
        double cx = trainX + TrainLayout.LEN * 0.5D;
        List<Vec3> points = List.of(
                new Vec3(cx - 16.0D, 80.0D, 18.0D),
                new Vec3(cx - 4.0D, 75.0D, 13.0D),
                new Vec3(cx + 10.0D, 71.5D, 9.0D),
                new Vec3(cx + 24.0D, 70.5D, 11.0D),
                new Vec3(cx + 38.0D, 74.0D, 18.0D));
        return CatmullRom.point(points, t);
    }

    public static Vec3 look(String scene, double trainX, double gateX, double t) {
        if ("final".equals(scene)) {
            return camera(scene, trainX, gateX, Math.min(1.0D, t + 0.08D));
        }
        double cx = trainX + TrainLayout.LEN * 0.5D;
        return new Vec3(cx, WorldGenMath.FLOOR_Y + 1.5D, 0.0D);
    }
}
