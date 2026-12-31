package com.reiko.cars.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.reiko.cars.car.CarType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * One of the frames a custom car is built on: how big it is, and where on it everything goes. Measured in model pixels (16 to a
 * block): x to the car's right, y up from the ground, z to its back. Read from {@code data/reikocars/custom/frames.json}, which
 * {@code tools/models/custom.py --sizes} writes with the models.
 *
 * <p>Or what's under the skin of a ready-made car, and can be swapped: its engine, its suspension and its wheels. Those are in
 * {@code restomods.json}, which {@code tools/models/restomods.py} writes; see {@link Restomod}.
 */
public final class FrameKind {
    /**
     * One copy of a part: which of the part's models it takes, where it goes, and whether it's mirrored or turned about. On a
     * motorcycle's fork it also leans back, by {@code tilt} degrees.
     */
    public record Place(String model, float x, float y, float z, boolean mirrored, boolean turned, float tilt, @Nullable Bend bend) {
        Place(String model, float x, float y, float z, boolean mirrored, boolean turned) {
            this(model, x, y, z, mirrored, turned, 0.0F, null);
        }

        Place(String model, float x, float y, float z, boolean mirrored, boolean turned, float tilt) {
            this(model, x, y, z, mirrored, turned, tilt, null);
        }

        /** The same, that bends what goes there to fit a body of somebody's own design. */
        Place bent(Bend bend) {
            return new Place(model, x, y, z, mirrored, turned, tilt, bend);
        }

        /** The same, for another size of what goes there. */
        Place as(String model) {
            return new Place(model, x, y, z, mirrored, turned, tilt, bend);
        }

        /** The shape {@code part} has here. */
        PartMesh mesh(String part) {
            return fitting(PartMesh.of(part, model));
        }

        public PartMesh fitting(PartMesh mesh) {
            return bend == null ? mesh : bend.of(mesh);
        }

        /** Where a point of a panel is once that's been made to fit here, going by where it was on the panel as it's made. */
        public float[] fitting(float x, float y, float z) {
            return bend == null ? new float[] {x, y, z} : bend.point(x, y, z);
        }
    }

    /** What a place does to what goes there, on a body of somebody's own design. */
    public interface Bend {
        PartMesh of(PartMesh mesh);

        /** Where a point of it goes, by where it was on the part as it's made. */
        float[] point(float x, float y, float z);
    }

    /** An engine's size, for what bolts to it: how high its top is, how far out its sides and ends are, and how high its ports. */
    public record EngineSize(float top, float side, float half, float port) {
    }

    private static final Map<CarType, FrameKind> ALL = new EnumMap<>(CarType.class);
    private static final Map<String, EngineSize> ENGINES = new HashMap<>();
    /** What the file says about each bus's frame, for making one with more rows of seats or fewer; and those there've been. */
    private static final Map<CarType, JsonObject> BUSES = new EnumMap<>(CarType.class);
    private static final Map<Map.Entry<CarType, Integer>, FrameKind> ROWED = new java.util.concurrent.ConcurrentHashMap<>();
    /** What can be changed on each ready-made car: as it's worked on, then for drawing it with its hood up, and with it shut. */
    private static final Map<CarType, FrameKind[]> RESTOMODS = new EnumMap<>(CarType.class);
    /** What an engine hangs from on an Engine Hoist: nowhere for anything but the engine, and what's bolted to it. */
    public static final FrameKind HOIST;

    public final CarType type;
    /** Tells it from every other one: a type's own frame has its type's number. */
    public final int number;
    /** Whether it only has places for what's in its file: there's no frame there to build a whole car on. */
    public final boolean bare;
    /** Whether it's a motorcycle's. Those take no parts made for cars, and the other way round. */
    public final boolean bike;
    /** Whether it's a tractor's, or a combine harvester's: those have parts of their own too, and take some of a car's. */
    public final boolean farm;
    /** On a tractor: how wide its front and back tires are; and how far out its front wheels stand with a tricycle's front end, or 0 if it takes none. */
    public final float[] tires;
    public final float tight;
    /** How big an engine it has room for: 1 to 5. */
    public final int bay;
    /** How far its frame rides above its axles' ordinary height. */
    public final float lift;
    /** The front and back wheels' radius, and the radius its models were drawn at. */
    public final float frontWheel;
    public final float rearWheel;
    public final float radius;
    /** The same at its back, which came off another sort of car if it's been made out of two. */
    public final float rearLift;
    public final float rearRadius;
    public final float rearTrack;
    public final float rearBelt;
    public final boolean rearEngine;
    public final float nose;
    public final float tail;
    public final float cowl;
    /** Where a ready-made car's hood starts: the nose in front of that stays put. */
    public final float lip;
    public final float bulkhead;
    public final float frontAxle;
    public final float rearAxle;
    /** Half its width. */
    public final float width;
    public final float belt;
    public final float roof;
    /** The top of its roof where that's highest: only on one somebody's drawn is that anywhere else. */
    public final float highest;
    public final float floor;
    public final float track;
    public final float deck;
    /** The hood's height at the nose, its height at the cowl, and its length. */
    private final float[] hood;
    /** Whoever's in each seat's hips: x, y, z, and under a low roof, how many degrees they're laid back. */
    public final List<float[]> seats;
    /** The same, with nothing over them: sitting up straight, on a frame that hasn't been cut. */
    final List<float[]> upright;
    /** Its seats laid back, by which they are and how far. */
    final Map<String, PartMesh> reclined = new java.util.concurrent.ConcurrentHashMap<>();
    public final int doors;
    /** Whether it has one back wheel, in the middle. That one's fitted in the rear left slots, and there are no rear right ones. */
    public final boolean single;
    /** Which sort of off-road toy it's for, or null. (One of those is a {@link #bike} too, by what it's built of.) */
    @Nullable
    public final Toy toy;
    /** On one of those: whether its engine's turned about, behind its back axle; and half how wide its floor is. */
    public final boolean turned;
    public final float rail;
    /** On a motorcycle: how far its fork leans back, in degrees; what it turns about, low on the steering head; and what the swingarm does. */
    public final float rake;
    final float[] neck;
    final float[] pivot;
    /** How a motorcycle's ordinary frame stands, for one of somebody's own to start from; and what's made of that on one of those. Null on anything else. */
    @Nullable
    final BikeStance.Base stance;
    /** How long a tank there's room for on a motorcycle's backbone, in pixels; 0 for anything else. */
    public final float backbone;
    @Nullable
    public final BikeShell bikeShell;
    /** Where a design's joints are measured back from: the cowl, or on a motorcycle, the front of its gearbox. */
    public final float origin;
    /** How many wheels it stands on, what it weighs in kilograms, and how fast it turns, in degrees a tick. */
    public final int wheels;
    public final float mass;
    public final float turnRate;
    /** What sort of frame its back half came off: {@link #type}, unless it's been made out of two. */
    public final CarType rearType;
    /** How much room there is behind its cab for a sleeper, in pixels: none on anything but a semi, nor on one that's too short. */
    public final float sleeper;
    /**
     * How a grinder goes through it, across its middle: how far back that is; the outline there, {height, half the width}, from the
     * bottom up; and each pillar that holds its roof up, halfway up its window: {x on the car's right, y, z}.
     */
    final float cut;
    final float[][] section;
    final float[][] posts;
    /**
     * On a car's: the same outline at the cowl and at the bulkhead; how big its front wheels' arches are and whether they've none (1), and
     * its back ones'; and how far behind the cowl its doors start and end. For the {@link Shell} of a frame that's made up of some of each.
     */
    final float[][][] joins;
    final float[] arches;
    final float[] doorway;
    /** The body it has, if it's to somebody's own design; or null. */
    @Nullable
    public final Shell shell;
    /** What's been done to its shape with a grinder and a welder, and how that bends what's on it; null if nothing has. */
    public final Metalwork.Form form;
    @Nullable
    final Bodywork bodywork;
    /** What a ready-made car had in its places when it was new, all tight; nothing for a frame. */
    public final Build stock;
    /** Whether it's only for drawing what's been changed on a ready-made car: the rest's in the car's own model. */
    final boolean drawn;
    /** Every place it has for a part, each after what it needs; but for those of more axles than two, which come and go with how long it is ({@link AxleRoom}). */
    public final List<PartSlot> slots;
    private final Map<PartSlot, List<PartSlot>> needs = new EnumMap<>(PartSlot.class);
    private final Map<String, List<Place>> places = new HashMap<>();
    /** Where each exhaust's pipes end, for what goes on the ends of them. */
    private final Map<String, List<Place>> tips = new HashMap<>();
    /** And where along them there's room for a muffler, or for one each side. */
    private final Map<String, List<Place>> mufflers = new HashMap<>();

    /** The shapes of tank track there's room for on it, by the end of their track frames' ids: none on a motorcycle or a three-wheeler. */
    public final Map<String, com.reiko.cars.wild.Tracks.Loop> tracks;

    static {
        JsonObject json = CustomParts.json("frames").getAsJsonObject();
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                ALL.put(type, new FrameKind(type, type.ordinal(), false, json.getAsJsonObject("frames").getAsJsonObject(type.id())));
                if (type.isBusFrame()) {
                    BUSES.put(type, json.getAsJsonObject("frames").getAsJsonObject(type.id()));
                }
            }
        }
        json.getAsJsonObject("engines").entrySet().forEach(entry -> {
            float[] n = floats(entry.getValue());
            ENGINES.put(entry.getKey(), new EngineSize(n[0], n[1], n[2], n[3]));
        });
        HOIST = new FrameKind(CarType.MIDSIZE_FRAME, 1000, true, com.google.gson.JsonParser.parseString("""
                {"bay": 9, "wheels": [5, 5], "nose": -10, "tail": 10, "axles": [-10, 10], "width": 10, "belt": 20, "roof": 20, "floor": 0, "hood": [20, 20, 1],
                 "seats": [], "tips": {}, "places": {"engine": [["", 0, 0, 0, 0, 0]], "transmission": [["", 0, 0, 0, 0, 0]]}}""").getAsJsonObject());
        CustomParts.json("restomods").getAsJsonObject().entrySet().forEach(entry -> {
            CarType type = CarType.valueOf(entry.getKey().toUpperCase(java.util.Locale.ROOT));
            JsonObject open = entry.getValue().getAsJsonObject();
            open.addProperty("drawn", true);
            JsonObject shut = open.deepCopy();
            shut.getAsJsonObject("places").remove("frame");
            JsonObject whole = shut.deepCopy();
            whole.remove("drawn");
            shut.getAsJsonObject("places").remove("engine");
            RESTOMODS.put(type, new FrameKind[] {new FrameKind(type, 2000 + type.ordinal(), true, whole), new FrameKind(type, 3000 + type.ordinal(), true, open),
                    new FrameKind(type, 4000 + type.ordinal(), true, shut)});
        });
    }

    private FrameKind(CarType type, int number, boolean bare, JsonObject json) {
        this.type = type;
        this.number = number;
        this.bare = bare;
        this.toy = !type.isToy() ? null : Toy.valueOf(json.get("toy").getAsString().toUpperCase(java.util.Locale.ROOT));
        this.bike = type.isBike() || toy != null;
        this.turned = json.has("turned") && json.get("turned").getAsBoolean();
        this.rail = number(json, "rail", 0.0F);
        this.farm = type.isFarmFrame();
        this.tires = farm ? floats(json.get("wide")) : new float[2];
        this.tight = number(json, "tight", 0.0F);
        this.bay = json.get("bay").getAsInt();
        this.lift = number(json, "lift", 0.0F);
        float[] wheels = floats(json.get("wheels"));
        this.frontWheel = wheels[0];
        this.rearWheel = wheels[1];
        this.radius = number(json, "radius", frontWheel);
        this.rearEngine = json.has("rear_engine") && json.get("rear_engine").getAsBoolean();
        this.nose = json.get("nose").getAsFloat();
        this.tail = json.get("tail").getAsFloat();
        // (A motorcycle's paint goes by where its steering head is, and the back of its tank.)
        this.cowl = number(json, bike ? "head" : "cowl", 0.0F);
        this.lip = number(json, "lip", nose);
        this.bulkhead = number(json, "bulkhead", 2.0F);
        float[] axles = floats(json.get("axles"));
        this.frontAxle = axles[0];
        this.rearAxle = axles[1];
        this.width = json.get("width").getAsFloat();
        this.belt = json.get("belt").getAsFloat();
        this.roof = this.highest = json.get("roof").getAsFloat();
        this.floor = json.get("floor").getAsFloat();
        this.track = number(json, "track", 0.0F);
        this.rearLift = lift;
        this.rearRadius = toy != null || farm ? rearWheel : radius;
        this.rearTrack = number(json, "rear_track", track);
        this.rearBelt = belt;
        this.rearType = type;
        this.wheels = type.wheels;
        this.mass = type.isCustom() ? CustomParts.frameMass(type.id()) : 0.0F; // (a ready-made car weighs what it says)
        this.turnRate = (float) type.turnRate;
        this.form = Metalwork.Form.PLAIN;
        this.bodywork = null;
        this.cut = number(json, "cut", 0.0F);
        this.section = !json.has("section") ? new float[0][] : json.getAsJsonArray("section").asList().stream().map(FrameKind::floats).toArray(float[][]::new);
        float[] posts = section.length == 0 ? new float[0] : floats(json.get("posts"));
        this.posts = new float[posts.length][];
        for (int i = 0; i < posts.length; i++) {
            this.posts[i] = new float[] {(section[6][1] + section[7][1]) / 2.0F, (section[6][0] + section[7][0]) / 2.0F, posts[i]};
        }
        this.joins = !json.has("joins") ? new float[0][][] : json.getAsJsonArray("joins").asList().stream()
                .map(join -> join.getAsJsonArray().asList().stream().map(FrameKind::floats).toArray(float[][]::new)).toArray(float[][][]::new);
        this.arches = json.has("arches") ? floats(json.get("arches")) : new float[4];
        this.doorway = json.has("doorway") ? floats(json.get("doorway")) : new float[2];
        this.shell = null;
        this.deck = number(json, "deck", belt);
        this.sleeper = number(json, "sleeper", 0.0F);
        this.hood = bike ? new float[] {belt, belt, 1.0F} : floats(json.get("hood"));
        this.rake = number(json, "rake", 0.0F);
        this.neck = bike ? floats(json.get("neck")) : new float[2];
        this.pivot = bike ? floats(json.get("pivot")) : new float[2];
        this.stance = json.has("stance") ? BikeStance.Base.read(json) : null;
        this.backbone = json.has("stance") ? json.getAsJsonObject("stance").get("tank").getAsFloat() : 0.0F;
        this.bikeShell = null;
        this.origin = cowl;
        List<float[]> seats = new ArrayList<>();
        json.getAsJsonArray("seats").forEach(seat -> seats.add(floats(seat)));
        this.upright = List.copyOf(seats);
        this.seats = bike || farm ? upright : upright.stream().map(hips -> Bodywork.seated(this, hips)).toList();
        this.doors = (int) number(json, "doors", 0.0F);
        json.getAsJsonObject("places").entrySet().forEach(entry -> places.put(entry.getKey(), list(entry.getValue())));
        json.getAsJsonObject("tips").entrySet().forEach(entry -> tips.put(entry.getKey(), list(entry.getValue())));
        if (json.has("mufflers")) {
            json.getAsJsonObject("mufflers").entrySet().forEach(entry -> mufflers.put(entry.getKey(), list(entry.getValue())));
        }
        this.single = places("rim_rr").isEmpty();
        this.tracks = com.reiko.cars.wild.Tracks.read(json);
        this.drawn = json.has("drawn");
        Build stock = Build.EMPTY;
        if (json.has("stock")) {
            for (Map.Entry<String, JsonElement> part : json.getAsJsonObject("stock").entrySet()) {
                stock = stock.with(PartSlot.valueOf(part.getKey().toUpperCase(java.util.Locale.ROOT)), Fitted.tight(CustomParts.get(part.getValue().getAsString())));
            }
        }
        this.stock = stock;
        this.slots = order();
    }

    /** The frame of somebody's own that {@code shell} goes over. */
    private FrameKind(Shell shell) {
        FrameKind cabin = shell.cabin;
        shell.kind = this;
        this.shell = shell;
        this.form = new Metalwork.Form(0, 0, 0, Metalwork.Half.WHOLE, null, shell.design, null);
        this.bodywork = null;
        this.type = cabin.type;
        this.rearType = shell.tail.type;
        this.number = cabin.number;
        this.bare = false;
        this.drawn = false;
        this.stock = Build.EMPTY;
        this.bike = false;
        this.toy = null;
        this.turned = false;
        this.rail = 0.0F;
        this.farm = false;
        this.tires = new float[2];
        this.tight = 0.0F;
        this.rearEngine = shell.design.rearEngine;
        this.bay = shell.bay();
        this.lift = this.rearLift = shell.lift;
        this.frontWheel = shell.frontWheel;
        this.rearWheel = shell.rearWheel;
        this.radius = this.rearRadius = shell.radius;
        this.nose = shell.front;
        this.tail = shell.back;
        this.cowl = shell.cowl;
        this.lip = nose;
        this.bulkhead = shell.bulkhead;
        this.frontAxle = shell.frontAxle;
        this.rearAxle = shell.rearAxle;
        this.wheels = shell.heavy ? shell.tail.wheels : cabin.wheels;
        // The further apart its axles, the wider it turns.
        this.turnRate = cabin.turnRate * (float) Math.sqrt((cabin.rearAxle - cabin.frontAxle) / Math.max(8.0F, rearAxle - frontAxle));
        this.width = shell.width;
        this.belt = this.rearBelt = shell.belt;
        this.roof = shell.roof + (shell.lines == null ? 0.0F : shell.lines.lowest());
        this.highest = shell.roof + (shell.lines == null ? 0.0F : shell.lines.highest());
        this.floor = cabin.floor;
        this.track = shell.frontTrack;
        this.rearTrack = shell.rearTrack;
        this.deck = shell.deck();
        this.sleeper = shell.sleeper();
        this.hood = new float[] {shell.hoodAtNose(), belt, cowl - nose};
        this.rake = 0.0F;
        this.neck = new float[2];
        this.pivot = new float[2];
        this.stance = null;
        this.backbone = 0.0F;
        this.bikeShell = null;
        this.origin = cowl;
        this.single = false;
        this.cut = shell.cut();
        this.section = shell.section();
        this.posts = shell.posts();
        this.joins = cabin.joins;
        this.arches = cabin.arches;
        this.doorway = cabin.doorway;
        this.doors = cabin.doors;
        places.putAll(shell.places());
        tips.putAll(shell.pipes(shell.whole().tips));
        mufflers.putAll(shell.pipes(shell.whole().mufflers));
        this.upright = shell.seats();
        this.seats = upright.stream().map(hips -> Bodywork.seated(this, hips)).toList();
        this.tracks = shell.tracks();
        this.slots = order();
        shell.test = com.reiko.cars.chassis.FrameTest.of(this);
        this.mass = (float) shell.test.mass;
    }

    /** The motorcycle's of somebody's own that {@code shell} goes over. */
    private FrameKind(BikeShell shell) {
        FrameKind base = shell.base;
        BikeStance is = shell.stance;
        this.bikeShell = shell;
        this.shell = null;
        this.stance = base.stance;
        this.form = new Metalwork.Form(0, 0, 0, Metalwork.Half.WHOLE, null, shell.design, null);
        this.bodywork = null;
        this.type = this.rearType = base.type;
        this.number = base.number;
        this.bare = false;
        this.drawn = false;
        this.stock = Build.EMPTY;
        this.bike = true;
        this.toy = null;
        this.turned = false;
        this.rail = 0.0F;
        this.farm = false;
        this.tires = new float[2];
        this.tight = 0.0F;
        this.rearEngine = false;
        this.bay = is.bay;
        this.lift = this.rearLift = base.lift;
        this.frontWheel = this.radius = this.rearRadius = is.front.radius();
        this.rearWheel = is.rear.radius();
        this.nose = this.lip = is.frontAxle - frontWheel;
        this.tail = is.rearAxle + rearWheel + 0.6F;
        this.cowl = is.face()[1];
        this.bulkhead = base.bulkhead;
        this.origin = is.gz;
        this.frontAxle = is.frontAxle;
        this.rearAxle = is.rearAxle;
        this.wheels = base.wheels;
        // The further apart its wheels, the wider it turns; and the further its front one trails behind where it steers, the slower.
        this.turnRate = base.turnRate * (float) Math.sqrt((base.rearAxle - base.frontAxle) / Math.max(8.0F, rearAxle - frontAxle))
                * Math.clamp(1.0F + (is.ordinary().trail() - is.trail()) * 0.09F, 0.75F, 1.2F);
        this.width = base.width;
        this.belt = this.rearBelt = this.deck = is.seat;
        this.floor = is.gy;
        this.track = this.rearTrack = 0.0F;
        this.sleeper = 0.0F;
        this.hood = new float[] {belt, belt, 1.0F};
        this.rake = is.rake;
        this.neck = is.onFork(is.neck, BikeStance.OFF);
        this.pivot = new float[] {is.pivotY, is.pivotZ};
        this.cut = 0.0F;
        this.section = new float[0][];
        this.posts = new float[0][];
        this.joins = new float[0][][];
        this.arches = new float[4];
        this.doorway = new float[2];
        this.doors = 0;
        this.seats = this.upright = is.hips;
        this.roof = this.highest = seats.getFirst()[1] + 12.0F;
        this.backbone = is.tank();
        places.putAll(shell.places());
        tips.putAll(shell.pipes(base.tips));
        this.single = base.single;
        this.tracks = Map.of();
        this.slots = order();
        shell.kind = this;
        shell.test = com.reiko.cars.chassis.FrameTest.of(this);
        this.mass = (float) shell.test.mass;
    }

    /** {@code kind} after {@code work}, which isn't nothing; its back half's off {@code other}, if that's another car's. */
    private FrameKind(FrameKind kind, FrameKind other, Metalwork.Form form) {
        Bodywork work = new Bodywork(kind, other, form);
        FrameKind front = work.front;
        FrameKind rear = work.rear;
        this.form = form;
        this.bodywork = work;
        this.type = kind.type;
        this.number = kind.number;
        this.bare = false;
        this.drawn = false;
        this.stock = Build.EMPTY;
        this.rearType = rear.rearType;
        this.shell = null;
        this.joins = kind.joins;
        this.arches = kind.arches;
        this.doorway = kind.doorway;
        this.bike = false;
        this.toy = null;
        this.turned = false;
        this.rail = 0.0F;
        this.farm = false;
        this.tires = new float[2];
        this.tight = 0.0F;
        this.rearEngine = work.hasEngineBehind();
        this.bay = rearEngine && !front.rearEngine ? rear.bay : front.bay;
        this.lift = front.lift;
        this.rearLift = rear.lift;
        this.frontWheel = front.frontWheel;
        this.rearWheel = rear.rearWheel;
        this.radius = front.radius;
        this.rearRadius = rear.radius;
        this.nose = work.nose;
        this.tail = work.tail;
        this.cowl = form.half() == Metalwork.Half.REAR ? nose - 1.0F : front.cowl + work.frontShift;
        this.lip = front.lip + work.frontShift;
        this.bulkhead = form.half() == Metalwork.Half.FRONT ? tail : rear.bulkhead + work.rearShift;
        // (A half has a jack stand under its cut end, where Layout.stand puts one for a missing wheel.)
        this.frontAxle = form.half() == Metalwork.Half.REAR ? nose - 3.4F : front.frontAxle + work.frontShift;
        this.rearAxle = form.half() == Metalwork.Half.FRONT ? tail + 3.4F : rear.rearAxle + work.rearShift;
        this.wheels = 2 + rear.wheels - 2;
        this.mass = form.half() == Metalwork.Half.WHOLE ? (front.mass + rear.mass) / 2.0F + form.stretch() * Bodywork.HEAVY : kind.mass / 2.0F;
        // The further apart its axles, the wider it turns.
        float usual = (front.rearAxle - front.frontAxle + rear.rearAxle - rear.frontAxle) / 2.0F;
        this.turnRate = (front.turnRate + rear.turnRate) / 2.0F * (float) Math.sqrt(usual / Math.max(8.0F, rearAxle - frontAxle));
        this.width = Math.max(front.width, rear.width);
        this.belt = front.belt;
        this.rearBelt = rear.belt;
        this.roof = Math.max(front.roof - form.chop(), rear.roof - form.rearChop());
        this.highest = Math.max(front.highest - form.chop(), rear.highest - form.rearChop());
        this.floor = front.floor;
        this.track = front.track;
        this.rearTrack = rear.track;
        this.deck = rear.deck;
        this.sleeper = form.half() == Metalwork.Half.FRONT ? 0.0F : rear.sleeper;
        this.hood = front.hood;
        this.rake = 0.0F;
        this.neck = new float[2];
        this.pivot = new float[2];
        this.stance = null;
        this.backbone = 0.0F;
        this.bikeShell = null;
        this.origin = cowl;
        this.single = rear.single;
        this.cut = work.cutFront;
        this.section = work.section();
        this.posts = work.posts();
        this.doors = (form.half() == Metalwork.Half.REAR ? 0 : 2) + (form.half() != Metalwork.Half.FRONT && rear.has(PartSlot.DOOR_RL) ? 2 : 0);
        java.util.Set<String> names = new java.util.LinkedHashSet<>(front.places.keySet());
        names.addAll(rear.places.keySet());
        names.forEach(name -> places.put(name, work.places(name, front.places(name), rear.places(name))));
        names = new java.util.LinkedHashSet<>(front.tips.keySet());
        names.addAll(rear.tips.keySet());
        names.forEach(name -> tips.put(name, work.places("tips", front.tips.getOrDefault(name, List.of()), rear.tips.getOrDefault(name, List.of()))));
        names = new java.util.LinkedHashSet<>(front.mufflers.keySet());
        names.addAll(rear.mufflers.keySet());
        names.forEach(name -> mufflers.put(name, work.places("mufflers", front.mufflers.getOrDefault(name, List.of()), rear.mufflers.getOrDefault(name, List.of()))));
        this.seats = work.seats();
        this.upright = seats;
        this.tracks = isHalf() ? Map.of() : com.reiko.cars.wild.Tracks.joined(front, work.frontShift, rear, work.rearShift);
        this.slots = order();
    }

    /** Works out what each place needs, and puts them in an order that goes by that. */
    private List<PartSlot> order() {
        List<PartSlot> slots = new ArrayList<>();
        for (PartSlot slot : PartSlot.values()) {
            if (!slot.isExtra() && has(slot)) {
                needs.put(slot, (toy != null ? slot.toyNeeds(toy) : bike ? slot.bikeNeeds() : farm ? slot.farmNeeds() : slot.needs()).stream().filter(this::has).toList());
            }
        }
        while (slots.size() < needs.size()) {
            needs.forEach((slot, first) -> {
                if (!slots.contains(slot) && slots.containsAll(first)) {
                    slots.add(slot);
                }
            });
        }
        return List.copyOf(slots);
    }

    /** The ones that have been cut about: only as many as were wanted lately. */
    private static final Map<Map.Entry<CarType, Metalwork.Form>, FrameKind> SHAPED = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Map.Entry<CarType, Metalwork.Form>, FrameKind> eldest) {
            return size() > 96;
        }
    });

    /** This frame after everything that {@code work} says has been done to one. */
    public FrameKind shaped(Metalwork work) {
        Metalwork.Form wanted = work.form();
        if (toy != null || farm || bare || wanted.equals(form)) {
            return this;
        }
        if (bike) { // (a motorcycle's isn't cut about: it's either somebody's own, or it isn't)
            return of(wanted.design(), type);
        }
        FrameKind plain = of(wanted.design(), type);
        if (wanted.isUncut()) {
            return plain;
        }
        // (One that came out of a blueprint's code could say anything.)
        if ((!plain.comesApart() || wanted.hasOtherHalf() && !of(wanted.rearDesign(), wanted.rear()).comesApart())
                && (wanted.stretch() != 0 || wanted.half() != Metalwork.Half.WHOLE || wanted.hasOtherHalf())) {
            return shaped(work.withForm(wanted.design() == null ? Metalwork.Form.PLAIN.chopped(wanted.chop()) : Metalwork.Form.of(wanted.design()).chopped(wanted.chop())));
        }
        FrameKind back = !wanted.hasOtherHalf() || wanted.half() != Metalwork.Half.WHOLE ? plain : of(wanted.rearDesign(), wanted.rear());
        if (wanted.chop() > Bodywork.most(plain) || wanted.rearChop() > Bodywork.most(back)) {
            return shaped(work.withForm(new Metalwork.Form(Math.min(wanted.chop(), Bodywork.most(plain)), Math.min(wanted.rearChop(), Bodywork.most(back)), wanted.stretch(),
                    wanted.half(), wanted.rear(), wanted.design(), wanted.rearDesign())));
        }
        return SHAPED.computeIfAbsent(Map.entry(type, wanted), key -> new FrameKind(plain, back, wanted));
    }

    /** Those to somebody's own design: only as many as were wanted lately. */
    private static final Map<com.reiko.cars.chassis.FrameDesign, FrameKind> DESIGNED = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<com.reiko.cars.chassis.FrameDesign, FrameKind> eldest) {
            return size() > 64;
        }
    });

    /** The frame that's made to {@code design}. */
    public static FrameKind of(com.reiko.cars.chassis.FrameDesign design) {
        FrameKind kind = DESIGNED.get(design);
        if (kind == null) {
            kind = design.isBike() ? new FrameKind(new BikeShell(design)) : new FrameKind(new Shell(design));
            DESIGNED.put(design, kind);
        }
        return kind;
    }

    /** The same, or with no design, {@code type}'s own frame. */
    public static FrameKind of(@Nullable com.reiko.cars.chassis.FrameDesign design, CarType type) {
        return design == null || design.isBike() != type.isBike() ? of(type) : of(design);
    }

    /** What somebody's own frame came out like when it was tested, or null if it isn't one, or somebody's cut it up. */
    @Nullable
    public com.reiko.cars.chassis.FrameTest test() {
        return shell != null ? shell.test : bikeShell != null ? bikeShell.test : null;
    }

    /** What somebody drew of it, or null if it isn't one of somebody's own, or somebody's cut it up. */
    @Nullable
    public com.reiko.cars.chassis.FrameDesign design() {
        return shell != null ? shell.design : bikeShell != null ? bikeShell.design : null;
    }

    /** The frame itself to somebody's own design, its joints welded as {@code joints} says; or null if it isn't one. */
    @Nullable
    PartMesh own(String joints) {
        return shell != null ? shell.frame(joints) : bikeShell != null ? bikeShell.frame(joints) : null;
    }

    /** This one as it was before anybody cut it: an ordinary frame, or one to somebody's own design. (Its front half's, if it's two cars'.) */
    public FrameKind uncut() {
        return of(form.design(), type);
    }

    java.util.Set<String> placeNames() {
        return places.keySet();
    }

    /** How high the tops of its doors' windows are. */
    public float eave() {
        return section[7][0];
    }

    /** How long it is, in blocks: as long as any on its frame, and whatever more or less it's been made. */
    public float length() {
        FrameKind own = shell != null ? of(shell.cabin.type) : bikeShell != null ? bikeShell.base : bodywork != null ? bodywork.front : this;
        return own == this ? type.length : own.length() + ((tail - nose) - (own.tail - own.nose)) / 16.0F;
    }

    /** Whether there are tubes over its seats that are part of the frame itself. */
    boolean hasCage() {
        return (shell != null ? shell.frame() : PartMesh.of("frame", type.id())).max[1] > belt + 4.0F;
    }

    /** How far back a cut across its middle is, or where one was. */
    public float cut() {
        return cut;
    }

    /** What the body's outline is there: {height, half the width}, from the bottom up to the edge of the roof. */
    public float[][] section() {
        return section;
    }

    /** The pillars that hold its roof up, front to back, halfway up the windows: {half the width there, y, z}. */
    public float[][] posts() {
        return posts;
    }

    /** How many pixels have been let in behind the front doors. */
    public int stretch() {
        return form.stretch();
    }

    /** How far its roof can come down, all told. */
    public int mostChop() {
        return bodywork == null ? Bodywork.most(this) : Math.max(Bodywork.most(bodywork.front), Bodywork.most(bodywork.rear));
    }

    /** Its shape with its roof {@code by} pixels lower (or higher, for less than none), as far as either half of it goes. */
    public Metalwork.Form lowered(int by) {
        FrameKind front = bodywork == null ? this : bodywork.front;
        FrameKind rear = bodywork == null ? this : bodywork.rear;
        return new Metalwork.Form(Math.clamp(form.chop() + by, 0, Bodywork.most(front)), Math.clamp(form.rearChop() + by, 0, Bodywork.most(rear)), form.stretch(),
                form.half(), form.rear(), form.design(), form.rearDesign());
    }

    /** How big what's bolted to a tractor is, against the same on an ordinary one: {@code kk} in farm_cabs.py. */
    public float farmScale() {
        return type == CarType.GARDEN_TRACTOR_FRAME ? 0.68F : frontWheel < 9.0F ? 1.0F : 1.25F;
    }

    /** How far forward a tractor goes, in the layout's pixels: to its nose, or to its front wheels if they're past that. */
    public float farmEnd() {
        return Math.min(nose - 0.6F, frontAxle - frontWheel);
    }

    /** Whether it can be cut across its middle: not one that has its front wheels behind there, under its first row of windows. */
    public boolean comesApart() {
        return bodywork != null || !bike && !farm && frontAxle + radius * 0.5F < cut;
    }

    /** Whether it's half a car, on its own. */
    public boolean isHalf() {
        return form.half() != Metalwork.Half.WHOLE;
    }

    private static float number(JsonObject json, String name, float otherwise) {
        return json.has(name) ? json.get(name).getAsFloat() : otherwise;
    }

    static List<Place> list(JsonElement json) {
        List<Place> list = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray()) {
            JsonArray at = element.getAsJsonArray();
            String model = at.get(0).getAsString();
            list.add(new Place(model.isEmpty() ? "one" : model, at.get(1).getAsFloat(), at.get(2).getAsFloat(), at.get(3).getAsFloat(),
                    at.get(4).getAsInt() != 0, at.get(5).getAsInt() != 0, at.size() > 6 ? at.get(6).getAsFloat() : 0.0F));
        }
        return List.copyOf(list);
    }

    static float[] floats(JsonElement json) {
        JsonArray array = json.getAsJsonArray();
        float[] out = new float[array.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = array.get(i).getAsFloat();
        }
        return out;
    }

    public static FrameKind of(CarType type) {
        FrameKind kind = ALL.get(type);
        if (kind == null) {
            throw new IllegalArgumentException(type + " isn't a frame");
        }
        return kind;
    }

    /** A bus's own frame with {@code rows} more rows of seats in it than it comes with, for one of somebody's own to start from. */
    static FrameKind rowed(CarType type, int rows) {
        return rows == 0 ? of(type) : ROWED.computeIfAbsent(Map.entry(type, rows), key -> {
            BusRows by = BusRows.of(BUSES.get(type), rows);
            FrameKind kind = BusRows.made(BUSES.get(type), rows, json -> new FrameKind(type, type.ordinal(), false, json));
            kind.places.replaceAll((name, places) -> places.stream().map(place -> {
                Bend bend = by.bend(name, place);
                return bend == null ? place : place.bent(bend);
            }).toList());
            return kind;
        });
    }

    /** Whether its back doors are a bus's whole sides, with all its windows, and don't open: on one of somebody's own, whatever it has behind. */
    public boolean hasBusSides() {
        return shell != null ? type.isBusFrame() : rearType.isBusFrame();
    }

    /** What can be changed on a ready-made car of {@code type}, and where it goes; null if nothing can. */
    @Nullable
    public static FrameKind restomod(CarType type) {
        FrameKind[] kinds = RESTOMODS.get(type);
        return kinds == null ? null : kinds[0];
    }

    /** The same, for drawing what its own model hasn't got: with what's under its hood, or without. */
    public static FrameKind restomod(CarType type, boolean underHood) {
        return RESTOMODS.get(type)[underHood ? 1 : 2];
    }

    /**
     * Whether what's in {@code slot} of a ready-made car is still what it came with, and looks it: the car's own model has it, then. (A
     * wheel's its rim and its tire together.) What's under its hood its model hasn't got.
     */
    public boolean isFactory(Build build, PartSlot slot) {
        return switch (slot.kind) {
            case RIM, TIRE -> isAsNew(build, slot) && isAsNew(build, slot.wheelmate());
            case SUSPENSION -> isAsNew(build, slot);
            default -> false;
        };
    }

    private boolean isAsNew(Build build, PartSlot slot) {
        Fitted fitted = build.get(slot);
        Fitted was = stock.get(slot);
        return fitted != null && was != null && fitted.part() == was.part() && fitted.color() == was.color() && fitted.rust() == Rust.CLEAN && fitted.grade() != Grade.JUNK;
    }

    /** How much room an engine wants in front of it and behind it, for its fan and its bellhousing. */
    private static final float SPARE = 1.1F;

    /** Whether there's room for {@code engine}, by its size; and if somebody's cast it, and it's only too long for one that size, there is if the hood's long enough. */
    public boolean hasRoomFor(CustomPart engine) {
        return engine.stat("size") <= bay || !bike && !farm && engine.design() instanceof com.reiko.cars.casting.BlockDesign cast && cast.isSound() && cast.roomAcross() <= bay
                && cast.size().half() <= longest();
    }

    /** Half as long as the longest engine that goes between the radiator and the firewall, in the layout's pixels: nothing, if it isn't there that it goes. */
    private float longest() {
        List<Place> engine = places("engine");
        List<Place> radiator = places("radiator");
        if (rearEngine || engine.isEmpty() || radiator.isEmpty()) {
            return 0.0F;
        }
        float at = engine.getFirst().z();
        return Math.min(at - radiator.getFirst().z(), cowl - at) - SPARE;
    }

    public static EngineSize engine(CustomPart engine) {
        return engine.design() instanceof com.reiko.cars.casting.BlockDesign cast ? cast.size() : ENGINES.get(engine.id());
    }

    /** How big each motorcycle engine is that goes in a bay of {@code size}. */
    public static List<EngineSize> engines(int size) {
        return CustomParts.of(PartKind.ENGINE).stream().filter(engine -> engine.isBike() && !engine.isToyOnly() && !Engines.isMotor(engine) && engine.stat("size") <= size && ENGINES.containsKey(engine.id()))
                .map(FrameKind::engine).distinct().toList();
    }

    /** Where the parts of the place called {@code name} go: a slot's id, or one of the few others in the file. */
    public List<Place> places(String name) {
        return places.getOrDefault(name, List.of());
    }

    /** The ends of {@code exhaust}'s pipes: their places' models say which way they point, "back" or "up". */
    List<Place> pipes(CustomPart exhaust) {
        return tips.getOrDefault(exhaust.id(), List.of());
    }

    /** Where a muffler goes on {@code exhaust}: none on one that's too short. */
    List<Place> mufflers(CustomPart exhaust) {
        return mufflers.getOrDefault(exhaust.id(), List.of());
    }

    /**
     * Whether it has {@code slot} at all: a two-door frame has no back doors, and a three-wheeler has one back wheel; a
     * motorcycle has no doors, no hood and only two wheels; only a truck's has anywhere for what a truck works with; and what goes in
     * an engine or on a trailer doesn't go on a frame.
     */
    public boolean has(PartSlot slot) {
        if (slot.suspension() != null) { // (cars, and the back of a motorcycle: the rest have springs of their own sort)
            return !farm && (!bike || slot == PartSlot.REAR_SHOCKS && isMotorcycle()) && has(slot.suspension());
        }
        if (bare) {
            return !slot.isInside() && switch (slot) {
                case INTAKE, BOOST, IGNITION, ALTERNATOR, HEADERS -> !places("engine").isEmpty();
                default -> !places(slot.id()).isEmpty();
            };
        }
        if (bike) {
            return !slot.isInside() && switch (slot) {
                // (Where these go depends on what's there already.)
                case INTAKE, BOOST, IGNITION, ALTERNATOR, TAILLIGHTS -> true;
                case MIRRORS -> toy != Toy.KART;
                case CHARGE_PORT -> backbone > 0.0F;
                case PACK_MANAGER, PACK_COOLER -> BikePack.room(backbone) > 0;
                case MODULE_1, MODULE_2, MODULE_3, MODULE_4, MODULE_5, MODULE_6 -> PartSlot.MODULES.indexOf(slot) < BikePack.room(backbone);
                default -> !places(slot.id()).isEmpty();
            };
        }
        if (farm) {
            return !slot.isInside() && switch (slot) {
                case INTAKE, BOOST, IGNITION, ALTERNATOR, TRANSMISSION -> !places("engine").isEmpty();
                case EXHAUST_TIPS -> !tips.isEmpty();
                default -> !places(slot.id()).isEmpty();
            };
        }
        if (slot.kind == PartKind.PEGS || slot.kind == PartKind.KICKSTAND) {
            return false;
        }
        if (slot.isExtra()) { // (wherever there's room, on however long a frame)
            return AxleRoom.suits(this) && AxleRoom.of(this).most > (slot.kind == PartKind.EXTRA_AXLE ? slot : slot.extraAxle()).ordinal() - PartSlot.EXTRA_AXLE_1.ordinal();
        }
        if (bodywork != null) {
            return bodywork.has(slot);
        }
        return switch (slot.kind.group) {
            case ENGINE, TRAILER, GEARS, FARM, FARM_BODY, FARM_TOOLS, IMPLEMENT -> false;
            case TURBO, BLOWER, FUEL, COOLING -> !slot.isInside() && !places("engine").isEmpty();
            // (A bottle's a mechanical thing, and goes where a kit's does.)
            case NITROUS -> !slot.isInside() && !places("engine").isEmpty() && !places("nitrous").isEmpty() && (slot != PartSlot.NITROUS_CONTROLLER && slot != PartSlot.PURGE || !places(slot.id()).isEmpty());
            case ADDONS -> !places(slot == PartSlot.LIGHT_BAR ? "beacon_bar" : slot.id()).isEmpty();
            case EMERGENCY -> !places(slot == PartSlot.WATER_GUN ? "fire_pump" : slot.id()).isEmpty();
            case WIRING -> !places(slot == PartSlot.GADGET_LIGHTS ? "rock_lights" : slot.id()).isEmpty();
            case ELECTRIC -> switch (slot.kind) {
                case PACK_MODULE, PACK_MANAGER, PACK_COOLER -> !places("modules_pack_tray").isEmpty();
                case ASSIST_MOTOR -> !places("assist_axle_front").isEmpty();
                default -> !places(slot.id()).isEmpty();
            };
            // (If there's room behind for it with some rear body or other on.)
            case EXPEDITION, ASSISTS -> !places(slot.id()).isEmpty();
            case CAMPER -> !places(slot.id()).isEmpty() || !places(slot.id() + "_box").isEmpty();
            case WILD -> slot.kind == PartKind.ROLLERS || slot.kind == PartKind.TRACK ? !tracks.isEmpty() : !places(slot.id()).isEmpty();
            // (A three-wheeler has its wheel where its trunk would be.)
            case INTERIOR -> !single || slot != PartSlot.SUBWOOFER && slot != PartSlot.AMPLIFIER;
            // (A bus or a cabover is flat in front: it has no hood, and its fenders are part of its sides.)
            default -> switch (slot.kind) {
                case HYDRAULIC_PUMPS -> !single;
                case TRUNK_LID -> !farm && toy == null && !rearType.isBusFrame() && !rearType.isRigFrame();
                case BRAKE_BALANCE -> !places(slot.id()).isEmpty();
                case HEADERS -> !places("engine").isEmpty();
                case DOOR, HOOD, FENDERS, CAB_LIGHTS, SLEEPER, STOP_ARM, ORNAMENT -> !places(slot.id()).isEmpty();
                default -> slot.corner() < 0 || !places(slot.id()).isEmpty();
            };
        };
    }

    /** What must be on it before anything can go in {@code slot}. */
    public List<PartSlot> needs(PartSlot slot) {
        return slot.isExtra() && !bare ? slot.needs() : needs.getOrDefault(slot, List.of());
    }

    /** What rests on what's in {@code slot}: it all has to come off first. (A tire comes off with its rim.) */
    public List<PartSlot> holds(PartSlot slot) {
        return java.util.stream.Stream.concat(slots.stream(), java.util.Arrays.stream(PartSlot.values()).filter(other -> other.isExtra() && AxleRoom.suits(this)))
                .filter(other -> other.kind != PartKind.TIRE && needs(other).contains(slot)).toList();
    }

    /**
     * Whether {@code part} is made for {@code slot} here, whatever else is on it: a motorcycle's parts don't go on cars, or cars'
     * on motorcycles, and a fork doesn't go at the back.
     */
    public boolean takes(PartSlot slot, CustomPart part) {
        return has(slot) && slot.kind == part.kind() && (bike == part.isBike() || takesWheel(part) || takesPack(part)) && (farm ? part.isFarm() || part.isForTractors() : !part.isFarm()) && unfit(part) == null
                && !((bike || farm) && slot.kind == PartKind.SUSPENSION && (part.isFork() || part.id().startsWith("farm_axle_")) != (slot == PartSlot.FRONT_SUSPENSION));
    }

    /** Whether {@code part} is a steering wheel of somebody's own, and this a kart or a buggy: one of those takes any there is. */
    boolean takesWheel(CustomPart part) {
        return toy != null && !toy.isAstride() && part.id().equals(com.reiko.cars.grips.GripDesign.WHEEL);
    }

    /** Whether {@code part} is something of a car's battery, and this a motorcycle there's room for that on. */
    boolean takesPack(CustomPart part) {
        return backbone > 0.0F && BikePack.isShared(part);
    }

    /** Why {@code part} would never go on this frame, though there's a place on it for ones like it; or null if it might. */
    @Nullable
    Component unfit(CustomPart part) {
        if (takesWheel(part)) {
            return null;
        }
        if (toy != null) {
            int fits = (int) part.stat("fits");
            return !part.isToy() || fits != 0 && (fits & 1 << toy.ordinal()) == 0 ? Component.translatable("custom.reikocars.wrong_toy", part.displayName(), Component.translatable("custom.reikocars.toys." + toy.name().toLowerCase(java.util.Locale.ROOT))) : null;
        }
        if (bike && part.isToyOnly()) {
            return Component.translatable("custom.reikocars.for_toys", part.displayName());
        }
        if (backbone > 0.0F && part.stat("spine") > backbone) {
            return Component.translatable("custom.reikocars.short_backbone", part.displayName());
        }
        if (bare && (part.isTurboCore() || part.isBlowerCase())) {
            return Component.translatable("custom.reikocars.no_room_for_pipes", part.displayName());
        }
        if (bare && (part.group() == PartKind.Group.FUEL || part.group() == PartKind.Group.COOLING)) {
            return Component.translatable("custom.reikocars.no_room_for_fuel", part.displayName());
        }
        if ((bare || bike || farm) && part.group() == PartKind.Group.NITROUS) {
            return Component.translatable("custom.reikocars.no_room_for_nitrous", part.displayName());
        }
        if (farm) {
            // (A combine's put together the other way round: it drives in front and steers behind.)
            boolean combine = part.kind() == PartKind.SUSPENSION && part.id().endsWith("_combine") || part.stat("header") > 0.0F;
            return part.kind() != PartKind.SUSPENSION && part.kind() != PartKind.PLOW ? null
                    : combine != (type == CarType.COMBINE_FRAME) ? Component.translatable(combine ? "custom.reikocars.combines_only" : "custom.reikocars.tractors_only", part.displayName())
                    : part.stat("tricky") > 0.0F && type != CarType.ROW_CROP_FRAME ? Component.translatable("custom.reikocars.row_crops_only", part.displayName()) : null;
        }
        if (shell != null && part.kind() == PartSlot.REAR_BODY.kind && shell.tail.unfit(part) != null) {
            return shell.tail.unfit(part); // (however long it's been made, it's still a tail like that)
        }
        if ((part.stat("rig") > 0.0F || part.stat("saddle") > 0.0F) && !rearType.isRigFrame()) {
            return Component.translatable("custom.reikocars.rigs_only", part.displayName());
        }
        if (part.stat("rears") > 0.0F && (single || bare)) {
            return Component.translatable("custom.reikocars.no_place", part.displayName());
        }
        if (part.stat("bus") > 0.0F && !rearType.isBusFrame()) {
            return Component.translatable("custom.reikocars.buses_only", part.displayName());
        }
        if (part.stat("bunk") > 0.0F && sleeper <= 0.0F) {
            return Component.translatable("custom.reikocars.no_room_for_sleeper", part.displayName());
        }
        if (part.stat("truck") > 0.0F && (rearType.isBusFrame() || rearType == CarType.LOWRIDER_FRAME || rearLength() < part.stat("bed") || rearLength() > part.stat("bed_most", 999.0F))) {
            return Component.translatable(part.stat("bed") > 50.0F ? "custom.reikocars.long_rigs_only" : "custom.reikocars.trucks_only", part.displayName());
        }
        if (part.stat("bed") > rearLength() || part.stat("rotator") > 0.0F && rearLength() < 30.0F) {
            return Component.translatable("custom.reikocars.back_too_short", part.displayName());
        }
        if (part.kind() == PartKind.LIGHT_BAR && part.stat("emergency") <= 0.0F && places("light_bar").isEmpty()) {
            return Component.translatable("custom.reikocars.light_bar_trucks", part.displayName());
        }
        if (part.stat("box") > 0.0F && places("home_front_box").isEmpty()) {
            return Component.translatable("custom.reikocars.no_room_for_box", part.displayName());
        }
        return null;
    }

    /** How long it is behind the cabin, in pixels: on one that's been made out of two, as its back half was made. */
    public float rearLength() {
        return bodywork == null ? tail - bulkhead : bodywork.rear.rearLength();
    }

    /** What's called something else on a tractor: its nose, its hitch, its side panels. */
    private static final java.util.Set<PartSlot> FARM_NAMES = java.util.EnumSet.of(PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION, PartSlot.FRONT_END, PartSlot.SKIRTS, PartSlot.FRONT_BUMPER,
            PartSlot.TOW_GEAR, PartSlot.PLOW, PartSlot.LIGHT_BAR, PartSlot.DOOR_FL, PartSlot.DOOR_FR, PartSlot.DRIVETRAIN, PartSlot.TRANSMISSION, PartSlot.DASHBOARD, PartSlot.SEATS, PartSlot.ROOF);

    /** What {@code slot} is called on this frame: "Rear Left Tire", or just "Rear Tire" if there's only one. */
    public Component slotName(PartSlot slot) {
        if (toy != null) {
            boolean own = toy == Toy.SLED && switch (slot) {
                case RIM_FL, RIM_FR, TIRE_FL, TIRE_FR, BRAKES_RL, FRONT_SUSPENSION, FRONT_END, DRIVETRAIN, DIFFERENTIAL -> true;
                default -> false;
            };
            return Component.translatable("part_slot.reikocars." + (own ? "sled_" : toy.isAstride() && slot == PartSlot.STEERING_WHEEL ? "bike_" : "toy_") + slot.id());
        }
        if (bike) {
            return Component.translatable("part_slot.reikocars.bike_" + slot.id());
        }
        if (farm && FARM_NAMES.contains(slot)) {
            return Component.translatable("part_slot.reikocars.farm_" + (type == CarType.COMBINE_FRAME && (slot == PartSlot.PLOW || slot == PartSlot.SKIRTS) ? "combine_" : "") + slot.id());
        }
        if (hasBusSides() && (slot == PartSlot.DOOR_RL || slot == PartSlot.DOOR_RR)) {
            return Component.translatable("part_slot.reikocars.bus_" + slot.id()); // (a whole side, with all its windows)
        }
        return single && slot.corner() == 2 ? Component.translatable("part_slot.reikocars." + slot.kind.id() + "_rear") : slot.displayName();
    }

    /** Whether there's something for it to stand on at {@code corner}, wheel or ski or track: not on the right at the back of a three-wheeler. */
    public boolean standsOn(int corner) {
        return has(PartSlot.ALL_RIMS.get(corner)) || toy == Toy.SLED && corner == 2;
    }

    /** What must come off before what's in {@code slot} can go on or come off here. (A kart's one brake is out in the open, on its axle.) */
    public List<PartSlot> blockedBy(PartSlot slot) {
        return toy == Toy.KART && slot.kind == PartKind.BRAKE ? List.of() : slot.blockedBy();
    }

    /** Whether it's a motorcycle's, and not only built of the same sort of parts: it leans, and has a wheel at each end. */
    public boolean isMotorcycle() {
        return bike && toy == null;
    }

    /** The sorts of off-road toy there are, in the order a part's "fits" counts them. */
    public enum Toy {
        QUAD, KART, BUGGY, SLED;

        /** Whether whoever rides it sits astride it, and steers with bars. */
        public boolean isAstride() {
            return this == QUAD || this == SLED;
        }

        /** "a go-kart". */
        public Component displayName() {
            return Component.translatable("custom.reikocars.toy." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    /** How high its roof is, {@code z} back from its middle: the same all along, but on one somebody's drawn the lines of. */
    public float roofAt(float z) {
        return shell == null || shell.lines == null ? roof : shell.roof + shell.lines.roof(z);
    }

    /** The same for how far out its sides are there. */
    public float widthAt(float z) {
        return shell == null || shell.lines == null ? width : width + shell.lines.side(z);
    }

    /** How high the hood is over the middle of the engine, {@code z} from the car's middle. */
    public float hoodAt(float z) {
        return belt + (hood[0] - belt) * Math.min(1.0F, Math.max(0.0F, (cowl - z) / hood[2]));
    }
}
