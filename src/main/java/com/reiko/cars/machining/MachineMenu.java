package com.reiko.cars.machining;

import com.reiko.cars.network.MachiningPayload;
import com.reiko.cars.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's screen's server side. What's on the machine is the {@link MachineBlockEntity}'s, which clients have; this adds how
 * practiced the one at it is, and what they do comes by {@link MachiningPayload}.
 */
public final class MachineMenu extends AbstractContainerMenu {
    @Nullable
    private final MachineBlockEntity machine; // null on the client
    @Nullable
    private final ServerPlayer viewer;
    private final BlockPos pos;
    private final String shop;
    private final Inventory inventory;
    /** The viewer's points, in two halves: a data slot only holds 16 bits. */
    private final ContainerData points = new SimpleContainerData(2);

    public MachineMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, null, buf.readBlockPos(), buf.readUtf());
    }

    private MachineMenu(int containerId, Inventory inventory, @Nullable MachineBlockEntity machine, @Nullable ServerPlayer viewer, BlockPos pos, String shop) {
        super(ModMenus.MACHINE.get(), containerId);
        this.machine = machine;
        this.viewer = viewer;
        this.pos = pos;
        this.shop = shop;
        this.inventory = inventory;
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            addSlot(new Slot(inventory, slot, -10_000, -10_000));
        }
        addDataSlots(points);
        refresh();
    }

    public static void open(ServerPlayer player, MachineBlockEntity machine) {
        String shop = Machinists.get(player.server).shop(player.getUUID());
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, machine), machine.machine().displayName()), buf -> {
            buf.writeBlockPos(machine.getBlockPos());
            buf.writeUtf(shop);
        });
    }

    public static MachineMenu create(int containerId, ServerPlayer player, MachineBlockEntity machine) {
        machine.arrive(player);
        return new MachineMenu(containerId, player.getInventory(), machine, player, machine.getBlockPos(), "");
    }

    private void refresh() {
        if (viewer != null) {
            int now = Machinists.get(viewer.server).points(viewer.getUUID());
            points.set(0, (short) (now & 0xFFFF));
            points.set(1, (short) (now >> 16));
        }
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    boolean isAt(MachineBlockEntity which) {
        return machine == which;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The name of the viewer's shop, as they last put it on a part. */
    public String shop() {
        return shop;
    }

    public int points() {
        return points.get(1) << 16 | points.get(0) & 0xFFFF;
    }

    public Rank rank() {
        return Rank.of(points());
    }

    /** What the player's carrying, for finding the blanks in it. */
    public Inventory inventory() {
        return inventory;
    }

    /** Does what {@code player} did at the screen. */
    public void act(ServerPlayer player, MachiningPayload action) {
        if (machine == null || player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case MachiningPayload.FEED -> machine.feed(player);
            case MachiningPayload.CUT -> machine.cut(player, Math.max(0, action.value()));
            case MachiningPayload.DONE -> machine.done(player);
            case MachiningPayload.FOLLOW -> machine.follow(player);
            case MachiningPayload.FOLLOWED -> machine.followed(player, action.trace());
            case MachiningPayload.SIGN -> machine.finish(player, true, action.text());
            case MachiningPayload.LEAVE_PLAIN -> machine.finish(player, false, "");
            case MachiningPayload.TAKE_OFF -> {
                player.getInventory().placeItemBackInInventory(machine.takeAway());
                machine.arrive(player);
            }
            case MachiningPayload.PUT_ON -> {
                if (action.value() >= 0 && action.value() < inventory.items.size()) {
                    ItemStack stack = inventory.items.get(action.value());
                    if (Blank.of(stack) != null && machine.work().isEmpty() && machine.refusal(stack, player) == null) {
                        machine.put(stack);
                        machine.arrive(player);
                    }
                }
            }
            default -> {
            }
        }
        broadcastChanges();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (machine != null && player == viewer) {
            machine.leave(viewer);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return machine == null || !machine.isRemoved() && stillValid(ContainerLevelAccess.create(player.level(), pos), player, machine.getBlockState().getBlock());
    }
}
