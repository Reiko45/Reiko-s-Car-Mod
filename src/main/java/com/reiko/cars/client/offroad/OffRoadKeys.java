package com.reiko.cars.client.offroad;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.network.OffRoadPayload;
import com.reiko.cars.offroad.Footing;
import com.reiko.cars.offroad.TirePressure;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The switches for going off the road, at the wheel of a car that has what they work; and telling the server how it's getting on there. */
public final class OffRoadKeys {
    private enum AtTheWheel implements IKeyConflictContext {
        LOCKERS, RANGE, AIR;

        @Override
        public boolean isActive() {
            CarEntity car = driving(Minecraft.getInstance());
            return car != null && Minecraft.getInstance().screen == null && switch (this) {
                case LOCKERS -> car.drivetrain().canLock();
                case RANGE -> car.drivetrain().hasLow();
                case AIR -> car.hasAirOnBoard() && TirePressure.has(car);
            };
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other instanceof AtTheWheel;
        }
    }

    public static final KeyMapping LOCKERS = key("lock_diffs", InputConstants.KEY_EQUALS, AtTheWheel.LOCKERS);
    public static final KeyMapping RANGE = key("low_range", InputConstants.KEY_BACKSLASH, AtTheWheel.RANGE);
    public static final KeyMapping AIR_OUT = key("air_down", InputConstants.KEY_LBRACKET, AtTheWheel.AIR);
    public static final KeyMapping AIR_IN = key("air_up", InputConstants.KEY_RBRACKET, AtTheWheel.AIR);
    public static final List<KeyMapping> KEYS = List.of(LOCKERS, RANGE, AIR_OUT, AIR_IN);

    /** What the server was last told about the car we're driving. */
    @Nullable
    private static CarEntity told;
    private static double toldSunk;
    private static boolean toldStuck;
    private static boolean toldClimbing;

    private OffRoadKeys() {
    }

    private static KeyMapping key(String name, int key, IKeyConflictContext where) {
        return new KeyMapping("key.reikocars." + name, where, InputConstants.Type.KEYSYM, key, "key.categories.reikocars");
    }

    /** The car we're at the wheel of, or null. */
    @Nullable
    public static CarEntity driving(Minecraft minecraft) {
        return minecraft.player != null && minecraft.player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == minecraft.player ? car : null;
    }

    /** Every tick, before the car's. */
    public static void tick(Minecraft minecraft) {
        CarEntity car = driving(minecraft);
        if (car == null) {
            told = null;
            KEYS.forEach(KeyMapping::consumeClick);
            return;
        }
        while (LOCKERS.consumeClick()) {
            PacketDistributor.sendToServer(OffRoadPayload.press(OffRoadPayload.LOCK));
        }
        while (RANGE.consumeClick()) {
            PacketDistributor.sendToServer(OffRoadPayload.press(OffRoadPayload.LOW_RANGE));
        }
        if (AIR_OUT.isDown() != AIR_IN.isDown()) {
            PacketDistributor.sendToServer(OffRoadPayload.press(AIR_IN.isDown() ? OffRoadPayload.AIR_IN : OffRoadPayload.AIR_OUT));
        }
        Footing footing = car.footing();
        double sunk = footing.sunk();
        if (car != told) {
            told = car;
            toldSunk = car.sunk();
            toldStuck = toldClimbing = false;
        }
        boolean changed = footing.isStuck() != toldStuck || footing.isClimbing() != toldClimbing;
        if (changed || Math.abs(sunk - toldSunk) > 0.01 && car.tickCount % 2 == 0 || sunk <= 0.0 && toldSunk > 0.0) {
            toldSunk = sunk;
            toldStuck = footing.isStuck();
            toldClimbing = footing.isClimbing();
            PacketDistributor.sendToServer(OffRoadPayload.state(sunk, toldStuck, toldClimbing));
        }
    }
}
