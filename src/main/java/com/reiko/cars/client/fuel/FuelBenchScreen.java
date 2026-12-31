package com.reiko.cars.client.fuel;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.fuel.FuelBenching;
import com.reiko.cars.fuel.FuelSizes;
import com.reiko.cars.fuel.FuelText;
import com.reiko.cars.fuel.Matcher;
import com.reiko.cars.fuel.TankShape;
import com.reiko.cars.fuel.Welder;
import com.reiko.cars.network.FuelBenchPayload;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A Fuel Bench's screen: how big what's held is going to be, and what that'll do. Injectors that have been made to a size hang there over a row of glass tubes, to be
 * matched; a tank that's just been welded lies under water, with bubbles coming out wherever a weld's been missed.
 */
public final class FuelBenchScreen extends Screen {
    private static final int WIDTH = 304;
    /** The dark part, with the drawing in it. */
    private static final int BOX = 146;
    private static final int BOX_TOP = 20;
    private static final int BOX_BOTTOM = 162;
    public static final int INK = 0xFFE6EBF1;
    public static final int SAYS = 0xFFB6C0CC;
    private static final int BLUE = 0xFF57A5F0;
    private static final int WAS = 0xFFE0A94E;
    private static final int FUEL = 0xFFE8A33C;
    /** How far apart the tubes are, how high fuel stands in one that's just right, and how much higher for every hundredth more; in pixels. */
    private static final int TUBE = 22;
    private static final float RIGHT = 52.0F;
    private static final float HUNDREDTH = 2.4F;
    /** How long they're run for, in ticks. */
    private static final int RUNS = 36;

    private final BlockPos pos;
    private final int high;
    private int setting;
    private int left;
    private int top;
    @Nullable
    private Button make;
    @Nullable
    private Button done;
    @Nullable
    private Button run;
    /** What's nearest, to say what it makes and how much room there is in it. */
    @Nullable
    private CustomCar near;

    // ---- what's being done to it ----

    /** What it was made to when it went on there; and every turn or dab since. */
    private int on = -1;
    private final List<Integer> goes = new ArrayList<>();
    /** What came up in the tubes when they were last run, how many of the turns were before that, and how long there is to go. */
    private double[] shown = new double[Matcher.TUBES];
    private int ran;
    private int running;
    private boolean everRun;
    private List<Welder.Hole> holes = List.of();
    private final List<float[]> bubbles = new ArrayList<>();
    private int sparks;
    private double[] sparksAt = {0.0, 0.0};
    private int ticks;

    private FuelBenchScreen(BlockPos pos, CustomPart part, int setting) {
        super(Component.translatable("block.reikocars.fuel_bench"));
        this.pos = pos;
        this.setting = setting;
        this.high = part.isOwnTank() ? 240 : 218;
    }

    public static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (FuelBenching.takes(part)) {
            int is = FuelBenching.setting(held);
            FuelSizes sizes = FuelSizes.of(part);
            minecraft.setScreen(new FuelBenchScreen(pos, part, part.isOwnTank() ? TankShape.of(part, is).welded(TankShape.Weld.FACTORY).setting()
                    : (is & 31) > 0 && sizes == FuelSizes.INJECTOR ? is & 31 : sizes != FuelSizes.INJECTOR && is > 0 ? is : sizes.nearest(sizes.factory())));
        }
    }

    @Nullable
    private CustomPart part() {
        CustomPart part = CustomPartItem.of(minecraft.player.getMainHandItem());
        return FuelBenching.takes(part) ? part : null;
    }

    private int now() {
        return FuelBenching.setting(minecraft.player.getMainHandItem());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** From the first there is to the last, one step at a time. */
    public static final class Slider extends AbstractSliderButton {
        private final int count;
        private final IntSupplier at;
        private final IntConsumer to;
        private final IntFunction<Component> says;

        /** Of {@code count}, from 0; which one it's {@code at}, and what to do when it goes {@code to} another. */
        public Slider(int x, int y, int width, int count, IntSupplier at, IntConsumer to, IntFunction<Component> says) {
            super(x, y, width, 20, Component.empty(), Mth.clamp(at.getAsInt() / (double) (count - 1), 0.0, 1.0));
            this.count = count;
            this.at = at;
            this.to = to;
            this.says = says;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(says.apply(at.getAsInt()));
        }

        @Override
        protected void applyValue() {
            int step = (int) Math.round(value * (count - 1));
            value = step / (double) (count - 1);
            to.accept(step);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
            value = Mth.clamp(value + Math.signum(byY) / (count - 1), 0.0, 1.0);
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
        top = (height - high) / 2;
        near = minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(12.0), car -> !car.isElectric() && car.stats().engine.horsepower > 1.0).stream()
                .min(Comparator.comparingDouble(car -> car.distanceToSqr(minecraft.player))).orElse(null);
        if (part.isOwnTank()) {
            for (int side = 0; side < 4; side++) {
                int which = side;
                addRenderableWidget(new Slider(left + 8 + side % 2 * ((WIDTH - 12) / 2), top + BOX_BOTTOM + 5 + side / 2 * 22, (WIDTH - 20) / 2, side == 3 ? TankShape.BAFFLES + 1 : TankShape.SIZES,
                        () -> size(which), to -> setting = shape().with(which, to).setting(),
                        at -> which == 3 ? Component.translatable("gui.reikocars.fuel_bench.baffles", at) : Component.translatable("gui.reikocars.fuel_bench.side." + which, shape().cm(part, which))));
            }
        } else {
            FuelSizes sizes = FuelSizes.of(part);
            addRenderableWidget(new Slider(left + 8, top + BOX_BOTTOM + 5, WIDTH - 16, sizes.count(), () -> setting - 1, to -> setting = to + 1,
                    at -> Component.translatable("gui.reikocars.fuel_bench.size." + sizes.id(), sizes.text(sizes.at(at + 1)))));
        }
        make = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.fuel_bench.make." + (part.isOwnTank() ? "tank" : FuelSizes.of(part).id())), button -> {
            PacketDistributor.sendToServer(new FuelBenchPayload(pos, setting, List.of()));
            if (part() == null || !part().isOwnTank() && part().kind() != PartKind.INJECTORS) {
                onClose();
            }
        }).bounds(left + WIDTH - 88, top + high - 26, 80, 20).build());
        int x = left + 8 + BOX + 8;
        int wide = WIDTH - BOX - 24;
        boolean injectors = part.kind() == PartKind.INJECTORS;
        run = !injectors ? null : addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.fuel_bench.run"), button -> run()).bounds(x, top + BOX_BOTTOM - 42, wide, 20).build());
        done = !injectors && !part.isOwnTank() ? null : addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.fuel_bench.finish"), button -> {
            PacketDistributor.sendToServer(new FuelBenchPayload(pos, 0, List.copyOf(goes)));
            onClose();
        }).bounds(x, top + BOX_BOTTOM - 20, wide, 20).build());
    }

    private TankShape shape() {
        return TankShape.of(part(), setting);
    }

    private int size(int side) {
        TankShape shape = shape();
        return side == 0 ? shape.wide() : side == 1 ? shape.far() : side == 2 ? shape.deep() : shape.baffles();
    }

    /** Whether it's a set of injectors that's been made to the size it says; or a tank, that isn't tight yet. */
    private boolean isMatching() {
        CustomPart part = part();
        return part != null && part.kind() == PartKind.INJECTORS && FuelBenching.is(minecraft.player.getMainHandItem(), setting);
    }

    private boolean isWelding() {
        CustomPart part = part();
        return part != null && part.isOwnTank() && FuelBenching.is(minecraft.player.getMainHandItem(), setting) && TankShape.of(part, now()).welded() == TankShape.Weld.LEAKS;
    }

    private long seed() {
        return FuelBenching.seed(minecraft.player, part(), now());
    }

    /** Runs them all for a while, into the tubes. */
    public void run() {
        if (isMatching() && running == 0) {
            shown = Matcher.after(seed(), goes);
            ran = goes.size();
            running = RUNS;
            everRun = true;
            play(ModSounds.FUEL_BENCH_SPRAY.get(), 1.0F, 0.6F);
        }
    }

    /** A turn on the adjuster over {@code tube}. */
    public void turn(int tube, boolean up) {
        if (isMatching() && running == 0 && goes.size() < Matcher.MOST) {
            goes.add(Matcher.turn(tube, up));
            play(ModSounds.FUEL_BENCH_SCREW.get(), up ? 1.15F : 0.95F, 0.35F);
        }
    }

    /** A dab of the torch, so far across the tank's face and down it. */
    public void dab(double across, double down) {
        if (isWelding() && goes.size() < Welder.MOST) {
            goes.add(Welder.dab(across, down));
            sparks = 8;
            sparksAt = new double[] {across, down};
            play(ModSounds.FUEL_BENCH_DAB.get(), 1.0F, 0.5F);
        }
    }

    /** The holes there still are, for a showcase that knows where to look. */
    public List<Welder.Hole> holes() {
        return isWelding() ? Welder.after(holes, goes, FuelBenching.tall(part(), now())) : List.of();
    }

    /** What's in the tubes, for the same. */
    public double[] tubes() {
        return shown;
    }

    private void play(SoundEvent sound, float pitch, float volume) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    @Override
    public void tick() {
        CustomPart part = minecraft.player == null ? null : part();
        if (part == null || !minecraft.player.canInteractWithBlock(pos, 4.0)) {
            onClose();
            return;
        }
        ticks++;
        sparks = Math.max(0, sparks - 1);
        running = Math.max(0, running - 1);
        int is = isMatching() || isWelding() ? now() : 0;
        if (is != on) { // fresh off the bench, or fresh in the hand
            on = is;
            goes.clear();
            bubbles.clear();
            everRun = false;
            ran = running = 0;
            holes = isWelding() ? FuelBenching.holes(minecraft.player, part, is) : List.of();
        }
        if (isWelding()) {
            bubble(part);
        }
    }

    // ---- under water ----

    /** Where the tank's face is in the trough: its left, its top, how wide and how tall, in pixels. */
    private float[] face(CustomPart tank) {
        double tall = FuelBenching.tall(tank, setting);
        float wide = (float) Math.min(116.0, 74.0 / tall);
        float deep = (float) (wide * tall);
        return new float[] {left + 8 + (BOX - wide) / 2.0F, top + BOX_BOTTOM - 14 - deep, wide, deep};
    }

    private void bubble(CustomPart tank) {
        float[] face = face(tank);
        for (Welder.Hole hole : holes()) {
            // It comes in puffs, and no two of them keep the same time.
            if (ticks % (hole.beat() * 2) < hole.beat() + 6 && ticks % 3 == 0) {
                bubbles.add(new float[] {(float) (face[0] + hole.across() * face[2]), (float) (face[1] + hole.down() * face[3]), minecraft.player.getRandom().nextInt(100), 1.0F});
            }
        }
        float surface = top + BOX_TOP + 24;
        for (float[] each : bubbles) {
            each[1] -= 1.1F + 0.5F * each[3];
            each[0] += 0.7F * Mth.sin((ticks + each[2]) * 0.45F);
            each[3] = Math.min(2.4F, each[3] + 0.035F);
        }
        bubbles.removeIf(each -> each[1] < surface);
    }

    // ---- with a mouse ----

    private int tubeX(int tube) {
        return left + 8 + BOX / 2 - TUBE * Matcher.TUBES / 2 + tube * TUBE;
    }

    /** Where the + and the - under the tubes are. */
    private int turnsY() {
        return top + BOX_BOTTOM - 14;
    }

    private int tubeAt(double mouseX, double mouseY) {
        int tube = (int) Math.floor((mouseX - tubeX(0)) / TUBE);
        return tube >= 0 && tube < Matcher.TUBES && mouseY >= top + BOX_TOP && mouseY < top + BOX_BOTTOM ? tube : -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (isMatching()) {
            int tube = tubeAt(mouseX, mouseY);
            if (tube < 0 || mouseY < turnsY() - 1) {
                return false;
            }
            turn(tube, mouseX >= tubeX(tube) + TUBE / 2.0);
            return true;
        }
        if (isWelding()) {
            float[] face = face(part());
            double across = (mouseX - face[0]) / face[2];
            double down = (mouseY - face[1]) / face[3];
            if (across < -0.05 || across > 1.05 || down < -0.12 || down > 1.12) {
                return false;
            }
            dab(across, down);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
        if (super.mouseScrolled(mouseX, mouseY, byX, byY)) {
            return true;
        }
        int tube = isMatching() ? tubeAt(mouseX, mouseY) : -1;
        if (tube >= 0) {
            turn(tube, byY > 0.0);
            return true;
        }
        return false;
    }

    // ---- drawn ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + high + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + high, 0xFF2B3038);
        graphics.fill(left + 8, top + BOX_TOP, left + 8 + BOX, top + BOX_BOTTOM, 0xFF14181E);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        CustomPart part = part();
        if (part == null || make == null) {
            return;
        }
        FuelSizes sizes = FuelSizes.of(part);
        Component no = FuelBenching.mayNot(minecraft.player, setting);
        make.active = no == null;
        boolean matching = isMatching();
        boolean welding = isWelding();
        if (run != null) {
            run.visible = matching;
            run.active = running == 0;
        }
        if (done != null) {
            done.visible = matching || welding;
            done.active = !goes.isEmpty() && running == 0;
        }
        graphics.drawString(font, part.displayName(), left + 10, top + 7, INK, false);
        graphics.enableScissor(left + 8, top + BOX_TOP, left + 8 + BOX, top + BOX_BOTTOM);
        if (matching) {
            tubes(graphics, partialTick, mouseX, mouseY);
        } else if (welding) {
            trough(graphics, part, partialTick);
        } else if (sizes == null) {
            tank(graphics, part);
        } else {
            switch (sizes) {
                case BORE -> throat(graphics, part);
                case PLATE -> throttle(graphics, part, partialTick);
                case ROTOR -> rotor(graphics, part, partialTick);
                case LINE -> line(graphics, part);
                case PRESSURE -> gauge(graphics);
                case INJECTOR -> injector(graphics, part);
            }
        }
        graphics.disableScissor();
        // What it comes to.
        int x = left + 8 + BOX + 8;
        int wide = WIDTH - BOX - 24;
        int y = top + 20;
        if (sizes != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0);
            graphics.pose().scale(2.0F, 2.0F, 1.0F);
            graphics.drawString(font, sizes.text(sizes.at(setting)), 0, 0, 0xFFFFFFFF, false);
            graphics.pose().popPose();
            y += 20;
        } else {
            graphics.drawString(font, shape().text(part), x, y, 0xFFFFFFFF, false);
            y += 13;
        }
        List<Component> lines = new ArrayList<>(sizes == null ? FuelText.bench(part, shape()) : FuelText.bench(part, sizes.at(setting)));
        if (near != null && !matching && !welding) {
            if (sizes == null) {
                double[] room = TankShape.room(near.frame(), part);
                if (room[0] > 0.0) {
                    lines.add(Component.translatable("gui.reikocars.fuel_bench.room", near.getDisplayName(), (int) room[0], (int) room[1], (int) room[2]));
                }
            } else {
                lines.add(Component.translatable("gui.reikocars.fuel_bench.near", near.getDisplayName(), Math.round(near.stats().engine.horsepower)));
            }
        }
        int until = top + BOX_BOTTOM - (matching ? 68 : welding ? 24 : 6);
        for (Component line : lines) {
            for (FormattedCharSequence each : font.split(line, wide)) {
                if (y > until) {
                    break; // (there's something else to look at now)
                }
                graphics.drawString(font, each, x, y, SAYS, false);
                y += 10;
            }
            y += 2;
        }
        if (matching) {
            apart(graphics, x, top + BOX_BOTTOM - 64, wide);
        }
        // What it takes.
        int at = top + high - 24;
        Item metal = FuelBenching.metal(part);
        ItemStack cost = metal == null ? new ItemStack(net.minecraft.world.item.Items.TRIPWIRE_HOOK) : new ItemStack(metal, FuelBenching.costs(part, setting));
        boolean busy = matching || welding;
        if (!busy) {
            graphics.renderItem(cost, left + 8, at);
            graphics.renderItemDecorations(font, cost, left + 8, at);
        }
        Component says = matching ? Component.translatable(goes.size() >= Matcher.MOST ? "gui.reikocars.fuel_bench.worn" : "gui.reikocars.fuel_bench.how.match")
                : welding ? Component.translatable(goes.size() >= Welder.MOST ? "gui.reikocars.fuel_bench.no_rod" : "gui.reikocars.fuel_bench.how.weld") : no != null ? no
                : Component.translatable(metal == null ? "gui.reikocars.fuel_bench.free" : "gui.reikocars.fuel_bench.cost", cost.getCount(), metal == null ? "" : metal.getDescription());
        List<FormattedCharSequence> bottom = font.split(says, WIDTH - (busy ? 106 : 124));
        int line = at + (bottom.size() > 1 ? -1 : 4);
        for (FormattedCharSequence each : bottom.subList(0, Math.min(2, bottom.size()))) {
            graphics.drawString(font, each, left + (busy ? 10 : 28), line, no != null && !matching && !welding ? 0xFFFFC247 : SAYS, false);
            line += 10;
        }
    }

    /** How far apart the tubes came out, and how good that is. */
    private void apart(GuiGraphics graphics, int x, int y, int wide) {
        if (!everRun || running > 0) {
            graphics.drawString(font, Component.translatable("gui.reikocars.fuel_bench." + (running > 0 ? "running" : "not_run")), x, y + 5, SAYS, false);
            return;
        }
        double apart = Matcher.apart(shown);
        FuelSizes.Matched is = Matcher.judge(apart);
        int color = is == FuelSizes.Matched.DEAD ? 0xFF60D67E : is == FuelSizes.Matched.GOOD ? 0xFFFAD04E : 0xFFFF7A3C;
        graphics.drawString(font, Component.translatable("gui.reikocars.fuel_bench.apart", String.format(Locale.ROOT, "%.1f", apart)), x, y, INK, false);
        graphics.drawString(font, is.displayName(), x, y + 10, color, false);
    }

    private void tubes(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int foot = turnsY() - 6;
        int head = foot - 88;
        double full = running > 0 ? 1.0 - (running - partialTick) / RUNS : everRun ? 1.0 : 0.0;
        double[] shown = this.shown;
        // The rail they hang from.
        graphics.fill(left + 12, head - 26, left + 4 + BOX, head - 19, 0xFF69737F);
        graphics.fill(left + 12, head - 25, left + 4 + BOX, head - 23, 0xFFB9C3CF);
        int[] turns = new int[Matcher.TUBES];
        for (int go : goes.subList(Math.min(ran, goes.size()), goes.size())) {
            turns[go >> 1] += (go & 1) == 1 ? 1 : -1;
        }
        for (int tube = 0; tube < Matcher.TUBES; tube++) {
            int x = tubeX(tube) + TUBE / 2;
            // The injector.
            graphics.fill(x - 4, head - 19, x + 4, head - 9, 0xFF3E7A4C);
            graphics.fill(x - 4, head - 19, x - 2, head - 9, 0xFF5CA36C);
            graphics.fill(x - 2, head - 9, x + 2, head - 4, 0xFFB9C3CF);
            if (running > 0 && (ticks + tube) % 2 == 0) {
                graphics.fill(x - 1, head - 4, x + 1, foot - 6, 0x60E8A33C);
                graphics.fill(x - 3, head + 10, x + 3, foot - 6, 0x30E8A33C);
            }
            // The tube, and what's in it.
            graphics.fill(x - 7, head, x - 6, foot, 0xFF8FA3B5);
            graphics.fill(x + 6, head, x + 7, foot, 0xFF8FA3B5);
            graphics.fill(x - 7, foot, x + 7, foot + 1, 0xFF8FA3B5);
            graphics.fill(x - 6, head, x + 6, foot, 0x18CFE4F5);
            float up = (float) (full * (RIGHT + HUNDREDTH * (shown[tube] - 100.0)));
            if (up > 0.0F) {
                int y = Math.round(foot - up);
                graphics.fill(x - 6, y, x + 6, foot, 0xD0C98328);
                graphics.fill(x - 6, y, x + 6, y + 1, 0xFFFFD27A);
            }
            for (int mark = -20; mark <= 12; mark += 4) {
                int y = Math.round(foot - RIGHT - mark * HUNDREDTH);
                graphics.fill(x - 6, y, x - (mark == 0 ? 1 : 4), y + 1, 0x90E6EBF1);
            }
            boolean over = tubeAt(mouseX, mouseY) == tube && mouseY >= turnsY() - 1;
            boolean more = mouseX >= x;
            graphics.fill(x - 10, turnsY(), x - 1, turnsY() + 10, over && !more ? 0xFF5B6B7E : 0xFF3A424E);
            graphics.fill(x + 1, turnsY(), x + 10, turnsY() + 10, over && more ? 0xFF5B6B7E : 0xFF3A424E);
            graphics.fill(x - 8, turnsY() + 4, x - 3, turnsY() + 5, INK);
            graphics.fill(x + 3, turnsY() + 4, x + 8, turnsY() + 5, INK);
            graphics.fill(x + 5, turnsY() + 2, x + 6, turnsY() + 7, INK);
            if (turns[tube] != 0) { // since they were last run
                String since = (turns[tube] > 0 ? "+" : "") + turns[tube];
                graphics.drawString(font, since, x - font.width(since) / 2, head - 37, 0xFFFFC247, false);
            }
        }
    }

    private void trough(GuiGraphics graphics, CustomPart part, float partialTick) {
        float[] face = face(part);
        int surface = top + BOX_TOP + 24;
        graphics.fill(left + 12, surface, left + 4 + BOX, top + BOX_BOTTOM - 4, 0xFF1D3F55);
        sheet(graphics, part, face, TankShape.of(part, setting).baffles());
        graphics.fill(left + 12, surface, left + 4 + BOX, top + BOX_BOTTOM - 4, 0x482F87B5);
        graphics.fill(left + 12, surface, left + 4 + BOX, surface + 1, 0xFF8CCBEA);
        graphics.fill(left + 10, surface - 8, left + 12, top + BOX_BOTTOM - 2, 0xFF69737F);
        graphics.fill(left + 4 + BOX, surface - 8, left + 6 + BOX, top + BOX_BOTTOM - 2, 0xFF69737F);
        graphics.fill(left + 10, top + BOX_BOTTOM - 4, left + 6 + BOX, top + BOX_BOTTOM - 2, 0xFF69737F);
        for (int dab : goes) {
            int x = (int) (face[0] + Welder.across(dab) * face[2]);
            int y = (int) (face[1] + Welder.down(dab) * face[3]);
            graphics.fill(x - 2, y - 2, x + 2, y + 2, 0xFFDDE4EC);
            graphics.fill(x - 1, y - 1, x + 1, y + 1, 0xFFFFFFFF);
        }
        Matrix4f pose = graphics.pose().last().pose();
        for (float[] each : bubbles) {
            float y = each[1] - 1.5F * partialTick;
            disc(graphics, pose, each[0], y, 0.0F, each[3], 10, 0xB0D8F0FF);
            disc(graphics, pose, each[0] - each[3] * 0.3F, y - each[3] * 0.3F, 0.0F, each[3] * 0.35F, 6, 0xFFFFFFFF);
        }
        for (int i = 0; i < sparks * 3; i++) {
            double way = minecraft.player.getRandom().nextDouble() * Math.PI * 2.0;
            double far = minecraft.player.getRandom().nextDouble() * 11.0;
            int sx = (int) (face[0] + sparksAt[0] * face[2] + Math.cos(way) * far);
            int sy = (int) (face[1] + sparksAt[1] * face[3] + Math.sin(way) * far);
            graphics.fill(sx, sy, sx + 1, sy + 1, i % 2 == 0 ? 0xFFFFF4C8 : 0xFF9FD8FF);
        }
    }

    /** What its sides look like. */
    private static int[] metal(CustomPart tank) {
        return tank.is("fueltank_plastic") ? new int[] {0xFFD9DAD2, 0xFFEDEEE7, 0xFFB4B6AB} : tank.is("fueltank_steel") ? new int[] {0xFF6E747B, 0xFF8B9299, 0xFF4C5157}
                : tank.is("fueltank_cell") ? new int[] {0xFF8E2A24, 0xFFB03A32, 0xFF661D19} : new int[] {0xFFA9B4C0, 0xFFC9D2DB, 0xFF7E8995};
    }

    /** One side of a tank, with its seams, and a row of spots for each baffle that's welded in behind it. */
    private void sheet(GuiGraphics graphics, CustomPart tank, float[] face, int baffles) {
        int[] metal = metal(tank);
        int x0 = Math.round(face[0]);
        int y0 = Math.round(face[1]);
        int x1 = Math.round(face[0] + face[2]);
        int y1 = Math.round(face[1] + face[3]);
        graphics.fill(x0, y0, x1, y1, metal[0]);
        graphics.fill(x0, y0, x1, y0 + 2, metal[1]);
        graphics.fill(x0, y0, x0 + 2, y1, metal[1]);
        graphics.fill(x0, y1 - 2, x1, y1, metal[2]);
        graphics.fill(x1 - 2, y0, x1, y1, metal[2]);
        for (int i = 1; i <= baffles; i++) {
            int x = Math.round(face[0] + face[2] * i / (baffles + 1.0F));
            for (int y = y0 + 2; y < y1 - 2; y += 4) {
                graphics.fill(x - 1, y, x + 1, y + 2, metal[2]);
            }
        }
    }

    private void tank(GuiGraphics graphics, CustomPart part) {
        TankShape shape = shape();
        boolean saddle = part.isSaddle();
        float scale = saddle ? 0.80F : 0.86F;
        // (Saddle tanks from the side they're seen from on a truck, and the rest from behind the car.)
        float wide = shape.cm(part, saddle ? 1 : 0) * scale;
        float deep = shape.cm(part, 2) * scale;
        float far = shape.cm(part, saddle ? 0 : 1) * scale;
        float dx = far * 0.42F;
        float dy = far * 0.34F;
        float x = left + 8 + (BOX - wide - dx) / 2.0F;
        float y = top + (BOX_TOP + BOX_BOTTOM) / 2.0F + (dy - deep) / 2.0F;
        int[] metal = metal(part);
        Matrix4f pose = graphics.pose().last().pose();
        skew(graphics, pose, x, y, x + wide, y, dx, -dy, metal[1]);
        skew(graphics, pose, x + wide, y, x + wide, y + deep, dx, -dy, metal[2]);
        for (int i = 1; i <= shape.baffles(); i++) { // (they show on top as well, as a line of weld)
            float at = x + wide * i / (shape.baffles() + 1.0F);
            skew(graphics, pose, at - 0.7F, y, at + 0.7F, y, dx, -dy, metal[2]);
        }
        sheet(graphics, part, new float[] {x, y, wide, deep}, shape.baffles());
        if (part.stat("foam") > 0.0F) {
            graphics.fill(Math.round(x + wide * 0.35F), Math.round(y + deep * 0.3F), Math.round(x + wide * 0.65F), Math.round(y + deep * 0.7F), 0xFFF0D060);
        }
        disc(graphics, pose, x + wide * 0.8F + dx * 0.5F, y - dy * 0.5F, 0.0F, 5.0F, 20, 0xFF2A2F37);
        disc(graphics, pose, x + wide * 0.8F + dx * 0.5F, y - dy * 0.5F - 1.0F, 0.0F, 4.0F, 20, 0xFF565F6B);
        graphics.fill((int) x, (int) (y + deep + 6), (int) (x + wide), (int) (y + deep + 7), BLUE);
        graphics.fill((int) x, (int) (y + deep + 4), (int) x + 1, (int) (y + deep + 9), BLUE);
        graphics.fill((int) (x + wide) - 1, (int) (y + deep + 4), (int) (x + wide), (int) (y + deep + 9), BLUE);
    }

    /** What's between a line and the same line moved over. */
    private static void skew(GuiGraphics graphics, Matrix4f pose, float x0, float y0, float x1, float y1, float dx, float dy, int color) {
        four(graphics, pose, x0, y0, x1, y1, x1 + dx, y1 + dy, x0 + dx, y0 + dy, color);
    }

    private float middleX() {
        return left + 8 + BOX / 2.0F;
    }

    private float middleY() {
        return top + (BOX_TOP + BOX_BOTTOM) / 2.0F;
    }

    /** How big it was before, round or inside how big it'll be. */
    private void was(GuiGraphics graphics, FuelSizes sizes, float scale) {
        int was = sizes == FuelSizes.INJECTOR ? now() & 31 : now();
        if (was > 0 && was != setting) {
            float radius = (float) sizes.at(was) * scale;
            disc(graphics, graphics.pose().last().pose(), middleX(), middleY(), radius - 0.6F, radius + 0.6F, 64, WAS);
        }
    }

    /** How far across. */
    private void across(GuiGraphics graphics, float radius, int y) {
        graphics.fill((int) (middleX() - radius), y, (int) (middleX() + radius), y + 1, BLUE);
        graphics.fill((int) (middleX() - radius), y - 3, (int) (middleX() - radius) + 1, y + 4, BLUE);
        graphics.fill((int) (middleX() + radius) - 1, y - 3, (int) (middleX() + radius), y + 4, BLUE);
    }

    /** From on top, looking down it. */
    private void throat(GuiGraphics graphics, CustomPart part) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        float scale = 0.92F;
        float radius = (float) FuelSizes.BORE.at(setting) * scale;
        boolean ring = part.is("throats_annular");
        boolean knife = part.is("throats_knife");
        disc(graphics, pose, x, y, radius, 63.0F, 64, 0xFF7E8894);
        disc(graphics, pose, x, y, 60.0F, 63.0F, 64, 0xFFB9C3CF);
        for (int i = 0; i < 8; i++) { // it narrows on the way down
            float at = Mth.lerp(i / 8.0F, Math.min(59.0F, radius + 14.0F), radius);
            disc(graphics, pose, x, y, radius, at, 64, gray(0x9A + i * -9));
        }
        disc(graphics, pose, x, y, 0.0F, radius, 64, 0xFF0A0D11);
        disc(graphics, pose, x, y, 0.0F, radius * 0.96F, 64, 0xFF10151B);
        // What the fuel comes out of, and the arm it's on.
        float arm = knife ? 1.4F : 3.2F;
        four(graphics, pose, x - radius, y - arm, x, y - arm, x, y + arm, x - radius, y + arm, knife ? 0xFFE0B24A : 0xFF8B959F);
        disc(graphics, pose, x, y, radius * (ring ? 0.30F : 0.12F), radius * (ring ? 0.46F : knife ? 0.24F : 0.30F), 32, knife ? 0xFFE0B24A : ring ? 0xFFC98A4C : 0xFFB9C3CF);
        if (ring) {
            for (int i = 0; i < 12; i++) {
                float at = Mth.TWO_PI * i / 12.0F;
                disc(graphics, pose, x + Mth.cos(at) * radius * 0.38F, y + Mth.sin(at) * radius * 0.38F, 0.0F, 1.0F, 6, 0xFF3A2412);
            }
        }
        was(graphics, FuelSizes.BORE, scale);
        across(graphics, radius, (int) (y + 28));
    }

    /** The same way, with the plate going over and back. */
    private void throttle(GuiGraphics graphics, CustomPart part, float partialTick) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        float scale = 0.52F;
        float radius = (float) FuelSizes.PLATE.at(setting) * scale;
        disc(graphics, pose, x, y, radius, 64.0F, 64, 0xFF7E8894);
        disc(graphics, pose, x, y, radius, radius + 3.0F, 64, 0xFFC9D2DB);
        disc(graphics, pose, x, y, 0.0F, radius, 64, 0xFF0A0D11);
        double open = 0.5 - 0.5 * Math.cos((ticks + partialTick) * 0.05);
        if (part.is("throttle_slide")) {
            float edge = (float) (x - radius + 2.0 * radius * open);
            for (float at = edge; at < x + radius; at += 1.0F) {
                float half = Mth.sqrt(Math.max(0.0F, radius * radius - (at - x) * (at - x)));
                four(graphics, pose, at, y - half, at + 1.0F, y - half, at + 1.0F, y + half, at, y + half, 0xFFB4BEC9);
            }
            four(graphics, pose, edge, y - radius * 0.8F, edge + 1.5F, y - radius * 0.8F, edge + 1.5F, y + radius * 0.8F, edge, y + radius * 0.8F, 0xFFFFFFFF);
        } else {
            float thin = (float) Math.max(0.05, Math.cos(open * 1.5));
            int plate = part.is("throttle_electronic") ? 0xFF8D99A6 : 0xFFC79A4B;
            for (int i = 0; i < 40; i++) {
                float a0 = Mth.TWO_PI * i / 40.0F;
                float a1 = Mth.TWO_PI * (i + 1) / 40.0F;
                four(graphics, pose, x, y, x, y, x + Mth.cos(a0) * radius * 0.98F * thin, y + Mth.sin(a0) * radius * 0.98F, x + Mth.cos(a1) * radius * 0.98F * thin, y + Mth.sin(a1) * radius * 0.98F, plate);
            }
            four(graphics, pose, x - 2.0F, y - 62.0F, x + 2.0F, y - 62.0F, x + 2.0F, y + 62.0F, x - 2.0F, y + 62.0F, 0xFFE4EAF1);
        }
        was(graphics, FuelSizes.PLATE, scale);
        across(graphics, radius, (int) (y + 24));
    }

    private void rotor(GuiGraphics graphics, CustomPart part, float partialTick) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        float scale = 1.18F;
        float radius = (float) FuelSizes.ROTOR.at(setting) * scale;
        float turn = (ticks + partialTick) * 0.09F;
        disc(graphics, pose, x, y, radius + 2.0F, 64.0F, 64, 0xFF59626D);
        disc(graphics, pose, x, y, 0.0F, radius + 2.0F, 64, 0xFFB07A2A);
        if (part.is("pumprotor_gerotor")) { // one gear inside another, with a tooth too many
            star(graphics, pose, x, y, radius, radius * 0.80F, 7, turn * 6.0F / 7.0F, 0xFFB07A2A, 0xFF9AA5B1, true);
            star(graphics, pose, x + radius * 0.11F, y, radius * 0.78F, radius * 0.56F, 6, turn, 0, 0xFFD6DDE5, false);
            disc(graphics, pose, x + radius * 0.11F, y, 0.0F, radius * 0.16F, 6, 0xFF2A2F37);
        } else if (part.is("pumprotor_turbine")) {
            disc(graphics, pose, x, y, 0.0F, radius * 0.86F, 48, 0xFFB9C3CF);
            for (int i = 0; i < 28; i++) {
                float at = turn * 1.7F + Mth.TWO_PI * i / 28.0F;
                quad(graphics, pose, x, y, radius * 0.86F, at - 0.05F, at + 0.05F, radius, at - 0.03F, at + 0.03F, 0xFFE4EAF1);
            }
            disc(graphics, pose, x, y, radius * 0.40F, radius * 0.46F, 32, 0xFF7E8894);
            disc(graphics, pose, x, y, 0.0F, radius * 0.14F, 16, 0xFF2A2F37);
        } else {
            float off = radius * 0.13F;
            disc(graphics, pose, x, y + off, 0.0F, radius * 0.82F, 48, 0xFFB9C3CF);
            for (int i = 0; i < 6; i++) {
                float at = turn + Mth.TWO_PI * i / 6.0F;
                // (Each slides out as far as there is to go that way.)
                float s = Mth.sin(at);
                float reach = -off * s + Mth.sqrt(Math.max(0.0F, radius * radius - off * off * (1.0F - s * s)));
                float half = radius * 0.05F;
                float cx = Mth.cos(at);
                float cy = Mth.sin(at);
                four(graphics, pose, x + cx * radius * 0.35F - cy * half, y + off + cy * radius * 0.35F + cx * half, x + cx * reach - cy * half, y + off + cy * reach + cx * half, x + cx * reach + cy * half,
                        y + off + cy * reach - cx * half, x + cx * radius * 0.35F + cy * half, y + off + cy * radius * 0.35F - cx * half, 0xFF4A535E);
            }
            disc(graphics, pose, x, y + off, 0.0F, radius * 0.18F, 6, 0xFF2A2F37);
        }
        was(graphics, FuelSizes.ROTOR, scale);
        across(graphics, radius, top + BOX_BOTTOM - 7);
    }

    /** Something round with {@code teeth}: filled in, or, turned {@code inside} out, everything from there to the rim. */
    private static void star(GuiGraphics graphics, Matrix4f pose, float x, float y, float far, float near, int teeth, float turn, int hole, int color, boolean inside) {
        int pieces = teeth * 10;
        for (int i = 0; i < pieces; i++) {
            float a0 = turn + Mth.TWO_PI * i / pieces;
            float a1 = turn + Mth.TWO_PI * (i + 1) / pieces;
            float r0 = Mth.lerp(0.5F + 0.5F * Mth.cos((a0 - turn) * teeth), near, far);
            float r1 = Mth.lerp(0.5F + 0.5F * Mth.cos((a1 - turn) * teeth), near, far);
            if (inside) {
                four(graphics, pose, x + Mth.cos(a0) * r0, y + Mth.sin(a0) * r0, x + Mth.cos(a1) * r1, y + Mth.sin(a1) * r1, x + Mth.cos(a1) * far, y + Mth.sin(a1) * far, x + Mth.cos(a0) * far, y + Mth.sin(a0) * far, color);
            } else {
                four(graphics, pose, x, y, x, y, x + Mth.cos(a0) * r0, y + Mth.sin(a0) * r0, x + Mth.cos(a1) * r1, y + Mth.sin(a1) * r1, color);
            }
        }
    }

    private void line(GuiGraphics graphics, CustomPart part) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        float scale = 66.0F;
        float radius = (float) FuelSizes.LINE.at(setting) * scale;
        float wall = part.is("fuelline_steel") ? 4.0F : part.is("fuelline_nylon") ? 5.0F : 11.0F;
        int color = part.is("fuelline_steel") ? 0xFFB9C3CF : 0xFF23272D;
        disc(graphics, pose, x, y, radius, radius + wall, 64, color);
        if (part.is("fuelline_braided")) {
            for (int i = 0; i < 48; i++) {
                float at = Mth.TWO_PI * i / 48.0F;
                quad(graphics, pose, x, y, radius + wall - 3.5F, at, at + 0.07F, radius + wall, at + 0.05F, at + 0.12F, i % 2 == 0 ? 0xFFE4EAF1 : 0xFF98A3AF);
            }
        }
        disc(graphics, pose, x, y, radius, radius + 1.0F, 64, 0xFF4A535E);
        disc(graphics, pose, x, y, 0.0F, radius, 64, FUEL);
        disc(graphics, pose, x - radius * 0.3F, y - radius * 0.3F, 0.0F, radius * 0.22F, 24, 0xFFFFD27A);
        was(graphics, FuelSizes.LINE, scale);
        across(graphics, radius, (int) y);
    }

    private void gauge(GuiGraphics graphics) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        disc(graphics, pose, x, y, 0.0F, 58.0F, 64, 0xFFB9C3CF);
        disc(graphics, pose, x, y, 0.0F, 54.0F, 64, 0xFFF1EEE4);
        for (int i = 0; i <= 28; i++) { // 0 to 7 bar
            float at = dial(i / 4.0);
            float wide = i % 4 == 0 ? 0.022F : 0.010F;
            quad(graphics, pose, x, y, i % 4 == 0 ? 42.0F : 46.0F, at - wide, at + wide, 51.0F, at - wide, at + wide, 0xFF22262C);
            if (i % 4 == 0) {
                String number = Integer.toString(i / 4);
                graphics.drawString(font, number, Math.round(x + Mth.cos(at) * 34.0F - font.width(number) / 2.0F), Math.round(y + Mth.sin(at) * 34.0F - 4.0F), 0xFF22262C, false);
            }
        }
        graphics.drawString(font, "bar", (int) x - font.width("bar") / 2, (int) y + 18, 0xFF6A6F77, false);
        int was = now();
        if (was > 0 && was != setting) {
            float at = dial(FuelSizes.PRESSURE.at(was));
            quad(graphics, pose, x, y, 0.0F, at - 0.3F, at + 0.3F, 44.0F, at - 0.012F, at + 0.012F, WAS);
        }
        float at = dial(FuelSizes.PRESSURE.at(setting));
        quad(graphics, pose, x, y, 0.0F, at - 0.4F, at + 0.4F, 46.0F, at - 0.018F, at + 0.018F, 0xFFC4372B);
        disc(graphics, pose, x, y, 0.0F, 5.0F, 24, 0xFF22262C);
    }

    private static float dial(double bar) {
        return (float) Math.toRadians(135.0 + 270.0 * bar / 7.0);
    }

    /** One of them, spraying. */
    private void injector(GuiGraphics graphics, CustomPart part) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        int head = top + BOX_TOP + 8;
        double cc = FuelSizes.INJECTOR.at(setting);
        boolean hard = part.stat("squeezes") > 0.0F;
        graphics.fill((int) x - 6, head, (int) x + 6, head + 8, 0xFF22262C);
        graphics.fill((int) x - 11, head + 8, (int) x + 11, head + 34, hard ? 0xFF7E8894 : 0xFF3E7A4C);
        graphics.fill((int) x - 11, head + 8, (int) x - 6, head + 34, hard ? 0xFFB9C3CF : 0xFF5CA36C);
        graphics.fill((int) x + 11, head + 12, (int) x + 19, head + 24, 0xFF22262C);
        graphics.fill((int) x - 6, head + 34, (int) x + 6, head + 48, 0xFFB9C3CF);
        graphics.fill((int) x - 4, head + 34, (int) x - 2, head + 48, 0xFFE4EAF1);
        if (ticks % 6 < 4) {
            float wide = (float) (10.0 + 40.0 * Math.sqrt(cc / 2000.0));
            int thick = 0x40 + (int) (0x80 * Math.sqrt(cc / 2000.0));
            four(graphics, pose, x - 1.5F, head + 48, x + 1.5F, head + 48, x + wide, top + BOX_BOTTOM - 4, x - wide, top + BOX_BOTTOM - 4, thick << 24 | 0xE8A33C);
            four(graphics, pose, x - 0.8F, head + 48, x + 0.8F, head + 48, x + wide * 0.4F, top + BOX_BOTTOM - 4, x - wide * 0.4F, top + BOX_BOTTOM - 4, thick << 24 | 0xFFD27A);
        }
    }

    private static int gray(int light) {
        return 0xFF000000 | light << 16 | light + 6 << 8 | light + 14;
    }

    public static void disc(GuiGraphics graphics, Matrix4f pose, float x, float y, float near, float far, int pieces, int color) {
        for (int i = 0; i < pieces; i++) {
            float from = Mth.TWO_PI * i / pieces;
            float to = Mth.TWO_PI * (i + 1) / pieces;
            quad(graphics, pose, x, y, near, from, to, far, from, to, color);
        }
    }

    public static void quad(GuiGraphics graphics, Matrix4f pose, float x, float y, float near, float near0, float near1, float far, float far0, float far1, int color) {
        four(graphics, pose, x + near * Mth.cos(near0), y + near * Mth.sin(near0), x + near * Mth.cos(near1), y + near * Mth.sin(near1), x + far * Mth.cos(far1), y + far * Mth.sin(far1),
                x + far * Mth.cos(far0), y + far * Mth.sin(far0), color);
    }

    /** Whatever's between four corners, whichever way round they are. */
    public static void four(GuiGraphics graphics, Matrix4f pose, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        VertexConsumer out = graphics.bufferSource().getBuffer(RenderType.gui()); // (a new one each time: whatever else is drawn puts an end to the last)
        boolean round = (x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0) + (x2 - x0) * (y3 - y0) - (y2 - y0) * (x3 - x0) > 0.0F; // (it's only drawn from the one side)
        out.addVertex(pose, x0, y0, 0.0F).setColor(color);
        out.addVertex(pose, round ? x3 : x1, round ? y3 : y1, 0.0F).setColor(color);
        out.addVertex(pose, x2, y2, 0.0F).setColor(color);
        out.addVertex(pose, round ? x1 : x3, round ? y1 : y3, 0.0F).setColor(color);
    }
}
