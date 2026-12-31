package com.reiko.cars.client.custom;

import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.network.BlueprintPayload;
import com.reiko.cars.welding.Welding;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A blueprint, unrolled: the car, turning, and what it can do on the left; on the right its shopping list, part by part, with what's
 * on the car that's being built and what's in the player's pockets ticked off, or what it takes to make the rest. Its code goes to
 * the clipboard from here. On a blank one, a friend's code is pasted instead, and it's all shown before it's drawn.
 */
public final class BlueprintScreen extends Screen {
    private static final int WIDTH = 304;
    private static final int HEIGHT = 208;
    private static final int LEFT = 8;
    private static final int LEFT_WIDTH = 124;
    private static final int PICTURE_Y = 26;
    private static final int PICTURE_HEIGHT = 76;
    private static final int RIGHT = LEFT + LEFT_WIDTH + 8;
    private static final int LIST_WIDTH = WIDTH - 8 - RIGHT - 9;
    private static final int LIST_Y = 38;
    private static final int LIST_BOTTOM = HEIGHT - 9;
    private static final int ROW = 18;
    private static final int LABEL = 0xFF404040;
    private static final int MUTED = 0xFF5C5C5C;
    private static final int RED = 0xFFB3261E;
    private static final int PAPER = 0xFF1F4E8C;
    private static final int LINES = 0xFF3E6DAA;

    private static boolean materials;

    private final InteractionHand hand;
    /** The car it was held up to, or null: then it's whichever one's near. */
    @Nullable
    private final Workpiece heldTo;
    /** Whether the one in hand is blank: {@link #blueprint} is only what's been pasted so far. */
    private final boolean blank;
    @Nullable
    private Blueprint blueprint;
    @Nullable
    private Workpiece car;
    private ShoppingList list = new ShoppingList(List.of());
    private List<SizedIngredient> needed = List.of();
    private List<RecipeHolder<PartRecipe>> recipes = List.of();
    /** What the last button did, or what's wrong. */
    @Nullable
    private Component status;
    private int statusColor;
    private int left;
    private int top;
    private Button[] tabs = new Button[0];
    @Nullable
    private EditBox nameBox;
    private float scroll;
    private float yaw = 215.0F;
    private long lastFrame = Util.getMillis();
    private boolean turning;
    private boolean draggingBar;
    private int ticks;

    private BlueprintScreen(InteractionHand hand, @Nullable Blueprint blueprint, @Nullable Workpiece heldTo) {
        super(Component.translatable("item.reikocars.blueprint"));
        this.hand = hand;
        this.blueprint = blueprint;
        this.blank = blueprint == null;
        this.heldTo = heldTo;
    }

    /** Opens the blueprint in {@code hand}, held up to {@code car} or to nothing. */
    public static void open(InteractionHand hand, @Nullable Workpiece car) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getItemInHand(hand).getItem() instanceof BlueprintItem) {
            minecraft.setScreen(new BlueprintScreen(hand, BlueprintItem.of(minecraft.player.getItemInHand(hand)), car));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        recipes = PartRecipe.sorted(minecraft.level.getRecipeManager());
        String name = nameBox != null ? nameBox.getValue() : blueprint == null ? "" : blueprint.name();
        nameBox = null;
        int buttons = top + HEIGHT - 26;
        if (blank) {
            int half = (LEFT_WIDTH - 4) / 2;
            addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.blueprint.paste"), button -> paste())
                    .bounds(left + LEFT, buttons, half, 17).build());
            if (blueprint == null) {
                Button plan = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.blueprint.plan"), button -> com.reiko.cars.client.plan.PlannerScreen.open(null))
                        .bounds(left + LEFT + half + 4, buttons, half, 17).build());
                plan.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.blueprint.plan.hint")));
            }
            if (blueprint != null) {
                addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.blueprint.draw"), button -> draw())
                        .bounds(left + LEFT + half + 4, buttons, half, 17).build());
            }
        } else {
            nameBox = addRenderableWidget(new EditBox(font, left + LEFT + 1, top + 8, LEFT_WIDTH - 2, 14, Component.translatable("gui.reikocars.blueprint.name")));
            nameBox.setMaxLength(Blueprint.LONGEST_NAME);
            nameBox.setValue(name);
            nameBox.setHint(blueprint.named("").title().copy().withStyle(ChatFormatting.DARK_GRAY));
            int half = (LEFT_WIDTH - 4) / 2;
            boolean trailer = blueprint.isTrailer(); // (the planner has only cars)
            Button change = trailer ? null : addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.blueprint.change"), button -> com.reiko.cars.client.plan.PlannerScreen.open(null, blueprint.named(nameBox.getValue()), hand))
                    .bounds(left + LEFT, buttons, half, 17).build());
            if (change != null) {
                change.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.blueprint.change.hint")));
            }
            Button copy = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.blueprint.copy"), button -> copy())
                    .bounds(trailer ? left + LEFT : left + LEFT + half + 4, buttons, trailer ? LEFT_WIDTH : half, 17).build());
            copy.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.blueprint.copy.hint")));
        }
        tabs = new Button[] {tab("parts", 0, false), tab("materials", 1, true)};
        for (Button tab : tabs) {
            tab.visible = blueprint != null;
        }
        count();
    }

    private Button tab(String name, int at, boolean page) {
        int width = (LIST_WIDTH + 7) / 2;
        return addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.blueprint." + name), button -> {
            materials = page;
            scroll = 0.0F;
        }).bounds(left + RIGHT + at * (width + 1), top + 8, width, 14).build());
    }

    /** Counts up what's on the car and what's in the player's pockets. */
    private void count() {
        if (blueprint == null || minecraft.player == null) {
            return;
        }
        car = heldTo == null || heldTo.isGone() || !ShoppingList.isFor(blueprint, heldTo) ? ShoppingList.workFor(blueprint, minecraft.player) : heldTo;
        list = ShoppingList.of(blueprint, car, minecraft.player.getInventory().items).unfinishedFirst();
        needed = list.materials(recipes);
        scroll = Mth.clamp(scroll, 0.0F, maxScroll());
    }

    private void say(Component message, int color) {
        status = message;
        statusColor = color;
    }

    // ---- what the buttons do ----

    private void copy() {
        String code = blueprint.named(nameBox.getValue()).code();
        minecraft.keyboardHandler.setClipboard(code);
        say(Component.translatable("gui.reikocars.blueprint.copied"), 0xFF6BE37A);
    }

    private void paste() {
        Blueprint.Reading reading = Blueprint.read(minecraft.keyboardHandler.getClipboard());
        if (reading.blueprint() != null) {
            blueprint = reading.blueprint();
            scroll = 0.0F;
            rebuildWidgets();
        }
        if (reading.problem() != null) {
            say(reading.problem(), 0xFFFF9C8F);
        } else {
            status = null;
        }
    }

    private void draw() {
        PacketDistributor.sendToServer(new BlueprintPayload(hand == InteractionHand.MAIN_HAND, true, blueprint.code()));
        minecraft.setScreen(null);
    }

    @Override
    public void removed() {
        if (nameBox != null && blueprint != null && !blueprint.named(nameBox.getValue()).name().equals(blueprint.name())) {
            PacketDistributor.sendToServer(new BlueprintPayload(hand == InteractionHand.MAIN_HAND, false, nameBox.getValue()));
        }
        super.removed();
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0) {
            count();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean typing = nameBox != null && nameBox.isFocused();
        if (!typing && blank && isPaste(keyCode)) {
            paste();
            return true;
        }
        if (!typing && !blank && isCopy(keyCode)) {
            copy();
            return true;
        }
        if (!typing && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ---- drawing ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        CustomCarCard.panel(graphics, left, top, WIDTH, HEIGHT);
        drawPicture(graphics, mouseX, mouseY);
        drawFacts(graphics);
        if (blueprint == null) {
            drawBlank(graphics);
        } else {
            drawList(graphics);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (blueprint != null) {
            Button tab = tabs[materials ? 1 : 0];
            graphics.renderOutline(tab.getX(), tab.getY(), tab.getWidth(), tab.getHeight(), 0xFFFFC83D);
            tooltips(graphics, mouseX, mouseY);
        }
    }

    /** The car on blue paper, ruled in squares. */
    private void drawPicture(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = left + LEFT;
        int y0 = top + PICTURE_Y;
        int x1 = x0 + LEFT_WIDTH;
        int y1 = y0 + PICTURE_HEIGHT;
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, PAPER);
        for (int x = x0 + 6; x < x1; x += 8) {
            graphics.fill(x, y0, x + 1, y1, (x - x0 - 6) % 32 == 0 ? 0xFF5583BE : LINES);
        }
        for (int y = y0 + 6; y < y1; y += 8) {
            graphics.fill(x0, y, x1, y + 1, (y - y0 - 6) % 32 == 0 ? 0xFF5583BE : LINES);
        }
        long now = Util.getMillis();
        if (!turning && !over(mouseX, mouseY, LEFT, PICTURE_Y, LEFT_WIDTH, PICTURE_HEIGHT)) {
            yaw = (yaw + Math.min(0.25F, (now - lastFrame) / 1000.0F) * 25.0F) % 360.0F;
        }
        lastFrame = now;
        if (blueprint != null) {
            graphics.enableScissor(x0, y0, x1, y1);
            if (blueprint.isTrailer()) {
                PartPreview.draw(graphics, blueprint.trailer(), blueprint.build(), blueprint.color(), (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, LEFT_WIDTH * 0.84F, yaw);
            } else {
                PartPreview.draw(graphics, blueprint.frame(), blueprint.build(), blueprint.color(), blueprint.livery(), (x0 + x1) / 2.0F, (y0 + y1) / 2.0F,
                        LEFT_WIDTH * 0.84F, yaw);
            }
            graphics.disableScissor();
        }
        if (status != null) {
            drawStatus(graphics, status);
        }
    }

    /** What it can do, and whose it is. */
    private void drawFacts(GuiGraphics graphics) {
        int x = left + LEFT;
        int y = top + PICTURE_Y + PICTURE_HEIGHT + 5;
        if (nameBox == null) {
            graphics.drawString(font, fit(blueprint == null ? title : blueprint.title(), LEFT_WIDTH), x, top + 11, LABEL, false);
        }
        if (blueprint != null) {
            graphics.drawString(font, fit(blueprint.frameName(), LEFT_WIDTH), x, y, LABEL, false);
            y += 10;
            List<Component> shape = Welding.shape(blueprint.build().work().form());
            for (Component line : shape) {
                graphics.drawString(font, fit(line, LEFT_WIDTH), x, y, LABEL, false);
                y += 10;
            }
            if (!blueprint.author().isEmpty()) {
                graphics.drawString(font, fit(Component.translatable("item.reikocars.blueprint.by", blueprint.author()), LEFT_WIDTH), x, y, MUTED, false);
                y += 10;
            }
            for (Component line : blueprint.lines().stream().limit(shape.isEmpty() ? 3 : 2).toList()) {
                for (FormattedCharSequence part : font.split(line, LEFT_WIDTH)) {
                    graphics.drawString(font, part, x, y, MUTED, false);
                    y += 9;
                }
                y++;
            }
        }
    }

    /** How the last button went, along the bottom of the picture. */
    private void drawStatus(GuiGraphics graphics, Component status) {
        List<FormattedCharSequence> lines = font.split(status, LEFT_WIDTH - 6);
        int x = left + LEFT;
        int bottom = top + PICTURE_Y + PICTURE_HEIGHT;
        int y = bottom - 3 - lines.size() * 9;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F); // over the car, however near it comes
        graphics.fill(x, y - 2, x + LEFT_WIDTH, bottom, 0xE0101820);
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, x + 3, y, statusColor, false);
            y += 9;
        }
        graphics.pose().popPose();
    }

    /** What a blank one is for. */
    private void drawBlank(GuiGraphics graphics) {
        int y = top + 26;
        for (int i = 1; i <= 3; i++) {
            for (FormattedCharSequence line : font.split(Component.translatable("gui.reikocars.blueprint.blank." + i), LIST_WIDTH + 6)) {
                graphics.drawString(font, line, left + RIGHT, y, MUTED, false);
                y += 10;
            }
            y += 6;
        }
    }

    private int rows() {
        return materials ? needed.size() : list.lines().size();
    }

    private int maxScroll() {
        return Math.max(0, rows() * ROW + 1 - (LIST_BOTTOM - LIST_Y));
    }

    private void drawList(GuiGraphics graphics) {
        int x = left + RIGHT;
        int y0 = top + LIST_Y;
        int y1 = top + LIST_BOTTOM;
        Component how = list.missing() == 0 && list.fitted() == list.needed() ? Component.translatable("gui.reikocars.blueprint.built")
                : materials ? Component.translatable(needed.isEmpty() ? "gui.reikocars.blueprint.all_made" : "gui.reikocars.blueprint.to_make", list.missing())
                : car != null ? Component.translatable(blueprint.isTrailer() ? "gui.reikocars.blueprint.on_trailer" : "gui.reikocars.blueprint.on_car", list.fitted(), list.needed())
                : Component.translatable("gui.reikocars.blueprint.with_you", list.needed() - list.missing(), list.needed());
        graphics.drawString(font, fit(how, LIST_WIDTH + 7), x, top + 27, LABEL, false);
        graphics.fill(x - 1, y0 - 1, x + LIST_WIDTH + 1, y1 + 1, 0xFF373737);
        graphics.fill(x, y0, x + LIST_WIDTH + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x, y0, x + LIST_WIDTH, y1, 0xFFB4B4B4);
        graphics.enableScissor(x, y0, x + LIST_WIDTH, y1);
        for (int i = 0; i < rows(); i++) {
            int y = y0 + 1 + i * ROW - (int) scroll;
            if (y + ROW < y0 || y > y1) {
                continue;
            }
            if (i % 2 == 1) {
                graphics.fill(x, y, x + LIST_WIDTH, y + ROW, 0xFFBEBEBE);
            }
            if (materials) {
                SizedIngredient material = needed.get(i);
                int have = carried(material);
                ItemStack stack = shown(material);
                drawRow(graphics, x, y, stack, stack.getHoverName(), have >= material.count(), have + "/" + material.count());
            } else {
                ShoppingList.Line line = list.lines().get(i);
                drawRow(graphics, x, y, line.stack(), line.name(), line.missing() == 0, line.needed() - line.missing() + "/" + line.needed());
            }
        }
        graphics.disableScissor();
        int bar = x + LIST_WIDTH + 3;
        graphics.fill(bar, y0, bar + 5, y1, 0xFF6E6E6E);
        if (maxScroll() > 0) {
            int length = barLength();
            int at = y0 + Math.round((y1 - y0 - length) * scroll / maxScroll());
            graphics.fill(bar, at, bar + 5, at + length, 0xFFF0F0F0);
            graphics.fill(bar + 1, at + 1, bar + 5, at + length, 0xFFB0B0B0);
        }
    }

    private void drawRow(GuiGraphics graphics, int x, int y, ItemStack stack, Component name, boolean done, String count) {
        graphics.renderItem(stack, x + 1, y + 1);
        int end = x + LIST_WIDTH - 3;
        if (done) {
            tick(graphics, end - 7, y + 5);
            end -= 11;
        } else {
            graphics.drawString(font, count, end - font.width(count), y + 5, RED, false);
            end -= font.width(count) + 4;
        }
        graphics.drawString(font, fit(name.copy().withStyle(ChatFormatting.RESET), end - x - 20), x + 20, y + 5, done ? MUTED : 0xFF202020, false);
    }

    /** A little green tick, 7 wide, with a dark edge to stand out on an item. */
    static void tick(GuiGraphics graphics, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        int[] down = {3, 4, 5, 4, 3, 2, 1};
        for (int i = 0; i < down.length; i++) {
            graphics.fill(x + i - 1, y + down[i] - 1, x + i + 2, y + down[i] + 3, 0xFF14331A);
        }
        for (int i = 0; i < down.length; i++) {
            graphics.fill(x + i, y + down[i], x + i + 1, y + down[i] + 2, 0xFF6BE37A);
        }
        graphics.pose().popPose();
    }

    private void tooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        int row = rowAt(mouseX, mouseY);
        if (row < 0) {
            return;
        }
        if (materials) {
            SizedIngredient material = needed.get(row);
            int have = carried(material);
            graphics.renderTooltip(font, Component.translatable("gui.reikocars.parts_bench.have", shown(material).getHoverName(), have, material.count())
                    .withStyle(have >= material.count() ? ChatFormatting.GREEN : ChatFormatting.RED), mouseX, mouseY);
            return;
        }
        ShoppingList.Line line = list.lines().get(row);
        List<Component> lines = getTooltipFromItem(minecraft, line.stack());
        lines.add(Component.translatable("gui.reikocars.blueprint.line", line.needed(), line.fitted(), line.carried(), line.missing())
                .withStyle(line.missing() == 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    private FormattedCharSequence fit(Component text, int width) {
        if (font.width(text) <= width) {
            return text.getVisualOrderText();
        }
        return net.minecraft.locale.Language.getInstance().getVisualOrder(FormattedText.composite(font.substrByWidth(text, width - font.width("...")), FormattedText.of("...")));
    }

    private int carried(SizedIngredient material) {
        return minecraft.player.getInventory().items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    private static ItemStack shown(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    // ---- the mouse ----

    private boolean over(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= left + x && mouseX < left + x + width && mouseY >= top + y && mouseY < top + y + height;
    }

    private int rowAt(double mouseX, double mouseY) {
        if (blueprint == null || !over(mouseX, mouseY, RIGHT, LIST_Y, LIST_WIDTH, LIST_BOTTOM - LIST_Y)) {
            return -1;
        }
        int row = (int) ((mouseY - top - LIST_Y - 1 + (int) scroll) / ROW);
        return row < rows() ? row : -1;
    }

    private int barLength() {
        int room = LIST_BOTTOM - LIST_Y;
        return Math.max(16, room * room / Math.max(room, rows() * ROW));
    }

    private void dragBar(double mouseY) {
        double length = barLength();
        scroll = (float) Mth.clamp((mouseY - top - LIST_Y - length / 2.0) / Math.max(1.0, LIST_BOTTOM - LIST_Y - length), 0.0, 1.0) * maxScroll();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && blueprint != null && over(mouseX, mouseY, LEFT, PICTURE_Y, LEFT_WIDTH, PICTURE_HEIGHT)) {
            turning = true;
            return true;
        }
        if (button == 0 && blueprint != null && over(mouseX, mouseY, RIGHT + LIST_WIDTH + 2, LIST_Y, 7, LIST_BOTTOM - LIST_Y)) {
            draggingBar = true;
            dragBar(mouseY);
            return true;
        }
        if (nameBox != null && !nameBox.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (turning) {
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
        boolean dragging = turning || draggingBar;
        turning = false;
        draggingBar = false;
        return dragging || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (blueprint != null && over(mouseX, mouseY, RIGHT, LIST_Y, LIST_WIDTH + 10, LIST_BOTTOM - LIST_Y)) {
            scroll = Mth.clamp(scroll - (float) scrollY * ROW, 0.0F, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
