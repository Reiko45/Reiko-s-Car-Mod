package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.custom.DriverControls;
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
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.trailer.TrailerEntity;
import com.reiko.cars.trailer.TrailerType;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Custom semis and buses: ./gradlew runClient -Pshowcase=rigs (or rigs:looks, bus, night, sleep, drive, mixes, hero). */
final class DevShowcaseRigs {
    private static final CarType[] FIVE = {CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME, CarType.CABOVER_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME};
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseRigs() {
    }

    /** One of the examples, with {@code parts} on it instead of what's there ("-slot" takes something off). */
    static Build with(CarType type, String... parts) {
        Build build = Examples.of(type);
        for (String id : parts) {
            if (id.startsWith("-")) {
                build = build.without(PartSlot.valueOf(id.substring(1).toUpperCase(java.util.Locale.ROOT)));
                continue;
            }
            CustomPart part = CustomParts.get(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (FrameKind.of(type).has(slot)) {
                    String no = Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part) == null ? null : id;
                    if (no != null) {
                        com.reiko.cars.ReikoCars.LOGGER.warn("Rigs: {} doesn't go on {}", no, type.id());
                    }
                    build = build.with(slot, Fitted.tight(part).withColor(Examples.color(type)));
                }
            }
        }
        return build;
    }

    /** Side by side, facing north (towards the camera's side with a negative z). */
    private static int row(int t, long time, double apart, CarType[] types, Build... builds) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(time);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -20; x <= 20; x++) {
                    for (int z = -12; z <= 14; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < types.length; i++) {
                    CARS.add(custom(level, types[i], builds.length > i ? builds[i] : Examples.of(types[i]), (i - (types.length - 1) / 2.0) * apart, 0.5, 180.0F));
                }
            });
        });
        return t + 1;
    }

    private static void cars(int t, Consumer<CustomCar> action) {
        at(t, mc -> server(mc, player -> CARS.forEach(action)));
    }

    private static void open(int t, boolean open, Opens... what) {
        cars(t, car -> {
            for (Opens one : what) {
                car.openings().show(one, open);
            }
        });
    }

    private static boolean wants(String part) {
        return !DevShowcase.MODE.contains(":") || List.of(DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1).split(",")).contains(part);
    }

    static void script() {
        int t = 20;
        t = wants("looks") ? looks(t) : t;
        t = wants("bus") ? bus(t) : t;
        t = wants("night") ? night(t) : t;
        t = wants("near") ? near(t) : t;
        t = wants("mixes") ? mixes(t) : t;
        t = wants("sleep") ? sleep(t) : t;
        t = wants("bunks") ? bunks(t) : t;
        t = wants("drive") ? drive(t) : t;
        t = wants("hero") ? hero(t) : t;
        at(t + 2, mc -> mc.stop());
    }

    private static int looks(int t) {
        for (int i = 0; i < FIVE.length; i++) {
            CarType type = FIVE[i];
            t = row(t, 5000, 6.0, new CarType[] {type});
            double[][] views = {{-3.4, 1.6, -5.9}, {3.6, 2.0, 6.0}, {-6.4, 0.5, 0.2}};
            String name = "rigs_01_" + type.id() + "_";
            for (int v = 0; v < views.length; v++) {
                double[] at = views[v];
                int n = v;
                at(t + v * 14, mc -> aim(mc, 0.0, -58.3, 0.5, at[0], at[1], at[2]));
                at(t + v * 14 + (v == 0 ? 24 : 12), mc -> shot(mc, name + n));
                t += v == 0 ? 12 : 0;
            }
            t += views.length * 14 + 1;
        }
        return t;
    }

    /** Doors, arm and lamps. */
    private static int bus(int t) {
        t = row(t, 5000, 7.0, new CarType[] {CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME}, Examples.of(CarType.SCHOOL_BUS_FRAME), with(CarType.COACH_FRAME, "door_school"));
        cars(t, car -> {
            if (car.carType() == CarType.COACH_FRAME) {
                car.setCustomName(net.minecraft.network.chat.Component.literal("12 Harbor Street"));
            }
        });
        at(t, mc -> aim(mc, -3.5, -58.4, -1.6, 4.0, 0.9, -5.4));
        at(t + 26, mc -> shot(mc, "rigs_02_bus_shut"));
        open(t + 27, true, Opens.DOOR_FR, Opens.DOOR_FL, Opens.STOP_ARM);
        for (int i = 1; i <= 4; i++) {
            int n = i;
            at(t + 27 + i * 5, mc -> shot(mc, "rigs_02_bus_opening_" + n));
        }
        at(t + 49, mc -> aim(mc, -3.5, -58.4, 0.0, -5.4, 1.2, -6.4));
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 60 + i * 6, mc -> shot(mc, "rigs_03_bus_arm_" + n));
        }
        at(t + 73, mc -> aim(mc, -3.5, -58.4, 0.0, -4.0, 1.6, 8.8));
        at(t + 84, mc -> shot(mc, "rigs_03_bus_behind"));
        at(t + 85, mc -> aim(mc, 3.5, -57.9, -3.0, -0.8, 0.4, -4.4));
        at(t + 96, mc -> shot(mc, "rigs_04_sign"));
        at(t + 97, mc -> aim(mc, 3.5, -58.6, -1.5, 4.0, 0.4, -3.2));
        at(t + 108, mc -> shot(mc, "rigs_04_coach_door"));
        // From inside, both ways.
        at(t + 109, mc -> aim(mc, -3.5, -58.6, 0.4, 0.3, 0.9, 2.6));
        at(t + 120, mc -> shot(mc, "rigs_05_inside_forward"));
        at(t + 121, mc -> aim(mc, -3.5, -58.6, 1.0, 0.0, 0.9, -2.6));
        at(t + 132, mc -> shot(mc, "rigs_05_inside_back"));
        return t + 134;
    }

    private static int night(int t) {
        t = row(t, 17500, 5.0, FIVE);
        for (int tick = 1; tick <= 60; tick++) {
            cars(t + tick, car -> car.turnOnDyno(0.1)); // (the engine runs with nobody in it)
        }
        open(t + 6, true, Opens.STOP_ARM, Opens.DOOR_FR);
        at(t, mc -> aim(mc, 0.0, -58.6, 0.5, -3.0, 3.0, -15.0));
        at(t + 30, mc -> shot(mc, "rigs_06_night_front"));
        at(t + 31, mc -> aim(mc, 0.0, -58.6, 0.5, 3.0, 3.0, 15.0));
        at(t + 44, mc -> shot(mc, "rigs_06_night_back"));
        at(t + 45, mc -> aim(mc, -5.0, -58.4, 0.5, -1.8, 1.0, -7.4));
        at(t + 58, mc -> shot(mc, "rigs_06_night_nose"));
        return t + 60;
    }

    /** Close by: wheels, lamps that flash, the sign, the deck. */
    private static int near(int t) {
        t = row(t, 5000, 7.0, new CarType[] {CarType.LONG_NOSE_FRAME, CarType.DAY_CAB_FRAME});
        at(t, mc -> aim(mc, -5.0, -59.4, -2.4, -2.0, 0.6, -0.6));
        at(t + 24, mc -> shot(mc, "rigs_13_wheel"));
        at(t + 25, mc -> aim(mc, -3.5, -59.2, 3.6, 1.6, 1.5, 2.4));
        at(t + 36, mc -> shot(mc, "rigs_13_deck"));
        at(t + 37, mc -> aim(mc, 3.5, -59.2, -2.0, -1.2, 0.5, -2.6));
        at(t + 48, mc -> shot(mc, "rigs_13_day_nose"));
        at(t + 49, mc -> aim(mc, 3.5, -59.0, 0.6, -3.4, 1.0, 2.2));
        at(t + 60, mc -> shot(mc, "rigs_13_day_back"));
        t = row(t + 61, 17500, 7.0, new CarType[] {CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME});
        cars(t, car -> {
            if (car.carType() == CarType.COACH_FRAME) {
                car.setCustomName(net.minecraft.network.chat.Component.literal("12 Harbor Street"));
            }
        });
        for (int tick = 1; tick <= 80; tick++) {
            cars(t + tick, car -> car.turnOnDyno(0.1));
        }
        open(t + 6, true, Opens.STOP_ARM, Opens.DOOR_FR);
        at(t, mc -> aim(mc, -3.8, -58.2, -2.0, -2.0, 0.4, -3.4));
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 34 + i * 5, mc -> shot(mc, "rigs_13_flash_" + n));
        }
        at(t + 49, mc -> aim(mc, 3.5, -57.8, -3.0, -0.6, 0.2, -2.4));
        at(t + 62, mc -> shot(mc, "rigs_13_sign"));
        return t + 64;
    }

    /** Parts for these on other frames, and other frames' parts on these. */
    private static int mixes(int t) {
        CarType rig = CarType.LONG_NOSE_FRAME;
        CarType day = CarType.DAY_CAB_FRAME;
        CarType flat = CarType.CABOVER_FRAME;
        Object[][] sets = {
                {rig, with(rig, "sleeper_high", "roof_high", "exhaust_quad_stacks", "cab_oversize"), rig, with(rig, "sleeper_studio", "roofext_deflector", "exhaust_turnout_stacks"),
                        flat, with(flat, "sleeper_studio", "roof_high", "roofext_train_horns", "cab_strip")},
                {rig, with(rig, "sleeper_aero", "bumper_front_moose", "lights_square", "roofext_train_horns"), day, with(day, "-tow_gear", "-sleeper", "rear_flatbed"),
                        flat, with(flat, "-tow_gear", "-sleeper", "rear_bed", "tire_monster")},
                {CarType.PICKUP_FRAME, with(CarType.PICKUP_FRAME, "front_rig", "grille_rig", "exhaust_turnout_stacks", "roof_hard", "cab_markers", "bumper_front_texas"),
                        CarType.VAN_FRAME, with(CarType.VAN_FRAME, "cab_sign", "bumper_front_bus", "mirror_bus", "roofext_ac"),
                        CarType.MONSTER_FRAME, with(CarType.MONSTER_FRAME, "roof_hard", "cab_oversize", "exhaust_single_stack", "roofext_trumpets")},
                {CarType.SCHOOL_BUS_FRAME, with(CarType.SCHOOL_BUS_FRAME, "front_rig", "grille_rig", "bumper_front_texas", "exhaust_turnout_stacks", "door_school", "rear_coach"),
                        CarType.COACH_FRAME, with(CarType.COACH_FRAME, "rear_school", "roof_ribbed", "cab_warning", "stoparm_lit"),
                        CarType.LIMO_FRAME, with(CarType.LIMO_FRAME, "cab_sign", "mirror_bus")}};
        for (int s = 0; s < sets.length; s++) {
            Object[] set = sets[s];
            int n = s;
            t = row(t, 5000, 5.4, new CarType[] {(CarType) set[0], (CarType) set[2], (CarType) set[4]}, (Build) set[1], (Build) set[3], (Build) set[5]);
            at(t, mc -> aim(mc, 0.0, -58.6, 0.5, -5.0, 3.0, -10.5));
            at(t + 26, mc -> shot(mc, "rigs_07_mixes_" + n + "_front"));
            at(t + 27, mc -> aim(mc, 0.0, -58.6, 0.5, 6.0, 4.4, 10.5));
            at(t + 40, mc -> shot(mc, "rigs_07_mixes_" + n + "_back"));
            t += 42;
        }
        return t;
    }

    /** Into bed behind the cab. */
    private static int sleep(int t) {
        CarType rig = CarType.LONG_NOSE_FRAME;
        t = row(t, 13500, 5.0, new CarType[] {rig}, with(rig, "sleeper_studio"));
        at(t, mc -> aim(mc, 0.0, -58.4, 2.0, 5.2, 0.9, 2.2));
        at(t + 24, mc -> shot(mc, "rigs_08_sleeper_door"));
        at(t + 25, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> player.moveTo(CARS.getFirst().bedDoor()));
        });
        at(t + 28, mc -> DevShowcase.turnHead(mc, 90.0F, 10.0F));
        at(t + 40, mc -> shot(mc, "rigs_08_hint"));
        at(t + 41, mc -> server(mc, player -> Assembly.act(player, CARS.getFirst(), CustomCarActionPayload.USE, PartSlot.SLEEPER)));
        at(t + 60, mc -> shot(mc, "rigs_08_in_bed"));
        at(t + 61, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(t + 70, mc -> shot(mc, "rigs_08_in_bed_behind"));
        at(t + 71, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> player.stopSleepInBed(true, true));
        });
        return t + 76;
    }

    /** Inside the sleepers, by day: from between the seats, and from each bunk. */
    private static int bunks(int t) {
        CarType rig = CarType.LONG_NOSE_FRAME;
        for (String sleeper : new String[] {"sleeper_flat", "sleeper_studio", "sleeper_high", "sleeper_aero", "sleeper_show"}) {
            t = row(t, 5000, 5.0, new CarType[] {rig}, with(rig, sleeper));
            at(t, mc -> aim(mc, 0.3, -58.3, 3.0, 0.2, 0.5, -2.6));
            at(t + 24, mc -> shot(mc, "rigs_12_" + sleeper + "_cab"));
            at(t + 25, mc -> {
                net.minecraft.world.phys.Vec3 bed = CARS.getFirst().bedSpot(0);
                aim(mc, bed.x - 1.0, bed.y + 0.2, bed.z - 0.1, 1.5, 0.4, 0.1);
            });
            at(t + 38, mc -> shot(mc, "rigs_12_" + sleeper + "_bed"));
            at(t + 39, mc -> {
                net.minecraft.world.phys.Vec3 bed = CARS.getFirst().bedSpot(0);
                aim(mc, bed.x, bed.y + 0.4, bed.z - 1.0, 0.1, 0.3, 1.0);
            });
            at(t + 52, mc -> shot(mc, "rigs_12_" + sleeper + "_forward"));
            t += 54;
        }
        t = row(t, 5000, 5.0, new CarType[] {CarType.DAY_CAB_FRAME});
        at(t, mc -> aim(mc, 0.0, -59.2, -2.0, -1.0, 0.4, -2.4));
        at(t + 24, mc -> shot(mc, "rigs_12_day_cab_nose"));
        return t + 26;
    }

    /** Hitched up, away, and round a corner. */
    private static int drive(int t) {
        CarType rig = CarType.LONG_NOSE_FRAME;
        t = row(t, 2000, 5.0, new CarType[] {rig});
        at(t + 1, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int z = -90; z < 200; z++) {
                    for (int x = -30; x <= 30; x++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                CustomCar car = CARS.getFirst();
                car.moveTo(0.5, -60.0, -40.0, 0.0F, 0.0F);
                TrailerEntity trailer = DevShowcase.behind(level, TrailerType.BOX_TRAILER, car, 0.0F);
                trailer.startRiding(car, true);
                player.startRiding(car, true);
            });
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        at(t + 20, mc -> DevShowcase.turnHead(mc, 60.0F, 14.0F));
        at(t + 34, mc -> {
            shot(mc, "rigs_09_hitched");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            DevShowcase.turnHead(mc, 0.0F, 6.0F);
        });
        at(t + 44, mc -> {
            shot(mc, "rigs_09_driver");
            DevShowcase.turnHead(mc, 180.0F, 6.0F);
        });
        at(t + 54, mc -> {
            shot(mc, "rigs_09_looking_back");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            DevShowcase.turnHead(mc, 30.0F, 20.0F);
            mc.options.keyUp.setDown(true);
        });
        for (int i = 1; i <= 3; i++) {
            at(t + 54 + i * 40, mc -> com.reiko.cars.ReikoCars.LOGGER.info("Rigs: hauling at {} mph", String.format("%.1f",
                    Math.abs(CARS.getFirst().displaySpeed()) * 20.0 * 2.237)));
        }
        at(t + 174, mc -> mc.options.keyLeft.setDown(true));
        at(t + 200, mc -> shot(mc, "rigs_09_turning"));
        at(t + 214, mc -> {
            shot(mc, "rigs_09_turned");
            mc.options.keyLeft.setDown(false);
            mc.options.keyUp.setDown(false);
            press(mc, DriverControls.DOOR, false);
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().getEntitiesOfClass(TrailerEntity.class, CARS.getFirst().getBoundingBox().inflate(40.0)).forEach(TrailerEntity::discard);
            });
        });
        return t + 218;
    }

    /** For the Car Manual and the thread. */
    private static int hero(int t) {
        CarType rig = CarType.LONG_NOSE_FRAME;
        t = row(t, 1500, 4.6, new CarType[] {CarType.DAY_CAB_FRAME, rig, CarType.CABOVER_FRAME});
        cars(t + 1, car -> car.moveTo(car.getX(), car.getY(), Math.abs(car.getX()) > 1.0 ? 2.4 : 0.0, 180.0F + (float) car.getX() * 3.5F, 0.0F));
        at(t, mc -> aim(mc, 0.0, -58.7, 0.0, -1.7, 0.5, -7.6));
        at(t + 28, mc -> shot(mc, "rigs_10_rigs"));
        t = row(t + 29, 1500, 5.4, new CarType[] {CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME});
        cars(t + 1, car -> {
            car.moveTo(car.getX(), car.getY(), 0.5, 180.0F + (float) car.getX() * 5.0F, 0.0F);
            if (car.carType() == CarType.COACH_FRAME) {
                car.setCustomName(net.minecraft.network.chat.Component.literal("12 Harbor"));
            }
        });
        open(t + 6, true, Opens.DOOR_FR, Opens.STOP_ARM);
        at(t, mc -> aim(mc, 0.0, -58.6, 0.0, 1.8, 0.7, -7.6));
        at(t + 34, mc -> shot(mc, "rigs_11_buses"));
        return t + 36;
    }
}
