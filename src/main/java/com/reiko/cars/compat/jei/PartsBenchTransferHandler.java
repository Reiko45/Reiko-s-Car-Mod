package com.reiko.cars.compat.jei;

import com.reiko.cars.client.custom.PartsBenchScreen;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.cars.registry.ModMenus;
import java.util.Optional;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

/** JEI's "+" button at the Parts Bench: picks the part, at its grade, on the bench's own screen. */
final class PartsBenchTransferHandler implements IRecipeTransferHandler<PartsBenchMenu, PartJob> {
    @Override
    public Class<? extends PartsBenchMenu> getContainerClass() {
        return PartsBenchMenu.class;
    }

    @Override
    public Optional<MenuType<PartsBenchMenu>> getMenuType() {
        return Optional.of(ModMenus.PARTS_BENCH.get());
    }

    @Override
    public RecipeType<PartJob> getRecipeType() {
        return ReikoCarsJeiPlugin.PARTS;
    }

    @Nullable
    @Override
    public IRecipeTransferError transferRecipe(PartsBenchMenu menu, PartJob job, IRecipeSlotsView slots, Player player, boolean maxTransfer, boolean doTransfer) {
        if (doTransfer) {
            PartsBenchScreen.choose(job.holder().id(), job.holder().value().group(), job.grade());
        }
        return null;
    }
}
