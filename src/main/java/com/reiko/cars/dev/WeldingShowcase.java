package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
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
            new Shape("plain_sport", CarType.SPORT_FRAME, 0xF2B21B, 0, 0, null),
            new Shape("plain_roadster", CarType.ROADSTER_FRAME, 0x1F4D36, 0, 0, null),
            new Shape("plain_rod", CarType.HOT_ROD_FRAME, 0xA31D22, 0, 0, null),
            new Shape("plain_compact", CarType.COMPACT_FRAME, 0x2348C9, 0, 0, null),
            new Shape("plain_micro", CarType.MICRO_FRAME, 0xE8E4DA, 0, 0, null),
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
        if (only.isEmpty() || only.contains("shapes") || only.contains("liveries") || !only.contains("riders") && SHAPES.stream().anyMatch(shape -> only.contains(shape.name))) {
            shapes(only);
        }
        if (only.contains("wild")) {
            changed(WILD, only);
        }
        if (only.contains("open")) {
            changed(OPEN, only);
        }
        if (only.contains("lifted")) {
            lifted();
        }
        if (only.contains("riders")) {
            riders(only);
        }
        if (only.contains("tools")) {
            tools();
        }
        if (only.contains("lineup")) {
            lineup();
        }
        if (only.contains("work")) {
            atWork();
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

    /** {@code front}'s front half, welded to {@code rear}'s back half, each in its own color. */
    private static Build cutAndShut(CarType front, int color, CarType rear, int other, int chop, int stretch) {
        Build ahead = com.reiko.cars.welding.Welding.half(front, Examples.of(front).painted(color), Half.FRONT);
        Build behind = com.reiko.cars.welding.Welding.half(rear, Examples.of(rear).painted(other), Half.REAR);
        Metalwork work = new Metalwork(new Form(chop, chop, stretch, Half.WHOLE, front == rear ? null : rear), 0L, 0L);
        FrameKind frame = FrameKind.of(front).shaped(work);
        Build out = ahead;
        for (com.reiko.cars.custom.PartSlot slot : behind.slots()) {
            out = out.has(slot) || !frame.takes(slot, behind.part(slot)) ? out : out.with(slot, behind.get(slot));
        }
        out = out.withWork(work);
        return out.withWork(work.with(Seam.MIDDLE, Seams.indexes(frame, out, Seam.MIDDLE), Metalwork.GOOD));
    }

    /** A few finished cars in a row, two cars made one close up, half a wreck; and what a tooltip and a blueprint say about them. */
    private static void lineup() {
        record One(CarType type, Build build, int color) {
        }
        List<One> cars = List.of(
                new One(CarType.HOT_ROD_FRAME, new Shape("", CarType.HOT_ROD_FRAME, 0x2B1A4F, 4, 0, null).build(), 0x2B1A4F),
                new One(CarType.MICRO_FRAME, new Shape("", CarType.MICRO_FRAME, 0xE8E4DA, 0, 36, null).build(), 0xE8E4DA),
                new One(CarType.MIDSIZE_FRAME, cutAndShut(CarType.MIDSIZE_FRAME, 0xC8A21B, CarType.PICKUP_FRAME, 0x2F6B5A, 0, 0), 0xC8A21B),
                new One(CarType.CRUISER_FRAME, new Shape("", CarType.CRUISER_FRAME, 0x7A1F2B, 5, 12, null).build(), 0x7A1F2B),
                new One(CarType.VAN_FRAME, new Shape("", CarType.VAN_FRAME, 0x4FA39A, 5, 0, null).build(), 0x4FA39A));
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4000);
                player.getInventory().clearContent();
                for (int i = 0; i < cars.size(); i++) {
                    CustomCar car = custom(player.serverLevel(), cars.get(i).type, cars.get(i).build, (i - 2) * -3.4, Math.abs(i - 2) * -0.8, 0.0F);
                    car.setColor(cars.get(i).color);
                    car.setPlate("RKO 427");
                }
                // Halves of two wrecks, somewhere else.
                for (Half half : List.of(Half.FRONT, Half.REAR)) {
                    boolean front = half == Half.FRONT;
                    CarType type = front ? CarType.SPORT_FRAME : CarType.MIDSIZE_FRAME;
                    com.reiko.cars.custom.Wrecks.Wreck wreck = com.reiko.cars.custom.Wrecks.of(type, com.reiko.cars.custom.Wrecks.Kind.JUNKYARD, net.minecraft.util.RandomSource.create(7L));
                    CustomCar car = com.reiko.cars.custom.Wrecks.create(player.serverLevel(), new com.reiko.cars.custom.Wrecks.Wreck(type, com.reiko.cars.welding.Welding.half(type, wreck.build(), half),
                            wreck.frameRust(), wreck.color(), wreck.condition(), wreck.dirt(), 0.0F), new net.minecraft.world.phys.Vec3(front ? 40.0 : 43.2, -60.0, front ? 1.0 : 0.0), front ? 20.0F : -35.0F);
                    player.serverLevel().addFreshEntity(car);
                }
            });
        });
        at(50, mc -> aim(mc, 0.0, -59.4, 0.0, 2.2, 1.7, 6.6));
        at(62, mc -> shot(mc, "weld_lineup_1"));
        at(63, mc -> aim(mc, 0.0, -59.4, -1.0, -2.4, 2.2, -7.6));
        at(72, mc -> shot(mc, "weld_lineup_2"));
        at(73, mc -> aim(mc, 0.0, -59.4, -0.4, -3.0, 0.7, 2.2));
        at(80, mc -> shot(mc, "weld_lineup_3mix"));
        at(81, mc -> aim(mc, 41.6, -59.4, 0.4, 0.6, 1.3, 3.6));
        at(90, mc -> shot(mc, "weld_lineup_4halves"));
        at(91, mc -> server(mc, player -> {
            One one = cars.get(2);
            Metalwork work = one.build.work().withForm(new Form(3, 3, 12, Half.WHOLE, CarType.PICKUP_FRAME));
            CustomCar car = custom(player.serverLevel(), one.type, one.build.withWork(work), 60.0, 0.0, 0.0F);
            car.setColor(one.color);
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.getInventory().setItem(0, com.reiko.cars.custom.BlueprintItem.stack(com.reiko.cars.custom.Blueprint.of(car, "Gearhead")));
            player.getInventory().setItem(20, car.toItem());
        }));
        at(100, mc -> com.reiko.cars.client.custom.BlueprintScreen.open(net.minecraft.world.InteractionHand.MAIN_HAND, null));
        at(112, mc -> shot(mc, "weld_lineup_5blueprint"));
        at(114, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(118, mc -> {
            var screen = (net.minecraft.client.gui.screens.inventory.InventoryScreen) mc.screen; // (the third slot of the second row)
            DevShowcase.hover(mc, screen.getGuiLeft() + 52.0, screen.getGuiTop() + 110.0);
        });
        at(124, mc -> shot(mc, "weld_lineup_6tooltip"));
        at(128, mc -> mc.stop());
    }

    /** Looks at whoever's playing from {@code aside} blocks to their right and {@code ahead} in front, {@code up} over their feet. */
    private static void watch(net.minecraft.client.Minecraft mc, double aside, double ahead, double up) {
        net.minecraft.world.phys.Vec3 way = net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, mc.player.getYRot());
        net.minecraft.world.phys.Vec3 at = mc.player.position().add(way.scale(ahead)).add(new net.minecraft.world.phys.Vec3(-way.z, 0.0, way.x).scale(aside)).add(0.0, up, 0.0);
        net.minecraft.world.phys.Vec3 to = mc.player.position().add(way.scale(0.5)).add(0.0, 1.05, 0.0).subtract(at);
        var eye = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, at.x, at.y, at.z);
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        eye.moveTo(at.x, at.y - eye.getEyeHeight(), at.z, yaw, (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        eye.setYHeadRot(yaw);
        eye.yHeadRotO = yaw;
        mc.setCameraEntity(eye);
    }

    /** Someone at work with each of the tools, seen from close by. */
    private static void atWork() {
        DevShowcase.showHand = true;
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                Build build = Examples.of(CarType.HOT_ROD_FRAME).painted(0xA31D22).withWork(new Metalwork(new Form(4, 4, 0, Half.WHOLE, null), 0L, 0L));
                custom(player.serverLevel(), CarType.HOT_ROD_FRAME, build, 0.0, 0.0, 0.0F).setColor(0xA31D22);
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(ModItems.WELDING_MASK.get()));
            });
        });
        int t = 30;
        for (var tool : List.of(ModItems.ANGLE_GRINDER, ModItems.WELDER)) {
            String name = tool.getId().getPath();
            hold(t, tool.get().getDefaultInstance());
            int state = tool == ModItems.WELDER ? Metalwork.CUT : Metalwork.SOUND;
            work(t, now -> now.with(Seam.MIDDLE, 1, state));
            at(t + 1, mc -> mc.options.hideGui = false);
            stand(t + 2, Seam.MIDDLE, 1, 1.4, 0.4, 0.75);
            at(t + 12, mc -> shot(mc, "weld_work_" + name + "_1own"));
            at(t + 13, mc -> mc.options.hideGui = true);
            at(t + 14, mc -> watch(mc, 1.9, 0.3, 1.5));
            at(t + 18, mc -> shot(mc, "weld_work_" + name + "_2still"));
            press(t + 19, t + 44);
            at(t + 27, mc -> shot(mc, "weld_work_" + name + "_3right"));
            at(t + 28, mc -> watch(mc, -1.5, -1.6, 1.8));
            at(t + 31, mc -> shot(mc, "weld_work_" + name + "_4left"));
            at(t + 32, mc -> {
                mc.setCameraEntity(mc.player);
                mc.options.hideGui = false;
            });
            at(t + 34, mc -> shot(mc, "weld_work_" + name + "_5own"));
            t += 50;
        }
        at(t, mc -> mc.stop());
    }

    /** Someone at the wheel under a lowered roof, from outside and through their own eyes. */
    private static void riders(List<String> only) {
        int t = 20;
        for (String name : List.of("plain", "chop_mid", "chop_rod", "chop_truck", "chop_sport", "plain_sport", "chop_van", "plain_roadster", "plain_rod", "plain_compact",
                "plain_micro")) {
            if (only.size() > 1 && !only.contains(name)) {
                continue;
            }
            Shape shape = SHAPES.stream().filter(one -> one.name.equals(name)).findFirst().orElseThrow();
            double x = t;
            at(t, mc -> {
                mc.options.hideGui = true;
                server(mc, player -> {
                    player.serverLevel().setDayTime(5000);
                    player.getInventory().clearContent();
                    // (With a roof on, whatever it usually has.)
                    Build build = shape.type == CarType.ROADSTER_FRAME ? shape.build().with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_hard"))) : shape.build();
                    CustomCar car = custom(player.serverLevel(), shape.type, build, x, 0.0, 0.0F);
                    car.setColor(shape.color);
                    player.startRiding(car, true);
                });
            });
            for (int i = 0; i < 4; i++) {
                float turn = new float[] {-90.0F, 150.0F, 0.0F, 140.0F}[i];
                float down = i == 3 ? 38.0F : 6.0F;
                CameraType camera = i == 2 ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK;
                at(t + 12 + i * 8, mc -> {
                    mc.options.setCameraType(camera);
                    mc.player.setYRot(turn);
                    mc.player.setXRot(down);
                });
                String view = List.of("side", "front", "own", "above").get(i);
                at(t + 19 + i * 8, mc -> shot(mc, "weld_rider_" + name + "_" + view));
            }
            t += 48;
        }
        at(t + 5, mc -> mc.stop());
    }

    private static void shapes(List<String> only) {
        List<Shape> shapes = SHAPES.stream().filter(shape -> only.isEmpty() || only.contains("shapes") || only.contains("liveries") && !shape.name.contains("a") || only.contains(shape.name)).toList();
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
                    if (only.contains("liveries")) {
                        car.setLivery(new Livery(46, 1, Livery.Stripes.values()[i % 4], Livery.FIRE, Livery.Flames.values()[i % 3], 5, Livery.TwoTone.values()[i % 4]));
                    }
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

    /** Cut cars up on Car Lifts, and with their roofs driven over by a monster truck. */
    private static void lifted() {
        List<Shape> shapes = List.of("chop_rod", "long_mid", "mix_mini_truck", "mix_limo").stream().map(name -> SHAPES.stream().filter(shape -> shape.name.equals(name)).findFirst().orElseThrow()).toList();
        List<Shape> flat = List.of("plain", "chop_mid", "chop_truck", "long_micro").stream().map(name -> SHAPES.stream().filter(shape -> shape.name.equals(name)).findFirst().orElseThrow()).toList();
        var lifts = new com.reiko.cars.lift.CarLiftBlockEntity[shapes.size()];
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < shapes.size(); i++) {
                    lifts[i] = DevShowcase.lift(player.serverLevel(), i * 16, 0);
                    custom(player.serverLevel(), shapes.get(i).type, shapes.get(i).build(), i * 16 + 0.5, 0.5, 180.0F);
                    CustomCar low = custom(player.serverLevel(), flat.get(i).type, flat.get(i).build(), i * 16 + 0.5, 30.5, 0.0F);
                    low.flatten(i == 1 ? 0.45F : 1.0F, null);
                }
            });
        });
        at(40, mc -> server(mc, player -> {
            for (var lift : lifts) {
                lift.press(player);
            }
        }));
        for (int i = 0; i < shapes.size(); i++) {
            double x = i * 16 + 0.5;
            String up = shapes.get(i).name;
            String down = flat.get(i).name;
            int t = 70 + i * 10;
            at(t, mc -> aim(mc, x, -59.5, 30.5, 2.6, 1.0, 3.0));
            at(t + 9, mc -> shot(mc, "weld_flat_" + down));
            at(t + 80, mc -> aim(mc, x, -58.0, 0.5, 4.2, 0.2, 4.6));
            at(t + 89, mc -> shot(mc, "weld_lifted_" + up + "_1"));
            at(t + 120, mc -> aim(mc, x, -58.0, 0.5, -1.4, -1.4, 3.0));
            at(t + 129, mc -> shot(mc, "weld_lifted_" + up + "_2"));
        }
        at(235, mc -> mc.stop());
    }

    // ---- what else goes on them, and what opens ----

    /** A cut car with some other parts on it. */
    private record Changed(String name, CarType type, int color, int chop, int stretch, CarType rear, String parts) {
        Build build() {
            FrameKind frame = FrameKind.of(type).shaped(work());
            Build build = Examples.of(type).painted(color).withWork(work());
            for (String id : parts.split(" ")) {
                CustomPart part = CustomParts.get(id);
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (frame.takes(slot, part)) {
                        build = build.with(slot, Fitted.tight(part).withColor(color));
                    }
                }
            }
            for (int corner = 0; corner < 4; corner++) {
                if (com.reiko.cars.wild.Tracks.covers(build, corner)) {
                    build = build.without(PartSlot.RIMS.get(corner)).without(PartSlot.TIRES.get(corner));
                }
            }
            return build;
        }

        private Metalwork work() {
            return new Metalwork(new Form(chop, chop, stretch, Half.WHOLE, rear), 0L, 0L);
        }
    }

    private static final List<Changed> WILD = List.of(
            new Changed("tank_long", CarType.MIDSIZE_FRAME, 0x4B5320, 0, 24, null, "rollers_tank track_steel"),
            new Changed("tank_mix", CarType.MICRO_FRAME, 0xD9480F, 0, 0, CarType.PICKUP_FRAME, "rollers_sport track_rubber"),
            new Changed("half_rod", CarType.HOT_ROD_FRAME, 0xA31D22, 4, 0, null, "rollers_half track_snow"),
            new Changed("boat_van", CarType.VAN_FRAME, 0xE8E4DA, 5, 12, null, "hull_boat waterdrive_prop"),
            new Changed("float_mix", CarType.CRUISER_FRAME, 0x2A5CAA, 0, 0, CarType.MICRO_FRAME, "hull_pontoons waterdrive_twin"),
            new Changed("jet_wagon", CarType.MIDSIZE_FRAME, 0x202226, 5, 12, null, "rear_wagon jet_turbofan"),
            new Changed("monster_front", CarType.MONSTER_FRAME, 0x4FA61E, 0, 0, CarType.LIMO_FRAME, "rim_forged tire_sport"),
            new Changed("monster_rear", CarType.PICKUP_FRAME, 0x7A1F2B, 5, 0, CarType.MONSTER_FRAME, "rim_forged tire_sport"),
            new Changed("monster_long", CarType.MONSTER_FRAME, 0xF2B21B, 5, 24, null, "roof_hard"),
            new Changed("raft_long", CarType.SPORT_FRAME, 0x2348C9, 3, 36, null, "hull_drums waterdrive_paddle"),
            new Changed("tank_chop", CarType.SPORT_FRAME, 0x80C71F, 3, 8, CarType.MIDSIZE_FRAME, "rollers_tank track_spiked"),
            new Changed("collar_micro", CarType.MICRO_FRAME, 0xF9801D, 3, 0, null, "hull_collar waterdrive_outboard"));

    private static final List<Changed> OPEN = List.of(
            new Changed("two_long", CarType.MICRO_FRAME, 0xE8E4DA, 0, 36, null, "door_plain"),
            new Changed("four_long", CarType.MIDSIZE_FRAME, 0x2A5CAA, 5, 24, null, "rear_notchback sub_quad amp_rack speaker_component"),
            new Changed("scissor", CarType.SPORT_FRAME, 0xF2B21B, 3, 0, null, "hinges_scissor rear_fastback roof_hard sub_twin amp_mono"),
            new Changed("gull_mix", CarType.SPORT_FRAME, 0x2348C9, 3, 4, CarType.MIDSIZE_FRAME, "hinges_gullwing roof_hard"),
            new Changed("fold_long", CarType.CRUISER_FRAME, 0x7A1F2B, 0, 24, null, "roof_folding rear_round"),
            new Changed("fold_chop", CarType.ROADSTER_FRAME, 0x1F4D36, 3, 0, null, "roof_folding"),
            new Changed("hatch_long", CarType.COMPACT_FRAME, 0x5B2A86, 4, 12, null, "rear_fastback sub_wall amp_four roof_sunroof"),
            new Changed("wagon_mix", CarType.CRUISER_FRAME, 0xD96C3F, 4, 0, CarType.COMPACT_FRAME, "rear_wagon sub_tube"),
            new Changed("flip_long", CarType.SPORT_FRAME, 0x202226, 0, 12, null, "roof_flip rear_notchback"),
            new Changed("coach_short", CarType.MICRO_FRAME, 0x80C71F, 3, 4, null, "hinges_coach lights_popup spoiler_active rear_notchback"),
            new Changed("van_long", CarType.VAN_FRAME, 0x3F6B57, 5, 12, null, "rear_panel sub_jukebox"),
            new Changed("van_plain", CarType.VAN_FRAME, 0x3F6B57, 0, 0, null, "rear_panel sub_jukebox"),
            new Changed("fold_mix", CarType.MIDSIZE_FRAME, 0xA31D22, 2, 0, CarType.SPORT_FRAME, "roof_folding hinges_butterfly"));

    private static void changed(List<Changed> all, List<String> only) {
        List<Changed> some = all.stream().filter(car -> only.contains(car.name)).toList();
        List<Changed> cars = some.isEmpty() ? all : some;
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 16.0, (i / 4 - 1) * 18.0};
        List<CustomCar> made = new java.util.ArrayList<>();
        boolean opens = all == OPEN;
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < cars.size(); i++) {
                    double[] at = place.apply(i);
                    made.add(custom(player.serverLevel(), cars.get(i).type, cars.get(i).build(), at[0], at[1], 0.0F));
                }
            });
        });
        int t = 70;
        for (String view : opens ? List.of("0shut", "1front", "2rear") : List.of("1front", "2rear")) {
            if (view.equals("1front") && opens) {
                at(t, mc -> server(mc, player -> made.forEach(car -> {
                    car.setShowing(player, true);
                    for (com.reiko.cars.custom.Leaf.Opens one : com.reiko.cars.custom.Leaf.Opens.ALL) {
                        if (one != com.reiko.cars.custom.Leaf.Opens.CONES) {
                            car.openings().show(one, true);
                        }
                    }
                })));
                // Halfway: the tops while they fold.
                int next = t + 34;
                for (int i = 0; i < cars.size(); i++) {
                    if (cars.get(i).parts.contains("roof_f")) {
                        int n = i;
                        at(next, mc -> look(mc, cars.get(n), place.apply(n), 1.0, 0.0));
                        at(next + 4, mc -> shot(mc, "weld_" + cars.get(n).name + "_half"));
                        next += 5;
                    }
                }
                t += 100;
            }
            for (int i = 0; i < cars.size(); i++) {
                int n = i;
                at(t, mc -> look(mc, cars.get(n), place.apply(n), view.endsWith("rear") ? -1.0 : 1.0, opens ? 0.5 : 0.0));
                at(t + 5, mc -> shot(mc, "weld_" + cars.get(n).name + "_" + view));
                t += 6;
            }
        }
        at(t + 5, mc -> mc.stop());
    }

    private static void look(net.minecraft.client.Minecraft mc, Changed car, double[] at, double side, double up) {
        double far = Math.max(2.6, (car.type.length + car.stretch / 16.0) * 0.85);
        aim(mc, at[0], -60.0 + car.type.height * 0.45, at[1], far * 0.7, far * (0.25 + up * 0.5), side * far * 0.55);
    }
}
