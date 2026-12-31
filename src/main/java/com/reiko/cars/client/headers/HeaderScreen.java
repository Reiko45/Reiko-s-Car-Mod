package com.reiko.cars.client.headers;

import com.reiko.cars.client.EngineTryout;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.HeaderPipes;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.headers.HeaderFit;
import com.reiko.cars.headers.HeaderFlow;
import com.reiko.cars.headers.HeaderMenu;
import com.reiko.cars.headers.HeaderPlan;
import com.reiko.cars.headers.HeaderPlan.Point;
import com.reiko.cars.headers.HeaderRoute;
import com.reiko.cars.headers.HeaderRoute.Trouble;
import com.reiko.cars.headers.HeaderText;
import com.reiko.cars.headers.HeaderWork;
import com.reiko.cars.network.HeaderMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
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
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * The Header Bench's screen. First there are pipes to draw up, on an engine that can be turned round: each has two places on it to take hold of and pull about, and
 * next to that is what it'd do for the engine at every speed that turns at. Then it's made: the worst of the bends are pulled round in the bender, a little too far as they
 * spring back, and a bead's run along the seam with a torch.
 */
public final class HeaderScreen extends ShopScreenBase<HeaderMenu> {
    private static final int WIDTH = 380;
    private static final int HEIGHT = 222;
    private static final int BUTTONS_Y = HEIGHT - 26;
    private static final int COST_Y = HEIGHT - 47;
    private static final int TOP = 18;
    private static final int VIEW_X = 8;
    private static final int VIEW_WIDTH = 194;
    private static final int VIEW_HEIGHT = 119;
    private static final int UNDER_Y = TOP + VIEW_HEIGHT + 4;
    private static final int ROW = 13;
    private static final int ROWS_X = 208;
    private static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    private static final int CURVE_Y = TOP + 7 * ROW + 5;
    private static final int CURVE_HEIGHT = 44;
    private static final int FIGURES_Y = CURVE_Y + CURVE_HEIGHT + 4;
    /** What the curve goes up to and down to, as shares of what the engine makes. */
    private static final double MOST = 0.13;
    private static final double LEAST = -0.06;
    /** How many changes back can be undone; how far on the screen from a place to take hold of the mouse can be; and how much longer or shorter a button makes them, in inches. */
    private static final int BACK = 40;
    private static final float NEAR = 6.0F;
    private static final float SHORTEST = 9.0F;
    private static final float LONGEST = 46.0F;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    /** What each pipe's marks are colored, to tell them apart. */
    private static final int[] PIPES = {0xFFFFC857, 0xFF6EC6FF, 0xFF9BE07A, 0xFFFF9BC2, 0xFFC7A6FF, 0xFFFFAB76};

    /** The last that was drawn up and what engine for, for the next time; and whether what's made is signed. */
    @Nullable
    private static HeaderDesign last;
    private static String lastEngine = "engine_i4";
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    private enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** Something to pick: its name in the language file, what it's set to, going on to the next or back, and what there is to say about that. */
    private record Row(String key, Supplier<Component> value, IntConsumer step, Supplier<Component> about) {
    }

    /** What a design would do for an engine, which is only worked out once. */
    private record Known(HeaderDesign design, CustomPart engine, HeaderFlow flow, double redline) {
    }

    private HeaderDesign design;
    private CustomPart engine;
    private final List<CustomPart> engines = HeaderPipes.engines();
    private final Deque<HeaderDesign> before = new ArrayDeque<>();
    /** Finding which way pipes that long would go takes a moment: it's done on the side, for the plan that's here. */
    @Nullable
    private CompletableFuture<HeaderPlan> fitting;
    @Nullable
    private HeaderPlan fits;
    @Nullable
    private Known known;

    private Phase phase = Phase.DRAWING;
    @Nullable
    private HeaderWork work;
    private HeaderDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private final List<Row> rows = new ArrayList<>();

    private final HeaderView view = new HeaderView();
    private boolean turning;
    /** The place on a pipe that's being pulled about, as pipe * 2 + which, or -1; and where it was before that. */
    private int dragged = -1;
    private float[] from = new float[3];
    private double pulledX;
    private double pulledY;
    private float nearer;
    @Nullable
    private HeaderDesign untouched;

    /** Whether the button or the space bar's down, and how high the hand is, 0 to 1, while it's being made. */
    private boolean holding;
    private float aim = 0.5F;
    private double mouseWas = Double.NaN;
    private float pulledBefore;
    private float torchBefore;
    private int sinceBent = 99;

    private Button make;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button sign;
    private Button hear;
    private Button undo;
    private final List<Button> tools = new ArrayList<>();

    public HeaderScreen(HeaderMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof HeaderDesign headers ? headers : last != null ? last : HeaderDesign.PLAIN;
        engine = CustomParts.get(lastEngine);
        if (HeaderPipes.layout(engine) != design.layout()) {
            engine = engines.stream().filter(part -> HeaderPipes.layout(part) == design.layout()).findFirst().orElseThrow();
        }
        making = design;
        seen = menu.times();
        rows.add(new Row("engine", () -> engine.displayName(), this::engine, () -> say("row.engine.about", HeaderText.revs(tried().redline))));
        rows.add(new Row("goes_to", () -> say(design.plan().turbo() ? "turbo" : "exhaust"), by -> preset(design.plan().turbo() ? HeaderDesign.Preset.EVERYDAY : HeaderDesign.Preset.TURBO),
                () -> say(design.plan().turbo() ? "turbo.hint" : "exhaust.hint")));
        rows.add(new Row("tube", () -> say("inches", HeaderText.tube(design.plan())), by -> plan(design.plan().withTube(Mth.clamp(design.plan().tube() + by, 0, HeaderPlan.WIDEST))),
                () -> say("row.tube.about", HeaderText.revs(tried().flow.breathes))));
        rows.add(new Row("joined", () -> say(design.plan().pairs() ? "pairs" : "all"), by -> {
            if (design.layout().canPair()) {
                plan(design.plan().withPairs(!design.plan().pairs()));
            } else {
                showFeedback(say("no_pairs"), false);
            }
        }, () -> say(design.plan().pairs() ? "pairs.hint" : "all.hint")));
        rows.add(new Row("collector", () -> say("collector." + design.plan().collector()), by -> plan(design.plan().withCollector(Mth.clamp(design.plan().collector() + by, 0, HeaderPlan.LONGEST))),
                () -> say("collector." + design.plan().collector() + ".hint")));
        rows.add(new Row("metal", () -> design.metal().displayName(), by -> change(design.withMetal(next(HeaderDesign.Metal.values(), design.metal(), by))), () -> about("metal", design.metal())));
        rows.add(new Row("finish", () -> design.finish().displayName(), by -> change(design.withFinish(next(HeaderDesign.Finish.values(), design.finish(), by))), () -> about("finish", design.finish())));
    }

    private static Component about(String what, Enum<?> which) {
        return Component.translatable("headers.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT) + ".hint");
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.headers." + key, with);
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    // ---- drawing it up ----

    /** What's drawn up does for the engine it's for. */
    private Known tried() {
        if (known == null || known.design != design || known.engine != engine) {
            double rpm = engine.stat("rpm", 6000.0F);
            known = new Known(design, engine, design.flow(engine.stat("litres", 2.0F), rpm), rpm * 1.1);
        }
        return known;
    }

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(HeaderDesign to) {
        if (to.equals(design)) {
            return;
        }
        before.push(design);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(HeaderDesign to) {
        fitting = null;
        design = to;
        if (HeaderPipes.layout(engine) != design.layout()) {
            engine = engines.stream().filter(part -> HeaderPipes.layout(part) == design.layout()).findFirst().orElseThrow();
        }
        if (make != null) {
            refresh();
        }
    }

    /** The same pipes but wider, or joined another way: if that puts them in each other's way, they're moved over for it. */
    private void plan(HeaderPlan plan) {
        if (plan.equals(design.plan())) {
            return;
        }
        float length = design.route().length();
        change(design.withPlan(plan));
        if (!design.isSound()) {
            fit(length, false);
        }
    }

    private void engine(int by) {
        CustomPart to = engines.get(Math.floorMod(engines.indexOf(engine) + by, engines.size()));
        HeaderDesign.Preset bent = preset();
        engine = to;
        if (HeaderPipes.layout(to) != design.layout() && bent == null) {
            bent = design.plan().turbo() ? HeaderDesign.Preset.TURBO : HeaderDesign.Preset.EVERYDAY;
        }
        if (bent != null) {
            change(HeaderPipes.ready(bent, to).withMetal(design.metal()).withFinish(design.finish()));
        }
    }

    /** Which of the ready ones its pipes are bent as, or null. */
    @Nullable
    private HeaderDesign.Preset preset() {
        for (HeaderDesign.Preset preset : HeaderDesign.Preset.values()) {
            if (preset.of(design.layout()).plan().equals(design.plan()) || HeaderPipes.ready(preset, engine).plan().equals(design.plan())) {
                return preset;
            }
        }
        return null;
    }

    private void preset(HeaderDesign.Preset preset) {
        change(HeaderPipes.ready(preset, engine));
    }

    private void preset(int by) {
        HeaderDesign.Preset now = preset();
        preset(now == null ? HeaderDesign.Preset.values()[by > 0 ? 0 : HeaderDesign.Preset.values().length - 1] : next(HeaderDesign.Preset.values(), now, by));
    }

    /** Looks for a way round for pipes {@code inches} long; if they {@code differ} now, by as much as they do. */
    private void fit(float inches, boolean differ) {
        HeaderPlan plan = design.plan();
        HeaderRoute route = design.route();
        float wants = Mth.clamp(inches, SHORTEST, LONGEST);
        float[] more = null;
        if (differ && route.spread() > 1.0F) {
            more = new float[route.pipes.size()];
            for (int i = 0; i < more.length; i++) {
                more[i] = route.pipes.get(i).length() - route.length();
            }
        }
        float[] by = more;
        fits = plan;
        fitting = CompletableFuture.supplyAsync(() -> HeaderFit.fit(plan, wants, by), Util.backgroundExecutor());
        refresh();
    }

    /** Takes what's been found, once it has. */
    private void fitted() {
        if (fitting == null || !fitting.isDone()) {
            return;
        }
        HeaderPlan found = fitting.isCompletedExceptionally() ? null : fitting.join();
        boolean wanted = fits != null && fits.equals(design.plan());
        fitting = null;
        if (wanted && found != null) {
            if (!HeaderDesign.route(found).isSound()) {
                showFeedback(say("no_room"), false);
            }
            change(design.withPlan(found));
        }
        refresh();
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void paste(@Nullable String text) {
        HeaderDesign shared = HeaderDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
        } else {
            change(shared);
            showFeedback(say("pasted"), true);
        }
    }

    private void hear() {
        if (EngineTryout.isGoing()) {
            EngineTryout.stop();
            return;
        }
        HeaderPipes.Tried tried = HeaderPipes.tried(engine, design);
        if (tried.note().voice != null) {
            EngineTryout.start(tried.note().voice, tried.note().loudness, Vec3.atCenterOf(menu.pos()));
        }
    }

    // ---- buttons ----

    private Button button(Component text, Runnable does, int x, int y, int wide, int tall) {
        return addRenderableWidget(Button.builder(text, button -> does.run()).bounds(leftPos + x, topPos + y, wide, tall).build());
    }

    private void tool(Component text, String hint, Runnable does, int x, int wide) {
        Button button = button(text, does, x, UNDER_Y, wide, 15);
        button.setTooltip(Tooltip.create(say(hint)));
        tools.add(button);
    }

    @Override
    protected void init() {
        super.init();
        make = button(say("make"), this::start, 8, BUTTONS_Y, 92, 18);
        sign = button(Component.empty(), () -> {
            signed = !signed;
            showSign();
        }, 102, BUTTONS_Y, 74, 18);
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        hear = button(say("hear"), this::hear, 178, BUTTONS_Y, 74, 18);
        hear.setTooltip(Tooltip.create(say("hear.hint")));
        copy = button(say("copy"), () -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(say("copied"), true);
        }, WIDTH - 114, BUTTONS_Y, 52, 18);
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = button(say("paste"), () -> paste(minecraft.keyboardHandler.getClipboard()), WIDTH - 60, BUTTONS_Y, 52, 18);
        again = button(say("again"), this::start, 8, BUTTONS_Y, 120, 18);
        back = button(say("back"), () -> phase(Phase.DRAWING), WIDTH - 128, BUTTONS_Y, 120, 18);
        leave = button(say("leave"), this::leave, WIDTH - 98, BUTTONS_Y, 90, 18);
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 81, 13);
        tool(say("shorter"), "shorter.hint", () -> fit(design.route().length() - 1.0F, true), VIEW_X + 97, 13);
        tool(say("longer"), "longer.hint", () -> fit(design.route().length() + 1.0F, true), VIEW_X + 111, 13);
        tool(say("even"), "even.hint", () -> fit(design.route().length(), false), VIEW_X + 126, 34);
        tool(say("undo"), "undo.hint", this::undo, VIEW_X + 161, 16);
        undo = tools.getLast();
        tool(say("look"), "look.hint", view::next, VIEW_X + 178, 16);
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
        make.visible = sign.visible = hear.visible = copy.visible = paste.visible = drawing;
        tools.forEach(button -> button.visible = drawing);
        boolean still = fitting == null && dragged < 0;
        make.active = still && menu.canMake(design);
        tools.forEach(button -> button.active = still || button == tools.getLast());
        undo.active = still && !before.isEmpty();
        hear.setMessage(say(EngineTryout.isGoing() ? "hush" : "hear"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
    }

    private static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        EngineTryout.stop();
        making = design;
        work = new HeaderWork(making);
        trace.reset();
        told = false;
        seen = menu.times();
        pulledBefore = 0.0F;
        torchBefore = 0.5F;
        sinceBent = 99;
        mouseWas = Double.NaN;
        clearFeedback();
        send(HeaderMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        Vec3 at = Vec3.atCenterOf(menu.pos());
        minecraft.getSoundManager().play(new WheelSound(ModSounds.HEADER_BEND.get(), at, () -> !isGoing() || work.stage() != HeaderWork.Stage.BEND ? -1.0 : holding && !work.isPaused() ? 0.6 : 0.02,
                () -> 0.86 + 0.5 * work.pulled() / HeaderWork.FURTHEST, () -> { }));
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new HeaderMakingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(HeaderMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        HeaderWork.Stage stage = work.stage();
        int bent = work.bent();
        int holes = work.holes();
        pulledBefore = work.pulled();
        torchBefore = work.torch();
        int input = HeaderWork.input(holding, aim);
        work.step(input);
        trace.write(input);
        sinceBent++;
        if (work.bent() > bent) {
            sinceBent = 0;
            pulledBefore = 0.0F;
            boolean good = Math.abs(work.missed(bent)) < 1.6F;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.HEADER_CLUNK.get(), good ? 1.08F : 0.86F, 0.6F));
            holding = false;
        }
        if (work.holes() > holes) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.HEADER_BURN.get(), 1.0F, 0.7F));
        }
        if (work.stage() != stage && work.stage() == HeaderWork.Stage.WELD) {
            minecraft.getSoundManager().play(new WheelSound(ModSounds.HEADER_TORCH.get(), Vec3.atCenterOf(menu.pos()), () -> !isGoing() || work.stage() != HeaderWork.Stage.WELD ? -1.0
                    : holding ? 0.6 : 0.05, () -> 0.9 + 0.25 * work.heat(), () -> { }));
        }
        if (work.isUsed() && !told) {
            told = true;
            send(HeaderMakingPayload.USED, new byte[0]);
            refresh();
        }
        if (work.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(HeaderMakingPayload.DONE, trace.toByteArray());
        waiting = Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        EngineTryout.tick();
        fitted();
        if (phase == Phase.MAKING) {
            step();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                phase(Phase.DONE);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F));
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
        EngineTryout.stop();
        last = design;
        lastEngine = engine.id();
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public HeaderWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up on {@code engine}, looks at it from somewhere else, or puts the hand where it'd be, with the button down or not.

    public void show(HeaderDesign design, CustomPart engine) {
        this.engine = engine;
        set(design);
        before.clear();
    }

    public HeaderDesign design() {
        return design;
    }

    /** Where on the screen the dot numbered {@code place} is. */
    public float[] dot(int place) {
        frame();
        Vector3f on = view.onScreen(design.route().point(place / HeaderPlan.EACH, place % HeaderPlan.EACH));
        return new float[] {on.x, on.y};
    }

    public void look(float yaw, float pitch) {
        view.look(yaw, pitch);
    }

    public void hand(boolean down, float high) {
        holding = down;
        aim = high;
    }

    // ---- the mouse and the keys ----

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - ROWS_X;
        int i = Mth.floor((mouseY - topPos - TOP) / ROW);
        return phase != Phase.DRAWING || x < 0 || x >= ROWS_WIDTH || i < 0 || i >= rows.size() ? -1 : i;
    }

    /** Where what a row's set to starts: its arrow back's there. */
    private static int valueX() {
        return ROWS_X + 52;
    }

    private boolean over(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    private boolean overView(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, VIEW_X, TOP, VIEW_WIDTH, VIEW_HEIGHT);
    }

    private void frame() {
        view.frame(design.layout(), design.route(), leftPos + VIEW_X + 4, topPos + TOP + 4, leftPos + VIEW_X + VIEW_WIDTH - 4, topPos + TOP + VIEW_HEIGHT - 4);
    }

    /** The place on a pipe that's under the mouse, as pipe * 2 + which: the nearest to it, or to whoever's looking; or -1. */
    private int placeAt(double mouseX, double mouseY) {
        if (dragged >= 0) {
            return dragged;
        }
        if (!overView(mouseX, mouseY) || fitting != null) {
            return -1;
        }
        frame();
        int out = -1;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < design.layout().pipes * HeaderPlan.EACH; i++) {
            Vector3f on = view.onScreen(design.route().point(i / HeaderPlan.EACH, i % HeaderPlan.EACH));
            float far = (float) Math.hypot(on.x - mouseX, on.y - mouseY);
            float worse = far - on.z * 0.01F;
            if (far < NEAR && worse < best) {
                best = worse;
                out = i;
            }
        }
        return out;
    }

    private void drag(double mouseX, double mouseY) {
        frame();
        float[] to = view.moved(from, mouseX - pulledX, mouseY - pulledY, nearer);
        HeaderPlan plan = design.plan().with(dragged / HeaderPlan.EACH, dragged % HeaderPlan.EACH, Point.at(to[0], to[1], to[2]));
        if (!plan.equals(design.plan())) {
            design = design.withPlan(plan);
        }
    }

    private void letGo() {
        if (dragged >= 0) {
            dragged = -1;
            HeaderDesign now = design;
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
            return true;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            boolean left = mouseX - leftPos >= valueX() && mouseX - leftPos < valueX() + 10;
            if (fitting == null) {
                rows.get(row).step.accept(button == 1 || left ? -1 : 1);
                click();
                refresh();
            }
            return true;
        }
        if (overView(mouseX, mouseY) && button <= 1) {
            int place = button == 0 ? placeAt(mouseX, mouseY) : -1;
            if (place >= 0) {
                dragged = place;
                from = design.route().point(place / HeaderPlan.EACH, place % HeaderPlan.EACH);
                pulledX = mouseX;
                pulledY = mouseY;
                nearer = 0.0F;
                untouched = design;
            } else {
                turning = true;
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragged >= 0) {
            drag(mouseX, mouseY);
            return true;
        }
        if (turning) {
            view.turn((float) dragX * 1.1F, (float) dragY * 0.9F);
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
        if (row >= 0 && scrollY != 0.0 && fitting == null) {
            rows.get(row).step.accept(scrollY > 0.0 ? 1 : -1);
            refresh();
            return true;
        }
        if (dragged >= 0) { // (towards whoever's looking, or away)
            nearer += (float) scrollY * 0.25F;
            drag(mouseX, mouseY);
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
            if (key == GLFW.GLFW_KEY_SPACE) {
                holding = true;
                return true;
            }
            if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
                aim = Mth.clamp(aim + (key == GLFW.GLFW_KEY_UP ? 0.035F : -0.035F), 0.0F, 1.0F);
                return true;
            }
        } else if (phase == Phase.DRAWING && key == GLFW.GLFW_KEY_Z && hasControlDown() && undo.active) {
            undo();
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

    private boolean overCurve(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, ROWS_X, CURVE_Y, ROWS_WIDTH, CURVE_HEIGHT);
    }

    private double revsAt(double mouseX) {
        return Mth.clamp((mouseX - leftPos - ROWS_X) / ROWS_WIDTH, 0.0, 1.0) * tried().redline;
    }

    private static String percent(double share) {
        return String.format(Locale.ROOT, "%+.1f%%", share * 100.0);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            Row of = rows.get(row);
            graphics.renderTooltip(font, font.split(mouseX - leftPos < valueX() ? say("row." + of.key + ".hint") : of.about.get(), 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || dragged >= 0 || turning) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        int place = placeAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design.materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (place >= 0) {
            int pipe = place / HeaderPlan.EACH;
            HeaderRoute.Pipe is = design.route().pipes.get(pipe);
            Trouble trouble = design.route().troubles()[pipe];
            List<Component> lines = new ArrayList<>();
            lines.add(say("pipe", pipe + 1, HeaderText.inches(is.length()), Math.round(is.bend())));
            lines.add((trouble == null ? say("pipe.hint") : trouble(trouble)).copy().withStyle(trouble == null ? ChatFormatting.GRAY : ChatFormatting.RED));
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else if (overCurve(mouseX, mouseY)) {
            double rpm = revsAt(mouseX);
            graphics.renderComponentTooltip(font, List.of(say("curve.at", HeaderText.revs(rpm), percent(tried().flow.gain(rpm))),
                    say("curve.tuned", HeaderText.revs(tried().flow.tuned)).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }

    private static Component trouble(Trouble trouble) {
        return say("trouble." + trouble.name().toLowerCase(Locale.ROOT));
    }

    private static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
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
            drawCurve(graphics, mouseX, mouseY);
            drawFigures(graphics);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + TOP;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        if (work.stage() == HeaderWork.Stage.BEND) {
            drawBender(graphics, partialTick, x0, y0, x1, y1);
        } else {
            drawTorch(graphics, partialTick, mouseY, x0, y0, x1, y1);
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
        if (phase == Phase.DRAWING) {
            drawFeedback(graphics, 8, UNDER_Y + 18, VIEW_WIDTH, 2);
        }
    }

    // ---- drawing it up ----

    private void drawView(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF6F7985, 0xFF343A42);
        frame();
        int place = placeAt(mouseX, mouseY);
        HeaderRoute route = design.route();
        Trouble[] troubles = route.troubles();
        graphics.enableScissor(x0, y0, x1, y1);
        view.engine(graphics, CustomParts.get("engine_" + design.layout().family), 0.78F);
        if (dragged < 0) {
            view.headers(graphics, CustomParts.get(HeaderDesign.PART).with(design));
        }
        float r = design.plan().radius();
        for (int i = 0; i < route.pipes.size(); i++) {
            boolean held = place >= 0 && place / HeaderPlan.EACH == i;
            if (troubles[i] != null) {
                view.pipe(graphics, route.pipes.get(i), r * 1.06F, held ? 0xFFFF9A8C : 0xFFE0503F);
            } else if (dragged >= 0 || held) {
                view.pipe(graphics, route.pipes.get(i), r * (dragged >= 0 ? 1.0F : 1.06F), held ? PIPES[i % PIPES.length] : 0xFFB9C0C8);
            }
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 290.0F);
        graphics.drawManaged(() -> {
            for (int i = 0; i < route.pipes.size() * HeaderPlan.EACH; i++) {
                int pipe = i / HeaderPlan.EACH;
                Vector3f on = view.onScreen(route.point(pipe, i % HeaderPlan.EACH));
                float big = i == place ? 4.2F : 2.8F;
                Vector3f pulls = nearest(route.pipes.get(pipe), on);
                if (Math.hypot(pulls.x - on.x, pulls.y - on.y) > 5.0) { // (a gentle bend cuts its corner, and that's where it's held)
                    com.reiko.cars.client.machining.Ink.line(graphics, on.x, on.y, pulls.x, pulls.y, 0.6F, 0xFF000000 | (troubles[pipe] != null ? RED : PIPES[pipe % PIPES.length]));
                }
                Ink.disc(graphics, on.x, on.y, big + 1.0F, 0xFF15181C);
                Ink.disc(graphics, on.x, on.y, big, troubles[pipe] != null ? RED : PIPES[pipe % PIPES.length]);
                if (i == place) {
                    Ink.disc(graphics, on.x, on.y, 1.4F, 0xFF15181C);
                }
            }
        });
        if (fitting != null) {
            Component busy = say("fitting");
            int wide = font.width(busy);
            graphics.fill((x0 + x1 - wide) / 2 - 5, (y0 + y1) / 2 - 7, (x0 + x1 + wide) / 2 + 5, (y0 + y1) / 2 + 7, 0xE0181B20);
            graphics.drawString(font, busy, (x0 + x1 - wide) / 2, (y0 + y1) / 2 - 4, PALE, false);
        } else if (dragged >= 0) {
            HeaderRoute.Pipe pipe = route.pipes.get(dragged / HeaderPlan.EACH);
            Component now = troubles[dragged / HeaderPlan.EACH] != null ? trouble(troubles[dragged / HeaderPlan.EACH])
                    : say("pipe", dragged / HeaderPlan.EACH + 1, HeaderText.inches(pipe.length()), Math.round(pipe.bend()));
            graphics.fill(x0, y1 - 13, x1, y1, 0xC8101418);
            graphics.drawString(font, fit(now, VIEW_WIDTH - 8), x0 + 4, y1 - 10, troubles[dragged / HeaderPlan.EACH] != null ? RED : PALE, false);
        }
        graphics.pose().popPose();
        graphics.disableScissor();
        HeaderDesign.Preset preset = preset();
        Component named = fit(preset == null ? say("own") : preset.displayName(), 64);
        graphics.drawString(font, named, x0 + 14 + (66 - font.width(named)) / 2, topPos + UNDER_Y + 4, LABEL_COLOR, false);
    }

    /** Where on the screen {@code pipe} comes nearest to {@code on}. */
    private Vector3f nearest(HeaderRoute.Pipe pipe, Vector3f on) {
        Vector3f best = on;
        double least = Double.MAX_VALUE;
        for (float[] each : pipe.way()) {
            Vector3f at = view.onScreen(each);
            double far = Math.hypot(at.x - on.x, at.y - on.y);
            if (far < least) {
                least = far;
                best = at;
            }
        }
        return best;
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        int from = leftPos + valueX();
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = topPos + TOP + i * ROW;
            graphics.drawString(font, fit(say("row." + row.key), valueX() - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX < from + 10;
            graphics.drawString(font, "<", from + 3, y + 2, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 2, i == hovered && !left ? 0xFF000000 : DIM, false);
            Component value = fit(row.value.get(), to - from - 20);
            graphics.drawString(font, value, from + (to - from - font.width(value)) / 2, y + 2, 0xFF202020, false);
        }
    }

    /** What it adds to what the engine makes, or takes from it, at every speed that turns at. */
    private void drawCurve(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + ROWS_X;
        int y0 = topPos + CURVE_Y;
        int x1 = x0 + ROWS_WIDTH;
        int y1 = y0 + CURVE_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1B1E23);
        Known now = tried();
        double tall = CURVE_HEIGHT / (MOST - LEAST);
        int none = y0 + (int) Math.round(MOST * tall);
        for (int rpm = 1000; rpm < now.redline; rpm += now.redline > 4000.0 ? 1000 : 500) {
            int x = x0 + (int) Math.round(rpm / now.redline * ROWS_WIDTH);
            graphics.fill(x, y0, x + 1, y1, 0xFF2A2F37);
        }
        for (int x = x0; x < x1; x += 4) {
            graphics.fill(x, y0 + (int) Math.round((MOST - 0.1) * tall), x + 1, y0 + (int) Math.round((MOST - 0.1) * tall) + 1, 0xFF4A525D);
        }
        int before = -1;
        for (int i = 0; i < ROWS_WIDTH; i++) {
            double gain = now.flow.gain((i + 0.5) / ROWS_WIDTH * now.redline);
            int y = Mth.clamp(y0 + (int) Math.round((MOST - gain) * tall), y0, y1 - 1);
            graphics.fill(x0 + i, Math.min(y, none), x0 + i + 1, Math.max(y, none), gain >= 0.0 ? 0x405BC37B : 0x50D9694F);
            graphics.fill(x0 + i, before < 0 ? y : Math.min(y, before), x0 + i + 1, (before < 0 ? y : Math.max(y, before)) + 1, gain >= 0.0 ? GREEN : RED);
            before = y;
        }
        graphics.fill(x0, none, x1, none + 1, 0xFF7C8693);
        int tuned = x0 + (int) Math.round(now.flow.tuned / now.redline * ROWS_WIDTH);
        if (tuned < x1) {
            for (int y = y0 + 1; y < y1; y += 3) {
                graphics.fill(tuned, y, tuned + 1, y + 2, AMBER);
            }
        }
        graphics.drawString(font, "+10%", x0 + 2, y0 + (int) Math.round((MOST - 0.1) * tall) + 2, 0xFF66707C, false);
        if (overCurve(mouseX, mouseY)) {
            graphics.fill(mouseX, y0, mouseX + 1, y1, 0xC0FFFFFF);
        }
    }

    /** How long they are and how alike, and what they come to; or whatever's wrong with them. */
    private void drawFigures(GuiGraphics graphics) {
        HeaderRoute route = design.route();
        int x = leftPos + ROWS_X;
        int y = topPos + FIGURES_Y;
        graphics.drawString(font, fit(say(route.spread() < HeaderMenu.EVEN ? "figures.even" : "figures.length", HeaderText.inches(route.length()), HeaderText.inches(route.spread())), ROWS_WIDTH), x, y, LABEL_COLOR,
                false);
        Trouble[] troubles = route.troubles();
        for (int i = 0; i < troubles.length; i++) {
            if (troubles[i] != null) {
                graphics.drawString(font, fit(say("figures.trouble", i + 1, trouble(troubles[i])), ROWS_WIDTH), x, y + 10, BAD, false);
                return;
            }
        }
        double[] best = tried().flow.best(tried().redline);
        graphics.drawString(font, fit(say("figures.best", percent(best[0]), HeaderText.revs(best[1]), HeaderText.inches(design.mass())), ROWS_WIDTH), x, y + 10, LABEL_COLOR, false);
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

    // ---- making it ----

    /** A line or two of help along the bottom of the view. */
    private void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private void heading(GuiGraphics graphics, Component text, Component done, int x0, int y0, int x1) {
        graphics.drawString(font, text, x0 + 8, y0 + 6, PALE, false);
        graphics.drawString(font, done, x1 - 8 - font.width(done), y0 + 6, MUTED_ON_DARK, false);
    }

    private int metal(float by) {
        return 0xFF000000 | Ink.shade(0xFF000000 | making.metal().color, by);
    }

    /** A pipe seen from its side, from (x0, y0) to (x1, y1), with the light on the top of it. */
    private void rod(GuiGraphics graphics, float x0, float y0, float x1, float y1, float half, boolean over) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float long_ = (float) Math.hypot(dx, dy);
        float nx = -dy / long_ * (over ? 1.0F : -1.0F);
        float ny = dx / long_ * (over ? 1.0F : -1.0F);
        float[] lights = {0.42F, 0.72F, 1.0F, 1.22F, 0.98F, 0.7F};
        for (int i = 0; i < lights.length; i++) {
            float at = half * (1.0F - (i + 0.5F) / lights.length * 2.0F);
            Ink.line(graphics, x0 + nx * at, y0 + ny * at, x1 + nx * at, y1 + ny * at, half * 2.0F / lights.length + 0.5F, metal(lights[i]));
        }
    }

    /** The bender from above: a pipe with one end held, going round the former as far as the lever's pulled. */
    private void drawBender(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        heading(graphics, say("stage.bend"), say("marks", Math.min(work.bent() + 1, work.bends()), work.bends()), x0, y0, x1);
        // (For a moment after it's let go, the one that's just been done is still there to look at.)
        boolean shown = sinceBent < 12 && work.bent() > 0;
        float mark = shown ? work.mark(work.bent() - 1) : work.mark();
        float now = shown ? mark + work.missed(work.bent() - 1) : Mth.lerp(partialTick, Math.min(pulledBefore, work.pulled()), work.pulled());
        float half = 4.0F + 0.55F * design.plan().tube();
        float big = 24.0F + half;
        float cx = (x0 + x1) / 2.0F - 30.0F;
        float cy = (y0 + y1) / 2.0F + 2.0F;
        float far = 66.0F;
        graphics.drawManaged(() -> {
            // The table it's bolted to, with the degrees on it.
            Ink.disc(graphics, cx, cy, 72.0F, 0xFF20242A);
            Ink.arc(graphics, cx, cy, 70.5F, 72.0F, 0.0F, 1.0F, 0xFF4B535E);
            for (int d = 0; d <= 180; d += 15) {
                float a = turn(d);
                float in = d % 45 == 0 ? 63.0F : 67.0F;
                Ink.line(graphics, cx + Mth.cos(a) * in, cy + Mth.sin(a) * in, cx + Mth.cos(a) * 70.0F, cy + Mth.sin(a) * 70.0F, 1.0F, 0xFF66707C);
            }
            // Where it should end up, and what's near enough.
            float to = turn(mark);
            for (float off = -1.6F; off <= 1.61F; off += 0.4F) {
                float a = turn(mark + off);
                Ink.line(graphics, cx + Mth.cos(a) * (big + 6.0F), cy + Mth.sin(a) * (big + 6.0F), cx + Mth.cos(a) * 71.0F, cy + Mth.sin(a) * 71.0F, 1.2F, 0x603F8A56);
            }
            Ink.line(graphics, cx + Mth.cos(to) * 14.0F, cy + Mth.sin(to) * 14.0F, cx + Mth.cos(to) * 77.0F, cy + Mth.sin(to) * 77.0F, 1.2F, GREEN);
            // The pipe: straight in from the left over the top of the former, round that, and off straight again.
            float lead = turn(0.0F);
            float mid = big;
            float ax = cx + Mth.cos(lead) * mid;
            float ay = cy + Mth.sin(lead) * mid;
            rod(graphics, ax - 150.0F, ay, ax, ay, half, true);
            int steps = Math.max(1, (int) (now / 6.0F));
            for (int i = 0; i < steps; i++) {
                float a = turn(now * i / steps);
                float b = turn(now * (i + 1) / steps + 0.6F);
                rod(graphics, cx + Mth.cos(a) * mid, cy + Mth.sin(a) * mid, cx + Mth.cos(b) * mid, cy + Mth.sin(b) * mid, half, true);
            }
            float end = turn(now);
            float ex = cx + Mth.cos(end) * mid;
            float ey = cy + Mth.sin(end) * mid;
            float wx = -Mth.sin(end);
            float wy = Mth.cos(end);
            rod(graphics, ex, ey, ex + wx * far, ey + wy * far, half, true);
            Ink.line(graphics, ex + wx * far, ey + wy * far, ex + wx * (far + 1.0F), ey + wy * (far + 1.0F), half * 2.0F, 0xFF15181C);
            // The former, and the block that holds the end that stays.
            Ink.disc(graphics, cx, cy, big - half - 0.5F, 0xFF3B4550);
            Ink.disc(graphics, cx, cy, big - half - 3.0F, 0xFF59616C);
            Ink.disc(graphics, cx, cy, 5.0F, 0xFF23272D);
            Ink.patch(graphics, ax - 46.0F, ay - half - 7.0F, ax - 14.0F, ay - half - 7.0F, ax - 14.0F, ay - half, ax - 46.0F, ay - half, 0xFF59616C);
            // The roller that pulls it round, on the end of its lever.
            float rx = cx + Mth.cos(end) * (mid + half + 5.0F) + wx * 9.0F;
            float ry = cy + Mth.sin(end) * (mid + half + 5.0F) + wy * 9.0F;
            Ink.line(graphics, cx, cy, rx, ry, 4.0F, 0xFFC7514A);
            Ink.line(graphics, rx, ry, rx + Mth.cos(end) * 44.0F, ry + Mth.sin(end) * 44.0F, 4.0F, 0xFFC7514A);
            Ink.disc(graphics, rx + Mth.cos(end) * 44.0F, ry + Mth.sin(end) * 44.0F, 3.4F, 0xFF23272D);
            Ink.disc(graphics, rx, ry, 5.0F, 0xFF8D949E);
            Ink.disc(graphics, rx, ry, 1.6F, 0xFF23272D);
        });
        // What the pointer says, big enough to read while pulling.
        int left = x1 - 104;
        int top = y0 + 26;
        int off = Math.round((now - mark) * 10.0F);
        int color = shown ? Math.abs(off) <= 16 ? GREEN : off > 0 ? RED : AMBER : PALE;
        graphics.fill(left, top, x1 - 10, top + 62, 0xFF101317);
        graphics.drawString(font, say("bend.wanted"), left + 6, top + 6, MUTED_ON_DARK, false);
        graphics.drawString(font, say("degrees", Math.round(mark)), left + 6, top + 17, GREEN, false);
        graphics.drawString(font, say(shown ? "bend.is" : "bend.now"), left + 6, top + 33, MUTED_ON_DARK, false);
        graphics.pose().pushPose();
        graphics.pose().translate(left + 6, top + 44, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, say("degrees", String.format(Locale.ROOT, "%.1f", now)), 0, 0, color, false);
        graphics.pose().popPose();
        for (int i = 0; i < work.bends(); i++) { // a dot for each there is to do
            int x = left + 4 + i * 12;
            float missed = i < work.bent() ? Math.abs(work.missed(i)) : 0.0F;
            graphics.fill(x, top + 70, x + 8, top + 78, i >= work.bent() ? 0xFF3A414B : missed < 1.6F ? 0xFF4FBF6B : missed < 5.0F ? AMBER : RED);
        }
        if (phase == Phase.MAKING) {
            String what = shown ? Math.abs(off) <= 16 ? "bend_good" : off > 0 ? "bend_over" : "bend_under" : holding || work.pulls() > 0 && now > mark - HeaderWork.SHORT ? now > mark ? "bend_past" : "bending" : work.pulls() > 0 ? "bend_more" : "bend";
            Component text = say("say." + what, Math.round(making.metal().springs * 1000.0F) / 10.0F);
            caption(graphics, text, x0, x1, y1, switch (what) {
                case "bend_good" -> GREEN;
                case "bend_over" -> RED;
                case "bend_under", "bend_more" -> AMBER;
                default -> PALE;
            });
        }
    }

    /** Which way a point on the former is, that far round from where the pipe comes on to it at the top. */
    private static float turn(float degrees) {
        return (degrees - 90.0F) * Mth.DEG_TO_RAD;
    }

    /** The seam between the pipes and what they're joined up in, laid out flat, with the torch going along it. */
    private void drawTorch(GuiGraphics graphics, float partialTick, int mouseY, int x0, int y0, int x1, int y1) {
        int left = x0 + 12;
        int right = x1 - 40;
        int high = y0 + 24;
        int low = y1 - 28;
        int wide = right - left;
        int tall = low - high;
        if (phase == Phase.MAKING && mouseY != mouseWas) {
            // (Whoever'd rather use the arrow keys can: it only follows the mouse when that moves.)
            if (!Double.isNaN(mouseWas)) {
                aim = Mth.clamp((float) (low - mouseY) / tall, 0.0F, 1.0F);
            }
            mouseWas = mouseY;
        }
        heading(graphics, say("stage.weld"), say("percent", work.run() * 100 / HeaderWork.SEAM), x0, y0, x1);
        // The pipes above, side by side, and the collector below.
        int pipes = making.layout().pipes;
        for (int i = 0; i < wide; i++) {
            float at = (i + 0.5F) / wide;
            int seam = low - Math.round(work.seam(at) * tall);
            float in = (at * pipes) % 1.0F * 2.0F - 1.0F;
            float light = 0.42F + 0.68F * (float) Math.sqrt(Math.max(0.0F, 1.0F - in * in));
            graphics.fillGradient(left + i, high, left + i + 1, seam, metal(light * 0.75F), metal(light));
            graphics.fillGradient(left + i, seam, left + i + 1, low, metal(0.86F), metal(0.4F));
            graphics.fill(left + i, seam, left + i + 1, seam + 1, 0xFF15181C);
        }
        // What's been laid so far: like coins that have fallen over, one on the next.
        int run = work.run();
        graphics.drawManaged(() -> {
            for (int i = 0; i < run; i += 2) {
                float x = left + (i + 0.5F) / HeaderWork.SEAM * wide;
                float y = low - work.bead(i) * tall;
                float heat = work.heat(i);
                float easy = work.easy();
                float fresh = Mth.clamp(1.0F - (run - i) / 16.0F, 0.0F, 1.0F) * heat;
                int cooled = heat > HeaderWork.RIGHT + easy ? 0xFF6F6A86 : heat < HeaderWork.RIGHT - easy ? 0xFF8E8F92 : i % 12 < 6 ? 0xFFD8B26A : 0xFFC6A05E;
                float r = heat < HeaderWork.RIGHT - easy ? 2.4F : heat > HeaderWork.RIGHT + easy ? 4.6F : 3.5F;
                Ink.disc(graphics, x, y, r + 0.6F, 0xFF2A2620);
                Ink.disc(graphics, x, y, r, mix(cooled, 0xFFFFB347, fresh));
                Ink.arc(graphics, x, y, r * 0.55F, r * 0.8F, 0.0F, 0.3F, mix(0xFFF4E3BD, 0xFFFFF0C0, fresh));
            }
        });
        for (int i = run * wide / HeaderWork.SEAM; i < wide; i++) { // where it's to go yet
            if (i % 6 < 4) {
                int seam = low - Math.round(work.seam((i + 0.5F) / wide) * tall);
                graphics.fill(left + i, seam, left + i + 1, seam + 2, GREEN);
            }
        }
        float tx = left + Math.min(1.0F, (run + 0.5F) / HeaderWork.SEAM) * wide;
        float ty = low - Mth.lerp(partialTick, torchBefore, work.torch()) * tall;
        boolean lit = holding && phase == Phase.MAKING && !work.isPaused();
        long now = Util.getMillis();
        graphics.drawManaged(() -> {
            float heat = work.heat();
            if (heat > 0.05F) {
                Ink.disc(graphics, tx, ty, 5.0F + 9.0F * heat, Math.round(70.0F * heat) << 24 | 0xFF8A2A);
                Ink.disc(graphics, tx, ty, 2.0F + 4.0F * heat, Math.round(220.0F * Math.min(1.0F, heat * 1.6F)) << 24 | (heat > 0.75F ? 0xFFF6D8 : 0xFFC04A));
            }
            if (lit) {
                float flicker = 0.8F + 0.2F * Mth.sin(now * 0.09F);
                Ink.disc(graphics, tx, ty, 9.0F * flicker, 0x509AD8FF);
                Ink.disc(graphics, tx, ty, 3.6F * flicker, 0xE0E8F8FF);
                for (int i = 0; i < 8; i++) {
                    float t = ((now + i * 71L) % 340L) / 340.0F;
                    float way = (i * 37 % 10 - 4.5F) * 0.22F;
                    float sx = tx + way * 34.0F * t;
                    float sy = ty - 22.0F * t + 40.0F * t * t;
                    Ink.line(graphics, sx, sy, sx + way * 3.0F, sy - 2.0F, 1.0F, Math.round(255 * (1.0F - t)) << 24 | (i % 3 == 0 ? 0xFFF0B0 : 0xFFA63C));
                }
            }
            // The torch in one hand, and the rod in the other.
            Ink.line(graphics, tx + 2.0F, ty - 4.0F, tx + 8.0F, ty - 16.0F, 2.0F, 0xFFD9D4C8);
            Ink.line(graphics, tx + 7.0F, ty - 14.0F, tx + 13.0F, ty - 25.0F, 7.0F, 0xFFC98C9A);
            Ink.line(graphics, tx + 12.0F, ty - 23.0F, tx + 30.0F, ty - 58.0F, 6.0F, 0xFF33383F);
            Ink.line(graphics, tx - 3.0F, ty - 2.0F, tx - 40.0F, ty - 22.0F, 1.3F, 0xFFB8BEC8);
        });
        // How hot it is: in the green's just right.
        int gx = x1 - 26;
        graphics.fill(gx - 1, high - 1, gx + 11, low + 1, 0xFF0B0C0E);
        graphics.fillGradient(gx, high, gx + 10, low, 0xFFFFE9B0, 0xFF2A1A16);
        int best = low - Math.round((HeaderWork.RIGHT + work.easy()) * tall);
        int least = low - Math.round((HeaderWork.RIGHT - work.easy()) * tall);
        graphics.fill(gx, best, gx + 10, least, 0xFF4FBF6B);
        graphics.fill(gx, high, gx + 10, low - Math.round(HeaderWork.BURNS * tall), 0xFFB3261E);
        int needle = low - Math.round(work.heat() * tall);
        graphics.fill(gx - 5, needle - 1, gx + 13, needle + 2, 0xFF101317);
        graphics.fill(gx - 4, needle, gx + 12, needle + 1, 0xFFFFFFFF);
        if (phase != Phase.MAKING) {
            return;
        }
        float heat = work.heat();
        float off = work.torch() - work.seam((float) run / HeaderWork.SEAM);
        String what = run == 0 && heat < 0.2F ? "weld" : heat > HeaderWork.RIGHT + work.easy() + 0.05F ? "weld_hot" : heat < HeaderWork.RIGHT - work.easy() - 0.05F ? "weld_cold"
                : off > 0.08F ? "weld_high" : off < -0.08F ? "weld_low" : "weld_good";
        caption(graphics, say("say." + what), x0, x1, y1, what.equals("weld") ? PALE : what.equals("weld_good") ? GREEN : what.equals("weld_hot") ? RED : AMBER);
    }

    private static int mix(int a, int b, float t) {
        return net.minecraft.util.FastColor.ARGB32.lerp(t, a, b);
    }

    // ---- how it came out ----

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 124;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say("then"), half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + TOP + (BUTTONS_Y - 24 - height) / 2;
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
