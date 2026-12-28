package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.sale.DealershipBlockEntity;
import com.reiko.cars.sale.DealershipMenu;
import com.reiko.cars.sale.SaleService;
import com.reiko.economy.api.EconomyApi;
import com.reiko.economy.shop.ShopActionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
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
                check(helper, worth > 30_000 && worth < 1_000_000, type.id() + " is worth " + worth);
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
}
