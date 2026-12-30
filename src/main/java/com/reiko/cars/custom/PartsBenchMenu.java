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
    /** For the bench on the back of a truck, what's in that: it's as good as what they're carrying. */
    private final net.minecraft.world.Container drawers;
    @org.jetbrains.annotations.Nullable
    private final CustomCar truck;
    private final Inventory inventory;
    private final List<RecipeHolder<PartRecipe>> recipes;

    /** The client's copy. */
    public PartsBenchMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public PartsBenchMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        this(ModMenus.PARTS_BENCH.get(), id, inventory, access, new net.minecraft.world.SimpleContainer(0), 0, null);
    }

    /** The client's copy of one on a truck. */
    public PartsBenchMenu(int id, Inventory inventory, net.minecraft.network.RegistryFriendlyByteBuf buf) {
        this(ModMenus.TRUCK_BENCH.get(), id, inventory, ContainerLevelAccess.NULL, new net.minecraft.world.SimpleContainer(BuildStats.MOST_ROWS * 9), buf.readVarInt(), null);
    }

    /** At the bench on the back of {@code truck}, with what's in its drawers. */
    public PartsBenchMenu(int id, Inventory inventory, CustomCar truck) {
        this(ModMenus.TRUCK_BENCH.get(), id, inventory, ContainerLevelAccess.create(truck.level(), truck.blockPosition()), truck.bed(), truck.storageRows(), truck);
    }

    public static void open(net.minecraft.server.level.ServerPlayer player, CustomCar truck) {
        player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) -> new PartsBenchMenu(id, inventory, truck),
                net.minecraft.network.chat.Component.translatable("container.reikocars.truck_bench")), buf -> buf.writeVarInt(truck.storageRows()));
    }

    private PartsBenchMenu(net.minecraft.world.inventory.MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access, net.minecraft.world.Container drawers, int rows,
            @org.jetbrains.annotations.Nullable CustomCar truck) {
        super(type, id);
        this.access = access;
        this.drawers = drawers;
        this.truck = truck;
        this.inventory = inventory;
        this.recipes = PartRecipe.sorted(inventory.player.level().getRecipeManager());
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            addSlot(new Slot(inventory, slot, -10_000, -10_000));
        }
        for (int slot = 0; slot < rows * 9; slot++) {
            addSlot(new Slot(drawers, slot, -10_000, -10_000));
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

    /** All there is to make things out of: what the player's carrying, and on a truck, what's in its drawers. */
    private List<ItemStack> materials() {
        return slots.stream().map(Slot::getItem).toList();
    }

    /** Whether the player has what it takes for {@code times} of them. */
    public boolean canMake(PartRecipe recipe, Grade grade, int times) {
        return inventory.player.hasInfiniteMaterials() || PartRecipe.use(materials(), recipe.materials(grade), times, false);
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(net.neoforged.neoforge.common.crafting.SizedIngredient material) {
        return materials().stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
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
            PartRecipe.use(materials(), recipe.materials(grade), times, true);
            inventory.setChanged();
            drawers.setChanged();
        }
        for (int i = 0; i < times; i++) {
            ItemStack made = recipe.result(grade);
            if (blank) {
                made = Blank.stack(CustomPartItem.of(made), grade);
            }
            made.onCraftedBy(player.level(), player, made.getCount());
            player.getInventory().placeItemBackInInventory(made);
        }
        if (truck != null && player instanceof net.minecraft.server.level.ServerPlayer maker) {
            com.reiko.cars.advancement.CarAdvancements.award(maker, "roadside_bench");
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
        return truck != null ? !truck.isRemoved() && truck.workshop().isBenchDown() && truck.isInReach(player) : stillValid(access, player, ModBlocks.PARTS_BENCH.get());
    }
}
