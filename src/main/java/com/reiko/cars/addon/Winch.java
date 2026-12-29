package com.reiko.cars.addon;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The winch on a truck's nose. Its hook comes off in a player's hand, and goes on a vehicle or on a block; reeling in then pulls
 * that vehicle to the truck, or the truck to the block (or to a vehicle a good deal heavier than itself). A block that's in the
 * way of what it's pulling is no trouble if the rope goes up over it.
 *
 * <p>Whoever's game moves a vehicle works out the pull on it: the server for one that's parked, and its driver's own game for one
 * with somebody at the wheel. The rest (the rope's reach, the battery, who may hook what to what) is the server's.
 */
public final class Winch {
    /** What a winch with a {@code haul} of 1 can move, in kilos. */
    public static final double KILOS = 2500.0;
    /** How near to the winch it pulls the hook, in blocks, and how much further out than it reaches the rope gives before it lets go. */
    private static final double HOME = 1.4;
    private static final double GIVE = 2.0;
    /** How much further off than its rope reaches somebody can stand and still hear about it, in blocks. */
    private static final double NEAR = 4.0;
    /** As good as there, in blocks. */
    private static final double CLOSE = 0.02;
    /** How much heavier than the truck a vehicle has to be for the truck to be what moves. */
    private static final double HEAVIER = 1.6;
    /** How much of what it can move it still moves at full speed, and how fast it goes with all of it. */
    private static final double EASY = 0.4;
    private static final double STRAINING = 0.35;
    /** How long a turn of the handle lasts, in ticks. */
    private static final int TURN = 12;
    /** How far (in blocks) something's pulled before it counts as a rescue. */
    private static final double RESCUE = 8.0;

    private final CustomCar truck;
    /** What's left of a turn of the handle, on the server. */
    private int turning;
    private double pulled;
    /** Who set it going last. */
    @Nullable
    private UUID winder;
    // Where it pulls something from: whether that's getting anywhere, or has to be lifted over what's in its way.
    @Nullable
    private Vec3 before;
    private double expected;
    private int lifting;

    public Winch(CustomCar truck) {
        this.truck = truck;
    }

    // ---- what it is ----

    @Nullable
    private Fitted fitted() {
        return truck.build().get(PartSlot.WINCH);
    }

    private float stat(String name) {
        CustomPart part = truck.build().part(PartSlot.WINCH);
        return part == null ? 0.0F : part.stat(name);
    }

    /** The most it can move, in kilos. */
    public double strength() {
        Fitted fitted = fitted();
        return fitted == null ? 0.0 : fitted.good("haul") * KILOS;
    }

    /** How long its rope is, in blocks. */
    public double reach() {
        return stat("reach");
    }

    /** Whether it's wound by hand: a turn for each click on it. */
    public boolean isHandCranked() {
        return fitted() != null && stat("current") <= 0.0F;
    }

    // ---- where its rope goes ----

    /** Where the rope comes out of it. */
    public Vec3 mouth() {
        return mouth(PartPicker.Spot.of(truck));
    }

    public Vec3 mouth(float partialTick) {
        return mouth(spot(truck, partialTick));
    }

    private Vec3 mouth(PartPicker.Spot spot) {
        Layout layout = truck.layout();
        for (Layout.Piece piece : layout.pieces) {
            if (piece.slot == PartSlot.WINCH) {
                return spot.toWorld(layout.point(piece, 0.0F, piece.mesh.middle(1), piece.mesh.min[2]));
            }
        }
        return truck.position();
    }

    private static PartPicker.Spot spot(Entity vehicle, float partialTick) {
        return new PartPicker.Spot(vehicle.getPosition(partialTick), Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot()), 1.0 / 16.0, 0.0F, 0.0F);
    }

    /** What it's hooked to, or whoever has the hook, if that's an entity that's about. */
    @Nullable
    public Entity target() {
        WinchHook hook = truck.winchHook();
        return hook.isStowed() || hook.isOnBlock() ? null : truck.level().getEntity(hook.target());
    }

    /** Whether it's hooked to something (not just off its winch, in somebody's hand). */
    public boolean isHooked() {
        WinchHook hook = truck.winchHook();
        return !hook.isStowed() && !hook.isInHand();
    }

    /** Where the hook is, or null if it's stowed, or on something that isn't about. (In a hand is near enough at the middle of whoever has it.) */
    @Nullable
    public Vec3 hookPoint(float partialTick) {
        WinchHook hook = truck.winchHook();
        if (hook.isStowed()) {
            return null;
        }
        if (hook.isOnBlock()) {
            return hook.at();
        }
        Entity on = target();
        return on == null ? null : on instanceof Player player ? player.getPosition(partialTick).add(0.0, 0.9, 0.0) : hook.onVehicle(spot(on, partialTick));
    }

    /** The end of {@code vehicle} a hook goes on for somebody pointing at {@code at}, in its own pixels: its nose, or its tail. */
    public static Vec3 end(Entity vehicle, Vec3 at) {
        boolean nose = at.z < 0.0;
        if (vehicle instanceof CustomCar car) {
            return new Vec3(0.0, 8.0, nose ? car.frame().nose - 0.5 : car.frame().tail + 0.5);
        }
        if (vehicle instanceof TrailerEntity trailer) {
            return nose ? new Vec3(0.0, trailer.trailerType().couplerHeight() * 16.0, -trailer.trailerType().couplerForward() * 16.0)
                    : new Vec3(0.0, 9.0, trailer.trailerType().length * 8.0);
        }
        double half = vehicle instanceof CarEntity car ? car.length() * 8.0 : vehicle.getBbWidth() * 8.0;
        return new Vec3(0.0, 8.0, nose ? -half : half);
    }

    /** Whether a hook holds on what's at {@code pos}: something solid, and not leaves or glass. */
    public static boolean holds(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        float hardness = state.getDestroySpeed(level, pos);
        return !state.getCollisionShape(level, pos).isEmpty() && (hardness >= 0.4F || hardness < 0.0F);
    }

    // ---- hooking it up, on the server ----

    /** Somebody clicked on it: takes the hook off it or puts it back, or winds it in once it's hooked to something; {@code other} unhooks it. */
    public void use(ServerPlayer player, boolean other) {
        WinchHook hook = truck.winchHook();
        if (hook.isStowed()) {
            truck.setWinchHook(WinchHook.inHandOf(player));
            sound(SoundEvents.CHAIN_PLACE, 0.8F, 1.3F);
            say(player, Component.translatable("winch.reikocars.taken", Math.round(reach())));
        } else if (hook.target() == player.getId() || other && isHooked()) {
            stow();
            sound(SoundEvents.CHAIN_PLACE, 0.8F, 0.9F);
            say(player, Component.translatable("winch.reikocars.stowed"));
        } else if (!isHooked()) {
            say(player, Component.translatable("winch.reikocars.in_use"));
        } else {
            wind(player);
        }
    }

    /** The driver's key: starts and stops it winding in. */
    public void key(ServerPlayer driver) {
        if (fitted() == null) {
            return;
        }
        if (!isHooked()) {
            say(driver, Component.translatable("winch.reikocars.hook_first"));
        } else if (isHandCranked()) {
            say(driver, Component.translatable("winch.reikocars.by_hand"));
        } else {
            wind(driver);
        }
    }

    private void wind(ServerPlayer player) {
        winder = player.getUUID();
        if (isHandCranked()) {
            turning = TURN;
            truck.setReeling(true);
            return;
        }
        boolean start = !truck.isReeling();
        if (start && !powered(player)) {
            return;
        }
        truck.setReeling(start);
        sound(SoundEvents.LEVER_CLICK, 0.6F, start ? 1.4F : 1.0F);
        say(player, Component.translatable(start ? "winch.reikocars.reeling" : "winch.reikocars.stopped"));
    }

    /** {@code player}, who has the hook, puts it on {@code vehicle}'s nearer end, or if that's null on the block at {@code pos}. {@code at} is where they're pointing. */
    public void hook(ServerPlayer player, @Nullable Entity vehicle, BlockPos pos, Vec3 at) {
        if (truck.winchHook().target() != player.getId()) {
            return;
        }
        double arm = player.blockInteractionRange() + 3.0;
        WinchHook on;
        Component what;
        if (vehicle != null) {
            Component no = refusal(player, vehicle);
            if (no != null) {
                say(player, no);
                return;
            }
            on = WinchHook.on(vehicle, end(vehicle, PartPicker.toModel(vehicle, at)));
            what = vehicle.getDisplayName();
            at = on.onVehicle(PartPicker.Spot.of(vehicle));
        } else {
            if (!player.level().isLoaded(pos) || at.distanceToSqr(Vec3.atCenterOf(pos)) > 1.0 || !holds(player.level(), pos)) {
                say(player, Component.translatable("winch.reikocars.wont_hold"));
                return;
            }
            on = WinchHook.on(pos, at);
            what = player.level().getBlockState(pos).getBlock().getName();
        }
        if (player.getEyePosition().distanceTo(at) > arm + (vehicle == null ? 0.0 : vehicle.getBbWidth())) {
            return;
        }
        if (mouth().distanceTo(at) > reach()) {
            say(player, Component.translatable("winch.reikocars.too_far", Math.round(reach())));
            return;
        }
        truck.setWinchHook(on);
        pulled = 0.0;
        truck.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0F, 1.1F);
        say(player, Component.translatable(isHandCranked() ? "winch.reikocars.hooked_hand" : "winch.reikocars.hooked", what));
    }

    /** Why {@code player} can't hook it to {@code vehicle}, or null if they can. */
    @Nullable
    public Component refusal(Player player, Entity vehicle) {
        if (vehicle == truck || truck.hasIndirectPassenger(vehicle) || !(vehicle instanceof CarEntity) && !(vehicle instanceof TrailerEntity)) {
            return Component.translatable("winch.reikocars.not_itself");
        }
        if (vehicle.isPassenger()) {
            return Component.translatable("winch.reikocars.hitched_up", vehicle.getDisplayName());
        }
        if (vehicle instanceof CarEntity car && !car.canBeUsedBy(player)) {
            return Component.translatable("car.reikocars.not_yours", car.ownerName());
        }
        return vehicle instanceof TrailerEntity trailer && !trailer.canBeUsedBy(player) ? Component.translatable("car.reikocars.not_yours", trailer.ownerName()) : null;
    }

    /** Puts the hook back on the winch. */
    public void stow() {
        truck.setWinchHook(WinchHook.STOWED);
        truck.setReeling(false);
        turning = 0;
    }

    /** The hook comes off whatever it's on. */
    private void letGo(Component why) {
        Vec3 at = hookPoint(1.0F);
        stow();
        sound(SoundEvents.CHAIN_BREAK, 1.0F, 0.8F);
        if (at != null) {
            truck.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
        tellAround(why);
    }

    // ---- every tick ----

    /** On both sides, before the truck itself moves. */
    public void tick() {
        WinchHook hook = truck.winchHook();
        if (hook.isStowed()) {
            before = null;
            return;
        }
        boolean server = !truck.level().isClientSide;
        Entity on = target();
        if (server && !stillThere(hook, on)) {
            return;
        }
        if (!truck.isReeling() || on == null && !hook.isOnBlock() || on instanceof Player) {
            before = null;
            return;
        }
        if (server) {
            if (isHandCranked() ? --turning < 0 : !powered(null)) {
                truck.setReeling(false);
                return;
            }
            if (truck.tickCount % (isHandCranked() ? 3 : 9) == 0) {
                sound(isHandCranked() ? SoundEvents.CHAIN_STEP : truck.build().has(PartSlot.WINCH, "winch_hydraulic") ? ModSounds.HYDRAULIC.get() : ModSounds.ELECTRIC_MOTOR.get(),
                        isHandCranked() ? 0.7F : 0.45F, isHandCranked() ? 1.7F : 1.4F);
            }
        }
        pull(hook, on);
    }

    /** On the server: whether the hook's still on what it was on, and within reach. Puts it away if not. */
    private boolean stillThere(WinchHook hook, @Nullable Entity on) {
        if (fitted() == null) {
            stow();
            return false;
        }
        if (on instanceof Player player && (player.isSpectator() || player.isPassenger() || !player.isAlive())) {
            stow();
            return false;
        }
        if (hook.isOnBlock() ? truck.level().isLoaded(hook.block()) && !holds(truck.level(), hook.block()) : on == null || !on.isAlive() || on.isPassenger()) {
            letGo(Component.translatable("winch.reikocars.let_go"));
            return false;
        }
        Vec3 at = hookPoint(1.0F);
        if (at != null && at.distanceTo(mouth()) > reach() + GIVE) {
            letGo(Component.translatable("winch.reikocars.ran_out", Math.round(reach())));
            return false;
        }
        return true;
    }

    /** Whether there's what it takes to turn it, on the server: tells {@code player} (or anyone near) why not. */
    private boolean powered(@Nullable ServerPlayer player) {
        float current = stat("current");
        Component no = null;
        if (current <= 0.0F) {
            return true;
        }
        if (truck.build().has(PartSlot.WINCH, "winch_hydraulic") && !truck.isEngineRunning()) {
            no = Component.translatable("winch.reikocars.engine_off");
        } else if (!truck.draw(current)) {
            no = Component.translatable("winch.reikocars.flat");
        }
        if (no != null && player != null) {
            say(player, no);
        } else if (no != null) {
            tellAround(no);
        }
        return no == null;
    }

    private void pull(WinchHook hook, @Nullable Entity on) {
        Vec3 at = hook.isOnBlock() ? hook.at() : hook.onVehicle(PartPicker.Spot.of(on));
        Vec3 rope = mouth().subtract(at);
        double left = rope.length() - HOME;
        boolean server = !truck.level().isClientSide;
        if (left <= CLOSE) {
            if (server) {
                truck.setReeling(false);
                sound(SoundEvents.CHAIN_HIT, 0.8F, 0.8F);
                tellAround(Component.translatable("winch.reikocars.all_in"));
            }
            before = null;
            return;
        }
        double own = truck.mass() + (truck.trailer() == null ? 0.0 : truck.trailer().mass()) + (truck.towed() == null ? 0.0 : truck.towed().mass());
        double weight = on instanceof CarEntity car ? car.mass() + (car.trailer() == null ? 0.0 : car.trailer().mass()) : on instanceof TrailerEntity trailer ? trailer.mass() : Double.MAX_VALUE;
        boolean itself = weight > own * HEAVIER;
        Entity moves = itself ? truck : on;
        double load = (itself ? own : weight) / strength();
        if (load > 1.0) {
            if (server) {
                truck.setReeling(false);
                sound(SoundEvents.CHAIN_HIT, 1.0F, 0.5F);
                tellAround(Component.translatable("winch.reikocars.too_heavy", String.format(java.util.Locale.ROOT, "%,d", Math.round((itself ? own : weight) / 10.0) * 10), String.format(java.util.Locale.ROOT, "%,d", Math.round(strength()))));
            }
            return;
        }
        double step = Math.min(left, stat("reel") * Mth.clampedMap(load, EASY, 1.0, 1.0, STRAINING));
        if (moves instanceof CarEntity bogged) {
            step *= 1.0 - Mth.clamp(bogged.sunk() * 1.6, 0.0, 0.6); // (the mud wants to keep it)
        }
        if (server && !itself) {
            pulled += step;
            if (pulled >= RESCUE && pulled - step < RESCUE) {
                if (winder != null && truck.level().getServer().getPlayerList().getPlayer(winder) instanceof ServerPlayer player) {
                    CarAdvancements.award(player, "winched");
                }
            }
        }
        if (!(moves instanceof CarEntity car ? car.isControlledByLocalInstance() : server)) {
            before = null;
            return;
        }
        Vec3 way = rope.scale((itself ? -1.0 : 1.0) / rope.length());
        double flat = way.horizontalDistance() * step;
        // Is it up against something, or hanging? Then the rope lifts it.
        if (before != null && way.y > 0.1 && (way.y > 0.7 || moves.position().subtract(before).horizontalDistance() < 0.3 * expected)) {
            lifting = 8;
        } else if (lifting > 0) {
            lifting--;
        }
        before = moves.position();
        expected = flat;
        double up = lifting > 0 ? step * Math.max(0.8, way.y) : 0.0;
        if (up > 0.0) {
            moves.resetFallDistance();
        }
        // The end it's hooked by comes round to the rope.
        float heading = moves.getYRot() + (itself || hook.at().z < 0.0 ? 0.0F : 180.0F);
        float off = flat < 0.2 * step ? 0.0F : Mth.wrapDegrees((float) (Mth.atan2(-way.x, way.z) * Mth.RAD_TO_DEG) - heading);
        float turn = Mth.clamp(off * 0.08F, -2.5F, 2.5F) * (float) Math.min(1.0, step / 0.05);
        Vec3 shift = new Vec3(way.x * step, up, way.z * step);
        if (moves instanceof CarEntity car) {
            car.tug(shift, turn);
        } else if (moves instanceof TrailerEntity trailer) {
            trailer.tug(shift, turn);
        }
    }

    // ---- telling people ----

    private void sound(SoundEvent sound, float volume, float pitch) {
        Vec3 at = mouth();
        truck.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    /** Whoever's in the truck, or standing about it, and may use it. */
    private java.util.List<ServerPlayer> around() {
        return truck.level() instanceof ServerLevel level
                ? level.getPlayers(player -> player.distanceToSqr(truck) < Mth.square(reach() + GIVE + NEAR) && truck.canBeUsedBy(player)) : java.util.List.of();
    }

    private void tellAround(Component message) {
        around().forEach(player -> say(player, message));
    }
}
