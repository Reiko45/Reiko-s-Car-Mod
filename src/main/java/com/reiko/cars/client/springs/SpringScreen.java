package com.reiko.cars.client.springs;

import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.network.SpringMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.springs.Pick;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringMenu;
import com.reiko.cars.springs.SpringPreset;
import com.reiko.cars.springs.SpringSays;
import com.reiko.cars.springs.SpringSums;
import com.reiko.cars.springs.SpringWork;
import com.reiko.cars.springs.What;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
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
import org.lwjgl.glfw.GLFW;

/**
 * The Spring Bench's screen. First there's a pair of springs, or of shocks, or a fork, to draw up: how thick its wire is and how many turns, or how thick its oil, beside what that comes
 * to and what it'd do for the car or the motorcycle that's standing nearest. Then it's made: see {@link SpringWork}, and {@link SpringWorkView} for what that looks like.
 */
public final class SpringScreen extends ShopScreenBase<SpringMenu> {
    static final int WIDTH = 400;
    static final int HEIGHT = 236;
    static final int TOP = 17;
    static final int BUTTONS_Y = HEIGHT - 21;
    private static final int VIEW_X = 8;
    private static final int VIEW_Y = TOP + 17;
    private static final int VIEW_WIDTH = 84;
    private static final int VIEW_HEIGHT = 84;
    private static final int GRAPH_X = VIEW_X + VIEW_WIDTH + 4;
    private static final int LEFT_WIDTH = 200;
    private static final int UNDER_Y = VIEW_Y + VIEW_HEIGHT + 3;
    private static final int NAME_Y = UNDER_Y + 15;
    private static final int SAYS_Y = NAME_Y + 16;
    private static final int COST_Y = BUTTONS_Y - 17;
    private static final int ROWS_X = 214;
    private static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    private static final int ROWS_Y = VIEW_Y - 1;
    private static final int ROW = 12;
    private static final int VALUE_X = ROWS_X + 78;
    /** The colors, laid out to pick from: how many in a row, and how big each is. */
    private static final int COLUMNS = 8;
    private static final int CHIP = 12;
    /** How many changes back can be undone. */
    private static final int BACK = 60;
    /** How far off a car can be to be the one that's meant. */
    private static final double BESIDE = 12.0;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int CAREFUL = 0xFF8A5A00;
    private static final int GOOD = 0xFF1E6B34;
    private static final int PALE = 0xFFE8EBEF;
    private static final int AMBER = 0xFFFFC83D;

    /** The last of each that was drawn up, for the next time, and which it was; and whether what's made is signed. */
    private static final Map<What, SpringDesign> LAST = new EnumMap<>(What.class);
    private static What was = What.SPRINGS;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    private SpringDesign design;
    private final Deque<SpringDesign> before = new ArrayDeque<>();
    /** The color that's being picked, and where the colors are laid out for it. */
    @Nullable
    private Pick picking;
    private int pickX;
    private int pickY;
    /** The nearest car or motorcycle that what's drawn up could go on. */
    @Nullable
    private CustomCar near;
    private float yaw = 24.0F;
    private boolean turning;

    private Phase phase = Phase.DRAWING;
    @Nullable
    private SpringWork work;
    private SpringDesign making;
    private boolean whole = true;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";

    /** While it's being made: whether the button or the space bar's down, and where the hand is, 0 to 1; and where the mouse was when that was last asked. */
    private boolean holding;
    private float aim;
    private double mouseWasX = Double.NaN;
    private double mouseWasY = Double.NaN;

    private Button make;
    private Button harden;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button sign;
    private Button undo;
    private final Map<What, Button> tabs = new EnumMap<>(What.class);
    private final List<Button> tools = new ArrayList<>();
    private EditBox name;

    public SpringScreen(SpringMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof SpringDesign spring ? spring : last(was);
        making = design;
        seen = menu.times();
    }

    private static SpringDesign last(What what) {
        return LAST.computeIfAbsent(what, each -> SpringPreset.all(each).getFirst().design);
    }

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.springs." + key, with);
    }

    // ---- drawing it up ----

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(SpringDesign to) {
        if (to.equals(design)) {
            return;
        }
        before.push(design);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(SpringDesign to) {
        if (to.what != design.what) {
            picking = null;
        }
        design = to;
        look();
        if (make != null) {
            if (!name.getValue().equals(design.name)) {
                name.setValue(design.name);
            }
            refresh();
        }
    }

    private void turnTo(What what) {
        if (what != design.what) {
            keep();
            before.clear();
            set(last(what));
        }
    }

    private void keep() {
        LAST.put(design.what, design);
        was = design.what;
    }

    /** Sees what's standing about. */
    private void look() {
        if (minecraft == null || minecraft.player == null) {
            return;
        }
        near = minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(BESIDE), car -> SpringSays.suits(design, car.frame())).stream()
                .min(Comparator.comparingDouble(car -> car.distanceToSqr(minecraft.player))).orElse(null);
    }

    private void preset(int by) {
        List<SpringPreset> all = SpringPreset.all(design.what);
        SpringPreset now = SpringPreset.of(design);
        change(all.get(now == null ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(all.indexOf(now) + by, all.size())).design);
    }

    private void step(Pick pick, int by) {
        int to = design.get(pick) + by;
        change(design.with(pick, pick.isNamed() || pick.isColor() ? Math.floorMod(to, pick.most + 1) : Mth.clamp(to, 0, pick.most)));
    }

    /** What there is to pick, of what'd make any difference to what's drawn up. */
    private List<Pick> rows() {
        return Pick.of(design.what).stream().filter(pick -> pick != Pick.COVER_COLOR || design.is(Pick.COVER)).toList();
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void paste(@Nullable String text) {
        SpringDesign shared = SpringDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
            return;
        }
        if (shared.what != design.what) {
            keep();
            before.clear();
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

    private void tool(Component text, String hint, Runnable does, int x, int wide) {
        Button button = button(text, does, x, UNDER_Y, wide, 14);
        button.setTooltip(Tooltip.create(say(hint)));
        tools.add(button);
    }

    @Override
    protected void init() {
        super.init();
        make = button(say("make"), () -> start(true), 8, BUTTONS_Y, 72, 16);
        sign = button(Component.empty(), () -> {
            signed = !signed;
            showSign();
        }, 82, BUTTONS_Y, 74, 16);
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        harden = button(say("harden"), () -> start(false), 158, BUTTONS_Y, 108, 16);
        harden.setTooltip(Tooltip.create(say("harden.hint")));
        copy = button(say("copy"), () -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(say("copied"), true);
        }, WIDTH - 126, BUTTONS_Y, 58, 16);
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = button(say("paste"), () -> paste(minecraft.keyboardHandler.getClipboard()), WIDTH - 66, BUTTONS_Y, 58, 16);
        again = button(say("again"), () -> start(true), 8, BUTTONS_Y, 120, 16);
        back = button(say("back"), () -> phase(Phase.DRAWING), WIDTH - 128, BUTTONS_Y, 120, 16);
        leave = button(say("leave"), this::leave, WIDTH - 98, BUTTONS_Y, 90, 16);
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 143, 13);
        tool(say("undo"), "undo.hint", this::undo, VIEW_X + 160, 40);
        undo = tools.get(2);
        int each = (WIDTH - 16) / What.values().length;
        for (What what : What.values()) {
            tabs.put(what, button(say("tab." + what.key()), () -> turnTo(what), 8 + what.ordinal() * each, TOP, each, 14));
        }
        name = new EditBox(font, leftPos + VIEW_X + 1, topPos + NAME_Y + 1, LEFT_WIDTH - 2, 13, say("name"));
        name.setMaxLength(SpringDesign.LONGEST_NAME);
        name.setHint(say("name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(design.name);
        name.setResponder(text -> {
            if (!SpringDesign.tidy(text).equals(design.name)) {
                design = design.named(text); // (a letter at a time isn't worth going back over)
                refresh();
            }
        });
        name.setTooltip(Tooltip.create(say("name.hint")));
        addRenderableWidget(name);
        look();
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
        make.visible = sign.visible = copy.visible = paste.visible = name.visible = drawing;
        tools.forEach(button -> button.visible = drawing);
        tabs.forEach((what, button) -> {
            button.visible = drawing;
            button.active = what != design.what;
        });
        make.active = menu.canMake(design);
        harden.visible = drawing && menu.sagged() != null;
        undo.active = !before.isEmpty();
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(making) && whole;
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
    }

    private static void click() {
        play(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F);
    }

    private static void play(SoundEvent sound, float high, float loud) {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, high, loud));
    }

    // ---- making it ----

    /** Starts on what's drawn up; or if that isn't the {@code whole} of it, on the ones in the player's hand. */
    public void start(boolean whole) {
        Fitted sagged = menu.sagged();
        if (whole ? !menu.canMake(design) : sagged == null) {
            return;
        }
        this.whole = whole;
        making = whole ? design : (SpringDesign) sagged.part().design();
        work = new SpringWork(making, whole);
        trace.reset();
        told = false;
        seen = menu.times();
        mouseWasX = Double.NaN;
        aim = 0.0F;
        picking = null;
        setFocused(null);
        clearFeedback();
        send(SpringMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        noise(ModSounds.SPRING_WIND.get(), SpringWork.Stage.WIND, () -> holding ? 0.6 : 0.0, () -> 0.85 + 0.3 * work.wound());
        noise(ModSounds.SPRING_QUENCH.get(), SpringWork.Stage.QUENCH, () -> work.isDunked() ? 0.8 * (1.0 - 0.8 * work.soaked()) : 0.0, () -> 1.0);
        noise(ModSounds.SPRING_POUR.get(), SpringWork.Stage.FILL, () -> holding ? 0.35 + 0.4 * work.level() : 0.0, () -> 0.8 + 0.6 * work.level());
        noise(ModSounds.SPRING_PUMP.get(), SpringWork.Stage.BLEED, () -> Math.min(0.8, Math.abs(work.speed()) * 14.0), () -> 0.8 + 6.0 * Math.abs(work.speed()));
        noise(ModSounds.SPRING_GAS.get(), SpringWork.Stage.GAS, () -> holding ? 0.5 : 0.0, () -> 0.8 + 0.7 * work.gas());
    }

    /** A noise that's there as long as {@code stage} might still come, and heard while that's being done. */
    private void noise(SoundEvent sound, SpringWork.Stage stage, DoubleSupplier loud, DoubleSupplier high) {
        if (making.what.isDry() != (stage.ordinal() < SpringWork.Stage.FILL.ordinal()) || stage == SpringWork.Stage.GAS && !work.hasGas()) {
            return;
        }
        SpringWork of = work;
        // (One that's quiet for long stops by itself: a whisper keeps it going till it's wanted.)
        minecraft.getSoundManager().play(new WheelSound(sound, Vec3.atCenterOf(menu.pos()), () -> !isGoing() || work != of || of.stage().ordinal() > stage.ordinal() ? -1.0
                : of.stage() == stage && !of.isPaused() ? Math.max(0.011, loud.getAsDouble()) : 0.011, high, () -> { }));
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new SpringMakingPayload(action, making, whole, signed, trace));
    }

    private void leave() {
        send(SpringMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        SpringWork.Stage stage = work.stage();
        int side = work.side();
        float bled = work.bled();
        boolean dunked = work.isDunked();
        int input = SpringWork.input(holding, aim);
        work.step(input);
        trace.write(input);
        if (work.isDunked() && !dunked) {
            play(SoundEvents.LAVA_EXTINGUISH, 0.8F, 0.4F);
        }
        if (work.bled() > bled || work.stage() == stage && work.side() != side) {
            play(ModSounds.SPRING_CLICK.get(), 1.0F, 0.4F);
        }
        if (work.stage() != stage) {
            holding = false;
            play(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, 0.4F);
        }
        if (work.isUsed() && !told) {
            told = true;
            send(SpringMakingPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(SpringMakingPayload.DONE, trace.toByteArray());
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
            if (minecraft.level.getGameTime() % 20 == 0) {
                look();
            }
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
    public SpringWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up, has the colors laid out, or does what a hand would.

    public void show(SpringDesign design) {
        picking = null;
        set(design);
        before.clear();
        refresh();
    }

    public SpringDesign design() {
        return design;
    }

    public void hand(boolean down, float at) {
        holding = down;
        aim = at;
    }

    /** Where to click for the arrow at the end of the first row. */
    public double[] toClick() {
        return new double[] {leftPos + ROWS_X + ROWS_WIDTH - 5, topPos + ROWS_Y + ROW / 2.0};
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
        return phase == Phase.DRAWING && picking == null && over(mouseX, mouseY, VIEW_X, VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
    }

    private void open(Pick pick, int row) {
        picking = pick;
        pickX = ROWS_X + ROWS_WIDTH - COLUMNS * CHIP - 4;
        pickY = Math.min(ROWS_Y + (row + 1) * ROW, BUTTONS_Y - 4 * CHIP - 6);
    }

    private int colorAt(double mouseX, double mouseY) {
        if (picking == null || !over(mouseX, mouseY, pickX, pickY, COLUMNS * CHIP, DashColor.values().length / COLUMNS * CHIP)) {
            return -1;
        }
        return (int) (mouseX - leftPos - pickX) / CHIP + (int) (mouseY - topPos - pickY) / CHIP * COLUMNS;
    }

    /** The hand's where the mouse is. (Whoever'd rather use the arrow keys can: it only goes there when the mouse moves.) */
    private void aim(double mouseX, double mouseY) {
        aim = SpringWorkView.aim(work, mouseX, mouseY, leftPos + 8, topPos + TOP, leftPos + WIDTH - 8, topPos + BUTTONS_Y - 5);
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
            Pick pick = rows().get(row);
            boolean left = mouseX - leftPos >= VALUE_X && mouseX - leftPos < VALUE_X + 10;
            boolean right = mouseX - leftPos >= ROWS_X + ROWS_WIDTH - 10;
            int far = hasShiftDown() && !pick.isNamed() && !pick.isColor() ? 5 : 1;
            if (pick.isColor() && !left && !right && button == 0) {
                open(pick, row);
            } else {
                step(pick, button == 1 || left ? -far : far);
            }
            click();
            return true;
        }
        if (overView(mouseX, mouseY) && button == 0) {
            setFocused(null);
            turning = true;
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
        if (turning) {
            yaw += (float) dragX * 1.4F;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        turning = false;
        holding = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && scrollY != 0.0) {
            step(rows().get(row), scrollY > 0.0 ? 1 : -1);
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
                case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_LEFT -> {
                    aim = Mth.clamp(aim + (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_RIGHT ? 0.03F : -0.03F), 0.0F, 1.0F);
                    return true;
                }
                default -> {
                    return super.keyPressed(key, scan, modifiers);
                }
            }
        }
        if (phase == Phase.DRAWING && name.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                setFocused(null);
                return true;
            }
            return name.keyPressed(key, scan, modifiers) || key != GLFW.GLFW_KEY_TAB || super.keyPressed(key, scan, modifiers); // (and "e" doesn't shut it)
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
            Pick pick = rows().get(row);
            boolean each = pick == Pick.STEEL || pick == Pick.WOUND || pick == Pick.FORM || pick == Pick.MAKE;
            Component hint = mouseX - leftPos < VALUE_X || !each ? Component.translatable("springs.reikocars.pick." + pick.key() + ".hint") : pick.about(design.get(pick));
            graphics.renderTooltip(font, font.split(hint, 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || turning) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design.materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (over(mouseX, mouseY, GRAPH_X, VIEW_Y, LEFT_WIDTH - VIEW_WIDTH - 4, VIEW_HEIGHT)) {
            graphics.renderTooltip(font, font.split(say(design.what.isDry() ? "graph.springs.hint" : "graph.oil.hint"), 200), mouseX, mouseY);
        }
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
            drawView(graphics);
            drawRows(graphics, mouseX, mouseY);
            drawSays(graphics);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + TOP;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 5;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F36, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        if (phase == Phase.MAKING) {
            SpringWorkView.draw(graphics, font, work, making, holding, aim, partialTick, x0, y0, x1, y1);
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

    private void drawView(GuiGraphics graphics) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + VIEW_Y;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF8B939C, 0xFF454B53);
        graphics.enableScissor(x0, y0, x1, y1);
        if (design.isSound()) {
            SpringLook.fit(graphics, design, x0 + 4, y0 + 4, x1 - 4, y1 - 4, yaw, 14.0F);
        }
        graphics.disableScissor();
        int left = leftPos + GRAPH_X;
        int right = leftPos + VIEW_X + LEFT_WIDTH;
        sunken(graphics, left, y0, right, y1, 0xFF1A1E24);
        graphics.enableScissor(left, y0, right, y1);
        SpringGraph.draw(graphics, font, design, near == null || !design.what.isDry() ? SpringSums.ORDINARY_LOAD : SpringSums.load(near.stats().mass), left, y0, right, y1);
        graphics.disableScissor();
        SpringPreset preset = SpringPreset.of(design.named(""));
        Component named = fit(preset == null ? say("own") : preset.displayName(), 124);
        graphics.drawString(font, named, x0 + 14 + (128 - font.width(named)) / 2, topPos + UNDER_Y + 3, LABEL_COLOR, false);
    }

    /** What it comes to, and what it'd do for whatever's nearest. */
    private void drawSays(GuiGraphics graphics) {
        List<SpringSays.Line> lines = new ArrayList<>(SpringSays.of(design));
        if (near != null && near.isAlive() && design.isSound()) {
            lines.addAll(SpringSays.on(design, near.frame(), near.build(), near.stats().mass, near.getDisplayName()));
        } else if (design.isSound()) {
            lines.add(new SpringSays.Line(say(design.what.isForBikes() ? "nothing_near.bike" : "nothing_near"), SpringSays.NUMBER));
        }
        int y = topPos + SAYS_Y;
        drawFeedback(graphics, leftPos + ROWS_X, topPos + BUTTONS_Y - 11, ROWS_WIDTH, 1);
        for (int i = 0; i < Math.min(lines.size(), 5); i++) {
            SpringSays.Line line = lines.get(i);
            int color = line.news() == SpringSays.BAD ? BAD : line.news() == SpringSays.CAREFUL ? CAREFUL : line.news() == SpringSays.GOOD ? GOOD : LABEL_COLOR;
            graphics.drawString(font, fit(line.text(), LEFT_WIDTH), leftPos + VIEW_X, y + i * 9, color, false);
        }
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        List<Pick> rows = rows();
        int from = leftPos + VALUE_X;
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            Pick pick = rows.get(i);
            int y = topPos + ROWS_Y + i * ROW;
            graphics.drawString(font, fit(pick.displayName(design.what), VALUE_X - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            int value = design.get(pick);
            graphics.fill(from, y, to, y + ROW - 1, picking == pick ? 0xFFFFFFFF : 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            if (!pick.isNamed() && !pick.isColor()) { // (how far along it is, of all there is of it)
                graphics.fill(from + 1, y + ROW - 3, from + 1 + Math.round((float) (to - from - 2) * value / pick.most), y + ROW - 2, 0xFF3F7FBF);
            }
            boolean left = i == hovered && mouseX < from + 10;
            boolean right = i == hovered && (mouseX >= to - 10 || !pick.isColor() && !left);
            graphics.drawString(font, "<", from + 3, y + 1, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 1, right ? 0xFF000000 : DIM, false);
            int swatch = pick.isColor() ? DashColor.values()[value].rgb : pick == Pick.STEEL ? design.steel().rgb : -1;
            int start = from + 10;
            if (swatch != -1) {
                graphics.fill(start + 1, y + 2, start + 9, y + ROW - 4, 0xFF33373D);
                graphics.fill(start + 2, y + 3, start + 8, y + ROW - 5, 0xFF000000 | swatch);
                start += 10;
            }
            Component says = fit(pick.says(design.what, value), to - 10 - start);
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
        lines.addAll(font.split(say(whole ? "then." + making.what.key() : score >= SpringMenu.RESET ? "then.hardened" : "then.still"), half * 2 - 20));
        int height = 92 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + TOP + (BUTTONS_Y - 22 - height) / 2;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.fill(cx - half - 1, y - 1, cx + half + 1, y + height + 1, color);
        graphics.fill(cx - half, y, cx + half, y + height, 0xFF20242A);
        SpringLook.fit(graphics, making, cx - 34, y + 4, cx + 34, y + 64, 24.0F, 14.0F);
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
