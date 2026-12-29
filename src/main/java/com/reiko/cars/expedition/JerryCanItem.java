package com.reiko.cars.expedition;

import com.reiko.cars.car.FuelType;
import com.reiko.cars.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * A Jerry Can: four buckets of anything that isn't hot, in one slot. It fills up at a pump, a hydrant or a pond, goes in a car like a bucket
 * would, and hangs on a car's rack ({@link Expedition}).
 */
public final class JerryCanItem extends Item {
    public static final int BUCKETS = 4;
    public static final int HOLDS = BUCKETS * FluidType.BUCKET_VOLUME;
    /** What would come out through the bottom of it, in kelvin: lava, say. */
    private static final int TOO_HOT = 450;

    /** What's in one, as far as anybody can tell by looking at it. (In this order: it's sent to clients, and picks the item's model.) */
    public enum Load {
        /** There isn't one there at all. */
        NONE, EMPTY, GASOLINE, DIESEL, WATER, OTHER;

        public static final Load[] ALL = values();
    }

    public JerryCanItem(Properties properties) {
        super(properties);
    }

    /** As a container of fluids, for whoever wants to put something in it. */
    public static FluidHandlerItemStack handler(ItemStack can) {
        return new FluidHandlerItemStack(ModDataComponents.CAN_FLUID, can, HOLDS) {
            @Override
            public boolean isFluidValid(int tank, FluidStack stack) {
                return canFillFluidType(stack);
            }

            @Override
            public boolean canFillFluidType(FluidStack fluid) {
                return fluid.getFluidType().getTemperature(fluid) < TOO_HOT;
            }
        };
    }

    public static FluidStack fluid(ItemStack can) {
        return can.getOrDefault(ModDataComponents.CAN_FLUID.get(), SimpleFluidContent.EMPTY).copy();
    }

    public static boolean isCan(ItemStack stack) {
        return stack.getItem() instanceof JerryCanItem;
    }

    public static Load load(ItemStack can) {
        if (!isCan(can)) {
            return Load.NONE;
        }
        FluidStack fluid = fluid(can);
        FuelType fuel = FuelType.of(fluid);
        return fluid.isEmpty() ? Load.EMPTY : fuel == FuelType.GASOLINE ? Load.GASOLINE : fuel == FuelType.DIESEL ? Load.DIESEL : fluid.is(FluidTags.WATER) ? Load.WATER : Load.OTHER;
    }

    /** Whole buckets of {@code fluid} that would still go in {@code stack}, if it's a can. */
    public static int bucketsThatFit(ItemStack stack, FluidStack fluid) {
        if (!isCan(stack) || fluid.isEmpty()) {
            return 0;
        }
        return handler(stack).fill(fluid.copyWithAmount(HOLDS), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE) / FluidType.BUCKET_VOLUME;
    }

    /** What's in {@code player}'s hand once {@code held} has been poured out, into {@code left}: as with any bucket, but there's never a second can. */
    public static ItemStack poured(ItemStack held, Player player, ItemStack left) {
        return isCan(held) ? player.hasInfiniteMaterials() ? held : left : ItemUtils.createFilledResult(held, player, left);
    }

    /** Out of a pond, a bucket at a time; or sneaking, all of it out on the ground. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (player.isSecondaryUseActive()) {
            if (fluid(held).isEmpty() || hit.getType() != HitResult.Type.BLOCK) {
                return InteractionResultHolder.pass(held);
            }
            if (!level.isClientSide) {
                held.remove(ModDataComponents.CAN_FLUID.get());
                level.playSound(null, player.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8F, 0.8F);
                player.displayClientMessage(Component.translatable("expedition.reikocars.can.poured_out"), true);
            }
            return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
        }
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(held);
        }
        BlockPos at = hit.getBlockPos();
        if (level.getFluidState(at).isEmpty() || !level.mayInteract(player, at) || !player.mayUseItemAt(at.relative(hit.getDirection()), hit.getDirection(), held)) {
            return InteractionResultHolder.pass(held);
        }
        FluidStack there = new FluidStack(level.getFluidState(at).getType(), FluidType.BUCKET_VOLUME);
        if (bucketsThatFit(held, there) < 1) {
            return InteractionResultHolder.pass(held);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(held);
        }
        FluidActionResult result = FluidUtil.tryPickUpFluid(held, player, level, at, hit.getDirection());
        if (!result.isSuccess()) {
            return InteractionResultHolder.fail(held);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        player.displayClientMessage(reading(result.getResult()), true);
        return InteractionResultHolder.consume(result.getResult());
    }

    /** "Gasoline: 3 of 4 buckets", or that it's empty. */
    public static Component reading(ItemStack can) {
        FluidStack fluid = fluid(can);
        if (fluid.isEmpty()) {
            return Component.translatable("expedition.reikocars.can.empty");
        }
        FuelType fuel = FuelType.of(fluid);
        return Component.translatable("expedition.reikocars.can.holds", fuel == null ? fluid.getHoverName() : fuel.displayName(), buckets(fluid.getAmount()), BUCKETS);
    }

    static String buckets(int millibuckets) {
        return millibuckets % 1000 == 0 ? String.valueOf(millibuckets / 1000) : String.format(java.util.Locale.ROOT, "%.1f", millibuckets / 1000.0);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(reading(stack).copy().withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.reikocars.jerry_can.tip").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        int amount = fluid(stack).getAmount();
        return amount > 0 && amount < HOLDS;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.max(1, Math.round(13.0F * fluid(stack).getAmount() / HOLDS));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return switch (load(stack)) {
            case GASOLINE -> 0xE0473C;
            case DIESEL -> 0xF0B429;
            case WATER -> 0x3F8FE0;
            default -> 0xB0B0B0;
        };
    }
}
