package com.reiko.cars.client.dyno;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.dyno.DynoBlockEntity;
import com.reiko.cars.dyno.DynoMenu;
import com.reiko.cars.dyno.DynoRun;
import com.reiko.cars.network.DynoActionPayload;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The dyno's screen: the graph on the left, over the best of it in numbers; and on the right, everything about the car that can be
 * adjusted, how near its engine is to breaking or knocking, and the button that runs it.
 */
public final class DynoScreen extends ShopScreenBase<DynoMenu> {
    private static final int WIDTH = 336;
    private static final int HEIGHT = 235;
    private static final int GRAPH_X = 8;
    private static final int GRAPH_Y = 18;
    private static final int GRAPH_WIDTH = 196;
    private static final int GRAPH_HEIGHT = 122;
    private static final int NUMBERS_Y = GRAPH_Y + GRAPH_HEIGHT + 6;
    private static final int RIGHT_X = GRAPH_X + GRAPH_WIDTH + 8;
    private static final int RIGHT_WIDTH = WIDTH - 8 - RIGHT_X;
    private static final int DIALS_Y = 18;
    private static final int DIAL_HEIGHT = 21;
    /** One to a row; but where an engine has its boost, an electric motor has its current. */
    private static final List<Dial> ROWS = Dial.ALL.stream().filter(dial -> dial != Dial.CURRENT).toList();
    private static final int GAUGES_Y = DIALS_Y + ROWS.size() * DIAL_HEIGHT + 2;
    private static final int TRACK_X = RIGHT_X + 13;
    private static final int TRACK_WIDTH = RIGHT_WIDTH - 26;
    private static final int DIM = 0xFF5B6470;
    private static final int GOOD = 0xFF2E8B57;
    private static final int WARN = 0xFFC77700;
    private static final int BAD = 0xFFB3261E;

    private final Button[] less = new Button[ROWS.size()];
    private final Button[] more = new Button[ROWS.size()];
    private Button go;
    /** The dial being dragged, or -1; and what it was last sent as. */
    private int dragging = -1;
    private int sent;

    public DynoScreen(DynoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        for (int row = 0; row < ROWS.size(); row++) {
            int i = row;
            int y = topPos + DIALS_Y + i * DIAL_HEIGHT + 9;
            less[i] = addRenderableWidget(Button.builder(Component.literal("-"), button -> nudge(i, -1)).bounds(leftPos + RIGHT_X, y, 11, 11).build());
            more[i] = addRenderableWidget(Button.builder(Component.literal("+"), button -> nudge(i, 1))
                    .bounds(leftPos + RIGHT_X + RIGHT_WIDTH - 11, y, 11, 11).build());
        }
        go = addRenderableWidget(Button.builder(Component.empty(), button -> PacketDistributor.sendToServer(new DynoActionPayload(DynoActionPayload.RUN, 0)))
                .bounds(leftPos + RIGHT_X, topPos + HEIGHT - 26, RIGHT_WIDTH, 18).build());
        refresh();
    }

    @Nullable
    private DynoBlockEntity dyno() {
        return minecraft.level != null && minecraft.level.getBlockEntity(menu.pos()) instanceof DynoBlockEntity dyno ? dyno : null;
    }

    @Nullable
    private CustomCar car() {
        return minecraft.level != null && menu.carId() >= 0 && minecraft.level.getEntity(menu.carId()) instanceof CustomCar car ? car : null;
    }

    private static Dial dial(int row, @Nullable CustomCar car) {
        Dial dial = ROWS.get(row);
        return dial == Dial.BOOST && car != null && car.isElectric() ? Dial.CURRENT : dial;
    }

    private void nudge(int row, int by) {
        CustomCar car = car();
        if (car != null) {
            Dial dial = dial(row, car);
            send(dial, dial.get(car.build()) + by);
        }
    }

    private static void send(Dial dial, int value) {
        PacketDistributor.sendToServer(new DynoActionPayload(dial.ordinal(), value));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private void refresh() {
        CustomCar car = car();
        Build build = car == null ? Build.EMPTY : car.build();
        for (int row = 0; row < ROWS.size(); row++) {
            Dial dial = dial(row, car);
            boolean on = menu.canAdjust() && dial.isOn(build);
            less[row].active = on && dial.get(build) > dial.least(build);
            more[row].active = on && dial.get(build) < dial.most(build);
        }
        DynoBlockEntity.Status status = menu.status();
        boolean running = status == DynoBlockEntity.Status.RUNNING;
        go.setMessage(Component.translatable(running ? "gui.reikocars.dyno.stop" : "gui.reikocars.dyno.run"));
        go.active = running || status == DynoBlockEntity.Status.READY;
        go.setTooltip(go.active ? null : Tooltip.create(why(status)));
    }

    private static Component why(DynoBlockEntity.Status status) {
        return Component.translatable("gui.reikocars.dyno." + status.name().toLowerCase(Locale.ROOT));
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        tooltips(graphics, mouseX, mouseY);
    }

    private static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        CustomCar car = car();
        drawGraph(graphics, partialTick, mouseX, mouseY);
        drawNumbers(graphics, car);
        drawDials(graphics, car);
        drawGauges(graphics, car);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        CustomCar car = car();
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        if (car != null) {
            Component name = fit(car.getDisplayName(), WIDTH - 24 - font.width(title));
            graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        }
    }

    private void drawGraph(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x0 = leftPos + GRAPH_X;
        int y0 = topPos + GRAPH_Y;
        sunken(graphics, x0, y0, x0 + GRAPH_WIDTH, y0 + GRAPH_HEIGHT, DynoGraph.SURFACE);
        DynoBlockEntity dyno = dyno();
        DynoRun run = dyno == null ? null : dyno.run();
        DynoBlockEntity.Status status = menu.status();
        if (run == null) {
            int y = y0 + GRAPH_HEIGHT / 2 - 14;
            for (net.minecraft.util.FormattedCharSequence line : font.split(status == DynoBlockEntity.Status.READY ? Component.translatable("gui.reikocars.dyno.ready")
                    : why(status), GRAPH_WIDTH - 30)) {
                graphics.drawString(font, line, x0 + (GRAPH_WIDTH - font.width(line)) / 2, y, DynoGraph.MUTED, false);
                y += 11;
            }
            return;
        }
        // Which is which, and what's under way.
        key(graphics, x0 + 24, y0 + 5, DynoGraph.POWER, "hp");
        key(graphics, x0 + 50, y0 + 5, DynoGraph.TORQUE, "Nm");
        boolean blown = run.mostBoost() >= 0.5F;
        if (blown) {
            key(graphics, x0 + 76, y0 + 5, DynoGraph.BOOST, "psi");
        }
        int next = x0 + (blown ? 106 : 76);
        if (run.mostSprayed() > 0.0F) {
            String nitrous = Component.translatable("gui.reikocars.dyno.sprayed").getString();
            key(graphics, next, y0 + 5, DynoGraph.SPRAYED, nitrous);
            next += 17 + font.width(nitrous);
        }
        if (run.rich().length > 0) {
            String mixture = Component.translatable("gui.reikocars.dyno.mixture").getString();
            key(graphics, next, y0 + 5, 0xFF000000 | com.reiko.cars.fuel.Plug.TAN.color, mixture);
            next += 17 + font.width(mixture);
        }
        if (dyno.before() != null) {
            int at = next + 2;
            graphics.fill(at, y0 + 7, at + 8, y0 + 8, DynoGraph.POWER_BEFORE);
            graphics.fill(at, y0 + 10, at + 8, y0 + 11, DynoGraph.TORQUE_BEFORE);
            graphics.drawString(font, Component.translatable("gui.reikocars.dyno.before"), at + 11, y0 + 5, DynoGraph.MUTED, false);
        }
        if (run.knocked() && !dyno.isRunning()) {
            Component knocks = Component.translatable("gui.reikocars.dyno.knocks");
            int at = x0 + GRAPH_WIDTH - 5 - font.width(knocks);
            graphics.fill(at - 11, y0 + 8, at - 3, y0 + 11, DynoGraph.CRITICAL);
            graphics.drawString(font, knocks, at, y0 + 5, DynoGraph.INK, false);
        }
        if (dyno.isRunning()) {
            String revs = PartText.rpm(run.redline() * dyno.needle(partialTick)) + " rpm";
            graphics.drawString(font, revs, x0 + GRAPH_WIDTH - 5 - font.width(revs), y0 + 5, DynoGraph.INK, false);
        }
        graphics.drawString(font, "x1000", x0 + 3, y0 + GRAPH_HEIGHT - 10, DIM, false);
        new DynoGraph(x0 + 27, y0 + 20, x0 + GRAPH_WIDTH - 7, y0 + GRAPH_HEIGHT - 16).draw(graphics, font, run, dyno.before(), dyno.progress(partialTick), mouseX, mouseY);
        if (run.blew()) {
            Component blew = Component.translatable("gui.reikocars.dyno.blew", PartText.rpm(run.rpm(run.reached() - 1)));
            int width = font.width(blew);
            graphics.fill(x0 + GRAPH_WIDTH / 2 - width / 2 - 4, y0 + 48, x0 + GRAPH_WIDTH / 2 + width / 2 + 4, y0 + 62, 0xE0200A08);
            graphics.drawString(font, blew, x0 + (GRAPH_WIDTH - width) / 2, y0 + 51, DynoGraph.CRITICAL, false);
        }
    }

    private void key(GuiGraphics graphics, int x, int y, int color, String name) {
        graphics.fill(x, y + 3, x + 8, y + 5, color);
        graphics.drawString(font, name, x + 11, y, DynoGraph.INK, false);
    }

    /** The best of the last run, against the one before; and what it comes to on the road. */
    private void drawNumbers(GuiGraphics graphics, @Nullable CustomCar car) {
        DynoBlockEntity dyno = dyno();
        DynoRun run = dyno == null || dyno.isRunning() ? null : dyno.run();
        DynoRun before = dyno == null ? null : dyno.before();
        int y = topPos + NUMBERS_Y;
        int power = run == null ? -1 : run.peakPower();
        int torque = run == null ? -1 : run.peakTorque();
        number(graphics, y, "gui.reikocars.dyno.wheels", power < 0 ? null : Component.translatable("gui.reikocars.dyno.hp_at", Math.round(run.power()[power]),
                PartText.rpm(run.rpm(power))), power < 0 || before == null || before.peakPower() < 0 ? 0 : Math.round(run.power()[power])
                - Math.round(before.power()[before.peakPower()]));
        number(graphics, y + 11, "gui.reikocars.dyno.torque", torque < 0 ? null : Component.translatable("gui.reikocars.dyno.nm_at", Math.round(run.torque(torque)),
                PartText.rpm(run.rpm(torque))), torque < 0 || before == null || before.peakTorque() < 0 ? 0 : Math.round(run.torque(torque))
                - Math.round(before.torque(before.peakTorque())));
        BuildStats stats = car == null ? null : car.stats();
        boolean whole = stats != null && stats.canRun();
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        double scale = CarsConfig.get(CarsConfig.SPEED) * unit.perBlockPerTick;
        number(graphics, y + 22, "gui.reikocars.dyno.speed", !whole ? null : Component.translatable("gui.reikocars.dyno.speed_at",
                Math.round(stats.topSpeed * scale), Component.translatable(unit.translationKey), Component.translatable(stats.topSpeed >= BuildStats.FASTEST - 0.001
                        ? "gui.reikocars.dyno.speed_most" : stats.gearSpeed < stats.powerSpeed ? "gui.reikocars.dyno.speed_gears" : "gui.reikocars.dyno.speed_power")), 0);
        number(graphics, y + 33, "gui.reikocars.dyno.pull", !whole ? null : Component.translatable("gui.reikocars.dyno.pull_at",
                String.format(Locale.ROOT, "%.1f", seconds(stats))), 0);
        number(graphics, y + 44, "gui.reikocars.dyno.held", !whole ? null : stats.limitedBy == null ? Component.translatable("gui.reikocars.dyno.held_none")
                : Component.translatable("gui.reikocars.dyno.held_by", stats.limitedBy.displayName(), Math.round(stats.passes)), 0);
        Component note = stats == null ? null : stats.note.words();
        number(graphics, y + 55, "gui.reikocars.dyno.sound", note, 0);
        number(graphics, y + 66, "gui.reikocars.dyno.loudness", note == null ? null : stats.openNote == stats.note
                ? Component.translatable("gui.reikocars.dyno.loudness_at", stats.note.decibels())
                : Component.translatable("gui.reikocars.dyno.loudness_valve", stats.note.decibels(), stats.openNote.decibels()), 0);
    }

    /** How long it takes to get to three quarters of an ordinary car's top speed, by the same sums it drives by. */
    private static double seconds(BuildStats stats) {
        double speed = 0.0;
        double to = Math.min(0.68, stats.topSpeed * 0.95);
        int ticks = 0;
        while (speed < to && ticks < 1200) {
            speed += stats.acceleration * (1.0 - 0.5 * speed / stats.topSpeed);
            ticks++;
        }
        return ticks / 20.0;
    }

    private void number(GuiGraphics graphics, int y, String name, @Nullable Component value, int change) {
        int x = leftPos + GRAPH_X;
        graphics.drawString(font, Component.translatable(name), x, y, DIM, false);
        graphics.drawString(font, value == null ? Component.literal("-") : fit(value, GRAPH_WIDTH - 60), x + 58, y, LABEL_COLOR, false);
        if (value != null && change != 0) {
            String by = (change > 0 ? "+" : "") + change;
            graphics.drawString(font, by, x + GRAPH_WIDTH - font.width(by), y, change > 0 ? GOOD : BAD, false);
        }
    }

    private void drawDials(GuiGraphics graphics, @Nullable CustomCar car) {
        Build build = car == null ? Build.EMPTY : car.build();
        for (int row = 0; row < ROWS.size(); row++) {
            Dial dial = dial(row, car);
            int y = topPos + DIALS_Y + row * DIAL_HEIGHT;
            boolean on = dial.isOn(build);
            graphics.drawString(font, dial.displayName(), leftPos + RIGHT_X, y, on ? LABEL_COLOR : MUTED_COLOR, false);
            Component value = on ? dial.text(build) : dial.isManaged(build) ? Component.translatable("gui.reikocars.dyno.by_laptop") : Component.literal("-");
            graphics.drawString(font, value, leftPos + RIGHT_X + RIGHT_WIDTH - font.width(value), y, on ? DIM : MUTED_COLOR, false);
            int x = leftPos + TRACK_X;
            int middle = y + 14;
            graphics.fill(x, middle, x + TRACK_WIDTH, middle + 2, on ? 0xFF6E6E6E : 0xFFA8A8A8);
            if (!on) {
                continue;
            }
            int least = dial.least(build);
            int most = dial.most(build);
            for (int step = least; step <= most; step++) {
                int at = stepX(least, most, step);
                graphics.fill(at, middle - (step == 0 ? 3 : 1), at + 1, middle + (step == 0 ? 5 : 3), 0xFF6E6E6E);
            }
            int at = stepX(least, most, dial.get(build));
            graphics.fill(at - 3, y + 10, at + 4, y + 20, 0xFF202020);
            graphics.fill(at - 2, y + 11, at + 3, y + 19, dragging == row ? 0xFFFFFFFF : 0xFFD8D8D8);
        }
    }

    private int stepX(int least, int most, int step) {
        return leftPos + TRACK_X + 3 + Math.round((TRACK_WIDTH - 7.0F) * (step - least) / Math.max(1, most - least));
    }

    /** How near the engine is to breaking, and to knocking. */
    private void drawGauges(GuiGraphics graphics, @Nullable CustomCar car) {
        EnginePower engine = car == null ? null : car.stats().engine;
        double strain = engine == null ? 0.0 : engine.strain;
        double knock = engine == null ? 0.0 : engine.knock;
        gauge(graphics, 0, car != null && car.isElectric() ? "gui.reikocars.dyno.load" : "gui.reikocars.dyno.pressure", strain, EnginePower.BREAKS, strain <= 0.0 ? null : strain > EnginePower.BREAKS
                ? "gui.reikocars.dyno.pressure_bad" : strain > 1.0 ? "gui.reikocars.dyno.pressure_high" : null);
        gauge(graphics, 1, "gui.reikocars.dyno.knock", knock, 1.0, knock > 1.0 ? "gui.reikocars.dyno.knock_bad" : null);
    }

    private void gauge(GuiGraphics graphics, int row, String name, double level, double limit, @Nullable String warning) {
        int x = leftPos + RIGHT_X;
        int y = topPos + GAUGES_Y + row * 17;
        boolean over = level > limit;
        int color = over ? BAD : level > 1.0 || row == 1 && level > 0.85 ? WARN : GOOD;
        graphics.drawString(font, Component.translatable(name), x, y, LABEL_COLOR, false);
        Component value = level <= 0.0 ? Component.literal("-") : warning == null ? Component.literal(Math.round(level * 100.0) + "%") : Component.translatable(warning);
        graphics.drawString(font, value, x + RIGHT_WIDTH - font.width(value), y, warning == null ? DIM : color, false);
        graphics.fill(x, y + 10, x + RIGHT_WIDTH, y + 14, 0xFF8B8B8B);
        graphics.fill(x, y + 10, x + (int) (RIGHT_WIDTH * Mth.clamp(level / 1.4, 0.0, 1.0)), y + 14, color);
        int at = x + (int) (RIGHT_WIDTH / 1.4);
        graphics.fill(at, y + 9, at + 1, y + 15, 0xFF202020);
    }

    private void tooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = mouseX - leftPos - RIGHT_X;
        int y = mouseY - topPos;
        if (dragging >= 0 || x < 0 || x >= RIGHT_WIDTH) {
            return;
        }
        CustomCar car = car();
        int row = Math.floorDiv(y - DIALS_Y, DIAL_HEIGHT);
        if (row >= 0 && row < ROWS.size()) {
            Dial dial = dial(row, car);
            List<Component> lines = new java.util.ArrayList<>(List.of(dial.displayName(), dial.about().copy().withStyle(net.minecraft.ChatFormatting.GRAY)));
            if (car != null && !dial.isOn(car.build())) {
                lines.add(dial.isManaged(car.build()) ? Component.translatable("gui.reikocars.dyno.by_laptop.about").withStyle(net.minecraft.ChatFormatting.AQUA)
                        : dial == Dial.GEARING && car.build().has(dial.slot) && car.build().part(dial.slot).isCase() ? Component.translatable("dial.reikocars.gearing.built").withStyle(net.minecraft.ChatFormatting.AQUA)
                        : Component.translatable("dial.reikocars." + dial.id() + ".needs").withStyle(net.minecraft.ChatFormatting.RED));
            }
            wrapped(graphics, lines, mouseX, mouseY);
        } else if (y >= GAUGES_Y && y < GAUGES_Y + 34) {
            boolean pressure = y < GAUGES_Y + 17;
            String gauge = !pressure ? "gui.reikocars.dyno.knock" : car != null && car.isElectric() ? "gui.reikocars.dyno.load" : "gui.reikocars.dyno.pressure";
            EnginePower engine = car == null ? null : car.stats().engine;
            List<Component> lines = new java.util.ArrayList<>(List.of(Component.translatable(gauge),
                    Component.translatable(gauge + ".about").withStyle(net.minecraft.ChatFormatting.GRAY)));
            if (pressure && engine != null && engine.weakest != null) {
                lines.add(Component.translatable("gui.reikocars.dyno.weakest", engine.weakest == PartSlot.ENGINE ? Component.translatable("part_slot.reikocars.engine_block") : engine.weakest.displayName()).withStyle(net.minecraft.ChatFormatting.GOLD));
            }
            wrapped(graphics, lines, mouseX, mouseY);
        }
    }

    private void wrapped(GuiGraphics graphics, List<Component> lines, int mouseX, int mouseY) {
        graphics.renderTooltip(font, lines.stream().flatMap(line -> font.split(line, 170).stream()).toList(), mouseX, mouseY);
    }

    // ---- the sliders ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        CustomCar car = car();
        double x = mouseX - leftPos - TRACK_X;
        double y = mouseY - topPos - DIALS_Y;
        int row = (int) Math.floor(y / DIAL_HEIGHT);
        if (button == 0 && car != null && menu.canAdjust() && x >= 0 && x < TRACK_WIDTH && row >= 0 && row < ROWS.size() && y - row * DIAL_HEIGHT >= 8
                && dial(row, car).isOn(car.build())) {
            dragging = row;
            sent = dial(row, car).get(car.build());
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            drag(car, mouseX);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drag(CustomCar car, double mouseX) {
        Dial dial = dial(dragging, car);
        int least = dial.least(car.build());
        int most = dial.most(car.build());
        int to = Mth.clamp((int) Math.round(least + (mouseX - leftPos - TRACK_X - 3.0) / (TRACK_WIDTH - 7.0) * (most - least)), least, most);
        if (to != sent) {
            sent = to;
            send(dial, to);
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        CustomCar car = car();
        if (dragging >= 0 && car != null) {
            drag(car, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean was = dragging >= 0;
        dragging = -1;
        return was || super.mouseReleased(mouseX, mouseY, button);
    }
}
