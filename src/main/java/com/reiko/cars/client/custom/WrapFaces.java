package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.client.wrap.WrapMap;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;

/** Where a wrap goes on a custom car: all over its painted bodywork, but for what's rusty or plated, which it won't stick to. */
final class WrapFaces {
    private WrapFaces() {
    }

    static WrapMap.Builder of(Layout layout, CustomLook.Sheets sheets, NativeImage picture) {
        WrapMap.Builder builder = new WrapMap.Builder(picture, bounds(layout));
        for (Piece piece : layout.pieces) {
            if (!takes(layout, piece)) {
                continue;
            }
            PartMesh mesh = piece.mesh;
            CustomLook.Sheet sheet = sheets.of(piece, CustomLook.Finish.PLAIN);
            float[] corner = new float[3];
            float[] corners = new float[12];
            float[] uv = new float[8];
            float[] face = new float[32];
            for (int i = 0; i < mesh.faces; i++) {
                if (mesh.bone(i) != PartMesh.BODY || layout.hides(piece, i)) {
                    continue;
                }
                for (int c = 0; c < 4; c++) {
                    layout.corner(piece, i, c, corner);
                    CustomCarModel.vertex(face, c, corner[0], corner[1], corner[2], 0.0F, 0.0F, piece.normalX(i), piece.normalY(i), piece.normalZ(i), false);
                    corners[c * 3] = corner[0];
                    corners[c * 3 + 1] = corner[1] - layout.rise(corner[2]); // where it'd be on an ordinary suspension
                    corners[c * 3 + 2] = corner[2];
                    uv[c * 2] = sheet.x() + mesh.uvs[i * 8 + c * 2];
                    uv[c * 2 + 1] = sheet.y() + mesh.uvs[i * 8 + c * 2 + 1];
                }
                Object leaf = layout.leaf(piece, i);
                Object on = piece.isTurning() ? com.reiko.cars.custom.BikeSprings.isLow(layout, piece) ? WrapMap.LOW : WrapMap.BARS : leaf == null ? WrapMap.BODY : leaf;
                builder.add(new WrapMap.Group(on, mesh.isDetail(i)), corners, uv, piece.normalX(i), piece.normalY(i), piece.normalZ(i), face);
            }
        }
        return builder;
    }

    private static boolean takes(Layout layout, Piece piece) {
        return piece.slot != null && piece.wheel < 0 && piece.track < 0 && piece.slot != PartSlot.ROLL_CAGE && piece.fitted.rust() <= Rust.CLEAN && !piece.fitted.isBare()
                && (piece.slot.kind.group == PartKind.Group.EXTERIOR || piece.slot.kind == PartKind.HULL || layout.frame.bike && piece.slot == PartSlot.FUEL_TANK);
    }

    /** What it's stretched over: as much as the frame says, whatever panels are on it; or on a motorcycle, all the bodywork it has. */
    private static WrapMap.Bounds bounds(Layout layout) {
        FrameKind frame = layout.frame;
        if (!frame.bike) {
            return new WrapMap.Bounds(frame.width, frame.floor, frame.highest, frame.nose, frame.tail);
        }
        float[] box = {3.0F, frame.belt - 6.0F, frame.belt + 4.0F, frame.cowl, frame.tail};
        boolean any = false;
        float[] corner = new float[3];
        for (Piece piece : layout.pieces) {
            for (int i = 0; takes(layout, piece) && i < piece.mesh.faces; i++) {
                for (int c = 0; piece.mesh.bone(i) == PartMesh.BODY && c < 4; c++) {
                    layout.corner(piece, i, c, corner);
                    float y = corner[1] - layout.rise(corner[2]);
                    box = any ? new float[] {Math.max(box[0], Math.abs(corner[0])), Math.min(box[1], y), Math.max(box[2], y), Math.min(box[3], corner[2]), Math.max(box[4], corner[2])}
                            : new float[] {Math.abs(corner[0]), y, y, corner[2], corner[2]};
                    any = true;
                }
            }
        }
        return new WrapMap.Bounds(box[0] + 0.01F, box[1], box[2] + 0.01F, box[3], box[4] + 0.01F);
    }
}
