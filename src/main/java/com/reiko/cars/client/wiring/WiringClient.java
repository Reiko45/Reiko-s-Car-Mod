package com.reiko.cars.client.wiring;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.client.ReikoCarsClient;
import com.reiko.cars.client.drift.TireSmokeParticle;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.WiringPayload;
import com.reiko.cars.registry.ModParticles;
import com.reiko.cars.wiring.CarWiring;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A wired car on the player's side: flipping its switches, with the mouse on the panel itself or with the switches' key and a number;
 * telling the server what the driver's feet are doing; and the horns, smoke and bubbles that come of it, from every car around.
 */
public final class WiringClient {
    /** Where the switches' key does anything: in the front seats of a car that has some. */
    private static final IKeyConflictContext BY_THE_SWITCHES = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return Minecraft.getInstance().screen == null && inFront(Minecraft.getInstance()) instanceof CustomCar car && Wiring.switches(car) > 0;
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this || other == KeyConflictContext.IN_GAME;
        }
    };

    public static final KeyMapping SWITCHES = new KeyMapping("key.reikocars.switches", BY_THE_SWITCHES, InputConstants.Type.KEYSYM, InputConstants.KEY_BACKSLASH,
            "key.categories.reikocars");

    /** How far off its smoke and bubbles are still worth making, and how near they're as thick as they get. */
    private static final double FAR = 80.0;

    /** What the server was last told the driver's doing, and in which car. */
    private static int told;
    @Nullable
    private static CustomCar toldCar;
    /** The switches held down from here, a bit for each, that spring back when they're let go: with the keys, and with the mouse. */
    private static int keysHold;
    private static int mouseHolds = -1;
    /** Whether the use key's still down from working something in the car: that's not to be done over and over. */
    private static boolean worked;
    /** What they're looking at in the car: see {@link PanelView#aim}. */
    private static int aimed = PanelView.NOTHING;

    private WiringClient() {
    }

    /** The custom car we're in the front of, or null. */
    @Nullable
    public static CustomCar inFront(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || !(player.getVehicle() instanceof CustomCar car)) {
            return null;
        }
        int seat = car.seatOf(player);
        return seat == 0 || seat == 1 ? car : null;
    }

    /** Whether the switches' key is down, with switches for it to work. */
    public static boolean isHandy() {
        return SWITCHES.isDown();
    }

    /** What's being looked at in the car we're in, or {@link PanelView#NOTHING}. */
    static int aimed() {
        return aimed;
    }

    /** On its panel, at its fuse box, or on a dashboard of somebody's own. */
    private static int aim(CustomCar car, LocalPlayer player) {
        int at = PanelView.aim(car, player.getEyePosition(), player.getViewVector(1.0F));
        int grip = com.reiko.cars.client.grips.GripHands.aim(car, player.getEyePosition(), player.getViewVector(1.0F));
        if (grip != com.reiko.cars.client.grips.GripHands.NOTHING) { // (a steering wheel of somebody's own is in front of the lot)
            return com.reiko.cars.client.grips.GripHands.wire(car, grip);
        }
        return at != PanelView.NOTHING ? at : com.reiko.cars.client.dashboard.DashHands.aimWire(car, player.getEyePosition(), player.getViewVector(1.0F));
    }

    // ---- every tick ----

    /** Before the game's own keys are looked at, or the hotbar'd have the numbers. */
    public static void tick(Minecraft minecraft) {
        CustomCar car = inFront(minecraft);
        if (!minecraft.options.keyUse.isDown()) {
            worked = false;
            if (mouseHolds >= 0) {
                letGo(car, mouseHolds);
                mouseHolds = -1;
            }
        }
        aimed = car == null || minecraft.screen != null || !minecraft.options.getCameraType().isFirstPerson() ? PanelView.NOTHING
                : aim(car, minecraft.player);
        keys(minecraft, car);
        pedals(minecraft);
        CameraView.tick(minecraft);
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            GadgetSound.forget(minecraft.level == null);
            return;
        }
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof CustomCar other && other.distanceToSqr(minecraft.player) < 128.0 * 128.0) {
                GadgetSound.hear(minecraft, other);
                if (other.isPowered(Device.SMOKE)) {
                    smoke(minecraft, other);
                }
            }
        }
    }

    private static void keys(Minecraft minecraft, @Nullable CustomCar car) {
        int down = 0;
        if (car != null && SWITCHES.isDown()) {
            for (int i = 0; i < Wiring.switches(car); i++) {
                boolean pressed = false;
                boolean held;
                if (i < 9) {
                    while (minecraft.options.keyHotbarSlots[i].consumeClick()) {
                        pressed = true;
                    }
                    held = minecraft.options.keyHotbarSlots[i].isDown();
                } else {
                    held = InputConstants.isKeyDown(minecraft.getWindow().getWindow(), InputConstants.KEY_0);
                    pressed = held && !zeroHeld;
                    zeroHeld = held;
                }
                if (pressed) {
                    press(car, i);
                    keysHold |= car.wiring().springs(i) ? 1 << i : 0;
                }
                down |= held ? 1 << i : 0;
            }
        }
        int gone = keysHold & ~down;
        for (int i = 0; gone != 0 && i < Source.SWITCHES; i++) {
            if ((gone & 1 << i) != 0) {
                letGo(car, i);
            }
        }
        keysHold &= down;
    }

    private static boolean zeroHeld;

    private static void press(CustomCar car, int index) {
        PacketDistributor.sendToServer(new WiringPayload(car.getId(), WiringPayload.PRESS, index));
    }

    private static void letGo(@Nullable CustomCar car, int index) {
        if (car != null) { // (once they're out of it, the switch comes back by itself)
            PacketDistributor.sendToServer(new WiringPayload(car.getId(), WiringPayload.RELEASE, index));
        }
    }

    /** What the driver's feet and thumb are doing, for the circuits that go by that. */
    private static void pedals(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        CustomCar car = player != null && player.getVehicle() instanceof CustomCar at && at.getControllingPassenger() == player ? at : null;
        if (car == null) {
            toldCar = null;
            return;
        }
        Input input = player.input;
        double speed = car.displaySpeed();
        boolean byHand = car.shiftsByHand();
        boolean backward = byHand ? car.gearbox().gear() < 0 : speed < -0.01 || input.down && speed < 0.02;
        boolean braking = input.jumping || (byHand ? input.down : input.down && speed > 0.02 || input.up && speed < -0.02);
        int doing = (braking ? CarWiring.BRAKE : 0) | (backward ? CarWiring.REVERSE : 0) | (ReikoCarsClient.HORN.isDown() || com.reiko.cars.client.grips.GripHands.isHonking() ? CarWiring.HORN : 0);
        if (car != toldCar || doing != told) {
            toldCar = car;
            told = doing;
            PacketDistributor.sendToServer(new WiringPayload(car.getId(), WiringPayload.PEDALS, doing));
        }
    }

    // ---- with the mouse ----

    /** In the front seats, the use key goes to the switch or the fuse box that's being looked at. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = event.isUseItem() ? inFront(minecraft) : null;
        if (car == null || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        int at = aim(car, minecraft.player);
        if (worked || at != PanelView.NOTHING) {
            event.setCanceled(true);
            event.setSwingHand(!worked && event.getHand() == InteractionHand.MAIN_HAND);
        }
        if (worked || at == PanelView.NOTHING || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        worked = true;
        if (at == PanelView.FUSE_BOX) {
            WiringScreen.open(car);
            return;
        }
        press(car, at);
        mouseHolds = car.wiring().springs(at) ? at : -1;
    }

    // ---- smoke and bubbles ----

    private static void smoke(Minecraft minecraft, CustomCar car) {
        CustomPart maker = car.build().part(PartSlot.SMOKE_MAKER);
        double away = Math.sqrt(car.distanceToSqr(minecraft.gameRenderer.getMainCamera().getPosition()));
        if (away > FAR) {
            return;
        }
        ParticleStatus most = minecraft.options.particles().get();
        boolean bubbles = maker.is("smoke_bubbles");
        if (most == ParticleStatus.MINIMAL && maker.stat("hides") <= 0.0F) {
            return;
        }
        // (Farther off, there's as much of it in fewer puffs.)
        float share = (most == ParticleStatus.ALL ? 1.0F : most == ParticleStatus.DECREASED ? 0.4F : 0.25F) * (float) Math.min(1.0, 24.0 / Math.max(1.0, away));
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot != PartSlot.SMOKE_MAKER) {
                continue;
            }
            switch (maker.id()) {
                case "smoke_machine" -> nozzles(minecraft, car, piece, 1.7F, -0.85F, 0.8F, 2.4F * share, Puff.COLORED);
                case "smoke_screen" -> nozzles(minecraft, car, piece, 3.1F, -0.75F, 0.9F, 3.4F * share, Puff.THICK);
                case "smoke_fog" -> nozzles(minecraft, car, piece, 4.3F, -0.95F, 0.3F, 2.2F * share, Puff.LOW);
                default -> nozzles(minecraft, car, piece, 0.0F, -1.0F, -0.1F, (bubbles ? 1.6F : 1.0F) * share, Puff.BUBBLE);
            }
        }
    }

    private enum Puff {
        COLORED, THICK, LOW, BUBBLE
    }

    /** {@code some} puffs from either side of a smoke maker, {@code x} out from its middle; or from there, if that's 0. */
    private static void nozzles(Minecraft minecraft, CustomCar car, Layout.Piece piece, float x, float y, float z, float some, Puff puff) {
        RandomSource random = minecraft.level.random;
        Vec3 way = car.position().subtract(car.xo, car.yo, car.zo);
        Vec3 back = car.forward().scale(-1.0);
        Vec3 side = new Vec3(-back.z, 0.0, back.x);
        for (int nozzle = x == 0.0F ? 1 : 0; nozzle < 2; nozzle++) {
            int count = (int) some + (random.nextFloat() < some % 1.0F ? 1 : 0);
            for (int i = 0; i < count; i++) {
                float across = puff == Puff.LOW ? (random.nextFloat() * 2.0F - 1.0F) * x : nozzle == 0 ? -x : x;
                Vec3 at = car.spot().toWorld(car.layout().point(piece, across, y, z));
                double ago = (i + random.nextDouble()) / count;
                double over = way.length() < 0.02 ? 0.0 : ago;
                at = at.subtract(way.scale(over));
                double above = Math.max(0.05, at.y - car.getY());
                Vec3 out = switch (puff) {
                    case COLORED -> back.scale(0.09 + random.nextDouble() * 0.17).add(way.scale(0.35)).add(side.scale(random.nextGaussian() * 0.03));
                    case THICK -> back.scale(0.12 + random.nextDouble() * 0.10).add(way.scale(0.25)).add(side.scale(random.nextGaussian() * 0.05));
                    case LOW -> back.scale(random.nextGaussian() * 0.06).add(side.scale((random.nextDouble() - 0.5) * 0.26)).add(way.scale(0.15));
                    case BUBBLE -> back.scale(0.06 + random.nextDouble() * 0.10).add(side.scale(random.nextGaussian() * 0.03)).add(way.scale(0.5));
                };
                double up = switch (puff) {
                    case COLORED -> 0.01 + random.nextDouble() * 0.045;
                    case THICK -> 0.02 + random.nextDouble() * 0.03;
                    case LOW -> -0.01;
                    case BUBBLE -> 0.05 + random.nextDouble() * 0.06;
                };
                var made = minecraft.particleEngine.createParticle(puff == Puff.BUBBLE ? ModParticles.SOAP_BUBBLE.get() : ModParticles.TIRE_SMOKE.get(),
                        at.x, at.y, at.z, out.x + random.nextGaussian() * 0.008, up, out.z + random.nextGaussian() * 0.008);
                if (!(made instanceof TireSmokeParticle smoke)) {
                    continue;
                }
                float shade = (puff == Puff.LOW ? 0.9F : 0.72F) + random.nextFloat() * (puff == Puff.LOW ? 0.1F : 0.28F); // (or a cloud of it would be one flat patch)
                switch (puff) {
                    case COLORED -> {
                        int color = car.build().get(PartSlot.SMOKE_MAKER).color();
                        smoke.like(0.10F, 1.35F, 0.5F, 85, 0.010F, above).setColor((color >> 16 & 255) / 255.0F * shade, (color >> 8 & 255) / 255.0F * shade, (color & 255) / 255.0F * shade);
                    }
                    case THICK -> smoke.like(0.16F, 2.7F, 0.7F, 150, 0.006F, above).setColor(0.62F * shade, 0.63F * shade, 0.66F * shade);
                    default -> smoke.like(0.22F, 1.6F, 0.42F, 130, -0.012F, above + 0.08).setColor(0.94F * shade, 0.96F * shade, shade);
                }
            }
        }
    }
}
