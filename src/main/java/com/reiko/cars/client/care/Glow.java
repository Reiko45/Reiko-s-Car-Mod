package com.reiko.cars.client.care;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.care.Care;
import com.reiko.cars.care.Skin;
import com.reiko.cars.client.model.CarModel;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** How far a car's paint has been polished, at any place on it as it's being drawn: what {@link com.reiko.cars.client.paint.PaintShine} makes it shine by. */
public final class Glow {
    private final Skin skin;
    private final float[] values;
    /** The same all over, or less than nothing. */
    private final float even;
    private final Place place;

    private Glow(Skin skin, float[] values, Place place) {
        this.skin = skin;
        this.values = skin.filled(values);
        float least = 1.0F;
        float most = 0.0F;
        for (float value : this.values) {
            least = Math.min(least, value);
            most = Math.max(most, value);
        }
        this.even = most - least < 0.04F ? (most + least) / 2.0F : -1.0F;
        this.place = place;
    }

    /** {@code car}'s, drawn at {@code pose}; null if nobody's polished it. */
    @Nullable
    public static Glow of(CarEntity car, CarModel model, PoseStack.Pose pose) {
        Care care = car.care();
        Skin skin = care.shine() <= 0.0F ? null : Skin.of(car);
        if (skin == null) {
            return null;
        }
        float[] gloss = new float[Skin.PATCHES];
        for (int i = 0; i < gloss.length; i++) {
            gloss[i] = care.gloss(i);
        }
        return new Glow(skin, gloss, new Place(model, pose));
    }

    /** How far it's been polished there, 0 to 1. */
    public float at(float x, float y, float z, float nx, float ny, float nz) {
        return even >= 0.0F ? even : place.blend(skin, values, x, y, z, nx, ny, nz);
    }

    /** From where something's drawn back to where that is on the car, in pixels: x to its right, y up from the ground, z to its back. */
    static final class Place {
        private final Matrix4f toModel;
        private final float left;
        private final float front;
        final Vector3f at = new Vector3f();
        final Vector3f way = new Vector3f();

        Place(CarModel model, PoseStack.Pose pose) {
            toModel = new Matrix4f(pose.pose()).invert();
            left = model.leftSign();
            front = model.frontSign();
        }

        void find(float x, float y, float z, float nx, float ny, float nz) {
            toModel.transformPosition(x, y, z, at);
            at.set(-at.x * left * 16.0F, (1.501F - at.y) * 16.0F, -at.z * front * 16.0F);
            toModel.transformDirection(nx, ny, nz, way);
            way.set(-way.x * left, -way.y, -way.z * front).normalize();
        }

        float blend(Skin skin, float[] values, float x, float y, float z, float nx, float ny, float nz) {
            find(x, y, z, nx, ny, nz);
            return skin.blend(values, at.x, at.y, at.z, way.x, way.y, way.z);
        }
    }
}
