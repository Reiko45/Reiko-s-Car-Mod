package com.reiko.cars.client.service;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.custom.HandTools;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.Places.What;
import com.reiko.cars.service.Service;
import com.reiko.cars.service.ServiceHands;
import com.reiko.cars.service.ServiceItem;
import com.reiko.cars.service.ServiceWork;
import com.reiko.cars.service.ServiceWork.Does;
import com.reiko.cars.service.ServiceWork.Job;
import com.reiko.cars.service.Symptoms;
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
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/** With something to service a car with in hand: beside the crosshair, what they're pointing at, what can be told about it by looking or by testing it, and what holding the use key does; and how far along that is. */
public final class ServiceHud {
    private static final int GRAY = 0xFFA8B0BA;

    /** Off for pictures of only the car. */
    public static boolean shown = true;

    @Nullable
    private static Job job;

    private ServiceHud() {
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        ItemStack held = player == null ? ItemStack.EMPTY : player.getMainHandItem();
        job = player == null || minecraft.level == null ? null : held.isEmpty() ? ServiceWork.byHand(player) : ServiceWork.job(player, held);
    }

    /** What they're pointing at, or null. */
    @Nullable
    static Job aimed() {
        return job;
    }

    private static Component text(String key, Object... with) {
        return Component.translatable("service.reikocars.hud." + key, with);
    }

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Job at = job;
        if (player == null || !shown || at == null || minecraft.options.hideGui || minecraft.screen != null || at.car() != null && at.car().isRemoved() || HandTools.hasCraneHook(player)) {
            return;
        }
        Font font = minecraft.font;
        List<HandTools.Line> lines = new ArrayList<>();
        int widest = Math.min(160, graphics.guiWidth() / 2 - 24);
        ItemStack held = player.getMainHandItem();
        ServiceItem.Kind kind = held.getItem() instanceof ServiceItem item ? item.kind : null;
        CustomCar car = at.car();
        if (car == null || at.place() == null) {
            if (kind == ServiceItem.Kind.SCAN_TOOL) {
                HandTools.add(lines, font, widest, text("scan"), HandTools.GOOD);
            } else if (at.no() != null) {
                HandTools.add(lines, font, widest, at.no(), GRAY);
            }
            if (!lines.isEmpty()) {
                HandTools.drawLines(graphics, font, lines, 0, HandTools.LOOSE);
            }
            return;
        }
        Place place = at.place();
        HandTools.add(lines, font, widest, place.displayName(car), 0xFFFFFFFF);
        if (kind == null) {
            HandTools.add(lines, font, widest, text(place.what() == What.DIPSTICK ? "dipstick" : "take_pan"), HandTools.GOOD);
            HandTools.drawLines(graphics, font, lines, 0, HandTools.GOOD);
            return;
        }
        tell(lines, font, widest, car, place, kind);
        if (at.no() != null) {
            HandTools.add(lines, font, widest, at.no(), HandTools.LOOSE);
        } else if (at.does() != null) {
            Job doing = ServiceHands.working(player);
            HandTools.add(lines, font, widest, text("does." + (doing != null ? doing : at).does().id()), HandTools.GOOD);
        }
        if (kind == ServiceItem.Kind.SCAN_TOOL) {
            HandTools.add(lines, font, widest, text("sneak_scan"), GRAY);
        }
        HandTools.drawLines(graphics, font, lines, 0, at.no() != null ? HandTools.LOOSE : HandTools.GOOD);
        float done = ServiceHands.progress(player);
        if (done > 0.0F) {
            int x = graphics.guiWidth() / 2 - 20;
            int y = graphics.guiHeight() / 2 + 12;
            graphics.fill(x - 1, y - 1, x + 41, y + 4, 0xC0101216);
            graphics.fill(x, y, x + Math.round(40.0F * done), y + 3, HandTools.GOOD);
        }
    }

    /** What anyone can see for themselves, or has found out with a scan tool. */
    private static void tell(List<HandTools.Line> lines, Font font, int widest, CustomCar car, Place place, ServiceItem.Kind kind) {
        Service is = car.service();
        boolean tested = kind == ServiceItem.Kind.SCAN_TOOL && ServiceHands.isTested(car, place);
        float left = ServiceWork.left(car, place);
        if (tested) {
            boolean bad = ServiceWork.isBad(car, place);
            HandTools.add(lines, font, widest, ServiceWork.wears(place.what()) && !(place.what() == What.PLUG && !is.plug(place.index()).isIn())
                    ? text(bad ? "tested_worn" : "tested_left", Mth.ceil(left * 100.0F)) : text(place.what() == What.PLUG ? "no_plug" : bad ? "tested_bad" : "tested_good"), bad ? HandTools.BAD : HandTools.GOOD);
            return;
        }
        switch (place.what()) {
            // (Any of these shows its wear to whoever has a look at it.)
            case BELT, OIL_FILTER, AIR_FILTER, PADS, MUFFLER -> {
                if (place.what() == What.BELT && left <= 0.0F) {
                    HandTools.add(lines, font, widest, text("belt_gone"), HandTools.BAD);
                } else if (kind != ServiceItem.Kind.SCAN_TOOL) {
                    HandTools.add(lines, font, widest, text(left < 0.1F ? "looks_gone" : left < Symptoms.WORN ? "looks_worn" : left < 0.7F ? "looks_used" : "looks_new"),
                            left < 0.1F ? HandTools.BAD : left < Symptoms.WORN ? HandTools.LOOSE : GRAY);
                }
            }
            case DRAIN -> {
                HandTools.add(lines, font, widest, is.drain() == 0 ? text("drain_out") : is.drain() == Service.TIGHT ? text("drain_tight") : text("drain_turns", is.drain(), Service.TIGHT),
                        is.drain() == Service.TIGHT ? GRAY : HandTools.LOOSE);
                if (kind == ServiceItem.Kind.SOCKET_WRENCH && !is.hasPan() && car.condition().oil() > 0.0F && is.drain() == Service.TIGHT) {
                    HandTools.add(lines, font, widest, text("no_pan"), HandTools.LOOSE);
                }
                if (is.drain() == 0 && car.condition().oil() > 0.0F) {
                    HandTools.add(lines, font, widest, text("draining", Mth.ceil(car.condition().oil() * 100.0F)), GRAY);
                }
            }
            case FILLER -> HandTools.add(lines, font, widest, car.condition().oil() <= 0.0F ? text("empty") : text("still_in", Mth.ceil(car.condition().oil() * 100.0F)), GRAY);
            case PLUG -> {
                if (!is.plug(place.index()).isIn()) {
                    HandTools.add(lines, font, widest, text("no_plug"), HandTools.LOOSE);
                }
            }
            default -> {
            }
        }
    }

    // ---------------------------------------------------------------- how it's held

    /** Reaching in with it, and turning whatever turns. */
    public static final IClientItemExtensions POSE = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return entity.isUsingItem() && entity.getUsedItemHand() == hand ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.ITEM;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equip, float swing) {
            Job doing = player.isUsingItem() && player.getUseItem() == stack ? ServiceHands.working(player) : null;
            if (doing == null) {
                return false;
            }
            float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            float time = player.tickCount + partialTick;
            Does does = doing.does();
            if (does == Does.POUR) {
                pose.translate(side * 0.38F, -0.3F, -0.85F);
                pose.mulPose(Axis.ZP.rotationDegrees(side * (62.0F + 4.0F * Mth.sin(time * 0.3F))));
                return true;
            }
            boolean turns = switch (does) {
                case TAKE_PLUG, FIT_PLUG, LOOSEN, TIGHTEN, OIL_FILTER, PADS -> true;
                default -> false;
            };
            float back = turns ? Math.abs((time / 9.0F) % 1.0F * 2.0F - 1.0F) : 0.5F + 0.2F * Mth.sin(time * 0.5F);
            pose.translate(side * 0.34F, -0.4F + 0.02F * Mth.sin(time * 0.7F), -0.92F);
            if (does != Does.PROBE) {
                pose.mulPose(Axis.ZP.rotationDegrees(side * (does == Does.LOOSEN || does == Does.TAKE_PLUG ? 1.0F : -1.0F) * (back - 0.5F) * (turns ? 46.0F : 14.0F)));
            }
            return true;
        }
    };
}
