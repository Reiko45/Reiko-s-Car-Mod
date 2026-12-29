package com.reiko.cars.client.dash;

import com.reiko.cars.custom.CustomCar;

/** One of the things a dash screen does. It has the whole of a {@link Canvas} between {@code x, y} and {@code x + w, y + h} to itself; what's round that is drawn over it. */
abstract class App {
    /** Where it goes. */
    record Room(float x, float y, float w, float h) {
        float right() {
            return x + w;
        }

        float bottom() {
            return y + h;
        }
    }

    abstract void draw(Canvas canvas, Room room, CustomCar car);

    /** Every tick, whether it's what's on or not. */
    void tick(CustomCar car, boolean shown) {
    }

    /** The wheel's been turned over it: up is above 0. */
    void scroll(float by) {
    }

    /** It's been dragged across it, in points. */
    void drag(float x, float y) {
    }

    /** It's just come up. */
    void opened(CustomCar car) {
    }
}
