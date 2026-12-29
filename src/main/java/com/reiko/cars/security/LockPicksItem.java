package com.reiko.cars.security;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Three picks and a bent bit of metal, in a leather roll: right-click a locked car with it. See {@link LockPicking}. */
public final class LockPicksItem extends Item {
    public LockPicksItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.reikocars.lock_picks.about").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.reikocars.lock_picks.whose").withStyle(ChatFormatting.DARK_GRAY));
    }
}
