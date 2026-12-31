package com.reiko.cars.bikeparts;

import com.reiko.cars.custom.BikeStance;
import java.util.Arrays;

/**
 * What a fairing, a tail or a saddle of somebody's own has to be made to fit: one motorcycle's sizes, as far as they matter to it. It's measured from somewhere on that motorcycle, and
 * all the numbers are the model's pixels from there: x to the right, y up and z back.
 */
public sealed interface Fit permits Fit.Nose, Fit.Tail, Fit.Seat {
    /** Where it's measured from, on a motorcycle; and whether it goes round with the handlebars. */
    record Spot(Fit fit, float y, float z, boolean turns) {
    }

    /** How {@code design} goes on a motorcycle that stands like that. */
    static Spot on(ShapedDesign design, BikeStance is) {
        float k = is.style().equals("mini") ? 0.72F : 1.0F;
        if (design instanceof FairingDesign fairing) {
            if (fairing.turns()) {
                float[] face = is.face();
                return new Spot(new Nose(true, sixteenth(k), 0.0F, 0.0F, 0.0F, 0.0F), face[0], face[1] + 1.6F, true);
            }
            float[] clamps = is.onFork(is.neck + BikeStance.CLAMP * 0.4F, 0.0F);
            float y = clamps[0] + 0.4F * k;
            float z = clamps[1] + 0.6F * k;
            return new Spot(new Nose(false, sixteenth(k), sixteenth(is.gy - 0.9F - y), sixteenth(is.gz + 2.2F - z), sixteenth(is.backY - y), sixteenth(is.backZ - z)), y, z, false);
        }
        if (design instanceof TailDesign) {
            float y = is.pan(is.seatTo);
            float z = is.seatTo;
            float gap = is.rear.radius() + (is.hard ? 0.75F : is.style().equals("dirt") ? 2.2F : 1.7F);
            return new Spot(new Tail(sixteenth(k), sixteenth(is.climb), sixteenth(is.seatTo - is.seatFrom), sixteenth(is.rear.radius() - y), sixteenth(is.rearAxle - z), sixteenth(gap),
                    sixteenth(is.rear.width() / 2.0F + 0.35F), is.hard), y, z, false);
        }
        return new Spot(new Seat(sixteenth(k), sixteenth(is.climb), sixteenth(is.seatTo - is.seatFrom)), is.seat, is.seatFrom, false);
    }

    /** How much higher than on an ordinary saddle somebody sits whose hips are {@code z} back, on {@code design} on that motorcycle. */
    public static float lift(SaddleDesign design, BikeStance is, float z) {
        Spot spot = on(design, is);
        Seat seat = (Seat) spot.fit;
        float from = seat.z(design, 0.0F);
        float t = Math.clamp((z - spot.z - from) / (seat.z(design, 1.0F) - from), 0.0F, 1.0F);
        return Math.max(0.0F, seat.sprung(design, t) + 0.85F * design.thick(t) * seat.k - 1.25F);
    }

    private static float sixteenth(float of) {
        return Math.round(of * 16.0F) / 16.0F;
    }

    /** The word a shape made for it is asked for by. */
    String model();

    /** What {@code model} is the word for; an ordinary one, if it isn't. */
    static Fit of(ShapedDesign design, String model) {
        try {
            float[] all = new float[0];
            for (String each : model.substring(1).split("_")) {
                all = Arrays.copyOf(all, all.length + 1);
                all[all.length - 1] = (Integer.parseInt(each) - 2000) / 16.0F;
            }
            switch (design) {
                case FairingDesign fairing -> {
                    return new Nose(model.charAt(0) == 'h', all[0], all[1], all[2], all[3], all[4]);
                }
                case TailDesign tail -> {
                    return new Tail(all[0], all[1], all[2], all[3], all[4], all[5], all[6], all[7] > 0.0F);
                }
                case SaddleDesign saddle -> {
                    return new Seat(all[0], all[1], all[2]);
                }
            }
        } catch (RuntimeException e) {
            return on(design, BikeStance.ordinary(com.reiko.cars.car.CarType.CAFE_FRAME)).fit;
        }
    }

    private static String word(char start, float... all) {
        StringBuilder out = new StringBuilder().append(start);
        for (int i = 0; i < all.length; i++) {
            out.append(i == 0 ? "" : "_").append(Math.round(all[i] * 16.0F) + 2000);
        }
        return out.toString();
    }

    /** Where the dot at {@code station} of {@code line} is if that's {@code to} eighths, on the side of it that {@code side} says: 1 for the right. */
    float[] dot(ShapedDesign design, Dial.Line line, int station, float to, int side);

    /**
     * What a fairing has to fit, from the back of its screen in the middle: how big it is, against most; how far down and back the belly of the engine is; and where the frame it's bolted to is.
     *
     * @param turns whether it goes round with the handlebars: then none of the rest matters
     */
    record Nose(boolean turns, float k, float belly, float back, float stayY, float stayZ) implements Fit {
        @Override
        public String model() {
            return word(turns ? 'h' : 'f', k, belly, back, stayY, stayZ);
        }

        /** How far in front of there its nose is. */
        float reach(FairingDesign design) {
            return (turns ? 3.0F + design.get(FairingDesign.REACH) * 0.32F : 5.2F + design.get(FairingDesign.REACH) * 0.5F) * k;
        }

        float[] at(FairingDesign design, float v, float x, float u) {
            float z = v <= FairingDesign.HANDS ? -reach(design) * (1.0F - v / FairingDesign.HANDS) : (v - FairingDesign.HANDS) / (FairingDesign.LONGEST - FairingDesign.HANDS) * (turns ? 13.0F * k : back);
            return new float[] {x * k, height(u), z};
        }

        /** Near the headlight a pixel's a pixel, and what's further down is as far down as the motorcycle is. */
        private float height(float u) {
            if (turns || u >= FairingDesign.SQUEEZED) {
                return u * k;
            }
            float from = FairingDesign.SQUEEZED * k;
            return from + (belly - from) * (u - FairingDesign.SQUEEZED) / (FairingDesign.BELLY - FairingDesign.SQUEEZED);
        }

        /** Where the back of the headlight goes. */
        public float[] lamp(FairingDesign design) {
            float[] at = at(design, 0.0F, 0.0F, (design.top(0.0F) + design.low(0.0F)) / 2.0F);
            return new float[] {0.0F, at[1], at[2] + 2.9F};
        }

        @Override
        public float[] dot(ShapedDesign of, Dial.Line line, int station, float to, int side) {
            FairingDesign design = (FairingDesign) of;
            float v = design.rows()[station];
            float u = to * ShapedDesign.EIGHTH;
            float top = design.top(v);
            float low = design.low(v);
            if (line == FairingDesign.WIDE) {
                return at(design, v, side * u, low + (top - low) * 0.45F);
            }
            return at(design, v, side * (line == FairingDesign.TOP && v <= FairingDesign.BROW ? 0.0F : design.skin(v, line == FairingDesign.TOP ? 0.0F : 1.0F)[0]), u);
        }
    }

    /**
     * What a tail has to fit, from the end of the seat's pan: how big it is; how much that climbs, and how long it is; where the back axle is; how far out from that a fender has to be;
     * half as wide as that has to be; and whether there's nothing springy at the back.
     */
    record Tail(float k, float climb, float seat, float wheelY, float wheelZ, float gap, float tire, boolean hard) implements Fit {
        @Override
        public String model() {
            return word('g', k, climb, seat, wheelY, wheelZ, gap, tire, hard ? 1.0F : 0.0F);
        }

        /** How much higher than its end the seat's pan is there. */
        float pan(float z) {
            return climb * ((float) Math.pow(Math.clamp(1.0F + z / seat, 0.0F, 1.0F), 1.4) - 1.0F);
        }

        /** How far round the wheel a fender starts: any further and it's into the frame. */
        private float front() {
            return hard ? -34.0F : -28.0F;
        }

        float degrees(TailDesign design, float t) {
            return Curve.mix(front(), design.round(), t);
        }

        float[] round(float degrees, float x, float out) {
            double turn = Math.toRadians(degrees);
            float r = Math.max(0.6F, gap + out);
            return new float[] {x, wheelY + r * (float) Math.cos(turn), wheelZ + r * (float) Math.sin(turn)};
        }

        float[] at(TailDesign design, float t, float x, float u) {
            if (!design.isCowl()) {
                return round(degrees(design, t), x, u);
            }
            float z = Curve.mix(-TailDesign.AHEAD, design.behind(), t) * k;
            return new float[] {x * k, pan(Math.min(0.0F, z)) + u * k, z};
        }

        /** Where the back of the taillight goes. */
        public float[] lamp(TailDesign design) {
            if (design.isCowl()) {
                float[] at = at(design, 1.0F, 0.0F, (design.top(1.0F) + design.low(1.0F)) / 2.0F);
                return new float[] {0.0F, at[1], at[2] + 0.35F};
            }
            float degrees = Math.min(design.round() - 5.0F, 60.0F);
            float t = (degrees - front()) / (design.round() - front());
            return round(degrees, 0.0F, design.top(t) + 0.65F);
        }

        @Override
        public float[] dot(ShapedDesign of, Dial.Line line, int station, float to, int side) {
            TailDesign design = (TailDesign) of;
            float t = TailDesign.AT[station];
            float u = to * ShapedDesign.EIGHTH;
            float top = design.top(t);
            float low = design.low(t);
            if (line == TailDesign.WIDE) {
                return at(design, t, side * u, low + (top - low) * 0.45F);
            }
            if (line == TailDesign.BROAD) {
                return at(design, t, side * (u + tire), low + (top - low) * 0.5F);
            }
            if (line == TailDesign.SKIRT) {
                return at(design, t, side * (design.wide(t) + tire), -u);
            }
            return at(design, t, line == TailDesign.LOW ? side * design.skin(t, 1.0F, tire)[0] : 0.0F, u);
        }
    }

    /** What a saddle has to fit, from the front of the seat's pan: how big it is, how much that climbs, and how long it is. */
    record Seat(float k, float climb, float seat) implements Fit {
        @Override
        public String model() {
            return word('k', k, climb, seat);
        }

        float pan(float z) {
            return climb * (float) Math.pow(Math.max(0.0F, z / seat), 1.4);
        }

        float z(SaddleDesign design, float t) {
            return Curve.mix(-design.creeps() * k, (seat + 0.4F) * (1.0F - design.shorter()), t);
        }

        /** How much higher than the pan it's held there. */
        float sprung(SaddleDesign design, float t) {
            return design.under() == SaddleDesign.Under.FRAME ? 0.0F : (0.35F + 1.05F * t) * k;
        }

        float[] at(SaddleDesign design, float t, float x, float y) {
            float z = z(design, t);
            return new float[] {x * k, pan(z) + sprung(design, t) + y * k, z};
        }

        @Override
        public float[] dot(ShapedDesign of, Dial.Line line, int station, float to, int side) {
            SaddleDesign design = (SaddleDesign) of;
            float t = SaddleDesign.AT[station];
            float is = to * ShapedDesign.EIGHTH;
            return line == SaddleDesign.WIDE ? at(design, t, side * is, design.thick(t) * 0.42F) : at(design, t, 0.0F, is);
        }
    }
}
