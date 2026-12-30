package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.spawned;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.care.Care;
import com.reiko.cars.care.Care.Product;
import com.reiko.cars.care.Skin;
import com.reiko.cars.client.care.CareHud;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: cars whose paint's been looked after: {@code ./gradlew runClient -Pshowcase=care:shine}. */
final class CareShowcase {
    private CareShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("shine") : only) {
            t = switch (one) {
                case "film" -> film(t);
                case "beads" -> beads(t);
                case "hands" -> hands(t);
                case "kinds" -> kinds(t);
                case "guide" -> guide(t);
                default -> shine(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    /** All of {@code car} clayed and polished as far as that, with so much of {@code product} on it. */
    private static void cared(CarEntity car, float gloss, Product product, float coat) {
        Skin skin = Skin.of(car);
        Care.Edit to = Care.NONE.edit().of(skin.count());
        for (int i = 0; i < Skin.PATCHES; i++) {
            if (skin.has(i)) {
                to.clay(i, 1.0F).gloss(i, gloss).coat(i, product, coat);
            }
        }
        car.setCare(to.done());
    }

    private static CarEntity car(ServerLevel level, CarType type, int color, double x, double z) {
        CarEntity car = type.isCustom() ? custom(level, type, Examples.of(type).painted(color), x, z, 0.0F) : spawned(level, type, x, z, 0.0F, 0.8);
        car.setColor(color);
        return car;
    }

    /** The same car as it came and polished, in a few colors. */
    private static int shine(int t) {
        CarType[] types = {CarType.SEDAN, CarType.CRUISER_FRAME, CarType.SPORTS_CAR, CarType.CHOPPER_FRAME};
        int[] colors = {0xB3202A, 0x1E4FA0, 0x17181C, 0x2F7A3A};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < types.length; i++) {
                    car(player.serverLevel(), types[i], colors[i], 100.5 + i * 14.0, 0.0);
                    cared(car(player.serverLevel(), types[i], colors[i], 103.5 + i * 14.0, 0.0), 1.0F, Product.WAX, 0.0F);
                }
            });
        });
        for (int i = 0; i < types.length; i++) {
            double x = 102.0 + i * 14.0;
            int now = t + 8 + i * 13;
            String name = types[i].id();
            at(now, mc -> aim(mc, x, -59.2, 0.4, 0.0, 0.7, 4.0));
            at(now + 11, mc -> shot(mc, "care_shine_" + name));
        }
        int then = t + 8 + types.length * 13;
        at(then, mc -> aim(mc, 103.5, -59.3, 0.9, 1.9, 0.35, 1.5));
        at(then + 11, mc -> shot(mc, "care_shine_close"));
        at(then + 12, mc -> aim(mc, 117.5, -59.3, 0.6, 2.2, 0.3, 0.6));
        at(then + 23, mc -> shot(mc, "care_shine_door"));
        return then + 24;
    }

    /** Wax going on at the front of one, and ceramic coating on another: wet, and ready. */
    private static int film(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                long now = player.serverLevel().getGameTime();
                for (int i = 0; i < 4; i++) {
                    CarEntity car = car(player.serverLevel(), i % 2 == 0 ? CarType.SEDAN : CarType.CRUISER_FRAME, i % 2 == 0 ? 0x1E4FA0 : 0x7A1420, 200.0 + i * 5.0, 0.0);
                    cared(car, 1.0F, Product.WAX, 0.0F);
                    Skin skin = Skin.of(car);
                    Care.Edit to = car.care().edit();
                    for (int k = 0; k < Skin.PATCHES; k++) {
                        if (skin.has(k) && skin.at(k)[2] < 6.0F) {
                            to.film(k, i < 2 ? Product.WAX : Product.CERAMIC, 1.0F).put(k, now - (skin.at(k)[0] > 0.0F ? 2000 : 0));
                        }
                    }
                    car.setCare(to.done());
                }
            });
        });
        for (int i = 0; i < 4; i++) {
            double x = 200.0 + i * 5.0;
            int now = t + 8 + i * 13;
            String name = "care_film_" + i;
            at(now, mc -> aim(mc, x, -59.4, 0.6, 1.2, 1.0, 3.0));
            at(now + 11, mc -> shot(mc, name));
        }
        return t + 8 + 4 * 13;
    }

    /** Out in the rain, with ceramic coating and without. */
    private static int beads(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.serverLevel().setWeatherParameters(0, 6000, true, false);
                car(player.serverLevel(), CarType.SEDAN, 0x1E4FA0, 300.0, 0.0);
                cared(car(player.serverLevel(), CarType.SEDAN, 0x1E4FA0, 304.0, 0.0), 1.0F, Product.CERAMIC, 1.0F);
            });
        });
        at(t + 100, mc -> aim(mc, 302.0, -59.4, 0.4, 0.0, 1.0, 4.6));
        at(t + 116, mc -> shot(mc, "care_beads"));
        at(t + 117, mc -> aim(mc, 304.0, -59.1, 1.2, 0.5, 0.5, 1.6));
        at(t + 128, mc -> shot(mc, "care_beads_close"));
        at(t + 129, mc -> server(mc, player -> player.serverLevel().setWeatherParameters(6000, 0, false, false)));
        return t + 130;
    }

    /** Dots on every patch of a few, to see that they're where the paint is. */
    /** What the Car Manual says of it, and of plating: every page. */
    private static int guide(int t) {
        for (String entry : List.of("custom/plating", "care/detailing")) {
            for (int page = 0; page < 12; page += 2) {
                int from = page;
                at(t, mc -> com.reiko.cars.guide.Guide.open(entry, from));
                at(t + 8, mc -> shot(mc, "care_guide_" + entry.substring(entry.indexOf('/') + 1) + "_" + (char) ('a' + from / 2)));
                t += 10;
            }
        }
        return t;
    }

    private static int kinds(int t) {
        CarType[] types = {CarType.SEDAN, CarType.CITY_BUS, CarType.PICKUP_TRUCK, CarType.SPORT_BIKE, CarType.CRUISER_FRAME, CarType.VAN_FRAME, CarType.CHOPPER_FRAME, CarType.BUGGY_FRAME};
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < types.length; i++) {
                    car(player.serverLevel(), types[i], 0x1E4FA0, 400.0 + i * 24.0, 0.0);
                }
            });
        });
        hold(t + 1, ModItems.CLAY_BAR.get());
        for (int i = 0; i < types.length; i++) {
            double x = 400.0 + i * 24.0;
            int now = t + 8 + i * 13;
            CarType type = types[i];
            at(now, mc -> aim(mc, x, -59.3, type.length * 0.2, type.width / 2.0 + 1.5, 1.0, 1.9));
            at(now + 11, mc -> shot(mc, "care_kind_" + type.id()));
        }
        return t + 8 + types.length * 13;
    }

    // ---------------------------------------------------------------- doing it by hand

    private static void hold(int time, ItemLike item) {
        at(time, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item))));
    }

    private static CarEntity nearest(Minecraft mc) {
        return mc.level.getEntitiesOfClass(CarEntity.class, mc.player.getBoundingBox().inflate(12.0)).stream()
                .min(java.util.Comparator.comparingDouble(car -> car.distanceTo(mc.player))).orElseThrow();
    }

    /** Stands at the car's left side by its front door, and looks at it. */
    private static void stand(int time, int patch) {
        at(time, mc -> {
            CarEntity car = nearest(mc);
            float[] is = Skin.of(car).at(patch);
            Vec3 at = PartPicker.Spot.of(car).toWorld(is);
            Vec3 out = PartPicker.Spot.of(car).turned(is[3], 0.0, is[5]).normalize();
            aim(mc, at.x, at.y, at.z, out.x * 1.7, 0.6, out.z * 1.7);
        });
    }

    private static void press(int from, int to) {
        at(from, mc -> {
            mc.options.keyUse.setDown(true);
            net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey());
        });
        at(to, mc -> mc.options.keyUse.setDown(false));
    }

    /** Looks from side to side as it works its way along, as anybody would. */
    private static void rub(int from, int to, float far) {
        for (int t = from; t < to; t++) {
            float by = (t - from + 4) / 8 % 2 == 0 ? far : -far;
            at(t, mc -> mc.player.turn(by / 0.15, 0.0));
        }
    }

    private static int hands(int t) {
        at(t, mc -> {
            DevShowcase.showHand = true;
            CareHud.shown = true;
            mc.options.hideGui = false;
            server(mc, player -> {
                CarEntity car = car(player.serverLevel(), CarType.SEDAN, 0x1E4FA0, 700.0, 0.0);
                car.setOwner(player);
                player.moveTo(702.0, -60.0, 0.0);
                player.getInventory().add(new ItemStack(ModItems.POLISHING_COMPOUND.get(), 16));
            });
        });
        ItemLike[] tools = {ModItems.CLAY_BAR.get(), ModItems.CAR_POLISHER.get(), ModItems.CAR_WAX.get(), ModItems.MICROFIBER_CLOTH.get()};
        String[] names = {"clay", "polish", "wax", "wipe"};
        int now = t + 10;
        for (int i = 0; i < tools.length; i++) {
            hold(now, tools[i]);
            stand(now + 1, 8);
            if (i == 3) {
                now += 240; // (it has to dry)
            }
            press(now + 6, now + 86);
            rub(now + 7, now + 86, i == 1 ? 1.9F : 3.0F);
            String name = names[i];
            at(now + 50, mc -> shot(mc, "care_hands_" + name));
            at(now + 92, mc -> shot(mc, "care_hands_" + name + "_done"));
            now += 94;
        }
        at(now, mc -> DevShowcase.showHand = false);
        return now + 2;
    }
}
