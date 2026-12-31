package com.reiko.cars.guide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.registry.ModAttachments;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * How far a player's got with being walked through a build: what they're building, and where it stands. It's kept with the player, and their own
 * client knows it. (What's to be done next isn't kept: {@link BuildSteps} sees that from the car, and from what's in their pockets.)
 *
 * @param plan   what they're building, or null if they aren't being shown how
 * @param car    the car they're building, once its frame's been put down
 * @param at     where that was last seen
 * @param hidden whether they've put the instructions away for now
 * @param built  how many they've finished this way
 */
public record FirstBuild(@Nullable Blueprint plan, @Nullable UUID car, @Nullable GlobalPos at, boolean hidden, int built) {
    public static final FirstBuild NONE = new FirstBuild(null, null, null, false, 0);

    public static final Codec<FirstBuild> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Blueprint.CODEC.optionalFieldOf("plan").forGetter(guide -> Optional.ofNullable(guide.plan)),
            UUIDUtil.CODEC.optionalFieldOf("car").forGetter(guide -> Optional.ofNullable(guide.car)),
            GlobalPos.CODEC.optionalFieldOf("at").forGetter(guide -> Optional.ofNullable(guide.at)),
            Codec.BOOL.optionalFieldOf("hidden", false).forGetter(FirstBuild::hidden),
            Codec.INT.optionalFieldOf("built", 0).forGetter(FirstBuild::built)
    ).apply(instance, (plan, car, at, hidden, built) -> new FirstBuild(plan.orElse(null), car.orElse(null), at.orElse(null), hidden, built)));

    public static final StreamCodec<RegistryFriendlyByteBuf, FirstBuild> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(Blueprint.STREAM_CODEC), guide -> Optional.ofNullable(guide.plan),
            ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), guide -> Optional.ofNullable(guide.car),
            ByteBufCodecs.optional(GlobalPos.STREAM_CODEC), guide -> Optional.ofNullable(guide.at),
            ByteBufCodecs.BOOL, FirstBuild::hidden,
            ByteBufCodecs.VAR_INT, FirstBuild::built,
            (plan, car, at, hidden, built) -> new FirstBuild(plan.orElse(null), car.orElse(null), at.orElse(null), hidden, built));

    public static FirstBuild of(Player player) {
        return player.getData(ModAttachments.FIRST_BUILD);
    }

    /** Whether they're being shown how to build something. */
    public boolean isOn() {
        return plan != null;
    }

    public FirstBuild withCar(@Nullable UUID car, @Nullable GlobalPos at) {
        return new FirstBuild(plan, car, at, hidden, built);
    }

    public FirstBuild withHidden(boolean hidden) {
        return new FirstBuild(plan, car, at, hidden, built);
    }

    @Nullable
    public BlockPos spot() {
        return at == null ? null : at.pos();
    }
}
