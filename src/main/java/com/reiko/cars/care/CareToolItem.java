package com.reiko.cars.care;

import com.reiko.cars.care.Detailing.Does;
import com.reiko.cars.care.Detailing.Job;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Something for looking after paint: a clay bar, a polisher, wax, ceramic coating or a microfiber cloth. Holding the use key and looking along the car works it (see {@link Detailing}). */
public final class CareToolItem extends Item {
    public final Does does;
    private final String id;

    public CareToolItem(String id, Does does, Properties properties) {
        super(properties);
        this.id = id;
        this.does = does;
    }

    /** Whether {@code held} works on a car's body by being held against it: a click with it isn't for the car's doors. */
    public static boolean isHandTool(ItemStack held) {
        return held.getItem() instanceof CareToolItem || held.getItem() instanceof com.reiko.cars.bodyshop.BodyToolItem;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Job job = hand == InteractionHand.MAIN_HAND ? Detailing.job(player, stack) : null;
        if (job == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!job.can() && job.patch() < 0) {
            if (!level.isClientSide && job.no() != null) {
                player.displayClientMessage(job.no(), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        // (On a patch that needs nothing, it still starts: the next one over may.)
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
            CareHands.tick(player, stack);
        }
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int left) {
        if (entity instanceof Player player) {
            CareHands.stop(player);
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return does == Does.POLISH && with.is(Items.IRON_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 2; i++) {
            tooltip.add(Component.translatable("item.reikocars." + id + ".use" + i).withStyle(ChatFormatting.GRAY));
        }
    }
}
