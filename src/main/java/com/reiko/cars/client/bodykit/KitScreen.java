package com.reiko.cars.client.bodykit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.bodykit.Dial;
import com.reiko.cars.bodykit.Fill;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.KitDesign.What;
import com.reiko.cars.bodykit.KitMenu;
import com.reiko.cars.bodykit.KitPreset;
import com.reiko.cars.bodykit.KitShapes;
import com.reiko.cars.bodykit.KitSums;
import com.reiko.cars.bodykit.KitThing;
import com.reiko.cars.bodykit.KitWork;
import com.reiko.cars.bodykit.Rivets;
import com.reiko.cars.bodykit.Skin;
import com.reiko.cars.client.glass.BenchSound;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.network.KitMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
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
 * The Body Kit Bench's screen, for grilles, bumpers and spoilers. The board on it is as wide as a car, and what's drawn on there is the thing itself, as it'll be. Each
 * tab looks at it from where that's best: its edges are pulled about from in front and from above, a wing's end plates from the side, and on the last it's on a car.
 * Then it's cut out and riveted together by hand (see {@link KitWork}), and at the end there's how it came out.
 */
public final class KitScreen extends ShopScreenBase<KitMenu> {
    private static final int WIDTH = 408;
    private static final int HEIGHT = 236;
    /** How many of a screen's pixels a point of the board is: a little less than there's room for, so that what's at the edge can be got hold of. */
    private static final float POINT = 1.84F;
    private static final int HALF = KitDesign.HALF;
    private static final int BOARD_X = 12;
    private static final int BOARD_Y = 21;
    private static final int BOARD_WIDTH = HALF * 4;
    private static final int BOARD_HEIGHT = KitDesign.TALL * 2;
    /** Where the middle of it is across the board, and how far down the board it begins. */
    private static final float MIDDLE = BOARD_X + BOARD_WIDTH / 2.0F;
    private static final float TOP = BOARD_Y + 5.0F;
    /** What there is to pick from, under the board: three lines in three columns, or cells all the way across. */
    private static final int PANEL_Y = BOARD_Y + BOARD_HEIGHT + 5;
    private static final int ROW = 12;
    private static final int LINES = 3;
    private static final int COLUMN = 129;
    private static final int COLUMN_WIDTH = 127;
    private static final int LABEL = 50;
    private static final int COST_Y = HEIGHT - 45;
    private static final int BUTTONS_Y = HEIGHT - 25;
    private static final int TABS_X = 112;
    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int GOOD = 0xFF1E6B34;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int LINED = 0x9040DAF4;
    private static final int UNDO = 80;
    /** How far in front of the screen things are drawn, and what's written over them. */
    private static final float FAR = 180.0F;
    private static final float OVER = 420.0F;

    /** What there is to do to it, and where it's seen from for that. */
    public enum Tab {
        SHAPE, BARS, ABOVE, ENDS, PARTS, LOOK, CAR;

        static List<Tab> of(What what) {
            return switch (what) {
                case GRILLE -> List.of(SHAPE, BARS, PARTS, LOOK, CAR);
                case SPOILER -> List.of(SHAPE, ABOVE, ENDS, PARTS, LOOK, CAR);
                default -> List.of(SHAPE, ABOVE, PARTS, LOOK, CAR);
            };
        }

        String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** What's going on. */
    private enum Phase {
        DRAWING, CUTTING, RIVETING,
        /** It's done, but the server hasn't said how it came out yet. */
        WAITING, DONE
    }

    /** Something to pick, in place {@code slot} under the board: what it is now, going on to the next or back, a color to show with it (or -1), and all there are. */
    private record Row(int slot, Component label, Component hint, Component value, IntConsumer step, int chip, @Nullable Runnable all) {
    }

    /** Something to press under the board: in a color, if it isn't words. {@code kind} is one that can be dragged off onto it. */
    private record Cell(int x, int y, int w, int h, Component text, int color, int chip, Component hint, boolean on, boolean active, @Nullable KitThing.Kind kind, Runnable does) {
    }

    /** One of a list to pick from: see {@link #choose}. */
    private record Choice(Component text, int color, int chip, boolean on, Runnable does) {
    }

    /** What it's made of, for whoever would sooner not choose: two or three skins that go together. */
    private static final Skin[][] SCHEMES = {
            {Skin.CHROME, Skin.CHROME, Skin.BLACK}, {Skin.PAINTED, Skin.BLACK, Skin.BLACK}, {Skin.BLACK, Skin.ENAMEL, Skin.BLACK}, {Skin.CARBON, Skin.GLOSS, Skin.BRUSHED},
            {Skin.CARBON, Skin.CARBON, Skin.ENAMEL}, {Skin.GOLD, Skin.BLACK, Skin.GOLD}, {Skin.PAINTED, Skin.CHROME, Skin.CHROME}, {Skin.STEEL, Skin.STEEL, Skin.RUBBER},
            {Skin.BRUSHED, Skin.BLACK, Skin.BRUSHED}, {Skin.GLOSS, Skin.GLOSS, Skin.ENAMEL}, {Skin.COPPER, Skin.BLACK, Skin.COPPER}, {Skin.WOOD, Skin.CHROME, Skin.CHROME},
            {Skin.ENAMEL, Skin.CHROME, Skin.CHROME}, {Skin.PAINTED, Skin.ENAMEL, Skin.CARBON}, {Skin.PLASTIC, Skin.BLACK, Skin.STEEL}};

    /** How far out a bumper goes at each place, or how far back a spoiler does and how long it is: shapes to start from, seen from above. */
    private enum Sweep {
        STRAIGHT(new int[] {2, 2, 2, 2, 2, 2, 2}, new int[] {3, 3, 3, 3, 3, 3, 3}, new int[] {34, 34, 34, 34, 34, 34, 34}),
        BOWED(new int[] {7, 7, 6, 5, 4, 2, 1}, new int[] {2, 2, 3, 4, 5, 7, 9}, new int[] {34, 34, 34, 33, 32, 30, 28}),
        POINTED(new int[] {10, 8, 6, 4, 3, 2, 1}, new int[] {1, 2, 4, 5, 7, 8, 10}, new int[] {38, 36, 34, 32, 30, 28, 26}),
        HOLLOW(new int[] {1, 1, 2, 3, 5, 5, 2}, new int[] {7, 7, 6, 5, 4, 3, 2}, new int[] {38, 38, 37, 35, 32, 28, 24}),
        STEPPED(new int[] {6, 6, 6, 2, 2, 2, 1}, new int[] {3, 3, 3, 3, 6, 6, 6}, new int[] {30, 30, 30, 30, 44, 44, 44});

        final int[] out;
        final int[] back;
        final int[] length;

        Sweep(int[] out, int[] back, int[] length) {
            this.out = out;
            this.back = back;
            this.length = length;
        }
    }

    /** What was on the board last, of each, so it's still there when somebody comes back; and which of them it was. */
    private static final Map<What, KitDesign> LAST = new EnumMap<>(What.class);
    private static What lastWhat = What.GRILLE;
    private static boolean signed = true;
    /** Which tabs somebody's got the idea of: there's no more need to say what to do there. */
    private static final Set<Tab> KNOWN = EnumSet.noneOf(Tab.class);
    /** How wide the next bar's going to be, and whether there's to be another on the other side. */
    private static int barWide = 3;
    private static boolean barBoth = true;

    private KitDesign design;
    /** What's drawn: the same, but for a moment while something's being dragged about. */
    private KitDesign shown;
    private Phase phase = Phase.DRAWING;
    private Tab tab = Tab.SHAPE;
    /** The thing that's picked, or -1; and the corner of an outline that is. */
    private int picked = -1;
    private int corner = -1;
    /** What there is to choose from just now, or null. */
    @Nullable
    private List<Choice> choices;
    private final Deque<KitDesign> undo = new ArrayDeque<>();
    private final KitCar car = new KitCar();
    private final Random random = new Random();
    private int ticks;

    // The mouse.
    private enum Drag {
        NONE, TOP, BOTTOM, OUT, LENGTH, CORNER, BAR, MOVE, SIZE, KIND, TURN
    }

    private Drag drag = Drag.NONE;
    private float dragX;
    private float dragY;
    /** Which side of the car whatever's being dragged is on. */
    private int side = 1;
    /** The corner on the other side that goes along with {@link #corner}, or -1. */
    private int twin = -1;
    /** What it was when the button went down, for having it back. */
    @Nullable
    private KitDesign before;
    @Nullable
    private KitThing.Kind carried;
    private double pointerX;
    private double pointerY;
    /** How it's seen from the side: how big, and where on the screen the back of the trunk is, on top of it. */
    private float[] aside = {10.0F, 0.0F, 0.0F};

    // The making.
    private Tracing tracing;
    private Rivets rivets;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private final ByteArrayOutputStream gun = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private boolean holding;
    /** When the gun was pressed, or 0; and when the last rivet was in. */
    private long pressed;
    private int over = -1;
    private int finished;

    // What's being said, and till when.
    @Nullable
    private Component saying;
    private boolean sayingWell;
    private long sayingTill;

    private final List<Button> tabs = new ArrayList<>();
    private Button undoing;
    private Button one;
    private Button sign;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private EditBox name;

    public KitScreen(KitMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        titleLabelX = BOARD_X;
        CustomPart held = CustomPartItem.of(inventory.getSelected());
        design = held != null && held.design() instanceof KitDesign made ? made : last(lastWhat);
        shown = design;
        seen = menu.times();
    }

    /** What was on the board last of {@code what}. */
    static KitDesign last(What what) {
        return LAST.getOrDefault(what, KitDesign.plain(what));
    }

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.kit." + key, with);
    }

    // ---- buttons ----

    @Override
    protected void init() {
        super.init();
        tabs.clear();
        for (int i = 0; i < 6; i++) {
            int which = i;
            tabs.add(addRenderableWidget(Button.builder(Component.empty(), pressed -> show(Tab.of(design.what).get(which))).bounds(0, topPos + 4, 40, 14).build()));
        }
        undoing = addRenderableWidget(Button.builder(say("undo"), button -> undo()).bounds(leftPos + WIDTH - BOARD_X - 38, topPos + 4, 38, 14).build());
        int y = topPos + BUTTONS_Y;
        one = addRenderableWidget(Button.builder(say("one"), button -> start()).bounds(leftPos + BOARD_X, y, 104, 18).build());
        sign = addRenderableWidget(Button.builder(Component.empty(), button -> {
            signed = !signed;
            refresh();
        }).bounds(leftPos + BOARD_X + 107, y, 90, 18).build());
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        copy = addRenderableWidget(Button.builder(say("copy"), button -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            tell(say("copied"), true);
        }).bounds(leftPos + WIDTH - BOARD_X - 171, y, 84, 18).build());
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = addRenderableWidget(Button.builder(say("paste"), button -> paste(minecraft.keyboardHandler.getClipboard())).bounds(leftPos + WIDTH - BOARD_X - 84, y, 84, 18).build());
        paste.setTooltip(Tooltip.create(say("paste.hint")));
        again = addRenderableWidget(Button.builder(say("again"), button -> start()).bounds(leftPos + BOARD_X, y, 124, 18).build());
        back = addRenderableWidget(Button.builder(say("back"), button -> phase(Phase.DRAWING)).bounds(leftPos + WIDTH - BOARD_X - 124, y, 124, 18).build());
        leave = addRenderableWidget(Button.builder(say("leave"), button -> {
            PacketDistributor.sendToServer(KitMakingPayload.of(KitMakingPayload.STOP));
            phase(Phase.DRAWING);
        }).bounds(leftPos + WIDTH - BOARD_X - 94, y, 94, 18).build());
        name = addRenderableWidget(new EditBox(font, leftPos + BOARD_X + 2 * COLUMN + LABEL, topPos + PANEL_Y, COLUMN_WIDTH - LABEL, ROW, say("name")));
        name.setMaxLength(KitDesign.LONGEST_NAME);
        name.setResponder(text -> {
            if (name.isFocused() && !DashDesign.tidy(text).equals(design.name)) {
                change(design.draft().named(text).done());
            }
        });
        car.look(minecraft);
        refresh();
    }

    /** Opens tab {@code tab}. */
    public void show(Tab tab) {
        this.tab = tab;
        choices = null;
        picked = -1;
        corner = -1;
        car.face(design.what);
        refresh();
    }

    private void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        pressed = 0L;
        refresh();
    }

    private void refresh() {
        if (name == null) {
            return;
        }
        boolean drawing = phase == Phase.DRAWING;
        List<Tab> all = Tab.of(design.what);
        if (!all.contains(tab)) {
            tab = Tab.SHAPE;
        }
        int spare = (WIDTH - BOARD_X - 41 - TABS_X - all.stream().mapToInt(each -> font.width(say("tab." + each.key()))).sum()) / all.size();
        int x = leftPos + TABS_X;
        for (int i = 0; i < tabs.size(); i++) {
            Button button = tabs.get(i);
            button.visible = drawing && i < all.size();
            if (i < all.size()) {
                button.active = all.get(i) != tab;
                int wide = font.width(say("tab." + all.get(i).key())) + spare;
                button.setX(x);
                button.setWidth(wide - 1);
                x += wide;
                button.setMessage(say("tab." + all.get(i).key()));
                button.setTooltip(Tooltip.create(say("tab." + all.get(i).key() + ".hint")));
            }
        }
        undoing.visible = drawing;
        undoing.active = !undo.isEmpty();
        one.visible = sign.visible = copy.visible = paste.visible = drawing;
        one.active = menu.canMake(design);
        sign.setMessage(say(signed ? "signed" : "unsigned"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.CUTTING && !tracing.isUsed();
        name.setHint(fit(design.displayName(), COLUMN_WIDTH - LABEL - 10).copy().withStyle(ChatFormatting.DARK_GRAY));
        name.visible = drawing && tab == Tab.LOOK && choices == null;
        if (!name.visible) {
            name.setFocused(false);
        }
        if (!name.isFocused() && !name.getValue().equals(design.name)) {
            name.setValue(design.name);
        }
    }

    private void click() {
        sound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F);
    }

    private void sound(SoundEvent sound, float pitch, float volume) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    private void tell(Component text, boolean good) {
        saying = text;
        sayingWell = good;
        sayingTill = net.minecraft.Util.getMillis() + 4500L;
    }

    // ---- the design ----

    /** Takes up {@code to} in place of what there is, which can be had back. */
    private void change(KitDesign to) {
        if (!to.code().equals(design.code())) {
            remember(design);
            set(to);
        }
        refresh();
    }

    private void set(KitDesign to) {
        slide(to);
        shown = to;
        if (picked >= design.things.size()) {
            picked = -1;
        }
        corner = Math.min(corner, design.own.points() - 1);
    }

    /** Has {@code to} instead, for as long as the button's down: there's one to have back at the end of it. */
    private void slide(KitDesign to) {
        design = to;
        LAST.put(to.what, to);
        lastWhat = to.what;
    }

    private void remember(KitDesign what) {
        undo.push(what);
        while (undo.size() > UNDO) {
            undo.removeLast();
        }
    }

    private void undo() {
        if (!undo.isEmpty()) {
            set(undo.pop());
            picked = -1;
            corner = -1;
            car.face(design.what);
            refresh();
        }
    }

    private void edit(Consumer<KitDesign.Draft> how) {
        KitDesign.Draft draft = design.draft();
        how.accept(draft);
        change(draft.done());
    }

    private void paste(@Nullable String text) {
        KitDesign pasted = KitDesign.shared(text == null ? "" : text);
        if (pasted == null) {
            tell(say("no_code"), false);
        } else {
            take(pasted);
            tell(say("pasted"), true);
        }
    }

    /** Puts {@code design} on the board. */
    public void take(KitDesign design) {
        picked = -1;
        corner = -1;
        choices = null;
        change(design);
        car.face(design.what);
    }

    public KitDesign design() {
        return design;
    }

    /** The thing that's picked, or null. */
    @Nullable
    private KitThing thing() {
        return tab == Tab.PARTS && picked >= 0 && picked < design.things.size() ? design.things.get(picked) : null;
    }

    /** Picks thing {@code index}, or none. */
    public void pick(int index) {
        picked = index;
        corner = -1;
        choices = null;
        refresh();
    }

    /** Puts {@code with} in place of the thing that's picked. */
    private void swap(KitThing with) {
        edit(draft -> draft.things.set(picked, with));
    }

    /** Where in the list something new goes: holes and panels go under all that isn't one. */
    private static int place(List<KitThing> things, KitThing thing) {
        if (!thing.kind().isUnder()) {
            return things.size();
        }
        int at = 0;
        while (at < things.size() && things.get(at).kind().isUnder()) {
            at++;
        }
        return at;
    }

    private int count(KitThing.Kind kind) {
        return (int) design.things.stream().filter(each -> each.kind() == kind).count();
    }

    private boolean isRoomFor(KitThing.Kind kind) {
        return count(kind) < kind.most && design.things.size() < KitDesign.MOST;
    }

    /** Puts {@code thing} on, and picks it. */
    private void add(KitThing thing) {
        if (!isRoomFor(thing.kind())) {
            tell(say("enough", thing.kind().most, thing.kind().displayName()), false);
            return;
        }
        int at = place(design.things, thing);
        edit(draft -> draft.things.add(at, thing));
        pick(at);
        sound(ModSounds.LAMP_CLICK.get(), 1.1F, 0.5F);
    }

    /** A new one, where there's something for it to be on. */
    private KitThing fresh(KitThing.Kind kind, float x, float y) {
        KitThing thing = KitThing.of(kind, Math.round(x), Math.round(y));
        if (design.what.isBumper() && !kind.isLevel() && kind != KitThing.Kind.HOOP) {
            float top = design.topAt(thing.x());
            float bottom = design.bottomAt(thing.x());
            float half = Math.min(thing.h(), bottom - top) / 2.0F;
            thing = thing.at(thing.x(), Math.round(Math.clamp(y, top + half, bottom - half)));
        }
        return thing;
    }

    /** What it's painted, on the board. */
    private int paint() {
        return KitView.part(design).factoryColor();
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        tracing = KitWork.cutting(design);
        rivets = new Rivets(design);
        trace.reset();
        gun.reset();
        told = false;
        over = -1;
        seen = menu.times();
        PacketDistributor.sendToServer(KitMakingPayload.start(design, signed));
        phase(Phase.CUTTING);
        Vec3 at = Vec3.atCenterOf(menu.pos());
        minecraft.getSoundManager().play(new BenchSound(ModSounds.KIT_CUT.get(), at, () -> !isAt(Phase.CUTTING) ? -1.0 : holding ? 0.7 : 0.0, () -> 0.97 + 0.05 * Math.sin(ticks * 0.3)));
    }

    private boolean isAt(Phase phase) {
        return this.phase == phase && minecraft != null && minecraft.screen == this;
    }

    /** Where it's worked on: the middle, and how big the longer side is. */
    private float[] bench() {
        return new float[] {leftPos + WIDTH / 2.0F, topPos + 16 + (BUTTONS_Y - 34) / 2.0F, 352.0F};
    }

    /** Puts the hand somewhere, for pictures of it being done: as if the mouse were there, held down. */
    public void hand(float x, float y, boolean holding) {
        float[] bench = bench();
        point(bench[0] + x * bench[2], bench[1] + y * bench[2]);
        if (phase == Phase.RIVETING) {
            if (holding && pressed == 0L) {
                press();
            } else if (!holding) {
                release();
            }
        } else {
            this.holding = holding;
        }
    }

    /** Puts the mouse somewhere, for the same. */
    public void point(double x, double y) {
        pointerX = x;
        pointerY = y;
    }

    public Tracing tracing() {
        return tracing;
    }

    public Rivets rivets() {
        return rivets;
    }

    private void cut() {
        float[] bench = bench();
        int input = holding ? Tracing.pack((float) (pointerX - bench[0]) / bench[2], (float) (pointerY - bench[1]) / bench[2]) : Tracing.NOTHING;
        tracing.step(input);
        trace.write(input >> 8);
        trace.write(input);
        if (tracing.isUsed() && !told) {
            told = true;
            PacketDistributor.sendToServer(KitMakingPayload.of(KitMakingPayload.USED));
            refresh();
        }
        if (tracing.isOver()) {
            sound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 0.7F, 0.6F);
            phase(Phase.RIVETING);
        }
    }

    /** Where rivet {@code i} goes on the screen. */
    private float[] rivetAt(int i) {
        float[] bench = bench();
        float[] spot = rivets.spot(i);
        return new float[] {bench[0] + spot[0] * bench[2], bench[1] + spot[1] * bench[2]};
    }

    private boolean isOnRivet() {
        if (rivets.isOver()) {
            return false;
        }
        float[] at = rivetAt(rivets.done());
        return Math.hypot(at[0] - pointerX, at[1] - pointerY) < 17.0;
    }

    /** Pulls the trigger, if the gun's on the rivet that's next. */
    private void press() {
        if (pressed == 0L && isOnRivet()) {
            pressed = net.minecraft.Util.getMillis();
            holding = true;
            long mine = pressed;
            minecraft.getSoundManager().play(new BenchSound(ModSounds.KIT_GUN.get(), Vec3.atCenterOf(menu.pos()), () -> !isAt(Phase.RIVETING) || pressed != mine ? -1.0 : 0.8,
                    () -> 0.85 + 0.35 * Math.min(1.6, held() / (double) rivets.time(Math.min(rivets.done(), rivets.count() - 1)))));
        }
    }

    private long held() {
        return pressed == 0L ? 0L : net.minecraft.Util.getMillis() - pressed;
    }

    private void release() {
        holding = false;
        long millis = held();
        pressed = 0L;
        if (millis < 60L || rivets == null || rivets.isOver()) {
            return; // (that was only a click)
        }
        byte sent = Rivets.pack(millis);
        gun.write(sent);
        float mark = rivets.put(sent);
        sound(ModSounds.KIT_RIVET.get(), mark > 0.75F ? 1.12F : mark > 0.35F ? 1.0F : 0.86F, 0.8F);
        if (rivets.isOver()) {
            over = ticks;
        }
    }

    private void finish() {
        verdict = rivets.verdict() != null && rivets.score() < tracing.score() ? rivets.verdict() : tracing.verdict();
        PacketDistributor.sendToServer(new KitMakingPayload(KitMakingPayload.DONE, "", signed, trace.toByteArray(), gun.toByteArray()));
        waiting = net.minecraft.Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ticks++;
        shown = design;
        switch (phase) {
            case DRAWING -> refresh();
            case CUTTING -> cut();
            case RIVETING -> {
                if (held() > 2500L) {
                    release();
                }
                if (over >= 0 && ticks - over > 14) {
                    finish();
                }
            }
            case WAITING -> {
                if (menu.times() != seen) {
                    seen = menu.times();
                    finished = ticks;
                    phase(Phase.DONE);
                    sound(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F);
                } else if (net.minecraft.Util.getMillis() - waiting > 4000L) {
                    phase(Phase.DRAWING);
                }
            }
            default -> {
            }
        }
    }

    /** What's been started on is finished, as it is. */
    @Override
    public void onClose() {
        if (phase == Phase.RIVETING || phase == Phase.CUTTING && tracing.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        phase = phase == Phase.CUTTING || phase == Phase.RIVETING ? Phase.DRAWING : phase; // (so its noise stops)
    }

    // ---- what there is to pick under the board ----

    private static <T extends Enum<T>> T next(T[] all, @Nullable T now, int by) {
        return now == null ? all[by > 0 ? 0 : all.length - 1] : all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    private Row row(int slot, String key, Component value, IntConsumer step, @Nullable Runnable all) {
        return new Row(slot, say("row." + key), say("row." + key + ".hint"), value, step, -1, all);
    }

    /** Shows all of {@code all} to pick from: {@code color} is what each looks like, or -1. */
    private <T> void choose(List<T> all, Function<T, Component> says, Function<T, Integer> chip, boolean colors, @Nullable T now, Consumer<T> with) {
        choices = new ArrayList<>();
        for (T each : all) {
            int color = chip.apply(each);
            choices.add(new Choice(says.apply(each), colors ? color : -1, colors ? -1 : color, each.equals(now), () -> {
                choices = null;
                with.accept(each);
            }));
        }
        refresh();
    }

    private <T> void choose(List<T> all, Function<T, Component> says, @Nullable T now, Consumer<T> with) {
        choose(all, says, each -> -1, false, now, with);
    }

    private int chip(Dial dial, int which) {
        return dial.look == Dial.Look.COLOR ? DashColor.values()[which].rgb : dial.look == Dial.Look.SKIN ? Skin.values()[which].chip(paint(), design.accent()) & 0xFFFFFF : -1;
    }

    /** A line for {@code dial}: how many steps, or which of a few. */
    private Row dial(int slot, Dial dial) {
        int now = design.get(dial);
        boolean round = dial.look == Dial.Look.COLOR || dial.look == Dial.Look.SKIN || dial.look == Dial.Look.WORD;
        List<Integer> all = java.util.stream.IntStream.range(0, dial.count).boxed().toList();
        return new Row(slot, dial.displayName(), dial.hint(), dial.name(now), by -> edit(d -> d.set(dial, round ? Math.floorMod(now + by, dial.count) : Math.clamp(now + by, 0, dial.count - 1))), chip(dial, now),
                !round || dial.count < 3 ? null : () -> choose(all, dial::name, each -> chip(dial, each), dial.look == Dial.Look.COLOR, now, to -> edit(d -> d.set(dial, to))));
    }

    private Row skin(int slot, Skin now, Consumer<Skin> with) {
        Function<Skin, Integer> chip = each -> each.chip(paint(), design.accent()) & 0xFFFFFF;
        return new Row(slot, say("row.skin"), say("row.skin.hint"), now.displayName(), by -> with.accept(next(Skin.values(), now, by)), chip.apply(now),
                () -> choose(List.of(Skin.values()), Skin::displayName, chip, false, now, with));
    }

    private Row yes(int slot, String key, boolean now, Consumer<Boolean> with) {
        return row(slot, key, say(now ? "yes" : "no"), by -> with.accept(!now), null);
    }

    /** The outline that can be changed just now: one to start from, and how round its corners are. */
    private void outline(List<Row> out, int slot, int round) {
        Outline.Preset now = Outline.Preset.of(design.own);
        out.add(row(slot, "outline", now == null ? say("own") : now.displayName(), by -> edit(d -> d.own = next(Outline.Preset.values(), now, by).outline.withRound(design.own.round)),
                () -> choose(List.of(Outline.Preset.values()), Outline.Preset::displayName, now, each -> edit(d -> d.own = each.outline))));
        out.add(round(round));
    }

    private Row round(int slot) {
        return row(slot, "round", Component.literal(Integer.toString(design.own.round)), by -> edit(d -> d.own = d.own.withRound(Math.clamp(d.own.round + by, 0, Outline.ROUNDEST))), null);
    }

    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        if (phase != Phase.DRAWING || choices != null) {
            return out;
        }
        What what = design.what;
        switch (tab) {
            case SHAPE -> {
                out.add(row(0, "what", what.displayName(), by -> take(last(next(What.values(), what, by))), () -> choose(List.of(What.values()), What::displayName, what, each -> take(last(each)))));
                KitPreset preset = KitPreset.of(design);
                List<KitPreset> ready = KitPreset.of(what);
                out.add(row(1, "preset", preset == null ? say("own") : preset.displayName(),
                        by -> take(ready.get(preset == null ? by > 0 ? 0 : ready.size() - 1 : Math.floorMod(ready.indexOf(preset) + by, ready.size())).design),
                        () -> choose(ready, KitPreset::displayName, preset, each -> take(each.design))));
                switch (what) {
                    case GRILLE -> {
                        outline(out, 2, 3);
                        dials(out, 4, Dial.COUNT, Dial.RIM, Dial.NOSE, Dial.BOW, Dial.LEAN);
                    }
                    case SPOILER -> dials(out, 2, Dial.MOUNT, Dial.EDGE, Dial.WIDTH, Dial.ANGLE, Dial.CAMBER, Dial.PLANES, Dial.GAP);
                    default -> dials(out, 2, Dial.MAKE, Dial.EDGE, Dial.SECTION, Dial.SWELL, Dial.GAUGE);
                }
            }
            case BARS -> {
                dials(out, 0, Dial.FILL, Dial.PITCH, Dial.THICK, Dial.DEEP, Dial.PROUD, Dial.BEHIND);
                out.add(row(6, "bar_wide", Component.literal(Integer.toString(barWide)), by -> barWide = Math.clamp(barWide + by, 1, 8), null));
                out.add(yes(7, "bar_both", barBoth, to -> barBoth = to));
            }
            case ABOVE -> {
                out.add(dial(1, Dial.EDGE));
                if (what == What.SPOILER) {
                    out.add(dial(2, Dial.GAUGE));
                    out.add(dial(4, Dial.GURNEY));
                    if (design.mount() == Dial.Mount.POSTS || design.mount() == Dial.Mount.SWAN) {
                        out.add(dial(7, Dial.LEG_PAIRS));
                        out.add(dial(8, Dial.SPREAD));
                    }
                } else {
                    dials(out, 4, Dial.SECTION, Dial.SWELL);
                }
            }
            case ENDS -> {
                out.add(dial(0, Dial.PLATES));
                outline(out, 1, 2);
                out.add(dial(3, Dial.ENDS));
                out.add(dial(4, Dial.ANGLE));
            }
            case PARTS -> {
                if (thing() != null) {
                    thingRows(out, thing());
                }
            }
            case LOOK -> {
                int slot = 0;
                for (Dial dial : Dial.values()) {
                    if (dial.isFor(what) && (dial.look == Dial.Look.SKIN || dial.look == Dial.Look.COLOR)) {
                        out.add(dial(slot++, dial));
                    }
                }
            }
            case CAR -> {
                out.add(row(0, "car", car.name(), by -> car.step(design.what, by), null));
                out.add(new Row(1, say("row.paint"), say("row.paint.hint"), car.paintName(), car::paint, car.chip(), null));
                out.add(yes(2, "wear", car.isWearing(), to -> car.wear(to)));
            }
        }
        return out;
    }

    private void dials(List<Row> out, int slot, Dial... dials) {
        for (Dial dial : dials) {
            out.add(dial(slot++, dial));
        }
    }

    /** What there is to say about something that's on it. */
    private void thingRows(List<Row> out, KitThing thing) {
        KitThing.Kind kind = thing.kind();
        int slot = 0;
        List<Integer> shapes = java.util.stream.IntStream.range(0, kind.shapes()).boxed().toList();
        if (kind.shapes() > 0) {
            String key = switch (kind) {
                case LAMP, BLOCK, STRIP -> "lens";
                case EMBLEM -> "emblem";
                case FINS -> "fins";
                case SPLITTER -> "far";
                default -> "thing_shape";
            };
            boolean lens = key.equals("lens");
            Function<Integer, Integer> chip = each -> lens ? KitThing.lens(each, design.accent()) & 0xFFFFFF : -1;
            Row row = row(slot++, key, thing.shapeName(), by -> swap(thing.shaped(Math.floorMod(thing.shape() + by, kind.shapes()), thing.style())),
                    () -> choose(shapes, each -> thing.shaped(each, thing.style()).shapeName(), chip, false, thing.shape(), to -> swap(thing.shaped(to, thing.style()))));
            out.add(new Row(row.slot, row.label, row.hint, row.value, row.step, chip.apply(thing.shape()), row.all));
        }
        if (kind.styles() > 0) {
            List<Integer> styles = java.util.stream.IntStream.range(0, kind.styles()).boxed().toList();
            out.add(row(slot++, kind == KitThing.Kind.HOLE ? "across" : "style", thing.styleName(), by -> swap(thing.shaped(thing.shape(), Math.floorMod(thing.style() + by, kind.styles()))),
                    () -> choose(styles, each -> thing.shaped(thing.shape(), each).styleName(), thing.style(), to -> swap(thing.shaped(thing.shape(), to)))));
        }
        if (kind.hasSkin()) {
            out.add(skin(slot++, thing.skin(), to -> swap(thing.in(to))));
        }
        if (!kind.isCentered()) {
            out.add(yes(slot++, "both", thing.both(), to -> swap(thing.twice(to))));
        }
        if (kind.isUnder() && thing.shape() == KitThing.OWN) {
            out.add(round(slot++));
        } else if (kind.isUnder() || kind == KitThing.Kind.CANARD || kind == KitThing.Kind.BLOCK) {
            out.add(row(slot++, "slant", Component.literal(Integer.toString(thing.slant())), by -> swap(thing.slanted(thing.slant() + by)), null));
        }
        if (kind == KitThing.Kind.HOLE && thing.fill() != Fill.NONE) {
            out.add(dial(slot++, Dial.PITCH));
            out.add(dial(slot++, Dial.THICK));
            return;
        }
        if (kind.leastW < kind.mostW) {
            out.add(row(slot++, kind == KitThing.Kind.STRAKE ? "long" : "wide", Component.literal(Integer.toString(thing.w())), by -> swap(thing.sized(thing.w() + by, thing.h())), null));
        }
        if (!kind.isRound() && kind.leastH < kind.mostH) {
            out.add(row(slot, "tall", Component.literal(Integer.toString(thing.h())), by -> swap(thing.sized(thing.w(), thing.h() + by)), null));
        }
    }

    /** Cells of {@code count} things, all the way across: small ones for colors, or wide enough for a word. */
    private static int[] cell(int i, int count, boolean small) {
        int across = small ? 16 : count <= LINES * 4 ? 4 : count <= LINES * 5 ? 5 : 6;
        int wide = BOARD_WIDTH / across;
        int high = small ? 18 : ROW;
        return new int[] {BOARD_X + i % across * wide, PANEL_Y + i / across * high, wide - 1, high - 1};
    }

    private Cell action(int slot, int half, String key, boolean active, Runnable does) {
        int x = BOARD_X + slot / LINES * COLUMN + half * (COLUMN_WIDTH / 2 + 1);
        return new Cell(x, PANEL_Y + slot % LINES * ROW, COLUMN_WIDTH / 2 - 1, ROW - 1, say("do." + key), -1, -1, say("do." + key + ".hint"), false, active, null, does);
    }

    private List<Cell> cells() {
        List<Cell> out = new ArrayList<>();
        if (phase != Phase.DRAWING) {
            return out;
        }
        if (choices != null) {
            boolean small = choices.getFirst().color >= 0;
            for (int i = 0; i < choices.size(); i++) {
                Choice choice = choices.get(i);
                int[] at = cell(i, choices.size(), small);
                out.add(new Cell(at[0], at[1], at[2], at[3], choice.text, choice.color, choice.chip, choice.text, choice.on, true, null, choice.does));
            }
            return out;
        }
        switch (tab) {
            case SHAPE -> {
                if (design.what.isBumper()) {
                    out.add(action(7, 0, "level", true, () -> edit(d -> {
                        Arrays.fill(d.top, d.top[0]);
                        Arrays.fill(d.bottom, d.bottom[0]);
                    })));
                    out.add(action(7, 1, "clear", !design.things.isEmpty(), () -> edit(d -> d.things.clear())));
                }
            }
            case BARS -> {
                out.add(action(8, 0, "last_bar", !design.bars.isEmpty(), () -> edit(d -> d.bars.removeLast())));
                out.add(action(8, 1, "no_bars", !design.bars.isEmpty(), () -> edit(d -> d.bars.clear())));
            }
            case ABOVE -> {
                Sweep[] all = Sweep.values();
                for (int i = 0; i < all.length; i++) {
                    Sweep sweep = all[i];
                    int wide = BOARD_WIDTH / all.length;
                    boolean on = Arrays.equals(design.draft().out, design.what == What.SPOILER ? sweep.back : sweep.out);
                    String key = "sweep." + sweep.name().toLowerCase(java.util.Locale.ROOT);
                    out.add(new Cell(BOARD_X + i * wide, PANEL_Y, wide - 1, ROW - 1, say(key), -1, -1, say(design.what == What.SPOILER ? "sweep.wing" : "sweep.bumper"), on, true, null, () -> edit(d -> {
                        d.out = (d.what == What.SPOILER ? sweep.back : sweep.out).clone();
                        if (d.what == What.SPOILER) {
                            d.bottom = sweep.length.clone();
                        }
                    })));
                }
            }
            case PARTS -> {
                if (thing() == null) {
                    List<KitThing.Kind> kinds = Arrays.stream(KitThing.Kind.values()).filter(kind -> kind.isFor(design.what)).toList();
                    for (int i = 0; i < kinds.size(); i++) {
                        KitThing.Kind kind = kinds.get(i);
                        int[] at = cell(i, kinds.size(), false);
                        out.add(new Cell(at[0], at[1], at[2], at[3], kind.displayName(), -1, -1, kind.hint(), false, isRoomFor(kind), kind, () -> add(fresh(kind, 0.0F, 32.0F))));
                    }
                } else {
                    KitThing thing = thing();
                    out.add(action(7, 0, "double", isRoomFor(thing.kind()) && !thing.kind().isCentered(),
                            () -> add(thing.at(thing.x() + (thing.x() + thing.w() * 3 / 2 + 2 <= HALF ? thing.w() + 2 : -thing.w() - 2), thing.y()))));
                    out.add(action(7, 1, "delete", true, this::delete));
                    out.add(action(8, 0, "middle", !thing.kind().isCentered(), () -> swap(thing.twice(false).at(0, thing.y()))));
                    out.add(action(8, 1, "front", design.things.size() > 1, this::front));
                }
            }
            case LOOK -> {
                out.add(action(7, 0, "surprise", true, () -> {
                    Skin[] scheme = SCHEMES[random.nextInt(SCHEMES.length)];
                    int accent = random.nextInt(DashColor.values().length);
                    edit(d -> {
                        int i = 0;
                        for (Dial dial : Dial.values()) {
                            if (dial.isFor(d.what) && dial.look == Dial.Look.SKIN) {
                                d.set(dial, scheme[i++ % scheme.length]);
                            }
                        }
                        d.set(Dial.ACCENT, accent);
                    });
                }));
                out.add(action(7, 1, "all_same", true, () -> edit(d -> {
                    Skin skin = null;
                    for (Dial dial : Dial.values()) {
                        if (dial.isFor(d.what) && dial.look == Dial.Look.SKIN) {
                            skin = skin == null ? Skin.values()[d.get(dial)] : skin;
                            d.set(dial, skin);
                        }
                    }
                })));
            }
            default -> {
            }
        }
        return out;
    }

    private void delete() {
        if (thing() != null) {
            int gone = picked;
            picked = -1;
            corner = -1;
            edit(draft -> draft.things.remove(gone));
            sound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.2F, 0.5F);
        }
    }

    /** In front of all the others of its sort; or if it is, behind them. */
    private void front() {
        KitThing thing = thing();
        int under = (int) design.things.stream().filter(each -> each.kind().isUnder()).count();
        int first = thing.kind().isUnder() ? 0 : under;
        int end = (thing.kind().isUnder() ? under : design.things.size()) - 1;
        int to = picked == end ? first : end;
        int from = picked;
        edit(draft -> draft.things.add(to, draft.things.remove(from)));
        pick(to);
    }

    // ---- where things are ----

    private float boardX(double mouseX) {
        return (float) (mouseX - leftPos - MIDDLE) / POINT;
    }

    private float boardY(double mouseY) {
        return (float) (mouseY - topPos - TOP) / POINT;
    }

    private float screenX(float x) {
        return leftPos + MIDDLE + x * POINT;
    }

    private float screenY(float y) {
        return topPos + TOP + y * POINT;
    }

    private boolean overBoard(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && mouseX >= leftPos + BOARD_X && mouseX < leftPos + BOARD_X + BOARD_WIDTH && mouseY >= topPos + BOARD_Y && mouseY < topPos + BOARD_Y + BOARD_HEIGHT;
    }

    /** From above: how many of the screen's pixels there are to one of the model's, and how far down the board the edge of the car is. */
    private float aboveScale() {
        return design.what == What.SPOILER ? 9.6F : POINT / KitShapes.point(design.what);
    }

    private float aboveLine() {
        return topPos + BOARD_Y + (design.what == What.SPOILER ? 90.0F : 30.0F);
    }

    /** Where {@code x} on the board is across the screen, seen from above. */
    private float aboveX(float x) {
        return leftPos + BOARD_X + BOARD_WIDTH / 2.0F + x * KitShapes.point(design.what) * aboveScale();
    }

    /** How far down the screen one edge of it is there: the outside of a bumper, or the back of a spoiler ({@code front} for its front edge). */
    private float aboveY(float x, boolean front) {
        float z = design.what != What.SPOILER ? KitShapes.stands(x, design.outAt(x)) : KitShapes.sweep(design, x) - (front ? KitShapes.chord(design, x) : 0.0F);
        return aboveLine() + z * aboveScale();
    }

    /** Has another look at how much room there is for it from the side. */
    private void step(PartMesh mesh) {
        float scale = Math.min(13.0F, Math.min((BOARD_HEIGHT - 26.0F) / (mesh.max[1] - mesh.min[1]), 300.0F / (mesh.max[2] - mesh.min[2])));
        aside = new float[] {scale, leftPos + BOARD_X + BOARD_WIDTH / 2.0F - (mesh.min[2] + mesh.max[2]) / 2.0F * scale, topPos + BOARD_Y + BOARD_HEIGHT / 2.0F + (mesh.min[1] + mesh.max[1]) / 2.0F * scale};
    }

    /** Where on the screen the outline that can be changed just now is: its left, its top, how wide, how tall, and how far it leans; or null if there's none. */
    @Nullable
    private float[] outlineRoom() {
        if (tab == Tab.SHAPE && design.what == What.GRILLE) {
            float[] at = KitShapes.opening(design);
            return new float[] {screenX(at[0]), screenY(0.0F), at[1] * POINT, KitDesign.TALL * POINT, 0.0F};
        }
        if (tab == Tab.ENDS && design.hasPlates()) {
            float[] box = KitShapes.plates(design);
            return new float[] {aside[1] + box[0] * aside[0], aside[2] - box[1] * aside[0], (box[2] - box[0]) * aside[0], (box[1] - box[3]) * aside[0], 0.0F};
        }
        KitThing thing = thing();
        if (thing != null && thing.kind().isUnder() && thing.shape() == KitThing.OWN) {
            return new float[] {screenX(thing.x() - thing.w() / 2.0F), screenY(thing.y() - thing.h() / 2.0F), thing.w() * POINT, thing.h() * POINT, thing.slant() / 8.0F};
        }
        return null;
    }

    private static float[] onScreen(float[] room, float u, float v) {
        return new float[] {room[0] + u * room[2] - (v - 0.5F) * room[3] * room[4], room[1] + v * room[3]};
    }

    private static float[] onSheet(float[] room, float x, float y) {
        float v = (y - room[1]) / room[3];
        return new float[] {(x - room[0] + (v - 0.5F) * room[3] * room[4]) / room[2], v};
    }

    private static float[] cornerAt(float[] room, Outline outline, int i) {
        return onScreen(room, outline.x(i) / (Outline.SIDE - 1.0F), outline.y(i) / (Outline.SIDE - 1.0F));
    }

    /** Which corner of the outline is nearest, if one's near, or -1. */
    private int cornerBy(float[] room, float x, float y) {
        int best = -1;
        double least = 6.5;
        for (int i = 0; i < design.own.points(); i++) {
            float[] at = cornerAt(room, design.own, i);
            double away = Math.hypot(at[0] - x, at[1] - y);
            if (away < least) {
                least = away;
                best = i;
            }
        }
        return best;
    }

    /** Which side of the outline is nearest, if one's near: the one after that corner; or -1. */
    private static int sideBy(float[] room, Outline outline, float x, float y, double least) {
        int best = -1;
        for (int i = 0; i < outline.points(); i++) {
            float[] a = cornerAt(room, outline, i);
            float[] b = cornerAt(room, outline, (i + 1) % outline.points());
            double bx = b[0] - a[0];
            double by = b[1] - a[1];
            double t = Math.clamp(((x - a[0]) * bx + (y - a[1]) * by) / Math.max(1.0E-6, bx * bx + by * by), 0.0, 1.0);
            double away = Math.hypot(x - a[0] - t * bx, y - a[1] - t * by);
            if (away < least) {
                least = away;
                best = i;
            }
        }
        return best;
    }

    /** Whether what's done to one side of the outline ought to be done to the other: it's in the middle of the car, and the same both ways so far. */
    private int twinOf(int which) {
        KitThing thing = thing();
        boolean middle = design.what == What.GRILLE ? design.get(Dial.COUNT) == 0 : tab == Tab.PARTS && thing != null && thing.x() == 0 && thing.slant() == 0;
        if (!middle || hasShiftDown()) {
            return -1;
        }
        Outline outline = design.own;
        for (int i = 0; i < outline.points(); i++) {
            if (i != which && Math.abs(Outline.SIDE - 1 - outline.x(i) - outline.x(which)) <= 2 && Math.abs(outline.y(i) - outline.y(which)) <= 2) {
                return i;
            }
        }
        return -1;
    }

    private boolean isEven() {
        for (int i = 0; i < design.own.points(); i++) {
            if (twinOf(i) < 0 && Math.abs(design.own.x(i) * 2 - Outline.SIDE + 1) > 3) {
                return false;
            }
        }
        return true;
    }

    /** The mouse goes down by the outline: hold of a corner, or another put in, or one taken out. False if it isn't near it. */
    private boolean pressOutline(float[] room, float x, float y, int button) {
        corner = cornerBy(room, x, y);
        if (button == 1) {
            if (corner >= 0) {
                removeCorner();
                return true;
            }
            return false;
        }
        if (corner >= 0) {
            twin = twinOf(corner);
            drag = Drag.CORNER;
            return true;
        }
        int line = sideBy(room, design.own, x, y, 5.0);
        if (line < 0) {
            return false;
        }
        boolean even = isEven();
        if (design.own.points() + (even ? 2 : 1) > Outline.MOST) {
            tell(say("most_corners", Outline.MOST), false);
            return true;
        }
        float[] at = onSheet(room, x, y);
        int px = Math.round(at[0] * (Outline.SIDE - 1));
        int py = Math.round(at[1] * (Outline.SIDE - 1));
        Outline with = design.own.with(line, px, py);
        corner = line + 1;
        twin = -1;
        if (even && Math.abs(px * 2 - Outline.SIDE + 1) > 6) {
            float[] other = onScreen(room, (Outline.SIDE - 1.0F - px) / (Outline.SIDE - 1.0F), py / (Outline.SIDE - 1.0F));
            int across = sideBy(room, with, other[0], other[1], 9.0);
            if (across >= 0) {
                with = with.with(across, Outline.SIDE - 1 - px, py);
                twin = across + 1;
                corner += twin <= corner ? 1 : 0;
            }
        }
        if (with.isValid()) {
            KitDesign.Draft draft = design.draft();
            draft.own = with;
            slide(draft.done());
        } else {
            corner = -1;
        }
        drag = Drag.CORNER;
        return true;
    }

    private void dragCorner(float x, float y) {
        float[] room = outlineRoom();
        if (room == null || corner < 0 || corner >= design.own.points()) {
            return;
        }
        float[] at = onSheet(room, x, y);
        int px = Math.clamp(Math.round(at[0] * (Outline.SIDE - 1)), 0, Outline.SIDE - 1);
        int py = Math.clamp(Math.round(at[1] * (Outline.SIDE - 1)), 0, Outline.SIDE - 1);
        Outline to = design.own.moved(corner, px, py);
        if (twin >= 0 && twin < to.points()) {
            to = to.moved(twin, Outline.SIDE - 1 - px, py);
        }
        if (to.isValid()) {
            KitDesign.Draft draft = design.draft();
            draft.own = to;
            slide(draft.done());
        }
    }

    private void removeCorner() {
        int other = twinOf(corner);
        int gone = corner;
        edit(d -> {
            d.own = d.own.without(Math.max(gone, other));
            if (other >= 0) {
                d.own = d.own.without(Math.min(gone, other));
            }
        });
        corner = -1;
    }

    /**
     * Where something's to be seen on the board: its middle, how wide and how tall. What only goes at one height isn't where it's been put but where it goes.
     */
    private float[] rect(KitThing thing, int q) {
        float x = q * thing.x();
        float bottom = design.bottomAt(0.0F);
        return switch (thing.kind()) {
            case SPLITTER -> new float[] {0.0F, bottom + 2.0F, thing.w() * 2.0F, 5.0F};
            case FINS -> new float[] {0.0F, bottom + thing.h() * 0.31F, thing.w(), thing.h() * 0.62F + 2.0F};
            case BALL -> new float[] {0.0F, bottom - 5.0F, 12.0F, 17.0F};
            case HOOP -> {
                float foot = Math.clamp(thing.y(), design.topAt(thing.w() / 2.0F), design.bottomAt(thing.w() / 2.0F));
                yield new float[] {0.0F, foot - thing.h() / 2.0F, thing.w() + 4.0F, thing.h() + 4.0F};
            }
            case PLATE -> new float[] {0.0F, thing.y(), 54.0F, 30.0F};
            case STRAKE -> new float[] {x, design.topAt(x) - thing.h() * 0.37F, 5.0F, thing.h() * 0.74F + 2.0F};
            case EMBLEM, STRIP -> design.what == What.SPOILER && design.mount() != Dial.Mount.DECK ? new float[] {x, design.topAt(x), thing.w(), thing.kind() == KitThing.Kind.STRIP ? 5.0F : 8.0F}
                    : new float[] {x, thing.y(), thing.w(), thing.h()};
            default -> new float[] {x, thing.y(), thing.w(), thing.h()};
        };
    }

    /** The thing on top at that place on the board, or -1, and which side of the car's it is in {@link #side}: something thin's picked up from a bit beside it, too. */
    private int thingAt(float x, float y) {
        for (float spare = 0.0F; spare < 2.5F; spare += 1.2F) {
            for (int i = design.things.size() - 1; i >= 0; i--) {
                KitThing thing = design.things.get(i);
                for (int q = 1; q >= (thing.both() ? -1 : 1); q -= 2) {
                    float[] at = rect(thing, q);
                    if (Math.abs(x - at[0]) <= at[2] / 2.0F + spare && Math.abs(y - at[1]) <= at[3] / 2.0F + spare) {
                        side = q;
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    /** Where the handle is that makes it bigger, on the board; or null if it's always as big. */
    @Nullable
    private float[] handle(KitThing thing) {
        KitThing.Kind kind = thing.kind();
        if (kind.leastW == kind.mostW && kind.leastH == kind.mostH) {
            return null;
        }
        float[] at = rect(thing, side);
        return new float[] {at[0] + at[2] / 2.0F + 1.5F, at[1] + (kind == KitThing.Kind.HOOP || kind == KitThing.Kind.STRAKE ? -1.0F : 1.0F) * (at[3] / 2.0F + 1.5F)};
    }

    private boolean onHandle(@Nullable KitThing thing, float x, float y) {
        float[] at = thing == null ? null : handle(thing);
        return at != null && Math.abs(x - at[0]) < 2.6F && Math.abs(y - at[1]) < 2.6F;
    }

    /** As big as it has to be for its handle to be at ({@code x}, {@code y}). */
    private KitThing sized(KitThing thing, float x, float y) {
        float[] at = rect(thing, side);
        float w = Math.max(1.0F, (x - 1.5F - at[0]) * 2.0F);
        float h = Math.max(1.0F, (y - 1.5F - at[1]) * 2.0F);
        return switch (thing.kind()) {
            case SPLITTER -> thing.sized(Math.round(w / 2.0F), thing.h());
            case FINS -> thing.sized(Math.round(w), Math.round((y - 2.5F - design.bottomAt(0.0F)) / 0.62F));
            case HOOP -> thing.sized(Math.round(w - 4.0F), Math.round(at[1] + at[3] / 2.0F - 2.0F - y));
            case STRAKE -> thing.sized(thing.w(), Math.round((at[1] + at[3] / 2.0F - y - 2.0F) / 0.74F));
            default -> thing.kind().isRound() ? thing.sized(Math.round(Math.max(w, h)), 0) : thing.sized(Math.round(w), Math.round(h));
        };
    }

    /** The bar of somebody's own that's nearest, if one's near, or -1. */
    private int barAt(float x, float y) {
        int best = -1;
        float least = 2.5F;
        for (int i = 0; i < design.bars.size(); i++) {
            float away = design.bars.get(i).away(x, y) - design.bars.get(i).wide() / 2.0F;
            if (away < least) {
                least = away;
                best = i;
            }
        }
        return best;
    }

    /** The one that's being laid, from where the button went down to the mouse: dead level, or upright, if it's nearly that. */
    private KitDesign.Bar laying() {
        float x = boardX(pointerX);
        float y = boardY(pointerY);
        if (!hasShiftDown()) {
            if (Math.abs(x - dragX) < 4.0F) {
                x = dragX;
            } else if (Math.abs(y - dragY) < 3.0F) {
                y = dragY;
            } else if (Math.abs(x) < 3.0F) {
                x = 0.0F; // (to meet the one from the other side)
            }
        }
        int x0 = Math.round(dragX);
        int x1 = Math.round(x);
        // (One that's the same on both sides anyway needn't be there twice.)
        boolean same = Math.round(dragY) == Math.round(y) && Math.abs(x0 + x1) <= 2 || x0 == 0 && x1 == 0;
        return new KitDesign.Bar(x0, Math.round(dragY), x1, Math.round(y), barWide, barBoth && !same);
    }

    /** How wide a choice is, with what it's called: there are few enough on the last tab for a car's name to fit. */
    private int rowWidth() {
        return tab == Tab.CAR ? COLUMN_WIDTH + 28 : COLUMN_WIDTH;
    }

    @Nullable
    private Row rowAt(double mouseX, double mouseY) {
        for (Row row : rows()) {
            int x = leftPos + BOARD_X + row.slot / LINES * COLUMN;
            int y = topPos + PANEL_Y + row.slot % LINES * ROW;
            if (mouseX >= x && mouseX < x + rowWidth() && mouseY >= y && mouseY < y + ROW) {
                return row;
            }
        }
        return null;
    }

    @Nullable
    private Cell cellAt(double mouseX, double mouseY) {
        for (Cell cell : cells()) {
            if (mouseX >= leftPos + cell.x && mouseX < leftPos + cell.x + cell.w && mouseY >= topPos + cell.y && mouseY < topPos + cell.y + cell.h) {
                return cell;
            }
        }
        return null;
    }

    // ---- the mouse and the keys ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        point(mouseX, mouseY);
        if (phase == Phase.CUTTING && button == 0 && mouseY < topPos + BUTTONS_Y - 2) {
            holding = true;
            return true;
        }
        if (phase == Phase.RIVETING && button == 0) {
            press();
            return true;
        }
        Row row = button > 1 ? null : rowAt(mouseX, mouseY);
        if (row != null) {
            setFocused(null);
            double x = mouseX - leftPos - BOARD_X - row.slot / LINES * COLUMN;
            boolean arrow = x >= LABEL && x < LABEL + 10 || x >= rowWidth() - 10;
            click();
            if (row.all != null && !arrow && button == 0) {
                row.all.run();
            } else {
                row.step.accept(button == 1 || x < LABEL + 10 && x >= LABEL ? -1 : 1);
            }
            refresh();
            return true;
        }
        Cell cell = button != 0 ? null : cellAt(mouseX, mouseY);
        if (cell != null) {
            setFocused(null);
            if (cell.kind != null && cell.active) {
                carried = cell.kind; // (it's put on when it's let go of)
                drag = Drag.KIND;
                before = design;
            } else if (cell.active) {
                click();
                cell.does.run();
            }
            refresh();
            return true;
        }
        if (overBoard(mouseX, mouseY) && button <= 1) {
            setFocused(null);
            choices = null;
            before = design;
            press((float) mouseX, (float) mouseY, button);
            refresh();
            return true;
        }
        if (choices != null) {
            choices = null;
            refresh();
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The mouse goes down on the board. */
    private void press(float mouseX, float mouseY, int button) {
        float x = boardX(mouseX);
        float y = boardY(mouseY);
        dragX = x;
        dragY = y;
        float[] room = outlineRoom();
        switch (tab) {
            case SHAPE -> {
                if (room != null) {
                    pressOutline(room, mouseX, mouseY, button);
                } else {
                    drag = design.what == What.SPOILER || Math.abs(y - design.topAt(x)) <= Math.abs(y - design.bottomAt(x)) ? Drag.TOP : Drag.BOTTOM;
                    pull(x, y);
                }
            }
            case ABOVE -> {
                dragX = aboveBack(mouseX);
                dragY = mouseY;
                drag = design.what == What.SPOILER && Math.abs(mouseY - aboveY(dragX, true)) < Math.abs(mouseY - aboveY(dragX, false)) ? Drag.LENGTH : Drag.OUT;
                pull(dragX, mouseY);
            }
            case ENDS -> {
                if (room != null) {
                    pressOutline(room, mouseX, mouseY, button);
                }
            }
            case BARS -> {
                if (button == 1) {
                    int on = barAt(x, y);
                    if (on >= 0) {
                        edit(d -> d.bars.remove(on));
                        sound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.2F, 0.5F);
                    }
                } else {
                    drag = Drag.BAR;
                }
            }
            case PARTS -> {
                if (room != null && pressOutline(room, mouseX, mouseY, button)) {
                    return;
                }
                if (onHandle(thing(), x, y)) {
                    drag = Drag.SIZE;
                    return;
                }
                int on = thingAt(x, y);
                pick(on);
                if (on >= 0 && button == 1) {
                    delete();
                } else if (on >= 0) {
                    KitThing thing = design.things.get(on);
                    drag = Drag.MOVE;
                    dragX = x * side - thing.x();
                    dragY = y - thing.y();
                }
            }
            case CAR -> drag = Drag.TURN;
            default -> {
            }
        }
    }

    private float aboveBack(double mouseX) {
        return (float) (mouseX - leftPos - BOARD_X - BOARD_WIDTH / 2.0F) / (KitShapes.point(design.what) * aboveScale());
    }

    /**
     * Draws an edge after the mouse, which has come from ({@link #dragX}, {@link #dragY}) to ({@code x}, {@code y}): every place it goes through on the way there, on
     * both sides of the car.
     */
    private void pull(float x, float y) {
        KitDesign.Draft draft = design.draft();
        int last = KitDesign.HANDLES - 1;
        int from = Math.clamp(Math.round(dragX / KitDesign.APART), -last, last);
        int to = Math.clamp(Math.round(x / KitDesign.APART), -last, last);
        for (int i = Math.min(from, to); i <= Math.max(from, to); i++) {
            float at = i == to ? y : Mth.lerp((float) (i - from) / (to - from), dragY, y);
            put(draft, Math.abs(i), at);
        }
        dragX = x;
        dragY = y;
        slide(draft.done());
    }

    private void put(KitDesign.Draft draft, int i, float at) {
        boolean wing = design.what == What.SPOILER;
        switch (drag) {
            case TOP -> draft.top[i] = wing ? Math.clamp(Math.round(at), 0, KitDesign.DECK - 3) : Math.clamp(Math.round(at), 0, Math.min(KitDesign.LOWEST_TOP, draft.bottom[i] - KitDesign.LEAST));
            case BOTTOM -> draft.bottom[i] = Math.clamp(Math.round(at), Math.max(KitDesign.HIGHEST_BOTTOM, draft.top[i] + KitDesign.LEAST), KitDesign.TALL - 1);
            case OUT -> {
                // (Whatever step comes nearest to where the mouse is.)
                float z = (at - aboveLine()) / aboveScale();
                int best = 0;
                for (int out = 1; out <= KitDesign.FURTHEST; out++) {
                    if (Math.abs(outer(i, out) - z) < Math.abs(outer(i, best) - z)) {
                        best = out;
                    }
                }
                draft.out[i] = best;
            }
            case LENGTH -> {
                float x = i * KitDesign.APART;
                float chord = KitShapes.sweep(design, x) - (at - aboveLine()) / aboveScale();
                draft.bottom[i] = Math.clamp(Math.round(chord / KitShapes.CHORD), KitDesign.SHORTEST, KitDesign.TALL - 1);
            }
            default -> {
            }
        }
    }

    private float outer(int handle, int out) {
        return design.what == What.SPOILER ? KitShapes.swept(out) : KitShapes.stands(handle * KitDesign.APART, out);
    }

    /** Puts what's picked where the mouse has it, or just beside that if there it lines up with something. */
    private KitThing lined(KitThing thing) {
        if (hasShiftDown()) {
            return thing;
        }
        int bestX = Math.abs(thing.x()) < 2 && !thing.both() ? -thing.x() : 0;
        int bestY = 0;
        float leastX = bestX == 0 ? 1.6F : 0.0F;
        float leastY = 1.6F;
        for (int i = 0; i < design.things.size(); i++) {
            KitThing other = design.things.get(i);
            if (i == picked) {
                continue;
            }
            for (int q = 1; q >= (other.both() ? -1 : 1); q -= 2) {
                float off = q * other.x() - thing.x();
                if (Math.abs(off) < leastX) {
                    leastX = Math.abs(off);
                    bestX = Math.round(off);
                }
            }
            float off = other.y() - thing.y();
            if (Math.abs(off) < leastY) {
                leastY = Math.abs(off);
                bestY = Math.round(off);
            }
        }
        return thing.at(thing.x() + bestX, thing.y() + bestY);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        point(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double byX, double byY) {
        point(mouseX, mouseY);
        float x = boardX(mouseX);
        float y = boardY(mouseY);
        switch (drag) {
            case TOP, BOTTOM -> pull(x, y);
            case OUT, LENGTH -> pull(aboveBack(mouseX), (float) mouseY);
            case CORNER -> dragCorner((float) mouseX, (float) mouseY);
            case MOVE -> {
                KitThing thing = thing();
                if (thing != null) {
                    replace(lined(thing.at(Math.round(x * side - dragX), Math.round(y - dragY))));
                }
            }
            case SIZE -> {
                if (thing() != null) {
                    replace(sized(thing(), x, y));
                }
            }
            case TURN -> car.turn((float) byX, (float) byY);
            default -> {
                return drag != Drag.NONE || holding || super.mouseDragged(mouseX, mouseY, button, byX, byY);
            }
        }
        return true;
    }

    private void replace(KitThing with) {
        KitDesign.Draft draft = design.draft();
        draft.things.set(picked, with);
        slide(draft.done());
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        point(mouseX, mouseY);
        if (button == 0 && phase == Phase.RIVETING) {
            release();
            return true;
        }
        if (button == 0) {
            holding = false;
        }
        if (drag != Drag.NONE) {
            Drag was = drag;
            KitDesign.Bar bar = was == Drag.BAR ? laying() : null;
            drag = Drag.NONE;
            if (was == Drag.KIND && carried != null) {
                KitThing.Kind kind = carried;
                carried = null;
                if (overBoard(mouseX, mouseY)) {
                    add(fresh(kind, boardX(mouseX), boardY(mouseY)));
                    side = boardX(mouseX) < 0.0F && thing() != null && thing().both() ? -1 : 1;
                } else {
                    add(fresh(kind, kind.isCentered() ? 0.0F : 48.0F, 32.0F));
                    side = 1;
                }
            } else if (bar != null) {
                if (Math.hypot(bar.x1() - bar.x0(), bar.y1() - bar.y0()) >= 3.0) {
                    if (design.bars.size() >= KitDesign.MOST_BARS) {
                        tell(say("most_bars", KitDesign.MOST_BARS), false);
                    } else {
                        edit(d -> d.bars.add(bar));
                        KNOWN.add(tab);
                        sound(ModSounds.LAMP_CLICK.get(), 0.9F, 0.5F);
                    }
                }
            } else if (before != null && !before.code().equals(design.code())) {
                remember(before);
                KNOWN.add(tab);
                shown = design;
            }
            before = null;
            refresh();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int by = scrollY > 0 ? 1 : -1;
        if (overBoard(mouseX, mouseY) && tab == Tab.CAR) {
            car.zoom(by);
            return true;
        }
        if (overBoard(mouseX, mouseY) && tab == Tab.PARTS && drag == Drag.NONE) {
            int on = thing() != null ? picked : thingAt(boardX(mouseX), boardY(mouseY));
            if (on >= 0) {
                if (on != picked) {
                    pick(on);
                }
                KitThing thing = thing();
                boolean flat = thing.w() >= thing.h();
                swap(thing.sized(flat ? thing.w() + by : Math.round((thing.h() + by) * (float) thing.w() / thing.h()), flat ? Math.round((thing.w() + by) * (float) thing.h() / thing.w()) : thing.h() + by));
                return true;
            }
        }
        Row row = rowAt(mouseX, mouseY);
        if (row != null) {
            row.step.accept(-by);
            refresh();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (name.visible && name.isFocused()) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) {
                setFocused(null);
                name.setFocused(false);
                refresh();
                return true;
            }
            // (So that writing an E doesn't shut the screen.)
            return name.keyPressed(key, scan, modifiers) || name.canConsumeInput();
        }
        if (key == GLFW.GLFW_KEY_SPACE && (phase == Phase.CUTTING || phase == Phase.RIVETING)) {
            if (phase == Phase.CUTTING) {
                holding = true;
            } else {
                press();
            }
            return true;
        }
        if (phase == Phase.DRAWING) {
            if (key == GLFW.GLFW_KEY_ESCAPE && (choices != null || thing() != null)) {
                if (choices != null) {
                    choices = null;
                    refresh();
                } else {
                    pick(-1);
                }
                return true;
            }
            if (key == GLFW.GLFW_KEY_Z && hasControlDown()) {
                undo();
                return true;
            }
            boolean gone = key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE;
            if (gone && corner >= 0 && outlineRoom() != null) {
                removeCorner();
                return true;
            }
            KitThing thing = thing();
            if (thing != null) {
                int far = hasShiftDown() ? 4 : 1;
                switch (key) {
                    case GLFW.GLFW_KEY_DELETE, GLFW.GLFW_KEY_BACKSPACE -> delete();
                    case GLFW.GLFW_KEY_LEFT -> swap(thing.at(thing.x() - far * side, thing.y()));
                    case GLFW.GLFW_KEY_RIGHT -> swap(thing.at(thing.x() + far * side, thing.y()));
                    case GLFW.GLFW_KEY_UP -> swap(thing.at(thing.x(), thing.y() - far));
                    case GLFW.GLFW_KEY_DOWN -> swap(thing.at(thing.x(), thing.y() + far));
                    default -> {
                        return super.keyPressed(key, scan, modifiers);
                    }
                }
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE) {
            if (phase == Phase.RIVETING) {
                release();
            }
            holding = false;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (phase != Phase.DRAWING || drag != Drag.NONE) {
            return;
        }
        Row row = rowAt(mouseX, mouseY);
        Cell cell = cellAt(mouseX, mouseY);
        if (row != null && mouseX - leftPos - BOARD_X - row.slot / LINES * COLUMN < LABEL) {
            graphics.renderTooltip(font, font.split(row.hint, 190), mouseX, mouseY);
        } else if (cell != null && (cell.hint != cell.text || cell.color >= 0)) {
            graphics.renderTooltip(font, font.split(cell.hint, 190), mouseX, mouseY);
        } else if (mouseY >= topPos + COST_Y && mouseY < topPos + COST_Y + 18) {
            int material = materialAt(mouseX, mouseY);
            if (material >= 0) {
                SizedIngredient wants = design.materials().get(material);
                graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(),
                        Component.translatable("gui.reikocars.wheels.carried", menu.carried(wants), wants.count()).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            } else if (mouseX > leftPos + WIDTH - BOARD_X - 150) {
                List<Component> lines = new ArrayList<>();
                lines.add(design.displayName());
                lines.addAll(PartText.stats(KitView.part(design), Grade.STOCK));
                lines.add(say("numbers.hint").copy().withStyle(ChatFormatting.DARK_GRAY));
                graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            }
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
            int x = leftPos + BOARD_X;
            int y = topPos + BOARD_Y;
            sunken(graphics, x, y, x + BOARD_WIDTH, y + BOARD_HEIGHT, 0xFF1A1D22);
            graphics.enableScissor(x, y, x + BOARD_WIDTH, y + BOARD_HEIGHT);
            drawBoard(graphics, mouseX, mouseY);
            graphics.disableScissor();
            drawPanelRows(graphics, mouseX, mouseY);
            drawMaterials(graphics);
            drawNumbers(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + 18;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        switch (phase) {
            case CUTTING -> drawCutting(graphics, partialTick, x0, x1, y1);
            case RIVETING -> drawRiveting(graphics, x0, x1, y1);
            default -> {
                float turn = 32.0F * Mth.sin((ticks - finished + partialTick) * 0.035F);
                KitView.whole(graphics, design, paint(), (x0 + x1) / 2.0F, y0 + 58.0F, FAR, 250.0F, 84.0F, turn, 14.0F);
            }
        }
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    private void drawBoard(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + BOARD_X;
        int y0 = topPos + BOARD_Y;
        int x1 = x0 + BOARD_WIDTH;
        int y1 = y0 + BOARD_HEIGHT;
        What what = design.what;
        graphics.fillGradient(x0, y0, x1, y1, 0xFF4B5868, 0xFF2F3844);
        PoseStack pose = graphics.pose();
        float middle = x0 + BOARD_WIDTH / 2.0F;
        if (tab == Tab.CAR) {
            car.draw(graphics, design, middle, y0 + BOARD_HEIGHT / 2.0F, BOARD_WIDTH, BOARD_HEIGHT);
        } else if (tab == Tab.ENDS) {
            PartMesh mesh = KitView.mesh(shown, KitShapes.BOARD);
            if (drag == Drag.NONE) {
                step(mesh);
            }
            // The trunk, or as much of it as matters.
            int edge = Math.round(aside[1]);
            int down = Math.round(aside[2]);
            graphics.fill(x0, down, edge, y1, 0xFF4A5462);
            graphics.fill(x0, down, edge, down + 1, 0x90FFFFFF);
            graphics.fill(edge - 1, down, edge, y1, 0x50FFFFFF);
            pose.pushPose();
            KitView.place(pose, what, KitView.From.SIDE, aside[1], aside[2], FAR, aside[0], aside[0], 0.0F, 0.0F, 0.0F);
            KitView.draw(graphics, shown, KitShapes.BOARD, paint());
            pose.popPose();
        } else if (tab == Tab.ABOVE) {
            int line = Math.round(aboveLine());
            int half = Math.round(KitShapes.point(what) * aboveScale() * (what == What.SPOILER ? HALF : KitDesign.SIDE));
            graphics.fill(Math.round(middle) - half, y0, Math.round(middle) + half, line, 0xFF4A5462);
            graphics.fill(Math.round(middle) - half, line - 1, Math.round(middle) + half, line, 0x50FFFFFF);
            pose.pushPose();
            KitView.place(pose, what, KitView.From.ABOVE, middle, aboveLine(), FAR, aboveScale(), aboveScale(), 0.0F, 0.0F, 0.0F);
            KitView.draw(graphics, shown, KitShapes.BOARD, paint());
            pose.popPose();
        } else {
            for (int x = -HALF; x <= HALF; x += KitDesign.APART) {
                int at = Math.round(screenX(x));
                graphics.fill(at, y0, at + 1, y1, x == 0 ? 0x38FFFFFF : 0x14FFFFFF);
            }
            for (int y = 0; y <= KitDesign.TALL; y += 8) {
                int at = Math.round(screenY(y));
                graphics.fill(x0, at, x1, at + 1, 0x14FFFFFF);
            }
            if (what.isBumper()) {
                // Where it goes round the corner of the car.
                graphics.fill(x0, y0, Math.round(screenX(-KitDesign.CORNER)), y1, 0x30000000);
                graphics.fill(Math.round(screenX(KitDesign.CORNER)), y0, x1, y1, 0x30000000);
            } else if (what == What.SPOILER) {
                int deck = Math.round(screenY(KitDesign.DECK));
                graphics.fill(x0, deck, x1, y1, 0xFF4A5462);
                graphics.fill(x0, deck, x1, deck + 1, 0x90FFFFFF);
            }
            float scale = POINT / KitShapes.point(what);
            pose.pushPose();
            KitView.place(pose, what, KitView.From.END, middle, screenY(0.0F), FAR, scale, scale, 0.0F, KitShapes.boardTop(what), 0.0F);
            KitView.draw(graphics, shown, KitShapes.BOARD, paint());
            pose.popPose();
        }
        pose.pushPose();
        pose.translate(0.0F, 0.0F, tab == Tab.CAR ? OVER * 4.0F : OVER);
        switch (tab) {
            case SHAPE -> {
                if (what == What.GRILLE) {
                    drawOutline(graphics, mouseX, mouseY);
                } else {
                    drawEdges(graphics, mouseX, mouseY);
                }
            }
            case ABOVE -> drawAbove(graphics, mouseX, mouseY);
            case ENDS -> drawOutline(graphics, mouseX, mouseY);
            case BARS -> drawBars(graphics, mouseX, mouseY);
            case PARTS -> drawThings(graphics, mouseX, mouseY);
            default -> {
            }
        }
        Component trouble = tab == Tab.CAR ? null : design.trouble();
        if (net.minecraft.Util.getMillis() < sayingTill && saying != null) {
            caption(graphics, saying, x0, x1, y1, sayingWell ? GREEN : RED);
        } else if (trouble != null) {
            caption(graphics, trouble, x0, x1, y1, RED);
        } else if (tab == Tab.ENDS && !design.hasPlates()) {
            caption(graphics, say("ends.none"), x0, x1, y1, AMBER);
        } else if (design.sums().stalled && (tab == Tab.SHAPE || tab == Tab.ENDS)) {
            caption(graphics, say("stalled"), x0, x1, y1, AMBER);
        } else if (!KNOWN.contains(tab) && drag == Drag.NONE && tab != Tab.LOOK && (tab != Tab.PARTS || thing() == null) && (tab != Tab.CAR || ticks % 400 < 120)) {
            caption(graphics, say("help." + tab.key() + (tab == Tab.SHAPE || tab == Tab.ABOVE ? what == What.GRILLE ? ".grille" : what == What.SPOILER ? ".spoiler" : ".bumper" : "")), x0, x1, y1, PALE);
        }
        pose.popPose();
    }

    /** A word or two by the mouse. */
    private void hint(GuiGraphics graphics, Component text, int mouseX, int mouseY) {
        int wide = font.width(text) + 6;
        int x = Math.clamp(mouseX + 9, leftPos + BOARD_X, leftPos + BOARD_X + BOARD_WIDTH - wide);
        int y = Math.max(topPos + BOARD_Y, mouseY - 14);
        graphics.fill(x, y, x + wide, y + 12, 0xD8101418);
        graphics.drawString(font, text, x + 3, y + 2, PALE, false);
    }

    private static void knob(GuiGraphics graphics, float x, float y, boolean on) {
        int px = Math.round(x);
        int py = Math.round(y);
        graphics.fill(px - 3, py - 3, px + 3, py + 3, 0xFF101214);
        graphics.fill(px - 2, py - 2, px + 2, py + 2, on ? AMBER : 0xFFE8EBEF);
    }

    /** An edge, and the places it goes through: {@code at} is how far down the screen it is there. */
    private void edge(GuiGraphics graphics, Function<Float, Float> across, Function<Float, Float> at, boolean on, int near) {
        for (int x = -HALF; x < HALF; x += 2) {
            Ink.line(graphics, across.apply((float) x), at.apply((float) x), across.apply(x + 2.0F), at.apply(x + 2.0F), 1.0F, on ? 0xFFFFFFFF : 0xA0FFFFFF);
        }
        for (int i = 1 - KitDesign.HANDLES; i < KitDesign.HANDLES; i++) {
            float x = i * KitDesign.APART;
            knob(graphics, across.apply(x), at.apply(x), on && Math.abs(i) == near);
        }
    }

    private static int near(float x) {
        return Math.clamp(Math.round(Math.abs(x) / KitDesign.APART), 0, KitDesign.HANDLES - 1);
    }

    private void drawEdges(GuiGraphics graphics, int mouseX, int mouseY) {
        float mx = boardX(mouseX);
        float my = boardY(mouseY);
        boolean here = overBoard(mouseX, mouseY) && drag == Drag.NONE || drag == Drag.TOP || drag == Drag.BOTTOM;
        boolean wing = design.what == What.SPOILER;
        boolean top = wing || drag == Drag.TOP || drag != Drag.BOTTOM && Math.abs(my - design.topAt(mx)) <= Math.abs(my - design.bottomAt(mx));
        edge(graphics, this::screenX, x -> screenY(design.topAt(x)), here && top, near(mx));
        if (!wing) {
            edge(graphics, this::screenX, x -> screenY(design.bottomAt(x)), here && !top, near(mx));
        }
    }

    private void drawAbove(GuiGraphics graphics, int mouseX, int mouseY) {
        float mx = aboveBack(mouseX);
        boolean here = overBoard(mouseX, mouseY) && drag == Drag.NONE || drag == Drag.OUT || drag == Drag.LENGTH;
        boolean wing = design.what == What.SPOILER;
        boolean front = drag == Drag.LENGTH || drag != Drag.OUT && wing && Math.abs(mouseY - aboveY(mx, true)) < Math.abs(mouseY - aboveY(mx, false));
        edge(graphics, this::aboveX, x -> aboveY(x, false), here && !front, near(mx));
        if (wing) {
            edge(graphics, this::aboveX, x -> aboveY(x, true), here && front, near(mx));
        }
    }

    /** The line of the outline that can be changed, and the corners there are to take hold of. */
    private void drawOutline(GuiGraphics graphics, int mouseX, int mouseY) {
        float[] room = outlineRoom();
        if (room == null) {
            return;
        }
        float[][] line = design.own.line();
        for (int i = 0; i < line.length; i++) {
            float[] a = onScreen(room, line[i][0], line[i][1]);
            float[] b = onScreen(room, line[(i + 1) % line.length][0], line[(i + 1) % line.length][1]);
            Ink.line(graphics, a[0], a[1], b[0], b[1], 1.0F, 0xD0FFFFFF);
        }
        int hovered = drag == Drag.NONE && overBoard(mouseX, mouseY) ? cornerBy(room, mouseX, mouseY) : -1;
        for (int i = 0; i < design.own.points(); i++) {
            float[] at = cornerAt(room, design.own, i);
            knob(graphics, at[0], at[1], i == corner || i == hovered || drag == Drag.CORNER && i == twin);
        }
    }

    private void drawBars(GuiGraphics graphics, int mouseX, int mouseY) {
        if (drag == Drag.BAR) {
            bar(graphics, laying(), GREEN);
            return;
        }
        int on = overBoard(mouseX, mouseY) ? barAt(boardX(mouseX), boardY(mouseY)) : -1;
        if (on >= 0) {
            bar(graphics, design.bars.get(on), 0x90FFFFFF);
            hint(graphics, say("bar.hint"), mouseX, mouseY);
        }
    }

    private void bar(GuiGraphics graphics, KitDesign.Bar bar, int color) {
        for (int q = 1; q >= (bar.both() ? -1 : 1); q -= 2) {
            Ink.line(graphics, screenX(q * bar.x0()), screenY(bar.y0()), screenX(q * bar.x1()), screenY(bar.y1()), Math.max(1.0F, bar.wide() * 0.5F * POINT), color);
        }
    }

    /** Round {@code thing}, {@code out} points off it, and the other one of it if there is one. */
    private void around(GuiGraphics graphics, KitThing thing, float out, float wide, int color) {
        for (int q = 1; q >= (thing.both() ? -1 : 1); q -= 2) {
            if (thing.kind().isUnder()) {
                float[][] line = thing.line(design.own, q);
                for (int i = 0; i < line.length; i++) {
                    float[] b = line[(i + 1) % line.length];
                    Ink.line(graphics, screenX(line[i][0]), screenY(line[i][1]), screenX(b[0]), screenY(b[1]), wide, color);
                }
                continue;
            }
            float[] at = rect(thing, q);
            float x0 = screenX(at[0] - at[2] / 2.0F - out);
            float x1 = screenX(at[0] + at[2] / 2.0F + out);
            float y0 = screenY(at[1] - at[3] / 2.0F - out);
            float y1 = screenY(at[1] + at[3] / 2.0F + out);
            if (thing.kind().isRound() && Math.abs(at[2] - at[3]) < 0.1F) {
                Ink.arc(graphics, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (x1 - x0) / 2.0F - wide / 2.0F, (x1 - x0) / 2.0F + wide / 2.0F, 0.0F, 1.0F, color);
            } else {
                Ink.line(graphics, x0, y0, x1, y0, wide, color);
                Ink.line(graphics, x0, y1, x1, y1, wide, color);
                Ink.line(graphics, x0, y0, x0, y1, wide, color);
                Ink.line(graphics, x1, y0, x1, y1, wide, color);
            }
        }
    }

    private void drawThings(GuiGraphics graphics, int mouseX, int mouseY) {
        BitSet wrong = design.misplaced();
        for (int i = wrong.nextSetBit(0); i >= 0; i = wrong.nextSetBit(i + 1)) {
            around(graphics, design.things.get(i), 0.3F, 1.5F, RED);
        }
        KitThing thing = thing();
        boolean here = overBoard(mouseX, mouseY);
        float mx = boardX(mouseX);
        float my = boardY(mouseY);
        int held = side;
        int on = here && drag == Drag.NONE ? thingAt(mx, my) : -1;
        side = held; // (only looking)
        if (on >= 0 && on != picked) {
            around(graphics, design.things.get(on), 0.5F, 1.0F, 0xD0FFFFFF);
        }
        if (thing != null) {
            if (drag == Drag.MOVE) {
                drawLines(graphics, thing);
            }
            around(graphics, thing, 0.6F, 1.5F, AMBER);
            float[] handle = handle(thing);
            if (handle != null) {
                int x = Math.round(screenX(handle[0]));
                int y = Math.round(screenY(handle[1]));
                graphics.fill(x - 3, y - 3, x + 4, y + 4, 0xFF101214);
                graphics.fill(x - 2, y - 2, x + 3, y + 3, drag == Drag.SIZE || here && onHandle(thing, mx, my) ? 0xFFFFFFFF : AMBER);
            }
            if (thing.kind().isUnder() && thing.shape() == KitThing.OWN) {
                drawOutline(graphics, mouseX, mouseY);
            }
        }
        if (drag == Drag.KIND && carried != null && here) {
            around(graphics, fresh(carried, mx, my), 0.0F, 1.5F, GREEN);
        } else if (on >= 0) {
            hint(graphics, design.things.get(on).kind().displayName(), mouseX, mouseY);
        }
    }

    /** Lines through what {@code thing}'s just lined up with. */
    private void drawLines(GuiGraphics graphics, KitThing thing) {
        int y0 = topPos + BOARD_Y;
        int x0 = leftPos + BOARD_X;
        boolean across = thing.x() == 0;
        boolean level = false;
        for (int i = 0; i < design.things.size(); i++) {
            if (i != picked) {
                across |= Math.abs(design.things.get(i).x()) == Math.abs(thing.x());
                level |= design.things.get(i).y() == thing.y();
            }
        }
        if (across) {
            float x = screenX(thing.x() * side);
            Ink.line(graphics, x, y0, x, y0 + BOARD_HEIGHT, 1.0F, LINED);
        }
        if (level) {
            float y = screenY(thing.y());
            Ink.line(graphics, x0, y, x0 + BOARD_WIDTH, y, 1.0F, LINED);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY + 1, LABEL_COLOR, false);
        if (phase != Phase.DRAWING) {
            Component called = fit(Component.literal(design.displayName().getString()), 220);
            graphics.drawString(font, called, WIDTH - BOARD_X - font.width(called), titleLabelY + 1, DIM, false);
            return;
        }
        if (choices != null) {
            return;
        }
        if (tab == Tab.LOOK) {
            graphics.drawString(font, say("name"), BOARD_X + 2 * COLUMN, PANEL_Y + 2, LABEL_COLOR, false);
        } else if (tab == Tab.CAR) {
            List<Component> lines = PartText.stats(KitView.part(design), Grade.STOCK);
            for (int i = 0; i < Math.min(LINES * 2, lines.size()); i++) {
                graphics.drawString(font, fit(Component.literal(lines.get(i).getString()), 112), BOARD_X + rowWidth() + 5 + i / LINES * 114, PANEL_Y + 2 + i % LINES * ROW, DIM, false);
            }
        }
    }

    /** {@code text}, or if there's no room for that, in fewer words, if it has them. */
    private Component brief(Component text, int wide) {
        return fit(font.width(text) > wide && text.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents said && net.minecraft.locale.Language.getInstance().has(said.getKey() + ".short")
                ? Component.translatable(said.getKey() + ".short", said.getArgs()) : text, wide);
    }

    private void drawPanelRows(GuiGraphics graphics, int mouseX, int mouseY) {
        Row hovered = rowAt(mouseX, mouseY);
        for (Row row : rows()) {
            int x = leftPos + BOARD_X + row.slot / LINES * COLUMN;
            int y = topPos + PANEL_Y + row.slot % LINES * ROW;
            boolean on = hovered != null && hovered.slot == row.slot;
            graphics.drawString(font, brief(row.label, LABEL - 1), x, y + 2, LABEL_COLOR, false);
            int from = x + LABEL;
            int to = x + rowWidth();
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, on ? 0xFFE4E8EE : 0xFFB4B9C0);
            graphics.drawString(font, "<", from + 3, y + 2, on && mouseX < from + 10 ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 2, on && mouseX >= to - 10 ? 0xFF000000 : DIM, false);
            Component value = brief(row.value, to - from - 18 - (row.chip < 0 ? 0 : 10));
            int at = from + (to - from - font.width(value)) / 2;
            if (row.chip >= 0) {
                at += 5;
                chip(graphics, at - 11, y + 2, row.chip);
            }
            graphics.drawString(font, value, at, y + 2, 0xFF202020, false);
        }
        Cell over = cellAt(mouseX, mouseY);
        for (Cell cell : cells()) {
            int x = leftPos + cell.x;
            int y = topPos + cell.y;
            boolean on = over != null && over.x == cell.x && over.y == cell.y;
            graphics.fill(x, y, x + cell.w, y + cell.h, cell.on ? 0xFFFFFFFF : 0xFF555555);
            int fill = !cell.active ? 0xFF8C9198 : cell.on ? 0xFFF7E3A8 : on ? 0xFFE4E8EE : 0xFFB4B9C0;
            graphics.fill(x + 1, y + 1, x + cell.w - 1, y + cell.h - 1, cell.color >= 0 ? 0xFF000000 | cell.color : fill);
            if (cell.color < 0) {
                int left = cell.chip >= 0 ? 11 : 0;
                Component text = brief(cell.text, cell.w - 4 - left);
                int at = x + left + (cell.w - left - font.width(text)) / 2;
                if (left > 0) {
                    chip(graphics, x + 2, y + 1, cell.chip);
                }
                graphics.drawString(font, text, at, y + (cell.h - 7) / 2, cell.active ? 0xFF202020 : 0xFF5B6068, false);
            }
        }
        if (drag == Drag.KIND && carried != null && !overBoard(mouseX, mouseY)) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, OVER);
            graphics.drawString(font, carried.displayName(), mouseX + 6, mouseY - 4, PALE, true);
            graphics.pose().popPose();
        }
    }

    private static void chip(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x, y, x + 9, y + ROW - 5, 0xFF202020);
        graphics.fill(x + 1, y + 1, x + 8, y + ROW - 6, 0xFF000000 | color);
    }

    // ---- what it takes, and what it does ----

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + BOARD_X;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : design.materials()) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        if (free) {
            Component each = Component.translatable("gui.reikocars.paint_booth.free");
            graphics.drawString(font, fit(each, Math.max(0, leftPos + WIDTH - BOARD_X - 152 - x)), x + 2, topPos + COST_Y + 5, DIM, false);
        }
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + BOARD_X;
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

    /** What it does for a car, in two short lines on the right. */
    private void drawNumbers(GuiGraphics graphics) {
        KitSums sums = design.sums();
        List<Component> says = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        says.add(say("num.mass", String.format(java.util.Locale.ROOT, sums.mass < 10.0F ? "%.1f" : "%.0f", sums.mass)));
        colors.add(LABEL_COLOR);
        number(says, colors, "armor", sums.armor, true);
        number(says, colors, "cool", sums.cool, true);
        number(says, colors, "press", sums.press, true);
        number(says, colors, "drag", sums.drag, false);
        // The second line has what doesn't go on the first.
        int split = Math.min(2, says.size());
        for (int line = 0; line < 2; line++) {
            int x = leftPos + WIDTH - BOARD_X;
            for (int i = (line == 0 ? split : says.size()) - 1; i >= (line == 0 ? 0 : split); i--) {
                x -= font.width(says.get(i));
                graphics.drawString(font, says.get(i), x, topPos + COST_Y - 1 + line * 9, colors.get(i), false);
                x -= 7;
            }
        }
    }

    private static void number(List<Component> says, List<Integer> colors, String key, float share, boolean good) {
        int percent = Math.round(share * 100.0F);
        if (percent != 0) {
            says.add(say("num." + key, (percent > 0 ? "+" : "") + percent));
            colors.add(percent > 0 == good ? GOOD : BAD);
        }
    }

    // ---- the work ----

    /** What's inside {@code line}, all of it in one color, going from light to dark. */
    private static void fill(GuiGraphics graphics, float[][] line, float cx, float cy, float size, int color) {
        float low = Float.MAX_VALUE;
        float high = -Float.MAX_VALUE;
        for (float[] at : line) {
            low = Math.min(low, at[1]);
            high = Math.max(high, at[1]);
        }
        int y0 = Math.round(cy + low * size);
        int y1 = Math.round(cy + high * size);
        for (int y = y0; y < y1; y++) {
            float v = (y + 0.5F - cy) / size;
            List<Float> across = new ArrayList<>();
            for (int i = 0; i < line.length; i++) {
                float[] a = line[i];
                float[] b = line[(i + 1) % line.length];
                if (a[1] <= v != b[1] <= v) {
                    across.add(a[0] + (b[0] - a[0]) * (v - a[1]) / (b[1] - a[1]));
                }
            }
            across.sort(null);
            int shade = 0xFF000000 | Ink.shade(color, 1.06F - 0.3F * (y - y0) / Math.max(1, y1 - y0));
            for (int i = 0; i + 1 < across.size(); i += 2) {
                graphics.fill(Math.round(cx + across.get(i) * size), y, Math.round(cx + across.get(i + 1) * size), y + 1, shade);
            }
        }
    }

    private int color() {
        Dial dial = design.what == What.GRILLE ? Dial.AROUND : design.what == What.SPOILER ? Dial.WING : Dial.COVER;
        return design.skin(dial).chip(paint(), design.accent()) & 0xFFFFFF;
    }

    /** The sheet it's cut out of, with a line drawn on it, and the torch. */
    private void drawCutting(GuiGraphics graphics, float partialTick, int x0, int x1, int y1) {
        float[] bench = bench();
        float high = 0.0F;
        float[][] line = tracing.line();
        for (float[] at : line) {
            high = Math.max(high, Math.abs(at[1]));
        }
        int half = Math.min(Math.round(high * bench[2]) + 12, (BUTTONS_Y - 28) / 2);
        int left = Math.round(bench[0] - bench[2] / 2.0F) - 9;
        int right = Math.round(bench[0] + bench[2] / 2.0F) + 9;
        int top = Math.round(bench[1]) - half;
        int bottom = Math.round(bench[1]) + half;
        // Bare steel, with the rolling marks still on it.
        graphics.fill(left, top, right, bottom, 0xFF5B616B);
        graphics.fillGradient(left + 1, top + 1, right - 1, bottom - 1, 0xFF9AA1AB, 0xFF7C838D);
        for (int y = top + 3; y < bottom - 2; y += 5) {
            graphics.fill(left + 1, y, right - 1, y + 1, (y / 5 & 1) == 0 ? 0x12FFFFFF : 0x12000000);
        }
        fill(graphics, line, bench[0], bench[1], bench[2], Ink.shade(color(), 0.92F));
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            Ink.line(graphics, bench[0] + a[0] * bench[2], bench[1] + a[1] * bench[2], bench[0] + b[0] * bench[2], bench[1] + b[1] * bench[2], 1.5F, 0xB0FFFFFF);
        }
        float[] was = null;
        for (int i = 0; i < tracing.done(); i++) {
            float[] at = tracing.at(i / (tracing.takes() - 1.0F));
            float mark = tracing.mark(i);
            if (was != null && mark >= 0.0F) {
                Ink.line(graphics, bench[0] + was[0] * bench[2], bench[1] + was[1] * bench[2], bench[0] + at[0] * bench[2], bench[1] + at[1] * bench[2], 3.0F, mark > 0.75F ? GREEN : mark > 0.35F ? AMBER : RED);
            }
            was = at;
        }
        float[] target = tracing.target(partialTick);
        float tx = bench[0] + target[0] * bench[2];
        float ty = bench[1] + target[1] * bench[2];
        Ink.arc(graphics, tx, ty, 5.5F, 7.5F, 0.0F, 1.0F, AMBER);
        if (Math.abs(pointerX - bench[0]) < bench[2] / 2.0F + 30 && Math.abs(pointerY - bench[1]) < half + 30) {
            drawTorch(graphics, (float) pointerX, (float) pointerY);
        }
        String now = !tracing.isUsed() ? "start" : !holding ? "hold" : tracing.done() > 0 && tracing.mark(tracing.done() - 1) < 0.35F ? "off" : "good";
        caption(graphics, say("cut." + now), x0, x1, y1, now.equals("good") || now.equals("start") ? PALE : AMBER);
        graphics.fill(x0, y1 - 2, x0 + Math.round((x1 - x0) * (float) tracing.done() / tracing.takes()), y1, GREEN);
    }

    /** A cutting torch, seen from above, with its flame at (x, y). */
    private void drawTorch(GuiGraphics graphics, float x, float y) {
        if (holding) {
            Ink.disc(graphics, x, y, 5.0F, 0x5080C8FF);
            Ink.disc(graphics, x, y, 2.4F, 0xFFE8F6FF);
            for (int i = 0; i < 9; i++) {
                float way = random.nextFloat() * Mth.TWO_PI;
                float far = 3.0F + random.nextFloat() * 15.0F;
                float px = x + Mth.sin(way) * far;
                float py = y - Mth.cos(way) * far;
                Ink.line(graphics, px, py, px + Mth.sin(way) * 2.5F, py - Mth.cos(way) * 2.5F, 1.0F, random.nextBoolean() ? 0xFFFFD870 : 0xFFFF9A3C);
            }
        } else {
            Ink.disc(graphics, x, y, 1.3F, 0xFF80C8FF);
        }
        Ink.line(graphics, x + 1.0F, y + 1.5F, x + 7.0F, y + 10.0F, 3.2F, 0xFFB08D4A);
        Ink.line(graphics, x + 6.0F, y + 8.5F, x + 20.0F, y + 30.0F, 7.0F, 0xFF23272E);
        Ink.line(graphics, x + 8.0F, y + 12.0F, x + 18.5F, y + 28.0F, 2.0F, 0xFF4A515C);
        Ink.line(graphics, x + 19.0F, y + 29.0F, x + 30.0F, y + 60.0F, 3.0F, 0xFFB3392E);
    }

    /** What's been cut out, put together, with the rivets still to go in; and the gun. */
    private void drawRiveting(GuiGraphics graphics, int x0, int x1, int y1) {
        float[] bench = bench();
        fill(graphics, tracing.line(), bench[0], bench[1], bench[2], Ink.shade(color(), 0.7F));
        float[] place = KitWork.place(design);
        float point = bench[2] / (HALF * 2.0F) * place[2];
        PoseStack pose = graphics.pose();
        pose.pushPose();
        graphics.pose().translate(0.0F, 0.0F, 1.0F);
        float wide = point / KitShapes.point(design.what);
        if (design.what == What.SPOILER) {
            // (It's lying on its back.)
            KitView.place(pose, design.what, KitView.From.ABOVE, bench[0], bench[1] + (KitWork.back(0.0F) - place[1]) * point, FAR, wide, KitWork.BACK * point, 0.0F, 0.0F, 0.0F);
        } else {
            KitView.place(pose, design.what, KitView.From.END, bench[0] - place[0] * point, bench[1] - place[1] * point, FAR, wide, wide, 0.0F, KitShapes.boardTop(design.what), 0.0F);
        }
        KitView.draw(graphics, design, KitShapes.BOARD, paint());
        pose.popPose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, OVER);
        for (int i = 0; i < rivets.count(); i++) {
            float[] at = rivetAt(i);
            if (i < rivets.done()) {
                float mark = rivets.mark(i);
                Ink.disc(graphics, at[0], at[1], 4.6F, 0xFF14171B);
                Ink.disc(graphics, at[0], at[1], 3.6F, 0xFFC9D0D8);
                Ink.disc(graphics, at[0] - 0.8F, at[1] - 0.8F, 1.4F, 0xFFFFFFFF);
                Ink.arc(graphics, at[0], at[1], 5.0F, 6.6F, 0.0F, 1.0F, mark > 0.75F ? GREEN : mark > 0.35F ? AMBER : RED);
            } else {
                Ink.disc(graphics, at[0], at[1], 3.4F, 0xFFB8BEC6);
                Ink.disc(graphics, at[0], at[1], 2.3F, 0xFF0C0E11);
            }
        }
        boolean on = isOnRivet();
        if (!rivets.isOver()) {
            float[] at = rivetAt(rivets.done());
            float share = held() / (float) rivets.time(rivets.done());
            float shut = 9.0F + 24.0F * (1.0F - share);
            Ink.arc(graphics, at[0], at[1], 8.2F, 9.8F, 0.0F, 1.0F, AMBER);
            if (pressed != 0L && shut > 1.5F) {
                Ink.arc(graphics, at[0], at[1], shut - 1.2F, shut + 1.2F, 0.0F, 1.0F, share > 1.12F ? RED : share > 0.93F ? GREEN : 0xFFFFFFFF);
            } else if (pressed == 0L) {
                float beat = 12.0F + 3.0F * Mth.sin(net.minecraft.Util.getMillis() % 100_000L * 0.006F);
                Ink.arc(graphics, at[0], at[1], beat - 0.6F, beat + 0.6F, 0.0F, 1.0F, 0xA0FFFFFF);
            }
        }
        if (pointerX > x0 && pointerX < x1 && pointerY > topPos + 18 && pointerY < y1) {
            float shake = pressed != 0L ? (random.nextFloat() - 0.5F) * 1.4F : 0.0F;
            drawGun(graphics, (float) pointerX + shake, (float) pointerY + shake);
        }
        caption(graphics, rivets.isOver() ? say("rivet.done") : say(pressed != 0L ? "rivet.now" : on || rivets.done() == 0 ? "rivet.hold" : "rivet.next", rivets.done() + 1, rivets.count()), x0, x1, y1, PALE);
        pose.popPose();
    }

    /** A rivet gun, seen from the side, with its nose at (x, y). */
    private static void drawGun(GuiGraphics graphics, float x, float y) {
        Ink.line(graphics, x, y, x + 5.0F, y + 5.0F, 2.6F, 0xFFD5DAE0);
        Ink.line(graphics, x + 4.0F, y + 4.0F, x + 12.0F, y + 12.0F, 7.0F, 0xFF5F6772);
        Ink.line(graphics, x + 10.0F, y + 10.0F, x + 24.0F, y + 24.0F, 11.0F, 0xFFD08A1E);
        Ink.line(graphics, x + 12.5F, y + 9.5F, x + 25.0F, y + 22.0F, 2.0F, 0xFFF0B95A);
        Ink.line(graphics, x + 19.0F, y + 21.0F, x + 11.0F, y + 38.0F, 7.0F, 0xFF23272E);
        Ink.line(graphics, x + 15.0F, y + 19.0F, x + 11.0F, y + 27.0F, 2.4F, 0xFFB3392E);
    }

    private void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 20.0F);
        graphics.fill(x0, top, x1, y1 - 1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 2 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 130;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say("then"), half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + BUTTONS_Y - 11 - height;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, OVER);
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
