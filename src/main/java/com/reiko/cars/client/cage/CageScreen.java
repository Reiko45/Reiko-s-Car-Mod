package com.reiko.cars.client.cage;

import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CageDesign.Bar;
import com.reiko.cars.cage.CageDesign.Joint;
import com.reiko.cars.cage.CageDesign.Spot;
import com.reiko.cars.cage.CageMenu;
import com.reiko.cars.cage.CagePreset;
import com.reiko.cars.cage.CageRoom;
import com.reiko.cars.cage.CageTest;
import com.reiko.cars.cage.CageTest.Fault;
import com.reiko.cars.cage.CageWork;
import com.reiko.cars.cage.Pick;
import com.reiko.cars.client.cage.CageView.Hit;
import com.reiko.cars.client.chassis.FrameView.From;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.network.CageMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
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
 * The Cage Bench's screen. First there's a roll cage to draw up, bar by bar, in the cabin of the car it's for, and next to that is how much of a crash it'd keep off from each side.
 * Then it's made: see {@link CageWork}, and {@link CageWorkView} for what that looks like.
 */
public final class CageScreen extends ShopScreenBase<CageMenu> {
    static final int WIDTH = 400;
    static final int HEIGHT = 236;
    static final int TOP = 17;
    static final int BUTTONS_Y = HEIGHT - 21;
    private static final int VIEW_X = 8;
    private static final int VIEW_WIDTH = 222;
    private static final int VIEW_HEIGHT = 142;
    private static final int UNDER_Y = TOP + VIEW_HEIGHT + 3;
    private static final int NAME_Y = UNDER_Y + 16;
    private static final int COST_Y = NAME_Y + 17;
    private static final int NAME_WIDTH = 104;
    private static final int[] TOOL_WIDTHS = {28, 23, 34};
    private static final int ROWS_X = 236;
    private static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    private static final int ROWS_Y = TOP + 17;
    private static final int ROW = 12;
    private static final int VALUE_X = ROWS_X + 58;
    /** How much of each sort of crash it keeps off, one under another; and under those what else there is to say. */
    private static final int GUARDS_Y = ROWS_Y + 8 * ROW + 4;
    private static final int GUARD = 10;
    private static final int FIGURES_Y = GUARDS_Y + 4 * GUARD + 3;
    /** The colors, laid out to pick from: how many in a row, and how big each is; and under those, one to mix. */
    private static final int COLUMNS = 8;
    private static final int CHIP = 12;
    private static final int COLOR_ROWS = DashColor.values().length / COLUMNS;
    private static final int MIX_HEIGHT = 34;
    private static final int MIX_WIDTH = COLUMNS * CHIP - 13;
    private static final int PICKER_HEIGHT = COLOR_ROWS * CHIP + 3 + MIX_HEIGHT;
    /** How many changes back can be undone; and how near something the end of a bar has to come, on the screen, to go on to it. */
    private static final int BACK = 60;
    private static final float CATCH = 6.0F;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int AMBER = 0xFFFFC83D;
    private static final int PAPER = 0x23405C;

    /** What there is to pick on each page: only what'd make any difference is there. Under the first are what there is to say of the bar that's picked. */
    private static final Pick[][] PAGES = {{Pick.CABIN, Pick.METAL, Pick.SIZE, Pick.WALL, Pick.GUSSETS},
            {Pick.FINISH, Pick.COLOR, Pick.PADS, Pick.FABRIC, Pick.PAD_COLOR, Pick.THREAD, Pick.NETS, Pick.NET_COLOR}};
    private static final String[] PAGE_NAMES = {"bars", "finish"};
    public static final int BARS = 0;
    public static final int FINISH = 1;

    /** What the mouse does to it. */
    public enum Tool {
        MOVE, BAR, ERASE
    }

    /** What was drawn up last, for the next time; and whether what's made is signed. */
    @Nullable
    private static CageDesign last;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** What the mouse has hold of: {@code PICKED} is a bar that'll have a bend put in it if it's pulled. */
    private enum Hold {
        NOTHING, VIEW, PAN, PICKED, JOINT, NEW, MIX, HUE
    }

    /** Something to pick: one of those of the whole cage, or else ({@code pick}'s null) of the bar that's picked. */
    private record Row(@Nullable Pick pick, String label) {
    }

    private CageDesign design;
    private final Deque<CageDesign> before = new ArrayDeque<>();
    private int page;
    private Tool tool = Tool.MOVE;
    /** The bar that's picked, or -1; and whether it's the one like it on the other side that was clicked on. */
    private int picked = -1;
    private boolean pickedOther;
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
    private CageWork work;
    @Nullable
    private CageWorkView workView;
    private CageDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";

    private final CageView view = new CageView();
    private Hold hold = Hold.NOTHING;
    /** What it was all like before whatever's being pulled about was; what that is; and where it was. */
    @Nullable
    private CageDesign untouched;
    private Hit held = Hit.NOTHING;
    private double grabX;
    private double grabY;
    /** The bar that's being drawn: where it goes from and to, so far. */
    @Nullable
    private End from;
    @Nullable
    private End to;

    /** One end of a bar that's being drawn: a joint there is, on one side of the car, or somewhere there isn't one. */
    private record End(int joint, boolean left, float[] at) {
    }

    /** While it's being made: whether the button or the space bar's down, where the hand is, 0 to 1; and where the mouse was when that was last asked. */
    private boolean holding;
    private float aim = 0.5F;
    private double mouseWasX = Double.NaN;
    private double mouseWasY = Double.NaN;

    private Button make;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button sign;
    private Button undo;
    private final Button[] pages = new Button[PAGES.length];
    private final Button[] does = new Button[Tool.values().length];
    private final List<Button> tools = new ArrayList<>();
    private EditBox name;

    public CageScreen(CageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart inHand = CustomPartItem.of(inventory.player.getMainHandItem());
        CageDesign start = inHand != null && inHand.design() instanceof CageDesign cage ? cage : last != null ? last : CageDesign.plain();
        // (There's a car here that it could go in: that's what it's measured up for.)
        design = menu.car() != null || last == null && start != null && !(inHand != null && inHand.design() instanceof CageDesign) ? fitted(start, menu.room()) : start;
        making = design;
        seen = menu.times();
    }

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.cages." + key, with);
    }

    // ---- drawing it up ----

    /** {@code design} for {@code room}: if its bars are a ready-made one's, they're that one's there. */
    private static CageDesign fitted(CageDesign design, CageRoom room) {
        CagePreset preset = CagePreset.of(design);
        CageDesign out = design.in(room);
        if (preset == null || design.room() == room) {
            return out;
        }
        CageDesign ready = preset.design(room);
        return out.with(ready.joints, ready.bars);
    }

    private CageRoom room() {
        return design.room();
    }

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(CageDesign to) {
        if (to.equals(design)) {
            return;
        }
        before.push(design);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(CageDesign to) {
        if (!to.isBentLike(design)) {
            picked = -1;
        }
        design = to;
        if (make != null) {
            if (!name.getValue().equals(design.name)) {
                name.setValue(design.name);
            }
            refresh();
        }
    }

    private void preset(int by) {
        CagePreset now = CagePreset.of(design);
        List<CagePreset> all = CagePreset.ALL;
        change(all.get(now == null ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(now.ordinal() + by, all.size())).design(room()));
    }

    private void step(Row row, int by) {
        Pick pick = row.pick;
        if (pick == null) {
            bar(row.label);
        } else if (pick.isColor()) { // (to the next of the colors there are to pick from)
            DashColor[] all = DashColor.values();
            int now = -1;
            for (DashColor color : all) {
                now = color.rgb == design.get(pick) ? color.ordinal() : now;
            }
            change(design.with(pick, all[now < 0 ? by > 0 ? 0 : all.length - 1 : Math.floorMod(now + by, all.length)].rgb));
        } else if (pick == Pick.CABIN) {
            change(fitted(design, CageRoom.LIST.get(Math.floorMod(room().number + by, CageRoom.LIST.size()))));
        } else {
            int to = design.get(pick) + by;
            change(design.with(pick, pick == Pick.SIZE || pick == Pick.WALL ? Mth.clamp(to, 0, pick.most) : Math.floorMod(to, pick.most + 1)));
        }
    }

    /** Has the bar that's picked thicker or thinner, or only the one of it. */
    private void bar(String what) {
        Bar bar = design.bars.get(picked);
        Bar to;
        if (what.equals("bar")) {
            to = new Bar(bar.spots(), !bar.brace(), bar.alone());
        } else if (design.isOwnOther(bar)) {
            return;
        } else {
            // (The one that was clicked on's the one that stays.)
            to = new Bar(pickedOther && !bar.alone() ? bar.other().spots() : bar.spots(), bar.brace(), !bar.alone());
        }
        List<Bar> bars = new ArrayList<>(design.bars);
        bars.set(picked, to);
        int was = picked;
        change(design.with(design.joints, bars));
        picked = was < design.bars.size() ? was : -1;
        pickedOther = false;
        refresh();
    }

    /** What there is to pick on this page, of what'd make any difference to what's drawn up. */
    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        for (Pick pick : PAGES[page]) {
            if (matters(pick)) {
                out.add(new Row(pick, pick.id()));
            }
        }
        if (page == BARS && isPicked()) {
            out.add(new Row(null, "bar"));
            out.add(new Row(null, "sides"));
        }
        return out;
    }

    private boolean isPicked() {
        return picked >= 0 && picked < design.bars.size();
    }

    private boolean matters(Pick pick) {
        return switch (pick) {
            case COLOR -> design.isPainted();
            case FABRIC, PAD_COLOR, THREAD -> design.is(Pick.PADS);
            case NET_COLOR -> design.is(Pick.NETS);
            default -> true;
        };
    }

    private Component says(Row row) {
        if (row.pick != null) {
            return row.pick.say(design.get(row.pick));
        }
        Bar bar = design.bars.get(picked);
        return say(row.label.equals("bar") ? bar.brace() ? "bar.brace" : "bar.main" : design.isOwnOther(bar) ? "sides.across" : bar.alone() ? "sides.one" : "sides.both");
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void paste(@Nullable String text) {
        CageDesign shared = CageDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
            return;
        }
        change(menu.car() != null ? fitted(shared, menu.room()) : shared);
        showFeedback(say("pasted"), true);
    }

    // ---- pulling its bars about ----

    /** Where something that's being put down goes, with the mouse there: on to the nearest joint or bar, if it's near one; {@code joint} and {@code bar} aren't to be gone on to. */
    private End end(CageDesign on, double mouseX, double mouseY, float[] through, int joint, int bar) {
        End out = null;
        float best = CATCH;
        for (int i = 0; i < on.joints.size(); i++) {
            for (int side = 0; side < (on.joints.get(i).isMiddle() ? 1 : 2); side++) {
                float[] at = room().at(on.joints.get(i), side == 1);
                Vector3f p = view.onScreen(at);
                float far = (float) Math.hypot(p.x - mouseX, p.y - mouseY) + (side == 1 && view.view.from == From.SIDE ? 0.5F : 0.0F);
                if (i != joint && far < best && on.bars.stream().anyMatch(isThere(i, side == 1, on))) {
                    best = far;
                    out = new End(i, side == 1, at);
                }
            }
        }
        if (out != null) {
            return out;
        }
        Hit hit = view.bar(on, mouseX, mouseY, bar, joint, CATCH * 0.7F);
        float[] at = hit.isSomething() ? hit.at() : view.under(mouseX, mouseY, through);
        // (What's nearly in the middle is.)
        Joint there = room().nearest(at);
        boolean left = at[0] < 0.0F && !there.isMiddle();
        return new End(-1, left, room().at(there, left));
    }

    /** Whether a bar goes through that joint, on that side. */
    private static java.util.function.Predicate<Bar> isThere(int joint, boolean left, CageDesign on) {
        return bar -> bar.spots().stream().anyMatch(spot -> spot.joint() == joint && (spot.left() == left || on.isPair(bar) || on.joints.get(joint).isMiddle()));
    }

    /** Moves the joint that's held to where the mouse is. */
    private void drag(double mouseX, double mouseY) {
        frame();
        End to = end(untouched, mouseX, mouseY, held.at(), held.joint(), -1);
        boolean left = held.other();
        // (It stays on its own side: past the middle, it's in the middle.)
        float[] at = to.at.clone();
        at[0] = to.joint >= 0 ? Math.abs(at[0]) * (left ? -1.0F : 1.0F) : left ? Math.min(0.0F, at[0]) : Math.max(0.0F, at[0]);
        if (untouched.isKeptInTheMiddle(held.joint())) {
            at[0] = 0.0F;
        }
        CageDesign now = untouched.moved(held.joint(), room().nearest(at));
        if (!now.equals(design)) {
            design = now;
            picked = -1;
        }
    }

    /** Puts a bend in the bar that's picked, where it was taken hold of, and takes hold of that instead. */
    private void bend() {
        float[] at = held.at().clone();
        if (held.other()) {
            at[0] = -at[0];
        }
        Joint there = room().nearest(at);
        while (design.joints.contains(there)) { // (or it'd be that one that's pulled about)
            there = new Joint(there.across(), there.up() > 0 ? there.up() - 1 : 1, there.along());
        }
        boolean left = at[0] < 0.0F && !there.isMiddle();
        CageDesign bent = design.bent(held.bar(), held.piece(), there, left);
        if (bent == null) {
            showFeedback(say(design.joints.size() >= CageDesign.MOST_JOINTS ? "full" : "full.bends"), false);
            hold = Hold.NOTHING;
            return;
        }
        untouched = design;
        int joint = bent.joints.indexOf(there);
        if (joint < 0) {
            hold = Hold.NOTHING;
            return;
        }
        held = new Hit(joint, -1, held.other() ? !left : left, 0, held.at());
        unbent = untouched;
        untouched = bent;
        hold = Hold.JOINT;
    }

    /** What there was before a bend was put in, if that's what's going on. */
    @Nullable
    private CageDesign unbent;

    private void add() {
        if (from == null || to == null || from.joint >= 0 && from.joint == to.joint && from.left == to.left || far(from.at, to.at) < 1.0F) {
            return;
        }
        if (design.bars.size() >= CageDesign.MOST_BARS || design.joints.size() + 2 > CageDesign.MOST_JOINTS) {
            showFeedback(say("full"), false);
            return;
        }
        List<Joint> joints = new ArrayList<>(design.joints);
        List<Bar> bars = new ArrayList<>(design.bars);
        bars.add(new Bar(List.of(spot(from, joints), spot(to, joints)), true, false));
        change(design.with(joints, bars));
        if (design.bars.size() == bars.size()) {
            picked = bars.size() - 1;
            pickedOther = false;
        }
    }

    private static float far(float[] a, float[] b) {
        return (float) Math.sqrt(Mth.square(a[0] - b[0]) + Mth.square(a[1] - b[1]) + Mth.square(a[2] - b[2]));
    }

    private Spot spot(End end, List<Joint> joints) {
        if (end.joint >= 0) {
            return new Spot(end.joint, end.left);
        }
        Joint there = room().nearest(end.at);
        int is = joints.indexOf(there);
        if (is < 0) {
            is = joints.size();
            joints.add(there);
        }
        return new Spot(is, end.left);
    }

    /** Takes a bar out; or a joint, and every bar that went through it goes straight past, if there's enough of it left. */
    private void erase(Hit hit) {
        List<Bar> bars = new ArrayList<>();
        for (int i = 0; i < design.bars.size(); i++) {
            Bar bar = design.bars.get(i);
            List<Spot> left = bar.spots().stream().filter(spot -> spot.joint() != hit.joint()).toList();
            if (i != hit.bar() && left.size() > 1) {
                bars.add(bar.with(left));
            }
        }
        change(design.with(design.joints, bars));
        picked = -1;
        play(SoundEvents.CHAIN_BREAK, 1.2F, 0.5F);
        refresh();
    }

    /** Where a bar that starts at nothing starts: how far away that is, seen from here. */
    private float[] plane() {
        CageRoom room = room();
        return new float[] {room.outer(room.belt), room.top, room.middle};
    }

    // ---- buttons ----

    private Button button(Component text, Runnable does, int x, int y, int wide, int tall) {
        return addRenderableWidget(Button.builder(text, button -> does.run()).bounds(leftPos + x, topPos + y, wide, tall).build());
    }

    private Button tool(Component text, String hint, Runnable does, int x, int y, int wide) {
        Button button = button(text, does, x, y, wide, 14);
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
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, UNDER_Y, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 91, UNDER_Y, 13);
        int x = VIEW_X + 108;
        for (Tool each : Tool.values()) {
            String id = each.name().toLowerCase(Locale.ROOT);
            does[each.ordinal()] = tool(say("tool." + id), "tool." + id + ".hint", () -> use(each), x, UNDER_Y, TOOL_WIDTHS[each.ordinal()]);
            x += TOOL_WIDTHS[each.ordinal()];
        }
        undo = tool(say("undo"), "undo.hint", this::undo, x + 1, UNDER_Y, 28);
        x = VIEW_X + 108;
        for (From each : new From[] {From.FREE, From.SIDE, From.TOP, From.FRONT}) {
            tool(say("look." + each.name().toLowerCase(Locale.ROOT)), "look.hint", () -> view.view.look(each), x, NAME_Y, each == From.FRONT ? 35 : 26);
            x += 26;
        }
        for (int i = 0; i < pages.length; i++) {
            int which = i;
            pages[i] = button(say("page." + PAGE_NAMES[i]), () -> turnTo(which), ROWS_X + i * ROWS_WIDTH / pages.length, TOP, ROWS_WIDTH / pages.length, 14);
        }
        name = new EditBox(font, leftPos + VIEW_X + 1, topPos + NAME_Y + 1, NAME_WIDTH - 2, 12, say("name"));
        name.setMaxLength(CageDesign.LONGEST_NAME);
        name.setHint(say("name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(design.name);
        name.setResponder(text -> {
            if (!CageDesign.tidy(text).equals(design.name)) {
                design = design.named(text); // (a letter at a time isn't worth going back over)
                refresh();
            }
        });
        name.setTooltip(Tooltip.create(say("name.hint")));
        addRenderableWidget(name);
        showSign();
        refresh();
    }

    private void use(Tool tool) {
        this.tool = tool;
        refresh();
    }

    private void turnTo(int page) {
        this.page = page;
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
        for (Tool each : Tool.values()) {
            does[each.ordinal()].active = tool != each;
        }
        for (int i = 0; i < pages.length; i++) {
            pages[i].visible = drawing;
            pages[i].active = i != page;
        }
        make.active = menu.canMake(design);
        undo.active = !before.isEmpty();
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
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
        work = new CageWork(making);
        workView = new CageWorkView(making, work);
        trace.reset();
        told = false;
        seen = menu.times();
        mouseWasX = Double.NaN;
        aim = 0.5F;
        picking = null;
        setFocused(null);
        clearFeedback();
        send(CageMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        noise(ModSounds.CAGE_CREAK.get(), CageWork.Stage.PUMP, () -> work.isPaused() || !holding || work.stroke() <= 0.01F ? 0.0 : 0.6, () -> 0.8 + 0.4 * work.pumped() / CageWork.FURTHEST);
        noise(ModSounds.CAGE_SAW.get(), CageWork.Stage.SAW, () -> work.isPaused() ? 0.0 : 0.25 + 0.5 * work.press(), () -> 1.25 - 0.4 * work.press());
        noise(ModSounds.CAGE_WELD.get(), CageWork.Stage.WELD, () -> work.welding() >= 0 && holding ? 0.6 : 0.0, () -> 1.0);
    }

    /** A noise that's there as long as there's still {@code stage} to do, and heard while that's being done. */
    private void noise(SoundEvent sound, CageWork.Stage stage, DoubleSupplier loud, DoubleSupplier high) {
        CageWork of = work;
        // (One that's quiet for long stops by itself: a whisper keeps it going till it's wanted.)
        minecraft.getSoundManager().play(new WheelSound(sound, Vec3.atCenterOf(menu.pos()),
                () -> !isGoing() || work != of || isPast(stage) ? -1.0 : work.stage() == stage ? Math.max(0.02, loud.getAsDouble()) : 0.02, high, () -> { }));
    }

    private boolean isPast(CageWork.Stage stage) {
        return switch (stage) {
            case SLIDE, PUMP -> work.bent() >= work.bends();
            case SLANT, SAW -> work.notched() >= work.notches();
            default -> work.isOver();
        };
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new CageMakingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(CageMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        CageWork.Stage stage = work.stage();
        int bent = work.bent();
        int notched = work.notched();
        int grabs = work.grabs();
        int welds = work.welds();
        int burnt = work.burnt();
        float stroke = work.stroke();
        int input = CageWork.input(holding, aim);
        work.step(input);
        trace.write(input);
        if (stage == CageWork.Stage.SLIDE && work.stage() == CageWork.Stage.PUMP) {
            play(ModSounds.CAGE_CLINK.get(), 1.0F, 0.6F);
            holding = false;
        }
        if (stage == CageWork.Stage.PUMP && holding && work.stage() == stage && work.stroke() < 1.0F && (stroke >= 1.0F || stroke <= 0.01F && work.stroke() > 0.5F)) {
            play(ModSounds.CAGE_PUMP.get(), 0.95F + 0.1F * work.pumped() / CageWork.FURTHEST, 0.6F);
        }
        if (work.bent() > bent) {
            play(ModSounds.CAGE_CLINK.get(), Math.abs(work.missed(bent)) <= 1.2F ? 1.15F : 0.8F, 0.7F);
        }
        if (stage == CageWork.Stage.SLANT && work.stage() == CageWork.Stage.SAW) {
            play(ModSounds.CAGE_CLINK.get(), 1.3F, 0.5F);
            holding = false;
        }
        if (work.grabs() > grabs) {
            play(ModSounds.CAGE_GRAB.get(), 1.0F, 0.7F);
            holding = false;
        }
        if (work.notched() > notched) {
            play(ModSounds.CAGE_CLINK.get(), 0.9F, 0.7F);
            holding = false;
        }
        if (work.burnt() > burnt) {
            play(SoundEvents.FIRE_EXTINGUISH, 1.4F, 0.4F);
            holding = false;
        } else if (work.welds() > welds) {
            play(SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, 0.4F);
        }
        if (work.isUsed() && !told) {
            told = true;
            send(CageMakingPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(CageMakingPayload.DONE, trace.toByteArray());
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
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public CageWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up, turns to a page, looks at it from somewhere else, or does what a pair of hands would.

    public void show(CageDesign design, int page) {
        turnTo(page);
        set(design);
        before.clear();
        refresh();
    }

    public CageDesign design() {
        return design;
    }

    public void look(From from, float yaw, float pitch) {
        view.view.look(from);
        view.view.turn(yaw, pitch);
    }

    public void take(Tool tool) {
        use(tool);
    }

    /** Where on the screen joint {@code joint} is, on that side; or, if it's -1, the middle of the first piece of bar {@code bar}. */
    public float[] spot(int joint, int bar, boolean left) {
        frame();
        float[] at = joint >= 0 ? room().at(design.joints.get(joint), left) : null;
        if (at == null) {
            float[] a = CageView.at(design, room(), design.bars.get(bar).spots().get(0));
            float[] b = CageView.at(design, room(), design.bars.get(bar).spots().get(1));
            at = new float[] {(a[0] + b[0]) / 2.0F, (a[1] + b[1]) / 2.0F, (a[2] + b[2]) / 2.0F};
        }
        Vector3f on = view.onScreen(at);
        return new float[] {on.x, on.y};
    }

    /** Where to click for the first row's arrow. */
    public double[] toClick() {
        return new double[] {leftPos + ROWS_X + ROWS_WIDTH - 5, topPos + ROWS_Y + ROW / 2.0};
    }

    /** Has the colors laid out for {@code pick}. */
    public void pick(Pick pick) {
        List<Row> rows = rows();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).pick == pick) {
                open(pick, i);
            }
        }
    }

    public void hand(int input) {
        holding = (input & CageWork.DOWN) != 0;
        aim = (input & 127) / (float) CageWork.HIGH;
    }

    // ---- the mouse and the keys ----

    private boolean over(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    private int rowAt(double mouseX, double mouseY) {
        int i = Mth.floor((mouseY - topPos - ROWS_Y) / ROW);
        return phase != Phase.DRAWING || picking != null || mouseX < leftPos + ROWS_X || mouseX >= leftPos + ROWS_X + ROWS_WIDTH || i < 0 || i >= rows().size() ? -1 : i;
    }

    /** The sort of crash whose bar's under the mouse, or null. */
    @Nullable
    private CageTest.Hit guardAt(double mouseX, double mouseY) {
        int i = Mth.floor((mouseY - topPos - GUARDS_Y) / GUARD);
        return phase != Phase.DRAWING || picking != null || hold != Hold.NOTHING || !over(mouseX, mouseY, ROWS_X, GUARDS_Y, ROWS_WIDTH, 4 * GUARD) ? null : CageTest.Hit.values()[Mth.clamp(i, 0, 3)];
    }

    private boolean overView(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && picking == null && over(mouseX, mouseY, VIEW_X, TOP, VIEW_WIDTH, VIEW_HEIGHT);
    }

    private void frame() {
        view.in(room(), menu.car());
        view.frame(leftPos + VIEW_X + 2, topPos + TOP + 2, leftPos + VIEW_X + VIEW_WIDTH - 2, topPos + TOP + VIEW_HEIGHT - 2);
    }

    private Hit hitAt(double mouseX, double mouseY) {
        if (!overView(mouseX, mouseY) || page != BARS || hold == Hold.VIEW || hold == Hold.PAN) {
            return Hit.NOTHING;
        }
        frame();
        return view.at(design, mouseX, mouseY);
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
        if (hold == Hold.NEW) {
            add();
            from = null;
            to = null;
        }
        if (untouched != null && hold != Hold.NEW) { // (however far it was dragged, that's the one change)
            CageDesign now = design;
            design = unbent != null ? unbent : untouched;
            untouched = null;
            unbent = null;
            change(now);
        }
        hold = Hold.NOTHING;
        held = Hit.NOTHING;
        holding = false;
        if (make != null) {
            refresh();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            holding = true;
            mouseWasX = mouseX;
            mouseWasY = mouseY;
            aim = workView.aim(mouseX, mouseY);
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
            Row is = rows().get(row);
            boolean left = mouseX - leftPos >= VALUE_X && mouseX - leftPos < VALUE_X + 10;
            boolean right = mouseX - leftPos >= ROWS_X + ROWS_WIDTH - 10;
            if (is.pick != null && is.pick.isColor() && !left && !right && button == 0) {
                open(is.pick, row);
            } else {
                step(is, button == 1 || left ? -1 : 1);
            }
            click();
            return true;
        }
        if (overView(mouseX, mouseY) && button <= 2) {
            setFocused(null);
            press(mouseX, mouseY, button);
            return true;
        }
        if (!super.mouseClicked(mouseX, mouseY, button)) {
            setFocused(null);
            return false;
        }
        return true;
    }

    private void press(double mouseX, double mouseY, int button) {
        Hit hit = button == 0 ? hitAt(mouseX, mouseY) : Hit.NOTHING;
        grabX = mouseX;
        grabY = mouseY;
        hold = button != 0 || view.view.from != From.FREE ? Hold.PAN : Hold.VIEW;
        if (page != BARS || button != 0) {
            return;
        }
        switch (tool) {
            case MOVE -> {
                if (hit.joint() >= 0) {
                    hold = Hold.JOINT;
                    held = hit;
                    untouched = design;
                    picked = -1;
                } else if (hit.bar() >= 0) {
                    hold = Hold.PICKED;
                    held = hit;
                    picked = hit.bar();
                    pickedOther = hit.other();
                } else {
                    picked = -1;
                }
            }
            case BAR -> {
                if (hit.isSomething() || view.view.from != From.FREE) { // (looked at any old way, there's no telling how far away nothing is)
                    from = end(design, mouseX, mouseY, plane(), -1, -1);
                    to = null;
                    hold = Hold.NEW;
                }
                picked = -1;
            }
            case ERASE -> {
                if (hit.isSomething()) {
                    erase(hit);
                    hold = Hold.NOTHING;
                }
            }
        }
        refresh();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        switch (hold) {
            case JOINT -> drag(mouseX, mouseY);
            case PICKED -> {
                if (Math.hypot(mouseX - grabX, mouseY - grabY) > 3.0) {
                    bend();
                    if (hold == Hold.JOINT) {
                        drag(mouseX, mouseY);
                    }
                }
            }
            case NEW -> {
                frame();
                to = end(design, mouseX, mouseY, from.at, from.joint, -1);
            }
            case VIEW -> view.view.turn((float) dragX * 0.9F, (float) dragY * 0.7F);
            case PAN -> view.view.push((float) dragX, (float) dragY);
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
            step(rows().get(row), scrollY > 0.0 ? 1 : -1);
            return true;
        }
        if (overView(mouseX, mouseY) && hold == Hold.NOTHING) {
            frame();
            view.view.zoom((float) Math.pow(1.18, scrollY), mouseX, mouseY);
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
                case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                    // (From one joint to the next, or a little further over.)
                    float by = work.stage() == CageWork.Stage.WELD ? 1.0F / work.seams.size() : 0.01F;
                    aim = Mth.clamp(aim + (key == GLFW.GLFW_KEY_RIGHT ? by : -by), 0.0F, 1.0F);
                    return true;
                }
                default -> {
                }
            }
            return super.keyPressed(key, scan, modifiers);
        }
        if (phase == Phase.DRAWING && name.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                setFocused(null);
                return true;
            }
            return name.keyPressed(key, scan, modifiers) || key != GLFW.GLFW_KEY_TAB || super.keyPressed(key, scan, modifiers); // (and "e" doesn't shut it)
        }
        if (phase == Phase.DRAWING && key == GLFW.GLFW_KEY_Z && hasControlDown() && undo.active && hold == Hold.NOTHING) {
            undo();
            return true;
        }
        if (phase == Phase.DRAWING && (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) && isPicked() && hold == Hold.NOTHING) {
            erase(new Hit(-1, picked, false, 0, null));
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
            workView.in(leftPos + 8, topPos + TOP, leftPos + WIDTH - 8, topPos + BUTTONS_Y - 5);
            // (Whoever'd rather use the arrow keys can: the hand only goes where the mouse is when that moves.)
            if (!Double.isNaN(mouseWasX) && (Math.abs(mouseX - mouseWasX) >= 1.0 || Math.abs(mouseY - mouseWasY) >= 1.0)) {
                aim = workView.aim(mouseX, mouseY);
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
            graphics.renderTooltip(font, font.split(about(rows().get(row)), 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || hold != Hold.NOTHING) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        CageTest.Hit guard = guardAt(mouseX, mouseY);
        Hit hit = hitAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = menu.materials(design).get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (guard != null) {
            // (Under them, so as not to be in the way of the bars that light up.)
            graphics.renderTooltip(font, font.split(say("guard." + guard.id() + ".hint"), ROWS_WIDTH - 6), leftPos + ROWS_X - 8, topPos + FIGURES_Y + 16);
        } else if (hit.isSomething()) {
            graphics.renderComponentTooltip(font, about(hit), mouseX, mouseY);
        } else if (over(mouseX, mouseY, ROWS_X, FIGURES_Y, ROWS_WIDTH, 20) && !design.test().faults.isEmpty()) {
            graphics.renderComponentTooltip(font, design.test().faults.stream().map(Fault::what).distinct().map(what -> (Component) new Fault(what, -1, -1).displayName().copy().withStyle(what.isBad ? ChatFormatting.RED : ChatFormatting.GOLD)).toList(),
                    mouseX, mouseY);
        }
    }

    private Component about(Row row) {
        if (row.pick == Pick.CABIN && menu.car() != null && menu.room() == room()) {
            return say("row.cabin.near", menu.car().getDisplayName());
        }
        return row.pick == Pick.METAL ? say("metal." + design.metal().name().toLowerCase(Locale.ROOT) + ".hint") : say("row." + row.label + ".hint");
    }

    /** What there is to say about what's under the mouse: what it is, what a crash does to it, and what the tool that's picked would. */
    private List<Component> about(Hit hit) {
        List<Component> out = new ArrayList<>();
        CageTest test = design.test();
        if (hit.joint() >= 0) {
            out.add(say(test.isFoot(hit.joint(), hit.other()) ? "is.foot" : isBend(hit.joint()) ? "is.bend" : "is.joint"));
        } else {
            Bar bar = design.bars.get(hit.bar());
            out.add(say(bar.brace() ? "bar.brace" : "bar.main"));
            CageTest.Hit worst = CageTest.Hit.FRONT;
            for (CageTest.Hit each : CageTest.Hit.values()) {
                worst = test.each[each.ordinal()][hit.bar()] > test.each[worst.ordinal()][hit.bar()] ? each : worst;
            }
            float load = test.loads[hit.bar()];
            out.add(say(load >= 1.0F ? "load.bends" : "load", worst.displayName(), Math.round(Math.min(9.99F, load) * 100.0F)).copy().withStyle(load >= 1.0F ? ChatFormatting.RED : ChatFormatting.GRAY));
        }
        for (Fault fault : test.faults) {
            if (hit.bar() >= 0 && fault.bar() == hit.bar() || hit.joint() >= 0 && (fault.joint() == hit.joint() || fault.what().isBad && isOf(fault, hit.joint()))) {
                out.add(fault.displayName().copy().withStyle(fault.what().isBad ? ChatFormatting.RED : ChatFormatting.GOLD));
            }
        }
        out.add(say("tool." + tool.name().toLowerCase(Locale.ROOT) + (hit.joint() >= 0 ? ".joint" : ".bar")).copy().withStyle(ChatFormatting.DARK_AQUA));
        return out;
    }

    /** Whether what's wrong is with a bar that goes through that joint. */
    private boolean isOf(Fault fault, int joint) {
        return fault.bar() >= 0 && fault.bar() < design.bars.size() && design.bars.get(fault.bar()).has(joint);
    }

    private boolean isBend(int joint) {
        return design.bars.stream().anyMatch(bar -> {
            for (int k = 1; k < bar.spots().size() - 1; k++) {
                if (bar.spots().get(k).joint() == joint) {
                    return true;
                }
            }
            return false;
        });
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
            drawGuards(graphics, mouseX, mouseY);
            drawFigures(graphics);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + TOP;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 5;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        if (phase == Phase.MAKING) {
            workView.in(x0, y0, x1, y1);
            workView.draw(graphics, font, holding);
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

    private static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 24; shift += 8) {
            out |= Math.round(Mth.lerp(t, a >> shift & 255, b >> shift & 255)) << shift;
        }
        return out;
    }

    private void drawView(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF000000 | PAPER);
        frame();
        Hit hit = hold == Hold.JOINT || hold == Hold.NEW ? Hit.NOTHING : hitAt(mouseX, mouseY);
        CageTest.Hit guard = guardAt(mouseX, mouseY);
        CageTest test = design.test();
        graphics.enableScissor(x0, y0, x1, y1);
        if (page == FINISH) {
            view.car(graphics, PAPER, 0x78);
            view.made(graphics, design);
        } else {
            view.car(graphics, PAPER, 0xA8);
            float beat = 0.5F + 0.5F * Mth.sin(Util.getMillis() * 0.008F);
            view.bars(graphics, design, bar -> {
                // (There's no telling what it'd take till nothing's wrong with it: only what is stands out.)
                int color = !test.isSound() ? test.faults.stream().anyMatch(fault -> fault.what().isBad && fault.bar() == bar) ? mix(0xE0281C, 0xFFB0A0, beat) : 0x8C97A6
                        : CageTest.color(guard == null ? test.loads[bar] : test.each[guard.ordinal()][bar]);
                return bar == picked ? mix(color, 0xFFFFFF, 0.55F + 0.2F * beat) : bar == hit.bar() ? mix(color, 0xFFFFFF, 0.4F) : color;
            });
            if (hold == Hold.NEW && to != null) {
                view.maybe(graphics, from.at, to.at, design.half(true), 0xFFFFFF);
            }
            drawJoints(graphics, hit, test);
        }
        Component feedback = !test.isSound() ? null : page == FINISH ? null : say("view." + tool.name().toLowerCase(Locale.ROOT));
        if (feedback != null && hold == Hold.NOTHING) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 340.0F);
            graphics.fill(x0, y1 - 12, x1, y1, 0xA0101C28);
            graphics.drawString(font, fit(feedback, VIEW_WIDTH - 8), x0 + 4, y1 - 10, 0xFFC3D3E2, false);
            graphics.pose().popPose();
        }
        graphics.disableScissor();
        CagePreset preset = CagePreset.of(design);
        Component named = fit(preset == null ? say("own") : preset.displayName(), 75);
        graphics.drawString(font, named, x0 + 14 + (76 - font.width(named)) / 2, topPos + UNDER_Y + 3, LABEL_COLOR, false);
    }

    private void drawJoints(GuiGraphics graphics, Hit hit, CageTest test) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 290.0F);
        graphics.drawManaged(() -> {
            for (Bar bar : design.bars) {
                for (Bar one : design.isPair(bar) ? List.of(bar, bar.other()) : List.of(bar)) {
                    for (Spot spot : one.spots()) {
                        Vector3f on = view.onScreen(CageView.at(design, room(), spot));
                        boolean is = hit.joint() == spot.joint() && hit.other() == spot.left();
                        boolean foot = test.isFoot(spot.joint(), spot.left());
                        Ink.disc(graphics, on.x, on.y, is ? 4.0F : 2.4F, 0xFF10202F);
                        // (A bar that's seen from its end is nothing but its joints: they say if it's in the way.)
                        boolean wrong = test.faults.stream().anyMatch(fault -> fault.what().isBad && isOf(fault, spot.joint()));
                        Ink.disc(graphics, on.x, on.y, is ? 3.0F : wrong ? 2.2F : 1.5F, is ? AMBER : wrong ? 0xFFF0352B : foot ? 0xFF8FE39A : 0xFFF4F6F8);
                    }
                }
            }
            for (End end : new End[] {from, to}) {
                if (hold == Hold.NEW && end != null) {
                    Vector3f on = view.onScreen(end.at);
                    Ink.disc(graphics, on.x, on.y, 4.0F, 0xFF10202F);
                    Ink.disc(graphics, on.x, on.y, 3.0F, end.joint >= 0 ? AMBER : 0xFFFFFFFF);
                }
            }
        });
        graphics.pose().popPose();
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        List<Row> rows = rows();
        int from = leftPos + VALUE_X;
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            Pick pick = row.pick;
            int y = topPos + ROWS_Y + i * ROW;
            graphics.drawString(font, fit(pick == null ? say("row." + row.label) : pick.displayName(), VALUE_X - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, pick != null && picking == pick ? 0xFFFFFFFF : 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean color = pick != null && pick.isColor();
            boolean left = i == hovered && mouseX >= from && mouseX < from + 10;
            boolean right = i == hovered && (mouseX >= to - 10 || !color && !left);
            graphics.drawString(font, "<", from + 3, y + 1, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 1, right ? 0xFF000000 : DIM, false);
            int swatch = color ? design.get(pick) : pick == Pick.METAL ? design.metal().light : -1;
            int start = from + 10;
            if (swatch != -1) {
                graphics.fill(start + 1, y + 2, start + 10, y + ROW - 3, 0xFF33373D);
                graphics.fill(start + 2, y + 3, start + 9, y + ROW - 4, 0xFF000000 | swatch);
                start += 11;
            }
            Component says = fit(says(row), to - 10 - start);
            graphics.drawString(font, says, start + (to - 10 - start - font.width(says)) / 2, y + 1, 0xFF202020, false);
        }
    }

    /** How much it keeps off of a crash from each side. */
    private void drawGuards(GuiGraphics graphics, int mouseX, int mouseY) {
        CageTest test = design.test();
        CageTest.Hit hovered = guardAt(mouseX, mouseY);
        int from = leftPos + VALUE_X;
        int to = leftPos + ROWS_X + ROWS_WIDTH - 27;
        for (CageTest.Hit hit : CageTest.Hit.values()) {
            int y = topPos + GUARDS_Y + hit.ordinal() * GUARD;
            float guard = test.isSound() ? test.guard(hit) : 0.0F;
            graphics.drawString(font, fit(hit.displayName(), VALUE_X - ROWS_X - 3), leftPos + ROWS_X, y + 1, hit == hovered ? 0xFF000000 : LABEL_COLOR, false);
            graphics.fill(from, y + 1, to, y + GUARD - 2, hit == hovered ? 0xFF000000 : 0xFF373737);
            graphics.fill(from + 1, y + 2, to - 1, y + GUARD - 3, 0xFF8B8B8B);
            graphics.fill(from + 1, y + 2, from + 1 + Math.round((to - from - 2) * Mth.clamp(guard, 0.0F, 1.0F)), y + GUARD - 3, 0xFF000000 | Mth.hsvToRgb(0.33F * Mth.clamp(guard * 1.15F, 0.0F, 1.0F), 0.75F, 0.75F));
            Component much = say("percent", Math.round(guard * 100.0F));
            graphics.drawString(font, much, to + 27 - font.width(much), y + 1, LABEL_COLOR, false);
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

    /** What it'd do in a car; or what's wrong with it. */
    private void drawFigures(GuiGraphics graphics) {
        int x = leftPos + ROWS_X;
        int y = topPos + FIGURES_Y;
        CageTest test = design.test();
        Fault worst = test.faults.stream().filter(fault -> fault.what().isBad).findFirst().orElse(test.faults.isEmpty() ? null : test.faults.getFirst());
        CustomPart part = CageLook.part(design);
        drawLine(graphics, say("figures", (int) part.mass(), String.format(Locale.ROOT, "%.1f", test.length)), x, y, LABEL_COLOR);
        if (worst != null) {
            drawLine(graphics, worst.displayName(), x, y + 10, worst.what().isBad ? BAD : 0xFF7A4F00);
        } else {
            drawLine(graphics, say("figures.car", Math.round(test.armor() * 100.0F), String.format(Locale.ROOT, "%.1f", test.turn() * 100.0F)), x, y + 10, DIM);
        }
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
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say("then", making.room().displayName()), half * 2 - 20));
        int height = 98 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + TOP + (BUTTONS_Y - 22 - height) / 2;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.fill(cx - half - 1, y - 1, cx + half + 1, y + height + 1, color);
        graphics.fill(cx - half, y, cx + half, y + height, 0xFF20242A);
        graphics.pose().pushPose();
        graphics.pose().translate(cx - 32.0F, y + 2.0F, 20.0F);
        graphics.pose().scale(4.0F, 4.0F, 1.0F);
        graphics.renderFakeItem(CustomPartItem.fresh(CageLook.part(making)), 0, 0);
        graphics.pose().popPose();
        graphics.pose().translate(0.0F, 0.0F, 320.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, y + 74, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, head, -font.width(head) / 2, 0, color, false);
        graphics.pose().popPose();
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), cx - font.width(lines.get(i)) / 2, y + 90 + i * 10 + (i >= split ? 3 : 0), i < split ? PALE : 0xFF98A1AD, false);
        }
        graphics.pose().popPose();
    }
}
