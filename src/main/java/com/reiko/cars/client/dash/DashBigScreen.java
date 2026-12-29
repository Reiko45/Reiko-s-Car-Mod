package com.reiko.cars.client.dash;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** The dash screen as big as there's room for: the same one, but easier to read and to touch; the map can be dragged round, and places given names. */
public final class DashBigScreen extends Screen {
    private static final float EDGE = 7.0F;

    /** Where the mouse went down on it, in its points, and whether it's been dragged since. */
    @Nullable
    private float[] down;
    private boolean dragged;
    private double mouseX = -1.0;
    private double mouseY = -1.0;

    // Asking what to call something.
    @Nullable
    private Consumer<String> then;
    private Component asking = Component.empty();
    @Nullable
    private EditBox name;

    public DashBigScreen() {
        super(Component.translatable("dash.reikocars.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Nullable
    private static ScreenFace face() {
        CustomCar car = DashClient.car();
        return car == null || !car.build().has(PartSlot.DASH_SCREEN) ? null : ScreenFace.of(car.build().part(PartSlot.DASH_SCREEN));
    }

    /** How many of the screen's points there are to one of its. */
    float size(ScreenFace face) {
        return Math.min((width - 40.0F) / face.across(), (height - 44.0F) / face.down());
    }

    private float left(ScreenFace face) {
        return (width - face.across() * size(face)) / 2.0F;
    }

    private float top(ScreenFace face) {
        return (height - 12.0F - face.down() * size(face)) / 2.0F;
    }

    /** Where on this screen a point of it is: for the pictures of the mod. */
    public double[] place(ScreenFace face, float x, float y) {
        return new double[] {left(face) + x * size(face), top(face) + y * size(face)};
    }

    /** Where the mouse is on it, or null if it's off to one side. */
    @Nullable
    float[] pointed(ScreenFace face) {
        return then != null ? null : on(face, mouseX, mouseY);
    }

    @Nullable
    private float[] on(ScreenFace face, double mouseX, double mouseY) {
        float x = ((float) mouseX - left(face)) / size(face);
        float y = ((float) mouseY - top(face)) / size(face);
        return x < 0.0F || y < 0.0F || x >= face.across() || y >= face.down() ? null : new float[] {x, y};
    }

    void ask(Component title, String usual, Consumer<String> then) {
        this.then = then;
        asking = title;
        name = addRenderableWidget(new EditBox(font, width / 2 - 90, height / 2 - 4, 180, 18, title));
        name.setMaxLength(Waypoints.NAME);
        name.setValue(usual);
        name.moveCursorToEnd(false);
        name.setHighlightPos(0);
        setFocused(name);
    }

    private void answered(boolean yes) {
        Consumer<String> done = then;
        String text = name == null ? "" : name.getValue().strip();
        then = null;
        if (name != null) {
            removeWidget(name);
            name = null;
        }
        if (yes && done != null && !text.isEmpty()) {
            done.accept(text);
        }
    }

    @Override
    protected void init() {
        if (then != null && name != null) { // (the window's another size)
            ask(asking, name.getValue(), then);
        }
    }

    @Override
    public void tick() {
        if (DashClient.car() == null) {
            onClose();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        this.mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
        renderBackground(graphics, mouseX, mouseY, partialTick);
        ScreenFace face = face();
        if (face == null || DashClient.picture() == null) {
            return;
        }
        float x = left(face);
        float y = top(face);
        float w = face.across() * size(face);
        float h = face.down() * size(face);
        Strokes.box(graphics, x - EDGE, y - EDGE, w + EDGE * 2.0F, h + EDGE * 2.0F, 9.0F, 0xFF2A2E33);
        Strokes.box(graphics, x - EDGE + 1.0F, y - EDGE + 1.0F, w + EDGE * 2.0F - 2.0F, h + EDGE * 2.0F - 2.0F, 8.0F, 0xFF0A0B0D);
        graphics.flush();
        graphics.pose().pushPose();
        graphics.pose().translate(x, y + h, 0.0F); // (a picture that was drawn on is the other way up)
        graphics.pose().scale(w / 256.0F, -h / 256.0F, 1.0F);
        com.mojang.blaze3d.systems.RenderSystem.disableCull();
        graphics.blit(DashClient.picture(), 0, 0, 0.0F, 0.0F, 256, 256, 256, 256);
        com.mojang.blaze3d.systems.RenderSystem.enableCull();
        graphics.pose().popPose();
        graphics.drawCenteredString(font, Component.translatable("dash.reikocars.hint", DashClient.KEY.getTranslatedKeyMessage()), width / 2, height - 13, 0xFF9AA6B4);
        if (then != null && name != null) {
            graphics.fill(0, 0, width, height, 0x90000000);
            Strokes.box(graphics, width / 2.0F - 104.0F, height / 2.0F - 32.0F, 208.0F, 62.0F, 6.0F, 0xFF1A222D);
            graphics.drawCenteredString(font, asking, width / 2, height / 2 - 22, 0xFFF2F5F8);
            name.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x66000000); // (the road can still be seen behind it)
    }

    // ---- touching it ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (then != null) {
            if (name != null && name.isMouseOver(mouseX, mouseY)) {
                return super.mouseClicked(mouseX, mouseY, button);
            }
            answered(false);
            return true;
        }
        ScreenFace face = face();
        down = face == null || button != 0 ? null : on(face, mouseX, mouseY);
        dragged = false;
        return down != null;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        ScreenFace face = face();
        if (down == null || face == null || then != null) {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        float x = ((float) mouseX - left(face)) / size(face);
        float y = ((float) mouseY - top(face)) / size(face);
        if (!dragged && Mth.square(x - down[0]) + Mth.square(y - down[1]) < 9.0F) {
            return true;
        }
        dragged = true;
        DashClient.page().app.drag(x - down[0], y - down[1]);
        down = new float[] {x, y};
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (down != null && !dragged && then == null) {
            DashClient.tap(down[0], down[1]);
        }
        down = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (then == null && scrollY != 0.0) {
            DashClient.page().app.scroll((float) scrollY);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (then != null) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_ESCAPE) {
                answered(key != GLFW.GLFW_KEY_ESCAPE);
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }
        if (DashClient.KEY.matches(key, scan)) {
            if (DashClient.PHONE.isRinging()) {
                DashClient.PHONE.answer();
            } else {
                onClose();
            }
            return true;
        }
        if (minecraft.options.keyChat.matches(key, scan)) {
            onClose(); // (they can talk to whoever's on the phone without going the long way round)
            minecraft.setScreen(new net.minecraft.client.gui.screens.ChatScreen(""));
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void added() {
        DashClient.sound(ModSounds.DASH_CHIME.get(), 1.3F, 0.25F);
    }
}
