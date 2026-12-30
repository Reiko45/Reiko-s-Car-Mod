package com.reiko.cars.workshop;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarFuel;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.climate.Coolant;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ServiceLeaves;
import com.reiko.cars.job.CarJobs;
import com.reiko.cars.offroad.TirePressure;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.repair.RepairBenchMenu;
import com.reiko.cars.repair.RepairJobs;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * What a truck does that's a workshop on wheels: its {@link Crane}, its lockers and parts drawers, the bench that folds down off its
 * tail, its compressor and welder, the fuel and the oil it brings, and its floodlights. It does all of it parked, for whatever's broken
 * down near it. Every custom car has one of these; with none of the parts on it, it does nothing.
 */
public final class Workshop {
    // What clients are told: what's open and what's running, then what's in its tank, and how much, in quarters of a bucket.
    private static final int PROPPED = 1;
    private static final int LOOKING = 2;
    private static final int BENCH_DOWN = 4;
    private static final int RUNNING = 8;
    private static final int LIT = 16;
    private static final int KIND_AT = 8;
    private static final int AMOUNT_AT = 10;
    private static final int QUARTER = 250;

    /** How often a compressor gives tires another burst, in ticks, and how much air's in one. */
    private static final int BURSTS = 4;
    private static final float BURST = 0.05F;
    /** What starting somebody else's car puts in its battery, and what's in a boost for an electric one, in buckets' worth. */
    private static final float JUMP = 0.5F;
    private static final double BOOST = 2.0;
    /** The most sooner that everything near by together gets servicing done, as a share. */
    private static final float HANDIEST = 0.45F;
    /** What one job with the welder burns, in buckets. */
    static final double WELD = 0.04;

    private final CustomCar car;
    public final Crane crane;
    /** Repairs with its welder: whose, for how much. */
    public final RoadsideRepairs repairs;
    private final FluidTank tank = new FluidTank(0, CarFuel::isFuel) {
        @Override
        protected void onContentsChanged() {
            tellTank();
        }
    };
    /** Whether its compressor's still filling tires. */
    private boolean pumping;

    // How far open each thing is, now and a tick ago, on a client.
    private final float[] now = new float[Opens.values().length];
    private final float[] before = new float[Opens.values().length];
    private boolean shown;
    private float spinning;
    private Help help = Help.NONE;
    private int helpFrom = -100;

    /** What working near a truck like this is worth: how many bolts more each turn of a wrench does, and how much sooner servicing's done. */
    public record Help(int bolts, float sooner) {
        public static final Help NONE = new Help(0, 0.0F);
    }

    public Workshop(CustomCar car) {
        this.car = car;
        this.crane = new Crane(car);
        this.repairs = new RoadsideRepairs(car);
    }

    // ---------------------------------------------------------------- what it's doing

    private boolean is(int what) {
        return (car.shopState() & what) != 0;
    }

    private void set(int what, boolean on) {
        int state = on ? car.shopState() | what : car.shopState() & ~what;
        if (state != car.shopState()) {
            car.setShopState(state);
        }
    }

    private float stat(PartSlot slot, String stat) {
        CustomPart part = car.build().part(slot);
        return part == null ? 0.0F : part.stat(stat);
    }

    /** Whether it's got a body with lockers for the rest of it. */
    public boolean isShop() {
        return stat(PartSlot.REAR_BODY, "shop") > 0.0F;
    }

    /** Whether its lockers are open: propped, or for somebody who's looking for something. */
    public boolean isOpen() {
        return is(PROPPED | LOOKING);
    }

    public boolean isBenchDown() {
        return is(BENCH_DOWN);
    }

    /** Whether its compressor's running. */
    public boolean isRunning() {
        return is(RUNNING);
    }

    public boolean isLit() {
        return is(LIT);
    }

    /** How many turns more a wrench gets out of its air, with it running. */
    public int blows() {
        return isRunning() ? (int) stat(PartSlot.SHOP_POWER, "blows") : 0;
    }

    public boolean welds() {
        return stat(PartSlot.SHOP_POWER, "welds") > 0.0F;
    }

    private boolean hasAir() {
        return stat(PartSlot.SHOP_POWER, "blows") > 0.0F;
    }

    /** How many millibuckets of fuel its tank for that holds. */
    public int carries() {
        return (int) stat(PartSlot.FLUIDS, "carries") * 1000;
    }

    public boolean lubes() {
        return stat(PartSlot.FLUIDS, "lube") > 0.0F;
    }

    /** What's in that tank, on the server. */
    public FluidTank tank() {
        return tank;
    }

    /** Which fuel it's carrying, and how many millibuckets, near enough: for clients. */
    @Nullable
    public FuelType carrying() {
        int kind = car.shopState() >>> KIND_AT & 3;
        return kind == 0 ? null : kind == 1 ? FuelType.GASOLINE : FuelType.DIESEL;
    }

    public int carried() {
        return (car.shopState() >>> AMOUNT_AT & 255) * QUARTER;
    }

    private void tellTank() {
        FuelType kind = FuelType.of(tank.getFluid());
        int state = car.shopState() & (1 << KIND_AT) - 1;
        if (kind != null) {
            state |= (kind == FuelType.DIESEL ? 2 : 1) << KIND_AT | Math.min(255, Mth.positiveCeilDiv(tank.getFluidAmount(), QUARTER)) << AMOUNT_AT;
        }
        car.setShopState(state);
    }

    // ---------------------------------------------------------------- what's near it

    /** How far off it's any use, in blocks. */
    public static double reach() {
        return CarsConfig.get(CarsConfig.WORKSHOP_REACH);
    }

    private static double away(CarEntity one, CarEntity other) {
        AABB a = one.getBoundingBox();
        AABB b = other.getBoundingBox();
        return Math.sqrt(Mth.square(Math.max(0.0, Math.max(a.minX - b.maxX, b.minX - a.maxX))) + Mth.square(Math.max(0.0, Math.max(a.minY - b.maxY, b.minY - a.maxY)))
                + Mth.square(Math.max(0.0, Math.max(a.minZ - b.maxZ, b.minZ - a.maxZ))));
    }

    /** The trucks like this that are parked near enough to {@code car} to be of use to it; itself, if it's one. */
    public static List<CustomCar> near(CarEntity car) {
        double reach = reach();
        return car.level().getEntitiesOfClass(CustomCar.class, car.getBoundingBox().inflate(reach), truck -> truck.workshop().isShop() && !truck.isMoving() && away(truck, car) <= reach);
    }

    /** What there is near {@code car} to work on it with. */
    public static Help helpFor(CarEntity car) {
        if (car instanceof CustomCar custom) {
            return custom.workshop().help();
        }
        return workOut(car);
    }

    private Help help() {
        if (Math.abs(car.tickCount - helpFrom) >= 10) { // (it's asked for this every frame somebody's busy with it)
            helpFrom = car.tickCount;
            help = workOut(car);
        }
        return help;
    }

    private static Help workOut(CarEntity car) {
        int bolts = 0;
        float sooner = 0.0F;
        for (CustomCar truck : near(car)) {
            Workshop shop = truck.workshop();
            bolts = Math.max(bolts, shop.blows());
            sooner = Math.max(sooner, shop.stat(PartSlot.PARTS_DRAWERS, "handy") + (shop.isBenchDown() ? shop.stat(PartSlot.WORKBENCH, "handy") : 0.0F)
                    + (shop.isRunning() ? shop.stat(PartSlot.SHOP_POWER, "handy") : 0.0F));
        }
        return bolts == 0 && sooner == 0.0F ? Help.NONE : new Help(bolts, Math.min(HANDIEST, sooner));
    }

    /** Whichever {@code wanted} car's nearest: the one on its hook before any other, and itself last of all. */
    @Nullable
    private CarEntity customer(Predicate<CarEntity> wanted) {
        CarEntity hung = crane.car();
        if (hung != null && wanted.test(hung)) {
            return hung;
        }
        double reach = reach();
        return car.level().getEntitiesOfClass(CarEntity.class, car.getBoundingBox().inflate(reach), found -> away(car, found) <= reach && wanted.test(found)).stream()
                .min(Comparator.comparing((CarEntity found) -> found == car).thenComparingDouble(found -> found.distanceToSqr(car))).orElse(null);
    }

    // ---------------------------------------------------------------- somebody does something with it, on the server

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static Component line(String key, Object... with) {
        return Component.translatable("workshop.reikocars." + key, with);
    }

    private void noise(PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    /** Whether it's standing where it could stay a while; tells them if it isn't. */
    boolean mayStop(Player player) {
        boolean parked = !car.isMoving() && !car.isPassenger() && !car.isOnDyno() && !car.isOnLift();
        if (!parked) {
            say(player, Component.translatable("home.reikocars.park_first"));
        }
        return parked;
    }

    private boolean isBlocked(float[] at) {
        BlockPos pos = BlockPos.containing(PartPicker.toWorld(car, at));
        return !car.level().getBlockState(pos).getCollisionShape(car.level(), pos).isEmpty();
    }

    /** Somebody's hand on what's in {@code slot}, or on it while they're sneaking, for the {@code other} thing it does. They may use the truck. */
    public void use(ServerPlayer player, PartSlot slot, boolean other) {
        switch (slot) {
            case REAR_BODY -> {
                if (other) {
                    set(PROPPED, !is(PROPPED));
                    noise(slot, is(PROPPED) ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, 0.7F, 1.0F);
                } else {
                    car.openStorage(player);
                }
            }
            case PARTS_DRAWERS -> car.openStorage(player);
            case WORKBENCH -> {
                if (other || !isBenchDown()) {
                    fold(player, !isBenchDown());
                } else {
                    com.reiko.cars.custom.PartsBenchMenu.open(player, car);
                }
            }
            case SHOP_POWER -> power(player, other);
            case FLUIDS -> {
                if (lubes() && (other || carries() == 0)) {
                    lube(player);
                } else if (carries() > 0) {
                    fuel(player);
                }
            }
            case WORK_LIGHT -> light(player, !isLit());
            case CRANE -> crane.use(player, other);
            default -> {
            }
        }
    }

    /** Somebody's looking for something in it: every door's open for as long as they are. */
    public void look() {
        if (!is(LOOKING)) {
            set(LOOKING, true);
            noise(PartSlot.REAR_BODY, SoundEvents.IRON_TRAPDOOR_OPEN, 0.5F, 1.2F);
        }
    }

    private boolean isLookedIn() {
        for (Player player : car.level().players()) {
            if (player.distanceToSqr(car) < 400.0 && (player.containerMenu instanceof DrawersMenu drawers && drawers.truck() == car
                    || player.containerMenu instanceof ChestMenu chest && chest.getContainer() == car.bed())) {
                return true;
            }
        }
        return false;
    }

    /** Folds the bench down off its tail, or up again. */
    public boolean fold(ServerPlayer player, boolean down) {
        if (!car.build().has(PartSlot.WORKBENCH) || down == isBenchDown()) {
            return false;
        }
        if (down) {
            if (!mayStop(player)) {
                return false;
            }
            float[] at = car.layout().middle(PartSlot.WORKBENCH, car.build().part(PartSlot.WORKBENCH));
            if (at != null && isBlocked(new float[] {at[0], at[1], at[2] + 7.0F})) {
                say(player, line("bench.no_room"));
                return false;
            }
        }
        set(BENCH_DOWN, down);
        noise(PartSlot.WORKBENCH, down ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE, 0.9F, 0.8F);
        noise(PartSlot.WORKBENCH, SoundEvents.CHAIN_PLACE, 0.6F, 1.2F);
        return true;
    }

    /** Its floodlights go on, or off. */
    public boolean light(@Nullable ServerPlayer player, boolean on) {
        if (!car.build().has(PartSlot.WORK_LIGHT) || on == isLit()) {
            return false;
        }
        boolean mast = stat(PartSlot.WORK_LIGHT, "mast") > 0.0F;
        if (on && player != null && (mast && !mayStop(player) || !hasCurrent(player))) {
            return false;
        }
        set(LIT, on);
        noise(PartSlot.WORK_LIGHT, SoundEvents.LEVER_CLICK, 0.6F, on ? 1.1F : 0.8F);
        if (mast) {
            noise(PartSlot.WORK_LIGHT, on ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT, 0.4F, 1.3F);
        }
        if (on && player != null && car.level().isNight()) {
            CarAdvancements.award(player, "night_shift");
        }
        return true;
    }

    private boolean hasCurrent(ServerPlayer player) {
        if (!car.hasCurrent()) {
            say(player, line("no_current"));
            return false;
        }
        return true;
    }

    // ---- air and sparks ----

    /**
     * One that only pumps starts and stops. One that only welds gets on with it, or with somebody sneaking starts a car near by. One that
     * does both has to be started first, and stops for somebody sneaking if there's nothing near that wants a start.
     */
    private void power(ServerPlayer player, boolean other) {
        if (!hasAir()) {
            if (other) {
                jump(player);
            } else if (mayRun(player)) {
                RepairBenchMenu.open(player, repairs);
            }
        } else if (!isRunning() && !(other && welds() && flat() != null)) {
            run(player, true);
        } else if (!welds()) {
            run(player, false);
        } else if (other) {
            if (flat() != null) {
                jump(player);
            } else {
                run(player, false);
            }
        } else if (mayRun(player)) {
            RepairBenchMenu.open(player, repairs);
        }
    }

    private boolean mayRun(ServerPlayer player) {
        if (!mayStop(player)) {
            return false;
        }
        if (!car.hasFuel()) {
            say(player, line("no_fuel"));
            return false;
        }
        return true;
    }

    /** Starts its compressor, or stops it. */
    public boolean run(ServerPlayer player, boolean on) {
        if (!hasAir() || on == isRunning() || on && !mayRun(player)) {
            return false;
        }
        set(RUNNING, on);
        pumping = on;
        noise(PartSlot.SHOP_POWER, on ? ModSounds.SHOP_START.get() : ModSounds.AIR_OUT.get(), 0.8F, on ? 1.0F : 1.2F);
        if (on) {
            say(player, line("air", blows() + 1));
        }
        return true;
    }

    /** Takes that many buckets' worth out of the truck's own tank. */
    void burn(double buckets) {
        car.setFuel(Math.max(0.0, car.fuel() - buckets * car.fuelType().bucketEnergy));
    }

    /** Whichever car near by wants a start. */
    @Nullable
    private CarEntity flat() {
        return customer(found -> found != car && (found.isElectric() ? found.fuelFraction() < 0.05F
                : found instanceof CustomCar custom && custom.build().has(PartSlot.BATTERY) && !custom.hasCurrent()));
    }

    /** Puts something in the battery of the nearest car that wants it. */
    public boolean jump(ServerPlayer player) {
        if (!mayRun(player)) {
            return false;
        }
        CarEntity flat = flat();
        if (flat == null) {
            say(player, line("nothing_flat"));
            return false;
        }
        if (flat.isElectric()) {
            flat.addFuel(FuelType.ELECTRIC, BOOST * FuelType.ELECTRIC.bucketEnergy);
            burn(BOOST * 0.5);
        } else {
            ((CustomCar) flat).setCharge(JUMP);
            burn(WELD * 2.0);
        }
        noise(PartSlot.SHOP_POWER, SoundEvents.TRIDENT_THUNDER.value(), 0.12F, 2.0F);
        flat.playSound(ModSounds.REPAIR.get(), 0.6F, 1.3F);
        spark(flat.position().add(0.0, flat.tall() * 0.6, 0.0), 14);
        say(player, line("jumped", flat.getDisplayName()));
        CarAdvancements.award(player, "roadside_start");
        paid(player, flat, 1);
        return true;
    }

    void spark(Vec3 at, int many) {
        if (car.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, many, 0.4, 0.25, 0.4, 0.15);
        }
    }

    /** Work on somebody else's car is work as a mechanic. */
    private static void paid(ServerPlayer player, CarEntity on, int parts) {
        if (on.owner() != null && !on.isOwner(player)) {
            CarJobs.work(player, CarJobs.REPAIR_PART, parts);
        }
    }

    /** One more burst of air for whatever near it has soft tires, or too hard ones; false once nothing does. */
    private boolean pump() {
        boolean any = false;
        boolean quick = blows() > 1;
        for (CarEntity found : car.level().getEntitiesOfClass(CarEntity.class, car.getBoundingBox().inflate(reach()), found -> TirePressure.has(found) && away(car, found) <= reach())) {
            float wants = TirePressure.RIGHT - found.tirePressure();
            if (Math.abs(wants) > 0.001F) {
                any = true;
                found.setTirePressure(quick || Math.abs(wants) <= BURST ? TirePressure.RIGHT : found.tirePressure() + Math.copySign(BURST, wants));
            }
        }
        return any;
    }

    // ---- fuel and oil ----

    /** With a bucket or a can: in or out of that. With nothing, it fills up whatever's nearest that runs on it. */
    private void fuel(ServerPlayer player) {
        if (!player.getMainHandItem().isEmpty()) {
            if (FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, tank)) {
                say(player, level());
            } else {
                say(player, line(tank.isEmpty() ? "tank_empty" : "wont_pour"));
            }
            return;
        }
        if (tank.isEmpty()) {
            say(player, line("tank_empty"));
            return;
        }
        if (mayStop(player)) {
            fillNearest(player);
        }
    }

    /** "Diesel: 14 of 24 buckets". */
    public Component level() {
        FuelType kind = carrying();
        return kind == null ? line("tank_empty") : line("tank", kind.displayName(), buckets(carried()), carries() / 1000);
    }

    private static String buckets(int millibuckets) {
        return millibuckets % 1000 == 0 ? String.valueOf(millibuckets / 1000) : String.format(java.util.Locale.ROOT, "%.1f", millibuckets / 1000.0);
    }

    public boolean fillNearest(ServerPlayer player) {
        FluidStack fuel = tank.getFluid();
        FuelType kind = FuelType.of(fuel);
        CarEntity thirsty = kind == null ? null : customer(found -> found.takesFuel(kind) && CarFuel.millibucketsThatFit(fuel, found.fuelRoom(kind)) >= 50);
        if (thirsty == null) {
            say(player, line("nothing_thirsty", kind == null ? Component.empty() : kind.displayName()));
            return false;
        }
        boolean dry = !thirsty.hasFuel();
        int poured = Math.min(tank.getFluidAmount(), CarFuel.millibucketsThatFit(fuel, thirsty.fuelRoom(kind)));
        thirsty.addFuel(kind, CarFuel.energyOf(fuel, poured));
        tank.drain(poured, FluidAction.EXECUTE);
        noise(PartSlot.FLUIDS, ModSounds.SHOP_PUMP.get(), 0.8F, 1.0F);
        say(player, line("filled", thirsty.getDisplayName(), buckets(poured), kind.displayName(), Math.round(thirsty.fuelFraction(kind) * 100.0F)));
        if (thirsty != car) {
            paid(player, thirsty, 1);
            if (dry) {
                CarAdvancements.award(player, "fuel_call");
            }
        }
        return true;
    }

    /** Whether there's anything a lube reel does for {@code found}: old oil, or not enough in its radiator. */
    private static boolean wantsLube(CarEntity found) {
        return found.hasPart(Part.OIL) && found.condition().oil() < 0.9F || wantsWater(found);
    }

    private static boolean wantsWater(CarEntity found) {
        return found instanceof CustomCar custom && Coolant.isUsedBy(custom) && custom.coolant() < 0.95F;
    }

    /** Changes the oil of the nearest car that wants it, with what's in the drawers or in their pockets, and tops up its water. */
    public boolean lube(ServerPlayer player) {
        if (!mayStop(player)) {
            return false;
        }
        CarEntity found = customer(Workshop::wantsLube);
        if (found == null) {
            say(player, line("nothing_dry"));
            return false;
        }
        boolean water = wantsWater(found);
        if (water) {
            ((CustomCar) found).setCoolant(1.0F, Coolant.MIXED);
        }
        int needs = found.condition().oil() < 0.9F ? RepairJobs.needed(Part.OIL, found) : 0;
        if (needs > 0 && repairs.count(Part.OIL) + com.reiko.cars.repair.RepairService.carried(player, Part.OIL) < needs) {
            say(player, line("no_oil", needs));
            if (!water) {
                return false;
            }
            needs = 0;
        } else if (needs > 0) {
            int left = needs - repairs.take(Part.OIL, needs);
            for (ItemStack stack : player.getInventory().items) {
                if (left > 0 && RepairJobs.partFor(stack) == Part.OIL) {
                    int used = Math.min(left, stack.getCount());
                    stack.shrink(used);
                    left -= used;
                }
            }
            found.setCondition(RepairJobs.fit(Part.OIL, found, found.condition(), needs));
            say(player, line(water ? "oil_and_water" : "oil", found.getDisplayName()));
        } else {
            say(player, line("water", found.getDisplayName()));
        }
        noise(PartSlot.FLUIDS, ModSounds.SHOP_REEL.get(), 0.8F, 1.0F);
        found.playSound(ModSounds.OIL_POUR.get(), 0.7F, 1.0F);
        if (found != car) {
            paid(player, found, Math.max(1, needs));
        }
        return true;
    }

    // ---- what's in the drawers ----

    /** Puts {@code stack} in its storage, and what doesn't go in on the ground. */
    public void stash(ItemStack stack) {
        ItemStack left = Drawers.put(car.bed(), car.storageRows() * 9, stack);
        if (!left.isEmpty()) {
            car.spawnAtLocation(left, 0.6F);
        }
    }

    // ---------------------------------------------------------------- as time goes by

    /** On the server, a tick in which it's gone {@code blocks}. */
    public void tick(double blocks) {
        if (blocks > 0.05 || car.isPassenger()) { // off it goes, with whatever was out
            packUp();
        }
        if (is(LOOKING) && car.tickCount % 5 == 0 && !isLookedIn()) {
            set(LOOKING, false);
            noise(PartSlot.REAR_BODY, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.5F, 1.2F);
        }
        if (isRunning()) {
            if (car.tickCount % 20 == 0) {
                burn(stat(PartSlot.SHOP_POWER, "burns"));
                if (!car.hasFuel()) {
                    set(RUNNING, false);
                    pumping = false;
                    noise(PartSlot.SHOP_POWER, SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.4F, 0.7F);
                }
            }
            if (pumping && car.tickCount % BURSTS == 0) {
                pumping = pump();
                if (pumping) {
                    noise(PartSlot.SHOP_POWER, ModSounds.PUMP_UP.get(), 0.5F, 1.0F);
                }
            }
        }
        if (isLit() && car.tickCount % 20 == 0 && !car.draw(stat(PartSlot.WORK_LIGHT, "current") * 20.0)) {
            light(null, false);
        }
        crane.tick();
    }

    /** Folds away what can't be out on the road; the lights behind the cab may stay on. */
    private void packUp() {
        boolean mast = isLit() && stat(PartSlot.WORK_LIGHT, "mast") > 0.0F;
        if (is(PROPPED | BENCH_DOWN | RUNNING) || mast || crane.isOut()) {
            set(PROPPED | BENCH_DOWN | RUNNING | (mast ? LIT : 0), false);
            pumping = false;
            crane.stow();
            noise(PartSlot.REAR_BODY, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.8F, 0.8F);
            if (car.getControllingPassenger() instanceof ServerPlayer driver) {
                say(driver, Component.translatable("home.reikocars.packed_up"));
            }
        }
    }

    /** Something's gone on the truck, or come off it: what's no longer there isn't out. */
    public void fit() {
        if (!isShop()) {
            set(PROPPED | LOOKING, false);
        }
        if (!car.build().has(PartSlot.WORKBENCH)) {
            set(BENCH_DOWN, false);
        }
        if (!hasAir()) {
            set(RUNNING, false);
        }
        if (!car.build().has(PartSlot.WORK_LIGHT)) {
            set(LIT, false);
        }
        if (tank.getCapacity() != carries()) {
            tank.setCapacity(carries());
            if (tank.getFluidAmount() > carries()) { // (the rest goes with the tank it was in)
                tank.drain(tank.getFluidAmount() - carries(), FluidAction.EXECUTE);
            }
        }
        crane.fit();
    }

    public void spill() {
        crane.spill();
    }

    // ---- on a client ----

    private boolean isOut(Opens what) {
        return switch (what) {
            case LOCKERS -> isOpen();
            case PULLS -> is(LOOKING);
            case BENCH -> isBenchDown();
            case MAST -> isLit();
            default -> false;
        };
    }

    public void clientTick() {
        for (Opens what : new Opens[] {Opens.LOCKERS, Opens.PULLS, Opens.BENCH, Opens.MAST}) {
            int i = what.ordinal();
            float to = isOut(what) ? 1.0F : 0.0F;
            before[i] = now[i];
            now[i] = Mth.approach(now[i], to, what == Opens.MAST ? 0.022F : what == Opens.BENCH ? 0.05F : 0.08F);
            if (!shown) {
                now[i] = before[i] = to;
            }
        }
        shown = true;
        int spin = Opens.SPIN.ordinal();
        spinning = Mth.approach(spinning, isRunning() ? 0.17F : 0.0F, 0.004F);
        before[spin] = now[spin];
        now[spin] += spinning;
        if (now[spin] > 64.0F) {
            now[spin] -= 64.0F;
            before[spin] -= 64.0F;
        }
        if (isRunning() && car.tickCount % 5 == 0) {
            Vec3 at = car.partPosition(PartSlot.SHOP_POWER);
            car.level().addParticle(ParticleTypes.SMOKE, at.x, at.y + 0.5, at.z, 0.0, 0.05, 0.0);
        }
        crane.clientTick();
    }

    /** How far open {@code what} is: what's shown of it, on a client; on the server, where it's going. */
    public float of(Opens what, float partialTick) {
        return switch (what) {
            case CRANE_TURN, CRANE_LIFT, CRANE_ELBOW, CRANE_REACH, CRANE_LEGS -> crane.of(what, partialTick);
            default -> car.level().isClientSide ? Mth.lerp(partialTick, before[what.ordinal()], now[what.ordinal()]) : isOut(what) ? 1.0F : 0.0F;
        };
    }

    /** Whether there's something out over the side of it, or behind. */
    public boolean isSpreadOut() {
        return isOpen() || isBenchDown() || isLit() || crane.isShowing();
    }

    // ---- its light ----

    /** Where its floodlights light the ground, in the world, and how bright: behind it and to both sides; nowhere with them off. */
    public List<Vec3> glares() {
        float far = isLit() ? stat(PartSlot.WORK_LIGHT, "glares") * 16.0F : 0.0F;
        Vector3f lamps = far <= 0.0F ? null : ServiceLeaves.lamps(car.layout(), what -> what == Opens.MAST ? 1.0F : 0.0F);
        if (lamps == null) {
            return List.of();
        }
        float out = far * 0.62F;
        PartPicker.Spot spot = car.spot();
        return List.of(spot.toWorld(new float[] {0.0F, 14.0F, car.frame().tail + out * 0.55F}), spot.toWorld(new float[] {-car.frame().width - out * 0.6F, 14.0F, lamps.z + 14.0F}),
                spot.toWorld(new float[] {car.frame().width + out * 0.6F, 14.0F, lamps.z + 14.0F}));
    }

    // ---------------------------------------------------------------- saved

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        int doing = car.shopState() & (PROPPED | BENCH_DOWN | RUNNING | LIT);
        if (doing != 0) {
            tag.putInt("Doing", doing);
        }
        if (!tank.isEmpty()) {
            tag.put("Tank", tank.writeToNBT(car.registryAccess(), new CompoundTag()));
        }
        CompoundTag hanging = crane.save();
        if (!hanging.isEmpty()) {
            tag.put("Crane", hanging);
        }
        repairs.save(tag);
        return tag;
    }

    public void load(CompoundTag tag) {
        car.setShopState(tag.getInt("Doing"));
        tank.setCapacity(carries());
        tank.readFromNBT(car.registryAccess(), tag.getCompound("Tank"));
        tellTank();
        crane.load(tag.getCompound("Crane"));
        repairs.load(tag);
    }
}
