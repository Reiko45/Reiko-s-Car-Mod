package com.reiko.cars.client.security;

import com.reiko.cars.client.dash.Strokes;
import com.reiko.cars.network.LockPickPayload;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.security.LockPicking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A car's lock, cut open: a row of pins with springs on them, and a pick under one. The mouse (or left and right) moves the pick, and holding
 * the button (or jump) pushes the pin up. Most of them go up and drop straight back: one's stiff. Let that one go the moment it clicks, and it
 * stays; past there, it slips.
 */
public final class LockPickScreen extends Screen {
    private static final int WIDE = 230;
    private static final int HIGH = 158;
    /** How fast a pin's pushed up, as a share of the way a tick: a stiff one, and one that's not. */
    private static final float STIFF = 0.0165F;
    private static final float LOOSE = 0.075F;

    private LockPickPayload lock;
    /** How far up each pin is now, and a tick ago. */
    private final float[] up;
    private final float[] upO;
    private int at;
    private boolean pushing;
    private boolean waiting;
    private boolean clicked;
    private boolean lied;
    private int glint;
    private int glintAt;
    private int shake;
    private float turn;
    private Component says = Component.translatable("gui.reikocars.pick.start");
    private int over = -1;
    private double mouseFrom = -1.0;

    public LockPickScreen(LockPickPayload lock) {
        super(Component.translatable("gui.reikocars.pick.title"));
        this.lock = lock;
        up = new float[lock.order().length];
        upO = new float[lock.order().length];
    }

    public static void receive(LockPickPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (payload.result() == LockPicking.STARTED) {
            minecraft.setScreen(new LockPickScreen(payload));
        } else if (minecraft.screen instanceof LockPickScreen open) {
            open.answer(payload);
        }
    }

    private int pins() {
        return lock.order().length;
    }

    private int stiff() {
        return lock.set() < pins() ? lock.order()[lock.set()] : -1;
    }

    private boolean isSet(int pin) {
        for (int i = 0; i < lock.set(); i++) {
            if (lock.order()[i] == pin) {
                return true;
            }
        }
        return false;
    }

    private void answer(LockPickPayload fresh) {
        int before = lock.set();
        lock = fresh;
        waiting = false;
        clicked = false;
        lied = false;
        switch (fresh.result()) {
            case LockPicking.SET -> says = Component.translatable("gui.reikocars.pick.set", fresh.set(), pins());
            case LockPicking.SLIPPED -> {
                says = Component.translatable(before > 0 ? "gui.reikocars.pick.slipped" : "gui.reikocars.pick.slipped_first");
                shake = 8;
                pushing = false;
            }
            case LockPicking.OPEN -> {
                says = Component.translatable("gui.reikocars.pick.open");
                over = 18;
            }
            case LockPicking.OVER -> {
                says = Component.translatable("gui.reikocars.pick.over");
                over = 24;
            }
            default -> {
            }
        }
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

    private float pinX(int pin) {
        float room = 168.0F / pins();
        return left() + 44 + room * (pin + 0.5F);
    }

    private boolean isPushing() {
        return pushing || minecraft.options.keyJump.isDown();
    }

    @Override
    public void tick() {
        System.arraycopy(up, 0, upO, 0, up.length);
        glint = Math.max(0, glint - 1);
        shake = Math.max(0, shake - 1);
        Entity player = minecraft.player;
        if (over > 0 && --over == 0 || player == null || minecraft.level.getEntity(lock.carId()) == null) {
            onClose();
            return;
        }
        turn = Mth.lerp(0.3F, turn, lock.result() == LockPicking.OPEN ? 62.0F : 3.2F * lock.set());
        for (int pin = 0; pin < pins(); pin++) {
            if (isSet(pin)) {
                up[pin] = Mth.lerp(0.5F, up[pin], lock.heights()[pin]);
            } else if (pin != at || !isPushing() || waiting || over >= 0) {
                up[pin] = Math.max(0.0F, up[pin] - 0.22F);
            }
        }
        if (over >= 0 || waiting || isSet(at)) {
            return;
        }
        if (isPushing()) {
            boolean stiff = at == stiff();
            up[at] = Math.min(1.0F, up[at] + (stiff ? STIFF : LOOSE));
            if (!stiff) {
                return;
            }
            float height = lock.heights()[at];
            float lie = lock.lies()[at];
            if (lie > 0.0F && !lied && up[at] >= lie) {
                lied = true;
                click(0.82F, 0.45F); // (duller, if you listen)
            }
            if (!clicked && up[at] >= height - LockPicking.ROOM * 0.8F) {
                clicked = true;
                click(1.25F, 0.8F);
                glint = 6;
                glintAt = at;
            }
            if (up[at] > height + LockPicking.ROOM) {
                push();
            }
        }
    }

    private void click(float pitch, float volume) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.PIN_SET.get(), pitch, volume));
    }

    /** They've let go of it, or gone too far. */
    private void push() {
        if (at == stiff() && !waiting && up[at] > lock.heights()[at] - LockPicking.ROOM) {
            waiting = true;
            PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.PUSH, at, up[at]));
        }
        clicked = false;
        lied = false;
    }

    private void letGo() {
        if (over < 0 && !isSet(at)) {
            push();
        }
    }

    private void move(int to) {
        to = Mth.clamp(to, 0, pins() - 1);
        if (to != at && over < 0 && !waiting) {
            if (up[at] > 0.0F && isPushing()) {
                letGo();
                pushing = false;
            }
            at = to;
            clicked = false;
            lied = false;
        }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (mouseFrom >= 0.0 && Math.abs(mouseX - mouseFrom) < 1.0 || pushing) {
            return;
        }
        mouseFrom = mouseX;
        float room = 168.0F / pins();
        move(Mth.floor((mouseX - left() - 44) / room));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            mouseMoved(mouseX, mouseY);
            pushing = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && pushing) {
            pushing = false;
            letGo();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyLeft.matches(key, scan) || minecraft.options.keyRight.matches(key, scan)) {
            move(at + (minecraft.options.keyLeft.matches(key, scan) ? -1 : 1));
            return true;
        }
        if (minecraft.options.keyJump.matches(key, scan) || minecraft.options.keyUp.matches(key, scan)) {
            pushing = true;
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (minecraft.options.keyJump.matches(key, scan) || minecraft.options.keyUp.matches(key, scan)) {
            pushing = false;
            letGo();
            return true;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    @Override
    public void removed() {
        PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.LEAVE_LOCK));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        // The body of the lock, and the barrel in it that's to turn.
        Strokes.box(graphics, x, y, WIDE, HIGH - 34, 8, 0xFF14171B);
        Strokes.box(graphics, x + 2, y + 2, WIDE - 4, HIGH - 38, 7, 0xFF767D87);
        Strokes.box(graphics, x + 2, y + 2, WIDE - 4, 5, 3, 0xFF969DA7);
        float shear = y + 62;
        Strokes.box(graphics, x + 28, shear, WIDE - 38, 46, 3, 0xFF6B4E1C);
        Strokes.box(graphics, x + 29, shear + 1, WIDE - 40, 44, 3, 0xFFC79A44);
        graphics.fill(x + 30, (int) shear + 2, x + WIDE - 12, (int) shear + 4, 0xFFE4BE6C);
        // The keyway, along the bottom of it.
        Strokes.box(graphics, x + 24, shear + 24, WIDE - 40, 16, 2, 0xFF2E2310);
        float room = 168.0F / pins();
        for (int pin = 0; pin < pins(); pin++) {
            pin(graphics, pin, Mth.lerp(partialTick, upO[pin], up[pin]), shear, Math.min(15.0F, room - 6.0F));
        }
        pick(graphics, partialTick, shear);
        barrel(graphics, x + 15, shear + 23);
        int row = y + HIGH - 28;
        for (FormattedCharSequence line : font.split(says, WIDE)) {
            graphics.drawString(font, line, x + (WIDE - font.width(line)) / 2, row, 0xFFFFFFFF, true);
            row += 10;
        }
        Component keys = Component.translatable("gui.reikocars.pick.keys");
        graphics.drawString(font, keys, x + (WIDE - font.width(keys)) / 2, y + HIGH - 2, 0xFF9AA1AA, true);
    }

    /** One pin in its hole, with the spring over it. */
    private void pin(GuiGraphics graphics, int pin, float up, float shear, float wide) {
        float x = pinX(pin);
        boolean set = isSet(pin);
        boolean here = pin == at && over < 0;
        float jitter = here && pin == stiff() && isPushing() ? ((minecraft.level.getGameTime() & 1) == 0 ? 0.4F : -0.4F) : 0.0F;
        x += jitter;
        float half = wide / 2.0F;
        float top = shear - 54;
        Strokes.box(graphics, x - half - 1.0F, top, wide + 2.0F, 80, 2, 0xFF3A2F1C);
        graphics.fill(Math.round(x - half - 1.0F), (int) top, Math.round(x + half + 1.0F), (int) shear, 0xFF454B54);
        float rise = up * 26.0F;
        float foot = shear + 28 - rise;
        float joint = foot - 22;
        float head = joint - 15;
        // The spring.
        int coils = 5;
        for (int i = 0; i < coils; i++) {
            float a = top + 2 + (head - top - 3) * i / coils;
            float b = top + 2 + (head - top - 3) * (i + 1) / coils;
            Strokes.line(graphics, x - half + 1.5F, a, x + half - 1.5F, (a + b) / 2.0F, 1.1F, 0xFFB9C0C9);
            Strokes.line(graphics, x + half - 1.5F, (a + b) / 2.0F, x - half + 1.5F, b, 1.1F, 0xFF7F8790);
        }
        // The half that's in the way, and the half that the key would push.
        Strokes.box(graphics, x - half, head, wide, joint - head, 1.5F, 0xFF59616B);
        Strokes.box(graphics, x - half + 1, head + 0.5F, wide * 0.35F, joint - head - 1, 1, 0xFF9AA3AE);
        int body = set ? 0xFF4F9E5F : 0xFFB07F30;
        Strokes.box(graphics, x - half, joint, wide, foot - joint - 4, 1.5F, body);
        Strokes.quad(graphics, x - half, foot - 5, x - 2, foot, x + 2, foot, x + half, foot - 5, body);
        Strokes.box(graphics, x - half + 1, joint + 0.5F, wide * 0.35F, foot - joint - 6, 1, set ? 0xFF93D8A0 : 0xFFEBC476);
        if (glint > 0 && glintAt == pin) {
            Strokes.ring(graphics, x, joint, 4.0F + (6 - glint) * 1.6F, 1.4F, (glint * 40 << 24) | 0xFFFFFF);
        }
    }

    /** The pick, its tip under the pin it's at. */
    private void pick(GuiGraphics graphics, float partialTick, float shear) {
        float shaken = shake > 0 ? (float) Math.sin(shake * 2.4) * shake * 0.5F : 0.0F;
        float x = pinX(at) + shaken;
        float tip = shear + 29.5F - (isSet(at) ? 0.0F : Mth.lerp(partialTick, upO[at], up[at]) * 26.0F);
        float low = shear + 37.0F;
        Strokes.line(graphics, left() + WIDE + 34, low + 8, left() + WIDE - 18, low, 3.4F, 0xFF2B2F35);
        Strokes.line(graphics, left() + WIDE + 34, low + 7.4F, left() + WIDE - 18, low - 0.6F, 2.2F, 0xFFC4CBD3);
        Strokes.line(graphics, left() + WIDE - 18, low, x + 6, low, 2.2F, 0xFFC4CBD3);
        Strokes.line(graphics, x + 6.5F, low + 0.4F, x, tip + 0.6F, 2.2F, 0xFFE4E9EE);
        Strokes.circle(graphics, x, tip + 0.8F, 1.5F, 0xFFF4F7FA);
        Strokes.box(graphics, left() + WIDE + 28, low + 3, 46, 11, 4, 0xFF7A2E26);
        Strokes.box(graphics, left() + WIDE + 29, low + 4, 44, 4, 2, 0xFFA8493D);
    }

    /** The front of the barrel: how far round it's come. */
    private void barrel(GuiGraphics graphics, float x, float y) {
        Strokes.circle(graphics, x, y, 11, 0xFF6B4E1C);
        Strokes.circle(graphics, x, y, 10, 0xFFD6AA52);
        double turned = Math.toRadians(turn);
        float dx = (float) Math.sin(turned) * 7.0F;
        float dy = (float) Math.cos(turned) * 7.0F;
        Strokes.line(graphics, x + dx, y - dy, x - dx, y + dy, 3.0F, 0xFF2E2310);
    }
}
