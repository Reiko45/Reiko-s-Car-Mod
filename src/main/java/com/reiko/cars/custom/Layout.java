package com.reiko.cars.custom;

import com.reiko.cars.gears.Cases;
import com.reiko.cars.bikeparts.Fit;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.springs.Clicks;
import com.reiko.cars.springs.Tired;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatShapes;
import com.reiko.cars.wild.Tracks;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Where every part of a build is on its frame, for drawing it and for finding what someone's looking at. In model pixels: x to
 * the car's right, y up from the ground, z to its back.
 *
 * <p>The wheels stand on the ground, so bigger ones lift their axle, and a lifted suspension lifts the body over it: with
 * different ones front and back, the body tips.
 *
 * <p>On a motorcycle, everything's in the middle, and the fork leans back: a longer one puts the front wheel further out, and the
 * steering head up. What's on the fork turns with the bars, about the line the frame's neck is on.
 *
 * <p>An off-road toy is built of parts like a motorcycle's, and stands like a car: its arms are drawn where they go on it as it comes, and
 * are stretched from its frame to its wheels when it stands higher.
 *
 * <p>Or, with no frame, where everything is in an engine on its stand: about the middle of its crank, its sump at 0.
 */
public final class Layout {
    /** What a piece moves with. The rest are only on motorcycles. */
    public enum Rides {
        BODY, FRONT_AXLE, REAR_AXLE,
        /** The top of the fork: it goes up as that does, and turns. */
        FORK,
        /** The swingarm and its springs, and the chain: one end's on the frame, and the other goes with the back wheel. */
        SWINGARM, CHAIN,
        /** A tank track, which stands on the ground, whatever the body does over it. */
        GROUND,
        /** What stands on the ground, and holds up the frame. */
        STAND
    }

    /** One copy of a part's shape, in its place. {@code slot} is null for the frame itself. */
    public static final class Piece {
        @Nullable
        public final PartSlot slot;
        public final PartMesh mesh;
        private final float x;
        private final float y;
        private final float z;
        private final float flipX;
        private final float flipZ;
        /** How far it leans back: the sine and cosine of that. */
        private final float tiltSin;
        private final float tiltCos;
        public final Rides rides;
        /** The slot the part itself is in: {@link #slot}, or for something in an engine that's in a car, its place in the engine. */
        @Nullable
        public final PartSlot own;
        /** The part as it's fitted; null for a frame, or for one that isn't on yet. */
        @Nullable
        public final Fitted fitted;
        /** The wheel it's part of (0 front left, 1 front right, 2 rear left, 3 rear right, 4 and 5 on a third axle, 6 and 7 on a fourth), or -1. */
        public final int wheel;
        /** Whether it rolls with that wheel (a brake only steers with it). */
        public final boolean rolls;
        /** The side (0 left, 1 right) of the tank track it's part of, or -1; and how big round it is there, in pixels, if it's a wheel in one. */
        public final int track;
        public final float turns;
        /** The place on the frame it's in. */
        private final Place place;
        /** On a car that's been made longer: a bit of a door that stays where it is when that opens. */
        boolean still;

        private Piece(@Nullable PartSlot slot, @Nullable PartSlot own, @Nullable Fitted fitted, PartMesh mesh, float x, float y, float z,
                Place place, Rides rides, int wheel, boolean rolls) {
            this(slot, own, fitted, mesh, x, y, z, place, rides, wheel, rolls, -1, 0.0F);
        }

        private Piece(@Nullable PartSlot slot, @Nullable PartSlot own, @Nullable Fitted fitted, PartMesh mesh, float x, float y, float z,
                Place place, Rides rides, int wheel, boolean rolls, int track, float turns) {
            this.track = track;
            this.turns = turns;
            this.place = place;
            this.slot = slot;
            this.own = own;
            this.fitted = fitted;
            this.mesh = mesh;
            this.x = x;
            this.y = y;
            this.z = z;
            this.flipX = place.mirrored() != place.turned() ? -1.0F : 1.0F;
            this.flipZ = place.turned() ? -1.0F : 1.0F;
            this.tiltSin = place.tilt() == 0.0F ? 0.0F : (float) Math.sin(Math.toRadians(place.tilt()));
            this.tiltCos = place.tilt() == 0.0F ? 1.0F : (float) Math.cos(Math.toRadians(place.tilt()));
            this.rides = rides;
            this.wheel = wheel;
            this.rolls = rolls;
        }

        /** Whether it's mirrored, which turns its faces inside out. */
        public boolean isMirrored() {
            return flipX * flipZ < 0.0F;
        }

        public float normalX(int face) {
            return mesh.normals[face * 3] * flipX;
        }

        public float normalY(int face) {
            return mesh.normals[face * 3 + 1] * tiltCos - mesh.normals[face * 3 + 2] * flipZ * tiltSin;
        }

        public float normalZ(int face) {
            return mesh.normals[face * 3 + 1] * tiltSin + mesh.normals[face * 3 + 2] * flipZ * tiltCos;
        }

        /** The same, moved. */
        public Piece moved(float x, float y, float z) {
            return new Piece(this, mesh, this.x + x, this.y + y, this.z + z, false);
        }

        /** The same part made into {@code mesh}, which is already where it goes, the right way round. */
        Piece with(PartMesh mesh) {
            Piece out = new Piece(this, mesh, 0.0F, 0.0F, 0.0F, true);
            out.still = still;
            return out;
        }

        /** The same part, where it was, made into {@code mesh}, which is a bit of what it was. */
        Piece shaped(PartMesh mesh) {
            Piece out = new Piece(this, mesh, x, y, z, false);
            out.still = still;
            return out;
        }

        /** The same, that doesn't move with the door it was part of. */
        Piece still() {
            still = true;
            return this;
        }

        private Piece(Piece like, PartMesh mesh, float x, float y, float z, boolean straight) {
            this.slot = like.slot;
            this.own = like.own;
            this.fitted = like.fitted;
            this.mesh = mesh;
            this.x = x;
            this.y = y;
            this.z = z;
            this.flipX = straight ? 1.0F : like.flipX;
            this.flipZ = straight ? 1.0F : like.flipZ;
            this.tiltSin = straight ? 0.0F : like.tiltSin;
            this.tiltCos = straight ? 1.0F : like.tiltCos;
            this.rides = like.rides;
            this.wheel = like.wheel;
            this.rolls = like.rolls;
            this.track = like.track;
            this.turns = like.turns;
            this.place = like.place;
        }

        /** Where a point of its part, as that's made, is on this one, which may have been bent to fit a body of somebody's own: x, y, z. */
        public float[] fitted(float x, float y, float z) {
            return place.fitting(x, y, z);
        }

        /** Its own zero, along x, y or z. */
        public float at(int axis) {
            return axis == 0 ? x : axis == 1 ? y : z;
        }

        /** Where it is and which way round, in short. */
        String where() {
            return x + "," + y + "," + z + (flipX < 0.0F ? "m" : "") + (flipZ < 0.0F ? "t" : "");
        }

        /** Where a point of its own is on the car, before the suspension lifts that: x, y, z. */
        public float[] raw(float x, float y, float z) {
            z *= flipZ;
            return new float[] {this.x + x * flipX, this.y + y * tiltCos - z * tiltSin, this.z + y * tiltSin + z * tiltCos};
        }

        /** Whether it turns with a motorcycle's handlebars. (Its front wheel's {@link #wheel} 0, as a car's front left one is.) */
        public boolean isTurning() {
            return rides == Rides.FORK || rides == Rides.FRONT_AXLE && tiltSin != 0.0F;
        }
    }

    /** The frame it's all on; null for a trailer, or an engine by itself. */
    @Nullable
    public final FrameKind frame;
    /** The trailer's frame it's all on, or null. */
    @Nullable
    public final TrailerFrame trailer;
    /** The engine by itself, or null. */
    @Nullable
    public final Fitted engine;
    public final Build build;
    public final List<Piece> pieces;
    /** Whether what's only there under a closed roof is there. */
    public final boolean covered;
    private final boolean livedIn;
    /** How far to each side a room has a floor to walk about on, between the wheels. */
    private static final float UNDERFOOT = 9.2F;
    /** How far each axle's above where the models have it, and each end of the body. */
    private final float frontAxle;
    private final float rearAxle;
    private final float frontBody;
    private final float rearBody;
    /** How much further out than usual the wheels stand, under wide fenders. */
    private final float wide;
    /** How much further out in front than usual a motorcycle's front wheel is, on a longer fork. */
    private final float reach;
    /** How much further apart than it was made the car is from its front axle, and from its back one: that's how much longer the springs between them are, or shorter. */
    private float frontSprung;
    private float rearSprung;
    /** A motorcycle that's still in bits, and would fall over without something under it. */
    private final boolean inBits;
    private float lies = -1.0F;
    /** What opens on it: see {@link #leaf}. */
    private final Leaves leaves;
    /** On a car that's been cut about: its parts as they'd be on the frame each half came off, before they're bent to fit; or null. */
    @Nullable
    private final Layout[] halves;
    /** How far back each axle past its second is, as the frame's drawn; NaN for none. See {@link AxleRoom}. */
    private final float[] extraAxles;

    private Layout(FrameKind plain, Build whole) {
        // (Half of one that's been cut about has none of its own: they go on the car, once that's together.)
        this(plain, whole, false);
    }

    private Layout(FrameKind plain, Build build, boolean isPart) {
        FrameKind frame = plain.shaped(build.work());
        this.frame = frame;
        this.extraAxles = isPart ? NONE : AxleRoom.places(frame, build);
        this.halves = frame.bodywork == null ? null : new Layout[] {new Layout(frame.bodywork.front, build.withWork(new Metalwork(frame.bodywork.front.form, 0L, 0L, build.work().joints())), true),
                new Layout(frame.bodywork.rear, build.withWork(new Metalwork(frame.bodywork.rear.form, 0L, 0L, frame.bodywork.rear == frame.bodywork.front ? build.work().joints() : "")), true)};
        this.trailer = null;
        this.engine = null;
        this.build = build;
        this.covered = build.isCovered();
        this.livedIn = Room.isLivedIn(build);
        float fork = lift(build, PartSlot.FRONT_SUSPENSION);
        if (frame.isMotorcycle()) {
            fork += build.has(PartSlot.FRONT_SUSPENSION) ? build.part(PartSlot.FRONT_SUSPENSION).stat("long") : 0.0F;
            this.frontAxle = this.rearAxle = 0.0F;
            this.frontBody = fork * (float) Math.cos(Math.toRadians(frame.rake));
            this.reach = fork * (float) Math.sin(Math.toRadians(frame.rake));
            this.inBits = frame.slots.stream().anyMatch(slot -> slot.core && !build.has(slot));
            this.rearBody = frame.lift + lift(build, PartSlot.REAR_SUSPENSION);
        } else {
            // A track has its axles where it needs them, and holds the body up clear of it.
            float front = frame.frontWheel;
            float rear = frame.rearWheel;
            float over = 0.0F;
            for (int side = 0; side < 2; side++) {
                Tracks.Loop loop = Tracks.loop(frame, build, side);
                if (loop != null) {
                    front = loop.isHalf() ? front : loop.hub;
                    rear = loop.hub;
                    over = Math.max(over, loop.lift);
                }
            }
            this.frontAxle = front - frame.radius;
            this.rearAxle = rear - frame.rearRadius;
            float ahead = Math.max(frame.frontWheel - frame.radius + frame.lift, over) + fork - asBuilt(frame, build, PartSlot.FRONT_SUSPENSION);
            float behind = Math.max(frame.rearWheel - frame.rearRadius + frame.rearLift, over) + lift(build, PartSlot.REAR_SUSPENSION) - asBuilt(frame, build, PartSlot.REAR_SUSPENSION);
            this.frontSprung = fork - asBuilt(frame, build, PartSlot.FRONT_SUSPENSION);
            this.rearSprung = lift(build, PartSlot.REAR_SUSPENSION) - asBuilt(frame, build, PartSlot.REAR_SUSPENSION);
            this.frontBody = frame.form.half() == Metalwork.Half.REAR ? behind : ahead; // (half a car stands level)
            this.rearBody = frame.form.half() == Metalwork.Half.FRONT ? ahead : behind;
            this.reach = 0.0F;
            this.inBits = false;
        }
        this.wide = build.has(PartSlot.FENDERS) ? build.part(PartSlot.FENDERS).stat("wide") : 0.0F;
        List<Piece> pieces = new ArrayList<>();
        if (halves != null) {
            pieces.addAll(frame.bodywork.join(null, null, halves[0].pieces(null), halves[1].pieces(null)));
        } else {
            for (Place place : frame.places("frame")) {
                if (frame.design() != null) { // (to somebody's own, and welded as well as they could)
                    pieces.add(new Piece(null, null, null, frame.own(build.work().joints()), 0.0F, 0.0F, 0.0F, place, Rides.BODY, -1, false));
                    continue;
                }
                pieces.add(piece(null, null, frame.toy != null ? "toy_frame" : frame.bike ? "bike_frame" : frame.farm ? "farm_frame" : frame.bare ? "bay" : "frame", place, Rides.BODY, 0, 0, 0));
            }
        }
        for (PartSlot slot : build.slots()) {
            List<Piece> on = pieces(slot, build.get(slot));
            pieces.addAll(slot == PartSlot.SEATS && halves == null && covered && !frame.bike && !frame.farm ? Bodywork.seated(frame, on) : on);
        }
        if (livedIn) { // (the seats in the back have gone)
            pieces.removeIf(piece -> piece.slot == PartSlot.SEATS && Room.isGone(frame, build, middle(piece)[2]));
        }
        this.pieces = List.copyOf(hasExtraAxles() ? WheelArches.cut(this, pieces) : pieces);
        this.leaves = new Leaves(this);
    }

    private static final float[] NONE = {Float.NaN, Float.NaN};

    /** How far back the {@code n}th axle past its second is (from 0), as the frame's drawn; NaN if it hasn't one, or there's no room for it any more. */
    public float extraAxle(int n) {
        return extraAxles[n];
    }

    public boolean hasExtraAxles() {
        return !Float.isNaN(extraAxles[0]) || !Float.isNaN(extraAxles[1]);
    }

    private Layout(Fitted engine) {
        this.halves = null;
        this.extraAxles = NONE;
        this.frame = null;
        this.trailer = null;
        this.engine = engine;
        this.build = engine.inside();
        this.covered = false;
        this.livedIn = false;
        this.frontAxle = this.rearAxle = this.frontBody = this.rearBody = this.wide = this.reach = 0.0F;
        this.inBits = false;
        List<Piece> pieces = new ArrayList<>();
        if (engine.part().isFuelCase()) {
            for (FuelShapes.Bit bit : FuelShapes.of(engine.withInside(Build.EMPTY), null, true)) {
                pieces.add(bit(null, engine, bit, NOWHERE));
            }
        } else if (engine.part().isNitrousCase()) {
            NitrousShapes.onStand(engine).forEach(bit -> pieces.add(bit(null, engine, bit, NOWHERE)));
        } else if (engine.part().isCoolingCase()) {
            for (FuelShapes.Bit bit : CoolingShapes.shell(engine, 0.0F)) {
                pieces.add(bit(null, engine, bit, NOWHERE));
            }
        } else {
            for (TurboShapes.Unit unit : engine.part().isTurboCore() ? onStand(engine) : List.of(new TurboShapes.Unit(0.0F, 0.0F, 0.0F, false))) {
                pieces.add(engine.part().isBlowerCase() ? new Piece(null, null, engine, BlowerShapes.shell(engine), 0.0F, 0.0F, 0.0F, NOWHERE, Rides.BODY, -1, false)
                    : engine.part().isBlock() && engine.part().design() != null ? cast(null, engine, NOWHERE)
                    : piece(null, engine, engine.part().id(), NOWHERE, Rides.BODY, 0, 0, unit.z()));
            }
        }
        for (PartSlot slot : build.slots()) {
            pieces.addAll(pieces(slot, build.get(slot)));
        }
        this.pieces = List.copyOf(pieces);
        this.leaves = new Leaves(this);
    }

    private Layout(TrailerFrame trailer, Build build) {
        this.halves = null;
        this.extraAxles = NONE;
        this.frame = null;
        this.trailer = trailer;
        this.engine = null;
        this.build = build;
        this.covered = true;
        this.livedIn = false;
        this.frontAxle = this.rearAxle = this.frontBody = this.rearBody = this.wide = this.reach = 0.0F;
        this.inBits = false;
        List<Piece> pieces = new ArrayList<>();
        PartMesh own = trailer.own(build.work().joints());
        if (own != null) {
            pieces.add(new Piece(null, null, null, own, 0.0F, 0.0F, 0.0F, NOWHERE, Rides.BODY, -1, false));
        }
        for (Place place : trailer.places("frame")) {
            pieces.add(piece(null, null, trailer.type.isImplement() ? "farm_imp_frame" : "trailer_frame", place, Rides.BODY, 0, 0, 0));
        }
        for (PartSlot slot : build.slots()) {
            pieces.addAll(pieces(slot, build.get(slot)));
        }
        this.pieces = List.copyOf(pieces);
        this.leaves = new Leaves(this);
    }

    private static final Place NOWHERE = new Place("one", 0.0F, 0.0F, 0.0F, false, false);

    /** An engine by itself, with everything that's in it. */
    public static Layout of(Fitted engine) {
        return new Layout(engine);
    }

    public static Layout of(FrameKind frame, Build build) {
        return new Layout(frame, build);
    }

    public static Layout of(TrailerFrame trailer, Build build) {
        return new Layout(trailer, build);
    }

    private static float lift(Build build, PartSlot slot) {
        Fitted fitted = build.get(slot);
        if (fitted == null) {
            return 0.0F;
        }
        Fitted springs = build.get(slot == PartSlot.FRONT_SUSPENSION ? PartSlot.FRONT_SPRINGS : PartSlot.REAR_SPRINGS);
        Fitted shocks = slot == PartSlot.REAR_SUSPENSION ? build.get(PartSlot.REAR_SHOCKS) : null;
        return fitted.part().stat("lift") + (springs == null ? 0.0F : springs.part().stat("lift") - Tired.lowers(springs)) + Clicks.raises(fitted)
                + (shocks == null || !shocks.part().isBike() ? 0.0F : shocks.part().stat("lift") + Clicks.raises(shocks)); // (on a motorcycle they're a spring as well)
    }

    /** Whether it's only its front wheels that are driven. */
    private boolean isFrontDriven() {
        CustomPart drive = build.part(PartSlot.DRIVETRAIN);
        return drive != null && drive.isFrontDrive();
    }

    /** The pieces of what's in {@code slot}, or of the frame, for null. */
    private List<Piece> pieces(@Nullable PartSlot slot) {
        return pieces.stream().filter(piece -> piece.slot == slot).toList();
    }

    /** What of a suspension's lift is there already, in a ready-made car's own shape: what it came with has it as high as it's drawn. */
    private static float asBuilt(FrameKind frame, Build build, PartSlot slot) {
        return build.has(slot) ? lift(frame.stock, slot) : 0.0F;
    }

    /** Where its hood's hinged (how far out its edges are, how high and how far back that is, and how far forward it goes); null if it hasn't one that opens. */
    @Nullable
    public float[] hoodHinge() {
        return leaves.hoodHinge;
    }

    /** What the engine and all that's on it leans with; null if it doesn't. */
    @Nullable
    public Leaf engineLeaf() {
        return leaves.engine();
    }

    /** Where {@code part} goes (or would go) in {@code slot}: nothing if this frame has no such place. */
    public List<Piece> pieces(PartSlot slot, CustomPart part) {
        return pieces(slot, new Fitted(part, Grade.STOCK, 0, part.factoryColor()));
    }

    public List<Piece> pieces(PartSlot slot, Fitted fitted) {
        List<Piece> out = placed(slot, fitted);
        com.reiko.cars.dashboard.DashDesign dash = halves != null || frame == null || out.isEmpty() ? null : com.reiko.cars.dashboard.DashDesign.on(build);
        return dash == null ? out : com.reiko.cars.dashboard.DashNeighbors.make(out, slot, frame, dash);
    }

    private List<Piece> placed(PartSlot slot, Fitted fitted) {
        CustomPart part = fitted.part();
        List<Piece> out = new ArrayList<>();
        if (slot.isInside()) {
            if (engine != null && engine.part().isTurboCore()) {
                for (TurboShapes.Unit unit : onStand(engine)) {
                    out.add(new Piece(slot, slot, fitted, TurboShapes.inside(engine, slot, fitted), 0.0F, 0.0F, unit.z(), NOWHERE, Rides.BODY, -1, false));
                }
                return out;
            }
            if (engine != null && engine.part().isBlowerCase()) {
                out.add(new Piece(slot, slot, fitted, BlowerShapes.inside(engine, slot, fitted, 0.0F), 0.0F, 0.0F, 0.0F, NOWHERE, Rides.BODY, -1, false));
                return out;
            }
            if (engine != null && engine.part().isFuelCase()) {
                for (FuelShapes.Bit bit : FuelShapes.inside(engine, null, slot, fitted)) {
                    out.add(bit(slot, fitted, bit, NOWHERE));
                }
                return out;
            }
            if (engine != null && engine.part().isNitrousCase()) {
                NitrousShapes.inside(engine, slot, fitted).forEach(bit -> out.add(bit(slot, fitted, bit, NOWHERE)));
                return out;
            }
            if (engine != null && engine.part().isCoolingCase()) {
                for (FuelShapes.Bit bit : CoolingShapes.inside(engine, slot, fitted, 0.0F)) {
                    out.add(bit(slot, fitted, bit, NOWHERE));
                }
                return out;
            }
            out.add(inside(slot, slot, engine, fitted, NOWHERE));
            return out;
        }
        if (trailer != null) {
            onTrailer(out, slot, fitted);
            return out;
        }
        if (frame == null || !frame.takes(slot, part) || frame.drawn && frame.isFactory(build, slot)) {
            return out;
        }
        if (slot == PartSlot.ROOF_EXTRA && Tents.isTent(part)) {
            Tents.pieces(out, frame, build, fitted);
            return out;
        }
        if (slot.isExtra()) {
            onExtraAxle(out, slot, part, fitted);
            return out;
        }
        if (halves != null && part.kind() != PartKind.ROLLERS && part.kind() != PartKind.TRACK && part.kind() != PartKind.FUEL_LINES && part.kind() != PartKind.NITROUS_LINES && part.group() != PartKind.Group.COOLING) {
            return joined(slot, fitted);
        }
        if (frame.toy != null) {
            onToy(out, slot, part, fitted);
            return out;
        }
        if (frame.bike) {
            onBike(out, slot, part, fitted);
            return out;
        }
        if (frame.farm && onFarm(out, slot, part, fitted)) {
            return out;
        }
        switch (part.kind()) {
            case ENGINE -> {
                for (Place place : frame.places(slot.id())) {
                    out.add(part.design() == null ? piece(slot, fitted, part.shape(), place, Rides.BODY, 0, 0, 0)
                            : cast(slot, fitted, place));
                    for (PartSlot in : fitted.inside().slots()) {
                        if (shows(fitted, in)) {
                            out.add(inside(slot, in, fitted, fitted.inside().get(in), place));
                        }
                    }
                }
            }
            case INTAKE, BOOST, IGNITION, ALTERNATOR, TRANSMISSION -> {
                CustomPart engine = build.part(PartSlot.ENGINE);
                if (engine != null) {
                    Place at = frame.places("engine").getFirst();
                    float[] offset = onEngine(FrameKind.engine(engine), part, com.reiko.cars.blower.Blowers.raises(build.part(PartSlot.BOOST)));
                    float turn = at.turned() ? -1.0F : 1.0F;
                    if (part.isBlowerCase()) {
                        blower(out, slot, fitted, FrameKind.engine(engine), at);
                        break;
                    }
                    if (part.isTurboCore()) {
                        turbo(out, slot, fitted, engine, new Place(at.model(), at.x() + offset[0] * turn, at.y() + offset[1], at.z() + offset[2] * turn, false, at.turned()));
                        break;
                    }
                    if (part.isFuelCase()) {
                        fuel(out, slot, fitted, engine, new Place(at.model(), at.x() + offset[0] * turn, at.y() + offset[1], at.z() + offset[2] * turn, false, at.turned()));
                        break;
                    }
                    out.add(piece(slot, fitted, part.id(), at, Rides.BODY, offset[0] * turn, offset[1], offset[2] * turn));
                    if (part.isCase()) {
                        Place behind = new Place(at.model(), at.x() + offset[0] * turn, at.y() + offset[1], at.z() + offset[2] * turn, at.mirrored(), at.turned());
                        out.addAll(outside(slot, fitted, behind, Rides.BODY));
                    }
                }
            }
            // Out in front of the engine, and round what's there.
            case CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT -> {
                CustomPart engine = build.part(PartSlot.ENGINE);
                if (engine != null) {
                    Place at = frame.places("engine").getFirst();
                    FrameKind.EngineSize size = FrameKind.engine(engine);
                    if (slot == PartSlot.BLOWER_BELT) {
                        PartMesh belt = BlowerShapes.belt(build, fitted, size);
                        if (belt != null) {
                            out.add(new Piece(slot, slot, fitted, belt, at.x(), at.y(), at.z(), at, Rides.BODY, -1, false));
                        }
                    } else {
                        float turn = at.turned() ? -1.0F : 1.0F;
                        float[] middle = BlowerShapes.pulley(build, size, slot == PartSlot.CRANK_PULLEY);
                        out.add(new Piece(slot, slot, fitted, BlowerShapes.pulley(build, fitted), at.x() + middle[0] * turn, at.y() + middle[1], at.z() + middle[2] * turn, at, Rides.BODY, -1, false));
                    }
                }
            }
            // From the engine to the exhaust, or to whatever turbos there are.
            case HEADERS -> {
                CustomPart engine = build.part(PartSlot.ENGINE);
                if (engine != null && HeaderPipes.layout(engine) != null) {
                    Place at = frame.places("engine").getFirst();
                    out.add(new Piece(slot, slot, fitted, HeaderPipes.mesh(frame, build, at, part), at.x(), at.y(), at.z(), at, Rides.BODY, -1, false));
                }
            }
            // From the blower to the engine, by way of the front of the car.
            case CHARGE_PIPES, BLOW_OFF -> {
                Fitted blower = build.get(PartSlot.BOOST);
                Fitted pipes = slot == PartSlot.CHARGE_PIPES ? fitted : build.get(PartSlot.CHARGE_PIPES);
                if (blower != null && pipes != null && build.has(PartSlot.ENGINE)) {
                    Place at = frame.places("engine").getFirst();
                    float turn = at.turned() ? -1.0F : 1.0F;
                    TurboShapes.Piped piped = TurboShapes.pipes(frame, build, blower, pipes);
                    if (slot == PartSlot.CHARGE_PIPES) {
                        out.add(new Piece(slot, slot, fitted, piped.mesh(), at.x(), at.y(), at.z(), at, Rides.BODY, -1, false));
                    } else {
                        out.add(piece(slot, fitted, part.id(), at, Rides.BODY, piped.valve()[0] * turn, piped.valve()[1], piped.valve()[2] * turn));
                    }
                }
            }
            case INTERCOOLER -> {
                CustomPart engine = build.part(PartSlot.ENGINE);
                if (engine != null) {
                    Place at = frame.places("engine").getFirst();
                    float turn = at.turned() ? -1.0F : 1.0F;
                    for (String model : TurboShapes.isWater(part) ? List.of("one", "front") : List.of("one")) {
                        float[] zero = TurboShapes.cooled(frame, at, FrameKind.engine(engine), part, model.equals("front"));
                        out.add(new Piece(slot, slot, fitted, TurboShapes.cooler(fitted, model), at.x() + zero[0] * turn, at.y() + zero[1], at.z() + zero[2] * turn, at, Rides.BODY, -1, false));
                    }
                }
            }
            case DRIVETRAIN -> {
                all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                for (PartSlot in : List.of(PartSlot.PROP_SHAFT, PartSlot.TRANSFER_CASE)) {
                    Fitted fits = fitted.inside().get(in);
                    if (fits != null && !part.isFrontDrive()) { // (the front ones' shafts are too short to tell apart)
                        for (Place place : frame.places(slot.id())) {
                            out.add(new Piece(slot, in, fits, place.mesh(fits.part().id()), place.x(), place.y(), place.z(), place, Rides.BODY, -1, false));
                        }
                    }
                }
            }
            // One that's been built up by hand, with what's in it.
            case PUMP -> {
                if (part.isFuelCase()) {
                    for (Place place : frame.places(slot.id())) {
                        fuel(out, slot, fitted, null, place);
                    }
                } else {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                }
            }
            // One that's been built up by hand; and without its hoses, if there are others on it.
            case RADIATOR -> {
                for (Place place : frame.places(slot.id())) {
                    if (part.isRadiatorCore()) {
                        cooling(out, slot, fitted, new Place(place.model(), place.x(), place.y() - CoolingSystem.sinks(frame, fitted), place.z(), place.mirrored(), place.turned()), CoolingShapes.ahead(frame, build));
                    } else if (build.has(PartSlot.COOLANT_HOSES) && slot == PartSlot.RADIATOR) {
                        out.add(new Piece(slot, slot, fitted, CoolingShapes.bald(part, place.mesh(part.id())), place.x(), place.y(), place.z(), place, Rides.BODY, -1, false));
                    }
                }
                if (out.isEmpty()) {
                    all(out, slot, fitted, part.shape(), slot.id(), Rides.BODY);
                }
            }
            case WATER_PUMP -> {
                CustomPart engine = build.part(PartSlot.ENGINE);
                if (engine != null) {
                    Place at = frame.places("engine").getFirst();
                    float turn = at.turned() ? -1.0F : 1.0F;
                    float[] zero = CoolingShapes.pump(FrameKind.engine(engine));
                    cooling(out, slot, fitted, new Place(at.model(), at.x() + zero[0] * turn, at.y() + zero[1], at.z() + zero[2] * turn, false, at.turned()), 0.0F);
                    PartMesh belt = CoolingShapes.belt(fitted, FrameKind.engine(engine));
                    if (belt != null) {
                        out.add(new Piece(slot, slot, fitted, belt, at.x(), at.y(), at.z(), at, Rides.BODY, -1, false));
                    }
                }
            }
            case COOLANT_HOSES -> {
                if (build.has(PartSlot.ENGINE) && build.has(PartSlot.RADIATOR) && !frame.places("engine").isEmpty() && !frame.places("radiator").isEmpty()) {
                    out.add(new Piece(slot, slot, fitted, CoolingShapes.hoses(frame, build, fitted), 0.0F, 0.0F, 0.0F, NOWHERE, Rides.BODY, -1, false));
                }
            }
            case OIL_COOLER -> {
                if (build.has(PartSlot.ENGINE) && !frame.places("engine").isEmpty()) {
                    List<FuelShapes.Bit> bits = new ArrayList<>();
                    List<PartMesh> lines = new ArrayList<>();
                    CoolingShapes.oil(bits, lines, frame, build, fitted);
                    for (FuelShapes.Bit bit : bits) {
                        out.add(bit(slot, fitted, bit, frame.places("engine").getFirst()));
                    }
                    for (PartMesh line : lines) {
                        out.add(new Piece(slot, slot, fitted, line, 0.0F, 0.0F, 0.0F, NOWHERE, Rides.BODY, -1, false));
                    }
                }
            }
            // From the tank to the pump, and on to the engine.
            case FUEL_LINES -> {
                if (build.has(PartSlot.ENGINE) && !frame.places("engine").isEmpty()) {
                    out.add(new Piece(slot, slot, fitted, FuelShapes.lines(frame, build, fitted), 0.0F, 0.0F, 0.0F, NOWHERE, Rides.BODY, -1, false));
                }
            }
            // Bottles somebody's rolled: as many of them as there are, side by side.
            case NITROUS -> {
                Place at = part.isOwnBottle() ? NitrousShapes.bottlesAt(frame, fitted) : null;
                if (at == null) {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                } else {
                    built(out, slot, fitted, NitrousShapes.all(fitted), at);
                }
            }
            // At the side of the intake, wherever that is.
            case NITROUS_STAGE -> {
                CustomPart engine = build.part(PartSlot.ENGINE);
                if (engine != null) {
                    Place at = frame.places("engine").getFirst();
                    float up = FrameKind.engine(engine).top() + com.reiko.cars.blower.Blowers.raises(build.part(PartSlot.BOOST)); // (as high as the intake)
                    built(out, slot, fitted, NitrousShapes.all(fitted, build.get(PartSlot.INTAKE), engine, PartSlot.STAGES.indexOf(slot)), new Place(at.model(), at.x(), at.y() + up, at.z(), false, at.turned()));
                }
            }
            // From the bottles to every stage, and to where it's let out.
            case NITROUS_LINES -> {
                if (build.has(PartSlot.ENGINE) && !frame.places("engine").isEmpty()) {
                    out.add(new Piece(slot, slot, fitted, NitrousShapes.lines(frame, build, fitted), 0.0F, 0.0F, 0.0F, NOWHERE, Rides.BODY, -1, false));
                }
            }
            // (One in its side is on whatever the front wing's skin is now, as a charge port is.)
            case PURGE -> {
                boolean fender = part.stat("purge") == 2.0F;
                for (Place place : frame.places(NitrousShapes.purge(part))) {
                    float over = fender ? Math.max(0.0F, skin(place.y(), place.z()) - Math.abs(place.x())) * Math.signum(place.x()) : 0.0F;
                    out.add(piece(slot, fitted, part.id(), place, Rides.BODY, over, 0, 0));
                }
            }
            case TANK -> {
                if (part.isOwnTank()) {
                    for (FuelShapes.Hung hung : FuelShapes.tanks(frame, fitted)) {
                        tank(out, slot, fitted, hung);
                    }
                    break;
                }
                all(out, slot, fitted, part.id(), part.isPack() ? "battery_pack" : part.isSaddle() ? "saddle_tank" : slot.id(), Rides.BODY);
            }
            // In the case, and on it, wherever there's room in that sort.
            case PACK_MODULE -> {
                List<Place> room = frame.places("modules_" + packCase());
                int at = PartSlot.MODULES.indexOf(slot);
                if (at < room.size()) {
                    out.add(piece(slot, fitted, part.shape(), room.get(at), Rides.BODY, 0, 0, 0));
                }
            }
            // On whatever the front wing's skin is now.
            case CHARGE_PORT -> {
                for (Place place : frame.places(slot.id())) {
                    out.add(piece(slot, fitted, part.id(), place, Rides.BODY, -Math.max(0.0F, skin(place.y(), place.z()) + place.x()), 0, 0));
                }
            }
            case PACK_MANAGER, PACK_COOLER -> all(out, slot, fitted, part.id(), slot.id() + "_" + packCase(), Rides.BODY);
            // Between the engine and its gearbox; or at whichever end of the car the engine doesn't drive.
            case ASSIST_MOTOR -> {
                CustomPart engine = build.part(PartSlot.ENGINE);
                if (part.stat("across") > 0.0F) {
                    boolean front = !isFrontDriven();
                    for (Place place : frame.places(part.id() + (front ? "_front" : "_rear"))) {
                        out.add(piece(slot, fitted, part.id(), place, front ? Rides.FRONT_AXLE : Rides.REAR_AXLE, Math.signum(place.x()) * wide, 0, 0));
                    }
                } else if (engine != null) {
                    Place at = frame.places("engine").getFirst();
                    out.add(piece(slot, fitted, part.id(), at, Rides.BODY, 0, 0, FrameKind.engine(engine).half() * (at.turned() ? -1.0F : 1.0F)));
                }
            }
            case DIFFERENTIAL -> {
                boolean front = isFrontDriven();
                all(out, slot, fitted, part.id(), front ? "front_differential" : slot.id(), front ? Rides.FRONT_AXLE : Rides.REAR_AXLE);
                if (part.isCase()) {
                    for (Place place : frame.places(front ? "front_differential" : slot.id())) {
                        out.addAll(outside(slot, fitted, place, front ? Rides.FRONT_AXLE : Rides.REAR_AXLE));
                    }
                }
            }
            case SUSPENSION -> all(out, slot, fitted, part.id(), slot.id(), slot == PartSlot.FRONT_SUSPENSION ? Rides.FRONT_AXLE : Rides.REAR_AXLE);
            case SPRINGS, SHOCKS -> all(out, slot, fitted, part.shape(), slot.suspension().id(), slot.suspension() == PartSlot.FRONT_SUSPENSION ? Rides.FRONT_AXLE : Rides.REAR_AXLE);
            case STEERING -> {
                all(out, slot, fitted, part.id(), slot.id(), Rides.FRONT_AXLE);
                if (part.stat("rears") > 0.0F) { // (and the other half of it's at the back)
                    all(out, slot, fitted, part.id() + "_rear", PartSlot.REAR_SUSPENSION.id(), Rides.REAR_AXLE);
                }
            }
            case SWAY_BAR -> {
                List<Place> ends = frame.places(slot.id());
                if (part.stat("ends") != 2.0F) {
                    out.add(piece(slot, fitted, part.id(), ends.get(0), Rides.FRONT_AXLE, 0, 0, 0));
                }
                if (part.stat("ends") != 1.0F) {
                    out.add(piece(slot, fitted, part.id(), ends.get(1), Rides.REAR_AXLE, 0, 0, 0));
                }
            }
            case BRAKE, RIM, TIRE -> {
                // (Behind a deep rim, the brake sits further in.)
                CustomPart rim = slot.kind == PartKind.BRAKE && slot.corner() < 4 ? build.part(PartSlot.RIMS.get(slot.corner())) : null;
                List<Place> wheels = rim != null && rim.design() instanceof com.reiko.cars.wheels.RimDesign ? frame.places(PartSlot.RIMS.get(slot.corner()).id()) : List.of();
                float in = wheels.size() != 1 ? 0.0F : com.reiko.cars.wheels.WheelShapes.inset((com.reiko.cars.wheels.RimDesign) rim.design(), wheels.getFirst().model());
                for (Place place : frame.places(slot.id())) {
                    if (part.design() instanceof com.reiko.cars.brakes.BrakeDesign) { // (made for the size of wheel it's in: what comes ready made is all one size)
                        List<Place> around = frame.places(PartSlot.RIMS.get(slot.corner()).id());
                        place = new Place(around.isEmpty() ? com.reiko.cars.brakes.BrakeShapes.MODEL : around.getFirst().model(), place.x(), place.y(), place.z(), place.mirrored(), place.turned(), place.tilt(), place.bend());
                    }
                    out.add(piece(slot, fitted, part.shape(), place, slot.corner() < 2 ? Rides.FRONT_AXLE : Rides.REAR_AXLE, side(slot.corner()) * (wide - in), 0, 0));
                }
            }
            case EXHAUST -> {
                if (HeaderPipes.of(build) != null && build.has(PartSlot.ENGINE)) { // (without those it came with)
                    float from = frame.places("engine").getFirst().z();
                    for (Place place : frame.places(slot.id())) {
                        out.add(new Piece(slot, slot, fitted, HeaderPipes.behind(PartMesh.of(part.id(), place.model()), from - place.z()), place.x(), place.y(), place.z(), place, Rides.BODY, -1, false));
                    }
                } else {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                }
                if (part.stat("can") > 0.0F && !build.has(PartSlot.MUFFLER)) { // the muffler it comes with
                    all(out, slot, fitted, part.id() + "_can", slot.id(), Rides.BODY);
                }
            }
            case MUFFLER -> {
                if (build.has(PartSlot.EXHAUST)) {
                    for (Place place : frame.mufflers(build.part(PartSlot.EXHAUST))) {
                        out.add(piece(slot, fitted, part.shape(), place, Rides.BODY, 0, 0, 0));
                    }
                }
            }
            // One in each corner of the windshield, and one in each front door there is.
            case SPEAKERS -> {
                all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                for (PartSlot door : new PartSlot[] {PartSlot.DOOR_FL, PartSlot.DOOR_FR}) {
                    if (build.has(door)) {
                        all(out, slot, fitted, part.id(), door.id(), Rides.BODY);
                    }
                }
            }
            // Wherever there's room in this sort of trunk.
            case SUBWOOFER, AMPLIFIER -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                // (One of somebody's own goes wherever it fits, and an amplifier wherever that leaves room for it.)
                com.reiko.cars.speaker.BoxDesign box = rear == null ? null : slot == PartSlot.AMPLIFIER ? com.reiko.cars.speaker.BoxDesign.on(build)
                        : part.design() instanceof com.reiko.cars.speaker.BoxDesign design ? design : null; // (which might be in a hand yet)
                Place own = box == null ? null : slot == PartSlot.SUBWOOFER ? Trunk.place(frame, build, box) : Trunk.amplifier(frame, build, box, part);
                if (own != null) {
                    out.add(piece(slot, fitted, part.shape(), own, Rides.BODY, 0, 0, 0));
                } else if (rear != null) {
                    all(out, slot, fitted, part.id(), (part.stat("flat") > 0.0F ? "speaker_wall" : slot.id()) + "_" + rear.id(), Rides.BODY);
                }
            }
            case HYDRAULIC_PUMPS -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                if (rear != null) {
                    all(out, slot, fitted, part.id(), slot.id() + "_" + rear.id(), Rides.BODY);
                }
            }
            case ORNAMENT -> {
                CustomPart nose = build.part(PartSlot.FRONT_END);
                String own = nose == null ? "" : slot.id() + "_" + nose.id(); // (some front ends stand higher than others)
                all(out, slot, fitted, part.id(), frame.places(own).isEmpty() ? slot.id() : own, Rides.BODY);
            }
            case EXHAUST_TIPS -> {
                if (build.has(PartSlot.EXHAUST)) {
                    for (Place place : frame.pipes(build.part(PartSlot.EXHAUST))) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, 0));
                    }
                }
            }
            case FENDERS -> {
                all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                all(out, slot, fitted, part.id() + "_rear", "fenders_rear", Rides.BODY);
            }
            // Each sort of rear that has a lid has another shape of one; and it's drawn where the rear is.
            case TRUNK_LID -> {
                String lid = lidOf(build.part(PartSlot.REAR_BODY));
                if (lid != null) {
                    all(out, slot, fitted, part.id() + lid, PartSlot.REAR_BODY.id(), Rides.BODY);
                }
            }
            case SPOILER -> {
                Place at = frame.places(slot.id()).getFirst();
                if (onRoof()) {
                    // Up at the back edge of the roof, there being no trunk.
                    out.add(piece(slot, fitted, part.shape(), at, Rides.BODY, 0, Room.roof(frame, build) - at.y(), frame.tail - 1.8F - at.z()));
                } else {
                    out.add(piece(slot, fitted, part.shape(), at, Rides.BODY, 0, onDeck(), 0));
                }
            }
            // On the ends of the frame, on a semi with nothing but a deck there, they're as low as that is.
            case TAILLIGHTS -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                float lamps = rear == null ? 0.0F : rear.stat("lamps");
                for (Place place : frame.places(slot.id())) {
                    out.add(piece(slot, fitted, part.shape(), place, Rides.BODY, 0, lamps > 0.0F ? lamps - (frame.deck - LAMPS) : 0.0F, 0));
                }
            }
            case ROOF_EXTRA -> {
                float up = Room.isBox(build) ? 0.0F : overRoof(build);
                List<Place> over = Room.overhead(frame, build, part);
                for (Place place : over == null ? frame.places(slot.id()) : over) {
                    out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, up, 0));
                }
            }
            // Behind the seats, or under the floor, or along the edge of the roof.
            case WATER_TANK -> {
                float up = part.stat("shower") > 0.0F ? overRoof(build) : 0.0F;
                for (Place place : frame.places(waterTank(build, part))) {
                    out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, up, 0));
                }
            }
            // What comes out of the end of a crane's boom, and the legs it stands on, are pieces of their own; so is what's on top of a mast.
            case CRANE -> {
                all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                all(out, slot, fitted, part.id() + "_ext", slot.id(), Rides.BODY);
                if (part.stat("davit") <= 0.0F) {
                    all(out, slot, fitted, "crane_legs", "crane_legs", Rides.BODY);
                }
            }
            case WORK_LIGHT -> {
                boolean mast = part.stat("mast") > 0.0F;
                all(out, slot, fitted, part.id(), mast ? slot.id() : "work_light_bar", Rides.BODY);
                if (mast) {
                    all(out, slot, fitted, part.id() + "_ext", slot.id(), Rides.BODY);
                }
            }
            case DRAWERS -> all(out, slot, fitted, part.id(), build.has(PartSlot.REAR_BODY, "rear_flatbed") ? "drawers_flat" : slot.id(), Rides.BODY);
            case BED, KITCHEN, CUPBOARDS, NOOK, COUNTER, MENU_BOARD, AWNING -> {
                for (Place place : Room.places(frame, build, slot.id())) {
                    out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, 0));
                }
            }
            case ROLLERS, TRACK -> onTracks(out, slot, part, fitted);
            case WATER_DRIVE -> {
                String where = part.is("waterdrive_twin") ? "twin_drive" : part.is("waterdrive_paddle") ? "paddle_drive" : slot.id();
                all(out, slot, fitted, part.id(), where, Rides.BODY);
            }
            case JET -> {
                Place at = frame.places(slot.id()).getFirst();
                float up = part.stat("axis") + (onRoof() ? Room.roof(frame, build) - at.y() + 0.2F : onDeck());
                float back = onRoof() ? -3.0F : 0.0F;
                float apart = part.stat("pair");
                if (apart > 0.0F) {
                    for (int side = -1; side <= 1; side += 2) {
                        Place place = new Place(at.model(), at.x() + side * apart, at.y() + up, at.z() + back, side > 0, false);
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, 0));
                    }
                } else {
                    out.add(piece(slot, fitted, part.id(), at, Rides.BODY, 0, up, back));
                }
            }
            // These stand on the ground, or pull at a set height above it, however high the truck's body rides.
            case PLOW, TOW_GEAR -> {
                for (Place place : frame.places(part.is("tow_fifth") ? "fifth_wheel" : slot.id())) {
                    out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, -rise(place.z()), 0));
                }
            }
            // One that flashes goes on the front of any roof, or up behind the windshield; the ones that light the road only on trucks.
            case LIGHT_BAR -> {
                if (part.stat("emergency") <= 0.0F) {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                } else {
                    boolean high = part.stat("inside") <= 0.0F && build.has(PartSlot.ROOF, "roof_high");
                    float up = part.stat("inside") <= 0.0F ? overRoof(build) : 0.0F;
                    for (Place place : frame.places(part.stat("inside") > 0.0F ? "visor_bar" : "beacon_bar")) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, up, high ? 2.6F : 0.0F));
                    }
                }
            }
            // Behind the bumper, under the nose, or out on the left fender.
            case SIREN -> all(out, slot, fitted, part.id(), part.stat("siren") == 1.0F ? "siren_front" : part.stat("siren") == 4.0F ? "siren_under" : slot.id(), Rides.BODY);
            case WATER_GUN -> all(out, slot, fitted, part.id(), part.stat("front") > 0.0F ? "gun_bumper"
                    : build.has(PartSlot.FIRE_PUMP, "pumper_midship") ? "gun_midship" : "gun_skid", Rides.BODY);
            // On whatever floor this sort of back has.
            case RESCUE -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                boolean up = rear != null && (rear.is("rear_ambulance") || rear.is("rear_flatbed"));
                for (Place place : frame.places(up ? "rescue_box" : slot.id())) {
                    boolean one = part.stat("aid") == 1.0F || part.stat("aid") == 4.0F;
                    String cell = part.stat("aid") == 4.0F && rear != null && (rear.is("rear_bed") || rear.is("rear_flatbed")) ? "tall" : "one";
                    Place at = new Place(one ? cell : place.model(), place.x(), place.y(), place.z(), false, false);
                    out.add(piece(slot, fitted, part.id(), at, Rides.BODY, 0, rear == null ? 0.0F : rear.is("rear_flatbed") ? -0.2F : rear.is("rear_bed") ? 1.4F : 0.0F, 0));
                }
            }
            // Parking sensors are in the skin of the bumpers, and those are all sorts of shapes.
            case PARK_ASSIST -> {
                for (Place place : frame.places(slot.id())) {
                    boolean ahead = place.z() < 0.0F;
                    CustomPart bumper = !place.model().equals("eye") ? null : build.part(ahead ? PartSlot.FRONT_BUMPER : PartSlot.REAR_BUMPER);
                    if (bumper != null && bumper.design() instanceof com.reiko.cars.bodykit.KitDesign) {
                        // One of somebody's own: in whatever's there.
                        Place on = frame.places(ahead ? "front_bumper" : "rear_bumper").getFirst();
                        float[] in = com.reiko.cars.bodykit.KitShapes.socket(on.fitting(PartMesh.of(bumper.shape(), on.model())), place.x() - on.x(), place.y() - on.y(), ahead ? -1 : 1);
                        if (in != null) {
                            out.add(piece(slot, fitted, part.id(), place, Rides.BODY, in[0] + on.x() - place.x(), in[1] + on.y() - place.y(), in[2] + on.z() + (ahead ? -0.04F : 0.04F) - place.z()));
                        }
                    } else if (bumper == null || frame.places("sensors_" + bumper.id()).isEmpty()) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, 0));
                    }
                }
                for (PartSlot end : new PartSlot[] {PartSlot.FRONT_BUMPER, PartSlot.REAR_BUMPER}) {
                    CustomPart bumper = build.part(end);
                    if (bumper != null) {
                        all(out, slot, fitted, part.id(), "sensors_" + bumper.id(), Rides.BODY);
                    }
                }
            }
            // On the front of the roof if there's a solid one with nothing else there, and on the dash if there isn't.
            case SUMMON -> all(out, slot, fitted, part.id(), hasRoofFor(build) ? slot.id() : "summon_dash", Rides.BODY);
            // A plain cruise control has nothing to see with.
            case CRUISE_CONTROL -> {
                for (Place place : frame.places(slot.id())) {
                    if (!place.model().equals("nose") || part.stat("eyes") > 0.0F) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, 0));
                    }
                }
            }
            // A valve and a pump have nothing on the dash to turn.
            case BRAKE_BALANCE -> {
                for (Place place : frame.places(slot.id())) {
                    if (!place.model().equals("knob") || part.stat("knob") > 0.0F) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, 0));
                    }
                }
            }
            // With a screen in the dash, its picture goes on that, and it needs none of its own.
            case BACKUP_CAMERA -> {
                for (Place place : frame.places(slot.id())) {
                    if (!place.model().equals("screen") || !com.reiko.cars.dash.CarDash.hasScreen(build)) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, 0));
                    }
                }
            }
            // Behind the grille, or out in the wind.
            case HORN -> all(out, slot, fitted, part.id(), part.stat("inside") > 0.0F ? "horn_inside" : slot.id(), Rides.BODY);
            case GADGET_LIGHTS -> {
                String where = switch (part.id()) {
                    case "glight_beacon" -> "beacon";
                    case "glight_search" -> "searchlight";
                    case "glight_strobe" -> "strobes";
                    default -> "rock_lights";
                };
                all(out, slot, fitted, part.id(), where, Rides.BODY);
            }
            case SHIFTER -> all(out, slot, fitted, part.id(), part.stat("column") > 0.0F ? "shifter_column" : slot.id(), Rides.BODY);
            // Up the windshield's pillar; or on top of the dashboard, or under it, wherever the one that's there leaves room.
            case GAUGES -> {
                if (part.stat("pillar") > 0.0F) {
                    all(out, slot, fitted, part.id(), "gauges_pillar", Rides.BODY);
                } else {
                    boolean under = part.stat("under") > 0.0F;
                    boolean hooded = build.has(PartSlot.DASHBOARD, "dash_digital");
                    boolean race = build.has(PartSlot.DASHBOARD, "dash_race");
                    float up = under ? race ? 0.7F : 0.0F : hooded ? 1.95F : race ? -0.5F : 0.0F;
                    float back = under ? hooded ? 2.1F : race ? -1.2F : 0.0F : 0.0F;
                    for (Place place : frame.places(slot.id())) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, up, back));
                    }
                }
            }
            // On the face of the dashboard, or on top of it; or out in the wind, hung in the passenger's window.
            case CLIMATE -> {
                if (part.is("climate_fan")) {
                    float up = build.has(PartSlot.DASHBOARD, "dash_race") ? -0.5F : 0.0F;
                    for (Place place : frame.places("climate_fan")) {
                        out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, up, up * 3.0F));
                    }
                } else {
                    all(out, slot, fitted, part.id(), part.stat("dry") > 0.0F ? "climate_swamp" : slot.id(), Rides.BODY);
                }
            }
            // On the front edge (or whichever) of every door there is, and made for that.
            case DOOR_HINGES -> {
                for (PartSlot door : PartSlot.DOORS) {
                    if (build.has(door)) {
                        all(out, slot, fitted, part.id(), door.id(), Rides.BODY);
                    }
                }
            }
            case SEATS -> {
                if (part.design() instanceof SeatDesign seats) {
                    for (Place place : frame.places(slot.id())) {
                        out.add(piece(slot, fitted, part.shape(), place.as(SeatShapes.model(seats, place.y() - frame.floor, reachOf(place), place.mirrored())), Rides.BODY, 0, 0, 0));
                    }
                } else {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                }
            }
            default -> all(out, slot, fitted, part.shape(), slot.id(), Rides.BODY);
        }
        return out;
    }

    /** How far a bench of somebody's own that's at {@code place} goes across from the middle of whoever's in it: to the other half of it, but for the front one with a shifter coming up out of the floor. */
    private float reachOf(Place place) {
        boolean front = frame.places(PartSlot.SEATS.id()).stream().noneMatch(other -> other.z() < place.z() - 0.5F);
        boolean shifter = front && build.has(PartSlot.SHIFTER) && build.part(PartSlot.SHIFTER).stat("column") <= 0.0F;
        return Math.max(0.0F, Math.abs(place.x()) - (shifter ? 1.5F : 0.0F));
    }

    /** An axle past the second, or what's on one: the same as what's at the back, but further along. */
    private void onExtraAxle(List<Piece> out, PartSlot slot, CustomPart part, Fitted fitted) {
        boolean axle = part.kind() == PartKind.EXTRA_AXLE;
        int n = axle ? slot.ordinal() - PartSlot.EXTRA_AXLE_1.ordinal() : slot.corner() / 2 - 2;
        // (One that's only being held up to the car goes by where it'd be.)
        float z = axle && build.get(slot) != fitted ? AxleRoom.places(frame, build.with(slot, fitted))[n] : extraAxles[n];
        if (Float.isNaN(z)) {
            return;
        }
        if (axle) {
            Place at = frame.places(PartSlot.REAR_SUSPENSION.id()).getFirst();
            out.add(piece(slot, fitted, part.id(), new Place(at.model(), at.x(), at.y(), z, false, false), Rides.REAR_AXLE, 0, 0, 0));
            return;
        }
        List<Place> behind = frame.places((part.kind() == PartKind.BRAKE ? PartSlot.BRAKES : part.kind() == PartKind.RIM ? PartSlot.RIMS : PartSlot.TIRES).get(2 + slot.corner() % 2).id());
        CustomPart rim = part.kind() == PartKind.BRAKE ? build.part(PartSlot.ALL_RIMS.get(slot.corner())) : null;
        Place wheel = frame.places(PartSlot.RIMS.get(2 + slot.corner() % 2).id()).getFirst();
        float in = rim != null && rim.design() instanceof com.reiko.cars.wheels.RimDesign deep ? com.reiko.cars.wheels.WheelShapes.inset(deep, wheel.model()) : 0.0F;
        for (Place place : behind) {
            if (place.z() == behind.getFirst().z()) { // (on a frame that has a pair of axles there already, just the one's)
                String model = part.design() instanceof com.reiko.cars.brakes.BrakeDesign ? wheel.model() : place.model();
                out.add(piece(slot, fitted, part.shape(), new Place(model, place.x(), place.y(), z, place.mirrored(), place.turned()), Rides.REAR_AXLE, side(slot.corner()) * (wide - in), 0, 0));
            }
        }
    }

    /** How much further out than its own tire's width the second of a pair of wheels is. (The same as {@code DUAL} in farm_dims.py.) */
    private static final float DUAL = 1.0F;

    /** The same, on a tractor or a combine: what goes on there otherwise than on a car. False if this doesn't. */
    private boolean onFarm(List<Piece> out, PartSlot slot, CustomPart part, Fitted fitted) {
        switch (part.kind()) {
            case BRAKE, RIM, TIRE -> {
                int wheel = slot.corner();
                Rides rides = wheel < 2 ? Rides.FRONT_AXLE : Rides.REAR_AXLE;
                CustomPart rim = part.kind() == PartKind.RIM ? part : build.part(PartSlot.RIMS.get(wheel));
                for (Place place : frame.places(slot.id())) {
                    float in = wheel < 2 && isTight() ? side(wheel) * (frame.tight - frame.track) : 0.0F;
                    out.add(piece(slot, fitted, part.id(), place, rides, in, 0, 0));
                    if (part.kind() == PartKind.TIRE && rim != null && rim.stat("twin") > 0.0F) {
                        out.add(piece(slot, fitted, part.id(), place, rides, in + side(wheel) * (frame.tires[wheel / 2] + DUAL), 0, 0));
                    }
                }
            }
            case DIFFERENTIAL -> all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
            // On top of whatever it has for a roof, or on its roll bar, further back and lower.
            case LIGHT_BAR, GUIDANCE -> all(out, slot, fitted, part.id(), slot.id() + (build.has(PartSlot.ROOF, "farm_roof_rollbar") ? "_bar" : ""), Rides.BODY);
            case SUSPENSION, STEERING, DRIVETRAIN, TANK, TAILLIGHTS, FENDERS, TOW_GEAR -> all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
            // (A truck's plow goes on brackets in front, further out than its own.)
            case PLOW -> all(out, slot, fitted, part.id(), part.isFarm() ? slot.id() : "snow_plow", Rides.BODY);
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Whether a tractor's front wheels are side by side under its nose. */
    private boolean isTight() {
        return frame.tight > 0.0F && build.has(PartSlot.FRONT_SUSPENSION) && build.part(PartSlot.FRONT_SUSPENSION).stat("tricky") > 0.0F;
    }

    /** Whether {@code piece}'s faces that move do it as part of the car's leaves, as everything on a farm does but its lamps and its jack: see {@link Leaves}. */
    public boolean movesAsLeaf(Piece piece) {
        return piece.fitted != null && piece.fitted.part().stat("service") > 0.0F || piece.fitted != null && piece.fitted.part().isFarm() && piece.slot != PartSlot.LIGHT_BAR && piece.slot != PartSlot.JACK;
    }

    /** Which battery case it has: the smallest, for showing where its modules would go, if it hasn't one yet. */
    private String packCase() {
        CustomPart pack = build.part(PartSlot.FUEL_TANK);
        return pack == null || pack.stat("modules") <= 0.0F ? "pack_tray" : pack.id();
    }

    /** What the places for {@code tank} are called on a car with these parts: some hang under it, one's along its roof, and the rest stand behind the seats. */
    static String waterTank(Build build, CustomPart tank) {
        return tank.stat("shower") > 0.0F ? "water_tank" : tank.is("water_tank_under") ? "water_tank_under"
                : build.has(PartSlot.REAR_BODY, "rear_flatbed") ? "water_tank_flat" : "water_tank_in";
    }

    /** What its rack of cans swings out on, and where the ones in it stand: the middle of each one's foot, x, y and z, and 1 for one that's edge on. */
    @Nullable
    public Leaf rackLeaf() {
        return leaves.rack;
    }

    public List<float[]> canSpots() {
        CustomPart rack = frame == null ? null : build.part(PartSlot.CAN_RACK);
        return rack == null ? List.of() : frame.places("can_spots_" + rack.id().substring("cans_".length())).stream()
                .map(at -> new float[] {at.x(), at.y() + rise(at.z()), at.z(), at.turned() ? 1.0F : 0.0F}).toList();
    }

    /** Where a shower comes out of the pipe on its roof, or null. */
    @Nullable
    public float[] shower() {
        CustomPart tank = frame == null ? null : build.part(PartSlot.WATER_TANK);
        if (tank == null || tank.stat("shower") <= 0.0F || frame.places("shower").isEmpty()) {
            return null;
        }
        Place at = frame.places("shower").getFirst();
        return new float[] {at.x(), at.y() + rise(at.z()) + overRoof(build), at.z()};
    }

    /** Whether what usually goes on the trunk goes up on the roof instead, there being no trunk. */
    private boolean onRoof() {
        return build.has(PartSlot.REAR_BODY, "rear_wagon") || build.has(PartSlot.REAR_BODY, "rear_panel") || Room.isBox(build);
    }

    /** How far under the deck taillights are, on everything with sides that high. */
    private static final float LAMPS = 4.4F;

    /** How much lower than usual what goes on the trunk is, on a semi with only a deck there: that's down between its wheels. */
    private float onDeck() {
        CustomPart rear = build.part(PartSlot.REAR_BODY);
        return rear == null || rear.stat("lamps") <= 0.0F ? 0.0F : rear.stat("lamps") + 4.0F - frame.deck;
    }

    private void onTracks(List<Piece> out, PartSlot slot, CustomPart part, Fitted fitted) {
        int side = Tracks.side(slot);
        if (part.kind() == PartKind.ROLLERS) {
            Tracks.Loop loop = Tracks.loop(frame, part);
            if (loop != null) {
                Place place = frame.places(slot.id()).getFirst();
                Piece beams = onTrack(slot, fitted, part.id(), place, side, 0.0F);
                out.add(halves != null ? frame.bodywork.reach(beams, loop) : frame.shell != null ? frame.shell.reach(beams, loop) : beams);
                for (Tracks.Wheel wheel : loop.wheels) {
                    out.add(onTrack(slot, fitted, part.id() + "_wheel", new Place(wheel.role() + "_" + loop.size, side == 0 ? -loop.x : loop.x, wheel.y(), wheel.z(),
                            side == 1, false), side, wheel.radius()));
                }
            }
        } else {
            Tracks.Loop loop = Tracks.loop(frame, build, side);
            if (loop != null) {
                for (int i = 0; i < loop.links; i++) {
                    Tracks.Link at = loop.at(i * loop.length / loop.links);
                    out.add(onTrack(slot, fitted, part.id(), new Place(loop.size, side == 0 ? -loop.x : loop.x, at.y(), at.z(), false, false, at.tilt()), side, 0.0F));
                }
            }
        }
    }

    private static Piece onTrack(PartSlot slot, Fitted fitted, String part, Place place, int side, float turns) {
        return new Piece(slot, slot, fitted, PartMesh.of(part, place.model()), place.x(), place.y(), place.z(), place, Rides.GROUND, -1, false, side, turns);
    }

    /** The same, on a car that's been cut about. */
    private List<Piece> joined(PartSlot slot, Fitted fitted) {
        List<Piece> behind = halves[1].pieces(slot, fitted);
        List<Piece> ahead = slot == PartSlot.ROOF_EXTRA && Room.overhead(halves[1].frame, build, fitted.part()) != null ? List.of() : halves[0].pieces(slot, fitted);
        List<Piece> out = frame.bodywork.join(slot, fitted.part(), ahead, behind);
        if (slot.kind != PartKind.PLOW && slot.kind != PartKind.TOW_GEAR) {
            return out;
        }
        // What stands at a height of its own has that worked in already, for a body that isn't leaning as this one may be.
        return out.stream().map(piece -> {
            boolean first = piece.z < frame.cut;
            float was = piece.z - (first ? frame.bodywork.frontShift : frame.bodywork.rearShift);
            return piece.moved(0.0F, halves[first ? 0 : 1].rise(was) - rise(piece.z), 0.0F);
        }).toList();
    }

    private void onTrailer(List<Piece> out, PartSlot slot, Fitted fitted) {
        CustomPart part = fitted.part();
        if (!trailer.goesOn(part)) {
            return;
        }
        for (Place place : trailer.places(slot.id())) {
            if (slot == PartSlot.TOOL && build.has(PartSlot.WINGS)) { // more of the same, out on the wings
                for (int side = 0; side < 2; side++) {
                    out.add(piece(slot, fitted, part.id(), new Place("wing", 0.0F, 0.0F, 0.0F, side == 0, false), Rides.BODY, 0, 0, 0));
                }
            }
            // Fenders come as long as the row of axles they go over, and a tarp goes over the top of what's under it.
            Place at = slot == PartSlot.TRAILER_FENDERS ? place.as(place.model() + "_" + trailer.axlesUnder(build)) : place;
            float up = slot == PartSlot.TRAILER_TOP && build.has(PartSlot.SIDES) && build.part(PartSlot.SIDES).stat("heap") > 0.0F ? trailer.heap : 0.0F;
            out.add(piece(slot, fitted, part.shape(), at, Rides.BODY, 0, up, 0));
        }
    }

    /** The same, on a motorcycle. (The same sums as {@code pieces} in bike_bits.py.) */
    private void onBike(List<Piece> out, PartSlot slot, CustomPart part, Fitted fitted) {
        CustomPart engine = part.kind() == PartKind.ENGINE ? part : build.part(PartSlot.ENGINE);
        switch (part.kind()) {
            case ENGINE -> bikeEngine(out, slot, fitted);
            case INTAKE, BOOST, IGNITION, ALTERNATOR -> {
                if (engine != null) {
                    onBikeEngine(out, slot, fitted, engine, Engines.mounts(engine, ""));
                }
            }
            case EXHAUST -> {
                all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                if (engine != null && engine.stat("fuel") != 2.0F) {
                    onBikeEngine(out, slot, fitted, engine, Engines.mounts(engine, "")); // up to its ports
                }
            }
            case TAILLIGHTS -> {
                if (build.has(PartSlot.REAR_BODY) && build.part(PartSlot.REAR_BODY).design() instanceof com.reiko.cars.bikeparts.TailDesign tail) {
                    Fit.Spot spot = Fit.on(tail, BikeStance.of(frame));
                    float[] at = ((Fit.Tail) spot.fit()).lamp(tail);
                    out.add(piece(slot, fitted, part.id(), new Place("one", 0.0F, spot.y() + at[1], spot.z() + at[2], false, false), Rides.BODY, 0, 0, 0));
                } else if (build.has(PartSlot.REAR_BODY)) {
                    all(out, slot, fitted, part.id(), "taillights_" + build.part(PartSlot.REAR_BODY).id(), Rides.BODY);
                }
            }
            case MIRRORS -> {
                CustomPart bars = build.part(PartSlot.STEERING_WHEEL);
                if (bars != null && bars.design() instanceof com.reiko.cars.bikeparts.BarsDesign own) {
                    // (Wherever there's room for them on those.)
                    float[] on = com.reiko.cars.bikeparts.BikePartShapes.mirror(own, part.is("mirror_bike_bar_end"));
                    Place clamp = frame.places("steering_wheel").getFirst();
                    float cos = (float) Math.cos(Math.toRadians(clamp.tilt()));
                    float sin = (float) Math.sin(Math.toRadians(clamp.tilt()));
                    for (int side = -1; side <= 1; side += 2) {
                        out.add(piece(slot, fitted, part.id(), new Place("one", side * on[0], clamp.y() + on[1] * cos - on[2] * sin, clamp.z() + on[1] * sin + on[2] * cos, side < 0, false), Rides.FORK, 0, 0, 0));
                    }
                } else if (bars != null) {
                    all(out, slot, fitted, part.id(), (part.is("mirror_bike_bar_end") ? "mirrors_end_" : "mirrors_") + bars.id(), Rides.FORK);
                }
            }
            case TANK -> {
                if (part.design() instanceof com.reiko.cars.bikeparts.TankDesign) {
                    // One of somebody's own is made as long as the backbone it's on.
                    BikeStance is = BikeStance.of(frame);
                    out.add(piece(slot, fitted, part.shape(), new Place(com.reiko.cars.bikeparts.BikePartShapes.fits(is), 0.0F, is.backY, is.backZ, false, false, com.reiko.cars.bikeparts.BikePartShapes.falls(is)), Rides.BODY, 0, 0, 0));
                } else if (part.stat("modules") > 0.0F) {
                    onBackbone(out, slot, fitted, part);
                } else {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                }
            }
            case PACK_MODULE, PACK_MANAGER, PACK_COOLER -> onBackbone(out, slot, fitted, build.part(PartSlot.FUEL_TANK));
            // Out past its side covers, if it has any.
            case CHARGE_PORT -> {
                CustomPart sides = build.part(PartSlot.SKIRTS);
                float reach = sides == null ? 0.0F : frame.places(PartSlot.SKIRTS.id()).stream().map(place -> place.mesh(sides.id()).max[0]).max(Float::compare).orElse(0.0F);
                out.add(piece(slot, fitted, part.id(), BikePack.port(frame, reach), Rides.BODY, 0, 0, 0));
            }
            case HEADLIGHTS -> {
                CustomPart fairing = build.part(PartSlot.FRONT_END);
                if (fairing != null && fairing.design() instanceof com.reiko.cars.bikeparts.FairingDesign own) { // (in the middle of its nose)
                    Fit.Spot spot = Fit.on(own, BikeStance.of(frame));
                    float[] at = ((Fit.Nose) spot.fit()).lamp(own);
                    out.add(piece(slot, fitted, part.id(), new Place("one", 0.0F, spot.y() + at[1], spot.z() + at[2], false, false), spot.turns() ? Rides.FORK : Rides.BODY, 0, 0, 0));
                    return;
                }
                boolean fixed = fairing != null && fairing.isFixed();
                all(out, slot, fitted, part.id(), fixed ? "headlights_" + fairing.id() : slot.id(), fixed ? Rides.BODY : Rides.FORK);
            }
            case FRONT, REAR, SEATS -> {
                if (part.design() instanceof com.reiko.cars.bikeparts.ShapedDesign own) {
                    // One of somebody's own is made to fit whatever it's on.
                    Fit.Spot spot = Fit.on(own, BikeStance.of(frame));
                    out.add(piece(slot, fitted, part.shape(), new Place(spot.fit().model(), 0.0F, spot.y(), spot.z(), false, false), spot.turns() ? Rides.FORK : Rides.BODY, 0, 0, 0));
                } else if (part.kind() == PartKind.FRONT) {
                    all(out, slot, fitted, part.id(), part.isFixed() ? "front_end_fixed" : slot.id(), part.isFixed() ? Rides.BODY : Rides.FORK);
                } else {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                }
            }
            case STEERING, STEERING_WHEEL, DASHBOARD -> all(out, slot, fitted, part.shape(), slot.id(), Rides.FORK);
            case SUSPENSION -> all(out, slot, fitted, part.shape(), slot.id(), part.isFork() ? Rides.FRONT_AXLE : Rides.SWINGARM);
            case SHOCKS -> {
                // One on each side, or one in the middle, from the arm to the frame, wherever those are on this one.
                CustomPart arm = build.part(PartSlot.REAR_SUSPENSION);
                float[][] ends = BikeShocks.ends(frame, arm);
                for (int side = BikeShocks.isTwin(arm) ? 0 : 1; side < 2; side++) {
                    out.add(piece(slot, fitted, BikeShocks.between(PartMesh.of(part.shape(), BikeShocks.isTwin(arm) ? "one" : "mono"), ends, side == 0), NOWHERE, Rides.SWINGARM));
                }
            }
            case FENDERS -> all(out, slot, fitted, part.id(), slot.id(), Rides.FRONT_AXLE);
            case BRAKE, RIM, TIRE -> all(out, slot, fitted, part.id(), slot.id(), slot.corner() == 0 ? Rides.FRONT_AXLE : Rides.REAR_AXLE);
            case DRIVETRAIN -> all(out, slot, fitted, part.id(), slot.id(), Rides.CHAIN);
            case DIFFERENTIAL -> all(out, slot, fitted, part.id(), slot.id(), Rides.REAR_AXLE);
            case KICKSTAND -> all(out, slot, fitted, part.id(), slot.id(), Rides.STAND);
            default -> all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
        }
    }

    /** Something of a battery that's built up of modules, on the backbone; as it'd be in the case {@code pack}, or if that's not one, in the biggest there's room for. */
    private void onBackbone(List<Piece> out, PartSlot slot, Fitted fitted, @Nullable CustomPart pack) {
        int modules = pack == null || pack.stat("modules") <= 0.0F ? BikePack.room(frame.backbone) : (int) pack.stat("modules");
        Place at = BikePack.place(frame, slot, modules);
        if (at != null) {
            out.add(piece(slot, fitted, fitted.part().shape(), at, Rides.BODY, 0, 0, 0));
        }
    }

    /** And on an off-road toy, most of whose parts are drawn where they go on each frame. (The same sums as {@code pieces} in toy_bits.py.) */
    private void onToy(List<Piece> out, PartSlot slot, CustomPart part, Fitted fitted) {
        CustomPart engine = part.kind() == PartKind.ENGINE ? part : build.part(PartSlot.ENGINE);
        boolean sled = frame.toy == FrameKind.Toy.SLED;
        switch (part.kind()) {
            case ENGINE -> bikeEngine(out, slot, fitted);
            case INTAKE, BOOST, IGNITION, ALTERNATOR -> {
                if (engine != null) {
                    onBikeEngine(out, slot, fitted, engine, Engines.mounts(engine, ""));
                }
            }
            case EXHAUST -> {
                for (Place place : frame.places(slot.id())) {
                    out.add(piece(slot, fitted, part.id(), place, Rides.BODY, 0, 0, longer()));
                }
                if (engine != null && engine.stat("fuel") != 2.0F) {
                    onBikeEngine(out, slot, fitted, "toy_headers", engine, Engines.mounts(engine, frame.turned ? "_out" : "")); // up to its ports
                }
            }
            case TAILLIGHTS -> {
                if (build.has(PartSlot.REAR_BODY)) {
                    all(out, slot, fitted, part.id(), "taillights_" + build.part(PartSlot.REAR_BODY).id(), Rides.BODY);
                }
            }
            case MIRRORS -> {
                if (!frame.toy.isAstride()) {
                    all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
                } else if (build.has(PartSlot.STEERING_WHEEL)) {
                    all(out, slot, fitted, part.id(), (part.is("mirror_bike_bar_end") ? "mirrors_end_" : "mirrors_") + build.part(PartSlot.STEERING_WHEEL).id(), Rides.FORK);
                }
            }
            case HEADLIGHTS -> all(out, slot, fitted, part.id(), part.is("lamp_bar") ? "headlights_bar" : slot.id(), Rides.BODY);
            case STEERING_WHEEL -> all(out, slot, fitted, part.id(), slot.id(), Rides.FORK);
            case DASHBOARD -> all(out, slot, fitted, part.id(), slot.id(), frame.toy.isAstride() ? Rides.FORK : Rides.BODY);
            case STEERING -> all(out, slot, fitted, part.id(), slot.id(), Rides.FRONT_AXLE);
            case SUSPENSION -> all(out, slot, fitted, part.id(), slot.id(), part.isFork() ? Rides.FRONT_AXLE : part.id().startsWith("swing_quad") ? Rides.SWINGARM : Rides.REAR_AXLE);
            case DRIVETRAIN -> all(out, slot, fitted, part.id(), slot.id(), Rides.CHAIN);
            case DIFFERENTIAL -> all(out, slot, fitted, part.id(), slot.id(), frame.toy == FrameKind.Toy.QUAD || frame.toy == FrameKind.Toy.KART ? Rides.REAR_AXLE : Rides.BODY);
            // (A snowmobile's is on the end of the shaft that turns its track; and its skis only steer.)
            case BRAKE, RIM, TIRE -> {
                for (Place place : frame.places(slot.id())) {
                    boolean shaft = sled && part.kind() == PartKind.BRAKE;
                    out.add(new Piece(slot, slot, fitted, PartMesh.of(part.id(), place.model()), place.x(), place.y(), place.z(), place,
                            shaft ? Rides.BODY : slot.corner() < 2 ? Rides.FRONT_AXLE : Rides.REAR_AXLE, shaft ? -1 : slot.corner(), !sled && part.kind() != PartKind.BRAKE));
                }
            }
            case ROLLERS, TRACK -> onTracks(out, slot, part, fitted);
            default -> all(out, slot, fitted, part.id(), slot.id(), Rides.BODY);
        }
    }

    /** How much further back an exhaust is behind an engine that's turned about, for how long that is. */
    private float longer() {
        CustomPart engine = build.part(PartSlot.ENGINE);
        return frame.toy == null || !frame.turned || engine == null ? 0.0F : 2.0F * (FrameKind.engine(engine).half() - PIPED);
    }

    /** Half how long the engine is that those exhausts are drawn behind. */
    private static final float PIPED = 2.4F;

    /**
     * On an off-road toy: how much of what its frame does the point {@code at} of {@code piece}, between that and its wheels, does with it: all
     * of it at the inner end of an arm and at the top of a spring, and none at a wheel. ({@code at} is where it is on one that isn't raised.)
     */
    public float share(Piece piece, float[] at) {
        boolean front = piece.slot == PartSlot.FRONT_SUSPENSION || piece.slot == PartSlot.STEERING || piece.rides == Rides.CHAIN && at[2] < frame.frontAxle + 3.0F;
        if (piece.slot == PartSlot.DIFFERENTIAL || frame.toy == FrameKind.Toy.KART && piece.slot != PartSlot.STEERING && piece.rides != Rides.CHAIN) {
            return 0.0F; // (a solid axle and what's on it, and a kart, which has nothing to give)
        }
        if (piece.rides == Rides.CHAIN && !front) {
            return frame.toy == FrameKind.Toy.QUAD || frame.toy == FrameKind.Toy.KART ? along(at[2]) : 1.0F;
        }
        float hub = front ? frame.frontWheel : frame.rearWheel;
        float up = piece.slot.kind != PartKind.SUSPENSION ? 0.0F : (at[1] - hub - 2.0F) / Math.max(1.0F, piece.y + piece.mesh.max[1] - hub - 2.5F);
        float in = piece.rides == Rides.SWINGARM ? along(at[2]) : ((front ? frame.track : frame.rearTrack) - 2.6F - Math.abs(at[0])) / Math.max(1.0F, (front ? frame.track : frame.rearTrack) - 2.6F - Math.min(frame.rail, 3.4F));
        return Math.clamp(Math.max(in, up), 0.0F, 1.0F);
    }

    /** What's on a motorcycle's engine is made about its middle, and the engines all have their back in the same place, at the gearbox. */
    private void onBikeEngine(List<Piece> out, PartSlot slot, Fitted fitted, CustomPart engine, String model) {
        onBikeEngine(out, slot, fitted, fitted.part().id(), engine, model);
    }

    /** A block that somebody's cast, as they drew it up. */
    private static Piece cast(@Nullable PartSlot slot, Fitted block, Place at) {
        return new Piece(slot, slot, block, PartMesh.of(block.part().shape(), Engines.model(block.part(), block.part())), at.x(), at.y(), at.z(), at, Rides.BODY, -1, false);
    }

    /** The engine itself, with whatever shows of what's in it if it's been built by hand. */
    private void bikeEngine(List<Piece> out, PartSlot slot, Fitted fitted) {
        onBikeEngine(out, slot, fitted, fitted.part().shape(), fitted.part(), fitted.part().design() == null ? "one" : Engines.model(fitted.part(), fitted.part()));
        Place at = frame.places("engine").getFirst();
        float half = FrameKind.engine(fitted.part()).half();
        Place middle = new Place(at.model(), at.x(), at.y(), at.z() + (at.turned() ? half : -half), at.mirrored(), at.turned());
        for (PartSlot in : fitted.inside().slots()) {
            if (shows(fitted, in)) {
                out.add(inside(slot, in, fitted, fitted.inside().get(in), middle));
            }
        }
    }

    private void onBikeEngine(List<Piece> out, PartSlot slot, Fitted fitted, String part, CustomPart engine, String model) {
        Place at = frame.places("engine").getFirst();
        float half = FrameKind.engine(engine).half();
        out.add(new Piece(slot, slot, fitted, PartMesh.of(part, model), at.x(), at.y(), at.z() + (at.turned() ? half : -half), at, Rides.BODY, -1, false));
    }

    /** {@code fitted}, at {@code in} in {@code engine} (or in any, if that's null). */
    private static Piece inside(PartSlot slot, PartSlot in, @Nullable Fitted engine, Fitted fitted, Place at) {
        String model = engine == null ? "one" : fitted.part().kind() == PartKind.GEAR_PAIR ? Cases.gearModel(engine.part(), in, fitted) : Engines.model(engine.part(), fitted.part());
        float along = engine == null ? 0.0F : Cases.along(engine.part(), in);
        return new Piece(slot, in, fitted, PartMesh.of(fitted.part().shape(), model), at.x(), at.y(), at.z() + along, at, Rides.BODY, -1, false);
    }

    /** A turbo that's been built by hand, with everything on it, where one of its sort is bolted to {@code engine}: {@code at} is that one's port. */
    private static void turbo(List<Piece> out, PartSlot slot, Fitted built, CustomPart engine, Place at) {
        float turn = at.turned() ? -1.0F : 1.0F;
        for (TurboShapes.Unit unit : TurboShapes.units(built, engine)) {
            Place here = new Place(at.model(), at.x() + unit.x() * turn, at.y() + unit.y(), at.z() + unit.z() * turn, unit.mirrored(), at.turned());
            out.add(new Piece(slot, slot, built, PartMesh.of(built.part().id(), "one"), here.x(), here.y(), here.z(), here, Rides.BODY, -1, false));
            for (PartSlot in : built.inside().slots()) {
                if (in != PartSlot.TURBO_BEARINGS || !built.inside().has(PartSlot.COMPRESSOR_WHEEL)) { // (there's no seeing those with a wheel in front of them)
                    Fitted part = built.inside().get(in);
                    out.add(new Piece(slot, in, part, TurboShapes.inside(built, in, part), here.x(), here.y(), here.z(), here, Rides.BODY, -1, false));
                }
            }
        }
    }

    /** A supercharger that's been built by hand, on an engine that's {@code size} with its foot at {@code at}, with what can be seen of what's in it. */
    private void blower(List<Piece> out, PartSlot slot, Fitted built, FrameKind.EngineSize size, Place at) {
        float turn = at.turned() ? -1.0F : 1.0F;
        float[] from = BlowerShapes.at(built, size);
        Place here = new Place(at.model(), at.x() + from[0] * turn, at.y() + from[1], at.z() + from[2] * turn, false, at.turned());
        out.add(new Piece(slot, slot, built, BlowerShapes.shell(built), here.x(), here.y(), here.z(), here, Rides.BODY, -1, false));
        for (PartSlot in : built.inside().slots()) {
            boolean hidden = switch (in) {
                case BLOWER_ROTORS -> build.has(PartSlot.INTAKE);
                case BLOWER_GEARS -> built.inside().has(PartSlot.BLOWER_NOSE);
                default -> false;
            };
            if (!hidden) {
                Fitted part = built.inside().get(in);
                float snout = in == PartSlot.BLOWER_NOSE ? BlowerShapes.snout(build, built, size) : 0.0F;
                out.add(new Piece(slot, in, part, BlowerShapes.inside(built, in, part, snout), here.x(), here.y(), here.z(), here, Rides.BODY, -1, false));
            }
        }
    }

    /** One bit of something that's built up by hand to feed an engine, whose zero's at {@code at}. */
    private static Piece bit(@Nullable PartSlot slot, Fitted fitted, FuelShapes.Bit bit, Place at) {
        float turn = at.turned() ? -1.0F : 1.0F;
        Place here = new Place(at.model(), at.x() + bit.x() * turn, at.y() + bit.y(), at.z() + bit.z() * turn, bit.mirrored(), at.turned() != bit.turned());
        return new Piece(slot, bit.in() == null ? slot : bit.in(), fitted, bit.mesh(), here.x(), here.y(), here.z(), here, Rides.BODY, -1, false);
    }

    /** A carburetor, an injection or a pump that's been built by hand, with all of what's in it that shows. */
    private static void fuel(List<Piece> out, PartSlot slot, Fitted built, @Nullable CustomPart engine, Place at) {
        built(out, slot, built, FuelShapes.of(built, engine, false), at);
    }

    /** {@code bits} of {@code built}, and of what's in it, about {@code at}. */
    private static void built(List<Piece> out, PartSlot slot, Fitted built, List<FuelShapes.Bit> bits, Place at) {
        for (FuelShapes.Bit bit : bits) {
            out.add(bit(slot, bit.in() == null ? built : built.inside().get(bit.in()), bit, at));
        }
    }

    /** A radiator or a water pump that's been built by hand, with all of what's on it that shows. */
    private static void cooling(List<Piece> out, PartSlot slot, Fitted built, Place at, float ahead) {
        for (FuelShapes.Bit bit : CoolingShapes.of(built, ahead)) {
            out.add(bit(slot, bit.in() == null ? built : built.inside().get(bit.in()), bit, at));
        }
    }

    /** A tank that's been welded to size, with a row of welds wherever there's a baffle in it. */
    private static void tank(List<Piece> out, PartSlot slot, Fitted tank, FuelShapes.Hung hung) {
        Place here = new Place("one", hung.x(), hung.y(), hung.z(), hung.mirrored(), false);
        out.add(new Piece(slot, slot, tank, hung.mesh(), hung.x(), hung.y(), hung.z(), here, Rides.BODY, -1, false));
        for (float[] at : hung.baffles()) {
            out.add(new Piece(slot, slot, tank, hung.baffle(), hung.x() + at[0], hung.y() + at[1], hung.z() + at[2], here, Rides.BODY, -1, false));
        }
    }

    /** Where a core's turbos are on an Engine Stand: one behind the other, with their shaft in line with what it turns over on. */
    private static List<TurboShapes.Unit> onStand(Fitted core) {
        List<TurboShapes.Unit> units = TurboShapes.units(core, null);
        return units.stream().map(unit -> new TurboShapes.Unit(0.0F, 0.0F, unit.z(), false)).toList();
    }

    /** What shows from outside of what's in a gearbox or an axle, in a car: only its cover, and what's under that if it hasn't got one. */
    private static List<Piece> outside(PartSlot slot, Fitted built, Place at, Rides rides) {
        List<Piece> out = new ArrayList<>();
        for (PartSlot in : built.inside().slots()) {
            PartSlot over = Cases.over(in);
            if (in.kind == PartKind.GEAR_COVER || in.kind == PartKind.DIFF_COVER || over != null && !built.inside().has(over)) {
                Piece piece = inside(slot, in, built, built.inside().get(in), at);
                out.add(new Piece(slot, in, piece.fitted, piece.mesh, piece.x, piece.y, at.turned() ? 2.0F * at.z() - piece.z : piece.z, at, rides, -1, false));
            }
        }
        return out;
    }

    /** Whether what's at {@code slot} in an engine in a car can be seen at all. */
    private boolean shows(Fitted engine, PartSlot slot) {
        return switch (slot) {
            case CRANKSHAFT, RODS, PISTONS, GASKETS -> false;
            case CAMSHAFT -> !Engines.slots(engine.part()).contains(PartSlot.COVERS) || !engine.inside().has(PartSlot.COVERS);
            case VALVETRAIN -> !engine.inside().has(PartSlot.COVERS) || engine.part().isBike() && Engines.family(engine.part()).endsWith("vtwin"); // (those have pushrods, out in the open)
            case FLYWHEEL -> engine.part().isBike() || !build.has(PartSlot.TRANSMISSION);
            default -> true;
        };
    }

    /** What's bolted to an engine, from the engine's foot. (The same sums as {@code on_engine} in custom_dims.py.) */
    private static float[] onEngine(FrameKind.EngineSize engine, CustomPart part, float raised) {
        return switch (part.kind()) {
            case INTAKE -> new float[] {0, engine.top() + raised, 0};
            case BOOST -> part.is("supercharger_roots") ? new float[] {0, engine.top(), 0}
                    : part.is("supercharger_centrifugal") ? new float[] {engine.side() - 2.4F, engine.top() - 2.4F, 3.4F - engine.half()}
                    : new float[] {engine.side(), engine.port(), 0.6F};
            case IGNITION -> new float[] {0, engine.top(), engine.half() - 0.8F};
            case ALTERNATOR -> new float[] {engine.side() + 1.5F, 1.9F, 1.2F - engine.half()};
            default -> new float[] {0, 0, engine.half()}; // the transmission, on the back of it
        };
    }

    /** How far out to its left a car with fenders of its own is, round about {@code y} and {@code z}; 0 if they don't reach there. */
    private float skin(float y, float z) {
        Fitted fenders = build.get(PartSlot.FENDERS);
        float most = 0.0F;
        if (fenders == null) {
            return most;
        }
        for (Piece piece : pieces(PartSlot.FENDERS, fenders)) {
            for (int face = 0; face < piece.mesh.faces; face++) {
                float[][] at = new float[4][];
                for (int i = 0; i < 4; i++) {
                    at[i] = piece.raw(piece.mesh.corners[face * 12 + i * 3], piece.mesh.corners[face * 12 + i * 3 + 1], piece.mesh.corners[face * 12 + i * 3 + 2]);
                }
                if (at[0][0] < 0.0F) {
                    for (float[] spot : SPOTS) {
                        most = Math.max(most, Math.max(over(at[0], at[1], at[2], y + spot[0], z + spot[1]), over(at[0], at[2], at[3], y + spot[0], z + spot[1])));
                    }
                }
            }
        }
        return most;
    }

    /** The middle of a charge port, and four places round its edge. */
    private static final float[][] SPOTS = {{0.0F, 0.0F}, {1.0F, 0.0F}, {-1.0F, 0.0F}, {0.0F, 1.0F}, {0.0F, -1.0F}};

    /** How far left the triangle {@code a}, {@code b}, {@code c} is at (y, z), or 0 if it isn't there at all. */
    private static float over(float[] a, float[] b, float[] c, float y, float z) {
        float whole = (b[1] - a[1]) * (c[2] - a[2]) - (c[1] - a[1]) * (b[2] - a[2]);
        if (Math.abs(whole) < 1.0E-4F) {
            return 0.0F;
        }
        float v = ((y - a[1]) * (c[2] - a[2]) - (c[1] - a[1]) * (z - a[2])) / whole;
        float w = ((b[1] - a[1]) * (z - a[2]) - (y - a[1]) * (b[2] - a[2])) / whole;
        return v < 0.0F || w < 0.0F || v + w > 1.0F ? 0.0F : -(a[0] + v * (b[0] - a[0]) + w * (c[0] - a[0]));
    }

    /** Whether the front of the roof's clear, for what a car looks round with when it comes by itself. */
    private static boolean hasRoofFor(Build build) {
        CustomPart roof = build.part(PartSlot.ROOF);
        return build.isCovered() && !roof.isConvertible() && !build.has(PartSlot.LIGHT_BAR) && !build.has(PartSlot.CAB_LIGHTS) && Tents.on(build) == null
                && !build.has(PartSlot.GADGET_LIGHTS, "glight_beacon");
    }

    private void all(List<Piece> out, PartSlot slot, Fitted fitted, String part, String places, Rides rides) {
        boolean grip = fitted.part().design() instanceof com.reiko.cars.grips.GripDesign; // (a steering wheel of somebody's own leans as this one's column does)
        for (Place place : frame.places(places)) {
            out.add(grip ? piece(slot, fitted, fitted.part().shape(), place.as(com.reiko.cars.grips.GripShapes.model(frame)), rides, 0, 0, 0) : piece(slot, fitted, part, place, rides, 0, 0, 0));
        }
    }

    /** {@code mesh} where {@code place} is, for bending it to fit something else. */
    static Piece piece(PartMesh mesh, Place place) {
        return new Piece(null, null, null, mesh, place.x(), place.y(), place.z(), place, Rides.BODY, -1, false);
    }

    /** {@code mesh}, that comes with what's in {@code slot}, where {@code place} is. */
    static Piece piece(PartSlot slot, Fitted fitted, PartMesh mesh, Place place, Rides rides) {
        return new Piece(slot, slot, fitted, mesh, place.x(), place.y(), place.z(), place, rides, -1, false);
    }

    /** What's all over the car, brought together to be looked at by itself, as it is in its picture in the inventory; empty for what isn't. */
    public static List<Piece> gathered(CustomPart part) {
        List<Place> places = new ArrayList<>();
        if (part.stat("parks") > 0.0F) {
            places.add(new Place("panel", 0.0F, 0.0F, 0.0F, false, false));
            for (float x : part.stat("parks") > 1.0F ? new float[] {-1.3F, 0.0F, 1.3F} : new float[] {-0.95F, 0.95F}) {
                places.add(new Place("eye", x, -0.8F, 1.2F, false, true));
            }
        } else if (part.stat("eyes") > 0.0F) {
            places.add(new Place("nose", 0.0F, 0.0F, 0.0F, false, true));
            places.add(new Place("stalk", -1.6F, -1.6F, 1.2F, false, false));
        }
        return places.stream().map(place -> piece(null, null, part.id(), place, Rides.BODY, 0, 0, 0)).toList();
    }

    static Piece piece(@Nullable PartSlot slot, @Nullable Fitted fitted, String part, Place place, Rides rides, float dx, float dy, float dz) {
        int wheel = slot == null ? -1 : slot.corner();
        PartMesh mesh = place.fitting(fitted != null && fitted.shape() != null ? SheetMesh.of(fitted.shape(), part, place.model()) : PartMesh.of(part, place.model()));
        if (fitted != null && fitted.glazing() != null) {
            mesh = GlassMesh.of(mesh, fitted.glazing());
        }
        return new Piece(slot, slot, fitted, mesh, place.x() + dx, place.y() + dy, place.z() + dz, place, rides,
                wheel, wheel >= 0 && slot.kind != PartKind.BRAKE);
    }

    /**
     * A part as it's made, before any bending: on a car that's been cut about, that's how it'd be on the frame one of its halves came off
     * ({@code half}: 0 for the front one, 1 for the back one); on any other, it's the piece itself, and {@code half} is -1.
     */
    public record Source(Piece piece, int half) {
    }

    /** What there is of the part in {@code slot}, as it's made. */
    public List<Source> sources(PartSlot slot) {
        List<Source> out = new ArrayList<>();
        if (halves == null) {
            pieces(slot).forEach(piece -> out.add(new Source(piece, -1)));
        } else {
            for (int half = 0; half < 2; half++) {
                for (Piece piece : halves[half].pieces(slot)) {
                    out.add(new Source(piece, half));
                }
            }
        }
        return out;
    }

    /** Where a point of one of those is on the car. */
    public float[] point(Source source, float x, float y, float z) {
        if (source.half < 0) {
            return point(source.piece, x, y, z);
        }
        float[] at = source.piece.raw(x, y, z);
        frame.bodywork.bend(source.half == 0, at);
        at[1] += rise(at[2]);
        return at;
    }

    /** Whether that's on the half of the car that was kept. */
    public boolean kept(Source source, float x, float y, float z) {
        return source.half < 0 || frame.bodywork.kept(source.half == 0, source.piece.raw(x, y, z)[2]);
    }

    /** What {@code piece}'s face {@code face} opens with (a door, a top's fold, a headlight that pops up), or null if it's part of the car itself. */
    @Nullable
    public Leaf leaf(Piece piece, int face) {
        return leaves.of(piece, face);
    }

    /** Whether any of {@code piece} opens. */
    boolean opens(Piece piece) {
        return leaves.opens(piece);
    }

    /** Whether its top folds away, or goes over the back: its doors' windows go down with it, and nothing else that's only there under a roof is. */
    public boolean folds() {
        CustomPart roof = frame == null || frame.bike ? null : build.part(PartSlot.ROOF);
        return roof != null && roof.isConvertible();
    }

    /** How much higher than an ordinary one its roof is: it can be a tall one, or have been raised by hand. What stands on it stands on that. */
    static float overRoof(Build build) {
        Fitted roof = build.get(PartSlot.ROOF);
        return roof == null ? 0.0F : roof.part().is("roof_high") ? 5.6F : roof.shape() != null ? roof.shape().highest() : 0.0F;
    }

    /** What's added to a trunk lid's name for the one that fits {@code rear}, or null if that hasn't got a lid: a hatch, a van's doors and a pickup's bed are something else. */
    @Nullable
    public static String lidOf(@Nullable CustomPart rear) {
        return rear == null ? null : switch (rear.id()) {
            case "rear_notchback" -> "";
            case "rear_coupe" -> "_coupe";
            case "rear_turtle" -> "_turtle";
            default -> null;
        };
    }

    /** Whether {@code piece}'s face {@code face} isn't there at all on this car: a window frame, or a rear pillar, with no roof over it; a bit of its side where there's a counter; or the lid it came with, where there's another. */
    public boolean hides(Piece piece, int face) {
        return piece.slot == PartSlot.REAR_BODY && piece.mesh.leaf(face) == 1 && build.has(PartSlot.TRUNK_LID) || piece.mesh.isPlug(face) && build.has(PartSlot.COUNTER) && piece.slot != PartSlot.DOOR_RL || piece.mesh.isGone(face, livedIn) || livedIn && isUnderfoot(piece, face) || !covered && piece.mesh.isUpper(face) && !(piece.slot != null && piece.slot.kind == PartKind.DOOR && folds());
    }

    private float top = -1.0F;

    /** How high the highest thing on it is off the ground, in pixels: a box behind the cab, or a giant doughnut. (Whips and antennas bend.) */
    public float top() {
        if (top < 0.0F) {
            float[] at = new float[3];
            float most = 0.0F;
            for (Piece piece : pieces) {
                boolean bends = piece.slot == PartSlot.GRAPHICS || piece.slot == PartSlot.SPOILER && piece.fitted.part().id().startsWith("whip_");
                for (int corner = 0; !bends && corner < piece.mesh.faces * 4; corner++) {
                    if (!hides(piece, corner / 4)) {
                        corner(piece, corner / 4, corner % 4, at);
                        most = Math.max(most, at[1]);
                    }
                }
            }
            top = most;
        }
        return top;
    }

    /** Whether a bit of what's under a car (its springs, its axle) would come up through the floor of the room that's in the back. */
    private boolean isUnderfoot(Piece piece, int face) {
        if (piece.slot != PartSlot.REAR_SUSPENSION && piece.slot != PartSlot.REAR_SPRINGS && piece.slot != PartSlot.REAR_SHOCKS && piece.slot != PartSlot.SWAY_BARS && (piece.slot == null || piece.slot.kind != PartKind.EXTRA_AXLE) && piece.slot != PartSlot.DIFFERENTIAL && piece.slot != PartSlot.DRIVETRAIN) {
            return false;
        }
        List<Place> floor = Room.places(frame, build, "home_front");
        if (floor.isEmpty()) {
            return false;
        }
        Place front = floor.getFirst();
        float[] at = new float[3];
        boolean over = false;
        for (int corner = 0; corner < 4; corner++) {
            corner(piece, face, corner, at);
            if (at[2] < front.z() || Math.abs(at[0]) > UNDERFOOT) { // (further out than that, it's in a wheel's arch)
                return false;
            }
            over |= at[1] > front.y() + rise(at[2]) + 0.02F;
        }
        return over;
    }

    /** Works out where corner {@code corner} of {@code piece}'s face {@code face} is, into {@code out}. */
    public void corner(Piece piece, int face, int corner, float[] out) {
        int i = face * 12 + corner * 3;
        place(piece, piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2], out);
    }

    private void place(Piece piece, float x, float y, float z, float[] out) {
        z *= piece.flipZ;
        out[0] = piece.x + x * piece.flipX;
        out[1] = piece.y + y * piece.tiltCos - z * piece.tiltSin;
        out[2] = piece.z + y * piece.tiltSin + z * piece.tiltCos;
        if (frame != null && frame.toy != null) {
            out[1] += switch (piece.rides) {
                case BODY -> rise(out[2]);
                case FORK -> rise(frame.cowl);
                case FRONT_AXLE, REAR_AXLE, SWINGARM, CHAIN -> piece.wheel >= 0 ? 0.0F : rise(out[2]) * share(piece, out);
                case GROUND, STAND -> 0.0F;
            };
            return;
        }
        if (y > 0.0F && piece.slot != null && (piece.slot.suspension() != null || piece.slot.kind == PartKind.SUSPENSION && piece.fitted != null && piece.fitted.part().stat("mounts") > 0.0F)) {
            // The top of a spring is held by the body, and its foot by the arms, which only have what it's bolted to up there with it.
            float foot = piece.slot.kind == PartKind.SUSPENSION ? 0.5F * piece.mesh.max[1] : 0.0F;
            out[1] += (piece.rides == Rides.FRONT_AXLE ? frontSprung : rearSprung) * Math.clamp((y - foot) / Math.max(1.0F, piece.mesh.max[1] - foot), 0.0F, 1.0F);
        }
        if (y > 0.0F && piece.slot != null && piece.slot.kind == PartKind.EXTRA_AXLE && piece.rides == Rides.REAR_AXLE) { // (the same, for one that comes with its own)
            float foot = 0.4F * piece.mesh.max[1];
            float along = Math.clamp((piece.z - frame.frontAxle) / Math.max(1.0F, frame.rearAxle - frame.frontAxle), 0.0F, 1.0F);
            out[1] += (frontSprung + (rearSprung - frontSprung) * along) * Math.clamp((y - foot) / Math.max(1.0F, piece.mesh.max[1] - foot), 0.0F, 1.0F);
        }
        out[1] += switch (piece.rides) {
            case BODY -> rise(out[2]);
            case FRONT_AXLE -> frontAxle;
            case REAR_AXLE -> rearAxle;
            case FORK -> frontBody;
            // As much of what the frame does as it's near to it: all of it at the pivot, and none at the wheel.
            case CHAIN -> rise(out[2]) * along(out[2]);
            case SWINGARM -> rise(out[2]) * Math.max(along(out[2]), Math.clamp((out[1] - frame.rearWheel - 2.0F) / 4.0F, 0.0F, 1.0F));
            case GROUND -> 0.0F;
            case STAND -> rise(out[2]) * Math.clamp((out[1] - 1.0F) / (frame.floor - 1.0F), 0.0F, 1.0F);
        };
        if (piece.rides == Rides.FRONT_AXLE) {
            out[2] -= reach;
        }
    }

    /** How near {@code z} is to the swingarm's pivot, 1, from the back wheel's axle, 0. */
    private float along(float z) {
        float pivot = frame.pivot[1] + (frame.toy == FrameKind.Toy.QUAD ? HINGED : 0.0F);
        return Math.clamp((frame.rearAxle - z) / (frame.rearAxle - pivot), 0.0F, 1.0F);
    }

    /** How far behind the front of its gearbox a quad's swingarm is hinged. */
    private static final float HINGED = 4.0F;

    /** What a motorcycle's bars turn about, on the line of the fork, or a toy's on its column: its height, how far back it is, and how far to the right. */
    public float[] neck() {
        return new float[] {frame.neck[0] + (frame.toy != null ? rise(frame.cowl) : frontBody), frame.neck[1], frame.toy != null ? frame.neck[2] : 0.0F};
    }

    /** What a motorcycle's swingarm turns about: how high it is, and how far back. */
    public float[] pivot() {
        return new float[] {frame.pivot[0] + rise(frame.pivot[1]), frame.pivot[1]};
    }

    /** Where an engine stands on it: x, y, z, and 1 if its front's to the back of the car; or null if it has no such place. */
    @Nullable
    public float[] engineMount() {
        List<Place> places = frame == null ? List.of() : frame.places("engine");
        if (places.isEmpty()) {
            return null;
        }
        Place at = places.getFirst();
        return new float[] {at.x(), at.y() + rise(at.z()), at.z(), at.turned() ? 1.0F : 0.0F};
    }

    /** Where a point of {@code piece}'s own is on the car: x, y, z. */
    public float[] point(Piece piece, float x, float y, float z) {
        float[] out = new float[3];
        place(piece, x, y, z, out);
        return out;
    }

    /** How far the body's above where the models have it, {@code z} back from the car's middle. */
    public float rise(float z) {
        if (frame == null) {
            return 0.0F;
        }
        float front = frame.isMotorcycle() ? frame.cowl : frame.frontAxle; // (that's where a motorcycle's fork holds it up)
        return frontBody + (rearBody - frontBody) * (z - front) / (frame.rearAxle - front);
    }

    /** The middle of a piece. */
    public float[] middle(Piece piece) {
        float[] out = new float[3];
        place(piece, piece.mesh.middle(0), piece.mesh.middle(1), piece.mesh.middle(2), out);
        return out;
    }

    /** Where the zero of what's in {@code slot} is, which for some parts means something: a charge port's is the middle of its face. Null if there's nothing. */
    @Nullable
    public float[] zero(PartSlot slot) {
        List<Piece> on = pieces(slot);
        return on.isEmpty() ? null : new float[] {on.getFirst().x, on.getFirst().y, on.getFirst().z};
    }

    /** The middle of what's in {@code slot} (or would be, with {@code part} there), or null if there's no such place. */
    @Nullable
    public float[] middle(PartSlot slot, CustomPart part) {
        List<Piece> pieces = pieces(slot, part);
        if (pieces.isEmpty()) {
            return null;
        }
        float[] sum = new float[3];
        for (Piece piece : pieces) {
            float[] at = middle(piece);
            for (int i = 0; i < 3; i++) {
                sum[i] += at[i] / pieces.size();
            }
        }
        return sum;
    }

    /** Where a driver holds the bars or the wheel: the middle of it (x), how far out each hand is from there, and how high and how far back. Null with neither. */
    @Nullable
    public float[] grips() {
        if (!gripped) {
            gripped = true;
            for (Piece piece : pieces(PartSlot.STEERING_WHEEL)) {
                float[] corner = new float[3];
                int count = piece.mesh.corners.length;
                float least = Float.MAX_VALUE;
                float most = -Float.MAX_VALUE;
                for (int i = 0; i < count; i += 3) {
                    place(piece, piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2], corner);
                    least = Math.min(least, corner[0]);
                    most = Math.max(most, corner[0]);
                }
                float middle = (least + most) / 2.0F;
                float edge = middle + (most - middle) * 0.78F;
                double[] sum = new double[4];
                for (int i = 0; i < count; i += 3) {
                    place(piece, piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2], corner);
                    if (corner[0] > edge) {
                        for (int k = 0; k < 3; k++) {
                            sum[k] += corner[k];
                        }
                        sum[3]++;
                    }
                }
                grips = new float[] {middle, (float) (sum[0] / sum[3]) - middle, (float) (sum[1] / sum[3]), (float) (sum[2] / sum[3])};
            }
        }
        return grips;
    }

    /** Where the outside of a motorcycle's pegs is, on the right: how far out, how high and how far back. Null with none. (A passenger's, and the pedals, don't come out as far.) */
    @Nullable
    public float[] pegs() {
        if (pegs == null) {
            float[] corner = new float[3];
            float most = -1.0F;
            for (int pass = 0; pass < 2; pass++) {
                double[] sum = new double[4];
                for (Piece piece : pieces(PartSlot.PEGS)) {
                    for (int i = 0; i < piece.mesh.corners.length; i += 3) {
                        place(piece, piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2], corner);
                        if (pass == 0) {
                            most = Math.max(most, corner[0]);
                        } else if (corner[0] > most - 0.5F) {
                            for (int k = 0; k < 3; k++) {
                                sum[k] += corner[k];
                            }
                            sum[3]++;
                        }
                    }
                }
                pegs = pass == 0 || sum[3] == 0.0 ? pegs : new float[] {(float) (sum[0] / sum[3]), (float) (sum[1] / sum[3]), (float) (sum[2] / sum[3])};
            }
        }
        return pegs;
    }

    @Nullable
    private float[] pegs;
    private boolean gripped;
    @Nullable
    private float[] grips;

    /** Which side of the car wheel {@code wheel} is on: -1 its left, 1 its right, or 0 in the middle. */
    private float side(int wheel) {
        return frame != null && (frame.isMotorcycle() || wheel >= 2 && frame.single) ? 0.0F : wheel % 2 == 0 ? -1.0F : 1.0F;
    }

    /** Wheel {@code wheel}'s hub: x, y, z. */
    public float[] hub(int wheel) {
        if (trailer != null) {
            return new float[] {side(wheel) * trailer.track, trailer.wheel, trailer.axles.length == 0 ? 0.0F : trailer.axles[Math.min(wheel / 2, trailer.axles.length - 1)]};
        }
        Tracks.Loop loop = frame.isMotorcycle() || !Tracks.covers(build, wheel) ? null : Tracks.loop(frame, build, wheel % 2);
        if (loop != null) {
            return new float[] {side(wheel) * loop.x, loop.hub, wheel < 2 ? frame.frontAxle : frame.rearAxle};
        }
        if (wheel >= 4) {
            float z = extraAxles[wheel / 2 - 2];
            return new float[] {side(wheel) * (frame.rearTrack + wide), frame.rearWheel, Float.isNaN(z) ? frame.rearAxle : z};
        }
        return new float[] {side(wheel) * ((wheel < 2 ? frame.farm && isTight() ? frame.tight : frame.track : frame.rearTrack) + wide), wheel < 2 ? frame.frontWheel : frame.rearWheel, wheel < 2 ? frame.frontAxle - reach : frame.rearAxle};
    }

    /** How high the body's skin is over wheel {@code wheel}, {@code z} back from the car's middle, for a tire to stay under; a long way up if it's bare there. */
    public float skin(int wheel, float z) {
        return !frame.bike && build.has(wheel < 2 ? PartSlot.FENDERS : PartSlot.REAR_BODY) ? (wheel < 2 ? frame.hoodAt(z) : frame.rearBelt) + rise(z) - 1.0F : Float.MAX_VALUE;
    }

    /** Where each exhaust pipe ends, with whatever's on the end of it: x, y, z, and 1 if it points up instead of back. */
    public List<float[]> pipes() {
        CustomPart exhaust = build.part(PartSlot.EXHAUST);
        if (exhaust == null) {
            return List.of();
        }
        List<float[]> out = new ArrayList<>();
        CustomPart tips = build.part(PartSlot.EXHAUST_TIPS);
        for (Place place : frame.pipes(exhaust)) {
            boolean up = place.model().equals("up");
            float reach = tips == null ? 0.0F : PartMesh.of(tips.id(), place.model()).max[up ? 1 : 2];
            float z = place.z() + longer();
            out.add(new float[] {place.x(), place.y() + rise(z) + (up ? reach : 0.0F), z + (up ? 0.0F : reach), up ? 1.0F : 0.0F});
        }
        return out;
    }

    /**
     * Whether a corner has no wheel to stand on: a jack stand holds it up while the car's being built. A motorcycle that's still in
     * bits needs one under it even on its wheels, until it has a stand of its own.
     */
    public boolean needsStand(int wheel) {
        if (trailer != null) {
            return trailer.needsStand(build, wheel);
        }
        if (frame != null && frame.isMotorcycle() && wheel == 2 && inBits && !build.has(PartSlot.KICKSTAND)) {
            return true;
        }
        if (wheel >= 4) { // (the axles it came with hold it up)
            return false;
        }
        return frame != null && frame.standsOn(wheel) && !Tracks.isHeldUp(build, wheel);
    }

    /** Where the head of the jack stand under corner {@code wheel} goes: x, y, z. */
    public float[] stand(int wheel) {
        if (trailer != null) {
            return trailer.stand(wheel);
        }
        if (frame.toy != null) { // (under a snowmobile's tail, clear of where its track goes)
            float z = wheel < 2 ? frame.frontAxle + 5.4F : frame.single ? frame.tail - 2.4F : frame.rearAxle - 5.4F;
            return new float[] {side(wheel) * frame.rail * 0.8F, (wheel >= 2 && frame.single ? frame.tracks.get("skid").top + 0.9F : frame.floor - 0.4F) + rise(z), z};
        }
        if (frame.bike) { // under its engine
            float z = wheel < 2 ? Math.min(frame.pivot[1] - 7.0F, frame.cowl + 4.0F) : frame.pivot[1] - 1.0F;
            return new float[] {0.0F, frame.floor - 0.6F + rise(z), z};
        }
        float z = wheel < 2 ? frame.frontAxle + 6.4F : frame.rearAxle - 6.4F;
        return new float[] {side(wheel) * frame.width * 0.42F, frame.floor - 1.4F + rise(z), z};
    }

    /**
     * How far over a motorcycle leans with nobody holding it, in degrees to its left: not at all while something's under it, a
     * little on a kickstand, and with neither, right down on its side.
     */
    public float leans() {
        if (needsStand(0) || needsStand(2) || build.has(PartSlot.KICKSTAND, "kickstand_center")) {
            return 0.0F;
        }
        return build.has(PartSlot.KICKSTAND) ? ON_KICKSTAND : lies();
    }

    /** As far as it goes: until whatever sticks out furthest is on the ground. (Its pegs fold.) */
    private float lies() {
        if (lies < 0.0F) {
            double least = Math.toRadians(80.0);
            float[] at = new float[3];
            for (Piece piece : pieces) {
                if (piece.wheel >= 0 || piece.slot == PartSlot.PEGS) {
                    continue;
                }
                for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
                    corner(piece, corner / 4, corner % 4, at);
                    if (at[0] < -2.0F) {
                        least = Math.min(least, Math.atan2(at[1], -at[0]));
                    }
                }
            }
            lies = Math.max(45.0F, (float) Math.toDegrees(least));
        }
        return lies;
    }

    /** How far over a motorcycle stands on its kickstand, in degrees. */
    public static final float ON_KICKSTAND = 9.0F;
}
