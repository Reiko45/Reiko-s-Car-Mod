package com.reiko.cars.springs;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.setup.Handling;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Clicking shocks and forks round where they are, with a {@link SpannerItem}: one end at a time, and one knob at a time. */
public final class Spannering {
    /** The one knob there is on a shock that does both ways at once, after the three in {@link Clicks.Which}. */
    public static final int BOTH = 3;
    public static final int KNOBS = 4;

    private Spannering() {
    }

    /** What there is with something to turn on it at that end of {@code build}, or null. */
    @Nullable
    public static PartSlot slot(Build build, boolean front) {
        PartSlot slot = Clicks.slot(build, front);
        if (slot == null) {
            return null;
        }
        for (int knob = 0; knob < KNOBS; knob++) {
            if (most(build.part(slot), knob) > 0) {
                return slot;
            }
        }
        return null;
    }

    /** How far that knob goes on {@code part}, either way; 0 if it has none. */
    public static int most(CustomPart part, int knob) {
        if (knob == BOTH) {
            return Clicks.takes(part) ? 0 : (int) part.stat("up");
        }
        return Clicks.has(part, Clicks.Which.values()[knob]) ? Clicks.most(part) : 0;
    }

    public static int get(Fitted fitted, int knob) {
        return knob == BOTH ? fitted.setting() : Clicks.of(fitted).get(Clicks.Which.values()[knob]);
    }

    private static Fitted turned(Fitted fitted, int knob, int to) {
        int most = most(fitted.part(), knob);
        return knob == BOTH ? fitted.withSetting(Mth.clamp(to, -(int) fitted.part().stat("down"), most)) : Clicks.turned(fitted, Clicks.Which.values()[knob], to);
    }

    /** Why {@code player} can't, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, CarEntity at) {
        if (!(at instanceof CustomCar car) || slot(car.build(), true) == null && slot(car.build(), false) == null) {
            return Component.translatable("springs.reikocars.no_knobs");
        }
        if (!car.canManage(player)) {
            return Component.translatable("car.reikocars.not_yours", car.ownerName());
        }
        return car.isMoving() || car.isPassenger() ? Component.translatable("service.reikocars.no.moving") : null;
    }

    /** Whether {@code player} is still there with a spanner in their hand. */
    public static boolean isAtIt(Player player, CustomCar car) {
        return car.isAlive() && player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof SpannerItem && !player.isPassenger() && car.isInReach(player) && mayNot(player, car) == null;
    }

    /** Turns that knob to {@code to}, or as near as it goes. */
    public static void turn(ServerPlayer player, CustomCar car, boolean front, int knob, int to) {
        if (knob < 0 || knob >= KNOBS || !isAtIt(player, car)) {
            return;
        }
        Build build = car.build();
        PartSlot slot = slot(build, front);
        if (slot == null || most(build.part(slot), knob) == 0) {
            return;
        }
        Fitted was = build.get(slot);
        Fitted now = turned(was, knob, to);
        if (now.setting() == was.setting()) {
            return;
        }
        car.claim(player);
        car.setBuild(build.with(slot, now));
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.SPRING_CLICK.get(), SoundSource.PLAYERS, 0.6F, knob == 0 ? 0.8F : 1.0F + 0.04F * get(now, knob));
        BikeRide ride = car.handling().bike;
        if (ride != null && ride.front.built && ride.back.built && ride.front.verdict().equals("good") && ride.back.verdict().equals("good")) {
            CarAdvancements.award(player, "goldilocks");
        }
    }

    /** What's to be said about how that end of {@code car} rides, as the end of a language key: "good" for nothing much. */
    public static String verdict(Handling handling, boolean front) {
        if (handling.bike != null) {
            return (front ? handling.bike.front : handling.bike.back).verdict();
        }
        Handling.End end = front ? handling.front : handling.back;
        double damped = end.damped;
        if (Math.abs(end.skewed) > 0.45 && Math.abs(end.skewed) > Math.abs(Math.log(damped) / Math.log(2.0))) {
            return end.skewed > 0.0 ? "packs" : "kicks";
        }
        return damped > 1.3 ? "harsh" : damped < 0.75 ? "bounces" : "good";
    }
}
