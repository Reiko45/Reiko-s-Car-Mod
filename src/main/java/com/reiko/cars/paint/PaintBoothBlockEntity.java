package com.reiko.cars.paint;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** A Paint Booth: which car's in it, and the paint it's spraying on that, from its nose to its tail. */
public final class PaintBoothBlockEntity extends BlockEntity {
    /** How far from the console the booth's floor can be, in blocks. */
    public static final int REACH = 8;
    /** How far to the side of a point on the car there can be floor, and still be under it. */
    private static final int ASIDE = 1;
    /** How long a job takes, in ticks: so much to start with, and so much for each block of the car it goes over. */
    private static final int START = 24;
    private static final int PER_BLOCK = 20;
    /** How long to wait for the car to turn up again after the chunk's been loaded, before giving up on it. */
    private static final int PATIENCE = 60;

    /** How things stand with whatever's in the booth. */
    public enum Status {
        NO_FLOOR, NO_CAR, NO_ROOF, NOT_YOURS, MOVING, READY, SPRAYING;

        public static final Status[] ALL = values();
    }

    /**
     * Paint on its way onto a car.
     *
     * @param before the color a car from the factory had, which it turns from bit by bit
     * @param from   where along the car it starts, 0 to 1, and {@code to} where it's done
     */
    private record Job(UUID car, int paint, PaintScope scope, int before, float from, float to, int length) {
    }

    @Nullable
    private Job job;
    /** How long the job's been going, and for how long the car hasn't been there. */
    private int ticks;
    private int missing;
    @Nullable
    private UUID startedBy;
    /** What was mixed last, to start from. */
    private int mixed = Paint.of(0xB02E26, PaintFinish.METALLIC, null);
    private boolean anyFloor;
    private long lookedAt = -1L;

    public PaintBoothBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PAINT_BOOTH.get(), pos, state);
    }

    public boolean isSpraying() {
        return job != null;
    }

    /** How far the job's got, 0 to 1. */
    public float progress() {
        return job == null ? 0.0F : Mth.clamp((float) ticks / job.length, 0.0F, 1.0F);
    }

    public int mixed() {
        return mixed;
    }

    public void setMixed(int paint) {
        if (paint != mixed) {
            mixed = paint;
            setChanged();
        }
    }

    // ---- what's in the booth ----

    private static boolean isFloor(net.minecraft.world.level.Level level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.BOOTH_FLOOR.get());
    }

    /** Whether there's any of the booth's floor near it. Looked for again now and then. */
    private boolean hasFloor() {
        if (level != null && (lookedAt < 0L || level.getGameTime() - lookedAt >= 20L || level.getGameTime() < lookedAt)) {
            lookedAt = level.getGameTime();
            anyFloor = BlockPos.betweenClosedStream(worldPosition.offset(-REACH, -2, -REACH), worldPosition.offset(REACH, 1, REACH)).anyMatch(pos -> isFloor(level, pos));
        }
        return anyFloor;
    }

    /** Whether {@code car} stands on the booth's floor, front, middle and back, near enough to this. */
    private boolean isIn(CarEntity car) {
        for (int i = -1; i <= 1; i++) {
            Vec3 at = car.position().add(car.forward().scale(i * car.length() * 0.3));
            BlockPos under = BlockPos.containing(at.x, at.y + 0.25, at.z);
            boolean floor = false;
            for (BlockPos pos : BlockPos.betweenClosed(under.offset(-ASIDE, -1, -ASIDE), under.offset(ASIDE, 0, ASIDE))) {
                floor |= isFloor(car.level(), pos) && Math.abs(pos.getX() - worldPosition.getX()) <= REACH && Math.abs(pos.getZ() - worldPosition.getZ()) <= REACH;
            }
            if (!floor) {
                return false;
            }
        }
        return true;
    }

    /** The car that's in the booth, the nearest if there are several; or null. */
    @Nullable
    public CarEntity car() {
        CarEntity best = null;
        if (level != null) {
            Vec3 middle = Vec3.atCenterOf(worldPosition);
            for (CarEntity car : level.getEntitiesOfClass(CarEntity.class, new AABB(worldPosition).inflate(REACH + 2.0, 4.0, REACH + 2.0))) {
                if ((best == null || car.distanceToSqr(middle) < best.distanceToSqr(middle)) && isIn(car)) {
                    best = car;
                }
            }
        }
        return best;
    }

    /** Whether there's a roof of some sort over the whole of {@code car} (glass will do), for the dust to land on instead of the paint. */
    private static boolean isCovered(CarEntity car) {
        for (int i = -1; i <= 1; i++) {
            Vec3 at = car.position().add(car.forward().scale(i * car.length() * 0.35));
            if (car.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z)) <= at.y + 1.0) {
                return false;
            }
        }
        return true;
    }

    /** How things stand, for {@code player}. */
    public Status status(Player player) {
        if (isSpraying()) {
            return Status.SPRAYING;
        }
        CarEntity car = car();
        if (car == null) {
            return hasFloor() ? Status.NO_CAR : Status.NO_FLOOR;
        }
        return !isCovered(car) ? Status.NO_ROOF : !car.canManage(player) ? Status.NOT_YOURS : isBusy(car) ? Status.MOVING : Status.READY;
    }

    private static boolean isBusy(CarEntity car) {
        return car.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4 || car.isPassenger() || car.getControllingPassenger() != null;
    }

    // ---- spraying ----

    /** Has {@code player} pay for {@code paint} on {@code scope} of the car that's in the booth, and starts putting it on. */
    public boolean start(Player player, int paint, PaintScope scope) {
        CarEntity car = car();
        if (level == null || level.isClientSide || car == null || status(player) != Status.READY || isDone(car, paint, scope)) {
            return false;
        }
        List<PaintScope.Spot> spots = scope.spots(car);
        if (spots.isEmpty() || !PaintCost.pay(player, PaintCost.of(paint, scope.pots(car)))) {
            return false;
        }
        boolean whole = !(car instanceof CustomCar) || scope.group() == PaintScope.Group.WHOLE;
        float from = whole ? 0.0F : spots.getFirst().along();
        float to = whole ? 1.0F : spots.getLast().along();
        job = new Job(car.getUUID(), paint, scope, car.color(), from, to, START + Math.round((to - from) * car.length() * PER_BLOCK));
        ticks = 0;
        missing = 0;
        startedBy = player.getUUID();
        setMixed(paint);
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 1.2F);
        return true;
    }

    /** Whether everything {@code scope} takes in on {@code car} has {@code paint} on it already. */
    public static boolean isDone(CarEntity car, int paint, PaintScope scope) {
        return !(bodywork(car, scope) && com.reiko.cars.bodyshop.BodyShop.wantsPaint(car)) && scope.spots(car).stream().allMatch(spot -> on(car, spot.slot()) == paint);
    }

    /** Whether {@code scope} takes in all of {@code car}'s outside. */
    private static boolean bodywork(CarEntity car, PaintScope scope) {
        return !(car instanceof CustomCar) || scope.group() == PaintScope.Group.WHOLE || scope.group() == PaintScope.Group.BODY;
    }

    /** The paint that's on what's in {@code slot} of {@code car}, or on its frame (or all of it, if it isn't built from parts). */
    private static int on(CarEntity car, @Nullable PartSlot slot) {
        Fitted fitted = slot == null || !(car instanceof CustomCar custom) ? null : custom.build().get(slot);
        return fitted == null ? car.color() : fitted.color();
    }

    void serverTick() {
        if (job == null || !(level instanceof ServerLevel world)) {
            return;
        }
        CarEntity car = world.getEntity(job.car) instanceof CarEntity found && isIn(found) && !isBusy(found) ? found : null;
        if (car == null) {
            if (++missing > (ticks == 0 ? PATIENCE : 5)) {
                job = null; // it's driven off: what's on it stays on it
                setChanged();
            }
            return;
        }
        missing = 0;
        ticks++;
        // Over it a little ahead of where the paint's dry.
        float share = Mth.clamp((ticks - START * 0.5F) / Math.max(1.0F, job.length - START), 0.0F, 1.0F);
        float along = Mth.lerp(share, job.from, job.to);
        if (ticks % 2 == 0) {
            mist(world, car, along);
        }
        if (ticks % 7 == 1 && ticks < job.length - 6) {
            world.playSound(null, car.getX(), car.getY() + 0.8, car.getZ(), ModSounds.SPRAY.get(), SoundSource.BLOCKS, 0.7F, 0.92F + world.random.nextFloat() * 0.12F);
        }
        boolean last = ticks >= job.length;
        if (last || ticks % 4 == 0) {
            coat(car, last ? 2.0F : along - 0.03F, last ? 1.0F : share);
        }
        if (last) {
            finish(world, car);
        }
        setChanged();
    }

    /** Puts the paint on as much of {@code car} as it's got to: up to {@code along} its length, or {@code share} of the way from its color before. */
    private void coat(CarEntity car, float along, float share) {
        if (!(car instanceof CustomCar custom)) {
            car.setColor(share < 0.5F ? Paint.recolored(job.before, blend(job.before, job.paint, share)) : Paint.recolored(job.paint, blend(job.before, job.paint, share)));
            return;
        }
        Build build = custom.build();
        for (PaintScope.Spot spot : job.scope.spots(car)) {
            if (spot.along() > along) {
                continue;
            }
            if (spot.slot() == null) {
                custom.setBaseColor(job.paint);
            } else if (build.get(spot.slot()).color() != job.paint) {
                build = build.with(spot.slot(), build.get(spot.slot()).withColor(job.paint));
            }
        }
        if (!build.equals(custom.build())) {
            custom.setBuild(build);
        }
    }

    private static int blend(int from, int to, float share) {
        int rgb = 0;
        for (int shift = 0; shift < 24; shift += 8) {
            rgb |= Math.round(Mth.lerp(share, from >> shift & 255, to >> shift & 255)) << shift;
        }
        return rgb;
    }

    /** Fine drops of paint from both sides and from above, {@code along} the way from its nose to its tail; and the haze they leave. */
    private void mist(ServerLevel level, CarEntity car, float along) {
        boolean custom = car instanceof CustomCar;
        double length = custom ? (((CustomCar) car).frame().tail - ((CustomCar) car).frame().nose) / 16.0 : car.length();
        double front = custom ? -((CustomCar) car).frame().nose / 16.0 : length / 2.0;
        Vec3 forward = car.forward();
        Vec3 side = new Vec3(-forward.z, 0.0, forward.x);
        Vec3 middle = car.position().add(forward.scale(front - along * length));
        double wide = car.carType().width / 2.0 + 0.45;
        double high = car.carType().height;
        DustParticleOptions drops = dust(job.paint, 1.5F);
        DustParticleOptions other = Paint.second(job.paint) == null ? drops : dust(Paint.rgb(Paint.second(job.paint)), 1.1F);
        for (int i = -1; i <= 1; i += 2) {
            Vec3 at = middle.add(side.scale(i * wide));
            double up = 0.25 + (0.5 + 0.5 * Math.sin(ticks * 0.55 + i)) * (high - 0.1);
            level.sendParticles(drops, at.x, at.y + up, at.z, 5, 0.12, 0.14, 0.12, 0.0);
            level.sendParticles(other, at.x, at.y + up * 0.8, at.z, 2, 0.15, 0.3, 0.15, 0.0);
        }
        level.sendParticles(drops, middle.x, middle.y + high + 0.35, middle.z, 4, 0.12 + Math.abs(side.x) * wide * 0.5, 0.06, 0.12 + Math.abs(side.z) * wide * 0.5, 0.0);
    }

    static DustParticleOptions dust(int paint, float size) {
        return new DustParticleOptions(new Vector3f((paint >> 16 & 255) / 255.0F, (paint >> 8 & 255) / 255.0F, (paint & 255) / 255.0F), size);
    }

    private void finish(ServerLevel level, CarEntity car) {
        PaintFinish finish = Paint.finish(job.paint);
        boolean whole = job.scope.group() == PaintScope.Group.WHOLE;
        if (bodywork(car, job.scope)) {
            com.reiko.cars.bodyshop.BodyShop.paintedOver(car); // (dents that were being mended)
        }
        job = null;
        level.playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, car.getX(), car.getY() + car.carType().height * 0.6, car.getZ(), 14, car.carType().width * 0.6,
                car.carType().height * 0.3, car.carType().width * 0.6, 0.01);
        ServerPlayer player = startedBy == null ? null : level.getServer().getPlayerList().getPlayer(startedBy);
        if (player != null) {
            car.log().hands(player);
            sprayed(player, finish);
            if (whole && finish == PaintFinish.CHROME) {
                CarAdvancements.award(player, "all_chrome");
            }
        }
    }

    /** {@code player}'s painted something with {@code finish}. */
    public static void sprayed(ServerPlayer player, PaintFinish finish) {
        CarAdvancements.award(player, "paint");
        CarAdvancements.award(player, "paint_" + finish.id());
    }

    // ---- saving ----

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Mixed", mixed);
        if (job != null) {
            CompoundTag saved = new CompoundTag();
            saved.putUUID("Car", job.car);
            saved.putInt("Paint", job.paint);
            saved.putInt("Scope", job.scope.code());
            saved.putInt("Before", job.before);
            saved.putFloat("From", job.from);
            saved.putFloat("To", job.to);
            saved.putInt("Length", job.length);
            tag.put("Job", saved);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mixed = tag.contains("Mixed") ? Paint.tidy(tag.getInt("Mixed")) : mixed;
        job = null;
        if (tag.contains("Job")) { // from the start again: whatever has its paint on already just stays that way
            CompoundTag saved = tag.getCompound("Job");
            job = new Job(saved.getUUID("Car"), Paint.tidy(saved.getInt("Paint")), new PaintScope(saved.getInt("Scope")), Paint.tidy(saved.getInt("Before")),
                    saved.getFloat("From"), saved.getFloat("To"), Math.max(1, saved.getInt("Length")));
            ticks = 0;
        }
    }
}
