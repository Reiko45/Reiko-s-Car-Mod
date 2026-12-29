package com.reiko.cars.client.electric;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.electric.HomeChargerBlockEntity;
import com.reiko.cars.electric.HomeChargerMenu;
import com.reiko.economy.api.EconomyApi;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** A home charger's screen: what's on the end of its cable and how it's coming along, what it's cost, and how it's set. */
public final class HomeChargerScreen extends AbstractContainerScreen<HomeChargerMenu> {
    private static final int GREEN = 0xFF4CD488;
    private static final int BLUE = 0xFF56C8FF;
    private static final int INK = 0x404040;
    private static final int FAINT = 0x6A6A6A;

    private Button less;
    private Button more;
    private Button nights;
    private Button grid;
    private Button shared;

    public HomeChargerScreen(HomeChargerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 200;
        imageHeight = 168;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = 8;
        titleLabelY = 6;
        less = addRenderableWidget(button("-", HomeChargerMenu.LESS, 112, 92, 16));
        more = addRenderableWidget(button("+", HomeChargerMenu.MORE, 176, 92, 16));
        nights = addRenderableWidget(button("", HomeChargerMenu.NIGHTS, 8, 114, 90));
        grid = addRenderableWidget(button("", HomeChargerMenu.GRID, 102, 114, 90));
        shared = addRenderableWidget(button("", HomeChargerMenu.SHARED, 8, 136, 184));
        nights.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.home_charger.nights.about")));
        grid.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.home_charger.grid.about")));
        for (Button each : new Button[] {less, more, nights, grid, shared}) {
            each.active = menu.isManager();
        }
        update();
    }

    private Button button(String text, int id, int x, int y, int width) {
        return Button.builder(Component.literal(text), pressed -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id)).bounds(leftPos + x, topPos + y, width, 18).build();
    }

    private void update() {
        nights.setMessage(Component.translatable(menu.onlyNights() ? "gui.reikocars.home_charger.nights" : "gui.reikocars.home_charger.any_time"));
        grid.setMessage(Component.translatable(menu.usesGrid() ? "gui.reikocars.home_charger.grid" : "gui.reikocars.home_charger.no_grid"));
        shared.setMessage(Component.translatable(menu.isShared() ? "gui.reikocars.home_charger.shared" : "gui.reikocars.home_charger.owner_only"));
        less.active = menu.isManager() && menu.limit() > 50;
        more.active = menu.isManager() && menu.limit() < 100;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        update();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        graphics.fill(x + 3, y + 3, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        graphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFC6C6C6);
        // The battery: what's in it, where it'll stop, and a glint along it while it's filling.
        int left = x + 8;
        int top = y + 34;
        int width = imageWidth - 20;
        HomeChargerBlockEntity.Status status = menu.status();
        graphics.fill(left, top, left + width, top + 16, 0xFF1B1E22);
        graphics.fill(left + width, top + 4, left + width + 3, top + 12, 0xFF1B1E22);
        if (status != null) {
            int color = menu.isFast() ? BLUE : GREEN;
            int full = Math.round((width - 4) * menu.percent() / 100.0F);
            graphics.fill(left + 2, top + 2, left + 2 + full, top + 14, status == HomeChargerBlockEntity.Status.CHARGING || status == HomeChargerBlockEntity.Status.DONE ? color : 0xFF8A9099);
            if (status == HomeChargerBlockEntity.Status.CHARGING && full > 8) {
                int at = (int) (net.minecraft.Util.getMillis() / 14L % (full + 16)) - 16;
                graphics.fill(left + 2 + Math.max(0, at), top + 2, left + 2 + Math.min(full, at + 16), top + 14, 0x50FFFFFF);
            }
        }
        int stop = left + 2 + Math.round((width - 4) * menu.limit() / 100.0F);
        graphics.fill(stop - 1, top - 2, stop, top + 18, 0xFFE53935);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, fit(title, imageWidth - 16), titleLabelX, titleLabelY, INK, false);
        HomeChargerBlockEntity.Status status = menu.status();
        CarEntity car = minecraft.player == null ? null : menu.car(minecraft.player);
        Component name = status == null ? Component.translatable("gui.reikocars.home_charger.no_car") : car == null ? Component.empty() : car.getDisplayName();
        String percent = status == null ? "" : menu.percent() + "%";
        graphics.drawString(font, fit(name, imageWidth - 22 - font.width(percent)), 8, 21, INK, false);
        graphics.drawString(font, percent, imageWidth - 10 - font.width(percent), 21, INK, false);
        Component line = status == null ? Component.translatable("gui.reikocars.home_charger.how")
                : status == HomeChargerBlockEntity.Status.CHARGING ? Component.translatable("gui.reikocars.home_charger.charging", String.format(Locale.ROOT, "%.0f", menu.rate()), left(car))
                : Component.translatable("gui.reikocars.home_charger.status." + status.name().toLowerCase(Locale.ROOT));
        graphics.drawString(font, fit(line, imageWidth - 16), 8, 55, status == HomeChargerBlockEntity.Status.UNPAID || status == HomeChargerBlockEntity.Status.NO_POWER ? 0xB02020 : INK, false);
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.home_charger.price", cents(menu.price())), imageWidth - 16), 8, 67, FAINT, false);
        graphics.drawString(font, fit(menu.storedMj() > 0 ? Component.translatable("gui.reikocars.home_charger.stored", String.format(Locale.ROOT, "%,d", menu.storedMj()))
                : Component.translatable("gui.reikocars.home_charger.totals", String.format(Locale.ROOT, "%,d", menu.given() * 1000L), EconomyApi.get().format(menu.spent())), imageWidth - 16), 8, 78, FAINT, false);
        graphics.drawString(font, Component.translatable("gui.reikocars.home_charger.stops_at"), 8, 97, INK, false);
        String limit = menu.limit() + "%";
        graphics.drawString(font, limit, 152 - font.width(limit) / 2, 97, INK, false);
        if (!menu.isManager()) {
            graphics.drawString(font, fit(Component.translatable("gui.reikocars.home_charger.not_yours"), imageWidth - 16), 8, 157, FAINT, false);
        }
    }

    /** "6.0" cents as "$0.06": it's often less than one. */
    private static String cents(double cents) {
        return cents == Math.rint(cents) ? EconomyApi.get().format((long) cents) : String.format(Locale.ROOT, "%.1f¢", cents);
    }

    /** How long until it's where it's to stop, as near as this side can tell. */
    private String left(CarEntity car) {
        if (car == null || menu.rate() <= 0.0) {
            return "?";
        }
        double full = car.fuelFraction(FuelType.ELECTRIC);
        double capacity = car.fuelRoom(FuelType.ELECTRIC) / Math.max(1.0E-4, 1.0 - full);
        return HomeChargerBlockEntity.time(Math.max(0.0, menu.limit() / 100.0 - full) * capacity / menu.rate());
    }

    private String fit(Component text, int width) {
        String whole = text.getString();
        return font.width(whole) <= width ? whole : font.plainSubstrByWidth(whole, width - font.width("...")) + "...";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
