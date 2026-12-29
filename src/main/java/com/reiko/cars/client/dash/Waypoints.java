package com.reiko.cars.client.dash;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.reiko.cars.ReikoCars;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The places this player's put on their dash screen's map in the world they're in. They're in the GPS's list too. */
public final class Waypoints {
    /** The most of them there can be, and the longest a name can be. */
    public static final int MOST = 200;
    public static final int NAME = 24;
    private static final int[] COLORS = {0xE5484D, 0xF2994A, 0xF2C94C, 0x4CC38A, 0x3E9BFF, 0x9B6BFF, 0xE668B3, 0x35C5CF};
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** One of them, as it's written down. */
    public static final class Waypoint {
        public String name = "";
        public String dimension = "minecraft:overworld";
        public int x;
        public int y;
        public int z;
        public int color;

        public Vec3 pos() {
            return new Vec3(x + 0.5, y, z + 0.5);
        }

        public ResourceKey<Level> level() {
            ResourceLocation id = ResourceLocation.tryParse(dimension);
            return id == null ? Level.OVERWORLD : ResourceKey.create(Registries.DIMENSION, id);
        }

        public String initials() {
            StringBuilder letters = new StringBuilder();
            for (String word : name.strip().split("\\s+")) {
                if (!word.isEmpty() && letters.length() < 2) {
                    letters.appendCodePoint(word.codePointAt(0));
                }
            }
            return letters.isEmpty() ? "P" : letters.toString().toUpperCase(java.util.Locale.ROOT);
        }
    }

    private static List<Waypoint> all = new ArrayList<>();
    private static Path file;

    private Waypoints() {
    }

    /** Reads them, if that's not been done since they joined this world. */
    private static void read() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Path here = WorldFolder.of(minecraft).resolve("waypoints.json");
        if (here.equals(file)) {
            return;
        }
        file = here;
        all = new ArrayList<>();
        if (!Files.isRegularFile(here)) {
            return;
        }
        try {
            Waypoint[] kept = GSON.fromJson(Files.readString(here), Waypoint[].class);
            if (kept != null) {
                for (Waypoint one : kept) {
                    if (one != null && one.name != null && one.dimension != null && all.size() < MOST) {
                        all.add(one);
                    }
                }
            }
        } catch (IOException | JsonParseException e) {
            ReikoCars.LOGGER.warn("Couldn't read this world's waypoints, {}", here, e);
        }
    }

    private static void write() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(all));
        } catch (IOException e) {
            ReikoCars.LOGGER.warn("Couldn't keep this world's waypoints, {}", file, e);
        }
    }

    /** Those in {@code level}, the newest first. */
    public static List<Waypoint> in(ResourceKey<Level> level) {
        read();
        String here = level.location().toString();
        List<Waypoint> out = new ArrayList<>();
        for (Waypoint one : all) {
            if (one.dimension.equals(here)) {
                out.addFirst(one);
            }
        }
        return out;
    }

    public static Waypoint add(String name, ResourceKey<Level> level, Vec3 at) {
        read();
        Waypoint one = new Waypoint();
        String tidy = name.strip();
        one.name = tidy.length() > NAME ? tidy.substring(0, NAME) : tidy;
        one.dimension = level.location().toString();
        one.x = (int) Math.floor(at.x);
        one.y = (int) Math.floor(at.y);
        one.z = (int) Math.floor(at.z);
        one.color = COLORS[all.size() % COLORS.length];
        all.add(one);
        if (all.size() > MOST) {
            all.removeFirst();
        }
        write();
        return one;
    }

    public static void remove(Waypoint one) {
        read();
        all.remove(one);
        write();
    }

    /** They've left: another world has others. */
    static void forget() {
        file = null;
        all = new ArrayList<>();
    }
}
