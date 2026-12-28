package com.reiko.cars.custom;

import com.reiko.cars.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;

/** A part for a custom car, off it. It goes on by hand: right-click the car with it (see {@link Assembly}). */
public final class CustomPartItem extends Item {
    private final CustomPart part;

    public CustomPartItem(CustomPart part, Properties properties) {
        super(properties);
        this.part = part;
    }

    public CustomPart part() {
        return part;
    }

    /** The part in {@code stack}, or null if it's something else. */
    @org.jetbrains.annotations.Nullable
    public static CustomPart of(ItemStack stack) {
        return stack.getItem() instanceof CustomPartItem item ? item.part : null;
    }

    public static Grade grade(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.GRADE.get(), Grade.STOCK);
    }

    public static ItemStack withGrade(ItemStack stack, Grade grade) {
        if (grade == Grade.STOCK) {
            stack.remove(ModDataComponents.GRADE.get());
        } else {
            stack.set(ModDataComponents.GRADE.get(), grade);
        }
        return stack;
    }

    public static int color(ItemStack stack) {
        CustomPart part = of(stack);
        return DyedItemColor.getOrDefault(stack, part == null ? Fitted.PRIMER : part.factoryColor()) & 0xFFFFFF;
    }

    /** {@code stack}'s part as it goes on a car, with {@code bolts} of its bolts tight. */
    public static Fitted fitted(ItemStack stack, int bolts) {
        return new Fitted(of(stack), grade(stack), bolts, color(stack), stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY),
                stack.getOrDefault(ModDataComponents.SETTING.get(), 0));
    }

    /** Whether {@code stack} is an engine built up from its block, with nothing missing or loose. */
    public static boolean isBuilt(ItemStack stack) {
        return stack.has(ModDataComponents.BUILD.get()) && of(stack) != null && Engines.isFinished(fitted(stack, 0));
    }

    /** {@code fitted}, taken off, as an item. */
    public static ItemStack stack(Fitted fitted) {
        ItemStack stack = withGrade(new ItemStack(com.reiko.cars.registry.ModItems.customPart(fitted.part())), fitted.grade());
        if (fitted.color() != fitted.part().factoryColor()) {
            stack.set(DataComponents.DYED_COLOR, new DyedItemColor(fitted.color(), false));
        }
        if (!fitted.inside().isEmpty()) {
            stack.set(ModDataComponents.BUILD.get(), fitted.inside());
        }
        if (fitted.setting() != 0) {
            stack.set(ModDataComponents.SETTING.get(), fitted.setting());
        }
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        Grade grade = grade(stack);
        Component name = stack.has(ModDataComponents.BUILD.get()) ? Engines.name(fitted(stack, 0)) : super.getName(stack);
        return grade == Grade.STOCK ? name : Component.translatable("item.reikocars.graded", grade.displayName(), name).withStyle(grade.style);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(part.about().copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        if (part.isBlock()) {
            PartText.engine(fitted(stack, 0), flag.hasShiftDown()).forEach(tooltip::add);
        } else {
            PartText.stats(part, grade(stack)).forEach(line -> tooltip.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
        }
        Integer setting = stack.get(ModDataComponents.SETTING.get());
        if (setting != null) {
            tooltip.add(Component.translatable("item.reikocars.part.setting", (setting > 0 ? "+" : "") + setting).withStyle(ChatFormatting.GRAY));
        }
        Float condition = stack.get(ModDataComponents.PART_CONDITION.get());
        if (condition != null) {
            tooltip.add(Component.translatable("item.reikocars.car.condition", Math.round(condition * 100) + "%").withStyle(ChatFormatting.GRAY));
        }
        Float charge = part.kind() == PartKind.BATTERY ? stack.get(ModDataComponents.CHARGE.get()) : part.kind() == PartKind.NITROUS
                ? stack.get(ModDataComponents.NITROUS.get()) : null;
        if (charge != null) {
            tooltip.add(Component.translatable("item.reikocars.part.charge", Math.round(charge * 100)).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("item.reikocars.part.fits", part.kind().displayName()).withStyle(ChatFormatting.DARK_GRAY));
        if (part.isBlock() ? !isBuilt(stack) : part.group() == PartKind.Group.ENGINE) {
            tooltip.add(Component.translatable("item.reikocars.part.on_stand").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
