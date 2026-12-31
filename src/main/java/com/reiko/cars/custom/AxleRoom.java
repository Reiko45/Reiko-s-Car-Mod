package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.wild.Tracks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Where there's room under a frame for more axles than the two it comes with: anywhere along it that their wheels clear the ones it has, the
 * doors that have to open past them, and its ends. A frame that's been made longer has more of that, whether somebody cut it in two
 * and let a piece in, or drew it long in the first place; and most, as they come, have none.
 *
 * <p>An axle goes on wherever it's held up to the frame, or as near to there as it can: how far that is behind the back one, in pixels, is its
 * {@link Fitted#setting}, with 0 for whichever place is best. All of this goes by the frame's own pixels, before its suspension lifts it.
 */
public final class AxleRoom {
    /** How many more axles than two there can be. */
    public static final int MOST = 2;
    /** How far apart two tires have to be, and a tire from an end of the frame. */
    private static final float APART = 1.0F;
    private static final float END = 0.6F;
    /** Half how wide a tire is, against how tall it is, at the most; and what's left between it and the body on its inside. */
    private static final float FAT = 0.33F;
    private static final float INSIDE = 0.5F;
    private static final Map<FrameKind, AxleRoom> KNOWN = Collections.synchronizedMap(new WeakHashMap<>());

    /** The stretches of the frame the middle of an axle can be in, {from, to}, front to back. */
    final List<float[]> free;
    /** How far apart the middles of two of them have to be. */
    final float apart;
    /** How near the middle of the car its wheels, and the wells they're in, come. */
    final float inside;
    /** The arch over one: how high its middle is (as the frame's drawn), and how big it is round; or 0 if its wheels are out past the body. */
    final float middle;
    final float arch;
    /** How many there's room for. */
    public final int most;
    /** How much longer it'd have to be for one more than each number of them; -1 for what nobody's asked yet. */
    private final int[] longer = {-1, -1};

    private AxleRoom(FrameKind frame) {
        float wheel = frame.rearWheel;
        List<Place> rims = frame.places(PartSlot.TIRE_RL.id());
        float in = Float.MAX_VALUE;
        for (Place place : rims) {
            in = Math.min(in, Math.abs(place.x()));
        }
        this.inside = in - wheel * FAT - INSIDE;
        this.apart = 2.0F * wheel + APART;
        this.middle = frame.rearRadius;
        boolean outside = inside >= frame.width - 1.0F;
        FrameKind behind = frame.bodywork == null ? frame : frame.bodywork.rear;
        boolean bare = (behind.shell == null ? behind : behind.shell.tail).arches[3] != 0.0F;
        this.arch = outside || bare ? 0.0F : behind.shell != null ? behind.shell.rearArch : behind.arches[2];
        float half = Math.max(wheel, arch);
        List<float[]> taken = new ArrayList<>();
        frame.places(PartSlot.RIM_FL.id()).forEach(place -> taken.add(around(place.z(), frame.frontWheel + wheel + APART)));
        frame.places(PartSlot.RIM_RL.id()).forEach(place -> taken.add(around(place.z(), apart)));
        if (!outside) {
            for (float[] door : doors(frame, middle + half)) {
                taken.add(new float[] {door[0] - half - 0.2F, door[1] + half + 0.2F});
            }
        }
        this.free = free(frame.nose + half + END, frame.tail - half - END, taken);
        // (As many as go in from the back.)
        int count = 0;
        float last = Float.MAX_VALUE;
        for (int i = free.size() - 1; i >= 0; i--) {
            float at = Math.min(free.get(i)[1], last);
            while (count < MOST && at >= free.get(i)[0]) {
                count++;
                last = at - apart;
                at = last;
            }
        }
        this.most = count;
    }

    private static float[] around(float z, float by) {
        return new float[] {z - by, z + by};
    }

    private static List<float[]> free(float from, float to, List<float[]> taken) {
        List<float[]> out = new ArrayList<>();
        taken.sort((a, b) -> Float.compare(a[0], b[0]));
        for (float[] not : taken) {
            if (not[0] >= from && from <= to) {
                out.add(new float[] {from, Math.min(not[0], to)});
            }
            from = Math.max(from, not[1]);
        }
        if (from <= to) {
            out.add(new float[] {from, to});
        }
        return List.copyOf(out);
    }

    /** Whether more axles ever go on {@code frame}, however long it is: a car's, that's in one piece and has two wheels at the back. */
    public static boolean suits(FrameKind frame) {
        return !frame.bike && !frame.farm && !frame.bare && !frame.single && !frame.isHalf();
    }

    public static AxleRoom of(FrameKind frame) {
        AxleRoom room = KNOWN.get(frame);
        if (room == null) {
            room = new AxleRoom(frame);
            KNOWN.put(frame, room);
        }
        return room;
    }

    /** How far along the frame each door that opens reaches, of what's lower than {@code low}: a wheel can't have its arch in one of those. */
    private static List<float[]> doors(FrameKind frame, float low) {
        Build build = Build.EMPTY.withWork(new Metalwork(frame.form, 0L, 0L, ""));
        for (PartSlot slot : PartSlot.DOORS) {
            if (frame.has(slot)) {
                for (CustomPart part : CustomParts.ALL) {
                    if (part.kind() == PartKind.DOOR && frame.takes(slot, part)) {
                        build = build.with(slot, Fitted.tight(part));
                        break;
                    }
                }
            }
        }
        Layout layout = Layout.of(frame.uncut(), build);
        List<float[]> out = new ArrayList<>();
        for (PartSlot slot : PartSlot.DOORS) {
            float[] door = {Float.MAX_VALUE, -Float.MAX_VALUE};
            for (Piece piece : layout.pieces) {
                for (int face = 0; piece.slot == slot && face < piece.mesh.faces; face++) {
                    if (layout.leaf(piece, face) == null) {
                        continue;
                    }
                    float bottom = Float.MAX_VALUE;
                    float[][] at = new float[4][];
                    for (int c = 0; c < 4; c++) {
                        int i = face * 12 + c * 3;
                        at[c] = piece.raw(piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2]);
                        bottom = Math.min(bottom, at[c][1]);
                    }
                    if (bottom < low) {
                        for (float[] corner : at) {
                            door[0] = Math.min(door[0], corner[2]);
                            door[1] = Math.max(door[1], corner[2]);
                        }
                    }
                }
            }
            if (door[0] < door[1]) {
                out.add(door);
            }
        }
        return out;
    }

    /** Whether its wheels are under the body, and want arches in it. */
    public boolean hasArches() {
        return arch > 0.0F;
    }

    /** The nearest place to {@code z} for the middle of an axle, clear of another at {@code other} (NaN for none); NaN if there's none. */
    private float nearest(float z, float other) {
        float best = Float.NaN;
        for (float[] stretch : free) {
            for (int way = Float.isNaN(other) ? 0 : -1; way <= 1; way += 2) {
                float from = way == 1 ? Math.max(stretch[0], other + apart) : stretch[0];
                float to = way == -1 ? Math.min(stretch[1], other - apart) : stretch[1];
                if (from <= to) {
                    float at = Math.clamp(z, from, to);
                    if (Float.isNaN(best) || Math.abs(at - z) < Math.abs(best - z)) {
                        best = at;
                    }
                }
                if (way == 0) {
                    break;
                }
            }
        }
        return best;
    }

    /** Where {@code axle} would rather be: up behind the front wheels, if it steers, and otherwise as near as can be to the back ones. */
    private float best(FrameKind frame, CustomPart axle, float other) {
        if (axle.stat("steers") > 0.0F && axle.stat("trails") <= 0.0F) {
            return nearest(frame.frontAxle, other);
        }
        float best = Float.NaN;
        for (Place wheel : frame.places(PartSlot.RIM_RL.id())) {
            float at = nearest(wheel.z() - 0.01F, other); // (ahead of them, if it's all the same)
            if (Float.isNaN(best) || Math.abs(at - wheel.z()) < off(frame, best)) {
                best = at;
            }
        }
        return best;
    }

    private static float off(FrameKind frame, float z) {
        float least = Float.MAX_VALUE;
        for (Place wheel : frame.places(PartSlot.RIM_RL.id())) {
            least = Math.min(least, Math.abs(z - wheel.z()));
        }
        return least;
    }

    /**
     * How far back the middle of each of its extra axles is, as {@code build} has them: NaN for one that isn't there, or that there's no room for (on
     * a frame that's been cut shorter since it went on).
     */
    public static float[] places(FrameKind frame, Build build) {
        float[] out = new float[MOST];
        Arrays.fill(out, Float.NaN);
        if (!build.has(PartSlot.EXTRA_AXLE_1) && !build.has(PartSlot.EXTRA_AXLE_2) || !suits(frame)) {
            return out;
        }
        AxleRoom room = of(frame);
        float other = Float.NaN;
        // (What's been put somewhere stays there, and the other makes do.)
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < MOST; i++) {
                Fitted axle = build.get(PartSlot.EXTRA_AXLES.get(i));
                if (axle != null && axle.setting() == 0 == (pass == 1)) {
                    out[i] = axle.setting() == 0 ? room.best(frame, axle.part(), other) : room.nearest(frame.rearAxle + axle.setting(), other);
                    other = out[i];
                }
            }
        }
        return out;
    }

    /** What to set {@code axle} to, for it to go where somebody at {@code from} who's looking along {@code way} (in the layout's pixels) is holding it. */
    static int aimed(Layout layout, PartSlot slot, CustomPart axle, Vec3 from, Vec3 way) {
        FrameKind frame = layout.frame;
        double side = Math.signum(from.x) * frame.rearTrack;
        double z;
        if (Math.abs(from.x) > frame.rearTrack && way.x * side < -1.0E-3) { // where they're looking, on the side of the car they're on
            z = from.z + way.z * (side - from.x) / way.x;
        } else if (way.y < -1.0E-3 && from.y > frame.rearWheel) { // or from the end of it, or from on top
            z = from.z + way.z * (frame.rearWheel - from.y) / way.y;
        } else {
            return 0;
        }
        return at(frame, layout.build, slot, (float) z);
    }

    /** What to set the axle in {@code slot} to for its middle to be at {@code z}, or as near as it can. */
    public static int at(FrameKind frame, Build build, PartSlot slot, float z) {
        float[] others = places(frame, build.without(slot));
        float at = of(frame).nearest(z, others[slot == PartSlot.EXTRA_AXLE_1 ? 1 : 0]);
        return Float.isNaN(at) ? 0 : Math.round(at - frame.rearAxle);
    }

    /** How many pixels longer {@code frame} has to be for one more axle than {@code on} to go on it, let in behind its front doors; or 0 if that won't do it. */
    public static int wants(FrameKind frame, int on) {
        if (!frame.comesApart() || on >= MOST) {
            return 0;
        }
        AxleRoom room = of(frame);
        if (room.longer[on] < 0) {
            room.longer[on] = longer(frame, on);
        }
        return room.longer[on];
    }

    private static int longer(FrameKind frame, int on) {
        for (int more = 1; frame.stretch() + more <= Metalwork.LONGEST; more++) {
            Metalwork.Form form = frame.form.stretched(frame.stretch() + more);
            if (of(frame.uncut().shaped(new Metalwork(form, 0L, 0L, ""))).most > on) {
                return more;
            }
        }
        return 0;
    }

    /** Why {@code axle} can't go in {@code slot} of {@code build}, whose frame is one that has them; or null if it can. */
    @Nullable
    static Component refusal(FrameKind frame, Build build, PartSlot slot, Fitted axle) {
        int n = PartSlot.EXTRA_AXLES.indexOf(slot);
        if (of(frame).most <= n) {
            int more = wants(frame, n);
            return more > 0 ? Component.translatable("axles.reikocars.too_short", axle.part().displayName(), (more + Metalwork.SECTION - 1) / Metalwork.SECTION)
                    : Component.translatable(frame.form.design() != null ? "axles.reikocars.draw_longer" : "axles.reikocars.no_room", axle.part().displayName());
        }
        if (Tracks.any(build)) {
            return Component.translatable("custom.reikocars.in_the_way", frame.slotName(build.has(PartSlot.ROLLERS_LEFT) ? PartSlot.ROLLERS_LEFT : PartSlot.ROLLERS_RIGHT));
        }
        float at = places(frame, build.with(slot, axle))[n];
        if (Float.isNaN(at)) { // (one that's on already is in the middle of what room there is)
            return Component.translatable("axles.reikocars.between");
        }
        PartSlot way = inTheWay(Layout.of(frame, build), at);
        return way == null ? null : Component.translatable("axles.reikocars.in_the_way", frame.slotName(way));
    }

    /** What of what's on {@code layout} is where the wheels of an axle {@code z} back would be, that nobody can cut an arch in: a tank, a pipe. Null if they're clear. */
    @Nullable
    static PartSlot inTheWay(Layout layout, float z) {
        for (Piece piece : layout.pieces) {
            if (piece.slot != null && isSolid(piece.slot) && meets(layout, piece, z)) {
                return piece.slot;
            }
        }
        return null;
    }

    /** Whether {@code fitted}, going in {@code slot}, would be where the wheels of one of its extra axles are; which one of those it is, or null. */
    @Nullable
    static PartSlot inTheWay(FrameKind frame, Build build, PartSlot slot, Fitted fitted) {
        if (!isSolid(slot) || !build.has(PartSlot.EXTRA_AXLE_1) && !build.has(PartSlot.EXTRA_AXLE_2)) {
            return null;
        }
        Layout layout = Layout.of(frame, build);
        List<Piece> pieces = layout.pieces(slot, fitted);
        for (int i = 0; i < MOST; i++) {
            float z = layout.extraAxle(i);
            for (Piece piece : pieces) {
                if (!Float.isNaN(z) && meets(layout, piece, z)) {
                    return PartSlot.EXTRA_AXLES.get(i);
                }
            }
        }
        return null;
    }

    /** What hangs outside the frame's rails down beside the wheels, and isn't a panel. */
    private static boolean isSolid(PartSlot slot) {
        return switch (slot.kind) {
            case TANK, EXHAUST, MUFFLER, EXHAUST_TIPS, BATTERY, GENERATOR, HYBRID_PACK, PACK_COOLER, WATER_TANK, STOP_ARM, SHOP_POWER, ROLLERS, TRACK -> true;
            default -> false;
        };
    }

    private static boolean meets(Layout layout, Piece piece, float z) {
        FrameKind frame = layout.frame;
        AxleRoom room = of(frame);
        float r = frame.rearWheel;
        float[] at = new float[3];
        for (int face = 0; face < piece.mesh.faces; face++) {
            float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
            float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            for (int c = 0; c < 4; c++) {
                layout.corner(piece, face, c, at);
                for (int k = 0; k < 3; k++) {
                    min[k] = Math.min(min[k], at[k]);
                    max[k] = Math.max(max[k], at[k]);
                }
            }
            boolean beside = max[0] > room.inside + 0.4F || min[0] < -room.inside - 0.4F;
            if (beside && min[1] < 1.8F * r && max[1] > 0.2F * r && max[2] > z - r * 0.96F && min[2] < z + r * 0.96F) {
                return true;
            }
        }
        return false;
    }
}
