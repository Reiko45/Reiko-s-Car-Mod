package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CustomCarGameTests.car;
import static com.reiko.cars.gametest.MovingPartsGameTests.ready;
import static com.reiko.cars.gametest.RigGameTests.box;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bus.BenchSeatEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Room;
import com.reiko.cars.home.CounterMenu;
import com.reiko.cars.home.FoodTruckService;
import com.reiko.cars.home.Home;
import com.reiko.cars.home.HomeMenu;
import com.reiko.cars.home.Kitchen;
import com.reiko.cars.home.VillagerCustomers;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.weather.Outside;
import com.reiko.economy.bank.Purse;
import com.reiko.economy.core.CardService;
import com.reiko.economy.core.EconomyService;
import com.reiko.economy.shop.Payment;
import com.reiko.economy.shop.ShopActionResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Campers and food trucks: what goes in the back of what, and sleeping, cooking and keeping things there; and selling food over the counter. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CamperGameTests {
    private static final String EMPTY = "empty";
    private static final EconomyService ECO = EconomyService.INSTANCE;
    /** What takes a box; the van also makes a room of its own back end, and buses are nothing but room. */
    private static final Set<CarType> BOXED = Set.of(CarType.PICKUP_FRAME, CarType.HAULER_FRAME, CarType.MULTI_AXLE_FRAME, CarType.VAN_FRAME, CarType.MONSTER_FRAME, CarType.DAY_CAB_FRAME);

    private CamperGameTests() {
    }

    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            build = build.with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part));
        }
        return build;
    }

    private static boolean goes(CarType type, Build build, String id) {
        CustomPart part = CustomParts.get(id);
        PartSlot slot = PartSlot.of(part.kind()).getFirst();
        return FrameKind.of(type).takes(slot, part) && Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part) == null;
    }

    /** {@code type}'s example, without anything that would be in the way of a home. */
    private static Build bare(CarType type) {
        Build build = Examples.of(type);
        for (PartSlot slot : new PartSlot[] {PartSlot.SUBWOOFER, PartSlot.AMPLIFIER, PartSlot.TOW_GEAR, PartSlot.SLEEPER, PartSlot.ROOF_EXTRA, PartSlot.LIGHT_BAR, PartSlot.SPOILER}) {
            build = build.without(slot);
        }
        return build;
    }

    /** Its parts that make a home of it, and not one part twice. */
    private static List<CustomPart> parts() {
        return CustomParts.ALL.stream().filter(part -> part.kind().group == PartKind.Group.CAMPER).toList();
    }

    private static CustomCar home(GameTestHelper helper, String id) {
        Examples.Wild home = Examples.home(id);
        return ready(car(helper, home.type()), home.build());
    }

    @GameTest(template = EMPTY)
    public static void homesGoWhereTheresRoom(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isLittle()) {
                continue;
            }
            Build build = bare(type);
            check(helper, goes(type, build, "rear_camper") == BOXED.contains(type) && goes(type, build, "rear_foodbox") == BOXED.contains(type), "a box on " + type.id());
            boolean bus = type.isBusFrame();
            for (CustomPart part : parts()) {
                boolean nook = part.kind() == PartKind.NOOK;
                // (There's only a loft over the cab for a bed in the shortest.)
                boolean high = part.stat("beds") <= 1.0F || type != CarType.PICKUP_FRAME && type != CarType.MONSTER_FRAME;
                if (BOXED.contains(type)) {
                    check(helper, goes(type, with(build, "rear_camper"), part.id()) == (!nook && high), part.id() + " in a box on " + type.id());
                }
                boolean room = bus || type == CarType.VAN_FRAME && !nook;
                check(helper, goes(type, bus ? build : type == CarType.VAN_FRAME ? with(build, "rear_panel") : build, part.id()) == room, part.id() + " in " + type.id() + " as it is");
            }
        }
        // A van's own back end does, if it's got a roof and it's tall all the way back.
        CarType van = CarType.VAN_FRAME;
        Build panel = with(bare(van), "rear_panel");
        check(helper, goes(van, with(panel, "rear_wagon"), "bed_platform") && !goes(van, with(panel, "rear_fastback"), "bed_platform"), "not in just any back end");
        check(helper, !goes(van, panel.without(PartSlot.ROOF), "kitchen_stove") && goes(van, with(panel, "rear_camper").without(PartSlot.ROOF), "kitchen_stove"), "out of the rain, or in a box with its own roof");
        // What's in the way of what, and what has to come off first.
        FrameKind frame = FrameKind.of(van);
        check(helper, goes(van, panel, "sub_single") && !goes(van, with(panel, "bed_platform"), "sub_single") && !goes(van, with(panel, "sub_single"), "bed_platform"), "a bed or a subwoofer");
        Build lived = with(panel, "bed_platform");
        check(helper, Assembly.stuck(frame, lived, PartSlot.REAR_BODY) != null && Assembly.stuck(frame, lived, PartSlot.ROOF) != null, "the back and the roof stay on over a bed");
        check(helper, Assembly.stuck(frame, panel.without(PartSlot.TAILLIGHTS), PartSlot.REAR_BODY) == null, "and come off without one");
        check(helper, Assembly.stuck(frame, with(lived, "rear_camper"), PartSlot.ROOF) == null, "a box doesn't need the cab's roof");
        FrameKind coach = FrameKind.of(CarType.COACH_FRAME);
        Build bus = with(bare(CarType.COACH_FRAME), "counter_glass");
        check(helper, Assembly.stuck(coach, bus, PartSlot.DOOR_RR) != null && Assembly.stuck(coach, bus, PartSlot.DOOR_RL) == null, "a bus's counter is let into its right side");
        check(helper, !goes(CarType.COACH_FRAME, bare(CarType.COACH_FRAME).without(PartSlot.DOOR_RL), "awning_tiki"), "and its awning hangs on the left");
        // The finished ones are finished.
        check(helper, Examples.homes().size() == 6, "six examples");
        for (Examples.Wild home : Examples.homes()) {
            BuildStats stats = new BuildStats(FrameKind.of(home.type()), home.build());
            check(helper, stats.problems.isEmpty() && stats.canRun(), home.id() + " runs: " + stats.problems);
            // Put together from nothing, a part at a time.
            Build build = Build.EMPTY;
            List<PartSlot> left = new ArrayList<>(home.build().slots());
            for (boolean fits = true; fits; ) {
                fits = false;
                for (PartSlot slot : List.copyOf(left)) {
                    if (Assembly.refusal(FrameKind.of(home.type()), build, slot, home.build().part(slot)) == null) {
                        build = build.with(slot, home.build().get(slot));
                        fits |= left.remove(slot);
                    }
                }
            }
            check(helper, left.isEmpty(), home.id() + " can't be built: " + left);
        }
        helper.succeed();
    }

    /** Everything's inside, on its own side, and out of everything else's way; a counter opens to the right, and an awning rolls out to the left. */
    @GameTest(template = EMPTY)
    public static void everythingKeepsToItsPlace(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (CarType type : List.of(CarType.VAN_FRAME, CarType.PICKUP_FRAME, CarType.HAULER_FRAME, CarType.MULTI_AXLE_FRAME, CarType.MONSTER_FRAME, CarType.DAY_CAB_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME)) {
            for (String rear : type.isBusFrame() ? new String[] {""} : type == CarType.VAN_FRAME ? new String[] {"rear_panel", "rear_camper"} : new String[] {"rear_foodbox"}) {
                Build shell = rear.isEmpty() ? bare(type) : with(bare(type), rear);
                for (CustomPart part : parts()) {
                    if (!goes(type, shell, part.id())) {
                        continue;
                    }
                    PartSlot slot = PartSlot.of(part.kind()).getFirst();
                    Layout layout = Layout.of(FrameKind.of(type), with(shell, part.id()));
                    String name = type.id() + " " + rear + " " + part.id();
                    float[][] shut = box(layout, slot, Leaf.Openings.SHUT, piece -> true);
                    float[][] open = box(layout, slot, what -> 1.0F, piece -> true);
                    float wall = layout.frame.width + 0.2F;
                    float[] front = Room.points(layout, "home_front").getFirst();
                    if (shut[0][2] < front[2] - 0.6F || shut[1][2] > layout.frame.tail + 0.6F) {
                        wrong.add(name + " is from " + shut[0][2] + " to " + shut[1][2] + ", not " + front[2] + " to " + layout.frame.tail);
                    }
                    switch (slot) {
                        case COUNTER, MENU_BOARD -> {
                            if (shut[1][0] > wall + 4.0F || shut[1][0] < wall - 1.0F || slot == PartSlot.COUNTER && part.stat("shutter") == 0.0F && open[1][0] < shut[1][0] + 0.5F) {
                                wrong.add(name + " is out to " + shut[1][0] + ", then " + open[1][0]);
                            }
                        }
                        case AWNING -> {
                            if (shut[0][0] < -wall - 5.0F || shut[1][0] > 0.0F || open[0][0] > shut[0][0] - 14.0F || open[0][1] < -0.5F || open[0][1] > 1.0F) {
                                wrong.add(name + " is out to " + shut[0][0] + ", then " + open[0][0] + " and down to " + open[0][1]);
                            }
                        }
                        default -> {
                            float most = part.is("bed_canopy") ? wall + 3.0F : wall; // (its curtains hang askew, and the corners of those can't be seen)
                            if (shut[0][0] < -most || shut[1][0] > most || shut[0][1] < 5.0F) {
                                wrong.add(name + " is from " + shut[0][0] + " to " + shut[1][0] + ", and down to " + shut[0][1]);
                            }
                        }
                    }
                }
            }
        }
        check(helper, wrong.isEmpty(), wrong.size() + " out of place: " + wrong.subList(0, Math.min(8, wrong.size())));
        // Whoever rode in the back doesn't any more: but they can sit at the table.
        Build coach = Examples.of(CarType.COACH_FRAME);
        Build diner = Examples.home("burger_bus").build();
        CustomCar bus = car(helper, CarType.COACH_FRAME);
        bus.setBuild(coach);
        int before = bus.seatCount();
        bus.setBuild(diner.without(PartSlot.NOOK));
        int driving = bus.seatCount();
        bus.setBuild(diner);
        int after = bus.seatCount();
        bus.discard();
        check(helper, before > 10 && driving >= 2 && driving < 8 && after == driving + 2, "seats: " + before + ", then " + driving + ", and two more in a booth: " + after);
        helper.succeed();
    }

    /** Cut lower, made longer, or with another car's front: it's all still in there. */
    @GameTest(template = EMPTY)
    public static void homesInCarsThatWereCutAbout(GameTestHelper helper) {
        record Cut(CarType type, String home, Form form) {
        }
        CarType van = CarType.VAN_FRAME;
        for (Cut cut : List.of(new Cut(van, "camper_van", new Form(2, 2, 0, Half.WHOLE, null)), new Cut(van, "coffee_van", new Form(0, 0, 24, Half.WHOLE, null)),
                new Cut(CarType.HAULER_FRAME, "taco_truck", new Form(0, 0, 12, Half.WHOLE, null)), new Cut(CarType.COACH_FRAME, "burger_bus", new Form(0, 0, 36, Half.WHOLE, null)),
                new Cut(CarType.MIDSIZE_FRAME, "camper_van", new Form(0, 0, 0, Half.WHOLE, van)), new Cut(CarType.SPORT_FRAME, "taco_truck", new Form(0, 0, 0, Half.WHOLE, CarType.HAULER_FRAME)))) {
            Metalwork work = new Metalwork(cut.form, 0L, 0L);
            FrameKind frame = FrameKind.of(cut.type).shaped(work);
            Build home = Examples.home(cut.home).build();
            Build build = Examples.of(cut.type).without(PartSlot.SPOILER).without(PartSlot.ROOF_EXTRA).without(PartSlot.SUBWOOFER).without(PartSlot.AMPLIFIER).withWork(work);
            for (PartSlot slot : home.slots()) {
                if (slot == PartSlot.REAR_BODY || slot.isHome() || slot == PartSlot.ROOF && !build.isCovered()) {
                    build = build.with(slot, home.get(slot));
                }
            }
            Layout layout = Layout.of(frame, build);
            for (PartSlot slot : Room.SLOTS) {
                if (!home.has(slot)) {
                    continue;
                }
                var no = Assembly.refusal(frame, build.without(slot), slot, home.part(slot));
                check(helper, no == null, slot.id() + " in " + cut + ": " + (no == null ? "" : no.getString()));
                float[][] box = box(layout, slot, Leaf.Openings.SHUT, piece -> true);
                float front = Room.points(layout, "home_front").getFirst()[2];
                check(helper, box[0][2] > front - 0.7F && box[1][2] < frame.tail + 0.7F, slot.id() + " in " + cut + " is from " + box[0][2] + " to " + box[1][2] + " of " + front + " to " + frame.tail);
            }
            check(helper, !Room.points(layout, "customer").isEmpty(), "and somewhere to stand");
        }
        helper.succeed();
    }

    /** As much on the go at once as it has burners, as fast as it says, on the fuel it says; and by itself, if it's told to mind it. */
    @GameTest(template = YARD)
    public static void kitchensCook(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        run(helper, () -> leave(helper, owner), () -> {
            CustomCar truck = home(helper, "taco_truck");
            truck.setOwner(owner);
            owner.moveTo(truck.position());
            Kitchen kitchen = truck.home().kitchen();
            check(helper, kitchen.burners() == 4, "four burners");
            for (int i = 0; i < 4; i++) {
                kitchen.items().setItem(i, new ItemStack(Items.BEEF, 2));
            }
            tick(truck, 20);
            check(helper, kitchen.progress(0) == 0 && !truck.home().isCooking(), "nothing cooks without a fire");
            kitchen.items().setItem(Kitchen.FUEL, new ItemStack(Items.COAL, 2));
            tick(truck, 64);
            check(helper, truck.home().isCooking() && truck.home().isLit() && kitchen.items().getItem(Kitchen.COOKED).isEmpty() && kitchen.progress(3) > 900, "nearly done: " + kitchen.progress(3));
            tick(truck, 5);
            for (int i = 0; i < 4; i++) {
                check(helper, kitchen.items().getItem(Kitchen.COOKED + i).is(Items.COOKED_BEEF) && kitchen.items().getItem(i).getCount() == 1, "one each done, half as fast again as a smoker");
            }
            check(helper, earned(owner, "home_cooking"), "and an advancement");
            check(helper, kitchen.items().getItem(Kitchen.FUEL).getCount() == 1 && kitchen.flame() > 900, "one lump of coal does for a good while: " + kitchen.flame());
            tick(truck, 80);
            check(helper, !truck.home().isCooking() && kitchen.items().getItem(Kitchen.COOKED).getCount() == 2, "and that's the lot");

            // Minding itself.
            truck.home().fit();
            truck.setBuild(truck.build()); // (nothing's changed, so nothing falls out)
            check(helper, kitchen.items().getItem(Kitchen.COOKED).getCount() == 2, "nothing falls off the stove for no reason");
            truck.bed().setItem(3, new ItemStack(Items.POTATO, 10));
            truck.bed().setItem(4, new ItemStack(Items.OAK_PLANKS, 5));
            truck.home().mind(true);
            tick(truck, 340);
            check(helper, truck.bed().countItem(Items.BAKED_POTATO) >= 8 && truck.bed().countItem(Items.COOKED_BEEF) == 8, "it cooks what's there and puts it away: "
                    + truck.bed().countItem(Items.BAKED_POTATO) + " and " + truck.bed().countItem(Items.COOKED_BEEF));
            check(helper, truck.bed().countItem(Items.OAK_PLANKS) == 5, "but doesn't burn the planks");

            // Take the stove out, and what's on it is on the ground.
            truck.home().mind(false);
            kitchen.items().clearContent();
            kitchen.items().setItem(0, new ItemStack(Items.COD, 3));
            truck.setBuild(truck.build().without(PartSlot.KITCHEN));
            check(helper, kitchen.items().isEmpty() && dropped(truck, Items.COD) == 3 && !truck.home().isMinded(), "what was on it's on the ground");
            truck.discard();

            // Coffee's quicker at a coffee bar.
            CustomCar cafe = home(helper, "coffee_van");
            cafe.home().kitchen().items().setItem(0, new ItemStack(Items.COCOA_BEANS, 1));
            cafe.home().kitchen().items().setItem(1, new ItemStack(Items.CHICKEN, 1));
            cafe.home().kitchen().items().setItem(Kitchen.FUEL, new ItemStack(Items.CHARCOAL, 1));
            tick(cafe, 36);
            check(helper, cafe.home().kitchen().items().getItem(Kitchen.COOKED).is(ModItems.COFFEE.get()) && cafe.home().kitchen().items().getItem(Kitchen.COOKED + 1).isEmpty(),
                    "coffee's done, and the chicken isn't");
            cafe.discard();
        });
        leave(helper, owner);
        helper.succeed();
    }

    private static void tick(CustomCar car, int ticks) {
        for (int i = 0; i < ticks; i++) {
            car.home().tick(0.0);
        }
    }

    private static int dropped(CustomCar car, ItemLike item) {
        return car.level().getEntitiesOfClass(ItemEntity.class, car.getBoundingBox().inflate(3.0)).stream().filter(it -> it.getItem().is(item.asItem())).mapToInt(it -> it.getItem().getCount()).sum();
    }

    /** Cupboards add up past what fits on one screen, and shift-clicking puts everything where it goes. */
    @GameTest(template = YARD)
    public static void cupboardsHoldALot(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            CustomCar bus = ready(car(helper, CarType.COACH_FRAME), with(Examples.home("burger_bus").build(), "bed_captain", "nook_workbench"));
            player.moveTo(bus.position().add(bus.forward().yRot((float) Math.PI / 2.0F).scale(2.0)));
            int sum = bus.build().slots().stream().mapToInt(slot -> (int) bus.build().part(slot).stat("rows")).sum();
            check(helper, bus.storageRows() == Math.min(sum, BuildStats.MOST_ROWS) && bus.storageRows() > HomeMenu.SHOWN, "rows: " + bus.storageRows() + " of " + sum);
            HomeMenu menu = HomeMenu.create(5, player.getInventory(), bus);
            check(helper, menu.pages() == 2 && menu.rows() == bus.storageRows() && menu.burners() == 3 && menu.canSleep() && menu.canServe() && !menu.canCamp(), "two pages, three burners, a bed and a counter");
            int cupboards = menu.rows() * 9;
            int stove = cupboards + 2 * menu.burners() + 1;
            check(helper, menu.slots.size() == stove + 36, "a slot for everything: " + menu.slots.size());
            ItemStack[] pockets = {new ItemStack(Items.COAL, 7), new ItemStack(Items.BEEF, 9), new ItemStack(Items.STICK, 11)};
            for (int i = 0; i < 3; i++) {
                player.getInventory().setItem(i, pockets[i]);
                menu.quickMoveStack(player, stove + 27 + i);
            }
            Kitchen kitchen = bus.home().kitchen();
            check(helper, player.getInventory().isEmpty() && kitchen.items().getItem(Kitchen.FUEL).getCount() == 7 && kitchen.items().getItem(0).getCount() == 9
                    && bus.bed().getItem(0).is(Items.STICK), "coal to the fire, beef to the stove, and sticks in a cupboard");
            menu.quickMoveStack(player, stove - 1);
            check(helper, player.getInventory().countItem(Items.COAL) == 7 && kitchen.items().getItem(Kitchen.FUEL).isEmpty(), "and back out again");
            check(helper, !menu.getSlot(cupboards + menu.burners()).mayPlace(new ItemStack(Items.BEEF)) && !menu.getSlot(stove - 1).mayPlace(new ItemStack(Items.BEEF)), "what's done, and the fire, take nothing else");
            // On its last page, and with nowhere to be once the cupboards are out.
            int last = bus.storageRows() * 9 - 1;
            bus.bed().setItem(last, new ItemStack(Items.DIAMOND, 2));
            check(helper, menu.getSlot(last).getItem().is(Items.DIAMOND) && !menu.getSlot(last).isActive(), "it's on the second page");
            menu.turnTo(1);
            check(helper, menu.getSlot(last).isActive() && !menu.getSlot(0).isActive(), "which shows when it's turned to");
            check(helper, menu.stillValid(player), "the screen stays");
            bus.setBuild(bus.build().without(PartSlot.CUPBOARDS));
            check(helper, !menu.stillValid(player) && dropped(bus, Items.DIAMOND) == 2 && bus.bed().getItem(0).is(Items.STICK), "less room: what doesn't fit is on the ground, and the screen shuts");
            bus.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = YARD, timeoutTicks = 60, batch = "van_night")
    public static void nightsInAVan(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        ServerPlayer sleeper = join(helper);
        ServerPlayer other = join(helper);
        CustomCar van = home(helper, "camper_van");
        for (ServerPlayer player : new ServerPlayer[] {sleeper, other}) {
            player.setGameMode(GameType.CREATIVE); // (no monsters to worry about)
            player.moveTo(van.bedDoor());
        }
        Runnable done = () -> {
            level.setDayTime(time);
            leave(helper, sleeper, other);
        };
        level.setDayTime(18000);
        helper.runAtTickTime(16, () -> run(helper, done, () -> {
            check(helper, van.beds() == 1, "one bed");
            Assembly.act(sleeper, van, CustomCarActionPayload.USE, PartSlot.BED);
            Assembly.act(other, van, CustomCarActionPayload.USE, PartSlot.BED);
            check(helper, sleeper.isSleeping() && !other.isSleeping(), "one sleeps, and there's no room for another");
            Vec3 door = van.bedDoor();
            check(helper, BlockPos.containing(door.x, van.getY() + 0.1, door.z).equals(sleeper.getRespawnPosition()), "it sets their spawn, by the door");
            check(helper, earned(sleeper, "van_life"), "and it's an advancement");
        }));
        helper.runAtTickTime(20, () -> run(helper, done, () -> {
            Vec3 head = PartPicker.toModel(van, van.bedSpot(0));
            float[][] bed = box(van.layout(), PartSlot.BED, Leaf.Openings.SHUT, piece -> true);
            check(helper, sleeper.position().distanceTo(van.bedSpot(0)) < 0.01 && head.x > bed[0][0] && head.x < bed[1][0] && head.z > bed[0][2] && head.z < bed[1][2] && head.y > bed[0][1] + 2.0,
                    "in it: " + head);
            if (Outside.isInstalled()) { // (with Terrain and Weather there: a blizzard, and one of them's out in it)
                TheOtherMod.under(level, van.blockPosition(), "BLIZZARD", () -> check(helper, TheOtherMod.felt(sleeper) > 14.0F && TheOtherMod.felt(sleeper) > TheOtherMod.felt(other) + 5.0F,
                        "snug in bed: " + TheOtherMod.felt(sleeper) + ", and " + TheOtherMod.felt(other) + " outside"));
            }
            van.setBuild(van.build().without(PartSlot.BED));
        }));
        helper.runAtTickTime(23, () -> run(helper, done, () -> {
            check(helper, !sleeper.isSleeping(), "no bed, no sleep");
            done.run();
            van.discard();
            helper.succeed();
        }));
    }

    /** What's for sale comes out of the cupboards, at the price on the board, and the money goes to whoever's truck it is. */
    @GameTest(template = YARD)
    public static void foodTrucksSell(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        ServerPlayer owner = join(helper);
        ServerPlayer cook = join(helper);
        ServerPlayer buyer = join(helper);
        run(helper, () -> leave(helper, owner, cook, buyer), () -> {
            CustomCar truck = home(helper, "taco_truck");
            truck.setOwner(owner);
            giveKey(cook, truck);
            Home home = truck.home();
            for (ServerPlayer player : new ServerPlayer[] {owner, cook, buyer}) {
                player.setGameMode(GameType.SURVIVAL);
                player.moveTo(home.spots("customer").getFirst());
            }
            ItemStack burger = new ItemStack(ModItems.BURGER.get());
            ItemStack cake = new ItemStack(Items.CAKE);
            truck.bed().setItem(0, burger.copyWithCount(2));
            truck.bed().setItem(9, burger.copyWithCount(1));
            truck.bed().setItem(1, cake.copy());
            truck.bed().setItem(2, new ItemStack(Items.COBBLESTONE, 5));
            check(helper, home.isStaff(owner) && home.isStaff(cook) && !home.isStaff(buyer), "whoever has a key works there");
            check(helper, home.unsold().size() == 2, "two things there to sell: " + home.unsold());
            check(helper, FoodTruckService.price(cook, truck, burger, "8.50").success() && FoodTruckService.price(owner, truck, cake, "12").success(), "priced");
            check(helper, !FoodTruckService.price(buyer, truck, burger, "0.01").success() && !FoodTruckService.price(owner, truck, new ItemStack(Items.COBBLESTONE), "1").success()
                    && !FoodTruckService.price(owner, truck, burger, "lots").success() && !FoodTruckService.price(owner, truck, burger, "-3").success(), "not by just anybody, for anything, at any price");
            check(helper, home.wares().size() == 2 && home.wares().getFirst().price() == 850 && home.wares().getFirst().stock() == 3 && home.unsold().isEmpty(), "on the menu: " + home.wares());

            Purse.give(buyer, 2000); // $20.00 in cash
            check(helper, !buy(buyer, truck, 0, burger, 850).success(), "it's shut");
            check(helper, home.serve(cook, true) && home.isServing() && earned(cook, "order_up"), "open for business");
            check(helper, CounterMenu.create(4, cook, truck).isStaff(), "it's all theirs");
            CounterMenu counter = CounterMenu.create(5, buyer, truck);
            check(helper, !counter.isStaff() && counter.stillValid(buyer) && !counter.clickMenuButton(buyer, CounterMenu.SERVE) && home.isServing(), "a customer can't shut the shop");

            long before = ECO.getBalance(server, owner.getUUID());
            ShopActionResult bought = buy(buyer, truck, 0, burger, 850);
            check(helper, bought.success() && buyer.getInventory().countItem(ModItems.BURGER.get()) == 1, "one burger: " + bought.message().getString());
            helper.assertValueEqual(ECO.getBalance(server, owner.getUUID()), before + 850, "$8.50 to the owner, whoever's serving");
            helper.assertValueEqual(Purse.value(buyer), 1150L, "and that much less in the buyer's pocket");
            check(helper, home.wares().getFirst().stock() == 2 && earned(owner, "first_dollar"), "one less in the cupboards");
            check(helper, !buy(buyer, truck, 0, burger, 800).success() && !buy(buyer, truck, 1, burger, 850).success() && !buy(buyer, truck, 7, burger, 850).success(), "not at the wrong price, or for something else");
            check(helper, !buy(owner, truck, 0, burger, 850).success(), "nobody buys their own dinner");
            check(helper, !buy(buyer, truck, 1, cake, 1200).success() && Purse.value(buyer) == 1150L && truck.bed().countItem(Items.CAKE) == 1, "$11.50 doesn't buy a $12.00 cake");

            // By card.
            ECO.setBalance(server, buyer.getUUID(), 5000, "gametest.setup");
            check(helper, CardService.issue(buyer, "4321").success(), "card issued");
            check(helper, !FoodTruckService.buy(buyer, truck, 1, cake, 1200, Payment.card("1111")).success() && FoodTruckService.buy(buyer, truck, 1, cake, 1200, Payment.card("4321")).success()
                    && ECO.getBalance(server, buyer.getUUID()) == 3800, "a cake, on the card");
            check(helper, home.wares().get(1).stock() == 0 && !buy(buyer, truck, 1, cake, 1200).success(), "sold out");

            // There's only so much room on a counter.
            Item[] more = {ModItems.TACO.get(), ModItems.FRIES.get(), ModItems.DONUT.get(), ModItems.HOT_DOG.get(), Items.APPLE};
            for (int i = 0; i < more.length; i++) {
                check(helper, FoodTruckService.price(owner, truck, new ItemStack(more[i]), "1").success() == i < home.most() - 2, more[i] + " on a counter for " + home.most());
            }
            check(helper, FoodTruckService.price(owner, truck, cake, "").success() && home.wares().size() == home.most() - 1, "and off the menu");
            truck.setBuild(with(truck.build(), "counter_hatch"));
            check(helper, home.wares().size() == 4, "a smaller one has room for less: " + home.wares().size());

            check(helper, home.serve(owner, false) && !counter.stillValid(buyer) && !buy(buyer, truck, 0, burger, 850).success(), "shut");
            truck.discard();
        });
        leave(helper, owner, cook, buyer);
        helper.succeed();
    }

    private static ShopActionResult buy(ServerPlayer buyer, CustomCar truck, int index, ItemStack item, long price) {
        return FoodTruckService.buy(buyer, truck, index, item, price, Payment.cash());
    }

    @GameTest(template = YARD)
    public static void villagersEatOut(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        ServerPlayer owner = join(helper);
        List<Villager> villagers = new ArrayList<>();
        long time = level.getDayTime();
        run(helper, () -> {
            level.setDayTime(time);
            leave(helper, owner);
        }, () -> {
            level.setDayTime(3000);
            CustomCar truck = home(helper, "taco_truck");
            truck.setOwner(owner);
            Home home = truck.home();
            ItemStack taco = new ItemStack(ModItems.TACO.get());
            truck.bed().setItem(0, taco.copyWithCount(5));
            home.price(taco, VillagerCustomers.worth(taco) + 1);
            home.serve(owner, true);
            for (int i = 0; i < 2; i++) {
                Villager villager = EntityType.VILLAGER.create(level);
                villager.moveTo(home.spots("customer").getFirst());
                level.addFreshEntity(villager);
                villagers.add(villager);
            }
            long before = ECO.getBalance(server, owner.getUUID());
            serve(truck, 4);
            check(helper, truck.bed().countItem(taco.getItem()) == 5, "they know what a taco's worth");
            long price = VillagerCustomers.worth(taco);
            home.price(taco, price);
            serve(truck, 1);
            check(helper, truck.bed().countItem(taco.getItem()) == 4 && ECO.getBalance(server, owner.getUUID()) == before + price, "one sold, for $" + price / 100.0);
            serve(truck, 6);
            check(helper, truck.bed().countItem(taco.getItem()) == 3 && ECO.getBalance(server, owner.getUUID()) == before + 2 * price, "one each, and then they're full: " + truck.bed().countItem(taco.getItem()));
            check(helper, earned(owner, "first_dollar"), "and an advancement");
            truck.discard();
            villagers.forEach(Villager::discard);
        });
        level.setDayTime(time);
        leave(helper, owner);
        helper.succeed();
    }

    /** As long as {@code times} customers would take, with nobody hanging about. */
    private static void serve(CustomCar truck, int times) {
        for (int i = 0; i < times; i++) {
            truck.home().customers().hurry();
            truck.home().tick(0.0);
            truck.home().tick(0.0);
        }
    }

    /** The counter and the awning are only out while it's parked. */
    @GameTest(template = YARD, timeoutTicks = 80)
    public static void itPacksUpToDrive(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer friend = join(helper);
        ServerPlayer third = join(helper);
        Runnable done = () -> leave(helper, owner, friend, third);
        CustomCar bus = ready(car(helper, CarType.SCHOOL_BUS_FRAME), with(Examples.home("skoolie").build(), "counter_wood"));
        bus.setPos(bus.position().add(0.0, 0.0, 3.0)); // (or a chair's outside the yard, where the world may stand still)
        Home home = bus.home();
        run(helper, done, () -> {
            check(helper, home.chairs().isEmpty() && home.camp(owner, true) && home.serve(owner, true) && bus.isOwner(owner), "camped, and open, and somebody's");
            check(helper, home.isLit() && earned(owner, "happy_campers") && !home.camp(owner, true), "out already");
            check(helper, home.chairs().size() == 2 && home.chairs().stream().allMatch(helper.getBounds()::contains), "two chairs");
            for (int i = 0; i < 2; i++) {
                (i == 0 ? owner : friend).moveTo(home.chairs().get(i));
                home.sit(i == 0 ? owner : friend, i);
            }
            home.sit(third, 1);
            check(helper, owner.getVehicle() instanceof BenchSeatEntity && friend.getVehicle() instanceof BenchSeatEntity && !third.isPassenger(), "one in each");
            double left = PartPicker.toModel(bus, home.chairs().getFirst()).x;
            double right = PartPicker.toModel(bus, home.spots("customer").getFirst()).x;
            check(helper, left < -bus.frame().width - 6.0F && right > bus.frame().width + 4.0F, "chairs on one side, customers on the other: " + left + " and " + right);
            home.tick(0.02);
            check(helper, home.isCamped() && home.isServing(), "a nudge doesn't matter");
            home.tick(0.3);
            check(helper, !home.isCamped() && !home.isServing() && home.chairs().isEmpty() && !home.isLit(), "off it goes, all packed up");
        });
        helper.runAtTickTime(50, () -> run(helper, done, () -> {
            check(helper, !owner.isPassenger() && !friend.isPassenger(), "and nobody's left sitting on nothing");
            done.run();
            bus.discard();
            helper.succeed();
        }));
    }

    /** What's in it, on the stove and on the menu is saved with it; and the menu goes along when it's an item. */
    @GameTest(template = YARD)
    public static void homesAreKept(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        run(helper, () -> leave(helper, owner), () -> {
            CustomCar truck = home(helper, "taco_truck");
            truck.setOwner(owner);
            truck.bed().setItem(5, new ItemStack(ModItems.TACO.get(), 9));
            truck.home().price(new ItemStack(ModItems.TACO.get()), 600);
            truck.home().kitchen().items().setItem(2, new ItemStack(Items.PORKCHOP, 4));
            truck.home().kitchen().items().setItem(Kitchen.FUEL, new ItemStack(Items.COAL, 1));
            truck.home().mind(true);
            truck.home().serve(owner, true);
            tick(truck, 30);
            int far = truck.home().kitchen().progress(2);
            check(helper, far > 300, "cooking: " + far);
            CustomCar again = car(helper, CarType.HAULER_FRAME);
            again.load(truck.saveWithoutId(new CompoundTag()));
            Home home = again.home();
            check(helper, home.isServing() && home.isMinded() && home.wares().size() == 1 && home.wares().getFirst().price() == 600 && home.wares().getFirst().stock() == 9, "still open, with the same menu: " + home.wares());
            check(helper, home.kitchen().items().getItem(2).getCount() == 4 && home.kitchen().progress(2) == far && home.kitchen().isLit() && again.bed().getItem(5).getCount() == 9, "and dinner's still on: " + home.kitchen().items() + " " + home.kitchen().progress(2) + " after " + far + ", " + home.kitchen().isLit() + ", " + again.bed().getItem(5));
            check(helper, again.menuTag().equals(truck.menuTag()) && !again.menuTag().isEmpty(), "and told to whoever's looking");
            // As an item, it keeps what's on the board, for when there's something in the cupboards again.
            ItemStack stack = truck.toItem();
            CustomCar out = car(helper, CarType.HAULER_FRAME);
            out.setUpFrom(stack);
            check(helper, out.build().equals(truck.build()) && out.home().wares().size() == 1 && out.home().wares().getFirst().price() == 600, "the same truck");
            out.home().takeStock();
            check(helper, out.home().wares().getFirst().stock() == 0 && !out.home().isServing(), "with nothing in it yet, and shut");
            truck.discard();
            again.discard();
            out.discard();
        });
        leave(helper, owner);
        helper.succeed();
    }

    /** Each of the eight can be made, and eaten, and sold; and one of the food trucks sells every one. */
    @GameTest(template = EMPTY)
    public static void foodsCanBeMade(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager().getRecipes();
        var registries = helper.getLevel().registryAccess();
        for (ItemLike food : new ItemLike[] {ModItems.BURGER, ModItems.HOT_DOG, ModItems.TACO, ModItems.PIZZA_SLICE, ModItems.FRIES, ModItems.FISH_AND_CHIPS, ModItems.DONUT, ModItems.COFFEE}) {
            ItemStack stack = new ItemStack(food);
            check(helper, stack.has(DataComponents.FOOD) && Home.isSold(stack) && VillagerCustomers.worth(stack) > 0, stack + " is food");
            check(helper, recipes.stream().anyMatch(recipe -> recipe.value().getResultItem(registries).is(stack.getItem())), stack + " has a recipe");
        }
        check(helper, Home.isSold(new ItemStack(Items.CAKE)) && !Home.isSold(new ItemStack(Items.DIRT)) && !Home.isSold(ItemStack.EMPTY), "cakes count, dirt doesn't");
        helper.succeed();
    }
}
