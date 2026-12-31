package com.reiko.cars.client.key;

import com.reiko.cars.client.dash.Strokes;
import com.reiko.cars.key.Limits;
import com.reiko.cars.key.Valet;
import com.reiko.cars.network.ValetPayload;
import com.reiko.cars.network.ValetsPayload;
import com.reiko.cars.rental.RentalService;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.IntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** The valet keys that are out for a car, for its owner: which there are, who's driving with one, and what each of them lets anybody do, which can be changed from here. */
public final class ValetScreen extends Screen {
    private static final int WIDE = 336;
    private static final int HIGH = 184;
    private static final int LIST = 118;
    private static final int LINE = 18;
    private static final int ROW = 14;
    private static final int LABEL = 78;
    private static final int PALE = 0xFFE4E8EE;
    private static final int DIM = 0xFF98A1AD;
    private static final int GREEN = 0xFF9BE8A8;
    private static final int RED = 0xFFFF8A7A;

    /** One thing that can be changed about a valet key, a step at a time. */
    private record Row(String key, Component value, IntFunction<Limits> step) {
    }

    private final Screen before;
    /** The car they're for: the one the key in the hand's for, till the server's said which that is. */
    private UUID car = Util.NIL_UUID;
    @Nullable
    private ValetsPayload state;
    private long picked;
    private int ticks;
    private EditBox called;
    private EditBox only;
    /** Something's been written that the server hasn't been told yet. */
    private int unsent;
    private Button home;
    private Button again;
    private Button cancel;

    public ValetScreen(Screen before) {
        super(Component.translatable("gui.reikocars.key.valets"));
        this.before = before;
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.key." + key, with);
    }

    public static void receive(ValetsPayload payload) {
        if (Minecraft.getInstance().screen instanceof ValetScreen screen) {
            screen.state = payload;
            screen.car = payload.car();
            if (screen.valet() == null) {
                screen.pick(payload.valets().isEmpty() ? 0L : payload.valets().get(0).code());
            }
            screen.show();
        }
    }

    private int left() {
        return (width - WIDE) / 2;
    }

    private int top() {
        return (height - HIGH) / 2;
    }

    private int side() {
        return left() + LIST + 14;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        int x = side();
        int y = top() + 24;
        int wide = WIDE - LIST - 22;
        called = addRenderableWidget(new EditBox(font, x + LABEL, y, wide - LABEL, 12, say("called")));
        called.setMaxLength(Valet.LONGEST_LABEL);
        called.setHint(say("called.hint").copy().withStyle(ChatFormatting.DARK_GRAY));
        only = addRenderableWidget(new EditBox(font, x + LABEL, y + ROW, wide - LABEL, 12, say("only")));
        only.setMaxLength(Limits.LONGEST_NAME);
        only.setHint(say("only.anybody").copy().withStyle(ChatFormatting.DARK_GRAY));
        called.setResponder(text -> unsent = called.isFocused() ? 15 : unsent);
        only.setResponder(text -> unsent = only.isFocused() ? 15 : unsent);
        int third = (wide + 2) / 3;
        int foot = top() + HIGH - 22;
        home = addRenderableWidget(Button.builder(say("home"), button -> act(ValetPayload.HOME)).bounds(x, foot, third - 2, 15).tooltip(Tooltip.create(say("home.hint"))).build());
        again = addRenderableWidget(Button.builder(say("time_again"), button -> act(ValetPayload.AGAIN)).bounds(x + third, foot, third - 2, 15).tooltip(Tooltip.create(say("time_again.hint"))).build());
        cancel = addRenderableWidget(Button.builder(say("cancel").copy().withStyle(ChatFormatting.RED), button -> act(ValetPayload.CANCEL)).bounds(x + 2 * third, foot, third - 2, 15)
                .tooltip(Tooltip.create(say("cancel.hint"))).build());
        addRenderableWidget(Button.builder(say("back"), button -> onClose()).bounds(left() + 8, foot, LIST, 15).build());
        act(ValetPayload.ASK);
        show();
    }

    @Nullable
    private Valet valet() {
        if (state != null) {
            for (Valet each : state.valets()) {
                if (each.code() == picked) {
                    return each;
                }
            }
        }
        return null;
    }

    private void pick(long code) {
        send();
        picked = code;
        called.setFocused(false);
        only.setFocused(false);
        show();
    }

    private void show() {
        Valet valet = valet();
        called.visible = only.visible = home.visible = again.visible = cancel.visible = valet != null;
        if (valet != null) {
            if (!called.isFocused() && unsent == 0) {
                called.setValue(valet.label());
            }
            if (!only.isFocused() && unsent == 0) {
                only.setValue(valet.limits().only());
            }
            home.active = valet.limits().far() > 0;
            again.active = valet.limits().minutes() > 0 && valet.isUsed();
        }
    }

    private void act(int action) {
        PacketDistributor.sendToServer(new ValetPayload(action, car, picked, "", Limits.FRIEND));
    }

    private void set(Valet valet, Limits limits) {
        PacketDistributor.sendToServer(new ValetPayload(ValetPayload.SET, car, valet.code(), called.getValue(), limits.withOnly(only.getValue())));
        unsent = 0;
    }

    /** Tells the server what's been written, if it hasn't been yet. */
    private void send() {
        Valet valet = valet();
        if (unsent > 0 && valet != null) {
            set(valet, valet.limits());
        }
        unsent = 0;
    }

    @Override
    public void tick() {
        ticks++;
        if (unsent > 1) {
            unsent--;
        } else if (unsent == 1) {
            send();
        } else if (ticks % 20 == 0) {
            act(ValetPayload.ASK);
        }
        if (minecraft.player == null || !minecraft.player.isAlive()) {
            minecraft.setScreen(null);
        }
    }

    @Override
    public void onClose() {
        send();
        minecraft.setScreen(before);
    }

    private List<Row> rows() {
        Valet valet = valet();
        List<Row> out = new ArrayList<>();
        if (valet != null) {
            Limits is = valet.limits();
            out.add(new Row("pace", KeyWords.pace(is), by -> is.withPace(Limits.next(Limits.PACES, is.pace(), by))));
            out.add(new Row("far", KeyWords.far(is), by -> is.withFar(Limits.next(Limits.FARS, is.far(), by))));
            out.add(new Row("time", KeyWords.time(is), by -> is.withMinutes(Limits.next(Limits.TIMES, is.minutes(), by))));
            out.add(new Row("power", KeyWords.power(is), by -> is.withPower(Limits.next(Limits.POWERS, is.power(), by))));
            out.add(new Row("trunk", KeyWords.whether(is.trunk()), by -> is.withTrunk(!is.trunk())));
            out.add(new Row("riders", KeyWords.whether(is.riders()), by -> is.withRiders(!is.riders())));
        }
        return out;
    }

    private int rowAt(double mouseX, double mouseY) {
        int i = (int) Math.floor((mouseY - top() - 24 - 2 * ROW) / ROW);
        return i >= 0 && i < rows().size() && mouseX >= side() && mouseX < left() + WIDE - 8 ? i : -1;
    }

    private int lineAt(double mouseX, double mouseY) {
        int i = (int) Math.floor((mouseY - top() - 24) / LINE);
        return state != null && i >= 0 && i < state.valets().size() && mouseX >= left() + 8 && mouseX < left() + 8 + LIST ? i : -1;
    }

    private void step(int row, int by) {
        Valet valet = valet();
        if (valet != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F));
            Limits limits = rows().get(row).step.apply(by);
            Valet now = valet.with(limits.withOnly(only.getValue())).called(called.getValue());
            set(valet, limits);
            // (So it's there at once, and not only when the server's answered.)
            state = new ValetsPayload(state.car(), state.name(), state.driving(), state.driver(), state.valets().stream().map(each -> each.code() == now.code() ? now : each).toList());
            show();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int line = lineAt(mouseX, mouseY);
        if (line >= 0) {
            pick(state.valets().get(line).code());
            return true;
        }
        int row = button > 1 ? -1 : rowAt(mouseX, mouseY);
        if (row >= 0) {
            setFocused(null);
            double x = mouseX - side();
            step(row, button == 1 || x >= LABEL && x < LABEL + 12 ? -1 : 1);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double across, double by) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            step(row, by > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, across, by);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER && (called.isFocused() || only.isFocused())) {
            send();
            setFocused(null);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private static Component fit(Font font, Component text, int wide) {
        return font.width(text) <= wide ? text : Component.literal(font.plainSubstrByWidth(text.getString(), wide - font.width("...")) + "...");
    }

    /** How that one's getting on: who's driving with it, and how long they have. */
    private Component about(Valet valet) {
        long left = valet.left(minecraft.level.getGameTime());
        return state.driving() == valet.code() && !state.driver().isEmpty() ? say("driving", state.driver()) : left <= 0L ? say("time_up") : !valet.isUsed() ? say("not_used")
                : valet.limits().minutes() > 0 ? say("time_left", RentalService.timeLeft(left)) : say("used");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && mouseX < side() + LABEL) {
            graphics.renderTooltip(font, font.split(say("row." + rows().get(row).key + ".hint"), 200), mouseX, mouseY);
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        Strokes.box(graphics, x, y, WIDE, HIGH, 7, 0xFF0F1216);
        Strokes.box(graphics, x + 1.5F, y + 1.5F, WIDE - 3, HIGH - 3, 6, 0xFF23282F);
        Component head = state == null ? title : say("valets.of", state.name());
        graphics.drawString(font, fit(font, head, WIDE - 16), x + 8, y + 9, PALE, false);
        if (state == null || state.valets().isEmpty()) {
            List<FormattedCharSequence> lines = font.split(say(state == null ? "looking" : "valets.none"), WIDE - 24);
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), x + 8, y + 28 + i * 10, DIM, false);
            }
            return;
        }
        int line = lineAt(mouseX, mouseY);
        for (int i = 0; i < state.valets().size(); i++) {
            Valet valet = state.valets().get(i);
            int at = y + 24 + i * LINE;
            Strokes.box(graphics, x + 8, at, LIST, LINE - 2, 3, valet.code() == picked ? 0xFF46505E : i == line ? 0xFF39414C : 0xFF2C323B);
            graphics.drawString(font, fit(font, valet.title(), LIST - 10), x + 13, at + 1, PALE, false);
            graphics.pose().pushPose();
            graphics.pose().translate(x + 13, at + 9.5F, 0.0F);
            graphics.pose().scale(0.7F, 0.7F, 1.0F);
            boolean over = valet.isOver(minecraft.level.getGameTime());
            graphics.drawString(font, fit(font, about(valet), Math.round((LIST - 10) / 0.7F)), 0, 0, state.driving() == valet.code() ? GREEN : over ? RED : DIM, false);
            graphics.pose().popPose();
        }
        if (valet() == null) {
            return;
        }
        int from = side();
        int wide = WIDE - LIST - 22;
        graphics.drawString(font, say("called"), from, y + 26, DIM, false);
        graphics.drawString(font, say("only"), from, y + 26 + ROW, DIM, false);
        List<Row> rows = rows();
        int over = rowAt(mouseX, mouseY);
        for (int i = 0; i < rows.size(); i++) {
            int at = y + 24 + (i + 2) * ROW;
            graphics.drawString(font, say("row." + rows.get(i).key), from, at + 2, DIM, false);
            Strokes.box(graphics, from + LABEL, at, wide - LABEL, ROW - 2, 3, i == over ? 0xFF4A5462 : 0xFF343B45);
            graphics.drawString(font, "<", from + LABEL + 5, at + 2, i == over && mouseX < from + LABEL + 12 && mouseX >= from + LABEL ? 0xFFFFFFFF : DIM, false);
            graphics.drawString(font, ">", from + wide - 10, at + 2, i == over && mouseX >= from + wide - 12 ? 0xFFFFFFFF : DIM, false);
            Component value = fit(font, rows.get(i).value, wide - LABEL - 28);
            graphics.drawString(font, value, from + LABEL + (wide - LABEL - font.width(value)) / 2, at + 2, PALE, false);
        }
        Valet valet = valet();
        if (valet.limits().far() > 0) {
            graphics.drawString(font, fit(font, say("from", valet.home().pos().getX(), valet.home().pos().getZ()), wide), from, y + 24 + 8 * ROW + 2, DIM, false);
        }
    }
}
