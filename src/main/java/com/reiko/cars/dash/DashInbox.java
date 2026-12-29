package com.reiko.cars.dash;

import com.reiko.cars.network.ContactsPayload;
import com.reiko.cars.network.PhonePayload;
import com.reiko.cars.network.PhoneTextPayload;
import com.reiko.cars.network.PlacePayload;
import java.util.function.Consumer;

/** Where news from the server for a dash screen goes on a client, which puts what draws it here. (A server has nothing to.) */
public final class DashInbox {
    public static Consumer<PhonePayload> phone = payload -> {
    };
    public static Consumer<PhoneTextPayload> text = payload -> {
    };
    public static Consumer<ContactsPayload> contacts = payload -> {
    };
    /** The car they're in has hit something, with its dashcam running. */
    public static Consumer<com.reiko.cars.car.CarEntity> crash = car -> {
    };
    public static Consumer<PlacePayload> place = payload -> {
    };

    private DashInbox() {
    }
}
