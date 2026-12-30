package com.reiko.cars.client.workshop;

import com.reiko.cars.client.home.Panels;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.workshop.Drawers.Shelf;
import com.reiko.cars.workshop.DrawersMenu;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/**
 * A truck's parts drawers: down the left a drawer for each sort of thing, and beside them what's in the one that's open, in order. What's
 * looked for by name comes from all of them.
 */
public final class DrawersScreen extends AbstractContainerScreen<DrawersMenu> {
    private static final int LABEL_COLOR = 0x404040;
    private static final int COLUMNS = 9;
    private static final int TAB_LEFT = 6;
    private static final int TAB_WIDE = 26;
    private static final int TAB_HIGH = 20;
    private static final int BAR_LEFT = DrawersMenu.LEFT + COLUMNS * 18 + 3;
    private static final int WIDTH = BAR_LEFT + 13;
    /** A drawer's front, shut and open, and the paper label on it. */
    private static final int STEEL = 0xFF7C848E;
    private static final int STEEL_LIGHT = 0xFFA9B1BB;
    private static final int STEEL_DARK = 0xFF4B525B;
    private static final int OPEN = 0xFFE07A26;

    /** The one that was open last. */
    private static Shelf shelf = Shelf.ALL;

    private EditBox search;
    /** Which of the menu's places each cell of the grid shows, in order. */
    private final List<Integer> cells = new ArrayList<>();
    private final int[] counts = new int[Shelf.values().length];
    private int scroll;
    private boolean dragging;

    public DrawersScreen(DrawersMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = DrawersMenu.INVENTORY_TOP + 82;
        this.inventoryLabelX = DrawersMenu.LEFT;
        this.inventoryLabelY = DrawersMenu.INVENTORY_TOP - 11;
    }

    @Override
    protected void init() {
        super.init();
        String said = search == null ? "" : search.getValue();
        search = addRenderableWidget(new EditBox(font, leftPos + BAR_LEFT - 70, topPos + 6, 80, 11, Component.translatable("gui.reikocars.drawers.search")));
        search.setHint(Component.translatable("gui.reikocars.drawers.search"));
        search.setMaxLength(40);
        search.setValue(said);
        search.setResponder(text -> scroll = 0);
        addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.drawers.put_away"),
                button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, DrawersMenu.PUT_AWAY))
                .bounds(leftPos + BAR_LEFT - 60, topPos + DrawersMenu.INVENTORY_TOP - 13, 70, 12).tooltip(Tooltip.create(Component.translatable("gui.reikocars.drawers.put_away.hint"))).build());
        sort();
    }

    private static ItemStack icon(Shelf shelf) {
        return new ItemStack(switch (shelf) {
            case ALL -> Items.CHEST;
            case ENGINE -> ModItems.ENGINE_PARTS.get();
            case WHEELS -> ModItems.TIRE.get();
            case BODY -> ModItems.BODY_PANEL.get();
            case INTERIOR -> Items.LEATHER;
            case WIRING -> Items.REDSTONE;
            case TOOLS -> ModItems.SOCKET_WRENCH.get();
            case OTHER -> Items.IRON_INGOT;
        });
    }

    /** Works out what's in which drawer, and what's to be shown of the open one. */
    private void sort() {
        cells.clear();
        java.util.Arrays.fill(counts, 0);
        String wanted = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        for (int place = 0; place < menu.places(); place++) {
            ItemStack stack = menu.slots.get(place).getItem();
            if (stack.isEmpty()) {
                continue;
            }
            Shelf in = Shelf.of(stack);
            counts[in.ordinal()]++;
            counts[0]++;
            if (wanted.isEmpty() ? shelf.takes(stack) : stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(wanted)) {
                cells.add(place);
            }
        }
        cells.sort(Comparator.comparing((Integer place) -> Shelf.of(menu.slots.get(place).getItem())).thenComparing(place -> menu.slots.get(place).getItem().getHoverName().getString())
                .thenComparing(Comparator.naturalOrder()));
        scroll = Mth.clamp(scroll, 0, mostScroll());
    }

    private int mostScroll() {
        // (There's always somewhere empty at the end, to put something.)
        int most = shelf == Shelf.ALL ? menu.places() : cells.size() + 1;
        return Math.max(0, Mth.positiveCeilDiv(Math.min(menu.places(), most), COLUMNS) - DrawersMenu.SHOWN);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        sort();
    }

    /** Which cell the mouse is over, whether or not there's anything in it, or -1. */
    private int cellAt(double x, double y) {
        double across = x - leftPos - DrawersMenu.LEFT + 1;
        double down = y - topPos - DrawersMenu.TOP + 1;
        if (across < 0 || down < 0 || across >= COLUMNS * 18 || down >= DrawersMenu.SHOWN * 18) {
            return -1;
        }
        return ((int) (down / 18) + scroll) * COLUMNS + (int) (across / 18);
    }

    private int tabAt(double x, double y) {
        double across = x - leftPos - TAB_LEFT;
        double down = y - topPos - DrawersMenu.TOP + 1;
        int tab = Mth.floor(down / TAB_HIGH);
        return across < 0 || across >= TAB_WIDE || tab < 0 || tab >= Shelf.values().length ? -1 : tab;
    }

    /** Which place in the truck something they're holding would go: with more of the same, or else the first that's empty. */
    private int placeFor(ItemStack stack) {
        int empty = -1;
        for (int place = 0; place < menu.places(); place++) {
            ItemStack there = menu.slots.get(place).getItem();
            if (there.isEmpty()) {
                empty = empty < 0 ? place : empty;
            } else if (ItemStack.isSameItemSameComponents(there, stack) && there.getCount() < there.getMaxStackSize()) {
                return place;
            }
        }
        return empty;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int tab = tabAt(x, y);
        if (tab >= 0) {
            shelf = Shelf.values()[tab];
            search.setValue("");
            scroll = 0;
            sort();
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.BARREL_OPEN, 1.5F, 0.35F));
            return true;
        }
        if (isOnBar(x, y)) {
            dragging = true;
            scrollTo(y);
            return true;
        }
        int cell = cellAt(x, y);
        if (cell < 0 || button > 1) {
            return super.mouseClicked(x, y, button);
        }
        setFocused(null);
        ItemStack carried = menu.getCarried();
        int place = cell < cells.size() ? cells.get(cell) : carried.isEmpty() ? -1 : placeFor(carried);
        if (place >= 0) {
            slotClicked(menu.slots.get(place), place, button, hasShiftDown() && carried.isEmpty() ? ClickType.QUICK_MOVE : ClickType.PICKUP);
            sort();
        }
        return true;
    }

    private boolean isOnBar(double x, double y) {
        return mostScroll() > 0 && x >= leftPos + BAR_LEFT && x < leftPos + BAR_LEFT + 7 && y >= topPos + DrawersMenu.TOP - 1 && y < topPos + DrawersMenu.TOP + DrawersMenu.SHOWN * 18 - 1;
    }

    private void scrollTo(double y) {
        scroll = Mth.clamp((int) Math.round((y - topPos - DrawersMenu.TOP - 8) / (DrawersMenu.SHOWN * 18 - 18) * mostScroll()), 0, mostScroll());
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragging) {
            scrollTo(y);
            return true;
        }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragging = false;
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double across, double down) {
        if (mostScroll() > 0 && down != 0.0) {
            scroll = Mth.clamp(scroll + (down < 0.0 ? 1 : -1), 0, mostScroll());
            return true;
        }
        return super.mouseScrolled(x, y, across, down);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (search.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            return search.keyPressed(key, scan, modifiers) || true; // (an E there is a letter)
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        int cell = cellAt(mouseX, mouseY);
        int tab = tabAt(mouseX, mouseY);
        if (cell >= 0 && cell < cells.size() && menu.getCarried().isEmpty()) {
            ItemStack stack = menu.slots.get(cells.get(cell)).getItem();
            if (!stack.isEmpty()) {
                graphics.renderTooltip(font, getTooltipFromContainerItem(stack), stack.getTooltipImage(), stack, mouseX, mouseY);
            }
        } else if (tab >= 0) {
            Shelf over = Shelf.values()[tab];
            graphics.renderTooltip(font, Component.translatable("gui.reikocars.drawers.tab", over.displayName(), counts[tab]), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        Panels.panel(graphics, x, y, imageWidth, imageHeight);
        for (Shelf each : Shelf.values()) {
            tab(graphics, x + TAB_LEFT, y + DrawersMenu.TOP - 1 + each.ordinal() * TAB_HIGH, each);
        }
        int over = cellAt(mouseX, mouseY);
        for (int row = 0; row < DrawersMenu.SHOWN; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int cell = (row + scroll) * COLUMNS + col;
                int cx = x + DrawersMenu.LEFT + col * 18;
                int cy = y + DrawersMenu.TOP + row * 18;
                if (cell >= menu.places()) {
                    graphics.fill(cx - 1, cy - 1, cx + 17, cy + 17, 0xFFB4B4B4);
                    continue;
                }
                Panels.slot(graphics, cx, cy);
                if (cell < cells.size()) {
                    ItemStack stack = menu.slots.get(cells.get(cell)).getItem();
                    graphics.renderItem(stack, cx, cy);
                    graphics.renderItemDecorations(font, stack, cx, cy);
                }
                if (cell == over) {
                    renderSlotHighlight(graphics, cx, cy, 200);
                }
            }
        }
        int most = mostScroll();
        int high = DrawersMenu.SHOWN * 18;
        Panels.sunk(graphics, x + BAR_LEFT, y + DrawersMenu.TOP - 1, x + BAR_LEFT + 7, y + DrawersMenu.TOP + high - 1, 0xFF9A9A9A);
        if (most > 0) {
            int at = y + DrawersMenu.TOP + (high - 18) * scroll / most;
            graphics.fill(x + BAR_LEFT + 1, at, x + BAR_LEFT + 6, at + 15, 0xFF55595F);
            graphics.fill(x + BAR_LEFT + 1, at, x + BAR_LEFT + 5, at + 14, STEEL_LIGHT);
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                Panels.slot(graphics, x + DrawersMenu.LEFT + col * 18, y + DrawersMenu.INVENTORY_TOP + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            Panels.slot(graphics, x + DrawersMenu.LEFT + col * 18, y + DrawersMenu.INVENTORY_TOP + 58);
        }
    }

    /** A drawer's steel front, with a label in its frame and a pull under that; the open one's pulled out, and painted. */
    private void tab(GuiGraphics graphics, int x, int y, Shelf each) {
        boolean open = each == shelf && search.getValue().isBlank();
        int wide = open ? TAB_WIDE + 3 : TAB_WIDE;
        graphics.fill(x, y, x + wide, y + TAB_HIGH - 1, 0xFF23272C);
        graphics.fill(x + 1, y + 1, x + wide - 1, y + TAB_HIGH - 2, open ? OPEN : STEEL);
        graphics.fill(x + 1, y + 1, x + wide - 1, y + 2, open ? 0xFFF6A661 : STEEL_LIGHT);
        graphics.fill(x + 1, y + TAB_HIGH - 3, x + wide - 1, y + TAB_HIGH - 2, open ? 0xFF9C4C0E : STEEL_DARK);
        graphics.renderItem(icon(each), x + 1, y + 1);
        if (counts[each.ordinal()] > 0) {
            String many = String.valueOf(counts[each.ordinal()]);
            graphics.pose().pushPose();
            graphics.pose().translate(x + wide - 2 - font.width(many) * 0.6F, y + TAB_HIGH - 8, 200.0F);
            graphics.pose().scale(0.6F, 0.6F, 1.0F);
            graphics.drawString(font, many, 0, 0, 0xFFFFFFFF, true);
            graphics.pose().popPose();
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, font.plainSubstrByWidth(title.getString(), BAR_LEFT - 82), titleLabelX, titleLabelY + 1, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }
}
