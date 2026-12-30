package com.reiko.cars.client.glass;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.glass.GlassDesign;
import com.reiko.cars.glass.GlassMenu;
import com.reiko.cars.glass.GlassShop;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.network.GlassMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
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
 * What the Lamp Bench's screen and the Glass Bench's have in common. On the left there's a board to draw on, with a few tabs over it; on the right
 * what there is to pick. Then it's made by hand (see {@link Tracing}), and at the end there's how it came out.
 */
public abstract class GlassScreen<D extends GlassDesign> extends ShopScreenBase<GlassMenu> {
    protected static final int WIDTH = 372;
    protected static final int HEIGHT = 230;
    protected static final int BUTTONS_Y = HEIGHT - 25;
    protected static final int COST_Y = HEIGHT - 45;
    protected static final int ROW = 12;
    protected static final int BOARD_X = 8;
    protected static final int BOARD_Y = 34;
    protected static final int BOARD_WIDTH = 180;
    protected static final int BOARD_HEIGHT = 112;
    protected static final int TOOLS_Y = BOARD_Y + BOARD_HEIGHT + 4;
    protected static final int CHIPS_Y = TOOLS_Y + 17;
    protected static final int ROWS_X = BOARD_X + BOARD_WIDTH + 8;
    protected static final int ROWS_Y = 19;
    protected static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    protected static final int DIM = 0xFF5B6470;
    protected static final int BAD = 0xFFB3261E;
    protected static final int PALE = 0xFFE8EBEF;
    protected static final int MUTED_ON_DARK = 0xFF98A1AD;
    protected static final int GREEN = 0xFF7BD88F;
    protected static final int AMBER = 0xFFFFC83D;
    protected static final int RED = 0xFFFF7A6B;
    private static final int UNDO = 60;

    /** What's going on. */
    protected enum Phase {
        DRAWING, MAKING,
        /** It's done, but the server hasn't said how it came out yet. */
        WAITING, DONE
    }

    /** Something to pick: what it's called, what it is now, and going on to the next of them or back; {@code chip} is a color to show with it. */
    protected record Row(Component label, Supplier<Component> value, IntConsumer step, Component hint, @Nullable IntSupplier chip) {
    }

    protected D design;
    protected Phase phase = Phase.DRAWING;
    protected int tab;
    protected Tracing tracing;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private static boolean signed = true;
    protected final Deque<D> undo = new ArrayDeque<>();

    /** Whether the button or the space bar's held down, and where the mouse is, while it's being made. */
    protected boolean holding;
    protected double pointerX;
    protected double pointerY;
    protected int ticks;
    /** When the last one was done, by {@link #ticks}. */
    protected int finished;

    /** The corner that's hold of on the shape's board, or -1. */
    protected int corner = -1;

    private final List<Button> tabs = new ArrayList<>();
    private final List<List<Button>> tools = new ArrayList<>();
    private Button one;
    private Button sign;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;

    protected GlassScreen(GlassMenu menu, Inventory inventory, Component title, D design) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        this.design = design;
        this.seen = menu.times();
    }

    /** The screen for whichever {@code menu} is of. */
    public static GlassScreen<?> of(GlassMenu menu, Inventory inventory, Component title) {
        return menu.shop == GlassShop.LAMPS ? new LampScreen(menu, inventory, title) : new PaneScreen(menu, inventory, title);
    }

    // ---- what each of them does its own way ----

    /** The names of its tabs, by the last bit of their keys. */
    protected abstract String[] tabNames();

    /** What there is to pick on the tab that's open. */
    protected abstract List<Row> rows();

    /** {@code design}, if it's one for this. */
    @Nullable
    protected abstract D mine(@Nullable GlassDesign design);

    protected abstract D withOutline(Outline outline);

    /** Puts the tools under the board for tab {@code tab} on, with {@link #tool}. */
    protected abstract void addTools(int tab);

    /** The glass itself, as it'd look, in a rectangle that's as wide for its height as it is; and whatever's to be drawn on there. */
    protected abstract void drawGlass(GuiGraphics graphics, float x, float y, float width, float height, float partialTick);

    protected abstract void drawBoard(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);

    /** How it'd look when it's done, in the room that's left under the rows. */
    protected abstract void drawPreview(GuiGraphics graphics, float cx, float cy, float width, float height, float partialTick);

    /** A press, or a drag, on the board at ({@code u}, {@code v}), 0 to 1 over the glass and a bit past that. */
    protected abstract boolean press(float u, float v, int button, boolean first);

    protected void released() {
    }

    /** Whether there's something written in a box, so keys are for that. */
    protected boolean isWriting() {
        return false;
    }

    // ---- where things are ----

    /** Where the glass goes on the board: x, y, width, height. */
    protected float[] room() {
        float aspect = design.aspect();
        float margin = tab == 0 ? 20.0F : 8.0F; // (corners have to be got hold of)
        float wide = Math.min(BOARD_WIDTH - margin, (BOARD_HEIGHT - margin) * aspect);
        float tall = wide / aspect;
        return new float[] {leftPos + BOARD_X + (BOARD_WIDTH - wide) / 2.0F, topPos + BOARD_Y + (BOARD_HEIGHT - tall) / 2.0F, wide, tall};
    }

    protected boolean overBoard(double mouseX, double mouseY) {
        double x = mouseX - leftPos - BOARD_X;
        double y = mouseY - topPos - BOARD_Y;
        return phase == Phase.DRAWING && x >= 0 && x < BOARD_WIDTH && y >= 0 && y < BOARD_HEIGHT;
    }

    /** Where to trace, while it's being made. */
    private float[] bench() {
        float size = Math.min((WIDTH - 60) / Math.min(1.0F, design.aspect()), (BUTTONS_Y - 60) / Math.min(1.0F, 1.0F / design.aspect()));
        return new float[] {leftPos + WIDTH / 2.0F, topPos + 16 + (BUTTONS_Y - 34) / 2.0F, size};
    }

    // ---- buttons ----

    @Override
    protected void init() {
        super.init();
        tabs.clear();
        tools.clear();
        String[] names = tabNames();
        int wide = BOARD_WIDTH / names.length;
        for (int i = 0; i < names.length; i++) {
            int which = i;
            Button button = addRenderableWidget(Button.builder(say("tab." + names[i]), pressed -> {
                tab = which;
                corner = -1;
                refresh();
            }).bounds(leftPos + BOARD_X + i * wide, topPos + BOARD_Y - 16, wide - 1, 14).build());
            button.setTooltip(Tooltip.create(say("tab." + names[i] + ".hint")));
            tabs.add(button);
            tools.add(new ArrayList<>());
        }
        for (int i = 0; i < names.length; i++) {
            addTools(i);
        }
        one = addRenderableWidget(Button.builder(say("one." + menu.shop.getSerializedName()), button -> start()).bounds(leftPos + 8, topPos + BUTTONS_Y, 100, 18).build());
        sign = addRenderableWidget(Button.builder(Component.empty(), button -> {
            signed = !signed;
            refresh();
        }).bounds(leftPos + 111, topPos + BUTTONS_Y, 94, 18).build());
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        copy = addRenderableWidget(Button.builder(say("copy"), button -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(say("copied"), true);
        }).bounds(leftPos + WIDTH - 146, topPos + BUTTONS_Y, 67, 18).build());
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = addRenderableWidget(Button.builder(say("paste"), button -> paste(minecraft.keyboardHandler.getClipboard())).bounds(leftPos + WIDTH - 75, topPos + BUTTONS_Y, 67, 18).build());
        again = addRenderableWidget(Button.builder(say("again"), button -> start()).bounds(leftPos + 8, topPos + BUTTONS_Y, 120, 18).build());
        back = addRenderableWidget(Button.builder(say("back"), button -> phase(Phase.DRAWING)).bounds(leftPos + WIDTH - 128, topPos + BUTTONS_Y, 120, 18).build());
        leave = addRenderableWidget(Button.builder(say("leave"), button -> leave()).bounds(leftPos + WIDTH - 98, topPos + BUTTONS_Y, 90, 18).build());
        refresh();
    }

    protected static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.glass." + key, with);
    }

    /** One under the board on tab {@code on}: {@code x} in from the left of it. */
    protected Button tool(int on, String what, int x, int wide, Runnable does) {
        Button button = addRenderableWidget(Button.builder(say("tool." + what), pressed -> does.run()).bounds(leftPos + BOARD_X + x, topPos + TOOLS_Y, wide, 14).build());
        button.setTooltip(Tooltip.create(say("tool." + what + ".hint")));
        tools.get(on).add(button);
        return button;
    }

    protected void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        refresh();
    }

    protected void refresh() {
        if (leave == null) {
            return;
        }
        boolean drawing = phase == Phase.DRAWING;
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).visible = drawing;
            tabs.get(i).active = i != tab;
            for (Button tool : tools.get(i)) {
                tool.visible = drawing && i == tab;
            }
        }
        one.visible = sign.visible = copy.visible = paste.visible = drawing;
        one.active = menu.canMake(design);
        sign.setMessage(say(signed ? "signed" : "unsigned"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && !tracing.isUsed();
    }

    private void paste(String text) {
        D mine = mine(menu.shop.shared(text == null ? "" : text));
        if (mine == null) {
            boolean other = GlassShop.values()[1 - menu.shop.ordinal()].shared(text == null ? "" : text) != null;
            showFeedback(say(other ? "other_code" : "no_code"), false);
        } else {
            change(mine);
            showFeedback(say("pasted"), true);
        }
    }

    protected static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    /** Takes up {@code to} in place of what there is, which can be had back. */
    protected void change(D to) {
        if (!to.code().equals(design.code())) {
            remember();
            design = to;
        }
        refresh();
    }

    /** Keeps what there is now, for whoever thinks better of what they do next. */
    protected void remember() {
        undo.push(design);
        while (undo.size() > UNDO) {
            undo.removeLast();
        }
    }

    protected void undo() {
        if (!undo.isEmpty()) {
            design = undo.pop();
            corner = -1;
            refresh();
        }
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        tracing = Tracing.of(design);
        trace.reset();
        told = false;
        seen = menu.times();
        clearFeedback();
        PacketDistributor.sendToServer(GlassMakingPayload.start(design, signed));
        phase(Phase.MAKING);
        minecraft.getSoundManager().play(new BenchSound(menu.shop == GlassShop.LAMPS ? ModSounds.LAMP_SEAL.get() : ModSounds.GLASS_WHEEL.get(), Vec3.atCenterOf(menu.pos()),
                () -> !isGoing() ? -1.0 : holding ? 0.7 : menu.shop == GlassShop.LAMPS ? 0.0 : 0.2, () -> holding ? 1.0 : 1.12));
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    private void leave() {
        PacketDistributor.sendToServer(GlassMakingPayload.of(GlassMakingPayload.STOP));
        phase(Phase.DRAWING);
    }

    /** Puts the hand somewhere, for pictures of it being done: as if the mouse were there, held down. */
    public void hand(float x, float y, boolean holding) {
        float[] bench = bench();
        pointerX = bench[0] + x * bench[2];
        pointerY = bench[1] + y * bench[2];
        this.holding = holding;
    }

    public Tracing tracing() {
        return tracing;
    }

    public void show(int tab) {
        this.tab = tab;
        refresh();
    }

    public D design() {
        return design;
    }

    private void make() {
        float[] bench = bench();
        int input = holding ? Tracing.pack((float) (pointerX - bench[0]) / bench[2], (float) (pointerY - bench[1]) / bench[2]) : Tracing.NOTHING;
        tracing.step(input);
        trace.write(input >> 8);
        trace.write(input);
        if (tracing.isUsed() && !told) {
            told = true;
            PacketDistributor.sendToServer(GlassMakingPayload.of(GlassMakingPayload.USED));
            refresh();
        }
        if (tracing.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = tracing.verdict();
        PacketDistributor.sendToServer(new GlassMakingPayload(GlassMakingPayload.DONE, "", signed, trace.toByteArray()));
        waiting = net.minecraft.Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ticks++;
        if (telling != 0L && !isTelling()) {
            telling = 0L;
            clearFeedback();
        }
        if (phase == Phase.MAKING) {
            make();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                finished = ticks;
                phase(Phase.DONE);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F));
            } else if (net.minecraft.Util.getMillis() - waiting > 4000L) {
                phase(Phase.DRAWING);
            }
        } else {
            refresh();
        }
    }

    /** What's been started on is finished, as it is. */
    @Override
    public void onClose() {
        if (phase == Phase.MAKING && tracing.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    // ---- the mouse and the keys ----

    protected Row row(String key, Supplier<Component> value, IntConsumer step) {
        return new Row(say("row." + key), value, step, say("row." + key + ".hint"), null);
    }

    protected Row row(String key, Supplier<Component> value, IntConsumer step, IntSupplier chip) {
        return new Row(say("row." + key), value, step, say("row." + key + ".hint"), chip);
    }

    /** How much there is of something, from nothing up. */
    protected static Component much(int now, int most) {
        return now == 0 ? say("none") : say("of", now, most);
    }

    /** Pieces of a flat shape, each of up to however many corners, 0 to 1 across and down, over the rectangle {@code room}. */
    protected static void piece(GuiGraphics graphics, float[][] piece, float[] room, int color) {
        int end = piece.length - 1;
        for (int k = 1; k < end; k += 2) {
            float[] b = piece[k];
            float[] c = piece[k + 1];
            float[] d = piece[Math.min(k + 2, end)];
            Ink.patch(graphics, room[0] + piece[0][0] * room[2], room[1] + piece[0][1] * room[3], room[0] + b[0] * room[2], room[1] + b[1] * room[3], room[0] + c[0] * room[2],
                    room[1] + c[1] * room[3], room[0] + d[0] * room[2], room[1] + d[1] * room[3], color);
        }
    }

    protected static Component yes(boolean is) {
        return Component.translatable(is ? "gui.yes" : "gui.no");
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    protected static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    /** The next, or the one before, of the ready-made shapes: the first of them, if it's nobody's but whoever drew it. */
    protected void shape(int by) {
        Outline.Preset[] all = Outline.Preset.values();
        Outline.Preset now = Outline.Preset.of(design.outline());
        change(withOutline(all[now == null ? by > 0 ? 0 : all.length - 1 : Math.floorMod(now.ordinal() + by, all.length)].outline));
        corner = -1;
    }

    protected Component shapeName() {
        Outline.Preset now = Outline.Preset.of(design.outline());
        return now == null ? Component.translatable("glass.reikocars.outline.own") : now.displayName();
    }

    protected Row shapeRow() {
        return row("outline", this::shapeName, this::shape);
    }

    protected Row cornersRow() {
        return row("round", () -> much(design.outline().round, Outline.ROUNDEST), by -> change(withOutline(design.outline().withRound(Mth.clamp(design.outline().round + by, 0, Outline.ROUNDEST)))));
    }

    /** The tools for a shape's board, on tab 0. */
    protected void shapeTools() {
        tool(0, "less", 0, 40, () -> {
            if (corner >= 0) {
                change(withOutline(design.outline().without(corner)));
                corner = -1;
            } else {
                showFeedback(say("pick_corner"), false);
            }
        });
        tool(0, "flip", 42, 34, () -> change(withOutline(design.outline().mirrored())));
        tool(0, "over", 78, 34, () -> change(withOutline(design.outline().flipped())));
        tool(0, "fill", 114, 30, () -> change(withOutline(design.outline().filling())));
        tool(0, "undo", 146, 34, this::undo);
    }

    /** The mouse at the shape's board: hold of a corner, or put another in where the line's nearest. */
    protected boolean pressShape(float u, float v, int button, boolean first) {
        Outline outline = design.outline();
        float[] room = room();
        int px = Math.round(u * (Outline.SIDE - 1));
        int py = Math.round(v * (Outline.SIDE - 1));
        if (first) {
            corner = -1;
            double least = 6.0;
            for (int i = 0; i < outline.points(); i++) {
                double away = Math.hypot((outline.x(i) / (Outline.SIDE - 1.0F) - u) * room[2], (outline.y(i) / (Outline.SIDE - 1.0F) - v) * room[3]);
                if (away < least) {
                    least = away;
                    corner = i;
                }
            }
            remember();
            if (button == 1) {
                if (corner >= 0) {
                    design = withOutline(outline.without(corner));
                    corner = -1;
                }
                return true;
            }
            if (corner < 0) {
                int side = side(u, v, room);
                if (side < 0 || outline.points() >= Outline.MOST) {
                    undo.pop();
                    if (side >= 0) {
                        showFeedback(say("most_corners", Outline.MOST), false);
                    }
                    return true;
                }
                design = withOutline(outline.with(side, px, py));
                corner = design.outline().points() > outline.points() ? side + 1 : -1;
            }
            return true;
        }
        if (corner >= 0 && corner < outline.points() && button == 0) {
            design = withOutline(outline.moved(corner, px, py));
            refresh();
        }
        return true;
    }

    /** Which side of the shape is nearest, if one's near: the one after that point. */
    private int side(float u, float v, float[] room) {
        Outline outline = design.outline();
        int best = -1;
        double least = 9.0;
        for (int i = 0; i < outline.points(); i++) {
            int j = (i + 1) % outline.points();
            double ax = outline.x(i) / (Outline.SIDE - 1.0) * room[2];
            double ay = outline.y(i) / (Outline.SIDE - 1.0) * room[3];
            double bx = outline.x(j) / (Outline.SIDE - 1.0) * room[2] - ax;
            double by = outline.y(j) / (Outline.SIDE - 1.0) * room[3] - ay;
            double x = u * room[2] - ax;
            double y = v * room[3] - ay;
            double t = Math.clamp((x * bx + y * by) / Math.max(1.0E-6, bx * bx + by * by), 0.0, 1.0);
            double away = Math.hypot(x - t * bx, y - t * by);
            if (away < least) {
                least = away;
                best = i;
            }
        }
        return best;
    }

    /** Till when there's something being said where the hint goes. */
    private long telling;

    @Override
    public void showFeedback(Component text, boolean good) {
        super.showFeedback(text, good);
        telling = net.minecraft.Util.getMillis() + 5000L;
    }

    private boolean isTelling() {
        return net.minecraft.Util.getMillis() < telling;
    }

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - ROWS_X;
        int i = Mth.floor((mouseY - topPos - ROWS_Y) / ROW);
        return phase != Phase.DRAWING || x < 0 || x >= ROWS_WIDTH || i < 0 || i >= rows().size() ? -1 : i;
    }

    /** Where what a row's set to starts: its arrow back's there. */
    private static final int VALUE_X = ROWS_X + Math.round(ROWS_WIDTH * 0.42F);

    private boolean pressBoard(double mouseX, double mouseY, int button, boolean first) {
        float[] room = room();
        return press((float) (mouseX - room[0]) / room[2], (float) (mouseY - room[1]) / room[3], button, first);
    }

    private boolean drawing;

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        pointerX = mouseX;
        pointerY = mouseY;
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            holding = true;
            return true;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            boolean left = mouseX - leftPos >= VALUE_X && mouseX - leftPos < VALUE_X + 10;
            rows().get(row).step.accept(button == 1 || left ? -1 : 1);
            click();
            refresh();
            return true;
        }
        if (overBoard(mouseX, mouseY) && button <= 1 && pressBoard(mouseX, mouseY, button, true)) {
            drawing = true;
            refresh();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        pointerX = mouseX;
        pointerY = mouseY;
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        pointerX = mouseX;
        pointerY = mouseY;
        if (drawing) {
            // (All the way from where it was: a quick hand mustn't leave gaps.)
            int steps = Math.clamp((int) Math.ceil(Math.hypot(dragX, dragY) / 2.0), 1, 40);
            for (int i = tab == 0 ? steps - 1 : 0; i < steps; i++) {
                double back = 1.0 - (i + 1.0) / steps;
                pressBoard(mouseX - dragX * back, mouseY - dragY * back, button, false);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            holding = false;
        }
        if (drawing) {
            drawing = false;
            released();
            refresh();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && scrollY != 0.0) {
            rows().get(row).step.accept(scrollY > 0.0 ? 1 : -1);
            refresh();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.MAKING && key == GLFW.GLFW_KEY_SPACE) {
            holding = true;
            return true;
        }
        if (phase == Phase.DRAWING && !isWriting()) {
            if (key == GLFW.GLFW_KEY_Z && hasControlDown()) {
                undo();
                return true;
            }
            if (tab == 0 && corner >= 0 && (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE)) {
                change(withOutline(design.outline().without(corner)));
                corner = -1;
                return true;
            }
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
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && mouseX - leftPos < VALUE_X) {
            graphics.renderTooltip(font, font.split(rows().get(row).hint, 180), mouseX, mouseY);
        } else if (phase == Phase.DRAWING) {
            int material = materialAt(mouseX, mouseY);
            if (material >= 0) {
                SizedIngredient wants = design.materials().get(material);
                graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(),
                        Component.translatable("gui.reikocars.wheels.carried", menu.carried(wants), wants.count()).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            } else {
                hover(graphics, mouseX, mouseY);
            }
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
        if (phase == Phase.DRAWING) {
            int x = leftPos + BOARD_X;
            int y = topPos + BOARD_Y;
            sunken(graphics, x, y, x + BOARD_WIDTH, y + BOARD_HEIGHT, 0xFF1A1D22);
            graphics.enableScissor(x, y, x + BOARD_WIDTH, y + BOARD_HEIGHT);
            drawBoard(graphics, mouseX, mouseY, partialTick);
            graphics.disableScissor();
            drawRows(graphics, mouseX, mouseY);
            drawMaterials(graphics);
            int top = topPos + ROWS_Y + rows().size() * ROW + 3;
            int bottom = topPos + COST_Y - 3;
            if (bottom - top >= 20) {
                int left = leftPos + ROWS_X;
                sunken(graphics, left, top, left + ROWS_WIDTH, bottom, 0xFF22262D);
                graphics.fillGradient(left, top, left + ROWS_WIDTH, bottom, 0xFF3A4049, 0xFF1C1F24);
                graphics.enableScissor(left, top, left + ROWS_WIDTH, bottom);
                drawPreview(graphics, left + ROWS_WIDTH / 2.0F, (top + bottom) / 2.0F, ROWS_WIDTH, bottom - top, partialTick);
                graphics.disableScissor();
            }
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + 18;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        drawMaking(graphics, partialTick, x0, x1, y1);
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    /** The shape's line, and the corners there are to take hold of. */
    protected void drawCorners(GuiGraphics graphics, int mouseX, int mouseY) {
        float[] room = room();
        Outline outline = design.outline();
        line(graphics, outline.line(), room, outline.isValid() ? 0xFFFFFFFF : RED, 1.0F);
        for (int i = 0; i < outline.points(); i++) {
            int x = Math.round(room[0] + outline.x(i) / (Outline.SIDE - 1.0F) * room[2]);
            int y = Math.round(room[1] + outline.y(i) / (Outline.SIDE - 1.0F) * room[3]);
            boolean on = i == corner || corner < 0 && Math.hypot(mouseX - x, mouseY - y) < 6.0;
            graphics.fill(x - 3, y - 3, x + 3, y + 3, 0xFF101214);
            graphics.fill(x - 2, y - 2, x + 2, y + 2, on ? AMBER : 0xFFE8EBEF);
        }
        if (!outline.isValid()) {
            caption(graphics, say("bad_shape"), leftPos + BOARD_X, leftPos + BOARD_X + BOARD_WIDTH, topPos + BOARD_Y + BOARD_HEIGHT, RED);
        }
    }

    protected static void line(GuiGraphics graphics, float[][] line, float[] room, int color, float wide) {
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            Ink.line(graphics, room[0] + a[0] * room[2], room[1] + a[1] * room[3], room[0] + b[0] * room[2], room[1] + b[1] * room[3], wide, color);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        Component name = fit(Component.literal(design.displayName().getString()), WIDTH - 24 - font.width(title));
        graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        if (phase == Phase.DRAWING) {
            if (tab == 0) {
                List<FormattedCharSequence> lines = font.split(say("shape.hint"), BOARD_WIDTH);
                for (int i = 0; i < Math.min(2, lines.size()) && !isTelling(); i++) {
                    graphics.drawString(font, lines.get(i), BOARD_X, CHIPS_Y - 1 + i * 9, DIM, false);
                }
            }
            drawFeedback(graphics, BOARD_X, CHIPS_Y + 1, LABEL_COLOR);
        }
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        int from = leftPos + VALUE_X;
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        List<Row> rows = rows();
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = topPos + ROWS_Y + i * ROW;
            graphics.drawString(font, fit(row.label, VALUE_X - ROWS_X - 4), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX < from + 10;
            graphics.drawString(font, "<", from + 3, y + 2, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 2, i == hovered && !left ? 0xFF000000 : DIM, false);
            Component value = fit(row.value.get(), to - from - 22 - (row.chip == null ? 0 : 12));
            int x = from + (to - from - font.width(value)) / 2;
            if (row.chip != null) {
                x -= 6;
                graphics.fill(x - 1, y + 2, x + 8, y + ROW - 3, 0xFF202020);
                graphics.fill(x, y + 3, x + 7, y + ROW - 4, 0xFF000000 | row.chip.getAsInt());
                x += 11;
            }
            graphics.drawString(font, value, x, y + 2, 0xFF202020, false);
        }
    }

    /** Little squares under the board to pick from: {@code size} across, and which the mouse is on, or -1. */
    protected int chipAt(double mouseX, double mouseY, int size, int count) {
        double x = mouseX - leftPos - BOARD_X;
        double y = mouseY - topPos - CHIPS_Y;
        int i = Mth.floor(x / size);
        return phase == Phase.DRAWING && x >= 0 && y >= 0 && y < 12 && i < count ? i : -1;
    }

    protected void chip(GuiGraphics graphics, int i, int size, int color, boolean on) {
        int x = leftPos + BOARD_X + i * size;
        int y = topPos + CHIPS_Y;
        graphics.fill(x, y, x + size - 1, y + 12, on ? 0xFFFFFFFF : 0xFF373737);
        if (on) {
            graphics.fill(x + 1, y + 1, x + size - 2, y + 11, 0xFF101214);
        }
        graphics.fill(x + (on ? 2 : 1), y + (on ? 2 : 1), x + size - (on ? 3 : 2), y + (on ? 10 : 11), 0xFF000000 | color);
    }

    // ---- what it takes ----

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : design.materials()) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        if (free) {
            Component each = Component.translatable("gui.reikocars.paint_booth.free");
            graphics.drawString(font, fit(each, leftPos + WIDTH - 8 - x), x + 2, topPos + COST_Y + 5, DIM, false);
        }
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + 8;
        List<SizedIngredient> all = design.materials();
        for (int i = 0; i < all.size() && y >= 0 && y < 16; i++) {
            int wide = 21 + font.width("x" + all.get(i).count());
            if (mouseX >= x && mouseX < x + wide) {
                return i;
            }
            x += wide;
        }
        return -1;
    }

    // ---- the work ----

    private void drawMaking(GuiGraphics graphics, float partialTick, int x0, int x1, int y1) {
        float[] bench = bench();
        float wide = Math.min(1.0F, design.aspect()) * bench[2];
        float tall = Math.min(1.0F, 1.0F / design.aspect()) * bench[2];
        drawGlass(graphics, bench[0] - wide / 2.0F, bench[1] - tall / 2.0F, wide, tall, partialTick);
        boolean lamps = menu.shop == GlassShop.LAMPS;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 250.0F); // (in front of the glass)
        drawTrace(graphics, partialTick, bench, lamps);
        graphics.pose().popPose();
        if (phase == Phase.MAKING) {
            String now = !tracing.isUsed() ? "start" : !holding ? "hold" : tracing.done() > 0 && tracing.mark(tracing.done() - 1) < 0.35F ? "off" : "good";
            caption(graphics, say("say." + menu.shop.getSerializedName() + "." + now), x0, x1, y1, now.equals("good") || now.equals("start") ? PALE : AMBER);
            int done = Math.round((x1 - x0) * (float) tracing.done() / tracing.takes());
            graphics.fill(x0, y1 - 2, x0 + done, y1, GREEN);
        }
    }

    private void drawTrace(GuiGraphics graphics, float partialTick, float[] bench, boolean lamps) {
        float[][] line = tracing.line();
        for (int i = 0; i + 1 < line.length; i++) {
            Ink.line(graphics, bench[0] + line[i][0] * bench[2], bench[1] + line[i][1] * bench[2], bench[0] + line[i + 1][0] * bench[2], bench[1] + line[i + 1][1] * bench[2], 2.0F, 0x80FFFFFF);
        }
        // What's been done: sealant, or a ground edge, as good as each bit of it is.
        float[] was = null;
        for (int i = 0; i < tracing.done(); i++) {
            float[] at = tracing.at(i / (tracing.takes() - 1.0F));
            float mark = tracing.mark(i);
            if (was != null && mark >= 0.0F) {
                int color = mark > 0.75F ? GREEN : mark > 0.35F ? AMBER : RED;
                Ink.line(graphics, bench[0] + was[0] * bench[2], bench[1] + was[1] * bench[2], bench[0] + at[0] * bench[2], bench[1] + at[1] * bench[2], lamps ? 4.0F : 3.0F, color);
            }
            was = at;
        }
        if (phase != Phase.MAKING) {
            return;
        }
        float[] to = tracing.target(partialTick);
        float tx = bench[0] + to[0] * bench[2];
        float ty = bench[1] + to[1] * bench[2];
        float pulse = tracing.isUsed() ? 0.0F : 2.0F * (0.5F + 0.5F * Mth.sin((ticks + partialTick) * 0.3F));
        Ink.arc(graphics, tx, ty, 6.0F + pulse, 7.5F + pulse, 0.0F, 1.0F, 0xFFFFFFFF);
        Ink.disc(graphics, tx, ty, 2.0F, 0xFFFFFFFF);
        float px = (float) pointerX;
        float py = (float) pointerY;
        if (lamps) {
            Ink.line(graphics, px, py, px + 13.0F, py + 17.0F, 5.0F, 0xFF3A6FD0);
            Ink.line(graphics, px, py, px + 5.0F, py + 6.5F, 2.5F, 0xFFE0E4EA);
            Ink.disc(graphics, px, py, holding ? 2.4F : 1.4F, 0xFF202226);
        } else {
            float turn = (ticks + partialTick) * (holding ? 0.13F : 0.06F);
            Ink.disc(graphics, px, py, 9.0F, 0xA04A8FC0);
            Ink.arc(graphics, px, py, 6.0F, 9.0F, 0.0F, 1.0F, 0xD0708898);
            for (int i = 0; i < 6; i++) {
                Ink.arc(graphics, px, py, 6.0F, 9.0F, turn + i / 6.0F, turn + i / 6.0F + 0.06F, 0xE0C8D8E4);
            }
            if (holding) {
                for (int i = 0; i < 5; i++) {
                    float way = (float) Math.random() * Mth.TWO_PI;
                    float far = 9.0F + (float) Math.random() * 9.0F;
                    int x = Math.round(px + Mth.sin(way) * far);
                    int y = Math.round(py - Mth.cos(way) * far);
                    graphics.fill(x, y, x + 1, y + 1, 0xFFD0ECFF);
                }
            }
        }
    }

    /** A line or two of help along the bottom of the view. */
    protected void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 5;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(x0, top, x1, y1 - 2, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 2 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        String shop = menu.shop.getSerializedName();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 118;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + shop + "." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say("then." + shop), half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + BUTTONS_Y - 11 - height;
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
            graphics.drawString(font, lines.get(i), cx - font.width(lines.get(i)) / 2, y + 23 + i * 10 + (i >= split ? 3 : 0), i < split ? PALE : MUTED_ON_DARK, false);
        }
        graphics.pose().popPose();
    }
}
