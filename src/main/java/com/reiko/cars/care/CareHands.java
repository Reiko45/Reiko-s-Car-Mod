package com.reiko.cars.care;

import com.reiko.cars.bodyshop.HandWork;
import com.reiko.cars.care.Detailing.Does;
import com.reiko.cars.care.Detailing.Job;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What someone's in the middle of doing to a car's paint, and how fast their hand's going over it. Both sides follow it from where the
 * player's looking, as they do {@link HandWork}; the server does the work, and the client only shows it.
 */
public final class CareHands {
    /** The work's done once in so many ticks. */
    public static final int STROKE = 4;
    /** How hot the paint gets each tick under a polisher that's standing still, and how much of that goes again under one that's moving, or none at all. */
    private static final float HEATS = 0.022F;
    private static final float COOLS = 0.012F;

    private static final Map<Player, CareHands> ON_SERVER = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, CareHands> ON_CLIENT = Collections.synchronizedMap(new WeakHashMap<>());

    private long last = Long.MIN_VALUE / 2;
    private int held;
    @Nullable
    private Vec3 looked;
    /** How far it's gone over the paint each tick, lately, in blocks. */
    private double rub;
    private float heat;
    @Nullable
    private Job job;

    private CareHands() {
    }

    private static Map<Player, CareHands> all(Player player) {
        return player.level().isClientSide ? ON_CLIENT : ON_SERVER;
    }

    @Nullable
    public static CareHands of(Player player) {
        return all(player).get(player);
    }

    /** What it's touching, if {@code player}'s at work right now; null if they aren't, or it's touching nothing. */
    @Nullable
    public static Job working(Player player) {
        CareHands hands = player.isAlive() && player.isUsingItem() && player.getUseItem().getItem() instanceof CareToolItem ? of(player) : null;
        return hands == null || hands.job == null || !hands.job.can() ? null : hands.job;
    }

    /** A tick with the key held down on {@code tool}. */
    static void tick(Player player, ItemStack tool) {
        all(player).computeIfAbsent(player, key -> new CareHands()).work(player, tool);
    }

    private void work(Player player, ItemStack tool) {
        long now = player.level().getGameTime();
        long gone = now - last;
        boolean fresh = gone > 3L;
        held = fresh ? 0 : held + 1;
        last = now;
        job = Detailing.job(player, tool);
        Vec3 look = player.getLookAngle();
        double far = job == null || job.patch() < 0 ? 1.5 : player.getEyePosition().distanceTo(job.inWorld());
        double went = fresh || looked == null ? 0.0 : look.distanceTo(looked) * Math.min(4.0, far);
        looked = look;
        rub = fresh ? 0.0 : Mth.lerp(0.4, rub, Math.min(0.4, went)); // (a hand that turns back at the end of a stroke hasn't stopped)
        if (fresh) {
            heat = Math.max(0.0F, heat - gone * COOLS);
        }
        if (job == null || !job.can()) {
            heat = Math.max(0.0F, heat - COOLS);
            return;
        }
        boolean burns = false;
        if (job.does() == Does.POLISH) {
            float still = (float) Mth.clamp(1.0 - rub / Detailing.STANDS_STILL, 0.0, 1.0);
            heat = Mth.clamp(heat + (held < 8 ? 0.0F : still * HEATS) - (1.0F - still) * COOLS, 0.0F, 1.0F);
            burns = heat >= 1.0F;
            heat = burns ? 0.55F : heat;
        }
        if (player instanceof ServerPlayer worker) {
            if (burns) {
                Detailing.burn(worker, job);
            }
            if (held % STROKE == STROKE - 1) {
                Detailing.stroke(worker, job, tool, rub);
            }
        }
    }

    static void stop(Player player) {
        CareHands hands = of(player);
        if (hands != null) {
            hands.job = null;
            hands.rub = 0.0;
            hands.looked = null;
        }
    }

    // ---------------------------------------------------------------- to show

    /** How far it's going over the paint, each tick, in blocks. */
    public double rub() {
        return rub;
    }

    /** How hot the paint's getting under a polisher, 0 to 1: at that, it burns. */
    public float heat(long now) {
        return Math.max(0.0F, heat - Math.max(0L, now - last - 1L) * COOLS);
    }
}
