package com.reiko.cars.hoist;

import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.registry.ModDataComponents;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What can hang from an Engine Hoist, and getting it in and out of cars: an engine with everything that's bolted to it still on, as
 * the {@link Build} of {@link FrameKind#HOIST}, and how worn the engine is.
 */
public record EngineSwap(Build load, float condition, com.reiko.cars.service.Service service) {
    public static final EngineSwap NOTHING = new EngineSwap(Build.EMPTY, 1.0F);

    /** One that's been serviced from top to bottom. */
    public EngineSwap(Build load, float condition) {
        this(load, condition, com.reiko.cars.service.Service.NEW);
    }

    /** What comes out with an engine, if it's on it. */
    public static final List<PartSlot> ON_ENGINE = List.of(PartSlot.INTAKE, PartSlot.BOOST, PartSlot.IGNITION, PartSlot.ALTERNATOR, PartSlot.TRANSMISSION, PartSlot.HEADERS);

    public boolean isEmpty() {
        return !load.has(PartSlot.ENGINE);
    }

    /** An engine that's an item, or nothing if {@code stack} isn't one. */
    public static EngineSwap of(ItemStack stack) {
        CustomPart part = CustomPartItem.of(stack);
        return part == null || !FrameKind.HOIST.takes(PartSlot.ENGINE, part) ? NOTHING
                : new EngineSwap(Build.EMPTY.with(PartSlot.ENGINE, CustomPartItem.fitted(stack, 0)), stack.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F),
                        stack.getOrDefault(ModDataComponents.SERVICE.get(), com.reiko.cars.service.Service.NEW));
    }

    /** The engine by itself, as an item. */
    public ItemStack engine() {
        ItemStack stack = CustomPartItem.stack(load.get(PartSlot.ENGINE));
        if (condition < 0.995F) {
            stack.set(ModDataComponents.PART_CONDITION.get(), Math.round(condition * 100.0F) / 100.0F);
        }
        if (!service.isNew()) {
            stack.set(ModDataComponents.SERVICE.get(), service);
        }
        return stack;
    }

    /** All of it, as items. */
    public List<ItemStack> items() {
        return load.slots().stream().map(slot -> slot == PartSlot.ENGINE ? engine() : CustomPartItem.stack(load.get(slot))).toList();
    }

    /** How high the top of the engine is over what it stands on, in pixels. */
    public float top() {
        return isEmpty() ? 0.0F : FrameKind.engine(load.part(PartSlot.ENGINE)).top();
    }

    // ---- out of a car ----

    /** Why {@code car}'s engine can't be hoisted out of it by {@code player}, or null if it can. */
    @Nullable
    public static Component stuck(Workpiece car, Player player) {
        Component no = car.mayNot(player);
        if (no != null) {
            return no;
        }
        FrameKind frame = car.layout().frame;
        Build build = car.build();
        if (frame == null || frame.bike || !frame.has(PartSlot.ENGINE)) {
            return Component.translatable("hoist.reikocars.not_that");
        }
        if (!build.has(PartSlot.ENGINE)) {
            return Component.translatable("hoist.reikocars.no_engine");
        }
        if (car.closed() != null) {
            return car.closed();
        }
        for (PartSlot other : com.reiko.cars.blower.Blowers.DRIVE.reversed()) { // (the belt, and then what it's round)
            if (build.has(other)) {
                return Component.translatable("custom.reikocars.take_off_first", frame.slotName(other));
            }
        }
        for (PartSlot other : frame.holds(PartSlot.ENGINE)) {
            if (build.has(other) && !ON_ENGINE.contains(other)) {
                return Component.translatable("custom.reikocars.take_off_first", frame.slotName(other));
            }
        }
        if (build.has(PartSlot.CHARGE_PIPES)) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.CHARGE_PIPES));
        }
        if (build.has(PartSlot.FUEL_LINES)) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.FUEL_LINES));
        }
        for (PartSlot stage : PartSlot.STAGES.reversed()) {
            if (build.has(stage)) {
                return Component.translatable("custom.reikocars.take_off_first", frame.slotName(stage));
            }
        }
        for (PartSlot other : new PartSlot[] {PartSlot.COOLANT_HOSES, PartSlot.OIL_COOLER}) { // (what's between it and the front of the car)
            if (build.has(other)) {
                return Component.translatable("custom.reikocars.take_off_first", frame.slotName(other));
            }
        }
        if (build.has(PartSlot.TRANSMISSION) && build.has(PartSlot.DRIVETRAIN)) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.DRIVETRAIN));
        }
        no = Assembly.reachable(frame, build, PartSlot.ENGINE);
        if (no != null) {
            return no;
        }
        return build.get(PartSlot.ENGINE).bolts() > 0 && !player.hasInfiniteMaterials() ? Component.translatable("hoist.reikocars.bolted", build.get(PartSlot.ENGINE).bolts()) : null;
    }

    /** Takes the engine out of {@code car}, with all that's on it. */
    public static EngineSwap out(Workpiece car) {
        Build load = Build.EMPTY;
        for (PartSlot slot : ON_ENGINE) {
            if (car.build().has(slot)) {
                load = load.with(slot, car.build().get(slot));
            }
        }
        Build rest = car.build();
        for (PartSlot slot : load.slots()) {
            rest = rest.without(slot);
        }
        Fitted engine = rest.get(PartSlot.ENGINE);
        car.setBuild(rest);
        EngineSwap out = of(car.takeOff(PartSlot.ENGINE).getFirst());
        return new EngineSwap(load.with(PartSlot.ENGINE, engine), out.condition, out.service);
    }

    // ---- and into one ----

    /** Why all this can't go in {@code car}, or null if it can. */
    @Nullable
    public Component refusal(Workpiece car, Player player) {
        Component no = car.mayNot(player);
        if (no != null) {
            return no;
        }
        FrameKind frame = car.layout().frame;
        if (frame == null || frame.bike || !frame.has(PartSlot.ENGINE)) {
            return Component.translatable("hoist.reikocars.not_that");
        }
        if (car.closed() != null) {
            return car.closed();
        }
        no = car.refusal(PartSlot.ENGINE, load.get(PartSlot.ENGINE));
        Build with = car.build().with(PartSlot.ENGINE, load.get(PartSlot.ENGINE));
        for (PartSlot slot : ON_ENGINE) {
            if (no == null && load.has(slot)) {
                no = Assembly.refusal(frame, with, slot, load.get(slot));
                with = with.with(slot, load.get(slot));
            }
        }
        return no;
    }

    /** Puts all this in {@code car}: the engine finger tight, or done up in creative. */
    public void in(Workpiece car, Player player) {
        car.claim(player);
        Fitted engine = load.get(PartSlot.ENGINE).withBolts(player.hasInfiniteMaterials() ? PartSlot.ENGINE.kind.bolts : 0);
        Build with = car.build().with(PartSlot.ENGINE, engine);
        for (PartSlot slot : ON_ENGINE) {
            if (load.has(slot)) {
                with = with.with(slot, load.get(slot));
            }
        }
        car.setBuild(with);
        car.settle(PartSlot.ENGINE, engine());
        if (engine.isTight()) {
            car.worked(player);
        }
    }
}
