package com.reiko.cars.repair;

import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The working part of a Repair Bench: its owner, the parts it has in stock for customers' repairs, the price of
 * each kind of part, and what it has earned. The stock only takes repair parts (Motor Oil, Engine Parts, Tires,
 * Brake Pads and Body Panels); hoppers and pipes can put them in, but nothing takes them out but repairs and the
 * owner.
 */
public final class RepairBenchBlockEntity extends BlockEntity implements RepairShop {
    public static final int STOCK_SLOTS = 18;

    private final ItemStackHandler stock = new ItemStackHandler(STOCK_SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return RepairJobs.partFor(stack) != null;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler pipeInput = new InsertOnly(stock);
    @Nullable
    private UUID owner;
    private String ownerName = "";
    /** Cents per part, by {@link Part}. */
    private final long[] prices = new long[Part.values().length];
    private long earned;
    private int repairs;

    public RepairBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REPAIR_BENCH.get(), pos, state);
        java.util.Arrays.fill(prices, Math.round(CarsConfig.get(CarsConfig.DEFAULT_PART_PRICE) * 100.0));
    }

    @Override
    @Nullable
    public net.minecraft.world.level.Level shopLevel() {
        return level;
    }

    @Override
    public net.minecraft.world.phys.Vec3 middle() {
        return worldPosition.getCenter();
    }

    @Override
    public double reach() {
        return CarsConfig.get(CarsConfig.BENCH_REACH);
    }

    @Override
    public boolean isInReach(Player player) {
        return !isRemoved() && net.minecraft.world.Container.stillValidBlockEntity(this, player, 8.0F);
    }

    @Override
    public IItemHandler shelves() {
        return stock;
    }

    /** The whole stock, for the owner's slots. */
    public ItemStackHandler stock() {
        return stock;
    }

    /** The stock as hoppers and pipes see it: parts in only. */
    public IItemHandler pipeInput() {
        return pipeInput;
    }

    /** How many of {@code part}'s items are in stock. */
    @Override
    public int count(Part part) {
        int count = 0;
        for (int slot = 0; slot < stock.getSlots(); slot++) {
            ItemStack stack = stock.getStackInSlot(slot);
            if (RepairJobs.partFor(stack) == part) {
                count += stack.getCount();
            }
        }
        return count;
    }

    /** Takes up to {@code count} of {@code part}'s items from stock and returns how many it took. */
    @Override
    public int take(Part part, int count) {
        int taken = 0;
        for (int slot = 0; slot < stock.getSlots() && taken < count; slot++) {
            if (RepairJobs.partFor(stock.getStackInSlot(slot)) == part) {
                taken += stock.extractItem(slot, count - taken, false).getCount();
            }
        }
        return taken;
    }

    @Override
    public long price(Part part) {
        return prices[part.ordinal()];
    }

    @Override
    public long[] prices() {
        return prices.clone();
    }

    @Override
    public void setPrice(Part part, long cents) {
        prices[part.ordinal()] = Math.max(0, cents);
        setChanged();
    }

    @Override
    @Nullable
    public UUID owner() {
        return owner;
    }

    @Override
    public String ownerName() {
        return ownerName;
    }

    public void setOwner(@Nullable Player player) {
        setOwner(player == null ? null : player.getUUID(), player == null ? "" : player.getGameProfile().getName());
    }

    public void setOwner(@Nullable UUID id, String name) {
        owner = id;
        ownerName = id == null ? "" : name;
        setChanged();
    }

    @Override
    public boolean isOwner(Player player) {
        return player.getUUID().equals(owner);
    }

    /** The owner or an admin may stock the bench, set its prices and break it. Anyone may if nobody owns it. */
    @Override
    public boolean canManage(Player player) {
        return owner == null || isOwner(player) || player.hasPermissions(2);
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
        setChanged();
    }

    /** Drops everything in stock where the bench stands. */
    void dropStock() {
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < stock.getSlots(); slot++) {
            ItemStack stack = stock.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
                stock.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    // ---- saving ----

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Stock", stock.serializeNBT(registries));
        tag.putLongArray("Prices", prices);
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putString("OwnerName", ownerName);
        }
        tag.putLong("Earned", earned);
        tag.putInt("Repairs", repairs);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Stock")) {
            stock.deserializeNBT(registries, tag.getCompound("Stock"));
        }
        long[] saved = tag.getLongArray("Prices");
        for (int i = 0; i < Math.min(saved.length, prices.length); i++) {
            prices[i] = Math.max(0, saved[i]);
        }
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        earned = tag.getLong("Earned");
        repairs = tag.getInt("Repairs");
    }

    /** Lets parts in but never out. */
    private record InsertOnly(IItemHandler stock) implements IItemHandler {
        @Override
        public int getSlots() {
            return stock.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return stock.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stock.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return stock.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stock.isItemValid(slot, stack);
        }
    }
}
