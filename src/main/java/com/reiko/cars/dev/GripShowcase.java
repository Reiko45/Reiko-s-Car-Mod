package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.grips.GripHands;
import com.reiko.cars.client.grips.GripScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.grips.Choice;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripPreset;
import com.reiko.cars.grips.GripWork;
import com.reiko.cars.registry.ModBlocks;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: steering wheels and gear levers made by hand: {@code ./gradlew runClient -Pshowcase=grips:bench}, or screens, make, wall, cars, seats, hands, toys. */
final class GripShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private GripShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.CARVING_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screens", "make", "wall", "cars", "seats", "hands", "toys") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screens" -> screens(t);
                case "make" -> make(t, GripPreset.TRACK_DAY.design, "wheel");
                case "knob" -> make(t, GripPreset.OLD_TIMER.design, "knob");
                case "wall" -> wall(t);
                case "close" -> close(t);
                case "cars" -> cars(t);
                case "seats" -> seats(t);
                case "hands" -> hands(t);
                default -> toys(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "grips_" + name));
    }

    private static void said(String what) {
        com.reiko.cars.ReikoCars.LOGGER.info("[grips] {}", what);
    }

    private static Fitted fitted(GripDesign design) {
        return Fitted.tight(CustomParts.get(design.part()).with(design));
    }

    private static String low(Enum<?> each) {
        return each.name().toLowerCase(Locale.ROOT);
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

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static void show(int time, GripDesign design, int page, String name) {
        at(time, mc -> ((GripScreen) mc.screen).show(design, page));
        snap(time + 6, name);
    }

    private static int screens(int t) {
        open(t);
        t += 10;
        show(t, GripPreset.TRACK_DAY.design, 0, "screen_wheel_shape");
        show(t + 8, GripPreset.GRAVEL.design, 1, "screen_wheel_wrap");
        show(t + 16, GripPreset.COCKPIT.design, 2, "screen_wheel_middle");
        show(t + 24, GripPreset.OLD_TIMER.design, 0, "screen_knob_shape");
        show(t + 32, GripPreset.DUGOUT.design, 1, "screen_knob_wrap");
        show(t + 40, GripPreset.HEAVYWEIGHT.design, 2, "screen_knob_lever");
        // Turned, with the colors open, and with a dot being pulled.
        at(t + 48, mc -> {
            GripScreen screen = (GripScreen) mc.screen;
            screen.show(GripPreset.SWEETHEART.design, 1);
            screen.pick(Choice.COLOR_A);
        });
        snap(t + 54, "screen_colors");
        at(t + 55, mc -> {
            GripScreen screen = (GripScreen) mc.screen;
            screen.show(GripPreset.EVERYDAY.design.with(Choice.DISH, 5), 0);
            screen.look(38.0F, 18.0F);
        });
        snap(t + 61, "screen_turned");
        at(t + 62, mc -> {
            GripScreen screen = (GripScreen) mc.screen;
            screen.show(GripPreset.EVERYDAY.design, 0);
            screen.look(0.0F, 0.0F);
        });
        double[] at = new double[2];
        at(t + 66, mc -> {
            GripScreen screen = (GripScreen) mc.screen;
            float[] dot = screen.dot(2);
            at[0] = dot[0];
            at[1] = dot[1];
            int was = screen.design().get(Choice.OUT_2);
            boolean took = screen.mouseClicked(at[0], at[1], 0);
            boolean pulled = screen.mouseDragged(at[0] - 14.0, at[1] + 9.0, 0, -14.0, 9.0);
            said("grabs a dot: " + took + ", " + pulled + ", from " + was + " to " + screen.design().get(Choice.OUT_2));
            DevShowcase.hover(mc, at[0] - 14.0, at[1] + 9.0);
        });
        snap(t + 70, "screen_dragged");
        at(t + 71, mc -> {
            GripScreen screen = (GripScreen) mc.screen;
            screen.mouseReleased(at[0] - 14.0, at[1] + 9.0, 0);
            DevShowcase.hover(mc, 1.0, 1.0);
        });
        at(t + 72, mc -> {
            GripScreen screen = (GripScreen) mc.screen;
            for (double[] on : screen.toClick()) {
                String was = screen.design().toString();
                boolean took = screen.mouseClicked(on[0], on[1], 0);
                screen.mouseReleased(on[0], on[1], 0);
                said("clicks at " + (int) on[0] + ", " + (int) on[1] + ": " + took + ", changed " + !was.equals(screen.design().toString()));
            }
        });
        String[] keys = {"undo", "look", "copy", "paste", "knob", "copy", "wheel", "paste"};
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            at(t + 74 + i * 3, mc -> {
                GripScreen screen = (GripScreen) mc.screen;
                String name = net.minecraft.network.chat.Component.translatable("gui.reikocars.grips." + key).getString();
                var button = screen.children().stream().filter(each -> each instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible && widget.active && widget.getMessage().getString().equals(name))
                        .map(each -> (net.minecraft.client.gui.components.AbstractWidget) each).findFirst().orElse(null);
                said(key + ": " + (button != null && screen.mouseClicked(button.getX() + 4.0, button.getY() + 4.0, 0)) + ", now " + screen.design());
                screen.mouseReleased(1.0, 1.0, 0);
            });
        }
        snap(t + 102, "screen_pasted");
        at(t + 103, mc -> mc.player.closeContainer());
        return t + 107;
    }

    private static int make(int t, GripDesign design, String what) {
        open(t);
        at(t + 12, mc -> {
            GripScreen screen = (GripScreen) mc.screen;
            screen.show(design, 0);
            screen.start();
        });
        boolean[] taken = new boolean[8];
        int long_ = design.isWheel() ? 760 : 420;
        for (int i = 14; i < long_; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof GripScreen screen) || screen.work() == null || taken[7]) {
                    return;
                }
                GripWork work = screen.work();
                if (work.isOver()) {
                    taken[7] = true;
                    said(what + ": " + work.score() + " " + work.verdict());
                    return;
                }
                int[] hand = work.steady(0.0F);
                screen.hand((hand[0] & 128) != 0, (hand[0] & 127) / 127.0F, (hand[1] & 127) / 127.0F);
                int which = switch (work.stage()) {
                    case CARVE -> work.carved() > 0.45F ? 0 : -1;
                    case OIL -> work.oiled() > 0.4F ? 1 : -1;
                    case WRAP -> work.turned() > work.turns() * 0.5F ? 2 : -1;
                    case SEW -> work.sewn() > work.stitches() / 2 ? work.isPulling() ? 4 : 3 : -1;
                    default -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "grips_make_" + what + "_" + (which + 1) + low(work.stage()));
                }
            });
        }
        snap(t + long_ + 4, "make_" + what + "_9done");
        at(t + long_ + 5, mc -> mc.player.closeContainer());
        return t + long_ + 8;
    }

    // ---- what there is to start from ----

    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int i = 0; i < 2; i++) {
                    List<GripPreset> all = GripPreset.of(i == 0);
                    for (int k = 0; k < all.size(); k++) {
                        BlockPos back = new BlockPos(40 + k % 5, -57 - k / 5 - i * 2 + (i == 0 ? 1 : 1), 60);
                        level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                        var shown = new net.minecraft.world.entity.Display.ItemDisplay(net.minecraft.world.entity.EntityType.ITEM_DISPLAY, level);
                        var tag = new net.minecraft.nbt.CompoundTag();
                        tag.putString("item_display", "gui");
                        shown.load(tag);
                        shown.getSlot(0).set(CustomPartItem.stack(fitted(all.get(k).design)));
                        shown.moveTo(back.getX() + 0.5, back.getY() + 0.5, 61.6, 180.0F, 0.0F); // (they show their backs otherwise)
                        level.addFreshEntity(shown);
                    }
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(40);
            aim(mc, 42.5, -57.5, 61.0, 0.0, 0.0, 6.4);
        });
        snap(t + 20, "wall");
        at(t + 21, mc -> aim(mc, 42.5, -56.5, 61.0, 0.0, 0.0, 3.6));
        snap(t + 27, "wall_wheels");
        at(t + 28, mc -> aim(mc, 42.5, -58.5, 61.0, 0.0, 0.0, 3.6));
        snap(t + 34, "wall_knobs");
        at(t + 35, mc -> {
            mc.options.fov().set(70);
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < 9; i++) {
                    player.getInventory().setItem(i, CustomPartItem.stack(fitted(GripPreset.values()[i * 2 + 1].design)));
                }
                player.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.CARVING_BENCH.get()));
            });
            aim(mc, 20.0, -59.0, 61.0, 0.0, 0.0, 4.4);
        });
        at(t + 40, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 42, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 70.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 67.0));
        snap(t + 48, "carried");
        at(t + 49, mc -> mc.player.closeContainer());
        snap(t + 56, "in_hand");
        at(t + 57, mc -> server(mc, player -> player.getInventory().clearContent()));
        return t + 58;
    }

    /** Each of them by itself, near enough to see how it's made. (After {@link #wall}, which puts them there.) */
    private static int close(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(40);
        });
        for (int i = 0; i < GripPreset.values().length; i++) {
            GripPreset each = GripPreset.values()[i];
            int which = GripPreset.of(each.design.isWheel()).indexOf(each);
            double x = 40.5 + which % 5;
            double y = -55.5 - which / 5 - (each.design.isWheel() ? 0 : 2);
            at(t + 1 + i * 5, mc -> aim(mc, x, y, 61.6, 0.0, 0.0, 1.45));
            snap(t + 5 + i * 5, "close_" + low(each));
        }
        at(t + 6 + GripPreset.values().length * 5, mc -> mc.options.fov().set(70));
        return t + 8 + GripPreset.values().length * 5;
    }

    // ---- in cars ----

    /** From outside: the whole car, and in past the door at the wheel. */
    private static int cars(int t) {
        List<Examples.Wild> all = Examples.held();
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.15, 0.2, 3.6, 1.3, 6.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 40.0 + i * 14.0, 0.0, 0.0F).setColor(all.get(i).color());
                }
            });
            mc.options.fov().set(38);
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 24 + i * 26;
            at(now, mc -> aim(mc, x, -59.15, 0.2, 3.6, 1.3, each.type().length / 2.0 + 3.6));
            snap(now + 12, "car_" + each.id());
            at(now + 13, mc -> {
                CustomCar car = mc.level.getEntitiesOfClass(CustomCar.class, new AABB(x - 3, -64, -3, x + 3, -50, 3)).getFirst();
                Vec3 wheel = car.partPosition(PartSlot.STEERING_WHEEL);
                aim(mc, wheel.x - 0.1, wheel.y, wheel.z, -0.25, 0.45, -1.15);
            });
            snap(now + 24, "inside_" + each.id());
        }
        at(t + 25 + all.size() * 26, mc -> mc.options.fov().set(70));
        return t + 26 + all.size() * 26;
    }

    /** From the driver's seat, looking {@code down}. */
    private static int seat(int t, String name, CarType type, java.util.function.Supplier<Build> build, int color, float yaw, float down) {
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
            mc.player.setYRot(yaw);
        });
        snap(t + 24, name);
        at(t + 25, mc -> server(mc, player -> {
            player.stopRiding();
            mine[0].discard();
        }));
        return t + 28;
    }

    private static Build with(Build build, GripPreset wheel, GripPreset knob) {
        return build.with(PartSlot.STEERING_WHEEL, fitted(wheel.design)).with(PartSlot.SHIFTER, fitted(knob.design));
    }

    private static int seats(int t) {
        for (Examples.Wild each : Examples.held()) {
            t = seat(t, "seat_" + each.id(), each.type(), each::build, each.color(), 12.0F, 34.0F);
        }
        CarType[] types = {CarType.SPORT_FRAME, CarType.VAN_FRAME, CarType.OFF_ROAD_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.HOT_ROD_FRAME};
        GripPreset[] wheels = {GripPreset.COCKPIT, GripPreset.SWEETHEART, GripPreset.GRAVEL, GripPreset.LONG_HAUL, GripPreset.HELM};
        GripPreset[] knobs = {GripPreset.WIZARD, GripPreset.EIGHT_BALL, GripPreset.T_HANDLE, GripPreset.BARBER, GripPreset.BONEYARD};
        for (int i = 0; i < types.length; i++) {
            CarType type = types[i];
            Build build = with(Examples.of(type), wheels[i], knobs[i]);
            t = seat(t, "seat_" + type.id(), type, () -> build, 0x9AA0A8, 12.0F, 34.0F);
        }
        return t;
    }

    /** Looking at the middle, and at a button, and using them; and the wheel turning. */
    private static int hands(int t) {
        Examples.Wild each = Examples.held("hands_full");
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), each.type(), each.build(), 0.5, 80.0, 0.0F);
                mine[0].setColor(each.color());
                mine[0].setOwner(player);
                player.startRiding(mine[0], true);
            });
        });
        int[] spots = {GripHands.HUB, 1, 3};
        String[] names = {"horn", "hazards", "wipers"};
        int now = t + 12;
        for (int i = 0; i < spots.length; i++) {
            int spot = spots[i];
            at(now, mc -> {
                if (!(mc.player.getVehicle() instanceof CustomCar car)) {
                    return;
                }
                // (Whichever way finds it first, a degree at a time.)
                for (float down = 0.0F; down < 80.0F; down += 0.5F) {
                    for (float yaw = -30.0F; yaw < 30.0F; yaw += 0.5F) {
                        if (GripHands.aim(car, mc.player.getEyePosition(), Vec3.directionFromRotation(down, yaw)) == spot
                                && GripHands.aim(car, mc.player.getEyePosition(), Vec3.directionFromRotation(down + 0.8F, yaw + 0.8F)) == spot) {
                            mc.player.setXRot(down + 0.4F);
                            mc.player.setYRot(yaw + 0.4F);
                            said("found " + spot + " at " + yaw + ", " + down);
                            return;
                        }
                    }
                }
                said("can't find " + spot);
            });
            snap(now + 8, "hands_" + names[i]);
            at(now + 9, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
            at(now + 14, mc -> said(spot + ": honking " + GripHands.isHonking() + ", signal " + (mc.player.getVehicle() instanceof CustomCar car ? car.signal() : -1)));
            at(now + 15, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
            now += 20;
        }
        at(now, mc -> {
            mc.player.setXRot(30.0F);
            mc.player.setYRot(0.0F);
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });
        at(now + 28, mc -> said("turned " + (mc.player.getVehicle() instanceof CustomCar car ? car.steerAngle(1.0F) : Float.NaN)));
        snap(now + 30, "hands_turning");
        at(now + 31, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            server(mc, player -> {
                player.stopRiding();
                mine[0].discard();
            });
        });
        return now + 34;
    }

    /** In a kart, a buggy and a tractor. */
    private static int toys(int t) {
        CarType[] types = {CarType.KART_FRAME, CarType.BEACH_BUGGY_FRAME, CarType.UTILITY_TRACTOR_FRAME, CarType.SLED_FRAME};
        for (CarType type : types) {
            Build from = Examples.of(type);
            var frame = com.reiko.cars.custom.FrameKind.of(type);
            for (GripPreset preset : List.of(GripPreset.TRACK_DAY, GripPreset.HEAVYWEIGHT)) {
                PartSlot slot = preset.design.isWheel() ? PartSlot.STEERING_WHEEL : PartSlot.SHIFTER;
                if (from.has(slot) && frame.takes(slot, CustomParts.get(preset.design.part()).with(preset.design))) {
                    from = from.with(slot, fitted(preset.design));
                }
            }
            Build build = from;
            t = seat(t, "toy_" + type.id(), type, () -> build, 0xC8452E, 12.0F, 34.0F);
        }
        return t;
    }
}
