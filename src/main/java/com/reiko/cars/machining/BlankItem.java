package com.reiko.cars.machining;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A {@link Blank}, to carry from the Parts Bench to the machines and from one to the other. */
public final class BlankItem extends Item {
    public BlankItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Blank blank = Blank.of(stack);
        return blank == null ? super.getName(stack)
                : Component.translatable(blank.next() == null ? "item.reikocars.machinist_blank.unmarked" : blank.isCast() ? "item.reikocars.machinist_blank.casting" : "item.reikocars.machinist_blank.of", blank.finished().getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Blank blank = Blank.of(stack);
        if (blank == null) {
            tooltip.add(Component.translatable("item.reikocars.machinist_blank.about").withStyle(ChatFormatting.GRAY));
            return;
        }
        List<Operation> steps = blank.steps();
        if (blank.isCast()) {
            tooltip.add(Component.translatable("item.reikocars.machinist_blank.cast", blank.cast()).withStyle(ChatFormatting.GREEN));
        }
        for (int i = 0; i < steps.size(); i++) {
            Operation step = steps.get(i);
            if (i < blank.scores().size()) {
                tooltip.add(Component.translatable("item.reikocars.machinist_blank.done", step.displayName(), blank.scores().get(i)).withStyle(ChatFormatting.GREEN));
            } else {
                tooltip.add(Component.translatable("item.reikocars.machinist_blank.step", step.displayName(), step.machine().displayName())
                        .withStyle(i == blank.scores().size() ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
            }
        }
        if (blank.next() == null) {
            tooltip.add(Component.translatable("item.reikocars.machinist_blank.mark").withStyle(ChatFormatting.YELLOW));
        }
        if (!blank.name().isEmpty()) {
            tooltip.add(Component.translatable("item.reikocars.machinist_blank.started_by", blank.name()).withStyle(ChatFormatting.GRAY));
        }
    }

    /** How far along it is, for its picture: 0 uncut, 1 partly cut, 2 only wanting a name on it. */
    public static float progress(ItemStack stack) {
        Blank blank = Blank.of(stack);
        return blank == null || blank.isUncut() ? 0.0F : blank.next() == null ? 1.0F : 0.5F;
    }
}
