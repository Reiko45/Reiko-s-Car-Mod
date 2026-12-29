package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.badge.Stamps;
import com.reiko.cars.client.wrap.WrapScreen;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wrap.Motif;
import com.reiko.cars.wrap.Pattern;
import com.reiko.cars.wrap.Sketch;
import com.reiko.cars.wrap.View;
import com.reiko.cars.wrap.Wrap;
import com.reiko.cars.wrap.WrapItem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Wraps players have drawn, on cars, and the screen they're drawn on: ./gradlew runClient -Pshowcase=wraps (or wraps:screen, custom, hulls, ready, bikes, hands, worn, hero). */
final class DevShowcaseWraps {
    private static final List<CarEntity> CARS = new ArrayList<>();
    private static List<Wrap> designs = List.of();

    private DevShowcaseWraps() {
    }

    /** Stamps letters or an emblem (by its name) with its middle at (x, y) of {@code view}. */
    private static void stamp(Stamps stamps, Sketch sketch, String what, View view, int x, int y, int size, int color) {
        int emblem = List.of(Stamp.EMBLEMS).indexOf(what);
        Stamp stamp = emblem >= 0 ? stamps.emblems.get(emblem) : Motif.word(what.chars().mapToObj(c -> stamps.letter((char) c)).toList());
        float by = emblem >= 0 ? (float) size / Math.max(stamp.width(), stamp.height()) : size / 8.0F;
        Motif motif = Motif.of(Motif.sized(stamp, by), color, 0);
        sketch.stamp(motif, view, x - motif.width() / 2, y - motif.height() / 2, emblem < 0);
    }

    private static Wrap design(String name, PaintFinish finish, java.util.function.Consumer<Sketch> draw) {
        Sketch sketch = new Sketch(Wrap.BLANK);
        draw.accept(sketch);
        sketch.setFinish(finish);
        return sketch.wrap(name, "Reiko45");
    }

    /** What's drawn here, for another showcase. */
    static List<Wrap> drawn() {
        designs();
        return designs;
    }

    private static void designs() {
        Stamps stamps = Stamps.read();
        designs = List.of(design("Wildfire", PaintFinish.GLOSS, sketch -> {
            sketch.pattern(Pattern.SOLID, null, 16, 16);
            sketch.pattern(Pattern.FLAMES, null, 15, 5);
            stamp(stamps, sketch, "77", View.LEFT, 84, 34, 24, 1);
            stamp(stamps, sketch, "77", View.TOP, 72, 32, 24, 1);
        }), design("Reiko Racing", PaintFinish.STANDARD, sketch -> {
            sketch.pattern(Pattern.SOLID, null, 1, 1);
            sketch.pattern(Pattern.SLASHES, null, 12, 4);
            stamp(stamps, sketch, "REIKO", View.LEFT, 64, 32, 16, 15);
            stamp(stamps, sketch, "star", View.TOP, 22, 32, 26, 15);
        }), design("Deep Woods", PaintFinish.MATTE, sketch -> {
            sketch.pattern(Pattern.SOLID, null, 14, 14);
            sketch.pattern(Pattern.CAMO, null, 13, 31);
        }), design("Tiger", PaintFinish.STANDARD, sketch -> {
            sketch.pattern(Pattern.SOLID, null, 2, 2);
            sketch.pattern(Pattern.TIGER, null, 16, 1);
        }), design("Galaxy", PaintFinish.METALLIC, sketch -> {
            sketch.pattern(Pattern.SOLID, null, 11, 11);
            sketch.pattern(Pattern.FADE_BACK, null, 26, 11);
            sketch.pattern(Pattern.STARS, null, 1, 29);
        }), design("Chrome Checkers", PaintFinish.CHROME, sketch -> sketch.pattern(Pattern.CHECKERS, null, 1, 16)),
                design("Only a Star", PaintFinish.GLOSS, sketch -> stamp(stamps, sketch, "star", View.LEFT, 44, 36, 30, 5)),
                design("Sides", PaintFinish.STANDARD, sketch -> { // which side's which, and which way up
                    sketch.bothSides = false;
                    int[] colors = {15, 14, 12, 5, 11};
                    for (View view : View.ALL) {
                        sketch.box(view, 0, 0, view.width - 1, view.height - 1, true, 1, colors[view.ordinal()]);
                        for (int i = 8; i < view.width; i += 8) {
                            sketch.line(view, i, 0, i, 63, 1, 16);
                        }
                        for (int i = 8; i < 64; i += 8) {
                            sketch.line(view, 0, i, view.width - 1, i, 1, 16);
                        }
                        stamp(stamps, sketch, view.name(), view, view.width / 2, 32, 16, 1);
                    }
                }));
        for (Wrap wrap : designs) {
            com.reiko.cars.ReikoCars.LOGGER.info("The code of {} is {} letters: {}", wrap.name, wrap.code().length(), wrap.code().substring(0, 40));
        }
    }

    private static void ground(Minecraft minecraft, java.util.function.Consumer<ServerLevel> cars) {
        minecraft.options.hideGui = true;
        minecraft.options.setCameraType(CameraType.FIRST_PERSON);
        server(minecraft, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(4000);
            player.getInventory().clearContent();
            CARS.forEach(CarEntity::discard);
            CARS.clear();
            for (int x = -50; x <= 50; x++) {
                for (int z = -8; z <= 30; z++) {
                    level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                }
            }
            cars.accept(level);
        });
    }

    /** A car with {@code wrap} on it, clean. */
    private static CarEntity put(ServerLevel level, CarType type, double x, double z, float yaw, Wrap wrap) {
        CarEntity car = type.isCustom() ? custom(level, type, Examples.of(type), x, z, yaw) : DevShowcase.spawned(level, type, x, z, yaw, 1.0);
        car.setWrap(wrap);
        CARS.add(car);
        return car;
    }

    private static WrapScreen screen(Minecraft minecraft) {
        return (WrapScreen) minecraft.screen;
    }

    private static void drag(Minecraft minecraft, double[] from, double[] to, int button) {
        minecraft.screen.mouseClicked(from[0], from[1], button);
        minecraft.screen.mouseDragged(to[0], to[1], button, to[0] - from[0], to[1] - from[1]);
        minecraft.screen.mouseReleased(to[0], to[1], button);
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(6) : "";
        int t = 20;
        at(t, mc -> designs());
        if (only.isEmpty() || only.contains("screen")) {
            at(t, mc -> {
                ground(mc, level -> put(level, CarType.MIDSIZE_FRAME, 0.0, 3.0, 90.0F, Wrap.BLANK));
                server(mc, player -> {
                    CARS.get(0).setOwner(player);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRAP.get(), 4));
                });
                aim(mc, 0.0, -59.3, 3.0, 0.0, 1.0, -4.0);
            });
            at(t + 20, mc -> mc.options.hideGui = false);
            at(t + 21, mc -> WrapItem.hands.design(null, InteractionHand.MAIN_HAND));
            at(t + 27, mc -> shot(mc, "wraps_01_blank"));
            at(t + 28, mc -> screen(mc).show(null, CarType.MIDSIZE_FRAME, View.LEFT, 0.0F));
            at(t + 31, mc -> {
                drag(mc, screen(mc).spot(View.LEFT, 20, 30), screen(mc).spot(View.LEFT, 100, 40), 0);
                drag(mc, screen(mc).spot(View.LEFT, 20, 40), screen(mc).spot(View.LEFT, 100, 50), 1);
            });
            at(t + 34, mc -> shot(mc, "wraps_02_line"));
            at(t + 35, mc -> screen(mc).show(designs.get(0), CarType.MIDSIZE_FRAME, View.LEFT, 0.0F));
            at(t + 38, mc -> shot(mc, "wraps_03_flames_left"));
            at(t + 39, mc -> screen(mc).show(designs.get(7), CarType.SEDAN, null, -128.0F));
            at(t + 44, mc -> shot(mc, "wraps_04_sides_a"));
            at(t + 45, mc -> screen(mc).show(null, CarType.SEDAN, null, 52.0F));
            at(t + 48, mc -> shot(mc, "wraps_04_sides_b"));
            for (View view : View.ALL) {
                int n = view.ordinal();
                at(t + 49 + n * 4, mc -> screen(mc).show(null, CarType.SEDAN, view, 0.0F));
                at(t + 52 + n * 4, mc -> shot(mc, "wraps_05_sedan_" + view.name().toLowerCase(java.util.Locale.ROOT)));
            }
            at(t + 70, mc -> screen(mc).show(designs.get(1), CarType.CITY_BUS, null, -128.0F));
            at(t + 74, mc -> shot(mc, "wraps_06_bus"));
            at(t + 75, mc -> screen(mc).show(designs.get(3), CarType.SUPERBIKE_FRAME, null, -128.0F));
            at(t + 80, mc -> shot(mc, "wraps_07_bike"));
            at(t + 81, mc -> screen(mc).show(designs.get(4), CarType.MIDSIZE_FRAME, null, -128.0F));
            at(t + 84, mc -> mc.screen.onClose());
            at(t + 92, mc -> shot(mc, "wraps_08_in_hand"));
            t += 96;
        }
        if (only.isEmpty() || only.contains("custom")) {
            CarType[] types = {CarType.SPORT_FRAME, CarType.HOT_ROD_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.LIMO_FRAME, CarType.OFF_ROAD_FRAME,
                    CarType.MICRO_FRAME, CarType.COMPACT_FRAME, CarType.VAN_FRAME, CarType.HAULER_FRAME, CarType.ROADSTER_FRAME, CarType.BUGGY_FRAME, CarType.TRIKE_FRAME, CarType.MONSTER_FRAME};
            t = row(t, types, "wraps_10_", only.contains("sides"));
        }
        if (only.isEmpty() || only.contains("rigs")) {
            t = row(t, BIG, "wraps_10_", only.contains("sides"));
            at(t, mc -> {
                ground(mc, level -> put(level, CarType.LONG_NOSE_FRAME, 0.0, 3.0, 90.0F, Wrap.BLANK));
                server(mc, player -> {
                    CARS.get(0).setOwner(player);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRAP.get(), 4));
                });
                aim(mc, 0.0, -59.3, 3.0, 0.0, 1.0, -4.0);
            });
            at(t + 10, mc -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
            for (int i = 0; i < BIG.length; i++) {
                int n = i;
                at(t + 12 + i * 8, mc -> screen(mc).show(designs.get(n + 1), BIG[n], null, 148.0F));
                at(t + 18 + i * 8, mc -> shot(mc, "wraps_11_screen_" + BIG[n].id()));
            }
            at(t + 14 + BIG.length * 8, mc -> mc.screen.onClose());
            t += 18 + BIG.length * 8;
        }
        if (only.isEmpty() || only.contains("hulls")) { // cars that float
            at(t, mc -> ground(mc, level -> {
                CarType[] types = {CarType.COMPACT_FRAME, CarType.OFF_ROAD_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME};
                String[] hulls = {"hull_boat", "hull_pontoons", "hull_collar", "hull_drums"};
                for (int i = 0; i < types.length; i++) {
                    com.reiko.cars.custom.CustomPart hull = com.reiko.cars.custom.CustomParts.get(hulls[i]);
                    com.reiko.cars.custom.Build build = Examples.of(types[i]).with(com.reiko.cars.custom.PartSlot.HULL, com.reiko.cars.custom.Fitted.tight(hull).withColor(0xE8E4DA));
                    CarEntity car = custom(level, types[i], build, -5.4 + i * 3.6, 3.0, 145.0F);
                    car.setWrap(designs.get(i == 3 ? 7 : i));
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> aim(mc, 0.0, -59.6, 2.5, 0.0, 2.4, -6.0));
            at(t + 40, mc -> shot(mc, "wraps_15_hulls"));
            t += 50;
        }
        if (only.isEmpty() || only.contains("ready")) {
            t = row(t, Arrays.stream(CarType.PRESETS).filter(WrapItem::takes).filter(type -> !type.isBike()).toArray(CarType[]::new), "wraps_20_", only.contains("sides"));
        }
        if (only.isEmpty() || only.contains("bikes")) {
            t = row(t, Arrays.stream(CarType.values()).filter(CarType::isBike).toArray(CarType[]::new), "wraps_30_", only.contains("sides"));
        }
        if (only.isEmpty() || only.contains("worn")) { // dirt, snow, dents, a livery and badges over one
            at(t, mc -> ground(mc, level -> {
                for (int i = 0; i < 6; i++) {
                    CarEntity car = put(level, i % 2 == 0 ? CarType.MIDSIZE_FRAME : CarType.SEDAN, 0.0, i * 4.0, 90.0F, designs.get(1));
                    if (i < 2) {
                        car.setDirt(1.0F);
                    } else if (i < 4) {
                        car.setSnow(1.0F);
                    } else {
                        car.setCondition(car.condition().withDamage(new com.reiko.cars.car.CarDamage(0.9F, 0.4F, 0.9F, 0.5F, 0.4F, 0, 0, com.reiko.cars.bodyshop.PanelWork.NONE)));
                    }
                }
            }));
            for (int i = 0; i < 6; i++) {
                int n = i;
                at(t + 20 + i * 12, mc -> aim(mc, 0.0, -59.5, n * 4.0, 1.6, 1.9, -3.2));
                at(t + 31 + i * 12, mc -> shot(mc, "wraps_40_worn_" + n));
            }
            t += 95;
        }
        if (only.isEmpty() || only.contains("open")) { // doors, a hood and a trunk, and a livery and a badge over it
            at(t, mc -> ground(mc, level -> {
                put(level, CarType.MIDSIZE_FRAME, -4.0, 2.0, 150.0F, designs.get(1));
                put(level, CarType.SEDAN, 3.0, 2.0, 150.0F, designs.get(0));
                CARS.get(0).setLivery(new com.reiko.cars.tuning.Livery(45, 0));
                CARS.get(1).setHoodUp(true);
            }));
            at(t + 4, mc -> server(mc, player -> {
                for (com.reiko.cars.custom.Leaf.Opens what : com.reiko.cars.custom.Leaf.Opens.values()) {
                    ((com.reiko.cars.custom.CustomCar) CARS.get(0)).openings().show(what, true);
                }
            }));
            at(t + 6, mc -> aim(mc, -0.6, -59.6, 1.6, 0.6, 2.4, -5.6));
            at(t + 40, mc -> shot(mc, "wraps_45_open"));
            t += 42;
        }
        if (only.isEmpty() || only.contains("brush")) { // drawing right on the car, all round it
            at(t, mc -> {
                ground(mc, level -> put(level, CarType.PICKUP_FRAME, 0.0, 3.0, 90.0F, Wrap.BLANK));
                server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, WrapItem.stack(designs.get(6))));
                aim(mc, 0.0, -59.3, 3.0, 0.0, 1.0, -4.0);
            });
            at(t + 20, mc -> WrapItem.hands.design(null, InteractionHand.MAIN_HAND));
            at(t + 26, mc -> {
                screen(mc).keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_BRACKET, 0, 0);
                double w = mc.screen.width;
                double h = mc.screen.height;
                drag(mc, new double[] {w * 0.44, h * 0.36}, new double[] {w * 0.37, h * 0.7}, 0);
                drag(mc, new double[] {w * 0.26, h * 0.58}, new double[] {w * 0.52, h * 0.62}, 1);
                mc.screen.mouseMoved(w * 0.3, h * 0.55);
            });
            at(t + 30, mc -> shot(mc, "wraps_46_brush"));
            at(t + 31, mc -> {
                mc.screen.mouseScrolled(mc.screen.width * 0.3, mc.screen.height * 0.6, 0.0, 8.0);
                drag(mc, new double[] {mc.screen.width * 0.15, mc.screen.height * 0.2}, new double[] {mc.screen.width * 0.18, mc.screen.height * 0.2}, 2);
            });
            at(t + 34, mc -> shot(mc, "wraps_47_closer"));
            at(t + 35, mc -> mc.screen.onClose());
            t += 38;
        }
        if (only.isEmpty() || only.contains("hands")) {
            at(t, mc -> {
                ground(mc, level -> CARS.add(custom(level, CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME), 0.0, 3.0, 90.0F)));
                server(mc, player -> {
                    CARS.get(0).setOwner(player);
                    player.setItemInHand(InteractionHand.MAIN_HAND, WrapItem.stack(designs.get(0)).copyWithCount(3));
                });
                aim(mc, 1.9, -59.6, 3.0, 0.4, 0.9, -3.6);
            });
            at(t + 1, mc -> {
                mc.options.hideGui = false;
                DevShowcase.showHand = true;
            });
            at(t + 22, mc -> shot(mc, "wraps_50_hands_before"));
            at(t + 23, mc -> press(mc, mc.options.keyUse, true));
            at(t + 24, mc -> press(mc, mc.options.keyUse, false));
            for (int i = 0; i < 4; i++) {
                int n = i;
                at(t + 32 + i * 9, mc -> shot(mc, "wraps_51_hands_rolling_" + n));
            }
            at(t + 72, mc -> mc.options.keyShift.setDown(true));
            at(t + 74, mc -> press(mc, mc.options.keyUse, true));
            at(t + 75, mc -> press(mc, mc.options.keyUse, false));
            at(t + 84, mc -> {
                mc.options.keyShift.setDown(false);
                shot(mc, "wraps_52_hands_off");
                DevShowcase.showHand = false;
                server(mc, player -> com.reiko.cars.ReikoCars.LOGGER.info("The car's wrap: {}. In hand: {}", CARS.get(0).wrap(), player.getInventory().items.stream()
                        .filter(stack -> !stack.isEmpty()).toList()));
            });
            t += 88;
        }
        if (only.isEmpty() || only.contains("hero")) { // for the Car Manual
            at(t, mc -> ground(mc, level -> {
                put(level, CarType.SPORT_FRAME, -3.4, 1.0, 150.0F, designs.get(0));
                put(level, CarType.MIDSIZE_FRAME, 0.0, 2.2, 150.0F, designs.get(1));
                put(level, CarType.PICKUP_TRUCK, 3.6, 2.6, 150.0F, designs.get(3));
            }));
            at(t + 1, mc -> aim(mc, 0.3, -59.75, 1.6, 0.4, 2.1, -5.6));
            at(t + 30, mc -> shot(mc, "wraps_60_hero"));
            at(t + 31, mc -> {
                server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRAP.get(), 4)));
                aim(mc, 0.0, -59.7, 2.0, 1.2, 12.0, -12.2);
            });
            at(t + 36, mc -> WrapItem.hands.design(null, InteractionHand.MAIN_HAND));
            at(t + 37, mc -> screen(mc).show(designs.get(0), CarType.SPORT_FRAME, null, -128.0F));
            at(t + 44, mc -> shot(mc, "wraps_61_designer"));
            at(t + 45, mc -> screen(mc).show(null, CarType.SPORT_FRAME, View.LEFT, 0.0F));
            at(t + 49, mc -> shot(mc, "wraps_62_designer_left"));
            at(t + 50, mc -> mc.screen.onClose());
            t += 52;
        }
        at(t, Minecraft::stop);
    }

    private static final CarType[] BIG = {CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME, CarType.CABOVER_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME};

    /** One car after another, each with its own design, seen from in front and from behind. */
    private static int row(int t, CarType[] types, String name, boolean sides) {
        at(t, mc -> ground(mc, level -> {
            for (int i = 0; i < types.length; i++) {
                put(level, types[i], (i % 8 - 3.5) * 11.0, i / 8 * 11.0, 90.0F, designs.get(sides ? 7 : i % 7));
            }
        }));
        for (int i = 0; i < types.length; i++) {
            CarType type = types[i];
            double x = (i % 8 - 3.5) * 11.0;
            double z = i / 8 * 11.0;
            double far = 0.45 + Math.max(type.length, type.height * 1.3) * 0.72;
            at(t + 22 + i * 14, mc -> aim(mc, x, -60.0 + type.height * 0.42, z, -far * 0.62, type.height * 0.35 + 0.5, -far));
            at(t + 28 + i * 14, mc -> shot(mc, name + type.id() + "_a"));
            at(t + 29 + i * 14, mc -> aim(mc, x, -60.0 + type.height * 0.42, z, far * 0.62, type.height * 0.35 + 0.5, far));
            at(t + 35 + i * 14, mc -> shot(mc, name + type.id() + "_b"));
        }
        return t + 24 + types.length * 14;
    }
}
