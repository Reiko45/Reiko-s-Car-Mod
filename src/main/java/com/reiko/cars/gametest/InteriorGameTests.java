package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CustomCarGameTests.car;
import static com.reiko.cars.gametest.CustomCarGameTests.fit;
import static com.reiko.cars.gametest.CustomCarGameTests.item;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.SewingMenu;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** What's inside a custom car: upholstery sewn and put on, shifters, gauges and what hangs from the mirror. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class InteriorGameTests {
    private static final String EMPTY = "empty";
    private static final Upholstery VELVET = new Upholstery(Fabric.VELVET, Stitch.BUTTONS, 0x123456, 0x654321, 0xFEDCBA);
    private static final Upholstery SUEDE = new Upholstery(Fabric.SUEDE, Stitch.HEXES, 0x202020, 0x303030, 0x40C0D0);

    private InteriorGameTests() {
    }

    private static Build with(Build build, String part) {
        CustomPart added = CustomParts.get(part);
        for (PartSlot slot : PartSlot.of(added.kind())) {
            build = build.with(slot, Fitted.tight(added));
        }
        return build;
    }

    private static void hold(ServerPlayer player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    /** Every shifter, set of gauges, mirror hanger and roll cage goes in every car (and none in a motorcycle but its own guards), once what holds it is there. */
    @GameTest(template = EMPTY)
    public static void everyCarTakesAnyOfThem(GameTestHelper helper) {
        List<PartKind> kinds = List.of(PartKind.SHIFTER, PartKind.GAUGES, PartKind.CHARM);
        int tried = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            for (CustomPart part : CustomParts.ALL) {
                if (!kinds.contains(part.kind())) {
                    continue;
                }
                PartSlot slot = PartSlot.of(part.kind()).getFirst();
                if (frame.bike || frame.farm) { // (a tractor takes a shifter's knob, and that's all)
                    check(helper, !frame.takes(slot, part) || frame.farm && part.kind() == PartKind.SHIFTER, "no " + part.id() + " on a " + type.id());
                    continue;
                }
                Build whole = with(Examples.of(type), "windshield_clear").without(slot);
                check(helper, frame.takes(slot, part) && Assembly.refusal(frame, whole, slot, part) == null, part.id() + " goes in a " + type.id());
                check(helper, Assembly.refusal(frame, whole.without(slot == PartSlot.SHIFTER ? PartSlot.TRANSMISSION : slot == PartSlot.GAUGES ? PartSlot.DASHBOARD : PartSlot.WINDSHIELD),
                        slot, part) != null, part.id() + " needs something to go on in a " + type.id());
                tried++;
            }
        }
        check(helper, tried > 400, tried + " tried");
        helper.succeed();
    }

    /** What goes on the mirror or the windshield's pillar needs one, and a shifter on the column needs the wheel that's on it. */
    @GameTest(template = EMPTY)
    public static void hangersNeedAMirror(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, CarType.SPORT_FRAME);
            FrameKind frame = FrameKind.of(CarType.SPORT_FRAME);
            Build low = with(with(Examples.of(CarType.SPORT_FRAME).without(PartSlot.ROOF).without(PartSlot.DOOR_HINGES).without(PartSlot.CHARM).without(PartSlot.GAUGES), "roof_open"), "windshield_low");
            for (String id : List.of("charm_dice", "gauges_pillar")) {
                CustomPart part = CustomParts.get(id);
                PartSlot slot = PartSlot.of(part.kind()).getFirst();
                check(helper, Assembly.refusal(frame, low, slot, part) != null, "a low windshield has nowhere for " + id);
                Build tall = with(low, "windshield_clear");
                check(helper, Assembly.refusal(frame, tall, slot, part) == null, "a whole one has, for " + id);
                car.setBuild(with(tall, id));
                check(helper, Assembly.stuck(frame, car.build(), PartSlot.WINDSHIELD) != null, "and it stays on while there's a " + id);
            }
            CustomPart column = CustomParts.get("shifter_column");
            Build bare = with(low, "windshield_clear").without(PartSlot.SHIFTER).without(PartSlot.STEERING_WHEEL);
            check(helper, Assembly.refusal(frame, bare, PartSlot.SHIFTER, column) != null, "no wheel, nowhere for a shifter on its column");
            check(helper, Assembly.refusal(frame, bare, PartSlot.SHIFTER, CustomParts.get("shifter_lever")) == null, "one on the floor doesn't mind");
            car.setBuild(with(with(bare, "wheel_sport"), "shifter_column"));
            check(helper, Assembly.stuck(frame, car.build(), PartSlot.STEERING_WHEEL) != null, "the wheel stays on while it's there");
            // By hand, from one end to the other.
            player.setGameMode(GameType.SURVIVAL);
            car.setBuild(bare);
            fit(helper, player, car, PartSlot.STEERING_WHEEL, item("wheel_sport"));
            fit(helper, player, car, PartSlot.SHIFTER, item("shifter_column"));
            fit(helper, player, car, PartSlot.GAUGES, item("gauges_nixie"));
            fit(helper, player, car, PartSlot.CHARM, item("charm_bee"));
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's sewn takes what it says, all of it or nothing; and there have to be things of every sort it takes. */
    @GameTest(template = EMPTY)
    public static void sewingTakesFabricAndThread(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            BlockPos at = new BlockPos(1, 2, 1);
            helper.setBlock(at, ModBlocks.SEWING_MACHINE.get());
            BlockPos pos = helper.absolutePos(at);
            player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 1.5);
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            SewingMenu menu = new SewingMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), pos));
            for (Fabric fabric : Fabric.ALL) {
                for (var material : fabric.materials()) {
                    check(helper, material.getItems().length > 0 && !material.getItems()[0].is(Items.BARRIER), fabric.id() + " is made of something there is");
                }
                check(helper, !menu.canSew(fabric, 1), "no " + fabric.id() + " out of nothing");
            }
            player.getInventory().add(new ItemStack(Items.WHITE_WOOL, 2));
            player.getInventory().add(new ItemStack(Items.RED_WOOL, 2));
            player.getInventory().add(new ItemStack(Items.STRING, 2));
            check(helper, !menu.sew(VELVET, SewingMenu.MANY) && player.getInventory().countItem(Items.STRING) == 2, "not enough for eight, so none's used");
            check(helper, !menu.sew(VELVET, 3) && !menu.sew(VELVET, 0) && !menu.sew(VELVET, -1), "one or eight, and nothing else");
            check(helper, menu.sew(VELVET, 1), "a roll, out of wool of two colors");
            check(helper, player.getInventory().countItem(Items.WHITE_WOOL) + player.getInventory().countItem(Items.RED_WOOL) == 1 && player.getInventory().countItem(Items.STRING) == 1,
                    "for three wool and a string");
            ItemStack roll = player.getInventory().items.stream().filter(stack -> stack.is(ModItems.UPHOLSTERY.get())).findFirst().orElse(ItemStack.EMPTY);
            check(helper, roll.getCount() == 1 && UpholsteryItem.of(roll).equals(VELVET), "just as it was made up");
            check(helper, !menu.sew(VELVET, 1), "there isn't another in what's left");
            player.setPos(pos.getX() + 40.0, pos.getY(), pos.getZ());
            player.getInventory().add(new ItemStack(Items.WHITE_WOOL, 64));
            check(helper, !menu.sew(VELVET, 1), "nor from across the street");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A roll to a part, none for one that's in it already, and as far as they go when it's the whole inside. */
    @GameTest(template = EMPTY)
    public static void coversGoOnByTheRoll(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = car(helper, CarType.MIDSIZE_FRAME);
            car.setBuild(with(with(Examples.of(CarType.MIDSIZE_FRAME), "seat_rally"), "cage_show"));
            player.setPos(car.position());
            hold(player, UpholsteryItem.roll(VELVET, 3));
            Assembly.act(player, car, CustomCarActionPayload.COVER, PartSlot.SEATS);
            check(helper, VELVET.equals(car.build().get(PartSlot.SEATS).cover()) && player.getMainHandItem().getCount() == 2, "the seats, for one roll");
            check(helper, earned(player, "fresh_threads") && !earned(player, "matching_set"), "that's an advancement");
            Assembly.act(player, car, CustomCarActionPayload.COVER, PartSlot.SEATS);
            check(helper, player.getMainHandItem().getCount() == 2, "they've got it on");
            Assembly.act(player, car, CustomCarActionPayload.COVER, PartSlot.ENGINE);
            check(helper, player.getMainHandItem().getCount() == 2 && car.build().get(PartSlot.ENGINE).cover() == null, "nobody upholsters an engine");
            int left = Assembly.toCover(car.build(), VELVET).size();
            check(helper, left == Assembly.covered(car.build()).size() - 1 && left >= 6, left + " to go: doors, dashboard, wheel and the cage's padding");
            Assembly.act(player, car, CustomCarActionPayload.COVER_ALL, null);
            check(helper, player.getMainHandItem().isEmpty() && Assembly.toCover(car.build(), VELVET).size() == left - 2, "as far as two rolls go");
            hold(player, UpholsteryItem.roll(VELVET, 16));
            Assembly.act(player, car, CustomCarActionPayload.COVER_ALL, null);
            check(helper, player.getMainHandItem().getCount() == 16 - (left - 2) && Assembly.toCover(car.build(), VELVET).isEmpty(), "and the rest");
            check(helper, earned(player, "matching_set"), "so it all matches");
            // Dye goes on what's sewn, not on the paint; and a roll of something else goes over the top.
            hold(player, new ItemStack(Items.LIME_DYE, 2));
            Assembly.act(player, car, CustomCarActionPayload.PAINT, PartSlot.SEATS);
            Upholstery dyed = car.build().get(PartSlot.SEATS).cover();
            check(helper, dyed != null && dyed.main() != VELVET.main() && dyed.insert() == VELVET.insert() && dyed.fabric() == Fabric.VELVET && player.getMainHandItem().getCount() == 1,
                    "dyed: " + dyed);
            hold(player, UpholsteryItem.roll(SUEDE, 1));
            Assembly.act(player, car, CustomCarActionPayload.COVER, PartSlot.SEATS);
            check(helper, SUEDE.equals(car.build().get(PartSlot.SEATS).cover()), "over the top");
            // Grimy old seats are as good as new under it.
            car.setBuild(car.build().with(PartSlot.SEATS, new Fitted(CustomParts.get("seat_cloth"), com.reiko.cars.custom.Grade.STOCK, 4, Fitted.PRIMER, 3)));
            hold(player, UpholsteryItem.roll(SUEDE, 1));
            Assembly.act(player, car, CustomCarActionPayload.COVER, PartSlot.SEATS);
            check(helper, car.build().get(PartSlot.SEATS).rust() == Rust.CLEAN, "clean under it");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A cover stays on: saved, sent, with the part in hand and back; and what was saved before there were any still loads. */
    @GameTest(template = EMPTY)
    public static void coversStayOn(GameTestHelper helper) {
        CustomCar car = car(helper, CarType.CRUISER_FRAME);
        Build build = with(Examples.of(CarType.CRUISER_FRAME), "seat_captain");
        build = build.with(PartSlot.SEATS, build.get(PartSlot.SEATS).withCover(VELVET)).with(PartSlot.DASHBOARD, build.get(PartSlot.DASHBOARD).withCover(SUEDE));
        car.setBuild(build);
        CompoundTag saved = new CompoundTag();
        car.saveWithoutId(saved);
        CustomCar loaded = car(helper, CarType.CRUISER_FRAME);
        loaded.load(saved);
        check(helper, loaded.build().equals(build) && VELVET.equals(loaded.build().get(PartSlot.SEATS).cover()), "saved and loaded");
        ByteBuf buffer = Unpooled.buffer();
        Build.STREAM_CODEC.encode(buffer, build);
        check(helper, Build.STREAM_CODEC.decode(buffer).equals(build) && !buffer.isReadable(), "sent, to the last byte");
        ItemStack seats = CustomPartItem.stack(build.get(PartSlot.SEATS));
        check(helper, VELVET.equals(CustomPartItem.fitted(seats, 0).cover()), "in hand");
        check(helper, !ItemStack.isSameItemSameComponents(seats, item("seat_captain")), "so they don't stack with new ones");
        // The one it comes in isn't kept, and neither is one on something that takes none.
        CustomPart captain = CustomParts.get("seat_captain");
        check(helper, Fitted.tight(captain).withCover(captain.cover()).equals(Fitted.tight(captain)), "its own is no cover at all");
        check(helper, Fitted.tight(CustomParts.get("engine_v8")).withCover(VELVET).cover() == null, "an engine has none");
        JsonObject old = new JsonObject();
        JsonObject seat = new JsonObject();
        seat.addProperty("part", "seat_cloth");
        seat.addProperty("bolts", 4);
        old.add("seats", seat);
        Build before = Build.CODEC.parse(JsonOps.INSTANCE, old).getOrThrow();
        check(helper, before.has(PartSlot.SEATS) && before.get(PartSlot.SEATS).cover() == null, "one from before there were any");
        car.discard();
        loaded.discard();
        helper.succeed();
    }

    /** Painting the whole car leaves its cage and what's on its mirror alone. (A motorcycle's guards are outside.) */
    @GameTest(template = EMPTY)
    public static void paintStaysOutside(GameTestHelper helper) {
        Build build = with(with(with(Examples.of(CarType.MIDSIZE_FRAME), "windshield_clear"), "cage_full"), "charm_dice");
        Build red = build.recolored(0xFF0000);
        check(helper, red.get(PartSlot.CHARM).color() == build.get(PartSlot.CHARM).color(), "the dice are as they were");
        check(helper, red.get(PartSlot.ROLL_CAGE).color() == build.get(PartSlot.ROLL_CAGE).color(), "and so's the cage");
        check(helper, red.get(PartSlot.HOOD).color() != build.get(PartSlot.HOOD).color(), "the hood isn't");
        helper.succeed();
    }

    /** A short throw is quicker from one gear to the next than a long one; nothing's quicker than a sequential box. */
    @GameTest(template = EMPTY)
    public static void shortShiftersAreQuicker(GameTestHelper helper) {
        int lever = ticksToShift(false, false);
        int quick = ticksToShift(false, true);
        int sequential = ticksToShift(true, true);
        check(helper, quick < lever && sequential <= quick, "ticks out of gear: " + lever + ", " + quick + " with a short throw, " + sequential + " sequential");
        CustomCar car = car(helper, CarType.MIDSIZE_FRAME);
        car.setBuild(with(Examples.of(CarType.MIDSIZE_FRAME), "shifter_lever"));
        check(helper, !car.stats().quick, "a plain lever isn't quick");
        car.setBuild(with(Examples.of(CarType.MIDSIZE_FRAME), "shifter_short"));
        check(helper, car.stats().quick, "a short one is");
        car.discard();
        helper.succeed();
    }

    /** How long a box is out of gear for each shift. */
    private static int ticksToShift(boolean sequential, boolean quick) {
        Gearbox box = new Gearbox();
        box.fit(5, sequential, 0.0, quick);
        box.use(Gearbox.Mode.STICK, 0.6, 1.2);
        Gearbox.Car car = new Gearbox.Car(0.0126, 0.04, 0.9, 1.0, 1.3, 2.1, 0.12, 1.0, revs -> 1.0);
        Gearbox.Feet gas = new Gearbox.Feet(true, false, false, false);
        for (int i = 0; i < 20; i++) {
            box.drive(0.6, gas, car, true);
        }
        box.shift(true, 0.6, 1.2, 1.0);
        int ticks = 0;
        while (ticks < 40 && !box.isJoined()) {
            box.drive(0.6, gas, car, true);
            ticks++;
        }
        return ticks;
    }

    /** What can be covered has a picture of where its cloth is, for every shape it comes in; what can't hasn't one. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void coveredPartsShowIt(GameTestHelper helper) {
        java.util.Set<String> missing = new java.util.TreeSet<>();
        for (CustomPart part : CustomParts.ALL) {
            if (!part.isCovered()) {
                continue;
            }
            for (CarType type : CarType.values()) {
                if (!type.isCustom()) {
                    continue;
                }
                FrameKind frame = FrameKind.of(type);
                com.reiko.cars.custom.Layout layout = com.reiko.cars.custom.Layout.of(frame, Examples.of(type));
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (frame.takes(slot, part)) {
                        // (Seats somebody's made have theirs worked out by the game, and not in a file.)
                        layout.pieces(slot, part).stream().filter(piece -> !piece.mesh.isUpholstered()).map(piece -> piece.mesh.part + "/" + piece.mesh.model).filter(name -> InteriorGameTests.class.getResource("/assets/reikocars/custom/" + name + ".cover.png") == null)
                                .forEach(missing::add);
                    }
                }
            }
        }
        check(helper, missing.isEmpty(), "nothing to cover on: " + missing);
        helper.succeed();
    }
}
