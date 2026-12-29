package com.reiko.cars.gametest;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.gears.Cases;
import java.util.Locale;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class GearGameTests {
    private static CustomPart part(String id) { return CustomParts.get(id); }

    private static void show(String what, BuildStats s) {
        ReikoCars.LOGGER.info(String.format(Locale.ROOT, "CAL %-44s hp %4.0f pass %6.0f wheel %4.0f top %.3f gearSp %.3f powSp %.3f acc %.4f fuel %.0f by %s run %s", what, s.horsepower, Math.min(9999, s.passes), s.wheelPower, s.topSpeed, s.gearSpeed, s.powerSpeed, s.acceleration, s.fuelPerBlock, s.limitedBy, s.canRun()));
    }

    @GameTest(template = "empty")
    public static void gearsCalibrate(GameTestHelper helper) {
        for (String id : new String[] {"compact_frame", "roadster_frame", "long_nose_frame"}) {
            var type = java.util.Arrays.stream(com.reiko.cars.car.CarType.values()).filter(t -> t.id().equals(id)).findFirst().orElse(null);
            if (type == null) { ReikoCars.LOGGER.info("CAL none " + id); continue; }
            String example = id;
            Build build = Examples.of(type);
            var frame = com.reiko.cars.custom.FrameKind.of(type);
            show(example + " manual5", new BuildStats(frame, build.with(PartSlot.TRANSMISSION, Fitted.tight(part("transmission_manual5")))));
            show(example + " seq", new BuildStats(frame, build.with(PartSlot.TRANSMISSION, Fitted.tight(part("transmission_sequential")))));
            Fitted five = Cases.with(part("gearcase_5"), Grade.STOCK, part("clutch_twin"), part("pressureplate_race"));
            Fitted dog = Cases.with(part("gearcase_dog"), Grade.STOCK, part("clutch_twin"), part("pressureplate_race"), part("synchro_dog"), part("gear_straight"), part("gearbearings_ceramic"));
            Fitted heavy = Cases.with(part("gearcase_heavy"), Grade.STOCK, part("clutch_twin"), part("pressureplate_race"));
            for (int teeth = 7; teeth <= 17; teeth += 2) {
                Fitted axle = Cases.cut(Cases.with(part("axlehousing_iron"), Grade.STOCK), teeth);
                show(example + " five " + teeth, new BuildStats(frame, build.with(PartSlot.TRANSMISSION, five).with(PartSlot.DIFFERENTIAL, axle)));
                show(example + " dog " + teeth, new BuildStats(frame, build.with(PartSlot.TRANSMISSION, dog).with(PartSlot.DIFFERENTIAL, axle)));
                show(example + " heavy " + teeth, new BuildStats(frame, build.with(PartSlot.TRANSMISSION, heavy).with(PartSlot.DIFFERENTIAL, axle)));
            }
        }
        helper.succeed();
    }
}
