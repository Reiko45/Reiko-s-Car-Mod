package com.reiko.cars.dev;

import com.reiko.cars.ReikoCars;
import java.util.List;
import java.util.Locale;
import net.minecraft.gametest.framework.GameTestRegistry;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/** DEV ONLY: runs some of the game tests and not all: {@code ./gradlew runGameTestServer -Ptests=serviceiskept,anoilchange} (any part of their names will do). */
@EventBusSubscriber(modid = ReikoCars.MODID)
final class DevTests {
    private static final String ONLY = System.getProperty("reikocars.tests", "");

    private DevTests() {
    }

    /** (The server has them all by now, but hasn't sorted them into batches.) */
    @SubscribeEvent
    static void beforeTheyRun(AddReloadListenerEvent event) {
        if (!ONLY.isEmpty()) {
            List<String> names = List.of(ONLY.toLowerCase(Locale.ROOT).split(","));
            GameTestRegistry.getAllTestFunctions().removeIf(test -> names.stream().noneMatch(test.testName().toLowerCase(Locale.ROOT)::contains));
        }
    }
}
