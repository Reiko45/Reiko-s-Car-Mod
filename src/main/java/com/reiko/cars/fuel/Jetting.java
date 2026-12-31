package com.reiko.cars.fuel;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Screwing other jets into a carburetor that's on a car, with the hood up; and pulling a few plugs to see how that's gone. */
public final class Jetting {
    private Jetting() {
    }

    /** Why {@code player} can't get at the jets of {@code at}, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, CarEntity at) {
        if (!(at instanceof CustomCar car) || !FuelSystems.isCarbureted(car.build()) || !FuelSystems.isWhole(car.build().get(PartSlot.INTAKE))) {
            return Component.translatable("jets.reikocars.none");
        }
        if (!car.canManage(player)) {
            return Component.translatable("car.reikocars.not_yours", car.ownerName());
        }
        if (!car.build().has(PartSlot.ENGINE)) {
            return Component.translatable("tune.reikocars.no_engine");
        }
        if (car.isMoving() || car.isPassenger() || car.isOnDyno()) {
            return Component.translatable("service.reikocars.no.moving");
        }
        PartSlot over = car.covers(PartSlot.INTAKE);
        return over == null ? null : Component.translatable("service.reikocars.no.in_the_way", car.frame().slotName(over));
    }

    /** Whether all that stops anybody is a hood that's down. */
    public static boolean isUnderHood(CustomCar car) {
        return car.covers(PartSlot.INTAKE) == PartSlot.HOOD && car.openings().has(Opens.HOOD);
    }

    /** Whether {@code player} is still there with a kit in their hand, and could screw some in. */
    public static boolean isAtIt(Player player, CustomCar car) {
        return car.isAlive() && player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof JetKitItem && !player.isPassenger() && car.isInReach(player) && mayNot(player, car) == null;
    }

    /** The jets in {@code build}'s carburetors. */
    public static Jets in(Build build) {
        return FuelSystems.jets(build.get(PartSlot.INTAKE));
    }

    /** What the plug says about each of the three places that a jet has the most to say. */
    public static Plug[] plugs(EnginePower engine) {
        Plug[] out = new Plug[FuelCurve.PLACES.length];
        for (int place = 0; place < out.length; place++) {
            out[place] = Plug.of(engine.richAt(engine.redline * FuelCurve.PLACES[place]));
        }
        return out;
    }

    /** {@code build} with these in its carburetors. */
    public static Build with(Build build, Jets jets) {
        Fitted intake = build.get(PartSlot.INTAKE);
        Fitted in = intake.inside().get(PartSlot.JETS);
        return build.with(PartSlot.INTAKE, intake.withInside(intake.inside().with(PartSlot.JETS, in.withSetting(jets.setting()))));
    }

    /** Screws these in. */
    public static void fit(ServerPlayer player, CustomCar car, int setting) {
        if (!isAtIt(player, car) || !Jets.isSet(setting)) {
            return;
        }
        Build build = car.build();
        Jets jets = Jets.of(setting, FuelSystems.bore(build.get(PartSlot.INTAKE)));
        if (jets.equals(in(build))) {
            return;
        }
        car.claim(player);
        car.setBuild(with(build, jets));
        car.log().hands(player);
        Vec3 at = car.partPosition(PartSlot.INTAKE);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.FUEL_BENCH_SCREW.get(), SoundSource.PLAYERS, 0.5F, 1.1F);
        boolean tan = true;
        for (Plug plug : plugs(car.stats().engine)) {
            tan &= plug == Plug.TAN;
        }
        if (tan) {
            CarAdvancements.award(player, "three_tans");
        }
    }
}
