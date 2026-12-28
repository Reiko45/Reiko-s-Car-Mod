package com.reiko.cars.paint;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.network.PaintBoothPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * The Paint Booth screen's server side: which car's in the booth and how things stand with it, kept live through data slots. The paint
 * being mixed is the screen's own until something's pressed, which comes by {@link PaintBoothPayload}.
 */
public final class PaintBoothMenu extends AbstractContainerMenu {
    private static final int STATUS = 0;
    private static final int CAR_LOW = 1;
    private static final int CAR_HIGH = 2;
    private static final int PROGRESS = 3;

    @Nullable
    private final PaintBoothBlockEntity booth; // null on the client
    @Nullable
    private final ServerPlayer viewer;
    private final BlockPos pos;
    private final int mixed;
    private final ContainerData data;

    public PaintBoothMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, null, null, buf.readBlockPos(), buf.readInt());
    }

    private PaintBoothMenu(int containerId, @Nullable PaintBoothBlockEntity booth, @Nullable ServerPlayer viewer, BlockPos pos, int mixed) {
        super(ModMenus.PAINT_BOOTH.get(), containerId);
        this.booth = booth;
        this.viewer = viewer;
        this.pos = pos;
        this.mixed = Paint.tidy(mixed);
        this.data = new SimpleContainerData(4);
        data.set(STATUS, PaintBoothBlockEntity.Status.NO_CAR.ordinal());
        data.set(CAR_LOW, -1);
        data.set(CAR_HIGH, -1);
        addDataSlots(data);
        refresh();
    }

    public static void open(ServerPlayer player, PaintBoothBlockEntity booth) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, booth), Component.translatable("container.reikocars.paint_booth")), buf -> {
            buf.writeBlockPos(booth.getBlockPos());
            buf.writeInt(booth.mixed());
        });
    }

    public static PaintBoothMenu create(int containerId, ServerPlayer player, PaintBoothBlockEntity booth) {
        return new PaintBoothMenu(containerId, booth, player, booth.getBlockPos(), booth.mixed());
    }

    private void refresh() {
        if (booth == null || viewer == null) {
            return;
        }
        CarEntity car = booth.car();
        int id = car == null ? -1 : car.getId();
        data.set(STATUS, booth.status(viewer).ordinal());
        data.set(CAR_LOW, (short) (id & 0xFFFF)); // (a data slot only holds 16 bits)
        data.set(CAR_HIGH, (short) (id >> 16));
        data.set(PROGRESS, Math.round(booth.progress() * 1000.0F));
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    /** The paint that was mixed at this booth last. */
    public int mixed() {
        return mixed;
    }

    public PaintBoothBlockEntity.Status status() {
        int status = data.get(STATUS);
        return status < 0 || status >= PaintBoothBlockEntity.Status.ALL.length ? PaintBoothBlockEntity.Status.NO_CAR : PaintBoothBlockEntity.Status.ALL[status];
    }

    /** The entity id of the car in the booth, or -1. */
    public int carId() {
        return data.get(CAR_HIGH) << 16 | data.get(CAR_LOW) & 0xFFFF;
    }

    /** How far the spraying's got, 0 to 1. */
    public float progress() {
        return data.get(PROGRESS) / 1000.0F;
    }

    /** Does what {@code player} pressed. */
    public void act(ServerPlayer player, int action, int paint, PaintScope scope) {
        if (booth == null || player != viewer || !stillValid(player)) {
            return;
        }
        paint = Paint.tidy(paint);
        switch (action) {
            case PaintBoothPayload.SPRAY -> booth.start(player, paint, scope);
            case PaintBoothPayload.FILL -> {
                ItemStack gun = SprayGunItem.toFill(player, paint);
                if (gun != null && PaintCost.pay(player, PaintCost.of(paint, 1))) {
                    SprayGunItem.filled(gun, paint);
                    booth.setMixed(paint);
                    player.level().playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.0F);
                }
            }
            default -> {
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return booth == null || !booth.isRemoved() && stillValid(ContainerLevelAccess.create(player.level(), pos), player, ModBlocks.PAINT_BOOTH.get());
    }
}
