package com.reiko.cars.service;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Where on a custom car everything is that can be looked at, tested or changed by hand: on this car, with these parts, however high it sits. */
public final class Places {
    /** What there is to get at. */
    public enum What {
        PLUG, COIL, BELT, OIL_FILTER, AIR_FILTER, FILLER, DIPSTICK, DRAIN, PADS,
        /** (One for each {@link Fault}, which is its {@code index}.) */
        FAULT,
        /** A muffler that somebody's made, with packing in. */
        MUFFLER;

        /** Whether it's worked on from under the car, where a hood's nothing to do with it. */
        boolean isUnder() {
            return this == DRAIN || this == OIL_FILTER || this == MUFFLER;
        }
    }

    /**
     * One of them.
     *
     * @param index which: the cylinder, the wheel or the fault
     * @param at    where, in the layout's pixels
     * @param out   which way it sticks out, a pixel long
     */
    public record Place(What what, int index, Vec3 at, Vec3 out) {
        public Fault fault() {
            return Fault.ALL[index];
        }

        public boolean is(What what, int index) {
            return this.what == what && this.index == index;
        }

        /** "Spark plug 3", "Belt", "Front left brake pads". */
        public Component displayName(CustomCar car) {
            return switch (what) {
                case PLUG -> Component.translatable(Symptoms.isDiesel(car) ? "service.reikocars.part.glow_plug" : "service.reikocars.part.plug", index + 1);
                case COIL -> Component.translatable("service.reikocars.part.coil", index + 1);
                case PADS -> Component.translatable("service.reikocars.part.pads." + (car.carType().isBike() ? index < 2 ? "front" : "rear" : "" + index));
                case FAULT -> fault().displayName();
                default -> Component.translatable("service.reikocars.part." + what.name().toLowerCase(java.util.Locale.ROOT));
            };
        }
    }

    private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);

    private Places() {
    }

    /** Everywhere on {@code car}, whether or not it can be got at now. */
    public static List<Place> of(CustomCar car) {
        Layout layout = car.layout();
        List<Place> out = new ArrayList<>();
        for (int wheel = 0; wheel < 4; wheel++) {
            if (car.build().has(PartSlot.BRAKES.get(wheel))) {
                float[] hub = layout.hub(wheel);
                out.add(new Place(What.PADS, wheel, new Vec3(hub[0], hub[1], hub[2]), new Vec3(hub[0] < 0.0F ? -1.0 : 1.0, 0.0, 0.0)));
            }
        }
        if (com.reiko.cars.custom.MufflerPipes.isPacked(car.build())) {
            part(out, layout, PartSlot.MUFFLER, What.MUFFLER, 0, 0.5F);
        }
        CustomPart engine = car.build().part(PartSlot.ENGINE);
        EngineSpots spots = EngineSpots.of(engine);
        Piece block = spots == null ? null : engine(layout);
        if (block == null) {
            return out;
        }
        for (int i = 0; i < spots.cylinders(); i++) {
            out.add(on(layout, block, What.PLUG, i, spots.plugs().get(i)));
        }
        if (engine.stat("fuel") != 1.0F) {
            for (int i = 0; i < spots.cylinders(); i++) {
                out.add(on(layout, block, What.COIL, i, spots.coils().get(i)));
            }
        }
        if (spots.belt() != null) {
            float[] belt = spots.belt();
            out.add(on(layout, block, What.BELT, 0, new float[] {belt[0], belt[1], belt[2], 0.0F, 0.0F, -1.0F}));
        }
        out.add(on(layout, block, What.OIL_FILTER, 0, spots.filter()));
        out.add(on(layout, block, What.FILLER, 0, spots.filler()));
        out.add(on(layout, block, What.DIPSTICK, 0, spots.dipstick()));
        out.add(on(layout, block, What.DRAIN, 0, new float[] {spots.drain()[0], spots.drain()[1], spots.drain()[2], 0.0F, -1.0F, 0.0F}));
        part(out, layout, PartSlot.INTAKE, What.AIR_FILTER, 0, 0.4F);
        FrameKind.EngineSize size = FrameKind.engine(engine);
        for (Fault fault : Fault.ALL) {
            if (!fault.canBe(car)) {
                continue;
            }
            switch (fault) {
                case HOSE -> out.add(on(layout, block, What.FAULT, fault.ordinal(), new float[] {-size.side() * 0.55F, size.top() - 0.4F, size.half() * 0.55F}));
                case SENSOR -> out.add(on(layout, block, What.FAULT, fault.ordinal(), new float[] {size.side() + 0.6F, size.port() - 0.8F, size.half() * 0.7F, 1.0F, 0.0F, 0.0F}));
                case THERMOSTAT -> out.add(on(layout, block, What.FAULT, fault.ordinal(), new float[] {-size.side() * 0.35F, size.top() - 1.1F, -size.half() - 0.2F, 0.0F, 0.3F, -1.0F}));
                case FAN_RELAY, TERMINALS -> part(out, layout, fault.on, What.FAULT, fault.ordinal(), 1.0F);
                default -> part(out, layout, fault.on, What.FAULT, fault.ordinal(), 0.5F);
            }
        }
        return out;
    }

    /** What the engine's drawn as: the whole thing, or the block that the rest's bolted on. */
    @Nullable
    public static Piece engine(Layout layout) {
        for (Piece piece : layout.pieces) {
            if (piece.slot == PartSlot.ENGINE && piece.own == PartSlot.ENGINE) {
                return piece;
            }
        }
        return null;
    }

    private static Place on(Layout layout, Piece engine, What what, int index, float[] spot) {
        float[] at = layout.point(engine, spot[0], spot[1], spot[2]);
        Vec3 from = new Vec3(at[0], at[1], at[2]);
        if (spot.length < 6) {
            return new Place(what, index, from, UP);
        }
        float[] to = layout.point(engine, spot[0] + spot[3], spot[1] + spot[4], spot[2] + spot[5]);
        return new Place(what, index, from, new Vec3(to[0], to[1], to[2]).subtract(from));
    }

    /** On the first piece of {@code slot}'s part, {@code high} of the way up it. */
    private static void part(List<Place> out, Layout layout, PartSlot slot, What what, int index, float high) {
        for (Piece piece : layout.pieces) {
            if (piece.slot == slot) {
                float[] at = layout.point(piece, piece.mesh.middle(0), piece.mesh.min[1] + (piece.mesh.max[1] - piece.mesh.min[1]) * high, piece.mesh.middle(2));
                out.add(new Place(what, index, new Vec3(at[0], at[1], at[2]), UP));
                return;
            }
        }
    }

    /** What's in the way of {@code place} on {@code car}, or null if it can be got at. */
    @Nullable
    public static PartSlot covers(CustomCar car, Place place) {
        return place.what.isUnder() ? null : car.covers(switch (place.what) {
            case PADS -> PartSlot.BRAKES.get(place.index);
            case AIR_FILTER -> PartSlot.INTAKE;
            case FAULT -> place.fault().on == PartSlot.RADIATOR ? PartSlot.ENGINE : place.fault().on;
            default -> PartSlot.ENGINE;
        });
    }
}
