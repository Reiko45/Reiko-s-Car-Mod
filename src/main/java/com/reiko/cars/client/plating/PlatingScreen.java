package com.reiko.cars.client.plating;

import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.network.PlatingPayload;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.PlatingMenu;
import com.reiko.cars.wheels.Forming;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * What the screens of the Buffing Wheel, the Plating Tank and the Engraver's Bench have in common. First there's a part to pick out of what
 * the player's carrying, turning, as it'd look when it's done. Then it's done, a step every tick, and at the end there's how it came out.
 */
public abstract class PlatingScreen extends ShopScreenBase<PlatingMenu> {
    protected static final int WIDTH = 340;
    protected static final int HEIGHT = 222;
    protected static final int BUTTONS_Y = HEIGHT - 26;
    protected static final int COST_Y = HEIGHT - 47;
    protected static final int TOP = 18;
    protected static final int LEFT = 8;
    protected static final int LEFT_WIDTH = 96;
    protected static final int VIEW_X = 110;
    protected static final int VIEW_WIDTH = 104;
    protected static final int VIEW_HEIGHT = 96;
    protected static final int STRIP_Y = TOP + VIEW_HEIGHT + 4;
    protected static final int ACROSS = 5;
    protected static final int DOWN = 2;
    protected static final int ROWS_X = 220;
    protected static final int ROW = 14;
    protected static final int DIM = 0xFF5B6470;
    protected static final int BAD = 0xFFB3261E;
    protected static final int PALE = 0xFFE8EBEF;
    protected static final int MUTED = 0xFF98A1AD;
    protected static final int GREEN = 0xFF7BD88F;
    protected static final int AMBER = 0xFFFFC83D;
    protected static final int RED = 0xFFFF7A6B;

    /** What's going on. */
    protected enum Phase {
        PICKING, WORKING,
        /** It's done, but the server hasn't said how it came out yet. */
        WAITING, DONE
    }

    /** Something to pick: what it's called, what it is now, going on to the next of them or back, and whether there's any picking it now. */
    protected record Row(Component label, Supplier<Component> value, IntConsumer step, Component hint, BooleanSupplier on) {
    }

    protected Phase phase = Phase.PICKING;
    @Nullable
    protected Forming forming;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    protected final List<Row> rows = new ArrayList<>();
    protected int slot = -1;
    private int page;
    private int count = 1;
    /** The part being worked on, as it was. */
    protected ItemStack working = ItemStack.EMPTY;
    protected Plating wanted = Plating.POLISHED;
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";

    protected float yaw = -32.0F;
    protected float yawBefore = yaw;
    private boolean turning;
    /** Whether the button or the space bar's held down, while it's being worked on. */
    protected boolean holding;

    private Button one;
    private Button all;
    private Button back;
    private Button leave;

    protected PlatingScreen(PlatingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        seen = menu.times();
    }

    /** The screen for whichever {@code menu} is of. */
    public static PlatingScreen of(PlatingMenu menu, Inventory inventory, Component title) {
        return switch (menu.shop) {
            case WHEEL -> new BuffingScreen(menu, inventory, title);
            case TANK -> new TankScreen(menu, inventory, title);
            case BENCH -> new EngravingScreen(menu, inventory, title);
        };
    }

    // ---- what each of them does its own way ----

    /** What's to be done to the part: only what this place does counts. */
    protected abstract Plating wanted();

    /** What whoever's at it is doing this tick. */
    protected abstract int input();

    /** Draws what's left of the part, and anything else of this one's own. */
    protected abstract void drawPicking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY);

    protected abstract void drawWorking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1);

    protected void started() {
    }

    // ---- the part ----

    protected ItemStack part() {
        return phase == Phase.PICKING ? menu.carried(slot) : working;
    }

    /** What's in the way of doing it now, or null. */
    @Nullable
    protected Component trouble() {
        List<Integer> parts = menu.parts();
        if (parts.isEmpty()) {
            return Component.translatable("gui.reikocars.plating.no_parts");
        }
        return parts.contains(slot) ? Platable.wrong(menu.carried(slot), menu.shop) : Component.translatable("gui.reikocars.plating.pick");
    }

    /** How many of the part can be done at once. */
    private int most() {
        return Math.min(PlatingMenu.MOST, menu.carried(slot).getCount());
    }

    /** {@code stack} as it'd be with {@code plating} on it. */
    protected static Fitted fitted(ItemStack stack, @Nullable Plating plating) {
        Fitted fitted = CustomPartItem.fitted(stack, 0);
        return plating == null ? fitted : fitted.withPlating(plating);
    }

    // ---- buttons ----

    @Override
    protected void init() {
        super.init();
        String shop = menu.shop.getSerializedName();
        one = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.plating.one." + shop), button -> start(1)).bounds(leftPos + 8, topPos + BUTTONS_Y, 92, 18).build());
        all = addRenderableWidget(Button.builder(Component.empty(), button -> start(most())).bounds(leftPos + 103, topPos + BUTTONS_Y, 72, 18).build());
        back = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.plating.back"), button -> phase(Phase.PICKING)).bounds(leftPos + WIDTH / 2 - 60, topPos + BUTTONS_Y, 120, 18).build());
        leave = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.leave"), button -> leave()).bounds(leftPos + WIDTH - 98, topPos + BUTTONS_Y, 90, 18).build());
        refresh();
    }

    protected void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        refresh();
    }

    protected void refresh() {
        boolean picking = phase == Phase.PICKING;
        if (picking) {
            List<Integer> parts = menu.parts();
            page = Mth.clamp(page, 0, Math.max(0, (parts.size() - 1) / (ACROSS * DOWN)));
            if (!parts.contains(slot)) {
                slot = parts.isEmpty() ? -1 : parts.getFirst();
            }
        }
        boolean can = picking && trouble() == null && PlatingMenu.makes(menu.shop, wanted());
        one.visible = picking;
        one.active = can && menu.canPay(wanted(), 1);
        all.visible = picking && most() > 1;
        all.setMessage(Component.translatable("gui.reikocars.plating.all", most()));
        all.active = can && menu.canPay(wanted(), most());
        back.visible = phase == Phase.DONE;
        leave.visible = phase == Phase.WORKING && !forming.isUsed();
    }

    protected static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- doing it ----

    /** Picks what's in the player's {@code slot}. */
    public void pick(int slot) {
        this.slot = slot;
        refresh();
    }

    /** Starts on {@code count} of the part that's picked. */
    public void start(int count) {
        Plating plating = wanted();
        if (count < 1 || count > most() || trouble() != null || !PlatingMenu.makes(menu.shop, plating) || !menu.canPay(plating, count)) {
            return;
        }
        this.count = count;
        working = menu.carried(slot).copy();
        wanted = plating;
        forming = PlatingMenu.forming(menu.shop, plating);
        trace.reset();
        told = false;
        seen = menu.times();
        clearFeedback();
        PacketDistributor.sendToServer(new PlatingPayload(PlatingPayload.START, slot, count, plating, new byte[0]));
        phase(Phase.WORKING);
        started();
    }

    private void leave() {
        PacketDistributor.sendToServer(PlatingPayload.of(PlatingPayload.STOP));
        phase(Phase.PICKING);
    }

    private void work() {
        int input = input();
        forming.step(input);
        trace.write(input);
        if (forming.isUsed() && !told) {
            told = true;
            PacketDistributor.sendToServer(PlatingPayload.of(PlatingPayload.USED));
            refresh();
        }
        if (forming.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = forming.verdict();
        PacketDistributor.sendToServer(new PlatingPayload(PlatingPayload.DONE, 0, 0, Plating.POLISHED, trace.toByteArray()));
        waiting = net.minecraft.Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        yawBefore = yaw;
        if (!turning) {
            yaw += 0.8F;
        }
        if (phase == Phase.WORKING) {
            work();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                phase(Phase.DONE);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F));
            } else if (net.minecraft.Util.getMillis() - waiting > 4000L) {
                phase(Phase.PICKING);
            }
        } else {
            refresh();
        }
    }

    /** Whether it's being worked on just now. */
    public boolean isWorking() {
        return phase == Phase.WORKING;
    }

    /** Holds the button down, or lets it go. (For showing it off.) */
    public void hold(boolean holding) {
        this.holding = holding;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public Forming forming() {
        return forming;
    }

    /** Whatever's under way stays the way it is. */
    @Override
    public void onClose() {
        if (phase == Phase.WORKING && forming.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        phase = phase == Phase.WORKING ? Phase.PICKING : phase; // (so its noises stop)
    }

    /** Where a noise from this machine comes from. */
    protected Vec3 place() {
        return Vec3.atCenterOf(menu.pos());
    }

    protected boolean isGoing() {
        return phase == Phase.WORKING && minecraft != null && minecraft.screen == this;
    }

    // ---- the mouse and the keys ----

    protected void row(String key, Supplier<Component> value, IntConsumer step, BooleanSupplier on) {
        rows.add(new Row(Component.translatable("gui.reikocars.plating.row." + key), value, step, Component.translatable("gui.reikocars.plating.row." + key + ".hint"), on));
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    protected static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - ROWS_X;
        int i = Mth.floor((mouseY - topPos - TOP) / ROW);
        return phase != Phase.PICKING || x < 0 || x >= WIDTH - LEFT - ROWS_X || i < 0 || i >= rows.size() || !rows.get(i).on.getAsBoolean() ? -1 : i;
    }

    /** Where what a row's set to starts: its arrow back's there. */
    private static int valueX() {
        return ROWS_X + 36;
    }

    /** The player's slot with the part the mouse is on in the strip, or -1. */
    private int stripAt(double mouseX, double mouseY) {
        int x = Mth.floor((mouseX - leftPos - VIEW_X) / 18);
        int y = Mth.floor((mouseY - topPos - STRIP_Y) / 18);
        int i = page * ACROSS * DOWN + y * ACROSS + x;
        List<Integer> parts = menu.parts();
        return phase != Phase.PICKING || x < 0 || y < 0 || x >= ACROSS || y >= DOWN || i >= parts.size() ? -1 : parts.get(i);
    }

    private boolean overStrip(double mouseX, double mouseY) {
        return mouseX >= leftPos + VIEW_X && mouseX < leftPos + VIEW_X + VIEW_WIDTH && mouseY >= topPos + STRIP_Y && mouseY < topPos + STRIP_Y + DOWN * 18;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.WORKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            holding = true;
            return true;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            boolean left = mouseX - leftPos >= valueX() && mouseX - leftPos < valueX() + 10;
            rows.get(row).step.accept(button == 1 || left ? -1 : 1);
            click();
            refresh();
            return true;
        }
        int picked = stripAt(mouseX, mouseY);
        if (picked >= 0) {
            pick(picked);
            click();
            return true;
        }
        if (phase == Phase.PICKING && button == 0 && mouseX >= leftPos + VIEW_X && mouseX < leftPos + VIEW_X + VIEW_WIDTH && mouseY >= topPos + TOP && mouseY < topPos + TOP + VIEW_HEIGHT) {
            turning = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (turning) {
            yaw += (float) dragX * 1.2F;
            yawBefore = yaw;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            holding = false;
            turning = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && scrollY != 0.0) {
            rows.get(row).step.accept(scrollY > 0.0 ? 1 : -1);
            refresh();
            return true;
        }
        if (phase == Phase.PICKING && scrollY != 0.0 && overStrip(mouseX, mouseY)) {
            page += scrollY > 0.0 ? -1 : 1;
            refresh();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.WORKING && key == GLFW.GLFW_KEY_SPACE) {
            holding = true;
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE) {
            holding = false;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (phase != Phase.PICKING) {
            return;
        }
        int row = rowAt(mouseX, mouseY);
        int picked = stripAt(mouseX, mouseY);
        int material = materialAt(mouseX, mouseY);
        if (row >= 0 && mouseX - leftPos < valueX()) {
            graphics.renderTooltip(font, font.split(rows.get(row).hint, 180), mouseX, mouseY);
        } else if (picked >= 0) {
            graphics.renderTooltip(font, menu.carried(picked), mouseX, mouseY);
        } else if (material >= 0) {
            SizedIngredient wants = PlatingMenu.materials(menu.shop, wanted()).get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(),
                    Component.translatable("gui.reikocars.wheels.carried", menu.carried(wants), wants.count()).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else {
            hover(graphics, mouseX, mouseY);
        }
    }

    /** Whatever else there is to say about what the mouse is on. */
    protected void hover(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    protected static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        if (phase == Phase.PICKING) {
            drawPicking(graphics, partialTick, mouseX, mouseY);
            drawPart(graphics, partialTick);
            drawStrip(graphics, mouseX, mouseY);
            drawRows(graphics, mouseX, mouseY);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + 18;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        drawWorking(graphics, partialTick, mouseX, mouseY, x0, y0, x1, y1);
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        if (!part().isEmpty()) {
            Component name = Component.literal(part().getHoverName().getString());
            name = fit(count > 1 && phase != Phase.PICKING ? Component.translatable("gui.reikocars.machine.several", count, name) : name, WIDTH - 24 - font.width(title));
            graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        }
        if (phase == Phase.PICKING) {
            drawFeedback(graphics, 8, HEIGHT - 6, LABEL_COLOR);
        }
    }

    /** Draws the part, turning, as it'd look when it's done. */
    private void drawPart(GuiGraphics graphics, float partialTick) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        sunken(graphics, x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xFF7C858F, 0xFF3A4048);
        ItemStack stack = menu.carried(slot);
        if (!stack.isEmpty() && CustomPartItem.of(stack) != null) {
            graphics.enableScissor(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT);
            boolean fit = Platable.wrong(stack, menu.shop) == null;
            Plating then = !fit || !PlatingMenu.makes(menu.shop, wanted()) ? null : shown(PlatingMenu.after(menu.shop, stack, wanted(), 97));
            PartPreview.draw(graphics, fitted(stack, then), x0 + VIEW_WIDTH / 2.0F, y0 + VIEW_HEIGHT / 2.0F, VIEW_WIDTH - 14, VIEW_HEIGHT - 14, Mth.lerp(partialTick, yawBefore, yaw));
            graphics.disableScissor();
        }
        Component trouble = trouble();
        if (trouble != null) {
            List<FormattedCharSequence> lines = font.split(trouble, VIEW_WIDTH - 8);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 300.0F);
            int y = y0 + VIEW_HEIGHT - 4 - lines.size() * 9;
            graphics.fill(x0, y - 3, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xD0181B20);
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, x0 + (VIEW_WIDTH - font.width(line)) / 2, y, 0xFFFFC0B8, false);
                y += 9;
            }
            graphics.pose().popPose();
        }
    }

    /** {@code plating}, as it's to be shown while it's being picked. */
    protected Plating shown(Plating plating) {
        return plating;
    }

    private void drawStrip(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Integer> parts = menu.parts();
        int hovered = stripAt(mouseX, mouseY);
        for (int i = 0; i < ACROSS * DOWN; i++) {
            int x = leftPos + VIEW_X + i % ACROSS * 18;
            int y = topPos + STRIP_Y + i / ACROSS * 18;
            int at = page * ACROSS * DOWN + i;
            sunken(graphics, x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
            if (at < parts.size()) {
                ItemStack stack = menu.carried(parts.get(at));
                if (parts.get(at) == slot) {
                    graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFFF4E3A1);
                } else if (parts.get(at) == hovered) {
                    graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFFC4CBD4);
                }
                graphics.renderFakeItem(stack, x + 1, y + 1);
                graphics.renderItemDecorations(font, stack, x + 1, y + 1);
                if (Platable.wrong(stack, menu.shop) != null) {
                    graphics.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), x + 1, y + 1, x + 17, y + 17, 0xA08B8B8B);
                }
            }
        }
        int pages = (parts.size() + ACROSS * DOWN - 1) / (ACROSS * DOWN);
        for (int i = 0; i < pages && pages > 1; i++) {
            graphics.fill(leftPos + VIEW_X + 94, topPos + STRIP_Y + 2 + i * 6, leftPos + VIEW_X + 98, topPos + STRIP_Y + 6 + i * 6, i == page ? 0xFF202020 : 0xFF9AA0A8);
        }
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        int from = leftPos + valueX();
        int to = leftPos + WIDTH - LEFT;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            boolean on = row.on.getAsBoolean();
            int y = topPos + TOP + i * ROW;
            graphics.drawString(font, fit(row.label, valueX() - ROWS_X - 3), leftPos + ROWS_X, y + 3, on ? LABEL_COLOR : 0xFF8A8F96, false);
            graphics.fill(from, y, to, y + ROW - 1, on ? 0xFF555555 : 0xFFA0A4AA);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : on ? 0xFFB4B9C0 : 0xFFC0C4CA);
            boolean left = i == hovered && mouseX < from + 10;
            if (on) {
                graphics.drawString(font, "<", from + 3, y + 3, left ? 0xFF000000 : DIM, false);
                graphics.drawString(font, ">", to - 8, y + 3, i == hovered && !left ? 0xFF000000 : DIM, false);
            }
            Component value = fit(row.value.get(), to - from - 22);
            graphics.drawString(font, value, from + (to - from - font.width(value)) / 2, y + 3, on ? 0xFF202020 : 0xFF8A8F96, false);
        }
    }

    /** Writes {@code text} from (x, y) down, no wider than {@code width}; gives back where it ends. */
    protected int write(GuiGraphics graphics, Component text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(text, width)) {
            graphics.drawString(font, line, x, y, color, false);
            y += 9;
        }
        return y;
    }

    /** Writes {@code text} in the middle of the view, over a dark strip: a little smaller, if it's long. (Not once it's done: how it came out goes there.) */
    protected void say(GuiGraphics graphics, Component text, int cx, int y, int color) {
        if (phase == Phase.DONE) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(cx, y, 300.0F);
        int half = font.width(text) / 2 + 5;
        float scale = Math.min(1.0F, (WIDTH / 2.0F - 10.0F) / half);
        graphics.pose().translate(0.0F, 4.0F - 4.0F * scale, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.fill(-half, -3, half, 11, 0xB0101215);
        graphics.drawString(font, text, -font.width(text) / 2, 0, color, false);
        graphics.pose().popPose();
    }

    protected static int mix(float how, int from, int to) {
        return FastColor.ARGB32.lerp(Mth.clamp(how, 0.0F, 1.0F), 0xFF000000 | from, 0xFF000000 | to);
    }

    // ---- what it takes ----

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        List<SizedIngredient> materials = PlatingMenu.materials(menu.shop, wanted());
        for (SizedIngredient material : materials) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        Component each = Component.translatable(materials.isEmpty() ? "gui.reikocars.plating.nothing" : free ? "gui.reikocars.paint_booth.free" : "gui.reikocars.wheels.each");
        graphics.drawString(font, fit(each, leftPos + WIDTH - 8 - x), x + 2, topPos + COST_Y + 5, DIM, false);
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + 8;
        List<SizedIngredient> all = PlatingMenu.materials(menu.shop, wanted());
        for (int i = 0; i < all.size() && y >= 0 && y < 16; i++) {
            int wide = 21 + font.width("x" + all.get(i).count());
            if (mouseX >= x && mouseX < x + wide) {
                return i;
            }
            x += wide;
        }
        return -1;
    }

    // ---- how it came out ----

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        String shop = menu.shop.getSerializedName();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 118;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(Component.translatable("gui.reikocars.plating.verdict." + shop + "." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(Component.translatable("gui.reikocars.plating.then." + shop), half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + BUTTONS_Y - 12 - height;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 320.0F);
        graphics.fill(cx - half - 1, y - 1, cx + half + 1, y + height + 1, color);
        graphics.fill(cx - half, y, cx + half, y + height, 0xF4181B20);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, y + 7, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, head, -font.width(head) / 2, 0, color, false);
        graphics.pose().popPose();
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), cx - font.width(lines.get(i)) / 2, y + 23 + i * 10 + (i >= split ? 3 : 0), i < split ? PALE : MUTED, false);
        }
        graphics.pose().popPose();
    }

    /** What the part will be, or has turned out, if it's done. */
    protected Plating finished() {
        return PlatingMenu.after(menu.shop, working, wanted, phase == Phase.DONE ? menu.result() : 97);
    }
}
