package com.reiko.cars.client.turbo;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.network.TurboBenchPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.turbo.Balancer;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.TurboBenching;
import com.reiko.cars.turbo.TurboText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A Turbo Bench's screen: how big what's held is going to be, and what that'll do. A wheel that's been cut to a size hangs there on its shaft, free to roll,
 * and stops with its heavy side down; that's where to put the grinder.
 */
public final class TurboBenchScreen extends Screen {
    private static final int WIDTH = 276;
    private static final int HEIGHT = 208;
    /** The dark part, with the drawing in it. */
    private static final int BOX = 134;
    private static final int BOX_TOP = 20;
    private static final int BOX_BOTTOM = 154;
    private static final int INK = 0xFFE6EBF1;
    private static final int DIM = 0xFF8D9AAA;

    private final BlockPos pos;
    private int step;
    private int left;
    private int top;
    @Nullable
    private Button make;
    @Nullable
    private Button done;

    // ---- the wheel on its shaft ----

    /** What it was when it went on there; and every go with the grinder since. */
    private int hung = -1;
    private final List<Integer> goes = new ArrayList<>();
    private double[] heavy = {0.0, 0.0};
    /** How far it's rolled, and how fast it's rolling, in radians. */
    private double turned;
    private double rolling;
    private int sparks;
    private double sparksAt;

    private TurboBenchScreen(BlockPos pos, int step) {
        super(Component.translatable("block.reikocars.turbo_bench"));
        this.pos = pos;
        this.step = step;
    }

    public static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player.getMainHandItem();
        Sizes sizes = Sizes.of(CustomPartItem.of(held));
        if (sizes != null) {
            int at = Sizes.step(TurboBenching.setting(held));
            minecraft.setScreen(new TurboBenchScreen(pos, at > 0 ? at : sizes.nearest(sizes == Sizes.WHEEL ? 54.0 : sizes == Sizes.PIPE ? 2.5 : 3.0)));
        }
    }

    @Nullable
    private CustomPart part() {
        CustomPart part = CustomPartItem.of(minecraft.player.getMainHandItem());
        return Sizes.of(part) == null ? null : part;
    }

    private int setting() {
        return TurboBenching.setting(minecraft.player.getMainHandItem());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** From the smallest there is to the biggest. */
    private final class Slider extends AbstractSliderButton {
        private final Sizes sizes;

        Slider(int x, int y, int width, Sizes sizes) {
            super(x, y, width, 20, Component.empty(), 0.0);
            this.sizes = sizes;
            step = Mth.clamp(step, 1, sizes.count);
            value = (step - 1) / (double) (sizes.count - 1);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("gui.reikocars.turbo_bench.size." + sizes.id(), TurboText.big(sizes, sizes.at(step))));
        }

        @Override
        protected void applyValue() {
            step = 1 + (int) Math.round(value * (sizes.count - 1));
            value = (step - 1) / (double) (sizes.count - 1);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
            value = Mth.clamp(value + Math.signum(byY) / (sizes.count - 1), 0.0, 1.0);
            applyValue();
            updateMessage();
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT || key == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) { // (one size at a time)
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
        addRenderableWidget(new Slider(left + 8, top + HEIGHT - 50, WIDTH - 16, Sizes.of(part)));
        make = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.turbo_bench.make." + Sizes.of(part).id()), button -> {
            PacketDistributor.sendToServer(new TurboBenchPayload(pos, step, List.of()));
            if (!Sizes.isWheel(part())) {
                onClose();
            }
        }).bounds(left + WIDTH - 88, top + HEIGHT - 26, 80, 20).build());
        done = !Sizes.isWheel(part) ? null : addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.turbo_bench.balance"), button -> {
            PacketDistributor.sendToServer(new TurboBenchPayload(pos, 0, List.copyOf(goes)));
            onClose();
        }).bounds(left + 8 + BOX + 8, top + BOX_BOTTOM - 20, WIDTH - BOX - 24, 20).build());
    }

    /** Whether it's a wheel that's been cut, and is the size it says. */
    private boolean isBalancing() {
        return Sizes.isWheel(part()) && Sizes.step(setting()) > 0 && Sizes.step(setting()) == step;
    }

    @Override
    public void tick() {
        if (minecraft.player == null || part() == null || !minecraft.player.canInteractWithBlock(pos, 4.0)) {
            onClose();
            return;
        }
        int now = Sizes.isWheel(part()) ? Sizes.step(setting()) : 0;
        if (now != hung) { // fresh off the lathe, or fresh in the hand
            hung = now;
            goes.clear();
            heavy = now == 0 ? new double[] {0.0, 0.0} : Balancer.start(TurboBenching.seed(minecraft.player, part(), now));
            turned = minecraft.player.getRandom().nextDouble() * Mth.TWO_PI;
            rolling = 0.0;
        }
        sparks = Math.max(0, sparks - 1);
        if (now > 0) {
            // Its heavy side wants to be at the bottom; what holds it back is the shaft sitting on the edges.
            double side = Math.cos(turned) * heavy[0] - Math.sin(turned) * heavy[1]; // (how much of that's out to the right)
            double push = -0.011 * side;
            if (Math.abs(rolling) > 0.0015 || Math.abs(push) > 0.0007) {
                rolling = (rolling + push) * 0.955;
                rolling -= Math.signum(rolling) * Math.min(Math.abs(rolling), 0.0005);
            } else {
                rolling = 0.0;
            }
            turned += rolling;
        }
    }

    private float middleX() {
        return left + 8 + BOX / 2.0F;
    }

    private float middleY() {
        return top + (BOX_TOP + BOX_BOTTOM) / 2.0F - 4.0F;
    }

    /** How big a wheel's drawn: the biggest there is just fits. */
    private static float radius(double mm) {
        return (float) (12.0 + 44.0 * mm / 120.0);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        double x = mouseX - middleX();
        double y = middleY() - mouseY;
        if (!isBalancing() || button > 1 || Math.hypot(x, y) > radius(Sizes.WHEEL.at(step)) + 5.0F || Math.hypot(x, y) < 6.0 || goes.size() >= Balancer.MOST) {
            return false;
        }
        grind(Math.toDegrees(Math.atan2(y, x) - turned), button == 1);
        sparksAt = Math.atan2(y, x);
        sparks = 5;
        return true;
    }

    /** A go with the grinder, at an angle round the wheel itself. */
    public void grind(double degrees, boolean light) {
        int go = Math.floorMod((int) Math.round(degrees), 360) + (light ? Balancer.LIGHT : 0);
        goes.add(go);
        Balancer.grind(heavy, go);
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.TURBO_BENCH_GRIND.get(), light ? 1.3F : 1.0F, light ? 0.25F : 0.45F));
    }

    /** Which way its heavy side is, round the wheel itself, for a showcase that hasn't the patience to wait for it. */
    public double heavySide() {
        return Math.toDegrees(Math.atan2(heavy[1], heavy[0]));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
        if (super.mouseScrolled(mouseX, mouseY, byX, byY)) {
            return true;
        }
        if (isBalancing()) { // a flick of the finger
            rolling = Mth.clamp(rolling + 0.09 * byY, -0.6, 0.6);
            return true;
        }
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF2B3038);
        graphics.fill(left + 8, top + BOX_TOP, left + 8 + BOX, top + BOX_BOTTOM, 0xFF14181E);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        CustomPart part = part();
        if (part == null || make == null) {
            return;
        }
        Sizes sizes = Sizes.of(part);
        Component no = TurboBenching.mayNot(minecraft.player, step);
        make.active = no == null;
        boolean balancing = isBalancing();
        if (done != null) {
            done.visible = balancing;
            done.active = !goes.isEmpty();
        }
        graphics.drawString(font, part.displayName(), left + 10, top + 7, INK, false);
        graphics.enableScissor(left + 8, top + BOX_TOP, left + 8 + BOX, top + BOX_BOTTOM);
        switch (sizes) {
            case WHEEL -> wheel(graphics, part, balancing, partialTick);
            case PIPE -> pipe(graphics);
            case CORE -> core(graphics);
        }
        graphics.disableScissor();
        // What it comes to.
        int x = left + 8 + BOX + 8;
        int wide = WIDTH - BOX - 24;
        graphics.pose().pushPose();
        graphics.pose().translate(x, top + 20, 0);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);
        graphics.drawString(font, TurboText.big(sizes, sizes.at(step)), 0, 0, 0xFFFFFFFF, false);
        graphics.pose().popPose();
        int y = top + 41;
        for (Component line : TurboText.bench(part, sizes.at(step))) {
            for (FormattedCharSequence each : font.split(line, wide)) {
                if (balancing && y > top + BOX_BOTTOM - 52) {
                    break; // (there's something else to look at now)
                }
                graphics.drawString(font, each, x, y, 0xFFB6C0CC, false);
                y += 10;
            }
            y += 2;
        }
        if (balancing) {
            shake(graphics, x, top + BOX_BOTTOM - 47, wide);
        }
        // What it takes.
        int at = top + HEIGHT - 24;
        graphics.renderItem(new ItemStack(sizes == Sizes.CORE ? Items.COPPER_INGOT : Items.IRON_INGOT), left + 8, at);
        Component says = balancing ? Component.translatable(goes.size() >= Balancer.MOST ? "gui.reikocars.turbo_bench.thin" : "gui.reikocars.turbo_bench.how") : no != null ? no
                : Component.translatable("gui.reikocars.turbo_bench.cost." + sizes.id());
        List<FormattedCharSequence> lines = font.split(says, WIDTH - 124);
        int line = at + (lines.size() > 1 ? -1 : 4);
        for (FormattedCharSequence each : lines.subList(0, Math.min(2, lines.size()))) {
            graphics.drawString(font, each, left + 28, line, no != null && !balancing ? 0xFFFFC247 : 0xFFB6C0CC, false);
            line += 10;
        }
    }

    /** How far out it is, and how good that is. */
    private void shake(GuiGraphics graphics, int x, int y, int wide) {
        double grams = Balancer.out(heavy);
        Sizes.Balanced is = Balancer.judge(grams);
        int color = is == Sizes.Balanced.DEAD ? 0xFF60D67E : is == Sizes.Balanced.GOOD ? 0xFFFAD04E : 0xFFFF7A3C;
        graphics.drawString(font, Component.translatable("gui.reikocars.turbo_bench.out", String.format(java.util.Locale.ROOT, "%.2f", grams)), x, y - 1, INK, false);
        graphics.fill(x, y + 10, x + wide, y + 14, 0xFF14181E);
        int full = (int) Math.round(wide * Math.min(1.0, Math.sqrt(grams / 2.1)));
        graphics.fill(x, y + 10, x + Math.max(1, full), y + 14, color);
        for (double mark : new double[] {Balancer.DEAD, Balancer.GOOD}) {
            int at = x + (int) Math.round(wide * Math.sqrt(mark / 2.1));
            graphics.fill(at, y + 9, at + 1, y + 15, INK);
        }
        graphics.drawString(font, is.displayName(), x, y + 16, color, false);
    }

    // ---- the drawings ----

    private void wheel(GuiGraphics graphics, CustomPart part, boolean balancing, float partialTick) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        float radius = radius(Sizes.WHEEL.at(step));
        boolean exhaust = part.kind() == PartKind.TURBINE_WHEEL;
        int metal = exhaust ? 0xFF8A7566 : part.is("compwheel_titanium") ? 0xFF9A9AAA : 0xFFB9C3CF;
        int light = exhaust ? 0xFFB79B84 : part.is("compwheel_titanium") ? 0xFFC6C3DC : 0xFFE4EAF1;
        int dark = exhaust ? 0xFF4C3F37 : 0xFF69737F;
        float turn = -(float) (turned + rolling * partialTick); // (the screen's y goes down)
        int was = Sizes.step(setting());
        // The edges it's sitting on.
        graphics.fill((int) x - 40, (int) (y + 3), (int) x + 40, (int) y + 5, 0xFF3A424E);
        graphics.fill((int) x - 38, (int) y + 5, (int) x - 34, top + BOX_BOTTOM - 12, 0xFF2C333D);
        graphics.fill((int) x + 34, (int) y + 5, (int) x + 38, top + BOX_BOTTOM - 12, 0xFF2C333D);
        graphics.fill((int) x - 48, top + BOX_BOTTOM - 12, (int) x + 48, top + BOX_BOTTOM - 9, 0xFF3A424E);
        disc(graphics, pose, x, y, 0.0F, radius, 64, dark);
        int blades = exhaust ? 11 : part.is("compwheel_cast") ? 12 : 14;
        for (int i = 0; i < blades; i++) {
            float at = turn + Mth.TWO_PI * i / blades;
            float sweep = exhaust ? 0.18F : 0.75F;
            float half = Mth.TWO_PI / blades * (exhaust ? 0.20F : 0.17F);
            int pieces = 5;
            for (int k = 0; k < pieces; k++) {
                float r0 = Mth.lerp(k / (float) pieces, radius * 0.22F, radius * 0.96F);
                float r1 = Mth.lerp((k + 1) / (float) pieces, radius * 0.22F, radius * 0.96F);
                float a0 = at + sweep * k / pieces;
                float a1 = at + sweep * (k + 1) / pieces;
                quad(graphics, pose, x, y, r0, a0 - half, a0 + half, r1, a1 - half, a1 + half, metal);
                quad(graphics, pose, x, y, r0, a0 + half * 0.4F, a0 + half, r1, a1 + half * 0.4F, a1 + half, light);
            }
        }
        disc(graphics, pose, x, y, 0.0F, radius * 0.24F, 24, metal);
        disc(graphics, pose, x, y, 0.0F, radius * 0.12F, 6, light);
        if (was > 0 && was != step) { // how big it is now, round or inside how big it'll be
            disc(graphics, pose, x, y, radius(Sizes.WHEEL.at(was)) - 0.5F, radius(Sizes.WHEEL.at(was)) + 0.5F, 64, 0xFFE0A94E);
        }
        if (!balancing) {
            return;
        }
        for (int go : goes) {
            float at = turn - (float) Math.toRadians(go % Balancer.LIGHT);
            float wide = go >= Balancer.LIGHT ? 0.02F : 0.045F;
            quad(graphics, pose, x, y, radius - 5.0F, at - wide, at + wide, radius + 0.3F, at - wide, at + wide, 0xFFFFF1C8);
        }
        // Straight down.
        graphics.fill((int) x, (int) (y + radius + 3), (int) x + 1, (int) (y + radius + 8), 0xFF57A5F0);
        graphics.fill((int) x - 1, (int) (y + radius + 3), (int) x + 2, (int) (y + radius + 5), 0xFF57A5F0);
        for (int i = 0; i < sparks * 3; i++) {
            double way = sparksAt + (minecraft.player.getRandom().nextDouble() - 0.5) * 0.9;
            double far = radius + minecraft.player.getRandom().nextDouble() * 14.0;
            int sx = (int) (x + Math.cos(way) * far);
            int sy = (int) (y - Math.sin(way) * far);
            graphics.fill(sx, sy, sx + 1, sy + 1, i % 2 == 0 ? 0xFFFFD27A : 0xFFFF9440);
        }
    }

    private void pipe(GuiGraphics graphics) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY() + 4.0F;
        float radius = (float) Sizes.PIPE.at(step) * 14.0F;
        disc(graphics, pose, x, y, radius, radius + 4.0F, 64, 0xFFB9C3CF);
        disc(graphics, pose, x, y, radius + 1.0F, radius + 2.0F, 64, 0xFFE4EAF1);
        disc(graphics, pose, x, y, 0.0F, radius, 64, 0xFF07090C);
        int was = Sizes.step(setting());
        if (was > 0 && was != step) {
            disc(graphics, pose, x, y, (float) Sizes.PIPE.at(was) * 14.0F - 0.5F, (float) Sizes.PIPE.at(was) * 14.0F + 0.5F, 64, 0xFFE0A94E);
        }
        // How far across.
        graphics.fill((int) (x - radius), (int) y, (int) (x + radius), (int) y + 1, 0xFF57A5F0);
        graphics.fill((int) (x - radius), (int) y - 3, (int) (x - radius) + 1, (int) y + 4, 0xFF57A5F0);
        graphics.fill((int) (x + radius) - 1, (int) y - 3, (int) (x + radius), (int) y + 4, 0xFF57A5F0);
    }

    /** From the side, with the wind coming from the left. */
    private void core(GuiGraphics graphics) {
        float x = middleX();
        int high = top + BOX_TOP + 20;
        int low = top + BOX_BOTTOM - 18;
        int half = (int) Math.round(Sizes.CORE.at(step) * 9.0);
        int x0 = (int) x - half;
        int x1 = (int) x + half;
        graphics.fill(x0 - 1, high - 4, x1 + 1, low + 4, 0xFF69737F);
        graphics.fill(x0, high - 3, x1, low + 3, 0xFFB9C3CF);
        for (int y = high; y < low; y += 6) {
            graphics.fill(x0, y, x1, y + 4, 0xFF14181E);
            for (int i = x0 + 1; i < x1; i += 3) {
                graphics.fill(i, y, i + 1, y + 4, 0xFF8C97A5);
            }
        }
        long time = minecraft.level.getGameTime();
        for (int i = 0; i < 4; i++) {
            int y = high + 10 + i * 24;
            int at = (int) ((time * 2 + i * 9) % 18);
            for (int k = 0; k < 3; k++) {
                int from = left + 10 + at + k * 18;
                if (from + 8 < x0 - 2) {
                    graphics.fill(from, y, from + 8, y + 1, 0xFF57A5F0);
                }
                int to = x1 + 4 + at + k * 18;
                graphics.fill(to, y, to + 8, y + 1, 0xFFE07B3A);
            }
        }
        graphics.fill(x0, low + 9, x1, low + 10, 0xFF57A5F0);
        graphics.fill(x0, low + 7, x0 + 1, low + 12, 0xFF57A5F0);
        graphics.fill(x1 - 1, low + 7, x1, low + 12, 0xFF57A5F0);
    }

    private static void disc(GuiGraphics graphics, Matrix4f pose, float x, float y, float near, float far, int pieces, int color) {
        for (int i = 0; i < pieces; i++) {
            float from = Mth.TWO_PI * i / pieces;
            float to = Mth.TWO_PI * (i + 1) / pieces;
            quad(graphics, pose, x, y, near, from, to, far, from, to, color);
        }
    }

    private static void quad(GuiGraphics graphics, Matrix4f pose, float x, float y, float near, float near0, float near1, float far, float far0, float far1, int color) {
        VertexConsumer out = graphics.bufferSource().getBuffer(RenderType.gui()); // (a new one each time: whatever else is drawn puts an end to the last)
        out.addVertex(pose, x + near * Mth.cos(near0), y + near * Mth.sin(near0), 0.0F).setColor(color);
        out.addVertex(pose, x + near * Mth.cos(near1), y + near * Mth.sin(near1), 0.0F).setColor(color);
        out.addVertex(pose, x + far * Mth.cos(far1), y + far * Mth.sin(far1), 0.0F).setColor(color);
        out.addVertex(pose, x + far * Mth.cos(far0), y + far * Mth.sin(far0), 0.0F).setColor(color);
    }
}
