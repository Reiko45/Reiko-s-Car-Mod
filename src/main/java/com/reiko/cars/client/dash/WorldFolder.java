package com.reiko.cars.client.dash;

import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.level.storage.LevelResource;

/** Where this player's own map and waypoints of the world they're in are kept: in the game's folder, under reikocars/maps. */
final class WorldFolder {
    private WorldFolder() {
    }

    static Path of(Minecraft minecraft) {
        String name;
        if (minecraft.getSingleplayerServer() != null) {
            Path world = minecraft.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
            name = "world_" + (world == null ? "unnamed" : world);
        } else {
            ServerData server = minecraft.getCurrentServer();
            name = "server_" + (server == null ? "unknown" : server.ip);
        }
        return minecraft.gameDirectory.toPath().resolve("reikocars").resolve("maps").resolve(tidy(name));
    }

    static String tidy(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_").replaceAll("\\.+", ".");
    }
}
