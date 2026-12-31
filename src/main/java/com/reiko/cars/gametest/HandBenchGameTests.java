package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.electric.hand.CellDesign;
import com.reiko.cars.electric.hand.CellPreset;
import com.reiko.cars.electric.hand.CoilPreset;
import com.reiko.cars.electric.hand.HandDesign;
import com.reiko.cars.electric.hand.HandWork;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Electric motors wound by hand, batteries rolled, filled and welded, and motorcycles with a pack full of those. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class HandBenchGameTests {
    private static final String EMPTY = "empty";

    private HandBenchGameTests() {
    }

    /** Every design there is to start from. */
    private static List<HandDesign> presets() {
        List<HandDesign> out = new ArrayList<>();
        for (CoilPreset preset : CoilPreset.values()) {
            out.add(preset.design);
        }
        for (CellPreset preset : CellPreset.values()) {
            out.add(preset.design);
        }
        return out;
    }

    /** What somebody practiced does for {@code design}, with a hand that's {@code off} from where it should be. */
    private static byte[] make(HandDesign design, float off) {
        HandWork work = design.work();
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && trace.size() < HandWork.LONGEST) {
            int input = work.practiced();
            if (off != 0.0F && input != HandWork.NEXT) {
                input = HandWork.input((input & HandWork.DOWN) != 0, (input & 127) / (float) HandWork.HIGH + off);
            }
            work.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** Taking care pays, the server says the same as whoever's at it was told, and doing just anything doesn't come to much. */
    @GameTest(template = EMPTY)
    public static void windingAndRollingTakeCare(GameTestHelper helper) {
        for (HandDesign design : presets()) {
            String name = design.displayName().getString();
            byte[] careful = make(design, 0.0F);
            HandWork work = HandWork.of(design, careful);
            ReikoCars.LOGGER.info("[hand] {}: {} in {} steps, {}; rough {} {}", name, work.score(), careful.length, work.verdict(), HandWork.of(design, make(design, 0.2F)).score(), HandWork.of(design, make(design, -0.2F)).score());
            check(helper, work.score() >= 90 && work.isOver() && work.verdict().equals("good") && careful.length < 1500, name + " with care: " + work.score() + " in " + careful.length + ", " + work.verdict());
            check(helper, HandWork.of(design, careful).score() == work.score(), "the same again");
            byte[] nonsense = new byte[HandWork.LONGEST * 2];
            for (int i = 0; i < nonsense.length; i++) {
                nonsense[i] = (byte) (i * 7919 >> 3);
            }
            check(helper, HandWork.of(design, nonsense).score() < 60, "just anything's no good for " + name + ": " + HandWork.of(design, nonsense).score());
            check(helper, HandWork.of(design, new byte[0]).score() <= 30, "and nothing at all is worse: " + HandWork.of(design, new byte[0]).score());
        }
        check(helper, CellDesign.PLAIN.isSound(), "sound");
        helper.succeed();
    }
}
