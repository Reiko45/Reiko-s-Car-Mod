package com.reiko.cars.compat.jei;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.machining.Blank;
import com.reiko.cars.machining.Machine;
import com.reiko.cars.machining.Operation;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A part made by hand from its blank: each step of it, by the machine that's done on. */
final class MachiningCategory implements IRecipeCategory<CustomPart> {
    private static final int WIDTH = 176;
    private static final int ROW = 19;
    private static final int HEIGHT = 3 * ROW;
    private static final int STEPS_X = 26;
    /** What comes as a blank: junk doesn't. */
    private static final List<Grade> GRADES = Stream.of(Grade.values()).filter(grade -> grade != Grade.JUNK).toList();

    private final IGuiHelper guiHelper;
    private final IDrawable icon;

    MachiningCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.LATHE.get()));
    }

    static List<CustomPart> all() {
        return CustomParts.ALL.stream().filter(Operation::makes).toList();
    }

    @Override
    public RecipeType<CustomPart> getRecipeType() {
        return ReikoCarsJeiPlugin.MACHINING;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.reikocars.machining");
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
    public ResourceLocation getRegistryName(CustomPart part) {
        return com.reiko.cars.ReikoCars.id("machining/" + part.id());
    }

    /** Where the first step's row is, for however many there are. */
    private static int top(int steps) {
        return (HEIGHT - steps * ROW) / 2 + 2;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CustomPart part, IFocusGroup focuses) {
        var blank = builder.addSlot(RecipeIngredientRole.INPUT, 1, HEIGHT / 2 - 8).setStandardSlotBackground()
                .addItemStacks(GRADES.stream().map(grade -> Blank.stack(part, grade)).toList());
        var made = builder.addSlot(RecipeIngredientRole.OUTPUT, WIDTH - 22, HEIGHT / 2 - 8).setBackground(guiHelper.getOutputSlot(), -5, -5)
                .addItemStacks(GRADES.stream().map(grade -> new Blank(part, grade).finished()).toList());
        builder.createFocusLink(blank, made);
        List<Operation> steps = Operation.of(part);
        for (int i = 0; i < steps.size(); i++) {
            builder.addSlot(RecipeIngredientRole.CATALYST, STEPS_X, top(steps.size()) + i * ROW)
                    .addItemStack(new ItemStack((steps.get(i).machine() == Machine.LATHE ? ModItems.LATHE : ModItems.MILLING_MACHINE).get()));
        }
    }

    @Override
    public void draw(CustomPart part, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        List<Operation> steps = Operation.of(part);
        for (int i = 0; i < steps.size(); i++) {
            graphics.drawString(Minecraft.getInstance().font, steps.get(i).displayName(), STEPS_X + 20, top(steps.size()) + 5 + i * ROW, 0xFF404040, false);
        }
    }
}
