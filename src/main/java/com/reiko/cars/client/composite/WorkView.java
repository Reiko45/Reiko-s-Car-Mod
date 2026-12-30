package com.reiko.cars.client.composite;

import com.reiko.cars.composite.Baking;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.CompositeMenu.Work;
import com.reiko.cars.composite.HandJob;
import com.reiko.cars.composite.Mold;
import com.reiko.cars.composite.Rolling;
import com.reiko.cars.composite.Trimming;
import com.reiko.cars.custom.Fitted;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** How one of the jobs at the Layup Table or the Autoclave looks while somebody's at it, and what their hands are doing. */
abstract class WorkView {
    final CompositeScreen screen;

    WorkView(CompositeScreen screen) {
        this.screen = screen;
    }

    static WorkView of(CompositeScreen screen, Work work, HandJob job, ItemStack stack, Composite plan, @Nullable Fitted outcome) {
        if (job instanceof Rolling rolling) {
            return new RollingView(screen, rolling, work == Work.MOLD ? Composite.FIBERGLASS : plan, work == Work.MOLD);
        }
        Mold mold = Mold.of(stack);
        return job instanceof Baking baking ? new BakingView(screen, baking, outcome) : new TrimmingView(screen, (Trimming) job, mold, outcome);
    }

    void started() {
    }

    /** What whoever's at it is doing this tick. */
    abstract int input();

    /** That's been done. */
    void stepped() {
    }

    /** What the button there is for it says, if there is one. */
    @Nullable
    Component button() {
        return null;
    }

    boolean canPress() {
        return false;
    }

    abstract void draw(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1);

    /** Where on the screen a place on the work is. (For showing it off.) */
    double[] onScreen(double x, double y) {
        return new double[] {x, y};
    }

    /** Lets go of its pictures. */
    void close() {
    }

    static Component text(String key, Object... with) {
        return Component.translatable("gui.reikocars.composite." + key, with);
    }

    static int mix(float how, int from, int to) {
        return FastColor.ARGB32.lerp(Mth.clamp(how, 0.0F, 1.0F), from, to);
    }

    /** A bar that's {@code much} full, 0 to 1. */
    static void bar(GuiGraphics graphics, int x0, int y0, int x1, int y1, float much, int color) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF0B0C0E);
        graphics.fill(x0, y0, x1, y1, 0xFF2A2E35);
        graphics.fill(x0, y0, x0 + Math.round((x1 - x0) * Mth.clamp(much, 0.0F, 1.0F)), y1, color);
    }
}
