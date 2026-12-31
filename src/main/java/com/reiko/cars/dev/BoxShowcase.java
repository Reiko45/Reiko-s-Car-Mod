package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.speaker.BoxScreen;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.speaker.BoxChoice;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxPreset;
import com.reiko.cars.speaker.BoxWork;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: speaker boxes made by hand: {@code ./gradlew runClient -Pshowcase=speakerbox:bench}, or screens, clicks, make, sealed, wall, cars, trunks, night. */
final class BoxShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);
    private static final List<CustomCar> CARS = new ArrayList<>();

    private BoxShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.SPEAKER_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screens", "clicks", "make", "sealed", "wall", "cars", "trunks", "night") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screens" -> screens(t);
                case "clicks" -> clicks(t);
                case "make" -> make(t, BoxPreset.DAILY_THUNDER.design, "ported", true);
                case "slot" -> make(t, BoxPreset.ONE_LOUD_THING.design, "slot", true);
                case "sealed" -> make(t, BoxPreset.EVERYDAY.design, "sealed", true);
                case "clear" -> make(t, BoxPreset.GLASS_HOUSE.design, "clear", true);
                case "slowly" -> make(t, BoxPreset.EVERYDAY.design, "slowly", false);
                case "wall" -> wall(t);
                case "cars" -> cars(t, 4200);
                case "night" -> cars(t, 18000);
                case "guide" -> guide(t);
                case "ghost" -> ghost(t);
                default -> trunks(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "box_" + name));
    }

    private static void said(String what) {
        com.reiko.cars.ReikoCars.LOGGER.info("[box] {}", what);
    }

    private static Fitted fitted(BoxDesign design) {
        return Fitted.tight(CustomParts.get(BoxDesign.PART).with(design));
    }

    private static String low(Enum<?> each) {
        return each.name().toLowerCase(Locale.ROOT);
    }

    private static BoxScreen screen(Minecraft mc) {
        return (BoxScreen) mc.screen;
    }

    // ---- the bench ----

    private static int bench(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.35, 0.5, 0.9, 0.8, 1.7);
        });
        snap(t + 12, "bench");
        at(t + 13, mc -> {
            aim(mc, 0.5, -59.35, 0.5, -1.1, 0.7, 1.5);
            server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, true), 3));
        });
        snap(t + 22, "bench_lit");
        at(t + 23, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, false), 3)));
        return t + 26;
    }

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static void show(int time, BoxDesign design, int page, BoxScreen.Tab tab, String name) {
        at(time, mc -> screen(mc).show(design, page, tab));
        snap(time + 6, name);
    }

    private static int screens(int t) {
        open(t);
        t += 10;
        show(t, BoxPreset.DAILY_THUNDER.design, 0, BoxScreen.Tab.BOX, "screen_box");
        show(t + 8, BoxPreset.WALL_OF_TENS.design, 1, BoxScreen.Tab.BOX, "screen_speakers");
        show(t + 16, BoxPreset.GLASS_HOUSE.design, 2, BoxScreen.Tab.BOX, "screen_air");
        show(t + 24, BoxPreset.ONE_LOUD_THING.design, 3, BoxScreen.Tab.BOX, "screen_looks");
        at(t + 32, mc -> {
            screen(mc).show(BoxPreset.OLD_OAK.design, 0, BoxScreen.Tab.TRUNK);
            screen(mc).trunkOf(CarType.CRUISER_FRAME, "rear_wagon");
        });
        snap(t + 38, "screen_trunk");
        at(t + 39, mc -> {
            screen(mc).show(BoxPreset.EVERYDAY.design, 0, BoxScreen.Tab.TRUNK);
            screen(mc).trunkOf(CarType.MIDSIZE_FRAME, "rear_notchback");
        });
        snap(t + 45, "screen_trunk_sedan");
        at(t + 46, mc -> {
            screen(mc).show(BoxPreset.BIG_EIGHTEEN.design, 0, BoxScreen.Tab.TRUNK);
            screen(mc).trunkOf(CarType.MIDSIZE_FRAME, "rear_notchback");
        });
        snap(t + 52, "screen_trunk_wont");
        show(t + 53, BoxPreset.LONG_NOTE.design, 2, BoxScreen.Tab.SOUND, "screen_sound");
        at(t + 60, mc -> screen(mc).show(BoxPreset.DAILY_THUNDER.design, 2, BoxScreen.Tab.SOUND));
        at(t + 61, mc -> screen(mc).press());
        snap(t + 90, "screen_hear");
        at(t + 91, mc -> screen(mc).press());
        at(t + 92, mc -> {
            screen(mc).show(BoxPreset.PARTY_PIECE.design, 1, BoxScreen.Tab.BOX);
            screen(mc).pick(BoxChoice.CONE_COLOR);
        });
        snap(t + 98, "screen_colors");
        at(t + 99, mc -> {
            screen(mc).show(BoxPreset.GLASS_HOUSE.design, 0, BoxScreen.Tab.BOX);
            screen(mc).look(-140.0F, 24.0F);
        });
        snap(t + 105, "screen_behind");
        at(t + 106, mc -> screen(mc).show(BoxPreset.EVERYDAY.design.sized(3, 2, 2), 0, BoxScreen.Tab.BOX));
        snap(t + 112, "screen_wrong");
        at(t + 113, mc -> mc.player.closeContainer());
        return t + 117;
    }

    /** What a mouse can do in there. */
    private static int clicks(int t) {
        open(t);
        t += 10;
        double[] at = new double[2];
        at(t, mc -> screen(mc).show(BoxPreset.DAILY_THUNDER.design, 1, BoxScreen.Tab.BOX));
        at(t + 4, mc -> {
            BoxScreen screen = screen(mc);
            float[] from = screen.toDrag(0);
            at[0] = from[0];
            at[1] = from[1];
            String was = screen.design().toString();
            boolean took = screen.mouseClicked(at[0], at[1], 0);
            boolean pulled = screen.mouseDragged(at[0] - 5.0, at[1] - 6.0, 0, -5.0, -6.0);
            said("drags a speaker: " + took + ", " + pulled + ", changed " + !was.equals(screen.design().toString()));
            DevShowcase.hover(mc, at[0] - 5.0, at[1] - 6.0);
        });
        snap(t + 8, "drag_speaker");
        at(t + 9, mc -> {
            screen(mc).mouseReleased(at[0] - 5.0, at[1] - 6.0, 0);
            screen(mc).show(BoxPreset.DAILY_THUNDER.design, 0, BoxScreen.Tab.TRUNK);
            screen(mc).trunkOf(CarType.CRUISER_FRAME, "rear_wagon");
        });
        at(t + 13, mc -> {
            BoxScreen screen = screen(mc);
            float[] from = screen.toPull();
            String was = screen.design().high() + "x" + screen.design().back();
            boolean took = screen.mouseClicked(from[0], from[1], 0);
            boolean pulled = screen.mouseDragged(from[0] + 8.0, from[1] - 10.0, 0, 8.0, -10.0);
            said("pulls its corner: " + took + ", " + pulled + ", from " + was + " to " + screen.design().high() + "x" + screen.design().back());
            DevShowcase.hover(mc, from[0] + 8.0, from[1] - 10.0);
            at[0] = from[0] + 8.0;
            at[1] = from[1] - 10.0;
        });
        snap(t + 17, "drag_corner");
        at(t + 18, mc -> {
            screen(mc).mouseReleased(at[0], at[1], 0);
            screen(mc).press();
            said("fitted: " + screen(mc).design().across() + "x" + screen(mc).design().high() + "x" + screen(mc).design().back());
        });
        snap(t + 24, "fitted");
        at(t + 25, mc -> {
            screen(mc).show(BoxPreset.EVERYDAY.design, 0, BoxScreen.Tab.TRUNK);
            screen(mc).trunkOf(CarType.ROADSTER_FRAME, "rear_boat");
            screen(mc).press();
        });
        snap(t + 31, "fitted_small");
        t += 8;
        at(t + 25, mc -> screen(mc).show(BoxPreset.DAILY_THUNDER.design, 2, BoxScreen.Tab.SOUND));
        at(t + 29, mc -> {
            BoxScreen screen = screen(mc);
            double was = screen.design().tuning().tuned;
            float[] from = screen.toTune((float) was);
            float[] to = screen.toTune(30.0F);
            boolean took = screen.mouseClicked(from[0], from[1], 0);
            boolean pulled = screen.mouseDragged(to[0], to[1], 0, to[0] - from[0], 0.0);
            said("pulls the tuning: " + took + ", " + pulled + ", from " + was + " to " + screen.design().tuning().tuned);
            DevShowcase.hover(mc, to[0], to[1]);
            at[0] = to[0];
            at[1] = to[1];
        });
        snap(t + 33, "drag_tuning");
        at(t + 34, mc -> {
            screen(mc).mouseReleased(at[0], at[1], 0);
            DevShowcase.hover(mc, 1.0, 1.0);
        });
        String[] keys = {"undo", "copy", "undo", "paste"};
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            at(t + 36 + i * 3, mc -> {
                BoxScreen screen = screen(mc);
                String name = net.minecraft.network.chat.Component.translatable("gui.reikocars.speaker." + key).getString();
                var button = screen.children().stream().filter(each -> each instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible && widget.active && widget.getMessage().getString().equals(name))
                        .map(each -> (net.minecraft.client.gui.components.AbstractWidget) each).findFirst().orElse(null);
                said(key + ": " + (button != null && screen.mouseClicked(button.getX() + 4.0, button.getY() + 4.0, 0)) + ", now " + screen.design());
                screen.mouseReleased(1.0, 1.0, 0);
            });
        }
        at(t + 50, mc -> mc.player.closeContainer());
        return t + 54;
    }

    // ---- building one ----

    /** All of it with {@code fast} hands, faster than the bench would ever believe; or as fast as it goes, to see it come out. */
    private static int make(int t, BoxDesign design, String what, boolean fast) {
        open(t);
        at(t + 12, mc -> {
            screen(mc).show(design, 0, BoxScreen.Tab.BOX);
            screen(mc).start();
        });
        boolean[] taken = new boolean[8];
        int most = fast ? 240 : 1200;
        for (int i = 14; i < most; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof BoxScreen screen) || screen.work() == null || taken[7]) {
                    return;
                }
                BoxWork work = screen.work();
                if (work.isOver()) {
                    taken[7] = true;
                    said(what + ": " + work.score() + " " + work.verdict() + " after " + work.steps());
                    return;
                }
                for (int k = 0; k < 7 && fast; k++) {
                    work.step(work.steady(0.0F));
                }
                int hand = work.steady(0.0F);
                screen.hand((hand >> 20 & 1) != 0, (hand >> 21 & 1) != 0, (hand & 1023) / 1023.0F * BoxWork.ASPECT, (hand >> 10 & 1023) / 1023.0F);
                int which = switch (work.stage()) {
                    case SAW -> work.sawn() > 0.55F ? 0 : -1;
                    case GLUE -> work.bead(BoxWork.BEADS / 2) > 0.5F ? 1 : -1;
                    case SCREWS -> work.driving() > 2 && work.down(work.driving()) > 0.4F ? 2 : -1;
                    case TUNE -> work.note() > 0.9F ? 3 : -1;
                    case LEAKS -> work.isStopped(0) ? 4 : -1;
                    default -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "box_make_" + what + "_" + (which + 1) + low(work.stage()));
                }
            });
        }
        snap(t + most + 4, "make_" + what + "_9done");
        at(t + most + 5, mc -> mc.player.closeContainer());
        return t + most + 8;
    }

    // ---- what there is to start from ----

    private static int wall(int t) {
        BoxPreset[] all = BoxPreset.values();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int k = 0; k < all.length; k++) {
                    BlockPos back = new BlockPos(40 + k % 5, -57 - k / 5, 60);
                    level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    var shown = new net.minecraft.world.entity.Display.ItemDisplay(net.minecraft.world.entity.EntityType.ITEM_DISPLAY, level);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    tag.putString("item_display", "gui");
                    shown.load(tag);
                    shown.getSlot(0).set(CustomPartItem.stack(fitted(all[k].design)));
                    shown.moveTo(back.getX() + 0.5, back.getY() + 0.5, 61.6, 180.0F, 0.0F); // (they show their backs otherwise)
                    level.addFreshEntity(shown);
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(40);
            aim(mc, 42.5, -57.0, 61.0, 0.0, 0.0, 4.2);
        });
        snap(t + 20, "wall");
        at(t + 21, mc -> {
            mc.options.fov().set(70);
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < 9; i++) {
                    player.getInventory().setItem(i, CustomPartItem.stack(fitted(all[i].design)));
                }
                player.getInventory().setItem(9, CustomPartItem.stack(fitted(all[9].design)));
                player.getInventory().setItem(10, new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.SPEAKER_BENCH.get()));
            });
            aim(mc, 20.0, -59.0, 61.0, 0.0, 0.0, 4.4);
        });
        at(t + 26, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 28, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 26.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 51.0));
        snap(t + 34, "carried");
        at(t + 35, mc -> mc.player.closeContainer());
        snap(t + 42, "in_hand");
        at(t + 43, mc -> server(mc, player -> player.getInventory().clearContent()));
        return t + 44;
    }

    /** What the Car Manual says about them. */
    private static int guide(int t) {
        for (int page = 0; page < 14; page += 2) {
            int from = page;
            at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/own_speaker_box"), from));
            snap(t + 6, "guide_" + page / 2);
            t += 8;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }

    // ---- in cars ----

    private static void put(Minecraft mc, long time, List<Examples.Wild> all, double apart) {
        mc.options.hideGui = true;
        server(mc, player -> {
            player.serverLevel().setDayTime(time);
            CARS.forEach(CustomCar::discard);
            CARS.clear();
            for (int i = 0; i < all.size(); i++) {
                CustomCar car = custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 80.0 + i * apart, 0.0, 180.0F);
                car.setColor(all.get(i).color());
                CARS.add(car);
            }
        });
    }

    /** The four finished ones, from behind, showing off. */
    private static int cars(int t, long time) {
        List<Examples.Wild> all = Examples.loud();
        String when = time > 13000 ? "night_" : "car_";
        at(t, mc -> {
            put(mc, time, all, 8.0);
            aim(mc, 92.0, -59.0, 0.0, -3.0, 4.0, 17.0);
        });
        at(t + 20, mc -> server(mc, player -> CARS.forEach(car -> {
            car.setRadioState(CarRadio.pack(true, 0, 10, 10));
            said("shows off: " + car.setShowing(player, true) + ", " + car.stats().sound.decibels() + " dB");
        })));
        snap(t + 60, when + "all");
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 80.0 + i * 8.0;
            double back = each.type().length / 2.0;
            int now = t + 62 + i * 24;
            at(now, mc -> aim(mc, x, -59.2, back - 0.8, -1.6, 1.0, 3.4));
            snap(now + 11, when + each.id());
            at(now + 12, mc -> aim(mc, x, -59.2, back - 0.9, 0.5, 0.5, 1.9));
            snap(now + 23, when + each.id() + "_close");
        }
        return t + 64 + all.size() * 24;
    }

    /** One in a hand, and where it'd go in the bed of a pickup. */
    private static int ghost(int t) {
        var build = DevShowcaseMoving.with(CarType.PICKUP_FRAME, "rear_bed", "amp_mono", "speaker_component");
        at(t, mc -> {
            put(mc, 4200, List.of(new Examples.Wild("ghost", CarType.PICKUP_FRAME, 0x3F6E9A, build, com.reiko.cars.wiring.Wiring.NONE)), 6.0);
            mc.options.hideGui = false;
            server(mc, player -> player.getInventory().setItem(player.getInventory().selected, CustomPartItem.stack(fitted(BoxPreset.DAILY_THUNDER.design))));
            aim(mc, 80.0, -58.6, CarType.PICKUP_FRAME.length / 2.0 - 1.4, -0.8, 1.6, 1.6);
        });
        snap(t + 50, "ghost");
        at(t + 52, mc -> mc.options.hideGui = true);
        return t + 54;
    }

    /** One that just fits in the back of a few different ones, with its lid up. */
    private static int trunks(int t) {
        CarType[] types = {CarType.MIDSIZE_FRAME, CarType.COMPACT_FRAME, CarType.SPORT_FRAME, CarType.MIDSIZE_FRAME, CarType.PICKUP_FRAME, CarType.ROADSTER_FRAME};
        String[] rears = {"rear_notchback", "rear_round", "rear_fastback", "rear_wagon", "rear_bed", "rear_boat"};
        BoxPreset[] like = {BoxPreset.EVERYDAY, BoxPreset.TIGHT_FIT, BoxPreset.TIGHT_FIT, BoxPreset.DAILY_THUNDER, BoxPreset.WALL_OF_TENS, BoxPreset.EVERYDAY};
        List<Examples.Wild> all = new ArrayList<>();
        for (int i = 0; i < types.length; i++) {
            var build = DevShowcaseMoving.with(types[i], rears[i], "amp_mono", "speaker_component");
            var frame = com.reiko.cars.custom.FrameKind.of(types[i]);
            BoxDesign most = com.reiko.cars.custom.Trunk.biggest(frame, build, like[i].design);
            BoxDesign in = com.reiko.cars.custom.Trunk.takes(frame, build, like[i].design) ? like[i].design : most == null ? null : most.arranged();
            said(types[i] + " " + rears[i] + ": " + (in == null ? "none" : in.across() + "x" + in.high() + "x" + in.back() + " " + in.wrong()));
            all.add(new Examples.Wild(types[i].id() + "_" + rears[i], types[i], 0x3F6E9A, in == null ? build : build.with(PartSlot.SUBWOOFER, fitted(in)), com.reiko.cars.wiring.Wiring.NONE));
        }
        at(t, mc -> {
            put(mc, 4200, all, 6.0);
            aim(mc, 95.0, -59.0, 0.0, 0.0, 5.0, 20.0);
        });
        at(t + 20, mc -> server(mc, player -> CARS.forEach(car -> {
            car.setRadioState(CarRadio.pack(true, 1, 10, 10));
            car.setShowing(player, true);
        })));
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 80.0 + i * 6.0;
            int now = t + 60 + i * 12;
            at(now, mc -> aim(mc, x, -59.3, each.type().length / 2.0 - 0.8, -0.8, 1.2, 2.6));
            snap(now + 11, "trunk_" + each.id());
        }
        return t + 62 + all.size() * 12;
    }
}
