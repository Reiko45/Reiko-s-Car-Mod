package com.reiko.cars.client.home;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.home.CounterMenu;
import com.reiko.cars.home.VillagerCustomers;
import com.reiko.cars.home.Ware;
import com.reiko.cars.network.FoodTruckActionPayload;
import com.reiko.economy.client.screen.ShopScreenBase;
import com.reiko.economy.shop.Payment;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A food truck's counter: a card for everything on the menu, with what it costs and how many are left. Customers click one, and pay by card
 * or cash. Whoever works there clicks one, or something else out of the cupboards, and says what it costs.
 */
public final class CounterScreen extends ShopScreenBase<CounterMenu> {
    private static final int WIDTH = 236;
    private static final int TOP = 18;
    private static final int ACROSS = 3;
    private static final int CARD_WIDE = 72;
    private static final int CARD_HIGH = 22;
    private static final int GAP = 2;
    private static final int MORE_ACROSS = 12;
    private static final int GREEN = 0x1B7A2B;
    private static final int RED = 0xB3261E;

    private final int cards;
    /** What's picked: one of the wares, or something that isn't on the menu. */
    private ItemStack picked = ItemStack.EMPTY;
    private long shownPrice = Long.MIN_VALUE;

    private EditBox pinBox;
    private Button cardButton;
    private Button cashButton;
    private EditBox priceBox;
    private Button setButton;
    private Button offButton;
    private Button serveButton;
    private Button cupboardsButton;

    public CounterScreen(CounterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, menu.isStaff() ? 222 : 206);
        CustomCar car = car(menu);
        this.cards = car == null ? 6 : Math.max(ACROSS, car.home().most());
    }

    @Nullable
    private static CustomCar car(CounterMenu menu) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        return level != null && level.getEntity(menu.carId()) instanceof CustomCar car ? car : null;
    }

    private List<Ware> wares() {
        CustomCar car = car(menu);
        return car == null ? List.of() : car.home().wares();
    }

    private int under() {
        return TOP + (cards + ACROSS - 1) / ACROSS * (CARD_HIGH + GAP) + 4;
    }

    @Override
    protected void init() {
        super.init();
        int y = topPos + under();
        if (menu.isStaff()) {
            priceBox = addRenderableWidget(new EditBox(font, leftPos + 8, y + 62, 62, 18, Component.translatable("gui.reikocars.price")));
            priceBox.setFilter(text -> text.isEmpty() || MONEY_FILTER.test(text));
            priceBox.setMaxLength(16);
            setButton = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.set_price"), button -> price(priceBox.getValue())).bounds(leftPos + 74, y + 61, 74, 20).build());
            offButton = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.home.off_menu"), button -> price("")).bounds(leftPos + 152, y + 61, 76, 20).build());
            serveButton = addRenderableWidget(Button.builder(Component.empty(), button -> press(CounterMenu.SERVE)).bounds(leftPos + 8, y + 85, 108, 20)
                    .tooltip(Tooltip.create(Component.translatable("gui.reikocars.home.serve.hint"))).build());
            cupboardsButton = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.home.cupboards"), button -> press(CounterMenu.CUPBOARDS)).bounds(leftPos + 120, y + 85, 108, 20).build());
            shownPrice = Long.MIN_VALUE;
        } else {
            pinBox = addRenderableWidget(createPinBox(leftPos + WIDTH - 42, y + 36));
            cardButton = addRenderableWidget(Button.builder(Component.empty(), button -> buy(cardPayment(pinBox.getValue()))).bounds(leftPos + 8, y + 54, 108, 20).build());
            cashButton = addRenderableWidget(Button.builder(Component.empty(), button -> buy(Payment.cash())).bounds(leftPos + 120, y + 54, 108, 20).build());
            addCardSwitch(leftPos + imageWidth - 22, y + 24);
        }
        updateWidgets();
    }

    private void press(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    private void price(String text) {
        if (!picked.isEmpty()) {
            PacketDistributor.sendToServer(FoodTruckActionPayload.price(menu.containerId, picked, text));
        }
    }

    private void buy(Payment payment) {
        int index = indexOf(picked);
        if (index >= 0) {
            PacketDistributor.sendToServer(FoodTruckActionPayload.buy(menu.containerId, index, picked, wares().get(index).price(), payment));
        }
    }

    private int indexOf(ItemStack item) {
        List<Ware> wares = wares();
        for (int i = 0; i < wares.size(); i++) {
            if (!item.isEmpty() && ItemStack.isSameItemSameComponents(wares.get(i).item(), item)) {
                return i;
            }
        }
        return -1;
    }

    private static String money(long cents) {
        return String.format(Locale.ROOT, "%d.%02d", cents / 100, cents % 100);
    }

    private void updateWidgets() {
        List<Ware> wares = wares();
        if (indexOf(picked) < 0 && (!menu.isStaff() || menu.unsold().stream().noneMatch(stack -> ItemStack.isSameItemSameComponents(stack, picked)))) {
            picked = !wares.isEmpty() ? wares.getFirst().item() : menu.isStaff() && !menu.unsold().isEmpty() ? menu.unsold().getFirst() : ItemStack.EMPTY;
            shownPrice = Long.MIN_VALUE;
        }
        int index = indexOf(picked);
        Ware ware = index < 0 ? null : wares.get(index);
        if (menu.isStaff()) {
            priceBox.visible = setButton.visible = !picked.isEmpty();
            offButton.visible = ware != null;
            long price = ware == null ? -1 : ware.price();
            if (price != shownPrice) { // (something else is picked, or somebody's changed it; what a villager would give is a good place to start)
                priceBox.setValue(picked.isEmpty() ? "" : money(ware == null ? VillagerCustomers.worth(picked) : price));
                shownPrice = price;
            }
            CustomCar car = car(menu);
            serveButton.setMessage(Component.translatable(car != null && car.home().isServing() ? "gui.reikocars.home.serve.shut" : "gui.reikocars.home.serve.open"));
            return;
        }
        boolean forSale = ware != null && ware.stock() > 0;
        cardButton.visible = cashButton.visible = pinBox.visible = forSale;
        if (forSale) {
            setPayButtons(cardButton, cashButton, ware.price());
            long total = ware.price() + salesTax(ware.price());
            cardButton.active = ware.price() == 0 || !chosenCard().isEmpty() && pinBox.getValue().length() == 4;
            cashButton.active = cashOnHand() >= total;
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateWidgets();
    }

    @Override
    protected void onEnter() {
        if (menu.isStaff()) {
            if (setButton.visible) {
                price(priceBox.getValue());
            }
        } else if (cardButton.visible && cardButton.active) {
            cardButton.onPress();
        }
    }

    private int cardX(int card) {
        return 8 + card % ACROSS * (CARD_WIDE + GAP);
    }

    private int cardY(int card) {
        return TOP + card / ACROSS * (CARD_HIGH + GAP);
    }

    /** What's at a place on the screen: one of the wares, or one of the rest; or nothing. */
    private ItemStack at(double x, double y) {
        double u = x - leftPos;
        double v = y - topPos;
        List<Ware> wares = wares();
        for (int i = 0; i < Math.min(cards, wares.size()); i++) {
            if (u >= cardX(i) && u < cardX(i) + CARD_WIDE && v >= cardY(i) && v < cardY(i) + CARD_HIGH) {
                return wares.get(i).item();
            }
        }
        if (menu.isStaff()) {
            int col = (int) Math.floor((u - 9) / 18.0);
            int row = (int) Math.floor((v - under() - 11) / 18.0);
            List<ItemStack> more = menu.unsold();
            if (col >= 0 && col < MORE_ACROSS && row >= 0 && row < 2 && row * MORE_ACROSS + col < more.size()) {
                return more.get(row * MORE_ACROSS + col);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        ItemStack at = at(x, y);
        if (!at.isEmpty()) {
            picked = at.copy();
            shownPrice = Long.MIN_VALUE;
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
            updateWidgets();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        ItemStack at = at(mouseX, mouseY);
        if (!at.isEmpty()) {
            graphics.renderTooltip(font, at, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        List<Ware> wares = wares();
        int chosen = indexOf(picked);
        for (int i = 0; i < cards; i++) {
            int x = leftPos + cardX(i);
            int y = topPos + cardY(i);
            boolean there = i < wares.size();
            boolean over = there && mouseX >= x && mouseX < x + CARD_WIDE && mouseY >= y && mouseY < y + CARD_HIGH;
            Panels.sunk(graphics, x, y, x + CARD_WIDE, y + CARD_HIGH, !there ? 0xFFB4B4B4 : i == chosen ? 0xFFFFF3C4 : over ? 0xFFE6E6E6 : 0xFFD8D8D8);
        }
        if (menu.isStaff()) {
            List<ItemStack> more = menu.unsold();
            for (int i = 0; i < 2 * MORE_ACROSS; i++) {
                int x = leftPos + 10 + i % MORE_ACROSS * 18;
                int y = topPos + under() + 12 + i / MORE_ACROSS * 18;
                boolean mine = chosen < 0 && i < more.size() && ItemStack.isSameItemSameComponents(more.get(i), picked);
                Panels.sunk(graphics, x - 1, y - 1, x + 17, y + 17, mine ? 0xFFFFF3C4 : 0xFF8B8B8B);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, fit(title, imageWidth - 16), titleLabelX, titleLabelY, LABEL_COLOR, false);
        List<Ware> wares = wares();
        for (int i = 0; i < Math.min(cards, wares.size()); i++) {
            Ware ware = wares.get(i);
            graphics.renderFakeItem(ware.item(), cardX(i) + 3, cardY(i) + 3);
            graphics.drawString(font, fit(Component.literal(ware.price() == 0 ? Component.translatable("gui.reikocars.home.free").getString() : format(ware.price())), CARD_WIDE - 24), cardX(i) + 22, cardY(i) + 3,
                    LABEL_COLOR, false);
            graphics.drawString(font, fit(ware.stock() > 0 ? Component.translatable("gui.reikocars.home.left", ware.stock()) : Component.translatable("gui.reikocars.sold_out"), CARD_WIDE - 24),
                    cardX(i) + 22, cardY(i) + 12, ware.stock() > 0 ? GREEN : RED, false);
        }
        int y = under();
        int index = indexOf(picked);
        if (menu.isStaff()) {
            graphics.drawString(font, fit(Component.translatable("gui.reikocars.home.also"), imageWidth - 16), 8, y, LABEL_COLOR, false);
            List<ItemStack> more = menu.unsold();
            for (int i = 0; i < Math.min(2 * MORE_ACROSS, more.size()); i++) {
                graphics.renderFakeItem(more.get(i), 10 + i % MORE_ACROSS * 18, y + 12 + i / MORE_ACROSS * 18);
            }
            Component line = picked.isEmpty() ? Component.translatable("gui.reikocars.home.nothing")
                    : Component.translatable("gui.reikocars.home.pricing", picked.getHoverName(), format(VillagerCustomers.worth(picked)));
            graphics.drawString(font, fit(line, imageWidth - 16), 8, y + 50, picked.isEmpty() ? MUTED_COLOR : LABEL_COLOR, false);
            drawFeedback(graphics, 8, y + 109, imageWidth - 16, 2);
            return;
        }
        if (index < 0) {
            graphics.drawString(font, fit(Component.translatable("gui.reikocars.nothing_for_sale"), imageWidth - 16), 8, y, MUTED_COLOR, false);
        } else {
            Ware ware = wares.get(index);
            graphics.drawString(font, fit(ware.item().getHoverName(), imageWidth - 16), 8, y, LABEL_COLOR, false);
            graphics.drawString(font, fit(buyPriceLine(ware.price()), imageWidth - 16), 8, y + 12, LABEL_COLOR, false);
            if (ware.stock() > 0) {
                drawCardLine(graphics, 8, y + 26, imageWidth - 16);
                Component pin = Component.translatable("gui.reikoeconomy.pin");
                int pinX = imageWidth - 46 - font.width(pin);
                graphics.drawString(font, fit(Component.translatable("gui.reikoeconomy.cash_on_hand", format(cashOnHand())), pinX - 12), 8, y + 40, LABEL_COLOR, false);
                graphics.drawString(font, pin, pinX, y + 40, LABEL_COLOR, false);
            }
        }
        drawFeedback(graphics, 8, y + 80, imageWidth - 16, 3);
    }
}
