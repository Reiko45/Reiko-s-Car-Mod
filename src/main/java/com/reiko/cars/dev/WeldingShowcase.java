package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.welding.Seams;
import java.util.List;
import net.minecraft.client.CameraType;
import org.jetbrains.annotations.Nullable;

/** DEV ONLY: cars that have been chopped, stretched and made out of two: {@code ./gradlew runClient -Pshowcase=welding:shapes}. */
final class WeldingShowcase {
    private WeldingShowcase() {
    }

    private record Shape(String name, CarType type, int color, int chop, int stretch, @Nullable CarType rear, Half half) {
        Shape(String name, CarType type, int color, int chop, int stretch, @Nullable CarType rear) {
            this(name, type, color, chop, stretch, rear, Half.WHOLE);
        }

        Build build() {
            return Examples.of(type).painted(color).withWork(new Metalwork(new Form(chop, chop, stretch, half, rear), 0L, 0L));
        }
    }

    private static final List<Shape> SHAPES = List.of(
            new Shape("plain", CarType.MIDSIZE_FRAME, 0x2A5CAA, 0, 0, null),
            new Shape("chop_mid", CarType.MIDSIZE_FRAME, 0x2A5CAA, 5, 0, null),
            new Shape("chop_rod", CarType.HOT_ROD_FRAME, 0xA31D22, 4, 0, null),
            new Shape("chop_truck", CarType.PICKUP_FRAME, 0x3F6B57, 5, 0, null),
            new Shape("chop_van", CarType.VAN_FRAME, 0xD96C3F, 5, 0, null),
            new Shape("chop_sport", CarType.SPORT_FRAME, 0xF2B21B, 3, 0, null),
            new Shape("long_mid", CarType.MIDSIZE_FRAME, 0x202226, 0, 24, null),
            new Shape("long_micro", CarType.MICRO_FRAME, 0xE8E4DA, 0, 36, null),
            new Shape("long_truck", CarType.PICKUP_FRAME, 0x7A1F2B, 0, 12, null),
            new Shape("mix_pickup", CarType.MIDSIZE_FRAME, 0x5B2A86, 0, 0, CarType.PICKUP_FRAME),
            new Shape("mix_mini_truck", CarType.MICRO_FRAME, 0xD9480F, 0, 0, CarType.PICKUP_FRAME),
            new Shape("mix_limo", CarType.OFF_ROAD_FRAME, 0x1F4D36, 0, 0, CarType.LIMO_FRAME),
            new Shape("mix_trike", CarType.SPORT_FRAME, 0x2348C9, 0, 0, CarType.TRIKE_FRAME),
            new Shape("mix_buggy", CarType.BUGGY_FRAME, 0x80C71F, 0, 0, CarType.MIDSIZE_FRAME),
            new Shape("half_front", CarType.MIDSIZE_FRAME, 0x2A5CAA, 0, 0, null, Half.FRONT),
            new Shape("half_rear", CarType.PICKUP_FRAME, 0x3F6B57, 0, 0, null, Half.REAR));

    static void script(List<String> only) {
        if (only.isEmpty() || only.contains("shapes") || SHAPES.stream().anyMatch(shape -> only.contains(shape.name))) {
            shapes(only);
        }
        if (only.contains("riders")) {
            riders();
        }
        if (only.contains("tools")) {
            tools();
        }
    }

    // ---- cutting and welding by hand ----

    private static CustomCar mine(net.minecraft.client.Minecraft mc) {
        CustomCar out = null;
        for (net.minecraft.world.entity.Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof CustomCar car && (out == null || car.distanceTo(mc.player) < out.distanceTo(mc.player))) {
                out = car;
            }
        }
        return out;
    }

    private static float[] cell(CustomCar car, Seam seam, int index) {
        for (Seams.Cell cell : Seams.of(car.layout(), seam)) {
            if (cell.index() == index) {
                return cell.bits().getFirst().at(0.5F);
            }
        }
        throw new IllegalStateException(seam + " " + index);
    }

    /** Stands {@code away} blocks out from a bit of a seam, {@code back} along the car, and looks at it. */
    private static void stand(int time, Seam seam, int index, double away, double back, double up) {
        at(time, mc -> {
            CustomCar car = mine(mc);
            float[] bit = cell(car, seam, index);
            net.minecraft.world.phys.Vec3 at = PartPicker.Spot.of(car).toWorld(bit);
            double side = bit[0] < 0.0F ? 1.0 : -1.0; // (the car faces +z: its left is +x)
            aim(mc, at.x, at.y, at.z, side * away, up, back);
        });
    }

    private static void hold(int time, net.minecraft.world.item.ItemStack stack) {
        at(time, mc -> server(mc, player -> player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack.copy())));
    }

    private static void press(int from, int to) {
        at(from, mc -> mc.options.keyUse.setDown(true));
        at(from, mc -> net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey()));
        at(to, mc -> mc.options.keyUse.setDown(false));
    }

    private static void work(int time, java.util.function.UnaryOperator<Metalwork> change) {
        at(time, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(12.0))
                .forEach(car -> car.setBuild(car.build().withWork(change.apply(car.build().work()))))));
    }

    private static void tools() {
        DevShowcase.showHand = true;
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                custom(player.serverLevel(), CarType.MIDSIZE_FRAME, Examples.of(CarType.MIDSIZE_FRAME).painted(0x2A5CAA), 0.0, 0.0, 0.0F).setColor(0x2A5CAA);
            });
        });
        net.minecraft.world.item.ItemStack grinder = new net.minecraft.world.item.ItemStack(ModItems.ANGLE_GRINDER.get());
        net.minecraft.world.item.ItemStack welder = new net.minecraft.world.item.ItemStack(ModItems.WELDER.get());
        hold(30, grinder);
        stand(40, Seam.ROOF, 0, 2.2, 0.9, 0.5);
        at(50, mc -> shot(mc, "weld_tool_1chalk"));
        press(52, 64);
        at(62, mc -> shot(mc, "weld_tool_2cutting"));
        press(70, 96);
        at(100, mc -> shot(mc, "weld_tool_3cut"));
        // The rest of the roof's cut, and it's let down.
        work(102, now -> now.with(Seam.ROOF, List.of(0, 1, 2, 3, 4, 5, 6, 7), Metalwork.CUT));
        at(110, mc -> shot(mc, "weld_tool_4through"));
        press(112, 114);
        press(124, 126);
        press(136, 138);
        at(144, mc -> shot(mc, "weld_tool_5lowered"));
        hold(146, welder);
        stand(148, Seam.ROOF, 0, 1.6, 0.6, 0.4);
        press(156, 172);
        at(170, mc -> shot(mc, "weld_tool_6glare"));
        at(180, mc -> server(mc, player -> player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(ModItems.WELDING_MASK.get()))));
        stand(182, Seam.ROOF, 2, 1.6, 0.6, 0.4);
        press(190, 215);
        at(206, mc -> shot(mc, "weld_tool_7mask"));
        at(222, mc -> shot(mc, "weld_tool_8bead"));
        // Every sort of weld, close up; and someone at work, seen from outside.
        work(224, now -> now.with(Seam.ROOF, List.of(0, 1, 2, 3, 4, 5, 6, 7), Metalwork.PERFECT).with(Seam.MIDDLE, List.of(0, 1, 2, 3, 4, 5, 6, 7), Metalwork.POOR)
                .with(Seam.MIDDLE, 1, Metalwork.FAIR).with(Seam.MIDDLE, 2, Metalwork.GOOD).with(Seam.MIDDLE, 3, Metalwork.PERFECT));
        hold(224, net.minecraft.world.item.ItemStack.EMPTY);
        stand(226, Seam.MIDDLE, 1, 1.5, 0.5, 0.8);
        at(320, mc -> shot(mc, "weld_tool_9welds"));
        stand(321, Seam.ROOF, 2, 1.0, 0.3, 0.25);
        at(328, mc -> shot(mc, "weld_tool_10pillar"));
        work(330, now -> now.with(Seam.MIDDLE, 1, Metalwork.CUT));
        hold(330, welder);
        stand(332, Seam.MIDDLE, 1, 1.3, -0.5, 0.75);
        at(338, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        press(340, 366);
        at(356, mc -> shot(mc, "weld_tool_11outside"));
        at(358, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(364, mc -> shot(mc, "weld_tool_12behind"));
        at(368, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        // Through the middle: pulled apart, and joined again.
        work(370, now -> now.with(Seam.MIDDLE, List.of(0, 1, 2, 3, 4, 5, 6, 7), Metalwork.CUT));
        at(371, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(12.0))
                .forEach(car -> car.setBuild(car.build().without(com.reiko.cars.custom.PartSlot.ROOF_EXTRA)))));
        hold(371, new net.minecraft.world.item.ItemStack(ModItems.BODY_SECTION.get(), 8));
        stand(373, Seam.MIDDLE, 1, 2.6, 1.2, 1.2);
        press(380, 382);
        press(392, 394);
        press(404, 406);
        at(414, mc -> shot(mc, "weld_tool_13longer"));
        hold(415, grinder);
        stand(416, Seam.MIDDLE, 1, 2.6, 1.2, 1.2);
        at(422, mc -> shot(mc, "weld_tool_14apart"));
        press(424, 426);
        at(440, mc -> aim(mc, 0.0, -59.0, 0.0, 6.0, 2.4, -2.0));
        at(450, mc -> shot(mc, "weld_tool_15halves"));
        hold(451, welder);
        at(452, mc -> aim(mc, 0.4, -59.4, 1.4, 3.0, 0.9, -0.3));
        at(462, mc -> shot(mc, "weld_tool_16join"));
        press(463, 465);
        at(480, mc -> shot(mc, "weld_tool_17joined"));
        at(485, mc -> mc.stop());
    }

    /** Someone at the wheel under a lowered roof, from outside and through their own eyes. */
    private static void riders() {
        int t = 20;
        for (String name : List.of("plain", "chop_mid", "chop_rod", "chop_truck", "chop_sport")) {
            Shape shape = SHAPES.stream().filter(one -> one.name.equals(name)).findFirst().orElseThrow();
            double x = t;
            at(t, mc -> {
                mc.options.hideGui = true;
                server(mc, player -> {
                    player.serverLevel().setDayTime(5000);
                    player.getInventory().clearContent();
                    CustomCar car = custom(player.serverLevel(), shape.type, shape.build(), x, 0.0, 0.0F);
                    car.setColor(shape.color);
                    player.startRiding(car, true);
                });
            });
            for (int i = 0; i < 3; i++) {
                float turn = new float[] {-90.0F, 150.0F, 0.0F}[i];
                CameraType camera = i == 2 ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK;
                at(t + 12 + i * 8, mc -> {
                    mc.options.setCameraType(camera);
                    mc.player.setYRot(turn);
                    mc.player.setXRot(6.0F);
                });
                String view = List.of("side", "front", "own").get(i);
                at(t + 18 + i * 8, mc -> shot(mc, "weld_rider_" + name + "_" + view));
            }
            t += 40;
        }
        at(t + 5, mc -> mc.stop());
    }

    private static void shapes(List<String> only) {
        List<Shape> shapes = SHAPES.stream().filter(shape -> only.isEmpty() || only.contains("shapes") || only.contains(shape.name)).toList();
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 16.0, (i / 4 - 1) * 18.0};
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < shapes.size(); i++) {
                    double[] at = place.apply(i);
                    CustomCar car = custom(player.serverLevel(), shapes.get(i).type, shapes.get(i).build(), at[0], at[1], 0.0F);
                    car.setColor(shapes.get(i).color);
                    car.setPlate("RKO 427");
                }
            });
        });
        int t = 70;
        for (String view : List.of("1front", "2rear")) {
            for (int i = 0; i < shapes.size(); i++) {
                Shape shape = shapes.get(i);
                double[] at = place.apply(i);
                double far = Math.max(2.4, (shape.type.length + shape.stretch / 16.0) * 0.85);
                double side = view.endsWith("rear") ? -1.0 : 1.0;
                at(t, mc -> aim(mc, at[0], -60.0 + shape.type.height * 0.45, at[1], far * 0.78, far * 0.28, side * far * 0.62));
                at(t + 8, mc -> shot(mc, "weld_" + shape.name + "_" + view));
                t += 9;
            }
        }
        at(t + 5, mc -> mc.stop());
    }
}
