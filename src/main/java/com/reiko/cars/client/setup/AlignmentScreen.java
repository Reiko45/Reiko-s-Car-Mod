package com.reiko.cars.client.setup;

import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.network.AlignmentPayload;
import com.reiko.cars.setup.Alignment;
import com.reiko.cars.setup.AlignmentMenu;
import com.reiko.cars.setup.Handling;
import com.reiko.cars.setup.Knob;
import com.reiko.cars.setup.Knocks;
import com.reiko.cars.setup.Rack;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Alignment Rack's screen: the car from above, with each wheel turned the way it points (a good deal more than it really is, or nobody would see
 * it) and what's set beside it; under that, what else there is to turn; and on the right, what it all comes to on the road, and how the car stands on
 * its tires in a hard corner.
 */
public final class AlignmentScreen extends ShopScreenBase<AlignmentMenu> {
    private static final int WIDTH = 338;
    private static final int HEIGHT = 242;
    private static final int PLAN_X = 8;
    private static final int PLAN_Y = 18;
    private static final int PLAN_WIDTH = 208;
    private static final int PLAN_HEIGHT = 148;
    private static final int MIDDLE = PLAN_X + PLAN_WIDTH / 2;
    private static final int BLOCK = 72;
    private static final int LEFT_X = PLAN_X + 5;
    private static final int RIGHT_BLOCK_X = PLAN_X + PLAN_WIDTH - 5 - BLOCK;
    private static final int[] BLOCK_Y = {PLAN_Y + 5, PLAN_Y + 97};
    private static final int CASTER_Y = PLAN_Y + 59;
    private static final int KNOBS_Y = PLAN_Y + PLAN_HEIGHT + 5;
    private static final int KNOB_HEIGHT = 22;
    private static final int KNOB_WIDTH = 100;
    private static final int SIDE_X = PLAN_X + PLAN_WIDTH + 8;
    private static final int SIDE_WIDTH = WIDTH - 8 - SIDE_X;
    private static final int GAUGE_HEIGHT = 19;
    private static final int PICTURE_Y = PLAN_Y + 6 * GAUGE_HEIGHT + 2;
    private static final int PICTURE_HEIGHT = 46;
    private static final int SURFACE = 0xFF14171C;
    private static final int LINE = 0xFF343A44;
    private static final int INK = 0xFFE8EBEF;
    private static final int MUTED = 0xFF98A1AD;
    private static final int DIM = 0xFF5B6470;
    private static final int GOOD = 0xFF2E8B57;
    private static final int BLUE = 0xFF3987E5;
    private static final int WARN = 0xFFC77700;
    private static final int BAD = 0xFFB3261E;
    private static final int TIRE = 0xFF2B2F36;
    private static final int TIRE_EDGE = 0xFF6B7480;
    /** How much more than it is a wheel's toe is drawn, and its camber. */
    private static final float TOE_DRAWN = 9.0F;

    /** What can be read off it, in the order they're in. */
    private static final String[] GAUGES = {"corner", "balance", "steady", "response", "straight", "wear"};

    /** One thing with a button to turn it down and one to turn it up. */
    private record Row(int action, Button less, Button more) {
    }

    private final List<Row> rows = new ArrayList<>();
    /** The button that's being held down, how long for, and what it does. */
    @Nullable
    private Button holding;
    private int held;
    private Button both;
    private Button factory;
    private Button straighten;
    private boolean together = true;

    public AlignmentScreen(AlignmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        for (int end = 0; end < 2; end++) {
            int rear = end * AlignmentPayload.REAR;
            for (boolean left : new boolean[] {true, false}) {
                int x = left ? LEFT_X : RIGHT_BLOCK_X;
                row((left ? Alignment.What.CAMBER_LEFT : Alignment.What.CAMBER_RIGHT).ordinal() + rear, x, BLOCK_Y[end] + 10, BLOCK);
                row((left ? Alignment.What.TOE_LEFT : Alignment.What.TOE_RIGHT).ordinal() + rear, x, BLOCK_Y[end] + 33, BLOCK);
            }
        }
        row(Alignment.What.CASTER.ordinal(), LEFT_X, CASTER_Y + 10, BLOCK);
        for (Knob knob : Knob.ALL) {
            row(AlignmentPayload.KNOB + knob.ordinal(), knobX(knob), knobY(knob) + 9, KNOB_WIDTH);
        }
        both = addRenderableWidget(Button.builder(Component.empty(), button -> together = !together).bounds(leftPos + RIGHT_BLOCK_X, topPos + CASTER_Y - 1, BLOCK, 14).build());
        straighten = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.alignment.straighten"), button -> send(AlignmentPayload.STRAIGHTEN, 0))
                .bounds(leftPos + RIGHT_BLOCK_X, topPos + CASTER_Y + 15, BLOCK, 14).build());
        straighten.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.alignment.straighten.about")));
        factory = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.alignment.factory"), button -> send(AlignmentPayload.FACTORY, 0))
                .bounds(leftPos + SIDE_X, topPos + HEIGHT - 24, SIDE_WIDTH, 16).build());
        factory.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.alignment.factory.about")));
        refresh();
    }

    private static int knobX(Knob knob) {
        return PLAN_X + knob.ordinal() % 2 * (PLAN_WIDTH - KNOB_WIDTH);
    }

    private static int knobY(Knob knob) {
        return KNOBS_Y + knob.ordinal() / 2 * KNOB_HEIGHT;
    }

    private void row(int action, int x, int y, int width) {
        Button less = addRenderableWidget(Button.builder(Component.literal("-"), button -> nudge(action, -1)).bounds(leftPos + x, topPos + y, 11, 11).build());
        Button more = addRenderableWidget(Button.builder(Component.literal("+"), button -> nudge(action, 1)).bounds(leftPos + x + width - 11, topPos + y, 11, 11).build());
        rows.add(new Row(action, less, more));
    }

    // ---- what it's working on ----

    @Nullable
    private CarEntity car() {
        return minecraft.level != null && menu.carId() >= 0 && minecraft.level.getEntity(menu.carId()) instanceof CarEntity car ? car : null;
    }

    @Nullable
    private Workpiece work() {
        CarEntity car = car();
        return car == null || menu.status() != Rack.Status.READY && menu.status() != Rack.Status.MOVING ? null : Knocks.work(car);
    }

    private static boolean isKnob(int action) {
        return action >= AlignmentPayload.KNOB;
    }

    private static Knob knob(int action) {
        return Knob.ALL.get(action - AlignmentPayload.KNOB);
    }

    private static Alignment.What what(int action) {
        return Alignment.What.ALL[action % AlignmentPayload.REAR];
    }

    private static boolean isFront(int action) {
        return (action & AlignmentPayload.REAR) == 0;
    }

    private static PartSlot slot(int action) {
        return isFront(action) ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION;
    }

    /** Whether there's any of {@code action} on {@code work} to turn. */
    private static boolean isOn(@Nullable Workpiece work, int action) {
        return work != null && (isKnob(action) ? knob(action).isOn(work.build()) : Rack.isSettable(work, isFront(action)));
    }

    private static int[] range(Build build, int action) {
        return isKnob(action) ? new int[] {knob(action).least(build), knob(action).most(build)}
                : new int[] {Alignment.least(build.part(slot(action)), what(action)), Alignment.most(build.part(slot(action)), what(action))};
    }

    /** How it is now: with whatever's knocked it since, so that a turn of it goes on from there. */
    private static int at(Build build, int action) {
        if (isKnob(action)) {
            return knob(action).get(build);
        }
        Alignment align = Alignment.of(build.get(slot(action)));
        return align.get(what(action)) + align.knocked(what(action));
    }

    private void nudge(int action, int by) {
        Workpiece work = work();
        if (!isOn(work, action)) {
            return;
        }
        int[] range = range(work.build(), action);
        int at = at(work.build(), action);
        int to = Mth.clamp(at + by * (hasShiftDown() && !isKnob(action) ? 5 : 1), range[0], range[1]);
        send(!isKnob(action) && together && what(action) != Alignment.What.CASTER ? action + AlignmentPayload.BOTH : action, to);
    }

    private static void send(int action, int value) {
        PacketDistributor.sendToServer(new AlignmentPayload(action, value));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean taken = super.mouseClicked(mouseX, mouseY, button);
        if (button == 0) {
            holding = null;
            held = 0;
            for (Row row : rows) {
                for (Button turn : new Button[] {row.less, row.more}) {
                    holding = turn.active && turn.isMouseOver(mouseX, mouseY) ? turn : holding;
                }
            }
        }
        return taken;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        holding = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
        if (holding != null && holding.active && ++held > 8 && held % 2 == 0) {
            for (Row row : rows) {
                if (holding == row.less || holding == row.more) {
                    nudge(row.action, holding == row.more ? 1 : -1);
                }
            }
        }
    }

    private void refresh() {
        Workpiece work = work();
        boolean ready = menu.status() == Rack.Status.READY;
        for (Row row : rows) {
            boolean on = isOn(work, row.action);
            row.less.visible = row.more.visible = on || isKnob(row.action);
            int[] range = on ? range(work.build(), row.action) : new int[2];
            row.less.active = on && ready && at(work.build(), row.action) > range[0];
            row.more.active = on && ready && at(work.build(), row.action) < range[1];
        }
        boolean knocked = false;
        boolean set = false;
        for (boolean front : new boolean[] {true, false}) {
            Alignment align = work == null ? Alignment.FACTORY : Alignment.of(work.build().get(front ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION));
            knocked |= align.isKnocked();
            set |= !align.equals(Alignment.FACTORY);
        }
        both.visible = work != null;
        both.setMessage(Component.translatable(together ? "gui.reikocars.alignment.both" : "gui.reikocars.alignment.each"));
        both.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.alignment.both.about")));
        straighten.visible = knocked;
        straighten.active = ready;
        factory.active = ready && set;
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        tooltips(graphics, mouseX - leftPos, mouseY - topPos, mouseX, mouseY);
    }

    private static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, SURFACE);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        Workpiece work = work();
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos, topPos, 0.0F);
        sunken(graphics, PLAN_X, PLAN_Y, PLAN_X + PLAN_WIDTH, PLAN_Y + PLAN_HEIGHT);
        if (work == null) {
            List<FormattedCharSequence> says = font.split(Component.translatable("gui.reikocars.alignment.says." + menu.status().name().toLowerCase(Locale.ROOT)), PLAN_WIDTH - 34);
            int y = PLAN_Y + PLAN_HEIGHT / 2 - says.size() * 11 / 2;
            for (FormattedCharSequence line : says) {
                graphics.drawString(font, line, MIDDLE - font.width(line) / 2, y, MUTED, false);
                y += 11;
            }
        } else {
            drawPlan(graphics, work);
        }
        drawKnobs(graphics, work);
        drawGauges(graphics, work);
        drawStanding(graphics, work);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        CarEntity car = car();
        if (car != null) {
            Component name = fit(car.getDisplayName(), WIDTH - 24 - font.width(title));
            graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        }
    }

    /** The car from above, and what's set at each corner of it. */
    private void drawPlan(GuiGraphics graphics, Workpiece work) {
        int top = PLAN_Y + 8;
        int bottom = PLAN_Y + PLAN_HEIGHT - 8;
        // Its middle, for the wheels to be square to, or not.
        for (int y = top; y < bottom; y += 6) {
            graphics.fill(MIDDLE, y, MIDDLE + 1, y + 3, LINE);
        }
        int[] axles = {PLAN_Y + 31, PLAN_Y + PLAN_HEIGHT - 31};
        for (int axle : axles) {
            graphics.fill(MIDDLE - 17, axle, MIDDLE + 18, axle + 1, 0xFF4A515C);
        }
        body(graphics, top, bottom);
        for (int wheel = 0; wheel < 4; wheel++) {
            boolean left = wheel % 2 == 0;
            Alignment align = Alignment.of(work.build().get(wheel < 2 ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION));
            graphics.pose().pushPose();
            graphics.pose().translate(MIDDLE + (left ? -20.0F : 20.0F) + 0.5F, axles[wheel / 2] + 0.5F, 0.0F);
            graphics.pose().mulPose(Axis.ZP.rotationDegrees((float) (align.toe(left) * TOE_DRAWN) * (left ? 1.0F : -1.0F)));
            graphics.fill(-4, -10, 4, 10, TIRE_EDGE);
            graphics.fill(-3, -9, 3, 9, TIRE);
            for (int y = -8; y < 9; y += 3) {
                graphics.fill(-3, y, 3, y + 1, 0xFF3A404A);
            }
            graphics.pose().popPose();
        }
        for (Row row : rows) {
            if (!isKnob(row.action)) {
                setting(graphics, work, row.action);
            }
        }
    }

    /** Its body, from above: just enough of it to see which way's ahead. */
    private static void body(GuiGraphics graphics, int top, int bottom) {
        int edge = 0xFF5A6472;
        outline(graphics, MIDDLE - 13, top + 2, MIDDLE + 14, bottom - 2, edge);
        graphics.fill(MIDDLE - 12, top + 3, MIDDLE + 13, bottom - 3, 0xFF20252D);
        outline(graphics, MIDDLE - 10, top + 44, MIDDLE + 11, bottom - 26, 0xFF46505C);
        graphics.fill(MIDDLE - 9, top + 45, MIDDLE + 10, top + 55, 0xFF2C4257);
        graphics.fill(MIDDLE - 9, bottom - 34, MIDDLE + 10, bottom - 27, 0xFF263849);
        graphics.fill(MIDDLE - 11, top + 4, MIDDLE - 6, top + 7, 0xFFE8D9A0);
        graphics.fill(MIDDLE + 7, top + 4, MIDDLE + 12, top + 7, 0xFFE8D9A0);
        graphics.fill(MIDDLE - 11, bottom - 6, MIDDLE - 6, bottom - 4, 0xFF9C3030);
        graphics.fill(MIDDLE + 7, bottom - 6, MIDDLE + 12, bottom - 4, 0xFF9C3030);
    }

    private static void outline(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color) {
        graphics.fill(x0 + 2, y0, x1 - 2, y0 + 1, color);
        graphics.fill(x0 + 2, y1 - 1, x1 - 2, y1, color);
        graphics.fill(x0, y0 + 2, x0 + 1, y1 - 2, color);
        graphics.fill(x1 - 1, y0 + 2, x1, y1 - 2, color);
    }

    private static int[] place(int action) {
        Alignment.What what = what(action);
        if (what == Alignment.What.CASTER) {
            return new int[] {LEFT_X, CASTER_Y};
        }
        boolean left = what == Alignment.What.CAMBER_LEFT || what == Alignment.What.TOE_LEFT;
        return new int[] {left ? LEFT_X : RIGHT_BLOCK_X, BLOCK_Y[isFront(action) ? 0 : 1] + (what.isToe() ? 23 : 0)};
    }

    /** One thing that's set: its name, and between its buttons, how it is, in orange if something's knocked it there. */
    private void setting(GuiGraphics graphics, Workpiece work, int action) {
        int[] at = place(action);
        Alignment.What what = what(action);
        if (!isOn(work, action)) {
            if (what.isCamber()) {
                int y = at[1] + 8;
                for (FormattedCharSequence line : font.split(Component.translatable("gui.reikocars.alignment.fixed"), BLOCK)) {
                    graphics.drawString(font, line, at[0], y, DIM, false);
                    y += 10;
                }
            }
            return;
        }
        Alignment align = Alignment.of(work.build().get(slot(action)));
        graphics.drawString(font, Component.translatable("gui.reikocars.alignment." + (what.isCamber() ? "camber" : what.isToe() ? "toe" : "caster")), at[0], at[1], MUTED, false);
        String value = Alignment.text(what, align.degrees(what));
        graphics.drawString(font, value, at[0] + (BLOCK - font.width(value)) / 2, at[1] + 12, align.knocked(what) != 0 ? 0xFFFF9A3C : INK, false);
    }

    private void drawKnobs(GuiGraphics graphics, @Nullable Workpiece work) {
        for (Knob knob : Knob.ALL) {
            int x = knobX(knob);
            int y = knobY(knob);
            boolean on = work != null && knob.isOn(work.build());
            graphics.drawString(font, fit(knob.displayName(), KNOB_WIDTH), x, y, on ? LABEL_COLOR : 0xFF8B8B8B, false);
            Component value = on ? knob.text(work.build()) : Component.literal("-");
            Component shown = fit(value, KNOB_WIDTH - 24);
            graphics.drawString(font, shown, x + (KNOB_WIDTH - font.width(shown)) / 2, y + 11, on ? DIM : 0xFF8B8B8B, false);
        }
    }

    /** What it all comes to. */
    private void drawGauges(GuiGraphics graphics, @Nullable Workpiece work) {
        Handling is = work == null ? Handling.PLAIN : Rack.handling(work);
        for (int i = 0; i < GAUGES.length; i++) {
            int y = PLAN_Y + i * GAUGE_HEIGHT;
            graphics.drawString(font, Component.translatable("gui.reikocars.alignment.gauge." + GAUGES[i]), SIDE_X, y, LABEL_COLOR, false);
            Component value = work == null ? Component.literal("-") : value(work, is, i);
            graphics.drawString(font, value, SIDE_X + SIDE_WIDTH - font.width(value), y, DIM, false);
            graphics.fill(SIDE_X, y + 10, SIDE_X + SIDE_WIDTH, y + 14, 0xFF8B8B8B);
            if (work == null) {
                continue;
            }
            if (i == 1 || i == 2) { // (either way from the middle)
                double at = i == 1 ? is.balance : Mth.clamp(is.steady, -1.0, 1.0);
                int middle = SIDE_X + SIDE_WIDTH / 2;
                int end = middle + (int) Math.round(at * (SIDE_WIDTH / 2 - 1));
                int color = i == 1 ? Math.abs(at) < 0.12 ? GOOD : at > Handling.LIVELY ? BAD : BLUE : at < -0.25 ? BAD : at < 0.0 ? WARN : GOOD;
                graphics.fill(Math.min(middle, end), y + 10, Math.max(middle, end) + 1, y + 14, color);
                graphics.fill(middle, y + 9, middle + 1, y + 15, 0xFF202020);
            } else {
                double[] shown = switch (i) { // (how full it is, and where one that's as it came would be)
                    case 0 -> new double[] {Rack.corners(work, is) / 1.5, Rack.corners(work, is) / is.cornering / 1.5};
                    case 3 -> new double[] {is.response / 2.2, 1.0 / 2.2};
                    case 4 -> new double[] {(is.straight - 0.5) * 2.0, 1.0};
                    default -> new double[] {Math.min(1.0, is.wears / 3.0), 1.0 / 3.0};
                };
                int color = i == 5 ? is.wears > 2.0 ? BAD : is.wears > 1.25 ? WARN : GOOD : i == 0 && is.cornering < 0.98 || i == 4 && is.straight < 0.9 ? WARN : GOOD;
                graphics.fill(SIDE_X, y + 10, SIDE_X + (int) (SIDE_WIDTH * Mth.clamp(shown[0], 0.0, 1.0)), y + 14, color);
                int mark = SIDE_X + (int) ((SIDE_WIDTH - 1) * Mth.clamp(shown[1], 0.0, 1.0));
                graphics.fill(mark, y + 9, mark + 1, y + 15, 0xFF202020);
            }
        }
    }

    private static Component value(Workpiece work, Handling is, int gauge) {
        return switch (gauge) {
            case 0 -> Component.literal(String.format(Locale.ROOT, "%.2f g", Rack.corners(work, is)));
            case 1 -> Component.translatable("gui.reikocars.alignment.balance." + (is.balance > Handling.LIVELY ? "spins" : is.balance > 0.12 ? "over" : is.balance < -0.5 ? "plows" : is.balance < -0.12 ? "under" : "even"));
            case 2 -> Component.translatable("gui.reikocars.alignment.steady." + (is.steady < -0.25 ? "wanders" : is.steady < 0.0 ? "nervous" : is.steady > 0.3 ? "planted" : "fine"));
            case 3 -> Component.literal(Math.round(is.response * 100.0) + "%");
            case 4 -> Component.literal(Math.round(is.straight * 100.0) + "%");
            default -> Component.literal(Math.round(is.wears * 100.0) + "%");
        };
    }

    /** The car from the front, cornering as hard as it can to its right: how far its body leans, and how flat that leaves its front tires on the road. */
    private void drawStanding(GuiGraphics graphics, @Nullable Workpiece work) {
        int x0 = SIDE_X;
        int x1 = SIDE_X + SIDE_WIDTH;
        int y1 = PICTURE_Y + PICTURE_HEIGHT;
        sunken(graphics, x0, PICTURE_Y, x1, y1);
        int ground = y1 - 7;
        graphics.fill(x0, ground, x1, ground + 1, 0xFF5A6472);
        graphics.drawString(font, Component.translatable("gui.reikocars.alignment.leans"), x0 + 3, PICTURE_Y + 3, MUTED, false);
        if (work == null) {
            return;
        }
        Handling is = Rack.handling(work);
        String roll = String.format(Locale.ROOT, "%.1f°", is.roll);
        graphics.drawString(font, roll, x1 - 3 - font.width(roll), PICTURE_Y + 3, INK, false);
        float middle = (x0 + x1) / 2.0F;
        float drawn = 1.8F;
        graphics.enableScissor(leftPos + x0, topPos + PICTURE_Y + 12, leftPos + x1, topPos + ground);
        // (It's coming at us, so its left side is on our right; turning right, that's the outside, and it's down.)
        graphics.pose().pushPose();
        graphics.pose().translate(middle, ground - 9.0F, 0.0F);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees((float) is.roll * drawn));
        graphics.fill(-26, -7, 26, 4, 0xFF35506E);
        graphics.fill(-17, -16, 17, -7, 0xFF2A3B4E);
        graphics.fill(-14, -14, 14, -8, 0xFF5B7E9E);
        graphics.fill(-24, -4, -17, -1, 0xFFE8D9A0);
        graphics.fill(17, -4, 24, -1, 0xFFE8D9A0);
        graphics.pose().popPose();
        for (int side = 0; side < 2; side++) {
            boolean left = side == 0;
            float x = middle + (left ? 24.0F : -24.0F);
            // Its camber, and as much of the body's lean as gets to the wheels.
            double top = is.front.camber[side] * (left ? 1.0 : -1.0) + is.roll * 0.55;
            graphics.pose().pushPose();
            graphics.pose().translate(x, ground, 0.0F);
            graphics.pose().mulPose(Axis.ZP.rotationDegrees((float) (top * drawn)));
            graphics.fill(-5, -17, 5, 0, TIRE_EDGE);
            graphics.fill(-4, -16, 4, -1, TIRE);
            graphics.fill(-1, -16, 0, -1, 0xFF3A404A);
            graphics.pose().popPose();
        }
        graphics.disableScissor();
    }

    // ---- words ----

    private void tooltips(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        Workpiece work = work();
        if (x >= SIDE_X && x < SIDE_X + SIDE_WIDTH) {
            int gauge = Math.floorDiv(y - PLAN_Y, GAUGE_HEIGHT);
            String name = gauge >= 0 && gauge < GAUGES.length ? "gauge." + GAUGES[gauge] : y >= PICTURE_Y && y < PICTURE_Y + PICTURE_HEIGHT ? "leans" : null;
            if (name != null) {
                wrapped(graphics, List.of(Component.translatable("gui.reikocars.alignment." + name), Component.translatable("gui.reikocars.alignment." + name + ".about").withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            }
            return;
        }
        for (Knob knob : Knob.ALL) {
            if (x >= knobX(knob) && x < knobX(knob) + KNOB_WIDTH && y >= knobY(knob) && y < knobY(knob) + KNOB_HEIGHT) {
                List<Component> lines = new ArrayList<>(List.of(knob.displayName(), knob.about().copy().withStyle(ChatFormatting.GRAY)));
                if (work != null && !knob.isOn(work.build())) {
                    lines.add(knob.needs().copy().withStyle(ChatFormatting.RED));
                }
                wrapped(graphics, lines, mouseX, mouseY);
                return;
            }
        }
        for (Row row : rows) {
            if (isKnob(row.action) || !isOn(work, row.action)) {
                continue;
            }
            int[] at = place(row.action);
            if (x >= at[0] && x < at[0] + BLOCK && y >= at[1] && y < at[1] + 22) {
                Alignment.What what = what(row.action);
                String name = "gui.reikocars.alignment." + (what.isCamber() ? "camber" : what.isToe() ? "toe" : "caster");
                List<Component> lines = new ArrayList<>(List.of(Component.translatable(name), Component.translatable(name + ".about").withStyle(ChatFormatting.GRAY)));
                int[] range = range(work.build(), row.action);
                lines.add(Component.translatable("gui.reikocars.alignment.goes", Alignment.text(what, what.degrees(range[0])), Alignment.text(what, what.degrees(range[1]))).withStyle(ChatFormatting.DARK_AQUA));
                Alignment align = Alignment.of(work.build().get(slot(row.action)));
                if (align.knocked(what) != 0) {
                    lines.add(Component.translatable("gui.reikocars.alignment.knocked", Alignment.text(what, what.degrees(align.get(what)))).withStyle(ChatFormatting.GOLD));
                }
                wrapped(graphics, lines, mouseX, mouseY);
                return;
            }
        }
    }

    private void wrapped(GuiGraphics graphics, List<Component> lines, int mouseX, int mouseY) {
        graphics.renderTooltip(font, lines.stream().flatMap(line -> font.split(line, 190).stream()).toList(), mouseX, mouseY);
    }
}
