package com.reiko.cars.client.dash;

import com.mojang.math.Axis;
import com.reiko.cars.client.GpsClient;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.gps.GpsInbox;
import com.reiko.cars.gps.GpsMath;
import com.reiko.cars.network.DashPayload;
import com.reiko.cars.network.GpsPlacesPayload;
import com.reiko.cars.network.GpsRequestPayload;
import com.reiko.cars.network.PhonePayload;
import com.reiko.cars.network.PlacePayload;
import com.reiko.cars.registry.ModSounds;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The map: everywhere this player's been in a car with a screen, turned the way it's going. A tap picks a place, to go to or to keep; the way
 * there is drawn along the roads, with each turn told in good time.
 */
final class MapApp extends App {
    /** Points to a block. */
    private static final float[] ZOOMS = {4.0F, 2.0F, 1.0F, 0.5F, 0.25F, 0.125F};
    /** How far off the way there the car can be before it's worked out again, in blocks. */
    private static final float ASTRAY = 26.0F;
    private static final int KEPT_FOR_LATER = 8;
    private static final float ROW = 18.0F;

    /** Somewhere on the map. {@code waypoint} is null for one that isn't theirs. */
    private record Spot(Component name, Vec3 pos, boolean hasY, @Nullable UUID car, int color, String initials, @Nullable Waypoints.Waypoint waypoint, @Nullable Icon icon) {
    }

    /** What to do next, how far round that is, and how far there is still to go. */
    record Guide(Component text, float degrees, double left) {
    }

    private int zoom = 2;
    private boolean northUp;
    private boolean panned;
    private double panX;
    private double panZ;
    @Nullable
    private Spot picked;
    private boolean listing;
    private int tab;
    private float scroll;
    /** What's been sent from another car, newest first. */
    private final List<Spot> sent = new ArrayList<>();

    @Nullable
    private MapTiles tiles;
    @Nullable
    private ResourceKey<Level> level;
    @Nullable
    private Path world;

    @Nullable
    private Route route;
    private int routeFor = -1;
    private Vec3 routeTo = Vec3.ZERO;
    @Nullable
    private CompletableFuture<Route> finding;
    private float along;
    private int astray;
    private long foundAt;
    /** How far along the last turn that was told of is. */
    private float told = -1.0F;

    // ---- every tick ----

    @Override
    void opened(CustomCar car) {
        ask();
    }

    private static void ask() {
        PacketDistributor.sendToServer(new GpsRequestPayload(GpsRequestPayload.PLACES));
        PacketDistributor.sendToServer(new GpsRequestPayload(GpsRequestPayload.CARS));
    }

    @Override
    void tick(CustomCar car, boolean shown) {
        Minecraft minecraft = Minecraft.getInstance();
        Path here = WorldFolder.of(minecraft);
        if (tiles == null || level != car.level().dimension() || !here.equals(world)) {
            leave();
            level = car.level().dimension();
            world = here;
            tiles = new MapTiles(here, level.location());
        }
        tiles.look(minecraft, car.blockPosition());
        if (shown && car.tickCount % 200 == 0) {
            ask();
        }
        guide(minecraft, car);
    }

    /** They've got out, or gone to another world: what's on the map is put away. */
    void leave() {
        if (tiles != null) {
            tiles.close();
            tiles = null;
        }
        route = null;
        routeFor = -1;
        finding = null;
        picked = null;
        panned = false;
        told = -1.0F;
    }

    /** Keeps the way there up to date. */
    private void guide(Minecraft minecraft, CustomCar car) {
        GpsClient.Destination going = GpsClient.destination();
        long now = car.level().getGameTime();
        if (going == null || !going.dimension().equals(level)) {
            route = null;
            routeFor = -1;
            finding = null;
            return;
        }
        if (finding != null && finding.isDone()) {
            Route found = finding.isCompletedExceptionally() ? null : finding.join();
            finding = null;
            route = found;
            told = -1.0F;
            astray = 0;
        }
        if (route != null) {
            float[] nearest = route.nearest(car.getX(), car.getZ());
            along = nearest[0];
            astray = nearest[1] > ASTRAY ? astray + 1 : 0;
            Route.Turn turn = route.next(along);
            if (turn != null && turn.along() != told && turn.along() - along < 8.0 + car.displaySpeed() * 50.0) {
                told = turn.along();
                DashClient.sound(ModSounds.DASH_CHIME.get(), 1.0F, 0.35F);
            }
        }
        boolean wanted = routeFor != going.id() || routeTo.distanceToSqr(going.pos()) > 24.0 * 24.0 || astray > 30 && now - foundAt > 60L
                // (There's more of the map to go by, the farther they've been.)
                || route != null && route.roads() < 0.9F && now - foundAt > 600L && car.displaySpeed() > 0.05;
        if (wanted && finding == null && tiles != null && now - foundAt > 10L) {
            boolean fresh = routeFor != going.id();
            routeFor = going.id();
            routeTo = going.pos();
            foundAt = now;
            if (fresh) {
                route = null;
            }
            MapTiles map = tiles;
            Map<Long, byte[]> cells = map.cells();
            double x = car.getX();
            double z = car.getZ();
            Vec3 to = going.pos();
            finding = CompletableFuture.supplyAsync(() -> Route.find(Route.ground(map, cells), x, z, to.x, to.z), Util.backgroundExecutor());
        }
    }

    /** What the driver has to know now. */
    Guide guide(CustomCar car) {
        GpsClient.Destination going = GpsClient.destination();
        if (going == null) {
            return new Guide(Component.empty(), 0.0F, 0.0);
        }
        if (!going.dimension().equals(car.level().dimension())) {
            return new Guide(Component.translatable("dash.reikocars.map.elsewhere"), 0.0F, 0.0);
        }
        Vec3 at = car.position();
        double straight = Math.sqrt(Mth.square(going.pos().x - at.x) + Mth.square(going.pos().z - at.z));
        if (route == null || astray > 10) {
            float degrees = (float) GpsMath.relativeAngle(GpsMath.forward(car.getYRot()), going.pos().x - at.x, going.pos().z - at.z);
            return new Guide(Component.translatable(finding != null ? "dash.reikocars.map.finding" : "dash.reikocars.map.head_there"), degrees, straight);
        }
        double left = Math.max(straight, route.length() - along);
        float[] way = route.way(along);
        if (left > 20.0 && Math.abs(GpsMath.relativeAngle(GpsMath.forward(car.getYRot()), way[0], way[1])) > 125.0) {
            return new Guide(Component.translatable("dash.reikocars.map.turn_around"), 180.0F, left); // (it's behind them)
        }
        Route.Turn turn = route.next(along);
        if (turn == null) {
            return new Guide(Component.translatable("dash.reikocars.map.straight_on", DashClient.distance(left)), 0.0F, left);
        }
        float by = Math.abs(turn.degrees());
        String which = by > 150.0F ? "around" : (by < 55.0F ? "bear_" : by > 115.0F ? "sharp_" : "") + (turn.degrees() > 0.0F ? "right" : "left");
        double until = turn.along() - along;
        Component what = Component.translatable("dash.reikocars.map.turn." + which);
        return new Guide(until < 9.0 ? Component.translatable("dash.reikocars.map.now", what) : Component.translatable("dash.reikocars.map.in", DashClient.distance(until), what),
                turn.degrees(), left);
    }

    /** An arrow that goes up, and then that many degrees round. */
    static void arrow(Canvas canvas, float x, float y, float size, float degrees, int color) {
        float wide = size * 0.17F;
        if (Math.abs(degrees) > 150.0F) {
            // All the way round: up, over and down again.
            float r = size * 0.21F;
            float top = y - size * 0.14F;
            Strokes.line(canvas.graphics, x + r, y + size * 0.48F, x + r, top, wide, color);
            Strokes.arc(canvas.graphics, x, top, r + wide / 2.0F, wide, -90.0F, 90.0F, color);
            Strokes.line(canvas.graphics, x - r, top, x - r, top + size * 0.24F, wide, color);
            head(canvas, x - r, top + size * 0.24F, 0.0F, 1.0F, size, color);
            return;
        }
        float angle = (float) Math.toRadians(degrees);
        float dx = Mth.sin(angle);
        float dy = -Mth.cos(angle);
        float cy = y + size * 0.05F;
        Strokes.line(canvas.graphics, x, y + size * 0.48F, x, cy, wide, color);
        Strokes.circle(canvas.graphics, x, cy, wide / 2.0F, color);
        float ex = x + dx * size * 0.26F;
        float ey = cy + dy * size * 0.26F;
        Strokes.line(canvas.graphics, x, cy, ex, ey, wide, color);
        head(canvas, ex, ey, dx, dy, size, color);
    }

    private static void head(Canvas canvas, float x, float y, float dx, float dy, float size, int color) {
        float side = size * 0.24F;
        float tip = size * 0.3F;
        Strokes.quad(canvas.graphics, x + dx * tip, y + dy * tip, x - dy * side, y + dx * side, x, y, x + dy * side, y - dx * side, color);
    }

    // ---- what's on it ----

    /** A place in {@code payload} that somebody in the call has sent. */
    void receive(PlacePayload payload) {
        Component name = payload.name().isEmpty() ? Component.translatable("dash.reikocars.map.from", payload.from()) : Component.literal(payload.name());
        Spot spot = new Spot(name, payload.at().getBottomCenter(), false, null, 0x35C46A, payload.from().isEmpty() ? "P" : payload.from().substring(0, 1).toUpperCase(java.util.Locale.ROOT), null, null);
        sent.addFirst(spot);
        while (sent.size() > KEPT_FOR_LATER) {
            sent.removeLast();
        }
        if (Minecraft.getInstance().level != null && payload.level().equals(Minecraft.getInstance().level.dimension())) {
            picked = spot;
        }
        DashClient.say(Icon.PIN, Component.translatable("dash.reikocars.map.sent_you", payload.from(), name));
    }

    private static Spot spot(Waypoints.Waypoint waypoint) {
        return new Spot(Component.literal(waypoint.name), waypoint.pos(), false, null, waypoint.color, waypoint.initials(), waypoint, null);
    }

    private static Spot spot(GpsPlacesPayload.Entry place) {
        Component name = place.owner().isEmpty() ? place.kind().displayName() : Component.translatable("gps.reikocars.place_owner", place.kind().displayName(), place.owner());
        return new Spot(name, place.pos().getBottomCenter(), true, null, place.kind().color & 0xFFFFFF, "", null, null);
    }

    private static Spot spot(GpsClient.CarPin pin) {
        return new Spot(Component.literal(pin.name()), pin.pos(), true, pin.id(), pin.color() & 0xFFFFFF, pin.initials(), null, Icon.CAR);
    }

    private void go(Spot spot) {
        GpsClient.navigate(spot.name, level, spot.pos, spot.hasY, spot.car, 0xFF000000 | spot.color, spot.initials.isEmpty() ? "GPS" : spot.initials);
        DashClient.send(new DashPayload(DashPayload.SET_OFF));
        picked = null;
        listing = false;
        panned = false;
    }

    private void save(Spot spot) {
        String usual = spot.waypoint == null && spot.initials.isEmpty() && spot.icon == Icon.PIN ? Component.translatable("dash.reikocars.map.place", Waypoints.in(level).size() + 1).getString() : spot.name.getString();
        ResourceKey<Level> where = level;
        DashClient.name(Component.translatable("dash.reikocars.map.name_it"), usual, name -> {
            Waypoints.Waypoint kept = Waypoints.add(name, where, spot.pos);
            sent.remove(spot);
            picked = spot(kept);
            DashClient.say(Icon.STAR, Component.translatable("dash.reikocars.map.saved", kept.name));
        });
    }

    @Override
    void scroll(float by) {
        if (listing) {
            scroll -= Math.signum(by);
        } else {
            zoom(by > 0.0F ? -1 : 1);
        }
    }

    private void zoom(int by) {
        zoom = Mth.clamp(zoom + by, 0, ZOOMS.length - 1);
    }

    @Override
    void drag(float x, float y) {
        if (listing) {
            scroll -= y / ROW;
            return;
        }
        float angle = -turn * Mth.DEG_TO_RAD;
        float dx = x * Mth.cos(angle) - y * Mth.sin(angle);
        float dz = x * Mth.sin(angle) + y * Mth.cos(angle);
        if (!panned) {
            panned = true;
            // (It doesn't jump, though the car's not in the middle otherwise.)
            float up = (midY - carY) / ZOOMS[zoom];
            panX = -up * Mth.sin(angle);
            panZ = up * Mth.cos(angle);
        }
        panX -= dx / ZOOMS[zoom];
        panZ -= dz / ZOOMS[zoom];
    }

    // As it was last drawn: how far the map's turned round, and how far down the middle of it and the car are.
    private float turn;
    private float midY;
    private float carY;

    @Override
    void draw(Canvas canvas, Room room, CustomCar car) {
        if (tiles == null || level != car.level().dimension()) {
            return;
        }
        if (listing) {
            list(canvas, room, car);
            return;
        }
        Vec3 at = car.getPosition(canvas.partialTick);
        float yaw = car.getViewYRot(canvas.partialTick);
        float scale = ZOOMS[zoom];
        turn = northUp ? 0.0F : -(yaw + 180.0F);
        midY = room.y() + room.h() / 2.0F;
        carY = northUp ? midY : room.y() + room.h() * 0.66F;
        float midX = room.x() + room.w() / 2.0F;
        double x = panned ? at.x + panX : at.x;
        double z = panned ? at.z + panZ : at.z;
        float my = panned ? midY : carY;
        float cos = Mth.cos(turn * Mth.DEG_TO_RAD);
        float sin = Mth.sin(turn * Mth.DEG_TO_RAD);
        View view = new View(midX, my, x, z, scale, cos, sin, room);
        boolean night = car.level().getSkyDarken() > 5 || car.level().dimensionType().hasCeiling();
        canvas.fill(room.x(), room.y(), room.w(), room.h(), 0xFF18202A);
        tiles.show(canvas.graphics, midX, my, x, z, scale, turn, (float) Math.hypot(room.w(), room.h()) * 0.75F, canvas.fine, night ? 0x9AA6C4 : 0xFFFFFF);
        canvas.tappable(room.x(), room.y(), room.w(), room.h(), (tx, ty) -> {
            float ox = (room.x() + tx - view.midX) / scale;
            float oy = (room.y() + ty - view.midY) / scale;
            Vec3 there = new Vec3(Math.floor(view.x + ox * cos + oy * sin) + 0.5, at.y, Math.floor(view.z - ox * sin + oy * cos) + 0.5);
            picked = new Spot(Component.translatable("gps.reikocars.spot_xz", Mth.floor(there.x), Mth.floor(there.z)), there, false, null, 0xEF4B45, "", null, Icon.PIN);
        });
        GpsClient.Destination going = GpsClient.destination();
        boolean here = going != null && going.dimension().equals(level);
        if (here) {
            way(canvas, view, at, going.pos());
        }

        if (zoom <= 3) {
            for (GpsPlacesPayload.Entry place : GpsInbox.places()) {
                Spot spot = spot(place);
                mark(canvas, view, spot, 3.4F);
            }
        }
        for (GpsClient.CarPin pin : GpsClient.carPins(Minecraft.getInstance())) {
            mark(canvas, view, spot(pin), 5.0F);
        }
        for (Waypoints.Waypoint waypoint : Waypoints.in(level)) {
            mark(canvas, view, spot(waypoint), 5.0F);
        }
        for (Spot spot : sent) {
            mark(canvas, view, spot, 5.0F);
        }
        if (here) {
            float[] to = view.at(going.pos());
            if (view.shows(to, 8.0F)) {
                canvas.icon(Icon.FLAG, to[0] + 3.5F, to[1] - 6.0F, 15.0F, 0xFF101418);
                canvas.icon(Icon.FLAG, to[0] + 3.0F, to[1] - 6.5F, 14.0F, 0xFFFF5A4F);
            }
        }
        if (picked != null) {
            float[] to = view.at(picked.pos);
            if (view.shows(to, 8.0F)) {
                canvas.icon(Icon.PIN, to[0], to[1] - 7.0F, 18.0F, 0xFF101418);
                canvas.icon(Icon.PIN, to[0], to[1] - 7.0F, 15.0F, 0xFFFF5A4F);
            }
        }
        float[] me = view.at(at);
        if (view.shows(me, 8.0F)) {
            canvas.graphics.pose().pushPose();
            canvas.graphics.pose().translate(me[0], me[1], 0.0F);
            Strokes.circle(canvas.graphics, 0.0F, 0.0F, 8.5F, 0x503F8CFF);
            canvas.graphics.pose().mulPose(Axis.ZP.rotationDegrees(yaw + 180.0F + turn));
            canvas.icon(Icon.ARROW, 0.0F, -0.5F, 17.0F, 0xFFFFFFFF);
            canvas.icon(Icon.ARROW, 0.0F, -0.2F, 12.5F, 0xFF2F7BF5);
            canvas.graphics.pose().popPose();
        }
        controls(canvas, room);
        if (going != null) {
            guidance(canvas, room, car, going);
        }
        if (picked != null) {
            card(canvas, room, car, picked);
        }
    }

    /** How places in the world and on the screen go together. */
    private record View(float midX, float midY, double x, double z, float scale, float cos, float sin, Room room) {
        float[] at(Vec3 pos) {
            return at(pos.x, pos.z);
        }

        float[] at(double wx, double wz) {
            float dx = (float) ((wx - x) * scale);
            float dz = (float) ((wz - z) * scale);
            return new float[] {midX + dx * cos - dz * sin, midY + dx * sin + dz * cos};
        }

        boolean shows(float[] at, float edge) {
            return at[0] > room.x() - edge && at[1] > room.y() - edge && at[0] < room.right() + edge && at[1] < room.bottom() + edge;
        }

        /** Whether any of a line between them might show. */
        boolean shows(float[] a, float[] b) {
            return Math.max(a[0], b[0]) > room.x() - 4.0F && Math.min(a[0], b[0]) < room.right() + 4.0F && Math.max(a[1], b[1]) > room.y() - 4.0F && Math.min(a[1], b[1]) < room.bottom() + 4.0F;
        }
    }

    /** The way there: along the roads, or straight, in dashes, till that's known. */
    private void way(Canvas canvas, View view, Vec3 at, Vec3 to) {
        if (route == null) {
            float[] a = view.at(at);
            float[] b = view.at(to);
            float dx = b[0] - a[0];
            float dy = b[1] - a[1];
            float length = Mth.sqrt(dx * dx + dy * dy);
            for (float t = 0.0F; t < Math.min(length, 400.0F); t += 8.0F) {
                float end = Math.min(length, t + 4.5F);
                Strokes.line(canvas.graphics, a[0] + dx * t / length, a[1] + dy * t / length, a[0] + dx * end / length, a[1] + dy * end / length, 2.2F, 0xC03F8CFF);
            }
            return;
        }
        for (int pass = 0; pass < 2; pass++) {
            float wide = pass == 0 ? 5.0F : 3.2F;
            int color = pass == 0 ? 0xFF123A78 : 0xFF4B9BFF;
            for (int i = 1; i < route.size(); i++) {
                float[] a = view.at(route.x(i - 1), route.z(i - 1));
                float[] b = view.at(route.x(i), route.z(i));
                if (view.shows(a, b)) {
                    Strokes.line(canvas.graphics, a[0], a[1], b[0], b[1], wide, color);
                    if (view.shows(b, 4.0F)) {
                        Strokes.circle(canvas.graphics, b[0], b[1], wide / 2.0F, color);
                    }
                }
            }
        }
    }

    private void mark(Canvas canvas, View view, Spot spot, float radius) {
        float[] at = view.at(spot.pos);
        if (!view.shows(at, radius)) {
            return;
        }
        Strokes.circle(canvas.graphics, at[0], at[1], radius + 0.8F, 0xFF101418);
        Strokes.circle(canvas.graphics, at[0], at[1], radius, 0xFF000000 | spot.color);
        int ink = light(spot.color) ? 0xFF101418 : 0xFFFFFFFF;
        if (spot.icon != null) {
            canvas.icon(spot.icon, at[0], at[1], radius * 1.6F, ink);
        } else if (!spot.initials.isEmpty()) {
            canvas.middle(Component.literal(spot.initials), at[0] + 0.2F, at[1] - 2.2F, radius * 2.0F, 0.62F, ink);
        }
        canvas.tappable(at[0] - 6.0F, at[1] - 6.0F, 12.0F, 12.0F, () -> picked = spot);
    }

    private static boolean light(int color) {
        return (color >> 16 & 255) * 3 + (color >> 8 & 255) * 6 + (color & 255) > 1500;
    }

    private void controls(Canvas canvas, Room room) {
        float x = room.right() - 12.0F;
        float y = room.y() + 12.0F;
        int back = 0xF01A222D;
        canvas.round(Icon.PLUS, x, y, 8.0F, back, Canvas.WHITE, () -> zoom(-1));
        canvas.round(Icon.MINUS, x, y + 19.0F, 8.0F, back, Canvas.WHITE, () -> zoom(1));
        // The needle points north; a tap has the map stay that way up, or turn with the car. If it's been dragged away, it comes back first.
        canvas.round(panned ? Icon.ARROW : Icon.COMPASS, x, y + 38.0F, 8.0F, back, panned ? Canvas.BLUE : northUp ? Canvas.WHITE : 0x00FFFFFF, () -> {
            if (panned) {
                panned = false;
            } else {
                northUp = !northUp;
            }
        });
        if (!panned && !northUp) {
            canvas.graphics.pose().pushPose();
            canvas.graphics.pose().translate(x, y + 38.0F, 0.0F);
            canvas.graphics.pose().mulPose(Axis.ZP.rotationDegrees(turn));
            Strokes.quad(canvas.graphics, 0.0F, -6.0F, -2.2F, 0.0F, 0.0F, 0.0F, 2.2F, 0.0F, 0xFFFF5A4F);
            Strokes.quad(canvas.graphics, 0.0F, 6.0F, 2.2F, 0.0F, 0.0F, 0.0F, -2.2F, 0.0F, 0xFFD5DCE4);
            canvas.graphics.pose().popPose();
        }
        canvas.round(Icon.STAR, x, y + 57.0F, 8.0F, back, Canvas.AMBER, () -> {
            listing = true;
            scroll = 0.0F;
            ask();
        });
    }

    /** What to do next, along the top; and how far and how long it still is, along the bottom. */
    private void guidance(Canvas canvas, Room room, CustomCar car, GpsClient.Destination going) {
        Guide guide = guide(car);
        float wide = Math.min(room.w() - 32.0F, Math.max(118.0F, canvas.width(guide.text(), 1.0F) + 34.0F));
        float x = room.x() + 4.0F;
        float y = room.y() + 4.0F;
        canvas.cover(x, y, wide, 24.0F);
        canvas.box(x, y, wide, 24.0F, 5.0F, 0xF0174A8E);
        arrow(canvas, x + 13.0F, y + 12.0F, 16.0F, guide.degrees(), Canvas.WHITE);
        canvas.fit(guide.text(), x + 26.0F, y + 8.0F, wide - 30.0F, 1.0F, Canvas.WHITE);
        if (picked != null) {
            return;
        }
        float by = room.bottom() - 20.0F;
        canvas.cover(x, by, room.w() - 8.0F, 16.0F);
        canvas.box(x, by, room.w() - 8.0F, 16.0F, 5.0F, 0xF01A222D);
        double speed = GpsClient.speedPerSecond();
        String left = DashClient.distance(guide.left()) + (speed > 1.0 ? "  " + GpsMath.duration(guide.left() / speed) : "");
        float w = canvas.width(Component.literal(left), 0.9F);
        canvas.text(Component.literal(left), x + 6.0F, by + 4.8F, 0.9F, Canvas.GREEN);
        canvas.fit(going.name(), x + 14.0F + w, by + 4.8F, room.w() - 66.0F - w, 0.9F, Canvas.WHITE);
        canvas.button(Component.translatable("gps.reikocars.stop"), room.right() - 40.0F, by + 2.0F, 33.0F, 12.0F, 0xFF7E2A2A, Canvas.WHITE, GpsClient::stop);
    }

    /** What's been picked, and what can be done about it. */
    private void card(Canvas canvas, Room room, CustomCar car, Spot spot) {
        float high = 37.0F;
        float x = room.x() + 4.0F;
        float y = room.bottom() - high - 4.0F;
        float wide = room.w() - 8.0F;
        canvas.cover(x, y, wide, high);
        canvas.box(x, y, wide, high, 5.0F, 0xF51A222D);
        canvas.fit(spot.name, x + 6.0F, y + 5.0F, wide - 66.0F, 1.0F, Canvas.WHITE);
        canvas.right(Component.literal(DashClient.distance(Math.sqrt(Mth.square(spot.pos.x - car.getX()) + Mth.square(spot.pos.z - car.getZ())))), x + wide - 17.0F, y + 5.5F, 0.9F, Canvas.GRAY);
        canvas.icon(Icon.BACK, x + wide - 8.5F, y + 8.5F, 10.0F, Canvas.GRAY);
        canvas.tappable(x + wide - 17.0F, y, 17.0F, 17.0F, () -> picked = null);
        boolean talking = DashClient.PHONE.state() == PhonePayload.TALKING;
        int buttons = talking ? 3 : 2;
        float w = (wide - 8.0F - 4.0F * (buttons - 1)) / buttons;
        canvas.button(Component.translatable("gps.reikocars.go"), x + 4.0F, y + 18.0F, w, 15.0F, 0xFF23508F, Canvas.WHITE, () -> go(spot));
        if (spot.waypoint != null) {
            canvas.button(Component.translatable("dash.reikocars.map.remove"), x + 8.0F + w, y + 18.0F, w, 15.0F, 0xFF5C2B2E, Canvas.WHITE, () -> {
                Waypoints.remove(spot.waypoint);
                picked = null;
            });
        } else {
            canvas.button(Component.translatable("dash.reikocars.map.save"), x + 8.0F + w, y + 18.0F, w, 15.0F, Canvas.RAISED, Canvas.WHITE, () -> save(spot));
        }
        if (talking) {
            canvas.button(Component.translatable("dash.reikocars.map.send"), x + 12.0F + w * 2.0F, y + 18.0F, w, 15.0F, 0xFF1F6B3D, Canvas.WHITE, () -> send(spot.name.getString(), spot.pos));
        }
    }

    static void send(String name, Vec3 pos) {
        DashClient.send(new DashPayload(DashPayload.SEND_PLACE, 0, new UUID(0L, 0L), BlockPos.containing(pos), name.length() > 32 ? name.substring(0, 32) : name));
    }

    // ---- as a list ----

    private void list(Canvas canvas, Room room, CustomCar car) {
        canvas.cover(room.x(), room.y(), room.w(), room.h());
        canvas.round(Icon.BACK, room.x() + 12.0F, room.y() + 11.0F, 8.0F, Canvas.CARD, Canvas.WHITE, () -> listing = false);
        String[] tabs = {"waypoints", "cars", "nearby"};
        float w = (room.w() - 32.0F) / 3.0F;
        for (int i = 0; i < 3; i++) {
            int to = i;
            canvas.button(Component.translatable("dash.reikocars.map.tab." + tabs[i]), room.x() + 26.0F + i * (w + 1.5F), room.y() + 4.0F, w, 14.0F, tab == i ? 0xFF23508F : Canvas.CARD, Canvas.WHITE, () -> {
                tab = to;
                scroll = 0.0F;
            });
        }
        List<Spot> spots = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                spots.addAll(sent);
                Waypoints.in(level).forEach(waypoint -> spots.add(spot(waypoint)));
            }
            case 1 -> GpsClient.carPins(Minecraft.getInstance()).forEach(pin -> spots.add(spot(pin)));
            default -> {
                GpsInbox.places().forEach(place -> spots.add(spot(place)));
                spots.sort(Comparator.comparingDouble(spot -> spot.pos.distanceToSqr(car.position())));
            }
        }
        float y = room.y() + 22.0F;
        int rows = (int) ((room.h() - 24.0F) / ROW);
        scroll = Mth.clamp(scroll, 0.0F, Math.max(0, spots.size() - rows));
        if (spots.isEmpty()) {
            canvas.lines(Component.translatable("dash.reikocars.map.none." + tabs[tab]), room.x() + 14.0F, y + 18.0F, room.w() - 28.0F, 0.95F, Canvas.GRAY, 5, true);
        }
        for (int i = 0; i < rows && i + (int) scroll < spots.size(); i++) {
            Spot spot = spots.get(i + (int) scroll);
            float ry = y + i * ROW;
            float wide = room.w() - 8.0F;
            canvas.row(room.x() + 4.0F, ry, wide, ROW - 2.0F, false, () -> {
                picked = spot;
                listing = false;
                panned = true;
                panX = spot.pos.x - car.getX();
                panZ = spot.pos.z - car.getZ();
            });
            Strokes.circle(canvas.graphics, room.x() + 13.0F, ry + 8.0F, 5.0F, 0xFF000000 | spot.color);
            if (!spot.initials.isEmpty()) {
                canvas.middle(Component.literal(spot.initials), room.x() + 13.2F, ry + 5.8F, 10.0F, 0.62F, light(spot.color) ? 0xFF101418 : 0xFFFFFFFF);
            }
            canvas.fit(spot.name, room.x() + 22.0F, ry + 4.5F, wide - 92.0F, 0.95F, Canvas.WHITE);
            canvas.right(Component.literal(DashClient.distance(Math.sqrt(spot.pos.distanceToSqr(car.position())))), room.x() + wide - 28.0F, ry + 5.0F, 0.8F, Canvas.GRAY);
            canvas.button(Component.translatable("gps.reikocars.go"), room.x() + wide - 23.0F, ry + 2.0F, 24.0F, 12.0F, 0xFF23508F, Canvas.WHITE, () -> go(spot));
        }
        if (spots.size() > rows) {
            float share = rows / (float) spots.size();
            float track = rows * ROW - 2.0F;
            canvas.box(room.right() - 3.0F, y + track * scroll / spots.size(), 2.0F, track * share, 1.0F, Canvas.DIM);
        }
    }
}
