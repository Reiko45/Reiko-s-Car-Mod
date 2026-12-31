package com.reiko.cars.chassis;

import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.TrailerDesign.Dot;
import com.reiko.cars.chassis.TrailerDesign.Hitch;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

/** Trailers to start drawing from: the shapes people have always built them in, and a few that hardly anybody has. */
public enum TrailerTemplate {
    /** Small, square and handy. */
    UTILITY(Hitch.BALL, Gauge.THIN, 5, true, false, 48, 30, new int[] {28}, "0 12.5 48 12.5", "0 10.5", "0 36"),
    /** Just wide enough for a motorcycle or two, with a pointed front and its floor right down by the road. */
    MOTORCYCLE(Hitch.BALL, Gauge.THIN, 5, true, false, 46, 30, new int[] {28}, "0 3 9 9.5 46 9.5", "0 8.5", "0 30"),
    /** A pointed nose that parts the wind. */
    V_NOSE(Hitch.BALL, Gauge.STANDARD, 5, true, false, 88, 30, new int[] {46, 58}, "0 2.5 16 13.6 88 13.6", "0 11", "0 46"),
    /** Round at the front and drawn out thin at the back, like a drop of water. */
    TEARDROP(Hitch.BALL, Gauge.THIN, 6, true, false, 60, 30, new int[] {35}, "0 6~ 14 11~ 34 12~ 60 9.5", "0 10.5", "0 18~ 13 33~ 25 37~ 60 20~"),
    /** With its floor over its wheels, and so as wide as a road lets it be. */
    DECK_OVER(Hitch.BALL, Gauge.HEAVY, 6, false, false, 108, 32, new int[] {64, 79}, "0 17", "0 17", "0 52"),
    /** High at both ends and low in between, for what's tall or won't climb. */
    DROP_CENTER(Hitch.FIFTH, Gauge.HEAVY, 5, false, true, 124, 30, new int[] {92, 105}, "0 17", "0 18 22 18 32 8 78 8 86 14.5 124 14.5", "0 54"),
    /** High over a truck's fifth wheel, then a step down. */
    STEP_DECK(Hitch.FIFTH, Gauge.HEAVY, 5, false, true, 148, -16, new int[] {112, 125}, "0 17", "0 20.5 36 20.5 41 14 148 14", "0 58"),
    /** Low at the back, to drive straight up onto. */
    WEDGE(Hitch.FIFTH, Gauge.HEAVY, 5, false, false, 140, 32, new int[] {86, 99}, "0 14 20 16.5 140 16.5", "0 19~ 90 14~ 140 10.5", "0 56"),
    /** Four axles, for whatever nothing else will carry. */
    HEAVY(Hitch.FIFTH, Gauge.BOX, 7, false, true, 156, 34, new int[] {84, 100, 116, 132}, "0 18", "0 21", "0 60");

    private final Hitch hitch;
    private final Gauge gauge;
    private final int wheel;
    private final boolean outside;
    private final boolean dual;
    private final int length;
    private final int reach;
    private final int[] axles;
    private final List<List<Dot>> lines;

    /** Each line's dots, as how far back and how high or wide in pixels, with a ~ after one that's smooth. One dot's a line that's straight all along. */
    TrailerTemplate(Hitch hitch, Gauge gauge, int wheel, boolean outside, boolean dual, int length, int reach, int[] axles, String... lines) {
        this.hitch = hitch;
        this.gauge = gauge;
        this.wheel = wheel;
        this.outside = outside;
        this.dual = dual;
        this.length = length;
        this.reach = reach;
        this.axles = axles;
        List<List<Dot>> all = new ArrayList<>();
        for (String line : lines) {
            List<Dot> dots = line(line);
            if (dots.size() == 1) {
                dots.add(new Dot(length * 2, dots.getFirst().at(), false));
            }
            all.add(List.copyOf(dots));
        }
        this.lines = List.copyOf(all);
    }

    /** Dots written out as above. */
    public static List<Dot> line(String line) {
        List<Dot> dots = new ArrayList<>();
        String[] words = line.split(" ");
        for (int i = 0; i + 1 < words.length; i += 2) {
            boolean smooth = words[i + 1].endsWith("~");
            dots.add(new Dot(Math.round(Float.parseFloat(words[i]) * 2.0F), Math.round(Float.parseFloat(words[i + 1].replace("~", "")) * 2.0F), smooth));
        }
        return dots;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("chassis.reikocars.trailer_template." + id());
    }

    /** One of these, called what {@code like} is and with its finish. */
    public TrailerDesign on(TrailerDesign like) {
        return of(like.name, like.metal, like.finish);
    }

    public TrailerDesign of(String name, Metal metal, int finish) {
        int[] at = axles.clone();
        for (int i = 0; i < at.length; i++) {
            at[i] *= 2;
        }
        return TrailerDesign.of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, at, lines);
    }

    /** What's on a table that nobody's drawn a trailer on yet. */
    public static TrailerDesign fresh() {
        return UTILITY.of("", Metal.STEEL, FrameDesign.BARE);
    }

    /** Which of these it's just the same as, but for its metal and its finish; or null. */
    @Nullable
    public static TrailerTemplate in(TrailerDesign design) {
        for (TrailerTemplate template : values()) {
            if (template.on(design).equals(design)) {
                return template;
            }
        }
        return null;
    }

    /** Some trailer nobody's seen before, that can be built. */
    public static TrailerDesign surprise(TrailerDesign like, RandomSource random) {
        TrailerDesign out = like;
        for (int tries = 0; tries < 16; tries++) {
            out = values()[random.nextInt(values().length)].on(like);
            out = out.longer(Math.round(out.length * (0.8F + 0.4F * random.nextFloat())));
            if (random.nextInt(3) == 0) {
                out = out.wheels(out.wheel + random.nextInt(3) - 1, out.outside, out.dual);
            }
            for (TrailerDesign.Line line : TrailerDesign.Line.values()) {
                List<Dot> dots = new ArrayList<>(out.dots(line));
                int all = switch (line) {
                    case PLAN -> random.nextInt(5) - 2;
                    case FLOOR -> random.nextInt(4) - 1;
                    case ROOF -> random.nextInt(25) - 14;
                };
                for (int i = 0; i < dots.size(); i++) {
                    int own = line == TrailerDesign.Line.FLOOR ? 0 : random.nextInt(line == TrailerDesign.Line.ROOF ? 11 : 5) - (line == TrailerDesign.Line.ROOF ? 5 : 2);
                    dots.set(i, new Dot(dots.get(i).z(), dots.get(i).at() + all + own, dots.get(i).smooth()));
                }
                if (random.nextInt(3) == 0 && dots.size() < 5) { // and a bend somewhere there wasn't one
                    int z = out.length * 2 * (1 + random.nextInt(3)) / 4;
                    int at = Math.round(out.at(line, out.front() + z / 2.0F) * 2.0F) + (line == TrailerDesign.Line.FLOOR ? 0 : random.nextInt(7) - 3);
                    dots.add(new Dot(z, at, true));
                }
                out = out.with(line, dots);
            }
            out = TrailerTest.righted(out);
            if (TrailerTest.of(out).faults.isEmpty()) {
                return out;
            }
        }
        return out;
    }
}
