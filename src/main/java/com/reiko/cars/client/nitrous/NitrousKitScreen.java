package com.reiko.cars.client.nitrous;

import com.reiko.cars.client.fuel.FuelBenchScreen;
import com.reiko.cars.client.fuel.JetKitScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.fuel.Jetting;
import com.reiko.cars.network.NitrousKitPayload;
import com.reiko.cars.nitrous.NitrousKit;
import com.reiko.cars.nitrous.NitrousSpec;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.nitrous.NitrousText;
import com.reiko.cars.nitrous.ShotPlan;
import com.reiko.cars.nitrous.StageJets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A Jet Kit's other side, for a car with nitrous that was built by hand: the pair of jets in each of its stages, what its controller's set to, and what all of that comes to
 * in this very engine. Unlike a carburetor's jets, there's no need to try them first: what comes through a hole that size, at that pressure, is only sums.
 */
public final class NitrousKitScreen extends Screen {
    private static final int WIDTH = 324;
    private static final int COLUMN = 100;
    private static final int STAGES = 104;

    private final CustomCar car;
    /** What's been picked out, and what's in there. */
    private List<Integer> numbers;
    private List<Integer> in;
    private int left;
    private int top;
    private int high;
    /** In a window that's too small for all of it at once, the controller's on a page of its own; and whether that's the one that's open. */
    private boolean split;
    private boolean second;
    @Nullable
    private Button fit;
    /** What it'd come to like that, worked out once for each lot of numbers. */
    @Nullable
    private BuildStats stats;
    private List<Integer> statsFor = List.of();

    private NitrousKitScreen(CustomCar car) {
        super(Component.translatable("item.reikocars.jet_kit"));
        this.car = car;
        this.in = NitrousKit.now(car.build());
        this.numbers = in;
    }

    public static void open(CustomCar car) {
        Minecraft.getInstance().setScreen(new NitrousKitScreen(car));
    }

    /** What a kit opens to: the carburetors, if there are some it's any use for, or else this. */
    public static void openKit(CustomCar car) {
        if (Jetting.mayNot(Minecraft.getInstance().player, car) == null) {
            JetKitScreen.open(car);
        } else {
            open(car);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean isSet(int stage) {
        return in.get(stage) >= 0;
    }

    private boolean plans() {
        return in.get(PartSlot.STAGES.size()) >= 0;
    }

    private boolean ramps() {
        return plans() && car.build().part(PartSlot.NITROUS_CONTROLLER).stat("ramps") > 0.0F;
    }

    private ShotPlan plan() {
        return plans() ? ShotPlan.of(car.build().part(PartSlot.NITROUS_CONTROLLER), numbers.get(PartSlot.STAGES.size())) : ShotPlan.BUTTON;
    }

    /** What's in a stage: for one that's as it came, the nearest pair there is. */
    private StageJets jets(int stage) {
        int number = numbers.get(stage);
        if (StageJets.isSet(number)) {
            return StageJets.of(number);
        }
        var part = car.build().part(PartSlot.STAGES.get(stage));
        return StageJets.best(Math.min(StageJets.MILD, part.stat("most")), NitrousSystems.nozzles(part, car.build().part(PartSlot.ENGINE)), NitrousSystems.bar(car.build()));
    }

    private void set(int which, int to) {
        List<Integer> out = new ArrayList<>(numbers);
        out.set(which, to);
        numbers = List.copyOf(out);
    }

    /** So many sizes up or down for one of a stage's jets. */
    public void turn(int stage, boolean gas, int by) {
        if (isSet(stage)) {
            set(stage, jets(stage).turned(gas, by).setting());
        }
    }

    /** The jet for fuel that suits the one for nitrous. */
    public void match(int stage) {
        if (isSet(stage)) {
            StageJets jets = jets(stage);
            int fuel = (int) Math.ceil(StageJets.feeding(StageJets.sprays(jets.nitrous(), StageJets.PSI), 1, NitrousSystems.bar(car.build())) - 0.2);
            set(stage, new StageJets(jets.nitrous(), fuel).setting());
        }
    }

    public void plan(ShotPlan plan) {
        set(PartSlot.STAGES.size(), plan.setting());
    }

    /** Puts what's been picked out in. */
    public void fit() {
        PacketDistributor.sendToServer(new NitrousKitPayload(car.getId(), numbers));
    }

    private BuildStats stats() {
        if (stats == null || !statsFor.equals(numbers)) {
            stats = new BuildStats(car.frame(), NitrousKit.with(car.build(), numbers));
            statsFor = numbers;
        }
        return stats;
    }

    @Override
    protected void init() {
        int under = plans() ? 92 + (ramps() ? 66 : 44) : 0;
        high = 20 + STAGES + 4 + under + 34;
        split = plans() && high > height;
        second &= split;
        high = split ? 20 + Math.max(STAGES + 58, under) + 34 : high;
        left = (width - WIDTH) / 2;
        top = Math.max(2, (height - high) / 2);
        Build build = car.build();
        for (int stage = 0; stage < PartSlot.STAGES.size(); stage++) {
            if (!isSet(stage) || second) {
                continue;
            }
            int which = stage;
            boolean dry = NitrousSystems.isDry(build.part(PartSlot.STAGES.get(stage)));
            int x = left + 8 + stage * (COLUMN + 4) + COLUMN / 2;
            for (int jet = 0; jet < (dry ? 1 : 2); jet++) {
                boolean gas = jet == 1;
                int y = top + 38 + jet * 20;
                addRenderableWidget(Button.builder(Component.literal("-"), button -> turn(which, gas, hasShiftDown() ? -5 : -1)).bounds(x - 48, y, 16, 16).build());
                addRenderableWidget(Button.builder(Component.literal("+"), button -> turn(which, gas, hasShiftDown() ? 5 : 1)).bounds(x + 32, y, 16, 16).build());
            }
            if (!dry) {
                addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.nitrous_kit.match"), button -> match(which)).bounds(x - 48, top + 102, 96, 16).build());
            }
        }
        if (plans() && split == second) {
            NitrousDrawing.sliders(left + 8, under() + 92, WIDTH - 16, ramps(), this::plan, this::plan, () -> car.stats().engine.redline).forEach(this::addRenderableWidget);
        }
        fit = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.jet_kit.fit"), button -> fit()).bounds(left + WIDTH - 88, top + high - 26, 80, 20).build());
        boolean fed = Jetting.mayNot(minecraft.player, car) == null;
        if (split) {
            addRenderableWidget(Button.builder(Component.translatable(second ? "gui.reikocars.nitrous_kit.jets" : "gui.reikocars.nitrous_kit.controller"), button -> {
                second = !second;
                rebuildWidgets();
            }).bounds(left + WIDTH - (fed ? 192 : 98), top + 3, 90, 15).build());
        }
        if (fed) {
            addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.nitrous_kit.carburetors"), button -> JetKitScreen.open(car)).bounds(left + WIDTH - 98, top + 3, 90, 15).build());
        }
    }

    /** Where what the controller does is drawn: under the stages, or instead of them. */
    private int under() {
        return top + 20 + (second ? 0 : STAGES + 4);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
        int stage = (int) Math.floor((mouseX - left - 8) / (COLUMN + 4));
        if (stage >= 0 && stage < PartSlot.STAGES.size() && mouseY >= top + 36 && mouseY < top + 76 && isSet(stage) && !second) {
            turn(stage, mouseY >= top + 57 && !NitrousSystems.isDry(car.build().part(PartSlot.STAGES.get(stage))), byY > 0.0 ? 1 : -1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, byX, byY);
    }

    @Override
    public void tick() {
        if (minecraft.player == null || !NitrousKit.isAtIt(minecraft.player, car)) {
            onClose();
            return;
        }
        List<Integer> now = NitrousKit.now(car.build());
        if (!now.equals(in)) {
            in = now;
            numbers = now;
            rebuildWidgets();
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + high + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + high, 0xFF2B3038);
        for (int stage = 0; stage < PartSlot.STAGES.size() && !second; stage++) {
            int x = left + 8 + stage * (COLUMN + 4);
            graphics.fill(x, top + 20, x + COLUMN, top + 20 + STAGES, isSet(stage) ? 0xFF1C2128 : 0xFF252A31);
            if (isSet(stage)) {
                graphics.fill(x, top + 20, x + COLUMN, top + 21, NitrousDrawing.STAGE[stage]);
            }
        }
        if (plans() && split == second) {
            graphics.fill(left + 8, under(), left + 8 + 150, under() + 88, 0xFF14181E);
        }
    }

    private void middle(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (fit == null) {
            return;
        }
        boolean other = !numbers.equals(in);
        fit.active = other;
        graphics.drawString(font, Component.translatable("gui.reikocars.nitrous_kit.title"), left + 10, top + 7, FuelBenchScreen.INK, false);
        BuildStats stats = stats();
        NitrousSpec spec = stats.spray;
        double[] each = new double[PartSlot.STAGES.size()];
        int shown = 0;
        for (int stage = 0; stage < PartSlot.STAGES.size(); stage++) {
            int x = left + 8 + stage * (COLUMN + 4) + COLUMN / 2;
            if (second) {
                each[stage] = isSet(stage) && spec != null ? spec.only(stage, StageJets.PSI).horsepower() : 0.0;
                continue;
            }
            if (!isSet(stage)) {
                middle(graphics, Component.translatable("gui.reikocars.nitrous_kit.no_stage", stage + 1), x, top + 66, 0xFF69737F);
                continue;
            }
            var part = car.build().part(PartSlot.STAGES.get(stage));
            boolean dry = NitrousSystems.isDry(part);
            middle(graphics, Component.translatable("gui.reikocars.nitrous_kit.stage", stage + 1), x, top + 25, FuelBenchScreen.INK);
            StageJets jets = jets(stage);
            boolean changed = !numbers.get(stage).equals(in.get(stage));
            middle(graphics, Component.translatable("gui.reikocars.nitrous_kit.nitrous", jets.nitrous()), x, top + 42, changed && (!StageJets.isSet(in.get(stage)) || StageJets.of(in.get(stage)).nitrous() != jets.nitrous())
                    ? NitrousDrawing.GOLD : 0xFF9CCBFB);
            middle(graphics, dry ? Component.translatable("gui.reikocars.nitrous_kit.dry") : Component.translatable("gui.reikocars.nitrous_kit.fuel", jets.fuel()), x, top + 62,
                    dry ? 0xFF8D9AAA : changed && (!StageJets.isSet(in.get(stage)) || StageJets.of(in.get(stage)).fuel() != jets.fuel()) ? NitrousDrawing.GOLD : 0xFFF2A79F);
            if (spec == null) {
                continue;
            }
            NitrousSpec.Shot shot = spec.only(stage, StageJets.PSI);
            if (shot.horsepower() > 0.0) {
                each[shown++] = shot.horsepower();
            }
            middle(graphics, Component.translatable("gui.reikocars.nitrous_kit.adds", NitrousText.round(shot.horsepower())), x, top + 80, 0xFFFFFFFF);
            middle(graphics, NitrousText.mixed(shot.rich()), x, top + 90, Math.abs(shot.rich()) <= 2.5 ? NitrousDrawing.GREEN : NitrousDrawing.GOLD);
        }
        int y = under();
        if (plans()) {
            boolean drawn = split == second;
            if (drawn) {
                NitrousDrawing.plan(graphics, font, left + 14, y + 4, 138, 84, plan(), Arrays.stream(each).filter(some -> some > 0.0).toArray(), stats.engine.redline);
            }
            int at = y + 2;
            for (Component line : says(stats, spec)) {
                for (FormattedCharSequence words : font.split(line, drawn ? WIDTH - 150 - 24 : WIDTH - 20)) {
                    if (at > (drawn ? y + 80 : top + high - 38)) {
                        break;
                    }
                    graphics.drawString(font, words, left + (drawn ? 164 : 10), at, line.getStyle().getColor() == null ? FuelBenchScreen.SAYS : NitrousDrawing.GOLD, false);
                    at += 10;
                }
                at += 2;
            }
        }
        List<Component> bottom = plans() ? List.of(Component.translatable(other ? "gui.reikocars.jet_kit.changed" : "gui.reikocars.nitrous_kit.how")) : says(stats, spec);
        int line = top + high - 26;
        for (FormattedCharSequence split : font.split(bottom.getLast(), WIDTH - 106)) {
            if (line > top + high - 12) {
                break;
            }
            graphics.drawString(font, split, left + 10, line, FuelBenchScreen.SAYS, false);
            line += 10;
        }
    }

    /** What it all comes to in this engine, and whether that takes it. */
    private List<Component> says(BuildStats stats, @Nullable NitrousSpec spec) {
        List<Component> out = new ArrayList<>();
        if (spec == null) {
            List<Component> wants = NitrousText.missing(car.build());
            out.add(Component.translatable(wants.isEmpty() ? "custom.reikocars.nitrous.loose" : "gui.reikocars.nitrous_kit.not_all_there").withColor(NitrousDrawing.GOLD));
            return out;
        }
        NitrousSpec.Shot shot = spec.all(StageJets.PSI);
        out.add(Component.translatable("gui.reikocars.nitrous_kit.all", NitrousText.round(shot.horsepower()), Math.round(Math.min(stats.horsepower, stats.passes))));
        out.add(Component.translatable("gui.reikocars.nitrous_kit.lasts", String.format(java.util.Locale.ROOT, "%.1f", spec.lasts(shot))));
        double safe = NitrousSpec.safeFrom(stats.engine, shot);
        double from = Math.max(0.2, spec.plan.from() / (double) ShotPlan.REDLINE);
        out.add(safe >= 1.0 ? Component.translatable("gui.reikocars.nitrous_kit.never_safe").withColor(NitrousDrawing.GOLD) : safe <= 0.2 ? Component.translatable("gui.reikocars.nitrous_kit.always_safe")
                : safe > from ? Component.translatable("gui.reikocars.nitrous_kit.safe_from", PartText.rpm(stats.engine.redline * safe)).withColor(NitrousDrawing.GOLD)
                : Component.translatable("gui.reikocars.nitrous_kit.safe_from", PartText.rpm(stats.engine.redline * safe)));
        if (shot.limit() != null) {
            out.add(Component.translatable("custom.reikocars.nitrous.limit." + shot.limit().id()).withColor(NitrousDrawing.GOLD));
        }
        return out;
    }
}
