package com.reiko.cars.bodyshop;

import com.reiko.cars.bodyshop.BodyShop.Does;
import com.reiko.cars.bodyshop.BodyShop.Job;
import com.reiko.cars.registry.ModSounds;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * What someone's in the middle of doing to a car with a body shop tool. Both sides follow it from where the player's looking; the server
 * does the work, and the client only shows it.
 *
 * <p>A hammer's the odd one out: how far back it was swung when it's let go is a matter of a twentieth of a second, so the client says
 * that itself ({@link com.reiko.cars.network.BodyHammerPayload}).
 */
public final class HandWork {
    public static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(0.86F, 0.68F, 0.66F), 0.7F);

    private static final Map<Player, HandWork> ON_SERVER = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, HandWork> ON_CLIENT = Collections.synchronizedMap(new WeakHashMap<>());

    /** When the key was last held, and how long it had been then. */
    private long last = Long.MIN_VALUE / 2;
    private int held;
    private long lastBlow = Long.MIN_VALUE / 2;
    @Nullable
    private Vec3 looked;
    /** How far it's gone over the metal each tick, lately, in blocks. */
    private double rub;
    /** Which spot of which car it's on, and for how long it has been. */
    private int car = -1;
    private int spot = -1;
    private int onSpot;
    @Nullable
    private Job job;

    private HandWork() {
    }

    private static Map<Player, HandWork> all(Player player) {
        return player.level().isClientSide ? ON_CLIENT : ON_SERVER;
    }

    @Nullable
    public static HandWork of(Player player) {
        return all(player).get(player);
    }

    /** What it's touching, if {@code player}'s at work right now; null if they aren't, or it's touching nothing. */
    @Nullable
    public static Job working(Player player) {
        HandWork work = player.isAlive() && player.isUsingItem() && player.getUseItem().getItem() instanceof BodyToolItem ? of(player) : null;
        return work == null || work.job == null || !work.job.can() ? null : work.job;
    }

    /** How far a hammer that's been held back for {@code ticks} is swung, 0 to 1: back, and then forward again, and so on. */
    public static float swing(float ticks) {
        float at = Math.max(0.0F, ticks) % (BodyShop.SWING * 2.0F) / BodyShop.SWING;
        return at <= 1.0F ? at : 2.0F - at;
    }

    /** A tick with the key held down on {@code tool}. */
    static void tick(Player player, ItemStack tool) {
        all(player).computeIfAbsent(player, key -> new HandWork()).work(player, tool);
    }

    private void work(Player player, ItemStack tool) {
        long now = player.level().getGameTime();
        boolean fresh = now - last > 3L;
        held = fresh ? 0 : held + 1;
        last = now;
        job = BodyShop.job(player, tool);
        Vec3 look = player.getLookAngle();
        double far = job == null || job.spot() < 0 ? 1.5 : player.getEyePosition().distanceTo(BodyShop.inWorld(job.car(), Panels.of(job.car()), job.spot()));
        double went = fresh || looked == null ? 0.0 : look.distanceTo(looked) * Math.min(4.0, far);
        looked = look;
        rub = fresh ? 0.0 : Mth.lerp(0.4, rub, Math.min(0.3, went)); // (a hand that turns back at the end of a stroke hasn't stopped)
        if (job == null || !job.can()) {
            car = spot = -1;
            return;
        }
        if (car != job.car().getId() || spot != job.spot()) {
            car = job.car().getId();
            spot = job.spot();
            onSpot = 0;
        }
        onSpot++;
        if (!(player instanceof ServerPlayer worker)) {
            return;
        }
        switch (job.does()) {
            case FILL -> {
                if (held % 9 == 1) {
                    sound(worker, ModSounds.FILLER_SPREAD.get(), 0.5F, 0.9F + player.getRandom().nextFloat() * 0.2F);
                }
                BodyShop.fill(worker, job, tool, held);
            }
            case PATCH -> {
                if (held % 9 == 1) {
                    sound(worker, ModSounds.RESIN_ROLL.get(), 0.6F, 0.9F + player.getRandom().nextFloat() * 0.2F);
                }
                BodyShop.patch(worker, job, tool, held);
            }
            case SAND -> BodyShop.sand(worker, job, tool, rub, held);
            case PAINT -> {
                if (onSpot % 6 == 1) {
                    com.reiko.cars.paint.SprayGunItem.puff(player.level(), BodyShop.inWorld(job.car(), Panels.of(job.car()), spot), job.car().color());
                }
                if (onSpot >= BodyShop.PAINTING) {
                    onSpot = 0;
                    BodyShop.paint(worker, job, tool);
                }
            }
            default -> {
            }
        }
    }

    private void sound(ServerPlayer player, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        Vec3 at = BodyShop.inWorld(job.car(), Panels.of(job.car()), job.spot());
        player.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** {@code player} says they let a hammer go, {@code power} of the way back, at {@code spot} of {@code car}: true if they've been holding one back, and are near enough. */
    public static boolean strike(ServerPlayer player, com.reiko.cars.car.CarEntity car, int spot, float power) {
        ItemStack hammer = player.getMainHandItem();
        HandWork work = of(player);
        long now = player.level().getGameTime();
        Panels panels = Panels.of(car);
        if (!(hammer.getItem() instanceof BodyToolItem tool) || tool.does != Does.HAMMER || work == null || now - work.last > 20L || now - work.lastBlow < 4L || panels == null || spot < 0
                || spot >= PanelWork.SPOTS || !panels.has(spot) || player.isPassenger() || player.isSpectator() || !Float.isFinite(power)
                || BodyShop.inWorld(car, panels, spot).distanceTo(player.getEyePosition()) > player.blockInteractionRange() + 2.0) {
            return false;
        }
        work.lastBlow = now;
        return BodyShop.hit(player, car, spot, power, hammer);
    }

    static void stop(Player player) {
        HandWork work = of(player);
        if (work != null) {
            work.job = null;
            work.car = work.spot = -1;
            work.rub = 0.0;
        }
    }

    // ---------------------------------------------------------------- how it's coming on, to show

    /** How far the block's going over the metal, each tick, in blocks. */
    public double rub() {
        return rub;
    }

    /** How much of a coat of paint is on, 0 to 1. */
    public float painted() {
        return Math.min(1.0F, onSpot / (float) BodyShop.PAINTING);
    }
}
