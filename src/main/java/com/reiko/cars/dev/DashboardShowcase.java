package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.dashboard.DashScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashPreset;
import com.reiko.cars.dashboard.Thing;
import com.reiko.cars.registry.ModBlocks;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: dashboards people lay out themselves: {@code ./gradlew runClient -Pshowcase=ownboard:bench}, or screen, make, wall, slots, seats, hands, night, cars, drive. */
final class DashboardShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private DashboardShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.DASH_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screen", "make", "wall", "slots", "seats", "hands", "night", "cars", "drive") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screen" -> screen(t);
                case "make" -> make(t);
                case "wall" -> wall(t);
                case "slots" -> slots(t);
                case "seats" -> seats(t);
                case "hands" -> hands(t);
                case "night" -> night(t);
                case "cars" -> cars(t);
                default -> drive(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "ownboard_" + name));
    }

    static Fitted dash(DashDesign design, int color) {
        return Fitted.tight(CustomParts.get(DashDesign.PART).with(design)).withColor(color);
    }

    // ---- the bench ----

    private static int bench(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.3, 0.5, 0.9, 0.8, 1.8);
        });
        snap(t + 12, "bench");
        at(t + 13, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, true), 3)));
        snap(t + 20, "bench_lit");
        at(t + 21, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, false), 3)));
        return t + 22;
    }

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static void on(int time, java.util.function.Consumer<DashScreen> what) {
        at(time, mc -> {
            if (mc.screen instanceof DashScreen screen) {
                what.accept(screen);
            }
        });
    }

    private static int first(DashDesign design, Thing.Kind kind) {
        for (int i = 0; i < design.things.size(); i++) {
            if (design.things.get(i).kind() == kind) {
                return i;
            }
        }
        return -1;
    }

    /** Every page of it, with something picked, and with the lights on. */
    private static int screen(int t) {
        open(t);
        snap(t + 12, "screen_0parts_plain");
        DashDesign tour = DashPreset.GRAND_TOURER.design;
        on(t + 13, screen -> screen.take(tour));
        snap(t + 18, "screen_1parts");
        Thing.Kind[] kinds = {Thing.Kind.DIAL, Thing.Kind.SWITCH, Thing.Kind.VENT, Thing.Kind.GLOVEBOX};
        DashDesign most = DashPreset.COMMAND.design;
        on(t + 19, screen -> screen.take(most));
        int now = t + 20;
        for (Thing.Kind kind : kinds) {
            on(now, screen -> screen.pick(first(most, kind)));
            snap(now + 5, "screen_2picked_" + kind.name().toLowerCase(java.util.Locale.ROOT));
            now += 6;
        }
        on(now, screen -> screen.take(DashPreset.NEON.design));
        on(now + 1, screen -> screen.pick(first(DashPreset.NEON.design, Thing.Kind.SCREEN)));
        snap(now + 6, "screen_2picked_screen");
        on(now + 7, screen -> {
            screen.take(DashPreset.TRAIL_BOSS.design);
            screen.show(DashScreen.SHAPE);
        });
        snap(now + 12, "screen_3shape");
        on(now + 13, screen -> {
            screen.take(DashPreset.HOT_ROD.design);
            screen.show(DashScreen.LOOK);
        });
        snap(now + 18, "screen_4look");
        on(now + 19, screen -> {
            screen.take(most);
            screen.show(DashScreen.TRY);
        });
        on(now + 21, screen -> {
            screen.flip(first(most, Thing.Kind.SWITCH));
            screen.flip(first(most, Thing.Kind.GLOVEBOX));
            screen.gas(true);
        });
        snap(now + 46, "screen_5try");
        on(now + 47, screen -> {
            screen.gas(false);
            screen.take(DashPreset.NEON.design);
        });
        snap(now + 54, "screen_6try_neon");
        at(now + 55, mc -> mc.player.closeContainer());
        return now + 58;
    }

    /** Cut round the line with a hand that's steady but for one slip, then wired, and one plug tried where it doesn't go. */
    private static int make(int t) {
        open(t);
        DashDesign mine = DashPreset.ROADSTER.design;
        on(t + 12, screen -> {
            screen.take(mine);
            screen.start();
        });
        boolean[] taken = new boolean[4];
        for (int i = 14; i < 420; i++) {
            int step = i;
            on(t + i, screen -> {
                if (screen.tracing() == null) {
                    return;
                }
                if (!screen.tracing().isOver()) {
                    float[] to = screen.tracing().target(0.0F);
                    int done = screen.tracing().done();
                    float off = done > 60 && done < 74 ? 0.05F : 0.006F * (float) Math.sin(step * 0.4);
                    screen.hand(to[0] + off, to[1] - off * 0.6F, step > 22);
                    if (done == 110 && !taken[0]) {
                        taken[0] = true;
                        shot(Minecraft.getInstance(), "ownboard_make_1cut");
                    }
                } else if (screen.loom().count() > 0 && !screen.loom().isOver() && step % 6 == 0) {
                    int next = 0;
                    while (screen.loom().isIn(next)) {
                        next++;
                    }
                    int right = 0;
                    while (screen.loom().socket(right) != next) {
                        right++;
                    }
                    if (next == 2 && !taken[1]) {
                        if (!taken[2]) {
                            taken[2] = true;
                            screen.hold(next);
                            float[] to = screen.socketAt(right);
                            float[] from = screen.plugAt(next);
                            screen.point((to[0] + from[0]) / 2.0F, (to[1] + from[1]) / 2.0F);
                        } else {
                            taken[1] = true;
                            shot(Minecraft.getInstance(), "ownboard_make_2wire");
                        }
                    } else {
                        screen.plug(next, right);
                    }
                }
            });
        }
        snap(t + 424, "make_3done");
        at(t + 425, mc -> mc.player.closeContainer());
        return t + 428;
    }

    /** All there are to start from, on a wall. */
    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                DashPreset[] all = DashPreset.values();
                for (int i = 0; i < 12; i++) {
                    BlockPos back = new BlockPos(40 + i % 4, -58 - i / 4, 60);
                    level.setBlock(back, net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    if (i < all.length) {
                        var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, back.south(), Direction.SOUTH);
                        frame.setItem(CustomPartItem.stack(Fitted.tight(CustomParts.get(DashDesign.PART).with(all[i].design))), false);
                        frame.setInvisible(true);
                        level.addFreshEntity(frame);
                    }
                }
            });
        });
        at(t + 4, mc -> aim(mc, 42.0, -58.5, 61.0, 0.0, 0.0, 2.6));
        snap(t + 20, "wall");
        return t + 22;
    }

    /** In the inventory, and in the hand. */
    private static int slots(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                DashPreset[] all = DashPreset.values();
                for (int i = 0; i < all.length; i++) {
                    player.getInventory().setItem(i < 9 ? i : i + 9, CustomPartItem.stack(Fitted.tight(CustomParts.get(DashDesign.PART).with(all[i].design))));
                }
                player.getInventory().setItem(22, new net.minecraft.world.item.ItemStack(ModBlocks.DASH_BENCH.get()));
            });
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 3.0);
        });
        at(t + 2, mc -> server(mc, player -> player.getInventory().setItem(0, CustomPartItem.stack(Fitted.tight(CustomParts.get(DashDesign.PART).with(DashPreset.GRAND_TOURER.design))))));
        at(t + 3, mc -> DevShowcase.showHand = true);
        snap(t + 24, "hand");
        at(t + 25, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        snap(t + 32, "slots");
        at(t + 33, mc -> {
            DevShowcase.showHand = false;
            mc.setScreen(null);
            server(mc, player -> player.getInventory().clearContent());
        });
        return t + 35;
    }

    // ---- in cars ----

    /** From the driver's seat of a car, looking at the dashboard. */
    private static int seat(int t, String name, CarType type, java.util.function.Supplier<Build> build, int color, float down) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), type, build.get(), 0.5, 80.0, 0.0F);
                mine[0].setColor(color);
                mine[0].setOwner(player);
                player.startRiding(mine[0], true);
            });
        });
        at(t + 8, mc -> {
            mc.player.setXRot(down);
            mc.player.setYRot(0.0F);
        });
        snap(t + 26, name);
        at(t + 27, mc -> server(mc, player -> {
            player.stopRiding();
            mine[0].discard();
        }));
        return t + 30;
    }

    private static int seats(int t) {
        for (Examples.Wild each : Examples.dashed()) {
            t = seat(t, "seat_" + each.id(), each.type(), each::build, each.color(), 34.0F);
        }
        DashPreset[] all = {DashPreset.DAILY, DashPreset.ROADSTER, DashPreset.TRACK_DAY, DashPreset.HOT_ROD, DashPreset.COMMAND, DashPreset.CANDY};
        CarType[] cars = {CarType.COMPACT_FRAME, CarType.ROADSTER_FRAME, CarType.SPORT_FRAME, CarType.CRUISER_FRAME, CarType.HAULER_FRAME, CarType.VAN_FRAME};
        for (int i = 0; i < all.length; i++) {
            CarType type = cars[i];
            DashDesign design = all[i].design;
            t = seat(t, "seat_" + all[i].name().toLowerCase(java.util.Locale.ROOT) + "_" + type.id(), type, () -> bare(Examples.of(type)).with(PartSlot.DASHBOARD, dash(design, 0x9AA0A8)), 0x9AA0A8, 34.0F);
        }
        // (One that came ready made, to see that they're where those are.)
        return seat(t, "seat_stock_cruiser", CarType.CRUISER_FRAME, () -> bare(Examples.of(CarType.CRUISER_FRAME)).with(PartSlot.DASHBOARD, Fitted.tight(CustomParts.get("dash_wood"))), 0x9AA0A8, 34.0F);
    }

    /** With nothing put on the dashboard that's not part of it. */
    private static Build bare(Build build) {
        return build.without(PartSlot.DASH_SCREEN).without(PartSlot.SWITCH_PANEL).without(PartSlot.GAUGES);
    }

    /** The glovebox open and shut, switches flipped, and what it says when one's looked at. */
    private static int hands(int t) {
        Examples.Wild each = Examples.dashed().getLast();
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), each.type(), each.build(), 0.5, 80.0, 0.0F);
                mine[0].setWiring(each.wiring());
                mine[0].setColor(each.color());
                mine[0].setOwner(player);
                player.startRiding(mine[0], true);
            });
        });
        Thing.Kind[] kinds = {Thing.Kind.SWITCH, Thing.Kind.VENT, Thing.Kind.GLOVEBOX};
        int now = t + 10;
        for (Thing.Kind kind : kinds) {
            at(now, mc -> {
                if (mc.player.getVehicle() instanceof CustomCar car) {
                    look(mc, car, first(car.ownDash().design(), kind));
                }
            });
            snap(now + 10, "hands_" + kind.name().toLowerCase(java.util.Locale.ROOT));
            at(now + 11, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
            at(now + 13, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
            snap(now + 24, "hands_" + kind.name().toLowerCase(java.util.Locale.ROOT) + "_done");
            if (kind == Thing.Kind.GLOVEBOX) {
                at(now + 25, mc -> mc.player.closeContainer());
            }
            now += 28;
        }
        at(now, mc -> server(mc, player -> {
            player.stopRiding();
            mine[0].discard();
        }));
        return now + 2;
    }

    /** Turns whoever's in {@code car} to look at thing {@code index}. */
    private static void look(Minecraft mc, CustomCar car, int index) {
        Vec3 way = car.ownDash().position(index).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
    }

    /** With the lights on in the dark. */
    private static int night(int t) {
        at(t, mc -> server(mc, player -> player.serverLevel().setDayTime(17000)));
        t += 2;
        for (Examples.Wild each : Examples.dashed()) {
            t = seat(t, "night_" + each.id(), each.type(), each::build, each.color(), 32.0F);
        }
        at(t, mc -> server(mc, player -> player.serverLevel().setDayTime(4200)));
        return t + 1;
    }

    /** From outside: the whole car, and in past the door. */
    private static int cars(int t) {
        List<Examples.Wild> all = Examples.dashed();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    CustomCar car = custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 40.0 + i * 14.0, 0.0, 0.0F);
                    car.setColor(all.get(i).color());
                }
            });
            mc.options.fov().set(38);
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 8 + i * 26;
            at(now, mc -> aim(mc, x, -59.15, 0.2, 3.6, 1.3, each.type().length / 2.0 + 3.6));
            snap(now + 12, "car_" + each.id());
            at(now + 13, mc -> {
                CustomCar car = mc.level.getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(x - 3, -64, -3, x + 3, -50, 3)).getFirst();
                Vec3 dash = car.partPosition(PartSlot.DASHBOARD);
                aim(mc, dash.x, dash.y, dash.z, 0.0, 0.75, -1.5);
            });
            snap(now + 24, "inside_" + each.id());
        }
        at(t + 9 + all.size() * 26, mc -> mc.options.fov().set(70));
        return t + 10 + all.size() * 26;
    }

    /** Flat out, with the needles up. */
    private static int drive(int t) {
        Examples.Wild each = Examples.dashed().getFirst();
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), each.type(), each.build(), 0.5, 80.0, 0.0F);
                mine[0].setColor(each.color());
                mine[0].setOwner(player);
                player.startRiding(mine[0], true);
            });
        });
        at(t + 8, mc -> {
            mc.player.setXRot(26.0F);
            mc.options.keyUp.setDown(true);
        });
        snap(t + 80, "drive");
        at(t + 82, mc -> {
            mc.options.keyUp.setDown(false);
            server(mc, player -> {
                player.stopRiding();
                mine[0].discard();
            });
        });
        return t + 85;
    }
}
