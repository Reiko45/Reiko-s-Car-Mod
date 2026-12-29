package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Half;
import java.util.List;
import net.minecraft.client.CameraType;
import org.jetbrains.annotations.Nullable;

/** DEV ONLY: cars that have been chopped, stretched and made out of two: {@code ./gradlew runClient -Pshowcase=welding:shapes}. */
final class WeldingShowcase {
    private WeldingShowcase() {
    }

    private record Shape(String name, CarType type, int color, int chop, int stretch, @Nullable CarType rear, Half half) {
        Shape(String name, CarType type, int color, int chop, int stretch, @Nullable CarType rear) {
            this(name, type, color, chop, stretch, rear, Half.WHOLE);
        }

        Build build() {
            return Examples.of(type).painted(color).withWork(new Metalwork(new Form(chop, chop, stretch, half, rear), 0L, 0L));
        }
    }

    private static final List<Shape> SHAPES = List.of(
            new Shape("plain", CarType.MIDSIZE_FRAME, 0x2A5CAA, 0, 0, null),
            new Shape("chop_mid", CarType.MIDSIZE_FRAME, 0x2A5CAA, 5, 0, null),
            new Shape("chop_rod", CarType.HOT_ROD_FRAME, 0xA31D22, 4, 0, null),
            new Shape("chop_truck", CarType.PICKUP_FRAME, 0x3F6B57, 5, 0, null),
            new Shape("chop_van", CarType.VAN_FRAME, 0xD96C3F, 5, 0, null),
            new Shape("chop_sport", CarType.SPORT_FRAME, 0xF2B21B, 3, 0, null),
            new Shape("long_mid", CarType.MIDSIZE_FRAME, 0x202226, 0, 24, null),
            new Shape("long_micro", CarType.MICRO_FRAME, 0xE8E4DA, 0, 36, null),
            new Shape("long_truck", CarType.PICKUP_FRAME, 0x7A1F2B, 0, 12, null),
            new Shape("mix_pickup", CarType.MIDSIZE_FRAME, 0x5B2A86, 0, 0, CarType.PICKUP_FRAME),
            new Shape("mix_mini_truck", CarType.MICRO_FRAME, 0xD9480F, 0, 0, CarType.PICKUP_FRAME),
            new Shape("mix_limo", CarType.OFF_ROAD_FRAME, 0x1F4D36, 0, 0, CarType.LIMO_FRAME),
            new Shape("mix_trike", CarType.SPORT_FRAME, 0x2348C9, 0, 0, CarType.TRIKE_FRAME),
            new Shape("mix_buggy", CarType.BUGGY_FRAME, 0x80C71F, 0, 0, CarType.MIDSIZE_FRAME),
            new Shape("half_front", CarType.MIDSIZE_FRAME, 0x2A5CAA, 0, 0, null, Half.FRONT),
            new Shape("half_rear", CarType.PICKUP_FRAME, 0x3F6B57, 0, 0, null, Half.REAR));

    static void script(List<String> only) {
        if (only.isEmpty() || only.contains("shapes") || SHAPES.stream().anyMatch(shape -> only.contains(shape.name))) {
            shapes(only);
        }
        if (only.contains("riders")) {
            riders();
        }
    }

    /** Someone at the wheel under a lowered roof, from outside and through their own eyes. */
    private static void riders() {
        int t = 20;
        for (String name : List.of("plain", "chop_mid", "chop_rod", "chop_truck", "chop_sport")) {
            Shape shape = SHAPES.stream().filter(one -> one.name.equals(name)).findFirst().orElseThrow();
            double x = t;
            at(t, mc -> {
                mc.options.hideGui = true;
                server(mc, player -> {
                    player.serverLevel().setDayTime(5000);
                    player.getInventory().clearContent();
                    CustomCar car = custom(player.serverLevel(), shape.type, shape.build(), x, 0.0, 0.0F);
                    car.setColor(shape.color);
                    player.startRiding(car, true);
                });
            });
            for (int i = 0; i < 3; i++) {
                float turn = new float[] {-90.0F, 150.0F, 0.0F}[i];
                CameraType camera = i == 2 ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK;
                at(t + 12 + i * 8, mc -> {
                    mc.options.setCameraType(camera);
                    mc.player.setYRot(turn);
                    mc.player.setXRot(6.0F);
                });
                String view = List.of("side", "front", "own").get(i);
                at(t + 18 + i * 8, mc -> shot(mc, "weld_rider_" + name + "_" + view));
            }
            t += 40;
        }
        at(t + 5, mc -> mc.stop());
    }

    private static void shapes(List<String> only) {
        List<Shape> shapes = SHAPES.stream().filter(shape -> only.isEmpty() || only.contains("shapes") || only.contains(shape.name)).toList();
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 16.0, (i / 4 - 1) * 18.0};
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < shapes.size(); i++) {
                    double[] at = place.apply(i);
                    CustomCar car = custom(player.serverLevel(), shapes.get(i).type, shapes.get(i).build(), at[0], at[1], 0.0F);
                    car.setColor(shapes.get(i).color);
                    car.setPlate("RKO 427");
                }
            });
        });
        int t = 70;
        for (String view : List.of("1front", "2rear")) {
            for (int i = 0; i < shapes.size(); i++) {
                Shape shape = shapes.get(i);
                double[] at = place.apply(i);
                double far = Math.max(2.4, (shape.type.length + shape.stretch / 16.0) * 0.85);
                double side = view.endsWith("rear") ? -1.0 : 1.0;
                at(t, mc -> aim(mc, at[0], -60.0 + shape.type.height * 0.45, at[1], far * 0.78, far * 0.28, side * far * 0.62));
                at(t + 8, mc -> shot(mc, "weld_" + shape.name + "_" + view));
                t += 9;
            }
        }
        at(t + 5, mc -> mc.stop());
    }
}
