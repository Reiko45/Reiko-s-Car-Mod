package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.tuning.Livery;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A frame, bare or with a car built on it. Put it down and it stands on jacks, ready for its parts. */
public final class CustomCarItem extends CarItem {
    public CustomCarItem(CarType type, Properties properties) {
        super(type, properties);
    }

    public static Build build(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY);
    }

    /** How rusty the frame is (see {@link Rust}). */
    public static int rust(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.RUST.get(), Rust.CLEAN);
    }

    public static Past past(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PAST.get(), Past.NEW);
    }

    @Override
    public Component getName(ItemStack stack) {
        Build build = build(stack);
        return build.isEmpty() && build.work().form().isPlain() ? super.getName(stack) : CustomCar.kindName(carType(), build, past(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        com.reiko.cars.badge.Badges.addTo(tooltip, stack);
        com.reiko.cars.wrap.Wrap.addTo(tooltip, stack);
        Build build = build(stack);
        FrameKind frame = FrameKind.of(build.work().form().design(), carType());
        BuildStats stats = new BuildStats(frame, build);
        if (build.isEmpty()) {
            if (frame.test() != null) {
                frame.test().lines(build.work().strength(Metalwork.Seam.JOINTS)).forEach(line -> tooltip.add(line.copy().withStyle(ChatFormatting.GRAY)));
            } else {
                tooltip.add(Component.translatable("item.reikocars." + carType().id() + ".about").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
            tooltip.add(Component.translatable("item.reikocars.frame.stats", frame.seats.size(), frame.bay).withStyle(ChatFormatting.DARK_AQUA));
            tooltip.add(Component.translatable(build.work().tacked() > 0 ? "chassis.reikocars.weld_it" : "item.reikocars.frame.build").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            stats.lines().forEach(line -> tooltip.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
            if (stats.canRun()) {
                int percent = (int) Math.round(fuelOf(stack) / Math.max(1.0, stats.tank) * 100.0);
                tooltip.add((stats.fuel.isElectric() ? Component.translatable("item.reikocars.car.battery", percent)
                        : Component.translatable("item.reikocars.car.fuel", stats.fuel.displayName(), percent)).withStyle(ChatFormatting.GRAY));
                if (stats.hybrid != null) { // the other one: a hybrid's pack, or a range extender's tank
                    int other = Math.round(stack.getOrDefault(ModDataComponents.RESERVE.get(), 1.0F) * 100.0F);
                    tooltip.add((stats.hybrid.isExtended() ? Component.translatable("item.reikocars.car.fuel", com.reiko.cars.car.FuelType.GASOLINE.displayName(), other)
                            : Component.translatable("item.reikocars.car.pack", other)).withStyle(ChatFormatting.GRAY));
                }
            } else {
                tooltip.add(Component.translatable("item.reikocars.frame.unfinished", build.size(), stats.problems.size()).withStyle(ChatFormatting.GOLD));
            }
        }
        tooltip.addAll(com.reiko.cars.welding.Welding.lines(carType(), build));
        tooltip.addAll(Craft.lines(build));
        int rusty = build.rusty() + (rust(stack) > Rust.CLEAN ? 1 : 0);
        if (rusty > 0) {
            tooltip.add(Component.translatable("custom.reikocars.rusty_parts", rusty).withStyle(ChatFormatting.GOLD));
        }
        if (past(stack) == Past.RESTORED) {
            tooltip.add(Component.translatable("custom.reikocars.was_wreck").withStyle(ChatFormatting.GREEN));
        }
        addConditionLines(tooltip, conditionOf(stack), part -> part != CarCondition.Part.OIL || !stats.fuel.isElectric());
        com.reiko.cars.paint.Paint.addTo(tooltip, stack);
        String plate = stack.get(ModDataComponents.PLATE.get());
        if (plate != null && !plate.isEmpty()) {
            tooltip.add(Component.translatable("item.reikocars.car.plate", plate).withStyle(ChatFormatting.GRAY));
        }
        Livery livery = stack.get(ModDataComponents.LIVERY.get());
        if (livery != null && livery.number() > 0) {
            tooltip.add(Component.translatable("item.reikocars.car.race_number", livery.number()).withStyle(ChatFormatting.GRAY));
        }
        if (stack.has(ModDataComponents.LOCK.get())) {
            tooltip.add(Component.translatable("item.reikocars.car.keyed").withStyle(ChatFormatting.DARK_GRAY));
        }
        float dirt = stack.getOrDefault(ModDataComponents.DIRT.get(), 0.0F);
        if (dirt >= 0.1F) {
            tooltip.add(com.reiko.cars.wash.Dirt.describe(dirt));
        }
        com.reiko.cars.care.Detailing.addTo(tooltip, stack);
    }
}
