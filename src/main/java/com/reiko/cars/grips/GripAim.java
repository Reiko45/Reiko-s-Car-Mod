package com.reiko.cars.grips;

import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** Which of the things on a steering wheel of somebody's own is being looked at. */
public final class GripAim {
    /** What can be looked at, besides one of its buttons, by number: nothing, or the middle of it. */
    public static final int NOTHING = -1;
    public static final int HUB = -2;
    /** As far as an arm reaches, in the model's pixels; and how much further off a button than it's big still counts. */
    private static final float REACH = 26.0F;
    private static final float SPARE = 0.1F;

    private GripAim() {
    }

    /**
     * What's on the steering wheel where somebody's looking, from {@code eye} along {@code way}, both in the pixels of its layout, with the wheel turned {@code degrees} to the left:
     * a button's number, or {@link #HUB}, or {@link #NOTHING}.
     */
    public static int aim(Layout layout, GripDesign design, float degrees, Vector3f eye, Vector3f way) {
        List<Layout.Source> sources = layout.sources(PartSlot.STEERING_WHEEL);
        for (Layout.Source source : sources) {
            if (sources.size() > 1 && !layout.kept(source, 0.0F, 0.0F, 0.0F)) {
                continue;
            }
            String model = source.piece().mesh.model;
            Vector3f zero = at(layout, source, model, 0.0F, 0.0F, 0.0F);
            Vector3f x = at(layout, source, model, 1.0F, 0.0F, 0.0F).sub(zero);
            Vector3f y = at(layout, source, model, 0.0F, 1.0F, 0.0F).sub(zero);
            Vector3f z = at(layout, source, model, 0.0F, 0.0F, 1.0F).sub(zero);
            for (int i = 0; i < 4; i++) {
                if (GripForm.hasButton(design, i)) {
                    float[] button = GripForm.button(design, i);
                    float[] on = on(eye, way, zero, x, y, z, button[2] + 0.06F, degrees);
                    if (on != null && Math.hypot(on[0] - button[0], on[1] - button[1]) < button[3] + SPARE) {
                        return i;
                    }
                }
            }
            float[] on = on(eye, way, zero, x, y, z, 0.24F - GripForm.dish(design), degrees);
            if (on != null && Math.hypot(on[0], on[1]) < GripForm.hub(design)) {
                return HUB;
            }
        }
        return NOTHING;
    }

    private static Vector3f at(Layout layout, Layout.Source source, String model, float x, float y, float z) {
        float[] in = GripShapes.put(model, x, y, z);
        return new Vector3f(layout.point(source, in[0], in[1], in[2]));
    }

    /** Where a line goes through the plane {@code high} towards the driver from the wheel's own, right of its middle and up, as it'd be if it were straight; or null if that's out of reach. */
    private static float[] on(Vector3f eye, Vector3f way, Vector3f zero, Vector3f x, Vector3f y, Vector3f z, float high, float degrees) {
        Vector3f normal = new Vector3f(z).normalize();
        float into = way.dot(normal);
        if (into > -1.0E-4F) { // (from the front of it, there's only its back to see)
            return null;
        }
        Vector3f middle = new Vector3f(z).mul(high).add(zero);
        float far = new Vector3f(middle).sub(eye).dot(normal) / into;
        if (far <= 0.0F || far > REACH) {
            return null;
        }
        Vector3f on = new Vector3f(way).mul(far).add(eye).sub(middle);
        float u = on.dot(x) / x.lengthSquared();
        float v = on.dot(y) / y.lengthSquared();
        float cos = Mth.cos(degrees * Mth.DEG_TO_RAD);
        float sin = Mth.sin(degrees * Mth.DEG_TO_RAD);
        return new float[] {u * cos + v * sin, v * cos - u * sin};
    }
}
