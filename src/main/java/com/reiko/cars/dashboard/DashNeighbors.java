package com.reiko.cars.dashboard;

import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;

/**
 * What stands on a dashboard, or hangs under one, moved to where the edges of one of somebody's own are: up on a hump, or up under one that's slim. The frames have places
 * for these on the dashboards that come ready made, which are all as high as each other.
 */
public final class DashNeighbors {
    /** How far the windshield leans back for each pixel up; and as far as anything's moved to be clear of it. */
    private static final float GLASS = 1.33F;
    private static final float FAR = 2.2F;

    private enum Where {
        ON_TOP, ON_FACE, UNDER, TUCKED
    }

    private DashNeighbors() {
    }

    /** {@code pieces} of what's in {@code slot}, where they go with {@code dash} on {@code frame}. */
    public static List<Piece> make(List<Piece> pieces, PartSlot slot, FrameKind frame, DashDesign dash) {
        if (where(slot, pieces.getFirst()) == null || frame.places(PartSlot.DASHBOARD.id()).isEmpty()) {
            return pieces;
        }
        FrameKind.Place home = frame.places(PartSlot.DASHBOARD.id()).getFirst();
        DashFace face = new DashFace(dash, home.model());
        List<Piece> out = new ArrayList<>();
        for (Piece piece : pieces) {
            Where where = where(slot, piece);
            if (where == null) {
                out.add(piece);
                continue;
            }
            // How high the highest of it is that this is over, or how low the lowest it's under.
            float by = -99.0F;
            float forward = 0.0F;
            for (int i = 0; i <= 4; i++) {
                float x = piece.at(0) - home.x() + piece.mesh.min[0] + (piece.mesh.max[0] - piece.mesh.min[0]) * i / 4.0F;
                by = Math.max(by, where == Where.ON_TOP || where == Where.ON_FACE ? face.over(x) : face.under(x));
                forward = Math.max(forward, face.out(x));
            }
            out.add(switch (where) {
                case ON_TOP -> piece.moved(0.0F, by, Math.clamp(by * GLASS, 0.0F, FAR));
                case ON_FACE -> piece.moved(0.0F, by, forward);
                case UNDER -> piece.moved(0.0F, -by, 0.0F);
                // Out of sight under it, for what blows through its vents.
                case TUCKED -> piece.moved(0.0F, home.y() + face.base - DashFace.TALL - by - 0.1F - piece.at(1) - piece.mesh.max[1], -0.6F);
            });
        }
        return out;
    }

    /** Where {@code piece} goes on a dashboard, or null for one that's got nothing to do with it. */
    private static Where where(PartSlot slot, Piece piece) {
        if (piece.fitted == null) {
            return null;
        }
        return switch (slot) {
            case GAUGES -> piece.fitted.part().stat("pillar") > 0.0F ? null : piece.fitted.part().stat("under") > 0.0F ? Where.UNDER : Where.ON_TOP;
            case DASH_SCREEN -> Where.ON_FACE;
            case RADAR, DASHCAM -> Where.ON_TOP;
            case ALARM -> piece.mesh.model.equals("led") ? Where.ON_TOP : Where.UNDER;
            case BACKUP_CAMERA -> piece.mesh.model.equals("screen") ? Where.ON_TOP : null;
            case CLIMATE -> piece.fitted.part().stat("fan") > 0.0F ? Where.ON_TOP : piece.fitted.part().stat("dry") > 0.0F ? null : Where.TUCKED;
            case SWITCH_PANEL, FUSE_BOX, REMOTE_START -> Where.UNDER;
            case BRAKE_BALANCE -> piece.mesh.model.equals("knob") ? Where.UNDER : null;
            default -> null;
        };
    }
}
