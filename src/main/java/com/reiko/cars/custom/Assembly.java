package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.fuel.TankShape;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.SprayGunItem;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wild.Tracks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Building a custom car by hand, or an engine on its stand: putting parts on it, tightening their bolts with a wrench, taking them off and painting them.
 * The rules about what goes where are here for both sides; what changes the car runs on the server.
 */
public final class Assembly {
    private Assembly() {
    }

    // ---- the rules ----

    /** Why {@code part} can't go in {@code slot} of {@code build} as it stands, or null if it can. */
    @Nullable
    public static Component refusal(FrameKind frame, Build build, PartSlot slot, CustomPart part) {
        return refusal(frame, build, slot, Fitted.tight(part));
    }

    /** The same, for one that may have parts of its own in it: a bare engine block has to be built up before it goes in. */
    @Nullable
    public static Component refusal(FrameKind frame, Build build, PartSlot slot, Fitted fitted) {
        CustomPart part = fitted.part();
        if (slot.isInside() || PartSlot.of(part.kind()).getFirst().isInside()) {
            return Component.translatable(part.kind().goesInCase() ? part.group() == PartKind.Group.TURBO ? "custom.reikocars.goes_in_turbo"
                    : part.group() == PartKind.Group.NITROUS ? "custom.reikocars.goes_in_nitrous." + com.reiko.cars.nitrous.NitrousSystems.goesIn(part) : part.group() == PartKind.Group.FUEL ? "custom.reikocars.goes_in_fuel." + FuelSystems.goesIn(part) : part.group() == PartKind.Group.BLOWER ? "custom.reikocars.goes_in_blower" : part.group() == PartKind.Group.COOLING ? "custom.reikocars.goes_in_cooling." + (part.kind() == PartKind.IMPELLER || part.kind() == PartKind.THERMOSTAT ? "pump" : "radiator") : "custom.reikocars.goes_in_case" : "custom.reikocars.goes_in_engine", part.displayName());
        }
        if (frame.isHalf()) {
            return Component.translatable("custom.reikocars.weld.no_parts");
        }
        if (build.work().tacked() > 0) {
            return Component.translatable("custom.reikocars.weld.joints_to_do", build.work().tacked());
        }
        if (part.isBike() != frame.bike && !frame.takesWheel(part) && !frame.takesPack(part)) {
            return Component.translatable(frame.toy != null ? "custom.reikocars.not_for_toys" : frame.bike ? "custom.reikocars.for_cars" : part.isToyOnly() ? "custom.reikocars.for_toys"
                    : "custom.reikocars.for_bikes", part.displayName());
        }
        if (part.isFarm() && !frame.farm) {
            return Component.translatable("custom.reikocars.for_tractors", part.displayName());
        }
        if (!frame.takes(slot, part)) {
            if (part.kind() == PartKind.EXTRA_AXLE && AxleRoom.suits(frame)) {
                return AxleRoom.refusal(frame, build, slot, fitted);
            }
            if (frame.unfit(part) != null) {
                return frame.unfit(part);
            }
            return Component.translatable("custom.reikocars.no_place", part.displayName());
        }
        if (build.has(slot)) {
            return Component.translatable("custom.reikocars.taken", frame.slotName(slot), build.part(slot).displayName());
        }
        Component nitrous = com.reiko.cars.nitrous.NitrousSystems.refusal(build, part); // (before anybody goes looking for an intake for an electric motor)
        if (nitrous != null) {
            return nitrous;
        }
        for (PartSlot need : frame.needs(slot)) {
            if (!build.has(need)) {
                return Component.translatable("custom.reikocars.needs_first", frame.slotName(need));
            }
        }
        Component sizes = Mounting.refusal(build, slot, part);
        if (sizes != null) {
            return sizes;
        }
        PartSlot way = inTheWay(frame, build, slot);
        if (way != null) {
            return Component.translatable("custom.reikocars.in_the_way", frame.slotName(way));
        }
        PartSlot axle = AxleRoom.inTheWay(frame, build, slot, fitted);
        if (axle != null) {
            return Component.translatable("custom.reikocars.in_the_way", frame.slotName(axle));
        }
        if (frame.farm && slot != PartSlot.ENGINE) {
            return onTractor(frame, build, slot, part);
        }
        switch (slot) {
            case NITROUS, NITROUS_STAGE_1, NITROUS_STAGE_2, NITROUS_STAGE_3 -> {
                List<BuildStats.Problem> left = part.isNitrousCase() ? Engines.problems(fitted) : List.of();
                if (!left.isEmpty()) {
                    return Component.translatable("custom.reikocars.case_unfinished", left.getFirst().text());
                }
                if (part.isOwnBottle() && com.reiko.cars.nitrous.BottleShape.of(fitted).refusal(frame, part) != null) {
                    return com.reiko.cars.nitrous.BottleShape.of(fitted).refusal(frame, part);
                }
            }
            case ENGINE -> {
                if (!frame.hasRoomFor(part)) {
                    if (part.design() instanceof com.reiko.cars.casting.BlockDesign cast && cast.roomAcross() <= frame.bay) {
                        return Component.translatable("custom.reikocars.too_long");
                    }
                    return Component.translatable("custom.reikocars.too_big", (int) part.stat("size"), frame.bay);
                }
                if (frame.test() != null && !Engines.isMotor(part) && frame.test().blocks(FrameKind.engine(part))) {
                    return Component.translatable("custom.reikocars.tube_in_the_way", part.displayName());
                }
                if (Engines.isMotor(part) && build.has(PartSlot.SNORKEL)) { // (it's got nothing to breathe)
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.SNORKEL));
                }
                List<BuildStats.Problem> left = Engines.problems(fitted);
                if (!left.isEmpty()) {
                    return Component.translatable("custom.reikocars.engine_unfinished", left.getFirst().text());
                }
            }
            case FRONT_SPRINGS, REAR_SPRINGS, FRONT_SHOCKS, REAR_SHOCKS -> {
                CustomPart arms = build.part(slot.suspension());
                if (arms.stat("mounts") <= 0.0F) {
                    return Component.translatable("custom.reikocars.own_springs", arms.displayName());
                }
            }
            case TRANSMISSION, DRIVETRAIN, DIFFERENTIAL -> {
                List<BuildStats.Problem> left = Engines.problems(fitted);
                if (!left.isEmpty()) {
                    return Component.translatable("custom.reikocars.case_unfinished", left.getFirst().text());
                }
            }
            case ENGINE_COMPUTER -> {
                if (build.has(PartSlot.ENGINE) && Engines.isMotor(build.part(PartSlot.ENGINE))) {
                    return Component.translatable("custom.reikocars.not_electric", part.displayName());
                }
            }
            case HYBRID_PACK, ASSIST_MOTOR -> {
                if (Engines.isMotor(build.part(PartSlot.ENGINE))) {
                    return Component.translatable("custom.reikocars.not_electric", part.displayName());
                }
                if (part.stat("across") > 0.0F) {
                    CustomPart drive = build.part(PartSlot.DRIVETRAIN);
                    if (!drive.isFrontDrive() && !drive.isRearDrive()) {
                        return Component.translatable("custom.reikocars.drives_all", part.displayName(), drive.displayName());
                    }
                    if (frame.places(part.id() + (drive.isFrontDrive() ? "_rear" : "_front")).isEmpty()) {
                        return Component.translatable("custom.reikocars.no_place", part.displayName());
                    }
                }
            }
            case GENERATOR -> {
                if (!Engines.isMotor(build.part(PartSlot.ENGINE))) {
                    return Component.translatable("custom.reikocars.only_electric", part.displayName());
                }
            }
            case MODULE_1, MODULE_2, MODULE_3, MODULE_4, MODULE_5, MODULE_6, MODULE_7, MODULE_8, MODULE_9, MODULE_10, MODULE_11, MODULE_12, PACK_MANAGER, PACK_COOLER -> {
                CustomPart pack = build.part(PartSlot.FUEL_TANK);
                if (pack.stat("modules") <= 0.0F) {
                    return Component.translatable(pack.isPack() ? "custom.reikocars.sealed_pack" : "custom.reikocars.needs_case", part.displayName());
                }
                if (PartSlot.MODULES.indexOf(slot) >= pack.stat("modules")) {
                    return Component.translatable("custom.reikocars.case_full", pack.displayName(), (int) pack.stat("modules"));
                }
            }
            case BOOST, INTAKE, IGNITION, EXHAUST, ALTERNATOR -> {
                if (build.part(PartSlot.ENGINE).stat("fuel") == 2.0F) {
                    return Component.translatable("custom.reikocars.not_electric", part.displayName());
                }
                List<BuildStats.Problem> left = slot == PartSlot.BOOST || slot == PartSlot.INTAKE ? Engines.problems(fitted) : List.of();
                if (!left.isEmpty()) {
                    return Component.translatable("custom.reikocars.case_unfinished", left.getFirst().text());
                }
                if (slot == PartSlot.INTAKE && FuelSystems.refusal(build.part(PartSlot.ENGINE), part) != null) {
                    return FuelSystems.refusal(build.part(PartSlot.ENGINE), part);
                }
                Component pipes = HeaderPipes.refusal(build, slot, part);
                if (pipes != null) {
                    return pipes;
                }
            }
            case FUEL_PUMP -> {
                List<BuildStats.Problem> left = Engines.problems(fitted);
                if (!left.isEmpty()) {
                    return Component.translatable("custom.reikocars.case_unfinished", left.getFirst().text());
                }
            }
            case RADIATOR, WATER_PUMP, COOLANT_HOSES, OIL_COOLER -> {
                List<BuildStats.Problem> left = Engines.problems(fitted);
                if (!left.isEmpty()) {
                    return Component.translatable("custom.reikocars.case_unfinished", left.getFirst().text());
                }
                if (CoolingSystem.refusal(frame, build, slot, fitted) != null) {
                    return CoolingSystem.refusal(frame, build, slot, fitted);
                }
            }
            case HEADERS -> {
                return HeaderPipes.refusal(build, part);
            }
            case FUEL_LINES -> {
                if (Engines.isMotor(build.part(PartSlot.ENGINE)) || build.part(PartSlot.FUEL_TANK).isPack()) {
                    return Component.translatable("custom.reikocars.not_electric", part.displayName());
                }
            }
            case FUEL_TANK -> {
                if (part.isOwnTank() && TankShape.refusal(frame, fitted) != null) {
                    return TankShape.refusal(frame, fitted);
                }
            }
            case CHARGE_PIPES -> {
                if (com.reiko.cars.blower.Blowers.isOnTop(build.part(PartSlot.BOOST))) {
                    return Component.translatable("custom.reikocars.no_pipes", build.part(PartSlot.BOOST).displayName());
                }
            }
            // (What comes in one piece has its own belt, and a turbo wants none.)
            case CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT -> {
                if (Engines.isMotor(build.part(PartSlot.ENGINE))) {
                    return Component.translatable("custom.reikocars.no_belt_on_motors", part.displayName());
                }
                if (build.has(PartSlot.BOOST) && !build.part(PartSlot.BOOST).isBlowerCase()) {
                    return Component.translatable("custom.reikocars.only_hand_built", part.displayName(), build.part(PartSlot.BOOST).displayName());
                }
            }
            case ROLL_CAGE -> {
                com.reiko.cars.cage.CageFit cage = com.reiko.cars.cage.CageFit.of(frame, fitted);
                if (cage != null && !cage.goesIn()) {
                    return Component.translatable("custom.reikocars.cage_through", part.displayName());
                }
            }
            case MUFFLER -> {
                if (build.part(PartSlot.EXHAUST).stat("short") > 0.0F) {
                    return Component.translatable("custom.reikocars.no_muffler", build.part(PartSlot.EXHAUST).displayName());
                }
            }
            case ROOF -> {
                if (frame.toy != null) {
                    break; // (it's on the cage, and there's nothing to get in its way)
                }
                if (build.part(PartSlot.WINDSHIELD).isLowWindshield() && !part.isOpenRoof()) {
                    return Component.translatable("custom.reikocars.low_windshield");
                }
                // (It comes down as far behind the seats as it was over them.)
                if (part.isConvertible() && build.has(PartSlot.SLEEPER)) {
                    return Component.translatable("custom.reikocars.no_room_to_flip", part.displayName());
                }
                if (part.stat("flips") > 0.0F && (frame.type == com.reiko.cars.car.CarType.VAN_FRAME || frame.type.isHeavyFrame() || frame.bulkhead - frame.cowl > frame.tail - frame.bulkhead + 8.0F)) {
                    return Component.translatable("custom.reikocars.no_room_to_flip", part.displayName());
                }
            }
            case DOOR_HINGES -> {
                if (part.stat("swing") == Leaves.GULLWING && !build.isCovered()) {
                    return Component.translatable("custom.reikocars.gullwing_roof");
                }
            }
            case CHARM, GAUGES -> {
                if (needsMirror(part) && (!build.has(PartSlot.WINDSHIELD) || build.part(PartSlot.WINDSHIELD).isLowWindshield())) {
                    return Component.translatable(slot == PartSlot.CHARM ? "custom.reikocars.charm_low" : "custom.reikocars.pillar_low", part.displayName());
                }
                if (slot == PartSlot.GAUGES && standsOnDash(part) && build.has(PartSlot.DASH_SCREEN) && build.part(PartSlot.DASH_SCREEN).stat("screen") > 2.0F) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.DASH_SCREEN));
                }
            }
            case DASHBOARD -> { // (one's enough)
                if (part.stat("screen") > 0.0F && build.has(PartSlot.DASH_SCREEN)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.DASH_SCREEN));
                }
            }
            case DASH_SCREEN -> {
                if (build.part(PartSlot.DASHBOARD).stat("screen") > 0.0F) {
                    return Component.translatable("custom.reikocars.has_screen", build.part(PartSlot.DASHBOARD).displayName());
                }
                if (part.stat("screen") > 2.0F && build.has(PartSlot.GAUGES) && standsOnDash(build.part(PartSlot.GAUGES))) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.GAUGES));
                }
            }
            case CLIMATE -> {
                if (part.stat("dry") > 0.0F && !build.has(PartSlot.DOOR_FR)) {
                    return Component.translatable("custom.reikocars.needs_first", frame.slotName(PartSlot.DOOR_FR));
                }
            }
            case WIPERS -> {
                if (build.part(PartSlot.WINDSHIELD).isLowWindshield()) {
                    return Component.translatable("custom.reikocars.wipers_low", part.displayName());
                }
            }
            case SHIFTER -> {
                if (part.stat("column") > 0.0F && !build.has(PartSlot.STEERING_WHEEL)) {
                    return Component.translatable("custom.reikocars.needs_first", frame.slotName(PartSlot.STEERING_WHEEL));
                }
            }
            case LIGHT_BAR -> {
                if (build.part(PartSlot.WINDSHIELD).isLowWindshield()) {
                    return Component.translatable("custom.reikocars.light_bar_low");
                }
                if (build.has(PartSlot.CAB_LIGHTS)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.CAB_LIGHTS));
                }
                if (part.stat("emergency") > 0.0F && part.stat("inside") <= 0.0F) {
                    if (!build.isCovered() || build.part(PartSlot.ROOF).isConvertible()) {
                        return Component.translatable("custom.reikocars.no_roof");
                    }
                    for (PartSlot other : new PartSlot[] {PartSlot.ROOF_EXTRA, PartSlot.GADGET_LIGHTS}) {
                        if (build.has(other) && (other == PartSlot.ROOF_EXTRA || build.has(other, "glight_beacon"))) {
                            return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                        }
                    }
                }
            }
            case FIRE_PUMP -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                boolean gap = rear.stat("slot") > 0.0F;
                if (part.stat("truck") > 0.0F != gap || !gap && !rear.is("rear_bed") && !rear.is("rear_flatbed") && !rear.is("rear_deck")) {
                    return Component.translatable(part.stat("truck") > 0.0F ? "custom.reikocars.pump_needs_body" : "custom.reikocars.pump_needs_bed", part.displayName(), rear.displayName());
                }
                if (build.has(PartSlot.TOW_GEAR) && !pumpFits(rear, build.part(PartSlot.TOW_GEAR))) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.TOW_GEAR));
                }
                if (kitOnFloor(build) != null || Tents.on(build) != null && Tents.on(build).stat("lengthwise") > 0.0F && Tents.overBed(frame, build)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(kitOnFloor(build) != null ? kitOnFloor(build) : PartSlot.ROOF_EXTRA));
                }
                for (PartSlot other : new PartSlot[] {PartSlot.RESCUE, PartSlot.PUMPS}) {
                    if (build.has(other)) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                    }
                }
            }
            case WATER_GUN -> {
                if (part.stat("front") > 0.0F && build.has(PartSlot.WINCH)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.WINCH));
                }
            }
            case WINCH -> {
                if (build.has(PartSlot.WATER_GUN) && build.part(PartSlot.WATER_GUN).stat("front") > 0.0F) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.WATER_GUN));
                }
            }
            case RESCUE -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                if (part.stat("aid") > 1.0F && !hasFloor(rear)) {
                    return Component.translatable("custom.reikocars.rescue_needs_room", part.displayName(), rear.displayName());
                }
                PartSlot home = Room.inTheWay(build, slot, part);
                if (home != null) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(home));
                }
                PartSlot kit = part.stat("aid") > 1.0F ? kitOnFloor(build) : null;
                if (kit != null) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(kit));
                }
                for (PartSlot other : new PartSlot[] {PartSlot.FIRE_PUMP, PartSlot.SUBWOOFER, PartSlot.PUMPS, PartSlot.TOW_GEAR}) {
                    if (build.has(other) && (other == PartSlot.FIRE_PUMP || part.stat("aid") > 1.0F && (other != PartSlot.TOW_GEAR || !pumpFits(rear, build.part(other))))) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                    }
                }
            }
            case SUBWOOFER, AMPLIFIER, PUMPS -> {
                if (Room.isBox(build)) {
                    return Component.translatable("custom.reikocars.no_room", part.displayName(), build.part(PartSlot.REAR_BODY).displayName());
                }
                PartSlot home = Room.inTheWay(build, slot, part);
                home = home == null ? kitOnFloor(build) : home;
                if (home != null) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(home));
                }
                if (build.has(PartSlot.REAR_BODY) && isForWork(build.part(PartSlot.REAR_BODY))) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.REAR_BODY));
                }
                Component full = boxRefusal(frame, build, slot, part);
                if (full != null) {
                    return full;
                }
                PartSlot other = slot == PartSlot.PUMPS ? PartSlot.SUBWOOFER : PartSlot.PUMPS;
                BoxDesign box = slot == PartSlot.PUMPS ? BoxDesign.on(build) : part.design() instanceof BoxDesign own ? own : null;
                if (slot != PartSlot.AMPLIFIER && build.has(other) && box != null && build.has(PartSlot.REAR_BODY)) {
                    if (!Trunk.pumpsFit(frame, build, box, slot == PartSlot.PUMPS ? part : build.part(other))) {
                        return Component.translatable("custom.reikocars.trunk_full", part.displayName(), build.part(other).displayName());
                    }
                } else if (slot != PartSlot.AMPLIFIER && build.has(other) && !hasRoomForBoth(frame, build.part(PartSlot.REAR_BODY), slot == PartSlot.PUMPS ? build.part(other) : part)) {
                    return Component.translatable("custom.reikocars.trunk_full", part.displayName(), build.part(other).displayName());
                }
                if (slot == PartSlot.PUMPS && build.has(PartSlot.FIRE_PUMP)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.FIRE_PUMP));
                }
                if (slot != PartSlot.AMPLIFIER && build.has(PartSlot.RESCUE) && build.part(PartSlot.RESCUE).stat("aid") > 1.0F) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.RESCUE));
                }
            }
            case GADGET_LIGHTS -> {
                if (part.is("glight_beacon") && !build.isCovered()) {
                    return Component.translatable("custom.reikocars.no_roof");
                }
                if (part.is("glight_beacon") && Tents.on(build) != null) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.ROOF_EXTRA));
                }
                if (part.is("glight_beacon") && onRoof(build)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.LIGHT_BAR));
                }
                if (part.is("glight_search") && !build.has(PartSlot.WINDSHIELD)) {
                    return Component.translatable("custom.reikocars.needs_first", frame.slotName(PartSlot.WINDSHIELD));
                }
            }
            case TOW_GEAR -> {
                if (part.stat("fifth") > 0.0F && frame.places("fifth_wheel").isEmpty()) {
                    return Component.translatable("custom.reikocars.no_place", part.displayName());
                }
                if (build.has(PartSlot.REAR_BODY) && !makesRoom(build.part(PartSlot.REAR_BODY), part)) {
                    return Component.translatable("custom.reikocars.gear_needs_bed", part.displayName(), build.part(PartSlot.REAR_BODY).displayName());
                }
                if (!pumpFits(build.part(PartSlot.REAR_BODY), part) && (kitOnFloor(build) != null || part.stat("hoist") > 0.0F && Tents.on(build) != null)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(kitOnFloor(build) != null ? kitOnFloor(build) : PartSlot.ROOF_EXTRA));
                }
                if (part.stat("hoist") > 0.0F && build.has(PartSlot.CAN_RACK)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.CAN_RACK));
                }
                for (PartSlot other : new PartSlot[] {PartSlot.FIRE_PUMP, PartSlot.RESCUE}) {
                    if (build.has(other) && !build.has(other, "rescue_first_aid") && !pumpFits(build.part(PartSlot.REAR_BODY), part)) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                    }
                }
            }
            case TRUNK_LID -> {
                if (Layout.lidOf(build.part(PartSlot.REAR_BODY)) == null) {
                    return Component.translatable("custom.reikocars.no_lid", build.part(PartSlot.REAR_BODY).displayName());
                }
            }
            case REAR_BODY -> {
                if (build.has(PartSlot.TRUNK_LID) && Layout.lidOf(part) == null) {
                    return Component.translatable("custom.reikocars.lid_goes_first", part.displayName());
                }
                BoxDesign box = BoxDesign.on(build);
                if (box != null && !Trunk.takes(frame, build.with(PartSlot.REAR_BODY, Fitted.tight(part)), box)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.SUBWOOFER));
                }
                if (build.has(PartSlot.SLEEPER) && !leavesRoom(part, build.part(PartSlot.SLEEPER))) {
                    return Component.translatable("custom.reikocars.sleeper_needs_deck", build.part(PartSlot.SLEEPER).displayName(), part.displayName());
                }
                if (build.has(PartSlot.TOW_GEAR) && !makesRoom(part, build.part(PartSlot.TOW_GEAR))) {
                    return Component.translatable("custom.reikocars.gear_needs_bed", build.part(PartSlot.TOW_GEAR).displayName(), part.displayName());
                }
                for (PartSlot other : new PartSlot[] {PartSlot.JET, PartSlot.SUBWOOFER, PartSlot.AMPLIFIER, PartSlot.PUMPS}) { // (a work truck's back has its own things in it)
                    if (isForWork(part) && build.has(other)) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                    }
                }
            }
            case RIM_FL, RIM_FR, RIM_RL, RIM_RR -> {
                if (Tracks.covers(build, slot.corner())) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(Tracks.rollers(slot.corner() % 2)));
                }
            }
            case EXTRA_AXLE_1, EXTRA_AXLE_2 -> {
                return AxleRoom.refusal(frame, build, slot, fitted);
            }
            case ROLLERS_LEFT, ROLLERS_RIGHT -> {
                for (PartSlot extra : PartSlot.EXTRA_AXLES) {
                    if (build.has(extra)) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(extra));
                    }
                }
                int side = Tracks.side(slot);
                CustomPart other = build.part(Tracks.rollers(1 - side));
                if (other != null && other != part) {
                    return Component.translatable("custom.reikocars.tracks_match", part.displayName(), other.displayName());
                }
                for (int corner = Tracks.isHalf(part) ? 2 + side : side; corner < 4; corner += 2) {
                    if (build.has(PartSlot.RIMS.get(corner))) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.RIMS.get(corner)));
                    }
                }
            }
            case JET, SPOILER -> {
                PartSlot other = slot == PartSlot.JET ? PartSlot.SPOILER : PartSlot.JET;
                if (build.has(other)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                }
                if (build.has(PartSlot.REAR_BODY) && isForWork(build.part(PartSlot.REAR_BODY))) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.REAR_BODY));
                }
                CustomPart tent = Tents.on(build);
                if (tent != null && tent.stat("lengthwise") > 0.0F && (slot == PartSlot.JET || Tents.overBed(frame, build))) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.ROOF_EXTRA));
                }
                if (slot == PartSlot.JET && build.part(PartSlot.FUEL_TANK).isPack()) {
                    return Component.translatable("custom.reikocars.jet_needs_tank", part.displayName());
                }
            }
            case ROOF_EXTRA -> {
                if (!frame.bike && !build.isCovered()) { // (a motorcycle carries its luggage on the back)
                    return Component.translatable("custom.reikocars.no_roof");
                }
                if (onRoof(build)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.LIGHT_BAR));
                }
                if (Tents.isTent(part)) {
                    return Tents.refusal(frame, build, part);
                }
            }
            case SNORKEL -> {
                if (build.has(PartSlot.ENGINE) && Engines.isMotor(build.part(PartSlot.ENGINE))) {
                    return Component.translatable("custom.reikocars.not_electric", part.displayName());
                }
                if (build.part(PartSlot.WINDSHIELD).isLowWindshield()) {
                    return Component.translatable("custom.reikocars.snorkel_low", part.displayName());
                }
            }
            case CAN_RACK -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                if (!isSquare(rear)) {
                    return Component.translatable("custom.reikocars.no_room_on", part.displayName(), rear.displayName());
                }
                for (PartSlot other : new PartSlot[] {PartSlot.TOW_GEAR, PartSlot.WATER_DRIVE}) { // (what's behind it, where the cans would hang)
                    if (build.has(other) && !(other == PartSlot.TOW_GEAR && pumpFits(rear, build.part(other)) && build.part(other).stat("hoist") <= 0.0F)) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                    }
                }
            }
            case WATER_TANK -> {
                return tankRefusal(frame, build, part);
            }
            case DRAWERS -> {
                CustomPart rear = build.part(PartSlot.REAR_BODY);
                if (!hasBackFloor(rear) || frame.places(rear.is("rear_flatbed") ? "drawers_flat" : slot.id()).isEmpty()) {
                    return Component.translatable("custom.reikocars.no_room", part.displayName(), rear.displayName());
                }
                for (PartSlot other : ON_FLOOR) {
                    if (build.has(other) && sharesFloor(build, other)) {
                        return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
                    }
                }
            }
            case CRANE, PARTS_DRAWERS, WORKBENCH, SHOP_POWER, FLUIDS, WORK_LIGHT -> {
                if (build.part(PartSlot.REAR_BODY).stat("shop") <= 0.0F) {
                    return Component.translatable("custom.reikocars.needs_service_body", part.displayName());
                }
                if (frame.places(slot.id()).isEmpty()) {
                    return Component.translatable("custom.reikocars.no_place", part.displayName());
                }
            }
            case CAB_LIGHTS -> {
                if (!build.isCovered()) {
                    return Component.translatable("custom.reikocars.no_roof");
                }
                if (build.has(PartSlot.LIGHT_BAR)) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.LIGHT_BAR));
                }
            }
            case SLEEPER -> {
                if (build.has(PartSlot.REAR_BODY) && !leavesRoom(build.part(PartSlot.REAR_BODY), part)) {
                    return Component.translatable("custom.reikocars.sleeper_needs_deck", part.displayName(), build.part(PartSlot.REAR_BODY).displayName());
                }
                if (Tents.on(build) != null && Tents.on(build).stat("lengthwise") > 0.0F) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.ROOF_EXTRA));
                }
                if (build.has(PartSlot.ROOF) && build.part(PartSlot.ROOF).isConvertible()) { // (that comes down just there)
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.ROOF));
                }
            }
            case BED, KITCHEN, CUPBOARDS, NOOK, COUNTER, MENU_BOARD, AWNING -> {
                PartSlot kit = slot == PartSlot.BED || slot == PartSlot.KITCHEN || slot == PartSlot.CUPBOARDS || slot == PartSlot.NOOK ? kitOnFloor(build) : null;
                if (kit != null) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(kit));
                }
                if (slot == PartSlot.AWNING && build.has(PartSlot.WATER_TANK) && build.part(PartSlot.WATER_TANK).stat("shower") > 0.0F) {
                    return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.WATER_TANK));
                }
                return Room.refusal(frame, build, slot, part);
            }
            case HOOD -> {
                float over = tooTall(frame, build, part);
                if (over > 0.0F) {
                    return Component.translatable("custom.reikocars.wont_clear", part.displayName());
                }
            }
            default -> {
            }
        }
        return null;
    }

    /** What else keeps {@code part} off a tractor, or a combine. */
    @Nullable
    private static Component onTractor(FrameKind frame, Build build, PartSlot slot, CustomPart part) {
        PartSlot other = switch (slot) {
            case PLOW -> part.stat("ahead") != 3.0F && build.has(PartSlot.FRONT_BUMPER) ? PartSlot.FRONT_BUMPER : null;
            case FRONT_BUMPER -> build.has(PartSlot.PLOW) && build.part(PartSlot.PLOW).stat("ahead") != 3.0F ? PartSlot.PLOW : null;
            case BAGGER -> build.has(PartSlot.TOW_GEAR) && build.part(PartSlot.TOW_GEAR).stat("arms") > 0.0F ? PartSlot.TOW_GEAR : null;
            case TOW_GEAR -> build.has(PartSlot.BAGGER) && part.stat("arms") > 0.0F ? PartSlot.BAGGER : null;
            default -> null;
        };
        if (other != null) {
            return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
        }
        CustomPart roof = build.part(PartSlot.ROOF);
        if (needsCab(frame, part) && (roof == null || roof.stat("cab") <= 0.0F)) {
            return Component.translatable("custom.reikocars.needs_cab", part.displayName());
        }
        // (There's no standing anything on an umbrella; and a roll bar has room for a beacon, not for a row of lamps.)
        if ((slot == PartSlot.LIGHT_BAR || slot == PartSlot.GUIDANCE) && (roof == null || roof.stat("perch") < part.stat("perch", 1.0F))) {
            return Component.translatable(part.stat("perch", 1.0F) > 1.0F ? "custom.reikocars.needs_roof" : "custom.reikocars.needs_perch", part.displayName());
        }
        return slot == PartSlot.HOOD && tooTall(frame, build, part) > 0.0F ? Component.translatable("custom.reikocars.wont_clear", part.displayName()) : null;
    }

    /** Whether it's hung on a cab's posts: its doors, and its windshield; and a combine's mirrors, there being no hood to put those on. */
    private static boolean needsCab(FrameKind frame, CustomPart part) {
        return part.kind() == PartKind.DOOR || part.is("farm_glass_cab") || part.kind() == PartKind.MIRRORS && frame.type == com.reiko.cars.car.CarType.COMBINE_FRAME;
    }

    /** Whether it goes on the windshield's own mirror, or up its pillar: a low or a bubble one has neither. */
    private static boolean needsMirror(CustomPart part) {
        return part.kind() == PartKind.CHARM || part.stat("pillar") > 0.0F;
    }

    /** Whether {@code gauges} are in the middle of the top of the dashboard, where the tallest screen would be in front of them. */
    private static boolean standsOnDash(CustomPart gauges) {
        return gauges.stat("pillar") <= 0.0F && gauges.stat("under") <= 0.0F;
    }

    /** Why {@code part} won't go in {@code slot} with what's in the back of {@code build}, if either's a speaker box of somebody's own, which is as big as it is. */
    @Nullable
    private static Component boxRefusal(FrameKind frame, Build build, PartSlot slot, CustomPart part) {
        if (!build.has(PartSlot.REAR_BODY)) {
            return null;
        }
        if (part.design() instanceof BoxDesign box) {
            if (!Trunk.takes(frame, build, box)) {
                return Component.translatable("custom.reikocars.box_too_big", part.displayName(), box.across(), box.high(), box.back());
            }
            CustomPart amp = build.part(PartSlot.AMPLIFIER);
            return amp != null && Trunk.amplifier(frame, build, box, amp) == null ? Component.translatable("custom.reikocars.trunk_full", part.displayName(), amp.displayName()) : null;
        }
        BoxDesign box = slot == PartSlot.AMPLIFIER ? BoxDesign.on(build) : null;
        return box != null && Trunk.amplifier(frame, build, box, part) == null ? Component.translatable("custom.reikocars.trunk_full", part.displayName(), build.part(PartSlot.SUBWOOFER).displayName()) : null;
    }

    /** Whether the trunk of {@code rear} is long enough for hydraulic pumps behind {@code sub}. */
    private static boolean hasRoomForBoth(FrameKind frame, CustomPart rear, CustomPart sub) {
        List<FrameKind.Place> pumps = frame.places("pumps_" + rear.id());
        List<FrameKind.Place> bass = frame.places("subwoofer_" + rear.id());
        return sub.stat("flat") <= 0.0F && !pumps.isEmpty() && !bass.isEmpty() && pumps.getFirst().z() - bass.getFirst().z() > 6.0F;
    }

    /** Whether {@code gear} for towing fits with {@code rear}: a crane and a fifth wheel stand in an open bed. */
    private static boolean makesRoom(CustomPart rear, CustomPart gear) {
        return gear.stat("hoist") <= 0.0F && gear.stat("fifth") <= 0.0F || gear.stat("under") > 0.0F || rear.is("rear_bed") || rear.is("rear_flatbed")
                || rear.is("rear_tube") || rear.is("rear_deck") || rear.is("rear_wrecker") && gear.stat("fifth") <= 0.0F;
    }

    /** Whether something that stands on the back can be there with {@code gear}: not with a boom, or a fifth wheel. */
    private static boolean pumpFits(CustomPart rear, CustomPart gear) {
        return gear.stat("under") > 0.0F || gear.stat("hoist") <= 0.0F && gear.stat("fifth") <= 0.0F;
    }

    /** What else stands on the floor in the back, where drawers and tanks do. */
    private static final List<PartSlot> ON_FLOOR = List.of(PartSlot.BED, PartSlot.KITCHEN, PartSlot.CUPBOARDS, PartSlot.NOOK, PartSlot.SUBWOOFER, PartSlot.AMPLIFIER, PartSlot.PUMPS,
            PartSlot.RESCUE, PartSlot.FIRE_PUMP, PartSlot.TOW_GEAR);

    /** Whether what's in {@code other} takes up the floor in the back: a locker on the wall doesn't, nor what's only on the bumper. */
    private static boolean sharesFloor(Build build, PartSlot other) {
        CustomPart part = build.part(other);
        return other == PartSlot.RESCUE ? part.stat("aid") > 1.0F : other != PartSlot.TOW_GEAR || !pumpFits(build.part(PartSlot.REAR_BODY), part);
    }

    /** What there is standing on the floor in the back that's for a long trip, or null: drawers, or a tank. */
    @Nullable
    private static PartSlot kitOnFloor(Build build) {
        return build.has(PartSlot.DRAWERS) ? PartSlot.DRAWERS : build.has(PartSlot.WATER_TANK) && standsOnFloor(build.part(PartSlot.WATER_TANK)) ? PartSlot.WATER_TANK : null;
    }

    /** Whether a water tank goes in the back, rather than under the car or along its roof. */
    private static boolean standsOnFloor(CustomPart tank) {
        return tank.stat("shower") <= 0.0F && !tank.is("water_tank_under");
    }

    /** Whether a rear body's for a fire engine, a tow truck or a workshop, and so has its own things in it and nobody else's. */
    private static boolean isForWork(CustomPart rear) {
        return rear.stat("duty") > 0.0F || rear.stat("shop") > 0.0F;
    }

    private static boolean hasBackFloor(CustomPart rear) {
        return rear.is("rear_wagon") || rear.is("rear_panel") || rear.is("rear_bed") || rear.is("rear_flatbed");
    }

    /** Whether the back's flat enough to hang cans on. */
    private static boolean isSquare(CustomPart rear) {
        return hasBackFloor(rear) || !isForWork(rear) && rear.stat("box") <= 0.0F && !rear.is("rear_boat") && !rear.is("rear_tube") && !rear.is("rear_deck");
    }

    @Nullable
    private static Component tankRefusal(FrameKind frame, Build build, CustomPart tank) {
        if (frame.places(Layout.waterTank(build, tank)).isEmpty()) {
            return Component.translatable("custom.reikocars.no_place", tank.displayName());
        }
        if (tank.stat("shower") > 0.0F) {
            if (!build.isCovered() || build.part(PartSlot.ROOF).isConvertible()) {
                return Component.translatable("custom.reikocars.no_roof");
            }
            return build.has(PartSlot.AWNING) ? Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.AWNING)) : null;
        }
        if (!standsOnFloor(tank)) {
            return null;
        }
        if (!build.has(PartSlot.REAR_BODY)) {
            return Component.translatable("custom.reikocars.needs_first", frame.slotName(PartSlot.REAR_BODY));
        }
        if (!hasBackFloor(build.part(PartSlot.REAR_BODY))) {
            return Component.translatable("custom.reikocars.no_room", tank.displayName(), build.part(PartSlot.REAR_BODY).displayName());
        }
        for (PartSlot other : ON_FLOOR) {
            if (build.has(other) && sharesFloor(build, other)) {
                return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
            }
        }
        return null;
    }

    /** Whether there's a floor behind the cab to stand something on, or lie down on. */
    private static boolean hasFloor(CustomPart rear) {
        return rear.is("rear_wagon") || rear.is("rear_panel") || rear.is("rear_bed") || rear.is("rear_flatbed") || rear.is("rear_ambulance") || rear.is("rear_school")
                || rear.is("rear_coach");
    }

    /** Whether there's a light bar on its roof that flashes. (One that lights the road is on the edge of it, or behind the glass.) */
    private static boolean onRoof(Build build) {
        CustomPart bar = build.part(PartSlot.LIGHT_BAR);
        return bar != null && bar.stat("emergency") > 0.0F && bar.stat("inside") <= 0.0F;
    }

    /** Whether {@code sleeper}, or whatever's there instead of one, can stand behind the cab with {@code rear} on the frame. */
    private static boolean leavesRoom(CustomPart rear, CustomPart sleeper) {
        return rear.is("rear_deck") || sleeper.stat("bunk") <= 0.0F && (rear.is("rear_flatbed") || rear.is("rear_tube"));
    }

    /**
     * What has to come off before {@code slot} can be reached, or null. An engine behind the seats isn't under the hood; a
     * motorcycle's is out in the open, unless there's a full fairing round it.
     */
    @Nullable
    static PartSlot inTheWay(FrameKind frame, Build build, PartSlot slot) {
        if (frame.bike && build.has(PartSlot.FRONT_END, "fairing_race") && switch (slot) {
            case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, TRANSMISSION, RADIATOR, EXHAUST -> true;
            default -> false;
        }) {
            return PartSlot.FRONT_END;
        }
        for (PartSlot way : frame.blockedBy(slot)) {
            if (build.has(way) && !(way == PartSlot.HOOD && (frame.rearEngine || build.has(PartSlot.HOOD, "hood_cutout")))) {
                return way;
            }
        }
        return null;
    }

    /** Why {@code slot} can't be got at, or null if it can. */
    @Nullable
    public static Component reachable(FrameKind frame, Build build, PartSlot slot) {
        PartSlot way = inTheWay(frame, build, slot);
        return way == null ? null : Component.translatable("custom.reikocars.in_the_way", frame.slotName(way));
    }

    /** How far (in pixels) the engine and what's on top of it stick up through {@code hood}; 0 or less if it shuts. */
    public static float tooTall(FrameKind frame, Build build, CustomPart hood) {
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (engine == null || frame.rearEngine) {
            return 0.0F;
        }
        FrameKind.Place at = frame.places("engine").getFirst();
        Fitted intake = build.get(PartSlot.INTAKE);
        float top = at.y() + FrameKind.engine(engine).top() + com.reiko.cars.blower.Blowers.raises(build.part(PartSlot.BOOST))
                + (intake == null ? 0.0F : FuelSystems.height(intake));
        // (what's on a supercharger built by hand is wider than a scoop is, so it can't use all the room in there)
        float room = build.has(PartSlot.BOOST) && build.part(PartSlot.BOOST).isBlowerCase() ? hood.stat("room") * 0.6F : hood.stat("room");
        return top - (frame.hoodAt(at.z()) - 0.4F + room);
    }

    /** Why what's in {@code slot} can't come off, or null if it can. */
    @Nullable
    public static Component stuck(FrameKind frame, Build build, PartSlot slot) {
        if (Mounting.stuck(build, slot) != null) {
            return Mounting.stuck(build, slot);
        }
        for (PartSlot other : frame.holds(slot)) {
            if (build.has(other)) {
                return Component.translatable("custom.reikocars.take_off_first", frame.slotName(other));
            }
        }
        if (frame.farm && slot == PartSlot.ROOF && build.has(PartSlot.WINDSHIELD, "farm_glass_cab")) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.WINDSHIELD));
        }
        if (slot == PartSlot.BOOST && HeaderPipes.of(build) != null && HeaderPipes.of(build).plan().turbo()) { // (it stands on those)
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.HEADERS));
        }
        if (slot == PartSlot.ROOF && frame.type == com.reiko.cars.car.CarType.COMBINE_FRAME && build.has(PartSlot.MIRRORS)) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.MIRRORS));
        }
        if (slot == PartSlot.ROOF && build.has(PartSlot.DOOR_HINGES) && build.part(PartSlot.DOOR_HINGES).stat("swing") == Leaves.GULLWING) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.DOOR_HINGES));
        }
        if (slot == PartSlot.ROOF && build.has(PartSlot.GADGET_LIGHTS, "glight_beacon") || slot == PartSlot.WINDSHIELD && build.has(PartSlot.GADGET_LIGHTS, "glight_search")) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.GADGET_LIGHTS));
        }
        if (slot == PartSlot.ROOF && onRoof(build)) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.LIGHT_BAR));
        }
        if (build.has(PartSlot.WATER_TANK) && (slot == PartSlot.ROOF && build.part(PartSlot.WATER_TANK).stat("shower") > 0.0F
                || slot == PartSlot.REAR_BODY && standsOnFloor(build.part(PartSlot.WATER_TANK)))) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.WATER_TANK));
        }
        if (slot == PartSlot.REAR_BODY && Tents.on(build) != null && Tents.on(build).stat("lengthwise") > 0.0F) { // (it's held up over that)
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.ROOF_EXTRA));
        }
        if (slot == PartSlot.WINDSHIELD && build.has(PartSlot.GAUGES) && needsMirror(build.part(PartSlot.GAUGES))) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.GAUGES));
        }
        if (slot == PartSlot.DOOR_FR && build.has(PartSlot.CLIMATE) && build.part(PartSlot.CLIMATE).stat("dry") > 0.0F) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.CLIMATE));
        }
        PartSlot home = Room.restsOn(frame, build, slot);
        if (home != null) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(home));
        }
        if (slot == PartSlot.STEERING_WHEEL && build.has(PartSlot.SHIFTER) && build.part(PartSlot.SHIFTER).stat("column") > 0.0F) {
            return Component.translatable("custom.reikocars.take_off_first", frame.slotName(PartSlot.SHIFTER));
        }
        return reachable(frame, build, slot);
    }

    /**
     * Which slot {@code part} goes in, for someone at {@code from} looking along {@code way} (in the model's pixels): of the ones
     * it can go in, the nearest to where they're looking, and to them; if it can't go in any, an empty one, or any, to say why not.
     * Null if this frame hasn't anywhere for a part of its kind.
     */
    @Nullable
    public static PartSlot slotFor(Layout layout, CustomPart part, Vec3 from, Vec3 way) {
        if (part.kind() == PartKind.EXTRA_AXLE) { // (they go wherever they're held, one after the other)
            return !AxleRoom.suits(layout.frame) ? null : layout.build.has(PartSlot.EXTRA_AXLE_1) ? PartSlot.EXTRA_AXLE_2 : PartSlot.EXTRA_AXLE_1;
        }
        PartSlot best = null;
        double bestScore = Double.MAX_VALUE;
        for (PartSlot slot : PartSlot.of(part.kind())) {
            float[] middle = layout.middle(slot, part);
            if (!layout.frame.has(slot)) {
                continue;
            }
            double score = 0.0;
            if (middle != null) {
                Vec3 to = new Vec3(middle[0], middle[1], middle[2]).subtract(from);
                double along = Math.max(0.0, to.dot(way));
                score = to.distanceTo(way.scale(along)) + 0.25 * along;
            }
            score += (layout.build.has(slot) ? 2000.0 : refusal(layout.frame, layout.build, slot, part) != null ? 1000.0 : 0.0);
            if (score < bestScore) {
                bestScore = score;
                best = slot;
            }
        }
        return best;
    }

    // ---- doing it, on the server ----

    /** Does what a player's client says they did (one of {@link CustomCarActionPayload}'s actions) to {@code slot}, or to the frame. */
    public static void act(Player player, Workpiece car, int action, @Nullable PartSlot slot) {
        if (car.isGone() || !car.isInReach(player)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        switch (action) {
            case CustomCarActionPayload.FIT -> {
                if (slot != null) {
                    fit(player, car, held, slot);
                }
            }
            case CustomCarActionPayload.TIGHTEN -> {
                if (slot != null && WrenchItem.isWrench(held)) {
                    tighten(player, car, slot);
                }
            }
            case CustomCarActionPayload.LOOSEN -> {
                if (slot != null && WrenchItem.isWrench(held)) {
                    loosen(player, car, slot);
                }
            }
            case CustomCarActionPayload.PAINT -> paint(player, car, held, slot, false);
            case CustomCarActionPayload.PAINT_ALL -> paint(player, car, held, null, true);
            case CustomCarActionPayload.BRUSH -> brush(player, car, held, slot);
            case CustomCarActionPayload.COVER -> {
                if (slot != null) {
                    cover(player, car, held, List.of(slot));
                }
            }
            case CustomCarActionPayload.COVER_ALL -> cover(player, car, held, covered(car.build()));
            case CustomCarActionPayload.USE, CustomCarActionPayload.USE_OTHER -> {
                if (car instanceof CustomCar truck && slot != null && player instanceof net.minecraft.server.level.ServerPlayer hand) {
                    truck.useAddOn(hand, slot, action == CustomCarActionPayload.USE_OTHER);
                }
            }
            case CustomCarActionPayload.OPEN -> {
                if (car instanceof CustomCar opened && slot != null && player instanceof net.minecraft.server.level.ServerPlayer hand) {
                    opened.openPart(hand, slot);
                }
            }
            case CustomCarActionPayload.HOOD -> {
                if (car instanceof Restomod mods && WrenchItem.isWrench(held) && mayWork(player, car)) {
                    mods.setHoodUp(!mods.isHoodUp());
                }
            }
            default -> {
            }
        }
    }

    /** Whether {@code player} may work on {@code car} right now; tells them why not. */
    private static boolean mayWork(Player player, Workpiece car) {
        Component no = car.mayNot(player);
        if (no != null) {
            say(player, no);
        }
        return no == null;
    }

    /** The same, and whether they can get at {@code slot}: to put a part on or take one off, if it {@code moves}, or only to turn its bolts. */
    private static boolean mayWork(Player player, Workpiece car, PartSlot slot, boolean moves) {
        Component no = car.outOfReach(player, slot, moves);
        if (no != null) {
            say(player, no);
        }
        return no == null && mayWork(player, car);
    }

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static void sound(Workpiece car, PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(slot);
        car.workLevel().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** Whether what's in {@code slot} has been shaped by hand, and isn't still flat. */
    private static boolean isWorked(Build build, PartSlot slot) {
        Fitted fitted = build.get(slot);
        return fitted != null && fitted.shape() != null && !fitted.shape().strokes.isEmpty();
    }

    /** {@code fitted} as it'd go in {@code slot} for somebody at {@code eye} who's looking along {@code way}: an axle past the second goes on wherever along the frame it's held. */
    public static Fitted aimed(Workpiece car, @Nullable PartSlot slot, Fitted fitted, Vec3 eye, Vec3 way) {
        if (slot == null || slot.kind != PartKind.EXTRA_AXLE || !(car instanceof CustomCar) || !AxleRoom.suits(car.layout().frame)) {
            return fitted;
        }
        PartPicker.Spot spot = car.spot();
        return fitted.withSetting(AxleRoom.aimed(car.layout(), slot, fitted.part(), spot.toModel(eye), spot.turn(way)));
    }

    /** Puts the part in {@code held} on it, using it up: finger tight, or done up tight in creative. */
    public static boolean fit(Player player, Workpiece car, ItemStack held, PartSlot slot) {
        CustomPart part = CustomPartItem.of(held);
        if (part == null || !mayWork(player, car, slot, true)) {
            return false;
        }
        boolean creative = player.hasInfiniteMaterials();
        Fitted fitted = aimed(car, slot, CustomPartItem.fitted(held, creative ? part.kind().bolts : 0), player.getEyePosition(), player.getLookAngle());
        Component no = car.refusal(slot, fitted);
        if (no == null) {
            no = Mounting.byHand(player, held);
        }
        if (no != null) {
            say(player, no);
            return false;
        }
        car.claim(player);
        car.setBuild(Mounting.withTire(car.build().with(slot, fitted), slot, held));
        car.settle(slot, held);
        if (Mounting.isWheel(held)) {
            car.settle(slot.wheelmate(), held); // (its tire's wear)
        }
        held.consume(1, player);
        sound(car, slot, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8F, 0.9F);
        if (!creative && part.kind().bolts > 0) {
            say(player, Component.translatable("custom.reikocars.fitted", part.displayName(), part.kind().bolts));
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer builder) {
            com.reiko.cars.advancement.CarAdvancements.award(builder, "first_part");
            if (isWorked(car.build(), PartSlot.HOOD) && isWorked(car.build(), PartSlot.FENDERS)) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "one_of_one");
                boolean doors = PartSlot.DOORS.stream().filter(car.layout().frame::has).allMatch(door -> isWorked(car.build(), door));
                if (doors && isWorked(car.build(), PartSlot.ROOF) && isWorked(car.build(), PartSlot.TRUNK_LID)) {
                    com.reiko.cars.advancement.CarAdvancements.award(builder, "whole_skin");
                }
            }
            if (fitted.part().design() instanceof com.reiko.cars.bodykit.KitDesign && com.reiko.cars.bodykit.KitDesign.isWholeKit(car.build())) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "whole_kit");
            }
            if (fitted.craft().maker().equals(player.getGameProfile().getName())) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "own_work");
            }
            com.reiko.cars.headers.HeaderDesign pipes = HeaderPipes.of(car.build());
            if (pipes != null && pipes.plan().turbo() && pipes.finish() == com.reiko.cars.headers.HeaderDesign.Finish.WRAP) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "wrapped_turbo");
            }
            if (MufflerPipes.isTunedToCruise(car.build())) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "no_drone");
            }
            if (slot == PartSlot.SUBWOOFER && Trunk.isSnug(car.layout().frame, car.build())) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "tight_squeeze");
            }
        }
        if (fitted.isTight()) {
            car.worked(player); // (a tire has no bolts to do up, and may well go on last)
        }
        return true;
    }

    /** Brings what a part has in it (its wear, a tank's fuel, a battery's charge) to the car it's gone on. */
    public static void settle(CustomCar car, PartSlot slot, ItemStack stack) {
        float worn = stack.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F);
        CarCondition condition = car.condition();
        switch (slot.kind) {
            case ENGINE -> {
                condition = condition.with(Part.ENGINE, worn);
                if (worn >= 1.0F) {
                    condition = condition.with(Part.OIL, 1.0F);
                }
            }
            case TIRE -> condition = condition.with(Part.TIRES, share(car, PartSlot.ALL_TIRES, condition.tires(), worn));
            case TANK -> car.setFuel(stack.getOrDefault(ModDataComponents.FUEL.get(), 0.0));
            case PACK_MODULE -> car.setFuel(car.fuel() + stack.getOrDefault(ModDataComponents.FUEL.get(), 0.0));
            case HYBRID_PACK, GENERATOR -> car.electricDrive().setReserve(stack.getOrDefault(ModDataComponents.FUEL.get(), 0.0));
            case BATTERY -> car.setCharge(stack.getOrDefault(ModDataComponents.CHARGE.get(), 1.0F));
            case NITROUS -> car.setNitrous(CustomPartItem.nitrousIn(stack)); // (what you've rolled yourself has nothing in it yet)
            // New glass and new lamps: nothing's cracked in them yet.
            case WINDSHIELD -> condition = condition.withDamage(condition.damage().withWindow(CarDamage.WINDSHIELD, CarDamage.WHOLE));
            case REAR -> condition = condition.withDamage(condition.damage().withWindow(CarDamage.BACK_WINDOW, CarDamage.WHOLE));
            case DOOR -> condition = condition.withDamage(condition.damage().withWindow(
                    slot == PartSlot.DOOR_FL || slot == PartSlot.DOOR_RL ? CarDamage.LEFT_WINDOW : CarDamage.RIGHT_WINDOW, CarDamage.WHOLE));
            case AIRBAGS -> condition = condition.withDamage(condition.damage().withBags(0));
            case HEADLIGHTS -> condition = condition.withDamage(condition.damage().withLight(CarDamage.FRONT_LEFT, false)
                    .withLight(CarDamage.FRONT_RIGHT, false));
            case TAILLIGHTS -> condition = condition.withDamage(condition.damage().withLight(CarDamage.REAR_LEFT, false)
                    .withLight(CarDamage.REAR_RIGHT, false));
            default -> {
            }
        }
        car.setCondition(condition);
        car.servicing().fitted(slot, stack.getOrDefault(ModDataComponents.SERVICE.get(), com.reiko.cars.service.Service.NEW), worn);
    }

    /** How worn a set is, with one more on it that's {@code worn}. */
    private static float share(CustomCar car, List<PartSlot> set, float before, float worn) {
        int on = (int) set.stream().filter(car.build()::has).count();
        return (before * (on - 1) + worn) / Math.max(1, on);
    }

    /** What's in {@code slot} as an item, with its wear and whatever's in it. */
    public static ItemStack asItem(CustomCar car, PartSlot slot) {
        Fitted off = car.build().get(slot);
        ItemStack stack = CustomPartItem.stack(slot.kind == PartKind.EXTRA_AXLE ? off.withSetting(0) : off); // (where along the frame it was is nothing to do with it any more)
        CarCondition condition = car.condition();
        float worn = switch (slot.kind) {
            case ENGINE -> condition.engine();
            case TIRE -> condition.tires();
            case BRAKE -> car.service().pad(slot.corner() < 4 ? slot.corner() : 2 + slot.corner() % 2); // (an axle past the second brakes with the back one)
            default -> 1.0F;
        };
        if (worn < 0.995F) {
            stack.set(ModDataComponents.PART_CONDITION.get(), Math.round(worn * 100.0F) / 100.0F);
        }
        com.reiko.cars.service.Service share = car.service().share(slot);
        if (!share.isNew()) {
            stack.set(ModDataComponents.SERVICE.get(), share);
        }
        switch (slot.kind) {
            case TANK -> {
                // (What's in a pack that's built up out of modules is in them.)
                if (car.fuel() >= 1.0 && (car.stats().pack == null || !car.stats().pack.isBuilt())) {
                    stack.set(ModDataComponents.FUEL.get(), car.fuel());
                }
            }
            case PACK_MODULE -> {
                double in = charge(car, slot);
                if (in >= 1.0) {
                    stack.set(ModDataComponents.FUEL.get(), in);
                }
            }
            case HYBRID_PACK, GENERATOR -> {
                if (car.electricDrive().reserve() >= 1.0) {
                    stack.set(ModDataComponents.FUEL.get(), car.electricDrive().reserve());
                }
            }
            case BATTERY -> {
                if (car.charge() < 0.995F) {
                    stack.set(ModDataComponents.CHARGE.get(), car.charge());
                }
            }
            case NITROUS -> {
                if (car.nitrous() < 0.995F || CustomPartItem.of(stack).isOwnBottle()) {
                    stack.set(ModDataComponents.NITROUS.get(), car.nitrous());
                }
            }
            default -> {
            }
        }
        return stack;
    }

    /** How much of what's in its battery pack is in the module in {@code slot}, in MJ. */
    private static double charge(CustomCar car, PartSlot slot) {
        com.reiko.cars.electric.PowerPack pack = car.stats().pack;
        return pack == null ? 0.0 : Math.min(car.fuel() * pack.share(slot), com.reiko.cars.electric.PowerPack.holds(car.build().get(slot)));
    }

    /** A wrench, by hand; or with air for it from a truck near by. */
    private static void turnSound(Workpiece car, PartSlot slot, float pitch) {
        com.reiko.cars.car.CarEntity on = car instanceof CustomCar custom ? custom : car instanceof Restomod mods ? mods.car : null;
        boolean air = on != null && com.reiko.cars.workshop.Workshop.helpFor(on).bolts() > 0;
        sound(car, slot, air ? com.reiko.cars.registry.ModSounds.IMPACT_WRENCH.get() : SoundEvents.CHAIN_STEP, air ? 0.7F : 0.9F, air ? 0.75F + pitch * 0.2F : pitch);
    }

    /** Turns one of {@code slot}'s bolts. */
    public static boolean tighten(Player player, Workpiece car, PartSlot slot) {
        Fitted fitted = car.build().get(slot);
        if (fitted == null || fitted.isTight() || !mayWork(player, car, slot, false)) {
            return false;
        }
        car.claim(player);
        Fitted turned = fitted.withBolts(player.hasInfiniteMaterials() ? slot.kind.bolts : Math.min(slot.kind.bolts, fitted.bolts() + car.turns()));
        car.setBuild(car.build().with(slot, turned));
        turnSound(car, slot, 1.3F + 0.08F * turned.bolts());
        if (turned.isTight()) {
            sound(car, slot, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 0.7F, 1.5F);
            car.worked(player);
        }
        return true;
    }

    /** Undoes one of {@code slot}'s bolts; with none left to undo, takes the part off. */
    public static boolean loosen(Player player, Workpiece car, PartSlot slot) {
        Fitted fitted = car.build().get(slot);
        if (fitted == null || !mayWork(player, car, slot, fitted.bolts() == 0 || player.hasInfiniteMaterials())) {
            return false;
        }
        Component no = car.stuck(slot);
        if (no != null) {
            say(player, no);
            return false;
        }
        if (fitted.bolts() > 0 && !player.hasInfiniteMaterials()) {
            if (player.getRandom().nextFloat() < Rust.seized(fitted.rust())) {
                sound(car, slot, SoundEvents.CHAIN_HIT, 0.9F, 0.5F);
                say(player, Component.translatable("custom.reikocars.seized"));
                return true;
            }
            car.setBuild(car.build().with(slot, fitted.withBolts(Math.max(0, fitted.bolts() - car.turns()))));
            turnSound(car, slot, 1.0F + 0.08F * fitted.bolts());
            return true;
        }
        if (car instanceof CustomCar wreck && wreck.past() == Past.WRECK && player instanceof net.minecraft.server.level.ServerPlayer picker) {
            com.reiko.cars.advancement.CarAdvancements.award(picker, "strip");
        }
        boolean crumbled = fitted.part().kind().isMetal() && fitted.inside().isEmpty() && !player.hasInfiniteMaterials() && player.getRandom().nextFloat() < Rust.crumbles(fitted.rust());
        for (ItemStack stack : car.takeOff(slot)) {
            if (crumbled && fitted.part().equals(CustomPartItem.of(stack))) {
                stack = new ItemStack(com.reiko.cars.registry.ModItems.SCRAP_METAL.get());
                say(player, Component.translatable("custom.reikocars.crumbled", fitted.part().displayName()));
                sound(car, slot, SoundEvents.ITEM_BREAK, 0.8F, 0.7F);
            }
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
        Vec3 at = car.middle();
        car.workLevel().playSound(null, at.x, at.y, at.z, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8F, 0.7F);
        return true;
    }

    /** Takes what's in {@code slot} off the car, and a rim's tire with it, for something else to do with. */
    static List<ItemStack> takeOff(CustomCar car, PartSlot slot) {
        List<ItemStack> out = new ArrayList<>();
        Fitted on = car.build().get(slot);
        if (slot.kind == PartKind.RIM && car.build().has(PartSlot.ALL_TIRES.get(slot.corner()))) {
            out.addAll(takeOff(car, PartSlot.ALL_TIRES.get(slot.corner())));
        }
        out.add(asItem(car, slot));
        double left = slot.kind == PartKind.PACK_MODULE ? car.fuel() - charge(car, slot) : -1.0;
        car.setBuild(car.build().without(slot));
        if (left >= 0.0) {
            car.setFuel(left);
        }
        // What's left of a set is what it was; with none left, there's nothing worn.
        CarCondition condition = car.condition();
        if (slot == PartSlot.ENGINE) {
            condition = condition.with(Part.ENGINE, 1.0F).with(Part.OIL, 1.0F);
            car.setHeat(CustomCar.COLD);
        } else if (slot.kind == PartKind.TIRE && PartSlot.ALL_TIRES.stream().noneMatch(car.build()::has)) {
            condition = condition.with(Part.TIRES, 1.0F);
        }
        car.setCondition(condition);
        car.servicing().taken(slot);
        return Mounting.together(on, out);
    }

    /** {@code slot}'s part comes off the car on the road, and anything on it with it: bounced away as items. */
    public static void fallOff(CustomCar car, PartSlot slot) {
        Vec3 at = car.partPosition(slot);
        for (PartSlot other : car.frame().holds(slot)) {
            if (car.build().has(other)) {
                fallOff(car, other);
            }
        }
        for (ItemStack stack : takeOff(car, slot)) {
            ItemEntity item = new ItemEntity(car.level(), at.x, at.y + 0.2, at.z, stack);
            Vec3 way = car.forward().scale(car.roadSpeed() * 0.4).add(at.subtract(car.position()).multiply(0.12, 0.0, 0.12));
            item.setDeltaMovement(way.x, 0.25, way.z);
            item.setPickUpDelay(20);
            car.level().addFreshEntity(item);
        }
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.7F, 1.4F);
    }

    /**
     * Paints {@code slot}'s part (the frame, if it's null), or {@code all} of the car, with what's in {@code held}: a dye, which gives it
     * another color and leaves its finish as it is, or a Spray Gun, which gives it both, one part at a time.
     */
    public static boolean paint(Player player, Workpiece car, ItemStack held, @Nullable PartSlot slot, boolean all) {
        SprayGunItem.Load sprayed = SprayGunItem.load(held);
        if (!(held.getItem() instanceof DyeItem) && (all || !(held.getItem() instanceof SprayGunItem)) || !mayWork(player, car)) {
            return false;
        }
        if (held.getItem() instanceof SprayGunItem && sprayed == null) {
            say(player, Component.translatable("item.reikocars.spray_gun.empty_now"));
            return false;
        }
        int rgb = held.getItem() instanceof DyeItem dye ? Paint.rgb(dye.getDyeColor()) : 0;
        java.util.function.IntUnaryOperator over = sprayed == null ? paint -> Paint.recolored(paint, rgb) : paint -> sprayed.paint();
        Build before = car.build();
        Build after = before;
        if (all) {
            after = before.recolored(rgb);
        } else if (slot != null) {
            Fitted fitted = before.get(slot);
            if (fitted != null && !takesPaint(car.layout(), slot) && fitted.part().isCovered() && sprayed == null) {
                return dye(player, car, held, slot, rgb);
            }
            if (fitted == null || !takesPaint(car.layout(), slot)) {
                say(player, Component.translatable(fitted != null && fitted.plating() != null ? "custom.reikocars.plated" : "custom.reikocars.no_paint"));
                return false;
            }
            if (CustomPartItem.isTwoColored(fitted.part())) {
                return dyeLamps(player, car, held, slot, sprayed == null ? rgb : -1);
            }
            if (fitted.rust() > Rust.CLEAN) {
                say(player, Component.translatable("custom.reikocars.paint_flakes"));
                return false;
            }
            // (Dyed, a weave's painted over, in plain paint: it had none to give another color.)
            after = before.with(slot, fitted.withColor(sprayed == null && fitted.isWoven() ? rgb : over.applyAsInt(fitted.color())));
        }
        boolean frame = slot == null && car.rust(null) == Rust.CLEAN;
        int base = over.applyAsInt(car.baseColor());
        if (after.equals(before) && (!frame || car.baseColor() == base)) {
            if (slot == null && car.rustLeft() > 0) {
                say(player, Component.translatable("custom.reikocars.paint_flakes"));
            }
            return false; // it's that color already
        }
        car.claim(player);
        car.setBuild(after);
        if (frame) {
            car.setBaseColor(base);
        }
        Vec3 at = slot == null ? car.middle() : car.partPosition(slot);
        if (sprayed != null) {
            SprayGunItem.spend(held, player, 1);
            SprayGunItem.puff(car.workLevel(), at, sprayed.paint());
            if (player instanceof net.minecraft.server.level.ServerPlayer painter) {
                com.reiko.cars.paint.PaintBoothBlockEntity.sprayed(painter, Paint.finish(sprayed.paint()));
            }
        } else {
            held.consume(1, player);
            car.workLevel().playSound(null, at.x, at.y, at.z, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    /** Dyes the lamps on whichever side of a light bar they're looking at: {@code rgb}, or -1 if it's paint they've got, which it doesn't take. */
    private static boolean dyeLamps(Player player, Workpiece car, ItemStack held, PartSlot slot, int rgb) {
        if (rgb < 0) {
            say(player, Component.translatable("duty.reikocars.dye_lamps"));
            return false;
        }
        Fitted fitted = car.build().get(slot);
        boolean left = car.spot().toModel(player.getEyePosition()).x < 0.0;
        for (PartPicker.Hit hit : PartPicker.along(car.spot(), car.layout(), player.getEyePosition(), player.getLookAngle(), player.blockInteractionRange() + 3.0)) {
            if (hit.slot() == slot) {
                left = hit.at()[0] < 0.0F;
                break;
            }
        }
        int pair = Paint.rgb(fitted.color());
        int dyed = com.reiko.cars.emergency.LampColors.dyed(pair, left, rgb);
        if (dyed == pair) {
            return false;
        }
        car.claim(player);
        car.setBuild(car.build().with(slot, fitted.withColor(dyed)));
        held.consume(1, player);
        Vec3 at = car.partPosition(slot);
        car.workLevel().playSound(null, at.x, at.y, at.z, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
        return true;
    }

    /** What of {@code build} is upholstered, and can be covered again: its seats first. */
    public static List<PartSlot> covered(Build build) {
        List<PartSlot> out = new ArrayList<>();
        for (PartSlot slot : build.slots()) {
            if (build.part(slot).isCovered()) {
                out.add(slot == PartSlot.SEATS ? 0 : out.size(), slot);
            }
        }
        return out;
    }

    /** What of {@code build} would change if all of it were covered in {@code cover}: a roll goes to each. */
    public static List<PartSlot> toCover(Build build, com.reiko.cars.interior.Upholstery cover) {
        List<PartSlot> out = covered(build);
        out.removeIf(slot -> covered(build.get(slot), cover).equals(build.get(slot)));
        return out;
    }

    /** What's under the new cover: scrubbed, if it's something that only gets grimy. */
    private static Fitted covered(Fitted fitted, com.reiko.cars.interior.Upholstery cover) {
        return (fitted.part().kind().isMetal() ? fitted : fitted.scrubbed(Rust.CLEAN)).withCover(cover);
    }

    /** Covers what's in each of {@code slots} in the upholstery in {@code held}, a roll to each, for as long as that lasts. */
    public static boolean cover(Player player, Workpiece car, ItemStack held, List<PartSlot> slots) {
        if (!(held.getItem() instanceof com.reiko.cars.interior.UpholsteryItem) || !mayWork(player, car)) {
            return false;
        }
        com.reiko.cars.interior.Upholstery cover = com.reiko.cars.interior.UpholsteryItem.of(held);
        Build before = car.build();
        Build after = before;
        int rolls = player.hasInfiniteMaterials() ? Integer.MAX_VALUE : held.getCount();
        int used = 0;
        int left = 0;
        PartSlot last = null;
        for (PartSlot slot : slots) {
            Fitted fitted = before.get(slot);
            if (fitted == null || !fitted.part().isCovered()) {
                if (slots.size() == 1) {
                    say(player, Component.translatable("custom.reikocars.no_cover"));
                }
                continue;
            }
            Fitted done = covered(fitted, cover);
            if (done.equals(fitted)) {
                continue; // it's got that on
            }
            if (used == rolls) {
                left++;
                continue;
            }
            after = after.with(slot, done);
            used++;
            last = slot;
        }
        if (used == 0) {
            return false;
        }
        car.claim(player);
        car.setBuild(after);
        held.consume(used, player);
        Vec3 at = slots.size() == 1 ? car.partPosition(last) : car.middle();
        car.workLevel().playSound(null, at.x, at.y, at.z, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 0.9F);
        car.workLevel().playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.8F, 1.1F);
        if (left > 0) {
            say(player, Component.translatable(left == 1 ? "custom.reikocars.rolls_short_one" : "custom.reikocars.rolls_short", left));
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer trimmer) {
            com.reiko.cars.advancement.CarAdvancements.award(trimmer, "reupholstered");
            if (car.build().has(PartSlot.SEATS) && covered(car.build()).size() >= 5 && covered(car.build()).stream().allMatch(slot -> cover.equals(car.build().get(slot).covering()))) {
                com.reiko.cars.advancement.CarAdvancements.award(trimmer, "matching_interior");
            }
        }
        return true;
    }

    /** Dyes most of what covers {@code slot}'s part, in the car. */
    private static boolean dye(Player player, Workpiece car, ItemStack held, PartSlot slot, int rgb) {
        Fitted fitted = car.build().get(slot);
        Fitted dyed = fitted.withCover(fitted.covering().dyed(rgb));
        if (dyed.equals(fitted)) {
            return false;
        }
        car.claim(player);
        car.setBuild(car.build().with(slot, dyed));
        held.consume(1, player);
        Vec3 at = car.partPosition(slot);
        car.workLevel().playSound(null, at.x, at.y, at.z, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    /** One stroke of the wire brush in {@code held} on what's in {@code slot}, or on what it's all built on if that's null. */
    public static boolean brush(Player player, Workpiece car, ItemStack held, @Nullable PartSlot slot) {
        if (!(held.getItem() instanceof WireBrushItem) || car.rust(slot) == Rust.CLEAN || !mayWork(player, car)) {
            return false;
        }
        Component no = car.hidden(slot);
        if (no != null) {
            say(player, no);
            return false;
        }
        car.claim(player);
        Vec3 at = slot == null ? car.middle() : car.partPosition(slot);
        boolean metal = slot == null || slot.kind.isMetal();
        boolean came = car.brush(slot, player.hasInfiniteMaterials());
        car.workLevel().playSound(null, at.x, at.y, at.z, metal ? SoundEvents.BRUSH_GRAVEL : SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.9F,
                metal ? 1.5F : 1.1F);
        if (car.workLevel() instanceof net.minecraft.server.level.ServerLevel level) {
            level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.55F, 0.3F, 0.16F), 0.8F), at.x, at.y + 0.1, at.z,
                    came ? 14 : 5, 0.25, 0.15, 0.25, 0.0);
        }
        held.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        if (came && car.rust(slot) == Rust.CLEAN) {
            car.workLevel().playSound(null, at.x, at.y, at.z, SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8F, 1.5F);
            if (car.rustLeft() == 0) {
                say(player, Component.translatable("custom.reikocars.no_rust_left"));
            }
        }
        return true;
    }

    /** Whether any of what's in {@code slot} is painted, rather than bare metal, chrome or glass; and hasn't been plated, which paint won't hold on. */
    public static boolean takesPaint(Layout layout, PartSlot slot) {
        return layout.pieces.stream().anyMatch(piece -> piece.slot == slot && piece.own == piece.slot && piece.mesh.painted && (piece.fitted == null || piece.fitted.plating() == null));
    }
}
