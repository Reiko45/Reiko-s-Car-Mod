package com.reiko.cars.client.plating;

import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.network.PlatingPayload;
import com.reiko.cars.plating.Dipping;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.Plating.Bath;
import com.reiko.cars.plating.Plating.Metal;
import com.reiko.cars.plating.Plating.Sheen;
import com.reiko.cars.plating.PlatingMenu;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** The Plating Tank's screen: a metal to pick, and one for the edges; then the part in its baths, with a needle to be kept where it belongs. */
public final class TankScreen extends PlatingScreen {
    private static final int LINE = 14;
    private static Metal metal = Metal.CHROME;
    private static Sheen sheen = Sheen.MIRROR;
    @Nullable
    private static Metal edges;

    private Button strip;
    private Button lift;
    private boolean lifting;
    private float currentBefore;
    private float coatBefore;
    private float dip;
    private float dipBefore;
    private int bathBefore;

    TankScreen(PlatingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        row("sheen", () -> sheen.displayName(), by -> sheen = next(Sheen.values(), sheen, by), () -> true);
        row("edges", () -> edges() == null ? Component.translatable("gui.reikocars.plating.none") : edges().displayName(), by -> {
            Metal[] all = Metal.values();
            int now = edges() == null ? 0 : edges().ordinal(); // (where Polished would be stands for none)
            do {
                now = Math.floorMod(now + by, all.length);
            } while (all[now] == metal && metal != Metal.POLISHED);
            edges = now == 0 ? null : all[now];
        }, () -> true);
    }

    /** What the edges are to be done in, if that's any different from the rest. */
    @Nullable
    private static Metal edges() {
        return edges == metal ? null : edges;
    }

    @Override
    protected Plating wanted() {
        return new Plating(metal, sheen, 100, 100, edges(), null);
    }

    private Dipping dipping() {
        return (Dipping) forming;
    }

    @Override
    protected void init() {
        super.init();
        strip = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.plating.strip"), button -> {
            PacketDistributor.sendToServer(new PlatingPayload(PlatingPayload.STRIP, slot, 0, Plating.POLISHED, new byte[0]));
            showFeedback(Component.translatable("gui.reikocars.plating.stripped"), true);
        }).bounds(leftPos + WIDTH - 88, topPos + BUTTONS_Y, 80, 18).build());
        strip.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.plating.strip.hint")));
        lift = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.plating.lift"), button -> lifting = true).bounds(leftPos + 8, topPos + BUTTONS_Y, 120, 18).build());
        refresh();
    }

    @Override
    protected void refresh() {
        super.refresh();
        if (lift != null) {
            strip.visible = phase == Phase.PICKING;
            strip.active = menu.carried(slot).has(ModDataComponents.PLATING.get());
            lift.visible = phase == Phase.WORKING;
        }
    }

    @Override
    protected void started() {
        lifting = false;
        currentBefore = coatBefore = dip = dipBefore = 0.0F;
        bathBefore = 0;
        minecraft.getSoundManager().play(new WheelSound(ModSounds.PLATING_BATH.get(), place(), () -> !isGoing() ? -1.0 : 0.12 + 0.8 * dipping().heat(),
                () -> 0.8 + 0.4 * dipping().heat(), () -> { }));
    }

    @Override
    protected int input() {
        Dipping dipping = dipping();
        currentBefore = dipping.heat();
        coatBefore = dipping.done();
        dipBefore = dip;
        dip = Mth.approach(dip, dipping.rinsing() > 0 ? 0.0F : 1.0F, 0.12F);
        if (dipping.bath() != bathBefore || lifting && dipping.rinsing() == 0 && dipping.done() > 0.05F) {
            minecraft.player.playSound(SoundEvents.GENERIC_SPLASH, 0.18F, 1.4F);
            bathBefore = dipping.bath();
        }
        int input = lifting ? Dipping.LIFT : holding ? Dipping.UP : Dipping.DOWN;
        lifting = false;
        return input;
    }

    // ---- picking ----

    private int metalAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - LEFT;
        int i = Mth.floor((mouseY - topPos - TOP) / LINE);
        return phase != Phase.PICKING || x < 0 || x >= LEFT_WIDTH || i < 0 || i >= Metal.values().length ? -1 : i;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int picked = metalAt(mouseX, mouseY);
        if (picked >= 0 && button == 0) {
            metal = Metal.values()[picked];
            click();
            refresh();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.WORKING && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            lifting = true;
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    /** Which metal, what sheen and which edges. (For showing it off.) */
    public static void choose(Metal metal, Sheen sheen, @Nullable Metal edges) {
        TankScreen.metal = metal;
        TankScreen.sheen = sheen;
        TankScreen.edges = edges;
    }

    /** Lifts it out. */
    public void lift() {
        lifting = true;
    }

    @Override
    protected void drawPicking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int hovered = metalAt(mouseX, mouseY);
        int x = leftPos + LEFT;
        Metal[] all = Metal.values();
        for (int i = 0; i < all.length; i++) {
            int y = topPos + TOP + i * LINE;
            boolean mine = all[i] == metal;
            graphics.fill(x, y, x + LEFT_WIDTH, y + LINE - 1, mine ? 0xFF202020 : 0xFF6A7078);
            graphics.fill(x + 1, y + 1, x + LEFT_WIDTH - 1, y + LINE - 2, mine ? 0xFFF4E3A1 : i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            swatch(graphics, x + 2, y + 2, 20, LINE - 5, all[i].rgb);
            graphics.drawString(font, fit(all[i] == Metal.POLISHED ? Component.translatable("gui.reikocars.plating.bare") : all[i].displayName(), LEFT_WIDTH - 28), x + 26, y + 3, 0xFF202020, false);
        }
        int rx = leftPos + ROWS_X;
        int y = topPos + TOP + rows.size() * ROW + 4;
        List<Bath> baths = metal == Metal.POLISHED && edges() == null ? List.of() : new Dipping(metal, edges()).baths();
        y = write(graphics, Component.translatable(baths.isEmpty() ? "gui.reikocars.plating.no_baths" : "gui.reikocars.plating.baths"), rx, y, 112, LABEL_COLOR) + 2;
        for (int i = 0; i < baths.size(); i++) {
            graphics.fill(rx, y, rx + 9, y + 9, 0xFF202020);
            graphics.fill(rx + 1, y + 1, rx + 8, y + 8, 0xFF000000 | baths.get(i).rgb);
            boolean last = edges() != null && i == baths.size() - 1;
            graphics.drawString(font, fit(last ? Component.translatable("gui.reikocars.plating.bath_edges", baths.get(i).displayName()) : baths.get(i).displayName(), 98), rx + 13, y + 1, DIM, false);
            y += 11;
        }
    }

    /** A bit of {@code rgb} metal, with the sky and the ground in it. */
    static void swatch(GuiGraphics graphics, int x, int y, int width, int height, int rgb) {
        int middle = y + height * 5 / 9;
        graphics.fillGradient(x, y, x + width, middle, mix(0.15F, rgb, 0x7F9CC4), mix(0.75F, rgb, 0xFFFFFF));
        graphics.fillGradient(x, middle, x + width, y + height, mix(0.72F, rgb, 0x101010), mix(0.2F, rgb, 0x6A5A48));
    }

    // ---- plating ----

    @Override
    protected void drawWorking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        Dipping dipping = dipping();
        Bath bath = dipping.baths().get(dipping.bath());
        float coat = Mth.lerp(partialTick, coatBefore, dipping.done());
        coat = dipping.done() < coatBefore ? dipping.done() : coat;
        float time = dipping.steps() + partialTick;
        int tx0 = x0 + 46;
        int tx1 = x1 - 12;
        int ty0 = y0 + 30;
        int ty1 = y1 - 40;

        // The tank, and what's in it.
        graphics.fill(tx0 - 4, ty0 - 6, tx1 + 4, ty1 + 4, 0xFF4A4F58);
        graphics.fill(tx0 - 3, ty0 - 5, tx1 + 3, ty1 + 3, 0xFF6C727C);
        graphics.fill(tx0, ty0 - 6, tx1, ty1, 0xFF1B1E23);
        graphics.fillGradient(tx0, ty0, tx1, ty1, mix(0.2F, bath.rgb, 0xFFFFFF), mix(0.6F, bath.rgb, 0x000000));

        // The part, on its hooks.
        float down = Mth.lerp(partialTick, dipBefore, dip);
        float cy = Mth.lerp(down, y0 + 38.0F, (ty0 + ty1) / 2.0F + 2.0F);
        int cx = (tx0 + tx1) / 2;
        int bar = Math.round(cy) - 32;
        graphics.fill(cx - 60, bar, cx - 58, Math.round(cy), 0xFFB87333);
        graphics.fill(cx + 58, bar, cx + 60, Math.round(cy), 0xFFB87333);
        graphics.fill(cx - 70, bar - 3, cx + 70, bar, 0xFFD18A4A);
        PartPreview.draw(graphics, fitted(working, phase == Phase.DONE ? finished() : now(coat)), cx, cy, 150.0F, 50.0F, -62.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 250.0F);
        graphics.fillGradient(tx0, ty0, tx1, ty1, 0x38000000 | bath.rgb, 0x90000000 | bath.rgb);
        float current = Mth.lerp(partialTick, currentBefore, dipping.heat());
        int bubbles = phase == Phase.WORKING && dipping.rinsing() == 0 ? Math.round(4 + current * 40) : 0;
        for (int i = 0; i < bubbles; i++) {
            float up = (time * (0.012F + 0.006F * (i % 5)) + i * 0.377F) % 1.0F;
            int bx = cx - 75 + (i * 67) % 150 + Math.round(2 * Mth.sin(time * 0.2F + i));
            int by = Math.round(Mth.lerp(up, ty1 - 6, ty0 + 1));
            int size = i % 4 == 0 ? 2 : 1;
            graphics.fill(bx, by, bx + size, by + size, 0xB0FFFFFF);
        }
        graphics.fill(tx0, ty0, tx1, ty0 + 1, 0x80FFFFFF);

        // How thick the coat is, with where that's enough.
        int gx = x0 + 12;
        int gh = y1 - 22 - (y0 + 12);
        graphics.fill(gx - 2, y0 + 10, gx + 14, y0 + 14 + gh, 0xFF0B0C0E);
        int from = y0 + 12 + gh - Math.round(gh * Dipping.TOO_MUCH / 1.4F);
        int to = y0 + 12 + gh - Math.round(gh * Dipping.ENOUGH / 1.4F);
        graphics.fill(gx, from, gx + 12, to, 0x8040A060);
        int high = Math.round(gh * Math.min(1.0F, coat / 1.4F));
        graphics.fillGradient(gx + 2, y0 + 12 + gh - high, gx + 10, y0 + 12 + gh, mix(0.35F, metalOf(dipping).rgb, 0xFFFFFF), mix(0.35F, metalOf(dipping).rgb, 0x000000));
        graphics.fill(gx, from, gx + 12, from + 1, GREEN);
        graphics.fill(gx, to, gx + 12, to + 1, GREEN);
        graphics.drawString(font, Component.translatable("gui.reikocars.plating.coat"), gx + 18, y0 + 10, MUTED, false);
        Component where = Component.translatable("gui.reikocars.plating.which", bath.displayName(), dipping.bath() + 1, dipping.baths().size());
        graphics.drawString(font, where, tx1 - font.width(where), y0 + 10, PALE, false);

        // The current.
        int nx = tx0;
        int nw = tx1 - tx0;
        int ny = y1 - 30;
        graphics.fill(nx - 2, ny - 2, nx + nw + 2, ny + 14, 0xFF0B0C0E);
        graphics.fillGradient(nx, ny, nx + nw, ny + 12, 0xFF2B2F37, 0xFF1C1F25);
        if (phase == Phase.WORKING && dipping.rinsing() == 0) {
            int low = nx + Math.round(nw * dipping.low());
            int top = nx + Math.round(nw * dipping.high());
            graphics.fill(low, ny, top, ny + 12, 0xFF2F7D4F);
            graphics.fill(low, ny, low + 1, ny + 12, GREEN);
            graphics.fill(top - 1, ny, top, ny + 12, GREEN);
        }
        for (int i = 0; i <= 20; i++) {
            int x = nx + Math.round(nw * i / 20.0F);
            graphics.fill(x, ny + (i % 5 == 0 ? 6 : 9), x + 1, ny + 12, 0x60FFFFFF);
        }
        int needle = nx + Math.round((nw - 2) * current);
        boolean right = current >= dipping.low() && current <= dipping.high();
        graphics.fill(needle - 1, ny - 3, needle + 2, ny + 15, 0xFF000000);
        graphics.fill(needle, ny - 3, needle + 1, ny + 15, right || dipping.rinsing() > 0 ? 0xFFFFFFFF : current > dipping.high() ? RED : AMBER);
        graphics.pose().popPose();

        String what = phase != Phase.WORKING ? "done" : dipping.rinsing() > 0 ? "rinse" : coat > Dipping.TOO_MUCH ? "late" : dipping.isReady() ? "ready" : right ? "good" : current > dipping.high() ? "much" : "little";
        say(graphics, Component.translatable("gui.reikocars.plating.dipping." + what), (x0 + x1) / 2, y1 - 11,
                what.equals("ready") ? GREEN : what.equals("much") || what.equals("late") ? RED : what.equals("little") ? AMBER : PALE);
    }

    /** What the coat that's settling on it is, as metal. */
    private Metal metalOf(Dipping dipping) {
        if (dipping.bath() == wanted.metal().baths.size() - 1) {
            return wanted.metal();
        }
        return dipping.bath() >= wanted.metal().baths.size() ? wanted.edges() : dipping.baths().get(dipping.bath()) == Bath.COPPER ? Metal.COPPER : Metal.NICKEL;
    }

    /** What it looks like, with this much of the coat it's getting now. */
    private Plating now(float coat) {
        Plating before = PlatingMenu.after(menu.shop, working, new Plating(Metal.POLISHED, Sheen.MIRROR, 100, 0, null, null), 0);
        Dipping dipping = dipping();
        int bath = dipping.bath();
        if (bath >= wanted.metal().baths.size()) { // (the edges come last)
            return PlatingMenu.after(menu.shop, working, wanted.withEdges(coat > 0.5F ? wanted.edges() : null), 97);
        }
        if (coat < 0.12F && bath == 0) {
            return before;
        }
        Metal on = coat < 0.12F ? bath == 1 ? Metal.COPPER : Metal.NICKEL : metalOf(dipping);
        boolean last = on == wanted.metal();
        return before.withMetal(on, last ? wanted.sheen() : Sheen.SATIN, Math.round(20 + 77 * Math.min(1.0F, coat < 0.12F ? 1.0F : coat)));
    }
}
