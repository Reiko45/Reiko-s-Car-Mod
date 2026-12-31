package com.reiko.cars.bodykit;

import com.reiko.cars.bodykit.Dial.Behind;
import com.reiko.cars.bodykit.Dial.Make;
import com.reiko.cars.bodykit.Dial.Mount;
import com.reiko.cars.bodykit.Dial.Nose;
import com.reiko.cars.bodykit.Dial.Section;
import com.reiko.cars.bodykit.KitDesign.Draft;
import com.reiko.cars.bodykit.KitDesign.What;
import com.reiko.cars.bodykit.KitThing.Emblem;
import com.reiko.cars.bodykit.KitThing.Kind;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.DashDesign.Edge;
import com.reiko.cars.glass.Outline;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Grilles, bumpers and spoilers to start from. */
public enum KitPreset {
    // ---- grilles ----
    BRIGHTWORK(What.GRILLE, on -> on.set(Dial.FILL, Fill.BARS).set(Dial.PITCH, 1).set(Dial.THICK, 2).set(Dial.NOSE, Nose.ROUND).set(Dial.BOW, 1)),
    EGG_CRATE(What.GRILLE, on -> on.own(Outline.Preset.RECTANGLE.outline).set(Dial.FILL, Fill.GRID).set(Dial.PITCH, 2).set(Dial.THICK, 1).set(Dial.RIM, 3).set(Dial.PROUD, 2)
            .put(emblem(0, 32, 22, Emblem.SHIELD, Skin.CHROME))),
    /** Two of them, side by side. */
    KIDNEYS(What.GRILLE, on -> on.own(new Outline(new int[] {6, 0, 63, 0, 63, 60, 58, 63, 12, 63, 0, 50, 0, 8}, 5)).set(Dial.COUNT, 1).set(Dial.FILL, Fill.UPRIGHTS).set(Dial.PITCH, 0).set(Dial.THICK, 1)
            .set(Dial.RIM, 3).set(Dial.PROUD, 2).set(Dial.AROUND, Skin.PAINTED)),
    WIDE_MOUTH(What.GRILLE, on -> on.own(new Outline(new int[] {6, 0, 57, 0, 63, 14, 54, 63, 9, 63, 0, 14}, 2)).set(Dial.FILL, Fill.HONEYCOMB).set(Dial.PITCH, 3).set(Dial.THICK, 2).set(Dial.FRAME, Skin.GLOSS)
            .set(Dial.BARS, Skin.BLACK).set(Dial.RIM, 2).set(Dial.PROUD, 2).put(strip(0, 13, 96, 2, 2))),
    BILLET(What.GRILLE, on -> on.own(new Outline(new int[] {0, 10, 20, 0, 43, 0, 63, 10, 63, 53, 43, 63, 20, 63, 0, 53}, 2)).set(Dial.FILL, Fill.SLATS).set(Dial.PITCH, 1).set(Dial.THICK, 2)
            .set(Dial.FRAME, Skin.BRUSHED).set(Dial.BARS, Skin.BRUSHED).set(Dial.AROUND, Skin.BLACK).set(Dial.NOSE, Nose.POINTED).set(Dial.BOW, 2)),
    /** Somebody's idea of a joke, and it's not laughing. */
    SHARK_BITE(What.GRILLE, on -> on.own(new Outline(new int[] {0, 6, 14, 14, 32, 18, 49, 14, 63, 6, 60, 40, 48, 58, 32, 63, 15, 58, 3, 40}, 3)).set(Dial.FILL, Fill.TEETH).set(Dial.PITCH, 4).set(Dial.THICK, 5)
            .set(Dial.FRAME, Skin.ENAMEL).set(Dial.ACCENT, DashColor.RED).set(Dial.BARS, Skin.CHROME).set(Dial.RIM, 2).set(Dial.DEEP, 0).set(Dial.NOSE, Nose.ROUND).set(Dial.BOW, 3)),
    SUNRISE(What.GRILLE, on -> on.own(Outline.Preset.ARCH.outline).set(Dial.FILL, Fill.RAYS).set(Dial.PITCH, 5).set(Dial.THICK, 1).set(Dial.FRAME, Skin.GOLD).set(Dial.BARS, Skin.GOLD).set(Dial.ACCENT, DashColor.OXBLOOD)
            .set(Dial.AROUND, Skin.PAINTED).set(Dial.RIM, 3).set(Dial.PROUD, 3).set(Dial.LEAN, 2).put(emblem(0, 52, 20, Emblem.DISC, Skin.GOLD))),
    /** All welded up out of what was lying about. */
    SCRAPYARD(What.GRILLE, on -> on.own(Outline.Preset.RECTANGLE.outline).set(Dial.FILL, Fill.NONE).set(Dial.FRAME, Skin.STEEL).set(Dial.BARS, Skin.STEEL).set(Dial.AROUND, Skin.STEEL).set(Dial.THICK, 3)
            .set(Dial.BEHIND, Behind.MESH).set(Dial.RIM, 4).set(Dial.ACCENT, DashColor.ORANGE).bar(20, 0, 34, 63, 3, true).bar(52, 0, 64, 63, 3, true).bar(-96, 20, 96, 26, 3, false).bar(-96, 48, 96, 44, 3, false)
            .put(emblem(0, 32, 28, Emblem.SKULL, Skin.CHROME)).put(new KitThing(Kind.RIVETS, 0, 2, 96, 4, 0, 2, Skin.BRUSHED, false, 0))),
    /** For something that hasn't got a radiator to keep cool. */
    QUIET_ONE(What.GRILLE, on -> on.own(new Outline(new int[] {2, 22, 14, 14, 49, 14, 61, 22, 57, 46, 44, 52, 19, 52, 6, 46}, 5)).set(Dial.FILL, Fill.SOLID).set(Dial.BARS, Skin.GLOSS)
            .set(Dial.FRAME, Skin.PAINTED).set(Dial.RIM, 1).set(Dial.PROUD, 0).set(Dial.DEEP, 0).set(Dial.NOSE, Nose.ROUND).set(Dial.BOW, 2).put(strip(0, 26, 96, 2, 0)).put(strip(66, 26, 24, 2, 0).twice(true))),

    // ---- in front ----
    STREET(What.FRONT_BUMPER, on -> on.set(Dial.SECTION, Section.ROUND).set(Dial.SWELL, 1).out(3, 3, 3, 3, 2, 2, 1).put(new KitThing(Kind.HOLE, 36, 38, 20, 11, 1 + Outline.Preset.RECTANGLE.ordinal(), Fill.MESH.ordinal(), Skin.BLACK, true, -2))
            .put(hole(57, 37, 14, 12, Outline.Preset.ROUNDED, Fill.SOLID, Skin.BLACK)).put(lamp(57, 37, 9, 0, 0, Skin.BLACK)).put(KitThing.of(Kind.PLATE, 0, 29))),
    /** All chrome, with something to say. */
    BIG_CHROME(What.FRONT_BUMPER, on -> on.set(Dial.COVER, Skin.CHROME).set(Dial.SECTION, Section.ROUND).set(Dial.SWELL, 3).set(Dial.GAUGE, 2).top(23, 23, 22, 20, 18, 17, 18).bottom(44, 44, 44, 45, 45, 43, 41)
            .out(5, 5, 5, 5, 4, 3, 1).put(new KitThing(Kind.BULLET, 34, 33, 24, 24, 0, 0, Skin.CHROME, true, 0)).put(KitThing.of(Kind.PLATE, 0, 34))),
    TRACK_NOSE(What.FRONT_BUMPER, on -> on.set(Dial.EDGE, Edge.SHARP).set(Dial.SECTION, Section.CHIN).set(Dial.SWELL, 2).set(Dial.MESH, Skin.BLACK).set(Dial.PITCH, 3).top(14, 14, 14, 13, 12, 14, 16)
            .bottom(51, 51, 51, 51, 50, 50, 49).out(2, 2, 3, 4, 4, 3, 2).own(new Outline(new int[] {0, 0, 63, 0, 48, 63, 8, 63}, 1))
            .put(hole(0, 33, 58, 24, Outline.Preset.HEXAGON, Fill.HONEYCOMB, Skin.BLACK)).put(new KitThing(Kind.HOLE, 48, 32, 24, 24, KitThing.OWN, Fill.HONEYCOMB.ordinal(), Skin.BLACK, true, 0))
            .put(new KitThing(Kind.CANARD, 72, 24, 18, 8, 0, 0, Skin.CARBON, true, 4)).put(new KitThing(Kind.CANARD, 73, 36, 16, 9, 0, 0, Skin.CARBON, true, 4))
            .put(new KitThing(Kind.SPLITTER, 0, 50, 88, 3, 3, 1, Skin.CARBON, false, 0)).put(new KitThing(Kind.HOOK, 26, 44, 8, 8, 0, 2, Skin.ENAMEL, false, 0))),
    /** Cut high, so there's nothing for a rock to catch. */
    TRAIL_BOSS(What.FRONT_BUMPER, on -> on.set(Dial.COVER, Skin.STEEL).set(Dial.GAUGE, 4).set(Dial.EDGE, Edge.SHARP).set(Dial.SECTION, Section.CREASED).set(Dial.SWELL, 3).set(Dial.ACCENT, DashColor.RED).top(14, 14, 14, 15, 16, 16, 17)
            .bottom(42, 42, 42, 40, 35, 31, 28).out(6, 6, 6, 5, 3, 2, 1).put(new KitThing(Kind.HOOP, 0, 20, 58, 40, 0, 1, Skin.BLACK, false, 0)).put(new KitThing(Kind.HOOK, 34, 36, 12, 12, 0, 1, Skin.ENAMEL, true, 0))
            .put(new KitThing(Kind.BLOCK, 56, 25, 14, 9, 1, 1, Skin.BLACK, true, 0)).put(new KitThing(Kind.RIVETS, 0, 17, 60, 4, 0, 2, Skin.BRUSHED, false, 0)).put(KitThing.of(Kind.PLATE, 0, 29))),
    TUBE_WORK(What.FRONT_BUMPER, on -> on.set(Dial.MAKE, Make.TUBES).set(Dial.COVER, Skin.BLACK).set(Dial.GAUGE, 2).top(12, 12, 13, 14, 16, 18, 20).bottom(42, 42, 42, 41, 38, 35, 33).out(6, 6, 6, 5, 4, 2, 1)
            .put(lamp(14, 27, 17, 1, 2, Skin.BLACK)).put(lamp(38, 27, 17, 1, 2, Skin.BLACK))),
    /** From when they all had to take a knock at walking pace. */
    FIVE_MILE(What.FRONT_BUMPER, on -> on.set(Dial.COVER, Skin.BRUSHED).set(Dial.SECTION, Section.FLAT).set(Dial.EDGE, Edge.SHARP).set(Dial.GAUGE, 3).top(20, 20, 20, 20, 20, 20, 20).bottom(42, 42, 42, 42, 42, 42, 42)
            .out(11, 11, 11, 11, 10, 8, 5).put(new KitThing(Kind.PANEL, 0, 31, 96, 9, 1, 0, Skin.RUBBER, false, 0)).put(new KitThing(Kind.PANEL, 72, 31, 48, 9, 1, 0, Skin.RUBBER, true, 0))
            .put(new KitThing(Kind.GUARD, 30, 31, 8, 27, 0, 1, Skin.BLACK, true, 0)).put(new KitThing(Kind.BLOCK, 74, 24, 14, 6, 4, 0, Skin.BLACK, true, 0))),
    SMILE(What.FRONT_BUMPER, on -> on.set(Dial.SECTION, Section.ROUND).set(Dial.SWELL, 4).top(18, 17, 16, 14, 12, 12, 14).bottom(50, 50, 49, 47, 45, 44, 43).out(4, 4, 4, 4, 3, 2, 1).set(Dial.MESH, Skin.CHROME).set(Dial.PITCH, 2)
            .own(new Outline(new int[] {0, 6, 12, 18, 32, 24, 51, 18, 63, 6, 60, 34, 46, 56, 32, 63, 17, 56, 3, 34}, 4)).put(new KitThing(Kind.HOLE, 0, 32, 84, 24, KitThing.OWN, Fill.UPRIGHTS.ordinal(), Skin.CHROME, false, 0))
            .put(lamp(62, 32, 14, 0, 3, Skin.CHROME))),

    // ---- behind ----
    TIDY(What.REAR_BUMPER, on -> on.set(Dial.SECTION, Section.ROUND).set(Dial.SWELL, 1).out(3, 3, 3, 3, 2, 2, 1).put(KitThing.of(Kind.PLATE, 0, 29)).put(new KitThing(Kind.PANEL, 0, 45, 90, 6, 1, 0, Skin.PLASTIC, false, 0))
            .put(new KitThing(Kind.BLOCK, 52, 38, 16, 6, 3, 0, Skin.BLACK, true, 0))),
    BRIGHT_TAIL(What.REAR_BUMPER, on -> on.set(Dial.COVER, Skin.CHROME).set(Dial.SECTION, Section.ROUND).set(Dial.SWELL, 3).set(Dial.GAUGE, 2).top(20, 20, 20, 19, 18, 17, 18).bottom(42, 42, 42, 43, 43, 42, 40)
            .out(4, 4, 4, 4, 4, 3, 1).put(KitThing.of(Kind.PLATE, 0, 31)).put(new KitThing(Kind.GUARD, 34, 32, 9, 26, 0, 0, Skin.CHROME, true, 0))),
    DIFFUSER(What.REAR_BUMPER, on -> on.set(Dial.EDGE, Edge.SHARP).set(Dial.SECTION, Section.TUCKED).set(Dial.SWELL, 3).set(Dial.PITCH, 2).top(14, 14, 14, 14, 13, 13, 15).bottom(44, 44, 44, 48, 50, 50, 48).out(3, 3, 3, 4, 4, 2, 1)
            .put(new KitThing(Kind.FINS, 0, 44, 56, 26, 4, 0, Skin.CARBON, false, 0)).put(new KitThing(Kind.HOLE, 58, 34, 14, 20, 1 + Outline.Preset.SLANT.ordinal(), Fill.SLATS.ordinal(), Skin.BLACK, true, 0))
            .put(KitThing.of(Kind.PLATE, 0, 27)).put(new KitThing(Kind.BLOCK, 0, 40, 12, 6, 3, 2, Skin.CARBON, false, 0))),
    WORK_STEP(What.REAR_BUMPER, on -> on.set(Dial.COVER, Skin.STEEL).set(Dial.GAUGE, 4).set(Dial.EDGE, Edge.SHARP).set(Dial.SECTION, Section.STEPPED).set(Dial.SWELL, 3).top(16, 16, 16, 16, 16, 17, 18).bottom(44, 44, 44, 43, 40, 36, 33)
            .out(5, 5, 5, 5, 4, 2, 1).set(Dial.ACCENT, DashColor.RED).put(new KitThing(Kind.STEP, 0, 18, 88, 4, 0, 0, Skin.STEEL, false, 0)).put(KitThing.of(Kind.PLATE, 0, 33)).put(KitThing.of(Kind.BALL, 0, 18)).put(new KitThing(Kind.HOOK, 38, 37, 11, 11, 0, 1, Skin.ENAMEL, true, 0))
            .put(new KitThing(Kind.BLOCK, 60, 28, 10, 7, 0, 1, Skin.BLACK, true, 0))),
    TUBE_TAIL(What.REAR_BUMPER, on -> on.set(Dial.MAKE, Make.TUBES).set(Dial.COVER, Skin.BLACK).set(Dial.GAUGE, 2).top(14, 14, 14, 15, 16, 18, 20).bottom(40, 40, 40, 39, 37, 35, 33).out(5, 5, 5, 5, 4, 2, 1)
            .put(lamp(42, 27, 14, 3, 2, Skin.BLACK)).put(KitThing.of(Kind.PLATE, 0, 27))),
    /** One light, from side to side. */
    AFTERGLOW(What.REAR_BUMPER, on -> on.set(Dial.SECTION, Section.SCOOPED).set(Dial.SWELL, 3).out(4, 4, 4, 3, 3, 2, 1).top(13, 13, 13, 13, 12, 12, 14).bottom(50, 50, 50, 50, 50, 49, 47).put(strip(0, 20, 96, 2, 3)).put(strip(66, 20, 46, 2, 3).twice(true))
            .put(KitThing.of(Kind.PLATE, 0, 34)).put(new KitThing(Kind.PANEL, 56, 42, 30, 10, 1 + Outline.Preset.SLANT.ordinal(), 0, Skin.GLOSS, true, 0))),

    // ---- on the trunk ----
    DUCKTAIL(What.SPOILER, on -> on.top(44, 44, 44, 44, 45, 47, 50).bottom(40, 40, 40, 39, 38, 36, 33).out(5, 5, 5, 5, 5, 4, 3).set(Dial.WIDTH, 3)),
    LITTLE_LIP(What.SPOILER, on -> on.top(53, 53, 53, 53, 53, 54, 55).bottom(20, 20, 20, 19, 18, 17, 15).out(3, 3, 3, 3, 3, 2, 2).set(Dial.WIDTH, 3).set(Dial.WING, Skin.CARBON)),
    STREET_WING(What.SPOILER, on -> on.set(Dial.MOUNT, Mount.POSTS).top(30, 30, 30, 30, 30, 31, 32).bottom(32, 32, 32, 32, 32, 32, 32).out(3, 3, 3, 3, 3, 3, 3).set(Dial.PLATES, 2).set(Dial.ENDS, Skin.PAINTED).set(Dial.ANGLE, 3).put(strip(0, 32, 56, 2, 3))),
    TIME_ATTACK(What.SPOILER, on -> on.set(Dial.MOUNT, Mount.SWAN).set(Dial.WING, Skin.CARBON).set(Dial.LEGS, Skin.BRUSHED).set(Dial.ENDS, Skin.PAINTED).set(Dial.EDGE, Edge.SHARP).top(12, 12, 12, 14, 16, 16, 16).bottom(38, 38, 38, 36, 34, 34, 34)
            .out(6, 6, 6, 5, 4, 4, 4).set(Dial.WIDTH, 6).set(Dial.ANGLE, 6).set(Dial.CAMBER, 2).set(Dial.PLATES, 5).set(Dial.GURNEY, 1).own(Outline.Preset.RECTANGLE.outline)),
    BIPLANE(What.SPOILER, on -> on.set(Dial.MOUNT, Mount.POSTS).set(Dial.PLANES, 1).top(20, 20, 20, 20, 20, 20, 20).bottom(36, 36, 36, 36, 36, 36, 36).out(2, 2, 2, 2, 2, 2, 2).set(Dial.WIDTH, 5).set(Dial.PLATES, 5).set(Dial.ANGLE, 6)
            .set(Dial.LEG_PAIRS, 1).set(Dial.LEGS, Skin.CHROME).own(new Outline(new int[] {14, 0, 63, 0, 63, 44, 40, 63, 0, 63, 0, 26}, 3))),
    /** From a car that's been round a banked oval. */
    BOX_WING(What.SPOILER, on -> on.set(Dial.MOUNT, Mount.SIDES).set(Dial.EDGE, Edge.SHARP).top(14, 14, 14, 14, 14, 14, 14).bottom(34, 34, 34, 34, 34, 34, 34).out(5, 5, 5, 5, 5, 5, 5).set(Dial.WIDTH, 3).set(Dial.PLATES, 3).set(Dial.ANGLE, 4)
            .set(Dial.ENDS, Skin.PAINTED).own(new Outline(new int[] {30, 0, 63, 0, 63, 14, 46, 63, 0, 63, 6, 50}, 2)).put(emblem(96, 32, 12, Emblem.STAR, Skin.CHROME).twice(true))),
    ROCKET(What.SPOILER, on -> on.set(Dial.MOUNT, Mount.FIN).set(Dial.LEGS, Skin.ENAMEL).set(Dial.ACCENT, DashColor.RED).top(24, 25, 27, 29, 30, 30, 28).bottom(34, 33, 31, 28, 25, 22, 19).out(3, 3, 4, 5, 6, 7, 8).set(Dial.WIDTH, 3).set(Dial.ANGLE, 2)
            .set(Dial.PLATES, 1).set(Dial.ENDS, Skin.CHROME)),
    /** Out as far as there's any room, and rubber all round. */
    WHALE_TAIL(What.SPOILER, on -> on.top(40, 40, 40, 40, 41, 43, 46).bottom(50, 50, 50, 50, 48, 45, 41).out(12, 12, 12, 12, 11, 10, 8).set(Dial.WIDTH, 3).set(Dial.GURNEY, 1).set(Dial.ENDS, Skin.RUBBER)
            .put(new KitThing(Kind.STRAKE, 40, 30, 30, 8, 0, 0, Skin.PAINTED, true, 0)));

    public final What what;
    public final KitDesign design;

    KitPreset(What what, Consumer<Draft> draw) {
        this.what = what;
        Draft draft = new Draft(what);
        draw.accept(draft);
        this.design = draft.done();
    }

    private static KitThing emblem(int x, int y, int size, Emblem which, Skin skin) {
        return new KitThing(Kind.EMBLEM, x, y, size, size, which.ordinal(), 0, skin, false, 0);
    }

    private static KitThing strip(int x, int y, int w, int h, int lens) {
        return new KitThing(Kind.STRIP, x, y, w, h, lens, 0, Skin.BLACK, false, 0);
    }

    private static KitThing lamp(int x, int y, int size, int lens, int style, Skin skin) {
        return new KitThing(Kind.LAMP, x, y, size, size, lens, style, skin, x > 2, 0);
    }

    private static KitThing hole(int x, int y, int w, int h, Outline.Preset shape, Fill fill, Skin rim) {
        return new KitThing(Kind.HOLE, x, y, w, h, 1 + shape.ordinal(), fill.ordinal(), rim, x > 2, 0);
    }

    public Component displayName() {
        return Component.translatable("bodykit.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }

    /** Which of them {@code design} is, whatever it's called, or null if it's somebody's own. */
    @Nullable
    public static KitPreset of(KitDesign design) {
        for (KitPreset preset : values()) {
            if (preset.what == design.what && preset.design.code().equals(design.code())) {
                return preset;
            }
        }
        return null;
    }

    /** Those for {@code what}. */
    public static List<KitPreset> of(What what) {
        return Arrays.stream(values()).filter(preset -> preset.what == what).toList();
    }
}
