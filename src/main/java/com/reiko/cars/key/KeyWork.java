package com.reiko.cars.key;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.registry.ModDataComponents;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What there is to a key that somebody's made themselves, besides which lock it's for (that's {@link CarKey}).
 *
 * @param blade how its blade came out, cut by cut (see {@link Cutting#profile})
 * @param badge the badge on it, if there's a place for one
 */
public record KeyWork(KeyDesign design, Craft craft, String blade, Optional<Badge> badge) {
    public static final Codec<KeyWork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            KeyDesign.CODEC.fieldOf("design").forGetter(KeyWork::design),
            Craft.CODEC.optionalFieldOf("craft", Craft.NONE).forGetter(KeyWork::craft),
            Codec.STRING.optionalFieldOf("blade", "").forGetter(KeyWork::blade),
            Badge.CODEC.optionalFieldOf("badge").forGetter(KeyWork::badge)
    ).apply(instance, KeyWork::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, KeyWork> STREAM_CODEC = StreamCodec.composite(
            KeyDesign.STREAM_CODEC, KeyWork::design,
            Craft.STREAM_CODEC, KeyWork::craft,
            ByteBufCodecs.stringUtf8(Cutting.SAMPLES), KeyWork::blade,
            ByteBufCodecs.optional(Badge.STREAM_CODEC), KeyWork::badge,
            KeyWork::new);

    public KeyWork {
        blade = blade.length() > Cutting.SAMPLES ? blade.substring(0, Cutting.SAMPLES) : blade;
    }

    /** What {@code stack}'s been made into, or null for a key like any other. */
    @Nullable
    public static KeyWork of(ItemStack stack) {
        return stack.get(ModDataComponents.KEY_WORK.get());
    }

    /** How long it takes to turn, in ticks: a rough one sticks. */
    public int sticks() {
        return craft.level() == Workmanship.ROUGH ? 45 : 0;
    }

    /** From how far off it works, for a car that hears its key from {@code reach} blocks: nearly touching it, for one with no button for that. */
    public double reach(double reach) {
        return design.does(FobButton.LOCK) ? reach * Math.max(1.0F, craft.level().quality) * (craft.level() == Workmanship.MASTERPIECE ? 1.25 : 1.0) : Math.min(reach, CarKeys.BY_HAND);
    }
}
