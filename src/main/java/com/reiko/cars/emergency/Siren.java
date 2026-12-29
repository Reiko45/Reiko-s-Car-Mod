package com.reiko.cars.emergency;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

/** The sorts of siren there are, by the parts' "siren" number: the tunes each can play, and how long it takes to wind up and down. */
public enum Siren {
    ELECTRONIC(4, 4, Tune.WAIL, Tune.YELP, Tune.PHASER),
    TWO_TONE(1, 2, Tune.HI_LO, Tune.HI_LO_QUICK),
    /** A drum with a fan in it, which takes its time. */
    GROWLER(70, 170, Tune.GROWL),
    RUMBLER(4, 4, Tune.WAIL, Tune.YELP, Tune.PHASER),
    /** One that only goes for as long as somebody turns its handle. */
    HAND(34, 80, Tune.CRANK);

    /** What a siren plays. */
    public enum Tune {
        WAIL(ModSounds.SIREN_WAIL),
        YELP(ModSounds.SIREN_YELP),
        PHASER(ModSounds.SIREN_PHASER),
        HI_LO(ModSounds.SIREN_HI_LO),
        HI_LO_QUICK(ModSounds.SIREN_HI_LO_QUICK),
        GROWL(ModSounds.SIREN_GROWL),
        CRANK(ModSounds.SIREN_CRANK);

        public final Supplier<SoundEvent> sound;

        Tune(Supplier<SoundEvent> sound) {
            this.sound = sound;
        }

        public Component displayName() {
            return Component.translatable("duty.reikocars.tune." + name().toLowerCase(Locale.ROOT));
        }
    }

    public final List<Tune> tunes;
    /** How many ticks it takes to get up to full speed, and to stop again. */
    public final int windsUp;
    public final int windsDown;

    Siren(int windsUp, int windsDown, Tune... tunes) {
        this.windsUp = windsUp;
        this.windsDown = windsDown;
        this.tunes = List.of(tunes);
    }

    /** Which sort {@code part} is; null if it isn't one. */
    @Nullable
    public static Siren of(@Nullable CustomPart part) {
        int kind = part == null ? 0 : (int) part.stat("siren");
        return kind < 1 || kind > values().length ? null : values()[kind - 1];
    }
}
