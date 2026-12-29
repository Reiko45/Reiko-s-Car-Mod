package com.reiko.cars.emergency;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.fire.Firefighting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A water gun on a fire engine, worked from the driver's seat or the one beside it. It turns to throw its water where whoever's on it is
 * looking, as fast as it can turn, and drinks from the pump's tank. Its barrel's angles are worked out the same way on both sides, from
 * where the gunner looks, so only who that is and whether it's spraying is sent.
 */
public final class WaterGun {
    /** How fast it turns, in degrees a tick; and how far up and down it goes, and round, if it's on the front bumper. */
    private static final float TURNS = 9.0F;
    private static final float UP = 72.0F;
    private static final float DOWN = -16.0F;
    private static final float ROUND = 80.0F;
    /** How far away what they're looking at can be for it to be aimed at, in blocks. */
    private static final double SIGHTS = 64.0;
    /** What it throws in a tick, as so many of the fire hose's; and how hard that shoves. */
    private static final double FLOW = 2.0;
    private static final double SHOVE = 0.16;
    /** How long the server believes the button's down without hearing that it still is, in ticks. */
    private static final int BELIEVES = 25;

    private final CustomCar car;
    /** Which way the barrel points: degrees round to the car's right, and up; now and a tick ago. */
    private float yaw;
    private float yawO;
    private float pitch;
    private float pitchO;
    private int heldUntil;
    private boolean toldDry;
    private int putOut;

    WaterGun(CustomCar car) {
        this.car = car;
    }

    @Nullable
    public CustomPart part() {
        return car.build().part(PartSlot.WATER_GUN);
    }

    private boolean isInFront() {
        return part() != null && part().stat("front") > 0.0F;
    }

    // ---- who's on it ----

    /** Whoever's on it, if they're still in a seat they can work it from. */
    @Nullable
    public Player gunner() {
        int id = car.gunner();
        if (id == 0 || part() == null) {
            return null;
        }
        for (Entity passenger : car.getPassengers()) {
            if (passenger.getId() == id - 1 && passenger instanceof Player player && reaches(player)) {
                return player;
            }
        }
        return null;
    }

    /** Whether {@code player} sits where it's worked from: up front. */
    public boolean reaches(Player player) {
        int seat = car.seatOf(player);
        return part() != null && (seat == 0 || seat == 1);
    }

    /** They take hold of it, or let go of it if they have it. On the server. */
    public void take(ServerPlayer player) {
        if (!reaches(player)) {
            return;
        }
        boolean on = gunner() != player;
        if (on && gunner() != null) {
            player.displayClientMessage(Component.translatable("duty.reikocars.gun_taken", gunner().getDisplayName()), true);
            return;
        }
        leave();
        if (on) {
            car.setGunner(player.getId() + 1);
        }
        Vec3 at = car.partPosition(PartSlot.WATER_GUN);
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.7F, on ? 1.2F : 0.9F);
        player.displayClientMessage(Component.translatable(!on ? "duty.reikocars.gun_left" : car.water() <= 0 ? "duty.reikocars.gun_dry" : "duty.reikocars.gun_manned"), true);
    }

    void leave() {
        car.setGunner(0);
        heldUntil = 0;
        car.duty().setSpraying(false);
    }

    /** From its gunner's client: the button's down, or up. */
    public void press(ServerPlayer player, boolean down) {
        if (gunner() == player) {
            heldUntil = down ? car.tickCount + BELIEVES : 0;
        }
    }

    public boolean isSpraying() {
        return car.duty().isSpraying() && part() != null;
    }

    // ---- where it points ----

    /** The angles its barrel's at, for drawing it: degrees round to the car's right, and up. */
    public float yaw(float partialTick) {
        return Duty.round(partialTick, yawO, yaw);
    }

    public float pitch(float partialTick) {
        return Mth.lerp(partialTick, pitchO, pitch);
    }

    private static PartPicker.Spot spot(CustomCar car, float partialTick) {
        return new PartPicker.Spot(car.getPosition(partialTick), car.getViewYRot(partialTick), 1.0 / 16.0, 0.0F, 0.0F, car.stance().body(partialTick));
    }

    /** What it turns about, in the car's pixels. */
    private float[] pivot() {
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot == PartSlot.WATER_GUN) {
                return car.layout().point(piece, 0.0F, 0.0F, 0.0F);
            }
        }
        return new float[] {0.0F, 30.0F, 0.0F};
    }

    /** Which way its barrel points, in the world. */
    public Vec3 way(float partialTick) {
        return way(spot(car, partialTick), yaw(partialTick), pitch(partialTick));
    }

    private static Vec3 way(PartPicker.Spot spot, float yaw, float pitch) {
        float flat = Mth.cos(pitch * Mth.DEG_TO_RAD);
        return spot.turned(Mth.sin(yaw * Mth.DEG_TO_RAD) * flat, Mth.sin(pitch * Mth.DEG_TO_RAD), -Mth.cos(yaw * Mth.DEG_TO_RAD) * flat).normalize();
    }

    /** Where the water comes out. */
    public Vec3 muzzle(float partialTick) {
        return spot(car, partialTick).toWorld(pivot()).add(way(partialTick).scale((isInFront() ? 6.0 : 8.6) / 16.0));
    }

    /** Where its water goes, the way it's pointing now. */
    public Firefighting.Jet trace(float partialTick) {
        return Firefighting.trace(car.level(), muzzle(partialTick), way(partialTick), part() == null ? 1.0 : part().stat("jet"), car);
    }

    /** The way {@code gunner}'s looking, and what it takes to hit that. */
    private Vec3 aim(Player gunner) {
        Vec3 eye = gunner.getEyePosition();
        Vec3 look = gunner.getViewVector(1.0F);
        BlockHitResult hit = car.level().clip(new ClipContext(eye, eye.add(look.scale(SIGHTS)), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, gunner));
        Vec3 from = spot(car, 1.0F).toWorld(pivot());
        return hit.getType() == HitResult.Type.MISS || hit.getLocation().distanceToSqr(from) < 4.0 ? look : Firefighting.lob(from, hit.getLocation(), part().stat("jet"));
    }

    // ---- every tick ----

    /** On both sides: round toward where its gunner's looking, or back to straight ahead. */
    void tick() {
        yawO = yaw;
        pitchO = pitch;
        if (part() == null) {
            yaw = pitch = 0.0F;
            return;
        }
        Player gunner = gunner();
        float toYaw = 0.0F;
        float toPitch = 0.0F;
        if (gunner != null) {
            Vec3 way = spot(car, 1.0F).turn(aim(gunner));
            toYaw = (float) (Mth.atan2(way.x, -way.z) * Mth.RAD_TO_DEG);
            toPitch = Mth.clamp((float) Math.toDegrees(Math.asin(Mth.clamp(way.y / way.length(), -1.0, 1.0))), DOWN, UP);
            if (isInFront()) {
                toYaw = Mth.clamp(toYaw, -ROUND, ROUND);
            }
        }
        float turn = isInFront() ? toYaw - yaw : Mth.wrapDegrees(toYaw - yaw);
        yaw = Mth.wrapDegrees(yaw + Mth.clamp(turn, -TURNS, TURNS));
        pitch += Mth.clamp(toPitch - pitch, -TURNS * 0.7F, TURNS * 0.7F);
        if (car.level().isClientSide && isSpraying()) {
            Firefighting.drawSpray(car.level(), trace(1.0F), car.getRandom());
        }
    }

    /** What it throws in a tick, in millibuckets. */
    public int flow() {
        return part() == null ? 0 : (int) Math.max(1, Math.round(CarsConfig.get(CarsConfig.HOSE_FLOW) * FLOW * part().stat("jet")));
    }

    void serverTick() {
        if (car.gunner() == 0) {
            return;
        }
        if (!(gunner() instanceof ServerPlayer gunner)) {
            leave();
            return;
        }
        boolean on = car.tickCount < heldUntil;
        if (on && car.water() <= 0) {
            on = false;
            if (!toldDry) {
                gunner.displayClientMessage(Component.translatable("fire.reikocars.tank_empty"), true);
                toldDry = true;
            }
        } else if (!on) {
            toldDry = false;
        }
        if (on != car.duty().isSpraying()) {
            car.duty().setSpraying(on);
        }
        if (on) {
            car.setWater(car.water() - flow());
            putOut += Firefighting.douse(gunner, trace(1.0F), SHOVE);
            if (putOut >= 10) {
                CarAdvancements.award(gunner, "water_gun");
            }
        }
    }
}
