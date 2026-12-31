package com.reiko.cars.client.wiring;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wiring.Device;
import java.io.IOException;
import java.lang.reflect.Method;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

/**
 * What a car's backup camera sees, while there's current to it: the world drawn once more from the back of the car, small, a few times a
 * second, for the screen on the dash and a corner of the player's own. Only for the car they're in. The parking sensors go with it, and
 * take over the screen where the picture can't be had: with a shader pack on, say, or if a player's turned it off.
 */
public final class CameraView {
    /** How far a camera sees, in blocks. */
    private static final float FAR = 96.0F;
    /** Which way it looks: this far down from straight back, and half of how wide, in degrees. */
    private static final float DOWN = 24.0F;
    private static final float HALF_WIDE = 58.0F;
    /** What its lens does to the picture: the same as in shaders/core/camera.fsh. */
    private static final float BEND_0 = 0.72F;
    private static final float BEND_1 = 0.14F;
    /** How long a tube takes to warm up, in ticks. */
    private static final int WARMS = 32;

    private static final ResourceLocation PICTURE = ReikoCars.id("dynamic/backup_camera");

    @Nullable
    private static ShaderInstance shader;
    /** The world as it's drawn, and what's on the screen. */
    @Nullable
    private static RenderTarget raw;
    @Nullable
    private static RenderTarget shown;
    private static final Eye EYE = new Eye();
    private static boolean broken;

    /** The car whose camera's on, how long it's been on for, and when it last took a picture. */
    @Nullable
    private static CustomCar car;
    private static int on;
    private static long taken;
    private static boolean live;
    private static final ParkingSensors SENSORS = new ParkingSensors();

    private CameraView() {
    }

    /** A camera that can be put anywhere. */
    public static final class Eye extends Camera {
        @Nullable
        private CustomCar of;

        /** It'll want setting up again for the next car. */
        public void forget() {
            of = null;
        }

        void place(Minecraft minecraft, CustomCar car, Vec3 at, float yaw, float pitch, float partialTick) {
            if (of != car) {
                of = car;
                setup(minecraft.level, minecraft.player, true, false, partialTick);
            }
            setRotation(yaw, pitch, 0.0F);
            setPosition(at);
        }
    }

    /** What's on the screen, as a texture. */
    private static final class Shown extends AbstractTexture {
        @Override
        public void load(ResourceManager manager) {
        }

        @Override
        public int getId() {
            return shown == null ? 0 : shown.getColorTextureId();
        }

        @Override
        public void setFilter(boolean blur, boolean mipmap) {
            super.setFilter(true, false);
        }

        @Override
        public void releaseId() {
        }
    }

    public static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ReikoCars.id("camera"), DefaultVertexFormat.POSITION_TEX), loaded -> shader = loaded);
        } catch (IOException e) {
            ReikoCars.LOGGER.error("The backup camera's shader is missing", e);
        }
    }

    // ---- on and off, and the beeping ----

    static void tick(Minecraft minecraft) {
        CustomCar now = WiringClient.inFront(minecraft);
        if (now == null || !now.isPowered(Device.CAMERA)) {
            car = null;
            on = 0;
            live = false;
            EYE.of = null;
            return;
        }
        if (now != car) {
            car = now;
            on = 0;
            live = false;
            SENSORS.deaf();
        }
        on++;
        CustomPart camera = car.build().part(PartSlot.BACKUP_CAMERA);
        Layout.Piece lens = piece(car, true);
        if (lens == null || camera.stat("beeps") <= 0.0F || car.trailer() != null) {
            SENSORS.deaf();
            return;
        }
        SENSORS.tick(car, car.layout().point(lens, 0.0F, 0.0F, 0.0F)[2]);
        if (SENSORS.beeps()) {
            Vec3 at = com.reiko.cars.client.dash.ScreenFace.of(car) != null ? com.reiko.cars.client.dash.ScreenFace.of(car).middle(car) : car.spot().toWorld(car.layout().point(piece(car, false), 0.0F, 1.0F, 0.0F));
            float near = SENSORS.nearest();
            minecraft.level.playLocalSound(at.x, at.y, at.z, ModSounds.SENSOR_BEEP.get(), SoundSource.NEUTRAL, 0.35F, near < ParkingSensors.TOUCHING ? 1.12F : 1.0F, false);
        }
    }

    /** The camera on the car's tail, or the screen on its dash. */
    @Nullable
    private static Layout.Piece piece(CustomCar car, boolean lens) {
        Layout.Piece best = null;
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot == PartSlot.BACKUP_CAMERA) {
                float z = car.layout().point(piece, 0.0F, 0.0F, 0.0F)[2];
                if (best == null || z > car.layout().point(best, 0.0F, 0.0F, 0.0F)[2] == lens) {
                    best = piece;
                }
            }
        }
        return best;
    }

    private static int sees(CustomCar car) {
        return (int) car.build().part(PartSlot.BACKUP_CAMERA).stat("sees");
    }

    /** How big its picture is, in pixels: a tube's is squarer. */
    private static int wide(int sees) {
        return sees == 1 ? 260 : 400;
    }

    private static int high(int sees) {
        return sees == 1 ? 194 : 224;
    }

    // ---- taking the picture ----

    /** Before each frame: takes another, if it's time. */
    public static void beforeFrame(RenderFrameEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        // (On the way out of a world, it's still there for a while, but can't be drawn any more.)
        if (car == null || minecraft.level == null || minecraft.player == null || minecraft.getConnection() == null
                || minecraft.getConnection().getLevel() != minecraft.level || car.isRemoved() || !car.build().has(PartSlot.BACKUP_CAMERA) || minecraft.isPaused()) {
            return;
        }
        int sees = sees(car);
        long now = net.minecraft.Util.getMillis();
        if (sees == 0 || shader == null || now - taken < 1000L / CarsClientConfig.backupCameraPictures()) {
            return;
        }
        taken = now;
        int w = wide(sees);
        int h = high(sees);
        if (shown == null || shown.width != w || shown.height != h) {
            free();
            raw = new TextureTarget(w, h, true, Minecraft.ON_OSX);
            raw.setFilterMode(org.lwjgl.opengl.GL11.GL_LINEAR);
            shown = new TextureTarget(w, h, true, Minecraft.ON_OSX);
            minecraft.getTextureManager().register(PICTURE, new Shown());
        }
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        boolean picture = !broken && CarsClientConfig.backupCameraPicture() && !hasShaderPack();
        if (picture) {
            minecraft.getProfiler().push("reikocars_backup_camera");
            try {
                shoot(minecraft, car, sees, event.getPartialTick(), partialTick);
            } catch (RuntimeException e) {
                broken = true;
                picture = false;
                ReikoCars.LOGGER.error("The backup camera's picture can't be drawn here; it shows its parking sensors instead", e);
            }
            minecraft.getProfiler().pop();
        }
        develop(minecraft, car, sees, picture, partialTick);
        live = true;
        minecraft.getMainRenderTarget().bindWrite(true);
    }

    private static void free() {
        if (raw != null) {
            raw.destroyBuffers();
        }
        if (shown != null) {
            shown.destroyBuffers();
        }
        raw = null;
        shown = null;
    }

    @Nullable
    private static Method packInUse;
    @Nullable
    private static Object iris;
    private static boolean askedForIris;

    /** Whether Iris (or Oculus) has a shader pack on: they draw the world their own way, once a frame. */
    public static boolean hasShaderPack() {
        if (!askedForIris) {
            askedForIris = true;
            if (ModList.get().isLoaded("iris") || ModList.get().isLoaded("oculus")) {
                try {
                    Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    iris = api.getMethod("getInstance").invoke(null);
                    packInUse = api.getMethod("isShaderPackInUse");
                } catch (ReflectiveOperationException e) {
                    ReikoCars.LOGGER.debug("Couldn't ask Iris about its shader pack", e);
                }
            }
        }
        try {
            return packInUse != null && Boolean.TRUE.equals(packInUse.invoke(iris));
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    /** Draws the world from the back of {@code car} into {@link #raw}. Everything it changes for that goes back as it was. */
    private static void shoot(Minecraft minecraft, CustomCar car, int sees, DeltaTracker timer, float partialTick) {
        Layout.Piece lens = piece(car, true);
        PartPicker.Spot spot = new PartPicker.Spot(car.getPosition(partialTick), car.getViewYRot(partialTick), 1.0 / 16.0, 0.0F, 0.0F, car.stance().body(partialTick));
        Vec3 at = spot.toWorld(lens(car.layout(), lens, sees));
        Vec3 way = spot.turned(0.0, -Mth.sin(DOWN * Mth.DEG_TO_RAD), Mth.cos(DOWN * Mth.DEG_TO_RAD)).normalize();
        float yaw = (float) Mth.atan2(-way.x, way.z) * Mth.RAD_TO_DEG;
        float pitch = (float) -Math.asin(way.y) * Mth.RAD_TO_DEG;
        float aspect = (float) raw.width / raw.height;
        take(minecraft, EYE, car, at, yaw, pitch, 2.0F * (float) Math.atan(Math.tan(HALF_WIDE * Mth.DEG_TO_RAD) / aspect), FAR, raw, sees == 3, timer, partialTick);
    }

    /**
     * Draws the world into {@code raw} as {@code eye} sees it from {@code at} by {@code car}, looking that way: {@code tall} radians of it, up and
     * down, out to {@code far} blocks; {@code bright} for one that sees in the dark. Everything it changes for that goes back as it was.
     */
    public static void take(Minecraft minecraft, Eye eye, CustomCar car, Vec3 at, float yaw, float pitch, float tall, float far, RenderTarget raw, boolean bright, DeltaTracker timer,
            float partialTick) {
        GameRenderer game = minecraft.gameRenderer;
        LevelRenderer levels = minecraft.levelRenderer;
        eye.place(minecraft, car, at, yaw, pitch, partialTick);

        RenderTarget main = minecraft.mainRenderTarget;
        float distance = game.renderDistance;
        double x = levels.prevCamX;
        double y = levels.prevCamY;
        double z = levels.prevCamZ;
        double sortedX = levels.xTransparentOld;
        double sortedY = levels.yTransparentOld;
        double sortedZ = levels.zTransparentOld;
        PostChain chain = levels.transparencyChain;
        RenderTarget[] targets = {levels.translucentTarget, levels.itemEntityTarget, levels.particlesTarget, levels.weatherTarget, levels.cloudsTarget};
        boolean panorama = game.isPanoramicMode();
        LightTexture light = game.lightTexture();
        light.updateLightTexture(partialTick);
        int[] pixels = bright ? brighten(light) : null;
        RenderSystem.backupProjectionMatrix();
        Matrix4fStack view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.identity();
        RenderSystem.applyModelViewMatrix();
        try {
            minecraft.mainRenderTarget = raw;
            game.renderDistance = Math.min(far, minecraft.options.getEffectiveRenderDistance() * 16);
            game.setPanoramicMode(true); // (no outlines, and none of Fabulous's layers)
            levels.transparencyChain = null;
            levels.translucentTarget = levels.itemEntityTarget = levels.particlesTarget = levels.weatherTarget = levels.cloudsTarget = null;
            // The game works out what can be seen from where the player is, which is near enough: moving that back and forth would have it start over each time.
            levels.prevCamX = Math.floor(at.x / 8.0);
            levels.prevCamY = Math.floor(at.y / 8.0);
            levels.prevCamZ = Math.floor(at.z / 8.0);
            levels.prevCamRotX = Double.NaN;
            levels.xTransparentOld = at.x;
            levels.yTransparentOld = at.y;
            levels.zTransparentOld = at.z;
            raw.bindWrite(true);
            float aspect = (float) raw.width / raw.height;
            Matrix4f projection = new Matrix4f().perspective(tall, aspect, 0.05F, game.renderDistance * 4.0F);
            Matrix4f turned = new Matrix4f().rotation(eye.rotation().conjugate(new Quaternionf()));
            RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
            levels.prepareCullFrustum(at, turned, new Matrix4f().perspective(tall, aspect, 0.05F, game.renderDistance + 16.0F));
            levels.renderLevel(timer, false, eye, game, light, turned, projection);
        } finally {
            minecraft.mainRenderTarget = main;
            game.renderDistance = distance;
            game.setPanoramicMode(panorama);
            levels.transparencyChain = chain;
            levels.translucentTarget = targets[0];
            levels.itemEntityTarget = targets[1];
            levels.particlesTarget = targets[2];
            levels.weatherTarget = targets[3];
            levels.cloudsTarget = targets[4];
            levels.prevCamX = x;
            levels.prevCamY = y;
            levels.prevCamZ = z;
            levels.prevCamRotX = Double.NaN; // (so it works out again what's in front of the player)
            levels.xTransparentOld = sortedX;
            levels.yTransparentOld = sortedY;
            levels.zTransparentOld = sortedZ;
            if (pixels != null) {
                darken(light, pixels);
            }
            view.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            main.bindWrite(true);
        }
    }

    /** Where the camera looks out from, in the car's pixels: just in front of its glass. */
    private static float[] lens(Layout layout, Layout.Piece lens, int sees) {
        return sees == 1 ? layout.point(lens, 0.0F, 0.75F, 3.3F) : layout.point(lens, 0.0F, 0.0F, 1.2F);
    }

    /** For a camera that sees in the dark: everything's lit at least this much. Says what it was before. */
    private static int[] brighten(LightTexture light) {
        NativeImage pixels = light.lightPixels;
        int[] before = new int[256];
        for (int i = 0; i < 256; i++) {
            int was = before[i] = pixels.getPixelRGBA(i % 16, i / 16);
            int least = 0xA0;
            pixels.setPixelRGBA(i % 16, i / 16, 0xFF000000 | Math.max(was >> 16 & 255, least) << 16 | Math.max(was >> 8 & 255, least) << 8 | Math.max(was & 255, least));
        }
        light.lightTexture.upload();
        return before;
    }

    private static void darken(LightTexture light, int[] before) {
        for (int i = 0; i < 256; i++) {
            light.lightPixels.setPixelRGBA(i % 16, i / 16, before[i]);
        }
        light.lightTexture.upload();
    }

    // ---- and what's on the screen ----

    /** Puts the picture on the screen, as good as the camera is, with the parking lines and the sensors' bars over it. */
    private static void develop(Minecraft minecraft, CustomCar car, int sees, boolean picture, float partialTick) {
        int w = shown.width;
        int h = shown.height;
        shown.setClearColor(0.02F, 0.03F, 0.05F, 1.0F);
        shown.clear(Minecraft.ON_OSX);
        shown.bindWrite(true);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, w, h, 0.0F, -1000.0F, 1000.0F), VertexSorting.ORTHOGRAPHIC_Z);
        Matrix4fStack view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        if (picture) {
            RenderSystem.disableBlend();
            RenderSystem.setShader(() -> shader);
            RenderSystem.setShaderTexture(0, raw.getColorTextureId());
            shader.safeGetUniform("Mode").set((float) sees);
            shader.safeGetUniform("Clock").set((minecraft.level.getGameTime() % 24000L + partialTick) / 20.0F);
            shader.safeGetUniform("Warm").set(Mth.clamp((on + partialTick) / WARMS, 0.0F, 1.0F));
            shader.safeGetUniform("Size").set((float) w, (float) h);
            BufferBuilder all = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            all.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
            all.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 0.0F);
            all.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
            all.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 1.0F);
            BufferUploader.drawWithShader(all.buildOrThrow());
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        GuiGraphics graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
        if (!picture) {
            drawPlan(graphics, w, h, car.build().part(PartSlot.BACKUP_CAMERA).stat("beeps") > 0.0F);
        } else if (sees >= 2 && car.trailer() == null) {
            guide(car, sees, w, h, partialTick);
        }
        if (picture && sees >= 2) {
            bars(graphics, w, h);
            if (sees == 3) {
                graphics.pose().pushPose();
                graphics.pose().scale(2.0F, 2.0F, 1.0F);
                graphics.drawString(minecraft.font, "NV", 5, 5, 0xFF9CFF9C, false);
                graphics.pose().popPose();
            }
        }
        graphics.flush();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        view.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
    }

    /** The lines on the road that show where it's going, bending as it's steered: red close by, then yellow and green. */
    private static void guide(CustomCar car, int sees, int w, int h, float partialTick) {
        Layout layout = car.layout();
        float[] eye = lens(layout, piece(car, true), sees);
        float half = car.frame().width / 2.0F + 1.0F;
        float axle = car.frame().rearAxle;
        float steer = car.steerAngle(partialTick);
        // It turns about a point out to its side, level with its back wheels.
        float about = Math.abs(steer) < 0.01F ? 1.0E6F * Math.signum(steer + 1.0E-9F) : (car.frame().rearAxle - car.frame().frontAxle) / (float) Math.tan(steer);
        BufferBuilder lines = null;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        lines = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int steps = 18;
        float from = 3.0F;
        float to = 62.0F;
        boolean any = false;
        for (int side = -1; side <= 1; side += 2) {
            float[] last = null;
            for (int i = 0; i <= steps; i++) {
                float back = from + (to - from) * i / steps;
                float[] now = seen(path(side * half, back, eye[2], axle, about), eye, w, h);
                if (now != null && last != null) {
                    any |= stroke(lines, last, now, 3.2F, lineColor(back - 1.0F));
                }
                last = now;
            }
        }
        for (float back : new float[] {9.0F, 27.0F, 62.0F}) {
            float[] last = null;
            for (int i = 0; i <= 8; i++) {
                float[] now = seen(path(half * (i / 4.0F - 1.0F), back, eye[2], axle, about), eye, w, h);
                if (now != null && last != null) {
                    any |= stroke(lines, last, now, back < 10.0F ? 3.6F : 2.6F, lineColor(back));
                }
                last = now;
            }
        }
        if (any) {
            BufferUploader.drawWithShader(lines.buildOrThrow());
        }
    }

    private static int lineColor(float back) {
        return back < 10.0F ? 0xFFF0403A : back < 28.0F ? 0xFFF6C83C : 0xFF4CD964;
    }

    /** Where what's {@code x} to the side of the car's tail will be, on the ground, once that's gone {@code back} pixels, turning about ({@code -about}, {@code axle}). */
    private static float[] path(float x, float back, float tail, float axle, float about) {
        float turned = back / about;
        float ax = x + about;
        float az = tail - axle;
        float sin = Mth.sin(turned);
        float cos = Mth.cos(turned);
        if (Math.abs(about) > 1.0E5F) {
            return new float[] {x, 0.0F, tail + back};
        }
        return new float[] {ax * cos - az * sin - about, 0.0F, ax * sin + az * cos + axle};
    }

    /** Where {@code point}, in the car's pixels, is in the picture, through the lens; or null behind it. */
    @Nullable
    private static float[] seen(float[] point, float[] eye, int w, int h) {
        float x = point[0] - eye[0];
        float y = point[1] - eye[1];
        float z = point[2] - eye[2];
        float sin = Mth.sin(DOWN * Mth.DEG_TO_RAD);
        float cos = Mth.cos(DOWN * Mth.DEG_TO_RAD);
        float deep = z * cos - y * sin;
        if (deep < 0.5F) {
            return null;
        }
        float wide = (float) Math.tan(HALF_WIDE * Mth.DEG_TO_RAD);
        float nx = x / (deep * wide);
        float ny = (y * cos + z * sin) / (deep * wide * h / w);
        // Undoes what the shader does: it looks up p * (a + b * |p|^2) at p.
        float r = Mth.sqrt(nx * nx + ny * ny);
        float p = r;
        for (int i = 0; i < 6; i++) {
            p -= (p * (BEND_0 + BEND_1 * p * p) - r) / (BEND_0 + 3.0F * BEND_1 * p * p);
        }
        float k = r < 1.0E-5F ? 1.0F / BEND_0 : p / r;
        return new float[] {(nx * k * 0.5F + 0.5F) * w, (0.5F - ny * k * 0.5F) * h};
    }

    private static boolean stroke(BufferBuilder lines, float[] from, float[] to, float thick, int color) {
        float dx = to[0] - from[0];
        float dy = to[1] - from[1];
        float length = Mth.sqrt(dx * dx + dy * dy);
        if (length < 0.01F) {
            return false;
        }
        float ox = -dy / length * thick / 2.0F;
        float oy = dx / length * thick / 2.0F;
        dx *= 0.5F / length;
        dy *= 0.5F / length;
        lines.addVertex(from[0] - dx + ox, from[1] - dy + oy, 0.0F).setColor(color);
        lines.addVertex(to[0] + dx + ox, to[1] + dy + oy, 0.0F).setColor(color);
        lines.addVertex(to[0] + dx - ox, to[1] + dy - oy, 0.0F).setColor(color);
        lines.addVertex(from[0] - dx - ox, from[1] - dy - oy, 0.0F).setColor(color);
        return true;
    }

    /** Down in the corner of the picture: a bar for each ear that hears something, longer and redder the closer it is. */
    private static void bars(GuiGraphics graphics, int w, int h) {
        if (SENSORS.nearest() >= ParkingSensors.REACH) {
            return;
        }
        int left = w / 2 - 60;
        for (int ear = 0; ear < ParkingSensors.EARS; ear++) {
            float clear = SENSORS.clear[ear];
            int x = left + ear * 31;
            graphics.fill(x, h - 14, x + 27, h - 6, 0x90000000);
            if (clear < ParkingSensors.REACH) {
                int color = 0xFF000000 | ParkingSensors.color(clear);
                graphics.fill(x + 1, h - 13, x + 26, h - 7, color);
            }
        }
    }

    /** With no picture: the back of the car from above, and what's behind it. */
    private static void drawPlan(GuiGraphics graphics, int w, int h, boolean hears) {
        graphics.fill(0, 0, w, h, 0xFF0A1420);
        for (int x = w / 2 % 24; x < w; x += 24) {
            graphics.fill(x, 0, x + 1, h, 0xFF12202E);
        }
        for (int y = 0; y < h; y += 24) {
            graphics.fill(0, y, w, y + 1, 0xFF12202E);
        }
        int mid = w / 2;
        int tail = h / 3;
        graphics.fill(mid - 52, 0, mid + 52, tail, 0xFF9AA7B4);
        graphics.fill(mid - 48, 0, mid + 48, tail - 4, 0xFF27323E);
        graphics.fill(mid - 40, 0, mid + 40, tail - 18, 0xFF3E4C5A);
        graphics.fill(mid - 50, tail - 9, mid - 34, tail - 3, 0xFFE0352F);
        graphics.fill(mid + 34, tail - 9, mid + 50, tail - 3, 0xFFE0352F);
        int step = (h - tail - 20) / 4;
        for (int ear = 0; ear < ParkingSensors.EARS; ear++) {
            float clear = hears ? SENSORS.clear[ear] : ParkingSensors.REACH;
            int x = mid - 64 + ear * 33;
            for (int i = 0; i < 4; i++) {
                float at = (i + 0.5F) / 4.0F * ParkingSensors.REACH;
                boolean lit = clear < ParkingSensors.REACH && at >= clear - 0.4F;
                int y = tail + 10 + i * step;
                graphics.fill(x, y, x + 29, y + step - 7, lit ? 0xFF000000 | ParkingSensors.color(at) : 0xFF1C2B39);
            }
        }
    }

    // ---- on the dash ----

    /** The screen on {@code car}'s dash. Somebody else's only glows: what's on it is their business. */
    public static void drawOnDash(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        if (distance > 12.0 || !car.isPowered(Device.CAMERA) || com.reiko.cars.dash.CarDash.hasScreen(car.build())) { // (that shows it instead)
            return;
        }
        Layout.Piece screen = piece(car, false);
        if (screen == null) {
            return;
        }
        int sees = sees(car);
        boolean own = car == CameraView.car;
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        Layout layout = car.layout();
        if (sees == 0) {
            // Nine lamps: how many are lit is how close it is.
            float near = own ? SENSORS.nearest() : ParkingSensors.REACH;
            int lit = near >= ParkingSensors.REACH ? 0 : near < ParkingSensors.TOUCHING ? 9 : 1 + Math.round((1.0F - (near - ParkingSensors.TOUCHING) / (ParkingSensors.REACH - ParkingSensors.TOUCHING)) * 7.0F);
            VertexConsumer consumer = buffers.getBuffer(Sketch.SOLID);
            for (int i = 0; i < 9; i++) {
                int color = i < 4 ? 0x4CD964 : i < 7 ? 0xF6C83C : 0xF0403A;
                boolean on = i < lit;
                float x = -2.0F + i * 0.45F;
                plate(pose.last(), consumer, layout, screen, x, 1.35F, x + 0.32F, 2.15F, 0.08F, on ? color : Sketch.shade(color, 0.2F), on, light);
            }
        } else {
            float w = sees == 1 ? 3.9F : 5.0F;
            float h = sees == 1 ? 2.9F : 2.8F;
            if (own && live && shown != null) {
                VertexConsumer consumer = buffers.getBuffer(RenderType.text(PICTURE));
                float[][] corners = {{-w / 2, 1.1F, 0.0F, 0.0F}, {w / 2, 1.1F, 1.0F, 0.0F}, {w / 2, 1.1F + h, 1.0F, 1.0F}, {-w / 2, 1.1F + h, 0.0F, 1.0F}};
                for (float[] corner : corners) {
                    float[] at = layout.point(screen, corner[0], corner[1], 0.07F);
                    consumer.addVertex(pose.last(), at[0], at[1], at[2]).setColor(-1).setUv(corner[2], corner[3]).setLight(LightTexture.FULL_BRIGHT);
                }
            } else {
                plate(pose.last(), buffers.getBuffer(Sketch.SOLID), layout, screen, -w / 2, 1.1F, w / 2, 1.1F + h, 0.07F, sees == 3 ? 0x2C5A34 : sees == 1 ? 0x6E7A76 : 0x3A5470, true, light);
            }
        }
        pose.popPose();
    }

    /** Whether there's a picture from {@code of}'s camera to be had now; and how wide that is, against how high. */
    public static boolean isLive(CustomCar of) {
        return of == car && live && shown != null && of.build().has(PartSlot.BACKUP_CAMERA) && sees(of) > 0;
    }

    /** Whether it's on, but only listens. */
    public static boolean isListening(CustomCar of) {
        return of == car && of.build().has(PartSlot.BACKUP_CAMERA) && sees(of) == 0;
    }

    /** Puts the picture, or what the sensors hear if that's all there is, in a box of that size somewhere on a screen. */
    public static void draw(GuiGraphics graphics, float x, float y, float w, float h) {
        graphics.flush();
        if (car == null) {
            return;
        }
        if (sees(car) == 0) {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0.0F);
            graphics.pose().scale(w / 400.0F, h / 224.0F, 1.0F);
            drawPlan(graphics, 400, 224, true);
            graphics.pose().popPose();
            return;
        }
        if (shown == null) {
            return;
        }
        // (As much of it as fits that shape.)
        float shape = w / h * shown.height / shown.width;
        float u = shape < 1.0F ? (1.0F - shape) / 2.0F : 0.0F;
        float v = shape > 1.0F ? (1.0F - 1.0F / shape) / 2.0F : 0.0F;
        RenderSystem.setShaderTexture(0, shown.getColorTextureId());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.disableBlend();
        Matrix4f pose = graphics.pose().last().pose();
        BufferBuilder all = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        all.addVertex(pose, x, y, 0.0F).setUv(u, 1.0F - v);
        all.addVertex(pose, x, y + h, 0.0F).setUv(u, v);
        all.addVertex(pose, x + w, y + h, 0.0F).setUv(1.0F - u, v);
        all.addVertex(pose, x + w, y, 0.0F).setUv(1.0F - u, 1.0F - v);
        BufferUploader.drawWithShader(all.buildOrThrow());
        RenderSystem.enableBlend();
    }

    private static void plate(PoseStack.Pose pose, VertexConsumer consumer, Layout layout, Layout.Piece piece, float x0, float y0, float x1, float y1, float z, int color, boolean lit, int light) {
        for (float[] corner : new float[][] {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}}) {
            float[] at = layout.point(piece, corner[0], corner[1], z);
            consumer.addVertex(pose, at[0], at[1], at[2]).setColor(0xFF000000 | color).setUv(0.5F, 0.5F).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(lit ? LightTexture.FULL_BRIGHT : light).setNormal(pose, 0.0F, lit ? 1.0F : 0.0F, lit ? 0.0F : 1.0F);
        }
    }

    // ---- and in the corner of the player's own screen ----

    /** The same, for whoever'd rather not look down at the dash. */
    public static void drawHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (car == null || minecraft.options.hideGui || com.reiko.cars.client.dash.DashHud.isShowing() || !CarsClientConfig.backupCameraOnScreen() || !car.build().has(PartSlot.BACKUP_CAMERA)) {
            return;
        }
        int sees = sees(car);
        if (sees == 0 ? SENSORS.nearest() >= ParkingSensors.REACH : !live || shown == null) {
            return;
        }
        int w = sees == 0 ? 78 : sees == 1 ? 108 : 150;
        int h = sees == 0 ? 34 : sees == 1 ? 81 : 84;
        int x = 8;
        int y = Math.max(8, graphics.guiHeight() / 2 - h - 6);
        graphics.fill(x - 3, y - 3, x + w + 3, y + h + 3, sees == 1 ? 0xFFD8CDB0 : 0xF016181C);
        graphics.renderOutline(x - 3, y - 3, w + 6, h + 6, 0x60FFFFFF);
        if (sees == 0) {
            graphics.fill(x, y, x + w, y + h, 0xFF0C1218);
            for (int ear = 0; ear < ParkingSensors.EARS; ear++) {
                float clear = SENSORS.clear[ear];
                for (int i = 0; i < 4; i++) {
                    float at = (i + 0.5F) / 4.0F * ParkingSensors.REACH;
                    boolean lit = clear < ParkingSensors.REACH && at >= clear - 0.4F;
                    graphics.fill(x + 4 + ear * 18, y + 4 + i * 7, x + 20 + ear * 18, y + 9 + i * 7, lit ? 0xFF000000 | ParkingSensors.color(at) : 0xFF1C2630);
                }
            }
            return;
        }
        graphics.flush();
        RenderSystem.setShaderTexture(0, PICTURE);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.disableBlend();
        Matrix4f pose = graphics.pose().last().pose();
        BufferBuilder all = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        all.addVertex(pose, x, y, 0.0F).setUv(0.0F, 1.0F);
        all.addVertex(pose, x, y + h, 0.0F).setUv(0.0F, 0.0F);
        all.addVertex(pose, x + w, y + h, 0.0F).setUv(1.0F, 0.0F);
        all.addVertex(pose, x + w, y, 0.0F).setUv(1.0F, 1.0F);
        BufferUploader.drawWithShader(all.buildOrThrow());
        RenderSystem.enableBlend();
        float near = SENSORS.nearest();
        if (near < ParkingSensors.REACH) {
            Component away = Component.translatable("hud.reikocars.camera.away", String.format(java.util.Locale.ROOT, "%.1f", near));
            graphics.drawString(minecraft.font, away, x + w - minecraft.font.width(away) - 3, y + 3, 0xFF000000 | ParkingSensors.color(near), true);
        }
    }
}
