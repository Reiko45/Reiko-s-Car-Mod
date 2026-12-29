package com.reiko.cars.client.wiring;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.wiring.Board;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** What moves and lights up of a car's wiring, in its cabin: the switches on its panel, the fuses in their box, and the wires from one to the other. */
public final class PanelView {
    /** How near you have to be, in blocks, to see any of it, and to see the wires. */
    private static final double NEAR = 14.0;
    private static final double NEARER = 7.0;
    /** What {@link #aim} says for the fuse box, and for nothing. */
    public static final int FUSE_BOX = 100;
    public static final int NOTHING = -1;

    private static final int DARK = 0x26282C;
    private static final int STEEL = 0xC4C8CE;
    private static final int LAMP_OFF = 0x4A3A34;
    private static final int LAMP_ON = 0xFFB43C;

    private PanelView() {
    }

    /** Puts {@code pose}, which is where the car's drawn, in the layout's pixels: up on its springs with the body. */
    public static void toLayout(CustomCar car, float partialTick, PoseStack pose) {
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        Matrix4f body = car.stance().body(partialTick);
        if (body != null) {
            pose.mulPose(body);
        }
    }

    @Nullable
    public static Layout.Piece piece(CustomCar car, PartSlot slot) {
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot == slot) {
                return piece;
            }
        }
        return null;
    }

    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        if (distance > NEAR || !car.build().has(PartSlot.SWITCH_PANEL) && !car.build().has(PartSlot.FUSE_BOX)) {
            return;
        }
        Layout layout = car.layout();
        Layout.Piece panel = piece(car, PartSlot.SWITCH_PANEL);
        Layout.Piece box = piece(car, PartSlot.FUSE_BOX);
        pose.pushPose();
        toLayout(car, partialTick, pose);
        Sketch switches = null;
        Sketch fuses = null;
        if (panel != null) {
            CustomPart part = car.build().part(PartSlot.SWITCH_PANEL);
            switches = new Sketch(layout, panel, Board.of(part), pose.last(), buffers.getBuffer(Sketch.SOLID), light);
            for (int i = 0; i < Board.of(part).count(); i++) {
                drawSwitch(switches, part, i, car.isOn(Source.ALL[i]), color(car, i));
            }
        }
        if (box != null) {
            CustomPart part = car.build().part(PartSlot.FUSE_BOX);
            fuses = new Sketch(layout, box, Board.of(part), pose.last(), buffers.getBuffer(Sketch.SOLID), light);
            for (int i = 0; i < Board.of(part).count(); i++) {
                drawFuse(fuses, part, i, car.wiring().circuit(i));
            }
        }
        if (fuses != null && distance < NEARER) {
            drawWires(car, switches, fuses);
        }
        if (panel != null && distance < NEARER && car.build().has(PartSlot.SWITCH_PANEL, "switches_touch")) {
            drawLabels(car, layout, panel, pose, buffers);
        }
        pose.popPose();
    }

    /** The color of the wire to switch {@code index}, or 0 if it has none. */
    private static int color(CustomCar car, int index) {
        for (int i = 0; i < Wiring.box(car); i++) {
            Circuit circuit = car.wiring().circuit(i);
            if (circuit.source() == Source.ALL[index]) {
                return wire(circuit);
            }
        }
        return 0;
    }

    static int wire(Circuit circuit) {
        return circuit.state() == Circuit.State.BURNT ? 0x1C1A18 : bright(circuit.dye());
    }

    /** A dye's color, as plastic comes in it. */
    static int bright(DyeColor dye) {
        return switch (dye) {
            case BLACK -> 0x3A3A40;
            case RED -> 0xE2362E;
            case BLUE -> 0x3F63E8;
            case GREEN -> 0x3FA02C;
            case BROWN -> 0x9A5F33;
            default -> dye.getTextureDiffuseColor() & 0xFFFFFF;
        };
    }

    private static void drawSwitch(Sketch on, CustomPart panel, int index, boolean lit, int wire) {
        Board board = Board.of(panel);
        float u = board.u(index);
        float v = board.v(index);
        int lamp = lit ? wire == 0 ? 0x8A929C : LAMP_ON : LAMP_OFF;
        switch (panel.id()) {
            case "switches_rocker" -> {
                // A seesaw: one end in, the other out, and a window in the top one.
                float up = lit ? 0.12F : 0.42F;
                float down = lit ? 0.42F : 0.12F;
                on.box(u - 0.6F, v - 0.78F, 0.0F, u + 0.6F, v + 0.62F, 0.1F, 0x17181B, false);
                on.slab(new float[][] {{u - 0.5F, v - 0.08F, 0.0F}, {u + 0.5F, v - 0.08F, 0.0F}, {u + 0.5F, v + 0.54F, 0.0F}, {u - 0.5F, v + 0.54F, 0.0F},
                        {u - 0.5F, v - 0.08F, 0.24F}, {u + 0.5F, v - 0.08F, 0.24F}, {u + 0.5F, v + 0.54F, up}, {u - 0.5F, v + 0.54F, up}}, 0x33363C, false);
                on.slab(new float[][] {{u - 0.5F, v - 0.7F, 0.0F}, {u + 0.5F, v - 0.7F, 0.0F}, {u + 0.5F, v - 0.08F, 0.0F}, {u - 0.5F, v - 0.08F, 0.0F},
                        {u - 0.5F, v - 0.7F, down}, {u + 0.5F, v - 0.7F, down}, {u + 0.5F, v - 0.08F, 0.24F}, {u - 0.5F, v - 0.08F, 0.24F}}, 0x2A2C31, false);
                float w = (0.24F + up) / 2.0F;
                on.box(u - 0.3F, v + 0.12F, w, u + 0.3F, v + 0.34F, w + 0.05F, lit ? wire == 0 ? 0x9FB4C8 : wire : 0x4C5460, lit);
            }
            case "switches_arcade" -> {
                int cap = wire == 0 ? 0xD8DBDF : wire;
                on.round(u, v, 0.74F, 0.0F, 0.2F, 0x17181B, false);
                on.round(u, v, 0.56F, 0.2F, lit ? 0.3F : 0.52F, lit ? Sketch.mix(cap, 0xFFFFFF, 0.35F) : Sketch.shade(cap, 0.62F), lit);
            }
            case "switches_touch" -> {
                int tile = wire == 0 ? 0x1D242C : lit ? Sketch.mix(wire, 0xFFFFFF, 0.12F) : Sketch.mix(0x10161C, wire, 0.28F);
                on.box(u - 0.68F, v - 0.82F, 0.0F, u + 0.68F, v + 0.62F, 0.03F, tile, true);
                on.box(u - 0.6F, v - 0.74F, 0.03F, u + 0.6F, v - 0.62F, 0.05F, lit ? 0xFFFFFF : 0x46525E, true);
            }
            default -> {
                boolean covered = panel.is("switches_cockpit");
                on.round(u, v, 0.4F, 0.0F, 0.14F, 0x8E949C, false);
                Vector3f foot = on.at(u, v, 0.1F);
                Vector3f tip = on.at(u, v + (lit ? 0.42F : -0.42F), covered ? 0.72F : 0.86F);
                on.rod(foot, tip, 0.11F, STEEL, false);
                on.box(u - 0.15F, v + 0.62F, 0.0F, u + 0.15F, v + 0.88F, 0.1F, lamp, lit);
                if (covered) {
                    int red = lit ? 0xE23A30 : 0xC22C26;
                    if (lit) { // (flipped up, out of the way)
                        on.slab(new float[][] {{u - 0.42F, v + 0.5F, 0.0F}, {u + 0.42F, v + 0.5F, 0.0F}, {u + 0.42F, v + 0.58F, 0.0F}, {u - 0.42F, v + 0.58F, 0.0F},
                                {u - 0.42F, v + 0.86F, 1.1F}, {u + 0.42F, v + 0.86F, 1.1F}, {u + 0.42F, v + 0.98F, 1.1F}, {u - 0.42F, v + 0.98F, 1.1F}}, red, false);
                    } else {
                        for (int side = -1; side <= 1; side += 2) {
                            on.box(u + side * 0.42F, v - 0.62F, 0.1F, u + side * 0.3F, v + 0.52F, 0.95F, red, false);
                        }
                        on.box(u - 0.42F, v - 0.2F, 0.88F, u + 0.42F, v + 0.52F, 1.0F, red, false);
                    }
                }
            }
        }
    }

    /** What a fuse of {@code amps} is made in: they're the same everywhere, so you don't have to read the number. */
    static int fuseColor(int amps) {
        return switch (amps) {
            case 5 -> 0xC98A4B;
            case 10 -> 0xE03A34;
            case 15 -> 0x3F8FE0;
            case 20 -> 0xF0CE3A;
            case 30 -> 0x46B04A;
            case 40 -> 0xF08A2C;
            case Circuit.COIN -> 0xC0714A;
            default -> 0x3A3D42;
        };
    }

    private static void drawFuse(Sketch on, CustomPart box, int index, Circuit circuit) {
        Board board = Board.of(box);
        float u = board.u(index);
        float v = board.v(index);
        int amps = circuit.fuse();
        boolean bad = circuit.state() != Circuit.State.OK;
        int color = bad ? 0x2B2622 : fuseColor(amps);
        if (box.is("fuse_relay")) {
            // Breakers: a row of little levers, up or down.
            on.box(u - 0.4F, v - 0.34F, 0.0F, u + 0.4F, v + 0.34F, 0.14F, 0x3A3D42, false);
            if (amps > 0) {
                float up = bad ? -0.14F : 0.14F;
                on.box(u - 0.17F, v + up - 0.12F, 0.14F, u + 0.17F, v + up + 0.12F, 0.42F, bad ? 0xE03A34 : 0xE8EAEC, false);
                on.box(u - 0.4F, v - 0.34F, 0.14F, u - 0.26F, v + 0.34F, 0.17F, fuseColor(amps), false);
            }
            return;
        }
        if (amps == 0) {
            return;
        }
        if (amps == Circuit.COIN) {
            on.round(u, v, box.is("fuse_blade") ? 0.44F : 0.5F, 0.0F, 0.18F, bad ? 0x4A3428 : color, false);
            return;
        }
        switch (box.id()) {
            case "fuse_homemade" -> {
                // A bit of thin wire, twisted round two nails.
                Vector3f top = on.at(u, v + 0.7F, 0.24F);
                Vector3f middle = on.at(u, v + 0.05F, 0.34F);
                Vector3f bottom = on.at(u, v - 0.7F, 0.24F);
                if (bad) {
                    on.rod(top, on.at(u + 0.1F, v + 0.3F, 0.5F), 0.07F, 0x2B2622, false);
                    on.rod(bottom, on.at(u - 0.1F, v - 0.35F, 0.45F), 0.07F, 0x2B2622, false);
                } else {
                    on.rod(top, middle, 0.08F, color, false);
                    on.rod(middle, bottom, 0.08F, color, false);
                }
            }
            case "fuse_glass" -> {
                Vector3f top = on.at(u, v + 0.62F, 0.26F);
                Vector3f bottom = on.at(u, v - 0.62F, 0.26F);
                on.rod(top, bottom, 0.2F, bad ? 0x1C1A18 : Sketch.mix(color, 0xE4EEF4, 0.35F), false);
                on.rod(on.at(u, v + 0.86F, 0.26F), top, 0.26F, STEEL, false);
                on.rod(bottom, on.at(u, v - 0.86F, 0.26F), 0.26F, STEEL, false);
            }
            default -> {
                on.box(u - 0.46F, v - 0.36F, 0.0F, u + 0.46F, v + 0.36F, 0.34F, color, false);
                on.box(u - 0.28F, v - 0.14F, 0.34F, u + 0.28F, v + 0.14F, 0.37F, bad ? 0x100E0D : Sketch.mix(color, 0xFFFFFF, 0.45F), false);
            }
        }
    }

    /** The wires: from each switch's back down and across to its fuse, and out of the box to whatever else turns a circuit on. */
    private static void drawWires(CustomCar car, @Nullable Sketch switches, Sketch fuses) {
        Board box = Board.of(car.build().part(PartSlot.FUSE_BOX));
        Board panel = switches == null ? null : Board.of(car.build().part(PartSlot.SWITCH_PANEL));
        float foot = box.v(box.count() - 1) - 0.9F;
        for (int i = 0; i < Wiring.box(car); i++) {
            Circuit circuit = car.wiring().circuit(i);
            if (!circuit.isWired()) {
                continue;
            }
            float r = circuit.heavy() ? 0.13F : 0.08F;
            int color = wire(circuit);
            float u = (i - (box.count() - 1) / 2.0F) * Math.min(0.42F, 4.4F / box.count());
            Vector3f out = fuses.at(u, foot, -0.35F);
            if (circuit.source() != null && circuit.source().isSwitch() && panel != null && circuit.source().ordinal() < panel.count()) {
                int at = circuit.source().ordinal();
                Vector3f in = switches.at(panel.u(at), panel.v(panel.count() - 1) - 0.5F, -0.45F);
                sag(fuses, out, in, 1.1F + 0.16F * (i % 5), r, color);
            } else if (circuit.source() != null) {
                sag(fuses, out, fuses.at(u + 1.6F, 0.8F, -1.2F), 0.5F, r, color);
            }
            if (circuit.devices() != 0) { // off through the firewall, or under the carpet
                sag(fuses, new Vector3f(out).add(0.12F, 0.0F, 0.0F), fuses.at(2.9F + 0.1F * (i % 4), foot - 1.6F - 0.1F * i, -1.3F), 0.6F, r, color);
            }
        }
    }

    private static void sag(Sketch on, Vector3f from, Vector3f to, float drop, float r, int color) {
        int pieces = 7;
        Vector3f last = from;
        for (int i = 1; i <= pieces; i++) {
            float t = i / (float) pieces;
            Vector3f next = from.lerp(to, t, new Vector3f()).sub(0.0F, 4.0F * drop * t * (1.0F - t), 0.0F);
            on.rod(last, next, r, color, false);
            last = next;
        }
    }

    /** What's written on each button of a touchscreen. */
    private static void drawLabels(CustomCar car, Layout layout, Layout.Piece panel, PoseStack pose, MultiBufferSource buffers) {
        Board board = Board.of(car.build().part(PartSlot.SWITCH_PANEL));
        Font font = Minecraft.getInstance().font;
        Sketch at = new Sketch(layout, panel, board, pose.last(), null, 0);
        for (int i = 0; i < board.count(); i++) {
            if (color(car, i) == 0) {
                continue;
            }
            String text = car.wiring().label(car, i).getString();
            float size = Math.min(0.05F, 1.24F / Math.max(1, font.width(text)));
            float u = board.u(i);
            float v = board.v(i);
            // (Along the plate, and up it.)
            Vector3f zero = at.at(u, v, 0.06F);
            Vector3f across = at.at(u + 1.0F, v, 0.06F).sub(zero);
            Vector3f up = at.at(u, v + 1.0F, 0.06F).sub(zero);
            Vector3f out = new Vector3f(across).cross(up);
            pose.pushPose();
            pose.mulPose(new Matrix4f(across.x, across.y, across.z, 0.0F, up.x, up.y, up.z, 0.0F, out.x, out.y, out.z, 0.0F, zero.x, zero.y, zero.z, 1.0F));
            pose.scale(size, -size, size);
            font.drawInBatch(text, -font.width(text) / 2.0F, -4.0F, 0xFFFFFFFF, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
    }

    // ---- pointing at them ----

    /** Which switch somebody in the car's looking at, from {@code eye} along {@code way}; or {@link #FUSE_BOX}, or {@link #NOTHING}. */
    public static int aim(CustomCar car, Vec3 eye, Vec3 way) {
        PartPicker.Spot spot = car.spot();
        Vector3f from = spot.toModel(eye).toVector3f();
        Vector3f along = spot.turn(way).toVector3f().normalize();
        int best = NOTHING;
        float nearest = 1.0F;
        Layout.Piece panel = piece(car, PartSlot.SWITCH_PANEL);
        if (panel != null) {
            Board board = Board.of(car.build().part(PartSlot.SWITCH_PANEL));
            Sketch at = new Sketch(car.layout(), panel, board, null, null, 0);
            float reach = Math.min(board.across(), board.down() == 0.0F ? 1.9F : board.down()) * 0.62F;
            for (int i = 0; i < board.count(); i++) {
                float off = off(from, along, at.at(board.u(i), board.v(i), 0.3F)) / reach;
                if (off < nearest) {
                    nearest = off;
                    best = i;
                }
            }
        }
        Layout.Piece box = piece(car, PartSlot.FUSE_BOX);
        if (best == NOTHING && box != null) {
            Board board = Board.of(car.build().part(PartSlot.FUSE_BOX));
            Sketch at = new Sketch(car.layout(), box, board, null, null, 0);
            if (off(from, along, at.at(0.0F, -1.3F, 0.2F)) < 2.4F) {
                return FUSE_BOX;
            }
        }
        return best;
    }

    /** How far a line passes from {@code point}. */
    private static float off(Vector3f from, Vector3f way, Vector3f point) {
        Vector3f to = new Vector3f(point).sub(from);
        float along = to.dot(way);
        return along < 0.0F ? Float.MAX_VALUE : to.sub(new Vector3f(way).mul(along)).length();
    }
}
