package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** One idea's parts on another idea's cars: ./gradlew runClient -Pshowcase=together (or together:rods, homes). */
final class DevShowcaseTogether {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseTogether() {
    }

    private record One(String id, CarType type, Build build, int color) {
    }

    /** {@code from} without {@code off}, and with {@code on}, each said to fit or not. */
    private static One mix(String id, CarType type, Build from, int color, String off, String on) {
        FrameKind frame = FrameKind.of(type);
        Build build = from;
        for (String slot : off.split(" ")) {
            if (!slot.isEmpty()) {
                build = build.without(PartSlot.valueOf(slot));
            }
        }
        for (String name : on.split(" ")) {
            CustomPart part = CustomParts.get(name);
            Component no = Component.literal("no slot");
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (build.has(slot) && !name.startsWith("module")) {
                    build = build.without(slot);
                }
                no = build.has(slot) ? Component.literal("full") : Assembly.refusal(frame, build, slot, part);
                if (no == null) {
                    build = build.with(slot, Fitted.tight(part));
                    if (!name.startsWith("module") && !name.startsWith("tire")) {
                        break;
                    }
                }
            }
            if (no != null && !name.startsWith("module")) {
                ReikoCars.LOGGER.info("Showcase: {} won't take {}: {}", id, name, no.getString());
            }
        }
        return new One(id, type, build, color);
    }

    private static One rod(String of, String id, String off, String on) {
        Examples.Wild rod = Examples.rod(of);
        return mix(id, rod.type(), rod.build(), rod.color(), off, on);
    }

    private static One plain(CarType type, String id, String off, String on) {
        return mix(id, type, Examples.of(type), Examples.color(type), off, on);
    }

    private static int row(int t, One[] cars, String[] stripes, double apart, boolean open) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -20; x <= 20; x++) {
                    for (int z = -9; z <= 9; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < cars.length; i++) {
                    CustomCar car = custom(level, cars[i].type, cars[i].build, (i - (cars.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setColor(cars[i].color);
                    if (stripes != null) {
                        car.setStripes(Examples.stripes(stripes[i]));
                    }
                    CARS.add(car);
                }
            });
        });
        at(t + 4, mc -> server(mc, player -> CARS.forEach(car -> {
            ReikoCars.LOGGER.info("Showcase: {} tall, runs {}, problems {}", car.standsTall(), car.stats().canRun(), car.stats().problems.stream().map(problem -> problem.where().getString() + " " + problem.reason()).toList());
            for (Opens what : new Opens[] {Opens.HOOD, Opens.TRUNK}) {
                if (open && car.openings().has(what)) {
                    car.openings().show(what, true);
                }
            }
        })));
        return t + 5;
    }

    private static int look(int t, String name, int count, double apart, double y, double back) {
        for (int i = 0; i < count; i++) {
            double x = (i - (count - 1) / 2.0) * apart;
            int n = i;
            at(t, mc -> aim(mc, x, y, 0.2, -2.4, 1.3, -back));
            at(t + 8, mc -> shot(mc, name + "_front_" + n));
            at(t + 9, mc -> aim(mc, x, y, 0.8, 2.4, 1.4, back));
            at(t + 17, mc -> shot(mc, name + "_back_" + n));
            t += 18;
        }
        return t;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1).split(",")) : List.of("rods", "homes");
        int t = 20;
        if (only.contains("rods")) {
            One[] rods = {
                    plain(CarType.HIGHBOY_FRAME, "patrol", "", "lightbar_gumball siren_growler radar_gun graphics_police bumper_front_push climate_heater wiper_single"),
                    rod("lakes_roadster", "electric", "INTAKE EXHAUST IGNITION ALTERNATOR RADIATOR HOOD ENGINE FUEL_TANK TRANSMISSION",
                            "engine_electric_dual transmission_single pack_skateboard bms_race module_race cooler_plate port_ring"),
                    plain(CarType.HIGHBOY_FRAME, "hybrid", "HOOD", "assist_axle hybrid_plugin port_fast climate_swamp tire_snow"),
                    plain(CarType.LOWRIDER_FRAME, "sled", "", "lightbar_vee siren_two_tone rescue_first_aid graphics_rescue wiper_heavy climate_auto"),
                    rod("lead_sled", "electric_sled", "INTAKE EXHAUST EXHAUST_TIPS IGNITION ALTERNATOR ENGINE FUEL_TANK TRANSMISSION SUBWOOFER",
                            "engine_electric transmission_single pack_floor bms_smart module_iron cooler_fan port_home pumps_quad"),
            };
            t = look(row(t, rods, new String[] {"highboy_frame", "lakes_roadster", "highboy_frame", "lowrider_frame", "lead_sled"}, 5.0, true) + 14, "mix_rods", rods.length, 5.0, -59.3, 3.7);
        }
        if (only.contains("homes")) {
            Examples.Wild van = Examples.home("camper_van");
            Examples.Wild taco = Examples.home("taco_truck");
            Examples.Wild bus = Examples.home("skoolie");
            One[] homes = {
                    mix("electric van", van.type(), van.build(), van.color(), "INTAKE EXHAUST IGNITION ALTERNATOR ENGINE FUEL_TANK TRANSMISSION",
                            "engine_electric_dual transmission_single pack_floor bms_smart module_lithium port_fast climate_auto wiper_winter pumps_double rescue_stretcher rescue_first_aid"),
                    mix("hybrid tacos", taco.type(), taco.build(), taco.color(), "", "assist_hubs hybrid_lithium radiator_desert lightbar_tow graphics_tow tire_snow pumps_double"),
                    mix("skoolie", bus.type(), bus.build(), bus.color(), "", "assist_axle hybrid_plugin port_home rescue_first_aid climate_auto rescue_life_support"),
            };
            t = look(row(t, homes, null, 7.0, true) + 14, "mix_homes", homes.length, 7.0, -58.9, 6.5);
        }
        int end = t;
        at(end + 5, mc -> mc.stop());
    }
}
