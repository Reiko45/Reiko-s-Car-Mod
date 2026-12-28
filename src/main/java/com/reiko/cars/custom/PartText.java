package com.reiko.cars.custom;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

/** A part's numbers in words, for its tooltip, the Parts Bench and the panel you get looking at a car with a part in your hand. */
public final class PartText {
    private PartText() {
    }

    /** One line for each thing worth knowing about {@code part}, made to {@code grade}. */
    public static List<Component> stats(CustomPart part, Grade grade) {
        return stats(part, grade, Rust.CLEAN);
    }

    /** The same, as {@code rust}y as it is. */
    public static List<Component> stats(CustomPart part, Grade grade, int rust) {
        List<Component> out = new ArrayList<>();
        float good = (part.kind().graded ? grade.quality : 1.0F) * Rust.quality(rust);
        if (part.stat("hp") > 0) {
            line(out, "hp", Math.round(part.stat("hp") * good));
            if (part.stat("size") > 0) {
                line(out, "size", (int) part.stat("size"));
            }
            line(out, part.stat("fuel") == 1 ? "diesel" : part.stat("fuel") == 2 ? "electric" : "gasoline");
            if (part.stat("air") > 0) {
                line(out, "air_cooled");
            }
        }
        share(out, "power", part.stat("power") * good);
        if (part.kind() == PartKind.BOOST) {
            share(out, "heat", part.stat("heat") * 0.5F);
        }
        if (part.kind() == PartKind.RADIATOR) {
            line(out, "radiator", Math.round(part.stat("cool") * good));
        } else {
            share(out, "cool", part.stat("cool"));
        }
        if (part.kind() == PartKind.BATTERY || part.kind() == PartKind.ALTERNATOR) {
            line(out, part.kind() == PartKind.BATTERY ? "battery" : "charging", Math.round(part.stat("charge") * good * (part.kind() == PartKind.BATTERY ? 1 : 100)));
        }
        if (part.stat("shots") > 0) {
            line(out, "shots", Math.round(part.stat("shots") / 20.0F));
        }
        if (part.stat("tank") > 0) {
            line(out, part.isPack() ? "pack" : "tank", Math.round(part.stat("tank") * (part.isPack() ? 10_000 : 1)));
        }
        if (part.stat("rating") > 0) {
            line(out, part.kind() == PartKind.PUMP ? "feeds" : "takes", Math.round(part.stat("rating") * good));
        }
        if (part.stat("traction") > 0) {
            line(out, "traction", Math.round(part.stat("traction") * good * 100));
        }
        if (part.stat("loss") > 0) {
            share(out, "loss", -part.stat("loss"));
        }
        if (part.stat("brake") > 0) {
            line(out, "brake", Math.round(part.stat("brake") * good * 100));
        }
        if (part.kind() == PartKind.STEERING) {
            line(out, "steering", Math.round(part.stat("turn") * good * 100));
        } else {
            share(out, "turn", part.stat("turn"));
        }
        if (part.kind() == PartKind.TIRE) {
            line(out, "grip", Math.round(part.stat("grip", 1.0F) * 100));
            share(out, "wet", part.stat("wet"));
        } else {
            share(out, "grip_more", part.stat("grip"));
        }
        share(out, "snow", part.stat("snow"));
        share(out, "rough", part.stat("rough") * (part.kind() == PartKind.TIRE || part.kind() == PartKind.RIM ? 4 : 1));
        if (part.stat("lift") != 0) {
            out.add(Component.translatable(part.stat("lift") > 0 ? "part_stat.reikocars.lift" : "part_stat.reikocars.lowers"));
        }
        if (part.stat("wide") > 0) {
            line(out, "wide");
        }
        if (part.stat("flames") > 0) {
            line(out, "flames");
        }
        share(out, "down", part.stat("down"));
        share(out, "drag", part.stat("drag"));
        share(out, "armor", part.stat("armor"));
        share(out, "carry", part.stat("carry"));
        if (part.stat("rows") > 0) {
            line(out, "rows", (int) part.stat("rows") * 9);
        }
        line(out, "mass", Math.round(part.mass() * (part.kind().graded ? grade.mass : 1.0F)));
        return out;
    }

    private static void line(List<Component> out, String name, Object... values) {
        out.add(Component.translatable("part_stat.reikocars." + name, values));
    }

    /** A share more or less: "+5% power". */
    private static void share(List<Component> out, String name, float share) {
        int percent = Math.round(share * 100);
        if (percent != 0) {
            out.add(Component.translatable("part_stat.reikocars." + name, (percent > 0 ? "+" : "") + percent));
        }
    }
}
