package com.reiko.cars.sheet;

import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.SheetWorkPayload;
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
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A Sheet Metal Bench's screen's server side. What's on it is the {@link SheetBenchBlockEntity}'s, which clients have; this adds how practiced the one at it is. */
public final class SheetBenchMenu extends AbstractContainerMenu {
    private static final Component TITLE = Component.translatable("container.reikocars.sheet_metal_bench");

    @Nullable
    private final SheetBenchBlockEntity bench; // null on the client
    @Nullable
    private final ServerPlayer viewer;
    private final BlockPos pos;
    private final String shop;
    private final Inventory inventory;
    /** The viewer's points as a machinist, in two halves: a data slot only holds 16 bits. */
    private final ContainerData points = new SimpleContainerData(2);

    public SheetBenchMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, null, buf.readBlockPos(), buf.readUtf());
    }

    private SheetBenchMenu(int containerId, Inventory inventory, @Nullable SheetBenchBlockEntity bench, @Nullable ServerPlayer viewer, BlockPos pos, String shop) {
        super(ModMenus.SHEET_BENCH.get(), containerId);
        this.bench = bench;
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

    public static void open(ServerPlayer player, SheetBenchBlockEntity bench) {
        String shop = Machinists.get(player.server).shop(player.getUUID());
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, bench), TITLE), buf -> {
            buf.writeBlockPos(bench.getBlockPos());
            buf.writeUtf(shop);
        });
    }

    public static SheetBenchMenu create(int containerId, ServerPlayer player, SheetBenchBlockEntity bench) {
        bench.arrive(player);
        return new SheetBenchMenu(containerId, player.getInventory(), bench, player, bench.getBlockPos(), "");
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

    boolean isAt(SheetBenchBlockEntity which) {
        return bench == which;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The name of the viewer's shop, as they last put it on a part. */
    public String shop() {
        return shop;
    }

    public Rank rank() {
        return Rank.of(points.get(1) << 16 | points.get(0) & 0xFFFF);
    }

    /** What the player's carrying, for finding the sheets and panels in it. */
    public Inventory inventory() {
        return inventory;
    }

    /** Does what {@code player} did at the screen. */
    public void act(ServerPlayer player, SheetWorkPayload action) {
        if (bench == null || player != viewer || !stillValid(player)) {
            return;
        }
        int value = action.value();
        switch (action.action()) {
            case SheetWorkPayload.START -> {
                if (value >= 0 && (value & 7) < Panel.values().length && (value >> 3 & 7) < SheetMetal.ALL.size()) {
                    bench.start(player, Panel.values()[value & 7], SheetMetal.ALL.get(value >> 3 & 7), value >> 6);
                }
            }
            case SheetWorkPayload.PUT_ON -> {
                if (value >= 0 && value < inventory.items.size() && SheetBenchBlockEntity.isPanel(inventory.items.get(value)) && bench.work().isEmpty()) {
                    bench.put(SheetBenchBlockEntity.offTheTop(inventory.items.get(value)));
                }
            }
            case SheetWorkPayload.WORK -> bench.work(player, action.stroke());
            case SheetWorkPayload.PLANISH -> bench.planish(player, value);
            case SheetWorkPayload.REMOVE -> {
                if (value >= 0) {
                    bench.remove(player, value);
                }
            }
            case SheetWorkPayload.FLATTEN -> bench.remove(player, -1);
            case SheetWorkPayload.SIGN -> bench.sign(player, action.text());
            case SheetWorkPayload.TAKE_OFF -> player.getInventory().placeItemBackInInventory(bench.takeAway());
            default -> {
            }
        }
        broadcastChanges();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (bench != null && player == viewer) {
            bench.leave(viewer);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return bench == null || !bench.isRemoved() && stillValid(ContainerLevelAccess.create(player.level(), pos), player, ModBlocks.SHEET_BENCH.get());
    }
}
