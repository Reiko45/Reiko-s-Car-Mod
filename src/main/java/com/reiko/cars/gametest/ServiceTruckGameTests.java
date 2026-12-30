package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;
import static com.reiko.cars.gametest.CustomCarGameTests.item;
import static com.reiko.cars.gametest.MovingPartsGameTests.ready;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.cars.custom.Restomod;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.economy.shop.Payment;
import com.reiko.economy.bank.Purse;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.repair.RepairService;
import com.reiko.cars.workshop.Crane;
import com.reiko.cars.workshop.Drawers;
import com.reiko.cars.workshop.Drawers.Shelf;
import com.reiko.cars.workshop.DrawersMenu;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Trucks that bring the workshop along: a crane, parts drawers, a bench, air, sparks, fuel, oil and light. (They're all in the middle of a big lot, as they're some use to every car for ten blocks round.) */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class ServiceTruckGameTests {
    private static final String EMPTY = "empty";
    private static final String LOT = "lot";
    /** Where the truck stands, facing south, in the lot: so its tail, and the crane on its right, are to the north and the west. */
    private static final double X = 24.0;
    private static final double Z = 24.0;

    private ServiceTruckGameTests() {
    }

    private static List<CustomPart> parts() {
        return CustomParts.ALL.stream().filter(part -> part.stat("service") > 0.0F).toList();
    }

    private static Build with(Build build, String... ids) {
        for (String id : ids) {
            CustomPart part = CustomParts.get(id);
            build = build.with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part));
        }
        return build;
    }

    private static CustomCar truck(GameTestHelper helper, ServerPlayer owner, String id, String... parts) {
        Examples.Wild truck = Examples.service(id);
        CustomCar car = ready((CustomCar) vehicle(helper, truck.type(), X, Z), with(truck.build(), parts));
        car.setOwner(owner);
        return car;
    }

    /** A {@code type} beside the truck, on the crane's side of it, {@code gap} from it. */
    private static CarEntity beside(GameTestHelper helper, CustomCar truck, CarType type, double gap) {
        return vehicle(helper, type, X - truck.across() / 2.0 - type.width / 2.0 - gap, Z - truck.length() * 0.45);
    }

    private static void use(ServerPlayer player, CustomCar car, PartSlot slot, boolean other) {
        Assembly.act(player, car, other ? CustomCarActionPayload.USE_OTHER : CustomCarActionPayload.USE, slot);
    }

    private static ServerPlayer mechanic(GameTestHelper helper, double x, double z) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 at = helper.absoluteVec(new Vec3(x, 1.0, z));
        player.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        return player;
    }

    /** A part's place, and whether {@code id} goes on {@code build} there. */
    private static boolean goes(CarType type, Build build, String id) {
        CustomPart part = CustomParts.get(id);
        PartSlot slot = PartSlot.of(part.kind()).getFirst();
        return FrameKind.of(type).takes(slot, part) && Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part) == null;
    }

    @GameTest(template = EMPTY)
    public static void workshopPartsGoOnServiceBodies(GameTestHelper helper) {
        check(helper, parts().size() == 23, "parts: " + parts().size());
        for (Examples.Wild truck : Examples.service()) {
            for (CustomPart part : parts()) {
                check(helper, goes(truck.type(), truck.build(), part.id()), part.id() + " on the " + truck.id());
                Layout layout = Layout.of(FrameKind.of(truck.type()), with(truck.build(), part.id()));
                check(helper, layout.pieces(PartSlot.of(part.kind()).getFirst(), part).stream().anyMatch(piece -> piece.mesh.faces > 0), "and there's something to see of the " + part.id());
            }
        }
        Build bed = with(Examples.of(CarType.PICKUP_FRAME), "rear_bed");
        for (CustomPart part : parts()) {
            boolean needsBody = part.kind().group == com.reiko.cars.custom.PartKind.Group.WORKSHOP;
            check(helper, goes(CarType.PICKUP_FRAME, bed, part.id()) != needsBody, part.id() + (needsBody ? " needs a service body" : " goes on any pickup"));
        }
        for (String loud : new String[] {"sub_twin", "amp_four", "pumps_show"}) {
            check(helper, !goes(CarType.PICKUP_FRAME, with(Examples.of(CarType.PICKUP_FRAME).without(PartSlot.SUBWOOFER).without(PartSlot.AMPLIFIER).without(PartSlot.PUMPS), "rear_service"), loud),
                    "there's no room for a " + loud);
        }
        List<CarType> trucks = CustomCarGameTests.frames().stream().filter(type -> goes(type, Build.EMPTY, "rear_service")).toList();
        check(helper, trucks.equals(List.of(CarType.PICKUP_FRAME, CarType.HAULER_FRAME, CarType.VAN_FRAME, CarType.MONSTER_FRAME, CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME, CarType.CABOVER_FRAME)), "it's for trucks: " + trucks);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void finishedServiceTrucksRun(GameTestHelper helper) {
        for (Examples.Wild truck : Examples.service()) {
            BuildStats stats = new BuildStats(FrameKind.of(truck.type()), truck.build());
            check(helper, stats.canRun(), truck.id() + " runs: " + stats.problems);
            check(helper, stats.storageRows >= 5, truck.id() + " has room: " + stats.storageRows);
            for (PartSlot slot : new PartSlot[] {PartSlot.CRANE, PartSlot.PARTS_DRAWERS, PartSlot.WORKBENCH, PartSlot.SHOP_POWER, PartSlot.FLUIDS, PartSlot.WORK_LIGHT}) {
                check(helper, truck.build().has(slot), truck.id() + " has a " + slot.id());
            }
        }
        helper.succeed();
    }

    /** A sedan goes up on its hook, is worked on there as on a lift, and comes down again; the truck stays put for as long. */
    @GameTest(template = LOT, timeoutTicks = 300, skyAccess = true)
    public static void craneLiftsCars(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 1.2, Z - 5.0);
        Runnable done = () -> leave(helper, player);
        CustomCar truck = truck(helper, player, "service_truck");
        CarEntity sedan = beside(helper, truck, CarType.SEDAN, 0.4);
        sedan.setOwner(player);
        Crane crane = truck.workshop().crane;
        double ground = helper.absoluteVec(Vec3.ZERO).y; // (the lot is bare ground)
        helper.runAfterDelay(5, () -> run(helper, done, () -> {
            check(helper, !crane.isOut(), "it's stowed");
            use(player, truck, PartSlot.CRANE, false);
            check(helper, truck.rigging().holder() == player.getId(), "its hook's in their hand");
            crane.hook(player, sedan, BlockPos.ZERO, false);
            check(helper, crane.isLoaded() && sedan.isOnLift() && truck.getUUID().equals(sedan.cranedBy()), "and on the sedan: " + crane.refusal(player, sedan, false));
            check(helper, earned(player, "up_in_the_air"), "which is something");
        }));
        helper.runAfterDelay(110, () -> run(helper, done, () -> {
            check(helper, Math.abs(sedan.getY() - ground - Crane.RISE) < 0.05, "it's up: " + (sedan.getY() - ground));
            // It's the truck that can't go, and both are the same after a save.
            check(helper, crane.car() == sedan, "it's still there");
            CompoundTag tag = new CompoundTag();
            truck.saveWithoutId(tag);
            CustomCar back = (CustomCar) ModEntities.car(truck.carType()).create(helper.getLevel());
            back.load(tag);
            check(helper, back.workshop().crane.isLoaded() && Math.abs(back.workshop().crane.height() - Crane.RISE) < 0.05, "it remembers what's on it");
            CompoundTag its = new CompoundTag();
            sedan.saveWithoutId(its);
            CarEntity too = ModEntities.car(CarType.SEDAN).create(helper.getLevel());
            too.load(its);
            check(helper, truck.getUUID().equals(too.cranedBy()), "and that what it's on");
            check(helper, crane.refusalToLift(player, truck) != null, "it doesn't lift itself");
            use(player, truck, PartSlot.CRANE, false);
        }));
        helper.runAfterDelay(180, () -> {
            run(helper, done, () -> {
                check(helper, !crane.isLoaded() && !sedan.isOnLift() && sedan.cranedBy() == null && Math.abs(sedan.getY() - ground) < 0.05, "and it's down: " + (sedan.getY() - ground));
                // What's too heavy, what's too far, and what isn't theirs.
                CarEntity heavy = vehicle(helper, CarType.CITY_BUS, X, Z + 14.0);
                check(helper, crane.refusalToLift(player, heavy) != null && crane.refusalToLift(player, heavy).getString().contains("1900"), "not a bus: " + crane.refusalToLift(player, heavy));
                sedan.moveTo(sedan.getX() - 3.0, sedan.getY(), sedan.getZ());
                check(helper, crane.refusalToLift(player, sedan) != null, "nor from over there");
                truck.setBuild(with(truck.build(), "crane_davit"));
                sedan.moveTo(sedan.getX() + 3.0, sedan.getY(), sedan.getZ());
                check(helper, crane.refusal(player, sedan, true) != null, "and one that's cranked by hand only lifts engines");
                heavy.discard();
            });
            truck.discard();
            sedan.discard();
            done.run();
            helper.succeed();
        });
    }

    /** With the truck gone, what hung from it is let down. */
    @GameTest(template = LOT, timeoutTicks = 400, skyAccess = true)
    public static void cranesLetGo(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 1.2, Z - 5.0);
        Runnable done = () -> leave(helper, player);
        CustomCar truck = truck(helper, player, "field_mechanic");
        CarEntity van = beside(helper, truck, CarType.DELIVERY_VAN, 0.4);
        helper.runAfterDelay(5, () -> run(helper, done, () -> {
            check(helper, truck.workshop().crane.refusalToLift(player, van) == null, "the big one lifts a van: " + truck.workshop().crane.refusalToLift(player, van));
            truck.workshop().crane.lift(player, van);
        }));
        helper.runAfterDelay(80, () -> run(helper, done, () -> {
            check(helper, van.isOnLift(), "it's up");
            truck.discard();
        }));
        helper.runAfterDelay(260, () -> {
            run(helper, done, () -> check(helper, !van.isOnLift() && van.cranedBy() == null && van.onGround(), "and down, with nothing to hold it"));
            van.discard();
            done.run();
            helper.succeed();
        });
    }

    /** An engine comes out of a minivan with a hoist that's cranked by hand, and goes on a stand; and another goes in. */
    @GameTest(template = LOT, skyAccess = true)
    public static void craneSwapsEngines(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 1.2, Z - 4.0);
        CustomCar truck = truck(helper, player, "shade_tree");
        try {
            // (Nose to its tail.)
            CarEntity van = vehicle(helper, CarType.MINIVAN, X - 0.6, Z - truck.length() / 2.0 - CarType.MINIVAN.length / 2.0 - 0.3);
            van.setOwner(player);
            Restomod mods = van.restomod();
            mods.setHoodUp(true);
            Crane crane = truck.workshop().crane;
            use(player, truck, PartSlot.CRANE, false);
            check(helper, crane.refusal(player, van, false) != null, "not with its bolts done up");
            mods.setBuild(mods.build().with(PartSlot.ENGINE, mods.build().get(PartSlot.ENGINE).withBolts(0)));
            check(helper, crane.refusal(player, van, false) == null, "it goes on it: " + crane.refusal(player, van, false));
            crane.hook(player, van, BlockPos.ZERO, false);
            check(helper, truck.rigging().hasEngine() && !mods.build().has(PartSlot.ENGINE) && truck.rigging().engine().has(PartSlot.INTAKE), "it's out, and all that was on it");
            check(helper, earned(player, "heart_surgery"), "which is something");

            // Let go of, and still there after a save.
            use(player, truck, PartSlot.CRANE, false);
            check(helper, truck.rigging().hasEngine() && !truck.rigging().isInHand(), "it hangs there");
            CompoundTag tag = new CompoundTag();
            truck.saveWithoutId(tag);
            CustomCar back = (CustomCar) ModEntities.car(truck.carType()).create(helper.getLevel());
            back.load(tag);
            check(helper, back.rigging().engine().equals(truck.rigging().engine()) && !back.rigging().isInHand(), "for as long as it takes");

            // In again, and then a V8 out of somebody's hands.
            use(player, truck, PartSlot.CRANE, false);
            check(helper, truck.rigging().isInHand(), "in hand again");
            crane.hook(player, van, BlockPos.ZERO, false);
            check(helper, !truck.rigging().hasEngine() && mods.build().has(PartSlot.ENGINE) && mods.build().has(PartSlot.INTAKE), "and back where it was");
            use(player, truck, PartSlot.CRANE, false);
            check(helper, truck.rigging().isStowed(), "the hook's put back");
            player.setItemInHand(InteractionHand.MAIN_HAND, item("engine_v8"));
            use(player, truck, PartSlot.CRANE, false);
            check(helper, truck.rigging().hasEngine() && player.getMainHandItem().isEmpty(), "it takes one out of their hands");

            // On a stand, and off it, and away in the truck.
            BlockPos at = new BlockPos((int) X - 2, 0, (int) (Z - truck.length() / 2.0) - 1);
            van.discard();
            helper.setBlock(at, ModBlocks.ENGINE_STAND.get());
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(at);
            crane.hook(player, null, helper.absolutePos(at), false);
            check(helper, stand.engine() != null && !truck.rigging().hasEngine(), "a stand will do: " + stand.engine());
            crane.hook(player, null, helper.absolutePos(at), false);
            check(helper, stand.engine() == null && truck.rigging().hasEngine(), "and there and back");
            use(player, truck, PartSlot.CRANE, true);
            check(helper, truck.rigging().isStowed(), "put away");
            boolean kept = false;
            for (int slot = 0; slot < truck.storageRows() * 9; slot++) {
                kept |= !truck.bed().getItem(slot).isEmpty() && com.reiko.cars.custom.CustomPartItem.of(truck.bed().getItem(slot)) != null;
            }
            check(helper, kept, "in the drawers");
        } finally {
            truck.discard();
            leave(helper, player);
        }
        helper.succeed();
    }

    /** Even the smallest crane reaches the engine of whatever's parked with its nose to the truck's tail, or beside it. */
    @GameTest(template = LOT, skyAccess = true)
    public static void cranesReachEngines(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 1.2, Z - 5.0);
        CustomCar truck = truck(helper, player, "shade_tree");
        List<String> no = new java.util.ArrayList<>();
        try {
            for (CarType type : CustomCarGameTests.frames()) {
                FrameKind frame = FrameKind.of(type);
                if (frame.bike || frame.toy != null || frame.farm || !frame.has(PartSlot.ENGINE)) {
                    continue;
                }
                if (frame.rearEngine || type == CarType.COACH_FRAME) {
                    continue; // (backed up to it, those are nearer than the rest)
                }
                // (With all that holds an engine in taken off.)
                Build build = Examples.of(type).without(PartSlot.HOOD).without(PartSlot.EXHAUST).without(PartSlot.DRIVETRAIN);
                CustomCar car = ready((CustomCar) vehicle(helper, type, X, Z - 14.0), build.with(PartSlot.ENGINE, build.get(PartSlot.ENGINE).withBolts(0)));
                car.setOwner(player);
                check(helper, Crane.engineIsLoose(player, car), type.id() + ": " + com.reiko.cars.hoist.EngineSwap.stuck(car.workpiece(), player));
                float[] at = car.layout().engineMount();
                double[] tail = {X - 0.5, Z - truck.length() / 2.0 - 0.4 - car.length() / 2.0};
                double[] side = {X - truck.across() / 2.0 - 0.4 - car.across() / 2.0, Z - truck.length() * 0.45 - Math.max(0.0F, -at[2]) / 16.0};
                for (double[] there : new double[][] {tail, side}) {
                    Vec3 to = helper.absoluteVec(new Vec3(there[0], 1.0, there[1]));
                    car.moveTo(to.x, truck.getY(), to.z);
                    if (truck.workshop().crane.refusal(player, car, false) instanceof net.minecraft.network.chat.Component why && why.equals(net.minecraft.network.chat.Component.translatable("workshop.reikocars.crane.too_far"))) {
                        no.add(type.id() + (there == tail ? " behind it" : " beside it"));
                    }
                }
                car.discard();
            }
        } finally {
            truck.discard();
            leave(helper, player);
        }
        check(helper, no.isEmpty(), "too far: " + no);
        helper.succeed();
    }

    @GameTest(template = LOT)
    public static void drawersSortThemselves(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 2.4, Z - 1.0);
        CustomCar truck = truck(helper, player, "field_mechanic");
        try {
            String[][] all = {{"engine_v8", "ENGINE"}, {"radiator_large", "ENGINE"}, {"tire_sport", "WHEELS"}, {"brake_disc", "WHEELS"}, {"hood_scoop", "BODY"}, {"seat_race", "INTERIOR"}, {"horn_train", "WIRING"}};
            for (String[] each : all) {
                check(helper, Shelf.of(item(each[0])) == Shelf.valueOf(each[1]), each[0] + " goes with " + Shelf.of(item(each[0])));
            }
            check(helper, Shelf.of(new ItemStack(ModItems.CAR_WRENCH.get())) == Shelf.TOOLS && Shelf.of(new ItemStack(Items.BREAD)) == Shelf.OTHER, "and what isn't a part");
            use(player, truck, PartSlot.PARTS_DRAWERS, false);
            check(helper, player.containerMenu instanceof DrawersMenu, "they open");
            DrawersMenu menu = (DrawersMenu) player.containerMenu;
            check(helper, menu.places() == truck.storageRows() * 9 && truck.workshop().isOpen(), "all of them: " + menu.places());

            // Put away: the parts, but not their lunch, nor what's on their belt.
            player.getInventory().setItem(0, item("engine_i4"));
            player.getInventory().setItem(9, item("engine_v8"));
            player.getInventory().setItem(10, new ItemStack(Items.BREAD, 3));
            player.getInventory().setItem(11, new ItemStack(ModItems.MOTOR_OIL.get(), 5));
            player.getInventory().setItem(12, new ItemStack(Items.IRON_INGOT, 20));
            truck.workshop().stash(new ItemStack(Items.IRON_INGOT, 10));
            menu.clickMenuButton(player, DrawersMenu.PUT_AWAY);
            check(helper, player.getInventory().getItem(9).isEmpty() && player.getInventory().getItem(11).isEmpty() && player.getInventory().getItem(12).isEmpty(), "the parts, the oil, and iron as there's iron there already");
            check(helper, player.getInventory().getItem(0).getCount() == 1 && player.getInventory().getItem(10).getCount() == 3, "not what's theirs");
            int iron = 0;
            for (int slot = 0; slot < menu.places(); slot++) {
                iron += truck.bed().getItem(slot).is(Items.IRON_INGOT) ? truck.bed().getItem(slot).getCount() : 0;
            }
            check(helper, iron == 30, "together: " + iron);
            check(helper, Drawers.has(truck.bed(), menu.places(), item("engine_v8")), "it's in there");
            player.closeContainer();
        } finally {
            truck.discard();
            leave(helper, player);
        }
        helper.succeed();
    }

    /** The bench folds down, and makes parts out of what's in the drawers. */
    @GameTest(template = LOT)
    public static void truckBenchMakesParts(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X, Z - 4.4);
        CustomCar truck = truck(helper, player, "service_truck");
        try {
            use(player, truck, PartSlot.WORKBENCH, false);
            check(helper, truck.workshop().isBenchDown() && !(player.containerMenu instanceof PartsBenchMenu), "it folds down first");
            use(player, truck, PartSlot.WORKBENCH, false);
            check(helper, player.containerMenu instanceof PartsBenchMenu, "and then there's something to make on it");
            PartsBenchMenu menu = (PartsBenchMenu) player.containerMenu;
            List<RecipeHolder<PartRecipe>> recipes = menu.recipes();
            int index = 0;
            while (!recipes.get(index).id().getPath().endsWith("crane_davit")) {
                index++;
            }
            int button = PartsBenchMenu.button(index, Grade.STOCK, false);
            check(helper, !menu.clickMenuButton(player, button), "not out of nothing");
            for (var material : recipes.get(index).value().materials(Grade.STOCK)) {
                truck.workshop().stash(material.getItems()[0].copyWithCount(material.count()));
            }
            check(helper, menu.clickMenuButton(player, button) && player.getInventory().contains(item("crane_davit")), "but out of what's in the truck");
            boolean empty = true;
            for (int slot = 0; slot < truck.storageRows() * 9; slot++) {
                empty &= truck.bed().getItem(slot).isEmpty();
            }
            check(helper, empty, "and that's used up");
            check(helper, earned(player, "mobile_office"), "which is something");
            player.closeContainer();
            use(player, truck, PartSlot.WORKBENCH, true);
            check(helper, !truck.workshop().isBenchDown(), "up again");
            int tail = (int) (Z - truck.length() / 2.0);
            for (BlockPos pos : BlockPos.betweenClosed((int) X - 1, 0, tail - 1, (int) X, 2, tail)) {
                helper.setBlock(pos, net.minecraft.world.level.block.Blocks.STONE);
            }
            use(player, truck, PartSlot.WORKBENCH, false);
            check(helper, !truck.workshop().isBenchDown(), "not into a wall");
        } finally {
            truck.discard();
            leave(helper, player);
        }
        helper.succeed();
    }

    /** With its compressor running, one turn of a wrench does more of a car's bolts, and soft tires near it fill up. */
    @GameTest(template = LOT, timeoutTicks = 200, skyAccess = true)
    public static void compressorsHelp(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 3.0, Z - 5.0);
        Runnable done = () -> leave(helper, player);
        CustomCar truck = truck(helper, player, "service_truck");
        CustomCar car = ready((CustomCar) vehicle(helper, CarType.MIDSIZE_FRAME, X - 6.0, Z), Examples.of(CarType.MIDSIZE_FRAME));
        car.setOwner(player);
        car.setTirePressure(0.6F);
        double fuel = truck.fuel();
        run(helper, done, () -> {
            check(helper, car.turns() == 1, "a bolt a turn: " + car.turns());
            use(player, truck, PartSlot.SHOP_POWER, false);
            check(helper, truck.workshop().isRunning(), "it runs");
        });
        helper.runAfterDelay(150, () -> {
            run(helper, done, () -> {
                check(helper, car.turns() == 2, "two bolts a turn: " + car.turns());
                car.setBuild(car.build().with(PartSlot.HOOD, car.build().get(PartSlot.HOOD).withBolts(0)));
                player.moveTo(car.getX() - 1.6, car.getY(), car.getZ());
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
                Assembly.tighten(player, car, PartSlot.HOOD);
                check(helper, car.build().get(PartSlot.HOOD).bolts() == 2, "two of the hood's: " + car.build().get(PartSlot.HOOD).bolts());
                check(helper, car.tirePressure() == 1.0F, "and its tires are full: " + car.tirePressure());
                double used = (fuel - truck.fuel()) / truck.fuelType().bucketEnergy;
                check(helper, used > 0.005 && used < 0.05, "for a little fuel: " + used);
                use(player, truck, PartSlot.SHOP_POWER, false);
                check(helper, !truck.workshop().isRunning(), "and off");
            });
            truck.discard();
            car.discard();
            done.run();
            helper.succeed();
        });
    }

    /** A wreck of a sedan is mended by the road, with what's in the truck: for nothing by its owner, and for money for anyone else. */
    @GameTest(template = LOT)
    public static void roadsideRepairs(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 3.0, Z - 4.0);
        ServerPlayer driver = mechanic(helper, X - 3.0, Z - 4.6);
        CustomCar truck = truck(helper, player, "service_truck", "shoppower_welder");
        CarEntity sedan = vehicle(helper, CarType.SEDAN, X - 6.0, Z);
        try {
            sedan.setOwner(driver);
            sedan.setCondition(new CarCondition(1.0F, 1.0F, 0.2F, 1.0F, 0.3F));
            use(player, truck, PartSlot.SHOP_POWER, false);
            check(helper, player.containerMenu instanceof com.reiko.cars.repair.RepairBenchMenu menu && menu.isMobile() && RepairService.vehiclesInReach(truck.workshop().repairs).getFirst() == sedan,
                    "it's the sedan that wants mending, not the truck");
            player.closeContainer();
            int body = 1 << Part.BODY.ordinal();
            int tires = 1 << Part.TIRES.ordinal();
            int panels = com.reiko.cars.repair.RepairJobs.needed(Part.BODY, sedan, sedan.condition());
            long bill = truck.workshop().repairs.price(Part.BODY) * panels;
            check(helper, !RepairService.buy(player, truck.workshop().repairs, sedan, body, bill, Payment.cash()).success(), "not out of nothing");
            truck.workshop().stash(new ItemStack(ModItems.BODY_PANEL.get(), 32));
            truck.workshop().stash(new ItemStack(ModItems.TIRE.get(), 4));
            check(helper, !RepairService.buy(driver, truck.workshop().repairs, sedan, body, bill, Payment.cash()).success(), "nor for nothing, for anyone else");
            Purse.give(driver, 100_000);
            long price = truck.workshop().repairs.price(Part.TIRES) * 4;
            var paid = RepairService.buy(driver, truck.workshop().repairs, sedan, tires, price, Payment.cash());
            check(helper, paid.success() && sedan.condition().tires() == 1.0F && truck.workshop().repairs.earned() == price, "it's bought: " + paid.message().getString());
            var mended = RepairService.buy(player, truck.workshop().repairs, sedan, body, bill, Payment.cash());
            check(helper, mended.success() && sedan.condition().body() == 1.0F, "its owner does it for nothing: " + mended.message().getString());
            check(helper, truck.workshop().repairs.count(Part.TIRES) == 0 && truck.workshop().repairs.count(Part.BODY) == 32 - panels, "out of the truck");
            check(helper, earned(player, "house_call"), "which is something");
            truck.setFuel(0.0);
            use(player, truck, PartSlot.SHOP_POWER, false);
            check(helper, !(player.containerMenu instanceof com.reiko.cars.repair.RepairBenchMenu), "not without fuel for its engine");
        } finally {
            truck.discard();
            sedan.discard();
            leave(helper, player, driver);
        }
        helper.succeed();
    }

    /** A flat battery, an empty tank and old oil, a long way from anywhere. */
    @GameTest(template = LOT)
    public static void breakdownsAreSeenTo(GameTestHelper helper) {
        ServerPlayer player = mechanic(helper, X - 3.0, Z - 4.0);
        CustomCar truck = truck(helper, player, "service_truck", "shoppower_welder", "fluids_both");
        CustomCar car = ready((CustomCar) vehicle(helper, CarType.MIDSIZE_FRAME, X - 6.0, Z), Examples.of(CarType.MIDSIZE_FRAME));
        try {
            car.setOwner(player);
            car.setCharge(0.0F);
            check(helper, !car.hasCurrent(), "it's flat");
            use(player, truck, PartSlot.SHOP_POWER, true);
            check(helper, car.hasCurrent() && earned(player, "bright_spark"), "and it starts");

            car.setFuel(0.0);
            check(helper, truck.workshop().carries() == 12_000, "twelve buckets: " + truck.workshop().carries());
            use(player, truck, PartSlot.FLUIDS, false);
            check(helper, car.fuel() == 0.0, "there's nothing in it yet");
            truck.workshop().tank().fill(new FluidStack(CarGameTests.bc("fuel_light"), 12_000), FluidAction.EXECUTE);
            check(helper, truck.workshop().carrying() == FuelType.GASOLINE && truck.workshop().carried() == 12_000, "everyone knows what's in it: " + truck.workshop().carried());
            use(player, truck, PartSlot.FLUIDS, false);
            check(helper, car.fuelFraction() > 0.95 && truck.workshop().tank().getFluidAmount() < 12_000 && earned(player, "full_service"), "filled up: " + car.fuelFraction());
            check(helper, truck.workshop().tank().fill(new FluidStack(CarGameTests.bc("fuel_dense"), 1000), FluidAction.EXECUTE) == 0, "it won't mix");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            int had = truck.workshop().tank().getFluidAmount();
            use(player, truck, PartSlot.FLUIDS, false);
            check(helper, had - truck.workshop().tank().getFluidAmount() == 1000 && !player.getMainHandItem().is(Items.BUCKET), "a bucket comes out");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

            car.setCondition(car.condition().with(Part.OIL, 0.1F));
            use(player, truck, PartSlot.FLUIDS, true);
            check(helper, car.condition().oil() < 0.5F, "no oil, no oil change");
            truck.workshop().stash(new ItemStack(ModItems.MOTOR_OIL.get(), 8));
            use(player, truck, PartSlot.FLUIDS, true);
            check(helper, car.condition().oil() > 0.95F && truck.workshop().repairs.count(Part.OIL) < 8, "changed: " + car.condition().oil());

            // What's in the tank stays in it.
            CompoundTag tag = new CompoundTag();
            truck.saveWithoutId(tag);
            CustomCar back = (CustomCar) ModEntities.car(truck.carType()).create(helper.getLevel());
            back.load(tag);
            check(helper, back.workshop().tank().getFluidAmount() == truck.workshop().tank().getFluidAmount() && back.workshop().carrying() == FuelType.GASOLINE, "after a save");
        } finally {
            truck.discard();
            car.discard();
            leave(helper, player);
        }
        helper.succeed();
    }

    private static int glows(ServerLevel level, CustomCar car) {
        int glows = 0;
        for (BlockPos pos : BlockPos.betweenClosed(car.blockPosition().offset(-14, -2, -14), car.blockPosition().offset(14, 5, 14))) {
            BlockState state = level.getBlockState(pos);
            glows += state.is(ModBlocks.HEADLIGHT_GLOW.get()) ? 1 : 0;
        }
        return glows;
    }

    /** Work lights light the ground round the truck in the dark, and everything packs itself up when it's driven off. */
    @GameTest(template = LOT, timeoutTicks = 200, skyAccess = true, batch = "service_truck_night")
    public static void workLightsAndPackingUp(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        level.setDayTime(18000);
        ServerPlayer player = mechanic(helper, X - 3.0, Z - 4.0);
        CustomCar truck = truck(helper, player, "field_mechanic");
        Runnable done = () -> {
            truck.discard();
            level.setDayTime(time);
            leave(helper, player);
        };
        helper.runAfterDelay(10, () -> run(helper, done, () -> {
            check(helper, glows(level, truck) == 0, "it's dark");
            use(player, truck, PartSlot.WORK_LIGHT, false);
            use(player, truck, PartSlot.WORKBENCH, false);
            use(player, truck, PartSlot.REAR_BODY, true);
            check(helper, truck.workshop().isLit() && truck.workshop().isBenchDown() && truck.workshop().isOpen(), "it's all out");
            check(helper, earned(player, "night_shift"), "which is something");
        }));
        helper.runAfterDelay(30, () -> run(helper, done, () -> {
            check(helper, glows(level, truck) == 3, "the ground's lit, behind it and to both sides: " + glows(level, truck));
            truck.setDeltaMovement(0.0, 0.0, 0.5);
            truck.workshop().tick(0.5);
            check(helper, !truck.workshop().isBenchDown() && !truck.workshop().isOpen() && !truck.workshop().isLit(), "off it goes, all packed up");
        }));
        helper.runAfterDelay(50, () -> {
            run(helper, done, () -> check(helper, glows(level, truck) == 0, "and it's dark again"));
            done.run();
            helper.succeed();
        });
    }
}
