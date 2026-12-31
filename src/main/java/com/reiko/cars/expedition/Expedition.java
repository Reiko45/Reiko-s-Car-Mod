package com.reiko.cars.expedition;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarFuel;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.climate.Coolant;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Tents;
import com.reiko.cars.expedition.JerryCanItem.Load;
import com.reiko.cars.fire.FireTrucks;
import com.reiko.cars.home.HomeMenu;
import com.reiko.cars.trailer.CamperLife;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;

/**
 * What a custom car does on a long trip: the tent on its roof ({@link Tents}), the drawer over its tailgate, the water it carries, the
 * Jerry Cans on its rack, and how deep a river it gets through before its engine drinks some of it. Every custom car has one of these; with
 * none of the parts on it, all it does is mind how deep it is.
 */
public final class Expedition {
    // What clients are told: what it's doing, and then what's in each can on its rack, four bits apiece.
    private static final int PITCHED = 1;
    private static final int DRAWN = 2;
    private static final int FLOODED = 4;
    private static final int SHOWERING = 8;
    private static final int CANS_AT = 8;
    /** The most cans any rack holds. */
    public static final int MOST_CANS = 4;

    /** An engine with no snorkel breathes from under the hood: this far over its frame's belt, in pixels, and never lower than the other. */
    private static final float BREATHES_AT = 1.0F;
    private static final float LOWEST = 16.0F;
    /** How long it runs with its intake under, in ticks, and how long it takes to dry out again. */
    private static final int GULPS = 15;
    private static final int DRIES = 200;
    /** What a lungful of river costs an engine. */
    private static final float HURTS = 0.05F;
    /** How fast it creeps along on its starter motor, in blocks a tick, and what that takes out of its battery in one. */
    private static final double CREEPS = 0.045;
    private static final float CREEPING = 0.0008F;
    /** How fast it goes through deep water with a snorkel on, in blocks a tick. */
    public static final double WADES = 0.17;
    /** What a shower uses, in millibuckets, and how long it runs, in ticks. */
    private static final int SHOWER = 1000;
    private static final int SHOWERS = 80;
    /** What a pump puts in the radiator at a time, and what that takes, in millibuckets. */
    private static final float TOPS_UP = 0.05F;
    private static final int TOPS_UP_WITH = 100;

    private final CustomCar car;
    /** What's on its rack, on the server. */
    private final SimpleContainer cans = new SimpleContainer(MOST_CANS);
    /** Ticks its intake's been under water, and since it was. */
    private int under;
    private int drying;
    private int showering;
    /** How many blocks it's gone in one crossing, over where it'd have breathed without its snorkel. */
    private double crossed;

    public Expedition(CustomCar car) {
        this.car = car;
    }

    // ---- what it's doing ----

    private boolean is(int what) {
        return (car.tripState() & what) != 0;
    }

    private void set(int what, boolean on) {
        int state = on ? car.tripState() | what : car.tripState() & ~what;
        if (state != car.tripState()) {
            car.setTripState(state);
        }
    }

    /** Whether its tent's up. */
    public boolean isPitched() {
        return is(PITCHED);
    }

    /** Whether its drawer's out. */
    public boolean isDrawn() {
        return is(DRAWN);
    }

    /** Whether its engine's full of water. */
    public boolean isFlooded() {
        return is(FLOODED);
    }

    public boolean isShowering() {
        return is(SHOWERING);
    }

    /** What's in place {@code spot} on its rack. */
    public Load can(int spot) {
        return Load.ALL[Math.min(car.tripState() >>> CANS_AT + 4 * spot & 15, Load.ALL.length - 1)];
    }

    private float stat(PartSlot slot, String stat) {
        CustomPart part = car.build().part(slot);
        return part == null ? 0.0F : part.stat(stat);
    }

    /** How many can sleep on the roof as it is now: nobody with the tent packed. */
    public int beds() {
        CustomPart tent = Tents.on(car.build());
        return tent == null || !isPitched() ? 0 : Tents.beds(car.layout()).size();
    }

    // ---- somebody does something with it, on the server ----

    /** Somebody's hand on what's in {@code slot}, or on it while they're sneaking, for the {@code other} thing it does. They may use the car. */
    public void use(ServerPlayer player, PartSlot slot, boolean other) {
        switch (slot) {
            case ROOF_EXTRA -> {
                if (Tents.on(car.build()) == null) {
                    return;
                }
                if (other || !isPitched()) {
                    pitch(player, !isPitched());
                } else {
                    CamperLife.sleep(player, car, car.insideBeds(), car.beds());
                }
            }
            case DRAWERS -> {
                if (other || !isDrawn()) {
                    draw(player, !isDrawn());
                } else if (hasTap() && fill(player)) {
                    return; // (there's a sink in it)
                } else if (stat(PartSlot.DRAWERS, "crafts") > 0.0F) {
                    craft(player);
                } else {
                    car.openStorage(player);
                }
            }
            case WATER_TANK -> {
                if (other && car.layout().shower() != null) {
                    shower(player);
                } else if (!fill(player)) {
                    say(player, Component.translatable("fire.reikocars.water_level", car.water() / 1000, car.waterCapacity() / 1000));
                }
            }
            case CAN_RACK -> {
                if (JerryCanItem.isCan(player.getMainHandItem())) {
                    hang(player);
                } else if (other) {
                    pourIn(player);
                } else {
                    take(player);
                }
            }
            default -> {
            }
        }
    }

    /** Whether it's standing where it could stay a while; tells them if it isn't. */
    private boolean mayStop(ServerPlayer player) {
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

    /** Folds the tent out, or packs it. */
    public boolean pitch(ServerPlayer player, boolean up) {
        CustomPart tent = Tents.on(car.build());
        if (tent == null || up == isPitched()) {
            return false;
        }
        if (up) {
            if (!mayStop(player)) {
                return false;
            }
            if (Tents.reaches(car.layout()).stream().anyMatch(this::isBlocked)) {
                say(player, Component.translatable("expedition.reikocars.tent.no_room"));
                return false;
            }
        }
        set(PITCHED, up);
        noise(PartSlot.ROOF_EXTRA, SoundEvents.WOOL_PLACE, 1.0F, up ? 0.8F : 0.7F);
        noise(PartSlot.ROOF_EXTRA, SoundEvents.LADDER_STEP, 0.9F, up ? 0.7F : 0.6F);
        return true;
    }

    /** Pulls the drawer out over the tailgate, or pushes it in. */
    public boolean draw(ServerPlayer player, boolean out) {
        if (!car.build().has(PartSlot.DRAWERS) || out == isDrawn()) {
            return false;
        }
        if (out) {
            if (!mayStop(player)) {
                return false;
            }
            float[] middle = car.layout().middle(PartSlot.DRAWERS, car.build().part(PartSlot.DRAWERS));
            if (middle != null && isBlocked(new float[] {middle[0], middle[1] + 2.0F, car.frame().tail + 8.0F})) {
                say(player, Component.translatable("expedition.reikocars.drawer.no_room"));
                return false;
            }
        }
        set(DRAWN, out);
        noise(PartSlot.DRAWERS, out ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE, 0.9F, 0.9F);
        noise(PartSlot.DRAWERS, out ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, 0.4F, 1.3F);
        return true;
    }

    /** Opens the workbench in the drawer: a crafting table's screen, for as long as they stay near it. */
    private void craft(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new CraftingMenu(id, inventory, ContainerLevelAccess.create(car.level(), car.blockPosition())) {
            @Override
            public boolean stillValid(Player who) {
                return !car.isRemoved() && isDrawn() && car.isInReach(who);
            }
        }, Component.translatable("container.crafting")));
    }

    // ---- water ----

    /** Millibuckets its water tank holds: not counting a fire pump's. */
    public int waterCapacity() {
        return (int) stat(PartSlot.WATER_TANK, "buckets") * 1000;
    }

    /** Whether there's a sink in its drawer, for what's in its tank to come out of. */
    public boolean hasTap() {
        return stat(PartSlot.DRAWERS, "tap") > 0.0F && car.build().has(PartSlot.WATER_TANK);
    }

    /** Whether its tank fills itself out of what it's standing in. */
    public boolean isPumping() {
        return stat(PartSlot.WATER_TANK, "pumps") > 0.0F;
    }

    /** Fills the bucket, the bottle or the Jerry Can they're holding from the tank. False if they aren't holding one, or one that's got something else in it. */
    private boolean fill(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        int wants;
        if (held.is(Items.BUCKET)) {
            wants = 1000;
        } else if (held.is(Items.GLASS_BOTTLE)) {
            wants = 250;
        } else {
            wants = JerryCanItem.isCan(held) ? JerryCanItem.handler(held).fill(new FluidStack(Fluids.WATER, Math.max(1, car.water())), FluidAction.SIMULATE) : 0;
        }
        if (wants == 0) {
            return false;
        }
        if (car.water() < (JerryCanItem.isCan(held) ? 1 : wants)) {
            say(player, Component.translatable("expedition.reikocars.tank.empty"));
            return true;
        }
        if (JerryCanItem.isCan(held)) {
            JerryCanItem.handler(held).fill(new FluidStack(Fluids.WATER, wants), FluidAction.EXECUTE);
        } else {
            ItemStack full = held.is(Items.BUCKET) ? new ItemStack(Items.WATER_BUCKET) : PotionContents.createItemStack(Items.POTION, Potions.WATER);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemUtils.createFilledResult(held, player, full));
        }
        car.setWater(car.water() - wants);
        noise(PartSlot.WATER_TANK, wants < 1000 ? SoundEvents.BOTTLE_FILL : SoundEvents.BUCKET_FILL, 0.8F, 1.0F);
        say(player, Component.translatable("fire.reikocars.water_level", car.water() / 1000, car.waterCapacity() / 1000));
        return true;
    }

    /** Turns the shower on, for a while. */
    public boolean shower(ServerPlayer player) {
        if (car.isMoving() || isShowering()) {
            return false;
        }
        if (car.water() < SHOWER) {
            say(player, Component.translatable("expedition.reikocars.tank.empty"));
            return false;
        }
        car.setWater(car.water() - SHOWER);
        showering = SHOWERS;
        set(SHOWERING, true);
        noise(PartSlot.WATER_TANK, SoundEvents.LEVER_CLICK, 0.5F, 1.2F);
        return true;
    }

    /** Whoever's under it is clean, out of whatever they were on fire with or sick from, and the better for it. */
    private void runShower() {
        Vec3 rose = showerAt();
        if (--showering <= 0 || rose == null || car.isMoving()) {
            showering = 0;
            set(SHOWERING, false);
            return;
        }
        if (showering % 10 != 0) {
            return;
        }
        car.level().playSound(null, rose.x, rose.y, rose.z, SoundEvents.WEATHER_RAIN, SoundSource.NEUTRAL, 0.35F, 1.5F);
        for (LivingEntity bather : car.level().getEntitiesOfClass(LivingEntity.class, new AABB(rose.x - 0.7, rose.y - 2.4, rose.z - 0.7, rose.x + 0.7, rose.y, rose.z + 0.7), LivingEntity::isAlive)) {
            wash(bather);
        }
    }

    public static void wash(LivingEntity bather) {
        bather.clearFire();
        List.copyOf(bather.getActiveEffects()).stream().filter(effect -> effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .forEach(effect -> bather.removeEffect(effect.getEffect()));
        bather.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
        if (bather instanceof ServerPlayer player) {
            CarAdvancements.award(player, "roof_shower");
        }
    }

    /** Where the water comes out of its shower, or null if it hasn't one. */
    @Nullable
    public Vec3 showerAt() {
        float[] at = car.layout().shower();
        return at == null ? null : PartPicker.toWorld(car, at);
    }

    // ---- Jerry Cans ----

    /** How many its rack holds. */
    public int canRoom() {
        return Math.min(MOST_CANS, (int) stat(PartSlot.CAN_RACK, "cans"));
    }

    /** What's hanging there, on the server. */
    public SimpleContainer cans() {
        return cans;
    }

    /** Hangs {@code can} on it; false if there's no room. */
    public boolean hang(ItemStack can) {
        for (int spot = 0; spot < canRoom(); spot++) {
            if (cans.getItem(spot).isEmpty()) {
                cans.setItem(spot, can.copyWithCount(1));
                tellCans();
                return true;
            }
        }
        return false;
    }

    private void hang(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (!hang(held)) {
            say(player, Component.translatable("expedition.reikocars.rack.full"));
            return;
        }
        held.consume(1, player);
        noise(PartSlot.CAN_RACK, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8F, 0.8F);
    }

    private void take(ServerPlayer player) {
        for (int spot = canRoom() - 1; spot >= 0; spot--) {
            ItemStack can = cans.removeItemNoUpdate(spot);
            if (!can.isEmpty()) {
                tellCans();
                Component reading = JerryCanItem.reading(can);
                player.getInventory().placeItemBackInInventory(can);
                noise(PartSlot.CAN_RACK, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8F, 1.1F);
                say(player, reading);
                return;
            }
        }
        say(player, Component.translatable("expedition.reikocars.rack.empty"));
    }

    /** Pours what's in the cans, and what the car runs on, into its tank. */
    private void pourIn(ServerPlayer player) {
        double energy = 0.0;
        FuelType kind = null;
        boolean dry = !car.hasFuel();
        for (int spot = 0; spot < canRoom(); spot++) {
            ItemStack can = cans.getItem(spot);
            FluidStack fuel = JerryCanItem.fluid(can);
            FuelType is = JerryCanItem.isCan(can) ? FuelType.of(fuel) : null;
            if (is == null || !car.takesFuel(is) || kind != null && kind != is) {
                continue;
            }
            int fits = Math.min(fuel.getAmount(), CarFuel.millibucketsThatFit(fuel, car.fuelRoom(is)));
            if (fits > 0) {
                JerryCanItem.handler(can).drain(fits, FluidAction.EXECUTE);
                car.addFuel(is, CarFuel.energyOf(fuel, fits));
                energy += fits;
                kind = is;
            }
        }
        if (kind == null) {
            say(player, Component.translatable("expedition.reikocars.rack.nothing_to_pour", car.fuelType().displayName()));
            return;
        }
        tellCans();
        noise(PartSlot.CAN_RACK, SoundEvents.BUCKET_EMPTY, 0.9F, 0.8F);
        say(player, Component.translatable("expedition.reikocars.rack.poured", JerryCanItem.buckets((int) energy), kind.displayName(), Math.round(car.fuelFraction(kind) * 100.0F)));
        if (dry) {
            CarAdvancements.award(player, "jerry_can");
        }
    }

    private void tellCans() {
        int state = car.tripState() & (1 << CANS_AT) - 1;
        for (int spot = 0; spot < MOST_CANS; spot++) {
            state |= JerryCanItem.load(cans.getItem(spot)).ordinal() << CANS_AT + 4 * spot;
        }
        car.setTripState(state);
    }

    // ---- deep water ----

    /** Whether it has an engine that water would drown: not an electric motor, nor one in something that's made for it, and nobody stalls a motorcycle that way. */
    public boolean mindsWater() {
        return CarsConfig.get(CarsConfig.DEEP_WATER) && !car.isElectric() && !car.carType().isLittle() && car.build().has(PartSlot.ENGINE) && !car.stats().wild.rides && !car.stats().wild.afloat;
    }

    public boolean hasSnorkel() {
        return car.build().has(PartSlot.SNORKEL);
    }

    /** How high up its engine breathes from, in blocks over the ground it's on. */
    public float breathesAt() {
        return breathesAt(hasSnorkel());
    }

    /** The same with a snorkel on, or without one. */
    public float breathesAt(boolean snorkel) {
        FrameKind frame = car.frame();
        float rise = car.layout().rise(frame.cowl);
        return (snorkel ? frame.roofAt(frame.cowl + 6.0F) + rise + stat(PartSlot.SNORKEL, "breathes") : Math.max(LOWEST, frame.belt + rise + BREATHES_AT)) / 16.0F;
    }

    /** How deep the water is where its engine is, in blocks over the bottom of its wheels: 0 out of it. */
    public float depth() {
        if (!car.isInWater()) {
            return 0.0F;
        }
        Vec3 at = car.position().add(car.forward().scale(-(car.frame().nose + car.frame().cowl) / 32.0));
        BlockPos.MutableBlockPos pos = BlockPos.containing(at.x, car.getY() + 0.1, at.z).mutable();
        double top = car.getY();
        for (int i = 0; i < 5; i++) {
            FluidState fluid = car.level().getFluidState(pos);
            if (!fluid.is(FluidTags.WATER)) {
                break;
            }
            top = pos.getY() + fluid.getHeight(car.level(), pos);
            pos.move(0, 1, 0);
        }
        return (float) Math.max(0.0, top - car.getY());
    }

    /** How fast it creeps along on its starter with the engine drowned, in blocks a tick; 0 if that's not what it's come to, or its battery's flat too, or the
     * starter's got nothing to turn, or isn't let. */
    public double creeps() {
        return isFlooded() && car.hasCurrent() && car.stats().canRun() && !car.security().isCut() ? CREEPS : 0.0;
    }

    /** One tick of it, on the server, in which it's gone {@code blocks}. */
    private void breathe(double blocks) {
        boolean minds = mindsWater();
        float depth = minds ? depth() : 0.0F;
        boolean running = car.isEngineRunning();
        if (!minds) {
            set(FLOODED, false);
            under = 0;
            return;
        }
        if (depth > breathesAt()) {
            drying = 0;
            if (running && ++under == 1) {
                tell(Component.translatable("expedition.reikocars.water.at_intake"));
            }
            if (running && under > GULPS) {
                flood();
            }
        } else {
            under = Math.max(0, under - 1);
            if (isFlooded() && ++drying >= DRIES) {
                drying = 0;
                set(FLOODED, false);
                tell(Component.translatable("expedition.reikocars.water.dried"));
            }
        }
        if (isFlooded() && blocks > 0.005 && car.getControllingPassenger() != null && CarsConfig.get(CarsConfig.CAR_BATTERIES)) {
            car.setCharge(car.charge() - CREEPING);
        }
        if (hasSnorkel() && depth > breathesAt(false)) {
            crossed += running ? blocks : 0.0;
        } else if (depth <= 0.0F) {
            if (crossed > 4.0 && running && car.getControllingPassenger() instanceof ServerPlayer driver) { // out on the other side
                CarAdvancements.award(driver, "river_crossing");
            }
            crossed = 0.0;
        }
    }

    /** It's breathed in a good deal of river. */
    public void flood() {
        if (isFlooded()) {
            return;
        }
        under = 0;
        drying = 0;
        set(FLOODED, true);
        CarCondition worn = car.condition();
        car.setCondition(worn.with(Part.ENGINE, Math.max(0.02F, worn.engine() - HURTS * (float) CarsConfig.get(CarsConfig.WEAR))));
        noise(PartSlot.ENGINE, SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.8F, 0.6F);
        noise(PartSlot.ENGINE, SoundEvents.PLAYER_SPLASH, 0.8F, 0.6F);
        if (car.getControllingPassenger() instanceof ServerPlayer driver) {
            say(driver, Component.translatable("expedition.reikocars.water.drowned"));
            CarAdvancements.award(driver, "hydrolocked");
        }
    }

    /** With a snorkel on, a cabin's shut tight enough to keep what air there is in it. */
    private void keepAir() {
        CustomPart roof = car.build().part(PartSlot.ROOF);
        if (car.isInWater() && hasSnorkel() && !isFlooded() && roof != null && !roof.isConvertible() && car.build().has(PartSlot.WINDSHIELD)) {
            for (Entity rider : car.getPassengers()) {
                rider.setAirSupply(rider.getMaxAirSupply());
            }
        }
    }

    // ---- as time goes by ----

    /** On the server, a tick in which it's gone {@code blocks}. */
    public void tick(double blocks) {
        if ((isPitched() || isDrawn()) && (blocks > 0.05 || car.isPassenger())) { // off it goes, with whatever was out
            noise(isPitched() ? PartSlot.ROOF_EXTRA : PartSlot.DRAWERS, SoundEvents.WOOL_PLACE, 1.0F, 0.7F);
            set(PITCHED | DRAWN, false);
            tell(Component.translatable("home.reikocars.packed_up"));
        }
        if (showering > 0) {
            runShower();
        }
        breathe(blocks);
        if (car.isInWater()) {
            keepAir();
        }
        if (car.tickCount % 20 == 0 && isPumping() && car.water() >= TOPS_UP_WITH && Coolant.isUsedBy(car) && car.coolant() < 0.9F && car.heat() < car.boilsAt()) {
            float before = car.coolant();
            car.setCoolant(Math.min(1.0F, before + TOPS_UP), before * car.antifreeze() / (before + TOPS_UP));
            car.setWater(car.water() - TOPS_UP_WITH);
        }
    }

    /** On a client: water out of the shower, and steam off an engine that's drying out. */
    public void clientTick() {
        Vec3 rose = isShowering() ? showerAt() : null;
        if (rose != null) {
            for (int i = 0; i < 4; i++) {
                car.level().addParticle(ParticleTypes.FALLING_WATER, rose.x + (car.getRandom().nextDouble() - 0.5) * 0.3, rose.y - 0.05, rose.z + (car.getRandom().nextDouble() - 0.5) * 0.3, 0.0, 0.0, 0.0);
            }
            if (car.tickCount % 3 == 0) {
                car.level().addParticle(ParticleTypes.SPLASH, rose.x + (car.getRandom().nextDouble() - 0.5) * 0.6, Mth.floor(car.getY() + 0.1) + 0.05, rose.z + (car.getRandom().nextDouble() - 0.5) * 0.6, 0.0, 0.05, 0.0);
            }
        }
        if (isFlooded() && !car.isInWater() && car.tickCount % 6 == 0) {
            Vec3 at = car.partPosition(PartSlot.ENGINE);
            car.level().addParticle(ParticleTypes.CLOUD, at.x + (car.getRandom().nextDouble() - 0.5) * 0.6, at.y + 0.4, at.z + (car.getRandom().nextDouble() - 0.5) * 0.6, 0.0, 0.04, 0.0);
        }
        if (depth() > breathesAt() && car.isEngineRunning()) { // gulping
            Vec3 at = car.partPosition(hasSnorkel() ? PartSlot.SNORKEL : PartSlot.ENGINE);
            car.level().addParticle(ParticleTypes.BUBBLE, at.x, at.y + 0.3, at.z, 0.0, 0.2, 0.0);
        }
    }

    /** Something's gone on the car, or come off it: what's no longer there isn't out, and what was on it is on the ground. */
    public void fit() {
        if (Tents.on(car.build()) == null) {
            set(PITCHED, false);
        }
        if (!car.build().has(PartSlot.DRAWERS)) {
            set(DRAWN, false);
        }
        if (car.layout().shower() == null) {
            showering = 0;
            set(SHOWERING, false);
        }
        boolean fell = false;
        for (int spot = canRoom(); spot < MOST_CANS; spot++) {
            ItemStack can = cans.removeItemNoUpdate(spot);
            if (!can.isEmpty()) {
                car.spawnAtLocation(can, 0.6F);
                fell = true;
            }
        }
        if (fell) {
            tellCans();
        }
    }

    /** What was on its rack, when the car's broken up or picked up. */
    public void spill() {
        Containers.dropContents(car.level(), car, cans);
    }

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    /** Tells its driver, if there is one. */
    private void tell(Component message) {
        if (car.getControllingPassenger() instanceof ServerPlayer driver) {
            say(driver, message);
        }
    }

    private void noise(PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    // ---- saved ----

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        int doing = car.tripState() & (PITCHED | DRAWN | FLOODED);
        if (doing != 0) {
            tag.putInt("Doing", doing);
        }
        if (!cans.isEmpty()) {
            HolderLookup.Provider registries = car.registryAccess();
            ListTag list = new ListTag();
            for (int spot = 0; spot < MOST_CANS; spot++) {
                if (!cans.getItem(spot).isEmpty()) {
                    CompoundTag one = new CompoundTag();
                    one.putByte("Spot", (byte) spot);
                    list.add(cans.getItem(spot).save(registries, one));
                }
            }
            tag.put("Cans", list);
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        cans.clearContent();
        for (Tag one : tag.getList("Cans", Tag.TAG_COMPOUND)) {
            CompoundTag can = (CompoundTag) one;
            cans.setItem(Math.floorMod(can.getByte("Spot"), MOST_CANS), ItemStack.parseOptional(car.registryAccess(), can));
        }
        car.setTripState(tag.getInt("Doing"));
        tellCans();
    }
}
