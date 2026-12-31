package com.reiko.cars.plan;

import com.reiko.cars.blower.Blowers;
import com.reiko.cars.car.CarType;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockPreset;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.AxleRoom;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.HeaderPipes;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashPreset;
import com.reiko.cars.electric.hand.CellPreset;
import com.reiko.cars.electric.hand.CoilPreset;
import com.reiko.cars.electric.hand.HandDesign;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripPreset;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatPreset;
import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.bikeparts.ShapedDesign;
import com.reiko.cars.bikeparts.TailDesign;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.tune.Harness;
import com.reiko.cars.turbo.Turbos;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Trying parts on a car that's only on paper. By hand, the hood has to come off before the engine can go in, and nothing goes on what isn't there
 * yet; here a part just goes on, and the rest of the car is put back round it by the same rules (see {@link Assembly}), in whatever order works.
 * What it stands on is put there too, if it's missing; and what there's no room for any more comes off, and is said so.
 */
public final class Planner {
    /** Somewhere parts go together: on a frame, or inside an engine or anything else that's built up on a stand. */
    private interface Bench {
        List<PartSlot> slots();

        List<PartSlot> needs(PartSlot slot);

        @Nullable
        Component refusal(Build build, PartSlot slot, Fitted fitted);

        /** Why {@code slot} can't be got at as {@code build} stands, or null if it can. */
        @Nullable
        Component reachable(Build build, PartSlot slot);

        /** Whether anything's ever got at from where that goes: only those are worth keeping for last. */
        boolean covers(PartSlot slot);
    }

    /**
     * What came of trying something.
     *
     * @param build   the car with it on; or as it was, if there's a {@code no}
     * @param added   what had to go on too, that wasn't there
     * @param dropped what had to come off
     * @param no      why it doesn't go on this car, or null if it does
     */
    public record Try(Build build, List<Fitted> added, List<Fitted> dropped, @Nullable Component no) {
        public boolean fits() {
            return no == null;
        }

        /** Whether it went on without anything having to come off. */
        public boolean clean() {
            return no == null && dropped.isEmpty();
        }
    }

    /** What's planned in one go: the places at one end of the car, or at both, or down both sides. */
    public record Row(PartKind kind, List<PartSlot> slots) {
        public PartSlot first() {
            return slots.getFirst();
        }

        /** What's there, or null: the first of them that's got anything in it. */
        @Nullable
        public Fitted in(Build build) {
            return slots.stream().map(build::get).filter(java.util.Objects::nonNull).findFirst().orElse(null);
        }

        /** "Front Rims", "Doors"; or for a place by itself, what that's called on {@code frame}. */
        public Component name(FrameKind frame) {
            if (slots.size() == 1) {
                return frame.slotName(first());
            }
            if (first().extraAxle() != null) {
                return Component.translatable("plan.reikocars.extra_" + kind.id(), first().corner() / 2 + 1);
            }
            String end = switch (kind) {
                case BRAKE, RIM, TIRE, DOOR -> slots.stream().allMatch(Planner::isFront) ? "front_" : slots.stream().noneMatch(Planner::isFront) ? "rear_" : "";
                default -> "";
            };
            return end.isEmpty() || !frame.has(PartSlot.DOOR_RL) && kind == PartKind.DOOR ? kind.displayName() : Component.translatable("plan.reikocars." + end + kind.id());
        }
    }

    /** How many parts it'll go through at most, putting a car right. */
    private static final int MOST_FIXES = 24;

    private Planner() {
    }

    /** What a car of {@code type} with {@code build} on it stands on. */
    public static FrameKind frame(CarType type, Build build) {
        return FrameKind.of(type).shaped(build.work());
    }

    // ---- the places on a car ----

    private static boolean isFront(PartSlot slot) {
        return slot.corner() >= 0 ? slot.corner() < 2 : slot == PartSlot.DOOR_FL || slot == PartSlot.DOOR_FR || slot == PartSlot.FRONT_SUSPENSION || slot == PartSlot.FRONT_SPRINGS || slot == PartSlot.FRONT_SHOCKS;
    }

    /**
     * Every place there is on {@code frame} with {@code build} on it, those that go in pairs together, in the order of the Parts Bench's pages. (There's one for
     * one more axle than it has, if there's room for that or could be; and an axle has places on it once it's there.)
     */
    public static List<Row> rows(FrameKind frame, Build build) {
        List<Row> out = new ArrayList<>();
        Set<PartSlot> done = EnumSet.noneOf(PartSlot.class);
        List<PartSlot> all = java.util.Arrays.stream(PartSlot.values()).filter(slot -> isThere(frame, build, slot)).filter(slot -> !slot.isInside())
                .sorted(java.util.Comparator.comparing((PartSlot slot) -> slot.kind.group).thenComparing(slot -> slot.kind)).toList();
        for (PartSlot slot : all) {
            if (!done.contains(slot)) {
                List<PartSlot> pair = pair(slot).stream().filter(other -> isThere(frame, build, other)).toList();
                done.addAll(pair);
                out.add(new Row(slot.kind, pair));
            }
        }
        return out;
    }

    /** Whether {@code slot} is a place that something can be planned for, as {@code build} stands. */
    public static boolean isThere(FrameKind frame, Build build, PartSlot slot) {
        if (slot.extraAxle() != null) {
            return frame.has(slot) && build.has(slot.extraAxle());
        }
        int n = PartSlot.EXTRA_AXLES.indexOf(slot);
        return n < 0 ? frame.has(slot) : AxleRoom.suits(frame) && (build.has(slot) || (n == 0 || build.has(PartSlot.EXTRA_AXLES.get(n - 1))) && (frame.has(slot) || AxleRoom.wants(frame, n) > 0));
    }

    /** The row that {@code slot} is in, or null if there's no such place. */
    @Nullable
    public static Row row(FrameKind frame, Build build, PartSlot slot) {
        return rows(frame, build).stream().filter(row -> row.slots.contains(slot)).findFirst().orElse(null);
    }

    /** What's planned with {@code slot}: the same thing on the other side, or a battery case's other modules. */
    private static List<PartSlot> pair(PartSlot slot) {
        return switch (slot.kind) {
            case BRAKE, RIM, TIRE -> PartSlot.of(slot.kind).stream().filter(other -> other.corner() / 2 == slot.corner() / 2).toList();
            case DOOR -> PartSlot.of(slot.kind).stream().filter(other -> isFront(other) == isFront(slot)).toList();
            case ROLLERS, TRACK, PACK_MODULE -> PartSlot.of(slot.kind);
            default -> List.of(slot);
        };
    }

    /** Whether the front and back of a car are usually given the same of these. */
    public static boolean isAtBothEnds(PartKind kind) {
        return switch (kind) {
            case BRAKE, RIM, TIRE, DOOR, SUSPENSION, SPRINGS, SHOCKS -> true;
            default -> false;
        };
    }

    /** The places {@code row} stands for: its own, and if it's to be {@code alike} at both ends (and on every axle between them), all the others like it. */
    public static List<PartSlot> alike(FrameKind frame, Build build, Row row, boolean alike) {
        return !alike || !isAtBothEnds(row.kind) ? row.slots : PartSlot.of(row.kind).stream().filter(slot -> isThere(frame, build, slot)).toList();
    }

    /** Where {@code part} goes, if it's picked for {@code row}: there, and if it's to be {@code alike}, at the other end too, wherever it fits. */
    public static List<PartSlot> places(FrameKind frame, Build build, Row row, CustomPart part, boolean alike) {
        return alike(frame, build, row, alike).stream().filter(slot -> frame.takes(slot, part) || slot.kind == PartKind.EXTRA_AXLE && part.kind() == PartKind.EXTRA_AXLE).toList();
    }

    // ---- how long it is ----

    /** {@code build} on a frame {@code sections} Body Sections longer than it is (or shorter); or null if it doesn't get that long, or an axle would have nowhere to be. */
    @Nullable
    public static Build longer(FrameKind frame, Build build, int sections) {
        Metalwork work = build.work();
        int stretch = work.form().stretch() + sections * Metalwork.SECTION;
        if (!frame.comesApart() || stretch < 0 || stretch > Metalwork.LONGEST) {
            return null;
        }
        Build out = build.withWork(work.withForm(work.form().stretched(stretch)));
        FrameKind then = frame(frame.type, out);
        float[] places = AxleRoom.places(then, out);
        for (int i = 0; i < places.length; i++) {
            if (build.has(PartSlot.EXTRA_AXLES.get(i)) && Float.isNaN(places[i])) {
                return null;
            }
        }
        return out;
    }

    /** How many sections longer than it has to be it'll make a car, at most, to have an axle clear of everything else. */
    private static final int SPARE = 3;

    /**
     * {@code build} with {@code axle} in {@code slot} (and nothing on that yet): where it'd go by itself, or else wherever nothing's in its way; and on a
     * longer frame, if that's what it takes. Null if there's nowhere.
     */
    @Nullable
    private static Build withAxle(FrameKind frame, Build build, PartSlot slot, Fitted axle) {
        int least = frame.has(slot) ? 0 : Math.ceilDiv(AxleRoom.wants(frame, PartSlot.EXTRA_AXLES.indexOf(slot)), Metalwork.SECTION);
        if (least == 0 && !frame.has(slot)) {
            return null;
        }
        for (int more = least; more <= least + SPARE; more++) {
            Build on = more == 0 ? build : longer(frame, build, more);
            if (on == null) {
                break;
            }
            FrameKind now = frame(frame.type, on);
            Set<Integer> settings = new LinkedHashSet<>(List.of(axle.setting(), 0));
            for (int off = 2; off <= now.tail - now.frontAxle; off += 2) { // (nearer to the back wheels first)
                settings.add(AxleRoom.at(now, on, slot, now.rearAxle - off));
                settings.add(AxleRoom.at(now, on, slot, now.rearAxle + off));
            }
            for (int setting : settings) {
                if (Assembly.refusal(now, on, slot, axle.withSetting(setting)) == null) {
                    return on.with(slot, axle.withSetting(setting));
                }
            }
        }
        return null;
    }

    // ---- putting something on ----

    /** {@code part}, new, as it'd be on a car painted {@code color}: with whatever was there's cover on it, if it was covered; and if others go in it, with those. */
    public static Fitted fresh(CustomPart part, Grade grade, PartSlot slot, boolean bike, int color, @Nullable Fitted old) {
        Fitted made = part.takesParts() ? Engines.stock(part, grade) : Fitted.tight(part).withGrade(grade);
        boolean own = Build.isOwnColor(slot, bike) || CustomPartItem.isTwoColored(part) || part.isLight() || slot.isInside() || slot == PartSlot.ENGINE;
        if (part.takesParts() && old != null && old.part().takesParts()) { // (what's in the old one goes in the new one, as far as it fits)
            Build inside = made.inside();
            for (PartSlot in : old.inside().slots()) {
                Try moved = put(new Case(made), Map.of(in, old.inside().get(in)), inside, null);
                inside = moved.clean() ? moved.build : inside;
            }
            made = made.withInside(inside);
        }
        return made.withColor(own ? part.factoryColor() : old == null ? color : old.color()).withCover(old != null && part.isCovered() ? old.cover() : null);
    }

    /** {@code part} tried in {@code places} of what's planned. (What it wants with it, a car that drove before gets: other tires for other rims, or a battery for a motor.) */
    public static Try fit(FrameKind frame, Build build, List<PartSlot> places, CustomPart part, Grade grade, int color) {
        Map<PartSlot, Fitted> wanted = new EnumMap<>(PartSlot.class);
        for (PartSlot slot : places) {
            Fitted old = build.get(slot);
            wanted.put(slot, old != null && old.part().equals(part) ? old.withGrade(grade).withInside(regraded(old.inside(), grade)) : fresh(part, grade, slot, frame.bike, color, old));
        }
        return fit(frame, build, wanted);
    }

    private static Build regraded(Build inside, Grade grade) {
        for (PartSlot slot : inside.slots()) {
            inside = inside.with(slot, inside.get(slot).withGrade(grade));
        }
        return inside;
    }

    /** The same for parts as they are, each in its place. */
    public static Try fit(FrameKind frame, Build build, Map<PartSlot, Fitted> wanted) {
        if (wanted.isEmpty()) {
            return new Try(build, List.of(), List.of(), Component.translatable("plan.reikocars.nowhere"));
        }
        for (PartSlot slot : PartSlot.EXTRA_AXLES) { // (it goes wherever there's room for it, and the car's made as long as that takes)
            if (wanted.containsKey(slot)) {
                Fitted axle = wanted.get(slot);
                Build with = withAxle(frame, build.without(slot), slot, axle.setting() == 0 && build.has(slot) ? axle.withSetting(build.get(slot).setting()) : axle);
                if (with == null) {
                    return new Try(build, List.of(), List.of(), Component.translatable("plan.reikocars.no_axle_room", axle.part().displayName()));
                }
                Map<PartSlot, Fitted> placed = new EnumMap<>(wanted);
                placed.put(slot, with.get(slot));
                Try out = fitted(frame(frame.type, with), build.has(slot) ? with : with.without(slot), placed);
                return out.fits() ? out : new Try(build, List.of(), List.of(), out.no);
            }
        }
        return fitted(frame, build, wanted);
    }

    private static Try fitted(FrameKind frame, Build build, Map<PartSlot, Fitted> wanted) {
        Component other = otherSort(build, wanted);
        if (other != null) {
            return new Try(build, List.of(), List.of(), other);
        }
        Fitted boost = wanted.getOrDefault(PartSlot.BOOST, build.get(PartSlot.BOOST));
        if (Blowers.DRIVE.stream().anyMatch(wanted::containsKey) && !Blowers.isBuilt(boost)) { // (a belt's no use to anything but one that's built up by hand)
            Fitted blower = CustomParts.of(PartKind.BOOST).stream().filter(CustomPart::isBlowerCase).filter(part -> frame.takes(PartSlot.BOOST, part))
                    .min(java.util.Comparator.comparingDouble(part -> part.value(Grade.STOCK))).map(part -> usual(frame, PartSlot.BOOST, part)).orElse(null);
            if (blower != null) {
                Map<PartSlot, Fitted> both = new EnumMap<>(wanted);
                both.put(PartSlot.BOOST, blower);
                Try with = fit(frame, build.without(PartSlot.BOOST), both);
                return with.fits() ? new Try(with.build, with(with.added, blower), boost == null ? with.dropped : with(with.dropped, boost), null) : new Try(build, List.of(), List.of(), with.no);
            }
        }
        Try out = put(new Frame(frame), wanted, build, slot -> everyday(frame, minding(build, wanted, slot), slot));
        if (!out.fits()) {
            return out;
        }
        out = joined(frame, new Try(wired(out.build), out.added, out.dropped, null), idle(out.build));
        // (An axle that's new gets brakes too, if the back one has them. It'd drive without.)
        out = joined(frame, out, PartSlot.of(PartKind.BRAKE).stream().filter(slot -> slot.extraAxle() != null && wanted.containsKey(slot.extraAxle()) && !build.has(slot.extraAxle()) && build.has(behind(slot))).toList());
        Set<PartSlot> before = wants(frame, build);
        Try mended = mend(frame, out, slot -> !before.contains(slot) && !wanted.containsKey(slot));
        if (wanted.containsKey(PartSlot.FRONT_SUSPENSION) && !wanted.containsKey(PartSlot.DRIVETRAIN)
                && new BuildStats(frame, mended.build).problems.stream().anyMatch(problem -> problem.reason() == BuildStats.Reason.NEEDS_DRIVEN_AXLE)) {
            // (A tractor's front axle that nothing turns: then it's the drive that has to change.)
            Try drive = mend(frame, new Try(mended.build.without(PartSlot.DRIVETRAIN), mended.added, mended.dropped, null), slot -> slot == PartSlot.DRIVETRAIN);
            List<Fitted> dropped = new ArrayList<>(drive.dropped);
            dropped.add(mended.build.get(PartSlot.DRIVETRAIN));
            return new Try(drive.build, drive.added, dropped, null);
        }
        return wanted.containsKey(PartSlot.HEADERS) ? mended : piped(frame, build, mended);
    }

    /** {@code tried} with headers on it that were drawn up like those that were on {@code before}, if those had to come off: for the engine there is now, and for whether a turbo stands on them. */
    private static Try piped(FrameKind frame, Build before, Try tried) {
        Fitted old = before.get(PartSlot.HEADERS);
        CustomPart from = before.part(PartSlot.ENGINE);
        CustomPart to = tried.build.part(PartSlot.ENGINE);
        if (!tried.fits() || old == null || tried.build.has(PartSlot.HEADERS) || from == null || to == null || HeaderPipes.layout(to) == null || !(old.part().design() instanceof HeaderDesign design)) {
            return tried;
        }
        HeaderDesign.Preset was = HeaderPipes.preset(design, from);
        if (was == null) {
            return tried; // (nobody but whoever bent them knows how they'd bend them for this one)
        }
        HeaderDesign.Preset now = HeaderPipes.isTurbo(tried.build.part(PartSlot.BOOST)) ? HeaderDesign.Preset.TURBO : was == HeaderDesign.Preset.TURBO ? HeaderDesign.Preset.LONG_TUBE : was;
        Fitted made = Fitted.tight(CustomParts.get(HeaderDesign.PART).with(HeaderPipes.ready(now, to))).withColor(old.color());
        Try with = put(new Frame(frame), Map.of(PartSlot.HEADERS, made), tried.build, null);
        return with.clean() ? new Try(with.build, with(tried.added, made), tried.dropped, null) : tried;
    }

    // ---- what's drawn up already ----

    /** The same, for a car on that frame: roll cages come measured for its cabin. */
    public static List<CustomPart> ready(FrameKind frame, Build build, PartKind kind) {
        com.reiko.cars.cage.CageRoom room = kind == PartKind.CAGE ? com.reiko.cars.cage.CageRoom.of(frame) : null;
        return room == null ? ready(build, kind) : cages(room);
    }

    private static List<CustomPart> cages(com.reiko.cars.cage.CageRoom room) {
        return java.util.Arrays.stream(com.reiko.cars.cage.CagePreset.values()).map(preset -> CustomParts.get(com.reiko.cars.cage.CageDesign.PART).with(preset.design(room))).toList();
    }

    /** Of what people draw up and make themselves, those that are there to begin with and that suit {@code build}: headers and mufflers for its engine, dashboards, seats, steering wheels, shift knobs, speaker boxes, grilles, bumpers and spoilers, springs, shocks and forks, gas tanks and handlebars for motorcycles, and coils, rotors and battery modules. */
    public static List<CustomPart> ready(Build build, PartKind kind) {
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (kind == PartKind.HEADERS && engine != null && HeaderPipes.layout(engine) != null) {
            boolean turbo = HeaderPipes.isTurbo(build.part(PartSlot.BOOST));
            return java.util.Arrays.stream(HeaderDesign.Preset.values()).filter(preset -> (preset == HeaderDesign.Preset.TURBO) == turbo)
                    .map(preset -> CustomParts.get(HeaderDesign.PART).with(HeaderPipes.ready(preset, engine))).toList();
        }
        if (kind == PartKind.MUFFLER) {
            return java.util.Arrays.stream(com.reiko.cars.mufflers.MufflerPreset.values()).map(preset -> CustomParts.get(com.reiko.cars.mufflers.MufflerDesign.PART).with(com.reiko.cars.custom.MufflerPipes.ready(preset, build))).toList();
        }
        if (kind == PartKind.STEERING_WHEEL || kind == PartKind.SHIFTER) {
            CustomPart plain = CustomParts.get(kind == PartKind.SHIFTER ? GripDesign.KNOB : GripDesign.WHEEL);
            List<CustomPart> grips = GripPreset.of(kind == PartKind.STEERING_WHEEL).stream().map(preset -> plain.with(preset.design)).toList();
            // (cars have no place for handlebars, and motorcycles none for steering wheels: that's up to the frame)
            return kind == PartKind.SHIFTER ? grips : java.util.stream.Stream.concat(grips.stream(),
                    java.util.Arrays.stream(BarsDesign.Preset.values()).map(preset -> CustomParts.get(BarsDesign.PART).with(preset.design))).toList();
        }
        if (kind == PartKind.CAGE) {
            return cages(com.reiko.cars.cage.CageRoom.LIST.get(com.reiko.cars.cage.Pick.CABIN.usual));
        }
        if (kind == PartKind.SEATS) {
            return java.util.stream.Stream.concat(SeatPreset.ALL.stream().map(preset -> CustomParts.get(SeatDesign.PART).with(preset.design)), shaped(SaddleDesign.samples())).toList();
        }
        if (kind == PartKind.FRONT || kind == PartKind.REAR) { // (these are only for motorcycles)
            return shaped(kind == PartKind.FRONT ? FairingDesign.samples() : TailDesign.samples()).toList();
        }
        if (kind == PartKind.SUBWOOFER) { // (whichever there's room for is up to the trunk)
            return com.reiko.cars.speaker.BoxPreset.ALL.stream().map(preset -> CustomParts.get(com.reiko.cars.speaker.BoxDesign.PART).with(preset.design)).toList();
        }
        if (kind == PartKind.ENGINE) {
            return java.util.Arrays.stream(BlockPreset.values()).map(preset -> CustomParts.get(BlockDesign.PART).with(preset.design)).toList();
        }
        if (kind == PartKind.STATOR || kind == PartKind.ROTOR) {
            return java.util.Arrays.stream(CoilPreset.values()).map(preset -> preset.design.made()).filter(part -> part.kind() == kind).toList();
        }
        if (kind == PartKind.PACK_MODULE) {
            return java.util.Arrays.stream(CellPreset.values()).map(preset -> preset.design.made()).toList();
        }
        List<CustomPart> kit = java.util.Arrays.stream(com.reiko.cars.bodykit.KitPreset.values()).map(preset -> CustomParts.get(preset.what.part).with(preset.design)).filter(part -> part.kind() == kind).toList();
        if (!kit.isEmpty()) {
            return kit;
        }
        if (kind == PartKind.SPRINGS || kind == PartKind.SHOCKS || kind == PartKind.SUSPENSION) { // (nor have they for a fork)
            return java.util.Arrays.stream(com.reiko.cars.springs.SpringPreset.values()).map(preset -> CustomParts.get(preset.design.part()).with(preset.design)).filter(part -> part.kind() == kind).toList();
        }
        if (kind == PartKind.TANK) { // (cars have no place for one of these, either)
            return java.util.Arrays.stream(TankDesign.Preset.values()).map(preset -> CustomParts.get(TankDesign.PART).with(preset.design)).toList();
        }
        return kind != PartKind.DASHBOARD ? List.of() : java.util.Arrays.stream(DashPreset.values()).filter(preset -> preset != DashPreset.BLANK)
                .map(preset -> CustomParts.get(DashDesign.PART).with(preset.design)).toList();
    }

    private static java.util.stream.Stream<CustomPart> shaped(List<? extends ShapedDesign> designs) {
        return designs.stream().map(design -> CustomParts.get(design.part()).with(design));
    }

    /** What {@code part} is called: and if it's a set of headers, a muffler, an engine block, a gas tank, handlebars, a fairing, a tail, a saddle or something electric that was drawn up already, which. */
    public static Component name(Build build, CustomPart part) {
        if (part.design() instanceof BlockDesign design && BlockPreset.of(design) != null) {
            return Component.translatable("plan.reikocars.ready", BlockPreset.of(design).displayName(), part.displayName());
        }
        if (part.design() instanceof SeatDesign design && SeatPreset.of(design) != null) {
            return Component.translatable("plan.reikocars.ready", SeatPreset.of(design).displayName(), part.displayName());
        }
        if (part.design() instanceof HandDesign made && (CoilPreset.of(made) != null || CellPreset.of(made) != null)) {
            return Component.translatable("plan.reikocars.ready", CoilPreset.of(made) != null ? CoilPreset.of(made).displayName() : CellPreset.of(made).displayName(), part.displayName());
        }
        for (TankDesign.Preset each : part.design() instanceof TankDesign ? TankDesign.Preset.values() : new TankDesign.Preset[0]) {
            if (each.design.equals(part.design())) {
                return Component.translatable("plan.reikocars.ready", each.displayName(), part.displayName());
            }
        }
        for (BarsDesign.Preset each : part.design() instanceof BarsDesign ? BarsDesign.Preset.values() : new BarsDesign.Preset[0]) {
            if (each.design.equals(part.design())) {
                return Component.translatable("plan.reikocars.ready", each.displayName(), part.displayName());
            }
        }
        if (part.design() instanceof ShapedDesign design) {
            for (ShapedDesign.Ready each : design.ready()) {
                if (each.design().equals(design)) {
                    return Component.translatable("plan.reikocars.ready", each.displayName(), part.displayName());
                }
            }
        }
        com.reiko.cars.mufflers.MufflerPreset can = part.design() instanceof com.reiko.cars.mufflers.MufflerDesign design ? com.reiko.cars.custom.MufflerPipes.preset(design) : null;
        if (can != null) {
            return Component.translatable("plan.reikocars.ready", can.displayName(), part.displayName());
        }
        CustomPart engine = build.part(PartSlot.ENGINE);
        HeaderDesign.Preset preset = engine != null && part.design() instanceof HeaderDesign design ? HeaderPipes.preset(design, engine) : null;
        return preset == null || preset == HeaderDesign.Preset.TURBO ? part.displayName() : Component.translatable("plan.reikocars.ready", preset.displayName(), part.displayName());
    }

    private static List<Fitted> with(List<Fitted> parts, Fitted more) {
        List<Fitted> out = new ArrayList<>(parts);
        out.add(more);
        return List.copyOf(out);
    }

    /** What does nothing at all by itself: the places {@code build} wants filled for what's on it to be of any use, though it'd drive without. */
    private static List<PartSlot> idle(Build build) {
        List<PartSlot> out = new ArrayList<>();
        Fitted boost = build.get(PartSlot.BOOST);
        if (Blowers.isBuilt(boost)) {
            out.addAll(Blowers.DRIVE);
        }
        if (Turbos.isBuilt(boost) || Blowers.isBuilt(boost) && Blowers.isHead(boost.part())) {
            out.add(PartSlot.CHARGE_PIPES);
        }
        if (NitrousSystems.isAny(build) && (!build.has(PartSlot.NITROUS) || NitrousSystems.hasOwn(build))) { // (a bottle's no use with nothing to come out of, and the other way round)
            out.add(PartSlot.NITROUS);
            out.add(PartSlot.NITROUS_LINES);
            if (NitrousSystems.stages(build).isEmpty()) {
                out.add(PartSlot.NITROUS_STAGE_1);
            }
            out.add(PartSlot.NITROUS_CONTROLLER);
        }
        out.removeIf(build::has);
        return out;
    }

    /** {@code tried} with the plainest part in each of those, if there's room for it: pipes for a turbo, or pulleys and a belt for a supercharger. */
    private static Try joined(FrameKind frame, Try tried, List<PartSlot> idle) {
        for (PartSlot slot : idle) {
            Build build = tried.build;
            Fitted part = frame.has(slot) ? everyday(frame, build, slot) : null;
            Try with = part == null ? tried : put(new Frame(frame), Map.of(slot, part), build, need -> null);
            if (part != null && with.clean()) {
                tried = new Try(with.build, with(tried.added, part), tried.dropped, null);
            }
        }
        return tried;
    }

    /** {@code build} with its engine's computer on the right wires for the engine there is now: on paper there's nothing to it. */
    private static Build wired(Build build) {
        Fitted computer = build.get(PartSlot.ENGINE_COMPUTER);
        CustomPart engine = build.part(PartSlot.ENGINE);
        return computer == null || engine == null || Engines.isMotor(engine) || Harness.missing(computer.tune(), computer.part(), engine).isEmpty() ? build
                : build.with(PartSlot.ENGINE_COMPUTER, computer.withTune(EngineTune.base(computer.tune(), engine).withWires(Harness.diagram(computer.part(), engine))));
    }

    /** Why a battery pack doesn't go with an engine that burns something, nor a fuel tank with a motor; and the same for their gearboxes. Or null. */
    @Nullable
    private static Component otherSort(Build build, Map<PartSlot, Fitted> wanted) {
        CustomPart engine = wanted.containsKey(PartSlot.ENGINE) ? wanted.get(PartSlot.ENGINE).part() : build.part(PartSlot.ENGINE);
        for (PartSlot slot : engine == null ? List.<PartSlot>of() : List.of(PartSlot.FUEL_TANK, PartSlot.TRANSMISSION)) {
            CustomPart part = wanted.containsKey(slot) ? wanted.get(slot).part() : null;
            if (part != null && (slot == PartSlot.FUEL_TANK ? part.isPack() : part.isSingleSpeed()) != Engines.isMotor(engine)) {
                return Component.translatable(Engines.isMotor(engine) ? "plan.reikocars.for_engines" : "plan.reikocars.for_motors", part.displayName());
            }
        }
        return null;
    }

    /** {@code part} tried inside the engine (or gearbox, or whatever's built up like one) in {@code slot}. */
    public static Try fitInside(FrameKind frame, Build build, PartSlot slot, PartSlot in, CustomPart part, Grade grade) {
        Fitted engine = build.get(slot);
        Fitted old = engine.inside().get(in);
        Fitted wanted = old != null && old.part().equals(part) ? old.withGrade(grade) : fresh(part, grade, in, false, part.factoryColor(), null);
        Fitted stock = Engines.stock(engine.part(), Grade.STOCK);
        Try inside = put(new Case(engine), Map.of(in, wanted), engine.inside(), need -> stock.inside().get(need));
        if (!inside.fits()) {
            return new Try(build, List.of(), List.of(), inside.no);
        }
        Try out = fit(frame, build, Map.of(slot, engine.withInside(inside.build)));
        List<Fitted> added = new ArrayList<>(inside.added);
        added.addAll(out.added);
        List<Fitted> dropped = new ArrayList<>(inside.dropped);
        dropped.addAll(out.dropped);
        return new Try(out.build, added, dropped, out.no);
    }

    /** All of {@code build} that goes on another frame, moved over to one of {@code to}; if it drove, it still will. (What was done to the old frame with a grinder stays behind.) */
    public static Try move(CarType from, CarType to, Build build) {
        if (from == to) {
            return new Try(build, List.of(), List.of(), null);
        }
        FrameKind frame = FrameKind.of(to);
        Set<PartSlot> before = wants(frame(from, build), build);
        Try out = put(new Frame(frame), Map.of(), build.withWork(com.reiko.cars.custom.Metalwork.NONE), null);
        return mend(frame, out, slot -> !before.contains(slot));
    }

    /** What's planned without what's in {@code places}, and without whatever that holds up. */
    public static Try without(FrameKind frame, Build build, List<PartSlot> places) {
        Build rest = build;
        for (PartSlot slot : places) {
            rest = rest.without(slot);
            for (PartSlot drive : slot == PartSlot.BOOST ? Blowers.DRIVE : List.<PartSlot>of()) {
                rest = rest.without(drive); // (there's nothing left for them to turn)
            }
        }
        Try out = put(new Frame(frame), Map.of(), rest, null);
        return places.contains(PartSlot.HEADERS) ? out : piped(frame, build, out);
    }

    /** The same inside what's in {@code slot}. */
    public static Try withoutInside(Build build, PartSlot slot, PartSlot in) {
        Fitted engine = build.get(slot);
        Try inside = put(new Case(engine), Map.of(), engine.inside().without(in), null);
        return new Try(build.with(slot, engine.withInside(inside.build)), List.of(), inside.dropped, null);
    }

    /** One battery module more or less in the case that's planned; the same sort as the rest. */
    public static Build modules(Build build, boolean more) {
        List<PartSlot> full = PartSlot.MODULES.stream().filter(build::has).toList();
        if (!more) {
            return full.size() < 2 ? build : build.without(full.getLast());
        }
        int room = build.has(PartSlot.FUEL_TANK) ? (int) build.part(PartSlot.FUEL_TANK).stat("modules") : 0;
        PartSlot next = PartSlot.MODULES.stream().limit(room).filter(slot -> !build.has(slot)).findFirst().orElse(null);
        return next == null || full.isEmpty() ? build : build.with(next, build.get(full.getLast()));
    }

    // ---- the everyday part for a place ----

    /** What usually goes in {@code slot} on {@code frame}: from the plainest list there is, or whatever a finished car like it has; or null if nothing does. */
    @Nullable
    public static Fitted everyday(FrameKind frame, Build build, PartSlot slot) {
        List<CustomPart> all = candidates(frame, build, slot);
        return all.isEmpty() ? null : usual(frame, build, slot, all.getFirst());
    }

    /** {@code build}, with what's {@code wanted} on it too if {@code slot} is for nitrous: what goes there depends on whether it's a kit or somebody's own. */
    private static Build minding(Build build, Map<PartSlot, Fitted> wanted, PartSlot slot) {
        if (slot == PartSlot.NITROUS || slot.kind.group == PartKind.Group.NITROUS) {
            for (Map.Entry<PartSlot, Fitted> each : wanted.entrySet()) {
                build = build.with(each.getKey(), each.getValue());
            }
        }
        return build;
    }

    /** What's in the same place on the back axle as {@code slot} is on one of the extra ones; or null if it's on neither. */
    @Nullable
    private static PartSlot behind(PartSlot slot) {
        return slot.extraAxle() == null ? null : PartSlot.of(slot.kind).stream().filter(other -> other.corner() == 2 + slot.corner() % 2).findFirst().orElseThrow();
    }

    /** {@code part} as it'd be in {@code slot} of {@code build}: on an extra axle, just as it is on the back one. */
    private static Fitted usual(FrameKind frame, Build build, PartSlot slot, CustomPart part) {
        Fitted like = behind(slot) == null ? null : build.get(behind(slot));
        return like != null && like.part().equals(part) ? like : usual(frame, slot, part);
    }

    private static Fitted usual(FrameKind frame, PartSlot slot, CustomPart part) {
        Fitted there = Examples.of(frame.type).get(slot);
        Fitted out = there != null && there.part().equals(part) && part.takesParts() ? there : fresh(part, Grade.STOCK, slot, frame.bike, part.factoryColor(), null);
        return com.reiko.cars.cooling.CoolingSystem.within(frame, out);
    }

    /** Every part that might go there, the most usual first: what the other parts call for (a battery pack, for a motor) and nothing else. */
    private static List<CustomPart> candidates(FrameKind frame, Build build, PartSlot slot) {
        CustomPart engine = build.part(PartSlot.ENGINE);
        boolean electric = engine != null && Engines.isMotor(engine);
        Set<CustomPart> out = new LinkedHashSet<>();
        if (behind(slot) != null && build.has(behind(slot))) {
            out.add(build.part(behind(slot)));
        }
        Fitted example = Examples.of(frame.type).get(behind(slot) != null ? behind(slot) : slot);
        List<CustomPart> ordinary = Examples.ordinary(frame);
        // (What's plain on a car isn't up to a truck; and at the back of a motorcycle, or of anything small, it's what it's sold with.)
        boolean own = frame.type.isHeavyFrame() || frame.type == CarType.MONSTER_FRAME || frame.toy != null || frame.farm;
        if (own && example != null) {
            out.add(example.part());
        }
        ordinary.stream().filter(part -> part.kind() == slot.kind).forEach(out::add);
        if (example != null) {
            out.add(example.part());
        }
        CustomParts.of(slot.kind).stream().filter(part -> (!part.takesParts() || part.isNitrousCase()) && !part.isHandmade()).sorted(java.util.Comparator.comparingDouble(part -> part.value(Grade.STOCK))).forEach(out::add);
        return out.stream().filter(part -> frame.takes(slot, part)).filter(part -> switch (slot) {
            case ENGINE -> Engines.isMotor(part) == electric && frame.hasRoomFor(part);
            case FUEL_TANK -> part.isPack() == electric && part.stat("modules") <= 0.0F;
            case TRANSMISSION -> part.isSingleSpeed() == electric;
            case NITROUS -> part.isOwnBottle() == NitrousSystems.isAny(build);
            case NITROUS_STAGE_1, NITROUS_STAGE_2, NITROUS_STAGE_3 -> NitrousSystems.refusal(build, part) == null;
            default -> true;
        }).toList();
    }

    // ---- what it still wants ----

    /** The places that keep {@code build} from driving: empty, or with the wrong thing in them. */
    public static Set<PartSlot> wants(FrameKind frame, Build build) {
        Set<PartSlot> out = EnumSet.noneOf(PartSlot.class);
        new BuildStats(frame, build).problems.forEach(problem -> {
            if (problem.slot() != null) {
                out.add(problem.slot().isInside() ? PartSlot.ENGINE : problem.slot()); // (something's missing from its engine)
            }
        });
        return out;
    }

    /** {@code build} with everyday parts wherever it wants one to drive. */
    public static Try finish(FrameKind frame, Build build) {
        return mend(frame, new Try(build, List.of(), List.of(), null), slot -> true);
    }

    /** {@code build} with the body and the inside of a finished car like it, wherever it hasn't any: nothing it has comes off for that. */
    public static Try dress(FrameKind frame, Build build, int color) {
        List<Fitted> added = new ArrayList<>();
        Build example = Examples.of(frame.type);
        List<PartSlot> slots = new ArrayList<>(frame.slots);
        slots.addAll(frame.slots); // (twice over: a cab's glass wants its roof on first)
        for (PartSlot slot : slots) {
            Fitted there = example.get(slot);
            boolean goes = switch (slot.kind) {
                case BRAKE, ALTERNATOR, RADIATOR, EXHAUST -> true; // (it'd drive without, for as long as that lasts)
                case SPOILER, ROOF_EXTRA, CAGE -> false;
                default -> slot.kind.group == PartKind.Group.EXTERIOR || slot.kind.group == PartKind.Group.INTERIOR;
            };
            if (there == null || build.has(slot) || !goes) {
                continue;
            }
            Try tried = fit(frame, build, List.of(slot), there.part(), there.grade(), color);
            if (tried.clean()) {
                build = tried.build;
                added.add(there);
                added.addAll(tried.added);
            }
        }
        return new Try(build, added, List.of(), null);
    }

    /** Whether there's anything {@link #dress} would do. */
    public static boolean isUndressed(FrameKind frame, Build build) {
        Build example = Examples.of(frame.type);
        return List.of(PartSlot.FRONT_END, PartSlot.REAR_BODY, PartSlot.WINDSHIELD, PartSlot.HOOD, PartSlot.DOOR_FL, PartSlot.HEADLIGHTS, PartSlot.TAILLIGHTS, PartSlot.FENDERS,
                PartSlot.BRAKES_RL, PartSlot.EXHAUST).stream()
                .anyMatch(slot -> example.has(slot) && !build.has(slot) && frame.has(slot));
    }

    /** What {@code tried} came to, with everyday parts wherever it wants one to drive that {@code minding} says to mind about. */
    private static Try mend(FrameKind frame, Try tried, java.util.function.Predicate<PartSlot> minding) {
        Build build = tried.build;
        List<Fitted> added = new ArrayList<>(tried.added);
        List<Fitted> dropped = new ArrayList<>(tried.dropped);
        Set<PartSlot> given = EnumSet.noneOf(PartSlot.class);
        for (int i = 0; i < MOST_FIXES; i++) {
            PartSlot slot = wants(frame, build).stream().filter(minding).filter(each -> !given.contains(each)).findFirst().orElse(null);
            if (slot == null) {
                break;
            }
            given.add(slot);
            Fitted there = build.get(slot);
            if (there != null && there.part().takesParts() && !Engines.isFinished(there)) {
                Build inside = there.inside();
                Fitted stock = Engines.stock(there.part(), there.grade());
                build = build.with(slot, there.withInside(put(new Case(there), Map.of(), filled(inside, stock.inside()), null).build));
                continue;
            }
            // (Four tires, not one at a time.)
            List<PartSlot> alike = PartSlot.of(slot.kind).stream().filter(other -> other.corner() >= 0 && frame.has(other)).toList();
            for (CustomPart part : candidates(frame, build, slot).stream().limit(MOST_FIXES).toList()) {
                Map<PartSlot, Fitted> wanted = new EnumMap<>(PartSlot.class);
                Set<PartSlot> wants = wants(frame, build);
                for (PartSlot other : alike) {
                    if (wants.contains(other) && minding.test(other) && frame.takes(other, part)) {
                        wanted.put(other, usual(frame, build, other, part));
                    }
                }
                wanted.putIfAbsent(slot, usual(frame, build, slot, part));
                Build now = slot == PartSlot.FUEL_TANK && part.stat("modules") <= 0.0F ? emptied(build) : build;
                Try fixed = put(new Frame(frame), wanted, now, need -> everyday(frame, minding(now, wanted, need), need));
                if (fixed.clean() && !wants(frame, fixed.build).contains(slot) && !(slot == PartSlot.DRIVETRAIN && !wants(frame, build).containsAll(wants(frame, fixed.build)))) {
                    build.slots().stream().filter(other -> !now.has(other)).map(build::get).forEach(dropped::add);
                    build = fixed.build;
                    wanted.values().forEach(added::add);
                    added.addAll(fixed.added);
                    given.addAll(wanted.keySet());
                    break;
                }
            }
        }
        return new Try(build, List.copyOf(added), dropped, null);
    }

    /** {@code build} without anything that goes in a battery case: what's to go where that is has no room for it. */
    private static Build emptied(Build build) {
        for (PartSlot slot : build.slots()) {
            build = slot.kind == PartKind.PACK_MODULE || slot.kind == PartKind.PACK_MANAGER || slot.kind == PartKind.PACK_COOLER ? build.without(slot) : build;
        }
        return build;
    }

    private static Build filled(Build inside, Build stock) {
        for (PartSlot slot : stock.slots()) {
            inside = inside.has(slot) ? inside : inside.with(slot, stock.get(slot));
        }
        return inside;
    }

    // ---- in what order it goes together ----

    /**
     * The places of {@code build} in an order it can be put together by hand from the bare frame, without anything having to come off again: from
     * the ground up, the hood after the engine, the wheels after the brakes. (Parts that can't go on at all are left out.)
     */
    public static List<PartSlot> order(FrameKind frame, Build build) {
        List<PartSlot> order = new ArrayList<>();
        put(new Frame(frame), Map.of(), build, null, order);
        return order;
    }

    // ---- the work ----

    private static Try put(Bench bench, Map<PartSlot, Fitted> wanted, Build around, @Nullable java.util.function.Function<PartSlot, Fitted> usual) {
        return put(bench, wanted, around, usual, new ArrayList<>());
    }

    /**
     * Puts {@code wanted} on, and what's in {@code around} round it. What's wanted goes on as soon as it can, and stays on whatever else has to go;
     * what would be in the way of something that's still to come waits for that. {@code order} gets every place, as it's filled.
     *
     * @param usual gives what a place it needs gets if there's nothing in it, or null to leave it at that
     */
    private static Try put(Bench bench, Map<PartSlot, Fitted> wanted, Build around, @Nullable java.util.function.Function<PartSlot, Fitted> usual, List<PartSlot> order) {
        Map<PartSlot, Fitted> rest = new EnumMap<>(PartSlot.class);
        around.slots().stream().filter(slot -> !wanted.containsKey(slot)).forEach(slot -> rest.put(slot, around.get(slot)));
        Map<PartSlot, Fitted> left = new EnumMap<>(PartSlot.class);
        left.putAll(wanted);
        List<Fitted> added = new ArrayList<>();
        List<PartSlot> under = new ArrayList<>(wanted.keySet()); // (what's wanted, and all it stands on)
        for (int i = 0; i < under.size(); i++) {
            for (PartSlot need : bench.needs(under.get(i))) {
                if (!under.contains(need)) {
                    under.add(need);
                    Fitted fitted = usual == null || rest.containsKey(need) ? null : usual.apply(need);
                    if (fitted != null) {
                        rest.put(need, fitted);
                        added.add(fitted);
                    }
                }
            }
        }
        List<PartSlot> slots = new ArrayList<>(bench.slots());
        slots.sort(java.util.Comparator.comparing(slot -> !under.contains(slot))); // (those first, so that it's what's wanted that has its way)
        slots.removeIf(slot -> !rest.containsKey(slot) && !wanted.containsKey(slot));
        List<Fitted> dropped = new ArrayList<>();
        Build build = Build.EMPTY.withWork(around.work());
        boolean patient = true;
        while (!left.isEmpty() || !rest.isEmpty()) {
            boolean moved = false;
            for (PartSlot slot : slots) {
                build = place(bench, build, left, rest, patient, order);
                Fitted fitted = rest.get(slot);
                if (fitted == null || bench.refusal(build, slot, fitted) != null || patient && isInTheWay(bench, build, slot, fitted, left, rest)) {
                    continue;
                }
                Build with = build.with(slot, fitted);
                rest.remove(slot);
                if (spoils(bench, build, with, slot, left)) {
                    dropped.add(fitted);
                    continue;
                }
                build = with;
                order.add(slot);
                moved = true;
                if (!patient) {
                    break; // (that's one thing out of the way: the rest may go on as they should again)
                }
            }
            int before = left.size();
            build = place(bench, build, left, rest, patient, order);
            if (moved || left.size() < before) {
                patient = true;
            } else if (patient) {
                patient = false; // (what's being waited for isn't coming)
            } else {
                break;
            }
        }
        if (!left.isEmpty()) {
            Map.Entry<PartSlot, Fitted> first = left.entrySet().iterator().next();
            // It isn't the hood that's to blame (that waits for whatever goes under it), nor something that went on before there was a place for this:
            // so whatever makes a difference comes off, one after the other, and either it fits then, or what's still said is the true reason.
            Build open = build;
            for (PartSlot slot : build.slots()) {
                open = bench.covers(slot) ? open.without(slot) : open;
            }
            Component no = bench.refusal(open, first.getKey(), first.getValue());
            Build clear = around;
            List<Fitted> off = new ArrayList<>();
            for (boolean more = true; more && no != null; ) {
                more = false;
                for (PartSlot slot : open.slots()) {
                    Component then = wanted.containsKey(slot) || under.contains(slot) ? no : bench.refusal(open.without(slot), first.getKey(), first.getValue());
                    if (then == null || !then.equals(no)) {
                        if (clear.has(slot)) {
                            off.add(clear.get(slot));
                            clear = clear.without(slot);
                        }
                        open = open.without(slot);
                        no = then;
                        more = true;
                        break;
                    }
                }
            }
            if (no == null && !off.isEmpty()) {
                List<PartSlot> again = new ArrayList<>();
                Try without = put(bench, wanted, clear, usual, again);
                if (without.fits()) {
                    order.clear();
                    order.addAll(again);
                    for (Fitted each : without.dropped) {
                        off = with(off, each);
                    }
                    return new Try(without.build, without.added, List.copyOf(off), null);
                }
            }
            return new Try(around, List.of(), List.of(), no == null ? Component.translatable("plan.reikocars.nowhere") : no);
        }
        dropped.addAll(rest.values());
        added.removeIf(dropped::remove);
        return new Try(build, List.copyOf(added), List.copyOf(dropped), null);
    }

    /** Puts on whatever of {@code left} can go on now. */
    private static Build place(Bench bench, Build build, Map<PartSlot, Fitted> left, Map<PartSlot, Fitted> rest, boolean patient, List<PartSlot> order) {
        for (PartSlot slot : left.isEmpty() ? List.<PartSlot>of() : List.copyOf(left.keySet())) {
            Fitted fitted = left.get(slot);
            if (bench.refusal(build, slot, fitted) == null && !(patient && isInTheWay(bench, build, slot, fitted, left, rest))) {
                build = build.with(slot, fitted);
                left.remove(slot);
                order.add(slot);
            }
        }
        return build;
    }

    /** Whether something that's still to come couldn't be got at any more with {@code fitted} on. */
    private static boolean isInTheWay(Bench bench, Build build, PartSlot slot, Fitted fitted, Map<PartSlot, Fitted> left, Map<PartSlot, Fitted> rest) {
        if (!bench.covers(slot)) {
            return false;
        }
        Build with = build.with(slot, fitted);
        for (Map<PartSlot, Fitted> later : List.of(left, rest)) {
            for (PartSlot other : later.keySet()) {
                if (other != slot && bench.reachable(with, other) != null && bench.reachable(build, other) == null) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether something that was wanted could go on before {@code slot} was filled, and can't now. */
    private static boolean spoils(Bench bench, Build build, Build with, PartSlot slot, Map<PartSlot, Fitted> left) {
        for (Map.Entry<PartSlot, Fitted> each : left.entrySet()) {
            if (bench.refusal(with, each.getKey(), each.getValue()) != null && bench.refusal(build, each.getKey(), each.getValue()) == null) {
                return true;
            }
        }
        return false;
    }

    /** A car's frame. */
    private record Frame(FrameKind frame) implements Bench {
        @Override
        public List<PartSlot> slots() {
            if (PartSlot.EXTRA_AXLES.stream().noneMatch(frame::has)) {
                return frame.slots;
            }
            // (The frame's own list goes by what it has at any length: what there's only room for on this one comes after.)
            List<PartSlot> all = new ArrayList<>(frame.slots);
            java.util.Arrays.stream(PartSlot.values()).filter(slot -> slot.isExtra() && frame.has(slot) && !all.contains(slot)).sorted(java.util.Comparator.comparing((PartSlot slot) -> slot.kind == PartKind.TIRE)
                    .thenComparing(slot -> slot.kind != PartKind.EXTRA_AXLE)).forEach(all::add);
            return all;
        }

        @Override
        public List<PartSlot> needs(PartSlot slot) {
            return frame.needs(slot);
        }

        @Override
        public Component refusal(Build build, PartSlot slot, Fitted fitted) {
            return Assembly.refusal(frame, build, slot, fitted);
        }

        @Override
        public Component reachable(Build build, PartSlot slot) {
            return Assembly.reachable(frame, build, slot);
        }

        @Override
        public boolean covers(PartSlot slot) {
            return slot == PartSlot.HOOD || slot.kind == PartKind.RIM || frame.bike && slot == PartSlot.FRONT_END;
        }
    }

    /** An engine's block, or the case of something else that's built up. */
    private record Case(Fitted engine) implements Bench {
        @Override
        public List<PartSlot> slots() {
            return Engines.slots(engine.part());
        }

        @Override
        public List<PartSlot> needs(PartSlot slot) {
            return Engines.needs(engine.part(), slot);
        }

        @Override
        public Component refusal(Build build, PartSlot slot, Fitted fitted) {
            return Engines.refusal(engine.withInside(build), slot, fitted.part());
        }

        @Override
        public Component reachable(Build build, PartSlot slot) {
            return Engines.reachable(engine.withInside(build), slot);
        }

        @Override
        public boolean covers(PartSlot slot) {
            return true;
        }
    }
}
