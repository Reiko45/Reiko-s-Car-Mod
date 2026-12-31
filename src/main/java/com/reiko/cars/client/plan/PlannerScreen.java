package com.reiko.cars.client.plan;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.custom.CustomCarCard;
import com.reiko.cars.client.custom.PlanPicture;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.network.PlanPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.plan.Figure;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The build planner: a custom car put together on paper, with any part there is. On its first page there's a frame to pick, or a finished car to
 * change; on the second, every place on it down the left, the car in the middle to be turned about, what fits in the place that's picked under
 * that, and what it all comes to on the right, with what a part would change about it for as long as it's pointed at. On the third is what to
 * make, and what that takes, for all that isn't on the car yet or in the player's pockets. What's planned is kept: see {@link Plans}.
 */
public final class PlannerScreen extends Screen {
    /** Opens it from anywhere; on no key until the player gives it one, as there are hardly any left. */
    public static final net.minecraft.client.KeyMapping KEY = new net.minecraft.client.KeyMapping("key.reikocars.planner", com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue(), "key.categories.reikocars");

    private enum Page {
        START, PARTS, LIST
    }

    /** What there is to start from. */
    private enum Shelf {
        CARS, BIKES, TOYS, TRACTORS, IDEAS, MINE
    }

    private enum What {
        FRAME, PAINT, PART
    }

    /** What's being changed: the frame, the paint, or what's in a place; {@code in} for one inside what's there. */
    private record Pick(What what, @Nullable PartSlot slot, @Nullable PartSlot in) {
        static final Pick FRAME = new Pick(What.FRAME, null, null);
        static final Pick PAINT = new Pick(What.PAINT, null, null);
    }

    /** A line on the left: a group's name, if there's nothing to pick; or a place, with what's in it. */
    private record Line(@Nullable Pick pick, Component name, @Nullable Fitted fitted, boolean wanted, boolean inside, int y, int height) {
    }

    /** Something to start from. */
    private record Card(Blueprint plan, Component name, boolean kept, boolean standing) {
    }

    private static final int LABEL = 0xFF404040;
    private static final int MUTED = 0xFF6B6B6B;
    private static final int GREEN = 0xFF2E7D32;
    private static final int RED = 0xFFB3261E;
    private static final int GOLD = 0xFFFFC83D;
    private static final int PAPER = 0xFF1F4E8C;
    private static final int RULED = 0xFF3E6DAA;
    private static final int HEAVY = 0xFF5583BE;
    private static final int TOP = 24;
    private static final int LINE = 13;
    private static final int CELL = 18;
    private static final int FIGURE = 10;
    private static final int CARD = 64;
    private static final int CARD_HEIGHT = 57;
    private static final int ROW = 18;
    /** How many plans back there's a way to. */
    private static final int MOST_UNDO = 100;
    /** How long a part's pointed at before the car's drawn with it on, in milliseconds: a car's a lot to put together. */
    private static final long WAIT = 70L;
    private static final long SAID = 7000L;

    // What was being planned, for the next time it's opened.
    @Nullable
    private static Blueprint plan;
    /** The same as it was last kept, if it's one that was; and as it was when it was started from: there's no keeping what hasn't been touched. */
    @Nullable
    private static Blueprint kept;
    @Nullable
    private static Blueprint started;
    private static final Deque<Blueprint> UNDO = new ArrayDeque<>();
    private static final Deque<Blueprint> REDO = new ArrayDeque<>();
    private static Page page = Page.START;
    private static Shelf shelf = Shelf.CARS;
    private static Pick pick = Pick.FRAME;
    private static Grade grade = Grade.STOCK;
    private static boolean alike = true;
    private static boolean bare;
    private static boolean undressed;
    private static boolean materials;
    private static boolean painting;
    private static float yaw = 215.0F;
    private static float pitch = 20.0F;

    /** What goes back to: the Parts Bench, or nothing. */
    @Nullable
    private final Screen parent;
    /** The blueprint in this hand's what's being changed, if there is one. */
    @Nullable
    private final InteractionHand over;

    private int across;
    private int down;
    private int left;
    private int top;
    private int listWidth;
    private int figureWidth;
    private int pickHeight;
    private int columns;
    private EditBox nameBox;
    private Button finish;
    private Button undo;
    private Button redo;
    private final Button[] pages = new Button[Page.values().length];
    private Button[] shelves = new Button[0];
    private Button[] grades = new Button[0];
    private Button[] kinds = new Button[0];
    private Button both;
    private Button color;
    private Button off;
    private Button less;
    private Button more;
    private Button body;
    @Nullable
    private Button draw;
    private float zoom = 1.0F;
    private float panX;
    private float panY;
    private final Map<Page, Float> scrolls = new EnumMap<>(Page.class);
    private float optionScroll;
    private boolean turning;
    private boolean panning;
    /** Which bar's being pulled: 0 none, 1 the list's, 2 the parts'. */
    private int pulling;

    private List<Line> lines = List.of();
    private int linesHeight;
    private List<CustomPart> options = List.of();
    private List<CarType> frames = List.of();
    private final Map<Object, Planner.Try> tries = new HashMap<>();
    private final Map<CustomPart, ItemStack> stacks = new HashMap<>();
    private Set<CustomPart> makeable = Set.of();
    private List<RecipeHolder<PartRecipe>> recipes = List.of();
    @Nullable
    private BuildStats stats;
    private List<Figure> figures = List.of();
    @Nullable
    private Object pointed;
    private long since;
    @Nullable
    private Planner.Try triedFor;
    private List<Figure> triedFigures = List.of();
    private List<Component> said = List.of();
    private long saidAt;
    private int saidColor;
    private List<Card> cards = List.of();
    private ShoppingList list = new ShoppingList(List.of());
    private List<SizedIngredient> needed = List.of();
    private int ticks;

    private PlannerScreen(@Nullable Screen parent, @Nullable InteractionHand over) {
        super(Component.translatable("plan.reikocars.title"));
        this.parent = parent;
        this.over = over;
    }

    /** Opens the planner where it was left. */
    public static void open(@Nullable Screen parent) {
        Minecraft.getInstance().setScreen(new PlannerScreen(parent, null));
    }

    /** Opens it to change {@code blueprint}: the one in {@code over}, or if that's null a copy of it. */
    public static void open(@Nullable Screen parent, Blueprint blueprint, @Nullable InteractionHand over) {
        keep();
        plan = started = blueprint;
        kept = null;
        UNDO.clear();
        REDO.clear();
        page = Page.PARTS;
        pick = Pick.PAINT;
        Minecraft.getInstance().setScreen(new PlannerScreen(parent, over));
    }

    /** What's being planned, or null: for the dev showcase. */
    @Nullable
    public static Blueprint planned() {
        return plan;
    }

    /** Has the place {@code slot} picked, and the page it's on open; {@code in} for one inside what's there: for the dev showcase, too. */
    public void show(PartSlot slot, @Nullable PartSlot in) {
        page = Page.PARTS;
        choose(new Pick(What.PART, java.util.Optional.ofNullable(Planner.row(frame(), plan.build(), slot)).map(Planner.Row::first).orElse(slot), in));
        rebuildWidgets();
        reveal();
    }

    /** Has the frame picked, and made that many Body Sections longer: for the dev showcase. */
    public void showFrame(int sections) {
        page = Page.PARTS;
        choose(new Pick(What.FRAME, null, null));
        for (int i = 0; i < sections; i++) {
            more(true);
        }
        rebuildWidgets();
        reveal();
    }

    /** Has the list on the left show the line that's picked. */
    private void reveal() {
        lines.stream().filter(line -> pick.equals(line.pick)).findFirst().ifPresent(line -> {
            if (line.y < scroll() || line.y + LINE > scroll() + scrollHigh()) {
                scrolls.put(Page.PARTS, Mth.clamp(line.y - scrollHigh() / 2.0F, 0.0F, maxScroll()));
            }
        });
    }

    public void showList(boolean asMaterials) {
        page = Page.LIST;
        materials = asMaterials;
        rebuildWidgets();
    }

    /** What's picked: for the dev showcase. */
    @Nullable
    public PartSlot picked() {
        return pick.slot;
    }

    /** Opens the page to start from, at {@code named}'s cars: for the dev showcase. */
    public void showStart(String named, boolean frames) {
        page = Page.START;
        shelf = Shelf.valueOf(named);
        bare = frames;
        rebuildWidgets();
    }

    /** Without its body, and from where: for the dev showcase. */
    public static void look(boolean without, float yawed, float pitched) {
        undressed = without;
        yaw = yawed;
        pitch = pitched;
    }

    /** Points at {@code part} for good, wherever the mouse is: for the dev showcase. */
    public static CustomPart held;

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---- what's planned ----

    private static FrameKind frame() {
        return Planner.frame(plan.frame(), plan.build());
    }

    private static String author() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player == null ? "" : minecraft.player.getGameProfile().getName();
    }

    private static Blueprint with(Build build) {
        return new Blueprint(plan.name(), plan.author(), plan.frame(), build, plan.color(), plan.livery());
    }

    /** Keeps what's been planned, if anything has. */
    private static void keep() {
        if (plan != null && !plan.equals(started) && !plan.equals(kept)) {
            Plans.keep(kept, plan);
            kept = plan;
        }
    }

    private void change(Blueprint to) {
        if (to.equals(plan)) {
            return;
        }
        if (plan != null) {
            UNDO.push(plan);
            while (UNDO.size() > MOST_UNDO) {
                UNDO.removeLast();
            }
        }
        REDO.clear();
        plan = to;
        refresh();
    }

    private void back(Deque<Blueprint> from, Deque<Blueprint> to) {
        if (!from.isEmpty()) {
            to.push(plan);
            plan = from.pop();
            nameBox.setValue(plan.name());
            said = List.of();
            refresh();
        }
    }

    private void begin(Card card) {
        keep();
        if (plan != null) {
            UNDO.push(plan);
        }
        REDO.clear();
        plan = started = card.plan;
        kept = card.kept ? card.plan : null;
        page = Page.PARTS;
        pick = Pick.PAINT;
        painting = false;
        zoom = 1.0F;
        rebuildWidgets();
    }

    // ---- setting it out ----

    @Override
    protected void init() {
        across = Mth.clamp(width - 8, 320, 620);
        down = Mth.clamp(height - 8, 222, 400);
        left = (width - across) / 2;
        top = (height - down) / 2;
        listWidth = Mth.clamp(across * 27 / 100, 98, 150);
        figureWidth = across > 440 ? 140 : 122;
        pickHeight = 30 + CELL * Mth.clamp((down - 190) / 34 + 1, 2, 6);
        columns = (across - listWidth - 27) / CELL;
        recipes = PartRecipe.sorted(minecraft.level.getRecipeManager());
        makeable = new HashSet<>();
        for (RecipeHolder<PartRecipe> recipe : recipes) {
            CustomPart part = CustomPartItem.of(recipe.value().result(Grade.STOCK));
            if (part != null) {
                makeable.add(part);
            }
        }
        if (plan == null) {
            page = Page.START;
        }
        int x = left + 7;
        for (Page each : Page.values()) {
            Component name = Component.translatable("plan.reikocars.page." + each.name().toLowerCase(java.util.Locale.ROOT));
            int wide = font.width(name) + 8;
            pages[each.ordinal()] = addRenderableWidget(Button.builder(name, button -> turnTo(each)).bounds(x, top + 5, wide, 14).build());
            pages[each.ordinal()].active = plan != null || each == Page.START;
            x += wide + 1;
        }
        int right = left + across - 7;
        redo = small("plan.reikocars.redo", right - 34, top + 5, 34, 14, button -> back(REDO, UNDO));
        undo = small("plan.reikocars.undo", right - 69, top + 5, 34, 14, button -> back(UNDO, REDO));
        nameBox = addRenderableWidget(new EditBox(font, x + 4, top + 6, right - 73 - x - 4, 12, Component.translatable("gui.reikocars.blueprint.name")));
        nameBox.setMaxLength(Blueprint.LONGEST_NAME);
        nameBox.setVisible(plan != null);
        undo.visible = redo.visible = plan != null;
        if (plan != null) {
            nameBox.setValue(plan.name());
            nameBox.setHint(plan.named("").title().copy().withStyle(ChatFormatting.DARK_GRAY));
        }
        nameBox.setResponder(text -> {
            if (plan != null) {
                plan = plan.named(text); // (letter by letter's no way to go back)
            }
        });
        shelves = kinds = grades = new Button[0];
        draw = null;
        switch (page) {
            case START -> initStart();
            case PARTS -> initParts();
            case LIST -> initList();
        }
        refresh();
    }

    private Button small(String key, int x, int y, int width, int height, Button.OnPress press) {
        Button button = addRenderableWidget(Button.builder(Component.translatable(key), press).bounds(x, y, width, height).build());
        if (net.minecraft.client.resources.language.I18n.exists(key + ".hint")) {
            button.setTooltip(Tooltip.create(Component.translatable(key + ".hint")));
        }
        return button;
    }

    private void turnTo(Page to) {
        page = to;
        rebuildWidgets();
    }

    private void initStart() {
        int x = left + 8;
        shelves = new Button[Shelf.values().length];
        for (Shelf each : Shelf.values()) {
            Component name = Component.translatable("plan.reikocars.shelf." + each.name().toLowerCase(java.util.Locale.ROOT));
            int wide = font.width(name) + 7;
            shelves[each.ordinal()] = addRenderableWidget(Button.builder(name, button -> {
                shelf = each;
                scrolls.put(Page.START, 0.0F);
                rebuildWidgets();
            }).bounds(x, top + TOP, wide, 13).build());
            x += wide + 1;
        }
        if (shelf == Shelf.MINE) {
            small("plan.reikocars.paste", left + across - 8 - 70, top + TOP, 70, 13, button -> paste());
        } else if (shelf != Shelf.IDEAS) {
            kinds = new Button[] {small("plan.reikocars.finished", left + across - 8 - 101, top + TOP, 50, 13, button -> bare(false)),
                    small("plan.reikocars.bare", left + across - 8 - 50, top + TOP, 50, 13, button -> bare(true))};
        }
        cards = new ArrayList<>();
        switch (shelf) {
            case IDEAS -> {
                for (List<Examples.Wild> each : List.of(Examples.rods(), Examples.wild(), Examples.own(), Examples.drawn(), Examples.bodied(), Examples.rigs(), Examples.weathered(), Examples.wired(), Examples.duty(), Examples.electric(), Examples.homes(),
                        Examples.trips(), Examples.service(), Examples.geared(), Examples.blown(), Examples.driven(), Examples.fed(), Examples.sprayed(), Examples.cooled(), Examples.piped(), Examples.muffled(), Examples.cast(), Examples.wound(), Examples.dashed(), Examples.held(), Examples.sprung(), Examples.seated(), Examples.caged(), Examples.loud(), Examples.kitted(), Examples.shaped(), Examples.axled(), Examples.together(), Examples.setUp(), Examples.braked(), Examples.light(), Examples.assisted(), Examples.handmade(), Examples.farm())) {
                    each.forEach(idea -> {
                        String key = "plan.reikocars.idea." + idea.id();
                        String name = net.minecraft.client.resources.language.I18n.exists(key) ? net.minecraft.client.resources.language.I18n.get(key) : "";
                        cards.add(card(new Blueprint(name, author(), idea.type(), idea.build(), idea.color(), Livery.PLAIN), false));
                    });
                }
            }
            case MINE -> {
                CustomCar near = minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(12.0), car -> !car.build().isEmpty()).stream()
                        .min(java.util.Comparator.comparingDouble(car -> car.distanceToSqr(minecraft.player))).orElse(null);
                if (near != null) {
                    Blueprint standing = Blueprint.of(near, author());
                    cards.add(new Card(standing, Component.translatable("plan.reikocars.standing"), false, true));
                }
                Plans.all().forEach(each -> cards.add(card(each, true)));
            }
            default -> {
                PartRecipe.Side side = PartRecipe.Side.values()[shelf.ordinal()];
                for (CarType type : ofSide(side)) {
                    Build build = bare ? Build.EMPTY : Examples.of(type);
                    cards.add(new Card(new Blueprint("", author(), type, build, bare ? Fitted.PRIMER : Examples.color(type), Livery.PLAIN), Component.translatable("item.reikocars." + type.id()), false, false));
                }
            }
        }
    }

    private static Card card(Blueprint plan, boolean kept) {
        return new Card(plan, plan.title(), kept, false);
    }

    private static List<CarType> ofSide(PartRecipe.Side side) {
        return java.util.Arrays.stream(CarType.values()).filter(CarType::isCustom).filter(type -> side(type) == side).toList();
    }

    private static PartRecipe.Side side(CarType type) {
        FrameKind kind = FrameKind.of(type);
        return kind.farm ? PartRecipe.Side.TRACTORS : !kind.bike ? PartRecipe.Side.CARS : kind.toy != null ? PartRecipe.Side.TOYS : PartRecipe.Side.MOTORCYCLES;
    }

    private void bare(boolean to) {
        bare = to;
        rebuildWidgets();
    }

    private void initParts() {
        int x = pickX();
        int y = pickY() + 13;
        grades = new Button[Grade.values().length];
        for (Grade each : Grade.values()) {
            grades[each.ordinal()] = addRenderableWidget(Button.builder(each.displayName(), button -> make(each)).bounds(x + each.ordinal() * 33, y, 32, 12).build());
        }
        int right = left + across - 8;
        off = small("plan.reikocars.off", right - 30, y, 30, 12, button -> takeOff());
        color = small("plan.reikocars.color", right - 63, y, 32, 12, button -> {
            painting = !painting;
            refresh();
        });
        both = small("plan.reikocars.alike", right - 106, y, 42, 12, button -> {
            alike = !alike;
            tries.clear();
            refresh();
        });
        less = small("plan.reikocars.less", x + 134, y, 12, 12, button -> more(false));
        more = small("plan.reikocars.more", x + 147, y, 12, 12, button -> more(true));
        body = small("plan.reikocars.body", figuresX() - 4 - 31, top + TOP + 2, 30, 12, button -> undressed = !undressed);
        finish = addRenderableWidget(Button.builder(Component.empty(), button -> finish()).bounds(figuresX(), pickY() - 19, figureWidth, 14).build());
    }

    private void initList() {
        int half = across / 2;
        int y = top + down - 25;
        int wide = (half - 14 - 6) / 3;
        draw = small(over != null ? "plan.reikocars.redraw" : "plan.reikocars.draw", left + 8, y, wide, 17, button -> draw());
        small("gui.reikocars.blueprint.copy", left + 8 + wide + 3, y, wide, 17, button -> copy());
        small("plan.reikocars.walk", left + 8 + 2 * (wide + 3), y, wide, 17, button -> {
            com.reiko.cars.client.guide.FirstBuildScreen.start(plan);
            keep();
            minecraft.setScreen(null);
        });
        int x = left + half + 1;
        int each = (across - half - 10) / 2;
        kinds = new Button[] {small("gui.reikocars.blueprint.parts", x, top + TOP, each, 13, button -> count(false)),
                small("gui.reikocars.blueprint.materials", x + each + 1, top + TOP, each, 13, button -> count(true))};
    }

    private void count(boolean asMaterials) {
        materials = asMaterials;
        scrolls.put(Page.LIST, 0.0F);
        refresh();
    }

    private int pickX() {
        return left + listWidth + 14;
    }

    private int pickY() {
        return top + down - 8 - pickHeight;
    }

    private int figuresX() {
        return left + across - 8 - figureWidth;
    }

    // ---- working it out ----

    /** Works everything out again, now that something's changed. */
    private void refresh() {
        tries.clear();
        triedFor = null;
        undo.active = !UNDO.isEmpty();
        redo.active = !REDO.isEmpty();
        if (plan == null) {
            return;
        }
        stats = new BuildStats(FrameKind.of(plan.frame()), plan.build());
        figures = Figure.of(plan, stats);
        if (page == Page.LIST) {
            count();
        }
        if (page != Page.PARTS) {
            return;
        }
        if (pick.what == What.PART && (!isThere(pick.slot) || pick.in != null && (!plan.build().has(pick.slot) || !plan.build().part(pick.slot).takesParts()
                || !Engines.slots(plan.build().part(pick.slot)).contains(pick.in)))) {
            pick = pick.in != null && isThere(pick.slot) ? new Pick(What.PART, pick.slot, null) : Pick.FRAME;
        }
        layOut();
        findOptions();
        Fitted there = there();
        boolean graded = pick.what == What.PART && !painting && kind().graded;
        for (Grade each : Grade.values()) {
            grades[each.ordinal()].visible = graded;
        }
        off.visible = pick.what == What.PART && there != null && !painting;
        color.visible = pick.what == What.PART && pick.in == null && there != null && isPainted(there);
        both.visible = pick.what == What.PART && pick.in == null && !painting && Planner.isAtBothEnds(pick.slot.kind)
                && row().slots().size() < PartSlot.of(pick.slot.kind).stream().filter(PlannerScreen::isThere).count();
        less.visible = more.visible = pick.what == What.PART && pick.slot.kind == PartKind.PACK_MODULE && there != null || pick.what == What.FRAME && frame().comesApart();
        less.active = pick.what != What.FRAME || Planner.longer(frame(), plan.build(), -1) != null;
        more.active = pick.what != What.FRAME || Planner.longer(frame(), plan.build(), 1) != null;
        less.setTooltip(Tooltip.create(Component.translatable(pick.what == What.FRAME ? "plan.reikocars.shorter.hint" : "plan.reikocars.less.hint")));
        more.setTooltip(Tooltip.create(Component.translatable(pick.what == What.FRAME ? "plan.reikocars.longer.hint" : "plan.reikocars.more.hint")));
        boolean goes = stats.canRun();
        finish.visible = !goes || Planner.isUndressed(frame(), plan.build());
        finish.setMessage(Component.translatable(goes ? "plan.reikocars.dress" : "plan.reikocars.finish"));
        finish.setTooltip(Tooltip.create(Component.translatable(goes ? "plan.reikocars.dress.hint" : "plan.reikocars.finish.hint")));
    }

    /** Whether paint shows on it. */
    private static boolean isPainted(Fitted fitted) {
        return CustomPartItem.stack(fitted).is(net.minecraft.tags.ItemTags.DYEABLE) || fitted.part().isLight();
    }

    private Planner.Row row() {
        return java.util.Objects.requireNonNull(Planner.row(frame(), plan.build(), pick.slot));
    }

    private static boolean isThere(PartSlot slot) {
        return Planner.isThere(frame(), plan.build(), slot);
    }

    /** One more or less of what's picked: battery modules, or Body Sections in the middle of the frame. */
    private void more(boolean more) {
        Build build = pick.what == What.FRAME ? Planner.longer(frame(), plan.build(), more ? 1 : -1) : Planner.modules(plan.build(), more);
        if (build != null) {
            change(with(build));
        }
    }

    private PartKind kind() {
        return pick.in != null ? pick.in.kind : pick.slot.kind;
    }

    /** What's in the place that's picked. */
    @Nullable
    private Fitted there() {
        return pick.what != What.PART ? null : pick.in == null ? row().in(plan.build()) : plan.build().get(pick.slot).inside().get(pick.in);
    }

    private void choose(Pick to) {
        pick = to;
        painting = false;
        optionScroll = 0.0F;
        refresh();
        Fitted there = there();
        if (there != null && there.part().kind().graded) {
            grade = there.grade();
        }
    }

    private void layOut() {
        lines = new ArrayList<>();
        FrameKind frame = frame();
        Set<PartSlot> wants = Planner.wants(frame, plan.build());
        add(new Line(Pick.FRAME, Component.translatable("plan.reikocars.frame"), null, false, false, 0, LINE));
        add(new Line(Pick.PAINT, Component.translatable("plan.reikocars.paint"), null, false, false, 0, LINE));
        PartKind.Group group = null;
        for (Planner.Row row : Planner.rows(frame, plan.build())) {
            if (row.kind().group != group) {
                group = row.kind().group;
                add(new Line(null, group.displayName(), null, false, false, 0, LINE));
            }
            Fitted fitted = row.in(plan.build());
            boolean wanted = row.slots().stream().anyMatch(wants::contains);
            add(new Line(new Pick(What.PART, row.first(), null), row.name(frame), fitted, wanted, false, 0, LINE));
            if (fitted != null && fitted.part().takesParts() && pick.slot == row.first()) {
                for (PartSlot in : Engines.slots(fitted.part())) {
                    Fitted inner = fitted.inside().get(in);
                    add(new Line(new Pick(What.PART, row.first(), in), in.displayName(), inner, inner == null && in != PartSlot.COVERS, true, 0, LINE));
                }
            }
        }
        linesHeight = lines.isEmpty() ? 0 : lines.getLast().y + LINE;
        scrolls.computeIfPresent(Page.PARTS, (key, at) -> Mth.clamp(at, 0.0F, maxScroll()));
    }

    private void add(Line line) {
        int y = lines.isEmpty() ? 1 : lines.getLast().y + lines.getLast().height;
        lines.add(new Line(line.pick, line.name, line.fitted, line.wanted, line.inside, y, line.height));
    }

    /** What there is to put in the place that's picked: whatever the bench makes, what's there, what they've made themselves and have on them, and what's drawn up already for them to make. */
    private void findOptions() {
        options = new ArrayList<>();
        frames = pick.what == What.FRAME ? ofSide(side(plan.frame())) : List.of();
        if (pick.what != What.PART || painting) {
            return;
        }
        FrameKind frame = frame();
        Set<CustomPart> all = new java.util.LinkedHashSet<>();
        Fitted there = there();
        if (there != null && !makeable.contains(there.part())) {
            all.add(there.part());
        }
        for (ItemStack stack : minecraft.player.getInventory().items) {
            CustomPart part = CustomPartItem.of(stack);
            if (part != null && part.isHandmade() && part.kind() == kind()) {
                all.add(part);
            }
        }
        all.addAll(Planner.ready(frame, plan.build(), kind()));
        CustomParts.of(kind()).stream().filter(makeable::contains).forEach(all::add);
        if (pick.in != null) {
            Fitted engine = plan.build().get(pick.slot);
            Build others = engine.inside().without(pick.in);
            all.removeIf(part -> neverInside(engine.withInside(others), pick.in, part));
        } else {
            List<PartSlot> slots = row().slots();
            all.removeIf(part -> slots.stream().noneMatch(slot -> frame.takes(slot, part) || slot.kind == PartKind.EXTRA_AXLE));
        }
        options.addAll(all);
        optionScroll = Mth.clamp(optionScroll, 0.0F, maxOptionScroll());
    }

    /** Whether {@code part} is for some other sort of engine altogether. */
    private static boolean neverInside(Fitted engine, PartSlot in, CustomPart part) {
        // (On its own block with nothing in the way: what stops it then is what it is.)
        Fitted stock = Engines.stock(engine.part(), Grade.STOCK);
        return !Planner.fitInside(FrameKind.HOIST, Build.EMPTY.with(PartSlot.of(engine.part().kind()).getFirst(), stock), PartSlot.of(engine.part().kind()).getFirst(), in, part, Grade.STOCK).fits()
                && com.reiko.cars.custom.Engines.refusal(stock.withInside(stock.inside().without(in)), in, part) != null;
    }

    /** What'd come of the option {@code option}: a part, or for the frame, a sort of car. */
    private Planner.Try tried(Object option) {
        return tries.computeIfAbsent(option, key -> key instanceof CarType type ? Planner.move(plan.frame(), type, plan.build())
                : pick.in != null ? Planner.fitInside(frame(), plan.build(), pick.slot, pick.in, (CustomPart) key, grade)
                : Planner.fit(frame(), plan.build(), Planner.places(frame(), plan.build(), row(), (CustomPart) key, alike), (CustomPart) key, grade, plan.color()));
    }

    // ---- what the buttons do ----

    private void say(int color, Component... what) {
        said = List.of(what);
        saidAt = Util.getMillis();
        saidColor = color;
    }

    /** Says what had to change besides what was asked for. */
    private void tell(Planner.Try tried) {
        List<Component> out = new ArrayList<>();
        if (!tried.added().isEmpty()) {
            out.add(Component.translatable("plan.reikocars.added", names(tried.added())));
        }
        if (!tried.dropped().isEmpty()) {
            out.add(Component.translatable("plan.reikocars.dropped", names(tried.dropped())));
        }
        say(tried.dropped().isEmpty() ? 0xFFBFE3FF : 0xFFFFC46B, out.toArray(Component[]::new));
    }

    /** "Wire Rims x4, Coolant Tank". */
    static Component names(List<Fitted> parts) {
        Map<CustomPart, Integer> counts = new java.util.LinkedHashMap<>();
        parts.forEach(part -> counts.merge(part.part(), 1, Integer::sum));
        MutableComponent out = Component.empty();
        counts.forEach((part, count) -> {
            if (!out.getSiblings().isEmpty()) {
                out.append(", ");
            }
            out.append(count == 1 ? part.displayName() : part.displayName().copy().append(" x" + count));
        });
        return out;
    }

    private void take(Object option) {
        Planner.Try tried = tried(option);
        if (!tried.fits()) {
            say(0xFFFF9C8F, tried.no());
            return;
        }
        if (option instanceof CarType type) {
            change(new Blueprint(plan.name(), plan.author(), type, tried.build(), plan.color(), plan.livery()));
        } else {
            change(with(tried.build()));
        }
        tell(tried);
    }

    /** Picks how well what goes in is made; and has what's there made that way. */
    private void make(Grade to) {
        grade = to;
        tries.clear();
        Fitted there = there();
        if (there != null) {
            take(there.part());
        }
        refresh();
    }

    private void takeOff() {
        Planner.Try tried = pick.in != null ? Planner.withoutInside(plan.build(), pick.slot, pick.in)
                : Planner.without(frame(), plan.build(), Planner.alike(frame(), plan.build(), row(), alike));
        change(with(tried.build()));
        tell(tried);
    }

    private void finish() {
        Planner.Try tried = stats.canRun() ? Planner.dress(frame(), plan.build(), plan.color()) : Planner.finish(frame(), plan.build());
        change(with(tried.build()));
        tell(tried);
    }

    private void paint(int paint) {
        if (pick.what == What.PAINT) {
            change(new Blueprint(plan.name(), plan.author(), plan.frame(), plan.build().painted(paint), paint, plan.livery()));
            return;
        }
        Build build = plan.build();
        for (PartSlot slot : Planner.alike(frame(), plan.build(), row(), alike)) {
            build = build.has(slot) ? build.with(slot, build.get(slot).withColor(build.part(slot).isLight() ? Paint.rgb(paint) : paint)) : build;
        }
        change(with(build));
    }

    private void copy() {
        minecraft.keyboardHandler.setClipboard(plan.code());
        say(0xFF6BE37A, Component.translatable("gui.reikocars.blueprint.copied"));
    }

    private void paste() {
        Blueprint.Reading reading = Blueprint.read(minecraft.keyboardHandler.getClipboard());
        if (reading.blueprint() != null && reading.blueprint().isTrailer()) {
            say(0xFFFF9C8F, Component.translatable("plan.reikocars.no_trailers"));
            return;
        }
        if (reading.blueprint() != null) {
            begin(card(reading.blueprint(), false));
        }
        if (reading.problem() != null) {
            say(0xFFFF9C8F, reading.problem());
        }
    }

    private void draw() {
        PacketDistributor.sendToServer(new PlanPayload(over == null ? PlanPayload.DRAW : over == InteractionHand.MAIN_HAND ? PlanPayload.MAIN_HAND : PlanPayload.OFF_HAND, plan.code()));
        say(0xFF6BE37A, Component.translatable("plan.reikocars.drawn"));
    }

    private boolean hasBlank() {
        return over != null || minecraft.player.hasInfiniteMaterials() || minecraft.player.getInventory().items.stream().anyMatch(BlueprintItem::isBlank) || BlueprintItem.isBlank(minecraft.player.getOffhandItem());
    }

    /** Counts up what's on the car and what's in the player's pockets. */
    private void count() {
        CustomCar car = ShoppingList.carFor(plan, minecraft.player);
        list = ShoppingList.of(plan, car, minecraft.player.getInventory().items).unfinishedFirst();
        needed = list.materials(recipes);
        draw.active = hasBlank();
        draw.setTooltip(Tooltip.create(Component.translatable(draw.active ? over != null ? "plan.reikocars.redraw.hint" : "plan.reikocars.draw.hint" : "plan.reikocars.draw.none")));
        scrolls.put(Page.LIST, Mth.clamp(scroll(), 0.0F, maxScroll()));
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0 && page == Page.LIST && plan != null) {
            count();
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        keep();
        super.removed();
    }

    // ---- drawing ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft.level == null) {
            return;
        }
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        CustomCarCard.panel(graphics, left, top, across, down);
        point(mouseX, mouseY);
        switch (page) {
            case START -> drawCards(graphics, mouseX, mouseY);
            case PARTS -> {
                drawLines(graphics, mouseX, mouseY);
                drawPicture(graphics, pickX(), top + TOP, figuresX() - 5 - pickX(), pickY() - 5 - top - TOP);
                drawFigures(graphics, figuresX(), top + TOP);
                drawOptions(graphics, mouseX, mouseY);
            }
            case LIST -> {
                drawPicture(graphics, left + 8, top + TOP, across / 2 - 14, down - TOP - 58);
                int y = top + down - 53;
                graphics.drawString(font, fit(Component.translatable("plan.reikocars.sum", figures.get(0).text(), figures.get(1).text(), figures.get(2).text()), across / 2 - 14), left + 8, y, LABEL, false);
                graphics.drawString(font, fit(Component.translatable("plan.reikocars.costs", figures.getLast().text(), stats.letter()), across / 2 - 14), left + 8, y + 11, LABEL, false);
                drawList(graphics);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        ring(graphics, pages[page.ordinal()]);
        if (page == Page.START) {
            ring(graphics, shelves[shelf.ordinal()]);
            if (kinds.length > 0) {
                ring(graphics, kinds[bare ? 1 : 0]);
            }
            Card card = cardAt(mouseX, mouseY);
            if (card != null) {
                List<Component> about = new ArrayList<>(List.of(card.name.copy()));
                BuildStats stats = card.plan.stats();
                stats.lines().stream().limit(3).forEach(line -> about.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
                if (card.kept) {
                    about.add(Component.translatable("plan.reikocars.forget").withStyle(ChatFormatting.DARK_GRAY));
                }
                graphics.renderComponentTooltip(font, about, mouseX, mouseY);
            }
        } else if (page == Page.LIST) {
            ring(graphics, kinds[materials ? 1 : 0]);
            listTooltip(graphics, mouseX, mouseY);
        } else {
            if (grades[0].visible) {
                ring(graphics, grades[grade.ordinal()]);
            }
            if (both.visible && alike) {
                ring(graphics, both);
            }
            if (color.visible && painting) {
                ring(graphics, color);
            }
            if (undressed) {
                ring(graphics, body);
            }
            if (hasShiftDown() && pointed instanceof CustomPart part) {
                graphics.renderTooltip(font, stack(part), mouseX, mouseY);
            }
            if (pointed instanceof Integer paint) {
                graphics.renderTooltip(font, Paint.describe(paint), mouseX, mouseY);
            }
            Line line = lineAt(mouseX, mouseY);
            if (line != null && line.pick.what == What.PART) {
                List<Component> about = new ArrayList<>(List.of(line.fitted != null ? line.fitted.part().displayName() : line.name));
                Component why = com.reiko.cars.client.guide.FirstBuildHud.why(line.pick.in != null ? line.pick.in.kind : line.pick.slot.kind);
                if (why != null) {
                    about.add(why.copy().withStyle(ChatFormatting.GRAY));
                }
                graphics.renderTooltip(font, about.stream().flatMap(each -> font.split(each, 180).stream()).toList(), mouseX, mouseY);
            }
        }
    }

    private static void ring(GuiGraphics graphics, Button button) {
        graphics.renderOutline(button.getX(), button.getY(), button.getWidth(), button.getHeight(), GOLD);
    }

    /** Sees what's pointed at, of what could be put on. */
    private void point(int mouseX, int mouseY) {
        Object now = held != null && page == Page.PARTS ? held : page == Page.PARTS ? optionAt(mouseX, mouseY) : null;
        if (now != pointed) {
            pointed = now;
            since = Util.getMillis();
        }
    }

    /** What the car's like with what's pointed at on it, once that's been pointed at for a moment; or null. */
    @Nullable
    private Planner.Try trying() {
        if (pointed == null || pointed instanceof Integer || held == null && Util.getMillis() - since < WAIT) {
            return null;
        }
        Planner.Try tried = tried(pointed);
        return tried.fits() ? tried : null;
    }

    private Blueprint shown(@Nullable Planner.Try tried) {
        return tried == null ? plan : pointed instanceof CarType type ? new Blueprint(plan.name(), plan.author(), type, tried.build(), plan.color(), plan.livery()) : with(tried.build());
    }

    private static void sunken(GuiGraphics graphics, int x, int y, int width, int height, int fill) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF373737);
        graphics.fill(x, y, x + width + 1, y + height + 1, 0xFFFFFFFF);
        graphics.fill(x, y, x + width, y + height, fill);
    }

    /** The car on blue paper, ruled in squares. */
    private void drawPicture(GuiGraphics graphics, int x, int y, int width, int height) {
        sunken(graphics, x, y, width, height, PAPER);
        for (int at = 6; at < width; at += 8) {
            graphics.fill(x + at, y, x + at + 1, y + height, (at - 6) % 32 == 0 ? HEAVY : RULED);
        }
        for (int at = 6; at < height; at += 8) {
            graphics.fill(x, y + at, x + width, y + at + 1, (at - 6) % 32 == 0 ? HEAVY : RULED);
        }
        Planner.Try tried = page == Page.PARTS ? trying() : null;
        Blueprint shown = shown(tried);
        Build build = undressed && page == Page.PARTS ? undress(shown.build()) : shown.build();
        PlanPicture.View view = view(x, y, width, height);
        graphics.enableScissor(x, y, x + width, y + height);
        PlanPicture.draw(graphics, shown, build, view);
        if (page == Page.PARTS && pick.what == What.PART) {
            double beat = 0.5 + 0.5 * Math.sin(Util.getMillis() / 260.0);
            boolean there = pick.in != null || row().in(shown.build()) != null;
            int argb = (int) (there ? 14 + 22 * beat : 34 + 40 * beat) << 24 | (tried != null ? 0x59FF8C : there ? 0xFFD257 : 0x7FC4FF);
            FrameKind frame = Planner.frame(shown.frame(), shown.build());
            Blueprint on = shown;
            Planner.Row marked = pick.slot != null && frame.has(pick.slot) ? Planner.row(frame, shown.build(), pick.slot) : null;
            if (marked != null) {
                PlanPicture.mark(graphics, shown, build, marked.slots(),
                        slot -> on.build().has(slot) ? on.build().get(slot) : Planner.everyday(frame, on.build(), slot), argb, view);
            }
        }
        graphics.disableScissor();
        drawSaid(graphics, x, y, width, height, tried);
    }

    /** Without its body, to get a look at what's under it. */
    private static Build undress(Build build) {
        for (PartSlot slot : List.copyOf(build.slots())) {
            if (slot.kind.group == PartKind.Group.EXTERIOR && slot != PartSlot.ROLL_CAGE) {
                build = build.without(slot);
            }
        }
        return build;
    }

    private PlanPicture.View view(int x, int y, int width, int height) {
        return new PlanPicture.View(x + width / 2.0F + panX, y + height / 2.0F + panY, Math.min(width * 0.8F, height * 1.55F) * zoom, yaw, pitch);
    }

    /** Along the bottom of the picture: what's pointed at, or what the last button did. */
    private void drawSaid(GuiGraphics graphics, int x, int y, int width, int height, @Nullable Planner.Try tried) {
        List<FormattedCharSequence> out = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        if (page == Page.PARTS && pointed != null && !(pointed instanceof Integer)) {
            Planner.Try now = tries.get(pointed);
            Component name = pointed instanceof CustomPart part ? Planner.name(plan.build(), part) : Component.translatable("item.reikocars." + ((CarType) pointed).id());
            add(out, colors, name, 0xFFFFFFFF, width);
            if (pointed instanceof CustomPart part && height > 90) {
                add(out, colors, part.about(), 0xFFB9CDE6, width);
            }
            if (now != null && !now.fits()) {
                add(out, colors, now.no(), 0xFFFF9C8F, width);
            } else if (now != null && !now.dropped().isEmpty()) {
                add(out, colors, Component.translatable("plan.reikocars.drops", names(now.dropped())), 0xFFFFC46B, width);
            }
            if (now != null && !now.added().isEmpty()) {
                add(out, colors, Component.translatable("plan.reikocars.adds", names(now.added())), 0xFFBFE3FF, width);
            }
        } else if (Util.getMillis() - saidAt < SAID) {
            said.forEach(line -> add(out, colors, line, saidColor, width));
        }
        if (out.isEmpty()) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 420.0F); // over the car, however near it comes
        int most = Math.min(out.size(), Math.max(2, (height - 20) / 9));
        int from = y + height - 3 - most * 9;
        graphics.fill(x, from - 2, x + width, y + height, 0xD8101820);
        for (int i = 0; i < most; i++) {
            graphics.drawString(font, out.get(i), x + 3, from + i * 9, colors.get(i), false);
        }
        graphics.pose().popPose();
    }

    private void add(List<FormattedCharSequence> out, List<Integer> colors, Component text, int color, int width) {
        for (FormattedCharSequence line : font.split(text, width - 6)) {
            out.add(line);
            colors.add(color);
        }
    }

    /** What it all comes to; and what it'd come to, with what's pointed at. */
    private void drawFigures(GuiGraphics graphics, int x, int y) {
        Planner.Try tried = trying();
        if (tried != null && triedFor != tried) {
            Blueprint shown = shown(tried);
            triedFigures = Figure.of(shown, shown.stats());
            triedFor = tried;
        }
        BuildStats now = tried == null ? stats : shown(tried).stats();
        String letter = now.letter();
        graphics.fill(x, y, x + 20, y + 20, 0xFF2B2F36);
        graphics.pose().pushPose();
        graphics.pose().translate(x + 10.5F - font.width(letter), y + 2.5F, 0.0F);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);
        graphics.drawString(font, letter, 0, 0, tried != null && now.score != stats.score ? now.score > stats.score ? 0xFF6BE37A : 0xFFFF7A6B : GOLD, false);
        graphics.pose().popPose();
        Component state = now.canRun() ? Component.translatable(now.score > 0 ? "plan.reikocars.goes" : "plan.reikocars.goes_not") : BuildStats.message(now.problems);
        List<FormattedCharSequence> words = font.split(state, figureWidth - 24);
        for (int i = 0; i < Math.min(2, words.size()); i++) {
            graphics.drawString(font, words.get(i), x + 24, y + (words.size() == 1 ? 6 : 1) + i * 10, now.canRun() ? GREEN : RED, false);
        }
        y += 23;
        List<Figure> after = tried == null ? figures : triedFigures;
        int bottom = pickY() - (finish.visible ? 21 : 4);
        for (Figure figure : after) {
            if (y + FIGURE > bottom) {
                break;
            }
            Figure before = figures.stream().filter(other -> other.id().equals(figure.id())).findFirst().orElse(figure);
            int against = figure.against(before);
            int wide = figureWidth;
            int was = Math.round(wide * before.share());
            int is = Math.round(wide * figure.share());
            graphics.fill(x, y, x + wide, y + FIGURE - 1, 0xFFB4B4B4);
            if (figure.better() != 0) {
                graphics.fill(x, y, x + Math.min(was, is), y + FIGURE - 1, 0xFF9FB6D0);
                graphics.fill(x + Math.min(was, is), y, x + Math.max(was, is), y + FIGURE - 1, against > 0 ? 0xFF8FCB93 : 0xFFE09A92);
            }
            Component text = figure.text();
            int color = against > 0 ? GREEN : against < 0 ? RED : 0xFF202020;
            int end = x + wide - 2 - font.width(text);
            graphics.drawString(font, text, end, y + 1, color, false);
            graphics.drawString(font, figure.label(), x + 2, y + 1, LABEL, false);
            Component changed = tried == null ? null : figure.change(before);
            Component change = changed == null ? null : Component.literal("(").append(changed).append(")");
            if (change != null && x + 2 + font.width(figure.label()) + 4 + font.width(change) + 4 < end) {
                graphics.drawString(font, change, end - 4 - font.width(change), y + 1, color, false);
            }
            y += FIGURE;
        }
    }

    private void drawLines(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = left + 8;
        int y0 = top + TOP;
        int high = down - TOP - 8;
        sunken(graphics, x, y0, listWidth, high, 0xFFB4B4B4);
        graphics.enableScissor(x, y0, x + listWidth, y0 + high);
        Line at = lineAt(mouseX, mouseY);
        for (Line line : lines) {
            int y = y0 + line.y - (int) scroll();
            if (y + LINE < y0 || y > y0 + high) {
                continue;
            }
            if (line.pick == null) {
                graphics.fill(x, y, x + listWidth, y + LINE, 0xFF8D949E);
                graphics.drawString(font, fit(line.name, listWidth - 6), x + 3, y + 3, 0xFFFFFFFF, false);
                continue;
            }
            if (line.pick.equals(pick)) {
                graphics.fill(x, y, x + listWidth, y + LINE, 0xFFF3DFA6);
            } else if (line == at) {
                graphics.fill(x, y, x + listWidth, y + LINE, 0xFFCDD6E0);
            }
            int from = x + (line.inside ? 9 : 2);
            if (line.pick.what == What.PAINT) {
                graphics.fill(from + 1, y + 2, from + 11, y + 11, 0xFF373737);
                graphics.fill(from + 2, y + 3, from + 10, y + 10, 0xFF000000 | Paint.rgb(plan.color()));
            } else if (line.pick.what == What.FRAME) {
                PlanPicture.icon(graphics, plan.frame(), Build.EMPTY.withWork(plan.build().work()), plan.color(), Livery.PLAIN, from, y, 12);
            } else if (line.fitted != null) {
                small(graphics, stack(line.fitted), from, y + 1);
            } else {
                graphics.renderOutline(from + 2, y + 3, 8, 7, line.wanted ? RED : 0xFF9A9A9A);
            }
            graphics.drawString(font, fit(line.name, x + listWidth - from - 16), from + 14, y + 3, line.wanted ? RED : line.fitted == null && line.pick.what == What.PART ? MUTED : 0xFF202020, false);
        }
        graphics.disableScissor();
        bar(graphics, x + listWidth, y0, high, scroll(), maxScroll());
    }

    /** An item a little smaller than usual. */
    private static void small(GuiGraphics graphics, ItemStack stack, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(0.72F, 0.72F, 0.72F);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
    }

    private static void bar(GuiGraphics graphics, int x, int y, int high, float at, int most) {
        if (most > 0) {
            int length = barLength(high, most);
            int from = y + Math.round((high - length) * at / most);
            graphics.fill(x - 4, y, x, y + high, 0x60303030);
            graphics.fill(x - 4, from, x, from + length, 0xFFF0F0F0);
            graphics.fill(x - 3, from + 1, x, from + length, 0xFFB0B0B0);
        }
    }

    private static int barLength(int high, int most) {
        return Math.max(12, high * high / (high + most));
    }

    private ItemStack stack(CustomPart part) {
        return stacks.computeIfAbsent(part, key -> CustomPartItem.stack(Fitted.tight(key).withColor(key.factoryColor())));
    }

    private ItemStack stack(Fitted fitted) {
        return stack(fitted.part());
    }

    /** What could go in the place that's picked. */
    private void drawOptions(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = pickX();
        int y = pickY();
        Fitted there = there();
        Component what = switch (pick.what) {
            case FRAME -> Component.translatable("plan.reikocars.is", Component.translatable("plan.reikocars.frame"), com.reiko.cars.welding.Welding.frameName(plan.frame(), plan.build()));
            case PAINT -> Component.translatable("plan.reikocars.is", Component.translatable("plan.reikocars.paint"), Paint.describe(plan.color()));
            case PART -> {
                Component place = pick.in != null ? pick.in.displayName() : row().name(frame());
                Component part = there == null ? Component.translatable(Planner.wants(frame(), plan.build()).contains(pick.slot) ? "plan.reikocars.missing" : "plan.reikocars.empty")
                        : there.part().kind().graded && there.grade() != Grade.STOCK ? there.grade().displayName().copy().append(" ").append(there.part().displayName()) : there.part().displayName();
                yield Component.translatable("plan.reikocars.is", place, part);
            }
        };
        graphics.drawString(font, fit(what, left + across - 8 - x), x, y + 2, LABEL, false);
        int y0 = y + 28;
        int high = pickHeight - 28;
        int wide = columns * CELL + 5;
        sunken(graphics, x, y0, wide, high, 0xFFA9A9A9);
        graphics.enableScissor(x, y0, x + wide, y0 + high);
        int count = optionCount();
        long until = System.nanoTime() + 4_000_000L; // (the rest can wait a frame)
        for (int i = 0; i < count; i++) {
            int cx = x + i % columns * CELL;
            int cy = y0 + i / columns * CELL - (int) optionScroll;
            if (cy + CELL < y0 || cy > y0 + high) {
                continue;
            }
            Object option = option(i);
            boolean on = isOn(option);
            boolean over = option.equals(pointed);
            graphics.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, over ? 0xFFD9E4F0 : 0xFF8B8B8B);
            if (option instanceof Integer paint) {
                graphics.fill(cx + 2, cy + 2, cx + CELL - 3, cy + CELL - 3, 0xFF000000 | Paint.rgb(paint));
                if (Paint.finish(paint) != PaintFinish.STANDARD) {
                    graphics.drawString(font, Paint.finish(paint).displayName().getString(1), cx + 6, cy + 5, 0xFFFFFFFF, true);
                }
            } else {
                if (option instanceof CarType type) {
                    PlanPicture.icon(graphics, type, Examples.of(type), Examples.color(type), Livery.PLAIN, cx, cy, 17);
                } else {
                    graphics.renderItem(stack((CustomPart) option), cx, cy);
                }
                if (!tries.containsKey(option) && System.nanoTime() < until) {
                    tried(option);
                }
                Planner.Try tried = tries.get(option);
                graphics.pose().pushPose();
                graphics.pose().translate(0.0F, 0.0F, 180.0F);
                if (tried != null && !tried.fits()) {
                    graphics.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, 0xB08B8B8B);
                } else if (tried != null && !tried.dropped().isEmpty()) {
                    graphics.fill(cx + 13, cy + 1, cx + 16, cy + 4, 0xFF5B3A00);
                    graphics.fill(cx + 14, cy + 2, cx + 15, cy + 3, 0xFFFFB43C);
                }
                graphics.pose().popPose();
            }
            if (on) {
                graphics.renderOutline(cx, cy, CELL - 1, CELL - 1, GOLD);
            }
        }
        graphics.disableScissor();
        bar(graphics, x + wide, y0, high, optionScroll, maxOptionScroll());
    }

    /** Whether it's what's there already. */
    private boolean isOn(Object option) {
        Fitted there = there();
        return option instanceof CarType type ? type == plan.frame() : option instanceof Integer paint ? paint == (pick.what == What.PAINT ? plan.color() : there == null ? -1 : there.color())
                : there != null && there.part().equals(option);
    }

    private boolean isPaints() {
        return pick.what == What.PAINT || painting;
    }

    private int optionCount() {
        return isPaints() ? DyeColor.values().length + PaintFinish.SPRAYED.size() : pick.what == What.FRAME ? frames.size() : options.size();
    }

    /** The colors first, in the finish it has; then the finishes, in the color it has. */
    private Object option(int i) {
        if (isPaints()) {
            int now = pick.what == What.PAINT || there() == null ? plan.color() : there().color();
            return i < DyeColor.values().length ? (Object) Paint.recolored(now, Paint.rgb(DyeColor.byId(i))) : Paint.of(Paint.rgb(now), PaintFinish.SPRAYED.get(i - DyeColor.values().length),
                    PaintFinish.SPRAYED.get(i - DyeColor.values().length).second);
        }
        return pick.what == What.FRAME ? frames.get(i) : options.get(i);
    }

    private void drawCards(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = left + 8;
        int y0 = top + TOP + 17;
        int wide = across - 16;
        int high = down - TOP - 25;
        sunken(graphics, x, y0, wide, high, 0xFFB4B4B4);
        graphics.enableScissor(x, y0, x + wide, y0 + high);
        Card over = cardAt(mouseX, mouseY);
        int row = cardsAcross();
        for (int i = 0; i < cards.size(); i++) {
            int cx = cardX(i);
            int cy = y0 + 2 + i / row * CARD_HEIGHT - (int) scroll();
            if (cy + CARD_HEIGHT < y0 || cy > y0 + high) {
                continue;
            }
            Card card = cards.get(i);
            graphics.fill(cx, cy, cx + CARD - 2, cy + CARD_HEIGHT - 2, card == over ? 0xFF2D66AC : PAPER);
            if (card.standing) {
                graphics.renderOutline(cx, cy, CARD - 2, CARD_HEIGHT - 2, GOLD);
            }
            PlanPicture.icon(graphics, card.plan.frame(), card.plan.build(), card.plan.color(), card.plan.livery(), cx + 9, cy - 4, 44);
            // a word too long for the card is written smaller, not broken in two
            int longest = java.util.Arrays.stream(card.name.getString().split(" ")).mapToInt(font::width).max().orElse(0);
            float size = Math.max(0.6F, Math.min(1.0F, (CARD - 5.0F) / Math.max(1, longest)));
            List<FormattedText> name = font.getSplitter().splitLines(card.name, (int) Math.ceil((CARD - 5) / size), net.minecraft.network.chat.Style.EMPTY);
            for (int line = 0; line < Math.min(2, name.size()); line++) {
                FormattedCharSequence text = net.minecraft.locale.Language.getInstance().getVisualOrder(name.get(line));
                graphics.pose().pushPose();
                graphics.pose().translate(cx + (CARD - 1 - font.width(text) * size) / 2, cy + CARD_HEIGHT - (name.size() == 1 ? 16 : 21) + line * 9 + (1 - size) * 4, 0.0F);
                graphics.pose().scale(size, size, 1.0F);
                graphics.drawString(font, text, 0, 0, 0xFFFFFFFF, false);
                graphics.pose().popPose();
            }
        }
        graphics.disableScissor();
        bar(graphics, x + wide, y0, high, scroll(), maxScroll());
        if (cards.isEmpty()) {
            int y = y0 + 10;
            for (FormattedCharSequence line : font.split(Component.translatable("plan.reikocars.none_yet"), wide - 20)) {
                graphics.drawString(font, line, x + 10, y, LABEL, false);
                y += 10;
            }
        }
        if (Util.getMillis() - saidAt < SAID && !said.isEmpty()) {
            drawSaid(graphics, x, y0, wide, high, null);
        }
    }

    private int cardsAcross() {
        return Math.max(1, (across - 16 - 6) / CARD);
    }

    private int cardX(int i) {
        int row = cardsAcross();
        return left + 8 + (across - 16 - 4 - row * CARD) / 2 + i % row * CARD + 1;
    }

    @Nullable
    private Card cardAt(double mouseX, double mouseY) {
        int y0 = top + TOP + 17;
        if (page != Page.START || mouseY < y0 || mouseY >= top + down - 8) {
            return null;
        }
        for (int i = 0; i < cards.size(); i++) {
            int cy = y0 + 2 + i / cardsAcross() * CARD_HEIGHT - (int) scroll();
            if (mouseX >= cardX(i) && mouseX < cardX(i) + CARD - 2 && mouseY >= cy && mouseY < cy + CARD_HEIGHT - 2) {
                return cards.get(i);
            }
        }
        return null;
    }

    // ---- the shopping list ----

    private int listX() {
        return left + across / 2 + 1;
    }

    private int listY() {
        return top + TOP + 29;
    }

    private int listHigh() {
        return top + down - 8 - listY();
    }

    private int listWide() {
        return across - across / 2 - 9;
    }

    private void drawList(GuiGraphics graphics) {
        int x = listX();
        int y0 = listY();
        int wide = listWide();
        Component how = list.missing() == 0 && list.fitted() == list.needed() ? Component.translatable("gui.reikocars.blueprint.built")
                : materials ? Component.translatable(needed.isEmpty() ? "gui.reikocars.blueprint.all_made" : "gui.reikocars.blueprint.to_make", list.missing())
                : list.fitted() > 0 ? Component.translatable("gui.reikocars.blueprint.on_car", list.fitted(), list.needed())
                : Component.translatable("gui.reikocars.blueprint.with_you", list.needed() - list.missing(), list.needed());
        graphics.drawString(font, fit(how, wide), x, y0 - 12, LABEL, false);
        sunken(graphics, x, y0, wide, listHigh(), 0xFFB4B4B4);
        graphics.enableScissor(x, y0, x + wide, y0 + listHigh());
        for (int i = 0; i < listRows(); i++) {
            int y = y0 + 1 + i * ROW - (int) scroll();
            if (y + ROW < y0 || y > y0 + listHigh()) {
                continue;
            }
            if (i % 2 == 1) {
                graphics.fill(x, y, x + wide, y + ROW, 0xFFBEBEBE);
            }
            if (materials) {
                SizedIngredient material = needed.get(i);
                int have = carried(material);
                ItemStack stack = shown(material);
                drawRow(graphics, x, y, wide, stack, stack.getHoverName(), have >= material.count(), have + "/" + material.count());
            } else {
                ShoppingList.Line line = list.lines().get(i);
                drawRow(graphics, x, y, wide, line.stack(), line.name(), line.missing() == 0, line.needed() - line.missing() + "/" + line.needed());
            }
        }
        graphics.disableScissor();
        bar(graphics, x + wide, y0, listHigh(), scroll(), maxScroll());
    }

    private void drawRow(GuiGraphics graphics, int x, int y, int wide, ItemStack stack, Component name, boolean done, String count) {
        graphics.renderItem(stack, x + 1, y + 1);
        int end = x + wide - 7;
        graphics.drawString(font, count, end - font.width(count), y + 5, done ? GREEN : RED, false);
        end -= font.width(count) + 4;
        graphics.drawString(font, fit(name.copy().withStyle(ChatFormatting.RESET), end - x - 20), x + 20, y + 5, done ? MUTED : 0xFF202020, false);
    }

    private int listRows() {
        return materials ? needed.size() : list.lines().size();
    }

    private int listAt(double mouseX, double mouseY) {
        if (page != Page.LIST || mouseX < listX() || mouseX >= listX() + listWide() - 5 || mouseY < listY() || mouseY >= listY() + listHigh()) {
            return -1;
        }
        int row = (int) ((mouseY - listY() - 1 + (int) scroll()) / ROW);
        return row < listRows() ? row : -1;
    }

    private void listTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        int row = listAt(mouseX, mouseY);
        if (row < 0) {
            return;
        }
        if (materials) {
            SizedIngredient material = needed.get(row);
            int have = carried(material);
            graphics.renderTooltip(font, Component.translatable("gui.reikocars.parts_bench.have", shown(material).getHoverName(), have, material.count())
                    .withStyle(have >= material.count() ? ChatFormatting.GREEN : ChatFormatting.RED), mouseX, mouseY);
            return;
        }
        ShoppingList.Line line = list.lines().get(row);
        List<Component> about = getTooltipFromItem(minecraft, line.stack());
        about.add(Component.translatable("gui.reikocars.blueprint.line", line.needed(), line.fitted(), line.carried(), line.missing())
                .withStyle(line.missing() == 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        if (parent instanceof com.reiko.cars.client.custom.PartsBenchScreen && line.recipeIndex(recipes) >= 0) {
            about.add(Component.translatable("plan.reikocars.to_bench").withStyle(ChatFormatting.DARK_GRAY));
        }
        graphics.renderComponentTooltip(font, about, mouseX, mouseY);
    }

    private int carried(SizedIngredient material) {
        return minecraft.player.getInventory().items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    private static ItemStack shown(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    private FormattedCharSequence fit(Component text, int width) {
        if (font.width(text) <= width) {
            return text.getVisualOrderText();
        }
        return net.minecraft.locale.Language.getInstance().getVisualOrder(FormattedText.composite(font.substrByWidth(text, width - font.width("...")), FormattedText.of("...")));
    }

    // ---- the mouse and the keys ----

    private float scroll() {
        return scrolls.getOrDefault(page, 0.0F);
    }

    private int scrollHigh() {
        return switch (page) {
            case START -> down - TOP - 25;
            case PARTS -> down - TOP - 8;
            case LIST -> listHigh();
        };
    }

    private int maxScroll() {
        int all = switch (page) {
            case START -> Math.ceilDiv(cards.size(), cardsAcross()) * CARD_HEIGHT + 2;
            case PARTS -> linesHeight + 1;
            case LIST -> listRows() * ROW + 2;
        };
        return Math.max(0, all - scrollHigh());
    }

    private int maxOptionScroll() {
        return Math.max(0, Math.ceilDiv(optionCount(), columns) * CELL - (pickHeight - 28));
    }

    private boolean isOverList(double mouseX, double mouseY) {
        return switch (page) {
            case START -> mouseY >= top + TOP + 17;
            case PARTS -> mouseX >= left + 8 && mouseX < left + 8 + listWidth && mouseY >= top + TOP && mouseY < top + down - 8;
            case LIST -> mouseX >= listX() && mouseY >= listY();
        };
    }

    private boolean isOverOptions(double mouseX, double mouseY) {
        return page == Page.PARTS && mouseX >= pickX() && mouseX < pickX() + columns * CELL + 5 && mouseY >= pickY() + 28 && mouseY < pickY() + pickHeight;
    }

    private boolean isOverPicture(double mouseX, double mouseY) {
        return page == Page.PARTS ? mouseX >= pickX() && mouseX < figuresX() - 5 && mouseY >= top + TOP && mouseY < pickY() - 5
                : page == Page.LIST && mouseX >= left + 8 && mouseX < left + across / 2 - 6 && mouseY >= top + TOP && mouseY < top + down - 58;
    }

    @Nullable
    private Line lineAt(double mouseX, double mouseY) {
        if (page != Page.PARTS || !isOverList(mouseX, mouseY) || mouseX >= left + 8 + listWidth - (maxScroll() > 0 ? 5 : 0)) {
            return null;
        }
        double y = mouseY - top - TOP + (int) scroll();
        return lines.stream().filter(line -> line.pick != null && y >= line.y && y < line.y + line.height).findFirst().orElse(null);
    }

    @Nullable
    private Object optionAt(double mouseX, double mouseY) {
        if (!isOverOptions(mouseX, mouseY) || mouseX >= pickX() + columns * CELL) {
            return null;
        }
        int i = (int) (mouseX - pickX()) / CELL + (int) (mouseY - pickY() - 28 + (int) optionScroll) / CELL * columns;
        return i < optionCount() ? option(i) : null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        setFocused(null);
        if (button == 0 && isOverList(mouseX, mouseY) && maxScroll() > 0) {
            int x = page == Page.PARTS ? left + 8 + listWidth : page == Page.LIST ? listX() + listWide() : left + across - 8;
            if (mouseX >= x - 5 && mouseX < x + 1) {
                pulling = 1;
                return true;
            }
        }
        if (button == 0 && isOverOptions(mouseX, mouseY) && mouseX >= pickX() + columns * CELL && maxOptionScroll() > 0) {
            pulling = 2;
            return true;
        }
        Card card = cardAt(mouseX, mouseY);
        if (card != null) {
            if (button == 0) {
                click();
                begin(card);
            } else if (button == 1 && card.kept && hasShiftDown()) {
                click();
                Plans.forget(card.plan);
                rebuildWidgets();
            }
            return true;
        }
        Line line = lineAt(mouseX, mouseY);
        if (line != null) {
            click();
            choose(line.pick);
            return true;
        }
        Object option = page == Page.PARTS ? optionAt(mouseX, mouseY) : null;
        if (option != null) {
            click();
            if (option instanceof Integer paint) {
                paint(paint);
            } else {
                take(option);
            }
            return true;
        }
        int row = listAt(mouseX, mouseY);
        if (row >= 0 && !materials && parent instanceof com.reiko.cars.client.custom.PartsBenchScreen) {
            int recipe = list.lines().get(row).recipeIndex(recipes);
            if (recipe >= 0) {
                click();
                com.reiko.cars.client.custom.PartsBenchScreen.choose(recipes.get(recipe).id(), recipes.get(recipe).value().group(), list.lines().get(row).grade());
                onClose();
            }
            return true;
        }
        if (isOverPicture(mouseX, mouseY)) {
            turning = button == 0;
            panning = button != 0;
            moved = 0.0;
            return true;
        }
        return false;
    }

    /** How far the mouse has gone since it went down on the picture: a click that doesn't turn it picks what it's on. */
    private double moved;

    private void click() {
        minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (turning && moved < 3.0 && page == Page.PARTS && isOverPicture(mouseX, mouseY)) {
            Build build = undressed ? undress(plan.build()) : plan.build();
            PartSlot at = PlanPicture.at(plan, build, view(pickX(), top + TOP, figuresX() - 5 - pickX(), pickY() - 5 - top - TOP), mouseX, mouseY);
            if (at != null && isThere(at)) {
                click();
                choose(new Pick(What.PART, java.util.Objects.requireNonNull(Planner.row(frame(), plan.build(), at)).first(), null));
                reveal();
            }
        }
        turning = panning = false;
        pulling = 0;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        moved += Math.abs(dragX) + Math.abs(dragY);
        if (turning) {
            yaw = Mth.wrapDegrees(yaw - (float) dragX * 1.2F);
            pitch = Mth.clamp(pitch + (float) dragY, -10.0F, 89.0F);
            return true;
        }
        if (panning) {
            panX += (float) dragX;
            panY += (float) dragY;
            return true;
        }
        if (pulling == 1) {
            int from = page == Page.START ? top + TOP + 17 : page == Page.PARTS ? top + TOP : listY();
            scrolls.put(page, pulled(mouseY - from, scrollHigh(), maxScroll()));
            return true;
        }
        if (pulling == 2) {
            optionScroll = pulled(mouseY - pickY() - 28, pickHeight - 28, maxOptionScroll());
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    private static float pulled(double at, int high, int most) {
        int length = barLength(high, most);
        return (float) Mth.clamp((at - length / 2.0) / (high - length) * most, 0.0, most);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isOverPicture(mouseX, mouseY)) {
            zoom = Mth.clamp(zoom * (float) Math.pow(1.15, scrollY), 0.6F, 6.0F);
            if (zoom <= 1.0F) {
                panX = panY = 0.0F;
            }
        } else if (isOverOptions(mouseX, mouseY)) {
            optionScroll = Mth.clamp(optionScroll - (float) scrollY * CELL, 0.0F, maxOptionScroll());
        } else if (isOverList(mouseX, mouseY)) {
            scrolls.put(page, Mth.clamp(scroll() - (float) scrollY * 2 * LINE, 0.0F, maxScroll()));
        } else {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean typing = nameBox != null && nameBox.isFocused();
        if (!typing && plan != null && hasControlDown() && keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_Z) {
            back(hasShiftDown() ? REDO : UNDO, hasShiftDown() ? UNDO : REDO);
            return true;
        }
        if (!typing && plan != null && hasControlDown() && keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_Y) {
            back(REDO, UNDO);
            return true;
        }
        if (!typing && plan != null && isCopy(keyCode)) {
            copy();
            return true;
        }
        if (!typing && isPaste(keyCode)) {
            paste();
            return true;
        }
        if (!typing && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
