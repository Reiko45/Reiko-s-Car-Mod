package com.reiko.cars.client.fuel;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.fuel.Jets;
import com.reiko.cars.fuel.Jetting;
import com.reiko.cars.fuel.Plug;
import com.reiko.cars.network.JetKitPayload;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A Jet Kit's screen: the three jets that are in a car's carburetors, and the plug that says how each of them is doing. Other jets only tell once they've been screwed
 * in, so it's a matter of trying a few.
 */
public final class JetKitScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int HEIGHT = 216;
    private static final int COLUMN = 96;
    private static final int BRASS = 0xFFD9A441;
    private static final int LIGHT = 0xFFF6D88A;
    private static final int DARK = 0xFF8E6420;

    private final CustomCar car;
    private Jets jets;
    /** What was in it when that was last asked, to see when others have gone in. */
    private Jets in;
    private int left;
    private int top;
    @Nullable
    private Button fit;

    private JetKitScreen(CustomCar car) {
        super(Component.translatable("item.reikocars.jet_kit"));
        this.car = car;
        this.in = Jetting.in(car.build());
        this.jets = in;
    }

    public static void open(CustomCar car) {
        Minecraft.getInstance().setScreen(new JetKitScreen(car));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        for (int which = 0; which < 3; which++) {
            int jet = which;
            int x = left + 6 + which * COLUMN + COLUMN / 2;
            addRenderableWidget(Button.builder(Component.literal("-"), button -> turn(jet, hasShiftDown() ? -5 : -1)).bounds(x - 40, top + 58, 18, 18).build());
            addRenderableWidget(Button.builder(Component.literal("+"), button -> turn(jet, hasShiftDown() ? 5 : 1)).bounds(x + 22, top + 58, 18, 18).build());
        }
        if (com.reiko.cars.nitrous.NitrousKit.isAny(car)) {
            addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.jet_kit.nitrous"), button -> com.reiko.cars.client.nitrous.NitrousKitScreen.open(car)).bounds(left + WIDTH - 78, top + 3, 70, 15).build());
        }
        fit = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.jet_kit.fit"), button -> fit()).bounds(left + WIDTH - 106, top + HEIGHT - 26, 98, 20).build());
    }

    /** So many sizes up or down for one of them: 0 the idle jet, 1 the main one, 2 the air one. */
    public void turn(int which, int by) {
        jets = jets.turned(which, by);
    }

    /** Screws the ones that have been picked out in. */
    public void fit() {
        PacketDistributor.sendToServer(new JetKitPayload(car.getId(), jets.setting()));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double byX, double byY) {
        int which = (int) Math.floor((mouseX - left - 6) / COLUMN);
        if (which < 0 || which > 2 || mouseY < top + 20 || mouseY > top + 82) {
            return super.mouseScrolled(mouseX, mouseY, byX, byY);
        }
        turn(which, byY > 0.0 ? 1 : -1);
        return true;
    }

    @Override
    public void tick() {
        if (minecraft.player == null || !Jetting.isAtIt(minecraft.player, car)) {
            onClose();
            return;
        }
        Jets now = Jetting.in(car.build());
        if (!now.equals(in)) {
            in = now;
            jets = now;
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF0A0B0D);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF2B3038);
        for (int which = 0; which < 3; which++) {
            int x = left + 8 + which * COLUMN;
            graphics.fill(x, top + 20, x + COLUMN - 4, top + 82, 0xFF1C2128);
            graphics.fill(x, top + 86, x + COLUMN - 4, top + HEIGHT - 32, 0xFF14181E);
        }
    }

    private int size(Jets of, int which) {
        return (int) Math.round((which == 0 ? of.idle() : which == 1 ? of.main() : of.air()) * 10.0);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (fit == null || !FuelSystems.isWhole(car.build().get(PartSlot.INTAKE))) {
            return;
        }
        boolean other = !jets.equals(in);
        fit.active = other;
        graphics.drawString(font, Component.translatable("gui.reikocars.jet_kit.title", car.build().part(PartSlot.INTAKE).displayName()), left + 10, top + 7, FuelBenchScreen.INK, false);
        Plug[] plugs = Jetting.plugs(car.stats().engine);
        Matrix4f pose = graphics.pose().last().pose();
        for (int which = 0; which < 3; which++) {
            int x = left + 6 + which * COLUMN + COLUMN / 2;
            middle(graphics, Component.translatable("gui.reikocars.jet_kit.jet." + which), x, top + 24, FuelBenchScreen.INK);
            int size = size(jets, which);
            boolean changed = size != size(in, which);
            middle(graphics, Component.literal(size % 10 == 0 ? Integer.toString(size / 10) : Double.toString(size / 10.0)), x, top + 63, changed ? 0xFFFFC247 : 0xFFFFFFFF);
            jet(graphics, pose, x, top + 45, which == 0 ? size / 10.0F / 60.0F : which == 1 ? size / 10.0F / 160.0F : size / 10.0F / 200.0F);
            // How it's running on the one that's in there.
            middle(graphics, Component.translatable("gui.reikocars.jet_kit.where." + which), x, top + 90, 0xFF8D9AAA);
            plug(graphics, x, top + 102, plugs[which]);
            middle(graphics, plugs[which].displayName(), x, top + 148, 0xFF000000 | plugs[which].ink);
            int y = top + 160;
            for (FormattedCharSequence each : font.split(Component.translatable("gui.reikocars.jet_kit.advice." + plugs[which].name().toLowerCase(java.util.Locale.ROOT) + (which == 2 ? ".air" : "")), COLUMN - 8)) {
                graphics.drawString(font, each, x - font.width(each) / 2, y, FuelBenchScreen.SAYS, false);
                y += 9;
            }
        }
        List<FormattedCharSequence> lines = font.split(Component.translatable(other ? "gui.reikocars.jet_kit.changed" : "gui.reikocars.jet_kit.how"), WIDTH - 126);
        int y = top + HEIGHT - (lines.size() > 1 ? 26 : 20);
        for (FormattedCharSequence each : lines.subList(0, Math.min(2, lines.size()))) {
            graphics.drawString(font, each, left + 10, y, FuelBenchScreen.SAYS, false);
            y += 10;
        }
    }

    private void middle(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    /** One from the end, with the slot for a screwdriver across it and a hole down the middle that's as big as it says. */
    private static void jet(GuiGraphics graphics, Matrix4f pose, float x, float y, float big) {
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, 10.0F, 6, DARK);
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, 9.0F, 32, BRASS);
        FuelBenchScreen.disc(graphics, pose, x - 1.5F, y - 1.5F, 4.5F, 6.5F, 32, LIGHT);
        graphics.fill((int) x - 9, (int) y - 1, (int) x + 9, (int) y + 1, DARK);
        FuelBenchScreen.disc(graphics, pose, x, y, 0.0F, Mth.clamp(3.4F * big, 1.0F, 5.5F), 24, 0xFF14100A);
    }

    /** The business end of a plug, sparking, with {@code look} all over it. */
    private static void plug(GuiGraphics graphics, int x, int y, Plug look) {
        int end = 0xFF000000 | look.color;
        graphics.fill(x - 11, y, x + 11, y + 8, 0xFFB9C3CF);
        graphics.fill(x - 11, y, x - 5, y + 8, 0xFFE4EAF1);
        graphics.fill(x + 7, y, x + 11, y + 8, 0xFF7E8894);
        for (int i = 0; i < 5; i++) {
            graphics.fill(x - 8, y + 8 + i * 4, x + 8, y + 10 + i * 4, 0xFF98A3AF);
            graphics.fill(x - 7, y + 10 + i * 4, x + 7, y + 12 + i * 4, 0xFF59626D);
        }
        graphics.fill(x - 4, y + 28, x + 4, y + 35, end);
        graphics.fill(x - 4, y + 28, x - 2, y + 35, shade(look.color, 1.12F));
        graphics.fill(x - 1, y + 35, x + 1, y + 38, shade(look.color, 0.75F));
        graphics.fill(x + 6, y + 28, x + 8, y + 42, shade(look.color, 0.85F));
        graphics.fill(x - 3, y + 40, x + 8, y + 42, shade(look.color, 0.85F));
    }

    private static int shade(int color, float by) {
        int r = Math.min(255, Math.round((color >> 16 & 255) * by));
        int g = Math.min(255, Math.round((color >> 8 & 255) * by));
        int b = Math.min(255, Math.round((color & 255) * by));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
