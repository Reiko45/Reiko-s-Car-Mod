package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.brakes.BrakeMenu;
import com.reiko.cars.brakes.BrakeWork;
import com.reiko.cars.brakes.Warp;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.brakes.BrakeClient;
import com.reiko.cars.client.brakes.BrakeScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: brakes made by hand: {@code ./gradlew runClient -Pshowcase=brakes:bench}, or make, true, wall, cars, glow, hero, balance, drive. */
final class BrakeShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);
    private static final BrakeDesign MINE = BrakeDesign.Preset.BIG_RED.design.withName("REIKO").withFace(BrakeDesign.Face.BOTH);

    private BrakeShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.BRAKE_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "make", "true", "wall", "cars", "glow", "balance", "drive") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "make" -> make(t, BrakeMenu.PAIR, "make");
                case "true" -> trueUp(t);
                case "wall" -> wall(t);
                case "cars" -> cars(t);
                case "glow" -> glow(t);
                case "hero" -> hero(t);
                case "balance" -> balance(t);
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
        at(time, mc -> shot(mc, "brakes_" + name));
    }

    private static Fitted brake(BrakeDesign design, int color) {
        CustomPart part = CustomParts.get(BrakeDesign.PART).with(design);
        return Fitted.tight(part).withColor(color);
    }

    private static Build braked(Build build, BrakeDesign front, BrakeDesign rear, int color) {
        for (int i = 0; i < 4; i++) {
            build = build.with(PartSlot.BRAKES.get(i), brake(i < 2 ? front : rear, color));
        }
        return build;
    }

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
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
        open(t + 22);
        snap(t + 34, "screen_plain");
        BrakeDesign[] shown = {MINE, BrakeDesign.Preset.CERAMICS.design, BrakeDesign.Preset.HOT_ROD.design};
        for (int i = 0; i < shown.length; i++) {
            BrakeDesign design = shown[i];
            at(t + 35 + i * 8, mc -> ((BrakeScreen) mc.screen).show(design));
            snap(t + 42 + i * 8, "screen_" + (i + 1));
        }
        // With the mouse on the curve, where it's hot, and on a row.
        at(t + 62, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 + 145.0, mc.getWindow().getGuiScaledHeight() / 2.0 - 60.0));
        snap(t + 66, "screen_curve");
        at(t + 67, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 60.0, mc.getWindow().getGuiScaledHeight() / 2.0 - 85.0));
        snap(t + 72, "screen_row");
        at(t + 73, mc -> mc.player.closeContainer());
        return t + 76;
    }

    /** Where a careful hand would be, and what it'd do. */
    private static void careful(BrakeScreen screen, BrakeWork work, boolean[] was) {
        boolean down = false;
        float hand = 0.5F;
        if (!work.isPaused()) {
            switch (work.stage()) {
                case TURN -> {
                    float at = work.across();
                    hand = Mth.clamp(work.tool() + (work.line(at) - work.rough(at) * 0.35F - work.tool()) / 0.32F, 0.0F, 1.0F);
                    down = true;
                }
                case DRILL -> down = !was[0] && work.round() + work.spin() >= work.struck();
                default -> down = work.depth() + 0.01F < work.wanted();
            }
        }
        was[0] = down;
        screen.hand(down, hand);
    }

    private static int make(int t, int count, String name) {
        open(t);
        at(t + 12, mc -> {
            BrakeScreen screen = (BrakeScreen) mc.screen;
            if (count != BrakeMenu.TRUE_UP) {
                screen.show(MINE);
            }
            screen.start(count);
        });
        boolean[] was = {true};
        boolean[] taken = new boolean[4];
        for (int i = 14; i < 540; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof BrakeScreen screen) || screen.work() == null) {
                    return;
                }
                BrakeWork work = screen.work();
                careful(screen, work, was);
                int which = work.isPaused() ? -1 : work.stage() == BrakeWork.Stage.TURN && work.across() > 0.55F ? 0 : work.stage() == BrakeWork.Stage.DRILL && work.struck() == 3 ? 1
                        : work.stage() == BrakeWork.Stage.BORE && work.bored() == 2 && work.depth() > 0.35F ? 2 : -1;
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "brakes_" + name + "_" + (which + 1));
                }
            });
        }
        snap(t + 546, name + "_4done");
        at(t + 547, mc -> mc.player.closeContainer());
        return t + 550;
    }

    private static int trueUp(int t) {
        at(t, mc -> server(mc, player -> {
            ItemStack stack = CustomPartItem.stack(brake(MINE, 0xC8201C));
            CustomPartItem.withWarp(stack, 5);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        }));
        open(t + 4);
        snap(t + 16, "true_0screen");
        at(t + 17, mc -> mc.player.closeContainer());
        return make(t + 20, BrakeMenu.TRUE_UP, "true");
    }

    /** The eight there are to start from, on a wall. */
    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                BrakeDesign.Preset[] all = BrakeDesign.Preset.values();
                int[] colors = {0x8E939B, 0xCE2022, 0xE8C02A, 0xF0BE1E, 0x3F7D4E, 0xF07A1E, 0x6B4A2E, 0x2F6FB0};
                String[] others = {"bias_valve", "bias_knob", "bias_pedals", "bias_antilock"};
                for (int i = 0; i < 12; i++) {
                    BlockPos back = new BlockPos(40 + i % 4, -58 - i / 4, 60);
                    level.setBlock(back, net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, back.south(), Direction.SOUTH);
                    frame.setItem(i < 8 ? CustomPartItem.stack(brake(all[i].design, colors[i])) : new ItemStack(ModItems.customPart(CustomParts.get(others[i - 8]))), false);
                    frame.setInvisible(true);
                    level.addFreshEntity(frame);
                }
            });
        });
        at(t + 4, mc -> aim(mc, 42.0, -58.5, 61.0, 0.0, 0.0, 2.6));
        snap(t + 20, "wall");
        return t + 22;
    }

    // ---- on cars ----

    private static CustomCar put(ServerPlayer player, String id, double x, double z, float yaw) {
        Examples.Wild each = Examples.braked(id);
        CustomCar car = custom(player.serverLevel(), each.type(), each.build(), x, z, yaw);
        car.setColor(each.color());
        car.setOwner(player);
        return car;
    }

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.braked();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    put(player, all.get(i).id(), 40.0 + i * 14.0, 0.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 8 + i * 26;
            at(now, mc -> {
                mc.options.fov().set(38);
                aim(mc, x, -59.35, 0.2, 3.6, 1.1, each.type().length / 2.0 + 3.6);
            });
            snap(now + 12, "car_" + each.id());
            at(now + 13, mc -> {
                CustomCar car = near(mc, x, 0.0);
                Vec3 wheel = car.partPosition(PartSlot.RIM_FL);
                aim(mc, wheel.x, wheel.y, wheel.z, wheel.x > x ? 2.3 : -2.3, 0.25, 0.7);
            });
            snap(now + 24, "wheel_" + each.id());
        }
        at(t + 9 + all.size() * 26, mc -> mc.options.fov().set(70));
        return t + 10 + all.size() * 26;
    }

    private static CustomCar near(Minecraft mc, double x, double z) {
        return mc.level.getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(x - 3, -64, z - 3, x + 3, -50, z + 3)).getFirst();
    }

    /** At night, hotter and hotter; and the one with its wheel off. */
    private static int glow(int t) {
        float[] heats = {520.0F, 640.0F, 780.0F, 1000.0F};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.serverLevel().setDayTime(13400);
                put(player, "late_braker", 40.0, 40.0, 0.0F);
                Build bare = braked(Examples.of(CarType.SPORT_FRAME), MINE, MINE, 0xC8201C);
                for (int i = 0; i < 4; i++) {
                    bare = bare.without(PartSlot.TIRES.get(i)).without(PartSlot.RIMS.get(i));
                }
                custom(player.serverLevel(), CarType.SPORT_FRAME, bare, 52.0, 40.0, 0.0F);
            });
            mc.options.fov().set(38);
        });
        int now = t + 8;
        for (int which = 0; which < 2; which++) {
            double x = 40.0 + which * 12.0;
            for (float heat : heats) {
                if (which == 1 && heat < 700.0F) {
                    continue;
                }
                for (int k = 0; k < 18; k++) {
                    at(now + k, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(x - 3, -64, 37, x + 3, -50, 43))
                            .forEach(car -> car.brakes().setHeat(heat, heat, heat * 0.8F, heat * 0.8F))));
                }
                at(now, mc -> {
                    Vec3 wheel = near(mc, x, 40.0).partPosition(PartSlot.BRAKES.getFirst());
                    aim(mc, wheel.x, wheel.y, wheel.z, wheel.x > x ? 2.2 : -2.2, 0.3, 0.8);
                });
                snap(now + 17, "glow_" + (which == 0 ? "wheel_" : "bare_") + Math.round(heat));
                now += 18;
            }
        }
        for (int k = 0; k < 20; k++) {
            at(now + k, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(37, -64, 37, 43, -50, 43))
                    .forEach(car -> car.brakes().setHeat(900.0F, 900.0F, 780.0F, 780.0F))));
        }
        at(now, mc -> aim(mc, 40.0, -59.45, 40.2, 4.4, 0.9, 5.2));
        snap(now + 18, "glow_car");
        at(now + 20, mc -> {
            mc.options.fov().set(70);
            server(mc, player -> player.serverLevel().setDayTime(4200));
        });
        return now + 22;
    }

    /** One at dusk that's just come down a mountain: close by, and all of it. */
    private static int hero(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(38);
            server(mc, player -> {
                player.serverLevel().setDayTime(12350);
                Build build = braked(Examples.of(CarType.SPORT_FRAME), MINE, MINE.withSize(2).withCaliper(BrakeDesign.Caliper.FOUR), 0xE8C02A);
                for (int i = 0; i < 4; i++) {
                    build = build.with(PartSlot.RIMS.get(i), Fitted.tight(CustomParts.get("rim_forged")).withColor(0xC9CDD3));
                }
                custom(player.serverLevel(), CarType.SPORT_FRAME, build, 80.0, 40.0, 0.0F);
            });
        });
        for (int k = 4; k < 60; k++) {
            at(t + k, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(77, -64, 37, 83, -50, 43))
                    .forEach(car -> car.brakes().setHeat(780.0F, 780.0F, 720.0F, 720.0F))));
        }
        at(t + 8, mc -> {
            Vec3 wheel = near(mc, 80.0, 40.0).partPosition(PartSlot.BRAKES.getFirst());
            aim(mc, wheel.x, wheel.y + 0.05, wheel.z, wheel.x > 80.0 ? 1.5 : -1.5, 0.12, 0.5);
        });
        snap(t + 30, "hero");
        at(t + 31, mc -> aim(mc, 80.0, -59.4, 40.0, 5.2, 0.35, 2.4));
        snap(t + 50, "hero_car");
        at(t + 60, mc -> {
            mc.options.fov().set(70);
            server(mc, player -> player.serverLevel().setDayTime(4200));
        });
        return t + 62;
    }

    /** What sets the balance, where each is in a car, and the panel it's set with. */
    private static int balance(int t) {
        String[] parts = {"bias_knob", "bias_pedals", "bias_valve"};
        int now = t;
        for (String id : parts) {
            CustomCar[] mine = new CustomCar[1];
            at(now, mc -> {
                mc.options.hideGui = false;
                server(mc, player -> {
                    Build build = braked(Examples.of(CarType.SPORT_FRAME), MINE, MINE.withSize(1).withCaliper(BrakeDesign.Caliper.TWIN), 0xC8201C).with(PartSlot.BRAKE_BALANCE, Fitted.tight(CustomParts.get(id)).withSetting(2));
                    mine[0] = custom(player.serverLevel(), CarType.SPORT_FRAME, build, 0.5, 80.0, 0.0F);
                    mine[0].setOwner(player);
                    player.startRiding(mine[0], true);
                });
            });
            at(now + 8, mc -> {
                mc.player.setXRot(28.0F);
                mc.player.setYRot(0.0F);
                BrakeClient.pin(true);
            });
            snap(now + 18, "seat_" + id);
            at(now + 19, mc -> {
                BrakeClient.pin(false);
                server(mc, player -> {
                    player.stopRiding();
                    mine[0].discard();
                });
            });
            now += 22;
        }
        return now;
    }

    /** Flat out, then hard on the brakes, again and again: from behind the wheel, and from outside. */
    private static int drive(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                Build build = braked(Examples.of(CarType.SPORT_FRAME), BrakeDesign.PLAIN, BrakeDesign.PLAIN, 0xC8201C).with(PartSlot.BRAKE_BALANCE, Fitted.tight(CustomParts.get("bias_pedals")).withSetting(-10));
                for (int i = 0; i < 2; i++) {
                    build = build.with(PartSlot.BRAKES.get(i), Warp.warped(build.get(PartSlot.BRAKES.get(i)), 2));
                }
                mine[0] = custom(player.serverLevel(), CarType.SPORT_FRAME, build, 0.5, 80.0, 0.0F);
                mine[0].setOwner(player);
                player.startRiding(mine[0], true);
            });
        });
        at(t + 8, mc -> {
            BrakeClient.pin(true);
            mc.player.setXRot(8.0F);
            mc.options.keyUp.setDown(true);
        });
        at(t + 60, mc -> {
            if (mc.player.getVehicle() instanceof CustomCar car) {
                car.brakes().setHeat(520.0F, 520.0F, 560.0F, 560.0F);
            }
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(true);
        });
        snap(t + 81, "drive_locked");
        at(t + 84, mc -> {
            mc.options.keyDown.setDown(false);
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.keyUp.setDown(true);
        });
        at(t + 130, mc -> {
            if (mc.player.getVehicle() instanceof CustomCar car) {
                car.brakes().setHeat(760.0F, 760.0F, 700.0F, 700.0F);
            }
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(true);
        });
        snap(t + 142, "drive_smoke");
        at(t + 150, mc -> {
            mc.options.keyDown.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            BrakeClient.pin(false);
            server(mc, player -> {
                player.stopRiding();
                mine[0].discard();
            });
        });
        return t + 156;
    }
}
