package com.reiko.cars.welding;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Past;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.welding.Seams.Aim;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Cutting a custom car up and welding it back together, on the server: its seams, a bit at a time; its roof let down or put back; body
 * sections let in to make it longer; and the two halves of one pulled apart, or of any two joined.
 */
public final class Welding {
    /** How far apart two halves may be to be joined, from the one's cut end to the other's, in blocks. */
    private static final double REACH = 5.0;
    /** How far each half rolls when they're pulled apart, in blocks. */
    private static final double APART = 0.45;

    private Welding() {
    }

    // ---------------------------------------------------------------- the rules

    /** Why {@code player} can't work on {@code car} right now, or null if they can. */
    @Nullable
    static Component refusal(Player player, Workpiece car) {
        Component no = car.mayNot(player);
        return no != null ? no : ((net.minecraft.world.entity.Entity) car).isVehicle() ? Component.translatable("custom.reikocars.weld.everyone_out") : null;
    }

    /** What there's no half of: it goes from one end of a car to the other. In the order it comes off. */
    private static final PartSlot[] LONG = {PartSlot.ROOF_EXTRA, PartSlot.TRACK_LEFT, PartSlot.TRACK_RIGHT, PartSlot.ROLLERS_LEFT, PartSlot.ROLLERS_RIGHT, PartSlot.EXTRA_AXLE_1, PartSlot.EXTRA_AXLE_2};

    /** Why {@code car}, which is cut right through, can't be pulled apart; or null if it can. */
    @Nullable
    static Component cantPart(CustomCar car) {
        Build build = car.build();
        return build.has(PartSlot.ROOF_EXTRA) ? Component.translatable("custom.reikocars.weld.take_off", build.part(PartSlot.ROOF_EXTRA).displayName())
                : build.has(PartSlot.ROLLERS_LEFT) || build.has(PartSlot.ROLLERS_RIGHT) ? Component.translatable("custom.reikocars.weld.take_off",
                        build.part(build.has(PartSlot.ROLLERS_LEFT) ? PartSlot.ROLLERS_LEFT : PartSlot.ROLLERS_RIGHT).displayName())
                : build.has(PartSlot.EXTRA_AXLE_1) || build.has(PartSlot.EXTRA_AXLE_2) ? Component.translatable("custom.reikocars.weld.take_off",
                        build.part(build.has(PartSlot.EXTRA_AXLE_1) ? PartSlot.EXTRA_AXLE_1 : PartSlot.EXTRA_AXLE_2).displayName())
                : isPack(build) ? Component.translatable("custom.reikocars.weld.take_off", build.part(PartSlot.FUEL_TANK).displayName())
                : isBusy(car) ? Component.translatable("custom.reikocars.weld.unhitch")
                : !car.bed().isEmpty() ? Component.translatable("custom.reikocars.weld.empty_trunk") : null;
    }

    /** Why a piece can't come out of the middle of {@code car} again: it's what makes room for one of its axles. Null if it can. */
    @Nullable
    static Component cantShorten(CustomCar car) {
        Metalwork work = car.build().work();
        FrameKind shorter = car.frame().uncut().shaped(work.withForm(work.form().stretched(work.form().stretch() - Metalwork.SECTION)));
        for (PartSlot axle : new PartSlot[] {PartSlot.EXTRA_AXLE_2, PartSlot.EXTRA_AXLE_1}) {
            if (car.build().has(axle) && Float.isNaN(com.reiko.cars.custom.AxleRoom.places(shorter, car.build())[PartSlot.EXTRA_AXLES.indexOf(axle)])) {
                return Component.translatable("custom.reikocars.weld.take_off", car.build().part(axle).displayName());
            }
        }
        return null;
    }

    private static boolean isBusy(CustomCar car) {
        return car.trailer() != null || car.towed() != null || car.isPassenger() || !car.winchHook().isStowed();
    }

    /** A battery pack, which lies under the whole of the floor. */
    private static boolean isPack(Build build) {
        CustomPart tank = build.part(PartSlot.FUEL_TANK);
        return tank != null && tank.isPack();
    }

    // ---------------------------------------------------------------- halves

    private static Metalwork half(@Nullable FrameDesign design, Half half, int chop, int rearChop, long roof, String joints) {
        return new Metalwork(new Form(chop, rearChop, 0, half, null, design, null), roof, 0L, joints);
    }

    /** What sort of car {@code work}'s back half is off, if it's on a car of type {@code front}; and the frame that was. */
    private static CarType rearType(CarType front, Metalwork work) {
        return work.form().rear() == null ? front : work.form().rear();
    }

    @Nullable
    private static FrameDesign rearDesign(Metalwork work) {
        return work.form().rear() == null ? work.form().design() : work.form().rearDesign();
    }

    /** What of {@code build} there'd be something of on that {@code half} of a car on {@code kind}. */
    private static Set<PartSlot> on(FrameKind kind, Build build, Half half) {
        Set<PartSlot> out = EnumSet.noneOf(PartSlot.class);
        Layout.of(kind, build.withWork(half(kind.form.design(), half, 0, 0, 0L, ""))).pieces.forEach(piece -> {
            if (piece.slot != null) {
                out.add(piece.slot);
            }
        });
        // (What has nothing to show for itself goes with the front.)
        if (half == Half.FRONT) {
            Set<PartSlot> behind = on(kind, build, Half.REAR);
            build.slots().stream().filter(slot -> !behind.contains(slot)).forEach(out::add);
        }
        return out;
    }

    /** On half a car: the parts that are only what was left of one when it was cut through. The front half keeps those, and these come off with nothing. */
    public static Set<PartSlot> offcuts(FrameKind frame, Build build) {
        if (frame.form.half() != Half.REAR) {
            return Set.of();
        }
        Set<PartSlot> out = on(frame.uncut(), build, Half.FRONT);
        out.retainAll(build.slots());
        return out;
    }

    /** One half of a car on frame {@code type} that has {@code build} on it, with what goes with that half. */
    public static Build half(CarType type, Build build, Half half) {
        FrameKind kind = FrameKind.of(type);
        Build whole = build.withWork(Metalwork.NONE);
        for (PartSlot slot : LONG) {
            whole = whole.without(slot);
        }
        for (PartSlot slot : PartSlot.values()) {
            whole = slot.isExtra() ? whole.without(slot) : whole; // (and what's on its axles past the second)
        }
        Set<PartSlot> ahead = on(kind, whole, Half.FRONT);
        Set<PartSlot> there = half == Half.FRONT ? ahead : on(kind, whole, Half.REAR);
        Build out = whole;
        for (PartSlot slot : whole.slots()) {
            out = there.contains(slot) ? out : out.without(slot);
        }
        return out.withWork(half(null, half, 0, 0, 0L, ""));
    }

    /** What's been done to a car's metal, in a line or two: how low and how long it is, and out of what; nothing if that's nothing. */
    public static java.util.List<Component> lines(CarType type, Build build) {
        Metalwork work = build.work();
        Form form = work.form();
        java.util.List<Component> out = new java.util.ArrayList<>();
        if (work.isNone()) {
            return out;
        }
        if (form.rear() != null) {
            out.add(Component.translatable("custom.reikocars.weld.line.halves", CustomCar.shortName(form.design(), type), CustomCar.shortName(form.rearDesign(), form.rear())));
        } else if (form.design() != null) {
            out.add(Component.translatable("custom.reikocars.weld.line.own", form.design().displayName()));
        }
        out.addAll(shape(form));
        out.replaceAll(line -> line.copy().withStyle(net.minecraft.ChatFormatting.BLUE));
        if (work.tacked() > 0) {
            out.add(Component.translatable("custom.reikocars.weld.line.tacked", work.tacked()).withStyle(net.minecraft.ChatFormatting.GOLD));
        }
        if (form.half() == Half.WHOLE && (work.isWelded(Seam.ROOF) || work.isWelded(Seam.MIDDLE)) && !isOpen(FrameKind.of(form.design(), type), build)) {
            int worst = Math.min(work.isWelded(Seam.ROOF) ? quality(work, Seam.ROOF) : Metalwork.PERFECT, work.isWelded(Seam.MIDDLE) ? quality(work, Seam.MIDDLE) : Metalwork.PERFECT);
            out.add(quality(worst));
        }
        return out;
    }

    /** The same for a trailer to somebody's own {@code design}: what it's called, and how its frame's welded. */
    public static java.util.List<Component> lines(com.reiko.cars.chassis.TrailerDesign design, Build build) {
        java.util.List<Component> out = new java.util.ArrayList<>();
        if (!build.isEmpty()) {
            out.add(Component.translatable("custom.reikocars.weld.line.own", design.displayName()).withStyle(net.minecraft.ChatFormatting.BLUE));
        }
        if (build.work().tacked() > 0) {
            out.add(Component.translatable("custom.reikocars.weld.line.tacked", build.work().tacked()).withStyle(net.minecraft.ChatFormatting.GOLD));
        } else {
            out.add(quality(quality(build.work(), Seam.JOINTS)));
        }
        return out;
    }

    /** How much lower a car's been made, and how much longer; nothing if it's neither. */
    public static java.util.List<Component> shape(Form form) {
        java.util.List<Component> out = new java.util.ArrayList<>();
        if (form.lowest() > 0) {
            out.add(Component.translatable("custom.reikocars.weld.line.lower", centimeters(form.lowest())));
        }
        if (form.stretch() > 0) {
            out.add(Component.translatable("custom.reikocars.weld.line.longer", centimeters(form.stretch())));
        }
        return out;
    }

    /** "Midsize Frame", or of two halves, "Midsize/Pickup Frame"; or whatever somebody's called their own. */
    public static Component frameName(CarType type, Build build) {
        Form form = build.work().form();
        return form.rear() != null ? Component.translatable("custom.reikocars.weld.line.frame", CustomCar.shortName(form.design(), type), CustomCar.shortName(form.rearDesign(), form.rear()))
                : form.design() != null ? form.design().displayName() : Component.translatable("item.reikocars." + type.id());
    }

    private static boolean isOpen(FrameKind frame, Build build) {
        return Seams.isOpen(frame.shaped(build.work()), build, Seam.ROOF) || Seams.isOpen(frame.shaped(build.work()), build, Seam.MIDDLE);
    }

    /** How many of the bits of the roof's seam are on the front half. */
    private static int ahead(FrameKind front) {
        return front.shaped(half(front.form.design(), Half.FRONT, 0, 0, 0L, "")).posts().length * 2;
    }

    /** The half of a car that {@code half} could be joined to: the nearest that's the other end of one, with its cut end close to this one's. */
    @Nullable
    public static CustomCar otherHalf(CustomCar half) {
        Half wanted = half.frame().form.half() == Half.FRONT ? Half.REAR : Half.FRONT;
        CustomCar out = null;
        double best = REACH;
        for (CustomCar other : half.level().getEntitiesOfClass(CustomCar.class, half.getBoundingBox().inflate(REACH + 3.0))) {
            double away = other == half || other.frame().form.half() != wanted ? Double.MAX_VALUE : cutEnd(other).distanceTo(cutEnd(half));
            if (away < best) {
                best = away;
                out = other;
            }
        }
        return out;
    }

    private static Vec3 along(CustomCar car, double z) {
        return car.position().add(car.forward().scale(-z / 16.0));
    }

    private static Vec3 cutEnd(CustomCar half) {
        return along(half, half.frame().form.half() == Half.FRONT ? half.frame().tail : half.frame().nose);
    }

    /** Pulls {@code car} apart where it's been cut through: it stays as the front half, and the back one's a car of its own. */
    static CustomCar pullApart(ServerLevel level, CustomCar car, double by) {
        FrameKind whole = car.frame();
        Metalwork work = car.build().work();
        Build build = car.build();
        FrameKind frontKind = whole.uncut();
        CarType rearType = rearType(car.carType(), work);
        FrameKind rearKind = FrameKind.of(rearDesign(work), rearType);
        // The sections that were let in between them come out.
        int sections = whole.stretch() / Metalwork.SECTION;
        Vec3 middle = along(car, whole.cut() + whole.stretch() / 2.0);
        if (sections > 0) {
            Containers.dropItemStack(level, middle.x, middle.y + 0.4, middle.z, new ItemStack(ModItems.BODY_SECTION.get(), sections));
        }

        Set<PartSlot> ahead = on(frontKind, build, Half.FRONT);
        Set<PartSlot> behind = on(rearKind, build, Half.REAR);
        Set<PartSlot> cutUp = on(rearKind, build, Half.FRONT);
        CustomCar rear = (CustomCar) ModEntities.car(rearType).create(level);
        int roofAhead = ahead(frontKind) * 4;
        Build front = build.withWork(half(work.form().design(), Half.FRONT, whole.form.chop(), 0, work.roof() & (1L << roofAhead) - 1L, work.joints()));
        Build back = Build.EMPTY.withWork(half(rearDesign(work), Half.REAR, 0, whole.form.rearChop(), work.roof() >>> roofAhead, work.form().rear() == null ? work.joints() : ""));
        java.util.Map<PartSlot, ItemStack> moved = new java.util.EnumMap<>(PartSlot.class);
        for (PartSlot slot : build.slots()) {
            if (!ahead.contains(slot)) {
                moved.put(slot, Assembly.asItem(car, slot));
                front = front.without(slot);
                back = back.with(slot, build.get(slot));
            } else if (behind.contains(slot) && cutUp.contains(slot)) {
                back = back.with(slot, build.get(slot));
            }
        }
        Vec3 frontAt = along(car, (whole.nose + whole.cut()) / 2.0 - by * 16.0);
        Vec3 rearAt = along(car, (whole.cut() + whole.stretch() + whole.tail) / 2.0 + by * 16.0);
        rear.moveTo(rearAt.x, rearAt.y, rearAt.z, car.getYRot(), car.getXRot());
        rear.setBuild(back);
        rear.setFrameRust(car.frameRust());
        rear.setPast(car.past());
        rear.setColor(car.color());
        rear.setLivery(car.livery());
        rear.setStripes(rear.stripesOff(car.stripes(), whole));
        rear.setDirt(car.dirt()); // (its shine's gone: there's nothing like cutting a car in half to scratch it)
        rear.setCondition(car.condition());
        if (car.owner() != null) {
            rear.setOwner(car.owner(), car.ownerName());
        }
        moved.forEach((slot, stack) -> Assembly.settle(rear, slot, stack));
        rear.setCondition(car.condition()); // (nothing's been mended by it)
        car.setBuild(front);
        if (moved.containsKey(PartSlot.FUEL_TANK)) {
            car.setFuel(0.0);
        }
        car.moveTo(frontAt.x, frontAt.y, frontAt.z, car.getYRot(), car.getXRot());
        car.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(rear);
        return rear;
    }

    /** Makes one car of {@code front} and {@code rear}: whatever's on both of them, the front one keeps. It still has to be welded up. */
    static void join(ServerLevel level, CustomCar front, CustomCar rear) {
        FrameKind half = front.frame();
        Set<PartSlot> offcuts = offcuts(rear.frame(), rear.build());
        CarType rearType = rear.carType();
        FrameDesign design = half.form.design();
        FrameDesign rearDesign = rear.frame().form.design();
        boolean same = rearType == front.carType() && java.util.Objects.equals(design, rearDesign);
        Form form = new Form(half.form.chop(), rear.frame().form.rearChop(), 0, Half.WHOLE, same ? null : rearType, design, same ? null : rearDesign);
        long roof = front.build().work().roof() | rear.build().work().roof() << ahead(half.uncut()) * 4;
        Build build = front.build().withWork(new Metalwork(form, roof, 0L, front.build().work().joints()));
        FrameKind whole = half.uncut().shaped(build.work());

        java.util.Map<PartSlot, ItemStack> moved = new java.util.EnumMap<>(PartSlot.class);
        java.util.List<ItemStack> left = new java.util.ArrayList<>();
        for (PartSlot slot : rear.build().slots()) {
            if (offcuts.contains(slot)) {
                continue;
            }
            Fitted fitted = rear.build().get(slot);
            boolean fits = !build.has(slot) && whole.takes(slot, fitted.part()) && !(slot == PartSlot.ENGINE && !whole.hasRoomFor(fitted.part()));
            if (fits && build.with(slot, fitted).part(PartSlot.HOOD) != null && slot == PartSlot.ENGINE) {
                fits = Assembly.tooTall(whole, build.with(slot, fitted), build.part(PartSlot.HOOD)) <= 0.0F;
            }
            if (fits) {
                build = build.with(slot, fitted);
                moved.put(slot, Assembly.asItem(rear, slot));
            } else {
                left.add(Assembly.asItem(rear, slot));
            }
        }
        // Open all the way round, wherever there's metal.
        build = build.withWork(build.work().with(Seam.MIDDLE, Seams.indexes(whole, build, Seam.MIDDLE), Metalwork.CUT));
        // It goes together where the front half stands.
        double nose = half.nose - whole.nose;
        Vec3 at = along(front, nose);
        float body = (front.condition().body() + rear.condition().body()) / 2.0F;
        Vec3 drop = rear.position();
        front.setBuild(build);
        front.setStripes(front.stripes().with(front.stripesOff(rear.stripes(), rear.frame()).lines));
        moved.forEach((slot, stack) -> Assembly.settle(front, slot, stack));
        front.setCondition(front.condition().with(Part.BODY, body));
        front.setFrameRust(Math.max(front.frameRust(), rear.frameRust()));
        if (rear.past() == Past.WRECK) {
            front.setPast(Past.WRECK);
        }
        front.moveTo(at.x, at.y, at.z, front.getYRot(), front.getXRot());
        front.setDeltaMovement(Vec3.ZERO);
        rear.discard();
        left.forEach(stack -> Containers.dropItemStack(level, drop.x, drop.y + 0.5, drop.z, stack));
    }

    // ---------------------------------------------------------------- doing it

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static void sound(Workpiece car, Vec3 at, SoundEvent sound, float volume, float pitch) {
        car.workLevel().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void wear(ServerPlayer player, ItemStack tool) {
        tool.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
    }

    private static Metalwork set(Workpiece car, Metalwork work) {
        car.setBuild(car.build().withWork(work));
        return work;
    }

    static void cut(ServerPlayer player, Aim aim, ItemStack tool) {
        CustomCar car = aim.car();
        Seam seam = aim.cell().seam();
        car.claim(player);
        set(car, car.build().work().with(seam, aim.cell().index(), Metalwork.CUT));
        wear(player, tool);
        sound(car, aim.inWorld(), SoundEvents.CHAIN_BREAK, 0.8F, 0.8F);
        if (Seams.isThrough(car, seam)) {
            sound(car, aim.inWorld(), SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 0.6F);
            say(player, Component.translatable("custom.reikocars.weld.through_" + seam.id()));
            CarAdvancements.award(player, "cut_through");
        }
    }

    static void smooth(ServerPlayer player, Aim aim, ItemStack tool) {
        Metalwork work = set(aim.on(), aim.on().build().work().smoothed(aim.cell().seam(), aim.cell().index()));
        wear(player, tool);
        int[] ground = work.ground();
        if (aim.cell().seam() != Seam.JOINTS && ground[0] == ground[1] && !isOpen(aim.car().frame(), aim.on().build())) {
            say(player, Component.translatable("custom.reikocars.weld.all_flat"));
        }
    }

    private static void useRod(Player player) {
        if (!player.hasInfiniteMaterials()) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (Torch.isRod(stack)) {
                    stack.shrink(1);
                    return;
                }
            }
        }
    }

    /** What a weld that's {@code quality} good is called. */
    public static Component quality(int quality) {
        return Component.translatable("custom.reikocars.weld.quality." + switch (quality) {
            case Metalwork.PERFECT -> "perfect";
            case Metalwork.GOOD -> "good";
            case Metalwork.FAIR -> "fair";
            default -> "poor";
        }).withStyle(switch (quality) {
            case Metalwork.PERFECT -> net.minecraft.ChatFormatting.AQUA;
            case Metalwork.GOOD -> net.minecraft.ChatFormatting.GREEN;
            case Metalwork.FAIR -> net.minecraft.ChatFormatting.YELLOW;
            default -> net.minecraft.ChatFormatting.RED;
        });
    }

    /** How good {@code seam} is all in all, as one weld would be. */
    public static int quality(Metalwork work, Seam seam) {
        return Metalwork.POOR + (int) Math.round(work.strength(seam) * 3.0);
    }

    static void weld(ServerPlayer player, Aim aim, ItemStack tool, int quality) {
        Workpiece on = aim.on();
        Seam seam = aim.cell().seam();
        boolean first = aim.state() == Metalwork.CUT;
        int is = Math.max(first ? 0 : aim.state(), quality);
        on.claim(player);
        if (seam != Seam.JOINTS || aim.cell().index() % 2 == 0) { // (one does two of those)
            useRod(player);
        }
        wear(player, tool);
        Metalwork work = set(on, on.build().work().with(seam, aim.cell().index(), is));
        sound(on, aim.inWorld(), SoundEvents.LAVA_EXTINGUISH, 0.25F, 1.8F);
        if (seam == Seam.JOINTS && work.tacked() > 0) {
            Component left = Component.translatable("custom.reikocars.weld.joints_left", quality(is), work.tacked());
            say(player, Torch.isMasked(player) ? left : Component.translatable("custom.reikocars.weld.no_mask", left));
            return;
        }
        CustomCar car = on instanceof CustomCar whole ? whole : null;
        if (car != null && Seams.isOpen(car.frame(), car.build(), seam)) {
            say(player, Torch.isMasked(player) ? quality(is) : Component.translatable("custom.reikocars.weld.no_mask", quality(is)));
            return;
        }
        say(player, Component.translatable("custom.reikocars.weld.closed_" + seam.id(), quality(quality(work, seam))));
        if (work.strength(seam) == 1.0) {
            CarAdvancements.award(player, "perfect_welds");
        }
        if (!first) {
            return;
        }
        sound(on, aim.inWorld(), SoundEvents.ANVIL_USE, 0.5F, 1.3F);
        if (car == null) {
            CarAdvancements.award(player, "own_trailer");
            return;
        }
        Form form = work.form();
        if (seam == Seam.ROOF && form.lowest() > 0) {
            CarAdvancements.award(player, "chopped");
        }
        if (seam == Seam.MIDDLE && form.stretch() > 0) {
            CarAdvancements.reach(player, "stretched", form.stretch());
        }
        if (seam == Seam.JOINTS) {
            CarAdvancements.award(player, "own_frame");
            if (car.isDrawnHeavy()) {
                CarAdvancements.award(player, "own_heavy");
            }
        }
        if (seam == Seam.MIDDLE && form.rear() != null) {
            CarAdvancements.award(player, "two_halves");
        }
        if (car.stats().canRun()) {
            car.worked(player);
        }
    }

    /** Too hot: there's a hole where the weld was. */
    static void burn(ServerPlayer player, Aim aim) {
        useRod(player);
        set(aim.on(), aim.on().build().work().with(aim.cell().seam(), aim.cell().index(), Metalwork.CUT));
        Vec3 at = aim.inWorld();
        sound(aim.on(), at, SoundEvents.FIRE_EXTINGUISH, 0.6F, 0.8F);
        player.serverLevel().sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 8, 0.08, 0.08, 0.08, 0.01);
        say(player, Component.translatable("custom.reikocars.weld.burned"));
    }

    /** What's done at one press of the use key. */
    static void doNow(ServerPlayer player, Torch.Job job, ItemStack tool) {
        CustomCar car = job.car();
        Vec3 at = job.aim() != null ? job.aim().inWorld() : along(car, car.frame().cut()).add(0.0, 0.6, 0.0);
        car.claim(player);
        Metalwork work = car.build().work();
        switch (job.does()) {
            case LOWER, RAISE -> {
                Form form = car.frame().lowered(job.does() == Torch.Does.LOWER ? 1 : -1);
                set(car, work.withForm(form));
                sound(car, at, SoundEvents.CHAIN_PLACE, 1.0F, job.does() == Torch.Does.LOWER ? 0.7F : 0.95F);
                say(player, Component.translatable(form.lowest() == 0 ? "custom.reikocars.weld.roof_as_was" : "custom.reikocars.weld.roof_down", centimeters(form.lowest())));
            }
            case EXTEND -> {
                Form form = work.form().stretched(work.form().stretch() + Metalwork.SECTION);
                set(car, work.withForm(form)); // (each half moves half of it)
                tool.consume(1, player);
                sound(car, at, SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 0.7F);
                say(player, Component.translatable("custom.reikocars.weld.longer", centimeters(form.stretch())));
            }
            case TAKE_OUT -> {
                Form form = work.form().stretched(work.form().stretch() - Metalwork.SECTION);
                set(car, work.withForm(form)); // (each half moves half of it)
                ItemStack section = new ItemStack(ModItems.BODY_SECTION.get());
                if (!player.getInventory().add(section)) {
                    player.drop(section, false);
                }
                sound(car, at, SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 0.9F);
                say(player, Component.translatable(form.stretch() == 0 ? "custom.reikocars.weld.length_as_was" : "custom.reikocars.weld.longer", centimeters(form.stretch())));
            }
            case APART -> {
                pullApart(player.serverLevel(), car, APART);
                sound(car, at, SoundEvents.IRON_DOOR_OPEN, 1.0F, 0.6F);
                say(player, Component.translatable("custom.reikocars.weld.apart"));
            }
            case JOIN -> {
                boolean isFront = car.frame().form.half() == Half.FRONT;
                CustomCar front = isFront ? car : job.other();
                CustomCar rear = isFront ? job.other() : car;
                front.claim(player);
                join(player.serverLevel(), front, rear);
                sound(front, at, ModSounds.HALVES_MEET.get(), 1.0F, 1.0F);
                say(player, Component.translatable("custom.reikocars.weld.joined"));
            }
            default -> {
            }
        }
    }

    /** What a length on the car comes to in centimeters, a block being a meter. */
    public static int centimeters(int pixels) {
        return Math.round(pixels * 100.0F / 16.0F);
    }

    // ---------------------------------------------------------------- when it doesn't hold

    /** Whether a crash that's {@code hard} (one that knocks parts off is about half) would break {@code car} in two at the seam. */
    public static boolean breaks(CustomCar car, double hard, double luck) {
        Metalwork work = car.build().work();
        return work.isWelded(Seam.MIDDLE) && !car.frame().isHalf() && !isBusy(car) && luck < (hard - 0.45) * 1.6 * (0.6 - work.strength(Seam.MIDDLE));
    }

    /** It comes apart at the seam, with everyone in it out on the road. */
    public static void snap(CustomCar car) {
        if (!(car.level() instanceof ServerLevel level)) {
            return;
        }
        java.util.List<net.minecraft.world.entity.Entity> aboard = java.util.List.copyOf(car.getPassengers());
        car.ejectPassengers();
        for (PartSlot slot : LONG) {
            if (car.build().has(slot)) {
                Assembly.fallOff(car, slot);
            }
        }
        Containers.dropContents(level, car, car.bed());
        car.bed().clearContent();
        car.log().write(com.reiko.cars.logbook.Logbook.Kind.SNAPPED, Component.empty(), com.reiko.cars.logbook.CarLog.name(car.getControllingPassenger() instanceof ServerPlayer driver ? driver : null), -1.0);
        pullApart(level, car, 1.0);
        Vec3 at = car.position();
        sound(car, at, SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.6, at.z, 20, 0.6, 0.3, 0.6, 0.02);
        for (net.minecraft.world.entity.Entity rider : aboard) {
            if (rider instanceof ServerPlayer player) {
                player.sendSystemMessage(Component.translatable("custom.reikocars.weld.snapped"));
                CarAdvancements.award(player, "snapped");
            }
        }
    }
}
