package com.reiko.cars.client;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.network.RepairActionPayload;
import com.reiko.cars.repair.RepairBenchMenu;
import com.reiko.cars.repair.RepairJobs;
import com.reiko.cars.repair.RepairService;
import com.reiko.economy.client.screen.ShopScreenBase;
import com.reiko.economy.shop.Payment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The repair bench screen. The Repair tab shows the car beside the bench part by part: its condition, a Fit button
 * that fits parts from the player's inventory for nothing, and a button with the bench's price for having it done
 * from the bench's stock. Picked jobs add up to a bill paid as at a shop: by card with PIN, or cash. The owner also
 * gets a Stock tab, to load the bench with parts, and a Prices tab.
 */
public final class RepairBenchScreen extends ShopScreenBase<RepairBenchMenu> {
    private static final int WIDTH = 194;
    private static final int TABS_ROW = 16;
    /** A part's row: its icon, name and bar, with the Fit and shop buttons beside them (seven rows, so they're snug). */
    private static final int ROW_HEIGHT = 16;
    private static final int BAR_WIDTH = 62;
    private static final int FIT_X = 96;
    private static final int SHOP_X = 130;
    private static final int SHOP_WIDTH = 56;
    private static final int PIN_X = WIDTH - 8 - 34;
    private static final int FEEDBACK_LINES = 2;
    private static final Part[] PARTS = Part.values();

    /** A price change reopens the screen: on the Prices tab, if it's the same bench. */
    @Nullable
    private static BlockPos reopenPricesAt;

    /** Where the Repair tab's rows start: under the tabs, for the owner. */
    private final int top;
    private int tab = RepairBenchMenu.TAB_REPAIR;
    private final boolean[] chosen = new boolean[PARTS.length];
    private final Button[] fitButtons = new Button[PARTS.length];
    private final Button[] shopButtons = new Button[PARTS.length];
    private final EditBox[] priceBoxes = new EditBox[PARTS.length];
    private final Button[] setButtons = new Button[PARTS.length];
    private Button[] tabs = new Button[0];
    private Button previousButton;
    private Button nextButton;
    /** The vehicle shown last tick, to drop the picked jobs when it changes. */
    private String shownTarget = "";
    private long shownTotal = -1;
    private EditBox pinBox;
    private Button cardButton;
    private Button cashButton;
    private Button freeButton;

    public RepairBenchScreen(RepairBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, menu.isManager() ? 238 : 228);
        this.top = menu.isManager() ? 30 : 18;
    }

    private int partsRow() {
        return top + 10;
    }

    private int totalRow() {
        return partsRow() + PARTS.length * ROW_HEIGHT + 2;
    }

    private int cardRow() {
        return totalRow() + 11;
    }

    /** Cash on hand, with the PIN box beside it. */
    private int cashRow() {
        return cardRow() + 11;
    }

    private int payRow() {
        return cashRow() + 18;
    }

    private int feedbackRow() {
        return payRow() + 24;
    }

    @Override
    protected void init() {
        super.init();
        if (menu.isManager()) {
            tabs = menu.isMobile() ? addTabs(8, TABS_ROW, new String[] {"gui.reikocars.tab_repair", "gui.reikocars.tab_prices"}, new int[] {88, 88},
                    picked -> selectTab(picked == 0 ? RepairBenchMenu.TAB_REPAIR : RepairBenchMenu.TAB_PRICES))
                    : addTabs(8, TABS_ROW, new String[] {"gui.reikocars.tab_repair", "gui.reikocars.tab_stock", "gui.reikocars.tab_prices"}, new int[] {58, 58, 58}, this::selectTab);
        }
        // With several vehicles beside the bench, these pick which to work on.
        previousButton = addRenderableWidget(Button.builder(Component.literal("<"), button -> pickVehicle(RepairBenchMenu.PREVIOUS))
                .bounds(leftPos + imageWidth - 8 - 26, topPos + top - 2, 12, 11)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.previous_vehicle"))).build());
        nextButton = addRenderableWidget(Button.builder(Component.literal(">"), button -> pickVehicle(RepairBenchMenu.NEXT))
                .bounds(leftPos + imageWidth - 8 - 12, topPos + top - 2, 12, 11)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.next_vehicle"))).build());
        for (Part part : PARTS) {
            int i = part.ordinal();
            int y = topPos + partsRow() + i * ROW_HEIGHT;
            fitButtons[i] = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.fit"), button -> fit(part))
                    .bounds(leftPos + FIT_X, y + 1, 30, 14).build());
            shopButtons[i] = addRenderableWidget(Button.builder(Component.empty(), button -> {
                chosen[i] = !chosen[i];
                updateButtons();
            }).bounds(leftPos + SHOP_X, y + 1, SHOP_WIDTH, 14).build());

            int priceY = topPos + top + 14 + i * 22;
            priceBoxes[i] = addRenderableWidget(new EditBox(font, leftPos + 108, priceY + 1, 46, 16, Component.translatable("gui.reikocars.price")));
            priceBoxes[i].setFilter(MONEY_FILTER);
            priceBoxes[i].setMaxLength(16);
            priceBoxes[i].setValue(plainAmount(menu.price(part)));
            setButtons[i] = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.set_price"), button -> setPrice(part))
                    .bounds(leftPos + 158, priceY, 28, 18).build());
        }

        pinBox = addRenderableWidget(createPinBox(leftPos + PIN_X, topPos + cashRow()));
        cardButton = addRenderableWidget(Button.builder(Component.empty(), button -> buy(cardPayment(pinBox.getValue())))
                .bounds(leftPos + 8, topPos + payRow(), 87, 20).build());
        cashButton = addRenderableWidget(Button.builder(Component.empty(), button -> buy(Payment.cash()))
                .bounds(leftPos + 99, topPos + payRow(), 87, 20).build());
        freeButton = addRenderableWidget(Button.builder(Component.translatable(words("gui.reikocars.repair_free")), button -> buy(Payment.cash()))
                .bounds(leftPos + 8, topPos + payRow(), WIDTH - 16, 20).build());
        addCardSwitch(leftPos + imageWidth - 22, topPos + cardRow() - 2);

        if (menu.isManager() && menu.pos().equals(reopenPricesAt)) {
            tab = RepairBenchMenu.TAB_PRICES;
        }
        reopenPricesAt = null;
        selectTab(tab);
    }

    private void selectTab(int selected) {
        if (selected != tab) {
            clearFeedback();
        }
        tab = selected;
        menu.setTab(selected);
        boolean repair = tab == RepairBenchMenu.TAB_REPAIR;
        boolean prices = tab == RepairBenchMenu.TAB_PRICES;
        for (int i = 0; i < PARTS.length; i++) {
            fitButtons[i].visible = shopButtons[i].visible = repair;
            priceBoxes[i].visible = setButtons[i].visible = prices;
        }
        boolean free = menu.isOwner();
        pinBox.visible = cardButton.visible = cashButton.visible = repair && !free;
        freeButton.visible = repair && free;
        updateButtons();
    }

    /** 400 cents as "4.00", for the price boxes. */
    private static String plainAmount(long cents) {
        return String.format(java.util.Locale.ROOT, "%d.%02d", cents / 100, cents % 100);
    }

    // ---- the jobs ----

    /** Items the bench would fit for {@code part}: 0 if it can't (or there's nothing to do). */
    private int benchJob(Part part) {
        return RepairService.jobSize(part, menu.needed(part), menu.stock(part));
    }

    /** Items of the player's own the Fit button would fit for {@code part}. */
    private int ownJob(Part part) {
        return RepairService.jobSize(part, menu.needed(part), RepairService.carried(minecraft.player, part));
    }

    private int chosenMask() {
        int mask = 0;
        for (Part part : PARTS) {
            if (chosen[part.ordinal()] && benchJob(part) > 0) {
                mask |= 1 << part.ordinal();
            }
        }
        return mask;
    }

    /** The bill for the picked jobs, before tax. */
    private long total() {
        long total = 0;
        for (Part part : PARTS) {
            if (chosen[part.ordinal()]) {
                total += benchJob(part) * menu.price(part);
            }
        }
        return total;
    }

    private void pickVehicle(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    private void fit(Part part) {
        PacketDistributor.sendToServer(RepairActionPayload.fit(menu.containerId, 1 << part.ordinal()));
    }

    private void buy(Payment payment) {
        PacketDistributor.sendToServer(RepairActionPayload.buy(menu.containerId, chosenMask(), total(), payment));
    }

    private void setPrice(Part part) {
        reopenPricesAt = menu.pos();
        PacketDistributor.sendToServer(RepairActionPayload.setPrice(menu.containerId, part.ordinal(), priceBoxes[part.ordinal()].getValue()));
    }

    @Override
    protected void onEnter() {
        for (Part part : PARTS) {
            if (priceBoxes[part.ordinal()].isFocused()) {
                setPrice(part);
                return;
            }
        }
        if (cardButton.visible && cardButton.active) {
            cardButton.onPress();
        }
    }

    private void updateButtons() {
        boolean hasCar = menu.hasTarget();
        String target = menu.targetName().getString() + "#" + menu.targetIndex();
        if (!target.equals(shownTarget)) {
            shownTarget = target;
            java.util.Arrays.fill(chosen, false); // another vehicle: start the bill again
        }
        boolean several = menu.vehicleCount() > 1 && tab == RepairBenchMenu.TAB_REPAIR;
        previousButton.visible = nextButton.visible = several;
        for (Part part : PARTS) {
            int i = part.ordinal();
            if (hasCar && !menu.hasPart(part)) {
                // A trailer has no oil or engine.
                chosen[i] = false;
                Tooltip none = Tooltip.create(Component.translatable("gui.reikocars.no_part", menu.targetName(), part.displayName()));
                fitButtons[i].active = shopButtons[i].active = false;
                fitButtons[i].setTooltip(none);
                shopButtons[i].setTooltip(none);
                shopButtons[i].setMessage(Component.literal("\u2014"));
                continue;
            }
            int needed = menu.needed(part);
            int bench = benchJob(part);
            if (bench <= 0) {
                chosen[i] = false;
            }
            int own = ownJob(part);
            int carried = RepairService.carried(minecraft.player, part);
            Component item = new ItemStack(RepairJobs.item(part)).getHoverName();
            fitButtons[i].active = hasCar && own > 0;
            fitButtons[i].setTooltip(Tooltip.create(!hasCar || needed <= 0
                    ? Component.translatable("gui.reikocars.fit_nothing")
                    : Component.translatable("gui.reikocars.fit_tooltip", own > 0 ? own : needed, item, carried)));

            shopButtons[i].active = hasCar && bench > 0;
            Component label;
            Component tip;
            if (!hasCar || needed <= 0) {
                label = Component.translatable("gui.reikocars.part_ok");
                tip = Component.translatable("gui.reikocars.fit_nothing");
            } else if (bench <= 0) {
                label = Component.translatable("gui.reikocars.no_stock");
                tip = Component.translatable("gui.reikocars.no_stock_tooltip", needed, item, menu.stock(part));
            } else {
                long price = bench * menu.price(part);
                label = Component.literal((chosen[i] ? "✔ " : "") + (menu.isOwner() || price == 0 ? "" : format(price)))
                        .append(menu.isOwner() || price == 0 ? Component.translatable("gui.reikocars.shop_free") : Component.empty());
                tip = Component.translatable(chosen[i] ? "gui.reikocars.shop_tooltip_chosen" : "gui.reikocars.shop_tooltip", bench, item,
                        format(menu.price(part)), menu.stock(part));
            }
            shopButtons[i].setMessage(label);
            shopButtons[i].setTooltip(Tooltip.create(tip));
        }
        long total = total();
        if (total != shownTotal) {
            shownTotal = total;
            setPayButtons(cardButton, cashButton, total);
        }
        boolean any = chosenMask() != 0;
        cardButton.active = any && !chosenCard().isEmpty() && pinBox.getValue().length() == 4;
        cashButton.active = any && cashOnHand() >= total + salesTax(total);
        freeButton.active = any;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtons();
    }

    // ---- drawing ----

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        if (tab == RepairBenchMenu.TAB_REPAIR) {
            CarCondition condition = menu.condition();
            boolean hasCar = menu.hasTarget();
            for (Part part : PARTS) {
                int y = topPos + partsRow() + part.ordinal() * ROW_HEIGHT;
                if (hasCar && menu.hasPart(part)) {
                    drawBar(graphics, leftPos + 28, y + 11, menu.value(part), barColor(CarCondition.Level.of(menu.value(part))));
                }
            }
            if (!menu.isOwner()) {
                graphics.fill(leftPos + 6, topPos + totalRow() - 4, leftPos + imageWidth - 6, topPos + totalRow() - 3, 0xFF8B8B8B);
            }
        } else if (tab == RepairBenchMenu.TAB_STOCK) {
            drawSlotGrid(graphics, leftPos + RepairBenchMenu.STOCK_X, topPos + RepairBenchMenu.STOCK_Y, 9, 2);
            drawPlayerInventory(graphics, leftPos + RepairBenchMenu.STOCK_X, topPos + RepairBenchMenu.INVENTORY_Y);
        } else {
            for (Part part : PARTS) {
                drawSlot(graphics, leftPos + 8, topPos + top + 15 + part.ordinal() * 22);
            }
        }
    }

    /** The average of the parts the vehicle has (a trailer's oil and engine don't count). */
    private float overall(CarCondition condition) {
        return condition.overall(menu::hasPart);
    }

    /** Darker than the bar colours, to read on the grey panel. */
    private static int textColor(CarCondition.Level level) {
        return switch (level) {
            case GOOD -> MUTED_COLOR;
            case LOW -> 0x9A6A00;
            case CRITICAL -> 0xC2410C;
            case BROKEN -> 0xB3261E;
        };
    }

    private static int barColor(CarCondition.Level level) {
        return switch (level) {
            case GOOD -> 0xFF43A047;
            case LOW -> 0xFFF2C014;
            case CRITICAL -> 0xFFEF6C00;
            case BROKEN -> 0xFFE53935;
        };
    }

    private static void drawBar(GuiGraphics graphics, int x, int y, float fraction, int color) {
        graphics.fill(x, y, x + BAR_WIDTH, y + 4, 0xFF373737);
        int filled = Math.round(BAR_WIDTH * Math.max(0.0F, Math.min(1.0F, fraction)));
        if (filled > 0) {
            graphics.fill(x, y, x + filled, y + 4, color);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, fit(title, imageWidth - 16), titleLabelX, titleLabelY, LABEL_COLOR, false);
        int picked = menu.isMobile() && tab == RepairBenchMenu.TAB_PRICES ? 1 : tab;
        if (picked < tabs.length) {
            drawSelectedTab(graphics, tabs[picked]);
        }
        switch (tab) {
            case RepairBenchMenu.TAB_STOCK -> renderStock(graphics);
            case RepairBenchMenu.TAB_PRICES -> renderPrices(graphics);
            default -> renderRepair(graphics);
        }
    }

    /** What's said here, for {@code key}: a truck isn't a bench. */
    private String words(String key) {
        return menu.isMobile() ? key + ".truck" : key;
    }

    private void renderRepair(GuiGraphics graphics) {
        boolean hasCar = menu.hasTarget();
        CarCondition condition = menu.condition();
        if (!hasCar) {
            Component none = Component.translatable(words("gui.reikocars.repair_no_car"), (int) CarsConfig.get(menu.isMobile() ? CarsConfig.WORKSHOP_REACH : CarsConfig.BENCH_REACH));
            graphics.drawString(font, fit(none, imageWidth - 16), 8, top, 0xB3261E, false);
        } else {
            Component name = menu.vehicleCount() > 1
                    ? Component.translatable("gui.reikocars.vehicle_of", menu.targetName(), menu.targetIndex() + 1, menu.vehicleCount())
                    : menu.targetName();
            // With the arrows showing, just the percentage, to leave room for the name.
            String percent = CarCondition.percent(overall(condition));
            Component overall = previousButton.visible ? Component.literal(percent) : Component.translatable("gui.reikocars.overall", percent);
            int right = imageWidth - 8 - (previousButton.visible ? 30 : 0);
            graphics.drawString(font, fit(name, right - 14 - font.width(overall)), 8, top, LABEL_COLOR, false);
            graphics.drawString(font, overall, right - font.width(overall), top, MUTED_COLOR, false);
        }
        for (Part part : PARTS) {
            int y = partsRow() + part.ordinal() * ROW_HEIGHT;
            graphics.renderFakeItem(new ItemStack(RepairJobs.item(part)), 8, y);
            boolean present = !hasCar || menu.hasPart(part);
            graphics.drawString(font, part.displayName(), 28, y + 1, present ? LABEL_COLOR : MUTED_COLOR, false);
            if (hasCar && !present) {
                Component none = Component.translatable("gui.reikocars.part_none");
                graphics.drawString(font, none, 28 + BAR_WIDTH - font.width(none), y + 1, MUTED_COLOR, false);
            } else if (hasCar) {
                CarCondition.Level level = CarCondition.Level.of(menu.value(part));
                String percent = CarCondition.percent(menu.value(part));
                graphics.drawString(font, percent, 28 + BAR_WIDTH - font.width(percent), y + 1, textColor(level), false);
            }
        }
        for (Button button : shopButtons) {
            int i = java.util.Arrays.asList(shopButtons).indexOf(button);
            if (chosen[i] && button.visible) {
                drawSelectedTab(graphics, button);
            }
        }

        long total = total();
        Component totalLine = menu.isOwner()
                ? Component.translatable(words("gui.reikocars.repair_total_free"))
                : Component.translatable("gui.reikocars.total", format(total + salesTax(total)));
        graphics.drawString(font, totalLine, 8, totalRow(), LABEL_COLOR, false);
        if (!menu.isOwner() && menu.insured()) {
            // Crash damage is claimed back from the car's insurance once it's paid for.
            long crash = 0;
            for (Part part : new Part[] {Part.BODY, Part.GLASS, Part.LIGHTS}) {
                crash += chosen[part.ordinal()] ? benchJob(part) * menu.price(part) : 0;
            }
            long back = crash > 0 ? menu.insurancePayout(crash) : 0;
            Component claim = back > 0 ? Component.translatable("gui.reikocars.insurance_pays", format(back))
                    : Component.translatable("gui.reikocars.insured_car");
            graphics.drawString(font, claim, imageWidth - 8 - font.width(claim), totalRow(), 0x1B7A2B, false);
        }
        if (!menu.isOwner()) {
            drawCardLine(graphics, 8, cardRow(), imageWidth - 16);
            Component pin = Component.translatable("gui.reikoeconomy.pin");
            int pinLabelX = PIN_X - 4 - font.width(pin);
            graphics.drawString(font, fit(Component.translatable("gui.reikoeconomy.cash_on_hand", format(cashOnHand())), pinLabelX - 12),
                    8, cashRow() + 4, LABEL_COLOR, false);
            graphics.drawString(font, pin, pinLabelX, cashRow() + 4, LABEL_COLOR, false);
        } else {
            graphics.drawString(font, fit(Component.translatable(words("gui.reikocars.your_bench")), imageWidth - 16), 8, cardRow(), MUTED_COLOR, false);
        }
        drawFeedback(graphics, 8, feedbackRow(), imageWidth - 16, FEEDBACK_LINES);
    }

    private void renderStock(GuiGraphics graphics) {
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.stock_label"), imageWidth - 16), 8, top + 1, LABEL_COLOR, false);
        // How many of each part, under the slots.
        int x = 8;
        int y = RepairBenchMenu.STOCK_Y + 38;
        for (Part part : PARTS) {
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(x, y, 0.0F);
            pose.scale(0.75F, 0.75F, 1.0F);
            graphics.renderFakeItem(new ItemStack(RepairJobs.item(part)), 0, 0);
            pose.popPose();
            graphics.drawString(font, "×" + menu.stock(part), x + 13, y + 3, LABEL_COLOR, false);
            x += 25;
        }
        graphics.drawString(font, playerInventoryTitle, RepairBenchMenu.STOCK_X, RepairBenchMenu.INVENTORY_Y - 10, LABEL_COLOR, false);
    }

    private void renderPrices(GuiGraphics graphics) {
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.prices_label"), imageWidth - 16), 8, top + 1, LABEL_COLOR, false);
        for (Part part : PARTS) {
            int y = top + 15 + part.ordinal() * 22;
            graphics.renderFakeItem(new ItemStack(RepairJobs.item(part)), 8, y);
            Component item = new ItemStack(RepairJobs.item(part)).getHoverName();
            graphics.drawString(font, fit(item, 76), 28, y + 4, LABEL_COLOR, false);
        }
        int y = top + 15 + PARTS.length * 22 + 4;
        Component earned = Component.translatable("gui.reikocars.bench_earned", format(menu.earned()), menu.repairs());
        graphics.drawString(font, fit(earned, imageWidth - 16), 8, y, MUTED_COLOR, false);
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.prices_hint"), imageWidth - 16), 8, y + 12, MUTED_COLOR, false);
    }
}
