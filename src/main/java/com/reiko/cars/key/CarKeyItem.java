package com.reiko.cars.key;

import com.reiko.cars.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A key cut for one car or trailer (see {@link CarKeys}). Right-click to lock or unlock it from a distance. One that's been made at a Key Bench looks like whatever its
 * maker had in mind (see {@link KeyWork}), and one that's a valet key only does what its owner lets it (see {@link Valets}).
 */
public final class CarKeyItem extends Item {
    public CarKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        CarKey key = stack.get(ModDataComponents.CAR_KEY.get());
        if (key == null) {
            return super.getName(stack);
        }
        Component name = Component.translatable(key.isValet() ? "item.reikocars.car_key.valet_of" : "item.reikocars.car_key.of", Component.translatable(key.vehicle()));
        KeyWork work = KeyWork.of(stack);
        return work == null ? name : work.craft().on(name);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (player.isSecondaryUseActive()) {
                com.reiko.cars.security.Fob.open(serverPlayer, hand);
            } else {
                CarKeys.fob(serverPlayer, stack);
            }
        }
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CarKey key = stack.get(ModDataComponents.CAR_KEY.get());
        KeyWork work = KeyWork.of(stack);
        if (work != null) {
            tooltip.add(work.design().displayName().copy().withStyle(ChatFormatting.GRAY));
            if (work.craft().isSigned()) {
                tooltip.add(work.craft().signature().copy().withStyle(ChatFormatting.YELLOW));
            }
        }
        if (key != null && key.isValet()) {
            tooltip.add((key.valet().get().isEmpty() ? Component.translatable("item.reikocars.car_key.valet") : Component.translatable("item.reikocars.car_key.valet_named", key.valet().get()))
                    .withStyle(ChatFormatting.GOLD));
        }
        if (key != null && !key.owner().isEmpty()) {
            tooltip.add(Component.translatable("item.reikocars.car_key.owner", key.owner()).withStyle(ChatFormatting.GRAY));
        }
        double reach = work == null ? CarKeys.FOB_RANGE : work.reach(CarKeys.FOB_RANGE);
        tooltip.add(Component.translatable("item.reikocars.car_key.fob", (int) reach).withStyle(ChatFormatting.DARK_GRAY));
        if (work != null && work.sticks() > 0) {
            tooltip.add(Component.translatable("item.reikocars.car_key.sticks").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable("item.reikocars.car_key.more").withStyle(ChatFormatting.DARK_GRAY));
        if (key == null || !key.isValet()) {
            tooltip.add(Component.translatable("item.reikocars.car_key.rekey").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
