package com.reiko.cars.addon;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.construction.Earthworks;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.weather.RoadWeather;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The plow on a truck's nose, on the server: while it's down and the truck's going forward, it clears the snow ahead of it, as wide
 * and as deep as the blade's good for, and throws it aside, onto the bank it's building there. A box plow keeps it instead, as
 * snowballs in the back of the truck.
 */
public final class Plow {
    /** How fast a truck goes with its plow down, as a share of its top speed. */
    public static final double PACE = 0.65;
    /** How far it goes up when it isn't at work, in the model's pixels. */
    public static final float UP = 6.0F;
    /** A bank gets this high in one place, in layers: any more spills over. */
    private static final int BANK = 7;
    /** How much of what it throws is still there once it's landed and packed down. */
    private static final double PACKED = 0.6;
    /** How many layers count as a job done. */
    private static final int A_LOT = 400;

    private final CustomCar truck;
    private Vec3 last = Vec3.ZERO;
    private int cleared;
    private double toThrow;
    private boolean leftNext;
    private int quiet;

    public Plow(CustomCar truck) {
        this.truck = truck;
    }

    /** Once a tick, when the truck's moved, with {@code driver} at the wheel. */
    public void tick(ServerPlayer driver) {
        Vec3 here = truck.position();
        Vec3 went = here.subtract(last);
        last = here;
        CustomPart part = truck.build().part(PartSlot.PLOW);
        double pace = went.dot(truck.forward());
        if (quiet > 0) {
            quiet--;
        }
        if (part == null || !truck.isPlowDown() || pace < 0.02 || pace > 3.0 || !CarsConfig.get(CarsConfig.PLOWS)
                || !(truck.level() instanceof ServerLevel level)) {
            return;
        }
        double wide = part.stat("clear");
        Vec3 forward = truck.forward();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        double nose = -truck.frame().nose / 16.0;
        int foot = Mth.floor(truck.getY() + 0.05);
        Set<BlockPos> columns = new LinkedHashSet<>();
        for (double ahead = nose + 0.2; ahead < nose + 1.6; ahead += 0.6) {
            for (double across = 0.25 - wide / 2.0; across < wide / 2.0; across += 0.5) {
                Vec3 at = here.add(forward.scale(ahead)).add(right.scale(across));
                columns.add(new BlockPos(Mth.floor(at.x), foot, Mth.floor(at.z)));
            }
        }
        int layers = 0;
        for (BlockPos column : columns) {
            layers += clear(level, driver, column, part.stat("deep"));
        }
        if (layers == 0) {
            if (truck.tickCount % 12 == 0) {
                Vec3 at = here.add(forward.scale(nose + 0.8));
                level.playSound(null, at.x, at.y, at.z, SoundEvents.GRINDSTONE_USE, SoundSource.NEUTRAL, 0.12F, 0.6F);
            }
            return;
        }
        cleared += layers;
        if (cleared >= A_LOT && cleared - layers < A_LOT) {
            CarAdvancements.award(driver, "plowed");
        }
        Vec3 blade = here.add(forward.scale(nose + 0.9));
        level.playSound(null, blade.x, blade.y, blade.z, SoundEvents.SNOW_BREAK, SoundSource.NEUTRAL, 0.9F, 0.7F);
        if (part.stat("keep") > 0.0F) {
            keep(driver, layers);
            spray(level, blade, forward, 0.15);
            return;
        }
        toThrow += layers * PACKED;
        boolean both = part.stat("both") > 0.0F;
        double off = part.stat("throw");
        for (int side = 0; side < 2; side++) {
            if (!both && side == 1) {
                continue;
            }
            double way = both && side == 1 ? -1.0 : 1.0;
            spray(level, blade.add(right.scale(way * wide / 2.0)), right.scale(way), 0.12 + 0.07 * off);
        }
        // It lands in a strip along the side, a bit more in one place than in another.
        for (int tries = 0; tries < 8 && toThrow >= 1.0; tries++) {
            double way = both && leftNext ? -1.0 : 1.0;
            leftNext = !leftNext;
            Vec3 at = blade.add(right.scale(way * (wide / 2.0 + off + truck.getRandom().nextDouble() - 0.4)));
            toThrow -= pile(level, driver, BlockPos.containing(at.x, foot, at.z), (int) Math.min(3, toThrow));
        }
        toThrow = Math.min(toThrow, 12.0);
    }

    /** Clears one column of snow, if it's no deeper than {@code deep} blocks: how many layers there were. */
    private int clear(ServerLevel level, ServerPlayer driver, BlockPos column, float deep) {
        int layers = 0;
        for (int y = -1; y <= 2; y++) {
            layers += layers(level.getBlockState(column.above(y)), y < 0);
        }
        if (layers == 0) {
            return 0;
        }
        if (layers > deep * 8.0F + 0.5F) {
            if (quiet == 0) {
                quiet = 60;
                driver.displayClientMessage(Component.translatable("plow.reikocars.too_deep"), true);
            }
            return 0;
        }
        int gone = 0;
        for (int y = 2; y >= -1; y--) {
            BlockPos pos = column.above(y);
            BlockState state = level.getBlockState(pos);
            int there = layers(state, y < 0);
            if (there > 0 && Earthworks.allowed(level, driver, pos, state)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                gone += there;
            }
        }
        return gone;
    }

    /** How many layers of snow {@code state} is: 8 for a whole block of it, unless that's what the truck's standing on. (Slush and the like count, and a skin of ice.) */
    private static int layers(BlockState state, boolean underfoot) {
        return state.is(RoadWeather.THIN_ICE) ? 1 : state.getBlock() instanceof SnowLayerBlock ? state.getValue(SnowLayerBlock.LAYERS) : !underfoot && (state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW)) ? 8 : 0;
    }

    /** Puts up to {@code layers} of snow on the ground around {@code near}: how many went there. */
    private static int pile(ServerLevel level, ServerPlayer driver, BlockPos near, int layers) {
        for (int y = 2; y >= -4; y--) {
            BlockPos pos = near.above(y);
            BlockState there = level.getBlockState(pos);
            boolean snow = there.getBlock() instanceof SnowLayerBlock;
            if (!snow && !(there.canBeReplaced() && there.getFluidState().isEmpty() && Blocks.SNOW.defaultBlockState().canSurvive(level, pos))) {
                if (!there.canBeReplaced()) {
                    return 0;
                }
                continue;
            }
            int had = snow ? there.getValue(SnowLayerBlock.LAYERS) : 0;
            int now = Math.min(BANK, had + layers);
            if (now <= had || !Earthworks.allowed(level, driver, pos, there)) {
                return 0;
            }
            level.setBlock(pos, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, now), Block.UPDATE_ALL);
            return now - had;
        }
        return 0;
    }

    /** Puts {@code layers} of snow in the back of the truck, as snowballs. */
    private void keep(ServerPlayer driver, int layers) {
        int left = layers;
        for (int slot = 0; slot < truck.storageRows() * 9 && left > 0; slot++) {
            ItemStack there = truck.bed().getItem(slot);
            if (there.isEmpty()) {
                int put = Math.min(left, Items.SNOWBALL.getDefaultMaxStackSize());
                truck.bed().setItem(slot, new ItemStack(Items.SNOWBALL, put));
                left -= put;
            } else if (there.is(Items.SNOWBALL) && there.getCount() < there.getMaxStackSize()) {
                int put = Math.min(left, there.getMaxStackSize() - there.getCount());
                there.grow(put);
                truck.bed().setChanged();
                left -= put;
            }
        }
        if (left > 0 && quiet == 0) {
            quiet = 100;
            driver.displayClientMessage(Component.translatable("plow.reikocars.full"), true);
        }
    }

    /** Snow flying off the blade. */
    private void spray(ServerLevel level, Vec3 from, Vec3 way, double speed) {
        BlockParticleOption snow = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState());
        for (int i = 0; i < 4; i++) {
            double much = speed * (0.7 + 0.6 * truck.getRandom().nextDouble());
            level.sendParticles(ParticleTypes.SNOWFLAKE, from.x, from.y + 0.4, from.z, 0, way.x * much, 0.10 + much * 0.6, way.z * much, 1.0);
        }
        level.sendParticles(snow, from.x, from.y + 0.3, from.z, 5, 0.3, 0.2, 0.3, 0.05);
    }
}
