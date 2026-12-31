package com.reiko.cars.client.dashboard;

import com.reiko.cars.assist.Cruise;
import com.reiko.cars.client.grips.GripHands;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.client.wiring.WiringClient;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.dashboard.DashMount;
import com.reiko.cars.dashboard.Job;
import com.reiko.cars.dashboard.Thing;
import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.network.ClimatePayload;
import com.reiko.cars.network.DashTouchPayload;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A hand on a dashboard of somebody's own, from the front seats: its switches, its vents and its glovebox. The switches that are wired to the fuse box are
 * {@link WiringClient}'s to work, the same as a switch panel's; the others do what one of the driver's keys does.
 */
public final class DashHands {
    /** What's being looked at, in the car we're in: which of its dashboard's things, or {@link DashMount#NONE}. */
    private static int aimed = DashMount.NONE;
    /** Whether the use key's still down from working something, so it isn't done over and over; and whether that's the washers, which go on till it's let go. */
    private static boolean worked;
    private static boolean washes;
    private static int washing = -1;
    private static int washed;

    private DashHands() {
    }

    // ---- what's looked at ----

    /** Which of its dashboard's things somebody in {@code car} is looking at, from {@code eye} along {@code way}. */
    public static int aim(CustomCar car, Vec3 eye, Vec3 way) {
        DashMount mount = car.ownDash().mount();
        if (mount == null || GripHands.aim(car, eye, way) != GripHands.NOTHING) { // (what's on the steering wheel is in front of it)
            return DashMount.NONE;
        }
        PartPicker.Spot spot = car.spot();
        return mount.hit(spot.toModel(eye).toVector3f(), spot.turn(way).toVector3f().normalize());
    }

    /** Which switch of the fuse box's list is the one looked at, on a dashboard of somebody's own; or {@link PanelView#NOTHING}. */
    public static int aimWire(CustomCar car, Vec3 eye, Vec3 way) {
        int at = aim(car, eye, way);
        if (at == DashMount.NONE) {
            return PanelView.NOTHING;
        }
        Thing thing = car.ownDash().design().things.get(at);
        return thing.kind() == Thing.Kind.SWITCH && thing.job().wire() >= 0 ? thing.job().wire() : PanelView.NOTHING;
    }

    @Nullable
    private static Thing thing(CustomCar car, int index) {
        var design = car.ownDash().design();
        return design == null || index < 0 || index >= design.things.size() ? null : design.things.get(index);
    }

    /** Whether it's for this, and not for the wiring. */
    private static boolean isOurs(@Nullable Thing thing) {
        return thing != null && !(thing.kind() == Thing.Kind.SWITCH && thing.job().wire() >= 0);
    }

    public static void tick(Minecraft minecraft) {
        CustomCar car = WiringClient.inFront(minecraft);
        if (!minecraft.options.keyUse.isDown()) {
            worked = false;
            washes = false;
        }
        aimed = car == null || minecraft.screen != null || !minecraft.options.getCameraType().isFirstPerson() ? DashMount.NONE : aim(car, minecraft.player.getEyePosition(), minecraft.player.getViewVector(1.0F));
        if (car != null && washes && ++washed % 5 == 0) {
            if (washing >= 0) {
                InCar.push(car, washing);
            }
            PacketDistributor.sendToServer(new ClimatePayload(ClimatePayload.SQUIRT));
        }
        if (minecraft.level != null && minecraft.player != null && !minecraft.isPaused()) {
            InCar.tick(minecraft);
        }
    }

    // ---- and worked ----

    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = event.isUseItem() ? WiringClient.inFront(minecraft) : null;
        if (car == null || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        int at = aim(car, minecraft.player.getEyePosition(), minecraft.player.getViewVector(1.0F));
        boolean ours = isOurs(thing(car, at));
        if (worked || ours) {
            event.setCanceled(true);
            event.setSwingHand(!worked && event.getHand() == InteractionHand.MAIN_HAND);
        }
        if (worked || !ours || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        worked = true;
        work(minecraft, car, at);
    }

    /** Does whatever thing {@code index} does. */
    public static void work(Minecraft minecraft, CustomCar car, int index) {
        Thing thing = thing(car, index);
        if (thing == null) {
            return;
        }
        if (thing.kind() != Thing.Kind.SWITCH) {
            PacketDistributor.sendToServer(new DashTouchPayload(index));
            return;
        }
        InCar.push(car, index);
        PacketDistributor.sendToServer(new DashTouchPayload(index)); // (for the click)
        work(minecraft, car, thing.job(), index);
    }

    /** Does what a switch for {@code job} does, or says why not: {@code index} is which of the dashboard's things that is, or -1 for one that's somewhere else. */
    public static void work(Minecraft minecraft, CustomCar car, Job job, int index) {
        Component cant = cant(minecraft, car, job);
        if (cant != null) {
            minecraft.player.displayClientMessage(cant, true);
            return;
        }
        switch (job) {
            case WIPERS -> PacketDistributor.sendToServer(new ClimatePayload(ClimatePayload.WIPERS));
            case WASHERS -> {
                PacketDistributor.sendToServer(new ClimatePayload(ClimatePayload.SQUIRT));
                washes = true;
                washing = index;
                washed = 0;
            }
            case CLIMATE -> PacketDistributor.sendToServer(new ClimatePayload(ClimatePayload.CLIMATE));
            case CRUISE -> {
                Cruise cruise = car.assists().cruise();
                cruise.tap();
            }
            default -> {
                if (job.action >= 0) {
                    PacketDistributor.sendToServer(new CarActionPayload(job.action));
                }
            }
        }
    }

    /** Why nothing would come of it, or null. */
    @Nullable
    public static Component cant(Minecraft minecraft, CustomCar car, Job job) {
        if (!InCar.has(car, job, car.seatOf(minecraft.player))) {
            return Component.translatable("hud.reikocars.dash.none", job.displayName());
        }
        return job.drivers && car.getControllingPassenger() != minecraft.player ? Component.translatable("hud.reikocars.dash.driver") : null;
    }

    // ---- what it says beside the crosshair ----

    public static void drawHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = minecraft.options.hideGui || minecraft.screen != null ? null : WiringClient.inFront(minecraft);
        Thing thing = car == null ? null : thing(car, aimed);
        if (!isOurs(thing)) {
            return;
        }
        Component key = minecraft.options.keyUse.getTranslatedKeyMessage();
        Component name;
        Component does;
        int color = 0xFF5BE37D;
        if (thing.kind() == Thing.Kind.VENT) {
            name = thing.kind().displayName();
            does = Component.translatable(car.ownDash().isShut(car.ownDash().design().ventNumber(aimed)) ? "hud.reikocars.dash.open" : "hud.reikocars.dash.shut", key);
        } else if (thing.kind() == Thing.Kind.GLOVEBOX) {
            name = thing.kind().displayName();
            does = Component.translatable("hud.reikocars.dash.open", key);
        } else {
            drawHud(graphics, minecraft, car, thing.job());
            return;
        }
        drawHud(graphics, minecraft, name, does, color);
    }

    /** What it says for a switch that does {@code job}, and what'd come of using it. */
    public static void drawHud(GuiGraphics graphics, Minecraft minecraft, CustomCar car, Job job) {
        Component cant = cant(minecraft, car, job);
        InCar state = InCar.of(car, 0.0F);
        Component does = cant != null ? cant : Component.translatable(job == Job.WASHERS ? "hud.reikocars.switch.hold" : InCar.isPushed(job) || state == null ? "hud.reikocars.dash.push"
                : job == Job.WIPERS || job == Job.CLIMATE ? "hud.reikocars.dash.next" : state.isOn(job) ? "hud.reikocars.switch.off" : "hud.reikocars.switch.on", minecraft.options.keyUse.getTranslatedKeyMessage());
        drawHud(graphics, minecraft, job.displayName(), does, cant != null ? 0xFFB0B8C0 : 0xFF5BE37D);
    }

    private static void drawHud(GuiGraphics graphics, Minecraft minecraft, Component name, Component does, int color) {
        int x = graphics.guiWidth() / 2 + 12;
        int y = graphics.guiHeight() / 2 - 10;
        int wide = Math.max(minecraft.font.width(name), minecraft.font.width(does));
        graphics.fill(x - 3, y - 3, x + wide + 3, y + 20, 0xA0101216);
        graphics.drawString(minecraft.font, name, x, y, 0xFFFFFFFF, true);
        graphics.drawString(minecraft.font, does, x, y + 10, color, true);
    }
}
