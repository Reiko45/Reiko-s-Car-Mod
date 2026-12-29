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

/** What opens on a custom car: ./gradlew runClient -Pshowcase=moving (or moving:doors, tops, lights, wing). */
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
                    build = build.with(slot, Fitted.tight(part).withColor(Examples.color(type)));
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
        if (only.isEmpty() || only.equals("doors")) {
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
        if (only.isEmpty() || only.equals("tops")) {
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
        if (only.isEmpty() || only.equals("lights")) {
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
        if (only.isEmpty() || only.equals("wing")) {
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
        at(t + 2, mc -> mc.stop());
    }
}
