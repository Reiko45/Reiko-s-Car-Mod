package com.reiko.cars.tune;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.registry.ModDataComponents;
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

/**
 * What goes with an engine computer: a Tuning Laptop, that everything in it is set from, by the car or from a seat in it; and a Plug-In Harness, which saves
 * wiring one up by hand.
 */
public final class LaptopItem extends Item {
    private final boolean harness;
    /** Opens its screen for a car: a client says how. */
    public static Consumer<CustomCar> openScreen = car -> {
    };

    public LaptopItem(boolean harness, Properties properties) {
        super(properties);
        this.harness = harness;
    }

    /** The files on the laptop {@code player} has in their hand, or none. */
    public static List<TuneFile> files(Player player) {
        return held(player).getOrDefault(ModDataComponents.TUNE_FILES.get(), List.of());
    }

    static ItemStack held(Player player) {
        return isLaptop(player.getMainHandItem()) ? player.getMainHandItem() : isLaptop(player.getOffhandItem()) ? player.getOffhandItem() : ItemStack.EMPTY;
    }

    static boolean isLaptop(ItemStack stack) {
        return stack.getItem() instanceof LaptopItem item && !item.harness;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CarEntity at = player.getVehicle() instanceof CarEntity in ? in : player.isPassenger() || player.isSpectator() ? null : ServiceWork.lookedAt(player);
        if (at == null) {
            return InteractionResultHolder.pass(stack);
        }
        Component no = Tuning.mayNot(player, at);
        if (no != null) {
            if (!level.isClientSide) {
                player.displayClientMessage(no, true);
            }
            return InteractionResultHolder.fail(stack);
        }
        CustomCar car = (CustomCar) at;
        if (harness) {
            if (player instanceof ServerPlayer worker) {
                Tuning.plugIn(worker, car, stack);
            }
        } else if (level.isClientSide) {
            openScreen.accept(car);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".use1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(getDescriptionId() + ".use2").withStyle(ChatFormatting.GRAY));
        for (TuneFile file : stack.getOrDefault(ModDataComponents.TUNE_FILES.get(), List.<TuneFile>of())) {
            tooltip.add(Component.literal(" " + file.name()).withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
