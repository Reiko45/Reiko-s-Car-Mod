package com.reiko.cars.composite;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.PanelShape;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A mold that's been taken off a body part: whatever's laid up in it comes out that shape, a hood somebody's hammered out themselves and all.
 *
 * @param shape what that was worked into, for a part made at a Sheet Metal Bench
 * @param fine how good it is, 0 to 100: every mark in it's on everything that comes out of it
 * @param pulls how many more it's good for
 * @param layup what's lying in it, or null
 */
public record Mold(CustomPart part, @Nullable PanelShape shape, int fine, int pulls, @Nullable Layup layup) {
    public static final int MOST_PULLS = 20;

    /**
     * Cloth that's been laid up in a mold and rolled out.
     *
     * @param gel the color it's to come out in, if it isn't its weave that's to show
     * @param since when that was, in game time
     * @param baked whether it's been in an autoclave
     */
    public record Layup(Composite composite, Optional<DyeColor> gel, long since, boolean baked) {
        public static final Codec<Layup> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Composite.CODEC.fieldOf("composite").forGetter(Layup::composite),
                DyeColor.CODEC.optionalFieldOf("gel").forGetter(Layup::gel),
                Codec.LONG.optionalFieldOf("since", 0L).forGetter(Layup::since),
                Codec.BOOL.optionalFieldOf("baked", false).forGetter(Layup::baked)
        ).apply(instance, Layup::new));
        public static final StreamCodec<ByteBuf, Layup> STREAM_CODEC = StreamCodec.composite(
                Composite.STREAM_CODEC, Layup::composite,
                ByteBufCodecs.optional(DyeColor.STREAM_CODEC), Layup::gel,
                ByteBufCodecs.VAR_LONG, Layup::since,
                ByteBufCodecs.BOOL, Layup::baked,
                Layup::new);

        /** How long it still takes to harden by itself, in ticks, at {@code now}; 0 once it has. */
        public long left(long now) {
            return baked ? 0L : Mth.clamp(since + CarsConfig.get(CarsConfig.CURE_SECONDS) * 20L - now, 0L, CarsConfig.get(CarsConfig.CURE_SECONDS) * 20L);
        }

        /** What it is once it's hard: how good a cure it had is what the autoclave made of it, or what the open air does. */
        public Composite hardened() {
            return baked ? composite : composite.withWork(composite.wet(), byItself(composite), composite.trim(), composite.mold());
        }

        /** What color it's painted, or how its weave shows. */
        public int paint() {
            return paint(composite, gel.orElse(null));
        }

        static int paint(Composite composite, @Nullable DyeColor gel) {
            return gel == null ? composite.paint() : Paint.of(Paint.rgb(gel), composite.satin() ? PaintFinish.MATTE : PaintFinish.GLOSS, null);
        }
    }

    /** How well {@code composite} hardens if nobody does anything about it. */
    public static int byItself(Composite composite) {
        float wants = (composite.fiber().wants + composite.backing().wants * (composite.layers() - 1)) / composite.layers();
        return Math.round(92.0F - wants * 100.0F - (composite.core() ? 6.0F : 0.0F));
    }

    public static final Codec<Mold> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Fitted.PART.fieldOf("part").forGetter(Mold::part),
            PanelShape.CODEC.optionalFieldOf("shape").forGetter(mold -> Optional.ofNullable(mold.shape)),
            Codec.INT.optionalFieldOf("fine", 80).forGetter(Mold::fine),
            Codec.INT.optionalFieldOf("pulls", MOST_PULLS).forGetter(Mold::pulls),
            Layup.CODEC.optionalFieldOf("layup").forGetter(mold -> Optional.ofNullable(mold.layup))
    ).apply(instance, (part, shape, fine, pulls, layup) -> new Mold(part, shape.orElse(null), fine, pulls, layup.orElse(null))));

    public static final StreamCodec<ByteBuf, Mold> STREAM_CODEC = StreamCodec.composite(
            Fitted.PART_STREAM, Mold::part,
            ByteBufCodecs.optional(PanelShape.STREAM_CODEC), mold -> Optional.ofNullable(mold.shape),
            ByteBufCodecs.VAR_INT, Mold::fine,
            ByteBufCodecs.VAR_INT, Mold::pulls,
            ByteBufCodecs.optional(Layup.STREAM_CODEC), mold -> Optional.ofNullable(mold.layup),
            (part, shape, fine, pulls, layup) -> new Mold(part, shape.orElse(null), fine, pulls, layup.orElse(null)));

    public Mold {
        part = part.plain();
        shape = shape != null && shape.panel == Panel.of(part) ? shape : null;
        fine = Mth.clamp(fine, 0, 100);
        pulls = Mth.clamp(pulls, 0, MOST_PULLS);
    }

    /** One taken off {@code part}, that came out {@code score}: a good one lasts longer, too. */
    public static Mold off(Fitted part, int score) {
        return new Mold(part.part(), part.shape(), score, 6 + Math.round(score * (MOST_PULLS - 6) / 100.0F), null);
    }

    @Nullable
    public static Mold of(ItemStack stack) {
        return stack.is(ModItems.PANEL_MOLD.get()) ? stack.get(ModDataComponents.PANEL_MOLD.get()) : null;
    }

    public ItemStack stack() {
        ItemStack stack = new ItemStack(ModItems.PANEL_MOLD.get());
        stack.set(ModDataComponents.PANEL_MOLD.get(), this);
        return stack;
    }

    public Mold with(@Nullable Layup layup) {
        return new Mold(part, shape, fine, pulls, layup);
    }

    /** One pull further on. */
    public Mold used() {
        return new Mold(part, shape, fine, pulls - 1, null);
    }

    public boolean isEmpty() {
        return layup == null;
    }

    public Bed bed() {
        return Bed.of(part, shape);
    }

    /** What comes out of it, made of {@code composite} and painted {@code paint}. */
    public Fitted cast(Composite composite, int paint) {
        return Fitted.tight(part).withShape(shape).withComposite(composite).withColor(paint).withBolts(0);
    }
}
