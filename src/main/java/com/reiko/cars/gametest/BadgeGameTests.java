package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.BadgeItem;
import com.reiko.cars.badge.BadgePlace;
import com.reiko.cars.badge.Badges;
import com.reiko.cars.badge.Canvas;
import com.reiko.cars.badge.Ink;
import com.reiko.cars.badge.Stamp;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Random;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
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

/** Players' own badges: drawing them, copying them, and putting them on the noses, wheels and plates of cars. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class BadgeGameTests {
    private static final String EMPTY = "empty";
    private static final InteractionHand MAIN = InteractionHand.MAIN_HAND;

    private BadgeGameTests() {
    }

    /** A disc of {@code ink} with a bar across it. */
    private static Badge badge(String name, char ink) {
        Canvas canvas = new Canvas("");
        for (int y = 0; y < Badge.SIZE; y++) {
            for (int x = 0; x < Badge.SIZE; x++) {
                if (Math.hypot(x - 11.5, y - 11.5) < 11.5) {
                    canvas.dab(x, y, 1, ink);
                }
            }
        }
        canvas.line(4, 12, 19, 12, 3, Ink.CHROME);
        return new Badge(name, canvas.art());
    }

    private static int blanks(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof BadgeItem && BadgeItem.of(stack) == null).mapToInt(ItemStack::getCount).sum();
    }

    private static int count(ServerPlayer player, Badge badge) {
        return player.getInventory().items.stream().filter(stack -> badge.equals(BadgeItem.of(stack))).mapToInt(ItemStack::getCount).sum();
    }

    @GameTest(template = EMPTY)
    public static void aCanvasIsDrawnOn(GameTestHelper helper) {
        Canvas canvas = new Canvas("nonsense \u00a7 and too short");
        canvas.clear();
        canvas.begin();
        canvas.line(0, 0, 23, 0, 1, 'a');
        check(helper, canvas.at(0, 0) == 'a' && canvas.at(23, 0) == 'a' && canvas.at(0, 1) == Badge.CLEAR, "a line along the top");
        canvas.begin();
        canvas.fill(5, 5, 'b');
        check(helper, canvas.at(0, 23) == 'b' && canvas.at(5, 0) == 'a', "all the rest filled in");
        check(helper, canvas.undo() && canvas.at(5, 5) == Badge.CLEAR && canvas.at(5, 0) == 'a', "one step back");
        check(helper, canvas.undo() && canvas.at(5, 0) == Badge.CLEAR && !canvas.undo(), "and another, and that's all of them");
        check(helper, canvas.redo() && canvas.redo() && canvas.at(5, 5) == 'b' && !canvas.redo(), "and there again");
        canvas.begin();
        canvas.mirrored = true;
        canvas.dab(2, 10, 2, 'c');
        check(helper, canvas.at(2, 10) == 'c' && canvas.at(3, 11) == 'c' && canvas.at(21, 10) == 'c' && canvas.at(20, 11) == 'c' && canvas.at(12, 10) == 'b', "both halves alike");
        canvas.dab(0, 23, 4, 'd'); // (off the edge)
        canvas.mirrored = false;
        canvas.stamp(new Stamp(2, 1, new byte[] {Stamp.FILL, Stamp.RIM}), 23, 12, 'e', 'f');
        canvas.stamp(new Stamp(2, 1, new byte[] {Stamp.FILL, Stamp.RIM}), 10, 12, 'e', 'f');
        check(helper, canvas.at(23, 12) == 'e' && canvas.at(0, 13) == 'b' && canvas.at(10, 12) == 'e' && canvas.at(11, 12) == 'f', "a stamp and its edge");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void badgesTravelAsCodes(GameTestHelper helper) {
        Random random = new Random(7);
        for (int i = 0; i < 40; i++) {
            StringBuilder art = new StringBuilder();
            for (int p = 0; p < Badge.PIXELS; p++) {
                int ink = random.nextInt(Ink.COUNT + 1);
                art.append(i % 4 != 0 && random.nextInt(8) != 0 && p > 0 ? art.charAt(p - 1) : ink == Ink.COUNT ? Badge.CLEAR : Ink.of(ink));
            }
            Badge badge = new Badge(i == 0 ? "" : i == 1 ? "\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3\u30ec\u30a4\u30b3" : "Badge " + i, art.toString());
            String code = badge.code();
            check(helper, badge.equals(Badge.read("Try mine: " + code + " bye")), badge.name() + " in " + code.length() + " letters");
            check(helper, badge.equals(Badge.read(code.substring(0, 60) + "\n" + code.substring(60) + "\nthanks!")), "over two lines, with more after it");
            check(helper, Badge.read(code.substring(0, code.length() - 5)) == null, "not without its end");
            ByteBuf out = Unpooled.buffer();
            Badges badges = new Badges(badge, i % 2 == 0 ? badge : badge("Other", 'c'), i % 3 == 0 ? null : badge, i % 3, i % 2 == 0);
            Badges.STREAM_CODEC.encode(out, badges);
            check(helper, badges.equals(Badges.STREAM_CODEC.decode(out)) && out.readableBytes() == 0, "to other players and back");
        }
        for (String bad : new String[] {"", "RKB1-", "RKB1-AAAA", "RKB1-!!", "RCM1-abcdef", "hello"}) {
            check(helper, Badge.read(bad) == null, "not a badge: " + bad);
        }
        Badge tidy = new Badge("  My \u00a7cBadge\n that's far too long for one", "ab\u00a7");
        check(helper, tidy.name().length() <= Badge.LONGEST_NAME && !tidy.name().contains("\u00a7") && !tidy.name().contains("\n"), "a tidy name: " + tidy.name());
        check(helper, tidy.art().length() == Badge.PIXELS && tidy.at(0, 0) == 'a' && tidy.at(2, 0) == Badge.CLEAR, "and only inks in it");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void badgesGoOnAndComeOff(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, owner, stranger), () -> {
            Badge red = badge("Reiko", 'o');
            Badge blue = badge("Comet", 'l');
            CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.CRUISER_FRAME);
            car.setBuild(Examples.of(CarType.CRUISER_FRAME));
            car.setOwner(owner);
            for (ServerPlayer player : new ServerPlayer[] {owner, stranger}) {
                player.setGameMode(GameType.SURVIVAL);
                player.moveTo(car.position().add(2.0, 0.0, 0.0));
                player.setItemInHand(MAIN, new ItemStack(ModItems.BADGE.get(), 5));
            }
            check(helper, !BadgeItem.use(owner, car, BadgePlace.GRILLE, false, MAIN) && car.badges().isNone() && blanks(owner) == 5, "a blank one's no use");
            check(helper, BadgeItem.design(owner, MAIN, red) && red.equals(BadgeItem.of(owner.getMainHandItem())) && owner.getMainHandItem().getCount() == 5, "all five in hand drawn at once");
            check(helper, !BadgeItem.design(owner, MAIN, red), "the same again changes nothing");
            BadgeItem.design(stranger, MAIN, blue);
            check(helper, !BadgeItem.use(stranger, car, BadgePlace.GRILLE, false, MAIN) && car.badges().isNone(), "not on somebody else's car");
            check(helper, !earned(owner, "badge_of_honor"), "nothing's on yet");
            for (BadgePlace place : BadgePlace.ALL) {
                check(helper, BadgeItem.use(owner, car, place, false, MAIN) && red.equals(car.badges().on(place)), "on the " + place);
            }
            check(helper, count(owner, red) == 2 && earned(owner, "badge_of_honor"), "three used");

            // The same one again: bigger on the grille, upright on the wheels, and nothing on the plates.
            int size = car.badges().size();
            check(helper, BadgeItem.use(owner, car, BadgePlace.GRILLE, false, MAIN) && car.badges().size() == size + 1, "a size bigger");
            check(helper, BadgeItem.use(owner, car, BadgePlace.GRILLE, false, MAIN) && car.badges().size() == 0, "and round to the smallest");
            check(helper, BadgeItem.use(owner, car, BadgePlace.WHEELS, false, MAIN) && car.badges().level(), "caps that stay upright");
            check(helper, !BadgeItem.use(owner, car, BadgePlace.PLATES, false, MAIN) && count(owner, red) == 2, "none used for that");

            // As an item and back, and in a saved world.
            ItemStack item = car.toItem();
            check(helper, car.badges().equals(item.get(ModDataComponents.BADGES.get())), "they stay on it in the hand");
            CarEntity again = CarGameTests.car(helper, CarType.CRUISER_FRAME);
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, again.badges().equals(car.badges()), "and when the world's saved");
            again.discard();

            // Another one takes its place, and the old one's handed back.
            ItemStack others = BadgeItem.stack(blue);
            owner.setItemInHand(MAIN, others);
            owner.getInventory().add(BadgeItem.stack(red));
            int had = count(owner, red);
            check(helper, BadgeItem.use(owner, car, BadgePlace.WHEELS, false, MAIN) && blue.equals(car.badges().wheels()) && red.equals(car.badges().grille()), "a different one on the wheels");
            check(helper, count(owner, red) == had + 1 && count(owner, blue) == 0, "and the old one back");
            owner.setItemInHand(MAIN, new ItemStack(ModItems.BADGE.get()));
            check(helper, BadgeItem.use(owner, car, BadgePlace.WHEELS, true, MAIN) && car.badges().wheels() == null && count(owner, blue) == 1, "taken off, with any badge in hand");
            check(helper, !BadgeItem.use(owner, car, BadgePlace.WHEELS, true, MAIN), "there's none there now");
            owner.moveTo(car.position().add(30.0, 0.0, 0.0));
            check(helper, !BadgeItem.use(owner, car, BadgePlace.GRILLE, true, MAIN) && car.badges().grille() != null, "not from over there");
            owner.setItemInHand(MAIN, BadgeItem.stack(red));
            check(helper, BadgeItem.design(owner, MAIN, new Badge("Nothing", "")) && BadgeItem.of(owner.getMainHandItem()) == null, "an empty drawing makes a blank of it");
            car.discard();
        });
        leave(helper, owner, stranger);
        helper.succeed();
    }

    /** Everything with a nose takes one; machines don't, and a motorcycle's wheels have no room. */
    @GameTest(template = EMPTY)
    public static void whatTakesABadge(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Badge badge = badge("Reiko", 'o');
            for (CarType type : CarType.values()) {
                CarEntity car = CarGameTests.car(helper, type);
                car.setOwner(player);
                player.moveTo(car.position());
                for (BadgePlace place : BadgePlace.ALL) {
                    player.setItemInHand(MAIN, BadgeItem.stack(badge));
                    boolean takes = !type.isMachine() && !type.isPaver() && !((type.isBike() || type.isSled()) && place == BadgePlace.WHEELS);
                    check(helper, BadgeItem.use(player, car, place, false, MAIN) == takes && (car.badges().on(place) != null) == takes, type.id() + "'s " + place);
                }
                car.discard();
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void badgesAreMadeAndCopied(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var access = helper.getLevel().registryAccess();
        ItemStack n = new ItemStack(Items.IRON_NUGGET);
        ItemStack no = ItemStack.EMPTY;
        CraftingInput made = CraftingInput.of(3, 3, List.of(no, n, no, n, new ItemStack(Items.GOLD_NUGGET), n, no, n, no));
        ItemStack blanks = recipes.getRecipeFor(RecipeType.CRAFTING, made, helper.getLevel()).orElseThrow().value().assemble(made, access);
        check(helper, blanks.is(ModItems.BADGE.get()) && blanks.getCount() == 4 && BadgeItem.of(blanks) == null, "four blanks: " + blanks);

        Badge badge = badge("Reiko", 'o');
        CraftingInput grid = CraftingInput.of(3, 1, List.of(new ItemStack(ModItems.BADGE.get()), BadgeItem.stack(badge), new ItemStack(ModItems.BADGE.get())));
        CraftingRecipe recipe = recipes.getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel()).orElseThrow().value();
        ItemStack copies = recipe.assemble(grid, access);
        int all = copies.getCount() + recipe.getRemainingItems(grid).stream().filter(left -> badge.equals(BadgeItem.of(left))).mapToInt(ItemStack::getCount).sum();
        check(helper, badge.equals(BadgeItem.of(copies)) && all == 3, "one and two blanks are three alike: " + all);
        CraftingInput two = CraftingInput.of(2, 1, List.of(BadgeItem.stack(badge), BadgeItem.stack(badge("Comet", 'l'))));
        check(helper, recipes.getRecipeFor(RecipeType.CRAFTING, two, helper.getLevel()).isEmpty(), "two different ones make nothing");
        helper.succeed();
    }
}
