package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.sale.DealershipBlockEntity;
import com.reiko.cars.sale.DealershipMenu;
import com.reiko.cars.sale.SaleService;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.tuning.TuningBenchBlockEntity;
import com.reiko.cars.tuning.TuningKit;
import com.reiko.cars.tuning.TuningService;
import com.reiko.economy.api.EconomyApi;
import com.reiko.economy.shop.ShopActionResult;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Selling custom cars for what their parts are worth, painting liveries on them, and saving and sharing them as blueprints. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CustomCarTradeGameTests {
    private static final String EMPTY = "empty";

    private CustomCarTradeGameTests() {
    }

    private static CustomCar car(GameTestHelper helper, CarType type) {
        return (CustomCar) CarGameTests.car(helper, type);
    }

    private static long worth(CarType type, Build build) {
        return Worth.of(type, build, CarCondition.NEW, 0.0F).total();
    }

    // ---- selling ----

    /** Every example's worth something sensible, and better parts, wear, dirt and missing parts all show in the price. */
    @GameTest(template = EMPTY)
    public static void customCarsAreWorthTheirParts(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                long worth = worth(type, Examples.of(type));
                ReikoCars.LOGGER.info("A new {} is worth {}", type.id(), EconomyApi.get().format(worth));
                check(helper, worth > (type.isLittle() ? 15_000 : 30_000) && worth < 1_000_000, type.id() + " is worth " + worth);
                check(helper, worth(type, Build.EMPTY) < worth / 4, "far more than its frame");
            }
        }
        CarType type = CarType.MIDSIZE_FRAME;
        Build build = Examples.of(type);
        long usual = worth(type, build);
        Fitted engine = build.get(PartSlot.ENGINE);
        long last = 0;
        for (Grade grade : Grade.values()) {
            long worth = worth(type, build.with(PartSlot.ENGINE, new Fitted(engine.part(), grade, engine.bolts(), engine.color())));
            check(helper, worth > last, "a " + grade + " engine adds to it: " + worth + " after " + last);
            last = worth;
        }
        check(helper, worth(type, build.without(PartSlot.SPOILER).without(PartSlot.ROOF_EXTRA)) < usual, "less without the board on the roof");
        check(helper, worth(type, build.without(PartSlot.TRANSMISSION)) < usual * 0.75, "a lot less if it won't run");
        Worth worn = Worth.of(type, build, new CarCondition(0.0F, 0.0F, 0.0F, 0.0F, 0.0F), 0.0F);
        check(helper, worn.wear() < 0 && worn.total() < usual * 0.6 && worn.total() >= usual * Worth.WORN_OUT, "worn out, it's worth " + worn);
        long tires = Worth.of(type, build, new CarCondition(1.0F, 1.0F, 0.0F, 1.0F, 1.0F), 0.0F).total();
        long body = Worth.of(type, build, new CarCondition(1.0F, 1.0F, 1.0F, 1.0F, 0.0F), 0.0F).total();
        check(helper, body < tires && tires < usual, "bald tires cost less than a battered body: " + tires + ", " + body);
        check(helper, Worth.of(type, build, CarCondition.NEW, 1.0F).dirt() < 0, "dirt takes some off");
        helper.succeed();
    }

    @GameTest(template = "yard")
    public static void dealershipsBuyCustomCars(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        EconomyApi eco = EconomyApi.get();
        ServerPlayer dealer = join(helper);
        ServerPlayer customer = join(helper);
        run(helper, () -> leave(helper, dealer, customer), () -> {
            BlockPos desk = new BlockPos(5, 1, 2);
            helper.setBlock(desk, ModBlocks.DEALERSHIP.get().defaultBlockState());
            DealershipBlockEntity lot = (DealershipBlockEntity) helper.getBlockEntity(desk);
            lot.setOwner(dealer);
            eco.deposit(server, dealer.getUUID(), 1_000_000, "test");
            CustomCar car = (CustomCar) CarGameTests.vehicle(helper, CarType.HOT_ROD_FRAME, 5.0, 8.0);
            car.setBuild(Examples.of(CarType.HOT_ROD_FRAME));
            car.setOwner(customer);
            check(helper, SaleService.offerFor(lot, car) == 0 && !SaleService.tradeIn(customer, lot, car, 0).success(), "not taking custom cars yet");
            check(helper, !SaleService.setCustomPercent(customer, lot, "80").success(), "only the dealer says what they pay");
            check(helper, !SaleService.setCustomPercent(dealer, lot, "501").success() && !SaleService.setCustomPercent(dealer, lot, "lots").success(),
                    "in percent, within reason");
            check(helper, SaleService.setCustomPercent(dealer, lot, "80").success() && lot.customPercent() == 80, "80% of what they're worth");
            long worth = Worth.of(car).total();
            long offer = SaleService.offerFor(lot, car);
            helper.assertValueEqual(offer, Math.round(worth * 0.8), "what's offered");

            DealershipMenu menu = DealershipMenu.create(0, customer, lot);
            menu.clickMenuButton(customer, DealershipMenu.TAB_TRADE);
            check(helper, menu.carType() == CarType.HOT_ROD_FRAME && menu.carId() == car.getId() && menu.carOffer() == offer, "the screen offers it");

            CompoundTag saved = lot.saveWithoutMetadata(server.registryAccess());
            lot.setCustomPercent(0);
            lot.loadWithComponents(saved, server.registryAccess());
            helper.assertValueEqual(lot.customPercent(), 80, "the percentage it saved");

            car.setBuild(car.build().without(PartSlot.NITROUS).without(PartSlot.SEATS));
            check(helper, !SaleService.tradeIn(customer, lot, car, offer).success(), "no taking the seats out after the price is agreed");
            offer = SaleService.offerFor(lot, car);
            long before = eco.getBalance(server, customer.getUUID());
            ShopActionResult sold = SaleService.tradeIn(customer, lot, car, offer);
            check(helper, sold.success(), "sold: " + sold.message().getString());
            helper.assertValueEqual(eco.getBalance(server, customer.getUUID()), before + offer, "paid the offer");
            check(helper, dealer.getUUID().equals(car.owner()), "it's the dealer's car now");
        });
        leave(helper, dealer, customer);
        helper.succeed();
    }

    // ---- liveries ----

    @GameTest(template = "yard")
    public static void customCarsTakeLiveries(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, driver, stranger), () -> {
            for (int number : new int[] {0, 7, 99}) {
                for (Livery.Stripes stripes : Livery.Stripes.values()) {
                    for (Livery.Flames flames : Livery.Flames.values()) {
                        for (Livery.TwoTone twoTone : Livery.TwoTone.values()) {
                            Livery livery = Livery.of(number, null).withStripes(DyeColor.RED, stripes).withFlames(Livery.FIRE, flames).withSecond(DyeColor.BLACK, twoTone);
                            helper.assertValueEqual(Livery.unpack(livery.pack()), livery, "packs and unpacks");
                        }
                    }
                }
            }
            // What cars were saved with before there was more than a number and stripes.
            helper.assertValueEqual(Livery.unpack(27 | DyeColor.WHITE.getId() + 1 << 7), Livery.of(27, DyeColor.WHITE), "an old save");

            BlockPos at = new BlockPos(5, 1, 2);
            helper.setBlock(at, ModBlocks.TUNING_BENCH.get().defaultBlockState());
            TuningBenchBlockEntity bench = (TuningBenchBlockEntity) helper.getBlockEntity(at);
            CustomCar car = (CustomCar) CarGameTests.vehicle(helper, CarType.HOT_ROD_FRAME, 5.0, 6.0);
            car.setBuild(Examples.of(CarType.HOT_ROD_FRAME));
            car.setOwner(driver);
            Livery livery = Livery.of(32, null).withFlames(Livery.FIRE, Livery.Flames.LONG).withSecond(DyeColor.WHITE, Livery.TwoTone.ROOF);
            check(helper, !TuningService.setLivery(stranger, bench, car, livery).success(), "only its owner has it painted");
            ShopActionResult painted = TuningService.setLivery(driver, bench, car, livery);
            check(helper, painted.success() && car.livery().equals(livery), "painted: " + painted.message().getString());
            helper.assertValueEqual(car.toItem().get(ModDataComponents.LIVERY.get()), livery, "the livery on the item");
            check(helper, earned(helper, driver, "flames_make_it_faster"), "flames are an advancement");
            driver.getInventory().add(new ItemStack(ModItems.kit(TuningKit.TURBO)));
            check(helper, !TuningService.fitOwn(driver, bench, car, TuningKit.TURBO).success() && TuningService.carried(driver, TuningKit.TURBO) == 1,
                    "kits still don't go on it");
            car.discard();
            CarEntity sedan = CarGameTests.vehicle(helper, CarType.SEDAN, 5.0, 6.0);
            sedan.setOwner(driver);
            check(helper, TuningService.setLivery(driver, bench, sedan, livery).success() && sedan.livery().equals(Livery.of(32, null)), "only a number on a sedan");
        });
        leave(helper, driver, stranger);
        helper.succeed();
    }

    // ---- blueprints ----

    /** A code says all there is to say about a car, however it's been sent; and one that's been cut short or tampered with says so. */
    @GameTest(template = EMPTY)
    public static void blueprintCodesShareCars(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                Blueprint blueprint = new Blueprint("Number " + type.ordinal(), "Someone", type, Examples.of(type), Examples.color(type),
                        Livery.of(8, DyeColor.WHITE).withFlames(Livery.FIRE, Livery.Flames.NOSE));
                String code = blueprint.code();
                ReikoCars.LOGGER.info("The code for a {} is {} long", type.id(), code.length());
                check(helper, code.length() < 1900, "short enough for a chat message: " + code.length());
                Blueprint.Reading reading = Blueprint.read("Here you go: " + code + " have fun!");
                check(helper, blueprint.equals(reading.blueprint()) && reading.problem() == null, type.id() + " came out the same");
            }
        }
        Blueprint blueprint = new Blueprint("  My \u00a7cCar\n ", "Me", CarType.HOT_ROD_FRAME,
                Examples.of(CarType.HOT_ROD_FRAME).with(PartSlot.ENGINE, new Fitted(CustomParts.get("engine_v12"), Grade.RACE, 0, 0x123456)), 0xAA3300, Livery.PLAIN);
        check(helper, blueprint.name().equals("My cCar"), "no colors or new lines in a name: " + blueprint.name());
        check(helper, blueprint.build().get(PartSlot.ENGINE).isTight() && blueprint.stats().canRun(), "its bolts are tight");
        String code = blueprint.code();
        String broken = code.substring(0, 60) + "\r\n" + code.substring(60);
        helper.assertValueEqual(Blueprint.read(broken).blueprint(), blueprint, "broken over two lines");
        for (String bad : new String[] {"", "hello", code.substring(0, code.length() - 9), code.replace(code.substring(40, 43), "AAA"), "RCM1-", "RCM1-AAAA", "RCM1-%%%"}) {
            Blueprint.Reading reading = Blueprint.read(bad);
            check(helper, reading.blueprint() == null && reading.problem() != null, "not a blueprint: " + bad);
        }
        CompoundTag tag = (CompoundTag) Blueprint.CODEC.encodeStart(NbtOps.INSTANCE, blueprint).getOrThrow();
        CompoundTag hood = new CompoundTag();
        hood.putString("part", "hood_from_the_future");
        tag.getCompound("build").put("hood", hood);
        Blueprint partly = Blueprint.CODEC.parse(NbtOps.INSTANCE, tag).resultOrPartial().orElse(null);
        check(helper, partly != null && partly.build().equals(blueprint.build().without(PartSlot.HOOD)), "a part that's not in this version is left out");
        helper.succeed();
    }

    @GameTest(template = "yard")
    public static void blueprintsAreDrawnAndCopied(GameTestHelper helper) {
        ServerPlayer builder = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, builder, stranger), () -> {
            CustomCar car = (CustomCar) CarGameTests.vehicle(helper, CarType.BUGGY_FRAME, 5.0, 6.0);
            car.setOwner(builder);
            builder.setGameMode(GameType.SURVIVAL);
            stranger.setGameMode(GameType.SURVIVAL);
            builder.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLUEPRINT.get(), 3));
            stranger.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLUEPRINT.get()));
            car.interact(builder, InteractionHand.MAIN_HAND);
            check(helper, BlueprintItem.carriedBy(builder) == null, "there's nothing on it to draw yet");
            car.setBuild(Examples.of(CarType.BUGGY_FRAME).with(PartSlot.HEADLIGHTS, new Fitted(CustomParts.get("lights_rally"), Grade.STOCK, 1, 0xFFFFFF)));
            car.setLivery(Livery.of(64, DyeColor.BLACK));
            car.interact(stranger, InteractionHand.MAIN_HAND);
            check(helper, BlueprintItem.carriedBy(stranger) == null, "nobody draws someone else's car");
            car.interact(builder, InteractionHand.MAIN_HAND);
            Blueprint drawn = BlueprintItem.carriedBy(builder);
            check(helper, drawn != null && drawn.build().equals(car.build().tightened()) && drawn.color() == car.color() && drawn.livery().equals(car.livery())
                    && drawn.author().equals(builder.getGameProfile().getName()), "it's all there: " + drawn);
            check(helper, builder.getMainHandItem().getCount() == 2, "one blank used");
            check(helper, earned(helper, builder, "on_paper") && !earned(helper, stranger, "on_paper"), "and that's an advancement");

            // Two blanks and the blueprint make two more, and it's kept.
            var recipes = helper.getLevel().getRecipeManager();
            CraftingInput grid = CraftingInput.of(3, 1, List.of(new ItemStack(ModItems.BLUEPRINT.get(), 5), BlueprintItem.stack(drawn), new ItemStack(ModItems.BLUEPRINT.get())));
            CraftingRecipe recipe = recipes.getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel()).orElseThrow().value();
            ItemStack copies = recipe.assemble(grid, helper.getLevel().registryAccess());
            check(helper, copies.getCount() == 2 && drawn.equals(BlueprintItem.of(copies)), "two copies");
            check(helper, drawn.equals(BlueprintItem.of(recipe.getRemainingItems(grid).get(1))), "and the first one back");
            CraftingInput two = CraftingInput.of(2, 1, List.of(BlueprintItem.stack(drawn), BlueprintItem.stack(drawn)));
            check(helper, recipes.getRecipeFor(RecipeType.CRAFTING, two, helper.getLevel()).isEmpty(), "two of them don't make anything");

            // A friend's, from its code; and another name for it.
            check(helper, !BlueprintItem.draw(stranger, InteractionHand.MAIN_HAND, "RCM1-nonsense") && BlueprintItem.carriedBy(stranger) == null, "not from nonsense");
            check(helper, BlueprintItem.draw(stranger, InteractionHand.MAIN_HAND, drawn.code()) && drawn.equals(BlueprintItem.carriedBy(stranger)), "from its code");
            check(helper, !BlueprintItem.draw(stranger, InteractionHand.MAIN_HAND, drawn.code()), "not over a car that's drawn already");
            check(helper, BlueprintItem.rename(stranger, InteractionHand.MAIN_HAND, "Dune Hopper") && BlueprintItem.carriedBy(stranger).name().equals("Dune Hopper")
                    && BlueprintItem.carriedBy(stranger).author().equals(builder.getGameProfile().getName()), "called something else, still drawn by the same hand");
        });
        leave(helper, builder, stranger);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void blueprintsListWhatsStillToGet(GameTestHelper helper) {
        CarType type = CarType.SPORT_FRAME;
        Build build = Examples.of(type).with(PartSlot.ENGINE, new Fitted(CustomParts.get("engine_v12"), Grade.SPORT, 0, Fitted.PRIMER));
        Blueprint blueprint = new Blueprint("", "", type, build, 0xFF0000, Livery.PLAIN);
        ShoppingList list = ShoppingList.of(blueprint, null, List.of());
        check(helper, list.needed() == build.size() + 1 && list.missing() == list.needed(), "every part and the frame");
        ShoppingList.Line rims = line(list, "rim_forged");
        check(helper, rims.needed() == 4 && rims.missing() == 4, "four rims: " + rims);

        // A stock engine won't do for a sport one, and a race one will. A spare rim's no help to anything else.
        List<ItemStack> carried = List.of(CustomPartItem.stack(Fitted.tight(CustomParts.get("engine_v12"))), new ItemStack(ModItems.customPart(CustomParts.get("rim_forged")), 6),
                new ItemStack(ModItems.car(type)), ItemStack.EMPTY);
        list = ShoppingList.of(blueprint, null, carried);
        check(helper, line(list, "engine_v12").missing() == 1 && line(list, "rim_forged").carried() == 4, "a stock engine and enough rims");
        helper.assertValueEqual(list.missing(), list.needed() - 5, "still to get");
        ItemStack race = CustomPartItem.withGrade(new ItemStack(ModItems.customPart(CustomParts.get("engine_v12"))), Grade.RACE);
        check(helper, line(ShoppingList.of(blueprint, null, List.of(race)), "engine_v12").missing() == 0, "a race engine's better than what it asks for");

        CustomCar car = car(helper, type);
        car.setBuild(Build.EMPTY.with(PartSlot.RIM_FL, Fitted.tight(CustomParts.get("rim_forged"))).with(PartSlot.RIM_FR, Fitted.tight(CustomParts.get("rim_steel"))));
        list = ShoppingList.of(blueprint, car, List.of(new ItemStack(ModItems.customPart(CustomParts.get("rim_forged")), 2)));
        rims = line(list, "rim_forged");
        check(helper, rims.fitted() == 1 && rims.carried() == 2 && rims.missing() == 1 && list.fitted() == 2, "one on the car, two in hand, one to make: " + rims);
        car.setBuild(build);
        check(helper, ShoppingList.of(blueprint, car, List.of()).missing() == 0, "it's built");
        CustomCar other = car(helper, CarType.VAN_FRAME);
        other.setBuild(build);
        check(helper, ShoppingList.of(blueprint, other, List.of()).fitted() == 0, "that's another frame");

        // What the bench takes for it: as much as each recipe says, all told.
        var recipes = PartRecipe.sorted(helper.getLevel().getRecipeManager());
        Blueprint small = new Blueprint("", "", type, Build.EMPTY.with(PartSlot.TIRE_FL, Fitted.tight(CustomParts.get("tire_slick")))
                .with(PartSlot.TIRE_FR, Fitted.tight(CustomParts.get("tire_slick"))), 0, Livery.PLAIN);
        list = ShoppingList.of(small, null, List.of(new ItemStack(ModItems.car(type))));
        int one = recipes.get(line(list, "tire_slick").recipeIndex(recipes)).value().materials(Grade.STOCK).stream().mapToInt(SizedIngredient::count).sum();
        helper.assertValueEqual(list.materials(recipes).stream().mapToInt(SizedIngredient::count).sum(), one * 2, "materials for two tires");
        for (CarType each : CarType.values()) {
            if (each.isCustom()) {
                for (ShoppingList.Line line : ShoppingList.of(new Blueprint("", "", each, Examples.of(each), 0, Livery.PLAIN), null, List.of()).lines()) {
                    check(helper, line.recipeIndex(recipes) >= 0, "the bench makes " + line.name().getString());
                }
            }
        }
        helper.succeed();
    }

    private static boolean earned(GameTestHelper helper, ServerPlayer player, String advancement) {
        return player.getAdvancements().getOrStartProgress(helper.getLevel().getServer().getAdvancements().get(ReikoCars.id(advancement))).isDone();
    }

    private static ShoppingList.Line line(ShoppingList list, String part) {
        return list.lines().stream().filter(line -> line.part() != null && line.part().is(part)).findFirst().orElseThrow();
    }
}
