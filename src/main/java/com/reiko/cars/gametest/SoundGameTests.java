package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.ExhaustNote;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.SoundSystem;
import com.reiko.cars.paint.PaintScope;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.sound.EngineSynth;
import com.reiko.cars.sound.EngineVoice;
import com.reiko.cars.sound.EngineVoice.Firing;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Custom cars' sound systems, and what their engines and exhausts sound like. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SoundGameTests {
    private static final String EMPTY = "empty";

    private SoundGameTests() {
    }

    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            build = build.with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part));
        }
        return build;
    }

    private static List<CustomPart> all(PartKind kind) {
        return CustomParts.ALL.stream().filter(part -> part.kind() == kind && !part.isBike() && (!part.isFarm() || kind == PartKind.ENGINE)).toList();
    }

    // ---- sound systems ----

    /** The radio keeps where its bass is turned to, and one from before there was any has it where it usually is. */
    @GameTest(template = EMPTY)
    public static void bassOnTheRadio(GameTestHelper helper) {
        for (int bass = 0; bass <= CarRadio.MAX_VOLUME; bass++) {
            int state = CarRadio.pack(true, 2, 7, bass);
            check(helper, CarRadio.bass(state) == bass && CarRadio.on(state) && CarRadio.source(state) == 2 && CarRadio.volume(state) == 7, "it holds " + bass);
        }
        check(helper, CarRadio.pack(true, 1, 8) == (0x100 | 1 << 4 | 8) && CarRadio.bass(0x118) == CarRadio.USUAL_BASS, "an old save's radio is as it was");
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        for (int i = 0; i < 12; i++) {
            CarRadio.press(car, CarRadio.BUTTON_MORE_BASS);
        }
        check(helper, CarRadio.bass(car.radioState()) == CarRadio.MAX_VOLUME, "it goes to 10");
        for (int i = 0; i < 12; i++) {
            CarRadio.press(car, CarRadio.BUTTON_LESS_BASS);
        }
        CarRadio.press(car, CarRadio.BUTTON_POWER);
        CompoundTag tag = new CompoundTag();
        car.saveWithoutId(tag);
        car.setRadioState(CarRadio.DEFAULT);
        car.load(tag);
        check(helper, CarRadio.bass(car.radioState()) == 0 && CarRadio.on(car.radioState()), "and it's saved");
        car.discard();
        helper.succeed();
    }

    /** What each piece of a sound system's worth, by itself and with the rest. */
    @GameTest(template = EMPTY)
    public static void soundSystems(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.CRUISER_FRAME);
        Build plain = Examples.of(CarType.CRUISER_FRAME).without(PartSlot.SPEAKERS).without(PartSlot.SUBWOOFER).without(PartSlot.AMPLIFIER);
        SoundSystem radio = new BuildStats(frame, plain).sound;
        SoundSystem speakers = new BuildStats(frame, with(plain, "speaker_component")).sound;
        SoundSystem amplified = new BuildStats(frame, with(plain, "speaker_component", "amp_four")).sound;
        SoundSystem weak = new BuildStats(frame, with(plain, "speaker_component", "sub_twin")).sound;
        SoundSystem good = new BuildStats(frame, with(plain, "speaker_component", "sub_twin", "amp_mono")).sound;
        SoundSystem most = new BuildStats(frame, with(plain, "speaker_horn", "sub_wall", "amp_rack")).sound;
        check(helper, !radio.isFitted() && !radio.hasBass() && radio.high() == 1.0 && radio.low() == 0.0, "a radio by itself is as it always was");
        check(helper, speakers.isFitted() && !speakers.hasBass() && speakers.decibels() > radio.decibels(), "better speakers are louder");
        check(helper, amplified.decibels() > speakers.decibels() && amplified.current > 0.0, "an amplifier makes more of them");
        check(helper, weak.hasBass() && good.low() > weak.low() + 0.2 && good.decibels() > weak.decibels() + 10, "a subwoofer needs one: " + weak.decibels() + " " + good.decibels());
        check(helper, most.decibels() >= 140 && most.low() <= 1.0 && good.decibels() < 140, "it takes everything there is to be the loudest: " + most.decibels() + " " + good.decibels());
        check(helper, most.decibels(5, 10) < most.decibels(10, 10) && most.decibels(10, 0) < most.decibels(10, 10) && most.decibels(0, 10) == 0, "the knobs turn it down");
        check(helper, most.bassReach() > most.highReach() && most.bassReach() <= 80.0, "bass goes further: " + most.bassReach());
        for (CustomPart sub : all(PartKind.SUBWOOFER)) {
            for (CustomPart amp : all(PartKind.AMPLIFIER)) {
                SoundSystem system = new BuildStats(frame, with(plain, sub.id(), amp.id())).sound;
                check(helper, system.hasBass() && system.decibels() > radio.decibels() && system.watts() <= amp.stat("watts") + 0.01, sub.id() + " with " + amp.id() + ": " + system.watts());
            }
        }
        check(helper, new BuildStats(frame, with(plain, "sub_wall")).storageRows < new BuildStats(frame, plain).storageRows, "a speaker wall fills the trunk");
        helper.succeed();
    }

    /** Every one of them goes in every car that has a trunk: it's in there when it's shut, and up out of it when it's shown off. */
    @GameTest(template = EMPTY)
    public static void trunksFullOfSpeakers(GameTestHelper helper) {
        Set<String> seen = new HashSet<>();
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isLittle() || type.isFarmFrame()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            check(helper, frame.has(PartSlot.SPEAKERS) && frame.has(PartSlot.MUFFLER), type.id() + " takes speakers and a muffler");
            check(helper, frame.has(PartSlot.SUBWOOFER) == (type != CarType.TRIKE_FRAME) && frame.has(PartSlot.AMPLIFIER) == frame.has(PartSlot.SUBWOOFER), type.id() + "'s trunk");
            if (!frame.has(PartSlot.SUBWOOFER)) {
                continue;
            }
            for (CustomPart rear : all(PartKind.REAR)) {
                if (!frame.takes(PartSlot.REAR_BODY, rear) || rear.stat("duty") > 0.0F || rear.stat("shop") > 0.0F) {
                    continue; // (some only go on a semi, or a bus; and a work truck's has no room)
                }
                if (rear.stat("box") > 0.0F) {
                    Build boxed = Examples.of(type).without(PartSlot.SUBWOOFER).with(PartSlot.REAR_BODY, Fitted.tight(rear));
                    check(helper, Assembly.refusal(frame, boxed, PartSlot.SUBWOOFER, CustomParts.get("sub_twin")) != null, "a " + rear.id() + "'s for living in");
                    continue;
                }
                for (String roof : new String[] {"roof_hard", "no roof"}) {
                    Build body = Examples.of(type).without(PartSlot.ROOF).with(PartSlot.REAR_BODY, Fitted.tight(rear));
                    if (roof.equals("roof_hard")) {
                        body = with(body, roof);
                    }
                    for (String sub : new String[] {"sub_twin", "sub_wall"}) {
                        Layout layout = Layout.of(frame, with(body, sub, "amp_four"));
                        String what = type.id() + " with " + rear.id() + ", " + roof + " and " + sub;
                        float[] shut = box(layout, PartSlot.SUBWOOFER, 0.0F);
                        float[] up = box(layout, PartSlot.SUBWOOFER, 1.0F);
                        check(helper, shut != null && box(layout, PartSlot.AMPLIFIER, 0.0F) != null, "there's a place for them on " + what);
                        check(helper, Math.abs(shut[0]) < frame.width && shut[3] < frame.width, what + ": it's as wide as " + shut[3]);
                        check(helper, shut[2] > frame.bulkhead - 0.5F && shut[5] < frame.tail, what + ": it's in the back, from " + shut[2] + " to " + shut[5] + " of " + frame.tail);
                        check(helper, up[4] > shut[4] + 2.0F && up[4] > frame.deck + 2.5F && up[5] < frame.tail + 3.0F, what + ": it comes up from " + shut[4] + " to " + up[4]);
                        if (sub.equals("sub_wall")) {
                            check(helper, up[4] - up[1] > 2.0F * (shut[4] - shut[1]), what + ": the wall stands up");
                        }
                    }
                    seen.add(rear.id());
                }
            }
        }
        check(helper, seen.size() == 14, "fourteen backs: " + seen);
        helper.succeed();
    }

    /** The smallest and largest x, y and z of what's in {@code slot}, with its trunk {@code open} so far, over how high its body rides; or null if there's nothing. */
    private static float[] box(Layout layout, PartSlot slot, float open) {
        float[] box = null;
        float[] at = new float[3];
        for (Layout.Piece piece : layout.pieces) {
            if (piece.slot != slot) {
                continue;
            }
            for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
                layout.corner(piece, corner / 4, corner % 4, at);
                Vector3f point = new Vector3f(at[0], at[1], at[2]);
                Leaf leaf = layout.leaf(piece, corner / 4);
                if (leaf != null) {
                    Matrix4f pose = leaf.pose(what -> what == Leaf.Opens.TRUNK ? open : 0.0F);
                    if (pose != null) {
                        pose.transformPosition(point);
                    }
                }
                point.y -= layout.rise(at[2]);
                if (box == null) {
                    box = new float[] {point.x, point.y, point.z, point.x, point.y, point.z};
                }
                for (int axis = 0; axis < 3; axis++) {
                    box[axis] = Math.min(box[axis], point.get(axis));
                    box[axis + 3] = Math.max(box[axis + 3], point.get(axis));
                }
            }
        }
        return box;
    }

    /** Showing it off: the trunk opens and the radio plays with nobody in it, till somebody drives off, switches it off or the battery dies. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void showingOff(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
        Build plain = Examples.of(CarType.CRUISER_FRAME).without(PartSlot.SUBWOOFER).without(PartSlot.AMPLIFIER);
        car.setBuild(with(plain, "speaker_paper"));
        car.setCharge(1.0F);
        check(helper, !car.setShowing(player, true) && !car.isShowing(), "there's nothing to show without a subwoofer");
        car.setBuild(with(plain, "speaker_horn", "sub_wall", "amp_rack"));
        check(helper, !car.openings().isOpen(Leaf.Opens.TRUNK) && !car.playsToNobody(), "it's shut to begin with");
        check(helper, car.setShowing(player, true) && car.isShowing() && car.openings().isOpen(Leaf.Opens.TRUNK) && car.playsToNobody(), "it opens");
        check(helper, CarRadio.on(car.radioState()) && car.decibels() > 100, "and plays, at " + car.decibels());
        for (int i = 0; i < 5; i++) {
            CarRadio.press(car, CarRadio.BUTTON_LOUDER);
            CarRadio.press(car, CarRadio.BUTTON_MORE_BASS);
        }
        double before = car.charge();
        helper.runAfterDelay(30, () -> {
            check(helper, car.isShowing() && car.charge() < before, "it goes on, on the battery: " + before + " " + car.charge());
            CarRadio.press(car, CarRadio.BUTTON_POWER);
        });
        helper.runAfterDelay(35, () -> {
            check(helper, !car.isShowing(), "switched off, it shuts");
            check(helper, car.setShowing(player, true), "and on again");
            car.setBuild(car.build().without(PartSlot.SUBWOOFER));
        });
        helper.runAfterDelay(40, () -> {
            check(helper, !car.isShowing(), "with the subwoofer out it's over");
            car.setBuild(with(plain, "sub_wall", "amp_rack"));
            car.setCharge(1.0F);
            check(helper, car.setShowing(player, true), "once more");
            car.setCharge(0.02F);
            CarRadio.press(car, CarRadio.BUTTON_LOUDER);
        });
        helper.runAfterDelay(60, () -> {
            check(helper, !car.isShowing() && !CarRadio.on(car.radioState()), "the battery's had enough");
            check(helper, !car.setShowing(player, true), "and there's no more without it");
            car.discard();
            leave(helper, player);
            helper.succeed();
        });
    }

    /** Enough bass sets off the alarm of a car that's locked, for a little while and not over and over. */
    @GameTest(template = EMPTY)
    public static void bassRattlesAlarms(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
        long now = helper.getLevel().getGameTime();
        CarSignals.rattleAlarm(car);
        check(helper, car.alarmUntil() <= now, "one that's nobody's has none to set off");
        car.setOwner(player);
        car.setLocked(true);
        CarSignals.rattleAlarm(car);
        long until = car.alarmUntil();
        check(helper, until > now && until < now + 200, "it goes off for a few seconds");
        CarSignals.silenceAlarm(car);
        CarSignals.rattleAlarm(car);
        check(helper, !car.alarmOn(), "and then it's used to it");
        car.discard();
        leave(helper, player);
        helper.succeed();
    }

    /** Dye changes the color of what lights up, by itself; and painting the car leaves it. */
    @GameTest(template = EMPTY)
    public static void lightsKeepTheirColor(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
        car.setBuild(with(Examples.of(CarType.CRUISER_FRAME), "speaker_lit", "sub_glass", "amp_tube"));
        for (PartSlot slot : new PartSlot[] {PartSlot.SPEAKERS, PartSlot.SUBWOOFER}) {
            check(helper, Assembly.takesPaint(car.layout(), slot), slot + " takes dye");
            ItemStack dye = new ItemStack(Items.LIGHT_BLUE_DYE);
            check(helper, Assembly.paint(player, car, dye, slot, false), "it's dyed");
        }
        check(helper, !Assembly.takesPaint(car.layout(), PartSlot.AMPLIFIER), "a tube amp glows as it glows");
        int color = car.build().get(PartSlot.SPEAKERS).color();
        Build red = car.build().painted(0xB03A2E);
        check(helper, red.get(PartSlot.SPEAKERS).color() == color && red.get(PartSlot.SUBWOOFER).color() == color && red.get(PartSlot.HOOD).color() == 0xB03A2E,
                "painted all over, they're still that");
        car.discard();
        leave(helper, player);
        helper.succeed();
    }

    // ---- exhausts ----

    private static ExhaustNote note(CarType type, Build build) {
        return new BuildStats(FrameKind.of(type), build).note;
    }

    /** What mufflers and pipes do for how loud it is, and where they go. */
    @GameTest(template = EMPTY)
    public static void mufflers(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.CRUISER_FRAME);
        Build build = Examples.of(CarType.CRUISER_FRAME).without(PartSlot.MUFFLER).without(PartSlot.EXHAUST_TIPS);
        CustomPart can = CustomParts.get("muffler_silencer");
        for (CustomPart exhaust : all(PartKind.EXHAUST)) {
            Build on = with(build, exhaust.id());
            boolean fits = Assembly.refusal(frame, on, PartSlot.MUFFLER, can) == null;
            check(helper, fits == (exhaust.stat("short") <= 0.0F), exhaust.id() + (fits ? " takes" : " refuses") + " a muffler");
            Layout bare = Layout.of(frame, on);
            long cans = bare.pieces.stream().filter(piece -> piece.mesh.part.endsWith("_can")).count();
            check(helper, cans > 0 == exhaust.stat("can") > 0.0F, exhaust.id() + " comes with " + cans);
            check(helper, !bare.pipes().isEmpty(), exhaust.id() + " comes out somewhere");
            if (!fits) {
                continue;
            }
            Layout quiet = Layout.of(frame, with(on, "muffler_silencer"));
            check(helper, quiet.pieces.stream().noneMatch(piece -> piece.mesh.part.endsWith("_can")) && quiet.pieces.stream().anyMatch(piece -> piece.slot == PartSlot.MUFFLER),
                    "one goes on " + exhaust.id() + ", in place of its own");
            float hushed = note(CarType.CRUISER_FRAME, with(on, "muffler_silencer")).loudness;
            float loud = note(CarType.CRUISER_FRAME, with(on, "muffler_delete")).loudness;
            check(helper, hushed < note(CarType.CRUISER_FRAME, on).loudness && hushed < 0.6F * loud, exhaust.id() + ": " + hushed + " to " + loud);
        }
        check(helper, note(CarType.CRUISER_FRAME, with(build, "exhaust_zoomies")).loudness > 1.8F, "zoomies are as loud as it gets");
        // Its packing.
        Build race = with(build, "exhaust_dual", "muffler_race");
        check(helper, note(CarType.CRUISER_FRAME, Dial.PACKING.set(race, 3)).loudness > note(CarType.CRUISER_FRAME, race).loudness
                && note(CarType.CRUISER_FRAME, Dial.PACKING.set(race, -3)).loudness < note(CarType.CRUISER_FRAME, race).loudness, "less packing's louder");
        check(helper, !Dial.PACKING.isOn(with(build, "exhaust_dual", "muffler_chambered")), "there's none in one with chambers");
        // It comes off with what it's on.
        check(helper, frame.needs(PartSlot.MUFFLER).contains(PartSlot.EXHAUST) && Assembly.refusal(frame, build.without(PartSlot.EXHAUST), PartSlot.MUFFLER, can) != null,
                "there has to be an exhaust");
        helper.succeed();
    }

    /** A valve in the exhaust: shut it's quiet, and open it isn't; and it's still open after a save. */
    @GameTest(template = EMPTY)
    public static void exhaustValve(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
        Build build = Examples.of(CarType.CRUISER_FRAME);
        car.setBuild(with(build, "muffler_glasspack"));
        car.turnValve(player);
        check(helper, !car.hasValve() && !car.isValveOpen(), "a glasspack has no valve");
        car.setBuild(with(build, "muffler_valved"));
        float shut = car.note().loudness;
        car.turnValve(player);
        check(helper, car.isValveOpen() && car.note().loudness > shut * 1.4F, "it opens: " + shut + " to " + car.note().loudness);
        car.turnValve(player);
        check(helper, !car.isValveOpen() && car.note().loudness == shut, "and shuts");
        car.setBuild(build.without(PartSlot.ROOF));
        car.discard();
        leave(helper, player);
        helper.succeed();
    }

    /** Every engine there is has a voice that's its own, that goes round without a seam and never too loud; and a motor has none. */
    @GameTest(template = EMPTY)
    public static void engineVoices(GameTestHelper helper) {
        Build base = Examples.of(CarType.CRUISER_FRAME);
        Set<EngineVoice> voices = new HashSet<>();
        for (CustomPart part : all(PartKind.ENGINE)) {
            if (part.isBlock()) {
                continue;
            }
            Build build = base.with(PartSlot.ENGINE, Fitted.tight(part));
            EngineVoice voice = note(CarType.CRUISER_FRAME, build).voice;
            check(helper, (voice == null) == (part.stat("fuel") == 2.0F), part.id() + (voice == null ? " has no voice" : " has one"));
            if (voice == null) {
                continue;
            }
            check(helper, voices.add(voice), part.id() + " doesn't sound like another");
            check(helper, note(CarType.CRUISER_FRAME, build).words() != null, "and there are words for it");
            for (double rpm : new double[] {voice.idle(), (voice.idle() + voice.redline()) / 2.0, voice.redline()}) {
                short[] loop = EngineSynth.loop(voice, rpm);
                double sum = 0.0;
                int most = 0;
                int step = 0;
                for (int i = 0; i < loop.length; i++) {
                    sum += (double) loop[i] * loop[i];
                    most = Math.max(most, Math.abs(loop[i]));
                    step = i == 0 ? 0 : Math.max(step, Math.abs(loop[i] - loop[i - 1]));
                }
                double rms = Math.sqrt(sum / loop.length) / 32768.0;
                check(helper, rms > 0.03 && rms < 0.6, part.id() + " at " + (int) rpm + ": " + rms);
                check(helper, Math.abs(loop[0] - loop[loop.length - 1]) <= step * 1.5 + 200, part.id() + " goes round without a click");
            }
        }
        check(helper, voices.size() >= 10, voices.size() + " of them");
        // What each part's known for.
        Build v8 = with(base.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_v8"))), "exhaust_dual", "muffler_stock");
        check(helper, note(CarType.CRUISER_FRAME, v8).voice.firing() == Firing.V8, "a V8's a V8");
        check(helper, note(CarType.CRUISER_FRAME, with(v8, "muffler_whistler")).voice.whistle() > 0.3 && note(CarType.CRUISER_FRAME, v8).voice.whistle() < 0.1, "a whistle tip whistles");
        check(helper, note(CarType.CRUISER_FRAME, with(v8, "muffler_chambered")).voice.chop() > note(CarType.CRUISER_FRAME, v8).voice.chop(), "a chambered one chops");
        check(helper, note(CarType.CRUISER_FRAME, with(v8, "exhaust_x_pipe")).voice.split() < note(CarType.CRUISER_FRAME, v8).voice.split(), "an X-pipe brings its banks together");
        Fitted built = Examples.engines().getFirst();
        Build cammed = v8.with(PartSlot.ENGINE, built.withInside(with(built.inside(), "cam_race")));
        Build tame = v8.with(PartSlot.ENGINE, built.withInside(with(built.inside(), "cam_stock")));
        check(helper, note(CarType.CRUISER_FRAME, cammed).voice.lope() > note(CarType.CRUISER_FRAME, tame).voice.lope() + 0.2, "a race cam lopes");
        helper.succeed();
    }

    /** Blipping the throttle: only standing still, with the engine running. */
    @GameTest(template = EMPTY)
    public static void revving(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
        car.setBuild(Examples.of(CarType.CRUISER_FRAME));
        car.setOwner(player);
        car.setFuel(1.0E9);
        car.setCharge(1.0F);
        car.setRevving(player, true);
        check(helper, !car.isRevving(), "not with nobody in it");
        CarGameTests.giveKey(player, car);
        player.startRiding(car, true);
        run(helper, () -> leave(helper, player), () -> {
            check(helper, car.isEngineRunning(), "it runs");
            car.setRevving(player, true);
            check(helper, car.isRevving(), "with the engine on");
            car.setRevving(player, false);
            check(helper, !car.isRevving(), "and it stops");
            car.setRevving(player, true);
            car.setBuild(Examples.of(CarType.CRUISER_FRAME).without(PartSlot.EXHAUST).without(PartSlot.EXHAUST_TIPS).without(PartSlot.MUFFLER));
            check(helper, !car.isRevving() || car.canRun(), "or when it can't run");
        });
        car.discard();
        leave(helper, player);
        helper.succeed();
    }
}
