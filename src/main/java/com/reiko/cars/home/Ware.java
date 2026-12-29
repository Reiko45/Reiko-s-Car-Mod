package com.reiko.cars.home;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** Something on a food truck's menu: one of it, what it costs in cents, before tax, and how many there are left in the cupboards. */
public record Ware(ItemStack item, long price, int stock) {
    boolean is(ItemStack stack) {
        return ItemStack.isSameItemSameComponents(item, stack);
    }

    Ware withStock(int stock) {
        return stock == this.stock ? this : new Ware(item, price, stock);
    }

    static CompoundTag save(List<Ware> wares, HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (wares.isEmpty()) {
            return tag;
        }
        ListTag list = new ListTag();
        for (Ware ware : wares) {
            CompoundTag entry = new CompoundTag();
            entry.put("Item", ware.item.save(registries));
            entry.putLong("Price", ware.price);
            entry.putInt("Stock", ware.stock);
            list.add(entry);
        }
        tag.put("Wares", list);
        return tag;
    }

    /** (What's gone from the game since isn't for sale any more.) */
    static List<Ware> load(CompoundTag tag, HolderLookup.Provider registries) {
        List<Ware> out = new ArrayList<>();
        for (Tag each : tag.getList("Wares", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) each;
            ItemStack.parse(registries, entry.getCompound("Item")).filter(item -> !item.isEmpty())
                    .ifPresent(item -> out.add(new Ware(item.copyWithCount(1), entry.getLong("Price"), entry.getInt("Stock"))));
        }
        return out;
    }
}
