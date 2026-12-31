package com.reiko.cars.dashboard;

import com.google.gson.JsonObject;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.wheels.WheelLetters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The little pictures there are for warning lamps and switches, as tools/dashboard/icons.py draws them, and letters: as squares, and as boxes to draw those with. */
public final class DashIcons {
    /** How many squares a picture is each way. */
    public static final int SIZE = 12;

    /** From one square to another, across and down: the second's just past the end. */
    public record Box(int x0, int y0, int x1, int y1) {
    }

    private static final Map<String, int[]> ROWS = new HashMap<>();
    private static final Map<String, List<Box>> BOXES = Collections.synchronizedMap(new HashMap<>());
    /** What's been written lately: there's no end of numbers. */
    private static final Map<String, List<Box>> WRITTEN = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, List<Box>> oldest) {
            return size() > 600;
        }
    });

    static {
        JsonObject json = CustomParts.json("dash_icons").getAsJsonObject();
        json.entrySet().forEach(each -> {
            int[] rows = new int[SIZE];
            for (int i = 0; i < SIZE; i++) {
                rows[i] = Integer.parseInt(each.getValue().getAsString(), i * 3, i * 3 + 3, 16);
            }
            ROWS.put(each.getKey(), rows);
        });
    }

    private DashIcons() {
    }

    public static boolean has(String name) {
        return ROWS.containsKey(name) || name.length() == 1;
    }

    /** Whether the square {@code x} across and {@code y} down is part of the picture called {@code name}, or of the number, for one that's only that. */
    public static boolean is(String name, int x, int y) {
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) {
            return false;
        }
        if (name.length() == 1) {
            // (A number's drawn double, or there'd be next to nothing of it.)
            return WheelLetters.is(name, x < 1 ? -1 : (x - 1) / 2, y * WheelLetters.HEIGHT / SIZE);
        }
        int[] rows = ROWS.get(name);
        return rows != null && (rows[y] >> SIZE - 1 - x & 1) != 0;
    }

    /** What the picture called {@code name} is made of. */
    public static List<Box> boxes(String name) {
        return BOXES.computeIfAbsent(name, key -> boxes(SIZE, SIZE, (x, y) -> is(key, x, y)));
    }

    /** What {@code text} is made of, in squares {@link WheelLetters#HEIGHT} high. */
    public static List<Box> letters(String text) {
        return WRITTEN.computeIfAbsent(text, key -> boxes(WheelLetters.width(key), WheelLetters.HEIGHT, (x, y) -> WheelLetters.is(key, x, y)));
    }

    /** What figures are made of, and how many squares wide they are: there can be a colon in these, as a clock has. */
    public record Figures(List<Box> boxes, int wide) {
    }

    public static Figures figures(String text) {
        List<Box> out = new ArrayList<>();
        int x = 0;
        for (int i = 0; i < text.length(); i++) {
            x += i > 0 ? 1 : 0;
            char letter = text.charAt(i);
            if (letter == ':') {
                out.add(new Box(x, 2, x + 1, 3));
                out.add(new Box(x, 4, x + 1, 5));
                x += 1;
            } else {
                String one = String.valueOf(letter);
                for (Box box : letters(one)) {
                    out.add(new Box(box.x0() + x, box.y0(), box.x1() + x, box.y1()));
                }
                x += Math.max(1, WheelLetters.width(one));
            }
        }
        return new Figures(out, x);
    }

    private interface Square {
        boolean is(int x, int y);
    }

    /** As few boxes as there's need for: each as far across as it goes, and then as far down. */
    private static List<Box> boxes(int wide, int high, Square square) {
        boolean[] done = new boolean[wide * high];
        List<Box> out = new ArrayList<>();
        for (int y = 0; y < high; y++) {
            for (int x = 0; x < wide; x++) {
                if (done[y * wide + x] || !square.is(x, y)) {
                    continue;
                }
                int x1 = x;
                while (x1 < wide && !done[y * wide + x1] && square.is(x1, y)) {
                    x1++;
                }
                int y1 = y + 1;
                while (y1 < high) {
                    boolean all = true;
                    for (int i = x; i < x1; i++) {
                        all &= !done[y1 * wide + i] && square.is(i, y1);
                    }
                    if (!all) {
                        break;
                    }
                    y1++;
                }
                for (int i = y; i < y1; i++) {
                    for (int j = x; j < x1; j++) {
                        done[i * wide + j] = true;
                    }
                }
                out.add(new Box(x, y, x1, y1));
            }
        }
        return List.copyOf(out);
    }
}
