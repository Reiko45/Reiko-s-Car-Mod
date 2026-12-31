package com.reiko.cars.client.speaker;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.network.BoxMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.speaker.BoxChoice;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxMenu;
import com.reiko.cars.speaker.BoxPreset;
import com.reiko.cars.speaker.BoxThing;
import com.reiko.cars.speaker.BoxTuning;
import com.reiko.cars.speaker.BoxWork;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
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
 * The Speaker Bench's screen. First there's a box to draw up: what it's like is picked out of lists, and next to those there's the box itself, with its speakers and ports to be
 * dragged about; the trunk it's for, to see if it goes in; and what it sounds like, with its port's note to be dragged. Then it's built: see {@link BoxWork}, and
 * {@link BoxWorkView} for what that looks like.
 */
public final class BoxScreen extends ShopScreenBase<BoxMenu> {
    static final int WIDTH = 400;
    static final int HEIGHT = 236;
    static final int TOP = 17;
    static final int BUTTONS_Y = HEIGHT - 21;
    private static final int VIEW_X = 8;
    private static final int VIEW_Y = TOP + 15;
    private static final int VIEW_WIDTH = 200;
    private static final int VIEW_HEIGHT = 127;
    private static final int UNDER_Y = VIEW_Y + VIEW_HEIGHT + 3;
    private static final int NAME_Y = UNDER_Y + 16;
    private static final int COST_Y = NAME_Y + 17;
    private static final int ROWS_X = 214;
    private static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    private static final int ROWS_Y = TOP + 16;
    private static final int ROW = 12;
    private static final int VALUE_X = ROWS_X + 66;
    private static final int FIGURES_Y = BUTTONS_Y - 33;
    /** The colors, laid out to pick from: how many in a row, and how big each is. */
    private static final int COLUMNS = 8;
    private static final int CHIP = 12;
    /** How many changes back can be undone; and how near the middle, or being in line with something, is as good as there, in centimeters. */
    private static final int BACK = 60;
    private static final float SNAPS = 1.6F;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF6B5E;

    /** What there is to look at next to the lists. */
    public enum Tab {
        BOX, TRUNK, SOUND
    }

    private static final String[] PAGES = {"box", "speakers", "air", "looks"};
    /** What there is to pick on each page: only what'd make any difference is there. {@code LETTER_0} stands for all of them. */
    private static final BoxChoice[][] CHOICES = {
            {BoxChoice.WIDE, BoxChoice.TALL, BoxChoice.DEEP, BoxChoice.SLANT, BoxChoice.UP, BoxChoice.WOOD, BoxChoice.WALL, BoxChoice.BRACES},
            {BoxChoice.CONES, BoxChoice.SIZE, BoxChoice.MODEL, BoxChoice.CONE, BoxChoice.CONE_COLOR, BoxChoice.SURROUND, BoxChoice.RING, BoxChoice.CAP, BoxChoice.CAP_COLOR, BoxChoice.EMBLEM,
                    BoxChoice.GRILLE, BoxChoice.TWEETERS},
            {BoxChoice.KIND, BoxChoice.SPLIT, BoxChoice.PORTS, BoxChoice.SLOT, BoxChoice.PORT_WIDE, BoxChoice.PORT_LONG, BoxChoice.PORT_COLOR, BoxChoice.STUFFING},
            {BoxChoice.COVER, BoxChoice.COLOR, BoxChoice.CORNERS, BoxChoice.CORNER_COLOR, BoxChoice.LETTER_0, BoxChoice.INK, BoxChoice.LIGHT, BoxChoice.LIGHT_COLOR}};
    /** What's more or less of something, and doesn't go round to the start again. */
    private static final Set<BoxChoice> LONG = EnumSet.of(BoxChoice.WIDE, BoxChoice.TALL, BoxChoice.DEEP, BoxChoice.SLANT, BoxChoice.SPLIT, BoxChoice.WALL, BoxChoice.BRACES, BoxChoice.STUFFING, BoxChoice.CONES,
            BoxChoice.SIZE, BoxChoice.PORTS, BoxChoice.PORT_WIDE, BoxChoice.PORT_LONG);

    /** The last that was drawn up, for the next time; and whether what's built is signed. */
    @Nullable
    private static BoxDesign last;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    private BoxDesign design;
    private final Deque<BoxDesign> before = new ArrayDeque<>();
    private int page;
    private Tab tab = Tab.BOX;
    /** The color that's being picked, and where the colors are laid out for it. */
    @Nullable
    private BoxChoice picking;
    private int pickX;
    private int pickY;

    private Phase phase = Phase.DRAWING;
    @Nullable
    private BoxWork work;
    private BoxDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";

    private final BoxView view = new BoxView();
    private final TrunkView trunk;
    private final CurveView curve = new CurveView();
    private boolean turning;
    /** What's being dragged: which of what's on the front, or -1; or the trunk's corner, or the port's note. And what it was all like before that, and from where. */
    private int dragged = -1;
    private int pulling = -1;
    private boolean tuning;
    @Nullable
    private BoxDesign untouched;
    private double grabX;
    private double grabY;
    /** What it's in line with, across and up, if it is with anything. */
    private float lineX = Float.NaN;
    private float lineY = Float.NaN;

    /** While it's being built: whether the button or the space bar's down, and where the hand is, as {@link BoxWork} has it; and where the mouse was when that was last asked. */
    private boolean holding;
    private float aimX = BoxWork.MIDDLE;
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
    private Button does;
    private final Button[] tabs = new Button[Tab.values().length];
    private final Button[] pages = new Button[PAGES.length];
    private final List<Button> tools = new ArrayList<>();
    private EditBox name;
    private EditBox letters;

    public BoxScreen(BoxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof BoxDesign box ? box : last == null ? BoxDesign.plain() : last;
        making = design;
        seen = menu.times();
        trunk = new TrunkView(inventory.player.level(), menu.pos());
        view.of(design);
    }

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.speaker." + key, with);
    }

    // ---- drawing it up ----

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(BoxDesign to) {
        if (to.equals(design)) {
            return;
        }
        before.push(design);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(BoxDesign to) {
        design = to;
        view.of(to);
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
        List<BoxPreset> all = BoxPreset.ALL;
        BoxPreset now = BoxPreset.of(design);
        change(all.get(now == null ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(now.ordinal() + by, all.size())).design);
    }

    private void step(BoxChoice choice, int by) {
        int to = design.get(choice) + (LONG.contains(choice) && choice.most > 12 && hasShiftDown() ? by * 5 : by);
        change(design.with(choice, LONG.contains(choice) ? Mth.clamp(to, 0, choice.most) : Math.floorMod(to, choice.most + 1)));
    }

    private void letters(String text) {
        BoxDesign to = design.lettered(text);
        if (!to.equals(design)) {
            change(to);
        }
    }

    private static boolean isLetter(String text) {
        return text.length() <= BoxChoice.LETTERS && text.chars().allMatch(c -> c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9');
    }

    /** What there is to pick on this page, of what'd make any difference to what's drawn up. */
    private List<BoxChoice> rows() {
        List<BoxChoice> out = new ArrayList<>();
        for (BoxChoice choice : CHOICES[page]) {
            if (matters(choice)) {
                out.add(choice);
            }
        }
        return out;
    }

    private boolean matters(BoxChoice choice) {
        return switch (choice) {
            case SPLIT -> design.kind() == BoxTuning.BANDPASS;
            case PORTS, SLOT, PORT_WIDE, PORT_LONG, PORT_COLOR -> design.kind() != BoxTuning.SEALED;
            case EMBLEM -> design.get(BoxChoice.CAP) != BoxChoice.BULLET;
            case COVER -> !design.wood().isClear();
            case COLOR -> !design.wood().isClear() && design.is(BoxChoice.COVER);
            case CORNER_COLOR -> design.is(BoxChoice.CORNERS);
            case INK -> !design.letters().isEmpty();
            case LIGHT_COLOR -> design.is(BoxChoice.LIGHT);
            default -> true;
        };
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void paste(@Nullable String text) {
        BoxDesign shared = BoxDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
            return;
        }
        change(shared);
        showFeedback(say("pasted"), true);
    }

    /** What the button next to what there is to look at does: looks from somewhere else, makes it fit, or plays it. */
    private void act() {
        switch (tab) {
            case BOX -> view.next();
            case TRUNK -> {
                BoxDesign fitted = trunk.fitted(design);
                if (fitted == null) {
                    showFeedback(say("trunk.nothing"), false);
                } else if (fitted.equals(design)) {
                    showFeedback(say("trunk.already"), true);
                } else {
                    boolean smaller = fitted.get(BoxChoice.SIZE) < design.get(BoxChoice.SIZE);
                    change(fitted);
                    showFeedback(say(smaller ? "trunk.smaller" : "trunk.done"), true);
                }
            }
            case SOUND -> {
                if (BoxTryout.isGoing()) {
                    BoxTryout.end();
                } else {
                    BoxTryout.start(design, Vec3.atCenterOf(menu.pos()));
                }
            }
        }
        refresh();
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
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 105, 13);
        undo = tool(say("undo"), "undo.hint", this::undo, VIEW_X + 121, 33);
        does = tool(Component.empty(), "look.hint", this::act, VIEW_X + 156, 44);
        for (Tab each : Tab.values()) {
            int i = each.ordinal();
            tabs[i] = button(say("tab." + each.name().toLowerCase(Locale.ROOT)), () -> turnTo(each), VIEW_X + i * VIEW_WIDTH / 3, TOP, (i + 1) * VIEW_WIDTH / 3 - i * VIEW_WIDTH / 3, 13);
        }
        for (int i = 0; i < pages.length; i++) {
            int which = i;
            pages[i] = button(say("page." + PAGES[i]), () -> {
                page = which;
                picking = null;
                refresh();
            }, ROWS_X + i * ROWS_WIDTH / PAGES.length, TOP, (i + 1) * ROWS_WIDTH / PAGES.length - i * ROWS_WIDTH / PAGES.length, 13);
        }
        name = new EditBox(font, leftPos + VIEW_X + 1, topPos + NAME_Y + 1, VIEW_WIDTH - 2, 13, say("name"));
        name.setMaxLength(BoxDesign.LONGEST_NAME);
        name.setHint(say("name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(design.name);
        name.setResponder(text -> {
            BoxDesign to = design.named(text);
            if (!to.equals(design)) {
                design = to; // (a letter at a time isn't worth going back over)
                refresh();
            }
        });
        name.setTooltip(Tooltip.create(say("name.hint")));
        addRenderableWidget(name);
        letters = new EditBox(font, 0, 0, ROWS_X + ROWS_WIDTH - VALUE_X, ROW - 1, say("row.letters"));
        letters.setMaxLength(BoxChoice.LETTERS);
        letters.setFilter(BoxScreen::isLetter);
        letters.setValue(design.letters());
        letters.setResponder(this::letters);
        addRenderableWidget(letters);
        showSign();
        refresh();
    }

    private void showSign() {
        sign.setMessage(say(signed ? "signed" : "unsigned"));
    }

    private void turnTo(Tab to) {
        tab = to;
        refresh();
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
        for (int i = 0; i < pages.length; i++) {
            pages[i].visible = drawing;
            pages[i].active = i != page;
        }
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].visible = drawing;
            tabs[i].active = i != tab.ordinal();
        }
        String doing = tab == Tab.BOX ? "look" : tab == Tab.TRUNK ? "fit" : BoxTryout.isGoing() ? "stop" : "hear";
        if (!does.getMessage().equals(say(doing))) {
            does.setMessage(say(doing));
            does.setTooltip(Tooltip.create(say(doing.equals("stop") ? "hear.hint" : doing + ".hint")));
        }
        make.active = menu.canMake(design);
        undo.active = !before.isEmpty();
        int at = rows().indexOf(BoxChoice.LETTER_0);
        letters.visible = drawing && at >= 0;
        letters.setPosition(leftPos + VALUE_X, topPos + ROWS_Y + at * ROW);
        if (!letters.visible && letters.isFocused()) {
            setFocused(null);
        }
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
        skip.visible = phase == Phase.MAKING && work != null && work.isUsed() && !work.isPaused() && !enough && work.stage() != BoxWork.Stage.OVER && (work.stage() != BoxWork.Stage.SAW || work.hole() > 0);
        if (skip.visible) {
            boolean tuning = work.stage() == BoxWork.Stage.TUNE;
            skip.setMessage(say(tuning ? "right" : "skip"));
            skip.setTooltip(Tooltip.create(say(tuning ? "right.hint" : "skip.hint")));
        }
    }

    private static void click() {
        play(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F);
    }

    private static void play(SoundEvent sound, float high, float loud) {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, high, loud));
    }

    // ---- building it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        BoxTryout.end();
        making = design;
        work = new BoxWork(making);
        trace.reset();
        told = false;
        enough = false;
        seen = menu.times();
        mouseWasX = Double.NaN;
        aimX = BoxWork.MIDDLE;
        aimY = 0.5F;
        picking = null;
        setFocused(null);
        clearFeedback();
        send(BoxMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        noise(ModSounds.SPEAKER_SAW.get(), BoxWork.Stage.SAW, () -> work.isSawing() ? 0.8 : holding ? 0.4 : 0.0, () -> work.isForcing() ? 0.8 : work.isSawing() ? 1.0 : 1.12);
        noise(ModSounds.SPEAKER_GLUE.get(), BoxWork.Stage.GLUE, () -> work.isSqueezing() ? 0.7 : 0.0, () -> 1.0);
        noise(ModSounds.SPEAKER_DRILL.get(), BoxWork.Stage.SCREWS, () -> work.driving() >= 0 ? 0.7 : 0.0, () -> work.driving() < 0 ? 1.1 : 1.16 - 0.34 * Math.min(1.2, work.down(work.driving())));
        noise(ModSounds.SPEAKER_TRIM.get(), BoxWork.Stage.TUNE, () -> Math.min(1.0, work.trimming() * 125.0), () -> 0.8 + 45.0 * work.trimming());
        // (What it should be and what it is, both at once: they beat against each other, slower and slower, till they're the same.)
        noise(ModSounds.SPEAKER_TONE.get(), BoxWork.Stage.TUNE, () -> work.quiet() > 6 ? 0.34 : 0.0, () -> 1.0);
        noise(ModSounds.SPEAKER_TONE.get(), BoxWork.Stage.TUNE, () -> work.quiet() > 6 ? 0.4 : 0.0, () -> work.note());
        noise(ModSounds.SPEAKER_HISS.get(), BoxWork.Stage.LEAKS, () -> 0.03 + 0.9 * work.blows(aimX, aimY), () -> 0.9 + 0.2 * work.blows(aimX, aimY));
    }

    /** A noise that's there as long as there's still {@code stage} to do, and heard while that's being done. */
    private void noise(SoundEvent sound, BoxWork.Stage stage, java.util.function.DoubleSupplier loud, java.util.function.DoubleSupplier high) {
        if (work.stages().contains(stage)) {
            BoxWork of = work;
            int first = work.stages().indexOf(stage);
            // (One that's quiet for long stops by itself: a whisper keeps it going till it's wanted.)
            minecraft.getSoundManager().play(new WheelSound(sound, Vec3.atCenterOf(menu.pos()), () -> !isGoing() || work != of || work.stagesDone() > first ? -1.0
                    : work.stage() == stage && !work.isPaused() ? Math.max(0.02, loud.getAsDouble()) : 0.02, high, () -> { }));
        }
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new BoxMakingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(BoxMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        BoxWork.Stage stage = work.stage();
        int hole = work.hole();
        int driving = work.driving();
        boolean stripping = driving >= 0 && work.down(driving) >= BoxWork.STRIPS;
        int stopped = stopped();
        int hand = BoxWork.hand(holding, enough, aimX, aimY);
        work.step(hand);
        trace.write(hand);
        trace.write(hand >> 8);
        trace.write(hand >> 16);
        if (driving >= 0 && !stripping && work.down(driving) >= BoxWork.STRIPS) {
            play(ModSounds.SPEAKER_STRIP.get(), 1.0F, 0.6F);
        } else if (driving >= 0 && work.driving() < 0 && work.down(driving) < BoxWork.STRIPS && work.down(driving) >= BoxWork.PROUD) {
            play(ModSounds.SPEAKER_FLUSH.get(), 1.0F, 0.6F);
        }
        if (stopped() > stopped) {
            play(ModSounds.SPEAKER_STOP.get(), 1.0F, 0.7F);
        }
        if (work.stage() != stage || work.hole() != hole) {
            enough = false;
            holding = false;
            play(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, 0.4F);
        }
        if (work.isUsed() && !told) {
            told = true;
            send(BoxMakingPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    private int stopped() {
        int out = 0;
        for (int i = 0; i < work.leaks(); i++) {
            out += work.isStopped(i) ? 1 : 0;
        }
        return out;
    }

    private void finish() {
        verdict = work.verdict();
        send(BoxMakingPayload.DONE, trace.toByteArray());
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
        BoxTryout.end();
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public BoxWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up, turns to a page and something to look at, looks at it from somewhere else, or does what a pair of hands would.

    public void show(BoxDesign design, int page, Tab tab) {
        this.page = page;
        this.tab = tab;
        picking = null;
        set(design);
        before.clear();
        refresh();
    }

    /** As if it'd been something else before. */
    public void after(BoxDesign was) {
        before.push(was);
        refresh();
    }

    public BoxDesign design() {
        return design;
    }

    public void look(float yaw, float pitch) {
        view.look(yaw, pitch);
    }

    public void trunkOf(com.reiko.cars.car.CarType type, String rear) {
        trunk.show(type, rear);
    }

    public void press() {
        act();
    }

    /** Where the middle of thing {@code which} is on the screen. */
    public float[] toDrag(int which) {
        frame();
        BoxThing thing = design.things().get(which);
        Vector3f on = view.onScreen(design, thing.kind(), thing.x(), thing.y());
        return new float[] {on.x, on.y};
    }

    public float[] toPull() {
        frame();
        return trunk.corner(design, false);
    }

    /** Where the mark of a port that sings at {@code hertz} would be. */
    public float[] toTune(float hertz) {
        frame();
        return new float[] {curve.x(hertz), topPos + VIEW_Y + 60.0F};
    }

    public void hand(boolean down, boolean enough, float x, float y) {
        holding = down;
        this.enough |= enough;
        aimX = x;
        aimY = y;
    }

    // ---- the mouse and the keys ----

    private boolean over(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    private int rowAt(double mouseX, double mouseY) {
        int i = Mth.floor((mouseY - topPos - ROWS_Y) / ROW);
        return phase != Phase.DRAWING || picking != null || isDragging(false) || mouseX < leftPos + ROWS_X || mouseX >= leftPos + ROWS_X + ROWS_WIDTH || i < 0 || i >= rows().size() ? -1 : i;
    }

    private boolean isDragging(boolean only) {
        return dragged >= 0 || pulling >= 0 || tuning || !only && turning;
    }

    private boolean overView(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && picking == null && over(mouseX, mouseY, VIEW_X, VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
    }

    private void frame() {
        float x0 = leftPos + VIEW_X;
        float y0 = topPos + VIEW_Y;
        view.frame(design, x0 + 4, y0 + 4, x0 + VIEW_WIDTH - 4, y0 + VIEW_HEIGHT - 4);
        trunk.frame(x0 + 6, y0 + 16, x0 + VIEW_WIDTH - 6, y0 + VIEW_HEIGHT - 24);
        curve.frame(x0 + 24, y0 + 7, x0 + VIEW_WIDTH - 8, y0 + VIEW_HEIGHT - 26);
    }

    /** Which of what's on the front of it is under the mouse, or -1. Little things come before big ones. */
    private int thingAt(double mouseX, double mouseY) {
        if (dragged >= 0) {
            return dragged;
        }
        if (tab != Tab.BOX || !overView(mouseX, mouseY)) {
            return -1;
        }
        frame();
        if (!view.isFacing(design)) {
            return -1;
        }
        int out = -1;
        float least = Float.MAX_VALUE;
        List<BoxThing> all = design.things();
        for (int i = 0; i < all.size(); i++) {
            BoxThing thing = all.get(i);
            float[] at = view.under(design, thing.kind(), mouseX, mouseY);
            float[] half = thing.half(design);
            float dx = Math.abs(at[0] - thing.x());
            float dy = Math.abs(at[1] - thing.y());
            boolean in = thing.kind().isRound(design) ? Math.hypot(dx, dy) < half[0] : dx < half[0] && dy < half[1];
            if (in && half[0] * half[1] < least) {
                least = half[0] * half[1];
                out = i;
            }
        }
        return out;
    }

    /** Which corner that the box in the trunk is made bigger and smaller by the mouse is on: 0 from the side, 1 from behind, or -1. */
    private int cornerAt(double mouseX, double mouseY) {
        if (pulling >= 0) {
            return pulling;
        }
        if (tab != Tab.TRUNK || !overView(mouseX, mouseY)) {
            return -1;
        }
        frame();
        for (int i = 0; i < 2; i++) {
            float[] corner = trunk.corner(design, i == 1);
            if (Math.hypot(corner[0] - mouseX, corner[1] - mouseY) < 7.0) {
                return i;
            }
        }
        return -1;
    }

    private boolean onMark(double mouseX, double mouseY) {
        if (tuning) {
            return true;
        }
        if (tab != Tab.SOUND || !overView(mouseX, mouseY)) {
            return false;
        }
        frame();
        return curve.isMark(design, mouseX, mouseY);
    }

    /** The arrows either side of what it's the trunk of: -1 or 1 if the mouse is on one, or 0. */
    private int arrowAt(double mouseX, double mouseY) {
        return tab != Tab.TRUNK || !overView(mouseX, mouseY) || mouseY >= topPos + VIEW_Y + 13 ? 0 : mouseX < leftPos + VIEW_X + 14 ? -1 : mouseX >= leftPos + VIEW_X + VIEW_WIDTH - 14 ? 1 : 0;
    }

    /** Whether the mouse is on what puts everything back where it fits best. */
    private boolean onTidy(double mouseX, double mouseY) {
        return tab == Tab.BOX && design.isArranged() && overView(mouseX, mouseY) && over(mouseX, mouseY, VIEW_X + VIEW_WIDTH - font.width(say("tidy")) - 8, VIEW_Y + 2, font.width(say("tidy")) + 6, 12);
    }

    private void drag(double mouseX, double mouseY) {
        frame();
        BoxThing thing = design.things().get(dragged);
        float[] at = view.under(design, thing.kind(), mouseX, mouseY);
        float x = at[0] - (float) grabX;
        float y = at[1] - (float) grabY;
        float[] half = thing.half(design);
        x = Mth.clamp(x, half[0] - design.across() / 2.0F, design.across() / 2.0F - half[0]);
        y = Mth.clamp(y, half[1], Math.max(half[1], design.faceHigh() - half[1]));
        lineX = lineY = Float.NaN;
        if (!hasShiftDown()) { // (it likes to be in the middle, or in line with something)
            List<BoxThing> all = design.things();
            float bestX = SNAPS;
            float bestY = SNAPS;
            float wantX = x;
            float wantY = y;
            if (Math.abs(x) < bestX) {
                bestX = Math.abs(x);
                wantX = lineX = 0.0F;
            }
            if (Math.abs(y - design.faceHigh() / 2.0F) < bestY) {
                bestY = Math.abs(y - design.faceHigh() / 2.0F);
                wantY = lineY = Math.round(design.faceHigh() / 2.0F);
            }
            for (int i = 0; i < all.size(); i++) {
                if (i == dragged) {
                    continue;
                }
                for (int side = -1; side <= 1; side += 2) { // (or as far out on this side as something is on the other)
                    if (Math.abs(x - side * all.get(i).x()) < bestX) {
                        bestX = Math.abs(x - side * all.get(i).x());
                        wantX = lineX = side * all.get(i).x();
                    }
                }
                if (Math.abs(y - all.get(i).y()) < bestY) {
                    bestY = Math.abs(y - all.get(i).y());
                    wantY = lineY = all.get(i).y();
                }
            }
            x = wantX;
            y = wantY;
        }
        set(design.moved(dragged, x, y));
    }

    private void open(BoxChoice choice, int row) {
        picking = choice;
        pickX = ROWS_X + ROWS_WIDTH - COLUMNS * CHIP - 4;
        pickY = Math.min(ROWS_Y + (row + 1) * ROW, BUTTONS_Y - 4 * CHIP - 6);
    }

    /** Has the colors laid out for {@code choice}. (For pictures.) */
    public void pick(BoxChoice choice) {
        int row = rows().indexOf(choice);
        if (row >= 0) {
            open(choice, row);
        }
    }

    private int colorAt(double mouseX, double mouseY) {
        if (picking == null || !over(mouseX, mouseY, pickX, pickY, COLUMNS * CHIP, DashColor.values().length / COLUMNS * CHIP)) {
            return -1;
        }
        return (int) (mouseX - leftPos - pickX) / CHIP + (int) (mouseY - topPos - pickY) / CHIP * COLUMNS;
    }

    private void letGo() {
        if (isDragging(true)) {
            dragged = -1;
            pulling = -1;
            tuning = false;
            lineX = lineY = Float.NaN;
            BoxDesign now = design;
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
            BoxChoice choice = rows().get(row);
            boolean left = mouseX - leftPos < VALUE_X + 10;
            boolean right = mouseX - leftPos >= ROWS_X + ROWS_WIDTH - 10;
            if (choice != BoxChoice.LETTER_0) {
                if (choice.isColor() && !(left && mouseX - leftPos >= VALUE_X) && !right && button == 0) {
                    open(choice, row);
                } else {
                    step(choice, button == 1 || left && mouseX - leftPos >= VALUE_X ? -1 : 1);
                }
                click();
                return true;
            }
        }
        if (overView(mouseX, mouseY) && button <= 1) {
            setFocused(null);
            if (onTidy(mouseX, mouseY)) {
                change(design.arranged());
                click();
                return true;
            }
            int arrow = arrowAt(mouseX, mouseY);
            if (arrow != 0) {
                trunk.next(arrow);
                click();
                return true;
            }
            int thing = button == 0 ? thingAt(mouseX, mouseY) : -1;
            if (thing >= 0) {
                BoxThing on = design.things().get(thing);
                float[] at = view.under(design, on.kind(), mouseX, mouseY);
                dragged = thing;
                grabX = at[0] - on.x();
                grabY = at[1] - on.y();
                untouched = design;
            } else if (button == 0 && cornerAt(mouseX, mouseY) >= 0) {
                pulling = cornerAt(mouseX, mouseY);
                grabX = mouseX;
                grabY = mouseY;
                untouched = design;
            } else if (button == 0 && onMark(mouseX, mouseY)) {
                tuning = true;
                untouched = design;
            } else {
                turning = tab == Tab.BOX;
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
        if (pulling >= 0 && untouched != null) {
            frame();
            set(trunk.pulled(untouched, pulling == 1, mouseX - grabX, mouseY - grabY));
            return true;
        }
        if (tuning) {
            frame();
            set(design.tuned(curve.hertz(mouseX)));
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
            BoxChoice choice = rows().get(row);
            if (choice != BoxChoice.LETTER_0) {
                step(choice, scrollY > 0.0 ? 1 : -1);
            }
            return true;
        }
        if (overView(mouseX, mouseY)) {
            if (tab == Tab.BOX) {
                view.zoom(scrollY > 0.0 ? 1.12F : 1.0F / 1.12F);
            } else if (tab == Tab.TRUNK) {
                trunk.next(scrollY > 0.0 ? -1 : 1);
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.MAKING) {
            float by = work.stage() == BoxWork.Stage.TUNE ? 0.05F : 0.02F;
            switch (key) {
                case GLFW.GLFW_KEY_SPACE -> {
                    holding = true;
                    return true;
                }
                case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN -> {
                    aimY = Mth.clamp(aimY + (key == GLFW.GLFW_KEY_UP ? by : -by), 0.0F, 1.0F);
                    return true;
                }
                case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                    aimX = Mth.clamp(aimX + (key == GLFW.GLFW_KEY_RIGHT ? by : -by), 0.0F, BoxWork.ASPECT);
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
        float[] at = BoxWorkView.aim(work, mouseX, mouseY, leftPos + 8, topPos + TOP, leftPos + WIDTH - 8, topPos + BUTTONS_Y - 5);
        aimX = Mth.clamp(at[0], 0.0F, BoxWork.ASPECT);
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
            BoxChoice choice = rows().get(row);
            graphics.renderTooltip(font, font.split(about(choice, mouseX - leftPos >= VALUE_X), 210), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || isDragging(false)) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design.materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (onTidy(mouseX, mouseY)) {
            graphics.renderTooltip(font, font.split(say("tidy.hint"), 200), mouseX, mouseY);
        } else if (thingAt(mouseX, mouseY) >= 0) {
            graphics.renderTooltip(font, say("thing." + design.things().get(thingAt(mouseX, mouseY)).kind().name().toLowerCase(Locale.ROOT)), mouseX, mouseY);
        } else if (cornerAt(mouseX, mouseY) >= 0) {
            graphics.renderTooltip(font, say("trunk.corner"), mouseX, mouseY);
        } else if (onMark(mouseX, mouseY)) {
            graphics.renderTooltip(font, say("curve.mark"), mouseX, mouseY);
        } else if (arrowAt(mouseX, mouseY) != 0) {
            graphics.renderTooltip(font, say("trunk.next"), mouseX, mouseY);
        }
    }

    /** What a row's for; or, over what's picked in it, what that is, if there's more to say about it than its name does. */
    private Component about(BoxChoice choice, boolean picked) {
        if (picked) {
            switch (choice) {
                case WOOD, MODEL, KIND -> {
                    return Component.translatable("speaker.reikocars." + (choice == BoxChoice.WOOD ? "wood." + design.wood().name().toLowerCase(Locale.ROOT) : choice.key() + "." + design.get(choice)) + ".hint");
                }
                default -> {
                }
            }
        }
        return choice == BoxChoice.LIGHT && design.get(choice) != design.light() ? say("row.light.shut") : say("row." + label(choice) + ".hint");
    }

    /** What a row's called, by the end of its key. */
    private static String label(BoxChoice choice) {
        return choice == BoxChoice.LETTER_0 ? "letters" : choice.key();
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
            BoxWorkView.draw(graphics, font, work, making, holding, aimX, aimY, x0, y0, x1, y1);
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
        int y0 = topPos + VIEW_Y;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        frame();
        graphics.enableScissor(x0, y0, x1, y1);
        switch (tab) {
            case BOX -> drawBox(graphics, mouseX, mouseY, x0, y0, x1, y1);
            case TRUNK -> {
                graphics.fillGradient(x0, y0, x1, y1, 0xFF6F7A86, 0xFF49525C);
                trunk.draw(graphics, font, design, cornerAt(mouseX, mouseY));
                int arrow = arrowAt(mouseX, mouseY);
                graphics.fill(x0, y0, x1, y0 + 13, 0xA015181C);
                graphics.drawString(font, "<", x0 + 5, y0 + 3, arrow < 0 ? AMBER : PALE, false);
                graphics.drawString(font, ">", x1 - 10, y0 + 3, arrow > 0 ? AMBER : PALE, false);
                Component named = fit(trunk.name(), VIEW_WIDTH - 30);
                graphics.drawString(font, named, (x0 + x1 - font.width(named)) / 2, y0 + 3, trunk.isHere() ? 0xFFFFE27A : PALE, false);
            }
            case SOUND -> {
                graphics.fillGradient(x0, y0, x1, y1, 0xFF262B32, 0xFF15181C);
                curve.draw(graphics, font, design, untouched != null ? untouched : before.peek(), BoxTryout.hertz(), onMark(mouseX, mouseY));
                drawSounds(graphics, x0, y1);
            }
        }
        graphics.disableScissor();
        BoxPreset preset = BoxPreset.of(design);
        Component named = fit(preset == null ? say("own") : preset.displayName(), 90);
        graphics.drawString(font, named, x0 + 14 + (91 - font.width(named)) / 2, topPos + UNDER_Y + 3, LABEL_COLOR, false);
    }

    private void drawBox(GuiGraphics graphics, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        graphics.fillGradient(x0, y0, x1, y1, 0xFF9AA2AB, 0xFF4A5159);
        int thing = thingAt(mouseX, mouseY);
        view.draw(graphics, design, BoxTryout.cone() * 0.3F);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 290.0F);
        int culprit = design.isSound() ? -1 : design.culprit();
        graphics.drawManaged(() -> {
            if (!view.isFacing(design)) {
                return;
            }
            List<BoxThing> all = design.things();
            for (int i = 0; i < all.size(); i++) {
                boolean hidden = all.get(i).kind() == BoxThing.Kind.CONE && design.kind() == BoxTuning.BANDPASS && page == 1; // (they're in there, but there's no seeing them)
                if (i == thing || i == culprit || hidden) {
                    ring(graphics, all.get(i), i == culprit ? RED : i == thing ? AMBER : 0x90FFFFFF);
                }
            }
            if (dragged >= 0) {
                BoxThing.Kind kind = design.things().get(dragged).kind();
                if (!Float.isNaN(lineX)) {
                    Vector3f a = view.onScreen(design, kind, lineX, 0.0F);
                    Vector3f b = view.onScreen(design, kind, lineX, design.faceHigh());
                    Ink.line(graphics, a.x, a.y, b.x, b.y, 1.0F, 0xC06FD3FF);
                }
                if (!Float.isNaN(lineY)) {
                    Vector3f a = view.onScreen(design, kind, -design.across() / 2.0F, lineY);
                    Vector3f b = view.onScreen(design, kind, design.across() / 2.0F, lineY);
                    Ink.line(graphics, a.x, a.y, b.x, b.y, 1.0F, 0xC06FD3FF);
                }
            }
        });
        if (design.isArranged()) {
            Component tidy = say("tidy");
            int left = x1 - font.width(tidy) - 8;
            graphics.fill(left, y0 + 2, x1 - 2, y0 + 14, 0xB015181C);
            graphics.drawString(font, tidy, left + 3, y0 + 4, onTidy(mouseX, mouseY) ? AMBER : PALE, false);
        }
        graphics.pose().popPose();
    }

    /** A line round something that's on the front. */
    private void ring(GuiGraphics graphics, BoxThing thing, int color) {
        float[] half = thing.half(design);
        int sides = thing.kind().isRound(design) ? 28 : 4;
        Vector3f was = null;
        for (int i = 0; i <= sides; i++) {
            float x;
            float y;
            if (sides == 4) {
                x = (i % 4 == 0 || i % 4 == 3 ? -1.0F : 1.0F) * half[0];
                y = (i % 4 < 2 ? -1.0F : 1.0F) * half[1];
            } else {
                x = half[0] * Mth.cos(i * Mth.TWO_PI / sides);
                y = half[0] * Mth.sin(i * Mth.TWO_PI / sides);
            }
            Vector3f now = view.onScreen(design, thing.kind(), thing.x() + x, thing.y() + y);
            if (was != null) {
                Ink.line(graphics, was.x, was.y, now.x, now.y, 1.6F, color);
            }
            was = now;
        }
    }

    /** What it's like to listen to, in words, under the line. */
    private void drawSounds(GuiGraphics graphics, int x0, int y1) {
        BoxTuning sounds = design.tuning();
        Component says = Component.translatable("speaker.reikocars.sounds." + sounds.sounds());
        Component wrong = sounds.chuffs() > 0.25 ? say("curve.wind") : design.buzzes() > 0.25F ? say("curve.rattle") : sounds.bottoms ? say("curve.bottoms", sounds.watts) : null;
        graphics.drawString(font, fit(wrong == null ? say("curve.sounds", says) : says, 84), x0 + 5, y1 - 11, 0xFFFFE27A, false);
        if (wrong != null) {
            Component more = fit(wrong, 104);
            graphics.drawString(font, more, x0 + VIEW_WIDTH - 5 - font.width(more), y1 - 11, 0xFFFF9C8E, false);
        }
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        List<BoxChoice> rows = rows();
        int from = leftPos + VALUE_X;
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            BoxChoice choice = rows.get(i);
            int y = topPos + ROWS_Y + i * ROW;
            graphics.drawString(font, fit(say("row." + label(choice)), VALUE_X - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            if (choice == BoxChoice.LETTER_0) {
                continue;
            }
            int value = design.get(choice);
            graphics.fill(from, y, to, y + ROW - 1, picking == choice ? 0xFFFFFFFF : 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX < from + 10;
            boolean right = i == hovered && (mouseX >= to - 10 || !choice.isColor() && !left);
            graphics.drawString(font, "<", from + 3, y + 1, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 1, right ? 0xFF000000 : DIM, false);
            int swatch = choice.isColor() ? DashColor.values()[value].rgb : choice == BoxChoice.WOOD ? design.wood().rgb & 0xFFFFFF : -1;
            int start = from + 10;
            if (swatch != -1) {
                graphics.fill(start + 1, y + 2, start + 10, y + ROW - 3, 0xFF33373D);
                graphics.fill(start + 2, y + 3, start + 9, y + ROW - 4, 0xFF000000 | swatch);
                start += 11;
            }
            Component says = fit(choice == BoxChoice.PORT_WIDE ? opening() : choice.says(value), to - 10 - start);
            graphics.drawString(font, says, start + (to - 10 - start - font.width(says)) / 2, y + 1, 0xFF202020, false);
        }
    }

    /** How big a port is: across, or across and up. */
    private Component opening() {
        return design.is(BoxChoice.SLOT) ? say("slot", Math.round(design.portWide()), String.format(Locale.ROOT, "%.0f", design.portTall())) : say("round", Math.round(design.portWide()));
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

    /** How big it is, and what it'd do in a car; or why it can't be built like that. */
    private void drawFigures(GuiGraphics graphics) {
        int x = leftPos + ROWS_X;
        int y = topPos + FIGURES_Y;
        drawLine(graphics, say("figures.size", design.across(), design.high(), design.back(), Math.round(design.mass())), x, y, LABEL_COLOR);
        String wrong = design.wrong();
        if (wrong != null) {
            List<FormattedCharSequence> lines = font.split(say("wrong." + wrong), ROWS_WIDTH);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), x, y + 10 + i * 10, BAD, false);
            }
            return;
        }
        BoxTuning tuning = design.tuning();
        drawLine(graphics, tuning.kind == BoxTuning.SEALED ? say("figures.sealed", Math.round(design.air()), tuning.watts) : say("figures.tuned", Math.round(tuning.tuned), tuning.watts), x, y + 10, LABEL_COLOR);
        drawFeedback(graphics, x, y + 20, ROWS_WIDTH, 1);
    }

    private void drawLine(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, fit(text, ROWS_WIDTH), x, y, color, false);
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
        if (free && leftPos + ROWS_X - 4 - x > 40) {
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
        graphics.renderFakeItem(CustomPartItem.fresh(BoxLook.part(making)), 0, 0);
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
