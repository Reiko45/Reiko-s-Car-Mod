package com.reiko.cars.bodyshop;

import com.reiko.cars.bodyshop.BodyShop.Does;
import com.reiko.cars.bodyshop.BodyShop.Job;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A tool for taking dents out by hand: a body hammer, a tin of filler, a sanding block, a can of touch-up paint or a patch kit. Holding the use key works it (see {@link BodyShop}). */
public final class BodyToolItem extends Item {
    public final Does does;
    private final String id;

    public BodyToolItem(String id, Does does, Properties properties) {
        super(properties);
        this.id = id;
        this.does = does;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Job job = hand == InteractionHand.MAIN_HAND ? BodyShop.job(player, stack) : null;
        if (job == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!job.can() && job.spot() < 0) {
            if (!level.isClientSide && job.no() != null) {
                player.displayClientMessage(job.no(), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        // (On a spot that needs nothing, it still starts: the next one over may.)
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int left) {
        if (entity instanceof Player player) {
            HandWork.tick(player, stack);
        }
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int left) {
        if (entity instanceof Player player) {
            HandWork.stop(player);
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return does == Does.HAMMER && with.is(net.minecraft.world.item.Items.IRON_INGOT) || does == Does.SAND && with.is(net.minecraft.world.item.Items.PAPER)
                || does == Does.PATCH && with.is(com.reiko.cars.registry.ModItems.FIBERGLASS_CLOTH.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 2; i++) {
            tooltip.add(Component.translatable("item.reikocars." + id + ".use" + i).withStyle(ChatFormatting.GRAY));
        }
    }
}
