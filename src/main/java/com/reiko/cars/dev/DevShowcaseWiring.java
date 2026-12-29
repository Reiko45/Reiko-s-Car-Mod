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

/** Custom cars' wiring: ./gradlew runClient -Pshowcase=wiring (or wiring:cabin, look, lights, smoke, screen, camera, keys, trouble). */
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
        at(t + 5, mc -> mc.stop());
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
