package com.reiko.cars.client.grips;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.grips.Choice;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripForm;
import com.reiko.cars.grips.GripMenu;
import com.reiko.cars.grips.GripPreset;
import com.reiko.cars.grips.GripWork;
import com.reiko.cars.network.GripMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * The Carving Bench's screen. First there's a steering wheel, or a gear lever, to draw up: its outline's pulled about by the dots on it, spokes and coverings are clicked
 * on where they are, and the rest's picked out of lists. Then it's made: see {@link GripWork}, and {@link GripWorkView} for what that looks like.
 */
public final class GripScreen extends ShopScreenBase<GripMenu> {
    static final int WIDTH = 400;
    static final int HEIGHT = 236;
    static final int TOP = 17;
    static final int BUTTONS_Y = HEIGHT - 21;
    private static final int VIEW_X = 8;
    private static final int VIEW_WIDTH = 200;
    private static final int VIEW_HEIGHT = 142;
    private static final int UNDER_Y = TOP + VIEW_HEIGHT + 3;
    private static final int NAME_Y = UNDER_Y + 16;
    private static final int COST_Y = NAME_Y + 17;
    private static final int ROWS_X = 214;
    private static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    private static final int TABS_Y = TOP + 15;
    private static final int ROWS_Y = TABS_Y + 16;
    private static final int ROW = 12;
    private static final int VALUE_X = ROWS_X + 66;
    private static final int FIGURES_Y = BUTTONS_Y - 22;
    /** The colors, laid out to pick from: how many in a row, and how big each is. */
    private static final int COLUMNS = 8;
    private static final int CHIP = 12;
    /** How many changes back can be undone; and how far on the screen from a dot to take hold of the mouse can be. */
    private static final int BACK = 60;
    private static final float NEAR = 6.0F;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;

    /** What there is to pick on each page, for a wheel and for a lever: only what'd make any difference is there. {@code LETTER_0} stands for all three of them. */
    private static final Choice[][] WHEEL_PAGES = {
            {Choice.SIZE, Choice.THICK, Choice.GRIP, Choice.OPEN_TOP, Choice.OPEN_BOTTOM, Choice.DISH, Choice.SPOKES, Choice.SPOKES_WIDE, Choice.SPOKES_STUFF, Choice.SPOKES_COLOR},
            {Choice.STUFF, Choice.STUFF_COLOR, Choice.COVER_A, Choice.COLOR_A, Choice.COVER_B, Choice.COLOR_B, Choice.STITCH, Choice.THREAD, Choice.MARK, Choice.MARK_COLOR},
            {Choice.HUB, Choice.HUB_COLOR, Choice.FACE, Choice.EMBLEM, Choice.LETTER_0, Choice.INK, Choice.PADDLES, Choice.SPINNER, Choice.BUTTONS, Choice.JOB_0, Choice.JOB_1, Choice.JOB_2, Choice.JOB_3}};
    private static final Choice[][] KNOB_PAGES = {
            {Choice.TALL, Choice.ACROSS, Choice.SECTION, Choice.TWIST, Choice.KNOB_STUFF, Choice.KNOB_COLOR, Choice.KNOB_FACE, Choice.KNOB_EMBLEM, Choice.KNOB_LETTER_0, Choice.KNOB_GROUND, Choice.KNOB_INK},
            {Choice.KNOB_COVER_A, Choice.KNOB_COLOR_A, Choice.KNOB_COVER_B, Choice.KNOB_COLOR_B, Choice.KNOB_STITCH, Choice.KNOB_THREAD},
            {Choice.LEVER, Choice.LEAN, Choice.LEVER_STUFF, Choice.COLLAR, Choice.BOOT, Choice.BOOT_COLOR, Choice.BASE, Choice.BASE_STUFF, Choice.BASE_COLOR}};
    private static final String[][] PAGES = {{"shape", "wrap", "middle"}, {"shape", "wrap", "lever"}};
    /** What's more or less of something, and doesn't go round to the start again. */
    private static final java.util.Set<Choice> LONG = java.util.EnumSet.of(Choice.SIZE, Choice.THICK, Choice.OPEN_TOP, Choice.OPEN_BOTTOM, Choice.DISH, Choice.SPOKES_WIDE, Choice.TALL, Choice.TWIST, Choice.LEVER,
            Choice.LEAN);

    /** The last of each that was drawn up, for the next time, and which it was; and whether what's made is signed. */
    private static GripDesign lastWheel;
    private static GripDesign lastKnob;
    private static boolean wasWheel = true;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    private GripDesign design;
    private final Deque<GripDesign> before = new ArrayDeque<>();
    private int page;
    /** The color that's being picked, and where the colors are laid out for it. */
    @Nullable
    private Choice picking;
    private int pickX;
    private int pickY;

    private Phase phase = Phase.DRAWING;
    @Nullable
    private GripWork work;
    private GripDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";

    private final GripView view = new GripView();
    private boolean turning;
    /** The dot on the outline that's being pulled, counting up one side and then the other, or -1; and what it was like before that. */
    private int dragged = -1;
    @Nullable
    private GripDesign untouched;

    /** While it's being made: whether the button or the space bar's down, and where the hand is, both 0 to 1; and where the mouse was when that was last asked. */
    private boolean holding;
    private float aimX = 0.5F;
    private float aimY = 0.5F;
    private double mouseWasX = Double.NaN;
    private double mouseWasY = Double.NaN;
    /** Going round without a mouse: how fast, in turns a step, and how far it's got. */
    private float pace = 0.06F;
    private float around;
    private boolean enough;

    private Button make;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button skip;
    private Button sign;
    private Button undo;
    private Button wheelTab;
    private Button knobTab;
    private final Button[] pages = new Button[3];
    private final List<Button> tools = new ArrayList<>();
    private EditBox name;
    private EditBox letters;

    public GripScreen(GripMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof GripDesign grip ? grip : last(wasWheel);
        making = design;
        seen = menu.times();
        view.of(design.isWheel());
    }

    private static GripDesign last(boolean wheel) {
        GripDesign last = wheel ? lastWheel : lastKnob;
        return last == null ? GripDesign.plain(wheel) : last;
    }

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.grips." + key, with);
    }

    // ---- drawing it up ----

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(GripDesign to) {
        if (to.equals(design)) {
            return;
        }
        before.push(design);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(GripDesign to) {
        boolean other = to.isWheel() != design.isWheel();
        design = to;
        if (other) {
            view.of(to.isWheel());
            picking = null;
        }
        if (make != null) {
            if (!name.getValue().equals(design.name)) {
                name.setValue(design.name);
            }
            if (!letters.getValue().equals(design.letters())) {
                letters.setValue(design.letters());
            }
            refresh();
        }
    }

    private void turnTo(boolean wheel) {
        if (wheel == design.isWheel()) {
            return;
        }
        keep();
        before.clear();
        page = 0;
        set(last(wheel));
    }

    private void keep() {
        if (design.isWheel()) {
            lastWheel = design;
        } else {
            lastKnob = design;
        }
        wasWheel = design.isWheel();
    }

    private void preset(int by) {
        List<GripPreset> all = GripPreset.of(design.isWheel());
        GripPreset now = GripPreset.of(design);
        change(all.get(now == null ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(all.indexOf(now) + by, all.size())).design);
    }

    private void step(Choice choice, int by) {
        int to = design.get(choice) + by;
        change(design.with(choice, LONG.contains(choice) ? Mth.clamp(to, 0, choice.most) : Math.floorMod(to, choice.most + 1)));
    }

    private void letters(String text) {
        GripDesign to = design;
        for (int i = 0; i < 3; i++) {
            char c = i < text.length() ? Character.toUpperCase(text.charAt(i)) : ' ';
            to = to.with(Choice.letter(design.isWheel(), i), c >= 'A' && c <= 'Z' ? c - 'A' + 1 : c >= '0' && c <= '9' ? c - '0' + 27 : 0);
        }
        if (!to.equals(design)) {
            change(to);
        }
    }

    private static boolean isLetter(String text) {
        return text.length() <= 3 && text.chars().allMatch(c -> c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9');
    }

    /** What there is to pick on this page, of what'd make any difference to what's drawn up. */
    private List<Choice> rows() {
        List<Choice> out = new ArrayList<>();
        for (Choice choice : (design.isWheel() ? WHEEL_PAGES : KNOB_PAGES)[page]) {
            if (matters(choice)) {
                out.add(choice);
            }
        }
        return out;
    }

    private boolean matters(Choice choice) {
        return switch (choice) {
            case STUFF_COLOR -> design.stuff(Choice.STUFF).isColored();
            case SPOKES_COLOR -> design.stuff(Choice.SPOKES_STUFF).isColored();
            case KNOB_COLOR -> design.stuff(Choice.KNOB_STUFF).isColored();
            case BASE_COLOR -> design.stuff(Choice.BASE_STUFF).isColored();
            case MARK_COLOR -> design.is(Choice.MARK);
            case THREAD -> design.get(Choice.STITCH) != Choice.NO_STITCH;
            case KNOB_THREAD -> design.get(Choice.KNOB_STITCH) != Choice.NO_STITCH;
            case EMBLEM -> design.get(Choice.FACE) == Choice.STAMPED;
            case LETTER_0 -> design.get(Choice.FACE) == Choice.LETTERED;
            case INK -> design.get(Choice.FACE) != Choice.PLAIN;
            case KNOB_EMBLEM -> design.get(Choice.KNOB_FACE) == Choice.KNOB_STAMPED;
            case KNOB_LETTER_0 -> design.get(Choice.KNOB_FACE) == Choice.KNOB_LETTERED;
            case KNOB_GROUND, KNOB_INK -> design.get(Choice.KNOB_FACE) != Choice.PLAIN;
            case JOB_0, JOB_1 -> design.get(Choice.BUTTONS) > 0;
            case JOB_2, JOB_3 -> design.get(Choice.BUTTONS) > 1;
            case BOOT_COLOR -> design.get(Choice.BOOT) == Choice.GATHERED || design.get(Choice.BOOT) == Choice.BELLOWS;
            default -> true;
        };
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void paste(@Nullable String text) {
        GripDesign shared = GripDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
            return;
        }
        if (shared.isWheel() != design.isWheel()) {
            keep();
            before.clear();
            page = 0;
            set(shared);
        } else {
            change(shared);
        }
        showFeedback(say("pasted"), true);
    }

    // ---- buttons ----

    private Button button(Component text, Runnable does, int x, int y, int wide, int tall) {
        return addRenderableWidget(Button.builder(text, button -> does.run()).bounds(leftPos + x, topPos + y, wide, tall).build());
    }

    private Button tool(Component text, String hint, Runnable does, int x, int wide) {
        Button button = button(text, does, x, UNDER_Y, wide, 14);
        button.setTooltip(Tooltip.create(say(hint)));
        tools.add(button);
        return button;
    }

    @Override
    protected void init() {
        super.init();
        make = button(say("make"), this::start, 8, BUTTONS_Y, 92, 16);
        sign = button(Component.empty(), () -> {
            signed = !signed;
            showSign();
        }, 102, BUTTONS_Y, 74, 16);
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        copy = button(say("copy"), () -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(say("copied"), true);
        }, WIDTH - 126, BUTTONS_Y, 58, 16);
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = button(say("paste"), () -> paste(minecraft.keyboardHandler.getClipboard()), WIDTH - 66, BUTTONS_Y, 58, 16);
        again = button(say("again"), this::start, 8, BUTTONS_Y, 120, 16);
        back = button(say("back"), () -> phase(Phase.DRAWING), WIDTH - 128, BUTTONS_Y, 120, 16);
        leave = button(say("leave"), this::leave, WIDTH - 98, BUTTONS_Y, 90, 16);
        skip = button(say("skip"), () -> enough = true, 8, BUTTONS_Y, 120, 16);
        skip.setTooltip(Tooltip.create(say("skip.hint")));
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 109, 13);
        undo = tool(say("undo"), "undo.hint", this::undo, VIEW_X + 126, 36);
        tool(say("look"), "look.hint", view::next, VIEW_X + 164, 36);
        wheelTab = button(say("wheel"), () -> turnTo(true), ROWS_X, TOP, ROWS_WIDTH / 2, 14);
        knobTab = button(say("knob"), () -> turnTo(false), ROWS_X + ROWS_WIDTH / 2, TOP, ROWS_WIDTH / 2, 14);
        for (int i = 0; i < pages.length; i++) {
            int which = i;
            pages[i] = button(Component.empty(), () -> {
                page = which;
                picking = null;
                refresh();
            }, ROWS_X + i * ROWS_WIDTH / 3, TABS_Y, ROWS_WIDTH / 3, 13);
        }
        name = new EditBox(font, leftPos + VIEW_X + 1, topPos + NAME_Y + 1, VIEW_WIDTH - 2, 13, say("name"));
        name.setMaxLength(GripDesign.LONGEST_NAME);
        name.setHint(say("name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(design.name);
        name.setResponder(text -> {
            if (!GripDesign.tidy(text).equals(design.name)) {
                design = design.named(text); // (a letter at a time isn't worth going back over)
                refresh();
            }
        });
        name.setTooltip(Tooltip.create(say("name.hint")));
        addRenderableWidget(name);
        letters = new EditBox(font, 0, 0, ROWS_X + ROWS_WIDTH - VALUE_X, ROW - 1, say("row.letters"));
        letters.setMaxLength(3);
        letters.setFilter(GripScreen::isLetter);
        letters.setValue(design.letters());
        letters.setResponder(this::letters);
        addRenderableWidget(letters);
        showSign();
        refresh();
    }

    private void showSign() {
        sign.setMessage(say(signed ? "signed" : "unsigned"));
    }

    private void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        refresh();
    }

    private void refresh() {
        boolean drawing = phase == Phase.DRAWING;
        make.visible = sign.visible = copy.visible = paste.visible = name.visible = wheelTab.visible = knobTab.visible = drawing;
        tools.forEach(button -> button.visible = drawing);
        for (int i = 0; i < pages.length; i++) {
            pages[i].visible = drawing;
            pages[i].active = i != page;
            pages[i].setMessage(say("page." + PAGES[design.isWheel() ? 0 : 1][i]));
        }
        wheelTab.active = !design.isWheel();
        knobTab.active = design.isWheel();
        make.active = menu.canMake(design);
        undo.active = !before.isEmpty();
        List<Choice> rows = rows();
        int at = Math.max(rows.indexOf(Choice.LETTER_0), rows.indexOf(Choice.KNOB_LETTER_0));
        letters.visible = drawing && at >= 0;
        letters.setPosition(leftPos + VALUE_X, topPos + ROWS_Y + at * ROW);
        if (!letters.visible && letters.isFocused()) {
            setFocused(null);
        }
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
        skip.visible = phase == Phase.MAKING && work != null && work.isUsed() && !work.isPaused() && !enough && work.stage() != GripWork.Stage.SEW && work.stage() != GripWork.Stage.OVER;
    }

    private static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private static void play(SoundEvent sound, float high, float loud) {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, high, loud));
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        making = design;
        work = new GripWork(making);
        trace.reset();
        told = false;
        enough = false;
        seen = menu.times();
        mouseWasX = Double.NaN;
        aimX = 0.5F;
        aimY = 0.9F;
        picking = null;
        setFocused(null);
        clearFeedback();
        send(GripMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        Vec3 at = Vec3.atCenterOf(menu.pos());
        noise(ModSounds.GRIP_CARVE.get(), at, GripWork.Stage.CARVE, () -> work.isCutting() ? 0.7 : 0.0, () -> work.isChipping() ? 0.72 : 1.0);
        noise(ModSounds.GRIP_RUB.get(), at, GripWork.Stage.OIL, () -> work.isCutting() ? 0.6 : 0.0, () -> 1.0);
        noise(ModSounds.GRIP_WRAP.get(), at, GripWork.Stage.WRAP, () -> Math.min(0.8, work.pull()), () -> 0.8 + 0.35 * work.pull());
        noise(ModSounds.GRIP_WRAP.get(), at, GripWork.Stage.SEW, () -> work.isPulling() ? 0.3 : 0.0, () -> 1.1 + 0.5 * work.thread());
    }

    /** A noise that's there as long as there's still {@code stage} to do, and heard while that's being done. */
    private void noise(SoundEvent sound, Vec3 at, GripWork.Stage stage, java.util.function.DoubleSupplier loud, java.util.function.DoubleSupplier high) {
        if (work.stages().contains(stage)) {
            GripWork of = work;
            int first = work.stages().indexOf(stage);
            // (One that's quiet for long stops by itself: a whisper keeps it going till it's wanted.)
            minecraft.getSoundManager().play(new WheelSound(sound, at, () -> !isGoing() || work != of || work.stagesDone() > first ? -1.0 : work.stage() == stage && !work.isPaused() ? Math.max(0.02, loud.getAsDouble()) : 0.02, high,
                    () -> { }));
        }
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new GripMakingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(GripMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        if (work.stage() == GripWork.Stage.WRAP && holding && Double.isNaN(mouseWasX)) { // (with the space bar, it goes round by itself)
            around += pace;
            aimX = 0.5F + Mth.sin(around * Mth.TWO_PI) * 0.34F / GripWork.ASPECT;
            aimY = 0.5F + Mth.cos(around * Mth.TWO_PI) * 0.34F;
        }
        GripWork.Stage stage = work.stage();
        int sewn = work.sewn();
        int snapped = work.snapped();
        int creases = work.creases();
        int across = GripWork.across(holding, aimX);
        int up = GripWork.up(enough, aimY);
        work.step(across, up);
        trace.write(across);
        trace.write(up);
        if (work.sewn() > sewn) {
            play(ModSounds.GRIP_STITCH.get(), work.snapped() > snapped ? 0.7F : 1.0F + 0.02F * (sewn % 5), 0.6F);
            holding = false;
        }
        if (work.creases() > creases) {
            play(ModSounds.GRIP_CHIP.get(), 1.4F, 0.4F);
        }
        if (work.stage() != stage) {
            enough = false;
            holding = false;
            play(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, 0.4F);
        }
        if (work.isUsed() && !told) {
            told = true;
            send(GripMakingPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(GripMakingPayload.DONE, trace.toByteArray());
        waiting = Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (phase == Phase.MAKING) {
            step();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                phase(Phase.DONE);
                play(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F);
            } else if (Util.getMillis() - waiting > 4000L) {
                phase(Phase.DRAWING);
            }
        } else {
            refresh();
        }
    }

    /** Whatever's under way stays the way it is. */
    @Override
    public void onClose() {
        if (phase == Phase.MAKING && work.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        keep();
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public GripWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up, turns to a page, looks at it from somewhere else, or does what a pair of hands would.

    public void show(GripDesign design, int page) {
        this.page = page;
        picking = null;
        set(design);
        before.clear();
        refresh();
    }

    public GripDesign design() {
        return design;
    }

    public void look(float yaw, float pitch) {
        view.look(yaw, pitch);
    }

    /** Where on the screen the outline's dot numbered {@code dot} is. */
    public float[] dot(int dot) {
        frame();
        Vector3f on = place(dot);
        return new float[] {on.x, on.y};
    }

    /** Where to click for the first row's arrow, and for a spoke straight up from the middle. */
    public double[][] toClick() {
        frame();
        Vector3f spoke = view.onScreen(0.0F, GripForm.radius(design) * 0.6F, -GripForm.dish(design) * 0.6F);
        return new double[][] {{leftPos + ROWS_X + ROWS_WIDTH - 5, topPos + ROWS_Y + ROW / 2.0}, {spoke.x, spoke.y}};
    }

    /** Has the colors laid out for {@code choice}. */
    public void pick(Choice choice) {
        int row = rows().indexOf(choice);
        if (row >= 0) {
            open(choice, row);
        }
    }

    public void hand(boolean down, float x, float y) {
        holding = down;
        aimX = x;
        aimY = y;
    }

    // ---- the mouse and the keys ----

    private boolean over(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    private int rowAt(double mouseX, double mouseY) {
        int i = Mth.floor((mouseY - topPos - ROWS_Y) / ROW);
        return phase != Phase.DRAWING || picking != null || mouseX < leftPos + ROWS_X || mouseX >= leftPos + ROWS_X + ROWS_WIDTH || i < 0 || i >= rows().size() ? -1 : i;
    }

    private boolean overView(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && picking == null && over(mouseX, mouseY, VIEW_X, TOP, VIEW_WIDTH, VIEW_HEIGHT);
    }

    private void frame() {
        view.frame(design, page == 2, leftPos + VIEW_X + 4, topPos + TOP + 4, leftPos + VIEW_X + VIEW_WIDTH - 4, topPos + TOP + VIEW_HEIGHT - 4);
    }

    private int dots() {
        return design.isWheel() ? Choice.OUTS : Choice.ROUNDS;
    }

    /** Where the outline's dot numbered {@code dot} is on the screen. There's one on each side for everywhere it's set. */
    private Vector3f place(int dot) {
        int i = dot % dots();
        float side = dot < dots() ? 1.0F : -1.0F;
        if (design.isWheel()) {
            float turn = i * GripForm.STEP * Mth.DEG_TO_RAD;
            float r = GripForm.radius(design) * GripForm.share(design.get(Choice.out(i)));
            return view.onScreen(side * r * Mth.sin(turn), r * Mth.cos(turn), 0.0F);
        }
        float[] at = side(i, GripForm.round(design.get(Choice.round(i))));
        return view.onScreen(side * at[0], at[1], at[2]);
    }

    /** Where place {@code i} of a knob's side is, if it's {@code out} from the middle there: to the right, up, and towards the driver. */
    private float[] side(int i, float out) {
        float[] top = GripForm.top(design);
        float lean = top[2] * Mth.DEG_TO_RAD;
        float along = GripForm.tall(design) * i / (Choice.ROUNDS - 1);
        if (design.is(Choice.ACROSS)) {
            float up = 0.2F + GripForm.round(design, 0.0F) * 0.8F + out;
            return new float[] {along, top[0] + up * Mth.cos(lean), top[1] + up * Mth.sin(lean)};
        }
        return new float[] {out, top[0] + along * Mth.cos(lean), top[1] + along * Mth.sin(lean)};
    }

    /** Whether the outline can be pulled about just now: on the page for its shape, seen from the front. */
    private boolean hasDots() {
        return page == 0 && view.isFacing();
    }

    private boolean hasDot(int dot) {
        return !design.isWheel() || dot % dots() == 0 && dot < dots() && GripForm.isThere(design, 0.0F) || dot % dots() == dots() - 1 && dot < dots() && GripForm.isThere(design, 180.0F)
                || dot % dots() > 0 && dot % dots() < dots() - 1 && GripForm.isThere(design, dot % dots() * GripForm.STEP);
    }

    private int dotAt(double mouseX, double mouseY) {
        if (dragged >= 0) {
            return dragged;
        }
        if (!overView(mouseX, mouseY) || !hasDots()) {
            return -1;
        }
        frame();
        int out = -1;
        float best = NEAR;
        for (int i = 0; i < dots() * 2; i++) {
            Vector3f on = place(i);
            float far = (float) Math.hypot(on.x - mouseX, on.y - mouseY);
            if (hasDot(i) && far < best) {
                best = far;
                out = i;
            }
        }
        return out;
    }

    private void drag(double mouseX, double mouseY) {
        frame();
        int i = dragged % dots();
        float side = dragged < dots() ? 1.0F : -1.0F;
        if (design.isWheel()) {
            float[] at = view.under(mouseX, mouseY, 0.0F);
            float turn = i * GripForm.STEP * Mth.DEG_TO_RAD;
            float far = side * at[0] * Mth.sin(turn) + at[1] * Mth.cos(turn);
            set(design.with(Choice.out(i), GripForm.out(far / GripForm.radius(design))));
            return;
        }
        float[] now = side(i, 0.0F);
        float[] at = view.under(mouseX, mouseY, now[2]);
        float out = design.is(Choice.ACROSS) ? (at[1] - now[1]) / Mth.cos(GripForm.top(design)[2] * Mth.DEG_TO_RAD) : side * at[0];
        set(design.with(Choice.round(i), GripForm.rounded(out)));
    }

    /** Which spoke's under the mouse, or would be if there were one there; or -1. */
    private int spokeAt(double mouseX, double mouseY) {
        if (!design.isWheel() || !overView(mouseX, mouseY) || !hasDots() || dotAt(mouseX, mouseY) >= 0) {
            return -1;
        }
        frame();
        float[] at = view.under(mouseX, mouseY, -GripForm.dish(design) * 0.6F);
        float far = (float) Math.hypot(at[0], at[1]);
        float round = (float) Math.toDegrees(Math.atan2(Math.abs(at[0]), at[1]));
        return far < GripForm.hub(design) || far > GripForm.radius(design, round) - 0.35F ? -1 : Mth.clamp(Math.round(round / GripForm.SPOKE_STEP), 0, Choice.SPOKE_PLACES - 1);
    }

    /** Which part of the rim, or of the knob, is under the mouse, to be covered in something else; or -1. */
    private int zoneAt(double mouseX, double mouseY) {
        if (page != 1 || !overView(mouseX, mouseY) || !view.isFacing()) {
            return -1;
        }
        frame();
        if (design.isWheel()) {
            float[] at = view.under(mouseX, mouseY, 0.0F);
            float round = (float) Math.toDegrees(Math.atan2(Math.abs(at[0]), at[1]));
            float off = Math.abs((float) Math.hypot(at[0], at[1]) - GripForm.radius(design, round));
            return off > 0.62F || !GripForm.isThere(design, round) ? -1 : GripForm.zone(round);
        }
        float[] foot = side(0, 0.0F);
        float[] at = view.under(mouseX, mouseY, foot[2]);
        float up = design.is(Choice.ACROSS) ? Math.abs(at[0]) / GripForm.tall(design) : (at[1] - foot[1]) / GripForm.tall(design);
        float out = design.is(Choice.ACROSS) ? Math.abs(at[1] - foot[1]) : Math.abs(at[0]);
        return up < 0.0F || up > 1.0F || out > GripForm.round(design, up) + 0.2F ? -1 : GripForm.knobZone(up);
    }

    private void open(Choice choice, int row) {
        picking = choice;
        pickX = ROWS_X + ROWS_WIDTH - COLUMNS * CHIP - 4;
        pickY = Math.min(ROWS_Y + (row + 1) * ROW, BUTTONS_Y - 4 * CHIP - 6);
    }

    private int colorAt(double mouseX, double mouseY) {
        if (picking == null || !over(mouseX, mouseY, pickX, pickY, COLUMNS * CHIP, DashColor.values().length / COLUMNS * CHIP)) {
            return -1;
        }
        return (int) (mouseX - leftPos - pickX) / CHIP + (int) (mouseY - topPos - pickY) / CHIP * COLUMNS;
    }

    private void letGo() {
        if (dragged >= 0) {
            dragged = -1;
            GripDesign now = design;
            if (untouched != null && !untouched.equals(now)) {
                design = untouched;
                change(now);
            }
            untouched = null;
        }
        turning = false;
        holding = false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            holding = true;
            mouseWasX = mouseX;
            mouseWasY = mouseY;
            aim(mouseX, mouseY);
            return true;
        }
        if (picking != null) {
            int color = colorAt(mouseX, mouseY);
            if (color >= 0) {
                change(design.with(picking, color));
                click();
            }
            picking = null;
            return true;
        }
        // (These before the buttons: a screen with slots says it's taken every click there is.)
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            setFocused(null);
            Choice choice = rows().get(row);
            boolean left = mouseX - leftPos < VALUE_X + 10;
            boolean right = mouseX - leftPos >= ROWS_X + ROWS_WIDTH - 10;
            if (choice != Choice.LETTER_0 && choice != Choice.KNOB_LETTER_0) {
                if (choice.isColor() && !(left && mouseX - leftPos >= VALUE_X) && !right && button == 0) {
                    open(choice, row);
                } else {
                    step(choice, button == 1 || left && mouseX - leftPos >= VALUE_X ? -1 : 1);
                }
                click();
            }
            return true;
        }
        if (overView(mouseX, mouseY) && button <= 1) {
            setFocused(null);
            int dot = button == 0 ? dotAt(mouseX, mouseY) : -1;
            int spoke = button == 0 ? spokeAt(mouseX, mouseY) : -1;
            int zone = zoneAt(mouseX, mouseY);
            if (dot >= 0) {
                dragged = dot;
                untouched = design;
            } else if (spoke >= 0 && page == 0) {
                Choice choice = Choice.spoke(spoke);
                change(design.with(choice, design.is(choice) ? 0 : 1));
                click();
            } else if (zone >= 0) {
                step(Choice.zone(design.isWheel(), zone), button == 1 ? -1 : 1);
                click();
            } else {
                turning = true;
            }
            return true;
        }
        if (!super.mouseClicked(mouseX, mouseY, button)) {
            setFocused(null);
            return false;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragged >= 0) {
            drag(mouseX, mouseY);
            return true;
        }
        if (turning) {
            view.turn((float) dragX * -1.1F, (float) dragY * 0.9F);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        letGo();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && scrollY != 0.0) {
            Choice choice = rows().get(row);
            if (choice != Choice.LETTER_0 && choice != Choice.KNOB_LETTER_0) {
                step(choice, scrollY > 0.0 ? 1 : -1);
            }
            return true;
        }
        if (overView(mouseX, mouseY)) {
            view.zoom(scrollY > 0.0 ? 1.12F : 1.0F / 1.12F);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.MAKING) {
            float by = work.stage() == GripWork.Stage.CARVE ? 0.02F : 0.035F;
            boolean round = work.stage() == GripWork.Stage.WRAP;
            switch (key) {
                case GLFW.GLFW_KEY_SPACE -> {
                    if (round) {
                        mouseWasX = Double.NaN;
                    }
                    holding = true;
                    return true;
                }
                case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN -> {
                    float way = key == GLFW.GLFW_KEY_UP ? 1.0F : -1.0F;
                    pace = round ? Mth.clamp(pace + 0.008F * way, 0.01F, 0.13F) : pace;
                    aimY = round ? aimY : Mth.clamp(aimY + by * way, 0.0F, 1.0F);
                    return true;
                }
                case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                    aimX = round ? aimX : Mth.clamp(aimX + (key == GLFW.GLFW_KEY_RIGHT ? 0.02F : -0.02F), 0.0F, 1.0F);
                    return true;
                }
                default -> {
                }
            }
            return super.keyPressed(key, scan, modifiers);
        }
        if (phase == Phase.DRAWING && (name.isFocused() || letters.isFocused()) && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                setFocused(null);
                return true;
            }
            return (name.isFocused() ? name : letters).keyPressed(key, scan, modifiers) || key != GLFW.GLFW_KEY_TAB || super.keyPressed(key, scan, modifiers); // (and "e" doesn't shut it)
        }
        if (phase == Phase.DRAWING && key == GLFW.GLFW_KEY_Z && hasControlDown() && undo.active) {
            undo();
            return true;
        }
        if (phase == Phase.DRAWING && key == GLFW.GLFW_KEY_ESCAPE && picking != null) {
            picking = null;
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

    /** The hand's where the mouse is. (Whoever'd rather use the arrow keys can: it only goes there when the mouse moves.) */
    private void aim(double mouseX, double mouseY) {
        float[] at = GripWorkView.aim(work, making, mouseX, mouseY, leftPos + 8, topPos + TOP, leftPos + WIDTH - 8, topPos + BUTTONS_Y - 5);
        aimX = Mth.clamp(at[0], 0.0F, 1.0F);
        aimY = Mth.clamp(at[1], 0.0F, 1.0F);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (phase == Phase.MAKING && work != null && !work.isOver()) {
            if (!Double.isNaN(mouseWasX) && (Math.abs(mouseX - mouseWasX) >= 1.0 || Math.abs(mouseY - mouseWasY) >= 1.0)) {
                aim(mouseX, mouseY);
                mouseWasX = mouseX;
                mouseWasY = mouseY;
            } else if (Double.isNaN(mouseWasX) && !holding) {
                mouseWasX = mouseX;
                mouseWasY = mouseY;
            }
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        if (picking != null) {
            drawColors(graphics, mouseX, mouseY);
            return;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            Choice choice = rows().get(row);
            graphics.renderTooltip(font, font.split(mouseX - leftPos < VALUE_X || LONG.contains(choice) || choice.isColor() ? say("row." + label(choice) + ".hint") : about(choice), 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || dragged >= 0 || turning) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        int zone = zoneAt(mouseX, mouseY);
        int spoke = spokeAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design.materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (dotAt(mouseX, mouseY) >= 0) {
            graphics.renderTooltip(font, say(design.isWheel() ? "dot.wheel" : "dot.knob"), mouseX, mouseY);
        } else if (spoke >= 0) {
            graphics.renderTooltip(font, say(design.is(Choice.spoke(spoke)) ? "spoke.off" : "spoke.on"), mouseX, mouseY);
        } else if (zone >= 0) {
            graphics.renderComponentTooltip(font, List.of(covered(design.zone(zone)), say("zone.hint").copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }

    /** What's over a part that's covered like that. */
    private Component covered(int which) {
        return which == Choice.BARE ? say("zone.bare", design.stuff().displayName()) : say("zone.covered", design.covering(which).displayName(), design.coverColor(which).displayName());
    }

    private Component about(Choice choice) {
        int value = design.get(choice);
        String key = choice.isStuff() ? "stuff." + design.stuff(choice).sort.name().toLowerCase(Locale.ROOT) + ".hint"
                : choice.isCovering() ? "covering." + com.reiko.cars.grips.Covering.values()[value].name().toLowerCase(Locale.ROOT) + ".hint" : null;
        return key == null ? say("row." + label(choice) + ".hint") : Component.translatable("grips.reikocars." + key);
    }

    /** What a row's called, by the end of its key: a knob's are called the same as a wheel's, where they're alike. */
    private static String label(Choice choice) {
        String key = choice.key();
        return switch (choice) {
            case LETTER_0, KNOB_LETTER_0 -> "letters";
            case JOB_0, JOB_1, JOB_2, JOB_3 -> "job";
            case COVER_A, KNOB_COVER_A -> "cover_a";
            case COVER_B, KNOB_COVER_B -> "cover_b";
            case COLOR_A, COLOR_B, KNOB_COLOR_A, KNOB_COLOR_B, STUFF_COLOR, SPOKES_COLOR, KNOB_COLOR, BOOT_COLOR, BASE_COLOR, MARK_COLOR -> "color";
            case SPOKES_STUFF, BASE_STUFF, LEVER_STUFF -> key;
            default -> key.startsWith("knob_") ? key.substring(5) : key;
        };
    }

    static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        if (phase == Phase.DRAWING) {
            drawView(graphics, mouseX, mouseY);
            drawRows(graphics, mouseX, mouseY);
            drawFigures(graphics);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + TOP;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 5;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF332E2A, 0xFF171412);
        graphics.enableScissor(x0, y0, x1, y1);
        if (phase == Phase.MAKING) {
            GripWorkView.draw(graphics, font, work, making, holding, aimX, aimY, x0, y0, x1, y1);
        }
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        Component named = fit((phase == Phase.DRAWING ? design : making).displayName(), WIDTH - 24 - font.width(title));
        graphics.drawString(font, named, WIDTH - 8 - font.width(named), titleLabelY, DIM, false);
    }

    // ---- drawing it up ----

    private void drawView(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF8B939C, 0xFF454B53);
        frame();
        int dot = dotAt(mouseX, mouseY);
        int spoke = page == 0 ? spokeAt(mouseX, mouseY) : -1;
        int zone = zoneAt(mouseX, mouseY);
        graphics.enableScissor(x0, y0, x1, y1);
        view.draw(graphics, design);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 290.0F);
        graphics.drawManaged(() -> {
            if (hasDots()) {
                if (design.isWheel()) {
                    drawSpokes(graphics, spoke);
                }
                for (int i = 0; i < dots() * 2; i++) {
                    if (hasDot(i)) {
                        Vector3f on = place(i);
                        boolean held = dot >= 0 && i % dots() == dot % dots();
                        Ink.disc(graphics, on.x, on.y, held ? 4.6F : 3.4F, 0xFF15181C);
                        Ink.disc(graphics, on.x, on.y, held ? 3.6F : 2.4F, held ? AMBER : 0xFFF4F6F8);
                    }
                }
            }
            if (page == 1 && view.isFacing()) {
                drawZones(graphics, zone);
            }
        });
        String hint = page == 0 && hasDots() ? design.isWheel() ? "view.wheel" : "view.knob" : page == 1 && view.isFacing() ? "view.wrap" : null;
        if (hint != null && zone < 0 && spoke < 0 && dot < 0) {
            graphics.drawString(font, fit(say(hint), VIEW_WIDTH - 8), x0 + 4, y1 - 10, 0xFFDDE2E8, true);
        }
        graphics.pose().popPose();
        graphics.disableScissor();
        GripPreset preset = GripPreset.of(design);
        Component named = fit(preset == null ? say("own") : preset.displayName(), 92);
        graphics.drawString(font, named, x0 + 14 + (94 - font.width(named)) / 2, topPos + UNDER_Y + 3, LABEL_COLOR, false);
    }

    /** A ring wherever there could be a spoke, and a dot in it where there is one. */
    private void drawSpokes(GuiGraphics graphics, int hovered) {
        for (int i = 0; i < Choice.SPOKE_PLACES; i++) {
            for (int side = -1; side <= 1; side += 2) {
                if (side < 0 && (i == 0 || i == Choice.SPOKE_PLACES - 1)) {
                    continue;
                }
                float turn = i * GripForm.SPOKE_STEP;
                if (!GripForm.isThere(design, turn)) {
                    continue;
                }
                float far = Mth.lerp(0.55F, GripForm.hub(design), GripForm.radius(design, turn));
                Vector3f on = view.onScreen(side * far * Mth.sin(turn * Mth.DEG_TO_RAD), far * Mth.cos(turn * Mth.DEG_TO_RAD), -GripForm.dish(design) * 0.6F);
                boolean lit = i == hovered;
                Ink.arc(graphics, on.x, on.y, 2.2F, lit ? 4.0F : 3.4F, 0.0F, 1.0F, lit ? AMBER : 0xB0FFFFFF);
                if (design.hasSpoke(i)) {
                    Ink.disc(graphics, on.x, on.y, 1.4F, lit ? AMBER : 0xFFFFFFFF);
                }
            }
        }
    }

    /** The part that's under the mouse, lit up, on both sides. */
    private void drawZones(GuiGraphics graphics, int hovered) {
        if (hovered < 0) {
            return;
        }
        int glow = 0x70FFE27A;
        if (design.isWheel()) {
            float from = Math.max(GripForm.zoneStart(hovered), GripForm.openTop(design));
            float to = Math.min(GripForm.zoneEnd(hovered), 180.0F - GripForm.openBottom(design));
            int steps = Math.max(2, Math.round((to - from) / 4.0F));
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < steps; i++) {
                    float a = Mth.lerp((float) i / steps, from, to);
                    float b = Mth.lerp((i + 1.0F) / steps, from, to);
                    Vector3f p = rim(side, a, -0.42F);
                    Vector3f q = rim(side, a, 0.42F);
                    Vector3f r = rim(side, b, 0.42F);
                    Vector3f s = rim(side, b, -0.42F);
                    Ink.patch(graphics, p.x, p.y, q.x, q.y, r.x, r.y, s.x, s.y, glow);
                }
            }
            return;
        }
        float each = 1.0F / Choice.KNOB_ZONES;
        float[] foot = side(0, 0.0F);
        float tall = GripForm.tall(design);
        float cos = Mth.cos(GripForm.top(design)[2] * Mth.DEG_TO_RAD);
        for (int i = 0; i < 6; i++) {
            float a = (hovered + i / 6.0F) * each;
            float b = (hovered + (i + 1) / 6.0F) * each;
            float ra = GripForm.round(design, a) + 0.05F;
            float rb = GripForm.round(design, b) + 0.05F;
            for (int side = design.is(Choice.ACROSS) ? -1 : 1; side <= 1; side += 2) {
                boolean across = design.is(Choice.ACROSS);
                Vector3f p = across ? view.onScreen(side * a * tall, foot[1] - ra, foot[2]) : view.onScreen(-ra, foot[1] + a * tall * cos, foot[2]);
                Vector3f q = across ? view.onScreen(side * a * tall, foot[1] + ra, foot[2]) : view.onScreen(ra, foot[1] + a * tall * cos, foot[2]);
                Vector3f r = across ? view.onScreen(side * b * tall, foot[1] + rb, foot[2]) : view.onScreen(rb, foot[1] + b * tall * cos, foot[2]);
                Vector3f s = across ? view.onScreen(side * b * tall, foot[1] - rb, foot[2]) : view.onScreen(-rb, foot[1] + b * tall * cos, foot[2]);
                Ink.patch(graphics, p.x, p.y, q.x, q.y, r.x, r.y, s.x, s.y, glow);
            }
        }
    }

    private Vector3f rim(int side, float degrees, float out) {
        float r = GripForm.radius(design, degrees) + out;
        return view.onScreen(side * r * Mth.sin(degrees * Mth.DEG_TO_RAD), r * Mth.cos(degrees * Mth.DEG_TO_RAD), 0.0F);
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        List<Choice> rows = rows();
        int from = leftPos + VALUE_X;
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            Choice choice = rows.get(i);
            int y = topPos + ROWS_Y + i * ROW;
            Component label = choice.ordinal() >= Choice.JOB_0.ordinal() && choice.ordinal() <= Choice.JOB_3.ordinal() ? say("row.job." + (choice.ordinal() - Choice.JOB_0.ordinal()) + (design.get(Choice.BUTTONS) == 1 ? ".alone" : ""))
                    : say("row." + label(choice));
            graphics.drawString(font, fit(label, VALUE_X - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            if (choice == Choice.LETTER_0 || choice == Choice.KNOB_LETTER_0) {
                continue;
            }
            int value = design.get(choice);
            graphics.fill(from, y, to, y + ROW - 1, picking == choice ? 0xFFFFFFFF : 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX < from + 10;
            boolean right = i == hovered && (mouseX >= to - 10 || !choice.isColor() && !left);
            graphics.drawString(font, "<", from + 3, y + 1, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 1, right ? 0xFF000000 : DIM, false);
            int swatch = choice.isColor() ? DashColor.values()[value].rgb : choice.isStuff() && !design.stuff(choice).isColored() ? design.stuff(choice).rgb : -1;
            int start = from + 10;
            if (swatch != -1) {
                graphics.fill(start + 1, y + 2, start + 10, y + ROW - 3, 0xFF33373D);
                graphics.fill(start + 2, y + 3, start + 9, y + ROW - 4, 0xFF000000 | swatch);
                start += 11;
            }
            Component says = fit(choice.says(value), to - 10 - start);
            graphics.drawString(font, says, start + (to - 10 - start - font.width(says)) / 2, y + 1, 0xFF202020, false);
        }
    }

    private void drawColors(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + pickX;
        int y = topPos + pickY;
        int rows = DashColor.values().length / COLUMNS;
        int hovered = colorAt(mouseX, mouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 350.0F);
        graphics.fill(x - 3, y - 3, x + COLUMNS * CHIP + 3, y + rows * CHIP + 3, 0xFF15181C);
        graphics.fill(x - 2, y - 2, x + COLUMNS * CHIP + 2, y + rows * CHIP + 2, 0xFF8D949E);
        for (DashColor color : DashColor.values()) {
            int cx = x + color.ordinal() % COLUMNS * CHIP;
            int cy = y + color.ordinal() / COLUMNS * CHIP;
            boolean now = design.get(picking) == color.ordinal();
            graphics.fill(cx, cy, cx + CHIP, cy + CHIP, color.ordinal() == hovered ? 0xFFFFFFFF : now ? AMBER : 0xFF5B6470);
            graphics.fill(cx + 1, cy + 1, cx + CHIP - 1, cy + CHIP - 1, 0xFF000000 | color.rgb);
        }
        graphics.pose().popPose();
        if (hovered >= 0) {
            graphics.renderTooltip(font, DashColor.values()[hovered].displayName(), mouseX, mouseY);
        }
    }

    /** What it'd do in a car; or why it can't be made like that. */
    private void drawFigures(GuiGraphics graphics) {
        int x = leftPos + ROWS_X;
        int y = topPos + FIGURES_Y;
        if (!design.isSound()) {
            drawLine(graphics, say("unsound"), x, y, BAD);
            drawFeedback(graphics, ROWS_X + leftPos, y + 10, ROWS_WIDTH, 1);
            return;
        }
        if (design.isWheel()) {
            drawLine(graphics, say("figures.wheel", percent(design.turn()), percent(design.heavyTurn())), x, y, LABEL_COLOR);
        } else {
            drawLine(graphics, say("figures.knob", design.knobGrams(), Math.round(design.carries() * 100.0F)), x, y, LABEL_COLOR);
        }
        drawFeedback(graphics, ROWS_X + leftPos, y + 10, ROWS_WIDTH, 1);
    }

    private void drawLine(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, fit(text, ROWS_WIDTH), x, y, color, false);
    }

    private static String percent(float share) {
        return String.format(Locale.ROOT, "%+.1f%%", share * 100.0F);
    }

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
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
            graphics.drawString(font, fit(Component.translatable("gui.reikocars.paint_booth.free"), leftPos + ROWS_X - 4 - x), x + 2, topPos + COST_Y + 5, DIM, false);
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

    // ---- how it came out ----

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 124;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say(making.isWheel() ? "then.wheel" : "then.knob"), half * 2 - 20));
        int height = 92 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + TOP + (BUTTONS_Y - 22 - height) / 2;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.fill(cx - half - 1, y - 1, cx + half + 1, y + height + 1, color);
        graphics.fill(cx - half, y, cx + half, y + height, 0xFF20242A);
        graphics.pose().pushPose();
        graphics.pose().translate(cx - 32.0F, y + 2.0F, 20.0F);
        graphics.pose().scale(4.0F, 4.0F, 1.0F);
        graphics.renderFakeItem(CustomPartItem.fresh(GripLook.part(making)), 0, 0);
        graphics.pose().popPose();
        graphics.pose().translate(0.0F, 0.0F, 320.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, y + 68, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, head, -font.width(head) / 2, 0, color, false);
        graphics.pose().popPose();
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), cx - font.width(lines.get(i)) / 2, y + 84 + i * 10 + (i >= split ? 3 : 0), i < split ? PALE : 0xFF98A1AD, false);
        }
        graphics.pose().popPose();
    }
}
