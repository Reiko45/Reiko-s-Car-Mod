package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.stripe.Line;
import com.reiko.cars.stripe.StripingBrushItem.Dip;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Hot rods and lowriders: ./gradlew runClient -Pshowcase=hotrods (or hotrods:cars, stripes). */
final class DevShowcaseHotRods {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseHotRods() {
    }

    private record One(String id, CarType type, Build build, int color) {
        static One rod(String id) {
            Examples.Wild rod = Examples.rod(id);
            return new One(id, rod.type(), rod.build(), rod.color());
        }

        static One of(CarType type) {
            return new One(type.id(), type, Examples.of(type), Examples.color(type));
        }
    }

    private static int row(int t, long time, One[] cars, double apart) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(time);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -24; x <= 24; x++) {
                    for (int z = -9; z <= 9; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < cars.length; i++) {
                    CustomCar car = custom(level, cars[i].type, cars[i].build, (i - (cars.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setColor(cars[i].color);
                    car.setStripes(Examples.stripes(cars[i].id));
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    /** All of the ready-made ones: together, and then each from the front, the side and the back. */
    private static int cars(int t) {
        One[] all = {One.of(CarType.HIGHBOY_FRAME), One.rod("deuce_coupe"), One.rod("t_bucket"), One.rod("rat_rod"), One.rod("lakes_roadster"), One.rod("lead_sled"), One.of(CarType.LOWRIDER_FRAME)};
        t = row(t, 5000, all, 5.0);
        at(t + 20, mc -> aim(mc, 0.0, -59.0, 0.5, -3.0, 4.0, -15.0));
        at(t + 32, mc -> shot(mc, "rods_01_all"));
        t += 33;
        for (int i = 0; i < all.length; i++) {
            double x = (i - 3) * 5.0;
            int n = i;
            at(t, mc -> aim(mc, x, -59.35, 0.2, -2.3, 1.2, -3.6));
            at(t + 8, mc -> shot(mc, "rods_02_front_" + n));
            at(t + 9, mc -> aim(mc, x, -59.35, 0.6, 2.4, 1.3, 3.8));
            at(t + 17, mc -> shot(mc, "rods_03_back_" + n));
            t += 18;
        }
        return t;
    }

    /** Turns the head from an eye at (ex, ey, ez) to a place on the first car, in pixels: along x, up from the ground, and back. */
    private static void point(Minecraft mc, double ex, double ey, double ez, double x, double y, double z) {
        Vec3 at = onCar(x, y, z);
        double dx = at.x - ex;
        double dy = at.y - ey;
        double dz = at.z - ez;
        DevShowcase.turnHead(mc, (float) Math.toDegrees(Math.atan2(-dx, dz)), (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
    }

    private static Vec3 onCar(double x, double y, double z) {
        CustomCar car = CARS.getFirst();
        return car.position().add(new Vec3(-x / 16.0, y / 16.0, -z / 16.0).yRot(-car.getYRot() * Mth.DEG_TO_RAD));
    }

    /** One pull of the brush along {@code places} (x, y and z of each), with the eye at a place. */
    private static int pull(int t, Vec3 eye, int ticks, double... places) {
        int n = places.length / 3;
        at(t, mc -> point(mc, eye.x, eye.y, eye.z, places[0], places[1], places[2]));
        at(t + 4, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        for (int i = 0; i <= ticks; i++) {
            double along = i / (double) ticks * (n - 1);
            int a = Math.min(n - 2, (int) along);
            double f = along - a;
            at(t + 6 + i, mc -> {
                double[] p = new double[3];
                for (int k = 0; k < 3; k++) { // (a smooth way through all of them)
                    double p0 = places[Math.max(0, a - 1) * 3 + k];
                    double p1 = places[a * 3 + k];
                    double p2 = places[a * 3 + 3 + k];
                    double p3 = places[Math.min(n - 1, a + 2) * 3 + k];
                    p[k] = 0.5 * (2 * p1 + (p2 - p0) * f + (2 * p0 - 5 * p1 + 4 * p2 - p3) * f * f + (3 * p1 - p0 - 3 * p2 + p3) * f * f * f);
                }
                point(mc, eye.x, eye.y, eye.z, p[0], p[1], p[2]);
            });
        }
        at(t + 9 + ticks, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        return t + 14 + ticks;
    }

    private static void eye(Minecraft mc, Vec3 eye) {
        server(mc, player -> player.teleportTo(player.serverLevel(), eye.x, eye.y - 1.62, eye.z, player.getYRot(), player.getXRot()));
    }

    /** The striping brush: what it says, a few pulls of it, the rag, and the paint box. */
    private static int stripes(int t) {
        t = row(t, 5000, new One[] {One.rod("lead_sled")}, 5.0);
        Vec3 side = new Vec3(-2.6, -59.6, 0.3);
        at(t + 2, mc -> server(mc, player -> {
            ItemStack brush = new ItemStack(ModItems.STRIPING_BRUSH.get());
            brush.set(ModDataComponents.STRIPING.get(), new Dip(0xF6B21B, Line.Sort.ENAMEL, 12, true, false));
            player.getInventory().setItem(player.getInventory().selected, brush);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        }));
        at(t + 3, mc -> {
            mc.options.hideGui = false;
            eye(mc, side);
        });
        at(t + 12, mc -> {
            Vec3 left = onCar(-14.0, 15.0, 0.0);
            ReikoCars.LOGGER.info("Stripes: the left side is at {}, the eye at {}", left, mc.player.getEyePosition());
            point(mc, side.x, side.y, side.z, left.x < 0 ? -14.0 : 14.0, 16.0, 2.0);
        });
        at(t + 20, mc -> shot(mc, "stripes_01_hint"));
        at(t + 21, mc -> server(mc, player -> CARS.getFirst().setStripes(com.reiko.cars.stripe.Stripes.NONE)));
        double s = -14.0;
        t = pull(t + 22, side, 40, s, 11.0, -19, s, 11.5, -8, s, 11.5, 6, s, 11.0, 16, s, 11.5, 24);
        at(t - 14, mc -> ReikoCars.LOGGER.info("Stripes: pulling, {} places", com.reiko.cars.client.stripe.StripeHands.pulling()));
        at(t - 12, mc -> shot(mc, "stripes_02_pulling"));
        t = pull(t, side, 40, s, 9.0, 14, s, 10.0, 6, s, 8.5, 0, s, 6.5, 2, s, 7.0, 6, s, 8.5, 4);
        t = pull(t, side, 30, s, 9.5, -2, s, 8.0, -6, s, 9.5, -11, s, 9.0, -16);
        at(t + 2, mc -> ReikoCars.LOGGER.info("Stripes: {} lines on it, a code of {}", CARS.getFirst().stripes().lines.size(), CARS.getFirst().stripes().code().length()));
        at(t + 3, mc -> mc.options.hideGui = true);
        at(t + 5, mc -> shot(mc, "stripes_03_done"));
        at(t + 6, mc -> {
            mc.options.hideGui = false;
            DevShowcase.turnHead(mc, 0.0F, -80.0F);
        });
        at(t + 10, mc -> com.reiko.cars.stripe.StripingBrushItem.hands.dip(net.minecraft.world.InteractionHand.MAIN_HAND));
        at(t + 14, mc -> shot(mc, "stripes_04_box"));
        at(t + 16, mc -> {
            mc.setScreen(null);
            mc.options.hideGui = true;
            aim(mc, 0.0, -59.35, 0.2, 2.4, 1.0, -3.2);
        });
        at(t + 24, mc -> shot(mc, "stripes_05_other_side"));
        return t + 26;
    }

    /** Writes the outside of each ready-made one to run/stripes, for tools/rods/stripes.py to draw its pinstripes on. */
    private static void outsides(Minecraft mc) {
        java.nio.file.Path folder = mc.gameDirectory.toPath().resolve("stripes");
        List<String> ids = new ArrayList<>(Examples.rods().stream().map(Examples.Wild::id).toList());
        ids.add(CarType.HIGHBOY_FRAME.id());
        ids.add(CarType.LOWRIDER_FRAME.id());
        for (String id : ids) {
            One one = Examples.rods().stream().anyMatch(rod -> rod.id().equals(id)) ? One.rod(id) : One.of(id.equals(CarType.HIGHBOY_FRAME.id()) ? CarType.HIGHBOY_FRAME : CarType.LOWRIDER_FRAME);
            try {
                java.nio.file.Files.createDirectories(folder);
                java.nio.file.Files.writeString(folder.resolve(id + ".txt"), com.reiko.cars.client.custom.CustomLook.outside(one.type, one.build));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(8).split(",")) : List.of();
        int t = 20;
        if (only.isEmpty() || only.contains("cars")) {
            t = cars(t);
        }
        if (only.isEmpty() || only.contains("stripes")) {
            t = stripes(t);
        }
        if (only.contains("outsides")) {
            at(t, DevShowcaseHotRods::outsides);
        }
        at(t + 2, mc -> mc.stop());
    }
}
