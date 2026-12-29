package com.reiko.cars.emergency;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/**
 * Whoever's in the back: lying on an ambulance's stretcher, getting better, or behind the bars of a police car's cell. They ride along as
 * a passenger that takes up no seat. A first aid locker holds nobody, and looks after everyone aboard instead.
 */
public final class Patients {
    /** What the parts' "aid" number means. */
    static final int FIRST_AID = 1;
    private static final int LIFE_SUPPORT = 3;
    private static final int CELL = 4;
    /** How far off somebody can be to be loaded, in blocks; and on a lead. */
    private static final double REACH = 5.0;
    private static final double LEAD_REACH = 10.0;
    /** The biggest that fits on a stretcher, and in a cell, in blocks: across, and tall. */
    private static final float WIDE = 1.45F;
    private static final float TALL = 2.4F;
    /** How often they get half a heart back, in ticks: aboard with a first aid locker, on a stretcher, and on life support. */
    private static final int LOCKER_EVERY = 100;
    private static final int STRETCHER_EVERY = 40;
    private static final int LIFE_SUPPORT_EVERY = 10;
    /** What a bandage from the locker does, in half hearts, and how long till there's another ready. */
    private static final float BANDAGE = 6.0F;
    private static final int BANDAGE_EVERY = 400;
    /** How far a stretcher's pad and a cell's bench are above the floor, in pixels: see custom_emergency.py. */
    private static final float PAD = 5.4F;
    private static final float BENCH = 6.6F;
    /** And how high the cell is, where there's no roof over it. */
    private static final float CAGE = 19.8F;

    private final CustomCar car;
    /** Since when they've been missing, on the server: they've got out, if it's been long enough. */
    private int missing;
    private boolean gotOut;
    /** Which way the car was turned when it last carried them. */
    private float turnedTo = Float.NaN;
    private int bandageAt = -BANDAGE_EVERY;
    /** How hurt they were when they were loaded, for whoever loaded them; and whether everybody's been told that they're better. */
    private float hurt;
    private boolean toldBetter;
    /** The player who's being held lying down, to be let up again. */
    @Nullable
    private Player lying;

    Patients(CustomCar car) {
        this.car = car;
    }

    private int aid() {
        CustomPart part = car.build().part(PartSlot.RESCUE);
        return part == null ? 0 : (int) part.stat("aid");
    }

    /** Whether it's a cell that's back there. */
    public boolean isCell() {
        return aid() == CELL;
    }

    /** Whether there's somewhere in it for somebody, rather than a locker of bandages. */
    public boolean isRoom() {
        return aid() > FIRST_AID;
    }

    // ---- who's in it ----

    /** Whether {@code passenger} is the one in the back, rather than in a seat. */
    public boolean is(Entity passenger) {
        Optional<UUID> id = car.patient();
        return id.isPresent() && id.get().equals(passenger.getUUID());
    }

    /** Whoever's in the back, if anybody is. */
    @Nullable
    public LivingEntity aboard() {
        if (car.patient().isEmpty()) {
            return null;
        }
        for (Entity passenger : car.getPassengers()) {
            if (passenger instanceof LivingEntity living && is(passenger)) {
                return living;
            }
        }
        return null;
    }

    /** Whether {@code entity} would lie down on a stretcher: two legs do, four stand on it. */
    public static boolean lies(LivingEntity entity) {
        return !(entity instanceof Animal) && entity.getType().getHeight() > entity.getType().getWidth() * 1.7F;
    }

    /** Whether the one in the back is lying down. */
    public boolean isLying(LivingEntity patient) {
        return aid() != CELL && lies(patient);
    }

    /** Whether {@code mob} can go in the back at all: not what's too big, or won't stay put. */
    private boolean takes(Mob mob) {
        return mob.isAlive() && !mob.isPassenger() && !mob.isVehicle() && mob.getBbWidth() <= WIDE && mob.getBbHeight() <= TALL && !mob.getType().is(Tags.EntityTypes.BOSSES)
                && !mob.getType().is(Tags.EntityTypes.CAPTURING_NOT_SUPPORTED) && !mob.getType().is(Tags.EntityTypes.TELEPORTING_NOT_SUPPORTED) && !(mob instanceof net.minecraft.world.entity.monster.EnderMan)
                && (isCell() || !(mob instanceof Enemy) || mob instanceof net.minecraft.world.entity.monster.ZombieVillager);
    }

    /** Who {@code player} would load: whoever's on their lead, or else the nearest there is. */
    @Nullable
    private Mob nearest(Player player) {
        List<Mob> near = car.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(LEAD_REACH), this::takes);
        Mob led = near.stream().filter(mob -> mob.getLeashHolder() == player).min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        return led != null ? led : near.stream().filter(mob -> !mob.isLeashed() && mob.distanceTo(player) <= REACH && mob.hasLineOfSight(player))
                .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
    }

    // ---- hands on it ----

    /** Somebody's bare hand on it: loads somebody, or lets them out; {@code self}, they get in it themselves. */
    void use(ServerPlayer player, boolean self) {
        if (aid() == FIRST_AID) {
            bandage(player);
            return;
        }
        LivingEntity aboard = aboard();
        if (aboard != null) {
            if (aboard != player) {
                letOut(player);
            }
            return;
        }
        LivingEntity patient = self ? player : nearest(player);
        if (patient == null) {
            player.displayClientMessage(Component.translatable(isCell() ? "duty.reikocars.nobody_to_hold" : "duty.reikocars.nobody_to_load"), true);
            return;
        }
        load(patient, player);
    }

    /** Puts {@code patient} in the back. False if they won't go. */
    public boolean load(LivingEntity patient, @Nullable ServerPlayer by) {
        if (aid() <= FIRST_AID || aboard() != null) {
            return false;
        }
        if (patient instanceof Mob mob && mob.isLeashed()) {
            mob.dropLeash(true, by == null || !by.hasInfiniteMaterials());
        }
        patient.stopRiding();
        car.setPatient(Optional.of(patient.getUUID()));
        if (!patient.startRiding(car, true)) {
            car.setPatient(Optional.empty());
            return false;
        }
        missing = 0;
        gotOut = false;
        hurt = patient.getHealth() / patient.getMaxHealth();
        toldBetter = hurt >= 1.0F;
        noise(isCell() ? ModSounds.CELL_SHUT.get() : ModSounds.STRETCHER.get(), 1.0F);
        if (by != null) {
            by.displayClientMessage(patient == by ? Component.translatable(isCell() ? "duty.reikocars.in_cell_yourself" : "duty.reikocars.lie_down")
                    : Component.translatable(isCell() ? "duty.reikocars.locked_up" : "duty.reikocars.loaded", patient.getDisplayName()), true);
            if (isCell() && patient instanceof Enemy) {
                CarAdvancements.award(by, "arrest");
            }
        }
        return true;
    }

    /** Lets whoever's in the back out, behind the car. */
    public void letOut(@Nullable ServerPlayer by) {
        LivingEntity aboard = aboard();
        if (aboard != null) {
            boolean cell = isCell();
            aboard.stopRiding();
            noise(cell ? ModSounds.CELL_SHUT.get() : ModSounds.STRETCHER.get(), 1.15F);
            if (by != null) {
                by.displayClientMessage(Component.translatable(cell ? "duty.reikocars.let_go" : "duty.reikocars.unloaded", aboard.getDisplayName()), true);
            }
        }
        car.setPatient(Optional.empty());
    }

    /** From the locker: a bandage, for whoever's asked. */
    private void bandage(ServerPlayer player) {
        int wait = bandageAt + BANDAGE_EVERY - car.tickCount;
        if (player.getHealth() >= player.getMaxHealth()) {
            player.displayClientMessage(Component.translatable("duty.reikocars.not_hurt"), true);
        } else if (wait > 0) {
            player.displayClientMessage(Component.translatable("duty.reikocars.no_bandage", Mth.ceil(wait / 20.0F)), true);
        } else {
            bandageAt = car.tickCount;
            player.heal(BANDAGE);
            hearts(player, 5);
            noise(SoundEvents.WOOL_PLACE, 1.4F);
            player.displayClientMessage(Component.translatable("duty.reikocars.bandaged"), true);
        }
    }

    private void noise(SoundEvent sound, float pitch) {
        Vec3 at = car.partPosition(PartSlot.RESCUE);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, 0.8F, pitch);
    }

    private static void hearts(LivingEntity at, int count) {
        if (at.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.getX(), at.getY() + at.getBbHeight() * 0.7 + 0.3, at.getZ(), count, 0.25, 0.2, 0.25, 0.0);
        }
    }

    /** Where they get out: behind it, or beside it if there's something there. */
    public Vec3 outside(LivingEntity patient) {
        Vec3 back = car.forward().scale(-1.0);
        Vec3 side = back.cross(new Vec3(0.0, 1.0, 0.0));
        double length = car.length() / 2.0 + patient.getBbWidth() / 2.0 + 0.3;
        double width = car.frame().width / 16.0 + patient.getBbWidth() / 2.0 + 0.3;
        List<Vec3> spots = new ArrayList<>();
        for (Vec3 way : new Vec3[] {back.scale(length), side.scale(width).add(back), side.scale(-width).add(back), back.scale(-length)}) {
            for (double up : new double[] {0.0, 1.0, -1.0}) {
                spots.add(car.position().add(way).add(0.0, up + 0.05, 0.0));
            }
        }
        for (Vec3 spot : spots) {
            AABB room = patient.getType().getDimensions().makeBoundingBox(spot);
            if (car.level().noCollision(patient, room) && !car.level().noCollision(patient, room.move(0.0, -1.1, 0.0))) {
                return spot;
            }
        }
        return car.position().add(0.0, car.getBbHeight(), 0.0);
    }

    // ---- where they are ----

    /** How much smaller {@code patient} is drawn, to fit. */
    public float scale(LivingEntity patient) {
        if (isLying(patient)) {
            return Mth.clamp((Math.min(25.0F, car.frame().rearLength() - 1.6F) - 0.6F) / 16.0F / Math.max(0.1F, patient.getBbHeight() < 0.5F ? patient.getType().getHeight() : patient.getBbHeight()),
                    0.6F, 1.0F);
        }
        float[] floor = floor(0.0F, 0.0F, 6.0F);
        boolean open = car.build().has(PartSlot.REAR_BODY, "rear_bed") || car.build().has(PartSlot.REAR_BODY, "rear_flatbed") || car.build().has(PartSlot.REAR_BODY, "rear_ambulance");
        float room = open ? isCell() && !car.build().has(PartSlot.REAR_BODY, "rear_ambulance") ? CAGE : 40.0F : car.frame().roof + car.layout().rise(floor[2]) - floor[1] - 1.2F;
        float tall = patient.getType().getHeight() * 16.0F - (sits(patient) ? 11.0F - BENCH : -(isCell() ? 0.5F : PAD));
        return Mth.clamp(room / tall, 0.45F, 1.0F);
    }

    /** Whether the one in the cell sits on its bench. */
    private static boolean sits(LivingEntity patient) {
        return patient instanceof Player || patient instanceof Enemy && lies(patient);
    }

    /** A point in the part's own pixels, in the car's. */
    private float[] floor(float x, float y, float z) {
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot == PartSlot.RESCUE) {
                return car.layout().point(piece, x, y, z);
            }
        }
        return new float[] {x, y + car.frame().floor, z + car.frame().bulkhead};
    }

    /** Puts them where they lie, with their head on the pillow, or sit. */
    public void position(LivingEntity patient, Entity.MoveFunction move) {
        float scale = scale(patient);
        float[] at = isLying(patient) ? floor(0.0F, PAD, 1.6F) : !isCell() ? floor(0.0F, PAD, 11.0F) : sits(patient) ? floor(0.0F, BENCH - 11.0F * scale, 3.4F) : floor(0.0F, 0.6F, 6.0F);
        Vec3 spot = PartPicker.toWorld(car, at);
        move.accept(patient, spot.x, spot.y, spot.z);
        // They turn with the car, if they're looking out of their own eyes.
        if (patient instanceof Player && patient.level().isClientSide) {
            if (Float.isNaN(turnedTo)) { // (they've only just got in: on their back, or on the bench, looking out behind)
                patient.setYRot(car.getYRot() + 180.0F);
                patient.setXRot(isLying(patient) ? -10.0F : 0.0F);
                patient.setYHeadRot(patient.getYRot());
                patient.yRotO = patient.yHeadRotO = patient.getYRot();
                patient.xRotO = patient.getXRot();
            } else {
                float turned = Mth.wrapDegrees(car.getYRot() - turnedTo);
                patient.setYRot(patient.getYRot() + turned);
                patient.setYHeadRot(patient.getYHeadRot() + turned);
            }
        }
        turnedTo = car.getYRot();
        float yaw = isLying(patient) || isCell() ? car.getYRot() + 180.0F : car.getYRot(); // (feet to the back doors, or facing them)
        boolean first = Math.abs(Mth.wrapDegrees(patient.yBodyRot - yaw)) > 60.0F;
        patient.setYBodyRot(yaw);
        if (first) {
            patient.yBodyRotO = yaw;
        }
        if (!(patient instanceof Player)) {
            patient.setYRot(yaw);
            patient.setXRot(0.0F);
            patient.setYHeadRot(yaw);
            if (first) {
                patient.yRotO = patient.yHeadRotO = yaw;
            }
        }
    }

    // ---- every tick ----

    /** On both sides: they lie down, and stay there. */
    void tick() {
        LivingEntity aboard = aboard();
        Player down = aboard instanceof Player player && isLying(aboard) ? player : null;
        if (lying != null && lying != down) {
            lying.setForcedPose(null);
        }
        lying = down;
        if (down != null) {
            down.setForcedPose(Pose.SLEEPING);
        }
    }

    void serverTick() {
        int aid = aid();
        if (aid == 0) {
            return;
        }
        if (aid == FIRST_AID) {
            if (car.tickCount % LOCKER_EVERY == 0) {
                for (Entity passenger : car.getPassengers()) {
                    if (passenger instanceof LivingEntity living && !(passenger instanceof CarEntity) && living.getHealth() < living.getMaxHealth()) {
                        living.heal(1.0F);
                        hearts(living, 1);
                    }
                }
            }
            return;
        }
        LivingEntity aboard = aboard();
        if (aboard == null) {
            if (car.patient().isPresent() && (gotOut || ++missing > 40)) { // (just loaded, they may not be back in it yet)
                car.setPatient(Optional.empty());
            }
            return;
        }
        missing = 0;
        gotOut = false;
        if (aboard instanceof Mob mob) {
            mob.setTarget(null);
            mob.getNavigation().stop();
            if (isLying(mob)) {
                mob.setPose(Pose.SLEEPING);
            }
        }
        if (aid == CELL) {
            aboard.clearFire(); // (there's a roof over them, whatever the sun thinks)
            return;
        }
        boolean machines = aid == LIFE_SUPPORT && car.draw(car.build().part(PartSlot.RESCUE).stat("current"));
        aboard.clearFire();
        if (machines) {
            for (MobEffectInstance effect : List.copyOf(aboard.getActiveEffects())) {
                if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                    aboard.removeEffect(effect.getEffect());
                }
            }
            if (aboard instanceof Player player && car.tickCount % 40 == 0) {
                player.getFoodData().eat(1, 0.5F); // (there's something in the drip)
            }
            if (car.tickCount % 24 == 0) {
                noise(ModSounds.MONITOR_BEEP.get(), 0.9F + 0.2F * aboard.getHealth() / aboard.getMaxHealth());
            }
        }
        if (car.tickCount % (machines ? LIFE_SUPPORT_EVERY : STRETCHER_EVERY) == 0 && aboard.getHealth() < aboard.getMaxHealth()) {
            aboard.heal(1.0F);
            hearts(aboard, 1);
        }
        if (!toldBetter && aboard.getHealth() >= aboard.getMaxHealth()) {
            toldBetter = true;
            if (car.getControllingPassenger() instanceof ServerPlayer driver) {
                driver.displayClientMessage(Component.translatable("duty.reikocars.all_better", aboard.getDisplayName()), true);
                if (hurt <= 0.5F) {
                    CarAdvancements.award(driver, "patient");
                }
            }
        }
    }

    /** They've got out, however they did it: they can stand up again. */
    public void gone(Entity passenger) {
        if (is(passenger)) {
            if (passenger instanceof Mob mob && mob.hasPose(Pose.SLEEPING)) {
                mob.setPose(Pose.STANDING);
            }
            if (passenger instanceof Player player) {
                player.setForcedPose(null);
            }
            lying = null;
            gotOut = true;
            turnedTo = Float.NaN;
        }
    }
}
