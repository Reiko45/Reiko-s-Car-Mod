package com.reiko.cars.client.dash;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.wiring.CameraView;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.client.wiring.WiringClient;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dash.DashInbox;
import com.reiko.cars.gps.GpsMath;
import com.reiko.cars.network.DashPayload;
import com.reiko.cars.network.PhonePayload;
import com.reiko.cars.registry.ModSounds;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The screen on the dash of the car this player's in the front of: what's on it, drawn on to a picture that goes on the dash, or as big as
 * their own screen if they want it that way. What they have on it is their own: whoever's next to them has theirs.
 */
public final class DashClient {
    /** Where its key does anything: in the front seats of a car that has one. */
    private static final IKeyConflictContext BY_THE_SCREEN = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.screen == null && WiringClient.inFront(minecraft) instanceof CustomCar at && at.build().has(PartSlot.DASH_SCREEN);
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this || other == KeyConflictContext.IN_GAME;
        }
    };

    public static final KeyMapping KEY = new KeyMapping("key.reikocars.dash_screen", BY_THE_SCREEN, InputConstants.Type.KEYSYM, InputConstants.KEY_O, "key.categories.reikocars");

    private static final ResourceLocation PICTURE = ReikoCars.id("dynamic/dash_screen");
    /** How often what's on the dash is drawn, in milliseconds. */
    private static final long EVERY = 50L;
    private static final long TOAST = 4500L;

    static final MapApp MAP = new MapApp();
    static final PhoneApp PHONE = new PhoneApp();
    static final MusicApp MUSIC = new MusicApp();
    static final DashcamApp DASHCAM = new DashcamApp();

    /** What there is on it. */
    public enum Page {
        HOME(Icon.CAR, new HomeApp()), MAP(Icon.MAP, DashClient.MAP), PHONE(Icon.PHONE, DashClient.PHONE), MUSIC(Icon.MUSIC, DashClient.MUSIC), CAMERA(Icon.CAMERA, DashClient.DASHCAM),
        DRIVE(Icon.WHEEL, new DriveApp());

        final Icon icon;
        final App app;

        Page(Icon icon, App app) {
            this.icon = icon;
            this.app = app;
        }

        /** Whether it's any use in {@code car}: there's nothing to see on the last one unless something helps with the driving. */
        boolean isFor(CustomCar car) {
            return this != DRIVE || car.assists().any();
        }
    }

    @Nullable
    private static RenderTarget picture;
    @Nullable
    private static Canvas canvas;
    private static long drawn;
    private static boolean broken;

    /** The car whose screen's on, and which page it's at. */
    @Nullable
    private static CustomCar car;
    private static Page page = Page.HOME;
    /** Where on it they're looking, or null; and whether the use key's still down from a tap. */
    @Nullable
    private static float[] aimed;
    private static boolean tapped;

    @Nullable
    private static Component toast;
    private static Icon toastIcon = Icon.PIN;
    private static long toastTill;

    private DashClient() {
    }

    /** News from the server comes here. */
    public static void listen() {
        DashInbox.phone = PHONE::receive;
        DashInbox.text = PHONE::receive;
        DashInbox.contacts = PHONE::receive;
        DashInbox.place = MAP::receive;
        DashInbox.crash = Dashcam::crashed;
    }

    /** What's on the picture, as a texture. */
    private static final class Shown extends AbstractTexture {
        @Override
        public void load(ResourceManager manager) {
        }

        @Override
        public int getId() {
            return picture == null ? 0 : picture.getColorTextureId();
        }

        @Override
        public void setFilter(boolean blur, boolean mipmap) {
            super.setFilter(true, false);
        }

        @Override
        public void releaseId() {
        }
    }

    // ---- what the rest of it asks ----

    /** The car whose screen this player has in front of them, if it's on. */
    @Nullable
    public static CustomCar car() {
        return car;
    }

    public static Page page() {
        return page;
    }

    public static void show(Page to) {
        page = to;
        if (car != null) {
            to.app.opened(car);
        }
    }

    static void send(DashPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    static void sound(SoundEvent sound, float pitch, float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    /** A line across the top of it for a few seconds; or by the hotbar, if it isn't on. */
    static void say(Icon icon, Component text) {
        toast = text;
        toastIcon = icon;
        toastTill = Util.getMillis() + TOAST;
        if (car == null) {
            Minecraft.getInstance().gui.setOverlayMessage(text, false);
        }
    }

    /** Asks what to call something, if it's as big as the screen and there's a way to type; if not, it's called {@code usual}. */
    static void name(Component title, String usual, Consumer<String> then) {
        if (Minecraft.getInstance().screen instanceof DashBigScreen big) {
            big.ask(title, usual, then);
        } else {
            then.accept(usual);
        }
    }

    public static boolean isMetric() {
        return CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.KMH;
    }

    static String distance(double blocks) {
        return GpsMath.distance(blocks, isMetric());
    }

    /** "2:30", or "14:30" for those who go by kilometers. */
    static String clock(Level level) {
        long minutes = Math.floorMod(level.getDayTime() + 6000L, 24000L) * 60L / 1000L;
        long hour = minutes / 60L;
        return (isMetric() ? hour : hour % 12L == 0L ? 12L : hour % 12L) + ":" + (minutes % 60L < 10L ? "0" : "") + minutes % 60L;
    }

    // ---- every tick ----

    public static void tick(Minecraft minecraft) {
        CustomCar now = minecraft.level == null ? null : WiringClient.inFront(minecraft);
        if (now != null && (!now.build().has(PartSlot.DASH_SCREEN) || !now.dash().isOn())) {
            now = null;
        }
        if (now != car) {
            car = now;
            aimed = null;
            PHONE.reset();
            MAP.leave();
            if (car != null) {
                if (!page.isFor(car)) {
                    page = Page.HOME;
                }
                page.app.opened(car);
            }
        }
        if (!minecraft.options.keyUse.isDown()) {
            tapped = false;
        }
        Dashcam.tick(minecraft);
        if (car == null) {
            while (KEY.consumeClick()) { // (it's there, but there's nothing on it)
                if (WiringClient.inFront(minecraft) != null) {
                    minecraft.gui.setOverlayMessage(Component.translatable("dash.reikocars.off"), false);
                }
            }
            return;
        }
        aimed = minecraft.screen != null || !minecraft.options.getCameraType().isFirstPerson() ? null
                : ScreenFace.of(car.build().part(PartSlot.DASH_SCREEN)).aim(car, minecraft.player.getEyePosition(), minecraft.player.getViewVector(1.0F));
        while (KEY.consumeClick()) {
            if (PHONE.isRinging()) {
                PHONE.answer();
            } else if (minecraft.screen == null) {
                minecraft.setScreen(new DashBigScreen());
            }
        }
        if (minecraft.isPaused()) {
            return;
        }
        for (Page each : Page.values()) {
            each.app.tick(car, each == page);
        }
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        car = null;
        MAP.leave();
        PHONE.reset();
        Waypoints.forget();
        Dashcam.forget();
    }

    // ---- touching it ----

    /** In the front seats, the use key taps what's being looked at on the screen. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.isUseItem() || event.isCanceled() || car == null || !tapped && aimed == null) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(!tapped && event.getHand() == InteractionHand.MAIN_HAND);
        if (!tapped && event.getHand() == InteractionHand.MAIN_HAND) {
            tapped = true;
            tap(aimed[0], aimed[1]);
        }
    }

    /** The wheel, while they're looking at it, turns what's on it. */
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (car != null && aimed != null && event.getScrollDeltaY() != 0.0) {
            event.setCanceled(true);
            page.app.scroll((float) event.getScrollDeltaY());
        }
    }

    static void tap(float x, float y) {
        if (canvas != null && canvas.tap(x, y)) {
            sound(ModSounds.SCREEN_TAP.get(), 1.0F, 0.45F);
        }
    }

    /** Whether they're looking at it. */
    public static boolean isAimedAt() {
        return aimed != null;
    }

    // ---- drawing it ----

    /** Before each frame, if it's time: what's on it. */
    public static void beforeFrame(RenderFrameEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.getConnection() == null || minecraft.getConnection().getLevel() != minecraft.level || broken) {
            return;
        }
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Dashcam.beforeFrame(minecraft, event.getPartialTick(), partialTick);
        if (car == null || car.isRemoved() || !car.build().has(PartSlot.DASH_SCREEN)) {
            return;
        }
        DashBigScreen big = minecraft.screen instanceof DashBigScreen open ? open : null;
        long now = Util.getMillis();
        if (big == null && now - drawn < EVERY) {
            return;
        }
        drawn = now;
        ScreenFace face = ScreenFace.of(car.build().part(PartSlot.DASH_SCREEN));
        int fine = big != null ? Mth.clamp(Mth.ceil(big.size(face) * minecraft.getWindow().getGuiScale()), 2, 8) : Mth.clamp(Math.round(minecraft.getWindow().getHeight() / 540.0F), 2, 4);
        int w = face.across() * fine;
        int h = face.down() * fine;
        if (picture == null || picture.width != w || picture.height != h) {
            if (picture != null) {
                picture.destroyBuffers();
            }
            picture = new TextureTarget(w, h, true, Minecraft.ON_OSX);
            picture.setFilterMode(org.lwjgl.opengl.GL11.GL_LINEAR);
            minecraft.getTextureManager().register(PICTURE, new Shown());
        }
        float[] at = big != null ? big.pointed(face) : aimed;
        minecraft.getProfiler().push("reikocars_dash_screen");
        picture.setClearColor(0.05F, 0.07F, 0.09F, 1.0F);
        picture.clear(Minecraft.ON_OSX);
        try {
            Offscreen.draw(picture, face.across(), face.down(), graphics -> {
                canvas = new Canvas(graphics, face.across(), face.down(), fine, at == null ? -1.0F : at[0], at == null ? -1.0F : at[1], partialTick);
                paint(canvas, car);
            });
        } catch (RuntimeException e) {
            broken = true;
            ReikoCars.LOGGER.error("The dash screen can't be drawn here; it's left dark", e);
        }
        minecraft.getProfiler().pop();
        minecraft.getMainRenderTarget().bindWrite(true);
    }

    private static void paint(Canvas canvas, CustomCar car) {
        if (CameraView.isLive(car) || CameraView.isListening(car)) {
            // Backing up comes before anything else.
            float high = Math.min(canvas.high, canvas.wide * 0.6F);
            CameraView.draw(canvas.graphics, 0.0F, (canvas.high - high) / 2.0F, canvas.wide, high);
            canvas.cover(0.0F, 0.0F, canvas.wide, canvas.high);
        } else {
            App.Room room = canvas.isTall() ? new App.Room(0.0F, 14.0F, canvas.wide, canvas.high - 44.0F) : new App.Room(27.0F, 0.0F, canvas.wide - 27.0F, canvas.high);
            page.app.draw(canvas, room, car);
            dock(canvas, car);
        }
        if (PHONE.isRinging()) {
            PHONE.ringing(canvas);
        }
        toast(canvas);
    }

    /** What's down the side of a wide one, or along the bottom of a tall one: a button for each page, and the time. */
    private static void dock(Canvas canvas, CustomCar car) {
        String time = clock(car.level());
        boolean tall = canvas.isTall();
        if (tall) {
            canvas.fill(0.0F, 0.0F, canvas.wide, 14.0F, 0xFF10161E);
            canvas.fill(0.0F, canvas.high - 30.0F, canvas.wide, 30.0F, 0xFF10161E);
            canvas.cover(0.0F, 0.0F, canvas.wide, 14.0F);
            canvas.cover(0.0F, canvas.high - 30.0F, canvas.wide, 30.0F);
            canvas.text(Component.literal(time), 6.0F, 3.5F, 1.0F, Canvas.WHITE);
            canvas.right(car.getDisplayName(), canvas.wide - 6.0F, 3.5F, 0.9F, Canvas.GRAY);
        } else {
            canvas.fill(0.0F, 0.0F, 27.0F, canvas.high, 0xFF10161E);
            canvas.cover(0.0F, 0.0F, 27.0F, canvas.high);
            canvas.middle(Component.literal(time), 13.5F, 5.0F, 26.0F, 0.85F, Canvas.WHITE);
        }
        int pages = 0;
        for (Page each : Page.values()) {
            pages += each.isFor(car) ? 1 : 0;
        }
        int n = -1;
        for (Page each : Page.values()) {
            if (!each.isFor(car)) {
                continue;
            }
            n++;
            float x = tall ? (n + 0.5F) * canvas.wide / pages : 13.5F;
            float y = tall ? canvas.high - 15.0F : pages > 5 ? 25.5F + n * 20.9F : 28.0F + n * 24.5F;
            if (each == page) {
                canvas.box(x - 11.0F, y - 11.0F, 22.0F, 22.0F, 6.0F, 0xFF23508F);
            } else if (canvas.isPointedAt(x - 12.0F, y - 12.0F, 24.0F, 24.0F)) {
                canvas.box(x - 11.0F, y - 11.0F, 22.0F, 22.0F, 6.0F, Canvas.RAISED);
            }
            canvas.icon(each.icon, x, y, 15.0F, each == page ? Canvas.WHITE : 0xFFB6C1CE);
            if (each == Page.PHONE && PHONE.state() != PhonePayload.NOTHING) {
                Strokes.circle(canvas.graphics, x + 8.0F, y - 8.0F, 3.0F, Canvas.GREEN);
            } else if (each == Page.CAMERA && Dashcam.isRecording() && Util.getMillis() / 700L % 2L == 0L) {
                Strokes.circle(canvas.graphics, x + 8.0F, y - 8.0F, 3.0F, Canvas.RED);
            }
            canvas.tappable(x - 12.0F, y - 12.0F, 24.0F, 24.0F, () -> show(each));
        }
    }

    private static void toast(Canvas canvas) {
        long left = toastTill - Util.getMillis();
        if (toast == null || left <= 0L) {
            return;
        }
        canvas.flush();
        float in = Math.min(1.0F, Math.min(left, TOAST - left) / 180.0F);
        float wide = Math.min(canvas.wide - 12.0F, canvas.width(toast, 0.9F) + 28.0F);
        float x = (canvas.wide - wide) / 2.0F;
        float y = -20.0F + 25.0F * in;
        canvas.box(x - 1.0F, y - 1.0F, wide + 2.0F, 20.0F, 7.0F, 0xFF0A0E13);
        canvas.box(x, y, wide, 18.0F, 6.0F, 0xFF2F3D4F);
        canvas.icon(toastIcon, x + 11.0F, y + 9.0F, 12.0F, Canvas.WHITE);
        canvas.fit(toast, x + 21.0F, y + 5.5F, wide - 25.0F, 0.9F, Canvas.WHITE);
        canvas.tappable(x, y, wide, 18.0F, () -> toastTill = 0L);
    }

    @Nullable
    static ResourceLocation picture() {
        return picture == null || broken ? null : PICTURE;
    }

    /** On {@code of}'s dash. Somebody else's only glows: what's on it is their business. And its alarm's little red light. */
    public static void draw(CustomCar of, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        if (distance > 32.0) {
            return;
        }
        Layout.Piece screen = of.build().has(PartSlot.DASH_SCREEN) && of.dash().isOn() ? ScreenFace.piece(of, PartSlot.DASH_SCREEN) : null;
        Layout.Piece alarm = AlarmLamp.isLit(of, partialTick) ? AlarmLamp.piece(of) : null;
        if (screen == null && alarm == null) {
            return;
        }
        pose.pushPose();
        PanelView.toLayout(of, partialTick, pose);
        if (alarm != null) {
            AlarmLamp.draw(of, alarm, pose.last(), buffers, distance);
        }
        if (screen != null) {
            float[][] corners = ScreenFace.of(of.build().part(PartSlot.DASH_SCREEN)).corners(of.layout(), screen);
            if (of == car && picture() != null) {
                VertexConsumer consumer = buffers.getBuffer(RenderType.text(PICTURE));
                for (float[] corner : corners) {
                    consumer.addVertex(pose.last(), corner[0], corner[1], corner[2]).setColor(-1).setUv(corner[3], corner[4]).setLight(LightTexture.FULL_BRIGHT);
                }
            } else {
                VertexConsumer consumer = buffers.getBuffer(AlarmLamp.SOLID);
                for (float[] corner : corners) {
                    consumer.addVertex(pose.last(), corner[0], corner[1], corner[2]).setColor(corner[4] > 0.5F ? 0xFF35608C : 0xFF1B3350).setUv(0.5F, 0.5F)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0.0F, 1.0F, 0.0F);
                }
            }
        }
        pose.popPose();
    }
}
