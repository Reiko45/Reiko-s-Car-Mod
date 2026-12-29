package com.reiko.cars.home;

import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.economy.api.EconomyApi;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Villagers who live near where a food truck's open walk over one at a time, buy one thing each and eat it: the most filling they can get
 * for what they'd pay, which goes by how filling it is. Then they've had enough for half a day.
 */
public final class VillagerCustomers {
    /** When they last ate at one, among what's kept with them. */
    private static final String ATE = "reikocars_ate_out";
    private static final long FULL_FOR = 12000;
    private static final double FROM = 28.0;
    private static final double AT_COUNTER = 2.2;
    /** How long it is between one getting served and the next setting off, and how long one's given to get there. */
    private static final int BETWEEN = 80;
    private static final int GIVES_UP = 400;

    private final CustomCar car;
    @Nullable
    private Villager next;
    private int waited;
    private int rest = BETWEEN;

    VillagerCustomers(CustomCar car) {
        this.car = car;
    }

    void tick() {
        if (rest > 0) {
            rest--;
            return;
        }
        if (!(car.level() instanceof ServerLevel level) || car.owner() == null || !CarsConfig.get(CarsConfig.VILLAGER_CUSTOMERS)) {
            return;
        }
        if (next == null || !next.isAlive() || next.isSleeping() || next.isPassenger() || ++waited > GIVES_UP) {
            if (next != null && waited > GIVES_UP) {
                next.getPersistentData().putLong(ATE, level.getGameTime() - FULL_FOR + 1200); // (it can't get here: somebody else's turn for a while)
            }
            next = choose(level);
            waited = 0;
            rest = next == null ? BETWEEN : 0;
            return;
        }
        List<Vec3> counter = car.home().spots("customer");
        if (counter.isEmpty()) {
            return;
        }
        Vec3 at = counter.getFirst();
        double dx = next.getX() - at.x;
        double dz = next.getZ() - at.z;
        if (dx * dx + dz * dz < AT_COUNTER * AT_COUNTER && Math.abs(next.getY() - at.y) < 3.0) {
            next.getNavigation().stop();
            serve(level, next);
            next = null;
            rest = BETWEEN + car.getRandom().nextInt(BETWEEN);
        } else if (waited % 20 == 1) {
            next.getNavigation().moveTo(at.x, at.y, at.z, 0.6);
        }
    }

    /** Somebody hungry, if there's anything they'd buy. */
    @Nullable
    private Villager choose(ServerLevel level) {
        if (best() == null || level.isNight()) {
            return null;
        }
        long now = level.getGameTime();
        List<Villager> near = new ArrayList<>(level.getEntitiesOfClass(Villager.class, new AABB(car.position(), car.position()).inflate(FROM, 8.0, FROM),
                villager -> villager.isAlive() && !villager.isBaby() && !villager.isSleeping() && !villager.isPassenger() && !villager.isTrading() && !villager.isNoAi() && isHungry(villager, now)));
        near.sort(Comparator.comparingDouble(villager -> villager.distanceToSqr(car)));
        return near.isEmpty() ? null : near.get(car.getRandom().nextInt(Math.min(3, near.size())));
    }

    private static boolean isHungry(Villager villager, long now) {
        if (!villager.getPersistentData().contains(ATE)) {
            return true;
        }
        long ago = now - villager.getPersistentData().getLong(ATE);
        return ago >= FULL_FOR || ago < 0;
    }

    /** What a villager would pay for one of {@code item}, in cents. */
    public static long worth(ItemStack item) {
        FoodProperties food = item.get(DataComponents.FOOD);
        return Math.round((food == null ? 4 : Math.max(1, food.nutrition())) * CarsConfig.get(CarsConfig.VILLAGER_FOOD_BUDGET) * 100.0);
    }

    /** What there is that a villager would buy: the most filling thing that isn't dearer than it's worth. */
    @Nullable
    private Ware best() {
        return car.home().wares().stream().filter(ware -> ware.stock() > 0 && ware.price() <= worth(ware.item())).max(Comparator.comparingLong(ware -> worth(ware.item()))).orElse(null);
    }

    private void serve(ServerLevel level, Villager villager) {
        List<Ware> would = car.home().wares().stream().filter(ware -> ware.stock() > 0 && ware.price() <= worth(ware.item())).toList();
        if (would.isEmpty()) {
            return;
        }
        // (Not everybody has the same.)
        Ware ware = would.get(car.getRandom().nextInt(would.size()));
        ItemStack sold = car.home().takeOne(ware);
        if (sold.isEmpty()) {
            return;
        }
        villager.getPersistentData().putLong(ATE, level.getGameTime());
        villager.getLookControl().setLookAt(car);
        Vec3 mouth = villager.getEyePosition();
        level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, sold), mouth.x, mouth.y - 0.2, mouth.z, 10, 0.12, 0.1, 0.12, 0.04);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mouth.x, mouth.y + 0.3, mouth.z, 5, 0.3, 0.2, 0.3, 0.0);
        level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.7F, 1.0F);
        level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.7F, villager.getVoicePitch());
        if (ware.price() > 0) {
            EconomyApi.get().deposit(level.getServer(), car.owner(), ware.price(), "reikocars.villager_food");
        }
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(car.owner());
        if (owner != null) {
            owner.sendSystemMessage(Component.translatable("home.reikocars.villager_bought", villager.getDisplayName(), ware.item().getHoverName(), EconomyApi.get().format(ware.price())));
            com.reiko.cars.advancement.CarAdvancements.award(owner, "first_sale");
        }
    }

    /** For tests: whoever's next gets there at once. */
    public void hurry() {
        rest = 0;
    }
}
