package com.reiko.cars.composite;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A {@link Mold}, with or without something lying in it. */
public final class MoldItem extends Item {
    public MoldItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Mold mold = Mold.of(stack);
        return mold == null ? super.getName(stack) : Component.translatable(mold.isEmpty() ? "item.reikocars.panel_mold.of" : mold.layup().baked() ? "item.reikocars.panel_mold.baked" : "item.reikocars.panel_mold.wet",
                mold.part().displayName());
    }

    /** "1:05". */
    public static Component time(long ticks) {
        long seconds = (ticks + 19L) / 20L;
        return Component.literal(seconds / 60L + ":" + (seconds % 60L < 10L ? "0" : "") + seconds % 60L);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Mold mold = Mold.of(stack);
        if (mold == null) {
            tooltip.add(Component.translatable("item.reikocars.panel_mold.about").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (mold.shape() != null) {
            tooltip.add(Component.translatable("item.reikocars.panel_mold.shaped").withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("item.reikocars.panel_mold.fine", mold.fine()).withStyle(mold.fine() >= 78 ? ChatFormatting.GREEN : mold.fine() >= 50 ? ChatFormatting.YELLOW : ChatFormatting.RED));
        tooltip.add(Component.translatable("item.reikocars.panel_mold.pulls", mold.pulls()).withStyle(ChatFormatting.GRAY));
        Mold.Layup layup = mold.layup();
        if (layup == null) {
            tooltip.add(Component.translatable("item.reikocars.panel_mold.empty").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        layup.composite().addTo(tooltip, mold.part(), true);
        long left = layup.left(context.level() == null ? layup.since() : context.level().getGameTime());
        tooltip.add(left > 0L ? Component.translatable("item.reikocars.panel_mold.hardens", time(left)).withStyle(ChatFormatting.YELLOW)
                : Component.translatable("item.reikocars.panel_mold.hard").withStyle(ChatFormatting.GREEN));
    }
}
