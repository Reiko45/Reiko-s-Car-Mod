package com.reiko.cars.client.grips;

import com.reiko.cars.client.dashboard.DashHands;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.client.wiring.WiringClient;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.Job;
import com.reiko.cars.grips.Choice;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripForm;
import com.reiko.cars.grips.GripShapes;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import org.joml.Vector3f;

/**
 * Thumbs on a steering wheel of somebody's own: its middle's the horn, and its buttons do what whoever drew it up wanted them to, the same as switches on a dashboard
 * of somebody's own would. They go round with it, so they've to be found again in a corner.
 */
public final class GripHands {
    /** What can be looked at, besides one of its buttons, by number: nothing, or the middle of it. */
    public static final int NOTHING = -1;
    public static final int HUB = -2;
    /** As far as an arm reaches, in the model's pixels; and how much further off a button than it's big still counts. */
    private static final float REACH = 26.0F;
    private static final float SPARE = 0.1F;

    private static int aimed = NOTHING;
    /** Whether the use key's still down from pushing something, so it isn't done over and over; and whether that's the horn. */
    private static boolean worked;
    private static boolean honking;

    private GripHands() {
    }

    /** What's on the steering wheel where somebody in {@code car} is looking, from {@code eye} along {@code way}: a button's number, or {@link #HUB}, or {@link #NOTHING}. */
    public static int aim(CustomCar car, Vec3 eye, Vec3 way) {
        GripDesign design = GripDesign.on(car.build(), true);
        if (design == null || car.frame().toy != null) { // (in a kart, it goes round with everything it's on, and there's nothing for a button to work)
            return NOTHING;
        }
        PartPicker.Spot spot = car.spot();
        return aim(car.layout(), design, car.steerAngle(1.0F) * GripShapes.ROUND, spot.toModel(eye).toVector3f(), spot.turn(way).toVector3f().normalize());
    }

    /** The same, in the pixels of its layout, with the wheel turned {@code degrees} to the left. */
    public static int aim(Layout layout, GripDesign design, float degrees, Vector3f eye, Vector3f way) {
        List<Layout.Source> sources = layout.sources(PartSlot.STEERING_WHEEL);
        for (Layout.Source source : sources) {
            if (sources.size() > 1 && !layout.kept(source, 0.0F, 0.0F, 0.0F)) {
                continue;
            }
            String model = source.piece().mesh.model;
            Vector3f zero = at(layout, source, model, 0.0F, 0.0F, 0.0F);
            Vector3f x = at(layout, source, model, 1.0F, 0.0F, 0.0F).sub(zero);
            Vector3f y = at(layout, source, model, 0.0F, 1.0F, 0.0F).sub(zero);
            Vector3f z = at(layout, source, model, 0.0F, 0.0F, 1.0F).sub(zero);
            for (int i = 0; i < 4; i++) {
                if (GripForm.hasButton(design, i)) {
                    float[] button = GripForm.button(design, i);
                    float[] on = on(eye, way, zero, x, y, z, button[2] + 0.06F, degrees);
                    if (on != null && Math.hypot(on[0] - button[0], on[1] - button[1]) < button[3] + SPARE) {
                        return i;
                    }
                }
            }
            float[] on = on(eye, way, zero, x, y, z, 0.24F - GripForm.dish(design), degrees);
            if (on != null && Math.hypot(on[0], on[1]) < GripForm.hub(design)) {
                return HUB;
            }
        }
        return NOTHING;
    }

    private static Vector3f at(Layout layout, Layout.Source source, String model, float x, float y, float z) {
        float[] in = GripShapes.put(model, x, y, z);
        return new Vector3f(layout.point(source, in[0], in[1], in[2]));
    }

    /** Where a line goes through the plane {@code high} towards the driver from the wheel's own, right of its middle and up, as it'd be if it were straight; or null if that's out of reach. */
    private static float[] on(Vector3f eye, Vector3f way, Vector3f zero, Vector3f x, Vector3f y, Vector3f z, float high, float degrees) {
        Vector3f normal = new Vector3f(z).normalize();
        float into = way.dot(normal);
        if (into > -1.0E-4F) { // (from the front of it, there's only its back to see)
            return null;
        }
        Vector3f middle = new Vector3f(z).mul(high).add(zero);
        float far = new Vector3f(middle).sub(eye).dot(normal) / into;
        if (far <= 0.0F || far > REACH) {
            return null;
        }
        Vector3f on = new Vector3f(way).mul(far).add(eye).sub(middle);
        float u = on.dot(x) / x.lengthSquared();
        float v = on.dot(y) / y.lengthSquared();
        float cos = Mth.cos(degrees * Mth.DEG_TO_RAD);
        float sin = Mth.sin(degrees * Mth.DEG_TO_RAD);
        return new float[] {u * cos + v * sin, v * cos - u * sin};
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
