package com.reiko.cars.care;

import com.mojang.serialization.Codec;
import com.reiko.cars.config.CarsConfig;
import io.netty.buffer.ByteBuf;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What's been done for a car's paint by hand, for each patch of it (see {@link Skin}): how clean a clay bar has got it, how far it's been
 * polished, and the wax or ceramic coating that's drying on it or on it for good. It never changes: {@link #edit} makes another.
 *
 * <p>A car nobody's looked after has {@link #NONE}, and is no worse for it. Clay and polish last until it's painted again; wax and
 * ceramic coating wear off by the day.
 */
public final class Care {
    /** What's put on paint to keep dirt and water off it. */
    public enum Product {
        /** Quick and easy, and gone in a couple of weeks. */
        WAX(0.45F),
        /** Hard as glass, and on for three months, but it only takes to clean, polished paint, and has to be wiped off in time. */
        CERAMIC(0.72F);

        /** How much dirt it keeps off, at its best. */
        public final float keeps;

        Product(float keeps) {
            this.keeps = keeps;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("care.reikocars." + id());
        }

        /** How long it has to be left on before it's ready to be wiped off, in ticks. */
        public int ready() {
            return CarsConfig.get(CarsConfig.WAX_SECONDS) * (this == WAX ? 20 : 14);
        }

        /** How long it can be left on before it's too late, in ticks. */
        public int late() {
            return this == WAX ? Integer.MAX_VALUE : ready() + 20 * 40;
        }

        /** How many ticks it takes to lose a hundredth of itself. */
        double wearsIn() {
            return CarsConfig.get(this == WAX ? CarsConfig.WAX_DAYS : CarsConfig.CERAMIC_DAYS) * 24_000.0 / 100.0;
        }
    }

    /** For each patch: clay, polish, what's drying on it and what's on it for good (each a hundred at most, and less than nothing for ceramic), and when it was put on (two bytes). */
    private static final int EACH = 6;
    private static final int SIZE = 1 + Skin.PATCHES * EACH;
    /** The clock it's put on by, in ticks: it goes round every three and a half hours, which is as long as anybody'd leave it. */
    private static final int TICK = 4;

    public static final Care NONE = new Care(new byte[SIZE]);

    public static final Codec<Care> CODEC = Codec.BYTE_BUFFER.xmap(buffer -> {
        byte[] data = new byte[buffer.remaining()];
        buffer.duplicate().get(data);
        return of(data);
    }, care -> ByteBuffer.wrap(care.bytes()));
    public static final StreamCodec<ByteBuf, Care> STREAM_CODEC = ByteBufCodecs.byteArray(SIZE).map(Care::of, Care::bytes);

    /** How many patches the car has, and then {@link #EACH} for each. */
    private final byte[] data;
    private final int hash;
    // All of it added up, a share of the whole car.
    private final float clayed;
    private final float shine;
    private final float keeps;
    private final float drying;
    private final float[] covered = new float[2];

    private Care(byte[] data) {
        this.data = data;
        this.hash = Arrays.hashCode(data);
        float clayed = 0.0F;
        float shine = 0.0F;
        float keeps = 0.0F;
        float drying = 0.0F;
        for (int i = 0; i < Skin.PATCHES; i++) {
            clayed += clay(i);
            shine += gloss(i);
            drying += film(i) > 0.0F ? 1.0F : 0.0F;
            Product on = coatOf(i);
            if (on != null) {
                keeps += on.keeps * coat(i);
                covered[on.ordinal()] += coat(i);
            }
        }
        float all = Math.max(1, data[0]);
        this.clayed = clayed / all;
        this.shine = shine / all;
        this.keeps = keeps / all;
        this.drying = drying / all;
        covered[0] /= all;
        covered[1] /= all;
    }

    private static Care of(byte[] data) {
        return data.length != SIZE ? NONE : new Care(data.clone());
    }

    /** What's saved, or sent: next to nothing for a car nobody's touched. */
    public byte[] bytes() {
        return isNone() ? new byte[0] : data.clone();
    }

    public static Care from(byte[] bytes) {
        return of(bytes);
    }

    private int at(int patch, int what) {
        return data[1 + patch * EACH + what];
    }

    public boolean isNone() {
        return this == NONE || hash == NONE.hash && Arrays.equals(data, NONE.data);
    }

    /** How clean the paint is to the touch, 0 (full of grit) to 1. */
    public float clay(int patch) {
        return at(patch, 0) / 100.0F;
    }

    /** How far it's been polished, 0 (as it came) to 1. */
    public float gloss(int patch) {
        return at(patch, 1) / 100.0F;
    }

    /** How much there is on it that's yet to be wiped off, 0 to 1. */
    public float film(int patch) {
        return Math.abs(at(patch, 2)) / 100.0F;
    }

    @Nullable
    public Product filmOf(int patch) {
        return kind(at(patch, 2));
    }

    /** How good what's on it for good is, 0 to 1. */
    public float coat(int patch) {
        return Math.abs(at(patch, 3)) / 100.0F;
    }

    @Nullable
    public Product coatOf(int patch) {
        return kind(at(patch, 3));
    }

    @Nullable
    private static Product kind(int is) {
        return is == 0 ? null : is > 0 ? Product.WAX : Product.CERAMIC;
    }

    /** How long what's drying on it has been, in ticks, at {@code now}. */
    public int age(int patch, long now) {
        int since = (at(patch, 4) & 255) << 8 | at(patch, 5) & 255;
        return ((int) (now / TICK) - since & 0xFFFF) * TICK;
    }

    // ---- all of it together ----

    /** How much of the grit's out of all of its paint, 0 to 1. */
    public float clayed() {
        return Math.min(1.0F, clayed);
    }

    /** How far all of it has been polished, 0 to 1. */
    public float shine() {
        return Math.min(1.0F, shine);
    }

    /** How much of it has something on that hasn't been wiped off. */
    public float drying() {
        return Math.min(1.0F, drying);
    }

    /** How well {@code product} covers it, 0 to 1. */
    public float covered(Product product) {
        return Math.min(1.0F, covered[product.ordinal()]);
    }

    /** What there's most of on it, or null if there's nothing. */
    @Nullable
    public Product coated() {
        return covered[0] <= 0.0F && covered[1] <= 0.0F ? null : covered[1] >= covered[0] ? Product.CERAMIC : Product.WAX;
    }

    /** How much of the dirt that would stick to it doesn't, 0 to 1. */
    public float keepsOff() {
        return Math.min(1.0F, keeps);
    }

    /** What it does to what a car's worth: some more, for one that shines and stays that way. */
    public double worth() {
        return 1.0 + CarsConfig.get(CarsConfig.DETAILED_BONUS) * Math.min(1.0, 0.65 * shine() + 0.35 * keepsOff() / Product.CERAMIC.keeps);
    }

    // ---- making another ----

    public Edit edit() {
        return new Edit(data.clone());
    }

    /** One that's being changed. */
    public static final class Edit {
        private final byte[] data;

        private Edit(byte[] data) {
            this.data = data;
        }

        private Edit set(int patch, int what, float to) {
            data[1 + patch * EACH + what] = (byte) Math.round(Mth.clamp(to, -1.0F, 1.0F) * 100.0F);
            return this;
        }

        /** For a car with this many patches. */
        public Edit of(int patches) {
            data[0] = (byte) patches;
            return this;
        }

        public Edit clay(int patch, float to) {
            return set(patch, 0, Math.max(0.0F, to));
        }

        public Edit gloss(int patch, float to) {
            return set(patch, 1, Math.max(0.0F, to));
        }

        public Edit film(int patch, Product of, float to) {
            return set(patch, 2, of == Product.WAX ? Math.max(0.0F, to) : Math.min(0.0F, -to));
        }

        public Edit coat(int patch, Product of, float to) {
            return set(patch, 3, of == Product.WAX ? Math.max(0.0F, to) : Math.min(0.0F, -to));
        }

        /** What's on it was put on at {@code now}. */
        public Edit put(int patch, long now) {
            int at = (int) (now / TICK) & 0xFFFF;
            data[1 + patch * EACH + 4] = (byte) (at >> 8);
            data[1 + patch * EACH + 5] = (byte) at;
            return this;
        }

        /** As it was before anybody touched it. */
        public Edit bare(int patch) {
            Arrays.fill(data, 1 + patch * EACH, 1 + (patch + 1) * EACH, (byte) 0);
            return this;
        }

        public Care done() {
            for (int i = 1; i < data.length; i++) {
                if (data[i] != 0) {
                    return new Care(data);
                }
            }
            return NONE;
        }
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Care care && hash == care.hash && Arrays.equals(data, care.data);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return isNone() ? "Care[none]" : String.format(Locale.ROOT, "Care[clayed %.2f, shine %.2f, wax %.2f, ceramic %.2f, drying %.2f]", clayed, shine, covered[0], covered[1], drying);
    }
}
