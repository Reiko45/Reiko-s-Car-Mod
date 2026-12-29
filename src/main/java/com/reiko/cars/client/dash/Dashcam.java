package com.reiko.cars.client.dash;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.wiring.CameraView;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The dashcam of the car this player's in: a few pictures a second of the road ahead, the last half minute of which are held on to, and
 * written down in the game's dashcam folder if they ask for that, or if the car hits something. A camera that looks both ways has what's
 * behind in a corner.
 */
public final class Dashcam {
    static final int WIDE = 256;
    static final int HIGH = 144;
    /** How long it goes back, and how much more it takes after a crash, in milliseconds; and how long till it saves another by itself. */
    private static final long HOLDS = 30_000L;
    private static final long AFTER = 3_000L;
    private static final long AGAIN = 20_000L;
    private static final float FAR = 128.0F;
    /** How much it sees, up and down, in degrees. */
    private static final float TALL = 66.0F;
    private static final DateTimeFormatter NAMES = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss");
    private static final ResourceLocation LATEST = ReikoCars.id("dynamic/dashcam");

    /** One picture, 16 bits to a point. */
    private record Frame(long when, short[] pixels) {
    }

    private static final CameraView.Eye AHEAD = new CameraView.Eye();
    private static final CameraView.Eye BEHIND = new CameraView.Eye();
    @Nullable
    private static RenderTarget raw;
    @Nullable
    private static RenderTarget back;
    @Nullable
    private static DynamicTexture latest;
    private static final Deque<Frame> FRAMES = new ArrayDeque<>();
    @Nullable
    private static CustomCar car;
    private static long taken;
    private static long crashed;
    private static long saved;
    private static boolean saving;
    private static boolean broken;

    private Dashcam() {
    }

    // ---- on and off ----

    static void tick(Minecraft minecraft) {
        CustomCar now = minecraft.level != null && minecraft.player != null && minecraft.player.getVehicle() instanceof CustomCar at && at.dash().isRecording() ? at : null;
        if (now != car) {
            car = now;
            AHEAD.forget();
            BEHIND.forget();
            FRAMES.clear();
            crashed = 0L;
        }
        long time = Util.getMillis();
        if (crashed != 0L && time - crashed > AFTER) {
            crashed = 0L;
            if (!FRAMES.isEmpty()) {
                save(true);
            }
        }
    }

    static void forget() {
        car = null;
        FRAMES.clear();
        AHEAD.forget();
        BEHIND.forget();
    }

    /** Whether there's one that's on in the car they're in, and that it can take pictures. */
    static boolean isRecording() {
        return car != null && canSee();
    }

    static boolean canSee() {
        return !broken && CarsClientConfig.dashcamPictures() > 0 && !CameraView.hasShaderPack();
    }

    /** How many seconds of it are held on to. */
    static float seconds() {
        return FRAMES.isEmpty() ? 0.0F : (Util.getMillis() - FRAMES.getFirst().when) / 1000.0F;
    }

    static boolean isSaving() {
        return saving;
    }

    /** The car they're in has hit something. */
    static void crashed(CarEntity what) {
        long now = Util.getMillis();
        if (what == car && crashed == 0L && CarsClientConfig.dashcamSavesCrashes() && now - saved > AGAIN && canSee()) {
            crashed = now;
        }
    }

    // ---- taking pictures ----

    static void beforeFrame(Minecraft minecraft, DeltaTracker timer, float partialTick) {
        long now = Util.getMillis();
        if (car == null || car.isRemoved() || minecraft.isPaused() || !canSee() || now - taken < 1000L / CarsClientConfig.dashcamPictures() || !car.build().has(PartSlot.DASHCAM)) {
            return;
        }
        Layout.Piece piece = ScreenFace.piece(car, PartSlot.DASHCAM);
        if (piece == null) {
            return;
        }
        taken = now;
        minecraft.getProfiler().push("reikocars_dashcam");
        try {
            CustomPart part = car.build().part(PartSlot.DASHCAM);
            boolean both = part.stat("records") > 1.0F;
            if (raw == null) {
                raw = new TextureTarget(WIDE, HIGH, true, Minecraft.ON_OSX);
                back = new TextureTarget(WIDE / 2, HIGH / 2, true, Minecraft.ON_OSX);
                latest = new DynamicTexture(WIDE, HIGH, false);
                latest.setFilter(true, false);
                minecraft.getTextureManager().register(LATEST, latest);
            }
            PartPicker.Spot spot = new PartPicker.Spot(car.getPosition(partialTick), car.getViewYRot(partialTick), 1.0 / 16.0, 0.0F, 0.0F, car.stance().body(partialTick));
            shoot(minecraft, spot, piece, AHEAD, raw, false, timer, partialTick);
            if (both) {
                shoot(minecraft, spot, piece, BEHIND, back, true, timer, partialTick);
            }
            Offscreen.draw(raw, WIDE, HIGH, graphics -> stamp(minecraft, graphics, both));
            keep(now);
        } catch (RuntimeException e) {
            broken = true;
            ReikoCars.LOGGER.error("The dashcam can't take pictures here", e);
        }
        minecraft.getProfiler().pop();
        minecraft.getMainRenderTarget().bindWrite(true);
    }

    private static void shoot(Minecraft minecraft, PartPicker.Spot spot, Layout.Piece piece, CameraView.Eye eye, RenderTarget into, boolean behind, DeltaTracker timer, float partialTick) {
        float side = behind ? 1.0F : -1.0F;
        Vec3 at = spot.toWorld(car.layout().point(piece, 0.0F, 1.3F, side * 1.6F));
        Vec3 way = spot.turned(0.0, behind ? -0.10 : -0.05, side).normalize();
        float yaw = (float) Mth.atan2(-way.x, way.z) * Mth.RAD_TO_DEG;
        float pitch = (float) -Math.asin(way.y) * Mth.RAD_TO_DEG;
        CameraView.take(minecraft, eye, car, at, yaw, pitch, TALL * Mth.DEG_TO_RAD, FAR, into, false, timer, partialTick);
    }

    /** The day, how fast, and where, along the bottom of it. */
    private static void stamp(Minecraft minecraft, GuiGraphics graphics, boolean both) {
        if (both) {
            graphics.fill(WIDE - 86, 5, WIDE - 4, 53, 0xFF101418);
            graphics.flush();
            blit(graphics, back, WIDE - 85, 6, 80, 46);
        }
        graphics.fill(0, HIGH - 13, WIDE, HIGH, 0x90000000);
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        String speed = Math.round(Math.abs(car.displaySpeed()) * unit.perBlockPerTick) + " " + Component.translatable(unit.translationKey).getString();
        graphics.drawString(minecraft.font, LocalDateTime.now().format(STAMP), 4, HIGH - 10, 0xFFFFE9A8, false);
        String where = car.getBlockX() + ", " + car.getBlockZ();
        graphics.drawString(minecraft.font, speed, 122, HIGH - 10, 0xFFFFFFFF, false);
        graphics.drawString(minecraft.font, where, WIDE - 4 - minecraft.font.width(where), HIGH - 10, 0xFFCAD3DD, false);
        if (crashed != 0L) {
            graphics.drawString(minecraft.font, Component.translatable("dash.reikocars.camera.impact"), 4, 5, 0xFFFF5A4F, false);
        }
    }

    /** All of a picture that's been drawn on. */
    static void blit(GuiGraphics graphics, RenderTarget from, float x, float y, float w, float h) {
        RenderSystem.setShaderTexture(0, from.getColorTextureId());
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
        RenderSystem.disableBlend();
        org.joml.Matrix4f pose = graphics.pose().last().pose();
        var all = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
        all.addVertex(pose, x, y, 0.0F).setUv(0.0F, 1.0F);
        all.addVertex(pose, x, y + h, 0.0F).setUv(0.0F, 0.0F);
        all.addVertex(pose, x + w, y + h, 0.0F).setUv(1.0F, 0.0F);
        all.addVertex(pose, x + w, y, 0.0F).setUv(1.0F, 1.0F);
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(all.buildOrThrow());
        RenderSystem.enableBlend();
    }

    private static void keep(long now) {
        NativeImage image = latest.getPixels();
        RenderSystem.bindTexture(raw.getColorTextureId());
        image.downloadTexture(0, true);
        image.flipY();
        latest.upload();
        short[] pixels = new short[WIDE * HIGH];
        for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < WIDE; x++) {
                int color = image.getPixelRGBA(x, y);
                pixels[y * WIDE + x] = Gif.pack(x, y, color & 255, color >> 8 & 255, color >> 16 & 255);
            }
        }
        FRAMES.addLast(new Frame(now, pixels));
        while (now - FRAMES.getFirst().when > HOLDS) {
            FRAMES.removeFirst();
        }
    }

    /** The last picture it took, in a box of that size. */
    static void show(Canvas canvas, float x, float y, float w, float h) {
        if (latest != null && !FRAMES.isEmpty()) {
            Clip.draw(canvas, LATEST, x, y, w, h);
        }
    }

    // ---- writing it down ----

    static Path folder() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("dashcam");
    }

    /** Writes down what it's held on to, off to one side. */
    static void save(boolean crash) {
        if (saving || FRAMES.isEmpty()) {
            return;
        }
        List<Frame> frames = new ArrayList<>(FRAMES);
        saving = true;
        saved = Util.getMillis();
        DashClient.sound(ModSounds.DASHCAM_SAVES.get(), 1.0F, 0.5F);
        Path file = folder().resolve(LocalDateTime.now().format(NAMES) + (crash ? "_crash" : "") + ".gif");
        Util.ioPool().execute(() -> {
            boolean done = false;
            try {
                Files.createDirectories(file.getParent());
                Path fresh = file.resolveSibling(file.getFileName() + ".new");
                try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(fresh))) {
                    Gif.Colors colors = new Gif.Colors(frames.stream().map(Frame::pixels).toList());
                    Gif.start(out, colors, WIDE, HIGH);
                    for (int i = 0; i < frames.size(); i++) {
                        long stays = i + 1 < frames.size() ? frames.get(i + 1).when - frames.get(i).when : 1500L;
                        Gif.picture(out, colors, frames.get(i).pixels, WIDE, HIGH, (int) Mth.clamp(stays / 10L, 2L, 200L));
                    }
                    Gif.end(out);
                }
                Files.move(fresh, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                done = true;
            } catch (IOException e) {
                ReikoCars.LOGGER.error("Couldn't save what the dashcam saw to {}", file, e);
            }
            boolean kept = done;
            Minecraft.getInstance().execute(() -> kept(file, kept));
        });
    }

    private static void kept(Path file, boolean done) {
        saving = false;
        Minecraft minecraft = Minecraft.getInstance();
        if (!done) {
            DashClient.say(Icon.CAMERA, Component.translatable("dash.reikocars.camera.not_saved"));
            return;
        }
        DashClient.DASHCAM.look();
        DashClient.say(Icon.CAMERA, Component.translatable("dash.reikocars.camera.saved"));
        if (minecraft.player != null) {
            Component name = Component.literal(file.getFileName().toString()).withStyle(style -> style.withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file.toAbsolutePath().toString())));
            minecraft.player.displayClientMessage(Component.translatable("dash.reikocars.camera.saved_as", name), false);
        }
    }

    /** "Dec 29, 6:31 PM" for a file of its. */
    static String when(Path file) {
        String name = file.getFileName().toString();
        try {
            LocalDateTime at = LocalDateTime.parse(name.substring(0, 19), NAMES);
            return at.format(DateTimeFormatter.ofPattern(DashClient.isMetric() ? "d MMM HH:mm" : "MMM d, h:mm a", Locale.ROOT));
        } catch (RuntimeException e) {
            return name;
        }
    }
}
