package com.reiko.cars.dashboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The wires behind a dashboard somebody's making: each has a plug on the end of it, and a socket that it belongs in, which looks the same. Some look a lot like
 * another. A plug in the wrong socket sparks. Both sides make up the same ones for the same dashboard, so the server can tell how it went.
 */
public final class Loom {
    /** The fewest there are, if there are any, and the most. */
    private static final int FEWEST = 3;
    public static final int MOST = 8;
    /** As many tries as get sent. */
    public static final int TRIES = 64;
    private static final int SPARK = 20;

    /** What a wire looks like: its color and that of the stripe down it, and how many pins its plug has. */
    public record Wire(DashColor color, DashColor stripe, int pins) {
    }

    private static final DashColor[] COLORS = {DashColor.RED, DashColor.BLUE, DashColor.YELLOW, DashColor.GREEN, DashColor.WHITE, DashColor.ORANGE, DashColor.PURPLE, DashColor.BROWN};

    private final List<Wire> wires = new ArrayList<>();
    /** Which wire each socket's for. */
    private final List<Integer> sockets = new ArrayList<>();
    private final boolean[] in;
    private int sparks;
    private int done;

    public Loom(DashDesign design) {
        int count = design.wired() == 0 ? 0 : Math.clamp(design.wired(), FEWEST, MOST);
        Random random = new Random(design.code().hashCode() * 31L + 7L);
        List<DashColor> colors = new ArrayList<>(List.of(COLORS));
        Collections.shuffle(colors, random);
        for (int i = 0; i < count; i++) {
            // Every other one's the color of the one before it, and only its stripe and its pins tell them apart.
            DashColor color = colors.get(i / 2);
            DashColor stripe = colors.get(i / 2 + 4);
            wires.add(new Wire(color, i % 2 == 0 ? stripe : color == DashColor.WHITE || stripe == DashColor.WHITE ? DashColor.BLACK : DashColor.WHITE, 1 + (i % 2 + i / 2) % 4));
            sockets.add(i);
        }
        Collections.shuffle(wires, random);
        do {
            Collections.shuffle(sockets, random);
        } while (count > 1 && sockets.get(0) == 0);
        in = new boolean[count];
    }

    public int count() {
        return in.length;
    }

    public Wire wire(int i) {
        return wires.get(i);
    }

    /** The wire that socket {@code i} is for. */
    public int socket(int i) {
        return sockets.get(i);
    }

    public boolean isIn(int wire) {
        return in[wire];
    }

    /** What's to be sent for having tried {@code wire} in {@code socket}. */
    public static byte pack(int wire, int socket) {
        return (byte) (wire << 4 | socket);
    }

    /** Tries a wire in a socket: whether it was the right one. */
    public boolean plug(int tried) {
        int wire = tried >> 4 & 15;
        int socket = tried & 15;
        if (isOver() || wire >= in.length || socket >= in.length || in[wire] || in[sockets.get(socket)]) {
            return false;
        }
        if (sockets.get(socket) != wire) {
            sparks++;
            return false;
        }
        in[wire] = true;
        done++;
        return true;
    }

    public int sparks() {
        return sparks;
    }

    public boolean isOver() {
        return done == in.length;
    }

    /** How it went, 0 to 100. */
    public int score() {
        return in.length == 0 ? 100 : Math.clamp(100L * done / in.length - (long) SPARK * sparks, 0, 100);
    }

    /** The same, once all of {@code tries} have been made. */
    public Loom after(byte[] tries) {
        for (byte tried : tries) {
            plug(tried);
        }
        return this;
    }
}
