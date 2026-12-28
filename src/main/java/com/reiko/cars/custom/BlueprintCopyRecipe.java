package com.reiko.cars.custom;

import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Copies a drawn {@link BlueprintItem blueprint} onto each blank one it's crafted with, and gives it back. */
public final class BlueprintCopyRecipe extends CustomRecipe {
    public BlueprintCopyRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** The one to copy, with as many as there are blanks; or nothing if that's not what's in the grid. */
    private static ItemStack copies(CraftingInput input) {
        ItemStack drawn = ItemStack.EMPTY;
        int blanks = 0;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (!stack.is(ModItems.BLUEPRINT.get())) {
                return ItemStack.EMPTY;
            }
            if (BlueprintItem.of(stack) == null) {
                blanks++;
            } else if (drawn.isEmpty()) {
                drawn = stack;
            } else {
                return ItemStack.EMPTY;
            }
        }
        return drawn.isEmpty() ? ItemStack.EMPTY : drawn.copyWithCount(blanks);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !copies(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return copies(input);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < left.size(); i++) {
            if (BlueprintItem.of(input.getItem(i)) != null) {
                left.set(i, input.getItem(i).copyWithCount(1));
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
        return ModRecipes.BLUEPRINT_COPYING_SERIALIZER.get();
    }
}
