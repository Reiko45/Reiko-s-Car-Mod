package com.reiko.cars.fuel;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.nitrous.NitrousKit;
import com.reiko.cars.service.ServiceWork;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A tin with every jet there is in it, a screwdriver and a plug spanner: right-click a car with carburetors that were built by hand to get the engine to like them, or one with nitrous that was
 * to say how much of that it gets. */
public final class JetKitItem extends Item {
    /** Opens its screen for a car: a client says how. */
    public static Consumer<CustomCar> openScreen = car -> {
    };

    public JetKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CarEntity at = hand != InteractionHand.MAIN_HAND || player.isPassenger() || player.isSpectator() ? null : ServiceWork.lookedAt(player);
        if (at == null) {
            return InteractionResultHolder.pass(stack);
        }
        Component no = Jetting.mayNot(player, at);
        if (no != null && NitrousKit.isAny(at)) { // (it's good for nitrous as well)
            no = NitrousKit.mayNot(player, at);
        }
        if (no != null) {
            if (player instanceof ServerPlayer worker) {
                if (at instanceof CustomCar car && (Jetting.isUnderHood(car) || NitrousKit.isUnderHood(car)) && !car.isMoving()) {
                    ServiceWork.liftHood(worker, car);
                    return InteractionResultHolder.sidedSuccess(stack, false);
                }
                player.displayClientMessage(no, true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (level.isClientSide) {
            openScreen.accept((CustomCar) at);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".use1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(getDescriptionId() + ".use2").withStyle(ChatFormatting.GRAY));
    }
}
