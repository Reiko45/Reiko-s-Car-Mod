package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.Headlights;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.WindowFitting;
import com.reiko.cars.custom.WindowFitting.Against;
import com.reiko.cars.custom.WindowFitting.Spot;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.glass.GlassDesign;
import com.reiko.cars.glass.GlassMenu;
import com.reiko.cars.glass.GlassShop;
import com.reiko.cars.glass.Glazier;
import com.reiko.cars.glass.Glazing;
import com.reiko.cars.glass.Glazing.Pane;
import com.reiko.cars.glass.LampCells;
import com.reiko.cars.glass.LampColor;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.glass.LampPreset;
import com.reiko.cars.glass.LampShapes;
import com.reiko.cars.glass.LampState;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.PaneArt;
import com.reiko.cars.glass.PaneDesign;
import com.reiko.cars.glass.PaneItem;
import com.reiko.cars.glass.PanePreset;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.network.GlassMakingPayload;
import com.reiko.cars.network.GlazePayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/** Lights and glass of people's own: drawn up, made at their benches, put on cars, cut into them, and lit. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class GlassGameTests {
    private static final String EMPTY = "empty";

    private GlassGameTests() {
    }

    private static List<CarType> cars() {
        return Arrays.stream(CarType.values()).filter(type -> type.isCustom() && !FrameKind.of(type).bike && Examples.of(type).has(PartSlot.HEADLIGHTS)).toList();
    }

    private static CustomPart part(LampDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    private static <T extends Enum<T>> T any(RandomSource random, T[] values) {
        return values[random.nextInt(values.length)];
    }

    private static Outline outline(RandomSource random) {
        Outline outline = any(random, Outline.Preset.values()).outline;
        if (random.nextBoolean()) {
            int point = random.nextInt(outline.points());
            Outline moved = outline.moved(point, random.nextInt(Outline.SIDE), random.nextInt(Outline.SIDE)).withRound(random.nextInt(Outline.ROUNDEST + 1));
            outline = moved.isValid() ? moved : outline;
        }
        return outline;
    }

    private static LampDesign lamps(RandomSource random) {
        LampDesign.Draft draft = new LampDesign.Draft(random.nextBoolean());
        draft.outline = outline(random);
        draft.fit = any(random, LampDesign.Fit.values());
        draft.count = 1 + random.nextInt(LampDesign.MOST);
        draft.size = LampDesign.SMALLEST + random.nextInt(LampDesign.BIGGEST - LampDesign.SMALLEST + 1);
        draft.aside = random.nextInt(-LampDesign.FURTHEST, LampDesign.FURTHEST + 1);
        draft.lift = random.nextInt(-LampDesign.FURTHEST, LampDesign.FURTHEST + 1);
        List<LampCells.Kind> kinds = Arrays.stream(LampCells.Kind.values()).filter(kind -> kind.goes(draft.rear)).toList();
        boolean blocks = random.nextBoolean();
        LampCells cells = LampCells.empty(draft.fit.cols, draft.fit.rows);
        for (int x = 0; x < cells.cols; x++) {
            for (int y = 0; y < cells.rows; y++) {
                int which = blocks ? x / 5 + y / 4 : random.nextInt(99);
                cells = cells.with(x, y, kinds.get((which + 1) % kinds.size())).with(x, y, random.nextInt(LampCells.STEPS));
            }
        }
        draft.cells = cells;
        for (LampDesign.Lit lit : LampDesign.Lit.values()) {
            draft.color(lit, any(random, LampColor.values()));
        }
        draft.lamp = any(random, LampDesign.Lamp.values());
        draft.tint = any(random, LampColor.values());
        draft.strength = random.nextInt(LampDesign.STRONGEST + 1);
        draft.smoke = random.nextInt(LampDesign.DARKEST + 1);
        draft.cut = any(random, LampDesign.Cut.values());
        draft.bulge = random.nextInt(LampDesign.ROUNDEST + 1);
        draft.housing = any(random, LampDesign.Housing.values());
        draft.bezel = any(random, LampDesign.Bezel.values());
        draft.startup = any(random, LampDesign.Startup.values());
        draft.speed = random.nextInt(LampDesign.QUICKEST + 1);
        draft.goodbye = random.nextBoolean();
        draft.turn = any(random, LampDesign.Turn.values());
        draft.braking = any(random, LampDesign.Braking.values());
        return draft.done();
    }

    private static PaneDesign pane(RandomSource random) {
        PaneDesign.Draft draft = new PaneDesign.Draft();
        draft.outline = outline(random);
        draft.wide = 5 + random.nextInt(PaneDesign.BIGGEST - 4);
        draft.tall = 5 + random.nextInt(PaneDesign.BIGGEST - 4);
        draft.tint = any(random, LampColor.values());
        draft.strength = random.nextInt(PaneDesign.STRONGEST + 1);
        draft.smoke = random.nextInt(PaneDesign.DARKEST + 1);
        draft.strip = random.nextInt(PaneDesign.DEEPEST + 1);
        draft.finish = any(random, PaneDesign.Finish.values());
        draft.bulge = random.nextInt(PaneDesign.ROUNDEST + 1);
        draft.trim = any(random, PaneDesign.Trim.values());
        draft.opens = random.nextBoolean();
        if (random.nextInt(4) > 0) {
            PaneArt art = PaneArt.empty(draft.wide, draft.tall);
            byte[] cells = art.copy();
            boolean noise = random.nextInt(4) == 0; // (as bad to pack as it gets)
            for (int i = 0; i < cells.length; i++) {
                cells[i] = (byte) (noise ? random.nextInt(PaneArt.INKS.length) : i / 7 % 5 == 0 ? 1 + i / 90 % (PaneArt.INKS.length - 1) : 0);
            }
            draft.art = art.with(cells);
        }
        return draft.done();
    }

    // ---- what's drawn up ----

    /** Any lights there can be come back the same from what they're saved, sent and shared as; and so do the ones there are to start from. */
    @GameTest(template = EMPTY)
    public static void lampDesignsSaveAndShare(GameTestHelper helper) {
        RandomSource random = RandomSource.create(71);
        List<LampDesign> all = new ArrayList<>(Arrays.stream(LampPreset.values()).map(preset -> preset.design).toList());
        for (int i = 0; i < 150; i++) {
            all.add(lamps(random));
        }
        int longest = 0;
        for (LampDesign design : all) {
            String share = design.share();
            longest = Math.max(longest, design.code().length());
            check(helper, design.isWhole(), "somebody could make " + design.code());
            check(helper, design.equals(LampDesign.of(design.code())) && design.equals(LampDesign.shared("  " + share + "\n")), "comes back the same: " + share);
            check(helper, design.draft().done().equals(design), "and from the drawing board: " + share);
            int at = LampDesign.MARK.length() + random.nextInt(share.lastIndexOf('-') - LampDesign.MARK.length());
            String wrong = share.substring(0, at) + (share.charAt(at) == 'A' ? 'B' : 'A') + share.substring(at + 1);
            check(helper, LampDesign.shared(wrong) == null, "a letter of " + share + " wrong isn't one: " + wrong);
            Fitted fitted = new Fitted(part(design), Grade.STOCK, 3, 0x336699).withCraft(new Craft(Workmanship.FINE, "Tester", "Shop"));
            saves(helper, Build.EMPTY.with(design.rear ? PartSlot.TAILLIGHTS : PartSlot.HEADLIGHTS, fitted), "lights " + share);
            ItemStack stack = CustomPartItem.stack(fitted);
            ItemStack back = ItemStack.parseOptional(helper.getLevel().registryAccess(), (CompoundTag) stack.save(helper.getLevel().registryAccess()));
            check(helper, ItemStack.isSameItemSameComponents(stack, back) && design.equals(CustomPartItem.of(back).design()), "saved in a chest: " + share);
            // The other end's, to match: the same lens, with lights in it that go there.
            LampDesign other = design.forOtherEnd();
            check(helper, other.rear != design.rear && other.outline.equals(design.outline) && other.isWhole(), "a pair to match " + share);
            for (LampCells.Kind kind : LampCells.Kind.values()) {
                check(helper, kind.goes(other.rear) || other.share(kind) == 0.0F, "with no " + kind + " in it");
            }
        }
        check(helper, longest <= com.reiko.cars.custom.PartDesign.LONGEST, "the longest is " + longest);
        for (String not : List.of("", "RKL1-", "RKL1-AAAA-0000", "RKG1-whatever-1234", "RKL1-" + "A".repeat(300) + "-0000")) {
            check(helper, LampDesign.shared(not) == null, "that's not a code: " + not);
        }
        check(helper, LampDesign.of("l") == null && LampDesign.of("l!!") == null && LampDesign.of("lAA") == null && LampDesign.of("") == null, "nor are those");
        helper.succeed();
    }

    private static void saves(GameTestHelper helper, Build build, String what) {
        check(helper, Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(build), "saved on a car: " + what);
        ByteBuf buf = Unpooled.buffer();
        Build.STREAM_CODEC.encode(buf, build);
        check(helper, Build.STREAM_CODEC.decode(buf).equals(build) && !buf.isReadable(), "sent on a car: " + what);
    }

    /** The same for glass, by itself and in a car; and a part that's taken off keeps its windows. */
    @GameTest(template = EMPTY)
    public static void panesSaveAndShare(GameTestHelper helper) {
        RandomSource random = RandomSource.create(72);
        List<PaneDesign> all = new ArrayList<>(Arrays.stream(PanePreset.values()).map(preset -> preset.design).toList());
        for (int i = 0; i < 150; i++) {
            all.add(pane(random));
        }
        for (PaneDesign design : all) {
            String share = design.share();
            check(helper, design.equals(PaneDesign.of(design.code())) && design.equals(PaneDesign.shared(" " + share + " ")), "comes back the same: " + share);
            check(helper, design.draft().done().equals(design) && design.code().length() <= PaneDesign.LONGEST, "and from the drawing board: " + design.code().length());
            int at = PaneDesign.MARK.length() + random.nextInt(share.lastIndexOf('-') - PaneDesign.MARK.length());
            String wrong = share.substring(0, at) + (share.charAt(at) == 'A' ? 'B' : 'A') + share.substring(at + 1);
            check(helper, PaneDesign.shared(wrong) == null, "a letter wrong isn't one: " + wrong);
            Craft craft = random.nextBoolean() ? Craft.NONE : new Craft(any(random, Workmanship.values()), "Tester", "");
            ItemStack stack = PaneItem.stack(design, craft);
            ItemStack back = ItemStack.parseOptional(helper.getLevel().registryAccess(), (CompoundTag) stack.save(helper.getLevel().registryAccess()));
            check(helper, ItemStack.isSameItemSameComponents(stack, back) && design.equals(PaneItem.of(back)) && craft.equals(PaneItem.craft(back)), "saved in a chest: " + share);
            for (int tenths = 1; tenths <= PaneDesign.TRIMS; tenths++) {
                PaneDesign less = design.trimmed(tenths);
                check(helper, design.makes(less) && less.area() <= design.area() && less.isWhole() == design.isWhole(), "ground down by " + tenths + " it's " + less.wide + " by " + less.tall);
            }
            Glazing glazing = Glazing.of(random.nextBoolean() ? null : new Pane(design, craft, false), List.of(new Glazing.Cut(new Pane(design, craft, true), any(random, Glazing.Side.values()),
                    random.nextInt(1000), random.nextInt(1000), random.nextInt(4))));
            Fitted door = new Fitted(CustomParts.get("door_plain"), Grade.STOCK, 4, 0x883311).withGlazing(glazing);
            saves(helper, Build.EMPTY.with(PartSlot.DOOR_FL, door), "glass " + share);
            ItemStack off = CustomPartItem.stack(door);
            Fitted on = CustomPartItem.fitted(ItemStack.parseOptional(helper.getLevel().registryAccess(), (CompoundTag) off.save(helper.getLevel().registryAccess())), 4);
            check(helper, glazing.equals(on.glazing()), "a door off the car has its windows yet: " + on.glazing());
        }
        for (String not : List.of("", "RKG1-", "RKG1-AAAA-0000", "RKL1-whatever-1234", "RKG1-" + "_".repeat(2900) + "-0000")) {
            check(helper, PaneDesign.shared(not) == null, "that's not a code: " + not);
        }
        helper.succeed();
    }

    /** Everything there is to pick has a name, and nothing about them is left without words. */
    @GameTest(template = EMPTY)
    public static void lightsAndGlassHaveWords(GameTestHelper helper) {
        JsonObject lang = JsonParser.parseReader(new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        List<Component> names = new ArrayList<>();
        Arrays.stream(Outline.Preset.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampColor.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Fit.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Lamp.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Cut.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Housing.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Bezel.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Startup.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Turn.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(LampDesign.Braking.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(PaneDesign.Finish.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(PaneDesign.Trim.values()).forEach(each -> names.add(each.displayName()));
        Arrays.stream(PaneArt.INKS).forEach(each -> names.add(each.displayName()));
        Arrays.stream(GlassShop.values()).forEach(each -> names.add(each.displayName()));
        for (boolean rear : new boolean[] {false, true}) {
            Arrays.stream(LampDesign.Lit.values()).filter(lit -> lit.goes(rear)).forEach(each -> names.add(each.displayName(rear)));
            Arrays.stream(LampCells.Kind.values()).filter(kind -> kind.goes(rear)).forEach(each -> names.add(each.displayName(rear)));
        }
        for (LampPreset preset : LampPreset.values()) {
            names.add(preset.displayName());
            names.add(preset.design.displayName());
        }
        for (PanePreset preset : PanePreset.values()) {
            names.add(preset.displayName());
            names.add(preset.design.displayName());
        }
        for (String no : List.of("not_here", "too_many", "no_metal", "off_edge", "bent", "steep", "same", "stays")) {
            names.add(Glazier.say("no." + no));
        }
        names.add(ModItems.WINDOW_GLASS.get().getDefaultInstance().getHoverName());
        for (Component name : names) {
            words(helper, lang, name);
        }
        for (String verdict : List.of("gaps", "good", "off", "shaky")) {
            check(helper, lang.has("gui.reikocars.glass.verdict.lamps." + verdict) && lang.has("gui.reikocars.glass.verdict.glass." + verdict), "there are words for " + verdict);
        }
        helper.succeed();
    }

    private static void words(GameTestHelper helper, JsonObject lang, Component name) {
        check(helper, name.getContents() instanceof TranslatableContents words && lang.has(words.getKey()), "there are words for " + name);
        for (Object with : ((TranslatableContents) name.getContents()).getArgs()) {
            if (with instanceof Component part) {
                words(helper, lang, part);
            }
        }
    }

    // ---- lights ----

    /** How bright the lamps for {@code kind} on that side are, all together, as a share of how bright they could be; or -1 if there are none. */
    private static float bright(LampDesign design, LampState state, LampCells.Kind kind, boolean right) {
        float sum = 0.0F;
        int count = 0;
        for (int lens = 0; lens < design.count; lens++) {
            for (int x = 0; x < design.fit.cols; x++) {
                for (int y = 0; y < design.fit.rows; y++) {
                    if (design.cells.kind(x, y) == kind) {
                        sum += design.lit(design.tag(x, y, lens, right), state);
                        count++;
                    }
                }
            }
        }
        return count == 0 ? -1.0F : sum / count;
    }

    /** Each lamp comes on for what it's for and nothing else, whatever show they put on, and it's always over in good time. */
    @GameTest(template = EMPTY)
    public static void everyLampLightsWhenItShould(GameTestHelper helper) {
        RandomSource random = RandomSource.create(73);
        List<LampDesign> all = new ArrayList<>(Arrays.stream(LampPreset.values()).map(preset -> preset.design).toList());
        for (LampDesign.Startup startup : LampDesign.Startup.values()) {
            for (int i = 0; i < 3; i++) {
                LampDesign.Draft draft = lamps(random).draft();
                draft.startup = startup;
                all.add(draft.done());
            }
        }
        for (LampDesign design : all) {
            String what = design.startup + " " + design.turn + " " + design.braking + " " + design.share();
            for (LampCells.Kind kind : LampCells.Kind.values()) {
                if (bright(design, LampState.ON, kind, false) < 0.0F) {
                    continue;
                }
                boolean lamp = kind != LampCells.Kind.NONE && kind != LampCells.Kind.REFLECTOR;
                boolean always = kind == LampCells.Kind.BEAM || kind == LampCells.Kind.RUNNING || kind == LampCells.Kind.SWITCHBACK || kind == LampCells.Kind.TAIL_BRAKE;
                check(helper, bright(design, LampState.OFF, kind, true) == 0.0F, kind + " is dark when it's off: " + what);
                check(helper, bright(design, LampState.ON, kind, true) > 0.3F == always, kind + " with the lights on: " + what);
                // While the show's on: somewhere between, and done when it says it is.
                float most = 0.0F;
                for (int tick = 0; tick <= design.takes(); tick++) {
                    float now = bright(design, LampState.OFF.switched(true, tick), kind, false);
                    most = Math.max(most, now);
                    check(helper, now >= 0.0F && now <= 1.0F, kind + " is " + now + " bright " + tick + " in: " + what);
                }
                float after = bright(design, LampState.OFF.switched(true, design.takes() + 60.0F), kind, false); // (some bulbs take a while to warm up)
                check(helper, Math.abs(after - bright(design, LampState.ON, kind, false)) < 0.02F, kind + " is all on after " + design.takes() + ": " + after + ", " + what);
                float gone = bright(design, LampState.ON.switched(false, design.takes() + 25.0F), kind, false);
                check(helper, gone < 0.02F, kind + " is all off again: " + gone + ", " + what);
                // Turning left: the left one's flash, and the right one's don't.
                float left = 0.0F;
                float right = 0.0F;
                float braking = 0.0F;
                for (int tick = 0; tick < 24; tick++) {
                    LampState turning = LampState.OFF.signalling(tick, -1.0F);
                    left = Math.max(left, bright(design, turning, kind, false));
                    right = Math.max(right, bright(design, turning, kind, true));
                    braking = Math.max(braking, bright(design, LampState.OFF.braking(tick), kind, true));
                }
                check(helper, left > 0.12F == kind.signals() && right == 0.0F, kind + " signalling left: " + left + " and " + right + ", " + what);
                boolean brakes = kind == LampCells.Kind.BRAKE || kind == LampCells.Kind.TAIL_BRAKE;
                check(helper, braking > 0.5F == brakes, kind + " with a foot on the brake: " + braking + ", " + what);
                check(helper, bright(design, LampState.OFF.reversing(true), kind, true) > 0.5F == (kind == LampCells.Kind.REVERSE), kind + " going backward: " + what);
                check(helper, lamp || most == 0.0F, kind + " never lights: " + what);
            }
        }
        helper.succeed();
    }

    /** More beam sees further, dark glass less far, and with none in them the road stays dark; what they're made of is all there to be had. */
    @GameTest(template = EMPTY)
    public static void whatsDrawnIsWhatLightsTheRoad(GameTestHelper helper) {
        LampDesign.Draft draft = LampPreset.CLASSIC.design.draft();
        float plain = draft.done().beam();
        check(helper, plain > 0.85F && plain < 1.25F, "round ones with ordinary bulbs light the road like any: " + plain);
        draft.lamp = LampDesign.Lamp.LASER;
        float laser = draft.done().beam();
        draft.smoke = LampDesign.DARKEST;
        float dark = draft.done().beam();
        check(helper, laser > plain * 1.2F && dark < laser * 0.6F, "lasers " + laser + ", and through dark glass " + dark);
        draft.cells = draft.cells.changed(kind -> kind == LampCells.Kind.BEAM ? LampCells.Kind.RUNNING : kind);
        check(helper, draft.done().beam() == 0.0F && draft.done().isWhole(), "running lights don't light the road");
        check(helper, Headlights.reach(30.0, laser) > Headlights.reach(30.0, plain) && Headlights.reach(30.0, dark) < Headlights.reach(30.0, plain)
                && Math.abs(Headlights.reach(30.0, 1.0F) - 30.0) < 1.0E-6 && Headlights.dimmed(14, 1.0F) == 14 && Headlights.dimmed(14, 0.2F) < 14, "and that's how far you see");
        RandomSource random = RandomSource.create(74);
        for (int i = 0; i < 200; i++) {
            LampDesign lamps = i < LampPreset.values().length ? LampPreset.values()[i].design : lamps(random);
            CustomPart part = part(lamps);
            check(helper, lamps.rear ? lamps.beam() == 0.0F : lamps.beam() >= 0.0F && lamps.beam() <= 1.8F, "as bright as " + lamps.beam());
            check(helper, part.isHandmade() && lamps.equals(part.design()) && Math.abs(part.stat("beam_power") - lamps.beam()) < 1.0E-5F && part.mass() > 0.5F && part.mass() < 25.0F, "the part says the same: " + part.mass());
            check(helper, Worth.part(new Fitted(part, Grade.STOCK, 5, 0xFFFFFF)) > 0.0, "worth something");
            made(helper, lamps);
            PaneDesign pane = i < PanePreset.values().length ? PanePreset.values()[i].design : pane(random);
            check(helper, pane.worth() > 0.0F && pane.lets() > 0.0F && pane.lets() <= 1.0F, "glass that lets through " + pane.lets());
            made(helper, pane);
        }
        helper.succeed();
    }

    private static void made(GameTestHelper helper, GlassDesign design) {
        check(helper, !design.materials().isEmpty(), "it's made of something");
        for (SizedIngredient material : design.materials()) {
            check(helper, material.count() > 0 && material.getItems().length > 0 && !material.getItems()[0].is(Items.BARRIER), "it's made of things there are: " + material.ingredient());
        }
    }

    /** There's a shape for any of them on every frame, where its own lights were, that's no worse to draw than any other part. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void lightsGoOnEveryFrame(GameTestHelper helper) {
        RandomSource random = RandomSource.create(75);
        List<LampDesign> all = new ArrayList<>(Arrays.stream(LampPreset.values()).map(preset -> preset.design).toList());
        for (int i = 0; i < 12; i++) {
            all.add(lamps(random));
        }
        List<CarType> cars = cars();
        check(helper, cars.size() > 20, "every sort of car: " + cars);
        for (CarType type : cars) {
            Build build = Examples.of(type);
            build = build.has(PartSlot.TAILLIGHTS) ? build.with(PartSlot.TAILLIGHTS, Fitted.tight(CustomParts.get("taillights_round"))) : build;
            FrameKind frame = FrameKind.of(type);
            Build other = build;
            for (int i = 0; i < 2; i++) {
                PartSlot slot = i == 0 ? PartSlot.HEADLIGHTS : PartSlot.TAILLIGHTS;
                if (!build.has(slot)) {
                    continue; // (some have none behind)
                }
                List<LampDesign> here = all.stream().filter(design -> design.rear == (slot == PartSlot.TAILLIGHTS)).toList();
                LampDesign design = here.get(random.nextInt(here.size()));
                Component no = Assembly.refusal(frame, build.without(slot), slot, part(design));
                if (frame.farm) {
                    check(helper, no != null, "a tractor has lamps of its own sort");
                    continue;
                }
                check(helper, no == null, "they go on the " + type + ": " + (no == null ? "" : no.getString()));
                other = other.with(slot, Fitted.tight(part(design)));
                Layout was = Layout.of(frame, build);
                Layout now = Layout.of(frame, other);
                float[] before = box(was, slot);
                float[] after = box(now, slot);
                check(helper, Math.abs(before[0] - after[0]) < 5.5F && Math.abs(before[1] - after[1]) < 4.0F && Math.abs(before[2] - after[2]) < 4.0F,
                        slot + " of the " + type + " is where it was: " + Arrays.toString(before) + ", " + Arrays.toString(after));
            }
        }
        for (LampDesign design : all) {
            PartMesh mesh = LampShapes.of(part(design).shape(), LampShapes.ALONE);
            check(helper, mesh.faces > 20 && mesh.faces < 6000, design.share() + " has " + mesh.faces + " faces");
            for (LampShapes.Box box : LampShapes.boxes(design, 6.0F, 4.0F)) {
                check(helper, box.x() >= -0.01F && box.y() >= -0.01F && box.x() + box.wide() <= 6.01F && box.y() + box.tall() <= 4.01F && box.wide() > 0.2F && box.tall() > 0.1F, "it's in its place: " + box);
            }
        }
        helper.succeed();
    }

    /** The middle of the right half of what's in {@code slot}, as it's laid out. */
    private static float[] box(Layout layout, PartSlot slot) {
        float[] least = {99.0F, 99.0F, 99.0F};
        float[] most = {-99.0F, -99.0F, -99.0F};
        for (Layout.Source source : layout.sources(slot)) {
            PartMesh mesh = source.piece().mesh;
            for (int i = 0; i < mesh.faces * 4; i++) {
                float[] at = layout.point(source, mesh.corners[i * 3], mesh.corners[i * 3 + 1], mesh.corners[i * 3 + 2]);
                for (int k = 0; k < 3 && at[0] > 0.0F; k++) {
                    least[k] = Math.min(least[k], at[k]);
                    most[k] = Math.max(most[k], at[k]);
                }
            }
        }
        return new float[] {(least[0] + most[0]) / 2.0F, (least[1] + most[1]) / 2.0F, (least[2] + most[2]) / 2.0F};
    }

    // ---- glass ----

    /** Where {@code pane} goes, looking along ({@code dx}, {@code dy}, 0) at places about ({@code x}, {@code y}, {@code z}): the first of them there's room at. */
    @Nullable
    private static Spot find(Layout layout, @Nullable Pane pane, double x, double y, double z, double dx, double dy, Against against) {
        Spot best = null;
        for (int i = 0; i < 77; i++) {
            double a = (i % 7 + 1) / 2 * (i % 2 == 0 ? 1.0 : -1.0) * 1.1;
            double b = (i / 7 + 1) / 2 * (i / 7 % 2 == 0 ? 1.0 : -1.0) * 1.3;
            Spot spot = WindowFitting.find(layout, new Vec3(dy == 0.0 ? x : x + a, dy == 0.0 ? y + a : y, z + b), new Vec3(dx, dy, 0.0), 200.0, pane, 0, false);
            if (spot != null && spot.against() == against && (best == null || best.no() != null)) {
                best = spot;
            }
        }
        return best;
    }

    private static Pane pane(PanePreset preset) {
        return new Pane(preset.design, Craft.NONE, false);
    }

    private static Spot door(Layout layout, FrameKind frame, Pane pane) {
        return find(layout, pane, 90.0, frame.belt - 6.0, frame.cowl + 9.0, -1.0, 0.0, Against.METAL);
    }

    private static Spot roof(Layout layout, FrameKind frame, Pane pane) {
        return find(layout, pane, 0.0, 120.0, (frame.bulkhead + frame.cowl) / 2.0 + 4.0, 0.0, -1.0, Against.METAL);
    }

    /** Every car takes a window in its door, one in its roof if it's got a hard one, and other glass in what it had; and there's more to it after. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void everyCarTakesGlass(GameTestHelper helper) {
        int doors = 0;
        int roofs = 0;
        List<String> without = new ArrayList<>();
        for (CarType type : cars()) {
            Build build = Examples.of(type).without(PartSlot.ROOF_EXTRA);
            FrameKind frame = FrameKind.of(type).shaped(build.work());
            Fitted hard = Fitted.tight(CustomParts.get("roof_hard"));
            if (build.has(PartSlot.ROOF) && Assembly.refusal(frame, build.without(PartSlot.ROOF), PartSlot.ROOF, hard.part()) == null) {
                build = build.with(PartSlot.ROOF, hard);
            }
            if (build.has(PartSlot.DOOR_FR) && Glazing.cuts(build.part(PartSlot.DOOR_FR))) {
                Spot spot = door(Layout.of(frame, build), frame, pane(PanePreset.PORTHOLE));
                if (spot == null || spot.no() != null) {
                    without.add(type + " door " + (spot == null ? null : spot.slot() + " " + spot.no()));
                } else {
                    goesIn(helper, type, frame, build, spot, pane(PanePreset.PORTHOLE));
                    doors++;
                }
            }
            if (build.has(PartSlot.ROOF) && Glazing.cuts(build.part(PartSlot.ROOF))) {
                Spot spot = roof(Layout.of(frame, build), frame, pane(PanePreset.SUNROOF));
                if (spot == null || spot.no() != null) {
                    without.add(type + " roof " + (spot == null ? null : spot.slot() + " " + spot.no()));
                } else {
                    Build open = goesIn(helper, type, frame, build, spot, pane(PanePreset.SUNROOF));
                    check(helper, open.get(spot.slot()).glazing().opens(), "a sunroof in the " + type + " opens");
                    roofs++;
                }
            }
        }
        check(helper, doors >= 18 && roofs >= 20 && without.size() <= 6, doors + " doors and " + roofs + " roofs, but not " + without);
        helper.succeed();
    }

    private static Build goesIn(GameTestHelper helper, CarType type, FrameKind frame, Build build, Spot spot, Pane pane) {
        Layout layout = Layout.of(frame, build);
        check(helper, WindowFitting.refusal(layout, spot.slot(), spot.cut(), -1) == null, "the server says so too: " + type + " " + spot.slot());
        check(helper, pane.design().makes(spot.cut().pane().design()), "it's that pane, or what's left of it");
        Build after = Glazier.put(build, spot, pane);
        Layout now = Layout.of(frame, after);
        PartMesh was = layout.sources(spot.slot()).getFirst().piece().mesh;
        PartMesh mesh = now.sources(spot.slot()).getFirst().piece().mesh;
        check(helper, mesh != was && mesh.faces > was.faces && mesh.faces < was.faces + 5000, "there's a window in the " + type + "'s " + spot.slot() + ": " + was.faces + " faces and then " + mesh.faces);
        int own = 0;
        for (int face = 0; face < mesh.faces; face++) {
            own += com.reiko.cars.custom.GlassMesh.window(mesh, face) == 0 ? 1 : 0;
        }
        check(helper, own > 0, "and it knows which of it that is");
        // Another in the same place is held against that one, and one right on its edge doesn't go.
        float[] out = spot.out(layout);
        float[][] line = spot.line(layout);
        check(helper, line.length >= 3 && Math.abs(Math.hypot(Math.hypot(out[0], out[1]), out[2]) - 1.0) < 0.01, "it's got a line round it, and looks out");
        check(helper, WindowFitting.refusal(now, spot.slot(), spot.cut(), -1) != null && WindowFitting.refusal(now, spot.slot(), spot.cut(), 0) == null, "there's one there now");
        return after;
    }

    /** What's too big is ground down, what's still too big doesn't go, there's an end to how many there can be, and soft tops and trim are no place for any. */
    @GameTest(template = EMPTY)
    public static void windowsHaveToFit(GameTestHelper helper) {
        CarType type = CarType.VAN_FRAME;
        Build build = Examples.of(type).without(PartSlot.ROOF_EXTRA);
        FrameKind frame = FrameKind.of(type);
        PaneDesign.Draft draft = PanePreset.PORTHOLE.design.draft();
        draft.wide = 5;
        draft.tall = 5;
        Pane small = new Pane(draft.done(), Craft.NONE, false);
        Build many = build;
        int count = 0;
        List<String> why = new ArrayList<>();
        for (int i = 0; i < 60 && count < Glazing.MOST; i++) {
            Spot spot = WindowFitting.find(Layout.of(frame, many), new Vec3(-12.0 + i % 5 * 6.0, 120.0, frame.cowl + 24.0 + i / 5 * 6.0), new Vec3(0.0, -1.0, 0.0), 200.0, small, 0, true);
            why.add(spot == null ? "nothing" : spot.slot() + " " + spot.against() + " " + spot.no());
            if (spot != null && spot.slot() == PartSlot.REAR_BODY && spot.against() == Against.METAL && spot.no() == null) {
                many = Glazier.put(many, spot, small);
                count++;
            }
        }
        check(helper, count == Glazing.MOST && many.get(PartSlot.REAR_BODY).glazing().cuts.size() == Glazing.MOST, "six in the back of a van: " + count + ", " + why);
        Spot another = find(Layout.of(frame, many), small, 0.0, 120.0, frame.cowl + 40.0, 0.0, -1.0, Against.METAL);
        check(helper, another != null && "too_many".equals(another.no()), "and no more: " + another);
        draft.wide = PaneDesign.BIGGEST;
        draft.tall = PaneDesign.BIGGEST;
        Pane huge = new Pane(draft.done(), Craft.NONE, false);
        Spot door = door(Layout.of(frame, build), frame, huge);
        check(helper, door != null && door.no() != null, "a window as big as that won't go in a door: " + door);
        draft.wide = 9;
        draft.tall = 28;
        Spot ground = door(Layout.of(FrameKind.of(CarType.MIDSIZE_FRAME), Examples.of(CarType.MIDSIZE_FRAME)), FrameKind.of(CarType.MIDSIZE_FRAME), new Pane(draft.done(), Craft.NONE, false));
        check(helper, ground == null || ground.no() != null || ground.cut().pane().design().tall < 28, "a tall one's ground down, or doesn't go: " + ground);
        for (CustomPart part : CustomParts.ALL) {
            check(helper, !Glazing.cuts(part) || Glazing.takes(part), part.id() + " can't be cut and not take glass");
            check(helper, !part.isConvertible() || !Glazing.cuts(part), part.id() + " is soft");
        }
        check(helper, Glazing.takes(CustomParts.ALL.stream().filter(part -> part.kind() == com.reiko.cars.custom.PartKind.WINDSHIELD && !part.isBike() && !part.isToyOnly()).findFirst().orElseThrow()), "windshields can be tinted");
        // What a car's been cut to doesn't matter: there's metal there yet.
        Build low = Examples.of(CarType.MIDSIZE_FRAME).withWork(new Metalwork(new Metalwork.Form(3, 3, 12, Metalwork.Half.WHOLE, null), 0L, 0L)).without(PartSlot.ROOF_EXTRA);
        FrameKind chopped = FrameKind.of(CarType.MIDSIZE_FRAME).shaped(low.work());
        Spot sunroof = roof(Layout.of(chopped, low), chopped, pane(PanePreset.SUNROOF));
        check(helper, sunroof != null && sunroof.no() == null, "a sunroof in a car that's been chopped and stretched: " + sunroof);
        helper.succeed();
    }

    private static void hold(ServerPlayer player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    private static void work(ServerPlayer player, CustomCar car, int does, PartSlot slot, int which, @Nullable Glazing.Cut cut) {
        Glazier.work(player, car, new GlazePayload(car.getId(), does, slot.ordinal(), which, Optional.ofNullable(cut), true));
    }

    private static int panes(ServerPlayer player, PaneDesign design) {
        return player.getInventory().items.stream().filter(stack -> design.equals(PaneItem.of(stack))).mapToInt(ItemStack::getCount).sum();
    }

    /** A window cut into a door by hand, swapped, taken out again; and everything the server won't have, whatever a client says. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cutsWindowsByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        run(helper, () -> leave(helper, player, other), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CarType type = CarType.MIDSIZE_FRAME;
            CustomCar car = CustomCarGameTests.car(helper, type);
            car.setBuild(Examples.of(type));
            car.setOwner(player);
            player.moveTo(car.position().add(2.0, 0.0, 0.0));
            other.moveTo(car.position().add(2.0, 0.0, 0.0));
            FrameKind frame = car.frame();
            Craft craft = new Craft(Workmanship.PRECISION, "Tester", "");
            PaneDesign heart = PanePreset.SWEETHEART.design;
            PaneDesign slick = PanePreset.OIL_SLICK.design;
            Spot spot = door(car.layout(), frame, new Pane(heart, craft, false));
            check(helper, spot != null && spot.no() == null, "there's room for a heart: " + spot);
            PartSlot slot = spot.slot();
            // Empty-handed, or with something else, nothing happens.
            work(player, car, GlazePayload.PUT, slot, GlazePayload.NEW, spot.cut());
            hold(player, new ItemStack(Items.GLASS_PANE));
            work(player, car, GlazePayload.PUT, slot, GlazePayload.NEW, spot.cut());
            check(helper, car.build().get(slot).glazing() == null, "it takes a pane");
            // Nor for somebody whose car it isn't, or who's too far off.
            hold(other, PaneItem.stack(heart, craft));
            work(other, car, GlazePayload.PUT, slot, GlazePayload.NEW, spot.cut());
            hold(player, PaneItem.stack(heart, craft));
            player.moveTo(car.position().add(20.0, 0.0, 0.0));
            work(player, car, GlazePayload.PUT, slot, GlazePayload.NEW, spot.cut());
            player.moveTo(car.position().add(2.0, 0.0, 0.0));
            // Or off the edge, wherever a client says it is; or in what doesn't take any.
            work(player, car, GlazePayload.PUT, slot, GlazePayload.NEW, new Glazing.Cut(spot.cut().pane(), spot.cut().side(), 5, 5, 0));
            work(player, car, GlazePayload.PUT, PartSlot.ENGINE, GlazePayload.NEW, spot.cut());
            work(player, car, GlazePayload.PUT, slot, 3, spot.cut());
            work(player, car, GlazePayload.PUT, slot, GlazePayload.NEW, null);
            check(helper, car.build().get(slot).glazing() == null && panes(player, heart) == 1 && panes(other, heart) == 1, "nothing's been cut yet: " + car.build().get(slot).glazing());
            // With the door open, it's no use holding a pane to it.
            Leaf.Opens leaf = Leaf.Opens.ALL[PartSlot.DOORS.indexOf(slot)];
            car.openings().show(leaf, true);
            for (int i = 0; i < 30; i++) {
                car.tick();
            }
            check(helper, Glazier.refusal(player, car, slot) != null == car.openings().of(leaf) > 0.02F, "shut it first");
            car.openings().show(leaf, false);
            for (int i = 0; i < 60; i++) {
                car.tick();
            }
            // There.
            work(player, car, GlazePayload.PUT, slot, GlazePayload.NEW, spot.cut());
            Glazing glazing = car.build().get(slot).glazing();
            check(helper, glazing != null && glazing.cuts.size() == 1 && glazing.cuts.getFirst().pane().craft().equals(craft) && heart.makes(glazing.cuts.getFirst().pane().design()), "a heart in the door: " + glazing);
            check(helper, player.getMainHandItem().isEmpty() && AdvancementGameTests.earned(player, "eye_opener"), "and out of their hand");
            // Whatever pane the client says it is, it's the one they've got.
            hold(player, PaneItem.stack(slick, Craft.NONE));
            work(player, car, GlazePayload.PUT, slot, GlazePayload.OWN, null);
            check(helper, slick.equals(car.build().get(slot).glazing().glass.design()) && player.getMainHandItem().isEmpty(), "other glass in the window it had");
            hold(player, PaneItem.stack(slick, Craft.NONE));
            work(player, car, GlazePayload.PUT, slot, GlazePayload.OWN, null);
            check(helper, panes(player, slick) == 1, "the same again is no use");
            hold(player, ItemStack.EMPTY);
            // Out again, with the cups: the panes come back as they were, and the metal's whole.
            work(player, car, GlazePayload.TAKE, slot, 0, null);
            check(helper, car.build().get(slot).glazing().cuts.size() == 1, "not with bare hands");
            hold(player, new ItemStack(ModItems.SUCTION_CUPS.get()));
            PaneDesign in = car.build().get(slot).glazing().cuts.getFirst().pane().design();
            work(player, car, GlazePayload.TAKE, slot, 0, null);
            work(player, car, GlazePayload.TAKE, slot, 0, null);
            check(helper, car.build().get(slot).glazing().cuts.isEmpty() && panes(player, in) == 1, "the heart's out, once");
            check(helper, player.getInventory().items.stream().anyMatch(stack -> in.equals(PaneItem.of(stack)) && craft.equals(PaneItem.craft(stack))), "and still signed");
            work(player, car, GlazePayload.TAKE, slot, GlazePayload.OWN, null);
            check(helper, car.build().get(slot).glazing() == null && panes(player, slick) == 1, "and it's got its own glass back");
            work(player, car, GlazePayload.TAKE, slot, GlazePayload.OWN, null);
            check(helper, panes(player, slick) == 1 && player.getMainHandItem().is(ModItems.SUCTION_CUPS.get()), "which stays, and so do the cups");
        });
        leave(helper, player, other);
        helper.succeed();
    }

    /** A sunroof makes a roof that opens: with the top's own key, and shut again to put other glass in. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void sunroofsOpen(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarType type = CarType.MIDSIZE_FRAME;
            CustomCar car = CustomCarGameTests.car(helper, type);
            car.setBuild(Examples.of(type).without(PartSlot.ROOF_EXTRA).with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_hard"))));
            car.setOwner(player);
            player.moveTo(car.position().add(1.5, 0.0, 0.0));
            check(helper, !car.openings().has(Leaf.Opens.TOP), "a hard roof stays shut");
            Pane pane = pane(PanePreset.SUNROOF);
            Spot spot = roof(car.layout(), car.frame(), pane);
            check(helper, spot != null && spot.no() == null && spot.slot() == PartSlot.ROOF, "there's room: " + spot);
            hold(player, PaneItem.stack(pane.design(), Craft.NONE));
            work(player, car, GlazePayload.PUT, PartSlot.ROOF, GlazePayload.NEW, spot.cut());
            check(helper, car.build().get(PartSlot.ROOF).glazing().opens() && car.openings().has(Leaf.Opens.TOP), "it opens now");
            check(helper, AdvancementGameTests.earned(player, "let_the_sun_in"), "that's an advancement");
            // The same pane, made not to open, doesn't.
            PaneDesign.Draft draft = pane.design().draft();
            draft.opens = false;
            hold(player, PaneItem.stack(draft.done(), Craft.NONE));
            work(player, car, GlazePayload.PUT, PartSlot.ROOF, 0, spot.cut());
            check(helper, !car.build().get(PartSlot.ROOF).glazing().opens() && !car.openings().has(Leaf.Opens.TOP), "and with other glass in it, it doesn't");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Glass keeps its worth in a car, and dark glass in it is worth more than what it came with. */
    @GameTest(template = EMPTY)
    public static void glassIsWorthSomething(GameTestHelper helper) {
        Fitted door = Fitted.tight(CustomParts.get("door_plain"));
        Fitted fine = door.withGlazing(Glazing.of(new Pane(PanePreset.STARLIGHT.design, new Craft(Workmanship.MASTERPIECE, "Tester", ""), false), List.of()));
        Fitted plain = door.withGlazing(Glazing.of(new Pane(PanePreset.STARLIGHT.design, Craft.NONE, false), List.of()));
        check(helper, Worth.part(plain) > Worth.part(door) && Worth.part(fine) > Worth.part(plain), Worth.part(door) + ", " + Worth.part(plain) + ", " + Worth.part(fine));
        check(helper, PanePreset.LIMO.design.lets() < 0.25F && PaneDesign.plain().lets() > 0.5F, "dark glass is dark");
        helper.succeed();
    }

    // ---- making them ----

    /** What a hand does that's {@code lag} ticks behind the ring, and wanders by {@code off}. */
    private static byte[] trace(GlassDesign design, int lag, float off) {
        Tracing tracing = Tracing.of(design);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        java.util.ArrayDeque<float[]> seen = new java.util.ArrayDeque<>();
        for (int i = 0; !tracing.isOver(); i++) {
            seen.addLast(tracing.target(0.0F));
            float[] at = seen.size() > lag ? seen.removeFirst() : seen.peekFirst();
            int input = Tracing.pack(at[0] + off * (float) Math.sin(i * 0.35), at[1] + off * (float) Math.cos(i * 0.27));
            tracing.step(input);
            out.write(input >> 8);
            out.write(input);
        }
        return out.toByteArray();
    }

    /** Any of them can be made well by somebody who's careful, comes out badly if they aren't, and always comes out the same. */
    @GameTest(template = EMPTY)
    public static void aSteadyHandShows(GameTestHelper helper) {
        RandomSource random = RandomSource.create(76);
        for (int i = 0; i < 60; i++) {
            GlassDesign design = i % 2 == 0 ? lamps(random) : pane(random);
            byte[] careful = trace(design, 2, 0.008F);
            int best = Tracing.of(design, careful, 9999).score();
            check(helper, best >= 88 && Tracing.of(design, careful, 9999).score() == best && careful.length <= (Tracing.LONGEST + Tracing.LEAD * 4) * 2, design.code() + " with care: " + best);
            int sloppy = Tracing.of(design, trace(design, 3, 0.11F), 9999).score();
            check(helper, sloppy < best - 25, design.code() + " any old how: " + sloppy);
            check(helper, Tracing.of(design, careful, careful.length / 4).score() < 60, "half of it's only half done");
            check(helper, Tracing.of(design, new byte[0], 9999).score() == 0, "nothing done is nothing made");
            byte[] nonsense = new byte[careful.length];
            for (int k = 0; k < nonsense.length; k++) {
                nonsense[k] = (byte) random.nextInt(256);
            }
            check(helper, Tracing.of(design, nonsense, 9999).score() < 45, "nor is just anything: " + Tracing.of(design, nonsense, 9999).score());
        }
        helper.succeed();
    }

    private static GlassMenu shop(GameTestHelper helper, ServerPlayer player, GlassShop shop) {
        BlockPos at = new BlockPos(3, 2, shop == GlassShop.LAMPS ? 3 : 5);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, shop == GlassShop.LAMPS ? ModBlocks.LAMP_BENCH.get() : ModBlocks.GLASS_BENCH.get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        GlassMenu menu = GlassMenu.create(5, player, helper.absolutePos(at), shop);
        player.containerMenu = menu;
        return menu;
    }

    private static void pay(ServerPlayer player, GlassDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    /** Lights and a pane, from drawing to done: paid for, worked, signed, and as good as the hand that did it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void theBenchesMakeThem(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            LampDesign.Draft draft = LampPreset.EVIL_EYES.design.draft();
            draft.startup = LampDesign.Startup.OWN_ORDER;
            LampDesign lamps = draft.done();
            PaneDesign pane = PanePreset.ROSE.design;
            GlassMenu menu = shop(helper, player, GlassShop.LAMPS);
            check(helper, menu.stillValid(player) && !menu.canMake(lamps) && !menu.start(lamps, true), "they're not made of nothing");
            pay(player, lamps);
            pay(player, pane);
            check(helper, menu.canMake(lamps) && !menu.start(pane, true), "and it's lights only");
            LampDesign.Draft blank = lamps.draft();
            blank.cells = LampCells.empty(blank.fit.cols, blank.fit.rows);
            check(helper, !menu.start(blank.done(), true), "with something in them that lights");
            // Thought better of, it costs nothing.
            int before = carried(player).stream().mapToInt(ItemStack::getCount).sum();
            menu.act(player, GlassMakingPayload.start(lamps, true));
            check(helper, carried(player).stream().mapToInt(ItemStack::getCount).sum() < before && !menu.start(lamps, true), "paid for, and one at a time");
            check(helper, helper.getBlockState(new BlockPos(3, 2, 3)).getValue(com.reiko.cars.glass.GlassShopBlock.LIT), "the bench is lit");
            menu.act(player, GlassMakingPayload.of(GlassMakingPayload.STOP));
            check(helper, carried(player).stream().mapToInt(ItemStack::getCount).sum() == before && menu.canMake(lamps), "and all back");
            // But once it's been touched, it's spent.
            menu.act(player, GlassMakingPayload.start(lamps, true));
            menu.act(player, GlassMakingPayload.of(GlassMakingPayload.USED));
            menu.removed(player);
            check(helper, carried(player).stream().mapToInt(ItemStack::getCount).sum() < before && menu.times() == 0, "walked away from, it's gone");
            check(helper, !helper.getBlockState(new BlockPos(3, 2, 3)).getValue(com.reiko.cars.glass.GlassShopBlock.LIT), "and the bench is dark");
            // All in a moment, it can't have been done well.
            player.getInventory().clearContent();
            pay(player, lamps);
            byte[] trace = trace(lamps, 2, 0.005F);
            check(helper, menu.start(lamps, true), "a pair");
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 60 && carried(player).size() == 1, "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, lamps);
            menu.start(lamps, true);
            menu.waited(trace.length);
            int practice = Machinists.get(player.server).points(player.getUUID());
            menu.done(trace);
            ItemStack out = carried(player).getFirst();
            Craft craft = CustomPartItem.craft(out);
            check(helper, menu.result() >= 88 && lamps.equals(CustomPartItem.of(out).design()) && out.getCount() == 1, "a pair of headlights: " + out + " " + menu.result());
            check(helper, craft.maker().equals(player.getGameProfile().getName()) && craft.level().ordinal() > Workmanship.ROUGH.ordinal(), "with a name on them: " + craft);
            check(helper, Machinists.get(player.server).points(player.getUUID()) > practice, "and it's practice");
            check(helper, AdvancementGameTests.earned(player, "bright_idea") && AdvancementGameTests.earned(player, "showtime"), "that's an advancement");
            menu.done(trace);
            check(helper, menu.times() == 2 && carried(player).size() == 1, "once");
            // And glass, unsigned.
            GlassMenu glass = shop(helper, player, GlassShop.GLASS);
            player.getInventory().clearContent();
            pay(player, pane);
            check(helper, !glass.start(lamps, false) && glass.start(pane, false), "a pane");
            byte[] cut = trace(pane, 2, 0.005F);
            glass.waited(cut.length);
            glass.done(cut);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && pane.equals(PaneItem.of(made)) && PaneItem.craft(made).maker().isEmpty(), "the pane that was drawn: " + made);
            check(helper, AdvancementGameTests.earned(player, "clear_cut"), "that's one too");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The benches and the cups can be made, and the benches dug up again. */
    @GameTest(template = EMPTY)
    public static void theBenchesHaveRecipes(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("lamp_bench", "glass_bench", "suction_cups")) {
            var recipe = recipes.byKey(ReikoCars.id(id));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for " + id);
        }
        for (var block : List.of(ModBlocks.LAMP_BENCH, ModBlocks.GLASS_BENCH)) {
            check(helper, block.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), block.getId() + " is dug up with a pickaxe");
        }
        for (String id : List.of(LampDesign.HEADLIGHTS, LampDesign.TAILLIGHTS)) {
            CustomPart part = CustomParts.get(id);
            check(helper, part.isHandmade() && part.design() instanceof LampDesign design && design.isWhole() && design.rear == id.equals(LampDesign.TAILLIGHTS), id + " has a plain design to begin with");
        }
        helper.succeed();
    }
}
