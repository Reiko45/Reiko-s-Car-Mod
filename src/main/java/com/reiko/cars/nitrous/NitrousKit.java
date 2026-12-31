package com.reiko.cars.nitrous;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.fuel.JetKitItem;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** What a Jet Kit does for nitrous that's on a car: other jets in its stages, and other numbers in its controller, without taking any of it off. */
public final class NitrousKit {
    /** There's one number for each stage's jets, and one more for what the controller's set to. */
    public static final int NUMBERS = PartSlot.STAGES.size() + 1;

    private NitrousKit() {
    }

    /** Whether there's a stage on {@code car} with jets in it, or a controller that takes being set. */
    public static boolean isAny(CarEntity car) {
        return car instanceof CustomCar custom && now(custom.build()).stream().anyMatch(number -> number >= 0);
    }

    /** What all of it's set to: -1 where there's nothing to set. */
    public static List<Integer> now(Build build) {
        List<Integer> out = new ArrayList<>();
        for (PartSlot slot : PartSlot.STAGES) {
            Fitted stage = build.get(slot);
            out.add(!NitrousSystems.isWhole(stage) ? -1 : stage.inside().get(PartSlot.STAGE_JETS).setting());
        }
        Fitted controller = build.get(PartSlot.NITROUS_CONTROLLER);
        out.add(controller == null || controller.part().stat("window") <= 0.0F ? -1 : controller.setting());
        return out;
    }

    /** {@code build} with all of that set like {@code numbers} says. */
    public static Build with(Build build, List<Integer> numbers) {
        List<Integer> was = now(build);
        for (int i = 0; i < NUMBERS; i++) {
            int to = numbers.get(i);
            if (was.get(i) < 0 || to == was.get(i)) {
                continue;
            }
            if (i < PartSlot.STAGES.size()) {
                Fitted stage = build.get(PartSlot.STAGES.get(i));
                if (StageJets.isSet(to)) {
                    build = build.with(PartSlot.STAGES.get(i), stage.withInside(stage.inside().with(PartSlot.STAGE_JETS, stage.inside().get(PartSlot.STAGE_JETS).withSetting(StageJets.of(to).setting()))));
                }
            } else if (ShotPlan.isSet(to)) {
                Fitted controller = build.get(PartSlot.NITROUS_CONTROLLER);
                build = build.with(PartSlot.NITROUS_CONTROLLER, controller.withSetting(ShotPlan.of(controller.part(), to).setting()));
            }
        }
        return build;
    }

    /** Why {@code player} can't get at any of it on {@code at}, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, CarEntity at) {
        if (!(at instanceof CustomCar car) || !isAny(at)) {
            return Component.translatable("jets.reikocars.none");
        }
        if (!car.canManage(player)) {
            return Component.translatable("car.reikocars.not_yours", car.ownerName());
        }
        if (car.isMoving() || car.isPassenger() || car.isOnDyno()) {
            return Component.translatable("service.reikocars.no.moving");
        }
        PartSlot over = NitrousSystems.stages(car.build()).isEmpty() ? null : car.covers(PartSlot.INTAKE);
        return over == null ? null : Component.translatable("service.reikocars.no.in_the_way", car.frame().slotName(over));
    }

    /** Whether all that stops anybody is a hood that's down. */
    public static boolean isUnderHood(CustomCar car) {
        return isAny(car) && car.covers(PartSlot.INTAKE) == PartSlot.HOOD && car.openings().has(Opens.HOOD);
    }

    /** Whether {@code player} is still there with a kit in their hand. */
    public static boolean isAtIt(Player player, CustomCar car) {
        return car.isAlive() && player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof JetKitItem && !player.isPassenger() && car.isInReach(player) && mayNot(player, car) == null;
    }

    /** Puts all of that in. */
    public static void fit(ServerPlayer player, CustomCar car, List<Integer> numbers) {
        if (numbers.size() != NUMBERS || !isAtIt(player, car)) {
            return;
        }
        Build build = with(car.build(), numbers);
        if (build.equals(car.build())) {
            return;
        }
        car.claim(player);
        car.setBuild(build);
        car.log().hands(player);
        Vec3 at = car.partPosition(PartSlot.INTAKE);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.FUEL_BENCH_SCREW.get(), SoundSource.PLAYERS, 0.5F, 1.1F);
    }
}
