package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.seats.SeatScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.seats.Pick;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatPreset;
import com.reiko.cars.seats.SeatWork;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: seats made by hand: {@code ./gradlew runClient -Pshowcase=seats:bench}, or screens, make, glue, wall, close, cars, others, sit, guide. */
final class SeatShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private SeatShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.SEAT_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screens", "make", "wall", "cars", "others", "sit") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screens" -> screens(t);
                case "make" -> make(t, SeatPreset.GRAND_TOURER.design, "welded");
                case "glue" -> make(t, SeatPreset.BEACH_HUT.design, "glued");
                case "wall" -> wall(t);
                case "close" -> close(t);
                case "cars" -> cars(t);
                case "others" -> others(t);
                case "guide" -> guide(t);
                default -> sit(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "seats_" + name));
    }

    private static void said(String what) {
        com.reiko.cars.ReikoCars.LOGGER.info("[seats] {}", what);
    }

    private static Fitted fitted(SeatDesign design) {
        return Fitted.tight(CustomParts.get(SeatDesign.PART).with(design));
    }

    private static String low(Enum<?> each) {
        return each.name().toLowerCase(Locale.ROOT);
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

    private static void show(int time, SeatDesign design, int page, String name) {
        at(time, mc -> ((SeatScreen) mc.screen).show(design, page));
        snap(time + 6, name);
    }

    private static int screens(int t) {
        Upholstery roll = new Upholstery(Fabric.VELVET, Stitch.DIAMONDS, 0x1F6B4A, 0x2A8A60, 0xE8C050);
        at(t, mc -> server(mc, player -> {
            player.getInventory().setItem(20, UpholsteryItem.roll(roll, 2));
            player.getInventory().setItem(21, UpholsteryItem.roll(SeatPreset.CANYON.design.cover(), 1));
        }));
        open(t);
        t += 10;
        show(t, SeatPreset.GRAND_TOURER.design, 0, "screen_shape");
        show(t + 8, SeatPreset.CANYON.design, 1, "screen_frame");
        at(t + 15, mc -> ((SeatScreen) mc.screen).layer(1));
        snap(t + 20, "screen_foam");
        at(t + 21, mc -> ((SeatScreen) mc.screen).layer(2));
        snap(t + 26, "screen_bare");
        at(t + 27, mc -> ((SeatScreen) mc.screen).layer(0));
        show(t + 28, SeatPreset.THRONE.design, 2, "screen_cover");
        show(t + 36, SeatPreset.LAP_RECORD.design, 3, "screen_extras");
        show(t + 44, SeatPreset.BOULEVARD.design, 0, "screen_bench");
        // Turned round, with the colors open, and with a dot being pulled.
        at(t + 52, mc -> {
            SeatScreen screen = (SeatScreen) mc.screen;
            screen.show(SeatPreset.COTTON_CANDY.design, 2);
            screen.pick(Pick.MAIN);
        });
        snap(t + 58, "screen_colors");
        at(t + 59, mc -> {
            SeatScreen screen = (SeatScreen) mc.screen;
            screen.show(SeatPreset.THRONE.design, 1);
            screen.look(205.0F, 12.0F);
        });
        snap(t + 65, "screen_behind");
        at(t + 66, mc -> {
            SeatScreen screen = (SeatScreen) mc.screen;
            screen.show(SeatPreset.EVERYDAY.design, 0);
            screen.look(28.0F, 14.0F);
        });
        double[] at = new double[2];
        at(t + 70, mc -> {
            SeatScreen screen = (SeatScreen) mc.screen;
            float[] dot = screen.dot(Pick.WIDE_4);
            if (dot == null) {
                said("no dot");
                return;
            }
            at[0] = dot[0];
            at[1] = dot[1];
            int was = screen.design().get(Pick.WIDE_4);
            boolean took = screen.mouseClicked(at[0], at[1], 0);
            boolean pulled = screen.mouseDragged(dot[2], dot[3], 0, dot[2] - dot[0], dot[3] - dot[1]);
            said("grabs a dot: " + took + ", " + pulled + ", from " + was + " to " + screen.design().get(Pick.WIDE_4));
            at[0] = dot[2];
            at[1] = dot[3];
            DevShowcase.hover(mc, at[0], at[1]);
        });
        snap(t + 74, "screen_dragged");
        at(t + 75, mc -> {
            mc.screen.mouseReleased(at[0], at[1], 0);
            DevShowcase.hover(mc, 1.0, 1.0);
        });
        at(t + 76, mc -> {
            SeatScreen screen = (SeatScreen) mc.screen;
            double[] on = screen.toClick();
            String was = screen.design().toString();
            boolean took = screen.mouseClicked(on[0], on[1], 0);
            screen.mouseReleased(on[0], on[1], 0);
            said("clicks at " + (int) on[0] + ", " + (int) on[1] + ": " + took + ", changed " + !was.equals(screen.design().toString()));
        });
        String[] keys = {"undo", "look", "copy", "page.cover", "roll", "roll", "layer.0", "paste"};
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            at(t + 78 + i * 3, mc -> press(mc, key));
        }
        snap(t + 104, "screen_pasted");
        at(t + 105, mc -> press(mc, "roll"));
        at(t + 106, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 + 60.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 40.0));
        snap(t + 111, "screen_rolled");
        at(t + 112, mc -> mc.player.closeContainer());
        return t + 116;
    }

    private static void press(Minecraft mc, String key) {
        SeatScreen screen = (SeatScreen) mc.screen;
        String name = Component.translatable("gui.reikocars.seats." + key).getString();
        AbstractWidget button = screen.children().stream().filter(each -> each instanceof AbstractWidget widget && widget.visible && widget.active && widget.getMessage().getString().equals(name))
                .map(each -> (AbstractWidget) each).findFirst().orElse(null);
        said(key + ": " + (button != null && screen.mouseClicked(button.getX() + 4.0, button.getY() + 4.0, 0)) + ", now " + screen.design());
        screen.mouseReleased(1.0, 1.0, 0);
    }

    private static int make(int t, SeatDesign design, String what) {
        open(t);
        at(t + 12, mc -> {
            SeatScreen screen = (SeatScreen) mc.screen;
            screen.show(design, 0);
            screen.start();
        });
        boolean[] taken = new boolean[8];
        int end = design.equals(SeatPreset.BEACH_HUT.design) ? 560 : 700;
        for (int i = 14; i < end; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof SeatScreen screen) || screen.work() == null || taken[7]) {
                    return;
                }
                SeatWork work = screen.work();
                if (work.isOver()) {
                    taken[7] = true;
                    said(what + ": " + work.score() + " " + work.verdict());
                    return;
                }
                int[] hand = work.steady(0.0F);
                screen.hand((hand[0] & 128) != 0, (hand[0] & 127) / 127.0F, (hand[1] & 127) / 127.0F, (hand[1] & 128) != 0);
                int which = switch (work.stage()) {
                    case WELD -> work.share() > 0.6F ? 1 : work.share() > 0.08F && work.isSparking() ? 0 : -1;
                    case CARVE -> work.share() > 0.5F ? 2 : -1;
                    case COVER -> work.clipped() == 0 && work.pull() > 0.5F ? 3 : work.clipped() >= 7 && work.pull() > 0.5F ? 4 : -1;
                    default -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "seats_make_" + what + "_" + (which + 1) + low(work.stage()));
                }
            });
        }
        snap(t + end + 4, "make_" + what + "_9done");
        at(t + end + 5, mc -> mc.player.closeContainer());
        return t + end + 8;
    }

    // ---- what there is to start from ----

    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                List<SeatPreset> all = SeatPreset.ALL;
                for (int k = 0; k < 15; k++) {
                    BlockPos back = new BlockPos(40 + k % 5, -57 - k / 5, 60);
                    level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    if (k >= all.size()) {
                        continue;
                    }
                    var shown = new net.minecraft.world.entity.Display.ItemDisplay(net.minecraft.world.entity.EntityType.ITEM_DISPLAY, level);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    tag.putString("item_display", "gui");
                    shown.load(tag);
                    shown.getSlot(0).set(CustomPartItem.stack(fitted(all.get(k).design)));
                    shown.moveTo(back.getX() + 0.5, back.getY() + 0.5, 61.6, 180.0F, 0.0F); // (they show their backs otherwise)
                    level.addFreshEntity(shown);
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(40);
            aim(mc, 42.5, -57.5, 61.0, 0.0, 0.0, 5.0);
        });
        snap(t + 20, "wall");
        at(t + 21, mc -> {
            mc.options.fov().set(70);
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < 9; i++) {
                    player.getInventory().setItem(i, CustomPartItem.stack(fitted(SeatPreset.ALL.get(i + 3).design)));
                }
                player.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.SEAT_BENCH.get()));
            });
            aim(mc, 20.0, -59.0, 61.0, 0.0, 0.0, 4.4);
        });
        at(t + 26, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 28, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 70.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 67.0));
        snap(t + 34, "carried");
        at(t + 35, mc -> mc.player.closeContainer());
        snap(t + 42, "in_hand");
        at(t + 43, mc -> server(mc, player -> player.getInventory().clearContent()));
        return t + 44;
    }

    /** Each of them by itself, near enough to see how it's made. (After {@link #wall}, which puts them there.) */
    private static int close(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(40);
        });
        for (int i = 0; i < SeatPreset.ALL.size(); i++) {
            double x = 40.5 + i % 5;
            double y = -56.5 - i / 5;
            at(t + 1 + i * 5, mc -> aim(mc, x, y, 61.6, 0.0, 0.0, 1.45));
            snap(t + 5 + i * 5, "close_" + low(SeatPreset.ALL.get(i)));
        }
        at(t + 6 + SeatPreset.ALL.size() * 5, mc -> mc.options.fov().set(70));
        return t + 8 + SeatPreset.ALL.size() * 5;
    }

    // ---- in cars ----

    /** One car, from the front corner of it, and from above through where the roof would be. */
    private static int car(int t, String name, CarType type, Build build, int color, double x) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(38);
            server(mc, player -> custom(player.serverLevel(), type, build, x, 0.0, 0.0F).setColor(color));
            aim(mc, x, -59.15, 0.2, 3.6, 1.8, type.length / 2.0 + 3.6);
        });
        snap(t + 22, "car_" + name);
        at(t + 23, mc -> {
            CustomCar car = mc.level.getEntitiesOfClass(CustomCar.class, new AABB(x - 3, -64, -3, x + 3, -50, 3)).getFirst();
            Vec3 seat = car.partPosition(PartSlot.SEATS);
            aim(mc, seat.x, seat.y + 0.1, seat.z, 1.5, 1.5, 1.6);
        });
        snap(t + 30, "in_" + name);
        at(t + 31, mc -> mc.options.fov().set(70));
        return t + 32;
    }

    private static int cars(int t) {
        int i = 0;
        for (Examples.Wild each : Examples.seated()) {
            t = car(t, each.id(), each.type(), each.build(), each.color(), 40.0 + i++ * 14.0);
        }
        return t;
    }

    /** With the roof off, wherever it comes off, and different seats in each. */
    private static int others(int t) {
        CarType[] types = {CarType.MICRO_FRAME, CarType.PICKUP_FRAME, CarType.VAN_FRAME, CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.OFF_ROAD_FRAME, CarType.HIGHBOY_FRAME};
        SeatPreset[] seats = {SeatPreset.CANYON, SeatPreset.MALT_SHOP, SeatPreset.CAPTAIN, SeatPreset.MILLION_MILES, SeatPreset.BEACH_HUT, SeatPreset.TAIL_GUNNER, SeatPreset.BARE_BONES};
        for (int i = 0; i < types.length; i++) {
            Build build = Examples.of(types[i]).with(PartSlot.SEATS, fitted(seats[i].design)).without(PartSlot.ROOF).without(PartSlot.WINDSHIELD);
            t = car(t, types[i].id(), types[i], build, 0x9AA0A8, 100.0 + i * 14.0);
        }
        return t;
    }

    /** The entry in the Car Manual, two pages at a time. */
    private static int guide(int t) {
        for (int page = 0; page < 10; page += 2) {
            int from = page;
            at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/own_seats"), from));
            snap(t + 8, "guide_" + page);
            t += 10;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }

    /** In the front seat, looking across at the other one. */
    private static int sit(int t) {
        for (Examples.Wild each : Examples.seated()) {
            CustomCar[] mine = new CustomCar[1];
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    mine[0] = custom(player.serverLevel(), each.type(), each.build(), 0.5, 80.0, 0.0F);
                    mine[0].setColor(each.color());
                    mine[0].setOwner(player);
                    player.startRiding(mine[0], true);
                });
            });
            at(t + 8, mc -> {
                mc.player.setXRot(22.0F);
                mc.player.setYRot(-80.0F);
            });
            snap(t + 24, "sit_" + each.id());
            at(t + 25, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            at(t + 26, mc -> {
                mc.player.setXRot(10.0F);
                mc.player.setYRot(-20.0F);
            });
            snap(t + 34, "sat_" + each.id());
            at(t + 35, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    player.stopRiding();
                    mine[0].discard();
                });
            });
            t += 38;
        }
        return t;
    }
}
