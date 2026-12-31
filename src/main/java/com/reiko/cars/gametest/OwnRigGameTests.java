package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Line;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameDesign.Size;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.chassis.FrameTest;
import com.reiko.cars.custom.FrameKind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Big rigs and buses of somebody's own. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class OwnRigGameTests {
    private static final String EMPTY = "empty";
    static final List<FrameTemplate> LAID = List.of(FrameTemplate.LADDER, FrameTemplate.PERIMETER, FrameTemplate.BACKBONE, FrameTemplate.SPACE, FrameTemplate.CAGED);

    private OwnRigGameTests() {
    }

    static FrameDesign plain(CarType nose, CarType cabin, CarType tail) {
        return FrameDesign.of("", Metal.STEEL, FrameDesign.BARE, nose, cabin, tail, false, new int[0], List.of(), List.of());
    }

    private static <T> T any(RandomSource random, List<T> values) {
        return values.get(random.nextInt(values.size()));
    }

    /** A body nobody's drawn any tubes for, made out of any three, and with its sizes and lines any way they can be, or not at all. */
    static FrameDesign shape(RandomSource random, boolean sized) {
        FrameDesign out = plain(any(random, FrameDesign.HEAVY_NOSES), any(random, FrameDesign.HEAVY_CABINS), any(random, FrameDesign.HEAVY_TAILS)).of(any(random, List.of(Metal.values())));
        for (FrameDesign.Measure measure : out.measures()) {
            int[] range = out.range(measure);
            if (sized && random.nextInt(3) > 0) {
                out = out.with(measure, range[0] + random.nextInt(range[1] - range[0] + 1));
            }
        }
        return out;
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void zzLook(GameTestHelper helper) {
        RandomSource random = RandomSource.create(23);
        int[] bad = new int[LAID.size()];
        int[] weak = new int[LAID.size()];
        long[] took = new long[LAID.size()];
        for (com.reiko.cars.custom.Examples.Wild each : com.reiko.cars.custom.Examples.rigs()) {
            FrameTest test = FrameKind.of(each.build().work().form().design()).test();
            System.out.printf("LOOK %s stiff %.0f strong %.2f %s%n", each.id(), test.stiffness, test.strength, test.faults.stream().map(f -> f.what() + "" + f.where()).toList());
        }
        for (int i = 0; i < 80; i++) {
            FrameDesign shape = shape(random, true);
            for (FrameTemplate template : LAID) {
                long start = System.nanoTime();
                FrameDesign design = template.on(shape);
                FrameTest test = FrameKind.of(design).test();
                took[LAID.indexOf(template)] += System.nanoTime() - start;
                weak[LAID.indexOf(template)] += test.faults.isEmpty() ? 0 : 1;
                if (!test.isSound()) {
                    bad[LAID.indexOf(template)]++;
                    System.out.printf("LOOK %d %s %s %s %s %s j%d t%d: %s%n", i, template, shape.nose.id(), shape.cabin.id(), shape.tail.id(), java.util.Arrays.toString(shape.sizes()), design.joints.size(), design.tubes.size(),
                            test.faults.stream().map(f -> f.what() + "" + f.where() + (f.what() == FrameTest.Fault.What.MOUNT ? test.mounts.get(f.where()).what().toString() + test.mounts.get(f.where()).x() + "," + test.mounts.get(f.where()).y() + "," + test.mounts.get(f.where()).z()
                                    : f.where() >= 0 && f.what() != FrameTest.Fault.What.LOOSE ? design.joints.get(design.tubes.get(f.where()).a()) + "-" + design.joints.get(design.tubes.get(f.where()).b()) : "")).toList());
                }
            }
        }
        System.out.println("LOOK bad " + java.util.Arrays.toString(bad) + " weak " + java.util.Arrays.toString(weak) + " ms " + java.util.Arrays.toString(java.util.Arrays.stream(took).map(ns -> ns / 80000000L).toArray()));
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void zzPieces(GameTestHelper helper) {
        for (com.reiko.cars.custom.Examples.Wild each : com.reiko.cars.custom.Examples.rigs()) {
            FrameKind frame = FrameKind.of(each.build().work().form().design());
            System.out.printf("LOOK %s nose %.1f cowl %.1f bulkhead %.1f tail %.1f axles %.1f %.1f doorway %s posts %s%n", each.id(), frame.nose, frame.cowl, frame.bulkhead, frame.tail, frame.frontAxle, frame.rearAxle, "", java.util.Arrays.stream(frame.posts()).map(each2 -> each2[2]).toList());
            for (com.reiko.cars.custom.PartSlot slot : each.build().slots()) {
                com.reiko.cars.custom.CustomPart part = each.build().part(slot);
                if (part == null || !List.of("hood", "door", "roof", "rear", "fender", "windshield", "skirts").stream().anyMatch(part.id()::contains)) {
                    continue;
                }
                for (com.reiko.cars.custom.Layout.Piece piece : com.reiko.cars.custom.Layout.of(frame, each.build()).pieces(slot, part)) {
                    float a = piece.raw(0.0F, 0.0F, piece.mesh.min[2])[2];
                    float b = piece.raw(0.0F, 0.0F, piece.mesh.max[2])[2];
                    System.out.printf("LOOK    %s %s z %.1f to %.1f, y %.1f to %.1f, x %.1f to %.1f%n", slot.id(), part.id(), a, b, piece.raw(0.0F, piece.mesh.min[1], 0.0F)[1], piece.raw(0.0F, piece.mesh.max[1], 0.0F)[1], piece.raw(piece.mesh.min[0], 0.0F, 0.0F)[0], piece.raw(piece.mesh.max[0], 0.0F, 0.0F)[0]);
                }
            }
        }
        helper.succeed();
    }
}
