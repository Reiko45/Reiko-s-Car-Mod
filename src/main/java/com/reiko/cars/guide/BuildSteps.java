package com.reiko.cars.guide;

import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomCarItem;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.WrenchItem;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.welding.Seams;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wheels.WheelDesign;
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
import net.minecraft.world.level.block.Block;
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
                case SUSPENSION, SPRINGS, SHOCKS, SWAY_BAR, STEERING, BRAKE, BRAKE_BALANCE, HYDRAULIC_PUMPS, AXLE, EXTRA_AXLE -> GEAR;
                case RIM, TIRE -> WHEELS;
                case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, RADIATOR, BATTERY, NITROUS, CHARGE_PIPES, INTERCOOLER, BLOW_OFF, CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT, HEADERS, WATER_PUMP, COOLANT_HOSES, OIL_COOLER -> ENGINE;
                case TRANSMISSION, DRIVETRAIN, DIFFERENTIAL, EXHAUST, MUFFLER, EXHAUST_TIPS -> DRIVE;
                case TANK, PUMP, FUEL_LINES, PACK_MODULE, PACK_MANAGER, PACK_COOLER, CHARGE_PORT, HYBRID_PACK, ASSIST_MOTOR, GENERATOR -> FUEL;
                default -> slot.kind.group == PartKind.Group.NITROUS ? ENGINE : slot.kind.group == PartKind.Group.INTERIOR ? CABIN : slot.kind.group == PartKind.Group.EXTERIOR ? BODY : EXTRAS;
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
        /** Cut it right through behind the front doors, to make it longer. */
        CUT_THROUGH,
        /** Let Body Sections in there. */
        LET_IN,
        /** Cut through what holds the roof up, to lower it. */
        CUT_ROOF,
        LOWER_ROOF,
        /** Close what's been cut. */
        WELD,
        /** Make what this chapter's short of. */
        MAKE,
        /** Make one yourself: it's drawn up and worked by hand, at a bench of its own. */
        MAKE_OWN,
        /** Get tires they've pressed themselves onto their rims, at a Tire Machine: those go on the car together. */
        MOUNT_TIRE,
        /** Put on what's been made. */
        FIT,
        TIGHTEN,
        /** Craft an Engine Stand, or put the one they have down: something that goes on is built up on one first. */
        STAND,
        /** Put what's to be built up on the stand. */
        MOUNT,
        /** Put a part in it, there. */
        FIT_IN,
        TIGHTEN_IN,
        /** It's finished: take it off the stand. */
        TAKE_OFF,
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
     * @param stand the Engine Stand it's about, if it's not on the car that it's to be done: what's on that, then, is what {@code slot} is in
     */
    public record Now(Task task, Chapter chapter, List<Need> needs, @Nullable PartSlot slot, @Nullable Fitted part, @Nullable Component why, int done, int of, @Nullable BlockPos stand) {
        Now(Task task, Chapter chapter, List<Need> needs, @Nullable PartSlot slot, @Nullable Fitted part, @Nullable Component why, int done, int of) {
            this(task, chapter, needs, slot, part, why, done, of, null);
        }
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
        int tacked = on.work().tacked();
        if (tacked > 0) { // (a frame of somebody's own, new off the Frame Table: nothing goes on that yet)
            List<Need> needs = new ArrayList<>(List.of(need(player, new ItemStack(ModItems.WELDER.get()), 1), need(player, new ItemStack(ModItems.WELDING_ROD.get()), tacked)));
            needs.sort(Comparator.comparing(Need::met));
            return new Now(Task.WELD, Chapter.START, List.copyOf(needs), null, null, null, done, of);
        }
        Now longer = reshape(player, plan, car, Metalwork.Seam.MIDDLE, Chapter.START, done, of); // (while there's nothing on it yet to cut through)
        if (longer != null) {
            return longer;
        }
        for (Part part : parts(plan)) {
            List<PartSlot> open = part.slots.stream().filter(slot -> !on.has(slot) && car.frame().has(slot)).toList();
            for (PartSlot slot : open) {
                Now built = plan.build().get(slot).inside().isEmpty() ? null : buildUp(player, plan.build().get(slot), part.chapter, done, of);
                if (built != null) {
                    return built;
                }
            }
            if (!open.isEmpty()) {
                List<Need> needs = needs(player, car.frame(), plan.build(), open);
                if (needs.stream().anyMatch(need -> !need.met())) {
                    return make(part.chapter, needs, done, of);
                }
                PartSlot next = open.stream().filter(slot -> car.refusal(slot, plan.build().get(slot)) == null).findFirst().orElse(open.getFirst());
                Component no = car.refusal(next, plan.build().get(next));
                ItemStack tire = next.kind == PartKind.RIM || next.kind == PartKind.TIRE ? player.getInventory().items.stream().filter(stack -> Mounting.byHand(player, stack) != null).findFirst().orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
                if (!tire.isEmpty() && next.kind == PartKind.RIM) {
                    return new Now(Task.MOUNT_TIRE, part.chapter, List.of(need(player, new ItemStack(ModBlocks.TIRE_MACHINE.get()), 1)), null, null, null, done, of);
                }
                return new Now(Task.FIT, part.chapter, needs, next, plan.build().get(next), no == null && next.kind == PartKind.TIRE && !tire.isEmpty() ? Mounting.byHand(player, tire) : no, done, of);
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
        Now lower = reshape(player, plan, car, Metalwork.Seam.ROOF, Chapter.BODY, done, of); // (and that when there's a roof)
        if (lower != null) {
            return lower;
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

    /** They're short of some of {@code needs}: those that the Parts Bench makes all at once, and then the others, one bench at a time. */
    private static Now make(Chapter chapter, List<Need> needs, int done, int of) {
        List<Need> bench = needs.stream().filter(need -> madeAt(need.stack()) == null).toList();
        if (bench.stream().anyMatch(need -> !need.met())) {
            return new Now(Task.MAKE, chapter, bench, null, null, null, done, of);
        }
        Block at = madeAt(needs.stream().filter(need -> !need.met()).findFirst().orElseThrow().stack());
        return new Now(Task.MAKE_OWN, chapter, needs.stream().filter(need -> !need.met() && madeAt(need.stack()) == at).toList(), null, null, null, done, of);
    }

    /** Where {@code stack} gets made, if it's a part (or a frame) that people draw up and work by hand; or null if the Parts Bench turns it out. */
    @Nullable
    public static Block madeAt(ItemStack stack) {
        CustomPart part = CustomPartItem.of(stack);
        return part == null ? CustomCarItem.build(stack).work().form().design() == null ? null : ModBlocks.FRAME_TABLE.get() : switch (part.id()) {
            case WheelDesign.RIM -> ModBlocks.WHEEL_FOUNDRY.get();
            case WheelDesign.TIRE -> ModBlocks.TIRE_PRESS.get();
            case BrakeDesign.PART -> ModBlocks.BRAKE_BENCH.get();
            case HeaderDesign.PART -> ModBlocks.HEADER_BENCH.get();
            case com.reiko.cars.mufflers.MufflerDesign.PART -> ModBlocks.MUFFLER_BENCH.get();
            case com.reiko.cars.casting.BlockDesign.PART -> ModBlocks.ENGINE_FOUNDRY.get();
            case com.reiko.cars.bikeparts.TankDesign.PART, com.reiko.cars.bikeparts.BarsDesign.PART, com.reiko.cars.bikeparts.FairingDesign.PART, com.reiko.cars.bikeparts.TailDesign.PART,
                    com.reiko.cars.bikeparts.SaddleDesign.PART -> ModBlocks.MOTORCYCLE_BENCH.get();
            case com.reiko.cars.electric.hand.StatorDesign.PART, com.reiko.cars.electric.hand.RotorDesign.PART -> ModBlocks.WINDING_BENCH.get();
            case com.reiko.cars.electric.hand.CellDesign.PART -> ModBlocks.CELL_BENCH.get();
            case DashDesign.PART -> ModBlocks.DASH_BENCH.get();
            case GripDesign.WHEEL, GripDesign.KNOB -> ModBlocks.CARVING_BENCH.get();
            case com.reiko.cars.seats.SeatDesign.PART -> ModBlocks.SEAT_BENCH.get();
            case com.reiko.cars.cage.CageDesign.PART -> ModBlocks.CAGE_BENCH.get();
            case com.reiko.cars.speaker.BoxDesign.PART -> ModBlocks.SPEAKER_BENCH.get();
            case "grille_handmade", "bumper_front_handmade", "bumper_rear_handmade", "spoiler_handmade" -> ModBlocks.BODY_KIT_BENCH.get();
            case LampDesign.HEADLIGHTS, LampDesign.TAILLIGHTS -> ModBlocks.LAMP_BENCH.get();
            case "springs_handmade", "shocks_handmade", "fork_handmade", "bikeshocks_handmade" -> ModBlocks.SPRING_BENCH.get();
            default -> com.reiko.cars.sheet.Panel.of(part) == null ? null : ModBlocks.SHEET_BENCH.get();
        };
    }

    /** Before there's a car: what it takes to have a frame on the ground. */
    private static Now begin(Player player, FirstBuild guide, Blueprint plan, int of) {
        ItemStack frame = ShoppingList.of(plan, null, List.of()).lines().stream().filter(ShoppingList.Line::isFrame).findFirst().orElseThrow().stack();
        boolean carried = ShoppingList.of(plan, null, player.getInventory().items).lines().stream().filter(ShoppingList.Line::isFrame).allMatch(line -> line.missing() == 0);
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

    // ---- cutting and welding ----

    /** What's next for {@code car} to be as long as it's planned to be, or its roof as low; or null if it is, and it's all in one piece there. */
    @Nullable
    private static Now reshape(Player player, Blueprint plan, CustomCar car, Metalwork.Seam seam, Chapter chapter, int done, int of) {
        Metalwork.Form is = car.build().work().form();
        Metalwork.Form planned = plan.build().work().form();
        if (is.half() != Metalwork.Half.WHOLE || !car.frame().comesApart()) {
            return null;
        }
        boolean roof = seam == Metalwork.Seam.ROOF;
        List<Integer> cells = Seams.indexes(car.frame(), car.build(), seam);
        int more = roof ? planned.chop() - is.chop() : planned.stretch() - is.stretch();
        int open = (int) cells.stream().filter(cell -> car.build().work().cell(seam, cell) == Metalwork.CUT).count();
        if (cells.isEmpty() || more <= 0 && open == 0) {
            return null;
        }
        List<Need> needs = new ArrayList<>();
        Task task = more <= 0 ? Task.WELD : open < cells.size() ? roof ? Task.CUT_ROOF : Task.CUT_THROUGH : roof ? Task.LOWER_ROOF : Task.LET_IN;
        if (more > 0) {
            if (task != Task.LET_IN) {
                needs.add(need(player, new ItemStack(ModItems.ANGLE_GRINDER.get()), 1));
            }
            if (!roof) {
                needs.add(need(player, new ItemStack(ModItems.BODY_SECTION.get()), Math.ceilDiv(more, Metalwork.SECTION)));
            }
        }
        needs.add(need(player, new ItemStack(ModItems.WELDER.get()), 1));
        needs.add(need(player, new ItemStack(ModItems.WELDING_ROD.get()), more > 0 ? cells.size() : open));
        needs.sort(Comparator.comparing(Need::met));
        return new Now(task, chapter, List.copyOf(needs), null, null, null, done, of);
    }

    // ---- what's built up on a stand ----

    /** What's next for {@code planned} (an engine, a gearbox, a turbo and so on, with parts of its own in it) to be ready to go on the car, or null if it is, and they have it on them. */
    @Nullable
    private static Now buildUp(Player player, Fitted planned, Chapter chapter, int done, int of) {
        Fitted carried = null;
        for (ItemStack stack : player.getInventory().items) {
            CustomPart part = CustomPartItem.of(stack);
            if (part != null && part.kind() == planned.part().kind()) {
                Fitted is = CustomPartItem.fitted(stack, 0);
                if (isReady(is, planned)) {
                    return null;
                }
                carried = part.listed().equals(planned.part().listed()) ? is : carried;
            }
        }
        EngineStandBlockEntity stand = stand(player, planned);
        Fitted on = stand == null ? null : stand.engine();
        BlockPos at = stand == null ? null : stand.getBlockPos();
        if (on != null && isReady(on, planned)) {
            return new Now(Task.TAKE_OFF, chapter, List.of(), null, on, null, done, of, at);
        }
        Fitted base = on != null ? on : carried;
        List<PartSlot> missing = planned.inside().slots().stream().filter(slot -> base == null || !base.inside().has(slot)).toList();
        Map<CustomPart, Integer> wanted = new LinkedHashMap<>();
        if (base == null) {
            wanted.put(planned.part().listed(), 1);
        }
        missing.forEach(slot -> wanted.merge(planned.inside().part(slot).listed(), 1, Integer::sum));
        List<Need> needs = new ArrayList<>();
        wanted.forEach((part, count) -> needs.add(new Need(CustomPartItem.stack(Fitted.tight(part).withColor(part.factoryColor())),
                player.getInventory().items.stream().filter(stack -> CustomPartItem.of(stack) != null && CustomPartItem.of(stack).listed().equals(part)).mapToInt(ItemStack::getCount).sum(), count)));
        needs.sort(Comparator.comparing(Need::met));
        if (needs.stream().anyMatch(need -> !need.met())) {
            return make(chapter, needs, done, of);
        }
        if (stand == null) {
            return new Now(Task.STAND, chapter, List.of(need(player, new ItemStack(ModBlocks.ENGINE_STAND.get()), 1)), null, planned, null, done, of);
        }
        if (on == null) {
            return new Now(Task.MOUNT, chapter, List.of(), null, base == null ? planned : base, null, done, of, at);
        }
        // (Each is done up as soon as it's in: some of them are out of reach later on.)
        PartSlot loose = on.inside().slots().stream().filter(slot -> !on.inside().get(slot).isTight()).min(Comparator.comparing(slot -> stand.hidden(slot) != null)).orElse(null);
        if (loose != null) {
            return hasWrench(player) ? new Now(Task.TIGHTEN_IN, chapter, List.of(), loose, on.inside().get(loose), null, done, of, at)
                    : new Now(Task.WRENCH, chapter, List.of(need(player, new ItemStack(ModItems.CAR_WRENCH.get()), 1)), null, null, null, done, of);
        }
        PartSlot next = missing.stream().filter(slot -> stand.refusal(slot, planned.inside().get(slot)) == null).findFirst().orElse(missing.getFirst());
        return new Now(Task.FIT_IN, chapter, List.of(), next, planned.inside().get(next), stand.refusal(next, planned.inside().get(next)), done, of, at);
    }

    /** Whether there's nothing left to do to {@code is}, for it to do for {@code planned}: it runs, or it's got all in it that was planned. */
    private static boolean isReady(Fitted is, Fitted planned) {
        return Engines.isFinished(is) || is.part().listed().equals(planned.part().listed())
                && planned.inside().slots().stream().allMatch(slot -> is.inside().has(slot)) && is.inside().fitted().stream().allMatch(Fitted::isTight);
    }

    /** The Engine Stand by {@code player} with one like {@code planned} on it, or else one with nothing on it; or null. */
    @Nullable
    private static EngineStandBlockEntity stand(Player player, Fitted planned) {
        EngineStandBlockEntity best = null;
        BlockPos at = player.blockPosition();
        for (int x = at.getX() - BENCH >> 4; x <= at.getX() + BENCH >> 4; x++) {
            for (int z = at.getZ() - BENCH >> 4; z <= at.getZ() + BENCH >> 4; z++) {
                if (!player.level().hasChunk(x, z)) {
                    continue;
                }
                for (net.minecraft.world.level.block.entity.BlockEntity each : player.level().getChunk(x, z).getBlockEntities().values()) {
                    if (each instanceof EngineStandBlockEntity stand && stand.getBlockPos().closerThan(at, BENCH) && (stand.engine() == null
                            || stand.engine().part().listed().equals(planned.part().listed())) && (best == null || better(stand, best, at))) {
                        best = stand;
                    }
                }
            }
        }
        return best;
    }

    private static boolean better(EngineStandBlockEntity stand, EngineStandBlockEntity than, BlockPos at) {
        return (stand.engine() == null) != (than.engine() == null) ? stand.engine() != null : stand.getBlockPos().distSqr(at) < than.getBlockPos().distSqr(at);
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
        List<ItemStack> carried = new ArrayList<>();
        for (ItemStack stack : com.google.common.collect.Iterables.concat(player.getInventory().items, player.getInventory().offhand)) {
            // (wheels that are just alike go on top of each other)
            carried.addAll(Mounting.isWheel(stack) ? List.of(Mounting.rim(stack).copyWithCount(stack.getCount()), Mounting.tireOf(stack).copyWithCount(stack.getCount())) : List.of(stack));
        }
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
        return bench(player, ModBlocks.PARTS_BENCH.get());
    }

    /** The nearest {@code bench} by {@code player}, or null. */
    @Nullable
    public static BlockPos bench(Player player, Block bench) {
        BlockPos at = player.blockPosition();
        BlockPos nearest = null;
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-BENCH, -4, -BENCH), at.offset(BENCH, 4, BENCH))) {
            if (player.level().getBlockState(pos).is(bench) && (nearest == null || pos.distSqr(at) < nearest.distSqr(at))) {
                nearest = pos.immutable();
            }
        }
        return nearest;
    }

    /** The grade a plan's parts are made to: what its bench is to make them at. */
    static Grade grade(Build plan, CustomPart part) {
        return plan.slots().stream().map(plan::get).flatMap(fitted -> java.util.stream.Stream.concat(java.util.stream.Stream.of(fitted), fitted.inside().fitted().stream())).filter(fitted -> fitted.part().listed().equals(part)).map(Fitted::grade).max(Comparator.naturalOrder()).orElse(Grade.STOCK);
    }
}
