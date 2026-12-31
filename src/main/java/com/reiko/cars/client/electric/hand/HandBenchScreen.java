package com.reiko.cars.client.electric.hand;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.wheels.WheelItemRenderer;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.electric.hand.CellDesign;
import com.reiko.cars.electric.hand.CellPreset;
import com.reiko.cars.electric.hand.CellWork;
import com.reiko.cars.electric.hand.CoilPreset;
import com.reiko.cars.electric.hand.HandBench;
import com.reiko.cars.electric.hand.HandBenchMenu;
import com.reiko.cars.electric.hand.HandDesign;
import com.reiko.cars.electric.hand.HandShapes;
import com.reiko.cars.electric.hand.HandWork;
import com.reiko.cars.electric.hand.RotorDesign;
import com.reiko.cars.electric.hand.RotorWork;
import com.reiko.cars.electric.hand.StatorDesign;
import com.reiko.cars.electric.hand.StatorWork;
import com.reiko.cars.network.HandBenchPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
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
 * What's on the screen at a Winding Bench or a Cell Bench. First there are coils, a rotor or a battery module to draw up, with what a motor or a pack out of it would do. Then
 * it's made by hand: see {@link HandWork}, and {@link HandPictures} for what that looks like.
 */
public final class HandBenchScreen extends ShopScreenBase<HandBenchMenu> {
    static final int WIDTH = 380;
    static final int HEIGHT = 222;
    static final int BUTTONS_Y = HEIGHT - 26;
    private static final int COST_Y = HEIGHT - 47;
    static final int TOP = 18;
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

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    static final int PALE = 0xFFE8EBEF;
    static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int POWER = 0xFFFFB347;
    private static final int TORQUE = 0xFF6EC6FF;

    /** What was last drawn up of each sort, for the next time; whether it's shown with what goes with it; how many at a time; and whether what's made is signed. */
    private static StatorDesign lastStator = StatorDesign.PLAIN;
    private static RotorDesign lastRotor = RotorDesign.PLAIN;
    private static CellDesign lastCell = CellDesign.PLAIN;
    private static boolean rotorLast;
    private static boolean whole = true;
    private static int many = 4;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** Something to pick: its name in the language file, what it's set to, going on to the next or back, and what there is to say about that; and for a slider, how far along it is, or null. */
    private record Row(String key, Supplier<Component> value, IntConsumer step, Supplier<Component> about, @Nullable Supplier<Float> along, @Nullable Consumer<Float> slide) {
    }

    /** What a motor with what's drawn up in it would do, and stock parts in the rest of it: that's only worked out once. */
    private record Known(HandDesign design, EnginePower power, double most) {
    }

    private HandDesign design;
    @Nullable
    private Known known;
    /** The same with nothing but stock parts, to see the difference by. */
    @Nullable
    private Known stock;

    Phase phase = Phase.DRAWING;
    @Nullable
    private HandWork work;
    HandDesign making;
    private int batch = 1;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private final List<Row> rows = new ArrayList<>();
    private final HandPictures pictures = new HandPictures(this);

    private float yaw = -32.0F;
    private float pitch = 24.0F;
    private float zoom = 1.0F;
    private boolean turning;
    private int sliding = -1;

    /** Whether the button or the space bar's down, and how high the hand is, 0 to 1, while it's being made; and whether there's something else to be done. */
    boolean holding;
    float aim;
    private boolean next;
    private int keyed;
    private double mouseWas = Double.NaN;

    private Button make;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button sign;
    private Button other;
    private final List<Button> tools = new ArrayList<>();

    public HandBenchScreen(HandBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof HandDesign made && made.bench() == menu.bench() ? made : menu.bench() == HandBench.CELL ? lastCell : rotorLast ? lastRotor : lastStator;
        making = design;
        seen = menu.times();
        fill();
    }

    // ---- what there is to pick ----

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.hand_bench." + key, with);
    }

    private static Component hint(String what, Enum<?> which) {
        return Component.translatable("electric.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT) + ".hint");
    }

    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    private void row(String key, Supplier<Component> value, IntConsumer step, Supplier<Component> about) {
        rows.add(new Row(key, value, step, about, null, null));
    }

    /** One that slides from {@code from} to {@code to}. */
    private void slider(String key, Supplier<Component> value, Supplier<Integer> now, IntConsumer set, int from, int to) {
        rows.add(new Row(key, value, by -> set.accept(now.get() + by), () -> say("row." + key + ".about"), () -> Mth.inverseLerp(now.get(), (float) from, to), at -> set.accept(Math.round(Mth.lerp(at, from, to)))));
    }

    private StatorDesign stator() {
        return (StatorDesign) design;
    }

    private RotorDesign rotor() {
        return (RotorDesign) design;
    }

    private CellDesign cell() {
        return (CellDesign) design;
    }

    /** Sets out the rows for what's being drawn up. */
    private void fill() {
        rows.clear();
        sliding = -1;
        if (menu.bench() == HandBench.WINDING) {
            row("part", () -> say(design instanceof StatorDesign ? "part.stator" : "part.rotor"), by -> change(design instanceof StatorDesign ? lastRotor : lastStator),
                    () -> say(design instanceof StatorDesign ? "part.stator.hint" : "part.rotor.hint"));
        }
        switch (design) {
            case StatorDesign first -> {
                row("teeth", () -> say("number", stator().count()), by -> change(stator().withTeeth(Mth.clamp(stator().teeth() + by, 0, StatorDesign.TEETH.length - 1))), () -> say("row.teeth.about"));
                slider("turns", () -> say("number", stator().turns()), () -> stator().turns(), to -> change(stator().withTurns(to)), StatorDesign.FEWEST, StatorDesign.MOST);
                slider("wire", () -> tenths(stator().wire()), () -> stator().wire(), to -> change(stator().withWire(to)), StatorDesign.THINNEST, StatorDesign.THICKEST);
                row("shape", () -> stator().shape().displayName(), by -> change(stator().withShape(next(StatorDesign.Wire.values(), stator().shape(), by))), () -> hint("wire", stator().shape()));
                row("metal", () -> stator().metal().displayName(), by -> change(stator().withMetal(next(StatorDesign.Metal.values(), stator().metal(), by))), () -> hint("metal", stator().metal()));
                row("joined", () -> say(stator().delta() ? "delta" : "star"), by -> change(stator().withDelta(!stator().delta())), () -> say(stator().delta() ? "delta.hint" : "star.hint"));
            }
            case RotorDesign first -> {
                row("magnets", () -> rotor().magnets().displayName(), by -> change(rotor().withMagnets(next(RotorDesign.Magnets.values(), rotor().magnets(), by))), () -> hint("magnets", rotor().magnets()));
                row("poles", () -> say("number", rotor().count()), by -> change(rotor().withPoles(Mth.clamp(rotor().poles() + by, 0, RotorDesign.POLES.length - 1))), () -> say("row.poles.about"));
                slider("thick", () -> say("mm", rotor().thick()), () -> rotor().thick(), to -> change(rotor().withThick(to)), RotorDesign.THINNEST, RotorDesign.THICKEST);
                slider("gap", () -> tenths(rotor().gap()), () -> rotor().gap(), to -> change(rotor().withGap(to)), RotorDesign.NEAREST, RotorDesign.FURTHEST);
                row("sleeve", () -> rotor().sleeve().displayName(), by -> change(rotor().withSleeve(next(RotorDesign.Sleeve.values(), rotor().sleeve(), by))), () -> hint("sleeve", rotor().sleeve()));
            }
            case CellDesign first -> {
                row("plus", () -> cell().plus().displayName(), by -> change(cell().withPlus(next(CellDesign.Plus.values(), cell().plus(), by))), () -> hint("plus", cell().plus()));
                row("minus", () -> cell().minus().displayName(), by -> change(cell().withMinus(next(CellDesign.Minus.values(), cell().minus(), by))), () -> hint("minus", cell().minus()));
                row("form", () -> cell().form().displayName(), by -> change(cell().withForm(next(CellDesign.Form.values(), cell().form(), by))), () -> hint("form", cell().form()));
                slider("size", () -> say("mm", cell().size()), () -> cell().size(), to -> change(cell().withSize(to)), CellDesign.SMALLEST, CellDesign.BIGGEST);
                slider("coat", () -> hundredths(cell().coat()), () -> cell().coat(), to -> change(cell().withCoat(to)), CellDesign.THINNEST, CellDesign.THICKEST);
                slider("apart", () -> tenths(cell().gap()), () -> cell().gap(), to -> change(cell().withGap(to)), 0, CellDesign.WIDEST);
                slider("strap", () -> tenths(cell().strap()), () -> cell().strap(), to -> change(cell().withStrap(to)), CellDesign.LIGHTEST, CellDesign.HEAVIEST);
            }
        }
    }

    private static Component tenths(int tenths) {
        return say("mm", String.format(Locale.ROOT, "%.1f", tenths / 10.0F));
    }

    private static Component hundredths(int hundredths) {
        return say("mm", String.format(Locale.ROOT, "%.2f", hundredths / 100.0F));
    }

    private static String whole(double number) {
        return String.format(Locale.ROOT, "%,d", Math.round(number));
    }

    private void keep() {
        switch (design) {
            case StatorDesign stator -> {
                lastStator = stator;
                rotorLast = false;
            }
            case RotorDesign rotor -> {
                lastRotor = rotor;
                rotorLast = true;
            }
            case CellDesign cell -> lastCell = cell;
        }
    }

    private void change(HandDesign to) {
        if (!to.equals(design)) {
            boolean same = to.getClass() == design.getClass();
            design = to;
            keep();
            if (!same) {
                fill();
            }
            if (make != null) {
                refresh();
            }
        }
    }

    private void preset(int by) {
        List<HandDesign> all = design instanceof CellDesign ? Arrays.stream(CellPreset.values()).<HandDesign>map(preset -> preset.design).toList() : CoilPreset.like(design).stream().map(preset -> preset.design).toList();
        int now = all.indexOf(design);
        change(all.get(now < 0 ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(now + by, all.size())));
    }

    private void paste(@Nullable String text) {
        HandDesign shared = HandDesign.shared(menu.bench(), text == null ? "" : text);
        if (shared == null) {
            showFeedback(say(menu.bench() == HandBench.CELL ? "no_code.cells" : "no_code"), false);
        } else {
            change(shared);
            showFeedback(say("pasted"), true);
        }
    }

    /** How many are made at a time. */
    private int count() {
        return Mth.clamp(many, 1, design.most());
    }

    // ---- what it'd do ----

    private static Known tried(HandDesign design, boolean plain) {
        Fitted motor = Engines.stock(CustomParts.get("block_electric"), Grade.STOCK);
        if (!plain) {
            motor = motor.withInside(motor.inside().with(design instanceof StatorDesign ? PartSlot.STATOR : PartSlot.ROTOR, Fitted.tight(design.made())));
        }
        EnginePower power = new EnginePower(motor, Build.EMPTY);
        double most = 0.0;
        for (int i = 1; i <= 60; i++) {
            most = Math.max(most, power.power(power.redline * i / 60.0));
        }
        return new Known(design, power, most);
    }

    private Known tried() {
        if (known == null || !known.design.equals(design)) {
            known = tried(design, false);
        }
        if (stock == null) {
            stock = tried(design, true);
        }
        return known;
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
        boolean cells = menu.bench() == HandBench.CELL;
        make = button(say("make"), this::start, 8, BUTTONS_Y, 110, 18);
        sign = button(Component.empty(), () -> {
            signed = !signed;
            refresh();
        }, 120, BUTTONS_Y, 82, 18);
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        copy = button(say("copy"), () -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(say("copied"), true);
        }, WIDTH - 114, BUTTONS_Y, 52, 18);
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = button(say("paste"), () -> paste(minecraft.keyboardHandler.getClipboard()), WIDTH - 60, BUTTONS_Y, 52, 18);
        again = button(say("again"), this::start, 8, BUTTONS_Y, 120, 18);
        back = button(say("back"), () -> phase(Phase.DRAWING), WIDTH - 128, BUTTONS_Y, 120, 18);
        leave = button(say("leave"), this::leave, WIDTH - 98, BUTTONS_Y, 90, 18);
        other = button(say("turn"), () -> next = true, 8, BUTTONS_Y, 120, 18);
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 104, 13);
        if (cells) {
            tool(Component.literal("-"), "many.hint", () -> many(-1), VIEW_X + 121, 13);
            tool(Component.literal("+"), "many.hint", () -> many(1), VIEW_X + 181, 13);
        } else {
            tool(Component.empty(), "whole.hint", () -> {
                whole = !whole;
                refresh();
            }, VIEW_X + 120, 74);
        }
        refresh();
    }

    private void many(int by) {
        many = Mth.clamp(count() + by, 1, design.most());
        refresh();
    }

    private void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        refresh();
    }

    private void refresh() {
        boolean drawing = phase == Phase.DRAWING;
        boolean can = menu.canMake(design, count());
        make.visible = sign.visible = copy.visible = paste.visible = drawing;
        tools.forEach(button -> button.visible = drawing);
        if (menu.bench() == HandBench.WINDING) {
            tools.getLast().setMessage(say(whole ? "alone" : "together"));
        } else {
            tools.get(2).active = count() > 1;
            tools.get(3).active = count() < design.most();
        }
        make.active = can;
        make.setMessage(say(count() > 1 ? "make.cells" : "make"));
        sign.setMessage(say(signed ? "signed" : "unsigned"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = can;
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
        boolean turns = work instanceof RotorWork rotor && !((RotorDesign) making).isCage() && rotor.stage().equals("magnets");
        boolean caps = work instanceof CellWork cells && cells.at() == CellWork.Stage.FILL;
        other.visible = phase == Phase.MAKING && (turns || caps);
        other.active = turns ? ((RotorWork) work).canTurn() : caps && ((CellWork) work).level() > 0.3F;
        other.setMessage(say(turns ? "turn" : "cap"));
    }

    private static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- making it ----

    private boolean is(HandWork which, String stage) {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this && work == which && which.stage().equals(stage);
    }

    private void loop(SoundEvent sound, String stage, java.util.function.DoubleSupplier loud, java.util.function.DoubleSupplier high) {
        HandWork which = work;
        minecraft.getSoundManager().play(new WheelSound(sound, Vec3.atCenterOf(menu.pos()), () -> is(which, stage) ? loud.getAsDouble() : -1.0, high, () -> { }));
    }

    private void sound(SoundEvent sound, float high, float loud) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, high, loud));
    }

    /** Gets on with what's drawn up. */
    public void start() {
        if (!menu.canMake(design, count())) {
            return;
        }
        making = design;
        batch = count();
        work = making.work();
        trace.reset();
        told = false;
        next = false;
        aim = 0.5F;
        keyed = 0;
        seen = menu.times();
        mouseWas = Double.NaN;
        clearFeedback();
        send(HandBenchPayload.START, new byte[0]);
        pictures.start(work);
        phase(Phase.MAKING);
        noises();
    }

    /** What's to be heard at this stage of it. */
    private void noises() {
        String stage = work.stage();
        switch (work) {
            case StatorWork stator when stage.equals("wind") -> loop(ModSounds.HAND_WIND.get(), stage, () -> stator.speed() * 0.7, () -> 0.55 + 0.6 * stator.speed() + 0.25 * (stator.pull() - 0.5));
            case CellWork cells when stage.equals("roll") -> loop(ModSounds.HAND_ROLL.get(), stage, () -> cells.speed() * 0.6, () -> 0.7 + 0.35 * cells.speed());
            case CellWork cells when stage.equals("fill") -> loop(ModSounds.HAND_FILL.get(), stage, () -> cells.flow() * 0.7, () -> 0.75 + 0.5 * Math.min(1.1F, cells.level()));
            case CellWork cells when stage.equals("weld") -> loop(ModSounds.HAND_WELD.get(), stage, () -> holding && !cells.isPaused() ? 0.7 : 0.0, () -> 0.8 + 0.4 * cells.heat());
            case RotorWork rotor when stage.equals("magnets") || stage.equals("bars") -> {
            }
            default -> loop(ModSounds.WHEEL_BURNER.get(), stage, () -> holding ? 0.8 : 0.12, () -> holding ? 0.95 : 0.75);
        }
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new HandBenchPayload(action, making, batch, signed, trace));
    }

    private void leave() {
        send(HandBenchPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        String stage = work.stage();
        int round = work.round();
        boolean north = work instanceof RotorWork rotor && rotor.isNorth();
        pictures.before();
        aim = keyed == 0 ? aim : Mth.clamp(aim + keyed * 0.045F, 0.0F, 1.0F);
        int input = next && other.visible && other.active ? HandWork.NEXT : HandWork.input(holding, aim);
        next = false;
        work.step(input);
        trace.write(input);
        pictures.after();
        if (work instanceof RotorWork rotor && rotor.isNorth() != north && work.round() == round) {
            sound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 1.2F, 0.5F);
        }
        if (work.round() != round || !work.stage().equals(stage)) {
            done(stage, round);
        }
        if (!work.stage().equals(stage)) {
            mouseWas = Double.NaN;
            holding = false;
            pictures.stage();
            if (!work.isOver()) {
                noises();
            }
        }
        if (work.isUsed() && !told) {
            told = true;
            send(HandBenchPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    /** One of them's done: a coil's wound, a magnet's in, or a strap's on. */
    private void done(String stage, int round) {
        pictures.done(stage, round);
        switch (work) {
            case StatorWork stator -> {
                holding = false;
                sound(ModSounds.HEADER_CLUNK.get(), 1.4F, 0.35F);
            }
            case RotorWork rotor when stage.equals("magnets") || stage.equals("bars") -> {
                float hard = Mth.clamp(rotor.landed(round - 1) / (RotorWork.SOFT * 3.0F), 0.2F, 1.0F);
                sound(ModSounds.HAND_MAGNET.get(), 1.25F - 0.45F * hard, 0.35F + 0.65F * hard);
            }
            default -> {
                holding = false;
                sound(SoundEvents.ITEM_FRAME_ADD_ITEM, 1.3F, 0.5F);
            }
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(HandBenchPayload.DONE, trace.toByteArray());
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
                sound(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F);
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

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public HandWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up, looks at it from somewhere else, or does what {@code input} says for as long as nobody says otherwise.

    public void show(HandDesign design, int count, boolean whole) {
        many = count;
        HandBenchScreen.whole = whole;
        change(design);
        refresh();
    }

    public void look(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public void input(int input) {
        next = (input & 255) == HandWork.NEXT;
        holding = !next && (input & HandWork.DOWN) != 0;
        aim = next ? aim : (input & 127) / (float) HandWork.HIGH;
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
        return ROWS_X + 56;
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
            yaw += (float) dragX * 1.1F;
            pitch = Mth.clamp(pitch + (float) dragY * 0.9F, -70.0F, 90.0F);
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
            zoom = Mth.clamp(zoom * (scrollY > 0.0 ? 1.12F : 1.0F / 1.12F), 0.7F, 3.0F);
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

    /** Where the mouse is between {@code top} and {@code low} is how high the hand is; unless somebody'd rather use the arrow keys. */
    void follow(int top, int low) {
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

    // ---- drawing ----

    private boolean overCurve(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, ROWS_X, CURVE_Y, ROWS_WIDTH, CURVE_HEIGHT);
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
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count() * count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (overCurve(mouseX, mouseY)) {
            if (design instanceof CellDesign) {
                graphics.renderComponentTooltip(font, List.of(say("bars.hint"), say("bars.notch").copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            } else {
                EnginePower power = tried().power;
                double rpm = Mth.clamp((double) (mouseX - leftPos - ROWS_X) / ROWS_WIDTH, 0.0, 1.0) * longest();
                graphics.renderComponentTooltip(font, List.of(say("curve.at", whole(Math.round(rpm / 50.0) * 50.0), whole(rpm <= power.redline ? power.power(rpm) : 0.0), whole(rpm <= power.redline ? power.torque(rpm) : 0.0)),
                        say("curve.stock").copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            }
        }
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
            drawView(graphics);
            drawRows(graphics, mouseX, mouseY);
            if (design instanceof CellDesign cell) {
                drawBars(graphics, cell);
                drawFigures(graphics, cell);
            } else {
                drawCurve(graphics, mouseX, mouseY);
                drawFigures(graphics);
            }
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
        pictures.draw(graphics, partialTick, x0, y0, x1, y1);
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        Component name = (phase == Phase.DRAWING ? design : making).displayName();
        int n = phase == Phase.DRAWING ? 1 : batch;
        Component named = fit(n > 1 ? say("many_of", n, name) : name, WIDTH - 24 - font.width(title));
        graphics.drawString(font, named, WIDTH - 8 - font.width(named), titleLabelY, DIM, false);
        if (phase == Phase.DRAWING) {
            drawFeedback(graphics, 8, UNDER_Y + 18, VIEW_WIDTH, 2);
        }
    }

    // ---- drawing it up ----

    /** Draws a part's shape, {@code scale} of the screen's pixels to each of its own, about ({@code cx}, {@code cy}); {@code place} is where in the picture it is. */
    static void shape(GuiGraphics graphics, CustomPart part, String model, float cx, float cy, float scale, float yaw, float pitch, int tint, float... place) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.translate(place[0], place[1], place[2]);
        Lighting.setupForEntityInInventory();
        WheelItemRenderer.draw(part, model, 0xFFFFFFFF, tint, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    private void drawView(GuiGraphics graphics) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF6F7985, 0xFF343A42);
        graphics.enableScissor(x0, y0, x1, y1);
        float cx = (x0 + x1) / 2.0F;
        float cy = (y0 + y1) / 2.0F;
        Component under;
        if (design instanceof CellDesign cell) {
            int n = count();
            int across = n <= 1 ? 1 : n <= 4 ? 2 : 3;
            int deep = Math.min(2, Mth.positiveCeilDiv(n, across));
            int high = Mth.positiveCeilDiv(n, across * deep);
            float scale = zoom * 92.0F / (3.2F + across * 1.9F + deep * 1.5F + high * 0.7F);
            for (int i = 0; i < n; i++) {
                int layer = i / (across * deep);
                int row = i / across % deep;
                float x = (i % across - (across - 1) / 2.0F) * 4.0F;
                float z = (row - (deep - 1) / 2.0F) * 4.6F;
                shape(graphics, cell.made(), HandShapes.ALONE, cx, cy, scale, yaw, pitch, -1, x, layer * 1.9F - high * 0.95F, z);
            }
            under = say("cells", whole(cell.cells()));
        } else {
            float scale = zoom * (whole ? 12.0F : 15.0F);
            boolean stator = design instanceof StatorDesign;
            if (whole) { // half in and half out, so there's something to be seen of both
                shape(graphics, stator ? design.made() : lastStator.made(), HandShapes.ALONE, cx, cy, scale, yaw, pitch, -1, 0.0F, -2.6F, 2.3F);
                shape(graphics, stator ? lastRotor.made() : design.made(), HandShapes.ALONE, cx, cy, scale, yaw, pitch, -1, 0.0F, -2.6F, -2.6F);
            } else {
                shape(graphics, design.made(), HandShapes.ALONE, cx, cy, scale, yaw, pitch, -1, 0.0F, -2.6F, 0.0F);
            }
            under = whole ? say(stator ? "with.rotor" : "with.stator", (stator ? lastRotor : lastStator).displayName()) : Component.empty();
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.drawString(font, fit(under, VIEW_WIDTH - 8), x0 + 4, y1 - 10, PALE, true);
        graphics.pose().popPose();
        graphics.disableScissor();
        Component preset = design instanceof CellDesign cell ? CellPreset.of(cell) == null ? null : CellPreset.of(cell).displayName() : CoilPreset.of(design) == null ? null : CoilPreset.of(design).displayName();
        Component named = fit(preset == null ? say("own") : preset, 88);
        graphics.drawString(font, named, x0 + 14 + (89 - font.width(named)) / 2, topPos + UNDER_Y + 4, LABEL_COLOR, false);
        if (design instanceof CellDesign) {
            Component at = say(count() == 1 ? "one" : "many", count());
            graphics.drawString(font, at, x0 + 134 + (47 - font.width(at)) / 2, topPos + UNDER_Y + 4, LABEL_COLOR, false);
        }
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
                graphics.fill(from + 12, y + 1, at, y + ROW - 2, i == hovered ? 0xFF9FD4F2 : 0xFF79B3D6);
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

    /** How far along the curve goes: as fast as either turns, this one or one with stock parts. */
    private double longest() {
        Known now = tried();
        return Math.max(now.power.redline, stock.power.redline);
    }

    /** What a motor with it in makes, at every speed it turns at: its power, and its torque under that; and what one with stock parts makes, in grey. */
    private void drawCurve(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + ROWS_X;
        int y0 = topPos + CURVE_Y;
        int x1 = x0 + ROWS_WIDTH;
        int y1 = y0 + CURVE_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1B1E23);
        Known now = tried();
        double longest = longest();
        for (int rpm = 2000; rpm < longest; rpm += 2000) {
            int x = x0 + (int) Math.round(rpm / longest * ROWS_WIDTH);
            graphics.fill(x, y0, x + 1, y1, 0xFF2A2F37);
        }
        double most = Math.max(now.most, stock.most);
        double pulls = Math.max(now.power.mostTorque()[0], stock.power.mostTorque()[0]);
        curve(graphics, x0, y1, stock.power, rpm -> stock.power.torque(rpm) / pulls * 0.8, longest, 0xFF454C57, false);
        curve(graphics, x0, y1, stock.power, rpm -> stock.power.power(rpm) / most * 0.92, longest, 0xFF5D6570, false);
        curve(graphics, x0, y1, now.power, rpm -> now.power.torque(rpm) / pulls * 0.8, longest, TORQUE, false);
        curve(graphics, x0, y1, now.power, rpm -> now.power.power(rpm) / most * 0.92, longest, POWER, true);
        if (overCurve(mouseX, mouseY)) {
            graphics.fill(mouseX, y0, mouseX + 1, y1, 0xC0FFFFFF);
        }
    }

    private void curve(GuiGraphics graphics, int x0, int y1, EnginePower power, DoubleUnaryOperator of, double longest, int color, boolean filled) {
        int before = -1;
        for (int i = 0; i < ROWS_WIDTH; i++) {
            double rpm = (i + 0.5) / ROWS_WIDTH * longest;
            if (rpm > power.redline) {
                return;
            }
            int y = y1 - 1 - (int) Math.round(Mth.clamp(of.applyAsDouble(rpm), 0.0, 1.0) * (CURVE_HEIGHT - 2));
            if (filled) {
                graphics.fill(x0 + i, y, x0 + i + 1, y1, color & 0xFFFFFF | 0x24000000);
            }
            graphics.fill(x0 + i, before < 0 ? y : Math.min(y, before), x0 + i + 1, (before < 0 ? y : Math.max(y, before)) + 1, color);
            before = y;
        }
    }

    private void figure(GuiGraphics graphics, int line, Component text, boolean good) {
        graphics.drawString(font, fit(text, ROWS_WIDTH), leftPos + ROWS_X, topPos + FIGURES_Y + line * 10, good ? LABEL_COLOR : BAD, false);
    }

    /** What a motor with it in comes to; and for coils, how full the slots are, or that it won't go in. */
    private void drawFigures(GuiGraphics graphics) {
        Known now = tried();
        figure(graphics, 0, say("figures.power", whole(now.power.horsepower), whole(Math.round(now.power.redline / 50.0) * 50.0)), true);
        if (design instanceof StatorDesign stator) {
            int full = Math.round(stator.fill() * 100.0F);
            int most = Math.round(stator.shape().most * 100.0F);
            figure(graphics, 1, stator.isSound() ? say("figures.fill", full, most) : say("figures.too_full", full, most), stator.isSound());
            figure(graphics, 2, stator.isSound() ? say("figures.takes", Math.round(stator.strong() * 100.0F), Math.round(stator.mass())) : say("figures.fits", stator.fits()), stator.isSound());
        } else if (design instanceof RotorDesign rotor) {
            int regen = Math.round(rotor.regen() * 100.0F);
            figure(graphics, 1, say("figures.regen", (regen > 0 ? "+" : "") + regen), true);
            figure(graphics, 2, say("figures.takes", Math.round(rotor.strong() * 100.0F), Math.round(rotor.mass())), true);
        }
    }

    /** What a module holds, gives and takes, each with a notch where one off a shelf is. */
    private void drawBars(GuiGraphics graphics, CellDesign cell) {
        int x0 = leftPos + ROWS_X;
        int y0 = topPos + CURVE_Y;
        int x1 = x0 + ROWS_WIDTH;
        int y1 = y0 + CURVE_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1B1E23);
        CustomPart shelf = CustomParts.get("module_lithium");
        bar(graphics, x0, y0 + 4, x1, "bars.store", cell.store() / 4.2F, shelf.stat("store") / 4.2F, whole(cell.store() * 1000.0F * 10.0F), 0xFF6FCF7F);
        bar(graphics, x0, y0 + 17, x1, "bars.push", cell.push() / 420.0F, shelf.stat("push") / 420.0F, whole(cell.push()), POWER);
        bar(graphics, x0, y0 + 30, x1, "bars.fill", cell.fill() / 40.0F, shelf.stat("fill") / 40.0F, whole(cell.fill()), TORQUE);
    }

    private void bar(GuiGraphics graphics, int x0, int y, int x1, String key, float much, float notch, String number, int color) {
        graphics.drawString(font, say(key), x0 + 4, y + 1, MUTED_ON_DARK, false);
        int from = x0 + 38;
        int wide = x1 - 38 - from;
        graphics.fill(from - 1, y, from + wide + 1, y + 10, 0xFF0C0D10);
        graphics.fill(from, y + 1, from + wide, y + 9, 0xFF2A2F37);
        graphics.fill(from, y + 1, from + Math.round(Mth.clamp(much, 0.0F, 1.0F) * wide), y + 9, color);
        int at = from + Math.round(notch * wide);
        graphics.fill(at, y - 1, at + 1, y + 11, 0xFFFFFFFF);
        graphics.drawString(font, number, x1 - 3 - font.width(number), y + 1, PALE, false);
    }

    private void drawFigures(GuiGraphics graphics, CellDesign cell) {
        figure(graphics, 0, say("figures.pack", whole(cell.store() * 4.0F * 10_000.0F), whole(cell.push() * 4.0F)), true);
        figure(graphics, 1, say("figures.mass", Math.round(cell.mass())), true);
        figure(graphics, 2, say(cell.cools() > 1.06F ? "figures.cool" : cell.cools() < 0.88F ? "figures.warm" : "figures.plain"), true);
    }

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    /** How wide each of the {@code materials} is, with how many it takes beside it, or over the corner of it if there isn't room for them all like that. */
    private int wide(SizedIngredient material, List<SizedIngredient> materials) {
        return isTight(materials) ? 23 : 21 + font.width("x" + material.count() * count());
    }

    private boolean isTight(List<SizedIngredient> materials) {
        return materials.stream().mapToInt(material -> 21 + font.width("x" + material.count() * count())).sum() > ROWS_X - 12;
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        List<SizedIngredient> all = design.materials();
        for (SizedIngredient material : all) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            int count = material.count() * count();
            boolean enough = free || menu.carried(material) >= count;
            if (isTight(all)) {
                String much = Integer.toString(count);
                graphics.pose().pushPose();
                graphics.pose().translate(0.0F, 0.0F, 200.0F);
                graphics.drawString(font, much, x + 19 - font.width(much), topPos + COST_Y + 9, enough ? 0xFFFFFFFF : 0xFFFF7A6B, true);
                graphics.pose().popPose();
            } else {
                graphics.drawString(font, "x" + count, x + 17, topPos + COST_Y + 5, enough ? LABEL_COLOR : BAD, false);
            }
            x += wide(material, all);
        }
        if (free && x + font.width(Component.translatable("gui.reikocars.paint_booth.free")) < leftPos + ROWS_X - 4) {
            graphics.drawString(font, fit(Component.translatable("gui.reikocars.paint_booth.free"), leftPos + ROWS_X - 4 - x), x + 2, topPos + COST_Y + 5, DIM, false);
        }
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + 8;
        List<SizedIngredient> all = design.materials();
        for (int i = 0; i < all.size() && y >= 0 && y < 16; i++) {
            int wide = wide(all.get(i), all);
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
        lines.addAll(font.split(say(making instanceof StatorDesign ? "then.stator" : making instanceof RotorDesign ? "then.rotor" : "then.cells"), half * 2 - 20));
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

    net.minecraft.client.gui.Font font() {
        return font;
    }
}
