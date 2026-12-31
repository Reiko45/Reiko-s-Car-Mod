package com.reiko.cars.welding;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.welding.Seams.Aim;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a grinder or a welder is doing in someone's hands. Both sides work it out for themselves from where the player's looking and how
 * long they've held the use key; the server's has the last word, and does the work.
 *
 * <p>A weld heats up for as long as the arc's held and cools while it isn't. It has to be hot enough to run, and it's best a bit over
 * halfway to where it burns a hole: whoever lets go now and then to keep it there gets a perfect one.
 */
public final class Torch {
    /** What the use key does with what's in hand. The first four take holding it; the rest is done at once. */
    public enum Does {
        CUT, SMOOTH, WELD, MEND, LOWER, RAISE, APART, JOIN, EXTEND, TAKE_OUT;

        boolean isHeld() {
            return ordinal() <= MEND.ordinal();
        }
    }

    /** {@code does} to what's at {@code aim} on {@code car}; {@code no} is why it can't be, or what to point at if {@code does} is null. */
    public record Job(Workpiece on, @Nullable Does does, @Nullable Aim aim, @Nullable CustomCar other, @Nullable Component no) {
        /** The car it's on: all but welding joints and grinding those flat is only done to cars. */
        public CustomCar car() {
            return (CustomCar) on;
        }
    }

    /** How many ticks it takes to cut a bit of a seam, to grind one flat, and to weld one that's as hot as it should be. */
    public static final int CUTTING = 18;
    public static final int SMOOTHING = 10;
    public static final int WELDING = 14;
    /** How hot a weld has to be to run, how hot it runs best, how far off that spoils it, and when it burns through. */
    public static final float RUNS = 0.3F;
    public static final float BEST = 0.62F;
    private static final float OFF = 0.38F;
    public static final float BURNS = 1.0F;
    /** How fast it heats up towards {@link #MOST}, and cools. */
    private static final float MOST = 1.15F;
    private static final float HEATS = 0.045F;
    private static final float COOLS = 0.93F;
    /** How long a bit that's been started stays started. */
    private static final int KEEPS = 40;

    /** (One list for each side: in a game of one's own, a player on the one counts as the same as on the other.) */
    private static final Map<Player, Torch> ON_SERVER = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, Torch> ON_CLIENT = Collections.synchronizedMap(new WeakHashMap<>());

    /** What it's doing, and to which bit. (The car by its id: it mustn't keep the world from being forgotten.) */
    private Does does;
    private int car = -1;
    private Seam seam;
    private int index;
    private float done;
    private float good;
    private float heat;
    private long last;
    /** The last bit it finished, so the client doesn't start on it again before it's heard. */
    private int finished = -1;
    private long finishedAt;
    @Nullable
    private Aim aim;

    private Torch() {
    }

    private static int key(int car, Seam seam, int index) {
        return (car * Seam.values().length + seam.ordinal()) * Seam.MOST + index;
    }

    // ---------------------------------------------------------------- what there is to do

    public static boolean isMasked(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.WELDING_MASK.get());
    }

    public static boolean isRod(ItemStack stack) {
        return stack.is(ModItems.WELDING_ROD.get());
    }

    static boolean hasRod(Player player) {
        return player.hasInfiniteMaterials() || player.getInventory().contains(Torch::isRod);
    }

    /** What {@code held} would do to what {@code player} is looking at; null if they aren't looking at a custom car, or it isn't one of these tools. */
    @Nullable
    public static Job job(Player player, ItemStack held) {
        if (player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Job job = held.getItem() instanceof GrinderItem ? grinder(player) : held.getItem() instanceof WelderItem ? welder(player)
                : held.getItem() instanceof BodySectionItem ? section(player) : null;
        if (job == null || job.no != null) {
            return job;
        }
        Component no = Welding.refusal(player, job.on);
        if (no == null && job.other != null) {
            no = Welding.refusal(player, job.other);
        }
        return no == null ? job : new Job(job.on, job.does, job.aim, job.other, no);
    }

    private static Job hint(Workpiece car, String key) {
        return new Job(car, null, null, null, Component.translatable("custom.reikocars.weld." + key));
    }

    @Nullable
    private static Job nowhere(Player player, String key) {
        Workpiece at = Seams.at(player);
        if (at instanceof com.reiko.cars.custom.CustomTrailer) {
            return hint(at, key.equals("where_cut") ? "no_trailers" : at.build().work().tacked() > 0 ? "where_joint" : "trailer_done");
        }
        CustomCar car = (CustomCar) at;
        return car == null ? null : car.frame().bike && (car.frame().design() == null || key.equals("where_cut")) ? hint(car, "no_bikes") : car.frame().farm ? hint(car, "no_tractors") : hint(car, key);
    }

    @Nullable
    private static Job grinder(Player player) {
        boolean sneaking = player.isShiftKeyDown();
        Aim aim = Seams.aim(player, Torch::isGrindable);
        if (aim != null && aim.on().build().work().tacked() > 0 && aim.cell().seam() != Seam.JOINTS) {
            return hint(aim.on(), "joints_first");
        }
        if (aim != null && aim.state() == Metalwork.CUT && !Seams.isThrough(aim.car(), aim.cell().seam())) {
            Aim uncut = Seams.aim(player, at -> at.state() != Metalwork.CUT && isGrindable(at));
            aim = uncut != null ? uncut : aim;
        }
        if (aim == null) {
            CustomCar car = Seams.carAt(player);
            return car != null && car.frame().isHalf() ? hint(car, "is_half") : nowhere(player, "where_cut");
        }
        int state = aim.state();
        if (state == Metalwork.CUT) {
            if (!Seams.isThrough(aim.car(), aim.cell().seam())) {
                return new Job(aim.car(), null, aim, null, Component.translatable("custom.reikocars.weld.cut_rest"));
            }
            if (aim.cell().seam() == Seam.MIDDLE) {
                boolean out = sneaking && aim.car().frame().stretch() > 0;
                return new Job(aim.car(), out ? Does.TAKE_OUT : Does.APART, aim, null, out ? Welding.cantShorten(aim.car()) : Welding.cantPart(aim.car()));
            }
            boolean can = !aim.car().frame().lowered(sneaking ? -1 : 1).equals(aim.car().frame().form);
            return new Job(aim.car(), sneaking ? Does.RAISE : Does.LOWER, aim, null, can ? null : Component.translatable("custom.reikocars.weld." + (sneaking ? "no_higher" : "no_lower")));
        }
        return new Job(aim.on(), aim.cell().seam() == Seam.JOINTS || state >= Metalwork.POOR && !aim.isSmooth() && !sneaking ? Does.SMOOTH : Does.CUT, aim, null, null);
    }

    /** A frame's joints can be ground flat once they're welded, but nobody cuts them. */
    private static boolean isGrindable(Aim at) {
        return at.cell().seam() != Seam.JOINTS || at.state() >= Metalwork.POOR && !at.isSmooth();
    }

    @Nullable
    private static Job welder(Player player) {
        CustomCar on = Seams.carAt(player);
        if (on != null && on.frame().isHalf()) {
            CustomCar other = Welding.otherHalf(on);
            return other == null ? hint(on, on.frame().form.half() == Half.FRONT ? "needs_rear" : "needs_front") : new Job(on, Does.JOIN, null, other, null);
        }
        Aim aim = Seams.aim(player, at -> at.state() == Metalwork.CUT);
        Does does = Does.WELD;
        if (aim == null) {
            aim = Seams.aim(player, Torch::isMendable);
            does = Does.MEND;
        }
        if (aim == null) {
            return nowhere(player, on != null && on.build().work().isOpen() ? "where_weld" : "nothing_cut");
        }
        return new Job(aim.on(), does, aim, null, hasRod(player) ? null : Component.translatable("custom.reikocars.weld.no_rods"));
    }

    private static boolean isMendable(Aim at) {
        return at.state() >= Metalwork.POOR && at.state() < Metalwork.PERFECT && !at.isSmooth();
    }

    @Nullable
    private static Job section(Player player) {
        CustomCar car = Seams.carAt(player);
        if (car == null) {
            return null;
        }
        return !Seams.isWhole(car) ? hint(car, car.frame().bike ? "no_bikes" : car.frame().farm ? "no_tractors" : "is_half")
                : car.build().work().tacked() > 0 ? hint(car, "joints_first") : !Seams.isThrough(car, Seam.MIDDLE) ? hint(car, "cut_middle_first")
                : car.frame().stretch() + Metalwork.SECTION > Metalwork.LONGEST ? hint(car, "no_longer")
                : new Job(car, Does.EXTEND, null, null, null);
    }

    // ---------------------------------------------------------------- while the key's held

    private static Map<Player, Torch> torches(Player player) {
        return player.level().isClientSide ? ON_CLIENT : ON_SERVER;
    }

    @Nullable
    public static Torch of(Player player) {
        return torches(player).get(player);
    }

    /** {@code player} starts on {@code job}, which takes holding the key. */
    static void start(Player player, Job job) {
        Torch torch = torches(player).computeIfAbsent(player, key -> new Torch());
        long now = player.level().getGameTime();
        torch.heat = torch.heat(now);
        if (torch.does != job.does || now - torch.last > KEEPS || now < torch.last) {
            torch.done = torch.good = 0.0F;
            torch.car = -1;
        }
        torch.last = now;
        torch.does = job.does;
    }

    /** A tick of it: the bit that's being worked on gets further along, and when it's done, the server does it. */
    static void tick(Player player, ItemStack tool) {
        Torch torch = torches(player).get(player);
        long now = player.level().getGameTime();
        if (player.level().isClientSide && (torch == null || now - torch.last > 2)) {
            Job job = job(player, tool); // (someone else's: this side didn't hear them press the key)
            if (job != null && job.no == null && job.does != null && job.does.isHeld()) {
                start(player, job);
                torch = torches(player).get(player);
            }
        }
        if (torch == null || torch.does == null) {
            return;
        }
        torch.work(player, tool, now);
    }

    private void work(Player player, ItemStack tool, long now) {
        last = now;
        boolean welds = does == Does.WELD || does == Does.MEND;
        if (welds) {
            heat += (MOST - heat) * HEATS;
        }
        boolean client = player.level().isClientSide;
        Predicate<Aim> wanted = switch (does) {
            // (Not through a weld that's only next to what they're cutting.)
            case CUT -> spot -> spot.cell().seam() != Seam.JOINTS && (spot.state() == Metalwork.SOUND || spot.state() != Metalwork.CUT && (spot.isSmooth() || player.isShiftKeyDown()));
            case SMOOTH -> spot -> spot.state() >= Metalwork.POOR && !spot.isSmooth();
            case WELD -> spot -> spot.state() == Metalwork.CUT;
            default -> Torch::isMendable;
        };
        aim = Seams.aim(player, at -> wanted.test(at) && !(client && now - finishedAt < 20 && finished == key(at.entity().getId(), at.cell().seam(), at.cell().index())));
        if (aim == null) {
            return;
        }
        if (car != aim.entity().getId() || seam != aim.cell().seam() || index != aim.cell().index()) {
            car = aim.entity().getId();
            seam = aim.cell().seam();
            index = aim.cell().index();
            done = good = 0.0F;
        }
        ServerPlayer worker = player instanceof ServerPlayer server ? server : null;
        if (worker != null && (Welding.refusal(player, aim.on()) != null || welds && !hasRod(player))) {
            player.stopUsingItem();
            return;
        }
        float step = 1.0F;
        if (welds) {
            if (heat >= BURNS) {
                reset(now);
                heat = 0.45F;
                if (worker != null) {
                    Welding.burn(worker, aim);
                }
                return;
            }
            step = Math.clamp((heat - RUNS) / 0.3F, 0.0F, 1.0F);
            good += step * Math.max(0.0F, 1.0F - Math.abs(heat - BEST) / OFF);
        }
        done += step;
        if (done < whole()) {
            return;
        }
        int quality = quality(good / Math.max(0.01F, done), isMasked(player));
        reset(now);
        if (worker != null) {
            switch (does) {
                case CUT -> Welding.cut(worker, aim, tool);
                case SMOOTH -> Welding.smooth(worker, aim, tool);
                default -> Welding.weld(worker, aim, tool, quality);
            }
        }
    }

    private void reset(long now) {
        finished = key(car, seam, index);
        finishedAt = now;
        car = -1;
        done = good = 0.0F;
    }

    /** How good a weld is that was {@code share} as good as it gets; whoever can't see for the glare makes a worse one. */
    static int quality(float share, boolean masked) {
        int out = share > 0.8F ? Metalwork.PERFECT : share > 0.62F ? Metalwork.GOOD : share > 0.4F ? Metalwork.FAIR : Metalwork.POOR;
        return masked ? out : Math.max(Metalwork.POOR, out - 1);
    }

    static void stop(Player player) {
        Torch torch = torches(player).get(player);
        if (torch != null) {
            torch.last = player.level().getGameTime();
            torch.aim = null;
        }
    }

    // ---------------------------------------------------------------- how it's coming on, to show

    private int whole() {
        return does == Does.CUT ? CUTTING : does == Does.SMOOTH ? SMOOTHING : WELDING;
    }

    /** How hot the weld is at {@code now}: 0 cold, 1 a hole. */
    public float heat(long now) {
        return heat * (float) Math.pow(COOLS, Math.clamp(now - last, 0L, 200L));
    }

    /** How much of the bit it's on is done, 0 to 1. */
    public float progress() {
        return Math.min(1.0F, done / whole());
    }

    public Does does() {
        return does;
    }

    /** What it's touching right now, or null if that's nothing. */
    @Nullable
    public Aim touching() {
        return aim;
    }
}
