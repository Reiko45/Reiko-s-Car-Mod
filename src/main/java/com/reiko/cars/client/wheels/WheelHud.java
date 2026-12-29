package com.reiko.cars.client.wheels;

import com.reiko.cars.client.custom.HandTools;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wheels.Balance;
import com.reiko.cars.wheels.BalancerBlockEntity;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wheels.Size;
import com.reiko.cars.wheels.TireMachineBlockEntity;
import com.reiko.cars.wheels.WheelStandBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;

/** Looking at a Tire Machine or a Wheel Balancer: what's on it and what to do next, beside the crosshair, with a gauge or a dial on its other side. */
public final class WheelHud {
    private static final int GRAY = 0xFFA8B0BA;
    private static final int WIDEST = 168;
    /** How long the air gauge is, and what it goes up to. */
    private static final int WIDE = 100;
    private static final float MOST = 60.0F;

    private WheelHud() {
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("wheels.reikocars.hud." + key, with);
    }

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.options.hideGui || minecraft.screen != null || player.isPassenger()
                || !(minecraft.hitResult instanceof BlockHitResult hit) || !(minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof WheelStandBlockEntity stand)) {
            return;
        }
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        List<HandTools.Line> lines = new ArrayList<>();
        int widest = Math.min(WIDEST, graphics.guiWidth() / 2 - 26);
        int color = stand instanceof TireMachineBlockEntity machine ? machine(graphics, minecraft.font, lines, widest, machine, partialTick)
                : balancer(graphics, minecraft.font, lines, widest, (BalancerBlockEntity) stand, player, partialTick);
        // (Clear of what's written over the hotbar.)
        int down = Math.min(0, graphics.guiHeight() - 76 - (graphics.guiHeight() / 2 - 14 + lines.size() * 10 + 7));
        HandTools.drawLines(graphics, minecraft.font, lines, down, color);
    }

    private static int machine(GuiGraphics graphics, Font font, List<HandTools.Line> lines, int widest, TireMachineBlockEntity machine, float partialTick) {
        TireMachineBlockEntity.Stage stage = machine.stage();
        CustomPart rim = CustomPartItem.of(machine.rim());
        HandTools.add(lines, font, widest, stage == TireMachineBlockEntity.Stage.EMPTY ? machine.getBlockState().getBlock().getName() : machine.rim().getHoverName(), 0xFFFFFFFF);
        int percent = Math.round(machine.work(partialTick) * 100.0F);
        int color = HandTools.GOOD;
        switch (stage) {
            case EMPTY -> {
                HandTools.add(lines, font, widest, say("empty_machine"), HandTools.GOOD);
                HandTools.add(lines, font, widest, say("empty_machine.also"), GRAY);
                return color;
            }
            case RIM -> HandTools.add(lines, font, widest, say("rim", rim == null ? "" : Size.of(rim).displayName()), HandTools.GOOD);
            case LOOSE -> {
                HandTools.add(lines, font, widest, machine.tire().getHoverName(), GRAY);
                HandTools.add(lines, font, widest, percent > 0 ? say("over.now", percent) : say("over"), HandTools.GOOD);
                bar(graphics, machine.work(partialTick));
            }
            case SEATING -> {
                HandTools.add(lines, font, widest, machine.tire().getHoverName(), GRAY);
                float psi = machine.psi(partialTick);
                boolean much = psi > TireMachineBlockEntity.HIGH;
                color = much ? HandTools.BAD : HandTools.GOOD;
                HandTools.add(lines, font, widest, much ? say(machine.isBeingFilled() ? "too_much" : "letting_out") : say("air"), color);
                HandTools.add(lines, font, widest, say("beads", machine.popped()), GRAY);
                gauge(graphics, font, psi);
                return color;
            }
            case WHEEL -> {
                boolean apart = percent > 0;
                boolean good = Mounting.grams(machine.rim()) <= Balance.GOOD;
                HandTools.add(lines, font, widest, apart ? say("apart.now", percent) : say(good ? "wheel_good" : "wheel"), HandTools.GOOD);
                if (apart) {
                    bar(graphics, machine.work(partialTick));
                } else {
                    HandTools.add(lines, font, widest, say("wheel.apart"), GRAY);
                }
            }
        }
        HandTools.add(lines, font, widest, say("take"), GRAY);
        return color;
    }

    private static int balancer(GuiGraphics graphics, Font font, List<HandTools.Line> lines, int widest, BalancerBlockEntity balancer, LocalPlayer player, float partialTick) {
        if (balancer.wheel().isEmpty()) {
            HandTools.add(lines, font, widest, balancer.getBlockState().getBlock().getName(), 0xFFFFFFFF);
            HandTools.add(lines, font, widest, say("empty_balancer"), HandTools.GOOD);
            HandTools.add(lines, font, widest, say("empty_balancer.also"), GRAY);
            return HandTools.GOOD;
        }
        HandTools.add(lines, font, widest, balancer.wheel().getHoverName(), 0xFFFFFFFF);
        int color = HandTools.GOOD;
        if (balancer.isSpinning()) {
            HandTools.add(lines, font, widest, say("spinning"), GRAY);
            return color;
        }
        int out = balancer.reading();
        if (!balancer.isKnown()) {
            HandTools.add(lines, font, widest, say("spin"), HandTools.GOOD);
        } else if (out <= Balance.GOOD) {
            HandTools.add(lines, font, widest, say("good", out), HandTools.GOOD);
            HandTools.add(lines, font, widest, say("good.also"), GRAY);
        } else {
            boolean there = balancer.isLinedUp();
            color = there ? HandTools.GOOD : HandTools.LOOSE;
            HandTools.add(lines, font, widest, say("out", out), HandTools.LOOSE);
            int wants = Mth.ceil((float) out / BalancerBlockEntity.CLIP);
            HandTools.add(lines, font, widest, !there ? say("turn") : say(player.getMainHandItem().is(ModItems.WHEEL_WEIGHTS.get()) ? "clip" : "clip_none", wants), color);
            dial(graphics, font, balancer, partialTick);
        }
        HandTools.add(lines, font, widest, say("take"), GRAY);
        return color;
    }

    // ---- on the left of the crosshair ----

    private static void bar(GuiGraphics graphics, float done) {
        int x = graphics.guiWidth() / 2 - WIDE - 16;
        int y = graphics.guiHeight() / 2 - 2;
        graphics.fill(x - 1, y - 1, x + WIDE + 1, y + 5, 0xB0101216);
        graphics.fill(x, y, x + Math.round(WIDE * Mth.clamp(done, 0.0F, 1.0F)), y + 4, HandTools.LOOSE);
    }

    /** How much air there is, with a green stretch where there's enough. */
    private static void gauge(GuiGraphics graphics, Font font, float psi) {
        int x = graphics.guiWidth() / 2 - WIDE - 16;
        int y = graphics.guiHeight() / 2 - 8;
        graphics.fill(x - 3, y - 3, x + WIDE + 3, y + 22, 0xC0101216);
        for (int i = 0; i < WIDE; i++) {
            float at = (i + 0.5F) / WIDE * MOST;
            int color = at >= TireMachineBlockEntity.BURSTS ? 0xFFB3261E : at > TireMachineBlockEntity.HIGH ? 0xFFC98A2B : at >= TireMachineBlockEntity.LOW ? 0xFF3FB765 : 0xFF3A4654;
            graphics.fill(x + i, y, x + i + 1, y + 6, color);
        }
        int at = x + Math.round(Mth.clamp(psi / MOST, 0.0F, 1.0F) * WIDE);
        graphics.fill(at - 1, y - 2, at + 1, y + 8, 0xFFFFFFFF);
        graphics.drawCenteredString(font, say("psi", Math.round(psi)), x + WIDE / 2, y + 11, 0xFFE6EAEE);
    }

    /** The wheel from the front, with its light side marked, and the top, where that has to get to. */
    private static void dial(GuiGraphics graphics, Font font, BalancerBlockEntity balancer, float partialTick) {
        float cx = graphics.guiWidth() / 2.0F - 50.0F;
        float cy = graphics.guiHeight() / 2.0F;
        float turning = Mth.wrapDegrees(balancer.angle(partialTick) - balancer.angle(1.0F));
        float a = (balancer.off() + turning) * Mth.DEG_TO_RAD;
        int color = balancer.isLinedUp() ? HandTools.GOOD : HandTools.LOOSE;
        graphics.drawManaged(() -> {
            ring(graphics, cx, cy, 0.0F, 28.0F, 0xC0101216);
            ring(graphics, cx, cy, 17.0F, 22.0F, 0xFF4A5561);
            Ink.patch(graphics, cx - 5.0F, cy - 31.0F, cx + 5.0F, cy - 31.0F, cx, cy - 24.0F, cx, cy - 24.0F, color);
            float x = cx + Mth.sin(a) * 19.5F;
            float y = cy - Mth.cos(a) * 19.5F;
            ring(graphics, x, y, 0.0F, 4.6F, 0xFF101216);
            ring(graphics, x, y, 0.0F, 3.6F, color);
        });
        graphics.drawCenteredString(font, Component.translatable("display.reikocars.wheel_balancer.grams", balancer.reading()), Math.round(cx), Math.round(cy) - 4, 0xFFE6EAEE);
    }

    private static void ring(GuiGraphics graphics, float cx, float cy, float in, float out, int color) {
        int sides = 20;
        for (int i = 0; i < sides; i++) {
            float a = Mth.TWO_PI * i / sides;
            float b = Mth.TWO_PI * (i + 1) / sides;
            Ink.patch(graphics, cx + Mth.sin(a) * in, cy - Mth.cos(a) * in, cx + Mth.sin(a) * out, cy - Mth.cos(a) * out, cx + Mth.sin(b) * out, cy - Mth.cos(b) * out,
                    cx + Mth.sin(b) * in, cy - Mth.cos(b) * in, color);
        }
    }
}
