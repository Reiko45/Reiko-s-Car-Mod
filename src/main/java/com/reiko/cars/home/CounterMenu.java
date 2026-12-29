package com.reiko.cars.home;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.registry.ModMenus;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A food truck's counter. Customers see what's for sale, and buy it (see {@link FoodTruckService}). Whoever works there sees the same, and
 * what else there is in the cupboards that could be, and prices it. Prices and stock are on the car itself, for everybody to see
 * ({@link Home#wares}); the only slots are samples of what's in the cupboards, that nobody can take.
 */
public final class CounterMenu extends AbstractContainerMenu {
    /** How many more kinds of thing out of the cupboards there's room to show. */
    public static final int MORE = 24;
    /** Shuts the shop, or opens it; and goes to the cupboards. */
    public static final int SERVE = 0;
    public static final int CUPBOARDS = 1;

    @Nullable
    private final CustomCar car; // null on the client
    private final int carId;
    private final boolean staff;
    private final SimpleContainer more = new SimpleContainer(MORE);

    public CounterMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, null, buf.readVarInt(), buf.readBoolean());
    }

    private CounterMenu(int containerId, @Nullable CustomCar car, int carId, boolean staff) {
        super(ModMenus.FOOD_TRUCK.get(), containerId);
        this.car = car;
        this.carId = carId;
        this.staff = staff;
        for (int i = 0; staff && i < MORE; i++) {
            addSlot(new Slot(more, i, 0, 0) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean isActive() {
                    return false; // (the screen draws them itself)
                }
            });
        }
    }

    public static void open(ServerPlayer player, CustomCar car) {
        boolean staff = car.home().isStaff(player);
        car.home().takeStock();
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, car), HomeMenu.title(car)), buf -> {
            buf.writeVarInt(car.getId());
            buf.writeBoolean(staff);
        });
    }

    public static CounterMenu create(int containerId, ServerPlayer player, CustomCar car) {
        CounterMenu menu = new CounterMenu(containerId, car, car.getId(), car.home().isStaff(player));
        menu.look();
        return menu;
    }

    /** Looks what else there is in the cupboards. */
    private void look() {
        if (car == null || !staff) {
            return;
        }
        List<ItemStack> unsold = car.home().unsold();
        for (int i = 0; i < MORE; i++) {
            ItemStack now = i < unsold.size() ? unsold.get(i) : ItemStack.EMPTY;
            if (!ItemStack.matches(now, more.getItem(i))) {
                more.setItem(i, now);
            }
        }
    }

    @Override
    public void broadcastChanges() {
        look();
        super.broadcastChanges();
    }

    /** What else there is that could be sold, as this side knows. */
    public List<ItemStack> unsold() {
        return more.getItems().stream().filter(stack -> !stack.isEmpty()).toList();
    }

    @Nullable
    public CustomCar car() {
        return car;
    }

    public int carId() {
        return carId;
    }

    /** Whether whoever's looking works there. */
    public boolean isStaff() {
        return staff;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (car == null || !staff || !(player instanceof ServerPlayer hand) || !stillValid(player)) {
            return false;
        }
        if (id == SERVE) {
            car.home().serve(hand, !car.home().isServing());
        } else if (id == CUPBOARDS) {
            HomeMenu.open(hand, car);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return car == null || !car.isRemoved() && car.isInReach(player) && car.home().most() > 0 && (staff ? car.home().isStaff(player) : car.home().isServing());
    }
}
