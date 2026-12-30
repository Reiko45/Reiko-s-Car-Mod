package com.reiko.cars.setup;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.offroad.Terrain;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;

/** A Tire Pyrometer: pointed at a tire that's just been driven on, it says how hot that is at its inside edge, its middle and its outside edge, and so whether it's been standing flat on the road. */
public final class PyrometerItem extends Item {
    private static final String[] WHEELS = {"front_left", "front_right", "rear_left", "rear_right"};

    public PyrometerItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, lines, flag);
    }

    /** {@code player} pointing one at {@code car}: at whichever wheel is nearest to where they're looking. */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        if (car.hasPassenger(player) || player.getCooldowns().isOnCooldown(player.getItemInHand(hand).getItem())) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer server) {
            TireHeat.Reading reading = car.tireHeat().read(car, wheel(car, player));
            car.level().playSound(null, car.getX(), car.getY() + 0.5, car.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.4F, 1.8F);
            for (Component line : lines(reading)) {
                server.displayClientMessage(line, false);
            }
            if (car instanceof com.reiko.cars.custom.CustomCar custom && custom.brakes().stopping().discs.get(reading.wheel()).shows()) {
                int warp = custom.brakes().stopping().discs.get(reading.wheel()).warp();
                server.displayClientMessage(Component.translatable(warp > 0 ? "brakes.reikocars.pyrometer.warped" : "brakes.reikocars.pyrometer", heat(custom.brakes().heat(reading.wheel())),
                        String.format(Locale.ROOT, "%.2f", com.reiko.cars.brakes.Warp.runout(warp) / 100.0F)).withStyle(warp > 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY), false);
            }
            if (reading.warm() && reading.verdict() == 0 && car.handling().cornering > 1.0) {
                CarAdvancements.award(server, "even_tires");
            }
        }
        player.getCooldowns().addCooldown(player.getItemInHand(hand).getItem(), 10);
        return InteractionResult.sidedSuccess(car.level().isClientSide);
    }

    /** The wheel that {@code player}'s line of sight goes nearest to. */
    static int wheel(CarEntity car, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        int best = 0;
        double nearest = Double.MAX_VALUE;
        for (int wheel = 0; wheel < 4; wheel++) {
            Vec3 to = Terrain.at(car, Terrain.foot(car, wheel)).add(0.0, car.wheelRadius(), 0.0).subtract(eye);
            double along = Math.max(0.0, to.dot(way));
            double off = to.distanceTo(way.scale(along)) + 0.15 * along;
            if (off < nearest) {
                nearest = off;
                best = wheel;
            }
        }
        return best;
    }

    /** What it says, in a line or two. */
    public static List<Component> lines(TireHeat.Reading reading) {
        Component where = Component.translatable("setup.reikocars.wheel." + WHEELS[reading.wheel()]);
        if (!reading.warm()) {
            return List.of(Component.translatable("setup.reikocars.pyrometer.cold", where).withStyle(ChatFormatting.GRAY));
        }
        String verdict = reading.verdict() < 0 ? "inside" : reading.verdict() > 0 ? "outside" : "even";
        MutableComponent says = Component.translatable("setup.reikocars.pyrometer." + verdict);
        return List.of(Component.translatable("setup.reikocars.pyrometer.reads", where, heat(reading.inside()), heat(reading.middle()), heat(reading.outside())),
                says.withStyle(reading.verdict() == 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
    }

    /** "84°", in the color of how hot that is. */
    private static Component heat(double degrees) {
        float hot = (float) Mth.clamp((degrees - 30.0) / 80.0, 0.0, 1.0);
        return Component.literal(String.format(Locale.ROOT, "%.0f°C", degrees)).withColor(Mth.hsvToRgb(0.58F * (1.0F - hot), 0.65F, 1.0F));
    }
}
