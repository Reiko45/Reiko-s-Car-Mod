package com.reiko.cars.client.gears;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.gears.GearCutting;
import com.reiko.cars.gears.Teeth;
import com.reiko.cars.network.GearCutPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** The Gear Cutter's screen: how many teeth there'll be on each of the two gears that are held, what ratio that makes, and the two of them turning together. */
public final class GearCutterScreen extends Screen {
    private static final int WIDTH = 248;
    private static final int HEIGHT = 196;
    /** How far apart the middles of the two gears are drawn. */
    private static final float APART = 78.0F;

    private final BlockPos pos;
    private int teeth;
    private int left;
    private int top;
    private float turned;
    @Nullable
    private Button cut;

    private GearCutterScreen(BlockPos pos, CustomPart part, int teeth) {
        super(Component.translatable("block.reikocars.gear_cutter"));
        this.pos = pos;
        this.teeth = teeth > 0 ? teeth : part.kind() == PartKind.RING_PINION ? Teeth.PINION : 20;
    }

    public static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (part != null && Teeth.isGear(part)) {
            minecraft.setScreen(new GearCutterScreen(pos, part, GearCutting.teeth(held)));
        }
    }

    @Nullable
    private CustomPart part() {
        CustomPart part = CustomPartItem.of(minecraft.player.getMainHandItem());
        return part != null && Teeth.isGear(part) ? part : null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** How many teeth, from the fewest to the most. */
    private final class Slider extends AbstractSliderButton {
        private final int fewest;
        private final int most;

        Slider(int x, int y, int width, CustomPart part) {
            super(x, y, width, 20, Component.empty(), 0.0);
            fewest = Teeth.fewest(part);
            most = Teeth.most(part);
            value = (Mth.clamp(teeth, fewest, most) - fewest) / (double) (most - fewest);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("gui.reikocars.gear_cutter.teeth", teeth));
        }

        @Override
        protected void applyValue() {
            teeth = fewest + (int) Math.round(value * (most - fewest));
            value = (teeth - fewest) / (double) (most - fewest);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
            value = Mth.clamp(value + Math.signum(byY) / (most - fewest), 0.0, 1.0);
            applyValue();
            updateMessage();
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT || key == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) { // (one tooth at a time)
                return mouseScrolled(0.0, 0.0, 0.0, key == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT ? 1.0 : -1.0);
            }
            return super.keyPressed(key, scan, modifiers);
        }
    }

    @Override
    protected void init() {
        CustomPart part = part();
        if (part == null) {
            onClose();
            return;
        }
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        addRenderableWidget(new Slider(left + 12, top + HEIGHT - 52, WIDTH - 24, part));
        cut = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.gear_cutter.cut"), button -> {
            PacketDistributor.sendToServer(new GearCutPayload(pos, teeth));
            onClose();
        }).bounds(left + WIDTH - 92, top + HEIGHT - 27, 80, 20).build());
    }

    @Override
    public void tick() {
        if (minecraft.player == null || part() == null || !minecraft.player.canInteractWithBlock(pos, 4.0)) {
            onClose();
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF2B3038);
        graphics.fill(left + 8, top + 20, left + WIDTH - 8, top + 138, 0xFF14181E);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        CustomPart part = part();
        if (part == null || cut == null) {
            return;
        }
        Component no = GearCutting.mayNot(minecraft.player, teeth);
        cut.active = no == null;
        graphics.drawString(font, part.displayName(), left + 10, top + 7, 0xFFE6EBF1, false);
        boolean axle = part.kind() == PartKind.RING_PINION;
        int other = axle ? Teeth.RING : Teeth.PAIR - teeth;
        // The two of them, in mesh, on the left; what that comes to, on the right.
        float pitch = APART / (teeth + other); // (the radius of a gear, for each tooth it has)
        turned += minecraft.getTimer().getRealtimeDeltaTicks() * 0.02F;
        float small = teeth * pitch;
        float big = other * pitch;
        float x0 = left + 82 - (big + APART + small) / 2.0F + small;
        // Where they touch, one's tooth is the other's gap.
        gear(graphics, x0, top + 79, small, teeth, turned * Mth.TWO_PI * 11.0F / teeth % Mth.TWO_PI, 0xFFE0A94E, 0xFFB98232);
        gear(graphics, x0 + APART, top + 79, big, other, Mth.PI + Mth.PI / other - turned * Mth.TWO_PI * 11.0F / other % Mth.TWO_PI, 0xFFB9C3CF, 0xFF8C97A5);
        Component stamp = Component.literal(Teeth.stamp(part, teeth));
        int x = left + 162;
        graphics.drawString(font, stamp, x, top + 28, 0xFF8D9AAA, false);
        graphics.pose().pushPose();
        graphics.pose().translate(x, top + 42, 0);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);
        graphics.drawString(font, Teeth.text(Teeth.ratio(part, teeth)), 0, 0, 0xFFFFFFFF, false);
        graphics.pose().popPose();
        graphics.drawString(font, Component.translatable("gui.reikocars.gear_cutter.to_one"), x, top + 61, 0xFF8D9AAA, false);
        int y = top + 78;
        for (FormattedCharSequence line : font.split(Component.translatable("gui.reikocars.gear_cutter." + (axle ? "axle" : "pair")), WIDTH - 162 - 12)) {
            graphics.drawString(font, line, x, y, 0xFF8D9AAA, false);
            y += 10;
        }
        // What it takes.
        int at = top + HEIGHT - 25;
        graphics.renderItem(new ItemStack(Items.IRON_INGOT), left + 10, at);
        Component says = no != null ? no : Component.translatable("gui.reikocars.gear_cutter.cost");
        int line = at + (font.split(says, WIDTH - 130).size() > 1 ? -1 : 4);
        for (FormattedCharSequence each : font.split(says, WIDTH - 130)) {
            graphics.drawString(font, each, left + 30, line, no != null ? 0xFFFFC247 : 0xFFB6C0CC, false);
            line += 10;
        }
    }

    /** A gear, face on: its teeth, its rim, and the bore through the middle. */
    private static void gear(GuiGraphics graphics, float x, float y, float radius, int teeth, float turn, int color, int inner) {
        VertexConsumer out = graphics.bufferSource().getBuffer(RenderType.gui());
        Matrix4f pose = graphics.pose().last().pose();
        float deep = 60.0F / Math.max(30, teeth) * 1.5F;
        float root = radius - deep;
        float tip = radius + deep * 0.8F;
        float each = Mth.TWO_PI / teeth;
        for (int i = 0; i < teeth; i++) {
            float at = turn + i * each;
            quad(out, pose, x, y, root - 0.2F, at - each * 0.32F, at + each * 0.32F, tip, at - each * 0.15F, at + each * 0.15F, color);
        }
        int pieces = 48;
        float bore = Math.min(6.0F, radius * 0.32F);
        for (int i = 0; i < pieces; i++) {
            float from = Mth.TWO_PI * i / pieces;
            float to = Mth.TWO_PI * (i + 1) / pieces;
            quad(out, pose, x, y, Math.max(bore, root - 5.0F), from, to, root, from, to, color);
            if (root - 5.0F > bore + 4.0F) {
                quad(out, pose, x, y, bore + 4.0F, from, to, root - 5.0F, from, to, inner);
                quad(out, pose, x, y, bore, from, to, bore + 4.0F, from, to, color);
            }
        }
        // A mark on it, to see it turn by.
        quad(out, pose, x, y, bore + 0.5F, turn - 0.14F, turn + 0.14F, bore + 3.0F, turn - 0.1F, turn + 0.1F, 0xFF14181E);
    }

    private static void quad(VertexConsumer out, Matrix4f pose, float x, float y, float near, float near0, float near1, float far, float far0, float far1, int color) {
        out.addVertex(pose, x + near * Mth.cos(near0), y + near * Mth.sin(near0), 0.0F).setColor(color);
        out.addVertex(pose, x + near * Mth.cos(near1), y + near * Mth.sin(near1), 0.0F).setColor(color);
        out.addVertex(pose, x + far * Mth.cos(far1), y + far * Mth.sin(far1), 0.0F).setColor(color);
        out.addVertex(pose, x + far * Mth.cos(far0), y + far * Mth.sin(far0), 0.0F).setColor(color);
    }
}
