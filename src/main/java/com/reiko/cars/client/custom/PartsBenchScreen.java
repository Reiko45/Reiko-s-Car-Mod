package com.reiko.cars.client.custom;

import com.reiko.cars.car.CarItem;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomTrailerItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.tuning.Livery;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * The Parts Bench screen: every frame and part of a custom car, by page and by kind, down the left. The one that's picked turns on
 * its stand on the right, over what it does, how well it's to be made, and what that takes; the buttons make it. With a blueprint
 * on them, a player gets a page more: what's still to be made for it.
 */
public final class PartsBenchScreen extends ShopScreenBase<PartsBenchMenu> {
    private static final int WIDTH = 316;
    private static final int HEIGHT = 232;
    private static final int LIST_X = 8;
    /** The groups' tabs, in so many rows. */
    private static final int TABS_Y = 18;
    private static final int TAB_ROW = 13;
    private static final int TAB_ROWS = 4;
    /** What a tab needs besides its name's width, for the name to stand still. */
    private static final int TAB_EDGE = 5;
    private static final int LIST_Y = TABS_Y + TAB_ROWS * TAB_ROW + 5;
    private static final int LIST_BOTTOM = HEIGHT - 9;
    private static final int COLUMNS = 5;
    private static final int CELL = 20;
    private static final int HEADER = 12;
    private static final int LIST_WIDTH = COLUMNS * CELL + 2;
    private static final int RIGHT_X = LIST_X + LIST_WIDTH + 13;
    private static final int RIGHT_WIDTH = WIDTH - 9 - RIGHT_X;
    private static final int PREVIEW_BOTTOM = LIST_Y + 46;
    private static final int GRADES_Y = PREVIEW_BOTTOM + 15;
    private static final int MATERIALS_Y = HEIGHT - 46;
    private static final int GOLD = 0xFFFFC83D;

    // What was picked last, for the next time it's opened.
    /** The pages for cars, the ones for motorcycles, the ones for off-road toys, and the ones for tractors and what they pull. */
    private static final List<PartKind.Group> CAR_PAGES = List.of(PartKind.Group.FRAMES, PartKind.Group.MECHANICAL, PartKind.Group.ENGINE, PartKind.Group.FUEL, PartKind.Group.TURBO, PartKind.Group.BLOWER, PartKind.Group.NITROUS, PartKind.Group.COOLING, PartKind.Group.GEARS, PartKind.Group.WHEELS,
            PartKind.Group.EXTERIOR, PartKind.Group.INTERIOR, PartKind.Group.TRAILER, PartKind.Group.ADDONS, PartKind.Group.WILD, PartKind.Group.WIRING,
            PartKind.Group.EMERGENCY, PartKind.Group.ELECTRIC, PartKind.Group.CAMPER, PartKind.Group.SECURITY, PartKind.Group.ASSISTS, PartKind.Group.EXPEDITION, PartKind.Group.WORKSHOP);
    private static final List<PartKind.Group> BIKE_PAGES = List.of(PartKind.Group.FRAMES, PartKind.Group.BIKE, PartKind.Group.ENGINE, PartKind.Group.BIKE_BODY);
    private static final List<PartKind.Group> TOY_PAGES = List.of(PartKind.Group.FRAMES, PartKind.Group.TOY, PartKind.Group.ENGINE, PartKind.Group.TOY_WHEELS, PartKind.Group.TOY_BODY);
    private static final List<PartKind.Group> FARM_PAGES = List.of(PartKind.Group.FRAMES, PartKind.Group.FARM, PartKind.Group.FARM_BODY, PartKind.Group.FARM_TOOLS, PartKind.Group.IMPLEMENT);

    private static PartKind.Group group = PartKind.Group.FRAMES;
    /** Which of those it's showing. */
    private static PartRecipe.Side side = PartRecipe.Side.CARS;
    @Nullable
    private static ResourceLocation picked;
    private static Grade grade = Grade.STOCK;
    private static float scroll;
    /** Whether it's at the blueprint's page, instead of {@link #group}'s. */
    private static boolean planned;

    /** One of the things to make: a recipe's number in the menu's list, and on the blueprint's page, what that wants of it. */
    private record Cell(int recipe, @Nullable ShoppingList.Line wanted) {
        Grade grade() {
            return wanted == null ? Grade.STOCK : wanted.grade();
        }
    }

    /** A line of the list: a kind's name, or a row of up to {@link #COLUMNS} things. */
    private record Row(@Nullable Component header, List<Cell> cells, int y) {
    }

    private List<Row> rows = List.of();
    private int listHeight;
    private Button[] tabs = new Button[0];
    private Button[] sorts = new Button[0];
    private final Button[] grades = new Button[Grade.values().length];
    private Button make;
    private Button makeSet;
    private Button blank;
    private Button plan;
    private Set<Cell> affordable = Set.of();
    /** The blueprint the player has on them, or null. */
    @Nullable
    private Blueprint blueprint;
    private int ticks;
    private Button first;
    /** Whether it's been laid out once: what's shown when it opens isn't shown again when the window changes size. */
    private boolean opened;
    private float yaw = 215.0F;
    private long lastFrame = Util.getMillis();
    private boolean draggingPart;
    private boolean draggingBar;

    public PartsBenchScreen(PartsBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    /** Shows {@code recipe}, made to {@code how}, the next time the bench is opened or gone back to. */
    public static void choose(ResourceLocation recipe, PartKind.Group page, Grade how) {
        picked = recipe;
        group = page;
        grade = how;
        scroll = -1.0F;
        planned = false;
    }

    /** Shows what's still to be made for the blueprint the player's carrying, the next time the bench is opened. */
    public static void choosePlan() {
        planned = true;
        scroll = 0.0F;
    }

    @Override
    protected void init() {
        super.init();
        if (index() >= 0 && !isOn(group, recipe(index()))) {
            side = recipe(index()).side(); // (what's made for motorcycles is on a toy's pages too, if it goes on those)
        }
        // Cars' pages in rows, and the others', of which there are only a few, in one that's taller.
        List<PartKind.Group> pages = pages();
        tabs = new Button[pages.size()];
        if (side != PartRecipe.Side.CARS) {
            addTabRow(pages, 0, tabs.length, TABS_Y + (TAB_ROWS - 2) * TAB_ROW / 2, 2 * TAB_ROW - 1);
        } else {
            int[] breaks = evenly(pages);
            for (int row = 0; row < TAB_ROWS; row++) {
                addTabRow(pages, breaks[row], breaks[row + 1], TABS_Y + row * TAB_ROW, TAB_ROW - 1);
            }
        }
        // (Where the title would be: there are four of them, and they say as much.)
        sorts = addTabs(LIST_X, 4, new String[] {"gui.reikocars.parts_bench.cars", "gui.reikocars.parts_bench.motorcycles", "gui.reikocars.parts_bench.toys", "gui.reikocars.parts_bench.tractors"}, i -> {
            if (side.ordinal() != i) {
                side = PartRecipe.Side.values()[i];
                openPage(PartKind.Group.FRAMES);
                rebuildWidgets();
            }
        });
        for (Grade each : Grade.values()) {
            int width = RIGHT_WIDTH / 4;
            grades[each.ordinal()] = addRenderableWidget(Button.builder(each.displayName(), button -> grade = each)
                    .bounds(leftPos + RIGHT_X + each.ordinal() * width, topPos + GRADES_Y, width - 1, 13).build());
        }
        int half = (RIGHT_WIDTH - 4) / 2;
        make = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.make"), button -> make(false))
                .bounds(leftPos + RIGHT_X, topPos + HEIGHT - 26, half, 17).build());
        makeSet = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.make_set", PartsBenchMenu.SET), button -> make(true))
                .bounds(leftPos + RIGHT_X + half + 4, topPos + HEIGHT - 26, half, 17).build());
        blank = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.blank"), button -> makeBlank())
                .bounds(leftPos + RIGHT_X + RIGHT_WIDTH - 48, topPos + HEIGHT - 26, 48, 17).build());
        if (com.reiko.cars.guide.Guide.available()) {
            Button guide = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.guide"), button -> {
                minecraft.player.closeContainer();
                com.reiko.cars.guide.Guide.open("custom/building");
            }).bounds(leftPos + WIDTH - 48, topPos + 4, 40, 12).build());
            guide.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.parts_bench.guide.hint")));
        }
        Button planner = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.planner"), button -> com.reiko.cars.client.plan.PlannerScreen.open(this))
                .bounds(leftPos + WIDTH - 9 - 50, topPos + LIST_Y + 2, 50, 12).build());
        planner.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.parts_bench.planner.hint")));
        first = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.first"), button -> {
            if (makesStep()) {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.FirstBuildPayload(com.reiko.cars.network.FirstBuildPayload.MAKE));
            } else {
                com.reiko.cars.client.guide.FirstBuildScreen.open(this);
            }
        }).bounds(leftPos + RIGHT_X + 3, topPos + LIST_Y + 2, 64, 12).build());
        plan = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.parts_bench.blueprint"), button -> openPlan())
                .bounds(leftPos + WIDTH - 110, topPos + 4, 59, 12).build());
        plan.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.parts_bench.blueprint.hint")));
        blueprint = blueprint(minecraft.player);
        com.reiko.cars.client.guide.FirstBuildHud.look(minecraft.player);
        if (!opened && com.reiko.cars.guide.FirstBuild.of(minecraft.player).isOn()) {
            planned = true;
            scroll = 0.0F;
            picked = null;
        }
        planned &= blueprint != null;
        if (index() < 0 && !menu.recipes().isEmpty()) {
            picked = menu.recipes().getFirst().id();
        }
        layOut();
        if (!opened && planned && com.reiko.cars.guide.FirstBuild.of(minecraft.player).isOn()) {
            pickMissing();
        }
        opened = true;
        if (scroll < 0.0F) {
            // Down to what was asked for.
            int at = index();
            scroll = rows.stream().filter(row -> row.cells.stream().anyMatch(cell -> cell.recipe == at)).findFirst().map(row -> (float) row.y - 30.0F).orElse(0.0F);
        }
        scroll = Mth.clamp(scroll, 0.0F, maxScroll());
        refresh();
    }

    /** Which of {@code groups} each of the rows begins with, and then how many there are, for all the rows to have as much room to spare as can be. */
    private int[] evenly(List<PartKind.Group> groups) {
        int[] upTo = new int[groups.size() + 1];
        for (int i = 0; i < groups.size(); i++) {
            upTo[i + 1] = upTo[i] + font.width(groups.get(i).displayName()) + TAB_EDGE;
        }
        // What it comes to at best (the widest rows counting for the most) to have so many of them in so many rows, and where the last of those begins.
        double[][] worst = new double[TAB_ROWS + 1][groups.size() + 1];
        int[][] last = new int[TAB_ROWS + 1][groups.size() + 1];
        Arrays.fill(worst[0], 1, groups.size() + 1, Double.MAX_VALUE);
        for (int row = 1; row <= TAB_ROWS; row++) {
            for (int to = 0; to <= groups.size(); to++) {
                worst[row][to] = Double.MAX_VALUE;
                for (int from = 0; from <= to; from++) {
                    double wide = worst[row - 1][from] + Math.pow(upTo[to] - upTo[from], 4.0);
                    if (wide < worst[row][to]) {
                        worst[row][to] = wide;
                        last[row][to] = from;
                    }
                }
            }
        }
        int[] best = new int[TAB_ROWS + 1];
        best[TAB_ROWS] = groups.size();
        for (int row = TAB_ROWS; row > 0; row--) {
            best[row - 1] = last[row][best[row]];
        }
        return best;
    }

    /** The tabs of {@code groups} from {@code from} up to {@code to}, side by side, filling the screen's width. */
    private void addTabRow(List<PartKind.Group> groups, int from, int to, int y, int height) {
        int text = 0;
        for (int i = from; i < to; i++) {
            text += font.width(groups.get(i).displayName());
        }
        int count = to - from;
        int spare = WIDTH - 2 * LIST_X + 1 - text;
        int x = LIST_X;
        for (int i = from; i < to; i++) {
            PartKind.Group each = groups.get(i);
            int width = font.width(each.displayName()) + spare * (i - from + 1) / count - spare * (i - from) / count;
            tabs[i] = addRenderableWidget(Button.builder(each.displayName(), button -> openPage(each)).bounds(leftPos + x, topPos + y, width - 1, height).build());
            x += width;
        }
    }

    private static List<PartKind.Group> pages() {
        return switch (side) {
            case CARS -> CAR_PAGES;
            case MOTORCYCLES -> BIKE_PAGES;
            case TOYS -> TOY_PAGES;
            case TRACTORS -> FARM_PAGES;
        };
    }

    /** A row of tabs, each as wide as what's written on it. */
    private Button[] addTabs(int x, int y, String[] names, java.util.function.IntConsumer onPress) {
        return addTabs(x, y, names, java.util.Arrays.stream(names).mapToInt(name -> font.width(Component.translatable(name)) + 6).toArray(), onPress);
    }

    /** Whether {@code recipe} is one that {@code page} shows. */
    private static boolean isOn(PartKind.Group page, PartRecipe recipe) {
        return recipe.page(side) == page;
    }

    private void openPlan() {
        planned = true;
        scroll = 0.0F;
        layOut();
        pickMissing();
        refresh();
    }

    /** Picks the first thing the plan's short of. */
    private void pickMissing() {
        rows.stream().flatMap(row -> row.cells.stream()).filter(cell -> cell.wanted != null && cell.wanted.missing() > 0).findFirst().ifPresent(this::pick);
    }

    /** What they're building: what they're being shown how to, or else what's on the blueprint they have on them. */
    @Nullable
    private static Blueprint blueprint(net.minecraft.world.entity.player.Player player) {
        com.reiko.cars.guide.FirstBuild guide = com.reiko.cars.guide.FirstBuild.of(player);
        return guide.isOn() ? guide.plan() : BlueprintItem.carriedBy(player);
    }

    /** Whether the step they're at is one for here: then there's a button that makes all of it. */
    private static boolean makesStep() {
        com.reiko.cars.guide.BuildSteps.Now now = com.reiko.cars.client.guide.FirstBuildHud.now();
        return now != null && (now.task() == com.reiko.cars.guide.BuildSteps.Task.MAKE || now.task() == com.reiko.cars.guide.BuildSteps.Task.FRAME);
    }

    /** Whether {@code line}'s something that step takes. */
    private static boolean isNow(ShoppingList.Line line) {
        return makesStep() && com.reiko.cars.client.guide.FirstBuildHud.now().needs().stream().anyMatch(need -> !need.met()
                && (line.part() == null ? line.isFrame() && CustomPartItem.of(need.stack()) == null : line.part().equals(CustomPartItem.of(need.stack()))));
    }

    private void pick(Cell cell) {
        picked = menu.recipes().get(cell.recipe).id();
        if (cell.wanted != null && recipe(cell.recipe).isGraded()) {
            grade = cell.grade();
        }
    }

    private void openPage(PartKind.Group page) {
        planned = false;
        group = page;
        scroll = 0.0F;
        layOut();
        // The first one on it.
        for (int i = 0; i < menu.recipes().size(); i++) {
            if (isOn(page, recipe(i))) {
                picked = menu.recipes().get(i).id();
                break;
            }
        }
        refresh();
    }

    private PartRecipe recipe(int index) {
        return menu.recipes().get(index).value();
    }

    private int index() {
        for (int i = 0; i < menu.recipes().size(); i++) {
            if (menu.recipes().get(i).id().equals(picked)) {
                return i;
            }
        }
        return -1;
    }

    /** What it'd be made to: what's picked, for the ones that come in grades. */
    private static Grade grade(PartRecipe recipe) {
        return recipe.isGraded() ? grade : Grade.STOCK;
    }

    /** Works out the list's rows for this page. */
    private void layOut() {
        rows = new ArrayList<>();
        if (planned && blueprint != null) {
            layOutPlan(blueprint);
            return;
        }
        int y = 0;
        PartKind kind = null;
        List<Cell> row = null;
        for (int i = 0; i < menu.recipes().size(); i++) {
            PartRecipe recipe = recipe(i);
            if (!isOn(group, recipe)) {
                continue;
            }
            CustomPart part = CustomPartItem.of(recipe.result(Grade.STOCK));
            if (part != null && part.kind() != kind) {
                kind = part.kind();
                y += row == null ? 0 : CELL;
                rows.add(new Row(side == PartRecipe.Side.TOYS ? kind.toyName() : part.kindName(), List.of(), y));
                y += HEADER;
                row = null;
            }
            if (row == null || row.size() == COLUMNS) {
                y += row == null ? 0 : CELL;
                row = new ArrayList<>();
                rows.add(new Row(null, row, y));
            }
            row.add(new Cell(i, null));
        }
        listHeight = y + (row == null ? 0 : CELL);
    }

    /** The same for the blueprint's page: everything on it, group by group, and what they have already below that. */
    private void layOutPlan(Blueprint blueprint) {
        ShoppingList list = ShoppingList.of(blueprint, ShoppingList.workFor(blueprint, minecraft.player), minecraft.player.getInventory().items);
        rows.add(new Row(blueprint.title(), List.of(), 0));
        rows.add(new Row(Component.translatable(list.missing() == 0 ? "gui.reikocars.parts_bench.all_made" : "gui.reikocars.parts_bench.to_make", list.missing()),
                List.of(), HEADER));
        int y = 2 * HEADER + 2;
        if (makesStep()) { // what the step they're at takes, before the rest
            rows.set(1, new Row(com.reiko.cars.client.guide.FirstBuildHud.now().chapter().displayName(), List.of(), HEADER));
            y = layOutLines(list.lines().stream().filter(line -> line.missing() > 0 && isNow(line)).toList(), y);
            rows.add(new Row(Component.translatable("gui.reikocars.parts_bench.later"), List.of(), y + 2));
            y += HEADER + 2;
        }
        for (PartKind.Group each : PartKind.Group.values()) {
            y = layOutLines(list.lines().stream().filter(line -> line.missing() > 0 && line.group() == each && !isNow(line)).toList(), y);
        }
        List<ShoppingList.Line> had = list.lines().stream().filter(line -> line.missing() == 0).toList();
        if (!had.isEmpty() && list.missing() > 0) {
            rows.add(new Row(Component.translatable("gui.reikocars.parts_bench.had"), List.of(), y + 2));
            y += HEADER + 2;
        }
        listHeight = layOutLines(had, y);
    }

    /** Puts {@code lines} in rows from {@code y} down, and says where they end. */
    private int layOutLines(List<ShoppingList.Line> lines, int y) {
        List<Cell> row = null;
        for (ShoppingList.Line line : lines) {
            int recipe = line.recipeIndex(menu.recipes());
            if (recipe < 0) {
                continue;
            }
            if (row == null || row.size() == COLUMNS) {
                y += row == null ? 0 : CELL;
                row = new ArrayList<>();
                rows.add(new Row(null, row, y));
            }
            row.add(new Cell(recipe, line));
        }
        return row == null ? y : y + CELL + 3;
    }

    private int maxScroll() {
        return Math.max(0, listHeight - (LIST_BOTTOM - LIST_Y - 2));
    }

    private void refresh() {
        affordable = new HashSet<>();
        for (Row row : rows) {
            for (Cell cell : row.cells) {
                PartRecipe recipe = recipe(cell.recipe);
                if (menu.canMake(recipe, cell.wanted == null ? grade(recipe) : cell.grade(), 1)) {
                    affordable.add(cell);
                }
            }
        }
        plan.visible = blueprint != null;
        boolean now = makesStep();
        com.reiko.cars.guide.FirstBuild guide = com.reiko.cars.guide.FirstBuild.of(minecraft.player);
        first.visible = guide.isOn() || guide.built() == 0; // (whoever's built one knows how; the planner walks them through any other)
        first.setMessage(Component.translatable(now ? "gui.reikocars.parts_bench.step" : "gui.reikocars.parts_bench.first"));
        first.setTooltip(Tooltip.create(Component.translatable(now ? "gui.reikocars.parts_bench.step.hint" : "gui.reikocars.parts_bench.first.hint")));
        int index = index();
        PartRecipe recipe = index < 0 ? null : recipe(index);
        boolean graded = recipe != null && recipe.isGraded();
        for (Button button : grades) {
            button.visible = graded;
        }
        make.active = index >= 0 && menu.canMake(recipe, grade(recipe), 1);
        makeSet.active = index >= 0 && menu.canMake(recipe, grade(recipe), PartsBenchMenu.SET);
        Tooltip why = Tooltip.create(Component.translatable("gui.reikocars.parts_bench.short"));
        make.setTooltip(make.active ? null : why);
        makeSet.setTooltip(makeSet.active ? null : why);
        blank.visible = recipe != null && PartsBenchMenu.hasBlank(recipe, grade(recipe));
        blank.active = make.active;
        blank.setTooltip(blank.active ? Tooltip.create(Component.translatable("gui.reikocars.parts_bench.blank.hint", PartsBenchMenu.SET)) : why);
        int wide = (RIGHT_WIDTH - 4 - (blank.visible ? 52 : 0)) / 2;
        make.setWidth(wide);
        makeSet.setWidth(wide);
        makeSet.setX(make.getX() + wide + 4);
    }

    private void make(boolean set) {
        int index = index();
        if (index >= 0) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, PartsBenchMenu.button(index, grade(recipe(index)), set));
        }
    }

    /** Makes a blank to cut by hand, or with shift held, a set of them. */
    private void makeBlank() {
        int index = index();
        if (index >= 0) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, PartsBenchMenu.blankButton(index, grade(recipe(index)), hasShiftDown()));
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (++ticks % 5 == 0) {
            blueprint = blueprint(minecraft.player);
            if (planned) {
                planned = blueprint != null;
                layOut();
                scroll = Mth.clamp(scroll, 0.0F, maxScroll());
            }
        }
        refresh();
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        tooltips(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        drawList(graphics, mouseX, mouseY);
        int index = index();
        if (index >= 0) {
            drawPicked(graphics, recipe(index), mouseX, mouseY);
        }
    }

    private void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    private void drawList(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + LIST_X;
        int y0 = topPos + LIST_Y;
        int y1 = topPos + LIST_BOTTOM;
        sunken(graphics, x, y0, x + LIST_WIDTH, y1, 0xFF9A9A9A);
        Cell hovered = at(mouseX, mouseY);
        int chosen = index();
        graphics.enableScissor(x, y0, x + LIST_WIDTH, y1);
        for (Row row : rows) {
            int y = y0 + 1 + row.y - (int) scroll;
            if (y > y1 || y + CELL < y0) {
                continue;
            }
            if (row.header != null) {
                graphics.drawString(font, fit(row.header, LIST_WIDTH - 4), x + 2, y + 2, 0xFF2B2E33, false);
                continue;
            }
            for (int i = 0; i < row.cells.size(); i++) {
                Cell cell = row.cells.get(i);
                int cx = x + 1 + i * CELL;
                boolean picked = cell.recipe == chosen && (cell.wanted == null || cell.grade() == grade(recipe(chosen)));
                boolean had = cell.wanted != null && cell.wanted.missing() == 0;
                graphics.fill(cx, y, cx + CELL - 1, y + CELL - 1, picked ? GOLD : cell == hovered ? 0xFFFFFFFF : 0xFF6E6E6E);
                graphics.fill(cx + 1, y + 1, cx + CELL - 2, y + CELL - 2, had ? 0xFF7F8A93 : affordable.contains(cell) ? 0xFFA9C6A2 : 0xFFB4B4B4);
                ItemStack stack = recipe(cell.recipe).result(cell.grade());
                graphics.renderItem(stack, cx + 1, y + 1);
                if (had) {
                    BlueprintScreen.tick(graphics, cx + CELL - 9, y + CELL - 9);
                } else if (cell.wanted != null && cell.wanted.missing() > 1) {
                    graphics.renderItemDecorations(font, stack, cx + 1, y + 1, Integer.toString(cell.wanted.missing()));
                }
            }
        }
        graphics.disableScissor();
        // The scroll bar.
        int bar = x + LIST_WIDTH + 3;
        sunken(graphics, bar, y0, bar + 5, y1, 0xFF6E6E6E);
        if (maxScroll() > 0) {
            int length = Math.max(16, (y1 - y0) * (y1 - y0) / listHeight);
            int top = y0 + Math.round((y1 - y0 - length) * scroll / maxScroll());
            graphics.fill(bar, top, bar + 5, top + length, 0xFFF0F0F0);
            graphics.fill(bar + 1, top + 1, bar + 5, top + length, 0xFFB0B0B0);
        }
    }

    private void drawPicked(GuiGraphics graphics, PartRecipe recipe, int mouseX, int mouseY) {
        int x0 = leftPos + RIGHT_X;
        int x1 = x0 + RIGHT_WIDTH;
        int y0 = topPos + LIST_Y;
        int y1 = topPos + PREVIEW_BOTTOM;
        sunken(graphics, x0, y0, x1, y1, 0xFF161D26);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF34465A, 0xFF161D26);
        long now = Util.getMillis();
        if (!draggingPart && !(mouseX >= x0 && mouseX < x1 && mouseY >= y0 && mouseY < y1)) {
            yaw = (yaw + Math.min(0.25F, (now - lastFrame) / 1000.0F) * 30.0F) % 360.0F;
        }
        lastFrame = now;
        Grade grade = grade(recipe);
        ItemStack stack = recipe.result(grade);
        CustomPart part = CustomPartItem.of(stack);
        graphics.enableScissor(x0, y0, x1, y1);
        if (part != null) {
            PartPreview.draw(graphics, part, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, x1 - x0 - 6, y1 - y0 - 6, yaw);
        } else if (stack.getItem() instanceof CarItem car && car.carType().isCustom()) {
            PartPreview.draw(graphics, car.carType(), Build.EMPTY, Fitted.PRIMER, Livery.PLAIN, (x0 + x1) / 2.0F, y0 + (y1 - y0) * 0.36F,
                    (y1 - y0) * 1.73F, yaw);
        } else if (stack.getItem() instanceof CustomTrailerItem trailer) {
            PartPreview.draw(graphics, trailer.trailerType(), Build.EMPTY, Fitted.PRIMER, (x0 + x1) / 2.0F, y0 + (y1 - y0) * 0.5F, (y1 - y0) * 1.73F, yaw);
        } else {
            graphics.renderItem(stack, (x0 + x1) / 2 - 8, (y0 + y1) / 2 - 8);
        }
        graphics.disableScissor();
        graphics.drawString(font, fit(stack.getHoverName().copy().withStyle(ChatFormatting.RESET), RIGHT_WIDTH), x0, y1 + 4, 0xFF202020, false);

        int y = topPos + (recipe.isGraded() ? GRADES_Y + 16 : GRADES_Y);
        if (recipe.isGraded()) {
            Button button = grades[grade.ordinal()];
            graphics.renderOutline(button.getX() - 1, button.getY() - 1, button.getWidth() + 2, button.getHeight() + 2, GOLD);
        }
        List<Component> lines = facts(recipe, grade);
        int room = (topPos + MATERIALS_Y - 3 - y) / 9;
        for (int i = 0; i < Math.min(room, lines.size()); i++) {
            Component line = i == room - 1 && lines.size() > room ? Component.translatable("gui.reikocars.parts_bench.more", lines.size() - i) : lines.get(i);
            graphics.drawString(font, fit(line, RIGHT_WIDTH), x0, y + i * 9, 0xFF40525F, false);
        }

        List<SizedIngredient> materials = recipe.materials(grade);
        for (int i = 0; i < materials.size(); i++) {
            int x = x0 + 1 + i * 18;
            int my = topPos + MATERIALS_Y + 1;
            boolean enough = minecraft.player.hasInfiniteMaterials() || menu.carried(materials.get(i)) >= materials.get(i).count();
            drawSlot(graphics, x, my);
            if (!enough) {
                graphics.fill(x, my, x + 16, my + 16, 0x70D03030);
            }
            ItemStack shown = shown(materials.get(i));
            graphics.renderItem(shown, x, my);
            graphics.renderItemDecorations(font, shown, x, my, Integer.toString(materials.get(i).count()));
        }
    }

    /** What it does, in a few lines. */
    private static List<Component> facts(PartRecipe recipe, Grade grade) {
        ItemStack stack = recipe.result(grade);
        CustomPart part = CustomPartItem.of(stack);
        if (part != null) {
            return PartText.stats(part, grade);
        }
        if (stack.getItem() instanceof CarItem car && car.carType().isCustom()) {
            FrameKind frame = FrameKind.of(car.carType());
            if (frame.toy != null) {
                return List.of(Component.translatable("item.reikocars.frame.seats", frame.seats.size()), Component.translatable("item.reikocars.frame.bay", frame.bay),
                        Component.translatable("item.reikocars.frame.toy." + frame.toy.name().toLowerCase(java.util.Locale.ROOT)));
            }
            if (frame.bike) {
                return List.of(Component.translatable("item.reikocars.frame.seats", frame.seats.size()), Component.translatable("item.reikocars.frame.bay", frame.bay),
                        Component.translatable("item.reikocars.frame.rake", Math.round(frame.rake)),
                        Component.translatable(frame.has(PartSlot.REAR_SUSPENSION) ? "item.reikocars.frame.swingarm" : "item.reikocars.frame.hardtail"));
            }
            return List.of(Component.translatable("item.reikocars.frame.seats", frame.seats.size()), Component.translatable("item.reikocars.frame.bay", frame.bay),
                    Component.translatable("item.reikocars.frame.doors", frame.doors),
                    Component.translatable(frame.rearEngine ? "item.reikocars.frame.engine_back" : "item.reikocars.frame.engine_front"));
        }
        if (stack.getItem() instanceof CustomTrailerItem trailer) {
            TrailerFrame frame = TrailerFrame.of(trailer.trailerType(), com.reiko.cars.custom.CustomCarItem.build(stack));
            if (trailer.trailerType().isImplement()) {
                return List.of(Component.translatable("custom_trailer.reikocars.frame." + trailer.trailerType().id()),
                        Component.translatable(trailer.trailerType().isCarried() ? "custom_trailer.reikocars.frame.arms" : "custom_trailer.reikocars.frame.drawbar"));
            }
            return List.of(Component.translatable("custom_trailer.reikocars.frame.bed", String.format(java.util.Locale.ROOT, "%.1f", (frame.back - frame.front) / 16.0F)),
                    Component.translatable(frame.axles.length == frame.needed ? "custom_trailer.reikocars.frame.axle" : "custom_trailer.reikocars.frame.axles", frame.needed, frame.axles.length),
                    Component.translatable(frame.ball ? "custom_trailer.reikocars.frame.ball" : "custom_trailer.reikocars.frame.fifth"));
        }
        return List.of();
    }

    /** One of the things a material can be, changing now and then. */
    private static ItemStack shown(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        drawSelectedTab(graphics, planned ? plan : tabs[pages().indexOf(group)]);
        drawSelectedTab(graphics, sorts[side.ordinal()]);
    }

    private void tooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        Cell hovered = at(mouseX, mouseY);
        if (hovered != null) {
            graphics.renderTooltip(font, recipe(hovered.recipe).result(hovered.grade()), mouseX, mouseY);
            return;
        }
        int index = index();
        if (index < 0) {
            return;
        }
        PartRecipe recipe = recipe(index);
        int x = mouseX - leftPos - RIGHT_X;
        int y = mouseY - topPos;
        if (x < 0 || x >= RIGHT_WIDTH) {
            return;
        }
        List<SizedIngredient> materials = recipe.materials(grade(recipe));
        if (y >= MATERIALS_Y && y < MATERIALS_Y + 18 && x / 18 < materials.size()) {
            SizedIngredient material = materials.get(x / 18);
            int have = menu.carried(material);
            graphics.renderTooltip(font, Component.translatable("gui.reikocars.parts_bench.have", shown(material).getHoverName(), have, material.count())
                    .withStyle(have >= material.count() ? ChatFormatting.GREEN : ChatFormatting.RED), mouseX, mouseY);
        } else if (y >= LIST_Y && y < PREVIEW_BOTTOM + 14 || y >= GRADES_Y + 14 && y < MATERIALS_Y) {
            if (!draggingPart) {
                graphics.renderTooltip(font, recipe.result(grade(recipe)), mouseX, mouseY);
            }
        }
    }

    // ---- the mouse ----

    /** What's under the mouse in the list, or null. */
    @Nullable
    private Cell at(double mouseX, double mouseY) {
        double x = mouseX - leftPos - LIST_X - 1;
        double y = mouseY - topPos - LIST_Y;
        if (x < 0 || x >= COLUMNS * CELL || y < 0 || y >= LIST_BOTTOM - LIST_Y) {
            return null;
        }
        double at = y - 1 + (int) scroll;
        for (Row row : rows) {
            if (row.header == null && at >= row.y && at < row.y + CELL && (int) (x / CELL) < row.cells.size()) {
                return row.cells.get((int) (x / CELL));
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Cell cell = at(mouseX, mouseY);
        if (cell != null && button == 0) {
            pick(cell);
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            refresh();
            return true;
        }
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (button == 0 && x >= RIGHT_X && x < RIGHT_X + RIGHT_WIDTH && y >= LIST_Y && y < PREVIEW_BOTTOM) {
            draggingPart = true;
            return true;
        }
        if (button == 0 && x >= LIST_X + LIST_WIDTH + 2 && x < LIST_X + LIST_WIDTH + 9 && y >= LIST_Y && y < LIST_BOTTOM) {
            draggingBar = true;
            dragBar(mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void dragBar(double mouseY) {
        double room = LIST_BOTTOM - LIST_Y;
        double length = Math.max(16.0, room * room / Math.max(1, listHeight));
        scroll = (float) Mth.clamp((mouseY - topPos - LIST_Y - length / 2.0) / Math.max(1.0, room - length), 0.0, 1.0) * maxScroll();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingPart) {
            yaw = (float) ((yaw - dragX * 2.0) % 360.0);
            return true;
        }
        if (draggingBar) {
            dragBar(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean dragging = draggingPart || draggingBar;
        draggingPart = false;
        draggingBar = false;
        return dragging || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double x = mouseX - leftPos;
        if (x >= LIST_X && x < LIST_X + LIST_WIDTH + 10 && maxScroll() > 0) {
            scroll = Mth.clamp(scroll - (float) scrollY * CELL, 0.0F, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
