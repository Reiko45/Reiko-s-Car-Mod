package com.reiko.cars.bodykit;

import com.reiko.cars.glass.Outline;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * Something that's on a grille, a bumper or a spoiler, or a hole that's cut in it. {@code x} and {@code y} are its middle on the board (see {@link KitDesign#HALF}):
 * x from the middle of the car, y down from the top. {@code w} and {@code h} are how wide and tall it is there. {@code shape} and {@code style} are what they say for
 * each kind; {@code skin} is what it's made of, and {@code both} whether there's another on the other side of the car.
 */
public record KitThing(Kind kind, int x, int y, int w, int h, int shape, int style, Skin skin, boolean both, int slant) {
    /** What it can be. They're saved in this order, so new ones go last. */
    public enum Kind {
        /** An opening: {@code shape} is its outline, and {@code style} what's across it. */
        HOLE("fr", 6, 90, 6, 48, 40, 14, 8, Skin.BLACK),
        /** A piece of something else let in: {@code shape} is its outline. */
        PANEL("fr", 6, 96, 4, 56, 40, 12, 8, Skin.BLACK),
        /** Where the license plate goes. There's only one, and it's always in the middle. */
        PLATE("fr", 44, 44, 23, 23, 44, 23, 1, Skin.BLACK),
        /** A round lamp; {@code shape} is the color of its lens. */
        LAMP("gfr", 7, 28, 7, 28, 14, 14, 8, Skin.CHROME),
        /** A square one. */
        BLOCK("gfr", 8, 64, 6, 24, 24, 10, 8, Skin.BLACK),
        /** A line of light. */
        STRIP("gfrs", 12, 96, 2, 5, 56, 3, 4, Skin.BLACK),
        /** {@code shape} is which. */
        EMBLEM("gfrs", 8, 40, 8, 40, 18, 18, 3, Skin.CHROME),
        /** A row of them: {@code style} is how near each other. */
        RIVETS("gfr", 12, 96, 3, 6, 60, 4, 6, Skin.CHROME),
        HOOK("fr", 8, 16, 8, 16, 10, 10, 4, Skin.ENAMEL),
        /** An upright that keeps other people's bumpers off. */
        GUARD("fr", 5, 14, 14, 48, 8, 28, 4, Skin.CHROME),
        /** A chrome cone; {@code shape} is what its tip's like. */
        BULLET("gfr", 10, 30, 10, 30, 20, 20, 4, Skin.CHROME),
        /** A blade at the corner, for the air. */
        CANARD("fr", 10, 30, 3, 14, 20, 6, 6, Skin.CARBON),
        /** A hoop of tube, up over whatever's there. */
        HOOP("fr", 20, 90, 14, 60, 56, 36, 2, Skin.BLACK),
        /** A tray under the bumper: {@code shape} is how far it sticks out. */
        SPLITTER("f", 20, 96, 3, 3, 72, 3, 1, Skin.CARBON),
        /** Upright fins under the back; {@code shape} is how many. */
        FINS("r", 20, 80, 10, 40, 48, 22, 1, Skin.CARBON),
        /** Something to stand on. */
        STEP("r", 16, 90, 4, 8, 40, 5, 2, Skin.STEEL),
        /** What a trailer goes on. */
        BALL("r", 10, 10, 10, 10, 10, 10, 1, Skin.CHROME),
        /** A little upright fin, on top of a spoiler. */
        STRAKE("s", 10, 40, 4, 20, 20, 10, 4, Skin.CARBON);

        final String on;
        public final int leastW;
        public final int mostW;
        public final int leastH;
        public final int mostH;
        /** What size it comes in, till somebody changes it. */
        public final int firstW;
        public final int firstH;
        /** How many of them there can be. */
        public final int most;
        public final Skin first;

        Kind(String on, int leastW, int mostW, int leastH, int mostH, int firstW, int firstH, int most, Skin first) {
            this.on = on;
            this.leastW = leastW;
            this.mostW = mostW;
            this.leastH = leastH;
            this.mostH = mostH;
            this.firstW = firstW;
            this.firstH = firstH;
            this.most = most;
            this.first = first;
        }

        public boolean isFor(KitDesign.What what) {
            return on.indexOf(what.letter) >= 0;
        }

        /** How many shapes there are to pick from, or 0 if it's always the same. */
        public int shapes() {
            return switch (this) {
                case HOLE, PANEL -> Outline.Preset.values().length + 1;
                case LAMP, BLOCK, STRIP -> LENSES;
                case EMBLEM -> Emblem.values().length;
                case BULLET -> 3;
                case SPLITTER -> 6;
                case FINS -> 8;
                case HOOP -> 3;
                default -> 0;
            };
        }

        /** How many styles; what that is is in {@link KitThing#style}. */
        public int styles() {
            return switch (this) {
                case HOLE -> Fill.values().length;
                case LAMP, RIVETS -> 4;
                case BLOCK, SPLITTER, HOOK, GUARD -> 3;
                case HOOP -> 2;
                default -> 0;
            };
        }

        /** Whether it's as wide as it's tall, whatever it's on. */
        public boolean isRound() {
            return this == LAMP || this == EMBLEM || this == BULLET || this == HOOK || this == BALL;
        }

        /** Whether it stays in the middle of the car. */
        public boolean isCentered() {
            return this == PLATE || this == HOOP || this == SPLITTER || this == FINS || this == STEP || this == BALL;
        }

        /** Whether it can only be at one height: at the bottom edge, or on top. */
        public boolean isLevel() {
            return this == SPLITTER || this == FINS || this == BALL || this == STRAKE;
        }

        /** Whether something else can't go over it: a hole, and a panel, can have whatever's wanted on them. */
        public boolean isUnder() {
            return this == HOLE || this == PANEL;
        }

        public boolean hasSkin() {
            return this != PLATE && this != BALL;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("bodykit.reikocars.thing." + id());
        }

        public Component hint() {
            return Component.translatable("bodykit.reikocars.thing." + id() + ".hint");
        }
    }

    /** What emblems there are. */
    public enum Emblem {
        DISC, SHIELD, WINGS, STAR, BAR, HEART, BOLT, SKULL
    }

    /** What colors lenses come in: a lamp's glass, and what's round the middle of it. The last is whatever color's been picked for the kit. */
    public static final int LENSES = 6;
    private static final int[] GLASS = {0xFFF6E0, 0xFFD85A, 0xCFE6FF, 0xFF3A30, 0xFFA02E};
    /** How far down a slant goes at the most, either way, in eighths of how tall something is. */
    public static final int STEEPEST = 7;
    /** Which of its shapes is the outline somebody's drawn for it. */
    public static final int OWN = 0;

    public KitThing {
        w = Math.clamp(w, kind.leastW, kind.mostW);
        h = kind.isRound() ? w : Math.clamp(h, kind.leastH, kind.mostH);
        both &= !kind.isCentered();
        x = kind.isCentered() ? 0 : both ? Math.clamp(Math.abs(x), 1, KitDesign.HALF) : Math.clamp(x, -KitDesign.HALF, KitDesign.HALF);
        y = Math.clamp(y, 0, KitDesign.TALL - 1);
        shape = kind.shapes() == 0 ? 0 : Math.clamp(shape, 0, kind.shapes() - 1);
        style = kind.styles() == 0 ? 0 : Math.clamp(style, 0, kind.styles() - 1);
        skin = kind.hasSkin() ? skin : kind.first;
        slant = kind.isUnder() || kind == Kind.CANARD || kind == Kind.BLOCK ? Math.clamp(slant, -STEEPEST, STEEPEST) : 0;
    }

    /** One as it comes. */
    public static KitThing of(Kind kind, int x, int y) {
        return new KitThing(kind, x, y, kind.firstW, kind.firstH, kind == Kind.HOLE || kind == Kind.PANEL ? 1 + Outline.Preset.ROUNDED.ordinal() : kind == Kind.FINS ? 3 : kind == Kind.SPLITTER ? 2 : 0,
                kind == Kind.HOLE ? Fill.MESH.ordinal() : kind == Kind.RIVETS ? 1 : 0, kind.first, !kind.isCentered() && Math.abs(x) > 2, 0);
    }

    public KitThing at(int x, int y) {
        return new KitThing(kind, x, y, w, h, shape, style, skin, both, slant);
    }

    public KitThing sized(int w, int h) {
        return new KitThing(kind, x, y, w, h, shape, style, skin, both, slant);
    }

    public KitThing shaped(int shape, int style) {
        return new KitThing(kind, x, y, w, h, shape, style, skin, both, slant);
    }

    public KitThing in(Skin skin) {
        return new KitThing(kind, x, y, w, h, shape, style, skin, both, slant);
    }

    public KitThing twice(boolean both) {
        return new KitThing(kind, x, y, w, h, shape, style, skin, both, slant);
    }

    public KitThing slanted(int slant) {
        return new KitThing(kind, x, y, w, h, shape, style, skin, both, slant);
    }

    public Fill fill() {
        return Fill.values()[Math.min(style, Fill.values().length - 1)];
    }

    /** Which color its lens is, going by the kit's own. */
    public static int lens(int shape, int accent) {
        return shape < GLASS.length ? GLASS[shape] : accent;
    }

    /** Its outline, for a hole or a panel, on a sheet of its own: one of those there are, or {@code own}. */
    public Outline outline(Outline own) {
        return shape == OWN ? own : Outline.Preset.values()[shape - 1].outline;
    }

    /** All the way round it on the board, for one that's on the side {@code q} of the car: -1 for the left. */
    public float[][] line(Outline own, int q) {
        float[][] line = outline(own).line();
        float[][] out = new float[line.length][];
        for (int i = 0; i < line.length; i++) {
            float across = (line[i][0] - 0.5F) * w;
            float down = (line[i][1] - 0.5F) * h;
            float at = x + across - down * slant / 8.0F;
            out[q < 0 ? line.length - 1 - i : i] = new float[] {q < 0 ? -at : at, y + down};
        }
        return out;
    }

    /** Whether ({@code x}, {@code y}) on the board is over it, or over the other one on the other side. */
    public boolean covers(float x, float y) {
        float half = Math.max(w, 5) / 2.0F;
        return Math.abs(y - this.y) <= Math.max(h, 5) / 2.0F && (Math.abs(x - this.x) <= half || both && Math.abs(x + this.x) <= half);
    }

    /** What its shape's called. */
    public Component shapeName() {
        return switch (kind) {
            case HOLE, PANEL -> shape == OWN ? Component.translatable("bodykit.reikocars.shape.own") : Outline.Preset.values()[shape - 1].displayName();
            case LAMP, BLOCK, STRIP -> Component.translatable("bodykit.reikocars.lens." + shape);
            case EMBLEM -> Component.translatable("bodykit.reikocars.emblem." + Emblem.values()[shape].name().toLowerCase(Locale.ROOT));
            case FINS -> Component.literal(Integer.toString(shape + 2));
            case SPLITTER -> Component.literal(Integer.toString(shape + 1));
            default -> Component.translatable("bodykit.reikocars." + kind.id() + ".shape." + shape);
        };
    }

    public Component styleName() {
        return kind == Kind.HOLE ? fill().displayName() : Component.translatable("bodykit.reikocars." + kind.id() + ".style." + style);
    }
}
