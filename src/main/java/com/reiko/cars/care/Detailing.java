package com.reiko.cars.care;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.care.Care.Product;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.job.CarJobs;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wash.Dirt;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
import org.jetbrains.annotations.Nullable;

/**
 * Looking after a car's paint by hand: wash it, take the grit out of the paint with a clay bar, polish it till it's a mirror, and keep it
 * that way with wax or ceramic coating. All of it's done by going over the car, and how well that comes out is up to whoever's doing it.
 *
 * <p>It only ever makes a car better than it came: one that nobody's done this to looks and gets dirty the way it always did.
 */
public final class Detailing {
    /** What a thing in the hand does to paint. */
    public enum Does {
        CLAY, POLISH, WAX, COAT, WIPE;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** What it puts on, or null. */
        @Nullable
        public Product puts() {
            return this == WAX ? Product.WAX : this == COAT ? Product.CERAMIC : null;
        }
    }

    /**
     * What {@code does} would do to {@code patch} of {@code car}, with a hand at {@code at} (in the model's pixels); {@code no} is why it
     * can't. ({@code patch} is -1 if they aren't pointing at one.)
     */
    public record Job(CarEntity car, int patch, Vec3 at, Does does, @Nullable Component no) {
        public boolean can() {
            return no == null;
        }

        public Vec3 inWorld() {
            return PartPicker.Spot.of(car).toWorld(new float[] {(float) at.x, (float) at.y, (float) at.z});
        }
    }

    /** Any more dirt than this and it has to be washed first: it'd only be rubbed in. */
    public static final float CLEAN = 0.1F;
    /** A polisher that goes no further than this a tick, in blocks, is as good as standing still; and past the other, it's too fast to do much. */
    public static final double STANDS_STILL = 0.018;
    public static final double TOO_FAST = 0.13;
    /** How near a patch has to be under the hand to count. */
    private static final float UNDER = 0.35F;
    /** How far along a patch, or a whole car, has to be to be called done. */
    public static final float DONE = 0.95F;
    /** How many strokes a dab of polishing compound lasts. */
    public static final int DAB = 50;

    private Detailing() {
    }

    // ---------------------------------------------------------------- what they're pointing at

    private static double reach(Player player) {
        Vec3 eye = player.getEyePosition();
        double reach = player.blockInteractionRange() + 0.5;
        HitResult wall = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return wall.getType() == HitResult.Type.MISS ? reach : wall.getLocation().distanceTo(eye) + 0.05;
    }

    /** What {@code held} would do to what {@code player} is looking at; null if that's no car, or it isn't one of these things. */
    @Nullable
    public static Job job(Player player, ItemStack held) {
        if (!(held.getItem() instanceof CareToolItem tool) || player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = reach(player);
        CarEntity on = null;
        int patch = -1;
        Vec3 where = Vec3.ZERO;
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
            Skin skin = Skin.of(car);
            if (skin == null || car.distanceToSqr(eye) > Mth.square(reach + car.length())) {
                continue;
            }
            PartPicker.Spot at = PartPicker.Spot.of(car);
            Vec3 from = at.toModel(eye);
            Vec3 along = at.turn(way);
            for (int i = 0; i < Skin.PATCHES; i++) {
                if (!skin.has(i)) {
                    continue;
                }
                float[] is = skin.at(i);
                Vec3 to = new Vec3(is[0], is[1], is[2]).subtract(from);
                double ahead = to.dot(along);
                double off = Math.sqrt(Math.max(0.0, to.lengthSqr() - ahead * ahead));
                double score = off + ahead * 0.05;
                // (An arm reaches a little way over the edge of a roof that's higher than the eye.)
                if (ahead > 0.0 && ahead < reach * 16.0 + 4.0 && off < skin.gap(i) * 1.2F + 2.0F && skin.out(i).dot(to) < to.length() * 0.3 && score < best) {
                    best = score;
                    on = car;
                    patch = i;
                    // Where the hand is: as near the patch as they're pointing, but on the paint.
                    Vec3 hand = along.scale(ahead).subtract(to);
                    where = new Vec3(is[0], is[1], is[2]).add(hand.subtract(skin.out(i).scale(hand.dot(skin.out(i)))));
                }
            }
        }
        return on != null ? job(player, on, patch, where, tool.does) : near == null ? null : job(player, near, -1, Vec3.ZERO, tool.does);
    }

    private static Component no(String key, Object... with) {
        return Component.translatable("care.reikocars.no." + key, with);
    }

    /** What {@code does} would do with a hand right on {@code patch} of {@code car}, wherever {@code player} is looking. */
    public static Job job(Player player, CarEntity car, int patch, Does does) {
        Skin skin = Skin.of(car);
        return job(player, car, patch, skin == null || patch < 0 || !skin.has(patch) ? Vec3.ZERO : new Vec3(skin.at(patch)[0], skin.at(patch)[1], skin.at(patch)[2]), does);
    }

    public static Job job(Player player, CarEntity car, int patch, Vec3 at, Does does) {
        Skin skin = Skin.of(car);
        boolean wet = does.puts() != null && (car.isInWater() || Dirt.rainedOn(car));
        Component no = !CarsConfig.get(CarsConfig.DETAILING) ? no("off")
                : skin == null ? no("wrong_kind", car.kindName())
                : !car.canBeUsedBy(player) ? no("locked")
                : car.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4 || car.isVehicle() || car.isPassenger() ? no("moving")
                : does != Does.WIPE && car.snow() > 0.05F ? no("snow")
                : does != Does.WIPE && car.dirt() >= CLEAN ? no("dirty", Dirt.describe(car.dirt()))
                : wet ? no("wet")
                : does == Does.POLISH && !player.getAbilities().instabuild && dab(player).isEmpty() ? no("no_compound", ModItems.POLISHING_COMPOUND.get().getDescription())
                : patch < 0 || !skin.has(patch) ? no("point") : null;
        if (no == null) {
            // Whatever's under the hand will do, not only the patch it's nearest to.
            Component here = refuses(car, patch, does);
            boolean any = here == null;
            for (int i = 0; i < Skin.PATCHES && !any; i++) {
                any = skin.under(i, patch, at.x, at.y, at.z) > UNDER && refuses(car, i, does) == null;
            }
            no = any ? null : here;
        }
        return new Job(car, patch, at, does, no);
    }

    /** The compound they have on them. */
    private static ItemStack dab(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.POLISHING_COMPOUND.get())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** The paint on {@code patch} of {@code car}. */
    public static int paint(CarEntity car, Skin skin, int patch) {
        Fitted part = car instanceof CustomCar custom && skin.slot(patch) != null ? custom.build().get(skin.slot(patch)) : null;
        return part == null ? car.color() : part.color();
    }

    /** How much of a shine {@code patch} has got for a coating to go on: matte paint isn't supposed to, and plating always has. */
    private static float ready(Care care, PaintFinish finish, int patch) {
        return finish == PaintFinish.MATTE || finish.isMetal() ? 1.0F : care.gloss(patch);
    }

    /** As far as a polisher gets with it: grit that hasn't been taken out goes round under the pad. */
    public static float best(Care care, int patch) {
        return 0.6F + 0.4F * care.clay(patch);
    }

    /** Why {@code does} does nothing for {@code patch} of {@code car}, or null if it does something. */
    @Nullable
    private static Component refuses(CarEntity car, int patch, Does does) {
        Care care = car.care();
        PaintFinish finish = Paint.finish(paint(car, Skin.of(car), patch));
        Product on = care.coatOf(patch);
        Product puts = does.puts();
        float coat = care.coat(patch);
        if (does == Does.WIPE) {
            return care.film(patch) > 0.0F ? null : no("nothing_on");
        }
        if (does == Does.CLAY) {
            return care.film(patch) > 0.0F ? no("wipe_first") : care.clay(patch) >= 0.995F ? no("clayed") : null;
        }
        if (does == Does.POLISH) {
            float best = best(care, patch);
            return finish == PaintFinish.MATTE ? no("matte") : finish.isMetal() ? no("plated")
                    : care.gloss(patch) < best - 0.01F ? null
                    : on == Product.CERAMIC && coat > 0.85F ? no("coated_already")
                    : on != null || care.film(patch) > 0.0F ? null // (it takes the old wax off)
                    : no(best < DONE ? "clay_first" : "polished");
        }
        if (puts == Product.WAX && finish == PaintFinish.MATTE) {
            return no("matte_wax");
        }
        return care.film(patch) > 0.0F && care.filmOf(patch) != puts ? no("wipe_first")
                : care.film(patch) >= 0.99F ? no("enough")
                : puts == Product.WAX && on == Product.CERAMIC && coat > 0.3F ? no("coated_already")
                : puts == Product.CERAMIC && on == Product.WAX ? no("waxed_over")
                : on == puts && coat > 0.85F ? no(puts == Product.WAX ? "waxed_already" : "coated_already") : null;
    }

    // ---------------------------------------------------------------- doing it

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    /** How much of what it could do a hand does that goes {@code rub} blocks a tick. */
    public static float works(Does does, double rub) {
        return does != Does.POLISH ? (float) Mth.clamp(rub / 0.045, 0.0, 1.0)
                : (float) (Mth.clamp((rub - STANDS_STILL * 0.6) / 0.02, 0.0, 1.0) * Mth.clampedLerp(1.0, 0.3, (rub - TOO_FAST) / 0.12));
    }

    /** One stroke of {@code tool}, its hand going {@code rub} blocks a tick. */
    static void stroke(ServerPlayer player, Job job, ItemStack tool, double rub) {
        CarEntity car = job.car;
        Skin skin = Skin.of(car);
        float works = works(job.does, rub);
        if (skin == null || works <= 0.0F) {
            return;
        }
        if (car instanceof CustomCar custom) {
            custom.claim(player);
        }
        Care was = car.care();
        Care.Edit to = was.edit().of(skin.count());
        long now = car.level().getGameTime();
        for (int i = 0; i < Skin.PATCHES; i++) {
            float under = skin.under(i, job.patch, job.at.x, job.at.y, job.at.z) * works;
            if (under > 0.0F && refuses(car, i, job.does) == null) {
                work(was, to, i, job.does, under, Paint.finish(paint(car, skin, i)), now);
            }
        }
        Care is = to.done();
        if (!is.equals(was)) {
            car.setCare(is);
            finished(player, car, skin, job.does, was, is);
        }
        int used = tool.getDamageValue();
        tool.hurtAndBreak(1, player, LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
        if (job.does == Does.POLISH && !player.getAbilities().instabuild && tool.getDamageValue() != used && tool.getDamageValue() % DAB == 1) {
            dab(player).shrink(1); // (one to start with, and then another every so often)
        }
    }

    /** What one stroke does to {@code patch}, with so much of a hand on it. */
    private static void work(Care was, Care.Edit to, int patch, Does does, float under, PaintFinish finish, long now) {
        Product on = was.coatOf(patch);
        Product film = was.filmOf(patch);
        switch (does) {
            case CLAY -> to.clay(patch, was.clay(patch) + 0.2F * under);
            case POLISH -> {
                // Whatever's on it goes first.
                if (film != null) {
                    to.film(patch, film, was.film(patch) - 0.4F * under);
                } else if (on != null) {
                    to.coat(patch, on, was.coat(patch) - 0.35F * under);
                }
                float best = best(was, patch);
                to.gloss(patch, Math.max(was.gloss(patch), Math.min(best, was.gloss(patch) + Math.max(0.01F, 0.17F * under))));
            }
            case WAX, COAT -> {
                to.film(patch, does.puts(), was.film(patch) + 0.3F * under);
                if (was.film(patch) < 0.7F) {
                    to.put(patch, now);
                }
            }
            case WIPE -> {
                int age = was.age(patch, now);
                boolean late = age > film.late();
                float off = Math.min(was.film(patch), Math.max(0.01F, (late ? 0.12F : 0.25F) * under));
                float quality = quality(was, finish, patch, film) * (age < film.ready() ? 0.5F : late ? 0.6F : 1.0F);
                float had = on == film ? was.coat(patch) : 0.0F;
                to.film(patch, film, was.film(patch) - off).coat(patch, film, Math.max(had, Math.min(quality, had + off * quality * 1.02F)));
            }
        }
    }

    /** How well {@code product} can take to {@code patch}: wax to anything, though it lasts longer on clean paint; ceramic coating only to clean paint with a shine. */
    public static float quality(Care care, PaintFinish finish, int patch, Product product) {
        return product == Product.WAX ? 0.65F + 0.35F * care.clay(patch) : 0.2F + 0.4F * care.clay(patch) + 0.4F * ready(care, finish, patch);
    }

    /** The polisher's been in one place for too long: a dull patch, that wants doing again. */
    static void burn(ServerPlayer player, Job job) {
        Care care = job.car.care();
        job.car.setCare(care.edit().gloss(job.patch, care.gloss(job.patch) - 0.3F).done());
        Vec3 at = job.inWorld();
        player.serverLevel().sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 8, 0.08, 0.05, 0.08, 0.01);
        job.car.level().playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.25F, 1.6F);
        say(player, Component.translatable("care.reikocars.burned"));
    }

    /** How far along the whole of {@code car} is with what {@code does} does, 0 to 1. */
    public static float along(CarEntity car, Skin skin, Care care, Does does) {
        float sum = 0.0F;
        for (int i = 0; i < Skin.PATCHES; i++) {
            if (skin.has(i)) {
                PaintFinish finish = Paint.finish(paint(car, skin, i));
                sum += switch (does) {
                    case CLAY -> care.clay(i);
                    case POLISH -> ready(care, finish, i);
                    case WAX, COAT -> care.film(i) > 0.0F && care.filmOf(i) == does.puts() ? care.film(i) : care.coatOf(i) == does.puts() && care.coat(i) > 0.3F ? 1.0F : 0.0F;
                    case WIPE -> care.film(i) > 0.0F ? 0.0F : care.coat(i) > 0.3F ? 1.0F : 0.0F;
                };
            }
        }
        return sum / skin.count();
    }

    /** Whether that stroke was the last one wanted, all over the car; and if so, says so. */
    private static void finished(ServerPlayer player, CarEntity car, Skin skin, Does does, Care was, Care is) {
        if (does.puts() != null || along(car, skin, was, does) >= DONE || along(car, skin, is, does) < DONE) {
            return;
        }
        Product coated = is.coated();
        String step = does == Does.WIPE ? coated == null ? "waxed" : coated == Product.WAX ? "waxed" : "coated" : does == Does.CLAY ? "clayed" : "polished";
        float good = coated == null ? 1.0F : is.covered(coated);
        Component words = does == Does.WIPE ? Component.translatable("care.reikocars.done." + step, Math.round(good * 100.0F)) : Component.translatable("care.reikocars.done." + step);
        say(player, words);
        CarAdvancements.award(player, step + "_car");
        if (does == Does.WIPE && coated == Product.CERAMIC && good >= 0.9F) {
            CarAdvancements.award(player, "flawless_coating");
        }
        if (does != Does.CLAY) {
            car.log().write(Logbook.Kind.PAINT, Component.translatable("log.reikocars." + step), CarLog.name(player), -1.0);
            if (car.owner() != null && !car.isOwner(player)) {
                CarJobs.work(player, CarJobs.REPAIR_PART, step.equals("waxed") ? 1 : 3);
            }
        }
        Vec3 at = car.position().add(0.0, car.carType().height * 0.6, 0.0);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.CARE_READY.get(), SoundSource.PLAYERS, 1.0F, 0.9F);
        player.serverLevel().sendParticles(ParticleTypes.WAX_OFF, at.x, at.y, at.z, 30, car.getBbWidth() * 0.45, 0.35, car.getBbWidth() * 0.45, 0.0);
    }

    // ---------------------------------------------------------------- what undoes it

    /** How often a car's wax and coating wear, in ticks. */
    private static final int WEARS_EVERY = 100;

    /** One server tick of {@code car}'s wax and coating wearing off, which they do anywhere but in a garage. */
    public static void tick(CarEntity car) {
        Care care = car.care();
        if (care.coated() == null || (car.tickCount + car.getId()) % WEARS_EVERY != 0 || com.reiko.cars.garage.GarageDoors.garaged(car)) {
            return;
        }
        boolean[] worn = new boolean[Product.values().length];
        boolean any = false;
        for (Product product : Product.values()) {
            double chance = care.covered(product) <= 0.0F || product.wearsIn() <= 0.0 ? 0.0 : WEARS_EVERY / product.wearsIn();
            any |= worn[product.ordinal()] = car.getRandom().nextDouble() < chance;
        }
        if (any) {
            car.setCare(worn(care, worn[0] ? 1 : 0, worn[1] ? 1 : 0));
        }
    }

    /** {@code care} with so many hundredths off its wax, and off its ceramic coating. */
    public static Care worn(Care care, int wax, int ceramic) {
        Care.Edit to = care.edit();
        for (int i = 0; i < Skin.PATCHES; i++) {
            Product on = care.coatOf(i);
            if (on != null) {
                to.coat(i, on, care.coat(i) - (on == Product.WAX ? wax : ceramic) / 100.0F);
            }
        }
        return to.done();
    }

    /** New paint on {@code car} within {@code reach} pixels of (x, y, z): nobody's looked after that yet. */
    public static void repainted(CarEntity car, float x, float y, float z, float reach) {
        Skin skin = Skin.of(car);
        Care care = car.care();
        if (skin == null || care.isNone()) {
            return;
        }
        Care.Edit to = care.edit();
        for (int i = 0; i < Skin.PATCHES; i++) {
            if (skin.has(i) && Mth.square(skin.at(i)[0] - x) + Mth.square(skin.at(i)[1] - y) + Mth.square(skin.at(i)[2] - z) < reach * reach) {
                to.bare(i);
            }
        }
        car.setCare(to.done());
    }

    /** {@code car}'s another color: whatever that's on starts again (on a custom car that's its frame; its parts have paint of their own). */
    public static void resprayed(CarEntity car) {
        Care care = car.care();
        Skin skin = care.isNone() ? null : Skin.of(car);
        if (skin == null) {
            return;
        }
        Care.Edit to = care.edit();
        for (int i = 0; i < Skin.PATCHES; i++) {
            if (skin.slot(i) == null) {
                to.bare(i);
            }
        }
        car.setCare(to.done());
    }

    /** {@code car} has other parts on it, or other paint on them, than it did as {@code before}: where that is, it starts again. */
    public static void rebuilt(CustomCar car, com.reiko.cars.custom.Build before) {
        Care care = car.care();
        Skin skin = care.isNone() ? null : Skin.of(car);
        if (skin == null) {
            return;
        }
        Care.Edit to = care.edit().of(skin.count());
        for (int i = 0; i < Skin.PATCHES; i++) {
            Fitted had = skin.slot(i) == null ? null : before.get(skin.slot(i));
            Fitted has = skin.slot(i) == null ? null : car.build().get(skin.slot(i));
            boolean same = skin.slot(i) == null || had != null && has != null && had.part().id().equals(has.part().id()) && had.color() == has.color();
            if (!skin.has(i) || !same) {
                to.bare(i);
            }
        }
        car.setCare(to.done());
    }

    // ---------------------------------------------------------------- what's said of it

    /** "Waxed (82%)" and the like, for a car that's been picked up. */
    public static void addTo(List<Component> tooltip, ItemStack stack) {
        Care care = stack.getOrDefault(ModDataComponents.CARE.get(), Care.NONE);
        if (care.shine() > 0.05F) {
            tooltip.add(Component.translatable("care.reikocars.line.polished", Math.round(care.shine() * 100.0F)).withStyle(ChatFormatting.AQUA));
        }
        Product coated = care.coated();
        if (coated != null) {
            tooltip.add(Component.translatable("care.reikocars.line." + coated.id(), Math.round(care.covered(coated) * 100.0F)).withStyle(ChatFormatting.AQUA));
        }
    }
}
