package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.EngravingPattern;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.Plating.Metal;
import com.reiko.cars.plating.Plating.Sheen;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;

/** DEV ONLY: plated parts and cared-for cars: {@code ./gradlew runClient -Pshowcase=plating:cars}. */
final class PlatingShowcase {
    private PlatingShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("cars") : only) {
            t = switch (one) {
                default -> cars(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static Engraving engraved(String pattern, Engraving.Place place, Engraving.Fill fill, DyeColor enamel, String words) {
        return Engraving.PLAIN.withPattern(EngravingPattern.ready(pattern)).withPlace(place).withFill(fill, enamel).withWords(words).withCut(96);
    }

    /** {@code type}'s example with everything that can be plated plated. */
    static Build plated(CarType type, Plating plating) {
        Build build = Examples.of(type);
        for (PartSlot slot : build.slots()) {
            if (Platable.takes(build.part(slot))) {
                build = build.with(slot, build.get(slot).withPlating(plating));
            }
        }
        return build;
    }

    private static int cars(int t) {
        CarType[] types = {CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME, CarType.CHOPPER_FRAME};
        Plating[] platings = {
            new Plating(Metal.CHROME, Sheen.MIRROR, 97, 96, Metal.GOLD, engraved("scrolls", Engraving.Place.ALL_OVER, Engraving.Fill.INK, DyeColor.RED, "")),
            new Plating(Metal.BLACK_CHROME, Sheen.MIRROR, 95, 94, Metal.GOLD, engraved("flames", Engraving.Place.BAND, Engraving.Fill.GOLD, DyeColor.RED, "")),
            new Plating(Metal.GOLD, Sheen.SATIN, 95, 90, null, engraved("web", Engraving.Place.ONCE, Engraving.Fill.ENAMEL, DyeColor.RED, "REIKO")),
            new Plating(Metal.CHROME, Sheen.MIRROR, 97, 97, null, null)};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                for (int i = 0; i < types.length; i++) {
                    custom(player.serverLevel(), types[i], plated(types[i], platings[i]), 30.0 + i * 12.0, 0.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < types.length; i++) {
            double x = 30.0 + i * 12.0;
            int now = t + 6 + i * 24;
            CarType type = types[i];
            at(now, mc -> aim(mc, x, -59.4, 0.0, type.width / 2.0 + 1.5, 0.5, -type.length * 0.5));
            at(now + 11, mc -> shot(mc, "plated_" + type.id()));
            at(now + 12, mc -> aim(mc, x, -59.4, -type.length * 0.3, 0.9, 0.35, -1.7));
            at(now + 22, mc -> shot(mc, "plated_" + type.id() + "_close"));
        }
        return t + 6 + types.length * 24;
    }
}
