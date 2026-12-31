package com.reiko.cars.client.plan;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Blueprint;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * The cars this player's planned, kept in the game's folder in reikocars/plans.txt, a blueprint's code to a line: they're theirs in every world
 * and on every server, and a line can be sent to a friend as it is. The last one worked on comes first.
 */
public final class Plans {
    /** How many are kept: the oldest go first. */
    public static final int MOST = 60;

    private static List<Blueprint> plans;

    private Plans() {
    }

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("reikocars").resolve("plans.txt");
    }

    public static List<Blueprint> all() {
        if (plans == null) {
            plans = new ArrayList<>();
            try {
                if (Files.exists(file())) {
                    for (String line : Files.readAllLines(file())) {
                        Blueprint plan = line.isBlank() ? null : Blueprint.read(line).blueprint();
                        if (plan != null && !plan.isTrailer()) {
                            plans.add(plan);
                        }
                    }
                }
            } catch (IOException | RuntimeException e) {
                ReikoCars.LOGGER.warn("Couldn't read the plans in {}", file(), e);
            }
        }
        return List.copyOf(plans);
    }

    /** Keeps {@code now} in place of {@code before}, or besides the others if that's null or gone. */
    public static void keep(@org.jetbrains.annotations.Nullable Blueprint before, Blueprint now) {
        all();
        plans.remove(before);
        plans.remove(now);
        plans.addFirst(now);
        while (plans.size() > MOST) {
            plans.removeLast();
        }
        save();
    }

    public static void forget(Blueprint plan) {
        all();
        plans.remove(plan);
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(file().getParent());
            Path fresh = file().resolveSibling("plans.txt.new");
            Files.write(fresh, plans.stream().map(Blueprint::code).toList());
            Files.move(fresh, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't keep the plans in {}", file(), e);
        }
    }
}
