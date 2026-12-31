import com.reiko.cars.headers.HeaderFit;
import com.reiko.cars.headers.HeaderLayout;
import com.reiko.cars.headers.HeaderPlan;
import com.reiko.cars.headers.HeaderPlan.Point;
import com.reiko.cars.headers.HeaderRoute;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Finds the bends of the headers there are to start from at a Header Bench, and writes them into HeaderReady.java. From the top of the project, once the mod's compiled:
 *
 * <pre>java -cp build/classes/java/main tools/headers/Ready.java</pre>
 */
public final class Ready {
    private static final Path FILE = Path.of("src/main/java/com/reiko/cars/headers/HeaderReady.java");
    /** How wide pipes are to be for each layout, in eighths over an inch and a quarter. */
    private static final int[] WIDE = {2, 4, 4, 2, 4, 5, 5, 8};

    /** How long, in inches; how much wider or narrower than most; whether they're joined two at a time first; how long the collector is; and whether it's for a turbo. */
    private record Want(float inches, int wider, boolean pairs, int collector, boolean turbo, boolean uneven) {
    }

    /** In the order of HeaderDesign.Preset. */
    private static final List<Want> WANTS = List.of(new Want(18, 0, false, 1, false, false), new Want(31, -1, true, 2, false, false), new Want(24, 0, false, 1, false, false),
            new Want(21, 1, false, 2, false, false), new Want(15, -1, false, 1, true, false), new Want(20, 0, false, 1, false, true));

    public static void main(String[] args) throws IOException {
        HeaderLayout[] layouts = HeaderLayout.values();
        List<String> made = IntStream.range(0, WANTS.size() * layouts.length).parallel().mapToObj(i -> find(WANTS.get(i / layouts.length), layouts[i % layouts.length])).toList();
        StringBuilder out = new StringBuilder();
        for (int row = 0; row < WANTS.size(); row++) {
            out.append("        {");
            for (int i = 0; i < layouts.length; i++) {
                out.append(i == 0 ? "" : i == 4 ? ",\n            " : ", ").append('"').append(made.get(row * layouts.length + i)).append('"');
            }
            out.append(row + 1 < WANTS.size() ? "},\n" : "}\n");
        }
        String file = Files.readString(FILE);
        int from = file.indexOf("CODES = {\n") + "CODES = {\n".length();
        Files.writeString(FILE, file.substring(0, from) + out + file.substring(file.indexOf("    };\n", from)));
    }

    private static String find(Want want, HeaderLayout layout) {
        HeaderPlan plan = new HeaderPlan(layout, want.turbo, WIDE[layout.ordinal()] + want.wider, want.pairs, want.collector, Collections.nCopies(layout.pipes * HeaderPlan.EACH, new Point(0, 0, 0)));
        HeaderPlan best = null;
        float least = Float.MAX_VALUE;
        // Whatever's nearest to the length that can be made, going a bit longer or narrower if it won't fit.
        for (int go = 0; go < 14; go++) {
            float inches = want.inches + (go % 7 - 2) * 0.8F;
            HeaderPlan found = HeaderFit.fit(HeaderFit.spread(go < 7 ? plan : plan.withTube(plan.tube() - 1)), inches, want.uneven ? uneven(layout.pipes) : null);
            HeaderRoute route = HeaderRoute.of(found);
            float off = Math.abs(route.length() - want.inches) + (want.uneven ? 0.0F : route.spread() * 3.0F) + route.bend() * 0.03F + (go < 7 ? 0.0F : 2.0F) + (route.isSound() ? 0.0F : 1000.0F);
            if (off < least) {
                least = off;
                best = found;
            }
        }
        HeaderRoute route = HeaderRoute.of(best);
        System.out.printf("%-7s %.0f in: %.1f in, %.1f apart, %.0f degrees, %.3f wide%s%n", layout, want.inches, route.length(), route.spread(), route.bend(), best.inches(), route.isSound() ? "" : "  CAN'T BE MADE");
        byte[] bytes = new byte[2 + best.points().size() * 3];
        bytes[0] = (byte) best.tube();
        bytes[1] = (byte) ((best.turbo() ? 1 : 0) | (best.pairs() ? 2 : 0) | best.collector() << 2);
        for (int i = 0; i < best.points().size(); i++) {
            Point point = best.points().get(i);
            bytes[2 + i * 3] = (byte) point.x();
            bytes[3 + i * 3] = (byte) point.y();
            bytes[4 + i * 3] = (byte) point.z();
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** How much longer than the rest each is to be, for ones that aren't meant to be even. */
    private static float[] uneven(int pipes) {
        float[] out = new float[pipes];
        for (int i = 0; i < pipes; i++) {
            out[i] = i < pipes / 2 ? 5.5F : -5.5F;
        }
        return out;
    }
}
