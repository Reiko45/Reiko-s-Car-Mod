package com.reiko.cars.lift;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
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
 * What a Storage Lift's doing. Its decks lie one on top of the other when they're down, and the top one's the first to go up, all the way
 * to the top; then the next, to below that. So whatever's parked on it is on the pile's top deck, or up. The cars on a deck that isn't down
 * are held where they stand ({@link CarEntity#storedOn}): nobody drives them, or gets in, till it's come back down.
 *
 * <p>Decks are counted from the lowest, from 0.
 */
public final class StorageLiftBlockEntity extends BlockEntity {
    /** The most decks one can have: four cars high, with the one on the floor. */
    public static final int MOST = 3;
    /** How far it is from one deck that's up to the next, and how thick one is, in blocks. */
    public static final double STOREY = StorageLiftBlock.TIERS;
    public static final double THICK = 0.1875;
    /** How fast they go, in blocks a tick. */
    public static final double PACE = 0.045;
    /** The longest and widest car that goes on one, and the tallest that goes under another, in blocks. */
    public static final float LONGEST = 6.3F;
    public static final float WIDEST = 2.6F;
    public static final double TALLEST = STOREY - THICK - 0.05;
    /** Half as long and half as wide as a deck, and how far over its edge a car can hang. */
    private static final double HALF_LONG = 3.0;
    private static final double HALF_WIDE = 1.5;
    private static final double OVER = 0.3;
    /** (A carpet, or a painted line, isn't in the way of anything.) */
    private static final double FLOOR = 0.14;
    /** How long it waits, in ticks, for a car it was holding that hasn't come back with the chunk it was in. */
    private static final int PATIENCE = 100;

    private static final String DECKS = "Decks";
    private static final String CARS = "Cars";
    private static final String MOVING = "Moving";
    private static final String GOING = "Going";
    private static final String WANTED = "Wanted";
    private static final String POWERED = "Powered";

    private static final class Deck {
        /** How far up it's gone, in blocks. */
        double travel;
        double before;
        final List<UUID> held = new ArrayList<>();
    }

    private final List<Deck> decks = new ArrayList<>(List.of(new Deck()));
    /** The deck that's moving or was the last to, and which way: 1 up, -1 down, 0 stopped. And which way it last went. */
    private int moving;
    private int going;
    private int went = -1;
    /** The deck that's to come down, once those below it have; or -1. */
    private int wanted = -1;
    private boolean powered;
    /** Who sent it on its way, to tell them if it doesn't get there. */
    @Nullable
    private UUID worker;

    /** The cars it's holding, as they're found, on both sides; and how long they haven't been. */
    private final Map<UUID, CarEntity> cars = new HashMap<>();
    private final Map<UUID, Integer> missing = new HashMap<>();
    private final StorageDeckEntity[] platforms = new StorageDeckEntity[MOST * 2];
    private int ticks;

    public StorageLiftBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORAGE_LIFT.get(), pos, state);
    }

    // ---- where everything is ----

    /** The way a car drives onto it. */
    public Direction along() {
        return getBlockState().getValue(HorizontalDirectionalBlock.FACING);
    }

    public int decks() {
        return decks.size();
    }

    /** The middle of the floor between its posts. */
    public Vec3 middle() {
        Direction along = along();
        Direction across = along.getClockWise();
        return Vec3.atBottomCenterOf(worldPosition).add(across.getStepX() * StorageLiftBlock.WIDE / 2.0 + along.getStepX() * StorageLiftBlock.LONG / 2.0, 0.0,
                across.getStepZ() * StorageLiftBlock.WIDE / 2.0 + along.getStepZ() * StorageLiftBlock.LONG / 2.0);
    }

    /** How high the top of {@code deck} is when it's down, and how far it goes up from there. */
    private static double low(int deck) {
        return (deck + 1) * THICK;
    }

    private static double reach(int deck) {
        return (deck + 1) * (STOREY - THICK);
    }

    /** How high the top of {@code deck} is above the floor. */
    public double top(int deck) {
        return low(deck) + decks.get(deck).travel;
    }

    public double top(int deck, float partialTick) {
        return low(deck) + Mth.lerp(partialTick, decks.get(deck).before, decks.get(deck).travel);
    }

    public boolean isDown(int deck) {
        return decks.get(deck).travel <= 0.0;
    }

    public boolean isUp(int deck) {
        return decks.get(deck).travel >= reach(deck);
    }

    public boolean isMoving() {
        return going != 0;
    }

    /** What's over the floor between its posts, from {@code from} blocks up to {@code to}. */
    private AABB over(double from, double to) {
        Vec3 middle = middle();
        boolean x = along().getAxis() == Direction.Axis.X;
        double dx = x ? HALF_LONG : HALF_WIDE;
        double dz = x ? HALF_WIDE : HALF_LONG;
        return new AABB(middle.x - dx, middle.y + from, middle.z - dz, middle.x + dx, middle.y + to, middle.z + dz);
    }

    /** Where half {@code spot} of the decks' halves is: see {@link StorageDeckEntity#spot}. */
    Vec3 spot(int spot) {
        int deck = Math.min(spot / 2, decks.size() - 1);
        Direction along = along();
        double off = spot % 2 == 0 ? -HALF_LONG / 2.0 : HALF_LONG / 2.0;
        return middle().add(along.getStepX() * off, top(deck) - THICK, along.getStepZ() * off);
    }

    /** Whether {@code platform} is one of its own, rather than one that's been replaced. */
    boolean claim(StorageDeckEntity platform) {
        int spot = platform.spot();
        if (spot < 0 || spot >= decks.size() * 2) {
            return false;
        }
        if (platforms[spot] == null || platforms[spot].isRemoved()) {
            platforms[spot] = platform;
        }
        return platforms[spot] == platform;
    }

    // ---- what's on it ----

    /** Whether {@code car} is held by the lift at {@code pos}: true as well while there's no telling. */
    public static boolean holds(Level level, BlockPos pos, CarEntity car) {
        return !level.isLoaded(pos) || level.getBlockEntity(pos) instanceof StorageLiftBlockEntity lift && lift.deckOf(car) >= 0;
    }

    /** The deck that's holding {@code car} up, or -1. */
    public int deckOf(CarEntity car) {
        return deckOf(car.getUUID());
    }

    public int deckOf(UUID car) {
        for (int deck = 0; deck < decks.size(); deck++) {
            if (decks.get(deck).held.contains(car)) {
                return deck;
            }
        }
        return -1;
    }

    /** The cars {@code deck}'s holding, those that are there. */
    public List<CarEntity> cars(int deck) {
        List<CarEntity> out = new ArrayList<>();
        for (UUID id : decks.get(deck).held) {
            CarEntity car = car(id);
            if (car != null) {
                out.add(car);
            }
        }
        return out;
    }

    @Nullable
    private CarEntity car(UUID id) {
        CarEntity known = cars.get(id);
        if (known != null && !known.isRemoved() && worldPosition.equals(known.storedOn())) {
            return known;
        }
        cars.remove(id);
        if (level instanceof ServerLevel server) {
            known = server.getEntity(id) instanceof CarEntity found && worldPosition.equals(found.storedOn()) ? found : null;
        } else if (level != null && (known != null || (ticks & 7) == 0)) {
            known = level.getEntitiesOfClass(CarEntity.class, over(0.0, decks.size() * STOREY + 4.0).inflate(1.0), found -> found.getUUID().equals(id) && worldPosition.equals(found.storedOn()))
                    .stream().findFirst().orElse(null);
        }
        if (known != null) {
            cars.put(id, known);
        }
        return known;
    }

    /** What's standing on {@code deck}, held or not, as far as {@code which} says. */
    private List<Entity> standing(int deck, Predicate<Entity> which) {
        double top = middle().y + top(deck);
        return level.getEntities((Entity) null, over(top(deck) - 0.1, top(deck) + 0.6),
                found -> !(found instanceof StorageDeckEntity) && !found.isPassenger() && !found.isSpectator() && Math.abs(found.getY() - top) < 0.3 && which.test(found));
    }

    private static boolean isVehicle(Entity entity) {
        return entity instanceof CarEntity || entity instanceof com.reiko.cars.trailer.TrailerEntity;
    }

    /** Why it can't take {@code found} up for {@code player} (or for whoever's on the other end of the redstone), or null if it can. */
    @Nullable
    public Component refusal(Entity found, @Nullable Player player) {
        if (!(found instanceof CarEntity car)) {
            return Component.translatable("storage.reikocars.cars_only");
        }
        CarType type = car.carType();
        if (type.isMachine() || type.isPaver() || type.isHeavyFrame() || type == CarType.FARM_TRACTOR || car.length() > LONGEST || car.across() > WIDEST) {
            return Component.translatable("lift.reikocars.too_big", car.kindName());
        }
        if (car.trailer() != null || car.towed() != null) {
            return Component.translatable("lift.reikocars.unhitch");
        }
        if (!car.getPassengers().isEmpty()) {
            return Component.translatable("lift.reikocars.get_out");
        }
        if (Math.abs(car.displaySpeed()) > 0.3) {
            return Component.translatable("lift.reikocars.rolling");
        }
        if (player == null ? car.isImpounded() : !car.canBeUsedBy(player) && !car.canManage(player)) {
            return Component.translatable("car.reikocars.locked");
        }
        // Whether it's all on there: how far its corners are from the middle, along and across.
        Vec3 off = car.position().subtract(middle());
        Direction along = along();
        double turn = Math.toRadians(car.getYRot() - along.toYRot());
        double cos = Math.abs(Math.cos(turn));
        double sin = Math.abs(Math.sin(turn));
        double ahead = Math.abs(off.x * along.getStepX() + off.z * along.getStepZ()) + (cos * car.length() + sin * car.across()) / 2.0;
        double aside = Math.abs(off.x * along.getStepZ() - off.z * along.getStepX()) + (sin * car.length() + cos * car.across()) / 2.0;
        return ahead > HALF_LONG + OVER || aside > HALF_WIDE + OVER ? Component.translatable("storage.reikocars.over_edge") : null;
    }

    // ---- working it ----

    /**
     * Somebody pressed its button. If it's going, it stops, and if it was stopped halfway it goes back. Otherwise a car that's on the deck
     * that's down goes up; if there's none, the lowest deck that's up comes down; and if that's none either, the empty one goes up.
     */
    public void press(@Nullable Player player) {
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, going != 0 ? 0.7F : 1.1F);
        wanted = -1;
        if (going != 0) {
            stop();
            return;
        }
        Component no;
        int down = lowered();
        if (!isDown(moving) && !isUp(moving)) {
            no = start(moving, went > 0 ? -1 : 1, player);
        } else if (down >= 0 && (down == decks.size() - 1 || !standing(down, StorageLiftBlockEntity::isVehicle).isEmpty())) {
            no = start(down, 1, player);
        } else {
            no = start(down + 1, -1, player);
        }
        tell(player, no);
    }

    /** The top one of the pile that's down, or -1 if they're all up. */
    private int lowered() {
        int down = -1;
        while (down + 1 < decks.size() && isDown(down + 1)) {
            down++;
        }
        return down;
    }

    private static void tell(@Nullable Player player, @Nullable Component message) {
        if (player != null && message != null) {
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
        int down = lowered();
        if (on && down >= 0) {
            start(isDown(moving) || isUp(moving) ? down : moving, 1, null);
        } else if (!on && down + 1 < decks.size()) {
            start(down + 1, -1, null);
        }
    }

    /** Sends {@code deck} off, or says why not. */
    @Nullable
    private Component start(int deck, int way, @Nullable Player player) {
        List<Entity> on = standing(deck, StorageLiftBlockEntity::isVehicle);
        List<CarEntity> taking = new ArrayList<>();
        boolean covered = deck + 1 < decks.size();
        for (Entity vehicle : on) {
            if (deckOf(vehicle.getUUID()) == deck) {
                continue;
            }
            Component no = refusal(vehicle, way < 0 ? null : player);
            if (no == null && way > 0 && covered && ((CarEntity) vehicle).standsTall() > TALLEST) {
                no = Component.translatable("storage.reikocars.too_tall", ((CarEntity) vehicle).kindName());
            }
            if (no == null) {
                taking.add((CarEntity) vehicle);
            } else if (way > 0) {
                return no;
            }
        }
        if (way < 0) {
            Component no = underneath(deck);
            if (no != null) {
                return no;
            }
        }
        taking.forEach(car -> hold(deck, car));
        if (!taking.isEmpty() && way > 0 && player instanceof ServerPlayer owner) {
            com.reiko.cars.advancement.CarAdvancements.award(owner, "storage_lift");
        }
        moving = deck;
        going = went = way;
        worker = player == null ? null : player.getUUID();
        Vec3 at = middle();
        level.playSound(null, at.x, at.y + top(deck), at.z, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8F, 0.6F);
        changed();
        return null;
    }

    private void hold(int deck, CarEntity car) {
        decks.get(deck).held.add(car.getUUID());
        cars.put(car.getUUID(), car);
        car.stopDead();
        car.setStored(worldPosition);
    }

    private void stop() {
        going = 0;
        changed();
    }

    /** Lets go of all that's on {@code deck}. */
    private void release(int deck) {
        for (CarEntity car : cars(deck)) {
            car.setStored(null);
        }
        decks.get(deck).held.forEach(id -> {
            cars.remove(id);
            missing.remove(id);
        });
        decks.get(deck).held.clear();
    }

    /** It's being taken away: whatever's on it is left to come down by itself. */
    void letGo() {
        if (level == null || level.isClientSide) {
            return;
        }
        for (int deck = 0; deck < decks.size(); deck++) {
            release(deck);
        }
        for (StorageDeckEntity platform : platforms) {
            if (platform != null) {
                platform.discard();
            }
        }
    }

    /**
     * Brings {@code car} down, if it's up on this lift, and any empty decks that are in the way before it: for a {@link
     * com.reiko.cars.keyrack.KeyRackBlockEntity key rack}. Says why not, or null if it's on its way.
     */
    @Nullable
    public Component bring(UUID car, @Nullable Player player) {
        int deck = deckOf(car);
        if (deck < 0) {
            return Component.translatable("storage.reikocars.not_up");
        }
        if (going != 0) {
            if (moving == deck && going < 0 || wanted == deck) {
                return null; // it's coming
            }
            return Component.translatable("storage.reikocars.busy");
        }
        for (int below = 0; below < deck; below++) {
            if (!decks.get(below).held.isEmpty()) {
                return Component.translatable("storage.reikocars.in_front");
            }
        }
        Component no = start(isDown(moving) || isUp(moving) ? lowered() + 1 : moving, -1, player);
        if (no == null) {
            wanted = deck;
        }
        return no;
    }

    /** {@code player}'s put another lift to it: it gets another deck. Whether it did. */
    public boolean extend(Player player) {
        Component no = null;
        if (decks.size() >= MOST) {
            no = Component.translatable("storage.reikocars.enough", MOST);
        } else if (going != 0 || lowered() < decks.size() - 1 || !standing(decks.size() - 1, found -> true).isEmpty()) {
            no = Component.translatable("storage.reikocars.empty_it");
        } else {
            for (int corner = 0; corner <= 3 && no == null; corner++) {
                BlockPos foot = StorageLiftBlock.corner(worldPosition, along(), corner);
                for (int tier = 0; tier < StorageLiftBlock.TIERS && no == null; tier++) {
                    BlockPos at = foot.above(decks.size() * StorageLiftBlock.TIERS + tier);
                    no = level.isOutsideBuildHeight(at) || !level.getBlockState(at).canBeReplaced() ? Component.translatable("storage.reikocars.no_room_above", StorageLiftBlock.TIERS) : null;
                }
            }
        }
        if (no != null) {
            tell(player, no);
            return false;
        }
        extend();
        tell(player, Component.translatable("storage.reikocars.extended", decks.size() + 1));
        return true;
    }

    /** Gives it another deck, whether or not there's room. */
    public void extend() {
        decks.add(new Deck());
        moving = decks.size() - 1;
        ((StorageLiftBlock) getBlockState().getBlock()).posts(level, worldPosition, along(), decks.size() - 1, decks.size());
        level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.5F, 0.9F);
        platforms();
        changed();
    }

    int signalStrength() {
        double up = 0.0;
        double most = 0.0;
        for (int deck = 0; deck < decks.size(); deck++) {
            up += decks.get(deck).travel;
            most += reach(deck);
        }
        return (int) Math.ceil(15.0 * up / most - 1.0E-6);
    }

    // ---- moving ----

    void serverTick() {
        ticks++;
        for (Deck deck : decks) {
            deck.before = deck.travel;
        }
        if (ticks % 20 == 1) {
            platforms();
            lookAround();
        }
        if (going != 0) {
            Component why = going > 0 ? overhead(moving) : underneath(moving);
            if (why != null) {
                if (worker != null && level.getPlayerByUUID(worker) instanceof Player player && player.distanceToSqr(middle()) < 32.0 * 32.0) {
                    tell(player, why);
                }
                wanted = -1;
                level.playSound(null, worldPosition, going > 0 ? SoundEvents.ANVIL_LAND : SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, going > 0 ? 0.2F : 1.0F, going > 0 ? 1.8F : 1.4F);
                stop();
            } else {
                move();
            }
        }
        for (int deck = 0; deck < decks.size(); deck++) {
            place(deck);
        }
    }

    /** What's shown goes on as it does on the server, which says so only when it starts and stops. */
    void clientTick() {
        ticks++;
        for (Deck deck : decks) {
            deck.before = deck.travel;
        }
        if (going != 0) {
            shift();
        }
        for (int deck = 0; deck < decks.size(); deck++) {
            if (!isDown(deck)) {
                place(deck);
            }
        }
    }

    /** Moves what's moving by a tick's worth, and whoever's standing on it. */
    private void shift() {
        Deck deck = decks.get(moving);
        double old = top(moving);
        AABB riders = over(old - 0.1, old + 0.4);
        deck.travel = Mth.clamp(deck.travel + going * PACE, 0.0, reach(moving));
        double by = top(moving) - old;
        carry(riders, middle().y + old, by);
        for (CarEntity car : cars(moving)) {
            AABB roof = car.getBoundingBox();
            carry(new AABB(roof.minX, roof.maxY - 0.1, roof.minZ, roof.maxX, roof.maxY + 0.2, roof.maxZ), roof.maxY, by);
        }
        for (int half = 0; half < 2; half++) {
            StorageDeckEntity platform = platforms[moving * 2 + half];
            if (platform != null && !platform.isRemoved()) {
                platform.setPos(spot(moving * 2 + half));
            }
        }
    }

    /** Whatever's standing at {@code floor} in {@code where} goes with it. (A player's own client does it for them.) */
    private void carry(AABB where, double floor, double by) {
        for (Entity rider : level.getEntities((Entity) null, where, found -> !(found instanceof StorageDeckEntity) && !found.isPassenger() && !found.isSpectator())) {
            boolean ours = level.isClientSide ? rider instanceof Player player && player.isLocalPlayer() : !(rider instanceof Player) && deckOf(rider.getUUID()) < 0;
            if (ours && Math.abs(rider.getY() - floor) < 0.08 && rider.getDeltaMovement().y <= 0.0) {
                rider.setPos(rider.getX(), floor + by, rider.getZ());
                rider.setOnGround(true);
                rider.fallDistance = 0.0F;
            }
        }
    }

    private void move() {
        double was = decks.get(moving).travel;
        shift();
        double now = decks.get(moving).travel;
        Vec3 at = middle().add(0.0, top(moving), 0.0);
        if ((int) (was / 1.5) != (int) (now / 1.5) || was <= 0.0 && going > 0 || was >= reach(moving) && going < 0) {
            level.playSound(null, at.x, at.y, at.z, ModSounds.HYDRAULIC.get(), SoundSource.BLOCKS, 0.7F, going > 0 ? 0.7F : 0.6F);
        }
        if (going > 0 && (int) (was * 2.0) != (int) (now * 2.0)) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.7F, 0.6F); // its locks, dropping in
        }
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (going > 0 ? now >= reach(moving) : now <= 0.0) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 0.5F);
            boolean down = going < 0;
            stop();
            if (down) {
                place(moving);
                release(moving);
                int next = wanted;
                wanted = -1;
                if (next > moving) {
                    Player player = worker == null ? null : level.getPlayerByUUID(worker);
                    Component no = start(moving + 1, -1, player);
                    tell(player, no);
                    wanted = no == null ? next : -1;
                }
            }
        }
    }

    /** Puts what {@code deck}'s holding where it has it. */
    private void place(int deck) {
        Deck on = decks.get(deck);
        if (on.held.isEmpty()) {
            return;
        }
        Vec3 middle = middle();
        double y = middle.y + top(deck);
        for (CarEntity car : cars(deck)) {
            if (level.isClientSide) {
                car.setPos(car.getX(), y, car.getZ());
                continue;
            }
            if (car.isPassenger() || car.position().subtract(middle).horizontalDistanceSqr() > 16.0) {
                on.held.remove(car.getUUID()); // somebody's had it away
                car.setStored(null);
                changed();
                continue;
            }
            car.stopDead();
            if (car.getY() != y) {
                car.setPos(car.getX(), y, car.getZ());
            }
        }
    }

    /** What stops {@code deck} going any higher, or null. */
    @Nullable
    private Component overhead(int deck) {
        Component why = Component.translatable("storage.reikocars.ceiling");
        double step = PACE + 0.01;
        double top = top(deck);
        if (!level.noBlockCollision(null, over(top, top + step).deflate(0.01, 0.0, 0.01))) {
            return why;
        }
        double roof = deck + 1 < decks.size() ? middle().y + top(deck + 1) - THICK : Double.MAX_VALUE;
        for (CarEntity car : cars(deck)) {
            if (car.getBoundingBox().maxY + step > roof || !level.noBlockCollision(car, car.getBoundingBox().deflate(0.3, 0.0, 0.3).move(0.0, step, 0.0))) {
                return why;
            }
        }
        for (LivingEntity rider : level.getEntitiesOfClass(LivingEntity.class, over(top - 0.05, top + STOREY), EntitySelector.NO_SPECTATORS)) {
            if (!rider.isPassenger() && (rider.getBoundingBox().maxY + step > roof || !level.noBlockCollision(rider, rider.getBoundingBox().deflate(0.05, 0.0, 0.05).move(0.0, step, 0.0)))) {
                return Component.translatable("storage.reikocars.heads");
            }
        }
        return null;
    }

    /** What stops {@code deck} coming down: something, or somebody, between it and what it comes down onto. Or null. */
    @Nullable
    private Component underneath(int deck) {
        double from = low(deck) - THICK;
        double to = top(deck) - THICK;
        if (to - from < 0.02) {
            return null;
        }
        AABB gap = over(from + 0.01, to - 0.01);
        boolean thing = to > from + FLOOR && !level.noBlockCollision(null, over(from + FLOOR, to).deflate(0.01, 0.0, 0.01));
        for (Entity found : level.getEntities((Entity) null, gap, found -> !(found instanceof StorageDeckEntity) && !found.isSpectator())) {
            if (found instanceof LivingEntity && !found.isPassenger()) {
                return Component.translatable("storage.reikocars.underneath");
            }
            thing |= found.canBeCollidedWith();
        }
        return thing ? Component.translatable("storage.reikocars.in_the_way") : null;
    }

    /** Sees that there's something to stand on for every half of every deck. */
    private void platforms() {
        for (int spot = 0; spot < decks.size() * 2; spot++) {
            if ((platforms[spot] == null || platforms[spot].isRemoved()) && level.isLoaded(BlockPos.containing(spot(spot)))) {
                StorageDeckEntity platform = StorageDeckEntity.of(this, spot);
                platforms[spot] = platform;
                level.addFreshEntity(platform);
            }
        }
    }

    /** Once a second: forgets the cars that aren't coming back, and sees who's about. */
    private void lookAround() {
        int stacked = 0;
        for (int i = 0; i < decks.size(); i++) {
            Deck deck = decks.get(i);
            stacked += deck.held.isEmpty() ? 0 : 1;
            for (UUID id : List.copyOf(deck.held)) {
                if (car(id) != null || !level.isLoaded(BlockPos.containing(middle()))) {
                    missing.remove(id);
                } else if (missing.merge(id, 20, Integer::sum) > PATIENCE) {
                    deck.held.remove(id);
                    missing.remove(id);
                    changed();
                }
            }
            if (!isDown(i)) {
                for (Entity up : standing(i, found -> found instanceof ServerPlayer)) {
                    ((ServerPlayer) up).connection.aboveGroundTickCount = 0; // they're not flying: there's a deck under them
                }
                for (CarEntity car : cars(i)) {
                    AABB roof = car.getBoundingBox();
                    for (ServerPlayer up : level.getEntitiesOfClass(ServerPlayer.class, new AABB(roof.minX, roof.maxY - 0.1, roof.minZ, roof.maxX, roof.maxY + 0.2, roof.maxZ))) {
                        up.connection.aboveGroundTickCount = 0;
                    }
                }
            }
        }
        if (stacked >= 2 && !level.getEntitiesOfClass(CarEntity.class, over(0.0, STOREY - THICK - 0.1), found -> found.storedOn() == null && !found.isPassenger()).isEmpty()) {
            for (ServerPlayer near : level.getEntitiesOfClass(ServerPlayer.class, over(0.0, decks.size() * STOREY + 2.0).inflate(8.0, 0.0, 8.0))) {
                com.reiko.cars.advancement.CarAdvancements.award(near, "car_stack");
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
        ListTag travel = new ListTag();
        ListTag held = new ListTag();
        for (Deck deck : decks) {
            travel.add(FloatTag.valueOf((float) deck.travel));
            ListTag on = new ListTag();
            deck.held.forEach(id -> on.add(NbtUtils.createUUID(id)));
            held.add(on);
        }
        tag.put(DECKS, travel);
        tag.put(CARS, held);
        tag.putInt(MOVING, moving);
        tag.putInt(GOING, going == 0 ? went * 2 : went);
        tag.putInt(WANTED, wanted);
        tag.putBoolean(POWERED, powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ListTag travel = tag.getList(DECKS, Tag.TAG_FLOAT);
        ListTag held = tag.getList(CARS, Tag.TAG_LIST);
        int count = Mth.clamp(travel.size(), 1, MOST);
        while (decks.size() > count) {
            decks.removeLast();
        }
        while (decks.size() < count) {
            decks.add(new Deck());
        }
        for (int i = 0; i < count; i++) {
            Deck deck = decks.get(i);
            double now = Mth.clamp(travel.getFloat(i), 0.0, reach(i));
            deck.travel = Math.abs(now - reach(i)) < 1.0E-3 ? reach(i) : now;
            if (Math.abs(deck.before - deck.travel) > 0.5) {
                deck.before = deck.travel;
            }
            deck.held.clear();
            for (Tag id : held.getList(i)) {
                deck.held.add(NbtUtils.loadUUID(id));
            }
        }
        moving = Mth.clamp(tag.getInt(MOVING), 0, count - 1);
        int saved = tag.getInt(GOING);
        went = saved > 0 ? 1 : -1;
        going = Math.abs(saved) == 1 ? saved : 0;
        wanted = tag.contains(WANTED) ? Mth.clamp(tag.getInt(WANTED), -1, count - 1) : -1;
        powered = tag.getBoolean(POWERED);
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
