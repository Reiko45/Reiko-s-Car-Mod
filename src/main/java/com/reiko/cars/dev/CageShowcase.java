package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CagePreset;
import com.reiko.cars.cage.CageRoom;
import com.reiko.cars.cage.CageWork;
import com.reiko.cars.cage.Pick;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.cage.CageScreen;
import com.reiko.cars.client.chassis.FrameView.From;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlocks;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: roll cages made by hand: {@code ./gradlew runClient -Pshowcase=cages:bench}, or screens, drag, make, wall, cars, others, sit, guide. */
final class CageShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private CageShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.CAGE_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screens", "drag", "make", "wall", "cars", "others", "sit") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screens" -> screens(t);
                case "drag" -> drag(t);
                case "make" -> make(t);
                case "wall" -> wall(t);
                case "cars" -> cars(t);
                case "others" -> others(t);
                case "drawn" -> drawn(t);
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
        at(time, mc -> shot(mc, "cages_" + name));
    }

    private static void said(String what) {
        com.reiko.cars.ReikoCars.LOGGER.info("[cages] {}", what);
    }

    private static Fitted fitted(CageDesign design) {
        return Fitted.tight(CustomParts.get(CageDesign.PART).with(design));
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

    /** Opens it, with a car standing next to it if there's a {@code type}. */
    private static void open(int time, CarType type) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
            server(mc, player -> {
                player.serverLevel().getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(BENCH).inflate(30.0)).forEach(net.minecraft.world.entity.Entity::discard);
                if (type != null) {
                    custom(player.serverLevel(), type, Examples.of(type), 5.5, 0.0, 0.0F).setColor(0x2F6FB5);
                }
            });
        });
        at(time + 6, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 10, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static CageScreen screen(Minecraft mc) {
        return (CageScreen) mc.screen;
    }

    private static void show(int time, CageDesign design, int page, String name) {
        at(time, mc -> screen(mc).show(design, page));
        snap(time + 6, name);
    }

    private static int screens(int t) {
        open(t, CarType.MIDSIZE_FRAME);
        t += 14;
        snap(t, "screen_near");
        CageRoom mid = CageRoom.of("m27");
        show(t + 2, CagePreset.RALLY.design(mid), CageScreen.BARS, "screen_bars");
        at(t + 10, mc -> screen(mc).look(From.SIDE, 0.0F, 0.0F));
        snap(t + 14, "screen_side");
        at(t + 15, mc -> screen(mc).look(From.TOP, 0.0F, 0.0F));
        snap(t + 19, "screen_top");
        at(t + 20, mc -> screen(mc).look(From.FRONT, 0.0F, 0.0F));
        snap(t + 24, "screen_front");
        at(t + 25, mc -> screen(mc).look(From.FREE, 0.0F, 0.0F));
        show(t + 26, CagePreset.SHOW.design(mid), CageScreen.FINISH, "screen_finish");
        at(t + 34, mc -> screen(mc).pick(Pick.COLOR));
        snap(t + 38, "screen_colors");
        show(t + 40, CagePreset.COBWEB.design(CageRoom.of("s20")), CageScreen.BARS, "screen_low");
        show(t + 48, CagePreset.FULL.design(CageRoom.of("b61")), CageScreen.BARS, "screen_bus");
        show(t + 56, CagePreset.FULL.design(CageRoom.of("h20")), CageScreen.BARS, "screen_rig");
        // What's wrong with one, and which bars work hardest.
        at(t + 64, mc -> {
            CageDesign full = CagePreset.FULL.design(mid);
            screen(mc).show(full.with(full.joints, full.bars.subList(1, full.bars.size())).with(Pick.METAL, 2).with(Pick.WALL, 0), CageScreen.BARS);
        });
        snap(t + 70, "screen_weak");
        at(t + 71, mc -> {
            screen(mc).show(CagePreset.HALF.design(mid), CageScreen.BARS);
            double[] on = screen(mc).toClick();
            DevShowcase.hover(mc, on[0] - 40.0, on[1] + 8 * 12 + 4 + 8);
        });
        snap(t + 77, "screen_guard");
        at(t + 78, mc -> DevShowcase.hover(mc, 1.0, 1.0));
        String[] keys = {"copy", "page.finish", "page.bars", "tool.bar", "look.side", "tool.move", "undo", "paste"};
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            at(t + 80 + i * 3, mc -> press(mc, key));
        }
        at(t + 105, mc -> {
            double[] on = screen(mc).toClick();
            String was = screen(mc).design().toString();
            boolean took = screen(mc).mouseClicked(on[0], on[1], 0);
            screen(mc).mouseReleased(on[0], on[1], 0);
            said("clicks at " + (int) on[0] + ", " + (int) on[1] + ": " + took + ", changed " + !was.equals(screen(mc).design().toString()));
        });
        at(t + 107, mc -> mc.player.closeContainer());
        return t + 112;
    }

    private static void press(Minecraft mc, String key) {
        CageScreen screen = screen(mc);
        String name = Component.translatable("gui.reikocars.cages." + key).getString();
        AbstractWidget button = screen.children().stream().filter(each -> each instanceof AbstractWidget widget && widget.visible && widget.active && widget.getMessage().getString().equals(name))
                .map(each -> (AbstractWidget) each).findFirst().orElse(null);
        said(key + ": " + (button != null && screen.mouseClicked(button.getX() + 4.0, button.getY() + 4.0, 0)) + ", now " + screen.design());
        screen.mouseReleased(1.0, 1.0, 0);
    }

    /** Pulls it about with the mouse: a joint, a bend into a bar, a new brace, and one taken out. */
    private static int drag(int t) {
        open(t, null);
        t += 14;
        CageRoom room = CageRoom.of("m27");
        at(t, mc -> {
            screen(mc).show(CagePreset.HALF.design(room), CageScreen.BARS);
            screen(mc).take(CageScreen.Tool.MOVE);
            screen(mc).look(From.SIDE, 0.0F, 0.0F);
        });
        double[] at = new double[2];
        at(t + 4, mc -> { // the top of the hoop, forward
            float[] on = screen(mc).spot(1, -1, false);
            pull(mc, on, -16.0F, 5.0F, at); // (what is welded to the hoop there goes along)
        });
        snap(t + 8, "drag_1joint");
        at(t + 9, mc -> letGo(mc, at, "moved a joint"));
        at(t + 11, mc -> { // a bend into a brace
            float[] on = screen(mc).spot(-1, 1, false);
            pull(mc, on, 14.0F, -8.0F, at);
        });
        snap(t + 15, "drag_2bend");
        at(t + 16, mc -> letGo(mc, at, "pulled a bend"));
        at(t + 18, mc -> { // a brace, from one joint out into the open
            screen(mc).take(CageScreen.Tool.BAR);
            float[] on = screen(mc).spot(0, -1, false);
            pull(mc, on, -46.0F, -30.0F, at);
        });
        snap(t + 22, "drag_3bar");
        at(t + 23, mc -> letGo(mc, at, "drew a brace"));
        snap(t + 27, "drag_4drawn");
        at(t + 28, mc -> {
            screen(mc).take(CageScreen.Tool.ERASE);
            float[] on = screen(mc).spot(-1, screen(mc).design().bars.size() - 1, false);
            boolean took = screen(mc).mouseClicked(on[0], on[1], 0);
            at[0] = on[0];
            at[1] = on[1];
            letGo(mc, at, "took one out " + took);
        });
        snap(t + 32, "drag_5erased");
        for (int i = 0; i < 5; i++) {
            at(t + 34 + i, mc -> {
                boolean took = mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_Z, 0, org.lwjgl.glfw.GLFW.GLFW_MOD_CONTROL);
                said("undo " + took + ": " + screen(mc).design().bars.size() + " bars, " + screen(mc).design().joints.size() + " joints");
                press(mc, "undo");
            });
        }
        // And one into the hoop, seen from in front: both sides of it bend.
        at(t + 41, mc -> {
            screen(mc).show(CagePreset.ROLL_BAR.design(room), CageScreen.BARS);
            screen(mc).take(CageScreen.Tool.MOVE);
            screen(mc).look(From.FRONT, 0.0F, 0.0F);
        });
        at(t + 45, mc -> {
            float[] a = screen(mc).spot(0, -1, false);
            float[] b = screen(mc).spot(1, -1, false);
            pull(mc, new float[] {a[0] * 0.35F + b[0] * 0.65F, a[1] * 0.35F + b[1] * 0.65F}, 0.0F, -6.0F, at);
            pull(mc, new float[] {(float) at[0], (float) at[1]}, (float) Math.signum((mc.getWindow().getGuiScaledWidth() / 2.0 - 70.0) - at[0]) * 12.0F, 0.0F, at);
        });
        snap(t + 49, "drag_6hoop");
        at(t + 50, mc -> letGo(mc, at, "bent the hoop"));
        at(t + 52, mc -> mc.player.closeContainer());
        return t + 56;
    }

    private static void pull(Minecraft mc, float[] on, float x, float y, double[] at) {
        boolean took = mc.screen.mouseClicked(on[0], on[1], 0);
        boolean pulled = false;
        for (int i = 1; i <= 8; i++) {
            at[0] = on[0] + x * i / 8.0F;
            at[1] = on[1] + y * i / 8.0F;
            pulled = mc.screen.mouseDragged(at[0], at[1], 0, x / 8.0F, y / 8.0F);
        }
        said("took hold " + took + ", pulled " + pulled + " from " + (int) on[0] + ", " + (int) on[1]);
        DevShowcase.hover(mc, at[0], at[1]);
    }

    private static void letGo(Minecraft mc, double[] at, String what) {
        mc.screen.mouseReleased(at[0], at[1], 0);
        DevShowcase.hover(mc, 1.0, 1.0);
        CageDesign now = screen(mc).design();
        said(what + ": " + now.bars.size() + " bars, " + now.joints.size() + " joints, " + now.test().faults);
    }

    private static int make(int t) {
        open(t, null);
        at(t + 14, mc -> {
            screen(mc).show(CagePreset.HALF.design(CageRoom.of("m27")).painted(0x2F6FB5), CageScreen.BARS);
            screen(mc).start();
        });
        boolean[] taken = new boolean[8];
        int end = 1100;
        for (int i = 16; i < end; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof CageScreen screen) || screen.work() == null || taken[7]) {
                    return;
                }
                CageWork work = screen.work();
                if (work.isOver()) {
                    taken[7] = true;
                    said("made: " + work.score() + " " + work.verdict() + " in " + work.steps() + " steps");
                    return;
                }
                screen.hand(work.expert(0.0F));
                int which = switch (work.stage()) {
                    case SLIDE -> work.steps() > 8 ? 0 : -1;
                    case PUMP -> work.pumped() > 25.0F ? 1 : -1;
                    case SLANT -> work.notched() == 1 ? 2 : -1;
                    case SAW -> work.cut() > 0.5F ? 3 : -1;
                    case WELD -> work.welds() > 4 && work.welding() >= 0 && work.welded(work.welding()) > 0.5F ? 4 : -1;
                    default -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "cages_make_" + (which + 1) + low(work.stage()));
                }
            });
        }
        snap(t + end + 4, "make_9done");
        at(t + end + 5, mc -> mc.player.closeContainer());
        return t + end + 8;
    }

    // ---- what there is to start from ----

    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                List<CagePreset> all = CagePreset.ALL;
                for (int k = 0; k < 12; k++) {
                    BlockPos back = new BlockPos(40 + k % 4, -57 - k / 4, 60);
                    level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    if (k >= all.size()) {
                        continue;
                    }
                    var shown = new net.minecraft.world.entity.Display.ItemDisplay(net.minecraft.world.entity.EntityType.ITEM_DISPLAY, level);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    tag.putString("item_display", "gui");
                    shown.load(tag);
                    shown.getSlot(0).set(CustomPartItem.stack(fitted(all.get(k).design(CageRoom.of("m27")))));
                    shown.moveTo(back.getX() + 0.5, back.getY() + 0.5, 61.6, 180.0F, 0.0F); // (they show their backs otherwise)
                    level.addFreshEntity(shown);
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(40);
            aim(mc, 42.0, -57.5, 61.0, 0.0, 0.0, 4.6);
        });
        snap(t + 20, "wall");
        at(t + 21, mc -> {
            mc.options.fov().set(70);
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < 9; i++) {
                    player.getInventory().setItem(i, CustomPartItem.stack(fitted(CagePreset.ALL.get(i + 2).design(CageRoom.of("m27")))));
                }
                player.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.CAGE_BENCH.get()));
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

    // ---- in cars ----

    /** One car, from the front corner of it, and from further up at its side. */
    private static int car(int t, String name, CarType type, Build build, int color, double x) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(38);
            server(mc, player -> custom(player.serverLevel(), type, build, x, 0.0, 0.0F).setColor(color));
            aim(mc, x, -59.15, 0.2, 3.6, 1.8, type.length / 2.0 + 3.6);
        });
        snap(t + 22, "car_" + name);
        at(t + 23, mc -> aim(mc, x, -58.8, 0.2, 3.4, 3.0, -2.2));
        snap(t + 30, "in_" + name);
        at(t + 31, mc -> mc.options.fov().set(70));
        return t + 32;
    }

    private static int cars(int t) {
        int i = 0;
        for (Examples.Wild each : Examples.caged()) {
            t = car(t, each.id(), each.type(), each.build(), each.color(), 40.0 + i++ * 14.0);
        }
        return t;
    }

    /** With the roof off, wherever it comes off, and a different cage in each. */
    private static int others(int t) {
        CarType[] types = {CarType.MICRO_FRAME, CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.LOWRIDER_FRAME, CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.HIGHBOY_FRAME, CarType.ROADSTER_FRAME};
        CagePreset[] cages = {CagePreset.OVAL, CagePreset.RALLY, CagePreset.BASKET, CagePreset.COBWEB, CagePreset.FULL, CagePreset.RIBS, CagePreset.DRAG, CagePreset.ROLL_BAR};
        for (int i = 0; i < types.length; i++) {
            Build build = Examples.of(types[i]).with(PartSlot.ROLL_CAGE, fitted(cages[i].design(CageRoom.of(FrameKind.of(types[i]))))).without(PartSlot.ROOF).without(PartSlot.WINDSHIELD);
            t = car(t, types[i].id(), types[i], build, 0x9AA0A8, 100.0 + i * 14.0);
        }
        return t;
    }

    /** In cabs somebody's drawn, where it bends along with the roof: at the bench with one next to it, and with the roof off. */
    private static int drawn(int t) {
        CagePreset[] cages = {CagePreset.FULL, CagePreset.RALLY, CagePreset.SHOW, CagePreset.FULL};
        int i = 0;
        t += 30;
        for (Examples.Wild each : List.of(Examples.rigs().get(0), Examples.rigs().get(1), Examples.own().get(0), Examples.own().get(1))) {
            Build build = each.build().without(PartSlot.ROLL_CAGE);
            CageDesign cage = cages[i].design(CageRoom.of(FrameKind.of(build.work().form().design())));
            open(t, null);
            at(t + 1, mc -> server(mc, player -> custom(player.serverLevel(), each.type(), build, 5.5, 0.0, 0.0F).setColor(each.color())));
            show(t + 16, cage, CageScreen.BARS, "drawn_" + each.id());
            at(t + 23, mc -> screen(mc).look(From.SIDE, 0.0F, 0.0F));
            snap(t + 27, "drawn_" + each.id() + "_side");
            show(t + 28, cage, CageScreen.FINISH, "drawn_" + each.id() + "_made");
            at(t + 35, mc -> {
                screen(mc).look(From.FREE, 0.0F, 0.0F);
                mc.setScreen(null);
            });
            t = car(t + 37, "open_" + each.id(), each.type(), build.with(PartSlot.ROLL_CAGE, fitted(cage)).without(PartSlot.ROOF).without(PartSlot.WINDSHIELD), 0x9AA0A8, 300.0 + i++ * 14.0);
        }
        return t;
    }

    /** The entry in the Car Manual, two pages at a time. */
    private static int guide(int t) {
        for (int page = 0; page < 10; page += 2) {
            int from = page;
            at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/own_cages"), from));
            snap(t + 8, "guide_" + page);
            t += 10;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }

    /** In the front seat, looking ahead and across; and somebody in it, from outside. */
    private static int sit(int t) {
        for (Examples.Wild each : Examples.caged()) {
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
                mc.player.setXRot(6.0F);
                mc.player.setYRot(-30.0F);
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
