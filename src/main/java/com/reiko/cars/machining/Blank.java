package com.reiko.cars.machining;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A lump of metal on its way to being a part: which one, to what grade, and how each step so far has come out. The first player to
 * cut it is its maker, and the only one who can go on with it: it's their name that goes on it.
 *
 * @param scores one for every step that's done, out of 100
 * @param cast   how well it was poured, out of 100, or {@link #NOT_CAST} for one that's cut from the solid
 * @param maker  who's working on it, or empty before anyone is
 * @param name   what they're called
 */
public record Blank(CustomPart part, Grade grade, List<Integer> scores, Optional<UUID> maker, String name, int cast) {
    public static final int NOT_CAST = -1;
    public static final Codec<Blank> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Fitted.PART.fieldOf("part").forGetter(Blank::part),
            Grade.CODEC.optionalFieldOf("grade", Grade.STOCK).forGetter(Blank::grade),
            Codec.INT.listOf().optionalFieldOf("scores", List.of()).forGetter(Blank::scores),
            UUIDUtil.CODEC.optionalFieldOf("maker").forGetter(Blank::maker),
            Codec.STRING.optionalFieldOf("name", "").forGetter(Blank::name),
            Codec.INT.optionalFieldOf("cast", NOT_CAST).forGetter(Blank::cast)
    ).apply(instance, Blank::new));

    public static final StreamCodec<ByteBuf, Blank> STREAM_CODEC = StreamCodec.composite(
            Fitted.PART_STREAM, Blank::part,
            Grade.STREAM_CODEC, Blank::grade,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(16)), Blank::scores,
            ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), Blank::maker,
            ByteBufCodecs.STRING_UTF8, Blank::name,
            ByteBufCodecs.VAR_INT, Blank::cast,
            Blank::new);

    public Blank {
        int steps = Operation.of(part).size();
        scores = scores.stream().limit(steps).map(score -> Mth.clamp(score, 0, 100)).toList();
        cast = Mth.clamp(cast, NOT_CAST, 100);
    }

    /** An uncut one. */
    public Blank(CustomPart part, Grade grade) {
        this(part, grade, List.of(), Optional.empty(), "", NOT_CAST);
    }

    /** A casting, fresh out of its mold: it came out {@code score}, and it's {@code maker}'s. */
    public static ItemStack casting(CustomPart part, int score, UUID maker, String name) {
        return new Blank(part, Grade.STOCK, List.of(), Optional.of(maker), name, Math.max(0, score)).on(new ItemStack(ModItems.MACHINIST_BLANK.get()));
    }

    public boolean isCast() {
        return cast >= 0;
    }

    public static ItemStack stack(CustomPart part, Grade grade) {
        return new Blank(part, grade).on(new ItemStack(ModItems.MACHINIST_BLANK.get()));
    }

    @Nullable
    public static Blank of(ItemStack stack) {
        return stack.is(ModItems.MACHINIST_BLANK.get()) ? stack.get(com.reiko.cars.registry.ModDataComponents.BLANK.get()) : null;
    }

    ItemStack on(ItemStack stack) {
        stack.set(com.reiko.cars.registry.ModDataComponents.BLANK.get(), this);
        return stack;
    }

    public List<Operation> steps() {
        return Operation.of(part);
    }

    /** What there is to do next, or null if it only wants a name on it. */
    @Nullable
    public Operation next() {
        List<Operation> steps = steps();
        return scores.size() >= steps.size() ? null : steps.get(scores.size());
    }

    public boolean isUncut() {
        return scores.isEmpty();
    }

    /** How it's come out so far, on average, with how it was cast. */
    public int average() {
        int all = scores.stream().mapToInt(Integer::intValue).sum() + Math.max(0, cast);
        int count = scores.size() + (isCast() ? 1 : 0);
        return count == 0 ? 0 : Math.round((float) all / count);
    }

    /** Whether it's {@code player}'s to work on: theirs, or nobody's yet. */
    public boolean isFor(UUID player) {
        return maker.isEmpty() || maker.get().equals(player);
    }

    Blank startedBy(UUID player, String name) {
        return maker.isPresent() ? this : new Blank(part, grade, scores, Optional.of(player), name, cast);
    }

    Blank scored(int score) {
        List<Integer> more = new ArrayList<>(scores);
        more.add(score);
        return new Blank(part, grade, more, maker, name, cast);
    }

    /** The part it's on its way to being, as it'd come off the bench. */
    public ItemStack finished() {
        return CustomPartItem.withGrade(CustomPartItem.fresh(part), grade);
    }
}
