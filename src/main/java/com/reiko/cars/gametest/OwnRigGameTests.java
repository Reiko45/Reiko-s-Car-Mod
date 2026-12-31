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

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void zzLook(GameTestHelper helper) {
        for (CarType nose : FrameDesign.HEAVY_NOSES) {
            for (CarType cabin : FrameDesign.HEAVY_CABINS) {
                for (CarType tail : FrameDesign.HEAVY_NOSES) {
                    FrameDesign shape = plain(nose, cabin, tail);
                    if (shape.nose != nose || shape.cabin != cabin || shape.tail != tail) {
                        continue;
                    }
                    for (FrameTemplate template : LAID) {
                        long start = System.nanoTime();
                        FrameDesign design = template.on(shape);
                        FrameTest test = FrameKind.of(design).test();
                        if (FrameTemplate.LADDER != template && test.faults.isEmpty() && com.reiko.cars.chassis.Drafting.template(design) == template) {
                            continue;
                        }
                        System.out.printf("LOOK %s %s %s %s: j%d t%d tubing %d mass %.0f stiff %.2f strong %.2f sag %.1f guard %.2f %dms %s%n", nose.id(), cabin.id(), tail.id(), template, design.joints.size(), design.tubes.size(),
                                test.tubing, test.mass, test.stiffness, test.strength, test.sag * 1000, test.guard, (System.nanoTime() - start) / 1000000, test.faults.stream().map(f -> f.what() + "" + f.where() + (f.what() == FrameTest.Fault.What.MOUNT ? test.mounts.get(f.where()).what().toString() : "")).toList());
                    }
                }
            }
        }
        helper.succeed();
    }
}
