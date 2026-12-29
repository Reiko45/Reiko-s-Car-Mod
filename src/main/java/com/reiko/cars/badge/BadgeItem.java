package com.reiko.cars.badge;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * A badge for a car, blank or with a brand's design on it. Used in the air, it's drawn on; used on a car, a drawn one goes where the
 * player's pointing: on its grille, on its wheels or on its number plates.
 */
public final class BadgeItem extends Item {
    /** How far off a car a player can be to put one on it, in blocks. */
    private static final double REACH = 8.0;

    /** What the game's client does with one: set there. */
    public interface Hands {
        /** Opens the designer for the one in this hand. */
        void design(InteractionHand hand);

        /** Uses the one in this hand on {@code car}, where the player's pointing. */
        void use(CarEntity car, InteractionHand hand);
    }

    public static Hands hands = new Hands() {
        @Override
        public void design(InteractionHand hand) {
        }

        @Override
        public void use(CarEntity car, InteractionHand hand) {
        }
    };

    public BadgeItem(Properties properties) {
        super(properties);
    }

    /** The design on {@code stack}, or null if it's blank, or something else. */
    @Nullable
    public static Badge of(ItemStack stack) {
        return stack.get(ModDataComponents.BADGE.get());
    }

    public static ItemStack stack(Badge badge) {
        ItemStack stack = new ItemStack(ModItems.BADGE.get());
        stack.set(ModDataComponents.BADGE.get(), badge);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            hands.design(hand);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** Used on a car: the client says where on it. (See {@link #use(ServerPlayer, CarEntity, BadgePlace, boolean, InteractionHand)}.) */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        if (player.level().isClientSide) {
            hands.use(car, hand);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    /** Draws {@code badge} on the ones in {@code hand}, or wipes them blank with an empty one. */
    public static boolean design(ServerPlayer player, InteractionHand hand, Badge badge) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof BadgeItem) || badge.equals(of(held))) {
            return false;
        }
        if (badge.isBlank()) {
            held.remove(ModDataComponents.BADGE.get());
        } else {
            held.set(ModDataComponents.BADGE.get(), badge);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.5F, 1.4F);
        return true;
    }

    /**
     * Puts the badge in {@code hand} on {@code place} of {@code car}, and hands back the one that was there. With the same one there
     * already, it's made another size, or the caps on the wheels are set to stay upright; and with {@code off}, it's taken off instead.
     */
    public static boolean use(ServerPlayer player, CarEntity car, BadgePlace place, boolean off, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof BadgeItem) || car.isRemoved() || player.distanceToSqr(car) > REACH * REACH) {
            return false;
        }
        Badge badge = of(held);
        Badges on = car.badges();
        Badge there = on.on(place);
        Component where = place.title(car);
        Component no = !car.canManage(player) ? Component.translatable("car.reikocars.not_yours", car.ownerName())
                : off ? there == null ? Component.translatable("badge.reikocars.none_there", where) : null
                : badge == null ? Component.translatable("badge.reikocars.blank") : place.refusal(car);
        if (no != null) {
            player.displayClientMessage(no, true);
            return false;
        }
        Component said;
        if (off) {
            car.setBadges(on.with(place, null));
            player.getInventory().placeItemBackInInventory(stack(there));
            said = Component.translatable("badge.reikocars.off", where);
        } else if (badge.equals(there)) {
            if (place == BadgePlace.PLATES) {
                player.displayClientMessage(Component.translatable("badge.reikocars.already", where), true);
                return false;
            }
            Badges now = place == BadgePlace.GRILLE ? on.resized() : on.leveled();
            car.setBadges(now);
            said = Component.translatable(place == BadgePlace.GRILLE ? "badge.reikocars.size." + now.size() : now.level() ? "badge.reikocars.level" : "badge.reikocars.rolls");
        } else {
            car.setBadges(on.with(place, badge));
            held.consume(1, player);
            if (there != null) {
                player.getInventory().placeItemBackInInventory(stack(there));
            }
            said = Component.translatable("badge.reikocars.on", badge.title(), where);
            CarAdvancements.award(player, "own_badge");
        }
        player.displayClientMessage(said, true);
        car.level().playSound(null, car.getX(), car.getY() + 0.6, car.getZ(), off ? SoundEvents.ITEM_FRAME_REMOVE_ITEM : SoundEvents.ARMOR_EQUIP_IRON.value(),
                SoundSource.PLAYERS, 0.8F, 1.2F);
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        Badge badge = of(stack);
        return badge == null ? super.getName(stack) : Component.translatable("item.reikocars.badge.of", badge.title());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (of(stack) == null) {
            tooltip.add(Component.translatable("item.reikocars.badge.blank").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("item.reikocars.badge.put").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("item.reikocars.badge.change").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("item.reikocars.badge.copy").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
