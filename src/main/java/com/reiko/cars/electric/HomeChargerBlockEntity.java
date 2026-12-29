package com.reiko.cars.electric;

import buildcraftreborn.api.mj.IMjConnector;
import buildcraftreborn.api.mj.IMjReadable;
import buildcraftreborn.api.mj.IMjRedstoneReceiver;
import buildcraftreborn.api.mj.MjAPI;
import buildcraftreborn.api.mj.MjCapabilityHelper;
import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.api.EconomyApi;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The working part of a home charger. Power that BuildCraft engines, kinesis pipes or other mods' cables put in it goes to the car first;
 * after that it takes it off the grid, and its owner's bank pays for what they use, half as much for it at night. It fills the car up to
 * wherever its owner's set it to stop, and it can be told to wait for the cheap power.
 */
public final class HomeChargerBlockEntity extends BlockEntity {
    /** The most MJ a tick a plain one and a fast one put in a car, and the MJ each keeps by. */
    public static final double PLAIN = 15.0;
    public static final double FAST = 60.0;
    private static final long PLAIN_KEEPS = 20_000L;
    private static final long FAST_KEEPS = 100_000L;
    /** How often, in ticks, the owner's bank hears about it, and how long it leaves them be if they can't pay. */
    private static final int BILLS_EVERY = 200;
    private static final int TRIES_AGAIN = 1200;
    /** How long a car it knows of may be missing before it takes it that it's gone: it may only not have loaded yet. */
    private static final int WAITS = 100;
    private static final int SYNCS_EVERY = 10;

    /** What it's doing. */
    public enum Status {
        IDLE, CHARGING, DONE, WAITING, NO_POWER, UNPAID
    }

    private final Receiver receiver = new Receiver();
    private final MjCapabilityHelper capabilities = new MjCapabilityHelper(receiver);
    /** Micro-MJ kept by. */
    private long stored;
    @Nullable
    private UUID owner;
    private String ownerName = "";
    /** Who has its plug in their hand; or the car that's plugged in to it. */
    @Nullable
    private UUID carrier;
    @Nullable
    private UUID car;
    @Nullable
    private CarEntity found;
    private int missing;
    // How it's set: how full to fill a car, whether only at night, whether to use the grid at all, and whether just anyone may use it.
    private int limit = 100;
    private boolean nights;
    private boolean grid = true;
    private boolean shared;
    /** MJ off the grid that hasn't been paid for yet, in cents; and all the cents and MJ there have ever been. */
    private double owed;
    private long spent;
    private double given;
    private int unpaidFor;
    private Status status = Status.IDLE;
    /** How fast it's charging, MJ a tick, and how full the car is, in hundredths: for its display. */
    private float rate;
    private int percent;
    private boolean needsSync;

    public HomeChargerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOME_CHARGER.get(), pos, state);
    }

    public boolean isFast() {
        return getBlockState().getBlock() instanceof HomeChargerBlock block && block.isFast();
    }

    private double most() {
        return (isFast() ? FAST : PLAIN) * CarsConfig.get(CarsConfig.HOME_CHARGER_SPEED);
    }

    // ---- the plug ----

    @Nullable
    public UUID carrier() {
        return carrier;
    }

    public boolean isPluggedInTo(CarEntity to) {
        return to.getUUID().equals(car);
    }

    /** A click on the box: takes its plug, puts it back, or pulls it out of the car. */
    void usePlug(ServerPlayer player) {
        if (!mayUse(player)) {
            player.displayClientMessage(Component.translatable("charge.reikocars.protected", ownerName), true);
            return;
        }
        if (car != null) {
            player.displayClientMessage(Component.translatable("charger.reikocars.unplugged", percent), true);
            unplug();
        } else if (carrier == null) {
            carrier = player.getUUID();
            HomeCharger.carry(player, worldPosition);
            sound(1.3F);
            player.displayClientMessage(Component.translatable("charger.reikocars.taken_off"), true);
            show(true);
        } else if (carrier.equals(player.getUUID())) {
            unplug();
        } else {
            player.displayClientMessage(Component.translatable("charger.reikocars.somebody_has_it"), true);
        }
    }

    /** {@code player} has walked over to {@code to} with it, and in it goes. */
    void plugInto(ServerPlayer player, CarEntity to) {
        HomeCharger.letGo(player.getUUID());
        carrier = null;
        car = to.getUUID();
        found = to;
        missing = 0;
        unpaidFor = 0;
        to.setPluggedIn(worldPosition);
        percent = Math.round(to.fuelFraction(FuelType.ELECTRIC) * 100.0F);
        to.level().playSound(null, to.getX(), to.getY() + 0.6, to.getZ(), ModSounds.CHARGE.get(), SoundSource.BLOCKS, 0.8F, 1.1F);
        double at = Math.min(most(), to.chargesAt());
        double left = Math.max(0.0, limit / 100.0 - to.fuelFraction(FuelType.ELECTRIC)) * to.fuelRoom(FuelType.ELECTRIC) / Math.max(1.0E-6, 1.0 - to.fuelFraction(FuelType.ELECTRIC));
        Component until = nights && !isNight() ? Component.translatable("charger.reikocars.waits_for_night")
                : left < 1.0 ? Component.translatable("charger.reikocars.full_already") : Component.translatable("charger.reikocars.takes", time(left / Math.max(0.1, at)));
        player.displayClientMessage(Component.translatable("charger.reikocars.plugged", percent, until), true);
        CarAdvancements.award(player, "home_charge");
        show(true);
    }

    /** The plug goes back on its hook, wherever it was. */
    void unplug() {
        if (level != null && !level.isClientSide) {
            letGo();
            sound(0.9F);
            show(false);
        }
    }

    /** Whoever or whatever had its plug hasn't any more; which is all there is to do when the box itself is going. */
    void letGo() {
        bill();
        if (carrier != null) {
            HomeCharger.letGo(carrier);
        }
        CarEntity was = car();
        if (was != null && worldPosition.equals(was.pluggedIn())) {
            was.setPluggedIn(null);
        }
        carrier = null;
        car = null;
        found = null;
        rate = 0.0F;
        status = Status.IDLE;
    }

    /** Its plug on its hook, or off it, for all to see. */
    private void show(boolean out) {
        if (level != null && getBlockState().hasProperty(HomeChargerBlock.OUT) && getBlockState().getValue(HomeChargerBlock.OUT) != out) {
            level.setBlock(worldPosition, getBlockState().setValue(HomeChargerBlock.OUT, out), Block.UPDATE_ALL);
        }
        changed();
    }

    private void sound(float pitch) {
        if (level != null) {
            level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 0.9F, pitch);
        }
    }

    @Nullable
    private CarEntity car() {
        if (car == null || !(level instanceof ServerLevel server)) {
            return null;
        }
        if (found == null || found.isRemoved()) {
            found = server.getEntity(car) instanceof CarEntity entity ? entity : null;
        }
        return found;
    }

    // ---- every tick ----

    void serverTick() {
        if (carrier != null) {
            Player holder = level.getPlayerByUUID(carrier);
            if (holder == null || !holder.isAlive() || holder.isSpectator() || !HomeCharger.reaches(worldPosition, holder.position().add(0.0, 0.9, 0.0))) {
                if (holder != null) {
                    holder.displayClientMessage(Component.translatable("charger.reikocars.let_go"), true);
                }
                unplug();
            } else {
                HomeCharger.carry(holder, worldPosition); // (after the world's been loaded again, say)
            }
        } else if (car != null) {
            CarEntity on = car();
            if (on == null) {
                if (++missing > WAITS) {
                    unplug();
                }
            } else if (on.isPassenger() || !worldPosition.equals(on.pluggedIn()) || !on.takesFuel(FuelType.ELECTRIC) || !HomeCharger.reaches(worldPosition, on.plugPoint())) {
                unplug();
            } else {
                missing = 0;
                charge(on);
            }
        }
        if (needsSync && level.getGameTime() % SYNCS_EVERY == 0) {
            needsSync = false;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private boolean isNight() {
        return level != null && !level.isDay();
    }

    /** What 1,000 MJ off the grid costs just now, in cents. */
    public double price() {
        return CarsConfig.get(CarsConfig.HOME_POWER_PRICE) * 100.0 * (isNight() ? CarsConfig.get(CarsConfig.HOME_POWER_NIGHT) : 1.0);
    }

    private void charge(CarEntity on) {
        double full = on.fuelFraction(FuelType.ELECTRIC);
        double capacity = on.fuelRoom(FuelType.ELECTRIC) / Math.max(1.0E-6, 1.0 - full);
        double wants = full >= 0.9995 ? 0.0 : Math.min(on.fuelRoom(FuelType.ELECTRIC), Math.max(0.0, (limit / 100.0 - full) * capacity));
        double most = Math.min(Math.min(most(), on.chargesAt()), wants);
        Status now;
        double in = 0.0;
        if (wants < 0.5) {
            now = Status.DONE;
        } else if (nights && !isNight()) {
            now = Status.WAITING;
        } else {
            in = Math.min(most, (double) stored / MjAPI.MJ);
            stored -= (long) (in * MjAPI.MJ);
            unpaidFor = Math.max(0, unpaidFor - 1);
            boolean free = CarsConfig.get(CarsConfig.HOME_POWER_PRICE) <= 0.0;
            boolean pays = free || owner != null && EconomyApi.get().hasAccount(level.getServer(), owner);
            if (in < most && grid && pays && unpaidFor == 0) {
                double off = most - in;
                owed += off / 1000.0 * price();
                in = most;
            }
            now = in > 0.0 ? Status.CHARGING : grid && unpaidFor > 0 ? Status.UNPAID : Status.NO_POWER;
        }
        if (in > 0.0) {
            given += on.addFuel(FuelType.ELECTRIC, in);
            setChanged();
        }
        if (owed >= 1.0 && level.getGameTime() % BILLS_EVERY == 0) {
            bill();
        }
        int at = Math.round(on.fuelFraction(FuelType.ELECTRIC) * 100.0F);
        if (now == Status.DONE && status == Status.CHARGING) {
            bill();
            level.playSound(null, worldPosition, ModSounds.CHARGE.get(), SoundSource.BLOCKS, 0.5F, 1.5F);
            if (owner != null && level.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer home && home.level() == level) {
                home.displayClientMessage(Component.translatable("charger.reikocars.done", on.getDisplayName(), at), true);
            }
        }
        if (now != status || at != percent || Math.abs(in - rate) > 0.5) {
            boolean signal = at != percent || now != status;
            status = now;
            percent = at;
            rate = (float) in;
            needsSync = true;
            if (signal) {
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
        rate = (float) in;
    }

    /** Has the owner's bank pay what there is to pay, in whole cents. */
    private void bill() {
        long cents = (long) owed;
        if (cents <= 0 || level == null || level.getServer() == null) {
            return;
        }
        if (owner != null && EconomyApi.get().withdraw(level.getServer(), owner, cents, "reikocars.home_charge").isSuccess()) {
            owed -= cents;
            spent += cents;
        } else {
            // (They've had it by now. It stops there, and asks again in a while.)
            owed = 0.0;
            unpaidFor = TRIES_AGAIN;
        }
        setChanged();
    }

    // ---- whose it is, and how it's set ----

    public void setOwner(@Nullable Player player) {
        owner = player == null ? null : player.getUUID();
        ownerName = player == null ? "" : player.getGameProfile().getName();
        changed();
    }

    public String ownerName() {
        return ownerName;
    }

    public boolean canManage(Player player) {
        return owner == null || player.getUUID().equals(owner) || player.hasPermissions(2);
    }

    /** Whoever may take its plug. */
    public boolean mayUse(Player player) {
        return shared || canManage(player);
    }

    public int limit() {
        return limit;
    }

    public boolean onlyNights() {
        return nights;
    }

    public boolean usesGrid() {
        return grid;
    }

    public boolean isShared() {
        return shared;
    }

    public void set(int limit, boolean nights, boolean grid, boolean shared) {
        this.limit = Mth.clamp(limit, 50, 100);
        this.nights = nights;
        this.grid = grid;
        this.shared = shared;
        changed();
    }

    public Status status() {
        return status;
    }

    public float rate() {
        return rate;
    }

    /** How full the car on the end of it is, in hundredths. */
    public int percent() {
        return percent;
    }

    public boolean hasCar() {
        return car != null;
    }

    /** What it's cost its owner so far, in cents; and all the MJ it's ever put in cars. */
    public long spent() {
        return spent;
    }

    public double given() {
        return given;
    }

    int signal() {
        return car == null ? 0 : status == Status.DONE ? 15 : 1 + Mth.floor(percent / 100.0F * 13.0F);
    }

    /** "3:20", minutes and seconds, for {@code ticks}. */
    public static String time(double ticks) {
        long seconds = Math.max(1L, Math.round(ticks / 20.0));
        return seconds / 60 + ":" + String.format(java.util.Locale.ROOT, "%02d", seconds % 60);
    }

    /** Where its cable comes out: the holster, or under the box with the plug out of it. */
    public Vec3 socket() {
        Vec3 out = Vec3.atLowerCornerOf(getBlockState().getValue(HomeChargerBlock.FACING).getNormal());
        // (The model's front is to the north, with the holster 4.4 pixels to one side of its middle: PLUG in tools/models/garage.py.)
        return worldPosition.getCenter().add(out.scale(-1.6 / 16.0)).add(0.0, isFast() ? -7.2 / 16.0 : -5.0 / 16.0, 0.0);
    }

    // ---- power ----

    public MjCapabilityHelper capabilities() {
        return capabilities;
    }

    public long capacityMj() {
        return isFast() ? FAST_KEEPS : PLAIN_KEEPS;
    }

    public long storedMj() {
        return stored / MjAPI.MJ;
    }

    /** Puts up to {@code mj} by; how much there was room for. */
    public long addMj(long mj) {
        long added = Math.clamp(capacityMj() * MjAPI.MJ - stored, 0L, mj * MjAPI.MJ);
        stored += added;
        setChanged();
        return added / MjAPI.MJ;
    }

    /** What engines and pipes talk to: takes power until it's full, and says how full it is. */
    private final class Receiver implements IMjRedstoneReceiver, IMjReadable {
        @Override
        public boolean canConnect(IMjConnector other) {
            return true;
        }

        @Override
        public long getPowerRequested() {
            return Math.max(0L, getCapacity() - stored);
        }

        @Override
        public long receivePower(long microJoules, boolean simulate) {
            long taken = Math.max(0L, Math.min(microJoules, getCapacity() - stored));
            if (!simulate && taken > 0L) {
                stored += taken;
                setChanged();
            }
            return microJoules - taken;
        }

        @Override
        public long getStored() {
            return stored;
        }

        @Override
        public long getCapacity() {
            return capacityMj() * MjAPI.MJ;
        }
    }

    // ---- saving and syncing ----

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("Stored", stored);
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putString("OwnerName", ownerName);
        }
        if (car != null) {
            tag.putUUID("Car", car);
        }
        tag.putInt("Limit", limit);
        tag.putBoolean("Nights", nights);
        tag.putBoolean("Grid", grid);
        tag.putBoolean("Shared", shared);
        tag.putDouble("Owed", owed);
        tag.putLong("Spent", spent);
        tag.putDouble("Given", given);
        tag.putInt("Percent", percent);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        stored = Math.max(0L, tag.getLong("Stored"));
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        car = tag.hasUUID("Car") ? tag.getUUID("Car") : null;
        limit = tag.contains("Limit") ? Mth.clamp(tag.getInt("Limit"), 50, 100) : 100;
        nights = tag.getBoolean("Nights");
        grid = !tag.contains("Grid") || tag.getBoolean("Grid");
        shared = tag.getBoolean("Shared");
        owed = tag.getDouble("Owed");
        spent = tag.getLong("Spent");
        given = tag.getDouble("Given");
        percent = tag.getInt("Percent");
        carrier = tag.hasUUID("Carrier") ? tag.getUUID("Carrier") : null; // (only ever sent, never saved)
        if (tag.contains("Status")) {
            status = Status.values()[Math.floorMod(tag.getInt("Status"), Status.values().length)];
            rate = tag.getFloat("Rate");
        }
        if (level != null && level.isClientSide) {
            HomeCharger.seen(level, worldPosition, carrier);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        if (carrier != null) {
            tag.putUUID("Carrier", carrier);
        }
        tag.putInt("Status", status.ordinal());
        tag.putFloat("Rate", rate);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // What it had by it goes with it, taken down (see the loot table's copy_components).

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        Long energy = input.get(ModDataComponents.CHARGER_ENERGY.get());
        if (energy != null) {
            stored = Math.max(0L, energy);
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (stored > 0L) {
            components.set(ModDataComponents.CHARGER_ENERGY.get(), stored);
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Stored");
    }
}
