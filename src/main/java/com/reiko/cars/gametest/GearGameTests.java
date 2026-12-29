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
        for (Examples.Wild each : Examples.geared()) {
            var frame = com.reiko.cars.custom.FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            show(each.id(), stats);
            BuildStats plain = new BuildStats(frame, each.build().without(PartSlot.ENGINE_COMPUTER));
            show(each.id() + " no computer", plain);
            ReikoCars.LOGGER.info("CAL problems " + stats.problems + " strain " + stats.engine.strain + " risk " + stats.engine.risk() + " redline " + stats.engine.redline + " safe " + stats.engine.safeRevs + " tops "
                    + java.util.Arrays.toString(stats.tops) + " fuel " + stats.fuelPerBlock + " vs " + plain.fuelPerBlock);
            for (int i = 1; i <= 8; i++) {
                double rpm = stats.engine.redline * i / 8.0;
                ReikoCars.LOGGER.info(String.format(Locale.ROOT, "CAL   rpm %.0f hp %.0f vs %.0f knock %.2f rich %.1f early %.1f load %.1f", rpm, stats.engine.power(rpm), plain.engine.power(rpm), stats.engine.knockAt(rpm), stats.engine.richAt(rpm), stats.engine.earlyAt(rpm), stats.engine.loadAt(rpm)));
            }
            for (int gear = 1; gear <= stats.box.gears(); gear++) {
                ReikoCars.LOGGER.info("CAL   gear " + gear + " " + stats.train.loads(stats.horsepower, stats.box.steps()[gear - 1], gear).stream().map(l -> l.slot().id() + String.format(Locale.ROOT, " %.2f", l.load())).toList());
            }
        }
        helper.succeed();
    }
}
