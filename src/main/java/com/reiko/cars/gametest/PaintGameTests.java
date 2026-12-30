package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.network.PaintBoothPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintBoothBlock;
import com.reiko.cars.paint.PaintBoothBlockEntity;
import com.reiko.cars.paint.PaintBoothBlockEntity.Status;
import com.reiko.cars.paint.PaintBoothMenu;
import com.reiko.cars.paint.PaintCost;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.paint.PaintScope;
import com.reiko.cars.paint.SprayGunItem;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Paint and its finishes: keeping them, spraying them on in a Paint Booth or with a Spray Gun, and what they take. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class PaintGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos CONSOLE = new BlockPos(8, 1, 3);
    private static final int CHROME = Paint.of(0xD9DDE3, PaintFinish.CHROME, null);
    private static final int SHIFT = Paint.of(0x14A08C, PaintFinish.SHIFT, DyeColor.PURPLE);
    private static final int CANDY = Paint.of(0xE0701C, PaintFinish.CANDY, null);

    private PaintGameTests() {
    }

    private static int held(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }

    /** A color in each finish there is, one after another. */
    private static int paint(int i) {
        PaintFinish finish = PaintFinish.SPRAYED.get(i % PaintFinish.SPRAYED.size());
        return Paint.of(i * 0x2F1B07 + 0x102030, finish, finish.hasSecond() ? DyeColor.byId(i % 16) : null);
    }

    // ---- paint ----

    @GameTest(template = EMPTY)
    public static void paintsAreOneNumber(GameTestHelper helper) {
        Set<Integer> seen = new HashSet<>();
        for (PaintFinish finish : PaintFinish.SPRAYED) {
            for (DyeColor second : DyeColor.values()) {
                int paint = Paint.of(0xFFABCDEF, finish, second);
                check(helper, Paint.rgb(paint) == 0xABCDEF && Paint.finish(paint) == finish && Paint.second(paint) == (finish.hasSecond() ? second : null)
                        && Paint.tidy(paint) == paint, finish + " with " + second + " comes back out: " + Integer.toHexString(paint));
                int again = Paint.recolored(paint, 0x123456);
                check(helper, Paint.rgb(again) == 0x123456 && Paint.coat(again) == Paint.coat(paint), "a dye leaves the finish be");
                seen.add(paint);
            }
        }
        check(helper, seen.size() == PaintFinish.SPRAYED.size() - 2 + 2 * 16, "each different: " + seen.size());
        check(helper, Paint.of(0xABCDEF, PaintFinish.STANDARD, null) == 0xABCDEF, "a plain color's still only that");
        check(helper, Paint.tidy(0xFFABCDEF) == 0xABCDEF && Paint.tidy(0x70ABCDEF) == 0xABCDEF, "what makes no sense is a plain color");
        for (DyeColor dye : DyeColor.values()) {
            check(helper, Paint.nearest(Paint.rgb(dye)) == dye, dye + " is mixed from itself");
        }
        check(helper, Paint.nearest(0xC02020) == DyeColor.RED && Paint.nearest(0x101010) == DyeColor.BLACK && Paint.nearest(0xF4F4F4) == DyeColor.WHITE, "and others from what's near");
        helper.succeed();
    }

    /** Finishes stay on parts, cars and blueprints, wherever those go; and a dye turns the color and keeps the finish. */
    @GameTest(template = EMPTY)
    public static void finishesStayOn(GameTestHelper helper) {
        CarType type = CarType.SPORT_FRAME;
        Build build = Examples.of(type);
        int i = 0;
        for (PartSlot slot : build.slots()) {
            if (!Assembly.takesPaint(Layout.of(FrameKind.of(type), build), slot)) {
                continue;
            }
            Fitted fitted = build.get(slot).withColor(paint(i++));
            check(helper, CustomPartItem.fitted(CustomPartItem.stack(fitted), 0).color() == fitted.color(), slot.id() + " as an item");
            build = build.with(slot, fitted);
        }
        CustomCar car = (CustomCar) CarGameTests.car(helper, type);
        car.setBuild(build);
        car.setColor(SHIFT);
        CustomCar loaded = (CustomCar) ModEntities.car(type).create(helper.getLevel());
        CompoundTag saved = new CompoundTag();
        car.saveWithoutId(saved);
        loaded.load(saved);
        check(helper, loaded.build().equals(build) && loaded.color() == SHIFT, "saved and loaded");
        CustomCar placed = (CustomCar) ModEntities.car(type).create(helper.getLevel());
        ItemStack item = car.toItem();
        placed.setUpFrom(item);
        check(helper, placed.build().equals(build) && CarItem.colorOf(item, type) == SHIFT, "picked up and put down");
        Blueprint blueprint = new Blueprint("Rainbow", "Someone", type, build, SHIFT, Livery.PLAIN);
        Blueprint read = Blueprint.read(blueprint.code()).blueprint();
        check(helper, read != null && read.color() == SHIFT && read.build().equals(blueprint.build()), "sent as a blueprint");
        car.discard();

        CarEntity sedan = CarGameTests.car(helper, CarType.SEDAN);
        sedan.setColor(CHROME);
        check(helper, CarItem.colorOf(sedan.toItem(), CarType.SEDAN) == CHROME, "a sedan as an item");
        CompoundTag tag = new CompoundTag();
        sedan.saveWithoutId(tag);
        CarEntity other = ModEntities.car(CarType.SEDAN).create(helper.getLevel());
        other.load(tag);
        check(helper, other.color() == CHROME, "a sedan saved and loaded");

        // Dyed on the crafting grid.
        ItemStack hood = CustomPartItem.stack(Fitted.tight(CustomParts.get(build.get(PartSlot.HOOD).part().id())).withColor(CANDY));
        CraftingInput grid = CraftingInput.of(2, 1, List.of(hood, new ItemStack(Items.LIME_DYE)));
        RecipeHolder<CraftingRecipe> recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel()).orElse(null);
        check(helper, recipe != null, "a part dyes on the crafting grid");
        int dyed = CustomPartItem.fitted(recipe.value().assemble(grid, helper.getLevel().registryAccess()), 0).color();
        check(helper, Paint.finish(dyed) == PaintFinish.CANDY && Paint.rgb(dyed) != Paint.rgb(CANDY), "and is still candy: " + Paint.hex(dyed));

        // A better finish is worth something.
        long last = 0;
        for (PaintFinish finish : List.of(PaintFinish.STANDARD, PaintFinish.MATTE, PaintFinish.METALLIC, PaintFinish.CHROME, PaintFinish.SHIFT)) {
            long worth = Worth.of(type, Examples.of(type).painted(Paint.of(0xAA3311, finish, null)), CarCondition.NEW, 0.0F).total();
            check(helper, worth > last && (last == 0 || worth < last * 1.15), finish + " paint is worth a bit more: " + worth + " after " + last);
            last = worth;
        }
        helper.succeed();
    }

    /** Everything there is to paint with can be made, and every finish has something to be mixed from. */
    @GameTest(template = EMPTY)
    public static void paintsCanBeMixed(GameTestHelper helper) {
        for (Item item : new Item[] {ModItems.PAINT_BOOTH.get(), ModItems.BOOTH_FLOOR.get(), ModItems.BOOTH_WALL.get(), ModItems.BOOTH_LIGHT.get(), ModItems.SPRAY_GUN.get()}) {
            check(helper, helper.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                    .anyMatch(recipe -> recipe.value().getResultItem(helper.getLevel().registryAccess()).is(item)), item + " has a recipe");
        }
        for (PaintFinish finish : PaintFinish.SPRAYED) {
            List<PaintCost.Need> needs = PaintCost.of(Paint.of(Paint.rgb(DyeColor.BLUE), finish, DyeColor.LIME), 3);
            check(helper, needs.getFirst().example().is(Items.BLUE_DYE) && needs.getFirst().count() == 3, finish + " takes its dye");
            check(helper, finish.hasSecond() == needs.stream().anyMatch(need -> need.example().is(Items.LIME_DYE) && need.count() == 3), finish + " and its second one's");
            check(helper, needs.size() == 1 + (finish.hasSecond() ? 1 : 0) + (finish == PaintFinish.STANDARD ? 0 : 1), finish + " takes " + needs);
            check(helper, finish == PaintFinish.STANDARD || BuiltInRegistries.ITEM.getTag(finish.ingredient).isPresent()
                    && needs.getLast().count() == 3 * finish.amount, finish + " takes what it's made with");
        }
        List<PaintCost.Need> same = PaintCost.of(Paint.of(Paint.rgb(DyeColor.LIME), PaintFinish.PEARL, DyeColor.LIME), 2);
        check(helper, same.size() == 2 && same.getFirst().count() == 4, "twice of one dye if both colors are the same: " + same);
        helper.succeed();
    }

    // ---- the booth ----

    private static PaintBoothBlockEntity booth(GameTestHelper helper, boolean floor, boolean roof) {
        helper.setBlock(CONSOLE, ModBlocks.PAINT_BOOTH.get().defaultBlockState().setValue(PaintBoothBlock.FACING, Direction.WEST));
        for (int x = 1; floor && x <= 7; x++) {
            for (int z = 1; z <= 9; z++) {
                helper.setBlock(new BlockPos(x, 1, z), ModBlocks.BOOTH_FLOOR.get().defaultBlockState());
            }
        }
        if (roof) {
            roof(helper, Blocks.GLASS);
        }
        return (PaintBoothBlockEntity) helper.getBlockEntity(CONSOLE);
    }

    private static void roof(GameTestHelper helper, Block block) {
        for (int x = 1; x <= 7; x++) {
            for (int z = 1; z <= 9; z++) {
                helper.setBlock(new BlockPos(x, 5, z), block.defaultBlockState());
            }
        }
    }

    private static CarEntity inBooth(GameTestHelper helper, CarType type, ServerPlayer owner) {
        CarEntity car = CarGameTests.vehicle(helper, type, 4.5, 5.0);
        car.setPos(car.getX(), car.getY() + 0.125, car.getZ());
        if (car instanceof CustomCar custom) {
            custom.setBuild(Examples.of(type));
        }
        car.setOwner(owner);
        return car;
    }

    private static ServerPlayer painter(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(CONSOLE.west())));
        return player;
    }

    /** What a booth needs before it'll paint: a floor with a car on it, a roof, its owner, and what the paint's made of. */
    @GameTest(template = "yard", timeoutTicks = 100, skyAccess = true)
    public static void boothsNeedAFloorAndARoof(GameTestHelper helper) {
        ServerPlayer player = painter(helper);
        ServerPlayer stranger = painter(helper);
        Runnable done = () -> leave(helper, player, stranger);
        PaintBoothBlockEntity booth = booth(helper, false, false);
        run(helper, done, () -> {
            CarEntity car = inBooth(helper, CarType.SEDAN, player);
            check(helper, booth.status(player) == Status.NO_FLOOR && booth.car() == null, "a car on the bare ground: " + booth.status(player));
            car.discard();
            booth(helper, true, false);
        });
        helper.runAfterDelay(22, () -> run(helper, done, () -> {
            check(helper, booth.status(player) == Status.NO_CAR, "a floor and no car: " + booth.status(player));
            CarEntity car = inBooth(helper, CarType.SEDAN, player);
            check(helper, booth.car() == car && booth.status(player) == Status.NO_ROOF, "no roof: " + booth.status(player));
            roof(helper, Blocks.GLASS);
            check(helper, booth.status(player) == Status.READY, "glass will do for a roof: " + booth.status(player));
            check(helper, booth.status(stranger) == Status.NOT_YOURS && !booth.start(stranger, 0x00FF00, PaintScope.WHOLE), "not somebody else's car");
            player.startRiding(car, true);
            check(helper, booth.status(player) == Status.MOVING, "not with somebody in it: " + booth.status(player));
            player.stopRiding();
            // Chrome on a sedan takes three pots.
            check(helper, !booth.start(player, CHROME, PaintScope.WHOLE), "not for nothing");
            player.getInventory().add(new ItemStack(Items.LIGHT_GRAY_DYE, 16));
            player.getInventory().add(new ItemStack(Items.WHITE_DYE, 16));
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 5));
            check(helper, !booth.start(player, CHROME, PaintScope.WHOLE) && held(player, Items.IRON_INGOT) == 5, "nor for too little, which it leaves alone");
            check(helper, !booth.start(player, CHROME, PaintScope.of(PartSlot.HOOD)), "a sedan has no parts to pick");
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 5));
            check(helper, booth.start(player, CHROME, PaintScope.WHOLE) && booth.isSpraying() && booth.status(player) == Status.SPRAYING, "chrome");
            check(helper, held(player, Items.IRON_INGOT) == 4 && held(player, Items.LIGHT_GRAY_DYE) + held(player, Items.WHITE_DYE) == 29, "three pots of it");
            check(helper, !booth.start(player, SHIFT, PaintScope.WHOLE), "one job at a time");
        }));
        // Off it goes, before it's done.
        helper.runAfterDelay(30, () -> run(helper, done, () -> {
            check(helper, booth.isSpraying(), "still at it");
            booth.setBlockState(booth.getBlockState());
            CarEntity car = booth.car();
            check(helper, car != null && car.color() != CHROME, "and not done yet");
            car.setPos(car.position().add(0.0, 0.0, 14.0));
        }));
        helper.runAfterDelay(50, () -> run(helper, done, () -> {
            check(helper, !booth.isSpraying(), "it stops when the car's gone");
            done.run();
            helper.succeed();
        }));
    }

    /** A custom car in the booth, sprayed from its nose to its tail; then only its wheels; then only one door. */
    @GameTest(template = "yard", timeoutTicks = 500)
    public static void boothsPaintCustomCars(GameTestHelper helper) {
        ServerPlayer player = painter(helper);
        Runnable done = () -> leave(helper, player);
        PaintBoothBlockEntity booth = booth(helper, true, true);
        CustomCar car = (CustomCar) inBooth(helper, CarType.SPORT_FRAME, player);
        // One door's too rusty for paint, and the underglow isn't painted.
        car.setBuild(car.build().with(PartSlot.DOOR_FL, car.build().get(PartSlot.DOOR_FL).withRust(Rust.ROTTEN)).with(PartSlot.UNDERGLOW, Fitted.tight(CustomParts.get("underglow_neon"))));
        Build before = car.build();
        List<PaintScope.Spot> spots = PaintScope.WHOLE.spots(car);
        int pots = PaintScope.WHOLE.pots(car);
        run(helper, done, () -> {
            check(helper, booth.status(player) == Status.READY, "ready: " + booth.status(player));
            check(helper, spots.size() > 12 && pots >= 2 && pots <= 4, spots.size() + " parts take " + pots + " pots");
            for (int i = 1; i < spots.size(); i++) {
                check(helper, spots.get(i - 1).along() <= spots.get(i).along(), "from its nose to its tail");
            }
            for (PartSlot slot : new PartSlot[] {PartSlot.DOOR_FL, PartSlot.UNDERGLOW, PartSlot.ENGINE, PartSlot.WINDSHIELD}) {
                check(helper, spots.stream().noneMatch(spot -> spot.slot() == slot) || slot == PartSlot.WINDSHIELD, slot.id() + " is left alone");
            }
            player.getInventory().add(new ItemStack(Items.CYAN_DYE, 64));
            player.getInventory().add(new ItemStack(Items.PURPLE_DYE, 64));
            player.getInventory().add(new ItemStack(Items.AMETHYST_SHARD, 64));
            check(helper, booth.start(player, SHIFT, PaintScope.WHOLE), "color-shift all over");
            check(helper, held(player, Items.CYAN_DYE) == 64 - pots && held(player, Items.PURPLE_DYE) == 64 - pots
                    && held(player, Items.AMETHYST_SHARD) == 64 - pots * PaintFinish.SHIFT.amount, "what " + pots + " pots take");
        });
        boolean[] halfway = new boolean[1];
        helper.onEachTick(() -> {
            if (booth.isSpraying() && booth.progress() > 0.45F && booth.progress() < 0.55F) {
                halfway[0] |= car.build().get(PartSlot.HOOD).color() == SHIFT && spots.getLast().slot() != null
                        && car.build().get(spots.getLast().slot()).color() != SHIFT;
            }
        });
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(!booth.isSpraying(), "still spraying")).thenExecute(() -> run(helper, done, () -> {
            check(helper, halfway[0], "halfway through, the front's done and the back isn't");
            for (PaintScope.Spot spot : spots) {
                check(helper, (spot.slot() == null ? car.color() : car.build().get(spot.slot()).color()) == SHIFT, "painted: " + spot);
            }
            for (PartSlot slot : new PartSlot[] {PartSlot.DOOR_FL, PartSlot.UNDERGLOW, PartSlot.ENGINE}) {
                check(helper, car.build().get(slot).equals(before.get(slot)), slot.id() + " is as it was");
            }
            check(helper, PaintBoothBlockEntity.isDone(car, SHIFT, PaintScope.WHOLE) && !booth.start(player, SHIFT, PaintScope.WHOLE), "it isn't done twice");
            check(helper, earned(player, "fresh_paint") && !earned(player, "all_that_glitters") && !earned(player, "hall_of_mirrors"), "an advancement for it");
            // The wheels in candy, in creative, for nothing.
            player.setGameMode(GameType.CREATIVE);
            check(helper, booth.start(player, CANDY, PaintScope.of(PaintScope.Group.WHEELS)), "candy wheels, for nothing");
            // As the world's saved and loaded in the middle of it.
            CompoundTag saved = booth.saveWithoutMetadata(helper.getLevel().registryAccess());
            booth.loadWithComponents(saved, helper.getLevel().registryAccess());
            check(helper, booth.isSpraying() && booth.mixed() == CANDY, "it goes on after a save");
        })).thenWaitUntil(() -> helper.assertTrue(!booth.isSpraying(), "still spraying")).thenExecute(() -> run(helper, done, () -> {
            check(helper, car.build().get(PartSlot.RIM_FL).color() == CANDY && car.build().get(PartSlot.RIM_RR).color() == CANDY
                    && car.build().get(PartSlot.HOOD).color() == SHIFT && car.color() == SHIFT, "only the wheels");
            check(helper, booth.start(player, CHROME, PaintScope.of(PartSlot.DOOR_FR)), "one door in chrome");
        })).thenWaitUntil(() -> helper.assertTrue(!booth.isSpraying(), "still spraying")).thenExecute(() -> run(helper, done, () -> {
            check(helper, car.build().get(PartSlot.DOOR_FR).color() == CHROME && car.build().get(PartSlot.HOOD).color() == SHIFT, "only the door: " + car.build().get(PartSlot.DOOR_FR) + ", " + car.build().get(PartSlot.HOOD));
            check(helper, !earned(player, "hall_of_mirrors"), "one door's no hall of mirrors");
            check(helper, !booth.start(player, CHROME, PaintScope.of(PartSlot.DOOR_FL)), "nor does paint stick to rust");
            done.run();
        })).thenSucceed();
    }

    /** A sedan turns all over at once; and chrome from end to end is an advancement. */
    @GameTest(template = "yard", timeoutTicks = 300)
    public static void boothsPaintRegularCars(GameTestHelper helper) {
        ServerPlayer player = painter(helper);
        Runnable done = () -> leave(helper, player);
        PaintBoothBlockEntity booth = booth(helper, true, true);
        CarEntity car = inBooth(helper, CarType.SEDAN, player);
        car.setColor(0x202020);
        Set<Integer> seen = new HashSet<>();
        run(helper, done, () -> {
            player.setGameMode(GameType.CREATIVE);
            check(helper, booth.start(player, CHROME, PaintScope.WHOLE), "chrome on a sedan: " + booth.status(player));
        });
        helper.onEachTick(() -> seen.add(car.color()));
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(!booth.isSpraying(), "still spraying")).thenExecute(() -> run(helper, done, () -> {
            check(helper, car.color() == CHROME && seen.size() > 5, "bit by bit: " + seen.size());
            check(helper, earned(player, "hall_of_mirrors"), "a hall of mirrors");
            done.run();
        })).thenSucceed();
    }

    // ---- the spray gun ----

    @GameTest(template = "yard")
    public static void sprayGunsPaintPartByPart(GameTestHelper helper) {
        ServerPlayer player = painter(helper);
        ServerPlayer stranger = painter(helper);
        Runnable done = () -> leave(helper, player, stranger);
        run(helper, done, () -> {
            PaintBoothBlockEntity booth = booth(helper, false, false);
            PaintBoothMenu menu = PaintBoothMenu.create(1, player, booth);
            ItemStack gun = new ItemStack(ModItems.SPRAY_GUN.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, gun);
            CustomCar car = (CustomCar) CarGameTests.vehicle(helper, CarType.SPORT_FRAME, 4.5, 12.0);
            car.setBuild(Examples.of(CarType.SPORT_FRAME));
            car.setOwner(player);
            Build before = car.build();
            check(helper, !Assembly.paint(player, car, gun, PartSlot.HOOD, false) && car.build().equals(before), "an empty one does nothing");
            // Filled at the console, with no car or floor there.
            menu.act(player, PaintBoothPayload.FILL, CANDY, PaintScope.WHOLE);
            check(helper, SprayGunItem.load(gun) == null, "it isn't filled for nothing");
            player.getInventory().add(new ItemStack(Items.ORANGE_DYE, 2));
            player.getInventory().add(new ItemStack(Items.SUGAR, 5));
            menu.act(player, PaintBoothPayload.FILL, CANDY, PaintScope.WHOLE);
            check(helper, new SprayGunItem.Load(CANDY, SprayGunItem.FULL).equals(SprayGunItem.load(gun)), "full of candy orange: " + SprayGunItem.load(gun));
            check(helper, held(player, Items.ORANGE_DYE) == 1 && held(player, Items.SUGAR) == 3, "for one pot");
            menu.act(player, PaintBoothPayload.FILL, CANDY, PaintScope.WHOLE);
            check(helper, held(player, Items.ORANGE_DYE) == 1, "a full one isn't filled again");

            check(helper, Assembly.paint(player, car, gun, PartSlot.HOOD, false) && car.build().get(PartSlot.HOOD).color() == CANDY
                    && car.build().get(PartSlot.REAR_BUMPER).equals(before.get(PartSlot.REAR_BUMPER)), "the hood, and nothing else");
            check(helper, SprayGunItem.load(gun).left() == 7, "seven more to go");
            check(helper, !Assembly.paint(player, car, gun, PartSlot.HOOD, false) && SprayGunItem.load(gun).left() == 7, "nothing's used on what's done already");
            check(helper, !Assembly.paint(player, car, gun, null, true), "it doesn't do the whole car in one go");
            check(helper, Assembly.paint(player, car, gun, null, false) && car.color() == CANDY && SprayGunItem.load(gun).left() == 6, "the frame");
            check(helper, earned(player, "fresh_paint"), "it counts as fresh paint");
            car.setLocked(true);
            ItemStack theirs = SprayGunItem.filled(new ItemStack(ModItems.SPRAY_GUN.get()), CHROME);
            stranger.setItemInHand(InteractionHand.MAIN_HAND, theirs);
            check(helper, !Assembly.paint(stranger, car, theirs, PartSlot.REAR_BUMPER, false) && SprayGunItem.load(theirs).left() == 8, "nobody else's car");

            // A car from the factory takes a full gun.
            CarEntity sedan = CarGameTests.vehicle(helper, CarType.SEDAN, 4.5, 20.0);
            sedan.setOwner(player);
            int blue = sedan.color();
            SprayGunItem.useOn(sedan, player, gun);
            check(helper, sedan.color() == blue && SprayGunItem.load(gun).left() == 6, "not with six parts' worth");
            SprayGunItem.useOn(sedan, stranger, theirs);
            check(helper, sedan.color() == blue, "nor somebody else's");
            SprayGunItem.filled(gun, SHIFT);
            SprayGunItem.useOn(sedan, player, gun);
            check(helper, sedan.color() == SHIFT && SprayGunItem.load(gun) == null && !gun.has(ModDataComponents.SPRAY.get()), "a full one, and it's empty after");

            // An engine on a stand.
            BlockPos at = new BlockPos(2, 1, 6);
            helper.setBlock(at, ModBlocks.ENGINE_STAND.get().defaultBlockState());
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(at);
            stand.put(new ItemStack(ModItems.customPart(CustomParts.get("engine_i6"))));
            SprayGunItem.filled(gun, CHROME);
            check(helper, Assembly.paint(player, stand, gun, null, false) && stand.engine().color() == CHROME, "a chrome engine block");
            check(helper, SprayGunItem.load(gun).left() == 7, "which is one part");
        });
        done.run();
        helper.succeed();
    }

    /** Which parts each button on the booth's screen paints: every part that takes paint is on one of them, and no part's on two. */
    @GameTest(template = EMPTY)
    public static void everyPartIsOnOneButton(GameTestHelper helper) {
        int mechanical = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            CustomCar car = (CustomCar) CarGameTests.car(helper, type);
            car.setBuild(Examples.of(type).with(PartSlot.ENGINE, Examples.engines().getFirst()));
            for (PartSlot slot : car.build().slots()) {
                if (slot == PartSlot.UNDERGLOW || !Assembly.takesPaint(car.layout(), slot)) {
                    continue;
                }
                long on = PaintScope.Group.ALL.stream().skip(1).filter(group -> PaintScope.of(group).spots(car).stream().anyMatch(spot -> spot.slot() == slot)).count();
                // (What's inside keeps the color it was given, unless it's done by itself.)
                boolean inside = com.reiko.cars.custom.Build.isOwnColor(slot, type.isBike());
                check(helper, on == (inside ? 0 : 1), type.id() + ": " + slot.id() + " is on " + on + " buttons");
                check(helper, slot == PartSlot.ENGINE || inside || PaintScope.WHOLE.spots(car).stream().anyMatch(spot -> spot.slot() == slot), slot.id() + " is part of the whole car");
                check(helper, PaintScope.of(slot).spots(car).size() == 1 && PaintScope.of(slot).slot() == slot && PaintScope.of(slot).pots(car) == 1, slot.id() + " on its own");
            }
            mechanical += PaintScope.of(PaintScope.Group.MECHANICAL).spots(car).size();
            car.discard();
        }
        check(helper, mechanical > 0, "some of what's under the hood takes paint");
        helper.succeed();
    }
}
