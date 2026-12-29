package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.turnHead;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** DEV ONLY: quads, karts, buggies and sleds: {@code ./gradlew runClient -Pshowcase=toys[:all,each,mixes,close,seat,riders,dunes,track,snow,lake,bench,hero]}. */
final class ToysShowcase {
    private static final CarType[] ALL = {CarType.QUAD_FRAME, CarType.UTILITY_QUAD_FRAME, CarType.KART_FRAME, CarType.YARD_KART_FRAME, CarType.CROSSKART_FRAME, CarType.SANDRAIL_FRAME,
        CarType.BEACH_BUGGY_FRAME, CarType.SLED_FRAME, CarType.MOUNTAIN_SLED_FRAME};
    private static final List<CustomCar> CARS = new ArrayList<>();

    private ToysShowcase() {
    }

    private record One(CarType type, Build build, int color) {
        static One of(CarType type) {
            return new One(type, Examples.of(type), Examples.color(type));
        }

        static One of(CarType type, int color, String more) {
            return new One(type, DevShowcase.with(type, more, color), color);
        }
    }

    /** What none of the ready-made ones have on them. */
    private static final One[] MIXES = {
        One.of(CarType.QUAD_FRAME, 0xE8E4DA, "pack_quad engine_hub_motor -TRANSMISSION swing_quad_race rim_quad_carbon tire_quad_studded saddle_quad underglow_bike_neon#36C5F0 guard_belly"),
        One.of(CarType.UTILITY_QUAD_FRAME, 0xC2410C, "tank_desert rim_quad_turbine#C9CED6 tire_quad_worn cargo_box nose_quad_sport whip_led#43D65B"),
        One.of(CarType.KART_FRAME, 0x5B2A86, "tank_spun engine_inline_four rim_quad_dish#E0B030 pipes_zoomies"),
        One.of(CarType.YARD_KART_FRAME, 0x2F7D4F, "engine_two_stroke bucket_shell wheel_kart tire_quad_worn lamp_toy_slit"),
        One.of(CarType.CROSSKART_FRAME, 0xF2B51D, "engine_flat_four nose_buggy_beach flyscreen_wrap wing_buggy pipes_twin rim_quad_carbon"),
        One.of(CarType.SANDRAIL_FRAME, 0x1F7A8C, "engine_flat_four intake_pods pipes_quiet flyscreen_tall canopy_sheet tail_buggy_beach whip_led#FF3FA4 underglow_bike_rainbow"),
        One.of(CarType.BEACH_BUGGY_FRAME, 0xF6D9A8, "engine_sand_v8 canopy_sheet flyscreen_wrap cargo_cooler pipes_zoomies wing_buggy"),
        One.of(CarType.SLED_FRAME, 0xB3261E, "nose_sled_retro ski_steel runner_ice snowtrack_studded cargo_box flyscreen_wrap skid_race saddle_quad"),
        One.of(CarType.MOUNTAIN_SLED_FRAME, 0xE03C8A, "ski_race snowtrack_worn turbo_bike nitrous_bike cargo_cooler underglow_bike_neon#8A5CFF flyscreen_tall")};

    private static void clear(ServerLevel level) {
        CARS.forEach(CustomCar::discard);
        CARS.clear();
        level.setDayTime(5000);
    }

    private static void floor(ServerLevel level, int x0, int z0, int x1, int z1, BlockState state) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                level.setBlock(new BlockPos(x, -61, z), state, 2);
            }
        }
    }

    private static int row(int t, One[] ones, double apart, BlockState ground) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                ServerLevel level = player.serverLevel();
                clear(level);
                player.getInventory().clearContent();
                floor(level, -24, -9, 24, 9, ground);
                for (int i = 0; i < ones.length; i++) {
                    CustomCar car = custom(level, ones[i].type, ones[i].build, (i - (ones.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setColor(ones[i].color);
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    /** Every one of {@code ones} in turn: from the front, the side, the back and over the top. */
    private static int each(int t, String name, One[] ones) {
        double apart = 4.0;
        t = row(t, ones, apart, Blocks.GRAY_CONCRETE.defaultBlockState());
        at(t + 20, mc -> aim(mc, 0.0, -59.4, 0.5, -2.0, 3.6, -13.0));
        at(t + 32, mc -> shot(mc, name + "_0all"));
        t += 33;
        for (int i = 0; i < ones.length; i++) {
            double x = (i - (ones.length - 1) / 2.0) * apart;
            String id = name + "_" + ones[i].type.id().replace("_frame", "");
            t = view(t, id + "_1front", x, 0.4, -1.7, 1.0, -2.4);
            t = view(t, id + "_2back", x, 0.6, 1.7, 1.1, 2.5);
            t = view(t, id + "_3side", x, 0.5, -2.7, 0.3, 0.1);
        }
        return t;
    }

    private static int view(int t, String name, double x, double z, double dx, double dy, double dz) {
        at(t, mc -> aim(mc, x, -59.5, z, dx, dy, dz));
        at(t + 7, mc -> shot(mc, name));
        return t + 8;
    }

    private static One[] all() {
        return java.util.Arrays.stream(ALL).map(One::of).toArray(One[]::new);
    }

    /** The other side, and a close look at the bars or the wheel, the engine, and underneath. */
    private static int close(int t) {
        for (CarType type : ALL) {
            t = row(t, new One[] {One.of(type)}, 4.0, Blocks.GRAY_CONCRETE.defaultBlockState());
            String id = "toys_close_" + type.id().replace("_frame", "");
            t = view(t + 12, id + "_1right", 0.0, 0.5, 2.0, 0.7, -1.0);
            t = view(t, id + "_2controls", 0.0, 0.3, 0.7, 1.35, 1.0);
            t = view(t, id + "_3front", 0.0, -0.3, -0.5, 0.2, -1.6);
            t = view(t, id + "_4engine", 0.0, 1.0, 1.2, 0.8, 1.4);
        }
        return t;
    }

    /** What whoever's driving sees. */
    private static int seat(int t) {
        for (CarType type : ALL) {
            t = row(t, new One[] {One.of(type)}, 4.0, Blocks.GRASS_BLOCK.defaultBlockState());
            at(t + 2, mc -> server(mc, player -> sit(player, CARS.getFirst())));
            at(t + 8, mc -> turnHead(mc, 180.0F, 14.0F));
            at(t + 22, mc -> shot(mc, "toys_seat_" + type.id().replace("_frame", "")));
            at(t + 23, mc -> turnHead(mc, 180.0F, 40.0F));
            at(t + 28, mc -> shot(mc, "toys_seat_" + type.id().replace("_frame", "") + "_down"));
            t += 30;
        }
        return t;
    }

    private static void sit(net.minecraft.server.level.ServerPlayer player, CustomCar car) {
        player.stopRiding();
        car.setOwner(player);
        car.setFuel(car.tankCapacity());
        player.startRiding(car, true);
    }

    /** Looks on from (dx, dy, dz) off a place, while the player's at the wheel; from the player's own eyes again with {@code on} false. */
    private static void lookOn(Minecraft mc, boolean on, double tx, double ty, double tz, double dx, double dy, double dz) {
        if (!on) {
            mc.setCameraEntity(mc.player);
            return;
        }
        ArmorStand stand = new ArmorStand(mc.level, tx + dx, ty + dy - 1.7775, tz + dz);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        float yaw = (float) Math.toDegrees(Math.atan2(dx, -dz));
        float pitch = (float) Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        stand.moveTo(tx + dx, ty + dy - 1.7775, tz + dz, yaw, pitch);
        stand.yHeadRot = stand.yHeadRotO = yaw;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(stand);
    }

    /** Somebody in the saddle, or behind the wheel, looked at from outside. */
    private static int riders(int t) {
        for (CarType type : ALL) {
            t = row(t, new One[] {One.of(type)}, 4.0, Blocks.GRASS_BLOCK.defaultBlockState());
            String id = "toys_rider_" + type.id().replace("_frame", "");
            at(t + 2, mc -> server(mc, player -> sit(player, CARS.getFirst())));
            at(t + 8, mc -> turnHead(mc, 180.0F, 8.0F));
            at(t + 14, mc -> lookOn(mc, true, 0.0, -59.1, 0.5, -2.0, 0.8, -1.9));
            at(t + 26, mc -> shot(mc, id + "_1"));
            at(t + 27, mc -> lookOn(mc, true, 0.0, -59.1, 0.5, 2.4, 0.5, 0.6));
            at(t + 31, mc -> shot(mc, id + "_2"));
            at(t + 32, mc -> lookOn(mc, false, 0, 0, 0, 0, 0, 0));
            t += 33;
        }
        return t;
    }

    private static void keys(Minecraft mc, String keys) {
        mc.options.keyUp.setDown(keys.contains("w"));
        mc.options.keyDown.setDown(keys.contains("s"));
        mc.options.keyLeft.setDown(keys.contains("a"));
        mc.options.keyRight.setDown(keys.contains("d"));
        mc.options.keyJump.setDown(keys.contains(" "));
    }

    private static CustomCar mine(Minecraft mc) {
        return mc.player.getVehicle() instanceof CustomCar car ? car : null;
    }

    private static void say(Minecraft mc, String what) {
        CustomCar car = mine(mc);
        if (car != null) {
            ReikoCars.LOGGER.info("Toys, {}: {} at {}, {} mph, skimming {}, {} up, {} sunk, on {}", what, car.getType().getDescriptionId(), car.position(), Math.round(car.getDeltaMovement().horizontalDistance() * 44.74),
                    car.skimming().isSkimming(), car.groundLean().up(1.0F), car.footing().sunk(), car.level().getBlockState(car.blockPosition()));
        }
    }

    private interface Ground {
        void lay(ServerLevel level, int x0);
    }

    /** A drive south from (x, -40): off, flat out, and round a bend. */
    private static int drive(int t, String name, CarType type, String more, int x, Ground ground, int straight) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                ServerLevel level = player.serverLevel();
                clear(level);
                player.teleportTo(level, x, -60.0, -40.0, 0.0F, 0.0F);
                ground.lay(level, x);
            });
        });
        at(t + 20, mc -> server(mc, player -> {
            CustomCar car = custom(player.serverLevel(), type, more.isEmpty() ? Examples.of(type) : DevShowcase.with(type, more, Examples.color(type)), x + 0.5, -38.0, 0.0F);
            CARS.add(car);
            sit(player, car);
        }));
        at(t + 36, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            turnHead(mc, 40.0F, 10.0F);
        });
        at(t + 40, mc -> keys(mc, "w"));
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 40 + straight * (i + 1) / 3, mc -> {
                say(mc, name + " " + n);
                shot(mc, "toys_drive_" + name + "_1" + (char) ('a' + n));
            });
        }
        int bend = t + 42 + straight;
        at(bend, mc -> keys(mc, "wa"));
        at(bend + 10, mc -> {
            say(mc, name + " bend");
            shot(mc, "toys_drive_" + name + "_2bend");
        });
        at(bend + 11, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(bend + 16, mc -> shot(mc, "toys_drive_" + name + "_3front"));
        at(bend + 17, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            keys(mc, "wd");
        });
        at(bend + 23, mc -> shot(mc, "toys_drive_" + name + "_4seat"));
        at(bend + 24, mc -> keys(mc, ""));
        at(bend + 26, mc -> server(mc, player -> player.stopRiding()));
        return bend + 28;
    }

    private static final Ground SAND = (level, x) -> {
        floor(level, x - 24, -48, x + 24, 60, Blocks.SAND.defaultBlockState());
        for (int dune = 0; dune < 4; dune++) { // (long low ones, a slab at a time)
            for (int i = -7; i <= 7; i++) {
                for (int dx = -24; dx <= 24; dx++) {
                    if (Math.abs(i) < 5) {
                        level.setBlock(new BlockPos(x + dx, -60, dune * 22 - 8 + i), Blocks.SANDSTONE_SLAB.defaultBlockState(), 2);
                    }
                    if (Math.abs(i) < 3) {
                        level.setBlock(new BlockPos(x + dx, -60, dune * 22 - 8 + i), Blocks.SAND.defaultBlockState(), 2);
                    }
                }
            }
        }
    };
    private static final Ground FLAT_SAND = (level, x) -> floor(level, x - 24, -48, x + 24, 90, Blocks.SAND.defaultBlockState());
    private static final Ground DIRT = (level, x) -> floor(level, x - 24, -48, x + 24, 60, Blocks.COARSE_DIRT.defaultBlockState());
    private static final Ground ASPHALT = (level, x) -> floor(level, x - 24, -48, x + 24, 60, Blocks.GRAY_CONCRETE.defaultBlockState());
    private static final Ground SNOW = (level, x) -> {
        floor(level, x - 24, -48, x + 24, 60, Blocks.SNOW_BLOCK.defaultBlockState());
        for (int dx = -24; dx <= 24; dx++) {
            for (int z = -48; z <= 60; z++) {
                level.setBlock(new BlockPos(x + dx, -60, z), Blocks.SNOW.defaultBlockState(), 2);
            }
        }
    };
    /** Snow down to the shore, and then open water. */
    private static final Ground LAKE = (level, x) -> {
        floor(level, x - 24, -48, x + 24, 70, Blocks.SNOW_BLOCK.defaultBlockState());
        for (int dx = -24; dx <= 24; dx++) {
            for (int z = -8; z <= 70; z++) {
                level.setBlock(new BlockPos(x + dx, -61, z), Blocks.WATER.defaultBlockState(), 2);
                level.setBlock(new BlockPos(x + dx, -62, z), Blocks.CLAY.defaultBlockState(), 2);
            }
        }
    };

    private static int bench(int t) {
        BlockPos bench = new BlockPos(0, -60, 40);
        at(t, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().setDayTime(5000);
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState());
            });
        });
        at(t + 5, mc -> aim(mc, 0.5, -59.4, 40.5, 0.0, 0.6, 2.4));
        at(t + 15, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        at(t + 17, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        t += 25;
        for (String id : List.of("quad_frame", "kart_frame", "beach_buggy_frame", "mountain_sled_frame", "engine_sand_v8", "tire_quad_sand", "ski_powder", "skid_long", "snowtrack_powder", "bucket_plush", "canopy_surrey",
                "nose_sled_race", "gearbox_cvt", "whip_flag")) {
            PartKind.Group page = id.endsWith("_frame") ? PartKind.Group.FRAMES : CustomParts.get(id).group();
            at(t, mc -> {
                DevShowcase.hover(mc, 4.0, 4.0);
                DevShowcase.showPart(mc, id, page, Grade.STOCK);
            });
            at(t + 10, mc -> shot(mc, "toys_bench_" + id));
            t += 12;
        }
        at(t, mc -> mc.player.closeContainer());
        return t + 2;
    }

    /** For showing off: them all in three groups, and then from beside the way as they come by. */
    private static int hero(int t) {
        t = row(t, new One[] {One.of(CarType.QUAD_FRAME), One.of(CarType.SANDRAIL_FRAME), One.of(CarType.BEACH_BUGGY_FRAME), One.of(CarType.UTILITY_QUAD_FRAME)}, 2.7, Blocks.SAND.defaultBlockState());
        at(t + 14, mc -> aim(mc, 0.0, -59.35, 0.3, -1.5, 1.2, -5.4));
        at(t + 26, mc -> shot(mc, "toys_hero_1sand"));
        t = row(t + 27, new One[] {One.of(CarType.KART_FRAME), One.of(CarType.CROSSKART_FRAME), One.of(CarType.YARD_KART_FRAME)}, 2.2, Blocks.GRAY_CONCRETE.defaultBlockState());
        at(t + 14, mc -> aim(mc, 0.0, -59.35, 0.3, 1.0, 1.0, -3.9));
        at(t + 26, mc -> shot(mc, "toys_hero_2karts"));
        t = row(t + 27, new One[] {One.of(CarType.SLED_FRAME), One.of(CarType.MOUNTAIN_SLED_FRAME), One.of(CarType.SLED_FRAME, 0xB3261E, "nose_sled_retro ski_steel saddle_quad panel_sled_retro")}, 2.1,
                Blocks.SNOW_BLOCK.defaultBlockState());
        at(t + 14, mc -> aim(mc, 0.0, -59.4, 0.3, -1.6, 1.0, -3.8));
        at(t + 26, mc -> shot(mc, "toys_hero_3sleds"));
        t = pass(t + 27, "4dune", CarType.SANDRAIL_FRAME, 600, SAND, -9.0, 60);
        t = pass(t, "5snow", CarType.MOUNTAIN_SLED_FRAME, 700, SNOW, -16.0, 56);
        t = pass(t, "6lake", CarType.MOUNTAIN_SLED_FRAME, 800, LAKE, 2.0, 78);
        return towing(pass(t, "7track", CarType.KART_FRAME, 900, ASPHALT, -20.0, 56));
    }

    /** Watched from beside the way at z: a picture every other tick from {@code when} after it's set off. */
    private static int pass(int t, String name, CarType type, int x, Ground ground, double z, int when) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                clear(player.serverLevel());
                player.teleportTo(player.serverLevel(), x, -60.0, -40.0, 0.0F, 0.0F);
                ground.lay(player.serverLevel(), x);
            });
        });
        at(t + 20, mc -> server(mc, player -> {
            CustomCar car = custom(player.serverLevel(), type, Examples.of(type), x + 0.5, -38.0, 0.0F);
            CARS.add(car);
            sit(player, car);
        }));
        at(t + 34, mc -> turnHead(mc, 0.0F, 5.0F));
        at(t + 38, mc -> lookOn(mc, true, x + 0.5, -59.2, z - 1.5, 2.9, 0.5, 3.4));
        at(t + 40, mc -> keys(mc, "w"));
        for (int i = 0; i < 10; i++) {
            int n = i;
            at(t + 40 + when - 10 + i * 2, mc -> {
                say(mc, "passing " + name + " " + n);
                shot(mc, "toys_hero_" + name + "_" + n);
            });
        }
        at(t + 52 + when, mc -> {
            keys(mc, "");
            lookOn(mc, false, 0, 0, 0, 0, 0, 0);
            server(mc, player -> player.stopRiding());
        });
        return t + 54 + when;
    }

    /** A quad with a trailer behind. */
    private static int towing(int t) {
        t = row(t, new One[] {One.of(CarType.UTILITY_QUAD_FRAME)}, 4.0, Blocks.GRASS_BLOCK.defaultBlockState());
        at(t + 2, mc -> server(mc, player -> DevShowcase.hitched(player.serverLevel(), "utility", CARS.getFirst())));
        at(t + 6, mc -> aim(mc, 0.0, -59.5, 1.6, 2.6, 1.0, 1.4));
        at(t + 20, mc -> shot(mc, "toys_hero_8tow"));
        return t + 22;
    }

    static void script(List<String> only) {
        int t = 20;
        for (String each : only.isEmpty() ? List.of("each", "mixes", "close", "seat", "riders", "dunes", "track", "snow", "lake", "bench") : only) {
            t = switch (each) {
                case "each" -> each(t, "toys_1", all());
                case "mixes" -> each(t, "toys_2mix", MIXES);
                case "close" -> close(t);
                case "seat" -> seat(t);
                case "riders" -> riders(t);
                case "dunes" -> drive(drive(drive(t, "sandrail", CarType.SANDRAIL_FRAME, "", 200, SAND, 60), "beach", CarType.BEACH_BUGGY_FRAME, "", 200, FLAT_SAND, 60),
                        "quad", CarType.QUAD_FRAME, "", 200, DIRT, 60);
                case "track" -> drive(drive(t, "kart", CarType.KART_FRAME, "", 300, ASPHALT, 45), "crosskart", CarType.CROSSKART_FRAME, "", 300, DIRT, 45);
                case "snow" -> drive(drive(t, "sled", CarType.SLED_FRAME, "", 400, SNOW, 50), "mountain", CarType.MOUNTAIN_SLED_FRAME, "", 400, SNOW, 45);
                case "lake" -> drive(t, "lake", CarType.MOUNTAIN_SLED_FRAME, "", 500, LAKE, 60);
                case "bench" -> bench(t);
                case "hero" -> hero(t);
                default -> throw new IllegalArgumentException(each);
            };
        }
        at(t + 4, Minecraft::stop);
    }
}
