package com.reiko.cars.client.custom;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.emergency.LampColors;
import com.reiko.cars.paint.Paint;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How the lamps that flash on a police car, a fire engine, an ambulance or a tow truck are at one moment: what color each is, and how
 * bright. The light bar sets the colors for all of them, and what's on the bumpers and the bodywork flashes along with it. Places are in
 * the layout's pixels.
 */
final class Flashers {
    /** What the light bars' "beat" number means; anything else flashes as LEDs do. */
    static final int LEDS = 1;
    static final int TWO_TURN = 2;
    static final int ONE_TURNS = 3;
    static final int PODS = 4;
    static final int AMBER = 5;
    /** How far a lamp turns in a tick, in radians. */
    private static final float TURNS = 0.34F;
    /** How long LEDs take to go through what they do, in ticks: twice on the left, twice on the right. */
    private static final float ROUND = 20.0F;

    /** One lamp, or a few by each other that go on together: where, how big, and which way they face (nowhere, if it's all round). */
    record Lamp(PartSlot slot, float x, float y, float z, float nx, float nz, float size) {
    }

    private final Build build;
    @Nullable
    private final CustomPart bar;
    private final int beat;
    private final float width;
    private final float time;
    private final boolean on;
    /** Fading in and out instead of flashing, for whoever'd rather. */
    private final boolean calm;

    private Flashers(Build build, float width, float time, boolean on, boolean calm) {
        CustomPart bar = build.part(PartSlot.LIGHT_BAR);
        this.build = build;
        this.bar = bar != null && bar.stat("emergency") > 0.0F ? bar : null;
        this.beat = this.bar == null ? LEDS : (int) bar.stat("beat");
        this.width = width;
        this.time = time;
        this.on = on;
        this.calm = calm;
    }

    static Flashers of(CustomCar car, float partialTick) {
        boolean calm = CarsClientConfig.calmFlashers() || Minecraft.getInstance().options.hideLightningFlash().get();
        return new Flashers(car.build(), car.frame().width, (car.level().getGameTime() + car.getId() * 7L) % 24000L + partialTick, car.duty().isFlashing(), calm);
    }

    /** All of them on, for a picture. */
    static Flashers still(Build build) {
        return new Flashers(build, 15.0F, -1.0F, true, true);
    }

    boolean isOn() {
        return on;
    }

    boolean isBar(PartSlot slot) {
        return bar != null && slot == PartSlot.LIGHT_BAR;
    }

    int beat() {
        return beat;
    }

    /** Whether the bar's lamps turn round, rather than going on and off. */
    boolean turns() {
        return beat == TWO_TURN || beat == ONE_TURNS || beat == PODS;
    }

    /** The color of a lamp of what's in {@code slot}, {@code x} across. */
    int color(PartSlot slot, float x) {
        Fitted fitted = build.get(bar != null ? PartSlot.LIGHT_BAR : slot);
        int pair = fitted == null ? 0xFFFFFF : bar != null ? Paint.rgb(fitted.color()) : (int) fitted.part().stat("flash");
        return LampColors.side(pair, x < 0.0F);
    }

    /** Which way the bar's lamp at {@code x} points, if they turn: radians round from straight ahead to the right. */
    float turned(float x) {
        float turned = time * (calm ? TURNS / 4.0F : TURNS);
        return beat == PODS ? turned + x * 0.75F : beat == TWO_TURN && x < 0.0F ? 0.9F - turned : turned;
    }

    /** How bright a face is of the lamp at ({@code x}, {@code z}) in {@code slot}, 0 to 1, that looks along ({@code nx}, {@code nz}). */
    float bright(PartSlot slot, float x, float nx, float nz) {
        if (!on) {
            return 0.0F;
        }
        if (time < 0.0F) {
            return 0.92F;
        }
        boolean ours = isBar(slot);
        if (ours && turns()) {
            float flat = Mth.sqrt(nx * nx + nz * nz);
            if (flat < 0.3F) {
                return 0.5F; // (its top, that the lamp doesn't look at)
            }
            float turned = turned(x);
            float faces = Math.max(0.0F, (nx * Mth.sin(turned) - nz * Mth.cos(turned)) / flat);
            return 0.3F + 0.7F * faces * faces * faces;
        }
        boolean left = x < 0.0F;
        if (calm) {
            return 0.55F + 0.45F * Mth.sin(time * 0.12F + (left ? 0.0F : Mth.PI));
        }
        if (beat == AMBER) {
            if (ours && nz > 0.5F && Math.abs(x) < width * 0.5F) {
                // The arrows light up one after another, and go out together.
                float along = (x / width + 0.5F) * 0.8F;
                return along < time / 30.0F % 1.0F ? 1.0F : 0.04F;
            }
            float at = (time + (left ? 0.0F : 14.0F)) % 28.0F;
            return Mth.clamp(Math.min(at / 1.5F, (11.0F - at) / 3.0F), 0.0F, 1.0F);
        }
        // Twice each: the left, then the right; and the middle of the bar the other way about.
        boolean first = left == (!ours || Math.abs(x) > width * 0.42F);
        float at = (time + (first ? 0.0F : ROUND / 2.0F) + (ours ? 0.0F : 3.0F)) % ROUND;
        return at < 3.0F || at >= 4.5F && at < 7.5F ? 1.0F : at < 3.6F ? (3.6F - at) / 0.6F : at >= 7.5F && at < 8.1F ? (8.1F - at) / 0.6F : 0.0F;
    }

    /** The lamps there are, out of {@code faces}: each a slot's ordinal, its middle (x, y, z) and the way it looks (x, z). */
    static List<Lamp> lamps(Build build, List<float[]> faces) {
        CustomPart bar = build.part(PartSlot.LIGHT_BAR);
        int beat = bar == null ? 0 : (int) bar.stat("beat");
        boolean turns = beat == TWO_TURN || beat == ONE_TURNS || beat == PODS;
        List<float[]> groups = new java.util.ArrayList<>(); // slot, sums of x, y, z, nx, nz, how many, and the least and the most x
        for (float[] face : faces) {
            boolean ours = face[0] == PartSlot.LIGHT_BAR.ordinal();
            float[] into = null;
            for (float[] group : groups) {
                if (group[0] != face[0]) {
                    continue;
                }
                float n = group[6];
                boolean same = ours && turns ? face[1] > group[7] - 0.9F && face[1] < group[8] + 0.9F
                        : Math.abs(group[1] / n - face[1]) + Math.abs(group[2] / n - face[2]) + Math.abs(group[3] / n - face[3]) < (ours ? 6.0F : 4.0F)
                                && group[4] / n * face[4] + group[5] / n * face[5] > -0.2F && group[1] < 0.0F == face[1] < 0.0F;
                if (same) {
                    into = group;
                    break;
                }
            }
            if (into == null) {
                into = new float[] {face[0], 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, face[1], face[1]};
                groups.add(into);
            }
            for (int i = 1; i < 6; i++) {
                into[i] += face[i];
            }
            into[6]++;
            into[7] = Math.min(into[7], face[1]);
            into[8] = Math.max(into[8], face[1]);
        }
        return groups.stream().map(group -> {
            float n = group[6];
            PartSlot slot = PartSlot.values()[(int) group[0]];
            boolean ours = slot == PartSlot.LIGHT_BAR;
            float size = !ours ? 5.0F : beat == PODS ? 5.5F : turns ? 9.0F : beat == AMBER && group[5] / n > 0.5F ? 3.5F : 7.5F;
            return new Lamp(slot, group[1] / n, group[2] / n, group[3] / n, ours && turns ? 0.0F : group[4] / n, ours && turns ? 0.0F : group[5] / n, size);
        }).toList();
    }
}
