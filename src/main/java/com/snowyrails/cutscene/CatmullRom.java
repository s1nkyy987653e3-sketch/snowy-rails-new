package com.snowyrails.cutscene;

import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Catmull-Rom spline through control points, t in [0,1]. */
public final class CatmullRom {

    private CatmullRom() {}

    public static Vec3 point(List<Vec3> points, double t) {
        int n = points.size() - 1;
        if (n < 1) {
            return points.get(0);
        }
        t = Math.max(0.0D, Math.min(1.0D, t));
        double scaled = t * n;
        int seg = Math.min((int) scaled, n - 1);
        double local = scaled - seg;
        Vec3 p0 = points.get(Math.max(seg - 1, 0));
        Vec3 p1 = points.get(seg);
        Vec3 p2 = points.get(seg + 1);
        Vec3 p3 = points.get(Math.min(seg + 2, n));
        return catmull(p0, p1, p2, p3, local);
    }

    private static Vec3 catmull(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        double x = 0.5D * ((2.0D * p1.x)
                + (-p0.x + p2.x) * t
                + (2.0D * p0.x - 5.0D * p1.x + 4.0D * p2.x - p3.x) * t2
                + (-p0.x + 3.0D * p1.x - 3.0D * p2.x + p3.x) * t3);
        double y = 0.5D * ((2.0D * p1.y)
                + (-p0.y + p2.y) * t
                + (2.0D * p0.y - 5.0D * p1.y + 4.0D * p2.y - p3.y) * t2
                + (-p0.y + 3.0D * p1.y - 3.0D * p2.y + p3.y) * t3);
        double z = 0.5D * ((2.0D * p1.z)
                + (-p0.z + p2.z) * t
                + (2.0D * p0.z - 5.0D * p1.z + 4.0D * p2.z - p3.z) * t2
                + (-p0.z + 3.0D * p1.z - 3.0D * p2.z + p3.z) * t3);
        return new Vec3(x, y, z);
    }
}
