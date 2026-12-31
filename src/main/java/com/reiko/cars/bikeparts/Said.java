package com.reiko.cars.bikeparts;

import com.reiko.cars.dashboard.DashColor;
import java.util.Arrays;
import java.util.List;

/** Designs written out in words, for the ones there are to start from. */
public final class Said {
    private Said() {
    }

    static ShapedDesign all(ShapedDesign plain, int[][] dots, List<Dial.Line> lines, String rest) {
        // (What it's bolted to first, as that says how far the dots can go.)
        ShapedDesign out = with(plain, Arrays.stream(rest.split(" ")).filter(word -> word.startsWith("mount=") || word.startsWith("tail=")).reduce("", (a, b) -> a + " " + b));
        for (int pass = 0; pass < 2; pass++) { // (and twice, in case one's in another's way)
            for (int i = 0; i < lines.size(); i++) {
                for (int j = 0; j < dots[i].length; j++) {
                    out = out.with(lines.get(i).at(j), dots[i][j]);
                }
            }
        }
        for (int i = 0; i < lines.size(); i++) {
            for (int j = 0; j < dots[i].length; j++) {
                if (out.get(lines.get(i).at(j)) != dots[i][j]) {
                    throw new IllegalArgumentException(lines.get(i).key() + " " + j + " can't be " + dots[i][j]);
                }
            }
        }
        return with(out, rest);
    }

    /** {@code design} with what {@code words} say: "vents=SLOTS tall=3", as in the language file but for how it's written. */
    public static ShapedDesign with(ShapedDesign design, String words) {
        ShapedDesign out = design;
        for (String word : words.split(" ")) {
            if (word.isEmpty()) {
                continue;
            }
            String[] of = word.split("=");
            Dial dial = design.dials().stream().filter(each -> each.kind != Dial.Kind.DOT && each.key.equals(of[0])).findFirst().orElseThrow(() -> new IllegalArgumentException("No such thing as " + of[0]));
            int to = switch (dial.kind) {
                case WHICH -> which(dial, of[1]);
                case COLOR -> DashColor.valueOf(of[1]).ordinal();
                default -> Integer.parseInt(of[1]);
            };
            out = out.with(dial, to);
            if (out.get(dial) != to) {
                throw new IllegalArgumentException(word + " isn't possible");
            }
        }
        return out;
    }

    private static int which(Dial dial, String name) {
        for (int i = dial.least; i <= dial.most; i++) {
            if (dial.word(i).equalsIgnoreCase(name)) {
                return i;
            }
        }
        throw new IllegalArgumentException(dial.key + " can't be " + name);
    }
}
