package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartPicker.Hit;
import com.reiko.cars.custom.PartPicker.Spot;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Past;
import com.reiko.cars.custom.Restomod;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.WireBrushItem;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.custom.WrenchItem;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.network.EngineStandActionPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.SprayGunItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Working by hand on a custom car, or on an engine on its stand, on the player's side: which part they're pointing at with a part, a
 * wrench, a wire brush or a dye in their hand, what the use key does to it, and showing them. A part in hand is drawn see-through where it'd go; the one a tool or
 * a dye is on is outlined, through whatever's in front of it; and a panel beside the crosshair says what it is, how its bolts
 * are and what the car still needs.
 */
public final class HandTools {
    public static final int GOOD = 0xFF5BE37D;
    public static final int BAD = 0xFFFF5A4A;
    public static final int LOOSE = 0xFFFFB43C;

    /**
     * What the use key would do: {@code action} (one of {@link CustomCarActionPayload}'s) to what's in {@code slot}, or to the frame
     * if that's null. {@code part} is the one in hand, if there is one, and {@code no} why it can't be done. {@code pick} is which
     * of the {@code of} parts in line it is.
     */
    private record Target(Workpiece car, int action, @Nullable PartSlot slot, @Nullable CustomPart part, @Nullable Component no, int pick, int of) {
        /** Whether it's working an add-on, with nothing in hand. */
        boolean byHand() {
            return action == CustomCarActionPayload.USE || action == CustomCarActionPayload.USE_OTHER;
        }

        /** Whether there's nothing to do, though nothing's stopping it: its bolts are all tight, or there's no rust on it, or it's covered in that already. */
        boolean idle() {
            return action == CustomCarActionPayload.COVER && (no != null || UpholsteryItem.of(Minecraft.getInstance().player.getMainHandItem()).equals(car.build().get(slot).covering())
                    && (slot.kind.isMetal() || car.rust(slot) == Rust.CLEAN)) || action == CustomCarActionPayload.COVER_ALL && toCover(car).isEmpty()
                    || action == CustomCarActionPayload.BRUSH && car.rust(slot) == Rust.CLEAN || action == CustomCarActionPayload.TIGHTEN && (slot == null || !car.build().has(slot) || car.build().get(slot).isTight());
        }
    }

    /** What a bare hand works. */
    private static final java.util.Set<PartSlot> BY_HAND = java.util.EnumSet.of(PartSlot.WINCH, PartSlot.PLOW, PartSlot.LIGHT_BAR, PartSlot.SUBWOOFER, PartSlot.PUMPS, PartSlot.SLEEPER,
            PartSlot.FUSE_BOX, PartSlot.SWITCH_PANEL, PartSlot.SIREN, PartSlot.RESCUE, PartSlot.FIRE_PUMP, PartSlot.BED, PartSlot.KITCHEN, PartSlot.CUPBOARDS, PartSlot.NOOK, PartSlot.COUNTER, PartSlot.MENU_BOARD, PartSlot.AWNING,
            PartSlot.ROOF_EXTRA, PartSlot.DRAWERS, PartSlot.WATER_TANK, PartSlot.CAN_RACK, PartSlot.CRANE, PartSlot.PARTS_DRAWERS, PartSlot.WORKBENCH, PartSlot.SHOP_POWER, PartSlot.FLUIDS,
            PartSlot.WORK_LIGHT);

    /** (There's nothing to do to a headache rack, nor to most of what goes on a roof.) */
    private static boolean isByHand(CustomCar car, @Nullable PartSlot slot) {
        return slot == PartSlot.REAR_BODY ? car.workshop().isShop() : BY_HAND.contains(slot) && (slot != PartSlot.SLEEPER || car.insideBeds() > 0) && (slot != PartSlot.ROOF_EXTRA || com.reiko.cars.custom.Tents.on(car.build()) != null);
    }

    /** What works as well with {@code held} in hand as with nothing: a tank of water with something to fill, and a rack for a Jerry Can. */
    private static boolean isByHand(CustomCar car, @Nullable PartSlot slot, ItemStack held) {
        boolean can = com.reiko.cars.expedition.JerryCanItem.isCan(held);
        return held.isEmpty() ? isByHand(car, slot)
                : slot == PartSlot.CRANE ? !com.reiko.cars.hoist.EngineSwap.of(held).isEmpty() && car.rigging().isStowed()
                : slot == PartSlot.FLUIDS ? car.workshop().carries() > 0 && !held.is(Items.GLASS_BOTTLE)
                : slot == PartSlot.CAN_RACK ? can
                : (slot == PartSlot.WATER_TANK || slot == PartSlot.DRAWERS && car.trip().hasTap() && car.trip().isDrawn()) && (held.is(Items.BUCKET) || held.is(Items.GLASS_BOTTLE)
                        || can && com.reiko.cars.expedition.JerryCanItem.bucketsThatFit(held, new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000)) > 0);
    }

    /** Whether there's anything on a car that {@code held} goes with like that. */
    private static boolean isVessel(ItemStack held) {
        return held.is(Items.BUCKET) || held.is(Items.GLASS_BOTTLE) || com.reiko.cars.expedition.JerryCanItem.isCan(held)
                || net.neoforged.neoforge.fluids.FluidUtil.getFluidContained(held).filter(com.reiko.cars.car.CarFuel::isFuel).isPresent();
    }

    @Nullable
    private static Target target;
    /** Where the winch's hook they're carrying would go, if they are. */
    @Nullable
    private static WinchHands.Aim aim;
    @Nullable
    private static CustomCar hookOf;
    /** Whose door (or whatever else opens) they were last found looking at. */
    @Nullable
    private static CustomCar opening;
    /** How many parts deeper than the nearest the scroll wheel's gone, and what the nearest was then. */
    private static int deeper;
    @Nullable
    private static PartSlot nearest;
    /** Whether a part's gone on since the use key went down: the next one waits for another click. */
    private static boolean justFitted;

    private HandTools() {
    }

    // ---- what they're pointing at ----

    public static void tick(Minecraft minecraft) {
        if (!minecraft.options.keyUse.isDown()) {
            justFitted = false;
        }
        target = minecraft.player == null || minecraft.level == null ? null : find(minecraft, minecraft.player);
        hookOf = minecraft.player == null || minecraft.level == null ? null : WinchHands.truck(minecraft.player);
        aim = hookOf == null ? null : WinchHands.aim(minecraft.player, hookOf);
    }

    @Nullable
    private static Target find(Minecraft minecraft, LocalPlayer player) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        boolean wrench = WrenchItem.isWrench(held);
        boolean brush = held.getItem() instanceof WireBrushItem;
        boolean gun = held.getItem() instanceof SprayGunItem;
        boolean strippers = held.is(com.reiko.cars.registry.ModItems.WIRE_STRIPPERS.get());
        boolean roll = held.getItem() instanceof UpholsteryItem;
        if (part == null && !wrench && !brush && !gun && !strippers && !roll && !(held.getItem() instanceof DyeItem) && !held.isEmpty() && !isVessel(held) || player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = player.blockInteractionRange() + 1.0;
        double full = reach;
        BlockHitResult wall = minecraft.level.clip(new ClipContext(eye, eye.add(way.scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (wall.getType() != HitResult.Type.MISS) {
            reach = wall.getLocation().distanceTo(eye) + 0.05;
        }
        if (held.isEmpty() && com.reiko.cars.electric.HomeCharger.seenWithPlug(player)) {
            return null; // (there's a plug in it)
        }
        if (held.isEmpty() || isVessel(held)) {
            return withBareHands(minecraft, player, held, eye, way, reach);
        }
        if (part != null && part.kind() == PartKind.ENGINE) {
            Target crane = withBareHands(minecraft, player, held, eye, way, reach); // (a crane takes it off their hands)
            if (crane != null) {
                return crane;
            }
        }
        if (strippers) {
            return withStrippers(minecraft, eye, way, reach);
        }
        Workpiece car = null;
        List<Hit> hits = List.of();
        double best = Double.MAX_VALUE;
        for (CustomCar other : minecraft.level.getEntitiesOfClass(CustomCar.class, new AABB(eye, eye).inflate(reach + 5.0))) {
            Layout layout = other.layout();
            List<Hit> on = PartPicker.along(other, layout, eye, way, reach);
            if (on.isEmpty() && (part == null || !PartPicker.through(other, layout.frame, eye, way, reach))) {
                continue;
            }
            double away = on.isEmpty() ? reach + other.distanceTo(player) : on.getFirst().distance();
            if (away < best) {
                best = away;
                car = other;
                hits = on;
            }
        }
        for (CustomTrailer other : minecraft.level.getEntitiesOfClass(CustomTrailer.class, new AABB(eye, eye).inflate(reach + 8.0))) {
            List<Hit> on = PartPicker.along(other, other.layout(), eye, way, reach);
            if (on.isEmpty() && (part == null || !PartPicker.through(other, other.frame(), eye, way, reach))) {
                continue;
            }
            double away = on.isEmpty() ? reach + other.distanceTo(player) : on.getFirst().distance();
            if (away < best) {
                best = away;
                car = other;
                hits = on;
            }
        }
        Restomod.Aim at = null;
        for (CarEntity other : minecraft.level.getEntitiesOfClass(CarEntity.class, new AABB(eye, eye).inflate(reach + 5.0), made -> made.restomod() != null)) {
            Restomod.Aim on = other.restomod().aim(player, held, eye, way, reach);
            if (on != null && on.distance() < best) {
                best = on.distance();
                car = other.restomod();
                at = on;
                hits = on.hits();
            }
        }
        for (EngineStandBlockEntity stand : EngineStandBlockEntity.IN_SIGHT) {
            if (stand.getLevel() != minecraft.level || stand.isGone() || part != null && (part.kind() == PartKind.ENGINE || part.isCase())
                    || stand.middle().distanceToSqr(eye) > (full + 2.0) * (full + 2.0)) {
                continue;
            }
            // (An engine doesn't get in its own way, nor does its stand.)
            double most = wall.getType() != HitResult.Type.MISS && !wall.getBlockPos().equals(stand.getBlockPos()) ? reach : full;
            List<Hit> on = PartPicker.along(stand.spot(), stand.layout(), eye, way, most);
            AABB room = new AABB(stand.getBlockPos()).expandTowards(0.0, 0.3, 0.0).inflate(0.15);
            if (on.isEmpty() && (part == null || room.clip(eye, eye.add(way.scale(most))).isEmpty())) {
                continue;
            }
            double away = on.isEmpty() ? most + stand.middle().distanceTo(eye) : on.getFirst().distance();
            if (away < best) {
                best = away;
                car = stand;
                hits = on;
            }
        }
        if (car == null) {
            return null;
        }
        if (car instanceof Restomod && at.action() == CustomCarActionPayload.HOOD) {
            return new Target(car, CustomCarActionPayload.HOOD, null, null, car.mayNot(player), 0, 1);
        }
        if (part != null) {
            Spot spot = car.spot();
            PartSlot slot = car.slotFor(part, spot.toModel(eye), spot.turn(way));
            Component far = slot == null ? null : car.outOfReach(player, slot, true);
            Component no = far != null ? far : car.refusal(slot == null ? PartSlot.of(part.kind()).getFirst() : slot, Assembly.aimed(car, slot, CustomPartItem.fitted(held, 0), eye, way));
            no = no != null ? no : com.reiko.cars.wheels.Mounting.byHand(player, held);
            return new Target(car, CustomCarActionPayload.FIT, slot, part, no, 0, 1);
        }
        if (brush) {
            return toBrush(car, hits);
        }
        boolean sneaking = player.isShiftKeyDown();
        if (roll) {
            return toCover(car, hits, sneaking);
        }
        if (!wrench) {
            boolean all = sneaking && !gun;
            PartSlot slot = all ? null : hits.getFirst().slot();
            Component no = gun && SprayGunItem.load(held) == null ? Component.translatable("item.reikocars.spray_gun.empty_now")
                    : slot == null || Assembly.takesPaint(car.layout(), slot) || !gun && car.build().part(slot).isCovered() ? null
                    : Component.translatable(car.build().get(slot).plating() != null ? "custom.reikocars.plated" : "custom.reikocars.no_paint");
            return new Target(car, all ? CustomCarActionPayload.PAINT_ALL : CustomCarActionPayload.PAINT, slot, null, no, 0, 1);
        }
        List<PartSlot> inLine = hits.stream().map(Hit::slot).filter(java.util.Objects::nonNull).toList();
        PartSlot first = inLine.isEmpty() ? null : inLine.getFirst();
        if (!sneaking || first != nearest) {
            deeper = 0;
            nearest = first;
        }
        if (sneaking && first != null) {
            int pick = Math.floorMod(deeper, inLine.size());
            PartSlot slot = inLine.get(pick);
            Component far = car.outOfReach(player, slot, car.build().get(slot).bolts() == 0 || player.hasInfiniteMaterials());
            return new Target(car, CustomCarActionPayload.LOOSEN, slot, null, far != null ? far : car.stuck(slot), pick, inLine.size());
        }
        // Whatever's loose, however deep it is; or close to where they're looking.
        PartSlot loose = null;
        for (PartSlot slot : inLine) {
            if (loose == null && !car.build().get(slot).isTight()) {
                loose = slot;
            }
        }
        if (loose == null) {
            Workpiece on = car;
            loose = near(car, hits.getFirst().at(), slot -> !on.build().get(slot).isTight() && on.outOfReach(player, slot, false) == null);
        }
        return new Target(car, CustomCarActionPayload.TIGHTEN, loose != null ? loose : first, null, null, 0, 1);
    }

    /** With nothing in hand: a truck's winch, plow or light bar, a subwoofer, or somewhere to sleep, if that's the nearest thing on it they're pointing at. */
    @Nullable
    private static Target withBareHands(Minecraft minecraft, LocalPlayer player, ItemStack held, Vec3 eye, Vec3 way, double reach) {
        for (CustomCar truck : minecraft.level.getEntitiesOfClass(CustomCar.class, new AABB(eye, eye).inflate(reach + 5.0))) {
            if (!truck.workshop().isShop() && BY_HAND.stream().noneMatch(truck.build()::has)) {
                continue;
            }
            List<Hit> on = PartPicker.along(truck, truck.layout(), eye, way, reach);
            if (!on.isEmpty() && isByHand(truck, on.getFirst().slot(), held)) {
                return new Target(truck, player.isShiftKeyDown() ? CustomCarActionPayload.USE_OTHER : CustomCarActionPayload.USE, on.getFirst().slot(), null, null, 0, 1);
            }
        }
        return null;
    }

    /** With wire strippers: anywhere on a car that's got something to wire up is as good as its fuse box. */
    @Nullable
    private static Target withStrippers(Minecraft minecraft, Vec3 eye, Vec3 way, double reach) {
        Target best = null;
        double nearest = Double.MAX_VALUE;
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, new AABB(eye, eye).inflate(reach + 5.0))) {
            PartSlot slot = car.build().has(PartSlot.FUSE_BOX) ? PartSlot.FUSE_BOX : PartSlot.SWITCH_PANEL;
            List<Hit> on = car.build().has(slot) ? PartPicker.along(car, car.layout(), eye, way, reach) : List.of();
            if (!on.isEmpty() && on.getFirst().distance() < nearest) {
                nearest = on.getFirst().distance();
                best = new Target(car, CustomCarActionPayload.USE, slot, null, null, 0, 1);
            }
        }
        return best;
    }

    /** What opens, on a custom car they're standing by and looking at, if that's the nearest thing on it; or null. */
    @Nullable
    static Hit opens(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = player.blockInteractionRange() + 1.0;
        BlockHitResult wall = minecraft.level.clip(new ClipContext(eye, eye.add(way.scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        reach = wall.getType() == HitResult.Type.MISS ? reach : wall.getLocation().distanceTo(eye) + 0.05;
        opening = null;
        Hit nearest = null;
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, new AABB(eye, eye).inflate(reach + 5.0))) {
            List<Hit> on = PartPicker.along(car, car.layout(), eye, way, reach);
            if (!on.isEmpty() && (nearest == null || on.getFirst().distance() < nearest.distance())) {
                nearest = on.getFirst();
                opening = car;
            }
        }
        if (nearest == null || nearest.slot() == null) {
            return null;
        }
        // (A mirror's on its door, and the hinges are what the door hangs on.)
        CustomPart part = opening.build().part(nearest.slot());
        com.reiko.cars.custom.Leaf.Opens door = com.reiko.cars.custom.Leaf.Opens.door(nearest.slot());
        if (nearest.slot() == PartSlot.REAR_BODY) {
            return opening.openings().hasBackDoor() ? nearest : null;
        }
        return part != null && com.reiko.cars.custom.OpenState.opens(part) && (door == null || opening.openings().has(door)) ? nearest : null;
    }

    /** The door key: opens or shuts the door by our seat, or what we're looking at from outside. */
    static void open(Minecraft minecraft) {
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof CustomCar) {
            PacketDistributor.sendToServer(new com.reiko.cars.network.CarActionPayload(com.reiko.cars.network.CarActionPayload.DOOR));
            return;
        }
        Hit at = opens(minecraft);
        if (at != null && opening != null) {
            minecraft.player.swing(InteractionHand.MAIN_HAND);
            PacketDistributor.sendToServer(new CustomCarActionPayload(opening.getId(), CustomCarActionPayload.OPEN, at.slot()));
        }
    }

    /** What the use key does to what {@code at} is on. */
    private static List<Component> byHand(CustomCar truck, PartSlot slot) {
        return switch (slot) {
            case WINCH -> {
                com.reiko.cars.addon.Winch winch = truck.winch();
                if (!winch.isHooked()) {
                    yield List.of(Component.translatable(truck.winchHook().isStowed() ? "custom.reikocars.panel.winch_take" : "custom.reikocars.panel.winch_stow"));
                }
                yield List.of(Component.translatable(winch.isHandCranked() ? "custom.reikocars.panel.winch_crank" : truck.isReeling() ? "custom.reikocars.panel.winch_stop"
                        : "custom.reikocars.panel.winch_reel"), Component.translatable("custom.reikocars.panel.winch_unhook"));
            }
            case FUSE_BOX, SWITCH_PANEL -> List.of(Component.translatable("custom.reikocars.panel.wiring"));
            case SUBWOOFER, PUMPS -> List.of(Component.translatable(truck.isShowing() ? "custom.reikocars.panel.show_end" : "custom.reikocars.panel.show"));
            case SLEEPER -> List.of(Component.translatable("custom.reikocars.panel.sleep"));
            case SIREN -> List.of(Component.translatable(truck.duty().siren() == com.reiko.cars.emergency.Siren.HAND ? "duty.reikocars.panel.crank"
                    : truck.sirenOn() ? "duty.reikocars.panel.siren_off" : "duty.reikocars.panel.siren_on"));
            case FIRE_PUMP -> List.of(Component.translatable("fire.reikocars.water_level", truck.water() / 1000, truck.waterCapacity() / 1000));
            case RESCUE -> {
                com.reiko.cars.emergency.Patients patients = truck.duty().patients;
                String kind = patients.isCell() ? "cell" : "stretcher";
                yield !patients.isRoom() ? List.of(Component.translatable("duty.reikocars.panel.bandage"))
                        : patients.aboard() != null ? List.of(Component.translatable("duty.reikocars.panel." + kind + "_out", patients.aboard().getDisplayName()))
                        : List.of(Component.translatable("duty.reikocars.panel." + kind), Component.translatable("duty.reikocars.panel." + kind + "_self"));
            }
            case BED, KITCHEN, CUPBOARDS, NOOK, COUNTER, MENU_BOARD, AWNING -> home(truck, slot);
            case ROOF_EXTRA, DRAWERS, WATER_TANK, CAN_RACK -> trip(truck, slot);
            case REAR_BODY, CRANE, PARTS_DRAWERS, WORKBENCH, SHOP_POWER, FLUIDS, WORK_LIGHT -> shop(truck, slot);
            case PLOW -> List.of(Component.translatable(truck.isPlowDown() ? "custom.reikocars.panel.plow_up" : "custom.reikocars.panel.plow_down"));
            default -> List.of(Component.translatable(truck.isBarLit() ? "custom.reikocars.panel.bar_off" : "custom.reikocars.panel.bar_on"));
        };
    }

    /** The same for a truck that's a workshop. */
    private static List<Component> shop(CustomCar truck, PartSlot slot) {
        com.reiko.cars.workshop.Workshop shop = truck.workshop();
        LocalPlayer player = Minecraft.getInstance().player;
        boolean empty = player == null || player.getMainHandItem().isEmpty();
        return switch (slot) {
            case REAR_BODY -> List.of(Component.translatable("custom.reikocars.panel.cupboards"), Component.translatable(shop.isOpen() ? "custom.reikocars.panel.lockers_shut" : "custom.reikocars.panel.lockers_open"));
            case PARTS_DRAWERS -> List.of(Component.translatable("custom.reikocars.panel.cupboards"));
            case WORKBENCH -> !shop.isBenchDown() ? List.of(Component.translatable("custom.reikocars.panel.bench_down"))
                    : List.of(Component.translatable("custom.reikocars.panel.bench_use"), Component.translatable("custom.reikocars.panel.bench_up"));
            case SHOP_POWER -> {
                boolean air = truck.build().part(slot).stat("blows") > 0.0F;
                yield !air ? List.of(Component.translatable("custom.reikocars.panel.weld"), Component.translatable("custom.reikocars.panel.jump"))
                        : !shop.isRunning() ? List.of(Component.translatable("custom.reikocars.panel.air_on"))
                        : !shop.welds() ? List.of(Component.translatable("custom.reikocars.panel.air_off"))
                        : List.of(Component.translatable("custom.reikocars.panel.weld"), Component.translatable("custom.reikocars.panel.jump_or_off"));
            }
            case FLUIDS -> {
                List<Component> lines = new ArrayList<>();
                if (shop.carries() > 0) {
                    lines.add(shop.level());
                    lines.add(Component.translatable(empty ? "custom.reikocars.panel.fuel_car" : "custom.reikocars.panel.fuel_pour"));
                }
                if (shop.lubes() && empty) {
                    lines.add(Component.translatable(shop.carries() > 0 ? "custom.reikocars.panel.lube_other" : "custom.reikocars.panel.lube"));
                }
                yield lines;
            }
            case WORK_LIGHT -> List.of(Component.translatable(shop.isLit() ? "custom.reikocars.panel.floods_off" : "custom.reikocars.panel.floods_on"));
            default -> {
                com.reiko.cars.workshop.Rigging rigging = truck.rigging();
                yield rigging.hasCar() ? List.of(Component.translatable("custom.reikocars.panel.crane_press"))
                        : rigging.hasEngine() ? List.of(Component.translatable(rigging.isInHand() ? "custom.reikocars.panel.crane_let_hang" : "custom.reikocars.panel.crane_guide"),
                                Component.translatable("custom.reikocars.panel.crane_put_away"))
                        : !empty ? List.of(Component.translatable("custom.reikocars.panel.crane_hang"))
                        : List.of(Component.translatable(rigging.isInHand() ? "custom.reikocars.panel.crane_stow" : "custom.reikocars.panel.crane_take"));
            }
        };
    }

    /** The same for what there is for a long trip. */
    private static List<Component> trip(CustomCar car, PartSlot slot) {
        com.reiko.cars.expedition.Expedition trip = car.trip();
        LocalPlayer player = Minecraft.getInstance().player;
        ItemStack held = player == null ? ItemStack.EMPTY : player.getMainHandItem();
        return switch (slot) {
            case ROOF_EXTRA -> !trip.isPitched() ? List.of(Component.translatable("custom.reikocars.panel.tent_up"))
                    : List.of(Component.translatable("custom.reikocars.panel.sleep"), Component.translatable("custom.reikocars.panel.tent_down"));
            case DRAWERS -> !held.isEmpty() ? List.of(Component.translatable("fire.reikocars.water_level", car.water() / 1000, car.waterCapacity() / 1000), Component.translatable("custom.reikocars.panel.fill"))
                    : !trip.isDrawn() ? List.of(Component.translatable("custom.reikocars.panel.drawer_out"))
                    : List.of(Component.translatable(car.build().part(slot).stat("crafts") > 0.0F ? "custom.reikocars.panel.craft" : car.build().part(slot).stat("burners") > 0.0F ? "custom.reikocars.panel.cook"
                            : "custom.reikocars.panel.cupboards"), Component.translatable("custom.reikocars.panel.drawer_in"));
            case WATER_TANK -> {
                List<Component> lines = new ArrayList<>(List.of(Component.translatable("fire.reikocars.water_level", car.water() / 1000, car.waterCapacity() / 1000)));
                if (!held.isEmpty()) {
                    lines.add(Component.translatable("custom.reikocars.panel.fill"));
                }
                if (car.build().part(slot).stat("shower") > 0.0F) {
                    lines.add(Component.translatable("custom.reikocars.panel.shower"));
                }
                yield lines;
            }
            default -> {
                if (!held.isEmpty()) {
                    yield List.of(Component.translatable("custom.reikocars.panel.can_on"));
                }
                List<Component> lines = new ArrayList<>();
                for (int spot = 0; spot < trip.canRoom(); spot++) {
                    if (trip.can(spot) != com.reiko.cars.expedition.JerryCanItem.Load.NONE) {
                        lines.add(Component.translatable("expedition.reikocars.can." + trip.can(spot).name().toLowerCase(java.util.Locale.ROOT)));
                    }
                }
                if (lines.isEmpty()) {
                    yield List.of(Component.translatable("custom.reikocars.panel.rack_empty"));
                }
                lines.add(Component.translatable("custom.reikocars.panel.can_off"));
                lines.add(Component.translatable("custom.reikocars.panel.pour_cans"));
                yield lines;
            }
        };
    }

    /** The same for what's in a home, or on the side of a food truck. */
    private static List<Component> home(CustomCar car, PartSlot slot) {
        com.reiko.cars.home.Home home = car.home();
        LocalPlayer player = Minecraft.getInstance().player;
        boolean staff = player == null || home.isStaff(player);
        if (home.isServing() && !staff) {
            return List.of(Component.translatable("custom.reikocars.panel.buy"));
        }
        return switch (slot) {
            case BED -> List.of(Component.translatable("custom.reikocars.panel.sleep"));
            case KITCHEN -> List.of(Component.translatable("custom.reikocars.panel.cook"));
            case CUPBOARDS -> List.of(Component.translatable("custom.reikocars.panel.cupboards"));
            case MENU_BOARD -> List.of(Component.translatable("custom.reikocars.panel.prices"));
            case COUNTER -> !home.isServing() ? List.of(Component.translatable("custom.reikocars.panel.open_up"))
                    : List.of(Component.translatable("custom.reikocars.panel.prices"), Component.translatable("custom.reikocars.panel.shut_up"));
            case AWNING -> !home.isCamped() ? List.of(Component.translatable("custom.reikocars.panel.awning_out"))
                    : List.of(Component.translatable("custom.reikocars.panel.sit"), Component.translatable("custom.reikocars.panel.awning_in"));
            default -> List.of(Component.translatable(car.build().part(slot).stat("crafts") > 0.0F ? "custom.reikocars.panel.craft"
                    : car.build().part(slot).stat("sits") > 0.0F ? "custom.reikocars.panel.booth" : "custom.reikocars.panel.warm"));
        };
    }

    /** What a wire brush is on: the first rusty thing in line that it can get at, or close to where they're looking. */
    private static Target toBrush(Workpiece car, List<Hit> hits) {
        java.util.function.Predicate<PartSlot> ready = slot -> car.rust(slot) > Rust.CLEAN && car.hidden(slot) == null;
        for (Hit hit : hits) {
            if (ready.test(hit.slot())) {
                return new Target(car, CustomCarActionPayload.BRUSH, hit.slot(), null, null, 0, 1);
            }
        }
        PartSlot close = near(car, hits.getFirst().at(), ready);
        PartSlot slot = close != null ? close : hits.getFirst().slot();
        return new Target(car, CustomCarActionPayload.BRUSH, slot, null, car.rust(slot) == Rust.CLEAN ? null : car.hidden(slot), 0, 1);
    }

    /** What a roll of upholstery is on: the first thing in line that can be covered, however far in it is; or all there is. */
    @Nullable
    private static Target toCover(Workpiece car, List<Hit> hits, boolean all) {
        if (all) {
            boolean any = !Assembly.covered(car.build()).isEmpty();
            return new Target(car, CustomCarActionPayload.COVER_ALL, null, null, any ? null : Component.translatable("custom.reikocars.nothing_to_cover"), 0, 1);
        }
        for (Hit hit : hits) {
            if (hit.slot() != null && car.build().has(hit.slot()) && car.build().part(hit.slot()).isCovered()) {
                return new Target(car, CustomCarActionPayload.COVER, hit.slot(), null, null, 0, 1);
            }
        }
        PartSlot close = near(car, hits.getFirst().at(), slot -> car.build().part(slot).isCovered());
        if (close != null) {
            return new Target(car, CustomCarActionPayload.COVER, close, null, null, 0, 1);
        }
        PartSlot slot = hits.getFirst().slot();
        return slot == null ? null : new Target(car, CustomCarActionPayload.COVER, slot, null, Component.translatable("custom.reikocars.no_cover"), 0, 1);
    }

    /** What of {@code car} the roll in hand would change. */
    private static List<PartSlot> toCover(Workpiece car) {
        return Assembly.toCover(car.build(), UpholsteryItem.of(Minecraft.getInstance().player.getMainHandItem()));
    }

    /** Whether {@code slot}'s part is one of those the roll in hand goes on, all at once. */
    private static boolean inAll(Target at, @Nullable PartSlot slot) {
        return at.action == CustomCarActionPayload.COVER_ALL && slot != null && at.car.build().has(slot) && at.car.build().part(slot).isCovered();
    }

    /** The part nearest to {@code at} that {@code wanted} says yes to, if one's close; or null. */
    @Nullable
    private static PartSlot near(Workpiece car, float[] at, java.util.function.Predicate<PartSlot> wanted) {
        PartSlot nearest = null;
        double near = 14.0;
        for (PartSlot slot : car.build().slots()) {
            if (wanted.test(slot)) {
                float[] middle = car.layout().middle(slot, car.build().part(slot));
                double away = middle == null ? near : Math.sqrt(sq(middle[0] - at[0]) + sq(middle[1] - at[1]) + sq(middle[2] - at[2]));
                if (away < near) {
                    near = away;
                    nearest = slot;
                }
            }
        }
        return nearest;
    }

    private static double sq(double n) {
        return n * n;
    }

    // ---- the keys ----

    /** The use key goes to the part, not to the car it's on. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND || minecraft.player == null || minecraft.level == null) {
            return;
        }
        Target at = find(minecraft, minecraft.player);
        // (With a crane's hook in hand, all there is to do to anything but that crane is to put it on.)
        if ((at == null || !at.byHand() || at.slot != PartSlot.CRANE && CraneHands.truck(minecraft.player) != null) && CraneHands.use(minecraft)) {
            event.setCanceled(true);
            event.setSwingHand(true);
            return;
        }
        if ((at == null || !at.byHand()) && WinchHands.use(minecraft)) {
            event.setCanceled(true);
            event.setSwingHand(true);
            return;
        }
        if (at == null) {
            onRamp(event, minecraft, minecraft.player);
            return;
        }
        event.setCanceled(true);
        boolean fitting = at.action == CustomCarActionPayload.FIT;
        event.setSwingHand(!at.idle() && !(fitting && justFitted));
        if (at.idle() || fitting && (justFitted || at.slot == null)) {
            return;
        }
        if (at.byHand() && (at.slot == PartSlot.FUSE_BOX || at.slot == PartSlot.SWITCH_PANEL)) {
            com.reiko.cars.client.wiring.WiringScreen.open((CustomCar) at.car);
            return;
        }
        justFitted = fitting;
        PacketDistributor.sendToServer(at.car instanceof EngineStandBlockEntity stand ? new EngineStandActionPayload(stand.getBlockPos(), at.action, at.slot)
                : new CustomCarActionPayload(at.car instanceof Restomod mods ? mods.car.getId() : ((Entity) at.car).getId(), at.action, at.slot));
    }

    /** A trailer's ramp, let down behind it, is out of the way of its hitboxes: a click on it goes to the trailer all the same. */
    private static void onRamp(InputEvent.InteractionKeyMappingTriggered event, Minecraft minecraft, LocalPlayer player) {
        if (player.isPassenger() || player.isSpectator() || minecraft.hitResult instanceof EntityHitResult) {
            return;
        }
        Vec3 eye = player.getEyePosition();
        double reach = player.blockInteractionRange();
        for (CustomTrailer trailer : minecraft.level.getEntitiesOfClass(CustomTrailer.class, new AABB(eye, eye).inflate(reach + 8.0))) {
            if (trailer.gazesAtRamp(player, reach)) {
                event.setCanceled(true);
                event.setSwingHand(true);
                minecraft.gameMode.interact(player, trailer, InteractionHand.MAIN_HAND);
                return;
            }
        }
    }

    /** Sneaking with a wrench, the scroll wheel goes through the parts in line instead of the hotbar. */
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Target at = target;
        if (at != null && at.action == CustomCarActionPayload.LOOSEN && at.of > 1 && event.getScrollDeltaY() != 0.0) {
            deeper += event.getScrollDeltaY() < 0.0 ? 1 : -1;
            event.setCanceled(true);
        }
    }

    // ---- in the world ----

    public static void draw(RenderLevelStageEvent event) {
        Target at = target;
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || at == null || at.car.isGone() || minecraft.options.hideGui) {
            return;
        }
        Vec3 eye = event.getCamera().getPosition();
        PoseStack.Pose pose = event.getPoseStack().last();
        Layout layout = at.car.layout();
        if (at.part != null) {
            if (at.slot == null || !at.part.equals(CustomPartItem.of(minecraft.player.getMainHandItem()))) {
                return;
            }
            float pulse = 0.5F + 0.12F * (float) Math.sin((minecraft.level.getGameTime() % 1000 + event.getPartialTick().getGameTimeDeltaPartialTick(false)) * 0.25);
            int color = (int) (pulse * 255.0F) << 24 | (at.no == null ? 0x9CFFB4 : 0xFF6A5A);
            MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
            List<Piece> ghost = new ArrayList<>(layout.pieces(at.slot, Assembly.aimed(at.car, at.slot, CustomPartItem.fitted(minecraft.player.getMainHandItem(), 0), minecraft.player.getEyePosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)),
                    minecraft.player.getViewVector(event.getPartialTick().getGameTimeDeltaPartialTick(false)))));
            Fitted tire = com.reiko.cars.wheels.Mounting.tire(minecraft.player.getMainHandItem());
            if (tire != null) {
                ghost.addAll(layout.pieces(at.slot.wheelmate(), tire));
            }
            for (Piece piece : ghost) {
                RenderType type = RenderType.entityTranslucent(com.reiko.cars.client.interior.Dressed.texture(piece.mesh, null));
                write(at.car, layout, piece, eye, pose, buffers.getBuffer(type), color);
                buffers.endBatch(type);
            }
            return;
        }
        if (at.action == CustomCarActionPayload.HOOD) {
            return; // (it's the car's own)
        }
        OutlineBufferSource outline = minecraft.renderBuffers().outlineBufferSource();
        int color = outlineColor(at);
        outline.setColor(color >> 16 & 255, color >> 8 & 255, color & 255, 255);
        boolean any = false;
        for (Piece piece : layout.pieces) {
            if (at.action == CustomCarActionPayload.PAINT_ALL || (at.action == CustomCarActionPayload.COVER_ALL ? inAll(at, piece.slot) : piece.slot == at.slot)) {
                write(at.car, layout, piece, eye, pose, outline.getBuffer(RenderType.outline(com.reiko.cars.client.interior.Dressed.texture(piece.mesh, null))), -1);
                any = true;
            }
        }
        if (any) {
            minecraft.levelRenderer.requestOutlineEffect();
        }
    }

    /** Draws {@code fitted} where it goes on {@code car}, see-through and all one {@code argb}: for the first build's sake, with nothing in hand. */
    public static void ghost(RenderLevelStageEvent event, Workpiece car, PartSlot slot, Fitted fitted, int argb) {
        Layout layout = car.layout();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        for (Piece piece : layout.pieces(slot, fitted)) {
            RenderType type = RenderType.entityTranslucent(com.reiko.cars.client.interior.Dressed.texture(piece.mesh, null));
            write(car, layout, piece, event.getCamera().getPosition(), event.getPoseStack().last(), buffers.getBuffer(type), argb);
            buffers.endBatch(type);
        }
    }

    private static int outlineColor(Target at) {
        if (at.no != null) {
            return BAD;
        }
        if (at.action == CustomCarActionPayload.PAINT || at.action == CustomCarActionPayload.PAINT_ALL) {
            ItemStack held = Minecraft.getInstance().player.getMainHandItem();
            SprayGunItem.Load sprayed = SprayGunItem.load(held);
            return sprayed != null ? 0xFF000000 | Paint.rgb(sprayed.paint()) : held.getItem() instanceof DyeItem dye ? dye.getDyeColor().getTextureDiffuseColor() : -1;
        }
        if (at.action == CustomCarActionPayload.COVER || at.action == CustomCarActionPayload.COVER_ALL) {
            return 0xFF000000 | UpholsteryItem.of(Minecraft.getInstance().player.getMainHandItem()).main() | 0x303030; // (black wouldn't show)
        }
        return at.action == CustomCarActionPayload.LOOSEN || at.byHand() ? 0xFFFFFFFF : at.idle() ? 0xFF9AA3AD : LOOSE;
    }

    private static void write(Workpiece car, Layout layout, Piece piece, Vec3 eye, PoseStack.Pose pose, VertexConsumer consumer, int color) {
        PartMesh mesh = piece.mesh;
        Spot spot = piece.wheel >= 0 ? car.spot().wheels() : car.spot();
        float size = (float) spot.pixel();
        float[] at = new float[3];
        float raised = piece.slot == null ? 0.0F : car.raised(piece.slot);
        PartPicker.Poses poses = new PartPicker.Poses(car.openings());
        // Where the model's zero is, and which way it goes from there along each of its axes.
        Vector3f zero = spot.toWorld(at).subtract(eye).toVector3f();
        Vector3f x = spot.turned(1.0, 0.0, 0.0).toVector3f();
        Vector3f y = spot.turned(0.0, 1.0, 0.0).toVector3f();
        Vector3f z = spot.turned(0.0, 0.0, 1.0).toVector3f();
        for (int face = 0; face < mesh.faces; face++) {
            Leaf leaf = layout.leaf(piece, face);
            if (layout.hides(piece, face) || leaf != null && !poses.isSeen(leaf)) {
                continue;
            }
            float nx = piece.normalX(face);
            float ny = piece.normalY(face);
            float nz = piece.normalZ(face);
            for (int i = 0; i < 4; i++) {
                layout.corner(piece, face, i, at);
                if (leaf != null) {
                    poses.move(leaf, at);
                }
                float ax = at[0] * size;
                float ay = (mesh.moves(face) && leaf == null ? at[1] + raised : at[1]) * size;
                float az = at[2] * size;
                consumer.addVertex(pose, zero.x + x.x * ax + y.x * ay + z.x * az, zero.y + x.y * ax + y.y * ay + z.y * az,
                                zero.z + x.z * ax + y.z * ay + z.z * az).setColor(color)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose, x.x * nx + y.x * ny + z.x * nz, x.y * nx + y.y * ny + z.y * nz, x.z * nx + y.z * ny + z.z * nz);
            }
        }
    }

    // ---- the panel ----

    public record Line(FormattedCharSequence text, int color) {
    }

    /** {@code key}, for a car; a motorcycle has one of its own. */
    private static String paintAll(Target at, String key) {
        return at.car instanceof CustomCar car && car.frame().bike ? key + "_bike" : key;
    }

    /** Whether {@code player} has the hook of a truck's crane in their hand, and so no hand for anything else. */
    public static boolean hasCraneHook(LocalPlayer player) {
        return CraneHands.truck(player) != null;
    }

    /** Beside the crosshair: what's being pointed at, its bolts, what the keys do, and how the car's coming on. */
    public static void drawPanel(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Target at = target;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        if (at == null || !at.byHand() || at.slot != PartSlot.CRANE) {
            CustomCar rigged = CraneHands.truck(minecraft.player);
            CustomCar hanging = rigged == null && (at == null || !at.byHand()) ? CraneHands.hanging(minecraft.player) : null;
            if (rigged != null) {
                CraneHands.Aim on = CraneHands.aim(minecraft.player, rigged);
                drawCrane(graphics, minecraft.font, rigged, CraneHands.lines(minecraft.player, rigged, on), on == null ? 0xFFA8B0BA : on.no() != null ? BAD : GOOD);
                return;
            }
            if (hanging != null) {
                drawCrane(graphics, minecraft.font, hanging, shop(hanging, PartSlot.CRANE), GOOD);
                return;
            }
        }
        if (hookOf != null && (at == null || !at.byHand())) {
            drawHook(graphics, minecraft.font, hookOf, aim);
            return;
        }
        if (at == null || at.car.isGone()) {
            return;
        }
        if (at.byHand()) {
            if (at.car instanceof CustomCar truck && truck.build().has(at.slot)) {
                List<Line> lines = new ArrayList<>();
                add(lines, minecraft.font, 150, CustomPartItem.stack(truck.build().get(at.slot)).getHoverName(), 0xFFFFFFFF);
                List<Component> keys = byHand(truck, at.slot);
                for (int i = 0; i < keys.size(); i++) {
                    add(lines, minecraft.font, 150, keys.get(i), i == 0 ? GOOD : 0xFFA8B0BA);
                }
                drawLines(graphics, minecraft.font, lines, 0xFFFFFFFF);
            }
            return;
        }
        Font font = minecraft.font;
        int widest = Math.min(150, graphics.guiWidth() / 2 - 24);
        Fitted fitted = at.slot == null ? null : at.car.build().get(at.slot);
        List<Line> top = new ArrayList<>();
        if (at.part != null) {
            ItemStack held = minecraft.player.getMainHandItem();
            add(top, font, widest, held.getHoverName(), 0xFFFFFFFF);
            if (at.no != null) {
                add(top, font, widest, at.no, BAD);
            } else {
                add(top, font, widest, Component.translatable("custom.reikocars.panel.fit", at.car.slotName(at.slot)), GOOD);
                teeth(at, CustomPartItem.fitted(held, 0)).forEach(line -> add(top, font, widest, line, 0xFFA8B0BA));
            }
        } else if (at.action == CustomCarActionPayload.HOOD) {
            add(top, font, widest, at.car.workName(), 0xFFFFFFFF);
            if (at.no == null) {
                add(top, font, widest, Component.translatable(((Restomod) at.car).isHoodUp() ? "restomod.reikocars.shut_hood" : "restomod.reikocars.open_hood"), GOOD);
            }
        } else if (at.action == CustomCarActionPayload.COVER_ALL) {
            add(top, font, widest, at.car.workName(), 0xFFFFFFFF);
            if (at.idle() && at.no == null) {
                add(top, font, widest, Component.translatable("custom.reikocars.panel.covered"), 0xFFA8B0BA);
            } else if (at.no == null) {
                int rolls = toCover(at.car).size();
                add(top, font, widest, Component.translatable(rolls == 1 ? "custom.reikocars.panel.cover_last" : "custom.reikocars.panel.cover_all_now", rolls), GOOD);
            }
        } else if (at.slot == null) {
            boolean all = at.action == CustomCarActionPayload.PAINT_ALL;
            boolean whole = all || at.car instanceof EngineStandBlockEntity;
            int rust = at.car.rust(null);
            add(top, font, widest, whole ? at.car.workName() : Component.translatable("custom.reikocars.panel.frame"), 0xFFFFFFFF);
            if (rust > Rust.CLEAN && !all) {
                add(top, font, widest, Rust.describe(null, rust), 0xFFFFFFFF);
            }
            if (at.action == CustomCarActionPayload.PAINT && rust == Rust.CLEAN || all) {
                add(top, font, widest, Component.translatable(all ? paintAll(at, "custom.reikocars.panel.paint_all_now") : "custom.reikocars.panel.paint"), GOOD);
            }
        } else if (fitted != null) {
            add(top, font, widest, CustomPartItem.stack(fitted).getHoverName(), 0xFFFFFFFF);
            add(top, font, widest, at.car.slotName(at.slot), 0xFFA8B0BA);
            teeth(at, fitted).forEach(line -> add(top, font, widest, line, 0xFFA8B0BA));
            if (fitted.craft().isSigned()) {
                add(top, font, widest, fitted.craft().signature(), 0xFFF2D25C);
            }
        }
        List<Line> under = new ArrayList<>();
        if (at.part == null) {
            if (at.no != null) {
                add(under, font, widest, at.no, BAD);
            }
            switch (at.action) {
                case CustomCarActionPayload.TIGHTEN -> {
                    if (!at.idle()) {
                        add(under, font, widest, Component.translatable("custom.reikocars.panel.wrench"), GOOD);
                    }
                    add(under, font, widest, Component.translatable("custom.reikocars.panel.loosen"), 0xFFA8B0BA);
                }
                case CustomCarActionPayload.LOOSEN -> {
                    if (at.no == null) {
                        add(under, font, widest, Component.translatable(fitted != null && fitted.bolts() > 0 && !minecraft.player.hasInfiniteMaterials()
                                ? "custom.reikocars.panel.undo" : "custom.reikocars.panel.take_off"), GOOD);
                    }
                    if (at.of > 1) {
                        add(under, font, widest, Component.translatable("custom.reikocars.panel.scroll", at.pick + 1, at.of), 0xFFA8B0BA);
                    }
                }
                case CustomCarActionPayload.BRUSH -> {
                    if (at.idle()) {
                        add(under, font, widest, Component.translatable("custom.reikocars.panel.no_rust"), 0xFFA8B0BA);
                    } else if (at.no == null) {
                        add(under, font, widest, Component.translatable("custom.reikocars.panel.brush"), GOOD);
                    }
                }
                case CustomCarActionPayload.COVER -> {
                    if (at.idle() && at.no == null) {
                        add(under, font, widest, Component.translatable("custom.reikocars.panel.covered"), 0xFFA8B0BA);
                    } else if (at.no == null) {
                        add(under, font, widest, Component.translatable("custom.reikocars.panel.cover"), GOOD);
                    }
                    add(under, font, widest, Component.translatable("custom.reikocars.panel.cover_all"), 0xFFA8B0BA);
                }
                case CustomCarActionPayload.PAINT -> {
                    if (at.no == null && at.car.rust(at.slot) > Rust.CLEAN) {
                        add(under, font, widest, Component.translatable("custom.reikocars.paint_flakes"), BAD);
                    } else if (at.no == null && at.slot != null) {
                        add(under, font, widest, Component.translatable("custom.reikocars.panel.paint"), GOOD);
                    }
                    SprayGunItem.Load sprayed = SprayGunItem.load(minecraft.player.getMainHandItem());
                    if (sprayed != null) {
                        add(under, font, widest, Paint.swatch(sprayed.paint()), 0xFFFFFFFF);
                        add(under, font, widest, Component.translatable(sprayed.left() == 1 ? "item.reikocars.spray_gun.left_one" : "item.reikocars.spray_gun.left",
                                sprayed.left()), 0xFFA8B0BA);
                    } else if (minecraft.player.getMainHandItem().getItem() instanceof DyeItem) {
                        add(under, font, widest, Component.translatable(paintAll(at, "custom.reikocars.panel.paint_all")), 0xFFA8B0BA);
                    }
                }
                default -> {
                }
            }
        }
        List<Line> car = new ArrayList<>();
        List<BuildStats.Problem> problems = at.car.problems();
        if (problems.isEmpty() && at.car instanceof CustomCar whole) {
            BuildStats stats = whole.stats();
            add(car, font, widest, Component.translatable("custom.reikocars.panel.ready"), GOOD);
            add(car, font, widest, Component.translatable("custom.reikocars.class", stats.letter(), stats.score), 0xFFA8B0BA);
            if (com.reiko.cars.cooling.CoolingSystem.cools(at.slot)) { // (how warm all of that keeps it, when that's what they're looking at)
                com.reiko.cars.cooling.CoolingText.onCar(whole.build(), stats.cooling).forEach(line -> add(car, font, widest, line, 0xFFA8B0BA));
            }
        } else if (problems.isEmpty() && at.car instanceof Restomod mods) {
            add(car, font, widest, Component.translatable("custom.reikocars.panel.ready"), GOOD);
            com.reiko.cars.client.CarsClientConfig.SpeedUnit unit = com.reiko.cars.client.CarsClientConfig.speedUnit();
            add(car, font, widest, Component.translatable("custom.reikocars.power", Math.round(mods.stats().horsepower), Math.round(mods.car.mass())), 0xFFA8B0BA);
            add(car, font, widest, Component.translatable("custom.reikocars.speed", Math.round(mods.car.topSpeed() * mods.car.upgrades().topSpeed()
                    * com.reiko.cars.config.CarsConfig.get(com.reiko.cars.config.CarsConfig.SPEED) * unit.perBlockPerTick), Component.translatable(unit.translationKey)), 0xFFA8B0BA);
        } else if (problems.isEmpty() && at.car instanceof EngineStandBlockEntity stand) {
            boolean gears = stand.engine().part().isCase();
            add(car, font, widest, Component.translatable(gears ? "custom.reikocars.panel.case_ready" : "custom.reikocars.panel.engine_ready"), GOOD);
            (gears ? PartText.geared(stand.engine()) : PartText.power(new EnginePower(stand.engine(), Build.EMPTY))).forEach(line -> add(car, font, widest, line, 0xFFA8B0BA));
        } else if (problems.isEmpty() && at.car instanceof CustomTrailer trailer) {
            add(car, font, widest, Component.translatable("custom_trailer.reikocars.ready"), GOOD);
            trailer.stats().lines().stream().skip(1).limit(3).forEach(line -> add(car, font, widest, line, 0xFFA8B0BA));
        } else {
            add(car, font, widest, Component.translatable(problems.size() == 1 ? "custom.reikocars.panel.left_one" : "custom.reikocars.panel.left", problems.size()), LOOSE);
            for (int i = 0; i < Math.min(3, problems.size()); i++) {
                add(car, font, widest, problems.get(i).text(), 0xFFD5DAE0);
            }
        }
        if (at.car instanceof CustomCar wreck && wreck.past() == Past.WRECK) {
            restoring(car, font, widest, wreck);
        }

        int bolts = fitted == null || at.part != null ? -1 : at.slot.kind.bolts;
        int boltsWidth = bolts < 0 ? 0 : bolts == 0 ? font.width(held(at.slot)) : bolts * 9 + 3 + font.width(bolts(fitted, bolts));
        int width = Math.max(boltsWidth, Math.max(Math.max(widest(font, top), widest(font, under)), widest(font, car)));
        int height = (top.size() + under.size() + car.size()) * 10 + (bolts < 0 ? 0 : 11) + 5;
        int x = graphics.guiWidth() / 2 + 14;
        int y = Math.max(4, graphics.guiHeight() / 2 - 10 * top.size() / 2 - 4);
        y = Math.max(4, Math.min(y, graphics.guiHeight() - 82 - height)); // clear of the action bar
        graphics.fill(x, y, x + width + 10, y + height + 6, 0xB0101216);
        graphics.fill(x, y, x + 2, y + height + 6, at.part != null ? at.no == null ? GOOD : BAD : outlineColor(at) | 0xFF000000);
        int line = y + 5;
        line = lines(graphics, font, top, x + 6, line);
        if (bolts == 0) {
            graphics.drawString(font, held(at.slot), x + 6, line, 0xFFA8B0BA, false);
            line += 11;
        } else if (bolts > 0) {
            for (int i = 0; i < bolts; i++) {
                bolt(graphics, x + 6 + i * 9, line, i < fitted.bolts());
            }
            graphics.drawString(font, bolts(fitted, bolts), x + 9 + bolts * 9, line, fitted.isTight() ? 0xFFA8B0BA : LOOSE, false);
            line += 11;
        }
        line = lines(graphics, font, under, x + 6, line);
        graphics.fill(x + 6, line + 1, x + width + 5, line + 2, 0x40FFFFFF);
        lines(graphics, font, car, x + 6, line + 5);
    }

    /** How a gear's cut, for the place it's in or would go in; or how worn it is, for a clutch. */
    private static List<Component> teeth(Target at, Fitted fitted) {
        if (!(at.car instanceof EngineStandBlockEntity stand) || stand.engine() == null || at.slot == null) {
            return List.of();
        }
        return PartText.cut(fitted.part(), com.reiko.cars.gears.Teeth.isGear(fitted.part()) ? com.reiko.cars.gears.Teeth.in(stand.engine().part(), at.slot, fitted) : fitted.setting());
    }

    /** With a winch's hook in hand: how much rope is out, and what it'd go on. */
    private static void drawHook(GuiGraphics graphics, Font font, CustomCar truck, @Nullable WinchHands.Aim aim) {
        List<Line> lines = new ArrayList<>();
        int out = (int) Math.ceil(truck.winch().mouth().distanceTo(Minecraft.getInstance().player.position()));
        int reach = (int) Math.round(truck.winch().reach());
        add(lines, font, 150, Component.translatable("custom.reikocars.panel.hook", Math.min(out, reach), reach), out > reach - 2 ? LOOSE : 0xFFFFFFFF);
        if (aim == null) {
            add(lines, font, 150, Component.translatable("custom.reikocars.panel.hook_where"), 0xFFA8B0BA);
        } else {
            add(lines, font, 150, aim.no() != null ? aim.no() : Component.translatable("custom.reikocars.panel.hook_on", aim.what()), aim.no() != null ? BAD : GOOD);
        }
        drawLines(graphics, font, lines, aim == null ? 0xFFA8B0BA : aim.no() != null ? BAD : GOOD);
    }

    /** With a crane's hook in hand, or an engine hanging there: what it is, and what the keys do with it. */
    private static void drawCrane(GuiGraphics graphics, Font font, CustomCar truck, List<Component> keys, int color) {
        List<Line> lines = new ArrayList<>();
        com.reiko.cars.hoist.EngineSwap load = truck.workshop().crane.engine();
        add(lines, font, 150, load.isEmpty() ? Component.translatable("custom.reikocars.panel.crane_hook") : load.engine().getHoverName(), 0xFFFFFFFF);
        for (int i = 0; i < keys.size(); i++) {
            add(lines, font, 150, keys.get(i), i == 0 ? color : 0xFFA8B0BA);
        }
        drawLines(graphics, font, lines, color);
    }

    /** Just some lines beside the crosshair, with a stripe of {@code color} down the side. */
    static void drawLines(GuiGraphics graphics, Font font, List<Line> lines, int color) {
        drawLines(graphics, font, lines, 0, color);
    }

    /** The same, {@code down} further than usual. */
    public static void drawLines(GuiGraphics graphics, Font font, List<Line> lines, int down, int color) {
        int x = graphics.guiWidth() / 2 + 14;
        int height = lines.size() * 10 + 3;
        int y = graphics.guiHeight() / 2 - 14 + down;
        graphics.fill(x, y, x + widest(font, lines) + 10, y + height + 4, 0xB0101216);
        graphics.fill(x, y, x + 2, y + height + 4, color);
        lines(graphics, font, lines, x + 6, y + 4);
    }

    /** What's between a wreck and being a car again, besides what's missing. */
    private static void restoring(List<Line> lines, Font font, int widest, CustomCar car) {
        int rusty = car.rustLeft();
        com.reiko.cars.car.CarCondition.Part worn = car.worn();
        if (rusty > 0) {
            add(lines, font, widest, Component.translatable(rusty == 1 ? "custom.reikocars.panel.rust_one" : "custom.reikocars.panel.rust", rusty), LOOSE);
        }
        if (worn != null) {
            add(lines, font, widest, Component.translatable("custom.reikocars.panel.worn", worn.displayName()), LOOSE);
        }
    }

    /** What holds a part with no bolts of its own. */
    private static Component held(PartSlot slot) {
        return Component.translatable(slot == PartSlot.GASKETS ? "custom.reikocars.held_by_heads" : slot == PartSlot.CHARM ? "custom.reikocars.held_by_mirror" : "custom.reikocars.held_by_rim");
    }

    private static String bolts(Fitted fitted, int bolts) {
        return fitted.bolts() + "/" + bolts;
    }

    /** A bolt's head, seen from over it: steel and flush when it's tight, amber and hollow when it isn't. */
    private static void bolt(GuiGraphics graphics, int x, int y, boolean tight) {
        int rim = tight ? 0xFFD5DAE0 : LOOSE;
        graphics.fill(x + 2, y, x + 5, y + 7, rim);
        graphics.fill(x, y + 2, x + 7, y + 5, rim);
        graphics.fill(x + 1, y + 1, x + 6, y + 6, rim);
        if (tight) {
            graphics.fill(x + 2, y + 2, x + 5, y + 5, 0xFF8C949E);
        } else {
            graphics.fill(x + 1, y + 2, x + 6, y + 5, 0xFF1A1D22);
            graphics.fill(x + 2, y + 1, x + 5, y + 6, 0xFF1A1D22);
        }
    }

    public static void add(List<Line> lines, Font font, int widest, Component text, int color) {
        for (FormattedCharSequence line : font.split(text, widest)) {
            lines.add(new Line(line, color));
        }
    }

    /** As much of {@code text} as there's {@code width} for. */
    public static FormattedCharSequence fit(Font font, Component text, int width) {
        return font.width(text) <= width ? text.getVisualOrderText() : net.minecraft.locale.Language.getInstance().getVisualOrder(
                net.minecraft.network.chat.FormattedText.composite(font.substrByWidth(text, width - font.width("...")), net.minecraft.network.chat.FormattedText.of("...")));
    }

    private static int widest(Font font, List<Line> lines) {
        return lines.stream().mapToInt(line -> font.width(line.text)).max().orElse(0);
    }

    private static int lines(GuiGraphics graphics, Font font, List<Line> lines, int x, int y) {
        for (Line line : lines) {
            graphics.drawString(font, line.text, x, y, line.color, false);
            y += 10;
        }
        return y;
    }
}
