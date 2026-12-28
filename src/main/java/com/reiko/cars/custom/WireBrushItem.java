package com.reiko.cars.custom;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Takes the rust off a wreck's parts, on the car (see {@link Assembly#brush}) or off it, in a crafting grid ({@link BrushingRecipe}). */
public final class WireBrushItem extends Item {
    public WireBrushItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.reikocars.wire_brush.car").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.reikocars.wire_brush.part").withStyle(ChatFormatting.GRAY));
    }
}
