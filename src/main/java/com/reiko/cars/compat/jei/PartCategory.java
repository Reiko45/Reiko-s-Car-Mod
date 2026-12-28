package com.reiko.cars.compat.jei;

import com.reiko.cars.car.CarItem;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomTrailerItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/** A frame or a part made at the Parts Bench: what it takes, the part turning on its stand, and the part. */
final class PartCategory implements IRecipeCategory<PartJob> {
    private static final int WIDTH = 164;
    private static final int HEIGHT = 56;
    private static final int COLUMNS = 3;
    private static final int PREVIEW_LEFT = 60;
    private static final int PREVIEW_RIGHT = 108;

    private final IGuiHelper guiHelper;
    private final IDrawable icon;
    private final IDrawableStatic arrow;

    PartCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.PARTS_BENCH.get()));
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public RecipeType<PartJob> getRecipeType() {
        return ReikoCarsJeiPlugin.PARTS;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("container.reikocars.parts_bench");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Nullable
    @Override
    public ResourceLocation getRegistryName(PartJob job) {
        return job.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, PartJob job, IFocusGroup focuses) {
        List<SizedIngredient> materials = job.holder().value().materials(job.grade());
        for (int i = 0; i < materials.size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 1 + i % COLUMNS * 18, 1 + i / COLUMNS * 18)
                    .setStandardSlotBackground()
                    .addItemStacks(List.of(materials.get(i).getItems()));
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, WIDTH - 22, HEIGHT / 2 - 8)
                .setBackground(guiHelper.getOutputSlot(), -5, -5)
                .addItemStack(job.holder().value().result(job.grade()));
    }

    @Override
    public void draw(PartJob job, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.fill(PREVIEW_LEFT - 1, 0, PREVIEW_RIGHT + 1, HEIGHT, 0xFF373737);
        graphics.fillGradient(PREVIEW_LEFT, 1, PREVIEW_RIGHT, HEIGHT - 1, 0xFF34465A, 0xFF161D26);
        arrow.draw(graphics, PREVIEW_RIGHT + 5, HEIGHT / 2 - 8);
        float yaw = 215.0F + (Util.getMillis() % 12_000L) / 12_000.0F * 360.0F;
        ItemStack stack = job.holder().value().result(job.grade());
        CustomPart part = CustomPartItem.of(stack);
        float cx = (PREVIEW_LEFT + PREVIEW_RIGHT) / 2.0F;
        if (part != null) {
            PartPreview.draw(graphics, part, cx, HEIGHT / 2.0F, PREVIEW_RIGHT - PREVIEW_LEFT - 2, HEIGHT - 8, yaw);
        } else if (stack.getItem() instanceof CarItem car && car.carType().isCustom()) {
            PartPreview.draw(graphics, car.carType(), Build.EMPTY, Fitted.PRIMER, Livery.PLAIN, cx, HEIGHT / 2.0F, PREVIEW_RIGHT - PREVIEW_LEFT - 2, yaw);
        } else if (stack.getItem() instanceof CustomTrailerItem trailer) {
            PartPreview.draw(graphics, trailer.trailerType(), Build.EMPTY, Fitted.PRIMER, cx, HEIGHT / 2.0F, PREVIEW_RIGHT - PREVIEW_LEFT - 2, yaw);
        }
    }
}
