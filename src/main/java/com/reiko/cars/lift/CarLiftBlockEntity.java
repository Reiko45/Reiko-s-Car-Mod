package com.reiko.cars.lift;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What a Car Lift's doing, and which car it's holding. Its arms swing in under the car first, and then it goes up. While it's held
 * the car isn't driven, pushed or got into: the lift says where it is ({@link CarEntity#liftedBy}).
 */
public final class CarLiftBlockEntity extends BlockEntity {
    /** How many ticks its arms take to swing in, and how many it takes to go all the way up from there. */
    public static final int SWING = 16;
    public static final int CLIMB = 68;
    /** How high it raises a car, in blocks: enough to walk under. */
    public static final double RISE = 2.0;
    /** The longest and widest car that goes on it, in blocks. */
    public static final float LONGEST = 5.7F;
    public static final float WIDEST = 2.6F;
    /** How long it waits, in ticks, for a car it was holding that hasn't come back with the chunk it was in. */
    private static final int PATIENCE = 100;

    private static final String CAR = "Car";
    private static final String TRAVEL = "Travel";
    private static final String GOING = "Going";
    private static final String POWERED = "Powered";

    @Nullable
    private UUID held;
    /** How far through it all it is, in ticks: arms first, then up. */
    private float travel;
    private float travelBefore;
    /** 1 on its way up, -1 on its way down, 0 stopped; and which way it last went. */
    private int going;
    private int went = -1;
    private boolean powered;
    private int missing;
    /** The car, once it's been found. On a client, too. */
    @Nullable
    private CarEntity car;

    public CarLiftBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CAR_LIFT.get(), pos, state);
    }

    /** The way from its main post to the other. */
    public Direction across() {
        return getBlockState().getValue(HorizontalDirectionalBlock.FACING);
    }

    /** The middle of the floor between its posts. */
    public Vec3 middle() {
        return Vec3.atBottomCenterOf(worldPosition.relative(across(), CarLiftBlock.SPAN / 2));
    }

    /** How high it's holding its car, in blocks. */
    public double height() {
        return height(travel);
    }

    private static double height(float travel) {
        return Math.max(0.0F, travel - SWING) / CLIMB * RISE;
    }

    /** How far in its arms are, 0 out of the way to 1 under the car. */
    public float arms(float partialTick) {
        return Math.min(1.0F, Mth.lerp(partialTick, travelBefore, travel) / SWING);
    }

    public boolean isMoving() {
        return going != 0;
    }

    /** The car it's holding, if it's there. */
    @Nullable
    public CarEntity car() {
        if (car != null && (car.isRemoved() || !worldPosition.equals(car.liftedBy()))) {
            car = null;
        }
        if (car == null && level != null) {
            if (level instanceof ServerLevel server) {
                car = held != null && server.getEntity(held) instanceof CarEntity found && worldPosition.equals(found.liftedBy()) ? found : null;
            } else {
                car = level.getEntitiesOfClass(CarEntity.class, bay().expandTowards(0.0, RISE, 0.0), found -> worldPosition.equals(found.liftedBy())).stream().findFirst().orElse(null);
            }
        }
        return car;
    }

    /** Whether {@code car} is held by the lift at {@code pos}: true as well while there's no telling. */
    public static boolean holds(Level level, BlockPos pos, CarEntity car) {
        return !level.isLoaded(pos) || level.getBlockEntity(pos) instanceof CarLiftBlockEntity lift && car.getUUID().equals(lift.held);
    }

    // ---- working it ----

    /** Somebody pressed its button: it goes up, or down if it's up; and stops, if it's going. */
    public void press(@Nullable Player player) {
        if (going != 0) {
            stop();
            level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 0.7F);
            return;
        }
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 1.1F);
        if (held != null) {
            boolean up = travel >= SWING + CLIMB ? false : travel <= 0.0F || went < 0;
            Component no = up ? null : blocked();
            if (no != null) {
                tell(player, no);
                return;
            }
            go(up ? 1 : -1);
            return;
        }
        CarEntity found = parked();
        Component no = found == null ? Component.translatable(anyCar() == null ? "lift.reikocars.empty" : "lift.reikocars.crooked") : refusal(found, player);
        if (no != null) {
            tell(player, no);
            return;
        }
        take(found);
        if (player instanceof ServerPlayer mechanic) {
            com.reiko.cars.advancement.CarAdvancements.award(mechanic, "car_lift");
        }
    }

    private static void tell(@Nullable Player player, Component message) {
        if (player != null) {
            player.displayClientMessage(message, true);
        }
    }

    /** A signal came on, or went off. */
    void signal(boolean on) {
        if (on == powered) {
            return;
        }
        powered = on;
        setChanged();
        if (on && held == null) {
            CarEntity found = parked();
            if (found != null && refusal(found, null) == null) {
                take(found);
            }
        } else if (held != null && (on ? travel < SWING + CLIMB : travel > 0.0F)) {
            go(on ? 1 : -1);
        }
    }

    private void go(int way) {
        going = went = way;
        changed();
    }

    private void stop() {
        going = 0;
        changed();
    }

    /** Takes hold of {@code found}, and starts it on its way up. */
    public void take(CarEntity found) {
        held = found.getUUID();
        car = found;
        missing = 0;
        travel = travelBefore = 0.0F;
        found.setLift(worldPosition);
        go(1);
    }

    /** Lets go of the car, wherever it is. */
    public void letGo() {
        CarEntity was = car();
        if (was != null && !level.isClientSide) {
            was.setLift(null);
        }
        held = null;
        car = null;
        travel = 0.0F;
        going = 0;
        went = -1;
        if (!isRemoved()) {
            changed();
        }
    }

    /** Where it can pick a car up. */
    private AABB bay() {
        Vec3 middle = middle();
        return new AABB(middle.x - 2.0, middle.y - 0.5, middle.z - 2.0, middle.x + 2.0, middle.y + 1.0, middle.z + 2.0);
    }

    @Nullable
    private CarEntity anyCar() {
        return level.getEntitiesOfClass(CarEntity.class, bay(), found -> found.liftedBy() == null && !found.isPassenger()).stream().findFirst().orElse(null);
    }

    /** The car that's parked between its posts, near enough square and in the middle; or null. */
    @Nullable
    public CarEntity parked() {
        Vec3 middle = middle();
        Direction across = across();
        CarEntity best = null;
        double nearest = Double.MAX_VALUE;
        for (CarEntity found : level.getEntitiesOfClass(CarEntity.class, bay(), found -> found.liftedBy() == null && !found.isPassenger())) {
            Vec3 off = found.position().subtract(middle);
            double over = Math.abs(off.x * across.getStepX() + off.z * across.getStepZ());
            double along = Math.abs(off.x * across.getStepZ() + off.z * across.getStepX());
            if (over < 1.0 && along < 1.6 && Math.abs(off.y) < 0.6 && Math.abs(Mth.wrapDegrees(found.getYRot() - square(found.getYRot()))) < 30.0F && along + over < nearest) {
                nearest = along + over;
                best = found;
            }
        }
        return best;
    }

    /** The way a car heading {@code yaw} ends up on it: straight between the posts, whichever end it came in. */
    private float square(float yaw) {
        float way = across().getClockWise().toYRot();
        return Math.abs(Mth.wrapDegrees(yaw - way)) <= 90.0F ? way : way + 180.0F;
    }

    /** Why it can't lift {@code found} for {@code player} (or for whoever's on the other end of the redstone), or null if it can. */
    @Nullable
    public Component refusal(CarEntity found, @Nullable Player player) {
        CarType type = found.carType();
        if (type.isLittle()) {
            return Component.translatable(type.isBike() ? "lift.reikocars.bike" : "lift.reikocars.toy");
        }
        if (type.isMachine() || type.isPaver() || type.isFarmFrame() || type == CarType.FARM_TRACTOR || type.length > LONGEST || found.across() > WIDEST) {
            return Component.translatable("lift.reikocars.too_big", found.kindName());
        }
        if (found.trailer() != null || found.towed() != null) {
            return Component.translatable("lift.reikocars.unhitch");
        }
        if (!found.getPassengers().isEmpty()) {
            return Component.translatable("lift.reikocars.get_out");
        }
        if (Math.abs(found.displaySpeed()) > 0.3) {
            return Component.translatable("lift.reikocars.rolling");
        }
        if (player == null ? found.isImpounded() : !found.canBeUsedBy(player) && !found.canManage(player)) {
            return Component.translatable("car.reikocars.locked");
        }
        return null;
    }

    // ---- moving ----

    void serverTick() {
        travelBefore = travel;
        if (held == null) {
            return;
        }
        CarEntity on = car();
        if (on == null) {
            // Towed off, picked up, or still to be loaded.
            if (level.isLoaded(BlockPos.containing(middle())) && ++missing > PATIENCE) {
                letGo();
            }
            return;
        }
        missing = 0;
        if (going != 0) {
            if (going > 0 && travel >= SWING && !roomAbove(on)) {
                stop();
                level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.2F, 1.8F);
            } else if (going < 0 && blocked() != null) {
                Component why = blocked();
                under(on).forEach(who -> tell(who instanceof Player player ? player : null, why));
                stop();
                level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 1.0F, 1.4F);
            } else {
                move();
            }
        }
        if (held != null) {
            place(on);
            carry(on);
        }
    }

    /** Anyone standing on the car goes up with it. (A player's own client does it for them.) */
    private void carry(CarEntity on) {
        if (going <= 0) {
            return;
        }
        AABB box = on.getBoundingBox();
        for (LivingEntity rider : level.getEntitiesOfClass(LivingEntity.class, new AABB(box.minX, box.maxY - 0.3, box.minZ, box.maxX, box.maxY + 0.1, box.maxZ), EntitySelector.NO_SPECTATORS)) {
            if (level.isClientSide ? rider instanceof Player player && player.isLocalPlayer() : !(rider instanceof Player)) {
                if (rider.getY() > box.maxY - 0.3 && rider.getY() < box.maxY + 0.05) {
                    rider.setPos(rider.getX(), box.maxY, rider.getZ());
                    rider.setOnGround(true);
                    rider.fallDistance = 0.0F;
                }
            }
        }
    }

    private void move() {
        travel = Mth.clamp(travel + going, 0.0F, SWING + CLIMB);
        Vec3 at = middle();
        if (going > 0 && travel == 1.0F || going < 0 && travel == SWING - 1.0F) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.7F, 0.7F);
        } else if (travel >= SWING && ((int) travel - SWING) % 34 == (going > 0 ? 0 : 33) && travel < SWING + CLIMB) {
            level.playSound(null, at.x, at.y + height(), at.z, ModSounds.HYDRAULIC.get(), SoundSource.BLOCKS, 0.7F, going > 0 ? 0.8F : 0.65F);
        } else if (going > 0 && travel > SWING && ((int) travel - SWING) % 11 == 10) {
            level.playSound(null, at.x, at.y + height(), at.z, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.7F, 0.6F); // its lock, dropping in
        }
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (travel >= SWING + CLIMB) {
            level.playSound(null, at.x, at.y + height(), at.z, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 0.5F);
            stop();
        } else if (travel <= 0.0F) {
            letGo();
        }
    }

    /** Puts {@code on} where its arms have it: eased straight and into the middle, and up. */
    private void place(CarEntity on) {
        Vec3 middle = middle();
        float yaw = on.getYRot();
        on.stopDead();
        on.setYRot(yaw + Mth.wrapDegrees(square(yaw) - yaw) * 0.25F);
        on.setPos(Mth.lerp(0.25, on.getX(), middle.x), middle.y + height(), Mth.lerp(0.25, on.getZ(), middle.z));
    }

    /** Whether there's nothing over the car for it to be pushed into. */
    private boolean roomAbove(CarEntity on) {
        return level.noBlockCollision(on, on.getBoundingBox().deflate(0.3, 0.0, 0.3).move(0.0, RISE / CLIMB + 0.02, 0.0));
    }

    /** Whoever'd be squashed if it came down. */
    private List<LivingEntity> under(CarEntity on) {
        AABB box = on.getBoundingBox();
        double floor = worldPosition.getY();
        return box.minY - floor < 0.05 ? List.of()
                : level.getEntitiesOfClass(LivingEntity.class, new AABB(box.minX, floor, box.minZ, box.maxX, box.minY - 0.01, box.maxZ), EntitySelector.NO_SPECTATORS);
    }

    @Nullable
    private Component blocked() {
        CarEntity on = car();
        return on == null || under(on).isEmpty() ? null : Component.translatable("lift.reikocars.underneath");
    }

    /** What's shown goes on as it does on the server, which says so only when it starts and stops. */
    void clientTick() {
        travelBefore = travel;
        if (going != 0) {
            travel = Mth.clamp(travel + going, 0.0F, SWING + CLIMB);
            CarEntity on = car();
            if (on != null) {
                carry(on);
            }
        }
    }

    // ---- saving, and telling clients ----

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (held != null) {
            tag.putUUID(CAR, held);
        }
        tag.putFloat(TRAVEL, travel);
        tag.putInt(GOING, going == 0 ? went * 2 : went);
        tag.putBoolean(POWERED, powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        held = tag.hasUUID(CAR) ? tag.getUUID(CAR) : null;
        travel = Mth.clamp(tag.getFloat(TRAVEL), 0.0F, SWING + CLIMB);
        int saved = tag.getInt(GOING);
        went = saved > 0 ? 1 : -1;
        going = Math.abs(saved) == 1 && held != null ? saved : 0;
        powered = tag.getBoolean(POWERED);
        car = null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
