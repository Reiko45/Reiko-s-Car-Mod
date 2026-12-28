package com.reiko.cars.dyno;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.network.DynoActionPayload;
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
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The dyno screen's server side: which car's on the rollers and how things stand with it, kept live through data slots; what's
 * pressed comes by {@link DynoActionPayload}. The graph itself is the {@link DynoBlockEntity}'s, which clients have.
 */
public final class DynoMenu extends AbstractContainerMenu {
    private static final int STATUS = 0;
    private static final int CAR_LOW = 1;
    private static final int CAR_HIGH = 2;

    @Nullable
    private final DynoBlockEntity dyno; // null on the client
    @Nullable
    private final ServerPlayer viewer;
    private final BlockPos pos;
    private final ContainerData data;

    public DynoMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, null, null, buf.readBlockPos());
    }

    private DynoMenu(int containerId, @Nullable DynoBlockEntity dyno, @Nullable ServerPlayer viewer, BlockPos pos) {
        super(ModMenus.DYNO.get(), containerId);
        this.dyno = dyno;
        this.viewer = viewer;
        this.pos = pos;
        this.data = new SimpleContainerData(3);
        data.set(STATUS, DynoBlockEntity.Status.NO_CAR.ordinal());
        data.set(CAR_LOW, -1);
        data.set(CAR_HIGH, -1);
        addDataSlots(data);
        refresh();
    }

    public static void open(ServerPlayer player, DynoBlockEntity dyno) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, dyno), Component.translatable("container.reikocars.dyno")),
                buf -> buf.writeBlockPos(dyno.getBlockPos()));
    }

    public static DynoMenu create(int containerId, ServerPlayer player, DynoBlockEntity dyno) {
        return new DynoMenu(containerId, dyno, player, dyno.getBlockPos());
    }

    private void refresh() {
        if (dyno == null || viewer == null) {
            return;
        }
        CustomCar car = dyno.car();
        int id = car == null ? -1 : car.getId();
        data.set(STATUS, dyno.status(viewer).ordinal());
        data.set(CAR_LOW, (short) (id & 0xFFFF)); // (a data slot only holds 16 bits)
        data.set(CAR_HIGH, (short) (id >> 16));
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public BlockPos pos() {
        return pos;
    }

    public DynoBlockEntity.Status status() {
        int status = data.get(STATUS);
        return status < 0 || status >= DynoBlockEntity.Status.ALL.length ? DynoBlockEntity.Status.NO_CAR : DynoBlockEntity.Status.ALL[status];
    }

    /** The entity id of the car on the rollers, or -1. */
    public int carId() {
        return data.get(CAR_HIGH) << 16 | data.get(CAR_LOW) & 0xFFFF;
    }

    /** Whether the viewer can adjust the car as things stand. */
    public boolean canAdjust() {
        return switch (status()) {
            case NO_ROLLERS, NO_CAR, FACTORY, NOT_YOURS, RUNNING -> false;
            default -> true;
        };
    }

    /** Does what {@code player} pressed: a run, or a {@link Dial} turned to {@code value}. */
    public void act(ServerPlayer player, int action, int value) {
        if (dyno == null || player != viewer || !stillValid(player)) {
            return;
        }
        refresh();
        if (action == DynoActionPayload.RUN) {
            if (dyno.isRunning()) {
                CustomCar car = dyno.car();
                if (car == null || car.canManage(player)) {
                    dyno.stop();
                }
            } else {
                dyno.start(player);
            }
        } else if (action >= 0 && action < Dial.ALL.size() && canAdjust()) {
            CustomCar car = dyno.car();
            if (car != null && car.canManage(player)) {
                Build set = Dial.ALL.get(action).set(car.build(), value);
                if (!set.equals(car.build())) {
                    car.setBuild(set);
                }
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return dyno == null || !dyno.isRemoved() && stillValid(ContainerLevelAccess.create(player.level(), pos), player, ModBlocks.DYNO.get());
    }
}
