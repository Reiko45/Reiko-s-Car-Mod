package com.reiko.cars.client.stripe;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.wrap.WrapMap;
import com.reiko.cars.stripe.Stripes;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

/** The lines painted on all the cars of one shape: each car's are laid on it once, and the ones that haven't been seen for the longest are let go. */
public final class StripeSkins {
    private static final int KEPT = 24;

    private final Supplier<WrapMap.Builder> make;
    private final Map<Stripes, StripeMesh> meshes = new LinkedHashMap<>(8, 0.75F, true);
    @Nullable
    private StripeMap map;
    private boolean failed;

    public StripeSkins(Supplier<WrapMap.Builder> make) {
        this.make = make;
    }

    @Nullable
    StripeMap map() {
        if (map == null && !failed) {
            try {
                WrapMap.Builder builder = make.get();
                map = builder == null ? null : new StripeMap(builder);
            } catch (RuntimeException e) {
                ReikoCars.LOGGER.warn("Couldn't work out how lines go on a car", e);
            }
            failed = map == null;
        }
        return map;
    }

    @Nullable
    StripeMesh of(@Nullable Stripes stripes) {
        if (stripes == null || stripes.isNone() || map() == null) {
            return null;
        }
        StripeMesh mesh = meshes.get(stripes);
        if (mesh == null) {
            mesh = new StripeMesh(map, stripes.lines);
            meshes.put(stripes, mesh);
            if (meshes.size() > KEPT) {
                Iterator<StripeMesh> oldest = meshes.values().iterator();
                oldest.next();
                oldest.remove();
            }
        }
        return mesh;
    }

    public void close() {
        meshes.clear();
        map = null;
        failed = false;
    }
}
