package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Stamp;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wrap.Motif;
import com.reiko.cars.wrap.Pattern;
import com.reiko.cars.wrap.Picture;
import com.reiko.cars.wrap.Sketch;
import com.reiko.cars.wrap.View;
import com.reiko.cars.wrap.Wrap;
import com.reiko.cars.wrap.WrapItem;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Random;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The wraps players draw for their cars: drawing them, passing them on as codes, and putting them on. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class WrapGameTests {
    private static final String EMPTY = "empty";
    private static final InteractionHand MAIN = InteractionHand.MAIN_HAND;

    private WrapGameTests() {
    }

    private static Wrap wrap(String name, Pattern pattern, int first, int second) {
        Sketch sketch = new Sketch(Wrap.BLANK);
        sketch.pattern(pattern, null, first, second);
        return sketch.wrap(name, "");
    }

    private static int count(ServerPlayer player, Wrap wrap) {
        return player.getInventory().items.stream().filter(stack -> wrap.equals(WrapItem.of(stack))).mapToInt(ItemStack::getCount).sum();
    }

    @GameTest(template = EMPTY)
    public static void aWrapIsDrawnOn(GameTestHelper helper) {
        Sketch sketch = new Sketch(Wrap.BLANK);
        check(helper, sketch.isBlank() && !sketch.undo(), "blank to begin with");
        sketch.begin();
        sketch.line(View.LEFT, 0, 10, 40, 10, 1, 3);
        check(helper, sketch.at(View.LEFT, 0, 10) == 3 && sketch.at(View.LEFT, 40, 10) == 3 && sketch.at(View.LEFT, 41, 10) == 0, "a line from the nose");
        check(helper, sketch.at(View.RIGHT, 127, 10) == 3 && sketch.at(View.RIGHT, 87, 10) == 3 && sketch.at(View.RIGHT, 86, 10) == 0, "and from the nose on the other side");
        sketch.begin();
        sketch.dab(View.TOP, 60, 5, 1, 4);
        sketch.dab(View.FRONT, 3, 7, 1, 4);
        check(helper, sketch.at(View.TOP, 60, 58) == 4 && sketch.at(View.FRONT, 60, 7) == 4 && sketch.at(View.BACK, 60, 7) == 0, "both halves of the top and the front");
        sketch.begin();
        sketch.bothSides = false;
        sketch.fill(View.LEFT, 100, 60, 7);
        check(helper, sketch.at(View.LEFT, 0, 0) == 7 && sketch.at(View.LEFT, 5, 10) == 3 && sketch.at(View.RIGHT, 0, 0) == 0, "all round the line, on one side only");
        sketch.box(View.BACK, 60, 60, 70, 70, false, 2, 9); // (partly off the edge)
        check(helper, sketch.at(View.BACK, 61, 63) == 9 && sketch.at(View.BACK, 63, 63) == 0, "a box's border");
        sketch.oval(View.RIGHT, 10, 10, 30, 30, true, 1, 9);
        check(helper, sketch.at(View.RIGHT, 20, 20) == 9 && sketch.at(View.RIGHT, 10, 20) == 9 && sketch.at(View.RIGHT, 11, 11) == 0, "a circle has no corners");
        check(helper, sketch.undo() && sketch.at(View.LEFT, 0, 0) == 0 && sketch.at(View.LEFT, 5, 10) == 3 && sketch.at(View.RIGHT, 20, 20) == 0, "one step back");
        check(helper, sketch.undo() && sketch.undo() && sketch.isBlank() && !sketch.undo(), "all the way back");
        check(helper, sketch.redo() && sketch.redo() && sketch.redo() && sketch.at(View.LEFT, 0, 0) == 7 && !sketch.redo(), "and there again");
        sketch.slide(View.LEFT, 2, -10);
        check(helper, sketch.at(View.LEFT, 2, 0) == 3 && sketch.at(View.LEFT, 1, 0) == 0 && sketch.at(View.LEFT, 5, 63) == 0, "slid up and back");

        // An emblem faces the nose on both sides; words can be read on both.
        sketch.clear(null);
        sketch.bothSides = true;
        Motif arrow = Motif.of(new Stamp(3, 1, new byte[] {1, 1, 0}), 5, 0);
        sketch.stamp(arrow, View.LEFT, 10, 10, false);
        sketch.stamp(arrow, View.LEFT, 10, 20, true);
        check(helper, sketch.at(View.LEFT, 10, 10) == 5 && sketch.at(View.LEFT, 12, 10) == 0 && sketch.at(View.RIGHT, 117, 10) == 5 && sketch.at(View.RIGHT, 115, 10) == 0, "an emblem turned over");
        check(helper, sketch.at(View.RIGHT, 115, 20) == 5 && sketch.at(View.RIGHT, 117, 20) == 0, "and a word not");
        Motif turned = arrow.turned(1);
        check(helper, turned.width() == 1 && turned.height() == 3 && turned.at(0, 0) == 5 && turned.at(0, 2) == 0 && arrow.turned(2).at(0, 0) == 0 && arrow.turned(3).at(0, 0) == 0, "turned");

        for (Pattern pattern : Pattern.ALL) {
            sketch.clear(null);
            sketch.pattern(pattern, null, 1, 2);
            for (View view : View.ALL) {
                int here = 0;
                for (int i = 0; i < view.width * view.height; i++) {
                    here += sketch.at(view.start() + i) != 0 ? 1 : 0;
                }
                boolean blank = switch (pattern) { // the ones that aren't for all round
                    case STRIPES -> view == View.LEFT || view == View.RIGHT;
                    case LOWER, ZIGZAG -> view == View.TOP;
                    case FLAMES -> view == View.BACK;
                    default -> false;
                };
                check(helper, here > 0 != blank, pattern + " on the " + view);
            }
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wrapsTravelAsCodes(GameTestHelper helper) {
        Random random = new Random(7);
        int longest = 0;
        for (int i = 0; i < 12; i++) {
            byte[] pixels = new byte[View.PIXELS];
            int[] palette = Wrap.usualColors();
            for (int p = 0; p < pixels.length; p++) { // from big blotches to nothing but noise
                pixels[p] = (byte) (p == 0 || random.nextInt(1 << 11 - i) == 0 ? random.nextInt(32) : pixels[p - 1]);
            }
            for (int c = 0; c < i * 3 && c < palette.length; c++) {
                palette[c] = random.nextInt(1 << 24);
            }
            Wrap wrap = new Wrap(i == 0 ? "" : i == 1 ? "\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3" : "Wrap " + i, "Reiko45", Wrap.FINISHES.get(i % Wrap.FINISHES.size()),
                    palette, pixels);
            String code = wrap.code();
            longest = Math.max(longest, code.length());
            check(helper, code.length() <= Wrap.LONGEST_CODE, "not too long: " + code.length());
            Wrap read = Wrap.read("Try mine: " + code + " bye");
            check(helper, wrap.equals(read) && read.author.equals("Reiko45"), wrap.name + " in " + code.length() + " letters");
            check(helper, wrap.equals(Wrap.read(code.substring(0, 60) + "\n" + code.substring(60) + "\nthanks!")), "over two lines, with more after it");
            check(helper, Wrap.read(code.substring(0, code.length() - 5)) == null, "not without its end");
            int at = 20 + random.nextInt(code.length() - 20);
            check(helper, Wrap.read(code.substring(0, at) + (code.charAt(at) == 'A' ? 'B' : 'A') + code.substring(at + 1)) == null, "nor with a letter wrong");
            ByteBuf out = Unpooled.buffer();
            Wrap.STREAM_CODEC.encode(out, wrap);
            check(helper, out.readableBytes() < 24_100, "small enough to send: " + out.readableBytes());
            check(helper, wrap.equals(Wrap.STREAM_CODEC.decode(out)) && out.readableBytes() == 0, "to other players and back");
            check(helper, wrap.equals(Wrap.CODEC.parse(NbtOps.INSTANCE, Wrap.CODEC.encodeStart(NbtOps.INSTANCE, wrap).getOrThrow()).getOrThrow()), "saved and loaded");
        }
        check(helper, longest < 28_000, "even noise isn't that long: " + longest);
        for (String bad : new String[] {"", "RKW1-", "RKW1-AAAA", "RKW1-!!", "RKB1-abcdef", "hello"}) {
            check(helper, Wrap.read(bad) == null, "not a wrap: " + bad);
        }
        for (int i = 0; i < 200; i++) { // whatever anybody sends, it's a wrap or it's blank
            byte[] junk = new byte[random.nextInt(400)];
            random.nextBytes(junk);
            check(helper, Wrap.unpacked(junk) != null, "junk");
        }
        check(helper, wrap("My \u00a7cWrap\n that's far too long for one", Pattern.DOTS, 1, 2).name.length() <= Wrap.LONGEST_NAME, "a tidy name");
        check(helper, wrap("Dots", Pattern.DOTS, 1, 2).code().length() < 1500, "a plain one's short");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void picturesAreStampedOn(GameTestHelper helper) {
        // A big one: teal, with a thin orange bar, and nothing round it.
        Picture picture = Picture.of(400, 300, (x, y) -> x < 40 || y < 50 || x >= 360 || y >= 250 ? 0 : y < 80 ? 0xFFE87A10 : 0xFF127F86);
        check(helper, picture != null && picture.width == Picture.MOST && picture.height == 80, "cut out and shrunk");
        check(helper, Picture.of(20, 20, (x, y) -> 0x20FFFFFF) == null, "nothing to see on that one");
        Sketch sketch = new Sketch(Wrap.BLANK);
        sketch.dab(View.LEFT, 5, 5, 1, 31);
        check(helper, picture.lend(sketch) && sketch.color(31) == Wrap.BLANK.color(31) && sketch.color(1) == Wrap.BLANK.color(1), "colors in use and the dyes stay");
        Motif motif = picture.motif(sketch, 32, 0, false);
        check(helper, motif.width() == 32 && motif.height() == 20, "as big as it's asked to be: " + motif.width() + " by " + motif.height());
        int teal = sketch.color(motif.at(16, 15));
        int orange = sketch.color(motif.at(16, 0));
        check(helper, near(teal, 0x127F86) && near(orange, 0xE87A10), "in its own colors: " + Integer.toHexString(teal) + ", " + Integer.toHexString(orange));
        check(helper, picture.motif(sketch, 32, 1, false).width() == 20, "turned");
        helper.succeed();
    }

    private static boolean near(int one, int other) {
        return Math.abs((one >> 16 & 255) - (other >> 16 & 255)) < 20 && Math.abs((one >> 8 & 255) - (other >> 8 & 255)) < 20 && Math.abs((one & 255) - (other & 255)) < 20;
    }

    @GameTest(template = EMPTY)
    public static void wrapsGoOnAndComeOff(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, owner, stranger), () -> {
            Wrap camo = wrap("Woods", Pattern.CAMO, 14, 13).by(owner.getGameProfile().getName());
            Wrap dots = wrap("Dots", Pattern.DOTS, 1, 2).by(stranger.getGameProfile().getName());
            CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.CRUISER_FRAME);
            car.setBuild(Examples.of(CarType.CRUISER_FRAME));
            car.setOwner(owner);
            for (ServerPlayer player : new ServerPlayer[] {owner, stranger}) {
                player.setGameMode(GameType.SURVIVAL);
                player.moveTo(car.position().add(2.0, 0.0, 0.0));
                player.setItemInHand(MAIN, new ItemStack(ModItems.CAR_WRAP.get(), 3));
            }
            check(helper, !WrapItem.use(owner, car, false, MAIN) && car.wrap().isBlank() && owner.getMainHandItem().getCount() == 3, "a blank one's no use");
            check(helper, WrapItem.design(owner, MAIN, camo.by("")) && camo.equals(WrapItem.of(owner.getMainHandItem())) && owner.getMainHandItem().getCount() == 3, "all three drawn at once, with their name on it");
            check(helper, !WrapItem.design(owner, MAIN, camo), "the same again changes nothing");
            WrapItem.design(stranger, MAIN, dots);
            check(helper, !WrapItem.use(stranger, car, false, MAIN) && car.wrap().isBlank() && count(stranger, dots) == 3, "not on somebody else's car");
            check(helper, !earned(owner, "thats_a_wrap"), "nothing's on yet");
            check(helper, WrapItem.use(owner, car, false, MAIN) && camo.equals(car.wrap()) && count(owner, camo) == 2 && earned(owner, "thats_a_wrap"), "on, and used up");
            check(helper, !WrapItem.use(owner, car, false, MAIN) && count(owner, camo) == 2, "it's on already");

            // As an item and back, and in a saved world.
            ItemStack item = car.toItem();
            check(helper, camo.equals(item.get(ModDataComponents.WRAP.get())), "it stays on in the hand");
            CarEntity again = CarGameTests.car(helper, CarType.CRUISER_FRAME);
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, camo.equals(again.wrap()), "and when the world's saved");
            again.discard();

            // Another one takes its place, and the old one's handed back.
            owner.setItemInHand(MAIN, WrapItem.stack(dots));
            int had = count(owner, camo);
            check(helper, WrapItem.use(owner, car, false, MAIN) && dots.equals(car.wrap()) && count(owner, camo) == had + 1 && count(owner, dots) == 0, "a different one, and the old one back");
            owner.setItemInHand(MAIN, new ItemStack(ModItems.CAR_WRAP.get()));
            check(helper, !WrapItem.use(stranger, car, true, MAIN) && dots.equals(car.wrap()), "a stranger can't take it off");
            check(helper, WrapItem.use(owner, car, true, MAIN) && car.wrap().isBlank() && count(owner, dots) == 1, "taken off, with any wrap in hand");
            check(helper, !WrapItem.use(owner, car, true, MAIN), "there's none there now");
            owner.setItemInHand(MAIN, WrapItem.stack(camo));
            owner.moveTo(car.position().add(30.0, 0.0, 0.0));
            check(helper, !WrapItem.use(owner, car, false, MAIN) && car.wrap().isBlank(), "not from over there");
            check(helper, WrapItem.design(owner, MAIN, Wrap.BLANK) && WrapItem.of(owner.getMainHandItem()) == null, "an empty drawing makes a blank of it");
            car.discard();
        });
        leave(helper, owner, stranger);
        helper.succeed();
    }

    /** Everything on the road takes one; machines and the paver don't. */
    @GameTest(template = EMPTY)
    public static void whatTakesAWrap(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Wrap wrap = wrap("Dots", Pattern.DOTS, 1, 2);
            for (CarType type : CarType.values()) {
                CarEntity car = CarGameTests.car(helper, type);
                car.setOwner(player);
                player.moveTo(car.position());
                player.setItemInHand(MAIN, WrapItem.stack(wrap));
                boolean takes = !type.isMachine() && !type.isPaver();
                check(helper, WrapItem.use(player, car, false, MAIN) == takes && car.wrap().isBlank() != takes, type.id());
                car.discard();
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wrapsAreMadeAndCopied(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var access = helper.getLevel().registryAccess();
        ItemStack p = new ItemStack(Items.PAPER);
        CraftingInput made = CraftingInput.of(3, 3, List.of(p, p, p, p, new ItemStack(Items.SLIME_BALL), p, p, p, p));
        ItemStack blanks = recipes.getRecipeFor(RecipeType.CRAFTING, made, helper.getLevel()).orElseThrow().value().assemble(made, access);
        check(helper, blanks.is(ModItems.CAR_WRAP.get()) && blanks.getCount() == 2 && WrapItem.of(blanks) == null, "two blanks: " + blanks);

        Sketch sketch = new Sketch(wrap("Dots", Pattern.DOTS, 1, 2));
        sketch.setFinish(PaintFinish.CHROME);
        Wrap wrap = sketch.wrap("Shiny Dots", "Reiko45");
        CraftingInput grid = CraftingInput.of(3, 1, List.of(new ItemStack(ModItems.CAR_WRAP.get()), WrapItem.stack(wrap), new ItemStack(ModItems.CAR_WRAP.get())));
        CraftingRecipe recipe = recipes.getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel()).orElseThrow().value();
        ItemStack copies = recipe.assemble(grid, access);
        int all = copies.getCount() + recipe.getRemainingItems(grid).stream().filter(left -> wrap.equals(WrapItem.of(left))).mapToInt(ItemStack::getCount).sum();
        check(helper, wrap.equals(WrapItem.of(copies)) && all == 3, "one and two blanks are three alike: " + all);
        CraftingInput two = CraftingInput.of(2, 1, List.of(WrapItem.stack(wrap), WrapItem.stack(wrap("Comet", Pattern.STARS, 1, 2))));
        check(helper, recipes.getRecipeFor(RecipeType.CRAFTING, two, helper.getLevel()).isEmpty(), "two different ones make nothing");
        helper.succeed();
    }
}
