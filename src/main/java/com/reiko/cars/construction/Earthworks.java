package com.reiko.cars.construction;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.road.Asphalt;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Moving earth: what a machine may dig, what it gets for it, and tipping a load out in a heap. Every block is dug and
 * placed in the driver's name, so spawn protection and land claims hold for the machines as they do by hand.
 */
public final class Earthworks {
    /** Blocks no machine digs, whatever they're made of. */
    public static final TagKey<Block> KEPT = BlockTags.create(ReikoCars.id("machines_leave"));

    private Earthworks() {
    }

    // ---- digging ----

    /** Whether a machine leaves the block alone: something with things inside it, the unbreakable, the very hard, the mod's own. */
    public static boolean leaves(Level level, BlockPos pos, BlockState state) {
        float hardness = state.getDestroySpeed(level, pos);
        return state.hasBlockEntity() || hardness < 0.0F || hardness > CarsConfig.get(CarsConfig.MACHINE_MAX_HARDNESS) || state.is(KEPT)
                || BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(ReikoCars.MODID) && !state.is(Asphalt.ROAD)
                && !state.is(com.reiko.cars.registry.ModBlocks.MOWN_GRASS.get()) && !state.is(com.reiko.cars.registry.ModBlocks.SWATH.get());
    }

    /** Whether there's something here to dig: not air, and not water (nor a plant standing in it). */
    public static boolean solid(BlockState state) {
        return !state.isAir() && !(state.canBeReplaced() && !state.getFluidState().isEmpty());
    }

    /** Whether a vehicle can stand on it. */
    public static boolean ground(Level level, BlockPos pos, BlockState state) {
        return !state.isAir() && !state.canBeReplaced() && !state.getCollisionShape(level, pos).isEmpty();
    }

    /** Whether {@code driver} may change the block at {@code pos}: not spawn protection, nor a claim (any mod that cancels it). */
    public static boolean allowed(ServerLevel level, ServerPlayer driver, BlockPos pos, BlockState there) {
        if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos) || !level.mayInteract(driver, pos) || !driver.mayBuild()) {
            return false;
        }
        if (there.isAir() || there.canBeReplaced()) {
            return !NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(BlockSnapshot.create(level.dimension(), level, pos),
                    level.getBlockState(pos.below()), driver)).isCanceled();
        }
        return !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, there, driver)).isCanceled();
    }

    /** How much work a block is: dirt's a half, stone one and a half; anything takes a little. */
    public static float work(Level level, BlockPos pos, BlockState state) {
        return Math.max(0.1F, state.getDestroySpeed(level, pos));
    }

    /**
     * Digs the block out, if {@code driver} may: what it leaves goes in the machine's load, or on the ground if that's
     * full. Returns whether it's gone.
     */
    public static boolean dig(ServerLevel level, ServerPlayer driver, CarEntity machine, BlockPos pos, BlockState state, boolean effects) {
        if (!allowed(level, driver, pos, state)) {
            return false;
        }
        List<ItemStack> drops = drops(level, driver, pos, state);
        if (effects) {
            level.levelEvent(2001, pos, Block.getId(state)); // the block breaking: its sound and its dust
        }
        level.setBlock(pos, state.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(driver, state));
        for (ItemStack drop : drops) {
            ItemStack left = load(machine, drop);
            if (!left.isEmpty()) {
                Block.popResource(level, pos, left);
            }
        }
        machine.setFuel(machine.fuel() - CarsConfig.get(CarsConfig.MACHINE_DIG_FUEL));
        return true;
    }

    /**
     * What a machine gets for a block. Earth comes up as it lies (gravel's gravel, not the odd flint; grass is dirt),
     * and everything else as a pickaxe would leave it. Weeds and leaves are cleared away.
     */
    static List<ItemStack> drops(ServerLevel level, @Nullable LivingEntity driver, BlockPos pos, BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.canBeReplaced() && !state.is(Blocks.SNOW)) {
            return List.of();
        }
        if (state.is(BlockTags.DIRT) || state.is(Blocks.FARMLAND) || state.is(Blocks.DIRT_PATH)) {
            boolean itself = state.is(Blocks.MUD) || state.is(Blocks.MUDDY_MANGROVE_ROOTS) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT)
                    || state.is(Blocks.MOSS_BLOCK);
            return List.of(new ItemStack(itself ? state.getBlock() : Items.DIRT));
        }
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL) && !state.is(Blocks.SNOW) && state.getBlock().asItem() != Items.AIR) {
            return List.of(new ItemStack(state.getBlock()));
        }
        return Block.getDrops(state, level, pos, null, driver, new ItemStack(Items.DIAMOND_PICKAXE));
    }

    // ---- the load ----

    /** How many blocks a machine's bucket or blade holds. */
    public static int capacity(CarType type) {
        return switch (type) {
            case EXCAVATOR -> CarsConfig.get(CarsConfig.EXCAVATOR_BUCKET);
            case BULLDOZER -> CarsConfig.get(CarsConfig.BULLDOZER_BLADE);
            case WHEEL_LOADER -> CarsConfig.get(CarsConfig.LOADER_BUCKET);
            default -> 0;
        };
    }

    public static int count(SimpleContainer load) {
        int count = 0;
        for (int slot = 0; slot < load.getContainerSize(); slot++) {
            count += load.getItem(slot).getCount();
        }
        return count;
    }

    public static boolean full(CarEntity machine) {
        return count(machine.bed()) >= capacity(machine.carType());
    }

    /** Puts {@code stack} in the machine's load; returns what there was no room for. */
    public static ItemStack load(CarEntity machine, ItemStack stack) {
        int room = capacity(machine.carType()) - count(machine.bed());
        if (room <= 0 || stack.isEmpty()) {
            return stack;
        }
        ItemStack some = stack.copyWithCount(Math.min(room, stack.getCount()));
        int taken = some.getCount() - machine.bed().addItem(some).getCount();
        return taken == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - taken);
    }

    /** Takes one item out of the load that {@code wanted} likes, or nothing. The last in is the first out. */
    public static ItemStack unload(CarEntity machine, Predicate<ItemStack> wanted) {
        SimpleContainer load = machine.bed();
        for (int slot = load.getContainerSize() - 1; slot >= 0; slot--) {
            ItemStack stack = load.getItem(slot);
            if (!stack.isEmpty() && wanted.test(stack)) {
                return load.removeItem(slot, 1);
            }
        }
        return ItemStack.EMPTY;
    }

    /** The block to draw heaped in the bucket: what there's most of. Air for an empty one. */
    public static BlockState look(SimpleContainer load) {
        BlockState look = Blocks.AIR.defaultBlockState();
        int most = 0;
        for (int slot = 0; slot < load.getContainerSize(); slot++) {
            ItemStack stack = load.getItem(slot);
            if (stack.getItem() instanceof BlockItem block && stack.getCount() > most) {
                most = stack.getCount();
                look = block.getBlock().defaultBlockState();
            }
        }
        return look.isAir() && !load.isEmpty() ? Blocks.COBBLESTONE.defaultBlockState() : look;
    }

    /** Tells everyone how much earth and stone is heaped in a dump truck's bed. Whatever else it carries doesn't show. */
    public static void showHeap(CarEntity truck) {
        SimpleContainer earth = new SimpleContainer(truck.bed().getContainerSize());
        for (int slot = 0; slot < earth.getContainerSize(); slot++) {
            if (fill(truck.bed().getItem(slot))) {
                earth.setItem(slot, truck.bed().getItem(slot));
            }
        }
        truck.setMachineLoad(count(earth), look(earth));
    }

    /** Whether it's earth or stone: something to fill a hole or make a heap with, rather than a lamp or a sapling. */
    public static boolean fill(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) {
            return false;
        }
        BlockState state = item.getBlock().defaultBlockState();
        return !state.hasBlockEntity() && state.isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    // ---- tipping it out ----

    /** Places one block of {@code stack} at {@code pos} in the driver's name, if it can go there. */
    public static boolean place(ServerLevel level, ServerPlayer driver, BlockPos pos, ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) {
            return false;
        }
        BlockState there = level.getBlockState(pos);
        BlockState state = item.getBlock().defaultBlockState();
        if (!there.canBeReplaced() || !state.canSurvive(level, pos) || !level.isUnobstructed(state, pos, CollisionContext.empty())
                || !allowed(level, driver, pos, there)) {
            return false;
        }
        level.setBlock(pos, state, Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(driver, state));
        return true;
    }

    /**
     * Where the next block of a heap goes: the lowest place near {@code middle}, the nearer the better, so blocks pile up
     * in a cone. Null if there's nowhere within {@code radius}.
     */
    @Nullable
    public static BlockPos heapSpot(Level level, BlockPos middle, int radius, Predicate<BlockPos> room) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > radius + 0.3) {
                    continue;
                }
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(middle.getX() + dx, middle.getY() + 3, middle.getZ() + dz);
                if (!level.isLoaded(pos) || ground(level, pos, level.getBlockState(pos))) {
                    continue; // a wall, or a heap that's already too high
                }
                int depth = 0;
                while (depth < 12 && !ground(level, pos, level.getBlockState(pos))) {
                    pos.move(0, -1, 0);
                    depth++;
                }
                if (depth >= 12) {
                    continue; // over a drop: it would only fall out of sight
                }
                pos.move(0, 1, 0);
                double score = pos.getY() + distance * 0.9;
                if (score < bestScore && level.getBlockState(pos).canBeReplaced() && room.test(pos.immutable())) {
                    bestScore = score;
                    best = pos.immutable();
                }
            }
        }
        return best;
    }

    // ---- the trucks they fill ----

    /** Whether a machine can tip its load in: an open bed. */
    public static boolean openBed(CarType type) {
        return switch (type) {
            case DUMP_TRUCK, PICKUP_TRUCK, HEAVY_PICKUP, ELECTRIC_PICKUP, ROAD_PAVER -> true;
            default -> false;
        };
    }

    /** A vehicle's outline, long and narrow, seen from the vehicle: x to its left, z forward. */
    private static AABB outline(CarType type, double grow) {
        double half = type.width / 2.0 + grow;
        double end = type.length / 2.0 + grow;
        return new AABB(-half, -grow, -end, half, type.height + grow, end);
    }

    private static Vec3 seenFrom(CarEntity car, Vec3 point) {
        Vec3 away = point.subtract(car.position());
        return new Vec3(away.dot(car.left()), away.y, away.dot(car.forward()));
    }

    /** Whether {@code point} is over (or in) {@code car}. */
    public static boolean over(CarEntity car, Vec3 point, double grow) {
        Vec3 local = seenFrom(car, point);
        return Math.abs(local.x) <= car.carType().width / 2.0 + grow && Math.abs(local.z) <= car.carType().length / 2.0 + grow
                && local.y > -1.0 && local.y < car.carType().height + 5.0;
    }

    /** The vehicle a line of sight meets first, and where, if there's one but {@code machine} (and what it carries). */
    @Nullable
    public static Sighting sight(CarEntity machine, Vec3 from, Vec3 to) {
        Sighting nearest = null;
        for (CarEntity car : machine.level().getEntitiesOfClass(CarEntity.class, new AABB(from, to).inflate(5.0),
                car -> car != machine && car.isAlive() && car.getVehicle() != machine)) {
            Vec3 a = seenFrom(car, from);
            Vec3 b = seenFrom(car, to);
            Optional<Vec3> hit = outline(car.carType(), 0.0).clip(a, b);
            if (hit.isPresent()) {
                double along = hit.get().distanceTo(a) / Math.max(1.0E-6, b.distanceTo(a));
                Vec3 at = from.add(to.subtract(from).scale(along));
                if (nearest == null || at.distanceToSqr(from) < nearest.at.distanceToSqr(from)) {
                    nearest = new Sighting(car, at);
                }
            }
        }
        return nearest;
    }

    /** A vehicle in the line of sight, and where on it. */
    public record Sighting(CarEntity car, Vec3 at) {
    }

    /** The truck under {@code point} that {@code driver} may load, if there's one. */
    @Nullable
    public static CarEntity truckUnder(CarEntity machine, Player driver, Vec3 point) {
        for (CarEntity car : machine.level().getEntitiesOfClass(CarEntity.class, new AABB(point, point).inflate(6.0),
                car -> car != machine && car.isAlive() && openBed(car.carType()) && car.canBeUsedBy(driver))) {
            if (over(car, point, 0.35)) {
                return car;
            }
        }
        return null;
    }

    /** How high the ground is under {@code point}, looking no further than {@code depth} down; or NaN. */
    public static double groundUnder(Level level, Vec3 point, int depth) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(point).mutable();
        for (int i = 0; i <= depth; i++) {
            BlockState state = level.getBlockState(pos);
            if (ground(level, pos, state)) {
                return pos.getY() + Mth.clamp(state.getCollisionShape(level, pos).max(net.minecraft.core.Direction.Axis.Y), 0.0, 1.0);
            }
            pos.move(0, -1, 0);
        }
        return Double.NaN;
    }
}
