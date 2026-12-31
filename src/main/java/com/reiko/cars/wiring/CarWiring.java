package com.reiko.cars.wiring;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.car.Headlights;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModParticles;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The current in a custom car's wires, on the server: which switches are on, and what that runs. Every tick it goes round the circuits in
 * its fuse box. More than a fuse takes blows it; more than a wire takes, with a fuse in that lets it, heats that up until it burns through.
 *
 * <p>What the driver's feet and thumb are doing comes from their client (see {@link #BRAKE} and the others here).
 */
public final class CarWiring {
    /** What the driver's client says they're doing, a bit for each. */
    public static final int BRAKE = 1;
    public static final int REVERSE = 2;
    public static final int HORN = 4;

    /** Blinking circuits are on this many ticks, and off as many. */
    public static final int BLINK = 8;
    /** How long something that moves draws current for, in ticks. */
    private static final int MOVING = 30;
    /** How many ticks a fuse takes to go. */
    private static final int BLOWS = 5;
    /** What one amp takes out of the battery: see {@link CustomCar#draw}. */
    private static final double AMP = 0.0012;
    /** How long the key fob's circuit stays on, and somebody getting in or out has the door open. */
    private static final int FOB = 200;
    private static final int GETTING_IN = 20;

    private final CustomCar car;
    /** The switches that stay where they're put, and are on; and those somebody's holding down, until when at least, and who. */
    private int thrown;
    private int held;
    private final int[] heldUntil = new int[Source.SWITCHES];
    @Nullable
    private UUID holder;
    private int pedals;
    private int fobUntil;
    private int doorUntil;
    private int riders;
    private boolean dark;

    // For each circuit: whether it was on a tick ago and since when, how long its fuse has had too much, and how hot its wire is, 0 to 1.
    private int were;
    private final int[] since = new int[Wiring.CIRCUITS];
    private final int[] strain = new int[Wiring.CIRCUITS];
    private final float[] heat = new float[Wiring.CIRCUITS];
    private boolean started;

    public CarWiring(CustomCar car) {
        this.car = car;
    }

    // ---- hands and feet ----

    /** Somebody's hand on switch {@code index}: it goes over, or if it's one that springs back, stays on until they let go. */
    public void press(ServerPlayer player, int index) {
        if (index < 0 || index >= Wiring.switches(car)) {
            return;
        }
        boolean on;
        if (car.wiring().springs(index)) {
            held |= 1 << index;
            heldUntil[index] = car.tickCount + 4; // (or a quick press would be over before anything heard of it)
            holder = player.getUUID();
            on = true;
        } else {
            thrown ^= 1 << index;
            on = (thrown & 1 << index) != 0;
        }
        click(index, on);
    }

    public void release(int index) {
        if (index >= 0 && index < Source.SWITCHES && (held & 1 << index) != 0) {
            heldUntil[index] = Math.max(heldUntil[index], car.tickCount);
            letGo |= 1 << index;
        }
    }

    /** The ones that have been let go of, and are only on for as long as it takes to notice. */
    private int letGo;

    private void click(int index, boolean on) {
        CustomPart panel = car.build().part(PartSlot.SWITCH_PANEL);
        Vec3 at = panel != null ? car.partPosition(PartSlot.SWITCH_PANEL) : car.ownDash().position(car.ownDash().switchFor(index));
        SoundEvent sound = panel != null && panel.is("switches_touch") ? ModSounds.SWITCH_BEEP.get() : ModSounds.SWITCH_CLICK.get();
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, 0.35F, on ? 1.1F : 0.95F);
    }

    /** What the driver's doing: {@link #BRAKE}, {@link #REVERSE} and {@link #HORN}. */
    public void pedals(int doing) {
        pedals = doing;
    }

    /** It's just been unlocked with its key, or locked. */
    public void fob(boolean unlocked) {
        if (unlocked) {
            fobUntil = car.tickCount + FOB;
            return;
        }
        fobUntil = 0;
        Wiring wiring = car.wiring();
        for (int i = 0; i < Wiring.box(car); i++) {
            if (wiring.circuit(i).source() == Source.KEY_FOB && wiring.circuit(i).isLive() && car.hasCurrent()) {
                put(wiring.circuit(i), false);
            }
        }
    }

    public int thrown() {
        return thrown;
    }

    /** From what was saved. */
    public void setThrown(int switches) {
        thrown = switches;
    }

    // ---- the current ----

    /** Every tick, on the server. */
    public void tick() {
        int on = sources();
        car.setSources(on);
        int box = Wiring.box(car);
        Wiring wiring = car.wiring();
        int powered = 0;
        int drawn = 0;
        boolean limits = CarsConfig.get(CarsConfig.FUSES_BLOW);
        boolean current = box > 0 && !wiring.circuits().isEmpty() && car.hasCurrent();
        int fitted = current ? Device.on(car) : 0;
        for (int i = 0; i < Wiring.CIRCUITS; i++) {
            Circuit circuit = i < box ? wiring.circuit(i) : Circuit.EMPTY;
            boolean was = (were & 1 << i) != 0;
            boolean live = current && circuit.isLive() && Wiring.has(car, circuit.source());
            boolean turned = live && (on & circuit.source().bit()) != 0;
            heat[i] = Math.max(0.0F, heat[i] - 0.004F);
            if (!turned) {
                since[i] = 0;
                strain[i] = 0;
            } else {
                since[i]++;
            }
            boolean lit = turned && (!circuit.flash() || car.tickCount / BLINK % 2 == 0);
            if (lit && !was) {
                rise(circuit);
            } else if (!lit && was && live) {
                fall(circuit);
            }
            were = lit ? were | 1 << i : were & ~(1 << i);
            if (!turned) {
                continue;
            }
            int amps = 0;
            for (Device device : Device.ALL) {
                if (circuit.works(device) && (fitted & device.bit()) != 0 && (!device.moves || device == Device.HAZARDS || circuit.flash() || since[i] < MOVING)) {
                    amps += device.amps(car);
                }
            }
            if (limits && amps > circuit.fuse() && ++strain[i] > BLOWS) {
                blow(i, circuit, amps);
                continue;
            }
            if (limits && amps > circuit.rating() && circuit.fuse() > circuit.rating()) {
                heat[i] += 0.008F + 0.012F * (amps / (float) circuit.rating() - 1.0F);
                if (heat[i] >= 1.0F) {
                    burn(i, circuit, amps);
                    continue;
                }
                if (heat[i] > 0.35F && car.tickCount % 3 == 0) {
                    puff(ParticleTypes.SMOKE, heat[i] > 0.7F ? 4 : 1);
                }
            }
            if (lit) {
                powered |= circuit.devices() & fitted;
                drawn += amps;
            }
        }
        started = true;
        car.setPowered(powered);
        if (drawn > 0) {
            car.draw(drawn * AMP);
        }
        run(powered);
    }

    private int sources() {
        int count = Wiring.switches(car);
        int now = car.tickCount;
        if (letGo != 0 || held != 0) {
            Player hand = holder == null || car.getServer() == null ? null : car.getServer().getPlayerList().getPlayer(holder);
            boolean gone = hand == null || hand.getVehicle() != car && (hand.level() != car.level() || hand.distanceToSqr(car) > 100.0);
            for (int i = 0; i < Source.SWITCHES; i++) {
                if (((letGo & 1 << i) != 0 || gone) && now >= heldUntil[i]) {
                    held &= ~(1 << i);
                    letGo &= ~(1 << i);
                }
            }
        }
        int springs = car.wiring().springs();
        int on = (thrown & ~springs | held & springs) & (1 << count) - 1;
        boolean running = car.isEngineRunning();
        if (now % 5 == 0) {
            dark = running && Headlights.isDark(car.level(), car.blockPosition().above(), dark);
        }
        if (!(car.getControllingPassenger() instanceof Player)) {
            pedals = 0;
        }
        if (car.getPassengers().size() != riders) {
            riders = car.getPassengers().size();
            doorUntil = started ? now + GETTING_IN : 0;
        }
        on |= running ? Source.IGNITION.bit() : 0;
        on |= running && dark ? Source.HEADLIGHTS.bit() : 0;
        on |= (pedals & BRAKE) != 0 ? Source.BRAKE.bit() : 0;
        on |= (pedals & REVERSE) != 0 ? Source.REVERSE.bit() : 0;
        on |= (pedals & HORN) != 0 ? Source.HORN_BUTTON.bit() : 0;
        on |= car.openings().anyDoor() || now < doorUntil ? Source.DOOR.bit() : 0;
        on |= now < fobUntil ? Source.KEY_FOB.bit() : 0;
        on |= car.alarmOn() ? Source.ALARM.bit() : 0;
        return on;
    }

    /** Whether what it works goes over at each press, rather than one way while it's on and back when it's off. */
    private boolean isPulse(Circuit circuit) {
        return !circuit.flash() && circuit.source().isSwitch() && car.wiring().springs(circuit.source().ordinal());
    }

    /** Current's just come on in {@code circuit}. (Not when the car's only just been loaded, with it on.) */
    private void rise(Circuit circuit) {
        if (!started) {
            return;
        }
        if (!isPulse(circuit)) {
            put(circuit, true);
            return;
        }
        for (Device device : Device.ALL) {
            if (device.moves && circuit.works(device) && device.isOn(car)) {
                car.work(device, !car.isOut(device));
            }
        }
    }

    private void fall(Circuit circuit) {
        if (!isPulse(circuit) && circuit.source() != Source.KEY_FOB) {
            put(circuit, false);
        }
    }

    private void put(Circuit circuit, boolean out) {
        for (Device device : Device.ALL) {
            if (device.moves && circuit.works(device) && device.isOn(car) && car.isOut(device) != out) {
                car.work(device, out);
            }
        }
    }

    // ---- too much of it ----

    private void blow(int index, Circuit circuit, int amps) {
        car.setWiring(car.wiring().with(index, circuit.withState(Circuit.State.BLOWN)));
        strain[index] = 0;
        were &= ~(1 << index);
        boolean breakers = Wiring.hasBreakers(car);
        noise(breakers ? ModSounds.BREAKER_TRIP.get() : ModSounds.FUSE_BLOW.get(), breakers ? 0.7F : 0.9F);
        if (!breakers) {
            puff(ModParticles.METAL_SPARK.get(), 7);
            puff(ParticleTypes.SMOKE, 4);
        }
        tell(Component.translatable(breakers ? "custom.reikocars.wiring.tripped" : "custom.reikocars.wiring.blown", circuit.fuse(), names(circuit), amps));
        award(breakers ? null : "blew_fuse");
    }

    private void burn(int index, Circuit circuit, int amps) {
        car.setWiring(car.wiring().with(index, circuit.withState(Circuit.State.BURNT)));
        heat[index] = 0.0F;
        were &= ~(1 << index);
        noise(SoundEvents.FIRECHARGE_USE, 0.6F);
        noise(ModSounds.FUSE_BLOW.get(), 0.9F);
        puff(ParticleTypes.FLAME, 10);
        puff(ParticleTypes.LARGE_SMOKE, 12);
        tell(Component.translatable("custom.reikocars.wiring.burnt", names(circuit), amps, circuit.rating()));
        award("burnt_wire");
    }

    private Component names(Circuit circuit) {
        return names(car, circuit.devices());
    }

    /** "Train Horns, Smoke Machine", for as many of {@code devices} as {@code car} has. */
    public static Component names(CustomCar car, int devices) {
        net.minecraft.network.chat.MutableComponent out = Component.empty();
        boolean first = true;
        for (Device device : Device.ALL) {
            if ((devices & device.bit()) != 0 && device.isOn(car)) {
                out.append(first ? "" : ", ").append(device.displayName(car));
                first = false;
            }
        }
        return out;
    }

    private void noise(SoundEvent sound, float volume) {
        Vec3 at = car.partPosition(PartSlot.FUSE_BOX);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, 0.95F + car.getRandom().nextFloat() * 0.1F);
    }

    private void puff(ParticleOptions what, int count) {
        if (car.level() instanceof ServerLevel level) {
            Vec3 at = car.partPosition(PartSlot.FUSE_BOX);
            level.sendParticles(what, at.x, at.y, at.z, count, 0.06, 0.05, 0.06, 0.02);
        }
    }

    /** Whoever's in it that could care, and whoever had their hand on a switch. */
    private void tell(Component message) {
        List<ServerPlayer> near = new ArrayList<>();
        car.getPassengers().forEach(rider -> {
            if (rider instanceof ServerPlayer player) {
                near.add(player);
            }
        });
        if (near.isEmpty() && car.level() instanceof ServerLevel level) {
            level.players().stream().filter(player -> player.distanceToSqr(car) < 64.0).forEach(near::add);
        }
        near.forEach(player -> player.displayClientMessage(message, true));
    }

    private void award(@Nullable String event) {
        if (event != null && car.getControllingPassenger() instanceof ServerPlayer driver) {
            CarAdvancements.award(driver, event);
        }
    }

    // ---- what it does to everyone else ----

    private void run(int powered) {
        if ((powered & Device.CAR_HORN.bit()) != 0) {
            car.soundOwnHorn();
        }
        if (car.tickCount % 10 != 0 || !(car.level() instanceof ServerLevel level)) {
            return;
        }
        if ((powered & Device.HORN.bit()) != 0) {
            CustomPart horn = car.build().part(PartSlot.HORN);
            if (!horn.is("horn_beeper")) {
                scare(level, horn.stat("loud") * 4.0, true);
            }
            if (horn.is("horn_train")) {
                award("train_horn");
            }
        }
        if ((powered & Device.SMOKE.bit()) != 0 && car.build().part(PartSlot.SMOKE_MAKER).stat("hides") > 0.0F) {
            hide(level);
        }
    }

    /** A loud enough horn, or a siren, gets animals and villagers out of the road, and if it {@code rattles} things, sets off the odd alarm. */
    public void scare(ServerLevel level, double reach, boolean rattles) {
        level.gameEvent(car, GameEvent.INSTRUMENT_PLAY, car.position());
        for (PathfinderMob mob : level.getEntitiesOfClass(PathfinderMob.class, car.getBoundingBox().inflate(reach, 4.0, reach),
                mob -> (mob instanceof Animal || mob instanceof AbstractVillager) && !mob.isPassenger() && !mob.isLeashed())) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 12, 5, car.position());
            if (away != null) {
                mob.getNavigation().moveTo(away.x, away.y, away.z, 1.5);
            }
        }
        if (rattles && reach >= 16.0 && CarsConfig.get(CarsConfig.BASS_ALARMS)) {
            for (com.reiko.cars.car.CarEntity other : level.getEntitiesOfClass(com.reiko.cars.car.CarEntity.class, car.getBoundingBox().inflate(reach * 0.5), other -> other != car)) {
                CarSignals.rattleAlarm(other);
            }
        }
    }

    /** What's after somebody in the car, from behind it, loses them in the smoke. */
    private void hide(ServerLevel level) {
        Vec3 back = car.forward().scale(-1.0);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, car.getBoundingBox().inflate(24.0, 6.0, 24.0), mob -> mob.getTarget() != null && mob.getTarget().getVehicle() == car)) {
            Vec3 to = mob.position().subtract(car.position());
            if (to.length() > 4.0 && to.normalize().dot(back) > 0.3) {
                mob.setTarget(null);
                mob.getNavigation().stop();
                award("smoke_screen");
            }
        }
    }
}
