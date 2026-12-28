package com.reiko.cars.paint;

import com.reiko.cars.config.CarsConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** What goes into so many pots of a paint: the dye nearest to its color, its second color's, and whatever makes its finish. */
public final class PaintCost {
    /** Some of anything with a tag; {@code example} is one such thing, to show. */
    public record Need(TagKey<Item> tag, ItemStack example, int count) {
        /** How many {@code player} has on them. */
        public int held(Player player) {
            Inventory inventory = player.getInventory();
            int held = 0;
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                held += inventory.getItem(i).is(tag) ? inventory.getItem(i).getCount() : 0;
            }
            return held;
        }

        public Component displayName() {
            return example.getHoverName();
        }
    }

    private PaintCost() {
    }

    public static List<Need> of(int paint, int pots) {
        List<Need> needs = new ArrayList<>();
        if (pots <= 0) {
            return needs;
        }
        DyeColor first = Paint.nearest(Paint.rgb(paint));
        DyeColor second = Paint.second(paint);
        needs.add(dye(first, first == second ? pots * 2 : pots));
        if (second != null && second != first) {
            needs.add(dye(second, pots));
        }
        PaintFinish finish = Paint.finish(paint);
        if (finish.amount > 0) {
            ItemStack example = BuiltInRegistries.ITEM.getTag(finish.ingredient).flatMap(items -> items.stream().findFirst()).map(ItemStack::new).orElse(ItemStack.EMPTY);
            if (!example.isEmpty()) { // (a server can empty the tag, to make it cost nothing)
                needs.add(new Need(finish.ingredient, example, pots * finish.amount));
            }
        }
        return needs;
    }

    private static Need dye(DyeColor color, int count) {
        return new Need(color.getTag(), new ItemStack(DyeItem.byColor(color)), count);
    }

    /** Whether paint costs {@code player} nothing. */
    public static boolean isFree(Player player) {
        return player.hasInfiniteMaterials() || !CarsConfig.get(CarsConfig.PAINT_COSTS);
    }

    public static boolean canPay(Player player, List<Need> needs) {
        return isFree(player) || needs.stream().allMatch(need -> need.held(player) >= need.count);
    }

    /** Takes {@code needs} out of {@code player}'s inventory, the smallest stacks first, if it's all there. */
    public static boolean pay(Player player, List<Need> needs) {
        if (!canPay(player, needs)) {
            return false;
        }
        if (isFree(player)) {
            return true;
        }
        Inventory inventory = player.getInventory();
        for (Need need : needs) {
            int left = need.count;
            List<ItemStack> stacks = new ArrayList<>();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                if (inventory.getItem(i).is(need.tag)) {
                    stacks.add(inventory.getItem(i));
                }
            }
            stacks.sort(Comparator.comparingInt(ItemStack::getCount));
            for (ItemStack stack : stacks) {
                int taken = Math.min(left, stack.getCount());
                stack.shrink(taken);
                left -= taken;
            }
        }
        inventory.setChanged();
        return true;
    }

    /** Every color there's a dye for, in the order they're shown: grays, then round the color wheel. */
    public static final List<DyeColor> DYES = Arrays.asList(DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK, DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE,
            DyeColor.YELLOW, DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK);
}
