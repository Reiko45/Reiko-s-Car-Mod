package com.reiko.cars.client.badge;

import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.BadgeItem;
import com.reiko.cars.badge.BadgePlace;
import com.reiko.cars.badge.Badges;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.client.custom.CustomCarRenderer;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.network.BadgePlacePayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A badge in the player's hand, held up to a car: which place on it they're pointing at, the car drawn with the badge there already, and
 * a line under the crosshair that says what the use key does.
 */
public final class BadgeHands implements BadgeItem.Hands {
    /** What's pointed at: which car, and where on it (null if it's nowhere near a place for a badge). */
    private record Aim(CarEntity car, @Nullable BadgePlace place, ItemStack held) {
    }

    @Nullable
    private static Aim aim;

    @Override
    public void design(InteractionHand hand) {
        BadgeScreen.open(hand);
    }

    @Override
    public void use(CarEntity car, InteractionHand hand) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player != null) {
            BadgeSpots.Pointed at = pointedAt(minecraft, player, car);
            use(player, new Aim(car, at == null ? null : at.place(), player.getItemInHand(hand)), hand);
        }
    }

    private static void use(LocalPlayer player, Aim at, InteractionHand hand) {
        if (at.place == null) {
            player.displayClientMessage(Component.translatable("badge.reikocars.point"), true);
        } else {
            PacketDistributor.sendToServer(new BadgePlacePayload(at.car.getId(), at.place.ordinal(), player.isSecondaryUseActive(), hand == InteractionHand.MAIN_HAND));
        }
    }

    /** The use key: a car's hitbox is only as long as it's wide, so what's on its nose is worked out here instead of by the game. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        Aim at = aim;
        if (event.isUseItem() && at != null && at.place != null && player != null && player.getItemInHand(event.getHand()) == at.held) {
            use(player, at, event.getHand());
            event.setCanceled(true);
            event.setSwingHand(true);
        }
    }

    @Nullable
    private static BadgeSpots.Pointed pointedAt(Minecraft minecraft, LocalPlayer player, CarEntity car) {
        BadgeSpots spots = car instanceof CustomCar custom ? CustomCarRenderer.badgeSpots(custom)
                : minecraft.getEntityRenderDispatcher().getRenderer(car) instanceof CarRenderer renderer ? renderer.badgeSpots() : null;
        return spots == null ? null : spots.pointedAt(player, car.position(), car.getYRot(), 1.0F);
    }

    public static void tick(Minecraft minecraft) {
        aim = null;
        LocalPlayer player = minecraft.player;
        if (player == null || player.isPassenger() || player.isSpectator()) {
            return;
        }
        ItemStack held = player.getMainHandItem().getItem() instanceof BadgeItem ? player.getMainHandItem() : player.getOffhandItem();
        if (!(held.getItem() instanceof BadgeItem)) {
            return;
        }
        Vec3 eye = player.getEyePosition();
        double reach = minecraft.hitResult instanceof BlockHitResult hit && hit.getType() != HitResult.Type.MISS ? hit.getLocation().distanceTo(eye) + 0.2 : Double.MAX_VALUE;
        double best = 1.0;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, new AABB(eye, eye).inflate(9.0))) {
            BadgeSpots.Pointed at = pointedAt(minecraft, player, car);
            if (at != null && at.away() < reach && at.off() < best) {
                best = at.off();
                aim = new Aim(car, at.place(), held);
            }
        }
        if (aim == null && minecraft.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof CarEntity car) {
            aim = new Aim(car, null, held);
        }
    }

    /** The badges on {@code car}, with the one the player's holding up to it. */
    public static Badges on(CarEntity car) {
        Badges badges = car.badges();
        Aim at = aim;
        if (at == null || at.car != car || at.place == null || Minecraft.getInstance().player.isSecondaryUseActive()) {
            return badges;
        }
        Badge held = BadgeItem.of(at.held);
        return held == null || at.place.refusal(car) != null || !car.canManage(Minecraft.getInstance().player) ? badges : badges.with(at.place, held);
    }

    /** Under the crosshair: where it'd go, and what the use key does there. */
    public static void draw(GuiGraphics graphics, DeltaTracker delta) {
        Aim at = aim;
        Minecraft minecraft = Minecraft.getInstance();
        if (at == null || minecraft.options.hideGui || minecraft.screen != null || at.car.isRemoved()) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        Component use = minecraft.options.keyUse.getTranslatedKeyMessage();
        Component sneak = minecraft.options.keyShift.getTranslatedKeyMessage();
        if (at.place == null) {
            lines.add(Component.translatable("badge.reikocars.point").withStyle(ChatFormatting.GRAY));
        } else {
            Component refusal = at.place.refusal(at.car);
            Badge held = BadgeItem.of(at.held);
            Badge there = at.car.badges().on(at.place);
            lines.add(at.place.title(at.car).copy().withStyle(ChatFormatting.WHITE));
            if (refusal != null) {
                lines.add(refusal.copy().withStyle(ChatFormatting.RED));
            } else {
                if (held == null) {
                    lines.add(Component.translatable("badge.reikocars.blank").withStyle(ChatFormatting.GRAY));
                } else if (!held.equals(there)) {
                    lines.add(Component.translatable("badge.reikocars.hint.put", use, held.title()).withStyle(ChatFormatting.GRAY));
                } else if (at.place != BadgePlace.PLATES) {
                    lines.add(Component.translatable("badge.reikocars.hint." + (at.place == BadgePlace.GRILLE ? "size" : at.car.badges().level() ? "roll" : "level"), use)
                            .withStyle(ChatFormatting.GRAY));
                }
                if (there != null) {
                    lines.add(Component.translatable("badge.reikocars.hint.off", sneak, use).withStyle(ChatFormatting.GRAY));
                }
            }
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
