package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.turnHead;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.climate.ClimateKeys;
import com.reiko.cars.client.offroad.OffRoadKeys;
import com.reiko.cars.climate.Chains;
import com.reiko.cars.climate.Glass;
import com.reiko.cars.climate.Season;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** DEV ONLY: the seasons, and what they do to cars: {@code ./gradlew runClient -Pshowcase=weather[:frost,fog,mud,wipers,chains,units,winter,desert,bridge,cars,items]}, and with {@code -PweatherMod} weather:glaze,hail,sand,blizzard,gale,twister; with {@code -PsereneSeasons} weather:serene_winter,serene_fall,serene_wet. */
final class WeatherShowcase {
    private static CarEntity car;

    private WeatherShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> server(mc, player -> {
            CarsConfig.SEASONS.set(Season.Rule.SPRING);
            player.serverLevel().setDayTime(4000);
            player.getInventory().clearContent();
        }));
        int t = 40;
        for (String each : only.isEmpty() ? List.of("frost", "fog", "mud", "wipers", "chains", "units", "winter", "desert", "bridge", "cars", "items") : only) {
            t = switch (each) {
                case "frost" -> frost(t);
                case "fog" -> fog(t);
                case "mud" -> mud(t);
                case "wipers", "wiping" -> wipers(t, each.equals("wiping"));
                case "chains" -> chains(t);
                case "units" -> units(t);
                case "winter" -> winter(t);
                case "desert" -> desert(t);
                case "bridge" -> bridge(t);
                case "cars" -> cars(t);
                case "items" -> items(t);
                case "glaze", "hail", "sand", "blizzard", "twister", "gale" -> shared(t, each);
                case "thrown" -> thrown(t);
                case "serene_winter", "serene_fall", "serene_wet" -> serene(t, each);
                default -> throw new IllegalArgumentException(each);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    // ---- putting things there ----

    private static void ground(ServerLevel level, int x0, int z0, int x1, int z1, int y, BlockState state) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                level.setBlock(new BlockPos(x, y, z), state, 2);
            }
        }
    }

    private static void sky(ServerPlayer player, Season.Rule season, long time, boolean falling) {
        CarsConfig.SEASONS.set(season);
        ServerLevel level = player.serverLevel();
        level.setDayTime(time);
        level.setWeatherParameters(falling ? 0 : 6000, falling ? 6000 : 0, falling, false);
        // (All at once, not over five seconds: the client's told of that by itself.)
        level.setRainLevel(falling ? 1.0F : 0.0F);
        player.connection.send(new ClientboundGameEventPacket(falling ? ClientboundGameEventPacket.START_RAINING : ClientboundGameEventPacket.STOP_RAINING, 0.0F));
        player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, falling ? 1.0F : 0.0F));
    }

    /** "sedan", "cruiser_frame+climate_swamp+radiator_desert", or one of the finished ones by its name. */
    static CarEntity put(ServerLevel level, String which, double x, double z, float yaw) {
        String[] with = which.split("\\+");
        for (Examples.Wild wild : Examples.weathered()) {
            if (wild.id().equals(with[0])) {
                CarEntity made = custom(level, wild.type(), fitted(FrameKind.of(wild.type()), wild.build(), with), x, z, yaw);
                made.setColor(wild.color());
                return made;
            }
        }
        for (CarType type : CarType.values()) {
            if (type.isCustom() && type.id().equals(with[0])) {
                return custom(level, type, fitted(FrameKind.of(type), Examples.of(type), with), x, z, yaw);
            }
        }
        CarType type = java.util.Arrays.stream(CarType.PRESETS).filter(each -> each.id().equals(which)).findFirst().orElseThrow();
        CarEntity made = ModEntities.car(type).create(level);
        made.moveTo(x, -60.0, z, yaw, 0.0F);
        made.setFuel(type.tankCapacity());
        level.addFreshEntity(made);
        return made;
    }

    private static Build fitted(FrameKind frame, Build build, String[] with) {
        for (int i = 1; i < with.length; i++) {
            CustomPart part = CustomParts.get(with[i]);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                build = frame.takes(slot, part) ? build.with(slot, Fitted.tight(part).withColor(part.factoryColor())) : build;
            }
        }
        return build;
    }

    /** Puts the player at the wheel of {@code which}, and does {@code then} to it. */
    private static void drive(Minecraft mc, String which, double x, double z, float yaw, CameraType camera, Consumer<CarEntity> then) {
        keys(mc, "");
        mc.options.hideGui = false;
        mc.options.setCameraType(camera);
        server(mc, player -> {
            player.stopRiding();
            if (car != null) {
                car.discard();
            }
            car = put(player.serverLevel(), which, x, z, yaw);
            player.startRiding(car, true);
            then.accept(car);
        });
    }

    /** Turns it, and does without the hint about getting out. */
    private static void head(Minecraft mc, float yaw, float pitch) {
        turnHead(mc, yaw, pitch);
        mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.empty(), false);
    }

    private static void out(Minecraft mc) {
        keys(mc, "");
        mc.options.hideGui = true;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        server(mc, player -> {
            player.stopRiding();
            if (car != null) {
                car.discard();
                car = null;
            }
        });
    }

    private static void keys(Minecraft mc, String keys) {
        mc.options.keyUp.setDown(keys.contains("w"));
        mc.options.keyDown.setDown(keys.contains("s"));
        for (KeyMapping key : ClimateKeys.KEYS) {
            boolean down = keys.contains(key == ClimateKeys.WIPERS ? "^" : "`");
            if (down && !key.isDown()) {
                KeyMapping.click(key.getKey());
            }
            key.setDown(down);
        }
    }

    /** Whatever it's doing about its windows, it stays like this. */
    private static void hold(int from, int to, float fog, float frost, float mess, float rest) {
        for (int t = from; t < to; t++) {
            at(t, mc -> server(mc, player -> {
                if (car != null) {
                    car.climate().set(fog, frost, mess, rest);
                }
            }));
        }
    }

    private static void note(int t, String what) {
        at(t, mc -> {
            CarEntity ours = OffRoadKeys.driving(mc);
            if (ours != null) {
                ReikoCars.LOGGER.info("Weather {}: z {} pace {}, air {} (server {}), {} wiping {}, tires {}, chains {}, heat {} coolant {}, road {}", what, String.format("%.1f", ours.getZ()),
                        String.format("%.3f", ours.pace()), ours.climate().air(), car == null ? 0.0F : car.climate().air(), ours.climate().glass(), ours.climate().isWiping(),
                        String.format("%.2f", ours.climate().tires()), ours.chains(), ours instanceof CustomCar made ? made.heat() : 0.0F, ours instanceof CustomCar made ? made.coolant() : 0.0F,
                        com.reiko.cars.weather.RoadWeather.at(ours));
            }
        });
    }

    // ---- windows ----

    /** A cold morning: frosted over, half scraped, and from inside. */
    private static int frost(int t) {
        at(t, mc -> {
            out(mc);
            server(mc, player -> {
                sky(player, Season.Rule.WINTER, 1500, false);
                ground(player.serverLevel(), -14, -10, 14, 12, -61, Blocks.SNOW_BLOCK.defaultBlockState());
                put(player.serverLevel(), "sedan", -3.0, 0.0, 0.0F).climate().set(0.0F, 1.0F, 0.0F, 0.0F);
                put(player.serverLevel(), "midsize_frame+wiper_chrome", 3.0, 0.0, 0.0F).climate().set(0.0F, 0.45F, 0.0F, 0.0F);
            });
        });
        at(t + 4, mc -> aim(mc, 0.0, -59.2, 0.8, 0.0, 2.0, 5.6));
        at(t + 24, mc -> shot(mc, "weather_frost_two"));
        at(t + 25, mc -> aim(mc, -3.0, -58.9, 0.8, 0.3, 0.8, 2.6));
        at(t + 32, mc -> shot(mc, "weather_frost_near"));
        at(t + 34, mc -> drive(mc, "midsize_frame+climate_heater+wiper_winter", 0.0, 6.0, 0.0F, CameraType.FIRST_PERSON, made -> made.climate().set(0.0F, 1.0F, 0.0F, 0.0F)));
        at(t + 40, mc -> head(mc, 0.0F, 4.0F));
        hold(t + 36, t + 52, 0.0F, 1.0F, 0.0F, 0.0F);
        at(t + 52, mc -> shot(mc, "weather_frost_inside"));
        hold(t + 53, t + 62, 0.0F, 0.4F, 0.0F, 0.0F);
        note(t + 60, "frost");
        at(t + 62, mc -> shot(mc, "weather_frost_inside_less"));
        return t + 64;
    }

    /** People breathing: fogged up, clearing from the bottom, and from outside. */
    private static int fog(int t) {
        at(t, mc -> server(mc, player -> {
            sky(player, Season.Rule.AUTUMN, 1500, false);
            for (int z = 14; z < 40; z += 6) {
                ground(player.serverLevel(), -5, z, -5, z, -60, Blocks.OAK_LOG.defaultBlockState());
                ground(player.serverLevel(), 5, z, 5, z, -60, Blocks.PUMPKIN.defaultBlockState());
            }
        }));
        String which = "midsize_frame+climate_ac+wiper_chrome";
        at(t + 1, mc -> drive(mc, which, 0.0, 6.0, 0.0F, CameraType.FIRST_PERSON, made -> {
        }));
        at(t + 7, mc -> head(mc, 0.0F, 4.0F));
        hold(t + 4, t + 20, 1.0F, 0.0F, 0.0F, 0.0F);
        at(t + 20, mc -> shot(mc, "weather_fog_inside"));
        at(t + 21, mc -> mc.options.hideGui = true);
        hold(t + 21, t + 30, 0.5F, 0.0F, 0.0F, 0.0F);
        at(t + 30, mc -> shot(mc, "weather_fog_clearing"));
        hold(t + 31, t + 48, 1.0F, 0.0F, 0.0F, 0.0F);
        at(t + 32, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(t + 40, mc -> shot(mc, "weather_fog_outside"));
        // Now it does it all by itself.
        at(t + 48, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            keys(mc, "`");
            server(mc, player -> ((CustomCar) car).setHeat(80.0F));
        });
        at(t + 50, mc -> keys(mc, ""));
        at(t + 90, mc -> shot(mc, "weather_fog_heater"));
        note(t + 90, "fog");
        return t + 92;
    }

    /** Muddy, the wipers smearing it, and then the washers. */
    private static int mud(int t) {
        at(t, mc -> server(mc, player -> sky(player, Season.Rule.SPRING, 4000, false)));
        at(t + 1, mc -> drive(mc, "midsize_frame+wiper_chrome", 0.0, 6.0, 0.0F, CameraType.FIRST_PERSON, made -> made.climate().set(0.0F, 0.0F, 1.0F, 1.0F)));
        at(t + 7, mc -> head(mc, 0.0F, 4.0F));
        at(t + 20, mc -> shot(mc, "weather_mud_inside"));
        at(t + 21, mc -> mc.options.hideGui = true);
        at(t + 21, mc -> keys(mc, "^"));
        for (int i = 0; i < 4; i++) {
            int each = i;
            at(t + 34 + i * 3, mc -> shot(mc, "weather_mud_washing_" + each));
        }
        note(t + 40, "mud");
        at(t + 52, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(t + 58, mc -> shot(mc, "weather_mud_washing_outside"));
        at(t + 80, mc -> keys(mc, ""));
        at(t + 110, mc -> shot(mc, "weather_mud_washed_outside"));
        at(t + 112, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(t + 116, mc -> shot(mc, "weather_mud_washed"));
        note(t + 116, "washed");
        return t + 118;
    }

    /** Each sort of them in the rain, from in front and from the seat. */
    private static int wipers(int t, boolean few) {
        at(t, mc -> server(mc, player -> sky(player, Season.Rule.SPRING, 4000, true)));
        String[] which = few ? new String[] {"midsize_frame+wiper_chrome", "coach_frame+wiper_heavy", "sport_frame+wiper_single"} : new String[] {"pickup_frame", "midsize_frame+wiper_chrome", "sport_frame+wiper_single", "off_road_frame+wiper_winter", "coach_frame+wiper_heavy", "long_nose_frame+wiper_heavy",
                "cruiser_frame+wiper_chrome+roof_hard", "sedan"};
        int next = t + 2;
        for (String each : which) {
            int start = next;
            String name = each.replace('+', '_');
            at(start, mc -> drive(mc, each, 0.0, 6.0, 0.0F, CameraType.THIRD_PERSON_FRONT, made -> made.climate().setWipers(Glass.WiperSetting.FAST)));
            at(start + 6, mc -> head(mc, 0.0F, 12.0F));
            at(start + 14, mc -> shot(mc, "weather_wipers_" + name + "_a"));
            at(start + 18, mc -> shot(mc, "weather_wipers_" + name + "_b"));
            at(start + 19, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
            at(start + 24, mc -> shot(mc, "weather_wipers_" + name + "_in"));
            next += 28;
        }
        int end = next;
        at(end, mc -> server(mc, player -> sky(player, Season.Rule.SPRING, 4000, false)));
        return end + 2;
    }

    // ---- chains ----

    private static int chains(int t) {
        String[] which = {"sedan", "pickup_frame", "snow_wagon", "ice_road_truck"};
        at(t, mc -> {
            out(mc);
            server(mc, player -> {
                sky(player, Season.Rule.WINTER, 4000, false);
                ground(player.serverLevel(), 30, -10, 66, 12, -61, Blocks.SNOW_BLOCK.defaultBlockState());
                for (int i = 0; i < which.length; i++) {
                    put(player.serverLevel(), which[i], 34.0 + i * 7.0, 0.0, 0.0F).setChains(Chains.pack(Chains.NEW, i == 0 ? 0 : Chains.NEW));
                }
            });
        });
        for (int i = 0; i < which.length; i++) {
            int each = i;
            at(t + 2 + i * 12, mc -> aim(mc, 34.0 + each * 7.0 + 0.8, -59.5, each == 3 ? 2.4 : 1.2, 2.4, 0.5, 1.4));
            at(t + (i == 0 ? 24 : 12) + i * 12, mc -> shot(mc, "weather_chains_" + which[each]));
        }
        int next = t + 64;
        // With them and without, up the snow.
        at(next, mc -> drive(mc, "sedan", 48.0, 20.0, 0.0F, CameraType.THIRD_PERSON_BACK, made -> made.setChains(Chains.pack(Chains.NEW, Chains.NEW))));
        at(next + 6, mc -> head(mc, 40.0F, 14.0F));
        at(next + 8, mc -> keys(mc, "w"));
        note(next + 40, "chains");
        at(next + 40, mc -> shot(mc, "weather_chains_driving"));
        at(next + 60, mc -> keys(mc, ""));
        return next + 62;
    }

    // ---- under the dash ----

    private static int units(int t) {
        String[] which = {"cruiser_frame+climate_heater", "cruiser_frame+climate_ac", "cruiser_frame+climate_auto", "cruiser_frame+climate_fan", "cruiser_frame+climate_swamp",
                "coach_frame+climate_ac", "long_nose_frame+climate_auto", "micro_frame+climate_heater", "sport_frame+climate_auto"};
        at(t, mc -> server(mc, player -> sky(player, Season.Rule.SPRING, 5000, false)));
        int next = t + 2;
        for (String each : which) {
            int start = next;
            at(start, mc -> drive(mc, each, 0.0, 6.0, 0.0F, CameraType.FIRST_PERSON, made -> {
            }));
            at(start + 6, mc -> {
                mc.options.hideGui = true;
                head(mc, 28.0F, 24.0F);
            });
            at(start + 12, mc -> shot(mc, "weather_unit_" + each.replace('+', '_')));
            next += 14;
        }
        at(next, mc -> {
            out(mc);
            server(mc, player -> put(player.serverLevel(), "desert_cruiser", 0.0, 6.0, 0.0F));
        });
        at(next + 2, mc -> aim(mc, -0.8, -59.0, 6.0, -2.4, 0.4, 1.4));
        at(next + 12, mc -> shot(mc, "weather_unit_swamp_outside"));
        return next + 14;
    }

    // ---- the year ----

    /** Snow coming down on the plains, and a car made for it. */
    private static int winter(int t) {
        at(t, mc -> server(mc, player -> {
            sky(player, Season.Rule.WINTER, 8000, true);
            ServerLevel level = player.serverLevel();
            ground(level, 78, -20, 82, 80, -61, Blocks.GRAY_CONCRETE.defaultBlockState());
            for (int i = 0; i < 70; i++) {
                int x = 60 + level.random.nextInt(41);
                int z = -20 + level.random.nextInt(100);
                if (Math.abs(x - 80) > 6) {
                    level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withSuppressedOutput().withPermission(4), "place feature minecraft:spruce " + x + " -60 " + z);
                }
            }
            for (int x = 60; x <= 100; x++) {
                for (int z = -20; z <= 80; z++) {
                    // (As the weather would, by and by.)
                    if (level.random.nextInt(Math.abs(x - 80) < 3 ? 3 : 20) != 0) {
                        com.reiko.cars.climate.Seasons.weather(level, new BlockPos(x, -60, z));
                    }
                }
            }
        }));
        at(t + 2, mc -> drive(mc, "snow_wagon", 80.5, -10.0, 0.0F, CameraType.THIRD_PERSON_BACK, made -> {
        }));
        at(t + 8, mc -> head(mc, 35.0F, 12.0F));
        at(t + 14, mc -> keys(mc, "w"));
        note(t + 50, "winter");
        at(t + 47, mc -> head(mc, 35.0F, 12.0F));
        at(t + 50, mc -> shot(mc, "weather_winter_drive"));
        at(t + 52, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(t + 54, mc -> head(mc, 0.0F, 4.0F));
        note(t + 62, "winter");
        at(t + 62, mc -> shot(mc, "weather_winter_seat"));
        at(t + 63, mc -> keys(mc, "s"));
        at(t + 80, mc -> {
            out(mc);
            server(mc, player -> {
                car = put(player.serverLevel(), "ice_road_truck", 80.5, 30.0, 0.0F);
                car.setChains(Chains.pack(Chains.NEW, Chains.NEW));
            });
        });
        at(t + 82, mc -> aim(mc, 80.5, -58.4, 32.0, 4.0, 0.6, 7.0));
        at(t + 100, mc -> shot(mc, "weather_winter_truck"));
        at(t + 101, mc -> server(mc, player -> sky(player, Season.Rule.SPRING, 4000, false)));
        return t + 103;
    }

    /** Sand, noon, and two cruisers: one that's boiled over, and one that hasn't. */
    private static int desert(int t) {
        at(t, mc -> server(mc, player -> {
            sky(player, Season.Rule.SUMMER, 6000, false);
            ServerLevel level = player.serverLevel();
            player.teleportTo(level, 130.0, -58.0, 0.0, 0.0F, 0.0F);
            level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withSuppressedOutput().withPermission(4), "fillbiome 104 -64 -24 152 -52 24 minecraft:desert");
            level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withSuppressedOutput().withPermission(4), "fillbiome 104 -64 24 152 -52 72 minecraft:desert");
            ground(level, 104, -24, 152, 72, -61, Blocks.SAND.defaultBlockState());
            ground(level, 104, -24, 152, 72, -62, Blocks.SANDSTONE.defaultBlockState());
            ground(level, 128, -24, 132, 72, -61, Blocks.GRAY_CONCRETE.defaultBlockState());
            for (int i = 0; i < 40; i++) {
                BlockPos pos = new BlockPos(105 + level.random.nextInt(46), -60, -22 + level.random.nextInt(92));
                if (Math.abs(pos.getX() - 130) > 4) {
                    boolean cactus = level.random.nextInt(3) == 0;
                    level.setBlock(pos, (cactus ? Blocks.CACTUS : Blocks.DEAD_BUSH).defaultBlockState(), 2);
                    if (cactus) {
                        level.setBlock(pos.above(), Blocks.CACTUS.defaultBlockState(), 2);
                    }
                }
            }
        }));
        at(t + 6, mc -> drive(mc, "cruiser_frame+radiator_standard+climate_heater+roof_hard", 130.5, -10.0, 0.0F, CameraType.THIRD_PERSON_BACK, made -> ((CustomCar) made).setHeat(114.0F)));
        at(t + 12, mc -> head(mc, 150.0F, 12.0F));
        note(t + 30, "desert");
        at(t + 40, mc -> shot(mc, "weather_desert_boiling"));
        at(t + 41, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            head(mc, 0.0F, 8.0F);
        });
        at(t + 48, mc -> shot(mc, "weather_desert_boiling_seat"));
        at(t + 50, mc -> drive(mc, "desert_cruiser", 130.5, -10.0, 0.0F, CameraType.THIRD_PERSON_BACK, made -> ((CustomCar) made).setHeat(90.0F)));
        at(t + 56, mc -> head(mc, 35.0F, 12.0F));
        at(t + 58, mc -> keys(mc, "w`"));
        note(t + 90, "desert");
        at(t + 86, mc -> head(mc, 35.0F, 12.0F));
        at(t + 90, mc -> shot(mc, "weather_desert_drive"));
        at(t + 92, mc -> keys(mc, "s"));
        at(t + 104, mc -> server(mc, player -> sky(player, Season.Rule.SPRING, 4000, false)));
        return t + 106;
    }

    /** A bridge on a freezing night: patches of ice nobody sees, till it's told them. */
    private static int bridge(int t) {
        at(t, mc -> server(mc, player -> {
            sky(player, Season.Rule.WINTER, 13200, false);
            ServerLevel level = player.serverLevel();
            ground(level, 166, 0, 194, 60, -61, Blocks.AIR.defaultBlockState());
            for (int y = -62; y >= -64; y--) {
                ground(level, 166, 0, 194, 60, y, (y == -64 ? Blocks.ICE : Blocks.AIR).defaultBlockState());
            }
            ground(level, 176, -30, 184, 60, -61, Blocks.GRAY_CONCRETE.defaultBlockState());
            for (int z = 0; z <= 60; z++) {
                level.setBlock(new BlockPos(176, -60, z), Blocks.STONE_BRICK_WALL.defaultBlockState(), 2);
                level.setBlock(new BlockPos(184, -60, z), Blocks.STONE_BRICK_WALL.defaultBlockState(), 2);
            }
        }));
        at(t + 30, mc -> drive(mc, "midsize_frame+wiper_chrome", 180.5, -12.0, 0.0F, CameraType.THIRD_PERSON_BACK, made -> {
        }));
        at(t + 36, mc -> head(mc, 20.0F, 14.0F));
        at(t + 38, mc -> keys(mc, "w"));
        for (int i = 46; i < 110; i += 8) {
            note(t + i, "bridge");
        }
        at(t + 66, mc -> shot(mc, "weather_bridge_ahead"));
        at(t + 80, mc -> keys(mc, "s"));
        at(t + 88, mc -> shot(mc, "weather_bridge_on"));
        at(t + 108, mc -> keys(mc, ""));
        at(t + 109, mc -> server(mc, player -> sky(player, Season.Rule.SPRING, 4000, false)));
        return t + 111;
    }

    // ---- with Reiko's Terrain and Weather (-PweatherMod) ----

    private static void say(ServerPlayer player, String... commands) {
        for (String command : commands) {
            player.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), command);
        }
    }

    /** One of its storms, and a car out in it. */
    private static int shared(int t, String which) {
        boolean desert = which.equals("sand");
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.teleportTo(level, 230.0, -58.0, 0.0, 0.0F, 0.0F);
            say(player, "effect give @s minecraft:resistance infinite 4 true", "give @s reikos_weather:thermometer",
                    "fillbiome 204 -64 -40 252 -52 -1 minecraft:" + (desert ? "desert" : "plains"),
                    "fillbiome 204 -64 0 252 -52 40 minecraft:" + (desert ? "desert" : "plains"),
                    "rweather storms clear", "kill @e[type=reikos_weather:tornado]", "rweather wind w", "rweather season " + (which.equals("glaze") || which.equals("blizzard") ? "winter" : "summer"));
            ground(level, 200, -40, 260, 90, -61, (desert ? Blocks.SAND : Blocks.GRASS_BLOCK).defaultBlockState());
            for (int y = -60; y < -56; y++) {
                ground(level, 200, -40, 260, 90, y, Blocks.AIR.defaultBlockState());
            }
            ground(level, 227, -40, 233, 90, -61, com.reiko.cars.registry.ModBlocks.ASPHALT.get().defaultBlockState());
            say(player, "rweather set " + switch (which) {
                case "glaze" -> "ice_storm";
                case "hail" -> "hail";
                case "sand" -> "sandstorm";
                case "blizzard" -> "blizzard";
                case "gale" -> "windy";
                default -> "supercell";
            } + " 600");
            if (which.equals("glaze")) {
                say(player, "fill 227 -60 -38 233 -60 60 reikos_weather:ice_glaze");
            }
        }));
        String ride = which.equals("gale") ? "delivery_van" : which.equals("twister") ? "pickup_truck" : "sedan";
        boolean inside = desert || which.equals("blizzard");
        at(t + 90, mc -> drive(mc, ride, 230.5, -30.0, 0.0F, inside ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK, made -> {
            made.climate().setClimate(which.equals("blizzard") ? com.reiko.cars.climate.Glass.Climate.WARM : com.reiko.cars.climate.Glass.Climate.AUTO);
        }));
        at(t + 96, mc -> head(mc, inside ? 0.0F : 25.0F, inside ? 6.0F : 12.0F));
        if (which.equals("twister")) {
            at(t + 100, mc -> server(mc, player -> say(player, "rweather tornado 241 -60 -20 ef4",
                    "execute as @e[type=reikos_weather:tornado] run data merge entity @s {Age:1000,Lifetime:2000,Intensity:4.0f}")));
            at(t + 101, mc -> head(mc, -50.0F, 0.0F));
        } else if (!which.equals("hail")) {
            at(t + 98, mc -> keys(mc, "w"));
        }
        for (int i = 100; i < 200; i += 10) {
            int now = i;
            note(t + i, which);
            at(t + i, mc -> {
                CarEntity ours = OffRoadKeys.driving(mc);
                if (ours != null) {
                    ReikoCars.LOGGER.info("Shared {} +{}: at {} on the ground {} yaw {}, sky {}, cabin {}, body {} dents {}", which, now, ours.position(), ours.onGround(),
                            Math.round(ours.getYRot()), ours.climate().sky(), car == null ? 0.0F : car.climate().cabin(), ours.condition().body(), ours.condition().damage());
                }
            });
        }
        at(t + 130, mc -> shot(mc, "weather_shared_" + which + "_1"));
        at(t + 160, mc -> shot(mc, "weather_shared_" + which + "_2"));
        at(t + 198, mc -> shot(mc, "weather_shared_" + which + "_3"));
        at(t + 200, WeatherShowcase::out);
        at(t + 201, mc -> server(mc, player -> say(player, "kill @e[type=reikos_weather:tornado]", "rweather set clear 600")));
        return t + 203;
    }

    /** A drive in Serene Seasons' year: snow in the middle of winter, trees that have turned, and rain in the desert in the wet season. */
    private static int serene(int t, String which) {
        boolean winter = which.equals("serene_winter");
        boolean desert = which.equals("serene_wet");
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            CarsConfig.SEASONS.set(Season.Rule.CHANGING);
            level.setDayTime(5000);
            player.teleportTo(level, 230.0, -58.0, 0.0, 0.0F, 0.0F);
            ground(level, 200, -40, 260, 90, -61, (desert ? Blocks.SAND : Blocks.GRASS_BLOCK).defaultBlockState());
            for (int y = -60; y < -52; y++) {
                ground(level, 200, -40, 260, 90, y, Blocks.AIR.defaultBlockState());
            }
            ground(level, 227, -40, 233, 90, -61, com.reiko.cars.registry.ModBlocks.ASPHALT.get().defaultBlockState());
            String biome = desert ? "desert" : "plains";
            say(player, "fillbiome 204 -64 -40 252 -52 -1 minecraft:" + biome, "fillbiome 204 -64 0 252 -52 40 minecraft:" + biome,
                    "season set " + (winter ? "mid_winter" : desert ? "early_spring" : "mid_autumn"), "give @s sereneseasons:calendar");
            if (com.reiko.cars.weather.Outside.isInstalled()) {
                say(player, "rweather storms clear", "rweather set " + (which.equals("serene_fall") ? "clear" : winter ? "snow" : "rain") + " 600", "give @s reikos_weather:thermometer");
            } else {
                say(player, which.equals("serene_fall") ? "weather clear 600s" : "weather rain 600s");
            }
            if (!desert) {
                for (int i = 0; i < 40; i++) {
                    int x = 206 + level.random.nextInt(48);
                    int z = -20 + level.random.nextInt(100);
                    if (Math.abs(x - 230) > 7) {
                        say(player, "place feature minecraft:" + (i % 3 == 0 ? "birch " : "oak ") + x + " -60 " + z);
                    }
                }
            }
        }));
        at(t + 60, mc -> server(mc, player -> {
            // (As the weather would, by and by.)
            for (int x = 200; winter && x <= 260; x++) {
                for (int z = -40; z <= 90; z++) {
                    BlockPos top = player.serverLevel().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, -60, z));
                    if (player.serverLevel().getBiome(top).value().shouldSnow(player.serverLevel(), top) && player.getRandom().nextInt(Math.abs(x - 230) < 4 ? 3 : 20) != 0) {
                        player.serverLevel().setBlockAndUpdate(top, Blocks.SNOW.defaultBlockState());
                    }
                }
            }
        }));
        at(t + 70, mc -> drive(mc, winter ? "snow_wagon" : "sedan", 230.5, -30.0, 0.0F, CameraType.THIRD_PERSON_BACK, made -> {
        }));
        at(t + 76, mc -> head(mc, 30.0F, 10.0F));
        at(t + 78, mc -> keys(mc, "w"));
        for (int i = 90; i <= 130; i += 20) {
            int now = i;
            note(t + i, which);
            at(t + i, mc -> {
                CarEntity ours = OffRoadKeys.driving(mc);
                if (ours != null) {
                    ReikoCars.LOGGER.info("Serene {} +{}: air {} here and {} on the server, {}, road {}", which, now, ours.climate().air(), car == null ? 0.0F : car.climate().air(),
                            com.reiko.cars.climate.Seasons.name(ours.level(), ours.blockPosition()), com.reiko.cars.weather.RoadWeather.at(ours));
                }
            });
        }
        at(t + 130, mc -> shot(mc, "weather_" + which + "_1"));
        at(t + 132, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(t + 134, mc -> head(mc, 0.0F, 4.0F));
        at(t + 146, mc -> shot(mc, "weather_" + which + "_2"));
        at(t + 148, WeatherShowcase::out);
        return t + 150;
    }

    /** Three parked cars and a bus, a big tornado, and somebody watching from a good way off. */
    private static int thrown(int t) {
        List<CarEntity> all = new java.util.ArrayList<>();
        at(t, mc -> {
            out(mc);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                player.teleportTo(level, 200.0, -59.0, -20.0, -90.0F, -8.0F);
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
                say(player, "rweather storms clear", "kill @e[type=reikos_weather:tornado]", "rweather set overcast 600", "rweather season summer");
                ground(level, 200, -60, 290, 60, -61, Blocks.GRASS_BLOCK.defaultBlockState());
                ground(level, 227, -60, 233, 60, -61, com.reiko.cars.registry.ModBlocks.ASPHALT.get().defaultBlockState());
                all.add(put(level, "sedan", 230.5, -28.0, 0.0F));
                all.add(put(level, "pickup_truck", 228.5, -20.0, 30.0F));
                all.add(put(level, "hatchback", 231.5, -14.0, 10.0F));
                all.add(put(level, "city_bus", 229.5, -4.0, 0.0F));
            });
        });
        at(t + 60, mc -> server(mc, player -> say(player, "rweather tornado 240 -60 -20 ef4",
                "execute as @e[type=reikos_weather:tornado] run data merge entity @s {Age:1000,Lifetime:2000,Intensity:4.0f}")));
        for (int i = 60; i <= 260; i += 20) {
            int now = i;
            at(t + i, mc -> server(mc, player -> all.forEach(each -> ReikoCars.LOGGER.info("Thrown +{}: {} at {} flying {} body {}", now, each.carType().id(),
                    each.position(), each.blown().isAloft(), each.condition().body()))));
        }
        for (int i = 70; i <= 160; i += 15) {
            int now = i;
            at(t + i, mc -> shot(mc, "weather_shared_thrown_" + now));
        }
        at(t + 262, mc -> server(mc, player -> {
            all.forEach(CarEntity::discard);
            say(player, "kill @e[type=reikos_weather:tornado]", "rweather set clear 600");
        }));
        return t + 264;
    }

    /** The three that are made for it. */
    private static int cars(int t) {
        at(t, mc -> {
            out(mc);
            server(mc, player -> {
                sky(player, Season.Rule.SPRING, 4000, false);
                put(player.serverLevel(), "snow_wagon", 210.0, 0.0, 0.0F);
                put(player.serverLevel(), "desert_cruiser", 217.0, 0.0, 0.0F);
                put(player.serverLevel(), "ice_road_truck", 226.0, 0.0, 0.0F);
            });
        });
        double[] x = {210.0, 217.0, 226.0};
        for (int i = 0; i < 3; i++) {
            int each = i;
            double far = i == 2 ? 1.9 : 1.0;
            at(t + 2 + i * 14, mc -> aim(mc, x[each], -59.0 + 0.6 * far, 0.0, 3.2 * far, 1.0 * far, 4.4 * far));
            at(t + 14 + i * 14, mc -> shot(mc, "weather_car_" + each));
        }
        return t + 46;
    }

    /** What's in the bag: the tooltips of what's used by hand, and of some of the parts. */
    private static int items(int t) {
        ItemStack[] shown = {Chains.stack(700), new ItemStack(ModItems.ICE_SCRAPER.get()), new ItemStack(ModItems.COOLANT.get(), 4), new ItemStack(ModItems.WASHER_FLUID.get(), 4),
                part("climate_auto"), part("climate_swamp"), part("wiper_winter"), part("tire_snow"), part("radiator_desert")};
        at(t, mc -> {
            out(mc);
            server(mc, player -> {
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                for (int i = 0; i < shown.length; i++) {
                    player.getInventory().setItem(9 + i, shown[i].copy());
                }
            });
        });
        at(t + 6, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        for (int i = 0; i < shown.length; i++) {
            int column = i;
            at(t + 8 + i * 5, mc -> {
                if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen screen) {
                    DevShowcase.hover(mc, screen.getGuiLeft() + 16.0 + 18.0 * column, screen.getGuiTop() + 92.0);
                }
            });
            at(t + 12 + i * 5, mc -> shot(mc, "weather_item_" + column));
        }
        int end = t + 14 + shown.length * 5;
        at(end, mc -> {
            mc.setScreen(null);
            server(mc, player -> player.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        });
        return end + 2;
    }

    private static ItemStack part(String id) {
        return new ItemStack(ModItems.customPart(CustomParts.get(id)));
    }
}
