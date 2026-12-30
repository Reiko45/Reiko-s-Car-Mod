package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.client.brakes.BrakeClient;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.Turbos;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: where carbon fiber, brakes, turbos and the mobile workshop meet: {@code ./gradlew runClient -Pshowcase=four:hero}, or mixes, shop, seat, bench. */
final class DevShowcaseFour {
    private DevShowcaseFour() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("hero", "mixes", "shop", "seat", "bench") : only) {
            t = switch (one) {
                case "hero" -> hero(t);
                case "mixes" -> mixes(t);
                case "shop" -> shop(t);
                case "seat" -> seat(t);
                default -> bench(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "four_" + name));
    }

    private static CustomCar near(Minecraft mc, double x, double z) {
        return mc.level.getEntitiesOfClass(CustomCar.class, new AABB(x - 4, -64, z - 4, x + 4, -50, z + 4)).getFirst();
    }

    /** The one that's handmade all through: from three sides, its engine, and a wheel, with its brakes hot. */
    private static int hero(int t) {
        Examples.Wild car = Examples.handmade().getFirst();
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), car.type(), car.build(), 40.0, 0.0, 0.0F);
                mine[0].setColor(car.color());
                mine[0].setOwner(player);
            });
            aim(mc, 40.0, -59.35, 0.0, 4.6, 1.3, 5.6);
        });
        t += 50; // (the land's still coming in)
        snap(t + 16, "hero_front");
        at(t + 17, mc -> aim(mc, 40.0, -59.35, 0.0, 6.8, 0.8, 0.4));
        snap(t + 26, "hero_side");
        at(t + 27, mc -> aim(mc, 40.0, -59.35, 0.0, -4.4, 1.9, -5.4));
        snap(t + 36, "hero_rear");
        at(t + 37, mc -> {
            server(mc, player -> mine[0].openings().hood(true));
            aim(mc, 40.0, -59.4, 1.5, 1.7, 2.2, 2.4);
        });
        snap(t + 58, "hero_hood");
        for (int k = 59; k < 82; k++) {
            at(t + k, mc -> server(mc, player -> mine[0].brakes().setHeat(860.0F, 860.0F, 780.0F, 780.0F)));
        }
        at(t + 60, mc -> {
            Vec3 wheel = near(mc, 40.0, 0.0).partPosition(PartSlot.BRAKES.getFirst());
            aim(mc, wheel.x, wheel.y + 0.05, wheel.z, wheel.x > 40.0 ? 1.7 : -1.7, 0.2, 0.7);
        });
        snap(t + 80, "hero_wheel");
        at(t + 82, mc -> mc.options.fov().set(70));
        return t + 84;
    }

    /** Ones that were made for something else, in carbon; and turbos on frames that somebody drew. */
    private static int mixes(int t) {
        List<Examples.Wild> all = List.of(Examples.blown("both_barrels"), Examples.braked("late_braker"), Examples.own("long_night"), Examples.own("tall_order"));
        at(t, mc -> {
            mc.options.fov().set(45);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild one = all.get(i);
                    Build build = one.build();
                    if (i < 2) {
                        for (PartSlot slot : build.slots()) {
                            Fitted made = build.get(slot).withComposite(Composite.CARBON);
                            build = made.composite() == null ? build : build.with(slot, made);
                        }
                    } else {
                        build = build.with(PartSlot.BOOST, Turbos.sized(Cases.with(CustomParts.get(i == 2 ? "turbocore_twin" : "turbocore_heavy"), Grade.STOCK), i == 2 ? 45 : 84, i == 2 ? 48 : 90, Sizes.Balanced.GOOD, 0))
                                .with(PartSlot.CHARGE_PIPES, Fitted.tight(CustomParts.get("chargepipe_titanium"))).with(PartSlot.INTERCOOLER, Fitted.tight(CustomParts.get("intercooler_front")))
                                .with(PartSlot.BLOW_OFF, Fitted.tight(CustomParts.get("blowoff_vented")));
                    }
                    CustomCar car = custom(player.serverLevel(), one.type(), build, 40.0 + i * 12.0, 40.0, 0.0F);
                    car.setColor(one.color());
                    car.setOwner(player);
                    car.openings().hood(true);
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            double x = 40.0 + i * 12.0;
            int now = t + 20 + i * 24;
            String id = all.get(i).id();
            at(now, mc -> aim(mc, x, -59.35, 40.3, 4.0, 1.5, 5.0));
            snap(now + 12, "mix_" + id);
            at(now + 13, mc -> aim(mc, x, -59.3, 41.6, 1.7, 2.3, 2.5));
            snap(now + 22, "mix_" + id + "_hood");
        }
        at(t + 20 + all.size() * 24, mc -> mc.options.fov().set(70));
        return t + 22 + all.size() * 24;
    }

    /** A service truck in fiberglass and on turbos, with its boxes open; and the handmade car on its crane. */
    private static int shop(int t) {
        CustomCar[] mine = new CustomCar[2];
        at(t, mc -> {
            mc.options.fov().set(45);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                Examples.Wild one = Examples.service("field_mechanic");
                Build build = one.build();
                for (PartSlot slot : build.slots()) {
                    Fitted made = build.get(slot).withComposite(slot == PartSlot.REAR_BODY || slot == PartSlot.HOOD ? Composite.CARBON : Composite.FIBERGLASS);
                    build = made.composite() == null ? build : build.with(slot, slot == PartSlot.REAR_BODY || slot == PartSlot.HOOD ? made : made.withColor(one.color()));
                }
                mine[0] = custom(player.serverLevel(), one.type(), build, 40.0, 80.0, 0.0F);
                mine[0].setColor(one.color());
                mine[0].setOwner(player);
                mine[0].setCharge(1.0F);
                Examples.Wild car = Examples.handmade().getFirst();
                mine[1] = custom(player.serverLevel(), car.type(), car.build(), 40.0 - mine[0].across() / 2.0 - 1.9, 80.0 - mine[0].length() * 0.45, 0.0F);
                mine[1].setColor(car.color());
                mine[1].setOwner(player);
            });
            aim(mc, 39.0, -59.0, 79.0, -7.0, 2.6, -7.0);
        });
        at(t + 6, mc -> server(mc, player -> mine[0].workshop().crane.lift(player, mine[1])));
        snap(t + 90, "shop_rear");
        at(t + 91, mc -> aim(mc, 39.0, -59.0, 80.0, -7.5, 1.8, 6.0));
        snap(t + 104, "shop_front");
        at(t + 105, mc -> aim(mc, 41.0, -59.0, 78.0, 4.5, 1.2, -1.5));
        snap(t + 118, "shop_box");
        at(t + 119, mc -> mc.options.fov().set(70));
        return t + 120;
    }

    /** At the wheel with all of it to show: the boost, the brakes, and what sets them. */
    private static int seat(int t) {
        Examples.Wild car = Examples.handmade().getFirst();
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), car.type(), car.build(), 0.5, 80.0, 0.0F);
                mine[0].setColor(car.color());
                mine[0].setOwner(player);
                mine[0].setFuel(1.0E9);
                mine[0].setCharge(1.0F);
                player.startRiding(mine[0], true);
            });
        });
        at(t + 8, mc -> {
            mc.player.setXRot(12.0F);
            mc.player.setYRot(0.0F);
            mc.options.keyUp.setDown(true);
        });
        snap(t + 40, "seat_boost");
        at(t + 41, mc -> BrakeClient.pin(true));
        snap(t + 50, "seat_panel");
        at(t + 51, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(true);
        });
        snap(t + 58, "seat_braking");
        at(t + 80, mc -> {
            mc.options.keyDown.setDown(false);
            BrakeClient.pin(false);
            mc.options.hideGui = true;
            server(mc, player -> {
                player.stopRiding();
                mine[0].discard();
            });
        });
        return t + 84;
    }

    /** The Parts Bench: whether there's room for a button for each of its pages. */
    private static int bench(int t) {
        BlockPos bench = new BlockPos(2, -60, 3);
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH)));
        });
        at(t + 5, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 20, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        at(t + 22, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        String[] parts = {"bias_pedals", "turbocore_heavy"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + 30 + i * 14, mc -> {
                DevShowcase.showPart(mc, id, CustomParts.get(id).group(), Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            snap(t + 42 + i * 14, "bench_" + id);
        }
        at(t + 60, mc -> {
            mc.player.closeContainer();
            mc.options.hideGui = true;
        });
        return t + 62;
    }
}
