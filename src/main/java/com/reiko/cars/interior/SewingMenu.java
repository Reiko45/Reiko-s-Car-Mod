package com.reiko.cars.interior;

import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModMenus;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * The Sewing Machine's menu. There's nothing to put in it: what's sewn is made up on its screen, comes by
 * {@link com.reiko.cars.network.SewPayload}, and is made out of what the player's carrying.
 */
public final class SewingMenu extends AbstractContainerMenu {
    /** How many the second button makes: enough for most of a car. */
    public static final int MANY = 8;

    private final ContainerLevelAccess access;
    private final Inventory inventory;

    /** The client's copy. */
    public SewingMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public SewingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.SEWING_MACHINE.get(), id);
        this.access = access;
        this.inventory = inventory;
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            addSlot(new Slot(inventory, slot, -10_000, -10_000));
        }
    }

    /** Whether the player has what {@code rolls} of {@code fabric} take. */
    public boolean canSew(Fabric fabric, int rolls) {
        return inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, fabric.materials(), rolls, false);
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** Sews {@code rolls} (1, or {@link #MANY}) of {@code cover} for whoever has this open. On the server. */
    public boolean sew(Upholstery cover, int rolls) {
        Player player = inventory.player;
        if (rolls != 1 && rolls != MANY || !stillValid(player) || !canSew(cover.fabric(), rolls)) {
            return false;
        }
        if (!player.hasInfiniteMaterials()) {
            PartRecipe.use(inventory.items, cover.fabric().materials(), rolls, true);
            inventory.setChanged();
        }
        ItemStack made = UpholsteryItem.roll(cover, rolls);
        made.onCraftedBy(player.level(), player, rolls);
        inventory.placeItemBackInInventory(made);
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.BLOCKS, 0.9F, 1.1F));
        broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SEWING_MACHINE.get());
    }
}
