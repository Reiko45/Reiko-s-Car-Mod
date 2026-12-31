package com.reiko.cars.client.security;

import com.reiko.cars.client.dash.Icon;
import com.reiko.cars.client.dash.Strokes;
import com.reiko.cars.client.key.KeyModel;
import com.reiko.cars.client.key.KeyView;
import com.reiko.cars.client.key.KeyWords;
import com.reiko.cars.client.key.ValetScreen;
import com.reiko.cars.key.FobButton;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.KeyThing;
import com.reiko.cars.key.KeyWork;
import com.reiko.cars.key.Keychain;
import com.reiko.cars.key.Limits;
import com.reiko.cars.key.Valet;
import com.reiko.cars.network.FobPayload;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.security.CarSecurity;
import com.reiko.cars.security.Incident;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A car's key, held up close: its buttons, and a little screen that says how the car is. What there is under that goes by what's in the car: a
 * switch to hide, an engine to cut off, and what its dashcam saw. A key somebody's made at a Key Bench looks the way they made it, with its buttons where they put them.
 */
public final class FobScreen extends Screen {
    private static final int BESIDE = 170;
    private static final int HIGH = 190;
    /** How wide a key that nobody's made is. */
    private static final int PLAIN = 84;
    private static final int GREEN = 0xFF9BE8A8;
    private static final int DIM = 0xFF5E9169;
    private static final int RED = 0xFFFF6B5E;

    /** Its buttons, two and two; and under those, smaller, the ones for a car that drives itself. */
    private enum Press {
        LOCK(SecurityPayload.LOCK, Icon.LOCK, 27, 60, 0xFF4F86D9), PANIC(SecurityPayload.PANIC, Icon.BELL, 59, 60, 0xFFD1503F),
        START(SecurityPayload.START, Icon.POWER, 27, 94, 0xFF46A45A), FIND(SecurityPayload.FIND, Icon.FIND, 59, 94, 0xFFC08A2B),
        COME(SecurityPayload.COME, Icon.CALL_CAR, 15, 132, 0xFF35B8E0), AHEAD(SecurityPayload.AHEAD, Icon.ARROW, 33, 132, 0xFF35B8E0),
        BACK(SecurityPayload.BACK, Icon.ARROW, 51, 132, 0xFF35B8E0), PARK(SecurityPayload.GO_PARK, Icon.PARK, 69, 132, 0xFF35B8E0);

        final int action;
        final Icon icon;
        final int x;
        final int y;
        final int color;

        Press(int action, Icon icon, int x, int y, int color) {
            this.action = action;
            this.icon = icon;
            this.x = x;
            this.y = y;
            this.color = color;
        }

        boolean isSmall() {
            return y > 116;
        }

        float radius() {
            return isSmall() ? 8.4F : 14.0F;
        }
    }

    private FobPayload state;
    private int ticks;
    private Press down;
    private int downFor;
    private Button cut;
    private Button hide;
    private Button forget;
    private Button valets;
    private int scroll;
    /** What it is if it's been made by hand, and how it's held up: how big, how far down its middle is, and how it's turned just now. */
    @Nullable
    private KeyWork work;
    private float point;
    private float middle;
    private float yaw;
    private int pushed = -1;

    public FobScreen(FobPayload state) {
        super(Component.translatable("gui.reikocars.fob.title"));
        this.state = state;
    }

    /** News from the car. */
    public void update(FobPayload fresh) {
        state = fresh;
        show();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** How wide the key is, and all of it. */
    private int fob() {
        return work == null ? PLAIN : Math.max(PLAIN, Math.round(2.0F * reach(work.design()) * point) + 10);
    }

    /** How far to either side of its middle a fob goes, in points. */
    private static float reach(KeyDesign design) {
        float[] bounds = design.bounds();
        return Math.max(KeyDesign.MID_X - bounds[2], bounds[3] - KeyDesign.MID_X);
    }

    private int wide() {
        return fob() + 8 + BESIDE;
    }

    private int left() {
        return (width - wide()) / 2;
    }

    private int top() {
        return (height - HIGH) / 2;
    }

    @Override
    protected void init() {
        work = minecraft.player == null ? null : KeyWork.of(minecraft.player.getItemInHand(state.hand() == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND));
        if (work != null) {
            // As big as there's room for: from the tip of its blade, which can go a bit over the top of the rest, to whatever hangs on it.
            KeyDesign design = work.design();
            float over = KeyModel.top(design);
            float under = (design.charm == Keychain.NONE || design.join == KeyDesign.Join.RING ? 6.0F : 32.0F) - KeyModel.bottom(design);
            point = Mth.clamp(Math.min(height - 14.0F, 236.0F) / (over + under), 1.25F, 1.9F);
            middle = Math.max(8.0F - top() + Math.min(over, 92.0F) * point, HIGH / 2.0F - 6.0F - (under - over) / 2.0F * point);
        }
        int x = left() + fob() + 8;
        int y = top();
        cut = addRenderableWidget(Button.builder(Component.empty(), button -> send(SecurityPayload.CUT, state.is(FobPayload.CUT) ? 0 : 1)).bounds(x, y + 86, BESIDE, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.fob.cut.about"))).build());
        hide = addRenderableWidget(Button.builder(Component.empty(), button -> send(SecurityPayload.HIDE, (state.hidden() + 1) % CarSecurity.PLACES)).bounds(x, y + 86, BESIDE, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.fob.hide.about"))).build());
        forget = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.fob.forget"), button -> send(SecurityPayload.FORGET, 0)).bounds(left() + wide() - 46, y + HIGH - 14, 46, 14).build());
        valets = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.key.valets"), button -> minecraft.setScreen(new ValetScreen(this))).bounds(x, y + HIGH - 14, 84, 14)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.key.valets.hint"))).build());
        show();
    }

    private void show() {
        if (cut == null) {
            return;
        }
        valets.visible = state.is(FobPayload.MANAGES) && state.valet().isEmpty();
        cut.visible = state.is(FobPayload.TRACKER) && state.valet().isEmpty();
        cut.setMessage(Component.translatable(state.is(FobPayload.CUT) ? "gui.reikocars.fob.uncut" : "gui.reikocars.fob.cut"));
        hide.visible = state.is(FobPayload.SWITCH);
        hide.setMessage(Component.translatable("gui.reikocars.fob.hide", place(state.hidden())));
        forget.visible = state.is(FobPayload.CAMERA) && !state.seen().isEmpty();
        scroll = Mth.clamp(scroll, 0, Math.max(0, state.seen().size() - 1));
    }

    /** One of the places there are to hide a switch. */
    static Component place(int place) {
        return Component.translatable("security.reikocars.place." + Math.floorMod(place, CarSecurity.PLACES));
    }

    private void send(int action, float value) {
        PacketDistributor.sendToServer(new SecurityPayload(action, state.hand(), value));
    }

    @Override
    public void tick() {
        if (++ticks % 15 == 0) {
            send(SecurityPayload.ASK, 0);
        }
        if (downFor > 0 && --downFor == 0) {
            down = null;
            pushed = -1;
        }
        if (minecraft.player == null || !minecraft.player.isAlive()) {
            onClose();
        }
    }

    private boolean works(Press press) {
        return switch (press) {
            case LOCK, PANIC -> state.is(FobPayload.IN_REACH);
            case START -> state.is(FobPayload.CAN_START);
            case FIND -> state.is(FobPayload.FOUND);
            case COME, AHEAD, BACK, PARK -> state.is(FobPayload.CAN_SEND);
        };
    }

    /** Whether there's any such button on it. */
    private boolean has(Press press) {
        return switch (press) {
            case START -> state.is(FobPayload.STARTER);
            case COME -> state.is(FobPayload.COMES);
            case AHEAD, BACK -> state.is(FobPayload.ROLLS);
            case PARK -> state.is(FobPayload.PARKS);
            default -> true;
        };
    }

    /** Whether it's a key with the small ones on it. */
    private boolean sends() {
        return has(Press.COME) || has(Press.AHEAD) || has(Press.PARK);
    }

    /** Which of the buttons somebody's put on it themselves is there, or -1. */
    private int made(double mouseX, double mouseY) {
        if (work == null) {
            return -1;
        }
        float x = (float) (mouseX - left() - fob() / 2.0F) / point + KeyDesign.MID_X;
        float y = (float) (mouseY - top() - middle) / point + KeyDesign.MID_Y;
        List<KeyThing> things = work.design().things;
        for (int i = things.size() - 1; i >= 0; i--) {
            if (things.get(i).kind() == KeyThing.Kind.BUTTON && things.get(i).inside(x, y) > -0.8F) {
                return i;
            }
        }
        return -1;
    }

    /** Whether the car has what {@code button} is for, and this key can have it. */
    private boolean has(FobButton button) {
        if (state.valet().isPresent() && (!button.isForValets() || button == FobButton.TRUNK && !state.valet().get().limits().trunk())) {
            return false;
        }
        return switch (button) {
            case LOCK, PANIC, FIND, LIGHTS -> true;
            case START -> state.is(FobPayload.STARTER);
            case COME -> state.is(FobPayload.COMES);
            case AHEAD, BACK -> state.is(FobPayload.ROLLS);
            case PARK -> state.is(FobPayload.PARKS);
            case DOOR -> state.is(FobPayload.HAS_DOOR);
            case TRUNK -> state.is(FobPayload.HAS_TRUNK);
            case TOP -> state.is(FobPayload.HAS_TOP);
        };
    }

    private boolean works(FobButton button) {
        return has(button) && switch (button) {
            case LOCK, PANIC, DOOR, TRUNK, TOP, LIGHTS -> state.is(FobPayload.IN_REACH);
            case START -> state.is(FobPayload.CAN_START);
            case FIND -> state.is(FobPayload.FOUND);
            case COME, AHEAD, BACK, PARK -> state.is(FobPayload.CAN_SEND);
        };
    }

    /** What {@code button} would do now. */
    private Component does(FobButton button) {
        if (state.is(FobPayload.FOUND) && !has(button)) {
            return Component.translatable(state.valet().isPresent() ? "key.reikocars.valet.wont" : "gui.reikocars.fob.has_none", button.displayName());
        }
        return Component.translatable("gui.reikocars.fob." + switch (button) {
            case LOCK -> state.is(FobPayload.LOCKED) ? "unlock" : "lock";
            case PANIC -> state.is(FobPayload.ALARM) ? "quiet" : "panic";
            case START -> state.is(FobPayload.ALONE) ? "stop" : "start";
            case COME, AHEAD, BACK, PARK -> state.is(FobPayload.SENT) ? "stay" : button.name().toLowerCase(java.util.Locale.ROOT);
            default -> button.name().toLowerCase(java.util.Locale.ROOT);
        });
    }

    /** For pictures: pushes the button that does {@code job}, if there is one. */
    public void push(FobButton job) {
        for (int i = 0; work != null && i < work.design().things.size(); i++) {
            KeyThing thing = work.design().things.get(i);
            if (thing.kind() == KeyThing.Kind.BUTTON && thing.job() == job) {
                push(i);
                return;
            }
        }
    }

    private void push(int thing) {
        FobButton job = work.design().things.get(thing).job();
        pushed = thing;
        downFor = 4;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(com.reiko.cars.registry.ModSounds.SCREEN_TAP.get(), works(job) ? 1.0F : 0.7F, 1.0F));
        send(job.action, 0);
    }

    private Press over(double mouseX, double mouseY) {
        for (Press press : work != null ? new Press[0] : Press.values()) {
            if (has(press) && Mth.square(mouseX - left() - press.x) + Mth.square(mouseY - top() - press.y) < Mth.square(press.radius())) {
                return press;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int made = button == 0 ? made(mouseX, mouseY) : -1;
        if (made >= 0) {
            push(made);
            return true;
        }
        Press press = button == 0 ? over(mouseX, mouseY) : null;
        if (press != null) {
            down = press;
            downFor = 4;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(com.reiko.cars.registry.ModSounds.SCREEN_TAP.get(), works(press) ? 1.0F : 0.7F, 1.0F));
            send(press.action, 0);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double across, double by) {
        scroll = Mth.clamp(scroll - (int) Math.signum(by), 0, Math.max(0, state.seen().size() - 1));
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (work != null) {
            own(graphics, mouseX, mouseY, partialTick);
        } else {
            fob(graphics, mouseX, mouseY);
        }
        glass(graphics);
        if (state.valet().isPresent()) {
            held(graphics, state.valet().get());
        } else {
            seen(graphics);
        }
        int made = made(mouseX, mouseY);
        if (made >= 0) {
            graphics.renderTooltip(font, does(work.design().things.get(made).job()), mouseX, mouseY);
        }
        Press over = over(mouseX, mouseY);
        if (over != null) {
            String key = "gui.reikocars.fob." + switch (over) {
                case LOCK -> state.is(FobPayload.LOCKED) ? "unlock" : "lock";
                case PANIC -> state.is(FobPayload.ALARM) ? "quiet" : "panic";
                case START -> state.is(FobPayload.ALONE) ? "stop" : "start";
                case FIND -> "find";
                case COME, AHEAD, BACK, PARK -> state.is(FobPayload.SENT) ? "stay" : over.name().toLowerCase(java.util.Locale.ROOT);
            };
            graphics.renderTooltip(font, Component.translatable(key), mouseX, mouseY);
        }
    }

    /** One that's been made by hand, the way it was made. It sways a bit, but not under somebody's thumb. */
    private void own(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float cx = left() + fob() / 2.0F;
        float cy = top() + middle;
        boolean near = Math.abs(mouseX - cx) < reach(work.design()) * point + 6.0F && Math.abs(mouseY - cy) < 46.0F * point;
        yaw = Mth.lerp(0.12F, yaw, near ? 0.0F : 20.0F * Mth.sin((ticks + partialTick) * 0.06F));
        KeyView.draw(graphics, work.design(), new KeyView.Dress(work.blade(), work.badge().orElse(null), state.color()), cx, cy, point, yaw, 0.0F, 0.0F, KeyModel.Hang.DOWN,
                new KeyModel.Press(pushed, pushed >= 0 ? 1.0F : 0.0F));
        int over = made(mouseX, mouseY);
        if (over < 0 && pushed < 0) {
            return;
        }
        // Lit all round where the thumb is: green if anything will come of it.
        KeyThing thing = work.design().things.get(pushed >= 0 ? pushed : over);
        int color = works(thing.job()) ? pushed >= 0 ? 0xFFB6FFC4 : 0xD0FFFFFF : 0xD0FF8A7A;
        float bx = cx + (thing.midX() - KeyDesign.MID_X) * point;
        float by = cy + (thing.midY() - KeyDesign.MID_Y) * point;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, KeyView.OVER);
        if (thing.isRound()) {
            Strokes.ring(graphics, bx, by, thing.w() / 2.0F * point + 1.5F, 1.4F, color);
        } else {
            float w = thing.w() / 2.0F * point + 1.5F;
            float h = thing.h() / 2.0F * point + 1.5F;
            Strokes.line(graphics, bx - w, by - h, bx + w, by - h, 1.4F, color);
            Strokes.line(graphics, bx - w, by + h, bx + w, by + h, 1.4F, color);
            Strokes.line(graphics, bx - w, by - h, bx - w, by + h, 1.4F, color);
            Strokes.line(graphics, bx + w, by - h, bx + w, by + h, 1.4F, color);
        }
        graphics.pose().popPose();
    }

    /** What whoever has a valet key is held to. */
    private void held(GuiGraphics graphics, Valet valet) {
        int x = left() + fob() + 8;
        int y = top() + 88;
        Strokes.box(graphics, x, y, BESIDE, HIGH - 88, 4, 0xC0101418);
        graphics.drawString(font, font.plainSubstrByWidth(valet.title().getString(), BESIDE - 12), x + 6, y + 6, 0xFFFFD27A, false);
        Limits limits = valet.limits();
        long left = valet.left(minecraft.level.getGameTime());
        Component time = left == Long.MAX_VALUE ? KeyWords.time(limits) : left <= 0L ? Component.translatable("gui.reikocars.key.time_up")
                : Component.translatable("gui.reikocars.key.time_left", com.reiko.cars.rental.RentalService.timeLeft(left));
        Component[][] lines = {{Component.translatable("gui.reikocars.key.row.pace"), KeyWords.pace(limits)}, {Component.translatable("gui.reikocars.key.row.far"), KeyWords.far(limits)},
                {Component.translatable("gui.reikocars.key.row.time"), time}, {Component.translatable("gui.reikocars.key.row.power"), KeyWords.power(limits)},
                {Component.translatable("gui.reikocars.key.row.trunk"), KeyWords.whether(limits.trunk())}, {Component.translatable("gui.reikocars.key.row.riders"), KeyWords.whether(limits.riders())}};
        for (int i = 0; i < lines.length; i++) {
            int row = y + 21 + i * 12;
            graphics.drawString(font, lines[i][0], x + 6, row, 0xFF98A1AD, false);
            graphics.drawString(font, lines[i][1], x + BESIDE - 6 - font.width(lines[i][1]), row, i == 2 && left < 2400L ? RED : 0xFFE4E8EE, false);
        }
    }

    /** The key itself: its blade, a body with a band in the car's color, and buttons. */
    private void fob(GuiGraphics graphics, int mouseX, int mouseY) {
        float x = left();
        float y = top();
        // The blade, cut down one side.
        Strokes.box(graphics, x + 35, y - 4, 16, 36, 3, 0xFF8E949C);
        Strokes.box(graphics, x + 37, y - 2, 12, 34, 2, 0xFFC9CED4);
        int[] cuts = {3, 5, 2, 6, 4};
        for (int i = 0; i < cuts.length; i++) {
            graphics.fill((int) x + 51 - cuts[i], (int) y + 1 + i * 5, (int) x + 52, (int) y + 4 + i * 5, 0xFF10141A);
        }
        graphics.fill((int) x + 40, (int) y + 1, (int) x + 42, (int) y + 30, 0xFF9AA0A8);
        // The body.
        Strokes.box(graphics, x, y + 26, PLAIN, HIGH - 34, 22, 0xFF0F1216);
        Strokes.box(graphics, x + 2, y + 28, PLAIN - 4, HIGH - 38, 20, 0xFF2A2F36);
        Strokes.box(graphics, x + 5, y + 31, PLAIN - 10, 48, 17, 0xFF343A43);
        Strokes.box(graphics, x + 2, y + 116, PLAIN - 4, 5, 0, 0xFF000000 | state.color());
        Strokes.box(graphics, x + 2, y + 116, PLAIN - 4, 1, 0, 0x50FFFFFF);
        boolean sends = sends();
        for (Press press : Press.values()) {
            boolean there = has(press);
            if (press.isSmall()) {
                if (sends) {
                    small(graphics, press, there, x, y, mouseX, mouseY);
                }
                continue;
            }
            boolean works = there && works(press);
            float in = down == press ? 1.0F : 0.0F;
            float cx = x + press.x;
            float cy = y + press.y + in;
            Strokes.circle(graphics, x + press.x, y + press.y + 1.5F, 14.0F, 0xFF101317);
            Strokes.circle(graphics, cx, cy, 13.0F, there ? 0xFF4B525D : 0xFF31363E);
            Strokes.circle(graphics, cx, cy + 0.5F, 11.8F, !there ? 0xFF2C3138 : Mth.square(mouseX - cx) + Mth.square(mouseY - cy) < 169 ? 0xFF454C57 : 0xFF393F48);
            if (there) {
                Icon icon = press == Press.LOCK && state.is(FobPayload.LOCKED) ? Icon.UNLOCK : press.icon;
                icon.drawAt(graphics, cx, cy, 14.0F, works ? press.color : 0xFF6C737D);
            }
        }
        // A lamp that blinks when anything's sent.
        Strokes.circle(graphics, x + PLAIN / 2.0F, y + (sends ? 148 : 130), 2.4F, down != null && works(down) ? 0xFFFF5A48 : 0xFF5A1E18);
        Component make = Component.literal("REIKO");
        graphics.drawString(font, make, (int) x + (PLAIN - font.width(make)) / 2, (int) y + (sends ? 156 : 142), 0xFF8B929C, false);
        // The ring it's on.
        Strokes.ring(graphics, x + PLAIN / 2.0F, y + HIGH - 9, 8, 2.2F, 0xFF9AA0A8);
    }

    /** One of the small ones; they're lit while it's on its way. */
    private void small(GuiGraphics graphics, Press press, boolean there, float x, float y, int mouseX, int mouseY) {
        float cx = x + press.x;
        float cy = y + press.y + (down == press ? 1.0F : 0.0F);
        boolean over = there && Mth.square(mouseX - cx) + Mth.square(mouseY - cy) < Mth.square(press.radius());
        boolean sent = there && state.is(FobPayload.SENT);
        Strokes.circle(graphics, cx, y + press.y + 1.2F, 8.6F, 0xFF101317);
        Strokes.circle(graphics, cx, cy, 8.0F, sent ? press.color : there ? 0xFF4B525D : 0xFF31363E);
        Strokes.circle(graphics, cx, cy + 0.3F, 7.1F, !there ? 0xFF2C3138 : over ? 0xFF454C57 : 0xFF393F48);
        if (there) {
            graphics.pose().pushPose();
            graphics.pose().translate(cx, cy, 0.0F);
            if (press == Press.BACK) {
                graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
            }
            press.icon.drawAt(graphics, 0.0F, 0.0F, press.icon == Icon.ARROW ? 7.5F : 10.5F, works(press) ? press.color : 0xFF6C737D);
            graphics.pose().popPose();
        }
    }

    /** Its little screen. */
    private void glass(GuiGraphics graphics) {
        int x = left() + fob() + 8;
        int y = top();
        int wide = BESIDE;
        Strokes.box(graphics, x, y, wide, 82, 5, 0xFF0B0E11);
        Strokes.box(graphics, x + 2, y + 2, wide - 4, 78, 4, 0xFF13241A);
        String name = font.plainSubstrByWidth(state.name().getString(), wide - 16 - (state.plate().isEmpty() ? 0 : font.width(state.plate()) + 12));
        graphics.drawString(font, name, x + 7, y + 7, GREEN, false);
        if (!state.plate().isEmpty()) {
            int plate = font.width(state.plate());
            graphics.fill(x + wide - plate - 12, y + 5, x + wide - 6, y + 16, DIM);
            graphics.drawString(font, state.plate(), x + wide - plate - 9, y + 7, 0xFF0E1C14, false);
        }
        if (!state.is(FobPayload.FOUND)) {
            int at = y + 26;
            for (FormattedCharSequence line : font.split(Component.translatable("gui.reikocars.fob.nowhere", state.reach()), wide - 14)) {
                graphics.drawString(font, line, x + 7, at, DIM, false);
                at += 10;
            }
            return;
        }
        List<Component> lines = new ArrayList<>();
        boolean bad = state.is(FobPayload.ALARM) || state.is(FobPayload.STOLEN);
        lines.add(Component.translatable("gui.reikocars.fob." + (state.is(FobPayload.ALARM) ? "is_alarm" : state.is(FobPayload.STOLEN) ? "is_stolen"
                : state.is(FobPayload.LOCKED) ? "is_locked" : "is_unlocked")));
        lines.add(state.is(FobPayload.SENT) ? Component.translatable(state.is(FobPayload.WAITS) ? "gui.reikocars.fob.is_waiting" : "gui.reikocars.fob.is_sent")
                : state.is(FobPayload.CUT) ? Component.translatable("gui.reikocars.fob.is_cut")
                : state.is(FobPayload.ALONE) ? Component.translatable("gui.reikocars.fob.is_alone", state.minutes())
                : Component.translatable(state.is(FobPayload.DRIVEN) ? "gui.reikocars.fob.is_driven" : state.is(FobPayload.RUNNING) ? "gui.reikocars.fob.is_running" : "gui.reikocars.fob.is_off"));
        lines.add(Component.translatable("gui.reikocars.fob.fuel", state.fuel()));
        lines.add(where());
        for (int i = 0; i < lines.size(); i++) {
            String line = font.plainSubstrByWidth(lines.get(i).getString(), wide - 14);
            graphics.drawString(font, line, x + 7, y + 24 + i * 12, i == 0 && bad ? minecraft.level.getGameTime() / 8 % 2 == 0 ? RED : 0xFF8A3E36 : i == 0 ? GREEN : 0xFF7CC08A, false);
        }
        float full = state.fuel() / 100.0F;
        graphics.fill(x + wide - 60, y + 49, x + wide - 8, y + 55, 0xFF0C1710);
        graphics.fill(x + wide - 59, y + 50, x + wide - 59 + Math.round(50 * full), y + 54, full < 0.15F ? RED : GREEN);
        // Which way it is from here.
        if (state.away() >= 0) {
            Vec3 to = Vec3.atBottomCenterOf(state.at()).subtract(minecraft.player.position());
            float turn = (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG) - minecraft.player.getYRot();
            graphics.pose().pushPose();
            graphics.pose().translate(x + wide - 16, y + 32, 0.0F);
            graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(turn));
            Icon.ARROW.drawAt(graphics, 0.0F, 0.0F, 15.0F, GREEN);
            graphics.pose().popPose();
        }
    }

    private Component where() {
        if (state.away() < 0) {
            return Component.translatable("gui.reikocars.fob.elsewhere", state.at().getX(), state.at().getZ(), dimension(state.level()));
        }
        return state.away() < 6 ? Component.translatable("gui.reikocars.fob.here") : Component.translatable("gui.reikocars.fob.away", state.away(), state.at().getX(), state.at().getZ());
    }

    static Component dimension(String id) {
        return Component.translatableWithFallback("dimension." + id.replace(':', '.'), id.substring(id.indexOf(':') + 1).replace('_', ' '));
    }

    /** What its dashcam saw while it was parked, the last of it first. */
    private void seen(GuiGraphics graphics) {
        int x = left() + fob() + 8;
        int y = top() + (state.is(FobPayload.TRACKER) || state.is(FobPayload.SWITCH) ? 108 : 88);
        int wide = BESIDE;
        int bottom = top() + HIGH - (valets.visible && !forget.visible ? 2 : 0);
        if (!state.is(FobPayload.CAMERA)) {
            List<FormattedCharSequence> hint = font.split(Component.translatable("gui.reikocars.fob.hint"), wide);
            for (int i = 0; i < hint.size(); i++) {
                graphics.drawString(font, hint.get(i), x, y + 4 + i * 10, 0xFFB8BEC6, true);
            }
            return;
        }
        Strokes.box(graphics, x, y, wide, bottom - y - 16, 4, 0xC0101418);
        Icon.CAMERA.draw(graphics, x + 4, y + 3, 10, 0xFFB8BEC6);
        graphics.drawString(font, Component.translatable("gui.reikocars.fob.saw"), x + 18, y + 5, 0xFFB8BEC6, false);
        List<Incident> seen = state.seen();
        if (seen.isEmpty()) {
            graphics.drawString(font, Component.translatable("gui.reikocars.fob.saw_nothing"), x + 6, y + 20, 0xFF7D848D, false);
            return;
        }
        int row = y + 18;
        long now = minecraft.level.getGameTime();
        for (int i = seen.size() - 1 - scroll; i >= 0 && row + 10 < bottom - 16; i--) {
            Incident incident = seen.get(i);
            graphics.pose().pushPose();
            graphics.pose().translate(x + 6, row, 0.0F);
            graphics.pose().scale(0.8F, 0.8F, 1.0F);
            Component ago = ago(now - incident.time());
            int room = Math.round((wide - 12) / 0.8F) - font.width(ago) - 6;
            graphics.drawString(font, font.plainSubstrByWidth(incident.text().getString(), room), 0, 0, incident.who().isEmpty() ? 0xFFB8BEC6 : 0xFFFFC2B8, false);
            graphics.drawString(font, ago, room + 6, 0, 0xFF7D848D, false);
            graphics.pose().popPose();
            row += 10;
        }
    }

    /** "3 min ago", as the world's clock has it. */
    static Component ago(long ticks) {
        long minutes = Math.max(0, ticks) / 1200;
        return minutes < 1 ? Component.translatable("gui.reikocars.fob.just_now") : minutes < 60 ? Component.translatable("gui.reikocars.fob.minutes_ago", minutes)
                : Component.translatable("gui.reikocars.fob.hours_ago", minutes / 60);
    }

    public static void receive(FobPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof FobScreen open) {
            open.update(payload);
        } else if (payload.opens() && minecraft.screen == null) {
            minecraft.setScreen(new FobScreen(payload));
        }
    }
}
