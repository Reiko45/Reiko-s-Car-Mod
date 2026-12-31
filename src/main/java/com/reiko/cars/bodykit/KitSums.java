package com.reiko.cars.bodykit;

import com.reiko.cars.custom.PartDesign;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * What a grille, a bumper or a spoiler of somebody's own weighs, takes to make, and does for a car: how much air gets in, how much of it's pushed along or down, and
 * how hard a knock it keeps off. It's worked out for a middling sort of car, whatever it goes on, as every other part's numbers are.
 */
public final class KitSums {
    /** How far apart two points on the board are, on a middling car, in the model's pixels. */
    private static final float ACROSS = 13.0F * 0.8F / KitDesign.CORNER;
    private static final float DOWN = 0.13F;
    /** The angle a wing's best at, in degrees: any steeper, and the air lets go of it. */
    public static final float STALLS = 16.0F;

    public final float mass;
    public final float worth;
    public final float cool;
    public final float drag;
    public final float armor;
    public final float press;
    public final float rough;
    /** How much of it is open, 0 to 1: a grille, or a bumper with all that's cut out of it. */
    public final float open;
    /** Whether a spoiler's steeper than does it any good. */
    public final boolean stalled;
    private final Map<String, Integer> takes = new HashMap<>();

    KitSums(KitDesign design) {
        float mass = 0.0F;
        float worth = 3.0F;
        float cool = 0.0F;
        float drag = 0.0F;
        float armor = 0.0F;
        float press = 0.0F;
        float rough = 0.0F;
        float open = 0.0F;
        boolean stalled = false;
        float gauge = 0.7F + 0.32F * design.get(Dial.GAUGE);
        switch (design.what) {
            case GRILLE -> {
                Skin frame = design.skin(Dial.FRAME);
                Skin bars = design.skin(Dial.BARS);
                Skin around = design.skin(Dial.AROUND);
                float shape = design.own.area() * (design.get(Dial.COUNT) == 0 ? 1.0F : 0.94F);
                float laid = 0.0F;
                for (KitDesign.Bar bar : design.bars) {
                    laid += Math.hypot(bar.x1() - bar.x0(), (bar.y1() - bar.y0())) * bar.wide() * (bar.both() ? 2.0F : 1.0F) * 0.8F / (KitDesign.HALF * 2.0F * KitDesign.TALL);
                }
                float through = design.fill().open(KitShapes.pitch(design), KitShapes.thick(design)) * Math.max(0.1F, 1.0F - laid);
                open = shape * through;
                float bowed = design.get(Dial.NOSE) == 0 ? 0.0F : design.get(Dial.BOW) / 7.0F;
                cool = -0.12F + 0.24F * (float) Math.pow(open, 0.75F);
                drag = -0.02F + 0.032F * open - (design.get(Dial.NOSE) == Dial.Nose.HOLLOW.ordinal() ? -0.004F : 0.006F) * bowed;
                float metal = shape * (1.0F - through);
                mass = 0.5F + 1.6F * (0.5F + 0.12F * design.get(Dial.RIM)) * frame.heavy + 4.5F * metal * bars.heavy + 2.2F * (1.0F - shape) * around.heavy;
                armor = Math.min(0.04F, 0.006F + 0.05F * metal * bars.tough);
                worth += 2.0F + frame.worth + bars.worth + 0.5F * around.worth + design.bars.size() * 0.3F;
                take(frame, 1.0F + 0.12F * design.get(Dial.RIM));
                take(bars, 1.0F + 2.4F * metal);
                take(around, 1.4F * (1.0F - shape));
            }
            case FRONT_BUMPER, REAR_BUMPER -> {
                boolean front = design.what == KitDesign.What.FRONT_BUMPER;
                Skin cover = design.skin(Dial.COVER);
                float area = 0.0F;
                float blunt = 0.0F;
                float low = 0.0F;
                for (int x = 0; x < KitDesign.HALF; x += 4) {
                    float tall = design.bottomAt(x + 2.0F) - design.topAt(x + 2.0F);
                    area += tall * 4.0F * 2.0F;
                    blunt += x < KitDesign.CORNER ? design.outAt(x + 2.0F) * 4.0F / KitDesign.CORNER : 0.0F;
                    low += x < KitDesign.CORNER ? design.bottomAt(x + 2.0F) * 4.0F / KitDesign.CORNER : 0.0F;
                }
                float holes = 0.0F;
                float through = 0.0F;
                for (KitThing thing : design.things) {
                    if (thing.kind() == KitThing.Kind.HOLE && !design.isTubes()) {
                        float cut = thing.outline(design.own).area() * thing.w() * thing.h() * (thing.both() ? 2.0F : 1.0F);
                        holes += cut;
                        through += cut * thing.fill().open(KitShapes.pitch(design), KitShapes.thick(design));
                        worth += 0.8F;
                    }
                }
                holes = Math.min(holes, area * 0.8F);
                open = Math.min(0.8F, through / area);
                float whole = area / (KitDesign.HALF * 2.0F * (KitDesign.BOTTOM - KitDesign.TOP));
                float metal = (area - holes) / (KitDesign.HALF * 2.0F * (KitDesign.BOTTOM - KitDesign.TOP));
                Dial.Section section = design.section();
                float stiff = 1.0F + (section == Dial.Section.FLAT ? 0.0F : 0.03F * design.get(Dial.SWELL)) + (section == Dial.Section.RIBBED ? 0.1F : 0.0F);
                if (design.isTubes()) {
                    metal = 0.75F + 0.25F * whole;
                    mass = 7.0F * metal * gauge * cover.heavy;
                    armor = 0.055F * gauge * gauge * cover.tough * metal;
                    drag += 0.004F;
                    rough += 0.012F;
                    open = 0.6F;
                    cool += front ? 0.02F : 0.0F;
                    take(cover, 3.0F * gauge);
                } else {
                    mass = 8.4F * metal * gauge * cover.heavy;
                    armor = 0.052F * metal * gauge * gauge * cover.tough * stiff;
                    cool += front ? 0.11F * open : 0.01F * open;
                    drag += 0.012F * open - 0.008F * Math.min(1.0F, whole) + (section == Dial.Section.TUCKED ? 0.003F : 0.0F);
                    take(cover, 3.4F * Math.max(0.5F, metal) * gauge);
                }
                armor *= 1.0F + 0.012F * blunt; // (there's more to crush)
                drag += 0.0011F * Math.max(0.0F, blunt - 2.0F);
                // One that hangs low holds the air down on the road, and catches on whatever's there; one that's cut high doesn't do either.
                float hangs = (low - KitDesign.BOTTOM) / 15.0F;
                press += front && !design.isTubes() ? 0.012F * hangs : 0.0F;
                rough += hangs < 0.0F ? -0.035F * hangs : -0.03F * hangs;
                worth += 3.0F + cover.worth * 1.5F + mass * 0.12F;
                worth += holes > 0.0F ? design.skin(Dial.MESH).worth * 0.5F : 0.0F;
                if (holes > 0.0F && !design.isTubes()) {
                    take(design.skin(Dial.MESH), 0.5F + 3.0F * holes / area);
                }
            }
            case SPOILER -> {
                Skin wing = design.skin(Dial.WING);
                Skin legs = design.skin(Dial.LEGS);
                Skin ends = design.skin(Dial.ENDS);
                float wide = KitShapes.width(design);
                float chord = 0.0F;
                float high = 0.0F;
                for (int x = 0; x < KitDesign.HALF; x += 8) {
                    chord += KitShapes.chord(design, x + 4.0F) * 8.0F / KitDesign.HALF;
                    high += KitShapes.height(design, x + 4.0F) * 8.0F / KitDesign.HALF;
                }
                float area = chord / 4.4F * wide; // (against an ordinary wing)
                Dial.Mount mount = design.mount();
                float plates = design.get(Dial.PLATES) / 7.0F;
                if (mount == Dial.Mount.DECK) {
                    // It only tips the air up as it leaves.
                    float kick = high / Math.max(1.0F, chord);
                    press = 0.034F * Math.min(1.5F, high / 2.0F) * Mth.clamp(1.25F - Math.abs(kick - 0.45F), 0.5F, 1.2F) * wide;
                    drag = 0.0018F * high * Math.max(1.0F, kick * 1.4F) - 0.002F;
                    mass = (1.0F + 1.7F * area + 1.0F * high * wide) * gauge * wing.heavy;
                } else {
                    float angle = design.get(Dial.ANGLE) * KitDesign.DEGREES;
                    float camber = design.get(Dial.CAMBER);
                    float past = Math.max(0.0F, angle - STALLS - 2.0F * design.get(Dial.PLANES));
                    stalled = past > 0.0F;
                    float lift = Math.min(angle, STALLS + 2.0F * design.get(Dial.PLANES)) / STALLS * (1.0F - 0.045F * past) + 0.13F * camber;
                    // In the air that comes down off the roof, a low one doesn't get much.
                    float clean = Mth.clamp(0.52F + 0.085F * high, 0.5F, 1.08F);
                    float planes = 1.0F + 0.24F * design.get(Dial.PLANES);
                    float ended = 1.0F + 0.16F * plates + (mount == Dial.Mount.SIDES ? 0.08F : 0.0F);
                    press = 0.053F * area * (0.08F + lift) * clean * planes * ended + 0.005F * design.get(Dial.GURNEY);
                    drag = 0.004F + 0.02F * area * (angle / STALLS) * (angle / STALLS) * planes + 0.0035F * design.get(Dial.GURNEY) + 0.002F * plates;
                    drag += switch (mount) {
                        case SWAN -> 0.0F; // (the under side's what does the work, and it's clear of them)
                        case SIDES -> 0.001F;
                        default -> 0.0015F * (mount == Dial.Mount.FIN ? 1 : design.get(Dial.LEG_PAIRS) + 1);
                    };
                    press *= mount == Dial.Mount.SWAN ? 1.05F : 1.0F;
                    int posts = mount == Dial.Mount.SIDES ? 0 : mount == Dial.Mount.FIN ? 1 : 2 * (design.get(Dial.LEG_PAIRS) + 1);
                    mass = (0.6F + 3.4F * area * (1.0F + 0.5F * design.get(Dial.PLANES))) * gauge * wing.heavy + posts * 0.12F * high * legs.heavy;
                    worth += posts * 0.5F + legs.worth * 0.4F;
                    if (posts > 0) {
                        take(legs, 0.3F * posts + 0.4F);
                    }
                }
                press = Math.min(press, 0.115F);
                drag = Math.min(drag, 0.06F);
                if (design.get(Dial.PLATES) > 0 || mount == Dial.Mount.SIDES) {
                    mass += (0.5F + 1.2F * plates) * ends.heavy;
                    worth += 1.0F + ends.worth * 0.5F;
                    take(ends, 0.6F + plates);
                }
                worth += 2.0F + wing.worth * (1.0F + 0.4F * design.get(Dial.PLANES));
                take(wing, (1.0F + 1.7F * area) * (0.7F + 0.3F * gauge) * (1.0F + 0.4F * design.get(Dial.PLANES)));
            }
        }
        for (KitThing thing : design.things) {
            int count = thing.both() ? 2 : 1;
            float size = thing.w() * thing.h();
            Skin skin = thing.skin();
            switch (thing.kind()) {
                case HOLE, PLATE -> worth += 0.3F;
                case PANEL -> {
                    mass += size * 0.0008F * skin.heavy * count;
                    worth += (0.5F + 0.4F * skin.worth) * count;
                    take(skin, size / 1400.0F * count);
                }
                case LAMP, BLOCK -> {
                    mass += 0.4F * count;
                    worth += 2.5F * count;
                    takes.merge("glowstone", count, Integer::sum);
                    takes.merge("glass", 1, Integer::sum);
                }
                case STRIP -> {
                    mass += 0.2F * count;
                    worth += 2.0F * count;
                    takes.merge("glowstone", 1, Integer::sum);
                }
                case EMBLEM -> {
                    mass += 0.2F;
                    worth += 1.0F + skin.worth * 0.3F;
                    takes.merge("nugget", 2, Integer::sum);
                }
                case RIVETS -> {
                    mass += 0.1F * count;
                    worth += 0.5F * count;
                    takes.merge("nugget", count, Integer::sum);
                }
                case HOOK -> {
                    mass += 0.8F * count;
                    armor += 0.002F * count;
                    worth += count;
                    takes.merge("nugget", 3 * count, Integer::sum);
                }
                case GUARD -> {
                    mass += 0.045F * thing.h() * skin.heavy * count;
                    armor += 0.006F * skin.tough * thing.h() / 28.0F * count;
                    worth += (1.0F + skin.worth * 0.3F) * count;
                    take(skin, 0.45F * count);
                }
                case BULLET -> {
                    float big = thing.w() / 20.0F;
                    mass += 1.6F * big * big * skin.heavy * count;
                    armor += 0.006F * big * skin.tough * count;
                    drag += 0.0012F * big * count;
                    worth += (1.5F + skin.worth * 0.4F) * count;
                    take(skin, 0.7F * big * count);
                }
                case CANARD -> {
                    float big = thing.w() / 20.0F;
                    mass += 0.2F * big * skin.heavy * count;
                    press += 0.0028F * big * (1.0F + Math.abs(thing.slant()) / 7.0F) * count;
                    drag += 0.0009F * big * (1.0F + Math.abs(thing.slant()) / 5.0F) * count;
                    worth += (1.0F + skin.worth * 0.3F) * count;
                    take(skin, 0.25F * count);
                }
                case HOOP -> {
                    float big = (thing.w() + thing.h()) / 92.0F;
                    mass += 5.5F * big * (1 + thing.style()) * skin.heavy;
                    armor += 0.028F * big * (1 + 0.5F * thing.style()) * skin.tough;
                    drag += 0.006F * big;
                    worth += 3.0F + skin.worth;
                    take(skin, 2.0F * big + thing.style());
                }
                case SPLITTER -> {
                    float far = thing.shape() + 1.0F;
                    mass += 0.4F * far * skin.heavy;
                    press += (0.006F + 0.0055F * far) * thing.w() / 72.0F;
                    drag += 0.0011F * far;
                    rough -= 0.004F * far;
                    worth += 2.0F + skin.worth * 0.6F;
                    take(skin, 0.6F + 0.2F * far);
                }
                case FINS -> {
                    float fins = thing.shape() + 2.0F;
                    mass += 0.25F * fins * skin.heavy;
                    press += Math.min(0.05F, 0.0085F * fins * thing.h() / 22.0F * (0.5F + thing.w() / 96.0F));
                    drag += 0.0012F * fins * thing.h() / 22.0F;
                    worth += 1.5F + skin.worth * 0.6F;
                    take(skin, 0.3F * fins);
                }
                case STEP -> {
                    mass += 0.07F * thing.w() * skin.heavy;
                    armor += 0.012F * skin.tough;
                    worth += 1.5F;
                    take(skin, 1.0F);
                }
                case BALL -> {
                    mass += 3.0F;
                    worth += 3.0F;
                    takes.merge("iron", 2, Integer::sum);
                }
                case STRAKE -> {
                    mass += 0.15F * skin.heavy * count;
                    press += 0.0008F * count;
                    worth += 0.8F * count;
                    take(skin, 0.2F * count);
                }
            }
        }
        this.mass = Math.max(0.4F, mass);
        this.worth = worth;
        this.cool = round(Mth.clamp(cool, -0.12F, 0.12F));
        this.drag = round(Mth.clamp(drag, -0.02F, 0.08F));
        this.armor = round(Math.min(design.what == KitDesign.What.REAR_BUMPER ? 0.13F : 0.26F, (design.what == KitDesign.What.REAR_BUMPER ? 0.62F : 1.0F) * armor));
        this.press = round(Mth.clamp(press, 0.0F, 0.12F));
        this.rough = round(Mth.clamp(rough, -0.03F, 0.03F));
        this.open = open;
        this.stalled = stalled;
    }

    private static float round(float much) {
        return Math.round(much * 500.0F) / 500.0F;
    }

    private final Map<Skin, Float> skins = new java.util.EnumMap<>(Skin.class);

    private void take(Skin skin, float much) {
        skins.merge(skin, much, Float::sum);
    }

    Map<String, Float> stats() {
        Map<String, Float> out = new HashMap<>();
        put(out, "cool", cool);
        put(out, "drag", drag);
        put(out, "armor", armor);
        put(out, "press", press);
        put(out, "rough", rough);
        return out;
    }

    private static void put(Map<String, Float> to, String name, float much) {
        if (much != 0.0F) {
            to.put(name, much);
        }
    }

    /** What it takes to make one. */
    List<SizedIngredient> materials() {
        Map<String, Integer> all = new java.util.LinkedHashMap<>();
        float iron = 1.0F;
        for (Map.Entry<Skin, Float> each : skins.entrySet()) {
            float much = each.getValue();
            switch (each.getKey()) {
                case CARBON -> all.merge("minecraft:coals", count(much * 1.6F), Integer::sum);
                case PLASTIC, RUBBER -> all.merge("c:slime_balls", count(much * 0.6F), Integer::sum);
                case GOLD -> {
                    all.merge("c:ingots/gold", count(much * 0.5F), Integer::sum);
                    iron += much * 0.5F;
                }
                case COPPER -> all.merge("c:ingots/copper", count(much), Integer::sum);
                case WOOD -> all.merge("minecraft:planks", count(much), Integer::sum);
                case CHROME -> {
                    all.merge("c:gems/quartz", count(much * 0.4F), Integer::sum);
                    iron += much;
                }
                case ENAMEL -> {
                    all.merge("c:dyes", 1, Integer::sum);
                    iron += much;
                }
                default -> iron += much * (each.getKey() == Skin.STEEL ? 1.4F : 1.0F);
            }
        }
        List<SizedIngredient> out = new ArrayList<>();
        out.add(PartDesign.some("c:ingots/iron", count(iron + takes.getOrDefault("iron", 0))));
        all.forEach((tag, count) -> out.add(PartDesign.some(tag, count)));
        extra(out, "c:nuggets/iron", "nugget", 1);
        extra(out, "c:dusts/glowstone", "glowstone", 1);
        extra(out, "c:glass_blocks", "glass", 2);
        return out;
    }

    private void extra(List<SizedIngredient> to, String tag, String what, int each) {
        int count = takes.getOrDefault(what, 0);
        if (count > 0) {
            to.add(PartDesign.some(tag, Math.min(16, (count + each - 1) / each)));
        }
    }

    private static int count(float much) {
        return Math.clamp(Math.round(much), 1, 24);
    }
}
