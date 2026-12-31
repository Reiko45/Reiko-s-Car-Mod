package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.bodykit.Dial;
import com.reiko.cars.bodykit.Fill;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.KitDesign.What;
import com.reiko.cars.bodykit.KitMenu;
import com.reiko.cars.bodykit.KitPreset;
import com.reiko.cars.bodykit.KitShapes;
import com.reiko.cars.bodykit.KitThing;
import com.reiko.cars.bodykit.KitWork;
import com.reiko.cars.bodykit.Rivets;
import com.reiko.cars.bodykit.Skin;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.composite.Moldable;
import com.reiko.cars.custom.Assembly;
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
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.custom.Wrecks;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.network.KitMakingPayload;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.TrailerType;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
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

/** Grilles, bumpers and spoilers people have drawn themselves: drawing them, making them, and what they do for a car. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class BodyKitGameTests {
    private static final String EMPTY = "empty";

    private BodyKitGameTests() {
    }

    private static CustomPart part(KitDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    private static Fitted fitted(KitPreset preset) {
        return Fitted.tight(part(preset.design));
    }

    private static <T> T any(T[] all, RandomSource random) {
        return all[random.nextInt(all.length)];
    }

    private static int between(RandomSource random, int least, int most) {
        return least + random.nextInt(most - least + 1);
    }

    /** One with anything at all to it. */
    private static KitDesign any(What what, RandomSource random) {
        KitDesign.Draft on = new KitDesign.Draft(what).named("MY KIT 2000 and more".substring(0, random.nextInt(20)));
        for (Dial dial : Dial.values()) {
            on.set(dial, random.nextInt(dial.count));
        }
        for (int i = 0; i < KitDesign.HANDLES; i++) {
            on.top[i] = random.nextInt(64);
            on.bottom[i] = random.nextInt(64);
            on.out[i] = random.nextInt(16);
        }
        on.own(any(Outline.Preset.values(), random).outline);
        for (int i = random.nextInt(8); i > 0; i--) {
            KitThing.Kind kind = any(KitThing.Kind.values(), random);
            on.put(new KitThing(kind, between(random, -96, 96), random.nextInt(64), between(random, kind.leastW, kind.mostW), between(random, kind.leastH, kind.mostH), random.nextInt(Math.max(1, kind.shapes())),
                    random.nextInt(Math.max(1, kind.styles())), any(Skin.values(), random), random.nextBoolean(), between(random, -7, 7)));
        }
        for (int i = what == What.GRILLE ? random.nextInt(8) : 0; i > 0; i--) {
            on.bar(between(random, -96, 96), random.nextInt(64), between(random, -96, 96), random.nextInt(64), between(random, 1, 8), random.nextBoolean());
        }
        return on.done();
    }

    private static List<Layout.Piece> pieces(FrameKind frame, Build build, PartSlot slot) {
        return Layout.of(frame, build).pieces(slot, build.get(slot));
    }

    /** Everywhere there's a place for one: which front, which back or which size of car. */
    private static List<String> models(What what) {
        TreeSet<String> out = new TreeSet<>();
        for (CarType type : CustomCarGameTests.frames()) {
            FrameKind frame = FrameKind.of(type);
            if (frame.takes(what.slot, CustomParts.get(what.part))) {
                out.add(frame.places(what.slot.id()).getFirst().model());
            }
        }
        return List.copyOf(out);
    }

    // ---- drawing them ----

    /** What's been drawn comes back the same out of a code, a save and a packet, and nonsense isn't a grille. */
    @GameTest(template = EMPTY)
    public static void bodyKitCodesComeBack(GameTestHelper helper) {
        RandomSource random = RandomSource.create(8L);
        for (int i = 0; i < 240; i++) {
            KitDesign design = any(any(What.values(), random), random);
            check(helper, design.equals(KitDesign.of(design.code())), "the same: " + design + " by " + design.code());
            check(helper, design.equals(KitDesign.shared(design.share())) && design.share().startsWith("RKY1-"), "to a friend as well: " + design.share());
            check(helper, design.equals(design.draft().done()), "and drawn up again as it was");
            String text = design.share();
            int at = 5 + random.nextInt(text.length() - 5);
            String wrong = text.substring(0, at) + (text.charAt(at) == 'A' ? 'B' : 'A') + text.substring(at + 1);
            check(helper, KitDesign.shared(wrong) == null, "a letter wrong and it's not one: " + wrong);
            if (i < 40) {
                ItemStack stack = CustomPartItem.stack(Fitted.tight(part(design)).withColor(0x123456));
                var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
                ItemStack saved = ItemStack.CODEC.encodeStart(ops, stack).flatMap(tag -> ItemStack.CODEC.parse(ops, tag)).getOrThrow();
                check(helper, design.equals(CustomPartItem.of(saved).design()) && CustomPartItem.fitted(saved, 0).equals(CustomPartItem.fitted(stack, 0)), "it's kept, and so is its color");
                Build build = Examples.of(CarType.MIDSIZE_FRAME).with(design.what.slot, Fitted.tight(part(design)));
                RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
                Build.STREAM_CODEC.encode(buf, build);
                check(helper, Build.STREAM_CODEC.decode(buf).equals(build), "and told to everybody");
            }
        }
        for (String no : List.of("", "y", "y!!!!", "yAAAA", "y________", "dAAAAAAA", KitPreset.STREET.design.code() + "AAAAAAAAAAAAAAAAAAAA")) {
            check(helper, KitDesign.of(no) == null, "not one: " + no);
        }
        check(helper, KitDesign.shared("RKI1-AAAA") == null, "nor's somebody else's code");
        // A grille's drawing isn't a bumper's, whoever says so.
        check(helper, CustomParts.get(What.FRONT_BUMPER.part).with(KitPreset.KIDNEYS.design).design() instanceof KitDesign other && other.what == What.FRONT_BUMPER, "each is what it is");
        helper.succeed();
    }

    /** All there are to start from can be made as they are; and a lamp that hangs in thin air can't. */
    @GameTest(template = EMPTY)
    public static void bodyKitsStartOutWhole(GameTestHelper helper) {
        for (What what : What.values()) {
            check(helper, KitPreset.of(what).size() >= 6, "enough of them for " + what);
        }
        for (KitPreset preset : KitPreset.values()) {
            KitDesign design = preset.design;
            check(helper, design.isWhole(), preset + " is as it should be: " + (design.trouble() == null ? "" : design.trouble().getString()));
            check(helper, !design.materials().isEmpty() && design.materials().stream().allMatch(each -> each.count() >= 1 && each.count() <= 24) && design.code().length() < 400,
                    preset + "'s made of something, but not too much: " + design.materials());
            check(helper, KitPreset.of(design) == preset, "and it's itself");
            KitDesign no = design.draft().put(KitThing.of(KitThing.Kind.LAMP, 0, 2)).done();
            check(helper, !design.what.isBumper() || !no.isWhole() && no.misplaced().cardinality() == 1, preset + " has nothing up there to put a lamp in");
        }
        helper.succeed();
    }

    // ---- what they're like ----

    /** Whatever's drawn, its shape is whole on every car there is: nothing's nowhere, and nothing's too big, or too much to draw. */
    @GameTest(template = EMPTY)
    public static void bodyKitsHaveShapes(GameTestHelper helper) {
        RandomSource random = RandomSource.create(4L);
        for (What what : What.values()) {
            List<String> models = models(what);
            check(helper, models.size() >= 8 && models.contains(KitShapes.model(what)), what + " goes on " + models);
            List<KitDesign> all = new ArrayList<>();
            KitPreset.of(what).forEach(each -> all.add(each.design));
            for (int i = 0; i < 6; i++) {
                all.add(any(what, random));
            }
            for (String model : models) {
                check(helper, KitShapes.goesOn(what, model), "there's room for " + what + " on " + model);
                for (KitDesign design : all) {
                    PartMesh mesh = PartMesh.of(part(design).shape(), model);
                    check(helper, mesh.isMade() && mesh.faces >= 6 && mesh.faces < 5000, design + " on " + model + " has " + mesh.faces + " faces");
                    for (int axis = 0; axis < 3; axis++) {
                        check(helper, Float.isFinite(mesh.min[axis]) && Float.isFinite(mesh.max[axis]) && mesh.max[axis] - mesh.min[axis] > 0.2F && mesh.max[axis] - mesh.min[axis] < 48.0F,
                                design + " on " + model + " is " + mesh.min[axis] + " to " + mesh.max[axis] + " along " + axis);
                    }
                    for (float each : mesh.corners) {
                        check(helper, Float.isFinite(each), design + " on " + model + " is all there");
                    }
                }
            }
            for (KitDesign design : all) {
                PartMesh board = PartMesh.of(part(design).shape(), KitShapes.BOARD);
                check(helper, board.isMade() && board.faces >= 6, design + " is on the board");
            }
        }
        helper.succeed();
    }

    /** What's drawn makes a difference, and the right way: air gets in through what's open, thick metal's heavy and strong, and a wing presses harder the steeper it is, up to a point. */
    @GameTest(template = EMPTY)
    public static void bodyKitsDoWhatTheyLookLike(GameTestHelper helper) {
        RandomSource random = RandomSource.create(9L);
        for (int i = 0; i < 300; i++) {
            KitDesign design = any(any(What.values(), random), random);
            CustomPart part = part(design);
            check(helper, part.mass() > 0.3F && part.mass() < 90.0F, design + " weighs " + part.mass());
            check(helper, Math.abs(part.stat("cool")) <= 0.121F && part.stat("drag") >= -0.021F && part.stat("drag") <= 0.081F && part.stat("armor") >= 0.0F && part.stat("armor") <= 0.261F
                    && part.stat("press") >= 0.0F && part.stat("press") <= 0.121F, design + " isn't magic: " + part.stats());
            check(helper, part.value(Grade.STOCK) > 0.0F && part.value(Grade.RACE) > part.value(Grade.STOCK), design + " is worth something");
        }
        KitDesign open = KitPreset.BRIGHTWORK.design.draft().set(Dial.FILL, Fill.NONE).done();
        KitDesign shut = KitPreset.BRIGHTWORK.design.draft().set(Dial.FILL, Fill.SOLID).done();
        check(helper, part(open).stat("cool") > part(KitPreset.BRIGHTWORK.design).stat("cool") && part(KitPreset.BRIGHTWORK.design).stat("cool") > part(shut).stat("cool") && part(shut).stat("cool") < 0.0F, "air gets in where there's a way in");
        check(helper, part(shut).stat("drag") < part(open).stat("drag"), "and goes round what's shut");
        KitDesign thin = KitPreset.STREET.design.draft().set(Dial.GAUGE, 0).done();
        KitDesign thick = KitPreset.STREET.design.draft().set(Dial.GAUGE, Dial.GAUGE.count - 1).done();
        KitDesign steel = KitPreset.STREET.design.draft().set(Dial.COVER, Skin.STEEL).done();
        KitDesign carbon = KitPreset.STREET.design.draft().set(Dial.COVER, Skin.CARBON).done();
        check(helper, part(thick).mass() > part(thin).mass() * 1.4F && part(thick).stat("armor") > part(thin).stat("armor") * 1.4F, "thick metal takes a knock, and weighs as much");
        check(helper, part(steel).mass() > part(carbon).mass() * 1.5F && part(steel).stat("armor") > part(carbon).stat("armor"), "so does steel");
        check(helper, part(KitPreset.TRACK_NOSE.design).stat("press") > part(KitPreset.STREET.design).stat("press") + 0.02F, "a splitter holds the front down");
        check(helper, part(KitPreset.TRAIL_BOSS.design).stat("rough") > part(KitPreset.TRACK_NOSE.design).stat("rough"), "one that's cut high is better off the road");
        float last = -1.0F;
        boolean let = false;
        for (int step = 0; step < Dial.ANGLE.count; step++) {
            KitDesign at = KitPreset.STREET_WING.design.draft().set(Dial.ANGLE, step).set(Dial.CAMBER, 0).done();
            check(helper, at.sums().stalled == step * KitDesign.DEGREES > 16, step + " steps up: " + at.sums().stalled);
            check(helper, at.sums().stalled ? at.sums().press < part(KitPreset.STREET_WING.design.draft().set(Dial.ANGLE, 8).set(Dial.CAMBER, 0).done()).stat("press") : at.sums().press > last, "steeper presses harder till it lets go: " + step);
            last = at.sums().press;
            let |= at.sums().stalled;
        }
        check(helper, let, "it does let go");
        // None of it's better at everything than what comes in a box.
        float most = 0.0F;
        for (KitPreset preset : KitPreset.of(What.SPOILER)) {
            most = Math.max(most, part(preset.design).stat("press"));
        }
        check(helper, most > 0.07F && most <= CustomParts.get("spoiler_gt").stat("press") * 1.3F, "a wing's a wing: " + most);
        helper.succeed();
    }

    /** What they say they do, a car that has them does. */
    @GameTest(template = EMPTY)
    public static void bodyKitsWorkOnCars(GameTestHelper helper) {
        CarType type = CarType.SPORT_FRAME;
        FrameKind frame = FrameKind.of(type);
        Build plain = Examples.of(type).without(PartSlot.SPOILER);
        BuildStats without = new BuildStats(frame, plain);
        BuildStats winged = new BuildStats(frame, plain.with(PartSlot.SPOILER, fitted(KitPreset.TIME_ATTACK)));
        check(helper, winged.downforce > without.downforce + 0.05, "a wing presses: " + without.downforce + " to " + winged.downforce);
        BuildStats tough = new BuildStats(frame, plain.with(PartSlot.FRONT_BUMPER, fitted(KitPreset.TRAIL_BOSS)));
        BuildStats flimsy = new BuildStats(frame, plain.with(PartSlot.FRONT_BUMPER, fitted(KitPreset.TUBE_WORK)));
        check(helper, tough.crashShare < flimsy.crashShare - 0.05, "steel saves more of you: " + tough.crashShare + ", " + flimsy.crashShare);
        check(helper, tough.mass > flimsy.mass, "for its weight");
        helper.succeed();
    }

    // ---- on cars ----

    /** Every car takes all four where it has a place for them, right where it'd have the others, and nothing with two wheels, or made for a farm or for playing with, does. */
    @GameTest(template = EMPTY)
    public static void bodyKitsGoOnEveryCar(GameTestHelper helper) {
        int many = 0;
        for (CarType type : CustomCarGameTests.frames()) {
            FrameKind frame = FrameKind.of(type);
            boolean car = !type.isBike() && !type.isToy() && !type.isFarmFrame() && !type.isSled();
            for (What what : What.values()) {
                CustomPart plain = CustomParts.get(what.part);
                check(helper, frame.takes(what.slot, plain) == (car && frame.has(what.slot)), type + " and " + what);
                if (!frame.takes(what.slot, plain)) {
                    continue;
                }
                many++;
                Build bare = Examples.of(type).without(what.slot);
                Fitted other = Examples.of(type).get(what.slot);
                for (KitPreset preset : KitPreset.of(what)) {
                    Component no = Assembly.refusal(frame, bare, what.slot, fitted(preset));
                    Component before = other == null ? no : Assembly.refusal(frame, bare, what.slot, other);
                    if (no != null && (what == What.SPOILER || before != null)) {
                        continue; // (there's a tent, a jet or a load in the way)
                    }
                    check(helper, no == null, type + " takes " + preset + ": " + (no == null ? "" : no.getString()));
                    Build with = bare.with(what.slot, fitted(preset));
                    List<Layout.Piece> pieces = pieces(frame, with, what.slot);
                    check(helper, pieces.size() == 1 && pieces.getFirst().mesh.isMade(), type + " has its " + preset);
                    if (other != null) {
                        // About where the one that comes with it is.
                        Layout.Piece was = pieces(frame, bare.with(what.slot, other), what.slot).getFirst();
                        Layout.Piece now = pieces.getFirst();
                        float ends = what == What.GRILLE || what == What.FRONT_BUMPER ? now.at(2) + now.mesh.min[2] - was.at(2) - was.mesh.min[2] : now.at(2) + now.mesh.max[2] - was.at(2) - was.mesh.max[2];
                        check(helper, Math.abs(ends) < 14.0F, type + ": " + preset + " is " + ends + " further out than its own");
                        float up = (now.at(1) + (now.mesh.min[1] + now.mesh.max[1]) / 2.0F) - (was.at(1) + (was.mesh.min[1] + was.mesh.max[1]) / 2.0F);
                        check(helper, Math.abs(up) < 12.0F, type + ": " + preset + " is " + up + " higher than its own");
                    }
                }
            }
        }
        check(helper, many >= 60, "that's all of them: " + many);
        helper.succeed();
    }

    /** A frame somebody drew themselves takes them too, bent to fit it like everything else. */
    @GameTest(template = EMPTY)
    public static void ownFramesTakeBodyKits(GameTestHelper helper) {
        for (Examples.Wild each : Examples.own()) {
            FrameKind frame = FrameKind.of(each.type()).shaped(each.build().work());
            for (KitPreset preset : List.of(KitPreset.KIDNEYS, KitPreset.TRACK_NOSE, KitPreset.DIFFUSER, KitPreset.TIME_ATTACK)) {
                Build bare = each.build().without(preset.what.slot);
                Component no = Assembly.refusal(frame, bare, preset.what.slot, fitted(preset));
                if (no != null && preset.what == What.SPOILER) {
                    continue;
                }
                check(helper, no == null, each.id() + " takes " + preset + ": " + (no == null ? "" : no.getString()));
                List<Layout.Piece> pieces = pieces(frame, bare.with(preset.what.slot, fitted(preset)), preset.what.slot);
                check(helper, !pieces.isEmpty(), each.id() + " has its " + preset);
                for (Layout.Piece piece : pieces) {
                    for (float corner : piece.mesh.corners) {
                        check(helper, Float.isFinite(corner), each.id() + "'s " + preset + " is all there");
                    }
                }
            }
        }
        helper.succeed();
    }

    /** With parking assist, there are eyes in a bumper of somebody's own: in it, not in front of it or behind it. */
    @GameTest(template = EMPTY)
    public static void ownBumpersHaveEyes(GameTestHelper helper) {
        for (CarType type : List.of(CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.HAULER_FRAME, CarType.LONG_NOSE_FRAME, CarType.COACH_FRAME)) {
            FrameKind frame = FrameKind.of(type);
            for (KitPreset front : KitPreset.of(What.FRONT_BUMPER)) {
                for (KitPreset rear : front == KitPreset.STREET ? KitPreset.of(What.REAR_BUMPER) : List.of(KitPreset.TIDY)) {
                    Build build = Examples.of(type).without(PartSlot.PLOW).without(PartSlot.WINCH).with(PartSlot.FRONT_BUMPER, fitted(front)).with(PartSlot.REAR_BUMPER, fitted(rear))
                            .with(PartSlot.PARK_ASSIST, Fitted.tight(CustomParts.get("park_assist")));
                    int eyes = 0;
                    for (Layout.Piece piece : pieces(frame, build, PartSlot.PARK_ASSIST)) {
                        if (piece.mesh != PartMesh.of("park_assist", "eye")) {
                            continue; // (that's what's on the dash)
                        }
                        boolean ahead = piece.at(2) < 0.0F;
                        Layout.Piece bumper = pieces(frame, build, ahead ? PartSlot.FRONT_BUMPER : PartSlot.REAR_BUMPER).getFirst();
                        float skin = KitShapes.surface(bumper.mesh, piece.at(0) - bumper.at(0), piece.at(1) - bumper.at(1), ahead ? -1 : 1) + bumper.at(2);
                        check(helper, Math.abs(skin - piece.at(2)) < 0.1F, type + ", " + front + ", " + rear + ": an eye's " + (piece.at(2) - skin) + " from the skin");
                        eyes++;
                    }
                    check(helper, eyes == 8 || (front == KitPreset.TUBE_WORK || rear == KitPreset.TUBE_TAIL) && eyes >= 4, type + ", " + front + ", " + rear + " has " + eyes + " eyes");
                }
            }
        }
        helper.succeed();
    }

    /** A bumper with a tow ball in it takes a trailer, and the trailer sits on it. */
    @GameTest(template = EMPTY)
    public static void bumpersWithBallsTow(GameTestHelper helper) {
        for (CarType type : List.of(CarType.MIDSIZE_FRAME, CarType.PICKUP_FRAME, CarType.VAN_FRAME)) {
            CustomCar car = CustomCarGameTests.car(helper, type);
            Build build = Examples.of(type).without(PartSlot.TOW_GEAR);
            car.setBuild(build.with(PartSlot.REAR_BUMPER, fitted(KitPreset.TIDY)));
            check(helper, !car.hasTowBall(), type + " has nothing to tow with");
            car.setBuild(build.with(PartSlot.REAR_BUMPER, fitted(KitPreset.WORK_STEP)));
            check(helper, car.hasTowBall() && car.canTow(TrailerType.CAMPER), type + " has now");
            Vec3 on = car.hitchOffset(TrailerType.CAMPER).scale(16.0);
            Layout.Piece piece = pieces(FrameKind.of(type), car.build(), PartSlot.REAR_BUMPER).getFirst();
            double nearest = 99.0;
            for (int i = 0; i < piece.mesh.corners.length; i += 3) {
                nearest = Math.min(nearest, new Vec3(piece.mesh.corners[i] + piece.at(0), piece.mesh.corners[i + 1] + piece.at(1), piece.mesh.corners[i + 2] + piece.at(2)).distanceTo(new Vec3(on.x, on.y, -on.z)));
            }
            check(helper, nearest < 1.0, type + "'s ball is " + nearest + " from where a trailer goes");
            car.discard();
        }
        helper.succeed();
    }

    /** They've metals of their own, so they aren't plated or molded; and nobody left one in a wreck. */
    @GameTest(template = EMPTY)
    public static void bodyKitsKeepTheirMetal(GameTestHelper helper) {
        for (KitPreset preset : KitPreset.values()) {
            check(helper, !Platable.takes(part(preset.design)) && !Moldable.takes(part(preset.design)), preset + " is what it's made of");
        }
        RandomSource random = RandomSource.create(77L);
        for (int i = 0; i < 300; i++) {
            Build build = Wrecks.random(any(Wrecks.Kind.values(), random), random).build();
            for (PartSlot slot : build.slots()) {
                check(helper, !(build.part(slot).design() instanceof KitDesign), "somebody's own " + slot.id() + " in a wreck");
            }
        }
        helper.succeed();
    }

    // ---- making them ----

    /** What a hand does that wanders by {@code off} from the line. */
    private static byte[] cut(KitDesign design, float off) {
        Tracing tracing = KitWork.cutting(design);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; !tracing.isOver(); i++) {
            float[] at = tracing.target(0.0F);
            int input = Tracing.pack(at[0] + off * (float) Math.sin(i * 0.35), at[1] + off * (float) Math.cos(i * 0.27));
            tracing.step(input);
            out.write(input >> 8);
            out.write(input);
        }
        return out.toByteArray();
    }

    /** Every rivet held for {@code off} milliseconds too long. */
    private static byte[] rivets(KitDesign design, int off) {
        Rivets rivets = new Rivets(design);
        byte[] out = new byte[rivets.count()];
        for (int i = 0; i < out.length; i++) {
            out[i] = Rivets.pack(rivets.time(i) + off);
        }
        return out;
    }

    /** Any of them can be made well by somebody who's careful, comes out badly if they aren't, and always comes out the same. */
    @GameTest(template = EMPTY)
    public static void bodyKitsWantCare(GameTestHelper helper) {
        java.util.Random random = new java.util.Random(12L);
        for (KitPreset preset : KitPreset.values()) {
            KitDesign design = preset.design;
            byte[] careful = cut(design, 0.004F);
            check(helper, careful.length <= (Tracing.LONGEST + Tracing.LEAD * 4) * 2, preset + " doesn't take forever: " + careful.length / 2);
            Rivets good = new Rivets(design).after(rivets(design, 0), 60000L);
            check(helper, good.isOver() && good.isPerfect() && good.score() == 100 && good.count() >= Rivets.FEWEST && good.count() <= Rivets.MOST, preset + " has its rivets: " + good.score());
            int best = KitWork.score(KitWork.cutting(design).after(careful, 9999), good);
            check(helper, best >= 92, preset + " with care: " + best);
            int shaky = KitWork.score(KitWork.cutting(design).after(cut(design, 0.05F), 9999), good);
            check(helper, shaky < best - 12, preset + " with a shaky hand: " + shaky);
            Rivets hasty = new Rivets(design).after(rivets(design, -400), 60000L);
            check(helper, !hasty.isPerfect() && hasty.score() < 30, preset + " with rivets that aren't in: " + hasty.score());
            check(helper, KitWork.score(KitWork.cutting(design).after(new byte[0], 9999), new Rivets(design).after(new byte[0], 60000L)) <= 30, preset + " with nothing done");
            byte[] nonsense = new byte[careful.length];
            random.nextBytes(nonsense);
            check(helper, KitWork.score(KitWork.cutting(design).after(nonsense, 9999), new Rivets(design).after(java.util.Arrays.copyOf(nonsense, good.count()), 60000L)) < 60, preset + " with just anything");
            for (int i = 0; i < good.count(); i++) {
                check(helper, Math.abs(good.spot(i)[0]) <= 0.5F && Math.abs(good.spot(i)[1]) <= 0.5F, preset + "'s rivets are on it");
            }
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, KitDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    private static KitMenu bench(GameTestHelper helper, ServerPlayer player) {
        BlockPos at = new BlockPos(3, 2, 3);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.BODY_KIT_BENCH.get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        KitMenu menu = KitMenu.create(6, player, helper.absolutePos(at));
        player.containerMenu = menu;
        return menu;
    }

    /** From a drawing to a bumper with a name on it: paid for, given back if it's thought better of, and gone once it's been cut. */
    @GameTest(template = EMPTY)
    public static void makesBodyKits(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            KitDesign design = KitPreset.TRAIL_BOSS.design.draft().named("Mine").done();
            KitMenu menu = bench(helper, player);
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design);
            KitDesign off = design.draft().put(KitThing.of(KitThing.Kind.LAMP, 0, 2)).done();
            check(helper, menu.canMake(design) && !menu.canMake(off), "nor with a lamp in thin air");
            menu.act(player, KitMakingPayload.start(design, true));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, KitMakingPayload.of(KitMakingPayload.STOP));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, KitMakingPayload.of(KitMakingPayload.USED));
            menu.act(player, KitMakingPayload.of(KitMakingPayload.STOP));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been cut is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = cut(design, 0.0F);
            pay(player, design);
            menu.start(design, true);
            menu.done(trace, rivets(design, 0));
            check(helper, menu.times() == 1 && menu.result() < 60, "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design);
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length / 2 + 400);
            menu.done(trace, rivets(design, 0));
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, made.getHoverName().getString().contains("Mine"), "and one of its own: " + made.getHoverName().getString());
            check(helper, menu.result() >= 90 && menu.times() == 2 && AdvancementGameTests.earned(player, "face_lift") && AdvancementGameTests.earned(player, "riveting"), "as good as an apprentice makes them: " + menu.result());
            check(helper, !AdvancementGameTests.earned(player, "high_beams") && !AdvancementGameTests.earned(player, "glued_down"), "with not that much on it");
            player.setGameMode(GameType.CREATIVE);
            KitDesign.Draft bright = new KitDesign.Draft(What.FRONT_BUMPER);
            for (int i = 0; i < 6; i++) {
                bright.put(KitThing.of(KitThing.Kind.LAMP, 6 + i * 11, 30));
            }
            check(helper, bright.done().isWhole() && menu.start(bright.done(), false), "for nothing, if there's no need to pay");
            menu.done(new byte[0], new byte[0]);
            check(helper, AdvancementGameTests.earned(player, "high_beams"), "that's a lot of lamps");
            KitDesign wing = KitPreset.TIME_ATTACK.design.draft().set(Dial.ANGLE, 8).set(Dial.CAMBER, 3).set(Dial.PLATES, 7).set(Dial.WIDTH, 7).done();
            menu.start(wing, false);
            menu.done(new byte[0], new byte[0]);
            check(helper, AdvancementGameTests.earned(player, "glued_down"), "and that's a lot of wing: " + wing.sums().press + ", " + KitPreset.TIME_ATTACK.design.sums().press + " as it comes");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** All four of somebody's own on one car is worth something. */
    @GameTest(template = EMPTY)
    public static void aWholeFaceOfYourOwn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = CustomCarGameTests.car(helper, CarType.SPORT_FRAME);
            car.setOwner(player);
            Build build = Examples.of(CarType.SPORT_FRAME);
            for (What what : What.values()) {
                build = build.without(what.slot);
            }
            car.setBuild(build);
            for (KitPreset preset : List.of(KitPreset.WIDE_MOUTH, KitPreset.TRACK_NOSE, KitPreset.DIFFUSER, KitPreset.TIME_ATTACK)) {
                check(helper, !AdvancementGameTests.earned(player, "about_face"), "not yet, before " + preset);
                CustomCarGameTests.fit(helper, player, car, preset.what.slot, CustomPartItem.stack(fitted(preset)));
                check(helper, preset.design.equals(car.build().part(preset.what.slot).design()), "it's on, as it was drawn");
            }
            check(helper, KitDesign.isWholeKit(car.build()) && AdvancementGameTests.earned(player, "about_face"), "and that's all of it");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The three finished cars are whole, and take every part they have. */
    @GameTest(template = EMPTY)
    public static void theKittedCarsAreAllThere(GameTestHelper helper) {
        check(helper, Examples.kitted().size() == 3, "three of them");
        for (Examples.Wild each : Examples.kitted()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            Build put = Build.EMPTY;
            for (PartSlot slot : each.build().slots()) {
                Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + (no == null ? "" : no.getString()));
                put = put.with(slot, each.build().get(slot));
            }
            for (What what : What.values()) {
                check(helper, KitDesign.on(each.build(), what.slot) != null || what == What.SPOILER && !each.build().has(what.slot), each.id() + " has one of its own: " + what);
            }
        }
        helper.succeed();
    }

    // ---- words ----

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
    public static void bodyKitsHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.body_kit_bench", "block.reikocars.body_kit_bench", "jei.reikocars.about.body_kit_bench"));
        for (What what : What.values()) {
            words(what.displayName(), keys);
            keys.add("item.reikocars." + what.part);
            keys.add("jei.reikocars.about." + what.part);
        }
        for (KitPreset preset : KitPreset.values()) {
            words(preset.displayName(), keys);
            words(part(preset.design).displayName(), keys);
            words(part(preset.design.draft().named("Mine").done()).displayName(), keys);
            PartText.stats(part(preset.design), Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (Skin each : Skin.values()) {
            words(each.displayName(), keys);
        }
        for (Fill each : Fill.values()) {
            words(each.displayName(), keys);
        }
        for (Dial dial : Dial.values()) {
            words(dial.displayName(), keys);
            keys.add("bodykit.reikocars.dial." + dial.id() + ".hint");
            for (int i = 0; i < dial.count; i++) {
                words(dial.name(i), keys);
            }
        }
        for (KitThing.Kind kind : KitThing.Kind.values()) {
            words(kind.displayName(), keys);
            words(kind.hint(), keys);
            for (int shape = 0; shape < kind.shapes(); shape++) {
                for (int style = 0; style < kind.styles(); style++) {
                    KitThing thing = KitThing.of(kind, 0, 30).shaped(shape, style);
                    words(thing.shapeName(), keys);
                    words(thing.styleName(), keys);
                }
            }
        }
        for (String key : new TreeSet<>(keys)) {
            check(helper, words.has(key), "words for " + key);
        }
        // (Those that are said shorter where there's no room are shorter.)
        for (String key : words.keySet()) {
            if ((key.startsWith("bodykit.reikocars.") || key.startsWith("gui.reikocars.bodykit.")) && key.endsWith(".short")) {
                String all = key.substring(0, key.length() - 6);
                check(helper, words.has(all) && words.get(key).getAsString().length() < words.get(all).getAsString().length(), key + " is short for " + all);
            }
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("body_kit_bench"));
        check(helper, recipe.isPresent() && recipe.get().value().getResultItem(helper.getLevel().registryAccess()).is(ModItems.BODY_KIT_BENCH.get()), "there's a recipe for the bench");
        check(helper, ModBlocks.BODY_KIT_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
