package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.client.plan.PlannerScreen;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * DEV ONLY: where big rigs and buses that people draw, roll cages they bend, and fairings, tails and saddles they shape meet: {@code ./gradlew runClient -Pshowcase=three:rig},
 * or bike, tow, plan, lineup.
 */
final class DevShowcaseThree {
    private static final Examples.Wild RIG = Examples.together().get(5);
    private static final Examples.Wild BIKE = Examples.together().get(6);

    private DevShowcaseThree() {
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
        for (String one : only.isEmpty() ? List.of("rig", "bike", "tow", "plan", "lineup") : only) {
            t = switch (one) {
                case "rig" -> rig(t);
                case "bike" -> bike(t);
                case "tow" -> tow(t);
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
        at(time, mc -> shot(mc, "three_" + name));
    }

    private static CustomCar put(ServerLevel level, Examples.Wild one, double x, double z) {
        CustomCar car = custom(level, one.type(), one.build(), x, z, 0.0F);
        car.setColor(one.color());
        return car;
    }

    /** The big one: from three sides, its cabin with the roof off, and at the wheel. */
    private static int rig(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                mine[0] = put(player.serverLevel(), RIG, 40.0, 0.0);
                mine[0].setOwner(player);
            });
            aim(mc, 40.0, -58.7, 0.2, 5.6, 1.5, 7.2);
        });
        t += 50; // (the land's still coming in)
        snap(t + 16, "rig_front");
        at(t + 17, mc -> aim(mc, 40.0, -58.6, 0.0, 11.0, 0.7, 0.4));
        snap(t + 26, "rig_side");
        at(t + 27, mc -> aim(mc, 40.0, -58.8, -0.6, 5.4, 2.4, -7.4));
        snap(t + 36, "rig_rear");
        at(t + 37, mc -> {
            server(mc, player -> mine[0].setBuild(RIG.build().without(PartSlot.ROOF).without(PartSlot.WINDSHIELD).without(PartSlot.CAB_LIGHTS)));
            aim(mc, 40.0, -58.2, 0.2, 2.6, 1.6, 3.6);
        });
        snap(t + 50, "rig_cage");
        at(t + 51, mc -> {
            mc.options.fov().set(70);
            server(mc, player -> {
                mine[0].setBuild(RIG.build());
                player.startRiding(mine[0], true);
            });
        });
        at(t + 54, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(12.0F);
        });
        snap(t + 66, "rig_seat");
        at(t + 68, mc -> server(mc, player -> {
            player.stopRiding();
            mine[0].discard();
        }));
        return t + 72;
    }

    /** The one in full dress: from either side, close by, and with somebody on it. */
    private static int bike(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                mine[0] = put(player.serverLevel(), BIKE, 80.0, 0.0);
                mine[0].setOwner(player);
            });
            aim(mc, 80.0, -59.5, 0.0, 2.6, 0.7, 2.2);
        });
        t += 50;
        snap(t + 10, "bike_front");
        at(t + 11, mc -> aim(mc, 80.0, -59.5, 0.0, 3.6, 0.5, 0.0));
        snap(t + 20, "bike_side");
        at(t + 21, mc -> aim(mc, 80.0, -59.4, -0.4, 1.8, 0.9, -2.2));
        snap(t + 30, "bike_rear");
        at(t + 31, mc -> {
            mc.options.fov().set(60);
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            server(mc, player -> player.startRiding(mine[0], true));
        });
        at(t + 34, mc -> {
            mc.player.setYRot(35.0F);
            mc.player.setXRot(8.0F);
        });
        snap(t + 50, "bike_ridden");
        at(t + 52, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                mine[0].discard();
            });
        });
        return t + 56;
    }

    /** All of it in one picture: the rig, a trailer on its fifth wheel, and the motorcycle on that. */
    private static int tow(int t) {
        List<Entity> there = new ArrayList<>();
        at(t, mc -> {
            mc.options.fov().set(44);
            server(mc, player -> {
                CustomCar rig = put(player.serverLevel(), RIG, 80.0, 60.0);
                ExampleTrailers.Example one = ExampleTrailers.get("lowboy");
                CustomTrailer trailer = DevShowcase.trailer(player.serverLevel(), one.type(), one.build(), RIG.color(), 80.0, 50.0, 0.0F);
                Vec3 at = rig.hitchPoint(one.type()).subtract(rig.forward().scale(trailer.couplerForward()));
                trailer.moveTo(at.x, at.y, at.z, rig.getYRot(), 0.0F);
                trailer.startRiding(rig, true);
                CustomCar bike = put(player.serverLevel(), BIKE, at.x, at.z);
                bike.startRiding(trailer, true);
                there.addAll(List.of(bike, trailer, rig));
            });
            aim(mc, 80.0, -58.8, 56.6, 13.0, 2.6, 9.6);
        });
        t += 50;
        snap(t + 10, "tow_front");
        at(t + 11, mc -> aim(mc, 80.0, -58.8, 52.6, 9.0, 3.0, -7.0));
        snap(t + 20, "tow_rear");
        at(t + 21, mc -> server(mc, player -> there.forEach(Entity::discard)));
        return t + 24;
    }

    /** What's new in the planner: a cage bent for the cab that's planned, and what motorcycles wear. */
    private static int plan(int t) {
        t = plan(t, RIG, "Whole Nine Yards", List.of(PartSlot.ROLL_CAGE));
        return plan(t, BIKE, "Nose to Tail", List.of(PartSlot.FRONT_END, PartSlot.REAR_BODY, PartSlot.SEATS));
    }

    private static int plan(int t, Examples.Wild one, String name, List<PartSlot> slots) {
        Build build = one.build();
        at(t, mc -> {
            mc.options.hideGui = false;
            DevShowcase.hover(mc, 2.0, 2.0);
            PlannerScreen.look(false, 215.0F, 20.0F);
            PlannerScreen.open(null, new Blueprint(name, "", one.type(), build, one.color(), Livery.PLAIN), null);
        });
        t++;
        for (PartSlot slot : slots) {
            String which = slot.name().toLowerCase(java.util.Locale.ROOT);
            at(t, mc -> {
                mc.getToasts().clear();
                ((PlannerScreen) mc.screen).show(slot, null);
                com.reiko.cars.custom.FrameKind frame = Planner.frame(one.type(), build);
                PlannerScreen.held = Planner.ready(frame, build, slot.kind).stream().filter(part -> frame.takes(slot, part)).reduce((a, b) -> b).orElse(null);
            });
            at(t + 12, mc -> shot(mc, "three_plan_" + which));
            t += 13;
        }
        at(t, mc -> {
            PlannerScreen.held = null;
            mc.setScreen(null);
            mc.options.hideGui = true;
        });
        return t + 2;
    }

    /** Some of each idea's, side by side, with the two that have all of it in the middle. */
    private static int lineup(int t) {
        List<Examples.Wild> all = List.of(Examples.bodied("sitting_duck"), Examples.caged("rib_cage"), Examples.bodied("tailwind"), Examples.rig("recess"), RIG, Examples.rig("night_owl"), BIKE, Examples.caged("gilded_cage"), Examples.bodied("bat_out_of_town"));
        double[] across = {-15.5, -12.4, -9.6, -6.0, 0.0, 6.0, 9.6, 12.4, 15.5};
        double[] ahead = {3.6, 3.0, 3.6, 0.0, 0.0, 0.0, 3.6, 3.0, 3.6};
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(31);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    put(player.serverLevel(), all.get(i), 40.0 + across[i], 160.0 + ahead[i]);
                }
            });
            aim(mc, 40.6, -59.3, 161.0, 2.0, 5.0, 33.0);
        });
        snap(t + 70, "lineup");
        at(t + 72, mc -> mc.options.fov().set(70));
        return t + 74;
    }
}
