package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.trailer.TrailerItem;
import com.reiko.cars.trailer.TrailerType;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** A trailer's frame, bare or with a trailer built on it. Put it down and it stands on jacks, ready for its parts. */
public final class CustomTrailerItem extends TrailerItem {
    public CustomTrailerItem(TrailerType type, Properties properties) {
        super(type, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Build build = CustomCarItem.build(stack);
        com.reiko.cars.chassis.TrailerDesign design = build.work().form().trailer();
        return design != null ? design.displayName() : build.isEmpty() ? super.getName(stack) : Component.translatable("entity.reikocars." + trailerType().id());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Build build = CustomCarItem.build(stack);
        TrailerFrame frame = TrailerFrame.of(trailerType(), build);
        if (build.isEmpty()) {
            if (frame.test() != null) {
                frame.test().lines(build.work().strength(Metalwork.Seam.JOINTS)).forEach(line -> tooltip.add(line.copy().withStyle(ChatFormatting.GRAY)));
            } else {
                tooltip.add(Component.translatable("item.reikocars." + trailerType().id() + ".about").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
            tooltip.add(Component.translatable(build.work().tacked() > 0 ? "chassis.reikocars.weld_it" : "item.reikocars.frame.build").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            TrailerStats stats = new TrailerStats(frame, build);
            stats.lines().forEach(line -> tooltip.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
            if (!stats.canRoll()) {
                tooltip.add(Component.translatable("item.reikocars.frame.unfinished", build.size(), stats.problems.size()).withStyle(ChatFormatting.GOLD));
            }
        }
        if (frame.design != null) {
            tooltip.addAll(com.reiko.cars.welding.Welding.lines(frame.design, build));
        }
        tooltip.addAll(Craft.lines(build));
        SimpleFluidContent fluid = stack.get(ModDataComponents.TANK_FLUID.get());
        if (fluid != null && !fluid.isEmpty()) {
            tooltip.add(Component.translatable("item.reikocars.tanker_trailer.holds", fluid.getAmount() / 1000, fluid.copy().getHoverName())
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        CarItem.addConditionLines(tooltip, CarItem.conditionOf(stack), part -> part == CarCondition.Part.TIRES && TrailerAssembly.tires(build) > 0
                || part == CarCondition.Part.BRAKES && build.has(PartSlot.TRAILER_BRAKES) || part == CarCondition.Part.BODY);
        Paint.addTo(tooltip, stack);
        tooltip.add(Component.translatable(frame.ball ? "item.reikocars.trailer.ball_hitch_hint" : "item.reikocars.trailer.hitch_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
