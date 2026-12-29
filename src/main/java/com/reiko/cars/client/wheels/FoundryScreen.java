package com.reiko.cars.client.wheels;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wheels.Pouring;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.wheels.WheelDesign;
import com.reiko.cars.wheels.WheelMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** The Wheel Foundry's screen: a rim to draw up, turning, with what it's like; then the ladle over the mold. */
public final class FoundryScreen extends WheelScreen<RimDesign> {
    private static final int VIEW_X = 8;
    private static final int VIEW_Y = 18;
    private static final int VIEW_WIDTH = 134;
    private static final int VIEW_HEIGHT = 116;
    private static final int STATS_Y = VIEW_Y + VIEW_HEIGHT + 4;
    /** How far across the picture of how fast to pour a full mold is. */
    private static final float FULL = 1.12F;

    private Button pour;
    private Button tire;
    private static boolean withTire = true;
    /** Whether it's to be poured: from then on the mouse tips the ladle. */
    private boolean pouring;
    private float tip;
    private int keyed;
    private double lastMouse = Double.NaN;
    /** What's shown of how it was poured so far: how fast, at so many hundredths full. */
    private final float[] was = new float[113];
    private float fillBefore;
    private float flowBefore;

    FoundryScreen(WheelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, held(inventory), 150, 18, WIDTH - 158);
        row("spokes", () -> design.spokes().displayName(), by -> design = design.withSpokes(next(RimDesign.Spokes.values(), design.spokes(), by)));
        row("count", () -> Component.literal(Integer.toString(design.count())), by -> design = design.withCount(design.count() + by));
        row("width", () -> size(design.width(), "width"), by -> design = design.withWidth(design.width() + by));
        row("depth", () -> size(design.depth(), "depth"), by -> design = design.withDepth(design.depth() + by));
        row("curve", () -> size(design.curve() + 2, "curve"), by -> design = design.withCurve(design.curve() + by));
        row("size", () -> design.size().displayName(), by -> design = design.withSize(next(com.reiko.cars.wheels.Size.values(), design.size(), by)));
        row("lip", () -> design.lip().displayName(), by -> design = design.withLip(next(RimDesign.Lip.values(), design.lip(), by)));
        row("cap", () -> design.cap().displayName(), by -> design = design.withCap(next(RimDesign.Cap.values(), design.cap(), by)));
        row("metal", () -> design.metal().displayName(), by -> design = design.withMetal(next(RimDesign.Metal.values(), design.metal(), by)));
        row("face", () -> design.face().displayName(), by -> design = design.withFace(next(RimDesign.Face.values(), design.face(), by)));
        rows.add(new Row(Component.translatable("gui.reikocars.wheels.row.accent"), () -> Component.translatable("color.minecraft." + design.accent().getName()),
                by -> design = design.withAccent(next(DyeColor.values(), design.accent(), by)), Component.translatable("gui.reikocars.wheels.row.accent.hint"),
                () -> design.accent().getTextureDiffuseColor()));
    }

    /** What to start from: what they've got in their hand, or what was drawn up last. */
    private static RimDesign held(Inventory inventory) {
        CustomPart part = CustomPartItem.of(inventory.player.getMainHandItem());
        return part != null && part.design() instanceof RimDesign rim && inventory.player.getMainHandItem().has(com.reiko.cars.registry.ModDataComponents.WHEEL_DESIGN.get()) ? rim : lastRim;
    }

    private static Component size(int step, String what) {
        return Component.translatable("gui.reikocars.wheels." + what + "." + step);
    }

    @Override
    protected void init() {
        super.init();
        pour = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.pour"), button -> pour()).bounds(leftPos + 8, topPos + BUTTONS_Y, 120, 18).build());
        tire = addRenderableWidget(Button.builder(Component.empty(), button -> {
            withTire = !withTire;
            refresh();
        }).bounds(leftPos + VIEW_X + VIEW_WIDTH - 38, topPos + VIEW_Y + VIEW_HEIGHT - 14, 36, 12).build());
        refresh();
    }

    @Override
    protected void refresh() {
        super.refresh();
        if (pour != null) {
            pour.visible = phase == Phase.MAKING && !pouring;
            pour.active = phase == Phase.MAKING && forming instanceof Pouring metal && metal.isMelted();
            tire.visible = phase == Phase.DRAWING;
            tire.setMessage(Component.translatable(withTire ? "gui.reikocars.wheels.without_tire" : "gui.reikocars.wheels.with_tire"));
        }
    }

    @Override
    public void removed() {
        super.removed();
        lastRim = design;
    }

    @Override
    protected void take(RimDesign design) {
        this.design = design;
    }

    @Nullable
    @Override
    protected RimDesign mine(@Nullable WheelDesign design) {
        return design instanceof RimDesign rim ? rim : null;
    }

    @Override
    protected boolean overPicture(double x, double y) {
        return x >= VIEW_X && x < VIEW_X + VIEW_WIDTH && y >= VIEW_Y && y < VIEW_Y + VIEW_HEIGHT;
    }

    // ---- drawing it up ----

    @Override
    protected void drawDrawing(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + VIEW_Y;
        sunken(graphics, x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT, 0xFF59616C, 0xFF23272D);
        graphics.enableScissor(x0, y0, x0 + VIEW_WIDTH, y0 + VIEW_HEIGHT);
        TireDesign on = withTire ? lastTire.withSize(design.size()) : null;
        wheel(graphics, design, on, x0 + VIEW_WIDTH / 2.0F, y0 + VIEW_HEIGHT / 2.0F, withTire ? 48.0F : 34.0F / design.size().rim(1.0F), sway(partialTick), 10.0F, -1);
        graphics.disableScissor();
        List<Component> stats = PartText.stats(part(design), Grade.STOCK);
        for (int i = 0; i < Math.min(3, stats.size()); i++) {
            graphics.drawString(font, fit(Component.literal(stats.get(i).getString()), VIEW_WIDTH + 4), x0, topPos + STATS_Y + i * 10, DIM, false);
        }
    }

    /** It turns from side to side, its outside always in sight; unless somebody's turning it. */
    private float sway(float partialTick) {
        float at = Mth.lerp(partialTick, yawBefore, yaw);
        return Mth.sin(at * Mth.DEG_TO_RAD) * 62.0F;
    }

    // ---- casting it ----

    @Override
    protected void started() {
        pouring = false;
        tip = 0.0F;
        keyed = 0;
        fillBefore = 0.0F;
        flowBefore = 0.0F;
        java.util.Arrays.fill(was, -1.0F);
        minecraft.getSoundManager().play(new WheelSound(ModSounds.WHEEL_BURNER.get(), place(), () -> !isGoing() ? -1.0 : pouring ? 0.0 : holding ? 0.8 : 0.15,
                () -> holding ? 1.0 : 0.8, () -> { }));
        minecraft.getSoundManager().play(new WheelSound(ModSounds.WHEEL_POUR.get(), place(), () -> !isGoing() ? -1.0 : 0.02 + 0.9 * metal().flow(),
                () -> 0.8 + 0.4 * metal().flow(), () -> { }));
        refresh();
    }

    private Pouring metal() {
        return (Pouring) forming;
    }

    private void pour() {
        if (phase == Phase.MAKING && !pouring && metal().isMelted()) {
            pouring = true;
            holding = false;
            tip = 0.0F;
            lastMouse = minecraft.mouseHandler.ypos(); // (it's only when that's moved that it tips)
            refresh();
        }
    }

    @Override
    protected int input() {
        if (!pouring) {
            return holding ? Pouring.BURN : Pouring.OFF;
        }
        return Pouring.TIP + Math.round(Mth.clamp(tip, 0.0F, 1.0F) * 100.0F);
    }

    @Override
    protected void containerTick() {
        if (phase == Phase.MAKING) {
            fillBefore = metal().done();
            flowBefore = metal().flow();
            if (pouring) {
                tip = keyed == 0 ? tip : Mth.clamp(tip + keyed * 0.05F, 0.0F, 1.0F);
            }
        }
        super.containerTick();
        if (phase == Phase.MAKING && pouring) {
            was[Mth.clamp(Math.round(metal().done() * 100.0F), 0, was.length - 1)] = metal().flow();
            pour.visible = false;
        } else if (phase == Phase.MAKING) {
            pour.active = metal().isMelted();
        }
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
        if (phase == Phase.MAKING) {
            if (way(key) != 0) {
                keyed = way(key);
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                pour();
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (way(key) == keyed) {
            keyed = 0;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    @Override
    protected void drawMaking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        Pouring metal = metal();
        int gx0 = x0 + 194;
        int gx1 = x1 - 12;
        int gy0 = y0 + 34;
        int gy1 = y0 + 132;
        if (phase == Phase.MAKING && pouring && keyed == 0) {
            double mouse = minecraft.mouseHandler.ypos();
            if (mouse != lastMouse) {
                double exact = mouse * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
                tip = (float) Mth.clamp((gy1 - exact) / (gy1 - gy0), 0.0, 1.0);
            }
            lastMouse = mouse;
        }
        float fill = phase == Phase.MAKING ? Mth.lerp(partialTick, fillBefore, metal.done()) : metal.done();
        float flow = phase == Phase.MAKING ? Mth.lerp(partialTick, flowBefore, metal.flow()) : metal.flow();
        drawHeat(graphics, x0 + 16, y0 + 26, 118, 1.5F);
        drawMold(graphics, x0 + 114, y0 + 98, fill, metal);
        drawLadle(graphics, x0 + 114, y0 + 98 - 56, flow, metal);
        drawPace(graphics, gx0, gy0, gx1, gy1, fill, flow, metal);
        if (phase != Phase.MAKING) {
            return;
        }
        boolean hot = metal.heat() > metal.high();
        boolean cold = metal.heat() < metal.low();
        String say = pouring ? metal.done() < 0.985F ? "pouring" : "stop" : !metal.isMelted() ? "melt" : cold ? "hotter" : hot ? "too_hot" : "ready";
        caption(graphics, Component.translatable("gui.reikocars.wheels.say." + say), x0, x1, y1, say.equals("ready") || say.equals("stop") ? GREEN : hot && !pouring ? RED : PALE);
    }

    /** The mold, cut open: sand, with the shape of the rim in it, and the metal rising in that. */
    private void drawMold(GuiGraphics graphics, int cx, int cy, float fill, Pouring metal) {
        int half = 52;
        for (int y = -half; y < half; y += 2) { // (its grains)
            for (int x = -half; x < half; x += 4) {
                int hash = (x * 374761393 + y * 668265263 ^ x * y * 1274126177) >>> 17 & 15;
                graphics.fill(cx + x, cy + y, cx + x + 4, cy + y + 2, 0xFF000000 | Ink.shade(0xC4A26A, 0.72F + hash * 0.012F));
            }
        }
        graphics.renderOutline(cx - half - 2, cy - half - 2, half * 2 + 4, half * 2 + 4, 0xFF4A4F58);
        graphics.renderOutline(cx - half - 1, cy - half - 1, half * 2 + 2, half * 2 + 2, 0xFF6C737E);
        graphics.fill(cx - 4, cy - half - 2, cx + 4, cy - 40, 0xFF1A1512);
        float radius = 42.0F;
        RimDesign bare = design.withAccent(DyeColor.WHITE);
        float tire = radius / (design.size().rim(WheelItemRenderer.ACROSS / 2.0F) / (WheelItemRenderer.ACROSS / 2.0F));
        graphics.flush();
        wheel(graphics, bare, null, cx, cy, tire, 0.0F, 0.0F, 0xFF2A221C);
        float up = Math.min(1.0F, fill);
        int top = Math.round(cy + radius - up * radius * 2.0F);
        if (fill > 0.0F) {
            int glow = glow(Math.max(0.95F, metal.heat()));
            graphics.enableScissor(cx - half, top, cx + half, cy + half);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 40.0F);
            wheel(graphics, bare, null, cx, cy, tire, 0.0F, 0.0F, glow);
            graphics.pose().popPose();
            graphics.disableScissor();
            if (fill > 1.0F) {
                graphics.fill(cx - 4, Math.round(cy - 42 - (fill - 1.0F) * 80.0F), cx + 4, cy - 40, glow);
            }
            if (metal.flow() > 0.01F) {
                float wide = 1.0F + 3.0F * metal.flow();
                graphics.pose().pushPose();
                graphics.pose().translate(0.0F, 0.0F, 200.0F);
                graphics.drawManaged(() -> Ink.patch(graphics, cx - wide, cy - half - 6, cx + wide, cy - half - 6, cx + wide * 0.8F, top + 2, cx - wide * 0.8F, top + 2, glow));
                graphics.pose().popPose();
            }
        }
        // The line it's to be filled to.
        graphics.fill(cx - half - 6, cy - 42, cx - half + 4, cy - 41, GREEN);
        graphics.fill(cx + half - 4, cy - 42, cx + half + 6, cy - 41, GREEN);
    }

    /** The ladle, tipping over the mold's mouth. */
    private void drawLadle(GuiGraphics graphics, int cx, int y, float flow, Pouring metal) {
        float lean = (pouring || phase != Phase.MAKING ? 0.35F : 0.0F) + flow * 0.9F;
        graphics.pose().pushPose();
        graphics.pose().translate(cx + 2.0F, y - 8.0F, 220.0F);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotation(-lean));
        int glow = glow(metal.heat());
        graphics.drawManaged(() -> {
            // Its lip's where it turns about.
            Ink.patch(graphics, 0.0F, 0.0F, 34.0F, 0.0F, 30.0F, 24.0F, 7.0F, 24.0F, 0xFF3A3F47);
            Ink.patch(graphics, 2.5F, 1.5F, 31.5F, 1.5F, 28.5F, 21.5F, 8.5F, 21.5F, 0xFF16181B);
            float left = 1.0F - 0.75F * Math.min(1.0F, metal.done());
            Ink.patch(graphics, 2.5F + 6.0F * (1.0F - left), 21.5F - 18.0F * left, 31.5F - 3.0F * (1.0F - left), 21.5F - 18.0F * left, 28.5F, 21.5F, 8.5F, 21.5F, glow);
            Ink.line(graphics, 33.0F, 6.0F, 58.0F, 2.0F, 3.0F, 0xFF5A606A);
            Ink.patch(graphics, -3.0F, -1.0F, 3.0F, -1.0F, 6.0F, 3.0F, 1.0F, 3.0F, 0xFF4B515B);
            if (phase == Phase.MAKING && !pouring && holding) {
                for (int i = 0; i < 5; i++) { // (and the burner under it)
                    float h = 9.0F + 5.0F * Mth.sin((net.minecraft.Util.getMillis() % 100000L) * 0.02F + i * 1.7F);
                    Ink.patch(graphics, 8.0F + i * 4.4F, 34.0F, 12.0F + i * 4.4F, 34.0F, 10.2F + i * 4.4F, 34.0F - h, 9.8F + i * 4.4F, 34.0F - h, i % 2 == 0 ? 0xFFFF9A2E : 0xFF6FB4FF);
                }
            }
        });
        graphics.pose().popPose();
    }

    /** How fast to pour, from empty on the left to full on the right, and how fast it's been. */
    private void drawPace(GuiGraphics graphics, int x0, int y0, int x1, int y1, float fill, float flow, Pouring metal) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF0B0C0E);
        graphics.fill(x0, y0, x1, y1, 0xFF20242A);
        int wide = x1 - x0;
        int tall = y1 - y0;
        for (int x = 0; x < wide; x++) {
            float at = (x + 0.5F) / wide * FULL;
            if (at > 1.0F) {
                graphics.fill(x0 + x, y0, x0 + x + 1, y1, 0xFF3A2422);
                continue;
            }
            float want = metal.wants(at);
            int a = y1 - Math.round((want + Pouring.EASY) * tall);
            int b = y1 - Math.round((want - Pouring.EASY) * tall);
            graphics.fill(x0 + x, Math.max(y0, a), x0 + x + 1, Math.min(y1, b), pouring || phase != Phase.MAKING ? 0xFF3B7A4C : 0xFF2F5039);
        }
        for (int i = 0; i < was.length; i++) {
            if (was[i] >= 0.0F && i / 100.0F <= FULL) {
                int x = x0 + Math.round(i / 100.0F / FULL * wide);
                int y = y1 - Math.round(was[i] * tall);
                boolean right = i >= 100 || Math.abs(was[i] - metal.wants(i / 100.0F)) <= Pouring.EASY;
                graphics.fill(x - 1, y - 1, x + 1, y + 1, right ? 0xFFFFE9B0 : RED);
            }
        }
        int full = x0 + Math.round(wide / FULL);
        graphics.fill(full, y0, full + 1, y1, GREEN);
        int x = x0 + Math.round(Math.min(fill, FULL) / FULL * wide);
        graphics.fill(x, y0, x + 1, y1, 0x60FFFFFF);
        if (pouring && phase == Phase.MAKING) {
            int y = y1 - Math.round(flow * tall);
            graphics.fill(x - 3, y - 3, x + 4, y + 4, 0xFF101010);
            graphics.fill(x - 2, y - 2, x + 3, y + 3, glow(1.15F));
            int to = y1 - Math.round(tip * tall);
            graphics.fill(x1 - 5, to, x1 + 3, to + 1, 0xFFFFFFFF);
        }
        Component name = Component.translatable("gui.reikocars.wheels.pace");
        graphics.drawString(font, name, x0 + (wide - font.width(name)) / 2, y0 - 12, MUTED_ON_DARK, false);
        Component much = Component.translatable("gui.reikocars.wheels.full", Math.min(112, Math.round(fill * 100.0F)));
        graphics.drawString(font, much, x0 + (wide - font.width(much)) / 2, y1 + 5, fill > 1.03F ? RED : PALE, false);
    }

    /** For pictures of it. */
    public void show(RimDesign rim) {
        take(rim);
    }
}
