package com.reiko.cars.electric;

import com.reiko.cars.car.CarEntity;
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
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A home charger's settings, and what it's doing: numbers one way and buttons the other. */
public final class HomeChargerMenu extends AbstractContainerMenu {
    /** The buttons. */
    public static final int LESS = 0;
    public static final int MORE = 1;
    public static final int NIGHTS = 2;
    public static final int GRID = 3;
    public static final int SHARED = 4;
    /** How far a click moves where it stops. */
    private static final int STEP = 5;

    private static final int STATUS = 0;
    private static final int PERCENT = 1;
    private static final int RATE = 2;
    private static final int LIMIT = 3;
    private static final int FLAGS = 4;
    private static final int STORED = 5;
    private static final int PRICE = 6;
    private static final int SPENT = 7;
    private static final int GIVEN = 9;
    private static final int SLOTS = 11;

    @Nullable
    private final HomeChargerBlockEntity charger; // null on the client
    private final BlockPos pos;
    private final boolean fast;
    private final boolean manager;
    private final ContainerData data;

    /** On the client. */
    public HomeChargerMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, null, buf.readBlockPos(), buf.readBoolean(), buf.readBoolean());
    }

    private HomeChargerMenu(int id, @Nullable HomeChargerBlockEntity charger, BlockPos pos, boolean fast, boolean manager) {
        super(ModMenus.HOME_CHARGER.get(), id);
        this.charger = charger;
        this.pos = pos;
        this.fast = fast;
        this.manager = manager;
        this.data = new SimpleContainerData(SLOTS);
        addDataSlots(data);
        refresh();
    }

    public static void open(ServerPlayer player, HomeChargerBlockEntity charger) {
        boolean manager = charger.canManage(player);
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HomeChargerMenu(id, charger, charger.getBlockPos(), charger.isFast(), manager),
                charger.ownerName().isEmpty() ? charger.getBlockState().getBlock().getName()
                        : Component.translatable("container.reikocars.home_charger_of", charger.getBlockState().getBlock().getName(), charger.ownerName())), buf -> {
            buf.writeBlockPos(charger.getBlockPos());
            buf.writeBoolean(charger.isFast());
            buf.writeBoolean(manager);
        });
    }

    private void refresh() {
        if (charger == null) {
            return;
        }
        data.set(STATUS, charger.hasCar() ? 1 + charger.status().ordinal() : 0);
        data.set(PERCENT, charger.percent());
        data.set(RATE, Math.round(charger.rate() * 10.0F));
        data.set(LIMIT, charger.limit());
        data.set(FLAGS, (charger.onlyNights() ? 1 : 0) | (charger.usesGrid() ? 2 : 0) | (charger.isShared() ? 4 : 0));
        data.set(STORED, (int) Math.min(Short.MAX_VALUE, charger.storedMj() / 10L));
        data.set(PRICE, (int) Math.min(Short.MAX_VALUE, Math.round(charger.price() * 10.0)));
        put(SPENT, charger.spent());
        put(GIVEN, Math.round(charger.given() / 1000.0));
    }

    /** (What's sent of each number is only as long as a short.) */
    private void put(int slot, long number) {
        int most = (int) Math.min(Integer.MAX_VALUE, number);
        data.set(slot, most & 0x7FFF);
        data.set(slot + 1, most >> 15 & 0x7FFF);
    }

    private long get(int slot) {
        return data.get(slot) | (long) data.get(slot + 1) << 15;
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (charger == null || !charger.canManage(player)) {
            return false;
        }
        int limit = charger.limit() + (button == LESS ? -STEP : button == MORE ? STEP : 0);
        charger.set(limit, charger.onlyNights() ^ button == NIGHTS, charger.usesGrid() ^ button == GRID, charger.isShared() ^ button == SHARED);
        return true;
    }

    public boolean isFast() {
        return fast;
    }

    /** Whether they may change how it's set. */
    public boolean isManager() {
        return manager;
    }

    /** What it's doing, or null with nothing plugged in to it. */
    @Nullable
    public HomeChargerBlockEntity.Status status() {
        int at = data.get(STATUS) - 1;
        return at < 0 ? null : HomeChargerBlockEntity.Status.values()[Math.min(at, HomeChargerBlockEntity.Status.values().length - 1)];
    }

    public int percent() {
        return data.get(PERCENT);
    }

    public double rate() {
        return data.get(RATE) / 10.0;
    }

    public int limit() {
        return data.get(LIMIT);
    }

    public boolean onlyNights() {
        return (data.get(FLAGS) & 1) != 0;
    }

    public boolean usesGrid() {
        return (data.get(FLAGS) & 2) != 0;
    }

    public boolean isShared() {
        return (data.get(FLAGS) & 4) != 0;
    }

    public long storedMj() {
        return data.get(STORED) * 10L;
    }

    /** What 1,000 MJ off the grid costs just now, in cents. */
    public double price() {
        return data.get(PRICE) / 10.0;
    }

    public long spent() {
        return get(SPENT);
    }

    /** What it's put in cars, in thousands of MJ. */
    public long given() {
        return get(GIVEN);
    }

    /** The car on the end of its cable, as this side sees it, or null. */
    @Nullable
    public CarEntity car(Player player) {
        return player.level().getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(HomeCharger.reach() + 4.0), car -> pos.equals(car.pluggedIn())).stream().findFirst().orElse(null);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return charger == null || !charger.isRemoved() && player.canInteractWithBlock(pos, 4.0);
    }
}
