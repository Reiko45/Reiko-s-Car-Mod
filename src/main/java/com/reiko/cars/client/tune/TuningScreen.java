package com.reiko.cars.client.tune;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.TunePayload;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.tune.Harness;
import com.reiko.cars.tune.Table;
import com.reiko.cars.tune.Tuning;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A Tuning Laptop, plugged into a car's engine computer: a page for its wires, for each of its maps, for its limits, its gears, what it's
 * written down, and the files on the laptop. What's changed on it only gets to the car when it's written there. (Wires are pulled out and
 * pushed in there and then.)
 */
public final class TuningScreen extends Screen {
    static final int WIDTH = 344;
    static final int HEIGHT = 222;
    /** Where a page is drawn, and how big it is. */
    static final int PAGE_X = 10;
    static final int PAGE_Y = 40;
    static final int PAGE_WIDTH = WIDTH - 2 * PAGE_X;
    static final int PAGE_HEIGHT = 154;

    static final int GLASS = 0xFF10151C;
    static final int PANEL = 0xFF1A212B;
    static final int LINE = 0xFF2C3644;
    static final int INK = 0xFFE6EBF1;
    static final int MUTED = 0xFF8D9AAA;
    static final int BLUE = 0xFF3987E5;
    static final int ORANGE = 0xFFE07A2F;
    static final int GREEN = 0xFF55C878;
    static final int AMBER = 0xFFFFC247;
    static final int RED = 0xFFFF5A4A;

    /** A page of it. Where it's told of is from its own corner. */
    abstract static class Page {
        TuningScreen screen;

        /** Its buttons, wherever it wants them: {@code x} and {@code y} are its corner. */
        void init(int x, int y) {
        }

        abstract void draw(GuiGraphics graphics, int x, int y, double mouseX, double mouseY, float partialTick);

        boolean click(double x, double y) {
            return false;
        }

        void drag(double x, double y) {
        }

        void release(double x, double y) {
        }

        boolean scroll(double x, double y, int by) {
            return false;
        }

        boolean key(int key, boolean shift) {
            return false;
        }

        void tick() {
        }

        /** What's said about what the mouse is on, or nothing. */
        List<Component> tip(double x, double y) {
            return List.of();
        }
    }

    private enum Tab {
        WIRES, FUEL, SPARK, LIMITS, GEARS, LOG, FILES;

        Component text() {
            return Component.translatable("tune.reikocars.tab." + name().toLowerCase(Locale.ROOT));
        }
    }

    final CustomCar car;
    private Tab tab;
    private final Page[] pages;
    /** What's on the laptop, which may not be what's in the car. */
    private EngineTune edit;
    /** What's in the car, when that was last looked at. */
    private EngineTune inCar;
    private final Deque<EngineTune> undo = new ArrayDeque<>();
    private int left;
    private int top;
    private Key write;
    private Key undoKey;
    @Nullable
    private Component status;
    private int statusUntil;
    int age;
    /** The engine as it would be with {@link #edit} in its computer, and which edit that's for. */
    @Nullable
    private EnginePower would;
    @Nullable
    private EngineTune wouldFor;
    @Nullable
    private Build wouldIn;

    public TuningScreen(CustomCar car) {
        super(Component.translatable("item.reikocars.tuning_laptop"));
        this.car = car;
        this.inCar = computer().tune();
        this.edit = inCar;
        this.pages = new Page[] {new WirePage(), new MapPage(false), new MapPage(true), new LimitsPage(), new GearsPage(), new LogPage(), new FilesPage()};
        for (Page page : pages) {
            page.screen = this;
        }
        this.tab = Harness.missing(inCar, computer().part(), engine().part()).isEmpty() ? inCar.engine().isEmpty() ? Tab.FUEL : Tab.SPARK : Tab.WIRES;
    }

    public static void open(CustomCar car) {
        Minecraft.getInstance().setScreen(new TuningScreen(car));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---- what it's plugged into ----

    Fitted computer() {
        return car.build().get(PartSlot.ENGINE_COMPUTER);
    }

    Fitted engine() {
        return car.build().get(PartSlot.ENGINE);
    }

    CustomPart part() {
        return computer().part();
    }

    EngineTune edit() {
        return edit;
    }

    EngineTune inCar() {
        return inCar;
    }

    boolean isChanged() {
        return !edit.asFile().equals(inCar.asFile());
    }

    /** Does something to what's on the laptop. */
    void change(EngineTune to) {
        EngineTune within = computer().tune().written(to, part()).withHeard(edit.heard());
        if (!within.asFile().equals(edit.asFile())) {
            undo.push(edit);
            while (undo.size() > 50) {
                undo.removeLast();
            }
            edit = within;
        }
    }

    /** The engine as it is, with what's on the laptop in its computer. */
    EnginePower would() {
        if (would == null || wouldFor != edit || wouldIn != car.build()) {
            wouldFor = edit;
            wouldIn = car.build();
            would = new EnginePower(engine(), car.build().with(PartSlot.ENGINE_COMPUTER, computer().withTune(edit.withWires(inCar.wires()))));
        }
        return would;
    }

    void send(int action, int index, int value, String name) {
        PacketDistributor.sendToServer(new TunePayload(car.getId(), action, index, value, name, edit));
    }

    void say(Component what) {
        status = what;
        statusUntil = age + 60;
    }

    // ---- the engine, as it is now ----

    boolean isRunning() {
        return car.isEngineRunning();
    }

    double liveRpm() {
        return car.revs().rpm();
    }

    /** The row of the maps it's on: nearly nothing for rolling along, and as far down as there's boost with the pedal flat. */
    double liveLoad() {
        double pedal = car.revs().pedal();
        double most = Math.max(Table.FULL, car.stats().engine.loadAt(liveRpm()));
        return pedal < 0.5 ? pedal * 2.0 : 1.0 + (pedal - 0.5) * 2.0 * (most - 1.0);
    }

    // ---- its keys ----

    /** A flat button. */
    static final class Key extends AbstractWidget {
        private final Runnable press;
        private final BooleanSupplier lit;

        Key(int x, int y, int width, Component label, BooleanSupplier lit, Runnable press) {
            super(x, y, width, 14, label);
            this.press = press;
            this.lit = lit;
        }

        @Override
        public void onClick(double x, double y) {
            press.run();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean on = lit.getAsBoolean();
            graphics.fill(getX(), getY(), getX() + width, getY() + height, !active ? 0xFF1D242E : on ? 0xFF2B5C96 : isHoveredOrFocused() ? 0xFF3A4657 : 0xFF2A3443);
            graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, on ? BLUE : LINE);
            var font = Minecraft.getInstance().font;
            graphics.drawString(font, getMessage(), getX() + (width - font.width(getMessage()) + 1) / 2, getY() + 3, active ? INK : 0xFF5D6877, false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    <T extends AbstractWidget> T put(T widget) {
        return addRenderableWidget(widget);
    }

    EditBox box(EditBox box) {
        return addRenderableWidget(box);
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        int wide = (WIDTH - 16) / Tab.values().length;
        for (Tab each : Tab.values()) {
            put(new Key(left + 8 + each.ordinal() * wide, top + 22, wide - 2, each.text(), () -> tab == each, () -> {
                tab = each;
                rebuildWidgets();
            }));
        }
        int y = top + HEIGHT - 22;
        put(new Key(left + 10, y, 62, Component.translatable("tune.reikocars.base"), () -> false, () -> {
            change(EngineTune.base(edit, engine().part()));
            say(Component.translatable("tune.reikocars.base.done"));
        })).setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("tune.reikocars.base.about")));
        undoKey = put(new Key(left + 75, y, 40, Component.translatable("tune.reikocars.undo"), () -> false, this::undo));
        write = put(new Key(left + WIDTH - 112, y, 102, Component.translatable("tune.reikocars.write"), () -> isChanged(), () -> {
            send(TunePayload.WRITE, 0, 0, "");
            say(Component.translatable("tune.reikocars.write.done"));
        }));
        page().init(left + PAGE_X, top + PAGE_Y);
        keep();
    }

    private void undo() {
        if (!undo.isEmpty()) {
            edit = undo.pop();
        }
    }

    private Page page() {
        return pages[tab.ordinal()];
    }

    /** Its buttons, for what there is to do. */
    private void keep() {
        write.active = isChanged();
        undoKey.active = !undo.isEmpty();
    }

    @Override
    public void tick() {
        age++;
        if (minecraft.player == null || !Tuning.isPluggedIn(minecraft.player, car)) {
            onClose();
            return;
        }
        EngineTune now = computer().tune();
        if (!now.equals(inCar)) {
            boolean changed = isChanged();
            inCar = now;
            if (!changed) { // (somebody else's written to it, or it's heard something)
                edit = now;
            } else {
                edit = edit.withHeard(now.heard());
            }
        }
        page().tick();
        keep();
    }

    /** Puts its buttons where they go again: there's more of something, or less. */
    void again() {
        rebuildWidgets();
    }

    // ---- drawing ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // (Neither blurred nor dark: somebody may be driving.)
        graphics.fill(left + 2, top, left + WIDTH - 2, top + HEIGHT, 0xFF08090B);
        graphics.fill(left, top + 2, left + WIDTH, top + HEIGHT - 2, 0xFF08090B);
        graphics.fill(left + 1, top + 2, left + WIDTH - 1, top + HEIGHT - 2, 0xFF2A2D33);
        graphics.fill(left + 2, top + 1, left + WIDTH - 2, top + HEIGHT - 1, 0xFF2A2D33);
        graphics.fill(left + 5, top + 5, left + WIDTH - 5, top + HEIGHT - 5, GLASS);
        graphics.fill(left + WIDTH / 2 - 1, top + 2, left + WIDTH / 2 + 1, top + 4, 0xFF0A0B0D); // its camera
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!car.build().has(PartSlot.ENGINE_COMPUTER) || !car.build().has(PartSlot.ENGINE)) {
            return; // (until it's shut, next tick)
        }
        graphics.drawString(font, font.plainSubstrByWidth(car.getDisplayName().getString(), 150), left + 10, top + 9, INK, false);
        Component name = Component.translatable("tune.reikocars.on", part().displayName(), com.reiko.cars.custom.Engines.familyName(com.reiko.cars.custom.Engines.family(engine().part())));
        graphics.drawString(font, name, left + WIDTH - 10 - font.width(name), top + 9, MUTED, false);
        int x = left + PAGE_X;
        int y = top + PAGE_Y;
        page().draw(graphics, x, y, mouseX - x, mouseY - y, partialTick);
        Component line = status != null && age < statusUntil ? status : isChanged() ? Component.translatable("tune.reikocars.unwritten") : null;
        if (line != null) {
            graphics.drawString(font, font.plainSubstrByWidth(line.getString(), 112), left + 120, top + HEIGHT - 19, status == line ? GREEN : AMBER, false);
        }
        List<Component> tip = page().tip(mouseX - x, mouseY - y);
        if (!tip.isEmpty()) {
            graphics.renderTooltip(font, tip.stream().flatMap(each -> font.split(each, 190).stream()).toList(), mouseX, mouseY);
        }
    }

    /** {@code text} on as many lines as it takes; where the next would go. */
    int wrap(GuiGraphics graphics, Component text, int x, int y, int wide, int color) {
        for (FormattedCharSequence line : font.split(text, wide)) {
            graphics.drawString(font, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    static List<Component> about(Component name, Component... lines) {
        List<Component> out = new ArrayList<>(List.of(name));
        for (Component line : lines) {
            out.add(line.copy().withStyle(ChatFormatting.GRAY));
        }
        return out;
    }

    net.minecraft.client.gui.Font font() {
        return font;
    }

    // ---- what's done to it ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        setFocused(null);
        return button == 0 && page().click(mouseX - left - PAGE_X, mouseY - top - PAGE_Y);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            page().drag(mouseX - left - PAGE_X, mouseY - top - PAGE_Y);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            page().release(mouseX - left - PAGE_X, mouseY - top - PAGE_Y);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
        return page().scroll(mouseX - left - PAGE_X, mouseY - top - PAGE_Y, (int) Math.signum(byY)) || super.mouseScrolled(mouseX, mouseY, byX, byY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!(getFocused() instanceof EditBox)) {
            if (hasControlDown() && key == GLFW.GLFW_KEY_Z) {
                undo();
                return true;
            }
            if (page().key(key, hasShiftDown())) {
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
