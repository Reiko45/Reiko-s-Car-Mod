package com.reiko.cars.farm;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.construction.Earthworks;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.farm.SwathBlock.Kind;
import com.reiko.cars.farm.Sweep.Column;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * What a tractor, or a combine harvester, does by itself: mows with the deck under it, digs and carries with the loader in front, cuts and
 * threshes a crop and pours it out again, and holds its own line down a field. What's behind it is an {@link Implement}'s to do. The server
 * works; every client moves the parts to match.
 */
public final class FarmGear {
    // What it's doing, as everyone's told.
    private static final int DECK = 1;
    private static final int AUGER = 2;
    private static final int GUIDED = 4;
    private static final int CUTTING = 8;
    private static final int POURING = 16;
    private static final int TIPPING = 32;
    /** Over those, how full its tank or its grass catcher is, out of 100; and over that how many blocks it's done. */
    private static final int FULL = 8;
    private static final int DONE = 15;
    private static final int MOST_DONE = (1 << 17) - 1;

    /** How fast things are done, in blocks a tick, by a tractor that has pull to spare: in the order of {@link Implement}'s tools, from 1. */
    private static final double[] PACE = {0.20, 0.17, 0.21, 0.13, 0.19, 0.17, 0.20, 0.24, 0.15, 0.16, 0.16, 0.15, 0.22, 0.22, 0.20};
    private static final double HARVESTING = 0.14;
    private static final double MOWING = 0.19;
    private static final double DIGGING = 0.13;
    /** With less than this share of the pull something takes, it doesn't budge. */
    private static final double STALLS = 0.35;
    private static final double STUCK = 0.012;
    /** What the ready-made tractor pulls, in horsepower. */
    private static final double FACTORY = 55.0;
    /** The horsepower a mowing deck takes for every block of its width. */
    private static final double DECK_TAKES = 4.0;

    /** How many blocks go in a loader's bucket. */
    public static final int BUCKET = 18;
    /** How far in front of the middle of a combine its knife is, and behind it the straw comes out. */
    private static final double KNIFE = 2.95;
    private static final double TAIL = 3.1;
    /** A turn of a reel in this many ticks. */
    private static final float REEL = 26.0F;
    private static final int LINGERS = 14;
    /** How long a loader's bucket takes to turn over, in ticks. */
    private static final int TIPS = 12;
    /** It looks this far to either side of straight, in degrees, for a line to hold. */
    private static final float CATCHES = 16.0F;

    private final CustomCar car;

    // On the server.
    private final Sweep front = new Sweep();
    private final Sweep deck = new Sweep();
    private final Sweep tail = new Sweep();
    private final SimpleContainer bucket = new SimpleContainer(9);
    /** When it started to, in its own ticks: nothing falls out till it's turned over. */
    private int tippedAt;
    private double straw;
    private int cutTill;
    private int told;
    private int dug;
    private final BlockPos[] trodden = new BlockPos[4];
    /** Blocks it's cut since its deck, or its header, was last let down. */
    private int done;

    // On a client.
    private final float[] now = new float[Leaf.Opens.ALL.length];
    private final float[] before = new float[Leaf.Opens.ALL.length];
    private boolean seen;
    private float flutter;
    /** How far over a loader's bucket is. */
    private float tipped;

    public FarmGear(CustomCar car) {
        this.car = car;
    }

    // ---- what's on it ----

    private float stat(PartSlot slot, String name) {
        CustomPart part = car.build().part(slot);
        return part == null ? 0.0F : part.stat(name);
    }

    public boolean isFarm() {
        return car.carType().isFarmFrame();
    }

    public boolean hasLoader() {
        return isFarm() && stat(PartSlot.PLOW, "ahead") == 3.0F;
    }

    /** What its header cuts: 1 for grain, 2 for tall stalks, 3 for what's on vines; or 0 without one. */
    public int header() {
        return isFarm() ? (int) stat(PartSlot.PLOW, "header") : 0;
    }

    /** Whether there's something in front of it that goes up and down. */
    public boolean hasFront() {
        return isFarm() && car.build().has(PartSlot.PLOW);
    }

    public boolean hasDeck() {
        return isFarm() && car.build().has(PartSlot.BELLY);
    }

    public boolean hasAuger() {
        return isFarm() && car.build().has(PartSlot.AUGER);
    }

    public boolean hasGuidance() {
        return isFarm() && stat(PartSlot.GUIDANCE, "steers") > 0.0F;
    }

    /** The tool it's pulling or carrying, if it is. */
    @Nullable
    public static Implement pulled(CarEntity tractor) {
        return tractor.trailer() instanceof CustomTrailer tool && tool.trailerType().isImplement() ? tool.implement() : null;
    }

    /** Whether there's anything for {@link #unload} to empty. */
    public boolean unloads() {
        return hasAuger() || isFarm() && stat(PartSlot.BAGGER, "tips") > 0.0F || car.trailer() instanceof CustomTrailer tool && Implement.tool(tool.build()) == Implement.WAGON;
    }

    // ---- what it's doing ----

    private boolean flag(int flag) {
        return (car.farmFlags() & flag) != 0;
    }

    private void flag(int flag, boolean on) {
        int flags = car.farmFlags();
        car.setFarmFlags(on ? flags | flag : flags & ~flag);
    }

    public boolean isDeckDown() {
        return flag(DECK) && hasDeck();
    }

    public boolean isAugerOut() {
        return flag(AUGER) && hasAuger();
    }

    /** Whether it's been told to steer itself. */
    public boolean isGuided() {
        return flag(GUIDED) && hasGuidance();
    }

    /** Whether its header or its deck has something in it. */
    public boolean isCutting() {
        return flag(CUTTING);
    }

    public boolean isPouring() {
        return flag(POURING);
    }

    private boolean isFrontDown() {
        return hasFront() && car.isPlowDown();
    }

    /** Whether any tool it has is down: when it holds a line, if it can. */
    public boolean isWorking() {
        Implement tool = pulled(car);
        return isFrontDown() || isDeckDown() || tool != null && tool.isDown();
    }

    /** How many blocks have been worked since what's down was let down; and how full its tank or its grass catcher is, 0 to 1. As everyone's told. */
    public int done() {
        return car.farmFlags() >>> DONE;
    }

    public float full() {
        return (car.farmFlags() >> FULL & 0x7F) / 100.0F;
    }

    private void report() {
        Implement tool = pulled(car);
        int used = 0;
        int slots = binSlots();
        for (int slot = 0; slot < slots; slot++) {
            used += car.bed().getItem(slot).isEmpty() ? 0 : 1;
        }
        int percent = slots == 0 ? 0 : 100 * used / slots;
        int all = Math.min(MOST_DONE, done + (tool == null ? 0 : tool.done()));
        car.setFarmFlags(car.farmFlags() & (1 << FULL) - 1 | percent << FULL | all << DONE);
    }

    // ---- how hard it is ----

    /** The horsepower {@code tractor} can put into the ground. */
    public static double drawbar(CarEntity tractor) {
        return tractor instanceof CustomCar car ? Math.max(1.0, car.stats().drawbar) : FACTORY;
    }

    /** The horsepower what it has down takes at its working pace. */
    public static double draft(CarEntity tractor) {
        double all = 0.0;
        Implement tool = pulled(tractor);
        if (tool != null && tool.isDown() && tractor.trailer() instanceof CustomTrailer trailer) {
            all += Implement.draft(trailer.trailerType(), trailer.build());
        }
        if (tractor instanceof CustomCar car && car.gear().isFarm()) {
            FarmGear gear = car.gear();
            all += gear.isDeckDown() ? DECK_TAKES * gear.stat(PartSlot.BELLY, "cuts") : 0.0;
            all += gear.header() > 0 && car.isPlowDown() ? gear.stat(PartSlot.THRESHER, "greedy") * gear.stat(PartSlot.PLOW, "span") : 0.0;
        }
        return all;
    }

    /** How much of what it takes it has, from 0: 1 is enough. */
    public static double strength(CarEntity tractor) {
        double draft = draft(tractor);
        return draft <= 0.0 ? 10.0 : drawbar(tractor) / draft;
    }

    /** Whether what it has in the ground's more than it can pull. (One with a drive that creeps always can, however slowly.) */
    public static boolean isBogged(CarEntity tractor) {
        return strength(tractor) < STALLS && !(tractor instanceof CustomCar car && car.gear().stat(PartSlot.TRANSMISSION, "creeps") > 0.0F);
    }

    /** What's left of its top speed of {@code top} with what it has down. */
    public static double pace(CarEntity tractor, double top) {
        double most = Double.MAX_VALUE;
        Implement tool = pulled(tractor);
        if (tool != null && tool.isDown() && tractor.trailer() instanceof CustomTrailer trailer) {
            most = PACE[Mth.clamp(Implement.tool(trailer.build()), 0, PACE.length - 1)];
        }
        if (tractor instanceof CustomCar car && car.gear().isFarm()) {
            FarmGear gear = car.gear();
            most = gear.isDeckDown() ? Math.min(most, MOWING) : most;
            most = car.isPlowDown() ? Math.min(most, gear.header() > 0 ? HARVESTING : gear.hasLoader() ? DIGGING : MOWING) : most;
        }
        if (most > 1.0) {
            return 1.0;
        }
        double strong = strength(tractor);
        double pace = isBogged(tractor) ? STUCK : most * Mth.clamp(Math.pow(strong, 0.7), 0.2, 1.0);
        return Math.min(1.0, pace / Math.max(0.02, top));
    }

    /** How much harder its engine's working than it would be on the road: what that adds to the fuel it burns. */
    public double works() {
        double draft = draft(car);
        return draft <= 0.0 ? 0.0 : 1.4 * Math.min(1.5, draft / drawbar(car));
    }

    // ---- holding a line ----

    /**
     * The turn it makes by itself, in degrees to the left, with a tool down and its driver's hands off the wheel: along the nearest of the
     * four ways a field runs, with its middle over the middle of a row of blocks. Or NaN to leave it to them.
     */
    public float guide(double speed) {
        if (!isGuided() || !isWorking() || Math.abs(speed) < 0.004 || !car.hasCurrent()) {
            return Float.NaN;
        }
        float yaw = car.getYRot();
        float straight = Math.round(yaw / 90.0F) * 90.0F;
        if (Math.abs(Mth.wrapDegrees(yaw - straight)) > CATCHES) {
            return Float.NaN;
        }
        boolean northSouth = Math.floorMod(Math.round(straight / 90.0F), 2) == 0;
        double at = northSouth ? car.getX() : car.getZ();
        double off = at - (Mth.floor(at) + 0.5);
        // Which way along the axis across is to its right: facing south (0) that's west, west (90) north, north (180) east, east (270) south.
        int quarter = Math.floorMod(Math.round(straight / 90.0F), 4);
        double right = off * (quarter == 0 || quarter == 1 ? -1.0 : 1.0);
        float want = straight - (float) Mth.clamp(right * 16.0, -9.0, 9.0) * (speed < 0.0 ? -1.0F : 1.0F);
        float turn = Mth.wrapDegrees(want - yaw);
        return -Mth.clamp(turn * 0.22F, -1.6F, 1.6F);
    }

    // ---- the driver's keys, on the server ----

    private void tell(ServerPlayer driver, String key, Object... with) {
        driver.displayClientMessage(Component.translatable("farm.reikocars." + key, with), true);
    }

    /** The same, but not over and over. */
    private void nag(ServerPlayer driver, String key, Object... with) {
        if (car.tickCount >= told) {
            told = car.tickCount + 60;
            tell(driver, key, with);
        }
    }

    private void hydraulics(float pitch) {
        car.level().playSound(null, car.getX(), car.getY() + 0.8, car.getZ(), ModSounds.HYDRAULIC.get(), SoundSource.NEUTRAL, 0.6F, pitch);
    }

    /** Lets down what's in front of it, or picks it up. */
    public void moveFront(ServerPlayer driver) {
        if (!hasFront()) {
            tell(driver, "no_front");
            return;
        }
        flag(TIPPING, false);
        done = 0;
        front.lift();
        tail.lift();
        car.movePlow();
        if (isFrontDown() && header() > 0 && !car.isEngineRunning()) {
            tell(driver, "needs_engine");
        }
    }

    /** Tips out what's in its bucket, once that's up. */
    public void tip(ServerPlayer driver) {
        if (!hasLoader()) {
            moveFront(driver);
        } else if (car.isPlowDown()) {
            tell(driver, "lift_to_tip");
        } else if (bucket.isEmpty()) {
            tell(driver, "bucket_empty");
        } else {
            tippedAt = car.tickCount;
            flag(TIPPING, true);
            hydraulics(1.25F);
        }
    }

    public void moveDeck(ServerPlayer driver) {
        if (!hasDeck()) {
            tell(driver, "no_deck");
            return;
        }
        flag(DECK, !flag(DECK));
        done = 0;
        deck.lift();
        hydraulics(flag(DECK) ? 0.95F : 1.2F);
        tell(driver, flag(DECK) ? "deck_down" : "deck_up");
    }

    public void guide(ServerPlayer driver) {
        if (!hasGuidance()) {
            tell(driver, "no_guidance");
            return;
        }
        flag(GUIDED, !flag(GUIDED));
        car.level().playSound(null, car.getX(), car.getY() + 1.2, car.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.NEUTRAL, 0.4F, flag(GUIDED) ? 1.6F : 1.0F);
        tell(driver, flag(GUIDED) ? "guided" : "unguided");
    }

    /** Empties it: a grain tank through its auger, a grass catcher behind it, or a bale wagon where it stands. */
    public void unload(ServerPlayer driver) {
        if (car.trailer() instanceof CustomTrailer tool && Implement.tool(tool.build()) == Implement.WAGON) {
            tool.implement().unload(driver);
        } else if (hasAuger()) {
            flag(AUGER, !flag(AUGER));
            hydraulics(flag(AUGER) ? 0.9F : 1.15F);
        } else if (isFarm() && stat(PartSlot.BAGGER, "tips") > 0.0F) {
            tipBagger(driver);
        } else {
            tell(driver, "nothing_to_unload");
        }
    }

    // ---- work, on the server ----

    private Vec3 along(double forward) {
        return car.position().add(car.forward().scale(forward));
    }

    /** Once a tick, when it's moved {@code blocks}. */
    public void serverTick(double blocks) {
        if (!isFarm()) {
            return;
        }
        if (flag(CUTTING) && car.tickCount >= cutTill) {
            flag(CUTTING, false);
        }
        if (car.tickCount % 10 == 0) {
            report();
        }
        ServerPlayer driver = car.getControllingPassenger() instanceof ServerPlayer player ? player : null;
        boolean running = car.isEngineRunning();
        if (driver == null || !(car.level() instanceof ServerLevel level) || !CarsConfig.get(CarsConfig.FIELD_WORK)) {
            front.lift();
            deck.lift();
            tail.lift();
            flag(POURING, false);
            flag(TIPPING, false);
            return;
        }
        if (blocks > 0.004 && isWorking() && isBogged(car)) {
            nag(driver, "bogged", Math.round(draft(car)), Math.round(drawbar(car)));
        }
        if (isGuided() && isWorking() && !car.draw(stat(PartSlot.GUIDANCE, "current"))) {
            flag(GUIDED, false);
        }
        Soil soil = new Soil(level, driver);
        if (isDeckDown() && running) {
            mow(soil);
        } else {
            deck.lift();
        }
        if (header() > 0) {
            if (isFrontDown() && running && !isBogged(car)) {
                harvest(soil);
            } else {
                front.lift();
            }
            dropStraw(soil);
            pour(level, driver, running);
        } else if (hasLoader()) {
            loader(soil, running, blocks);
        }
        tread(soil, blocks);
    }

    private void cutting() {
        cutTill = car.tickCount + LINGERS;
        flag(CUTTING, true);
    }

    /** Puts {@code stack} in the first {@code slots} of {@code box}; gives back what there was no room for. */
    static ItemStack put(SimpleContainer box, int slots, ItemStack stack) {
        ItemStack left = stack.copy();
        for (int pass = 0; pass < 2; pass++) {
            for (int slot = 0; slot < slots && !left.isEmpty(); slot++) {
                ItemStack there = box.getItem(slot);
                if (pass == 1 && there.isEmpty()) {
                    box.setItem(slot, left.split(left.getMaxStackSize()));
                } else if (pass == 0 && ItemStack.isSameItemSameComponents(there, left)) {
                    int more = Math.min(left.getCount(), there.getMaxStackSize() - there.getCount());
                    there.grow(more);
                    left.shrink(more);
                    box.setChanged();
                }
            }
        }
        return left;
    }

    private int binSlots() {
        return car.storageRows() * 9;
    }

    // ---- mowing ----

    private void mow(Soil soil) {
        CustomPart part = car.build().part(PartSlot.BELLY);
        double wide = part.stat("cuts");
        MownGrassBlock.Stripe stripe = part.stat("stripes") > 0.0F ? MownGrassBlock.Stripe.rolled(car.getDirection()) : MownGrassBlock.Stripe.NONE;
        int clippings = 0;
        int cut = 0;
        for (Column column : deck.over(car.position(), car.forward(), wide, 0.8, car.tickCount)) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), car.getY());
            Soil.Cut took = ground == null || deck.went() < 0.004 ? Soil.Cut.NOTHING : soil.mow(ground, stripe, true);
            clippings += took.layers();
            cut += took.layers() > 0 ? 1 : 0;
        }
        if (cut == 0) {
            return;
        }
        cutting();
        done += cut;
        ServerPlayer driver = (ServerPlayer) car.getControllingPassenger();
        CarAdvancements.award(driver, "mowed_lawn");
        if (stripe != MownGrassBlock.Stripe.NONE && done >= 100) {
            CarAdvancements.award(driver, "striped_lawn");
        }
        Vec3 side = car.position().subtract(car.left().scale(wide / 2.0 + 0.3));
        ServerLevel level = soil.level();
        if (part.stat("mulch") <= 0.0F) {
            if (car.build().has(PartSlot.BAGGER)) {
                ItemStack left = put(car.bed(), binSlots(), new ItemStack(Implement.loose(Kind.GRASS), clippings));
                if (left.isEmpty()) {
                    clippings = 0;
                } else {
                    nag(driver, "bagger_full");
                }
            }
            BlockPos ground = Soil.ground(level, Mth.floor(side.x), Mth.floor(side.z), car.getY());
            if (clippings > 0 && ground != null && level.random.nextInt(3) < clippings) {
                soil.lay(ground, Kind.GRASS, 1);
            }
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SHORT_GRASS.defaultBlockState()), side.x, side.y + 0.3, side.z, 4 + cut * 2, 0.2, 0.1, 0.2, 0.05);
        if (car.tickCount % 5 == 0) {
            level.playSound(null, car.getX(), car.getY(), car.getZ(), ModSounds.FIELD_MOW.get(), SoundSource.NEUTRAL, 0.5F, 1.15F + level.random.nextFloat() * 0.1F);
        }
    }

    private void tipBagger(ServerPlayer driver) {
        Vec3 at = along(-car.frame().tail / 16.0 - 1.2);
        IItemHandler chest = chestAt(car.level(), at.add(0.0, 0.6, 0.0), 2);
        int tipped = 0;
        for (int slot = 0; slot < binSlots(); slot++) {
            ItemStack stack = car.bed().removeItemNoUpdate(slot);
            if (stack.isEmpty()) {
                continue;
            }
            tipped += stack.getCount();
            ItemStack left = chest == null ? stack : ItemHandlerHelper.insertItemStacked(chest, stack, false);
            if (!left.isEmpty()) {
                Block.popResource(car.level(), BlockPos.containing(at.x, at.y + 0.6, at.z), left);
            }
        }
        car.bed().setChanged();
        tell(driver, tipped > 0 ? "tipped_out" : "nothing_to_unload");
        if (tipped > 0) {
            hydraulics(1.1F);
            car.level().playSound(null, at.x, at.y, at.z, ModSounds.BALE_DROP.get(), SoundSource.NEUTRAL, 0.7F, 1.3F);
        }
    }

    // ---- harvesting ----

    private void harvest(Soil soil) {
        int header = header();
        double span = stat(PartSlot.PLOW, "span");
        double saves = Math.max(0.5, stat(PartSlot.THRESHER, "thresh"));
        ServerPlayer driver = (ServerPlayer) car.getControllingPassenger();
        List<Column> columns = front.over(along(KNIFE), car.forward(), span, 0.8, car.tickCount);
        if (front.went() < 0.004) {
            return;
        }
        int slots = binSlots();
        int free = 0;
        for (int slot = 0; slot < slots; slot++) {
            free += car.bed().getItem(slot).isEmpty() ? 1 : 0;
        }
        if (free == 0) {
            nag(driver, "tank_full");
            return;
        }
        int cut = 0;
        for (Column column : columns) {
            BlockPos ground = Soil.ground(soil.level(), column.x(), column.z(), car.getY());
            if (ground == null) {
                continue;
            }
            boolean gives = soil.level().getBlockState(ground.above()).is(STRAWY);
            List<ItemStack> crop = switch (header) {
                case 1 -> grain(soil, ground);
                case 2 -> stalks(soil, ground);
                default -> fruit(soil, ground);
            };
            if (crop.isEmpty()) {
                continue;
            }
            cut++;
            straw += gives ? 1.0 / Math.max(1.0, stat(PartSlot.THRESHER, "thresh") * stat(PartSlot.THRESHER, "thresh")) * 0.8 : 0.0;
            for (ItemStack stack : crop) {
                double count = stack.getCount() * saves;
                int whole = (int) count + (soil.level().random.nextDouble() < count % 1.0 ? 1 : 0);
                if (whole > 0) {
                    ItemStack left = put(car.bed(), slots, stack.copyWithCount(whole));
                    if (!left.isEmpty()) {
                        Block.popResource(soil.level(), ground.above(), left);
                    }
                }
            }
        }
        if (cut > 0) {
            cutting();
            done += cut;
            CarAdvancements.award(driver, "harvested");
            Vec3 at = along(KNIFE);
            soil.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), at.x, at.y + 0.6, at.z, 6 + 3 * cut, 1.0, 0.3, 1.0, 0.05);
            if (car.tickCount % 5 == 0) {
                soil.level().playSound(null, at.x, at.y, at.z, ModSounds.FIELD_HARVEST.get(), SoundSource.NEUTRAL, 0.9F, 0.9F + soil.level().random.nextFloat() * 0.15F);
            }
        }
    }

    private static final net.minecraft.tags.TagKey<Block> STRAWY = BlockTags.create(com.reiko.cars.ReikoCars.id("gives_straw"));

    /** What's ripe is cut; what isn't is let through. */
    private static List<ItemStack> grain(Soil soil, BlockPos ground) {
        BlockPos pos = ground.above();
        BlockState crop = soil.level().getBlockState(pos);
        if (crop.getBlock() instanceof SweetBerryBushBlock && crop.getValue(SweetBerryBushBlock.AGE) == SweetBerryBushBlock.MAX_AGE) {
            List<ItemStack> out = soil.reap(pos);
            if (!out.isEmpty()) {
                soil.level().setBlock(pos, crop.setValue(SweetBerryBushBlock.AGE, 1), Block.UPDATE_ALL);
            }
            return out;
        }
        if (!Soil.isRipe(crop) || crop.is(Blocks.TORCHFLOWER) && !soil.level().getBlockState(ground).is(Blocks.FARMLAND)) {
            return List.of();
        }
        List<ItemStack> out = soil.reap(pos);
        if (!out.isEmpty() && crop.getBlock() instanceof DoublePlantBlock && soil.level().getBlockState(pos.above()).is(crop.getBlock())) {
            soil.level().setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        return out;
    }

    /** Everything above the bottom block of a tall crop, from the top down. */
    private static List<ItemStack> stalks(Soil soil, BlockPos ground) {
        // (Bamboo has sides to bump into, so the ground it finds may be up the stalk.)
        BlockPos.MutableBlockPos foot = ground.above().mutable();
        while (soil.level().getBlockState(foot.below()).is(Soil.TALL)) {
            foot.move(Direction.DOWN);
        }
        BlockState crop = soil.level().getBlockState(foot);
        if (!crop.is(Soil.TALL)) {
            return List.of();
        }
        BlockPos.MutableBlockPos top = foot.mutable();
        while (soil.level().getBlockState(top.above()).is(crop.getBlock()) && top.getY() - foot.getY() < 24) {
            top.move(Direction.UP);
        }
        List<ItemStack> out = new java.util.ArrayList<>();
        for (; top.getY() > foot.getY(); top.move(Direction.DOWN)) {
            out.addAll(soil.reap(top.immutable()));
        }
        if (crop.is(Blocks.BAMBOO) && !out.isEmpty()) {
            soil.level().setBlock(foot, Blocks.BAMBOO_SAPLING.defaultBlockState(), Block.UPDATE_ALL); // (nothing left to climb over)
        }
        return out;
    }

    /** Pumpkins and melons, whole. */
    private static List<ItemStack> fruit(Soil soil, BlockPos ground) {
        for (BlockPos pos : new BlockPos[] {ground, ground.above()}) {
            BlockState there = soil.level().getBlockState(pos);
            if (there.is(Blocks.PUMPKIN) || there.is(Blocks.MELON) || there.is(FRUIT)) {
                return soil.reap(pos).isEmpty() ? List.of() : List.of(new ItemStack(there.getBlock()));
            }
        }
        return List.of();
    }

    private static final net.minecraft.tags.TagKey<Block> FRUIT = BlockTags.create(com.reiko.cars.ReikoCars.id("vine_fruit"));

    /** Out of the back it goes: in a row for a baler, or chopped up small, which does the ground good. */
    private void dropStraw(Soil soil) {
        boolean chops = stat(PartSlot.STRAW_GEAR, "chops") > 0.0F;
        for (Column column : tail.over(along(-TAIL), car.forward(), chops ? 5.0 : 1.0, 0.6, car.tickCount)) {
            BlockPos ground = straw >= 0.2 ? Soil.ground(soil.level(), column.x(), column.z(), car.getY()) : null;
            if (ground == null) {
                continue;
            }
            if (chops) {
                straw -= 1.0;
                if (soil.level().random.nextInt(3) == 0) {
                    soil.firm(ground);
                }
            } else if (straw >= 1.0) {
                straw -= soil.lay(ground, Kind.STRAW, Math.min(SwathBlock.MOST, (int) straw));
            }
        }
        straw = Mth.clamp(straw, 0.0, 40.0);
    }

    /** Where the end of its auger is, swung out. */
    public Vec3 spout() {
        double out = stat(PartSlot.AUGER, "out");
        return car.position().add(car.left().scale(out >= 4.0 ? 3.15 : 2.4)).add(car.forward().scale(-0.85)).add(0.0, 2.3, 0.0);
    }

    private void pour(ServerLevel level, ServerPlayer driver, boolean running) {
        if (!isAugerOut() || !running) {
            flag(POURING, false);
            return;
        }
        int slots = binSlots();
        int from = -1;
        for (int slot = slots - 1; slot >= 0 && from < 0; slot--) {
            from = car.bed().getItem(slot).isEmpty() ? -1 : slot;
        }
        Vec3 spout = spout();
        if (from < 0) {
            if (flag(POURING)) {
                tell(driver, "tank_empty");
            }
            flag(POURING, false);
            return;
        }
        SimpleContainer box = null;
        int room = 0;
        for (TrailerEntity trailer : level.getEntitiesOfClass(TrailerEntity.class, new AABB(spout, spout).inflate(6.0), trailer -> trailer.isAlive() && trailer.cargoRows() > 0 && trailer.canBeUsedBy(driver))) {
            Vec3 to = spout.subtract(trailer.position());
            double ahead = to.dot(trailer.forward());
            if (Math.abs(to.dot(trailer.right())) < trailer.trailerType().width / 2.0 + 0.5 && ahead < trailer.ahead() + 0.4 && ahead > -trailer.behind() - 0.4) {
                box = trailer.cargo();
                room = trailer.cargoRows() * 9;
                break;
            }
        }
        if (box == null) {
            for (CarEntity truck : level.getEntitiesOfClass(CarEntity.class, new AABB(spout, spout).inflate(5.0), truck -> truck != car && truck.isAlive() && truck.storageRows() > 0 && truck.canBeUsedBy(driver))) {
                if (Earthworks.over(truck, spout, 0.4)) {
                    box = truck.bed();
                    room = truck.storageRows() * 9;
                    break;
                }
            }
        }
        IItemHandler chest = box != null ? null : chestAt(level, spout, 5);
        if (box == null && chest == null) {
            nag(driver, "nothing_under");
            flag(POURING, false);
            return;
        }
        int pours = Math.round(stat(PartSlot.AUGER, "pours"));
        boolean went = false;
        for (int slot = from; slot >= 0 && pours > 0; slot--) {
            ItemStack stack = car.bed().getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack some = stack.copyWithCount(Math.min(pours, stack.getCount()));
            ItemStack left = box != null ? put(box, room, some) : ItemHandlerHelper.insertItemStacked(chest, some, false);
            int gone = some.getCount() - left.getCount();
            if (gone > 0) {
                stack.shrink(gone);
                pours -= gone;
                went = true;
            }
            if (!left.isEmpty()) {
                break;
            }
        }
        car.bed().setChanged();
        flag(POURING, went);
        if (!went) {
            nag(driver, "no_more_room");
            return;
        }
        CarAdvancements.award(driver, "unloaded");
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), spout.x, spout.y - 0.2, spout.z, 5, 0.12, 0.2, 0.12, 0.02);
        if (car.tickCount % 4 == 0) {
            level.playSound(null, spout.x, spout.y, spout.z, SoundEvents.SAND_FALL, SoundSource.NEUTRAL, 0.7F, 1.3F);
        }
    }

    /** What holds things right under {@code point}, looking {@code depth} blocks down. */
    @Nullable
    private static IItemHandler chestAt(net.minecraft.world.level.Level level, Vec3 point, int depth) {
        BlockPos top = BlockPos.containing(point);
        for (int down = 0; down < depth; down++) {
            IItemHandler chest = level.getCapability(Capabilities.ItemHandler.BLOCK, top.below(down), Direction.UP);
            if (chest != null) {
                return chest;
            }
        }
        return null;
    }

    // ---- the loader ----

    /** What's in its bucket. Server side. */
    public SimpleContainer bucket() {
        return bucket;
    }

    public void bucketChanged() {
        car.setMachineLoad(Earthworks.count(bucket), Earthworks.look(bucket));
    }

    private double lip() {
        com.reiko.cars.custom.FrameKind frame = car.frame();
        return -frame.farmEnd() / 16.0 + 0.3 + 0.35 * frame.farmScale();
    }

    private void loader(Soil soil, boolean running, double blocks) {
        ServerPlayer driver = (ServerPlayer) car.getControllingPassenger();
        if (flag(TIPPING)) {
            tipOut(soil.level(), driver);
            return;
        }
        if (!isFrontDown() || !running || car.tickCount < dug) {
            return;
        }
        int foot = Mth.floor(car.getY() + 0.05);
        int width = Math.round(stat(PartSlot.PLOW, "span"));
        Vec3 right = car.left().scale(-1.0);
        for (double ahead = lip() - 0.3; ahead <= lip() + 0.35; ahead += 0.6) {
            for (int i = 0; i < width * 2; i++) {
                Vec3 at = along(ahead).add(right.scale((i + 0.5) / 2.0 - width / 2.0));
                for (int high = 1; high >= 0; high--) {
                    BlockPos pos = BlockPos.containing(at.x, foot + high, at.z);
                    BlockState there = soil.level().getBlockState(pos);
                    if (!digs(there) || Earthworks.leaves(soil.level(), pos, there) && !there.is(Soil.BALES)) {
                        continue;
                    }
                    int room = BUCKET - Earthworks.count(bucket);
                    if (room <= 0) {
                        nag(driver, "bucket_full");
                        return;
                    }
                    List<ItemStack> took = there.is(Soil.BALES) ? soil.reap(pos).isEmpty() ? List.of() : List.of(new ItemStack(there.getBlock())) : List.of();
                    if (took.isEmpty()) {
                        if (there.is(Soil.BALES) || !Earthworks.allowed(soil.level(), driver, pos, there)) {
                            continue;
                        }
                        soil.level().levelEvent(2001, pos, Block.getId(there));
                        soil.level().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                        ItemStack dirt = new ItemStack(there.is(BlockTags.DIRT) && !there.is(Blocks.COARSE_DIRT) && !there.is(Blocks.MUD) || there.is(Blocks.FARMLAND) || there.is(Blocks.DIRT_PATH) ? Blocks.DIRT : there.getBlock());
                        took = dirt.isEmpty() || there.canBeReplaced() ? List.of() : List.of(dirt);
                    } else {
                        soil.level().playSound(null, pos, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 1.0F, 0.7F);
                    }
                    for (ItemStack stack : took) {
                        put(bucket, bucket.getContainerSize(), stack);
                    }
                    bucketChanged();
                    cutting();
                    dug = car.tickCount + 2;
                    car.setFuel(car.fuel() - CarsConfig.get(CarsConfig.MACHINE_DIG_FUEL) * 0.5);
                    CarAdvancements.award(driver, "loader");
                    return;
                }
            }
        }
    }

    /** Whether {@code block} is a bale, which goes on a loader's spears and not in its bucket. */
    public static boolean isBale(BlockState block) {
        return block.is(Soil.BALES);
    }

    /** What a loader gets under: loose earth, snow and the like, plants, and bales. */
    private static boolean digs(BlockState state) {
        return !state.isAir() && state.getFluidState().isEmpty() && (state.is(BlockTags.MINEABLE_WITH_SHOVEL) || state.is(Soil.BALES) || state.canBeReplaced()
                || state.is(com.reiko.cars.registry.ModBlocks.SWATH.get()));
    }

    private void tipOut(ServerLevel level, ServerPlayer driver) {
        if (car.isPlowDown() || bucket.isEmpty()) {
            flag(TIPPING, false);
            return;
        }
        if (car.tickCount % 2 != 0 || car.tickCount < tippedAt + TIPS) {
            return;
        }
        Vec3 lip = along(lip() - 0.2).add(0.0, 2.2 * car.frame().farmScale(), 0.0);
        int slot = bucket.getContainerSize() - 1;
        while (slot > 0 && bucket.getItem(slot).isEmpty()) {
            slot--;
        }
        ItemStack one = bucket.getItem(slot).copyWithCount(1);
        BlockState shown = one.getItem() instanceof BlockItem item ? item.getBlock().defaultBlockState() : Blocks.DIRT.defaultBlockState();
        boolean gone = false;
        for (TrailerEntity trailer : level.getEntitiesOfClass(TrailerEntity.class, new AABB(lip, lip).inflate(5.0), trailer -> trailer.isAlive() && trailer.cargoRows() > 0 && trailer.canBeUsedBy(driver) && trailer != car.trailer())) {
            Vec3 to = lip.subtract(trailer.position());
            if (Math.abs(to.dot(trailer.right())) < trailer.trailerType().width / 2.0 + 0.4 && Math.abs(to.dot(trailer.forward())) < trailer.behind() + 0.4) {
                gone = put(trailer.cargo(), trailer.cargoRows() * 9, one).isEmpty();
                break;
            }
        }
        for (CarEntity truck : gone ? List.<CarEntity>of() : level.getEntitiesOfClass(CarEntity.class, new AABB(lip, lip).inflate(5.0), truck -> truck != car && truck.isAlive() && truck.storageRows() > 0 && truck.canBeUsedBy(driver))) {
            if (Earthworks.over(truck, lip, 0.35)) {
                gone = put(truck.bed(), truck.storageRows() * 9, one).isEmpty();
                break;
            }
        }
        if (!gone) {
            IItemHandler chest = chestAt(level, lip, 4);
            gone = chest != null && ItemHandlerHelper.insertItemStacked(chest, one, false).isEmpty();
        }
        if (!gone) {
            BlockPos spot = Earthworks.heapSpot(level, BlockPos.containing(lip.x, car.getY(), lip.z), 2, pos -> true);
            if (spot == null || !Earthworks.place(level, driver, spot, one)) {
                Block.popResource(level, BlockPos.containing(lip.x, car.getY() + 0.5, lip.z), one);
            }
        }
        bucket.getItem(slot).shrink(1);
        bucketChanged();
        level.playSound(null, lip.x, lip.y - 1.0, lip.z, shown.getSoundType(level, car.blockPosition(), car).getPlaceSound(), SoundSource.BLOCKS, 0.8F, 0.8F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, shown), lip.x, lip.y - 0.4, lip.z, 8, 0.4, 0.2, 0.4, 0.02);
    }

    // ---- what it treads on ----

    /** Hard, narrow tires leave ruts in what's growing; wide soft ones don't, nor does a tractor that stands over the rows. */
    private void tread(Soil soil, double blocks) {
        if (blocks < 0.01 || !CarsConfig.get(CarsConfig.TRAMPLES) || stat(PartSlot.REAR_SUSPENSION, "stands") > 0.0F) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            float packs = stat(PartSlot.TIRES.get(i), "packs");
            if (packs <= 1.0F) {
                continue;
            }
            float[] hub = car.layout().hub(i);
            Vec3 at = car.position().add(car.left().scale(-hub[0] / 16.0)).add(car.forward().scale(-hub[2] / 16.0));
            BlockPos ground = Soil.ground(soil.level(), Mth.floor(at.x), Mth.floor(at.z), car.getY());
            if (ground == null || ground.equals(trodden[i])) {
                continue;
            }
            trodden[i] = ground;
            BlockState crop = soil.level().getBlockState(ground.above());
            if (soil.level().getBlockState(ground).is(Blocks.FARMLAND) && crop.getBlock() instanceof BushBlock && soil.level().random.nextFloat() < (packs - 1.0F) * 0.5F
                    && Earthworks.allowed(soil.level(), (ServerPlayer) car.getControllingPassenger(), ground.above(), crop)) {
                soil.level().destroyBlock(ground.above(), true, car);
            }
        }
    }

    /** What's gone from {@code build} stops, and spills what it had in it. */
    public void drop(Build build) {
        if (!build.has(PartSlot.BELLY)) {
            flag(DECK, false);
        }
        if (!build.has(PartSlot.AUGER)) {
            flag(AUGER, false);
            flag(POURING, false);
        }
        if (!build.has(PartSlot.GUIDANCE)) {
            flag(GUIDED, false);
        }
        if (!bucket.isEmpty() && !hasLoader()) {
            spill();
        }
    }

    /** What's in the bucket falls out. */
    public void spill() {
        for (ItemStack stack : bucket.removeAllItems()) {
            car.spawnAtLocation(stack, 0.6F);
        }
        bucketChanged();
    }

    // ---- what moves on it, on a client ----

    /** On the client: how fast it went a tick ago, how far it's rolled since a cleat last rang, and how far apart those come down, in blocks. */
    private double wasPace;
    private double rung;
    private static final double CLEATS = 0.55;

    public void clientTick() {
        if (!isFarm()) {
            return;
        }
        Implement tool = pulled(car);
        boolean lifted = tool != null && car.trailer().trailerType().isCarried();
        move(Leaf.Opens.HITCH, lifted ? tool.of(Leaf.Opens.IMPLEMENT, 1.0F) : 0.0F, 1.0F);
        move(Leaf.Opens.FRONT_TOOL, car.isPlowDown() ? 0.0F : 1.0F, hasLoader() ? 0.045F : 0.07F);
        move(Leaf.Opens.DECK, isDeckDown() ? 0.0F : 1.0F, 0.12F);
        move(Leaf.Opens.AUGER, isAugerOut() ? 1.0F : 0.0F, 0.03F);
        boolean running = car.isEngineRunning();
        flutter += 0.9F;
        float blown = !running ? 0.0F : 0.22F + 0.7F * (float) Math.min(1.0, car.enginePace()) + 0.12F * Mth.sin(flutter) * Mth.sin(flutter * 0.37F);
        int cap = Leaf.Opens.RAIN_CAP.ordinal();
        before[cap] = now[cap];
        now[cap] += (blown - now[cap]) * 0.5F;
        int reel = Leaf.Opens.REEL.ordinal();
        before[reel] = now[reel];
        if (hasLoader()) {
            // Its bucket: level as the arms go up, and then right over.
            int arms = Leaf.Opens.FRONT_TOOL.ordinal();
            tipped = Mth.approach(tipped, flag(TIPPING) ? 1.0F : 0.0F, 1.0F / TIPS);
            now[reel] = Leaf.ease(now[arms], 0.0F, 1.0F) * 0.85F + Leaf.ease(tipped, 0.0F, 1.0F) * 1.15F;
        }
        now[reel] += header() > 0 && car.isPlowDown() && running ? 1.0F / REEL : 0.0F;
        if (now[reel] > 1000.0F) {
            now[reel] -= 1000.0F;
            before[reel] -= 1000.0F;
        }
        seen = true;
        if (car.isRemoved()) {
            return;
        }
        double pace = car.displaySpeed();
        boolean working = isWorking() && Math.abs(pace) > 0.02;
        // A pulling stack throws its smoke straight up: a lot of it, when there's something to pull or it's getting going.
        if (running && stat(PartSlot.EXHAUST, "puff") > 0.0F && (working || pace - wasPace > 0.002)) {
            for (Vec3 local : car.exhaustStacks()) {
                Vec3 at = car.position().add(local.yRot(-car.getYRot() * Mth.DEG_TO_RAD));
                car.level().addParticle(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.1, at.z, 0.0, 0.16 + car.getRandom().nextDouble() * 0.08, 0.0);
                if (car.tickCount % 3 == 0) {
                    car.level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.2, at.z, 0.0, 0.07, 0.0);
                }
            }
        }
        wasPace = pace;
        // And iron wheels ring on anything harder than a field.
        if (stat(PartSlot.TIRE_RL, "clank") > 0.0F && car.onGround()) {
            rung += Math.abs(pace);
            if (rung > CLEATS) {
                rung %= CLEATS;
                boolean soft = car.getBlockStateOn().is(BlockTags.DIRT) || car.getBlockStateOn().is(Blocks.FARMLAND) || car.getBlockStateOn().is(BlockTags.SAND);
                car.level().playLocalSound(car.getX(), car.getY(), car.getZ(), soft ? SoundEvents.ROOTED_DIRT_STEP : SoundEvents.CHAIN_STEP, SoundSource.NEUTRAL, soft ? 0.3F : 0.5F,
                        0.6F + car.getRandom().nextFloat() * 0.15F, false);
            }
        }
    }

    private void move(Leaf.Opens what, float to, float by) {
        int i = what.ordinal();
        before[i] = seen ? now[i] : to;
        now[i] = seen ? Mth.approach(now[i], to, by) : to;
    }

    /** How far along each thing that moves on it is: see {@code FarmLeaves}. On the server, where it's headed. */
    public float of(Leaf.Opens what, float partialTick) {
        if (car.level().isClientSide && seen) {
            return Mth.lerp(partialTick, before[what.ordinal()], now[what.ordinal()]);
        }
        return switch (what) {
            case FRONT_TOOL -> car.isPlowDown() ? 0.0F : 1.0F;
            case DECK -> isDeckDown() ? 0.0F : 1.0F;
            case AUGER -> isAugerOut() ? 1.0F : 0.0F;
            default -> 0.0F;
        };
    }

    // ---- saved ----

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        if (!isFarm()) {
            return;
        }
        tag.putInt("Farm", car.farmFlags() & (DECK | AUGER | GUIDED));
        tag.put("Bucket", bucket.createTag(registries));
        tag.putDouble("Straw", straw);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        if (!isFarm()) {
            return;
        }
        car.setFarmFlags(tag.getInt("Farm"));
        bucket.fromTag(tag.getList("Bucket", Tag.TAG_COMPOUND), registries);
        straw = tag.getDouble("Straw");
        bucketChanged();
    }

    /** (The ready-made tractor pulls tools too, as well as it can.) */
    public static boolean isTractor(CarEntity car) {
        return car.carType() == CarType.FARM_TRACTOR || car.carType().isFarmFrame();
    }
}
