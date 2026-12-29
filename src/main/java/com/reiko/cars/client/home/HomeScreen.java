package com.reiko.cars.client.home;

import com.reiko.cars.home.HomeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Inside a camper van, a bus somebody lives in or a food truck: its cupboards on the left (with arrows to turn from page to page, if there
 * are that many), and on the right its burners, each with an arrow from what's raw to what's cooked, the fire under them, and buttons.
 */
public final class HomeScreen extends AbstractContainerScreen<HomeMenu> {
    private static final int LABEL_COLOR = 0x404040;
    private static final int BUTTON_WIDE = 116;
    private static final int WIDTH = HomeMenu.KITCHEN_LEFT + BUTTON_WIDE + 8;

    private Button sleep;
    private Button camp;
    private Button serve;
    private Button prices;
    private Button mind;
    private Button back;
    private Button on;

    public HomeScreen(HomeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = menu.inventoryTop() + 82;
        this.inventoryLabelY = menu.inventoryTop() - 11;
    }

    @Override
    protected void init() {
        super.init();
        back = addRenderableWidget(Button.builder(Component.literal("<"), button -> menu.turnTo(menu.page() - 1)).bounds(leftPos + 142, topPos + 4, 12, 12).build());
        on = addRenderableWidget(Button.builder(Component.literal(">"), button -> menu.turnTo(menu.page() + 1)).bounds(leftPos + 156, topPos + 4, 12, 12).build());
        mind = button(HomeMenu.MIND, "gui.reikocars.home.mind.hint");
        sleep = button(HomeMenu.SLEEP, "gui.reikocars.camper.sleep.hint");
        camp = button(HomeMenu.CAMP, "gui.reikocars.home.camp.hint");
        serve = button(HomeMenu.SERVE, "gui.reikocars.home.serve.hint");
        prices = button(HomeMenu.PRICES, "gui.reikocars.home.prices.hint");
        arrange();
    }

    private Button button(int id, String hint) {
        return addRenderableWidget(Button.builder(Component.empty(), button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id))
                .size(BUTTON_WIDE, 18).tooltip(Tooltip.create(Component.translatable(hint))).build());
    }

    /** Puts the buttons there are one under another, and says on each what it'd do now. */
    private void arrange() {
        back.visible = on.visible = menu.pages() > 1;
        back.active = menu.page() > 0;
        on.active = menu.page() < menu.pages() - 1;
        mind.visible = menu.burners() > 0;
        mind.setMessage(Component.translatable(menu.isMinded() ? "gui.reikocars.home.mind.on" : "gui.reikocars.home.mind.off"));
        sleep.visible = menu.canSleep();
        sleep.setMessage(Component.translatable("gui.reikocars.camper.sleep"));
        camp.visible = menu.canCamp();
        camp.setMessage(Component.translatable(menu.isCamped() ? "gui.reikocars.home.camp.in" : "gui.reikocars.home.camp.out"));
        serve.visible = menu.canServe();
        serve.setMessage(Component.translatable(menu.isServing() ? "gui.reikocars.home.serve.shut" : "gui.reikocars.home.serve.open"));
        prices.visible = menu.canServe();
        prices.setMessage(Component.translatable("gui.reikocars.home.prices"));
        int y = topPos + menu.buttonsTop();
        for (Button button : new Button[] {mind, sleep, camp, serve, prices}) {
            if (button.visible) {
                button.setPosition(leftPos + HomeMenu.KITCHEN_LEFT - 1, y);
                y += 20;
            }
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        arrange();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double across, double down) {
        if (menu.pages() > 1 && down != 0.0) {
            menu.turnTo(menu.page() + (down < 0.0 ? 1 : -1));
            arrange();
            return true;
        }
        return super.mouseScrolled(x, y, across, down);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        Panels.panel(graphics, x, y, imageWidth, imageHeight);
        int shown = Math.min(HomeMenu.SHOWN, menu.rows() - menu.page() * HomeMenu.SHOWN);
        for (int row = 0; row < shown; row++) {
            for (int col = 0; col < 9; col++) {
                Panels.slot(graphics, x + HomeMenu.LEFT + col * 18, y + HomeMenu.TOP + row * 18);
            }
        }
        if (menu.burners() > 0) {
            int bottom = y + menu.fuelY() + 19;
            graphics.fill(x + HomeMenu.KITCHEN_LEFT - 5, y + HomeMenu.TOP - 4, x + WIDTH - 6, bottom, 0xFF9A9A9A);
            graphics.fill(x + HomeMenu.KITCHEN_LEFT - 4, y + HomeMenu.TOP - 3, x + WIDTH - 7, bottom - 1, 0xFF7A7A7E);
            for (int i = 0; i < menu.burners(); i++) {
                int bx = x + menu.burnerX(i);
                int by = y + menu.burnerY(i);
                Panels.slot(graphics, bx, by);
                Panels.slot(graphics, bx + 32, by);
                Panels.arrow(graphics, bx + 18, by + 4, menu.cooking(i));
            }
            Panels.slot(graphics, x + HomeMenu.KITCHEN_LEFT, y + menu.fuelY());
            Panels.flame(graphics, x + HomeMenu.KITCHEN_LEFT + 19, y + menu.fuelY() + 1, menu.flame());
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                Panels.slot(graphics, x + HomeMenu.LEFT + col * 18, y + menu.inventoryTop() + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            Panels.slot(graphics, x + HomeMenu.LEFT + col * 18, y + menu.inventoryTop() + 58);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, font.plainSubstrByWidth(title.getString(), menu.pages() > 1 ? 104 : 160), titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        if (menu.pages() > 1) {
            String page = (menu.page() + 1) + "/" + menu.pages();
            graphics.drawString(font, page, 138 - font.width(page), titleLabelY, 0x606060, false);
        }
        if (menu.burners() > 0) {
            graphics.drawString(font, Component.translatable("gui.reikocars.home.kitchen"), HomeMenu.KITCHEN_LEFT - 4, titleLabelY - 1, LABEL_COLOR, false);
            graphics.drawString(font, Component.translatable("gui.reikocars.home.fuel"), HomeMenu.KITCHEN_LEFT + 38, menu.fuelY() + 5, 0xE8E8E8, false);
        }
    }
}
