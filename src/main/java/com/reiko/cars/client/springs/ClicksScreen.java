package com.reiko.cars.client.springs;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.ClicksPayload;
import com.reiko.cars.setup.Handling;
import com.reiko.cars.springs.BikeRide;
import com.reiko.cars.springs.Clicks;
import com.reiko.cars.springs.Spannering;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A Shock Spanner's screen: what there is to turn at the front of a car or a motorcycle, and at the back of it, and how it rides for all that. On a motorcycle there's a bar for how far
 * down it sits with somebody on it, which is where everybody starts.
 */
public final class ClicksScreen extends Screen {
    private static final int WIDTH = 330;
    private static final int HEIGHT = 208;
    private static final int COLUMN = 157;
    private static final int INK = 0xFFF1F3F6;
    private static final int SAYS = 0xFFAEB7C2;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC247;
    private static final int[] KNOBS = {0xFFB9BEC7, 0xFFD8322C, 0xFF2F72EA, 0xFFD8322C};

    private final CustomCar car;
    private int left;
    private int top;

    private ClicksScreen(CustomCar car) {
        super(Component.translatable("item.reikocars.shock_spanner"));
        this.car = car;
    }

    public static void open(CustomCar car) {
        Minecraft.getInstance().setScreen(new ClicksScreen(car));
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.clicks." + key, with);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int x(boolean front) {
        return left + (front ? 6 : 6 + COLUMN + 4);
    }

    /** The knobs there are at that end, in the order they're drawn. */
    private int[] knobs(boolean front) {
        PartSlot slot = Spannering.slot(car.build(), front);
        if (slot == null) {
            return new int[0];
        }
        CustomPart part = car.build().part(slot);
        return java.util.stream.IntStream.range(0, Spannering.KNOBS).filter(knob -> Spannering.most(part, knob) > 0).toArray();
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        for (boolean front : new boolean[] {true, false}) {
            int[] knobs = knobs(front);
            for (int i = 0; i < knobs.length; i++) {
                int knob = knobs[i];
                int y = top + 44 + i * 26;
                addRenderableWidget(Button.builder(Component.literal("-"), button -> turn(front, knob, -1)).bounds(x(front) + COLUMN - 42, y + 1, 18, 16).build());
                addRenderableWidget(Button.builder(Component.literal("+"), button -> turn(front, knob, 1)).bounds(x(front) + COLUMN - 22, y + 1, 18, 16).build());
            }
        }
    }

    /** That knob, so many clicks round. */
    public void turn(boolean front, int knob, int by) {
        PartSlot slot = Spannering.slot(car.build(), front);
        if (slot != null) {
            PacketDistributor.sendToServer(new ClicksPayload(car.getId(), front, knob, Spannering.get(car.build().get(slot), knob) + by));
        }
    }

    private int at(boolean front, double mouseX, double mouseY) {
        int i = Mth.floor((mouseY - top - 42) / 26.0);
        int[] knobs = knobs(front);
        return mouseX < x(front) || mouseX >= x(front) + COLUMN || i < 0 || i >= knobs.length ? -1 : knobs[i];
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
        for (boolean front : new boolean[] {true, false}) {
            int knob = at(front, mouseX, mouseY);
            if (knob >= 0 && byY != 0.0) {
                turn(front, knob, byY > 0.0 ? 1 : -1);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, byX, byY);
    }

    @Override
    public void tick() {
        if (minecraft.player == null || !Spannering.isAtIt(minecraft.player, car)) {
            onClose();
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF2B3038);
        for (boolean front : new boolean[] {true, false}) {
            graphics.fill(x(front), top + 20, x(front) + COLUMN, top + HEIGHT - 26, 0xFF1C2128);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, say("title", car.getDisplayName()), left + 8, top + 7, INK, false);
        Handling handling = car.handling();
        String says = null;
        for (boolean front : new boolean[] {true, false}) {
            String worst = end(graphics, handling, front);
            says = says == null || says.equals("good") ? worst == null ? says : worst : says;
        }
        Component advice = Component.translatable("springs.reikocars.advice." + (says == null ? "good" : says));
        List<FormattedCharSequence> lines = font.split(advice, WIDTH - 16);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            graphics.drawString(font, lines.get(i), left + 8, top + HEIGHT - 22 + i * 10, SAYS, false);
        }
        for (boolean front : new boolean[] {true, false}) {
            int knob = at(front, mouseX, mouseY);
            if (knob >= 0 && mouseX < x(front) + COLUMN - 44) {
                graphics.renderTooltip(font, font.split(knob == Spannering.BOTH ? Component.translatable("springs.reikocars.knob.both.about") : Clicks.Which.values()[knob].about(), 190), mouseX, mouseY);
            }
        }
    }

    /** What's at that end, and how it's doing: the end of a language key for that, or null if there's nothing there to set. */
    @Nullable
    private String end(GuiGraphics graphics, Handling handling, boolean front) {
        Build build = car.build();
        PartSlot slot = Spannering.slot(build, front);
        int x = x(front);
        if (slot == null) {
            graphics.drawString(font, say(front ? "front" : "back"), x + 6, top + 25, INK, false);
            List<FormattedCharSequence> lines = font.split(say("nothing"), COLUMN - 12);
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), x + 6, top + 48 + i * 10, SAYS, false);
            }
            return null;
        }
        Fitted fitted = build.get(slot);
        graphics.drawString(font, say(front ? "front" : "back"), x + 6, top + 25, INK, false);
        Component name = fitted.part().displayName();
        FormattedCharSequence short_ = net.minecraft.locale.Language.getInstance().getVisualOrder(font.substrByWidth(name, COLUMN - 52));
        graphics.drawString(font, short_, x + COLUMN - 6 - font.width(short_), top + 25, SAYS, false);
        int[] knobs = knobs(front);
        for (int i = 0; i < knobs.length; i++) {
            int knob = knobs[i];
            int y = top + 44 + i * 26;
            int at = Spannering.get(fitted, knob);
            int most = Spannering.most(fitted.part(), knob);
            // The knob itself, with a slot across it that turns as it does.
            float a = (float) at / Math.max(1, most) * 2.4F;
            graphics.drawManaged(() -> {
                Ink.disc(graphics, x + 15, y + 9, 9.0F, 0xFF0D0E10);
                Ink.disc(graphics, x + 15, y + 9, 8.0F, KNOBS[knob]);
                Ink.disc(graphics, x + 15, y + 9, 6.0F, Ink.shade(KNOBS[knob], 0.82F));
                Ink.line(graphics, x + 15 - Mth.sin(a) * 6.5F, y + 9 + Mth.cos(a) * 6.5F, x + 15 + Mth.sin(a) * 6.5F, y + 9 - Mth.cos(a) * 6.5F, 2.0F, 0xFF15181C);
            });
            Component called = knob == Spannering.BOTH ? Component.translatable("springs.reikocars.knob.both") : Clicks.Which.values()[knob].displayName();
            graphics.drawString(font, called, x + 29, y + 1, INK, false);
            graphics.drawString(font, Clicks.text(knob == Spannering.BOTH ? Clicks.Which.REBOUND : Clicks.Which.values()[knob], at), x + 29, y + 11, at == 0 ? SAYS : AMBER, false);
        }
        String verdict = Spannering.verdict(handling, front);
        int y = top + HEIGHT - 74;
        if (handling.bike != null) {
            BikeRide.End end = front ? handling.bike.front : handling.bike.back;
            // How far down it sits: right out at one end of the bar, right down at the other.
            int from = x + 6;
            int to = x + COLUMN - 6;
            graphics.drawString(font, say("sag", Math.round(end.sag * 100.0)), from, y, INK, false);
            graphics.fill(from - 1, y + 11, to + 1, y + 20, 0xFF0A0B0D);
            graphics.fill(from, y + 12, to, y + 19, 0xFF39414B);
            graphics.fill(from + (int) ((BikeRide.SAG - 0.045) * (to - from)), y + 12, from + (int) ((BikeRide.SAG + 0.045) * (to - from)), y + 19, 0xFF2F6B41);
            int now = from + (int) (Mth.clamp(end.sag, 0.0, 1.0) * (to - from));
            graphics.fill(now - 1, y + 9, now + 1, y + 22, INK);
        } else {
            double damped = (front ? handling.front : handling.back).damped;
            int from = x + 6;
            int to = x + COLUMN - 6;
            graphics.drawString(font, say("damped"), from, y, INK, false);
            graphics.fill(from - 1, y + 11, to + 1, y + 20, 0xFF0A0B0D);
            graphics.fill(from, y + 12, to, y + 19, 0xFF39414B);
            graphics.fill(from + (int) (place(0.75) * (to - from)), y + 12, from + (int) (place(1.3) * (to - from)), y + 19, 0xFF2F6B41);
            int now = from + (int) (place(damped) * (to - from));
            graphics.fill(now - 1, y + 9, now + 1, y + 22, INK);
        }
        graphics.drawString(font, Component.translatable("springs.reikocars.verdict." + verdict), x + 6, y + 27, verdict.equals("good") ? GREEN : AMBER, false);
        return verdict;
    }

    /** Where on the bar shocks that are so many times as strong as their springs want are: right ones in the middle, half as strong and twice as strong as far from that as each other. */
    private static double place(double damped) {
        return Mth.clamp(0.5 + Math.log(Math.max(0.05, damped)) / Math.log(2.0) * 0.33, 0.0, 1.0);
    }
}
