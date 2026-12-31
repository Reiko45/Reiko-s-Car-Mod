package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.ExhaustNote;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.MufflerPipes;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.guide.BuildSteps;
import com.reiko.cars.mufflers.MufflerDesign;
import com.reiko.cars.mufflers.MufflerDesign.Extra;
import com.reiko.cars.mufflers.MufflerDesign.Finish;
import com.reiko.cars.mufflers.MufflerDesign.Metal;
import com.reiko.cars.mufflers.MufflerDesign.Packing;
import com.reiko.cars.mufflers.MufflerDesign.Room;
import com.reiko.cars.mufflers.MufflerDesign.Shell;
import com.reiko.cars.mufflers.MufflerFlow;
import com.reiko.cars.mufflers.MufflerMenu;
import com.reiko.cars.mufflers.MufflerPreset;
import com.reiko.cars.mufflers.MufflerShapes;
import com.reiko.cars.mufflers.MufflerWork;
import com.reiko.cars.network.MufflerMakingPayload;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.service.Places;
import com.reiko.cars.service.Service;
import com.reiko.cars.service.ServiceWork;
import com.reiko.cars.sound.EngineSynth;
import com.reiko.cars.sound.EngineVoice;
import com.reiko.cars.sound.Muffling;
import com.reiko.cars.sound.Muffling.Kind;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Mufflers somebody's made themselves: drawing them up room by room, making them, what they do to an engine's sound and its power, and packing that burns out. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class MufflerGameTests {
    private static final String EMPTY = "empty";
    private static final CarType TYPE = CarType.CRUISER_FRAME;

    private MufflerGameTests() {
    }

    private static Fitted fitted(MufflerDesign design) {
        return Fitted.tight(CustomParts.get(MufflerDesign.PART).with(design));
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    private static String said(Component no) {
        return no == null ? "" : no.getString();
    }

    /** An ordinary V8 with two pipes, with {@code design} on the end of each. */
    private static Build v8(MufflerDesign design) {
        return Examples.of(TYPE).with(PartSlot.ENGINE, tight("engine_v8")).with(PartSlot.EXHAUST, tight("exhaust_dual")).with(PartSlot.MUFFLER, fitted(design));
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(FrameKind.of(TYPE), build);
    }

    // ---- drawing one up ----

    /** Everything there is to start from can be made, and comes back from its code, from a tag and from the network just as it was; and nonsense is nothing. */
    @GameTest(template = EMPTY)
    public static void everyMufflerToStartFromIsSound(GameTestHelper helper) {
        for (MufflerPreset preset : MufflerPreset.values()) {
            MufflerDesign design = preset.design;
            check(helper, design.isSound(), preset + " can be made: " + design.trouble());
            check(helper, design.equals(MufflerDesign.of(design.code())) && design.equals(MufflerDesign.shared(design.share())) && design.equals(MufflerDesign.shared(" " + design.share() + "\n")), preset + " comes back from " + design.share());
            check(helper, design.share().startsWith("RKU1-") && design.code().startsWith("u"), "and it's plain what that is");
            var tag = MufflerDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
            check(helper, design.equals(MufflerDesign.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()), preset + " is kept");
            ItemStack stack = CustomPartItem.stack(fitted(design));
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, design.equals(CustomPartItem.of(ItemStack.STREAM_CODEC.decode(buf)).design()), preset + " is told as it is");
            check(helper, design.mass() > 1.0F && design.mass() < 30.0F && !design.materials().isEmpty(), preset + " weighs something: " + design.mass());
            check(helper, MufflerPreset.of(design) == preset && MufflerPipes.preset(design.withBore(design.bore())) == preset, preset + " is known again");
        }
        String plain = MufflerDesign.plain().share();
        for (String nonsense : List.of("", "u", "uAAAA", "u????", "RKU1-", "RKU1-AAAAAA", "RKH1-" + plain.substring(5), plain + "A", "u".repeat(500))) {
            check(helper, MufflerDesign.of(nonsense) == null && MufflerDesign.shared(nonsense) == null, "that's nothing: " + nonsense);
        }
        helper.succeed();
    }

    /** Whatever anybody does to one, it's kept in bounds and as it's drawn, it's made right or it says what's wrong, and there's always something to hear. */
    @GameTest(template = EMPTY)
    public static void roomsThatWontDoSaySo(GameTestHelper helper) {
        RandomSource random = RandomSource.create(4L);
        int bad = 0;
        for (int i = 0; i < 1500; i++) {
            MufflerDesign design = MufflerPreset.values()[random.nextInt(MufflerPreset.values().length)].design;
            for (int j = 0; j < 5; j++) {
                int which = random.nextInt(design.rooms().size());
                Room room = design.rooms().get(which);
                design = switch (random.nextInt(9)) {
                    case 0 -> which < design.rooms().size() - 1 ? design.withWall(which, random.nextInt(9) - 4) : design;
                    case 1 -> design.withLength(random.nextInt(50));
                    case 2 -> design.split(which) == null ? design : design.split(which);
                    case 3 -> design.joined(which) == null ? design : design.joined(which);
                    case 4 -> design.withRoom(which, room.as(Kind.values()[random.nextInt(4)]).withTune(random.nextInt(12) - 2));
                    case 5 -> design.withShell(Shell.values()[random.nextInt(3)]);
                    case 6 -> design.withSize(random.nextInt(16), random.nextInt(10));
                    case 7 -> design.withBore(random.nextInt(12) - 1);
                    default -> design.withExtra(Extra.values()[random.nextInt(3)]).withMetal(Metal.values()[random.nextInt(4)]).withFinish(Finish.values()[random.nextInt(Finish.values().length)]).withPacking(Packing.values()[random.nextInt(4)]);
                };
            }
            check(helper, design.isSound() ? design.equals(MufflerDesign.of(design.code())) : MufflerDesign.of(design.code()) == null, "it's kept as it's drawn, if it can be made: " + design + " from " + design.code() + ", " + MufflerDesign.of(design.code()));
            check(helper, design.length() >= MufflerDesign.SHORTEST && design.length() <= MufflerDesign.LONGEST && design.rooms().stream().allMatch(room -> room.length() >= MufflerDesign.LEAST_ROOM && room.tune() >= 0 && room.tune() <= MufflerDesign.TUNES),
                    "in bounds: " + design);
            check(helper, design.wide() >= MufflerDesign.NARROWEST && design.wide() <= MufflerDesign.WIDEST && design.tall() >= MufflerDesign.LOWEST && design.tall() <= MufflerDesign.TALLEST && (design.shell() != Shell.ROUND || design.wide() == design.tall()), "it's a size: " + design);
            bad += design.isSound() ? 0 : 1;
            if (i % 5 == 0) {
                for (int burnt = 0; burnt <= MufflerDesign.STEPS; burnt += MufflerDesign.STEPS) {
                    float quiets = design.quiets(8, 6000.0, burnt);
                    check(helper, quiets > 0.0F && quiets < 45.0F, "it's " + quiets + " dB quieter: " + design);
                }
                check(helper, design.free() > 0.0F && design.free() <= 1.0F && design.deep(0) >= 0.0F && design.rasp(0) <= 1.0F && design.chop() <= 0.85F, "and it sounds like something: " + design);
                double gain = new MufflerFlow(design, 2.5, 1.0).gain(6000.0);
                check(helper, gain >= MufflerFlow.LEAST && gain <= MufflerFlow.MOST, "it's worth so much and no more: " + gain);
            }
        }
        check(helper, bad > 40 && bad < 1000, "some of what's thrown together at random won't do: " + bad);
        helper.succeed();
    }

    // ---- what it does ----

    /** What rooms, holes and packing are for: each does to the sound what somebody would want it for. */
    @GameTest(template = EMPTY)
    public static void roomsMakeTheSound(GameTestHelper helper) {
        // Empty rooms keep in low notes; packing takes the top off; a closed room swallows just the one.
        Muffling empty = MufflerPreset.TWO_ROOM.design.inside(0);
        Muffling packed = MufflerPreset.BULLET.design.inside(0);
        check(helper, packed.keeps(2500.0) > packed.keeps(120.0) + 6.0, "packing's for the top: " + packed.keeps(120.0) + ", " + packed.keeps(2500.0));
        check(helper, empty.keeps(200.0) > packed.keeps(200.0) + 3.0, "an empty room's for the bottom: " + empty.keeps(200.0) + ", " + packed.keeps(200.0));
        MufflerDesign hums = MufflerPreset.DRONE_KILLER.design.withRooms(List.of(new Room(Kind.RESONATOR, 14, 1), new Room(Kind.PACKED, 6, 0)));
        Muffling inside = hums.inside(0);
        double swallows = inside.swallows(inside.rooms().getFirst());
        check(helper, inside.keeps(swallows) > inside.keeps(swallows * 1.35) + 5.0 && inside.keeps(swallows) > inside.keeps(swallows / 1.35) + 5.0, "it swallows " + swallows + " Hz: " + inside.keeps(swallows / 1.35) + ", " + inside.keeps(swallows) + ", " + inside.keeps(swallows * 1.35));
        double before = 0.0;
        for (int tune = 0; tune <= MufflerDesign.TUNES; tune++) { // more holes, a higher note; a longer room, a lower one
            Muffling now = hums.withRoom(0, hums.rooms().getFirst().withTune(tune)).inside(0);
            double note = now.swallows(now.rooms().getFirst());
            check(helper, note > before, "each hole more and it's higher: " + before + " to " + note);
            before = note;
        }
        Muffling longer = hums.withRoom(0, hums.rooms().getFirst().withLength(18)).inside(0);
        check(helper, longer.swallows(longer.rooms().getFirst()) < swallows, "and it's lower with more room");
        // The more there is in it the quieter; and burning out undoes that, a step at a time.
        for (MufflerPreset preset : MufflerPreset.values()) {
            float last = preset.design.quiets(8, 6000.0, 0);
            for (int burnt = 1; burnt <= MufflerDesign.STEPS; burnt++) {
                float now = preset.design.quiets(8, 6000.0, burnt);
                check(helper, preset.design.isPacked() ? now < last : now == last, preset + " with " + burnt + " gone: " + last + " to " + now);
                last = now;
            }
        }
        for (MufflerPreset preset : List.of(MufflerPreset.BULLET, MufflerPreset.SHEEPISH)) { // a thin one wants packing tight, and a fat one loose
            Room room = preset.design.rooms().getFirst();
            float loose = preset.design.withRoom(0, room.withTune(1)).quiets(8, 6000.0, 0);
            float tight = preset.design.withRoom(0, room.withTune(MufflerDesign.TUNES - 1)).quiets(8, 6000.0, 0);
            check(helper, preset == MufflerPreset.BULLET ? tight > loose : loose > tight, preset + " packed loose and tight: " + loose + ", " + tight);
        }
        check(helper, MufflerPreset.LIBRARY.design.quiets(8, 6000.0, 0) >= MufflerMenu.HUSHED && MufflerPreset.RACE.design.quiets(8, 6000.0, 0) < 6.0F, "from hardly a sound to hardly a muffler");
        check(helper, "choppy".equals(MufflerPreset.FOUR_ROOM.design.like(0)) && "raspy".equals(MufflerPreset.RACE.design.like(0)) && "whistling".equals(MufflerPreset.TEAKETTLE.design.like(0)), "and there's a word for each");
        // And it's in the sound that comes out of the car: on every sort of engine, it goes round without a seam, never too loud, and no two alike.
        for (CustomPart engine : MufflerPipes.engines()) {
            short[] last = null;
            for (MufflerPreset preset : List.of(MufflerPreset.LIBRARY, MufflerPreset.TWO_ROOM, MufflerPreset.RACE)) {
                ExhaustNote note = MufflerPipes.tried(engine, CustomParts.get("exhaust_dual"), preset.design, 0);
                EngineVoice voice = note.voice;
                check(helper, voice != null && voice.through() != null && voice.through().equals(preset.design.inside(0)), engine.id() + " goes through " + preset);
                short[] loop = EngineSynth.loop(voice, (voice.idle() + voice.redline()) / 2.0);
                double sum = 0.0;
                int step = 0;
                for (int i = 0; i < loop.length; i++) {
                    sum += (double) loop[i] * loop[i];
                    step = i == 0 ? 0 : Math.max(step, Math.abs(loop[i] - loop[i - 1]));
                }
                double rms = Math.sqrt(sum / loop.length) / 32768.0;
                check(helper, rms > 0.02 && rms < 0.6, engine.id() + " through " + preset + ": " + rms);
                check(helper, Math.abs(loop[0] - loop[loop.length - 1]) <= step * 1.5 + 200, engine.id() + " through " + preset + " goes round without a click");
                check(helper, !java.util.Arrays.equals(loop, last), "it's its own sound");
                last = loop;
            }
        }
        helper.succeed();
    }

    /** On a car: quiet ones are quiet and cost a little, straight ones aren't and don't, a wider pipe's worth it on a big engine, and good work seals better than bad. */
    @GameTest(template = EMPTY)
    public static void mufflersChangeTheCar(GameTestHelper helper) {
        BuildStats library = stats(v8(MufflerPreset.LIBRARY.design));
        BuildStats race = stats(v8(MufflerPreset.RACE.design));
        float bare = stats(v8(MufflerPreset.RACE.design).with(PartSlot.MUFFLER, tight("muffler_delete"))).loudness;
        check(helper, library.loudness < 0.7F && race.loudness > library.loudness * 1.4F && race.loudness < bare, "as loud as they should be: " + library.loudness + ", " + race.loudness + ", with none " + bare);
        check(helper, race.horsepower > library.horsepower, "one's in the way and one isn't: " + library.horsepower + ", " + race.horsepower);
        check(helper, library.note(0) == library.note && library.note(MufflerDesign.STEPS).loudness > library.loudness, "burnt out, it's louder: " + library.loudness + " to " + library.note(MufflerDesign.STEPS).loudness);
        BuildStats narrow = stats(v8(MufflerPreset.BULLET.design.withBore(0)));
        BuildStats wide = stats(v8(MufflerPreset.BULLET.design.withBore(5)));
        check(helper, wide.horsepower > narrow.horsepower * 1.008, "a wide pipe on a big engine: " + narrow.horsepower + " to " + wide.horsepower);
        for (CustomPart engine : MufflerPipes.engines()) {
            for (MufflerPreset preset : MufflerPreset.values()) {
                MufflerDesign ready = MufflerPipes.ready(preset, engine, CustomParts.get("exhaust_dual"), false);
                check(helper, ready.isSound() && MufflerPipes.preset(ready) == preset, preset + " for an " + engine.id());
                double gain = MufflerPipes.flow(ready, engine, CustomParts.get("exhaust_dual"), false).gain(engine.stat("rpm"));
                check(helper, gain > -0.08 && gain <= MufflerFlow.MOST, preset + " on an " + engine.id() + " makes about as much as ever: " + gain);
            }
        }
        // A valve's quiet shut and loud open.
        BuildStats two = stats(v8(MufflerPreset.TWO_FACED.design));
        check(helper, two.openNote.loudness > two.note.loudness * 1.4F && two.openNote.voice.through() == null, "two voices: " + two.note.loudness + ", " + two.openNote.loudness);
        // Rough work leaks.
        Fitted rough = CustomPartItem.fitted(CustomPartItem.withCraft(CustomPartItem.stack(fitted(MufflerPreset.LIBRARY.design)), new com.reiko.cars.custom.Craft(Workmanship.ROUGH, "", "")), 0);
        Fitted fine = CustomPartItem.fitted(CustomPartItem.withCraft(CustomPartItem.stack(fitted(MufflerPreset.LIBRARY.design)), new com.reiko.cars.custom.Craft(Workmanship.MASTERPIECE, "", "")), 0);
        Build build = v8(MufflerPreset.LIBRARY.design);
        check(helper, stats(build.with(PartSlot.MUFFLER, rough)).loudness > stats(build.with(PartSlot.MUFFLER, fine)).loudness, "a bad seam lets it out");
        helper.succeed();
    }

    /** Mufflers in one piece are what they always were. */
    @GameTest(template = EMPTY)
    public static void otherMufflersAreAsTheyWere(GameTestHelper helper) {
        int many = 0;
        for (CustomPart part : CustomParts.ALL) {
            if (part.kind() != PartKind.MUFFLER || part.isHandmade()) {
                continue;
            }
            Build build = v8(MufflerDesign.plain()).with(PartSlot.MUFFLER, Fitted.tight(part));
            BuildStats stats = stats(build);
            check(helper, stats.note.voice.through() == null && Math.abs(stats.note.voice.chop() - part.stat("chop")) < 0.01 && Math.abs(stats.note.voice.open() - part.stat("free")) < 0.01, part.id() + " is all in its numbers: " + stats.note.voice);
            check(helper, !MufflerPipes.isPacked(build) && MufflerPipes.burnt(build, Service.NEW.withPacking(0.0F)) == 0, part.id() + " doesn't burn out");
            many++;
        }
        check(helper, many >= 8, "that many of them: " + many);
        helper.succeed();
    }

    /** One with a room in it for the note its engine drones at is known for it, and the note's quieter for that. */
    @GameTest(template = EMPTY)
    public static void dronesCanBeSwallowed(GameTestHelper helper) {
        Build build = v8(MufflerPreset.DRONE_KILLER.design);
        double drone = MufflerPipes.cruises(build.part(PartSlot.ENGINE));
        MufflerDesign best = null;
        double off = 1.0;
        for (int length = 6; length <= 20; length++) {
            for (int tune = 0; tune <= MufflerDesign.TUNES; tune++) {
                MufflerDesign tried = MufflerPreset.DRONE_KILLER.design.withRooms(List.of(new Room(Kind.RESONATOR, length, tune), new Room(Kind.PACKED, 10, 3)));
                Muffling inside = tried.inside(0);
                double now = Math.abs(inside.swallows(inside.rooms().getFirst()) / drone - 1.0);
                if (now < off) {
                    off = now;
                    best = tried;
                }
            }
        }
        check(helper, best != null && off < 0.05 && MufflerPipes.isTunedToCruise(v8(best)), "there's one for " + drone + " Hz: " + best + ", off by " + off);
        check(helper, !MufflerPipes.isTunedToCruise(v8(MufflerPreset.BULLET.design)) && !MufflerPipes.isTunedToCruise(v8(MufflerPreset.BULLET.design).with(PartSlot.MUFFLER, tight("muffler_stock"))), "a straight one isn't");
        check(helper, best.inside(0).keeps(drone) > MufflerPreset.BULLET.design.inside(0).keeps(drone) + 8.0, "and it's gone: " + best.inside(0).keeps(drone));
        ServerPlayer player = join(helper);
        MufflerDesign tuned = best;
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = CustomCarGameTests.car(helper, TYPE);
            car.setOwner(player);
            car.setBuild(v8(tuned).without(PartSlot.MUFFLER));
            ItemStack held = CustomPartItem.stack(fitted(tuned));
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
            check(helper, Assembly.fit(player, car, held, PartSlot.MUFFLER) && AdvancementGameTests.earned(player, "drone_gone"), "whoever puts that on gets to hear about it");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- making one ----

    /** What somebody who's good at it would do, or whoever {@code down} is, which says for each step whether the button is. */
    private static byte[] make(MufflerDesign design, IntPredicate down) {
        MufflerWork work = new MufflerWork(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver()) {
            int input = (down == null ? work.expert() : down.test(work.steps())) ? MufflerWork.DOWN : 0;
            work.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** Doing it well is worth more than not, there's always an end to it, and it says what was wrong. */
    @GameTest(template = EMPTY)
    public static void careMakesMufflers(GameTestHelper helper) {
        for (MufflerPreset preset : MufflerPreset.values()) {
            for (Metal metal : Metal.values()) {
                MufflerDesign design = preset.design.withMetal(metal);
                byte[] trace = make(design, null);
                MufflerWork good = MufflerWork.of(design, trace);
                check(helper, good.isOver() && good.stage() == MufflerWork.Stage.OVER && trace.length < 1000, preset + " in " + metal + " gets done, in " + trace.length);
                check(helper, good.score() >= 88 && good.verdict().equals("good"), preset + " in " + metal + " by somebody good: " + good.score() + ", " + good.verdict());
                check(helper, MufflerWork.of(design, trace).score() == good.score(), "and it's the same every time");
            }
        }
        MufflerDesign design = MufflerPreset.EVERYDAY.design;
        MufflerWork idle = MufflerWork.of(design, make(design, step -> false));
        check(helper, idle.score() <= 40 && idle.verdict().equals("unfinished"), "doing nothing's no good: " + idle.score() + ", " + idle.verdict());
        MufflerWork leans = MufflerWork.of(design, make(design, step -> true));
        check(helper, leans.score() < 40, "nor's leaning on it: " + leans.score() + ", " + leans.verdict());
        RandomSource random = RandomSource.create(9L);
        for (int every : new int[] {2, 9, 30}) {
            MufflerWork wild = MufflerWork.of(design, make(design, step -> random.nextInt(every) == 0));
            check(helper, wild.score() < 65, "nor banging away: " + wild.score() + ", " + wild.verdict());
        }
        // A beat late with every hole, and the rest done right.
        MufflerWork late = new MufflerWork(design);
        boolean held = false;
        while (!late.isOver()) {
            boolean down = late.stage() == MufflerWork.Stage.PUNCH ? !held && late.hole() < late.holes() && late.gone() + 1 >= late.mark(late.hole()) + 4 : late.expert();
            late.step(down ? MufflerWork.DOWN : 0);
            held = down;
        }
        check(helper, late.verdict().equals("late") && late.score() > 60 && late.score() < 88, "late is late: " + late.score() + ", " + late.verdict());
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, MufflerDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    /** From a drawing to a muffler with a name on it: paid for, given back if it's thought better of, and gone once a hole's been punched. */
    @GameTest(template = EMPTY)
    public static void makesMufflers(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            MufflerDesign design = MufflerPreset.LIBRARY.design;
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.MUFFLER_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            MufflerMenu menu = MufflerMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design);
            check(helper, menu.canMake(design), "that's all it takes");
            MufflerDesign cramped = design.withSize(4, 3).withBore(8);
            check(helper, !cramped.isSound() && !menu.start(cramped, true), "what can't be made isn't");
            menu.act(player, new MufflerMakingPayload(MufflerMakingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, MufflerMakingPayload.of(MufflerMakingPayload.STOP, design));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, MufflerMakingPayload.of(MufflerMakingPayload.USED, design));
            menu.act(player, MufflerMakingPayload.of(MufflerMakingPayload.STOP, design));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been punched is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, null);
            pay(player, design);
            menu.start(design, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50, "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design);
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= 88 && menu.times() == 2 && AdvancementGameTests.earned(player, "pipe_down") && AdvancementGameTests.earned(player, "library_voice")
                    && !AdvancementGameTests.earned(player, "rooms_to_let") && !AdvancementGameTests.earned(player, "baa_humbug"), "as good as an apprentice makes them: " + menu.result());
            for (MufflerDesign next : List.of(MufflerPreset.FOUR_ROOM.design, MufflerPreset.SHEEPISH.design)) {
                player.getInventory().clearContent();
                pay(player, next);
                check(helper, menu.start(next, false), "next");
                menu.done(new byte[0]);
                check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty(), "nobody has to say who made them");
            }
            check(helper, AdvancementGameTests.earned(player, "rooms_to_let") && AdvancementGameTests.earned(player, "baa_humbug"), "empty rooms, and a sheep's worth of wool");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- on a car ----

    /** They go on every exhaust that takes a muffler, lying along the car or standing on end, one for each pipe, and there's a shape for each; and on nothing else. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void mufflersFitWhereMufflersDo(GameTestHelper helper) {
        int on = 0;
        int up = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.MUFFLER) || !frame.has(PartSlot.EXHAUST)) {
                continue;
            }
            for (CustomPart exhaust : CustomParts.ALL) {
                Build bare = Examples.of(type).without(PartSlot.MUFFLER).without(PartSlot.EXHAUST).without(PartSlot.EXHAUST_TIPS);
                if (exhaust.kind() != PartKind.EXHAUST || Assembly.refusal(frame, bare, PartSlot.EXHAUST, Fitted.tight(exhaust)) != null) {
                    continue;
                }
                Build build = bare.with(PartSlot.EXHAUST, Fitted.tight(exhaust));
                Component stock = Assembly.refusal(frame, build, PartSlot.MUFFLER, tight("muffler_stock"));
                for (MufflerPreset preset : List.of(MufflerPreset.LIBRARY, MufflerPreset.BULLET, MufflerPreset.TWO_ROOM)) {
                    Fitted muffler = fitted(preset.design);
                    Component no = Assembly.refusal(frame, build, PartSlot.MUFFLER, muffler);
                    check(helper, (no == null) == (stock == null), type.id() + " with " + exhaust.id() + " takes one as it does any other: " + said(no) + ", " + said(stock));
                    if (no != null) {
                        continue;
                    }
                    List<Layout.Piece> pieces = Layout.of(frame, build.with(PartSlot.MUFFLER, muffler)).pieces(PartSlot.MUFFLER, muffler.part());
                    List<Layout.Piece> plain = Layout.of(frame, build.with(PartSlot.MUFFLER, tight("muffler_stock"))).pieces(PartSlot.MUFFLER, CustomParts.get("muffler_stock"));
                    check(helper, !pieces.isEmpty() && pieces.size() == plain.size() && pieces.stream().allMatch(piece -> piece.mesh.faces > 60), type.id() + " with " + exhaust.id() + " has " + pieces.size() + " of them");
                    PartMesh back = MufflerShapes.of(muffler.part().shape(), MufflerShapes.BACK);
                    up += pieces.getFirst().mesh == back ? 0 : 1;
                    on++;
                }
            }
        }
        check(helper, on > 100 && up > 5, "they go on in that many ways: " + on + ", on end in " + up);
        helper.succeed();
    }

    /** Packing burns out as the car's driven, sooner with something blowing into it, and it's louder by then; and there's putting that right from under the car. */
    @GameTest(template = "yard")
    public static void packingBurnsOut(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        double faults = CarsConfig.get(CarsConfig.FAULTS);
        CarsConfig.FAULTS.set(0.0);
        run(helper, () -> {
            CarsConfig.FAULTS.set(faults);
            leave(helper, player);
        }, () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = (CustomCar) CarGameTests.vehicle(helper, TYPE, 4.5, 12.0);
            car.setOwner(player);
            car.setBuild(v8(MufflerPreset.SHEEPISH.design));
            car.setFuel(car.tankCapacity());
            car.setCharge(1.0F);
            float fresh = car.note().loudness;
            EngineVoice voice = car.note().voice;
            float before = car.service().packing();
            for (int i = 0; i < 2000 && car.service().packing() > 0.5F; i++) {
                car.servicing().tick(20.0, true, false);
            }
            check(helper, before == 1.0F && car.service().packing() <= 0.5F && car.note().loudness > fresh && !car.note().voice.equals(voice), "half gone: " + fresh + " to " + car.note().loudness);
            CustomCar hard = CustomCarGameTests.car(helper, TYPE);
            CustomCar easy = CustomCarGameTests.car(helper, TYPE);
            hard.setUUID(car.getUUID());
            easy.setUUID(car.getUUID());
            hard.setBuild(car.build());
            easy.setBuild(car.build().with(PartSlot.MUFFLER, fitted(MufflerPreset.SHEEPISH.design.withPacking(Packing.BASALT))));
            for (int i = 0; i < 100; i++) {
                hard.servicing().tick(20.0, true, true);
                easy.servicing().tick(20.0, true, false);
            }
            check(helper, hard.service().packing() < easy.service().packing() && easy.service().packing() < 1.0F && easy.service().packing() > 0.9F, "wool's soon gone and stone isn't: " + hard.service().packing() + ", " + easy.service().packing());
            hard.discard();
            easy.discard();
            for (int i = 0; i < 4000 && car.service().packing() > 0.0F; i++) {
                car.servicing().tick(20.0, true, false);
            }
            check(helper, car.service().packing() == 0.0F && MufflerPipes.burnt(car.build(), car.service()) == MufflerDesign.STEPS && car.canRun(), "all gone, and it still goes: " + car.service());
            // It's kept, and goes with the muffler.
            Service is = car.service();
            check(helper, Service.CODEC.parse(NbtOps.INSTANCE, Service.CODEC.encodeStart(NbtOps.INSTANCE, is).getOrThrow()).getOrThrow().equals(is), "saved");
            ByteBuf buffer = Unpooled.buffer();
            Service.STREAM_CODEC.encode(buffer, is);
            check(helper, Service.STREAM_CODEC.decode(buffer).equals(is) && !buffer.isReadable(), "sent");
            CustomCar again = CustomCarGameTests.car(helper, TYPE);
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, again.service().packing() == 0.0F && again.note().loudness == car.note().loudness, "loaded");
            again.discard();
            ItemStack off = Assembly.asItem(car, PartSlot.MUFFLER);
            check(helper, off.getOrDefault(ModDataComponents.SERVICE.get(), Service.NEW).packing() == 0.0F && is.without(PartSlot.MUFFLER).packing() == 1.0F, "it's the muffler that's burnt out, not the car");
            // Somebody lies down under it with an armful.
            Places.Place place = Places.of(car).stream().filter(each -> each.what() == Places.What.MUFFLER).findFirst().orElseThrow(() -> new IllegalStateException("nowhere to pack it"));
            ItemStack packing = new ItemStack(ModItems.MUFFLER_PACKING.get(), 2);
            ServiceWork.Job job = ServiceWork.job(player, car, place, packing);
            check(helper, job.no() == null && job.does() == ServiceWork.Does.REPACK, "that's what it's for: " + said(job.no()));
            var spot = car.spot().toWorld(new float[] {(float) place.at().x, (float) place.at().y, (float) place.at().z});
            double side = car.getBbWidth() / 2.0 + 0.4;
            Vec3 eye = spot.add(spot.x < car.getX() ? -side : side, 0.4, 0.0);
            player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
            player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, spot);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, packing);
            packing.use(player.level(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
            check(helper, player.isUsingItem(), "it's within reach: " + ServiceWork.job(player, packing) + " from " + eye + " to " + spot);
            for (int i = 0; player.isUsingItem() && i < 200 && car.service().packing() < 1.0F; i++) {
                packing.getItem().onUseTick(player.level(), player, packing, 72000 - i);
            }
            player.stopUsingItem();
            check(helper, car.service().packing() == 1.0F && packing.getCount() == 1 && car.note().loudness == fresh && AdvancementGameTests.earned(player, "get_stuffed"), "as quiet as new: " + car.note().loudness);
            check(helper, said(ServiceWork.job(player, car, place, packing).no()).length() > 0, "and it doesn't want any more");
            car.setBuild(v8(MufflerPreset.FOUR_ROOM.design));
            check(helper, Places.of(car).stream().noneMatch(each -> each.what() == Places.What.MUFFLER), "with nothing in it there's nothing to put back");
            car.discard();
        });
        CarsConfig.FAULTS.set(faults);
        leave(helper, player);
        helper.succeed();
    }

    /** The planner has them all, by name, with a pipe that suits the engine; and Your First Build says where one's made. */
    @GameTest(template = EMPTY)
    public static void mufflersArePlannedAndTold(GameTestHelper helper) {
        for (Build build : List.of(v8(MufflerDesign.plain()), Examples.of(TYPE).with(PartSlot.ENGINE, tight("engine_i4")), Examples.of(TYPE).without(PartSlot.ENGINE))) {
            List<CustomPart> ready = Planner.ready(build, PartKind.MUFFLER);
            check(helper, ready.size() == MufflerPreset.values().length && ready.stream().allMatch(part -> part.design() instanceof MufflerDesign design && design.isSound()), "all ten: " + ready.size());
            for (int i = 0; i < ready.size(); i++) {
                check(helper, said(Planner.name(build, ready.get(i))).contains(said(MufflerPreset.values()[i].displayName())), "it's called what it is: " + said(Planner.name(build, ready.get(i))));
            }
        }
        check(helper, BuildSteps.madeAt(CustomPartItem.stack(fitted(MufflerPreset.RACE.design))) != null, "there's a bench for it");
        helper.succeed();
    }

    /** The four finished cars are whole, run, fit in a blueprint, and sound as they're said to. */
    @GameTest(template = EMPTY)
    public static void theCarsWithMufflersAreAllThere(GameTestHelper helper) {
        check(helper, Examples.muffled().size() == 4, "four of them");
        for (Examples.Wild each : Examples.muffled()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, MufflerPipes.of(each.build()) != null && stats.note.voice.through() != null, each.id() + " has its muffler");
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 2 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has it just as it is, in " + plan.code().length() + " letters");
            Build put = Build.EMPTY;
            List<PartSlot> order = new ArrayList<>(each.build().slots());
            order.remove(PartSlot.HOOD);
            order.add(PartSlot.HOOD);
            for (PartSlot slot : order) {
                if (each.build().get(slot) == null) {
                    continue;
                }
                Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + said(no));
                put = put.with(slot, each.build().get(slot));
            }
        }
        List<BuildStats> all = Examples.muffled().stream().map(each -> new BuildStats(FrameKind.of(each.type()), each.build())).toList();
        check(helper, all.getFirst().loudness < 0.72F && said(all.getFirst().note.words()).contains("hushed"), "you'd not know it was on: " + all.getFirst().loudness + ", " + said(all.getFirst().note.words()));
        check(helper, all.get(2).note.voice.whistle() > 0.3 && said(all.get(2).note.words()).contains("whistling"), "the kettle's on: " + said(all.get(2).note.words()));
        check(helper, all.get(3).openNote.loudness > all.get(3).note.loudness * 1.3F, "midnight, and dawn: " + all.get(3).note.loudness + ", " + all.get(3).openNote.loudness);
        helper.succeed();
    }

    private static void words(Component said, List<String> keys) {
        if (said == null) {
            return;
        }
        if (said.getContents() instanceof TranslatableContents contents) {
            keys.add(contents.getKey());
            for (Object arg : contents.getArgs()) {
                if (arg instanceof Component inner) {
                    words(inner, keys);
                }
            }
        }
        said.getSiblings().forEach(each -> words(each, keys));
    }

    /** Everything there is to read has words, and everything there is to use can be made. */
    @GameTest(template = EMPTY)
    public static void mufflersHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.muffler_bench", "block.reikocars.muffler_bench", "item.reikocars.muffler_packing", "jei.reikocars.about.muffler_bench", "jei.reikocars.about.muffler_handmade",
                "jei.reikocars.about.muffler_packing", "service.reikocars.burnt_out", "service.reikocars.part.muffler", "service.reikocars.hud.does.repack", "service.reikocars.job.packing"));
        for (MufflerPreset preset : MufflerPreset.values()) {
            words(preset.displayName(), keys);
            for (Packing packing : Packing.values()) {
                CustomPart part = CustomParts.get(MufflerDesign.PART).with(preset.design.withPacking(packing));
                words(part.displayName(), keys);
                PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
            }
        }
        for (var each : new Enum<?>[][] {Shell.values(), Metal.values(), Finish.values(), Packing.values(), Extra.values()}) {
            String group = each[0].getDeclaringClass().getSimpleName().toLowerCase(Locale.ROOT);
            for (Enum<?> one : each) {
                keys.add("mufflers.reikocars." + group + "." + one.name().toLowerCase(Locale.ROOT));
                keys.add("mufflers.reikocars." + group + "." + one.name().toLowerCase(Locale.ROOT) + ".hint");
            }
        }
        for (Kind kind : Kind.values()) {
            String name = kind.name().toLowerCase(Locale.ROOT);
            keys.add("mufflers.reikocars.room." + name);
            for (String what : List.of("kind." + name, "kind." + name + ".hint", "tune." + name, "tune." + name + ".hint", "tuned." + name)) {
                keys.add("gui.reikocars.mufflers." + what);
            }
        }
        for (String verdict : List.of("good", "late", "missing", "stray", "over", "blows", "hard", "soft", "unfinished")) {
            keys.add("gui.reikocars.mufflers.verdict." + verdict);
        }
        for (String trouble : List.of("bore", "turn")) {
            keys.add("gui.reikocars.mufflers.trouble." + trouble);
        }
        for (String like : List.of("plain", "whistling", "choppy", "raspy", "deep", "open")) {
            keys.add("gui.reikocars.mufflers.like." + like);
        }
        for (Examples.Wild each : Examples.muffled()) {
            keys.add("plan.reikocars.idea." + each.id());
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        for (String id : List.of("muffler_bench", "muffler_packing")) {
            var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id(id));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for " + id);
        }
        check(helper, ModBlocks.MUFFLER_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
