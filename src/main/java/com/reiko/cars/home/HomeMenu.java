package com.reiko.cars.home;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.trailer.CamperLife;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

/**
 * Inside a car that's a home: its cupboards, a page at a time if there are more than {@link #SHOWN} rows of them; beside them its kitchen,
 * with what goes on each burner and what comes off it, and the fire under them all; and buttons for the rest of what it does.
 */
public final class HomeMenu extends AbstractContainerMenu {
    // Its buttons.
    public static final int SLEEP = 0;
    public static final int CAMP = 1;
    public static final int SERVE = 2;
    public static final int MIND = 3;
    public static final int PRICES = 4;

    public static final int LEFT = 8;
    public static final int TOP = 18;
    /** How many rows of cupboards are on the screen at once. */
    public static final int SHOWN = 6;
    /** Where the kitchen is, across the screen, and how much room each burner takes. */
    public static final int KITCHEN_LEFT = 184;
    public static final int BURNER_WIDE = 54;
    public static final int BURNER_HIGH = 20;

    /** How far along each burner is, then the fire, and what it's doing. */
    private static final int FLAME = Kitchen.MOST;
    private static final int DOING = Kitchen.MOST + 1;
    private static final int DATA = Kitchen.MOST + 2;
    private static final int CAN_SLEEP = 1;
    private static final int CAN_CAMP = 2;
    private static final int CAN_SERVE = 4;
    private static final int CAMPED = 8;
    private static final int SERVING = 16;
    private static final int MINDED = 32;

    @Nullable
    private final CustomCar car; // null on the client
    private final Container cupboards;
    private final ContainerData data;
    private final int rows;
    private final int burners;
    private int page;

    public HomeMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, new SimpleContainer(12 * 9), buf.readVarInt(), new SimpleContainer(Kitchen.SLOTS), buf.readVarInt(), new SimpleContainerData(DATA));
    }

    private HomeMenu(int containerId, Inventory inventory, @Nullable CustomCar car, Container cupboards, int rows, Container stove, int burners, ContainerData data) {
        super(ModMenus.HOME.get(), containerId);
        this.car = car;
        this.cupboards = cupboards;
        this.rows = rows;
        this.burners = burners;
        this.data = data;
        for (int row = 0; row < rows; row++) {
            int on = row / SHOWN;
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(cupboards, col + row * 9, LEFT + col * 18, TOP + row % SHOWN * 18) {
                    @Override
                    public boolean isActive() {
                        return on == page;
                    }
                });
            }
        }
        for (int i = 0; i < burners; i++) {
            addSlot(new Slot(stove, i, burnerX(i), burnerY(i)));
        }
        for (int i = 0; i < burners; i++) {
            addSlot(new Slot(stove, Kitchen.COOKED + i, burnerX(i) + 32, burnerY(i)) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        if (burners > 0) {
            addSlot(new Slot(stove, Kitchen.FUEL, KITCHEN_LEFT, fuelY()) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getBurnTime(RecipeType.SMOKING) > 0;
                }
            });
        }
        int top = inventoryTop();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, LEFT + col * 18, top + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, LEFT + col * 18, top + 58));
        }
        addDataSlots(data);
    }

    public static void open(ServerPlayer player, CustomCar car) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, inventory, car), title(car)), buf -> {
            buf.writeVarInt(car.storageRows());
            buf.writeVarInt(car.home().kitchen().burners());
        });
    }

    public static HomeMenu create(int containerId, Inventory inventory, CustomCar car) {
        Kitchen kitchen = car.home().kitchen();
        return new HomeMenu(containerId, inventory, car, car.bed(), car.storageRows(), kitchen.items(), kitchen.burners(), data(car));
    }

    /** What it's called: its own name, if somebody's given it one. */
    static Component title(CustomCar car) {
        return car.hasCustomName() ? car.getCustomName() : Component.translatable(car.build().has(PartSlot.COUNTER) ? "container.reikocars.food_truck" : "container.reikocars.home");
    }

    /** What the screen shows as it changes. */
    private static ContainerData data(CustomCar car) {
        Home home = car.home();
        return new ContainerData() {
            @Override
            public int get(int index) {
                if (index < FLAME) {
                    return home.kitchen().progress(index);
                }
                return index == FLAME ? home.kitchen().flame()
                        : (car.beds() > 0 ? CAN_SLEEP : 0) | (home.has(PartSlot.AWNING) ? CAN_CAMP : 0) | (home.has(PartSlot.COUNTER) ? CAN_SERVE : 0)
                                | (home.isCamped() ? CAMPED : 0) | (home.isServing() ? SERVING : 0) | (home.isMinded() ? MINDED : 0);
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return DATA;
            }
        };
    }

    // ---- where things are, on the screen ----

    /** How many rows of burners there are: they're in two columns once there are more than three. */
    private int burnerRows() {
        return burners > 3 ? (burners + 1) / 2 : burners;
    }

    public int burnerX(int burner) {
        return KITCHEN_LEFT + (burners > 3 ? burner % 2 * (BURNER_WIDE + 4) : 0);
    }

    public int burnerY(int burner) {
        return TOP + (burners > 3 ? burner / 2 : burner) * BURNER_HIGH;
    }

    public int fuelY() {
        return TOP + burnerRows() * BURNER_HIGH + 4;
    }

    /** Where the buttons start, down the screen. */
    public int buttonsTop() {
        return burners == 0 ? TOP : fuelY() + 24;
    }

    /** Where the player's own things start: under the cupboards, and far enough down for everything beside them. */
    public int inventoryTop() {
        return TOP + SHOWN * 18 + 14;
    }

    // ---- what the screen asks ----

    public int rows() {
        return rows;
    }

    public int burners() {
        return burners;
    }

    public int pages() {
        return Math.max(1, (rows + SHOWN - 1) / SHOWN);
    }

    public int page() {
        return page;
    }

    /** (Only this side's: every slot's there all the time.) */
    public void turnTo(int page) {
        this.page = Math.clamp(page, 0, pages() - 1);
    }

    /** How far along what's on burner {@code burner} is, 0 to 1. */
    public float cooking(int burner) {
        return data.get(burner) / (float) Kitchen.DONE;
    }

    public float flame() {
        return data.get(FLAME) / (float) Kitchen.DONE;
    }

    private boolean doing(int what) {
        return (data.get(DOING) & what) != 0;
    }

    public boolean canSleep() {
        return doing(CAN_SLEEP);
    }

    public boolean canCamp() {
        return doing(CAN_CAMP);
    }

    public boolean canServe() {
        return doing(CAN_SERVE);
    }

    public boolean isCamped() {
        return doing(CAMPED);
    }

    public boolean isServing() {
        return doing(SERVING);
    }

    public boolean isMinded() {
        return doing(MINDED);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (car == null || !(player instanceof ServerPlayer hand) || !stillValid(player)) {
            return false;
        }
        Home home = car.home();
        switch (id) {
            case SLEEP -> CamperLife.sleep(hand, car);
            case CAMP -> home.camp(hand, !home.isCamped());
            case SERVE -> home.serve(hand, !home.isServing());
            case MIND -> home.mind(!home.isMinded());
            case PRICES -> CounterMenu.open(hand, car);
            default -> {
                return false;
            }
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
        int cupboardEnd = rows * 9;
        int cookedFrom = cupboardEnd + burners;
        int stoveEnd = cupboardEnd + (burners == 0 ? 0 : 2 * burners + 1);
        if (index < stoveEnd) {
            // Out of the cupboards or off the stove, into the player's pockets. (What's cooked can go in the cupboards if those are full.)
            if (!moveItemStackTo(stack, stoveEnd, slots.size(), true) && !(index >= cookedFrom && moveItemStackTo(stack, 0, cupboardEnd, false))) {
                return ItemStack.EMPTY;
            }
        } else {
            // From the player: coal and the like to the fire, what cooks onto the stove, anything else in the cupboards.
            boolean moved = false;
            if (burners > 0 && stack.is(net.minecraft.tags.ItemTags.COALS)) {
                moved = moveItemStackTo(stack, stoveEnd - 1, stoveEnd, false);
            }
            if (!moved && burners > 0 && car != null && car.home().kitchen().recipeFor(stack) != null) {
                moved = moveItemStackTo(stack, cupboardEnd, cupboardEnd + burners, false);
            }
            if (!moved && !moveItemStackTo(stack, 0, cupboardEnd, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == before.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return before;
    }

    /** (If a part that's got to do with it comes off while it's open, that's the end of it: there might not be that many slots.) */
    @Override
    public boolean stillValid(Player player) {
        return car == null || !car.isRemoved() && car.isInReach(player) && car.storageRows() == rows && car.home().kitchen().burners() == burners;
    }
}
