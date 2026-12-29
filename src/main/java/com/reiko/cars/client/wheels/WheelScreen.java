package com.reiko.cars.client.wheels;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.network.WheelMakingPayload;
import com.reiko.cars.wheels.Forming;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.wheels.WheelDesign;
import com.reiko.cars.wheels.WheelMenu;
import com.reiko.cars.wheels.WheelShop;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * What the Wheel Foundry's screen and the Tire Press's have in common. First there's something to draw up: a list of what to pick, what it
 * looks like and what it takes. Then it's made, a step every tick, and at the end there's how it came out.
 */
public abstract class WheelScreen<D extends WheelDesign> extends ShopScreenBase<WheelMenu> {
    protected static final int WIDTH = 340;
    protected static final int HEIGHT = 222;
    protected static final int BUTTONS_Y = HEIGHT - 26;
    protected static final int COST_Y = HEIGHT - 47;
    protected static final int ROW = 14;
    protected static final int DIM = 0xFF5B6470;
    protected static final int BAD = 0xFFB3261E;
    protected static final int GOOD = 0xFF2E8B57;
    protected static final int PALE = 0xFFE8EBEF;
    protected static final int MUTED_ON_DARK = 0xFF98A1AD;
    protected static final int GREEN = 0xFF7BD88F;
    protected static final int AMBER = 0xFFFFC83D;
    protected static final int RED = 0xFFFF7A6B;

    /** The last of each that was drawn up, for the next time, and for showing one with the other. */
    protected static RimDesign lastRim = RimDesign.PLAIN;
    protected static TireDesign lastTire = TireDesign.PLAIN;

    /** What's going on. */
    protected enum Phase {
        DRAWING, MAKING,
        /** It's done, but the server hasn't said how it came out yet. */
        WAITING, DONE
    }

    /** Something to pick: what it's called, what it is now, and going on to the next of them or back. */
    protected record Row(Component label, Supplier<Component> value, IntConsumer step, @Nullable Component hint, @Nullable IntSupplier chip) {
    }

    protected D design;
    protected Phase phase = Phase.DRAWING;
    protected Forming forming;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int count = 1;
    private int seen;
    private long waiting;
    private String verdict = "good";

    protected final List<Row> rows = new ArrayList<>();
    private final int rowsX;
    private final int rowsY;
    private final int rowsWidth;

    /** Which way it's turned, and whether the mouse has hold of it. */
    protected float yaw = -28.0F;
    protected float yawBefore = yaw;
    private boolean turning;
    /** Whether the button or the space bar's held down, while it's being made. */
    protected boolean holding;

    private Button one;
    private Button set;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;

    protected WheelScreen(WheelMenu menu, Inventory inventory, Component title, D design, int rowsX, int rowsY, int rowsWidth) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        this.design = design;
        this.rowsX = rowsX;
        this.rowsY = rowsY;
        this.rowsWidth = rowsWidth;
        this.seen = menu.times();
    }

    /** The screen for whichever {@code menu} is of. */
    public static WheelScreen<?> of(WheelMenu menu, Inventory inventory, Component title) {
        return menu.shop == WheelShop.FOUNDRY ? new FoundryScreen(menu, inventory, title) : new PressScreen(menu, inventory, title);
    }

    // ---- what each of them does its own way ----

    /** Takes a design up, from a code or a list. */
    protected abstract void take(D design);

    /** {@code design}, if it's one for this. */
    @Nullable
    protected abstract D mine(@Nullable WheelDesign design);

    /** What whoever's at it is doing this tick. */
    protected abstract int input();

    protected abstract void drawDrawing(GuiGraphics graphics, float partialTick, int mouseX, int mouseY);

    protected abstract void drawMaking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1);

    /** Whether to put the maker's name on it. */
    protected boolean isSigned() {
        return false;
    }

    protected void started() {
    }

    // ---- buttons ----

    @Override
    protected void init() {
        super.init();
        one = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.one." + menu.shop.getSerializedName()), button -> start(1))
                .bounds(leftPos + 8, topPos + BUTTONS_Y, 92, 18).build());
        set = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.set", WheelMenu.SET), button -> start(WheelMenu.SET))
                .bounds(leftPos + 103, topPos + BUTTONS_Y, 82, 18).build());
        set.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.wheels.set.hint", WheelMenu.SET)));
        copy = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.copy"), button -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(Component.translatable("gui.reikocars.wheels.copied"), true);
        }).bounds(leftPos + WIDTH - 146, topPos + BUTTONS_Y, 67, 18).build());
        copy.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.wheels.copy.hint")));
        paste = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.paste"), button -> paste(minecraft.keyboardHandler.getClipboard()))
                .bounds(leftPos + WIDTH - 75, topPos + BUTTONS_Y, 67, 18).build());
        again = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.again"), button -> start(count))
                .bounds(leftPos + 8, topPos + BUTTONS_Y, 120, 18).build());
        back = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.back"), button -> phase(Phase.DRAWING))
                .bounds(leftPos + WIDTH - 128, topPos + BUTTONS_Y, 120, 18).build());
        leave = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.leave"), button -> leave())
                .bounds(leftPos + WIDTH - 98, topPos + BUTTONS_Y, 90, 18).build());
        refresh();
    }

    protected void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        refresh();
    }

    protected void refresh() {
        boolean drawing = phase == Phase.DRAWING;
        one.visible = set.visible = copy.visible = paste.visible = drawing;
        one.active = menu.canMake(design, 1);
        set.active = menu.canMake(design, WheelMenu.SET);
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design, count);
        leave.visible = phase == Phase.MAKING && !forming.isUsed();
    }

    private void paste(String text) {
        WheelDesign shared = WheelDesign.shared(text == null ? "" : text);
        D mine = mine(shared);
        if (mine == null) {
            showFeedback(Component.translatable(shared == null ? "gui.reikocars.wheels.no_code" : "gui.reikocars.wheels.other_code"), false);
        } else {
            take(mine);
            showFeedback(Component.translatable("gui.reikocars.wheels.pasted"), true);
            refresh();
        }
    }

    protected static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- making it ----

    /** Starts on {@code count} of what's drawn up. */
    public void start(int count) {
        if (!menu.canMake(design, count)) {
            return;
        }
        this.count = count;
        forming = Forming.of(design);
        trace.reset();
        told = false;
        seen = menu.times();
        clearFeedback();
        PacketDistributor.sendToServer(new WheelMakingPayload(WheelMakingPayload.START, design, count, isSigned(), new byte[0]));
        phase(Phase.MAKING);
        started();
    }

    private void leave() {
        PacketDistributor.sendToServer(WheelMakingPayload.of(WheelMakingPayload.STOP, design));
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void make() {
        int input = input();
        forming.step(input);
        trace.write(input);
        if (forming.isUsed() && !told) {
            told = true;
            PacketDistributor.sendToServer(WheelMakingPayload.of(WheelMakingPayload.USED, design));
            refresh();
        }
        if (forming.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = forming.verdict();
        PacketDistributor.sendToServer(new WheelMakingPayload(WheelMakingPayload.DONE, design, count, isSigned(), trace.toByteArray()));
        waiting = net.minecraft.Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        yawBefore = yaw;
        if (!turning) {
            yaw += 0.8F;
        }
        if (phase == Phase.MAKING) {
            make();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                phase(Phase.DONE);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F));
            } else if (net.minecraft.Util.getMillis() - waiting > 4000L) {
                phase(Phase.DRAWING);
            }
        } else {
            refresh();
        }
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public Forming forming() {
        return forming;
    }

    /** Whatever's under way stays the way it is. */
    @Override
    public void onClose() {
        if (phase == Phase.MAKING && forming.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    /** Where a noise from this machine comes from. */
    protected Vec3 place() {
        return Vec3.atCenterOf(menu.pos());
    }

    protected boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    // ---- the mouse and the keys ----

    protected void row(String key, Supplier<Component> value, IntConsumer step) {
        rows.add(new Row(Component.translatable("gui.reikocars.wheels.row." + key), value, step, Component.translatable("gui.reikocars.wheels.row." + key + ".hint"), null));
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    protected static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - rowsX;
        double y = mouseY - topPos - rowsY;
        int i = Mth.floor(y / ROW);
        return phase != Phase.DRAWING || x < 0 || x >= rowsWidth || i < 0 || i >= rows.size() ? -1 : i;
    }

    /** Where what a row's set to starts: its arrow back's there. */
    private int valueX() {
        return rowsX + Math.round(rowsWidth * 0.42F);
    }

    /** Whether the mouse is on what's being shown, to turn it. */
    protected abstract boolean overPicture(double x, double y);

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            holding = true;
            return true;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            boolean left = mouseX - leftPos >= valueX() && mouseX - leftPos < valueX() + 10;
            rows.get(row).step.accept(button == 1 || left ? -1 : 1);
            click();
            refresh();
            return true;
        }
        if (phase == Phase.DRAWING && button == 0 && overPicture(mouseX - leftPos, mouseY - topPos)) {
            turning = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (turning) {
            yaw += (float) dragX * 1.2F;
            yawBefore = yaw;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            holding = false;
            turning = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && scrollY != 0.0) {
            rows.get(row).step.accept(scrollY > 0.0 ? 1 : -1);
            refresh();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.MAKING && key == GLFW.GLFW_KEY_SPACE) {
            holding = true;
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE) {
            holding = false;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && rows.get(row).hint != null && mouseX - leftPos < valueX()) {
            graphics.renderTooltip(font, font.split(rows.get(row).hint, 180), mouseX, mouseY);
        } else if (phase == Phase.DRAWING) {
            int material = materialAt(mouseX, mouseY);
            if (material >= 0) {
                SizedIngredient wants = design.materials().get(material);
                graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(),
                        Component.translatable("gui.reikocars.wheels.carried", menu.carried(wants), wants.count()).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            } else {
                hover(graphics, mouseX, mouseY);
            }
        }
    }

    /** Whatever else there is to say about what the mouse is on. */
    protected void hover(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    protected static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        if (phase == Phase.DRAWING) {
            drawDrawing(graphics, partialTick, mouseX, mouseY);
            drawRows(graphics, mouseX, mouseY);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + 18;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        drawMaking(graphics, partialTick, mouseX, mouseY, x0, y0, x1, y1);
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        Component name = Component.literal(design.displayName().getString());
        name = fit(count > 1 && phase != Phase.DRAWING ? Component.translatable("gui.reikocars.machine.several", count, name) : name, WIDTH - 24 - font.width(title));
        graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        if (phase == Phase.DRAWING) {
            drawFeedback(graphics, 8, HEIGHT - 6, LABEL_COLOR);
        }
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        int from = leftPos + valueX();
        int to = leftPos + rowsX + rowsWidth;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = topPos + rowsY + i * ROW;
            graphics.drawString(font, fit(row.label, valueX() - rowsX - 4), leftPos + rowsX, y + 3, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX < from + 10;
            graphics.drawString(font, "<", from + 3, y + 3, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 3, i == hovered && !left ? 0xFF000000 : DIM, false);
            Component value = fit(row.value.get(), to - from - 22 - (row.chip == null ? 0 : 12));
            int x = from + (to - from - font.width(value)) / 2;
            if (row.chip != null) {
                x -= 6;
                graphics.fill(x - 1, y + 2, x + 9, y + ROW - 3, 0xFF202020);
                graphics.fill(x, y + 3, x + 8, y + ROW - 4, 0xFF000000 | row.chip.getAsInt());
                x += 12;
            }
            graphics.drawString(font, value, x, y + 3, 0xFF202020, false);
        }
    }

    // ---- what it takes ----

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : design.materials()) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        Component each = Component.translatable(free ? "gui.reikocars.paint_booth.free" : "gui.reikocars.wheels.each");
        graphics.drawString(font, fit(each, leftPos + WIDTH - 8 - x), x + 2, topPos + COST_Y + 5, DIM, false);
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + 8;
        List<SizedIngredient> all = design.materials();
        for (int i = 0; i < all.size() && y >= 0 && y < 16; i++) {
            int wide = 21 + font.width("x" + all.get(i).count());
            if (mouseX >= x && mouseX < x + wide) {
                return i;
            }
            x += wide;
        }
        return -1;
    }

    // ---- wheels ----

    protected static CustomPart part(WheelDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    /** Draws a wheel about (cx, cy), its tire {@code radius} big, turned {@code yaw} from looking straight at its outside, and tipped by {@code pitch}. */
    protected static void wheel(GuiGraphics graphics, @Nullable RimDesign rim, @Nullable TireDesign tire, float cx, float cy, float radius, float yaw, float pitch, int tint) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 120.0F);
        float scale = radius / (WheelItemRenderer.ACROSS / 2.0F);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F - yaw));
        Lighting.setupForEntityInInventory();
        if (rim != null) {
            CustomPart part = part(rim);
            WheelItemRenderer.draw(part, part.factoryColor(), tint, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        if (tire != null) {
            CustomPart part = part(tire);
            WheelItemRenderer.draw(part, part.factoryColor(), tint, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    // ---- heat ----

    /** What something glows like at {@code heat}: 1 is just melted. */
    protected static int glow(float heat) {
        float[] at = {0.0F, 0.45F, 0.8F, 1.0F, 1.15F, 1.4F};
        int[] color = {0x2C2E33, 0x5A1C12, 0xC23A18, 0xF0741F, 0xFFC24C, 0xFFF4CC};
        for (int i = 1; i < at.length; i++) {
            if (heat < at[i]) {
                return 0xFF000000 | net.minecraft.util.FastColor.ARGB32.lerp(Mth.clamp((heat - at[i - 1]) / (at[i] - at[i - 1]), 0.0F, 1.0F), 0xFF000000 | color[i - 1], 0xFF000000 | color[i]);
            }
        }
        return 0xFF000000 | color[color.length - 1];
    }

    /** A gauge for how hot it is, up the left of the view, with a bracket where that's just right. */
    protected void drawHeat(GuiGraphics graphics, int x, int y, int height, float most) {
        int wide = 14;
        graphics.fill(x - 2, y - 2, x + wide + 2, y + height + 2, 0xFF0B0C0E);
        for (int i = 0; i < height; i++) {
            graphics.fill(x, y + height - 1 - i, x + wide, y + height - i, Ink.shade(glow((float) i / height * most), 0.75F));
        }
        int low = y + height - Math.round(forming.low() / most * height);
        int high = y + height - Math.round(forming.high() / most * height);
        graphics.fill(x - 4, high, x + wide + 4, high + 1, GREEN);
        graphics.fill(x - 4, low, x + wide + 4, low + 1, GREEN);
        graphics.fill(x - 5, high, x - 3, low + 1, GREEN);
        graphics.fill(x + wide + 3, high, x + wide + 5, low + 1, GREEN);
        int at = y + height - Math.round(Mth.clamp(forming.heat() / most, 0.0F, 1.0F) * height);
        boolean right = forming.heat() >= forming.low() && forming.heat() <= forming.high();
        graphics.fill(x - 3, at - 2, x + wide + 3, at + 2, 0xFF101010);
        graphics.fill(x - 2, at - 1, x + wide + 2, at + 1, right ? 0xFFFFFFFF : 0xFFE0A0A0);
        Component name = Component.translatable("gui.reikocars.wheels.heat");
        graphics.drawString(font, name, x + wide / 2 - font.width(name) / 2, y - 13, MUTED_ON_DARK, false);
    }

    /** A line or two of help along the bottom of the view. */
    protected void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    // ---- how it came out ----

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        String shop = menu.shop.getSerializedName();
        Component how = Component.translatable("gui.reikocars.wheels.verdict." + shop + "." + verdict);
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        Component then = Component.translatable("gui.reikocars.wheels.then." + shop);
        int half = 118;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(how, half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(then, half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + 18 + (BUTTONS_Y - 24 - height) / 2;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 320.0F);
        graphics.fill(cx - half - 1, y - 1, cx + half + 1, y + height + 1, color);
        graphics.fill(cx - half, y, cx + half, y + height, 0xF4181B20);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, y + 7, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, head, -font.width(head) / 2, 0, color, false);
        graphics.pose().popPose();
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), cx - font.width(lines.get(i)) / 2, y + 23 + i * 10 + (i >= split ? 3 : 0), i < split ? PALE : MUTED_ON_DARK, false);
        }
        graphics.pose().popPose();
    }
}
