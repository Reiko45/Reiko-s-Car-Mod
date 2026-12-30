package com.reiko.cars.bodyshop;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.bodyshop.PanelWork.Coat;
import com.reiko.cars.bodyshop.PanelWork.Finish;
import com.reiko.cars.bodyshop.PanelWork.Spot;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.job.CarJobs;
import com.reiko.cars.paint.SprayGunItem;
import com.reiko.cars.registry.ModSounds;
import java.util.Locale;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import org.jetbrains.annotations.Nullable;

/**
 * Taking a crashed car's dents out by hand, a spot at a time: hammer the metal back out, fill what the hammer left, sand that flush and
 * smooth, and paint it. How well it comes out is up to whoever's doing it, and it can be done again.
 *
 * <p>It mends the body in step: a car's body is as far from new as its dents are, by {@link PanelWork#harm}. New Body Panels do the same
 * at a stroke, for more iron.
 */
public final class BodyShop {
    /** What a tool does to a spot. */
    public enum Does {
        HAMMER, FILL, SAND, PAINT, PATCH;

        String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** What {@code does} would do to {@code spot} of {@code car}; {@code no} is why it can't. ({@code spot} is -1 if they aren't pointing at one.) */
    public record Job(CarEntity car, int spot, @Nullable Does does, @Nullable Component no) {
        public boolean can() {
            return does != null && no == null;
        }
    }

    /** The most one blow moves the metal. */
    public static final float HARDEST = 0.35F;
    /** How long a swing takes to get as far back as it goes, in ticks; held longer, it comes forward again. */
    public static final float SWING = 22.0F;
    /** How much of a blow the spots beside it feel. */
    private static final float SHARED = 0.25F;
    /** Any deeper than this and filler only slides off. */
    public static final float TOO_DEEP = 0.25F;
    /** How far filler can stand out before there's no use in more. */
    private static final float PROUD = 0.1F;
    /** Sanding won't do anything for a spot that's further in than this. */
    private static final float TOO_LOW = 0.07F;
    /** How long a coat of paint takes to spray, in ticks. */
    public static final int PAINTING = 20;

    private BodyShop() {
    }

    // ---------------------------------------------------------------- what they're pointing at

    /** A car's number for where its dents are, the same on the server and for everyone who sees it. */
    public static long seed(CarEntity car) {
        return car.getUUID().getLeastSignificantBits() ^ car.getUUID().getMostSignificantBits();
    }

    public static Spot spot(CarEntity car, int spot) {
        return PanelWork.at(car.condition().damage(), spot, seed(car));
    }

    public static Vec3 inWorld(CarEntity car, Panels panels, int spot) {
        return PartPicker.Spot.of(car).toWorld(panels.at(spot));
    }

    private static double reach(Player player) {
        Vec3 eye = player.getEyePosition();
        double reach = player.blockInteractionRange() + 0.5;
        HitResult wall = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return wall.getType() == HitResult.Type.MISS ? reach : wall.getLocation().distanceTo(eye) + 0.05;
    }

    /** What {@code held} would do to what {@code player} is looking at; null if that's no car, or it isn't one of these tools. */
    @Nullable
    public static Job job(Player player, ItemStack held) {
        if (!(held.getItem() instanceof BodyToolItem tool) || player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = reach(player);
        CarEntity on = null;
        int spot = -1;
        double best = Double.MAX_VALUE;
        CarEntity near = null;
        double nearest = Double.MAX_VALUE;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, new AABB(eye, eye).inflate(reach + 6.0))) {
            AABB box = car.getBoundingBox().inflate(0.4);
            double away = box.contains(eye) ? 0.0 : box.clip(eye, eye.add(way.scale(reach))).map(eye::distanceTo).orElse(Double.MAX_VALUE);
            if (away < nearest) {
                nearest = away;
                near = car;
            }
            Panels panels = Panels.of(car);
            if (panels == null || car.distanceToSqr(eye) > Mth.square(reach + car.length())) {
                continue;
            }
            PartPicker.Spot at = PartPicker.Spot.of(car);
            Vec3 from = at.toModel(eye);
            Vec3 along = at.turn(way);
            for (int i = 0; i < PanelWork.SPOTS; i++) {
                if (!panels.has(i)) {
                    continue;
                }
                float[] is = panels.at(i);
                Vec3 to = new Vec3(is[0], is[1], is[2]).subtract(from);
                double ahead = to.dot(along);
                double off = Math.sqrt(Math.max(0.0, to.lengthSqr() - ahead * ahead));
                double score = off + ahead * 0.05;
                if (ahead > 0.0 && ahead < reach * 16.0 + 4.0 && off < panels.size(i) && panels.out(i).dot(to) < 0.0 && score < best) {
                    best = score;
                    on = car;
                    spot = i;
                }
            }
        }
        return on != null ? job(player, on, spot, tool.does) : near == null ? null : job(player, near, -1, tool.does);
    }

    private static Component no(String key, Object... with) {
        return Component.translatable("bodyshop.reikocars.no." + key, with);
    }

    /** What {@code does} would do to {@code spot} of {@code car} for {@code player}, wherever they're looking. */
    public static Job job(Player player, CarEntity car, int spot, Does does) {
        Panels panels = Panels.of(car);
        CarDamage damage = car.condition().damage();
        Component no = !CarsConfig.get(CarsConfig.HAND_BODYWORK) ? no("off")
                : panels == null ? no("wrong_kind", car.kindName())
                : !car.canBeUsedBy(player) ? no("locked")
                : car.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4 || car.isVehicle() || car.isPassenger() ? no("moving")
                : damage.roof() > 0.1F ? no("roof")
                : damage.worstDent() < PanelWork.STRAIGHT && damage.work().isNone() ? car.condition().body() < 0.995F ? no("too_small", CarCondition.percent(car.condition().body())) : no("no_dents")
                : spot < 0 ? no("point") : null;
        if (no != null) {
            return new Job(car, spot, null, no);
        }
        Spot is = spot(car, spot);
        int wet = is.fill() > 0.0F && is.coat() == Coat.BARE ? damage.work().wetFor(player.level().getGameTime()) : 0;
        boolean good = is.coat() == Coat.PAINTED && is.finish().ordinal() >= Finish.GOOD.ordinal();
        float level = is.level();
        boolean cloth = Cracks.at(car, spot) != null;
        boolean cracked = cloth && is.metal() > 0.004F;
        no = is.isStraight() ? no("straight") : good ? no("done") : cloth && does == Does.HAMMER || cracked && does == Does.FILL ? no("cracked") : switch (does) {
            case HAMMER -> is.coat() == Coat.PAINTED ? no("sand_first") : Math.abs(is.fill() > 0.0F ? level : is.metal()) <= 0.004F ? no("level") : null;
            case FILL -> is.coat() == Coat.PAINTED ? no("sand_first")
                    : is.metal() - is.fill() > TOO_DEEP ? no("too_deep")
                    : is.metal() < -0.004F ? no("metal_out")
                    : level >= PROUD ? no("plenty") : null;
            case SAND -> wet > 0 ? no("wet", (wet + 19) / 20) : level < -TOO_LOW ? no(cracked ? "cracked" : "too_low") : null;
            case PAINT -> wet > 0 ? no("wet", (wet + 19) / 20)
                    : is.coat() == Coat.PAINTED ? no("sand_first")
                    : level < -TOO_LOW ? no(cracked ? "cracked" : "too_low") : null;
            case PATCH -> !cloth ? no("metal")
                    : is.coat() == Coat.PAINTED ? no("sand_first")
                    : !cracked ? no("patched") : null;
        };
        return new Job(car, spot, does, no);
    }

    // ---------------------------------------------------------------- doing it

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static void wear(ServerPlayer player, ItemStack tool, int by) {
        tool.hurtAndBreak(by, player, LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
    }

    /** One spot on, or a few, made something else at once. */
    private interface Change {
        PanelWork to(PanelWork work);
    }

    /** Changes a side of {@code car}, and mends its body as much as that did its dents (or the other way about). */
    private static void change(CarEntity car, Zone zone, Change change) {
        long seed = seed(car);
        CarCondition was = car.condition();
        CarDamage damage = was.damage();
        Panels panels = Panels.of(car);
        float before = PanelWork.harm(damage, seed);
        PanelWork work = change.to(damage.work().opened(zone, damage.dent(zone), seed)).filledIn(zone, panels);
        Finish finished = work.finished(zone, panels);
        if (finished != null && finished.ordinal() >= Finish.GOOD.ordinal()) {
            work = work.closed(zone); // (as good as it ever was)
            damage = damage.withWork(zone, 0.0F, work);
        } else {
            damage = damage.withWork(zone, work.worst(zone), work);
        }
        float after = PanelWork.harm(damage, seed);
        float body = after <= 1.0E-4F && damage.roof() <= 0.0F ? 1.0F : before <= 1.0E-4F ? was.body() : 1.0F - (1.0F - was.body()) * after / before;
        car.setCondition(new CarCondition(was.oil(), was.engine(), was.tires(), was.brakes(), body, damage));
    }

    private static void claim(CarEntity car, ServerPlayer player) {
        if (car instanceof CustomCar custom) {
            custom.claim(player);
        }
    }

    /** How hard a blow is that was swung back {@code power} of the way: how far it moves the metal. */
    public static float blow(float power) {
        return HARDEST * power * power;
    }

    /** What a blow {@code hard} does to metal that's {@code in}: towards flat, and on past it if it's too hard. */
    public static float struck(float in, float hard) {
        return in >= 0.0F ? in - hard : in + hard;
    }

    /** {@code player} hits {@code spot} of {@code car} with a hammer swung back {@code power} of the way, 0 to 1. Whether that came to anything. */
    public static boolean hit(ServerPlayer player, CarEntity car, int spot, float power, ItemStack hammer) {
        Job job = job(player, car, spot, Does.HAMMER);
        if (!job.can()) {
            if (job.no != null) {
                say(player, job.no);
            }
            return false;
        }
        claim(car, player);
        Panels panels = Panels.of(car);
        float hard = blow(Mth.clamp(power, 0.0F, 1.0F));
        Spot was = spot(car, spot);
        Spot after = new Spot(struck(was.metal(), hard), 0.0F, 0.0F, Coat.BARE, was.blows() + 1);
        float metal = Math.abs(after.metal()) < after.stretched() ? Math.copySign(after.stretched(), after.metal()) : after.metal();
        Spot is = after.with(metal, 0.0F, 0.0F, Coat.BARE);
        change(car, PanelWork.zone(spot), work -> {
            PanelWork out = work.with(spot, is);
            for (int i = PanelWork.first(PanelWork.zone(spot)); i < PanelWork.first(PanelWork.zone(spot)) + PanelWork.count(PanelWork.zone(spot)); i++) {
                Spot beside = work.get(i);
                boolean next = Math.abs(PanelWork.column(i) - PanelWork.column(spot)) + Math.abs(PanelWork.row(i) - PanelWork.row(spot)) == 1;
                if (next && panels.has(i) && Cracks.at(car, i) == null && beside.coat() != Coat.PAINTED && beside.fill() == 0.0F && beside.metal() >= PanelWork.STRAIGHT && was.metal() > 0.0F) {
                    out = out.with(i, beside.with(Math.max(0.0F, beside.metal() - hard * SHARED), 0.0F, beside.smooth(), beside.coat()));
                }
            }
            return out;
        });
        wear(player, hammer, 1);
        Vec3 at = inWorld(car, panels, spot);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.BODY_HAMMER.get(), SoundSource.PLAYERS, 0.35F + power * 0.75F, 1.35F - power * 0.45F + car.level().random.nextFloat() * 0.08F);
        ServerLevel level = player.serverLevel();
        Vec3 out = PartPicker.Spot.of(car).turned(panels.out(spot).x, panels.out(spot).y, panels.out(spot).z).scale(0.08);
        level.sendParticles(was.fill() > 0.0F ? HandWork.DUST : was.coat() == Coat.SCRAPED ? new DustParticleOptions(Vec3.fromRGB24(com.reiko.cars.paint.Paint.rgb(car.color())).toVector3f(), 0.45F) : com.reiko.cars.registry.ModParticles.METAL_SPARK.get(),
                at.x + out.x, at.y + out.y, at.z + out.z, 2 + (int) (power * 5.0F), 0.06, 0.05, 0.06, 0.08);
        if (is.coat() == Coat.BARE && Math.abs(metal) <= 0.012F && was.fill() == 0.0F && Math.abs(was.metal()) > 0.03F) {
            say(player, Component.translatable("bodyshop.reikocars.dead_flat"));
            CarAdvancements.award(player, "metal_finish");
        }
        return true;
    }

    /** A tick of spreading filler, after {@code held} of them without a stop: it comes on faster the longer that is. */
    static void fill(ServerPlayer player, Job job, ItemStack tin, int held) {
        claim(job.car, player);
        long sets = player.level().getGameTime() + CarsConfig.get(CarsConfig.FILLER_SECONDS) * 20L;
        change(job.car, PanelWork.zone(job.spot), work -> {
            Spot is = work.get(job.spot);
            return work.with(job.spot, is.with(is.metal(), is.fill() + Math.min(0.006F, 0.002F + held * 0.0002F), 0.0F, Coat.BARE)).wetUntil(sets);
        });
        if (held % 4 == 3) {
            wear(player, tin, 1);
        }
    }

    /** How far a finished patch stands out, before it's been sanded down flush. */
    private static final float PATCH = 0.03F;

    /** A tick of laying cloth and resin over a crack, after {@code held} of them: it closes up, and once it has there's a patch on it to be sanded flush. */
    static void patch(ServerPlayer player, Job job, ItemStack kit, int held) {
        claim(job.car, player);
        long sets = player.level().getGameTime() + CarsConfig.get(CarsConfig.FILLER_SECONDS) * 20L;
        Spot was = spot(job.car, job.spot);
        float metal = Math.max(0.0F, was.metal() - Math.min(0.014F, 0.005F + held * 0.0004F));
        boolean closed = metal <= 0.004F;
        change(job.car, PanelWork.zone(job.spot), work -> {
            PanelWork out = work.with(job.spot, new Spot(closed ? 0.0F : metal, closed ? PATCH : 0.0F, 0.0F, Coat.BARE, 0));
            return closed ? out.wetUntil(sets) : out;
        });
        if (held % 4 == 3) {
            wear(player, kit, 1);
        }
        if (closed) {
            Vec3 at = inWorld(job.car, Panels.of(job.car), job.spot);
            job.car.level().playSound(null, at.x, at.y, at.z, ModSounds.FILLER_SPREAD.get(), SoundSource.PLAYERS, 0.7F, 0.8F);
            say(player, Component.translatable("bodyshop.reikocars.patch_on"));
            CarAdvancements.award(player, "patched_up");
        }
    }

    /**
     * A tick of sanding: {@code rub} is how far the block went, in blocks. Kept moving, it takes filler down until that's flush, and then
     * hardly any more, as it rides on the metal round it; held in one place, it only digs a hole.
     */
    static void sand(ServerPlayer player, Job job, ItemStack block, double rub, int held) {
        claim(job.car, player);
        change(job.car, PanelWork.zone(job.spot), work -> work.with(job.spot, sanded(work.get(job.spot), rub)));
        if (held % 10 == 9) {
            wear(player, block, 1);
        }
    }

    /** What a tick of sanding makes of a spot. */
    public static Spot sanded(Spot is, double rub) {
        float moved = (float) Mth.clamp(rub / 0.05, 0.0, 1.0);
        boolean digs = moved < 0.12F;
        float cut = is.fill() <= 0.0F ? 0.0F : digs ? 0.0012F : (0.0006F + 0.0018F * moved) * (is.level() > 0.0F ? 1.0F : 0.08F);
        float smooth = is.coat() == Coat.PAINTED ? 0.4F : is.smooth() + (digs ? -0.012F : 0.032F * moved);
        return is.with(is.metal(), is.fill() - cut, smooth, Coat.BARE);
    }

    /** It's had its coat of paint: how it is now is how it stays, until somebody sands that off again. */
    static void paint(ServerPlayer player, Job job, ItemStack can) {
        CarEntity car = job.car;
        claim(car, player);
        Zone zone = PanelWork.zone(job.spot);
        Panels panels = Panels.of(car);
        Spot is = spot(car, job.spot);
        Finish finish = is.finish();
        long seed = seed(car);
        PanelWork done = car.condition().damage().work().opened(zone, car.condition().damage().dent(zone), seed)
                .with(job.spot, is.with(is.metal(), is.fill(), is.smooth(), Coat.PAINTED));
        Finish side = done.finished(zone, panels);
        change(car, zone, work -> done);
        com.reiko.cars.care.Detailing.repainted(car, panels.at(job.spot)[0], panels.at(job.spot)[1], panels.at(job.spot)[2], 9.0F);
        wear(player, can, 1);
        SprayGunItem.puff(car.level(), inWorld(car, panels, job.spot), car.color());
        if (is.fill() > PanelWork.THICK || finish == Finish.ROUGH) {
            CarAdvancements.award(player, "bad_bodywork");
        }
        if (side == null) {
            say(player, Component.translatable("bodyshop.reikocars.painted", name(job.spot), finish.displayName()));
            return;
        }
        say(player, Component.translatable("bodyshop.reikocars.side_done", sideName(zone), side.displayName()));
        car.log().write(com.reiko.cars.logbook.Logbook.Kind.BODYWORK, Component.translatable("log.reikocars.side", sideName(zone), side.displayName()), com.reiko.cars.logbook.CarLog.name(player), -1.0);
        CarAdvancements.award(player, "bodywork");
        if (side == Finish.FLAWLESS) {
            CarAdvancements.award(player, "flawless_bodywork");
        }
        Vec3 at = car.position().add(0.0, car.tall() * 0.6, 0.0);
        if (side.ordinal() >= Finish.GOOD.ordinal()) {
            car.level().playSound(null, at.x, at.y, at.z, ModSounds.REPAIR.get(), SoundSource.PLAYERS, 0.8F, 1.1F);
            player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y, at.z, side == Finish.FLAWLESS ? 24 : 10, car.getBbWidth() * 0.45, 0.35, car.getBbWidth() * 0.45, 0.0);
        }
        if (car.owner() != null && !car.isOwner(player)) {
            CarJobs.work(player, CarJobs.REPAIR_PART, side.ordinal()); // (nothing for a rough one)
        }
    }

    /** Whether there's anything on {@code car} that a coat of paint all over would cover: metal or filler that's dry, and not too deep. */
    public static boolean wantsPaint(CarEntity car) {
        PanelWork work = car.condition().damage().work();
        for (int i = 0; i < PanelWork.SPOTS && !work.isNone(); i++) {
            if (work.isOpen(PanelWork.zone(i)) && takesPaint(car, i)) {
                return true;
            }
        }
        return false;
    }

    private static boolean takesPaint(CarEntity car, int spot) {
        PanelWork work = car.condition().damage().work();
        Spot is = work.get(spot);
        return is.coat() == Coat.BARE && is.level() >= -TOO_LOW && (is.fill() == 0.0F || work.wetFor(car.level().getGameTime()) == 0);
    }

    /** {@code car}'s been sprayed all over, at a booth or with a gun: that does for each spot that was ready for it, however good it is. */
    public static void paintedOver(CarEntity car) {
        for (Zone zone : Zone.values()) {
            PanelWork work = car.condition().damage().work();
            if (!work.isOpen(zone) || Panels.of(car) == null) {
                continue;
            }
            PanelWork done = work;
            for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
                Spot is = work.get(i);
                done = takesPaint(car, i) ? done.with(i, is.with(is.metal(), is.fill(), is.smooth(), Coat.PAINTED)) : done;
            }
            PanelWork painted = done;
            if (!painted.equals(work)) {
                change(car, zone, was -> painted);
            }
        }
    }

    // ---------------------------------------------------------------- what things are called

    public static Component sideName(Zone zone) {
        return Component.translatable("bodyshop.reikocars.side." + zone.name().toLowerCase(Locale.ROOT));
    }

    /** "Left side, door, upper half". */
    public static MutableComponent name(int spot) {
        Zone zone = PanelWork.zone(spot);
        boolean end = zone == Zone.FRONT || zone == Zone.REAR;
        int column = PanelWork.column(spot);
        int third = end ? column == 0 ? 0 : column == 3 ? 2 : 1 : column / 2;
        return Component.translatable("bodyshop.reikocars.spot", sideName(zone), Component.translatable("bodyshop.reikocars.place." + (end ? "end." : "side.") + third),
                Component.translatable("bodyshop.reikocars.row." + PanelWork.row(spot)));
    }
}
