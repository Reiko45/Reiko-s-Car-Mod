package com.reiko.cars.wrap;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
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
 * A roll of vinyl to go all over a car, blank or with a player's own design on it. Used in the air, it's drawn on. Used on a car, a drawn
 * one's put on it; and a blank one's drawn on, with that car to try it on.
 */
public final class WrapItem extends Item {
    /** How far off a car a player can be to put one on it, in blocks. */
    public static final double REACH = 8.0;

    /** What the game's client does with one: set there. */
    public interface Hands {
        /** Opens the designer for the one in this hand, with {@code car} to draw it on (or if that's null, whichever's near). */
        void design(@Nullable CarEntity car, InteractionHand hand);

        /** Uses the one in this hand on {@code car}. */
        void use(CarEntity car, InteractionHand hand);
    }

    public static Hands hands = new Hands() {
        @Override
        public void design(@Nullable CarEntity car, InteractionHand hand) {
        }

        @Override
        public void use(CarEntity car, InteractionHand hand) {
        }
    };

    public WrapItem(Properties properties) {
        super(properties);
    }

    /** Whether a car of this sort can be wrapped: any but a construction machine, or the Road Paver. */
    public static boolean takes(CarType type) {
        return !type.isMachine() && !type.isPaver();
    }

    /** The design on {@code stack}, or null if it's blank, or something else. */
    @Nullable
    public static Wrap of(ItemStack stack) {
        return stack.getItem() instanceof WrapItem ? stack.get(ModDataComponents.WRAP.get()) : null;
    }

    public static ItemStack stack(Wrap wrap) {
        ItemStack stack = new ItemStack(ModItems.CAR_WRAP.get());
        stack.set(ModDataComponents.WRAP.get(), wrap);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            hands.design(null, hand);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** Used on a car: the client says what for. (See {@link #use(ServerPlayer, CarEntity, boolean, InteractionHand)}.) */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        if (player.level().isClientSide) {
            hands.use(car, hand);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    /** Puts {@code wrap}'s design on the ones in {@code hand}, or wipes them blank with an empty one. */
    public static boolean design(ServerPlayer player, InteractionHand hand, Wrap wrap) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof WrapItem) || wrap.equals(of(held))) {
            return false;
        }
        if (wrap.isBlank()) {
            held.remove(ModDataComponents.WRAP.get());
        } else {
            held.set(ModDataComponents.WRAP.get(), wrap.author.isEmpty() ? wrap.by(player.getGameProfile().getName()) : wrap);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.7F, 1.1F);
        return true;
    }

    /** Why {@code player} can't put a wrap on {@code car}, or take it off; or null if they can. */
    @Nullable
    public static Component refusal(Player player, CarEntity car) {
        return !takes(car.carType()) ? Component.translatable("wrap.reikocars.machine")
                : !car.canManage(player) ? Component.translatable("car.reikocars.not_yours", car.ownerName()) : null;
    }

    /** Puts the wrap in {@code hand} on {@code car}, and hands back the one that was on it; or with {@code off}, only takes that off. */
    public static boolean use(ServerPlayer player, CarEntity car, boolean off, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof WrapItem) || car.isRemoved() || player.distanceToSqr(car) > REACH * REACH) {
            return false;
        }
        Wrap wrap = of(held);
        Wrap there = car.wrap();
        Component no = refusal(player, car);
        if (no == null) {
            no = off ? there.isBlank() ? Component.translatable("wrap.reikocars.none_there") : null
                    : wrap == null ? Component.translatable("wrap.reikocars.blank") : wrap.equals(there) ? Component.translatable("wrap.reikocars.already") : null;
        }
        if (no != null) {
            player.displayClientMessage(no, true);
            return false;
        }
        if (off) {
            car.setWrap(Wrap.BLANK);
        } else {
            car.setWrap(wrap);
            held.consume(1, player);
            CarAdvancements.award(player, "own_wrap");
        }
        if (!there.isBlank()) {
            player.getInventory().placeItemBackInInventory(stack(there));
        }
        player.displayClientMessage(Component.translatable(off ? "wrap.reikocars.off" : "wrap.reikocars.on", (off ? there : wrap).title()), true);
        car.level().playSound(null, car.getX(), car.getY() + 0.6, car.getZ(), off ? SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT : SoundEvents.UI_LOOM_TAKE_RESULT,
                SoundSource.PLAYERS, 1.0F, off ? 0.7F : 0.8F);
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        Wrap wrap = of(stack);
        return wrap == null ? super.getName(stack) : Component.translatable("item.reikocars.car_wrap.of", wrap.title());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Wrap wrap = of(stack);
        if (wrap == null) {
            tooltip.add(Component.translatable("item.reikocars.car_wrap.blank").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("item.reikocars.car_wrap.blank2").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        if (!wrap.author.isEmpty()) {
            tooltip.add(Component.translatable("item.reikocars.car_wrap.by", wrap.author).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("item.reikocars.car_wrap.put").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.reikocars.car_wrap.change").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.reikocars.car_wrap.copy").withStyle(ChatFormatting.DARK_GRAY));
    }
}
