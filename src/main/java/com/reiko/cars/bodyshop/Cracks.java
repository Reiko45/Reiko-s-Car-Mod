package com.reiko.cars.bodyshop;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.bodyshop.PanelWork.Spot;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What a crash does to panels made of cloth and resin (see {@link Composite}), which don't dent. A knock that isn't too much for one bends it, and it
 * springs back as if nothing had happened; anything harder, and it cracks. A crack can't be hammered out: it takes a patch.
 */
public final class Cracks {
    /** How much of a dent a panel as strong as a steel one shrugs off. */
    private static final float SPRINGS = 0.09F;

    private Cracks() {
    }

    /** What {@code car} is made of at {@code spot}, or null if that's metal. */
    @Nullable
    public static Composite at(CarEntity car, int spot) {
        if (!(car instanceof CustomCar custom) || spot < 0 || !CarsConfig.get(CarsConfig.SPRINGS_BACK)) {
            return null;
        }
        Panels panels = Panels.of(car);
        PartSlot slot = panels == null ? null : panels.slot(spot);
        Fitted fitted = slot == null ? null : custom.build().get(slot);
        return fitted == null ? null : fitted.composite();
    }

    /** The most of a dent {@code composite} springs back from. */
    public static float springs(Composite composite) {
        return SPRINGS * composite.strength() * composite.strength();
    }

    /**
     * {@code car}'s just hit something, and was in {@code was} before that: puts right what its light panels sprang back from. It's told apart spot by
     * spot, so a steel bumper's dented as ever under a carbon hood that isn't.
     */
    public static void settle(CarEntity car, CarCondition was) {
        Panels panels = car instanceof CustomCar ? Panels.of(car) : null;
        if (panels == null) {
            return;
        }
        long seed = BodyShop.seed(car);
        CarCondition is = car.condition();
        CarDamage damage = is.damage();
        float before = PanelWork.harm(was.damage(), seed);
        float hit = PanelWork.harm(damage, seed);
        int cracked = -1;
        int sprang = -1;
        float worst = 0.0F;
        for (Zone zone : Zone.values()) {
            PanelWork work = damage.work().opened(zone, damage.dent(zone), seed);
            boolean changed = false;
            boolean clean = !was.damage().work().isOpen(zone);
            for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
                Composite made = panels.has(i) ? at(car, i) : null;
                Spot now = work.get(i);
                Spot then = PanelWork.at(was.damage(), i, seed);
                float in = now.metal() - then.metal();
                if (made == null || in <= 1.0E-4F) {
                    continue;
                }
                float back = springs(made);
                changed = true;
                if (in <= back) {
                    work = work.with(i, then);
                    sprang = i;
                } else {
                    // (What's stronger gives less, even once it's cracked.)
                    work = work.with(i, now.with(then.metal() + in - back * 0.5F, 0.0F, 0.0F, PanelWork.Coat.SCRAPED));
                    if (in > worst) {
                        worst = in;
                        cracked = i;
                    }
                }
            }
            if (!changed) {
                continue;
            }
            work = work.filledIn(zone, panels);
            float left = work.worst(zone);
            damage = damage.withWork(zone, left < PanelWork.STRAIGHT && clean ? 0.0F : left, left < PanelWork.STRAIGHT && clean ? work.closed(zone) : work);
        }
        if (cracked < 0 && sprang < 0) {
            return;
        }
        float share = hit - before <= 1.0E-4F ? 1.0F : Mth.clamp((PanelWork.harm(damage, seed) - before) / (hit - before), 0.0F, 1.0F);
        float body = was.body() - Math.max(0.0F, was.body() - is.body()) * share;
        car.setCondition(new CarCondition(is.oil(), is.engine(), is.tires(), is.brakes(), body, damage));
        if (cracked < 0) {
            if (car.getControllingPassenger() instanceof ServerPlayer driver) {
                CarAdvancements.award(driver, "sprang_back");
            }
            return;
        }
        Vec3 at = BodyShop.inWorld(car, panels, cracked);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.PANEL_CRACK.get(), SoundSource.NEUTRAL, 0.7F + Math.min(0.6F, worst), 1.1F - Math.min(0.25F, worst * 0.4F));
        if (car.level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(at(car, cracked).fiber().cloth().getFirst())), at.x, at.y, at.z, 6 + (int) (worst * 26.0F), 0.18, 0.14, 0.18, 0.09);
        }
    }
}
