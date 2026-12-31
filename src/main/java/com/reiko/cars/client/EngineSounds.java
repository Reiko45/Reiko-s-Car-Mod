package com.reiko.cars.client;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.ExhaustNote;
import com.reiko.cars.sound.EngineVoice;
import com.reiko.cars.sound.Revs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The engines of the custom cars nearby, each sounding like what's been put in it. Every one's a few loops, made at different revs, all
 * playing at once: the two nearest what it's turning at are bent to match and faded one into the other, so it goes up and down like an
 * engine and not like a tape running fast. One more comes in when the driver lifts off.
 */
public final class EngineSounds {
    /** How many at once: any more, further off, make do with the ordinary sound. */
    private static final int MOST = 8;
    private static final double FARTHEST = 64.0;
    /** How fast sound goes, in blocks a tick, for what it does to a car going by. */
    private static final double SOUND = 17.15;

    private static final Map<CustomCar, Playing> PLAYING = new LinkedHashMap<>();

    private EngineSounds() {
    }

    /** One car's engine. */
    static final class Playing implements EngineLayer.Source {
        final CustomCar car;
        final ExhaustNote note;
        final EngineVoice voice;
        private final EngineVoices.Loops loops;
        private final List<EngineLayer> layers = new ArrayList<>();
        double x;
        double y;
        double z;
        /** How much of it there is, as it starts and stops and as its voice changes: 0 to 1; and whether it's on its way out. */
        private float level;
        private boolean leaving;
        private double rpm;
        private double loud;
        private double over;
        private double shift = 1.0;
        private double away = -1.0;
        private int age;

        Playing(CustomCar car, ExhaustNote note, EngineVoices.Loops loops) {
            this.car = car;
            this.note = note;
            this.voice = car.voice();
            this.loops = loops;
        }

        private void start(Minecraft minecraft) {
            place(minecraft);
            for (int i = 0; i <= loops.revs.length; i++) {
                EngineLayer layer = new EngineLayer(this, loops, i, note.reach());
                layers.add(layer);
                minecraft.getSoundManager().play(layer);
            }
        }

        /** Where it comes from: out of the pipes, unless you're sitting in it. */
        private void place(Minecraft minecraft) {
            Vec3 at = car.position().add(0.0, 0.4, 0.0);
            if (minecraft.player != null && minecraft.player.getVehicle() != car && !car.exhaustStacks().isEmpty()) {
                Vec3 pipes = Vec3.ZERO;
                for (Vec3 pipe : car.exhaustStacks()) {
                    pipes = pipes.add(pipe);
                }
                at = car.position().add(pipes.scale(0.8 / car.exhaustStacks().size()).yRot(-car.getYRot() * Mth.DEG_TO_RAD));
            }
            x = at.x;
            y = at.y;
            z = at.z;
        }

        private void tick(Minecraft minecraft) {
            age++;
            if (car.level() != minecraft.level) {
                leaving = true;
                level = 0.0F;
            }
            boolean on = car.isEngineRunning() && !car.isRemoved() && !car.isSilent() && !leaving;
            level = on ? Math.min(1.0F, level + (level < 0.3F ? 0.10F : 0.12F)) : level * 0.72F;
            place(minecraft);
            Revs revs = car.revs();
            double redline = voice.redline();
            double high = Mth.clamp((revs.rpm() - voice.idle()) / Math.max(1.0, redline - voice.idle()), 0.0, 1.0);
            // A wild camshaft hunts, ticking over.
            double hunts = voice.lope() * Math.max(0.0, 1.0 - high * 5.0) * 0.09 * Math.sin(age * 0.93) * Math.sin(age * 0.31 + 1.0);
            rpm = Math.max(voice.idle() * 0.6, revs.rpm() * (1.0 + hunts));
            double pedal = revs.pedal();
            over = (1.0 - pedal) * Mth.clamp((high - 0.18) / 0.35, 0.0, 1.0);
            boolean inside = minecraft.player != null && minecraft.player.getVehicle() == car;
            loud = Math.min(1.0, 0.62 * Math.pow(note.loudness, 0.8)) * (0.42 + 0.58 * Math.pow(high, 0.8)) * (0.58 + 0.42 * pedal) * level
                    * CarsClientConfig.engineVolume() * (inside && !car.openTop() ? 0.72 : 1.0);
            // Coming towards you it's higher, and lower going away.
            Vec3 ear = minecraft.gameRenderer.getMainCamera().getPosition();
            double now = ear.distanceTo(new Vec3(x, y, z));
            double nears = away < 0.0 || inside ? 0.0 : Mth.clamp(away - now, -3.0, 3.0);
            away = now;
            shift += (SOUND / (SOUND - nears) - shift) * 0.3;
        }

        @Override
        public boolean isDone() {
            return level < 0.004F && (leaving || age > 40);
        }

        @Override
        public double[] place() {
            return new double[] {x, y, z};
        }

        @Override
        public float volume(EngineLayer layer) {
            if (layer.index == loops.revs.length) {
                return (float) (loud * over * (0.45 + 0.9 * voice.open()));
            }
            return (float) (loud * EngineVoice.share(loops.revs, layer.index, rpm) * (1.0 - 0.5 * over * (0.4 + 0.6 * voice.open())));
        }

        @Override
        public float pitch(EngineLayer layer) {
            double made = layer.index == loops.revs.length ? voice.redline() * 0.62 : loops.revs[layer.index];
            return (float) Mth.clamp(rpm / made * shift, 0.5, 2.0);
        }
    }

    /** Every client tick. */
    static void tick(Minecraft minecraft) {
        for (Iterator<Playing> all = OLD.iterator(); all.hasNext();) {
            Playing old = all.next();
            old.tick(minecraft);
            if (old.isDone()) {
                all.remove();
            }
        }
        PLAYING.values().removeIf(playing -> {
            playing.tick(minecraft);
            return playing.isDone();
        });
        if (minecraft.level.getGameTime() % 5 != 0) {
            return;
        }
        EngineVoices.tidy();
        boolean silent = minecraft.options.getSoundSourceVolume(net.minecraft.sounds.SoundSource.NEUTRAL) <= 0.0F
                || minecraft.options.getSoundSourceVolume(net.minecraft.sounds.SoundSource.MASTER) <= 0.0F;
        List<CustomCar> near = CarsClientConfig.builtEngines() && !silent ? new ArrayList<>(minecraft.level.getEntitiesOfClass(CustomCar.class,
                minecraft.player.getBoundingBox().inflate(FARTHEST), car -> car.isEngineRunning() && !car.isSilent() && !car.electricDrive().isSilent() && car.voice() != null)) : new ArrayList<>();
        near.sort(Comparator.comparingDouble(minecraft.player::distanceToSqr));
        if (near.size() > MOST) {
            near.subList(MOST, near.size()).clear();
        }
        for (Playing playing : List.copyOf(PLAYING.values())) {
            boolean stays = near.contains(playing.car) || !silent && !playing.car.isEngineRunning();
            boolean heard = playing.layers.stream().allMatch(minecraft.getSoundManager()::isActive);
            if (!stays || !playing.voice.equals(playing.car.voice()) || playing.note.loudness != playing.car.note().loudness
                    || playing.age > 40 && !heard) {
                retire(playing); // it's changed, or been cut off
            }
        }
        for (CustomCar car : near) {
            if (PLAYING.containsKey(car)) {
                continue;
            }
            ExhaustNote note = car.note();
            EngineVoices.Loops loops = EngineVoices.of(car.voice());
            if (loops != null) {
                Playing playing = new Playing(car, note, loops);
                PLAYING.put(car, playing);
                playing.start(minecraft);
            }
        }
        for (Playing playing : PLAYING.values()) {
            EngineVoices.of(playing.voice); // it's still wanted
        }
    }

    /** Ones that are fading out as something else takes over. */
    private static final List<Playing> OLD = new ArrayList<>();

    private static void retire(Playing playing) {
        playing.leaving = true;
        PLAYING.remove(playing.car, playing);
        OLD.add(playing);
    }

    /** Whether {@code car}'s engine is being heard this way, so the ordinary sound isn't wanted. */
    static boolean plays(CustomCar car) {
        return PLAYING.containsKey(car);
    }

    /** What the engine of {@code car} is heard at, for anyone who asks: null if it isn't this way. */
    @Nullable
    public static Double rpm(CustomCar car) {
        Playing playing = PLAYING.get(car);
        return playing == null ? null : playing.rpm;
    }
}
