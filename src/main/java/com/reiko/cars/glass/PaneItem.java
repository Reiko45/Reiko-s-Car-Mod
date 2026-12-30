package com.reiko.cars.glass;

import com.reiko.cars.custom.Craft;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

/** A pane of glass that somebody's cut to their own design. Held up to a custom car it goes in one of its windows, or in a hole that's cut for it. */
public final class PaneItem extends Item {
    public PaneItem(Properties properties) {
        super(properties);
    }

    /** The design {@code stack}'s made to; null for anything else. */
    @Nullable
    public static PaneDesign of(ItemStack stack) {
        return stack.getItem() instanceof PaneItem ? stack.getOrDefault(ModDataComponents.PANE.get(), PaneDesign.plain()) : null;
    }

    public static Craft craft(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CRAFT.get(), Craft.NONE);
    }

    /** What's in hand, as it'd be in a car. */
    @Nullable
    public static Glazing.Pane pane(ItemStack stack) {
        PaneDesign design = of(stack);
        return design == null ? null : new Glazing.Pane(design, craft(stack), false);
    }

    public static ItemStack stack(PaneDesign design, Craft craft) {
        ItemStack stack = new ItemStack(ModItems.WINDOW_GLASS.get());
        stack.set(ModDataComponents.PANE.get(), design);
        if (!craft.equals(Craft.NONE)) {
            stack.set(ModDataComponents.CRAFT.get(), craft);
        }
        return stack;
    }

    /** Whether {@code stack} is something for a car's windows: a pane to put in one, or what takes them out. Where on the car, the client says (see {@link com.reiko.cars.network.GlazePayload}). */
    public static boolean isForWindows(ItemStack stack) {
        return stack.getItem() instanceof PaneItem || stack.is(ModItems.SUCTION_CUPS.get());
    }

    public static InteractionResult useOn(Player player, InteractionHand hand) {
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        return craft(stack).on(of(stack).displayName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        PaneDesign design = of(stack);
        tooltip.add(Component.translatable("item.reikocars.window_glass.size", design.wide, design.tall).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.reikocars.window_glass.lets", Math.round(design.lets() * 100.0F), design.trim.displayName()).withStyle(ChatFormatting.GRAY));
        Craft craft = craft(stack);
        if (craft.isSigned()) {
            tooltip.add(craft.signature().copy().withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.translatable("item.reikocars.window_glass.use").withStyle(ChatFormatting.DARK_GRAY));
        if (design.opens) {
            tooltip.add(Component.translatable("item.reikocars.window_glass.opens").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
