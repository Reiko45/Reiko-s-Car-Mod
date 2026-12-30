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
                case "windows" -> windows(t);
                default -> lamps(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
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
        at(t + 4, mc -> aim(mc, 114.0, -59.0, 1.0, 0.0, 0.0, 2.6));
        snap(t + 24, "wall");
        return t + 26;
    }

    // ---- glass ----

    /** What's put where: pointing at a car from {@code x}, {@code y}, {@code z}, in its own pixels, toward {@code dx}, {@code dy}, {@code dz}. */
    private record Put(com.reiko.cars.glass.PaneDesign pane, int turn, double x, double y, double z, double dx, double dy, double dz) {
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
        for (Put put : puts) {
            com.reiko.cars.custom.Layout layout = com.reiko.cars.custom.Layout.of(com.reiko.cars.custom.FrameKind.of(type), build);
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
            com.reiko.cars.ReikoCars.LOGGER.info("GLASS {} {}: {}", type, put.pane.displayName().getString(), spot == null ? "nothing there" : spot.slot() + " " + spot.against() + " " + spot.no());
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
}
