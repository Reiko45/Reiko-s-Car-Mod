package com.reiko.cars.custom;

import com.reiko.cars.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** A rusty part and a Wire Brush in a crafting grid: the part, clean. The brush stays, worn as much as it would be on a car. */
public final class BrushingRecipe extends CustomRecipe {
    public BrushingRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !rusty(input).isEmpty();
    }

    /** The rusty part, if that and a brush are all there is; or nothing. */
    private static ItemStack rusty(CraftingInput input) {
        ItemStack part = ItemStack.EMPTY;
        boolean brush = false;
        for (ItemStack stack : input.items()) {
            if (stack.getItem() instanceof WireBrushItem && !brush) {
                brush = true;
            } else if (CustomPartItem.of(stack) != null && CustomPartItem.rust(stack) > Rust.CLEAN && part.isEmpty()) {
                part = stack;
            } else if (!stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return brush ? part : ItemStack.EMPTY;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack part = rusty(input);
        return part.isEmpty() ? ItemStack.EMPTY : CustomPartItem.withRust(part.copyWithCount(1), Rust.CLEAN);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        int strokes = CustomPartItem.rust(rusty(input)) * Rust.STROKES;
        for (int i = 0; i < left.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof WireBrushItem && stack.getDamageValue() + strokes < stack.getMaxDamage()) {
                ItemStack brush = stack.copyWithCount(1);
                brush.setDamageValue(stack.getDamageValue() + strokes);
                left.set(i, brush);
            }
        }
        return left;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BRUSHING_SERIALIZER.get();
    }
}
