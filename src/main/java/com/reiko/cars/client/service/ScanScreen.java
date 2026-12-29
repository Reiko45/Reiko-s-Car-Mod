package com.reiko.cars.client.service;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.network.ServicePayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.service.Code;
import com.reiko.cars.service.Reading;
import com.reiko.cars.service.Service;
import com.reiko.cars.service.Servicing;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The scan tool, plugged into a car: the trouble codes it's storing, and what its computer measures as it runs, next to what that should
 * be. A ready-made car's computer has only its wear to tell of.
 */
public final class ScanScreen extends Screen {
    private static final int WIDTH = 284;
    private static final int HEIGHT = 208;
    private static final int SHELL = 0xFF25282D;
    private static final int GRIP = 0xFFE07B1A;
    private static final int GLASS = 0xFF0B1A24;
    private static final int BRIGHT = 0xFFDDF3FF;
    private static final int DIM = 0xFF7FA3B5;
    private static final int GOOD = 0xFF6CE08A;
    private static final int LOW = 0xFFFFC247;
    private static final int BAD = 0xFFFF6A55;
    private static final int[] STATES = {GOOD, LOW, BAD};

    private final CarEntity car;
    private boolean live;
    private int left;
    private int top;
    private int scroll;
    /** How far down the list goes, from the last time it was drawn. */
    private int overflow;
    private int age;

    public ScanScreen(CarEntity car, boolean live) {
        super(Component.translatable("item.reikocars.scan_tool"));
        this.car = car;
        this.live = live;
    }

    private static Component text(String key, Object... with) {
        return Component.translatable("service.reikocars.scan." + key, with);
    }

    // ---------------------------------------------------------------- its keys

    /** One of the tool's own rubber keys. */
    private static final class Key extends AbstractWidget {
        private final Runnable press;
        private final java.util.function.BooleanSupplier lit;

        private Key(int x, int y, int width, Component label, java.util.function.BooleanSupplier lit, Runnable press) {
            super(x, y, width, 16, label);
            this.press = press;
            this.lit = lit;
        }

        @Override
        public void onClick(double x, double y) {
            press.run();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean on = lit.getAsBoolean();
            int face = !active ? 0xFF33373D : on ? 0xFFE07B1A : isHoveredOrFocused() ? 0xFF5A616B : 0xFF454B54;
            graphics.fill(getX(), getY(), getX() + width, getY() + height, 0xFF121417);
            graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 2, face);
            graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + 2, 0x40FFFFFF);
            var font = net.minecraft.client.Minecraft.getInstance().font;
            graphics.drawString(font, getMessage(), getX() + (width - font.width(getMessage())) / 2, getY() + 4, active ? 0xFFFFFFFF : 0xFF7B828C, false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        if (car instanceof CustomCar custom) {
            int y = top + HEIGHT - 22;
            addRenderableWidget(new Key(left + 14, y, 82, text("codes"), () -> !live, () -> turn(false)));
            addRenderableWidget(new Key(left + 100, y, 82, text("live"), () -> live, () -> turn(true)));
            Key clear = new Key(left + 186, y, 84, text("clear"), () -> false, () -> {
                PacketDistributor.sendToServer(new ServicePayload(custom.getId(), ServicePayload.CLEAR));
                scroll = 0;
            });
            clear.active = custom.service().isLit();
            addRenderableWidget(clear);
            this.clear = clear;
        }
    }

    private Key clear;

    private void turn(boolean live) {
        this.live = live;
        scroll = 0;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.SCANNER_BEEP.get(), 1.0F, 0.4F));
    }

    @Override
    public void tick() {
        age++;
        double far = car.length() / 2.0 + 7.0;
        if (!car.isAlive() || minecraft.player == null || minecraft.player.getVehicle() != car && minecraft.player.distanceToSqr(car) > far * far) {
            onClose();
        } else if (clear != null) {
            clear.active = ((CustomCar) car).service().isLit();
        }
    }

    // ---------------------------------------------------------------- what it shows

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // (No blur and hardly any shade: with live data up, somebody may be driving.)
        graphics.fill(left + 3, top, left + WIDTH - 3, top + HEIGHT, 0xFF0C0D0F);
        graphics.fill(left, top + 3, left + WIDTH, top + HEIGHT - 3, 0xFF0C0D0F);
        graphics.fill(left + 1, top + 4, left + WIDTH - 1, top + HEIGHT - 4, SHELL);
        graphics.fill(left + 4, top + 1, left + WIDTH - 4, top + HEIGHT - 1, SHELL);
        for (int side = 0; side < 2; side++) { // rubber corners
            int x = side == 0 ? left + 1 : left + WIDTH - 8;
            graphics.fill(x, top + 4, x + 7, top + 34, GRIP);
            graphics.fill(x, top + HEIGHT - 34, x + 7, top + HEIGHT - 4, GRIP);
        }
        graphics.fill(left + 11, top + 17, left + WIDTH - 11, top + HEIGHT - 27, 0xFF060A0D);
        graphics.fill(left + 12, top + 18, left + WIDTH - 12, top + HEIGHT - 28, GLASS);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, title, left + 14, top + 6, 0xFFE9ECF0, false);
        Component name = car.getDisplayName();
        String fits = font.plainSubstrByWidth(name.getString(), WIDTH - 40 - font.width(title));
        graphics.drawString(font, fits, left + WIDTH - 14 - font.width(fits), top + 6, 0xFFAEB6C0, false);
        int x = left + 17;
        int from = top + 21;
        int to = top + HEIGHT - 30;
        graphics.enableScissor(left + 12, from - 2, left + WIDTH - 12, to + 1);
        int y = from - scroll;
        int end = !(car instanceof CustomCar custom) ? readyMade(graphics, x, y) : !Servicing.isOn() ? wrap(graphics, text("off"), x, y, DIM) : live ? live(graphics, custom, x, y) : codes(graphics, custom, x, y);
        graphics.disableScissor();
        overflow = Math.max(0, end - y - (to - from));
        scroll = Math.min(scroll, overflow);
        if (overflow > 0) {
            int high = to - from;
            int bar = Math.max(12, high * high / (high + overflow));
            int at = from + (high - bar) * scroll / overflow;
            graphics.fill(left + WIDTH - 15, from, left + WIDTH - 13, to, 0x30FFFFFF);
            graphics.fill(left + WIDTH - 15, at, left + WIDTH - 13, at + bar, 0xA0DDF3FF);
        }
    }

    private int wrap(GuiGraphics graphics, Component text, int x, int y, int color) {
        for (FormattedCharSequence line : font.split(text, WIDTH - 40 - (x - left - 17))) {
            graphics.drawString(font, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    private int codes(GuiGraphics graphics, CustomCar custom, int x, int y) {
        Service is = custom.service();
        List<String> numbers = new ArrayList<>();
        List<Code> codes = new ArrayList<>();
        List<Component> says = new ArrayList<>();
        for (int i = 0; i < Service.CYLINDERS; i++) {
            if ((is.misfires() & 1 << i) != 0) {
                numbers.add(Code.misfire(i));
                codes.add(Code.MISFIRE);
                says.add(Code.MISFIRE.says(i + 1));
            }
        }
        for (Code code : Code.ALL) {
            if (code != Code.MISFIRE && (is.codes() & code.bit()) != 0) {
                numbers.add(code.number);
                codes.add(code);
                says.add(code.says());
            }
        }
        if (codes.isEmpty()) {
            graphics.drawString(font, text("no_codes"), x, y, GOOD, false);
            return wrap(graphics, text(custom.isElectric() ? "no_codes_electric" : custom.isEngineRunning() ? "no_codes_running" : "no_codes_off"), x, y + 13, DIM);
        }
        graphics.drawString(font, text(codes.size() == 1 ? "one_code" : "some_codes", codes.size()), x, y, LOW, false);
        y += 14;
        for (int i = 0; i < codes.size(); i++) {
            graphics.drawString(font, numbers.get(i), x, y, LOW, false);
            y = wrap(graphics, says.get(i), x + 36, y, BRIGHT);
            if (i + 1 == codes.size() || codes.get(i + 1) != codes.get(i)) { // (said once, for however many cylinders)
                y = wrap(graphics, codes.get(i).couldBe(), x + 36, y, DIM) + 4;
            }
        }
        return y;
    }

    private int live(GuiGraphics graphics, CustomCar custom, int x, int y) {
        boolean running = custom.isEngineRunning();
        boolean engine = !custom.isElectric() && custom.symptoms().cylinders > 0;
        if (engine) {
            graphics.drawString(font, text(running ? "running" : "as_it_ran"), x, y, running ? GOOD : DIM, false);
            y += 13;
        }
        int right = left + WIDTH - 19;
        int middle = left + 172;
        graphics.drawString(font, text("reads"), middle - 4 - font.width(text("reads")), y, DIM, false);
        graphics.drawString(font, text("usual"), middle + 6, y, DIM, false);
        y += 11;
        double rpm = running ? custom.revs().rpm() : custom.stats().engine.idle;
        int row = 0;
        for (Reading reading : Reading.of(custom, rpm, running ? custom.revs().pedal() : 0.0, age, CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.MPH)) {
            if (row++ % 2 == 0) {
                graphics.fill(x - 3, y - 1, right + 2, y + 9, 0x18FFFFFF);
            }
            graphics.drawString(font, reading.label(), x, y, BRIGHT, false);
            graphics.drawString(font, reading.value(), middle - 4 - font.width(reading.value()), y, STATES[reading.off()], false);
            graphics.drawString(font, reading.usual(), middle + 6, y, DIM, false);
            y += 10;
        }
        return engine ? cylinders(graphics, custom, running, x, y + 4, right) : y;
    }

    /** A bar for each cylinder: how much of its share of the work it does. */
    private int cylinders(GuiGraphics graphics, CustomCar custom, boolean running, int x, int y, int right) {
        graphics.drawString(font, text("cylinders"), x, y, BRIGHT, false);
        y += 11;
        float[] does = Reading.cylinders(custom);
        int wide = Math.min(24, (right - x) / does.length);
        for (int i = 0; i < does.length; i++) {
            float now = does[i];
            if (running && now > 0.0F) { // (none of them ever does quite the same twice)
                now -= (now < 0.9F ? 0.3F : 0.05F) * Mth.abs(Mth.sin(age * (0.31F + 0.07F * i) + i * 1.7F));
            }
            int at = x + i * wide;
            graphics.fill(at, y, at + wide - 3, y + 22, 0x30FFFFFF);
            graphics.fill(at, y + 22 - Math.max(1, Math.round(22 * now)), at + wide - 3, y + 22, does[i] >= 1.0F ? GOOD : does[i] > 0.0F ? LOW : BAD);
            String number = Integer.toString(i + 1);
            graphics.drawString(font, number, at + (wide - 3 - font.width(number)) / 2 + 1, y + 24, does[i] >= 1.0F ? DIM : does[i] > 0.0F ? LOW : BAD, false);
        }
        return y + 36;
    }

    /** What a car that isn't put together by hand has to say. */
    private int readyMade(GuiGraphics graphics, int x, int y) {
        CarCondition is = car.condition();
        Part broken = is.brokenPart();
        graphics.drawString(font, broken != null ? text("broken", broken.displayName()) : text("fine"), x, y, broken != null ? BAD : GOOD, false);
        y += 15;
        int right = left + WIDTH - 19;
        for (Part part : Part.WEAR) {
            if (!car.hasPart(part)) {
                continue;
            }
            float left = is.get(part);
            int color = left < 0.15F ? BAD : left < 0.4F ? LOW : GOOD;
            graphics.drawString(font, part.displayName(), x, y, BRIGHT, false);
            String percent = Mth.ceil(left * 100.0F) + "%";
            graphics.drawString(font, percent, right - font.width(percent), y, color, false);
            graphics.fill(x + 62, y + 1, right - 30, y + 7, 0x30FFFFFF);
            graphics.fill(x + 62, y + 1, x + 62 + Math.round((right - 92 - x) * left), y + 7, color);
            y += 13;
        }
        return wrap(graphics, text("ready_made"), x, y + 5, DIM);
    }

    // ---------------------------------------------------------------- the rest of a screen

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double across, double down) {
        scroll = Mth.clamp(scroll - (int) Math.round(down * 12.0), 0, overflow);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
