package com.reiko.cars.setup;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.network.AlignmentPayload;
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

/** The Alignment Rack's screen, on the server: which car's on it, kept live through data slots. What's set comes by {@link AlignmentPayload}, and goes straight on the car. */
public final class AlignmentMenu extends AbstractContainerMenu {
    private static final int STATUS = 0;
    private static final int CAR_LOW = 1;
    private static final int CAR_HIGH = 2;

    @Nullable
    private final ServerPlayer viewer; // null on the client
    private final BlockPos pos;
    private final ContainerData data;

    public AlignmentMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, (ServerPlayer) null, buf.readBlockPos());
    }

    public AlignmentMenu(int containerId, @Nullable ServerPlayer viewer, BlockPos pos) {
        super(ModMenus.ALIGNMENT_RACK.get(), containerId);
        this.viewer = viewer;
        this.pos = pos;
        this.data = new SimpleContainerData(3);
        data.set(STATUS, Rack.Status.NO_CAR.ordinal());
        data.set(CAR_LOW, -1);
        data.set(CAR_HIGH, -1);
        addDataSlots(data);
        refresh();
    }

    public static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new AlignmentMenu(id, player, pos), Component.translatable("container.reikocars.alignment_rack")), buf -> buf.writeBlockPos(pos));
    }

    private void refresh() {
        if (viewer == null) {
            return;
        }
        CarEntity car = Rack.car(viewer.level(), pos);
        int id = car == null ? -1 : car.getId();
        data.set(STATUS, Rack.status(viewer.level(), pos, viewer).ordinal());
        data.set(CAR_LOW, (short) (id & 0xFFFF)); // (a data slot only holds 16 bits)
        data.set(CAR_HIGH, (short) (id >> 16));
    }

    @Override
    public void broadcastChanges() {
        if (viewer != null && viewer.tickCount % 5 == 0) {
            refresh();
        }
        super.broadcastChanges();
    }

    public Rack.Status status() {
        int status = data.get(STATUS);
        return status < 0 || status >= Rack.Status.ALL.length ? Rack.Status.NO_CAR : Rack.Status.ALL[status];
    }

    /** The entity id of the car that's on it, or -1. */
    public int carId() {
        return data.get(CAR_HIGH) << 16 | data.get(CAR_LOW) & 0xFFFF;
    }

    /** Does what {@code player} asked for: see {@link AlignmentPayload}. */
    public void act(ServerPlayer player, int action, int value) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        refresh();
        CarEntity car = Rack.car(player.level(), pos);
        Workpiece work = car == null || status() != Rack.Status.READY ? null : Knocks.work(car);
        if (work == null || action < 0) {
            return;
        }
        Build before = work.build();
        Build after = before;
        if (action == AlignmentPayload.FACTORY || action == AlignmentPayload.STRAIGHTEN) {
            after = Rack.reset(work, action == AlignmentPayload.STRAIGHTEN);
        } else if (action >= AlignmentPayload.KNOB && action - AlignmentPayload.KNOB < Knob.ALL.size()) {
            after = Knob.ALL.get(action - AlignmentPayload.KNOB).set(before, value);
        } else if (action < AlignmentPayload.KNOB && action % AlignmentPayload.REAR < Alignment.What.ALL.length) {
            after = Rack.set(work, (action & AlignmentPayload.REAR) == 0, Alignment.What.ALL[action % AlignmentPayload.REAR], value, (action & AlignmentPayload.BOTH) != 0);
        }
        if (after.equals(before)) {
            return;
        }
        work.setBuild(after);
        player.level().playSound(null, car.getX(), car.getY() + 0.3, car.getZ(), SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 0.7F, 0.7F + player.getRandom().nextFloat() * 0.15F);
        proud(player, work);
        broadcastChanges();
    }

    private static void proud(ServerPlayer player, Workpiece work) {
        CarAdvancements.award(player, "lined_up");
        Handling handling = Rack.handling(work);
        if (handling.front.built && handling.back.built && handling.cornering >= 1.05) {
            CarAdvancements.award(player, "on_rails");
        }
        if (Math.min(Math.min(-handling.front.camber[0], -handling.front.camber[1]), Math.min(-handling.back.camber[0], -handling.back.camber[1])) >= 10.0) {
            CarAdvancements.award(player, "stanced");
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return viewer == null || stillValid(ContainerLevelAccess.create(viewer.level(), pos), player, ModBlocks.ALIGNMENT_RACK.get());
    }
}
