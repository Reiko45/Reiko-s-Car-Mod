package com.reiko.cars.service;

import com.reiko.cars.car.CarEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;

/** Posted on NeoForge's event bus, on the server, when somebody's finished a job of servicing on a car by hand: an oil change, new brake pads, a new belt and so on. */
public final class CarServicedEvent extends Event {
    private final CarEntity car;
    private final ServerPlayer player;
    private final Component job;

    public CarServicedEvent(CarEntity car, ServerPlayer player, Component job) {
        this.car = car;
        this.player = player;
        this.job = job;
    }

    public CarEntity car() {
        return car;
    }

    /** Who did it. */
    public ServerPlayer player() {
        return player;
    }

    /** What they did, as a player reads it: "Oil change", "New belt". */
    public Component job() {
        return job;
    }
}
