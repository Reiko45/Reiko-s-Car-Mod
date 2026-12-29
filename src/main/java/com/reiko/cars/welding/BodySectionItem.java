package com.reiko.cars.welding;

/** A slice of floor, sills and roof to let into a car that's been cut through behind its front doors, to make it longer. */
public final class BodySectionItem extends HeldToolItem {
    public BodySectionItem(Properties properties) {
        super("body_section", properties);
    }

    @Override
    protected int lines() {
        return 1;
    }
}
