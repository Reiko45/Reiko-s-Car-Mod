package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.headers.HeaderScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.HeaderPipes;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.headers.HeaderLayout;
import com.reiko.cars.headers.HeaderPlan.Point;
import com.reiko.cars.headers.HeaderWork;
import com.reiko.cars.registry.ModBlocks;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: exhaust headers made by hand: {@code ./gradlew runClient -Pshowcase=headers:bench}, or screens, make, wall, cars, engines, turbo. */
final class HeaderShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private HeaderShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.HEADER_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screens", "make", "wall", "cars", "engines", "turbo") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screens" -> screens(t);
                case "make" -> make(t);
                case "wall" -> wall(t);
                case "cars" -> cars(t);
                case "engines" -> engines(t, false);
                default -> engines(t, true);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "headers_" + name));
    }

    private static Fitted headers(HeaderDesign design) {
        return Fitted.tight(CustomParts.get(HeaderDesign.PART).with(design));
    }

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static CustomPart engine(String id) {
        return CustomParts.get(id);
    }

    // ---- the bench ----

    private static int bench(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.35, 0.5, 0.9, 0.8, 1.7);
        });
        snap(t + 12, "bench");
        at(t + 13, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, true), 3)));
        snap(t + 20, "bench_lit");
        at(t + 21, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, false), 3)));
        return t + 24;
    }

    private static int screens(int t) {
        open(t);
        snap(t + 12, "screen_plain");
        String[] engines = {"engine_v8", "engine_v12", "engine_flat4", "engine_i6"};
        HeaderDesign.Preset[] presets = {HeaderDesign.Preset.SNAKES, HeaderDesign.Preset.RACE, HeaderDesign.Preset.RUMBLER, HeaderDesign.Preset.TURBO};
        for (int i = 0; i < engines.length; i++) {
            CustomPart engine = engine(engines[i]);
            HeaderDesign design = presets[i].of(HeaderPipes.layout(engine));
            at(t + 13 + i * 8, mc -> ((HeaderScreen) mc.screen).show(design, engine));
            snap(t + 20 + i * 8, "screen_" + (i + 1));
        }
        // From all round, with something wrong with it, and with the mouse on the curve.
        HeaderDesign long8 = HeaderDesign.Preset.LONG_TUBE.of(HeaderLayout.V8);
        float[][] looks = {{-90.0F, 0.0F}, {-90.0F, 90.0F}, {0.0F, 0.0F}};
        at(t + 46, mc -> ((HeaderScreen) mc.screen).show(long8, engine("engine_v8")));
        for (int i = 0; i < looks.length; i++) {
            float[] look = looks[i];
            at(t + 47 + i * 6, mc -> ((HeaderScreen) mc.screen).look(look[0], look[1]));
            snap(t + 52 + i * 6, "screen_look_" + (i + 1));
        }
        at(t + 66, mc -> {
            HeaderScreen screen = (HeaderScreen) mc.screen;
            HeaderDesign four = HeaderDesign.Preset.RACE.of(HeaderLayout.I4);
            screen.show(four.withPlan(four.plan().with(1, 0, four.plan().point(2, 0)).with(3, 1, new Point(8, 60, 10))), engine("engine_i4"));
            screen.look(-42.0F, 22.0F);
            DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 + 120.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 30.0);
        });
        snap(t + 74, "screen_trouble");
        // Somebody at it: a dot's dragged, and the buttons are pressed.
        at(t + 76, mc -> {
            HeaderScreen screen = (HeaderScreen) mc.screen;
            screen.show(HeaderDesign.Preset.LONG_TUBE.of(HeaderLayout.I4), engine("engine_i4"));
            screen.look(-90.0F, 0.0F);
        });
        double[] at = new double[2];
        at(t + 78, mc -> {
            HeaderScreen screen = (HeaderScreen) mc.screen;
            float[] dot = screen.dot(2);
            at[0] = dot[0];
            at[1] = dot[1];
            said("grabs it: " + screen.mouseClicked(at[0], at[1], 0) + ", " + screen.mouseDragged(at[0] - 16.0, at[1] - 6.0, 0, -16.0, -6.0));
            float[] now = screen.dot(2);
            said("it went " + (now[0] - at[0]) + ", " + (now[1] - at[1]) + " of -16, -6");
            DevShowcase.hover(mc, now[0], now[1]);
        });
        snap(t + 80, "screen_dragged");
        at(t + 81, mc -> {
            HeaderScreen screen = (HeaderScreen) mc.screen;
            screen.mouseReleased(at[0] - 16.0, at[1] - 6.0, 0);
            said("let go: " + screen.design().route().length() + " in, " + screen.design().route().spread() + " apart");
            DevShowcase.hover(mc, 1.0, 1.0);
        });
        String[] keys = {"even", "longer", "longer", "shorter", "undo", "look", "hear", "hush", "copy", "paste"};
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            at(t + 84 + i * 12, mc -> {
                HeaderScreen screen = (HeaderScreen) mc.screen;
                String name = net.minecraft.network.chat.Component.translatable("gui.reikocars.headers." + key).getString();
                var button = screen.children().stream().filter(each -> each instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible && widget.active && widget.getMessage().getString().equals(name))
                        .map(each -> (net.minecraft.client.gui.components.AbstractWidget) each).findFirst().orElse(null);
                said(key + ": " + (button != null && screen.mouseClicked(button.getX() + 4.0, button.getY() + 4.0, 0)) + ", from " + screen.design().route().length() + " in, " + screen.design().route().spread() + " apart, "
                        + screen.design().isSound());
                screen.mouseReleased(1.0, 1.0, 0);
            });
        }
        int end = t + 84 + keys.length * 12;
        at(end, mc -> said("at last: " + ((HeaderScreen) mc.screen).design().route().length() + " in, " + ((HeaderScreen) mc.screen).design().route().spread() + " apart"));
        snap(end + 1, "screen_after");
        at(end + 2, mc -> ((HeaderScreen) mc.screen).showFeedback(net.minecraft.network.chat.Component.translatable("gui.reikocars.headers.no_room"), false));
        snap(end + 4, "screen_no_room");
        at(end + 5, mc -> mc.player.closeContainer());
        return end + 9;
    }

    private static void said(String what) {
        com.reiko.cars.ReikoCars.LOGGER.info("[headers] {}", what);
    }

    /** What a careful hand would do. */
    private static void careful(HeaderScreen screen, HeaderWork work, HeaderDesign design) {
        boolean down = false;
        float hand = 0.5F;
        if (work.stage() == HeaderWork.Stage.BEND) {
            down = !work.isPaused() && (work.pulled() + 1.0F) * (1.0F - design.metal().springs) < work.mark();
        } else {
            hand = Mth.clamp(work.seam(Math.min(1.0F, (work.run() + 3.0F) / HeaderWork.SEAM)), 0.0F, 1.0F);
            down = work.heat() < HeaderWork.RIGHT;
        }
        screen.hand(down, hand);
    }

    private static int make(int t) {
        HeaderDesign design = HeaderDesign.Preset.SNAKES.of(HeaderLayout.V8);
        open(t);
        at(t + 12, mc -> {
            HeaderScreen screen = (HeaderScreen) mc.screen;
            screen.show(design, engine("engine_v8"));
            screen.start();
        });
        boolean[] taken = new boolean[5];
        for (int i = 14; i < 640; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof HeaderScreen screen) || screen.work() == null) {
                    return;
                }
                HeaderWork work = screen.work();
                careful(screen, work, design);
                int which = work.stage() == HeaderWork.Stage.BEND ? work.bent() == 1 && work.pulled() > work.mark() * 0.6F ? 0 : work.isPaused() && work.bent() == 2 ? 1 : -1
                        : work.run() > HeaderWork.SEAM * 0.15F && work.run() < HeaderWork.SEAM * 0.3F ? 2 : work.run() > HeaderWork.SEAM * 0.7F ? 3 : -1;
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "headers_make_" + (which + 1));
                }
                if (work.isOver() && !taken[4]) {
                    taken[4] = true;
                }
            });
        }
        snap(t + 646, "make_5done");
        at(t + 647, mc -> mc.player.closeContainer());
        return t + 650;
    }

    /** All there are to start from, for a few engines, on a wall. */
    private static int wall(int t) {
        HeaderLayout[] rows = {HeaderLayout.I4, HeaderLayout.I6, HeaderLayout.V8, HeaderLayout.V12};
        int[] coats = {0, 0, 0, 0x3FBF5A, 0, 0};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                HeaderDesign.Preset[] all = HeaderDesign.Preset.values();
                for (int i = 0; i < all.length * rows.length; i++) {
                    BlockPos back = new BlockPos(40 + i % all.length, -57 - i / all.length, 60);
                    level.setBlock(back, net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, back.south(), Direction.SOUTH);
                    int coat = coats[i % all.length];
                    Fitted fitted = headers(all[i % all.length].of(rows[i / all.length]));
                    frame.setItem(CustomPartItem.stack(coat == 0 ? fitted : fitted.withColor(coat)), false);
                    frame.setInvisible(true);
                    level.addFreshEntity(frame);
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(46);
            aim(mc, 43.0, -57.9, 61.0, 0.0, 0.0, 4.4);
        });
        snap(t + 20, "wall");
        // The six there are for one engine, big, for the Car Manual.
        at(t + 21, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            HeaderDesign.Preset[] all = HeaderDesign.Preset.values();
            for (int i = 0; i < 12; i++) {
                level.setBlock(new BlockPos(60 + i % 4, -57 - i / 4, 60), net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
            }
            for (int i = 0; i < all.length; i++) {
                var shown = new net.minecraft.world.entity.Display.ItemDisplay(net.minecraft.world.entity.EntityType.ITEM_DISPLAY, level);
                var tag = new net.minecraft.nbt.CompoundTag();
                tag.putString("item_display", "fixed");
                shown.load(tag);
                Fitted fitted = headers(all[i].of(HeaderLayout.I4));
                shown.getSlot(0).set(CustomPartItem.stack(coats[i] == 0 ? fitted : fitted.withColor(coats[i])));
                shown.moveTo(60.88 + 1.16 * (i % 3), -56.75 - 1.15 * (i / 3), 61.5, 0.0F, 0.0F);
                level.addFreshEntity(shown);
            }
        }));
        at(t + 22, mc -> {
            mc.options.fov().set(40);
            aim(mc, 62.0, -57.3, 61.5, 0.0, 0.0, 3.6);
        });
        snap(t + 32, "six");
        t += 12;
        at(t + 21, mc -> mc.options.fov().set(70));
        // And in the hand, and in what's carried.
        at(t + 22, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < 9; i++) {
                    Fitted fitted = headers(HeaderDesign.Preset.values()[i % 6].of(HeaderLayout.values()[i % 8]));
                    player.getInventory().setItem(i, CustomPartItem.stack(i % 6 == 3 ? fitted.withColor(0x3FBF5A) : fitted));
                }
                player.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.HEADER_BENCH.get()));
            });
            aim(mc, 20.0, -59.0, 61.0, 0.0, 0.0, 4.4);
        });
        at(t + 30, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 32, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 70.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 67.0));
        snap(t + 38, "carried");
        at(t + 39, mc -> mc.player.closeContainer());
        snap(t + 48, "in_hand");
        at(t + 49, mc -> server(mc, player -> player.getInventory().clearContent()));
        return t + 50;
    }

    // ---- on cars ----

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.piped();
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.35, 0.2, 3.6, 1.1, 6.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild each = all.get(i);
                    for (int bare = 0; bare < 2; bare++) {
                        place(player.serverLevel(), each, bare == 0 ? each.build() : each.build().without(PartSlot.HOOD).without(PartSlot.FENDERS).without(PartSlot.TIRES.getFirst()).without(PartSlot.TIRES.get(1))
                                .without(PartSlot.RIMS.getFirst()).without(PartSlot.RIMS.get(1)).without(PartSlot.BRAKES.getFirst()).without(PartSlot.BRAKES.get(1)), 40.0 + i * 14.0, bare * 14.0);
                    }
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 24 + i * 40;
            at(now, mc -> {
                mc.options.fov().set(38);
                aim(mc, x, -59.35, 0.2, 3.6, 1.1, each.type().length / 2.0 + 3.6);
            });
            snap(now + 12, "car_" + each.id());
            for (int side = 0; side < 2; side++) {
                int way = side == 0 ? 1 : -1;
                at(now + 13 + side * 13, mc -> {
                    Vec3 at = engineOf(mc, x, 14.0);
                    aim(mc, at.x, at.y, at.z, 1.8 * way, 0.75, 1.0);
                });
                snap(now + 25 + side * 13, "bare_" + each.id() + "_" + (side + 1));
            }
        }
        at(t + 25 + all.size() * 40, mc -> mc.options.fov().set(70));
        return t + 26 + all.size() * 40;
    }

    private static void place(ServerLevel level, Examples.Wild each, Build build, double x, double z) {
        custom(level, each.type(), build, x, z, 0.0F).setColor(each.color());
    }

    private static Vec3 engineOf(Minecraft mc, double x, double z) {
        return mc.level.getEntitiesOfClass(com.reiko.cars.custom.CustomCar.class, new net.minecraft.world.phys.AABB(x - 3, -64, z - 3, x + 3, -50, z + 3)).getFirst().partPosition(PartSlot.ENGINE);
    }

    /** A bare frame with only an engine in it, once for each sort of engine there is; with a turbo on each, if that's what's wanted. */
    private static int engines(int t, boolean turbo) {
        String[] ids = {"engine_i4", "engine_i6", "engine_v8", "engine_v12", "engine_flat4", "engine_rotary"};
        HeaderDesign.Preset[] presets = {HeaderDesign.Preset.LONG_TUBE, HeaderDesign.Preset.RACE, HeaderDesign.Preset.SNAKES, HeaderDesign.Preset.RACE, HeaderDesign.Preset.EVERYDAY, HeaderDesign.Preset.RUMBLER};
        double z = turbo ? 60.0 : 40.0;
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < ids.length; i++) {
                    CustomPart engine = engine(ids[i]);
                    Build build = Build.EMPTY;
                    Build from = Examples.of(CarType.CRUISER_FRAME);
                    for (PartSlot slot : List.of(PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION, PartSlot.TRANSMISSION, PartSlot.DRIVETRAIN)) {
                        build = from.get(slot) == null ? build : build.with(slot, from.get(slot));
                    }
                    build = build.with(PartSlot.ENGINE, Fitted.tight(engine)).with(PartSlot.EXHAUST, Fitted.tight(engine(i % 2 == 0 ? "exhaust_dual" : "exhaust_titanium")));
                    HeaderDesign design = (turbo ? HeaderDesign.Preset.TURBO : presets[i]).of(HeaderPipes.layout(engine));
                    if (turbo) {
                        build = build.with(PartSlot.BOOST, i < 2 ? Examples.blown(i == 0 ? "early_bird" : "good_things_come").build().get(PartSlot.BOOST) : Fitted.tight(engine(i % 2 == 0 ? "turbo_single" : "turbo_twin")));
                        design = i % 2 == 0 ? design : design.withFinish(HeaderDesign.Finish.BARE);
                    }
                    custom(player.serverLevel(), CarType.CRUISER_FRAME, build.with(PartSlot.HEADERS, headers(design)), 40.0 + i * 10.0, z, 0.0F);
                }
            });
            mc.options.fov().set(38);
        });
        for (int i = 0; i < ids.length; i++) {
            double x = 40.0 + i * 10.0;
            int now = t + 8 + i * 24;
            String name = (turbo ? "turbo_" : "on_") + ids[i].substring(7);
            for (int side = 0; side < 2; side++) {
                int way = side == 0 ? 1 : -1;
                at(now + side * 12, mc -> {
                    Vec3 at = engineOf(mc, x, z);
                    aim(mc, at.x, at.y - 0.05, at.z, 0.9 * way, 1.35, -0.5);
                });
                snap(now + 11 + side * 12, name + "_" + (side + 1));
            }
        }
        int end = t + 9 + ids.length * 24;
        at(end, mc -> mc.options.fov().set(70));
        return end + 1;
    }
}
