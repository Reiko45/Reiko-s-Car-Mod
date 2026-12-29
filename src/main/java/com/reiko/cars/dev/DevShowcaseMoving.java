package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** What opens on a custom car: ./gradlew runClient -Pshowcase=moving (or moving:doors, tops, windows, lights, wing, poses, keys). */
final class DevShowcaseMoving {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseMoving() {
    }

    /** One of the examples, with {@code parts} on it instead of what's there. */
    static Build with(CarType type, String... parts) {
        Build build = Examples.of(type);
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (com.reiko.cars.custom.FrameKind.of(type).has(slot)) {
                    build = build.with(slot, Fitted.tight(part).withColor(com.reiko.cars.custom.CustomPartItem.isTwoColored(part) ? part.factoryColor() : Examples.color(type)));
                }
            }
        }
        return build;
    }

    private static int row(int t, long time, CarType[] types, Build[] builds, double apart) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(time);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -16; x <= 16; x++) {
                    for (int z = -8; z <= 8; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < types.length; i++) {
                    CARS.add(custom(level, types[i], builds[i], (i - (types.length - 1) / 2.0) * apart, 0.5, 180.0F));
                }
            });
        });
        return t + 1;
    }

    private static void open(int t, boolean open, Opens... what) {
        at(t, mc -> server(mc, player -> CARS.forEach(car -> {
            for (Opens one : what) {
                car.openings().show(one, open);
            }
        })));
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(7) : "";
        int t = 20;
        if (only.isEmpty() || only.contains("doors")) {
            CarType[] types = {CarType.SPORT_FRAME, CarType.SPORT_FRAME, CarType.SPORT_FRAME, CarType.MICRO_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME};
            t = row(t, 5000, types, new Build[] {with(types[0], "hinges_scissor"), with(types[1], "hinges_butterfly"), with(types[2], "hinges_gullwing", "roof_hard"), with(types[3]),
                    with(types[4], "hinges_coach"), with(types[5])}, 5.0);
            at(t, mc -> aim(mc, 0.0, -59.2, 0.5, -4.0, 4.0, -13.0));
            int all = t + 24;
            open(all, true, Opens.DOOR_FL, Opens.DOOR_FR, Opens.DOOR_RL, Opens.DOOR_RR);
            at(all + 6, mc -> shot(mc, "moving_01_doors_opening"));
            at(all + 20, mc -> shot(mc, "moving_02_doors_open"));
            for (int i = 0; i < types.length; i++) {
                int n = i;
                at(all + 21 + i * 10, mc -> aim(mc, -12.5 + n * 5.0, -59.2, 0.5, -3.0, 1.4, -4.2));
                at(all + 30 + i * 10, mc -> shot(mc, "moving_03_door_" + n));
            }
            t = all + 90;
        }
        if (only.isEmpty() || only.contains("tops")) {
            CarType[] types = {CarType.SPORT_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.ROADSTER_FRAME, CarType.LIMO_FRAME, CarType.COMPACT_FRAME};
            t = row(t, 5000, types, new Build[] {with(types[0], "roof_flip", "rear_notchback"), with(types[1], "roof_folding"), with(types[2], "roof_flip"), with(types[3], "roof_folding", "windshield_clear"),
                    with(types[4], "roof_folding"), with(types[5], "roof_sunroof")}, 5.0);
            at(t, mc -> aim(mc, 0.0, -59.2, 0.5, 4.0, 4.6, 12.0));
            int all = t + 24;
            at(all, mc -> shot(mc, "moving_04_tops_up"));
            open(all, true, Opens.TOP);
            for (int i = 0; i < 6; i++) {
                int n = i;
                at(all + 14 + i * 10, mc -> shot(mc, "moving_05_tops_" + n));
            }
            at(all + 80, mc -> shot(mc, "moving_06_tops_down"));
            for (int i = 0; i < types.length; i++) {
                int n = i;
                at(all + 81 + i * 10, mc -> aim(mc, -12.5 + n * 5.0, -59.2, 0.5, 2.6, 2.0, 4.2));
                at(all + 90 + i * 10, mc -> shot(mc, "moving_07_top_" + n));
            }
            t = all + 150;
        }
        if (only.isEmpty() || only.contains("windows")) { // going down into the doors, from low down beside them
            String[] doors = {"door_plain", "door_armored", "door_retro", "door_sculpted"};
            CarType[] types = {CarType.CRUISER_FRAME, CarType.MIDSIZE_FRAME, CarType.ROADSTER_FRAME, CarType.COMPACT_FRAME};
            for (int i = 0; i < types.length; i++) {
                int n = i;
                t = row(t, 5000, new CarType[] {types[i]}, new Build[] {with(types[i], "windshield_clear", "roof_folding", doors[i])}, 5.0);
                at(t, mc -> aim(mc, 0.0, -59.35, 0.2, -3.0, 0.15, 0.7));
                at(t + 22, mc -> shot(mc, "moving_26_windows_" + n + "_0"));
                open(t + 23, true, Opens.TOP);
                for (int k = 1; k <= 7; k++) {
                    int shot = k;
                    at(t + 24 + k * 3, mc -> shot(mc, "moving_26_windows_" + n + "_" + shot));
                }
                t += 48;
            }
        }
        if (only.isEmpty() || only.contains("lights")) {
            CarType[] types = {CarType.SPORT_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.ROADSTER_FRAME, CarType.COMPACT_FRAME, CarType.HOT_ROD_FRAME};
            t = row(t, 5000, types, new Build[] {with(types[0]), with(types[1], "lights_popup"), with(types[2], "lights_shutter", "grille_bars"), with(types[3], "lights_popup"), with(types[4], "lights_popup"),
                    with(types[5], "lights_shutter")}, 5.0);
            for (int round = 0; round < 2; round++) {
                int all = t + 20 + round * 84;
                boolean up = round == 1;
                open(all, up, Opens.LIGHT_L, Opens.LIGHT_R);
                for (int i = 0; i < types.length; i++) {
                    int n = i;
                    at(all + 1 + i * 12, mc -> aim(mc, -12.5 + n * 5.0, -59.4, -0.6, -1.7, 0.9, -3.6));
                    at(all + 12 + i * 12, mc -> shot(mc, "moving_08_lights_" + (up ? "up_" : "down_") + n));
                }
            }
            t += 200;
        }
        if (only.isEmpty() || only.contains("wing")) {
            CarType[] types = {CarType.SPORT_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME};
            t = row(t, 5000, types, new Build[] {with(types[0], "spoiler_active"), with(types[1], "spoiler_active", "rear_notchback"), with(types[2], "spoiler_active")}, 5.0);
            at(t, mc -> aim(mc, 0.0, -59.2, 1.5, 3.0, 2.4, 8.0));
            at(t + 20, mc -> shot(mc, "moving_09_wing_down"));
            open(t + 21, true, Opens.WING);
            at(t + 45, mc -> shot(mc, "moving_10_wing_up"));
            open(t + 46, true, Opens.FLAP);
            at(t + 60, mc -> shot(mc, "moving_11_wing_brake"));
            t += 62;
        }
        if (only.isEmpty() || only.contains("poses")) {
            t = poses(t);
        }
        if (only.isEmpty() || only.contains("keys")) {
            t = keys(t);
        }
        at(t + 2, mc -> mc.stop());
    }

    /** Close by, for the Car Manual: three sports cars with their doors up, a top on its way down, and a wing. */
    private static int poses(int t) {
        CarType sport = CarType.SPORT_FRAME;
        Build[] three = {with(sport, "hinges_scissor"), with(sport, "hinges_gullwing", "roof_hard"), with(sport, "hinges_butterfly")};
        t = row(t, 1500, new CarType[] {sport, sport, sport}, three, 4.6);
        at(t + 1, mc -> server(mc, player -> {
            int[] colors = {0xF2A516, 0xB3202A, 0x2F7FD0};
            for (int i = 0; i < 3; i++) {
                CustomCar car = CARS.get(i);
                car.setColor(colors[i]);
                Build painted = car.build();
                for (PartSlot slot : List.copyOf(painted.slots())) {
                    if (painted.get(slot).color() == Examples.color(sport)) {
                        painted = painted.with(slot, painted.get(slot).withColor(colors[i]));
                    }
                }
                car.setBuild(painted);
                car.moveTo((i - 1) * 4.6, -60.0, i == 1 ? -0.8 : 0.6, 180.0F + (i - 1) * 14.0F, 0.0F);
            }
        }));
        open(t + 6, true, Opens.DOOR_FL, Opens.DOOR_FR, Opens.LIGHT_L, Opens.LIGHT_R); // (moving them shuts their doors)
        at(t + 2, mc -> aim(mc, 0.0, -59.0, 0.2, -0.9, 0.9, -5.6));
        at(t + 34, mc -> shot(mc, "moving_12_three"));
        t += 36;

        t = row(t, 1500, new CarType[] {CarType.CRUISER_FRAME}, new Build[] {with(CarType.CRUISER_FRAME, "roof_folding")}, 5.0);
        at(t, mc -> aim(mc, 0.0, -59.0, 0.7, -2.2, 1.2, 2.5));
        at(t + 24, mc -> shot(mc, "moving_13_top_00"));
        open(t + 25, true, Opens.TOP);
        for (int i = 1; i <= 26; i++) {
            int n = i;
            at(t + 25 + i * 3, mc -> shot(mc, String.format("moving_13_top_%02d", n)));
        }
        t += 106;

        t = row(t, 1500, new CarType[] {sport}, new Build[] {with(sport, "spoiler_active")}, 5.0);
        at(t, mc -> aim(mc, 0.0, -59.25, 1.5, 1.3, 0.75, 2.3));
        open(t + 20, true, Opens.WING);
        at(t + 19, mc -> shot(mc, "moving_14_wing_0"));
        at(t + 40, mc -> shot(mc, "moving_14_wing_1"));
        open(t + 41, true, Opens.FLAP);
        at(t + 52, mc -> shot(mc, "moving_14_wing_2"));
        return t + 54;
    }

    private static void say(String when) {
        CustomCar car = CARS.getFirst();
        StringBuilder out = new StringBuilder();
        for (Opens what : Opens.ALL) {
            out.append(car.openings().isOpen(what) ? " " + what : "");
        }
        com.reiko.cars.ReikoCars.LOGGER.info("Moving, {}: {} blocks/s,{}{}, charge {}", when, String.format("%.1f", Math.abs(car.displaySpeed()) * 20.0), out,
                car.openings().isWingHeld() ? " (held)" : "", car.charge());
    }

    /** Somebody gets in at dusk and drives off, with the keys that work it all. */
    private static int keys(int t) {
        CarType sport = CarType.SPORT_FRAME;
        t = row(t, 13400, new CarType[] {sport}, new Build[] {with(sport, "hinges_scissor", "roof_flip", "rear_notchback", "spoiler_active")}, 5.0);
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int z = 0; z < 420; z++) {
                    for (int x = -2; x <= 2; x++) {
                        player.serverLevel().setBlockAndUpdate(new BlockPos(x, -61, z), com.reiko.cars.registry.ModBlocks.ASPHALT.get().defaultBlockState());
                    }
                }
                CARS.getFirst().moveTo(0.5, -60.0, 4.5, 0.0F, 0.0F);
            });
            aim(mc, 0.5, -59.2, 4.5, 3.2, 1.2, 2.6);
        });
        at(t + 30, mc -> {
            say("nobody in it");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            server(mc, player -> player.startRiding(CARS.getFirst(), true));
        });
        at(t + 32, mc -> DevShowcase.turnHead(mc, -120.0F, 12.0F));
        at(t + 40, mc -> shot(mc, "moving_15_getting_in"));
        at(t + 60, mc -> {
            say("sat in it for a second and a half");
            shot(mc, "moving_16_shut");
            press(mc, com.reiko.cars.client.custom.DriverControls.DOOR, true);
        });
        at(t + 61, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.DOOR, false));
        at(t + 76, mc -> {
            say("the door key");
            shot(mc, "moving_17_door_key");
            press(mc, com.reiko.cars.client.custom.DriverControls.TOP, true);
        });
        at(t + 77, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.TOP, false));
        at(t + 105, mc -> {
            shot(mc, "moving_18_top_key");
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            mc.options.hideGui = true;
            DevShowcase.turnHead(mc, 20.0F, 8.0F);
        });
        at(t + 134, mc -> {
            say("the top key");
            press(mc, com.reiko.cars.client.custom.DriverControls.POP_UPS, true);
        });
        for (int i = 0; i < 6; i++) {
            int n = i;
            at(t + 138 + i * 4, mc -> shot(mc, "moving_19_wink_" + n));
        }
        at(t + 160, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.POP_UPS, false));
        at(t + 166, mc -> {
            say("winked");
            press(mc, com.reiko.cars.client.custom.DriverControls.POP_UPS, true);
        });
        at(t + 168, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.POP_UPS, false));
        at(t + 182, mc -> {
            say("the headlights' key");
            shot(mc, "moving_20_lights_off");
            press(mc, com.reiko.cars.client.custom.DriverControls.POP_UPS, true);
        });
        at(t + 184, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.POP_UPS, false));
        at(t + 198, mc -> {
            say("and again");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = false;
            DevShowcase.turnHead(mc, 0.0F, 6.0F);
        });
        at(t + 204, mc -> {
            shot(mc, "moving_21_hints");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            DevShowcase.turnHead(mc, 18.0F, 14.0F);
            mc.options.keyUp.setDown(true);
        });
        at(t + 216, mc -> say("driving off"));
        at(t + 290, mc -> {
            say("at speed");
            mc.options.hideGui = true;
            shot(mc, "moving_22_wing_up");
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(true);
        });
        for (int i = 1; i <= 5; i++) {
            int n = i;
            at(t + 290 + i * 3, mc -> {
                say("braking");
                shot(mc, "moving_23_braking_" + n);
            });
        }
        at(t + 370, mc -> {
            say("stopped");
            mc.options.hideGui = false;
            mc.options.keyJump.setDown(false);
            press(mc, com.reiko.cars.client.custom.DriverControls.WING, true);
        });
        at(t + 372, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.WING, false));
        at(t + 392, mc -> {
            say("the wing key");
            shot(mc, "moving_24_wing_key");
            server(mc, player -> player.stopRiding());
        });
        at(t + 398, mc -> {
            say("getting out");
            shot(mc, "moving_25_getting_out");
        });
        return t + 400;
    }
}
