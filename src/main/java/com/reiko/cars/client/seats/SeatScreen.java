package com.reiko.cars.client.seats;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.network.SeatMakingPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.seats.Pick;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatForm;
import com.reiko.cars.seats.SeatMenu;
import com.reiko.cars.seats.SeatPreset;
import com.reiko.cars.seats.SeatWork;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleSupplier;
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
 * The Seat Bench's screen. First there's a seat to draw up: its shape's pulled about by the dots on it, and the rest's picked out of lists. Then it's made: see
 * {@link SeatWork}, and {@link SeatWorkView} for what that looks like.
 */
public final class SeatScreen extends ShopScreenBase<SeatMenu> {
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
    private static final int ROWS_Y = TOP + 17;
    private static final int ROW = 12;
    private static final int VALUE_X = ROWS_X + 70;
    private static final int FIGURES_Y = BUTTONS_Y - 33;
    /** The colors, laid out to pick from: how many in a row, and how big each is; and under those, one to mix. */
    private static final int COLUMNS = 8;
    private static final int CHIP = 12;
    private static final int COLOR_ROWS = DashColor.values().length / COLUMNS;
    private static final int MIX_HEIGHT = 34;
    private static final int MIX_WIDTH = COLUMNS * CHIP - 13;
    private static final int PICKER_HEIGHT = COLOR_ROWS * CHIP + 3 + MIX_HEIGHT;
    /** How many changes back can be undone; how far on the screen from a dot to take hold of the mouse can be; how far one has to be able to go there for it to be there at all (less if there's no row
     * for the same thing); and how far the mouse goes from the least to the most of it, at least. */
    private static final int BACK = 60;
    private static final float NEAR = 6.0F;
    private static final float ROOM = 9.0F;
    private static final float LITTLE_ROOM = 5.0F;
    private static final float PULL = 26.0F;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int AMBER = 0xFFFFC83D;

    /** What there is to pick on each page: only what'd make any difference is there. {@code LETTER_0} stands for all four of them. */
    private static final Pick[][] PAGES = {
            {Pick.KIND, Pick.TALL, Pick.RAKE, Pick.THICK, Pick.SIDE_WIDE, Pick.LUMBAR, Pick.LONG, Pick.FRONT, Pick.HEAD, Pick.HEAD_TALL, Pick.HEAD_WIDE, Pick.ARMS},
            {Pick.TUBE, Pick.TUBE_COLOR, Pick.BRACE, Pick.BACK, Pick.BASE, Pick.FOAM},
            {Pick.FABRIC, Pick.STITCH, Pick.MAIN, Pick.INSERT, Pick.THREAD, Pick.PIPING, Pick.PIPING_COLOR},
            {Pick.SLOTS, Pick.HARNESS, Pick.HARNESS_COLOR, Pick.BADGE, Pick.BADGE_AT, Pick.EMBLEM, Pick.LETTER_0, Pick.BADGE_COLOR}};
    private static final String[] PAGE_NAMES = {"shape", "frame", "cover", "extras"};
    static final int SHAPE = 0;
    static final int FRAME = 1;
    static final int COVER = 2;

    /** What was drawn up last, for the next time; and whether what's made is signed. */
    private static SeatDesign last = SeatDesign.PLAIN;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** What the mouse has hold of. */
    private enum Hold {
        NOTHING, VIEW, DOT, MIX, HUE
    }

    private SeatDesign design;
    private final Deque<SeatDesign> before = new ArrayDeque<>();
    private int page;
    /** How much of it's off, to see what's inside: nothing, the cover, or the foam too. */
    private int layer;
    /** The color that's being picked, where the colors are laid out for it, and what's being mixed. */
    @Nullable
    private Pick picking;
    private int pickX;
    private int pickY;
    private float hue;
    private float saturation;
    private float brightness;

    private Phase phase = Phase.DRAWING;
    @Nullable
    private SeatWork work;
    private SeatDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";

    private final SeatView view = new SeatView();
    private Hold hold = Hold.NOTHING;
    /** The dot that's being pulled; and what it was all like before that. */
    @Nullable
    private Pick dragged;
    @Nullable
    private SeatDesign untouched;
    private double grabX;
    private double grabY;

    /** While it's being made: whether the button or the space bar's down, and where the hand is, both 0 to 1; and where the mouse was when that was last asked. */
    private boolean holding;
    private float aimX = 0.5F;
    private float aimY = 0.5F;
    private double mouseWasX = Double.NaN;
    private double mouseWasY = Double.NaN;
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
    private Button layers;
    private Button roll;
    private final Button[] pages = new Button[PAGES.length];
    private final List<Button> tools = new ArrayList<>();
    private EditBox name;
    private EditBox letters;

    public SeatScreen(SeatMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof SeatDesign seats ? seats : last;
        making = design;
        seen = menu.times();
    }

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.seats." + key, with);
    }

    // ---- drawing it up ----

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(SeatDesign to) {
        if (to.equals(design)) {
            return;
        }
        before.push(design);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(SeatDesign to) {
        design = to;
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

    private void preset(int by) {
        List<SeatPreset> all = SeatPreset.ALL;
        SeatPreset now = SeatPreset.of(design);
        change(all.get(now == null ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(all.indexOf(now) + by, all.size())).design);
    }

    private void step(Pick pick, int by) {
        if (pick.isColor()) { // (to the next of the colors there are to pick from)
            DashColor[] all = DashColor.values();
            int now = -1;
            for (DashColor color : all) {
                now = color.rgb == design.get(pick) ? color.ordinal() : now;
            }
            change(design.with(pick, all[now < 0 ? by > 0 ? 0 : all.length - 1 : Math.floorMod(now + by, all.length)].rgb));
            return;
        }
        int to = design.get(pick) + by;
        change(design.with(pick, pick.isAmount() ? Mth.clamp(to, 0, pick.most) : Math.floorMod(to, pick.most + 1)));
        if (pick == Pick.BACK) { // (that's seen from behind, with everything on it)
            layer = 0;
            refresh();
        }
    }

    private static boolean isLetter(String text) {
        return text.length() <= Pick.LETTERS && text.chars().allMatch(c -> c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9');
    }

    /** What there is to pick on this page, of what'd make any difference to what's drawn up. */
    private List<Pick> rows() {
        List<Pick> out = new ArrayList<>();
        for (Pick pick : PAGES[page]) {
            if (matters(pick)) {
                out.add(pick);
            }
        }
        return out;
    }

    private boolean matters(Pick pick) {
        return switch (pick) {
            case HEAD_TALL, HEAD_WIDE -> SeatForm.handle(design, pick) != null;
            case TUBE_COLOR -> design.tube().isPainted();
            case PIPING_COLOR -> design.is(Pick.PIPING);
            case HARNESS_COLOR -> design.is(Pick.HARNESS);
            case BADGE_AT, BADGE_COLOR -> design.is(Pick.BADGE);
            case EMBLEM -> design.get(Pick.BADGE) == Pick.STAMPED;
            case LETTER_0 -> design.get(Pick.BADGE) == Pick.LETTERED;
            default -> true;
        };
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void paste(@Nullable String text) {
        SeatDesign shared = SeatDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
            return;
        }
        change(shared);
        showFeedback(say("pasted"), true);
    }

    /** Covers it in what's on a roll they're carrying: the next one, if it is already and there are more. */
    private void fromRoll() {
        List<Upholstery> rolls = menu.rolls();
        if (!rolls.isEmpty()) {
            change(design.in(rolls.get((rolls.indexOf(design.cover()) + 1) % rolls.size())));
            showFeedback(say("rolled"), true);
        }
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
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 86, 13);
        undo = tool(say("undo"), "undo.hint", this::undo, VIEW_X + 101, 31);
        tool(say("look"), "look.hint", view::next, VIEW_X + 133, 31);
        layers = tool(Component.empty(), "layers.hint", () -> {
            layer = (layer + 1) % 3;
            refresh();
        }, VIEW_X + 165, 35);
        for (int i = 0; i < pages.length; i++) {
            int which = i;
            pages[i] = button(say("page." + PAGE_NAMES[i]), () -> turnTo(which), ROWS_X + i * ROWS_WIDTH / pages.length, TOP, ROWS_WIDTH / pages.length, 14);
        }
        roll = button(say("roll"), this::fromRoll, ROWS_X, ROWS_Y + PAGES[COVER].length * ROW + 5, ROWS_WIDTH, 16);
        roll.setTooltip(Tooltip.create(say("roll.hint")));
        name = new EditBox(font, leftPos + VIEW_X + 1, topPos + NAME_Y + 1, VIEW_WIDTH - 2, 13, say("name"));
        name.setMaxLength(SeatDesign.LONGEST_NAME);
        name.setHint(say("name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(design.name);
        name.setResponder(text -> {
            if (!SeatDesign.tidy(text).equals(design.name)) {
                design = design.named(text); // (a letter at a time isn't worth going back over)
                refresh();
            }
        });
        name.setTooltip(Tooltip.create(say("name.hint")));
        addRenderableWidget(name);
        letters = new EditBox(font, 0, 0, ROWS_X + ROWS_WIDTH - VALUE_X, ROW - 1, say("row.letters"));
        letters.setMaxLength(Pick.LETTERS);
        letters.setFilter(SeatScreen::isLetter);
        letters.setValue(design.letters());
        letters.setResponder(text -> change(design.lettered(text)));
        addRenderableWidget(letters);
        showSign();
        refresh();
    }

    private void turnTo(int page) {
        this.page = page;
        layer = page == FRAME ? 2 : 0;
        picking = null;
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
        make.visible = sign.visible = copy.visible = paste.visible = name.visible = drawing;
        tools.forEach(button -> button.visible = drawing);
        layers.setMessage(say("layer." + layer));
        for (int i = 0; i < pages.length; i++) {
            pages[i].visible = drawing;
            pages[i].active = i != page;
        }
        make.active = menu.canMake(design);
        undo.active = !before.isEmpty();
        List<Upholstery> rolls = menu.rolls();
        roll.visible = drawing && page == COVER;
        roll.active = !rolls.isEmpty() && (rolls.size() > 1 || !rolls.contains(design.cover()));
        int at = rows().indexOf(Pick.LETTER_0);
        letters.visible = drawing && at >= 0;
        letters.setPosition(leftPos + VALUE_X, topPos + ROWS_Y + at * ROW);
        if (!letters.visible && letters.isFocused()) {
            setFocused(null);
        }
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
        skip.visible = phase == Phase.MAKING && work != null && work.isUsed() && !work.isPaused() && !enough && !work.isOver();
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
        work = new SeatWork(making);
        trace.reset();
        told = false;
        enough = false;
        seen = menu.times();
        mouseWasX = Double.NaN;
        aimX = 0.1F;
        aimY = 0.9F;
        picking = null;
        setFocused(null);
        clearFeedback();
        send(SeatMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        Vec3 at = Vec3.atCenterOf(menu.pos());
        boolean metal = making.tube().isMetal();
        noise(metal ? ModSounds.SEAT_WELD.get() : ModSounds.SEAT_GLUE.get(), at, SeatWork.Stage.WELD, () -> work.isSparking() ? metal ? 0.6 : 0.5 : 0.0, () -> 1.0);
        noise(ModSounds.SEAT_CARVE.get(), at, SeatWork.Stage.CARVE, () -> work.isCutting() ? 0.7 : 0.0, () -> 1.15 - 0.3 * making.foam().soft);
        noise(ModSounds.SEAT_STRETCH.get(), at, SeatWork.Stage.COVER, () -> work.holding() < 0 ? 0.0 : Math.min(0.7, work.pull()), () -> 0.8 + 0.5 * work.pull());
    }

    /** A noise that's there as long as there's still {@code stage} to do, and heard while that's being done. */
    private void noise(SoundEvent sound, Vec3 at, SeatWork.Stage stage, DoubleSupplier loud, DoubleSupplier high) {
        SeatWork of = work;
        // (One that's quiet for long stops by itself: a whisper keeps it going till it's wanted.)
        minecraft.getSoundManager().play(new WheelSound(sound, at,
                () -> !isGoing() || work != of || work.stagesDone() > stage.ordinal() ? -1.0 : work.stage() == stage && !work.isPaused() ? Math.max(0.02, loud.getAsDouble()) : 0.02, high, () -> { }));
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new SeatMakingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(SeatMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        SeatWork.Stage stage = work.stage();
        int joint = work.joint();
        int clipped = work.clipped();
        int torn = work.torn();
        int burns = work.burns();
        int across = SeatWork.across(holding, aimX);
        int up = SeatWork.up(enough, aimY);
        work.step(across, up);
        trace.write(across);
        trace.write(up);
        if (!work.isPaused()) {
            enough = false;
        }
        if (work.clipped() > clipped) {
            play(ModSounds.SEAT_CLIP.get(), 1.0F + 0.03F * (clipped % 4), 0.7F);
        }
        if (work.torn() > torn) {
            play(ModSounds.SEAT_TEAR.get(), 1.0F, 0.7F);
            holding = false;
        }
        if (work.burns() > burns) {
            play(SoundEvents.FIRE_EXTINGUISH, 1.6F, 0.25F);
        }
        if (work.stage() != stage) {
            holding = false;
            play(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, 0.4F);
        } else if (stage == SeatWork.Stage.WELD && work.joint() != joint) {
            play(SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, 0.4F);
        }
        if (work.isUsed() && !told) {
            told = true;
            send(SeatMakingPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(SeatMakingPayload.DONE, trace.toByteArray());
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
        last = design;
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
        SeatWorkView.forget();
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public SeatWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up, turns to a page, looks at it from somewhere else, or does what a pair of hands would.

    public void show(SeatDesign design, int page) {
        turnTo(page);
        set(design);
        before.clear();
        refresh();
    }

    public SeatDesign design() {
        return design;
    }

    public void look(float yaw, float pitch) {
        view.look(yaw, pitch);
    }

    public void layer(int layer) {
        this.layer = layer;
        refresh();
    }

    /** Where on the screen the dot for {@code pick} is, and where it'd be as far as it goes; or null if there isn't one. */
    @Nullable
    public float[] dot(Pick pick) {
        frame();
        float[][] line = line(pick);
        if (line == null) {
            return null;
        }
        Vector3f on = view.onScreen(SeatForm.handle(design, pick));
        return new float[] {on.x, on.y, line[1][0], line[1][1]};
    }

    /** Where to click for the first row's arrow. */
    public double[] toClick() {
        return new double[] {leftPos + ROWS_X + ROWS_WIDTH - 5, topPos + ROWS_Y + ROW / 2.0};
    }

    /** Has the colors laid out for {@code pick}. */
    public void pick(Pick pick) {
        int row = rows().indexOf(pick);
        if (row >= 0) {
            open(pick, row);
        }
    }

    public void hand(boolean down, float x, float y, boolean enough) {
        holding = down;
        aimX = x;
        aimY = y;
        this.enough = enough;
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
        // (It stays as big as it was for as long as it's being pulled about.)
        view.frame(untouched == null ? design : untouched, leftPos + VIEW_X + 4, topPos + TOP + 4, leftPos + VIEW_X + VIEW_WIDTH - 4, topPos + TOP + VIEW_HEIGHT - 4);
    }

    /** Whether there's anything to pull about just now: on the page for its shape, seen from anywhere but behind. */
    private boolean hasDots() {
        return page == SHAPE && view.isFacing();
    }

    /** Where on the screen the dot for {@code pick} goes, from as little of that as there can be to as much; null if there's no telling from here, or no such dot. */
    @Nullable
    private float[][] line(Pick pick) {
        float[] least = hasDots() ? SeatForm.handle(design.with(pick, 0), pick) : null;
        if (least == null) {
            return null;
        }
        Vector3f from = view.onScreen(least);
        Vector3f to = view.onScreen(SeatForm.handle(design.with(pick, pick.most), pick));
        return Math.hypot(to.x - from.x, to.y - from.y) < (Arrays.asList(PAGES[SHAPE]).contains(pick) ? ROOM : LITTLE_ROOM) ? null : new float[][] {{from.x, from.y}, {to.x, to.y}};
    }

    @Nullable
    private Pick dotAt(double mouseX, double mouseY) {
        if (dragged != null) {
            return dragged;
        }
        if (!overView(mouseX, mouseY) || !hasDots()) {
            return null;
        }
        frame();
        Pick out = null;
        float best = NEAR;
        for (Pick pick : SeatForm.HANDLES) {
            if (line(pick) != null) {
                Vector3f on = view.onScreen(SeatForm.handle(design, pick));
                float far = (float) Math.hypot(on.x - mouseX, on.y - mouseY);
                if (far < best) {
                    best = far;
                    out = pick;
                }
            }
        }
        return out;
    }

    private void drag(double mouseX, double mouseY) {
        frame();
        float[][] line = line(dragged);
        if (line != null) {
            float dx = line[1][0] - line[0][0];
            float dy = line[1][1] - line[0][1];
            double far = dx * dx + dy * dy;
            // (One that hasn't far to go is pulled further than it goes, or there'd be no telling one step from the next.)
            double by = ((mouseX - grabX) * dx + (mouseY - grabY) * dy) / Math.max(far, Math.sqrt(far) * PULL);
            set(design.with(dragged, (int) Math.round(Mth.clamp(untouched.get(dragged) / (double) dragged.most + by, 0.0, 1.0) * dragged.most)));
        }
    }

    private void open(Pick pick, int row) {
        picking = pick;
        pickX = ROWS_X + ROWS_WIDTH - COLUMNS * CHIP - 4;
        pickY = Math.min(ROWS_Y + (row + 1) * ROW, BUTTONS_Y - PICKER_HEIGHT - 6);
        mixing(design.get(pick));
    }

    private void mixing(int rgb) {
        float[] hsv = java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        hue = hsv[1] <= 0.0F ? hue : hsv[0]; // (a gray hasn't got one: leave the slider be)
        saturation = hsv[1];
        brightness = hsv[2];
    }

    private int colorAt(double mouseX, double mouseY) {
        if (picking == null || !over(mouseX, mouseY, pickX, pickY, COLUMNS * CHIP, COLOR_ROWS * CHIP)) {
            return -1;
        }
        return (int) (mouseX - leftPos - pickX) / CHIP + (int) (mouseY - topPos - pickY) / CHIP * COLUMNS;
    }

    private int mixY() {
        return pickY + COLOR_ROWS * CHIP + 3;
    }

    /** Mixes a color, with the mouse there. */
    private void mix(double mouseX, double mouseY) {
        float down = (float) Mth.clamp((mouseY - topPos - mixY()) / (MIX_HEIGHT - 1), 0.0, 1.0);
        if (hold == Hold.HUE) {
            hue = down;
        } else {
            saturation = (float) Mth.clamp((mouseX - leftPos - pickX) / (MIX_WIDTH - 1), 0.0, 1.0);
            brightness = 1.0F - down;
        }
        set(design.with(picking, Mth.hsvToRgb(Math.min(hue, 0.9999F), saturation, brightness) & 0xFFFFFF));
    }

    private void letGo() {
        if (untouched != null) { // (however far it was dragged, that's the one change)
            SeatDesign now = design;
            design = untouched;
            untouched = null;
            change(now);
        }
        dragged = null;
        hold = Hold.NOTHING;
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
            boolean mixes = over(mouseX, mouseY, pickX, mixY(), MIX_WIDTH, MIX_HEIGHT);
            if (mixes || over(mouseX, mouseY, pickX + MIX_WIDTH + 2, mixY(), 11, MIX_HEIGHT)) {
                hold = mixes ? Hold.MIX : Hold.HUE;
                untouched = design;
                mix(mouseX, mouseY);
                return true;
            }
            if (color >= 0) {
                change(design.with(picking, DashColor.values()[color].rgb));
                click();
            }
            picking = null;
            return true;
        }
        // (These before the buttons: a screen with slots says it's taken every click there is.)
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            setFocused(null);
            Pick pick = rows().get(row);
            boolean left = mouseX - leftPos >= VALUE_X && mouseX - leftPos < VALUE_X + 10;
            boolean right = mouseX - leftPos >= ROWS_X + ROWS_WIDTH - 10;
            if (pick != Pick.LETTER_0) {
                if (pick.isColor() && !left && !right && button == 0) {
                    open(pick, row);
                } else {
                    step(pick, button == 1 || left ? -1 : 1);
                }
                click();
            }
            return true;
        }
        if (overView(mouseX, mouseY) && button <= 1) {
            setFocused(null);
            Pick dot = button == 0 ? dotAt(mouseX, mouseY) : null;
            hold = dot == null ? Hold.VIEW : Hold.DOT;
            if (dot != null) {
                dragged = dot;
                untouched = design;
                grabX = mouseX;
                grabY = mouseY;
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
        switch (hold) {
            case DOT -> drag(mouseX, mouseY);
            case VIEW -> view.turn((float) dragX * -1.1F, (float) dragY * 0.9F);
            case MIX, HUE -> mix(mouseX, mouseY);
            default -> {
                return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
            }
        }
        return true;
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
            Pick pick = rows().get(row);
            if (pick != Pick.LETTER_0) {
                step(pick, scrollY > 0.0 ? 1 : -1);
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
            switch (key) {
                case GLFW.GLFW_KEY_SPACE -> {
                    holding = true;
                    return true;
                }
                case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN -> {
                    aimY = Mth.clamp(aimY + (key == GLFW.GLFW_KEY_UP ? 0.025F : -0.025F), 0.0F, 1.0F);
                    return true;
                }
                case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                    aimX = Mth.clamp(aimX + (key == GLFW.GLFW_KEY_RIGHT ? 0.0125F : -0.0125F), 0.0F, 1.0F);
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
        float[] at = SeatWorkView.aim(mouseX, mouseY, leftPos + 8, topPos + TOP, leftPos + WIDTH - 8);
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
            graphics.renderTooltip(font, font.split(about(rows().get(row), mouseX - leftPos >= VALUE_X), 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || hold != Hold.NOTHING) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        Pick dot = dotAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = menu.materials(design).get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (dot != null) {
            graphics.renderTooltip(font, say("dot." + (dot.ordinal() >= Pick.WIDE_0.ordinal() && dot.ordinal() <= Pick.WIDE_5.ordinal() ? "wide" : dot.key())), mouseX, mouseY);
        }
    }

    /** What a row's for; or over what's picked there, if that needs saying, what that's like. */
    private Component about(Pick pick, boolean picked) {
        if (picked && pick == Pick.FOAM) {
            return Component.translatable("seats.reikocars.foam." + design.foam().id() + ".hint");
        }
        if (picked && pick == Pick.TUBE) {
            return Component.translatable("seats.reikocars.tube." + design.tube().id() + ".hint");
        }
        return say("row." + label(pick) + ".hint");
    }

    private static String label(Pick pick) {
        return pick == Pick.LETTER_0 ? "letters" : pick.key();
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
            SeatWorkView.draw(graphics, font, work, making, holding, aimX, aimY, x0, y0, x1, y1);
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
        Pick dot = dotAt(mouseX, mouseY);
        graphics.enableScissor(x0, y0, x1, y1);
        view.draw(graphics, design, SeatView.model(layer));
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 290.0F);
        graphics.drawManaged(() -> {
            float[][] way = dot == null ? null : line(dot);
            if (way != null) { // where it can go
                Ink.line(graphics, way[0][0], way[0][1], way[1][0], way[1][1], 2.6F, 0xB015181C);
                Ink.line(graphics, way[0][0], way[0][1], way[1][0], way[1][1], 1.2F, 0xFFFFE08A);
            }
            for (Pick pick : SeatForm.HANDLES) {
                if (line(pick) != null) {
                    Vector3f on = view.onScreen(SeatForm.handle(design, pick));
                    boolean held = pick == dot;
                    Ink.disc(graphics, on.x, on.y, held ? 4.2F : 2.9F, 0xFF15181C);
                    Ink.disc(graphics, on.x, on.y, held ? 3.3F : 2.0F, held ? AMBER : 0xFFF4F6F8);
                }
            }
        });
        if (dot == null && page == SHAPE) {
            graphics.drawString(font, fit(say(hasDots() ? "view.dots" : "view.behind"), VIEW_WIDTH - 8), x0 + 4, y1 - 10, 0xFFDDE2E8, true);
        }
        graphics.pose().popPose();
        graphics.disableScissor();
        SeatPreset preset = SeatPreset.of(design);
        Component named = fit(preset == null ? say("own") : preset.displayName(), 70);
        graphics.drawString(font, named, x0 + 14 + (71 - font.width(named)) / 2, topPos + UNDER_Y + 3, LABEL_COLOR, false);
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        List<Pick> rows = rows();
        int from = leftPos + VALUE_X;
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            Pick pick = rows.get(i);
            int y = topPos + ROWS_Y + i * ROW;
            graphics.drawString(font, fit(say("row." + label(pick)), VALUE_X - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            if (pick == Pick.LETTER_0) {
                continue;
            }
            int value = design.get(pick);
            graphics.fill(from, y, to, y + ROW - 1, picking == pick ? 0xFFFFFFFF : 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX >= from && mouseX < from + 10;
            boolean right = i == hovered && (mouseX >= to - 10 || !pick.isColor() && !left);
            graphics.drawString(font, "<", from + 3, y + 1, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 1, right ? 0xFF000000 : DIM, false);
            int swatch = pick.isColor() ? value : pick == Pick.TUBE && !design.tube().isPainted() ? design.tube().rgb : pick == Pick.FOAM ? design.foam().rgb : -1;
            int start = from + 10;
            if (swatch != -1) {
                graphics.fill(start + 1, y + 2, start + 10, y + ROW - 3, 0xFF33373D);
                graphics.fill(start + 2, y + 3, start + 9, y + ROW - 4, 0xFF000000 | swatch);
                start += 11;
            }
            Component says = fit(pick.says(value), to - 10 - start);
            graphics.drawString(font, says, start + (to - 10 - start - font.width(says)) / 2, y + 1, 0xFF202020, false);
        }
    }

    private void drawColors(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + pickX;
        int y = topPos + pickY;
        int hovered = colorAt(mouseX, mouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 350.0F);
        graphics.fill(x - 3, y - 3, x + COLUMNS * CHIP + 3, y + PICKER_HEIGHT + 3, 0xFF15181C);
        graphics.fill(x - 2, y - 2, x + COLUMNS * CHIP + 2, y + PICKER_HEIGHT + 2, 0xFF8D949E);
        for (DashColor color : DashColor.values()) {
            int cx = x + color.ordinal() % COLUMNS * CHIP;
            int cy = y + color.ordinal() / COLUMNS * CHIP;
            boolean now = design.get(picking) == color.rgb;
            graphics.fill(cx, cy, cx + CHIP, cy + CHIP, color.ordinal() == hovered ? 0xFFFFFFFF : now ? AMBER : 0xFF5B6470);
            graphics.fill(cx + 1, cy + 1, cx + CHIP - 1, cy + CHIP - 1, 0xFF000000 | color.rgb);
        }
        // Across: how much color there is in it. Up: how bright it is.
        int y0 = topPos + mixY();
        for (int i = 0; i < MIX_WIDTH; i++) {
            graphics.fillGradient(x + i, y0, x + i + 1, y0 + MIX_HEIGHT, 0xFF000000 | Mth.hsvToRgb(Math.min(hue, 0.9999F), i / (MIX_WIDTH - 1.0F), 1.0F), 0xFF000000);
        }
        int hx = x + MIX_WIDTH + 3;
        for (int i = 0; i < MIX_HEIGHT; i++) {
            graphics.fill(hx, y0 + i, hx + 10, y0 + i + 1, 0xFF000000 | Mth.hsvToRgb(i / (float) MIX_HEIGHT, 1.0F, 1.0F));
        }
        int hy = y0 + Math.round(hue * (MIX_HEIGHT - 1));
        graphics.fill(hx - 1, hy - 1, hx + 11, hy + 2, 0xFF202020);
        graphics.fill(hx, hy, hx + 10, hy + 1, 0xFFFFFFFF);
        int mx = x + Math.round(saturation * (MIX_WIDTH - 1));
        int my = y0 + Math.round((1.0F - brightness) * (MIX_HEIGHT - 1));
        graphics.fill(mx - 3, my - 3, mx + 4, my + 4, 0xFF202020);
        graphics.fill(mx - 2, my - 2, mx + 3, my + 3, 0xFFFFFFFF);
        graphics.fill(mx - 1, my - 1, mx + 2, my + 2, 0xFF000000 | design.get(picking));
        graphics.pose().popPose();
        if (hovered >= 0) {
            graphics.renderTooltip(font, DashColor.values()[hovered].displayName(), mouseX, mouseY);
        }
    }

    /** What it'd do in a car. */
    private void drawFigures(GuiGraphics graphics) {
        int x = leftPos + ROWS_X;
        int y = topPos + FIGURES_Y;
        drawLine(graphics, say("figures", Math.round(design.hold() * 100.0F), Math.round(design.comfort() * 100.0F), (int) design.mass()), x, y, LABEL_COLOR);
        drawLine(graphics, say("figures.car", percent(design.turn()), percent(design.smooths())), x, y + 10, DIM);
        drawFeedback(graphics, x, y + 20, ROWS_WIDTH, 1);
    }

    private void drawLine(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, fit(text, ROWS_WIDTH), x, y, color, false);
    }

    private static String percent(float share) {
        return Math.abs(share) < 0.0005F ? "0%" : String.format(Locale.ROOT, "%+.1f%%", share * 100.0F);
    }

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : menu.materials(design)) {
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
        List<SizedIngredient> all = menu.materials(design);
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
        // (What goes wrong with a weld isn't what goes wrong with glue.)
        boolean glued = !making.tube().isMetal() && (verdict.equals("gaps") || verdict.equals("burnt") || verdict.equals("spatter"));
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict + (glued ? ".glued" : "")), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say("then"), half * 2 - 20));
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
        graphics.renderFakeItem(CustomPartItem.fresh(SeatLook.part(making)), 0, 0);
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
