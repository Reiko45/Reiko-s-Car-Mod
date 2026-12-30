package com.reiko.cars.client.care;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.care.Care;
import com.reiko.cars.care.Care.Product;
import com.reiko.cars.care.CareHands;
import com.reiko.cars.care.CareToolItem;
import com.reiko.cars.care.Detailing;
import com.reiko.cars.care.Detailing.Does;
import com.reiko.cars.care.Detailing.Job;
import com.reiko.cars.care.Skin;
import com.reiko.cars.client.custom.HandTools;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * With something for looking after paint in hand: beside the crosshair, what the paint there is like and what's to be done; and on the
 * other side a map of the whole car, laid out flat with its nose to the left, that fills in as the work gets done.
 */
public final class CareHud {
    private static final int GRAY = 0xFFA8B0BA;
    private static final int BARE = 0xFF343A43;
    private static final int GRIT = 0xFF6B5138;
    private static final int CLEAN = 0xFF5BE37D;
    private static final int DULL = 0xFF555C66;
    private static final int SHINY = 0xFFD8F4FF;
    private static final int WET = 0xFFE8A53C;
    private static final int READY = 0xFFFFF3B8;
    private static final int LATE = 0xFFE2503C;
    /** How big a patch is on the map. */
    private static final int WIDE = 11;
    private static final int HIGH = 7;

    /** Off for pictures. */
    public static boolean shown = true;

    @Nullable
    private static Job job;
    /** How far a hand's gone round and round. */
    private static float round;
    private static float roundO;

    private CareHud() {
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        ItemStack held = player == null ? ItemStack.EMPTY : player.getMainHandItem();
        job = minecraft.level != null && held.getItem() instanceof CareToolItem ? Detailing.job(player, held) : null;
        roundO = round;
        CareHands hands = player == null ? null : CareHands.of(player);
        if (hands != null && CareHands.working(player) != null) {
            round += (float) hands.rub() * 9.0F;
        }
    }

    /** What they're pointing at, or null. */
    @Nullable
    static Job aimed() {
        return job;
    }

    private static Component text(String key, Object... with) {
        return Component.translatable("care.reikocars.hud." + key, with);
    }

    // ---------------------------------------------------------------- the panel

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Job at = job;
        if (player == null || !shown || minecraft.options.hideGui || minecraft.screen != null || at == null || at.car().isRemoved() || !(player.getMainHandItem().getItem() instanceof CareToolItem tool)) {
            return;
        }
        Font font = minecraft.font;
        List<HandTools.Line> lines = new ArrayList<>();
        int widest = Math.min(150, graphics.guiWidth() / 2 - 24);
        CarEntity car = at.car();
        Skin skin = Skin.of(car);
        HandTools.add(lines, font, widest, car.kindName(), 0xFFFFFFFF);
        if (at.patch() < 0 || skin == null) {
            HandTools.add(lines, font, widest, at.no() == null ? Component.empty() : at.no(), HandTools.LOOSE);
            HandTools.drawLines(graphics, font, lines, 0, HandTools.LOOSE);
            if (skin != null) {
                map(graphics, at, skin, tool.does, player);
            }
            return;
        }
        Care care = car.care();
        int patch = at.patch();
        long now = car.level().getGameTime();
        HandTools.add(lines, font, widest, text("clay", percent(care.clay(patch))), care.clay(patch) >= Detailing.DONE ? HandTools.GOOD : GRAY);
        PaintFinish finish = Paint.finish(Detailing.paint(car, skin, patch));
        if (finish != PaintFinish.MATTE && !finish.isMetal()) {
            HandTools.add(lines, font, widest, text("gloss", percent(care.gloss(patch))), care.gloss(patch) >= Detailing.DONE ? HandTools.GOOD : GRAY);
        }
        Product film = care.filmOf(patch);
        if (film != null) {
            int age = care.age(patch, now);
            boolean ready = age >= film.ready();
            boolean late = age > film.late();
            HandTools.add(lines, font, widest, late ? text("late") : !ready ? text("dries." + film.id(), (film.ready() - age + 19) / 20)
                    : film == Product.WAX ? text("ready") : text("ready_for", (film.late() - age + 19) / 20), late ? HandTools.BAD : ready ? HandTools.GOOD : HandTools.LOOSE);
        } else if (care.coatOf(patch) != null) {
            HandTools.add(lines, font, widest, text("coat", care.coatOf(patch).displayName(), percent(care.coat(patch))), HandTools.GOOD);
        } else if (tool.does.puts() != null) {
            float good = Detailing.quality(care, finish, patch, tool.does.puts());
            HandTools.add(lines, font, widest, text("would_be", percent(good)), good >= 0.9F ? HandTools.GOOD : HandTools.LOOSE);
        }
        if (at.no() != null) {
            HandTools.add(lines, font, widest, at.no(), HandTools.LOOSE);
        } else {
            CareHands hands = CareHands.working(player) == null ? null : CareHands.of(player);
            boolean polishes = hands != null && tool.does == Does.POLISH;
            Component way = polishes && hands.rub() < Detailing.STANDS_STILL ? text("keep_moving") : polishes && hands.rub() > Detailing.TOO_FAST + 0.03 ? text("slower")
                    : hands != null && Detailing.works(tool.does, hands.rub()) < 0.3F ? text("rub") : text("does." + tool.does.id());
            HandTools.add(lines, font, widest, way, polishes && hands.heat(now) > 0.55F ? HandTools.BAD : HandTools.GOOD);
        }
        int down = Math.min(0, graphics.guiHeight() - 76 - (graphics.guiHeight() / 2 - 14 + lines.size() * 10 + 7));
        HandTools.drawLines(graphics, font, lines, down, at.no() != null ? HandTools.LOOSE : HandTools.GOOD);
        map(graphics, at, skin, tool.does, player);
    }

    private static int percent(float share) {
        return Math.round(share * 100.0F);
    }

    /** What color {@code patch} is on the map, for how far along it is with what {@code does} does. */
    private static int color(Job at, Skin skin, int patch, Does does, long now) {
        Care care = at.car().care();
        PaintFinish finish = Paint.finish(Detailing.paint(at.car(), skin, patch));
        if (does == Does.CLAY) {
            return FastColor.ARGB32.lerp(care.clay(patch), GRIT, CLEAN);
        }
        if (does == Does.POLISH) {
            return finish == PaintFinish.MATTE ? BARE : FastColor.ARGB32.lerp(finish.isMetal() ? 1.0F : care.gloss(patch), DULL, SHINY);
        }
        Product film = care.filmOf(patch);
        if (film != null) {
            int age = care.age(patch, now);
            int is = age > film.late() ? LATE : age >= film.ready() ? READY : WET;
            return FastColor.ARGB32.lerp(0.35F + 0.65F * care.film(patch), BARE, is);
        }
        return care.coatOf(patch) == null || does.puts() != null && care.coatOf(patch) != does.puts() ? BARE : FastColor.ARGB32.lerp(care.coat(patch), BARE, CLEAN);
    }

    /** The car seen from above, with its sides, its front and its back folded out flat. */
    private static void map(GuiGraphics graphics, Job at, Skin skin, Does does, LocalPlayer player) {
        int wide = WIDE * 6 + 2 * (HIGH + 3);
        int high = HIGH * 7 + 6;
        int left = graphics.guiWidth() / 2 - wide - 16;
        int top = graphics.guiHeight() / 2 - 24;
        long now = at.car().level().getGameTime();
        graphics.fill(left - 3, top - 3, left + wide + 3, top + high + 15, 0xC0101216);
        int inLeft = left + HIGH + 3;
        int inTop = top + HIGH * 2 + 3;
        for (int i = 0; i < Skin.PATCHES; i++) {
            int[] cell = Skin.cell(i);
            int w = cell[0] == 2 || cell[0] == 3 ? HIGH : WIDE;
            int x = cell[0] == 2 ? left : cell[0] == 3 ? inLeft + WIDE * 6 + 3 : inLeft + cell[1] * WIDE;
            // (Its right side's at the top, the way it is with its nose to the left; and on that, what's highest is nearest the roof.)
            int y = switch (cell[0]) {
                case 0 -> inTop + HIGH * 3 + 3 + cell[2] * HIGH;
                case 1 -> top + (1 - cell[2]) * HIGH;
                case 4 -> inTop + (2 - cell[2]) * HIGH;
                default -> inTop + (2 - cell[1]) * HIGH;
            };
            if (!skin.has(i)) {
                graphics.fill(x, y, x + w - 1, y + HIGH - 1, 0xFF1B1F25);
                continue;
            }
            if (i == at.patch()) {
                graphics.fill(x - 1, y - 1, x + w, y + HIGH, 0xFFFFFFFF);
            }
            graphics.fill(x, y, x + w - 1, y + HIGH - 1, color(at, skin, i, does, now));
        }
        // Under it, how far along the whole of it is; and how hot the paint's getting, under a polisher.
        float along = Detailing.along(at.car(), skin, at.car().care(), does);
        graphics.fill(left, top + high + 2, left + wide, top + high + 6, 0xFF22262C);
        graphics.fill(left, top + high + 2, left + Math.round(wide * along), top + high + 6, along >= Detailing.DONE ? CLEAN : 0xFFB9C2CC);
        CareHands hands = does == Does.POLISH ? CareHands.of(player) : null;
        if (hands != null) {
            float heat = hands.heat(now);
            graphics.fill(left, top + high + 8, left + wide, top + high + 12, 0xFF22262C);
            graphics.fill(left, top + high + 8, left + Math.round(wide * heat), top + high + 12, heat > 0.75F ? LATE : heat > 0.45F ? WET : 0xFF5AB4FF);
        }
    }

    // ---------------------------------------------------------------- how it's held

    public static final IClientItemExtensions POSE = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            if (!entity.isUsingItem() || entity.getUsedItemHand() != hand || !(stack.getItem() instanceof CareToolItem tool)) {
                return HumanoidModel.ArmPose.ITEM;
            }
            return tool.does == Does.POLISH ? HumanoidModel.ArmPose.CROSSBOW_HOLD : HumanoidModel.ArmPose.BOW_AND_ARROW;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equip, float swing) {
            if (!player.isUsingItem() || player.getUseItem() != stack || !(stack.getItem() instanceof CareToolItem tool)) {
                return false;
            }
            float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            float turn = Mth.lerp(partialTick, roundO, round);
            if (tool.does == Does.POLISH) {
                float shakes = Mth.sin((player.tickCount + partialTick) * 2.6F) * 0.004F;
                pose.translate(side * 0.34F, -0.4F + shakes, -0.86F);
                pose.mulPose(Axis.XP.rotationDegrees(-18.0F));
            } else {
                pose.translate(side * (0.3F + 0.1F * Mth.cos(turn)), -0.36F + 0.07F * Mth.sin(turn), -0.95F);
            }
            return true;
        }
    };
}
