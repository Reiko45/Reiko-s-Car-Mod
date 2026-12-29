package com.reiko.cars.client.service;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.service.Fault;
import com.reiko.cars.service.Places;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.Places.What;
import com.reiko.cars.service.Plug;
import com.reiko.cars.service.Service;
import com.reiko.cars.service.Symptoms;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** What of a custom car's servicing there is to see, and that isn't baked into a shape: its plugs, each by itself, the prop that holds its hood up, crust on its battery, and a pan under it with the oil running in. */
public final class ServiceView {
    private static final RenderType SOLID = RenderType.entityCutoutNoCull(ReikoCars.id("textures/misc/white.png"));
    private static final double SEEN = 20.0;

    private final PoseStack.Pose pose;
    private final VertexConsumer consumer;
    private final int light;

    private ServiceView(PoseStack.Pose pose, VertexConsumer consumer, int light) {
        this.pose = pose;
        this.consumer = consumer;
        this.light = light;
    }

    /** ({@code pose} is where the car's drawn, turned the way it faces.) */
    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        Service is = car.service();
        float up = car.openings().of(Opens.HOOD, partialTick);
        boolean bare = up > 0.0F || car.covers(PartSlot.ENGINE) != PartSlot.HOOD;
        boolean oil = is.hasPan() || is.drain() < Service.TIGHT;
        if (distance > SEEN || !bare && !oil || car.isElectric() && up <= 0.0F) {
            return;
        }
        VertexConsumer consumer = buffers.getBuffer(SOLID);
        Vec3 drain = null;
        pose.pushPose();
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        if (oil) {
            for (Place place : Places.of(car)) {
                drain = place.what() == What.DRAIN ? place.at() : drain;
            }
        }
        float under = 0.0F;
        Matrix4f body = car.stance().body(partialTick);
        if (drain != null) {
            Vector3f at = body == null ? drain.toVector3f() : body.transformPosition(drain.toVector3f());
            float floor = car.isOnLift() ? at.y - 9.0F : 0.0F; // (up on a lift, it's held up under it on a stand)
            under = at.y - floor;
            new ServiceView(pose.last(), consumer, light).pan(car, is, at, floor);
        }
        if (body != null) {
            pose.mulPose(body);
        }
        ServiceView on = new ServiceView(pose.last(), consumer, light);
        if (drain != null) {
            on.drain(is, drain, car.condition().oil(), under, car.tickCount + partialTick);
        }
        if (bare) {
            boolean diesel = Symptoms.isDiesel(car);
            Leaf engine = car.layout().engineLeaf(); // (they rock along with it)
            Matrix4f leans = engine == null ? null : engine.pose(what -> car.openings().of(what, partialTick));
            pose.pushPose();
            if (leans != null) {
                pose.mulPose(leans);
            }
            ServiceView leaning = new ServiceView(pose.last(), consumer, light);
            pose.popPose();
            for (Place place : Places.of(car)) {
                if (place.what() == What.PLUG) {
                    leaning.plug(is.plug(place.index()), place, diesel);
                } else if (place.what() == What.FAULT && place.fault() == Fault.TERMINALS && is.has(Fault.TERMINALS)) {
                    on.crust(place.at().toVector3f());
                }
            }
        }
        float[] hinge = car.layout().hoodHinge();
        if (up > 0.6F && hinge != null && !car.frame().type.isHeavyFrame()) {
            on.prop(car, hinge, up);
        }
        pose.popPose();
    }

    private void plug(Plug plug, Place place, boolean diesel) {
        Vector3f at = place.at().toVector3f();
        Vector3f out = place.out().toVector3f().normalize();
        if (!plug.isIn()) { // only its hole
            disc(new Vector3f(at).add(new Vector3f(out).mul(0.06F)), out, 0.34F, 0x17181A);
            return;
        }
        Vector3f hex = new Vector3f(at).add(new Vector3f(out).mul(0.42F));
        rod(at, hex, 0.3F, 0xB9BDC4);
        if (diesel) {
            rod(hex, new Vector3f(at).add(new Vector3f(out).mul(1.0F)), 0.13F, 0xC9A24A);
            return;
        }
        Vector3f top = new Vector3f(at).add(new Vector3f(out).mul(1.35F));
        rod(hex, top, 0.17F, 0xF1F1EC);
        rod(top, new Vector3f(at).add(new Vector3f(out).mul(1.65F)), 0.1F, plug.kind() == Plug.Kind.IRIDIUM ? 0x5AA6E8 : 0xC7CBD1);
    }

    /** White and green, all over the top of it. */
    private void crust(Vector3f at) {
        int[] colors = {0xE6F2EA, 0x9FD9C4, 0xCFE9DD, 0x7FC7B4};
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 5; i++) {
                float x = at.x + side * 1.1F + 0.35F * Mth.sin(i * 2.4F + side);
                float z = at.z + 0.35F * Mth.cos(i * 1.9F);
                box(x - 0.24F, at.y - 0.15F, z - 0.24F, x + 0.24F, at.y + 0.18F + 0.09F * (i % 3), z + 0.24F, colors[(i + side + 1) % 4]);
            }
        }
    }

    /** The rod that holds a hood up: from the edge of what it shuts on, to a place under it. */
    private void prop(CustomCar car, float[] hinge, float up) {
        float side = hinge[0] - 2.2F;
        float ahead = (hinge[2] - hinge[3]) * 0.62F;
        Matrix4f lid = new Matrix4f();
        Leaf.turn(lid, hinge, Leaf.HOOD_UP * Leaf.ease(up, 0.0F, 1.0F), 1.0F, 0.0F, 0.0F);
        Vector3f foot = new Vector3f(-side, hinge[1] - 1.6F, hinge[2] - ahead * 1.15F);
        Vector3f top = lid.transformPosition(new Vector3f(-side + 0.6F, hinge[1] - 0.5F, hinge[2] - ahead * 0.8F));
        rod(foot, top, 0.13F, 0x9AA0A8);
    }

    /** The plug, screwed out as far as it's been turned, or the oil coming out where it was. */
    private void drain(Service is, Vec3 at, float oil, float under, float time) {
        Vector3f from = at.toVector3f();
        if (is.drain() > 0) {
            float out = 0.25F + 0.3F * (Service.TIGHT - is.drain());
            rod(new Vector3f(from), new Vector3f(from).add(0.0F, -out, 0.0F), 0.32F, 0xC9A24A);
            return;
        }
        disc(new Vector3f(from).add(0.0F, -0.05F, 0.0F), new Vector3f(0.0F, -1.0F, 0.0F), 0.3F, 0x121110);
        if (oil <= 0.0F) {
            return;
        }
        int color = oilColor(oil);
        float thick = 0.12F + 0.22F * Math.min(1.0F, oil * 2.0F);
        Vector3f last = new Vector3f(from);
        for (int i = 1; i <= 6; i++) { // (it wanders a little on the way down)
            float t = i / 6.0F;
            Vector3f next = new Vector3f(from).add(0.09F * t * Mth.sin(time * 0.9F + i * 1.3F), -(under - 0.4F) * t, 0.09F * t * Mth.cos(time * 0.7F + i));
            rod(last, next, thick * (1.0F - 0.35F * t), color);
            last = next;
        }
    }

    /** Black when it's old, amber when it's new. */
    private static int oilColor(float oil) {
        float t = Mth.clamp((oil - 0.2F) / 0.8F, 0.0F, 1.0F);
        return (int) Mth.lerp(t, 0x1C, 0xC4) << 16 | (int) Mth.lerp(t, 0x14, 0x86) << 8 | (int) Mth.lerp(t, 0x0E, 0x22);
    }

    private void pan(CustomCar car, Service is, Vector3f drain, float floor) {
        if (!is.hasPan()) {
            return;
        }
        float r = 4.4F;
        float high = 1.9F;
        Vector3f middle = new Vector3f(drain.x, floor + 0.06F, drain.z);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
        if (car.isOnLift()) {
            rod(new Vector3f(middle).add(0.0F, -8.0F, 0.0F), middle, 0.5F, 0x5A5F67);
        }
        disc(middle, up, r, 0x23262B);
        int sides = 14;
        for (int i = 0; i < sides; i++) {
            Vector3f a = round(middle, r, i, sides, 0.0F);
            Vector3f b = round(middle, r, i + 1, sides, 0.0F);
            Vector3f c = round(middle, r + 0.7F, i + 1, sides, high);
            Vector3f d = round(middle, r + 0.7F, i, sides, high);
            quad(a, b, c, d, 0x34383F);
            quad(d, c, round(middle, r + 0.95F, i + 1, sides, high - 0.12F), round(middle, r + 0.95F, i, sides, high - 0.12F), 0x4B5059);
        }
        if (is.pan() > 0.0F) {
            float deep = 0.15F + 1.25F * is.pan();
            disc(new Vector3f(middle).add(0.0F, deep, 0.0F), up, r + 0.7F * deep / high, 0x1A140F);
        }
    }

    private static Vector3f round(Vector3f middle, float r, int i, int sides, float up) {
        double a = Math.PI * 2.0 * i / sides;
        return new Vector3f(middle.x + r * (float) Math.cos(a), middle.y + up, middle.z + r * (float) Math.sin(a));
    }

    // ---------------------------------------------------------------- shapes

    private void box(float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        Vector3f[] c = {new Vector3f(x0, y0, z0), new Vector3f(x1, y0, z0), new Vector3f(x1, y0, z1), new Vector3f(x0, y0, z1),
            new Vector3f(x0, y1, z0), new Vector3f(x1, y1, z0), new Vector3f(x1, y1, z1), new Vector3f(x0, y1, z1)};
        quad(c[7], c[6], c[5], c[4], color);
        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4;
            quad(c[i], c[next], c[next + 4], c[i + 4], color);
        }
    }

    private static Vector3f[] across(Vector3f way) {
        Vector3f side = (Math.abs(way.y) < 0.9F ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).cross(way).normalize();
        return new Vector3f[] {side, new Vector3f(way).cross(side).normalize()};
    }

    private void disc(Vector3f at, Vector3f way, float r, int color) {
        Vector3f[] on = across(way);
        int sides = 14;
        for (int i = 0; i < sides; i += 2) {
            Vector3f[] rim = new Vector3f[3];
            for (int k = 0; k < 3; k++) {
                double a = Math.PI * 2.0 * (i + k) / sides;
                rim[k] = new Vector3f(at).add(new Vector3f(on[0]).mul(r * (float) Math.cos(a))).add(new Vector3f(on[1]).mul(r * (float) Math.sin(a)));
            }
            quad(at, rim[0], rim[1], rim[2], color);
        }
    }

    private void rod(Vector3f from, Vector3f to, float r, int color) {
        Vector3f way = to.sub(from, new Vector3f());
        if (way.lengthSquared() < 1.0E-6F) {
            return;
        }
        way.normalize();
        Vector3f[] on = across(way);
        int sides = 6;
        for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2.0 * i / sides;
            double b = Math.PI * 2.0 * (i + 1) / sides;
            Vector3f p = new Vector3f(on[0]).mul(r * (float) Math.cos(a)).add(new Vector3f(on[1]).mul(r * (float) Math.sin(a)));
            Vector3f q = new Vector3f(on[0]).mul(r * (float) Math.cos(b)).add(new Vector3f(on[1]).mul(r * (float) Math.sin(b)));
            quad(new Vector3f(from).add(p), new Vector3f(from).add(q), new Vector3f(to).add(q), new Vector3f(to).add(p), color);
        }
        disc(to, way, r, color);
    }

    private void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, int color) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
        if (normal.lengthSquared() < 1.0E-10F) {
            return;
        }
        normal.normalize();
        for (Vector3f at : new Vector3f[] {a, b, c, d}) {
            consumer.addVertex(pose, at.x, at.y, at.z).setColor(0xFF000000 | color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, normal.x, normal.y, normal.z);
        }
    }
}
