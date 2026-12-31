package com.reiko.cars.seats;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Seats to start from. */
public enum SeatPreset {
    /** Black leather, and nothing to say about it. */
    EVERYDAY(on -> { }),
    /** Deep sides, quilted down the middle, one piece from hips to head. */
    GRAND_TOURER(on -> on.wide(9, 6, 8, 12, 12, 6).set(Pick.TALL, 6).set(Pick.RAKE, 4).set(Pick.THICK, 3).sides(4, 5, 3).set(Pick.SIDE_WIDE, 3).set(Pick.LUMBAR, 2).lap(4, 5, 3, 3).head(Pick.BUILT_IN, 3, 2)
            .set(Pick.FOAM, Foam.GEL).in(Fabric.LEATHER, Stitch.DIAMONDS, 0x7A3B1E, 0x8C4A28, 0xF0D9B0).piped(Pick.DOUBLE, 0xF0D9B0).badge(Pick.STAMPED, Pick.AT_HEAD, "wing", "", 0xF0D9B0)),
    /** A carbon shell with wings, holes for a harness, and hardly anything to sit on. */
    LAP_RECORD(on -> on.wide(8, 4, 6, 11, 14, 8).set(Pick.TALL, 7).set(Pick.RAKE, 5).set(Pick.THICK, 0).sides(6, 6, 7).set(Pick.SIDE_WIDE, 1).set(Pick.LUMBAR, 0).lap(4, 4, 6, 4).head(Pick.WINGED, 2, 2)
            .set(Pick.FOAM, Foam.FIRM).framed(Tube.CARBON, 0x2A2C31, Pick.CROSS, Pick.SHELL, Pick.BRACKETS).in(Fabric.SUEDE, Stitch.PLAIN, 0x1B1C20, 0xC4161C, 0xF2F3F1).set(Pick.SLOTS, Pick.TWO_SLOTS)
            .harness(0xF2F3F1).badge(Pick.LETTERED, Pick.AT_HEAD, "star", "GO", 0xF2F3F1)),
    /** Suede, bolsters where you want them, and a pair of holes to put a belt through. */
    CANYON(on -> on.wide(8, 5, 7, 11, 11, 6).set(Pick.TALL, 6).set(Pick.RAKE, 3).sides(5, 5, 4).lap(3, 4, 4, 3).head(Pick.POSTS, 2, 2).set(Pick.FOAM, Foam.MEDIUM).framed(Tube.STEEL, 0x1E2F5C, Pick.LADDER, Pick.COVERED, Pick.RAILS)
            .in(Fabric.SUEDE, Stitch.HEXES, 0x24262B, 0x1D4E9E, 0x35C4D8).piped(1, 0x35C4D8).set(Pick.SLOTS, Pick.FOUR_HOLES)),
    /** All the way across, tufted, with an arm to fold down in the middle. */
    BOULEVARD(on -> on.set(Pick.KIND, Pick.BENCH).wide(11, 11, 12, 13, 13, 10).set(Pick.TALL, 2).set(Pick.RAKE, 4).set(Pick.THICK, 4).sides(0, 0, 0).set(Pick.SIDE_WIDE, 1).set(Pick.LUMBAR, 1).lap(5, 7, 0, 2).head(Pick.NO_HEAD, 2, 2)
            .set(Pick.ARMS, Pick.ONE_ARM).set(Pick.FOAM, Foam.SPRUNG).framed(Tube.CHROME, 0xD6DCE4, Pick.BAR, Pick.COVERED, Pick.RAILS).in(Fabric.VELVET, Stitch.BUTTONS, 0x7A1430, 0x8A1C3A, 0xD8AE4E).piped(1, 0xD8AE4E)),
    /** Pleats in two colors, low enough to see over. */
    MALT_SHOP(on -> on.set(Pick.KIND, Pick.BENCH).wide(12, 12, 12, 12, 11, 8).set(Pick.TALL, 0).set(Pick.RAKE, 3).set(Pick.THICK, 3).sides(0, 0, 0).set(Pick.SIDE_WIDE, 2).set(Pick.LUMBAR, 0).lap(4, 7, 0, 2).head(Pick.NO_HEAD, 2, 2)
            .set(Pick.FOAM, Foam.HORSEHAIR).framed(Tube.STEEL, 0xEDE2C6, Pick.LADDER, Pick.COVERED, Pick.RAILS).in(Fabric.FLAKE, Stitch.PLEATS, 0x1E9C9A, 0xF2EFE4, 0xF2EFE4).piped(1, 0xF2EFE4)),
    /** Copper tubes for all to see, and saddle leather strapped to them. */
    BARE_BONES(on -> on.wide(6, 6, 7, 8, 8, 5).set(Pick.TALL, 2).set(Pick.RAKE, 3).set(Pick.THICK, 0).sides(1, 1, 0).set(Pick.SIDE_WIDE, 1).lap(2, 4, 1, 2).head(Pick.HOOP, 1, 1).set(Pick.FOAM, Foam.HORSEHAIR)
            .framed(Tube.COPPER, 0xC9774A, Pick.VEE, Pick.OPEN, Pick.BRACKETS).in(Fabric.LEATHER, Stitch.RIBS, 0x7E4E2A, 0x8A5A32, 0xE6CDA0)),
    /** Bent bamboo, a flowered sort of cushion, and sand in it for good. */
    BEACH_HUT(on -> on.wide(9, 10, 12, 14, 14, 9).set(Pick.TALL, 5).set(Pick.RAKE, 5).set(Pick.THICK, 1).sides(0, 1, 2).set(Pick.SIDE_WIDE, 2).lap(3, 6, 0, 2).head(Pick.ROLL, 2, 2).set(Pick.ARMS, 2).set(Pick.FOAM, Foam.SOFT)
            .framed(Tube.BAMBOO, 0xCDB064, Pick.NET, Pick.OPEN, Pick.LEGS).in(Fabric.CLOTH, Stitch.STRIPES, 0xF2EFE4, 0x2FA7B5, 0xF07C1E)),
    /** The big chair, on a post, wherever the big chair is. */
    CAPTAIN(on -> on.wide(10, 10, 12, 14, 13, 8).set(Pick.TALL, 7).set(Pick.RAKE, 4).set(Pick.THICK, 4).sides(2, 2, 1).set(Pick.SIDE_WIDE, 4).set(Pick.LUMBAR, 3).lap(4, 6, 2, 3).head(Pick.POSTS, 3, 3).set(Pick.ARMS, 2)
            .set(Pick.FOAM, Foam.SOFT).framed(Tube.WALNUT, 0x6B4427, Pick.LADDER, Pick.COVERED, Pick.PEDESTAL).in(Fabric.LEATHER, Stitch.BISCUITS, 0x3E2A20, 0x4C3426, 0xC8A06C).piped(1, 0xC8A06C)),
    /** Ten hours a day, five days a week. */
    MILLION_MILES(on -> on.wide(10, 9, 11, 13, 12, 7).set(Pick.TALL, 8).set(Pick.RAKE, 2).set(Pick.THICK, 5).sides(3, 3, 2).set(Pick.SIDE_WIDE, 3).set(Pick.LUMBAR, 4).lap(5, 6, 2, 2).head(Pick.BUILT_IN, 3, 3).set(Pick.ARMS, Pick.ONE_ARM)
            .set(Pick.FOAM, Foam.GEL).framed(Tube.STEEL, 0x35383E, Pick.LADDER, Pick.COVERED, Pick.COILS).in(Fabric.CLOTH, Stitch.RIBS, 0x3B404A, 0x5B6472, 0xF07C1E).badge(Pick.STAMPED, Pick.AT_HEAD, "eagle", "", 0xF07C1E)),
    /** Pink. Furry. No further questions. */
    COTTON_CANDY(on -> on.wide(9, 11, 13, 14, 12, 6).set(Pick.TALL, 4).set(Pick.THICK, 5).sides(2, 2, 0).set(Pick.SIDE_WIDE, 4).lap(3, 6, 2, 3).head(Pick.POSTS, 4, 3).set(Pick.FOAM, Foam.SOFT)
            .framed(Tube.BRASS, 0xD2A548, Pick.DIAMOND, Pick.COVERED, Pick.LEGS).in(Fabric.FUR, Stitch.PLAIN, 0xF08AC0, 0xF9D3E8, 0xB84C86).badge(Pick.STAMPED, Pick.AT_HEAD, "heart", "", 0xE0307E)),
    /** Scales, gold tubes, and a crown, in case anybody hadn't noticed. */
    THRONE(on -> on.wide(9, 8, 9, 11, 14, 12).set(Pick.TALL, 9).set(Pick.RAKE, 1).set(Pick.THICK, 2).sides(2, 1, 1).set(Pick.SIDE_WIDE, 1).lap(3, 6, 1, 2).head(Pick.HOOP, 2, 3).set(Pick.ARMS, 2).set(Pick.FOAM, Foam.SPRUNG)
            .framed(Tube.BRASS, 0xD2A548, Pick.DIAMOND, Pick.OPEN, Pick.LEGS).in(Fabric.SCALES, Stitch.BUTTONS, 0x4A1A6E, 0x5E2688, 0xE8C050).piped(Pick.DOUBLE, 0xE8C050).badge(Pick.STAMPED, Pick.AT_SHOULDERS, "crown", "", 0xE8C050)),
    /** Aluminum, drilled and riveted, out of something that used to fly. */
    TAIL_GUNNER(on -> on.wide(7, 7, 8, 9, 7, 4).set(Pick.TALL, 3).set(Pick.RAKE, 2).set(Pick.THICK, 1).sides(3, 2, 0).set(Pick.SIDE_WIDE, 1).lap(2, 4, 3, 3).head(Pick.NO_HEAD, 2, 2).set(Pick.FOAM, Foam.FIRM)
            .framed(Tube.ALUMINUM, 0xB9BFC7, Pick.BAR, Pick.SHELL, Pick.BRACKETS).in(Fabric.LEATHER, Stitch.PLEATS, 0x5E3A20, 0x6E4628, 0xD8B27C).set(Pick.SLOTS, Pick.WIDE_SLOT).badge(Pick.LETTERED, Pick.BEHIND, "star", "13", 0xDC2C26));

    public final SeatDesign design;

    SeatPreset(Consumer<Draft> draws) {
        Draft draft = new Draft();
        draws.accept(draft);
        design = draft.design;
    }

    /** The one {@code design} still is, whatever it's called, or null if it's been changed. */
    @Nullable
    public static SeatPreset of(SeatDesign design) {
        SeatDesign plain = design.name.isEmpty() ? design : design.named("");
        return Arrays.stream(values()).filter(preset -> preset.design.equals(plain)).findFirst().orElse(null);
    }

    public static final List<SeatPreset> ALL = List.of(values());

    public Component displayName() {
        return Component.translatable("seats.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }

    /** One that's being drawn up, a few things at a time. */
    private static final class Draft {
        private SeatDesign design = SeatDesign.PLAIN;

        private Draft set(Pick pick, int value) {
            design = design.with(pick, value);
            return this;
        }

        private Draft set(Pick pick, Enum<?> value) {
            return set(pick, value.ordinal());
        }

        private Draft wide(int... wide) {
            for (int i = 0; i < wide.length; i++) {
                set(Pick.wide(i), wide[i]);
            }
            return this;
        }

        private Draft sides(int low, int mid, int high) {
            return set(Pick.SIDE_LOW, low).set(Pick.SIDE_MID, mid).set(Pick.SIDE_HIGH, high);
        }

        private Draft lap(int ahead, int wide, int side, int front) {
            return set(Pick.LONG, ahead).set(Pick.LAP_WIDE, wide).set(Pick.LAP_SIDE, side).set(Pick.FRONT, front);
        }

        private Draft head(int kind, int tall, int wide) {
            return set(Pick.HEAD, kind).set(Pick.HEAD_TALL, tall).set(Pick.HEAD_WIDE, wide);
        }

        private Draft framed(Tube tube, int color, int brace, int back, int base) {
            return set(Pick.TUBE, tube).set(Pick.TUBE_COLOR, color).set(Pick.BRACE, brace).set(Pick.BACK, back).set(Pick.BASE, base);
        }

        private Draft in(Fabric fabric, Stitch stitch, int main, int insert, int thread) {
            return set(Pick.FABRIC, fabric).set(Pick.STITCH, stitch).set(Pick.MAIN, main).set(Pick.INSERT, insert).set(Pick.THREAD, thread);
        }

        private Draft piped(int how, int color) {
            return set(Pick.PIPING, how).set(Pick.PIPING_COLOR, color);
        }

        private Draft harness(int color) {
            return set(Pick.HARNESS, 1).set(Pick.HARNESS_COLOR, color);
        }

        private Draft badge(int what, int where, String emblem, String letters, int color) {
            design = design.lettered(letters);
            return set(Pick.BADGE, what).set(Pick.BADGE_AT, where).set(Pick.EMBLEM, Math.max(0, Arrays.asList(Stamp.EMBLEMS).indexOf(emblem))).set(Pick.BADGE_COLOR, color);
        }
    }
}
