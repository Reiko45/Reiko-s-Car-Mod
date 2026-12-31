package com.reiko.cars.chassis;

import com.reiko.cars.network.FrameWorkPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A Frame Table's screen's server side. The drawing's done on the client: the table's told how it is whenever it changes. */
public final class FrameTableMenu extends AbstractContainerMenu {
    private static final Component TITLE = Component.translatable("container.reikocars.frame_table");

    @Nullable
    private final FrameTableBlockEntity table; // null on the client
    @Nullable
    private final ServerPlayer viewer;
    private final BlockPos pos;
    private final Inventory inventory;
    /** What was on it when the screen was opened: if there's a trailer, that's what's being drawn. */
    private final FrameDesign design;
    @Nullable
    private final TrailerDesign trailer;
    /** On the client, what was being drawn of the other sort before the screen was changed over to a trailer, or from one. */
    @Nullable
    public FrameDesign lastFrame;
    @Nullable
    public TrailerDesign lastTrailer;

    public FrameTableMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, null, buf.readBlockPos(), FrameDesign.STREAM_CODEC.decode(buf), buf.readBoolean() ? TrailerDesign.STREAM_CODEC.decode(buf) : null);
    }

    private FrameTableMenu(int containerId, Inventory inventory, @Nullable FrameTableBlockEntity table, @Nullable ServerPlayer viewer, BlockPos pos, FrameDesign design,
            @Nullable TrailerDesign trailer) {
        super(ModMenus.FRAME_TABLE.get(), containerId);
        this.table = table;
        this.viewer = viewer;
        this.pos = pos;
        this.inventory = inventory;
        this.design = design;
        this.trailer = trailer;
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            addSlot(new Slot(inventory, slot, -10_000, -10_000));
        }
    }

    public static void open(ServerPlayer player, FrameTableBlockEntity table) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, table), TITLE), buf -> {
            buf.writeBlockPos(table.getBlockPos());
            FrameDesign.STREAM_CODEC.encode(buf, table.design());
            buf.writeBoolean(table.trailer() != null);
            if (table.trailer() != null) {
                TrailerDesign.STREAM_CODEC.encode(buf, table.trailer());
            }
        });
    }

    public static FrameTableMenu create(int containerId, ServerPlayer player, FrameTableBlockEntity table) {
        table.arrive(player);
        return new FrameTableMenu(containerId, player.getInventory(), table, player, table.getBlockPos(), table.design(), table.trailer());
    }

    boolean isAt(FrameTableBlockEntity which) {
        return table == which;
    }

    public BlockPos pos() {
        return pos;
    }

    public FrameDesign design() {
        return design;
    }

    /** The trailer that's drawn up on it, or null if it's a car or a motorcycle. */
    @Nullable
    public TrailerDesign trailer() {
        return trailer;
    }

    /** How many tubes of {@code metal} the player has on them. */
    public int carried(FrameDesign.Metal metal) {
        return inventory.countItem(FrameTableBlockEntity.tube(metal));
    }

    /** Does what {@code player} did at the screen. */
    public void act(ServerPlayer player, FrameWorkPayload action) {
        if (table == null || player != viewer || !stillValid(player)) {
            return;
        }
        if (action.trailer() != null) {
            table.set(action.trailer());
        } else {
            table.set(action.design());
        }
        if (action.cut()) {
            table.cut(player);
            broadcastChanges();
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (table != null && player == viewer) {
            table.leave(viewer);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return table == null || !table.isRemoved() && stillValid(ContainerLevelAccess.create(player.level(), pos), player, ModBlocks.FRAME_TABLE.get());
    }
}
