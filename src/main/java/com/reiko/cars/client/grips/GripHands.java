package com.reiko.cars.client.grips;

import com.reiko.cars.client.dashboard.DashHands;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.client.wiring.WiringClient;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.dashboard.Job;
import com.reiko.cars.grips.GripAim;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripShapes;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;

/**
 * Thumbs on a steering wheel of somebody's own: its middle's the horn, and its buttons do what whoever drew it up wanted them to, the same as switches on a dashboard
 * of somebody's own would. They go round with it, so they've to be found again in a corner.
 */
public final class GripHands {
    public static final int NOTHING = GripAim.NOTHING;
    public static final int HUB = GripAim.HUB;

    private static int aimed = NOTHING;
    /** Whether the use key's still down from pushing something, so it isn't done over and over; and whether that's the horn. */
    private static boolean worked;
    private static boolean honking;

    private GripHands() {
    }

    /** What's on the steering wheel where somebody in {@code car} is looking, from {@code eye} along {@code way}: as {@link GripAim} has it. */
    public static int aim(CustomCar car, Vec3 eye, Vec3 way) {
        GripDesign design = GripDesign.on(car.build(), true);
        if (design == null || car.frame().toy != null) { // (in a kart, it goes round with everything it's on, and there's nothing for a button to work)
            return NOTHING;
        }
        PartPicker.Spot spot = car.spot();
        return GripAim.aim(car.layout(), design, car.steerAngle(1.0F) * Mth.RAD_TO_DEG * GripShapes.ROUND, spot.toModel(eye).toVector3f(), spot.turn(way).toVector3f().normalize());
    }

    /** What's done by what's looked at. */
    private static Job job(CustomCar car, int at) {
        return at == HUB ? Job.HORN : GripDesign.on(car.build(), true).job(at);
    }

    /** Which switch of the fuse box's list {@code at} is, or {@link PanelView#NOTHING}. */
    public static int wire(CustomCar car, int at) {
        int wire = at == NOTHING ? -1 : job(car, at).wire();
        return wire >= 0 ? wire : PanelView.NOTHING;
    }

    /** Whether the horn's being leaned on with the mouse. */
    public static boolean isHonking() {
        return honking;
    }

    public static void tick(Minecraft minecraft) {
        CustomCar car = WiringClient.inFront(minecraft);
        if (!minecraft.options.keyUse.isDown()) {
            worked = honking = false;
        }
        aimed = car == null || minecraft.screen != null || !minecraft.options.getCameraType().isFirstPerson() ? NOTHING : aim(car, minecraft.player.getEyePosition(), minecraft.player.getViewVector(1.0F));
        honking &= aimed != NOTHING;
    }

    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = event.isUseItem() ? WiringClient.inFront(minecraft) : null;
        if (car == null || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        int at = aim(car, minecraft.player.getEyePosition(), minecraft.player.getViewVector(1.0F));
        boolean ours = at != NOTHING && wire(car, at) == PanelView.NOTHING; // (one that's wired to the fuse box is the wiring's)
        if (worked || ours) {
            event.setCanceled(true);
            event.setSwingHand(!worked && event.getHand() == InteractionHand.MAIN_HAND);
        }
        if (worked || !ours || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        worked = true;
        Job job = job(car, at);
        honking = job == Job.HORN && car.getControllingPassenger() == minecraft.player;
        if (at != HUB) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.STONE_BUTTON_CLICK_ON, 1.4F, 0.3F));
        }
        DashHands.work(minecraft, car, job, -1);
    }

    /** What the button that's looked at does, beside the crosshair. */
    public static void drawHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = minecraft.options.hideGui || minecraft.screen != null ? null : WiringClient.inFront(minecraft);
        if (car == null || aimed == NOTHING || GripDesign.on(car.build(), true) == null || wire(car, aimed) != PanelView.NOTHING) {
            return;
        }
        DashHands.drawHud(graphics, minecraft, car, job(car, aimed));
    }

}
