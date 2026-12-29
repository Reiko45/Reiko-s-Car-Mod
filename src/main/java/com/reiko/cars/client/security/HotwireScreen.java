package com.reiko.cars.client.security;

import com.reiko.cars.client.dash.Strokes;
import com.reiko.cars.network.HotwirePayload;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.security.CarSecurity;
import com.reiko.cars.security.Hotwiring;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Under a car's dash with the cover off: a bundle of wires with bare ends. Click one, then another, to touch them together. What that did is
 * written down on the right, so it can be worked out which is which.
 */
public final class HotwireScreen extends Screen {
    private static final int WIDE = 330;
    private static final int HIGH = 186;
    private static final int BENCH = 186;
    /** What color each one is, and is called. */
    private static final int[] COLORS = {0xFFD8392C, 0xFFE9C02E, 0xFF3BA05A, 0xFF3E78D6, 0xFFECEFF2, 0xFFE07B2A, 0xFF9A58C8, 0xFF8A5A3A};
    private static final String[] NAMES = {"red", "yellow", "green", "blue", "white", "orange", "purple", "brown"};

    private record Note(int a, int b, Hotwiring.Result result) {
    }

    private HotwirePayload state;
    private final List<Note> notes = new ArrayList<>();
    private int picked = -1;
    private int twistedA = -1;
    private int twistedB = -1;
    private int chipA = -1;
    private int chipB = -1;
    private int flash;
    private int flashA;
    private int flashB;
    private int searching;
    private int over = -1;
    private boolean sparkless;
    private final List<Button> places = new ArrayList<>();
    private final int[] looked = new int[CarSecurity.PLACES];

    public HotwireScreen(HotwirePayload state) {
        super(Component.translatable("gui.reikocars.hotwire.title"));
        this.state = state;
    }

    public static void receive(HotwirePayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (payload.what() == Hotwiring.Result.BEGUN) {
            minecraft.setScreen(new HotwireScreen(payload));
        } else if (minecraft.screen instanceof HotwireScreen open) {
            open.answer(payload);
        }
    }

    private void answer(HotwirePayload fresh) {
        Hotwiring.Result result = fresh.what();
        if (result == Hotwiring.Result.OVER) {
            onClose();
            return;
        }
        state = fresh;
        if (result == Hotwiring.Result.NOT_HERE || result == Hotwiring.Result.FOUND) {
            if (fresh.a() >= 0 && fresh.a() < looked.length) {
                looked[fresh.a()] = result == Hotwiring.Result.FOUND ? 2 : 1;
            }
            searching = 0;
            show();
            return;
        }
        int same = Math.min(fresh.a(), fresh.b());
        int other = Math.max(fresh.a(), fresh.b());
        notes.removeIf(note -> note.a == same && note.b == other);
        notes.add(new Note(same, other, result));
        if (result == Hotwiring.Result.DASH) {
            twistedA = fresh.a();
            twistedB = fresh.b();
        } else if (result == Hotwiring.Result.BYPASSED) {
            chipA = fresh.a();
            chipB = fresh.b();
        } else if (result == Hotwiring.Result.SPARK || result == Hotwiring.Result.CHIP_ALARM) {
            flash = 7;
            flashA = fresh.a();
            flashB = fresh.b();
        } else if (result == Hotwiring.Result.NO_SPARK) {
            sparkless = true;
        } else if (result == Hotwiring.Result.STARTED) {
            over = 14;
        }
        show();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int left() {
        return (width - WIDE) / 2;
    }

    private int top() {
        return (height - HIGH) / 2;
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        places.clear();
        for (int i = 0; i < CarSecurity.PLACES; i++) {
            int place = i;
            places.add(addRenderableWidget(Button.builder(FobScreen.place(i), button -> {
                searching = Hotwiring.SEARCH;
                PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.SEARCH, place));
            }).bounds(x + BENCH + 8 + i % 2 * 69, y + HIGH - 48 + i / 2 * 16, 67, 14).build()));
        }
        if (state.is(HotwirePayload.WIRES_OUT) && state.is(HotwirePayload.HAS_KEY)) {
            addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.hotwire.tidy"), button -> PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.TIDY)))
                    .bounds(x + BENCH + 8, y + HIGH - 64, WIDE - BENCH - 8, 14).build());
        } else if (state.is(HotwirePayload.WIRES_OUT) && state.is(HotwirePayload.PLAIN)) {
            addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.hotwire.again"), button -> PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.AGAIN)))
                    .bounds(x + BENCH + 8, y + HIGH - 64, WIDE - BENCH - 8, 14).build());
        }
        show();
    }

    private void show() {
        for (int i = 0; i < places.size(); i++) {
            places.get(i).visible = sparkless;
            places.get(i).active = searching <= 0 && looked[i] == 0 && !state.is(HotwirePayload.FOUND);
        }
    }

    @Override
    public void tick() {
        flash = Math.max(0, flash - 1);
        if (searching > 0) {
            searching--;
        }
        show();
        if (over > 0 && --over == 0 || minecraft.player == null || minecraft.player.getVehicle() == null || minecraft.player.getVehicle().getId() != state.carId()) {
            onClose();
        }
    }

    @Override
    public void removed() {
        PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.LEAVE_WIRES));
    }

    /** Where wire {@code i}'s bare end hangs. */
    private float endX(int i) {
        float room = (BENCH - 30.0F) / state.wires();
        return left() + 15 + room * (i + 0.5F);
    }

    private float endY(int i) {
        return top() + 146 + (i * 37 % 5) * 4;
    }

    private int over(double mouseX, double mouseY) {
        for (int i = 0; i < state.wires(); i++) {
            if (Math.abs(mouseX - endX(i)) < 8 && mouseY > endY(i) - 44 && mouseY < endY(i) + 14) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int wire = button == 0 && over < 0 ? over(mouseX, mouseY) : -1;
        if (wire < 0) {
            picked = button == 0 && !super.mouseClicked(mouseX, mouseY, button) ? -1 : picked;
            return true;
        }
        if (picked < 0) {
            picked = wire;
        } else {
            if (picked != wire) {
                PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.TOUCH, picked, wire));
            }
            picked = -1;
        }
        return true;
    }

    private static Component name(int wire) {
        return Component.translatable("security.reikocars.wire." + NAMES[wire % NAMES.length]).withStyle(Style.EMPTY.withColor(COLORS[wire % COLORS.length] & 0xFFFFFF));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        graphics.flush();
        graphics.enableScissor(x, y, x + BENCH, y + HIGH);
        column(graphics, x, y);
        for (int i = 0; i < state.wires(); i++) {
            wire(graphics, i, mouseX, mouseY, x, y);
        }
        join(graphics, twistedA, twistedB, y + 142);
        join(graphics, chipA, chipB, y + 134);
        if (flash > 0) {
            spark(graphics, (endX(flashA) + endX(flashB)) / 2.0F, (endY(flashA) + endY(flashB)) / 2.0F + 6);
        }
        graphics.flush();
        graphics.disableScissor();
        paper(graphics, x + BENCH + 8, y);
        if (searching > 0) {
            graphics.fill(x + BENCH + 8, y + HIGH - 1, x + BENCH + 8 + Math.round((WIDE - BENCH - 8) * (1.0F - searching / (float) Hotwiring.SEARCH)), y + HIGH + 1, 0xFFE9C02E);
        }
        Component hint = Component.translatable(picked >= 0 ? "gui.reikocars.hotwire.to" : "gui.reikocars.hotwire.pick", picked >= 0 ? name(picked) : Component.empty());
        graphics.drawString(font, hint, x + (BENCH - font.width(hint)) / 2, y + HIGH + 4, 0xFFFFFFFF, true);
    }

    /** The bottom of the dash, the wheel's shaft, and the hole where its cover was. */
    private void column(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + BENCH, y + HIGH, 0xFF15181C);
        graphics.fill(x, y, x + BENCH, y + 44, 0xFF2B2F35);
        graphics.fill(x, y + 42, x + BENCH, y + 46, 0xFF1C1F24);
        boolean live = state.is(HotwirePayload.LIVE);
        for (int i = 0; i < 2; i++) { // two clocks, which light up once the ignition's on
            float cx = x + 48 + i * 90;
            Strokes.circle(graphics, cx, y + 20, 17, 0xFF0C0E11);
            Strokes.ring(graphics, cx, y + 20, 17, 1.6F, 0xFF4A5058);
            Strokes.arc(graphics, cx, y + 20, 13, 2.0F, -120, 120, live ? 0xFFE9F3FF : 0xFF3A4048);
            Strokes.line(graphics, cx, y + 20, cx - 9, y + 25, 1.5F, live ? 0xFFFF6A3C : 0xFF7A3524);
        }
        if (live) {
            int[] lamps = {0xFFFF4030, 0xFFFFB020, 0xFF40D060};
            for (int i = 0; i < 3; i++) {
                Strokes.circle(graphics, x + 86 + i * 8, y + 32, 2.2F, lamps[i]);
            }
        }
        // The rim of the wheel, across the top; and the column, open.
        Strokes.arc(graphics, x + BENCH / 2.0F, y - 38, 104, 10, 115, 245, 0xFF0B0D0F);
        Strokes.arc(graphics, x + BENCH / 2.0F, y - 38, 102, 3, 115, 245, 0xFF30353C);
        Strokes.box(graphics, x + 40, y + 48, BENCH - 80, 40, 8, 0xFF3A3F47);
        Strokes.box(graphics, x + 46, y + 53, BENCH - 92, 34, 5, 0xFF08090B);
        Strokes.line(graphics, x + BENCH / 2.0F, y + 48, x + BENCH / 2.0F, y + 72, 11, 0xFF7C838C);
        Strokes.line(graphics, x + BENCH / 2.0F - 3, y + 48, x + BENCH / 2.0F - 3, y + 72, 2, 0xFFB6BDC6);
        for (int side = 0; side < 2; side++) {
            Strokes.circle(graphics, x + 44.5F + side * (BENCH - 89), y + 84, 1.8F, 0xFF15181C);
        }
    }

    private void wire(GuiGraphics graphics, int i, int mouseX, int mouseY, int x, int y) {
        boolean held = i == picked;
        boolean near = over(mouseX, mouseY) == i;
        float room = (BENCH - 110.0F) / state.wires();
        float fromX = x + 55 + room * (i + 0.5F);
        float fromY = y + 78;
        float toX = held ? Mth.clamp(mouseX, x + 4, x + BENCH - 4) : endX(i);
        float toY = held ? Mth.clamp(mouseY - 6, y + 96, y + HIGH - 14) : endY(i);
        int color = COLORS[i % COLORS.length];
        Strokes.curve(graphics, fromX, fromY, fromX, fromY + 26, toX, toY - 36, toX, toY, 6.2F, 0xFF000000);
        Strokes.curve(graphics, fromX, fromY, fromX, fromY + 26, toX, toY - 36, toX, toY, 4.6F, Strokes.mix(color, 0xFF000000, 0.28F));
        Strokes.curve(graphics, fromX - 0.9F, fromY, fromX - 0.9F, fromY + 26, toX - 0.9F, toY - 36, toX - 0.9F, toY, 2.0F, near || held ? Strokes.mix(color, 0xFFFFFFFF, 0.45F) : color);
        // Its bare end.
        for (int strand = -1; strand <= 1; strand++) {
            Strokes.line(graphics, toX + strand * 1.2F, toY, toX + strand * 2.3F, toY + 9, 1.4F, strand == 0 ? 0xFFF0B27C : 0xFFC9793E);
        }
    }

    /** Two of them, twisted together. */
    private void join(GuiGraphics graphics, int a, int b, float y) {
        if (a < 0 || b < 0) {
            return;
        }
        float xa = endX(a);
        float xb = endX(b);
        Strokes.curve(graphics, xa, endY(a) + 4, xa, y + 38, xb, y + 38, xb, endY(b) + 4, 3.4F, 0xFF6B3D1E);
        Strokes.curve(graphics, xa, endY(a) + 4, xa, y + 38, xb, y + 38, xb, endY(b) + 4, 2.0F, 0xFFE59A5C);
    }

    private void spark(GuiGraphics graphics, float x, float y) {
        Strokes.circle(graphics, x, y, 5 + flash, 0x60BFE0FF);
        java.util.Random random = new java.util.Random(flash * 31L);
        for (int i = 0; i < 9; i++) {
            double way = random.nextDouble() * Math.PI * 2.0;
            float far = 8 + random.nextFloat() * 18;
            Strokes.line(graphics, x, y, x + (float) Math.cos(way) * far, y + (float) Math.sin(way) * far, 1.2F, random.nextBoolean() ? 0xFFFFFFFF : 0xFFFFE27A);
        }
    }

    /** What's been learned so far, the last thing at the top. */
    private void paper(GuiGraphics graphics, int x, int y) {
        int wide = WIDE - BENCH - 8;
        boolean button = state.is(HotwirePayload.WIRES_OUT) && (state.is(HotwirePayload.HAS_KEY) || state.is(HotwirePayload.PLAIN));
        int high = HIGH - (button ? 68 : sparkless ? 62 : 0);
        Strokes.box(graphics, x, y, wide, high, 3, 0xE0181B20);
        graphics.drawString(font, Component.translatable("gui.reikocars.hotwire.notes"), x + 6, y + 6, 0xFFB8BEC6, false);
        int row = y + 19;
        if (sparkless && !button) {
            Component says = Component.translatable(state.is(HotwirePayload.FOUND) ? "gui.reikocars.hotwire.found" : "gui.reikocars.hotwire.search");
            graphics.drawString(font, font.plainSubstrByWidth(says.getString(), wide), x, y + HIGH - 59, state.is(HotwirePayload.FOUND) ? 0xFF7FE08F : 0xFFE9C02E, true);
        }
        if (notes.isEmpty()) {
            row = lines(graphics, Component.translatable("gui.reikocars.hotwire.how"), x + 6, row, wide - 12, y + high, 0xFF9AA1AA);
        }
        for (int i = notes.size() - 1; i >= 0 && row < y + high - 8; i--) {
            Note note = notes.get(i);
            Component text = Component.translatable("gui.reikocars.hotwire.note", name(note.a), name(note.b),
                    Component.translatable("security.reikocars.result." + note.result.name().toLowerCase(java.util.Locale.ROOT)));
            row = lines(graphics, text, x + 6, row, wide - 12, y + high, i == notes.size() - 1 ? 0xFFFFFFFF : 0xFF9AA1AA) + 2;
        }
    }

    private int lines(GuiGraphics graphics, Component text, int x, int y, int wide, int bottom, int color) {
        for (FormattedCharSequence line : font.split(text, Math.round(wide / 0.85F))) {
            if (y + 8 > bottom) {
                break;
            }
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0.0F);
            graphics.pose().scale(0.85F, 0.85F, 1.0F);
            graphics.drawString(font, line, 0, 0, color, false);
            graphics.pose().popPose();
            y += 9;
        }
        return y;
    }
}
