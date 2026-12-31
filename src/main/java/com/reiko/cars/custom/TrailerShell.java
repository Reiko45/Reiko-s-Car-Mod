package com.reiko.cars.custom;

import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.chassis.TrailerDesign.Hitch;
import com.reiko.cars.chassis.TrailerShape;
import com.reiko.cars.chassis.TrailerTest;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.trailer.TrailerType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * How the parts there are for ordinary trailers are made to fit one of somebody's own: each is the one that's made for the ordinary frame
 * that's most like it, pulled longer or shorter, in or out and up or down till it follows the lines that one was drawn with.
 *
 * <p>What's small, like a hinge, a lamp or a post, keeps its shape and is only moved. What's long is cut wherever a line turns, and bent there.
 */
final class TrailerShell {
    /** How long a bit of a part is, at most, that keeps its shape: along the trailer, across it and up. */
    private static final float SHORT = 5.2F;
    private static final float NARROW = 5.0F;
    private static final float THIN = 3.0F;
    /** How much of a part's ends, and of its edges, isn't pulled longer or shorter. */
    private static final float END = 2.0F;
    private static final float EDGE = 3.0F;
    /** How much of a side goes round the nose of one that's pointed, and how much of that stays as it is. */
    private static final float LAP = 3.6F;
    private static final float HEM = 1.7F;
    /** How high stock sides are over the deck. */
    private static final float STOCK = 35.0F;

    /** What there is to a part, as far as making it fit goes. */
    private enum Kind {
        DECK, SIDES, GATE, TOP, LIGHTS, TONGUE, JACK, AXLE, FENDERS
    }

    final TrailerDesign design;
    final TrailerTest test;
    /** The ordinary one that's nearest as long, whose bed, sides and so on it has; and the one with wheels where it has them. */
    private final TrailerFrame bed;
    private final TrailerFrame wheels;
    /** The one that's hitched like it. */
    private final TrailerFrame hitch;
    private final Map<String, PartMesh> bent = new ConcurrentHashMap<>();
    private final Map<String, PartMesh> frames = java.util.Collections.synchronizedMap(new LinkedHashMap<>(4, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, PartMesh> eldest) {
            return size() > 4;
        }
    });

    TrailerShell(TrailerDesign design) {
        this.design = design;
        this.test = TrailerTest.of(design);
        TrailerFrame best = null;
        for (TrailerType type : List.of(TrailerType.SMALL_TRAILER_FRAME, TrailerType.TANDEM_TRAILER_FRAME, TrailerType.LONG_TRAILER_FRAME, TrailerType.SEMI_TRAILER_FRAME)) {
            TrailerFrame each = TrailerFrame.of(type);
            best = best == null || Math.abs(each.back * 2.0F - design.length) < Math.abs(best.back * 2.0F - design.length) ? each : best;
        }
        this.bed = best;
        this.wheels = TrailerFrame.of(design.outside ? TrailerType.TANDEM_TRAILER_FRAME : design.dual ? TrailerType.GOOSENECK_TRAILER_FRAME : TrailerType.LONG_TRAILER_FRAME);
        this.hitch = TrailerFrame.of(design.hitch == Hitch.BALL ? TrailerType.TANDEM_TRAILER_FRAME : design.hasNeck() ? TrailerType.GOOSENECK_TRAILER_FRAME : TrailerType.SEMI_TRAILER_FRAME);
    }

    /** Its own frame, with its joints welded as {@code joints} says. */
    PartMesh frame(String joints) {
        PartMesh made = frames.get(joints);
        if (made == null) {
            PartMesh shape = TrailerShape.of(design, joints);
            made = shape.like(shape);
            frames.put(joints, made);
        }
        return made;
    }

    /** Where everything goes on it, by the slot that's for: as a file has it for an ordinary frame. */
    Map<String, List<Place>> places() {
        Map<String, List<Place>> out = new HashMap<>();
        out.put("deck", List.of(place(bed, Kind.DECK)));
        out.put("sides", List.of(place(bed, Kind.SIDES)));
        out.put("gate", List.of(place(bed, Kind.GATE)));
        out.put("trailer_top", List.of(place(bed, Kind.TOP)));
        out.put("tongue", List.of(place(hitch, Kind.TONGUE)));
        out.put("jack", List.of(place(hitch, Kind.JACK)));
        out.put("trailer_lights", List.of(place(design.outside ? wheels : bed.type == TrailerType.SEMI_TRAILER_FRAME ? bed : TrailerFrame.of(TrailerType.LONG_TRAILER_FRAME), Kind.LIGHTS)));
        out.put("trailer_fenders", List.of(new Place(wheels.type.id(), 0.0F, 0.0F, 0.0F, false, false).bent(new Bend(this, wheels, Kind.FENDERS, fenders()))));
        out.put("coupler", List.of(new Place(hitch.type.id(), 0.0F, design.hitch == Hitch.BALL ? TrailerDesign.BALL_HIGH : TrailerDesign.PIN_HIGH, design.coupler(), false, false)));
        List<Place> brakes = new ArrayList<>();
        String size = String.valueOf(design.wheel);
        for (int i = 0; i < design.axleCount(); i++) {
            float z = design.axle(i);
            out.put(TrailerFrame.axle(i).id(), List.of(new Place(wheels.type.id(), 0.0F, design.wheel, z, false, false).bent(new Bend(this, wheels, Kind.AXLE, i))));
            for (int side = 0; side < 2; side++) {
                float s = side == 0 ? -1.0F : 1.0F;
                brakes.add(new Place("one", s * (design.inner() - 0.4F), design.wheel, z, false, side == 1));
                PartSlot rim = TrailerFrame.rims(i).get(side);
                Place wheel = new Place(size, s * design.track(), design.wheel, z, false, side == 1);
                out.put(rim.id(), List.of(wheel));
                out.put(rim.wheelmate().id(), design.dual ? List.of(wheel, new Place(size, s * design.innerTrack(), design.wheel, z, false, side == 1)) : List.of(wheel));
            }
        }
        out.put("trailer_brakes", List.copyOf(brakes));
        return out;
    }

    private Place place(TrailerFrame like, Kind kind) {
        return new Place(like.type.id(), 0.0F, 0.0F, 0.0F, false, false).bent(new Bend(this, like, kind, 0));
    }

    /** How much higher a tarp goes over sides that are taller than it. */
    float heap() {
        float tall = 0.0F;
        for (float z : design.cuts()) {
            tall = Math.max(tall, design.tallAt(z));
        }
        return bed.heap * Math.min(1.0F, tall / bed.tall);
    }

    /** How high a tank is over the deck {@code z} back: it's squeezed or pulled to go under the roof it'd have. */
    float tank(float z) {
        return (2.0F * Math.min(bed.width - 2.2F, 13.6F) + 1.4F) * design.tallAt(z) / bed.tall;
    }

    /** How many axles the fenders it has are made for. */
    int fenders() {
        return design.outside ? Math.min(2, design.axleCount()) : Math.clamp(design.axleCount(), 2, 3);
    }

    /** What a place does to what goes there. {@code from} is the frame that's made for; {@code n} is which axle it is. */
    record Bend(TrailerShell shell, TrailerFrame from, Kind kind, int n) implements FrameKind.Bend {
        @Override
        public PartMesh of(PartMesh mesh) {
            return shell.bent.computeIfAbsent(mesh.key() + " " + kind + n, key -> shell.fit(mesh, new Fit(shell.design, shell.test, from, kind, n, mesh.part)));
        }

        @Override
        public float[] point(float x, float y, float z) {
            return new Fit(shell.design, shell.test, from, kind, n, "").to(new float[] {x, y, z}, null);
        }
    }

    // ---------------------------------------------------------------- where each bit of a part goes

    /** One part, from where it is on the frame it's made for to where it is on this one. */
    private static final class Fit {
        final TrailerDesign design;
        final TrailerTest test;
        final TrailerFrame from;
        final Kind kind;
        final int n;
        /** How high its frame's top was, and how high a closed body's roof. */
        private final float floor;
        private final float roof;
        /** Whether it's as high as the roof was drawn, whatever that is, or only as much lower as it has to be to go under it. */
        private final boolean shut;
        private final boolean ramp;
        private final boolean doors;
        private final boolean ahead;
        /** Where a pointed or a rounded front's as wide as the rest, for what stands round the edge: what goes round that is only its first bit, or a door might be on a corner. */
        private final float nose;
        /** How far forward it starts: where the bed does, but a tank or a tent wouldn't go in a point. */
        private final float start;
        /** How high a tongue's things stood, and how high they do. */
        private final float stood;
        private final float stands;

        Fit(TrailerDesign design, TrailerTest test, TrailerFrame from, Kind kind, int n, String part) {
            this.design = design;
            this.test = test;
            this.from = from;
            this.kind = kind;
            this.n = n;
            this.floor = from.floor - TrailerDesign.DECK;
            CustomPart is = part.isEmpty() ? null : CustomParts.byId(part);
            boolean tank = is != null && is.stat("tank") > 0.0F && is.stat("logs") <= 0.0F && is.stat("heap") <= 0.0F;
            boolean stock = part.equals("side_stock");
            this.shut = kind == Kind.SIDES && is != null && (is.stat("shut") > 0.0F || tank || stock) || kind == Kind.TOP && !part.equals("top_tarp");
            this.roof = from.floor + (stock ? STOCK : from.tall);
            this.ramp = kind == Kind.GATE && part.startsWith("gate_ramp") && !part.equals("gate_ramp_door");
            this.doors = kind == Kind.GATE && (part.equals("gate_ramp_door") || part.equals("gate_doors") || part.equals("gate_roller"));
            // (What's on the tongue is ahead of the bed, or on the neck; but on a semi trailer, and a headboard on any, it's on the bed.)
            this.ahead = kind == Kind.TONGUE && !part.equals("tongue_headboard") && !design.isPinUnder();
            float nose = design.front();
            if (kind == Kind.SIDES || kind == Kind.TOP) {
                float wide = design.width(design.front(), 0.0F, true) * 0.96F;
                while (nose < design.front() + design.length * 0.45F && design.widthAt(nose) < wide) {
                    nose += 0.5F;
                }
            }
            boolean pointed = nose >= design.front() + 5.0F;
            boolean behind = tank || part.equals("top_canvas");
            this.nose = pointed && !behind ? nose : Float.NaN;
            this.start = pointed && behind ? nose - 2.0F : design.front();
            this.stood = design.hasNeck() ? 30.6F : 10.8F;
            this.stands = !ahead ? 0.0F : design.hasNeck() ? test.standAt(design.front() - 8.0F) : Math.max(test.standAt(design.front() - 9.0F), test.standAt(design.front() - 3.0F));
        }

        /** Whether anything on it follows the lines of the bed, and so has to be cut where they turn. */
        boolean follows() {
            return switch (kind) {
                case DECK, SIDES, TOP -> true;
                case LIGHTS -> true;
                case TONGUE -> !ahead;
                default -> false;
            };
        }

        /** How far back a cut's to be on the part as it was made, for one that's to be {@code z} back when it fits. */
        float was(float z) {
            if (!Float.isNaN(nose)) {
                float in = z - design.front();
                return z >= nose ? line(z, nose - END, design.back(), from.front + LAP - END, from.back) : from.front + (in <= HEM ? in : HEM + (in - HEM) * (LAP - HEM) / (nose - design.front() - HEM));
            }
            return line(z, start, design.back(), from.front, from.back);
        }

        private static float line(float z, float from0, float from1, float to0, float to1) {
            if (z <= from0 + END) {
                return z - from0 + to0;
            }
            if (z >= from1 - END) {
                return z - from1 + to1;
            }
            return to0 + END + (z - from0 - END) * (to1 - to0 - 2.0F * END) / (from1 - from0 - 2.0F * END);
        }

        private float along(float z) {
            if (!Float.isNaN(nose)) {
                float in = z - from.front;
                return in >= LAP ? line(z, from.front + LAP - END, from.back, nose - END, design.back()) : design.front() + (in <= HEM ? in : HEM + (in - HEM) * (nose - design.front() - HEM) / (LAP - HEM));
            }
            return line(z, from.front, from.back, start, design.back());
        }

        /** How far out what was {@code x} out is, where the bed's that wide. */
        private float across(float x, float wide) {
            float is = Math.abs(x);
            float was = from.width;
            float edge = Math.min(EDGE, wide * 0.6F);
            float out = is <= was - EDGE ? is * (wide - edge) / (was - EDGE) : is <= was ? wide - edge + (is - was + EDGE) * edge / EDGE : is - was + wide;
            return x < 0.0F ? -out : out;
        }

        /** How high a body is over the frame's top. Right at its ends it's as high as a little further in: what's there goes round a corner, and mustn't be torn. */
        private float tall(float z) {
            return Math.max(design.tallAt(Math.clamp(z, design.front() + HEM, design.back() - HEM)), TrailerDesign.LEAST_TALL) + TrailerDesign.DECK;
        }

        private float up(float y, float z) {
            float now = design.floorAt(z);
            float over = y - floor;
            if (over <= EDGE) {
                return now + over;
            }
            float tall = tall(z);
            float was = roof - floor;
            if (shut) {
                return y >= roof ? now + tall + y - roof : now + EDGE + (over - EDGE) * (tall - EDGE) / (was - EDGE);
            }
            return now + EDGE + (over - EDGE) * Math.min(1.0F, (tall - EDGE) / (was - EDGE));
        }

        /** Where a point {@code at} there goes: if it's of something small, with the rest of that, which is {@code about} there. */
        float[] to(float[] at, float[] about) {
            return switch (kind) {
                case DECK, SIDES, TOP, LIGHTS -> body(at, about);
                case GATE -> gate(at, about);
                case TONGUE -> ahead ? new float[] {at[0], at[1] - stood + stands, at[2] - from.front + design.front()} : body(at, about);
                case JACK -> jack(at);
                case AXLE -> axle(at, about);
                case FENDERS -> fender(at);
            };
        }

        /** {@code about}'s the middle of what it's part of, along each axis that's too short to be pulled about, and NaN along the others. */
        private float[] body(float[] at, float[] about) {
            boolean short_ = about != null && !Float.isNaN(about[2]);
            boolean narrow = about != null && !Float.isNaN(about[0]);
            boolean thin = about != null && !Float.isNaN(about[1]);
            float middle = short_ ? along(about[2]) : 0.0F;
            float z = short_ ? middle + at[2] - about[2] : along(at[2]);
            float on = Math.clamp(narrow ? middle : z, design.front(), design.back());
            float wide = design.widthAt(on);
            float x = narrow ? across(about[0], wide) + at[0] - about[0] : across(at[0], wide);
            float y = thin ? up(about[1], on) + at[1] - about[1] : up(at[1], on);
            if (narrow && Math.abs(about[0]) > from.width - 4.0F && about[2] > from.front + 0.8F && about[2] < from.back - 0.8F) {
                // On a side that isn't straight, it's turned to lie flat on that.
                float lean = (float) Math.atan((design.widthAt(on + 1.0F) - design.widthAt(on - 1.0F)) / 2.0F);
                if (Math.abs(lean) > 0.04F) {
                    float s = Math.signum(about[0]);
                    float cos = (float) Math.cos(lean);
                    float sin = (float) Math.sin(lean);
                    float dx = at[0] - about[0];
                    float dz = at[2] - about[2];
                    x = across(about[0], wide) + dx * cos + s * dz * sin;
                    z = middle + dz * cos - s * dx * sin;
                }
            }
            return new float[] {x, y, z};
        }

        private float[] gate(float[] at, float[] about) {
            float back = design.back();
            float wide = design.widthAt(back);
            boolean narrow = about != null && !Float.isNaN(about[0]);
            float x = narrow ? across(about[0], wide) + at[0] - about[0] : across(at[0], wide);
            float y;
            if (ramp) {
                float hinge = floor + 0.9F;
                y = at[1] <= hinge ? at[1] - floor + design.floorAt(back) : design.floorAt(back) + 0.9F + (at[1] - hinge) * design.ramp() / from.ramp;
            } else if (doors) {
                float tall = tall(back);
                float over = at[1] - floor;
                y = design.floorAt(back) + (over <= 1.0F ? over : 1.0F + (over - 1.0F) * (tall - 1.0F) / (roof - floor - 1.0F));
            } else {
                y = at[1] - floor + design.floorAt(back);
            }
            return new float[] {x, y, at[2] - from.back + back};
        }

        private float[] jack(float[] at) {
            if (design.hitch == Hitch.BALL) {
                return new float[] {at[0], at[1], at[2] - from.coupler + design.coupler()};
            }
            // Its legs go down from the bed, clear of the wheels and of whatever's under its front.
            float was = from.coupler + (design.hasNeck() ? 34.0F : 22.0F);
            float z = Math.max(design.front() + 4.0F, Math.min(design.hasNeck() ? design.front() + 4.0F : design.coupler() + 22.0F, design.axle(0) - design.wheel - 5.0F));
            float x = Math.min(12.6F, design.width(z - 3.0F, z + 6.0F, false) - 2.4F);
            float foot = 5.0F;
            float top = design.floorAt(z) - (design.outside ? 0.4F : TrailerDesign.JOIST);
            float y = at[1] <= foot ? at[1] : foot + (at[1] - foot) * (top - foot) / (floor - (design.hasNeck() ? 0.0F : 0.4F) - foot);
            float side = Math.abs(at[0]) < 6.0F ? at[0] * x / 12.6F : at[0] - Math.signum(at[0]) * (12.6F - x);
            return new float[] {side, y, at[2] - was + z};
        }

        /** About the axle's own middle, as those are made. */
        private float[] axle(float[] at, float[] about) {
            float tread = from.wheel == 5.0F ? 3.6F : from.wheel == 6.0F ? 4.4F : 5.0F;
            boolean twice = from.type == TrailerType.GOOSENECK_TRAILER_FRAME;
            float inner = from.track - tread / 2.0F - (twice ? tread + 0.3F : 0.0F);
            float seat = design.outside ? from.width - 0.7F : Math.min(twice ? 7.4F : 8.0F, inner - 1.0F);
            float toSeat = design.seat(n);
            boolean narrow = about != null && !Float.isNaN(about[0]);
            float is = narrow ? about[0] : at[0];
            float out = Math.abs(is);
            float x = out <= seat - 1.6F ? out * (toSeat - 1.6F) / (seat - 1.6F) : out <= seat + 1.0F ? out - seat + toSeat
                    : out <= inner ? toSeat + 1.0F + (out - seat - 1.0F) * Math.max(0.1F, design.inner() - toSeat - 1.0F) / Math.max(0.1F, inner - seat - 1.0F) : out - inner + design.inner();
            x = (is < 0.0F ? -x : x) + (narrow ? at[0] - is : 0.0F);
            float deep = from.type == TrailerType.TANDEM_TRAILER_FRAME ? 2.4F : from.type == TrailerType.LONG_TRAILER_FRAME ? 3.4F : 4.2F;
            float high = floor - deep - from.wheel;
            float y = at[1] <= 0.0F ? at[1] : at[1] * design.drop(n) / high;
            return new float[] {x, y, at[2]};
        }

        private float[] fender(float[] at) {
            float tread = from.wheel == 5.0F ? 3.6F : from.wheel == 6.0F ? 4.4F : 5.0F;
            float big = design.wheel / from.wheel;
            float first = from.axles[0];
            float last = first;
            for (int i = 1; i < Math.min(n, from.axles.length); i++) { // (as many as they're made to go over)
                first = Math.min(first, from.axles[i]);
                last = Math.max(last, from.axles[i]);
            }
            float toFirst = design.axle(0);
            float toLast = design.axle(design.axleCount() - 1);
            float z = at[2] <= first ? toFirst + (at[2] - first) * big : at[2] >= last ? toLast + (at[2] - last) * big : toFirst + (at[2] - first) * (toLast - toFirst) / Math.max(1.0F, last - first);
            float out = Math.abs(at[0]);
            float x;
            float y;
            if (design.outside) {
                float outer = from.track + tread / 2.0F + 0.9F;
                float edge = design.track() - 1.35F - design.tread() / 2.0F;
                x = out <= from.width ? out - from.width + edge : edge + (out - from.width) * (design.track() + design.tread() / 2.0F + 0.9F - edge) / (outer - from.width);
                y = at[1] * big;
            } else {
                x = (out - from.track) * design.tread() / tread + design.track();
                float over = 2.0F * from.wheel;
                float under = design.floor(toFirst - design.wheel, toLast + design.wheel, false);
                y = at[1] <= over ? at[1] * big : 2.0F * design.wheel + (at[1] - over) * (under - 2.0F * design.wheel) / (floor - over);
            }
            return new float[] {at[0] < 0.0F ? -x : x, y, z};
        }
    }

    // ---------------------------------------------------------------- bending them

    /** Which of its bits each face of a part is on: the ones with a corner in the same place are one bit. Kept by what the part is. */
    private static final Map<String, int[]> BITS = new ConcurrentHashMap<>();

    private static int[] bits(PartMesh mesh) {
        return BITS.computeIfAbsent(mesh.part + "/" + mesh.model, key -> {
            int[] first = new int[mesh.faces];
            Map<Long, Integer> there = new HashMap<>();
            for (int face = 0; face < mesh.faces; face++) {
                first[face] = face;
            }
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    long at = 0L;
                    for (int k = 0; k < 3; k++) {
                        at = at << 20 | Math.round(mesh.corners[face * 12 + i * 3 + k] * 32.0F) + 0x80000L & 0xFFFFFL;
                    }
                    Integer other = there.putIfAbsent(at, face);
                    if (other != null) {
                        first[top(first, face)] = top(first, other);
                    }
                }
            }
            for (int face = 0; face < mesh.faces; face++) {
                first[face] = top(first, face);
            }
            return first;
        });
    }

    private static int top(int[] first, int face) {
        while (first[face] != face) {
            first[face] = first[first[face]];
            face = first[face];
        }
        return face;
    }

    private PartMesh fit(PartMesh mesh, Fit fit) {
        int[] bits = bits(mesh);
        // How big each bit is.
        Map<Integer, float[]> sizes = new HashMap<>();
        for (int face = 0; face < mesh.faces; face++) {
            float[] size = sizes.computeIfAbsent(bits[face], key -> new float[] {999.0F, 999.0F, 999.0F, -999.0F, -999.0F, -999.0F});
            for (int i = 0; i < 12; i++) {
                float at = mesh.corners[face * 12 + i];
                size[i % 3] = Math.min(size[i % 3], at);
                size[3 + i % 3] = Math.max(size[3 + i % 3], at);
            }
        }
        Map<Integer, Integer> counts = new HashMap<>();
        for (int bit : bits) {
            counts.merge(bit, 1, Integer::sum);
        }
        Map<Integer, float[]> abouts = new HashMap<>();
        sizes.forEach((bit, size) -> {
            // (Cloth has a back of its own, which has to stay behind it: a bit of either is bent like the rest.)
            boolean short_ = size[5] - size[2] < SHORT && (fit.kind != Kind.TOP || size[3] - size[0] < NARROW && counts.get(bit) > 2);
            abouts.put(bit, new float[] {short_ && size[3] - size[0] < NARROW ? (size[0] + size[3]) / 2.0F : Float.NaN, size[4] - size[1] < THIN && (short_ || fit.kind != Kind.TOP) ? (size[1] + size[4]) / 2.0F : Float.NaN,
                    short_ ? (size[2] + size[5]) / 2.0F : Float.NaN});
        });
        float[] cuts = fit.follows() ? design.cuts() : new float[0];
        for (int i = 0; i < cuts.length; i++) {
            cuts[i] = fit.was(cuts[i]);
        }
        PartMesh.Maker out = new PartMesh.Maker(mesh);
        for (int face = 0; face < mesh.faces; face++) {
            float[] about = abouts.get(bits[face]);
            List<Bodywork.Corner> whole = new ArrayList<>(4);
            for (int i = 0; i < 4; i++) {
                whole.add(new Bodywork.Corner(mesh.corners[face * 12 + i * 3], mesh.corners[face * 12 + i * 3 + 1], mesh.corners[face * 12 + i * 3 + 2], mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]));
            }
            if (!Float.isNaN(about[2])) {
                add(out, mesh, face, whole, about, fit);
                continue;
            }
            List<Bodywork.Corner> rest = whole;
            for (int i = 0; i < cuts.length && !rest.isEmpty(); i++) {
                List<Bodywork.Corner> part = Bodywork.side(rest, 2, cuts[i], true);
                if (!part.isEmpty()) {
                    if (part.size() == rest.size() && part.equals(rest)) {
                        break;
                    }
                    add(out, mesh, face, part, about, fit);
                    rest = Bodywork.side(rest, 2, cuts[i], false);
                }
            }
            if (rest.size() > 2) {
                add(out, mesh, face, rest, about, fit);
            }
        }
        return out.make(mesh.plate);
    }

    private static void add(PartMesh.Maker out, PartMesh mesh, int face, List<Bodywork.Corner> part, float[] about, Fit fit) {
        float[][] at = new float[part.size()][];
        for (int i = 0; i < at.length; i++) {
            Bodywork.Corner corner = part.get(i);
            at[i] = fit.to(new float[] {corner.x(), corner.y(), corner.z()}, about);
        }
        if (at.length == 4 && isTwisted(at)) {
            // (Which way that's folded depends on where it starts, and a back that's folded the other way would show through: so it's drawn round its middle.)
            float[] middle = new float[3];
            float u = 0.0F;
            float v = 0.0F;
            for (int i = 0; i < 4; i++) {
                for (int k = 0; k < 3; k++) {
                    middle[k] += at[i][k] / 4.0F;
                }
                u += part.get(i).u() / 4.0F;
                v += part.get(i).v() / 4.0F;
            }
            for (int i = 0; i < 4; i++) {
                int next = (i + 1) % 4;
                out.corner(middle, u, v);
                out.corner(at[i], part.get(i).u(), part.get(i).v());
                out.corner(at[next], part.get(next).u(), part.get(next).v());
                out.corner(at[next], part.get(next).u(), part.get(next).v());
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return;
        }
        for (int i = 1; i + 1 < at.length; i += 2) {
            int last = Math.min(i + 2, at.length - 1);
            for (int corner : new int[] {0, i, i + 1, last}) {
                out.corner(at[corner], part.get(corner).u(), part.get(corner).v());
            }
            out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
        }
    }

    /** Whether four corners that were flat no longer are, by enough to see. */
    private static boolean isTwisted(float[][] at) {
        float[] a = new float[3];
        float[] b = new float[3];
        float[] c = new float[3];
        for (int k = 0; k < 3; k++) {
            a[k] = at[1][k] - at[0][k];
            b[k] = at[3][k] - at[0][k];
            c[k] = at[2][k] - at[0][k];
        }
        float x = a[1] * b[2] - a[2] * b[1];
        float y = a[2] * b[0] - a[0] * b[2];
        float z = a[0] * b[1] - a[1] * b[0];
        float area = (float) Math.sqrt(x * x + y * y + z * z);
        return area > 0.5F && Math.abs(x * c[0] + y * c[1] + z * c[2]) / area > 0.06F;
    }
}
