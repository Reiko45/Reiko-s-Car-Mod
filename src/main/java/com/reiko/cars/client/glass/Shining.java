package com.reiko.cars.client.glass;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Something that gives off light of its own, so it's as bright whichever way it looks: the game darkens whatever's turned away from the sun, lit up or
 * not, and this has it all looking right at it.
 */
public record Shining(VertexConsumer to, float x, float y, float z) implements VertexConsumer {
    /** In the world. */
    public static Shining out(VertexConsumer to) {
        return new Shining(to, 0.0F, 1.0F, 0.0F);
    }

    /** On a screen that's lit for showing entities. */
    public static Shining shown(VertexConsumer to) {
        return new Shining(to, 0.0F, -0.93F, 0.37F);
    }

    /** In a slot, for an item that's lit from the front. */
    public static Shining flat(VertexConsumer to) {
        return new Shining(to, -0.27F, -0.707F, 0.653F);
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        to.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        to.setColor(red, green, blue, alpha);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        to.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        to.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        to.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float nx, float ny, float nz) {
        to.setNormal(x, y, z);
        return this;
    }
}
