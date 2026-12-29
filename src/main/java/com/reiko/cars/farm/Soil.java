package com.reiko.cars.farm;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.construction.Earthworks;
import com.reiko.cars.farm.SwathBlock.Kind;
import com.reiko.cars.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.jetbrains.annotations.Nullable;

/**
 * What each field tool does to one block of ground, in its driver's name: spawn protection and land claims hold for a plow as they do for a
 * hoe ({@link Earthworks#allowed}). Each says whether it did anything.
 */
final class Soil {
    /** What a mower cuts, besides grass itself and crops. */
    static final TagKey<Block> MOWN = TagKey.create(Registries.BLOCK, ReikoCars.id("mown"));
    /** What a row header cuts above its bottom block. */
    static final TagKey<Block> TALL = TagKey.create(Registries.BLOCK, ReikoCars.id("tall_crops"));
    /** What a bale wagon and a loader's spears pick up. */
    static final TagKey<Block> BALES = TagKey.create(Registries.BLOCK, ReikoCars.id("bales"));
    private static final ResourceKey<LootTable> TURNED_UP = ResourceKey.create(Registries.LOOT_TABLE, ReikoCars.id("gameplay/plowed_up"));
    /** One block in this many has something in it. */
    private static final int FINDS = 110;

    private final ServerLevel level;
    private final ServerPlayer driver;
    private final RandomSource random;

    Soil(ServerLevel level, ServerPlayer driver) {
        this.level = level;
        this.driver = driver;
        this.random = level.random;
    }

    /** The top of the ground in a column, for something running along at height {@code y}: up to a block higher, or two lower. */
    @Nullable
    static BlockPos ground(Level level, int x, int z, double y) {
        int from = Mth.floor(y + 0.5);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int at = from; at >= from - 3; at--) {
            pos.set(x, at, z);
            if (!level.isLoaded(pos)) {
                return null;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty()) {
                return state.is(BlockTags.LEAVES) ? null : pos.immutable();
            }
        }
        return null;
    }

    private boolean allowed(BlockPos pos, BlockState there) {
        return Earthworks.allowed(level, driver, pos, there);
    }

    /** Ground that something can be done with: not what a building's made of. */
    static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) && !state.is(Blocks.MUDDY_MANGROVE_ROOTS) || state.is(Blocks.FARMLAND) || state.is(Blocks.DIRT_PATH);
    }

    static boolean isGrassy(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(ModBlocks.MOWN_GRASS.get()) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM);
    }

    /** Gets what's growing at {@code pos} out of the way, if it's only a plant: a crop, or a flower, leaves what it would if it were broken. */
    private boolean clears(BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        if (there.isAir()) {
            return true;
        }
        if (!there.getFluidState().isEmpty() || there.is(BlockTags.SAPLINGS) || !(there.canBeReplaced() || there.getBlock() instanceof BushBlock) || !allowed(pos, there)) {
            return false;
        }
        if (there.canBeReplaced()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); // (its other half goes by itself)
        } else {
            level.destroyBlock(pos, true, driver);
        }
        return true;
    }

    // ---- making a seedbed ----

    /** Turns the ground over. {@code grassToo}: in one go, whatever it is; if not, grass is only cut up into dirt the first time. */
    boolean till(BlockPos ground, boolean grassToo, boolean finds) {
        BlockState state = level.getBlockState(ground);
        BlockPos above = ground.above();
        boolean crop = level.getBlockState(above).getBlock() instanceof BushBlock;
        if (!isSoil(state) || state.is(Blocks.FARMLAND) && !crop || !clears(above)) {
            return false;
        }
        if (state.is(Blocks.FARMLAND)) {
            return true; // what stood there's gone under
        }
        if (!allowed(ground, state)) {
            return false;
        }
        BlockState now = !grassToo && isGrassy(state) ? Blocks.DIRT.defaultBlockState() : Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 5);
        level.setBlock(ground, now, Block.UPDATE_ALL);
        if (finds && random.nextInt(FINDS) == 0) {
            LootTable table = level.getServer().reloadableRegistries().getLootTable(TURNED_UP);
            for (ItemStack found : table.getRandomItems(new LootParams.Builder(level).create(LootContextParamSets.EMPTY))) {
                Block.popResource(level, above, found);
            }
            com.reiko.cars.advancement.CarAdvancements.award(driver, "plowed_up");
        }
        return true;
    }

    /** A roller breaks up what's left, and presses it down round the seed: what's sown there next, or was just now, is a stage ahead. */
    boolean firm(BlockPos ground) {
        if (!level.getBlockState(ground).is(Blocks.FARMLAND)) {
            return false;
        }
        BlockPos above = ground.above();
        BlockState crop = level.getBlockState(above);
        if (crop.isAir()) {
            Seedbeds.of(level).make(ground);
        } else {
            ahead(above, crop);
        }
        return true;
    }

    /** What's only just been sown at {@code pos} comes up a stage ahead. */
    private void ahead(BlockPos pos, BlockState crop) {
        BlockState older = older(crop);
        if (older != null && isSprout(crop) && older.canSurvive(level, pos)) {
            level.setBlock(pos, older, Block.UPDATE_ALL);
        }
    }

    @Nullable
    private static IntegerProperty age(BlockState crop) {
        for (Property<?> property : crop.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) {
                return age;
            }
        }
        return null;
    }

    private static boolean isSprout(BlockState crop) {
        IntegerProperty age = age(crop);
        return age != null && crop.getValue(age) == 0;
    }

    @Nullable
    private static BlockState older(BlockState crop) {
        IntegerProperty age = age(crop);
        return age == null || crop.getBlock() instanceof PitcherCropBlock || !age.getPossibleValues().contains(crop.getValue(age) + 1) ? null : crop.setValue(age, crop.getValue(age) + 1);
    }

    /** Spikes, dragged over it: tufts of grass and stones come out, and a path or rough dirt is plain dirt again. */
    boolean smooth(BlockPos ground) {
        BlockState state = level.getBlockState(ground);
        BlockPos above = ground.above();
        boolean did = false;
        if (level.getBlockState(above).is(MOWN) && clears(above)) {
            did = true;
        }
        if ((state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.DIRT_PATH)) && allowed(ground, state)) {
            level.setBlock(ground, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
            did = true;
        }
        return did;
    }

    // ---- sowing ----

    /** What comes up from {@code seed} on farmland, or null if it isn't seed. */
    @Nullable
    static BlockState crop(ItemStack seed) {
        if (!(seed.getItem() instanceof BlockItem item)) {
            return null;
        }
        Block block = item.getBlock();
        return block instanceof CropBlock || block instanceof StemBlock || block instanceof PitcherCropBlock
                || block instanceof BushBlock && seed.is(net.neoforged.neoforge.common.Tags.Items.SEEDS) ? block.defaultBlockState() : null;
    }

    /** Puts one of {@code seed} in the ground, if it's farmland with nothing on it. (The one's not taken off the stack.) */
    boolean sow(BlockPos ground, ItemStack seed) {
        BlockState crop = crop(seed);
        BlockPos above = ground.above();
        if (crop == null || !level.getBlockState(ground).is(Blocks.FARMLAND) || !level.getBlockState(above).isAir() || !crop.canSurvive(level, above)
                || !allowed(above, level.getBlockState(above))) {
            return false;
        }
        level.setBlock(above, crop, Block.UPDATE_ALL);
        if (Seedbeds.of(level).use(ground)) {
            ahead(above, crop);
        }
        return true;
    }

    // ---- cutting ----

    /** What a mower made of a block: how much of what there is to lay in a swath. */
    record Cut(Kind kind, int layers) {
        static final Cut NOTHING = new Cut(Kind.GRASS, 0);
    }

    /** Cuts what grows on {@code ground}, grass and all; {@code gently}, it leaves flowers and crops. The grass is left lying {@code stripe}'s way. */
    Cut mow(BlockPos ground, MownGrassBlock.Stripe stripe, boolean gently) {
        BlockPos above = ground.above();
        BlockState plant = level.getBlockState(above);
        BlockState soil = level.getBlockState(ground);
        int layers = 0;
        Kind kind = Kind.GRASS;
        if (plant.is(MOWN) || !gently && (plant.is(BlockTags.SMALL_FLOWERS) || plant.is(BlockTags.TALL_FLOWERS))) {
            if (!allowed(above, plant)) {
                return Cut.NOTHING;
            }
            layers += plant.getBlock() instanceof DoublePlantBlock ? 2 : 1;
            level.levelEvent(2001, above, Block.getId(plant));
            level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        } else if (!gently && plant.getBlock() instanceof CropBlock crop) {
            if (!allowed(above, plant)) {
                return Cut.NOTHING;
            }
            if (plant.is(Blocks.WHEAT)) {
                boolean ripe = crop.isMaxAge(plant);
                layers += ripe || crop.getAge(plant) >= 3 ? 1 : 0;
                kind = ripe ? Kind.WHEAT : Kind.GRASS;
                level.levelEvent(2001, above, Block.getId(plant));
                level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            } else {
                level.destroyBlock(above, true, driver);
            }
        } else if (gently && plant.is(ModBlocks.SWATH.get()) && plant.getValue(SwathBlock.KIND) == Kind.GRASS && allowed(above, plant)) {
            layers += plant.getValue(SwathBlock.LAYERS); // (what it threw out on the last pass goes through again)
            level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        boolean mown = soil.is(ModBlocks.MOWN_GRASS.get());
        BlockState now = ModBlocks.MOWN_GRASS.get().defaultBlockState().setValue(MownGrassBlock.STRIPE, stripe);
        if (level.getBlockState(above).canBeReplaced() && (soil.is(Blocks.GRASS_BLOCK) || mown && soil != now) && level.getFluidState(above).isEmpty() && allowed(ground, soil)) {
            level.setBlock(ground, now, Block.UPDATE_ALL);
            layers += mown ? 0 : 1;
        }
        return layers == 0 ? Cut.NOTHING : new Cut(kind, layers);
    }

    /** Takes up what's lying on {@code ground}. */
    Cut gather(BlockPos ground) {
        BlockPos above = ground.above();
        BlockState there = level.getBlockState(above);
        if (!there.is(ModBlocks.SWATH.get()) || !allowed(above, there)) {
            return Cut.NOTHING;
        }
        level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        return new Cut(there.getValue(SwathBlock.KIND), there.getValue(SwathBlock.LAYERS));
    }

    /** Lays {@code layers} down on {@code ground}: how many there was room for. */
    int lay(BlockPos ground, Kind kind, int layers) {
        BlockPos above = ground.above();
        return layers <= 0 || !allowed(above, level.getBlockState(above)) ? 0 : SwathBlock.lay(level, above, kind, layers);
    }

    // ---- looking after what's growing ----

    /** Throws bone meal on it: true if that did any good. */
    boolean feed(BlockPos ground) {
        BlockState soil = level.getBlockState(ground);
        BlockPos above = ground.above();
        BlockState crop = level.getBlockState(above);
        if (crop.getBlock() instanceof BonemealableBlock grows && !(crop.is(MOWN)) && grows.isValidBonemealTarget(level, above, crop)) {
            if (!allowed(above, crop)) {
                return false;
            }
            if (grows.isBonemealSuccess(level, random, above, crop)) {
                grows.performBonemeal(level, random, above, crop);
            }
            level.levelEvent(1505, above, 5);
            return true;
        }
        if (soil.is(ModBlocks.MOWN_GRASS.get()) && allowed(ground, soil)) {
            level.setBlock(ground, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            return true;
        }
        if (soil.is(Blocks.GRASS_BLOCK) && crop.isAir() && random.nextInt(3) == 0 && allowed(above, crop)) {
            level.setBlock(above, Blocks.SHORT_GRASS.defaultBlockState(), Block.UPDATE_ALL);
            return true;
        }
        return false;
    }

    /** Waters it, and puts out what's burning there. */
    boolean water(BlockPos ground) {
        BlockState soil = level.getBlockState(ground);
        BlockPos above = ground.above();
        BlockState there = level.getBlockState(above);
        boolean did = false;
        if (there.getBlock() instanceof BaseFireBlock && allowed(above, there)) {
            level.removeBlock(above, false);
            level.levelEvent(1009, above, 0);
            did = true;
        }
        if (soil.is(Blocks.FARMLAND) && soil.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE && allowed(ground, soil)) {
            level.setBlock(ground, soil.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
            did = true;
        }
        return did;
    }

    // ---- grading and fencing ----

    /**
     * Levels a column to {@code top}, the height of the ground it's to be: takes what's above that, up to a block, and fills what's below it out
     * of what's been taken. Says how much more, or less, there is to carry, or {@link Integer#MIN_VALUE} for nothing done.
     */
    int grade(int x, int z, int top, int carried) {
        BlockPos level0 = new BlockPos(x, top, z);
        BlockPos bump = level0.above();
        BlockState high = level.getBlockState(bump);
        int change = 0;
        boolean did = false;
        if (isLoose(high)) {
            if (!clears(bump.above()) || !allowed(bump, high)) {
                return Integer.MIN_VALUE;
            }
            level.setBlock(bump, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            change++;
            did = true;
        } else if (!clears(bump)) {
            return Integer.MIN_VALUE;
        }
        BlockState there = level.getBlockState(level0);
        if (there.canBeReplaced() && there.getFluidState().isEmpty() && carried + change > 0 && level.getBlockState(level0.below()).isFaceSturdy(level, level0.below(), net.minecraft.core.Direction.UP)
                && allowed(level0, there)) {
            level.setBlock(level0, Blocks.DIRT_PATH.defaultBlockState(), Block.UPDATE_ALL);
            return change - 1;
        }
        if (isSoil(there) && !there.is(Blocks.DIRT_PATH) && allowed(level0, there)) {
            level.setBlock(level0, Blocks.DIRT_PATH.defaultBlockState(), Block.UPDATE_ALL);
            did = true;
        }
        return did ? change : Integer.MIN_VALUE;
    }

    private static boolean isLoose(BlockState state) {
        return isSoil(state) || state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY);
    }

    static boolean isPost(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && (item.getBlock().defaultBlockState().is(BlockTags.FENCES) || item.getBlock().defaultBlockState().is(BlockTags.WALLS));
    }

    /** Drives a post of {@code fence} in on top of {@code ground}, joined to what's beside it. Only what's {@code driving} it isn't in its own way. */
    boolean post(BlockPos ground, ItemStack fence, java.util.function.Predicate<net.minecraft.world.entity.Entity> driving) {
        BlockPos above = ground.above();
        BlockState there = level.getBlockState(above);
        if (!(fence.getItem() instanceof BlockItem item) || !there.isAir() && !clears(above) || !level.getBlockState(above).isAir() || !allowed(above, level.getBlockState(above))) {
            return false;
        }
        BlockState post = item.getBlock().defaultBlockState();
        if (!level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(above), one -> one.isAlive() && one.blocksBuilding && !driving.test(one)).isEmpty()) {
            return false;
        }
        level.setBlock(above, Block.updateFromNeighbourShapes(post, level, above), Block.UPDATE_ALL);
        return true;
    }

    // ---- harvesting ----

    /** Whether what's at {@code pos} is ripe, for a grain header. */
    static boolean isRipe(BlockState crop) {
        if (crop.getBlock() instanceof CropBlock grows) {
            return grows.isMaxAge(crop);
        }
        if (crop.is(Blocks.TORCHFLOWER)) {
            return true;
        }
        IntegerProperty age = crop.is(Blocks.NETHER_WART) || crop.getBlock() instanceof PitcherCropBlock ? age(crop) : null;
        return age != null && crop.getValue(age).equals(java.util.Collections.max(age.getPossibleValues()));
    }

    /** Takes what's at {@code pos} away, and gives what it leaves. */
    List<ItemStack> reap(BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        if (!allowed(pos, there)) {
            return List.of();
        }
        List<ItemStack> out = Block.getDrops(there, level, pos, null, driver, ItemStack.EMPTY);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        return out;
    }

    ServerLevel level() {
        return level;
    }
}
