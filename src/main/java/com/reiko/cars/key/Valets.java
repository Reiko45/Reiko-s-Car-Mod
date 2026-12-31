package com.reiko.cars.key;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.rental.RentalService;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The valet keys that are out for a car, and what comes of it when somebody turns up with one. Its owner cuts them at a Key Bench; each has a number of its own, and the
 * car goes by what its owner's said that number can do. The server keeps them; clients know which numbers there are, and what whoever's driving is held to (it's their
 * own game that drives the car).
 */
public final class Valets {
    /** How many there can be for one car. */
    public static final int MOST = 8;
    /** Out of bounds it goes this fast, in blocks a tick, and only that far past them before its owner hears of it. */
    private static final double CRAWLS = 0.12;
    private static final double SLOPPY = 6.0;
    private static final int WARNS = 1200;

    private final CarEntity car;
    private final List<Valet> out = new ArrayList<>();

    // On the server, about whoever's driving with one now.
    @Nullable
    private UUID driver;
    private long driving;
    private boolean warned;
    private boolean strayed;
    /** The number of the one the car was last unlocked with, or 0 if it was with a real key. */
    private long letIn;

    public Valets(CarEntity car) {
        this.car = car;
    }

    // ---- which there are ----

    public List<Valet> all() {
        return List.copyOf(out);
    }

    /** Whether there's any about. (Known on clients too.) */
    public boolean isEmpty() {
        return car.valetTag().getLongArray("Codes").length == 0;
    }

    @Nullable
    public Valet get(long code) {
        for (Valet each : out) {
            if (each.code() == code && code != 0L) {
                return each;
            }
        }
        return null;
    }

    /** Whether {@code code}'s one of them. (Known on clients too.) */
    public boolean has(long code) {
        for (long each : car.valetTag().getLongArray("Codes")) {
            if (each == code && code != 0L) {
                return true;
            }
        }
        return false;
    }

    /** A new one, for a key that's just been cut; null if there's too many out already. */
    @Nullable
    public Valet add(String label, Limits limits) {
        if (out.size() >= MOST) {
            return null;
        }
        long code;
        do {
            // (It's got the same teeth as the car's other keys: it does have to turn.)
            code = Teeth.lock(Teeth.of(car.lockCode()));
        } while (code == car.lockCode() || has(code));
        Valet valet = new Valet(code, label, limits, here(), -1L);
        out.add(valet);
        tell();
        return valet;
    }

    /** Where the car is now. */
    private GlobalPos here() {
        return GlobalPos.of(car.level().dimension(), car.blockPosition());
    }

    /** Puts {@code valet} in the place of the one with its number. */
    public void set(Valet valet) {
        for (int i = 0; i < out.size(); i++) {
            if (out.get(i).code() == valet.code()) {
                out.set(i, valet);
                tell();
            }
        }
    }

    /** From now on, how far it can go is from here. */
    public void moveHome(Valet valet) {
        set(valet.from(here()));
        strayed = false;
    }

    /** That one's no good any more. */
    public void cancel(long code) {
        if (out.removeIf(valet -> valet.code() == code)) {
            tell();
        }
    }

    public void clear() {
        if (!out.isEmpty()) {
            out.clear();
            tell();
        }
        letIn = 0L;
    }

    // ---- who's got one ----

    /** The one {@code stack}'s a key for, on the server, or null. */
    @Nullable
    private Valet on(ItemStack stack) {
        return get(CarKeys.codeOf(stack));
    }

    /** Whether {@code player} has one on them that's still any good to them. (Known on clients too, but for whose name's on it.) */
    public boolean opens(Player player) {
        if (car.level().isClientSide) {
            for (long each : car.valetTag().getLongArray("Codes")) {
                if (CarKeys.holds(player, each)) {
                    return true;
                }
            }
            return false;
        }
        Valet valet = carried(player);
        return valet != null && !valet.isOver(car.level().getGameTime());
    }

    /** The one {@code player} has on them, the one in their hand before any other. */
    @Nullable
    public Valet carried(Player player) {
        if (out.isEmpty()) {
            return null;
        }
        Valet held = inHand(player);
        if (held != null) {
            return held;
        }
        for (Valet each : out) {
            if (each.limits().lets(player) && CarKeys.holds(player, each.code())) {
                return each;
            }
        }
        return null;
    }

    @Nullable
    private Valet inHand(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            Valet valet = on(player.getItemInHand(hand));
            if (valet != null && valet.limits().lets(player)) {
                return valet;
            }
        }
        return null;
    }

    /**
     * The one {@code player} would be driving with, or null if they needn't: they've a real key, or don't need one. With one in their hand, they're held to that all the
     * same, so that its owner can see how it goes.
     */
    @Nullable
    public Valet usedBy(Player player, boolean needsNone) {
        if (out.isEmpty()) {
            return null;
        }
        Valet held = inHand(player);
        return held != null ? held : needsNone ? null : carried(player);
    }

    // ---- every tick, on the server ----

    /**
     * Somebody's at the wheel, or nobody: {@code valet} is what they're driving with, if it's one of these. Says whether it'll go for them.
     */
    public boolean drive(@Nullable Player player, @Nullable Valet valet) {
        long now = car.level().getGameTime();
        if (player == null || valet == null) {
            if (driver != null) {
                driver = null;
                tell();
            }
            return false;
        }
        if (valet.isOver(now)) {
            if (player.getUUID().equals(driver) || car.tickCount % 100 == 0) {
                player.displayClientMessage(Component.translatable("key.reikocars.valet.over", valet.title()), true);
            }
            if (driver != null) {
                driver = null;
                tell();
            }
            return false;
        }
        if (!player.getUUID().equals(driver) || driving != valet.code()) {
            driver = player.getUUID();
            driving = valet.code();
            warned = false;
            strayed = false;
            if (!valet.isUsed()) {
                valet = valet.startedAt(now);
                set(valet);
            }
            car.log().write(Logbook.Kind.VALET, valet.title(), player.getGameProfile().getName(), -1.0);
            tell();
        }
        if (car.tickCount % 10 == 0) {
            watch(player, valet, now);
        }
        return true;
    }

    private void watch(Player player, Valet valet, long now) {
        long left = valet.left(now);
        if (!warned && left < WARNS) {
            warned = true;
            player.displayClientMessage(Component.translatable("key.reikocars.valet.nearly_over"), true);
        }
        double past = past(valet);
        if (past <= 0.0) {
            strayed = past > -SLOPPY && strayed; // (once it's well inside again, it can stray again)
            return;
        }
        if (!strayed) {
            strayed = true;
            player.displayClientMessage(Component.translatable("key.reikocars.valet.too_far"), true);
            UUID owner = car.owner();
            ServerPlayer hears = owner == null || car.level().getServer() == null ? null : car.level().getServer().getPlayerList().getPlayer(owner);
            if (hears != null && hears != player) {
                hears.sendSystemMessage(Component.translatable("key.reikocars.valet.strayed", player.getGameProfile().getName(), car.getDisplayName(), car.getBlockX(), car.getBlockZ()));
            }
        }
    }

    /** How far past where it's let go the car is, in blocks; less than nothing for within. */
    private double past(Valet valet) {
        if (valet.limits().far() == 0) {
            return -1.0E6;
        }
        if (!valet.home().dimension().equals(car.level().dimension())) {
            return 1.0E6;
        }
        return Math.sqrt(Mth.square(car.getX() - valet.home().pos().getX() - 0.5) + Mth.square(car.getZ() - valet.home().pos().getZ() - 0.5)) - valet.limits().far();
    }

    /** Whether whoever's driving it now has only one of these. */
    @Nullable
    public Valet driving() {
        return driver == null ? null : get(driving);
    }

    // ---- what they can't do ----

    /** Whether {@code player} can go into the trunk and the glovebox: not with nothing but a key that doesn't let them, or once one of those has unlocked it. */
    public boolean opensTrunk(Player player, boolean hasKey) {
        if (hasKey || out.isEmpty()) {
            return true;
        }
        Valet has = carried(player);
        if (has != null) {
            return has.limits().trunk();
        }
        Valet let = get(letIn);
        return let == null || let.limits().trunk();
    }

    /** Whether anybody else can get in while whoever's driving is. */
    public boolean takesRiders() {
        Valet valet = driving();
        return valet == null || valet.limits().riders();
    }

    /** It's been unlocked by {@code player}, or locked. */
    public void unlockedBy(Player player, boolean hasKey) {
        Valet valet = hasKey ? null : carried(player);
        letIn = valet == null ? 0L : valet.code();
    }

    // ---- how it drives: on the client that's driving it, and the server ----

    private CompoundTag held() {
        return car.valetTag().getCompound("Driving");
    }

    /** Whether whoever's driving is held to anything. */
    public boolean isHeld() {
        return car.valetTag().contains("Driving", Tag.TAG_COMPOUND);
    }

    /** How much of its power there is. */
    public double power() {
        return isHeld() ? held().getInt("Power") / 100.0 : 1.0;
    }

    /** How fast it can go, in blocks a tick, if there's anything to say about that; or a very great deal. */
    public double pace() {
        if (!isHeld()) {
            return 1.0E6;
        }
        CompoundTag held = held();
        double pace = held.getInt("Pace") == 0 ? 1.0E6 : held.getInt("Pace") / 20.0;
        return isAway(held) ? Math.min(pace, CRAWLS) : pace;
    }

    /** Whether it's further off than it ought to be, and still going the wrong way. */
    private boolean isAway(CompoundTag held) {
        int far = held.getInt("Far");
        if (far == 0) {
            return false;
        }
        if (!held.getString("Level").equals(car.level().dimension().location().toString())) {
            return true;
        }
        double dx = car.getX() - held.getDouble("X");
        double dz = car.getZ() - held.getDouble("Z");
        double way = car.speedNow() < -0.01 ? -1.0 : 1.0;
        return dx * dx + dz * dz > (double) far * far && (car.forward().x * dx + car.forward().z * dz) * way > 0.0;
    }

    /** What speed it ends a tick at, going {@code after} by the pedals and {@code before} until now: it eases off by itself when it's too fast. */
    public double governed(double before, double after) {
        double most = pace();
        if (Math.abs(after) <= most) {
            return after;
        }
        double eased = Math.max(most, Math.abs(before) - 0.02);
        return Math.abs(after) <= eased ? after : Math.copySign(eased, after);
    }

    /** What there is to tell whoever's driving, on their screen: how long they have, or how fast they can go; null for nothing. */
    @Nullable
    public Component line(java.util.function.IntFunction<Component> speed) {
        if (!isHeld()) {
            return null;
        }
        CompoundTag held = held();
        if (isAway(held)) {
            return Component.translatable("hud.reikocars.valet_far");
        }
        if (held.contains("Until")) {
            return Component.translatable("hud.reikocars.valet", RentalService.timeLeft(held.getLong("Until") - car.level().getGameTime()));
        }
        return held.getInt("Pace") == 0 ? Component.translatable("key.reikocars.valet") : Component.translatable("hud.reikocars.valet", speed.apply(held.getInt("Pace")));
    }

    // ---- telling, saving ----

    /** Tells everybody's game which there are, and what whoever's driving is held to. */
    private void tell() {
        CompoundTag tag = new CompoundTag();
        if (!out.isEmpty()) {
            tag.putLongArray("Codes", out.stream().mapToLong(Valet::code).toArray());
        }
        Valet valet = driving();
        if (valet != null) {
            CompoundTag held = new CompoundTag();
            held.putInt("Pace", valet.limits().pace());
            held.putInt("Power", valet.limits().power());
            held.putInt("Far", valet.limits().far());
            held.putDouble("X", valet.home().pos().getX() + 0.5);
            held.putDouble("Z", valet.home().pos().getZ() + 0.5);
            held.putString("Level", valet.home().dimension().location().toString());
            if (valet.limits().minutes() > 0 && valet.isUsed()) {
                held.putLong("Until", valet.started() + valet.limits().minutes() * 1200L);
            }
            tag.put("Driving", held);
        }
        if (!tag.equals(car.valetTag())) {
            car.setValetTag(tag);
        }
    }

    public void put(List<Valet> valets) {
        out.clear();
        valets.stream().limit(MOST).forEach(out::add);
        tell();
    }

    /** The car's been put down again, with these: how far they go's from here now. */
    public void putDown(List<Valet> valets) {
        put(valets.stream().map(valet -> valet.from(here())).toList());
    }

    public void save(CompoundTag tag) {
        if (!out.isEmpty()) {
            Valet.CODEC.listOf().encodeStart(NbtOps.INSTANCE, out).result().ifPresent(saved -> tag.put("Valets", saved));
            tag.putLong("LetIn", letIn);
        }
    }

    public void load(CompoundTag tag) {
        put(tag.contains("Valets") ? Valet.CODEC.listOf().parse(NbtOps.INSTANCE, tag.get("Valets")).result().orElse(List.of()) : List.of());
        letIn = tag.getLong("LetIn");
    }
}
