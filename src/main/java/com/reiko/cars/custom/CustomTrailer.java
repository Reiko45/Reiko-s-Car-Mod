package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModDataSerializers;
import com.reiko.cars.trailer.Livestock;
import com.reiko.cars.trailer.TrailerEntity;
import com.reiko.cars.trailer.TrailerType;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * A trailer somebody's building, or has built, by hand on a frame: its axles, deck, sides and the rest are parts, put on as a custom
 * car's are. What it carries comes from them (see {@link TrailerStats}): things, a tank of something, animals, or whatever drives up
 * its ramp. Unlike a finished trailer, it's as hard to pull as it is heavy.
 */
public final class CustomTrailer extends TrailerEntity implements Workpiece {
    private static final EntityDataAccessor<Build> DATA_BUILD = SynchedEntityData.defineId(CustomTrailer.class, ModDataSerializers.BUILD);
    /** What's on it, in kilograms, and how full it looks: 0 to 100. */
    private static final EntityDataAccessor<Integer> DATA_LOAD = SynchedEntityData.defineId(CustomTrailer.class, EntityDataSerializers.INT);
    /** What a farm tool's doing: see {@link com.reiko.cars.farm.Implement}. */
    private static final EntityDataAccessor<Integer> DATA_WORK = SynchedEntityData.defineId(CustomTrailer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_FULL = SynchedEntityData.defineId(CustomTrailer.class, EntityDataSerializers.BYTE);

    /** What a finished trailer weighs with something in it, which is what pulling one is worked out from. */
    private static final double ORDINARY = 3000.0;
    /** What's a lot to put on one, in kilograms. */
    private static final int HEAVY_LOAD = 5000;
    /** Pixels between one vehicle on the deck and the next. */
    private static final float GAP = 2.0F;
    /** How much wider than the deck a vehicle can be, in pixels: its sides stick out over the trailer's fenders. */
    private static final float OVERHANG = 12.5F;
    /** How many times what it bears it can be made to carry, badly. */
    private static final double MOST = 1.5;
    /** How far behind it the loading winch's rope reaches, in blocks. */
    private static final double ROPE = 10.0;

    // Worked out again whenever the build changes. (Not set here: the entity's own constructor asks for some of them first.)
    private Layout layout;
    private TrailerStats stats;
    private Build statsFor;

    /** Whether somebody's opened its gate. */
    private boolean gateOpen;
    /** Blocks it rolled in the last tick. Server side. */
    private double rolled;
    private int rattle;
    private boolean warned;
    private final Rust.Brushing brushing = new Rust.Brushing();
    private final com.reiko.cars.farm.Implement implement = new com.reiko.cars.farm.Implement(this);
    // On a client: how far it's swinging from side to side behind what's pulling it.
    private float sway;
    private float swayO;
    /** And how far up its jack is, 0 to 1. */
    private float jack;
    private float jackO;

    public CustomTrailer(EntityType<? extends TrailerEntity> entityType, Level level, TrailerType type) {
        super(entityType, level, type);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BUILD, Build.EMPTY);
        builder.define(DATA_LOAD, 0);
        builder.define(DATA_FULL, (byte) 0);
        builder.define(DATA_WORK, 0);
    }

    // ---- a farm tool's work ----

    /** What it does behind a tractor, if it's a frame for that. */
    public com.reiko.cars.farm.Implement implement() {
        return implement;
    }

    public int workFlags() {
        return entityData.get(DATA_WORK);
    }

    public void setWorkFlags(int flags) {
        entityData.set(DATA_WORK, flags);
    }

    /** Tells everyone how much is in its tank. */
    public void syncTank() {
        syncFluid();
    }

    @Override
    public Leaf.Openings openings() {
        return trailerType().isImplement() ? what -> implement.of(what, 1.0F) : Leaf.Openings.SHUT;
    }

    // ---- what's on it ----

    public TrailerFrame frame() {
        return TrailerFrame.of(trailerType(), build());
    }

    @Override
    public Build build() {
        return entityData.get(DATA_BUILD);
    }

    /** Puts {@code build} on the frame in place of what's there. Whatever it's no room for any more is spilled. */
    @Override
    public void setBuild(Build build) {
        entityData.set(DATA_BUILD, build);
        refreshDimensions();
        if (level().isClientSide) {
            return;
        }
        for (int slot = cargoRows() * 9; slot < cargo().getContainerSize(); slot++) {
            ItemStack spilled = cargo().removeItemNoUpdate(slot);
            if (!spilled.isEmpty()) {
                spawnAtLocation(spilled, 0.6F);
            }
        }
        sizeTank();
        weigh();
        if (trailerType().isImplement() && !build.has(PartSlot.TOOL)) {
            implement.spill(this);
        }
    }

    /** Makes its tank as big as the one that's on it. */
    private void sizeTank() {
        int room = tankBuckets() * 1000;
        tank().setCapacity(Math.max(1, room));
        if (tank().getFluidAmount() > room) {
            tank().setFluid(room == 0 ? FluidStack.EMPTY : tank().getFluid().copyWithAmount(room));
            syncFluid();
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (DATA_BUILD.equals(data)) {
            refreshDimensions();
        }
    }

    /** Where everything on it is. */
    @Override
    public Layout layout() {
        Build build = build();
        if (layout == null || layout.build != build) {
            layout = Layout.of(frame(), build);
        }
        return layout;
    }

    /** What it can do. */
    public TrailerStats stats() {
        Build build = build();
        if (stats == null || statsFor != build) {
            stats = new TrailerStats(frame(), build);
            statsFor = build;
        }
        return stats;
    }

    // ---- what a trailer is, from what's on it ----

    @Override
    public EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        return EntityDimensions.scalable(boxWidth(), stats().heightAt(0.0F));
    }

    @Override
    public double ahead() {
        return -frame().nose / 16.0;
    }

    @Override
    public double behind() {
        return frame().tail / 16.0;
    }

    @Override
    public double couplerForward() {
        return -frame().coupler / 16.0;
    }

    @Override
    public double wheelRadius() {
        return Math.max(1.0F, frame().wheel) / 16.0;
    }

    @Override
    public double across() {
        return frame().across();
    }

    @Override
    protected float boxWidth() {
        return (float) frame().box();
    }

    @Override
    protected double boxAt(int i) {
        return frame().partOffsets()[i];
    }

    @Override
    public double axleBack() {
        return frame().pivot(build()) / 16.0;
    }

    /** (A lowboy's neck and tail are higher than its bed, and what's built on the bed stops short of them.) */
    @Override
    protected float heightAt(double along) {
        TrailerFrame frame = frame();
        double z = -along * 16.0;
        return z < frame.front ? 1.45F : z > frame.back ? frame.sill / 16.0F : stats().heightAt((float) z);
    }

    @Override
    public int cargoRows() {
        return stats().rows;
    }

    @Override
    public int tankBuckets() {
        return stats().buckets;
    }

    @Override
    public boolean carriesLivestock() {
        return stats().pens > 0;
    }

    @Override
    public Livestock.Pens pens() {
        TrailerFrame frame = frame();
        float front = frame.deckFrom(0.6F);
        return new Livestock.Pens(Math.max(1, stats().pens), frame.back - front - 2.0, -front - 1.0, frame.floor, frame.width * 0.47, frame.ramp);
    }

    /** (The floor of one that's drawn isn't as high everywhere, nor as wide.) */
    @Override
    protected double[] penSpot(Livestock.Place place) {
        TrailerFrame frame = frame();
        float z = (float) -place.along();
        double most = frame.widthAt(z) * 0.47;
        return new double[] {place.along(), Mth.clamp(place.across(), -most, most), frame.floor(z - 5.0F, z + 5.0F, true)};
    }

    @Override
    public boolean carriesCars() {
        return stats().deck > 0.0F;
    }

    /** Anything there's still the length for, that's narrow enough, and not too tall for a closed body; and not more than half as much again as it bears. */
    @Override
    public boolean takes(CarEntity car) {
        TrailerStats stats = stats();
        TrailerFrame frame = frame();
        float used = 0.0F;
        for (CarEntity other : cars()) {
            used += other.length() * 16.0F + GAP;
        }
        return stats.deck > 0.0F && car != tractor() && !car.carType().isTractor() && car.trailer() == null && animals().isEmpty()
                && used + car.length() * 16.0F <= stats.deck + 4.0F && car.across() * 16.0F <= frame.width * 2.0F + OVERHANG
                && (!stats.shut || car.tall() * 16.0F <= frame.low(frame.back - stats.deck + used, frame.back)) && load() + car.mass() <= stats.payload * MOST;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return super.canAddPassenger(passenger) && (passenger instanceof CarEntity || cars().isEmpty());
    }

    /** One behind the other, the first aboard at the front. */
    @Override
    protected Vec3 carPosition(CarEntity car) {
        float z = carAt(car);
        float[] ends = under(car, z);
        return position().add(forward().scale(-z / 16.0)).add(0.0, (ends[0] + ends[1]) / 32.0, 0.0);
    }

    /** How far back the middle of {@code car} is. */
    private float carAt(CarEntity car) {
        float z = frame().deckFrom(0.85F);
        for (CarEntity other : cars()) {
            float length = other.length() * 16.0F;
            if (other == car) {
                return z + length / 2.0F;
            }
            z += length + GAP;
        }
        return z;
    }

    /** How high the deck is under {@code car}'s front wheels and its back ones, or as high as those have to be for it to clear what's between them. */
    private float[] under(CarEntity car, float z) {
        TrailerFrame frame = frame();
        float out = car.length() * 5.0F;
        float front = frame.floorAt(Math.max(frame.front, z - out));
        float back = frame.floorAt(Math.min(frame.back, z + out));
        float lift = 0.0F;
        for (int i = -4; i <= 4 && frame.design != null; i++) {
            lift = Math.max(lift, frame.floorAt(z + out * i / 4.0F) - Mth.lerp((i + 4) / 8.0F, front, back) - car.length() * 0.6F);
        }
        return new float[] {front + lift, back + lift};
    }

    /** It stands along the deck, however that slopes. */
    @Override
    protected float carPitch(CarEntity car) {
        float[] ends = under(car, carAt(car));
        return (float) Math.toDegrees(Math.atan2(ends[0] - ends[1], car.length() * 10.0F));
    }

    @Override
    public void loaded(CarEntity car, Player driver) {
        openRampFor(40);
        weigh();
        float left = stats().deck + 4.0F;
        for (CarEntity other : cars()) {
            left -= other.length() * 16.0F + GAP;
        }
        driver.displayClientMessage(isOverloaded() ? overloadedText()
                : Component.translatable("custom_trailer.reikocars.loaded", String.format(java.util.Locale.ROOT, "%.1f", Math.max(0.0F, left) / 16.0F)), true);
    }

    @Override
    public double hitchReach() {
        return stats().reach;
    }

    /** What's on it, in kilograms. */
    public int load() {
        return entityData.get(DATA_LOAD);
    }

    /** How full it looks, 0 to 1. */
    public float full() {
        return entityData.get(DATA_FULL) / 100.0F;
    }

    public boolean isOverloaded() {
        return load() > stats().payload;
    }

    private Component overloadedText() {
        TrailerStats stats = stats();
        return Component.translatable("custom_trailer.reikocars.overloaded", load(), Math.round(stats.payload),
                stats.weakestName());
    }

    @Override
    public double mass() {
        return stats().mass + load();
    }

    /** As hard as it's heavy; and more than it bears drags on its axles. */
    @Override
    public double pull() {
        if (!CarsConfig.get(CarsConfig.TRAILER_WEIGHT)) {
            return 1.0;
        }
        TrailerStats stats = stats();
        double over = isOverloaded() ? Math.pow(load() / Math.max(1.0, stats.payload), 1.5) : 1.0;
        double sleek = stats.shut ? 1.0 - 0.14 * frame().sleek() : 1.0; // (a flat front's a sail)
        return Mth.clamp((stats.mass + load()) / ORDINARY * over * sleek, 0.1, 2.4);
    }

    /** With brakes of its own it stops itself; without, it's the tractor's to stop. */
    @Override
    public double braking() {
        double own = Mth.clamp(stats().stop * condition().braking() * condition().grip(), 0.0, 1.0);
        return 1.0 - 0.55 * Math.min(1.0, pull()) * (1.0 - own);
    }

    @Override
    protected double strain() {
        TrailerStats stats = stats();
        return 0.8 + 0.6 * Math.min(2.0, load() / Math.max(1.0, stats.payload)) + (isOverloaded() ? 1.0 : 0.0) - 0.2 * stats.smooth;
    }

    @Override
    public boolean canBeTowed() {
        return super.canBeTowed() && stats().canRoll();
    }

    @Override
    public Component whyNotTowed() {
        List<BuildStats.Problem> problems = stats().problems;
        return problems.isEmpty() ? super.whyNotTowed() : problems.size() == 1 ? problems.getFirst().text()
                : Component.translatable("custom.reikocars.problem.and_more", problems.getFirst().text(), problems.size() - 1);
    }

    @Override
    public boolean hasPart(Part part) {
        Build build = build();
        return switch (part) {
            case TIRES -> TrailerAssembly.tires(build) > 0;
            case BRAKES -> build.has(PartSlot.TRAILER_BRAKES);
            default -> super.hasPart(part);
        };
    }

    @Override
    public int wheelCount() {
        return Math.max(1, TrailerAssembly.tires(build()));
    }

    /** (What it does says more than what it's built on.) */
    @Override
    protected Component getTypeName() {
        return trailerType().isImplement() || build().work().form().trailer() != null ? kindName() : super.getTypeName();
    }

    /** An empty frame's called what its item is; with anything on it, it's somebody's own trailer. */
    @Override
    public Component kindName() {
        return kindName(trailerType(), build());
    }

    /** What one on a frame of {@code type} with {@code build} on it is called. */
    public static Component kindName(TrailerType type, Build build) {
        CustomPart tool = type.isImplement() ? build.part(PartSlot.TOOL) : null;
        com.reiko.cars.chassis.TrailerDesign own = build.work().form().trailer();
        return tool != null ? tool.displayName() : own != null ? own.displayName() : Component.translatable((build.isEmpty() ? "item.reikocars." : "entity.reikocars.") + type.id());
    }

    @Override
    public double fullness() {
        return Math.min(1.0, load() / Math.max(1.0, Math.min(2000.0, stats().payload)));
    }

    /** Adds up what's on it. Server side. */
    private void weigh() {
        double load = 0.0;
        int used = 0;
        for (int slot = 0; slot < cargo().getContainerSize(); slot++) {
            ItemStack stack = cargo().getItem(slot);
            if (!stack.isEmpty()) {
                load += TrailerStats.SLOT_WEIGHT * stack.getCount() / stack.getMaxStackSize();
                used++;
            }
        }
        double full = cargoRows() > 0 ? used / (cargoRows() * 9.0) : 0.0;
        if (tankBuckets() > 0) {
            load += tank().getFluidAmount() / 1000.0 * TrailerStats.BUCKET_WEIGHT;
        }
        for (Entity passenger : getPassengers()) {
            load += passenger instanceof CarEntity car ? car.mass()
                    : Math.min(700.0, 440.0 * passenger.getBbWidth() * passenger.getBbWidth() * passenger.getBbHeight());
        }
        entityData.set(DATA_LOAD, (int) Math.round(load));
        entityData.set(DATA_FULL, (byte) (used == 0 ? 0 : Mth.clamp((int) Math.round(full * 100.0), 1, 100)));
        implement.showBales();
    }

    // ---- on the road ----

    @Override
    public void tick() {
        super.tick();
        boolean farm = trailerType().isImplement();
        if (level().isClientSide) {
            animate();
            if (farm) {
                implement.clientTick();
            }
            return;
        }
        if (farm) {
            if (!isPassenger() && implement.isDown()) {
                implement.unhitched();
            }
            implement.serverTick();
        }
        if (!isPassenger()) {
            rolled = 0.0;
            warned = false;
        }
        if (tickCount % 10 == 0) {
            weigh();
        }
        if (isMoving() && gateOpen) {
            gateOpen = false;
        }
        if (tickCount % 20 == 0) {
            CarEntity tractor = tractor();
            if (tractor != null && stats().power > 0.0) {
                generate(tractor);
            }
            if (tractor != null && rolled > 0.05) {
                if (isOverloaded() && !warned) {
                    warned = true;
                    tellDriver(overloadedText());
                    if (tractor.getControllingPassenger() instanceof ServerPlayer driver) {
                        com.reiko.cars.advancement.CarAdvancements.award(driver, "overloaded");
                    }
                }
                if (frame().test() != null && tractor.getControllingPassenger() instanceof ServerPlayer driver) {
                    if (!isOverloaded() && load() >= HEAVY_LOAD) {
                        com.reiko.cars.advancement.CarAdvancements.award(driver, "own_trailer_load");
                    }
                    if (frame().test().has(com.reiko.cars.chassis.TrailerTest.Fault.What.SWAYS)) {
                        com.reiko.cars.advancement.CarAdvancements.award(driver, "own_trailer_sways");
                    }
                }
                shakeLoose();
                spill();
            }
        }
    }

    /** Badly balanced, or carrying too much, it swings behind the tractor the faster it goes. */
    private void animate() {
        jackO = jack;
        jack = Mth.approach(jack, isPassenger() ? 1.0F : 0.0F, 0.12F);
        swayO = sway;
        double speed = isPassenger() ? position().subtract(xOld, yOld, zOld).horizontalDistance() : 0.0;
        double loose = Mth.clamp(0.25 - 1.2 * stats().steady + (isOverloaded() ? 0.6 : 0.0), 0.0, 1.0);
        float target = speed < 0.35 || speed > 8.0 ? 0.0F : (float) (loose * Math.min(1.0, (speed - 0.35) / 0.6) * 3.2 * Math.sin(tickCount * 0.32));
        sway += (target - sway) * 0.25F;
    }

    /** How far it's swung round its coupler, in degrees. Client side. */
    public float sway(float partialTick) {
        return Mth.lerp(partialTick, swayO, sway);
    }

    @Override
    protected float swing() {
        return sway;
    }

    public float jackUp(float partialTick) {
        return Mth.lerp(partialTick, jackO, jack);
    }

    /** Whether what's in it can be seen: it's open, and nothing's standing on it. */
    public boolean showsLoad() {
        CustomPart top = build().part(PartSlot.TRAILER_TOP);
        return !stats().shut && stats().buckets == 0 && !isVehicle() && (top == null || top.is("top_rack"));
    }

    @Override
    protected void wearFromTowing(double moved) {
        rolled = moved;
        super.wearFromTowing(moved);
        if (stats().spare && condition().tires() < 0.06F && hasPart(Part.TIRES)) {
            // The spare goes on in place of the worst of them.
            setBuild(build().without(PartSlot.TONGUE));
            setCondition(condition().with(Part.TIRES, 0.85F));
            Vec3 at = partPosition(PartSlot.TIRE_FR);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.7F, 0.9F);
            tellDriver(Component.translatable("custom_trailer.reikocars.spare_on"));
        }
    }

    /** Its generator tops up the battery of what's pulling it. */
    private void generate(CarEntity tractor) {
        double power = stats().power;
        if (tractor.isElectric()) {
            tractor.setFuel(Math.min(tractor.tankCapacity(), tractor.fuel() + tractor.tankCapacity() * 0.004 * power));
        } else if (tractor instanceof CustomCar car && car.build().has(PartSlot.BATTERY)) {
            car.setCharge(car.charge() + (float) (0.06 * power));
        }
    }

    /** Bolts that aren't done up work their way out, sooner on hard springs; and in the end what they hold comes off. */
    private void shakeLoose() {
        double chance = CarsConfig.get(CarsConfig.LOOSE_PARTS) * (1.4 - 0.8 * stats().smooth) * (isOverloaded() ? 2.0 : 1.0);
        PartSlot rattles = null;
        for (PartSlot slot : build().slots()) {
            float loose = build().get(slot).looseness();
            if (loose < 0.3F || !TrailerAssembly.falls(slot)) {
                continue;
            }
            rattles = slot;
            if (rattle > 0 && random.nextDouble() < chance * 0.05 * (loose - 0.2) * Math.min(1.5, rolled / 0.6)) {
                Component name = build().part(slot).displayName();
                TrailerAssembly.fallOff(this, slot, position().subtract(xo, yo, zo));
                tellDriver(Component.translatable("custom.reikocars.fell_off", name));
                return;
            }
        }
        if (rattle > 0) {
            rattle--;
        } else if (rattles != null && chance > 0.0) {
            rattle = 12;
            Vec3 at = partPosition(rattles);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_HIT, SoundSource.NEUTRAL, 1.0F, 0.6F);
            tellDriver(Component.translatable("custom.reikocars.rattling", frame().slotName(rattles)));
        }
    }

    /** Going fast over rough ground on hard springs, what isn't tied down may jump out of an open trailer. */
    private void spill() {
        CustomPart sides = build().part(PartSlot.SIDES);
        CustomPart top = build().part(PartSlot.TRAILER_TOP);
        if (!CarsConfig.get(CarsConfig.TRAILER_SPILLS) || stats().shut || rolled < 0.45 || top != null && !top.is("top_rack") || cargoRows() == 0) {
            return;
        }
        BlockState under = level().getBlockState(BlockPos.containing(getX(), getY() - 0.2, getZ()));
        double keep = sides == null ? 1.0 : sides.is("side_rail") ? 0.6 : sides.stat("heap") > 0.0F ? 0.1 : 0.25;
        double chance = (under.is(CarEntity.OFF_ROAD) ? 0.10 : 0.004) * keep * (1.1 - stats().smooth) * (build().has(PartSlot.TONGUE, "tongue_headboard") ? 0.6 : 1.0);
        if (random.nextDouble() >= chance) {
            return;
        }
        int from = random.nextInt(cargoRows() * 9);
        ItemStack lost = cargo().removeItem(from, 1 + random.nextInt(4));
        if (lost.isEmpty()) {
            return;
        }
        Component name = lost.getHoverName();
        Vec3 at = rear();
        ItemEntity item = new ItemEntity(level(), at.x, getY() + frame().floor / 16.0 + 0.5, at.z, lost);
        item.setDeltaMovement((random.nextDouble() - 0.5) * 0.3, 0.3, (random.nextDouble() - 0.5) * 0.3);
        level().addFreshEntity(item);
        tellDriver(Component.translatable("custom_trailer.reikocars.spilled", name));
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy() && trailerType().isImplement()) {
            implement.spill(this);
        }
        super.remove(reason);
    }

    /** (They did say, about the propane.) */
    @Override
    public void crash(double impact, boolean loud) {
        super.crash(impact, loud);
        if (impact > 0.7 && build().has(PartSlot.TONGUE, "tongue_propane") && level() instanceof ServerLevel server && random.nextFloat() < 0.5F) {
            Vec3 at = partPosition(PartSlot.TONGUE);
            setBuild(build().without(PartSlot.TONGUE));
            setCondition(condition().with(Part.BODY, Math.max(0.05F, condition().body() - 0.25F)));
            server.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.4, at.z, 6, 0.6, 0.4, 0.6, 0.0);
            server.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.4, at.z, 60, 0.4, 0.4, 0.4, 0.12);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 1.6F, 1.0F);
            tellDriver(Component.translatable("custom_trailer.reikocars.propane"));
        }
    }

    // ---- its gate, and the loading winch ----

    @Override
    protected boolean hasRamp() {
        return true;
    }

    @Override
    protected boolean rampDown(boolean parked) {
        return gateOpen && build().has(PartSlot.GATE);
    }

    /** Opens its gate, or shuts it. Server side. */
    public void swingGate(boolean open) {
        gateOpen = open;
        Vec3 at = rear();
        level().playSound(null, at.x, getY() + frame().floor / 16.0, at.z, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundSource.NEUTRAL, 0.9F, 0.7F);
    }

    /** Pulls the nearest thing behind it aboard, driver or no driver. Server side. */
    private void winchAboard(Player player) {
        if (!carriesCars()) {
            player.displayClientMessage(Component.translatable("custom_trailer.reikocars.winch_no_ramp"), true);
            return;
        }
        Vec3 rear = rear();
        CarEntity best = null;
        CarEntity wont = null;
        for (CarEntity car : level().getEntitiesOfClass(CarEntity.class, new AABB(rear, rear).inflate(ROPE, 3.0, ROPE),
                car -> car.isAlive() && !car.isPassenger() && car != tractor() && car.getControllingPassenger() == null && car.canBeUsedBy(player))) {
            Vec3 to = car.position().subtract(rear);
            if (to.dot(forward()) > 0.0 || to.horizontalDistance() > ROPE) {
                continue; // beside it, or in front
            }
            if (!takes(car)) {
                wont = car;
            } else if (best == null || car.distanceToSqr(rear) < best.distanceToSqr(rear)) {
                best = car;
            }
        }
        if (best == null) {
            player.displayClientMessage(wont != null ? Component.translatable("custom_trailer.reikocars.wont_fit", wont.getDisplayName())
                    : Component.translatable("custom_trailer.reikocars.winch_nothing"), true);
            return;
        }
        best.stopDead();
        best.startRiding(this, true);
        level().playSound(null, rear.x, rear.y + 0.8, rear.z, SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1.0F, 0.6F);
        level().playSound(null, getX(), getY() + 0.8, getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.8F, 0.6F);
        loaded(best, player);
    }

    /** Whether somebody's looking at its ramp, let down behind it: it's no longer where its shape says a gate is. */
    public boolean gazesAtRamp(Player player, double reach) {
        if (!deployed() || !build().has(PartSlot.GATE)) {
            return false;
        }
        TrailerFrame frame = frame();
        Vec3 from = PartPicker.toModel(this, player.getEyePosition());
        Vec3 way = PartPicker.turn(this, player.getLookAngle()).scale(reach * 16.0);
        return new AABB(-frame.widthAt(frame.back), 0.0, frame.tail, frame.widthAt(frame.back), frame.sill + 1.0, frame.tail + frame.ramp).clip(from, from.add(way)).isPresent();
    }

    /** What somebody's looking at on it: the nearest part in line, or null for its frame or nothing at all. */
    @Nullable
    private PartSlot pointedAt(Player player) {
        if (gazesAtRamp(player, player.blockInteractionRange() + 1.0)) {
            return PartSlot.GATE;
        }
        List<PartPicker.Hit> hits = PartPicker.along(this, layout(), player.getEyePosition(), player.getLookAngle(), player.blockInteractionRange() + 3.0);
        return hits.isEmpty() ? null : hits.getFirst().slot();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof BlueprintItem) {
            return BlueprintItem.useOn(this, player, hand);
        }
        if (CustomPartItem.of(held) != null || WrenchItem.isWrench(held) || held.getItem() instanceof DyeItem || held.getItem() instanceof WireBrushItem
                || held.getItem() instanceof com.reiko.cars.paint.SprayGunItem) {
            return InteractionResult.sidedSuccess(level().isClientSide); // the client says which part they're pointing at: see CustomCarActionPayload
        }
        return super.interact(player, hand);
    }

    @Override
    protected void use(Player player, InteractionHand hand, ItemStack held) {
        PartSlot at = pointedAt(player);
        TrailerStats stats = stats();
        if (at == PartSlot.TONGUE && stats.winch) {
            if (player instanceof ServerPlayer) {
                winchAboard(player);
            }
            return;
        }
        boolean animals = carriesLivestock() && (!animals().isEmpty() && (held.isEmpty() || held.is(Items.LEAD)) || !Livestock.ledBy(player).isEmpty());
        if (at == PartSlot.GATE && !animals && !stats.shut) {
            if (player instanceof ServerPlayer && !isMoving()) {
                swingGate(!gateOpen);
            }
            return;
        }
        if (stats.buckets > 0) {
            useTank(player, hand, held);
        } else if (player instanceof ServerPlayer server) {
            if (animals || carriesLivestock() && stats.rows == 0) {
                Livestock.interact(server, hand, this);
            } else if (stats.rows > 0) {
                if (stats.shut && !isMoving()) {
                    openRampFor(80);
                }
                Component title = getDisplayName();
                server.openMenu(new SimpleMenuProvider((id, inventory, p) -> CarEntity.chest(id, inventory, cargo(), stats.rows), title));
            } else {
                player.displayClientMessage(stats.canRoll() ? Component.translatable("custom_trailer.reikocars.nothing_on_it") : whyNotTowed(), true);
            }
        }
    }

    // ---- working on it, by the rules in TrailerAssembly ----

    @Override
    public PartPicker.Spot spot() {
        return PartPicker.Spot.of(this);
    }

    @Override
    public Vec3 middle() {
        return position().add(0.0, 0.7, 0.0);
    }

    @Override
    public Level workLevel() {
        return level();
    }

    @Override
    public boolean isGone() {
        return isRemoved();
    }

    @Override
    public boolean isInReach(Player player) {
        double reach = player.blockInteractionRange() + Math.max(Math.max(ahead(), behind()), couplerForward()) + 1.5;
        return player.distanceToSqr(this) <= reach * reach;
    }

    @Override
    @Nullable
    public Component mayNot(Player player) {
        return !canManage(player) ? Component.translatable("trailer.reikocars.not_yours", ownerName())
                : isMoving() ? Component.translatable("custom.reikocars.moving") : null;
    }

    @Override
    @Nullable
    public Component refusal(PartSlot slot, Fitted fitted) {
        return TrailerAssembly.refusal(frame(), build(), slot, fitted);
    }

    @Override
    @Nullable
    public PartSlot slotFor(CustomPart part, Vec3 from, Vec3 way) {
        return TrailerAssembly.slotFor(layout(), part, from, way);
    }

    /** (What holds up what's on it stays till that's off.) */
    @Override
    @Nullable
    public Component stuck(PartSlot slot) {
        boolean holds = slot == PartSlot.DECK || slot == PartSlot.SIDES || slot == PartSlot.GATE;
        if (holds && isVehicle() || slot == PartSlot.SIDES && shownFluid().getAmount() > 0) {
            return Component.translatable("custom_trailer.reikocars.unload_first");
        }
        return TrailerAssembly.stuck(frame(), build(), slot);
    }

    @Override
    public void settle(PartSlot slot, ItemStack stack) {
        TrailerAssembly.settle(this, slot, stack);
    }

    @Override
    public List<ItemStack> takeOff(PartSlot slot) {
        return TrailerAssembly.takeOff(this, slot);
    }

    @Override
    public int baseColor() {
        return color();
    }

    @Override
    public void setBaseColor(int color) {
        setColor(color);
    }

    @Override
    public List<BuildStats.Problem> problems() {
        return stats().problems;
    }

    @Override
    public Component workName() {
        return getDisplayName();
    }

    @Override
    public Component slotName(PartSlot slot) {
        return frame().slotName(slot);
    }

    @Override
    public void worked(Player player) {
        if (stats().canRoll() && player instanceof ServerPlayer builder) {
            com.reiko.cars.advancement.CarAdvancements.award(builder, "built_trailer");
            player.displayClientMessage(Component.translatable("custom_trailer.reikocars.ready"), true);
        }
    }

    // (Its frame never rusts, but wheels off a wreck may have.)

    @Override
    public int rust(@Nullable PartSlot slot) {
        Fitted fitted = slot == null ? null : build().get(slot);
        return fitted == null ? Rust.CLEAN : fitted.worstRust();
    }

    @Override
    public int rustLeft() {
        return build().rusty();
    }

    @Override
    @Nullable
    public Component hidden(@Nullable PartSlot slot) {
        return null;
    }

    @Override
    public boolean brush(@Nullable PartSlot slot, boolean atOnce) {
        if (slot == null || !atOnce && !brushing.stroke(slot)) {
            return false;
        }
        setBuild(build().with(slot, build().get(slot).scrubbed(atOnce ? Rust.CLEAN : rust(slot) - 1)));
        return true;
    }

    // ---- as an item, and saved ----

    @Override
    public ItemStack toItem() {
        ItemStack stack = super.toItem();
        dress(stack);
        return stack;
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = super.getPickResult();
        dress(stack);
        if (color() != trailerType().defaultColor) {
            Paint.put(stack, color());
        }
        return stack;
    }

    private void dress(ItemStack stack) {
        if (!build().isEmpty()) {
            stack.set(ModDataComponents.BUILD.get(), build());
        }
    }

    /** (What's on it first: its tank has to be there for what's in it.) */
    @Override
    public void setUpFrom(ItemStack stack, Player player) {
        setBuild(stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY));
        super.setUpFrom(stack, player);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        Build.CODEC.encodeStart(NbtOps.INSTANCE, build()).result().ifPresent(saved -> tag.put("Build", saved));
        tag.putBoolean("GateOpen", gateOpen);
        if (trailerType().isImplement()) {
            implement.save(tag);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Build")) {
            entityData.set(DATA_BUILD, Build.CODEC.parse(NbtOps.INSTANCE, tag.get("Build")).resultOrPartial().orElse(Build.EMPTY));
        }
        sizeTank();
        super.readAdditionalSaveData(tag);
        gateOpen = tag.getBoolean("GateOpen");
        if (trailerType().isImplement()) {
            implement.load(tag);
        }
        refreshDimensions();
        weigh();
    }
}
