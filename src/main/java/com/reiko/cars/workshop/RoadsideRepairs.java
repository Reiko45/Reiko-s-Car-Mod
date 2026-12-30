package com.reiko.cars.workshop;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.repair.RepairJobs;
import com.reiko.cars.repair.RepairShop;
import com.reiko.cars.repair.Repairable;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Repairs by the side of the road, with the welder on a truck: the same as at a Repair Bench, out of what's in its lockers and drawers.
 * Whoever owns the truck does it for nothing, and anyone else pays them.
 */
public final class RoadsideRepairs implements RepairShop {
    private final CustomCar truck;
    @Nullable
    private long[] prices;
    private long earned;
    private int repairs;

    RoadsideRepairs(CustomCar truck) {
        this.truck = truck;
    }

    /** What's on its hook, then whatever else there is, and itself only if there's nothing else. */
    @Override
    public int turnOf(Repairable vehicle) {
        return vehicle == truck ? 1 : vehicle == truck.workshop().crane.car() ? -1 : 0;
    }

    @Override
    public Level shopLevel() {
        return truck.level();
    }

    @Override
    public Vec3 middle() {
        return truck.position().add(0.0, 1.0, 0.0);
    }

    @Override
    public double reach() {
        return Workshop.reach();
    }

    @Override
    public boolean isInReach(Player player) {
        return !truck.isRemoved() && truck.workshop().welds() && truck.isInReach(player);
    }

    @Override
    @Nullable
    public IItemHandler shelves() {
        return null;
    }

    @Override
    public int count(Part part) {
        int count = 0;
        for (int slot = 0; slot < truck.storageRows() * 9; slot++) {
            ItemStack stack = truck.bed().getItem(slot);
            count += RepairJobs.partFor(stack) == part ? stack.getCount() : 0;
        }
        return count;
    }

    @Override
    public int take(Part part, int count) {
        int taken = 0;
        for (int slot = 0; slot < truck.storageRows() * 9 && taken < count; slot++) {
            if (RepairJobs.partFor(truck.bed().getItem(slot)) == part) {
                taken += truck.bed().removeItem(slot, count - taken).getCount();
            }
        }
        return taken;
    }

    @Override
    public long price(Part part) {
        return prices()[part.ordinal()];
    }

    @Override
    public long[] prices() {
        if (prices == null) {
            prices = new long[Part.values().length];
            Arrays.fill(prices, Math.round(CarsConfig.get(CarsConfig.DEFAULT_PART_PRICE) * 100.0));
        }
        return prices.clone();
    }

    @Override
    public void setPrice(Part part, long cents) {
        prices();
        prices[part.ordinal()] = Math.max(0, cents);
    }

    @Override
    @Nullable
    public UUID owner() {
        return truck.owner();
    }

    @Override
    public String ownerName() {
        return truck.owner() == null ? "" : truck.ownerName();
    }

    @Override
    public long earned() {
        return earned;
    }

    @Override
    public int repairs() {
        return repairs;
    }

    @Override
    public void recordJob(long total) {
        earned += total;
        repairs++;
    }

    /** Sparks, and a little of the truck's own fuel. */
    @Override
    public void worked(Repairable vehicle) {
        truck.workshop().burn(Workshop.WELD);
        Vec3 at = vehicle.entity().position().add(0.0, vehicle.entity().getBbHeight() * 0.5, 0.0);
        truck.workshop().spark(at, 24);
        Vec3 from = truck.partPosition(PartSlot.SHOP_POWER);
        truck.level().playSound(null, from.x, from.y, from.z, ModSounds.SHOP_WELD.get(), SoundSource.NEUTRAL, 0.8F, 1.0F);
        if (truck.owner() != null && truck.level().getServer() != null && truck.level().getServer().getPlayerList().getPlayer(truck.owner()) instanceof ServerPlayer owner && vehicle != truck) {
            CarAdvancements.award(owner, "roadside_repair");
        }
    }

    void save(CompoundTag tag) {
        if (prices != null) {
            tag.putLongArray("Prices", prices);
        }
        if (repairs > 0) {
            tag.putLong("Earned", earned);
            tag.putInt("Repairs", repairs);
        }
    }

    void load(CompoundTag tag) {
        long[] saved = tag.getLongArray("Prices");
        prices = saved.length == Part.values().length ? saved : null;
        earned = tag.getLong("Earned");
        repairs = tag.getInt("Repairs");
    }
}
