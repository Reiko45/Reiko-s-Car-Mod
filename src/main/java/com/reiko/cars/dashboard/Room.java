package com.reiko.cars.dashboard;

/**
 * Where the bits of a thing are on it, in points right of its middle and up: for the picture of it, which is made once, and for what moves on it and lights up, which
 * is drawn every time. The two have to go by the same.
 */
public record Room(float u0, float v0, float u1, float v1) {
    public float wide() {
        return u1 - u0;
    }

    public float high() {
        return v1 - v0;
    }

    public float midU() {
        return (u0 + u1) / 2.0F;
    }

    public float midV() {
        return (v0 + v1) / 2.0F;
    }

    public Room in(float by) {
        return new Room(u0 + by, v0 + by, u1 - by, v1 - by);
    }

    /** All of {@code thing}. */
    public static Room all(Thing thing) {
        return new Room(-thing.w() / 2.0F, -thing.h() / 2.0F, thing.w() / 2.0F, thing.h() / 2.0F);
    }

    /**
     * Where a needle goes round: the point it turns about, how long it is, where it points at nothing (in degrees round from the right), and how far round it goes from
     * there, as a clock's hand does.
     */
    public record Gauge(float u, float v, float r, float start, float sweep) {
    }

    /** That of a dial, of either sort. */
    public static Gauge gauge(Thing thing) {
        if (thing.kind() == Thing.Kind.HALF) {
            float r = thing.w() / 2.0F;
            return new Gauge(0.0F, -thing.h() / 2.0F + 0.2F * r, r * 0.95F, 172.0F, 164.0F);
        }
        return new Gauge(0.0F, 0.0F, thing.w() / 2.0F * face(thing.style()), 225.0F, 270.0F);
    }

    /** How much of a dial there is inside what's round it. */
    static float face(int style) {
        return switch (style) {
            case 3 -> 1.0F;
            case Thing.DIAL_GLOW -> 0.94F;
            case 2 -> 0.86F;
            default -> 0.9F;
        };
    }

    // ---- bars, and figures ----

    /** Whether a bar goes up, rather than along. */
    public static boolean isUpright(Thing thing) {
        return thing.h() > thing.w();
    }

    /** The glass of a bar, or of figures. */
    public static Room glass(Thing thing) {
        return all(thing).in(thing.style() == 2 && thing.kind() == Thing.Kind.BAR ? 0.2F : 1.0F);
    }

    /** Where the picture of what a bar's about goes, or that in front of figures; null for one that has none. */
    public static Room sign(Thing thing) {
        if (thing.kind() == Thing.Kind.FIGURES && icon(thing.reading()).isEmpty()) {
            return null;
        }
        Room glass = glass(thing);
        float size = Math.min(5.5F, Math.min(glass.wide(), glass.high()) - 0.6F);
        if (isUpright(thing)) {
            return new Room(-size / 2.0F, glass.v0 + 0.5F, size / 2.0F, glass.v0 + 0.5F + size);
        }
        return new Room(glass.u0 + 0.6F, -size / 2.0F, glass.u0 + 0.6F + size, size / 2.0F);
    }

    /** What's left for the bar itself, or for the figures. */
    public static Room lit(Thing thing) {
        Room glass = glass(thing);
        Room sign = sign(thing);
        if (sign == null) {
            return glass.in(0.8F);
        }
        return isUpright(thing) ? new Room(glass.u0 + 0.7F, sign.v1 + 0.6F, glass.u1 - 0.7F, glass.v1 - 0.7F) : new Room(sign.u1 + 0.8F, glass.v0 + 0.7F, glass.u1 - 0.7F, glass.v1 - 0.7F);
    }

    /** The name of the picture for {@code reading}, or nothing for one that speaks for itself. */
    public static String icon(Reading reading) {
        return switch (reading) {
            case FUEL -> "warn_fuel";
            case TEMP -> "warn_heat";
            case OIL -> "warn_oil";
            case VOLTS -> "warn_battery";
            case BRAKES -> "warn_brakes";
            case OUTSIDE -> "warn_cold";
            case BOOST -> "job_climate";
            case NITROUS -> "job_jet";
            case RPM -> "job_cruise";
            default -> "";
        };
    }

    // ---- switches ----

    /** Where a switch's picture goes: over it, but for those that have it on them. */
    public static Room picture(Thing thing) {
        Room all = all(thing);
        if (thing.style() == Thing.SWITCH_BUTTON) {
            return new Room(-0.33F * thing.w(), -0.33F * thing.w(), 0.33F * thing.w(), 0.33F * thing.w());
        }
        if (thing.style() == Thing.SWITCH_KEY) {
            float size = Math.min(thing.w() - 2.0F, thing.h() - 4.0F);
            return new Room(-size / 2.0F, all.v1 - 1.2F - size, size / 2.0F, all.v1 - 1.2F);
        }
        float size = Math.min(thing.w() - 1.6F, thing.h() * 0.42F);
        return new Room(-size / 2.0F, all.v1 - 0.7F - size, size / 2.0F, all.v1 - 0.7F);
    }

    /** And where what's moved is. */
    public static Room works(Thing thing) {
        Room all = all(thing);
        if (thing.style() == Thing.SWITCH_BUTTON) {
            return all.in(thing.w() * 0.12F);
        }
        if (thing.style() == Thing.SWITCH_KEY) {
            return all.in(0.6F);
        }
        return new Room(all.u0 + 0.9F, all.v0 + 0.8F, all.u1 - 0.9F, picture(thing).v0 - 0.5F);
    }

    // ---- vents and screens ----

    /** What's inside a vent's frame. */
    public static Room inside(Thing thing) {
        return all(thing).in(thing.isRound() ? thing.w() * 0.1F : Math.min(1.2F, thing.h() * 0.13F));
    }

    /** The part of a screen there's a picture on. */
    public static Room picks(Thing screen) {
        float edge = screen.style() == Thing.SCREEN_FLUSH ? 0.8F : 1.3F;
        Room all = all(screen);
        return new Room(all.u0 + edge, all.v0 + edge, all.u1 - edge, all.v1 - edge);
    }

    /** How far off its plate a screen's glass is, in pixels. */
    public static float glassOff(Thing screen) {
        return switch (screen.style()) {
            case Thing.SCREEN_FLOATING -> 1.0F;
            case Thing.SCREEN_FLUSH -> 0.1F;
            default -> 0.42F;
        };
    }
}
