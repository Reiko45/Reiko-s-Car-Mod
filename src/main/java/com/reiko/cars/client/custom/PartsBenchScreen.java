package com.reiko.cars.client.custom;

import com.reiko.cars.car.CarItem;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * The Parts Bench screen: every frame and part of a custom car, by page and by kind, down the left. The one that's picked turns on
 * its stand on the right, over what it does, how well it's to be made, and what that takes; the buttons make it.
 */
public final class PartsBenchScreen extends ShopScreenBase<PartsBenchMenu> {
    private static final int WIDTH = 262;
    private static final int HEIGHT = 208;
    private static final int LIST_X = 8;
    private static final int LIST_Y = 37;
    private static final int LIST_BOTTOM = HEIGHT - 9;
    private static final int COLUMNS = 5;
    private static final int CELL = 20;
    private static final int HEADER = 12;
    private static final int LIST_WIDTH = COLUMNS * CELL + 2;
    private static final int RIGHT_X = LIST_X + LIST_WIDTH + 13;
    private static final int RIGHT_WIDTH = WIDTH - 9 - RIGHT_X;
    private static final int PREVIEW_BOTTOM = LIST_Y + 54;
    private static final int GRADES_Y = PREVIEW_BOTTOM + 15;
    private static final int MATERIALS_Y = HEIGHT - 46;
    private static final int GOLD = 0xFFFFC83D;

    // What was picked last, for the next time it's opened.
    private static PartKind.Group group = PartKind.Group.FRAMES;
    @Nullable
    private static ResourceLocation picked;
    private static Grade grade = Grade.STOCK;
    private static float scroll;

    /** A line of the list: a kind's name, or a row of up to {@link #COLUMNS} recipes (their numbers in the menu's list). */
    private record Row(@Nullable Component header, List<Integer> recipes, int y) {
    }

    private List<Row> rows = List.of();
    private int listHeight;
    private Button[] tabs = new Button[0];
    private final Button[] grades = new Button[Grade.values().length];
    private Button make;
    private Button makeSet;
    private boolean[] affordable = new boolean[0];
    private float yaw = 215.0F;
    private long lastFrame = Util.getMillis();
    private boolean draggingPart;
    private boolean draggingBar;

    public PartsBenchScreen(PartsBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    /** Shows {@code recipe}, made to {@code how}, the next time the bench is opened or gone back to. */
    public static void choose(ResourceLocation recipe, PartKind.Group page, Grade how) {
        picked = recipe;
        group = page;
        grade = how;
        scroll = -1.0F;
    }

    @Override
    protected void init() {
        super.init();
        String[] names = new String[PartKind.Group.values().length];
        int[] widths = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = "part_group.reikocars." + PartKind.Group.values()[i].name().toLowerCase(java.util.Locale.ROOT);
            widths[i] = font.width(Component.translatable(names[i])) + 6;
        }
        tabs = addTabs(8, 18, names, widths, i -> openPage(PartKind.Group.values()[i]));
        for (Grade each : Grade.values()) {
            int width = RIGHT_WIDTH / 4;
            grades[each.ordinal()] = addRenderableWidget(Button.builder(each.displayName(), button -> grade = each)
                    .bounds(leftPos + RIGHT_X + each.ordinal() * width, topPos + GRADES_Y, width - 1, 13).build());
        }
        int half = (RIGHT_WIDTH - 4) / 2;
        make = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.make"), button -> make(false))
                .bounds(leftPos + RIGHT_X, topPos + HEIGHT - 26, half, 17).build());
        makeSet = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.make_set", PartsBenchMenu.SET), button -> make(true))
                .bounds(leftPos + RIGHT_X + half + 4, topPos + HEIGHT - 26, half, 17).build());
        if (com.reiko.cars.guide.Guide.available()) {
            Button guide = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.guide"), button -> {
                minecraft.player.closeContainer();
                com.reiko.cars.guide.Guide.open("custom/building");
            }).bounds(leftPos + WIDTH - 48, topPos + 4, 40, 12).build());
            guide.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.parts_bench.guide.hint")));
        }
        if (index() < 0 && !menu.recipes().isEmpty()) {
            picked = menu.recipes().getFirst().id();
        }
        layOut();
        if (scroll < 0.0F) {
            // Down to what was asked for.
            int at = index();
            scroll = rows.stream().filter(row -> row.recipes.contains(at)).findFirst().map(row -> (float) row.y - 30.0F).orElse(0.0F);
        }
        scroll = Mth.clamp(scroll, 0.0F, maxScroll());
        refresh();
    }

    private void openPage(PartKind.Group page) {
        group = page;
        scroll = 0.0F;
        layOut();
        // The first one on it.
        for (int i = 0; i < menu.recipes().size(); i++) {
            if (recipe(i).group() == page) {
                picked = menu.recipes().get(i).id();
                break;
            }
        }
        refresh();
    }

    private PartRecipe recipe(int index) {
        return menu.recipes().get(index).value();
    }

    private int index() {
        for (int i = 0; i < menu.recipes().size(); i++) {
            if (menu.recipes().get(i).id().equals(picked)) {
                return i;
            }
        }
        return -1;
    }

    /** What it'd be made to: what's picked, for the ones that come in grades. */
    private static Grade grade(PartRecipe recipe) {
        return recipe.isGraded() ? grade : Grade.STOCK;
    }

    /** Works out the list's rows for this page. */
    private void layOut() {
        rows = new ArrayList<>();
        int y = 0;
        PartKind kind = null;
        List<Integer> row = null;
        for (int i = 0; i < menu.recipes().size(); i++) {
            PartRecipe recipe = recipe(i);
            if (recipe.group() != group) {
                continue;
            }
            CustomPart part = CustomPartItem.of(recipe.result(Grade.STOCK));
            if (part != null && part.kind() != kind) {
                kind = part.kind();
                y += row == null ? 0 : CELL;
                rows.add(new Row(part.isBlock() ? Component.translatable("part_kind.reikocars.engine_block") : kind.displayName(), List.of(), y));
                y += HEADER;
                row = null;
            }
            if (row == null || row.size() == COLUMNS) {
                y += row == null ? 0 : CELL;
                row = new ArrayList<>();
                rows.add(new Row(null, row, y));
            }
            row.add(i);
        }
        listHeight = y + (row == null ? 0 : CELL);
    }

    private int maxScroll() {
        return Math.max(0, listHeight - (LIST_BOTTOM - LIST_Y - 2));
    }

    private void refresh() {
        affordable = new boolean[menu.recipes().size()];
        for (int i = 0; i < affordable.length; i++) {
            PartRecipe recipe = recipe(i);
            affordable[i] = recipe.group() == group && menu.canMake(recipe, grade(recipe), 1);
        }
        int index = index();
        PartRecipe recipe = index < 0 ? null : recipe(index);
        boolean graded = recipe != null && recipe.isGraded();
        for (Button button : grades) {
            button.visible = graded;
        }
        make.active = index >= 0 && affordable[index];
        makeSet.active = index >= 0 && menu.canMake(recipe, grade(recipe), PartsBenchMenu.SET);
        Tooltip why = Tooltip.create(Component.translatable("gui.reikocars.parts_bench.short"));
        make.setTooltip(make.active ? null : why);
        makeSet.setTooltip(makeSet.active ? null : why);
    }

    private void make(boolean set) {
        int index = index();
        if (index >= 0) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, PartsBenchMenu.button(index, grade(recipe(index)), set));
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        tooltips(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        drawList(graphics, mouseX, mouseY);
        int index = index();
        if (index >= 0) {
            drawPicked(graphics, recipe(index), mouseX, mouseY);
        }
    }

    private void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    private void drawList(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + LIST_X;
        int y0 = topPos + LIST_Y;
        int y1 = topPos + LIST_BOTTOM;
        sunken(graphics, x, y0, x + LIST_WIDTH, y1, 0xFF9A9A9A);
        int hovered = at(mouseX, mouseY);
        int chosen = index();
        graphics.enableScissor(x, y0, x + LIST_WIDTH, y1);
        for (Row row : rows) {
            int y = y0 + 1 + row.y - (int) scroll;
            if (y > y1 || y + CELL < y0) {
                continue;
            }
            if (row.header != null) {
                graphics.drawString(font, fit(row.header, LIST_WIDTH - 4), x + 2, y + 2, 0xFF2B2E33, false);
                continue;
            }
            for (int i = 0; i < row.recipes.size(); i++) {
                int index = row.recipes.get(i);
                int cx = x + 1 + i * CELL;
                boolean can = index < affordable.length && affordable[index];
                graphics.fill(cx, y, cx + CELL - 1, y + CELL - 1, index == chosen ? GOLD : index == hovered ? 0xFFFFFFFF : 0xFF6E6E6E);
                graphics.fill(cx + 1, y + 1, cx + CELL - 2, y + CELL - 2, can ? 0xFFA9C6A2 : 0xFFB4B4B4);
                graphics.renderItem(recipe(index).result(Grade.STOCK), cx + 1, y + 1);
            }
        }
        graphics.disableScissor();
        // The scroll bar.
        int bar = x + LIST_WIDTH + 3;
        sunken(graphics, bar, y0, bar + 5, y1, 0xFF6E6E6E);
        if (maxScroll() > 0) {
            int length = Math.max(16, (y1 - y0) * (y1 - y0) / listHeight);
            int top = y0 + Math.round((y1 - y0 - length) * scroll / maxScroll());
            graphics.fill(bar, top, bar + 5, top + length, 0xFFF0F0F0);
            graphics.fill(bar + 1, top + 1, bar + 5, top + length, 0xFFB0B0B0);
        }
    }

    private void drawPicked(GuiGraphics graphics, PartRecipe recipe, int mouseX, int mouseY) {
        int x0 = leftPos + RIGHT_X;
        int x1 = x0 + RIGHT_WIDTH;
        int y0 = topPos + LIST_Y;
        int y1 = topPos + PREVIEW_BOTTOM;
        sunken(graphics, x0, y0, x1, y1, 0xFF161D26);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF34465A, 0xFF161D26);
        long now = Util.getMillis();
        if (!draggingPart && !(mouseX >= x0 && mouseX < x1 && mouseY >= y0 && mouseY < y1)) {
            yaw = (yaw + Math.min(0.25F, (now - lastFrame) / 1000.0F) * 30.0F) % 360.0F;
        }
        lastFrame = now;
        Grade grade = grade(recipe);
        ItemStack stack = recipe.result(grade);
        CustomPart part = CustomPartItem.of(stack);
        graphics.enableScissor(x0, y0, x1, y1);
        if (part != null) {
            PartPreview.draw(graphics, part, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, x1 - x0 - 6, y1 - y0 - 6, yaw);
        } else if (stack.getItem() instanceof CarItem car && car.carType().isCustom()) {
            PartPreview.draw(graphics, car.carType(), Build.EMPTY, Fitted.PRIMER, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (x1 - x0) * 0.78F, yaw);
        } else {
            graphics.renderItem(stack, (x0 + x1) / 2 - 8, (y0 + y1) / 2 - 8);
        }
        graphics.disableScissor();
        graphics.drawString(font, fit(stack.getHoverName().copy().withStyle(ChatFormatting.RESET), RIGHT_WIDTH), x0, y1 + 4, 0xFF202020, false);

        int y = topPos + (recipe.isGraded() ? GRADES_Y + 16 : GRADES_Y);
        if (recipe.isGraded()) {
            Button button = grades[grade.ordinal()];
            graphics.renderOutline(button.getX() - 1, button.getY() - 1, button.getWidth() + 2, button.getHeight() + 2, GOLD);
        }
        List<Component> lines = facts(recipe, grade);
        int room = (topPos + MATERIALS_Y - 3 - y) / 9;
        for (int i = 0; i < Math.min(room, lines.size()); i++) {
            Component line = i == room - 1 && lines.size() > room ? Component.translatable("gui.reikocars.parts_bench.more", lines.size() - i) : lines.get(i);
            graphics.drawString(font, fit(line, RIGHT_WIDTH), x0, y + i * 9, 0xFF40525F, false);
        }

        List<SizedIngredient> materials = recipe.materials(grade);
        for (int i = 0; i < materials.size(); i++) {
            int x = x0 + 1 + i * 18;
            int my = topPos + MATERIALS_Y + 1;
            boolean enough = minecraft.player.hasInfiniteMaterials() || menu.carried(materials.get(i)) >= materials.get(i).count();
            drawSlot(graphics, x, my);
            if (!enough) {
                graphics.fill(x, my, x + 16, my + 16, 0x70D03030);
            }
            ItemStack shown = shown(materials.get(i));
            graphics.renderItem(shown, x, my);
            graphics.renderItemDecorations(font, shown, x, my, Integer.toString(materials.get(i).count()));
        }
    }

    /** What it does, in a few lines. */
    private static List<Component> facts(PartRecipe recipe, Grade grade) {
        ItemStack stack = recipe.result(grade);
        CustomPart part = CustomPartItem.of(stack);
        if (part != null) {
            return PartText.stats(part, grade);
        }
        if (stack.getItem() instanceof CarItem car && car.carType().isCustom()) {
            FrameKind frame = FrameKind.of(car.carType());
            return List.of(Component.translatable("item.reikocars.frame.seats", frame.seats.size()), Component.translatable("item.reikocars.frame.bay", frame.bay),
                    Component.translatable("item.reikocars.frame.doors", frame.doors),
                    Component.translatable(frame.rearEngine ? "item.reikocars.frame.engine_back" : "item.reikocars.frame.engine_front"));
        }
        return List.of();
    }

    /** One of the things a material can be, changing now and then. */
    private static ItemStack shown(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        drawSelectedTab(graphics, tabs[group.ordinal()]);
    }

    private void tooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = at(mouseX, mouseY);
        if (hovered >= 0) {
            graphics.renderTooltip(font, recipe(hovered).result(Grade.STOCK), mouseX, mouseY);
            return;
        }
        int index = index();
        if (index < 0) {
            return;
        }
        PartRecipe recipe = recipe(index);
        int x = mouseX - leftPos - RIGHT_X;
        int y = mouseY - topPos;
        if (x < 0 || x >= RIGHT_WIDTH) {
            return;
        }
        List<SizedIngredient> materials = recipe.materials(grade(recipe));
        if (y >= MATERIALS_Y && y < MATERIALS_Y + 18 && x / 18 < materials.size()) {
            SizedIngredient material = materials.get(x / 18);
            int have = menu.carried(material);
            graphics.renderTooltip(font, Component.translatable("gui.reikocars.parts_bench.have", shown(material).getHoverName(), have, material.count())
                    .withStyle(have >= material.count() ? ChatFormatting.GREEN : ChatFormatting.RED), mouseX, mouseY);
        } else if (y >= LIST_Y && y < PREVIEW_BOTTOM + 14 || y >= GRADES_Y + 14 && y < MATERIALS_Y) {
            if (!draggingPart) {
                graphics.renderTooltip(font, recipe.result(grade(recipe)), mouseX, mouseY);
            }
        }
    }

    // ---- the mouse ----

    /** The recipe under the mouse in the list, or -1. */
    private int at(double mouseX, double mouseY) {
        double x = mouseX - leftPos - LIST_X - 1;
        double y = mouseY - topPos - LIST_Y;
        if (x < 0 || x >= COLUMNS * CELL || y < 0 || y >= LIST_BOTTOM - LIST_Y) {
            return -1;
        }
        double at = y - 1 + (int) scroll;
        for (Row row : rows) {
            if (row.header == null && at >= row.y && at < row.y + CELL && (int) (x / CELL) < row.recipes.size()) {
                return row.recipes.get((int) (x / CELL));
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int index = at(mouseX, mouseY);
        if (index >= 0 && button == 0) {
            picked = menu.recipes().get(index).id();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            refresh();
            return true;
        }
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (button == 0 && x >= RIGHT_X && x < RIGHT_X + RIGHT_WIDTH && y >= LIST_Y && y < PREVIEW_BOTTOM) {
            draggingPart = true;
            return true;
        }
        if (button == 0 && x >= LIST_X + LIST_WIDTH + 2 && x < LIST_X + LIST_WIDTH + 9 && y >= LIST_Y && y < LIST_BOTTOM) {
            draggingBar = true;
            dragBar(mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void dragBar(double mouseY) {
        double room = LIST_BOTTOM - LIST_Y;
        double length = Math.max(16.0, room * room / Math.max(1, listHeight));
        scroll = (float) Mth.clamp((mouseY - topPos - LIST_Y - length / 2.0) / Math.max(1.0, room - length), 0.0, 1.0) * maxScroll();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingPart) {
            yaw = (float) ((yaw - dragX * 2.0) % 360.0);
            return true;
        }
        if (draggingBar) {
            dragBar(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean dragging = draggingPart || draggingBar;
        draggingPart = false;
        draggingBar = false;
        return dragging || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double x = mouseX - leftPos;
        if (x >= LIST_X && x < LIST_X + LIST_WIDTH + 10 && maxScroll() > 0) {
            scroll = Mth.clamp(scroll - (float) scrollY * CELL, 0.0F, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
