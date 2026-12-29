package com.reiko.cars.client.wrap;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.wrap.Sketch;
import com.reiko.cars.wrap.Wrap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

/** The wraps on all the cars of one shape: each is put on it once, and the ones that haven't been seen for the longest are let go. */
public final class WrapSkins {
    private static final int KEPT = 16;

    private final Supplier<WrapMap.Builder> make;
    private final com.reiko.cars.client.stripe.StripeSkins stripes;
    private final Map<Wrap, WrapSkin> skins = new LinkedHashMap<>(8, 0.75F, true);
    @Nullable
    private WrapMap map;
    private boolean failed;
    /** The one that's being drawn. */
    @Nullable
    private WrapSkin sketched;

    /** {@code make} works out where they go: not until there's one to put on. It may give null, if they can't. */
    public WrapSkins(Supplier<WrapMap.Builder> make) {
        this.make = make;
        this.stripes = new com.reiko.cars.client.stripe.StripeSkins(make);
    }

    /** What's painted by hand on the same cars: that goes on the same faces. */
    public com.reiko.cars.client.stripe.StripeSkins stripes() {
        return stripes;
    }

    @Nullable
    public WrapMap map() {
        if (map == null && !failed) {
            try {
                WrapMap.Builder builder = make.get();
                map = builder == null ? null : builder.build();
            } catch (RuntimeException e) {
                ReikoCars.LOGGER.warn("Couldn't work out how a wrap goes on a car", e);
            }
            failed = map == null;
        }
        return map;
    }

    /** {@code wrap} on it, or null for none. */
    @Nullable
    public WrapSkin of(@Nullable Wrap wrap) {
        if (wrap == null || wrap.isBlank() || map() == null) {
            return null;
        }
        WrapSkin skin = skins.get(wrap);
        if (skin == null) {
            skin = new WrapSkin(map);
            skin.show(wrap.pixels(), wrap::color, wrap.finish);
            skins.put(wrap, skin);
            if (skins.size() > KEPT) {
                Iterator<WrapSkin> oldest = skins.values().iterator();
                oldest.next().close();
                oldest.remove();
            }
        }
        return skin;
    }

    /** {@code sketch} as it is just now. */
    @Nullable
    public WrapSkin of(Sketch sketch) {
        if (map() == null) {
            return null;
        }
        if (sketched == null) {
            sketched = new WrapSkin(map);
        }
        sketched.show(sketch.pixels(), sketch::color, sketch.finish());
        return sketched;
    }

    public void close() {
        stripes.close();
        skins.values().forEach(WrapSkin::close);
        skins.clear();
        if (sketched != null) {
            sketched.close();
            sketched = null;
        }
    }
}
