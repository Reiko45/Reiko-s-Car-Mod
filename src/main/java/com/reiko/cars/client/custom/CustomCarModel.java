package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarWreck;
import com.reiko.cars.client.interior.Cabin;
import com.reiko.cars.client.interior.Needles;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.custom.BikeSprings;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.Stance;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.wild.Tracks;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A custom car, put together from its parts' shapes: every face worked out once, in a model's usual space (upside down, the
 * ground at 1.5 blocks), and written straight out each frame. Each part's paint is its own.
 */
final class CustomCarModel extends CarModel {
    /** How near (in blocks) what's under the hood and under the floor is drawn, when the hood's shut. */
    private static final double BURIED_DISTANCE = 22.0;
    /** What lights up in a sound system, which underglow isn't. */
    private static final int SOUND = PartMesh.GLOW + 1;
    /** Lamps that flash, on what warns people: the left ones and the right ones take turns, or on a stop arm the top one and the bottom one. */
    private static final int FLASH = SOUND + 1;
    /** What flashes on a police car or the like, each lamp in its own time: see {@link Flashers}. */
    private static final int BEACON = FLASH + 2;
    /** Lamps that are on while a food truck's open, and those in the back that are on whenever there's somebody about. */
    private static final int SHOP = BEACON + 1;
    private static final int HOME = SHOP + 1;
    /** What those lamps light: the room in the back, and what's in it. */
    private static final int ROOM = HOME + 1;
    /** A lighted whip, waving over the dunes on a buggy or the like. */
    private static final int WHIP = ROOM + 1;
    /** The little lamps in lights of somebody's own, each as bright as it is just then; and the glass in front of those. */
    private static final int LAMPS = WHIP + 1;
    private static final int LENS = LAMPS + 1;
    /** The floodlights on a truck that's a workshop. */
    private static final int FLOODS = LENS + 1;
    private static final int PASSES = FLOODS + 1;
    /** Always drawn; only close to; and only closer still. */
    private static final int ALWAYS = 0;
    private static final int DETAIL = 1;
    private static final int BURIED = 2;
    /** Underglow that's switched off: pale glass. */
    private static final int OFF = 0x8A9096;
    /** And any other lamp that's off. */
    private static final int UNLIT_LAMP = 0xFFB8B4AC;
    /** A light bar's lamps, switched off. */
    private static final int UNLIT = 0xFF6E747B;

    private final Layout layout;
    private final int frameRust;
    /** The faces that don't move, by what they're drawn as and how near they're drawn. */
    private final Faces[][] body = new Faces[PASSES][3];
    /** The same, for what turns with a motorcycle's bars, or an off-road toy's bars or steering wheel; null on a car. */
    @Nullable
    private final Faces[][] fork;
    /** And for its kickstand, which folds up behind when somebody gets on; and where that hinges, in the layout's pixels. */
    @Nullable
    private final Faces[][] prop;
    private final float[] hinge = {0.0F, -1.0F, 0.0F};
    /** A motorcycle, whose front wheel turns with its bars; and an off-road toy, whose wheels are out at its corners like a car's. */
    private final boolean motorcycle;
    private final boolean toy;
    /** The suspension, and what else is between the body and the wheels: one end of it goes with each. */
    private final Faces[][] between = new Faces[PASSES][3];
    /** The same of a motorcycle's fork, and what's on that, which turn with the bars; and where whatever stays with its front wheel is this frame, and with its back one, in the model's blocks. */
    private final Faces[][] legs;
    @Nullable
    private Matrix4f[] hangs;
    /** Each wheel's, about its hub: what rolls, and what only steers (the brakes); its paint, then the rest of it. */
    private final Faces[][][] wheels = new Faces[8][2][2];
    /** What of the brakes glows when it's hot, by wheel: what turns with that, in the pictures of what somebody's made (see {@link com.reiko.cars.brakes.BrakeShapes}); and what doesn't, of a brake that came ready made. */
    private final Faces[][] hot = new Faces[4][];
    /** The tank track on each side, if there's one. */
    private final Track[] tracks = new Track[2];
    /** How far each has gone round, in pixels. */
    private final float[] run = new float[2];
    /** The jack stands under the corners without a wheel. */
    private final Faces stands = new Faces();
    /** Its wheels are little domes of their own to look at. */
    private final PaintShine wheelShine;
    /** Each slot's paint, the frame's, and (the last) that of whatever's got its color in its picture already: a plated part's edges, and what's in its engraving. */
    private final int[] colors = new int[PartSlot.values().length + 2];
    private static final int FRAME = PartSlot.values().length;
    private static final int INLAY = FRAME + 1;
    @Nullable
    private LiverySkin livery;
    private boolean near;
    private boolean nearer;
    private boolean onStands;
    private boolean parked;
    private float roll;
    private float rearRoll;
    private float steer;
    /** How far round its back wheels are, for the few that steer with them; and how each wheel leans and is turned in, as it's been lined up: in radians. */
    private float rearSteer;
    private final float[] leaning = new float[4];
    private final float[] turnedIn = new float[4];
    /** Which wheels are turning, on a dyno; null if they all are. */
    private boolean[] driven;
    /** Raised, dropped or leaned over: what undoes that, for the wheels, and how far off the ground each one is. Null if it's level. */
    @Nullable
    private Matrix4f standing;
    private final float[] wheelUp = new float[8];
    /** How each of its wheels is turned and has rolled by itself, for one with more than four of them, or that turns them all; and when in a tick it is. */
    @Nullable
    private com.reiko.cars.axles.Wheels axles;
    private float partial;

    private boolean litUp;
    /** Whether there are lights of somebody's own on it. */
    private boolean ownLamps;
    private boolean whip;
    private boolean floods;
    private boolean flashes;
    /** What {@link Flashers} are on it; while it's being put together, each of their faces. */
    private List<float[]> flashing = new java.util.ArrayList<>();
    private final List<Flashers.Lamp> lamps;
    private boolean homely;
    private boolean lampsOn;
    /** The sign that says where it's going, if it has one. */
    @Nullable
    private SignText sign;

    /** What moves on its gauges, on its dashboard and wherever else they are. */
    private final Needles needles = new Needles();
    /** The pieces that move on their own. */
    private final List<Mover> movers = new java.util.ArrayList<>();
    private Moves moves = Moves.STILL;
    /** The belt round a supercharger's pulleys, about the engine's foot: once for each step it goes round in. Null if there isn't one. */
    @Nullable
    private Faces[] belt;
    private float[] beltAt;
    private boolean beltBuried;
    /** What's on something that opens, as {@link #body} is: a door, a top's folds, headlights that pop up. */
    private final Map<Leaf, Faces[][]> leaves = new LinkedHashMap<>();
    /** Where each of those is this frame, from where it's made: null in it if it's out of sight. (And whether that's been worked out yet.) */
    private final Map<Leaf, Matrix4f> open = new IdentityHashMap<>();
    /** From the model's blocks to the layout's pixels, and back. */
    static final Matrix4f TO_PIXELS = new Matrix4f().scale(16.0F).scale(-1.0F, -1.0F, 1.0F).translate(0.0F, -1.5F, 0.0F);
    private static final Matrix4f TO_BLOCKS = TO_PIXELS.invertAffine(new Matrix4f());

    /**
     * A piece that moves: what's in {@code slot}, or of a pair of doors, the one on {@code side} (-1 left, 1 right; 0 if there's only
     * one). Its faces are about {@code hinge}, a point of the layout's: its paint, and the rest of it.
     */
    record Mover(PartSlot slot, CustomPart part, int side, float[] hinge, Faces paint, Faces rest) {
    }

    /** How moving pieces are, this frame. */
    interface Moves {
        /** Everything where it's made: shut, down and unlit. A trailer's coupler has no ball under it. */
        Moves STILL = (mover, pose) -> mover.slot != PartSlot.COUPLER;

        /** Turns {@code pose}, whose zero is {@code mover}'s hinge, to how it is; false if it isn't there at all. */
        boolean pose(Mover mover, PoseStack pose);

        /** Whether {@code lamp}, which is one, is lit up. */
        default boolean isLit(Mover lamp) {
            return false;
        }

        /** How many times round the engine's crankshaft has gone, for the belt on the front of it. */
        default double crank() {
            return 0.0;
        }

        /** How far open {@code what} is, 0 to 1. */
        default float open(Leaf.Opens what) {
            return 0.0F;
        }
    }

    /**
     * One side's tank track: what holds its wheels, each wheel's faces about its axle, and one link of its belt, flat, about its middle, which
     * is drawn over and over all the way round. Of each, its paint and then the rest of it; the link's fine details are by themselves, last.
     */
    private static final class Track {
        final Tracks.Loop loop;
        final Faces[] holder = {new Faces(), new Faces()};
        final List<Roller> rollers = new java.util.ArrayList<>();
        final Faces[] link = {new Faces(), new Faces(), new Faces()};
        /** Whether there's a belt round it. */
        boolean belt;

        Track(Tracks.Loop loop) {
            this.loop = loop;
        }
    }

    /** One of its wheels: where it is, in the layout's pixels, how big round, and its faces. */
    private record Roller(float x, float y, float z, float radius, Faces[] faces) {
    }

    /** Faces in one list: x, y, z, u, v and the normal for each corner, and the slot each face's paint comes from. */
    static final class Faces {
        float[] at = new float[0];
        short[] paint = new short[0];
        /** For what's between the body and the wheels: how far each corner goes with the body, 0 to 1, and the wheel it otherwise goes with. */
        float[] held;
        byte[] near;
        /** What each of a lamp's faces is lit by: see {@link PartMesh#tag}. */
        int[] tags;
        int count;

        void add(float[] corners, int slot) {
            if (count == paint.length) {
                paint = Arrays.copyOf(paint, Math.max(64, count * 2));
                at = Arrays.copyOf(at, paint.length * 32);
            }
            System.arraycopy(corners, 0, at, count * 32, 32);
            paint[count++] = (short) slot;
        }

        /** What the last one's corners go with. */
        void hold(float[] corners, int wheel) {
            if (held == null) {
                held = new float[0];
                near = new byte[0];
            }
            if (near.length < paint.length) {
                held = Arrays.copyOf(held, paint.length * 4);
                near = Arrays.copyOf(near, paint.length);
            }
            System.arraycopy(corners, 0, held, (count - 1) * 4, 4);
            near[count - 1] = (byte) wheel;
        }

        void tag(int tag) {
            if (tags == null || tags.length < count) {
                tags = tags == null ? new int[paint.length] : Arrays.copyOf(tags, paint.length);
            }
            tags[count - 1] = tag;
        }

        void trim() {
            paint = Arrays.copyOf(paint, count);
            at = Arrays.copyOf(at, count * 32);
        }
    }

    CustomCarModel(Layout layout, int frameRust, CustomLook.Sheets sheets) {
        this.layout = layout;
        this.frameRust = frameRust;
        boolean bike = layout.frame != null && layout.frame.bike;
        this.fork = bike ? new Faces[PASSES][3] : null;
        this.motorcycle = bike && layout.frame.isMotorcycle();
        this.toy = bike && !motorcycle;
        this.prop = motorcycle ? new Faces[PASSES][3] : null;
        this.legs = motorcycle ? new Faces[PASSES][3] : null;
        Faces[][][] still = motorcycle ? new Faces[][][] {body, fork, prop, legs} : bike ? new Faces[][][] {body, fork} : new Faces[][][] {body};
        for (Faces[][] each : still) {
            for (Faces[] pass : each) {
                Arrays.setAll(pass, i -> new Faces());
            }
        }
        for (Faces[] pass : between) {
            Arrays.setAll(pass, i -> new Faces());
        }
        for (Faces[][] wheel : wheels) {
            for (Faces[] part : wheel) {
                Arrays.setAll(part, i -> new Faces());
            }
        }
        for (Piece piece : layout.pieces) {
            add(piece, sheets);
            if (piece.slot == PartSlot.DASHBOARD || piece.slot == PartSlot.GAUGES) {
                needles.add(layout, piece);
            }
        }
        lamps = Flashers.lamps(layout.build, flashing);
        flashing = List.of();
        for (int corner = 0; corner < 4; corner++) {
            if (layout.needsStand(corner)) {
                addStand(layout.stand(corner), sheets);
            }
        }
        for (Faces[][] each : still) {
            for (Faces[] pass : each) {
                for (Faces faces : pass) {
                    faces.trim();
                }
            }
        }
        for (Faces[] pass : between) {
            for (Faces faces : pass) {
                faces.trim();
            }
        }
        for (Faces[][] leaf : leaves.values()) {
            for (Faces[] pass : leaf) {
                for (Faces faces : pass) {
                    faces.trim();
                }
            }
        }
        Arrays.fill(colors, Fitted.PRIMER);
        FrameKind frame = layout.frame;
        if (frame != null) {
            shine.shape(0.0F, 1.5F - frame.highest / 32.0F, (frame.nose + frame.tail) / 32.0F, frame.width / 16.0F, frame.highest / 16.0F, (frame.tail - frame.nose) / 16.0F);
            wheelShine = new PaintShine().shape(0.0F, 0.0F, 0.0F, 0.8F, 0.9F, 0.9F);
        } else if (layout.trailer != null) {
            TrailerFrame trailer = layout.trailer;
            float tall = trailer.design == null ? trailer.floor + trailer.tall * 0.6F : trailer.top();
            shine.shape(0.0F, 1.5F - tall / 32.0F, (trailer.nose + trailer.tail) / 32.0F, trailer.width / 8.0F, tall / 16.0F, (trailer.tail - trailer.nose) / 16.0F);
            wheelShine = new PaintShine().shape(0.0F, 0.0F, 0.0F, 0.8F, 0.9F, 0.9F);
        } else {
            shine.shape(0.0F, 1.0F, 0.0F, 1.4F, 1.4F, 1.4F); // an engine on its own
            wheelShine = shine;
        }
    }

    private void addToTrack(Piece piece, CustomLook.Sheets sheets) {
        Track track = tracks[piece.track];
        if (track == null) {
            track = tracks[piece.track] = new Track(Tracks.loop(layout.frame, layout.build, piece.track));
        }
        boolean link = piece.slot.kind == PartKind.TRACK;
        if (link && track.belt) {
            return; // (they're all alike)
        }
        track.belt |= link;
        Roller roller = null;
        if (!link && piece.turns > 0.0F) {
            float[] at = layout.point(piece, 0.0F, 0.0F, 0.0F);
            roller = new Roller(at[0], at[1], at[2], piece.turns, new Faces[] {new Faces(), new Faces()});
            track.rollers.add(roller);
        }
        PartMesh mesh = piece.mesh;
        float[] corner = new float[3];
        float[] face = new float[32];
        for (int i = 0; i < mesh.faces; i++) {
            int bone = mesh.bone(i);
            for (CustomLook.Finish coat : CustomLook.coats(frameRust, piece, i)) {
                CustomLook.Sheet sheet = sheets.of(piece, coat);
                for (int c = 0; c < 4; c++) {
                    float u = sheet.u(mesh.uvs[i * 8 + c * 2]);
                    float v = sheet.v(mesh.uvs[i * 8 + c * 2 + 1]);
                    if (link) {
                        int at = i * 12 + c * 3;
                        vertex(face, c, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2], u, v, mesh.normals[i * 3], mesh.normals[i * 3 + 1],
                                mesh.normals[i * 3 + 2], true);
                        continue;
                    }
                    layout.corner(piece, i, c, corner);
                    if (roller != null) {
                        corner[0] -= roller.x;
                        corner[1] -= roller.y;
                        corner[2] -= roller.z;
                    }
                    vertex(face, c, corner[0], corner[1], corner[2], u, v, piece.normalX(i), piece.normalY(i), piece.normalZ(i), roller != null);
                }
                Faces[] into = link ? track.link : roller != null ? roller.faces : track.holder;
                into[coat != CustomLook.Finish.RUST && bone == PartMesh.BODY || isPlate(coat) ? 0 : link && mesh.isDetail(i) ? 2 : 1].add(face, coat == CustomLook.Finish.INLAY ? INLAY : piece.own.ordinal());
            }
        }
    }

    private void add(Piece piece, CustomLook.Sheets sheets) {
        if (piece.track >= 0) {
            addToTrack(piece, sheets);
            return;
        }
        if (piece.slot == PartSlot.BLOWER_BELT) {
            addBelt(piece, sheets);
            return;
        }
        PartMesh mesh = piece.mesh;
        float[] hub = piece.wheel >= 0 ? layout.hub(piece.wheel) : new float[3];
        int own = piece.own == null ? FRAME : piece.own.ordinal();
        Faces[][] into = piece.isTurning() ? fork : piece.rides == Layout.Rides.STAND ? prop : body;
        boolean buried = piece.slot != null && isBuried(layout, piece.slot);
        // (A trailer has no springs to go up and down on by itself.)
        boolean slides = motorcycle && BikeSprings.moves(layout, piece);
        boolean hung = slides || layout.frame != null && !motorcycle && piece.wheel < 0 && piece.rides != Layout.Rides.BODY && piece.rides != Layout.Rides.FORK;
        float top = hung && !toy && !slides && (piece.slot.kind == PartKind.SUSPENSION || piece.slot.kind == PartKind.EXTRA_AXLE || piece.slot.suspension() != null) ? top(piece) : Float.MAX_VALUE;
        float[] corner = new float[3];
        float[] face = new float[32];
        Mover[] moving = new Mover[3];
        float[] held = new float[4];
        for (int i = 0; i < mesh.faces; i++) {
            if (layout.hides(piece, i)) {
                continue;
            }
            int bone = mesh.bone(i);
            Mover mover = null;
            float[] zero = hub;
            if (mesh.moves(i) && !layout.movesAsLeaf(piece)) {
                int side = piece.fitted.part().is("gate_doors") ? mesh.corners[i * 12] + mesh.corners[i * 12 + 6] < 0.0F ? -1 : 1 : 0;
                mover = moving[side + 1];
                if (mover == null) {
                    mover = moving[side + 1] = new Mover(piece.slot, piece.fitted.part(), side, hinge(piece, side), new Faces(), new Faces());
                    movers.add(mover);
                }
                zero = mover.hinge;
            }
            Leaf leaf = mover != null || hung || piece.wheel >= 0 ? null : layout.leaf(piece, i);
            Faces[][] on = leaf == null ? hung ? slides && piece.isTurning() ? legs : between : into : leaves.computeIfAbsent(leaf, it -> {
                Faces[][] faces = new Faces[PASSES][3];
                for (Faces[] pass : faces) {
                    Arrays.setAll(pass, k -> new Faces());
                }
                return faces;
            });
            // (Rusty paintwork's drawn twice: its paint, tinted, and then the rust on it, with the trim. And so's plating with gold on it, say.)
            for (CustomLook.Finish coat : CustomLook.coats(frameRust, piece, i)) {
                boolean plate = isPlate(coat);
                int slot = coat == CustomLook.Finish.INLAY ? INLAY : own;
                CustomLook.Sheet sheet = sheets.of(piece, coat);
                for (int c = 0; c < 4; c++) {
                    layout.corner(piece, i, c, corner);
                    if (into == prop && corner[1] > hinge[1]) {
                        System.arraycopy(corner, 0, hinge, 0, 3);
                    }
                    if (hung) {
                        int at = i * 12 + c * 3;
                        held[c] = slides ? BikeSprings.share(layout, piece, i, c) : toy ? layout.share(piece, piece.raw(mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2])) : held(piece, corner, top);
                    }
                    vertex(face, c, corner[0] - zero[0], corner[1] - zero[1], corner[2] - zero[2], sheet.u(mesh.uvs[i * 8 + c * 2]),
                            sheet.v(mesh.uvs[i * 8 + c * 2 + 1]), piece.normalX(i), piece.normalY(i), piece.normalZ(i), piece.wheel >= 0 || mover != null);
                }
                int as = plate ? PartMesh.BODY : coat == CustomLook.Finish.RUST ? PartMesh.TRIM : bone == PartMesh.GLOW && piece.slot != PartSlot.UNDERGLOW ? flashes(piece) ? BEACON : piece.slot == PartSlot.WORK_LIGHT ? FLOODS : piece.slot == PartSlot.SPOILER ? WHIP : SOUND
                        : bone == PartMesh.MOVE_PAINT ? PartMesh.BODY : bone == PartMesh.MOVE ? PartMesh.TRIM : bone == PartMesh.LAMP ? LAMPS : bone == PartMesh.LENS ? LENS : bone == PartMesh.LIGHTS ? lamp(piece, i) : bone == PartMesh.TRIM && (leaf == null ? isIndoors(piece, i) : mesh.isIndoors(i)) ? ROOM : bone;
                if (mover != null) {
                    (plate || coat != CustomLook.Finish.RUST && bone == PartMesh.MOVE_PAINT ? mover.paint : mover.rest).add(face, slot);
                } else if (piece.wheel >= 0) {
                    // (Most of a brake that somebody's made themselves turns: only its caliper doesn't.)
                    int tag = piece.slot != null && piece.slot.kind == PartKind.BRAKE ? mesh.tag(i) : 0;
                    wheels[piece.wheel][piece.rolls || tag != 0 ? 0 : 1][as == PartMesh.BODY ? 0 : 1].add(face, slot);
                    if (piece.slot != null && piece.slot.kind == PartKind.BRAKE && piece.wheel < 4 && coat != CustomLook.Finish.RUST && coat != CustomLook.Finish.INLAY) {
                        heats(piece, i, tag, face, slot, sheet);
                    }
                } else {
                    Faces faces = on[as][buried ? BURIED : mesh.isDetail(i) ? DETAIL : ALWAYS];
                    faces.add(face, slot);
                    if (as == LAMPS) {
                        faces.tag(mesh.tag(i));
                        ownLamps = true;
                    }
                    litUp |= as == SOUND;
                    whip |= as == WHIP;
                    floods |= as == FLOODS;
                    flashes |= as == FLASH || as == FLASH + 1;
                    if (as == BEACON) {
                        flashing.add(new float[] {slot, (face[0] + face[16]) * -8.0F, (3.0F - face[1] - face[17]) * 8.0F, (face[2] + face[18]) * 8.0F, -face[5], face[7]});
                    }
                    homely |= as == SHOP || as == HOME;
                    if (hung) {
                        boolean back = piece.rides == Layout.Rides.REAR_AXLE || piece.rides == Layout.Rides.SWINGARM || piece.rides == Layout.Rides.CHAIN && face[2] > 0.0F;
                        faces.hold(held, (piece.slot.kind == PartKind.EXTRA_AXLE ? 4 + 2 * PartSlot.EXTRA_AXLES.indexOf(piece.slot) : back ? 2 : 0) + (face[0] < 0.0F ? 1 : 0));
                    }
                }
            }
        }
    }

    /** A belt that goes round a supercharger's pulleys: all it does is have its marks somewhere else on it each time. */
    private void addBelt(Piece piece, CustomLook.Sheets sheets) {
        PartMesh[] steps = com.reiko.cars.custom.BlowerShapes.turning(piece.mesh);
        belt = new Faces[steps.length];
        beltAt = layout.point(piece, 0.0F, 0.0F, 0.0F);
        beltBuried = isBuried(layout, piece.slot);
        CustomLook.Sheet sheet = sheets.of(piece, CustomLook.Finish.PLAIN);
        float[] face = new float[32];
        // (An engine that's in backwards has it the other way round.)
        float way = layout.point(piece, 1.0F, 0.0F, 0.0F)[0] < beltAt[0] ? -1.0F : 1.0F;
        for (int step = 0; step < steps.length; step++) {
            PartMesh mesh = steps[step];
            belt[step] = new Faces();
            for (int i = 0; i < mesh.faces; i++) {
                for (int c = 0; c < 4; c++) {
                    float[] at = layout.point(piece, mesh.corners[i * 12 + c * 3], mesh.corners[i * 12 + c * 3 + 1], mesh.corners[i * 12 + c * 3 + 2]);
                    vertex(face, c, at[0] - beltAt[0], at[1] - beltAt[1], at[2] - beltAt[2], sheet.u(mesh.uvs[i * 8 + c * 2]), sheet.v(mesh.uvs[i * 8 + c * 2 + 1]),
                            mesh.normals[i * 3] * way, mesh.normals[i * 3 + 1], mesh.normals[i * 3 + 2] * way, true);
                }
                belt[step].add(face, piece.own.ordinal());
            }
        }
    }

    private void drawBelt(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        if (belt == null || beltBuried && !nearer) {
            return;
        }
        poseStack.pushPose();
        if (onEngine(poseStack)) {
            poseStack.translate(-beltAt[0] / 16.0F, 1.5F - beltAt[1] / 16.0F, beltAt[2] / 16.0F);
            write(belt[com.reiko.cars.custom.BlowerShapes.step(layout.build, moves.crank()) % belt.length], poseStack.last(), consumer, light, overlay, -1);
        }
        poseStack.popPose();
    }

    /** Puts {@code pose} where the engine is this frame, for what turns on the front of it; false if that's out of sight. */
    private boolean onEngine(PoseStack pose) {
        Leaf engine = layout.engineLeaf();
        return engine == null || open(engine, pose);
    }

    private static boolean isPulley(PartSlot slot) {
        return slot == PartSlot.CRANK_PULLEY || slot == PartSlot.BLOWER_PULLEY || slot == PartSlot.WATER_PUMP;
    }

    /** Puts by face {@code i} of a brake, which is {@code face} by now, if it's one that glows. */
    private void heats(Piece piece, int i, int tag, float[] face, int slot, CustomLook.Sheet sheet) {
        PartMesh mesh = piece.mesh;
        boolean own = tag != 0;
        if (!own) {
            // (On one that came ready made it's whatever's as thin as a disc is.)
            for (int c = 0; c < 4; c++) {
                if (Math.abs(mesh.corners[i * 12 + c * 3]) > 0.36F) {
                    return;
                }
            }
        }
        if (hot[piece.wheel] == null) {
            hot[piece.wheel] = new Faces[] {new Faces(), new Faces()};
        }
        float[] shines = face.clone();
        for (int c = 0; c < 4; c++) {
            shines[c * 8 + 3] = own ? shines[c * 8 + 3] : 0.5F;
            shines[c * 8 + 4] = own ? sheet.v(mesh.uvs[i * 8 + c * 2 + 1] + com.reiko.cars.brakes.BrakeShapes.hotter(tag)) : 0.5F;
        }
        Faces into = hot[piece.wheel][own ? 0 : 1];
        into.add(shines, slot);
        into.tag(own ? tag : 15);
    }

    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    /** The discs that are hot enough to be seen to be: {@code heat} says how hot each is, in degrees. */
    void renderHeat(com.reiko.cars.brakes.CarBrakes brakes, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, int overlay) {
        onWheels(poseStack, (wheel, turning) -> {
            float glow = wheel < 4 && hot[wheel] != null ? brakes.glow(wheel) : 0.0F;
            Faces faces = glow <= 0.0F ? null : hot[wheel][turning ? 0 : 1];
            if (faces == null || faces.count == 0) {
                return;
            }
            ResourceLocation picture = turning ? texture : WHITE;
            int color = com.reiko.cars.brakes.Disc.color(brakes.heat(wheel));
            write(faces, poseStack.last(), buffers.getBuffer(RenderType.entityTranslucentEmissive(picture)), LightTexture.FULL_BRIGHT, overlay,
                    face -> FastColor.ARGB32.color(Math.round(235.0F * Math.min(1.0F, 0.25F + glow) * com.reiko.cars.brakes.BrakeShapes.shines(faces.tags[face])), color));
            if (glow > 0.3F) {
                // Bright enough to light itself up a second time.
                float more = (glow - 0.3F) * 0.8F;
                write(faces, poseStack.last(), buffers.getBuffer(RenderType.eyes(picture)), LightTexture.FULL_BRIGHT, overlay, face -> {
                    float k = more * com.reiko.cars.brakes.BrakeShapes.shines(faces.tags[face]);
                    return FastColor.ARGB32.color(255, Math.round(FastColor.ARGB32.red(color) * k), Math.round(FastColor.ARGB32.green(color) * k), Math.round(FastColor.ARGB32.blue(color) * k));
                });
            }
        });
    }

    private static boolean isPlate(CustomLook.Finish coat) {
        return coat == CustomLook.Finish.PLATED || coat == CustomLook.Finish.INLAY;
    }

    private static boolean flashes(Piece piece) {
        return piece.fitted != null && piece.fitted.part().stat("emergency") > 0.0F;
    }

    private static boolean isIndoors(Piece piece, int face) {
        return piece.mesh.isIndoors(face) || piece.slot != null && piece.slot.isHome() && piece.slot != PartSlot.AWNING && piece.slot != PartSlot.MENU_BOARD;
    }

    /** What the lamp that {@code piece}'s face {@code face} is part of is drawn with: the rest of the lights, or one or the other lot that flash. */
    private int lamp(Piece piece, int face) {
        if (piece.slot != null && piece.slot.isHome()) {
            return piece.slot == PartSlot.COUNTER || piece.slot == PartSlot.MENU_BOARD ? SHOP : HOME;
        }
        float warns = piece.fitted == null ? 0.0F : piece.fitted.part().stat("warns") + piece.fitted.part().stat("beacons");
        boolean says = piece.slot == PartSlot.CAB_LIGHTS && piece.fitted != null && piece.fitted.part().stat("sign") > 0.0F;
        if (warns <= 0.0F && !says) {
            return PartMesh.LIGHTS;
        }
        float[] corner = new float[3];
        float across = 0.0F;
        float up = 0.0F;
        for (int c = 0; c < 4; c++) {
            layout.corner(piece, face, c, corner);
            across += corner[0] / 4.0F;
            up += corner[1] / 4.0F;
            if (says) {
                sign = sign == null ? new SignText() : sign;
                sign.add(corner);
            }
        }
        if (piece.slot == PartSlot.STOP_ARM) {
            return up > layout.point(piece, 0.0F, 0.0F, 0.0F)[1] ? FLASH : FLASH + 1;
        }
        return says || Math.abs(across) < 1.0F ? PartMesh.LIGHTS : across < 0.0F ? FLASH : FLASH + 1; // (what's in the middle is a sign)
    }

    @Override
    public boolean hasBeacons() {
        return flashes;
    }

    @Override
    public void renderBeacons(boolean first, PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        pass(first ? FLASH : FLASH + 1, poseStack, consumer, light, overlay, -1);
    }

    /** The point a moving piece moves about: its own zero, but for a trailer's gate, which is hinged somewhere along its edge. */
    private float[] hinge(Piece piece, int side) {
        TrailerFrame trailer = layout.trailer;
        if (trailer == null || piece.slot != PartSlot.GATE) {
            return layout.point(piece, 0.0F, 0.0F, 0.0F);
        }
        float foot = trailer.floor - 1.0F;
        return switch (piece.fitted.part().id()) {
            case "gate_doors" -> new float[] {side * (trailer.widthAt(trailer.back) - 1.3F), foot, trailer.back + 0.1F};
            case "gate_ramp_door" -> new float[] {0.0F, foot, trailer.back + 0.1F};
            case "gate_roller" -> new float[] {0.0F, piece.mesh.max[1], trailer.back};
            case "gate_bar" -> new float[] {1.0F - trailer.widthAt(trailer.back), trailer.sill, trailer.tail - 0.6F};
            default -> new float[] {0.0F, trailer.sill, trailer.tail};
        };
    }

    /** The highest point of a piece. */
    private float top(Piece piece) {
        float[] corner = new float[3];
        float top = -Float.MAX_VALUE;
        for (int i = 0; i < piece.mesh.faces * 4; i++) {
            layout.corner(piece, i / 4, i % 4, corner);
            top = Math.max(top, corner[1]);
        }
        return top;
    }

    /**
     * How far what's at {@code at} between the body and the wheels goes with the body: all the way at the top of a spring and at the inner
     * end of an arm, and not at all at the wheel. A hydraulic ram's cylinder is all body, and its rod comes down out of it.
     */
    private float held(Piece piece, float[] at, float top) {
        if (piece.slot.kind == PartKind.EXTRA_AXLE) { // (a beam goes up and down in one piece; it's what's over it that gives)
            float foot = layout.hub(4)[1] + 1.2F;
            return Math.clamp((at[1] - foot) / Math.max(1.0F, top - foot - 0.5F), 0.0F, 1.0F);
        }
        float out = layout.frame.track - 2.4F - Math.abs(at[0]);
        float in = out / (layout.frame.track - 7.2F);
        if (top == Float.MAX_VALUE || out < 0.5F) {
            return Math.clamp(in, 0.0F, 1.0F);
        }
        float over = at[1] - layout.hub(piece.rides == Layout.Rides.REAR_AXLE ? 3 : 1)[1] - 1.0F;
        float up = piece.fitted != null && piece.fitted.part().stat("hops") > 0.0F ? over * 10.0F : over / Math.max(1.0F, top - (at[1] - over) - 0.5F);
        return Math.clamp(Math.max(in, up), 0.0F, 1.0F);
    }

    private void addStand(float[] head, CustomLook.Sheets sheets) {
        PartMesh mesh = CustomLook.stand(frameRust);
        CustomLook.Sheet sheet = sheets.of(mesh, null, false, CustomLook.Finish.PLAIN);
        float[] face = new float[32];
        // As tall as it has to be: only a jack stand's stem stretches, from the ground to the frame; blocks go on down into the ground.
        float tall = frameRust > Rust.CLEAN ? 1000.0F : -mesh.min[1];
        for (int i = 0; i < mesh.faces; i++) {
            for (int c = 0; c < 4; c++) {
                float y = mesh.corners[i * 12 + c * 3 + 1];
                float up = y < -tall * 0.5F ? y + tall : head[1] + y;
                vertex(face, c, head[0] + mesh.corners[i * 12 + c * 3], Math.max(0.0F, up), head[2] + mesh.corners[i * 12 + c * 3 + 2],
                        sheet.u(mesh.uvs[i * 8 + c * 2]), sheet.v(mesh.uvs[i * 8 + c * 2 + 1]), mesh.normals[i * 3], mesh.normals[i * 3 + 1],
                        mesh.normals[i * 3 + 2], false);
            }
            stands.add(face, FRAME);
        }
    }

    /** One corner, from the layout's pixels (y up) to the model's blocks (y down); about its own zero if it's a wheel's. */
    static void vertex(float[] face, int corner, float x, float y, float z, float u, float v, float nx, float ny, float nz, boolean own) {
        int f = corner * 8;
        face[f] = -x / 16.0F;
        face[f + 1] = (own ? 0.0F : 1.5F) - y / 16.0F;
        face[f + 2] = z / 16.0F;
        face[f + 3] = u;
        face[f + 4] = v;
        face[f + 5] = -nx;
        face[f + 6] = -ny;
        face[f + 7] = nz;
    }

    /** Whether what's in {@code slot} is under a shut hood, or under the floor: out of sight from any way off. */
    private static boolean isBuried(Layout layout, PartSlot slot) {
        return layout.frame != null && !layout.frame.bike && switch (slot) {
            case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, RADIATOR, BATTERY, CHARGE_PIPES, INTERCOOLER, BLOW_OFF, CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT, HEADERS, NITROUS_STAGE_1, NITROUS_STAGE_2, NITROUS_STAGE_3, WATER_PUMP, COOLANT_HOSES, OIL_COOLER -> !layout.frame.rearEngine && layout.build.has(PartSlot.HOOD)
                    && !layout.build.has(PartSlot.HOOD, "hood_cutout") && layout.build.has(PartSlot.FRONT_END);
            case TRANSMISSION, DRIVETRAIN, DIFFERENTIAL, FUEL_PUMP, STEERING, SWAY_BARS -> layout.build.has(PartSlot.DOOR_FL)
                    && layout.build.has(PartSlot.SEATS);
            case FUEL_LINES, NITROUS_LINES -> isBuried(layout, PartSlot.INTAKE) && isBuried(layout, PartSlot.FUEL_PUMP);
            default -> false;
        };
    }

    /** Sets it up for one car this frame: its paint and livery, and how much of it can be seen from {@code distance} blocks. */
    void prepare(Build build, int frameColor, @Nullable LiverySkin livery, double distance, boolean onStands) {
        for (PartSlot slot : PartSlot.values()) {
            Fitted home = slot.isInside() ? build.get(com.reiko.cars.gears.Cases.home(slot)) : null; // (null on an Engine Stand, where it's all there is)
            Fitted fitted = home != null ? home.inside().get(slot) : build.get(slot);
            colors[slot.ordinal()] = fitted == null ? Fitted.PRIMER : fitted.rust() > Rust.CLEAN ? Paint.rgb(fitted.color()) : fitted.color(); // (rust has no shine)
        }
        colors[FRAME] = frameRust > Rust.CLEAN ? Paint.rgb(frameColor) : frameColor;
        colors[INLAY] = 0xFFFFFF;
        this.livery = livery;
        this.nearer = distance < BURIED_DISTANCE;
        this.onStands = onStands;
        this.parked = onStands;
        this.near = distance < 48.0;
        this.driven = null;
        this.standing = null;
        this.hangs = null;
        this.rearSteer = 0.0F;
        this.axles = null;
        Arrays.fill(wheelUp, 0.0F);
        for (int wheel = 0; wheel < 4; wheel++) {
            com.reiko.cars.setup.Alignment align = layout.frame == null || motorcycle || com.reiko.cars.wild.Tracks.covers(build, wheel) ? com.reiko.cars.setup.Alignment.FACTORY
                    : com.reiko.cars.setup.Alignment.of(build.get(wheel < 2 ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION));
            boolean left = wheel % 2 == 0;
            leaning[wheel] = (left ? 1.0F : -1.0F) * (float) align.camber(left) * Mth.DEG_TO_RAD;
            turnedIn[wheel] = (left ? 1.0F : -1.0F) * (float) align.toe(left) * Mth.DEG_TO_RAD;
        }
        this.run[0] = this.run[1] = 0.0F;
        this.lampsOn = false;
        move(Moves.STILL);
    }

    /** How far round its tracks have gone, in pixels. (After {@link #prepare}.) */
    void runTracks(float left, float right) {
        run[0] = left;
        run[1] = right;
    }

    /** How its moving pieces are. (After {@link #prepare}.) */
    void move(Moves moves) {
        this.moves = moves;
        open.clear();
    }

    /** Puts {@code pose} where {@code leaf} is this frame; false if that's out of sight. */
    private boolean open(Leaf leaf, PoseStack pose) {
        if (!open.containsKey(leaf)) {
            Matrix4f at = leaf.pose(moves::open);
            open.put(leaf, at == null ? null : TO_BLOCKS.mul(at, new Matrix4f()).mul(TO_PIXELS));
        }
        Matrix4f at = open.get(leaf);
        if (at == null) {
            return false;
        }
        pose.mulPose(at);
        // (That can work the normals out again from the pose, as long as the pose is small: on a screen, where a block's many pixels, no
        // light would fall on them.)
        Matrix3f normals = pose.last().normal();
        normals.scale(1.0F / (float) Math.cbrt(Math.abs(normals.determinant())));
        return true;
    }

    /** Whether lamps on {@code leaf} are out where they can shine. */
    private boolean shows(Leaf leaf) {
        return leaf.what != Leaf.Opens.LIGHT_L && leaf.what != Leaf.Opens.LIGHT_R || moves.open(leaf.what) > 0.25F;
    }

    /** Whether {@code mover} is what lights up of a lamp, rather than something that moves. */
    private static boolean isLamp(Mover mover) {
        return mover.slot == PartSlot.LIGHT_BAR || mover.slot == PartSlot.GADGET_LIGHTS;
    }

    /** Draws the moving pieces: their paint, or the rest of them; or only what's lit up of them. */
    private void drawMovers(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, boolean paint, boolean lit) {
        for (Mover mover : movers) {
            boolean lamp = isLamp(mover);
            if (lamp ? moves.isLit(mover) != lit : lit) {
                continue;
            }
            Faces faces = paint ? mover.paint : mover.rest;
            if (faces.count == 0 || (isPulley(mover.slot) || mover.slot == PartSlot.RADIATOR) && !nearer && isBuried(layout, mover.slot)) {
                continue;
            }
            poseStack.pushPose();
            if (isPulley(mover.slot) && !onEngine(poseStack)) {
                poseStack.popPose();
                continue;
            }
            poseStack.translate(-mover.hinge[0] / 16.0F, 1.5F - mover.hinge[1] / 16.0F, mover.hinge[2] / 16.0F);
            if (moves.pose(mover, poseStack)) {
                if (paint && lit) {
                    write(faces, poseStack.last(), consumer, light, overlay, 0xFF000000 | Fitted.glow(colors[mover.slot.ordinal()]));
                } else if (paint) {
                    paint(faces, shine, poseStack.last(), consumer, light, overlay);
                } else {
                    write(faces, poseStack.last(), consumer, mover.part.stat("lamp") > 0.0F ? LightTexture.FULL_BRIGHT : light, overlay,
                            lamp && !lit ? UNLIT : -1);
                }
            }
            poseStack.popPose();
        }
    }

    /** Sitting as {@code stance} has it: the body's drawn moved already, and the wheels aren't. (After {@link #prepare}.) */
    void sit(Stance stance, com.reiko.cars.offroad.Lean lean, float partialTick) {
        Matrix4f body = stance.body(partialTick);
        standing = null;
        hangs = null;
        if (body != null && layout.frame != null) {
            // From the model's blocks to the layout's pixels, back from where the body's gone, and to the model's again.
            Matrix4f toPixels = new Matrix4f().scale(16.0F).scale(-1.0F, -1.0F, 1.0F).translate(0.0F, -1.501F, 0.0F);
            standing = toPixels.invertAffine(new Matrix4f()).mul(body.invertAffine(new Matrix4f())).mul(toPixels);
            hangs = motorcycle ? hangs(body, toPixels) : null;
            for (int wheel = 0; wheel < 8; wheel++) {
                float hops = wheel < 4 ? stance.wheelUp(wheel, partialTick) : Mth.lerp(along(wheel), stance.wheelUp(wheel % 2, partialTick), stance.wheelUp(2 + wheel % 2, partialTick));
                wheelUp[wheel] = hops / 16.0F + lean.wheel(wheel, partialTick);
            }
        } else if (lean.isLeaning() && layout.frame != null) {
            // Its body's where it's drawn, and its wheels up and down from there.
            standing = new Matrix4f();
            for (int wheel = 0; wheel < 8; wheel++) {
                wheelUp[wheel] = lean.wheel(wheel, partialTick);
            }
        }
    }

    /**
     * On a motorcycle whose body's where {@code body} has it: where what's on its front wheel is for that to be on the ground still, having slid up its fork or down it, and what's
     * on its back one, having gone round the swingarm's pivot. From the body's own place, both of them.
     */
    private Matrix4f[] hangs(Matrix4f body, Matrix4f toPixels) {
        Matrix4f[] out = new Matrix4f[2];
        Matrix4f back = toPixels.invertAffine(new Matrix4f());
        for (int end = 0; end < 2; end++) {
            float[] hub = layout.hub(end * 2);
            float off = hub[1] - body.transformPosition(new Vector3f(hub[0], hub[1], hub[2])).y;
            Matrix4f moved = new Matrix4f();
            if (end == 0) {
                float rake = layout.frame.rake * Mth.DEG_TO_RAD;
                Vector3f up = new Vector3f(0.0F, Mth.cos(rake), Mth.sin(rake));
                float far = off / body.transformDirection(new Vector3f(up)).y;
                moved.translate(up.mul(far));
            } else {
                float[] pivot = layout.pivot();
                float lever = Math.max(4.0F, hub[2] - pivot[1]);
                moved.translate(0.0F, pivot[0], pivot[1]).rotateX(-(float) Math.asin(Mth.clamp(off / lever, -0.6F, 0.6F))).translate(0.0F, -pivot[0], -pivot[1]);
            }
            out[end] = new Matrix4f(back).mul(moved).mul(toPixels);
        }
        return out;
    }

    /** How far back wheel {@code wheel} is, from 0 at its front axle to 1 at its back one. */
    private float along(int wheel) {
        FrameKind frame = layout.frame;
        return Mth.clamp((layout.hub(wheel)[2] - frame.frontAxle) / Math.max(1.0F, frame.rearAxle - frame.frontAxle), 0.0F, 1.0F);
    }

    /** Its wheels go their own ways, as {@code axles} has them, and some may be up off the road. (After {@link #sit} and {@link #steerBehind}.) */
    void go(@Nullable com.reiko.cars.axles.Wheels axles, float partialTick) {
        this.axles = axles;
        this.partial = partialTick;
        for (int wheel = 4; wheel < 8 && axles != null; wheel++) {
            wheelUp[wheel] += axles.up(wheel / 2 - 2, partialTick) * com.reiko.cars.axles.Wheels.LIFTS * layout.frame.rearWheel / 16.0F;
        }
    }

    /** Has its kickstand down, whether or not it's on stands: it isn't being ridden. (After {@link #prepare}.) */
    void park() {
        parked = true;
    }

    /** The lamps in its back are on. (After {@link #prepare}.) */
    void light(boolean lampsOn) {
        this.lampsOn = lampsOn;
    }

    /** How light it is in there: as {@code light} as it is outside, or as light as the lamps make it. */
    private int indoors(int light) {
        return lampsOn ? com.reiko.cars.home.Home.lit(light) : light;
    }

    /** Its back wheels are turned {@code angle} to the left, in radians. (After {@link #prepare}.) */
    void steerBehind(float angle) {
        rearSteer = angle;
    }

    /** Only these wheels turn, for one on a dyno. (After {@link #prepare}.) */
    void turnOnly(boolean[] wheels) {
        driven = wheels;
    }

    @Override
    public void showDetail(boolean near) {
        this.near = near;
    }

    @Override
    public void pose(float roll, float steer) {
        this.roll = rearRoll = roll;
        this.steer = steer;
    }

    @Override
    public void poseRear(float roll) {
        rearRoll = roll;
    }

    @Override
    public void renderPaint(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int paint) {
        pass(PartMesh.BODY, poseStack, consumer, light, overlay, faces -> paints(faces, shine));
        drawMovers(poseStack, consumer, light, overlay, true, false);
    }

    @Override
    public boolean wears(PaintShine.Coat coat, int paint) {
        for (int color : colors) {
            if (PaintShine.wears(color, coat)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void renderWheelCoat(PaintShine.Coat coat, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        boolean any = false;
        for (PartSlot slot : PartSlot.values()) {
            any |= (slot.kind == PartKind.RIM || slot.kind == PartKind.BRAKE || slot.kind == PartKind.ROLLERS) && PaintShine.wears(colors[slot.ordinal()], coat);
        }
        if (any) {
            VertexConsumer consumer = buffers.getBuffer(coat.type);
            wheelShine.sheet(shine);
            onWheels(poseStack, (wheel, turning) -> {
                wheelShine.begin(poseStack.last(), light);
                paint(wheels[wheel][turning ? 0 : 1][0], wheelShine, poseStack.last(), wheelShine.coat(coat, consumer), light, overlay);
            });
            onTracks(poseStack, faces -> {
                if (faces[0].count > 0) {
                    wheelShine.begin(poseStack.last(), light);
                    paint(faces[0], wheelShine, poseStack.last(), wheelShine.coat(coat, consumer), light, overlay);
                }
            });
        }
    }

    /** Something done with each bit of a track: its paint, and the rest of it. */
    private interface OnTrack {
        void draw(Faces[] faces);
    }

    /** Goes over all there is of the tracks, with {@code poseStack} where each bit of them is. */
    private void onTracks(PoseStack poseStack, OnTrack draw) {
        for (int side = 0; side < 2; side++) {
            Track track = tracks[side];
            if (track == null) {
                continue;
            }
            poseStack.pushPose();
            if (standing != null) {
                poseStack.mulPose(standing);
            }
            draw.draw(track.holder);
            for (Roller roller : track.rollers) {
                poseStack.pushPose();
                poseStack.translate(-roller.x / 16.0F, 1.5F - roller.y / 16.0F, roller.z / 16.0F);
                poseStack.mulPose(Axis.XP.rotation(run[side] / roller.radius));
                draw.draw(roller.faces);
                poseStack.popPose();
            }
            if (track.belt) {
                Tracks.Loop loop = track.loop;
                float x = (side == 0 ? loop.x : -loop.x) / 16.0F;
                for (int i = 0; i < loop.links; i++) {
                    Tracks.Link at = loop.at(run[side] + i * loop.length / loop.links);
                    poseStack.pushPose();
                    poseStack.translate(x, 1.5F - at.y() / 16.0F, at.z() / 16.0F);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-at.tilt()));
                    draw.draw(track.link);
                    poseStack.popPose();
                }
            }
            poseStack.popPose();
        }
    }

    /** Something done once at each wheel's hub, first as it steers and then as it rolls. */
    private interface AtWheel {
        void draw(int wheel, boolean turning);
    }

    private void onWheels(PoseStack poseStack, AtWheel draw) {
        for (int wheel = 0; wheel < (layout.frame != null ? layout.hasExtraAxles() ? 8 : 4 : layout.trailer != null ? layout.trailer.axles.length * 2 : 0); wheel++) {
            if (wheel >= 4 && layout.frame != null && Float.isNaN(layout.extraAxle(wheel / 2 - 2))) {
                continue;
            }
            float[] hub = layout.hub(wheel);
            tuck(wheel, hub, poseStack.last());
            poseStack.pushPose();
            if (wheel < 2 && motorcycle) {
                turn(poseStack);
            }
            if (hangs != null) {
                poseStack.mulPose(hangs[wheel < 2 ? 0 : 1]);
            } else if (standing != null) {
                poseStack.mulPose(standing);
            }
            poseStack.translate(0.0F, -wheelUp[wheel], 0.0F);
            poseStack.translate(-hub[0] / 16.0F, 1.5F - hub[1] / 16.0F, hub[2] / 16.0F);
            if (axles != null) {
                poseStack.mulPose(Axis.YP.rotation(-axles.turn(wheel, steer, rearSteer, partial)));
            } else if (wheel < 2 && layout.frame != null && !motorcycle && !Tracks.covers(layout.build, wheel)) {
                poseStack.mulPose(Axis.YP.rotation(-steer));
            } else if (rearSteer != 0.0F && (wheel == 2 || wheel == 3) && layout.frame != null) {
                poseStack.mulPose(Axis.YP.rotation(-rearSteer));
            }
            if (wheel < 4 && (leaning[wheel] != 0.0F || turnedIn[wheel] != 0.0F)) {
                poseStack.mulPose(Axis.YP.rotation(turnedIn[wheel]));
                // (About a point over its hub: its top goes in under the fender, and its foot comes out a good deal further.)
                float over = 0.5F / 16.0F * (wheel < 2 ? layout.frame.radius : layout.frame.rearRadius);
                poseStack.translate(0.0F, -over, 0.0F);
                poseStack.mulPose(Axis.ZP.rotation(leaning[wheel]));
                poseStack.translate(0.0F, over, 0.0F);
            }
            draw.draw(wheel, false);
            if (driven == null || wheel < driven.length && driven[wheel]) {
                float rolls = wheel < 2 || layout.frame == null ? roll : rearRoll;
                poseStack.mulPose(Axis.XP.rotation(axles == null ? rolls : axles.roll(wheel, rolls, partial)));
            }
            draw.draw(wheel, true);
            poseStack.popPose();
        }
        tucked = false;
    }

    @Nullable
    @Override
    public float[] hub(int wheel) {
        return layout.hub(wheel);
    }

    /** (Only the tire: a wheel can stick out of it, or be sunk well into it.) */
    @Nullable
    @Override
    public float[] tire(int wheel) {
        for (Piece piece : layout.pieces) {
            if (piece.wheel == wheel && piece.slot != null && piece.slot.kind == PartKind.TIRE) {
                float half = Math.max(piece.mesh.max[0], -piece.mesh.min[0]) / 16.0F;
                return new float[] {piece.mesh.max[1] / 16.0F, -half, half};
            }
        }
        return null;
    }

    @Override
    public void atHubs(PoseStack poseStack, boolean level, AtHub draw) {
        onWheels(poseStack, (wheel, turning) -> {
            if (turning != level) {
                draw.draw(wheel, -Math.signum(layout.hub(wheel)[0]));
            }
        });
    }

    @Override
    public void renderLivery(PoseStack poseStack, Function<ResourceLocation, VertexConsumer> textured, int light, int overlay) {
        if (livery != null) {
            VertexConsumer consumer = textured.apply(livery.texture);
            write(livery.faces[ALWAYS], poseStack.last(), consumer, light, overlay, -1);
            if (near) {
                write(livery.faces[DETAIL], poseStack.last(), consumer, light, overlay, -1);
            }
            livery.leaves.forEach((leaf, faces) -> {
                poseStack.pushPose();
                if (open(leaf, poseStack)) {
                    write(faces[ALWAYS], poseStack.last(), consumer, light, overlay, -1);
                    if (near) {
                        write(faces[DETAIL], poseStack.last(), consumer, light, overlay, -1);
                    }
                }
                poseStack.popPose();
            });
            if (fork != null) {
                poseStack.pushPose();
                turn(poseStack);
                write(livery.turning, poseStack.last(), consumer, light, overlay, -1);
                if (hangs != null) {
                    poseStack.mulPose(hangs[0]);
                }
                write(livery.low, poseStack.last(), consumer, light, overlay, -1);
                poseStack.popPose();
            }
        }
    }

    @Override
    public void onGroups(Iterable<com.reiko.cars.client.wrap.WrapMap.Group> groups, PoseStack poseStack, java.util.function.Consumer<com.reiko.cars.client.wrap.WrapMap.Group> draw) {
        for (com.reiko.cars.client.wrap.WrapMap.Group group : groups) {
            if (group.detail() && !near) {
                continue;
            }
            poseStack.pushPose();
            if (group.on() == com.reiko.cars.client.wrap.WrapMap.BARS || group.on() == com.reiko.cars.client.wrap.WrapMap.LOW) {
                turn(poseStack);
                if (hangs != null && group.on() == com.reiko.cars.client.wrap.WrapMap.LOW) {
                    poseStack.mulPose(hangs[0]);
                }
            }
            if (!(group.on() instanceof Leaf leaf) || open(leaf, poseStack)) {
                draw.accept(group);
            }
            poseStack.popPose();
        }
    }

    @Override
    public void renderBody(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        pass(PartMesh.BODY, poseStack, consumer, light, overlay, color);
    }

    @Override
    public void renderTrim(PoseStack poseStack, VertexConsumer consumer, VertexConsumer wheelConsumer, int light, int overlay) {
        pass(PartMesh.TRIM, poseStack, consumer, light, overlay, -1);
        pass(ROOM, poseStack, consumer, indoors(light), overlay, -1);
        if (wheelConsumer != CarWreck.SINK) {
            drawMovers(poseStack, wheelConsumer, light, overlay, false, false);
            drawBelt(poseStack, wheelConsumer, light, overlay);
        }
        onWheels(poseStack, (wheel, turning) -> {
            Faces[] faces = wheels[wheel][turning ? 0 : 1];
            wheelShine.begin(poseStack.last(), light);
            paint(faces[0], wheelShine, poseStack.last(), wheelShine.paint(wheelConsumer), light, overlay);
            write(faces[1], poseStack.last(), wheelConsumer, light, overlay, -1);
        });
        if (wheelConsumer != CarWreck.SINK) {
            onTracks(poseStack, faces -> {
                if (faces[0].count > 0) {
                    wheelShine.begin(poseStack.last(), light);
                    paint(faces[0], wheelShine, poseStack.last(), wheelShine.paint(wheelConsumer), light, overlay);
                }
                write(faces[1], poseStack.last(), wheelConsumer, light, overlay, -1);
                if (faces.length > 2 && near) {
                    write(faces[2], poseStack.last(), wheelConsumer, light, overlay, -1);
                }
            });
        }
        if (onStands) {
            write(stands, poseStack.last(), wheelConsumer, light, overlay, -1);
        }
    }

    /** Whether the wheel being drawn is up inside the body, let down over it: where its skin is over it, in the model's blocks, and how to get there and back. */
    private boolean tucked;
    private float skin;
    private final Matrix4f toBody = new Matrix4f();
    private final Matrix4f fromBody = new Matrix4f();

    /** Before drawing wheel {@code wheel}: if the body's let down far enough for its tire to come through the top, it's flattened under it instead. */
    private void tuck(int wheel, float[] hub, PoseStack.Pose body) {
        tucked = false;
        if (motorcycle || standing == null && wheelUp[wheel] == 0.0F && (wheel >= 4 || leaning[wheel] == 0.0F)) { // (one that leans has its top further in, too)
            return;
        }
        float top = 1.5F - layout.skin(wheel, hub[2]) / 16.0F;
        // (The model's y is down.)
        Vector3f tread = new Vector3f(-hub[0] / 16.0F, 1.5F - hub[1] * 2.0F / 16.0F - wheelUp[wheel], hub[2] / 16.0F);
        if (standing != null) {
            standing.transformPosition(tread);
        }
        if (tread.y < top) {
            tucked = true;
            skin = top;
            fromBody.set(body.pose());
            fromBody.invertAffine(toBody);
        }
    }

    @Override
    public void renderTrimOnly(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        pass(PartMesh.TRIM, poseStack, consumer, light, overlay, color);
        pass(ROOM, poseStack, consumer, light, overlay, color);
    }

    @Override
    public void renderLights(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        pass(PartMesh.LIGHTS, poseStack, consumer, light, overlay, color);
    }

    @Override
    public void renderSignal(boolean left, PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        pass(left ? PartMesh.SIGNAL_LEFT : PartMesh.SIGNAL_RIGHT, poseStack, consumer, light, overlay, -1);
    }

    @Override
    public void renderGlow(CarEntity car, float partialTick, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, int light, int overlay) {
        if (movers.stream().anyMatch(mover -> isLamp(mover) && moves.isLit(mover))) {
            VertexConsumer lamps = buffers.getBuffer(RenderType.entityTranslucentEmissive(texture));
            drawMovers(poseStack, lamps, LightTexture.FULL_BRIGHT, overlay, false, true);
            drawMovers(poseStack, lamps, LightTexture.FULL_BRIGHT, overlay, true, true);
        }
        if (layout.frame != null && !layout.frame.bike && near && car instanceof CustomCar custom && custom.brakes().hottest() > com.reiko.cars.brakes.Disc.GLOWS) {
            renderHeat(custom.brakes(), poseStack, buffers, texture, overlay);
        }
        if (sign != null && near) {
            String says = ((CustomCar) car).signText();
            if (says != null && !says.isBlank()) {
                sign.draw(says, car.isEngineRunning(), poseStack, buffers, light);
            }
        }
        if (litUp && near) {
            float bright = com.reiko.cars.client.Boom.light((CustomCar) car, partialTick);
            renderSound(bright, poseStack, buffers.getBuffer(bright > 0.0F ? RenderType.entityTranslucentEmissive(texture) : RenderType.entityCutoutNoCull(texture)),
                    bright > 0.0F ? LightTexture.FULL_BRIGHT : light, overlay);
        }
        if (whip) { // (which is there to be seen from far off)
            boolean on = car.isEngineRunning();
            int color = Fitted.glow(layout.build.get(PartSlot.SPOILER).color());
            pass(WHIP, poseStack, buffers.getBuffer(on ? RenderType.entityTranslucentEmissive(texture) : RenderType.entityCutoutNoCull(texture)),
                    on ? LightTexture.FULL_BRIGHT : light, overlay, on ? FastColor.ARGB32.opaque(color) : UNLIT_LAMP);
        }
        if (floods) {
            boolean on = ((CustomCar) car).workshop().isLit();
            pass(FLOODS, poseStack, buffers.getBuffer(on ? RenderType.entityTranslucentEmissive(texture) : RenderType.entityCutoutNoCull(texture)),
                    on ? LightTexture.FULL_BRIGHT : light, overlay, on ? -1 : UNLIT_LAMP);
        }
        if (homely && near) {
            com.reiko.cars.home.Home home = ((CustomCar) car).home();
            boolean open = home.isServing();
            for (int lamps = SHOP; lamps <= HOME; lamps++) {
                boolean on = lamps == SHOP ? open : home.isLit();
                pass(lamps, poseStack, buffers.getBuffer(on ? RenderType.entityTranslucentEmissive(texture) : RenderType.entityCutoutNoCull(texture)),
                        on ? LightTexture.FULL_BRIGHT : light, overlay, on ? -1 : UNLIT_LAMP);
            }
        }
        Cabin cabin = nearer && !needles.isEmpty() ? Cabin.of((CustomCar) car, partialTick) : null;
        if (cabin != null) {
            needles.draw(poseStack.last(), buffers, cabin, light, overlay);
        }
        if (layout.build.has(PartSlot.UNDERGLOW) && near) {
            boolean on = ((CustomCar) car).isGlowing();
            renderGlow(on ? Underglow.of((CustomCar) car, partialTick) : null, poseStack,
                    buffers.getBuffer(on ? RenderType.entityTranslucentEmissive(texture) : RenderType.entityCutoutNoCull(texture)),
                    on ? LightTexture.FULL_BRIGHT : light, overlay);
        }
    }

    /**
     * What lights up in its sound system, each in its part's own light: as bright as {@code bright} says, 0 to 1, or if that's 0, switched
     * off.
     */
    void renderSound(float bright, PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        pass(SOUND, poseStack, consumer, light, overlay, faces -> face -> {
            PartSlot slot = PartSlot.values()[faces.paint[face]];
            Fitted fitted = layout.build.get(slot);
            int color = fitted != null && fitted.part().isLight() ? Fitted.glow(colors[slot.ordinal()]) : 0xFFFFFF;
            float k = bright > 0.0F ? bright : 0.42F;
            return FastColor.ARGB32.color((int) (FastColor.ARGB32.red(color) * k), (int) (FastColor.ARGB32.green(color) * k), (int) (FastColor.ARGB32.blue(color) * k));
        });
    }

    @Override
    public void renderLamps(CarEntity car, float partialTick, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, com.reiko.cars.client.CarGlass glass,
            java.util.function.UnaryOperator<VertexConsumer> off, java.util.function.UnaryOperator<VertexConsumer> lit, int light, int overlay) {
        if (ownLamps) {
            renderLamps(com.reiko.cars.client.glass.LampClock.of((CustomCar) car, partialTick), poseStack, buffers, texture, glass, off, consumer -> com.reiko.cars.client.glass.Shining.out(lit.apply(consumer)), light, overlay);
        }
    }

    /** The lamps in lights of somebody's own: how they look switched off, over that how bright each one is just now, and then the glass in front. */
    void renderLamps(com.reiko.cars.glass.LampState now, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, com.reiko.cars.client.CarGlass glass,
            java.util.function.UnaryOperator<VertexConsumer> off, java.util.function.UnaryOperator<VertexConsumer> lit, int light, int overlay) {
        if (!ownLamps) {
            return;
        }
        RenderType solid = RenderType.entityCutoutNoCull(texture);
        pass(LAMPS, poseStack, off.apply(buffers.getBuffer(solid)), light, overlay, faces -> face -> 0xFF000000 | design(faces.paint[face]).dull(faces.tags[face]));
        pass(LAMPS, poseStack, lit.apply(buffers.getBuffer(RenderType.entityTranslucentEmissive(texture))), LightTexture.FULL_BRIGHT, overlay,
                faces -> face -> com.reiko.cars.client.glass.LampClock.shine(design(faces.paint[face]), faces.tags[face], now));
        glass.draw(buffers, solid, consumer -> pass(LENS, poseStack, off.apply(consumer), light, overlay, -1));
    }

    /** What the lights in the {@code slot}th slot were drawn up as. */
    private com.reiko.cars.glass.LampDesign design(int slot) {
        CustomPart part = layout.build.part(PartSlot.values()[slot]);
        return part != null && part.design() instanceof com.reiko.cars.glass.LampDesign own ? own : com.reiko.cars.glass.LampDesign.plain(false);
    }

    /** The lamps on it that flash. */
    List<Flashers.Lamp> lamps() {
        return lamps;
    }

    @Override
    public void renderFlashers(CarEntity car, float partialTick, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture,
            java.util.function.UnaryOperator<VertexConsumer> bent, int light, int overlay) {
        if (!lamps.isEmpty()) {
            renderFlashers(Flashers.of((CustomCar) car, partialTick), poseStack, buffers, texture, bent, light, overlay);
        }
    }

    /** What flashes: its glass, in its color, and over that how bright it is just now. */
    void renderFlashers(Flashers flashers, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, java.util.function.UnaryOperator<VertexConsumer> bent,
            int light, int overlay) {
        pass(BEACON, poseStack, bent.apply(buffers.getBuffer(RenderType.entityCutoutNoCull(texture))), light, overlay, faces -> face -> {
            int color = flashers.color(PartSlot.values()[faces.paint[face]], faces.at[face * 32] * -1.0F);
            return FastColor.ARGB32.color(52 + FastColor.ARGB32.red(color) / 3, 52 + FastColor.ARGB32.green(color) / 3, 52 + FastColor.ARGB32.blue(color) / 3);
        });
        if (flashers.isOn()) {
            pass(BEACON, poseStack, bent.apply(buffers.getBuffer(RenderType.entityTranslucentEmissive(texture))), LightTexture.FULL_BRIGHT, overlay, faces -> face -> {
                int f = face * 32;
                PartSlot slot = PartSlot.values()[faces.paint[face]];
                float x = (faces.at[f] + faces.at[f + 16]) * -8.0F;
                float bright = flashers.bright(slot, x, -faces.at[f + 5], faces.at[f + 7]);
                int color = flashers.color(slot, x);
                float white = 0.22F * bright;
                return FastColor.ARGB32.color((int) (255.0F * bright), (int) Mth.lerp(white, FastColor.ARGB32.red(color), 255.0F),
                        (int) Mth.lerp(white, FastColor.ARGB32.green(color), 255.0F), (int) Mth.lerp(white, FastColor.ARGB32.blue(color), 255.0F));
            });
        }
    }

    /** Its gauges, for a picture of it. */
    void renderNeedles(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (!needles.isEmpty()) {
            needles.draw(poseStack.last(), buffers, Needles.Reading.STILL, light, overlay);
        }
    }

    /** Whether there's anything in it that {@link #renderSound} draws. */
    boolean isLitUp() {
        return litUp;
    }

    /** The underglow's own lamps: each face the color {@code glow} has there, or if that's null, off. */
    void renderGlow(@Nullable Underglow glow, PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        for (Faces faces : body[PartMesh.GLOW]) {
            // (Asked halfway between two opposite corners, back in the layout's pixels.)
            write(faces, poseStack.last(), consumer, light, overlay, face -> 0xFF000000 | (glow == null ? OFF
                    : glow.lamp(-(faces.at[face * 32] + faces.at[face * 32 + 16]) * 8.0F, (faces.at[face * 32 + 2] + faces.at[face * 32 + 18]) * 8.0F)));
        }
    }

    @Override
    public float frontSign() {
        return -1.0F;
    }

    @Override
    public float leftSign() {
        return 1.0F;
    }

    /** How much further than the front wheels an off-road toy's steering wheel turns; its bars go as far as they do. */
    private static final float QUICK = 2.6F;

    /** Turns {@code pose} as far as the bars are, about the line a motorcycle's fork turns on, or a toy's steering column. */
    private void turn(PoseStack pose) {
        float[] neck = layout.neck();
        float rake = layout.frame.rake * Mth.DEG_TO_RAD;
        float x = -neck[2] / 16.0F;
        float y = 1.5F - neck[0] / 16.0F;
        float z = neck[1] / 16.0F;
        pose.translate(x, y, z);
        pose.mulPose(new Quaternionf().rotationAxis(toy && !layout.frame.toy.isAstride() ? steer * QUICK : steer, 0.0F, -Mth.cos(rake), Mth.sin(rake)));
        pose.translate(-x, -y, -z);
    }

    private void pass(int bone, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        pass(bone, poseStack, consumer, light, overlay, faces -> face -> color);
    }

    /** Draws what doesn't roll, as much of it as can be seen from here; {@code colors} has each face's color, for any list of them. */
    private void pass(int bone, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, Function<Faces, IntUnaryOperator> colors) {
        pass(body[bone], poseStack, consumer, light, overlay, colors);
        for (Map.Entry<Leaf, Faces[][]> leaf : leaves.entrySet()) {
            Faces[] on = leaf.getValue()[bone];
            if (on[ALWAYS].count + on[DETAIL].count + on[BURIED].count > 0 && (bone != PartMesh.LIGHTS || shows(leaf.getKey()))) {
                poseStack.pushPose();
                if (open(leaf.getKey(), poseStack)) {
                    CarWreck.standsClear = leaf.getKey().what == Leaf.Opens.TENT;
                    pass(on, poseStack, consumer, light, overlay, colors);
                    CarWreck.standsClear = false;
                }
                poseStack.popPose();
            }
        }
        for (int how = ALWAYS; how <= BURIED; how++) {
            if (isSeen(how)) {
                Faces hung = between[bone][how];
                stretch(hung, poseStack.last(), consumer, light, overlay, colors.apply(hung));
            }
        }
        if (fork != null) {
            poseStack.pushPose();
            turn(poseStack);
            pass(fork[bone], poseStack, consumer, light, overlay, colors);
            for (int how = ALWAYS; legs != null && how <= BURIED; how++) {
                if (isSeen(how)) {
                    stretch(legs[bone][how], poseStack.last(), consumer, light, overlay, colors.apply(legs[bone][how]));
                }
            }
            poseStack.popPose();
        }
        if (prop != null) {
            poseStack.pushPose();
            if (!parked) {
                poseStack.translate(0.0F, 1.5F - hinge[1] / 16.0F, hinge[2] / 16.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(80.0F));
                poseStack.translate(0.0F, hinge[1] / 16.0F - 1.5F, -hinge[2] / 16.0F);
            }
            pass(prop[bone], poseStack, consumer, light, overlay, colors);
            poseStack.popPose();
        }
    }

    private void pass(Faces[] bone, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, Function<Faces, IntUnaryOperator> colors) {
        for (int how = ALWAYS; how <= BURIED; how++) {
            if (isSeen(how)) {
                write(bone[how], poseStack.last(), consumer, light, overlay, colors.apply(bone[how]));
            }
        }
    }

    /** Whether what's drawn {@code how} is, from this far off. */
    private boolean isSeen(int how) {
        return how == ALWAYS || (how == DETAIL ? near : nearer);
    }

    /** The suspension: stretched, or squashed, from the wheels to wherever the body is. */
    private void stretch(Faces faces, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, IntUnaryOperator colors) {
        if (standing == null && (axles == null || Math.max(wheelUp[4], wheelUp[6]) == 0.0F) || faces.count == 0) {
            write(faces, pose, consumer, light, overlay, colors);
            return;
        }
        Vector3f point = new Vector3f();
        Vector3f stays = new Vector3f();
        Vector3f normal = new Vector3f();
        float[] at = faces.at;
        for (int face = 0; face < faces.count; face++) {
            int argb = colors.applyAsInt(face);
            int f = face * 32;
            pose.normal().transform(at[f + 5], at[f + 6], at[f + 7], normal);
            for (int corner = 0; corner < 4; corner++, f += 8) {
                int near = faces.near[face];
                // (A toy's axles go all the way across, and so do the arms they're on: what's in the middle goes with both its wheels.)
                float up = near >= 4 ? Mth.lerp(Mth.clamp(0.5F - at[f] * 8.0F / layout.frame.rearTrack, 0.0F, 1.0F), wheelUp[near & 6], wheelUp[near | 1]) : toy ? Mth.lerp(Mth.clamp(0.5F - at[f] * 8.0F / layout.frame.track, 0.0F, 1.0F), wheelUp[near & 2], wheelUp[near | 1]) : wheelUp[near];
                stays.set(at[f], at[f + 1] - up, at[f + 2]);
                if (hangs != null) {
                    hangs[near < 2 ? 0 : 1].transformPosition(stays);
                } else if (standing != null) {
                    standing.transformPosition(stays);
                }
                pose.pose().transformPosition(stays.lerp(point.set(at[f], at[f + 1], at[f + 2]), faces.held[face * 4 + corner]), point);
                consumer.addVertex(point.x, point.y, point.z, argb, at[f + 3], at[f + 4], overlay, light, normal.x, normal.y, normal.z);
            }
        }
    }

    /** Writes {@code faces} out, each in its own part's paint, which {@code shine} (that {@code consumer} goes by way of) makes look as it should. */
    private void paint(Faces faces, PaintShine shine, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay) {
        write(faces, pose, consumer, light, overlay, paints(faces, shine));
    }

    /** Each of {@code faces}' own part's paint, as {@code shine} has it. */
    private IntUnaryOperator paints(Faces faces, PaintShine shine) {
        return face -> {
            shine.use(colors[faces.paint[face]]);
            return 0xFF000000 | colors[faces.paint[face]];
        };
    }

    /** Writes {@code faces} out, all in {@code color}. */
    private void write(Faces faces, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
        write(faces, pose, consumer, light, overlay, face -> color);
    }

    /** The same, each face in the color {@code colors} has for it. */
    private void write(Faces faces, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, IntUnaryOperator colors) {
        Matrix4f matrix = pose.pose();
        Matrix3f normals = pose.normal();
        Vector3f point = new Vector3f();
        Vector3f normal = new Vector3f();
        float[] at = faces.at;
        for (int face = 0; face < faces.count; face++) {
            int argb = colors.applyAsInt(face);
            int f = face * 32;
            normals.transform(at[f + 5], at[f + 6], at[f + 7], normal);
            for (int corner = 0; corner < 4; corner++, f += 8) {
                matrix.transformPosition(at[f], at[f + 1], at[f + 2], point);
                if (tucked) {
                    toBody.transformPosition(point);
                    point.y = Math.max(point.y, skin);
                    fromBody.transformPosition(point);
                }
                consumer.addVertex(point.x, point.y, point.z, argb, at[f + 3], at[f + 4], overlay, light, normal.x, normal.y, normal.z);
            }
        }
    }

    /** Whether {@code kind} is drawn on the wheels, which roll and steer. */
    static boolean isWheel(PartKind kind) {
        return kind == PartKind.BRAKE || kind == PartKind.RIM || kind == PartKind.TIRE;
    }
}
