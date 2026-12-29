package com.reiko.cars.keyrack;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.key.CarKey;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.lift.StorageLiftBlockEntity;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.CarRegister;
import com.reiko.cars.logbook.LogbookItem;
import com.reiko.cars.network.CollectionActionPayload;
import com.reiko.cars.network.CollectionPayload;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The keys on a Key Rack, and for each hook that's empty, whose key was on it last and who's got it. */
public final class KeyRackBlockEntity extends BlockEntity {
    public static final int HOOKS = KeyRackBlock.ACROSS * KeyRackBlock.DOWN;
    /** How far off a storage lift can be and still be worked from a list, in blocks. */
    public static final double REACH = 48.0;

    /** A key that was here: what lock it's for, what that's on, and who took it. */
    private record Gone(long code, String vehicle, int color, String taker) {
    }

    private final NonNullList<ItemStack> keys = NonNullList.withSize(HOOKS, ItemStack.EMPTY);
    private final Gone[] gone = new Gone[HOOKS];
    @Nullable
    private UUID owner;
    private String ownerName = "";
    /** Whether anybody can use it, rather than only its owner. */
    private boolean shared;

    public KeyRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KEY_RACK.get(), pos, state);
    }

    public NonNullList<ItemStack> keys() {
        return keys;
    }

    public int count() {
        return (int) keys.stream().filter(key -> !key.isEmpty()).count();
    }

    // ---- whose it is ----

    public String ownerName() {
        return ownerName;
    }

    public void setOwner(Player player) {
        owner = player.getUUID();
        ownerName = CarLog.name(player);
        setChanged();
    }

    public boolean canManage(Player player) {
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2);
    }

    public boolean isShared() {
        return shared;
    }

    public void setShared(boolean shared) {
        this.shared = shared;
        setChanged();
    }

    /** Whether {@code player} can use it; if not, and {@code tell}, they're told whose it is. */
    public boolean allows(Player player, boolean tell) {
        boolean may = shared || canManage(player);
        if (!may && tell) {
            player.displayClientMessage(Component.translatable("rack.reikocars.not_yours", ownerName), true);
        }
        return may;
    }

    // ---- hanging keys up, and taking them down ----

    /** {@code player} hangs {@code key} on {@code hook}, or if there's one on that already (or it's -1) on the one it came off, or any other. */
    public boolean hang(Player player, ItemStack key, int hook) {
        long code = CarKeys.codeOf(key);
        int on = hook >= 0 && hook < HOOKS && keys.get(hook).isEmpty() ? hook : -1;
        for (int i = 0; i < HOOKS && on < 0; i++) {
            on = keys.get(i).isEmpty() && gone[i] != null && gone[i].code == code ? i : -1;
        }
        for (int i = 0; i < HOOKS && on < 0; i++) {
            on = keys.get(i).isEmpty() && gone[i] == null ? i : -1;
        }
        for (int i = 0; i < HOOKS && on < 0; i++) {
            on = keys.get(i).isEmpty() ? i : -1;
        }
        if (on < 0) {
            player.displayClientMessage(Component.translatable("rack.reikocars.full"), true);
            return false;
        }
        keys.set(on, key.split(1));
        gone[on] = null;
        for (int i = 0; i < HOOKS; i++) {
            if (gone[i] != null && gone[i].code == code) {
                gone[i] = null; // (it's back, if not where it was)
            }
        }
        level.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.5F, 1.8F);
        changed();
        if (count() == HOOKS && player instanceof ServerPlayer collector) {
            com.reiko.cars.advancement.CarAdvancements.award(collector, "key_rack");
        }
        return true;
    }

    /** {@code player} takes the key off {@code hook}. False if there's none. */
    public boolean take(Player player, int hook) {
        if (hook < 0 || hook >= HOOKS || keys.get(hook).isEmpty()) {
            return false;
        }
        ItemStack key = keys.set(hook, ItemStack.EMPTY);
        CarKey data = key.get(ModDataComponents.CAR_KEY.get());
        gone[hook] = data == null ? null : new Gone(data.code(), data.vehicle(), data.color(), CarLog.name(player));
        level.playSound(null, worldPosition, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.4F, 1.9F);
        if (player.getMainHandItem().isEmpty()) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, key);
        } else if (!player.getInventory().add(key)) {
            player.drop(key, false);
        }
        changed();
        return true;
    }

    // ---- the list ----

    /** Shows {@code reader} what its keys are for. */
    public void show(ServerPlayer reader) {
        CarRegister register = CarRegister.get(reader.server);
        List<CollectionPayload.Row> rows = new ArrayList<>();
        for (int hook = 0; hook < HOOKS; hook++) {
            CarKey key = keys.get(hook).get(ModDataComponents.CAR_KEY.get());
            if (key != null) {
                rows.add(new CollectionPayload.Row(hook, true, "", key.vehicle(), key.color(), Optional.ofNullable(register.fits(key.code()))));
            } else if (gone[hook] != null) {
                rows.add(new CollectionPayload.Row(hook, false, gone[hook].taker, gone[hook].vehicle, gone[hook].color, Optional.ofNullable(register.fits(gone[hook].code))));
            }
        }
        PacketDistributor.sendToPlayer(reader, new CollectionPayload(Optional.of(worldPosition), ownerName, canManage(reader), shared, rows));
    }

    /** Whether a key for {@code car} is on one of its hooks. */
    private boolean hasKeyFor(CarRegister.Entry car) {
        return keys.stream().anyMatch(key -> CarKeys.fits(key, car.lock()));
    }

    /** {@code player}'s pressed a button on a list of cars, or in a logbook. */
    public static void act(ServerPlayer player, CollectionActionPayload asked) {
        KeyRackBlockEntity rack = asked.rack().isPresent() && player.canInteractWithBlock(asked.rack().get(), 4.0)
                && player.level().getBlockEntity(asked.rack().get()) instanceof KeyRackBlockEntity there && there.allows(player, false) ? there : null;
        switch (asked.action()) {
            case LIST -> {
                if (rack != null) {
                    rack.show(player);
                } else {
                    LogbookItem.showAll(player);
                }
                return;
            }
            case TAKE -> {
                if (rack != null && rack.take(player, asked.hook())) {
                    rack.show(player);
                }
                return;
            }
            case SHARE -> {
                if (rack != null && rack.canManage(player)) {
                    rack.setShared(!rack.isShared());
                    rack.show(player);
                }
                return;
            }
            default -> {
            }
        }
        CarRegister.Entry entry = CarRegister.get(player.server).find(asked.car());
        ServerLevel where = entry == null ? player.serverLevel() : player.server.getLevel(entry.pos().dimension());
        CarEntity car = where != null && where.getEntity(asked.car()) instanceof CarEntity found ? found : null;
        if (car == null) {
            player.displayClientMessage(Component.translatable("logbook.reikocars.far"), true);
            return;
        }
        boolean trusted = rack != null && entry != null && rack.hasKeyFor(entry);
        if (!trusted && !LogbookItem.canRead(car, player)) {
            player.displayClientMessage(Component.translatable("logbook.reikocars.locked"), true);
            return;
        }
        switch (asked.action()) {
            case READ -> LogbookItem.show(player, car);
            case NOTE -> {
                if (car.owner() != null && car.canManage(player) && car.log().note(player, asked.text())) {
                    LogbookItem.show(player, car);
                }
            }
            case FLASH -> {
                car.playSound(ModSounds.LOCK.get(), 0.7F, 1.0F);
                car.flashLights();
            }
            case LOWER -> {
                BlockPos lift = car.storedOn();
                Component no = lift == null ? Component.translatable("storage.reikocars.not_up")
                        : where != player.serverLevel() || player.distanceToSqr(Vec3.atCenterOf(lift)) > REACH * REACH ? Component.translatable("storage.reikocars.far")
                        : where.getBlockEntity(lift) instanceof StorageLiftBlockEntity on ? on.bring(car.getUUID(), player) : Component.translatable("storage.reikocars.not_up");
                player.displayClientMessage(no != null ? no : Component.translatable("storage.reikocars.coming", car.kindName()), true);
            }
            default -> {
            }
        }
    }

    // ---- saving, and telling clients ----

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, keys, registries);
        ListTag list = new ListTag();
        for (int hook = 0; hook < HOOKS; hook++) {
            if (gone[hook] != null) {
                CompoundTag one = new CompoundTag();
                one.putInt("Hook", hook);
                one.putLong("Code", gone[hook].code);
                one.putString("Vehicle", gone[hook].vehicle);
                one.putInt("Color", gone[hook].color);
                one.putString("Taker", gone[hook].taker);
                list.add(one);
            }
        }
        tag.put("Gone", list);
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putString("OwnerName", ownerName);
        }
        tag.putBoolean("Shared", shared);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        keys.replaceAll(key -> ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, keys, registries);
        java.util.Arrays.fill(gone, null);
        for (Tag t : tag.getList("Gone", Tag.TAG_COMPOUND)) {
            CompoundTag one = (CompoundTag) t;
            int hook = one.getInt("Hook");
            if (hook >= 0 && hook < HOOKS) {
                gone[hook] = new Gone(one.getLong("Code"), one.getString("Vehicle"), one.getInt("Color"), one.getString("Taker"));
            }
        }
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        shared = tag.getBoolean("Shared");
    }

    /** (A client's told what's on it, not whose keys they are: a lock's number is as good as a key.) */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        NonNullList<ItemStack> shown = NonNullList.withSize(HOOKS, ItemStack.EMPTY);
        for (int hook = 0; hook < HOOKS; hook++) {
            ItemStack key = keys.get(hook).copy();
            CarKey data = key.get(ModDataComponents.CAR_KEY.get());
            if (data != null) {
                key.set(ModDataComponents.CAR_KEY.get(), data.withCode(0L));
            }
            shown.set(hook, key);
        }
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, shown, registries);
        tag.putString("OwnerName", ownerName);
        tag.putBoolean("Shared", shared);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
