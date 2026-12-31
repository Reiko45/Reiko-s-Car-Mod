package com.reiko.cars.service;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.job.CarJobs;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.Places.What;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * Servicing a custom car by hand: what each tool and each new part does where, and doing it. What they've got in their hand decides what
 * there is to point at; whether that's what the car needs is for them to have found out.
 */
public final class ServiceWork {
    /** Something to do, and how long it takes, in ticks. */
    public enum Does {
        TAKE_PLUG(22), FIT_PLUG(20), COIL(24), BELT(60), OIL_FILTER(36), AIR_FILTER(30), PADS(60), PAN(8), LOOSEN(12), TIGHTEN(12), POUR(50), FAULT(30), PROBE(28), REPACK(70);

        private final int ticks;

        Does(int ticks) {
            this.ticks = ticks;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** (It's quicker standing up under a car on a lift than lying under one on the ground, and with a truck full of tools near by.) */
        public int ticks(CustomCar car) {
            int takes = car.isOnLift() && switch (this) {
                case PADS, LOOSEN, TIGHTEN, OIL_FILTER, REPACK -> true;
                default -> false;
            } ? ticks / 2 : ticks;
            return Math.max(2, Math.round(takes * (1.0F - com.reiko.cars.workshop.Workshop.helpFor(car).sooner())));
        }
    }

    /**
     * What there is to do to {@code place} of {@code car}, or if {@code no} isn't null, why it can't be done.
     *
     * @param car   null if it's a car that isn't put together by hand
     * @param place null if they aren't pointing at anything
     * @param lifts whether what's in the way is only a hood that's shut
     */
    public record Job(@Nullable CustomCar car, @Nullable Place place, @Nullable Does does, @Nullable Component no, boolean lifts) {
        public boolean can() {
            return car != null && place != null && does != null && no == null;
        }
    }

    /** How far off the crosshair something can be, in pixels, and still be what they're pointing at. */
    private static final double NEAR = 4.5;
    /** With this much or less still in it, an engine counts as drained. */
    private static final float DREGS = 0.04F;

    private ServiceWork() {
    }

    // ---------------------------------------------------------------- what they're pointing at

    private static double reach(Player player) {
        Vec3 eye = player.getEyePosition();
        double reach = player.blockInteractionRange() + 0.7;
        HitResult wall = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return wall.getType() == HitResult.Type.MISS ? reach : wall.getLocation().distanceTo(eye) + 0.35; // (what's under a car's near the ground)
    }

    /** The car {@code player}'s looking at, of any sort, if there's one near enough. */
    @Nullable
    public static CarEntity lookedAt(Player player) {
        Vec3 eye = player.getEyePosition();
        double reach = reach(player);
        CarEntity best = null;
        double nearest = Double.MAX_VALUE;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, new AABB(eye, eye).inflate(reach + 6.0))) {
            AABB box = car.getBoundingBox().inflate(0.5);
            double away = box.contains(eye) ? 0.0 : box.clip(eye, eye.add(player.getLookAngle().scale(reach))).map(eye::distanceTo).orElse(Double.MAX_VALUE);
            if (away < nearest) {
                nearest = away;
                best = car;
            }
        }
        return best;
    }

    /** The place on a custom car that's nearest to {@code player}'s crosshair, of those that are {@code wanted}. */
    @Nullable
    private static Job nearest(Player player, java.util.function.BiPredicate<CustomCar, Place> wanted) {
        Vec3 eye = player.getEyePosition();
        double reach = reach(player);
        Job best = null;
        double least = Double.MAX_VALUE;
        for (CustomCar car : player.level().getEntitiesOfClass(CustomCar.class, new AABB(eye, eye).inflate(reach + 6.0))) {
            PartPicker.Spot body = car.spot();
            for (Place place : Places.of(car)) {
                if (!wanted.test(car, place)) {
                    continue;
                }
                PartPicker.Spot on = place.what() == What.PADS ? body.wheels() : body;
                Vec3 to = place.at().subtract(on.toModel(eye));
                double ahead = to.dot(on.turn(player.getLookAngle()));
                double off = Math.sqrt(Math.max(0.0, to.lengthSqr() - ahead * ahead));
                double score = off + ahead * 0.04;
                if (ahead > 0.0 && ahead < reach * 16.0 && off < (place.what() == What.PADS ? NEAR * 1.4 : NEAR) && score < least) {
                    least = score;
                    best = new Job(car, place, null, null, false);
                }
            }
        }
        return best;
    }

    /** What {@code held} is for, on {@code car}. */
    public static boolean fits(ServiceItem.Kind kind, ItemStack held, CustomCar car, Place place) {
        Service is = car.service();
        return switch (kind) {
            case SCAN_TOOL -> switch (place.what()) {
                case FILLER, DIPSTICK, DRAIN -> false;
                default -> true;
            };
            case SOCKET_WRENCH -> place.what() == What.PLUG && is.plug(place.index()).isIn() || place.what() == What.DRAIN;
            case PLUG, GLOW_PLUG -> place.what() == What.PLUG;
            case BELT -> place.what() == What.BELT;
            case OIL_FILTER -> place.what() == What.OIL_FILTER;
            case AIR_FILTER -> place.what() == What.AIR_FILTER;
            case PAN -> place.what() == What.DRAIN;
            case COIL -> place.what() == What.COIL;
            case FAULT_PART -> place.what() == What.FAULT && place.fault().item() == held.getItem();
            case OIL -> place.what() == What.FILLER;
            case PADS -> place.what() == What.PADS;
            case PACKING -> place.what() == What.MUFFLER;
        };
    }

    private static Component no(String key, Object... with) {
        return Component.translatable("service.reikocars.no." + key, with);
    }

    /** What {@code held} would do to what {@code player}'s looking at; null if that's no car, or it's nothing cars are serviced with. */
    @Nullable
    public static Job job(Player player, ItemStack held) {
        if (!(held.getItem() instanceof ServiceItem item) || player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Job at = nearest(player, (car, place) -> fits(item.kind, held, car, place));
        if (at != null) {
            return job(player, at.car(), at.place(), held);
        }
        CarEntity car = lookedAt(player);
        return car == null ? null : !(car instanceof CustomCar custom) ? new Job(null, null, null, no(item.kind == ServiceItem.Kind.OIL || item.kind == ServiceItem.Kind.PADS ? "bench" : "custom_only"), false)
                : new Job(custom, null, null, no(custom.isElectric() && item.kind != ServiceItem.Kind.PADS && item.kind != ServiceItem.Kind.SCAN_TOOL ? "electric" : "point"), false);
    }

    /** What {@code held} would do to {@code place} of {@code car} for {@code player}, wherever they're looking. */
    public static Job job(Player player, CustomCar car, Place place, ItemStack held) {
        ServiceItem.Kind kind = ((ServiceItem) held.getItem()).kind;
        Service is = car.service();
        boolean probing = kind == ServiceItem.Kind.SCAN_TOOL;
        Component no = !Servicing.isOn() ? no("off")
                : !car.canBeUsedBy(player) ? no("locked")
                : car.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4 || car.isPassenger() || car.isOnDyno() ? no("moving")
                : car.isVehicle() && !probing ? no("somebody_in") : null;
        PartSlot covers = Places.covers(car, place);
        if (no == null && covers != null) {
            boolean lifts = covers == PartSlot.HOOD && car.openings().has(Opens.HOOD);
            return new Job(car, place, null, lifts ? no("hood") : no("in_the_way", car.frame().slotName(covers)), lifts);
        }
        if (no != null) {
            return new Job(car, place, null, no, false);
        }
        boolean diesel = Symptoms.isDiesel(car);
        Does does = switch (kind) {
            case SCAN_TOOL -> Does.PROBE;
            case SOCKET_WRENCH -> place.what() == What.PLUG ? Does.TAKE_PLUG : is.drain() >= Service.TIGHT || player.isShiftKeyDown() && is.drain() > 0 ? Does.LOOSEN : Does.TIGHTEN;
            case PLUG, GLOW_PLUG -> Does.FIT_PLUG;
            case BELT -> Does.BELT;
            case OIL_FILTER -> Does.OIL_FILTER;
            case AIR_FILTER -> Does.AIR_FILTER;
            case PAN -> Does.PAN;
            case COIL -> Does.COIL;
            case FAULT_PART -> Does.FAULT;
            case OIL -> Does.POUR;
            case PADS -> Does.PADS;
            case PACKING -> Does.REPACK;
        };
        no = switch (does) {
            case FIT_PLUG -> diesel != (kind == ServiceItem.Kind.GLOW_PLUG) ? no(diesel ? "wants_glow" : "wants_spark") : is.plug(place.index()).isIn() ? no("plug_in") : null;
            case BELT -> is.belt() > 0.95F ? no("like_new") : null;
            case OIL_FILTER -> is.oilFilter() > 0.95F ? no("like_new") : null;
            case AIR_FILTER -> is.airFilter() > 0.95F ? no("like_new") : null;
            case PADS -> is.pad(place.index()) > 0.95F ? no("like_new") : null;
            case REPACK -> is.packing() > 0.95F ? no("like_new") : null;
            case PAN -> is.hasPan() ? no("pan_there") : null;
            case POUR -> is.drain() == 0 ? no("drain_open") : car.condition().oil() > 0.95F ? no("oil_full") : held.getCount() < oil(car) && !player.hasInfiniteMaterials() ? no("more_oil", oil(car)) : null;
            default -> null;
        };
        return new Job(car, place, does, no, false);
    }

    /** How many cans of oil {@code car} takes. */
    public static int oil(CustomCar car) {
        return car.isHeavy() ? 2 : 1;
    }

    /** What there is for a bare hand to do to a custom car that {@code player}'s looking at: pull its dipstick, or take the pan from under it. */
    @Nullable
    public static Job byHand(Player player) {
        if (player.isPassenger() || player.isSpectator() || !Servicing.isOn()) {
            return null;
        }
        Job at = nearest(player, (car, place) -> place.what() == What.DIPSTICK && Places.covers(car, place) == null || place.what() == What.DRAIN && car.service().hasPan());
        return at == null || !at.car().canBeUsedBy(player) || at.car().isVehicle() ? null : at;
    }

    // ---------------------------------------------------------------- how things are, for whoever's looked

    /** What's left of what's at {@code place}, 1 down to 0; for something that either works or doesn't, only those. */
    public static float left(CustomCar car, Place place) {
        Service is = car.service();
        return switch (place.what()) {
            case PLUG -> is.plug(place.index()).life();
            case COIL -> is.isCoilDead(place.index()) ? 0.0F : 1.0F;
            case BELT -> is.belt();
            case OIL_FILTER -> is.oilFilter();
            case AIR_FILTER -> is.airFilter();
            case PADS -> is.pad(place.index());
            case MUFFLER -> is.packing();
            case FAULT -> is.has(place.fault()) ? 0.0F : 1.0F;
            case FILLER, DIPSTICK -> car.condition().oil();
            case DRAIN -> is.drain() / (float) Service.TIGHT;
        };
    }

    /** Whether it wears (and can be anywhere between new and gone), or just stops working. */
    public static boolean wears(What what) {
        return what != What.COIL && what != What.FAULT;
    }

    /** Whether it wants changing. */
    public static boolean isBad(CustomCar car, Place place) {
        return left(car, place) < (place.what() == What.PLUG ? Plug.WEAK : Symptoms.WORN);
    }

    // ---------------------------------------------------------------- doing it

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static Vec3 inWorld(CustomCar car, Place place) {
        PartPicker.Spot body = car.spot();
        return (place.what() == What.PADS ? body.wheels() : body).toWorld(new float[] {(float) place.at().x, (float) place.at().y, (float) place.at().z});
    }

    static void sound(CustomCar car, Place place, SoundEvent sound, float volume, float pitch) {
        Vec3 at = inWorld(car, place);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** The noise of it, now and then, while it's being done: {@code tick} is how long it has been. */
    static void work(Job job, int tick) {
        CustomCar car = job.car();
        float pitch = 0.95F + car.getRandom().nextFloat() * 0.1F;
        switch (job.does()) {
            case TAKE_PLUG, FIT_PLUG, LOOSEN, TIGHTEN, OIL_FILTER, PADS -> {
                if (tick % 9 == 1) {
                    sound(car, job.place(), ModSounds.RATCHET.get(), 0.6F, pitch * (job.does() == Does.TAKE_PLUG || job.does() == Does.LOOSEN ? 1.0F : 1.12F));
                }
            }
            case POUR -> {
                if (tick == 2) {
                    sound(car, job.place(), ModSounds.OIL_POUR.get(), 0.8F, 1.0F);
                }
            }
            case BELT, COIL, FAULT, AIR_FILTER, REPACK -> {
                if (tick % 14 == 1) {
                    sound(car, job.place(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.5F, pitch);
                }
            }
            case PROBE -> {
                if (tick % 8 == 1) {
                    sound(car, job.place(), ModSounds.SCANNER_BEEP.get(), 0.25F, 1.0F);
                }
            }
            default -> {
            }
        }
    }

    /** A shut hood goes up for somebody with a tool in their hand and a mind to use it. */
    public static void liftHood(ServerPlayer player, CustomCar car) {
        if (car.canBeUsedBy(player) && !car.isMoving()) {
            car.openings().hood(true);
        }
    }

    /** The job's been held to for as long as it takes: it's done. */
    static void finish(ServerPlayer player, Job job, ItemStack held) {
        CustomCar car = job.car();
        Place place = job.place();
        int i = place.index();
        Service is = car.service();
        boolean bad = isBad(car, place);
        if (job.does() != Does.PROBE) {
            car.claim(player);
        }
        switch (job.does()) {
            case TAKE_PLUG -> {
                Plug plug = is.plug(i);
                PlugLook look = PlugLook.of(is, i, car.symptoms(), car.condition().engine(), car.stats().engine.cruises());
                ItemStack out = new ItemStack(plug.item(Symptoms.isDiesel(car)));
                if (plug.life() < 0.995F) {
                    out.set(ModDataComponents.PART_CONDITION.get(), Math.round(plug.life() * 100.0F) / 100.0F);
                }
                if (!Symptoms.isDiesel(car) && (look != PlugLook.TAN || plug.life() < 0.995F)) {
                    out.set(ModDataComponents.PLUG_LOOK.get(), look);
                }
                car.setService(is.withPlug(i, Plug.NONE));
                give(player, out);
                wear(player, held);
                say(player, Symptoms.isDiesel(car) ? Component.translatable("service.reikocars.glow_out", i + 1, Component.translatable("service.reikocars." + (plug.isDead() ? "burned_out" : "still_good")))
                        : Component.translatable("service.reikocars.plug_out", i + 1, look.says()));
            }
            case FIT_PLUG -> {
                Plug plug = new Plug(held.is(ModItems.IRIDIUM_SPARK_PLUG.get()) ? Plug.Kind.IRIDIUM : Plug.Kind.STOCK, held.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F));
                car.setService(is.withPlug(i, plug));
                sound(car, place, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.6F, 1.5F);
                held.consume(1, player);
                boolean all = true;
                boolean fresh = true;
                for (int n = 0; n < car.symptoms().cylinders; n++) {
                    all &= car.service().plug(n).isIn();
                    fresh &= car.service().plug(n).life() > 0.95F;
                }
                if (all && fresh && plug.life() > 0.95F) {
                    done(player, car, Symptoms.isDiesel(car) ? "glow_plugs" : "plugs", true);
                }
            }
            case COIL -> {
                car.setService(is.withCoil(i, false));
                replaced(player, car, held, bad, "coil", i + 1);
            }
            case FAULT -> {
                car.setService(is.withFault(place.fault(), false));
                replaced(player, car, held, bad, place.fault().id());
            }
            case BELT -> {
                car.setService(is.withBelt(1.0F));
                held.consume(1, player);
                done(player, car, "belt", bad);
            }
            case OIL_FILTER -> {
                car.setService(is.withOilFilter(1.0F));
                held.consume(1, player);
                done(player, car, "oil_filter", bad);
            }
            case AIR_FILTER -> {
                car.setService(is.withAirFilter(1.0F));
                held.consume(1, player);
                done(player, car, "air_filter", bad);
            }
            case PADS -> {
                for (int wheel = 0; wheel < 4; wheel++) { // both sides of that axle, and any other wheel that's off
                    if (wheel / 2 == i / 2 || !car.build().has(PartSlot.RIMS.get(wheel))) {
                        car.setService(car.service().withPad(wheel, 1.0F));
                    }
                }
                car.servicing().addUpPads();
                held.consume(1, player);
                sound(car, place, SoundEvents.ANVIL_LAND, 0.2F, 1.8F);
                done(player, car, car.carType().isBike() ? "pads" : i < 2 ? "front_pads" : "rear_pads", bad);
            }
            case REPACK -> {
                car.setService(is.withPacking(1.0F));
                held.consume(1, player);
                sound(car, place, SoundEvents.WOOL_PLACE, 0.8F, 0.8F);
                done(player, car, "packing", bad);
                CarAdvancements.award(player, "repacked_muffler");
            }
            case PAN -> {
                car.setService(is.withPan(0.0F));
                car.servicing().panMoved();
                held.consume(1, player);
                sound(car, place, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.7F, 0.7F);
            }
            case LOOSEN -> {
                car.setService(is.withDrain(is.drain() - 1));
                if (is.drain() == 1) {
                    car.servicing().undone(player);
                    wear(player, held);
                    if (car.condition().oil() > 0.0F) {
                        sound(car, place, ModSounds.OIL_DRAIN.get(), 0.9F, 1.0F);
                    }
                }
            }
            case TIGHTEN -> car.setService(is.withDrain(is.drain() + 1));
            case POUR -> pour(player, car, held);
            case PROBE -> {
                sound(car, place, bad ? ModSounds.SCANNER_BAD.get() : ModSounds.SCANNER_GOOD.get(), 0.6F, 1.0F);
                if (bad) {
                    CarAdvancements.award(player, "found_fault");
                }
            }
        }
    }

    /**
     * New oil goes in. An engine that's been drained is as good as it gets; topped up on top of what's in there, that's only thinned, and
     * soon as black as it was.
     */
    private static void pour(ServerPlayer player, CustomCar car, ItemStack can) {
        float was = car.condition().oil();
        boolean drained = was <= DREGS;
        car.servicing().setByHand(Part.OIL, drained ? 1.0F : Math.max(was, Math.min(0.6F, was + 0.45F)));
        can.consume(oil(car), player);
        if (!drained) {
            say(player, Component.translatable("service.reikocars.topped_up", Math.round(car.condition().oil() * 100.0F)));
            return;
        }
        boolean filter = car.service().oilFilter() > 0.9F;
        done(player, car, filter ? "oil_and_filter" : "oil", true);
        CarAdvancements.award(player, "oil_change");
        if (!filter) {
            say(player, Component.translatable("service.reikocars.old_filter"));
        }
        if (car.service().drain() < Service.TIGHT) {
            say(player, Component.translatable("service.reikocars.drain_loose"));
        }
    }

    /** One small part's been swapped for a new one, whatever was wrong with the old one: if that's nothing, there's still a good one over. */
    private static void replaced(ServerPlayer player, CustomCar car, ItemStack held, boolean wasBad, String job, Object... with) {
        if (!wasBad) {
            say(player, Component.translatable("service.reikocars.was_fine"));
            return; // (one went in, and one came out as good)
        }
        held.consume(1, player);
        done(player, car, job, true, with);
        CarAdvancements.award(player, "fixed_fault");
    }

    /** What a job's called, for a car's papers, and for the one who's done it to read. */
    public static Component name(String job, Object... with) {
        return Component.translatable("service.reikocars.job." + job, with);
    }

    private static void done(ServerPlayer player, CustomCar car, String job, boolean needed, Object... with) {
        Component name = name(job, with);
        say(player, Component.translatable("service.reikocars.done", name));
        car.playSound(ModSounds.REPAIR.get(), 0.5F, 1.2F);
        Vec3 at = car.position();
        player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y + 0.9, at.z, 6, 0.6, 0.2, 0.6, 0.0);
        NeoForge.EVENT_BUS.post(new CarServicedEvent(car, player, name));
        CarAdvancements.award(player, "serviced");
        if (needed && car.owner() != null && !car.isOwner(player)) {
            CarJobs.work(player, CarJobs.REPAIR_PART, 1);
        }
    }

    private static void wear(ServerPlayer player, ItemStack tool) {
        tool.hurtAndBreak(1, player, LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    // ---------------------------------------------------------------- with a bare hand, or from the scan tool's screen

    /** What a client says its player did (one of {@link com.reiko.cars.network.ServicePayload}'s actions) to {@code car}. */
    public static void act(ServerPlayer player, CarEntity on, int action) {
        double far = player.blockInteractionRange() + on.length() / 2.0 + 2.0;
        if (!(on instanceof CustomCar car) || player.isSpectator() || player.distanceToSqr(car) > far * far && player.getVehicle() != car || !car.canBeUsedBy(player) || !Servicing.isOn()) {
            return;
        }
        Predicate<What> there = what -> Places.of(car).stream().anyMatch(place -> place.what() == what && Places.covers(car, place) == null);
        switch (action) {
            case com.reiko.cars.network.ServicePayload.CLEAR -> {
                if (player.isHolding(ModItems.SCAN_TOOL.get())) {
                    boolean fixed = car.service().isLit() && car.symptoms().isWell();
                    car.servicing().clear();
                    car.playSound(ModSounds.SCANNER_GOOD.get(), 0.5F, 1.2F);
                    if (fixed) {
                        CarAdvancements.award(player, "light_out");
                    }
                }
            }
            case com.reiko.cars.network.ServicePayload.DIPSTICK -> {
                if (there.test(What.DIPSTICK) && !player.isPassenger()) {
                    float oil = car.condition().oil();
                    car.playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.4F, 1.7F);
                    say(player, Component.translatable("service.reikocars.dipstick", Mth.ceil(oil * 100.0F),
                            Component.translatable("service.reikocars.oil." + (oil <= DREGS ? "none" : oil < 0.25F ? "black" : oil < 0.6F ? "brown" : "clean"))));
                }
            }
            case com.reiko.cars.network.ServicePayload.TAKE_PAN -> {
                Service is = car.service();
                if (is.hasPan() && !player.isPassenger()) {
                    car.setService(is.withPan(Service.NO_PAN));
                    car.servicing().panMoved();
                    give(player, new ItemStack(ModItems.DRAIN_PAN.get()));
                    if (is.pan() >= 0.3F) {
                        give(player, new ItemStack(ModItems.USED_OIL.get(), oil(car)));
                    }
                    car.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.7F, 0.8F);
                }
            }
            default -> {
            }
        }
    }
}
