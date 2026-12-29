package com.reiko.cars.service;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.ServiceWork.Does;
import com.reiko.cars.service.ServiceWork.Job;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** What someone's in the middle of doing to a car with a tool or a new part. Both sides follow it from where the player's looking; the server does the work, and the client only shows it. */
public final class ServiceHands {
    private static final Map<Player, ServiceHands> ON_SERVER = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, ServiceHands> ON_CLIENT = Collections.synchronizedMap(new WeakHashMap<>());

    /** On a client: what's been tested, on which car, and when that was. */
    private static final Map<CustomCar, Map<Place, Long>> TESTED = new WeakHashMap<>();
    private static final long REMEMBERS = 20L * 60L * 5L;

    private long last = Long.MIN_VALUE / 2;
    private int car = -1;
    @Nullable
    private Place place;
    private int on;
    @Nullable
    private Job job;
    /** Which way a drain plug's being turned, for as long as the key's held; and whether that's as far as it goes. */
    @Nullable
    private Does turning;
    private boolean turned;

    private ServiceHands() {
    }

    private static Map<Player, ServiceHands> all(Player player) {
        return player.level().isClientSide ? ON_CLIENT : ON_SERVER;
    }

    /** What {@code player}'s doing right now, or null. */
    @Nullable
    public static Job working(Player player) {
        ServiceHands work = player.isAlive() && player.isUsingItem() && player.getUseItem().getItem() instanceof ServiceItem ? all(player).get(player) : null;
        return work == null || work.job == null || !work.job.can() ? null : work.job;
    }

    /** How far through it they are, 0 to 1. */
    public static float progress(Player player) {
        Job job = working(player);
        return job == null ? 0.0F : Math.min(1.0F, all(player).get(player).on / (float) job.does().ticks(job.car()));
    }

    static void tick(Player player, ItemStack held) {
        all(player).computeIfAbsent(player, key -> new ServiceHands()).work(player, held);
    }

    private void work(Player player, ItemStack held) {
        long now = player.level().getGameTime();
        if (now - last > 3L) {
            place = null;
            turning = null;
            turned = false;
        }
        last = now;
        job = ServiceWork.job(player, held);
        if (job != null && job.can() && (job.does() == Does.LOOSEN || job.does() == Does.TIGHTEN)) {
            int turns = job.car().service().drain();
            if (turning == null) {
                turning = job.does();
            }
            turned |= turning == Does.LOOSEN ? turns <= 0 : turns >= Service.TIGHT;
            job = turned ? null : new Job(job.car(), job.place(), turning, null, false);
        }
        if (job == null || !job.can()) {
            place = null;
            return;
        }
        if (car != job.car().getId() || place == null || !place.is(job.place().what(), job.place().index())) {
            car = job.car().getId();
            place = job.place();
            on = 0;
        }
        on++;
        int takes = job.does().ticks(job.car());
        if (player instanceof ServerPlayer worker) {
            if (on < takes) {
                ServiceWork.work(job, on);
            } else if (on == takes) {
                ServiceWork.finish(worker, job, held);
                on = job.does() == Does.PROBE ? takes : 0;
            }
        } else if (on >= takes) {
            if (job.does() == Does.PROBE) {
                TESTED.computeIfAbsent(job.car(), key -> new HashMap<>()).put(job.place(), now);
            } else {
                on = 0; // (and what the server's made of it is on its way)
            }
        }
    }

    static void stop(Player player) {
        ServiceHands work = all(player).get(player);
        if (work != null) {
            work.job = null;
            work.place = null;
            work.turning = null;
        }
    }

    /** Whether {@code place} of {@code car} has been tested lately by whoever's at this client. */
    public static boolean isTested(CustomCar car, Place place) {
        Map<Place, Long> on = TESTED.get(car);
        return on != null && on.entrySet().stream().anyMatch(at -> at.getKey().is(place.what(), place.index()) && car.level().getGameTime() - at.getValue() < REMEMBERS);
    }

    /** For pictures. */
    public static void showTested(CustomCar car, Place place) {
        TESTED.computeIfAbsent(car, key -> new HashMap<>()).put(place, car.level().getGameTime());
    }
}
