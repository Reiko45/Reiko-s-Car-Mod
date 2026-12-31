package com.reiko.cars.client.blower;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.blower.BlowerBenching;
import com.reiko.cars.blower.BlowerText;
import com.reiko.cars.blower.Pulleys;
import com.reiko.cars.blower.RotorCut;
import com.reiko.cars.blower.RotorFit;
import com.reiko.cars.custom.BlowerShapes;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.network.BlowerBenchPayload;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A Blower Bench's screen: what a pair of rotors is going to be cut like, or how big a pulley's going to be, and what that'll do. A pair that's been cut lies there in
 * its bearings with a gauge between the two, to be turned over by hand; and wherever they're too close, that's where to put the grinder.
 */
public final class BlowerBenchScreen extends Screen {
    private static final int WIDTH = 296;
    private static final int HEIGHT = 224;
    /** The dark part, with the drawing in it. */
    private static final int BOX = 140;
    private static final int BOX_TOP = 20;
    private static final int BOX_BOTTOM = 148;
    private static final int INK = 0xFFE6EBF1;
    private static final int GREY = 0xFFB6C0CC;
    private static final int GOOD = 0xFF60D67E;
    private static final int FAIR = 0xFFFAD04E;
    private static final int BAD = 0xFFFF7A3C;
    /** How much room the gauge can tell, in thousandths. */
    private static final double DIAL = 16.0;

    private final BlockPos pos;
    /** How rotors are going to be cut; or for a pulley, how big it's going to be, in steps. */
    private RotorCut cut;
    private int step;
    private int left;
    private int top;
    @Nullable
    private Button make;
    @Nullable
    private Button lobes;
    @Nullable
    private Button round;
    @Nullable
    private Button done;

    // ---- a pair that's been cut, in its bearings ----

    /** What they were when they went in there; and every go with the grinder since. */
    private int laid = -1;
    private final List<Integer> goes = new ArrayList<>();
    private double[] room = {};
    /** How far round they've been turned, and how far they're going to be. */
    private double turned;
    private double turnedBefore;
    private double turning;
    private int sparks;

    private BlowerBenchScreen(BlockPos pos, RotorCut cut, int step) {
        super(Component.translatable("block.reikocars.blower_bench"));
        this.pos = pos;
        this.cut = cut;
        this.step = step;
    }

    public static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!BlowerBenching.takes(part)) {
            return;
        }
        int setting = BlowerBenching.setting(held);
        Pulleys pulley = Pulleys.of(part);
        RotorCut is = pulley == null ? RotorCut.read(setting) : null;
        minecraft.setScreen(new BlowerBenchScreen(pos, is != null ? is : new RotorCut(7.0, RotorCut.Lobes.THREE, 60, 8, RotorCut.Even.GOOD),
                pulley == null ? 0 : setting > 0 ? setting : pulley.nearest(pulley.stock)));
    }

    @Nullable
    private CustomPart part() {
        CustomPart part = CustomPartItem.of(minecraft.player.getMainHandItem());
        return BlowerBenching.takes(part) ? part : null;
    }

    private int setting() {
        return BlowerBenching.setting(minecraft.player.getMainHandItem());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** From the least there is to the most, so many steps apart. */
    private static final class Slider extends AbstractSliderButton {
        private final int steps;
        private final Supplier<Component> says;
        private final DoubleConsumer set;

        Slider(int x, int y, int width, int steps, int at, Supplier<Component> says, DoubleConsumer set) {
            super(x, y, width, 20, Component.empty(), steps <= 0 ? 0.0 : Mth.clamp(at / (double) steps, 0.0, 1.0));
            this.steps = Math.max(1, steps);
            this.says = says;
            this.set = set;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(says.get());
        }

        @Override
        protected void applyValue() {
            long to = Math.round(value * steps);
            value = to / (double) steps;
            set.accept(to);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
            value = Mth.clamp(value + Math.signum(byY) / steps, 0.0, 1.0);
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

    private static Component says(String id, Object... args) {
        return Component.translatable("gui.reikocars.blower_bench." + id, args);
    }

    @Override
    protected void init() {
        CustomPart part = part();
        if (part == null) {
            onClose();
            return;
        }
        lay();
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        Pulleys pulley = Pulleys.of(part);
        int wide = WIDTH - 16;
        if (pulley != null) {
            addRenderableWidget(new Slider(left + 8, top + HEIGHT - 50, wide, pulley.count - 1, step - 1, () -> says("size", BlowerText.inches(pulley.at(step))), to -> step = 1 + (int) to));
        } else {
            addRenderableWidget(new Slider(left + 8, top + HEIGHT - 72, wide, (int) Math.round((RotorCut.LONGEST - RotorCut.SHORTEST) / RotorCut.STEP),
                    (int) Math.round((cut.inches() - RotorCut.SHORTEST) / RotorCut.STEP), () -> says("length", BlowerText.inches(cut.inches())),
                    to -> cut = new RotorCut(RotorCut.SHORTEST + to * RotorCut.STEP, cut.lobes(), cut.twist(), cut.gap(), cut.even())));
            int half = (wide - 4) / 2;
            lobes = addRenderableWidget(Button.builder(cut.lobes().displayName(), button -> {
                RotorCut.Lobes[] all = RotorCut.Lobes.values();
                RotorCut.Lobes next = all[(cut.lobes().ordinal() + (hasShiftDown() ? all.length - 1 : 1)) % all.length];
                cut = new RotorCut(cut.inches(), next, next.screw == cut.lobes().screw ? cut.twist() : next.screw ? 200 : 60, cut.gap(), cut.even());
                rebuildWidgets(); // (there's more twist to be had with some than with others)
            }).bounds(left + 8, top + HEIGHT - 50, half, 20).build());
            int least = cut.lobes().least();
            addRenderableWidget(new Slider(left + 12 + half, top + HEIGHT - 50, half, (cut.lobes().most() - least) / RotorCut.TURN, (cut.twist() - least) / RotorCut.TURN,
                    () -> says("twist", cut.twist()), to -> cut = new RotorCut(cut.inches(), cut.lobes(), least + (int) to * RotorCut.TURN, cut.gap(), cut.even())));
        }
        make = addRenderableWidget(Button.builder(says(pulley != null ? "make.pulley" : "make.rotors"), button -> {
            PacketDistributor.sendToServer(new BlowerBenchPayload(pos, wanted(), List.of()));
            if (pulley != null) {
                onClose();
            }
        }).bounds(left + WIDTH - 88, top + HEIGHT - 26, 80, 20).build());
        if (pulley == null) {
            int x = left + 8 + BOX + 8;
            int each = (WIDTH - BOX - 28) / 2;
            round = addRenderableWidget(Button.builder(says("round"), button -> grind(RotorFit.ROUND, hasShiftDown())).bounds(x, top + BOX_BOTTOM - 20, each, 20).build());
            done = addRenderableWidget(Button.builder(says("done"), button -> {
                PacketDistributor.sendToServer(new BlowerBenchPayload(pos, 0, List.copyOf(goes)));
                onClose();
            }).bounds(x + each + 4, top + BOX_BOTTOM - 20, each, 20).build());
        }
    }

    /** What to ask the bench for. */
    private int wanted() {
        return Pulleys.of(part()) != null ? step : cut.setting();
    }

    /** The pair in hand, if that's what the sliders say: there's only fitting them left to do. */
    @Nullable
    private RotorCut lying() {
        CustomPart part = part();
        RotorCut is = part == null || Pulleys.of(part) != null ? null : RotorCut.read(setting());
        return is != null && is.isLike(cut) && setting() == laid ? is : null; // (it takes a tick to lay them in there)
    }

    /** Puts the pair in hand in the bearings, if it isn't there yet. */
    private void lay() {
        RotorCut is = Pulleys.of(part()) != null ? null : RotorCut.read(setting());
        int now = is == null ? 0 : setting();
        if (now != laid) { // fresh off the cutter, or fresh in the hand
            laid = now;
            goes.clear();
            room = is == null ? new double[0] : RotorFit.room(BlowerBenching.seed(minecraft.player, part(), is), is);
        }
    }

    @Override
    public void tick() {
        if (minecraft.player == null || part() == null || !minecraft.player.canInteractWithBlock(pos, 4.0)) {
            onClose();
            return;
        }
        lay();
        sparks = Math.max(0, sparks - 1);
        turnedBefore = turned;
        if (lying() == null) {
            turned += 0.004; // (nobody's touching them: it's only to look at)
            turning = turned;
        } else {
            turned += Mth.clamp((turning - turned) * 0.45, -0.05, 0.05);
        }
    }

    private float middleX() {
        return left + 8 + BOX / 2.0F;
    }

    private float middleY() {
        return top + (BOX_TOP + BOX_BOTTOM) / 2.0F - 12.0F;
    }

    private boolean isInBox(double x, double y) {
        return x >= left + 8 && x < left + 8 + BOX && y >= top + BOX_TOP && y < top + BOX_BOTTOM;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (lying() == null || button > 1 || !isInBox(mouseX, mouseY)) {
            return false;
        }
        grind(RotorFit.nearest(room, turned), button == 1);
        return true;
    }

    /** A go with the grinder at place {@code at}, or all round. */
    public void grind(int at, boolean light) {
        if (lying() == null || goes.size() >= RotorFit.MOST) {
            return;
        }
        int go = at + (light ? RotorFit.LIGHT : 0);
        goes.add(go);
        RotorFit.grind(room, go);
        sparks = 5;
        hear(ModSounds.TURBO_BENCH_GRIND.get(), light ? 1.3F : 1.0F, light ? 0.25F : 0.45F);
    }

    private void hear(SoundEvent sound, float pitch, float volume) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    /** The room there is at each place, for a showcase that knows what it's doing. */
    public double[] room() {
        return room.clone();
    }

    /** Turns them to place {@code at}. */
    public void turnTo(int at) {
        turning = Math.floor(turning) + at / (double) Math.max(1, room.length);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
        if (super.mouseScrolled(mouseX, mouseY, byX, byY)) {
            return true;
        }
        if (lying() != null) { // a third of the way from one place to the next
            turning += Math.signum(byY) / room.length / 3.0;
            hear(ModSounds.BLOWER_BENCH_TURN.get(), 0.9F + minecraft.player.getRandom().nextFloat() * 0.2F, 0.3F);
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
        Pulleys pulley = Pulleys.of(part);
        Component no = BlowerBenching.mayNot(minecraft.player, wanted());
        make.active = no == null;
        RotorCut lies = lying();
        if (round != null && done != null) {
            round.visible = done.visible = lies != null;
            round.active = goes.size() < RotorFit.MOST;
            done.active = !goes.isEmpty();
        }
        graphics.drawString(font, part.displayName(), left + 10, top + 7, INK, false);
        graphics.enableScissor(left + 8, top + BOX_TOP, left + 8 + BOX, top + BOX_BOTTOM);
        if (pulley != null) {
            pulleys(graphics, pulley, partialTick);
        } else {
            rotors(graphics, part, lies != null, partialTick);
        }
        graphics.disableScissor();
        // What it comes to.
        int x = left + 8 + BOX + 8;
        int wide = WIDTH - BOX - 24;
        graphics.pose().pushPose();
        graphics.pose().translate(x, top + 20, 0);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);
        graphics.drawString(font, BlowerText.inches(pulley != null ? pulley.at(step) : cut.inches()), 0, 0, 0xFFFFFFFF, false);
        graphics.pose().popPose();
        int y = top + 41;
        int end = top + (lies != null ? BOX_BOTTOM - 62 : BOX_BOTTOM);
        for (Component line : pulley != null ? BlowerText.bench(part, pulley.at(step)) : BlowerText.bench(cut, part)) {
            List<FormattedCharSequence> split = font.split(line, wide);
            if (y + split.size() * 10 > end + 1) {
                break; // (there's something else to look at now)
            }
            for (FormattedCharSequence each : split) {
                graphics.drawString(font, each, x, y, GREY, false);
                y += 10;
            }
            y += 2;
        }
        if (lies != null) {
            fits(graphics, x, top + BOX_BOTTOM - 57, wide);
        }
        // What it takes.
        int at = top + HEIGHT - 24;
        graphics.renderItem(new ItemStack(Items.IRON_INGOT), left + 8, at);
        Component says = lies != null ? says(goes.size() >= RotorFit.MOST ? "thin" : "how") : no != null ? no : says(pulley != null ? "cost.pulley" : "cost.rotors");
        List<FormattedCharSequence> lines = font.split(says, WIDTH - 124);
        int line = at + (lines.size() > 1 ? -1 : 4);
        for (FormattedCharSequence each : lines.subList(0, Math.min(2, lines.size()))) {
            graphics.drawString(font, each, left + 28, line, no != null && lies == null ? 0xFFFFC247 : GREY, false);
            line += 10;
        }
    }

    /** How much room there is all in all, how even that is, and what that's good for. */
    private void fits(GuiGraphics graphics, int x, int y, int wide) {
        double off = RotorFit.off(room);
        int gap = RotorFit.gap(room);
        RotorCut.Even even = RotorFit.judge(off);
        int color = even == RotorCut.Even.DEAD ? GOOD : even == RotorCut.Even.GOOD ? FAIR : BAD;
        graphics.drawString(font, says("gap", gap), x, y, INK, false);
        graphics.drawString(font, says("off", String.format(Locale.ROOT, "%.1f", off)), x, y + 10, color, false);
        List<FormattedCharSequence> lines = font.split(BlowerText.room(gap), wide);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            graphics.drawString(font, lines.get(i), x, y + 20 + i * 8, gap <= 3 ? BAD : gap <= 9 ? GREY : FAIR, false);
        }
    }

    // ---- the drawings ----

    private void rotors(GuiGraphics graphics, CustomPart part, boolean lying, float partialTick) {
        Matrix4f pose = graphics.pose().last().pose();
        double now = Mth.lerp(partialTick, turnedBefore, turned);
        RotorCut.Lobes sort = cut.lobes();
        int metal = part.is("blowerrotors_magnesium") ? 0xFF9C9684 : part.is("blowerrotors_coated") ? 0xFF4F7FA8 : part.is("blowerrotors_billet") ? 0xFFC3CCD8 : 0xFF98A1AC;
        int dark = shade(metal, 0.62F);
        float radius = 32.0F;
        float apart = 0.74F * radius;
        float y = middleY() - 4.0F;
        // The case they're in, and then the two of them, from the end.
        disc(graphics, pose, middleX() - apart, y, 0.0F, radius + 4.0F, 40, 0xFF2C333D);
        disc(graphics, pose, middleX() + apart, y, 0.0F, radius + 4.0F, 40, 0xFF2C333D);
        disc(graphics, pose, middleX() - apart, y, 0.0F, radius + 1.0F, 40, 0xFF090B0E);
        disc(graphics, pose, middleX() + apart, y, 0.0F, radius + 1.0F, 40, 0xFF090B0E);
        int second = sort.screw ? sort.count + 2 : sort.count;
        double turn = now * 2.0 * Math.PI;
        rotor(graphics, pose, middleX() - apart, y, radius, sort, false, sort.count, turn, metal, dark);
        rotor(graphics, pose, middleX() + apart, y, radius, sort, true, second, Math.PI + Math.PI / second - turn * sort.count / second, shade(metal, 0.9F), shade(dark, 0.9F));
        for (int i = 0; i < sparks * 4; i++) {
            double way = (minecraft.player.getRandom().nextDouble() - 0.5) * Math.PI;
            double far = 2.0 + minecraft.player.getRandom().nextDouble() * 16.0;
            int sx = (int) (middleX() + Math.sin(way) * far * 0.5);
            int sy = (int) (y - Math.cos(way) * far);
            graphics.fill(sx, sy, sx + 1, sy + 1, i % 2 == 0 ? 0xFFFFD27A : 0xFFFF9440);
        }
        if (lying) {
            gauge(graphics, pose, RotorFit.reads(room, now), now);
        } else {
            side(graphics, metal, dark);
        }
    }

    /** One of a pair, from the end. */
    private static void rotor(GuiGraphics graphics, Matrix4f pose, float x, float y, float radius, RotorCut.Lobes sort, boolean second, int count, double turn, int metal, int dark) {
        int each = 12;
        int sides = each * count;
        for (int i = 0; i < sides; i++) {
            double a = i / (double) each;
            double b = (i + 1) / (double) each;
            float ra = BlowerShapes.edge(sort, second, a) * radius;
            float rb = BlowerShapes.edge(sort, second, b) * radius;
            // (The screen's y goes down.)
            float from = -(float) (2.0 * Math.PI * a / count + turn);
            float to = -(float) (2.0 * Math.PI * b / count + turn);
            VertexConsumer out = graphics.bufferSource().getBuffer(RenderType.gui());
            corner(out, pose, x, y, 0.0F, from, dark);
            corner(out, pose, x, y, ra, from, metal);
            corner(out, pose, x, y, rb, to, metal);
            corner(out, pose, x, y, 0.0F, to, dark);
        }
        disc(graphics, pose, x, y, 0.0F, radius * 0.26F, 20, 0xFF2C333D);
        disc(graphics, pose, x, y, 0.0F, radius * 0.18F, 20, 0xFFE4EAF1);
    }

    /** The two of them from above, as long as they'll be, with their lobes winding round them. */
    private void side(GuiGraphics graphics, int metal, int dark) {
        int half = (int) Math.round(cut.inches() * 3.9);
        int x = (int) middleX();
        int y = top + BOX_BOTTOM - 34;
        for (int k = 0; k < 2; k++) {
            int from = y + k * 11;
            graphics.fill(x - half - 4, from + 3, x + half + 4, from + 6, 0xFF69737F);
            int count = k == 1 && cut.lobes().screw ? cut.lobes().count + 2 : cut.lobes().count;
            double winds = Math.toRadians(cut.twist()) * (k == 1 ? -(double) cut.lobes().count / count : 1.0);
            for (int i = -half; i < half; i++) {
                double turn = winds * (i + half) / (2.0 * half);
                for (int row = 0; row < 10; row++) {
                    double lobe = Math.cos((Math.asin((row - 4.5) / 5.0) + turn) * count);
                    graphics.fill(x + i, from + row, x + i + 1, from + row + 1, lobe > 0.35 ? metal : lobe > -0.45 ? shade(metal, 0.8F) : dark);
                }
            }
        }
        graphics.fill(x - half, y + 26, x + half, y + 27, 0xFF57A5F0);
        graphics.fill(x - half, y + 24, x - half + 1, y + 29, 0xFF57A5F0);
        graphics.fill(x + half - 1, y + 24, x + half, y + 29, 0xFF57A5F0);
    }

    /** What the gauge between them says, and which place they're turned to. */
    private void gauge(GuiGraphics graphics, Matrix4f pose, double reads, double now) {
        float x = middleX();
        float y = top + BOX_BOTTOM - 6.0F;
        float radius = 26.0F;
        float start = Mth.PI * 1.08F;
        float length = Mth.PI * 0.84F;
        for (int i = 0; i < 32; i++) {
            float from = start + length * i / 32.0F;
            float to = start + length * (i + 1) / 32.0F;
            double thousandths = (i + 0.5) * DIAL / 32.0;
            quad(graphics, pose, x, y, radius - 3.0F, from, to, radius, from, to, thousandths < 3.5 ? BAD : thousandths < 9.5 ? GOOD : FAIR);
        }
        float at = start + length * (float) Math.clamp(reads / DIAL, 0.0, 1.0);
        quad(graphics, pose, x, y, 0.0F, at - 0.8F, at + 0.8F, radius - 5.0F, at - 0.02F, at + 0.02F, INK);
        disc(graphics, pose, x, y, 0.0F, 3.0F, 12, INK);
        String says = String.format(Locale.ROOT, "%.1f", reads);
        graphics.drawString(font, says, (int) x + 30, (int) y - 8, INK, false);
        // One mark for each place, and the one they're at.
        int nearest = RotorFit.nearest(room, now);
        for (int i = 0; i < room.length; i++) {
            int mark = left + 14 + i * 5;
            graphics.fill(mark, (int) y - 5, mark + 3, (int) y, i == nearest ? 0xFF57A5F0 : 0xFF3A424E);
        }
    }

    /** The pulley with a belt on it, round another like it comes, and how big it was. */
    private void pulleys(GuiGraphics graphics, Pulleys pulley, float partialTick) {
        Matrix4f pose = graphics.pose().last().pose();
        double now = Mth.lerp(partialTick, turnedBefore, turned) * 4.0;
        float inch = 4.6F;
        boolean crank = pulley == Pulleys.CRANK;
        float ra = (float) (crank ? pulley.at(step) : Pulleys.CRANK.stock) * inch;
        float rb = (float) (crank ? Pulleys.BLOWER.stock : pulley.at(step)) * inch;
        float x = middleX();
        float ya = top + BOX_BOTTOM - 46.0F;
        float yb = top + BOX_TOP + 34.0F;
        // The belt, down one side and up the other.
        float lean = (float) Math.asin(Math.clamp((ra - rb) / (ya - yb), -0.95F, 0.95F));
        for (int side = -1; side <= 1; side += 2) {
            float ax = x + side * ra * Mth.cos(lean);
            float ay = ya - ra * Mth.sin(lean);
            float bx = x + side * rb * Mth.cos(lean);
            float by = yb - rb * Mth.sin(lean);
            VertexConsumer out = graphics.bufferSource().getBuffer(RenderType.gui());
            float o = side * 3.0F;
            float[][] at = side < 0 ? new float[][] {{ax + o, ay}, {ax, ay}, {bx, by}, {bx + o, by}} : new float[][] {{bx + o, by}, {bx, by}, {ax, ay}, {ax + o, ay}};
            for (float[] p : at) {
                out.addVertex(pose, p[0], p[1], 0.0F).setColor(0xFF07090C);
            }
        }
        disc(graphics, pose, x, ya, 0.0F, ra + 3.0F, 48, 0xFF07090C);
        disc(graphics, pose, x, yb, 0.0F, rb + 3.0F, 48, 0xFF07090C);
        pulley(graphics, pose, x, ya, ra, now, crank);
        pulley(graphics, pose, x, yb, rb, now * ra / rb, !crank);
        int was = setting();
        if (was != step) { // how big it is now, round or inside how big it'll be
            float r = (float) pulley.at(was) * inch;
            disc(graphics, pose, x, crank ? ya : yb, r - 0.5F, r + 0.5F, 48, 0xFFE0A94E);
        }
    }

    private static void pulley(GuiGraphics graphics, Matrix4f pose, float x, float y, float radius, double turned, boolean lit) {
        int metal = lit ? 0xFFB9C3CF : 0xFF59626D;
        disc(graphics, pose, x, y, 0.0F, radius, 48, metal);
        disc(graphics, pose, x, y, radius * 0.86F, radius * 0.93F, 48, lit ? 0xFFE4EAF1 : 0xFF6E7884);
        for (int i = 0; i < 5; i++) {
            float at = (float) (turned * 2.0 * Math.PI) + Mth.TWO_PI * i / 5.0F;
            disc(graphics, pose, x + Mth.cos(at) * radius * 0.56F, y + Mth.sin(at) * radius * 0.56F, 0.0F, radius * 0.17F, 14, 0xFF14181E);
        }
        disc(graphics, pose, x, y, 0.0F, Math.min(3.0F, radius * 0.24F), 6, 0xFF2C333D);
    }

    private static int shade(int color, float by) {
        return 0xFF000000 | Math.round((color >> 16 & 255) * by) << 16 | Math.round((color >> 8 & 255) * by) << 8 | Math.round((color & 255) * by);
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
        corner(out, pose, x, y, near, near0, color);
        corner(out, pose, x, y, near, near1, color);
        corner(out, pose, x, y, far, far1, color);
        corner(out, pose, x, y, far, far0, color);
    }

    private static void corner(VertexConsumer out, Matrix4f pose, float x, float y, float r, float angle, int color) {
        out.addVertex(pose, x + r * Mth.cos(angle), y + r * Mth.sin(angle), 0.0F).setColor(color);
    }
}
