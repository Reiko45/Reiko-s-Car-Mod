package com.reiko.cars.lift;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;

/**
 * Where a lift's pads go under a car: how far out from its middle, how high the metal is there, and how far in front of its middle
 * and behind it, in pixels. ({@code tools/models} says where each one's sills and frame rails are.)
 */
public record LiftPoints(float x, float y, float front, float rear) {
    public static LiftPoints of(CarEntity car) {
        if (car instanceof CustomCar custom) {
            Layout layout = custom.layout();
            float front = Math.max(layout.frame.frontAxle + 7.5F, -13.0F);
            float rear = Math.min(layout.frame.rearAxle - 7.5F, 13.0F);
            return new LiftPoints(layout.frame.width - 5.4F, layout.frame.floor - 0.6F + Math.min(layout.rise(front), layout.rise(rear)), -front, rear);
        }
        return switch (car.carType()) {
            case SPORTS_CAR -> new LiftPoints(9.6F, 2.4F, 9.0F, 10.0F);
            case MUSCLE_CAR -> new LiftPoints(9.8F, 3.0F, 11.0F, 11.0F);
            case CONVERTIBLE -> new LiftPoints(9.0F, 2.6F, 9.0F, 9.0F);
            case HATCHBACK -> new LiftPoints(9.4F, 3.4F, 7.5F, 7.5F);
            case CITY_EV -> new LiftPoints(9.2F, 3.4F, 6.5F, 6.5F);
            case MINIVAN -> new LiftPoints(10.4F, 5.4F, 12.0F, 12.0F);
            case PICKUP_TRUCK -> new LiftPoints(6.2F, 5.0F, 11.0F, 9.0F);
            case HEAVY_PICKUP -> new LiftPoints(6.4F, 8.0F, 12.0F, 11.0F);
            case ELECTRIC_PICKUP -> new LiftPoints(8.6F, 5.4F, 12.0F, 11.0F);
            case OFF_ROADER -> new LiftPoints(10.4F, 6.8F, 9.0F, 8.0F);
            case DELIVERY_VAN, AMBULANCE -> new LiftPoints(6.2F, 6.2F, 13.0F, 12.0F);
            case ELECTRIC_VAN -> new LiftPoints(8.0F, 5.6F, 13.0F, 13.0F);
            case MAIL_VAN, ICE_CREAM_TRUCK -> new LiftPoints(6.2F, 5.2F, 13.0F, 13.0F);
            default -> new LiftPoints(9.4F, 3.4F, 10.0F, 10.0F);
        };
    }
}
