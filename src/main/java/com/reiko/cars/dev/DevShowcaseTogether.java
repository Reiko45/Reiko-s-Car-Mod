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
            if (no != null && !name.startsWith("module") && !name.startsWith("tire")) {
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
                    if (stripes != null && stripes[i] != null) {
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
                    rod("lead_sled", "electric_sled", "HOOD INTAKE EXHAUST EXHAUST_TIPS IGNITION ALTERNATOR ENGINE FUEL_TANK TRANSMISSION SUBWOOFER",
                            "engine_electric transmission_single pack_floor bms_smart module_iron cooler_fan port_home pumps_quad hood_peaked"),
                    rod("deuce_coupe", "no engine", "HOOD INTAKE EXHAUST TRANSMISSION ENGINE", "hood_louvered"),
            };
            t = look(row(t, rods, new String[] {"highboy_frame", "lakes_roadster", "highboy_frame", "lowrider_frame", "lead_sled", "deuce_coupe"}, 5.0, true) + 14, "mix_rods", rods.length, 5.0, -59.3, 3.7);
            double[][] near = { // x, y, z of what to look at, and from how far off
                    {-12.5, -59.4, -0.4, -2.0, 0.7, -1.4}, {-7.5, -59.4, -0.9, -1.5, 0.8, -1.2}, {-2.5, -59.5, -0.8, -1.7, 0.5, -1.0}, {2.5, -59.2, -1.4, -1.6, 1.3, -1.5},
                    {2.5, -59.2, 2.6, -1.0, 1.5, 1.3}, {7.5, -59.2, -1.3, -1.6, 1.3, -1.5}, {7.5, -59.2, 2.6, 1.0, 1.5, 1.3}, {2.5, -59.4, 0.9, -2.6, 0.4, 0.3}};
            for (int i = 0; i < near.length; i++) {
                double[] at = near[i];
                int n = i;
                at(t, mc -> aim(mc, at[0], at[1], at[2], at[3], at[4], at[5]));
                at(t + 8, mc -> shot(mc, "mix_near_" + n));
                t += 9;
            }
        }
        if (only.contains("homes")) {
            Examples.Wild van = Examples.home("camper_van");
            Examples.Wild taco = Examples.home("taco_truck");
            Examples.Wild bus = Examples.home("skoolie");
            One[] homes = {
                    mix("electric van", van.type(), van.build(), van.color(), "HOOD INTAKE EXHAUST IGNITION ALTERNATOR ENGINE FUEL_TANK TRANSMISSION",
                            "engine_electric_dual transmission_single pack_floor bms_smart module_lithium port_fast climate_auto wiper_winter pumps_double rescue_stretcher rescue_first_aid"),
                    mix("hybrid tacos", taco.type(), taco.build(), taco.color(), "", "assist_hubs hybrid_lithium radiator_desert lightbar_tow graphics_tow tire_snow pumps_double"),
                    mix("skoolie", bus.type(), bus.build(), bus.color(), "", "assist_axle hybrid_plugin port_home rescue_first_aid climate_auto rescue_life_support"),
            };
            t = look(row(t, homes, null, 7.0, true) + 14, "mix_homes", homes.length, 7.0, -58.9, 6.5);
            double[][] near = {{-7.0, -59.0, 0.2, 0.3, 0.9, 3.3}, {0.0, -58.6, 0.2, 0.3, 0.7, 3.8}, {7.0, -58.6, 0.0, 0.0, 0.8, 5.2}, {-7.0, -59.9, 0.5, -2.6, 0.15, 0.6}, {-7.0, -59.9, 0.5, 2.6, 0.15, 0.6}};
            for (int i = 0; i < near.length; i++) {
                double[] at = near[i];
                int n = i;
                at(t, mc -> aim(mc, at[0], at[1], at[2], at[3], at[4], at[5]));
                at(t + 8, mc -> shot(mc, "mix_inside_" + n));
                t += 9;
            }
        }
        if (only.contains("hero")) {
            One[] duty = {
                    rod("t_bucket", "bucket brigade", "", "pumper_skid gun_bumper siren_hand graphics_fire"),
                    plain(CarType.HIGHBOY_FRAME, "patrol", "", "lightbar_patrol siren_rumbler radar_plates graphics_police bumper_front_push"),
                    plain(CarType.LOWRIDER_FRAME, "sled", "", "lightbar_vee siren_two_tone rescue_first_aid graphics_rescue"),
                    rod("lead_sled", "patrol sled", "", "lightbar_visor siren_growler radar_gun graphics_police"),
            };
            t = row(t, duty, new String[] {"t_bucket", null, null, null}, 3.3, false) + 14;
            at(t, mc -> aim(mc, 0.1, -59.7, -0.4, -2.4, 1.2, -6.0));
            at(t + 10, mc -> shot(mc, "mix_hero_duty"));
            t += 12;
            Examples.Wild van = Examples.home("camper_van");
            Examples.Wild taco = Examples.home("taco_truck");
            One[] homes = {
                    mix("hybrid tacos", taco.type(), taco.build(), taco.color(), "HOOD", "hood_louvered assist_hubs hybrid_lithium graphics_tow tire_snow"),
                    mix("electric van", van.type(), van.build(), van.color(), "HOOD INTAKE EXHAUST IGNITION ALTERNATOR ENGINE FUEL_TANK TRANSMISSION",
                            "engine_electric_dual transmission_single pack_floor bms_smart module_lithium port_fast climate_auto wiper_winter rescue_first_aid hood_cowl"),
                    rod("lakes_roadster", "electric", "INTAKE EXHAUST IGNITION ALTERNATOR RADIATOR HOOD ENGINE FUEL_TANK TRANSMISSION",
                            "engine_electric_dual transmission_single pack_skateboard bms_race module_race cooler_plate port_ring"),
            };
            t = row(t, homes, new String[] {null, null, "lakes_roadster"}, 3.9, false) + 14;
            at(t, mc -> aim(mc, -0.2, -59.4, -0.4, 2.2, 1.3, -5.6));
            at(t + 10, mc -> shot(mc, "mix_hero_electric"));
            t += 12;
        }
        if (only.contains("storm")) { // in Terrain and Weather's (-PweatherMod): a blizzard, and a tornado that takes the light ones
            Examples.Wild taco = Examples.home("taco_truck");
            Examples.Wild bus = Examples.home("skoolie");
            One[] out = {
                    rod("t_bucket", "bucket brigade", "", "pumper_skid gun_bumper siren_hand graphics_fire"),
                    plain(CarType.HIGHBOY_FRAME, "patrol", "", "lightbar_patrol siren_rumbler graphics_police"),
                    mix("tacos", taco.type(), taco.build(), taco.color(), "", "graphics_tow"),
                    mix("skoolie", bus.type(), bus.build(), bus.color(), "", "wiper_winter"),
            };
            t = row(t, out, null, 4.5, false);
            at(t, mc -> server(mc, player -> {
                WeatherShowcase.say(player, "rweather storms clear", "rweather season winter", "rweather set blizzard 600");
                CARS.forEach(car -> car.climate().setClimate(com.reiko.cars.climate.Glass.Climate.WARM));
            }));
            at(t + 120, mc -> aim(mc, 0.0, -59.3, -0.4, -2.2, 1.5, -6.4));
            at(t + 160, mc -> shot(mc, "mix_storm_blizzard"));
            at(t + 161, mc -> server(mc, player -> WeatherShowcase.say(player, "rweather set overcast 600", "rweather season summer")));
            t += 230;
            at(t, mc -> server(mc, player -> WeatherShowcase.say(player, "rweather tornado 0 -60 5 ef3",
                    "execute as @e[type=reikos_weather:tornado] run data merge entity @s {Age:1000,Lifetime:2000,Intensity:3.0f}")));
            at(t, mc -> aim(mc, 0.0, -57.5, 0.0, -6.0, 3.0, -16.0));
            for (int i = 0; i <= 160; i += 20) {
                int now = i;
                at(t + i, mc -> server(mc, player -> CARS.forEach(car -> ReikoCars.LOGGER.info("Showcase: +{}: {} of {} kg at {} flying {} body {}", now, car.carType().id(),
                        Math.round(car.mass()), car.position(), car.blown().isAloft(), car.condition().body()))));
                at(t + i + 1, mc -> shot(mc, "mix_storm_tornado_" + now));
            }
            t += 164;
            at(t, mc -> server(mc, player -> WeatherShowcase.say(player, "kill @e[type=reikos_weather:tornado]", "rweather set clear 600")));
        }
        if (only.contains("up")) { // the ornaments, with the hoods up
            One[] up = {plain(CarType.LOWRIDER_FRAME, "sled", "", "graphics_rescue"), rod("lead_sled", "patrol sled", "", "graphics_police"), rod("deuce_coupe", "coupe", "HOOD", "hood_louvered horn_air graphics_tow")};
            t = row(t, up, null, 5.0, true) + 14;
            for (int i = 0; i < up.length; i++) {
                double x = (i - 1) * 5.0;
                int n = i;
                at(t, mc -> aim(mc, x, -59.2, -1.9, -1.0, 0.7, -1.5));
                at(t + 8, mc -> shot(mc, "mix_up_" + n));
                t += 9;
            }
        }
        if (only.contains("shut")) {
            One[] shut = {
                    plain(CarType.LOWRIDER_FRAME, "sled", "", "lightbar_vee siren_two_tone rescue_first_aid graphics_rescue wiper_heavy climate_auto"),
                    plain(CarType.HIGHBOY_FRAME, "patrol", "", "lightbar_patrol siren_rumbler radar_plates graphics_fire bumper_front_push climate_ac wiper_chrome"),
                    rod("lead_sled", "patrol sled", "", "lightbar_visor siren_growler radar_gun graphics_police bumper_front_push climate_swamp wiper_winter"),
                    rod("rat_rod", "fire rod", "", "lightbar_rotators siren_two_tone horn_air graphics_fire"),
                    rod("t_bucket", "bucket brigade", "", "pumper_skid gun_bumper siren_hand graphics_fire"),
            };
            t = row(t, shut, null, 5.0, false) + 14;
            for (int i = 0; i < shut.length; i++) {
                double x = (i - 2) * 5.0;
                int n = i;
                at(t, mc -> aim(mc, x, -59.3, -0.4, -1.7, 1.0, -2.0));
                at(t + 8, mc -> shot(mc, "mix_shut_front_" + n));
                at(t + 9, mc -> aim(mc, x, -59.3, 0.8, 2.0, 0.9, 2.4));
                at(t + 17, mc -> shot(mc, "mix_shut_back_" + n));
                t += 18;
                if (i > 0) { // where the antenna and the horns stand, on a car with nothing over its engine
                    at(t, mc -> aim(mc, x + 0.55, -59.1, -0.6, 0.9, 0.7, -1.2));
                    at(t + 8, mc -> shot(mc, "mix_foot_antenna_" + n));
                    at(t + 9, mc -> aim(mc, x - 0.55, -59.1, -0.6, -0.9, 0.7, -1.2));
                    at(t + 17, mc -> shot(mc, "mix_foot_siren_" + n));
                    t += 18;
                }
            }
        }
        int end = t;
        at(end + 5, mc -> mc.stop());
    }
}
