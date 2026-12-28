package com.reiko.cars.custom;

import com.reiko.cars.machining.Blank;
import com.reiko.cars.machining.Operation;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModMenus;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * The Parts Bench's menu. There's nothing to put in it: its screen lists every {@link PartRecipe}, and a button makes one (or
 * four) out of what the player's carrying.
 */
public final class PartsBenchMenu extends AbstractContainerMenu {
    /** How many the second button makes: a set of tires, rims, brakes or doors. */
    public static final int SET = 4;
    /** Added to a button's number: for {@linkplain Blank blanks} to make them from by hand, instead of the parts. */
    private static final int AS_BLANK = 1 << 20;

    private final ContainerLevelAccess access;
    private final Inventory inventory;
    private final List<RecipeHolder<PartRecipe>> recipes;

    /** The client's copy. */
    public PartsBenchMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public PartsBenchMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.PARTS_BENCH.get(), id);
        this.access = access;
        this.inventory = inventory;
        this.recipes = PartRecipe.sorted(inventory.player.level().getRecipeManager());
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            addSlot(new Slot(inventory, slot, -10_000, -10_000));
        }
    }

    public List<RecipeHolder<PartRecipe>> recipes() {
        return recipes;
    }

    /** The number of the button that makes one of recipe {@code index} to {@code grade}, or a {@code set} of them. */
    public static int button(int index, Grade grade, boolean set) {
        return index * 8 + grade.ordinal() * 2 + (set ? 1 : 0);
    }

    /** The number of the button that makes a blank for one of recipe {@code index} to {@code grade}, or a {@code set} of them. */
    public static int blankButton(int index, Grade grade, boolean set) {
        return button(index, grade, set) | AS_BLANK;
    }

    /** Whether what {@code recipe} makes can be made by hand instead: there's no making junk on purpose that way. */
    public static boolean hasBlank(PartRecipe recipe, Grade grade) {
        CustomPart part = CustomPartItem.of(recipe.result(grade));
        return part != null && grade != Grade.JUNK && Operation.makes(part);
    }

    /** Whether the player has what it takes for {@code times} of them. */
    public boolean canMake(PartRecipe recipe, Grade grade, int times) {
        return inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, recipe.materials(grade), times, false);
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(net.neoforged.neoforge.common.crafting.SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        boolean blank = id >= AS_BLANK;
        int index = Math.floorDiv(blank ? id - AS_BLANK : id, 8);
        if (index < 0 || index >= recipes.size()) {
            return false;
        }
        PartRecipe recipe = recipes.get(index).value();
        Grade grade = recipe.isGraded() ? Grade.byIndex(id >> 1 & 3) : Grade.STOCK;
        int times = (id & 1) == 0 ? 1 : SET;
        if (!canMake(recipe, grade, times) || blank && !hasBlank(recipe, grade)) {
            return false;
        }
        if (player.level().isClientSide) {
            return true;
        }
        if (!player.hasInfiniteMaterials()) {
            PartRecipe.use(inventory.items, recipe.materials(grade), times, true);
            inventory.setChanged();
        }
        for (int i = 0; i < times; i++) {
            ItemStack made = recipe.result(grade);
            if (blank) {
                made = Blank.stack(CustomPartItem.of(made), grade);
            }
            made.onCraftedBy(player.level(), player, made.getCount());
            player.getInventory().placeItemBackInInventory(made);
        }
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.1F));
        broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.PARTS_BENCH.get());
    }
}
