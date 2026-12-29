package com.reiko.cars.welding;

import com.reiko.cars.welding.Torch.Job;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A tool for a custom car's metal: what the use key does with it depends on what it's pointed at (see {@link Torch#job}). */
public abstract class HeldToolItem extends Item {
    /** How long after one thing that's done at once the next can be, in ticks, if the key's held. */
    private static final int AGAIN = 8;
    private final String id;

    protected HeldToolItem(String id, Properties properties) {
        super(properties);
        this.id = id;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Job job = hand == InteractionHand.MAIN_HAND ? Torch.job(player, stack) : null;
        if (job == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (job.no() != null || job.does() == null) {
            if (!level.isClientSide && job.no() != null) {
                player.displayClientMessage(job.no(), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (job.does().isHeld()) {
            Torch.start(player, job);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        if (player instanceof ServerPlayer worker) {
            Welding.doNow(worker, job, stack);
        }
        player.getCooldowns().addCooldown(this, AGAIN);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int left) {
        if (entity instanceof Player player) {
            Torch.tick(player, stack);
        }
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int left) {
        if (entity instanceof Player player) {
            Torch.stop(player);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= lines(); i++) {
            tooltip.add(Component.translatable("item.reikocars." + id + ".use" + i).withStyle(ChatFormatting.GRAY));
        }
    }

    /** How many lines there are to say what it's for. */
    protected int lines() {
        return 2;
    }
}
