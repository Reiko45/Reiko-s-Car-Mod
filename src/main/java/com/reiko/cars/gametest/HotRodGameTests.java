package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Stance;
import com.reiko.cars.radio.CarRadio;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Hot rods and lowriders: their frames and parts, pumps in the trunk, and lines painted by hand. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class HotRodGameTests {
    private static final String EMPTY = "empty";

    private HotRodGameTests() {
    }

    private static Fitted part(String id) {
        return Fitted.tight(CustomParts.get(id));
    }

    /** The ready-made ones all run, with nothing the matter with them. */
    @GameTest(template = EMPTY)
    public static void hotRodExamplesRun(GameTestHelper helper) {
        List<Examples.Wild> all = new java.util.ArrayList<>(Examples.rods());
        for (CarType type : new CarType[] {CarType.HIGHBOY_FRAME, CarType.LOWRIDER_FRAME}) {
            all.add(new Examples.Wild(type.id(), type, Examples.color(type), Examples.of(type), com.reiko.cars.wiring.Wiring.NONE));
        }
        for (Examples.Wild rod : all) {
            BuildStats stats = new BuildStats(FrameKind.of(rod.type()), rod.build());
            String line = "%s: class %s, %.0f hp, %.0f kg, top %.2f".formatted(rod.id(), stats.letter(), stats.horsepower, stats.mass, stats.topSpeed);
            com.mojang.logging.LogUtils.getLogger().info(line);
            check(helper, stats.canRun() && stats.problems.isEmpty(), line + " " + stats.problems);
            FrameKind frame = FrameKind.of(rod.type()).shaped(rod.build().work());
            for (PartSlot slot : rod.build().slots()) {
                check(helper, frame.takes(slot, rod.build().part(slot)), rod.id() + " takes no " + rod.build().part(slot).id());
            }
        }
        helper.succeed();
    }

    /** More pumps throw it higher, one on the next, and higher the more there are. */
    @GameTest(template = EMPTY)
    public static void pumpsHopHigher(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.LOWRIDER_FRAME);
        Build plain = Examples.of(CarType.LOWRIDER_FRAME).without(PartSlot.PUMPS);
        float last = 0.0F;
        for (String pumps : new String[] {null, "pumps_double", "pumps_quad", "pumps_show"}) {
            BuildStats stats = new BuildStats(frame, pumps == null ? plain : plain.with(PartSlot.PUMPS, part(pumps)));
            Stance stance = new Stance();
            stance.fit(frame, stats.front, stats.back, stats.punch);
            for (int i = 0; i < 40; i++) {
                stance.tick();
            }
            float top = 0.0F;
            for (int hop = 0; hop < 8; hop++) {
                stance.hop(Stance.FRONT, stance.nextHop(hop > 0));
                int ticks = 0;
                do {
                    stance.tick();
                    top = Math.max(top, stance.wheelUp(0, 1.0F));
                } while (!stance.canHop() && ++ticks < 100);
            }
            check(helper, top > last * 1.15F && top > 8.0F && top < 48.0F, pumps + " throws its front wheels up " + top + ", after " + last);
            check(helper, pumps == null ? stats.pumpThirst == 1.0F : stats.pumpThirst > 1.2F, pumps + " drinks " + stats.pumpThirst);
            last = top;
        }
        helper.succeed();
    }

    /** What a trunk's long enough for: pumps behind a subwoofer in some, and one or the other in most. */
    @GameTest(template = EMPTY)
    public static void pumpsShareTheTrunk(GameTestHelper helper) {
        int both = 0;
        int either = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isBike() || type.name().contains("TRAILER")) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build plain = Examples.of(type);
            for (PartSlot slot : List.of(PartSlot.PUMPS, PartSlot.SUBWOOFER)) {
                plain = plain.without(slot);
            }
            if (!frame.has(PartSlot.PUMPS)) {
                check(helper, !frame.has(PartSlot.SUBWOOFER), type.id() + " has a trunk, and should take pumps");
                continue;
            }
            Fitted pumps = part("pumps_quad");
            Fitted sub = part("sub_single");
            check(helper, !frame.places("pumps_" + plain.part(PartSlot.REAR_BODY).id()).isEmpty(), type.id() + " has nowhere for them");
            check(helper, Assembly.refusal(frame, plain, PartSlot.PUMPS, pumps) == null, type.id() + " takes pumps");
            boolean first = Assembly.refusal(frame, plain.with(PartSlot.PUMPS, pumps), PartSlot.SUBWOOFER, sub) == null;
            boolean then = Assembly.refusal(frame, plain.with(PartSlot.SUBWOOFER, sub), PartSlot.PUMPS, pumps) == null;
            check(helper, first == then, type.id() + ": whichever goes in first");
            both += first ? 1 : 0;
            either += first ? 0 : 1;
        }
        check(helper, both > 0 && either > 0, both + " take both, " + either + " one");
        helper.succeed();
    }

    /** Pumps are worth opening the trunk for, and don't play anything. */
    @GameTest(template = EMPTY)
    public static void pumpsAreShownOff(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = CustomCarGameTests.car(helper, CarType.LOWRIDER_FRAME);
        car.setBuild(Examples.of(CarType.LOWRIDER_FRAME));
        car.setCharge(1.0F);
        check(helper, car.setShowing(player, true) && car.openings().isOpen(Leaf.Opens.TRUNK), "it opens");
        check(helper, !car.playsToNobody() && !CarRadio.on(car.radioState()), "in silence");
        helper.runAfterDelay(20, () -> {
            check(helper, car.isShowing(), "and stays open");
            check(helper, car.setShowing(player, false) && !car.isShowing(), "till it's shut");
            car.discard();
            leave(helper, player);
            helper.succeed();
        });
    }

    /** An ornament goes on any nose that isn't flat, and needs one. */
    @GameTest(template = EMPTY)
    public static void ornamentsNeedANose(GameTestHelper helper) {
        List<CustomPart> all = CustomParts.of(PartKind.ORNAMENT);
        check(helper, all.size() == 9, "there are nine: " + all.size());
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isBike() || type.name().contains("TRAILER")) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build plain = Examples.of(type).without(PartSlot.ORNAMENT);
            boolean flat = frame.places("ornament").isEmpty();
            check(helper, frame.has(PartSlot.ORNAMENT) != flat, type.id() + (flat ? " has nowhere for one" : " has somewhere for one"));
            if (!flat) {
                check(helper, Assembly.refusal(frame, plain, PartSlot.ORNAMENT, part("ornament_ram")) == null, type.id() + " takes one");
                check(helper, frame.needs(PartSlot.ORNAMENT).contains(PartSlot.FRONT_END), type.id() + " needs a front for it");
            }
        }
        helper.succeed();
    }
}
