package com.reiko.cars.home;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.economy.api.EconomyApi;
import com.reiko.economy.config.EconomyConfig;
import com.reiko.economy.core.Money;
import com.reiko.economy.shop.Payment;
import com.reiko.economy.shop.ShopActionResult;
import com.reiko.economy.shop.ShopPayments;
import java.util.List;
import java.util.OptionalLong;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/**
 * Selling food over a food truck's counter: one at a time, by card or cash, plus sales tax, paid to whoever owns the truck. Whoever works
 * there says what it costs.
 */
public final class FoodTruckService {
    private FoodTruckService() {
    }

    /**
     * {@code buyer} buys one of what's {@code index}th on the menu.
     *
     * @param expected the price the screen showed, before tax
     */
    public static ShopActionResult buy(ServerPlayer buyer, CustomCar truck, int index, ItemStack wanted, long expected, Payment payment) {
        Home home = truck.home();
        if (!home.isServing() || truck.owner() == null) {
            return ShopActionResult.fail("home.reikocars.closed");
        }
        if (truck.isOwner(buyer)) {
            return ShopActionResult.fail("home.reikocars.yours");
        }
        home.takeStock();
        List<Ware> wares = home.wares();
        Ware ware = index < 0 || index >= wares.size() ? null : wares.get(index);
        if (ware == null || !ware.is(wanted) || ware.stock() <= 0) {
            return ShopActionResult.fail("home.reikocars.sold_out", wanted.getHoverName());
        }
        EconomyApi eco = EconomyApi.get();
        long price = ware.price();
        long tax = price > 0 ? EconomyConfig.taxRates().salesTax(price) : 0;
        if (price != expected) {
            return ShopActionResult.fail("home.reikocars.price_changed", eco.format(price + tax));
        }
        ShopPayments.Charge charge = null;
        if (price > 0) {
            Component description = Component.translatable("home.reikocars.bill_line", ware.item().getHoverName(), truck.ownerName());
            charge = ShopPayments.charge(buyer, payment, price, tax, truck.owner(), "reikocars.food_truck", description);
            if (!charge.success()) {
                return ShopActionResult.fail(charge.message());
            }
        }
        ItemStack sold = home.takeOne(ware);
        Component name = sold.getHoverName(); // (before the stack goes into the buyer's inventory, leaving it empty)
        if (!buyer.getInventory().add(sold)) {
            buyer.drop(sold, false);
        }
        buyer.inventoryMenu.broadcastChanges();
        home.noise(PartSlot.COUNTER, SoundEvents.NOTE_BLOCK_BELL.value(), 0.6F, 1.5F);
        ServerPlayer owner = buyer.server.getPlayerList().getPlayer(truck.owner());
        CarAdvancements.award(owner, "first_sale");
        Component line = tax > 0 ? Component.translatable("home.reikocars.bought_tax", name, eco.format(price + tax), eco.format(tax))
                : Component.translatable("home.reikocars.bought", name, eco.format(price));
        return charge == null ? ShopActionResult.ok(line) : ShopActionResult.ok(ShopPayments.receipt(line, payment, charge));
    }

    /** Whoever works there prices {@code item}: with no price, it's off the menu. */
    public static ShopActionResult price(ServerPlayer player, CustomCar truck, ItemStack item, String text) {
        Home home = truck.home();
        if (!home.isStaff(player)) {
            return ShopActionResult.fail("home.reikocars.staff_only", truck.ownerName());
        }
        if (!Home.isSold(item)) {
            return ShopActionResult.fail("home.reikocars.not_food");
        }
        if (text.isBlank()) {
            home.price(item, -1);
            return ShopActionResult.ok(Component.translatable("home.reikocars.off_menu", item.getHoverName()));
        }
        OptionalLong price = EconomyApi.get().parse(text.trim());
        if (price.isEmpty() || price.getAsLong() < 0 || price.getAsLong() > Money.MAX_BALANCE / 100) {
            return ShopActionResult.fail("home.reikocars.bad_price");
        }
        if (!home.price(item, price.getAsLong())) {
            return ShopActionResult.fail("home.reikocars.menu_full", home.most());
        }
        return ShopActionResult.ok(Component.translatable("home.reikocars.priced", item.getHoverName(), EconomyApi.get().format(price.getAsLong())));
    }
}
