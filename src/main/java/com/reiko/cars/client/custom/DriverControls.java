package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Stance;
import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.network.GearboxPayload;
import com.reiko.cars.network.StancePayload;
import java.util.List;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What there is to do at the wheel of a custom car besides driving it: shifting, for one with a manual gearbox, raising, dropping,
 * leaning and bouncing one on air suspension or hydraulics, and opening what opens on it.
 */
public final class DriverControls {
    /** Where these keys do anything: at the wheel of a car that has what they work, so they can be other things everywhere else. */
    private enum AtTheWheel implements IKeyConflictContext {
        GEARS, SUSPENSION, TOP, LIGHTS, WING, ENGINE, VALVE, DRIVE, REGEN;

        @Override
        public boolean isActive() {
            CustomCar car = driving(Minecraft.getInstance());
            return car != null && Minecraft.getInstance().screen == null && switch (this) {
                case GEARS -> car.stats().gears > 0;
                case SUSPENSION -> car.stance().moves();
                case TOP -> car.openings().has(Leaf.Opens.TOP);
                case LIGHTS -> car.openings().has(Leaf.Opens.LIGHT_L);
                case WING -> car.openings().has(Leaf.Opens.WING);
                case ENGINE -> !car.isElectric();
                case VALVE -> car.hasValve();
                case DRIVE -> car.electricDrive().stats() != null;
                case REGEN -> car.electricDrive().isElectrified();
            };
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other instanceof AtTheWheel;
        }
    }

    /** Where the door key does anything: in a custom car with a door by you, or looking at something on one that opens. */
    private static final IKeyConflictContext BY_A_DOOR = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.screen == null && minecraft.player != null
                    && (minecraft.player.getVehicle() instanceof CustomCar car ? !car.carType().isLittle() : HandTools.opens(minecraft) != null);
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this || other instanceof AtTheWheel;
        }
    };

    public static final KeyMapping SHIFT_UP = key("shift_up", InputConstants.KEY_X, AtTheWheel.GEARS);
    public static final KeyMapping SHIFT_DOWN = key("shift_down", InputConstants.KEY_Z, AtTheWheel.GEARS);
    public static final KeyMapping CLUTCH = key("clutch", InputConstants.KEY_C, AtTheWheel.GEARS);
    public static final KeyMapping SHIFTING = key("shifting", InputConstants.KEY_J, AtTheWheel.GEARS);
    public static final KeyMapping SUSPENSION = key("suspension", InputConstants.KEY_V, AtTheWheel.SUSPENSION);
    public static final KeyMapping BOUNCE = key("bounce", InputConstants.KEY_B, AtTheWheel.SUSPENSION);
    public static final KeyMapping DOOR = key("door", InputConstants.KEY_O, BY_A_DOOR);
    public static final KeyMapping TOP = key("top", InputConstants.KEY_U, AtTheWheel.TOP);
    public static final KeyMapping POP_UPS = key("pop_ups", InputConstants.KEY_Y, AtTheWheel.LIGHTS);
    public static final KeyMapping WING = key("wing", InputConstants.KEY_SEMICOLON, AtTheWheel.WING);
    public static final KeyMapping REV = key("rev", InputConstants.KEY_PERIOD, AtTheWheel.ENGINE);
    public static final KeyMapping VALVE = key("valve", InputConstants.KEY_COMMA, AtTheWheel.VALVE);
    public static final KeyMapping DRIVE_MODE = key("drive_mode", InputConstants.KEY_M, AtTheWheel.DRIVE);
    public static final KeyMapping REGEN_MORE = key("regen_more", InputConstants.KEY_PAGEUP, AtTheWheel.REGEN);
    public static final KeyMapping REGEN_LESS = key("regen_less", InputConstants.KEY_PAGEDOWN, AtTheWheel.REGEN);
    public static final List<KeyMapping> KEYS = List.of(SHIFT_UP, SHIFT_DOWN, CLUTCH, SHIFTING, SUSPENSION, BOUNCE, DOOR, TOP, POP_UPS, WING, REV, VALVE,
            DRIVE_MODE, REGEN_MORE, REGEN_LESS);
    /** Held this long (in ticks), the headlights' key winks one of them at somebody instead. */
    private static final int WINKS = 7;

    /** What the server was last told about the car we're driving. */
    @Nullable
    private static CustomCar told;
    private static int toldGears;
    private static int toldStance;
    private static boolean toldRevving;
    private static boolean toldGas;
    /** Whether the gas was down when the suspension switches were taken hold of: it stays as it was. */
    private static boolean cruising;
    private static boolean switching;
    /** How long a direction's been held at the switches, and whether that was for a hop instead. */
    private static int leaning;
    private static boolean hopping;
    /** How long the headlights' key's been down. */
    private static int winking;

    private DriverControls() {
    }

    private static KeyMapping key(String name, int key, IKeyConflictContext where) {
        return new KeyMapping("key.reikocars." + name, where, InputConstants.Type.KEYSYM, key, "key.categories.reikocars");
    }

    /** The custom car we're at the wheel of, or null. */
    @Nullable
    public static CustomCar driving(Minecraft minecraft) {
        return minecraft.player != null && minecraft.player.getVehicle() instanceof CustomCar car && car.getControllingPassenger() == minecraft.player ? car : null;
    }

    // ---- every tick, before the car's ----

    public static void tick(Minecraft minecraft) {
        while (DOOR.consumeClick()) {
            HandTools.open(minecraft);
        }
        CustomCar car = driving(minecraft);
        if (car == null) {
            told = null;
            switching = false;
            toldRevving = false;
            toldGas = false;
            return;
        }
        if (car != told) {
            told = car;
            toldGears = 0;
            toldStance = car.stance().pack();
            toldRevving = false;
            toldGas = false;
        }
        shift(minecraft, car);
        work(minecraft, car);
        boolean revving = REV.isDown() && !car.isElectric();
        if (revving != toldRevving) {
            toldRevving = revving;
            PacketDistributor.sendToServer(new CarActionPayload(revving ? CarActionPayload.REV_ON : CarActionPayload.REV_OFF));
        }
        while (VALVE.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.VALVE));
        }
        motors(car);
        open();
    }

    /** A hybrid's to know whether there's a foot on the gas: it's that that says when its engine's wanted. And the switches for how it's driven. */
    private static void motors(CustomCar car) {
        boolean gas = car.isGasDown() && car.electricDrive().stats() != null;
        if (gas != toldGas) {
            toldGas = gas;
            PacketDistributor.sendToServer(new CarActionPayload(gas ? CarActionPayload.GAS_ON : CarActionPayload.GAS_OFF));
        }
        while (DRIVE_MODE.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.DRIVE_MODE));
        }
        while (REGEN_MORE.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.REGEN_MORE));
        }
        while (REGEN_LESS.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.REGEN_LESS));
        }
    }

    /** The top's switch, the wing's and the headlights': tapped, those go up or down, and held, one winks. */
    private static void open() {
        while (TOP.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.TOP));
        }
        while (WING.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.WING));
        }
        boolean tapped = POP_UPS.consumeClick();
        while (POP_UPS.consumeClick()) {
            // (one at a time)
        }
        if (POP_UPS.isDown()) {
            if (++winking == WINKS) {
                PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.WINK));
            }
        } else {
            if (tapped || winking > 0 && winking < WINKS) {
                PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.LIGHTS));
            }
            winking = 0;
        }
    }

    private static void shift(Minecraft minecraft, CustomCar car) {
        Gearbox gearbox = car.gearbox();
        while (SHIFTING.consumeClick()) {
            Gearbox.Mode mode = CarsClientConfig.shifting().next();
            CarsClientConfig.setShifting(mode);
            minecraft.gui.setOverlayMessage(Component.translatable("custom.reikocars.shifting." + mode.name().toLowerCase(java.util.Locale.ROOT)), false);
        }
        double speed = car.displaySpeed();
        gearbox.use(CarsClientConfig.shifting(), speed, car.topGear());
        car.setClutch(CLUTCH.isDown());
        while (SHIFT_UP.consumeClick()) {
            gearbox.shift(true, speed, car.topGear(), car.getRandom().nextDouble());
        }
        while (SHIFT_DOWN.consumeClick()) {
            gearbox.shift(false, speed, car.topGear(), car.getRandom().nextDouble());
        }
        int state = gearbox.pack();
        boolean sent = false;
        for (Gearbox.Event event = gearbox.nextEvent(); event != null; event = gearbox.nextEvent()) {
            car.gearNoise(minecraft.player, event);
            PacketDistributor.sendToServer(new GearboxPayload(state, event.ordinal(), (float) gearbox.overRev()));
            sent = true;
        }
        if (!sent && state != toldGears) {
            PacketDistributor.sendToServer(new GearboxPayload(state, -1, 0.0F));
        }
        toldGears = state;
    }

    /** The suspension switches: held, the movement keys lean the car instead. */
    private static void work(Minecraft minecraft, CustomCar car) {
        Stance stance = car.stance();
        Input input = minecraft.player.input;
        boolean held = SUSPENSION.isDown();
        if (held && !switching) {
            cruising = input.up;
        }
        switching = held;
        float before = stance.height();
        int hop = 0;
        boolean any = held && (input.up || input.down || input.left || input.right);
        if (!any) {
            leaning = 0;
            hopping = false;
        }
        while (BOUNCE.consumeClick()) {
            hop = press(minecraft, car, input, any, held);
        }
        if (hop == 0 && !held && BOUNCE.isDown() && stance.hops() && car.canHop() && car.tickCount % 4 == 0) {
            hop = hop(car, Stance.ALL, false); // held down, it keeps on bouncing
        }
        if (any && !hopping && car.canMoveStance() && ++leaning > 3) {
            float pace = stance.pace();
            stance.lean(((input.down ? 1.0F : 0.0F) - (input.up ? 1.0F : 0.0F)) * pace, ((input.left ? 1.0F : 0.0F) - (input.right ? 1.0F : 0.0F)) * pace);
        }
        tell(minecraft, car, before, hop);
    }

    /** The bounce key: hops it if it can, or its end or side if a direction's held at the switches; and otherwise lets it down, or back up. */
    private static int press(Minecraft minecraft, CustomCar car, Input input, boolean any, boolean held) {
        Stance stance = car.stance();
        if (!car.canMoveStance()) {
            minecraft.gui.setOverlayMessage(Component.translatable("custom.reikocars.flat_battery"), false);
            return 0;
        }
        if (stance.hops() && (any || !held)) {
            hopping = any;
            if (car.trailer() != null || car.towed() != null) {
                minecraft.gui.setOverlayMessage(Component.translatable("custom.reikocars.no_hop_towing"), false);
                return 0;
            }
            int which = !any ? Stance.ALL : (input.up ? Stance.FRONT : 0) | (input.down ? Stance.BACK : 0) | (input.left ? Stance.LEFT : 0) | (input.right ? Stance.RIGHT : 0);
            return car.canHop() ? hop(car, which, true) : 0;
        }
        if (stance.isLevel()) {
            stance.drop();
        } else {
            stance.level();
        }
        return 0;
    }

    private static int hop(CustomCar car, int which, boolean timed) {
        float power = car.stance().nextHop(timed);
        car.stance().hop(which, power);
        car.hopNoise(Minecraft.getInstance().player, power);
        return which | Math.round(power * 16.0F) << 8;
    }

    private static void tell(Minecraft minecraft, CustomCar car, float before, int hop) {
        int stance = car.stance().pack();
        if (stance != toldStance || hop != 0) {
            if (stance != toldStance) {
                car.stanceNoise(minecraft.player, car.stance().height() - before);
            }
            toldStance = stance;
            PacketDistributor.sendToServer(new StancePayload(stance, hop));
        }
    }

    /** With the switches in hand, drives on as it was going, straight ahead: true if it's seen to. */
    public static boolean steers(CarEntity car, Input input, boolean typing) {
        if (!switching || typing || car != told) {
            return false;
        }
        car.setInput(cruising, false, false, false, input.jumping);
        return true;
    }

    /** With the switches in hand, the wheel raises and lowers the car; with the clutch in, it shifts. */
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = driving(minecraft);
        double by = event.getScrollDeltaY();
        if (car == null || minecraft.screen != null || by == 0.0) {
            return;
        }
        if (SUSPENSION.isDown()) {
            if (car.canMoveStance()) {
                car.stance().raise(by > 0.0 ? 1.0F : -1.0F);
            }
            event.setCanceled(true);
        } else if (CLUTCH.isDown() && car.shiftsByHand()) {
            car.gearbox().shift(by > 0.0, car.displaySpeed(), car.topGear(), car.getRandom().nextDouble());
            event.setCanceled(true);
        }
    }

    /** Whether the suspension switches are in hand. */
    public static boolean isSwitching() {
        return switching;
    }

    // ---- tipping with it ----

    /** Tips whoever's in a car that's leaning over as it's drawn; its pose is put back after ({@code tipped} has their id). */
    public static void tipRider(RenderLivingEvent.Pre<?, ?> event, LivingEntity rider, CustomCar car, Set<Integer> tipped) {
        float partialTick = event.getPartialTick();
        float nose = car.stance().nose(partialTick) + car.groundLean().nose(partialTick) * Mth.DEG_TO_RAD;
        float side = car.stance().side(partialTick) - car.groundLean().side(partialTick) * Mth.DEG_TO_RAD;
        int seat = car.seatOf(rider);
        float back = car.laidBack(seat);
        float room = car.elbowRoom(seat);
        if (Math.abs(room) < 1.0F && event.getRenderer().getModel() instanceof net.minecraft.client.model.HumanoidModel<?> model) {
            (room > 0.0F ? model.leftArm : model.rightArm).xScale = Math.abs(room); // or it'd stick out through the door
        }
        if (back > 0.0F && event.getRenderer().getModel() instanceof net.minecraft.client.model.HumanoidModel<?> model) {
            model.leftLeg.yScale = model.rightLeg.yScale = car.legRoom(seat); // or their feet would be in the engine
        }
        float up = car.wheelie(partialTick);
        if (nose == 0.0F && side == 0.0F && back == 0.0F && up == 0.0F) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        if (up != 0.0F) {
            com.reiko.cars.client.CarRenderer.leanWith(pose, car, rider, partialTick); // an off-road toy, with its front wheels in the air
        }
        // About their eyes, which are where they ought to be already.
        float turn = (180.0F - car.getViewYRot(partialTick)) * Mth.DEG_TO_RAD;
        float eyes = rider.getEyeHeight();
        pose.translate(0.0F, eyes, 0.0F);
        pose.mulPose(new org.joml.Quaternionf().rotateY(turn).rotateX(nose).rotateZ(side).rotateY(-turn));
        if (back > 0.0F) { // lying back, about their neck, with their chin on their chest
            float neck = CustomCar.TO_NECK;
            pose.translate(0.0F, -neck, 0.0F);
            pose.mulPose(new org.joml.Quaternionf().rotateY(turn).rotateX(back * Mth.DEG_TO_RAD).rotateY(-turn));
            pose.translate(0.0F, neck, 0.0F);
            float nod = Mth.clamp(back, 0.0F, Math.max(0.0F, 80.0F - rider.getXRot()));
            NODDING.put(rider.getId(), new float[] {rider.getXRot(), rider.xRotO});
            rider.setXRot(rider.getXRot() + nod);
            rider.xRotO += nod;
        }
        pose.translate(0.0F, -eyes, 0.0F);
        tipped.add(rider.getId());
    }

    /** How far up or down the ones being drawn lying back were really looking, now and a tick ago. */
    private static final java.util.Map<Integer, float[]> NODDING = new java.util.HashMap<>();

    /** Puts back what {@link #tipRider} changed on them. */
    public static void untip(RenderLivingEvent.Post<?, ?> event, LivingEntity rider) {
        if (rider.getVehicle() instanceof CustomCar && event.getRenderer().getModel() instanceof net.minecraft.client.model.HumanoidModel<?> model) {
            model.leftArm.xScale = 1.0F;
            model.rightArm.xScale = 1.0F;
            model.leftLeg.yScale = 1.0F;
            model.rightLeg.yScale = 1.0F;
        }
        float[] was = NODDING.remove(rider.getId());
        if (was != null) {
            rider.setXRot(was[0]);
            rider.xRotO = was[1];
        }
    }

    /** In first person, the view tips with the car, most of the way. */
    public static void tipCamera(Minecraft minecraft, ViewportEvent.ComputeCameraAngles event) {
        if (!minecraft.options.getCameraType().isFirstPerson() || minecraft.player == null || !(minecraft.player.getVehicle() instanceof CarEntity car)) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        Stance stance = car instanceof CustomCar custom ? custom.stance() : null;
        float nose = (stance == null ? 0.0F : stance.nose(partialTick) * Mth.RAD_TO_DEG) + car.groundLean().nose(partialTick);
        float side = (stance == null ? 0.0F : stance.side(partialTick) * Mth.RAD_TO_DEG) - car.groundLean().side(partialTick);
        if (nose == 0.0F && side == 0.0F) {
            return;
        }
        // Looking ahead, its nose is up and its side's over; looking out of the window, the other way about.
        float off = (event.getYaw() - car.getViewYRot(partialTick)) * Mth.DEG_TO_RAD;
        event.setPitch(event.getPitch() - (nose * Mth.cos(off) - side * Mth.sin(off)) * 0.8F);
        event.setRoll(event.getRoll() + (-side * Mth.cos(off) - nose * Mth.sin(off)) * 0.8F);
    }
}
