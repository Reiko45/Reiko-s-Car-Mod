package com.reiko.cars.client.bodyshop;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.bodyshop.BodyShop.Does;
import com.reiko.cars.bodyshop.BodyShop.Job;
import com.reiko.cars.bodyshop.BodyToolItem;
import com.reiko.cars.bodyshop.HandWork;
import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.bodyshop.PanelWork.Coat;
import com.reiko.cars.bodyshop.PanelWork.Spot;
import com.reiko.cars.bodyshop.Panels;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.custom.HandTools;
import com.reiko.cars.network.BodyHammerPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * With a body shop tool in hand: beside the crosshair, what the spot they're looking at is like and what the tool does to it; and on the
 * other side a cut through the panel there, metal and filler, against the line where it should be. A hammer that's being swung back shows
 * where the metal would end up if it came down now.
 */
public final class BodyHud {
    private static final int GRAY = 0xFFA8B0BA;
    private static final int METAL = 0xFF79818B;
    private static final int STEEL = 0xFFD5DAE0;
    private static final int FILLER = 0xFFDB9488;
    private static final int LINE = 0xFF5BE37D;
    private static final int WIDE = 96;
    private static final int HIGH = 46;
    /** How far down the picture the line is where the metal should be, and how far under it the deepest shown is. */
    private static final int FLUSH = 13;
    private static final int UNDER = 28;

    /** Off for pictures of only the rings. */
    public static boolean shown = true;

    @Nullable
    private static Job job;
    /** When the hammer started back (0 if it hasn't), and how far back it was when the key was let go (below 0 while it's held). */
    private static long since;
    private static float letGo = -1.0F;
    /** How deep a dent fills the picture: it closes in on one as it gets shallower. */
    private static float range = 0.4F;
    /** How far a hand's gone round and round, sanding. */
    private static float round;
    private static float roundO;

    private BodyHud() {
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        ItemStack held = player == null ? ItemStack.EMPTY : player.getMainHandItem();
        Job was = job;
        job = minecraft.level != null && held.getItem() instanceof BodyToolItem ? BodyShop.job(player, held) : null;
        roundO = round;
        HandWork work = player == null ? null : HandWork.of(player);
        if (work != null && HandWork.working(player) != null) {
            round += HandWork.working(player).does() == Does.SAND ? (float) work.rub() * 9.0F : 0.35F;
        }
        boolean swinging = player != null && player.isUsingItem() && player.getUseItem().getItem() instanceof BodyToolItem tool && tool.does == Does.HAMMER;
        if (swinging && since == 0L) {
            since = System.nanoTime();
            letGo = -1.0F;
        } else if (!swinging && since != 0L) {
            float power = power(minecraft);
            Job at = job != null && job.can() ? job : was;
            since = 0L;
            if (at != null && at.can() && at.does() == Does.HAMMER && !at.car().isRemoved() && held.getItem() instanceof BodyToolItem) {
                PacketDistributor.sendToServer(new BodyHammerPayload(at.car().getId(), at.spot(), power));
                player.swing(InteractionHand.MAIN_HAND);
            }
        }
    }

    /** How far back the hammer is, 0 to 1. (By the clock and not in ticks, and as it was the moment the key went up.) */
    private static float power(Minecraft minecraft) {
        if (since == 0L) {
            return 0.0F;
        }
        if (letGo < 0.0F && !minecraft.options.keyUse.isDown()) {
            letGo = HandWork.swing((System.nanoTime() - since) / 5.0E7F);
        }
        return letGo >= 0.0F ? letGo : HandWork.swing((System.nanoTime() - since) / 5.0E7F);
    }

    /** What they're pointing at, or null. */
    @Nullable
    static Job aimed() {
        return job;
    }

    // ---------------------------------------------------------------- the panel

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Job at = job;
        if (player == null || !shown || minecraft.options.hideGui || minecraft.screen != null || at == null || at.car().isRemoved() || !(player.getMainHandItem().getItem() instanceof BodyToolItem tool)) {
            return;
        }
        Font font = minecraft.font;
        List<HandTools.Line> lines = new ArrayList<>();
        int widest = Math.min(150, graphics.guiWidth() / 2 - 24);
        CarEntity car = at.car();
        if (at.spot() < 0) {
            HandTools.add(lines, font, widest, car.kindName(), 0xFFFFFFFF);
            HandTools.add(lines, font, widest, at.no() == null ? Component.empty() : at.no(), HandTools.LOOSE);
            HandTools.drawLines(graphics, font, lines, 0, HandTools.LOOSE);
            return;
        }
        Spot is = BodyShop.spot(car, at.spot());
        PanelWork work = car.condition().damage().work();
        HandTools.add(lines, font, widest, BodyShop.name(at.spot()), 0xFFFFFFFF);
        if (!is.isStraight()) {
            boolean good = Math.abs(is.level()) <= 0.012F;
            HandTools.add(lines, font, widest, good ? text("flush") : text(is.level() < 0.0F ? "low" : "high", PanelWork.millimeters(Math.abs(is.level()))), good ? HandTools.GOOD : HandTools.LOOSE);
            if (is.fill() > 0.0F) {
                boolean thick = is.fill() > PanelWork.THICK;
                HandTools.add(lines, font, widest, text(thick ? "filler_thick" : "filler", Math.max(1, PanelWork.millimeters(is.fill()))), thick ? HandTools.BAD : GRAY);
            }
            int wet = is.fill() > 0.0F && is.coat() == Coat.BARE ? work.wetFor(car.level().getGameTime()) : 0;
            if (wet > 0 && (tool.does == Does.HAMMER || tool.does == Does.FILL || tool.does == Does.PATCH)) {
                HandTools.add(lines, font, widest, text("sets", (wet + 19) / 20), HandTools.LOOSE);
            } else if (wet == 0 && is.coat() == Coat.BARE && (tool.does == Does.SAND || tool.does == Does.PAINT)) {
                HandTools.add(lines, font, widest, text("sanded", Math.round(is.smooth() * 100.0F)), is.smooth() > 0.9F ? HandTools.GOOD : GRAY);
            }
            if (tool.does == Does.HAMMER && is.isStretched()) {
                HandTools.add(lines, font, widest, text("stretched"), HandTools.LOOSE);
            }
            if (is.coat() == Coat.PAINTED) {
                HandTools.add(lines, font, widest, text("finish", is.finish().displayName()), GRAY);
            } else if (is.coat() == Coat.BARE && wet == 0 && tool.does != Does.HAMMER && tool.does != Does.PATCH) {
                HandTools.add(lines, font, widest, text("would_be", is.finish().displayName()), GRAY);
            }
        }
        if (at.no() != null) {
            HandTools.add(lines, font, widest, at.no(), HandTools.LOOSE);
        } else if (at.does() != null) {
            HandTools.add(lines, font, widest, text("does." + at.does().name().toLowerCase(Locale.ROOT)), HandTools.GOOD);
        }
        Panels panels = Panels.of(car);
        Zone zone = PanelWork.zone(at.spot());
        if (panels != null && work.isOpen(zone)) {
            int all = 0;
            int done = 0;
            for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
                Spot spot = work.get(i);
                if (panels.has(i) && !spot.isStraight()) {
                    all++;
                    done += spot.isDone() ? 1 : 0;
                }
            }
            HandTools.add(lines, font, widest, text("side", BodyShop.sideName(zone), done, all), GRAY);
        }
        int down = Math.min(0, graphics.guiHeight() - 76 - (graphics.guiHeight() / 2 - 14 + lines.size() * 10 + 7));
        HandTools.drawLines(graphics, font, lines, down, at.no() != null ? HandTools.LOOSE : HandTools.GOOD);
        if (!is.isStraight()) {
            section(graphics, minecraft, at, is, tool.does, player);
        }
    }

    private static Component text(String key, Object... with) {
        return Component.translatable("bodyshop.reikocars.hud." + key, with);
    }

    /** A cut through the panel, along the car: the spot in the middle, and half of the ones either side of it. */
    private static void section(GuiGraphics graphics, Minecraft minecraft, Job at, Spot is, Does tool, LocalPlayer player) {
        Zone zone = PanelWork.zone(at.spot());
        int column = PanelWork.column(at.spot());
        Spot before = column == 0 ? is : BodyShop.spot(at.car(), at.spot() - 1);
        Spot after = column == PanelWork.columns(zone) - 1 ? is : BodyShop.spot(at.car(), at.spot() + 1);
        float worst = Math.max(Math.abs(is.metal()), Math.abs(is.level()) * 1.3F);
        range = Mth.lerp(0.08F, range, Mth.clamp(worst * 1.2F, 0.05F, 1.0F));
        int left = graphics.guiWidth() / 2 - WIDE - 16;
        int top = graphics.guiHeight() / 2 - 24;
        int flush = top + FLUSH;
        int bottom = top + HIGH;
        graphics.fill(left - 3, top - 3, left + WIDE + 3, bottom + 11, 0xC0101216);
        boolean swinging = since != 0L && at.can() && at.does() == Does.HAMMER;
        float power = swinging ? power(minecraft) : 0.0F;
        float would = swinging ? BodyShop.struck(is.metal(), BodyShop.blow(power)) : 0.0F;
        int paint = 0xFF000000 | com.reiko.cars.paint.Paint.rgb(at.car().color());
        // Where it's as good as flat: the band to be in.
        int band = Math.max(1, Math.round(0.012F / range * UNDER));
        graphics.fill(left, flush - band, left + WIDE, flush + band + 1, 0x305BE37D);
        for (int x = 0; x < WIDE; x++) {
            float t = (x + 0.5F) / WIDE * 2.0F - 1.0F;
            Spot beside = t < 0.0F ? before : after;
            float share = Mth.square(Math.abs(t)) * (3.0F - 2.0F * Math.abs(t)) * 0.75F;
            float metal = Mth.lerp(share, is.metal(), beside.metal());
            float fill = Mth.lerp(share, is.fill(), beside.fill());
            int skin = height(flush, metal, top, bottom);
            graphics.fill(left + x, skin, left + x + 1, bottom, METAL);
            int over = height(flush, metal - fill, top, bottom);
            if (fill > 0.0F && over < skin) {
                graphics.fill(left + x, over, left + x + 1, skin, FILLER);
            }
            Coat coat = share > 0.37F ? beside.coat() : is.coat();
            graphics.fill(left + x, over, left + x + 1, over + 1, coat == Coat.BARE ? fill > 0.0F ? 0xFFF0B8AC : STEEL : paint);
            if (x % 6 < 4) {
                graphics.fill(left + x, flush, left + x + 1, flush + 1, LINE);
            }
            if (swinging) {
                int to = height(flush, Mth.lerp(share, would, beside.metal()), top, bottom);
                graphics.fill(left + x, to, left + x + 1, to + 1, 0xFFFFFFFF);
            }
        }
        // Under it, how far along whatever they're doing is.
        HandWork work = HandWork.working(player) == null ? null : HandWork.of(player);
        int wet = is.fill() > 0.0F && is.coat() == Coat.BARE ? at.car().condition().damage().work().wetFor(at.car().level().getGameTime()) : 0;
        float bar = switch (tool) {
            case HAMMER -> power;
            case PAINT -> work == null ? 0.0F : work.painted();
            case PATCH -> is.coat() == Coat.BARE ? 1.0F - Mth.clamp(is.metal() / 0.3F, 0.0F, 1.0F) : 0.0F;
            case SAND, FILL -> wet > 0 ? 1.0F - Math.min(1.0F, wet / (20.0F * Math.max(1, com.reiko.cars.config.CarsConfig.get(com.reiko.cars.config.CarsConfig.FILLER_SECONDS)))) : is.coat() == Coat.BARE ? is.smooth() : 0.0F;
        };
        graphics.fill(left, bottom + 3, left + WIDE, bottom + 8, 0xFF22262C);
        int color = tool == Does.HAMMER ? power > 0.75F ? 0xFFE2503C : power > 0.4F ? 0xFFE8C74A : 0xFF9BE05B : wet > 0 ? FILLER : tool == Does.PAINT ? paint : bar > 0.9F ? HandTools.GOOD : STEEL;
        graphics.fill(left, bottom + 3, left + Math.round(WIDE * bar), bottom + 8, color);
    }

    private static int height(int flush, float in, int top, int bottom) {
        return Mth.clamp(flush + Math.round(in / range * UNDER), top, bottom - 1);
    }

    // ---------------------------------------------------------------- how it's held

    public static final IClientItemExtensions POSE = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            if (!entity.isUsingItem() || entity.getUsedItemHand() != hand || !(stack.getItem() instanceof BodyToolItem tool)) {
                return HumanoidModel.ArmPose.ITEM;
            }
            return tool.does == Does.HAMMER ? HumanoidModel.ArmPose.THROW_SPEAR : HumanoidModel.ArmPose.BOW_AND_ARROW;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equip, float swing) {
            if (!player.isUsingItem() || player.getUseItem() != stack || !(stack.getItem() instanceof BodyToolItem tool)) {
                return false;
            }
            float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            float turn = Mth.lerp(partialTick, roundO, round);
            switch (tool.does) {
                case HAMMER -> {
                    float back = power(Minecraft.getInstance());
                    pose.translate(side * (0.56F - 0.14F * back), -0.52F + 0.2F * back, -0.72F + 0.1F * back);
                    pose.mulPose(Axis.XP.rotationDegrees(48.0F * back));
                }
                case SAND -> pose.translate(side * (0.3F + 0.1F * Mth.cos(turn)), -0.36F + 0.07F * Mth.sin(turn), -0.95F);
                case FILL, PATCH -> {
                    pose.translate(side * (0.32F + 0.12F * Mth.cos(turn)), -0.38F + 0.02F * Mth.sin(turn * 2.0F), -0.9F);
                    pose.mulPose(Axis.ZP.rotationDegrees(side * 14.0F * Mth.sin(turn)));
                }
                case PAINT -> pose.translate(side * (0.34F + 0.06F * Mth.cos(turn)), -0.42F, -0.8F);
            }
            return true;
        }
    };
}
