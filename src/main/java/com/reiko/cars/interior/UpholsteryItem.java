package com.reiko.cars.interior;

import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A roll of upholstery, off a Sewing Machine: right-click a custom car's seats, or whatever else of its inside is covered, to cover it in this. */
public final class UpholsteryItem extends Item {
    public UpholsteryItem(Properties properties) {
        super(properties);
    }

    public static Upholstery of(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.UPHOLSTERY.get(), Upholstery.PLAIN);
    }

    public static ItemStack roll(Upholstery cover, int count) {
        ItemStack stack = new ItemStack(ModItems.UPHOLSTERY.get(), count);
        stack.set(ModDataComponents.UPHOLSTERY.get(), cover);
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.reikocars.upholstery.of", of(stack).displayName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        of(stack).addTo(tooltip);
        tooltip.add(Component.translatable("item.reikocars.upholstery.use").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.reikocars.upholstery.all").withStyle(ChatFormatting.DARK_GRAY));
    }
}
