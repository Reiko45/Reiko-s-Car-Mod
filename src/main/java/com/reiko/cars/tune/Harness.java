package com.reiko.cars.tune;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The bundle of wires that comes out of an engine, and which pin of a computer each of them goes to. Every sort of engine has wires of its own
 * colors, and every computer has its pins in its own order for each: there's a diagram of both with them. An engine of the same sort plugs
 * straight back in; another sort has to be wired up again.
 */
public final class Harness {
    /** A wire that isn't on any pin. */
    public static final int LOOSE = -1;
    public static final int PINS = Lead.ALL.size();
    /** None of them on anything. */
    public static final List<Integer> UNWIRED = Collections.nCopies(PINS, LOOSE);
    /** What the wires' insulation can be: the names are in the language file, as {@code wire.reikocars.<n>}. */
    public static final int[] COLORS = {0xD8342C, 0x2E2F34, 0xE8C62A, 0x2F8F3E, 0x2C62C8, 0xE8EAEC, 0xE07A1E, 0x7A3FA8, 0x7B5233, 0xE883AE};
    /** One that has a stripe down it has it in this. */
    public static final int STRIPE = 0xF4F4F2;

    private Harness() {
    }

    private static List<Integer> shuffled(String what) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < PINS; i++) {
            out.add(i);
        }
        Collections.shuffle(out, new Random(what.hashCode() * 31L + 17L));
        return List.copyOf(out);
    }

    /** The pin each lead of {@code engine} goes on, on {@code computer}. */
    public static List<Integer> diagram(CustomPart computer, CustomPart engine) {
        return shuffled(computer.id() + " " + Engines.family(engine));
    }

    /** Which color each lead of {@code engine} is. */
    public static List<Integer> colors(CustomPart engine) {
        return shuffled("wires of " + Engines.family(engine));
    }

    /** Whether {@code lead} of {@code engine} is on the right pin of {@code computer}, which has {@code tune} in it. One that plugs in has them all. */
    public static boolean isRight(EngineTune tune, CustomPart computer, CustomPart engine, Lead lead) {
        return computer.stat("plugs") > 0.0F || lead == Lead.COILS && Engines.isDiesel(engine) || tune.wires().get(lead.ordinal()).equals(diagram(computer, engine).get(lead.ordinal()));
    }

    /** The leads an engine can't start without that aren't where they should be. */
    public static List<Lead> missing(EngineTune tune, CustomPart computer, CustomPart engine) {
        return Lead.ALL.stream().filter(lead -> lead.needed && !isRight(tune, computer, engine, lead)).toList();
    }

    /** How many are right. */
    public static int right(EngineTune tune, CustomPart computer, CustomPart engine) {
        return (int) Lead.ALL.stream().filter(lead -> isRight(tune, computer, engine, lead)).count();
    }
}
