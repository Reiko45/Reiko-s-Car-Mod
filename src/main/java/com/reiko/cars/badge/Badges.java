package com.reiko.cars.badge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.registry.ModDataComponents;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The badges on a car: the one on its grille, the one on its wheels' caps and the one on its number plates, any of them null. The one on
 * the grille comes in {@link #SIZES} sizes, from 0; and the ones on the wheels may be {@code level}: they stay upright while the wheels
 * turn round them.
 */
public record Badges(@Nullable Badge grille, @Nullable Badge wheels, @Nullable Badge plates, int size, boolean level) {
    public static final int SIZES = 3;
    public static final int USUAL = 1;
    public static final Badges NONE = new Badges(null, null, null, USUAL, false);

    public static final Codec<Badges> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Badge.CODEC.optionalFieldOf("grille").forGetter(badges -> Optional.ofNullable(badges.grille)),
            Badge.CODEC.optionalFieldOf("wheels").forGetter(badges -> Optional.ofNullable(badges.wheels)),
            Badge.CODEC.optionalFieldOf("plates").forGetter(badges -> Optional.ofNullable(badges.plates)),
            Codec.INT.optionalFieldOf("size", USUAL).forGetter(Badges::size),
            Codec.BOOL.optionalFieldOf("level", false).forGetter(Badges::level)
    ).apply(instance, (grille, wheels, plates, size, level) -> new Badges(grille.orElse(null), wheels.orElse(null), plates.orElse(null), size, level)));

    /** (They're usually all the same one, so each is only sent once.) */
    public static final StreamCodec<ByteBuf, Badges> STREAM_CODEC = StreamCodec.of(Badges::write, Badges::read);

    public Badges {
        size = Math.clamp(size, 0, SIZES - 1);
    }

    private static void write(ByteBuf out, Badges badges) {
        List<Badge> different = new ArrayList<>();
        int which = badges.size << 6 | (badges.level ? 1 << 8 : 0);
        for (BadgePlace place : BadgePlace.ALL) {
            Badge badge = badges.on(place);
            if (badge != null) {
                if (!different.contains(badge)) {
                    different.add(badge);
                }
                which |= different.indexOf(badge) + 1 << place.ordinal() * 2;
            }
        }
        out.writeShort(which);
        for (Badge badge : different) {
            Badge.STREAM_CODEC.encode(out, badge);
        }
    }

    private static Badges read(ByteBuf in) {
        int which = in.readUnsignedShort();
        Badge[] different = new Badge[4];
        int most = Math.max(which & 3, Math.max(which >> 2 & 3, which >> 4 & 3));
        for (int i = 1; i <= most; i++) {
            different[i] = Badge.STREAM_CODEC.decode(in);
        }
        return new Badges(different[which & 3], different[which >> 2 & 3], different[which >> 4 & 3], which >> 6 & 3, (which >> 8 & 1) != 0);
    }

    @Nullable
    public Badge on(BadgePlace place) {
        return switch (place) {
            case GRILLE -> grille;
            case WHEELS -> wheels;
            case PLATES -> plates;
        };
    }

    public Badges with(BadgePlace place, @Nullable Badge badge) {
        return switch (place) {
            case GRILLE -> new Badges(badge, wheels, plates, size, level);
            case WHEELS -> new Badges(grille, badge, plates, size, level);
            case PLATES -> new Badges(grille, wheels, badge, size, level);
        };
    }

    /** With a bigger one on the grille, or the smallest if it was the biggest. */
    public Badges resized() {
        return new Badges(grille, wheels, plates, (size + 1) % SIZES, level);
    }

    /** With the caps staying upright, or turning with the wheels again. */
    public Badges leveled() {
        return new Badges(grille, wheels, plates, size, !level);
    }

    /** The same one everywhere. */
    public static Badges all(Badge badge) {
        return new Badges(badge, badge, badge, USUAL, false);
    }

    public boolean isNone() {
        return grille == null && wheels == null && plates == null;
    }

    /** What make of car it is: the name on its grille's badge, or on its wheels' or plates'; or null. */
    @Nullable
    public String brand() {
        for (BadgePlace place : BadgePlace.ALL) {
            Badge badge = on(place);
            if (badge != null && !badge.name().isEmpty()) {
                return badge.name();
            }
        }
        return null;
    }

    /** Says what make of car {@code stack} is, if it has a name. */
    public static void addTo(List<Component> tooltip, ItemStack stack) {
        Badges badges = stack.get(ModDataComponents.BADGES.get());
        if (badges != null && badges.brand() != null) {
            tooltip.add(Component.translatable("item.reikocars.car.make", badges.brand()).withStyle(ChatFormatting.GOLD));
        }
    }
}
