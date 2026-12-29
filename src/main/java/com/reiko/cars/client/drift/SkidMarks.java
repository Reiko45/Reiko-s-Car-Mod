package com.reiko.cars.client.drift;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The marks sliding tires leave on the ground: black rubber on a road, ruts in the dirt. Each client keeps its own, from the cars it sees
 * go by; they fade after a while ({@code skidMarks.seconds}), and go when what they're on does.
 */
public final class SkidMarks {
    private static final ResourceLocation TEXTURE = ReikoCars.id("textures/misc/skid_mark.png");
    /** The most there are at once: the oldest go first. */
    private static final int MOST = 3000;
    /** How far off they're drawn, in blocks. */
    private static final double SEEN = 80.0;
    /** How far off the ground, and how many blocks the texture goes along one before it starts again. */
    private static final double LIFT = 0.012;
    private static final float REPEATS = 2.0F;
    /** The shortest bit of one worth drawing. */
    private static final double SHORTEST = 0.12;

    /** One bit of one: a quad from where the tire was to where it got to, left edge then right at each end. */
    private static final class Mark {
        Vec3 fromLeft;
        Vec3 fromRight;
        Vec3 toLeft;
        Vec3 toRight;
        float from;
        float to;
        float along;
        float until;
        boolean soft;
        long born;
        int light;
        BlockPos on;
    }

    /** Where one tire's mark has got to. */
    private static final class Trail {
        Vec3 at;
        @Nullable
        Vec3 left;
        @Nullable
        Vec3 right;
        float dark;
        float along;
        long last;
    }

    private static final ArrayDeque<Mark> MARKS = new ArrayDeque<>();
    private static final Map<CarEntity, Trail[]> TRAILS = new WeakHashMap<>();
    @Nullable
    private static Level level;

    private SkidMarks() {
    }

    static void clear() {
        MARKS.clear();
        TRAILS.clear();
        level = null;
    }

    public static int count() {
        return MARKS.size();
    }

    /** {@code car}'s tire number {@code wheel} is on the ground at {@code at}, dragging {@code hard} (0 to 1). */
    static void lay(CarEntity car, int wheel, Vec3 at, float width, boolean soft, float hard) {
        int seconds = CarsClientConfig.skidMarkSeconds();
        if (seconds <= 0) {
            return;
        }
        if (car.level() != level) {
            clear();
            level = car.level();
        }
        long now = level.getGameTime();
        Trail[] trails = TRAILS.computeIfAbsent(car, key -> new Trail[4]);
        Trail trail = trails[wheel];
        float dark = Mth.clamp(0.25F + hard * 0.75F, 0.0F, 1.0F) * (soft ? 0.8F : 0.88F);
        if (trail == null || now - trail.last > 2 || trail.at.distanceToSqr(at) > 9.0 || Math.abs(trail.at.y - at.y) > 0.3) {
            trail = trails[wheel] = new Trail();
            trail.at = at;
            trail.dark = 0.0F; // it comes on over the first bit of it
            trail.last = now;
            return;
        }
        trail.last = now;
        Vec3 way = new Vec3(at.x - trail.at.x, 0.0, at.z - trail.at.z);
        double length = way.length();
        if (length < SHORTEST) {
            return;
        }
        // As wide as the tire is from the way it's going: a good deal wider sideways on.
        double round = Math.abs(way.normalize().dot(car.left()));
        double half = width * (0.5 + 0.35 * round);
        Vec3 across = new Vec3(way.z / length, 0.0, -way.x / length).scale(half);
        Vec3 up = new Vec3(0.0, LIFT, 0.0);
        Mark mark = new Mark();
        mark.fromLeft = trail.left != null ? trail.left : trail.at.add(across).add(up);
        mark.fromRight = trail.right != null ? trail.right : trail.at.subtract(across).add(up);
        mark.toLeft = trail.left = at.add(across).add(up);
        mark.toRight = trail.right = at.subtract(across).add(up);
        mark.from = trail.dark;
        mark.to = trail.dark = dark;
        mark.along = trail.along;
        mark.until = trail.along + (float) length / REPEATS;
        trail.along = mark.until % 1.0F;
        trail.at = at;
        mark.until = mark.along + (float) length / REPEATS;
        mark.soft = soft;
        mark.born = now;
        Vec3 middle = mark.fromLeft.add(mark.toRight).scale(0.5);
        mark.on = BlockPos.containing(middle.x, middle.y - 0.05, middle.z);
        mark.light = LevelRenderer.getLightColor(level, BlockPos.containing(middle.x, middle.y + 0.2, middle.z));
        MARKS.addLast(mark);
        if (MARKS.size() > MOST) {
            MARKS.removeFirst();
        }
    }

    /** Lets the old ones go, and sees, a few at a time, whether the light on them has changed or the ground's gone. */
    static void tick(Minecraft minecraft) {
        if (MARKS.isEmpty()) {
            return;
        }
        if (minecraft.level != level) {
            clear();
            return;
        }
        long now = level.getGameTime();
        long life = CarsClientConfig.skidMarkSeconds() * 20L;
        while (!MARKS.isEmpty() && (now - MARKS.peekFirst().born > life || now < MARKS.peekFirst().born)) {
            MARKS.removeFirst();
        }
        int turn = (int) (now % 40);
        int i = 0;
        for (Iterator<Mark> marks = MARKS.iterator(); marks.hasNext(); i++) {
            Mark mark = marks.next();
            if (i % 40 != turn || !level.isLoaded(mark.on)) {
                continue;
            }
            if (level.getBlockState(mark.on).getCollisionShape(level, mark.on).isEmpty()) {
                marks.remove();
            } else {
                mark.light = LevelRenderer.getLightColor(level, mark.on.above());
            }
        }
    }

    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || MARKS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != level) {
            return;
        }
        Vec3 eye = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        RenderType type = RenderType.textPolygonOffset(TEXTURE);
        VertexConsumer consumer = buffers.getBuffer(type);
        PoseStack pose = event.getPoseStack();
        Matrix4f at = pose.last().pose();
        long now = level.getGameTime();
        float life = Math.max(1.0F, CarsClientConfig.skidMarkSeconds() * 20.0F);
        for (Mark mark : MARKS) {
            double dx = mark.toLeft.x - eye.x;
            double dy = mark.toLeft.y - eye.y;
            double dz = mark.toLeft.z - eye.z;
            if (dx * dx + dy * dy + dz * dz > SEEN * SEEN || dy > 0.3) {
                continue;
            }
            // The last third of its time, it's going.
            float left = Mth.clamp((1.0F - (now - mark.born) / life) * 3.0F, 0.0F, 1.0F);
            int rgb = mark.soft ? 0x35261A : 0x101012;
            int from = (int) (mark.from * left * 255.0F) << 24 | rgb;
            int to = (int) (mark.to * left * 255.0F) << 24 | rgb;
            put(consumer, at, mark.fromLeft, eye, from, 0.0F, mark.along, mark.light);
            put(consumer, at, mark.fromRight, eye, from, 1.0F, mark.along, mark.light);
            put(consumer, at, mark.toRight, eye, to, 1.0F, mark.until, mark.light);
            put(consumer, at, mark.toLeft, eye, to, 0.0F, mark.until, mark.light);
        }
        buffers.endBatch(type);
    }

    private static void put(VertexConsumer consumer, Matrix4f pose, Vec3 at, Vec3 eye, int color, float u, float v, int light) {
        consumer.addVertex(pose, (float) (at.x - eye.x), (float) (at.y - eye.y), (float) (at.z - eye.z)).setColor(color).setUv(u, v).setLight(light);
    }
}
