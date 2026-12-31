package com.reiko.cars.custom;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.PartPicker.Hit;
import com.reiko.cars.custom.PartPicker.Spot;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.paint.SprayGunItem;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.tuning.TuningKit;
import com.reiko.cars.tuning.TuningService;
import com.reiko.cars.tuning.Upgrades;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What can be changed on a ready-made car, by hand: its engine and what's bolted to it, its suspension, its rims and its tires come off
 * and any custom car's go on. The hood's opened with a wrench, the engine goes in and out on a hoist, and the rest wants the car up on
 * a lift. Nothing else about it comes apart: it's still the car it was, only with something better in it.
 */
public final class Restomod implements Workpiece {
    /** How far its hood opens, in degrees. */
    public static final float OPEN = 55.0F;
    /** How long the hood takes, as a share of it each tick. */
    private static final float LIFTS = 0.14F;
    /** How far through the body something on it can be got at from outside, in pixels: a wheel in its arch, but not the one on the far side. */
    private static final double THROUGH = 11.0;

    public final CarEntity car;
    private final FrameKind frame;
    @Nullable
    private Layout layout;
    @Nullable
    private RestomodStats stats;
    @Nullable
    private Build statsFor;
    private float up = -1.0F;
    private float upBefore;

    /** What someone's pointing at on one: {@code action} is what the use key does, one of {@link CustomCarActionPayload}'s, and {@code hits} the parts in line. */
    public record Aim(int action, List<Hit> hits, double distance) {
    }

    public Restomod(CarEntity car, FrameKind frame) {
        this.car = car;
        this.frame = frame;
    }

    // ---- what's in it ----

    /** Whether any of it isn't what it came with. */
    public boolean isChanged() {
        return car.isRestomod();
    }

    public FrameKind frame() {
        return frame;
    }

    @Override
    public Build build() {
        return isChanged() ? car.restomodBuild() : frame.stock;
    }

    @Override
    public void setBuild(Build build) {
        var fuel = car.fuelType();
        car.setRestomodBuild(build.equals(frame.stock) ? null : build);
        if (!car.level().isClientSide && car.fuelType() != fuel) {
            car.setFuel(0.0); // (what was in it is no good to it now)
        } else if (!car.level().isClientSide) {
            car.setFuel(car.fuel());
        }
    }

    @Override
    public Layout layout() {
        Build build = build();
        if (layout == null || layout.build != build) {
            layout = Layout.of(frame, build);
        }
        return layout;
    }

    /** What it can do with all that in it. */
    public RestomodStats stats() {
        Build build = build();
        if (stats == null || statsFor != build) {
            stats = new RestomodStats(frame, build);
            statsFor = build;
        }
        return stats;
    }

    /** What's in {@code build} that a car with these places didn't come with, by name: its engine, its springs and its wheels. */
    public static List<Component> changes(FrameKind frame, Build build) {
        List<Component> out = new ArrayList<>();
        for (PartSlot slot : new PartSlot[] {PartSlot.ENGINE, PartSlot.BOOST, PartSlot.HEADERS, PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION, PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS, PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS, PartSlot.RIM_FL, PartSlot.RIM_RL,
                PartSlot.TIRE_FL, PartSlot.TIRE_RL}) {
            Fitted fitted = build.get(slot);
            if (fitted != null && !fitted.withBolts(slot.kind.bolts).equals(frame.stock.get(slot))) {
                Component name = CustomPartItem.stack(fitted).getHoverName();
                if (out.stream().noneMatch(line -> line.getString().equals(name.getString()))) { // (the same at both ends)
                    out.add(name);
                }
            }
        }
        return out;
    }

    /** Whether its engine, or what's on top of that, is too tall for the hood it's under: then it comes up through it. */
    public boolean sticksOut() {
        return Math.max(0.2F, over(frame.stock)) < over(build());
    }

    /** How far above the hood the top of the engine in {@code build} is, in pixels. */
    private float over(Build build) {
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (engine == null) {
            return -10.0F;
        }
        FrameKind.Place at = frame.places("engine").getFirst();
        CustomPart intake = build.part(PartSlot.INTAKE);
        return at.y() + FrameKind.engine(engine).top() + com.reiko.cars.blower.Blowers.raises(build.part(PartSlot.BOOST)) + (intake == null ? 0.0F : com.reiko.cars.fuel.FuelSystems.height(build.get(PartSlot.INTAKE)))
                - frame.hoodAt(at.z());
    }

    // ---- its hood ----

    public boolean isHoodUp() {
        return car.isHoodUp();
    }

    public void setHoodUp(boolean open) {
        if (open == isHoodUp()) {
            return;
        }
        car.setHoodUp(open);
        Vec3 at = spot().toWorld(new float[] {0.0F, frame.belt, (frame.nose + frame.cowl) / 2.0F});
        car.level().playSound(null, at.x, at.y, at.z, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.7F, open ? 1.15F : 0.8F);
    }

    /** How far up its hood is on this client, 0 to 1. */
    public float hood(float partialTick) {
        float open = up < 0.0F ? isHoodUp() ? 1.0F : 0.0F : Mth.lerp(partialTick, upBefore, up);
        return open * open * (3.0F - 2.0F * open);
    }

    /**
     * Where the line from {@code from} along {@code along}, in its own pixels, goes through its hood; infinity if it doesn't. Shut, it's
     * got from above, or from in front, where the catch is; and open, from either side.
     */
    private double throughHood(Vec3 from, Vec3 along, double most) {
        double y = frame.belt + layout().rise(frame.cowl);
        double deep = frame.cowl - frame.nose;
        double slope = Math.atan2(frame.belt - frame.hoodAt(frame.nose), deep);
        // Turned about its hinge, until it's level and its front edge is straight ahead of that.
        double angle = slope - Math.toRadians(isHoodUp() ? OPEN : 0.0);
        Vec3 at = turned(from.subtract(0.0, y, frame.cowl), angle);
        Vec3 way = turned(along, angle);
        double away = -at.y / way.y;
        double z = at.z + way.z * away;
        if (away >= 0.0 && (way.y < 0.0 || isHoodUp()) && Math.abs(at.x + way.x * away) < frame.width - 1.0 && z < 0.5 && z > -deep / Math.cos(slope) - 0.5) {
            return away > most ? Double.POSITIVE_INFINITY : away;
        }
        if (!isHoodUp() && along.z > 0.0) {
            away = (frame.nose - from.z) / along.z;
            double high = from.y + along.y * away - layout().rise(frame.nose);
            if (away >= 0.0 && away <= most && Math.abs(from.x + along.x * away) < frame.width && high < frame.hoodAt(frame.nose) + 0.5 && high > frame.hoodAt(frame.nose) - 7.0) {
                return away;
            }
        }
        return Double.POSITIVE_INFINITY;
    }

    /** {@code v} turned about the hinge by {@code angle}: what's in front of it goes up. */
    private static Vec3 turned(Vec3 v, double angle) {
        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        return new Vec3(v.x, v.y * cos - v.z * sin, v.z * cos + v.y * sin);
    }

    // ---- what can be got at ----

    private static boolean isUnderHood(PartSlot slot) {
        return switch (slot) {
            case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, HEADERS -> true;
            default -> false;
        };
    }

    @Override
    @Nullable
    public Component outOfReach(Player player, PartSlot slot, boolean moves) {
        boolean tools = CarsConfig.get(CarsConfig.SHOP_TOOLS) && !player.hasInfiniteMaterials();
        if (isUnderHood(slot)) {
            return !isHoodUp() ? closed() : slot == PartSlot.ENGINE && moves && tools ? Component.translatable("restomod.reikocars.needs_hoist") : null;
        }
        return moves && tools && !car.isOnLift() ? Component.translatable("restomod.reikocars.needs_lift") : null;
    }

    @Override
    @Nullable
    public Component closed() {
        return isHoodUp() ? null : Component.translatable("restomod.reikocars.hood_shut");
    }

    /**
     * What {@code player}, with {@code held} in hand, is pointing at on it, looking along {@code way} from {@code eye}: its hood, or its parts
     * as far as they can be seen; or null, and then the use key does what it does to any car.
     */
    @Nullable
    public Aim aim(Player player, ItemStack held, Vec3 eye, Vec3 way, double reach) {
        if (!CarsConfig.get(CarsConfig.RESTOMODS)) {
            return null;
        }
        Spot spot = spot();
        Vec3 from = spot.toModel(eye);
        Vec3 along = spot.turn(way.normalize());
        double most = reach / spot.pixel();
        CustomPart part = CustomPartItem.of(held);
        if (part != null) {
            if (PartSlot.of(part.kind()).stream().noneMatch(frame::has)) {
                return null;
            }
            AABB room = new AABB(-frame.width - 1.0, 0.0, frame.nose - 2.0, frame.width + 1.0, frame.roof, frame.tail + 2.0);
            double away = room.contains(from) ? 0.0 : room.clip(from, from.add(along.scale(most))).map(hit -> hit.distanceTo(from)).orElse(Double.POSITIVE_INFINITY);
            return away == Double.POSITIVE_INFINITY ? null : new Aim(CustomCarActionPayload.FIT, List.of(), away * spot.pixel());
        }
        boolean wrench = WrenchItem.isWrench(held);
        boolean brush = held.getItem() instanceof WireBrushItem;
        boolean paints = (held.getItem() instanceof DyeItem || held.getItem() instanceof SprayGunItem) && !player.isShiftKeyDown();
        if (!wrench && !brush && !paints) {
            return null;
        }
        boolean raised = car.isOnLift() || !CarsConfig.get(CarsConfig.SHOP_TOOLS) || player.hasInfiniteMaterials();
        List<Hit> hits = new ArrayList<>();
        for (Hit hit : isChanged() || raised || isHoodUp() ? PartPicker.along(spot, layout(), eye, way, reach) : List.<Hit>of()) {
            PartSlot slot = hit.slot();
            if (slot == null || isUnderHood(slot) && !isHoodUp() || inside(from, along, hit.distance() / spot.pixel(), isUnderHood(slot)) > THROUGH) {
                continue;
            }
            Fitted fitted = build().get(slot);
            if (wrench ? raised || isUnderHood(slot) || !fitted.isTight() : brush ? fitted.worstRust() > Rust.CLEAN
                    : !frame.isFactory(build(), slot) && !frame.stock.fitted().contains(fitted) && Assembly.takesPaint(layout(), slot)) {
                hits.add(hit);
            }
        }
        double first = hits.isEmpty() ? Double.POSITIVE_INFINITY : hits.getFirst().distance();
        double hood = wrench ? throughHood(from, along, most) * spot.pixel() : Double.POSITIVE_INFINITY;
        if (hood < first) {
            return new Aim(CustomCarActionPayload.HOOD, List.of(), hood);
        }
        return hits.isEmpty() ? null : new Aim(-1, hits, first);
    }

    /** How far through its body the line from {@code from} along {@code along} has gone by {@code to}, in pixels. (There's nothing over an engine with the hood up.) */
    private double inside(Vec3 from, Vec3 along, double to, boolean engine) {
        Vec3 end = from.add(along.scale(to));
        double cabin = within(new AABB(-frame.width, frame.floor + 1.0, frame.cowl, frame.width, frame.roof, frame.tail), from, end);
        return engine ? cabin : cabin + within(new AABB(-frame.width, frame.floor + 1.0, frame.nose, frame.width, frame.hoodAt(frame.nose), frame.cowl), from, end);
    }

    /** How much of the way from {@code from} to {@code to} is in {@code box}. */
    private static double within(AABB box, Vec3 from, Vec3 to) {
        Vec3 in = box.contains(from) ? from : box.clip(from, to).orElse(null);
        Vec3 out = box.contains(to) ? to : box.clip(to, from).orElse(null);
        return in == null || out == null ? 0.0 : in.distanceTo(out);
    }

    // ---- working on it, by the rules in Assembly ----

    @Override
    public Spot spot() {
        return Spot.of(car);
    }

    @Override
    public int turns() {
        return (car.isOnLift() ? 2 : 1) + com.reiko.cars.workshop.Workshop.helpFor(car).bolts();
    }

    @Override
    public Level workLevel() {
        return car.level();
    }

    @Override
    public boolean isGone() {
        return car.isRemoved();
    }

    @Override
    public boolean isInReach(Player player) {
        double reach = player.blockInteractionRange() + car.length() / 2.0 + 1.5;
        return player.distanceToSqr(car) <= reach * reach;
    }

    @Override
    @Nullable
    public Component mayNot(Player player) {
        return !CarsConfig.get(CarsConfig.RESTOMODS) ? Component.translatable("restomod.reikocars.off")
                : !car.canManage(player) ? Component.translatable("car.reikocars.not_yours", car.ownerName())
                : car.isVehicle() && car.getControllingPassenger() != null ? Component.translatable("custom.reikocars.everyone_out")
                : car.isPassenger() || car.getDeltaMovement().horizontalDistanceSqr() > 0.001 ? Component.translatable("custom.reikocars.moving") : null;
    }

    @Override
    @Nullable
    public Component refusal(PartSlot slot, Fitted fitted) {
        return Assembly.refusal(frame, build(), slot, fitted);
    }

    @Override
    @Nullable
    public PartSlot slotFor(CustomPart part, Vec3 from, Vec3 way) {
        return Assembly.slotFor(layout(), part, from, way);
    }

    @Override
    @Nullable
    public Component stuck(PartSlot slot) {
        return Assembly.stuck(frame, build(), slot);
    }

    @Override
    public void settle(PartSlot slot, ItemStack stack) {
        float worn = stack.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F);
        CarCondition condition = car.condition();
        if (slot == PartSlot.ENGINE) {
            condition = condition.with(CarCondition.Part.ENGINE, worn);
            if (worn >= 1.0F) {
                condition = condition.with(CarCondition.Part.OIL, 1.0F);
            }
        } else if (slot.kind == PartKind.TIRE) {
            int on = (int) PartSlot.TIRES.stream().filter(build()::has).count();
            condition = condition.with(CarCondition.Part.TIRES, (condition.tires() * (on - 1) + worn) / Math.max(1, on));
        }
        car.setCondition(condition);
    }

    @Override
    public List<ItemStack> takeOff(PartSlot slot) {
        List<ItemStack> out = new ArrayList<>();
        Fitted on = build().get(slot);
        PartSlot tire = slot.kind == PartKind.RIM ? slot.wheelmate() : null;
        if (tire != null && build().has(tire)) {
            out.addAll(takeOff(tire));
        }
        CarCondition condition = car.condition();
        ItemStack stack = CustomPartItem.stack(build().get(slot));
        float worn = slot == PartSlot.ENGINE ? condition.engine() : slot.kind == PartKind.TIRE ? condition.tires() : 1.0F;
        if (worn < 0.995F) {
            stack.set(ModDataComponents.PART_CONDITION.get(), Math.round(worn * 100.0F) / 100.0F);
        }
        out.add(stack);
        out.addAll(kits(slot));
        setBuild(build().without(slot));
        if (slot == PartSlot.ENGINE) {
            car.setCondition(condition.with(CarCondition.Part.ENGINE, 1.0F).with(CarCondition.Part.OIL, 1.0F));
        } else if (slot.kind == PartKind.TIRE && PartSlot.TIRES.stream().noneMatch(build()::has)) {
            car.setCondition(condition.with(CarCondition.Part.TIRES, 1.0F));
        }
        return com.reiko.cars.wheels.Mounting.together(on, out);
    }

    /** What a Tuning Bench fitted to what's coming off {@code slot}: that was made for the part it's on, and comes off with it. */
    private List<ItemStack> kits(PartSlot slot) {
        List<ItemStack> out = new ArrayList<>();
        Upgrades tuned = car.upgrades();
        if (slot == PartSlot.ENGINE) {
            for (int i = 0; i < tuned.engine(); i++) {
                out.add(TuningService.stackOf(TuningKit.ENGINE));
            }
            if (tuned.turbo()) {
                out.add(TuningService.stackOf(TuningKit.TURBO));
            }
            tuned = tuned.withEngine(0).withTurbo(false);
        } else if (slot.kind == PartKind.TIRE && TuningKit.tiresKit(tuned.tires()) != null) {
            out.add(TuningService.stackOf(TuningKit.tiresKit(tuned.tires())));
            tuned = tuned.withTires(Upgrades.Tires.STOCK);
        } else if (slot.kind == PartKind.SUSPENSION && tuned.suspension() != Upgrades.Suspension.STOCK) {
            out.add(TuningService.stackOf(tuned.suspension() == Upgrades.Suspension.LIFTED ? TuningKit.LIFT : TuningKit.LOWERING));
            tuned = tuned.withSuspension(Upgrades.Suspension.STOCK);
        }
        if (!out.isEmpty()) {
            car.setUpgrades(tuned);
        }
        return out;
    }

    /** Whether what {@code kit} goes on is still what the car came with: it won't go on anything else. */
    public boolean takes(TuningKit kit) {
        return switch (kit) {
            case ENGINE, TURBO -> isStock(PartSlot.ENGINE);
            case SPORT_TIRES, OFF_ROAD_TIRES, WINTER_TIRES -> PartSlot.TIRES.stream().allMatch(this::isStock);
            case LOWERING, LIFT -> isStock(PartSlot.FRONT_SUSPENSION) && isStock(PartSlot.REAR_SUSPENSION);
            default -> true;
        };
    }

    private boolean isStock(PartSlot slot) {
        return build().has(slot) && build().part(slot) == frame.stock.part(slot);
    }

    @Override
    public int baseColor() {
        return car.color();
    }

    @Override
    public void setBaseColor(int color) {
        car.setColor(color);
    }

    @Override
    public int rust(@Nullable PartSlot slot) {
        Fitted fitted = slot == null ? null : build().get(slot);
        return fitted == null ? Rust.CLEAN : fitted.worstRust();
    }

    @Override
    public int rustLeft() {
        return build().rusty();
    }

    @Override
    @Nullable
    public Component hidden(@Nullable PartSlot slot) {
        return slot != null && isUnderHood(slot) ? closed() : null;
    }

    private final Rust.Brushing brushing = new Rust.Brushing();

    @Override
    public boolean brush(@Nullable PartSlot slot, boolean atOnce) {
        if (slot == null || !build().has(slot) || !atOnce && !brushing.stroke(slot)) {
            return false;
        }
        setBuild(build().with(slot, build().get(slot).scrubbed(atOnce ? Rust.CLEAN : rust(slot) - 1)));
        return true;
    }

    @Override
    public List<BuildStats.Problem> problems() {
        return stats().problems;
    }

    @Override
    public Component workName() {
        return car.getDisplayName();
    }

    @Override
    public Component slotName(PartSlot slot) {
        return frame.slotName(slot);
    }

    @Override
    public Vec3 middle() {
        return car.position().add(0.0, 0.5, 0.0);
    }

    @Override
    public void worked(Player player) {
        RestomodStats stats = stats();
        if (!isChanged() || !stats.canRun() || !(player instanceof ServerPlayer builder)) {
            return;
        }
        player.displayClientMessage(Component.translatable("custom.reikocars.ready"), true);
        if (!isStock(PartSlot.ENGINE)) {
            CarAdvancements.award(builder, "restomod");
            if (stats.horsepower >= 2.0 * stats.stockHorsepower && (car.carType().storageRows >= 6 || car.carType() == com.reiko.cars.car.CarType.MINIVAN)) {
                CarAdvancements.award(builder, "sleeper");
            }
        }
    }

    // ---- driving it ----

    /** Once a tick on the server, having gone {@code blocks}. */
    public void afterDriving(double blocks) {
        if (isHoodUp() && blocks > 0.03) {
            setHoodUp(false);
        }
        if (isChanged() && blocks > 0.08 && car.tickCount % 20 == 0 && car.isEngineRunning() && !car.isElectric()) {
            EnginePower engine = stats().engine;
            double load = Math.min(1.0, blocks / Math.max(0.1, stats().topSpeed * CarsConfig.get(CarsConfig.SPEED)));
            if (engine.isOverstrained() && CarsConfig.get(CarsConfig.ENGINE_FAILURES) && car.getRandom().nextDouble() < (engine.strain - EnginePower.BREAKS) * 0.05 * load * load) {
                Engines.blow(car, this, engine, null);
            }
        }
    }

    /** Once a tick on a client. */
    public void animate() {
        float to = isHoodUp() ? 1.0F : 0.0F;
        upBefore = up < 0.0F ? to : up;
        up = up < 0.0F ? to : Mth.approach(up, to, LIFTS);
    }
}
