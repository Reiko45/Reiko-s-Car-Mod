package com.reiko.cars.workshop;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ServiceLeaves;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.hoist.EngineHoist;
import com.reiko.cars.hoist.EngineSwap;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.service.Service;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The crane on a truck that's a workshop. Its hook comes off in somebody's hand; it goes on an engine that's been undone, which comes out
 * on it with all that's bolted to that, and into another car or onto an Engine Stand from there; or on a whole car, which goes up in the
 * air to be worked on, as it would on a Car Lift. The boom bends itself to wherever its hook is ({@link Boom}).
 */
public final class Crane {
    /** How far up it takes a car, in blocks. */
    public static final double RISE = 1.0;
    /** How far its hook is over the roof of a car that's hanging from it, in blocks: room for the slings. */
    public static final double SLINGS = 0.6;
    /** How long it gives the boom to come round, in ticks, before anything goes up. */
    public static final int SWINGS = 30;
    /** How far from the middle of a car it can be hooked up, in blocks, if that's as far as the boom goes. */
    private static final double EDGE = 0.6;
    /** How long it waits, in ticks, for a car it was holding that hasn't come back with the chunk it was in. */
    private static final int PATIENCE = 100;
    /** How much rope there is to walk about with, past the end of the boom, in blocks; and with an engine on it. */
    private static final double ROPE = 4.0;
    private static final double ROPE_LOADED = 1.0;
    /** How far in front of whoever's guiding an engine it hangs, and how high the foot of it is, in blocks. */
    private static final double AHEAD = 1.35;
    private static final double CARRIED = 0.55;
    /** How far under the end of the boom its hook is kept, at least, in pixels. */
    private static final float SHORTEST = 5.0F;

    // How fast it turns and bends, in degrees a tick, lets itself out, in pixels, and how far up it has to be to clear the cab first.
    private static final float TURNS = 6.0F;
    private static final float LIFTS = 4.0F;
    private static final float REACHES = 2.0F;
    private static final float CLEAR = 14.0F;

    private final CustomCar truck;
    // What's hanging from it, on the server: how worn that engine is; or which car, where it was picked up, and how far up that is now.
    private float condition = 1.0F;
    private Service service = Service.NEW;
    @Nullable
    private UUID hung;
    private Vec3 base = Vec3.ZERO;
    private double up;
    /** 1 on its way up, -1 on its way down, 0 stopped; and which way it last went. */
    private int going;
    private int went;
    private int wait;
    private int missing;

    // On a client: how the boom's bent, now and a tick ago, and how far down its legs are.
    private Boom.Pose now = Boom.Pose.STOWED;
    private Boom.Pose before = Boom.Pose.STOWED;
    private float legs;
    private float legsBefore;
    private boolean shown;

    public Crane(CustomCar truck) {
        this.truck = truck;
    }

    @Nullable
    public CustomPart part() {
        return truck.build().part(PartSlot.CRANE);
    }

    private Rigging rigging() {
        return truck.rigging();
    }

    private float stat(String stat) {
        CustomPart part = part();
        return part == null ? 0.0F : part.stat(stat);
    }

    /** Whether it's one that's worked with a handle, and only lifts engines. */
    public boolean isByHand() {
        return stat("davit") > 0.0F;
    }

    /** The most it lifts, in kilograms. */
    public double lifts() {
        return stat("crane");
    }

    /** Whether there's something hanging from it, so that the truck had better stay where it is. */
    public boolean isLoaded() {
        return rigging().hasCar() || rigging().hasEngine() || hung != null;
    }

    public boolean isOut() {
        return !rigging().isStowed();
    }

    /** The engine that's on its hook. */
    public EngineSwap engine() {
        return new EngineSwap(rigging().engine(), condition, service);
    }

    /** The car that's on its hook, if there's one and it's there. */
    @Nullable
    public CarEntity car() {
        if (truck.level() instanceof ServerLevel level) {
            return hung != null && level.getEntity(hung) instanceof CarEntity car && !car.isRemoved() ? car : null;
        }
        return rigging().hasCar() && truck.level().getEntity(rigging().vehicle()) instanceof CarEntity car ? car : null;
    }

    public boolean isGoing() {
        return going != 0;
    }

    /** How far up it has its car, in blocks. */
    public double height() {
        return up;
    }

    // ---------------------------------------------------------------- where it all is

    /** What the boom's hinged on, in the truck's own pixels; null if there's no crane. */
    @Nullable
    private float[] pivot() {
        float[] foot = ServiceLeaves.craneFoot(truck.layout());
        return foot == null ? null : new float[] {foot[0], foot[1] + Boom.PIVOT, foot[2]};
    }

    /** The same in the world. */
    @Nullable
    public Vec3 post() {
        float[] pivot = pivot();
        return pivot == null ? null : truck.spot().toWorld(pivot);
    }

    /** How far off its hook goes, in blocks. */
    public double furthest() {
        CustomPart part = part();
        return part == null ? 0.0 : Boom.of(part).furthest() / 16.0;
    }

    /** Whether it can have its hook at {@code at}, in the world. */
    public boolean reaches(Vec3 at) {
        CustomPart part = part();
        float[] pivot = pivot();
        if (part == null || pivot == null) {
            return false;
        }
        Vec3 to = truck.spot().toModel(at).subtract(pivot[0], pivot[1], pivot[2]);
        return Boom.of(part).reaches(to.horizontalDistance(), to.y + SHORTEST);
    }

    /** Where a hook goes over {@code car}, standing at {@code at}: over the middle of it, or as near to that as {@link #EDGE} is. */
    private Vec3 over(CarEntity car, Vec3 at) {
        Vec3 post = post();
        Vec3 top = at.add(0.0, car.tall() + SLINGS, 0.0);
        if (post == null) {
            return top;
        }
        Vec3 way = post.subtract(top).multiply(1.0, 0.0, 1.0);
        double away = way.length();
        double shift = Mth.clamp(away - furthest() * 0.8, 0.0, EDGE);
        return shift <= 0.0 ? top : top.add(way.scale(shift / away));
    }

    /** Where its hook is, in the world; null if it's stowed (or whatever it's on is out of sight). */
    @Nullable
    public Vec3 hook(float partialTick) {
        Rigging rigging = rigging();
        if (rigging.isInHand()) {
            Entity who = truck.level().getEntity(rigging.holder());
            return who == null ? null : rigging.hasEngine() ? carried(who, partialTick).add(0.0, slung(), 0.0) : who.getPosition(partialTick).add(0.0, 1.0, 0.0);
        }
        if (rigging.hasCar()) {
            return truck.level().getEntity(rigging.vehicle()) instanceof CarEntity car ? over(car, car.getPosition(partialTick)) : null;
        }
        return rigging.hasEngine() ? truck.spot().toWorld(new float[] {(float) rigging.at().x, (float) rigging.at().y, (float) rigging.at().z}) : null;
    }

    /** How far over the foot of the engine on it its hook is, in blocks. */
    public double slung() {
        return (engine().top() + EngineHoist.SLING) / 16.0;
    }

    /** Where the foot of an engine is that {@code who}'s guiding along. */
    private static Vec3 carried(Entity who, float partialTick) {
        return who.getPosition(partialTick).add(Vec3.directionFromRotation(0.0F, who.getViewYRot(partialTick)).scale(AHEAD)).add(0.0, CARRIED, 0.0);
    }

    /** Which way round the engine on it is, as an entity's heading. */
    public float heading(float partialTick) {
        Entity who = rigging().isInHand() ? truck.level().getEntity(rigging().holder()) : null;
        return who != null ? who.getViewYRot(partialTick) + 90.0F : truck.getYRot() + rigging().turned();
    }

    // ---------------------------------------------------------------- by hand, on the server

    private static void say(@Nullable Player player, Component message) {
        if (player != null) {
            player.displayClientMessage(message, true);
        }
    }

    private static Component line(String key, Object... with) {
        return Component.translatable("workshop.reikocars.crane." + key, with);
    }

    private void noise(SoundEvent sound, float volume, float pitch) {
        Vec3 at = post();
        at = at == null ? truck.position() : at;
        truck.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    /** Somebody's hand on the crane itself: takes its hook, puts it back, or sends what's on it up or down; {@code other} puts an engine away. */
    public void use(ServerPlayer player, boolean other) {
        Rigging rigging = rigging();
        if (hung != null) {
            press(player);
        } else if (rigging.hasEngine() && other) {
            putAway(player);
        } else if (rigging.isInHand() && rigging.holder() != player.getId()) {
            say(player, line("taken"));
        } else if (rigging.isInHand()) {
            if (rigging.hasEngine()) {
                letHang(player);
            } else {
                stow();
                noise(SoundEvents.CHAIN_PLACE, 0.7F, 0.8F);
            }
        } else if (rigging.hasEngine() || mayWork(player)) {
            EngineSwap held = rigging.hasEngine() ? EngineSwap.NOTHING : EngineSwap.of(player.getMainHandItem());
            if (!held.isEmpty()) {
                player.getMainHandItem().consume(1, player);
                load(held);
            }
            truck.setRigging(rigging().heldBy(player.getId()));
            noise(SoundEvents.CHAIN_STEP, 0.8F, 1.1F);
        }
    }

    /** Whether it's parked, and has the current to work; tells them if it hasn't. */
    private boolean mayWork(ServerPlayer player) {
        if (!truck.workshop().mayStop(player)) {
            return false;
        }
        if (!isByHand() && !truck.hasCurrent()) {
            say(player, Component.translatable("workshop.reikocars.no_current"));
            return false;
        }
        return true;
    }

    private void load(EngineSwap load) {
        condition = load.condition();
        service = load.service();
        truck.setRigging(rigging().with(load.load(), rigging().turned()));
    }

    /** Lets go of an engine, and it hangs where it is. */
    private void letHang(Player player) {
        Vec3 at = hook(1.0F);
        at = at == null || !reaches(at) ? nearest(at == null ? truck.position() : at) : at;
        truck.setRigging(rigging().hanging(truck.spot().toModel(at)).with(rigging().engine(), Mth.wrapDegrees(player.getYRot() + 90.0F - truck.getYRot())));
        noise(SoundEvents.CHAIN_STEP, 0.7F, 0.7F);
    }

    /** The place nearest to {@code at} that its hook gets to. */
    private Vec3 nearest(Vec3 at) {
        Vec3 post = post();
        if (post == null) {
            return at;
        }
        double y = truck.getY() + CARRIED + slung();
        Vec3 way = at.subtract(post).multiply(1.0, 0.0, 1.0);
        double away = Math.max(0.1, way.length());
        for (double off = Math.min(away, furthest()); off > 0.5; off -= 0.1) {
            Vec3 there = new Vec3(post.x + way.x / away * off, y, post.z + way.z / away * off);
            if (reaches(there)) {
                return there;
            }
        }
        return new Vec3(at.x, y, at.z);
    }

    /** Takes what's hanging from it apart, into the truck's own storage as far as it goes. */
    private void putAway(@Nullable Player player) {
        for (ItemStack stack : engine().items()) {
            truck.workshop().stash(stack);
        }
        noise(SoundEvents.ANVIL_PLACE, 0.4F, 1.2F);
        say(player, line("put_away"));
        empty();
    }

    private void empty() {
        condition = 1.0F;
        service = Service.NEW;
        truck.setRigging(Rigging.STOWED);
    }

    /** Folds it all away, whatever it was doing: a car that's on it is let down, and an engine's put in the truck. */
    public void stow() {
        if (hung != null) {
            drop();
        }
        if (rigging().hasEngine()) {
            putAway(null);
        }
        empty();
    }

    // ---------------------------------------------------------------- the hook goes on something

    /** The hook in {@code player}'s hand goes on {@code vehicle}, or on what's at {@code pos}; {@code whole} for a car whose engine could come out, but isn't what they mean. */
    public void hook(ServerPlayer player, @Nullable Entity vehicle, BlockPos pos, boolean whole) {
        if (rigging().holder() != player.getId() || part() == null || player.isPassenger()) {
            return;
        }
        double far = player.blockInteractionRange() + 2.0;
        if (vehicle == null) {
            if (player.distanceToSqr(pos.getCenter()) <= far * far && truck.level().getBlockEntity(pos) instanceof EngineStandBlockEntity stand) {
                atStand(player, stand);
            }
            return;
        }
        if (!(vehicle instanceof CarEntity car) || vehicle.level() != truck.level() || player.distanceTo(car) > far + car.length() / 2.0) {
            return;
        }
        Component no = refusal(player, car, whole);
        if (no != null) {
            say(player, no);
            return;
        }
        Workpiece on = car.workpiece();
        if (rigging().hasEngine()) {
            engine().in(on, player);
            settled(player, car, "hoist_in");
            empty();
            truck.setRigging(rigging().heldBy(player.getId()));
        } else if (!whole && engineIsLoose(player, car)) {
            load(EngineSwap.out(on));
            settled(player, car, "hoist_out");
        } else {
            lift(player, car);
        }
    }

    private void settled(ServerPlayer player, CarEntity car, String deed) {
        CarAdvancements.award(player, deed);
        CarAdvancements.award(player, "crane_engine");
        car.log().hands(player);
        car.playSound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
        noise(isByHand() ? ModSounds.RATCHET.get() : ModSounds.HYDRAULIC.get(), 0.6F, 1.0F);
    }

    private void atStand(ServerPlayer player, EngineStandBlockEntity stand) {
        EngineSwap load = engine();
        Component no = null;
        if (!reaches(Vec3.atCenterOf(stand.getBlockPos()).add(0.0, 1.0, 0.0))) {
            no = line("too_far");
        } else if (load.isEmpty()) {
            EngineSwap there = stand.engine() == null ? EngineSwap.NOTHING : EngineSwap.of(stand.take());
            if (there.isEmpty()) {
                no = line("empty_stand");
            } else {
                load(there);
            }
        } else {
            for (PartSlot slot : EngineSwap.ON_ENGINE) {
                no = no == null && load.load().has(slot) ? Component.translatable("custom.reikocars.take_off_first", slot.displayName()) : no;
            }
            no = no == null ? stand.refusal(load.engine()) : no;
            if (no == null) {
                stand.put(load.engine());
                empty();
                truck.setRigging(rigging().heldBy(player.getId()));
            }
        }
        if (no != null) {
            say(player, no);
        } else {
            noise(SoundEvents.CHAIN_PLACE, 1.0F, 0.8F);
        }
    }

    /** Whether {@code car} has an engine that's been undone, and is ready to come out. */
    public static boolean engineIsLoose(Player player, CarEntity car) {
        Workpiece on = car.workpiece();
        return on != null && EngineSwap.stuck(on, player) == null;
    }

    /** Why the hook, as it is, does nothing to {@code car}, or null if it does something. Asked on both sides. */
    @Nullable
    public Component refusal(Player player, CarEntity car, boolean whole) {
        Workpiece on = car.workpiece();
        if (rigging().hasEngine()) {
            return on == null ? Component.translatable("hoist.reikocars.not_that") : reachesEngine(on) ? engine().refusal(on, player) : line("too_far");
        }
        if (!whole && engineIsLoose(player, car)) {
            return reachesEngine(on) ? null : line("too_far");
        }
        if (isByHand()) {
            return on == null ? line("engines_only") : EngineSwap.stuck(on, player);
        }
        return refusalToLift(player, car);
    }

    private boolean reachesEngine(Workpiece on) {
        Layout layout = on.layout();
        float[] at = layout.engineMount();
        return at != null && reaches(on.spot().toWorld(new float[] {at[0], at[1], at[2]}).add(0.0, 1.0, 0.0));
    }

    /** Why it can't lift all of {@code car}, or null if it can. */
    @Nullable
    public Component refusalToLift(@Nullable Player player, CarEntity car) {
        if (car == truck) {
            return line("itself");
        }
        if (car.isOnLift() || car.isStored() || car.isPassenger() || car.pluggedIn() != null || car instanceof CustomCar on && (on.isOnDyno() || on.workshop().crane.isOut())) {
            return line("held");
        }
        if (!car.getPassengers().isEmpty()) {
            return Component.translatable("lift.reikocars.get_out");
        }
        if (car.trailer() != null || car.towed() != null) {
            return Component.translatable("lift.reikocars.unhitch");
        }
        if (Math.abs(car.displaySpeed()) > 0.3) {
            return Component.translatable("lift.reikocars.rolling");
        }
        if (player != null && !car.canBeUsedBy(player) && !car.canManage(player)) {
            return Component.translatable("car.reikocars.locked");
        }
        if (car.mass() > lifts()) {
            return line("too_heavy", car.kindName(), Math.round(car.mass()), Math.round(lifts()));
        }
        return reaches(over(car, car.position()).add(0.0, RISE, 0.0)) ? null : line("too_far");
    }

    /** Hooks {@code car} up, and starts it on its way up. */
    public void lift(@Nullable ServerPlayer player, CarEntity car) {
        hung = car.getUUID();
        base = car.position();
        up = 0.0;
        wait = SWINGS;
        missing = 0;
        going = went = 1;
        car.setCranedBy(truck.getUUID());
        car.stopDead();
        truck.setRigging(rigging().lifting(car.getId(), Vec3.ZERO));
        noise(SoundEvents.CHAIN_PLACE, 1.0F, 0.6F);
        if (player != null) {
            CarAdvancements.award(player, "crane_lift");
        }
    }

    /** Somebody's sending the car on it up, or down again; or stopping it, if it's on its way. */
    private void press(ServerPlayer player) {
        if (going != 0) {
            going = 0;
            noise(SoundEvents.LEVER_CLICK, 0.6F, 0.7F);
            return;
        }
        boolean down = up >= RISE - 0.001 || up > 0.0 && went > 0;
        Component no = down ? blocked() : null;
        if (no != null) {
            say(player, no);
            return;
        }
        going = went = down ? -1 : 1;
        noise(SoundEvents.LEVER_CLICK, 0.6F, 1.1F);
    }

    // ---------------------------------------------------------------- as time goes by, on the server

    /** Whether {@code car} is one it's holding; true as well while there's no telling. */
    public boolean holds(CarEntity car) {
        return car.getUUID().equals(hung);
    }

    void tick() {
        Rigging rigging = rigging();
        if (rigging.isInHand()) {
            follow(rigging);
        }
        if (hung != null) {
            carry();
        }
    }

    /** Somebody's walking about with its hook. */
    private void follow(Rigging rigging) {
        Vec3 post = post();
        Entity who = truck.level().getEntity(rigging.holder());
        boolean gone = !(who instanceof Player player) || !player.isAlive() || player.isSpectator() || player.isPassenger() || post == null;
        double away = gone ? 0.0 : (rigging.hasEngine() ? hook(1.0F) : who.position()).subtract(post).horizontalDistance();
        if (!gone && away <= furthest() + (rigging.hasEngine() ? ROPE_LOADED : ROPE)) {
            return;
        }
        if (rigging.hasEngine() && who instanceof Player player) {
            letHang(player);
        } else if (rigging.hasEngine()) {
            truck.setRigging(rigging.hanging(truck.spot().toModel(nearest(truck.position()))));
        } else {
            stow();
        }
        if (!gone) {
            say((Player) who, line("end_of_rope"));
            noise(SoundEvents.CHAIN_FALL, 0.8F, 0.8F);
        }
    }

    private void carry() {
        CarEntity on = car();
        if (on == null) { // picked up, or still to be loaded
            if (++missing > PATIENCE) {
                hung = null;
                empty();
            }
            return;
        }
        missing = 0;
        if (!truck.getUUID().equals(on.cranedBy())) {
            hung = null;
            empty();
            return;
        }
        if (rigging().vehicle() != on.getId()) { // (they're numbered afresh every time they're loaded)
            truck.setRigging(rigging().lifting(on.getId(), Vec3.ZERO));
        }
        if (wait > 0) {
            wait--;
        } else if (going != 0) {
            move(on);
        }
        if (hung != null) {
            on.stopDead();
            on.setPos(base.x, base.y + up, base.z);
        }
    }

    private void move(CarEntity on) {
        double by = stat("winds");
        if (going > 0) {
            if (!truck.level().noBlockCollision(on, on.getBoundingBox().deflate(0.3, 0.0, 0.3).move(0.0, by + 0.02, 0.0)) || !truck.draw(stat("current"))) {
                going = 0;
                noise(SoundEvents.ANVIL_LAND, 0.2F, 1.8F);
                return;
            }
        } else {
            List<LivingEntity> under = under(on);
            if (!under.isEmpty()) {
                under.forEach(who -> say(who instanceof Player player ? player : null, Component.translatable("lift.reikocars.underneath")));
                going = 0;
                noise(SoundEvents.NOTE_BLOCK_BIT.value(), 1.0F, 1.4F);
                return;
            }
        }
        if (truck.tickCount % 20 == 0) {
            noise(ModSounds.CRANE_WINDS.get(), 0.7F, going > 0 ? 1.0F : 0.85F);
        }
        up = Mth.clamp(up + going * by, 0.0, RISE);
        if (up >= RISE) {
            going = 0;
            noise(SoundEvents.CHAIN_PLACE, 1.0F, 0.5F);
        } else if (up <= 0.0) {
            drop();
            empty();
            noise(SoundEvents.CHAIN_PLACE, 0.8F, 0.8F);
        }
    }

    /** Whoever'd be squashed if the car on it came down. */
    private List<LivingEntity> under(CarEntity on) {
        AABB box = on.getBoundingBox();
        return up < 0.05 ? List.of() : truck.level().getEntitiesOfClass(LivingEntity.class, new AABB(box.minX, base.y, box.minZ, box.maxX, box.minY - 0.01, box.maxZ), EntitySelector.NO_SPECTATORS);
    }

    @Nullable
    private Component blocked() {
        CarEntity on = car();
        return on == null || under(on).isEmpty() ? null : Component.translatable("lift.reikocars.underneath");
    }

    /** Lets go of the car, where it stood. */
    private void drop() {
        CarEntity on = car();
        if (on != null) {
            on.setPos(base.x, base.y, base.z);
            on.setCranedBy(null);
        }
        hung = null;
        up = 0.0;
        going = 0;
    }

    /** Something's gone on the truck, or come off it. */
    void fit() {
        if (part() == null && isOut()) {
            stow();
        }
    }

    /** It's on its way out: what's on it is let go of. */
    void spill() {
        if (hung != null) {
            drop();
        }
        for (ItemStack stack : engine().isEmpty() ? List.<ItemStack>of() : engine().items()) {
            truck.spawnAtLocation(stack, 0.6F);
        }
    }

    // ---------------------------------------------------------------- how it's bent, on a client

    /** How it'd be bent to have its hook where that is now. */
    private Boom.Pose wanted() {
        Vec3 hook = hook(1.0F);
        CustomPart part = part();
        float[] pivot = pivot();
        if (hook == null || part == null || pivot == null) {
            return Boom.Pose.STOWED;
        }
        Vec3 to = truck.spot().toModel(hook).subtract(pivot[0], pivot[1], pivot[2]);
        return Boom.of(part).towards((float) Math.toDegrees(Math.atan2(-to.x, -to.z)), to.horizontalDistance(), to.y + SHORTEST);
    }

    void clientTick() {
        before = now;
        legsBefore = legs;
        boolean out = isOut() && part() != null;
        Boom.Pose wanted = out ? wanted() : Boom.Pose.STOWED;
        if (!shown) { // (it was like that when it came in sight)
            shown = true;
            now = before = wanted;
            legs = legsBefore = out ? 1.0F : 0.0F;
            return;
        }
        legs = Mth.approach(legs, out ? 1.0F : 0.0F, 1.0F / 16.0F);
        float round = Mth.wrapDegrees(wanted.turn() - now.turn());
        boolean far = Math.abs(round) > 12.0F;
        float lift = far ? Math.max(wanted.lift(), CLEAR) : now.reach() > 4.0F && !out ? now.lift() : wanted.lift();
        float turn = now.lift() >= CLEAR - 2.0F || Math.abs(round) < 1.0F ? now.turn() + Mth.clamp(round, -TURNS, TURNS) : now.turn();
        float reach = far && out && wanted.reach() > now.reach() ? now.reach() : wanted.reach();
        now = new Boom.Pose(Mth.wrapDegrees(turn), Mth.approach(now.lift(), lift, LIFTS), Mth.approach(now.elbow(), wanted.elbow(), LIFTS * 2.0F), Mth.approach(now.reach(), reach, REACHES));
    }

    /** Whether any of it's out of its place, on a client. */
    public boolean isShowing() {
        return isOut() || now.lift() > 0.5F || Math.abs(now.turn()) > 0.5F;
    }

    float of(Opens what, float partialTick) {
        return switch (what) {
            case CRANE_TURN -> before.turn() + Mth.wrapDegrees(now.turn() - before.turn()) * partialTick;
            case CRANE_LIFT -> Mth.lerp(partialTick, before.lift(), now.lift());
            case CRANE_ELBOW -> Mth.lerp(partialTick, before.elbow(), now.elbow());
            case CRANE_REACH -> Mth.lerp(partialTick, before.reach(), now.reach());
            default -> Mth.lerp(partialTick, legsBefore, legs);
        };
    }

    /** Where the rope comes off the end of its boom, in the world, on a client. */
    @Nullable
    public Vec3 tip(float partialTick) {
        Leaf.Openings openings = what -> what.isShop() ? truck.workshop().of(what, partialTick) : 0.0F;
        Vector3f tip = ServiceLeaves.craneTip(truck.layout(), openings);
        if (tip == null) {
            return null;
        }
        PartPicker.Spot spot = new PartPicker.Spot(truck.getPosition(partialTick), Mth.rotLerp(partialTick, truck.yRotO, truck.getYRot()), 1.0 / 16.0, 0.0F, 0.0F, truck.stance().body(partialTick));
        return spot.toWorld(new float[] {tip.x, tip.y, tip.z});
    }

    // ---------------------------------------------------------------- saved

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if (hung != null) {
            tag.putUUID("Car", hung);
            ListTag at = new ListTag();
            at.add(DoubleTag.valueOf(base.x));
            at.add(DoubleTag.valueOf(base.y));
            at.add(DoubleTag.valueOf(base.z));
            tag.put("Base", at);
            tag.putDouble("Up", up);
            tag.putInt("Going", going);
            tag.putInt("Went", went);
        } else if (rigging().hasEngine()) {
            Build.CODEC.encodeStart(NbtOps.INSTANCE, rigging().engine()).result().ifPresent(engine -> tag.put("Engine", engine));
            tag.putFloat("Condition", condition);
            Service.save(tag, service);
            Vec3 at = rigging().isInHand() ? truck.spot().toModel(nearest(truck.position())) : rigging().at();
            tag.putFloat("X", (float) at.x);
            tag.putFloat("Y", (float) at.y);
            tag.putFloat("Z", (float) at.z);
            tag.putFloat("Turned", rigging().turned());
        }
        return tag;
    }

    void load(CompoundTag tag) {
        truck.setRigging(Rigging.STOWED);
        hung = tag.hasUUID("Car") ? tag.getUUID("Car") : null;
        if (hung != null) {
            ListTag at = tag.getList("Base", Tag.TAG_DOUBLE);
            base = new Vec3(at.getDouble(0), at.getDouble(1), at.getDouble(2));
            up = Mth.clamp(tag.getDouble("Up"), 0.0, RISE);
            going = tag.getInt("Going");
            went = tag.getInt("Went");
        } else if (tag.contains("Engine")) {
            Build engine = Build.CODEC.parse(NbtOps.INSTANCE, tag.get("Engine")).resultOrPartial().orElse(Build.EMPTY);
            condition = tag.getFloat("Condition");
            service = Service.load(tag);
            truck.setRigging(Rigging.STOWED.with(engine, tag.getFloat("Turned")).hanging(new Vec3(tag.getFloat("X"), tag.getFloat("Y"), tag.getFloat("Z"))));
        }
    }
}
