package com.reiko.cars.cage;

import com.reiko.cars.cage.CageDesign.Bar;
import com.reiko.cars.cage.CageDesign.Joint;
import com.reiko.cars.cage.CageDesign.Spot;
import com.reiko.cars.cage.CageTest.Fault;
import com.reiko.cars.interior.Fabric;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Roll cages to start from. */
public enum CagePreset {
    /** A hoop behind the seats, and two stays to hold it up. */
    ROLL_BAR(draft -> {
        hoop(draft);
        stays(draft);
        draft.thin(draft.r(32, 26, 32), draft.l(32, 26, 32));
    }),
    /** With another hoop over the windshield, and a rail along each door between them. */
    HALF(draft -> {
        hoop(draft);
        stays(draft);
        behind(draft);
        draft.only(draft.r(32, 4, 32), draft.l(32, 64, 32));
        draft.main(draft.r(32, 18, 32), draft.r(32, 12, 8), draft.r(32, 0, 2));
    }),
    /** All the way round the cabin. */
    FULL(draft -> {
        round(draft);
        behind(draft);
        draft.only(draft.r(32, 4, 32), draft.l(32, 64, 32));
        draft.thin(draft.r(32, 22, 0), draft.r(32, 16, 32));
        draft.thin(draft.r(32, 10, 0), draft.r(32, 6, 32));
    }),
    /** Everything braced to everything else. */
    RALLY(draft -> {
        round(draft);
        behind(draft);
        draft.thin(draft.r(32, 26, 32), draft.l(32, 64, 32));
        draft.thin(draft.r(32, 28, 0), draft.r(32, 4, 32));
        draft.thin(draft.r(32, 4, 0), draft.r(32, 26, 32));
        draft.thin(draft.r(32, 64, 32), draft.l(32, 64, 0));
        draft.thin(draft.r(32, 26, 0), draft.l(32, 26, 0));
    }, design -> design.with(Pick.METAL, 1).with(Pick.GUSSETS, Pick.DRILLED).with(Pick.NETS, 1).painted(0xE8E9EC)),
    /** For going round and round, close to everybody else: four rails in each door, bowed out as far as they go. */
    OVAL(draft -> {
        round(draft);
        behind(draft);
        draft.only(draft.r(32, 26, 32), draft.l(32, 64, 32));
        for (int up = 6; up <= 27; up += 7) {
            draft.main(draft.r(32, up, 0), draft.r(32, up, 32));
        }
        draft.main(draft.r(0, 64, 0), draft.r(0, 64, 32));
        draft.thin(draft.r(32, 26, 0), draft.l(32, 26, 0));
    }, design -> design.with(Pick.SIZE, 3).painted(0xB9BEC6).with(Pick.NETS, 1)),
    /** As light as it goes, for straight lines: a hoop, a bar to swing over in each door, and long stays. */
    DRAG(draft -> {
        hoop(draft);
        stays(draft);
        behind(draft);
        draft.only(draft.r(32, 4, 32), draft.l(32, 64, 32));
        draft.main(draft.r(32, 24, 32), draft.r(32, 5, 5), draft.r(32, 0, 5));
    }, design -> design.with(Pick.METAL, 1).with(Pick.WALL, 0).with(Pick.SIZE, 1).with(Pick.FINISH, Pick.BARE)),
    /** Lots of thin ones, in threes. */
    BIRDCAGE(draft -> {
        round(draft);
        draft.thin(draft.r(32, 32, 32), draft.r(0, 64, 32));
        draft.thin(draft.r(32, 32, 32), draft.l(32, 32, 32));
        draft.thin(draft.r(32, 32, 32), draft.r(0, 0, 32));
        draft.thin(draft.r(32, 28, 0), draft.r(32, 0, 16));
        draft.thin(draft.r(32, 0, 16), draft.r(32, 32, 32));
        draft.thin(draft.r(0, 64, 32), draft.r(32, 64, 0));
        draft.thin(draft.r(32, 28, 0), draft.l(32, 28, 0));
        draft.thin(draft.r(32, 0, 0), draft.r(32, 0, 16));
        draft.thin(draft.r(32, 0, 16), draft.r(32, 0, 32));
        draft.thin(draft.r(0, 64, 32), draft.r(32, 16, 64));
    }, design -> design.with(Pick.METAL, 1).with(Pick.WALL, 0).with(Pick.SIZE, 0).with(Pick.FINISH, Pick.BARE)),
    /** One fat, round hoop, chromed, with something soft on top. */
    BASKET(draft -> {
        draft.main(draft.r(32, 0, 32), draft.r(32, 34, 32), draft.r(28, 56, 32), draft.r(16, 64, 32), draft.l(16, 64, 32), draft.l(28, 56, 32), draft.l(32, 34, 32), draft.l(32, 0, 32));
        draft.main(draft.r(32, 34, 32), draft.r(32, 10, 64));
    }, design -> design.with(Pick.SIZE, 4).with(Pick.FINISH, Pick.CHROMED).padded(Pick.BY_HEADS, Fabric.LEATHER, 0x8A4E26, 0xF2E2BE)),
    /** Hoops one behind the other, on a backbone. */
    RIBS(draft -> {
        for (int along : new int[] {0, 26, 43, 60}) {
            if (along == 0) {
                draft.main(draft.r(32, 28, along), draft.r(32, 56, along), draft.r(24, 64, along), draft.l(24, 64, along), draft.l(32, 56, along), draft.l(32, 28, along));
            } else {
                draft.main(draft.r(32, 0, along), draft.r(32, 28, along), draft.r(32, 56, along), draft.r(24, 64, along), draft.l(24, 64, along), draft.l(32, 56, along), draft.l(32, 28, along), draft.l(32, 0, along));
            }
        }
        draft.main(draft.r(32, 0, 0), draft.r(32, 28, 0), draft.r(32, 28, 26), draft.r(32, 28, 43), draft.r(32, 28, 60));
        draft.main(draft.r(0, 64, 0), draft.r(0, 64, 60));
    }, design -> design.with(Pick.SIZE, 2).painted(0xF1EADB)),
    /** Somebody very small's idea of how it's done. */
    COBWEB(draft -> {
        hoop(draft);
        stays(draft);
        Spot middle = draft.r(0, 38, 32);
        Spot[] ring = {draft.r(0, 58, 32), draft.r(18, 52, 32), draft.r(20, 38, 32), draft.r(18, 24, 32), draft.r(0, 20, 32)};
        draft.thin(ring);
        draft.thin(draft.r(0, 64, 32), ring[0], middle, ring[4], draft.r(0, 0, 32));
        draft.thin(middle, ring[1], draft.r(32, 64, 32));
        draft.thin(middle, ring[2], draft.r(32, 38, 32));
        draft.thin(middle, ring[3], draft.r(32, 8, 32));
        draft.main(draft.r(32, 38, 32), draft.r(32, 18, 8), draft.r(32, 0, 2));
    }, design -> design.painted(0x1B1C20).with(Pick.SIZE, 1)),
    /** Rungs overhead. */
    MONKEY_BARS(draft -> {
        round(draft);
        draft.main(draft.r(11, 64, 0), draft.r(11, 64, 32));
        for (int along = 6; along < 30; along += 6) {
            draft.thin(draft.r(11, 64, along), draft.l(11, 64, along));
        }
        draft.main(draft.r(32, 22, 0), draft.r(32, 16, 32));
        draft.thin(draft.r(32, 26, 32), draft.l(32, 26, 32));
    }, design -> design.painted(0xF2C21C).padded(Pick.ALL_OVER, Fabric.CLOTH, 0x2C6FD6, 0xF2C21C)),
    /** For a car that's shown more than it's driven. */
    SHOW(draft -> {
        round(draft);
        behind(draft);
        draft.thin(draft.r(32, 26, 32), draft.l(32, 64, 32));
        draft.thin(draft.r(32, 20, 0), draft.r(32, 20, 32));
    }, design -> design.with(Pick.FINISH, Pick.CHROMED).padded(Pick.ALL_OVER, Fabric.SUEDE, 0x7A1430, 0xD8AE4E).with(Pick.GUSSETS, Pick.DRILLED));

    public static final List<CagePreset> ALL = List.of(values());

    private final Consumer<Draft> draws;
    private final java.util.function.UnaryOperator<CageDesign> picks;
    @Nullable
    private CageDesign design;
    private final Map<String, CageDesign> fits = new ConcurrentHashMap<>();

    CagePreset(Consumer<Draft> draws) {
        this(draws, java.util.function.UnaryOperator.identity());
    }

    CagePreset(Consumer<Draft> draws, java.util.function.UnaryOperator<CageDesign> picks) {
        this.draws = draws;
        this.picks = picks;
    }

    /** It, for the first cabin anybody'd want one in. */
    public synchronized CageDesign design() {
        if (design == null) {
            Draft draft = new Draft();
            draws.accept(draft);
            design = picks.apply(CageDesign.of(draft.joints, draft.bars));
        }
        return design;
    }

    /** Its bars, bent for {@code room}: all but any that'd go through somebody there. */
    public CageDesign design(CageRoom room) {
        return fits.computeIfAbsent(room.id, id -> {
            CageDesign all = design().in(room);
            List<Integer> gone = CageTest.of(all, room).faults.stream().filter(fault -> fault.what() == Fault.What.SOMEBODY || fault.what() == Fault.What.WHEEL).map(Fault::bar).toList();
            List<Bar> left = new ArrayList<>();
            for (int i = 0; i < all.bars.size(); i++) {
                if (!gone.contains(i)) {
                    left.add(all.bars.get(i));
                }
            }
            return gone.isEmpty() ? all : all.with(all.joints, left);
        });
    }

    /** Which one {@code design} has the bars of, or null. */
    @Nullable
    public static CagePreset of(CageDesign design) {
        for (CagePreset preset : ALL) {
            if (preset.design(design.room()).isBentLike(design) || preset.design().isBentLike(design)) {
                return preset;
            }
        }
        return null;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** "Rally Cage". */
    public Component displayName() {
        return Component.translatable("cage.reikocars.preset." + id());
    }

    // ---- the parts most of them have ----

    /** Up behind the seats, over, and down. */
    private static void hoop(Draft draft) {
        draft.main(draft.r(32, 0, 32), draft.r(32, 32, 32), draft.r(32, 64, 32), draft.l(32, 64, 32), draft.l(32, 32, 32), draft.l(32, 0, 32));
    }

    /** From the top of the hoop, back and down. */
    private static void stays(Draft draft) {
        draft.main(draft.r(32, 64, 32), draft.r(32, 16, 64));
    }

    /** Across, behind everybody's shoulders: where a harness goes round. */
    private static void behind(Draft draft) {
        draft.thin(draft.r(32, 26, 32), draft.l(32, 26, 32));
    }

    /** The hoop, a leg down each side of the windshield, and one across the top of that. */
    private static void round(Draft draft) {
        hoop(draft);
        stays(draft);
        draft.main(draft.r(32, 64, 32), draft.r(32, 64, 0), draft.r(32, 28, 0), draft.r(32, 0, 0));
        draft.main(draft.r(32, 64, 0), draft.l(32, 64, 0));
    }

    /** One that's being put down a bar at a time. */
    private static final class Draft {
        private final List<Joint> joints = new ArrayList<>();
        private final List<Bar> bars = new ArrayList<>();

        private Spot at(int across, int up, int along, boolean left) {
            Joint joint = new Joint(across, up, along);
            int i = joints.indexOf(joint);
            if (i < 0) {
                i = joints.size();
                joints.add(joint);
            }
            return new Spot(i, left);
        }

        Spot r(int across, int up, int along) {
            return at(across, up, along, false);
        }

        Spot l(int across, int up, int along) {
            return at(across, up, along, true);
        }

        void main(Spot... spots) {
            bars.add(new Bar(List.of(spots), false, false));
        }

        void thin(Spot... spots) {
            bars.add(new Bar(List.of(spots), true, false));
        }

        void only(Spot... spots) {
            bars.add(new Bar(List.of(spots), true, true));
        }
    }
}
