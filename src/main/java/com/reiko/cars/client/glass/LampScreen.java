package com.reiko.cars.client.glass;

import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.GlassDesign;
import com.reiko.cars.glass.GlassMenu;
import com.reiko.cars.glass.LampCells;
import com.reiko.cars.glass.LampColor;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.glass.LampPreset;
import com.reiko.cars.glass.LampState;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/** The Lamp Bench's screen: a pair of headlights or taillights drawn up, down to the last little lamp and when that comes on; and then put together by hand. */
public final class LampScreen extends GlassScreen<LampDesign> {
    private static final String[] TABS = {"shape", "lamps", "show"};
    private static final int LAMPS = 1;
    private static final int SHOW = 2;
    private static final int PAINT = 0xB02E26;
    /** What was drawn up last, for whoever comes back to it. */
    private static LampDesign last = LampPreset.HALOS.design;

    private final LensLook look = new LensLook();
    private LampCells.Kind kind = LampCells.Kind.BEAM;
    private boolean filling;
    private int step;

    // The lights, tried out: whether they're on, and which else are.
    private boolean on = true;
    private int switched = -1000;
    /** When they're to go on by themselves, so as to see it. */
    private int next = -1;
    private boolean left;
    private boolean right;
    private int braked = -1;
    private boolean reverse;

    private Button draw;
    private Button fill;
    private Button brake;
    private Button back;

    /** The car they're shown on, once nothing's been changed for a moment: it takes a while to put together. */
    private LampDesign settled;
    private int still;

    public LampScreen(GlassMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, last);
        settled = design;
        kind = design.rear ? LampCells.Kind.TAIL_BRAKE : LampCells.Kind.BEAM;
    }

    @Override
    protected String[] tabNames() {
        return TABS;
    }

    @Override
    @Nullable
    protected LampDesign mine(@Nullable GlassDesign design) {
        return design instanceof LampDesign lamps ? lamps : null;
    }

    private void edit(Consumer<LampDesign.Draft> how) {
        LampDesign.Draft draft = design.draft();
        how.accept(draft);
        change(draft.done());
    }

    @Override
    protected LampDesign withOutline(Outline outline) {
        LampDesign.Draft draft = design.draft();
        draft.cells = design.outline.isValid() && outline.isValid() ? design.cells.spread(design.outline, outline) : design.cells;
        draft.outline = outline;
        return draft.done();
    }

    // ---- what there is to pick ----

    @Override
    protected List<Row> rows() {
        List<Row> out = new ArrayList<>();
        switch (tab) {
            case LAMPS -> {
                out.add(row("lamp", () -> design.lamp.displayName(), by -> edit(d -> d.lamp = next(LampDesign.Lamp.values(), d.lamp, by))));
                for (LampDesign.Lit lit : LampDesign.Lit.values()) {
                    if (lit.goes(design.rear)) {
                        out.add(new Row(lit.displayName(design.rear), () -> design.color(lit).displayName(), by -> edit(d -> d.color(lit, next(LampColor.values(), design.color(lit), by))),
                                say("row.color.hint"), () -> design.color(lit).rgb));
                    }
                }
                out.add(row("lens", () -> design.cut.displayName(), by -> edit(d -> d.cut = next(LampDesign.Cut.values(), d.cut, by))));
                out.add(row("tint", () -> design.tint.displayName(), by -> edit(d -> {
                    d.tint = next(LampColor.values(), d.tint, by);
                    d.strength = Math.max(1, d.strength);
                }), () -> design.tint.rgb));
                out.add(row("strength", () -> much(design.strength, LampDesign.STRONGEST), by -> edit(d -> d.strength += by)));
                out.add(row("smoke", () -> much(design.smoke, LampDesign.DARKEST), by -> edit(d -> d.smoke += by)));
                out.add(row("dome", () -> much(design.bulge, LampDesign.ROUNDEST), by -> edit(d -> d.bulge += by)));
                out.add(row("housing", () -> design.housing.displayName(), by -> edit(d -> d.housing = next(LampDesign.Housing.values(), d.housing, by))));
            }
            case SHOW -> {
                out.add(row("startup", () -> design.startup.displayName(), by -> {
                    edit(d -> d.startup = next(LampDesign.Startup.values(), d.startup, by));
                    replay();
                }));
                out.add(row("speed", () -> say("speed." + design.speed), by -> {
                    edit(d -> d.speed += by);
                    replay();
                }));
                out.add(row("goodbye", () -> say(design.goodbye ? "backward" : "at_once"), by -> {
                    edit(d -> d.goodbye = !d.goodbye);
                    replay();
                }));
                out.add(row("turn", () -> design.turn.displayName(), by -> {
                    edit(d -> d.turn = next(LampDesign.Turn.values(), d.turn, by));
                    left = right = true;
                }));
                if (design.rear) {
                    out.add(row("braking", () -> design.braking.displayName(), by -> {
                        edit(d -> d.braking = next(LampDesign.Braking.values(), d.braking, by));
                        braked = ticks;
                    }));
                }
            }
            default -> {
                out.add(row("end", () -> say(design.rear ? "end.rear" : "end.front"), by -> otherEnd()));
                out.add(row("start", this::presetName, this::preset));
                out.add(shapeRow());
                out.add(cornersRow());
                out.add(row("fit", () -> design.fit.displayName(), by -> edit(d -> d.fit = next(LampDesign.Fit.values(), d.fit, by))));
                out.add(row("count", () -> Component.literal(String.valueOf(design.count)), by -> edit(d -> d.count = Math.floorMod(d.count - 1 + by, LampDesign.MOST) + 1)));
                out.add(row("size", () -> say("percent", design.size * 10), by -> edit(d -> d.size += by)));
                out.add(row("aside", () -> way(design.aside, "in", "out"), by -> edit(d -> d.aside += by)));
                out.add(row("lift", () -> way(design.lift, "down", "up"), by -> edit(d -> d.lift += by)));
                out.add(row("bezel", () -> design.bezel.displayName(), by -> edit(d -> d.bezel = next(LampDesign.Bezel.values(), d.bezel, by))));
            }
        }
        return out;
    }

    private static Component way(int much, String less, String more) {
        return much == 0 ? say("middle") : say(much < 0 ? less : more, Math.abs(much));
    }

    private void otherEnd() {
        change(design.forOtherEnd());
        braked = -1;
        reverse = false;
        refresh();
    }

    @Nullable
    private LampPreset presetNow() {
        return LampPreset.of(design.rear).stream().filter(preset -> preset.design.equals(design)).findFirst().orElse(null);
    }

    private Component presetName() {
        LampPreset now = presetNow();
        return now == null ? say("own") : now.displayName();
    }

    private void preset(int by) {
        List<LampPreset> all = LampPreset.of(design.rear);
        LampPreset now = presetNow();
        change(all.get(now == null ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(all.indexOf(now) + by, all.size())).design);
        corner = -1;
    }

    // ---- the tools ----

    @Override
    protected void addTools(int tab) {
        switch (tab) {
            case LAMPS -> {
                draw = tool(LAMPS, "draw", 0, 36, () -> {
                    filling = false;
                    refresh();
                });
                fill = tool(LAMPS, "bucket", 38, 30, () -> {
                    filling = true;
                    refresh();
                });
                tool(LAMPS, "flip", 70, 34, () -> edit(d -> d.cells = design.cells.mirrored()));
                tool(LAMPS, "clear", 106, 36, () -> edit(d -> d.cells = LampCells.empty(d.fit.cols, d.fit.rows)));
                tool(LAMPS, "undo", 144, 36, this::undo);
            }
            case SHOW -> {
                tool(SHOW, "on", 0, 38, () -> light(!on));
                tool(SHOW, "left", 40, 32, () -> left = !left);
                tool(SHOW, "right", 74, 34, () -> right = !right);
                brake = tool(SHOW, "brake", 110, 36, () -> braked = braked < 0 ? ticks : -1);
                back = tool(SHOW, "back", 148, 32, () -> reverse = !reverse);
            }
            default -> shapeTools();
        }
    }

    @Override
    protected void refresh() {
        super.refresh();
        if (kind != null && !kind.goes(design.rear)) {
            kind = design.rear ? LampCells.Kind.TAIL_BRAKE : LampCells.Kind.BEAM;
        }
        if (back != null) {
            draw.active = filling;
            fill.active = !filling;
            brake.visible &= design.rear;
            back.visible &= design.rear;
        }
        last = design;
    }

    @Override
    public void show(int tab) {
        super.show(tab);
        replay();
    }

    /** Tries out turn signals, brakes and reversing: for pictures. */
    public void tryOut(boolean left, boolean right, boolean brake, boolean reverse) {
        this.left = left;
        this.right = right;
        this.braked = brake ? ticks : -1;
        this.reverse = reverse;
    }

    public void take(LampDesign design) {
        change(design);
    }

    private void light(boolean on) {
        this.on = on;
        switched = ticks;
        next = -1;
    }

    /** Puts them out, and on again in a moment, to see the show they put on. */
    private void replay() {
        boolean fades = on && design.goodbye;
        on = false;
        switched = fades ? ticks : ticks - 1000;
        next = ticks + (fades ? design.takes() : 0) + 8;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (next >= 0 && ticks >= next) {
            light(true);
        }
        still = design == settled || design.equals(settled) ? 0 : still + 1;
        if (still > 5) {
            settled = design;
            still = 0;
        }
    }

    private LampState state(float partialTick) {
        float now = ticks + partialTick;
        boolean calm = LampClock.isCalm();
        if (phase != Phase.DRAWING) {
            LampState off = LampState.OFF;
            return phase == Phase.DONE ? new LampState(true, now - finished, -1.0F, -1.0F, -1.0F, false, false, calm) : off;
        }
        if (tab != SHOW) {
            return LampState.ON;
        }
        float blink = now % 16.0F;
        return new LampState(on, now - switched, left ? blink : -1.0F, right ? blink : -1.0F, braked < 0 ? -1.0F : now - braked, reverse, false, calm);
    }

    // ---- the board ----

    @Nullable
    private int[] cell(float u, float v) {
        int x = Mth.floor(u * design.fit.cols);
        int y = Mth.floor(v * design.fit.rows);
        return design.cells.holds(x, y) && design.outline.holds((x + 0.5F) / design.fit.cols, (y + 0.5F) / design.fit.rows) ? new int[] {x, y} : null;
    }

    @Nullable
    private int[] cellAt(double mouseX, double mouseY) {
        float[] room = room();
        return overBoard(mouseX, mouseY) ? cell((float) (mouseX - room[0]) / room[2], (float) (mouseY - room[1]) / room[3]) : null;
    }

    @Override
    protected boolean press(float u, float v, int button, boolean first) {
        if (tab == 0) {
            return pressShape(u, v, button, first);
        }
        int[] cell = cell(u, v);
        if (tab == SHOW && design.startup != LampDesign.Startup.OWN_ORDER) {
            if (first) {
                replay();
            }
            return first;
        }
        if (first) {
            remember();
        }
        if (cell == null) {
            return true;
        }
        LampCells cells = design.cells;
        if (tab == SHOW) {
            if (button == 1) {
                step = cells.step(cell[0], cell[1]);
            } else {
                cells = cells.with(cell[0], cell[1], step);
            }
        } else {
            LampCells.Kind put = button == 1 ? LampCells.Kind.NONE : kind;
            cells = filling && button == 0 ? first ? cells.filled(cell[0], cell[1], put, design.outline) : cells : cells.with(cell[0], cell[1], put);
        }
        if (cells != design.cells) {
            LampDesign.Draft draft = design.draft();
            draft.cells = cells;
            design = draft.done();
        }
        return true;
    }

    @Override
    protected void released() {
        if (tab == SHOW && design.startup == LampDesign.Startup.OWN_ORDER) {
            replay();
        }
    }

    private List<LampCells.Kind> kinds() {
        return Arrays.stream(LampCells.Kind.values()).filter(kind -> kind.goes(design.rear)).toList();
    }

    private boolean picksSteps() {
        return tab == SHOW && design.startup == LampDesign.Startup.OWN_ORDER;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int chip = tab == LAMPS ? chipAt(mouseX, mouseY, 12, kinds().size()) : picksSteps() ? chipAt(mouseX, mouseY, 11, LampCells.STEPS) : -1;
        if (chip >= 0) {
            if (tab == LAMPS) {
                kind = kinds().get(chip);
            } else {
                step = chip;
            }
            click();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void drawGlass(GuiGraphics graphics, float x, float y, float width, float height, float partialTick) {
        look.draw(graphics, design, state(partialTick), PAINT, new float[] {x, y, width, height});
    }

    @Override
    protected void drawBoard(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float[] room = room();
        boolean painting = tab == LAMPS || picksSteps() && overBoard(mouseX, mouseY);
        if (!design.outline.isValid()) {
            drawCorners(graphics, mouseX, mouseY);
        } else if (painting) {
            look.plan(graphics, design, tab == SHOW, cellAt(mouseX, mouseY), room);
        } else {
            look.draw(graphics, design, state(partialTick), PAINT, room);
            if (tab == 0) {
                drawCorners(graphics, mouseX, mouseY);
            }
        }
        if (tab == LAMPS) {
            List<LampCells.Kind> kinds = kinds();
            graphics.disableScissor();
            for (int i = 0; i < kinds.size(); i++) {
                int[] colors = LensLook.plan(kinds.get(i), design.rear);
                chip(graphics, i, 12, colors[0], kinds.get(i) == kind);
                int x = leftPos + BOARD_X + i * 12;
                graphics.fill(x + 4, topPos + CHIPS_Y + 4, x + 8, topPos + CHIPS_Y + 8, 0xFF000000 | colors[1]);
            }
            int x = kinds.size() * 12 + 4;
            graphics.drawString(font, fit(kind.displayName(design.rear), BOARD_WIDTH - x), leftPos + BOARD_X + x, topPos + CHIPS_Y + 2, LABEL_COLOR, false);
            graphics.enableScissor(leftPos + BOARD_X, topPos + BOARD_Y, leftPos + BOARD_X + BOARD_WIDTH, topPos + BOARD_Y + BOARD_HEIGHT);
        } else if (picksSteps()) {
            graphics.disableScissor();
            for (int i = 0; i < LampCells.STEPS; i++) {
                chip(graphics, i, 11, LensLook.step(i), i == step);
            }
            graphics.enableScissor(leftPos + BOARD_X, topPos + BOARD_Y, leftPos + BOARD_X + BOARD_WIDTH, topPos + BOARD_Y + BOARD_HEIGHT);
        }
    }

    @Override
    protected void hover(GuiGraphics graphics, int mouseX, int mouseY) {
        List<LampCells.Kind> kinds = kinds();
        int chip = tab == LAMPS ? chipAt(mouseX, mouseY, 12, kinds.size()) : -1;
        int[] cell = tab == LAMPS ? cellAt(mouseX, mouseY) : null;
        if (chip >= 0) {
            LampCells.Kind on = kinds.get(chip);
            List<net.minecraft.util.FormattedCharSequence> lines = new ArrayList<>(font.split(on.displayName(design.rear), 180));
            String key = on == LampCells.Kind.RUNNING && design.rear ? "tail" : on.name().toLowerCase(java.util.Locale.ROOT);
            lines.addAll(font.split(Component.translatable("lamps.reikocars.kind." + key + ".hint").withStyle(net.minecraft.ChatFormatting.GRAY), 180));
            graphics.renderTooltip(font, lines, mouseX, mouseY);
        } else if (cell != null && !isDragging()) {
            LampCells.Kind on = design.cells.kind(cell[0], cell[1]);
            if (on != LampCells.Kind.NONE) {
                graphics.renderTooltip(font, on.displayName(design.rear), mouseX, mouseY);
            }
        } else if (picksSteps() && chipAt(mouseX, mouseY, 11, LampCells.STEPS) >= 0) {
            graphics.renderTooltip(font, say("step", chipAt(mouseX, mouseY, 11, LampCells.STEPS) + 1, LampCells.STEPS), mouseX, mouseY);
        }
    }

    // ---- how it'll look ----

    @Override
    protected void drawPreview(GuiGraphics graphics, float cx, float cy, float width, float height, float partialTick) {
        if (!settled.isWhole()) {
            return;
        }
        CustomPart part = CustomParts.get(settled.part()).with(settled);
        if (tab == SHOW) {
            PartSlot slot = settled.rear ? PartSlot.TAILLIGHTS : PartSlot.HEADLIGHTS;
            Build build = car().with(slot, Fitted.tight(part).withColor(PAINT));
            float turn = 14.0F * Mth.sin((ticks + partialTick) * 0.03F);
            PartPreview.lit(state(partialTick), () -> PartPreview.draw(graphics, CarType.SPORT_FRAME, build, PAINT, Livery.PLAIN, cx, cy, Math.min(width * 0.95F, height * 1.4F),
                    (settled.rear ? 25.0F : 205.0F) + turn));
        } else {
            PartPreview.lit(LampState.ON, () -> PartPreview.drawAcross(graphics, part, PAINT, cx, cy, width - 12.0F, height - 6.0F, settled.rear ? 0.0F : 180.0F));
        }
    }

    private Build example;

    private Build car() {
        if (example == null) {
            example = Examples.of(CarType.SPORT_FRAME);
        }
        return example;
    }
}
