package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.axles.SteerMode;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: more axles than two, and steering with all of them: {@code ./gradlew runClient -Pshowcase=axles:cars}, or fit, frames, lift, turn, park, crab, hero. */
final class AxleShowcase {
    private AxleShowcase() {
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
        for (String one : only.isEmpty() ? List.of("cars", "fit", "frames", "lift", "turn", "park", "crab", "hero") : only) {
            t = switch (one) {
                case "cars" -> cars(t);
                case "fit" -> fit(t);
                case "frames" -> frames(t);
                case "lift" -> lift(t);
                case "turn" -> turn(t);
                case "park" -> park(t);
                case "crab" -> crab(t);
                default -> hero(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "axles_" + name));
    }

    private static CustomCar put(ServerPlayer player, String id, double x, double z, float yaw) {
        Examples.Wild each = Examples.axled(id);
        CustomCar car = custom(player.serverLevel(), each.type(), each.build(), x, z, yaw);
        car.setColor(each.color());
        car.setOwner(player);
        return car;
    }

    private static void clear(int time, double x, double z) {
        at(time, mc -> server(mc, player -> {
            player.stopRiding();
            player.serverLevel().getEntitiesOfClass(CustomCar.class, new AABB(x - 30, -64, z - 30, x + 30, -50, z + 30)).forEach(CustomCar::discard);
        }));
    }

    /** Each finished car, from in front and from behind. */
    private static int cars(int t) {
        List<Examples.Wild> all = Examples.axled();
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(38);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    put(player, all.get(i).id(), 40.0 + i * 14.0, 0.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 88 + i * 20; // (the land has to come in first)
            double away = 1.0 + (each.type().length + each.build().work().form().stretch() / 16.0) / 2.0;
            at(now, mc -> aim(mc, x, -59.1, 0.0, away * 1.45, 1.6, away * 1.3));
            snap(now + 10, "car_" + each.id());
            at(now + 11, mc -> aim(mc, x, -59.1, 0.0, away * 1.7, 0.9, -away * 0.7));
            snap(now + 19, "back_" + each.id());
        }
        clear(t + 89 + all.size() * 20, 90.0, 0.0);
        clear(t + 89 + all.size() * 20, 140.0, 0.0);
        at(t + 89 + all.size() * 20, mc -> mc.options.fov().set(70));
        return t + 90 + all.size() * 20;
    }

    /** The long truck with nothing on its frame yet, and an axle held up to it; and one it has no room for. */
    private static int fit(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            mc.options.fov().set(60);
            server(mc, player -> {
                Build bare = Examples.of(CarType.MULTI_AXLE_FRAME).without(PartSlot.REAR_BODY).without(PartSlot.TAILLIGHTS).without(PartSlot.EXHAUST);
                for (PartSlot slot : PartSlot.values()) {
                    bare = slot.isExtra() ? bare.without(slot) : bare;
                }
                CustomCar truck = custom(player.serverLevel(), CarType.MULTI_AXLE_FRAME, bare, 0.5, 40.0, 0.0F);
                truck.setOwner(player);
                CustomCar pickup = custom(player.serverLevel(), CarType.PICKUP_FRAME, Examples.of(CarType.PICKUP_FRAME), 12.5, 40.0, 0.0F);
                pickup.setOwner(player);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.customPart(CustomParts.get("xaxle_drive_steer"))));
            });
        });
        at(t + 6, mc -> aim(mc, 1.3, -59.5, 39.7, 2.4, 1.3, -0.8));
        snap(t + 18, "fit_ahead");
        at(t + 19, mc -> aim(mc, 1.3, -59.5, 38.8, 2.4, 1.3, -0.8));
        snap(t + 28, "fit_back");
        at(t + 29, mc -> aim(mc, 1.5, -59.62, 39.5, 2.1, 0.35, -1.5));
        snap(t + 38, "fit_low");
        at(t + 39, mc -> mc.options.hideGui = true);
        snap(t + 41, "fit_ghost");
        at(t + 42, mc -> mc.options.hideGui = false);
        at(t + 43, mc -> aim(mc, 13.4, -59.5, 39.8, 2.4, 1.3, -0.8));
        snap(t + 52, "fit_no_room");
        clear(t + 53, 0.5, 40.0);
        return t + 55;
    }

    /** What's under them: one of each axle, on frames with nothing over the back. */
    private static int frames(int t) {
        String[][] pairs = {{"xaxle_tag", "xaxle_lift"}, {"xaxle_steer", "xaxle_drive"}, {"xaxle_drive_steer", "xaxle_portal"}, {"xaxle_beam", "xaxle_sport"}};
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(42);
            server(mc, player -> {
                for (int i = 0; i < pairs.length; i++) {
                    Build bare = Examples.of(CarType.MULTI_AXLE_FRAME).without(PartSlot.REAR_BODY).without(PartSlot.TAILLIGHTS).without(PartSlot.EXHAUST).without(PartSlot.FUEL_TANK).without(PartSlot.REAR_BUMPER)
                            .without(PartSlot.FENDERS).without(PartSlot.SKIRTS);
                    for (PartSlot slot : PartSlot.values()) {
                        bare = slot.isExtra() ? bare.without(slot) : bare;
                    }
                    for (int n = 0; n < 2; n++) {
                        bare = bare.with(PartSlot.EXTRA_AXLES.get(n), Fitted.tight(CustomParts.get(pairs[i][n])).withSetting(n == 0 ? -34 : -16));
                    }
                    custom(player.serverLevel(), CarType.MULTI_AXLE_FRAME, bare, 40.0 + 12.0 * i, 80.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < pairs.length; i++) {
            double x = 40.0 + 12.0 * i;
            at(t + 46 + i * 12, mc -> aim(mc, x + 0.3, -59.55, 79.45, 2.9, 0.75, -0.9));
            snap(t + 56 + i * 12, "under_" + pairs[i][0].substring(6) + "_" + pairs[i][1].substring(6));
        }
        clear(t + 58 + pairs.length * 12, 60.0, 80.0);
        return t + 60 + pairs.length * 12;
    }

    /** At the wheel of {@code id}, all of whose wheels go as {@code mode} has them. */
    private static void drive(int time, String id, double x, double z, float yaw, SteerMode mode) {
        at(time, mc -> {
            mc.options.hideGui = false;
            mc.options.fov().set(70);
            server(mc, player -> {
                CustomCar car = put(player, id, x, z, yaw);
                car.setSteerMode(mode);
                player.startRiding(car, true);
            });
        });
        at(time + 6, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
    }

    private static void done(int time, double x, double z) {
        at(time, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            mc.options.keyRight.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        });
        clear(time, x, z);
    }

    /** A rig's third axle, up and down. */
    private static int lift(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(42);
            server(mc, player -> put(player, "empty_run_home", 0.5, 120.0, 0.0F));
        });
        at(t + 4, mc -> aim(mc, 1.6, -59.3, 118.6, 4.0, 0.5, -0.6));
        snap(t + 14, "lift_down");
        at(t + 15, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, new AABB(-4, -64, 110, 5, -50, 130)).forEach(car -> car.liftAxles(player))));
        snap(t + 42, "lift_up");
        clear(t + 43, 0.5, 120.0);
        return t + 45;
    }

    /** Turning where it stands, and in a tight circle: seen from above. */
    private static int turn(int t) {
        for (int i = 0; i < 2; i++) {
            SteerMode mode = i == 0 ? SteerMode.SPIN : SteerMode.CIRCLE;
            String id = i == 0 ? "parallel_parker" : "eight_legs";
            int now = t + i * 50;
            double z = 160.0 + i * 40.0;
            drive(now, id, 0.5, z, 0.0F, mode);
            at(now + 8, mc -> {
                mc.player.setXRot(40.0F);
                mc.options.keyLeft.setDown(true);
                mc.options.keyUp.setDown(mode == SteerMode.CIRCLE);
            });
            snap(now + 26, "turn_" + mode.id());
            at(now + 27, mc -> {
                mc.player.setYRot(mc.player.getVehicle().getYRot() + 150.0F);
                mc.options.hideGui = true;
            });
            snap(now + 34, "turn_" + mode.id() + "_front");
            done(now + 42, 0.5, z);
        }
        return t + 100;
    }

    /** Into a space that's just long enough, sideways. */
    private static int park(int t) {
        double z = 240.0;
        at(t, mc -> server(mc, player -> {
            custom(player.serverLevel(), CarType.MIDSIZE_FRAME, Examples.of(CarType.MIDSIZE_FRAME), 0.5, z + 3.6, 0.0F);
            custom(player.serverLevel(), CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME), 0.5, z - 3.9, 0.0F);
        }));
        drive(t + 2, "parallel_parker", 3.8, z, 0.0F, SteerMode.SIDEWAYS);
        at(t + 10, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.setXRot(20.0F);
            mc.options.keyRight.setDown(true);
        });
        snap(t + 24, "park_seat");
        at(t + 25, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.player.setXRot(28.0F);
            mc.player.setYRot(128.0F);
        });
        snap(t + 34, "park_slide");
        at(t + 50, mc -> {
            mc.options.keyRight.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, ServerPlayer::stopRiding);
        });
        at(t + 74, mc -> {
            mc.options.fov().set(50);
            aim(mc, 0.8, -59.3, z, 7.0, 3.4, 4.6);
        });
        snap(t + 84, "park_out");
        done(t + 85, 0.5, z);
        return t + 88;
    }

    /** Off at an angle, still facing the way it was: the small one from outside, and eight wheels of the big one. */
    private static int crab(int t) {
        String[] ids = {"hermit_crab", "eight_legs"};
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            int now = t + i * 50;
            double z = 300.0 + 60.0 * i;
            drive(now, id, 0.5, z, 0.0F, SteerMode.CRAB);
            at(now + 8, mc -> {
                mc.player.setXRot(24.0F);
                mc.player.setYRot(30.0F);
                mc.options.keyLeft.setDown(true);
                mc.options.keyUp.setDown(true);
            });
            snap(now + 34, "crab_" + id);
            at(now + 35, mc -> {
                mc.player.setXRot(38.0F);
                mc.player.setYRot(150.0F);
                mc.options.hideGui = true;
            });
            snap(now + 38, "crab_front_" + id);
            at(now + 39, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.player.setXRot(10.0F);
                mc.player.setYRot(0.0F);
            });
            snap(now + 45, "crab_seat_" + id);
            done(now + 47, 0.5, z);
        }
        return t + 100;
    }

    /** All eight, one beside the other, in the evening. */
    private static int hero(int t) {
        String[][] rows = {{"parallel_parker", "half_dozen", "hermit_crab", "six_shooter"}, {"empty_run_home", "one_more_time", "eight_legs", "grand_entrance"}};
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(40);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                for (int row = 0; row < 2; row++) {
                    double x = row == 0 ? -7.2 : -9.0;
                    for (String id : rows[row]) {
                        put(player, id, x, 440.0 - row * 9.0, 28.0F);
                        x += row == 0 ? 4.8 : 6.0;
                    }
                }
            });
        });
        at(t + 6, mc -> aim(mc, 0.0, -58.9, 437.0, -2.0, 5.2, 18.0));
        snap(t + 50, "hero");
        clear(t + 53, 0.0, 440.0);
        return t + 55;
    }
}
