package com.reiko.cars.client.model;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Consumer;

/** Takes what a model draws a face at a time: four corners of x, y, z, u, v and the normal. (Models only send whole corners.) */
final class FaceReader implements VertexConsumer {
    private final Consumer<float[]> faces;
    private final float[] corners = new float[32];
    private int count;

    FaceReader(Consumer<float[]> faces) {
        this.faces = faces;
    }

    @Override
    public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
        int f = count * 8;
        corners[f] = x;
        corners[f + 1] = y;
        corners[f + 2] = z;
        corners[f + 3] = u;
        corners[f + 4] = v;
        corners[f + 5] = nx;
        corners[f + 6] = ny;
        corners[f + 7] = nz;
        if (++count == 4) {
            count = 0;
            faces.accept(corners);
        }
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }
}
