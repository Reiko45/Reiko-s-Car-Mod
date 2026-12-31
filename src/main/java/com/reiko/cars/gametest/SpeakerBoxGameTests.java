package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.SoundSystem;
import com.reiko.cars.custom.Trunk;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.network.BoxMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.sound.Amplified;
import com.reiko.cars.speaker.BoxChoice;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxMenu;
import com.reiko.cars.speaker.BoxPreset;
import com.reiko.cars.speaker.BoxShapes;
import com.reiko.cars.speaker.BoxThing;
import com.reiko.cars.speaker.BoxTuning;
import com.reiko.cars.speaker.BoxWood;
import com.reiko.cars.speaker.BoxWork;
import com.reiko.cars.speaker.Woofer;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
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

/** Speaker boxes somebody's drawn up and built themselves: what they sound like, how they fit a trunk, making them, and what they do in a car. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SpeakerBoxGameTests {
    private static final String EMPTY = "empty";

    private SpeakerBoxGameTests() {
    }

    private static Fitted fitted(BoxDesign design) {
        return Fitted.tight(CustomParts.get(BoxDesign.PART).with(design));
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    private static String said(Component no) {
        return no == null ? "" : no.getString();
    }

    private static BoxDesign any(RandomSource random) {
        BoxDesign design = BoxDesign.plain();
        for (BoxChoice choice : BoxChoice.values()) {
            if (choice.ordinal() < BoxChoice.LETTER_0.ordinal()) {
                design = design.with(choice, random.nextInt(choice.most + 1));
            }
        }
        design = random.nextBoolean() ? design : design.lettered("No " + random.nextInt(100));
        for (int i = 0; i < design.things().size() && random.nextInt(3) == 0; i++) {
            design = design.moved(i, random.nextInt(60) - 30, random.nextInt(40));
        }
        return random.nextBoolean() ? design : design.named("No. " + random.nextInt(1000) + " é");
    }

    private static List<BoxDesign> some(long seed, int more) {
        RandomSource random = RandomSource.create(seed);
        List<BoxDesign> all = new ArrayList<>(BoxPreset.ALL.stream().map(each -> each.design).toList());
        for (int i = 0; i < more; i++) {
            all.add(any(random));
        }
        return all;
    }

    /** Whatever's picked, it comes back from its code, from a tag and from the network just as it was, there's a shape for it, and it weighs and costs something. */
    @GameTest(template = EMPTY)
    public static void boxesComeBackFromTheirCodes(GameTestHelper helper) {
        check(helper, BoxPreset.ALL.size() == 10 && BoxPreset.ALL.stream().allMatch(each -> each.design.isSound()), "ten to start from, and every one can be made");
        List<BoxDesign> all = some(5L, 60);
        for (BoxDesign design : all) {
            String name = design.code();
            check(helper, name.length() < BoxDesign.LONGEST, "it's not too long to send: " + name.length());
            check(helper, design.equals(BoxDesign.of(name)) && design.equals(BoxDesign.shared(design.share())) && design.equals(BoxDesign.shared("  " + design.share() + "\n")), name + " comes back from " + design.share());
            check(helper, design.things().equals(BoxDesign.of(name).things()), name + " has everything where it was");
            var tag = BoxDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
            check(helper, design.equals(BoxDesign.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()), name + " is kept");
            ItemStack stack = CustomPartItem.stack(fitted(design));
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, design.equals(CustomPartItem.of(ItemStack.STREAM_CODEC.decode(buf)).design()), name + " is told as it is");
            CustomPart part = CustomPartItem.of(stack);
            check(helper, design.mass() > 3.0F && design.mass() < 900.0F && part.value(Grade.STOCK) > 0, name + " weighs something, and is worth something: " + design.mass());
            for (SizedIngredient material : design.materials()) {
                check(helper, material.count() > 0 && material.count() <= 64 && material.getItems().length > 0 && !material.getItems()[0].is(net.minecraft.world.item.Items.BARRIER), name + " is made of things there are");
            }
            PartMesh mesh = PartMesh.of(part.shape(), BoxShapes.MODEL);
            check(helper, mesh.faces > 60 && mesh.faces < 9000, name + " has a shape: " + mesh.faces);
            if (design.isSound()) {
                check(helper, Math.abs(mesh.max[0] - design.wide() / 2.0F) < 0.8F && Math.abs(mesh.max[1] - design.tall()) < 1.6F && mesh.min[2] > -0.8F && mesh.max[2] < design.deep() + 1.6F,
                        name + " is as big as it says: " + Arrays.toString(mesh.min) + " " + Arrays.toString(mesh.max));
            }
        }
        String code = all.getFirst().code();
        for (String nonsense : List.of("", "o", "oo", "oAAAA", "x" + code.substring(1), code.substring(0, code.length() - 4), "RKO1-", "RKO1-AAAAAA", "RKH1-" + all.getFirst().share().substring(5), all.getFirst().share() + "A", "o".repeat(500))) {
            check(helper, BoxDesign.of(nonsense) == null && BoxDesign.shared(nonsense) == null, "that's nothing: " + nonsense);
        }
        BoxDesign named = all.getFirst().named("  Gwen's §4favorite\nbox, the very best of them all ");
        check(helper, named.name.length() <= BoxDesign.LONGEST_NAME && !named.name.contains("§") && !named.name.contains("\n") && named.equals(BoxDesign.of(named.code())), "names are kept short, and plain: " + named.name);
        helper.succeed();
    }

    /** Whatever's on the front of one that can be made has room there; and what hasn't is found out. */
    @GameTest(template = EMPTY)
    public static void everythingOnTheFrontHasRoom(GameTestHelper helper) {
        Set<String> wrong = new HashSet<>();
        int sound = 0;
        for (BoxDesign design : some(11L, 500)) {
            if (!design.isSound()) {
                wrong.add(design.wrong());
                continue;
            }
            sound++;
            for (BoxThing thing : design.things()) {
                float[] half = thing.half(design);
                check(helper, Math.abs(thing.x()) + half[0] <= design.across() / 2.0F + 0.31F && thing.y() - half[1] >= -0.31F && thing.y() + half[1] <= design.faceHigh() + 0.31F, design.code() + " has its " + thing + " on the front");
            }
            check(helper, design.air() > 0.0F && design.tuning().watts > 0, design.code() + " holds air, and takes something");
        }
        check(helper, sound > 20 && wrong.contains("cone_edge") && wrong.contains("cone_close"), "some can be made, and some can't: " + sound + ", " + wrong);
        BoxDesign box = BoxPreset.DAILY_THUNDER.design;
        BoxDesign moved = box.moved(0, box.things().getFirst().x() + 14, box.things().getFirst().y());
        check(helper, !moved.isSound() && moved.isArranged() && moved.culprit() >= 0 && moved.arranged().equals(box), "a speaker that's dragged over the port is in its way, until it's tidied up: " + moved.wrong());
        check(helper, "shallow".equals(BoxPreset.EVERYDAY.design.with(BoxChoice.DEEP, 0).wrong()), "a speaker doesn't go in a box that's too shallow: " + BoxPreset.EVERYDAY.design.with(BoxChoice.DEEP, 0).wrong());
        check(helper, "port_long".equals(box.with(BoxChoice.PORT_LONG, BoxChoice.PORT_LONG.most).wrong()), "nor a port that's longer than there's room for");
        helper.succeed();
    }

    // ---- what they sound like ----

    /** A longer port plays lower, a wider one higher; more air's deeper; thin sides shake, till they're braced; a small port chuffs; and thirty hertz takes something that's made for it. */
    @GameTest(template = EMPTY)
    public static void boxesSoundTheWayTheyreTuned(GameTestHelper helper) {
        BoxDesign ported = BoxPreset.DAILY_THUNDER.design;
        for (float hertz : new float[] {28.0F, 34.0F, 42.0F, 52.0F}) {
            BoxDesign tuned = ported.tuned(hertz);
            check(helper, Math.abs(tuned.tuning().tuned - hertz) < 1.2F, "it's tuned to " + hertz + ": " + tuned.tuning().tuned);
        }
        BoxTuning low = ported.tuned(30.0F).tuning();
        BoxTuning high = ported.tuned(50.0F).tuning();
        check(helper, low.loud(28) > high.loud(28) + 3.0F && high.loud(52) > low.loud(52) + 1.0F, "low for deep, and high for loud: " + low.loud(28) + ", " + high.loud(28) + " and " + low.loud(52) + ", " + high.loud(52));
        check(helper, low.sounds().equals("deep") && !high.sounds().equals("deep"), "and that's what it says: " + low.sounds() + ", " + high.sounds());
        BoxDesign sealed = BoxPreset.EVERYDAY.design;
        BoxTuning small = sealed.sized(sealed.get(BoxChoice.WIDE) - 8, sealed.get(BoxChoice.TALL), sealed.get(BoxChoice.DEEP)).tuning();
        BoxTuning big = sealed.sized(sealed.get(BoxChoice.WIDE) + 20, sealed.get(BoxChoice.TALL) + 6, sealed.get(BoxChoice.DEEP) + 12).tuning();
        check(helper, small.rings > big.rings && small.tuned > big.tuned && small.low >= big.low, "a small one's boomy and a big one goes low: " + small.rings + ", " + big.rings);
        BoxDesign plain = BoxDesign.plain().sized(50, 30, 20).with(BoxChoice.WALL, 0).with(BoxChoice.MODEL, Woofer.COMPETITION.ordinal());
        check(helper, plain.buzzes() > plain.with(BoxChoice.BRACES, 3).buzzes() + 0.1F && plain.gives() > plain.with(BoxChoice.WALL, 2).gives(), "big thin sides rattle, until they're braced: " + plain.buzzes() + ", " + plain.with(BoxChoice.BRACES, 3).buzzes());
        BoxDesign narrow = ported.with(BoxChoice.PORT_WIDE, 0).tuned(38.0F);
        check(helper, narrow.tuning().chuffs() > ported.tuning().chuffs() + 0.3, "a small port whistles: " + narrow.tuning().chuffs() + ", " + ported.tuning().chuffs());
        for (BoxPreset preset : BoxPreset.ALL) {
            BoxTuning tuning = preset.design.tuning();
            double[][] filters = tuning.filters(44_100.0F);
            double most = 0.0;
            for (int hertz = 16; hertz < 160; hertz++) {
                double gets = BoxTuning.passes(filters, hertz, 44_100.0F);
                most = Math.max(most, gets);
                check(helper, gets < 1.02, preset + " makes nothing of its own at " + hertz + ": " + gets);
            }
            check(helper, most > 0.97 && BoxTuning.passes(filters, 8.0, 44_100.0F) < 0.3, preset + " plays, and there's nothing under it: " + most);
            float loudest = 0.0F;
            for (int hertz = 25; hertz < 90; hertz++) {
                loudest = Math.max(loudest, tuning.loud(hertz));
                double heard = 20.0 * Math.log10(BoxTuning.passes(filters, hertz, 44_100.0F) / BoxTuning.passes(filters, 60.0, 44_100.0F));
                check(helper, Math.abs(heard - (tuning.loud(hertz) - tuning.loud(60))) < 0.6, preset + " is heard as it's drawn at " + hertz + ": " + heard + ", " + (tuning.loud(hertz) - tuning.loud(60)));
            }
            check(helper, loudest > 108.0F && loudest < 150.0F, preset + " is about as loud as they are: " + loudest);
        }
        helper.succeed();
    }

    /** How loud a note of {@code hertz} comes out of {@code design}, against whatever goes into it. */
    private static double plays(BoxDesign design, double hertz) {
        Amplified through = Amplified.subwoofer(1, 44_100.0F, design == null ? null : design.tone(0.0F));
        double sum = 0.0;
        short[] in = new short[4410];
        for (int part = 0; part < 12; part++) {
            for (int i = 0; i < in.length; i++) {
                // (One that's always there, for it to set itself by; and the one that's measured.)
                double t = (part * in.length + i) / 44_100.0;
                in[i] = (short) (900.0 * Math.sin(2.0 * Math.PI * hertz * t) + 5000.0 * Math.sin(2.0 * Math.PI * 58.0 * t));
            }
            short[] out = through.play(in);
            if (part >= 4) {
                double sin = 0.0;
                double cos = 0.0;
                for (int i = 0; i < in.length; i++) {
                    double t = (part * in.length + i) / 44_100.0;
                    sin += out[i] * Math.sin(2.0 * Math.PI * hertz * t);
                    cos += out[i] * Math.cos(2.0 * Math.PI * hertz * t);
                }
                sum += Math.hypot(sin, cos) / in.length;
            }
        }
        return sum / 8.0;
    }

    /** What's heard on a car's radio is what it's tuned to: a deep one has more at thirty hertz than a high one does. */
    @GameTest(template = EMPTY)
    public static void theRadioPlaysThroughIt(GameTestHelper helper) {
        BoxDesign box = BoxPreset.LONG_NOTE.design;
        double deep = plays(box.tuned(30.0F), 30.0);
        double high = plays(box.tuned(52.0F), 30.0);
        double sealed = plays(BoxPreset.TIGHT_FIT.design, 30.0);
        check(helper, deep > high * 1.3 && deep > sealed * 1.2, "thirty hertz: " + deep + " through a deep one, " + high + " through a high one, " + sealed + " through a little sealed one");
        FrameKind frame = FrameKind.of(CarType.CRUISER_FRAME);
        Build plain = Examples.loud("parlor_music").build().with(PartSlot.AMPLIFIER, tight("amp_mono"));
        SoundSystem mine = new BuildStats(frame, plain).sound;
        SoundSystem bought = new BuildStats(frame, plain.with(PartSlot.SUBWOOFER, tight("sub_twin"))).sound;
        check(helper, mine.tone() != null && bought.tone() == null && !mine.soundsLike(bought) && mine.soundsLike(new BuildStats(frame, plain).sound), "it has a sound of its own, and a bought one plays anything");
        SoundSystem worse = new BuildStats(frame, plain.with(PartSlot.SUBWOOFER, plain.get(PartSlot.SUBWOOFER).withCraft(new com.reiko.cars.custom.Craft(Workmanship.values()[0], "", "")))).sound;
        check(helper, worse.decibels() < mine.decibels() && worse.tone().buzzes() > mine.tone().buzzes(), "a badly made one isn't as loud, and rattles: " + worse.decibels() + ", " + mine.decibels());
        for (Examples.Wild each : Examples.loud()) {
            int loud = new BuildStats(FrameKind.of(each.type()), each.build()).sound.decibels();
            check(helper, loud >= 120 && loud <= 150, each.id() + " is as loud as it looks: " + loud);
        }
        helper.succeed();
    }

    // ---- in the trunk ----

    private static List<CustomPart> rears(FrameKind frame) {
        return CustomParts.ALL.stream().filter(part -> part.kind() == PartKind.REAR && frame.takes(PartSlot.REAR_BODY, part) && Trunk.isThere(frame, part)).toList();
    }

    private static float[] box(Layout layout, PartSlot slot) {
        float[] box = null;
        float[] at = new float[3];
        for (Layout.Piece piece : layout.pieces) {
            for (int corner = 0; piece.slot == slot && corner < piece.mesh.faces * 4; corner++) {
                layout.corner(piece, corner / 4, corner % 4, at);
                at[1] -= layout.rise(at[2]);
                box = box == null ? new float[] {at[0], at[1], at[2], at[0], at[1], at[2]} : box;
                for (int axis = 0; axis < 3; axis++) {
                    box[axis] = Math.min(box[axis], at[axis]);
                    box[axis + 3] = Math.max(box[axis + 3], at[axis]);
                }
            }
        }
        return box;
    }

    /** In every frame, with every back there is: the biggest one there's room for goes in, with an amplifier next to it that isn't in its way; and one that's any bigger doesn't. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void boxesFitTheTrunk(GameTestHelper helper) {
        int fits = 0;
        BoxDesign like = BoxPreset.EVERYDAY.design;
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isBike()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            for (CustomPart rear : rears(frame)) {
                String what = type.id() + " with " + rear.id();
                Build bare = Examples.of(type).without(PartSlot.SUBWOOFER).without(PartSlot.PUMPS).with(PartSlot.REAR_BODY, Fitted.tight(rear)).with(PartSlot.AMPLIFIER, tight("amp_mono"));
                BoxDesign most = Trunk.fitted(frame, bare, like);
                check(helper, most != null && most.isSound(), "there's room for one in a " + what + ": " + (most == null ? "none" : most.wrong() + " " + Arrays.toString(most.size())));
                Component no = Assembly.refusal(frame, bare, PartSlot.SUBWOOFER, fitted(most));
                check(helper, no == null, what + " takes one that's " + most.across() + " by " + most.high() + " by " + most.back() + ": " + said(no));
                Build build = bare.with(PartSlot.SUBWOOFER, fitted(most));
                for (BoxChoice way : List.of(BoxChoice.WIDE, BoxChoice.TALL, BoxChoice.DEEP)) {
                    BoxDesign more = most.with(way, most.get(way) + 8);
                    if (more.get(way) == most.get(way) + 8) {
                        check(helper, Assembly.refusal(frame, bare, PartSlot.SUBWOOFER, fitted(more)) != null || !more.isSound() || Trunk.leavesRoom(frame, bare, more), what + " has no room for more: " + way);
                    }
                }
                check(helper, Trunk.isSnug(frame, build) && !Trunk.isSnug(frame, bare.with(PartSlot.SUBWOOFER, fitted(like.sized(5, 4, 4)))), what + " is full with it, and not with a little one");
                float[] in = box(Layout.of(frame, build), PartSlot.SUBWOOFER);
                float[] amp = box(Layout.of(frame, build), PartSlot.AMPLIFIER);
                check(helper, in != null && amp != null, "they're both there in a " + what);
                check(helper, in[2] > frame.bulkhead - 0.5F && in[5] < frame.tail + 1.0F && in[3] < frame.width, what + ": it's in the back, " + Arrays.toString(in));
                boolean apart = false;
                for (int axis = 0; axis < 3; axis++) {
                    apart |= amp[axis] > in[axis + 3] - 0.9F || in[axis] > amp[axis + 3] - 0.9F; // (its cones stick out a bit)
                }
                check(helper, apart, what + ": the amplifier isn't in it: " + Arrays.toString(in) + ", " + Arrays.toString(amp));
                fits++;
            }
        }
        check(helper, fits > 200, "there are that many trunks: " + fits);
        FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
        Build sedan = Examples.of(CarType.MIDSIZE_FRAME).without(PartSlot.SUBWOOFER).without(PartSlot.PUMPS).with(PartSlot.REAR_BODY, tight("rear_notchback"));
        check(helper, said(Assembly.refusal(frame, sedan, PartSlot.SUBWOOFER, fitted(BoxPreset.BIG_EIGHTEEN.design))).contains("84") && !Trunk.takes(frame, sedan, BoxPreset.BIG_EIGHTEEN.design), "a sedan has no room for an eighteen, and says how big that is");
        Build wagon = sedan.with(PartSlot.REAR_BODY, tight("rear_wagon")).with(PartSlot.SUBWOOFER, fitted(BoxPreset.BIG_EIGHTEEN.design));
        check(helper, Assembly.refusal(frame, wagon.without(PartSlot.REAR_BODY), PartSlot.REAR_BODY, tight("rear_notchback")) != null, "and the back of a wagon can't be changed for a sedan's with one in there");
        helper.succeed();
    }

    /** One that nearly fills the trunk is something to be proud of. */
    @GameTest(template = EMPTY)
    public static void aTightSqueeze(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
            Build bare = Examples.of(CarType.MIDSIZE_FRAME).without(PartSlot.SUBWOOFER).without(PartSlot.PUMPS).without(PartSlot.AMPLIFIER).with(PartSlot.REAR_BODY, tight("rear_notchback"));
            car.setBuild(bare);
            ItemStack little = CustomPartItem.stack(fitted(BoxPreset.TIGHT_FIT.design));
            check(helper, Assembly.fit(player, car, little, PartSlot.SUBWOOFER) && !AdvancementGameTests.earned(player, "a_tight_squeeze"), "there's room round that");
            car.setBuild(bare);
            ItemStack big = CustomPartItem.stack(fitted(Trunk.biggest(FrameKind.of(CarType.MIDSIZE_FRAME), bare, BoxPreset.TIGHT_FIT.design)));
            check(helper, Assembly.fit(player, car, big, PartSlot.SUBWOOFER) && AdvancementGameTests.earned(player, "a_tight_squeeze"), "and none round this");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- building them ----

    /** What a pair of hands does for {@code design} that shakes that much. */
    private static byte[] make(BoxDesign design, float shaky) {
        BoxWork work = new BoxWork(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && work.steps() < BoxWork.LONGEST) {
            int hand = work.steady(shaky);
            work.step(hand);
            for (int i = 0; i < BoxWork.BYTES; i++) {
                trace.write(hand >> i * 8);
            }
        }
        return trace.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a shaking one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void boxesAreAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(6L);
        for (BoxPreset preset : BoxPreset.ALL) {
            BoxDesign design = preset.design;
            byte[] careful = make(design, 0.0F);
            BoxWork work = BoxWork.of(design, careful);
            check(helper, work.isOver() && work.score() >= 98 && work.verdict().equals("good") && work.steps() < 1500, preset + " with care: " + work + " in " + work.steps());
            check(helper, work.stages().contains(BoxWork.Stage.LEAKS) == (design.kind() == BoxTuning.SEALED) && work.stages().contains(BoxWork.Stage.TUNE) != work.stages().contains(BoxWork.Stage.LEAKS), preset + " is tuned, or it has no leaks");
            BoxWork shaky = BoxWork.of(design, make(design, 0.05F));
            BoxWork worse = BoxWork.of(design, make(design, 0.12F));
            check(helper, shaky.score() < work.score() && worse.score() < shaky.score() - 15 && !worse.verdict().equals("good"), preset + " with shaking hands: " + shaky + ", " + worse);
            byte[] nonsense = new byte[BoxWork.LONGEST * BoxWork.BYTES];
            for (int at = 0; at < nonsense.length; at++) {
                nonsense[at] = (byte) random.nextInt(256);
            }
            check(helper, BoxWork.of(design, nonsense).score() < 60 && BoxWork.of(design, new byte[0]).score() <= 10, preset + " made of just anything: " + BoxWork.of(design, nonsense));
            BoxWork half = BoxWork.of(design, Arrays.copyOf(careful, 60 * BoxWork.BYTES));
            check(helper, half.score() < 40 && half.isUsed(), preset + " left at the start: " + half);
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, BoxDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    /** From a drawing to something with a name on it: paid for, given back if it's thought better of, and gone once it's been cut. */
    @GameTest(template = EMPTY)
    public static void makesSpeakerBoxes(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BoxDesign design = BoxPreset.GLASS_HOUSE.design;
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.SPEAKER_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            BoxMenu menu = BoxMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design);
            check(helper, menu.canMake(design), "that's all it takes");
            BoxDesign bad = design.with(BoxChoice.DEEP, 0);
            check(helper, !bad.isSound() && !menu.start(bad, true), "what can't be made isn't");
            menu.act(player, new BoxMakingPayload(BoxMakingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, BoxMakingPayload.of(BoxMakingPayload.STOP, design));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, BoxMakingPayload.of(BoxMakingPayload.USED, design));
            menu.act(player, BoxMakingPayload.of(BoxMakingPayload.STOP, design));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been cut is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, 0.0F);
            pay(player, design);
            menu.start(design, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50 && !AdvancementGameTests.earned(player, "not_a_whisper"), "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design);
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length / BoxWork.BYTES);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= 95 && menu.times() == 2 && AdvancementGameTests.earned(player, "box_office") && AdvancementGameTests.earned(player, "not_a_whisper") && AdvancementGameTests.earned(player, "nothing_to_hide")
                    && !AdvancementGameTests.earned(player, "felt_not_heard"), "as good as anybody makes them: " + menu.result());
            BoxDesign deep = BoxPreset.BIG_EIGHTEEN.design;
            check(helper, deep.tuning().tuned <= 28.0F, "it's tuned that low: " + deep.tuning().tuned);
            player.getInventory().clearContent();
            pay(player, deep);
            menu.start(deep, false);
            menu.done(new byte[0]);
            check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty() && AdvancementGameTests.earned(player, "felt_not_heard"), "nobody has to say who made it");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The four finished cars are whole, and every part of them goes on. */
    @GameTest(template = EMPTY)
    public static void theCarsToHearComingAreAllThere(GameTestHelper helper) {
        check(helper, Examples.loud().size() == 4, "four of them");
        for (Examples.Wild each : Examples.loud()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            BoxDesign box = BoxDesign.on(each.build());
            check(helper, box != null && box.isSound() && each.build().has(PartSlot.AMPLIFIER), each.id() + " has its box, and something to drive it");
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 2 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has it just as it is, in " + plan.code().length() + " letters");
            Build put = Build.EMPTY;
            List<PartSlot> order = new ArrayList<>(each.build().slots());
            for (PartSlot last : List.of(PartSlot.SUBWOOFER, PartSlot.AMPLIFIER, PartSlot.HOOD)) {
                order.remove(last);
                order.add(last);
            }
            for (PartSlot slot : order) {
                Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + said(no));
                put = put.with(slot, each.build().get(slot));
            }
        }
        helper.succeed();
    }

    private static void words(Component said, List<String> keys) {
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
    public static void boxesHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.speaker_bench", "block.reikocars.speaker_bench", "jei.reikocars.about.speaker_bench", "jei.reikocars.about.sub_handmade", "custom.reikocars.box_too_big"));
        for (BoxDesign design : some(7L, 60)) {
            CustomPart part = CustomParts.get(design.part()).with(design);
            words(part.displayName(), keys);
            words(design.named("").displayName(), keys);
            PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (BoxChoice choice : BoxChoice.values()) {
            for (int i = 0; i <= choice.most; i++) {
                words(choice.says(i), keys);
                if (choice == BoxChoice.MODEL || choice == BoxChoice.KIND) {
                    keys.add("speaker.reikocars." + choice.key() + "." + i + ".hint");
                }
            }
            if (choice.ordinal() <= BoxChoice.LETTER_0.ordinal()) {
                String row = choice == BoxChoice.LETTER_0 ? "letters" : choice.key();
                keys.add("gui.reikocars.speaker.row." + row);
                keys.add("gui.reikocars.speaker.row." + row + ".hint");
            }
        }
        for (BoxWood wood : BoxWood.values()) {
            words(wood.displayName(), keys);
            keys.add("speaker.reikocars.wood." + wood.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (String sound : List.of("one_note", "punchy", "boomy", "deep", "dry", "tight", "thin", "loud", "full")) {
            keys.add("speaker.reikocars.sounds." + sound);
        }
        for (BoxThing.Kind kind : BoxThing.Kind.values()) {
            keys.add("gui.reikocars.speaker.thing." + kind.name().toLowerCase(Locale.ROOT));
        }
        for (String wrong : List.of("cone_edge", "edge", "cone_close", "close", "shallow", "port_long", "cramped")) {
            keys.add("gui.reikocars.speaker.wrong." + wrong);
        }
        for (String verdict : List.of("good", "ragged", "forced", "gaps", "messy", "crooked", "proud", "stripped", "flat", "sharp", "leaky", "smeared", "unfinished")) {
            keys.add("gui.reikocars.speaker.verdict." + verdict);
        }
        for (String key : List.of("figures.size", "figures.sealed", "percent", "round", "slot", "trunk.frame", "tune.hertz", "undo.hint", "again", "back", "carried", "copied", "copy", "copy.hint", "curve.bottoms", "curve.mark", "curve.music", "curve.rattle", "curve.sounds", "curve.wind", "figures.tuned", "fit", "fit.hint", "hear",
                "hear.hint", "hertz", "leave", "look", "look.hint", "make", "name", "name.hint", "no_code", "own", "page.air", "page.box", "page.looks", "page.speakers", "paste", "pasted", "right", "right.hint",
                "row.letters", "row.light.shut", "say.breeze_more", "say.close_more", "say.drip_bad", "say.driving", "say.flush_good", "say.force_bad", "say.glue", "say.gluing", "say.gluing_good", "say.leak_more",
                "say.leaks", "say.listen", "say.proud_more", "say.right_good", "say.saw", "say.saw_in_bad", "say.saw_out_bad", "say.saw_slot", "say.sawing", "say.sawing_good", "say.screws", "say.sharp_bad",
                "say.stopped_good", "say.strip_bad", "say.sunk_bad", "say.thick_bad", "say.thin_more", "say.tune", "say.tuning", "sign.hint", "signed", "skip", "skip.hint", "stage.glue", "stage.leaks", "stage.saw",
                "stage.saw_first", "stage.saw_second", "stage.screws", "stage.tune", "stop", "tab.box", "tab.sound", "tab.trunk", "then", "tidy", "tidy.hint", "trunk.already", "trunk.back", "trunk.behind",
                "trunk.corner", "trunk.done", "trunk.fits.no", "trunk.fits.no_amplifier", "trunk.fits.yes", "trunk.next", "trunk.nothing", "trunk.seats", "trunk.smaller", "tune.listening", "undo", "unsigned")) {
            keys.add("gui.reikocars.speaker." + key);
        }
        for (Examples.Wild each : Examples.loud()) {
            keys.add("plan.reikocars.idea." + each.id());
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        for (String sound : List.of("saw", "glue", "drill", "flush", "strip", "trim", "tone", "hiss", "stop")) {
            check(helper, net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.containsKey(ReikoCars.id("speaker." + sound)), "a sound for " + sound);
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("speaker_bench"));
        check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the bench");
        check(helper, ModBlocks.SPEAKER_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
