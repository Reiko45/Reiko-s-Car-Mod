package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Metalwork;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Big rigs and buses of people's own: ./gradlew runClient -Pshowcase=ownrigs (or ownrigs:bare, templates, lineup, or any one's id, then + for its frame). */
final class OwnRigShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private OwnRigShowcase() {
    }

    static void script(List<String> what) {
        int t = 30;
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                for (int x = -34; x <= 34; x++) {
                    for (int z = -18; z <= 18; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                player.getInventory().clearContent();
            });
        });
        for (String one : what) {
            t = switch (one) {
                case "templates" -> templates(t);
                case "bare" -> all(t, true);
                case "lineup" -> all(t, false);
                default -> one(t, one.replace("+", ""), one.endsWith("+"));
            };
        }
        at(t + 10, mc -> mc.stop());
    }

    private static void clear() {
        CARS.forEach(CustomCar::discard);
        CARS.clear();
    }

    private static void put(ServerLevel level, Examples.Wild one, boolean bare, double x, double z, float yaw) {
        CustomCar car = custom(level, one.type(), bare ? Build.EMPTY.withWork(one.build().work()) : one.build(), x, z, yaw);
        car.setColor(one.color());
        CARS.add(car);
    }

    /** All of them side by side, from the front and from behind. */
    private static int all(int t, boolean bare) {
        List<Examples.Wild> all = Examples.rigs();
        at(t, mc -> server(mc, player -> {
            clear();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            for (int i = 0; i < all.size(); i++) {
                put(player.serverLevel(), all.get(i), bare, (i - (all.size() - 1) / 2.0) * 4.2, 0.0, 180.0F);
            }
        }));
        at(t + 1, mc -> aim(mc, 0.0, -58.8, 0.0, -7.0, 5.0, -14.0));
        at(t + 30, mc -> shot(mc, "ownrigs_1_" + (bare ? "bare" : "all") + "_front"));
        at(t + 31, mc -> aim(mc, 0.0, -58.8, 0.0, 8.0, 5.5, 14.0));
        at(t + 41, mc -> shot(mc, "ownrigs_1_" + (bare ? "bare" : "all") + "_back"));
        return t + 42;
    }

    /** One, from three sides. */
    private static int one(int t, String id, boolean bare) {
        Examples.Wild one = Examples.rig(id);
        at(t, mc -> server(mc, player -> {
            clear();
            put(player.serverLevel(), one, bare, 0.0, 0.0, 180.0F);
        }));
        double[][] from = {{-4.6, 1.8, -6.2}, {-8.4, 0.9, 0.0}, {4.4, 2.2, 6.4}};
        at(t + 1, mc -> aim(mc, 0.0, -58.7, 0.0, from[0][0], from[0][1], from[0][2]));
        t += 22;
        for (int i = 0; i < 3; i++) {
            int now = i;
            at(t, mc -> shot(mc, "ownrigs_2_" + id + (bare ? "_bare" : "") + "_" + now));
            if (i < 2) {
                at(t + 1, mc -> aim(mc, 0.0, -58.7, 0.0, from[now + 1][0], from[now + 1][1], from[now + 1][2]));
            }
            t += i < 2 ? 9 : 1;
        }
        return t;
    }

    /** Each way to lay the tubes out, on a long nose's and a school bus's. */
    private static int templates(int t) {
        FrameTemplate[] all = {FrameTemplate.LADDER, FrameTemplate.PERIMETER, FrameTemplate.BACKBONE, FrameTemplate.SPACE, FrameTemplate.CAGED};
        for (CarType type : new CarType[] {CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME}) {
            FrameDesign shape = FrameDesign.of("", FrameDesign.Metal.STEEL, 0, type, type, type, false, new int[0], List.of(), List.of());
            at(t, mc -> server(mc, player -> {
                clear();
                for (int i = 0; i < all.length; i++) {
                    FrameDesign design = all[i].on(shape);
                    CARS.add(custom(player.serverLevel(), design.type(), Build.EMPTY.withWork(Metalwork.of(design, true)), (i - 2.0) * 3.6, 0.0, 180.0F));
                }
            }));
            at(t + 1, mc -> aim(mc, 0.0, -59.2, 0.5, -5.0, 6.0, -8.5));
            at(t + 28, mc -> shot(mc, "ownrigs_0_templates_" + type.id()));
            t += 30;
        }
        return t;
    }
}
