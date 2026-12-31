package com.reiko.cars.bikeparts;

/** What's cut through the side of a fairing or a tail, for air to get out by. */
public enum Vents {
    NONE(0.0F, 0.0F), SLOTS(0.62F, 0.35F), GILLS(0.75F, 0.45F), HOLES(0.55F, 0.3F), MESH(0.95F, 0.8F), WINDOW(1.0F, 1.0F);

    /** How much of an engine's heat gets out by them; and how much they get in the wind's way. */
    final float cools;
    final float drags;

    Vents(float cools, float drags) {
        this.cools = cools;
        this.drags = drags;
    }

    /**
     * What's there, {@code a} along from the middle of where they go, back to front, and {@code b} up, both from -1 to 1: 0 for what they're cut in, 1 for a hole, and 2 for a wire
     * across one, or an edge that's folded in.
     *
     * @param long_ how long that is, and {@code tall} how tall, in pixels
     */
    int at(float a, float b, float long_, float tall) {
        float x = a * long_ / 2.0F;
        float y = b * tall / 2.0F;
        return switch (this) {
            case NONE -> 0;
            // Two long ones, leaning.
            case SLOTS -> {
                float at = x + y * 0.42F;
                float near = Math.min(Math.abs(at - long_ * 0.23F), Math.abs(at + long_ * 0.23F));
                yield Math.abs(b) > 0.92F ? 0 : near < long_ * 0.1F ? 1 : near < long_ * 0.1F + 0.2F ? 2 : 0;
            }
            // A shark's.
            case GILLS -> {
                if (Math.abs(b) > 1.0F - 0.35F * Math.abs(a) || Math.abs(a) > 0.96F) {
                    yield 0;
                }
                float at = (x + 0.5F * y * y / Math.max(0.5F, tall) * 1.6F + long_) / (long_ / 5.0F);
                float in = at - (float) Math.floor(at);
                yield in < 0.36F ? 1 : in < 0.52F ? 2 : 0;
            }
            case HOLES -> {
                float gap = 1.25F;
                int row = Math.round(y / gap);
                float ax = x + (Math.floorMod(row, 2) == 0 ? 0.0F : gap / 2.0F);
                int column = Math.round(ax / gap);
                float far = (float) Math.hypot(ax - column * gap, y - row * gap);
                boolean in = Math.abs(row * gap) < tall / 2.0F - 0.4F && Math.abs(column * gap) < long_ / 2.0F - 0.4F;
                yield !in ? 0 : far < 0.36F ? 1 : far < 0.52F ? 2 : 0;
            }
            case MESH, WINDOW -> {
                float corner = 0.9F;
                float dx = Math.max(0.0F, Math.abs(x) - (long_ / 2.0F - corner));
                float dy = Math.max(0.0F, Math.abs(y) - (tall / 2.0F - corner));
                float in = corner - (float) Math.hypot(dx, dy);
                if (in < 0.0F) {
                    yield 0;
                }
                if (in < 0.22F) {
                    yield 2;
                }
                yield this == WINDOW ? 1 : (float) Math.abs(Math.sin((x + y) * 4.4F)) < 0.34F || (float) Math.abs(Math.sin((x - y) * 4.4F)) < 0.34F ? 2 : 1;
            }
        };
    }
}
