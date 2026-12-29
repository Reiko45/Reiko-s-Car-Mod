package com.reiko.cars.security;

import com.reiko.cars.network.FobPayload;
import com.reiko.cars.network.HotwirePayload;
import com.reiko.cars.network.LockPickPayload;
import java.util.function.Consumer;

/** Where news from the server about keys, locks and wires goes on a client, which puts its screens here. (A server has none.) */
public final class SecurityInbox {
    public static Consumer<FobPayload> fob = payload -> {
    };
    public static Consumer<LockPickPayload> lock = payload -> {
    };
    public static Consumer<HotwirePayload> wires = payload -> {
    };

    private SecurityInbox() {
    }
}
