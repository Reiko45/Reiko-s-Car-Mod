package com.reiko.cars.service;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What goes on under a custom car's hood as it's driven, on the server: its plugs, belt and filters wear, now and then something goes
 * wrong, oil runs out of an open drain, and its computer notices what it can of all that.
 */
public final class Servicing {
    // Blocks driven for each to wear from new to nothing.
    public static final double PLUG_LIFE = 40_000;
    public static final double BELT_LIFE = 60_000;
    public static final double OIL_FILTER_LIFE = 60_000;
    public static final double AIR_FILTER_LIFE = 50_000;
    /** How far it goes, on average, between one thing going wrong and the next. */
    public static final double FAULT_EVERY = 30_000;
    /** Wear's put on it each time it's gone this far, rather than all the time. */
    private static final double STEP = 50.0;
    /** No more than this goes wrong with it by itself before some of it's put right. */
    private static final int AT_ONCE = 3;
    /** The computer looks round every so many ticks; it writes down what it's seen this often in a row, and forgets what it hasn't seen this often. */
    private static final int LOOKS = 20;
    private static final int SURE = 3;
    private static final int FORGETS = 120;
    /** How long oil takes to run out of an open drain, in ticks. */
    private static final double DRAINS = 100.0;
    /** How worn a pad is for its lamp, or its code, to come on. */
    public static final float THIN = 0.25F;

    private final CustomCar car;
    private double gone;
    private double dusty;
    private double strained;
    /** For each code, and after those for each cylinder's misfire: how many looks in a row it's been there, or if that's below 0, it hasn't. */
    private final int[] seen = new int[Code.ALL.length + Service.CYLINDERS];
    /** How full the pan is, exactly. */
    private double pan;
    /** Whether whatever's happening to its condition now is to be left alone by {@link #follow}. */
    private boolean byHand;
    private int spilled;
    /** Whoever had its drain plug out last. */
    @Nullable
    private java.util.UUID undid;

    public Servicing(CustomCar car) {
        this.car = car;
    }

    public static boolean isOn() {
        return CarsConfig.get(CarsConfig.SERVICING);
    }

    /** What a car somebody's driven for years without a thought to it is like. {@code neglect} is how bad, 0 to 1. */
    public static Service neglected(CustomCar car, double neglect, RandomSource random) {
        EngineSpots spots = EngineSpots.of(car.build().part(PartSlot.ENGINE));
        if (spots == null) {
            return Service.NEW;
        }
        Service out = Service.NEW.withBelt((float) Mth.clamp(1.0 - neglect * (0.6 + 0.7 * random.nextDouble()), 0.0, 1.0))
                .withOilFilter((float) Mth.clamp(1.0 - neglect * (0.7 + 0.5 * random.nextDouble()), 0.02, 1.0))
                .withAirFilter((float) Mth.clamp(1.0 - neglect * (0.7 + 0.5 * random.nextDouble()), 0.02, 1.0));
        for (int i = 0; i < spots.cylinders(); i++) {
            out = out.withPlug(i, new Plug(Plug.Kind.STOCK, (float) Mth.clamp(1.0 - neglect * (0.6 + 0.6 * random.nextDouble()), 0.0, 1.0)));
        }
        for (Fault fault : Fault.ALL) {
            out = out.withFault(fault, fault.canBe(car) && random.nextDouble() < neglect * 0.3);
        }
        return out;
    }

    // ---------------------------------------------------------------- every tick

    /** It's gone {@code blocks} in this one. */
    public void tick(double blocks, boolean running, boolean boosting) {
        Service is = car.service();
        if (is.hasPan() && blocks > 0.08) {
            dragPan(is);
        }
        if (!isOn()) {
            return;
        }
        drip(car.service(), running);
        if (car.isElectric()) {
            return;
        }
        if (running) {
            gone += blocks;
            dusty += car.isOffRoad() ? blocks : 0.0;
            strained += boosting ? blocks : 0.0;
            if (gone >= STEP) {
                wear(gone);
                gone = dusty = strained = 0.0;
            }
        }
        if ((car.tickCount + car.getId()) % LOOKS == 0) {
            look(running);
        }
    }

    /** A little different for each thing on each car, so they don't all go at once. */
    private double uneven(int salt) {
        long mixed = (car.getUUID().getLeastSignificantBits() + salt * 0x9E3779B97F4A7C15L) * 0xBF58476D1CE4E5B9L;
        return 0.8 + 0.4 * ((mixed >>> 40) / (double) (1 << 24));
    }

    private void wear(double blocks) {
        double rate = CarsConfig.get(CarsConfig.WEAR) * CarsConfig.get(CarsConfig.SERVICE_WEAR);
        Service is = car.service();
        Symptoms symptoms = car.symptoms();
        if (rate > 0.0) {
            EngineSpots spots = EngineSpots.of(car.build().part(PartSlot.ENGINE));
            double plugs = (blocks + 2.0 * strained) * rate * (symptoms.rich ? 2.0 : 1.0) / PLUG_LIFE;
            for (int i = 0; spots != null && i < spots.cylinders(); i++) {
                is = is.withPlug(i, is.plug(i).worn(plugs * uneven(i)));
            }
            boolean blown = car.build().has(PartSlot.BOOST) && car.build().part(PartSlot.BOOST).id().startsWith("supercharger");
            is = is.withOilFilter((float) (is.oilFilter() - blocks * rate / OIL_FILTER_LIFE));
            if (car.build().has(PartSlot.INTAKE)) {
                is = is.withAirFilter((float) (is.airFilter() - (blocks + 4.0 * dusty) * (1.0 - snorkels()) * rate / AIR_FILTER_LIFE));
            }
            if (com.reiko.cars.custom.MufflerPipes.isPacked(car.build()) && is.packing() > 0.0F) {
                is = is.withPacking((float) (is.packing() - com.reiko.cars.custom.MufflerPipes.burns(car.build(), blocks, strained) * rate * uneven(41)));
                if (is.packing() <= 0.0F) {
                    tell(Component.translatable("service.reikocars.burnt_out"));
                }
            }
            if (spots != null && spots.belt() != null && is.belt() > 0.0F) {
                is = is.withBelt((float) (is.belt() - blocks * rate * (blown ? 1.5 : 1.0) * uneven(40) / BELT_LIFE));
                if (is.belt() <= 0.0F) {
                    snapped();
                }
            }
        }
        double chance = blocks / FAULT_EVERY * CarsConfig.get(CarsConfig.FAULTS);
        if (car.getRandom().nextDouble() < chance && Integer.bitCount(is.faults()) + Integer.bitCount(is.coils()) < AT_ONCE) {
            is = goWrong(is);
        }
        car.setService(is);
    }

    /** How much of the dust its snorkel keeps out, if it has one: 0 to 1, or a bit less than nothing for a drainpipe. */
    private double snorkels() {
        return car.build().has(PartSlot.SNORKEL) ? car.build().part(PartSlot.SNORKEL).stat("clean") : 0.0;
    }

    private void snapped() {
        sound(PartSlot.ENGINE, ModSounds.BELT_SNAP.get(), 1.0F, 1.0F);
        tell(Component.translatable("service.reikocars.snapped"));
        CarAdvancements.award(driver(), "belt_snapped");
    }

    /** One more thing, of all that could be. */
    private Service goWrong(Service is) {
        List<Service> could = new ArrayList<>();
        for (Fault fault : Fault.ALL) {
            if (fault.canBe(car) && !is.has(fault)) {
                could.add(is.withFault(fault, true));
            }
        }
        EngineSpots spots = EngineSpots.of(car.build().part(PartSlot.ENGINE));
        if (spots != null && !Symptoms.isDiesel(car)) {
            could.add(is.withCoil(car.getRandom().nextInt(spots.cylinders()), true));
        }
        return could.isEmpty() ? is : could.get(car.getRandom().nextInt(could.size()));
    }

    // ---------------------------------------------------------------- oil

    /** Oil runs out of a drain with no plug in, and seeps past one that isn't done up while there's any pressure behind it. */
    private void drip(Service is, boolean running) {
        float oil = car.condition().oil();
        if (is.drain() >= Service.TIGHT || oil <= 0.0F || car.isElectric() || !car.build().has(PartSlot.ENGINE)) {
            spilled = 0;
            return;
        }
        double out = is.drain() == 0 ? 1.0 / DRAINS : running ? 1.0 / (is.drain() * 2000.0) : 0.0;
        if (out <= 0.0) {
            return;
        }
        setByHand(Part.OIL, (float) Math.max(0.0, oil - out));
        if (is.hasPan()) {
            double was = pan;
            pan = Math.min(1.0, Math.max(pan, is.pan()) + out);
            if (pan - is.pan() >= 0.05 || car.condition().oil() <= 0.0F && pan != was) {
                car.setService(is.withPan((float) pan));
            }
        } else if (car.tickCount % 8 == 0) {
            Vec3 at = drainInWorld();
            if (at != null && car.level() instanceof ServerLevel level) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COAL_BLOCK.defaultBlockState()), at.x, car.getY() + 0.05, at.z, 3, 0.12, 0.0, 0.12, 0.0);
            }
            if (is.drain() == 0 && ++spilled == 4 && undid != null && car.getServer() != null && car.getServer().getPlayerList().getPlayer(undid) instanceof ServerPlayer there) {
                there.displayClientMessage(Component.translatable("service.reikocars.on_the_floor"), true);
                CarAdvancements.award(there, "oil_on_the_floor");
            }
        }
    }

    @Nullable
    private Vec3 drainInWorld() {
        for (Places.Place place : Places.of(car)) {
            if (place.what() == Places.What.DRAIN) {
                return car.spot().toWorld(new float[] {(float) place.at().x, (float) place.at().y, (float) place.at().z});
            }
        }
        return null;
    }

    /** Driven off with the pan still under it: that's knocked over. */
    private void dragPan(Service is) {
        car.setService(is.withPan(Service.NO_PAN));
        pan = 0.0;
        car.spawnAtLocation(new ItemStack(ModItems.DRAIN_PAN.get()), 0.1F);
        sound(PartSlot.ENGINE, net.minecraft.sounds.SoundEvents.ANVIL_LAND, 0.5F, 1.8F);
        if (is.pan() > 0.05F) {
            tell(Component.translatable("service.reikocars.pan_spilled"));
        }
    }

    /** {@code player}'s got its drain plug out. */
    void undone(ServerPlayer player) {
        undid = player.getUUID();
        spilled = 0;
    }

    /** The pan's been put under it, or taken away. */
    void panMoved() {
        pan = 0.0;
    }

    // ---------------------------------------------------------------- what the computer sees

    private void look(boolean running) {
        if (!running) {
            return; // (it's off, and what it's stored stays so)
        }
        Service is = car.service();
        Symptoms symptoms = car.symptoms();
        int codes = is.codes();
        int misfires = is.misfires();
        for (Code code : Code.ALL) {
            if (code != Code.MISFIRE) {
                int now = tally(code.ordinal(), isThere(code, is, symptoms));
                codes = now >= SURE ? codes | code.bit() : now <= -FORGETS ? codes & ~code.bit() : codes;
            }
        }
        int missing = symptoms.unlit > 0.0 ? 0 : symptoms.dead | symptoms.weak;
        for (int i = 0; i < Service.CYLINDERS; i++) {
            int now = tally(Code.ALL.length + i, (missing & 1 << i) != 0);
            misfires = now >= SURE ? misfires | 1 << i : now <= -FORGETS ? misfires & ~(1 << i) : misfires;
        }
        if (codes == is.codes() && misfires == is.misfires()) {
            return;
        }
        Service now = is.withCodes(codes, misfires);
        car.setService(now);
        if (now.isLit() && !is.isLit()) {
            sound(PartSlot.DASHBOARD, ModSounds.CHECK_ENGINE.get(), 0.6F, 1.0F);
            tell(Component.translatable("service.reikocars.light_on"));
            CarAdvancements.award(driver(), "check_engine");
        }
    }

    private int tally(int i, boolean there) {
        return seen[i] = there ? Math.max(0, seen[i]) + 1 : Math.min(0, seen[i]) - 1;
    }

    /** Whether what {@code code} stands for is so right now. */
    private boolean isThere(Code code, Service is, Symptoms symptoms) {
        return switch (code) {
            case MISFIRE -> (symptoms.dead | symptoms.weak) != 0;
            case LEAN -> symptoms.lean;
            case RICH -> symptoms.rich;
            case HOT -> car.heat() > car.hotAt();
            case CHARGING -> symptoms.charging < 0.5 && car.build().has(PartSlot.ALTERNATOR);
            case OIL_PRESSURE -> car.condition().oil() < 0.2F || is.oilFilter() < 0.1F || is.drain() < Service.TIGHT;
            case GLOW_PLUGS -> symptoms.unlit > 0.0;
            case BRAKES -> thinnest() < THIN;
        };
    }

    /** The most worn of its brake pads. */
    public float thinnest() {
        float least = 1.0F;
        for (int wheel : braked()) {
            least = Math.min(least, car.service().pad(wheel));
        }
        return least;
    }

    /** Somebody's cleared its codes: whatever's still wrong with it comes back in a few seconds. */
    public void clear() {
        java.util.Arrays.fill(seen, 0);
        car.setService(car.service().withCodes(0, 0));
    }

    // ---------------------------------------------------------------- what's done to it

    /** Sets one of the bars on its dashboard without anything here following from that. */
    void setByHand(Part part, float to) {
        byHand = true;
        car.setCondition(car.condition().with(part, to));
        byHand = false;
    }

    /** How much of what the brakes take off a car its wheel {@code wheel} does, about 1: more at the front, and never quite the same on both sides. */
    private double works(int wheel) {
        com.reiko.cars.brakes.BrakeDesign own = car.stats().stopping.discs.get(wheel).design();
        return (wheel < 2 ? 1.25 : 0.75) * (0.9 + 0.1 * uneven(50 + wheel)) * (own == null ? 1.0 : own.wears());
    }

    /**
     * Its condition is about to go from {@code was} to {@code to}, by driving, or by whatever a Repair Bench did to it: what follows for
     * what's kept here.
     */
    public void follow(CarCondition was, CarCondition to) {
        if (byHand || car.level().isClientSide || to.brakes() == was.brakes() && to.oil() <= was.oil() && to.engine() <= was.engine()) {
            return;
        }
        Service before = car.service();
        Service is = before;
        if (to.oil() >= 0.995F && was.oil() < to.oil()) {
            is = is.withOilFilter(1.0F).withDrain(Service.TIGHT); // (an oil change, all of it)
        }
        if (to.engine() >= 0.995F && was.engine() < to.engine() && was.engine() < 0.995F) { // rebuilt, with everything that takes
            is = is.gained(PartSlot.ENGINE, Service.NEW).gained(PartSlot.INTAKE, Service.NEW).gained(PartSlot.ALTERNATOR, Service.NEW).gained(PartSlot.FUEL_PUMP, Service.NEW)
                    .gained(PartSlot.RADIATOR, Service.NEW).withFault(Fault.TERMINALS, false);
        }
        if (to.brakes() != was.brakes()) {
            is = padsTo(is, to.brakes());
        }
        if (!is.equals(before)) {
            car.setService(is);
        }
    }

    /** The wheels it has brakes at. */
    private List<Integer> braked() {
        List<Integer> on = new ArrayList<>();
        for (int wheel = 0; wheel < 4; wheel++) {
            if (car.build().has(PartSlot.BRAKES.get(wheel))) {
                on.add(wheel);
            }
        }
        return on;
    }

    /** {@code is} with its pads {@code brakes} on average: worn down to that each by as much as it works, or brought up to it. */
    private Service padsTo(Service is, float brakes) {
        List<Integer> on = braked();
        for (int go = 0; go < 6 && !on.isEmpty(); go++) { // (what one that's worn right through can't lose, the others do)
            double left = 0.0;
            double works = 0.0;
            for (int wheel : on) {
                left += brakes - is.pad(wheel);
                works += is.pad(wheel) <= 0.0F ? 0.0 : works(wheel); // (only matters when they're wearing down)
            }
            if (Math.abs(left) < 1.0E-5 || left < 0.0 && works <= 0.0) {
                break;
            }
            Service from = is;
            double lost = left;
            double fresh = on.stream().mapToDouble(wheel -> 1.0 - from.pad(wheel)).sum();
            double share = works;
            for (int wheel : on) {
                double pad = is.pad(wheel);
                is = is.withPad(wheel, (float) (lost < 0.0 ? pad <= 0.0 ? 0.0 : pad + lost * works(wheel) / share : pad + lost * (1.0 - pad) / Math.max(1.0E-6, fresh)));
            }
        }
        return is;
    }

    /** Its brakes are as good as the pads that are in them, on average. */
    void addUpPads() {
        List<Integer> on = braked();
        setByHand(Part.BRAKES, on.isEmpty() ? 1.0F : (float) on.stream().mapToDouble(wheel -> car.service().pad(wheel)).average().orElse(1.0));
    }

    /** {@code slot}'s part has gone on, bringing {@code share} with it, and pads that are {@code worn} if it's a brake. */
    public void fitted(PartSlot slot, Service share, float worn) {
        if (PartSlot.BRAKES.contains(slot)) {
            car.setService(car.service().withPad(slot.corner(), worn));
            addUpPads();
            return;
        }
        car.setService(car.service().gained(slot, share));
    }

    /** {@code slot}'s part has come off. */
    public void taken(PartSlot slot) {
        if (PartSlot.BRAKES.contains(slot)) {
            car.setService(car.service().withPad(slot.corner(), 1.0F));
            addUpPads();
            return;
        }
        car.setService(car.service().without(slot));
    }

    // ---------------------------------------------------------------- saying so

    private void sound(PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.build().has(slot) ? car.partPosition(slot) : car.position().add(0.0, 0.7, 0.0);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    @Nullable
    private ServerPlayer driver() {
        return car.getControllingPassenger() instanceof ServerPlayer player ? player : null;
    }

    private void tell(Component message) {
        if (driver() != null) {
            driver().displayClientMessage(message, true);
        }
    }
}
