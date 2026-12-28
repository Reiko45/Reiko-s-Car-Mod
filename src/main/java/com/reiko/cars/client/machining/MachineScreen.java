package com.reiko.cars.client.machining;

import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Blank;
import com.reiko.cars.machining.Cutting;
import com.reiko.cars.machining.Machine;
import com.reiko.cars.machining.MachineBlockEntity;
import com.reiko.cars.machining.MachineMenu;
import com.reiko.cars.machining.Operation;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.MachiningPayload;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A lathe's or milling machine's screen. The steps of the part that's on it are along the top; under them is the work itself, to be
 * cut to size (hold the feed on, and let go on the line) or along a line (keep the cutter on it while the table goes by). When
 * they're all done it's where a part gets its maker's name.
 */
public final class MachineScreen extends ShopScreenBase<MachineMenu> {
    private static final int WIDTH = 320;
    private static final int HEIGHT = 212;
    private static final int STEPS_Y = 18;
    private static final int STEP_HEIGHT = 24;
    private static final int VIEW_X = 8;
    private static final int VIEW_Y = STEPS_Y + STEP_HEIGHT + 6;
    private static final int VIEW_BOTTOM = VIEW_Y + 108;
    /** Where the view ends when there's a dial beside it. */
    private static final int DIAL_X = 226;
    private static final int BUTTONS_Y = HEIGHT - 26;
    private static final int DIM = 0xFF5B6470;
    private static final int GOOD = 0xFF2E8B57;
    private static final int BAD = 0xFFB3261E;
    private static final int GOLD = 0xFFFFC83D;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    /** How long how a step came out is up for, in milliseconds. */
    private static final int SHOWN = 2600;
    /** How fast the cutter can be moved across, in a line's units a second: with the mouse, and with the keys. */
    private static final float QUICK = 3.6F;
    private static final float KEYED = 1.7F;

    /** What this side knows before the server's said so: how a cut's come out, or that a line's done. */
    private record Awaited(int cuts, float left, int steps, long until) {
    }

    private final WorkView view = new WorkView();
    private long lastFrame = Util.getMillis();
    private Button feed;
    private Button done;
    private Button takeOff;
    private Button sign;
    private Button plain;
    private EditBox shop;

    /** When the feed went on, or 0. */
    private long feeding;
    @Nullable
    private Awaited awaited;

    /** The line that's being followed, where the cutter's been so far, and when the table started, or 0. */
    private float[] line = new float[0];
    private long lineFor;
    private final float[] cut = new float[Cutting.POINTS];
    private int points;
    private long following;
    /** Where the cutter is and where it's being taken, in the line's units, and which way the keys are taking it. */
    private float at;
    private float to;
    private int keyed;
    private double lastMouse = Double.NaN;

    /** How many steps were done when it was last looked at, to see when another one is. */
    private int stepsSeen = -1;
    private long scoredAt;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        String shopName = shop == null ? menu.shop() : shop.getValue();
        feed = addRenderableWidget(Button.builder(Component.empty(), button -> press())
                .bounds(leftPos + VIEW_X, topPos + BUTTONS_Y, 128, 18).build());
        done = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.machine.done"), button -> send(MachiningPayload.DONE, 0))
                .bounds(leftPos + VIEW_X + 132, topPos + BUTTONS_Y, 82, 18).build());
        done.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.machine.done.hint")));
        takeOff = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.machine.take_off"), button -> send(MachiningPayload.TAKE_OFF, 0))
                .bounds(leftPos + WIDTH - 90, topPos + BUTTONS_Y, 82, 18).build());
        sign = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.machine.sign"), button ->
                        PacketDistributor.sendToServer(new MachiningPayload(MachiningPayload.SIGN, 0, new byte[0], Craft.tidy(shop.getValue()))))
                .bounds(leftPos + VIEW_X, topPos + BUTTONS_Y, 128, 18).build());
        plain = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.machine.plain"), button -> send(MachiningPayload.LEAVE_PLAIN, 0))
                .bounds(leftPos + VIEW_X + 132, topPos + BUTTONS_Y, 82, 18).build());
        plain.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.machine.plain.hint")));
        shop = addRenderableWidget(new EditBox(font, leftPos + VIEW_X + 142, topPos + VIEW_Y + 84, WIDTH - 2 * VIEW_X - 148, 14, Component.translatable("gui.reikocars.machine.shop")));
        shop.setMaxLength(Craft.LONGEST);
        shop.setHint(Component.translatable("gui.reikocars.machine.shop.hint").withColor(0xFF7A828C));
        shop.setValue(shopName);
        refresh();
    }

    private static void send(int action, int value) {
        PacketDistributor.sendToServer(MachiningPayload.of(action, value));
    }

    // ---- what's on it ----

    @Nullable
    private MachineBlockEntity machine() {
        return minecraft.level != null && minecraft.level.getBlockEntity(menu.pos()) instanceof MachineBlockEntity machine ? machine : null;
    }

    @Nullable
    private Blank blank() {
        MachineBlockEntity machine = machine();
        return machine == null ? null : machine.blank();
    }

    /** What there is to do on this machine, or null. */
    @Nullable
    private Operation step() {
        MachineBlockEntity machine = machine();
        return machine == null ? null : machine.step();
    }

    private float pace() {
        Blank blank = blank();
        return blank == null ? 1.0F : Cutting.pace(blank.grade(), menu.rank());
    }

    /** How much there's still to come off, as things look from here: with what the feed's taken off since it went on. */
    private float left() {
        MachineBlockEntity machine = machine();
        float left = awaited != null ? awaited.left : machine == null ? 0.0F : machine.left();
        return feeding == 0L ? left : left - Cutting.depth((int) (Util.getMillis() - feeding), pace());
    }

    private int cuts() {
        MachineBlockEntity machine = machine();
        return awaited != null ? awaited.cuts : machine == null ? 0 : machine.cuts();
    }

    private boolean isScoreUp() {
        return scoredAt != 0L && Util.getMillis() - scoredAt < SHOWN;
    }

    /** Whether nothing's going on, and nothing's still to be heard from the server. */
    private boolean isFree() {
        MachineBlockEntity machine = machine();
        return machine != null && awaited == null && feeding == 0L && following == 0L && machine.doing() == MachineBlockEntity.Doing.NOTHING;
    }

    // ---- doing it ----

    /** The big button, or the space bar: puts the feed on for as long as it's held, or starts the table. */
    private void press() {
        Operation step = step();
        if (step == null || !isFree()) {
            return;
        }
        scoredAt = 0L;
        if (!step.look().traced) {
            if (cuts() < Cutting.CUTS) {
                feeding = Util.getMillis();
                send(MachiningPayload.FEED, 0);
            }
            return;
        }
        following = Util.getMillis();
        points = 1;
        cut[0] = at;
        send(MachiningPayload.FOLLOW, 0);
    }

    private void release() {
        if (feeding == 0L) {
            return;
        }
        int millis = (int) Math.min(Cutting.LONGEST, Util.getMillis() - feeding);
        float left = left();
        Blank blank = blank();
        feeding = 0L;
        awaited = new Awaited(cuts() + 1, left, blank == null ? 0 : blank.scores().size(), Util.getMillis() + 2500L);
        send(MachiningPayload.CUT, millis);
    }

    private void endLine() {
        if (following == 0L) {
            return;
        }
        byte[] trace = new byte[points];
        for (int i = 0; i < points; i++) {
            trace[i] = Cutting.pack(cut[i]);
        }
        following = 0L;
        Blank blank = blank();
        awaited = new Awaited(0, 0.0F, blank == null ? 0 : blank.scores().size(), Util.getMillis() + 2500L);
        PacketDistributor.sendToServer(new MachiningPayload(MachiningPayload.FOLLOWED, 0, trace, ""));
    }

    /** Brings everything up to now. */
    private void advance(int mouseY) {
        long now = Util.getMillis();
        float seconds = Math.min(0.1F, (now - lastFrame) / 1000.0F);
        lastFrame = now;
        MachineBlockEntity machine = machine();
        view.pass(seconds, machine != null && machine.isOn());
        Blank blank = blank();
        int steps = blank == null ? 0 : blank.scores().size();
        if (awaited != null && (now > awaited.until || steps != awaited.steps || machine == null
                || awaited.cuts > 0 && machine.cuts() >= awaited.cuts && machine.doing() == MachineBlockEntity.Doing.NOTHING)) {
            awaited = null;
        }
        if (stepsSeen >= 0 && steps > stepsSeen) {
            scoredAt = now;
        }
        stepsSeen = blank == null ? -1 : steps;
        if (feeding != 0L && (step() == null || now - feeding >= Cutting.LONGEST || left() < -11.0F)) {
            release();
        }
        Operation step = step();
        if (step == null || !step.look().traced || machine == null) {
            following = 0L;
            return;
        }
        if (line.length == 0 || lineFor != machine.seed()) {
            lineFor = machine.seed();
            line = Cutting.line(lineFor, step.look());
            points = 0;
        }
        steer(mouseY, seconds, now);
    }

    /** Moves the cutter toward the mouse, or the way the keys say, and the table along. */
    private void steer(int mouseY, float seconds, long now) {
        double mouse = minecraft.mouseHandler.ypos();
        if (keyed != 0) {
            to = Mth.clamp(to + keyed * KEYED * seconds, -1.15F, 1.15F);
        } else if (mouse != lastMouse) {
            int y0 = topPos + VIEW_Y;
            int y1 = topPos + VIEW_BOTTOM;
            double exact = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
            to = Mth.clamp((float) ((y0 + y1) / 2.0 - exact) / WorkView.unit(y0, y1), -1.15F, 1.15F);
        }
        lastMouse = mouse;
        float before = at;
        at = Mth.approach(at, to, QUICK * seconds);
        if (following == 0L) {
            return;
        }
        float along = (now - following) / 1000.0F / Cutting.travel(pace());
        float reached = Math.min(along, 1.0F) * (Cutting.POINTS - 1);
        float from = Math.max(0.0F, reached - seconds / Cutting.travel(pace()) * (Cutting.POINTS - 1));
        while (points <= reached) {
            // Where it was as it passed there, between the last frame and this one.
            cut[points] = Mth.lerp(reached <= from ? 1.0F : Mth.clamp((points - from) / (reached - from), 0.0F, 1.0F), before, at);
            points++;
        }
        if (along >= 1.0F) {
            points = Cutting.POINTS;
            endLine();
        }
    }

    // ---- buttons ----

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private void refresh() {
        Blank blank = blank();
        Operation step = step();
        boolean finishing = blank != null && blank.next() == null;
        feed.visible = step != null;
        feed.active = step != null && (step.look().traced ? isFree() : feeding != 0L || isFree() && cuts() < Cutting.CUTS);
        feed.setMessage(Component.translatable(step == null || !step.look().traced ? feeding != 0L ? "gui.reikocars.machine.feeding" : "gui.reikocars.machine.feed"
                : following != 0L ? "gui.reikocars.machine.following" : "gui.reikocars.machine.follow"));
        done.visible = step != null && !step.look().traced;
        done.active = isFree() && cuts() > 0;
        takeOff.visible = blank != null;
        takeOff.active = isFree();
        takeOff.setTooltip(step != null && cuts() > 0 ? Tooltip.create(Component.translatable("gui.reikocars.machine.take_off.hint")) : null);
        sign.visible = finishing;
        plain.visible = finishing;
        shop.visible = finishing;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int slot = blankAt(mouseX, mouseY);
        if (button == 0 && slot >= 0) {
            send(MachiningPayload.PUT_ON, slot);
            return true;
        }
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (button == 0 && step() != null && x >= VIEW_X && x < WIDTH - VIEW_X && y >= VIEW_Y && y < VIEW_BOTTOM) {
            press();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            release();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private static int way(int key) {
        return switch (key) {
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> 1;
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> -1;
            default -> 0;
        };
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (step() != null) {
            if (key == GLFW.GLFW_KEY_SPACE) {
                press(); // (held down, it comes again and again: it's not free to by then)
                return true;
            }
            if (way(key) != 0) {
                keyed = way(key);
                return true;
            }
        } else if (shop.visible && shop.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            // (So a shop can have an E in it.)
            return shop.keyPressed(key, scan, modifiers) || shop.canConsumeInput() || super.keyPressed(key, scan, modifiers);
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE) {
            release();
        }
        if (way(key) == keyed) {
            keyed = 0;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    /** Whatever's under way stays the way it is: the server's told where it got to first. */
    @Override
    public void onClose() {
        release();
        endLine();
        super.onClose();
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        advance(mouseY);
        super.render(graphics, mouseX, mouseY, partialTick);
        int slot = blankAt(mouseX, mouseY);
        if (slot >= 0) {
            graphics.renderTooltip(font, menu.inventory().items.get(slot), mouseX, mouseY);
        } else if (stepAt(mouseX, mouseY) instanceof Operation step) {
            graphics.renderTooltip(font, List.of(step.displayName().copy(), step.machine().displayName().copy().withStyle(net.minecraft.ChatFormatting.GRAY)),
                    java.util.Optional.empty(), mouseX, mouseY);
        } else if (mouseX >= leftPos + VIEW_X && mouseX < leftPos + WIDTH - VIEW_X && mouseY >= topPos + BUTTONS_Y - 22 && mouseY < topPos + BUTTONS_Y - 4) {
            graphics.renderTooltip(font, font.split(Component.translatable("gui.reikocars.machine.rank.hint"), 200), mouseX, mouseY);
        }
    }

    private static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        MachineBlockEntity machine = machine();
        Blank blank = blank();
        drawRank(graphics);
        if (machine == null || blank == null) {
            drawEmpty(graphics, mouseX, mouseY);
            return;
        }
        drawSteps(graphics, blank, machine.machine());
        Operation step = machine.step();
        if (blank.next() == null) {
            drawFinished(graphics, blank);
        } else if (step == null) {
            drawElsewhere(graphics, blank);
        } else if (step.look().traced) {
            drawLine(graphics, blank);
        } else {
            drawSize(graphics, machine, step, blank);
        }
        if (isScoreUp()) {
            drawScore(graphics, machine, blank);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        MachineBlockEntity machine = machine();
        Blank blank = blank();
        if (machine != null && blank != null) {
            Component name = Component.literal(blank.finished().getHoverName().getString()); // its grade's color doesn't show up on the panel
            if (machine.work().getCount() > 1) {
                name = Component.translatable("gui.reikocars.machine.several", machine.work().getCount(), name);
            }
            name = fit(name, WIDTH - 28 - font.width(title));
            graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        }
    }

    /** What it takes, left to right: what's done with how it came out, what's next, and what's still to come. */
    private void drawSteps(GuiGraphics graphics, Blank blank, Machine here) {
        List<Operation> steps = blank.steps();
        int width = (WIDTH - 2 * VIEW_X + 4) / steps.size();
        for (int i = 0; i < steps.size(); i++) {
            Operation step = steps.get(i);
            int x = leftPos + VIEW_X + i * width;
            int y = topPos + STEPS_Y;
            boolean past = i < blank.scores().size();
            boolean now = i == blank.scores().size();
            graphics.fill(x, y, x + width - 4, y + STEP_HEIGHT, now ? GOLD : 0xFF6E6E6E);
            graphics.fill(x + 1, y + 1, x + width - 5, y + STEP_HEIGHT - 1, past ? 0xFFA9C6A2 : now ? 0xFFF4EBCF : 0xFFB9B9B9);
            Component name = Component.literal(i + 1 + ". ").append(step.displayName());
            int room = width - 10;
            graphics.drawString(font, fit(name, room), x + 4, y + 4, past || now ? 0xFF202020 : DIM, false);
            Component below = past ? Component.translatable("gui.reikocars.machine.score", blank.scores().get(i)) : step.machine().displayName();
            graphics.drawString(font, fit(below, room), x + 4, y + 14, past ? 0xFF2F5D34 : now && step.machine() != here ? BAD : DIM, false);
        }
    }

    /** The step whose box the mouse is on (there isn't always room for its whole name in it), or null. */
    @Nullable
    private Operation stepAt(int mouseX, int mouseY) {
        Blank blank = blank();
        int x = mouseX - leftPos - VIEW_X;
        int y = mouseY - topPos - STEPS_Y;
        if (blank == null || x < 0 || y < 0 || y >= STEP_HEIGHT) {
            return null;
        }
        List<Operation> steps = blank.steps();
        int i = x / ((WIDTH - 2 * VIEW_X + 4) / steps.size());
        return i < steps.size() ? steps.get(i) : null;
    }

    /** What rank whoever's at it is, how far it is to the next, and what that makes possible. */
    private void drawRank(GuiGraphics graphics) {
        Rank rank = menu.rank();
        Rank next = rank.next();
        int x = leftPos + VIEW_X;
        int y = topPos + BUTTONS_Y - 19;
        graphics.drawString(font, Component.translatable("gui.reikocars.machine.rank", rank.displayName(), rank.best.displayName()), x, y, LABEL_COLOR, false);
        int points = menu.points();
        Component to = next == null ? Component.translatable("gui.reikocars.machine.rank.top", points)
                : Component.translatable("gui.reikocars.machine.rank.next", points, next.points, next.displayName());
        graphics.drawString(font, to, leftPos + WIDTH - VIEW_X - font.width(to), y, DIM, false);
        int wide = WIDTH - 2 * VIEW_X;
        graphics.fill(x, y + 11, x + wide, y + 14, 0xFF8B8B8B);
        float share = next == null ? 1.0F : (float) (points - rank.points) / (next.points - rank.points);
        graphics.fill(x, y + 11, x + Math.round(wide * Mth.clamp(share, 0.0F, 1.0F)), y + 14, 0xFFD9A21B);
    }

    // ---- with nothing on it ----

    /** The player's inventory slots with a blank in that this machine's next for, or that only wants a name. */
    private List<Integer> carried() {
        List<Integer> slots = new ArrayList<>();
        MachineBlockEntity machine = machine();
        if (machine != null && machine.work().isEmpty()) {
            List<ItemStack> items = menu.inventory().items;
            for (int i = 0; i < items.size() && slots.size() < 14; i++) {
                if (Blank.of(items.get(i)) != null && machine.refusal(items.get(i), minecraft.player) == null) {
                    slots.add(i);
                }
            }
        }
        return slots;
    }

    private int blankAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - VIEW_X - 16;
        double y = mouseY - topPos - VIEW_Y - 78;
        if (x < 0 || y < 0 || y >= 18) {
            return -1;
        }
        List<Integer> slots = carried();
        int i = (int) (x / 20);
        return i < slots.size() ? slots.get(i) : -1;
    }

    private void drawEmpty(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + STEPS_Y;
        int x1 = leftPos + WIDTH - VIEW_X;
        int y1 = topPos + VIEW_BOTTOM;
        sunken(graphics, x0, y0, x1, y1, WorkView.DARK);
        int y = write(graphics, Component.translatable("gui.reikocars.machine.empty"), x0 + 16, y0 + 12, x1 - x0 - 32, PALE);
        write(graphics, Component.translatable("gui.reikocars.machine.empty.how"), x0 + 16, y + 5, x1 - x0 - 32, MUTED_ON_DARK);
        List<Integer> slots = carried();
        if (!slots.isEmpty()) {
            graphics.drawString(font, Component.translatable("gui.reikocars.machine.carried"), x0 + 16, topPos + VIEW_Y + 65, PALE, false);
        }
        for (int i = 0; i < slots.size(); i++) {
            int x = x0 + 16 + i * 20;
            int top = topPos + VIEW_Y + 78;
            ItemStack stack = menu.inventory().items.get(slots.get(i));
            graphics.fill(x, top, x + 18, top + 18, blankAt(mouseX, mouseY) == slots.get(i) ? GOLD : 0xFF4A515C);
            graphics.fill(x + 1, top + 1, x + 17, top + 17, 0xFF2A3038);
            graphics.renderItem(stack, x + 1, top + 1);
            graphics.renderItemDecorations(font, stack, x + 1, top + 1);
        }
    }

    /** Writes {@code text} in lines, and says where they end. */
    private int write(GuiGraphics graphics, Component text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(text, width)) {
            graphics.drawString(font, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    // ---- cut to size ----

    private void drawSize(GuiGraphics graphics, MachineBlockEntity machine, Operation step, Blank blank) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + VIEW_Y;
        int x1 = leftPos + DIAL_X;
        int y1 = topPos + VIEW_BOTTOM;
        float left = left();
        sunken(graphics, x0, y0, x1, y1, WorkView.DARK);
        graphics.enableScissor(x0, y0, x1, y1);
        graphics.drawManaged(() -> view.drawSize(graphics, step.look(), machine.machine(), machine.seed(), left, feeding != 0L, x0, y0, x1, y1));
        graphics.disableScissor();
        if (cuts() == 0 && feeding == 0L && !isScoreUp()) {
            caption(graphics, Component.translatable("gui.reikocars.machine.size.hint"), x0, x1, y1);
        }
        drawDial(graphics, left);
    }

    /** A line or two of help along the bottom of the view. */
    private void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.fill(x0, top, x1, y1, 0xC8101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, PALE, false);
        }
    }

    /** A dial that goes round once every twenty thou, and stands straight up when it's to size. */
    private void drawDial(GuiGraphics graphics, float left) {
        float cx = leftPos + (DIAL_X + WIDTH) / 2.0F;
        float cy = topPos + VIEW_Y + 41.0F;
        graphics.drawManaged(() -> {
            Ink.disc(graphics, cx, cy, 40.0F, 0xFF2B3036);
            Ink.disc(graphics, cx, cy, 38.0F, 0xFF9AA3AC);
            Ink.disc(graphics, cx, cy, 36.0F, 0xFFF5F3EA);
            Ink.arc(graphics, cx, cy, 27.0F, 36.0F, -0.05F, 0.05F, 0xFF8FCB9A);
            Ink.arc(graphics, cx, cy, 27.0F, 36.0F, 0.05F, 0.2F, 0xFFF0B5AC); // (past it, there's too much gone)
            for (int i = 0; i < 20; i++) {
                float turn = i / 20.0F;
                Ink.arc(graphics, cx, cy, i % 5 == 0 ? 29.0F : 32.0F, 35.0F, turn - 0.004F, turn + 0.004F, 0xFF30343A);
            }
            float turn = -left / 20.0F * Mth.TWO_PI;
            Ink.line(graphics, cx - Mth.sin(turn) * 9.0F, cy + Mth.cos(turn) * 9.0F, cx + Mth.sin(turn) * 31.0F, cy - Mth.cos(turn) * 31.0F, 2.0F, 0xFFC0261C);
            Ink.disc(graphics, cx, cy, 3.5F, 0xFF30343A);
        });
        for (int i = 1; i < 4; i++) {
            float turn = i / 4.0F * Mth.TWO_PI;
            String number = Integer.toString(20 - i * 5);
            graphics.drawString(font, number, Math.round(cx + Mth.sin(turn) * 22.0F - font.width(number) / 2.0F), Math.round(cy - Mth.cos(turn) * 22.0F - 4), 0xFF6A6F76, false);
        }
        int middle = Math.round(cx);
        int y = topPos + VIEW_Y + 84;
        boolean over = left < 0.0F;
        Component much = Component.translatable(over ? "gui.reikocars.machine.over" : "gui.reikocars.machine.left", String.format(Locale.ROOT, "%.1f", Math.abs(left)));
        graphics.drawString(font, much, middle - font.width(much) / 2, y, over ? BAD : left < 1.0F ? GOOD : LABEL_COLOR, false);
        Component name = Component.translatable("gui.reikocars.machine.cuts");
        int wide = font.width(name) + 5 + Cutting.CUTS * 9;
        graphics.drawString(font, name, middle - wide / 2, y + 13, DIM, false);
        for (int i = 0; i < Cutting.CUTS; i++) {
            float x = middle - wide / 2.0F + font.width(name) + 9 + i * 9;
            boolean used = i < cuts() + (feeding != 0L ? 1 : 0);
            Ink.disc(graphics, x, y + 16.5F, 3.5F, 0xFF4A515C);
            Ink.disc(graphics, x, y + 16.5F, 2.5F, used ? 0xFF8B8B8B : GOLD);
        }
        graphics.flush();
    }

    // ---- along a line ----

    private void drawLine(GuiGraphics graphics, Blank blank) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + VIEW_Y;
        int x1 = leftPos + WIDTH - VIEW_X;
        int y1 = topPos + VIEW_BOTTOM;
        sunken(graphics, x0, y0, x1, y1, WorkView.DARK);
        if (line.length == 0) {
            return;
        }
        boolean moving = following != 0L;
        float along = moving ? Math.min(1.0F, (Util.getMillis() - following) / 1000.0F / Cutting.travel(pace())) : awaited != null ? 1.0F : 0.0F;
        graphics.enableScissor(x0, y0, x1, y1);
        graphics.drawManaged(() -> view.drawLine(graphics, line, cut, moving || awaited != null ? points : 0, along, at, moving, x0, y0, x1, y1));
        graphics.disableScissor();
        if (moving) {
            float off = Math.abs(at - Cutting.at(line, along)) * Cutting.THOU;
            Component much = Component.translatable("gui.reikocars.machine.off", String.format(Locale.ROOT, "%.1f", off));
            graphics.drawString(font, much, x1 - 12 - font.width(much), y0 + 8, off < 2.5F ? 0xFF8FE39A : off < 6.0F ? 0xFFFFE08A : 0xFFFF9C8E, true);
        } else if (awaited == null && !isScoreUp()) {
            caption(graphics, Component.translatable("gui.reikocars.machine.line.hint"), x0, x1, y1);
        }
    }

    // ---- how it came out ----

    /** How the last step came out, over the middle of the view, for a moment. */
    private void drawScore(GuiGraphics graphics, MachineBlockEntity machine, Blank blank) {
        if (blank.scores().isEmpty()) {
            return;
        }
        Operation last = blank.steps().get(blank.scores().size() - 1);
        int score = blank.scores().getLast();
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        Component verdict = Component.translatable("gui.reikocars.machine.verdict." + (score >= 94 ? "best" : score >= 80 ? "good" : score >= 55 ? "fair" : score >= 30 ? "poor" : "bad"));
        String off = String.format(Locale.ROOT, "%.1f", Math.abs(machine.off()));
        Component how = Component.translatable(last.look().traced ? "gui.reikocars.machine.came.off" : machine.off() < 0.0F ? "gui.reikocars.machine.came.under"
                : "gui.reikocars.machine.came.over", off);
        int half = Math.max(70, Math.max(font.width(verdict), font.width(how)) / 2 + 34);
        int cx = leftPos + WIDTH / 2;
        int y = topPos + VIEW_Y + 28;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(cx - half, y, cx + half, y + 40, 0xF0101418);
        graphics.renderOutline(cx - half, y, 2 * half, 40, color);
        graphics.pose().pushPose();
        graphics.pose().translate(cx - half + 8, y + 10, 0.0F);
        graphics.pose().scale(2.5F, 2.5F, 1.0F);
        graphics.drawString(font, Integer.toString(score), 0, 0, color, false);
        graphics.pose().popPose();
        int x = cx - half + 14 + Math.round(font.width(Integer.toString(score)) * 2.5F);
        graphics.drawString(font, verdict, x, y + 10, PALE, false);
        graphics.drawString(font, how, x, y + 23, MUTED_ON_DARK, false);
        graphics.pose().popPose();
    }

    /** The next step's for the other machine. */
    private void drawElsewhere(GuiGraphics graphics, Blank blank) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + VIEW_Y;
        int x1 = leftPos + WIDTH - VIEW_X;
        int y1 = topPos + VIEW_BOTTOM;
        Operation next = blank.next();
        sunken(graphics, x0, y0, x1, y1, WorkView.DARK);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF34465A, 0xFF161D26);
        turning(graphics, blank, x0, y0, x0 + 132, y1);
        if (next != null && !isScoreUp()) {
            int y = write(graphics, Component.translatable("gui.reikocars.machine.elsewhere", next.displayName(), next.machine().displayName()), x0 + 140, y0 + 30,
                    x1 - x0 - 150, PALE);
            write(graphics, Component.translatable("gui.reikocars.machine.elsewhere.how"), x0 + 140, y + 5, x1 - x0 - 150, MUTED_ON_DARK);
        }
    }

    private void turning(GuiGraphics graphics, Blank blank, int x0, int y0, int x1, int y1) {
        graphics.enableScissor(x0, y0, x1, y1);
        PartPreview.draw(graphics, blank.part(), (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, x1 - x0 - 10, y1 - y0 - 14, 215.0F + Util.getMillis() % 12000L * 0.03F);
        graphics.disableScissor();
    }

    /** All done but for the name on it. */
    private void drawFinished(GuiGraphics graphics, Blank blank) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + VIEW_Y;
        int x1 = leftPos + WIDTH - VIEW_X;
        int y1 = topPos + VIEW_BOTTOM;
        sunken(graphics, x0, y0, x1, y1, WorkView.DARK);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF34465A, 0xFF161D26);
        turning(graphics, blank, x0, y0, x0 + 136, y1);
        if (isScoreUp()) {
            shop.visible = false;
            return;
        }
        shop.visible = true;
        Rank rank = menu.rank();
        Workmanship made = Workmanship.of(blank.average());
        Workmanship level = MachineBlockEntity.level(blank, rank);
        int x = x0 + 142;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y0 + 7, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, level.displayName().copy().withStyle(level.style), 0, 0, PALE, true);
        graphics.pose().popPose();
        int wide = x1 - 6 - x;
        int y = write(graphics, Component.translatable("gui.reikocars.machine.average", blank.average()), x, y0 + 25, wide, MUTED_ON_DARK);
        y = write(graphics, level == Workmanship.SOUND ? Component.translatable("gui.reikocars.machine.as_bench")
                : Component.translatable("gui.reikocars.machine.against_bench", level.percent()), x, y, wide, MUTED_ON_DARK);
        if (made != level) {
            write(graphics, Component.translatable("gui.reikocars.machine.held", made.displayName(), rank.best.displayName()), x, y + 1, wide, 0xFFFFE08A);
        }
        graphics.drawString(font, Component.translatable("gui.reikocars.machine.shop"), x, y0 + 72, PALE, false);
    }
}
