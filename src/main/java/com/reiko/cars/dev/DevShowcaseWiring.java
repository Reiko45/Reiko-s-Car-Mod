package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.wiring.WiringClient;
import com.reiko.cars.client.wiring.WiringScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import com.reiko.cars.wiring.WiringWork;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;

/** Custom cars' wiring: ./gradlew runClient -Pshowcase=wiring (or wiring:cabin, look, lights, smoke, screen, camera, keys, horns, trouble, rigs, cars, guide). */
final class DevShowcaseWiring {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final CarType[] FIVE = {CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.HOT_ROD_FRAME, CarType.PICKUP_FRAME, CarType.LIMO_FRAME};
    private static final String[][] KITS = {
            {"fuse_glass", "switches_toggle", "horn_aooga", "smoke_bubbles", "glight_beacon", "opener_poppers", "camera_tube"},
            {"fuse_blade", "switches_rocker", "horn_twin", "smoke_machine", "glight_strobe", "opener_motors", "camera_color"},
            {"fuse_homemade", "switches_arcade", "horn_musical", "smoke_fog", "glight_search", "opener_poppers", "camera_sonar"},
            {"fuse_relay", "switches_cockpit", "horn_train", "smoke_screen", "glight_rock", "opener_motors", "camera_night"},
            {"fuse_relay", "switches_touch", "horn_air", "smoke_machine", "glight_beacon", "opener_motors", "camera_color"}};

    private DevShowcaseWiring() {
    }

    private static Build kitted(int which, String... more) {
        List<String> parts = new ArrayList<>(List.of(KITS[which]));
        parts.addAll(List.of(more));
        return DevShowcaseMoving.with(FIVE[which], parts.toArray(String[]::new));
    }

    /** {@code types} side by side, all wired up, with the switches in {@code thrown} on. */
    private static int row(int t, long time, CarType[] types, Build[] builds, double apart, int thrown) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.stopRiding();
                level.setDayTime(time);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -20; x <= 20; x++) {
                    for (int z = -12; z <= 16; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < types.length; i++) {
                    CustomCar car = custom(level, types[i], builds[i], (i - (types.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setWiring(WiringWork.suggest(car));
                    car.electrics().setThrown(thrown);
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static void click(Minecraft mc, double x, double y, int button) {
        Screen screen = mc.screen;
        double left = (screen.width - 412) / 2 + x;
        double top = (screen.height - 228) / 2 + y;
        screen.mouseClicked(left, top, button);
        screen.mouseReleased(left, top, button);
    }

    private static CustomCar mine(Minecraft mc) {
        return mc.level.getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(-40, -70, -60, 40, -40, 60)).getFirst();
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(7) : "";
        int t = 20;
        Build[] all = {kitted(0), kitted(1), kitted(2), kitted(3), kitted(4)};
        if (only.isEmpty() || only.contains("cabin")) {
            t = row(t, 5000, FIVE, all, 6.0, 0b0101);
            for (int i = 0; i < FIVE.length; i++) {
                int n = i;
                at(t + 4, mc -> server(mc, player -> player.startRiding(CARS.get(n), true)));
                at(t + 9, mc -> DevShowcase.turnHead(mc, 180.0F + 0.0F, 8.0F));
                at(t + 24, mc -> shot(mc, "wiring_01_cabin_" + n + "_ahead"));
                at(t + 25, mc -> DevShowcase.turnHead(mc, 180.0F + 28.0F, 32.0F));
                at(t + 28, mc -> shot(mc, "wiring_01_cabin_" + n + "_panel"));
                at(t + 29, mc -> server(mc, player -> player.stopRiding()));
                t += 32;
            }
        }
        if (only.isEmpty() || only.contains("look")) {
            t = row(t, 5000, FIVE, all, 6.0, 0);
            at(t, mc -> aim(mc, 0.0, -59.2, 0.5, -5.0, 5.0, -14.0));
            at(t + 24, mc -> shot(mc, "wiring_02_look"));
            for (int i = 0; i < FIVE.length; i++) {
                int n = i;
                at(t + 25 + i * 18, mc -> aim(mc, -12.0 + n * 6.0, -59.2, 0.5, -2.6, 1.5, -4.2));
                at(t + 33 + i * 18, mc -> shot(mc, "wiring_02_look_" + n + "_front"));
                at(t + 34 + i * 18, mc -> aim(mc, -12.0 + n * 6.0, -59.2, 0.5, 2.6, 1.5, 4.4));
                at(t + 42 + i * 18, mc -> shot(mc, "wiring_02_look_" + n + "_back"));
            }
            t += 120;
        }
        if (only.isEmpty() || only.contains("lights")) {
            t = row(t, 18000, FIVE, all, 6.0, 0b0001);
            at(t, mc -> aim(mc, 0.0, -59.2, -1.0, -4.0, 5.0, -15.0));
            at(t + 28, mc -> shot(mc, "wiring_03_lights"));
            for (int i = 0; i < FIVE.length; i++) {
                int n = i;
                at(t + 29 + i * 24, mc -> aim(mc, -12.0 + n * 6.0, -59.0, 0.0, -3.4, 1.8, -5.2));
                at(t + 38 + i * 24, mc -> shot(mc, "wiring_03_light_" + n + "_a"));
                at(t + 43 + i * 24, mc -> shot(mc, "wiring_03_light_" + n + "_b"));
                at(t + 47 + i * 24, mc -> shot(mc, "wiring_03_light_" + n + "_c"));
            }
            t += 155;
        }
        if (only.isEmpty() || only.contains("smoke")) {
            String[] makers = {"smoke_bubbles", "smoke_machine", "smoke_fog", "smoke_screen"};
            for (int i = 0; i < makers.length; i++) {
                int n = i;
                t = row(t, 5000, new CarType[] {FIVE[3]}, new Build[] {DevShowcaseMoving.with(FIVE[3], "fuse_relay", "switches_cockpit", makers[i])}, 6.0, 0b0001);
                at(t, mc -> aim(mc, 0.0, -59.2, 1.5, 4.6, 2.6, 6.8));
                at(t + 30, mc -> shot(mc, "wiring_04_" + makers[n] + "_a"));
                at(t + 90, mc -> shot(mc, "wiring_04_" + makers[n] + "_b"));
                t += 92;
            }
        }
        if (only.isEmpty() || only.contains("drive")) {
            String[] makers = {"smoke_machine", "smoke_bubbles", "smoke_fog", "smoke_screen"};
            for (int i = 0; i < makers.length; i++) {
                int n = i;
                t = row(t, 5000, new CarType[] {FIVE[1]}, new Build[] {DevShowcaseMoving.with(FIVE[1], "fuse_relay", "switches_cockpit", makers[i])}, 6.0, 0b0001);
                at(t, mc -> server(mc, player -> {
                    CARS.getFirst().moveTo(0.5, -60.0, 14.5, 180.0F, 0.0F);
                    player.startRiding(CARS.getFirst(), true);
                }));
                at(t + 10, mc -> {
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    DevShowcase.turnHead(mc, 180.0F + 125.0F, 14.0F);
                    mc.options.keyUp.setDown(true);
                });
                at(t + 40, mc -> shot(mc, "wiring_08_" + makers[n] + "_a"));
                at(t + 60, mc -> {
                    shot(mc, "wiring_08_" + makers[n] + "_b");
                    mc.options.keyUp.setDown(false);
                });
                t += 62;
            }
        }
        if (only.isEmpty() || only.contains("touch")) {
            Build[] touch = new Build[FIVE.length];
            for (int i = 0; i < touch.length; i++) {
                touch[i] = DevShowcaseMoving.with(FIVE[i], "fuse_relay", "switches_touch", "horn_twin", "smoke_machine", "glight_beacon", "opener_motors", "camera_color");
            }
            t = row(t, 5000, FIVE, touch, 6.0, 0b0101);
            for (int i = 0; i < FIVE.length; i++) {
                int n = i;
                at(t + 3, mc -> server(mc, player -> player.startRiding(CARS.get(n), true)));
                at(t + 8, mc -> DevShowcase.turnHead(mc, 180.0F + 34.0F, 44.0F));
                at(t + 12, mc -> shot(mc, "wiring_09_touch_" + n));
                at(t + 13, mc -> server(mc, player -> player.stopRiding()));
                t += 15;
            }
        }
        if (only.isEmpty() || only.contains("screen")) {
            t = row(t, 5000, new CarType[] {FIVE[3]}, new Build[] {kitted(3)}, 6.0, 0);
            at(t, mc -> aim(mc, 0.0, -59.2, 0.5, -2.6, 1.5, -4.2));
            at(t + 3, mc -> server(mc, player -> CARS.getFirst().setWiring(Wiring.NONE)));
            at(t + 14, mc -> {
                mc.options.hideGui = false;
                WiringScreen.open(mine(mc));
                DevShowcase.hover(mc, 2.0, 2.0);
            });
            at(t + 20, mc -> shot(mc, "wiring_05_screen_empty"));
            at(t + 21, mc -> server(mc, player -> {
                Wiring wiring = WiringWork.suggest(CARS.getFirst());
                Circuit train = wiring.circuit(1);
                CARS.getFirst().setWiring(wiring.with(6, new Circuit(Source.DOOR, Device.HAZARDS.bit() | Device.CAR_HORN.bit(), 9, false, 5, Circuit.State.BLOWN, true))
                        .with(8, new Circuit(Source.IGNITION, Device.LIGHTS.bit(), 2, false, 10, Circuit.State.BURNT, false)).withName(0, "Rocks"));
                ReikoCars.LOGGER.info("Wiring: {} and {}", train, wiring);
            }));
            at(t + 30, mc -> shot(mc, "wiring_05_screen_full"));
            at(t + 31, mc -> click(mc, 200, 28 + 22, 0));
            at(t + 34, mc -> shot(mc, "wiring_05_screen_circuit"));
            at(t + 35, mc -> click(mc, 40, 28 + 7, 1));
            at(t + 38, mc -> shot(mc, "wiring_05_screen_switch"));
            at(t + 39, mc -> mc.setScreen(null));
            t += 42;
        }
        if (only.isEmpty() || only.contains("camera")) {
            t = camera(t);
        }
        if (only.isEmpty() || only.contains("keys")) {
            t = row(t, 5000, new CarType[] {FIVE[1]}, new Build[] {kitted(1)}, 6.0, 0b0011);
            at(t + 4, mc -> server(mc, player -> player.startRiding(CARS.getFirst(), true)));
            at(t + 9, mc -> {
                mc.options.hideGui = false;
                DevShowcase.turnHead(mc, 180.0F + 0.0F, 8.0F);
            });
            at(t + 20, mc -> shot(mc, "wiring_07_hints"));
            at(t + 21, mc -> press(mc, WiringClient.SWITCHES, true));
            at(t + 26, mc -> shot(mc, "wiring_07_switches"));
            at(t + 27, mc -> press(mc, WiringClient.SWITCHES, false));
            at(t + 28, mc -> DevShowcase.turnHead(mc, 180.0F + 28.0F, 32.0F));
            at(t + 32, mc -> shot(mc, "wiring_07_looking"));
            t += 36;
        }
        if (only.isEmpty() || only.contains("horns")) { // to be heard, with somewhere for the sound to go: ~/.alsoftrc with drivers=wave and a file does
            String[] horns = {"horn_twin", "horn_aooga", "horn_musical", "horn_air", "horn_train", "horn_beeper"};
            for (int i = 0; i < horns.length; i++) {
                String horn = horns[i];
                t = row(t, 5000, new CarType[] {FIVE[0]}, new Build[] {DevShowcaseMoving.with(FIVE[0], "fuse_relay", "switches_cockpit", horn)}, 6.0, 0);
                at(t + 1, mc -> server(mc, player -> {
                    CARS.getFirst().setWiring(new Wiring(List.of(new Circuit(Source.HORN_BUTTON, Device.HORN.bit(), 14, true, 40, Circuit.State.OK, false)), 0, List.of()));
                    player.startRiding(CARS.getFirst(), true);
                }));
                at(t + 20, mc -> {
                    ReikoCars.LOGGER.info("Wiring: {} starts", horn);
                    press(mc, com.reiko.cars.client.ReikoCarsClient.HORN, true);
                });
                at(t + 60, mc -> {
                    ReikoCars.LOGGER.info("Wiring: {} stops, power {}", horn, mine(mc).isPowered(Device.HORN));
                    press(mc, com.reiko.cars.client.ReikoCarsClient.HORN, false);
                });
                t += 90;
            }
        }
        if (only.isEmpty() || only.contains("trouble")) { // a train horn on thin wire, with a coin for a fuse
            Build build = DevShowcaseMoving.with(FIVE[1], "fuse_blade", "switches_rocker", "horn_train", "glight_rock", "smoke_fog");
            t = row(t, 5000, new CarType[] {FIVE[1]}, new Build[] {build}, 6.0, 0b00001);
            at(t, mc -> server(mc, player -> {
                CARS.getFirst().setWiring(new Wiring(List.of(new Circuit(Source.SWITCH_1, Device.HORN.bit(), 14, false, Circuit.COIN, Circuit.State.OK, false),
                        new Circuit(Source.SWITCH_2, Device.LIGHTS.bit(), 4, false, 5, Circuit.State.OK, false), new Circuit(Source.SWITCH_3, Device.SMOKE.bit(), 11, true, 30, Circuit.State.OK, false),
                        new Circuit(Source.SWITCH_4, Device.HAZARDS.bit(), 13, false, 10, Circuit.State.BLOWN, false)), 0, List.of()));
                player.startRiding(CARS.getFirst(), true);
            }));
            at(t + 8, mc -> {
                mc.options.hideGui = false;
                DevShowcase.turnHead(mc, 180.0F + 38.0F, 36.0F);
            });
            for (int i = 0; i < 4; i++) {
                int n = i;
                at(t + 20 + i * 20, mc -> shot(mc, "wiring_10_trouble_" + n));
            }
            t += 86;
        }
        if (only.isEmpty() || only.contains("rigs")) {
            t = rigs(t);
        }
        if (only.isEmpty() || only.contains("cars")) {
            t = cars(t);
        }
        if (only.isEmpty() || only.contains("guide")) {
            t = guide(t);
        }
        at(t + 5, mc -> mc.stop());
    }

    private static int examples(int t, long time, double apart, int thrown) {
        List<Examples.Wild> all = Examples.wired().subList(0, 3); // (the rest are DevShowcaseDash's)
        t = row(t, time, all.stream().map(Examples.Wild::type).toArray(CarType[]::new), all.stream().map(Examples.Wild::build).toArray(Build[]::new), apart, thrown);
        at(t, mc -> server(mc, player -> {
            for (int i = 0; i < all.size(); i++) {
                CARS.get(i).setWiring(all.get(i).wiring());
                CARS.get(i).setColor(all.get(i).color());
            }
        }));
        return t;
    }

    /** The three finished ones: outside by day and by night, and at the wheel. */
    private static int cars(int t) {
        t = examples(t, 5000, 6.5, 0);
        at(t + 2, mc -> aim(mc, 0.5, -59.2, 0.5, -3.6, 3.2, -9.0));
        at(t + 24, mc -> shot(mc, "wiring_20_cars"));
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 25, mc -> server(mc, player -> player.startRiding(CARS.get(n), true)));
            at(t + 32, mc -> DevShowcase.turnHead(mc, 180.0F + 24.0F, 30.0F));
            at(t + 36, mc -> shot(mc, "wiring_21_inside_" + n));
            at(t + 37, mc -> server(mc, player -> player.stopRiding()));
            t += 14;
        }
        t += 40;
        t = examples(t, 13600, 6.5, 0b0000111);
        at(t + 2, mc -> aim(mc, 0.5, -59.2, 1.5, -4.0, 3.0, -9.0));
        at(t + 40, mc -> shot(mc, "wiring_22_dusk"));
        at(t + 47, mc -> shot(mc, "wiring_22_dusk_b"));
        at(t + 48, mc -> aim(mc, 0.5, -59.2, 1.5, 5.0, 3.0, 9.5));
        at(t + 58, mc -> shot(mc, "wiring_23_dusk_back"));
        return t + 60;
    }

    /** The big ones: outside, at the wheel, by night, and backing up. */
    private static int rigs(int t) {
        CarType[] types = {CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME, CarType.CABOVER_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME};
        String[][] kits = {KITS[4], KITS[3], {"fuse_blade", "switches_rocker", "horn_train", "smoke_machine", "glight_strobe", "opener_motors", "camera_sonar"},
                {"fuse_glass", "switches_toggle", "horn_aooga", "smoke_bubbles", "glight_search", "opener_poppers", "camera_tube"}, {"fuse_relay", "switches_cockpit", "horn_musical", "smoke_fog",
                "glight_beacon", "opener_motors", "camera_color"}};
        Build[] builds = new Build[5];
        for (int i = 0; i < 5; i++) {
            builds[i] = DevShowcaseMoving.with(types[i], kits[i]);
        }
        t = row(t, 5000, types, builds, 8.0, 0);
        at(t, mc -> aim(mc, 0.0, -58.5, 0.5, -5.0, 6.0, -17.0));
        at(t + 24, mc -> shot(mc, "wiring_40_rigs"));
        t += 25;
        for (int i = 0; i < 5; i++) {
            int n = i;
            double x = -16.0 + n * 8.0;
            at(t, mc -> {
                mc.options.fov().set(42);
                aim(mc, x, -58.4, -1.5, 3.4, 2.6, -5.6);
            });
            at(t + 8, mc -> shot(mc, "wiring_41_rig_" + n + "_front"));
            at(t + 9, mc -> aim(mc, x, -59.2, 4.0, 2.4, 0.6, 5.0));
            at(t + 17, mc -> {
                shot(mc, "wiring_41_rig_" + n + "_back");
                mc.options.fov().set(70);
            });
            at(t + 18, mc -> server(mc, player -> player.startRiding(CARS.get(n), true)));
            at(t + 23, mc -> DevShowcase.turnHead(mc, 180.0F + 6.0F, 14.0F));
            at(t + 28, mc -> shot(mc, "wiring_42_wheel_" + n + "_ahead"));
            at(t + 29, mc -> DevShowcase.turnHead(mc, 180.0F + 34.0F, 36.0F));
            at(t + 32, mc -> shot(mc, "wiring_42_wheel_" + n + "_panel"));
            at(t + 33, mc -> server(mc, player -> player.stopRiding()));
            t += 35;
        }
        t = row(t, 18000, types, builds, 8.0, 0b0001);
        at(t, mc -> aim(mc, 0.0, -58.5, 0.5, -5.0, 6.0, -17.0));
        at(t + 24, mc -> shot(mc, "wiring_43_night"));
        t += 25;
        for (int i = 0; i < 2; i++) {
            int n = i == 0 ? 1 : 4;
            t = row(t, 5000, new CarType[] {types[n]}, new Build[] {builds[n]}, 8.0, 0);
            at(t, mc -> server(mc, player -> {
                player.serverLevel().setBlockAndUpdate(new BlockPos(-2, -60, 9), Blocks.RED_CONCRETE.defaultBlockState());
                player.startRiding(CARS.getFirst(), true);
            }));
            at(t + 8, mc -> {
                mc.options.hideGui = false;
                DevShowcase.turnHead(mc, 180.0F + 8.0F, 14.0F);
            });
            at(t + 20, mc -> mc.options.keyDown.setDown(true));
            at(t + 40, mc -> {
                mc.options.keyDown.setDown(false);
                shot(mc, "wiring_44_backing_" + n);
            });
            t += 44;
        }
        return t;
    }

    /** For the Car Manual's pictures: with -PwindowSize=854x480. */
    private static int guide(int t) {
        Examples.Wild spy = Examples.wired("spy_car");
        t = row(t, 5000, new CarType[] {spy.type()}, new Build[] {spy.build()}, 6.0, 0);
        at(t, mc -> {
            aim(mc, 0.0, -59.2, 0.5, -2.6, 1.5, -4.2);
            server(mc, player -> CARS.getFirst().setWiring(spy.wiring()));
        });
        at(t + 20, mc -> {
            mc.options.hideGui = false;
            WiringScreen.open(mine(mc));
            DevShowcase.hover(mc, 2.0, 2.0);
        });
        at(t + 28, mc -> click(mc, 200, 28 + 32, 0));
        at(t + 32, mc -> shot(mc, "wiring_30_screen"));
        at(t + 33, mc -> mc.setScreen(null));
        t += 34;

        t = row(t, 5000, new CarType[] {FIVE[3]}, new Build[] {kitted(3)}, 6.0, 0b00110101);
        at(t + 2, mc -> server(mc, player -> player.startRiding(CARS.getFirst(), true)));
        at(t + 8, mc -> {
            mc.options.fov().set(45);
            DevShowcase.turnHead(mc, 180.0F + 38.0F, 44.0F);
        });
        at(t + 16, mc -> {
            shot(mc, "wiring_31_panel");
            mc.options.fov().set(70);
        });
        t += 18;

        t = row(t, 18000, new CarType[] {FIVE[3], FIVE[2]}, new Build[] {kitted(3), kitted(2)}, 4.4, 0b0001);
        at(t, mc -> aim(mc, 0.0, -59.4, 0.0, -2.6, 1.7, -5.4));
        at(t + 30, mc -> shot(mc, "wiring_33_lights"));
        t += 32;

        String[] parts = {"fuse_relay", "switches_cockpit", "smoke_machine"};
        Build smoky = DevShowcaseMoving.with(CarType.ROADSTER_FRAME, parts);
        t = row(t, 5000, new CarType[] {CarType.ROADSTER_FRAME}, new Build[] {smoky.with(com.reiko.cars.custom.PartSlot.SMOKE_MAKER, smoky.get(com.reiko.cars.custom.PartSlot.SMOKE_MAKER).withColor(0x8B4BE0))},
                6.0, 0b0001);
        at(t, mc -> server(mc, player -> {
            CARS.getFirst().moveTo(0.5, -60.0, 14.5, 180.0F, 0.0F);
            player.startRiding(CARS.getFirst(), true);
        }));
        at(t + 10, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.hideGui = true;
            DevShowcase.turnHead(mc, 180.0F + 146.0F, 12.0F);
            mc.options.keyUp.setDown(true);
        });
        at(t + 50, mc -> {
            shot(mc, "wiring_32_smoke");
            mc.options.keyUp.setDown(false);
        });
        return t + 52;
    }

    /** Backing up to a wall, some fences, a cow and another car, by day and by night. */
    private static int camera(int t) {
        for (int i = 0; i < 4; i++) {
            int[] which = {1, 0, 3, 2};
            int n = which[i];
            boolean night = n == 3;
            t = row(t, night ? 18000 : 5000, new CarType[] {FIVE[n]}, new Build[] {kitted(n)}, 6.0, 0);
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int x = -9; x <= 9; x++) {
                    for (int y = 0; y < 5; y++) {
                        level.setBlockAndUpdate(new BlockPos(x, -60 + y, 14), (x + y & 1) == 0 ? Blocks.BRICKS.defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState());
                    }
                }
                level.setBlockAndUpdate(new BlockPos(-3, -60, 7), Blocks.RED_CONCRETE.defaultBlockState()); // on the car's left, looking back: the right of it
                level.setBlockAndUpdate(new BlockPos(2, -60, 6), Blocks.OAK_FENCE.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(3, -60, 6), Blocks.OAK_FENCE.defaultBlockState());
                net.minecraft.world.entity.Entity cow = EntityType.COW.create(level);
                cow.moveTo(-1.0, -60.0, 8.5, 40.0F, 0.0F);
                ((net.minecraft.world.entity.Mob) cow).setNoAi(true);
                cow.addTag("wiring");
                level.addFreshEntity(cow);
                player.startRiding(CARS.getFirst(), true);
            }));
            at(t + 8, mc -> {
                mc.options.hideGui = false;
                DevShowcase.turnHead(mc, 180.0F + 8.0F, 14.0F);
            });
            at(t + 20, mc -> mc.options.keyDown.setDown(true));
            at(t + 34, mc -> shot(mc, "wiring_06_camera_" + n + "_a"));
            at(t + 40, mc -> {
                mc.options.keyLeft.setDown(true);
                shot(mc, "wiring_06_camera_" + n + "_b");
            });
            at(t + 50, mc -> {
                mc.options.keyDown.setDown(false);
                mc.options.keyLeft.setDown(false);
                shot(mc, "wiring_06_camera_" + n + "_c");
            });
            at(t + 52, mc -> server(mc, player -> {
                player.stopRiding();
                player.serverLevel().getEntities(EntityType.COW, cow -> cow.getTags().contains("wiring")).forEach(net.minecraft.world.entity.Entity::discard);
            }));
            t += 56;
        }
        return t;
    }
}
