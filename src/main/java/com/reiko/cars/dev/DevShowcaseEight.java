package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.plan.PlannerScreen;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.seats.Pick;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatPreset;
import com.reiko.cars.sheet.Samples;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * DEV ONLY: where doors, roofs and trunk lids, mufflers, springs and shocks, seats, speaker boxes, motors and batteries, and trailers meet, all made by hand:
 * {@code ./gradlew runClient -Pshowcase=eight:hero}, or bike, tow, tall, plan, lineup.
 */
final class DevShowcaseEight {
    private static final Examples.Wild CAR = Examples.together().get(3);
    private static final Examples.Wild BIKE = Examples.together().get(4);

    private DevShowcaseEight() {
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
        PlannerScreen.held = null;
        int t = 24;
        for (String one : only.isEmpty() ? List.of("hero", "bike", "tow", "tall", "plan", "lineup") : only) {
            t = switch (one) {
                case "hero" -> hero(t);
                case "bike" -> bike(t);
                case "tow" -> tow(t);
                case "tall" -> tall(t);
                case "plan" -> plan(t);
                default -> lineup(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "eight_" + name));
    }

    private static CustomCar put(ServerLevel level, Examples.Wild one, double x, double z, float yaw) {
        CustomCar car = custom(level, one.type(), one.build(), x, z, yaw);
        car.setColor(one.color());
        return car;
    }

    /** The one with all of it: from three sides, with its trunk up, and through an open door. */
    private static int hero(int t) {
        CustomCar[] mine = new CustomCar[1];
        double back = CAR.type().length / 2.0;
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                mine[0] = put(player.serverLevel(), CAR, 40.0, 0.0, 0.0F);
                mine[0].setOwner(player);
            });
            aim(mc, 40.0, -59.45, 0.2, 3.6, 1.3, 4.6);
        });
        t += 50; // (the land's still coming in)
        snap(t + 16, "hero_front");
        at(t + 17, mc -> aim(mc, 40.0, -59.45, 0.0, 6.2, 0.9, 0.3));
        snap(t + 26, "hero_side");
        at(t + 27, mc -> aim(mc, 40.0, -59.45, -0.3, 3.4, 1.6, -4.8));
        snap(t + 36, "hero_rear");
        at(t + 37, mc -> {
            aim(mc, 40.0, -59.3, -0.4, 2.2, 3.4, -2.0);
        });
        snap(t + 46, "hero_roof");
        at(t + 47, mc -> {
            server(mc, player -> player.setPos(43.0, -60.0, -4.0));
            server(mc, player -> mine[0].setShowing(player, true));
            aim(mc, 40.0, -59.2, -back + 0.8, 1.6, 1.2, -3.4);
        });
        snap(t + 96, "hero_trunk");
        at(t + 97, mc -> {
            server(mc, player -> {
                mine[0].setShowing(player, false);
                for (Leaf.Opens part : Leaf.Opens.values()) {
                    if (mine[0].openings().has(part)) {
                        mine[0].openings().show(part, true);
                    }
                }
            });
            aim(mc, 40.0, -59.2, -0.2, 3.0, 0.9, 0.9);
        });
        snap(t + 124, "hero_door");
        at(t + 126, mc -> {
            mc.options.fov().set(70);
            server(mc, player -> mine[0].discard());
        });
        return t + 130;
    }

    /** The motorcycle with all of it: from either side, close by, and with somebody on it. */
    private static int bike(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                mine[0] = put(player.serverLevel(), BIKE, 80.0, 0.0, 0.0F);
                mine[0].setOwner(player);
                mine[0].setCharge(1.0F);
            });
            aim(mc, 80.0, -59.5, 0.0, 2.6, 0.7, 2.2);
        });
        t += 50;
        snap(t + 10, "bike_front");
        at(t + 11, mc -> aim(mc, 80.0, -59.5, 0.0, 3.6, 0.5, 0.0));
        snap(t + 20, "bike_side");
        at(t + 21, mc -> aim(mc, 80.0, -59.55, 0.1, -1.5, 0.5, 0.6));
        snap(t + 30, "bike_motor");
        at(t + 31, mc -> aim(mc, 80.0, -59.5, -0.5, 1.5, 0.5, -1.6));
        snap(t + 40, "bike_shocks");
        at(t + 41, mc -> {
            mc.options.fov().set(60);
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            server(mc, player -> player.startRiding(mine[0], true));
        });
        at(t + 44, mc -> {
            mc.player.setYRot(35.0F);
            mc.player.setXRot(8.0F);
        });
        snap(t + 60, "bike_ridden");
        at(t + 62, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                mine[0].discard();
            });
        });
        return t + 66;
    }

    /** All of it in one picture: the car, a trailer somebody drew on the ball that's built into its bumper, and the motorcycle on that. */
    private static int tow(int t) {
        List<Entity> there = new ArrayList<>();
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                CustomCar car = put(player.serverLevel(), CAR, 80.0, 40.0, 0.0F);
                ExampleTrailers.Example one = ExampleTrailers.get("slipper");
                CustomTrailer trailer = DevShowcase.trailer(player.serverLevel(), one.type(), one.build(), CAR.color(), 80.0, 32.0, 0.0F);
                Vec3 at = car.hitchPoint(one.type()).subtract(car.forward().scale(trailer.couplerForward()));
                trailer.moveTo(at.x, at.y, at.z, car.getYRot(), 0.0F);
                trailer.startRiding(car, true);
                CustomCar bike = put(player.serverLevel(), BIKE, at.x, at.z, 0.0F);
                bike.startRiding(trailer, true);
                there.addAll(List.of(bike, trailer, car));
            });
            aim(mc, 80.0, -59.3, 37.6, 6.6, 1.7, 5.4);
        });
        t += 50;
        snap(t + 10, "tow_front");
        at(t + 11, mc -> aim(mc, 80.0, -59.3, 37.4, 6.0, 2.2, -5.6));
        snap(t + 20, "tow_rear");
        at(t + 21, mc -> aim(mc, 80.0, -59.5, 37.4, 2.6, 0.7, -0.6));
        snap(t + 30, "tow_ball");
        at(t + 31, mc -> server(mc, player -> there.forEach(Entity::discard)));
        return t + 34;
    }

    /** The tallest seats there can be, under roofs that somebody beat: the lowest car there is, and others. */
    private static int tall(int t) {
        SeatDesign tallest = SeatPreset.THRONE.design.with(Pick.TALL, Pick.TALL.most).with(Pick.HEAD_TALL, Pick.HEAD_TALL.most).with(Pick.RAKE, 0);
        CarType[] types = {CarType.ROADSTER_FRAME, CarType.SPORT_FRAME, CarType.CRUISER_FRAME, CarType.PICKUP_FRAME};
        List<CustomCar> cars = new ArrayList<>();
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                for (int i = 0; i < types.length; i++) {
                    Build build = Examples.of(types[i]).with(PartSlot.SEATS, Fitted.tight(CustomParts.get(SeatDesign.PART).with(tallest)))
                            .with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_handmade")).withShape(Samples.bubbles(SheetMetal.STEEL)).withColor(0x8A1C3A)).without(PartSlot.DOOR_FL).without(PartSlot.DOOR_FR);
                    CustomCar car = custom(player.serverLevel(), types[i], build, 40.0 + i * 5.0, 60.0, 0.0F);
                    car.setColor(0x8A1C3A);
                    cars.add(car);
                }
            });
        });
        t += 40;
        for (int i = 0; i < types.length; i++) {
            double x = 40.0 + i * 5.0;
            at(t, mc -> aim(mc, x, -59.0, 59.8, 2.6, 0.4, 1.0));
            snap(t + 10, "tall_" + types[i].id());
            t += 12;
        }
        at(t, mc -> server(mc, player -> cars.forEach(CustomCar::discard)));
        return t + 2;
    }

    /** What's new in the planner: what people make themselves, those that are drawn up already. */
    private static int plan(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            DevShowcase.hover(mc, 2.0, 2.0);
            PlannerScreen.look(false, 215.0F, 20.0F);
            PlannerScreen.open(null, new Blueprint("Nothing Store-Bought", "", CAR.type(), CAR.build(), CAR.color(), Livery.PLAIN), null);
        });
        t++;
        for (PartSlot slot : List.of(PartSlot.MUFFLER, PartSlot.SEATS, PartSlot.SUBWOOFER, PartSlot.FRONT_SPRINGS, PartSlot.ROOF, PartSlot.TRUNK_LID)) {
            String name = slot.name().toLowerCase(java.util.Locale.ROOT);
            at(t, mc -> {
                mc.getToasts().clear();
                ((PlannerScreen) mc.screen).show(slot, null);
                PlannerScreen.held = Planner.ready(CAR.build(), slot.kind).stream().filter(part -> FrameKind.of(CAR.type()).takes(slot, part)).reduce((a, b) -> b).orElse(null);
            });
            at(t + 12, mc -> shot(mc, "eight_plan_" + name));
            t += 13;
        }
        at(t, mc -> {
            PlannerScreen.held = null;
            mc.setScreen(null);
            mc.options.hideGui = true;
        });
        return t + 2;
    }

    /** One of each, side by side, with the one that's got all of it in the middle. */
    private static int lineup(int t) {
        List<Examples.Wild> all = List.of(Examples.sprung("fork_in_the_road"), Examples.shaped("pretty_penny"), Examples.seated("love_seat"), Examples.muffled().getLast(), CAR, Examples.wound("cordless"), Examples.sprung("shock_value"),
                Examples.seated("hot_seat"), BIKE);
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(30);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    put(player.serverLevel(), all.get(i), 40.0 + (i - 4) * 3.2, 160.0 - Math.abs(i - 4) * 0.9, 0.0F);
                }
            });
            aim(mc, 40.0, -59.0, 158.8, 2.0, 3.4, 19.0);
        });
        snap(t + 70, "lineup");
        at(t + 72, mc -> mc.options.fov().set(70));
        return t + 74;
    }
}
