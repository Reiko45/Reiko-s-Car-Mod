package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.radio.CarRadio;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Sound systems and exhausts: ./gradlew runClient -Pshowcase=sound (or sound:trunks, subs, cabin, pipes, close, screens). */
final class DevShowcaseSound {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseSound() {
    }

    private static Build with(CarType type, String... parts) {
        return DevShowcaseMoving.with(type, parts);
    }

    /** The same, in {@code color}: its light's, for what lights up. */
    private static Build lit(Build build, int color) {
        for (PartSlot slot : new PartSlot[] {PartSlot.SPEAKERS, PartSlot.SUBWOOFER, PartSlot.UNDERGLOW}) {
            if (build.has(slot) && build.part(slot).isLight()) {
                build = build.with(slot, build.get(slot).withColor(color));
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
                for (int x = -20; x <= 20; x++) {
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

    /** Has them all show off what they've got, on {@code station}. */
    private static void show(int t, int station) {
        at(t, mc -> server(mc, player -> CARS.forEach(car -> {
            car.setRadioState(CarRadio.pack(true, station, 10, 10));
            if (!car.setShowing(player, true)) {
                com.reiko.cars.ReikoCars.LOGGER.warn("Showcase: it won't show off");
            }
        })));
    }

    /** Close up, for the Car Manual: a wall of speakers at dusk, a lit box by night, light-up speakers in the doors, zoomies and mufflers. */
    private static int close(int t) {
        CarType[] types = {CarType.CRUISER_FRAME, CarType.SPORT_FRAME, CarType.ROADSTER_FRAME};
        t = row(t, 12700, types, new Build[] {lit(with(types[0], "rear_notchback", "sub_wall", "amp_rack", "speaker_horn", "underglow_neon"), 0xC74EBD),
                lit(with(types[1], "rear_fastback", "sub_glass", "amp_tube", "speaker_lit", "underglow_neon"), 0x3AB3DA),
                lit(with(types[2], "rear_boat", "sub_jukebox", "amp_tube", "speaker_lit"), 0xF9801D)}, 5.0);
        show(t + 5, 0);
        at(t + 6, mc -> server(mc, player -> CARS.get(2).openings().show(com.reiko.cars.custom.Leaf.Opens.DOOR_FL, true)));
        at(t + 50, mc -> aim(mc, -5.0, -59.2, 1.6, -1.3, 0.9, 2.7));
        at(t + 62, mc -> shot(mc, "sound_12_wall"));
        at(t + 63, mc -> aim(mc, 0.0, -59.2, 1.2, 1.0, 1.1, 2.3));
        at(t + 75, mc -> shot(mc, "sound_13_glass"));
        at(t + 76, mc -> aim(mc, 5.0, -59.2, 1.4, -1.0, 1.1, 2.4));
        at(t + 88, mc -> shot(mc, "sound_14_jukebox"));
        at(t + 89, mc -> aim(mc, 5.6, -59.5, -0.2, 2.4, 0.9, 0.9));
        at(t + 101, mc -> shot(mc, "sound_15_door"));
        t += 102;
        CarType[] pipes = {CarType.HOT_ROD_FRAME, CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME};
        t = row(t, 5000, pipes, new Build[] {with(pipes[0], "exhaust_zoomies"), with(pipes[1], "exhaust_dual", "muffler_carbon", "tips_twin", "bumper_rear_sport"),
                with(pipes[2], "exhaust_side", "muffler_glasspack")}, 5.0);
        at(t + 20, mc -> aim(mc, -5.0, -59.2, -1.0, -2.1, 0.9, -1.9));
        at(t + 32, mc -> shot(mc, "sound_16_zoomies"));
        at(t + 33, mc -> aim(mc, 0.0, -59.7, 1.8, 1.0, -0.1, 2.0));
        at(t + 45, mc -> shot(mc, "sound_17_mufflers"));
        at(t + 46, mc -> aim(mc, 5.9, -59.6, 0.2, 1.9, 0.5, 1.2));
        at(t + 58, mc -> shot(mc, "sound_18_side_pipes"));
        return t + 59;
    }

    /** The radio's screen, the dashboard while it's revving with its valve open, and the dyno's screen. */
    private static int screens(int t) {
        CarType[] types = {CarType.CRUISER_FRAME};
        Build build = with(types[0], "rear_notchback", "sub_quad", "amp_rack", "speaker_horn", "exhaust_x_pipe", "muffler_valved", "tips_twin", "transmission_manual6");
        t = row(t, 5000, types, new Build[] {build}, 0.0);
        at(t + 5, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                CustomCar car = CARS.getFirst();
                car.setOwner(player);
                car.setFuel(1.0E9);
                car.setRadioState(CarRadio.pack(true, 1, 8, 7));
                player.startRiding(car, true);
            });
        });
        at(t + 25, mc -> server(mc, player -> com.reiko.cars.radio.RadioMenu.open(player, CARS.getFirst())));
        at(t + 44, mc -> mc.getToasts().clear());
        at(t + 45, mc -> shot(mc, "sound_09_radio"));
        at(t + 46, mc -> mc.player.closeContainer());
        at(t + 47, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            com.reiko.cars.client.custom.DriverControls.VALVE.setDown(true);
            net.minecraft.client.KeyMapping.click(com.reiko.cars.client.custom.DriverControls.VALVE.getKey());
        });
        at(t + 50, mc -> com.reiko.cars.client.custom.DriverControls.REV.setDown(true));
        at(t + 62, mc -> shot(mc, "sound_10_revving"));
        at(t + 64, mc -> com.reiko.cars.client.custom.DriverControls.REV.setDown(false));
        at(t + 66, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            player.stopRiding();
            BlockPos console = new BlockPos(3, -60, 3);
            for (int x = -2; x <= 1; x++) {
                level.setBlockAndUpdate(new BlockPos(x, -60, 0), com.reiko.cars.registry.ModBlocks.DYNO_ROLLERS.get().defaultBlockState());
            }
            var state = com.reiko.cars.registry.ModBlocks.DYNO.get().defaultBlockState();
            level.setBlock(console, state, 3);
            com.reiko.cars.registry.ModBlocks.DYNO.get().setPlacedBy(level, console, state, player,
                    new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModBlocks.DYNO.get()));
            CARS.getFirst().discard();
            CARS.clear();
            CustomCar car = custom(level, types[0], build, 0.2, 0.4 - types[0].length * 0.3, 180.0F);
            car.setOwner(player);
            CARS.add(car);
        }));
        at(t + 70, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            aim(mc, 3.5, -58.6, 3.8, 0.3, 0.3, 1.7);
        });
        at(t + 90, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        at(t + 92, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        at(t + 110, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 329, mc -> mc.getToasts().clear());
        at(t + 330, mc -> shot(mc, "sound_11_dyno"));
        at(t + 331, mc -> mc.player.closeContainer());
        return t + 332;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(6).split(",")) : List.of();
        int t = 20;
        if (only.isEmpty() || only.contains("trunks")) {
            CarType[] types = {CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.COMPACT_FRAME, CarType.CRUISER_FRAME, CarType.VAN_FRAME, CarType.PICKUP_FRAME, CarType.ROADSTER_FRAME};
            t = row(t, 5000, types, new Build[] {with(types[0], "rear_notchback", "sub_twin", "amp_rack"), with(types[1], "rear_fastback", "sub_quad", "amp_mono"),
                    with(types[2], "rear_round", "sub_single", "amp_small"), with(types[3], "rear_notchback", "sub_wall", "amp_four"), with(types[4], "rear_panel", "sub_wall", "amp_rack"),
                    with(types[5], "rear_bed", "sub_wall", "amp_mono"), with(types[6], "rear_boat", "sub_glass", "amp_tube")}, 5.0);
            at(t, mc -> aim(mc, 0.0, -59.2, 0.5, -5.0, 4.4, 15.0));
            int all = t + 24;
            at(all - 1, mc -> shot(mc, "sound_01_trunks_shut"));
            show(all, 1);
            at(all + 18, mc -> shot(mc, "sound_02_trunks_opening"));
            at(all + 44, mc -> shot(mc, "sound_03_trunks_open"));
            for (int i = 0; i < types.length; i++) {
                int n = i;
                at(all + 45 + i * 20, mc -> aim(mc, -15.0 + n * 5.0, -59.4, 1.4, -1.5, 1.1, 2.8));
                at(all + 54 + i * 20, mc -> shot(mc, "sound_04_trunk_" + n + "a"));
                at(all + 55 + i * 20, mc -> aim(mc, -15.0 + n * 5.0, -59.4, 1.4, 2.3, 0.9, 1.7));
                at(all + 64 + i * 20, mc -> shot(mc, "sound_04_trunk_" + n + "b"));
            }
            t = all + 50 + types.length * 20;
        }
        if (only.isEmpty() || only.contains("subs")) {
            String[] subs = {"sub_crate", "sub_single", "sub_tube", "sub_ported", "sub_quad", "sub_glass", "sub_jukebox", "sub_wall"};
            CarType[] types = new CarType[subs.length];
            Build[] builds = new Build[subs.length];
            for (int i = 0; i < subs.length; i++) {
                types[i] = i % 2 == 0 ? CarType.CRUISER_FRAME : CarType.MIDSIZE_FRAME;
                builds[i] = lit(with(types[i], "rear_notchback", subs[i], "speaker_lit", "underglow_neon"), i % 3 == 0 ? 0x3AB3DA : i % 3 == 1 ? 0xF38BAA : 0x80C71F);
            }
            t = row(t, 18000, types, builds, 4.0);
            show(t + 10, 0);
            for (int i = 0; i < types.length; i++) {
                int n = i;
                at(t + 60 + i * 12, mc -> aim(mc, -14.0 + n * 4.0, -59.5, 1.7, -0.9, 0.7, 1.9));
                at(t + 71 + i * 12, mc -> shot(mc, "sound_05_sub_" + subs[n]));
            }
            t += 62 + types.length * 12;
        }
        if (only.isEmpty() || only.contains("cabin")) {
            String[] speakers = {"speaker_paper", "speaker_component", "speaker_horn", "speaker_lit"};
            CarType[] types = {CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.ROADSTER_FRAME};
            Build[] builds = new Build[4];
            for (int i = 0; i < 4; i++) {
                builds[i] = lit(with(types[i], speakers[i], "sub_single").without(PartSlot.ROOF), 0x3AB3DA);
            }
            t = row(t, 5000, types, builds, 5.0);
            show(t + 5, 2);
            at(t + 6, mc -> server(mc, player -> CARS.forEach(car -> {
                car.openings().show(com.reiko.cars.custom.Leaf.Opens.DOOR_FL, true);
                car.openings().show(com.reiko.cars.custom.Leaf.Opens.DOOR_FR, true);
            })));
            for (int i = 0; i < types.length; i++) {
                int n = i;
                at(t + 40 + i * 20, mc -> aim(mc, -7.5 + n * 5.0, -59.0, -0.3, 0.2, 1.5, 1.8));
                at(t + 50 + i * 20, mc -> shot(mc, "sound_06_cabin_" + speakers[n]));
                at(t + 51 + i * 20, mc -> aim(mc, -7.5 + n * 5.0, -59.2, 0.0, 2.6, 0.8, 1.2));
                at(t + 60 + i * 20, mc -> shot(mc, "sound_07_door_" + speakers[n]));
            }
            t += 42 + types.length * 20;
        }
        if (only.isEmpty() || only.contains("pipes")) {
            CarType[] types = {CarType.HOT_ROD_FRAME, CarType.CRUISER_FRAME, CarType.BUGGY_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME, CarType.MIDSIZE_FRAME};
            t = row(t, 5000, types, new Build[] {with(types[0], "exhaust_zoomies"), with(types[1], "exhaust_zoomies"), with(types[2], "exhaust_zoomies"),
                    with(types[3], "exhaust_stacks", "muffler_glasspack"), with(types[4], "exhaust_x_pipe", "muffler_carbon"), with(types[5], "exhaust_side", "muffler_glasspack")}, 5.0);
            for (int i = 0; i < types.length; i++) {
                int n = i;
                at(t + 20 + i * 12, mc -> aim(mc, -12.5 + n * 5.0, -59.2, n < 2 ? -0.8 : 0.8, -2.5, 1.0, n < 2 ? -2.0 : 2.5));
                at(t + 31 + i * 12, mc -> shot(mc, "sound_08_pipes_" + n));
            }
            t += 22 + types.length * 12;
        }
        if (only.isEmpty() || only.contains("close")) {
            t = close(t);
        }
        if (only.isEmpty() || only.contains("screens")) {
            t = screens(t);
        }
        at(t + 2, mc -> mc.stop());
    }
}
