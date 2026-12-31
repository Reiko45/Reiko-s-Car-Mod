package com.reiko.cars.guide;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.WrenchItem;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What comes next in a build that somebody's being shown: worked out, every time it's asked, from the car as it stands and what the player's
 * carrying. So it doesn't matter in what order they do things, or if they've put something else on than what was planned: whatever's done is done.
 */
public final class BuildSteps {
    /** How far to drive it before it counts as built, in blocks. */
    public static final int DRIVE = 100;
    /** How far off the car's still in sight, in blocks. */
    private static final double SIGHT = 48.0;
    /** How far off a bench is still "the bench", in blocks. */
    private static final int BENCH = 12;

    /** The parts of the work, in the order they're done. */
    public enum Chapter {
        START, GEAR, WHEELS, ENGINE, DRIVE, FUEL, CABIN, BODY, EXTRAS, ROAD;

        public Component displayName() {
            return Component.translatable("first_build.reikocars.chapter." + name().toLowerCase(Locale.ROOT));
        }

        static Chapter of(PartSlot slot) {
            return switch (slot.kind) {
                case SUSPENSION, SPRINGS, SHOCKS, SWAY_BAR, STEERING, BRAKE, BRAKE_BALANCE, HYDRAULIC_PUMPS, AXLE -> GEAR;
                case RIM, TIRE -> WHEELS;
                case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, RADIATOR, BATTERY, NITROUS, CHARGE_PIPES, INTERCOOLER, BLOW_OFF, CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT -> ENGINE;
                case TRANSMISSION, DRIVETRAIN, DIFFERENTIAL, EXHAUST, MUFFLER, EXHAUST_TIPS -> DRIVE;
                case TANK, PUMP, PACK_MODULE, PACK_MANAGER, PACK_COOLER, CHARGE_PORT, HYBRID_PACK, ASSIST_MOTOR, GENERATOR -> FUEL;
                default -> slot.kind.group == PartKind.Group.INTERIOR ? CABIN : slot.kind.group == PartKind.Group.EXTERIOR ? BODY : EXTRAS;
            };
        }
    }

    /** What's to be done. */
    public enum Task {
        /** Craft a Parts Bench, or put the one they have down. */
        BENCH,
        WRENCH,
        /** Make the frame at the bench. */
        FRAME,
        PUT_DOWN,
        /** Go back to the car: it's out of sight. */
        GO_BACK,
        /** Make what this chapter's short of. */
        MAKE,
        /** Put on what's been made. */
        FIT,
        TIGHTEN,
        /** Something else stops it: what they put on instead isn't enough. */
        MEND,
        KEY,
        FUEL,
        DRIVE;

        /** What to do, in a line: with {@code what} it's to be done to. */
        public Component line(Object... what) {
            return Component.translatable("first_build.reikocars." + name().toLowerCase(Locale.ROOT), what);
        }
    }

    /** So many of one thing. */
    public record Need(ItemStack stack, int have, int needed) {
        public boolean met() {
            return have >= needed;
        }
    }

    /**
     * What's next.
     *
     * @param needs what it takes, and what there is of it
     * @param slot  the place on the car it's about, if it's about one
     * @param part  what goes there
     * @param done  how much of the car's together: parts that are on and tight, of {@code of}
     */
    public record Now(Task task, Chapter chapter, List<Need> needs, @Nullable PartSlot slot, @Nullable Fitted part, @Nullable Component why, int done, int of) {
    }

    /** One chapter's places, in an order that they'll go on in. */
    public record Part(Chapter chapter, List<PartSlot> slots) {
    }

    private record Key(CarType type, Build build) {
    }

    private static final Map<Key, List<Part>> PARTS = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, List<Part>> eldest) {
            return size() > 8;
        }
    };

    private BuildSteps() {
    }

    /** How to put {@code plan} together, chapter by chapter: everything goes on when its turn comes. */
    public static List<Part> parts(Blueprint plan) {
        synchronized (PARTS) {
            return PARTS.computeIfAbsent(new Key(plan.frame(), plan.build()), key -> List.copyOf(workOut(Planner.frame(key.type, key.build), key.build)));
        }
    }

    private static List<Part> workOut(FrameKind frame, Build build) {
        List<PartSlot> left = new ArrayList<>(Planner.order(frame, build));
        List<Part> out = new ArrayList<>();
        Build on = Build.EMPTY.withWork(build.work());
        boolean any = true;
        while (any && !left.isEmpty()) {
            any = false;
            for (Chapter chapter : Chapter.values()) {
                List<PartSlot> now = new ArrayList<>();
                for (PartSlot slot : List.copyOf(left)) {
                    if (Chapter.of(slot) != chapter || !holdsNothingUp(frame, on, build, left, slot)) {
                        continue;
                    }
                    now.add(slot);
                    left.remove(slot);
                    on = on.with(slot, build.get(slot));
                }
                if (!now.isEmpty()) {
                    out.add(new Part(chapter, List.copyOf(now)));
                    any = true;
                }
            }
        }
        if (!left.isEmpty()) { // (there's no way to put it on by hand: they'll be told why when they try)
            out.add(new Part(Chapter.EXTRAS, List.copyOf(left)));
        }
        return out;
    }

    /** Whether what goes in {@code slot} goes on now, and nothing that could go on before it would be stopped by it. */
    private static boolean holdsNothingUp(FrameKind frame, Build on, Build build, List<PartSlot> left, PartSlot slot) {
        if (Assembly.refusal(frame, on, slot, build.get(slot)) != null) {
            return false;
        }
        Build with = on.with(slot, build.get(slot));
        return left.stream().noneMatch(other -> other != slot && Assembly.refusal(frame, on, other, build.get(other)) == null && Assembly.refusal(frame, with, other, build.get(other)) != null);
    }

    // ---- what's next ----

    /** The car they're building: the one it's been so far, or else whichever by them is furthest along; or null if it's out of sight. */
    @Nullable
    public static CustomCar car(Player player, FirstBuild guide) {
        if (guide.plan() == null) {
            return null;
        }
        if (guide.car() != null) {
            CustomCar own = player.level().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(SIGHT), car -> car.getUUID().equals(guide.car())).stream().findFirst().orElse(null);
            if (own != null) {
                return own;
            }
        }
        return ShoppingList.carFor(guide.plan(), player);
    }

    /** What comes next, or null if there's nothing left to do. */
    @Nullable
    public static Now now(Player player, FirstBuild guide, @Nullable CustomCar car) {
        Blueprint plan = guide.plan();
        if (plan == null) {
            return null;
        }
        int of = plan.build().size();
        if (car == null) {
            return begin(player, guide, plan, of);
        }
        Build on = car.build();
        int done = (int) plan.build().slots().stream().filter(slot -> on.has(slot) && on.get(slot).isTight()).count();
        for (Part part : parts(plan)) {
            List<PartSlot> open = part.slots.stream().filter(slot -> !on.has(slot) && car.frame().has(slot)).toList();
            if (!open.isEmpty()) {
                List<Need> needs = needs(player, car.frame(), plan.build(), open);
                if (needs.stream().anyMatch(need -> !need.met())) {
                    return new Now(Task.MAKE, part.chapter, needs, null, null, null, done, of);
                }
                PartSlot next = open.stream().filter(slot -> car.refusal(slot, plan.build().get(slot)) == null).findFirst().orElse(open.getFirst());
                return new Now(Task.FIT, part.chapter, needs, next, plan.build().get(next), car.refusal(next, plan.build().get(next)), done, of);
            }
            Now loose = loose(player, car, on, part.slots, part.chapter, done, of);
            if (loose != null) {
                return loose;
            }
        }
        Now loose = loose(player, car, on, List.copyOf(on.slots()), Chapter.EXTRAS, done, of); // (or anything else they've put on)
        if (loose != null) {
            return loose;
        }
        if (!car.stats().canRun()) {
            return new Now(Task.MEND, Chapter.ROAD, List.of(), car.stats().problems.getFirst().slot(), null, BuildStats.message(car.stats().problems), done, of);
        }
        if (CarKeys.required(car) && !CarKeys.holds(player, car.lockCode())) {
            return new Now(Task.KEY, Chapter.ROAD, List.of(need(player, new ItemStack(ModItems.BLANK_KEY.get()), 1)), null, null, null, done, of);
        }
        if (!car.hasFuel()) {
            return new Now(Task.FUEL, Chapter.ROAD, List.of(), null, null, null, done, of);
        }
        return car.odometer() < DRIVE ? new Now(Task.DRIVE, Chapter.ROAD, List.of(), null, null, null, done, of) : null;
    }

    /** Before there's a car: what it takes to have a frame on the ground. */
    private static Now begin(Player player, FirstBuild guide, Blueprint plan, int of) {
        ItemStack frame = ShoppingList.of(plan, null, List.of()).lines().stream().filter(line -> line.part() == null).findFirst().orElseThrow().stack();
        boolean carried = ShoppingList.of(plan, null, player.getInventory().items).lines().stream().filter(line -> line.part() == null).allMatch(line -> line.missing() == 0);
        if (carried) {
            return new Now(Task.PUT_DOWN, Chapter.START, List.of(new Need(frame, 1, 1)), null, null, null, 0, of);
        }
        if (guide.car() != null) {
            return new Now(Task.GO_BACK, Chapter.START, List.of(), null, null, null, 0, of);
        }
        Need bench = need(player, new ItemStack(ModBlocks.PARTS_BENCH.get()), 1);
        if (bench(player) == null) {
            return new Now(Task.BENCH, Chapter.START, List.of(bench), null, null, null, 0, of);
        }
        if (!hasWrench(player)) {
            return new Now(Task.WRENCH, Chapter.START, List.of(need(player, new ItemStack(ModItems.CAR_WRENCH.get()), 1)), null, null, null, 0, of);
        }
        return new Now(Task.FRAME, Chapter.START, List.of(new Need(frame, 0, 1)), null, null, null, 0, of);
    }

    @Nullable
    private static Now loose(Player player, CustomCar car, Build on, List<PartSlot> slots, Chapter chapter, int done, int of) {
        List<PartSlot> loose = slots.stream().filter(slot -> on.has(slot) && !on.get(slot).isTight()).toList();
        if (loose.isEmpty()) {
            return null;
        }
        if (!hasWrench(player)) {
            return new Now(Task.WRENCH, chapter, List.of(need(player, new ItemStack(ModItems.CAR_WRENCH.get()), 1)), null, null, null, done, of);
        }
        // (What's in reach first: nothing behind something else can be got at.)
        PartSlot next = loose.stream().filter(slot -> car.hidden(slot) == null).findFirst().orElse(loose.getFirst());
        return new Now(Task.TIGHTEN, chapter, loose.stream().collect(java.util.stream.Collectors.groupingBy(slot -> on.part(slot), LinkedHashMap::new, java.util.stream.Collectors.counting()))
                .entrySet().stream().map(each -> new Need(CustomPartItem.stack(Fitted.tight(each.getKey())), 0, each.getValue().intValue())).toList(), next, on.get(next), null, done, of);
    }

    public static boolean hasWrench(Player player) {
        return player.getInventory().contains(WrenchItem::isWrench);
    }

    private static Need need(Player player, ItemStack stack, int needed) {
        return new Need(stack, player.getInventory().countItem(stack.getItem()), needed);
    }

    /** What the places {@code open} take, and how much of it they're carrying: anything else that goes there will do as well. */
    private static List<Need> needs(Player player, FrameKind frame, Build plan, List<PartSlot> open) {
        List<ItemStack> carried = new ArrayList<>(player.getInventory().items);
        carried.addAll(player.getInventory().offhand);
        int[] left = carried.stream().mapToInt(ItemStack::getCount).toArray();
        Map<CustomPart, int[]> counts = new LinkedHashMap<>();
        for (PartSlot slot : open) {
            CustomPart part = plan.part(slot).listed();
            int[] count = counts.computeIfAbsent(part, key -> new int[2]);
            count[1]++;
            for (boolean same : new boolean[] {true, false}) {
                int at = 0;
                while (at < left.length && (left[at] == 0 || !does(carried.get(at), part, slot, frame, same))) {
                    at++;
                }
                if (at < left.length) {
                    left[at]--;
                    count[0]++;
                    break;
                }
            }
        }
        List<Need> out = new ArrayList<>();
        counts.forEach((part, count) -> out.add(new Need(CustomPartItem.stack(Fitted.tight(part).withColor(part.factoryColor())), count[0], count[1])));
        out.sort(Comparator.comparing(Need::met));
        return out;
    }

    private static boolean does(ItemStack stack, CustomPart part, PartSlot slot, FrameKind frame, boolean same) {
        CustomPart is = CustomPartItem.of(stack);
        return is != null && (same ? is.listed().equals(part) : is.kind() == part.kind() && frame.takes(slot, is));
    }

    /** The Parts Bench by {@code player}, or null. */
    @Nullable
    public static BlockPos bench(Player player) {
        BlockPos at = player.blockPosition();
        BlockPos nearest = null;
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-BENCH, -4, -BENCH), at.offset(BENCH, 4, BENCH))) {
            if (player.level().getBlockState(pos).is(ModBlocks.PARTS_BENCH.get()) && (nearest == null || pos.distSqr(at) < nearest.distSqr(at))) {
                nearest = pos.immutable();
            }
        }
        return nearest;
    }

    /** The grade a plan's parts are made to: what its bench is to make them at. */
    static Grade grade(Build plan, CustomPart part) {
        return plan.slots().stream().map(plan::get).filter(fitted -> fitted.part().listed().equals(part)).map(Fitted::grade).max(Comparator.naturalOrder()).orElse(Grade.STOCK);
    }
}
