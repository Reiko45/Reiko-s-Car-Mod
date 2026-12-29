package com.reiko.cars.client.logbook;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.logbook.CarRegister;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.logbook.Logbook.Kind;
import com.reiko.cars.logbook.Logbook.Line;
import com.reiko.cars.logbook.Logbook.Topic;
import com.reiko.cars.network.CollectionActionPayload;
import com.reiko.cars.network.CollectionActionPayload.Action;
import com.reiko.cars.network.LogbookPayload;
import com.reiko.economy.api.EconomyApi;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A car's logbook, open: on the left what it is, how far it's been and what it's done; on the right, a page each for what's happened to
 * it, whose it's been and who's driven it. Its owner can write in it.
 */
public final class LogbookScreen extends Screen {
    private static final int LIST_TOP = Pages.TOP + 17;
    /** What a line of history looks smaller at, underneath what happened. */
    private static final float SMALL = 0.75F;

    private enum Page {
        HISTORY, OWNERS, DRIVERS
    }

    private static Page page = Page.HISTORY;

    private LogbookPayload shown;
    /** The list it was opened from, to go back to; or null. */
    @Nullable
    private final CollectionScreen from;
    @Nullable
    private Topic only;
    private int left;
    private int top;
    private float scroll;
    private boolean dragging;
    @Nullable
    private EditBox note;
    @Nullable
    private CarEntity car;
    private int ticks;
    private float yaw = 215.0F;
    private long lastFrame = Util.getMillis();
    /** A block of lines on the right-hand page, and how high it is. */
    private List<Entry> entries = List.of();

    private record Entry(List<FormattedCharSequence> text, List<FormattedCharSequence> under, int color, int height) {
    }

    private LogbookScreen(LogbookPayload shown, @Nullable CollectionScreen from) {
        super(Component.translatable("item.reikocars.logbook"));
        this.shown = shown;
        this.from = from;
    }

    /** Opens it at {@code payload}'s car; or if it's open there already, shows what's new. */
    public static void open(LogbookPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof LogbookScreen screen && screen.shown.front().car().equals(payload.front().car())) {
            screen.shown = payload;
            screen.scroll = 0.0F;
            screen.rebuildWidgets();
        } else {
            minecraft.setScreen(new LogbookScreen(payload, minecraft.screen instanceof CollectionScreen list ? list : null));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        left = (width - Pages.WIDTH) / 2;
        top = (height - Pages.HEIGHT) / 2;
        car = Pages.find(shown.front());
        String draft = note == null ? "" : note.getValue();
        note = null;
        int x = left + Pages.RIGHT;
        int wide = (Pages.PAGE - 2) / 3;
        for (Page one : Page.values()) {
            addRenderableWidget(new Pages.Ink(x + one.ordinal() * (wide + 1), top + Pages.TOP, wide, 13,
                    Component.translatable("gui.reikocars.logbook." + one.name().toLowerCase(Locale.ROOT)), true, () -> page == one, () -> turnTo(one)));
        }
        if (page == Page.HISTORY) {
            int foot = top + Pages.BOTTOM - 11;
            int count = Topic.values().length + 1;
            int[] ends = new int[count + 1]; // (each is as wide as its word needs, for all of them to fill the page)
            for (int i = 0; i < count; i++) {
                ends[i + 1] = ends[i] + font.width(topic(i)) + 8;
            }
            for (int i = 0; i < count; i++) {
                Topic topic = i == 0 ? null : Topic.values()[i - 1];
                int from = Math.round((float) ends[i] / ends[count] * (Pages.PAGE + 1));
                int to = Math.round((float) ends[i + 1] / ends[count] * (Pages.PAGE + 1)) - 1;
                Pages.Ink button = addRenderableWidget(new Pages.Ink(x + from, foot, to - from, 11, topic(i), true, () -> only == topic, () -> {
                    only = topic;
                    scroll = 0.0F;
                    write();
                }));
                button.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.logbook.topic." + (topic == null ? "all" : topic.name().toLowerCase(Locale.ROOT)) + ".hint")));
            }
            if (shown.mine()) {
                note = addRenderableWidget(new EditBox(font, x + 1, foot - 17, Pages.PAGE - 34, 13, Component.translatable("gui.reikocars.logbook.note")));
                note.setMaxLength(Logbook.LONGEST_NOTE);
                note.setValue(draft);
                note.setHint(Component.translatable("gui.reikocars.logbook.note").withStyle(ChatFormatting.GRAY));
                addRenderableWidget(new Pages.Ink(x + Pages.PAGE - 31, foot - 17, 31, 13, Component.translatable("gui.reikocars.logbook.write"), false, () -> false, this::jot));
            }
        }
        if (from != null) {
            addRenderableWidget(new Pages.Ink(left + Pages.LEFT, top + Pages.BOTTOM - 12, 40, 12, Component.translatable("gui.reikocars.logbook.back"), false, () -> false, () ->
                    PacketDistributor.sendToServer(new CollectionActionPayload(Action.LIST, from.rack(), -1, shown.front().car(), ""))));
        }
        write();
    }

    /** What the {@code index}th of the buttons at the foot of the page says. */
    private static Component topic(int index) {
        return index == 0 ? Component.translatable("gui.reikocars.logbook.topic.all") : Topic.values()[index - 1].title();
    }

    private void turnTo(Page to) {
        page = to;
        scroll = 0.0F;
        rebuildWidgets();
    }

    private void jot() {
        if (note != null && !note.getValue().isBlank()) {
            PacketDistributor.sendToServer(new CollectionActionPayload(Action.NOTE, java.util.Optional.empty(), -1, shown.front().car(), note.getValue()));
            note.setValue("");
        }
    }

    @Override
    public void tick() {
        if (++ticks % 20 == 0 && (car == null || car.isRemoved())) {
            car = Pages.find(shown.front());
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean typing = note != null && note.isFocused();
        if (typing && (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER)) {
            jot();
            return true;
        }
        if (!typing && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ---- what's on the right-hand page ----

    /** Writes out the page that's shown, to fit. */
    private void write() {
        entries = new ArrayList<>();
        int wide = Pages.PAGE - 8;
        Logbook book = shown.book();
        switch (page) {
            case HISTORY -> {
                for (int i = book.lines().size() - 1; i >= 0; i--) {
                    Line line = book.lines().get(i);
                    if (only == null || line.kind().topic == only) {
                        add(text(line), under(line), line.kind() == Kind.NOTE ? 0xFF24477F : line.kind().topic == Topic.ROAD && line.kind() != Kind.MILES && line.kind() != Kind.RACE
                                && line.kind() != Kind.DRIFT ? Pages.RED : Pages.INK, wide);
                    }
                }
                if (entries.isEmpty()) {
                    add(Component.translatable("gui.reikocars.logbook.nothing"), Component.empty(), Pages.FADED, wide);
                }
            }
            case OWNERS -> {
                for (int i = book.owners().size() - 1; i >= 0; i--) {
                    Logbook.Owner owner = book.owners().get(i);
                    double until = i + 1 < book.owners().size() ? book.owners().get(i + 1).at() : book.blocks();
                    Component how = Component.translatable("gui.reikocars.logbook.how." + owner.how().getSerializedName(), owner.price() < 0 ? "" : EconomyApi.get().format(owner.price()));
                    add(Component.literal(i + 1 + ". ").append(owner.name()), Component.translatable("gui.reikocars.logbook.owner", how, owner.day(), Pages.distance(Math.max(0.0, until - owner.at()))),
                            i == book.owners().size() - 1 ? Pages.INK : Pages.FADED, wide);
                }
                if (entries.isEmpty()) {
                    add(Component.translatable("gui.reikocars.logbook.nobodys"), Component.empty(), Pages.FADED, wide);
                }
            }
            case DRIVERS -> {
                double all = Math.max(1.0, book.drivers().stream().mapToDouble(Logbook.Driver::blocks).sum());
                book.drivers().stream().sorted(Comparator.comparingDouble(Logbook.Driver::blocks).reversed()).forEach(driver ->
                        add(Component.literal(driver.name()), Component.translatable("gui.reikocars.logbook.driver", Pages.distance(driver.blocks()), Math.round(driver.blocks() / all * 100.0)), Pages.INK, wide));
                if (entries.isEmpty()) {
                    add(Component.translatable("gui.reikocars.logbook.undriven"), Component.empty(), Pages.FADED, wide);
                }
            }
        }
        scroll = Mth.clamp(scroll, 0.0F, furthest());
    }

    private void add(Component text, Component under, int color, int wide) {
        List<FormattedCharSequence> split = font.split(text, wide).stream().map(LogbookScreen::inked).toList();
        List<FormattedCharSequence> small = font.split(under, (int) (wide / SMALL));
        entries.add(new Entry(split, small, color, split.size() * 9 + small.size() * 8 + 3));
    }

    /** {@code line} with whatever's written in gray or white (for a tooltip, on black) in ink instead. */
    private static FormattedCharSequence inked(FormattedCharSequence line) {
        return sink -> line.accept((index, style, letter) -> {
            net.minecraft.network.chat.TextColor color = style.getColor();
            boolean pale = color != null && letter != '\u2588' && (color.getValue() >> 16 & 255) > 150 && (color.getValue() >> 8 & 255) > 150 && (color.getValue() & 255) > 150;
            return sink.accept(index, pale ? style.withColor((net.minecraft.network.chat.TextColor) null) : style, letter);
        });
    }

    /** What happened. */
    public static Component text(Line line) {
        double number = line.number();
        Object much = number < 0.0 ? "" : switch (line.kind().unit) {
            case SPEED -> Pages.speed(number);
            case DISTANCE -> Pages.distance(number + 0.5);
            case MONEY -> EconomyApi.get().format((long) number);
            case COUNT -> String.format(Locale.ROOT, "%,d", (long) number);
            case NONE -> "";
        };
        boolean more = (line.kind() == Kind.PARTS || line.kind() == Kind.STRIPPED) && number > 1.0;
        return Component.translatable("log.reikocars." + line.kind().getSerializedName() + (more ? ".more" : ""), much, line.what(), line.who());
    }

    /** When it happened, how far it had been by then, and who did it (unless that's what it says already). */
    private static Component under(Line line) {
        boolean said = line.who().isEmpty() || switch (line.kind()) {
            case BOUGHT, TRADED, REPOSSESSED, GIVEN, RESTORED, BUILT, RACE -> true;
            default -> false;
        };
        return said ? Component.translatable("gui.reikocars.logbook.when", line.day(), Pages.distance(line.at()))
                : Component.translatable("gui.reikocars.logbook.when_who", line.day(), Pages.distance(line.at()), line.who());
    }

    private int listBottom() {
        return page != Page.HISTORY ? Pages.BOTTOM : note == null ? Pages.BOTTOM - 14 : Pages.BOTTOM - 31;
    }

    private int furthest() {
        return Math.max(0, entries.stream().mapToInt(Entry::height).sum() - (listBottom() - LIST_TOP));
    }

    // ---- drawing ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        Pages.book(graphics, left, top);
        drawCar(graphics);
        drawTotals(graphics);
        drawList(graphics);
    }

    private void drawCar(GuiGraphics graphics) {
        CarRegister.Entry front = shown.front();
        int x = left + Pages.LEFT;
        int y = top + Pages.TOP;
        graphics.drawString(font, Pages.fit(font, Pages.name(front), Pages.PAGE), x, y, Pages.INK, false);
        Component kind = car != null ? car.kindName() : Component.translatable("entity.reikocars." + front.type().id());
        Component second = front.plate().isEmpty() ? kind : Component.translatable("gui.reikocars.logbook.plate", front.plate(), kind);
        Pages.small(graphics, font, Pages.fit(font, second, (int) (Pages.PAGE / SMALL)), x, y + 10, SMALL, Pages.FADED);
        int y0 = y + 19;
        int y1 = y0 + 58;
        graphics.fill(x, y0, x + Pages.PAGE, y1, 0xFFCBBB98);
        graphics.fill(x + 1, y0 + 1, x + Pages.PAGE - 1, y1 - 1, 0xFFDFE5E4);
        graphics.fill(x + 1, y1 - 17, x + Pages.PAGE - 1, y1 - 1, 0xFFC4C6BF);
        long now = Util.getMillis();
        yaw = (yaw + Math.min(0.25F, (now - lastFrame) / 1000.0F) * 20.0F) % 360.0F;
        lastFrame = now;
        graphics.enableScissor(x + 1, y0 + 1, x + Pages.PAGE - 1, y1 - 1);
        Pages.picture(graphics, front, car, x + Pages.PAGE / 2.0F, (y0 + y1) / 2.0F + 1.0F, 96.0F, yaw);
        graphics.disableScissor();
        drawOdometer(graphics, x + Pages.PAGE / 2, y1 + 5);
    }

    /** {@code blocks} as a dashboard has it. */
    public static Component odometer(double blocks) {
        return Pages.distance(blocks);
    }

    /** Six white-on-black wheels, and a tenth that's the other way about. */
    private void drawOdometer(GuiGraphics graphics, int cx, int y) {
        double far = Pages.far(shown.book().blocks());
        String digits = String.format(Locale.ROOT, "%07d", (long) Math.floor(far * 10.0) % 10_000_000L);
        String unit = Component.translatable("gui.reikocars.logbook.unit." + Pages.unit()).getString();
        int wide = 7 * 10 + 4;
        int x = cx - (wide + 3 + font.width(unit)) / 2;
        graphics.fill(x - 2, y - 2, x + wide, y + 13, 0xFF3A3A3C);
        for (int i = 0; i < 7; i++) {
            int at = x + i * 10 + (i == 6 ? 2 : 0);
            boolean tenth = i == 6;
            graphics.fill(at, y, at + 9, y + 11, tenth ? 0xFFEDEDED : 0xFF141416);
            graphics.fill(at, y, at + 9, y + 2, tenth ? 0xFFC9C9C9 : 0xFF000000);
            graphics.fill(at, y + 9, at + 9, y + 11, tenth ? 0xFFC9C9C9 : 0xFF000000);
            graphics.drawString(font, digits.substring(i, i + 1), at + 2, y + 2, tenth ? 0xFFB3261E : 0xFFF2F2F2, false);
        }
        graphics.drawString(font, unit, x + wide + 4, y + 2, Pages.INK, false);
    }

    private void drawTotals(GuiGraphics graphics) {
        Logbook.Totals totals = shown.book().totals();
        int x = left + Pages.LEFT;
        int y = top + 112;
        row(graphics, x, y, "top_speed", totals.topSpeed() <= 0.0F ? Component.literal("-") : Pages.speed(totals.topSpeed()));
        row(graphics, x, y + 10, "longest_trip", Pages.distance(totals.longestTrip()));
        row(graphics, x, y + 20, "crashes", totals.crashes() == 0 ? Component.translatable("gui.reikocars.logbook.none")
                : Component.translatable("gui.reikocars.logbook.crashed", totals.crashes(), Pages.speed(totals.hardest())));
        row(graphics, x, y + 30, "best_drift", Component.literal(totals.bestDrift() == 0 ? "-" : String.format(Locale.ROOT, "%,d", totals.bestDrift())));
        row(graphics, x, y + 40, "wins", Component.literal(Integer.toString(totals.wins())));
        row(graphics, x, y + 50, "dry", Component.literal(Integer.toString(totals.dry())));
        // How it is now.
        CarRegister.Entry front = shown.front();
        int gauges = y + 63;
        int half = (Pages.PAGE - 7) / 2;
        for (int i = 0; i < 2; i++) {
            float full = i == 0 ? front.fuel() : front.condition();
            int at = x + i * (half + 7);
            Pages.small(graphics, font, Component.translatable(i == 0 ? car != null && car.isElectric() ? "gui.reikocars.logbook.charge" : "gui.reikocars.logbook.fuel" : "gui.reikocars.logbook.condition")
                    .getVisualOrderText(), at, gauges, SMALL, Pages.FADED);
            Pages.gauge(graphics, at, gauges + 7, half, full, Pages.howFull(full));
        }
    }

    private void row(GuiGraphics graphics, int x, int y, String key, Component value) {
        graphics.fill(x, y + 9, x + Pages.PAGE, y + 10, Pages.RULE);
        graphics.drawString(font, Component.translatable("gui.reikocars.logbook." + key), x, y, Pages.FADED, false);
        graphics.drawString(font, value, x + Pages.PAGE - font.width(value), y, Pages.INK, false);
    }

    private void drawList(GuiGraphics graphics) {
        int x = left + Pages.RIGHT;
        int y0 = top + LIST_TOP;
        int y1 = top + listBottom();
        graphics.enableScissor(x, y0, x + Pages.PAGE, y1);
        int y = y0 - (int) scroll;
        for (Entry entry : entries) {
            if (y + entry.height > y0 && y < y1) {
                int at = y + 1;
                for (FormattedCharSequence line : entry.text) {
                    graphics.drawString(font, line, x, at, entry.color, false);
                    at += 9;
                }
                for (FormattedCharSequence line : entry.under) {
                    Pages.small(graphics, font, line, x, at, SMALL, Pages.FADED);
                    at += 8;
                }
                graphics.fill(x, y + entry.height - 2, x + Pages.PAGE - 7, y + entry.height - 1, Pages.RULE);
            }
            y += entry.height;
        }
        graphics.disableScissor();
        if (furthest() > 0) {
            int bar = x + Pages.PAGE - 4;
            graphics.fill(bar, y0, bar + 3, y1, Pages.SHADE);
            int length = bar();
            int at = y0 + Math.round((y1 - y0 - length) * scroll / furthest());
            graphics.fill(bar, at, bar + 3, at + length, 0xFFA08D6B);
        }
    }

    private int bar() {
        int room = listBottom() - LIST_TOP;
        return Math.max(12, room * room / (room + furthest()));
    }

    // ---- the pointer ----

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (float) scrollY * 18.0F, 0.0F, furthest());
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int bar = left + Pages.RIGHT + Pages.PAGE - 5;
        if (button == 0 && furthest() > 0 && mouseX >= bar && mouseX < bar + 6 && mouseY >= top + LIST_TOP && mouseY < top + listBottom()) {
            dragging = true;
            return mouseDragged(mouseX, mouseY, button, 0.0, 0.0);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            int room = listBottom() - LIST_TOP - bar();
            scroll = Mth.clamp((float) (mouseY - top - LIST_TOP - bar() / 2.0) / Math.max(1, room) * furthest(), 0.0F, furthest());
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
