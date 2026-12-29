package com.reiko.cars.client.wrap;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.network.WrapPlacePayload;
import com.reiko.cars.wrap.Wrap;
import com.reiko.cars.wrap.WrapItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** A car wrap in the player's hand: which car they're pointing at, from its nose to its tail, and a line under the crosshair on what to do. */
public final class WrapHands implements WrapItem.Hands {
    /** How far off a car can be pointed at. */
    private static final double POINTING = 6.0;

    private record Aim(CarEntity car, ItemStack held) {
    }

    @Nullable
    private static Aim aim;

    @Override
    public void design(@Nullable CarEntity car, InteractionHand hand) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            WrapScreen.open(hand, car == null ? nearest(player) : car);
        }
    }

    @Override
    public void use(CarEntity car, InteractionHand hand) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (WrapItem.of(player.getItemInHand(hand)) != null || player.isSecondaryUseActive()) {
            PacketDistributor.sendToServer(new WrapPlacePayload(car.getId(), player.isSecondaryUseActive(), hand == InteractionHand.MAIN_HAND));
        } else if (WrapItem.takes(car.carType())) {
            WrapScreen.open(hand, car);
        } else {
            player.displayClientMessage(Component.translatable("wrap.reikocars.machine"), true);
        }
    }

    /** The car nearest to {@code player} that takes a wrap, and that they're near enough to put one on; or null. */
    @Nullable
    static CarEntity nearest(LocalPlayer player) {
        CarEntity best = null;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, player.getBoundingBox().inflate(WrapItem.REACH))) {
            double away = car.distanceToSqr(player);
            if (WrapItem.takes(car.carType()) && away < WrapItem.REACH * WrapItem.REACH && (best == null || away < best.distanceToSqr(player))) {
                best = car;
            }
        }
        return best;
    }

    /** The use key: a car's hitbox is only as long as it's wide, so whether its nose is pointed at is worked out here instead of by the game. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        Aim at = aim;
        if (event.isUseItem() && at != null && player != null && player.getItemInHand(event.getHand()) == at.held) {
            WrapItem.hands.use(at.car, event.getHand());
            event.setCanceled(true);
            event.setSwingHand(true);
        }
    }

    public static void tick(Minecraft minecraft) {
        aim = null;
        LocalPlayer player = minecraft.player;
        if (player == null || player.isPassenger() || player.isSpectator()) {
            return;
        }
        ItemStack held = player.getMainHandItem().getItem() instanceof WrapItem ? player.getMainHandItem() : player.getOffhandItem();
        if (!(held.getItem() instanceof WrapItem)) {
            return;
        }
        Vec3 eye = player.getEyePosition();
        double best = minecraft.hitResult instanceof BlockHitResult hit && hit.getType() != HitResult.Type.MISS ? Math.min(POINTING, hit.getLocation().distanceTo(eye) + 0.2) : POINTING;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, new AABB(eye, eye).inflate(12.0))) {
            double away = away(car, eye, player.getViewVector(1.0F));
            if (away < best) {
                best = away;
                aim = new Aim(car, held);
            }
        }
    }

    /** How far along the player's look {@code car} is, as long, wide and high as it's drawn; or no end of a way. */
    private static double away(CarEntity car, Vec3 eye, Vec3 look) {
        float turn = car.getYRot() * Mth.DEG_TO_RAD;
        Vec3 from = eye.subtract(car.position()).yRot(turn);
        Vec3 way = look.yRot(turn);
        double half = car.carType().width * 0.42;
        double end = car.length() / 2.0;
        AABB box = new AABB(-half, 0.1, -end, half, car.carType().height * 0.96, end);
        return box.contains(from) ? 0.0 : box.clip(from, from.add(way.scale(POINTING * 2.0))).map(at -> at.distanceTo(from)).orElse(Double.MAX_VALUE);
    }

    /** Under the crosshair: what the use key does there. */
    public static void draw(GuiGraphics graphics, DeltaTracker delta) {
        Aim at = aim;
        Minecraft minecraft = Minecraft.getInstance();
        if (at == null || minecraft.options.hideGui || minecraft.screen != null || minecraft.player == null || at.car.isRemoved()) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        Component use = minecraft.options.keyUse.getTranslatedKeyMessage();
        Component refusal = WrapItem.refusal(minecraft.player, at.car);
        Wrap held = WrapItem.of(at.held);
        Wrap there = at.car.wrap();
        lines.add(at.car.getName().copy().withStyle(ChatFormatting.WHITE));
        if (held == null && WrapItem.takes(at.car.carType())) {
            lines.add(Component.translatable("wrap.reikocars.hint.draw", use).withStyle(ChatFormatting.GRAY));
        } else if (refusal != null) {
            lines.add(refusal.copy().withStyle(ChatFormatting.RED));
        } else if (!held.equals(there)) {
            lines.add(Component.translatable("wrap.reikocars.hint.put", use, held.title()).withStyle(ChatFormatting.GRAY));
        }
        if (refusal == null && !there.isBlank()) {
            lines.add(Component.translatable("wrap.reikocars.hint.off", minecraft.options.keyShift.getTranslatedKeyMessage(), use, there.title()).withStyle(ChatFormatting.GRAY));
        }
        int y = graphics.guiHeight() / 2 + 12;
        for (Component line : lines) {
            int width = minecraft.font.width(line);
            int x = (graphics.guiWidth() - width) / 2;
            graphics.fill(x - 3, y - 1, x + width + 3, y + 10, 0x90101418);
            graphics.drawString(minecraft.font, line, x, y + 1, -1, false);
            y += 11;
        }
    }
}
