package com.reiko.cars.logbook;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Past;
import com.reiko.cars.logbook.Logbook.Driver;
import com.reiko.cars.logbook.Logbook.How;
import com.reiko.cars.logbook.Logbook.Kind;
import com.reiko.cars.logbook.Logbook.Line;
import com.reiko.cars.logbook.Logbook.Owner;
import com.reiko.cars.logbook.Logbook.Totals;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.wrap.Wrap;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Writes a car's {@link Logbook}, on the server. What's done to a car mostly shows on it (its paint, its parts, its plate, whose it
 * is), so once a second it looks it over and writes down what's different, and whose hands were on it last. What doesn't show (a
 * crash, a race won, a service) it's told.
 *
 * <p>For anything else that ought to be written down there's {@link #serviced}.
 */
public final class CarLog {
    /** Miles that are worth a line, and how many blocks a mile is. */
    private static final int[] ROUND_MILES = {10, 25, 50, 100, 250, 500, 1_000, 2_500, 5_000, 10_000, 25_000, 50_000, 100_000};
    public static final double MILE = 1609.344;
    /** Crashes slower than this (blocks a tick, about 18 mph) are counted, but aren't worth a line. */
    private static final double WORTH_TELLING = 0.4;
    /** Bumps this close together, in ticks, are all one crash. */
    private static final int ONE_CRASH = 100;
    /** How long after somebody's had their hands on it something that's changed is their doing, in ticks. */
    private static final int HANDS = 200;
    /** The least a drift has to score to be written down. */
    private static final int GOOD_DRIFT = 3_000;

    private final CarEntity car;
    private double blocks;
    private Totals totals = Totals.NONE;
    private final List<Owner> owners = new ArrayList<>();
    private final List<Driver> drivers = new ArrayList<>();
    private final List<Line> lines = new ArrayList<>();
    /** Whether it was about before cars had logbooks. */
    private boolean fromBefore;

    /** How it was when it was last looked over; null when it hasn't been yet. */
    @Nullable
    private Seen seen;
    private String hands = "";
    private long handsAt;
    @Nullable
    private How how;
    private long price = -1L;
    @Nullable
    private UUID driving;
    private long drivenAt;
    private double trip;
    private double pace;
    private long crashedAt = Long.MIN_VALUE / 2;

    private record Seen(String plate, int paint, Livery livery, com.reiko.cars.stripe.Stripes stripes, Wrap wrap, Upgrades upgrades, @Nullable Build build, @Nullable Past past, boolean impounded, @Nullable UUID renter) {
        static Seen of(CarEntity car) {
            return new Seen(car.plate(), car.color(), car.livery(), car.stripes(), car.wrap(), car.upgrades(), car instanceof CustomCar custom ? custom.build() : car.isRestomod() ? car.restomodBuild() : null,
                    car instanceof CustomCar custom ? custom.past() : null, car.isImpounded(), car.renter());
        }
    }

    public CarLog(CarEntity car) {
        this.car = car;
    }

    public static CarLog of(CarEntity car) {
        return car.log();
    }

    /** What's in it now. */
    public Logbook book() {
        return new Logbook(blocks, totals, owners, drivers, lines);
    }

    public void setBook(@Nullable Logbook book) {
        Logbook is = book == null ? Logbook.BLANK : book;
        blocks = is.blocks();
        totals = is.totals();
        owners.clear();
        owners.addAll(is.owners());
        drivers.clear();
        drivers.addAll(is.drivers());
        lines.clear();
        lines.addAll(is.lines());
        fromBefore = false;
        seen = null;
        car.setOdometer(blocks);
    }

    /** How far the car's been driven, in blocks. */
    public double blocks() {
        return blocks;
    }

    /** Who drove it last, or "". */
    public String lastDriver() {
        return drivers.isEmpty() ? "" : drivers.getLast().name();
    }

    public List<Owner> owners() {
        return List.copyOf(owners);
    }

    // ---- being told ----

    /** {@code by} finished {@code job} on {@code car}: an oil change, new brake pads, a fault put right. Put {@code job} in words that can be translated. */
    public static void serviced(CarEntity car, @Nullable Player by, Component job) {
        if (!car.level().isClientSide) {
            car.log().write(Kind.SERVICE, job, name(by), -1.0);
        }
    }

    /** Something of {@code kind} happened: see {@link Line}. */
    public void write(Kind kind, Component what, String who, double number) {
        if (!car.level().isClientSide) {
            add(new Line(day(), blocks, kind, what, who, number));
        }
    }

    public static String name(@Nullable Player player) {
        return player == null ? "" : player.getGameProfile().getName();
    }

    /** {@code player}'s about to do something to it. If it's any different in a moment, that was them. */
    public void hands(@Nullable Player player) {
        if (player != null && !car.level().isClientSide) {
            hands = name(player);
            handsAt = car.level().getGameTime();
        }
    }

    /** It's about to change hands: {@code how}, and for how much (-1 if that's nobody's business). */
    public void changingHands(How how, long price) {
        this.how = how;
        this.price = price;
    }

    /** It's all there, for the first time: {@code by} built it. */
    public void built(Player by) {
        if (!isWhole()) {
            write(Kind.BUILT, Component.empty(), name(by), -1.0);
            seen = null; // (and all that went into it goes without saying)
        }
    }

    /** {@code driver}'s driven it {@code moved} blocks further this tick. */
    public void drove(ServerPlayer driver, double moved) {
        double before = blocks;
        blocks += moved;
        car.setOdometer(blocks);
        for (int miles : ROUND_MILES) {
            if (before < miles * MILE && blocks >= miles * MILE) {
                write(Kind.MILES, Component.empty(), name(driver), miles * MILE);
                com.reiko.cars.advancement.CarAdvancements.reach(driver, "miles", miles);
            }
        }
        long now = car.level().getGameTime();
        if (!driver.getUUID().equals(driving) || now - drivenAt > 40 && driver.getVehicle() != car) {
            trip = 0.0;
        }
        driving = driver.getUUID();
        drivenAt = now;
        trip += moved;
        pace += (moved - pace) * 0.15; // (over half a second or so: a shove isn't a speed)
        float top = Math.max(totals.topSpeed(), (float) pace);
        double longest = Math.max(totals.longestTrip(), trip);
        if (top != totals.topSpeed() || longest != totals.longestTrip()) {
            totals = new Totals(top, longest, totals.bestDrift(), totals.crashes(), totals.hardest(), totals.wins(), totals.dry(), totals.burned());
        }
        credit(name(driver), moved);
    }

    /** Its driver got out (or somebody else is driving it): the next they drive it's another trip. */
    public void parked() {
        driving = null;
        pace = 0.0;
    }

    private void credit(String name, double moved) {
        for (int i = 0; i < drivers.size(); i++) {
            Driver one = drivers.get(i);
            if (one.name().equals(name)) {
                drivers.remove(i); // (whoever drove it last is last)
                drivers.add(new Driver(name, one.blocks() + moved));
                return;
            }
        }
        if (drivers.size() >= Logbook.MOST_DRIVERS) {
            drivers.stream().min(java.util.Comparator.comparingDouble(Driver::blocks)).ifPresent(drivers::remove);
        }
        drivers.add(new Driver(name, moved));
    }

    public void burned(double fuel) {
        totals = new Totals(totals.topSpeed(), totals.longestTrip(), totals.bestDrift(), totals.crashes(), totals.hardest(), totals.wins(), totals.dry(), totals.burned() + fuel);
    }

    public void ranDry() {
        totals = new Totals(totals.topSpeed(), totals.longestTrip(), totals.bestDrift(), totals.crashes(), totals.hardest(), totals.wins(), totals.dry() + 1, totals.burned());
    }

    /** It hit something at {@code impact} blocks a tick, {@code angle} radians round from straight ahead, positive to its left. */
    public void crashed(double impact, double angle) {
        long now = car.level().getGameTime();
        boolean same = now - crashedAt < ONE_CRASH;
        crashedAt = now;
        totals = new Totals(totals.topSpeed(), totals.longestTrip(), totals.bestDrift(), totals.crashes() + (same ? 0 : 1), Math.max(totals.hardest(), (float) impact), totals.wins(),
                totals.dry(), totals.burned());
        if (impact < WORTH_TELLING) {
            return;
        }
        String who = car.getControllingPassenger() instanceof Player driver ? name(driver) : "";
        String side = Math.abs(angle) < Math.PI / 4.0 ? "front" : Math.abs(angle) > Math.PI * 0.75 ? "back" : angle > 0.0 ? "left" : "right";
        Line line = new Line(day(), blocks, Kind.CRASH, Component.translatable("log.reikocars.crash." + side), who, impact);
        Line last = lines.isEmpty() ? null : lines.getLast();
        if (same && last != null && last.kind() == Kind.CRASH) {
            if (last.number() < impact) {
                lines.set(lines.size() - 1, line);
            }
            return;
        }
        add(line);
    }

    /** {@code driver} won a race in it, in {@code time}. */
    public void won(String driver, String time) {
        totals = new Totals(totals.topSpeed(), totals.longestTrip(), totals.bestDrift(), totals.crashes(), totals.hardest(), totals.wins() + 1, totals.dry(), totals.burned());
        write(Kind.RACE, Component.literal(time), driver, -1.0);
    }

    /** {@code driver} banked {@code score} for a drift in it. */
    public void drifted(ServerPlayer driver, int score) {
        if (score <= totals.bestDrift()) {
            return;
        }
        totals = new Totals(totals.topSpeed(), totals.longestTrip(), score, totals.crashes(), totals.hardest(), totals.wins(), totals.dry(), totals.burned());
        if (score >= GOOD_DRIFT) {
            again(new Line(day(), blocks, Kind.DRIFT, Component.empty(), name(driver), score));
        }
    }

    /** Its owner's written {@code text} in it. */
    public boolean note(Player owner, String text) {
        String tidy = net.minecraft.util.StringUtil.filterText(text).strip();
        if (tidy.isEmpty()) {
            return false;
        }
        write(Kind.NOTE, Component.literal(tidy.length() > Logbook.LONGEST_NOTE ? tidy.substring(0, Logbook.LONGEST_NOTE) : tidy), name(owner), -1.0);
        return true;
    }

    // ---- looking it over ----

    /** Every tick, on the server. */
    public void tick() {
        if ((car.tickCount + car.getId()) % 20 == 0) {
            look();
            if ((car.tickCount + car.getId()) % 40 == 0) {
                CarRegister.note(car);
            }
        }
        if (driving != null && car.getControllingPassenger() == null) {
            parked();
        }
    }

    /** Writes down whatever's different about it since the last time. */
    public void look() {
        lookAtOwner();
        Seen was = seen;
        Seen is = Seen.of(car);
        seen = is;
        if (was == null || owners.isEmpty()) {
            return; // (nobody's, nobody writes in it)
        }
        String who = car.level().getGameTime() - handsAt <= HANDS ? hands : "";
        if (!is.plate.equals(was.plate) && !was.plate.isEmpty() && !is.plate.isEmpty()) {
            write(Kind.PLATE, Component.literal(is.plate), who, -1.0);
        }
        if (is.impounded != was.impounded) {
            write(is.impounded ? Kind.IMPOUNDED : Kind.RELEASED, Component.empty(), is.impounded && car.impound() != null ? car.impound().lotOwnerName() : "", -1.0);
        }
        if (is.renter != null && !is.renter.equals(was.renter)) {
            write(Kind.RENTED, Component.literal(car.rental() == null ? "" : renterName(is.renter)), "", -1.0);
        }
        if (is.past == Past.RESTORED && was.past == Past.WRECK) {
            write(Kind.RESTORED, Component.empty(), ownerName(), -1.0);
            return;
        }
        if (!isWhole()) {
            return; // still being built: it's all part of that
        }
        if (is.paint != was.paint) {
            again(new Line(day(), blocks, Kind.PAINT, Paint.swatch(is.paint), who, -1.0));
        } else if (!is.livery.equals(was.livery)) {
            again(new Line(day(), blocks, Kind.PAINT, Component.translatable(is.livery.isPlain() ? "log.reikocars.livery_off" : "log.reikocars.livery"), who, -1.0));
        }
        if (!is.stripes.equals(was.stripes)) {
            again(new Line(day(), blocks, Kind.PAINT, is.stripes.isNone() ? Component.translatable("log.reikocars.stripes_off") : is.stripes.pulls() == 1 ? Component.translatable("log.reikocars.stripes_one") : Component.translatable("log.reikocars.stripes", is.stripes.pulls()), who, -1.0));
        }
        if (!is.wrap.equals(was.wrap)) {
            again(new Line(day(), blocks, Kind.WRAP, is.wrap.isBlank() ? Component.translatable("log.reikocars.wrap_off") : Component.translatable("log.reikocars.wrap_on", is.wrap.title()), who, -1.0));
        }
        if (!is.upgrades.equals(was.upgrades)) {
            List<Component> fitted = new ArrayList<>(is.upgrades.describe(car.isElectric()));
            fitted.removeAll(was.upgrades.describe(car.isElectric()));
            if (!fitted.isEmpty()) {
                write(Kind.TUNED, ComponentUtils.formatList(fitted, Component.literal(", ")), who, -1.0);
            }
        }
        if (is.build != was.build) {
            lookAtParts(was.build == null ? stock() : was.build, is.build == null ? stock() : is.build, who);
        }
    }

    private Build stock() {
        return car.restomod() == null ? Build.EMPTY : car.restomod().frame().stock;
    }

    private void lookAtParts(Build was, Build is, String who) {
        if (!is.work().form().equals(was.work().form())) {
            List<Component> shape = car instanceof CustomCar custom ? com.reiko.cars.welding.Welding.lines(custom.carType(), is) : List.of();
            write(Kind.WELDED, shape.isEmpty() ? Component.translatable(is.work().form().half() == Metalwork.Half.WHOLE ? "log.reikocars.welded_plain" : "log.reikocars.cut_in_two") : shape.getFirst(), who, -1.0);
            return;
        }
        int on = 0;
        int off = 0;
        Component one = Component.empty();
        Component gone = Component.empty();
        for (PartSlot slot : PartSlot.values()) {
            Fitted before = was.get(slot);
            Fitted now = is.get(slot);
            if (now != null && (before == null || before.part() != now.part())) {
                if (slot == PartSlot.ENGINE) {
                    write(Kind.ENGINE, now.part().displayName(), who, -1.0);
                } else {
                    on++;
                    one = now.part().displayName();
                }
            } else if (now == null && before != null) {
                off++;
                gone = before.part().displayName();
            }
        }
        if (on > 0) {
            more(Kind.PARTS, one, who, on);
        }
        if (off > 0) {
            more(Kind.STRIPPED, gone, who, off);
        }
    }

    /** {@code count} parts on or off: with the others that went the same way that day. */
    private void more(Kind kind, Component what, String who, int count) {
        for (int i = lines.size() - 1; i >= 0 && i >= lines.size() - 3; i--) {
            Line line = lines.get(i);
            if (line.kind() == kind && line.day() == day() && line.who().equals(who)) {
                lines.set(i, new Line(line.day(), blocks, kind, what, who, line.number() + count));
                return;
            }
        }
        write(kind, what, who, count);
    }

    /** Writes {@code line}, over the last one if that says the same sort of thing on the same day. */
    private void again(Line line) {
        Line last = lines.isEmpty() ? null : lines.getLast();
        if (last != null && last.kind() == line.kind() && last.day() == line.day() && last.who().equals(line.who())) {
            lines.set(lines.size() - 1, line);
        } else {
            add(line);
        }
    }

    private void lookAtOwner() {
        UUID owner = car.owner();
        Owner last = owners.isEmpty() ? null : owners.getLast();
        if (owner == null || last != null && last.id().equals(owner)) {
            how = null;
            return;
        }
        String name = car.ownerName();
        CustomCar custom = car instanceof CustomCar made ? made : null;
        Kind kind;
        How came;
        if (last != null) {
            came = how == null ? How.GIVEN : how;
            kind = switch (came) {
                case BOUGHT -> Kind.BOUGHT;
                case TRADED -> Kind.TRADED;
                case REPOSSESSED -> Kind.REPOSSESSED;
                default -> Kind.GIVEN;
            };
        } else if (fromBefore) {
            came = How.ALREADY;
            kind = Kind.STARTED;
        } else if (custom != null && custom.past() != Past.NEW) {
            came = How.FOUND;
            kind = Kind.FOUND;
        } else if (custom != null && !custom.stats().canRun()) {
            came = How.BUILT;
            kind = Kind.FRAME;
        } else {
            came = How.NEW;
            kind = Kind.NEW;
        }
        write(kind, Component.literal(name), last == null ? "" : last.name(), kind == Kind.BOUGHT ? price : -1.0);
        owners.add(new Owner(owner, name, day(), blocks, came, came == How.BOUGHT || came == How.TRADED ? price : -1L));
        if (owners.size() > Logbook.MOST_OWNERS) {
            owners.remove(1); // (never the first)
        }
        how = null;
        price = -1L;
    }

    /** Whether it's been a whole car yet, rather than one that's still being built. */
    private boolean isWhole() {
        return !(car instanceof CustomCar) || lines.stream().anyMatch(line -> switch (line.kind()) {
            case STARTED, NEW, FOUND, BUILT, RESTORED -> true;
            default -> false;
        });
    }

    private String ownerName() {
        return car.ownerName();
    }

    private String renterName(UUID renter) {
        var server = car.getServer();
        ServerPlayer player = server == null ? null : server.getPlayerList().getPlayer(renter);
        return name(player);
    }

    private long day() {
        return car.level().getDayTime() / 24_000L;
    }

    private void add(Line line) {
        lines.add(line);
        while (lines.size() > Logbook.MOST_LINES) {
            int small = -1;
            for (int i = 1; i < lines.size() - Logbook.MOST_LINES / 4 && small < 0; i++) {
                small = lines.get(i).kind().isSmall() ? i : -1;
            }
            lines.remove(Mth.clamp(small, 1, lines.size() - 1));
        }
    }

    // ---- saving ----

    public Tag save(HolderLookup.Provider registries) {
        return Logbook.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), book()).result().orElseGet(net.minecraft.nbt.CompoundTag::new);
    }

    /** Reads what {@link #save} wrote, or for a car that was saved without one ({@code tag} null) starts it from here. */
    public void load(@Nullable Tag tag, HolderLookup.Provider registries) {
        setBook(tag == null ? null : Logbook.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).resultOrPartial().orElse(null));
        fromBefore = tag == null;
    }
}
