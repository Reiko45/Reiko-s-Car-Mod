package com.reiko.cars.sheet;

import java.util.ArrayList;
import java.util.List;

/** A few panels that are worked already, for showing what can be done with a sheet of metal, and for testing. */
public final class Samples {
    private Samples() {
    }

    /** One stroke straight from one point of {@code panel}'s pattern to another, in its pixels. */
    public static Stroke stroke(Panel panel, SheetTool tool, boolean mirrored, float x0, float y0, float x2, float y2, float width, float from, float to) {
        return stroke(panel, tool, Stroke.BOTH, mirrored, false, 4, x0, y0, (x0 + x2) / 2.0F, (y0 + y2) / 2.0F, x2, y2, width, from, to, 95);
    }

    public static Stroke stroke(Panel panel, SheetTool tool, int ends, boolean mirrored, boolean backward, int round, float x0, float y0, float x1, float y1, float x2, float y2, float width,
            float from, float to, int even) {
        return Stroke.of(tool, ends, mirrored, backward, round, new float[] {x0 / panel.width, y0 / panel.height}, new float[] {x1 / panel.width, y1 / panel.height},
                new float[] {x2 / panel.width, y2 / panel.height}, width, from, to, even);
    }

    /** A power bulge with a crease down either side of it, and a scoop on top. */
    public static PanelShape bulge(SheetMetal metal) {
        Panel p = Panel.HOOD;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.WHEEL, false, 12, 3, 12, 17, 6.0F, 0.8F, 2.4F), stroke(p, SheetTool.BEAD, true, 4, 1, 5.5F, 15, 0.7F, 0.4F, 0.4F),
                stroke(p, SheetTool.SCOOP, false, 8.5F, 4, 15.5F, 12, 0.0F, 1.8F, 1.8F)));
    }

    /** Folded to a point down the middle, with twin nostrils and louvers. */
    public static PanelShape spear(SheetMetal metal) {
        Panel p = Panel.HOOD;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.BRAKE, false, 12, 0, 12, 16, 7.0F, 0.6F, 2.6F), stroke(p, SheetTool.BRAKE, true, 5, 1, 3, 15, 2.2F, 0.4F, 1.6F),
                stroke(p, SheetTool.LOUVERS, true, 5.8F, 7, 9.2F, 14, 0.0F, 0.5F, 0.5F),
                stroke(p, SheetTool.SCOOP, Stroke.BOTH, true, false, 7, 7, 1.5F, 8, 3, 9.4F, 5.5F, 0.0F, 1.1F, 1.1F, 95)));
    }

    /** A big box of a scoop, that opens to the windshield, and a fin either side. */
    public static PanelShape shaker(SheetMetal metal) {
        Panel p = Panel.HOOD;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.SCOOP, Stroke.BOTH, false, true, 0, 7, 3, 12, 8, 17, 15.5F, 0.0F, 3.4F, 3.4F, 95), stroke(p, SheetTool.FIN, true, 3, 1, 3, 15, 0.0F, 0.6F, 2.0F),
                stroke(p, SheetTool.RIVETS, true, 5, 1.5F, 5, 14.5F, 0.0F, 0.0F, 0.0F)));
    }

    /** Cut open for an engine, with a rolled edge round it. */
    public static PanelShape open(SheetMetal metal) {
        Panel p = Panel.HOOD;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.WHEEL, true, 6, 1, 6, 15, 3.4F, 1.0F, 1.6F), stroke(p, SheetTool.SNIPS, false, 8, 4, 16, 13, 0.0F, 0.0F, 0.0F),
                stroke(p, SheetTool.BEAD, false, 7, 2.6F, 17, 2.6F, 0.7F, -0.4F, -0.4F)));
    }

    /** Wide and round, all the way round the wheels. */
    public static PanelShape flares(SheetMetal metal) {
        Panel p = Panel.FENDERS;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.WHEEL, false, 3, 5.8F, 25, 5.8F, 4.6F, 2.6F, 2.6F), stroke(p, SheetTool.BEAD, false, 3, 5.2F, 25, 5.2F, 0.6F, 0.4F, 0.4F)));
    }

    /** Boxes, folded sharp, and riveted on. */
    public static PanelShape boxes(SheetMetal metal) {
        Panel p = Panel.FENDERS;
        List<Stroke> strokes = new ArrayList<>(List.of(stroke(p, SheetTool.BRAKE, false, 2, 4.0F, 26, 4.0F, 2.6F, 2.8F, 2.8F), stroke(p, SheetTool.BRAKE, false, 2, 6.0F, 26, 6.0F, 2.4F, 2.4F, 2.4F)));
        strokes.add(stroke(p, SheetTool.RIVETS, false, 2.5F, 0.9F, 25.5F, 0.9F, 0.0F, 0.0F, 0.0F));
        return PanelShape.of(p, metal, strokes);
    }

    /** Swelling toward the back of each wheel, with a scoop for the brakes on the back ones and slots on the front. */
    public static PanelShape hips(SheetMetal metal) {
        Panel p = Panel.FENDERS;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.WHEEL, Stroke.BOTH, false, false, 4, 4, 5.6F, 15, 4.4F, 24, 4.2F, 4.2F, 0.4F, 3.2F, 95),
                stroke(p, SheetTool.SCOOP, Stroke.REAR, false, false, 5, 4, 1.4F, 6, 3, 9, 4.6F, 0.0F, 1.8F, 1.8F, 95),
                stroke(p, SheetTool.LOUVERS, Stroke.FRONT, false, false, 4, 18, 1, 21, 3, 25, 4.6F, 0.0F, 0.6F, 0.6F, 95)));
    }

    /** A door with a crease all along it that comes out further toward the back, and a bead under that. */
    public static PanelShape creased(SheetMetal metal) {
        Panel p = Panel.DOOR;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.BRAKE, false, 0, 6.4F, 18, 5.2F, 3.0F, 0.6F, 1.5F), stroke(p, SheetTool.BEAD, false, 0.6F, 10.2F, 17.4F, 10.2F, 0.6F, 0.4F, 0.4F)));
    }

    /** One that swells toward the back wheels, with a scoop in it that feeds the brakes and slots ahead of that. */
    public static PanelShape breather(SheetMetal metal) {
        Panel p = Panel.DOOR;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.WHEEL, Stroke.BOTH, false, false, 4, 3, 8, 11, 7.4F, 18, 7, 4.4F, 0.4F, 1.9F, 95),
                stroke(p, SheetTool.SCOOP, Stroke.BOTH, false, false, 4, 11.5F, 5.4F, 14, 7, 17, 9, 0.0F, 1.5F, 1.5F, 95), stroke(p, SheetTool.LOUVERS, false, 5, 5.6F, 9.5F, 9, 0.0F, 0.5F, 0.5F)));
    }

    /** One that's all plates and rivets. */
    public static PanelShape riveted(SheetMetal metal) {
        Panel p = Panel.DOOR;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.RIVETS, false, 1, 1, 17, 1, 0.0F, 0.0F, 0.0F), stroke(p, SheetTool.RIVETS, false, 1, 11, 17, 11, 0.0F, 0.0F, 0.0F),
                stroke(p, SheetTool.BEAD, false, 1.6F, 2.4F, 16.4F, 9.8F, 0.7F, 0.4F, 0.4F), stroke(p, SheetTool.BEAD, false, 1.6F, 9.8F, 16.4F, 2.4F, 0.7F, 0.4F, 0.4F)));
    }

    /** A roof with a bubble over either seat, for a helmet each, and a dip between them. */
    public static PanelShape bubbles(SheetMetal metal) {
        Panel p = Panel.ROOF;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.WHEEL, true, 6.4F, 4, 6.4F, 15, 5.0F, 1.7F, 1.3F)));
    }

    /** Four long ribs, a scoop over the windshield, and a row of rivets along the back. */
    public static PanelShape ribs(SheetMetal metal) {
        Panel p = Panel.ROOF;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.BRAKE, true, 3.6F, 2, 3.6F, 16, 1.5F, 0.8F, 0.8F), stroke(p, SheetTool.BRAKE, true, 7.4F, 2, 7.4F, 16, 1.5F, 0.8F, 0.8F),
                stroke(p, SheetTool.SCOOP, false, 9.4F, 2.4F, 14.6F, 8, 0.0F, 1.9F, 1.9F), stroke(p, SheetTool.RIVETS, false, 2, 17.2F, 22, 17.2F, 0.0F, 0.0F, 0.0F)));
    }

    /** Cut open from side to side, with a rolled edge round it: nothing but sky. */
    public static PanelShape skylight(SheetMetal metal) {
        Panel p = Panel.ROOF;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.SNIPS, false, 5, 5, 19, 12, 0.0F, 0.0F, 0.0F), stroke(p, SheetTool.BEAD, false, 4, 4, 20, 4, 0.6F, 0.4F, 0.4F),
                stroke(p, SheetTool.BEAD, false, 4, 13, 20, 13, 0.6F, 0.4F, 0.4F)));
    }

    /** A trunk lid whose back edge is turned up into a tail. */
    public static PanelShape ducktail(SheetMetal metal) {
        Panel p = Panel.TRUNK;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.BRAKE, false, 0, 15.8F, 24, 15.8F, 5.0F, 2.9F, 2.9F), stroke(p, SheetTool.BEAD, true, 4.5F, 1.5F, 4.5F, 10, 0.6F, 0.4F, 0.4F)));
    }

    /** Six rows of louvers, pressed the way they did it for the salt flats. */
    public static PanelShape slots(SheetMetal metal) {
        Panel p = Panel.TRUNK;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.LOUVERS, true, 2.6F, 3, 6, 13.5F, 0.0F, 0.6F, 0.6F), stroke(p, SheetTool.LOUVERS, true, 7.4F, 3, 11, 13.5F, 0.0F, 0.6F, 0.6F)));
    }

    /** A pair of fins that get taller toward the tail, and a crease down the middle. */
    public static PanelShape fins(SheetMetal metal) {
        Panel p = Panel.TRUNK;
        return PanelShape.of(p, metal, List.of(stroke(p, SheetTool.FIN, true, 2.4F, 3, 1.4F, 15.6F, 0.0F, 0.5F, 3.0F), stroke(p, SheetTool.BRAKE, false, 12, 0, 12, 16, 3.6F, 0.4F, 1.3F)));
    }

    /** Every one of them in {@code metal}, a kind after another. */
    public static List<PanelShape> all(SheetMetal metal) {
        return List.of(bulge(metal), spear(metal), shaker(metal), open(metal), flares(metal), boxes(metal), hips(metal), creased(metal), breather(metal), riveted(metal), bubbles(metal), ribs(metal),
                skylight(metal), ducktail(metal), slots(metal), fins(metal));
    }

    /** What a first try comes out like. */
    public static PanelShape shaky(PanelShape shape) {
        return PanelShape.of(shape.panel, shape.metal, shape.strokes.stream().map(stroke -> stroke.withEven(12)).toList());
    }
}
