package com.snowyrails.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Small world-space drawing helpers for the custom HUD/machine renderers. */
public final class RenderUtil {

    private RenderUtil() {}

    /** Draws one textured, colored quad (4 corners CCW) with explicit UVs. */
    public static void quad(PoseStack pose, MultiBufferSource buffers, RenderType type, ResourceLocation tex,
                            float[] x, float[] y, float[] z, float[] u, float[] v,
                            float r, float g, float b, float a, float nx, float ny, float nz) {
        VertexConsumer vc = buffers.getBuffer(type);
        Matrix4f mat = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        for (int i = 0; i < 4; i++) {
            vc.vertex(mat, x[i], y[i], z[i])
                    .color(r, g, b, a)
                    .uv(u[i], v[i])
                    .overlayCoords(65535)
                    .uv2(15728880)
                    .normal(normal, nx, ny, nz)
                    .endVertex();
        }
    }

    /** Axis-aligned box made of 6 quads with a single texture, colored and optionally pulsing. */
    public static void box(PoseStack pose, MultiBufferSource buffers, RenderType type, ResourceLocation tex,
                           float x0, float y0, float z0, float x1, float y1, float z1,
                           float r, float g, float b, float a) {
        // +Z
        quad(pose, buffers, type, tex,
                new float[]{x0, x1, x1, x0}, new float[]{y0, y0, y1, y1}, new float[]{z1, z1, z1, z1},
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 1, 1}, r, g, b, a, 0, 0, 1);
        // -Z
        quad(pose, buffers, type, tex,
                new float[]{x1, x0, x0, x1}, new float[]{y0, y0, y1, y1}, new float[]{z0, z0, z0, z0},
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 1, 1}, r, g, b, a, 0, 0, -1);
        // +X
        quad(pose, buffers, type, tex,
                new float[]{x1, x1, x1, x1}, new float[]{y0, y0, y1, y1}, new float[]{z1, z0, z0, z1},
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 1, 1}, r, g, b, a, 1, 0, 0);
        // -X
        quad(pose, buffers, type, tex,
                new float[]{x0, x0, x0, x0}, new float[]{y0, y0, y1, y1}, new float[]{z0, z1, z1, z0},
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 1, 1}, r, g, b, a, -1, 0, 0);
        // +Y
        quad(pose, buffers, type, tex,
                new float[]{x0, x1, x1, x0}, new float[]{y1, y1, y1, y1}, new float[]{z0, z0, z1, z1},
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 1, 1}, r, g, b, a, 0, 1, 0);
        // -Y
        quad(pose, buffers, type, tex,
                new float[]{x0, x1, x1, x0}, new float[]{y0, y0, y0, y0}, new float[]{z1, z1, z0, z0},
                new float[]{0, 1, 1, 0}, new float[]{0, 0, 1, 1}, r, g, b, a, 0, -1, 0);
    }

    /** Thin needle line drawn with the lines render type (fullbright). */
    public static void needle(PoseStack pose, MultiBufferSource buffers,
                              float cx, float cy, float cz, float angleRad, float length,
                              float r, float g, float b, float a) {
        VertexConsumer vc = buffers.getBuffer(RenderType.lines());
        Matrix4f mat = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        float tx = cx + (float) Math.cos(angleRad) * length;
        float ty = cy + (float) Math.sin(angleRad) * length;
        // two parallel strokes for visibility
        for (float off : new float[]{-0.015F, 0.015F}) {
            vc.vertex(mat, cx, cy + off, cz).color(r, g, b, a).normal(normal, 0, 0, 1).endVertex();
            vc.vertex(mat, tx, ty + off, cz).color(r, g, b, a).normal(normal, 0, 0, 1).endVertex();
        }
        // pivot dot
        vc.vertex(mat, cx - 0.02F, cy, cz).color(r, g, b, a).normal(normal, 0, 0, 1).endVertex();
        vc.vertex(mat, cx + 0.02F, cy, cz).color(r, g, b, a).normal(normal, 0, 0, 1).endVertex();
    }

    public static Vec3 rotateZ(float x, float y, float angle) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        return new Vec3(x * c - y * s, x * s + y * c, 0);
    }
}
