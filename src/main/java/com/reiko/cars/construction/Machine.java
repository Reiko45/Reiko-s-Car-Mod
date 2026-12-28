package com.reiko.cars.construction;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * What makes a vehicle a construction machine: its arm, blade, bucket or boom, and the driver's hold on it. G starts
 * and stops work; while it's working the mouse buttons run the machine instead of the driver's hands, and the
 * excavator's arm and the crane's hook go where the driver looks.
 *
 * <p>The server works out where the arm should go, from the driver's own view, and what it does there. Everyone's told
 * only where it's headed; each game swings it there at the same pace, so it moves smoothly for all of them.
 */
public abstract class Machine {
    /** What it's doing, told to everyone (see {@link CarEntity#machineFlags}). */
    public static final int WORKING = 1;
    public static final int DIGGING = 2;
    public static final int TIPPING = 4;
    /** The loader's bucket is up, over a truck's side. */
    public static final int RAISED = 8;

    /** The driver's mouse buttons. */
    public static final int PRIMARY = 1;
    public static final int SECONDARY = 2;

    protected final CarEntity car;

    // Where the arm is, and was a tick ago. Swing is in degrees round from straight ahead, to the right.
    protected float swing;
    protected float swingO;
    protected float reach;
    protected float reachO;
    protected float height;
    protected float heightO;
    protected float curl;
    protected float curlO;
    private boolean placed;
    /** How far each track has run, in blocks. */
    private float trackLeft;
    private float trackLeftO;
    private float trackRight;
    private float trackRightO;

    // The driver's buttons, on the server; let go if their game stops saying so.
    private int buttons;
    private int buttonsBefore;
    private int buttonsAge;
    private int messageCooldown;
    private boolean loadChanged = true;

    protected Machine(CarEntity car) {
        this.car = car;
    }

    /** The machine a vehicle of {@code type} is, or null if it isn't one. */
    @Nullable
    public static Machine of(CarType type, CarEntity car) {
        return switch (type) {
            case EXCAVATOR -> new Excavator(car);
            case BULLDOZER -> new Bulldozer(car);
            case WHEEL_LOADER -> new WheelLoader(car);
            case CRANE -> new Crane(car);
            default -> null;
        };
    }

    // ---- what each kind says about itself ----

    /** Where the arm rides when it isn't working: swing, reach and height. */
    protected abstract Vector3f stowed();

    /** The fastest it moves in a tick: swing, reach, height and curl. */
    protected abstract float[] pace();

    /** How its bucket's turned (or, for the crane, how far it's set up), from what it's doing. */
    protected abstract float curlTarget();

    /** Its work, every tick on the server while someone's driving it with the engine running. */
    protected abstract void work(ServerLevel level, ServerPlayer driver);

    /** The driver's G, once it's sure they can: start work, or stop. Returns whether it did. */
    protected boolean start(ServerPlayer driver) {
        return true;
    }

    protected boolean stop(ServerPlayer driver) {
        return true;
    }

    /** The fastest it goes just now, in blocks a tick, if it would do {@code top}. */
    public double limit(double top) {
        return top;
    }

    /** Whether its work holds it where it is: the crane on its outriggers. */
    public boolean anchored() {
        return false;
    }

    /** Whether something in front of its blade or bucket hasn't been cleared yet, so it has to wait. */
    public boolean blocked() {
        return false;
    }

    // ---- every tick, on both sides ----

    public final void tick() {
        if (!placed) {
            // Just loaded or come into view: the arm's already where it's headed.
            placed = true;
            arrive();
        }
        swingO = swing;
        reachO = reach;
        heightO = height;
        curlO = curl;
        if (car.level() instanceof ServerLevel level) {
            serverTick(level);
        } else {
            trackLeftO = trackLeft;
            trackRightO = trackRight;
            float turn = Mth.wrapDegrees(car.getYRot() - car.yRotO) * Mth.DEG_TO_RAD * car.carType().width * 0.4F;
            trackLeft += (float) car.displaySpeed() + turn;
            trackRight += (float) car.displaySpeed() - turn;
        }
        Vector3f to = car.armTarget();
        float[] pace = pace();
        swing = Mth.wrapDegrees(swing + ease(Mth.wrapDegrees(to.x - swing), pace[0]));
        if (swing - swingO > 180.0F) {
            swingO += 360.0F;
        } else if (swing - swingO < -180.0F) {
            swingO -= 360.0F;
        }
        reach += ease(to.y - reach, pace[1]);
        height += ease(to.z - height, pace[2]);
        curl += ease(curlTarget() - curl, pace[3]);
        moved();
    }

    /** Puts the arm where it's headed at once. */
    private void arrive() {
        Vector3f at = car.armTarget();
        swing = swingO = at.x;
        reach = reachO = at.y;
        height = heightO = at.z;
        curl = curlO = curlTarget();
    }

    /** After the arm's moved, on both sides. */
    protected void moved() {
    }

    private static float ease(float off, float most) {
        return Math.abs(off) < 0.002F ? off : Mth.clamp(off * 0.35F, -most, most);
    }

    private void serverTick(ServerLevel level) {
        if (messageCooldown > 0) {
            messageCooldown--;
        }
        if (buttons != 0 && ++buttonsAge > 40) {
            buttons = 0;
        }
        if (car.getControllingPassenger() instanceof ServerPlayer driver && car.isEngineRunning() && !car.isPassenger()) {
            work(level, driver);
        } else {
            buttons = 0;
            flag(DIGGING | TIPPING, false);
        }
        buttonsBefore = buttons;
        if (loadChanged || car.tickCount % 20 == 0) {
            loadChanged = false;
            showLoad();
        }
    }

    /** Tells everyone what's in its bucket. */
    protected void showLoad() {
        car.setMachineLoad(Earthworks.count(car.bed()), Earthworks.look(car.bed()));
    }

    protected final void loadChanged() {
        loadChanged = true;
    }

    // ---- the controls ----

    public boolean working() {
        return flag(WORKING);
    }

    public boolean flag(int flag) {
        return (car.machineFlags() & flag) != 0;
    }

    protected final void flag(int flag, boolean on) {
        int flags = on ? car.machineFlags() | flag : car.machineFlags() & ~flag;
        if (flags != car.machineFlags()) {
            car.setMachineFlags(flags);
        }
    }

    /** The driver's mouse buttons, from their game. */
    public void press(ServerPlayer driver, int pressed) {
        if (car.getControllingPassenger() == driver) {
            buttons = pressed & (PRIMARY | SECONDARY);
            buttonsAge = 0;
        }
    }

    protected final boolean held(int button) {
        return (buttons & button) != 0;
    }

    /** Whether the button's just gone down. */
    protected final boolean clicked(int button) {
        return (buttons & ~buttonsBefore & button) != 0;
    }

    /** The driver's G. */
    public void toggle(ServerPlayer driver) {
        if (working()) {
            if (stop(driver)) {
                flag(WORKING | DIGGING | TIPPING | RAISED, false);
                car.setArmTarget(stowed());
                hydraulics(0.8F);
                say(driver, "stopped");
            }
            return;
        }
        if (!car.isEngineRunning()) {
            tell(driver, Component.translatable("machine.reikocars.engine_off"));
            return;
        }
        if (start(driver)) {
            flag(WORKING, true);
            hydraulics(1.0F);
            say(driver, "started");
        }
    }

    private void say(ServerPlayer driver, String what) {
        driver.displayClientMessage(Component.translatable("machine.reikocars." + car.carType().id() + "." + what), true);
    }

    /** Tells the driver something, but not over and over. */
    protected final void tell(ServerPlayer driver, Component message) {
        if (messageCooldown == 0) {
            messageCooldown = 30;
            driver.displayClientMessage(message, true);
        }
    }

    protected final void hydraulics(float pitch) {
        car.level().playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), ModSounds.HYDRAULIC.get(), SoundSource.NEUTRAL, 0.9F, pitch);
    }

    // ---- where things are ----

    /** What the driver's looking at. */
    public record Aim(Vec3 at, @Nullable BlockPos block, Direction face, @Nullable CarEntity vehicle) {
    }

    /** What {@code driver} is looking at, up to {@code range} blocks off: the ground, a wall, another vehicle, or the empty air at the end. */
    protected final Aim aim(Entity driver, double range) {
        Vec3 eye = driver.getEyePosition();
        Vec3 end = eye.add(driver.getLookAngle().scale(range));
        BlockHitResult hit = car.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, driver));
        Earthworks.Sighting vehicle = Earthworks.sight(car, eye, hit.getLocation());
        if (vehicle != null) {
            return new Aim(vehicle.at(), null, Direction.UP, vehicle.car());
        }
        return new Aim(hit.getLocation(), hit.getType() == HitResult.Type.MISS ? null : hit.getBlockPos(), hit.getDirection(), null);
    }

    /** Where {@code point} is for the arm: how far round, out and up from the machine, as far as it can reach. */
    protected final Vector3f armTo(Vec3 point) {
        Vec3 away = point.subtract(car.position());
        float yaw = (float) (Mth.atan2(-away.x, away.z) * Mth.RAD_TO_DEG);
        return ArmGeometry.clamp(car.carType(), Mth.wrapDegrees(yaw - car.getYRot()), (float) away.horizontalDistance(), (float) away.y);
    }

    /** The other way: where in the world {@code swing} degrees round, {@code reach} out and {@code height} up is. */
    protected final Vec3 inWorld(float swing, double reach, double height) {
        float yaw = (car.getYRot() + swing) * Mth.DEG_TO_RAD;
        return car.position().add(-Mth.sin(yaw) * reach, height, Mth.cos(yaw) * reach);
    }

    /** Whether the arm's where it was sent, to within {@code blocks}. */
    protected final boolean settled(double blocks) {
        Vector3f to = car.armTarget();
        return Math.abs(Mth.wrapDegrees(to.x - swing)) * Mth.DEG_TO_RAD * reach < blocks && Math.abs(to.y - reach) < blocks
                && Math.abs(to.z - height) < blocks;
    }

    /** Before it's drawn: one that's never been in a world (the Car Manual's 3D view) has its arm folded away. */
    public final void ready() {
        if (!placed) {
            arrive();
        }
    }

    public float swing(float partialTick) {
        return Mth.lerp(partialTick, swingO, swing);
    }

    public float reach(float partialTick) {
        return Mth.lerp(partialTick, reachO, reach);
    }

    public float height(float partialTick) {
        return Mth.lerp(partialTick, heightO, height);
    }

    public float curl(float partialTick) {
        return Mth.lerp(partialTick, curlO, curl);
    }

    /** How far the left or right track has run, in blocks. */
    public float track(boolean left, float partialTick) {
        return left ? Mth.lerp(partialTick, trackLeftO, trackLeft) : Mth.lerp(partialTick, trackRightO, trackRight);
    }

    /** How far round the cab's turned from the way the machine faces, in degrees: its seat goes with it. */
    public float cabSwing() {
        return 0.0F;
    }

    /** The furthest its arm might be from its middle, in blocks, so it's still drawn when only that's in view. */
    public double drawnWithin() {
        return 6.0;
    }

    /**
     * What the driver's pointing the machine at, for their game to outline: {@code shape} is measured from {@code from},
     * and {@code ready} is whether the machine can get there and do it.
     */
    public record Target(BlockPos from, net.minecraft.world.phys.shapes.VoxelShape shape, boolean ready) {
    }

    /** What {@code driver} is pointing it at, if there's something to outline. */
    @Nullable
    public Target target(net.minecraft.world.entity.player.Player driver) {
        return null;
    }

    // ---- tipping out ----

    /**
     * Tips up to {@code blocks} out at {@code point}: into the truck there, or the chest, or in a heap on the ground.
     * Returns whether anything went.
     */
    protected final boolean tipOut(ServerLevel level, ServerPlayer driver, Vec3 point, @Nullable BlockPos onto, int blocks) {
        CarEntity truck = Earthworks.truckUnder(car, driver, point);
        var chest = truck != null || onto == null || !level.mayInteract(driver, onto) ? null
                : level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, onto, Direction.UP);
        int tipped = 0;
        BlockState shown = car.machineLoadBlock();
        for (int i = 0; i < blocks; i++) {
            net.minecraft.world.item.ItemStack one = Earthworks.unload(car, stack -> true);
            if (one.isEmpty()) {
                break;
            }
            if (truck != null) {
                net.minecraft.world.item.ItemStack left = truck.bed().addItem(one);
                if (!left.isEmpty()) {
                    car.bed().addItem(left);
                    tell(driver, Component.translatable("machine.reikocars.truck_full", truck.getDisplayName()));
                    break;
                }
            } else if (chest != null) {
                net.minecraft.world.item.ItemStack left = net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(chest, one, false);
                if (!left.isEmpty()) {
                    car.bed().addItem(left);
                    tell(driver, Component.translatable("machine.reikocars.chest_full"));
                    break;
                }
            } else if (!heap(level, driver, BlockPos.containing(point), 4, one)) {
                net.minecraft.world.level.block.Block.popResource(level, BlockPos.containing(point), one);
            }
            tipped++;
        }
        if (tipped > 0) {
            loadChanged();
            if (car.tickCount % 3 == 0) {
                var sound = shown.isAir() ? net.minecraft.world.level.block.SoundType.GRAVEL : shown.getSoundType(level, BlockPos.containing(point), car);
                level.playSound(null, point.x, point.y, point.z, sound.getBreakSound(), SoundSource.BLOCKS, 0.8F, 0.75F);
            }
            if (!shown.isAir()) {
                level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, shown),
                        point.x, point.y - 0.3, point.z, 12, 0.5, 0.2, 0.5, 0.02);
            }
        }
        return tipped > 0;
    }

    /** Puts a block on the heap at {@code middle}, if it's the sort of thing that heaps. */
    protected final boolean heap(ServerLevel level, ServerPlayer driver, BlockPos middle, int radius, net.minecraft.world.item.ItemStack stack) {
        if (!Earthworks.fill(stack)) {
            return false;
        }
        BlockPos spot = Earthworks.heapSpot(level, middle, radius, pos -> level.isUnobstructed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),
                pos, net.minecraft.world.phys.shapes.CollisionContext.empty()) && !car.getBoundingBox().inflate(0.1).intersects(new net.minecraft.world.phys.AABB(pos)));
        return spot != null && Earthworks.place(level, driver, spot, stack);
    }

    // ---- saving ----

    public void save(CompoundTag tag) {
        Vector3f at = car.armTarget();
        tag.putInt("Doing", car.machineFlags() & (WORKING | RAISED));
        tag.putFloat("Swing", at.x);
        tag.putFloat("Reach", at.y);
        tag.putFloat("Height", at.z);
    }

    public void load(CompoundTag tag) {
        car.setMachineFlags(tag.getInt("Doing") & (WORKING | RAISED));
        car.setArmTarget(working() ? new Vector3f(tag.getFloat("Swing"), tag.getFloat("Reach"), tag.getFloat("Height")) : stowed());
        placed = false;
    }

    /** The machine's being broken up, blown away or picked up: lets go of what it holds. */
    public void broken() {
    }

    /** Whether the crane has a vehicle or a block on its hook. */
    public boolean carrying() {
        return false;
    }

    /** Where a vehicle on the hook hangs. */
    public Vec3 hangs(CarEntity hung) {
        return car.position();
    }
}
