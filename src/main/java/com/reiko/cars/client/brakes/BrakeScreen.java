package com.reiko.cars.client.brakes;

import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.brakes.BrakeMenu;
import com.reiko.cars.brakes.BrakeWork;
import com.reiko.cars.brakes.Disc;
import com.reiko.cars.brakes.Warp;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.network.BrakeMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Brake Bench's screen. First there's a brake to draw up: what to pick, what it looks like, how it bites as it gets hot, and what it takes. Then it's made, a step
 * every tick: its disc's turned, drilled, and its caliper bored; and at the end there's how it came out. A disc that's warped is trued up here too.
 */
public final class BrakeScreen extends ShopScreenBase<BrakeMenu> {
    private static final int WIDTH = 380;
    private static final int HEIGHT = 218;
    private static final int BUTTONS_Y = HEIGHT - 26;
    private static final int COST_Y = HEIGHT - 47;
    private static final int ROW = 14;
    private static final int TOP = 18;
    private static final int VIEW_X = 8;
    private static final int VIEW_WIDTH = 100;
    private static final int VIEW_HEIGHT = 96;
    private static final int PRESET_Y = TOP + VIEW_HEIGHT + 4;
    private static final int NAME_Y = PRESET_Y + 18;
    private static final int SIGN_Y = NAME_Y + 16;
    private static final int ROWS_X = 114;
    private static final int ROWS_WIDTH = 144;
    private static final int CURVE_X = 264;
    private static final int CURVE_WIDTH = WIDTH - 8 - CURVE_X;
    private static final int CURVE_HEIGHT = 62;
    private static final int BARS_Y = TOP + CURVE_HEIGHT + 9;
    private static final int BAR = 11;
    /** What the curve goes up to: in degrees, and against an ordinary disc. */
    private static final float HOTTEST = 1000.0F;
    private static final float MOST = 1.75F;
    private static final String[] BARS = {"stops", "cold", "holds", "cools", "life", "wet", "light"};

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;

    /** The last that was drawn up, for the next time; and whether what's made is signed. */
    private static BrakeDesign last = BrakeDesign.PLAIN;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    private enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** Something to pick: its name in the language file, what it's set to, going on to the next or back, what there is to say about that, and a color to show with it. */
    private record Row(String key, Supplier<Component> value, IntConsumer step, @Nullable Supplier<Component> about, @Nullable IntSupplier chip) {
    }

    private BrakeDesign design;
    private Phase phase = Phase.DRAWING;
    @Nullable
    private BrakeWork work;
    /** What's on the bench, which is what's drawn up unless it's a warped one being trued. */
    private BrakeDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int count = 1;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private final List<Row> rows = new ArrayList<>();

    private float yaw = -28.0F;
    private float yawBefore = yaw;
    private boolean turning;
    /** Whether the button or the space bar's down, and how high the hand is, 0 to 1, while it's being made. */
    private boolean holding;
    private float aim = 0.5F;
    private double mouseWas = Double.NaN;
    // For drawing it smoothly: how it was a step ago.
    private float toolBefore;
    private float roundBefore;
    private float depthBefore;
    private final float[] boredTo = new float[8];
    private int sinceStruck = 99;

    private EditBox name;
    private Button one;
    private Button pair;
    private Button trueUp;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button sign;
    private final List<Button> presets = new ArrayList<>();

    public BrakeScreen(BrakeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof BrakeDesign brake ? brake : last;
        making = design;
        seen = menu.times();
        rows.add(new Row("metal", () -> design.metal().displayName(), by -> design = design.withMetal(next(BrakeDesign.Metal.values(), design.metal(), by)), () -> about("metal", design.metal()), null));
        rows.add(new Row("size", () -> Component.translatable("gui.reikocars.brakes.mm", design.across()), by -> design = design.withSize(Mth.clamp(design.size() + by, 0, BrakeDesign.BIGGEST)),
                () -> Component.translatable(design.size() >= 3 ? "gui.reikocars.brakes.size.big" : "gui.reikocars.brakes.size.any"), null));
        rows.add(new Row("thick", () -> Component.translatable("gui.reikocars.brakes.thick." + design.thick()), by -> design = design.withThick(Mth.clamp(design.thick() + by, 0, BrakeDesign.THICKEST)), null, null));
        rows.add(new Row("vents", () -> design.vents().displayName(), by -> design = design.withVents(next(BrakeDesign.Vents.values(), design.vents(), by)), () -> about("vents", design.vents()), null));
        rows.add(new Row("face", () -> design.face().displayName(), by -> design = design.withFace(next(BrakeDesign.Face.values(), design.face(), by)), () -> about("face", design.face()), null));
        rows.add(new Row("hat", () -> color(design.hat()), by -> design = design.withHat(next(DyeColor.values(), design.hat(), by)), null, () -> design.hat().getTextureDiffuseColor()));
        rows.add(new Row("caliper", () -> design.caliper().displayName(), by -> design = design.withCaliper(next(BrakeDesign.Caliper.values(), design.caliper(), by)), () -> about("caliper", design.caliper()), null));
        rows.add(new Row("pads", () -> design.pads().displayName(), by -> design = design.withPads(next(BrakeDesign.Pads.values(), design.pads(), by)), () -> about("pads", design.pads()), null));
        rows.add(new Row("backing", () -> design.backing().displayName(), by -> design = design.withBacking(next(BrakeDesign.Backing.values(), design.backing(), by)), () -> about("backing", design.backing()), null));
        rows.add(new Row("letters", () -> color(design.letters()), by -> design = design.withLetters(next(DyeColor.values(), design.letters(), by)), null, () -> design.letters().getTextureDiffuseColor()));
    }

    private static Component about(String what, Enum<?> which) {
        return Component.translatable("brakes.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT) + ".hint");
    }

    private static Component color(DyeColor color) {
        return Component.translatable("color.minecraft." + color.getName());
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.brakes." + key, with);
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    // ---- buttons ----

    @Override
    protected void init() {
        String written = name == null ? design.name() : name.getValue();
        super.init();
        one = addRenderableWidget(Button.builder(say("one"), button -> start(1)).bounds(leftPos + 8, topPos + BUTTONS_Y, 78, 18).build());
        pair = addRenderableWidget(Button.builder(say("pair"), button -> start(BrakeMenu.PAIR)).bounds(leftPos + 88, topPos + BUTTONS_Y, 78, 18).build());
        pair.setTooltip(Tooltip.create(say("pair.hint")));
        trueUp = addRenderableWidget(Button.builder(say("true_up"), button -> start(BrakeMenu.TRUE_UP)).bounds(leftPos + 168, topPos + BUTTONS_Y, 96, 18).build());
        trueUp.setTooltip(Tooltip.create(say("true_up.hint")));
        copy = addRenderableWidget(Button.builder(say("copy"), button -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(say("copied"), true);
        }).bounds(leftPos + WIDTH - 114, topPos + BUTTONS_Y, 52, 18).build());
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = addRenderableWidget(Button.builder(say("paste"), button -> paste(minecraft.keyboardHandler.getClipboard())).bounds(leftPos + WIDTH - 60, topPos + BUTTONS_Y, 52, 18).build());
        again = addRenderableWidget(Button.builder(say("again"), button -> start(count)).bounds(leftPos + 8, topPos + BUTTONS_Y, 120, 18).build());
        back = addRenderableWidget(Button.builder(say("back"), button -> phase(Phase.DRAWING)).bounds(leftPos + WIDTH - 128, topPos + BUTTONS_Y, 120, 18).build());
        leave = addRenderableWidget(Button.builder(say("leave"), button -> leave()).bounds(leftPos + WIDTH - 98, topPos + BUTTONS_Y, 90, 18).build());
        name = addRenderableWidget(new EditBox(font, leftPos + VIEW_X, topPos + NAME_Y, VIEW_WIDTH, 13, say("name")));
        name.setMaxLength(BrakeDesign.LONGEST_NAME);
        name.setHint(say("name").copy().withColor(0xFF7A828C));
        name.setValue(written);
        name.setResponder(text -> design = design.withName(text));
        sign = addRenderableWidget(Button.builder(Component.empty(), button -> {
            signed = !signed;
            showSign();
        }).bounds(leftPos + VIEW_X, topPos + SIGN_Y, VIEW_WIDTH, 15).build());
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        presets.clear();
        presets.add(addRenderableWidget(Button.builder(Component.literal("<"), button -> preset(-1)).bounds(leftPos + VIEW_X, topPos + PRESET_Y, 14, 14).build()));
        presets.add(addRenderableWidget(Button.builder(Component.literal(">"), button -> preset(1)).bounds(leftPos + VIEW_X + VIEW_WIDTH - 14, topPos + PRESET_Y, 14, 14).build()));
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
        one.visible = pair.visible = copy.visible = paste.visible = name.visible = sign.visible = drawing;
        presets.forEach(button -> button.visible = drawing);
        trueUp.visible = drawing && menu.warped() != null;
        one.active = menu.canMake(design, 1);
        pair.active = menu.canMake(design, BrakeMenu.PAIR);
        again.visible = phase == Phase.DONE && (count != BrakeMenu.TRUE_UP || menu.warped() != null);
        back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design, count);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
    }

    private void take(BrakeDesign design) {
        this.design = design;
        if (name != null) {
            name.setValue(design.name());
        }
    }

    /** Which of the ready ones it is, but for what it says on it, or -1. */
    private int preset() {
        BrakeDesign.Preset[] all = BrakeDesign.Preset.values();
        for (int i = 0; i < all.length; i++) {
            if (all[i].design.withName("").equals(design.withName(""))) {
                return i;
            }
        }
        return -1;
    }

    private void preset(int by) {
        BrakeDesign.Preset[] all = BrakeDesign.Preset.values();
        int now = preset();
        take(all[Math.floorMod(now < 0 ? by > 0 ? 0 : -1 : now + by, all.length)].design);
        refresh();
    }

    private void paste(@Nullable String text) {
        BrakeDesign shared = BrakeDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
        } else {
            take(shared);
            showFeedback(say("pasted"), true);
            refresh();
        }
    }

    private static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- making it ----

    /** Starts on {@code count} of what's drawn up, or on truing up the one in hand. */
    public void start(int count) {
        if (!menu.canMake(design, count)) {
            return;
        }
        this.count = count;
        Fitted warped = menu.warped();
        making = count == BrakeMenu.TRUE_UP ? (BrakeDesign) warped.part().design() : design;
        work = new BrakeWork(making, count != BrakeMenu.TRUE_UP);
        trace.reset();
        told = false;
        seen = menu.times();
        toolBefore = 0.5F;
        roundBefore = work.round();
        depthBefore = 0.0F;
        sinceStruck = 99;
        mouseWas = Double.NaN;
        clearFeedback();
        send(BrakeMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        Vec3 at = Vec3.atCenterOf(menu.pos());
        minecraft.getSoundManager().play(new WheelSound(ModSounds.BRAKE_TURN.get(), at, () -> !isGoing() || work.stage() != BrakeWork.Stage.TURN ? -1.0 : holding && !work.isPaused() ? 0.6 : 0.04,
                () -> 0.94 + 0.8 * Math.abs(work.rough(work.across())) + (making.metal() == BrakeDesign.Metal.CARBON ? 0.18 : 0.0), () -> { }));
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new BrakeMakingPayload(action, making, count, signed, trace));
    }

    private void leave() {
        send(BrakeMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void make() {
        BrakeWork.Stage stage = work.stage();
        int struck = work.struck();
        int bored = work.bored();
        toolBefore = work.tool();
        roundBefore = work.round();
        depthBefore = work.depth();
        int input = BrakeWork.input(holding, aim);
        work.step(input);
        trace.write(input);
        sinceStruck++;
        if (work.struck() > struck) {
            boolean good = Math.abs(work.missed(struck)) < 0.12F;
            sinceStruck = work.missed(struck) >= 0.5F ? 99 : 0;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.BRAKE_DRILL.get(), good ? 1.06F : 0.86F, 0.6F));
            holding = false;
        }
        if (work.bored() > bored) {
            boredTo[bored] = depthBefore;
            depthBefore = 0.0F;
            holding = false;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.BRAKE_CLICK.get(), 1.0F, 0.6F));
        }
        if (work.stage() != stage && work.stage() == BrakeWork.Stage.BORE) {
            minecraft.getSoundManager().play(new WheelSound(ModSounds.BRAKE_BORE.get(), Vec3.atCenterOf(menu.pos()), () -> !isGoing() || work.stage() != BrakeWork.Stage.BORE ? -1.0
                    : holding && work.depth() > 0.0F ? 0.6 : 0.03, () -> 0.9 + 0.35 * work.depth(), () -> { }));
        }
        if (work.isUsed() && !told) {
            told = true;
            send(BrakeMakingPayload.USED, new byte[0]);
            refresh();
        }
        if (work.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(BrakeMakingPayload.DONE, trace.toByteArray());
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
        if (phase == Phase.MAKING) {
            make();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                phase(Phase.DONE);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F));
            } else if (net.minecraft.Util.getMillis() - waiting > 4000L) {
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
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public BrakeWork work() {
        return work;
    }

    /** For pictures of it: draws {@code design} up, or puts the hand where it'd be, with the button down or not. */
    public void show(BrakeDesign design) {
        take(design);
        refresh();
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
        return ROWS_X + 56;
    }

    private boolean over(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (name.isFocused() && !name.isMouseOver(mouseX, mouseY)) {
            name.setFocused(false);
            setFocused(null);
        }
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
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
        if (phase == Phase.DRAWING && button == 0 && over(mouseX, mouseY, VIEW_X, TOP, VIEW_WIDTH, VIEW_HEIGHT)) {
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
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.DRAWING && name.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            // (So a caliper can have an E on it.)
            return name.keyPressed(key, scan, modifiers) || name.canConsumeInput() || super.keyPressed(key, scan, modifiers);
        }
        if (phase == Phase.MAKING) {
            if (key == GLFW.GLFW_KEY_SPACE) {
                holding = true;
                return true;
            }
            if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
                aim = Mth.clamp(aim + (key == GLFW.GLFW_KEY_UP ? 0.035F : -0.035F), 0.0F, 1.0F);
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

    /** How hot the mouse is on the curve, or as cold as anything. */
    private float pointedAt(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, CURVE_X, TOP, CURVE_WIDTH, CURVE_HEIGHT) ? (float) (mouseX - leftPos - CURVE_X) / CURVE_WIDTH * HOTTEST : Disc.COLD;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            Row of = rows.get(row);
            Component hint = mouseX - leftPos < valueX() || of.about == null ? say("row." + of.key + ".hint") : of.about.get();
            graphics.renderTooltip(font, font.split(hint, 190), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design.materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (over(mouseX, mouseY, CURVE_X, TOP, CURVE_WIDTH, CURVE_HEIGHT)) {
            float heat = pointedAt(mouseX, mouseY);
            List<Component> lines = new ArrayList<>();
            lines.add(say("curve.at", BrakeClient.degrees(heat), Math.round(design.stops() * design.bite(heat) * 100.0F)));
            lines.add(say(heat > design.limit() ? "curve.warps" : heat > design.fadesFrom() ? "curve.fades" : design.bite(heat) < 0.97F ? "curve.cold" : "curve.best").copy().withStyle(ChatFormatting.GRAY));
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else if (over(mouseX, mouseY, CURVE_X, BARS_Y, CURVE_WIDTH, BARS.length * BAR)) {
            graphics.renderTooltip(font, font.split(say("bar." + BARS[Mth.floor((double) (mouseY - topPos - BARS_Y) / BAR)] + ".hint"), 190), mouseX, mouseY);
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
            drawView(graphics, partialTick, pointedAt(mouseX, mouseY));
            drawRows(graphics, mouseX, mouseY);
            drawCurve(graphics, mouseX, mouseY);
            drawBars(graphics);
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
        if (work.stage() == BrakeWork.Stage.DRILL) {
            drawDrill(graphics, partialTick, x0, y0, x1, y1);
        } else if (work.stage() == BrakeWork.Stage.TURN || count == BrakeMenu.TRUE_UP) {
            drawLathe(graphics, partialTick, mouseY, x0, y0, x1, y1);
        } else {
            drawBore(graphics, partialTick, x0, y0, x1, y1);
        }
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        BrakeDesign shown = phase == Phase.DRAWING ? design : making;
        Component named = shown.displayName();
        named = fit(count > 1 && phase != Phase.DRAWING ? Component.translatable("gui.reikocars.machine.several", count, named) : named, WIDTH - 24 - font.width(title));
        graphics.drawString(font, named, WIDTH - 8 - font.width(named), titleLabelY, DIM, false);
        if (phase == Phase.DRAWING) {
            drawFeedback(graphics, 8, HEIGHT - 6, LABEL_COLOR);
        }
    }

    // ---- drawing it up ----

    private void drawView(GuiGraphics graphics, float partialTick, float heat) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        sunken(graphics, x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xFF1C1F24);
        // (It's darker in there the hotter the disc is, to see it glow by.)
        float dark = Disc.glow(heat);
        graphics.fillGradient(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, Ink.shade(0xFF7C858F, 1.0F - 0.7F * dark), Ink.shade(0xFF3A4048, 1.0F - 0.7F * dark));
        graphics.enableScissor(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT);
        BrakeLook.draw(graphics, design, x0 + VIEW_WIDTH / 2.0F, y0 + VIEW_HEIGHT / 2.0F, 42.0F, Mth.lerp(partialTick, yawBefore, yaw), 12.0F, heat);
        graphics.disableScissor();
        Component named = preset() < 0 ? say("own") : BrakeDesign.Preset.values()[preset()].displayName();
        named = fit(named, VIEW_WIDTH - 32);
        graphics.drawString(font, named, x0 + (VIEW_WIDTH - font.width(named)) / 2, topPos + PRESET_Y + 3, LABEL_COLOR, false);
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        int from = leftPos + valueX();
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = topPos + TOP + i * ROW;
            graphics.drawString(font, fit(say("row." + row.key), valueX() - ROWS_X - 4), leftPos + ROWS_X, y + 3, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX < from + 10;
            graphics.drawString(font, "<", from + 3, y + 3, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 3, i == hovered && !left ? 0xFF000000 : DIM, false);
            Component value = fit(row.value.get(), to - from - 20 - (row.chip == null ? 0 : 12));
            int x = from + (to - from - font.width(value)) / 2;
            if (row.chip != null) {
                x -= 6;
                graphics.fill(x - 1, y + 2, x + 9, y + ROW - 3, 0xFF202020);
                graphics.fill(x, y + 3, x + 8, y + ROW - 4, 0xFF000000 | row.chip.getAsInt());
                x += 12;
            }
            graphics.drawString(font, value, x, y + 3, 0xFF202020, false);
        }
    }

    /** How hard it stops from cold to far too hot, against an ordinary disc (the dotted line), and where it warps. */
    private void drawCurve(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + CURVE_X;
        int y0 = topPos + TOP;
        int x1 = x0 + CURVE_WIDTH;
        int y1 = y0 + CURVE_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1B1E23);
        int floor = y1 - 5;
        int tall = floor - y0 - 2;
        int plain = floor - Math.round(tall / MOST);
        for (int x = x0; x < x1; x += 4) {
            graphics.fill(x, plain, x + 2, plain + 1, 0xFF66707C);
        }
        int before = -1;
        for (int i = 0; i < CURVE_WIDTH; i++) {
            float heat = Math.max(Disc.COLD, (i + 0.5F) / CURVE_WIDTH * HOTTEST);
            int y = floor - Math.round(Math.min(MOST, design.stops() * design.bite(heat)) / MOST * tall);
            boolean warps = heat > design.limit();
            boolean fades = heat > design.fadesFrom();
            graphics.fill(x0 + i, y, x0 + i + 1, floor, warps ? 0x50B3261E : fades ? 0x40FFA726 : 0x305BC37B);
            graphics.fill(x0 + i, before < 0 ? y : Math.min(y, before), x0 + i + 1, (before < 0 ? y : Math.max(y, before)) + 1, warps ? 0xFFFF6B5E : fades ? AMBER : GREEN);
            before = y;
            graphics.fill(x0 + i, floor + 1, x0 + i + 1, y1, heat < Disc.GLOWS ? 0xFF3A3E45 : 0xFF000000 | Disc.color(heat));
        }
        int limit = x0 + Math.round(design.limit() / HOTTEST * CURVE_WIDTH);
        if (limit < x1) {
            for (int y = y0 + 1; y < floor; y += 3) {
                graphics.fill(limit, y, limit + 1, y + 2, 0xFFFF6B5E);
            }
        }
        if (over(mouseX, mouseY, CURVE_X, TOP, CURVE_WIDTH, CURVE_HEIGHT)) {
            graphics.fill(mouseX, y0, mouseX + 1, y1, 0xC0FFFFFF);
        }
    }

    /** What it's good at, each against an ordinary disc brake: the mark's where one of those is. */
    private void drawBars(GuiGraphics graphics) {
        float[] value = {(design.stops() - 0.6F) / 1.0F, (design.stops() * design.bite(Disc.COLD) - 0.3F) / 1.1F, design.holds() / 2.4F, design.cools() / 3.2F,
            (float) (Math.log(1.0F / design.wears()) / Math.log(2.0)) * 0.28F + 0.55F, (design.wet() - 0.85F) / 0.15F, 1.0F - (design.mass() - 3.0F) / 18.0F};
        float[] plain = {0.4F, 0.7F / 1.1F, 1.0F / 2.4F, 1.0F / 3.2F, 0.55F, 1.0F, 1.0F - 5.0F / 18.0F};
        int bar = CURVE_WIDTH - 52;
        for (int i = 0; i < BARS.length; i++) {
            int x = leftPos + CURVE_X;
            int y = topPos + BARS_Y + i * BAR;
            graphics.drawString(font, fit(say("bar." + BARS[i]), 48), x, y, LABEL_COLOR, false);
            graphics.fill(x + 50, y, x + 52 + bar, y + 8, 0xFF555555);
            graphics.fill(x + 51, y + 1, x + 51 + bar, y + 7, 0xFF23272D);
            float at = Mth.clamp(value[i], 0.0F, 1.0F);
            graphics.fill(x + 51, y + 1, x + 51 + Math.max(1, Math.round(bar * at)), y + 7, at >= plain[i] + 0.015F ? 0xFF55B96C : at < plain[i] - 0.015F ? 0xFFD9694F : 0xFFB9BEC6);
            int mark = x + 51 + Math.min(bar - 1, Math.round(bar * plain[i]));
            graphics.fill(mark, y, mark + 1, y + 8, 0xFFFFFFFF);
        }
    }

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
        Component each = free ? Component.translatable("gui.reikocars.paint_booth.free") : say("each");
        graphics.drawString(font, fit(each, leftPos + WIDTH - 8 - x), x + 2, topPos + COST_Y + 5, DIM, false);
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

    private void heading(GuiGraphics graphics, String key, int x0, int y0) {
        graphics.drawString(font, say(key), x0 + 8, y0 + 6, PALE, false);
    }

    /** Metal with the light on it, {@code out} of the way from its middle to its edge. */
    private int metal(float by) {
        return 0xFF000000 | Ink.shade(0xFF000000 | making.metal().color, by);
    }

    /** What's under the tool, seen from the edge: the green line's where it should be cut to. */
    private void drawLathe(GuiGraphics graphics, float partialTick, int mouseY, int x0, int y0, int x1, int y1) {
        int left = x0 + 10;
        int right = x1 - 112;
        int high = y0 + 26;
        int low = y1 - 26;
        int wide = right - left;
        int tall = low - high;
        if (phase == Phase.MAKING && mouseY != mouseWas) {
            // (Whoever'd rather use the arrow keys can: it only follows the mouse when that moves.)
            if (!Double.isNaN(mouseWas)) {
                aim = Mth.clamp((float) (low - mouseY) / tall, 0.0F, 1.0F);
            }
            mouseWas = mouseY;
        }
        heading(graphics, count == BrakeMenu.TRUE_UP ? "stage.true" : "stage.turn", x0, y0);
        graphics.fill(left - 1, high - 1, right + 1, low + 1, 0xFF0B0C0E);
        graphics.fillGradient(left, high, right, low, 0xFF333942, 0xFF23272D);
        int fed = work.fed();
        for (int i = 0; i < wide; i++) {
            float across = (i + 0.5F) / wide;
            int step = Math.min(BrakeWork.ACROSS - 1, (int) (across * BrakeWork.ACROSS));
            boolean cut = step < fed;
            float line = work.line(across);
            // (There's a skin on it as it was cast, all lumps, till the tool's been over it.)
            float top = cut ? work.cut(step) : Math.min(0.99F, line + 0.15F + 0.03F * Mth.sin(i * 0.9F) + 0.02F * Mth.sin(i * 2.3F));
            int y = low - Math.round(top * tall);
            graphics.fillGradient(left + i, y, left + i + 1, low, metal(cut ? 1.08F : 0.52F), metal(cut ? 0.62F : 0.34F));
            graphics.fill(left + i, y, left + i + 1, y + 1, metal(cut ? 1.3F : 0.7F));
            int want = low - Math.round(line * tall);
            if (cut) {
                float off = top - line;
                int color = Math.abs(off) < 0.05F ? 0xFF4FBF6B : off > 0.0F ? AMBER : RED;
                graphics.fill(left + i, want, left + i + 1, want + 1, color);
            } else {
                graphics.fill(left + i, want, left + i + 1, want + 2, i % 6 < 4 ? GREEN : 0xFF3F8A56);
            }
        }
        float tool = Mth.lerp(partialTick, toolBefore, work.tool());
        float tx = left + Math.min(1.0F, work.across()) * wide;
        float ty = low - tool * tall;
        boolean cutting = holding && phase == Phase.MAKING && !work.isPaused();
        long now = net.minecraft.Util.getMillis();
        graphics.drawManaged(() -> {
            Ink.patch(graphics, tx, ty, tx + 5.0F, ty - 9.0F, tx + 15.0F, ty - 9.0F, tx + 15.0F, ty - 4.0F, 0xFFE0B64A);
            Ink.patch(graphics, tx + 5.0F, ty - 9.0F, tx + 5.0F, ty - 60.0F, tx + 16.0F, ty - 60.0F, tx + 16.0F, ty - 9.0F, 0xFF8D949E);
            Ink.patch(graphics, tx + 5.0F, ty - 9.0F, tx + 5.0F, ty - 60.0F, tx + 8.0F, ty - 60.0F, tx + 8.0F, ty - 9.0F, 0xFFC3C9D1);
            if (cutting) {
                for (int i = 0; i < 9; i++) {
                    float t = ((now + i * 97L) % 380L) / 380.0F;
                    float way = 0.5F + (i * 37 % 10) * 0.09F;
                    float sx = tx + 2.0F - t * 30.0F * way;
                    float sy = ty - t * 22.0F * (1.5F - way) + t * t * 30.0F;
                    Ink.line(graphics, sx, sy, sx + 4.0F * way, sy + 1.6F, 1.1F, (Math.round(255 * (1.0F - t)) << 24) | (i % 3 == 0 ? 0xFFF0B0 : 0xFFA63C));
                }
            }
        });
        // Where the hand is, on the edge of it.
        int ay = low - Math.round(aim * tall);
        graphics.fill(right + 2, ay - 1, right + 7, ay + 2, PALE);

        // And the face of it, coming up bright from the outside in.
        float cx = x1 - 52.0F;
        float cy = (high + low) / 2.0F;
        float big = 34.0F + 2.0F * making.size();
        float bright = 1.0F - work.across();
        graphics.drawManaged(() -> {
            Ink.disc(graphics, cx, cy, big + 1.5F, 0xFF0B0C0E);
            Ink.disc(graphics, cx, cy, big, metal(0.45F));
            float hub = big * 0.44F;
            float in = hub + (big - hub) * bright;
            Ink.arc(graphics, cx, cy, in, big, 0.0F, 1.0F, metal(0.95F));
            for (int i = 0; i < 5; i++) {
                float r = in + (big - in) * (i + 0.5F) / 5.0F;
                Ink.arc(graphics, cx, cy, r - 0.35F, r + 0.35F, 0.0F, 1.0F, metal(1.12F));
            }
            // (A shine that stays put while it goes round under it.)
            Ink.arc(graphics, cx, cy, in, big, 0.06F, 0.16F, metal(1.28F));
            Ink.arc(graphics, cx, cy, in, big, 0.56F, 0.66F, metal(1.28F));
            if (cutting) {
                Ink.arc(graphics, cx, cy, Math.max(hub, in - 1.0F), Math.min(big, in + 2.5F), 0.0F, 1.0F, 0xB0FF8A2A);
            }
            Ink.disc(graphics, cx, cy, hub, 0xFF000000 | making.hat().getTextureDiffuseColor());
            float round = cutting ? now % 240L / 240.0F : 0.0F;
            for (int i = 0; i < 5; i++) {
                float a = (i / 5.0F + round) * Mth.TWO_PI;
                Ink.disc(graphics, cx + Mth.sin(a) * hub * 0.66F, cy - Mth.cos(a) * hub * 0.66F, 1.7F, 0xFF15181C);
            }
            Ink.disc(graphics, cx, cy, hub * 0.3F, 0xFF15181C);
        });
        if (phase != Phase.MAKING) {
            return;
        }
        float off = work.tool() - work.line(work.across());
        String what = !holding ? work.isUsed() ? "turn_on" : "turn" : off > 0.06F ? "turn_high" : off < -0.06F ? "turn_low" : "turn_good";
        caption(graphics, say("say." + what), x0, x1, y1, !holding ? PALE : what.equals("turn_good") ? GREEN : what.equals("turn_low") ? RED : AMBER);
    }

    /** The disc going round under the drill, from in front. */
    private void drawDrill(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        heading(graphics, making.face() == BrakeDesign.Face.SLOTTED ? "stage.slot" : "stage.drill", x0, y0);
        float round = Mth.lerp(partialTick, roundBefore, work.round());
        float cx = (x0 + x1) / 2.0F;
        float cy = y0 + 92.0F;
        float big = 56.0F;
        float hub = big * 0.44F;
        float at = (big + hub) / 2.0F + 2.0F;
        boolean slots = making.face() == BrakeDesign.Face.SLOTTED;
        float each = Mth.TWO_PI / BrakeWork.MARKS;
        float down = sinceStruck > 7 ? 0.0F : Mth.clamp(1.0F - (sinceStruck + partialTick) / 7.0F, 0.0F, 1.0F);
        graphics.drawManaged(() -> {
            Ink.disc(graphics, cx, cy, big + 2.0F, 0xFF0B0C0E);
            Ink.disc(graphics, cx, cy, big, metal(0.92F));
            Ink.arc(graphics, cx, cy, hub, big, 0.06F, 0.15F, metal(1.2F));
            Ink.arc(graphics, cx, cy, hub, big, 0.56F, 0.65F, metal(1.2F));
            Ink.disc(graphics, cx, cy, hub, 0xFF000000 | making.hat().getTextureDiffuseColor());
            for (int i = 0; i < 5; i++) {
                float a = (i / 5.0F) * Mth.TWO_PI - round * each;
                Ink.disc(graphics, cx + Mth.sin(a) * hub * 0.66F, cy - Mth.cos(a) * hub * 0.66F, 2.6F, 0xFF15181C);
            }
            Ink.disc(graphics, cx, cy, hub * 0.3F, 0xFF15181C);
            for (int i = 0; i < BrakeWork.MARKS; i++) {
                float a = (i - round) * each;
                if (i < work.struck()) {
                    float missed = work.missed(i);
                    if (missed >= 0.5F) {
                        mark(graphics, cx, cy, at, a, 0xFF8A3A32); // (it went by)
                        continue;
                    }
                    mark(graphics, cx, cy, at, a, 0x60101418);
                    float b = a + missed * each;
                    if (slots) {
                        Ink.line(graphics, cx + Mth.sin(b - 0.1F) * (hub + 5.0F), cy - Mth.cos(b - 0.1F) * (hub + 5.0F), cx + Mth.sin(b + 0.12F) * (big - 4.0F), cy - Mth.cos(b + 0.12F) * (big - 4.0F), 3.4F, 0xFF22252A);
                    } else {
                        for (int hole = -1; hole <= 1; hole++) {
                            float r = at + hole * 8.0F;
                            float c = b + hole * 0.07F;
                            Ink.disc(graphics, cx + Mth.sin(c) * r, cy - Mth.cos(c) * r, 3.0F, 0xFF22252A);
                        }
                    }
                } else {
                    mark(graphics, cx, cy, at, a, i == work.struck() ? AMBER : 0xFF7F6A35);
                }
            }
            // The drill, over the top of it.
            float tip = cy - at - 5.0F + 6.0F * down;
            Ink.patch(graphics, cx - 2.6F, tip - 6.0F, cx + 2.6F, tip - 6.0F, cx, tip + 1.0F, cx, tip + 1.0F, 0xFFE8EBEF);
            Ink.patch(graphics, cx - 2.6F, tip - 22.0F, cx + 2.6F, tip - 22.0F, cx + 2.6F, tip - 6.0F, cx - 2.6F, tip - 6.0F, 0xFFB8BEC8);
            Ink.patch(graphics, cx - 9.0F, tip - 44.0F, cx + 9.0F, tip - 44.0F, cx + 6.0F, tip - 22.0F, cx - 6.0F, tip - 22.0F, 0xFF59616C);
            Ink.patch(graphics, cx - 9.0F, tip - 44.0F, cx - 4.0F, tip - 44.0F, cx - 3.0F, tip - 22.0F, cx - 6.0F, tip - 22.0F, 0xFF8B94A0);
        });
        Component left = say("marks", work.struck(), BrakeWork.MARKS);
        graphics.drawString(font, left, x1 - 8 - font.width(left), y0 + 6, MUTED_ON_DARK, false);
        if (phase == Phase.MAKING) {
            float off = work.struck() == 0 ? 0.0F : work.missed(work.struck() - 1);
            String what = work.struck() == 0 || sinceStruck > 26 && off < 0.5F ? "drill" : off >= 0.5F ? "drill_gone" : Math.abs(off) < 0.08F ? "drill_good" : off < 0.0F ? "drill_early" : "drill_late";
            caption(graphics, say("say." + what), x0, x1, y1, what.equals("drill") ? PALE : what.equals("drill_good") ? GREEN : what.equals("drill_gone") ? RED : AMBER);
        }
    }

    private static void mark(GuiGraphics graphics, float cx, float cy, float at, float a, int color) {
        float x = cx + Mth.sin(a) * at;
        float y = cy - Mth.cos(a) * at;
        Ink.arc(graphics, x, y, 4.2F, 5.4F, 0.0F, 1.0F, color);
        Ink.disc(graphics, x, y, 1.2F, color);
    }

    /** The caliper cut open, with the hole for each piston and how deep that should go. */
    private void drawBore(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        heading(graphics, "stage.bore", x0, y0);
        int paint = 0xFF000000 | BrakeLook.part(making).factoryColor();
        int bores = work.bores();
        int each = 58;
        int left = (x0 + x1) / 2 - bores * each / 2;
        int right = left + bores * each;
        int top = y0 + 62;
        int bottom = y1 - 22;
        int tall = bottom - 8 - top;
        graphics.fillGradient(left - 14, top, right + 14, bottom, Ink.shade(paint, 0.95F), Ink.shade(paint, 0.5F));
        graphics.fill(left - 14, top, right + 14, top + 2, Ink.shade(paint, 1.25F));
        // (Cut through, it's bare metal inside its paint.)
        graphics.fillGradient(left - 10, top + 2, right + 10, bottom - 4, 0xFF9AA1AB, 0xFF646B75);
        int now = work.stage() == BrakeWork.Stage.OVER ? bores : work.bored();
        float depth = Mth.lerp(partialTick, Math.min(depthBefore, work.depth()), work.depth());
        for (int i = 0; i < bores; i++) {
            int cx = left + i * each + each / 2;
            float to = i < now ? boredTo[i] : i == now ? depth : 0.0F;
            int deep = Math.round(to * tall);
            if (deep > 0) {
                graphics.fillGradient(cx - 15, top, cx + 15, top + deep, 0xFF2A2E35, 0xFF15181C);
                graphics.fill(cx - 15, top, cx - 14, top + deep, 0xFFD4D9E0);
                graphics.fill(cx + 14, top, cx + 15, top + deep, 0xFFD4D9E0);
                graphics.fill(cx - 15, top + deep, cx + 15, top + deep + 1, 0xFFD4D9E0);
            }
            int want = top + Math.round(work.wanted(i) * tall);
            float off = to - work.wanted(i);
            int color = i > now ? 0xFF3F8A56 : i == now ? GREEN : Math.abs(off) < 0.03F ? 0xFF4FBF6B : off > 0.0F ? RED : AMBER;
            graphics.fill(cx - 21, want, cx + 21, want + 1, color);
            graphics.fill(cx - 23, want - 2, cx - 21, want + 3, color);
            graphics.fill(cx + 21, want - 2, cx + 23, want + 3, color);
        }
        if (now < bores) {
            int cx = left + now * each + each / 2;
            float tip = top + depth * tall - (depth <= 0.0F ? 10.0F : 0.0F);
            boolean cutting = holding && depth > 0.0F;
            long time = net.minecraft.Util.getMillis();
            graphics.drawManaged(() -> {
                Ink.patch(graphics, cx - 5.0F, y0 + 18.0F, cx + 5.0F, y0 + 18.0F, cx + 5.0F, tip - 6.0F, cx - 5.0F, tip - 6.0F, 0xFF8D949E);
                Ink.patch(graphics, cx - 5.0F, y0 + 18.0F, cx - 2.0F, y0 + 18.0F, cx - 2.0F, tip - 6.0F, cx - 5.0F, tip - 6.0F, 0xFFC3C9D1);
                Ink.patch(graphics, cx - 13.0F, tip - 7.0F, cx + 13.0F, tip - 7.0F, cx + 13.0F, tip, cx - 13.0F, tip, 0xFF59616C);
                float swing = cutting ? Mth.cos(time * 0.03F) : 1.0F;
                Ink.patch(graphics, cx + 9.0F * swing, tip - 5.0F, cx + 14.0F * swing, tip - 5.0F, cx + 14.0F * swing, tip + 1.0F, cx + 10.0F * swing, tip + 1.0F, 0xFFE0B64A);
                Ink.patch(graphics, cx - 16.0F, y0 + 16.0F, cx + 16.0F, y0 + 16.0F, cx + 12.0F, y0 + 26.0F, cx - 12.0F, y0 + 26.0F, 0xFF3B4550);
                if (cutting) {
                    for (int i = 0; i < 6; i++) {
                        float t = ((time + i * 83L) % 420L) / 420.0F;
                        int side = i % 2 == 0 ? -1 : 1;
                        float sx = cx + side * (12.0F + t * 14.0F);
                        float sy = top - t * 16.0F + t * t * 22.0F;
                        Ink.line(graphics, sx, sy, sx + side * 3.0F, sy - 1.5F, 1.2F, (Math.round(255 * (1.0F - t)) << 24) | 0xD8DEE6);
                    }
                }
            });
        }
        Component done = say("marks", Math.min(now, bores), bores);
        graphics.drawString(font, done, x1 - 8 - font.width(done), y0 + 6, MUTED_ON_DARK, false);
        if (phase == Phase.MAKING && now < bores) {
            boolean near = holding && depth > work.wanted() - 0.08F;
            boolean over = depth > work.wanted() + 0.012F;
            caption(graphics, say("say." + (over ? "bore_deep" : near ? "bore_now" : holding && depth > 0.0F ? "boring" : "bore")), x0, x1, y1, over ? RED : near ? GREEN : PALE);
        }
    }

    // ---- how it came out ----

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        boolean trued = count == BrakeMenu.TRUE_UP;
        Component how = say("verdict." + (trued && verdict.equals("good") ? "flat" : verdict));
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        Component then = say(trued ? score >= BrakeMenu.FLAT ? "then.flat" : "then.half" : "then");
        int half = 124;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(how, half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(then, half * 2 - 20));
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
