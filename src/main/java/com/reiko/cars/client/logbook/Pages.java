package com.reiko.cars.client.logbook;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.CarRegister;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** What the logbook's screens are drawn with: an open book in a leather cover, buttons printed on its pages, and distances and speeds in words. */
final class Pages {
    static final int WIDTH = 312;
    static final int HEIGHT = 212;
    /** Where the writing starts on each page, and how wide a page is for it. */
    static final int LEFT = 13;
    static final int RIGHT = 164;
    static final int PAGE = 135;
    static final int TOP = 12;
    static final int BOTTOM = HEIGHT - 12;

    static final int INK = 0xFF33281E;
    static final int FADED = 0xFF857660;
    static final int RULE = 0xFFD9CBAC;
    static final int PAPER = 0xFFF4EBD6;
    static final int SHADE = 0xFFE9DDC2;
    static final int RED = 0xFFA82A20;
    static final int GREEN = 0xFF2E7D32;

    private Pages() {
    }

    /** The open book. */
    static void book(GuiGraphics graphics, int x, int y) {
        graphics.fill(x + 1, y, x + WIDTH - 1, y + HEIGHT, 0xFF2E1B10);
        graphics.fill(x, y + 1, x + WIDTH, y + HEIGHT - 1, 0xFF2E1B10);
        graphics.fill(x + 1, y + 1, x + WIDTH - 1, y + HEIGHT - 1, 0xFF6E4326);
        graphics.fill(x + 2, y + 2, x + WIDTH - 2, y + HEIGHT - 2, 0xFF5C3720);
        for (int i = 0; i < 3; i++) { // the edges of the pages underneath
            graphics.fill(x + 4 + i, y + 5 + i, x + WIDTH - 4 - i, y + HEIGHT - 5 + (i == 0 ? 1 : 0), i % 2 == 0 ? 0xFFCFC0A0 : 0xFFE2D6BA);
        }
        graphics.fill(x + 7, y + 7, x + WIDTH - 7, y + HEIGHT - 6, PAPER);
        int middle = x + WIDTH / 2;
        for (int i = 0; i < 9; i++) { // where they go down into the binding
            int shade = (int) (0x46 * Math.pow(1.0 - i / 9.0, 1.6)) << 24 | 0x4A3018;
            graphics.fill(middle - i - 1, y + 7, middle - i, y + HEIGHT - 6, shade);
            graphics.fill(middle + i, y + 7, middle + i + 1, y + HEIGHT - 6, shade);
        }
    }

    static FormattedCharSequence fit(Font font, Component text, int width) {
        if (font.width(text) <= width) {
            return text.getVisualOrderText();
        }
        FormattedText cut = font.substrByWidth(text, Math.max(0, width - font.width("...")));
        return Language.getInstance().getVisualOrder(FormattedText.composite(cut, FormattedText.of("...")));
    }

    /** Text at {@code scale} of its size. */
    static void small(GuiGraphics graphics, Font font, FormattedCharSequence text, float x, float y, float scale, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    /** A gauge {@code width} long, {@code full} 0 to 1. */
    static void gauge(GuiGraphics graphics, int x, int y, int width, float full, int color) {
        graphics.fill(x, y, x + width, y + 4, 0xFF4B3D2C);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 3, 0xFFCDBE9E);
        int in = Math.round((width - 2) * Mth.clamp(full, 0.0F, 1.0F));
        graphics.fill(x + 1, y + 1, x + 1 + in, y + 3, color);
    }

    static int howFull(float full) {
        return full < 0.2F ? 0xFFC62828 : full < 0.45F ? 0xFFE09A1A : 0xFF3F8F46;
    }

    // ---- in words ----

    private static boolean metric() {
        return CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.KMH;
    }

    /** {@code blocks}, in miles or kilometers, whichever the player's speeds are in. */
    static double far(double blocks) {
        return blocks / (metric() ? 1_000.0 : CarLog.MILE);
    }

    static String unit() {
        return metric() ? "km" : "mi";
    }

    static Component distance(double blocks) {
        return Component.translatable("gui.reikocars.logbook." + unit(), number(far(blocks)));
    }

    /** With a decimal while it's worth one. (Always rounded down, as an odometer is.) */
    static String number(double value) {
        return String.format(Locale.ROOT, value < 1_000.0 ? "%.1f" : "%,.0f", Math.floor(value * 10.0 + 1.0E-6) / 10.0);
    }

    /** {@code pace}, in blocks a tick. */
    static Component speed(double pace) {
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        return Component.literal(Math.round(pace * unit.perBlockPerTick) + " ").append(Component.translatable(unit.translationKey));
    }

    static Component name(CarRegister.Entry car) {
        return car.name().isEmpty() ? Component.translatable("entity.reikocars." + car.type().id()) : Component.literal(car.name());
    }

    /** What a dimension's called: its id's last part, tidied up, as there's no translations for them. */
    static Component dimension(ResourceKey<Level> dimension) {
        String path = dimension.location().getPath();
        return Component.translatableWithFallback(dimension.location().toLanguageKey("dimension"), org.apache.commons.lang3.StringUtils.capitalize(path.replace("the_", "").replace('_', ' ')));
    }

    // ---- the car itself ----

    /** Its picture for the inventory, in its paint. */
    static ItemStack item(CarRegister.Entry front) {
        ItemStack stack = new ItemStack(ModItems.car(front.type()));
        if (front.color() != front.type().defaultColor) {
            Paint.put(stack, front.color());
        }
        return stack;
    }

    /** {@code front}'s car, if it's near enough for this client to know of. */
    @Nullable
    static CarEntity find(CarRegister.Entry front) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.level.dimension().equals(front.pos().dimension())) {
            return null;
        }
        for (net.minecraft.world.entity.Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof CarEntity car && car.getUUID().equals(front.car())) {
                return car;
            }
        }
        return null;
    }

    /** A picture of it, just as it is if it's about; otherwise, one like it. */
    static void picture(GuiGraphics graphics, CarRegister.Entry front, @Nullable CarEntity car, float cx, float cy, float width, float yaw) {
        CarType type = front.type();
        if (car != null && !car.isRemoved()) {
            CarRenderer.preview(graphics, car, car.color(), cx, cy, width, yaw);
        } else if (type.isCustom()) {
            FrameKind frame = FrameKind.of(type);
            if (frame != null) {
                PartPreview.draw(graphics, type, frame.stock, front.color(), Livery.PLAIN, cx, cy, width, yaw);
            }
        } else {
            graphics.pose().pushPose();
            graphics.pose().translate(cx, cy, 100.0F);
            graphics.pose().scale(width / 20.0F, width / 20.0F, 1.0F);
            graphics.renderItem(item(front), -8, -8);
            graphics.pose().popPose();
        }
    }

    /** Words printed on a page that do something: underlined with the pointer on them, and inked in when they're what's shown. */
    static final class Ink extends AbstractButton {
        private final Runnable press;
        private final BooleanSupplier chosen;
        private final boolean tab;

        Ink(int x, int y, int width, int height, Component text, boolean tab, BooleanSupplier chosen, Runnable press) {
            super(x, y, width, height, text);
            this.tab = tab;
            this.chosen = chosen;
            this.press = press;
        }

        @Override
        public void onPress() {
            press.run();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            Font font = Minecraft.getInstance().font;
            boolean on = chosen.getAsBoolean();
            int x0 = getX();
            int y0 = getY();
            int x1 = x0 + getWidth();
            int y1 = y0 + getHeight();
            boolean hot = active && isHoveredOrFocused();
            if (tab) {
                graphics.fill(x0, y0, x1, y1, on ? 0xFF5C3720 : hot ? 0xFFDCCBA4 : SHADE);
            } else {
                graphics.fill(x0, y0, x1, y1, active ? 0xFF7A6A50 : 0xFFC4B695);
                graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, !active ? SHADE : hot ? 0xFFFFF9EA : 0xFFE5D7B6);
            }
            float scale = Mth.clamp((getWidth() - 4.0F) / Math.max(1, font.width(getMessage())), 0.7F, 1.0F); // (a long word's written smaller)
            FormattedCharSequence text = fit(font, getMessage(), (int) Math.ceil((getWidth() - 4) / scale));
            small(graphics, font, text, x0 + (getWidth() - font.width(text) * scale) / 2.0F, y0 + (getHeight() - 8.0F * scale) / 2.0F, scale, on && tab ? 0xFFF7EBCF : active ? INK : 0xFFA2947A);
            if (hot && isFocused()) {
                graphics.renderOutline(x0 - 1, y0 - 1, getWidth() + 2, getHeight() + 2, 0xFF5C3720);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }
}
