package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.spawned;

import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.bodyshop.PanelWork.Coat;
import com.reiko.cars.bodyshop.PanelWork.Spot;
import com.reiko.cars.bodyshop.Panels;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import java.util.function.IntFunction;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** DEV ONLY: dents being mended by hand: {@code ./gradlew runClient -Pshowcase=bodyshop}, or bodyshop:stages, bodyshop:tools, bodyshop:kinds, bodyshop:outside. */
final class BodyShopShowcase {
    private BodyShopShowcase() {
    }

    static void script(List<String> only) {
        String one = only.isEmpty() ? "stages" : only.getFirst();
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        switch (one) {
            case "tools" -> tools();
            case "kinds" -> kinds(only.subList(1, only.size()));
            case "outside" -> outside();
            default -> stages();
        }
    }

    // ---------------------------------------------------------------- help

    private static void dent(CarEntity car, Zone zone, float dent) {
        CarCondition was = car.condition();
        car.setCondition(new CarCondition(was.oil(), was.engine(), was.tires(), was.brakes(), was.body() - dent * 0.4F, was.damage().withDent(zone, dent)));
    }

    /** Makes each of {@code zone}'s spots what {@code spots} says; null leaves it. */
    private static void set(CarEntity car, Zone zone, IntFunction<Spot> spots) {
        CarDamage damage = car.condition().damage();
        PanelWork work = damage.work().opened(zone, damage.dent(zone), BodyShop.seed(car));
        for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
            Spot spot = spots.apply(i);
            work = spot == null ? work : work.with(i, spot);
        }
        CarCondition was = car.condition();
        car.setCondition(new CarCondition(was.oil(), was.engine(), was.tires(), was.brakes(), was.body(), damage.withWork(zone, work.worst(zone), work)));
    }

    private static CarEntity nearest(Minecraft mc) {
        CarEntity out = null;
        for (net.minecraft.world.entity.Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof CarEntity car && (out == null || car.distanceTo(mc.player) < out.distanceTo(mc.player))) {
                out = car;
            }
        }
        return out;
    }

    private static void hold(int time, ItemLike item) {
        at(time, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item))));
    }

    /** Stands {@code away} blocks out from a spot, {@code aside} to the right of it, and looks at it. */
    private static void stand(int time, int spot, double away, double aside, double up) {
        at(time, mc -> {
            CarEntity car = nearest(mc);
            Panels panels = Panels.of(car);
            Vec3 at = BodyShop.inWorld(car, panels, spot);
            Vec3 look = panels.out(spot);
            Vec3 out = PartPicker.Spot.of(car).turned(look.x, 0.0, look.z).normalize();
            aim(mc, at.x, at.y, at.z, out.x * away - out.z * aside, up, out.z * away + out.x * aside);
        });
    }

    private static void press(int from, int to) {
        at(from, mc -> {
            mc.options.keyUse.setDown(true);
            net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey());
        });
        at(to, mc -> mc.options.keyUse.setDown(false));
    }

    /** Looks from side to side, as someone sanding does. */
    private static void rub(int from, int to, float far) {
        for (int t = from; t < to; t++) {
            float by = (t - from) / 5 % 2 == 0 ? far : -far;
            float turn = (t - from) / 5 == 0 ? by / 2.0F : by;
            at(t, mc -> mc.player.turn(turn / 0.15, 0.0));
        }
    }

    // ---------------------------------------------------------------- how it looks

    private static void stages() {
        at(22, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < 4; i++) {
                    CarEntity car = spawned(player.serverLevel(), CarType.SEDAN, i * 6.0, 0.0, 0.0F, 0.8);
                    car.setOwner(player);
                    car.setColor(0xB3202A);
                    car.setPlate("RKO 58");
                    if (i < 3) {
                        dent(car, Zone.LEFT, 0.7F);
                        dent(car, Zone.FRONT, 0.55F);
                    }
                    if (i == 1) {
                        // Along its side from the front: hammered, hammered nearly flat, filled, sanded, painted badly, painted well.
                        set(car, Zone.LEFT, n -> switch (PanelWork.column(n)) {
                            case 0 -> new Spot(0.12F, 0.0F, 0.0F, Coat.BARE, 3);
                            case 1 -> new Spot(0.03F, 0.0F, 0.0F, Coat.BARE, 4);
                            case 2 -> new Spot(0.1F, 0.12F, 0.0F, Coat.BARE, 4);
                            case 3 -> new Spot(0.1F, 0.1F, 1.0F, Coat.BARE, 4);
                            case 4 -> new Spot(0.2F, 0.08F, 0.3F, Coat.PAINTED, 4);
                            default -> new Spot(0.06F, 0.06F, 1.0F, Coat.PAINTED, 4);
                        });
                        set(car, Zone.FRONT, n -> PanelWork.column(n) < 2 ? new Spot(0.1F, 0.1F, 0.5F, Coat.BARE, 3) : null);
                    } else if (i == 2) {
                        // Painted over, never got straight.
                        float[] off = {0.09F, -0.06F, 0.12F, -0.05F, 0.1F, 0.02F};
                        set(car, Zone.LEFT, n -> new Spot(off[PanelWork.column(n)] * (PanelWork.row(n) == 0 ? 1.0F : -0.7F), 0.0F, 0.4F, Coat.PAINTED, 4));
                        set(car, Zone.FRONT, n -> new Spot(off[PanelWork.column(n)] * (PanelWork.row(n) == 0 ? 1.0F : -0.7F), 0.0F, 0.4F, Coat.PAINTED, 4));
                    }
                }
            });
        });
        String[] names = {"crashed", "at_work", "badly_done", "new"};
        for (int i = 0; i < 4; i++) {
            double x = i * 6.0;
            String name = names[i];
            at(40 + i * 24, mc -> aim(mc, x + 0.4, -59.4, 0.1, 1.9, 0.6, 1.0)); // (its left is +x, its front +z)
            at(50 + i * 24, mc -> shot(mc, "body_" + name + "_side"));
            at(51 + i * 24, mc -> aim(mc, x + 0.1, -59.4, 1.5, 0.9, 0.7, 1.7));
            at(60 + i * 24, mc -> shot(mc, "body_" + name + "_front"));
        }
        at(140, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- each kind of car, with where its spots are marked

    private static void kinds(List<String> names) {
        List<CarType> types = names.isEmpty() ? List.of(CarType.PICKUP_TRUCK, CarType.CITY_BUS, CarType.SEMI_TRUCK, CarType.SPORTS_CAR, CarType.MIDSIZE_FRAME, CarType.HOT_ROD_FRAME, CarType.VAN_FRAME, CarType.BUGGY_FRAME)
                : names.stream().map(name -> CarType.valueOf(name.toUpperCase(java.util.Locale.ROOT))).toList();
        at(22, mc -> server(mc, player -> {
            for (int i = 0; i < types.size(); i++) {
                CarType type = types.get(i);
                CarEntity car = type.isCustom() ? custom(player.serverLevel(), type, Examples.of(type), i * 24.0, 0.0, 0.0F) : spawned(player.serverLevel(), type, i * 24.0, 0.0, 0.0F, 0.8);
                for (Zone zone : Zone.values()) {
                    dent(car, zone, 0.5F);
                }
            }
        }));
        hold(24, ModItems.BODY_HAMMER.get());
        at(24, mc -> com.reiko.cars.client.bodyshop.BodyHud.shown = false);
        for (int i = 0; i < types.size(); i++) {
            double x = i * 24.0;
            String name = types.get(i).id();
            double far = Math.max(1.0, types.get(i).length / 4.6) * 0.75;
            at(40 + i * 24, mc -> aim(mc, x, -59.0, 0.3, 4.4 * far, 1.0, 3.2 * far));
            at(51 + i * 24, mc -> shot(mc, "body_kind_" + name + "_1front"));
            at(52 + i * 24, mc -> aim(mc, x, -59.0, -0.3, -4.4 * far, 1.0, -3.2 * far));
            at(63 + i * 24, mc -> shot(mc, "body_kind_" + name + "_2back"));
        }
        at(44 + types.size() * 24, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- doing it by hand

    @Nullable
    private static CarEntity on(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(CarEntity.class, player.getBoundingBox().inflate(8.0)).stream().findFirst().orElse(null);
    }

    private static void tools() {
        DevShowcase.showHand = true;
        at(22, mc -> server(mc, player -> {
            CarEntity car = spawned(player.serverLevel(), CarType.SEDAN, 0.0, 0.0, 0.0F, 0.8);
            car.setColor(0x2A5CAA);
            car.setOwner(player);
            dent(car, Zone.LEFT, 0.4F);
            // (The same dent every time: one in the middle of the door.)
            set(car, Zone.LEFT, n -> new Spot(Math.max(0.0F, 0.34F - 0.17F * Math.abs(PanelWork.column(n) - 2) - 0.08F * (1 - PanelWork.row(n))), 0.0F, 0.0F, Coat.SCRAPED, 0));
        }));
        int door = PanelWork.first(Zone.LEFT) + 6 + 2;
        hold(30, ModItems.BODY_HAMMER.get());
        stand(32, door, 1.7, 0.5, 0.5);
        at(44, mc -> shot(mc, "body_tool_1dent"));
        press(46, 66);
        at(62, mc -> shot(mc, "body_tool_2swing"));
        at(70, mc -> shot(mc, "body_tool_3hit"));
        at(72, mc -> server(mc, player -> set(on(player), Zone.LEFT, n -> n == door ? new Spot(0.09F, 0.0F, 0.0F, Coat.BARE, 3) : null)));
        hold(74, ModItems.BODY_FILLER.get());
        press(80, 104);
        at(98, mc -> shot(mc, "body_tool_4fill"));
        at(108, mc -> shot(mc, "body_tool_5wet"));
        at(110, mc -> server(mc, player -> {
            dent(on(player), Zone.LEFT, 0.0F); // (starts that side again, so this filler's set)
            set(on(player), Zone.LEFT, n -> n == door ? new Spot(0.09F, 0.11F, 0.0F, Coat.BARE, 3) : null);
        }));
        hold(112, ModItems.SANDING_BLOCK.get());
        stand(113, door, 1.7, 0.5, 0.5);
        press(118, 158);
        rub(119, 158, 3.0F);
        at(136, mc -> shot(mc, "body_tool_6sand"));
        at(162, mc -> shot(mc, "body_tool_7sanded"));
        hold(163, ModItems.TOUCH_UP_PAINT.get());
        stand(164, door, 1.7, 0.5, 0.5);
        press(170, 200);
        at(182, mc -> shot(mc, "body_tool_8paint"));
        at(204, mc -> shot(mc, "body_tool_9painted"));
        at(210, mc -> mc.stop());
    }

    /** Someone at it with each of the tools, from outside. */
    private static void outside() {
        DevShowcase.showHand = true;
        at(22, mc -> server(mc, player -> {
            CarEntity car = custom(player.serverLevel(), CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME).painted(0x3E8E7E), 0.0, 0.0, 0.0F);
            car.setColor(0x3E8E7E);
            car.setOwner(player);
            dent(car, Zone.LEFT, 0.4F);
            set(car, Zone.LEFT, n -> switch (PanelWork.column(n)) {
                case 1 -> new Spot(0.09F, 0.11F, 0.3F, Coat.BARE, 3);
                case 2 -> new Spot(0.2F, 0.0F, 0.0F, Coat.BARE, 2);
                default -> null;
            });
        }));
        int door = PanelWork.first(Zone.LEFT) + 6 + 2;
        ItemLike[] tools = {ModItems.BODY_HAMMER.get(), ModItems.BODY_FILLER.get(), ModItems.SANDING_BLOCK.get(), ModItems.TOUCH_UP_PAINT.get()};
        for (int i = 0; i < tools.length; i++) {
            int t = 30 + i * 40;
            String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(tools[i].asItem()).getPath();
            hold(t, tools[i]);
            stand(t + 2, i == 2 ? door - 1 : door, 1.2, 0.1, 0.55);
            at(t + 10, mc -> mc.options.hideGui = true);
            press(t + 12, t + 34);
            rub(t + 13, t + 32, 1.2F);
            at(t + 14, mc -> WeldingShowcase.watch(mc, 1.9, -0.3, 1.5));
            at(t + 26, mc -> shot(mc, "body_out_" + name));
            at(t + 36, mc -> {
                mc.options.hideGui = false;
                mc.setCameraEntity(mc.player);
            });
        }
        at(196, mc -> mc.stop());
    }
}
