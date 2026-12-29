package com.reiko.cars.logbook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.lift.StorageLiftBlockEntity;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Every owned car that's out in the world, and the front page of its logbook: how far it's been, where it's standing and what it needs.
 * It's how a Key Rack knows whose key is which, and how the Logbook shows somebody their whole collection, however far away the cars
 * are. A car that's been picked up isn't in it till it's put down again.
 */
public final class CarRegister extends SavedData {
    private static final String NAME = "reikocars_car_register";

    /** What a car's doing. */
    public enum Place implements StringRepresentable {
        PARKED, LIFT, DRIVEN, CARRIED, IMPOUNDED;

        static final StringRepresentable.EnumCodec<Place> CODEC = StringRepresentable.fromEnum(Place::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * A car.
     *
     * @param car the entity's id
     * @param lock what its keys fit (0 if none's been cut)
     * @param name its name tag's name, or "" for none
     * @param blocks how far it's been driven
     * @param owners how many it's had
     * @param fuel how full its tank (or battery) is, 0 to 1
     * @param condition how it is all round, 0 to 1
     * @param deck which deck of a storage lift it's up on, from 1 for the lowest: 0 if it isn't on one
     * @param pos where it is, or for one that's up on a storage lift, the lift
     * @param driver who drove it last, or ""
     */
    public record Entry(UUID car, UUID owner, String ownerName, long lock, CarType type, int color, String plate, String name, double blocks, int owners, float fuel, float condition,
                        Place place, int deck, GlobalPos pos, String driver) {
        private static final Codec<CarType> TYPE = Codec.STRING.xmap(id -> Arrays.stream(CarType.values()).filter(type -> type.id().equals(id)).findFirst().orElse(CarType.SEDAN), CarType::id);
        /** Whose it is. */
        private record Whose(UUID car, UUID owner, String ownerName, long lock, String driver) {
            static final Codec<Whose> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    UUIDUtil.CODEC.fieldOf("car").forGetter(Whose::car),
                    UUIDUtil.CODEC.fieldOf("owner").forGetter(Whose::owner),
                    Codec.STRING.optionalFieldOf("owner_name", "").forGetter(Whose::ownerName),
                    Codec.LONG.optionalFieldOf("lock", 0L).forGetter(Whose::lock),
                    Codec.STRING.optionalFieldOf("driver", "").forGetter(Whose::driver)
            ).apply(instance, Whose::new));
        }

        static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Whose.CODEC.fieldOf("whose").forGetter(entry -> new Whose(entry.car, entry.owner, entry.ownerName, entry.lock, entry.driver)),
                TYPE.fieldOf("type").forGetter(Entry::type),
                Codec.INT.fieldOf("color").forGetter(Entry::color),
                Codec.STRING.optionalFieldOf("plate", "").forGetter(Entry::plate),
                Codec.STRING.optionalFieldOf("name", "").forGetter(Entry::name),
                Codec.DOUBLE.optionalFieldOf("blocks", 0.0).forGetter(Entry::blocks),
                Codec.INT.optionalFieldOf("owners", 1).forGetter(Entry::owners),
                Codec.FLOAT.optionalFieldOf("fuel", 0.0F).forGetter(Entry::fuel),
                Codec.FLOAT.optionalFieldOf("condition", 1.0F).forGetter(Entry::condition),
                Place.CODEC.optionalFieldOf("place", Place.PARKED).forGetter(Entry::place),
                Codec.INT.optionalFieldOf("deck", 0).forGetter(Entry::deck),
                GlobalPos.CODEC.fieldOf("pos").forGetter(Entry::pos)
        ).apply(instance, (whose, type, color, plate, name, blocks, owners, fuel, condition, place, deck, pos) -> new Entry(whose.car, whose.owner, whose.ownerName, whose.lock, type, color,
                plate, name, blocks, owners, fuel, condition, place, deck, pos, whose.driver)));

        /** (Its lock stays with the server: whoever knows that could make themselves a key.) */
        public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.of((raw, entry) -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(raw);
            buf.writeUUID(entry.car);
            buf.writeUUID(entry.owner);
            buf.writeUtf(entry.ownerName);
            buf.writeVarInt(entry.type.ordinal());
            buf.writeInt(entry.color);
            buf.writeUtf(entry.plate);
            buf.writeUtf(entry.name);
            buf.writeDouble(entry.blocks);
            buf.writeVarInt(entry.owners);
            buf.writeFloat(entry.fuel);
            buf.writeFloat(entry.condition);
            buf.writeEnum(entry.place);
            buf.writeVarInt(entry.deck);
            GlobalPos.STREAM_CODEC.encode(buf, entry.pos);
            buf.writeUtf(entry.driver);
        }, raw -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(raw);
            return new Entry(buf.readUUID(), buf.readUUID(), buf.readUtf(), 0L, CarType.values()[Mth.clamp(buf.readVarInt(), 0, CarType.values().length - 1)], buf.readInt(), buf.readUtf(),
                    buf.readUtf(), buf.readDouble(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readEnum(Place.class), buf.readVarInt(), GlobalPos.STREAM_CODEC.decode(buf), buf.readUtf());
        });

        /** {@code car} as it is now, whoever's it is. */
        public static Entry of(CarEntity car) {
            StorageLiftBlockEntity lift = car.storedOn() != null && car.level().isLoaded(car.storedOn()) && car.level().getBlockEntity(car.storedOn()) instanceof StorageLiftBlockEntity on ? on : null;
            Place place = car.isImpounded() ? Place.IMPOUNDED : car.isStored() ? Place.LIFT : car.isPassenger() ? Place.CARRIED : car.getControllingPassenger() != null ? Place.DRIVEN : Place.PARKED;
            return new Entry(car.getUUID(), car.owner() == null ? net.minecraft.Util.NIL_UUID : car.owner(), car.ownerName(), car.lockCode(), car.carType(), car.color(), car.plate(),
                    car.hasCustomName() ? cut(car.getCustomName().getString()) : "", Math.floor(car.log().blocks() / 16.0) * 16.0, car.log().owners().size(), Math.round(car.fuelFraction() * 50.0F) / 50.0F,
                    Math.round(car.condition().overall(part -> car.hasPart(part)) * 50.0F) / 50.0F, place, lift == null ? 0 : lift.deckOf(car) + 1,
                    GlobalPos.of(car.level().dimension(), car.storedOn() != null ? car.storedOn() : car.blockPosition()), car.log().lastDriver());
        }

        private static String cut(String name) {
            return name.length() > 48 ? name.substring(0, 48) : name;
        }
    }

    private final Map<UUID, Entry> entries = new HashMap<>();

    public static CarRegister get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(CarRegister::new, CarRegister::load), NAME);
    }

    /** Writes down how {@code car} is now, if it's anybody's. */
    public static void note(CarEntity car) {
        if (!(car.level() instanceof ServerLevel level) || car.isRemoved()) {
            return;
        }
        CarRegister register = get(level.getServer());
        if (car.owner() == null) {
            register.forget(car.getUUID());
            return;
        }
        Entry entry = Entry.of(car);
        if (!entry.equals(register.entries.put(car.getUUID(), entry))) {
            register.setDirty();
        }
    }

    /** {@code car}'s gone from the world: for good, unless it's only being unloaded or changing dimension. */
    public static void removed(CarEntity car, Entity.RemovalReason reason) {
        if (car.level() instanceof ServerLevel level && reason.shouldDestroy()) {
            get(level.getServer()).forget(car.getUUID());
        }
    }

    private void forget(UUID car) {
        if (entries.remove(car) != null) {
            setDirty();
        }
    }

    @Nullable
    public Entry find(UUID car) {
        return entries.get(car);
    }

    /** The car that a key for {@code lock} fits, or null if it isn't out anywhere. */
    @Nullable
    public Entry fits(long lock) {
        if (lock != 0L) {
            for (Entry entry : entries.values()) {
                if (entry.lock == lock) {
                    return entry;
                }
            }
        }
        return null;
    }

    /** {@code player}'s cars, the ones with the most miles on them first. */
    public List<Entry> collection(Player player) {
        List<Entry> out = new ArrayList<>();
        for (Entry entry : entries.values()) {
            if (entry.owner.equals(player.getUUID())) {
                out.add(entry);
            }
        }
        out.sort(Comparator.comparingDouble(Entry::blocks).reversed().thenComparing(Entry::car));
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Entry entry : entries.values()) {
            Entry.CODEC.encodeStart(NbtOps.INSTANCE, entry).result().ifPresent(list::add);
        }
        tag.put("Cars", list);
        return tag;
    }

    private static CarRegister load(CompoundTag tag, HolderLookup.Provider registries) {
        CarRegister register = new CarRegister();
        for (Tag one : tag.getList("Cars", Tag.TAG_COMPOUND)) {
            Entry.CODEC.parse(NbtOps.INSTANCE, one).result().ifPresent(entry -> register.entries.put(entry.car, entry));
        }
        return register;
    }
}
