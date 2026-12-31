package com.reiko.cars.client.casting;

import com.reiko.cars.car.CarType;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockLayout;
import com.reiko.cars.casting.BlockPreset;
import com.reiko.cars.casting.BlockWork;
import com.reiko.cars.casting.CastingMenu;
import com.reiko.cars.client.EngineTryout;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.ExhaustNote;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.CastingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleUnaryOperator;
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
 * The Engine Foundry's screen. First there's a block to draw up: how many cylinders and how they're set out, how big they are and what it's all made of, with what an engine
 * out of it would make, and what it'd go in. Then it's cast: the metal's melted and poured into the sand, at the pace the mold wants; and the boring bar's fed down every cylinder.
 */
public final class CastingScreen extends ShopScreenBase<CastingMenu> {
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
    /** Where on the way across the picture of the mold's pace, or the bar's, it's full or at the bottom. */
    private static final float FULL = 1.12F;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int POWER = 0xFFFFB347;
    private static final int TORQUE = 0xFF6EC6FF;

    /** The last that was drawn up, for the next time; whether it's shown with everything in it; and whether what's made is signed. */
    @Nullable
    private static BlockDesign last;
    private static boolean whole = true;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    private enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** Something to pick: its name in the language file, what it's set to, going on to the next or back, and what there is to say about that; and for a slider, how far along it is, or null. */
    private record Row(String key, Supplier<Component> value, IntConsumer step, Supplier<Component> about, @Nullable Supplier<Float> along, @Nullable java.util.function.Consumer<Float> slide) {
    }

    /** What an engine out of a design would do, with stock parts in it, and what it'd go in: that's only worked out once. */
    private record Known(BlockDesign design, EnginePower power, double most, double strongest, List<CarType> goesIn) {
    }

    private BlockDesign design;
    @Nullable
    private Known known;

    private Phase phase = Phase.DRAWING;
    @Nullable
    private BlockWork work;
    private BlockDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private final List<Row> rows = new ArrayList<>();

    private final CastingView view = new CastingView();
    private boolean turning;
    private int sliding = -1;

    /** Whether the button or the space bar's down, and how high the hand is, 0 to 1, while it's being made; and whether the ladle's to be swung over. */
    private boolean holding;
    private float aim;
    private boolean next;
    private int keyed;
    private double mouseWas = Double.NaN;
    /** How it was a step ago, to draw what's in between; and how fast it was poured, or bored, so many hundredths along. */
    private float fillBefore;
    private float flowBefore;
    private float depthBefore;
    private float feedBefore;
    private final float[] was = new float[113];
    private int sinceBored = 99;

    private Button make;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button sign;
    private Button hear;
    private Button pour;
    private final List<Button> tools = new ArrayList<>();

    public CastingScreen(CastingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof BlockDesign block ? block : last != null ? last : BlockPreset.EVERYDAY.design;
        making = design;
        seen = menu.times();
        row("sort", () -> design.layout().sort.displayName(), by -> {
            BlockLayout.Sort to = next(BlockLayout.Sort.values(), design.layout().sort, by);
            // (As many cylinders as before, if it comes in that many.)
            change(design.withLayout(to.layouts().stream().min(java.util.Comparator.comparingInt(layout -> Math.abs(layout.cylinders - design.layout().cylinders))).orElseThrow(), design.diesel()));
        }, () -> hint("sort", design.layout().sort));
        row("cylinders", () -> say("cylinders", design.layout().cylinders, design.layout().displayName(false)), by -> {
            List<BlockLayout> all = design.layout().sort.layouts();
            change(design.withLayout(all.get(Math.floorMod(all.indexOf(design.layout()) + by, all.size())), design.diesel()));
        }, () -> hint("layout", design.layout()));
        row("fuel", () -> say(design.diesel() ? "diesel" : "gasoline"), by -> {
            if (design.layout().hasDiesel()) {
                change(design.withLayout(design.layout(), !design.diesel()));
            } else {
                showFeedback(say("no_diesel", design.layout().displayName(false)), false);
            }
        }, () -> say(design.diesel() ? "diesel.hint" : "gasoline.hint"));
        rows.add(new Row("bore", () -> say("mm", design.bore()), by -> change(design.withBore(design.bore() + by)), () -> say("row.bore.about", narrowest(), widest()),
                () -> Mth.inverseLerp((float) design.bore(), narrowest(), widest()), at -> change(design.withBore(Math.round(Mth.lerp(at, narrowest(), widest()))))));
        rows.add(new Row("stroke", () -> say("mm", design.stroke()), by -> change(design.withStroke(design.stroke() + by)), () -> say("row.stroke.about", shortest(), longest()),
                () -> Mth.inverseLerp((float) design.stroke(), shortest(), longest()), at -> change(design.withStroke(Math.round(Mth.lerp(at, shortest(), longest()))))));
        row("metal", () -> design.metal().displayName(), by -> change(design.withMetal(next(BlockDesign.Metal.values(), design.metal(), by))), () -> hint("metal", design.metal()));
        row("walls", () -> design.walls().displayName(), by -> change(design.withWalls(next(BlockDesign.Walls.values(), design.walls(), by))), () -> hint("walls", design.walls()));
    }

    private void row(String key, Supplier<Component> value, IntConsumer step, Supplier<Component> about) {
        rows.add(new Row(key, value, step, about, null, null));
    }

    private int narrowest() {
        return design.layout().narrowest(design.diesel());
    }

    private int widest() {
        return design.layout().widest(design.diesel());
    }

    private int shortest() {
        return design.layout().shortest(design.diesel());
    }

    private int longest() {
        return design.layout().longest(design.diesel());
    }

    private static Component hint(String what, Enum<?> which) {
        return Component.translatable("casting.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT) + ".hint");
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.casting." + key, with);
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    // ---- drawing it up ----

    /** An engine out of what's drawn up, with everything a stock one has in it. */
    private Known tried() {
        if (known == null || !known.design.equals(design)) {
            CustomPart part = CastingView.part(design);
            EnginePower power = new EnginePower(Engines.stock(part, Grade.STOCK), Build.EMPTY);
            double most = 0.0;
            for (int i = 1; i <= 50; i++) {
                most = Math.max(most, power.power(power.redline * i / 50.0));
            }
            // How much boost the block itself takes, whatever's in it.
            Fitted strong = Engines.stock(part, Grade.STOCK);
            for (String id : List.of("crank_forged", "rods_forged", design.diesel() ? "pistons_diesel_forged" : "pistons_forged", "gasket_copper", "barrels_plated")) {
                CustomPart in = CustomParts.byId(id);
                PartSlot slot = in == null ? null : PartSlot.of(in.kind()).getFirst();
                if (slot != null && strong.inside().has(slot)) {
                    strong = strong.withInside(strong.inside().with(slot, Fitted.tight(in)));
                }
            }
            List<CarType> goesIn = Arrays.stream(CarType.values()).filter(CarType::isCustom).filter(type -> goesIn(type, part)).toList();
            known = new Known(design, power, most, new EnginePower(strong, Build.EMPTY).goodFor, goesIn);
        }
        return known;
    }

    private static boolean goesIn(CarType type, CustomPart part) {
        FrameKind frame = FrameKind.of(type);
        return frame.takes(PartSlot.ENGINE, part) && frame.hasRoomFor(part);
    }

    private static Component name(CarType frame) {
        return Component.translatable("item.reikocars." + frame.id());
    }

    private void change(BlockDesign to) {
        if (!to.equals(design)) {
            design = to;
            if (make != null) {
                refresh();
            }
        }
    }

    private void preset(int by) {
        BlockPreset now = BlockPreset.of(design);
        change((now == null ? BlockPreset.values()[by > 0 ? 0 : BlockPreset.values().length - 1] : next(BlockPreset.values(), now, by)).design);
    }

    private void paste(@Nullable String text) {
        BlockDesign shared = BlockDesign.shared(text == null ? "" : text);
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
        Fitted engine = Engines.stock(CastingView.part(design), Grade.STOCK);
        Build build = Build.EMPTY.with(PartSlot.ENGINE, engine).with(PartSlot.EXHAUST, Fitted.tight(CustomParts.get(design.layout().isBike() ? "pipes_slip_on" : "exhaust_straight")));
        ExhaustNote note = ExhaustNote.onStand(build);
        if (note.voice != null) {
            EngineTryout.start(note.voice, note.loudness, Vec3.atCenterOf(menu.pos()));
        }
    }

    // ---- buttons ----

    private Button button(Component text, Runnable does, int x, int y, int wide, int tall) {
        return addRenderableWidget(Button.builder(text, button -> does.run()).bounds(leftPos + x, topPos + y, wide, tall).build());
    }

    private Button tool(Component text, String hint, Runnable does, int x, int wide) {
        Button button = button(text, does, x, UNDER_Y, wide, 15);
        button.setTooltip(Tooltip.create(say(hint)));
        tools.add(button);
        return button;
    }

    @Override
    protected void init() {
        super.init();
        make = button(say("make"), this::start, 8, BUTTONS_Y, 92, 18);
        sign = button(Component.empty(), () -> {
            signed = !signed;
            refresh();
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
        pour = button(say("pour"), () -> next = true, 8, BUTTONS_Y, 120, 18);
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 104, 13);
        tool(Component.empty(), "whole.hint", () -> {
            whole = !whole;
            refresh();
        }, VIEW_X + 120, 74);
        refresh();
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
        tools.getLast().setMessage(say(whole ? "bare" : "whole"));
        make.active = menu.canMake(design);
        sign.setMessage(say(signed ? "signed" : "unsigned"));
        hear.setMessage(say(EngineTryout.isGoing() ? "hush" : "hear"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
        pour.visible = phase == Phase.MAKING && work != null && work.stage() == BlockWork.Stage.MELT;
        pour.active = pour.visible && work.isMelted();
    }

    private static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- making it ----

    private boolean is(BlockWork.Stage stage) {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this && work.stage() == stage;
    }

    private void loop(net.minecraft.sounds.SoundEvent sound, java.util.function.BooleanSupplier going, java.util.function.DoubleSupplier loud, java.util.function.DoubleSupplier high) {
        minecraft.getSoundManager().play(new WheelSound(sound, Vec3.atCenterOf(menu.pos()), () -> going.getAsBoolean() ? loud.getAsDouble() : -1.0, high, () -> { }));
    }

    /** Lights the burner under what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        EngineTryout.stop();
        making = design;
        work = new BlockWork(making);
        trace.reset();
        told = false;
        next = false;
        aim = 0.0F;
        keyed = 0;
        seen = menu.times();
        fillBefore = flowBefore = depthBefore = 0.0F;
        feedBefore = 0.5F;
        sinceBored = 99;
        Arrays.fill(was, -1.0F);
        mouseWas = Double.NaN;
        clearFeedback();
        send(CastingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        loop(ModSounds.WHEEL_BURNER.get(), () -> is(BlockWork.Stage.MELT), () -> holding ? 0.8 : 0.15, () -> holding ? 0.9 : 0.72);
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new CastingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(CastingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        BlockWork.Stage stage = work.stage();
        int bored = work.bored();
        fillBefore = work.fill();
        flowBefore = work.flow();
        depthBefore = work.depth();
        feedBefore = work.feed();
        aim = keyed == 0 ? aim : Mth.clamp(aim + keyed * 0.045F, 0.0F, 1.0F);
        int input = next && work.isMelted() && stage == BlockWork.Stage.MELT ? BlockWork.NEXT : BlockWork.input(holding, aim);
        next = false;
        work.step(input);
        trace.write(input);
        sinceBored++;
        if (stage == BlockWork.Stage.POUR) {
            mark(work.fill(), work.flow());
        } else if (stage == BlockWork.Stage.BORE && work.isCutting()) {
            mark(work.depth(), work.feed());
        }
        if (work.stage() != stage) {
            change(work.stage());
        }
        if (work.bored() > bored) {
            sinceBored = 0;
            depthBefore = 0.0F;
            holding = false;
            float off = work.missed(bored);
            boolean good = Math.abs(off) < 0.03F;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.HEADER_CLUNK.get(), good ? 1.3F : 0.8F, 0.6F));
            if (work.stage() == BlockWork.Stage.BORE) {
                Arrays.fill(was, -1.0F);
            }
        }
        if (work.isUsed() && !told) {
            told = true;
            send(CastingPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    private void mark(float along, float much) {
        was[Mth.clamp(Math.round(along * 100.0F), 0, was.length - 1)] = much;
    }

    /** It's gone on to {@code stage}. */
    private void change(BlockWork.Stage stage) {
        Arrays.fill(was, -1.0F);
        mouseWas = Double.NaN;
        holding = false;
        switch (stage) {
            case POUR -> {
                aim = 0.0F;
                loop(ModSounds.WHEEL_POUR.get(), () -> is(BlockWork.Stage.POUR), () -> 0.02 + 0.9 * work.flow(), () -> 0.7 + 0.35 * work.flow());
            }
            case BORE -> {
                aim = 0.4F;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.CASTING_SHAKEOUT.get(), 1.0F, 0.8F));
                loop(ModSounds.CASTING_BORE.get(), () -> is(BlockWork.Stage.BORE), () -> work.isCutting() ? 0.7 : 0.18, () -> work.isCutting() ? 0.86 + 0.3 * work.feed() : 1.12);
                loop(ModSounds.CASTING_CHATTER.get(), () -> is(BlockWork.Stage.BORE), () -> work.isCutting() ? Mth.clamp((work.feed() - work.feeds(work.depth()) - work.easy()) * 5.0F, 0.0F, 0.9F) : 0.0,
                        () -> 0.9 + 0.2 * work.feed());
            }
            default -> {
            }
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(CastingPayload.DONE, trace.toByteArray());
        waiting = Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        EngineTryout.tick();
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
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public BlockWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up, looks at it from somewhere else, or does what {@code input} says for as long as nobody says otherwise.

    public void show(BlockDesign design, boolean whole) {
        CastingScreen.whole = whole;
        change(design);
    }

    public void look(float yaw, float pitch) {
        view.look(yaw, pitch);
    }

    public void input(int input) {
        next = (input & 255) == BlockWork.NEXT;
        holding = !next && (input & BlockWork.DOWN) != 0;
        aim = next ? 0.0F : (input & 127) / (float) BlockWork.HIGH;
        mouseWas = Double.NaN;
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

    /** How far along the slider's track {@code mouseX} is: it's between the two arrows. */
    private float along(double mouseX) {
        return (float) Mth.clamp((mouseX - leftPos - valueX() - 13) / (ROWS_X + ROWS_WIDTH - valueX() - 26), 0.0, 1.0);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            holding = true;
            return true;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            Row of = rows.get(row);
            double x = mouseX - leftPos;
            if (of.slide != null && button == 0 && x >= valueX() + 11 && x < ROWS_X + ROWS_WIDTH - 11) {
                sliding = row;
                of.slide.accept(along(mouseX));
            } else {
                of.step.accept(button == 1 || x >= valueX() && x < valueX() + 10 ? -1 : 1);
            }
            click();
            refresh();
            return true;
        }
        if (overView(mouseX, mouseY) && button <= 1) {
            turning = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (sliding >= 0) {
            rows.get(sliding).slide.accept(along(mouseX));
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
        sliding = -1;
        turning = false;
        holding = false;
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
        if (overView(mouseX, mouseY)) {
            view.zoom(scrollY > 0.0 ? 1.12F : 1.0F / 1.12F);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private static int way(int key) {
        return switch (key) {
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> 1;
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> -1;
            default -> 0;
        };
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.MAKING) {
            if (key == GLFW.GLFW_KEY_SPACE) {
                holding = true;
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                next = true;
                return true;
            }
            if (way(key) != 0) {
                keyed = way(key);
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE) {
            holding = false;
        } else if (way(key) == keyed) {
            keyed = 0;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    // ---- drawing ----

    private boolean overCurve(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, ROWS_X, CURVE_Y, ROWS_WIDTH, CURVE_HEIGHT);
    }

    private boolean overFrames(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, ROWS_X, FIGURES_Y + 20, ROWS_WIDTH, 10);
    }

    private static String whole(double number) {
        return String.format(Locale.ROOT, "%,d", Math.round(number));
    }

    private static String litres(BlockDesign design) {
        return String.format(Locale.ROOT, design.litres() < 1.0F ? "%.2f" : "%.1f", design.litres());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (sliding >= 0 || turning) {
            return;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            Row of = rows.get(row);
            graphics.renderTooltip(font, font.split(mouseX - leftPos < valueX() ? say("row." + of.key + ".hint") : of.about.get(), 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design.materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (overCurve(mouseX, mouseY)) {
            EnginePower power = tried().power;
            double rpm = Mth.clamp((double) (mouseX - leftPos - ROWS_X) / ROWS_WIDTH, 0.0, 1.0) * power.redline;
            graphics.renderComponentTooltip(font, List.of(say("curve.at", whole(rpm / 50.0F) + "", whole(power.power(rpm)), whole(power.torque(rpm))),
                    say("curve.stock").copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (overFrames(mouseX, mouseY) && !tried().goesIn.isEmpty()) {
            List<Component> lines = new ArrayList<>();
            lines.add(say("frames"));
            List<CarType> all = tried().goesIn;
            for (int i = 0; i < Math.min(all.size(), 12); i++) {
                lines.add(Component.literal(" ").append(name(all.get(i))).withStyle(ChatFormatting.GRAY));
            }
            if (all.size() > 12) {
                lines.add(say("frames.more", all.size() - 12).copy().withStyle(ChatFormatting.DARK_GRAY));
            }
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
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
        if (work.stage() == BlockWork.Stage.BORE || work.stage() == BlockWork.Stage.OVER) {
            drawBoring(graphics, partialTick, x0, y0, x1, y1);
        } else {
            drawPouring(graphics, partialTick, x0, y0, x1, y1);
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

    private void drawView(GuiGraphics graphics) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF6F7985, 0xFF343A42);
        graphics.enableScissor(x0, y0, x1, y1);
        view.draw(graphics, design, whole, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F - 3.0F, VIEW_WIDTH - 12.0F, VIEW_HEIGHT - 22.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        FrameKind.EngineSize size = design.size();
        // (A block's a meter, and there are sixteen of the models' pixels to it.)
        Component big = say("size", Math.round(size.half() * 2.0F * 6.25F), Math.round(size.side() * 2.0F * 6.25F), Math.round(size.top() * 6.25F));
        graphics.drawString(font, big, x0 + 4, y1 - 10, PALE, true);
        graphics.pose().popPose();
        graphics.disableScissor();
        BlockPreset preset = BlockPreset.of(design);
        Component named = fit(preset == null ? say("own") : preset.displayName(), 88);
        graphics.drawString(font, named, x0 + 14 + (89 - font.width(named)) / 2, topPos + UNDER_Y + 4, LABEL_COLOR, false);
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = sliding >= 0 ? sliding : rowAt(mouseX, mouseY);
        int from = leftPos + valueX();
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = topPos + TOP + i * ROW;
            graphics.drawString(font, fit(say("row." + row.key), valueX() - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            if (row.along != null) {
                int track = to - from - 26;
                int at = from + 13 + Math.round(row.along.get() * track);
                graphics.fill(from + 12, y + 1, to - 12, y + ROW - 2, i == hovered ? 0xFFC9CFD8 : 0xFF9DA4AD);
                graphics.fill(from + 12, y + 1, at, y + ROW - 2, i == hovered ? 0xFFFFC98A : 0xFFE0A566);
                // (A notch above it and one below, so there's no covering up the number.)
                graphics.fill(at - 1, y + 1, at + 2, y + 2, 0xFF3A3F47);
                graphics.fill(at, y + 2, at + 1, y + 3, 0xFF3A3F47);
                graphics.fill(at, y + ROW - 4, at + 1, y + ROW - 3, 0xFF3A3F47);
                graphics.fill(at - 1, y + ROW - 3, at + 2, y + ROW - 2, 0xFF3A3F47);
            }
            boolean left = i == hovered && sliding < 0 && mouseX < from + 10;
            graphics.drawString(font, "<", from + 3, y + 2, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 2, i == hovered && !left && sliding < 0 ? 0xFF000000 : DIM, false);
            Component value = fit(row.value.get(), to - from - 20);
            graphics.drawString(font, value, from + (to - from - font.width(value)) / 2, y + 2, 0xFF202020, false);
        }
    }

    /** What an engine out of it makes, at every speed it turns at: its power, and its torque under that. */
    private void drawCurve(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + ROWS_X;
        int y0 = topPos + CURVE_Y;
        int x1 = x0 + ROWS_WIDTH;
        int y1 = y0 + CURVE_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1B1E23);
        Known now = tried();
        double redline = now.power.redline;
        int each = redline > 9000.0 ? 2000 : redline > 3500.0 ? 1000 : 500;
        for (int rpm = each; rpm < redline; rpm += each) {
            int x = x0 + (int) Math.round(rpm / redline * ROWS_WIDTH);
            graphics.fill(x, y0, x + 1, y1, 0xFF2A2F37);
        }
        double pulls = now.power.mostTorque()[0];
        curve(graphics, x0, y1, rpm -> now.power.torque(rpm) / pulls * 0.72, redline, TORQUE, false);
        curve(graphics, x0, y1, rpm -> now.power.power(rpm) / now.most * 0.9, redline, POWER, true);
        if (overCurve(mouseX, mouseY)) {
            graphics.fill(mouseX, y0, mouseX + 1, y1, 0xC0FFFFFF);
        }
    }

    private void curve(GuiGraphics graphics, int x0, int y1, DoubleUnaryOperator of, double redline, int color, boolean filled) {
        int before = -1;
        for (int i = 0; i < ROWS_WIDTH; i++) {
            int y = y1 - 1 - (int) Math.round(Mth.clamp(of.applyAsDouble((i + 0.5) / ROWS_WIDTH * redline), 0.0, 1.0) * (CURVE_HEIGHT - 2));
            if (filled) {
                graphics.fill(x0 + i, y, x0 + i + 1, y1, color & 0xFFFFFF | 0x24000000);
            }
            graphics.fill(x0 + i, before < 0 ? y : Math.min(y, before), x0 + i + 1, (before < 0 ? y : Math.max(y, before)) + 1, color);
            before = y;
        }
    }

    /** What it comes to, what it weighs and takes, and what it goes in; or that there's nothing it does. */
    private void drawFigures(GuiGraphics graphics) {
        int x = leftPos + ROWS_X;
        int y = topPos + FIGURES_Y;
        Known now = tried();
        graphics.drawString(font, fit(say("figures.power", litres(design), whole(now.power.horsepower), whole(now.power.peakRpm)), ROWS_WIDTH), x, y, LABEL_COLOR, false);
        graphics.drawString(font, fit(say("figures.block", Math.round(design.mass()), Math.max(0, Math.round(now.strongest))), ROWS_WIDTH), x, y + 10, LABEL_COLOR, false);
        List<CarType> in = now.goesIn;
        Component goes = !design.isSound() || in.isEmpty() ? say("figures.too_big") : in.size() == 1 ? say("figures.one", name(in.getFirst())) : say("figures.goes_in", in.size());
        graphics.drawString(font, fit(goes, ROWS_WIDTH), x, y + 20, in.isEmpty() ? BAD : LABEL_COLOR, false);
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
        graphics.pose().translate(0.0F, 0.0F, 320.0F);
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
        return Ink.shade(0xFF000000 | making.metal().color, by);
    }

    private static int mix(int a, int b, float t) {
        return FastColor.ARGB32.lerp(Mth.clamp(t, 0.0F, 1.0F), a, b);
    }

    /** What it looks like that hot: 1 is just melted. */
    private int glow(float heat) {
        int cold = metal(0.8F);
        return heat < 0.55F ? mix(cold, 0xFF6B1B10, heat / 0.55F) : heat < 0.95F ? mix(0xFF6B1B10, 0xFFE8541A, (heat - 0.55F) / 0.4F) : mix(0xFFFF8A26, 0xFFFFF3C4, (heat - 0.95F) / 0.4F);
    }

    /** Where the mouse is between {@code top} and {@code low} is how high the hand is; unless somebody'd rather use the arrow keys. */
    private void follow(int top, int low) {
        if (phase != Phase.MAKING || keyed != 0) {
            return;
        }
        double mouse = minecraft.mouseHandler.ypos();
        if (mouse != mouseWas) {
            if (!Double.isNaN(mouseWas)) { // (it's only once that's moved)
                double exact = mouse * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
                aim = (float) Mth.clamp((low - exact) / (low - top), 0.0, 1.0);
            }
            mouseWas = mouse;
        }
    }

    /** How fast it should go, from nothing on the left to all of it on the right, and how fast it's been. */
    private void drawPace(GuiGraphics graphics, int x0, int y0, int x1, int y1, java.util.function.Function<Float, Float> wants, float along, float much, boolean going, int beyond, Component name, Component done, int color) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF0B0C0E);
        graphics.fill(x0, y0, x1, y1, 0xFF20242A);
        int wide = x1 - x0;
        int tall = y1 - y0;
        float easy = work.easy();
        for (int x = 0; x < wide; x++) {
            float at = (x + 0.5F) / wide * FULL;
            if (at > 1.0F) {
                graphics.fill(x0 + x, y0, x0 + x + 1, y1, beyond);
                continue;
            }
            float want = wants.apply(at);
            int a = y1 - Math.round((want + easy) * tall);
            int b = y1 - Math.round((want - easy) * tall);
            graphics.fill(x0 + x, Math.max(y0, a), x0 + x + 1, Math.min(y1, b), going ? 0xFF3B7A4C : 0xFF2F5039);
        }
        for (int i = 0; i < was.length; i++) {
            if (was[i] >= 0.0F && i / 100.0F <= FULL) {
                int x = x0 + Math.round(i / 100.0F / FULL * wide);
                int y = y1 - Math.round(was[i] * tall);
                boolean right = i >= 100 || Math.abs(was[i] - wants.apply(i / 100.0F)) <= easy;
                graphics.fill(x - 1, y - 1, x + 1, y + 1, right ? 0xFFFFE9B0 : RED);
            }
        }
        int full = x0 + Math.round(wide / FULL);
        graphics.fill(full, y0, full + 1, y1, AMBER);
        int x = x0 + Math.round(Math.min(along, FULL) / FULL * wide);
        graphics.fill(x, y0, x + 1, y1, 0x60FFFFFF);
        if (going) {
            int y = y1 - Math.round(much * tall);
            graphics.fill(x - 3, y - 3, x + 4, y + 4, 0xFF101010);
            graphics.fill(x - 2, y - 2, x + 3, y + 3, color);
            int to = y1 - Math.round(aim * tall);
            graphics.fill(x1 - 5, to, x1 + 3, to + 1, 0xFFFFFFFF);
        }
        graphics.drawString(font, name, x0 + (wide - font.width(name)) / 2, y0 - 12, MUTED_ON_DARK, false);
        graphics.drawString(font, done, x0 + (wide - font.width(done)) / 2, y1 + 5, PALE, false);
    }

    /** The ladle over the mold, which is cut open: a box of sand with the shape of the block in it, and the metal coming up in that. */
    private void drawPouring(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        BlockWork.Stage stage = work.stage();
        heading(graphics, say("stage." + stage.name().toLowerCase(Locale.ROOT)), stage == BlockWork.Stage.MELT ? say("heat", Math.round(work.heat() * 100.0F)) : say("full", Math.min(112, Math.round(work.fill() * 100.0F))), x0, y0, x1);
        int gx0 = x0 + 214;
        int gx1 = x1 - 14;
        int gy0 = y0 + 34;
        int gy1 = y0 + 116;
        if (stage == BlockWork.Stage.POUR) {
            follow(gy0, gy1);
        }
        float fill = Mth.lerp(partialTick, fillBefore, work.fill());
        float flow = Mth.lerp(partialTick, flowBefore, work.flow());
        drawHeat(graphics, x0 + 12, y0 + 24, y1 - 34);
        int cx = x0 + 122;
        int cy = y0 + 101;
        drawMold(graphics, cx, cy, fill, stage);
        drawLadle(graphics, cx, cy - 47, flow, stage);
        drawPace(graphics, gx0, gy0, gx1, gy1, work::wants, fill, flow, stage == BlockWork.Stage.POUR, 0xFF3A2422, say("pace"),
                stage == BlockWork.Stage.POUR ? say("full", Math.min(112, Math.round(fill * 100.0F))) : Component.empty(), glow(work.heat()));
        if (phase != Phase.MAKING) {
            return;
        }
        boolean hot = work.heat() > work.high();
        boolean cold = work.heat() < work.low();
        String says = stage == BlockWork.Stage.COOL ? "cooling" : stage == BlockWork.Stage.POUR ? work.fill() < BlockWork.FULL ? "pouring" : "stop" : !work.isMelted() ? "melt" : cold ? "hotter" : hot ? "too_hot" : "ready";
        caption(graphics, say("say." + says), x0, x1, y1, says.equals("ready") || says.equals("stop") ? GREEN : says.equals("too_hot") ? RED : PALE);
    }

    /** How hot it is: it pours best in the green. */
    private void drawHeat(GuiGraphics graphics, int x, int y0, int y1) {
        float most = 1.5F;
        int tall = y1 - y0;
        graphics.fill(x - 1, y0 - 1, x + 11, y1 + 1, 0xFF0B0C0E);
        for (int i = 0; i < tall; i++) {
            graphics.fill(x, y1 - i - 1, x + 10, y1 - i, glow((float) i / tall * most));
        }
        int high = y1 - Math.round(work.high() / most * tall);
        int low = y1 - Math.round(work.low() / most * tall);
        graphics.fill(x + 7, high, x + 13, low, 0xFF4FBF6B);
        int melts = y1 - Math.round(1.0F / most * tall);
        graphics.fill(x, melts, x + 10, melts + 1, 0xFF15181C);
        int needle = y1 - Math.round(Math.min(work.heat(), most) / most * tall);
        graphics.fill(x - 4, needle - 1, x + 15, needle + 2, 0xFF101317);
        graphics.fill(x - 3, needle, x + 14, needle + 1, 0xFFFFFFFF);
    }

    private void drawMold(GuiGraphics graphics, int cx, int cy, float fill, BlockWork.Stage stage) {
        int wide = 60;
        int tall = 40;
        for (int y = -tall; y < tall; y += 2) { // (its grains)
            for (int x = -wide; x < wide; x += 3) {
                int hash = (x * 374761393 + y * 668265263 ^ x * y * 1274126177) >>> 17 & 15;
                graphics.fill(cx + x, cy + y, cx + x + 3, cy + y + 2, 0xFF000000 | Ink.shade(0xC4A26A, 0.7F + hash * 0.013F));
            }
        }
        // The iron box it's rammed into, in two halves, bolted together.
        graphics.renderOutline(cx - wide - 3, cy - tall - 3, wide * 2 + 6, tall * 2 + 6, 0xFF3E434B);
        graphics.renderOutline(cx - wide - 2, cy - tall - 2, wide * 2 + 4, tall * 2 + 4, 0xFF6C737E);
        graphics.renderOutline(cx - wide - 1, cy - tall - 1, wide * 2 + 2, tall * 2 + 2, 0xFF3E434B);
        for (int side = -1; side <= 1; side += 2) {
            int x = cx + side * (wide + 5);
            graphics.fill(x - 4, cy - 4, x + 4, cy + 4, 0xFF6C737E);
            graphics.fill(x - 2, cy - 2, x + 2, cy + 2, 0xFF23272D);
        }
        graphics.fill(cx - 4, cy - tall - 3, cx + 4, cy - 25, 0xFF1A1512); // (the way in)
        graphics.flush();
        CastingView.shape(graphics, making, cx, cy + 3, wide * 2 - 14, tall * 2 - 20, 20.0F, 0xFF3A3029);
        float up = Math.min(1.0F, fill);
        int foot = cy + 3 + tall - 10;
        int top = Math.round(foot - up * (tall * 2 - 20));
        float heat = Math.max(stage == BlockWork.Stage.COOL ? 0.0F : 0.98F, work.heat() * (stage == BlockWork.Stage.COOL ? 1.0F - work.cooled() : 1.0F));
        int glow = glow(heat);
        if (fill > 0.0F) {
            graphics.enableScissor(cx - wide, top, cx + wide, cy + tall);
            CastingView.shape(graphics, making, cx, cy + 3, wide * 2 - 14, tall * 2 - 20, 60.0F, glow);
            graphics.disableScissor();
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 120.0F);
        if (fill > 1.0F) {
            graphics.fill(cx - 4, Math.round(cy - 25 - (fill - 1.0F) * 130.0F), cx + 4, cy - 24, glow);
            graphics.fill(cx - 4 - Math.round((fill - 1.0F) * 220.0F), cy - tall - 5, cx + 4 + Math.round((fill - 1.0F) * 220.0F), cy - tall - 3, fill > 1.05F ? glow : 0);
        }
        if (work.flow() > 0.01F && stage == BlockWork.Stage.POUR) {
            float half = 0.8F + 2.6F * work.flow();
            graphics.drawManaged(() -> Ink.patch(graphics, cx - half, cy - tall - 8, cx + half, cy - tall - 8, cx + half * 0.8F, Math.min(top + 2, cy - 22), cx - half * 0.8F, Math.min(top + 2, cy - 22), glow));
        }
        graphics.pose().popPose();
    }

    /** The ladle, tipping over the mold's mouth. */
    private void drawLadle(GuiGraphics graphics, int cx, int y, float flow, BlockWork.Stage stage) {
        boolean over = stage != BlockWork.Stage.MELT;
        float lean = (over ? 0.32F : 0.0F) + flow * 0.8F;
        graphics.pose().pushPose();
        graphics.pose().translate(cx + (over ? 2.0F : 14.0F), y - (over ? 1.0F : -2.0F), 180.0F);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotation(-lean));
        int glow = glow(work.heat());
        float left = 1.0F - 0.75F * Math.min(1.0F, work.fill());
        graphics.drawManaged(() -> {
            // Its lip's where it turns about.
            Ink.patch(graphics, 0.0F, -20.0F, 34.0F, -20.0F, 30.0F, 3.0F, 7.0F, 3.0F, 0xFF3A3F47);
            Ink.patch(graphics, 2.5F, -18.5F, 31.5F, -18.5F, 28.5F, 0.5F, 8.5F, 0.5F, 0xFF16181B);
            Ink.patch(graphics, 2.5F + 6.0F * (1.0F - left), 0.5F - 16.0F * left, 31.5F - 3.0F * (1.0F - left), 0.5F - 16.0F * left, 28.5F, 0.5F, 8.5F, 0.5F, glow);
            Ink.line(graphics, 33.0F, -14.0F, 60.0F, -18.0F, 3.0F, 0xFF5A606A);
            Ink.patch(graphics, -3.0F, -21.0F, 3.0F, -21.0F, 6.0F, -17.0F, 1.0F, -17.0F, 0xFF4B515B);
            if (phase == Phase.MAKING && !over && holding) {
                for (int i = 0; i < 5; i++) { // (and the burner under it)
                    float h = 9.0F + 5.0F * Mth.sin((Util.getMillis() % 100000L) * 0.02F + i * 1.7F);
                    Ink.patch(graphics, 8.0F + i * 4.4F, 13.0F, 12.0F + i * 4.4F, 13.0F, 10.2F + i * 4.4F, 13.0F - h, 9.8F + i * 4.4F, 13.0F - h, i % 2 == 0 ? 0xFFFF9A2E : 0xFF6FB4FF);
                }
            }
        });
        graphics.pose().popPose();
    }

    /** The block, cut open along its cylinders, with the bar going down one after the other. */
    private void drawBoring(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        int bores = work.bores();
        boolean over = work.stage() == BlockWork.Stage.OVER;
        heading(graphics, say("stage.bore"), work.together() == 1 ? say("bores", Math.min(work.bored() + 1, bores), bores) : say("bores.together", Math.min(work.bored() + 1, bores), bores, work.together()), x0, y0, x1);
        int gx0 = x0 + 214;
        int gx1 = x1 - 14;
        int gy0 = y0 + 34;
        int gy1 = y0 + 116;
        if (!over) {
            follow(gy0, gy1);
        }
        float depth = over ? 0.0F : Mth.lerp(partialTick, Math.min(depthBefore, work.depth()), work.depth());
        float feed = Mth.lerp(partialTick, feedBefore, work.feed());
        // As wide for their depth as they've been drawn up.
        int left = x0 + 14;
        int right = x0 + 196;
        int deck = y0 + 52;
        int tall = 58;
        float each = Math.min((right - left - 8.0F) / bores, tall * 1.1F);
        float hole = Math.min(each * 0.78F, tall * Mth.clamp((float) making.bore() / making.stroke() * 0.62F, 0.36F, 0.95F));
        float start = (left + right) / 2.0F - each * bores / 2.0F;
        int bottom = deck + tall + 16;
        int from = Math.round(start) - 4;
        int to = Math.round(start + each * bores) + 4;
        graphics.fillGradient(from, deck, to, bottom, metal(1.05F), metal(0.55F));
        graphics.fill(from, deck, to, deck + 1, metal(1.45F));
        for (int i = 0; i < 80; i++) { // (as rough as sand leaves it)
            int hash = i * 0x9E3779B1;
            int x = from + (hash >>> 8 & 1023) % Math.max(1, to - from);
            int y = deck + 2 + (hash >>> 20 & 511) % (bottom - deck - 3);
            graphics.fill(x, y, x + 1, y + 1, metal(i % 2 == 0 ? 0.62F : 0.95F));
        }
        for (int i = 0; i < bores; i++) {
            float mid = start + each * (i + 0.5F);
            float share = i < work.bored() ? 1.0F + Math.max(0.0F, work.missed(i)) + Math.min(0.0F, work.missed(i)) : i == work.bored() ? depth : 0.0F;
            int down = deck + Math.round(share * tall);
            int hx0 = Math.round(mid - hole / 2.0F);
            int hx1 = Math.round(mid + hole / 2.0F);
            // What's rough yet is a little narrower, and dark.
            graphics.fill(hx0 + 2, deck, hx1 - 2, deck + tall, 0xFF1B1D21);
            for (int y = Math.max(deck, down); y < deck + tall; y += 2) {
                int in = (y * 7 + i * 13) % 3;
                graphics.fill(hx0 + 2, y, hx0 + 3 + in, y + 2, metal(0.6F));
                graphics.fill(hx1 - 3 - in, y, hx1 - 2, y + 2, metal(0.6F));
            }
            for (int x = hx0; x < hx1; x++) { // the half of the wall that's to be seen, shining
                float across = (x + 0.5F - hx0) / (hx1 - hx0) * 2.0F - 1.0F;
                float light = 0.5F + 0.75F * (float) Math.pow(Math.max(0.0F, 1.0F - Math.abs(across + 0.35F)), 1.6);
                boolean rough = i < work.bored() && work.rough(i) > 1.6F && (x * 31 + i) % 4 == 0;
                if (down > deck) {
                    graphics.fill(x, deck, x + 1, down, metal(rough ? light * 0.7F : light + 0.25F));
                }
            }
            if (i < work.bored()) {
                float off = Math.abs(work.missed(i));
                graphics.fill(Math.round(mid) - 3, bottom + 4, Math.round(mid) + 3, bottom + 10, off < 0.03F && work.rough(i) < 1.6F ? 0xFF4FBF6B : off < 0.06F ? AMBER : RED);
            } else {
                graphics.fill(Math.round(mid) - 3, bottom + 4, Math.round(mid) + 3, bottom + 10, 0xFF3A414B);
            }
        }
        // Where to stop.
        for (int x = from - 6; x < to + 6; x += 6) {
            graphics.fill(x, deck + tall, x + 4, deck + tall + 1, AMBER);
        }
        if (!over) {
            float mid = start + each * (work.bored() + 0.5F);
            float y = deck + depth * tall;
            float half = hole / 2.0F;
            boolean cutting = work.isCutting() && holding || phase == Phase.MAKING && work.isCutting();
            float turn = (Util.getMillis() % 100000L) * (cutting ? 0.03F : 0.012F);
            float idle = work.isPaused() ? 14.0F : 0.0F;
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 60.0F);
            graphics.drawManaged(() -> {
                float bar = Math.max(2.5F, half * 0.42F);
                Ink.patch(graphics, mid - bar, y0 + 20, mid + bar, y0 + 20, mid + bar, y - 1.0F - idle, mid - bar, y - 1.0F - idle, 0xFF7E868F);
                Ink.patch(graphics, mid - bar * 0.5F, y0 + 20, mid - bar * 0.1F, y0 + 20, mid - bar * 0.1F, y - 1.0F - idle, mid - bar * 0.5F, y - 1.0F - idle, 0xFFC3C9D1);
                float bit = Mth.sin(turn) * half;
                Ink.patch(graphics, mid - half * 0.78F, y - 5.0F - idle, mid + half * 0.78F, y - 5.0F - idle, mid + half * 0.7F, y - idle, mid - half * 0.7F, y - idle, 0xFF4A515B);
                Ink.patch(graphics, mid + bit - 2.0F, y - 4.0F - idle, mid + bit + 2.0F, y - 4.0F - idle, mid + bit + 1.5F, y + 0.5F - idle, mid + bit - 1.5F, y + 0.5F - idle, 0xFFFFD27A);
                if (cutting) {
                    long now = Util.getMillis();
                    for (int i = 0; i < 9; i++) { // what it cuts, coming up out of there
                        float t = ((now + i * 97L) % 700L) / 700.0F;
                        float way = (i * 37 % 10 - 4.5F) / 4.5F;
                        float sx = mid + way * (half * 0.8F + 16.0F * t);
                        float sy = Math.min(y, deck + 8.0F) - 26.0F * t + 40.0F * t * t;
                        Ink.line(graphics, sx, sy, sx + 2.0F * Mth.cos(t * 20.0F + i), sy + 2.0F * Mth.sin(t * 20.0F + i), 1.0F, mix(metal(1.5F), 0x00FFFFFF & metal(1.5F), t));
                    }
                }
                Ink.patch(graphics, mid - bar - 6.0F, y0 + 16, mid + bar + 6.0F, y0 + 16, mid + bar + 6.0F, y0 + 26, mid - bar - 6.0F, y0 + 26, 0xFF9A3B2C);
            });
            graphics.pose().popPose();
        }
        drawPace(graphics, gx0, gy0, gx1, gy1, over ? at -> 0.5F : work::feeds, depth, feed, !over, 0xFF3A2422, say("feed"), over ? Component.empty() : say("deep", Math.min(110, Math.round(depth * 100.0F))), 0xFFFFD27A);
        if (phase != Phase.MAKING) {
            return;
        }
        boolean shown = sinceBored < 16 && work.bored() > 0;
        float missed = shown ? work.missed(work.bored() - 1) : 0.0F;
        float off = work.feed() - work.feeds(work.depth());
        String says = shown ? missed > 0.03F ? "bore_deep" : missed < -0.012F ? "bore_shallow" : "bore_good" : !work.isCutting() ? work.depth() > 0.0F ? "bore_on" : "bore" : work.depth() > 0.9F ? "bore_stop"
                : off > work.easy() ? "bore_fast" : off < -work.easy() ? "bore_slow" : "boring";
        caption(graphics, say("say." + says), x0, x1, y1, switch (says) {
            case "bore_good", "boring" -> GREEN;
            case "bore_deep", "bore_fast" -> RED;
            case "bore_shallow", "bore_slow", "bore_stop", "bore_on" -> AMBER;
            default -> PALE;
        });
    }

    // ---- how it came out ----

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 124;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say(making.layout().isBike() ? "then.bike" : "then"), half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + TOP + (BUTTONS_Y - 24 - height) / 2;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 340.0F);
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
