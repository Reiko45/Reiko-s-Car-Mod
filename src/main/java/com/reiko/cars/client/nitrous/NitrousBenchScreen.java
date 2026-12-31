package com.reiko.cars.client.nitrous;

import com.reiko.cars.client.fuel.FuelBenchScreen;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.network.NitrousBenchPayload;
import com.reiko.cars.nitrous.BottleShape;
import com.reiko.cars.nitrous.LineSize;
import com.reiko.cars.nitrous.NitrousBenching;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.nitrous.NitrousText;
import com.reiko.cars.nitrous.ProofTest;
import com.reiko.cars.nitrous.ShotPlan;
import com.reiko.cars.nitrous.StageJets;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A Nitrous Bench's screen: how big bottles, jets and lines are going to be, or what a controller's set to do, and what comes of that. A bottle that's just been rolled is
 * filled with water and hooked up to a pump with a gauge on it: hold the pump, and let go in the green.
 */
public final class NitrousBenchScreen extends Screen {
    private static final int WIDTH = 304;
    /** The dark part, with the drawing in it. */
    private static final int BOX = 146;
    private static final int BOX_TOP = 20;
    private static final int WAS = 0xFFE0A94E;
    /** What stages are shown with when there's no car to ask. */
    private static final double[] ANY = {StageJets.MILD, StageJets.MILD, StageJets.MILD};

    private final BlockPos pos;
    private final int high;
    /** Where the dark part ends: a bit sooner when there are so many sliders under it that they'd hang off a small window. */
    private final int boxBottom;
    private int setting;
    private int left;
    private int top;
    @Nullable
    private Button make;
    @Nullable
    private Button done;
    /** What's nearest, to say how much room there is in it. */
    @Nullable
    private CustomCar near;

    // ---- a bottle that's being tested ----

    private int on = -1;
    private final List<Integer> goes = new ArrayList<>();
    private boolean pumping;
    private int held;
    private double shown;
    private double before;
    /** The ticks since it went past what the disc holds, or since the water was let out for want of any more goes. */
    private int popped;
    private int drained;
    private int ticks;

    private NitrousBenchScreen(BlockPos pos, CustomPart part, int setting) {
        super(Component.translatable("block.reikocars.nitrous_bench"));
        this.pos = pos;
        this.setting = setting;
        this.high = part.isOwnBottle() || part.kind() == PartKind.STAGE_JETS ? 240 : part.kind() == PartKind.NITROUS_CONTROLLER ? 240 : 218;
        this.boxBottom = part.kind() == PartKind.NITROUS_CONTROLLER && part.stat("ramps") > 0.0F ? 140 : 162;
    }

    public static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack stack = minecraft.player.getMainHandItem();
        CustomPart part = CustomPartItem.of(stack);
        if (NitrousBenching.takes(part)) {
            int is = NitrousBenching.setting(stack);
            minecraft.setScreen(new NitrousBenchScreen(pos, part, part.isOwnBottle() ? BottleShape.of(is).tested(BottleShape.Tested.FACTORY).setting()
                    : part.kind() == PartKind.STAGE_JETS ? StageJets.isSet(is) ? is : StageJets.best(StageJets.MILD, 1, 3.0).setting()
                    : part.kind() == PartKind.NITROUS_LINES ? is > 0 ? is : 2 : ShotPlan.of(part, is).setting()));
        }
    }

    @Nullable
    private CustomPart part() {
        CustomPart part = CustomPartItem.of(minecraft.player.getMainHandItem());
        return NitrousBenching.takes(part) ? part : null;
    }

    private int now() {
        return NitrousBenching.setting(minecraft.player.getMainHandItem());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---- what there is to turn ----

    @Override
    protected void init() {
        CustomPart part = part();
        if (part == null) {
            onClose();
            return;
        }
        left = (width - WIDTH) / 2;
        top = (height - high) / 2;
        near = minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(12.0), car -> !car.isElectric() && !car.frame().places("nitrous").isEmpty()).stream()
                .min(Comparator.comparingDouble(car -> car.distanceToSqr(minecraft.player))).orElse(null);
        int x = left + 8;
        int y = top + boxBottom + 5;
        int half = (WIDTH - 20) / 2;
        if (part.isOwnBottle()) {
            addRenderableWidget(new FuelBenchScreen.Slider(x, y, half, BottleShape.MOST, () -> bottle().count() - 1, to -> setting = bottle().with(0, to + 1).setting(),
                    at -> Component.translatable(at == 0 ? "gui.reikocars.nitrous_bench.one_bottle" : "gui.reikocars.nitrous_bench.bottles", at + 1)));
            addRenderableWidget(new FuelBenchScreen.Slider(x + half + 4, y, half, BottleShape.WIDTHS, () -> bottle().wide(), to -> setting = bottle().with(1, to).setting(),
                    at -> Component.translatable("gui.reikocars.nitrous_bench.across", bottle().across())));
            addRenderableWidget(new FuelBenchScreen.Slider(x, y + 22, WIDTH - 16, BottleShape.LENGTHS, () -> bottle().far(), to -> setting = bottle().with(2, to).setting(),
                    at -> Component.translatable("gui.reikocars.nitrous_bench.length", bottle().length())));
        } else if (part.kind() == PartKind.STAGE_JETS) {
            addRenderableWidget(new FuelBenchScreen.Slider(x, y, WIDTH - 16, StageJets.MOST - StageJets.LEAST + 1, () -> jets().nitrous() - StageJets.LEAST,
                    to -> setting = new StageJets(to + StageJets.LEAST, jets().fuel()).setting(), at -> Component.translatable("gui.reikocars.nitrous_bench.jet.nitrous", at + StageJets.LEAST)));
            addRenderableWidget(new FuelBenchScreen.Slider(x, y + 22, WIDTH - 16, StageJets.MOST - StageJets.LEAST + 1, () -> jets().fuel() - StageJets.LEAST,
                    to -> setting = new StageJets(jets().nitrous(), to + StageJets.LEAST).setting(), at -> Component.translatable("gui.reikocars.nitrous_bench.jet.fuel", at + StageJets.LEAST)));
        } else if (part.kind() == PartKind.NITROUS_LINES) {
            addRenderableWidget(new FuelBenchScreen.Slider(x, y, WIDTH - 16, LineSize.count(), () -> setting - 1, to -> setting = to + 1,
                    at -> Component.translatable("gui.reikocars.nitrous_bench.line", LineSize.text(at + 1))));
        } else {
            NitrousDrawing.sliders(x, y, WIDTH - 16, part.stat("ramps") > 0.0F, this::plan, to -> setting = to.setting(), this::redline).forEach(this::addRenderableWidget);
        }
        String what = part.isOwnBottle() ? "bottle" : part.kind() == PartKind.STAGE_JETS ? "jets" : part.kind() == PartKind.NITROUS_LINES ? "line" : "set";
        make = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.nitrous_bench.make." + what), button -> {
            PacketDistributor.sendToServer(new NitrousBenchPayload(pos, setting, List.of()));
            if (part() == null || !part().isOwnBottle()) {
                onClose();
            }
        }).bounds(left + WIDTH - 88, top + high - 26, 80, 20).build());
        done = !part.isOwnBottle() ? null : addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.nitrous_bench.finish"), button -> {
            PacketDistributor.sendToServer(new NitrousBenchPayload(pos, 0, List.copyOf(goes)));
            onClose();
        }).bounds(left + 8 + BOX + 8, top + boxBottom - 20, WIDTH - BOX - 24, 20).build());
    }

    private BottleShape bottle() {
        return BottleShape.of(setting);
    }

    private StageJets jets() {
        return StageJets.of(setting);
    }

    private ShotPlan plan() {
        return ShotPlan.of(part(), setting);
    }

    /** For revs a minute instead of shares of a redline, if there's a car there to ask. */
    private double redline() {
        return near == null ? 0.0 : near.stats().engine.redline;
    }

    // ---- testing ----

    /** Whether it's a bottle that's been rolled to the size it says, and could be better known. */
    private boolean isTesting() {
        CustomPart part = part();
        return part != null && part.isOwnBottle() && BottleShape.isSet(now()) && NitrousBenching.is(minecraft.player.getMainHandItem(), setting) && BottleShape.of(now()).tested() != BottleShape.Tested.FINE
                && minecraft.player.getMainHandItem().getCount() == 1;
    }

    private long seed() {
        return NitrousBenching.seed(minecraft.player, part(), now());
    }

    private double pounds() {
        return BottleShape.of(now()).tested(BottleShape.Tested.FACTORY).pounds();
    }

    /** Leans on the pump, or lets it go. */
    public void pump(boolean down) {
        if (down && isTesting() && !pumping && popped == 0 && drained == 0 && goes.size() < ProofTest.MOST) {
            pumping = true;
            held = 0;
            before = ProofTest.after(seed(), pounds(), goes);
        } else if (!down && pumping) {
            pumping = false;
            goes.add(Mth.clamp(held, 1, ProofTest.LONGEST));
        }
    }

    /** What it says on the gauge, or will in a moment: for a showcase that knows when to let go. */
    public double psi() {
        return isTesting() ? ProofTest.after(seed(), pounds(), goes) : 0.0;
    }

    /** What it'd come to if the pump were let go right now. */
    public double willBe() {
        return !pumping ? psi() : before + ProofTest.pumped(seed(), pounds(), Math.max(1, held)) + ProofTest.carries(seed(), pounds(), Math.max(1, held));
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
        popped = Math.max(0, popped - 1);
        drained = Math.max(0, drained - 1);
        int is = isTesting() ? now() : 0;
        if (is != on) { // fresh off the bench, or fresh in the hand
            on = is;
            goes.clear();
            pumping = false;
            shown = 0.0;
        }
        if (is == 0) {
            return;
        }
        double to;
        if (pumping) {
            held++;
            to = before + ProofTest.pumped(seed(), pounds(), held);
            shown = to;
            if (held % 7 == 1) {
                play(ModSounds.NITROUS_BENCH_PUMP.get(), (float) (0.85 + 0.5 * to / ProofTest.TOP), 0.45F);
            }
        } else {
            to = popped > 0 || drained > 0 ? 0.0 : ProofTest.after(seed(), pounds(), goes);
            shown += (to - shown) * 0.4;
        }
        if (to > ProofTest.POPS || held >= ProofTest.LONGEST && pumping) {
            pumping = false;
            goes.clear();
            popped = 44;
            play(ModSounds.NITROUS_BURST.get(), 1.3F, 0.5F);
        } else if (!pumping && goes.size() >= ProofTest.MOST && Math.abs(to - shown) < 4.0 && ProofTest.judge(to) == BottleShape.Tested.NEVER) {
            goes.clear();
            drained = 44;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (isTesting() && mouseX >= left + 8 && mouseX < left + 8 + BOX && mouseY >= top + BOX_TOP && mouseY < top + boxBottom) {
            pump(true);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (pumping) {
            pump(false);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    // ---- drawn ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + high + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + high, 0xFF2B3038);
        graphics.fill(left + 8, top + BOX_TOP, left + 8 + BOX, top + boxBottom, 0xFF14181E);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        CustomPart part = part();
        if (part == null || make == null) {
            return;
        }
        Component no = NitrousBenching.mayNot(minecraft.player, setting);
        make.active = no == null;
        boolean testing = isTesting();
        BottleShape.Tested is = ProofTest.judge(ProofTest.after(on > 0 ? seed() : 0L, on > 0 ? pounds() : 10.0, goes));
        if (done != null) {
            done.visible = testing;
            done.active = !pumping && !goes.isEmpty() && is.ordinal() > BottleShape.of(now()).tested().ordinal();
        }
        graphics.drawString(font, part.displayName(), left + 10, top + 7, FuelBenchScreen.INK, false);
        graphics.enableScissor(left + 8, top + BOX_TOP, left + 8 + BOX, top + boxBottom);
        if (testing) {
            test(graphics, partialTick);
        } else if (part.isOwnBottle()) {
            bottles(graphics, part);
        } else if (part.kind() == PartKind.STAGE_JETS) {
            jets(graphics, part);
        } else if (part.kind() == PartKind.NITROUS_LINES) {
            line(graphics, part);
        } else {
            NitrousDrawing.plan(graphics, font, left + 16, top + BOX_TOP + 6, BOX - 16, boxBottom - BOX_TOP - 10, plan(), stages(), redline());
        }
        graphics.disableScissor();
        // What it comes to.
        int x = left + 8 + BOX + 8;
        int wide = WIDTH - BOX - 24;
        int y = top + 20;
        String title = testing ? Math.round(shown / 10.0) * 10 + " psi" : part.isOwnBottle() ? NitrousText.round10(bottle().pounds()) + " lb" : part.kind() == PartKind.STAGE_JETS ? jets().nitrous() + " / " + jets().fuel()
                : part.kind() == PartKind.NITROUS_LINES ? LineSize.text(setting) : null;
        if (title != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0);
            graphics.pose().scale(2.0F, 2.0F, 1.0F);
            graphics.drawString(font, title, 0, 0, 0xFFFFFFFF, false);
            graphics.pose().popPose();
            y += 21;
        }
        if (testing && !goes.isEmpty() && !pumping && popped == 0) {
            for (FormattedCharSequence each : font.split(is == BottleShape.Tested.NEVER ? Component.translatable("gui.reikocars.nitrous_bench.not_there") : is.displayName(), wide)) {
                graphics.drawString(font, each, x, y, is == BottleShape.Tested.FINE ? NitrousDrawing.GREEN
                    : is == BottleShape.Tested.GOOD ? 0xFFFAD04E : FuelBenchScreen.SAYS, false);
                y += 10;
            }
            y += 2;
        }
        int until = top + boxBottom - (testing ? 30 : 6);
        for (Component line : says(part, testing)) {
            for (FormattedCharSequence each : font.split(line, wide)) {
                if (y > until) {
                    break; // (there's something else to look at now)
                }
                graphics.drawString(font, each, x, y, FuelBenchScreen.SAYS, false);
                y += 10;
            }
            y += 2;
        }
        // What it takes.
        int at = top + high - 24;
        Item metal = NitrousBenching.metal(part);
        ItemStack cost = metal == null ? new ItemStack(Items.TRIPWIRE_HOOK) : new ItemStack(metal, NitrousBenching.costs(part, setting));
        if (!testing) {
            graphics.renderItem(cost, left + 8, at);
            graphics.renderItemDecorations(font, cost, left + 8, at);
        }
        Component says = popped > 0 ? Component.translatable("gui.reikocars.nitrous_bench.popped") : drained > 0 ? Component.translatable("gui.reikocars.nitrous_bench.drained")
                : testing ? Component.translatable("gui.reikocars.nitrous_bench.how.test") : no != null ? no
                : Component.translatable(metal == null ? "gui.reikocars.nitrous_bench.free" : "gui.reikocars.nitrous_bench.cost", cost.getCount(), metal == null ? "" : metal.getDescription());
        List<FormattedCharSequence> bottom = font.split(says, WIDTH - (testing ? 106 : 124));
        int line = at + (bottom.size() > 1 ? -1 : 4);
        for (FormattedCharSequence each : bottom.subList(0, Math.min(2, bottom.size()))) {
            graphics.drawString(font, each, left + (testing ? 10 : 28), line, popped > 0 || drained > 0 || no != null && !testing ? NitrousDrawing.GOLD : FuelBenchScreen.SAYS, false);
            line += 10;
        }
    }

    private List<Component> says(CustomPart part, boolean testing) {
        List<Component> out = new ArrayList<>();
        if (testing) {
            out.add(Component.translatable("gui.reikocars.nitrous_bench.goes", ProofTest.MOST - goes.size()));
            out.add(Component.translatable("gui.reikocars.nitrous_bench.why"));
        } else if (part.isOwnBottle()) {
            out.addAll(NitrousText.bench(part, bottle()));
            if (near != null) {
                Component no = bottle().refusal(near.frame(), part);
                out.add(no != null ? no.copy().withColor(NitrousDrawing.GOLD) : Component.translatable("gui.reikocars.nitrous_bench.fits", near.getDisplayName()));
            }
        } else if (part.kind() == PartKind.STAGE_JETS) {
            out.addAll(NitrousText.bench(part, jets()));
            out.add(Component.translatable("gui.reikocars.nitrous_bench.dry_too"));
        } else if (part.kind() == PartKind.NITROUS_LINES) {
            out.addAll(NitrousText.bench(part, setting));
        } else {
            out.add(Component.translatable("gui.reikocars.nitrous_bench.says.window"));
            out.add(Component.translatable("gui.reikocars.nitrous_bench.says.stages"));
            if (part.stat("ramps") > 0.0F) {
                out.add(Component.translatable("gui.reikocars.nitrous_bench.says.ramps"));
            }
            out.add(Component.translatable("gui.reikocars.nitrous_bench.says.kit"));
        }
        return out;
    }

    /** What the car next to us sprays, or as good a guess as any. */
    private double[] stages() {
        if (near == null || near.stats().spray == null) {
            return ANY;
        }
        double[] out = new double[ANY.length];
        for (int i = 0; i < near.stats().spray.stages.size(); i++) {
            out[i] = near.stats().spray.only(near.stats().spray.stages.get(i).index(), StageJets.PSI).horsepower();
        }
        return out;
    }

    private void bottles(GuiGraphics graphics, CustomPart part) {
        BottleShape shape = bottle();
        float scale = 1.22F;
        float x = left + 8 + BOX / 2.0F;
        float y = top + BOX_TOP + 16;
        if (near != null) {
            float[] room = BottleShape.room(near.frame());
            boolean fits = shape.refusal(near.frame(), part) == null;
            NitrousDrawing.room(graphics, x, y - BottleShape.VALVE / (float) BottleShape.PIXEL * scale * 0.6F, room[0] / (float) BottleShape.PIXEL * scale, room[1] / (float) BottleShape.PIXEL * scale,
                    fits ? 0xFF5B6B7E : NitrousDrawing.GOLD);
        }
        int color = CustomPartItem.fitted(minecraft.player.getMainHandItem(), 0).color();
        NitrousDrawing.bottles(graphics, font, x, y, scale, shape, color < 0 ? 0x2A5CC8 : color, part.is("nosbottle_carbon"));
        if (BottleShape.isSet(now()) && shape.with(0, 1).setting() != BottleShape.of(now()).tested(BottleShape.Tested.FACTORY).with(0, 1).setting()) {
            BottleShape was = BottleShape.of(now());
            NitrousDrawing.room(graphics, x, y, was.across() * scale, was.length() * scale, WAS);
        }
    }

    private void jets(GuiGraphics graphics, CustomPart part) {
        boolean steel = part.is("nosjets_flared");
        float y = top + (BOX_TOP + boxBottom) / 2.0F - 6.0F;
        float x = left + 8 + BOX / 2.0F;
        NitrousDrawing.jet(graphics, x - 35.0F, y, 30.0F, jets().nitrous(), false, steel);
        NitrousDrawing.jet(graphics, x + 35.0F, y, 30.0F, jets().fuel(), true, steel);
        middle(graphics, Component.translatable("gui.reikocars.nitrous_bench.nitrous"), x - 35.0F, y + 40.0F, 0xFF9CCBFB);
        middle(graphics, Component.translatable("gui.reikocars.nitrous_bench.fuel"), x + 35.0F, y + 40.0F, 0xFFF2A79F);
        middle(graphics, Component.literal(String.format(java.util.Locale.ROOT, "%.3f\"", jets().nitrous() / 1000.0)), x - 35.0F, y + 51.0F, FuelBenchScreen.SAYS);
        middle(graphics, Component.literal(String.format(java.util.Locale.ROOT, "%.3f\"", jets().fuel() / 1000.0)), x + 35.0F, y + 51.0F, FuelBenchScreen.SAYS);
    }

    private void middle(GuiGraphics graphics, Component text, float x, float y, int color) {
        graphics.drawString(font, text, Math.round(x - font.width(text) / 2.0F), Math.round(y), color, false);
    }

    private void line(GuiGraphics graphics, CustomPart part) {
        Matrix4f pose = graphics.pose().last().pose();
        float x = left + 8 + BOX / 2.0F;
        float y = top + (BOX_TOP + boxBottom) / 2.0F;
        float radius = LineSize.dash(setting) * 4.6F;
        float wall = part.is("nosline_hard") ? 3.5F : part.is("nosline_braided") ? 9.0F : 6.0F;
        FuelBenchScreen.disc(graphics, pose, x, y, radius, radius + wall, 64, part.is("nosline_nylon") ? 0xFF2A5CC8 : 0xFFB9C3CF);
        if (part.is("nosline_braided")) {
            for (int i = 0; i < 48; i++) {
                float at = Mth.TWO_PI * i / 48.0F;
                FuelBenchScreen.quad(graphics, pose, x, y, radius + wall - 3.5F, at, at + 0.07F, radius + wall, at + 0.05F, at + 0.12F, i % 2 == 0 ? 0xFFE4EAF1 : 0xFF98A3AF);
            }
            FuelBenchScreen.disc(graphics, pose, x, y, radius, radius + 4.0F, 64, 0xFFF1EEE4);
        }
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, radius, 64, 0xFF7CC4F5);
        FuelBenchScreen.disc(graphics, pose, x - radius * 0.3F, y - radius * 0.3F, 0.0F, radius * 0.22F, 24, 0xFFD8F0FF);
        if (now() > 0 && now() != setting) {
            FuelBenchScreen.disc(graphics, pose, x, y, LineSize.dash(now()) * 4.6F - 0.7F, LineSize.dash(now()) * 4.6F + 0.7F, 64, WAS);
        }
    }

    private void test(GuiGraphics graphics, float partialTick) {
        float x = left + 8 + BOX / 2.0F;
        float shake = pumping ? 0.6F * Mth.sin((ticks + partialTick) * 2.4F) : 0.0F;
        double now = pumping ? before + ProofTest.pumped(seed(), pounds(), held + partialTick) : shown;
        NitrousDrawing.gauge(graphics, font, x + shake, top + BOX_TOP + 57, 48.0F, now);
        // The pump's handle, going up and down.
        int foot = top + boxBottom - 8;
        float down = pumping ? 6.0F + 5.0F * Mth.sin((ticks + partialTick) * Mth.TWO_PI / 7.0F) : 0.0F;
        graphics.fill((int) x - 4, foot - 14, (int) x + 4, foot, 0xFF69737F);
        graphics.fill((int) x - 4, foot - 14, (int) x - 2, foot, 0xFFB9C3CF);
        graphics.fill((int) x - 1, Math.round(foot - 26 + down), (int) x + 1, foot - 14, 0xFFE4EAF1);
        graphics.fill((int) x - 22, Math.round(foot - 29 + down), (int) x + 22, Math.round(foot - 25 + down), 0xFFC4372B);
        for (int i = 0; popped > 30 && i < 70; i++) { // water, everywhere
            double way = minecraft.player.getRandom().nextDouble() * Math.PI * 2.0;
            double far = (44 - popped) * 3.0 + minecraft.player.getRandom().nextDouble() * 24.0;
            int sx = (int) (x + Math.cos(way) * far);
            int sy = (int) (top + BOX_TOP + 57 + Math.sin(way) * far);
            graphics.fill(sx, sy, sx + 2, sy + 2, i % 2 == 0 ? 0xFFB5E3FF : 0xFF5FB2EA);
        }
    }
}
