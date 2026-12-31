package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.wheels.Mounting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The rules for building a trailer by hand: what goes where on its frame, and what comes with a part when it goes on or off. */
public final class TrailerAssembly {
    private TrailerAssembly() {
    }

    /** Why {@code fitted} can't go in {@code slot} of {@code build} as it stands, or null if it can. */
    @Nullable
    public static Component refusal(TrailerFrame frame, Build build, PartSlot slot, Fitted fitted) {
        CustomPart part = fitted.part();
        if (build.work().tacked() > 0) {
            return Component.translatable("custom.reikocars.weld.joints_to_do", build.work().tacked());
        }
        if (PartSlot.of(part.kind()).getFirst().isInside()) {
            return Component.translatable(part.kind().goesInCase() ? part.kind().group == PartKind.Group.TURBO ? "custom.reikocars.goes_in_turbo" : part.kind().group == PartKind.Group.BLOWER ? "custom.reikocars.goes_in_blower" : part.kind().group == PartKind.Group.COOLING ? "custom.reikocars.goes_in_cooling.radiator" : part.kind().group == PartKind.Group.FUEL ? "custom.reikocars.goes_in_fuel" : part.kind().group == PartKind.Group.NITROUS ? "custom.reikocars.goes_in_nitrous." + com.reiko.cars.nitrous.NitrousSystems.goesIn(part) : "custom.reikocars.goes_in_case" : "custom.reikocars.goes_in_engine", part.displayName());
        }
        if (slot.kind != part.kind() || !frame.has(slot)) {
            return Component.translatable("custom_trailer.reikocars.no_place", part.displayName());
        }
        if (part.isBike()) {
            return Component.translatable("custom.reikocars.for_bikes", part.displayName());
        }
        if (frame.type.isImplement() != part.isFarm()) {
            return Component.translatable(part.isFarm() ? "custom.reikocars.for_tractors" : "custom_trailer.reikocars.for_trailers", part.displayName());
        }
        if (!frame.goesOn(part) && frame.type.isImplement()) {
            return Component.translatable("custom_trailer.reikocars." + (part.kind() == PartKind.COUPLER ? frame.type.isCarried() ? "for_tongues" : "for_arms"
                    : part.stat("tool") >= TrailerFrame.FIRST_ON_CHASSIS ? "for_chassis" : frame.axles.length > 0 && part.stat("tool") == 9.0F ? "for_arms" : "for_bars"), part.displayName());
        }
        if (!frame.goesOn(part)) {
            return Component.translatable(frame.ball ? "custom_trailer.reikocars.for_fifth_wheels" : "custom_trailer.reikocars.for_tow_balls", part.displayName());
        }
        if (build.has(slot)) {
            return Component.translatable("custom.reikocars.taken", frame.slotName(slot), build.part(slot).displayName());
        }
        for (PartSlot need : frame.needs(slot)) {
            if (!build.has(need)) {
                return Component.translatable("custom.reikocars.needs_first", frame.slotName(need));
            }
        }
        Component sizes = Mounting.refusal(build, slot, part);
        if (sizes != null) {
            return sizes;
        }
        // What's round the load all has to go together: does it with this in it?
        Build then = build.with(slot, fitted);
        CustomPart sides = then.part(PartSlot.SIDES);
        CustomPart gate = then.part(PartSlot.GATE);
        CustomPart top = then.part(PartSlot.TRAILER_TOP);
        boolean shut = sides != null && sides.stat("shut") > 0.0F;
        boolean tank = sides != null && sides.stat("tank") > 0.0F;
        if (gate != null && (slot == PartSlot.GATE || slot == PartSlot.SIDES)) {
            if (tank) {
                return Component.translatable("custom_trailer.reikocars.no_gate_on_tank");
            }
            if (gate.stat("shut") > 0.0F && !shut) {
                return Component.translatable("custom_trailer.reikocars.gate_needs_body", gate.displayName());
            }
            if (gate.stat("shut") <= 0.0F && shut) {
                return Component.translatable("custom_trailer.reikocars.body_needs_doors", gate.displayName());
            }
        }
        if (top != null && sides != null && (slot == PartSlot.TRAILER_TOP || slot == PartSlot.SIDES)) {
            boolean over = !shut && !tank && !sides.is("side_stock") && !sides.is("side_logs") && (sides.stat("heap") <= 0.0F || top.is("top_tarp"));
            if (!over) {
                return Component.translatable("custom_trailer.reikocars.no_top", top.displayName(), sides.displayName());
            }
        }
        if (tank && then.has(PartSlot.TONGUE) && !frame.ball && frame.front == frame.nose && frame.coupler > frame.front && (slot == PartSlot.TONGUE || slot == PartSlot.SIDES)) {
            return Component.translatable("custom_trailer.reikocars.no_room_by_tank", then.part(PartSlot.TONGUE).displayName());
        }
        return null;
    }

    /** What rests on {@code slot}: it all has to come off first. (A tire comes off with its rim.) */
    static List<PartSlot> holds(TrailerFrame frame, PartSlot slot) {
        List<PartSlot> out = new ArrayList<>();
        for (PartSlot other : PartSlot.values()) {
            if (other.kind != PartKind.TIRE && frame.has(other) && frame.needs(other).contains(slot)) {
                out.add(other);
            }
        }
        return out;
    }

    /** Why what's in {@code slot} can't come off, or null if it can. */
    @Nullable
    public static Component stuck(TrailerFrame frame, Build build, PartSlot slot) {
        if (Mounting.stuck(build, slot) != null) {
            return Mounting.stuck(build, slot);
        }
        for (PartSlot other : holds(frame, slot)) {
            if (build.has(other)) {
                return Component.translatable("custom.reikocars.take_off_first", frame.slotName(other));
            }
        }
        return slot == PartSlot.SIDES && build.has(PartSlot.GATE) && build.part(PartSlot.GATE).stat("shut") > 0.0F
                ? Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.GATE)) : null;
    }

    /** See {@link Assembly#slotFor}: here, wheels fill the axles that are on. */
    @Nullable
    public static PartSlot slotFor(Layout layout, CustomPart part, Vec3 from, Vec3 way) {
        PartSlot best = null;
        double bestScore = Double.MAX_VALUE;
        for (PartSlot slot : PartSlot.of(part.kind())) {
            if (!layout.trailer.has(slot)) {
                continue;
            }
            double score = 0.0;
            float[] middle = layout.middle(slot, part);
            if (middle != null) {
                Vec3 to = new Vec3(middle[0], middle[1], middle[2]).subtract(from);
                double along = Math.max(0.0, to.dot(way));
                score = to.distanceTo(way.scale(along)) + 0.25 * along;
            }
            score += layout.build.has(slot) ? 2000.0 : refusal(layout.trailer, layout.build, slot, Fitted.tight(part)) != null ? 1000.0 : 0.0;
            if (score < bestScore) {
                bestScore = score;
                best = slot;
            }
        }
        return best;
    }

    /** Whether {@code slot} can fall off on the road when its bolts are loose: not what it's hitched and carried by. */
    static boolean falls(PartSlot slot) {
        return !slot.core && slot.kind != PartKind.TIRE && slot != PartSlot.DECK && slot != PartSlot.SIDES;
    }

    static int tires(Build build) {
        return (int) PartSlot.of(PartKind.TIRE).stream().filter(build::has).count();
    }

    /** Brings a part's wear to the trailer it's gone on. */
    static void settle(CustomTrailer trailer, PartSlot slot, ItemStack stack) {
        float worn = stack.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F);
        CarCondition condition = trailer.condition();
        if (slot.kind == PartKind.TIRE) {
            int on = tires(trailer.build());
            trailer.setCondition(condition.with(Part.TIRES, (condition.tires() * (on - 1) + worn) / Math.max(1, on)));
        } else if (slot.kind == PartKind.TRAILER_BRAKES) {
            trailer.setCondition(condition.with(Part.BRAKES, worn));
        }
    }

    /** What's in {@code slot} as an item, with its wear. */
    static ItemStack asItem(CustomTrailer trailer, PartSlot slot) {
        ItemStack stack = CustomPartItem.stack(trailer.build().get(slot));
        CarCondition condition = trailer.condition();
        float worn = slot.kind == PartKind.TIRE ? condition.tires() : slot.kind == PartKind.TRAILER_BRAKES ? condition.brakes() : 1.0F;
        if (worn < 0.995F) {
            stack.set(ModDataComponents.PART_CONDITION.get(), Math.round(worn * 100.0F) / 100.0F);
        }
        return stack;
    }

    /** Takes what's in {@code slot} off, and a rim's tire with it. */
    static List<ItemStack> takeOff(CustomTrailer trailer, PartSlot slot) {
        List<ItemStack> out = new ArrayList<>();
        Fitted on = trailer.build().get(slot);
        if (slot.kind == PartKind.RIM && trailer.build().has(slot.wheelmate())) {
            out.addAll(takeOff(trailer, slot.wheelmate()));
        }
        out.add(asItem(trailer, slot));
        trailer.setBuild(trailer.build().without(slot));
        // With none left of a set, there's nothing worn.
        if (slot.kind == PartKind.TIRE && tires(trailer.build()) == 0) {
            trailer.setCondition(trailer.condition().with(Part.TIRES, 1.0F));
        } else if (slot.kind == PartKind.TRAILER_BRAKES) {
            trailer.setCondition(trailer.condition().with(Part.BRAKES, 1.0F));
        }
        return Mounting.together(on, out);
    }

    /** {@code slot}'s part comes off on the road, bounced away as an item. */
    static void fallOff(CustomTrailer trailer, PartSlot slot, Vec3 moved) {
        Vec3 at = trailer.partPosition(slot);
        for (PartSlot other : holds(trailer.frame(), slot)) {
            if (trailer.build().has(other)) {
                fallOff(trailer, other, moved);
            }
        }
        for (ItemStack stack : takeOff(trailer, slot)) {
            ItemEntity item = new ItemEntity(trailer.level(), at.x, at.y + 0.2, at.z, stack);
            item.setDeltaMovement(moved.x * 0.4, 0.25, moved.z * 0.4);
            item.setPickUpDelay(20);
            trailer.level().addFreshEntity(item);
        }
        trailer.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.7F, 1.4F);
    }
}
