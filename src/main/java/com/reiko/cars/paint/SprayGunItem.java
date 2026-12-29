package com.reiko.cars.paint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A spray gun, to paint a custom car or an engine by hand, one part at a time (see {@link com.reiko.cars.custom.Assembly#paint}). It's
 * filled at a Paint Booth. A car from the factory has no parts to do one by one, and takes all that's in a full one.
 */
public final class SprayGunItem extends Item {
    /** How many parts a full one paints. */
    public static final int FULL = 8;

    /** What's in one: a {@link Paint}, and enough of it for {@code left} parts. */
    public record Load(int paint, int left) {
        public static final Codec<Load> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("paint").forGetter(Load::paint),
                Codec.intRange(1, FULL).fieldOf("left").forGetter(Load::left)).apply(instance, Load::new));
        public static final StreamCodec<ByteBuf, Load> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, Load::paint, ByteBufCodecs.VAR_INT, Load::left, Load::new);

        public Load {
            paint = Paint.tidy(paint);
        }
    }

    public SprayGunItem(Properties properties) {
        super(properties);
    }

    /** What's in {@code stack}, or null if it's empty, or isn't one. */
    @Nullable
    public static Load load(ItemStack stack) {
        return stack.getItem() instanceof SprayGunItem ? stack.get(ModDataComponents.SPRAY.get()) : null;
    }

    public static ItemStack filled(ItemStack gun, int paint) {
        gun.set(ModDataComponents.SPRAY.get(), new Load(paint, FULL));
        return gun;
    }

    /** Uses up enough of what's in {@code gun} for {@code parts} parts. */
    public static void spend(ItemStack gun, Player player, int parts) {
        Load load = load(gun);
        if (load != null && !player.hasInfiniteMaterials()) {
            if (load.left > parts) {
                gun.set(ModDataComponents.SPRAY.get(), new Load(load.paint, load.left - parts));
            } else {
                gun.remove(ModDataComponents.SPRAY.get());
            }
        }
    }

    /** The gun {@code player} would fill with {@code paint}: the one in hand, or else any they have; null if there's none that isn't full of it already. */
    @Nullable
    public static ItemStack toFill(Player player, int paint) {
        ItemStack found = null;
        for (int i = -1; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = i < 0 ? player.getMainHandItem() : player.getInventory().getItem(i);
            Load load = load(stack);
            if (stack.getItem() instanceof SprayGunItem && !(load != null && load.left == FULL && load.paint == Paint.tidy(paint))) {
                if (i < 0 || load == null) {
                    return stack;
                }
                found = found == null ? stack : found;
            }
        }
        return found;
    }

    /** A puff of what's in the gun at {@code at}, for everyone near to see and hear. */
    public static void puff(Level level, Vec3 at, int paint) {
        level.playSound(null, at.x, at.y, at.z, ModSounds.SPRAY.get(), SoundSource.PLAYERS, 0.7F, 1.1F + level.random.nextFloat() * 0.15F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(PaintBoothBlockEntity.dust(paint, 1.0F), at.x, at.y, at.z, 14, 0.18, 0.12, 0.18, 0.0);
        }
    }

    /** Sprays a car from the factory all over, if there's enough in {@code gun} for it. */
    public static InteractionResult useOn(CarEntity car, Player player, ItemStack gun) {
        Load load = load(gun);
        Component no = load == null ? Component.translatable("item.reikocars.spray_gun.empty_now")
                : !car.canManage(player) ? Component.translatable("car.reikocars.not_yours", car.ownerName())
                : load.left < FULL && !player.hasInfiniteMaterials() ? Component.translatable("item.reikocars.spray_gun.too_little") : null;
        if (no != null) {
            if (!car.level().isClientSide) {
                player.displayClientMessage(no, true);
            }
            return InteractionResult.sidedSuccess(car.level().isClientSide);
        }
        if (!car.level().isClientSide && (car.color() != load.paint || com.reiko.cars.bodyshop.BodyShop.wantsPaint(car))) {
            car.setColor(load.paint);
            com.reiko.cars.bodyshop.BodyShop.paintedOver(car);
            spend(gun, player, FULL);
            for (int i = -1; i <= 1; i++) {
                puff(car.level(), car.position().add(car.forward().scale(i * car.length() * 0.3)).add(0.0, car.carType().height * 0.6, 0.0), load.paint);
            }
            if (player instanceof ServerPlayer painter) {
                PaintBoothBlockEntity.sprayed(painter, Paint.finish(load.paint));
                if (Paint.finish(load.paint) == PaintFinish.CHROME) {
                    CarAdvancements.award(painter, "all_chrome");
                }
            }
        }
        return InteractionResult.sidedSuccess(car.level().isClientSide);
    }

    // ---- how it looks in the inventory ----

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return load(stack) != null;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        Load load = load(stack);
        return load == null ? 0 : Math.round(13.0F * load.left / FULL);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        Load load = load(stack);
        return load == null ? 0 : Paint.rgb(load.paint);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Load load = load(stack);
        if (load == null) {
            tooltip.add(Component.translatable("item.reikocars.spray_gun.empty").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Paint.swatch(load.paint));
            tooltip.add(Component.translatable(load.left == 1 ? "item.reikocars.spray_gun.left_one" : "item.reikocars.spray_gun.left", load.left).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("item.reikocars.spray_gun.use").withStyle(ChatFormatting.GRAY));
    }
}
