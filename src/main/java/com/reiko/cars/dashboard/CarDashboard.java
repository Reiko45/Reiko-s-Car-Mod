package com.reiko.cars.dashboard;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.dashboard.DashFace.Plate;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** What somebody's own dashboard does in the car it's in: which of its vents are shut, and what's in its glovebox. (Its switches work what they work: see {@link Job}.) */
public final class CarDashboard {
    /** How many things there's room for in a glovebox. */
    public static final int SLOTS = 9;
    /** After a bit for each vent that's shut: whether the glovebox is open. */
    private static final int OPEN = 1 << 12;

    private final CustomCar car;
    private int hands;
    private final SimpleContainer glovebox = new SimpleContainer(SLOTS) {
        @Override
        public boolean stillValid(Player player) {
            return !car.isRemoved() && hasGlovebox() && player.getVehicle() == car;
        }

        @Override
        public void startOpen(Player player) {
            lid(++hands > 0);
        }

        @Override
        public void stopOpen(Player player) {
            hands = Math.max(0, hands - 1);
            lid(hands > 0);
        }
    };
    @Nullable
    private Layout from;
    @Nullable
    private DashMount mount;

    public CarDashboard(CustomCar car) {
        this.car = car;
    }

    /** What it's made to, or null for a car with one that came ready made, or with none. */
    @Nullable
    public DashDesign design() {
        return DashDesign.on(car.build());
    }

    /** Where it all is, or null for the same. */
    @Nullable
    public DashMount mount() {
        Layout layout = car.layout();
        if (layout != from) {
            from = layout;
            mount = DashMount.of(layout);
        }
        return mount;
    }

    public boolean isShut(int vent) {
        return (car.dashboardState() & 1 << vent) != 0;
    }

    public boolean isOpen() {
        return (car.dashboardState() & OPEN) != 0;
    }

    public boolean hasGlovebox() {
        DashDesign design = design();
        return design != null && design.count(Thing.Kind.GLOVEBOX) > 0;
    }

    public Container glovebox() {
        return glovebox;
    }

    /** How much of what a heater or an air conditioner blows gets to anybody: all of it, through a dashboard that came ready made. */
    public float air() {
        DashDesign design = design();
        return design == null ? 1.0F : design.air(car.dashboardState());
    }

    // ---- hands on it ----

    /** Somebody in the front works thing {@code index}: a vent, or the glovebox. */
    public void touch(ServerPlayer player, int index) {
        DashDesign design = design();
        int seat = car.seatOf(player);
        if (design == null || seat != 0 && seat != 1 || index < 0 || index >= design.things.size()) {
            return;
        }
        switch (design.things.get(index).kind()) {
            case VENT -> {
                int bit = 1 << design.ventNumber(index);
                car.setDashboardState(car.dashboardState() ^ bit);
                boolean shut = (car.dashboardState() & bit) != 0;
                sound(index, ModSounds.SWITCH_CLICK.get(), 0.3F, shut ? 0.62F : 0.72F);
            }
            case GLOVEBOX -> {
                if (car.isShutTo(player)) {
                    return;
                }
                player.openMenu(new SimpleMenuProvider((id, inventory, who) -> new ChestMenu(MenuType.GENERIC_9x1, id, inventory, glovebox, 1),
                        Component.translatable("container.reikocars.glovebox")));
                CarAdvancements.award(player, "glovebox");
            }
            case SWITCH -> { // (what it does is seen to elsewhere, and the ones with a wire to them click by themselves)
                if (design.things.get(index).job().wire() < 0) {
                    sound(index, ModSounds.SWITCH_CLICK.get(), 0.35F, 1.05F);
                }
            }
            default -> {
            }
        }
    }

    private void lid(boolean open) {
        if (open == isOpen() || car.level().isClientSide) {
            return;
        }
        car.setDashboardState(open ? car.dashboardState() | OPEN : car.dashboardState() & ~OPEN);
        DashDesign design = design();
        for (int i = 0; design != null && i < design.things.size(); i++) {
            if (design.things.get(i).kind() == Thing.Kind.GLOVEBOX) {
                sound(i, open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE, 0.35F, 1.5F);
            }
        }
    }

    private void sound(int index, SoundEvent sound, float volume, float pitch) {
        Vec3 at = position(index);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** Where thing {@code index} is in the world. */
    public Vec3 position(int index) {
        DashMount mount = mount();
        if (mount == null || index < 0 || index >= mount.plates.size()) {
            return car.partPosition(com.reiko.cars.custom.PartSlot.DASHBOARD);
        }
        Plate plate = mount.plates.get(index);
        Vector3f at = plate.at(0.0F, 0.0F, 0.3F);
        return car.spot().toWorld(new float[] {at.x, at.y, at.z});
    }

    /** Which thing works switch {@code wire} in the fuse box's list, or {@link DashMount#NONE}. */
    public int switchFor(int wire) {
        DashDesign design = design();
        for (int i = 0; design != null && i < design.things.size(); i++) {
            if (design.things.get(i).kind() == Thing.Kind.SWITCH && design.things.get(i).job().wire() == wire) {
                return i;
            }
        }
        return DashMount.NONE;
    }

    // ---- kept ----

    /** The car's just been changed: with nowhere for them now, what was in the glovebox falls out, and there are no vents to be shut. */
    public void fit() {
        if (!hasGlovebox()) {
            spill();
        }
        DashDesign design = design();
        int vents = design == null ? 0 : (1 << design.count(Thing.Kind.VENT)) - 1;
        car.setDashboardState(car.dashboardState() & (vents | (hasGlovebox() ? OPEN : 0)));
    }

    public void spill() {
        for (ItemStack stack : glovebox.removeAllItems()) {
            car.spawnAtLocation(stack, 0.6F);
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if (!glovebox.isEmpty()) {
            ContainerHelper.saveAllItems(tag, glovebox.getItems(), car.registryAccess());
        }
        int shut = car.dashboardState() & ~OPEN;
        if (shut != 0) {
            tag.putInt("Shut", shut);
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, car.registryAccess());
        for (int i = 0; i < SLOTS; i++) {
            glovebox.setItem(i, items.get(i));
        }
        car.setDashboardState(tag.getInt("Shut") & ~OPEN);
    }
}
