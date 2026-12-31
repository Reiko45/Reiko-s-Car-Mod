package com.reiko.cars.client.cooling;

import static com.reiko.cars.client.fuel.FuelBenchScreen.disc;
import static com.reiko.cars.client.fuel.FuelBenchScreen.four;
import static com.reiko.cars.client.fuel.FuelBenchScreen.quad;

import com.reiko.cars.cooling.CoolSizes;
import com.reiko.cars.cooling.CoolSizes.Dim;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.cooling.CoolingBenching;
import com.reiko.cars.cooling.CoolingCurve;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.cooling.CoolingText;
import com.reiko.cars.cooling.Soldering;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.CoolingBenchPayload;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A Cooling Bench's screen: how big what's held is going to be, and how warm that'd keep the car that's nearest, from standing still to flat out. A core that's just
 * been cut lies there with the ends of its tubes showing, to be soldered: hold the torch on one till it's hot enough, and let go.
 */
public final class CoolingBenchScreen extends Screen {
    private static final int WIDTH = 316;
    private static final int HIGH = 232;
    /** The dark parts, with the drawing and the curve in them. */
    private static final int BOX = 150;
    private static final int BOX_TOP = 20;
    private static final int BOX_BOTTOM = 128;
    private static final int CURVE_TOP = 133;
    private static final int CURVE_BOTTOM = 202;
    private static final int INK = 0xFFE6EBF1;
    private static final int SAYS = 0xFFB6C0CC;
    private static final int BLUE = 0xFF57A5F0;
    private static final int WAS = 0xFFE0A94E;
    private static final int GREEN = 0xFF60D67E;
    /** The degrees at the bottom and at the top of the curve. */
    private static final double COLDEST = 60.0;
    private static final double HOTTEST = 150.0;
    /** How far apart the tubes are, how tall the gauges over them, and the heat at the top of those. */
    private static final int TUBE = 17;
    private static final int GAUGE = 62;
    private static final double MOST = 360.0;

    private final BlockPos pos;
    private int setting;
    private int left;
    private int top;
    @Nullable
    private Button make;
    @Nullable
    private Button done;
    private final List<Slider> sliders = new ArrayList<>();
    /** What's nearest, how warm it runs now, and how warm it would. */
    @Nullable
    private CustomCar near;
    @Nullable
    private CoolingCurve before;
    @Nullable
    private CoolingCurve after;
    private float boils;
    private int triedAt = -1;

    // ---- soldering ----

    /** The setting that what's on there now had when it went on; everything the torch has done since; and what's come of that. */
    private int on = -1;
    private final List<Integer> holds = new ArrayList<>();
    private Soldering.Row row = new Soldering.Row(0L);
    private int torch = -1;
    private int held;
    private int waited;
    private int ticks;

    private CoolingBenchScreen(BlockPos pos, int setting) {
        super(Component.translatable("block.reikocars.cooling_bench"));
        this.pos = pos;
        this.setting = setting;
    }

    public static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        CoolSizes sizes = CoolSizes.of(part);
        if (sizes != null) {
            int is = CoolingBenching.setting(held);
            minecraft.setScreen(new CoolingBenchScreen(pos, sizes.isSet(is) ? sizes.cut(is) : start(sizes, part)));
        }
    }

    /** As near as there is to what it came as. */
    private static int start(CoolSizes sizes, CustomPart part) {
        double[] all = new double[sizes.dims.size()];
        for (int i = 0; i < all.length; i++) {
            all[i] = CoolSizes.big(part, 0, i);
        }
        return sizes.near(all);
    }

    @Nullable
    private CustomPart part() {
        CustomPart part = CustomPartItem.of(minecraft.player.getMainHandItem());
        return CoolingBenching.takes(part) ? part : null;
    }

    private int now() {
        return CoolingBenching.setting(minecraft.player.getMainHandItem());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** From the first there is to the last, one step at a time. */
    private static final class Slider extends AbstractSliderButton {
        private final int count;
        private final IntSupplier at;
        private final IntConsumer to;
        private final IntFunction<Component> says;

        /** Of {@code count}, from 0; which one it's {@code at}, and what to do when it goes {@code to} another. */
        Slider(int x, int y, int width, int count, IntSupplier at, IntConsumer to, IntFunction<Component> says) {
            super(x, y, width, 18, Component.empty(), Mth.clamp(at.getAsInt() / (double) (count - 1), 0.0, 1.0));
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

    private int textX() {
        return left + 8 + BOX + 8;
    }

    private int textWide() {
        return WIDTH - BOX - 24;
    }

    @Override
    protected void init() {
        CustomPart part = part();
        if (part == null) {
            onClose();
            return;
        }
        left = (width - WIDTH) / 2;
        top = (height - HIGH) / 2;
        near = minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(12.0), car -> !car.isElectric() && car.stats().engine.horsepower > 1.0
                && !car.frame().places("radiator").isEmpty()).stream().min(Comparator.comparingDouble(car -> car.distanceToSqr(minecraft.player))).orElse(null);
        triedAt = -1;
        CoolSizes sizes = CoolSizes.of(part);
        sliders.clear();
        for (int i = 0; i < sizes.dims.size(); i++) {
            int dim = i;
            Dim measure = sizes.dims.get(i);
            sliders.add(addRenderableWidget(new Slider(textX(), top + BOX_TOP + i * 20, textWide(), measure.count(), () -> sizes.index(setting, dim), to -> setting = sizes.with(setting, dim, to),
                    at -> Component.translatable("gui.reikocars.cooling_bench.dim." + sizes.id() + "." + measure.id(), tidy(measure.at(at))))));
        }
        make = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.cooling_bench.make." + sizes.id()), button -> {
            PacketDistributor.sendToServer(new CoolingBenchPayload(pos, setting, List.of()));
            if (part() == null || CoolSizes.of(part()) != CoolSizes.CORE) {
                onClose();
            }
        }).bounds(left + WIDTH - 88, top + HIGH - 25, 80, 20).build());
        done = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.cooling_bench.finish"), button -> finish()).bounds(left + WIDTH - 88, top + HIGH - 25, 80, 20).build());
    }

    private static String tidy(double x) {
        return x == Math.rint(x) ? Integer.toString((int) x) : Double.toString(x);
    }

    /** Whether there's a core on there that only wants soldering. */
    private boolean isSoldering() {
        return CoolingBenching.isLoose(minecraft.player.getMainHandItem()) && (setting == CoolSizes.CORE.cut(now()));
    }

    /** Sets size number {@code dim} of it to the one that's nearest, for a showcase. */
    public void set(int dim, double big) {
        CoolSizes sizes = CoolSizes.of(part());
        setting = sizes.with(setting, dim, sizes.dims.get(dim).nearest(big));
        rebuildWidgets();
    }

    /** The same as clicking on what makes it. */
    public void make() {
        make.onPress();
    }

    public void finish() {
        if (!holds.isEmpty()) {
            PacketDistributor.sendToServer(new CoolingBenchPayload(pos, 0, List.copyOf(holds)));
            onClose();
        }
    }

    // ---- with a torch ----

    /** Holds the torch on {@code tube}, till {@link #letGo}. */
    public void hold(int tube) {
        if (isSoldering() && torch < 0 && holds.size() < Soldering.MOST) {
            torch = tube;
            held = 0;
        }
    }

    /** Takes it away again: that's when the solder goes on. */
    public void letGo() {
        if (torch >= 0 && held > 0) {
            row.feed(torch);
            holds.add(Soldering.hold(torch, waited, held));
            waited = 0;
            play(ModSounds.COOLING_BENCH_SOLDER.get(), row.joints[torch].isTight() ? 1.1F : 0.8F, 0.6F);
        }
        torch = -1;
        held = 0;
    }

    /** What's come of it so far, for a showcase that knows when to let go. */
    public Soldering.Row row() {
        return row;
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
        int is = isSoldering() ? now() : 0;
        if (is != on) { // fresh off the bench, or fresh in the hand
            on = is;
            holds.clear();
            torch = -1;
            held = waited = 0;
            row = new Soldering.Row(is == 0 ? 0L : CoolingBenching.seed(minecraft.player, part, is));
        }
        if (is != 0) {
            row.tick(torch);
            if (torch >= 0) {
                held++;
            } else {
                waited++;
            }
        }
    }

    private int tubeX(int tube) {
        return left + 8 + BOX / 2 - TUBE * Soldering.TUBES / 2 + tube * TUBE;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int tube = (int) Math.floor((mouseX - tubeX(0)) / TUBE);
        if (isSoldering() && tube >= 0 && tube < Soldering.TUBES && mouseY >= top + BOX_TOP && mouseY < top + CURVE_BOTTOM) {
            hold(tube);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (torch >= 0) {
            letGo();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    // ---- how it'd do ----

    /** Works out how warm the car next to the bench runs, and how warm it'd run with this on it. */
    private void tryOn(CustomPart part) {
        if (triedAt == setting) {
            return;
        }
        triedAt = setting;
        before = after = null;
        if (near == null) {
            return;
        }
        Build build = near.build();
        CustomPart engine = build.part(PartSlot.ENGINE);
        boolean dry = engine == null || engine.stat("air") > 0.0F;
        Fitted made = Fitted.tight(part).withSetting(setting);
        boolean core = CoolSizes.of(part) == CoolSizes.CORE;
        if (dry && CoolSizes.of(part) != CoolSizes.OIL) {
            return;
        }
        Fitted radiator = CoolingSystem.core(build);
        Fitted pump = build.get(PartSlot.WATER_PUMP);
        Build with = switch (CoolSizes.of(part)) {
            case CORE -> build.with(PartSlot.RADIATOR, made.withInside((radiator == null ? Engines.stock(part, Grade.STOCK) : radiator).inside()));
            case FAN -> {
                double[] room = CoolingSystem.room(near.frame()); // (with none on there to go behind, as big a one as there's room for)
                Fitted behind = radiator == null ? CoolingSystem.within(near.frame(), CoolingSystem.cored(Engines.stock(CustomParts.get("radcore_aluminum"), Grade.STOCK), room[0], room[1], 2, 14, Solder.GOOD)) : radiator;
                yield CoolingSystem.wrongSize(behind, made) != null ? null : build.with(PartSlot.RADIATOR, behind.withInside(behind.inside().with(PartSlot.FAN, made)));
            }
            case IMPELLER -> {
                Fitted body = pump == null ? Engines.stock(CustomParts.get("waterpump_cast"), Grade.STOCK) : pump;
                yield build.with(PartSlot.WATER_PUMP, body.withInside(body.inside().with(PartSlot.IMPELLER, made)));
            }
            case HOSE -> build.with(PartSlot.COOLANT_HOSES, made);
            case OIL -> build.with(PartSlot.OIL_COOLER, made);
        };
        if (with == null) {
            return;
        }
        // (A fan too big for a core that's got smaller is only as big as there's room for.)
        after = new BuildStats(near.frame(), with).cooling;
        before = near.stats().cooling;
        boils = CoolingSystem.boilsAt(with);
    }

    // ---- drawn ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HIGH + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + HIGH, 0xFF2B3038);
        boolean soldering = minecraft.player != null && isSoldering();
        graphics.fill(left + 8, top + BOX_TOP, left + 8 + BOX, top + (soldering ? CURVE_BOTTOM : BOX_BOTTOM), 0xFF14181E);
        if (!soldering) {
            graphics.fill(left + 8, top + CURVE_TOP, left + 8 + BOX, top + CURVE_BOTTOM, 0xFF14181E);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        CustomPart part = part();
        if (part == null || make == null || done == null) {
            return;
        }
        boolean soldering = isSoldering();
        Component no = CoolingBenching.mayNot(minecraft.player, setting);
        make.visible = !soldering;
        make.active = no == null;
        done.visible = soldering;
        done.active = !holds.isEmpty() && torch < 0;
        for (Slider slider : sliders) {
            slider.visible = !soldering;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        CoolSizes sizes = CoolSizes.of(part);
        graphics.drawString(font, part.displayName(), left + 10, top + 7, INK, false);
        if (soldering) {
            solder(graphics, part, mouseX, mouseY, partialTick);
        } else {
            tryOn(part);
            graphics.enableScissor(left + 8, top + BOX_TOP, left + 8 + BOX, top + BOX_BOTTOM);
            switch (sizes) {
                case CORE -> core(graphics, part);
                case FAN -> fan(graphics, part, partialTick);
                case IMPELLER -> impeller(graphics, part, partialTick);
                case HOSE -> hose(graphics, part);
                case OIL -> oil(graphics, part);
            }
            graphics.disableScissor();
            curve(graphics);
        }
        // What it comes to.
        int y = top + (soldering ? BOX_TOP : BOX_TOP + sizes.dims.size() * 20 + 3);
        List<Component> lines = new ArrayList<>();
        if (soldering) {
            lines.add(Component.translatable("gui.reikocars.cooling_bench.how.solder"));
            lines.add(Component.translatable("gui.reikocars.cooling_bench.how.beside"));
            lines.add(Component.translatable("gui.reikocars.cooling_bench.how.again"));
        } else {
            lines.addAll(CoolingText.bench(part, setting));
            if (near != null && sizes == CoolSizes.CORE) {
                double[] room = CoolingSystem.room(near.frame());
                lines.add(Component.translatable("gui.reikocars.cooling_bench.room", near.getDisplayName(), (int) room[0], (int) room[1]));
            }
        }
        for (Component line : lines) {
            for (FormattedCharSequence each : font.split(line, textWide())) {
                if (y > top + CURVE_BOTTOM - 8) {
                    break; // (there's no more room)
                }
                graphics.drawString(font, each, textX(), y, SAYS, false);
                y += 9;
            }
            y += soldering ? 5 : 1;
        }
        if (soldering) {
            int tight = 0;
            for (Soldering.Joint joint : row.joints) {
                tight += joint.isTight() ? 1 : 0;
            }
            graphics.drawString(font, Component.translatable("gui.reikocars.cooling_bench.tight", tight, Soldering.TUBES), textX(), y + 4, INK, false);
            if (row.isDone()) {
                Solder is = row.solder();
                y += 14;
                for (FormattedCharSequence each : font.split(is.displayName(), textWide())) {
                    graphics.drawString(font, each, textX(), y + 4, is == Solder.FINE ? GREEN : is == Solder.GOOD ? 0xFFFAD04E : 0xFFFF7A3C, false);
                    y += 9;
                }
            }
        }
        // What it takes.
        int at = top + HIGH - 24;
        ItemStack cost = new ItemStack(CoolingBenching.metal(part), CoolingBenching.costs(part, setting));
        if (!soldering) {
            graphics.renderItem(cost, left + 8, at);
            graphics.renderItemDecorations(font, cost, left + 8, at);
        }
        Component says = soldering ? Component.translatable(holds.size() >= Soldering.MOST ? "gui.reikocars.cooling_bench.no_gas" : "gui.reikocars.cooling_bench.gas", Soldering.MOST - holds.size())
                : no != null ? no : Component.translatable("gui.reikocars.cooling_bench.cost", cost.getCount(), cost.getHoverName());
        List<FormattedCharSequence> bottom = font.split(says, WIDTH - (soldering ? 106 : 124));
        int line = at + (bottom.size() > 1 ? -1 : 4);
        for (FormattedCharSequence each : bottom.subList(0, Math.min(2, bottom.size()))) {
            graphics.drawString(font, each, left + (soldering ? 10 : 28), line, no != null && !soldering ? 0xFFFFC247 : SAYS, false);
            line += 10;
        }
    }

    /** Whether there's a core on the car already, and it's that which this fan's too big for. */
    private boolean isTooBigAFan() {
        CustomPart part = part();
        return CoolSizes.of(part) == CoolSizes.FAN && CoolingSystem.core(near.build()) != null;
    }

    // ---- the curve ----

    private float curveY(double degrees) {
        return (float) Mth.lerp(Mth.clamp((degrees - COLDEST) / (HOTTEST - COLDEST), 0.0, 1.0), top + CURVE_BOTTOM - 11, top + CURVE_TOP + 3);
    }

    /** How hot the car that's nearest gets at every speed: now, and with this on it. */
    private void curve(GuiGraphics graphics) {
        int x0 = left + 10;
        int x1 = left + 6 + BOX;
        if (after == null) {
            int y = top + CURVE_TOP + 8;
            for (FormattedCharSequence each : font.split(Component.translatable("gui.reikocars.cooling_bench." + (near == null ? "no_car" : isTooBigAFan() ? "core_too_small" : "not_on"), near == null ? "" : near.getDisplayName()), BOX - 12)) {
                graphics.drawString(font, each, left + 14, y, 0xFF7C8794, false);
                y += 10;
            }
            return;
        }
        Matrix4f pose = graphics.pose().last().pose();
        float boiling = curveY(boils);
        graphics.fill(x0, top + CURVE_TOP + 2, x1, Math.round(boiling), 0x38E0483A);
        graphics.fill(x0, Math.round(boiling), x1, Math.round(boiling) + 1, 0xC0E0483A);
        if (before != null) {
            trace(graphics, pose, before, x0, x1, 0.6F, WAS, WAS);
        }
        trace(graphics, pose, after, x0, x1, 1.0F, BLUE, 0xFFFF5A48);
        small(graphics, Component.translatable("gui.reikocars.cooling_bench.boils", Math.round(boils)), x0 + 2, Math.round(boiling) - 7, 0xFFFFA196);
        small(graphics, near.getDisplayName(), x0 + 2, top + CURVE_TOP + 3, SAYS);
        // What it comes to at either end.
        for (int end = 0; end < 2; end++) {
            double degrees = after.degrees(end);
            Component says = Component.translatable("gui.reikocars.cooling_bench." + (end == 0 ? "standing" : "flat_out"), Math.round(degrees));
            int wide = Math.round(font.width(says) * 0.75F);
            small(graphics, says, end == 0 ? x0 + 2 : x1 - wide - 2, top + CURVE_BOTTOM - 8, degrees >= boils ? 0xFFFF7A6A : INK);
        }
    }

    private void small(GuiGraphics graphics, Component says, int x, int y, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(0.75F, 0.75F, 1.0F);
        graphics.drawString(font, says, 0, 0, color, false);
        graphics.pose().popPose();
    }

    private void trace(GuiGraphics graphics, Matrix4f pose, CoolingCurve curve, int x0, int x1, float thick, int color, int hot) {
        int steps = 40;
        float y = curveY(curve.degrees(0.0));
        for (int i = 1; i <= steps; i++) {
            double degrees = curve.degrees(i / (double) steps);
            float to = curveY(degrees);
            float from = Mth.lerp((i - 1) / (float) steps, x0, x1);
            float next = Mth.lerp(i / (float) steps, x0, x1);
            four(graphics, pose, from, y - thick, next, to - thick, next, to + thick, from, y + thick, degrees >= boils ? hot : color);
            y = to;
        }
    }

    // ---- what it looks like ----

    private float middleX() {
        return left + 8 + BOX / 2.0F;
    }

    private float middleY() {
        return top + (BOX_TOP + BOX_BOTTOM) / 2.0F;
    }

    private void box(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        four(graphics, graphics.pose().last().pose(), x0, y0, x1, y0, x1, y1, x0, y1, color);
    }

    /** An outline of how big it was. */
    private void was(GuiGraphics graphics, float x, float y, float wide, float tall) {
        box(graphics, x - wide / 2 - 0.5F, y - tall / 2 - 0.5F, x + wide / 2 + 0.5F, y - tall / 2 + 0.5F, WAS);
        box(graphics, x - wide / 2 - 0.5F, y + tall / 2 - 0.5F, x + wide / 2 + 0.5F, y + tall / 2 + 0.5F, WAS);
        box(graphics, x - wide / 2 - 0.5F, y - tall / 2, x - wide / 2 + 0.5F, y + tall / 2, WAS);
        box(graphics, x + wide / 2 - 0.5F, y - tall / 2, x + wide / 2 + 0.5F, y + tall / 2, WAS);
    }

    /** From the front, and a bit from above and the side, so that how deep it is shows. */
    private void core(GuiGraphics graphics, CustomPart part) {
        CoolSizes sizes = CoolSizes.CORE;
        float scale = 1.42F;
        float wide = (float) sizes.at(setting, 0) * scale;
        float tall = (float) sizes.at(setting, 1) * scale;
        float deep = (float) CoolingSystem.thick(part, setting) * scale;
        float dx = deep * 0.9F;
        float dy = deep * 0.55F;
        float x = middleX() - (wide + dx) / 2.0F;
        float y = middleY() - (tall - dy) / 2.0F;
        Matrix4f pose = graphics.pose().last().pose();
        boolean sideways = part.is("radcore_aluminum");
        boolean brass = part.is("radcore_brass");
        int metal = brass ? 0xFFBE944E : sideways ? 0xFFCED1D8 : 0xFF4E535B;
        int light = brass ? 0xFFDDB36A : sideways ? 0xFFEDEFF3 : 0xFF6A717B;
        int dark = brass ? 0xFF85642F : sideways ? 0xFF8F959F : 0xFF33373D;
        int tube = brass ? 0xFFB0844A : sideways ? 0xFFD6D9E0 : 0xFF74685A;
        int fin = brass ? 0xFF96583A : sideways ? 0xFF969AA2 : 0xFF524E4A;
        four(graphics, pose, x, y, x + wide, y, x + wide + dx, y - dy, x + dx, y - dy, light);
        four(graphics, pose, x + wide, y, x + wide, y + tall, x + wide + dx, y + tall - dy, x + wide + dx, y - dy, dark);
        box(graphics, x, y, x + wide, y + tall, metal);
        float tank = 5.5F;
        float bar = 1.8F;
        float fx0 = x + (sideways ? tank : bar);
        float fx1 = x + wide - (sideways ? tank : bar);
        float fy0 = y + (sideways ? bar : tank);
        float fy1 = y + tall - (sideways ? bar : tank);
        box(graphics, fx0, fy0, fx1, fy1, 0xFF1A1310);
        // The more fins to the inch, the closer together they are.
        float apart = (float) (44.0 / sizes.at(setting, 3));
        float tubes = sideways ? 6.0F : 4.6F;
        float from = sideways ? fx0 : fy0;
        float to = sideways ? fx1 : fy1;
        for (float at = from + apart / 2.0F; at < to; at += apart) {
            if (sideways) {
                box(graphics, at - 0.45F, fy0, at + 0.45F, fy1, fin);
            } else {
                box(graphics, fx0, at - 0.45F, fx1, at + 0.45F, fin);
            }
        }
        for (float at = (sideways ? fy0 : fx0) + tubes / 2.0F; at < (sideways ? fy1 : fx1) - 0.5F; at += tubes) {
            if (sideways) {
                box(graphics, fx0, at - 0.8F, fx1, at + 0.8F, tube);
            } else {
                box(graphics, at - 0.7F, fy0, at + 0.7F, fy1, tube);
            }
        }
        // Rows of tubes, seen from the end.
        int rows = (int) CoolingSystem.rows(part, setting);
        for (int i = 0; i < rows; i++) {
            float t = (i + 0.5F) / rows;
            four(graphics, pose, x + wide + dx * (t - 0.28F / rows), y + 5.0F - dy * (t - 0.28F / rows), x + wide + dx * (t + 0.28F / rows), y + 5.0F - dy * (t + 0.28F / rows),
                    x + wide + dx * (t + 0.28F / rows), y + tall - 4.0F - dy * (t + 0.28F / rows), x + wide + dx * (t - 0.28F / rows), y + tall - 4.0F - dy * (t - 0.28F / rows), tube);
        }
        box(graphics, x + wide - (sideways ? 5.0F : 12.0F), y - 4.0F, x + wide - (sideways ? 0.5F : 6.0F), y, dark); // its neck
        int was = CoolSizes.CORE.cut(now());
        if (was != 0 && was != setting) {
            was(graphics, x + wide / 2.0F, y + tall / 2.0F, (float) sizes.at(was, 0) * scale, (float) sizes.at(was, 1) * scale);
        }
    }

    private void fan(GuiGraphics graphics, CustomPart part, float partialTick) {
        boolean twin = part.stat("fans") > 1.0F;
        float scale = twin ? 0.56F : 0.80F;
        float radius = (float) CoolSizes.big(part, setting, 0) * scale;
        int was = now();
        for (int i = 0; i < (twin ? 2 : 1); i++) {
            float x = middleX() + (twin ? (i == 0 ? -1.0F : 1.0F) * 37.0F : 0.0F);
            wheel(graphics, part, x, middleY(), radius, (ticks + partialTick) * 0.05F + i);
            if (was != 0 && was != setting) {
                float had = (float) CoolSizes.big(part, was, 0) * scale;
                disc(graphics, graphics.pose().last().pose(), x, middleY(), had - 0.5F, had + 0.5F, 64, WAS);
            }
        }
    }

    private void wheel(GuiGraphics graphics, CustomPart part, float x, float y, float radius, float turn) {
        Matrix4f pose = graphics.pose().last().pose();
        int blades = (int) CoolSizes.big(part, setting, 1);
        double pitch = Math.toRadians(CoolSizes.big(part, setting, 2));
        int face = part.is("radfan_belt") ? 0xFFBCBFC6 : part.is("radfan_twin") ? 0xFF2F57B4 : 0xFF4A4E57;
        int edge = part.is("radfan_belt") ? 0xFFE2A828 : part.is("radfan_twin") ? 0xFF7FA0EA : 0xFF6E747F;
        disc(graphics, pose, x, y, radius + 1.0F, radius + 2.5F, 64, 0xFF343A43);
        // The steeper they are, the narrower they look from here, and the darker.
        float half = (float) (Math.min(0.42, Math.PI / blades * 0.82) * Math.cos(pitch));
        float dim = (float) (1.0 - 0.35 * Math.sin(pitch));
        for (int i = 0; i < blades; i++) {
            float at = turn + Mth.TWO_PI * i / blades;
            quad(graphics, pose, x, y, radius * 0.2F, at - half * 1.3F, at + half * 1.3F, radius * 0.92F, at + 0.12F - half, at + 0.12F + half, shade(face, dim));
            quad(graphics, pose, x, y, radius * 0.2F, at + half * 0.7F, at + half * 1.3F, radius * 0.92F, at + 0.12F + half * 0.75F, at + 0.12F + half, shade(face, dim * 1.25F));
            quad(graphics, pose, x, y, radius * 0.92F, at + 0.12F - half, at + 0.12F + half, radius, at + 0.13F - half, at + 0.13F + half, edge);
        }
        disc(graphics, pose, x, y, 0.0F, radius * 0.27F, 32, 0xFF22252B);
        disc(graphics, pose, x, y, 0.0F, radius * 0.22F, 32, part.is("radfan_clutch") ? 0xFFB4B9C2 : 0xFF565B65);
        if (part.is("radfan_clutch")) {
            for (int i = 0; i < 16; i++) {
                float at = turn + Mth.TWO_PI * i / 16.0F;
                quad(graphics, pose, x, y, radius * 0.10F, at, at + 0.12F, radius * 0.21F, at, at + 0.12F, 0xFF7B818C);
            }
        }
    }

    private static int shade(int color, float by) {
        int r = Mth.clamp((int) ((color >> 16 & 255) * by), 0, 255);
        int g = Mth.clamp((int) ((color >> 8 & 255) * by), 0, 255);
        int b = Mth.clamp((int) ((color & 255) * by), 0, 255);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** In its housing, with water going round. */
    private void impeller(GuiGraphics graphics, CustomPart part, float partialTick) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        float scale = 0.48F;
        float radius = (float) CoolSizes.big(part, setting, 0) * scale;
        float turn = (ticks + partialTick) * 0.08F;
        disc(graphics, pose, x, y, 0.0F, 51.0F, 64, 0xFF5B616B);
        disc(graphics, pose, x, y, 0.0F, 48.0F, 64, 0xFF1F6A4A);
        int metal = part.is("impeller_closed") ? 0xFFD6B86C : part.is("impeller_cast") ? 0xFF807668 : 0xFFA6A9B0;
        disc(graphics, pose, x, y, 0.0F, radius, 48, shade(metal, 0.62F));
        int vanes = part.is("impeller_stamped") ? 5 : 6;
        float curl = part.is("impeller_stamped") ? 0.0F : 0.9F;
        for (int i = 0; i < vanes; i++) {
            float at = turn + Mth.TWO_PI * i / vanes;
            for (int j = 0; j < 6; j++) {
                float t0 = j / 6.0F;
                float t1 = (j + 1) / 6.0F;
                float r0 = Mth.lerp(t0, radius * 0.2F, radius * 0.98F);
                float r1 = Mth.lerp(t1, radius * 0.2F, radius * 0.98F);
                quad(graphics, pose, x, y, r0, at - curl * t0 - 1.2F / r0, at - curl * t0 + 1.2F / r0, r1, at - curl * t1 - 1.2F / r1, at - curl * t1 + 1.2F / r1, shade(metal, 1.15F));
            }
        }
        if (part.is("impeller_closed")) {
            disc(graphics, pose, x, y, radius * 0.5F, radius, 48, 0x90D6B86C);
        }
        disc(graphics, pose, x, y, 0.0F, radius * 0.2F, 24, 0xFFC9CDD5);
        disc(graphics, pose, x, y, 0.0F, radius * 0.1F, 24, 0xFF2A2F37);
        // Froth comes off the tips of one that's too big for its revs.
        double froth = CoolSizes.big(part, setting, 0) / 68.0 / part.stat("tip", 1.0F);
        for (int i = 0; i < Mth.clamp((froth - 0.85) * 60.0, 0.0, 26.0); i++) {
            float a = turn * 0.7F + i * 2.4F;
            float r = Math.min(47.0F, radius + 1.0F + (i * 7 % 11) * 0.8F);
            disc(graphics, pose, x + Mth.cos(a) * r, y + Mth.sin(a) * r, 0.0F, 0.9F + i % 3 * 0.4F, 8, 0xB0E8FFF4);
        }
        int was = now();
        if (was != 0 && was != setting) {
            float had = (float) CoolSizes.big(part, was, 0) * scale;
            disc(graphics, pose, x, y, had - 0.5F, had + 0.5F, 64, WAS);
        }
    }

    private void hose(GuiGraphics graphics, CustomPart part) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = middleX();
        float y = middleY();
        float scale = 0.80F;
        float radius = (float) CoolSizes.big(part, setting, 0) * scale;
        boolean copper = part.is("coolhose_copper");
        float wall = copper ? 2.5F : part.is("coolhose_rubber") ? 7.0F : 6.0F;
        int color = copper ? 0xFFC47448 : part.is("coolhose_silicone") ? 0xFF000000 | part.factoryColor() : part.is("coolhose_braided") ? 0xFF6C737E : 0xFF26282D;
        disc(graphics, pose, x, y, radius, radius + wall, 64, color);
        if (part.is("coolhose_braided")) {
            for (int i = 0; i < 56; i++) {
                float at = Mth.TWO_PI * i / 56.0F;
                quad(graphics, pose, x, y, radius + wall - 3.0F, at, at + 0.06F, radius + wall, at + 0.05F, at + 0.11F, i % 2 == 0 ? 0xFFE4EAF1 : 0xFF98A3AF);
            }
        } else if (!copper) { // (layers of cloth in it)
            disc(graphics, pose, x, y, radius + wall * 0.45F, radius + wall * 0.6F, 64, shade(color, 1.7F));
        }
        disc(graphics, pose, x, y, radius, radius + 1.0F, 64, 0xFF15181C);
        disc(graphics, pose, x, y, 0.0F, radius, 64, 0xFF3FBE74);
        disc(graphics, pose, x - radius * 0.3F, y - radius * 0.3F, 0.0F, radius * 0.22F, 24, 0xFF9FF0BF);
        int was = now();
        if (was != 0 && was != setting) {
            float had = (float) CoolSizes.big(part, was, 0) * scale;
            disc(graphics, pose, x, y, had - 0.5F, had + 0.5F, 64, WAS);
        }
    }

    private void oil(GuiGraphics graphics, CustomPart part) {
        CoolSizes sizes = CoolSizes.OIL;
        float scale = 3.2F;
        int plates = (int) sizes.at(setting, 0);
        float wide = (float) sizes.at(setting, 1) * scale;
        float each = 0.77F * scale;
        float tall = plates * each;
        float x = middleX() - wide / 2.0F;
        float y = middleY() - tall / 2.0F + 3.0F;
        boolean tube = part.is("oilcooler_tube");
        int plate = tube ? 0xFFACAFB6 : 0xFF3A3D45;
        box(graphics, x - 3.0F, y - 1.5F, x + wide + 3.0F, y + tall + 1.5F, tube ? 0xFF767B85 : 0xFF22252B);
        for (int i = 0; i < plates; i++) {
            float at = y + i * each;
            box(graphics, x, at, x + wide, at + each, 0xFF0F1114);
            for (float fin = x + (i % 2) * 1.2F; fin < x + wide - 1.0F; fin += 2.4F) {
                box(graphics, fin, at, fin + 0.8F, at + each, 0xFF8A8F99);
            }
            box(graphics, x, at + each * 0.7F, x + wide, at + each, plate);
        }
        for (int side = 0; side < 2; side++) {
            float at = side == 0 ? x + 4.0F : x + wide - 4.0F;
            box(graphics, at - 3.0F, y - 6.5F, at + 3.0F, y - 1.5F, side == 0 ? 0xFF2C5CCC : 0xFFC42E2C);
            box(graphics, at - 2.0F, y - 14.0F, at + 2.0F, y - 6.5F, 0xFFB9C3CF);
        }
        int was = now();
        if (was != 0 && was != setting) {
            was(graphics, middleX(), middleY() + 3.0F, (float) sizes.at(was, 1) * scale + 6.0F, (float) (sizes.at(was, 0) * each) + 3.0F);
        }
    }

    // ---- solder ----

    private static int hot(double heat) {
        // From cold metal, through straw and purple, to a dull red.
        float t = (float) Mth.clamp(heat / 420.0, 0.0, 1.0);
        return t < 0.55F ? net.minecraft.util.FastColor.ARGB32.lerp(t / 0.55F, 0xFF8C6E3C, 0xFFC79A4B) : net.minecraft.util.FastColor.ARGB32.lerp((t - 0.55F) / 0.45F, 0xFFC79A4B, 0xFFE8552C);
    }

    /** The ends of the tubes in their plate, a gauge over each, and the torch. */
    private void solder(GuiGraphics graphics, CustomPart part, int mouseX, int mouseY, float partialTick) {
        graphics.enableScissor(left + 8, top + BOX_TOP, left + 8 + BOX, top + CURVE_BOTTOM);
        Matrix4f pose = graphics.pose().last().pose();
        int foot = top + BOX_TOP + 8 + GAUGE;
        int plate = foot + 14;
        int under = plate + 56;
        boolean brass = part.is("radcore_brass");
        int metal = brass ? 0xFFB58C48 : part.is("radcore_aluminum") ? 0xFFB9BDC6 : 0xFF6C727B;
        graphics.fill(left + 10, plate, left + 6 + BOX, under, metal);
        graphics.fill(left + 10, plate, left + 6 + BOX, plate + 2, shade(metal, 1.25F));
        graphics.fill(left + 10, under - 2, left + 6 + BOX, under, shade(metal, 0.7F));
        for (int tube = 0; tube < Soldering.TUBES; tube++) {
            float x = tubeX(tube) + TUBE / 2.0F;
            double heat = row.heat[tube];
            boolean over = torch == tube || torch < 0 && mouseX >= tubeX(tube) && mouseX < tubeX(tube) + TUBE && mouseY >= top + BOX_TOP && mouseY < top + CURVE_BOTTOM;
            // How hot it is, with where it should be.
            int bottom = foot;
            graphics.fill((int) x - 5, bottom - GAUGE - 1, (int) x + 5, bottom + 1, over ? 0xFF5B6B7E : 0xFF39414C);
            graphics.fill((int) x - 4, bottom - GAUGE, (int) x + 4, bottom, 0xFF0D1014);
            band(graphics, x, bottom, Soldering.GOOD, 0x70FAD04E);
            band(graphics, x, bottom, Soldering.FINE, 0xB060D67E);
            int up = (int) Math.round(Math.min(1.0, heat / MOST) * GAUGE);
            int color = heat > Soldering.RUNS ? 0xFFFF4A32 : 0xFFF08A3C;
            graphics.fill((int) x - 2, bottom - up, (int) x + 2, bottom, color);
            graphics.fill((int) x - 4, bottom - up - 1, (int) x + 4, bottom - up, 0xFFFFFFFF);
            // The end of the tube, and what's round it.
            float y0 = plate + 10.0F;
            float y1 = under - 10.0F;
            switch (row.joints[tube]) {
                case BARE -> slot(graphics, pose, x, y0, y1, 4.6F, 0xFF241C12);
                case COLD -> {
                    slot(graphics, pose, x, y0, y1, 4.6F, 0xFF241C12);
                    for (int i = 0; i < 6; i++) { // lumps
                        float a = i * 2.1F + tube;
                        disc(graphics, pose, x + Mth.cos(a) * 4.2F, Mth.lerp((i + 0.5F) / 6.0F, y0 - 2.0F, y1 + 2.0F), 0.0F, 2.0F, 10, 0xFF8E939C);
                    }
                }
                case GOOD -> slot(graphics, pose, x, y0, y1, 5.6F, 0xFFC4C8D0);
                case FINE -> {
                    slot(graphics, pose, x, y0, y1, 5.6F, 0xFFE3E7EE);
                    disc(graphics, pose, x - 3.4F, y0 - 1.0F, 0.0F, 1.2F, 10, 0xFFFFFFFF);
                }
                case BURNED -> {
                    slot(graphics, pose, x, y0, y1, 5.6F, 0xFF16120E);
                    four(graphics, pose, x - 3.0F, y1, x + 3.0F, y1, x + 1.0F, y1 + 10.0F, x - 1.0F, y1 + 10.0F, 0xFFB4B9C2); // it's all run out
                    disc(graphics, pose, x, y1 + 10.0F, 0.0F, 1.7F, 10, 0xFFB4B9C2);
                }
            }
            slot(graphics, pose, x, y0, y1, 3.4F, brass ? hot(heat) : net.minecraft.util.FastColor.ARGB32.lerp((float) Mth.clamp((heat - 200.0) / 220.0, 0.0, 1.0), 0xFFD8DBE2, 0xFFE8552C));
            slot(graphics, pose, x, y0 + 0.8F, y1 - 0.8F, 1.7F, 0xFF0B0D10);
        }
        if (torch >= 0) {
            // A blue flame, and a yellow one round it.
            float x = tubeX(torch) + TUBE / 2.0F;
            float y = under - 14.0F;
            float flicker = 1.0F + 0.12F * Mth.sin((ticks + partialTick) * 2.3F);
            four(graphics, pose, x - 5.0F, y + 34.0F, x + 5.0F, y + 34.0F, x + 1.0F, y - 14.0F * flicker, x - 1.0F, y - 14.0F * flicker, 0x70FFB84A);
            four(graphics, pose, x - 3.5F, y + 34.0F, x + 3.5F, y + 34.0F, x + 0.6F, y + 2.0F * flicker, x - 0.6F, y + 2.0F * flicker, 0xC04A8CFF);
            four(graphics, pose, x - 1.8F, y + 34.0F, x + 1.8F, y + 34.0F, x, y + 14.0F, x, y + 14.0F, 0xF0E4F4FF);
            graphics.fill((int) x - 4, (int) y + 34, (int) x + 4, (int) y + 60, 0xFFC79A4B);
        }
        graphics.disableScissor();
    }

    private void band(GuiGraphics graphics, float x, int foot, double wide, int color) {
        int from = (int) Math.round((Soldering.RIGHT - wide) / MOST * GAUGE);
        int to = (int) Math.round((Soldering.RIGHT + wide) / MOST * GAUGE);
        graphics.fill((int) x - 4, foot - to, (int) x + 4, foot - from, color);
    }

    /** Something flat with round ends, on its end. */
    private static void slot(GuiGraphics graphics, Matrix4f pose, float x, float y0, float y1, float half, int color) {
        disc(graphics, pose, x, y0, 0.0F, half, 16, color);
        disc(graphics, pose, x, y1, 0.0F, half, 16, color);
        four(graphics, pose, x - half, y0, x + half, y0, x + half, y1, x - half, y1, color);
    }
}
