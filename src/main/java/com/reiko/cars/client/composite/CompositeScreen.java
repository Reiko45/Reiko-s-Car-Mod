package com.reiko.cars.client.composite;

import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.CompositeMenu;
import com.reiko.cars.composite.CompositeMenu.Work;
import com.reiko.cars.composite.CompositeShop;
import com.reiko.cars.composite.Fiber;
import com.reiko.cars.composite.HandJob;
import com.reiko.cars.composite.Mold;
import com.reiko.cars.composite.Weave;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.network.CompositePayload;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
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
 * The screen of the Layup Table, and of the Autoclave. First there's something to pick out of what the player's carrying, and if it's an empty mold, what to
 * lay up in it: that's all shown on the part itself. Then it's done by hand, a step every tick (see {@link WorkView}), and at the end there's how it came out.
 */
public final class CompositeScreen extends ShopScreenBase<CompositeMenu> {
    static final int WIDTH = 340;
    static final int HEIGHT = 222;
    static final int BUTTONS_Y = HEIGHT - 26;
    private static final int COST_Y = HEIGHT - 47;
    private static final int TOP = 18;
    private static final int LEFT = 8;
    private static final int LEFT_WIDTH = 96;
    private static final int VIEW_X = 110;
    private static final int VIEW_WIDTH = 104;
    private static final int VIEW_HEIGHT = 96;
    private static final int STRIP_Y = TOP + VIEW_HEIGHT + 4;
    private static final int ACROSS = 5;
    private static final int DOWN = 2;
    private static final int ROWS_X = 220;
    private static final int ROW = 14;
    /** One sort of fiber, and one sort of weave, to pick: how high the one is, and how big the other. */
    private static final int LINE = 17;
    private static final int PIECE = 28;
    private static final int WEAVES_Y = TOP + LINE * 4 + 14;
    static final int DIM = 0xFF5B6470;
    static final int BAD = 0xFFB3261E;
    static final int PALE = 0xFFE8EBEF;
    static final int MUTED = 0xFF98A1AD;
    static final int GREEN = 0xFF7BD88F;
    static final int AMBER = 0xFFFFC83D;
    static final int RED = 0xFFFF7A6B;

    /** What's going on. */
    enum Phase {
        PICKING, WORKING,
        /** It's done, but the server hasn't said how it came out yet. */
        WAITING, DONE
    }

    /** What's to go over the cloth. */
    public enum Coat {
        CLEAR(false, false), SATIN(false, true), PAINT(true, false), MATTE(true, true);

        final boolean paint;
        final boolean dull;

        Coat(boolean paint, boolean dull) {
            this.paint = paint;
            this.dull = dull;
        }
    }

    /** Something to pick: what it's called, what it is now, and going on to the next of them or back. */
    private record Row(Component label, Supplier<Component> value, IntConsumer step, Component hint, BooleanSupplier on) {
    }

    // What was last picked, for the next time somebody opens one.
    private static Fiber fiber = Fiber.CARBON;
    private static Weave weave = Weave.TWILL;
    private static boolean turned;
    private static Fiber backing = Fiber.CARBON;
    private static int layers = 4;
    private static boolean core;
    private static Coat coat = Coat.CLEAR;
    @Nullable
    private static DyeColor color;
    private static boolean signed = true;

    Phase phase = Phase.PICKING;
    @Nullable
    HandJob job;
    @Nullable
    private WorkView view;
    @Nullable
    private Work work;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private final List<Row> rows = new ArrayList<>();
    private int slot = -1;
    private int page;
    private ItemStack working = ItemStack.EMPTY;
    /** What'll have come of it, to show while it's being made. */
    @Nullable
    private Fitted outcome;
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";

    private float yaw = -32.0F;
    private float yawBefore = yaw;
    private boolean turning;
    /** Whether the left button or the space bar's held down, while it's being worked on; and where the mouse is then. */
    boolean holding;
    boolean pressing;
    double pointerX;
    double pointerY;

    private Button go;
    private Button back;
    private Button leave;
    private Button sand;
    private Button other;

    private CompositeScreen(CompositeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        seen = menu.times();
        row("direction", () -> Component.translatable("gui.reikocars.composite." + (turned ? "slanted" : "straight")), by -> turned = !turned, () -> weave != Weave.CHOPPED && weave != Weave.HONEYCOMB);
        row("backing", () -> backing.shortName(), by -> {
            do {
                backing = next(Fiber.values(), backing, by);
            } while (!backing.isBacking());
        }, () -> true);
        row("layers", () -> Component.literal(Integer.toString(layers)), by -> layers = Mth.clamp(layers + by, Composite.FEWEST, Composite.MOST), () -> true);
        row("core", () -> Component.translatable(core ? "gui.reikocars.composite.honeycomb" : "gui.reikocars.composite.none"), by -> core = !core, () -> true);
        row("coat", () -> Component.translatable("gui.reikocars.composite.coat." + coat.name().toLowerCase(java.util.Locale.ROOT)), by -> coat = next(Coat.values(), coat, by), () -> true);
        row("color", CompositeScreen::colorName, by -> {
            int now = Math.floorMod((color == null ? 0 : color.getId() + 1) + by, 17);
            color = now == 0 ? null : DyeColor.byId(now - 1);
        }, () -> true);
    }

    /** The screen for {@code menu}, whichever of the two that's of. */
    public static CompositeScreen of(CompositeMenu menu, Inventory inventory, Component title) {
        return new CompositeScreen(menu, inventory, title);
    }

    private static Component colorName() {
        return color != null ? Component.translatable("color.minecraft." + color.getName()) : Component.translatable(coat.paint ? "color.minecraft.white" : "gui.reikocars.composite.natural");
    }

    // ---- what's to be made ----

    /** What's drawn up to be laid up next. */
    private static Composite plan() {
        // (A hybrid's other threads are that color even under paint that hides them: nobody'd pay for that.)
        return Composite.CARBON.withCloth(fiber, weave, turned).withLayers(backing, layers, core).withCoat(coat.paint ? null : color, coat.dull);
    }

    @Nullable
    private static DyeColor gel() {
        return !coat.paint ? null : color == null ? DyeColor.WHITE : color;
    }

    /** Picks all of that. (For showing it off.) */
    public static void choose(Composite plan, Coat over, @Nullable DyeColor dye) {
        fiber = plan.fiber();
        weave = plan.weave();
        turned = plan.turned();
        backing = plan.backing();
        layers = plan.layers();
        core = plan.core();
        coat = over;
        color = dye;
    }

    @Nullable
    private Work work() {
        return menu.work(menu.carried(slot));
    }

    /** What's in the way of doing it now, or null. */
    @Nullable
    private Component trouble() {
        ItemStack stack = menu.carried(slot);
        return menu.things().isEmpty() ? Component.translatable("gui.reikocars.composite.nothing." + menu.shop.getSerializedName()) : menu.wrong(stack);
    }

    private List<SizedIngredient> materials() {
        return CompositeMenu.materials(work(), menu.carried(slot), plan(), gel());
    }

    /** What {@code stack} is, or will be once {@code work}'s been done to it: null for nothing at all. */
    @Nullable
    private static Fitted shown(ItemStack stack, @Nullable Work work) {
        Mold mold = Mold.of(stack);
        if (mold == null) {
            return CustomPartItem.of(stack) == null ? null : CustomPartItem.fitted(stack, 0);
        }
        Mold.Layup layup = mold.layup() != null ? mold.layup() : new Mold.Layup(plan(), Optional.ofNullable(gel()), 0L, false);
        return mold.cast(layup.composite(), layup.paint());
    }

    // ---- buttons ----

    @Override
    protected void init() {
        super.init();
        go = addRenderableWidget(Button.builder(Component.empty(), button -> start()).bounds(leftPos + 8, topPos + BUTTONS_Y, 124, 18).build());
        sand = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.composite.sand"), button -> {
            PacketDistributor.sendToServer(CompositePayload.of(CompositePayload.SAND, slot));
            showFeedback(Component.translatable("gui.reikocars.composite.sanded"), true);
        }).bounds(leftPos + WIDTH - 108, topPos + BUTTONS_Y, 100, 18).build());
        sand.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.composite.sand.hint")));
        back = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.composite.back"), button -> phase(Phase.PICKING)).bounds(leftPos + WIDTH / 2 - 60, topPos + BUTTONS_Y, 120, 18).build());
        leave = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.leave"), button -> leave()).bounds(leftPos + WIDTH - 98, topPos + BUTTONS_Y, 90, 18).build());
        other = addRenderableWidget(Button.builder(Component.empty(), button -> pressing = true).bounds(leftPos + 8, topPos + BUTTONS_Y, 140, 18).build());
        refresh();
    }

    void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        pressing = false;
        if (phase == Phase.PICKING && view != null) {
            view.close();
            view = null;
        }
        refresh();
    }

    private void refresh() {
        boolean picking = phase == Phase.PICKING;
        if (picking) {
            List<Integer> things = menu.things();
            page = Mth.clamp(page, 0, Math.max(0, (things.size() - 1) / (ACROSS * DOWN)));
            if (!things.contains(slot)) {
                slot = things.isEmpty() ? -1 : things.getFirst();
            }
        }
        Work next = picking ? work() : work;
        go.visible = picking;
        go.setMessage(Component.translatable("gui.reikocars.composite.do." + (next == null ? menu.shop == CompositeShop.TABLE ? "layup" : "bake" : name(next))));
        go.active = next != null && trouble() == null && menu.canPay(materials());
        sand.visible = picking && menu.shop == CompositeShop.TABLE;
        sand.active = isPaintedOver();
        back.visible = phase == Phase.DONE;
        leave.visible = phase == Phase.WORKING && !job.isUsed();
        other.visible = phase == Phase.WORKING && view != null && view.button() != null;
        if (other.visible) {
            other.setMessage(view.button());
            other.active = view.canPress();
        }
    }

    private boolean isPaintedOver() {
        ItemStack stack = menu.carried(slot);
        return Mold.of(stack) == null && CustomPartItem.of(stack) != null && CustomPartItem.fitted(stack, 0).composite() != null && !CustomPartItem.fitted(stack, 0).isWoven();
    }

    static String name(Work work) {
        return work.name().toLowerCase(java.util.Locale.ROOT);
    }

    private static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- doing it ----

    /** Picks what's in the player's {@code slot}. */
    public void pick(int slot) {
        this.slot = slot;
        refresh();
    }

    /** Starts on what's picked. */
    public void start() {
        Work next = work();
        if (next == null || trouble() != null || !menu.canPay(materials())) {
            return;
        }
        work = next;
        working = menu.carried(slot).copy();
        outcome = shown(working, next);
        Composite plan = plan();
        job = CompositeMenu.job(next, working, plan);
        view = WorkView.of(this, next, job, working, plan, outcome);
        trace.reset();
        told = false;
        seen = menu.times();
        clearFeedback();
        PacketDistributor.sendToServer(new CompositePayload(CompositePayload.START, slot, plan, Optional.ofNullable(gel()), signed, new byte[0]));
        phase(Phase.WORKING);
        view.started();
    }

    private void leave() {
        PacketDistributor.sendToServer(CompositePayload.of(CompositePayload.STOP, 0));
        phase(Phase.PICKING);
    }

    private void step() {
        int input = view.input() & 0xFFFF;
        pressing = false;
        job.step(input);
        trace.write(input >> 8);
        trace.write(input & 255);
        view.stepped();
        if (job.isUsed() && !told) {
            told = true;
            PacketDistributor.sendToServer(CompositePayload.of(CompositePayload.USED, 0));
        }
        refresh();
        if (job.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = job.verdict();
        PacketDistributor.sendToServer(new CompositePayload(CompositePayload.DONE, 0, Composite.CARBON, Optional.empty(), signed, trace.toByteArray()));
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
            step();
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

    public boolean isWorking() {
        return phase == Phase.WORKING;
    }

    @Nullable
    public HandJob job() {
        return job;
    }

    /** Puts the hand at a place on the screen, and holds it down there or not. (For showing it off.) */
    public void hand(double x, double y, boolean holding) {
        pointerX = x;
        pointerY = y;
        this.holding = holding;
    }

    /** Presses the button there is for this work. */
    public void press() {
        pressing = true;
    }

    /** Where on the screen a place on the work is: column and row of a mold's bed, or for its edge, shares of the longer side about the middle. */
    public double[] onScreen(double x, double y) {
        return view.onScreen(x, y);
    }

    /** Whatever's under way stays the way it is. */
    @Override
    public void onClose() {
        if (phase == Phase.WORKING && job.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        phase = phase == Phase.WORKING ? Phase.PICKING : phase; // (so its noises stop)
        if (view != null) {
            view.close();
            view = null;
        }
    }

    boolean isGoing() {
        return phase == Phase.WORKING && minecraft != null && minecraft.screen == this;
    }

    /** Plays {@code sound} from the bench for as long as this goes on. */
    void hum(SoundEvent sound, java.util.function.DoubleSupplier loud, java.util.function.DoubleSupplier high) {
        minecraft.getSoundManager().play(new WheelSound(sound, Vec3.atCenterOf(menu.pos()), () -> isGoing() ? loud.getAsDouble() : -1.0, high, () -> { }));
    }

    // ---- the mouse and the keys ----

    private void row(String key, Supplier<Component> value, IntConsumer step, BooleanSupplier on) {
        rows.add(new Row(Component.translatable("gui.reikocars.composite.row." + key), value, step, Component.translatable("gui.reikocars.composite.row." + key + ".hint"), on));
    }

    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    /** Whether there's cloth to pick just now. */
    private boolean isPlanning() {
        return phase == Phase.PICKING && work() == Work.LAYUP;
    }

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - ROWS_X;
        int i = Mth.floor((mouseY - topPos - TOP) / ROW);
        return !isPlanning() || x < 0 || x >= WIDTH - LEFT - ROWS_X || i < 0 || i >= rows.size() || !rows.get(i).on.getAsBoolean() ? -1 : i;
    }

    private static int valueX() {
        return ROWS_X + 40;
    }

    private int fiberAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - LEFT;
        int i = Mth.floor((mouseY - topPos - TOP) / LINE);
        return !isPlanning() || x < 0 || x >= LEFT_WIDTH || i < 0 || i >= Fiber.values().length ? -1 : i;
    }

    private int weaveAt(double mouseX, double mouseY) {
        int x = Mth.floor((mouseX - leftPos - LEFT) / (PIECE + 5.0));
        int y = Mth.floor((mouseY - topPos - WEAVES_Y) / (PIECE + 3.0));
        return !isPlanning() || x < 0 || x > 2 || y < 0 || y > 1 || y * 3 + x >= Weave.values().length ? -1 : y * 3 + x;
    }

    /** The player's slot with the thing the mouse is on in the strip, or -1. */
    private int stripAt(double mouseX, double mouseY) {
        int x = Mth.floor((mouseX - leftPos - VIEW_X) / 18);
        int y = Mth.floor((mouseY - topPos - STRIP_Y) / 18);
        int i = page * ACROSS * DOWN + y * ACROSS + x;
        List<Integer> things = menu.things();
        return phase != Phase.PICKING || x < 0 || y < 0 || x >= ACROSS || y >= DOWN || i >= things.size() ? -1 : things.get(i);
    }

    private boolean isInWork(double mouseX, double mouseY) {
        return mouseY >= topPos + TOP && mouseY < topPos + BUTTONS_Y - 4 && mouseX >= leftPos && mouseX < leftPos + WIDTH;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        pointerX = mouseX;
        pointerY = mouseY;
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.WORKING && button <= 1 && isInWork(mouseX, mouseY)) {
            pointerX = mouseX;
            pointerY = mouseY;
            if (button == 0) {
                holding = true;
            } else {
                pressing = view.canPress();
            }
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
        int picked = fiberAt(mouseX, mouseY);
        int woven = weaveAt(mouseX, mouseY);
        int thing = stripAt(mouseX, mouseY);
        if (button == 0 && (picked >= 0 || woven >= 0 || thing >= 0)) {
            fiber = picked >= 0 ? Fiber.values()[picked] : fiber;
            weave = woven >= 0 ? Weave.values()[woven] : weave;
            slot = thing >= 0 ? thing : slot;
            click();
            refresh();
            return true;
        }
        if (phase == Phase.PICKING && button == 0 && mouseX >= leftPos + VIEW_X && mouseX < leftPos + VIEW_X + VIEW_WIDTH && mouseY >= topPos + TOP && mouseY < topPos + TOP + VIEW_HEIGHT) {
            turning = true;
            return true;
        }
        if (phase == Phase.PICKING && button == 0 && isOnSigning(mouseX, mouseY)) {
            signed = !signed;
            click();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        pointerX = mouseX;
        pointerY = mouseY;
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
        if (phase == Phase.PICKING && scrollY != 0.0 && mouseX >= leftPos + VIEW_X && mouseX < leftPos + VIEW_X + VIEW_WIDTH && mouseY >= topPos + STRIP_Y && mouseY < topPos + STRIP_Y + DOWN * 18) {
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
        if (phase == Phase.WORKING && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            pressing = view.canPress();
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
        int spun = fiberAt(mouseX, mouseY);
        int woven = weaveAt(mouseX, mouseY);
        if (row >= 0 && mouseX - leftPos < valueX()) {
            graphics.renderTooltip(font, font.split(rows.get(row).hint, 190), mouseX, mouseY);
        } else if (picked >= 0) {
            graphics.renderTooltip(font, menu.carried(picked), mouseX, mouseY);
        } else if (spun >= 0) {
            graphics.renderTooltip(font, font.split(Component.translatable("composite.reikocars.fiber." + name(Fiber.values()[spun]) + ".hint"), 190), mouseX, mouseY);
        } else if (woven >= 0) {
            Component what = Component.empty().append(weaveName(Weave.values()[woven]).copy().withStyle(ChatFormatting.WHITE)).append("\n")
                    .append(Component.translatable("composite.reikocars.weave." + name(Weave.values()[woven]) + ".hint").withStyle(ChatFormatting.GRAY));
            graphics.renderTooltip(font, font.split(what, 190), mouseX, mouseY);
        } else if (material >= 0) {
            SizedIngredient wants = materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(),
                    Component.translatable("gui.reikocars.wheels.carried", menu.carried(wants), wants.count()).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }

    private static String name(Enum<?> each) {
        return each.name().toLowerCase(java.util.Locale.ROOT);
    }

    private static Component weaveName(Weave weave) {
        return Composite.CARBON.withCloth(fiber, weave, false).cloth();
    }

    static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        if (phase == Phase.PICKING) {
            if (isPlanning()) {
                drawCloth(graphics, mouseX, mouseY);
                drawRows(graphics, mouseX, mouseY);
                drawNumbers(graphics, plan(), Mold.of(menu.carried(slot)).part(), topPos + TOP + rows.size() * ROW + 5);
            } else {
                drawAbout(graphics);
            }
            drawPart(graphics, partialTick);
            drawStrip(graphics, mouseX, mouseY);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + 18;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF353A43, 0xFF1A1D22);
        graphics.enableScissor(x0, y0, x1, y1);
        view.draw(graphics, partialTick, x0, y0, x1, y1);
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        ItemStack stack = phase == Phase.PICKING ? menu.carried(slot) : working;
        if (!stack.isEmpty()) {
            Component name = fit(Component.literal(stack.getHoverName().getString()), WIDTH - 24 - font.width(title));
            graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        }
        if (phase == Phase.PICKING) {
            drawFeedback(graphics, 8, HEIGHT - 6, LABEL_COLOR);
        }
    }

    /** The sorts of cloth to pick from: what it's spun from, and how it's woven, each in the other's as it's picked now. */
    private void drawCloth(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + LEFT;
        int hovered = fiberAt(mouseX, mouseY);
        for (Fiber each : Fiber.values()) {
            int y = topPos + TOP + each.ordinal() * LINE;
            boolean mine = each == fiber;
            graphics.fill(x, y, x + LEFT_WIDTH, y + LINE - 1, mine ? 0xFF202020 : 0xFF6A7078);
            graphics.fill(x + 1, y + 1, x + LEFT_WIDTH - 1, y + LINE - 2, mine ? 0xFFF4E3A1 : each.ordinal() == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            graphics.blit(ClothTexture.piece(plan().withCloth(each, weave == Weave.CHOPPED ? Weave.TWILL : weave, turned)), x + 2, y + 2, 22, LINE - 5, 0.0F, 0.0F, 33, 18, ClothTexture.SIZE, ClothTexture.SIZE);
            graphics.drawString(font, fit(font.width(each.displayName()) > LEFT_WIDTH - 30 ? each.shortName() : each.displayName(), LEFT_WIDTH - 30), x + 28, y + 4, 0xFF202020, false);
        }
        graphics.drawString(font, fit(weaveName(weave), LEFT_WIDTH), x, topPos + WEAVES_Y - 11, LABEL_COLOR, false);
        int over = weaveAt(mouseX, mouseY);
        for (Weave each : Weave.values()) {
            int px = x + each.ordinal() % 3 * (PIECE + 5);
            int py = topPos + WEAVES_Y + each.ordinal() / 3 * (PIECE + 3);
            graphics.fill(px, py, px + PIECE + 2, py + PIECE, each == weave ? 0xFFFFC83D : each.ordinal() == over ? 0xFFFFFFFF : 0xFF3A3F46);
            graphics.blit(ClothTexture.piece(plan().withCloth(fiber, each, turned)), px + 1, py + 1, PIECE, PIECE - 2, 0.0F, 0.0F, 42, 39, ClothTexture.SIZE, ClothTexture.SIZE);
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

    /** How light and how strong {@code plan} comes out as {@code part}, against steel: a bar for each. */
    private void drawNumbers(GuiGraphics graphics, Composite plan, CustomPart part, int y) {
        int x = leftPos + ROWS_X;
        int to = leftPos + WIDTH - LEFT;
        float weight = plan.weight(part);
        float strength = plan.strength();
        for (int i = 0; i < 2; i++) {
            float much = i == 0 ? weight : strength;
            Component what = Component.translatable("gui.reikocars.composite." + (i == 0 ? "weight" : "strength"));
            String percent = Math.round(much * 100.0F) + "%";
            graphics.drawString(font, what, x, y, LABEL_COLOR, false);
            graphics.drawString(font, percent, to - font.width(percent), y, i == 0 || much >= 1.0F ? 0xFF1E7A34 : much >= 0.7F ? 0xFF8A5A10 : BAD, false);
            graphics.fill(x, y + 10, to, y + 14, 0xFF4A4F56);
            graphics.fill(x, y + 10, x + Math.round((to - x) * Math.min(1.0F, much / 2.0F)), y + 14, i == 0 ? 0xFF4FA3E0 : much >= 1.0F ? 0xFF5BBF6B : much >= 0.7F ? 0xFFE8C04A : 0xFFE0874F);
            graphics.fill(x + (to - x) / 2, y + 9, x + (to - x) / 2 + 1, y + 15, 0xFF101010); // (steel)
            y += 18;
        }
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.composite.steel"), to - x), x, y - 1, DIM, false);
    }

    /** What there is to say about what's picked, when there's no cloth to pick for it. */
    private void drawAbout(GuiGraphics graphics) {
        Work next = work();
        int x = leftPos + LEFT;
        int y = topPos + TOP;
        String key = "gui.reikocars.composite.about." + (next == null ? menu.shop.getSerializedName() : name(next));
        for (FormattedCharSequence line : font.split(Component.translatable(key), LEFT_WIDTH)) {
            graphics.drawString(font, line, x, y, LABEL_COLOR, false);
            y += 9;
        }
        Mold mold = Mold.of(menu.carried(slot));
        x = leftPos + ROWS_X;
        y = topPos + TOP;
        int wide = WIDTH - LEFT - ROWS_X;
        if (mold != null && mold.layup() != null) {
            Composite made = mold.layup().hardened();
            graphics.drawString(font, fit(made.material(), wide), x, y, LABEL_COLOR, false);
            graphics.drawString(font, fit(made.cloth(), wide), x, y + 10, DIM, false);
            y = bar(graphics, x, y + 24, wide, "wet", made.wet(), true);
            y = bar(graphics, x, y, wide, "cure", made.cure(), mold.layup().baked() || next == Work.TRIM);
            y = bar(graphics, x, y, wide, "mold", made.mold(), true);
            y = next == Work.TRIM ? bar(graphics, x, y, wide, "edges", 0, false) : y;
        } else if (next == Work.MOLD) {
            CustomPart part = CustomPartItem.of(menu.carried(slot));
            for (FormattedCharSequence line : font.split(Component.translatable("gui.reikocars.composite.saves", Math.round((1.0F - Composite.CARBON.weight(part)) * part.mass()), Math.round((1.0F - Composite.FIBERGLASS.weight(part)) * part.mass())), wide)) {
                graphics.drawString(font, line, x, y, DIM, false);
                y += 9;
            }
        }
        if (next == Work.TRIM) {
            drawSigning(graphics);
        }
    }

    /** How good one side of it is, so far: a bar, or a question mark if that's still to come. */
    private int bar(GuiGraphics graphics, int x, int y, int wide, String key, int much, boolean known) {
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.composite." + key), wide - 26), x, y, LABEL_COLOR, false);
        String percent = known ? much + "%" : "?";
        graphics.drawString(font, percent, x + wide - font.width(percent), y, DIM, false);
        graphics.fill(x, y + 10, x + wide, y + 14, 0xFF4A4F56);
        graphics.fill(x, y + 10, x + (known ? wide * much / 100 : 0), y + 14, much >= 85 ? 0xFF5BBF6B : much >= 55 ? 0xFFE8C74A : 0xFFE0634F);
        return y + 19;
    }

    private boolean isOnSigning(double mouseX, double mouseY) {
        return work() == Work.TRIM && mouseX >= leftPos + ROWS_X && mouseX < leftPos + WIDTH - LEFT && mouseY >= topPos + COST_Y - 14 && mouseY < topPos + COST_Y;
    }

    private void drawSigning(GuiGraphics graphics) {
        int x = leftPos + ROWS_X;
        int y = topPos + COST_Y - 13;
        graphics.fill(x, y, x + 10, y + 10, 0xFF202020);
        graphics.fill(x + 1, y + 1, x + 9, y + 9, 0xFFE4E8EE);
        if (signed) {
            graphics.fill(x + 3, y + 3, x + 7, y + 7, 0xFF1E7A34);
        }
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.composite.sign"), WIDTH - LEFT - ROWS_X - 14), x + 14, y + 1, LABEL_COLOR, false);
    }

    /** Draws it turning, as it'd look when it's done. */
    private void drawPart(GuiGraphics graphics, float partialTick) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        sunken(graphics, x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xFF98A1AB, 0xFF4B525B);
        Fitted fitted = shown(menu.carried(slot), work());
        if (fitted != null) {
            graphics.enableScissor(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT);
            PartPreview.draw(graphics, fitted, x0 + VIEW_WIDTH / 2.0F, y0 + VIEW_HEIGHT / 2.0F, VIEW_WIDTH - 14, VIEW_HEIGHT - 14, Mth.lerp(partialTick, yawBefore, yaw));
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

    private void drawStrip(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Integer> things = menu.things();
        int hovered = stripAt(mouseX, mouseY);
        for (int i = 0; i < ACROSS * DOWN; i++) {
            int x = leftPos + VIEW_X + i % ACROSS * 18;
            int y = topPos + STRIP_Y + i / ACROSS * 18;
            int at = page * ACROSS * DOWN + i;
            sunken(graphics, x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
            if (at < things.size()) {
                ItemStack stack = menu.carried(things.get(at));
                if (things.get(at) == slot) {
                    graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFFF4E3A1);
                } else if (things.get(at) == hovered) {
                    graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFFC4CBD4);
                }
                graphics.renderFakeItem(stack, x + 1, y + 1);
                graphics.renderItemDecorations(font, stack, x + 1, y + 1);
                if (menu.wrong(stack) != null) {
                    graphics.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), x + 1, y + 1, x + 17, y + 17, 0xA08B8B8B);
                }
            }
        }
        int pages = (things.size() + ACROSS * DOWN - 1) / (ACROSS * DOWN);
        for (int i = 0; i < pages && pages > 1; i++) {
            graphics.fill(leftPos + VIEW_X + 94, topPos + STRIP_Y + 2 + i * 6, leftPos + VIEW_X + 98, topPos + STRIP_Y + 6 + i * 6, i == page ? 0xFF202020 : 0xFF9AA0A8);
        }
    }

    // ---- what it takes ----

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        List<SizedIngredient> materials = materials();
        for (SizedIngredient material : materials) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        Component each = work() == null ? Component.empty() : Component.translatable(materials.isEmpty() ? "gui.reikocars.composite.nothing_needed" : free ? "gui.reikocars.paint_booth.free" : "gui.reikocars.composite.takes");
        graphics.drawString(font, fit(each, leftPos + WIDTH - 8 - x), x + 2, topPos + COST_Y + 5, DIM, false);
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + 8;
        List<SizedIngredient> all = materials();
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
        String key = name(work);
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 118;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(Component.translatable("gui.reikocars.composite.verdict." + (work == Work.MOLD ? "layup" : key) + "." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(Component.translatable("gui.reikocars.composite.then." + key, cureTime()), half * 2 - 20));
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

    /** How long a layup takes to harden by itself, to say. */
    private static Component cureTime() {
        return com.reiko.cars.composite.MoldItem.time(com.reiko.cars.config.CarsConfig.get(com.reiko.cars.config.CarsConfig.CURE_SECONDS) * 20L);
    }

    // ---- for the views ----

    net.minecraft.client.gui.Font font() {
        return font;
    }

    /** Writes {@code text} in the middle, over a dark strip. (Not once it's done: how it came out goes there.) */
    void say(GuiGraphics graphics, Component text, int cx, int y, int color) {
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
}
