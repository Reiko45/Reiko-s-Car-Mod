package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.service.Fault;
import com.reiko.cars.service.Plug;
import com.reiko.cars.service.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.CameraType;

/** DEV ONLY: custom cars being serviced: {@code ./gradlew runClient -Pshowcase=service}, or service:hoods and some frames' names. */
final class ServiceShowcase {
    private ServiceShowcase() {
    }

    static void script(List<String> only) {
        String one = only.isEmpty() ? "hoods" : only.getFirst();
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        switch (one) {
            case "engines" -> engines(only.subList(1, only.size()));
            default -> hoods(only.size() < 2 ? List.of() : only.subList(1, only.size()));
        }
    }

    // ---------------------------------------------------------------- every kind of hood, up

    private static void hoods(List<String> names) {
        List<CarType> types = new ArrayList<>();
        for (CarType type : CarType.values()) {
            if (type.isCustom() && !type.isBike() && (names.isEmpty() || names.contains(type.name().toLowerCase(Locale.ROOT).replace("_frame", "")))) {
                types.add(type);
            }
        }
        at(22, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < types.size(); i++) {
                    CarType type = types.get(i);
                    CustomCar car = custom(player.serverLevel(), type, Examples.of(type), i * 14.0, 0.0, 0.0F);
                    car.setColor(Examples.color(type));
                    car.openings().hood(true);
                }
            });
        });
        for (int i = 0; i < types.size(); i++) {
            double x = i * 14.0;
            CarType type = types.get(i);
            double nose = type.length / 2.0;
            int t = 40 + i * 22;
            at(t, mc -> aim(mc, x, -60.0 + type.height * 0.5, nose * 0.62, 2.3, 1.25 + type.height * 0.2, 2.5 + nose * 0.25));
            at(t + 10, mc -> shot(mc, "service_hood_" + type.id() + "_1"));
            at(t + 11, mc -> aim(mc, x, -60.0 + type.height * 0.45, nose * 0.6, -1.9, 1.6 + type.height * 0.12, 0.9));
            at(t + 21, mc -> shot(mc, "service_hood_" + type.id() + "_2"));
        }
        at(46 + types.size() * 22, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- engines close up, with what shows on them

    /** Each of {@code ids} (or a few) in a pickup, some plugs out, its battery corroded; from over the fender and from right above. */
    private static void engines(List<String> ids) {
        List<String> all = ids.isEmpty() ? List.of("engine_i4", "engine_i6", "engine_v6", "engine_v8", "engine_flat4", "engine_rotary", "engine_v12", "engine_diesel_i6") : ids;
        at(22, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Build build = Examples.of(CarType.PICKUP_FRAME).with(PartSlot.ENGINE, Fitted.tight(CustomParts.get(all.get(i))));
                    CustomCar car = custom(player.serverLevel(), CarType.PICKUP_FRAME, build, i * 14.0, 0.0, 0.0F);
                    car.openings().hood(true);
                    car.setService(Service.NEW.withPlug(1, Plug.NONE).withPlug(0, new Plug(Plug.Kind.IRIDIUM, 1.0F)).withFault(Fault.TERMINALS, true));
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            double x = i * 14.0;
            String name = all.get(i);
            int t = 44 + i * 22;
            at(t, mc -> aim(mc, x + 0.1, -58.9, 1.45, 1.15, 0.95, 0.5));
            at(t + 10, mc -> shot(mc, "service_" + name + "_1"));
            at(t + 11, mc -> aim(mc, x, -58.9, 1.45, 0.02, 1.35, 0.5));
            at(t + 21, mc -> shot(mc, "service_" + name + "_2"));
        }
        at(50 + all.size() * 22, mc -> mc.stop());
    }
}
