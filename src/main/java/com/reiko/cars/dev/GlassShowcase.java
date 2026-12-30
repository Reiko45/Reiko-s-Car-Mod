package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.LampPreset;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** DEV ONLY: lights and glass that people make themselves: {@code ./gradlew runClient -Pshowcase=glass:lamps}. */
final class GlassShowcase {
    private GlassShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.setGameMode(GameType.CREATIVE);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("lamps") : only) {
            t = switch (one) {
                case "wall" -> wall(t);
                case "hero" -> hero(t);
                case "guide" -> guide(t);
                case "windows" -> windows(t);
                case "hands" -> hands(t);
                case "open" -> open(t);
                case "benches" -> benches(t);
                case "lampbench" -> lampBench(t);
                case "glassbench" -> glassBench(t);
                default -> lamps(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 4, mc -> {
            if (mc.screen != null) {
                DevShowcase.hover(mc, 1.0, 1.0);
            }
        });
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "glass_" + name));
    }

    static CustomPart part(PartDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    static Build with(Build build, PartSlot slot, CustomPart part) {
        Fitted was = build.get(slot);
        return build.with(slot, Fitted.tight(part).withColor(was == null ? part.factoryColor() : was.color()));
    }

    // ---- lights ----

    private static final CarType[] TYPES = {CarType.SPORT_FRAME, CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.MIDSIZE_FRAME, CarType.OFF_ROAD_FRAME, CarType.LONG_NOSE_FRAME, CarType.VAN_FRAME, CarType.ROADSTER_FRAME};

    /** Every one there is to start from, in front and behind, on all sorts of cars, by day and by night. */
    private static int lamps(int t) {
        List<LampPreset> front = LampPreset.of(false);
        List<LampPreset> rear = LampPreset.of(true);
        List<CustomCar> cars = new ArrayList<>();
        at(t, mc -> server(mc, player -> {
            for (int i = 0; i < TYPES.length; i++) {
                Build build = Examples.of(TYPES[i]);
                int paint = build.get(PartSlot.FRONT_END).color();
                build = build.with(PartSlot.HEADLIGHTS, Fitted.tight(part(front.get(i % front.size()).design)).withColor(paint));
                build = build.with(PartSlot.TAILLIGHTS, Fitted.tight(part(rear.get(i % rear.size()).design)).withColor(paint));
                build = build.with(PartSlot.REMOTE_START, Fitted.tight(CustomParts.get("remote_start_long")));
                cars.add(custom(player.serverLevel(), TYPES[i], build, 30.0 + i * 9.0, 0.0, 0.0F));
            }
        }));
        at(t + 4, mc -> server(mc, player -> cars.forEach(car -> car.security().startStop(player))));
        int now = t + 8;
        for (int i = 0; i < TYPES.length; i++) {
            double x = 30.0 + i * 9.0;
            CarType type = TYPES[i];
            double nose = type.length / 2.0;
            at(now, mc -> aim(mc, x + type.width * 0.29, -59.35 + type.height * 0.05, nose - 0.2, 0.2, 0.18, 0.95));
            snap(now + 14, "lamps_front_" + i);
            at(now + 15, mc -> aim(mc, x + type.width * 0.29, -59.35 + type.height * 0.05, -nose + 0.2, 0.2, 0.2, -0.95));
            snap(now + 28, "lamps_rear_" + i);
            now += 30;
        }
        at(now, mc -> server(mc, player -> player.serverLevel().setDayTime(18000)));
        for (int i = 0; i < 2; i++) {
            double x = 30.0 + i * 9.0;
            at(now + 6 + i * 20, mc -> aim(mc, x, -59.35, 1.2, 1.2, 0.4, 3.2));
            snap(now + 24 + i * 20, "lamps_night_" + i);
        }
        return now + 50;
    }

    /** All of them as items, in frames on a wall. */
    private static int wall(int t) {
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (LampPreset preset : LampPreset.values()) {
                int i = preset.ordinal();
                BlockPos back = new BlockPos(110 + i % 8, -60 + i / 8, 0);
                level.setBlock(back, Blocks.GRAY_CONCRETE.defaultBlockState(), 3);
                ItemFrame frame = new ItemFrame(level, back.south(), Direction.SOUTH);
                frame.setItem(CustomPartItem.stack(Fitted.tight(part(preset.design)).withColor(0xB02E26)), false);
                frame.setInvisible(true);
                level.addFreshEntity(frame);
            }
        }));
        at(t + 4, mc -> aim(mc, 114.0, -59.0, 1.0, 0.0, 0.0, 3.4));
        snap(t + 24, "wall");
        return t + 26;
    }

    // ---- glass ----

    /** What's put where: pointing at a car from {@code x}, {@code y}, {@code z}, in its own pixels, toward {@code dx}, {@code dy}, {@code dz}. */
    record Put(com.reiko.cars.glass.PaneDesign pane, int turn, double x, double y, double z, double dx, double dy, double dz) {
        static Put top(com.reiko.cars.glass.PanePreset preset, double x, double z) {
            return new Put(preset.design, 0, x, 90.0, z, 0.0, -1.0, 0.0);
        }

        static Put right(com.reiko.cars.glass.PanePreset preset, double y, double z) {
            return new Put(preset.design, 0, 60.0, y, z, -1.0, 0.0, 0.0);
        }

        static Put left(com.reiko.cars.glass.PanePreset preset, double y, double z) {
            return new Put(preset.design, 0, -60.0, y, z, 1.0, 0.0, 0.0);
        }
    }

    /** {@code build} with all of {@code puts} done to it; what can't be is said in the log. One that's meant for a window is moved about till it's on one. */
    static Build glazed(CarType type, Build build, Put... puts) {
        return glazed(com.reiko.cars.custom.FrameKind.of(type), build, puts);
    }

    static Build glazed(com.reiko.cars.custom.FrameKind frame, Build build, Put... puts) {
        for (Put put : puts) {
            com.reiko.cars.custom.Layout layout = com.reiko.cars.custom.Layout.of(frame, build);
            com.reiko.cars.glass.Glazing.Pane pane = new com.reiko.cars.glass.Glazing.Pane(put.pane, com.reiko.cars.custom.Craft.NONE, false);
            com.reiko.cars.custom.WindowFitting.Spot spot = null;
            boolean window = java.util.Set.of(com.reiko.cars.glass.PanePreset.LIMO.design, com.reiko.cars.glass.PanePreset.SNOWED_IN.design, com.reiko.cars.glass.PanePreset.OIL_SLICK.design,
                    com.reiko.cars.glass.PanePreset.LOOKING_GLASS.design).contains(put.pane);
            for (int i = 0; i < 90; i++) {
                double up = (i % 9 - 4) * 0.7;
                double along = (i / 9 / 2 * (i / 9 % 2 == 0 ? 1 : -1)) * 0.8;
                boolean over = put.dy != 0.0;
                spot = com.reiko.cars.custom.WindowFitting.find(layout, new net.minecraft.world.phys.Vec3(put.x, put.y + (over ? 0.0 : up), put.z + along + (over ? up : 0.0)),
                        new net.minecraft.world.phys.Vec3(put.dx, put.dy, put.dz), 200.0, pane, put.turn, false);
                if (spot != null && spot.no() == null && window == (spot.against() == com.reiko.cars.custom.WindowFitting.Against.WINDOW)) {
                    break;
                }
            }
            com.reiko.cars.ReikoCars.LOGGER.info("GLASS {} {}: {}", frame.type, put.pane.displayName().getString(), spot == null ? "nothing there" : spot.slot() + " " + spot.against() + " " + spot.no());
            if (spot != null && spot.no() == null) {
                build = com.reiko.cars.glass.Glazier.put(build, spot, pane);
            }
        }
        return build;
    }

    private static int windows(int t) {
        CarType[] types = {CarType.SPORT_FRAME, CarType.MIDSIZE_FRAME, CarType.VAN_FRAME, CarType.PICKUP_FRAME, CarType.OFF_ROAD_FRAME, CarType.CRUISER_FRAME};
        at(t, mc -> server(mc, player -> {
            for (int i = 0; i < types.length; i++) {
                Build build = Examples.of(types[i]).without(PartSlot.ROOF_EXTRA);
                if (i == 0 || i == 5) {
                    build = build.with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_hard")).withColor(build.get(PartSlot.HOOD).color()));
                }
                com.reiko.cars.custom.FrameKind frame = com.reiko.cars.custom.FrameKind.of(types[i]);
                double roof = (frame.bulkhead + frame.cowl) / 2.0 + 4.0;
                double door = frame.cowl + 9.0;
                build = switch (i) {
                    case 0 -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.SUNROOF, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.FIN, 10.0, door),
                            Put.top(com.reiko.cars.glass.PanePreset.BUBBLE, 0.0, frame.nose + 11.0), Put.right(com.reiko.cars.glass.PanePreset.LIMO, frame.belt + 4.0, door));
                    case 1 -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.GLASS_ROOF, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.SWEETHEART, 11.0, door),
                            Put.right(com.reiko.cars.glass.PanePreset.SNOWED_IN, frame.belt + 4.0, door));
                    case 2 -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.STARLIGHT, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.ROSE, 18.0, frame.tail - 16.0),
                            Put.right(com.reiko.cars.glass.PanePreset.PORTHOLE, 18.0, frame.tail - 30.0), Put.right(com.reiko.cars.glass.PanePreset.OIL_SLICK, frame.belt + 4.0, door));
                    case 3 -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.ROSE, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.PORTHOLE, 14.0, door),
                            Put.right(com.reiko.cars.glass.PanePreset.LOOKING_GLASS, frame.belt + 4.0, door));
                    case 4 -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.NIGHT_BAT, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.BATHROOM, 17.0, door));
                    default -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.SUNROOF, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.PORTHOLE, 10.0, door),
                            new Put(com.reiko.cars.glass.PanePreset.LOOKING_GLASS.design, 0, 0.0, frame.belt + 5.0, -90.0, 0.0, 0.0, 1.0));
                };
                custom(player.serverLevel(), types[i], build, 30.0 + i * 9.0, 40.0, 0.0F);
            }
        }));
        int now = t + 8;
        for (int i = 0; i < types.length; i++) {
            double x = 30.0 + i * 9.0;
            CarType type = types[i];
            // (Facing south, so its right side's to the west.)
            at(now, mc -> aim(mc, x - type.width * 0.4, -59.2, 40.0 + 0.2, -2.6, 0.5, 0.3));
            snap(now + 14, "windows_side_" + i);
            at(now + 15, mc -> aim(mc, x, -60.0 + type.height, 40.2, -0.9, 1.3, 0.6));
            snap(now + 28, "windows_top_" + i);
            now += 30;
        }
        return now;
    }

    /** Three cars with lights and glass of their own, at dusk, from in front and from behind: for the Car Manual, and to show people. */
    private static int hero(int t) {
        CarType[] types = {CarType.SPORT_FRAME, CarType.MIDSIZE_FRAME, CarType.VAN_FRAME};
        LampPreset[] front = {LampPreset.SLASHES, LampPreset.HALOS, LampPreset.PIXELS};
        LampPreset[] rear = {LampPreset.AFTERBURNERS, LampPreset.SWEETHEARTS, LampPreset.LIGHT_BLADE};
        int[] paint = {0xC21F2B, 0x2E6FB7, 0x4FA39A};
        List<CustomCar> cars = new ArrayList<>();
        at(t, mc -> server(mc, player -> {
            player.serverLevel().setDayTime(12900);
            for (int i = 0; i < types.length; i++) {
                Build build = Examples.of(types[i]).without(PartSlot.ROOF_EXTRA);
                for (PartSlot slot : List.copyOf(build.slots())) {
                    if (build.get(slot).color() == Examples.of(types[i]).get(PartSlot.HOOD).color()) {
                        build = build.with(slot, build.get(slot).withColor(paint[i]));
                    }
                }
                build = build.with(PartSlot.HEADLIGHTS, Fitted.tight(part(front[i].design)).withColor(paint[i]));
                build = build.with(PartSlot.TAILLIGHTS, Fitted.tight(part(rear[i].design)).withColor(paint[i]));
                build = build.with(PartSlot.REMOTE_START, Fitted.tight(CustomParts.get("remote_start_long")));
                if (i < 2) {
                    build = build.with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_hard")).withColor(paint[i]));
                }
                com.reiko.cars.custom.FrameKind frame = com.reiko.cars.custom.FrameKind.of(types[i]);
                double roof = (frame.bulkhead + frame.cowl) / 2.0 + 4.0;
                double door = frame.cowl + 9.0;
                build = switch (i) {
                    case 0 -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.SUNROOF, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.FIN, 10.0, door),
                            Put.left(com.reiko.cars.glass.PanePreset.FIN, 10.0, door), Put.top(com.reiko.cars.glass.PanePreset.BUBBLE, 0.0, frame.nose + 11.0));
                    case 1 -> glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.SUNROOF, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.SWEETHEART, 11.0, door),
                            Put.left(com.reiko.cars.glass.PanePreset.SWEETHEART, 11.0, door), Put.right(com.reiko.cars.glass.PanePreset.OIL_SLICK, frame.belt + 4.0, door),
                            Put.left(com.reiko.cars.glass.PanePreset.OIL_SLICK, frame.belt + 4.0, door));
                    default -> glazed(types[i], build, Put.right(com.reiko.cars.glass.PanePreset.ROSE, 18.0, frame.tail - 16.0), Put.right(com.reiko.cars.glass.PanePreset.PORTHOLE, 18.0, frame.tail - 30.0),
                            Put.left(com.reiko.cars.glass.PanePreset.ROSE, 18.0, frame.tail - 16.0), Put.left(com.reiko.cars.glass.PanePreset.PORTHOLE, 18.0, frame.tail - 30.0));
                };
                cars.add(custom(player.serverLevel(), types[i], build, 30.0 + i * 3.6, 100.0 + (i == 1 ? 0.0 : -1.2), 0.0F));
            }
        }));
        at(t + 4, mc -> server(mc, player -> {
            cars.forEach(car -> car.security().startStop(player));
            cars.getFirst().openings().show(com.reiko.cars.custom.Leaf.Opens.TOP, true);
            cars.get(1).openings().show(com.reiko.cars.custom.Leaf.Opens.TOP, true);
        }));
        at(t + 40, mc -> aim(mc, 33.0, -59.2, 101.6, -1.4, 0.9, 3.3));
        snap(t + 60, "hero_front");
        at(t + 61, mc -> aim(mc, 33.8, -59.2, 97.8, 1.2, 0.9, -3.4));
        snap(t + 76, "hero_rear");
        at(t + 77, mc -> aim(mc, 30.0, -59.5, 100.2, -1.1, 0.6, 2.0));
        snap(t + 90, "hero_sport");
        at(t + 91, mc -> aim(mc, 33.6, -59.4, 101.4, 0.9, 0.5, 1.9));
        snap(t + 104, "hero_halos");
        at(t + 105, mc -> aim(mc, 30.0, -59.4, 97.2, 1.0, 0.5, -1.7));
        snap(t + 118, "hero_burners");
        at(t + 119, mc -> aim(mc, 33.6, -59.4, 98.2, 0.9, 0.5, -1.7));
        snap(t + 132, "hero_hearts");
        at(t + 133, mc -> server(mc, player -> player.serverLevel().setDayTime(4200)));
        at(t + 134, mc -> aim(mc, 37.2 + 0.9, -59.0, 97.8, 2.0, 0.5, -1.0));
        snap(t + 150, "hero_van");
        at(t + 151, mc -> aim(mc, 33.6 - 0.8, -59.0, 100.4, -1.5, 1.0, 1.4));
        snap(t + 164, "hero_wagon");
        return t + 168;
    }

    // ---- the two benches ----

    private static final BlockPos LAMP_BENCH = new BlockPos(0, -60, 20);
    private static final BlockPos GLASS_BENCH = new BlockPos(3, -60, 20);

    private static void put(net.minecraft.server.level.ServerPlayer player, BlockPos pos, com.reiko.cars.glass.GlassShopBlock block, boolean lit) {
        player.serverLevel().setBlock(pos, block.defaultBlockState().setValue(com.reiko.cars.glass.GlassShopBlock.FACING, Direction.SOUTH).setValue(com.reiko.cars.glass.GlassShopBlock.LIT, lit), 3);
    }

    private static int benches(int t) {
        at(t, mc -> server(mc, player -> {
            put(player, LAMP_BENCH, com.reiko.cars.registry.ModBlocks.LAMP_BENCH.get(), false);
            put(player, LAMP_BENCH.east(), com.reiko.cars.registry.ModBlocks.LAMP_BENCH.get(), true);
            put(player, GLASS_BENCH, com.reiko.cars.registry.ModBlocks.GLASS_BENCH.get(), false);
            put(player, GLASS_BENCH.east(), com.reiko.cars.registry.ModBlocks.GLASS_BENCH.get(), true);
        }));
        at(t + 2, mc -> aim(mc, 1.0, -59.0, 21.0, 0.3, 0.9, 1.7));
        snap(t + 16, "bench_lamps");
        at(t + 17, mc -> aim(mc, 4.0, -59.0, 21.0, 0.3, 0.9, 1.7));
        snap(t + 28, "bench_glass");
        return t + 30;
    }

    private static void open(int time, BlockPos pos, boolean lamps) {
        at(time, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> put(player, pos, lamps ? com.reiko.cars.registry.ModBlocks.LAMP_BENCH.get() : com.reiko.cars.registry.ModBlocks.GLASS_BENCH.get(), false));
        });
        at(time + 2, mc -> aim(mc, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.6, 0.3, 0.7, 1.8));
        at(time + 6, mc -> server(mc, player -> player.serverLevel().getBlockState(pos).useWithoutItem(player.serverLevel(), player,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), Direction.SOUTH, pos, false))));
    }

    /** Has somebody's hand go round after the ring, none too steadily, with pictures halfway and at the end. */
    private static int work(int t, String name) {
        at(t, mc -> ((com.reiko.cars.client.glass.GlassScreen<?>) mc.screen).start());
        boolean[] taken = new boolean[1];
        for (int i = 2; i < 330; i++) {
            int step = i;
            at(t + i, mc -> {
                if (mc.screen instanceof com.reiko.cars.client.glass.GlassScreen<?> screen && screen.tracing() != null && !screen.tracing().isOver()) {
                    float[] to = screen.tracing().target(0.0F);
                    int done = screen.tracing().done();
                    float off = done > 60 && done < 74 ? 0.09F : 0.012F * (float) Math.sin(step * 0.4);
                    screen.hand(to[0] + off, to[1] - off * 0.6F, step > 12 && (done < 30 || done > 36));
                    if (done == 100 && !taken[0]) {
                        taken[0] = true;
                        shot(mc, "glass_" + name + "_working");
                    }
                }
            });
        }
        snap(t + 345, name + "_done");
        return t + 348;
    }

    private static com.reiko.cars.client.glass.LampScreen lamp(Minecraft mc) {
        return (com.reiko.cars.client.glass.LampScreen) mc.screen;
    }

    private static com.reiko.cars.client.glass.PaneScreen pane(Minecraft mc) {
        return (com.reiko.cars.client.glass.PaneScreen) mc.screen;
    }

    private static int lampBench(int t) {
        open(t, LAMP_BENCH, true);
        snap(t + 18, "lampbench_1shape");
        at(t + 19, mc -> {
            lamp(mc).take(LampPreset.EVIL_EYES.design);
            lamp(mc).show(1);
        });
        snap(t + 28, "lampbench_2lamps");
        at(t + 29, mc -> {
            lamp(mc).take(LampPreset.EVIL_EYES.design.forOtherEnd());
            lamp(mc).show(0);
        });
        snap(t + 38, "lampbench_3match");
        at(t + 39, mc -> {
            lamp(mc).take(LampPreset.LIGHT_BLADE.design);
            lamp(mc).show(1);
        });
        snap(t + 48, "lampbench_4rear");
        at(t + 49, mc -> {
            lamp(mc).show(2);
            lamp(mc).tryOut(false, true, true, false);
        });
        snap(t + 90, "lampbench_5show");
        at(t + 91, mc -> {
            LampPreset preset = LampPreset.SLASHES;
            com.reiko.cars.glass.LampDesign.Draft draft = preset.design.draft();
            draft.startup = com.reiko.cars.glass.LampDesign.Startup.OWN_ORDER;
            lamp(mc).take(draft.done());
            lamp(mc).show(2);
            lamp(mc).tryOut(false, false, false, false);
        });
        snap(t + 114, "lampbench_6front");
        at(t + 115, mc -> DevShowcase.hover(mc, mc.screen.width / 2.0 - 120.0, mc.screen.height / 2.0 - 25.0));
        at(t + 118, mc -> shot(mc, "glass_lampbench_7order"));
        at(t + 119, mc -> lamp(mc).take(LampPreset.HALOS.design));
        int now = work(t + 122, "lampbench_8");
        at(now, mc -> mc.player.closeContainer());
        return now + 4;
    }

    private static int glassBench(int t) {
        open(t, GLASS_BENCH, false);
        snap(t + 18, "glassbench_1shape");
        at(t + 19, mc -> {
            pane(mc).take(com.reiko.cars.glass.PanePreset.OIL_SLICK.design);
            pane(mc).show(1);
        });
        snap(t + 26, "glassbench_2glass");
        at(t + 27, mc -> {
            pane(mc).take(com.reiko.cars.glass.PanePreset.ROSE.design);
            pane(mc).show(2);
        });
        snap(t + 34, "glassbench_3etching");
        at(t + 35, mc -> {
            pane(mc).take(com.reiko.cars.glass.PanePreset.FIN.design);
            pane(mc).stamp(12, 2, 3);
            DevShowcase.hover(mc, mc.screen.width / 2.0 - 90.0, mc.screen.height / 2.0 - 15.0);
        });
        at(t + 40, mc -> shot(mc, "glass_glassbench_4stamp"));
        at(t + 41, mc -> {
            pane(mc).take(com.reiko.cars.glass.PanePreset.SWEETHEART.design);
            pane(mc).show(0);
        });
        int now = work(t + 44, "glassbench_5");
        at(now, mc -> mc.player.closeContainer());
        return now + 4;
    }

    /** The two entries in the Car Manual. */
    private static int guide(int t) {
        for (String entry : List.of("own_lights", "own_glass")) {
            for (int page = 0; page < 8; page += 2) {
                int from = page;
                at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/" + entry), from));
                snap(t + 8, "guide_" + entry + "_" + page);
                t += 10;
            }
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }

    // ---- by hand ----

    private static void hold(int time, net.minecraft.world.item.ItemStack stack) {
        at(time, mc -> server(mc, player -> player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack.copy())));
    }

    private static void use(int from, int to) {
        at(from, mc -> {
            mc.options.keyUse.setDown(true);
            net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey());
        });
        at(to, mc -> mc.options.keyUse.setDown(false));
    }

    private static net.minecraft.world.item.ItemStack stack(com.reiko.cars.glass.PanePreset preset) {
        return com.reiko.cars.glass.PaneItem.stack(preset.design, new com.reiko.cars.custom.Craft(com.reiko.cars.custom.Workmanship.PRECISION, "Dev", ""));
    }

    /** A pane held up to a car, cut into it, swapped for the glass of a window, and taken out again. */
    private static int hands(int t) {
        DevShowcase.showHand = true;
        CarType type = CarType.MIDSIZE_FRAME;
        com.reiko.cars.custom.FrameKind frame = com.reiko.cars.custom.FrameKind.of(type);
        double z = 60.0 - (frame.cowl + 9.0) / 16.0;
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                custom(player.serverLevel(), type, Examples.of(type), 30.0, 60.0, 0.0F);
            });
        });
        hold(t + 1, stack(com.reiko.cars.glass.PanePreset.SWEETHEART));
        at(t + 4, mc -> aim(mc, 30.0 - type.width * 0.5, -59.3, z, -1.7, 0.9, 0.25));
        snap(t + 20, "hands_1held");
        use(t + 22, t + 70);
        at(t + 42, mc -> shot(mc, "glass_hands_2cutting"));
        snap(t + 76, "hands_3cut");
        hold(t + 77, stack(com.reiko.cars.glass.PanePreset.OIL_SLICK));
        at(t + 78, mc -> aim(mc, 30.0 - type.width * 0.5, -60.0 + (frame.belt + 5.5) / 16.0, z, -1.7, 0.4, 0.25));
        snap(t + 92, "hands_4window");
        use(t + 94, t + 116);
        snap(t + 122, "hands_5swapped");
        hold(t + 123, new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.SUCTION_CUPS.get()));
        at(t + 124, mc -> aim(mc, 30.0 - type.width * 0.5, -59.3, z, -1.7, 0.9, 0.25));
        snap(t + 138, "hands_6cups");
        use(t + 140, t + 162);
        snap(t + 170, "hands_7out");
        hold(t + 171, stack(com.reiko.cars.glass.PanePreset.SUNROOF));
        at(t + 172, mc -> aim(mc, 30.0, -60.0 + type.height, 60.2, -0.5, 1.1, 0.8));
        snap(t + 186, "hands_8roof");
        at(t + 188, mc -> aim(mc, 30.0 - type.width * 0.5, -59.75, z - 1.6, -1.7, 0.9, 0.25));
        snap(t + 200, "hands_9no");
        at(t + 202, mc -> {
            DevShowcase.showHand = false;
            mc.options.hideGui = true;
        });
        return t + 206;
    }

    /** Sunroofs tipped open, glass in cars that have been chopped and stretched, and panes in frames on a wall. */
    private static int open(int t) {
        CarType[] types = {CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.CRUISER_FRAME, CarType.MIDSIZE_FRAME};
        List<CustomCar> cars = new ArrayList<>();
        at(t, mc -> server(mc, player -> {
            for (int i = 0; i < types.length; i++) {
                Build build = Examples.of(types[i]).without(PartSlot.ROOF_EXTRA);
                build = build.with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_hard")).withColor(build.get(PartSlot.HOOD).color()));
                if (i >= 2) {
                    build = build.withWork(new com.reiko.cars.custom.Metalwork(new com.reiko.cars.custom.Metalwork.Form(3, 3, i == 2 ? 0 : 12, com.reiko.cars.custom.Metalwork.Half.WHOLE, null), 0L, 0L));
                }
                com.reiko.cars.custom.FrameKind frame = com.reiko.cars.custom.FrameKind.of(types[i]).shaped(build.work());
                double roof = (frame.bulkhead + frame.cowl) / 2.0 + 4.0;
                double door = frame.cowl + 9.0;
                build = glazed(types[i], build, Put.top(com.reiko.cars.glass.PanePreset.SUNROOF, 0.0, roof), Put.right(com.reiko.cars.glass.PanePreset.PORTHOLE, 10.0, door),
                        Put.right(com.reiko.cars.glass.PanePreset.OIL_SLICK, frame.belt + 3.0, door));
                cars.add(custom(player.serverLevel(), types[i], build, 30.0 + i * 9.0, 80.0, 0.0F));
            }
            ServerLevel level = player.serverLevel();
            for (com.reiko.cars.glass.PanePreset preset : com.reiko.cars.glass.PanePreset.values()) {
                int i = preset.ordinal();
                BlockPos back = new BlockPos(110 + i % 7, -60 + i / 7, 80);
                level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                ItemFrame hung = new ItemFrame(level, back.south(), Direction.SOUTH);
                hung.setItem(stack(preset), false);
                hung.setInvisible(true);
                level.addFreshEntity(hung);
            }
        }));
        at(t + 4, mc -> server(mc, player -> cars.forEach(car -> car.openings().show(com.reiko.cars.custom.Leaf.Opens.TOP, true))));
        int now = t + 30;
        for (int i = 0; i < types.length; i++) {
            double x = 30.0 + i * 9.0;
            CarType type = types[i];
            at(now, mc -> aim(mc, x, -60.0 + type.height * 0.8, 80.2, -1.9, 0.9, 1.6));
            snap(now + 12, "open_" + i);
            now += 14;
        }
        at(now, mc -> aim(mc, 113.5, -59.0, 81.0, 0.0, 0.0, 3.0));
        snap(now + 14, "open_wall");
        return now + 16;
    }
}
