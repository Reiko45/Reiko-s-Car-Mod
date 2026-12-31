package com.reiko.cars.key;

import com.reiko.cars.network.KeyCarsPayload;
import com.reiko.cars.network.ValetsPayload;
import java.util.function.Consumer;

/** Where news from the server about cars at a Key Bench, and valet keys, goes on a client, which puts its screens here. (A server has none.) */
public final class KeyBenchNews {
    public static Consumer<KeyCarsPayload> cars = payload -> {
    };
    public static Consumer<ValetsPayload> valets = payload -> {
    };

    private KeyBenchNews() {
    }
}
