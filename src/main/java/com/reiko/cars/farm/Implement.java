package com.reiko.cars.farm;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.farm.SwathBlock.Kind;
import com.reiko.cars.farm.Sweep.Column;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.trailer.TrailerType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * What a field tool does behind a tractor: down, it works the ground it's pulled over, a block at a time; up, it's only carried. The server
 * works; every client moves its parts to match.
 */
public final class Implement {
    // What it does: the stat `tool` of the part on it.
    public static final int PLOW = 1;
    public static final int DISC = 2;
    public static final int TILL = 3;
    public static final int DRILL = 4;
    public static final int PLANT = 5;
    public static final int MOW = 6;
    public static final int RAKE = 7;
    public static final int GRADE = 8;
    public static final int POSTS = 9;
    public static final int SQUARE_BALES = 10;
    public static final int ROUND_BALES = 11;
    public static final int SPREAD = 12;
    public static final int SPRAY = 13;
    public static final int WAGON = 14;

    // What it's doing, as everyone's told.
    private static final int DOWN = 1;
    private static final int BUSY = 2;
    private static final int OPEN = 4;
    /** How full its chamber is, out of 255, is above these. */
    private static final int FILL = 8;
    /** On a wagon that's how many bales can be seen on it, up to this many, and above these's what they are. */
    private static final int STACK = 18;
    private static final int SORTS = 13;

    /** How many layers of a swath go into a bale, square or round. */
    public static final int SQUARE = 9;
    public static final int ROUND = 36;
    /** How much earth a box blade carries along in front of it, in blocks. */
    private static final int BOXFUL = 24;
    /** What a sprayer puts on a block, in thousandths of a bucket; and one lot of bone meal does this many. */
    private static final int SPRAYS = 15;
    private static final int SPREADS = 3;
    /** How long it goes on turning after it last did something, and a baler stands open, in ticks. */
    private static final int LINGERS = 12;
    private static final int GAPES = 24;
    /** One turn of a wheel of a rake, or a roller, for this many blocks; and a turn of what's driven by a shaft in this many ticks. */
    private static final float ROLLS = 2.2F;
    private static final float SHAFT = 9.0F;

    private final CustomTrailer trailer;

    // On the server.
    private final Sweep sweep = new Sweep();
    private final Sweep behind = new Sweep();
    /** What's in a baler, by its kind, in layers; and what a rake's pushing along. */
    private final int[] chamber = new int[Kind.ALL.length];
    private final int[] raking = new int[Kind.ALL.length];
    private int earth;
    private int thrown;
    private int busyTill;
    private int openTill;
    private int told;
    @Nullable
    private BlockPos lastPost;
    /** Blocks it's done since it was last let down. */
    private int done;

    // On a client.
    private float up = -1.0F;
    private float upO;
    private float folded;
    private float foldedO;
    private float turned;
    private float turnedO;
    /** How far round its wheels were, a tick ago. */
    private float rolled;
    private float gape;
    private float gapeO;

    public Implement(CustomTrailer trailer) {
        this.trailer = trailer;
    }

    // ---- what's on it ----

    /** What it does, or 0 with nothing on it that does anything. */
    public static int tool(Build build) {
        CustomPart part = build.part(PartSlot.TOOL);
        return part == null ? 0 : (int) part.stat("tool");
    }

    private int tool() {
        return tool(trailer.build());
    }

    /** How many rows of things it holds: a seed hopper, a planter's boxes (one for each row it sows), bone meal, bales, or posts. */
    public static int rows(Build build) {
        CustomPart hopper = build.part(PartSlot.HOPPER);
        int seed = hopper == null ? 0 : Math.round(hopper.stat("sows") / 9.0F);
        return Math.min(6, seed + switch (tool(build)) {
            case PLANT, POSTS -> 1;
            case SPREAD -> 2;
            case WAGON -> 3;
            default -> 0;
        });
    }

    /** How many buckets its tank holds: only a sprayer has one. */
    public static int buckets(Build build) {
        return tool(build) == SPRAY ? 8 : 0;
    }

    /** How many blocks wide it works. */
    public static int width(TrailerType type, Build build) {
        return switch (tool(build)) {
            case SPREAD, SPRAY -> 9;
            case POSTS -> 1;
            case WAGON -> 2;
            default -> type == TrailerType.DRAWN_BAR_FRAME ? 5 + (build.has(PartSlot.WINGS) ? Math.round(build.part(PartSlot.WINGS).stat("span")) : 0) : 3;
        };
    }

    public int width() {
        return width(trailer.trailerType(), trailer.build());
    }

    /** The horsepower it takes to pull through the ground. */
    public static double draft(TrailerType type, Build build) {
        double each = 0.0;
        for (PartSlot slot : List.of(PartSlot.TOOL, PartSlot.FINISHER)) {
            CustomPart part = build.part(slot);
            each += part == null ? 0.0 : part.stat("draft");
        }
        return each * (tool(build) == POSTS ? 3 : width(type, build));
    }

    // ---- up and down ----

    private boolean flag(int flag) {
        return (trailer.workFlags() & flag) != 0;
    }

    private void flag(int flag, boolean on) {
        int now = trailer.workFlags();
        trailer.setWorkFlags(on ? now | flag : now & ~flag);
    }

    /** Whether it's let down to work. (What nobody's pulling only stands on the ground.) */
    public boolean isDown() {
        return flag(DOWN);
    }

    /** Whether it did anything just now. */
    public boolean isBusy() {
        return flag(BUSY);
    }

    /** How full a baler is, 0 to 1. */
    public float fill() {
        return (trailer.workFlags() >> FILL & 0xFF) / 255.0F;
    }

    /** Blocks done since it was let down. Server side. */
    public int done() {
        return done;
    }

    /** Lets it down, or picks it up. Server side. */
    public void set(boolean down) {
        if (down == isDown()) {
            return;
        }
        flag(DOWN, down);
        lift();
        done = 0;
        Vec3 at = trailer.position();
        trailer.level().playSound(null, at.x, at.y + 0.6, at.z, ModSounds.HYDRAULIC.get(), SoundSource.NEUTRAL, 0.6F, down ? 0.8F : 1.05F);
        if (down) {
            trailer.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.12F, 0.6F);
        }
    }

    private void lift() {
        sweep.lift();
        behind.lift();
        lastPost = null;
        flag(BUSY, false);
    }

    /** It's been let go: it stands where it is. */
    public void unhitched() {
        flag(DOWN, false);
        lift();
    }

    // ---- work, on the server ----

    private Vec3 along(double forward) {
        return trailer.position().add(trailer.forward().scale(forward));
    }

    public void serverTick() {
        int tick = trailer.tickCount;
        if (flag(OPEN) && tick >= openTill) {
            flag(OPEN, false);
        }
        if (flag(BUSY) && tick >= busyTill) {
            flag(BUSY, false);
        }
        CarEntity tractor = trailer.tractor();
        ServerPlayer driver = tractor != null && tractor.getControllingPassenger() instanceof ServerPlayer player ? player : null;
        if (!isDown() || driver == null || !(trailer.level() instanceof ServerLevel level) || !CarsConfig.get(CarsConfig.FIELD_WORK)) {
            sweep.lift();
            behind.lift();
            return;
        }
        int tool = tool();
        boolean pickup = tool == SQUARE_BALES || tool == ROUND_BALES || tool == WAGON;
        double at = pickup ? 1.2 : tool == SPREAD || tool == SPRAY ? -1.6 : tool == POSTS ? -0.3 : 0.0;
        Vec3 way = trailer.forward();
        // (A wagon scoops bales up on its left, clear of the tractor's wheels.)
        Vec3 middle = tool == WAGON ? along(at).subtract(trailer.right().scale(2.0)) : along(at);
        int width = width();
        List<Column> columns = sweep.over(middle, way, width, 0.8, tick);
        boolean forward = sweep.went() > 0.004 && sweep.went() < 2.0;
        Soil soil = new Soil(level, driver);
        int did = !forward || CustomCar.isBogged(tractor) ? 0 : switch (tool) {
            case PLOW, DISC, TILL -> till(soil, columns, tool);
            case DRILL, PLANT -> sow(soil, columns, tool, width);
            case MOW -> mow(soil, columns);
            case RAKE -> rake(soil, columns, middle, way);
            case GRADE -> grade(soil, columns);
            case POSTS -> post(soil, middle);
            case SQUARE_BALES, ROUND_BALES -> bale(soil, columns, tool == ROUND_BALES);
            case SPREAD -> spread(soil, columns);
            case SPRAY -> spray(soil, columns);
            case WAGON -> load(soil, columns);
            default -> 0;
        };
        CustomPart finisher = trailer.build().part(PartSlot.FINISHER);
        if (finisher != null) {
            boolean smooths = finisher.stat("firms") == 2.0F;
            for (Column column : behind.over(along(-1.1), way, width, 0.6, tick)) {
                BlockPos ground = forward ? Soil.ground(level, column.x(), column.z(), trailer.getY()) : null;
                if (ground != null && (smooths ? soil.smooth(ground) : soil.firm(ground)) && tool == 0) {
                    did++;
                }
            }
        }
        if (did > 0) {
            done += did;
            busyTill = tick + LINGERS;
            flag(BUSY, true);
            CarAdvancements.award(driver, "field_work");
            if (width >= 9 && tool <= RAKE) {
                CarAdvancements.award(driver, "nine_wide");
            }
            show(level, tool, middle, way, width, did);
        }
        int full = pickup && tool != WAGON ? Math.min(255, 255 * most() / (tool == ROUND_BALES ? ROUND : SQUARE)) : 0;
        if (tool != WAGON && (trailer.workFlags() >> FILL & 0xFF) != full) {
            trailer.setWorkFlags(trailer.workFlags() & ~(0xFF << FILL) | full << FILL);
        }
    }

    /** Says something to whoever's driving, but not over and over. */
    private void tell(ServerPlayer driver, Component message) {
        if (trailer.tickCount >= told) {
            told = trailer.tickCount + 60;
            driver.displayClientMessage(message, true);
        }
    }

    private ServerPlayer driver() {
        return (ServerPlayer) trailer.tractor().getControllingPassenger();
    }

    private int till(Soil soil, List<Column> columns, int tool) {
        int did = 0;
        for (Column column : columns) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY());
            did += ground != null && soil.till(ground, tool != DISC, tool == PLOW) ? 1 : 0;
        }
        return did;
    }

    /** A drill sows whatever's first in its hopper everywhere; a planter has a box for each row, left to right, and an empty one leaves a gap. What's past those is spare. */
    private int sow(Soil soil, List<Column> columns, int tool, int width) {
        int did = 0;
        boolean wanted = false;
        int slots = trailer.cargoRows() * 9;
        for (Column column : columns) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY());
            if (ground == null) {
                continue;
            }
            ItemStack seed = ItemStack.EMPTY;
            for (int slot = tool == DRILL ? 0 : column.row(width); slot < slots && seed.isEmpty(); slot += tool == DRILL ? 1 : 9) {
                ItemStack there = trailer.cargo().getItem(slot);
                seed = Soil.crop(there) != null ? there : ItemStack.EMPTY;
            }
            if (seed.isEmpty()) {
                wanted |= soil.level().getBlockState(ground).is(Blocks.FARMLAND);
            } else if (soil.sow(ground, seed)) {
                Item was = seed.getItem();
                seed.shrink(1);
                if (tool == PLANT && seed.isEmpty()) {
                    refill(was, column.row(width), width, slots);
                }
                trailer.cargo().setChanged();
                did++;
            }
        }
        if (wanted && did == 0) {
            boolean none = true;
            for (int slot = 0; slot < slots; slot++) {
                none &= Soil.crop(trailer.cargo().getItem(slot)) == null;
            }
            if (none) {
                tell(driver(), Component.translatable(slots == 0 ? "farm.reikocars.no_hopper" : "farm.reikocars.no_seed"));
            }
        }
        return did;
    }

    /** Fills a row's box again from what's spare. */
    private void refill(Item seed, int box, int width, int slots) {
        for (int slot = 0; slot < slots; slot++) {
            if (slot % 9 >= width && trailer.cargo().getItem(slot).is(seed)) {
                trailer.cargo().setItem(box, trailer.cargo().removeItemNoUpdate(slot));
                return;
            }
        }
    }

    private int mow(Soil soil, List<Column> columns) {
        int did = 0;
        for (Column column : columns) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY());
            if (ground != null) {
                Soil.Cut cut = soil.mow(ground, MownGrassBlock.Stripe.NONE, false);
                soil.lay(ground, cut.kind(), cut.layers());
                did += cut.layers() > 0 ? 1 : 0;
            }
        }
        return did;
    }

    /** What it gathers goes down in one row behind the middle of it, turned over: what was green is hay by the time it's lying there. */
    private int rake(Soil soil, List<Column> columns, Vec3 middle, Vec3 way) {
        int did = 0;
        for (Column column : columns) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY());
            Soil.Cut cut = ground == null ? Soil.Cut.NOTHING : soil.gather(ground);
            if (cut.layers() > 0) {
                raking[(cut.kind() == Kind.GRASS ? Kind.HAY : cut.kind()).ordinal()] += cut.layers();
                did++;
            }
        }
        Vec3 at = middle.subtract(way.scale(1.3));
        BlockPos row = Soil.ground(soil.level(), Mth.floor(at.x), Mth.floor(at.z), trailer.getY());
        if (row != null) {
            for (Kind kind : Kind.ALL) {
                raking[kind.ordinal()] -= soil.lay(row, kind, raking[kind.ordinal()]);
            }
        }
        return did;
    }

    private int grade(Soil soil, List<Column> columns) {
        int did = 0;
        int top = Mth.floor(trailer.getY() + 0.5) - 1;
        for (Column column : columns) {
            int change = soil.grade(column.x(), column.z(), top, earth);
            if (change != Integer.MIN_VALUE) {
                earth += change;
                did++;
            }
        }
        if (earth > BOXFUL) { // it spills over the ends
            Vec3 at = along(-1.0);
            Block.popResource(soil.level(), BlockPos.containing(at.x, at.y + 0.5, at.z), new ItemStack(Items.DIRT, earth - BOXFUL));
            earth = BOXFUL;
        }
        return did;
    }

    /** A post in every block behind it, going round corners square, so there's never a gap in the fence. */
    private int post(Soil soil, Vec3 middle) {
        BlockPos here = new BlockPos(Mth.floor(middle.x), 0, Mth.floor(middle.z));
        if (lastPost != null && lastPost.distManhattan(here) > 4) {
            lastPost = null;
        }
        int did = 0;
        BlockPos at = lastPost == null ? here : lastPost;
        for (int steps = 0; steps < 5; steps++) {
            if (lastPost == null || !at.equals(lastPost)) {
                BlockPos ground = Soil.ground(soil.level(), at.getX(), at.getZ(), trailer.getY());
                ItemStack fence = nextPost();
                if (fence.isEmpty()) {
                    tell(driver(), Component.translatable("farm.reikocars.no_posts"));
                } else if (ground != null && soil.post(ground, fence, one -> one == trailer || one == trailer.tractor())) {
                    if (!driver().getAbilities().instabuild) {
                        fence.shrink(1);
                    }
                    trailer.cargo().setChanged();
                    did++;
                }
            }
            if (at.equals(here)) {
                break;
            }
            int dx = Integer.signum(here.getX() - at.getX());
            at = dx != 0 ? at.offset(dx, 0, 0) : at.offset(0, 0, Integer.signum(here.getZ() - at.getZ()));
        }
        lastPost = here;
        if (did > 0) {
            openTill = trailer.tickCount + 5;
            flag(OPEN, true);
        }
        return did;
    }

    private ItemStack nextPost() {
        for (int slot = 0; slot < trailer.cargoRows() * 9; slot++) {
            if (Soil.isPost(trailer.cargo().getItem(slot))) {
                return trailer.cargo().getItem(slot);
            }
        }
        for (ItemStack stack : driver().getInventory().items) {
            if (Soil.isPost(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    // ---- bales ----

    /** The kind there's most of in a baler. */
    private int most() {
        int most = 0;
        for (int layers : chamber) {
            most = Math.max(most, layers);
        }
        return most;
    }

    private int bale(Soil soil, List<Column> columns, boolean round) {
        int did = 0;
        for (Column column : columns) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY());
            if (ground == null) {
                continue;
            }
            BlockState lies = soil.level().getBlockState(ground.above());
            if (!lies.is(ModBlocks.SWATH.get())) {
                continue;
            }
            if (lies.getValue(SwathBlock.KIND) == Kind.GRASS) {
                tell(driver(), Component.translatable("farm.reikocars.too_green"));
                continue;
            }
            Soil.Cut cut = soil.gather(ground);
            chamber[cut.kind().ordinal()] += cut.layers();
            did += cut.layers() > 0 ? 1 : 0;
        }
        int takes = round ? ROUND : SQUARE;
        for (Kind kind : Kind.ALL) {
            if (chamber[kind.ordinal()] >= takes) {
                chamber[kind.ordinal()] -= takes;
                drop(soil, kind, round);
            }
        }
        return did;
    }

    /** What a baler makes of each. */
    public static Block bale(Kind kind, boolean round) {
        return switch (kind) {
            case STRAW -> round ? ModBlocks.ROUND_STRAW_BALE.get() : ModBlocks.STRAW_BALE.get();
            case WHEAT -> round ? ModBlocks.ROUND_WHEAT_BALE.get() : Blocks.HAY_BLOCK;
            default -> round ? ModBlocks.ROUND_HAY_BALE.get() : ModBlocks.MEADOW_BALE.get();
        };
    }

    private void drop(Soil soil, Kind kind, boolean round) {
        Block block = bale(kind, round);
        Vec3 way = trailer.forward();
        Direction.Axis across = Direction.getNearest(way.x, 0.0, way.z).getClockWise().getAxis();
        BlockState bale = round ? block.defaultBlockState().setValue(RoundBaleBlock.AXIS, across) : block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, across);
        ServerLevel level = soil.level();
        boolean placed = false;
        Vec3 at = along(-2.2);
        for (double back = 2.2; back < 4.5 && !placed; back += 0.8) {
            at = along(-back);
            BlockPos ground = Soil.ground(level, Mth.floor(at.x), Mth.floor(at.z), trailer.getY());
            BlockState there = ground == null ? null : level.getBlockState(ground.above());
            if (there != null && there.canBeReplaced() && !there.is(ModBlocks.SWATH.get()) && com.reiko.cars.construction.Earthworks.allowed(level, driver(), ground.above(), there)) {
                level.setBlock(ground.above(), bale, Block.UPDATE_ALL);
                placed = true;
            }
        }
        if (!placed) {
            Block.popResource(level, BlockPos.containing(at.x, trailer.getY() + 0.5, at.z), new ItemStack(block));
        }
        openTill = trailer.tickCount + GAPES;
        flag(OPEN, true);
        level.playSound(null, at.x, at.y, at.z, ModSounds.BALE_DROP.get(), SoundSource.BLOCKS, round ? 1.0F : 0.8F, round ? 0.75F : 1.0F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bale), at.x, at.y + 0.7, at.z, round ? 50 : 24, 0.5, 0.4, 0.5, 0.05);
        CarAdvancements.award(driver(), round ? "round_bale" : "baled");
    }

    private int load(Soil soil, List<Column> columns) {
        int did = 0;
        for (Column column : columns) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY() + 0.6);
            if (ground == null || !soil.level().getBlockState(ground).is(Soil.BALES)) {
                continue;
            }
            ItemStack bale = new ItemStack(soil.level().getBlockState(ground).getBlock());
            if (!room(bale)) {
                tell(driver(), Component.translatable("farm.reikocars.wagon_full"));
                break;
            }
            if (!soil.reap(ground).isEmpty()) {
                trailer.cargo().addItem(bale);
                soil.level().playSound(null, ground, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 0.9F, 0.7F);
                did++;
            }
        }
        return did;
    }

    /** (Only the slots there are on this one: the rest of the box it's all kept in are shut.) */
    private boolean room(ItemStack stack) {
        for (int slot = 0; slot < trailer.cargoRows() * 9; slot++) {
            ItemStack there = trailer.cargo().getItem(slot);
            if (there.isEmpty() || ItemStack.isSameItemSameComponents(there, stack) && there.getCount() + stack.getCount() <= there.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    /** Tells everyone what's stacked on a wagon: how many bales, and what every third one is. */
    public void showBales() {
        if (tool() != WAGON) {
            return;
        }
        int shown = 0;
        int sorts = 0;
        for (int slot = 0; slot < trailer.cargoRows() * 9 && shown < STACK; slot++) {
            ItemStack stack = trailer.cargo().getItem(slot);
            int sort = stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().is(Soil.BALES) ? Math.max(0, balesOfAllSorts().indexOf(item.getBlock())) : -1;
            for (int i = 0; sort >= 0 && i < stack.getCount() && shown < STACK; i++, shown++) {
                sorts |= shown % 3 == 0 ? sort << shown : 0;
            }
        }
        int flags = trailer.workFlags() & (1 << FILL) - 1 | shown << FILL | sorts << SORTS;
        if (flags != trailer.workFlags()) {
            trailer.setWorkFlags(flags);
        }
    }

    /** What's stacked on it, from the bottom up, if it's a wagon. */
    public List<BlockState> bales() {
        if (tool() != WAGON) {
            return List.of();
        }
        List<BlockState> out = new ArrayList<>();
        for (int i = 0; i < (trailer.workFlags() >> FILL & 0x1F); i++) {
            out.add(balesOfAllSorts().get(Math.min(5, trailer.workFlags() >>> SORTS + i / 3 * 3 & 7)).defaultBlockState());
        }
        return out;
    }

    private static List<Block> balesOfAllSorts() {
        return List.of(Blocks.HAY_BLOCK, com.reiko.cars.registry.ModBlocks.MEADOW_BALE.get(), com.reiko.cars.registry.ModBlocks.STRAW_BALE.get(), com.reiko.cars.registry.ModBlocks.ROUND_WHEAT_BALE.get(),
                com.reiko.cars.registry.ModBlocks.ROUND_HAY_BALE.get(), com.reiko.cars.registry.ModBlocks.ROUND_STRAW_BALE.get());
    }

    /** Sets what's on a bale wagon down behind it, in a stack two wide and three high. Server side. */
    public boolean unload(ServerPlayer driver) {
        if (tool() != WAGON || !(trailer.level() instanceof ServerLevel level)) {
            return false;
        }
        Vec3 way = trailer.forward();
        Vec3 right = trailer.right();
        Direction.Axis across = Direction.getNearest(way.x, 0.0, way.z).getClockWise().getAxis();
        int set = 0;
        int left = 0;
        for (int row = 0; row < 8; row++) {
            for (int high = 0; high < 3; high++) {
                for (int side = 0; side < 2; side++) {
                    int slot = nextBale();
                    if (slot < 0) {
                        break;
                    }
                    Vec3 at = along(-2.4 - row).add(right.scale(side - 0.5));
                    BlockPos ground = Soil.ground(level, Mth.floor(at.x), Mth.floor(at.z), trailer.getY() + high);
                    BlockPos spot = ground == null ? null : ground.above();
                    BlockState there = spot == null ? null : level.getBlockState(spot);
                    BlockState bale = ((BlockItem) trailer.cargo().getItem(slot).getItem()).getBlock().defaultBlockState();
                    bale = bale.hasProperty(RoundBaleBlock.AXIS) ? bale.setValue(RoundBaleBlock.AXIS, across) : bale.hasProperty(RotatedPillarBlock.AXIS) ? bale.setValue(RotatedPillarBlock.AXIS, across) : bale;
                    if (there == null || !there.canBeReplaced() || !com.reiko.cars.construction.Earthworks.allowed(level, driver, spot, there)) {
                        left++;
                        continue;
                    }
                    level.setBlock(spot, bale, Block.UPDATE_ALL);
                    trailer.cargo().removeItem(slot, 1);
                    set++;
                }
            }
        }
        if (set > 0) {
            Vec3 at = trailer.rear();
            level.playSound(null, at.x, at.y, at.z, ModSounds.BALE_DROP.get(), SoundSource.BLOCKS, 1.0F, 0.85F);
            openTill = trailer.tickCount + GAPES;
            flag(OPEN, true);
        }
        driver.displayClientMessage(set > 0 ? Component.translatable("farm.reikocars.stacked", set) : Component.translatable(left > 0 ? "farm.reikocars.no_room_to_stack" : "farm.reikocars.wagon_empty"), true);
        return true;
    }

    private int nextBale() {
        for (int slot = 0; slot < trailer.cargoRows() * 9; slot++) {
            ItemStack stack = trailer.cargo().getItem(slot);
            if (stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().is(Soil.BALES)) {
                return slot;
            }
        }
        return -1;
    }

    // ---- spreading and spraying ----

    private int spread(Soil soil, List<Column> columns) {
        int did = 0;
        for (Column column : columns) {
            int slot = -1;
            for (int i = 0; i < trailer.cargoRows() * 9 && slot < 0; i++) {
                slot = trailer.cargo().getItem(i).is(Items.BONE_MEAL) ? i : -1;
            }
            if (slot < 0) {
                tell(driver(), Component.translatable("farm.reikocars.no_fertilizer"));
                return did;
            }
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY());
            if (ground != null && soil.feed(ground)) {
                did++;
                if (++thrown % SPREADS == 0) {
                    trailer.cargo().removeItem(slot, 1);
                }
            }
        }
        return did;
    }

    private int spray(Soil soil, List<Column> columns) {
        int did = 0;
        for (Column column : columns) {
            if (!trailer.tank().getFluid().is(Fluids.WATER) || trailer.tank().getFluidAmount() < SPRAYS) {
                tell(driver(), Component.translatable("farm.reikocars.no_water"));
                break;
            }
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), trailer.getY());
            if (ground != null && soil.water(ground)) {
                trailer.tank().drain(SPRAYS, IFluidHandler.FluidAction.EXECUTE);
                did++;
            }
        }
        if (did > 0 && trailer.tickCount % 10 == 0) {
            trailer.syncTank();
        }
        return did;
    }

    // ---- what it looks and sounds like at work ----

    private void show(ServerLevel level, int tool, Vec3 middle, Vec3 way, int width, int did) {
        Vec3 right = new Vec3(-way.z, 0.0, way.x);
        ParticleOptions dust = switch (tool) {
            case PLOW, DISC, TILL, DRILL, PLANT, GRADE, 0 -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
            case MOW -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SHORT_GRASS.defaultBlockState());
            case RAKE, SQUARE_BALES, ROUND_BALES, WAGON -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState());
            case SPREAD -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());
            case SPRAY -> ParticleTypes.SPLASH;
            default -> null;
        };
        if (dust != null) {
            for (int i = 0; i < Math.min(8, did + 1); i++) {
                Vec3 at = middle.add(right.scale((level.random.nextDouble() - 0.5) * width)).subtract(way.scale(0.4));
                level.sendParticles(dust, at.x, at.y + (tool == SPRAY ? 0.7 : 0.2), at.z, 3, 0.25, 0.1, 0.25, tool == SPREAD ? 0.15 : 0.04);
            }
        }
        if (trailer.tickCount % 5 == 0) {
            SoundEvent sound = switch (tool) {
                case PLOW, DISC, TILL, GRADE, 0 -> ModSounds.FIELD_SOIL.get();
                case DRILL, PLANT -> ModSounds.FIELD_SOW.get();
                case MOW, RAKE -> ModSounds.FIELD_MOW.get();
                case SQUARE_BALES, ROUND_BALES, WAGON -> ModSounds.FIELD_BALE.get();
                case SPRAY -> SoundEvents.WEATHER_RAIN;
                case SPREAD -> SoundEvents.SAND_FALL;
                default -> SoundEvents.ANVIL_LAND;
            };
            level.playSound(null, middle.x, middle.y, middle.z, sound, SoundSource.NEUTRAL, tool == POSTS ? 0.25F : tool == SPRAY ? 0.2F : 0.7F, 0.9F + level.random.nextFloat() * 0.2F);
        }
    }

    // ---- what moves on it, on a client ----

    public void clientTick() {
        boolean hitched = trailer.tractor() != null;
        float lifted = hitched && !isDown() ? 1.0F : 0.0F;
        float quick = trailer.tractor() instanceof CustomCar car && car.build().has(PartSlot.TOW_GEAR) && car.build().part(PartSlot.TOW_GEAR).stat("arms") > 1.0F ? 2.0F : 1.0F;
        upO = up < 0.0F ? lifted : up;
        up = up < 0.0F ? lifted : Mth.approach(up, lifted, 0.05F * quick);
        // (Wings go out first, before it comes down, and fold up once it's off the ground.)
        foldedO = folded;
        boolean fold = trailer.trailerType() == TrailerType.FIELD_CHASSIS_FRAME ? !isDown() : up > 0.5F;
        folded = trailer.tickCount < 3 ? foldedO = fold ? 1.0F : 0.0F : Mth.approach(folded, fold ? 1.0F : 0.0F, 0.04F);
        gapeO = gape;
        gape = Mth.approach(gape, flag(OPEN) ? 1.0F : 0.0F, tool() == POSTS ? 0.34F : 0.08F);
        turnedO = turned;
        int tool = tool();
        if (tool == RAKE || tool == DRILL || trailer.build().has(PartSlot.FINISHER) && tool != TILL) {
            // (As far as its wheels have gone since.)
            turned += (isDown() || !hitched) && trailer.tickCount > 2 ? (trailer.wheelAngle(1.0F) - rolled) * trailer.trailerType().wheelRadius() / ROLLS : 0.0F;
        } else if (isDown() && hitched && trailer.tractor().isEngineRunning()) {
            turned += 1.0F / SHAFT;
        }
        rolled = trailer.wheelAngle(1.0F);
        if (Math.abs(turned) > 1000.0F) {
            turned %= 1.0F;
            turnedO = turned;
        }
    }

    /** How far along each thing that moves on it is: see {@code FarmLeaves}. */
    public float of(Leaf.Opens what, float partialTick) {
        return switch (what) {
            case IMPLEMENT -> up < 0.0F ? 0.0F : Mth.lerp(partialTick, upO, up);
            case WINGS -> Mth.lerp(partialTick, foldedO, folded);
            case WORKS -> Mth.lerp(partialTick, turnedO, turned);
            case GAPE -> Mth.lerp(partialTick, gapeO, gape);
            default -> 0.0F;
        };
    }

    // ---- saved ----

    public void save(CompoundTag tag) {
        tag.putBoolean("ToolDown", isDown());
        tag.putIntArray("Chamber", chamber);
        tag.putIntArray("Raking", raking);
        tag.putInt("Earth", earth);
    }

    public void load(CompoundTag tag) {
        flag(DOWN, tag.getBoolean("ToolDown"));
        copy(tag.getIntArray("Chamber"), chamber);
        copy(tag.getIntArray("Raking"), raking);
        earth = tag.getInt("Earth");
    }

    private static void copy(int[] from, int[] to) {
        System.arraycopy(from, 0, to, 0, Math.min(from.length, to.length));
    }

    /** What's in it that isn't in its cargo falls out: it's been broken up, or its tool's been taken off. */
    public void spill(Entity at) {
        for (Kind kind : Kind.ALL) {
            int left = chamber[kind.ordinal()] + raking[kind.ordinal()];
            chamber[kind.ordinal()] = raking[kind.ordinal()] = 0;
            for (; left > 0; left -= 64) {
                at.spawnAtLocation(new ItemStack(loose(kind), Math.min(64, left)), 0.5F);
            }
        }
        if (earth > 0) {
            at.spawnAtLocation(new ItemStack(Items.DIRT, earth), 0.5F);
            earth = 0;
        }
    }

    /** What a layer of each is, off the ground. */
    public static net.minecraft.world.item.Item loose(Kind kind) {
        return switch (kind) {
            case GRASS -> com.reiko.cars.registry.ModItems.GRASS_CLIPPINGS.get();
            case HAY -> com.reiko.cars.registry.ModItems.LOOSE_HAY.get();
            case STRAW -> com.reiko.cars.registry.ModItems.STRAW.get();
            case WHEAT -> Items.WHEAT;
        };
    }
}
