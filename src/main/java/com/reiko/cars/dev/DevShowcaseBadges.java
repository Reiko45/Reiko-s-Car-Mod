package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.BadgeItem;
import com.reiko.cars.badge.Badges;
import com.reiko.cars.badge.Canvas;
import com.reiko.cars.badge.Ink;
import com.reiko.cars.badge.Stamp;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.badge.BadgeScreen;
import com.reiko.cars.client.badge.Stamps;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Players' own badges on cars, and the screen they're drawn on: ./gradlew runClient -Pshowcase=badges (or badges:screen, custom, ready, hands, bikes, hero). */
final class DevShowcaseBadges {
    private static final List<CarEntity> CARS = new ArrayList<>();
    private static List<Badge> designs = List.of();

    private DevShowcaseBadges() {
    }

    private static Badge design(Stamps stamps, String name, String shape, char fill, char rim, String emblem, char ink, float scale) {
        Canvas canvas = new Canvas("");
        if (!shape.isEmpty()) {
            canvas.stamp(stamps.shapes.get(List.of(Stamp.SHAPES).indexOf(shape)), 0, 0, fill, rim);
        }
        if (emblem.startsWith("'")) {
            int wide = -1;
            for (char c : emblem.substring(1).toCharArray()) {
                wide += Math.round((stamps.letter(c).width() + 1) * scale);
            }
            int x = (Badge.SIZE - wide) / 2;
            for (char c : emblem.substring(1).toCharArray()) {
                Stamp letter = stamps.letter(c).scaled(scale);
                canvas.stamp(letter, x, (Badge.SIZE - letter.height()) / 2, ink, ink);
                x += Math.round((stamps.letter(c).width() + 1) * scale);
            }
        } else {
            Stamp stamp = stamps.emblems.get(List.of(Stamp.EMBLEMS).indexOf(emblem)).scaled(scale);
            canvas.stamp(stamp, (Badge.SIZE - stamp.width()) / 2, (Badge.SIZE - stamp.height()) / 2, ink, ink);
        }
        return new Badge(name, canvas.art());
    }

    private static char dye(DyeColor color) {
        return Ink.of(color);
    }

    /** What's drawn here, for another showcase. */
    static List<Badge> drawn() {
        designs();
        return designs;
    }

    private static void designs() {
        Stamps stamps = Stamps.read();
        designs = List.of(design(stamps, "Nova", "circle", dye(DyeColor.BLUE), Ink.CHROME, "star", Ink.CHROME, 1.0F),
                design(stamps, "Viper Works", "shield", dye(DyeColor.BLACK), Ink.GOLD, "snake", dye(DyeColor.LIME), 1.0F),
                design(stamps, "Reiko", "oval", dye(DyeColor.RED), Ink.CHROME, "'RKO", dye(DyeColor.WHITE), 1.0F),
                design(stamps, "Thunder", "hexagon", dye(DyeColor.YELLOW), Ink.BLACK_CHROME, "bolt", dye(DyeColor.BLACK), 1.0F),
                design(stamps, "Stallion", "crest", dye(DyeColor.YELLOW), Ink.CHROME, "horse", dye(DyeColor.BLACK), 0.9F),
                design(stamps, "Glacier", "diamond", dye(DyeColor.LIGHT_BLUE), Ink.CHROME, "snow", dye(DyeColor.WHITE), 0.75F),
                design(stamps, "Kingsley", "wings", dye(DyeColor.PURPLE), Ink.CHROME, "crown", Ink.GOLD, 0.6F),
                design(stamps, "Longhorn", "", Badge.CLEAR, Badge.CLEAR, "bull", Ink.CHROME, 1.5F));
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
            for (int x = -40; x <= 40; x++) {
                for (int z = -8; z <= 8; z++) {
                    level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                }
            }
            cars.accept(level);
        });
    }

    /** Clicks on the designer: on the badge's pixel (x, y). */
    private static void draw(Minecraft minecraft, int x, int y, int button) {
        double[] at = grid(minecraft, x, y);
        minecraft.screen.mouseClicked(at[0], at[1], button);
        minecraft.screen.mouseReleased(at[0], at[1], button);
    }

    private static double[] grid(Minecraft minecraft, double x, double y) {
        int cell = minecraft.screen.width >= 352 && minecraft.screen.height >= 240 ? 7 : 6;
        int left = (minecraft.screen.width - (26 + cell * 24 + 144)) / 2;
        int top = (minecraft.screen.height - (202 + (cell - 6) * 24)) / 2;
        return new double[] {left + 26 + (x + 0.5) * cell, top + 18 + (y + 0.5) * cell, left + 26 + cell * 24 + 6, top + 18};
    }

    /** Clicks something at (dx, dy) from the palette's corner; or from the tools', left of the badge, if dx is less than 0. */
    private static void pick(Minecraft minecraft, double dx, double dy, int button) {
        double[] at = grid(minecraft, 0, 0);
        double x = dx < 0 ? grid(minecraft, -0.5, 0)[0] - 12 : at[2] + dx;
        minecraft.screen.mouseClicked(x, at[3] + dy, button);
        minecraft.screen.mouseReleased(x, at[3] + dy, button);
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(7) : "";
        int t = 20;
        at(t, mc -> designs());
        if (only.isEmpty() || only.contains("screen")) {
            at(t, mc -> {
                ground(mc, level -> {
                });
                server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BADGE.get(), 4)));
            });
            at(t + 20, mc -> BadgeScreen.open(InteractionHand.MAIN_HAND));
            at(t + 25, mc -> shot(mc, "badges_01_blank"));
            at(t + 26, mc -> {
                pick(mc, 14 * 13 % 130 + 5, 13 + 5, 1); // red is color 2
                pick(mc, 2 + 16 * 2 + 7, 32 + 7, 0); // a shield
                pick(mc, 2 + 16 * 5 + 7, 32 + 16 * 1 + 7, 0); // a lightning bolt
                draw(mc, 12, 12, 0);
                pick(mc, -1, 16 * 7 + 5, 0); // draws on both halves
                pick(mc, -1, 5, 0); // the pen
                draw(mc, 5, 4, 0);
                draw(mc, 5, 14, 0);
                mc.screen.charTyped('Z', 0);
                double[] at = grid(mc, 6, 18);
                mc.screen.mouseMoved(at[0], at[1]);
            });
            at(t + 30, mc -> shot(mc, "badges_02_drawn"));
            at(t + 31, mc -> mc.screen.onClose());
            at(t + 40, mc -> {
                mc.options.hideGui = false;
                shot(mc, "badges_03_in_hand");
            });
            at(t + 42, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, BadgeItem.stack(designs.get(1)))));
            at(t + 52, mc -> BadgeScreen.open(InteractionHand.MAIN_HAND));
            at(t + 57, mc -> shot(mc, "badges_04_viper"));
            at(t + 58, mc -> mc.screen.onClose());
            t += 60;
        }
        if (only.isEmpty() || only.contains("custom")) {
            CarType[] types = {CarType.SPORT_FRAME, CarType.HOT_ROD_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.LIMO_FRAME, CarType.OFF_ROAD_FRAME,
                    CarType.CHOPPER_FRAME, CarType.MICRO_FRAME, CarType.COMPACT_FRAME, CarType.VAN_FRAME, CarType.HAULER_FRAME, CarType.ROADSTER_FRAME, CarType.BUGGY_FRAME, CarType.TRIKE_FRAME,
                    CarType.SUPERBIKE_FRAME};
            at(t, mc -> ground(mc, level -> {
                for (int i = 0; i < types.length; i++) {
                    CarEntity car = custom(level, types[i], Examples.of(types[i]), (i - (types.length - 1) / 2.0) * 5.0, 0.5, 180.0F);
                    car.setBadges(Badges.all(designs.get(i % designs.size())));
                    CARS.add(car);
                }
            }));
            for (int i = 0; i < types.length; i++) {
                double x = (i - (types.length - 1) / 2.0) * 5.0;
                boolean bike = types[i].isBike();
                int n = i;
                at(t + 20 + i * 24, mc -> aim(mc, x, bike ? -59.0 : -59.3, bike ? 0.3 : -1.6, bike ? -1.6 : -0.5, 0.5, bike ? -0.9 : -2.6));
                at(t + 31 + i * 24, mc -> shot(mc, "badges_05_nose_" + n));
                at(t + 32 + i * 24, mc -> aim(mc, x - 0.8, -59.6, -0.8, -1.9, 0.4, -1.2));
                at(t + 43 + i * 24, mc -> shot(mc, "badges_06_wheel_" + n));
            }
            t += 30 + types.length * 24;
            at(t, mc -> aim(mc, -12.5, -59.3, 2.2, 0.6, 0.6, 2.6));
            at(t + 12, mc -> shot(mc, "badges_07_back"));
            t += 14;
        }
        if (only.isEmpty() || only.contains("ready")) {
            List<CarType> types = java.util.Arrays.stream(CarType.values()).filter(type -> !type.isCustom() && !type.isMachine() && !type.isPaver()).toList();
            at(t, mc -> ground(mc, level -> {
                for (int i = 0; i < types.size(); i++) {
                    CarEntity car = DevShowcase.spawned(level, types.get(i), (i % 16 - 7.5) * 5.0, i < 16 ? 0.0 : 18.0, 180.0F, 1.0);
                    car.setBadges(Badges.all(designs.get(i % designs.size())));
                    CARS.add(car);
                }
            }));
            for (int i = 0; i < types.size(); i++) {
                CarType type = types.get(i);
                double x = (i % 16 - 7.5) * 5.0;
                double z = i < 16 ? 0.0 : 18.0;
                double front = z - type.length / 2.0;
                at(t + 20 + i * 11, mc -> {
                    if (type.isBike()) {
                        aim(mc, x, -59.1, z, -1.6, 0.5, -0.9);
                    } else {
                        aim(mc, x - 0.4, -59.4 + type.height * 0.12, front + 0.2, -1.5, 0.5, -2.5);
                    }
                });
                at(t + 30 + i * 11, mc -> shot(mc, "badges_08_" + type.id()));
            }
            t += 32 + types.size() * 11;
        }
        if (only.isEmpty() || only.contains("hands")) {
            at(t, mc -> {
                ground(mc, level -> CARS.add(custom(level, CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME), 0.0, 0.5, 180.0F)));
                server(mc, player -> {
                    CARS.get(0).setOwner(player);
                    player.setItemInHand(InteractionHand.MAIN_HAND, BadgeItem.stack(designs.get(0)).copyWithCount(3));
                });
            });
            at(t + 1, mc -> mc.options.hideGui = false);
            double[][] spots = {{0.0, -59.45, -1.9, -0.6, 0.7, -1.9}, {-1.0, -59.6, -1.1, -1.7, 0.8, -0.5}, {0.0, -59.7, -1.9, 0.3, 0.7, -1.8}, {0.0, -59.45, -1.9, -0.6, 0.7, -1.9},
                    {-1.0, -59.6, -1.1, -1.7, 0.8, -0.5}, {-1.0, -59.6, -1.1, -1.7, 0.8, -0.5}};
            for (int i = 0; i < spots.length; i++) {
                double[] at = spots[i];
                int n = i;
                at(t + 20 + i * 30, mc -> aim(mc, at[0], at[1], at[2], at[3], at[4], at[5]));
                at(t + 32 + i * 30, mc -> shot(mc, "badges_09_hands_" + n + "_before"));
                at(t + 32 + i * 30, mc -> mc.options.keyShift.setDown(n == 5)); // the last time, it's taken off
                at(t + 33 + i * 30, mc -> press(mc, mc.options.keyUse, true));
                at(t + 34 + i * 30, mc -> press(mc, mc.options.keyUse, false));
                at(t + 42 + i * 30, mc -> shot(mc, "badges_10_hands_" + n + "_after"));
                at(t + 43 + i * 30, mc -> server(mc, player -> com.reiko.cars.ReikoCars.LOGGER.info("Badges on the car: {} (in hand: {})", CARS.get(0).badges().brand()
                        + (CARS.get(0).badges().grille() != null ? " grille" : "") + (CARS.get(0).badges().wheels() != null ? " wheels" : "")
                        + (CARS.get(0).badges().plates() != null ? " plates" : ""), player.getMainHandItem())));
            }
            t += 210;
        }
        if (only.isEmpty() || only.contains("bikes")) {
            List<CarType> types = java.util.Arrays.stream(CarType.values()).filter(type -> type.isCustom() && type.isBike()).toList();
            at(t, mc -> ground(mc, level -> {
                for (int i = 0; i < types.size(); i++) {
                    CarEntity bike = custom(level, types.get(i), Examples.of(types.get(i)), (i - 3.5) * 5.0, 0.5, 180.0F);
                    bike.setBadges(Badges.all(designs.get(i)));
                    CARS.add(bike);
                }
            }));
            for (int i = 0; i < types.size(); i++) {
                int n = i;
                at(t + 20 + i * 12, mc -> aim(mc, (n - 3.5) * 5.0, types.get(n) == CarType.MINI_BIKE_FRAME ? -59.35 : -59.1, 0.3, -1.35, 0.35, -0.2));
                at(t + 31 + i * 12, mc -> shot(mc, "badges_11_bike_" + n));
            }
            t += 120;
        }
        if (only.isEmpty() || only.contains("hero")) { // close by, for the Car Manual
            CarType[] types = {CarType.PICKUP_FRAME, CarType.CRUISER_FRAME, CarType.ROADSTER_FRAME, CarType.HAULER_FRAME, CarType.SUPERBIKE_FRAME, CarType.MUSCLE_CAR};
            int[] whose = {4, 3, 2, 7, 1, 0};
            for (int i = 0; i < types.length; i++) {
                int n = i;
                at(t + i * 24, mc -> ground(mc, level -> {
                    CarEntity car = types[n].isCustom() ? custom(level, types[n], Examples.of(types[n]), 0.0, 0.5, 180.0F) : DevShowcase.spawned(level, types[n], 0.0, 0.5, 180.0F, 0.5);
                    car.setBadges(Badges.all(designs.get(whose[n])).resized());
                    car.setPlate(designs.get(whose[n]).name().substring(0, 4).toUpperCase(java.util.Locale.ROOT) + " 1");
                    CARS.add(car);
                }));
                boolean bike = types[n].isBike();
                at(t + i * 24 + 1, mc -> aim(mc, bike ? 0.0 : -0.2, bike ? -59.3 : -59.45, bike ? 0.4 : -0.9, bike ? -1.6 : -1.75, bike ? 0.5 : 0.6, bike ? -0.9 : -2.1));
                at(t + i * 24 + 22, mc -> shot(mc, "badges_12_hero_" + n));
            }
            t += types.length * 24;
        }
        at(t, Minecraft::stop);
    }
}
