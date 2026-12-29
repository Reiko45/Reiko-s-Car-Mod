package com.reiko.cars.security;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What a custom car does about being stolen: an alarm that feels and hears more than the one it came with, a remote starter, what stops it
 * starting for just anybody, and what its dashcam saw while it was parked. What clients need to know is in one synced number.
 */
public final class CarSecurity {
    /** What's synced, a bit for each: running with nobody in it, and turned off from afar. */
    public static final int REMOTE = 1;
    public static final int CUT = 2;
    /** Kinds of alarm, and of immobilizer, as their parts' stats go. */
    public static final int SIREN = 1;
    public static final int PAGER = 2;
    public static final int TALKING = 3;
    public static final int KILL_SWITCH = 1;
    public static final int CHIP = 2;
    public static final int TRACKER = 3;

    /** How many places there are to hide a kill switch. */
    public static final int PLACES = 6;
    /** How far a key reaches with a two-way alarm in the car, in blocks. */
    public static final double LONG_FOB = 96.0;
    /** How near is too near, in blocks from its sides; how long till it says so, and how long after that till it's had enough, in ticks. */
    private static final double TOO_NEAR = 1.4;
    private static final int ASKS = 60;
    private static final int LOSES_PATIENCE = 160;
    private static final int KEPT = 16;

    private final CustomCar car;
    private int remoteTicks;
    /** Where its kill switch is, or -1 till anybody's looked. */
    private int hidden = -1;
    private final List<Incident> incidents = new ArrayList<>();
    /** How long each stranger's been standing too near. */
    private final Map<UUID, Integer> loitering = new HashMap<>();

    public CarSecurity(CustomCar car) {
        this.car = car;
    }

    /** Which alarm or immobilizer it has, or 0 for none: see {@link #SIREN} and {@link #KILL_SWITCH}. */
    public int kind(PartSlot slot) {
        CustomPart part = car.build().part(slot);
        return part == null ? 0 : (int) part.stat(slot == PartSlot.ALARM ? "alarm" : "immobilizer");
    }

    private boolean is(int flag) {
        return (car.securityFlags() & flag) != 0;
    }

    private void set(int flag, boolean on) {
        car.setSecurityFlags(on ? car.securityFlags() | flag : car.securityFlags() & ~flag);
    }

    /** Whether it's running with nobody in it, started from its key. */
    public boolean isRemoteOn() {
        return is(REMOTE);
    }

    /** Whether its engine's been turned off from afar. */
    public boolean isCut() {
        return is(CUT) && car.build().has(PartSlot.IMMOBILIZER);
    }

    /** How far from it its key works. */
    public double fobRange() {
        return kind(PartSlot.ALARM) >= PAGER ? LONG_FOB : com.reiko.cars.key.CarKeys.FOB_RANGE;
    }

    /** How long it'll go on running, in ticks. */
    public int remoteTicks() {
        return isRemoteOn() ? remoteTicks : 0;
    }

    /** Where its kill switch is, from 0 to {@link #PLACES}. */
    public int hidden() {
        if (hidden < 0) {
            hidden = car.getRandom().nextInt(PLACES);
        }
        return hidden;
    }

    public void hide(int place) {
        hidden = Math.floorMod(place, PLACES);
    }

    public List<Incident> incidents() {
        return List.copyOf(incidents);
    }

    public void forget() {
        incidents.clear();
    }

    // ---- remote start ----

    /** Starts it with nobody in it, or turns it off again; says why not if it won't. */
    @Nullable
    public Component startStop(ServerPlayer player) {
        if (isRemoteOn()) {
            stop();
            return null;
        }
        CustomPart starter = car.build().part(PartSlot.REMOTE_START);
        if (starter == null) {
            return Component.translatable("security.reikocars.no_remote");
        }
        if (car.getControllingPassenger() != null) {
            return Component.translatable("security.reikocars.somebodys_in_it");
        }
        if (isCut() || !car.canRun() || car.isBrokenDown() || !car.hasFuel() || car.isPassenger() || car.isOnDyno() || car.isInWater()) {
            chirp(0.7F);
            return Component.translatable(car.hasFuel() ? "security.reikocars.wont_start" : "security.reikocars.no_fuel");
        }
        remoteTicks = (int) (starter.stat("minutes") * 1200.0F);
        set(REMOTE, true);
        car.flashLights();
        car.playSound(car.startSound(), 1.0F, 1.0F);
        CarAdvancements.award(player, "remote_start");
        return null;
    }

    public void stop() {
        set(REMOTE, false);
        remoteTicks = 0;
    }

    // ---- from afar ----

    /** Turns its engine off, wherever it is, or lets it start again. */
    public void cut(ServerPlayer player, boolean off) {
        if (off == is(CUT)) {
            return;
        }
        boolean stolen = off && car.getControllingPassenger() instanceof Player driver && Theft.isThief(driver, car);
        set(CUT, off);
        if (off) {
            stop();
            car.playSound(ModSounds.ENGINE_DIES.get(), 0.9F, 1.0F);
            if (car.getControllingPassenger() instanceof ServerPlayer driver && driver != player) {
                driver.displayClientMessage(Component.translatable("security.reikocars.cut_off"), true);
            }
            if (stolen) {
                CarAdvancements.award(player, "foiled");
            }
        }
    }

    // ---- every tick ----

    /** On the server. */
    public void tick() {
        if (isRemoteOn()) {
            running();
        }
        if (is(CUT) && kind(PartSlot.IMMOBILIZER) != TRACKER) {
            set(CUT, false);
        }
        if (car.isHotwired() && kind(PartSlot.IMMOBILIZER) == TRACKER && car.tickCount % 1200 == 600) {
            Theft.tellOwner(car, Component.translatable("security.reikocars.on_the_move", car.kindName(), car.blockPosition().getX(), car.blockPosition().getY(), car.blockPosition().getZ()));
        }
        int alarm = kind(PartSlot.ALARM);
        if (alarm >= PAGER && car.tickCount % 10 == 0 && car.isLocked() && car.owner() != null && !car.alarmOn() && CarsConfig.get(CarsConfig.ALARM_SECONDS) > 0) {
            feel();
            if (alarm == TALKING) {
                look();
            }
        } else if (car.alarmOn() || !car.isLocked()) {
            loitering.clear();
        }
    }

    private void running() {
        boolean taken = car.getControllingPassenger() != null;
        if (taken || --remoteTicks <= 0 || !car.build().has(PartSlot.REMOTE_START) || !car.hasFuel() || !car.canRun() || car.isBrokenDown() || car.isPassenger() || car.isInWater()) {
            stop(); // (with the key in, whoever's got in takes over from it; without, that was that)
            if (!taken || !car.keyedIn()) {
                car.playSound(ModSounds.ENGINE_DIES.get(), 0.5F, 1.2F);
            }
            return;
        }
        car.setFuel(car.fuel() - CarsConfig.get(CarsConfig.IDLE_FUEL_USE) * (car.isElectric() ? 0.1 : 1.0));
    }

    /** Whether it's on the move without having been started: on the back of something, or on a rope. */
    private void feel() {
        Player mover = car.getVehicle() instanceof CarEntity carrier && carrier.getControllingPassenger() instanceof Player driver ? driver : null;
        if (mover != null && Theft.isThief(mover, car)) {
            CarSignals.triggerAlarm(car, mover, Incident.Kind.MOVED);
        }
    }

    /** Whether there's a stranger hanging about. */
    private void look() {
        Map<UUID, Integer> still = new HashMap<>();
        AABB near = car.getBoundingBox().inflate(TOO_NEAR, 0.6, TOO_NEAR);
        for (Player player : car.level().players()) {
            if (!near.intersects(player.getBoundingBox()) || player.isSpectator() || player.isCreative() || player.isPassenger() || !Theft.isThief(player, car)) {
                continue;
            }
            int ticks = loitering.getOrDefault(player.getUUID(), 0) + 10;
            still.put(player.getUUID(), ticks);
            if (ticks == ASKS) {
                Vec3 at = car.partPosition(PartSlot.ALARM);
                car.level().playSound(null, at.x, at.y, at.z, ModSounds.ALARM_ASKS.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
                player.displayClientMessage(Component.translatable("security.reikocars.step_away"), true);
                Theft.note(car, player, Incident.Kind.LINGERED);
                Theft.tellOwner(car, Component.translatable("security.reikocars.lingering", player.getDisplayName(), car.kindName()));
            } else if (ticks >= LOSES_PATIENCE) {
                CarSignals.triggerAlarm(car, player, Incident.Kind.LINGERED);
            }
        }
        loitering.clear();
        loitering.putAll(still);
    }

    /** It's been locked with its key, or unlocked. */
    public void keyed(boolean locked) {
        car.setStolen(false);
        if (car.build().has(PartSlot.ALARM)) {
            chirp(locked ? 1.0F : 1.25F);
        }
    }

    private void chirp(float pitch) {
        car.playSound(ModSounds.ALARM_CHIRP.get(), 0.8F, pitch);
    }

    // ---- what the dashcam saw ----

    /** Something's happened to it while it was parked. */
    void note(Incident.Kind kind, @Nullable Player who) {
        CustomPart camera = car.build().part(PartSlot.DASHCAM);
        if (camera == null || !car.hasCurrent()) {
            return;
        }
        long now = car.level().getGameTime();
        String name = who != null && sees(camera, who) ? who.getGameProfile().getName() : "";
        if (!incidents.isEmpty()) {
            Incident last = incidents.getLast();
            if (last.kind() == kind && last.who().equals(name) && now - last.time() < 200L) {
                return;
            }
        }
        incidents.add(new Incident(now, kind, name, car.blockPosition()));
        while (incidents.size() > KEPT) {
            incidents.removeFirst();
        }
        if (car.owner() != null && !name.isEmpty() && car.getServer() != null) {
            CarAdvancements.award(car.getServer().getPlayerList().getPlayer(car.owner()), "caught_on_camera");
        }
    }

    /** Whether they're in the picture: anywhere, for one that looks both ways; or ahead of it. (Anybody inside is.) */
    private boolean sees(CustomPart camera, Player who) {
        if (camera.stat("records") > 1.0F) {
            return true;
        }
        Vec3 to = who.position().subtract(car.position());
        return to.normalize().dot(car.forward()) > 0.25;
    }

    // ---- saved ----

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if (hidden >= 0) {
            tag.putInt("Hidden", hidden);
        }
        if (is(CUT)) {
            tag.putBoolean("Cut", true);
        }
        if (!incidents.isEmpty()) {
            ListTag list = new ListTag();
            incidents.forEach(incident -> list.add(incident.save()));
            tag.put("Seen", list);
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        hidden = tag.contains("Hidden") ? Math.floorMod(tag.getInt("Hidden"), PLACES) : -1;
        car.setSecurityFlags(tag.getBoolean("Cut") ? CUT : 0);
        incidents.clear();
        for (Tag each : tag.getList("Seen", Tag.TAG_COMPOUND)) {
            incidents.add(Incident.load((CompoundTag) each));
        }
    }
}
