package com.reiko.cars.car;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * A car's tank as a fluid handler, so buckets, BuildCraft tanks and other mods' fluid items can fill it. It only
 * takes the car's own kind of fuel, turns it into energy on the way in, and can't be drained. (An electric one with a range
 * extender has a gasoline tank for that.)
 */
public final class CarTank implements IFluidHandler {
    private final CarEntity car;

    public CarTank(CarEntity car) {
        this.car = car;
    }

    /** What goes in it. */
    private FuelType kind() {
        return car.isElectric() && car.takesFuel(FuelType.GASOLINE) ? FuelType.GASOLINE : car.fuelType();
    }

    /** MJ of room in it, and how full it is, 0 to 1. */
    public double room() {
        return car.fuelRoom(kind());
    }

    public float fraction() {
        return car.fuelFraction(kind());
    }

    @Override
    public int getTanks() {
        return 1;
    }

    /** The tank holds energy rather than a fluid, so it never reports one. */
    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    /** Room left, in buckets of light fuel. */
    @Override
    public int getTankCapacity(int tank) {
        return (int) Math.round(car.baseTank() / car.fuelType().bucketEnergy * 1000.0);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return CarFuel.runs(car, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!CarFuel.runs(car, resource) || car.level().isClientSide) {
            return 0;
        }
        int amount = Math.min(resource.getAmount(), CarFuel.millibucketsThatFit(resource, room()));
        if (amount > 0 && action.execute()) {
            car.addFuel(kind(), CarFuel.energyOf(resource, amount));
        }
        return Math.max(0, amount);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }
}
