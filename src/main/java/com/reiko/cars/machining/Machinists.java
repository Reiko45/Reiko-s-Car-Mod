package com.reiko.cars.machining;

import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Craft;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** How practiced every player on the server is at the machines, and the name of the shop each puts on their parts. */
public final class Machinists extends SavedData {
    private static final String NAME = "reikocars_machinists";

    private static final class Machinist {
        /** Kept in fractions: a server can have it come slowly. */
        double points;
        String shop = "";
    }

    private final Map<UUID, Machinist> machinists = new HashMap<>();

    public static Machinists get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Machinists::new, Machinists::load), NAME);
    }

    public int points(UUID player) {
        Machinist machinist = machinists.get(player);
        return machinist == null ? 0 : (int) machinist.points;
    }

    public Rank rank(UUID player) {
        return Rank.of(points(player));
    }

    public String shop(UUID player) {
        Machinist machinist = machinists.get(player);
        return machinist == null ? "" : machinist.shop;
    }

    void setShop(UUID player, String shop) {
        String tidy = Craft.tidy(shop);
        if (!tidy.equals(shop(player))) {
            machinists.computeIfAbsent(player, id -> new Machinist()).shop = tidy;
            setDirty();
        }
    }

    /** Adds {@code points} of practice, more or less of them as the server's set. */
    public void practice(UUID player, double points) {
        machinists.computeIfAbsent(player, id -> new Machinist()).points += points * CarsConfig.get(CarsConfig.MACHINIST_PRACTICE);
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        machinists.forEach((id, machinist) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", id);
            entry.putDouble("Points", machinist.points);
            entry.putString("Shop", machinist.shop);
            list.add(entry);
        });
        tag.put("Machinists", list);
        return tag;
    }

    private static Machinists load(CompoundTag tag, HolderLookup.Provider registries) {
        Machinists data = new Machinists();
        for (Tag t : tag.getList("Machinists", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            if (entry.hasUUID("Player")) {
                Machinist machinist = new Machinist();
                machinist.points = Math.max(0.0, entry.getDouble("Points"));
                machinist.shop = Craft.tidy(entry.getString("Shop"));
                data.machinists.put(entry.getUUID("Player"), machinist);
            }
        }
        return data;
    }
}
