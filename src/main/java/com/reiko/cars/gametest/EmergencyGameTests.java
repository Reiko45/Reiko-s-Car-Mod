package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.behind;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;
import static com.reiko.cars.gametest.MovingPartsGameTests.ready;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.emergency.KitItem;
import com.reiko.cars.emergency.LampColors;
import com.reiko.cars.emergency.Radar;
import com.reiko.cars.emergency.Siren;
import com.reiko.cars.fire.FireTrucks;
import com.reiko.cars.fire.Firefighting;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tow.Towing;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Custom police cars, fire engines, ambulances and tow trucks: their kits, their lights and sirens, water, patients, prisoners, radar and tow gear. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class EmergencyGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";

    private EmergencyGameTests() {
    }

    private static CustomCar car(GameTestHelper helper, String example, double x, double z) {
        Examples.Wild wild = Examples.duty(example);
        return ready((CustomCar) vehicle(helper, wild.type(), x, z), wild.build());
    }

    private static CustomCar plain(GameTestHelper helper, CarType type, double x, double z, String... parts) {
        Build build = Examples.of(type);
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (FrameKind.of(type).takes(slot, part)) {
                    build = build.with(slot, Fitted.tight(part));
                }
            }
        }
        return ready((CustomCar) vehicle(helper, type, x, z), build);
    }

    /** {@code ticks} of what it does as an emergency vehicle. */
    private static void tick(CustomCar car, int ticks) {
        for (int i = 0; i < ticks; i++) {
            car.tickCount++;
            car.duty().tick();
            car.duty().serverTick();
        }
    }

    // ---- what it's made of ----

    @GameTest(template = EMPTY)
    public static void dutyExamplesWork(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (Examples.Wild example : Examples.duty()) {
            FrameKind frame = FrameKind.of(example.type());
            BuildStats stats = new BuildStats(frame, example.build());
            if (!stats.canRun() || !stats.problems.isEmpty()) {
                wrong.add(example.id() + " " + stats.problems);
            }
            Layout layout = Layout.of(frame, example.build());
            for (PartSlot slot : example.build().slots()) {
                CustomPart part = example.build().part(slot);
                Component why = Component.of(Assembly.refusal(frame, example.build().without(slot), slot, part));
                if (part.stat("duty") > 0.0F && (why.text != null || layout.pieces.stream().noneMatch(piece -> piece.slot == slot && piece.mesh.faces > 0))) {
                    wrong.add(example.id() + "'s " + part.id() + ": " + why.text);
                }
            }
        }
        check(helper, wrong.isEmpty(), "wrong: " + wrong);
        helper.succeed();
    }

    private record Component(String text) {
        private static Component of(net.minecraft.network.chat.Component text) {
            return new Component(text == null ? null : text.getString());
        }
    }

    /** A kit has what it says in it, and all that goes on the sort of car it's meant for, one part after another. */
    @GameTest(template = EMPTY)
    public static void kitsMakeTheCar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (KitItem.Kit kit : KitItem.Kit.values()) {
                player.getInventory().clearContent();
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DUTY_KITS.get(kit).get()));
                player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
                check(helper, player.getInventory().countItem(ModItems.DUTY_KITS.get(kit).get()) == 0, kit + " is used up");
                CarType[] types = kit == KitItem.Kit.POLICE || kit == KitItem.Kit.AMBULANCE ? new CarType[] {CarType.MIDSIZE_FRAME, CarType.VAN_FRAME, CarType.COMPACT_FRAME, CarType.PICKUP_FRAME}
                        : kit == KitItem.Kit.EXPEDITION ? new CarType[] {CarType.PICKUP_FRAME, CarType.OFF_ROAD_FRAME} : new CarType[] {CarType.PICKUP_FRAME, CarType.HAULER_FRAME, CarType.MULTI_AXLE_FRAME};
                for (CarType type : types) {
                    FrameKind frame = FrameKind.of(type);
                    // (With nothing on its roof, and an ordinary bed behind.)
                    Build build = Examples.of(type).without(PartSlot.ROOF_EXTRA).without(PartSlot.LIGHT_BAR).without(PartSlot.CAB_LIGHTS).with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_hard")));
                    for (ItemStack each : kit.contents()) {
                        CustomPart part = CustomPartItem.of(each);
                        check(helper, player.getInventory().countItem(each.getItem()) == 1, kit + " has a " + part.id());
                        PartSlot slot = PartSlot.of(part.kind()).getFirst();
                        check(helper, frame.takes(slot, part), type + " takes a " + part.id());
                        Component why = Component.of(Assembly.refusal(frame, build.without(slot), slot, part));
                        check(helper, why.text == null, part.id() + " on " + type + ": " + why.text);
                        build = build.with(slot, Fitted.tight(part));
                    }
                }
            }
            leave(helper, player);
            helper.succeed();
        });
    }

    /** What stands where something else would: no two of them at once. */
    @GameTest(template = EMPTY)
    public static void dutyPartsMindEachOther(GameTestHelper helper) {
        String[][] no = {{"pickup_frame", "rear_wagon", "pumper_skid"}, {"pickup_frame", "rear_bed", "pumper_midship"}, {"pickup_frame", "rescue_stretcher", "pumper_skid"},
                {"pickup_frame", "pumper_skid", "tow_boom"}, {"midsize_frame", "roof_open", "lightbar_patrol"}, {"midsize_frame", "lightbar_patrol", "roofext_surf"},
                {"midsize_frame", "rear_notchback", "rescue_cell"}, {"pickup_frame", "gun_bumper", "winch_electric"}, {"cabover_frame", "rear_rollback", "tow_fifth"}};
        String[][] yes = {{"hauler_frame", "rear_pumper", "pumper_midship"}, {"pickup_frame", "pumper_skid", "tow_wheel_lift"}, {"midsize_frame", "roof_open", "lightbar_visor"},
                {"midsize_frame", "rear_wagon", "rescue_cell"}, {"cabover_frame", "rear_rollback", "tow_wheel_lift"}, {"hauler_frame", "rear_wrecker", "tow_rotator"}};
        for (String[][] pairs : new String[][][] {no, yes}) {
            for (String[] pair : pairs) {
                CarType type = CarType.valueOf(pair[0].toUpperCase(java.util.Locale.ROOT));
                CustomPart first = CustomParts.get(pair[1]);
                CustomPart second = CustomParts.get(pair[2]);
                Build bare = Examples.of(type).without(PartSlot.ROOF_EXTRA).without(PartSlot.TOW_GEAR).without(PartSlot.LIGHT_BAR);
                Component why = Component.of(Assembly.refusal(FrameKind.of(type), bare.with(PartSlot.of(first.kind()).getFirst(), Fitted.tight(first)), PartSlot.of(second.kind()).getFirst(), second));
                check(helper, (why.text != null) == (pairs == no), String.join(" + ", pair) + ": " + why.text);
            }
        }
        check(helper, !FrameKind.of(CarType.MIDSIZE_FRAME).takes(PartSlot.REAR_BODY, CustomParts.get("rear_pumper"))
                && !FrameKind.of(CarType.HAULER_FRAME).takes(PartSlot.REAR_BODY, CustomParts.get("rear_rollback"))
                && !FrameKind.of(CarType.PICKUP_FRAME).takes(PartSlot.TOW_GEAR, CustomParts.get("tow_rotator")), "big bodies go on big trucks");
        helper.succeed();
    }

    // ---- lights and sirens ----

    @GameTest(template = YARD)
    public static void lightsAndSirens(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = car(helper, "patrol_car", 4.0, 12.0);
            driver.startRiding(car, true);
            check(helper, car.duty().hasFlashers() && !car.duty().isFlashing() && car.duty().siren() == Siren.RUMBLER, "it has all it needs, switched off");
            car.duty().key(driver);
            check(helper, car.duty().isFlashing() && !car.duty().isSounding(), "one press: lights");
            check(helper, earned(driver, "on_duty"), "on duty");
            check(helper, !car.duty().changeTune(driver), "the horn's still a horn");
            car.duty().hold(driver);
            check(helper, car.duty().isSounding() && car.sirenOn(), "held: siren");
            Siren.Tune first = car.duty().tune();
            check(helper, car.duty().changeTune(driver) && car.duty().tune() != first, "another tune");
            for (int i = 1; i < Siren.RUMBLER.tunes.size(); i++) {
                car.duty().changeTune(driver);
            }
            check(helper, car.duty().tune() == first, "and round to the first again");
            tick(car, 40);
            check(helper, car.charge() < 1.0F, "it draws on the battery: " + car.charge());
            car.setCharge(0.0F);
            tick(car, 1);
            check(helper, !car.duty().isSounding() && !car.duty().isFlashing(), "which is flat");
            car.setCharge(1.0F);
            car.duty().hold(driver);
            car.duty().key(driver);
            check(helper, !car.duty().isSounding() && !car.duty().isFlashing(), "lights off, siren off");

            // One with a handle goes while it's turned, and needs no battery.
            car.setBuild(car.build().with(PartSlot.SIREN, Fitted.tight(CustomParts.get("siren_hand"))));
            car.setCharge(0.0F);
            car.duty().hold(driver);
            tick(car, 60);
            check(helper, car.duty().isSounding(), "cranked");
            car.duty().letGo();
            check(helper, !car.duty().isSounding(), "let go of");
            driver.stopRiding();
            car.duty().use(driver, PartSlot.SIREN, false);
            tick(car, 20);
            check(helper, car.duty().isSounding(), "turned by hand from outside");
            tick(car, 60);
            check(helper, !car.duty().isSounding(), "it runs down");

            // And one that's wired goes with its switch.
            car.setBuild(car.build().with(PartSlot.SIREN, Fitted.tight(CustomParts.get("siren_electronic"))).with(PartSlot.FUSE_BOX, Fitted.tight(CustomParts.get("fuse_relay")))
                    .with(PartSlot.SWITCH_PANEL, Fitted.tight(CustomParts.get("switches_toggle"))));
            car.setCharge(1.0F);
            car.setWiring(new Wiring(List.of(new Circuit(Source.SWITCH_1, Device.SIREN.bit(), 14, true, 30, Circuit.State.OK, false)), 0, List.of()));
            car.electrics().setThrown(1);
            car.electrics().tick();
            check(helper, car.duty().isSounding(), "on a switch");
            car.setBuild(car.build().without(PartSlot.SIREN));
            check(helper, !car.duty().isSounding(), "none, no noise");
            leave(helper, driver);
            helper.succeed();
        });
    }

    /** A light bar's sides are dyed one at a time, and it's the same two colors after it's been off the car. */
    @GameTest(template = EMPTY)
    public static void lampsAreTwoColors(GameTestHelper helper) {
        int pair = CustomParts.get("lightbar_patrol").factoryColor();
        check(helper, (LampColors.side(pair, true) & 255) > 200 && (LampColors.side(pair, false) >> 16 & 255) > 200, "blue on the left, red on the right: " + Integer.toHexString(pair));
        int dyed = LampColors.dyed(pair, false, 0x5E7C16); // green
        check(helper, LampColors.side(dyed, true) == LampColors.side(pair, true), "the left's as it was");
        int green = LampColors.side(dyed, false);
        check(helper, (green >> 8 & 255) > (green >> 16 & 255) && (green >> 8 & 255) > 200, "the right's green, and bright: " + Integer.toHexString(green));
        check(helper, LampColors.side(LampColors.dyed(pair, true, 0x1D1D21), true) == 0xFFFFFF, "black's clear glass");
        ItemStack off = CustomPartItem.stack(Fitted.tight(CustomParts.get("lightbar_patrol")).withColor(dyed));
        check(helper, (CustomPartItem.color(off) & 0xFFFFFF) == dyed, "off the car, still both");
        helper.succeed();
    }

    // ---- water ----

    @GameTest(template = YARD)
    public static void waterGunsPutOutFires(GameTestHelper helper) {
        ServerPlayer gunner = join(helper);
        net.minecraft.world.level.GameRules.BooleanValue fireTick = helper.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOFIRETICK);
        boolean ticked = fireTick.get();
        run(helper, () -> {
            fireTick.set(ticked, helper.getLevel().getServer());
            leave(helper, gunner);
        }, () -> {
            fireTick.set(false, helper.getLevel().getServer());
            for (String[] each : new String[][] {{"fire_engine", "120"}, {"brush_truck", "40"}}) {
                CustomCar truck = car(helper, each[0], 5.0, 8.0);
                int full = Integer.parseInt(each[1]) * 1000;
                helper.assertValueEqual(truck.waterCapacity(), full, each[0] + "'s tank");
                gunner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
                gunner.setGameMode(GameType.SURVIVAL);
                FireTrucks.pourWater(truck, gunner, InteractionHand.MAIN_HAND);
                helper.assertValueEqual(truck.water(), 1000, "a bucket in");
                truck.setWater(full + 5000);
                helper.assertValueEqual(truck.water(), full, "no more than fits");
                gunner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

                gunner.startRiding(truck, true);
                check(helper, Hitching.available(truck, gunner) == Hitching.Action.MAN_GUN, "G takes the gun: " + Hitching.available(truck, gunner));
                Hitching.use(gunner);
                check(helper, truck.duty().gun.gunner() == gunner, "they have it");
                truck.positionRider(gunner);
                BlockPos fire = new BlockPos(6, 0, 20);
                helper.setBlock(fire, Blocks.FIRE.defaultBlockState());
                gunner.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(6.5, 0.05, 20.5)));
                truck.duty().gun.press(gunner, true);
                tick(truck, 24);
                check(helper, truck.duty().gun.isSpraying(), "it sprays");
                check(helper, helper.getBlockState(fire).isAir(), each[0] + " puts the fire out; its water goes to " + helper.relativeVec(truck.duty().gun.trace(1.0F).points().getLast()));
                check(helper, truck.water() < full, "out of its tank");
                truck.duty().gun.press(gunner, false);
                tick(truck, 1);
                check(helper, !truck.duty().gun.isSpraying(), "let go of");
                truck.setWater(0);
                truck.duty().gun.press(gunner, true);
                tick(truck, 2);
                check(helper, !truck.duty().gun.isSpraying(), "nothing in it, nothing out of it");
                Hitching.use(gunner);
                check(helper, truck.duty().gun.gunner() == null, "and left");

                // A hose reaches it too.
                truck.setWater(5000);
                gunner.stopRiding();
                Vec3 beside = helper.absoluteVec(new Vec3(8.0, 1.0, 8.0));
                gunner.teleportTo(helper.getLevel(), beside.x, beside.y, beside.z, 0.0F, 0.0F);
                gunner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.FIRE_HOSE.get()));
                check(helper, Firefighting.truckFor(gunner) == truck, "a hose runs off its pump");

                // Its water goes with it, in the item and in a save.
                CustomCar again = (CustomCar) vehicle(helper, truck.carType(), 5.0, 26.0);
                ItemStack item = truck.toItem();
                again.setUpFrom(item);
                again.setWater(item.getOrDefault(ModDataComponents.WATER.get(), 0)); // as CarItem does
                helper.assertValueEqual(again.water(), 5000, "picked up and put down");
                CompoundTag saved = truck.saveWithoutId(new CompoundTag());
                CustomCar loaded = (CustomCar) com.reiko.cars.registry.ModEntities.car(truck.carType()).create(helper.getLevel());
                loaded.load(saved);
                helper.assertValueEqual(loaded.water(), 5000, "saved and loaded");
                truck.setBuild(truck.build().without(PartSlot.WATER_GUN).without(PartSlot.FIRE_PUMP));
                helper.assertValueEqual(truck.water(), 0, "no tank, no water");
                again.discard();
                truck.discard();
            }
            fireTick.set(ticked, helper.getLevel().getServer());
            leave(helper, gunner);
            helper.succeed();
        });
    }

    /** A pump by a pond fills itself, as a fire truck's does. */
    @GameTest(template = YARD, timeoutTicks = 100)
    public static void pumpsDrawWater(GameTestHelper helper) {
        CustomCar truck = car(helper, "brush_truck", 5.0, 10.0);
        BlockPos pond = new BlockPos(8, 0, 10);
        for (BlockPos wall : List.of(pond.north(), pond.south(), pond.east())) {
            helper.setBlock(wall, Blocks.STONE.defaultBlockState());
        }
        helper.setBlock(pond, Blocks.WATER.defaultBlockState());
        helper.runAfterDelay(50, () -> {
            check(helper, truck.water() > 0, "it draws: " + truck.water());
            helper.setBlock(pond, Blocks.AIR.defaultBlockState());
            helper.succeed();
        });
    }

    // ---- who's in the back ----

    @GameTest(template = YARD)
    public static void patientsGetBetter(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = car(helper, "ambulance", 5.0, 12.0);
            LivingEntity villager = helper.spawn(EntityType.VILLAGER, new BlockPos(5, 1, 6));
            villager.setHealth(5.0F);
            villager.addEffect(new MobEffectInstance(MobEffects.POISON, 400));
            Vec3 by = helper.absoluteVec(new Vec3(4.0, 1.0, 6.5));
            driver.teleportTo(helper.getLevel(), by.x, by.y, by.z, 0.0F, 0.0F);
            car.duty().use(driver, PartSlot.RESCUE, false);
            check(helper, villager.getVehicle() == car && car.duty().patients.aboard() == villager && car.duty().patients.isLying(villager), "on the stretcher");
            check(helper, Assembly.stuck(car.frame(), car.build(), PartSlot.RESCUE) == null && car.stuck(PartSlot.RESCUE) != null, "which can't be taken off with them on it");
            driver.startRiding(car, true);
            check(helper, car.getControllingPassenger() == driver && car.seatOf(driver) == 0, "nobody's in the driver's seat but the driver: " + car.seatOf(driver));
            tick(car, 100);
            check(helper, villager.getEffect(MobEffects.POISON) == null, "the machines take care of poison");
            check(helper, villager.getHealth() > 5.0F && villager.hasPose(Pose.SLEEPING), "better: " + villager.getHealth());
            car.positionRider(villager);
            Vec3 at = helper.relativeVec(villager.position());
            check(helper, at.z < 12.0 && at.y > 1.5, "lying in the back: " + at);
            tick(car, 2000);
            check(helper, villager.getHealth() == villager.getMaxHealth() && earned(driver, "on_the_mend"), "all better");
            // Let off behind it.
            driver.stopRiding();
            car.duty().use(driver, PartSlot.RESCUE, false);
            Vec3 out = helper.relativeVec(villager.position());
            check(helper, villager.getVehicle() == null && car.patient().isEmpty() && !villager.hasPose(Pose.SLEEPING), "off it, on their feet");
            check(helper, out.z < 10.0, "behind the car: " + out);

            // Lying down oneself.
            villager.discard();
            driver.setHealth(6.0F);
            car.duty().use(driver, PartSlot.RESCUE, true);
            tick(car, 100);
            check(helper, driver.getVehicle() == car && car.getControllingPassenger() != driver && driver.getHealth() > 6.0F, "somebody else has to drive: " + driver.getHealth());
            driver.stopRiding();
            tick(car, 2);
            check(helper, car.patient().isEmpty() && driver.getForcedPose() == null, "up again");

            // A locker of bandages does a little.
            CustomCar plain = plain(helper, CarType.MIDSIZE_FRAME, 5.0, 24.0, "rescue_first_aid");
            driver.setHealth(6.0F);
            plain.duty().use(driver, PartSlot.RESCUE, false);
            float bandaged = driver.getHealth();
            plain.duty().use(driver, PartSlot.RESCUE, false);
            check(helper, bandaged > 6.0F && driver.getHealth() == bandaged, "one bandage at a time: " + bandaged);
            leave(helper, driver);
            helper.succeed();
        });
    }

    @GameTest(template = YARD)
    public static void cellsHoldPrisoners(GameTestHelper helper) {
        ServerPlayer officer = join(helper);
        run(helper, () -> leave(helper, officer), () -> {
            CustomCar car = car(helper, "prison_van", 5.0, 12.0);
            net.minecraft.world.entity.monster.Pillager pillager = helper.spawn(EntityType.PILLAGER, new BlockPos(5, 1, 6));
            pillager.setTarget(officer);
            Vec3 by = helper.absoluteVec(new Vec3(4.0, 1.0, 6.5));
            officer.teleportTo(helper.getLevel(), by.x, by.y, by.z, 0.0F, 0.0F);
            car.duty().use(officer, PartSlot.RESCUE, false);
            check(helper, pillager.getVehicle() == car && car.duty().patients.aboard() == pillager && !car.duty().patients.isLying(pillager), "locked up");
            check(helper, earned(officer, "book_em"), "booked");
            tick(car, 5);
            check(helper, pillager.getTarget() == null, "and quiet");
            check(helper, car.seatOf(pillager) < 0, "they've no seat: " + car.seatOf(pillager));
            // A second one has to wait, and a stretcher takes no monsters.
            net.minecraft.world.entity.Entity second = helper.spawn(EntityType.ZOMBIE, new BlockPos(5, 1, 6));
            check(helper, !car.duty().patients.load((LivingEntity) second, officer), "it's full");
            car.duty().use(officer, PartSlot.RESCUE, false);
            check(helper, pillager.getVehicle() == null && helper.relativeVec(pillager.position()).z < 10.0, "let go, out of the back");
            second.discard();
            pillager.discard();
            CustomCar ambulance = car(helper, "ambulance", 5.0, 24.0);
            net.minecraft.world.entity.Entity third = helper.spawn(EntityType.ZOMBIE, new BlockPos(5, 1, 18));
            by = helper.absoluteVec(new Vec3(4.0, 1.0, 18.5));
            officer.teleportTo(helper.getLevel(), by.x, by.y, by.z, 0.0F, 0.0F);
            ambulance.duty().use(officer, PartSlot.RESCUE, false);
            check(helper, third.getVehicle() == null, "no zombies on the stretcher");
            third.discard();
            leave(helper, officer);
            helper.succeed();
        });
    }

    // ---- radar ----

    @GameTest(template = YARD)
    public static void radarReadsSpeeds(GameTestHelper helper) {
        CustomCar car = car(helper, "patrol_car", 5.0, 5.0);
        Radar.Reading nothing = car.duty().radar.read(1.0, true);
        CarEntity ahead = vehicle(helper, CarType.SEDAN, 5.0, 20.0);
        ahead.setPlate("RADAR 1");
        Radar.Reading reading = car.duty().radar.read(1.0, true);
        check(helper, reading.car() == ahead.getId() && Math.abs(reading.away() - 15.0F) < 1.0F, "it sees the car ahead, " + reading.away() + " off; and " + nothing + " before");
        helper.assertValueEqual(reading.plate(), ahead.plate(), "and its plate");
        check(helper, car.duty().radar.read(1.0, false).plate().isEmpty(), "which only a plate reader does");
        check(helper, car.duty().radar.read(-1.0, true).car() != ahead.getId(), "it's not behind");
        for (int x = 2; x < 9; x++) {
            for (int y = 0; y < 3; y++) {
                helper.setBlock(new BlockPos(x, y, 12), Blocks.STONE.defaultBlockState());
            }
        }
        check(helper, car.duty().radar.read(1.0, true).car() != ahead.getId(), "it can't see through a wall");
        for (int x = 2; x < 9; x++) {
            for (int y = 0; y < 3; y++) {
                helper.setBlock(new BlockPos(x, y, 12), Blocks.AIR.defaultBlockState());
            }
        }
        helper.succeed();
    }

    // ---- towing ----

    @GameTest(template = YARD)
    public static void towTrucksTakeTheirKind(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            // A wheel lift takes a car by its front wheels, whatever's on the truck's back.
            CustomCar wrecker = car(helper, "wrecker", 5.0, 24.0);
            driver.startRiding(wrecker, true);
            CarEntity big = behind(helper, wrecker, CarType.SEMI_TRUCK, 0.3);
            check(helper, Towing.towable(wrecker, driver) == null, "a semi's too much for it");
            big.discard();
            CarEntity sedan = behind(helper, wrecker, CarType.SEDAN, 0.3);
            check(helper, Hitching.available(wrecker, driver) == Hitching.Action.TOW, "a sedan isn't");
            Hitching.use(driver);
            wrecker.positionRider(sedan);
            check(helper, sedan.getVehicle() == wrecker && sedan.towPitch(1.0F) != 0.0F, "up by its front wheels");
            Hitching.use(driver);
            check(helper, !sedan.isPassenger() && !earned(driver, "piggyback"), "and down");
            sedan.discard();
            driver.stopRiding();
            wrecker.discard();

            // A rotator takes that, and another tow truck.
            CustomCar rotator = car(helper, "rotator", 5.0, 24.0);
            driver.startRiding(rotator, true);
            CarEntity semi = behind(helper, rotator, CarType.SEMI_TRUCK, 0.3);
            check(helper, Towing.towable(rotator, driver) == semi, "a semi's nothing to a rotator");
            semi.discard();
            CarEntity other = behind(helper, rotator, CarType.WRECKER, 0.3);
            Hitching.use(driver);
            check(helper, other.getVehicle() == rotator && earned(driver, "who_tows_the_tow_truck"), "nor is a tow truck");
            Hitching.use(driver);
            other.discard();
            driver.stopRiding();
            rotator.discard();

            // A rollback winches one right up onto its deck.
            CustomCar rollback = car(helper, "rollback", 5.0, 24.0);
            driver.startRiding(rollback, true);
            CarEntity car = behind(helper, rollback, CarType.SEDAN, 0.3);
            tick(rollback, 10); // (what's aboard one that's just been loaded is up there already)
            Hitching.use(driver);
            check(helper, car.getVehicle() == rollback && earned(driver, "piggyback"), "hooked up");
            tick(rollback, 2);
            rollback.positionRider(car);
            double low = car.getY() - rollback.getY();
            double back = rollback.getZ() - car.getZ();
            tick(rollback, 60);
            rollback.positionRider(car);
            check(helper, low < 0.6 && car.getY() - rollback.getY() > 1.0, "from the road up onto the deck: " + low + " to " + (car.getY() - rollback.getY()));
            check(helper, rollback.getZ() - car.getZ() < back - 2.0 && Math.abs(car.towPitch(1.0F)) < 1.0F, "and along it, level: " + back + " to " + (rollback.getZ() - car.getZ()));
            Hitching.use(driver);
            check(helper, !car.isPassenger() && car.getZ() < rollback.getZ() - 4.0, "and off the end again");
            leave(helper, driver);
            helper.succeed();
        });
    }

    /** What it was doing is kept when it's saved; and what's lit is still lit. */
    @GameTest(template = EMPTY)
    public static void dutyIsKept(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = car(helper, "patrol_car", 1.0, 1.0);
            car.duty().key(driver);
            car.duty().hold(driver);
            car.duty().changeTune(driver);
            Siren.Tune tune = car.duty().tune();
            CustomCar loaded = (CustomCar) com.reiko.cars.registry.ModEntities.car(car.carType()).create(helper.getLevel());
            loaded.load(car.saveWithoutId(new CompoundTag()));
            check(helper, loaded.duty().tune() == tune, "its tune: " + loaded.duty().tune());
            ItemStack item = car.toItem();
            check(helper, !item.has(ModDataComponents.WATER.get()), "no water in a police car");
            leave(helper, driver);
            helper.succeed();
        });
    }
}
