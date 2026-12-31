package com.reiko.cars.service;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.service.ServiceWork.Job;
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

/** Something a custom car's serviced with: a tool, or the new part itself. Holding the use key on the place it's for does the job (see {@link ServiceWork}). */
public final class ServiceItem extends Item {
    /** What it's for. */
    public enum Kind {
        SCAN_TOOL, SOCKET_WRENCH, PLUG, GLOW_PLUG, BELT, OIL_FILTER, AIR_FILTER, PAN, COIL, FAULT_PART, OIL, PADS, PACKING;

        public boolean isTool() {
            return this == SCAN_TOOL || this == SOCKET_WRENCH;
        }
    }

    public final Kind kind;

    public ServiceItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    /** Whether clicking on {@code car} with {@code held} is for that to deal with. (There's nothing to do to a ready-made one with oil or brake pads but take it to a Repair Bench.) */
    public static boolean isFor(ItemStack held, CarEntity car) {
        return held.getItem() instanceof com.reiko.cars.tune.LaptopItem || held.getItem() instanceof com.reiko.cars.fuel.JetKitItem || held.getItem() instanceof ServiceItem item && (car instanceof com.reiko.cars.custom.CustomCar || item.kind != Kind.OIL && item.kind != Kind.PADS);
    }

    /** Opens the scan tool's screen for a car: a client says how. */
    public static java.util.function.Consumer<CarEntity> openScanner = car -> {
    };

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (kind == Kind.SCAN_TOOL && hand == InteractionHand.MAIN_HAND && player.getVehicle() instanceof CarEntity car) { // plugged in under the dashboard
            if (level.isClientSide) {
                openScanner.accept(car);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (hand != InteractionHand.MAIN_HAND || player.isPassenger() || player.isSpectator()) {
            return InteractionResultHolder.pass(stack);
        }
        Job job = ServiceWork.job(player, stack);
        if (kind == Kind.SCAN_TOOL && (job == null || job.place() == null || player.isShiftKeyDown())) {
            CarEntity car = job == null || job.car() == null ? ServiceWork.lookedAt(player) : job.car();
            if (car != null) {
                if (level.isClientSide) {
                    openScanner.accept(car);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
        }
        if (job == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (job.lifts()) {
            if (!level.isClientSide) {
                ServiceWork.liftHood((net.minecraft.server.level.ServerPlayer) player, job.car());
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!job.can()) {
            if (!level.isClientSide && job.no() != null) {
                player.displayClientMessage(job.no(), true);
            }
            return InteractionResultHolder.fail(stack);
        }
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
            ServiceHands.tick(player, stack);
        }
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int left) {
        if (entity instanceof Player player) {
            ServiceHands.stop(player);
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return kind == Kind.SOCKET_WRENCH && with.is(net.minecraft.world.item.Items.IRON_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String id = getDescriptionId();
        PlugLook look = stack.get(ModDataComponents.PLUG_LOOK.get());
        if (look != null) {
            tooltip.add(look.says().copy().withStyle(look == PlugLook.TAN ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        }
        Float life = stack.get(ModDataComponents.PART_CONDITION.get());
        if (life != null) {
            tooltip.add(Component.translatable("service.reikocars.life", Math.round(life * 100.0F)).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(id + ".use1").withStyle(ChatFormatting.GRAY));
        if (kind.isTool() || kind == Kind.OIL || kind == Kind.PADS || kind == Kind.PAN) {
            tooltip.add(Component.translatable(id + ".use2").withStyle(ChatFormatting.GRAY));
        }
    }
}
