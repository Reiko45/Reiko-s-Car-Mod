package com.reiko.cars.client.stripe;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.custom.CustomCarCard;
import com.reiko.cars.network.StripeDipPayload;
import com.reiko.cars.network.StripePayload;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.stripe.Line;
import com.reiko.cars.stripe.Stripes;
import com.reiko.cars.stripe.StripingBrushItem;
import com.reiko.cars.stripe.StripingBrushItem.Dip;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The striper's paint box: a row of little pots, how the brush is held, and the rag. What's drawn is drawn on the car, not here. */
public final class StripeScreen extends Screen {
    private static final int WIDTH = 236;
    private static final int HEIGHT = 186;
    private static final int POT = 20;
    private static final int ACROSS = 11;
    private static final int LABEL = 0xFF404040;
    /** Lettering enamels, as sign painters have them; metals; and what shines in the dark. */
    private static final int[] ENAMELS = {0xF4EEE0, 0xFFFFFF, 0x17181B, 0x8C9196, 0xB3201F, 0x7A1426, 0xF26A1B, 0xF6B21B, 0xF7DE4B, 0xE8D9A8, 0x8A5A2B,
            0x1F7A3C, 0x9BD13C, 0x1F9E97, 0x9FE0D0, 0x1B57B5, 0x6FB7E8, 0x14234F, 0x6A2FA0, 0xB79BE6, 0xE8468F, 0xF7B6CC};
    private static final int[] LEAVES = {0xE8B93E, 0xDDE2E8, 0xD98A4E, 0xF3D9A0, 0x9FC4E0, 0xC76B78};
    private static final int[] GLOWS = {0x7CFF6B, 0x5CE6FF, 0xFF6BD6, 0xFFE25C, 0xFF6A3D};

    private final InteractionHand hand;
    private Dip dip;
    private int left;
    private int top;
    private EditBox hex;
    private Button wipe;
    private boolean sure;
    @Nullable
    private Component said;
    private boolean typing;

    private StripeScreen(InteractionHand hand, Dip dip) {
        super(Component.translatable("gui.reikocars.stripe.title"));
        this.hand = hand;
        this.dip = dip;
    }

    static void open(InteractionHand hand) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getItemInHand(hand).getItem() instanceof StripingBrushItem) {
            minecraft.setScreen(new StripeScreen(hand, StripingBrushItem.dip(minecraft.player.getItemInHand(hand))));
        }
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        int y = top + 104;
        hex = new EditBox(font, left + 8, y, 58, 16, Component.translatable("gui.reikocars.stripe.hex"));
        hex.setMaxLength(7);
        hex.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.stripe.hex")));
        typing = false;
        hex.setValue(String.format(Locale.ROOT, "#%06X", dip.color()));
        typing = true;
        hex.setResponder(text -> {
            String digits = text.startsWith("#") ? text.substring(1) : text;
            if (typing && digits.length() == 6 && digits.chars().allMatch(c -> Character.digit(c, 16) >= 0)) {
                dip = new Dip(Integer.parseInt(digits, 16), dip.sort(), dip.width(), dip.mirrored(), false);
            }
        });
        addRenderableWidget(hex);
        addRenderableWidget(new AbstractSliderButton(left + 70, y, 158, 16, Component.empty(), (dip.width() - Line.THINNEST) / (double) (Line.WIDEST - Line.THINNEST)) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("gui.reikocars.stripe.width", String.format(Locale.ROOT, "%.0f", dip.width() * 62.5F / Line.FINE)));
            }

            @Override
            protected void applyValue() {
                dip = dip.withWidth(Line.THINNEST + (int) Math.round(value * (Line.WIDEST - Line.THINNEST)));
            }
        });
        y += 20;
        Button[] both = new Button[1];
        both[0] = addRenderableWidget(Button.builder(both(), button -> {
            dip = new Dip(dip.color(), dip.sort(), dip.width(), !dip.mirrored(), dip.rag());
            button.setMessage(both());
        }).bounds(left + 8, y, 108, 18).tooltip(Tooltip.create(Component.translatable("gui.reikocars.stripe.both.about"))).build());
        addRenderableWidget(Button.builder(rag(), button -> {
            dip = new Dip(dip.color(), dip.sort(), dip.width(), dip.mirrored(), !dip.rag());
            button.setMessage(rag());
        }).bounds(left + 120, y, 108, 18).tooltip(Tooltip.create(Component.translatable("gui.reikocars.stripe.rag.about"))).build());
        y += 21;
        addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.stripe.copy"), button -> copy())
                .bounds(left + 8, y, 71, 18).tooltip(Tooltip.create(Component.translatable("gui.reikocars.stripe.copy.about"))).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.stripe.paste"), button -> paste())
                .bounds(left + 83, y, 71, 18).tooltip(Tooltip.create(Component.translatable("gui.reikocars.stripe.paste.about"))).build());
        wipe = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.stripe.clear"), button -> clear())
                .bounds(left + 158, y, 70, 18).tooltip(Tooltip.create(Component.translatable("gui.reikocars.stripe.clear.about"))).build());
        sure = false;
    }

    private Component both() {
        return Component.translatable(dip.mirrored() ? "gui.reikocars.stripe.both" : "gui.reikocars.stripe.one");
    }

    private Component rag() {
        return Component.translatable(dip.rag() ? "gui.reikocars.stripe.rag" : "gui.reikocars.stripe.brush");
    }

    // ---- the pots ----

    private record Pot(int color, Line.Sort sort, int x, int y) {
    }

    private Pot[] pots() {
        Pot[] out = new Pot[ENAMELS.length + LEAVES.length + GLOWS.length];
        int n = 0;
        for (int i = 0; i < ENAMELS.length; i++) {
            out[n++] = new Pot(ENAMELS[i], Line.Sort.ENAMEL, left + 8 + i % ACROSS * POT, top + 20 + i / ACROSS * POT);
        }
        for (int i = 0; i < LEAVES.length; i++) {
            out[n++] = new Pot(LEAVES[i], Line.Sort.LEAF, left + 8 + i * POT, top + 20 + 2 * POT);
        }
        for (int i = 0; i < GLOWS.length; i++) {
            out[n++] = new Pot(GLOWS[i], Line.Sort.GLOW, left + 8 + (LEAVES.length + i) * POT, top + 20 + 2 * POT);
        }
        return out;
    }

    @Nullable
    private Pot potAt(double x, double y) {
        for (Pot pot : pots()) {
            if (x >= pot.x && y >= pot.y && x < pot.x + POT - 2 && y < pot.y + POT - 2) {
                return pot;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        Pot pot = potAt(x, y);
        if (pot != null && button == 0) {
            dip = new Dip(pot.color, pot.sort, dip.width(), dip.mirrored(), false);
            rebuildWidgets();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.DYE_USE, 1.0F));
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        CustomCarCard.panel(graphics, left, top, WIDTH, HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, title, left + 8, top + 7, LABEL, false);
        Pot over = potAt(mouseX, mouseY);
        for (Pot pot : pots()) {
            pot(graphics, pot, pot.color == dip.color() && pot.sort == dip.sort() && !dip.rag(), pot == over);
        }
        sample(graphics, left + 8, top + 82, WIDTH - 16, 19);
        Component line = said != null ? said : Component.translatable("gui.reikocars.stripe.hint");
        graphics.drawString(font, line, left + 8, top + HEIGHT - 13, said != null ? 0xFF2E5C7D : 0xFF6B6B6B, false);
        if (over != null) {
            graphics.renderTooltip(font, Component.translatable("stripe.reikocars.sort." + over.sort.id()), mouseX, mouseY);
        }
    }

    /** A little tin with the lid off, seen from above and a bit from the front. */
    private static void pot(GuiGraphics graphics, Pot pot, boolean on, boolean over) {
        int x = pot.x;
        int y = pot.y;
        int color = 0xFF000000 | pot.color;
        graphics.fill(x + 1, y + 5, x + 17, y + 17, 0xFF8F959B);
        graphics.fill(x + 1, y + 5, x + 4, y + 17, 0xFFC4C9CE);
        graphics.fill(x + 14, y + 5, x + 17, y + 17, 0xFF6F757B);
        graphics.fill(x + 1, y + 9, x + 17, y + 14, color);
        graphics.fill(x + 1, y + 9, x + 4, y + 14, mix(pot.color, 0xFFFFFF, 0.35F));
        graphics.fill(x + 14, y + 9, x + 17, y + 14, mix(pot.color, 0, 0.3F));
        graphics.fill(x + 2, y + 1, x + 16, y + 7, 0xFFD5D9DD);
        graphics.fill(x + 1, y + 2, x + 17, y + 6, 0xFFD5D9DD);
        graphics.fill(x + 3, y + 2, x + 15, y + 6, color);
        if (pot.sort == Line.Sort.LEAF) { // it catches the light
            graphics.fill(x + 4, y + 2, x + 8, y + 4, mix(pot.color, 0xFFFFFF, 0.6F));
            graphics.fill(x + 10, y + 4, x + 14, y + 6, mix(pot.color, 0, 0.25F));
        } else if (pot.sort == Line.Sort.GLOW) {
            graphics.fill(x - 1, y - 1, x + 19, y + 19, 0x30000000 | pot.color);
        } else {
            graphics.fill(x + 4, y + 3, x + 7, y + 4, mix(pot.color, 0xFFFFFF, 0.5F));
        }
        if (on || over) {
            graphics.renderOutline(x - 1, y - 1, POT, POT, on ? 0xFF2E5C7D : 0xFFFFFFFF);
        }
    }

    private static int mix(int a, int b, float t) {
        int out = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out = out << 8 | Mth.lerpInt(t, a >> shift & 255, b >> shift & 255);
        }
        return out;
    }

    /** What it'd leave on a dark panel, at about the size it is from close by. */
    private void sample(GuiGraphics graphics, int x, int y, int wide, int high) {
        graphics.fill(x, y, x + wide, y + high, 0xFF20242C);
        graphics.fill(x, y, x + wide, y + 1, 0xFF3A414D);
        if (dip.rag()) {
            graphics.drawCenteredString(font, Component.translatable("gui.reikocars.stripe.rag"), x + wide / 2, y + 6, 0xFFB9B4A8);
            return;
        }
        float thick = dip.width() * 7.0F / Line.FINE;
        int from = x + 10;
        int to = x + wide - 10;
        for (int i = from; i < to; i++) {
            float t = (i - from) / (float) (to - from);
            float ends = Mth.clamp(Math.min(t, 1.0F - t) * 5.0F, 0.0F, 1.0F);
            float half = thick * (1.0F - (1.0F - ends) * (1.0F - ends)) / 2.0F;
            float middle = y + high / 2.0F + Mth.sin(t * Mth.TWO_PI * 1.5F) * 3.0F * ends;
            int a = Math.round(middle - half);
            graphics.fill(i, a, i + 1, Math.max(a + 1, Math.round(middle + half)), dip.sort() == Line.Sort.LEAF ? mix(dip.color(), i / 9 % 2 == 0 ? 0xFFFFFF : 0, 0.18F) : 0xFF000000 | dip.color());
        }
    }

    // ---- the car it's for ----

    @Nullable
    private CarEntity car() {
        CarEntity car = StripeHands.nearest(minecraft.player);
        if (car == null) {
            said = Component.translatable("gui.reikocars.stripe.no_car");
        }
        return car;
    }

    private void copy() {
        CarEntity car = car();
        if (car != null) {
            if (car.stripes().isNone()) {
                said = Component.translatable("gui.reikocars.stripe.none");
            } else {
                minecraft.keyboardHandler.setClipboard(car.stripes().code());
                said = Component.translatable("gui.reikocars.stripe.copied");
            }
        }
    }

    private void paste() {
        Stripes read = Stripes.read(minecraft.keyboardHandler.getClipboard());
        if (read == null || read.isNone()) {
            said = Component.translatable("gui.reikocars.stripe.not_a_code");
            return;
        }
        CarEntity car = car();
        if (car != null) {
            PacketDistributor.sendToServer(new StripePayload(car.getId(), StripePayload.COPY, read, hand == InteractionHand.MAIN_HAND));
            said = Component.translatable("gui.reikocars.stripe.pasted", car.getName());
        }
    }

    private void clear() {
        if (!sure) {
            sure = true;
            wipe.setMessage(Component.translatable("gui.reikocars.stripe.sure"));
            return;
        }
        sure = false;
        wipe.setMessage(Component.translatable("gui.reikocars.stripe.clear"));
        CarEntity car = car();
        if (car != null) {
            PacketDistributor.sendToServer(new StripePayload(car.getId(), StripePayload.CLEAR, Stripes.NONE, hand == InteractionHand.MAIN_HAND));
            said = Component.translatable("gui.reikocars.stripe.cleared", car.getName());
        }
    }

    @Override
    public void removed() {
        ItemStack held = minecraft.player.getItemInHand(hand);
        if (held.getItem() instanceof StripingBrushItem && !dip.equals(StripingBrushItem.dip(held))) {
            held.set(ModDataComponents.STRIPING.get(), dip);
            PacketDistributor.sendToServer(new StripeDipPayload(dip, hand == InteractionHand.MAIN_HAND));
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!hex.isFocused() && minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
