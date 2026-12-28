package com.reiko.cars.custom;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Tightens the bolts on a custom car's parts, and takes them off again. Any mod's wrench does (BuildCraft's too). */
public final class WrenchItem extends Item {
    public static final TagKey<Item> WRENCHES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/wrench"));

    public WrenchItem(Properties properties) {
        super(properties);
    }

    public static boolean isWrench(ItemStack stack) {
        return stack.is(WRENCHES);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.reikocars.car_wrench.tighten").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.reikocars.car_wrench.loosen").withStyle(ChatFormatting.GRAY));
    }
}
