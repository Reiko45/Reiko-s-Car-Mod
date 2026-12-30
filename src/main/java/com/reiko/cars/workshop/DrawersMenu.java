package com.reiko.cars.workshop;

import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.workshop.Drawers.Shelf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The parts drawers on a truck: everything it carries. Its places aren't on the screen as they are: that shows what's in them by the
 * drawer it belongs in ({@link Shelf}), and passes on clicks to wherever it really is.
 */
public final class DrawersMenu extends AbstractContainerMenu {
    /** Its button: puts away whatever they're carrying that belongs in it. */
    public static final int PUT_AWAY = 0;

    public static final int LEFT = 38;
    public static final int TOP = 20;
    /** How many rows are on the screen at once. */
    public static final int SHOWN = 6;
    public static final int INVENTORY_TOP = TOP + SHOWN * 18 + 14;

    @Nullable
    private final CustomCar truck; // null on the client
    private final Container drawers;
    private final int rows;

    public DrawersMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, new SimpleContainer(BuildStats.MOST_ROWS * 9), buf.readVarInt());
    }

    public DrawersMenu(int containerId, Inventory inventory, CustomCar truck) {
        this(containerId, inventory, truck, truck.bed(), truck.storageRows());
    }

    private DrawersMenu(int containerId, Inventory inventory, @Nullable CustomCar truck, Container drawers, int rows) {
        super(ModMenus.PARTS_DRAWERS.get(), containerId);
        this.truck = truck;
        this.drawers = drawers;
        this.rows = rows;
        for (int slot = 0; slot < rows * 9; slot++) {
            addSlot(new Slot(drawers, slot, -10_000, -10_000) {
                @Override
                public boolean isActive() {
                    return false; // (the screen draws it, wherever it's sorted to)
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, LEFT + col * 18, INVENTORY_TOP + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, LEFT + col * 18, INVENTORY_TOP + 58));
        }
    }

    public static void open(ServerPlayer player, CustomCar truck) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new DrawersMenu(id, inventory, truck),
                truck.hasCustomName() ? truck.getCustomName() : Component.translatable("container.reikocars.parts_drawers")), buf -> buf.writeVarInt(truck.storageRows()));
    }

    @Nullable
    public CustomCar truck() {
        return truck;
    }

    /** How many places there are in the truck: the menu's first that many slots. */
    public int places() {
        return rows * 9;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != PUT_AWAY) {
            return false;
        }
        if (truck != null && stillValid(player)) {
            boolean any = false;
            // (What's on their belt, they've got there for a reason.)
            for (int slot = Inventory.getSelectionSize(); slot < player.getInventory().items.size(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (!stack.isEmpty() && (Shelf.of(stack) != Shelf.OTHER || Drawers.has(drawers, places(), stack))) {
                    ItemStack left = Drawers.put(drawers, places(), stack);
                    any |= left.getCount() < stack.getCount();
                    player.getInventory().setItem(slot, left);
                }
            }
            if (any) {
                truck.level().playSound(null, truck.getX(), truck.getY() + 1.0, truck.getZ(), SoundEvents.BARREL_CLOSE, SoundSource.PLAYERS, 0.7F, 1.4F);
            }
            broadcastChanges();
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (!(index < places() ? moveItemStackTo(stack, places(), slots.size(), true) : moveItemStackTo(stack, 0, places(), false))) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return truck == null || !truck.isRemoved() && truck.isInReach(player) && truck.storageRows() == rows && truck.build().has(PartSlot.PARTS_DRAWERS);
    }
}
