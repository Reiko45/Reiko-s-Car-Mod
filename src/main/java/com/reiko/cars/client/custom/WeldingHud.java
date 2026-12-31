package com.reiko.cars.client.custom;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.welding.HeldToolItem;
import com.reiko.cars.welding.Seams;
import com.reiko.cars.welding.Seams.Aim;
import com.reiko.cars.welding.Torch;
import com.reiko.cars.welding.Torch.Does;
import com.reiko.cars.welding.Torch.Job;
import com.reiko.cars.welding.WelderItem;
import com.reiko.cars.welding.Welding;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * With a grinder, a welder or a body section in hand: what's being pointed at and what the use key does to it, beside the crosshair; how
 * far along a cut is; how hot a weld is, and where it ought to be, on the other side of it; and what an arc looks like, through a mask or without one.
 */
public final class WeldingHud {
    /** Whoever's at work with one holds it out in front of them, in both hands. */
    public static final IClientItemExtensions POSE = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return entity.isUsingItem() && entity.getUsedItemHand() == hand ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.ITEM;
        }
    };

    private static final int GRAY = 0xFFA8B0BA;
    private static final int WIDE = 90;

    @Nullable
    private static Job job;
    /** How bright the arc is in their eyes, 0 to 1: it comes and goes smoothly. */
    private static float glare;
    private static float glareO;

    private WeldingHud() {
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        ItemStack held = player == null ? ItemStack.EMPTY : player.getMainHandItem();
        job = minecraft.level != null && held.getItem() instanceof HeldToolItem ? Torch.job(player, held) : null;
        glareO = glare;
        glare = Mth.approach(glare, player != null && isWelding(player) ? 1.0F : 0.0F, 0.2F);
    }

    private static boolean isWelding(LocalPlayer player) {
        Torch torch = player.isUsingItem() && player.getUseItem().getItem() instanceof WelderItem ? Torch.of(player) : null;
        return torch != null && torch.touching() != null;
    }

    /** The bit of a seam they're pointing at, or null. */
    @Nullable
    static Aim aimed() {
        return job == null ? null : job.aim();
    }

    // ---------------------------------------------------------------- the panel

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof HeldToolItem)) {
            return;
        }
        Torch torch = player.isUsingItem() && player.getUseItem().getItem() instanceof HeldToolItem ? Torch.of(player) : null;
        if (held.getItem() instanceof WelderItem) {
            Torch last = Torch.of(player);
            float heat = last == null ? 0.0F : last.heat(player.level().getGameTime());
            if (torch != null || heat > 0.05F) {
                gauge(graphics, minecraft.font, heat, torch == null || torch.touching() == null ? 0.0F : torch.progress());
            }
        } else if (torch != null && torch.touching() != null) {
            int x = graphics.guiWidth() / 2 - WIDE - 16;
            int y = graphics.guiHeight() / 2 - 2;
            graphics.fill(x - 1, y - 1, x + WIDE + 1, y + 4, 0xB0101216);
            graphics.fill(x, y, x + Math.round(WIDE * torch.progress()), y + 3, HandTools.LOOSE);
        }
        Job at = job;
        if (at == null || at.on().isGone()) {
            return;
        }
        List<HandTools.Line> lines = new ArrayList<>();
        Font font = minecraft.font;
        int widest = Math.min(150, graphics.guiWidth() / 2 - 24);
        CustomCar car = at.on() instanceof CustomCar is ? is : null;
        Build build = at.on().build();
        Form form = build.work().form();
        Aim aim = at.aim();
        HandTools.add(lines, font, widest, aim == null ? car == null ? at.on().workName() : car.kindName() : Component.translatable("custom.reikocars.weld.bit." + aim.cell().seam().id()
                + (aim.cell().seam() == Seam.MIDDLE ? "_" + aim.cell().index() % 4 : "")), 0xFFFFFFFF);
        if (aim != null) {
            int is = aim.state();
            HandTools.add(lines, font, widest, is == Metalwork.SOUND ? Component.translatable("custom.reikocars.weld.sound") : is == Metalwork.CUT ? Component.translatable("custom.reikocars.weld." + (aim.cell().seam() == Seam.JOINTS ? "tacked" : "cut"))
                    : aim.isSmooth() ? Component.translatable("custom.reikocars.weld.flat") : Component.translatable("custom.reikocars.weld.welded", Welding.quality(is)), GRAY);
        }
        if (at.no() != null) {
            HandTools.add(lines, font, widest, at.no(), at.does() == null ? HandTools.LOOSE : HandTools.BAD);
        }
        if (at.does() != null && (at.no() == null || at.does() == Does.LOWER || at.does() == Does.RAISE)) {
            if (at.no() == null) {
                HandTools.add(lines, font, widest, Component.translatable("custom.reikocars.weld.does." + at.does().name().toLowerCase(java.util.Locale.ROOT),
                        at.other() == null ? Component.empty() : at.other().kindName()), HandTools.GOOD);
            }
            String sneak = player.isShiftKeyDown() ? null : switch (at.does()) {
                case LOWER -> form.lowest() > 0 ? "sneak_raise" : null;
                case APART -> form.stretch() > 0 ? "sneak_take_out" : null;
                case SMOOTH -> aim.cell().seam() == Seam.JOINTS ? null : "sneak_cut";
                default -> null;
            };
            if (sneak != null) {
                HandTools.add(lines, font, widest, Component.translatable("custom.reikocars.weld." + sneak), GRAY);
            }
        }
        // How it's coming on: how much of that seam's cut, or welded, and what the car's come to.
        if (aim != null) {
            Seam seam = aim.cell().seam();
            List<Integer> all = car == null ? Seams.joints(at.on().layout().trailer) : Seams.indexes(car.frame(), build, seam);
            long cut = all.stream().filter(i -> build.work().cell(seam, i) == Metalwork.CUT).count();
            if (cut > 0) {
                HandTools.add(lines, font, widest, held.getItem() instanceof WelderItem ? Component.translatable("custom.reikocars.weld.left", (int) cut, all.size())
                        : Component.translatable("custom.reikocars.weld.through", (int) cut, all.size()), GRAY);
            }
            if (seam == Seam.ROOF && (form.lowest() > 0 || at.does() == Does.LOWER || at.does() == Does.RAISE)) {
                HandTools.add(lines, font, widest, Component.translatable("custom.reikocars.weld.lower_by", Welding.centimeters(form.lowest()), Welding.centimeters(car.frame().mostChop())), GRAY);
            }
        }
        if (form.stretch() > 0 && (aim == null || aim.cell().seam() == Seam.MIDDLE) || at.does() == Does.EXTEND) {
            HandTools.add(lines, font, widest, Component.translatable("custom.reikocars.weld.longer_by", Welding.centimeters(form.stretch()), Welding.centimeters(Metalwork.LONGEST)), GRAY);
        }
        if (held.getItem() instanceof WelderItem && at.does() != Does.JOIN && at.no() == null) {
            if (!player.hasInfiniteMaterials()) {
                HandTools.add(lines, font, widest, Component.translatable("custom.reikocars.weld.rods", player.getInventory().countItem(com.reiko.cars.registry.ModItems.WELDING_ROD.get())), GRAY);
            }
            if (!Torch.isMasked(player)) {
                HandTools.add(lines, font, widest, Component.translatable("custom.reikocars.weld.wear_mask"), HandTools.LOOSE);
            }
        }
        // (Clear of what's written over the hotbar.)
        int down = Math.min(0, graphics.guiHeight() - 76 - (graphics.guiHeight() / 2 - 14 + lines.size() * 10 + 7));
        HandTools.drawLines(graphics, font, lines, down, at.does() == null ? HandTools.LOOSE : at.no() != null ? HandTools.BAD : HandTools.GOOD);
    }

    /** How hot the weld is, from cold on the left to a hole on the right, with where it ought to be marked; and under it how much is done. */
    private static void gauge(GuiGraphics graphics, Font font, float heat, float progress) {
        int x = graphics.guiWidth() / 2 - WIDE - 16;
        int y = graphics.guiHeight() / 2 - 5;
        graphics.fill(x - 2, y - 2, x + WIDE + 2, y + 12, 0xC0101216);
        for (int i = 0; i < WIDE; i++) {
            float at = (i + 0.5F) / WIDE;
            float off = Math.abs(at - Torch.BEST);
            int color = at < Torch.RUNS ? 0xFF3A4654 : off < 0.06F ? 0xFF6CF0E8 : off < 0.12F ? 0xFF5BE37D : off < 0.22F ? 0xFFE8C74A : at < Torch.BEST ? 0xFF8C6A3C : 0xFFE2503C;
            graphics.fill(x + i, y, x + i + 1, y + 5, color);
        }
        int hot = x + Mth.clamp(Math.round(heat * WIDE), 0, WIDE);
        graphics.fill(hot - 1, y - 2, hot + 1, y + 7, 0xFFFFFFFF);
        graphics.fill(x, y + 7, x + WIDE, y + 10, 0xFF22262C);
        graphics.fill(x, y + 7, x + Math.round(WIDE * progress), y + 10, 0xFFD5DAE0);
        Component says = Component.translatable("custom.reikocars.weld.heat_" + (heat >= 0.84F ? "too_hot" : heat < Torch.RUNS ? "cold" : Math.abs(heat - Torch.BEST) < 0.12F ? "right" : heat < Torch.BEST ? "warm" : "hot"));
        graphics.drawCenteredString(font, says, x + WIDE / 2, y + 15, 0xFFE6EAEE);
    }

    // ---------------------------------------------------------------- the arc in their eyes

    /** Behind everything else on the screen: through a mask it's all dark green but the arc; without one, it's a white glare. */
    public static void drawGlare(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        float now = Mth.lerp(deltaTracker.getGameTimeDeltaPartialTick(false), glareO, glare);
        if (minecraft.player == null || now <= 0.0F || minecraft.getCameraEntity() != minecraft.player || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        if (!Torch.isMasked(minecraft.player)) {
            graphics.fill(0, 0, w, h, (int) (now * 120.0F) << 24 | 0xF4F8FF);
            return;
        }
        int glass = (int) (now * 120.0F) << 24 | 0x06281A;
        int shell = (int) (now * 246.0F) << 24 | 0x0B0D0F;
        int left = w / 2 - Math.min(w * 9 / 20, h * 17 / 20);
        int right = w - left;
        int top = h * 9 / 40;
        int bottom = h * 33 / 40;
        graphics.fill(0, 0, w, top, shell);
        graphics.fill(0, bottom, w, h, shell);
        graphics.fill(0, top, left, bottom, shell);
        graphics.fill(right, top, w, bottom, shell);
        graphics.fill(left, top, right, bottom, glass);
        int rim = (int) (now * 255.0F) << 24 | 0x2B3036;
        graphics.fill(left - 3, top - 3, right + 3, top, rim);
        graphics.fill(left - 3, bottom, right + 3, bottom + 3, rim);
        graphics.fill(left - 3, top, left, bottom, rim);
        graphics.fill(right, top, right + 3, bottom, rim);
    }
}
