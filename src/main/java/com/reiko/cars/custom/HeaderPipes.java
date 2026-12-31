package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.headers.Flank;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.headers.HeaderLayout;
import com.reiko.cars.headers.HeaderPlan;
import com.reiko.cars.headers.HeaderShapes;
import com.reiko.cars.headers.HeaderShapes.Fit;
import com.reiko.cars.headers.HeaderShapes.Mount;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Headers that somebody's made themselves, on a car: which engines they go on, what they have to reach there, and what's left of an exhaust that came with some of its
 * own once they're on. ({@link HeaderShapes} makes the shape of them.)
 */
public final class HeaderPipes {
    /** How far behind an engine's foot the last of what an exhaust comes with for headers is. */
    private static final float PAST = 5.7F;
    private static final int KEPT = 200;
    private static final Map<String, PartMesh> CUT = new ConcurrentHashMap<>();
    private static final Map<String, Integer> SIDES = new ConcurrentHashMap<>();
    private static final Map<String, HeaderDesign> READY = new ConcurrentHashMap<>();

    private HeaderPipes() {
    }

    /** What headers for {@code engine} are like, or null if nobody makes any for it: it's electric, or a mower's. */
    @Nullable
    public static HeaderLayout layout(CustomPart engine) {
        return Engines.isMotor(engine) || engine.isBike() ? null : HeaderLayout.of(Engines.family(engine));
    }

    /** What the headers on {@code build} are, or null if it has none. */
    @Nullable
    public static HeaderDesign of(Build build) {
        CustomPart part = build.part(PartSlot.HEADERS);
        return part != null && part.design() instanceof HeaderDesign design ? design : null;
    }

    /** Whether {@code blower} is spun by the exhaust, and so has to be stood on the end of some headers. */
    public static boolean isTurbo(@Nullable CustomPart blower) {
        return blower != null && (blower.isTurboCore() || blower.id().startsWith("turbo_"));
    }

    /** Whether {@code exhaust} is nothing but headers itself, straight off the engine and out: there's nowhere to put any others. */
    public static boolean isOwn(CustomPart exhaust) {
        return exhaust.is("exhaust_zoomies") || exhaust.is("exhaust_headers");
    }

    /** Every engine that's sold in one piece and that somebody could make headers for: what there is to choose from at a Header Bench. */
    public static List<CustomPart> engines() {
        return CustomParts.ALL.stream().filter(part -> part.kind() == PartKind.ENGINE && !part.isBlock() && !part.isFarm() && layout(part) != null).toList();
    }

    /** {@code preset} for {@code engine}: the bigger its cylinders are than those of the engine it was drawn up on, the wider the pipes, as far as there's room for them. */
    public static HeaderDesign ready(HeaderDesign.Preset preset, CustomPart engine) {
        return READY.computeIfAbsent(preset + " " + engine.shape(), key -> {
            HeaderDesign usual = preset.of(layout(engine));
            double more = Math.sqrt(engine.stat("litres", 2.0F) / CustomParts.get("engine_" + usual.layout().family).stat("litres", 2.0F));
            int wide = Math.min(HeaderPlan.WIDEST, usual.plan().tube() + (int) Math.round((more - 1.0) * usual.plan().inches() / HeaderPlan.WIDER));
            for (int tube = wide; tube > usual.plan().tube(); tube--) {
                HeaderDesign wider = usual.withPlan(usual.plan().withTube(tube));
                if (wider.isSound()) {
                    return wider;
                }
            }
            return usual;
        });
    }

    /** Which of those that are ready made for {@code engine} {@code design} is, or null if somebody's bent it some other way. */
    @Nullable
    public static HeaderDesign.Preset preset(HeaderDesign design, CustomPart engine) {
        return layout(engine) != design.layout() ? null : java.util.Arrays.stream(HeaderDesign.Preset.values()).filter(preset -> ready(preset, engine).equals(design)).findFirst().orElse(null);
    }

    /** {@code engine} on a stand with these on it and a straight pipe behind them: what it'd make, and what it'd sound like. */
    public static Tried tried(CustomPart engine, HeaderDesign design) {
        Build build = Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(engine)).with(PartSlot.EXHAUST, Fitted.tight(CustomParts.get("exhaust_straight")));
        if (design.plan().turbo()) {
            build = build.with(PartSlot.BOOST, Fitted.tight(CustomParts.get("turbo_single")));
        }
        EnginePower before = new EnginePower(build.get(PartSlot.ENGINE), build);
        build = build.with(PartSlot.HEADERS, Fitted.tight(CustomParts.get(HeaderDesign.PART).with(design)));
        EnginePower after = new EnginePower(build.get(PartSlot.ENGINE), build);
        ExhaustNote note = new ExhaustNote(null, build, after, false);
        return new Tried(before, after, note);
    }

    /** What an engine makes without some headers and with them, and how it sounds. */
    public record Tried(EnginePower before, EnginePower after, ExhaustNote note) {
    }

    // ---- what goes with what ----

    /** Why {@code headers} can't go on {@code build}, or null if they can. */
    @Nullable
    static Component refusal(Build build, CustomPart headers) {
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (Engines.isMotor(engine)) {
            return Component.translatable("custom.reikocars.not_electric", headers.displayName());
        }
        if (!(headers.design() instanceof HeaderDesign design)) {
            return null;
        }
        if (layout(engine) != design.layout()) {
            return Component.translatable("custom.reikocars.headers.other_engine", headers.displayName(), HeaderDesign.layoutName(design.layout()), engine.displayName());
        }
        CustomPart exhaust = build.part(PartSlot.EXHAUST);
        if (exhaust != null && isOwn(exhaust)) {
            return Component.translatable("custom.reikocars.headers.own", exhaust.displayName());
        }
        boolean turbo = isTurbo(build.part(PartSlot.BOOST));
        return turbo == design.plan().turbo() ? null : turbo ? Component.translatable("custom.reikocars.headers.for_turbo", build.part(PartSlot.BOOST).displayName())
                : Component.translatable("custom.reikocars.headers.needs_turbo", headers.displayName());
    }

    /** Why {@code part}, a blower or an exhaust, can't go on in {@code slot} with the headers there are, or null. */
    @Nullable
    static Component refusal(Build build, PartSlot slot, CustomPart part) {
        HeaderDesign design = of(build);
        if (design == null) {
            return null;
        }
        return slot == PartSlot.BOOST && isTurbo(part) && !design.plan().turbo() ? Component.translatable("custom.reikocars.headers.for_turbo", part.displayName())
                : slot == PartSlot.EXHAUST && isOwn(part) ? Component.translatable("custom.reikocars.headers.own", part.displayName()) : null;
    }

    // ---- what they have to reach ----

    /** The shape of {@code headers} as they'd be on {@code build} in {@code frame}, from the engine's foot; its engine's at {@code at}. */
    static PartMesh mesh(FrameKind frame, Build build, Place at, CustomPart headers) {
        CustomPart engine = build.part(PartSlot.ENGINE);
        CustomPart exhaust = build.part(PartSlot.EXHAUST);
        int on = 0;
        for (Place place : exhaust == null ? List.<Place>of() : frame.places(PartSlot.EXHAUST.id())) {
            on |= sides(PartMesh.of(exhaust.id(), place.model()), at.z() - place.z());
        }
        if (at.turned()) { // (its right's the car's left)
            on = (on & HeaderShapes.RIGHT) << 1 | on >> 1;
        }
        return HeaderShapes.of(headers.shape(), new Fit(Engines.flank(engine), on, at.turned(), mounts(build.get(PartSlot.BOOST), engine)));
    }

    /** Where {@code blower} is stood on the end of them and where it lets the exhaust out again, once for each turbo there is of it. */
    private static List<Mount> mounts(@Nullable Fitted blower, CustomPart engine) {
        List<Mount> out = new ArrayList<>();
        if (blower == null || !isTurbo(blower.part())) {
            return out;
        }
        EngineSize size = FrameKind.engine(engine);
        if (blower.part().isTurboCore()) {
            float big = TurboShapes.turbine(blower);
            float end = TurboShapes.end(blower.part());
            for (TurboShapes.Unit unit : TurboShapes.units(blower, engine)) {
                float x = size.side() + unit.x();
                float y = size.port() + unit.y();
                float z = 0.6F + unit.z() + end;
                out.add(new Mount(new float[] {x, y - 0.9F * big, z + 0.5F * big}, new float[] {x, y, z + 1.4F * big}, unit.mirrored()));
            }
            return out;
        }
        boolean twin = blower.part().is("turbo_twin");
        for (float z : twin ? new float[] {-2.2F, 2.0F} : new float[] {0.0F}) {
            float r = twin ? 1.1F : 1.35F;
            float x = size.side() + (twin ? 1.6F : 1.7F);
            float y = size.port() + (twin ? 0.1F : 0.2F);
            out.add(new Mount(new float[] {x, y - 0.8F * r, 0.6F + z + 0.95F * r}, new float[] {x, y, 0.6F + z + 1.5F * r}, false));
        }
        return out;
    }

    // ---- what's left of an exhaust ----

    private static float last(PartMesh mesh, int face) {
        float most = -999.0F;
        for (int i = 0; i < 4; i++) {
            most = Math.max(most, mesh.corners[face * 12 + i * 3 + 2]);
        }
        return most;
    }

    /** Which sides {@code exhaust} is on, by where its pipes are behind an engine at {@code z}; what it came with for headers isn't counted. */
    static int sides(PartMesh exhaust, float z) {
        return SIDES.computeIfAbsent(exhaust.key() + "@" + z, key -> {
            int out = 0;
            for (int face = 0; face < exhaust.faces; face++) {
                float x = 0.0F;
                float least = 999.0F;
                for (int i = 0; i < 4; i++) {
                    x += exhaust.corners[face * 12 + i * 3] / 4.0F;
                    least = Math.min(least, exhaust.corners[face * 12 + i * 3 + 2]);
                }
                if (last(exhaust, face) > z + PAST && least < z + PAST + 1.5F) {
                    out |= x > 1.5F ? HeaderShapes.RIGHT : x < -1.5F ? HeaderShapes.LEFT : 0;
                }
            }
            return out;
        });
    }

    /** {@code exhaust} without the headers it came with, for an engine at {@code z}: from where those ended back. */
    static PartMesh behind(PartMesh exhaust, float z) {
        if (CUT.size() > KEPT) {
            CUT.clear();
        }
        return CUT.computeIfAbsent(exhaust.key() + "@" + z, key -> {
            PartMesh.Maker out = new PartMesh.Maker(exhaust);
            int left = 0;
            for (int face = 0; face < exhaust.faces; face++) {
                if (last(exhaust, face) <= z + PAST) {
                    continue;
                }
                left++;
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    // (With an engine in the back, the pipe starts further forward than what's joined on to it now ends.)
                    out.corner(new float[] {exhaust.corners[c], exhaust.corners[c + 1], Math.max(exhaust.corners[c + 2], z + Flank.EXHAUST_Z - 0.1F)}, exhaust.uvs[face * 8 + i * 2],
                            exhaust.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(exhaust, face, exhaust.normals[face * 3], exhaust.normals[face * 3 + 1], exhaust.normals[face * 3 + 2]);
            }
            return left == 0 || left == exhaust.faces ? exhaust : out.make(exhaust.plate);
        });
    }
}
