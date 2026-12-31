package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.KitPreset;
import com.reiko.cars.bodykit.KitThing;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.bodykit.KitScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.registry.ModBlocks;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: grilles, bumpers and spoilers made by hand: {@code ./gradlew runClient -Pshowcase=bodykit:bench}, or screen, make, wall, slots, cars. */
final class KitShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private KitShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.BODY_KIT_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screen", "make", "wall", "slots", "cars", "hero") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screen" -> screen(t);
                case "make" -> make(t);
                case "wall" -> wall(t);
                case "slots" -> slots(t);
                case "hero" -> hero(t);
                default -> cars(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "bodykit_" + name));
    }

    static Fitted made(KitPreset preset, int color) {
        return Fitted.tight(CustomParts.get(preset.what.part).with(preset.design)).withColor(color);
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

    private static void on(int time, Consumer<KitScreen> what) {
        at(time, mc -> {
            if (mc.screen instanceof KitScreen screen) {
                what.accept(screen);
            }
        });
    }

    private static int first(KitDesign design, KitThing.Kind kind) {
        for (int i = 0; i < design.things.size(); i++) {
            if (design.things.get(i).kind() == kind) {
                return i;
            }
        }
        return -1;
    }

    private static int page(int t, String name, KitPreset preset, KitScreen.Tab tab, int pick) {
        on(t, screen -> {
            screen.take(preset.design);
            screen.show(tab);
            screen.pick(pick);
        });
        snap(t + 5, "screen_" + name);
        return t + 6;
    }

    /** Every page of it, for each of the four. */
    private static int screen(int t) {
        open(t);
        t += 12;
        t = page(t, "1grille_shape", KitPreset.KIDNEYS, KitScreen.Tab.SHAPE, -1);
        t = page(t, "1grille_bars", KitPreset.SHARK_BITE, KitScreen.Tab.BARS, -1);
        t = page(t, "1grille_look", KitPreset.SUNRISE, KitScreen.Tab.LOOK, -1);
        t = page(t, "1grille_car", KitPreset.BRIGHTWORK, KitScreen.Tab.CAR, -1);
        t = page(t, "2front_shape", KitPreset.TRACK_NOSE, KitScreen.Tab.SHAPE, -1);
        t = page(t, "2front_above", KitPreset.BIG_CHROME, KitScreen.Tab.ABOVE, -1);
        t = page(t, "2front_parts", KitPreset.TRAIL_BOSS, KitScreen.Tab.PARTS, -1);
        t = page(t, "2front_hole", KitPreset.STREET, KitScreen.Tab.PARTS, first(KitPreset.STREET.design, KitThing.Kind.HOLE));
        t = page(t, "2front_car", KitPreset.TRACK_NOSE, KitScreen.Tab.CAR, -1);
        t = page(t, "3rear_shape", KitPreset.TUBE_TAIL, KitScreen.Tab.SHAPE, -1);
        t = page(t, "3rear_fins", KitPreset.DIFFUSER, KitScreen.Tab.PARTS, first(KitPreset.DIFFUSER.design, KitThing.Kind.FINS));
        t = page(t, "3rear_car", KitPreset.DIFFUSER, KitScreen.Tab.CAR, -1);
        t = page(t, "4wing_shape", KitPreset.STREET_WING, KitScreen.Tab.SHAPE, -1);
        t = page(t, "4wing_above", KitPreset.TIME_ATTACK, KitScreen.Tab.ABOVE, -1);
        t = page(t, "4wing_ends", KitPreset.TIME_ATTACK, KitScreen.Tab.ENDS, -1);
        t = page(t, "4wing_parts", KitPreset.ROCKET, KitScreen.Tab.PARTS, 0);
        t = page(t, "4wing_car", KitPreset.BIPLANE, KitScreen.Tab.CAR, -1);
        at(t, mc -> mc.player.closeContainer());
        return t + 3;
    }

    /** Cut round the line with a hand that's steady but for one slip, then riveted, with one held too long. */
    private static int make(int t) {
        open(t);
        on(t + 12, screen -> {
            screen.take(KitPreset.BIG_CHROME.design);
            screen.start();
        });
        boolean[] taken = new boolean[3];
        long[] since = new long[1];
        for (int i = 14; i < 720; i++) {
            int step = i;
            on(t + i, screen -> {
                if (screen.tracing() == null || screen.rivets().isOver()) {
                    return;
                }
                if (!screen.tracing().isOver()) {
                    float[] to = screen.tracing().target(0.0F);
                    int done = screen.tracing().done();
                    float off = done > 60 && done < 74 ? 0.05F : 0.006F * (float) Math.sin(step * 0.4);
                    screen.hand(to[0] + off, to[1] - off * 0.6F, step > 22);
                    if (done == 110 && !taken[0]) {
                        taken[0] = true;
                        shot(Minecraft.getInstance(), "bodykit_make_1cut");
                    }
                    return;
                }
                float[] at = screen.rivets().spot(screen.rivets().done());
                long now = net.minecraft.Util.getMillis();
                int which = screen.rivets().done();
                if (since[0] == 0L) {
                    screen.hand(at[0], at[1], step % 4 == 0);
                    since[0] = step % 4 == 0 ? now : 0L;
                } else if (which == 3 && !taken[1] && now - since[0] > screen.rivets().time(which) / 2) {
                    taken[1] = true;
                    shot(Minecraft.getInstance(), "bodykit_make_2rivet");
                } else if (now - since[0] > screen.rivets().time(which) + (which == 1 ? 240 : -30)) {
                    screen.hand(at[0], at[1], false);
                    since[0] = 0L;
                }
            });
        }
        snap(t + 724, "make_3done");
        at(t + 725, mc -> mc.player.closeContainer());
        return t + 728;
    }

    /** All there are to start from, on a wall. */
    private static int wall(int t) {
        KitPreset[] all = KitPreset.values();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int i = 0; i < 32; i++) {
                    BlockPos back = new BlockPos(40 + i % 8, -57 - i / 8, 60);
                    level.setBlock(back, net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    if (i < all.length) {
                        var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, back.south(), Direction.SOUTH);
                        frame.setItem(CustomPartItem.stack(made(all[i], 0xB8322A)), false);
                        frame.setInvisible(true);
                        level.addFreshEntity(frame);
                    }
                }
            });
        });
        at(t + 4, mc -> aim(mc, 44.0, -58.0, 61.0, 0.0, 0.0, 2.4));
        snap(t + 20, "wall");
        return t + 22;
    }

    /** In the inventory, and in the hand. */
    private static int slots(int t) {
        KitPreset[] all = KitPreset.values();
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < all.length; i++) {
                    player.getInventory().setItem(i, CustomPartItem.stack(made(all[i], 0xB8322A)));
                }
                player.getInventory().setItem(33, new net.minecraft.world.item.ItemStack(ModBlocks.BODY_KIT_BENCH.get()));
            });
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 3.0);
        });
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

    // ---- on cars ----

    private record Look(CarType type, int color, KitPreset... kit) {
        Build build() {
            Build build = Examples.of(type);
            for (KitPreset each : kit) {
                build = build.with(each.what.slot, made(each, color));
            }
            return build;
        }
    }

    private static final List<Look> LOOKS = List.of(
            new Look(CarType.MIDSIZE_FRAME, 0x2C5AA8, KitPreset.BRIGHTWORK, KitPreset.BIG_CHROME, KitPreset.BRIGHT_TAIL, KitPreset.LITTLE_LIP),
            new Look(CarType.SPORT_FRAME, 0xC2281F, KitPreset.SHARK_BITE, KitPreset.TRACK_NOSE, KitPreset.DIFFUSER, KitPreset.TIME_ATTACK),
            new Look(CarType.HAULER_FRAME, 0x4C6B38, KitPreset.BILLET, KitPreset.TRAIL_BOSS, KitPreset.WORK_STEP, KitPreset.DUCKTAIL));

    /** A few cars from in front and from behind. */
    private static int cars(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < LOOKS.size(); i++) {
                    Look look = LOOKS.get(i);
                    custom(player.serverLevel(), look.type, look.build(), 60.0 + i * 5.0, 80.0, 0.0F).setColor(look.color);
                    custom(player.serverLevel(), look.type, look.build(), 60.0 + i * 5.0, 100.0, 180.0F).setColor(look.color);
                }
            });
        });
        for (int i = 0; i < LOOKS.size(); i++) {
            int which = i;
            String name = LOOKS.get(i).type.id().toLowerCase(Locale.ROOT);
            at(t + 4 + i * 30, mc -> aim(mc, 60.0 + which * 5.0, -59.3, 81.8, 0.62, 0.2, 2.5));
            snap(t + 18 + i * 30, "car_" + name + "_1front");
            at(t + 19 + i * 30, mc -> aim(mc, 60.0 + which * 5.0, -59.2, 101.8, 0.62, 0.26, 2.5));
            snap(t + 33 + i * 30, "car_" + name + "_2rear");
        }
        return t + 6 + LOOKS.size() * 30 + 6;
    }

    /** The three finished ones, from in front and from behind. */
    private static int hero(int t) {
        List<Examples.Wild> all = Examples.kitted();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    for (int back = 0; back < 2; back++) {
                        custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 100.0 + i * 3.6, 80.0 + back * 30.0, back == 0 ? 28.0F : 208.0F).setColor(all.get(i).color());
                    }
                }
            });
        });
        at(t + 4, mc -> aim(mc, 103.6, -59.1, 80.6, 0.4, 0.9, 4.4));
        snap(t + 30, "hero_1front");
        at(t + 31, mc -> aim(mc, 103.6, -58.9, 110.6, 0.4, 1.2, 4.4));
        snap(t + 50, "hero_2rear");
        t += 51;
        for (int i = 0; i < all.size(); i++) {
            double x = 100.0 + i * 3.6;
            String id = all.get(i).id();
            at(t, mc -> aim(mc, x - 0.35, -59.25, 81.0, 0.15, 0.7, 2.9));
            snap(t + 9, "hero_" + id + "_1front");
            at(t + 10, mc -> aim(mc, x + 0.35, -59.15, 111.0, -0.15, 0.9, 2.9));
            snap(t + 19, "hero_" + id + "_2rear");
            t += 20;
        }
        return t + 1;
    }
}
