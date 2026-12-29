package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.keyrack.KeyRackBlock;
import com.reiko.cars.keyrack.KeyRackBlockEntity;
import com.reiko.cars.lift.StorageLiftBlockEntity;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.logbook.Logbook.How;
import com.reiko.cars.logbook.Logbook.Kind;
import com.reiko.cars.logbook.LogbookItem;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The storage lift, the key rack and the logbook: ./gradlew runClient -Pshowcase=collection (or collection:lift, rack, book, list, drive, on, hero). */
final class DevShowcaseCollection {
    private static final BlockPos RACK = new BlockPos(4, -59, -5);
    private static final List<CarEntity> CARS = new ArrayList<>();
    private static StorageLiftBlockEntity lift;

    private DevShowcaseCollection() {
    }

    static void script() {
        String mode = DevShowcase.MODE;
        List<String> only = mode.contains(":") ? List.of(mode.substring(mode.indexOf(':') + 1).split(",")) : List.of("lift", "rack", "book", "list", "drive");
        at(10, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4000 + 74 * 24_000L);
                player.getInventory().clearContent();
                garage(player.serverLevel());
            });
        });
        int t = 20;
        for (String what : only) {
            t = switch (what) {
                case "lift" -> lift(t);
                case "rack" -> rack(t);
                case "book" -> book(t);
                case "list" -> list(t);
                case "drive" -> drive(t);
                case "on" -> on(t);
                case "hero" -> hero(t);
                default -> t;
            };
        }
        at(t + 5, Minecraft::stop);
    }

    /** A brick garage, open to the south, with room for a lift and a row of cars. */
    private static void garage(ServerLevel level) {
        for (int x = -14; x <= 14; x++) {
            for (int z = -6; z <= 10; z++) {
                Block floor = (x + z) % 2 == 0 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.SMOOTH_STONE;
                level.setBlock(new BlockPos(x, -61, z), floor.defaultBlockState(), 2);
            }
            for (int y = 0; y < 13; y++) {
                level.setBlock(new BlockPos(x, -60 + y, -6), (y % 4 == 3 ? Blocks.SMOOTH_STONE : Blocks.BRICKS).defaultBlockState(), 2);
            }
        }
    }

    private static CarEntity parked(ServerLevel level, net.minecraft.server.level.ServerPlayer owner, CarType type, int color, double x, double y, double z) {
        CarEntity car = ModEntities.car(type).create(level);
        car.moveTo(x, y, z, 0.0F, 0.0F);
        car.setFuel(car.tankCapacity() * 0.7);
        car.setColor(color);
        car.setOwner(owner);
        car.setLockCode(CarKeys.newCode());
        level.addFreshEntity(car);
        CARS.add(car);
        return car;
    }

    /** Going up with one car on each deck, and a fourth underneath. */
    private static int lift(int t) {
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            BlockPos main = new BlockPos(2, -60, -4);
            ModBlocks.STORAGE_LIFT.get().putUp(level, main, Direction.SOUTH);
            lift = (StorageLiftBlockEntity) level.getBlockEntity(main);
        }));
        at(t + 5, mc -> aim(mc, 0.0, -58.8, -1.0, 5.4, 2.4, 6.4));
        at(t + 30, mc -> shot(mc, "lift_01_empty"));
        at(t + 31, mc -> server(mc, player -> parked(player.serverLevel(), player, CarType.SPORTS_CAR, 0xC22B2B, lift.middle().x, lift.middle().y + lift.top(0) + 0.05, lift.middle().z)));
        at(t + 45, mc -> server(mc, player -> lift.press(player)));
        at(t + 80, mc -> shot(mc, "lift_02_going_up"));
        at(t + 120, mc -> server(mc, player -> parked(player.serverLevel(), player, CarType.HATCHBACK, 0x2E6F9E, lift.middle().x, -60.0, lift.middle().z)));
        at(t + 135, mc -> shot(mc, "lift_03_two_cars"));
        at(t + 136, mc -> aim(mc, 2.6, -58.7, -3.5, 1.9, 0.5, 1.3));
        at(t + 150, mc -> shot(mc, "lift_04_controls"));
        at(t + 151, mc -> server(mc, player -> {
            CARS.forEach(CarEntity::discard);
            CARS.clear();
            lift.press(player);
        }));
        at(t + 225, mc -> server(mc, player -> {
            lift.extend(player);
            lift.extend(player);
        }));
        at(t + 226, mc -> aim(mc, 0.4, -55.6, -1.0, 4.2, 1.6, 13.0));
        at(t + 235, mc -> server(mc, player -> parked(player.serverLevel(), player, CarType.SPORTS_CAR, 0xC22B2B, lift.middle().x, lift.middle().y + lift.top(2) + 0.05, lift.middle().z)));
        at(t + 250, mc -> server(mc, player -> lift.press(player)));
        at(t + 330, mc -> shot(mc, "lift_05_three_decks"));
        at(t + 460, mc -> server(mc, player -> {
            CarEntity car = custom(player.serverLevel(), CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME), lift.middle().x, lift.middle().z, 0.0F);
            car.moveTo(lift.middle().x, lift.middle().y + lift.top(1) + 0.05, lift.middle().z, 0.0F, 0.0F);
            car.setOwner(player);
            CARS.add(car);
        }));
        at(t + 475, mc -> server(mc, player -> lift.press(player)));
        at(t + 540, mc -> shot(mc, "lift_06_stacking"));
        at(t + 620, mc -> server(mc, player -> parked(player.serverLevel(), player, CarType.HATCHBACK, 0x2E6F9E, lift.middle().x, lift.middle().y + lift.top(0) + 0.05, lift.middle().z)));
        at(t + 635, mc -> server(mc, player -> lift.press(player)));
        at(t + 710, mc -> server(mc, player -> parked(player.serverLevel(), player, CarType.PICKUP_TRUCK, 0xE0B13A, lift.middle().x, -60.0, lift.middle().z)));
        at(t + 725, mc -> shot(mc, "lift_07_four_cars"));
        at(t + 726, mc -> aim(mc, 0.5, -54.5, -1.0, -2.8, 1.2, 11.4));
        at(t + 740, mc -> shot(mc, "lift_08_stack"));
        at(t + 741, mc -> aim(mc, 0.6, -52.4, 0.2, 3.4, 1.8, 4.6));
        at(t + 755, mc -> shot(mc, "lift_09_up_close"));
        return t + 756;
    }

    private static void hang(ServerLevel level, net.minecraft.server.level.ServerPlayer player) {
        level.setBlock(RACK, ModBlocks.KEY_RACK.get().defaultBlockState().setValue(KeyRackBlock.FACING, Direction.SOUTH), 3);
        KeyRackBlockEntity rack = (KeyRackBlockEntity) level.getBlockEntity(RACK);
        rack.setOwner(player);
        int hook = 0;
        for (CarEntity car : CARS) {
            rack.hang(player, CarKeys.keyFor(car), hook);
            hook = (hook + 5) % 12;
        }
    }

    /** Five more cars, for something to fill a list with. */
    private static void more(ServerLevel level, net.minecraft.server.level.ServerPlayer player) {
        CarType[] types = {CarType.SEDAN, CarType.CONVERTIBLE, CarType.TAXI, CarType.HEAVY_PICKUP, CarType.SPORTS_CAR};
        int[] colors = {0x6B7178, 0x2F8F5B, 0xE8B92E, 0x1F2A44, 0x7A3FA0};
        for (int i = 0; i < types.length; i++) {
            parked(level, player, types[i], colors[i], -11.5 + i * 3.4 + (i > 2 ? 9.0 : 0.0) - (i > 2 ? 3.0 : 0.0), -60.0, 6.0);
        }
    }

    private static int rack(int t) {
        at(t, mc -> server(mc, player -> {
            more(player.serverLevel(), player);
            hang(player.serverLevel(), player);
        }));
        at(t + 5, mc -> aim(mc, 4.5, -58.5, -4.9, 0.5, 0.15, 1.3));
        at(t + 25, mc -> shot(mc, "rack_01_keys"));
        at(t + 26, mc -> {
            mc.options.hideGui = false;
            aim(mc, 4.3, -58.28, -4.9, 0.0, 0.1, 1.5);
        });
        at(t + 45, mc -> shot(mc, "rack_02_label"));
        at(t + 60, mc -> server(mc, player -> ((KeyRackBlockEntity) player.serverLevel().getBlockEntity(RACK)).show(player)));
        at(t + 80, mc -> shot(mc, "rack_03_screen"));
        at(t + 81, mc -> {
            mc.setScreen(null);
            mc.options.hideGui = true;
        });
        return t + 85;
    }

    /** A car that's been about a bit, and was somebody else's first. */
    private static void history(CarEntity car, net.minecraft.server.level.ServerPlayer player) {
        CarLog log = car.log();
        log.look();
        double miles = CarLog.MILE;
        String me = player.getGameProfile().getName();
        java.util.UUID sam = java.util.UUID.nameUUIDFromBytes(new byte[] {7});
        log.setBook(new Logbook(miles * 1_204.3, new Logbook.Totals(1.52F, miles * 38.6, 14_250, 2, 0.94F, 3, 1, 260.0),
                List.of(new Logbook.Owner(sam, "Sam", 12L, 0.0, How.NEW, -1L), new Logbook.Owner(player.getUUID(), me, 61L, miles * 812.4, How.BOUGHT, 1_850_000L)),
                List.of(new Logbook.Driver("Sam", miles * 797.0), new Logbook.Driver("Alex", miles * 46.1), new Logbook.Driver(me, miles * 361.2)),
                List.of(new Logbook.Line(12L, 0.0, Kind.NEW, Component.empty(), "Sam", -1.0),
                        new Logbook.Line(19L, miles * 100.0, Kind.MILES, Component.empty(), "Sam", miles * 100.0),
                        new Logbook.Line(33L, miles * 402.7, Kind.SERVICE, Component.literal("Oil change"), "Sam", -1.0),
                        new Logbook.Line(48L, miles * 655.0, Kind.CRASH, Component.translatable("log.reikocars.crash.front"), "Alex", 0.94),
                        new Logbook.Line(61L, miles * 812.4, Kind.BOUGHT, Component.literal(me), "Sam", 1_850_000.0))));
        car.setPlate("OL BLUE");
        log.look();
        log.hands(player);
        car.setColor(0x1C6E8C);
        log.look();
        CarLog.serviced(car, player, Component.literal("Four new tires"));
        log.won(me, "1:24.31");
        log.note(player, "Pulls to the left a bit. New tires before winter!");
    }

    private static int book(int t) {
        CarEntity[] car = new CarEntity[1];
        at(t, mc -> server(mc, player -> {
            if (CARS.isEmpty()) {
                more(player.serverLevel(), player);
            }
            car[0] = CARS.getFirst();
            history(car[0], player);
        }));
        at(t + 10, mc -> server(mc, player -> LogbookItem.show(player, car[0])));
        at(t + 30, mc -> shot(mc, "book_01_history"));
        at(t + 31, mc -> tab(mc, 1));
        at(t + 45, mc -> shot(mc, "book_02_owners"));
        at(t + 46, mc -> tab(mc, 2));
        at(t + 60, mc -> shot(mc, "book_03_drivers"));
        at(t + 61, mc -> mc.setScreen(null));
        return t + 65;
    }

    private static void tab(Minecraft minecraft, int index) {
        if (minecraft.screen != null && minecraft.screen.children().get(index) instanceof net.minecraft.client.gui.components.AbstractWidget button) {
            minecraft.screen.mouseClicked(button.getX() + 3, button.getY() + 3, 0);
        }
    }

    private static int list(int t) {
        at(t, mc -> server(mc, player -> {
            if (CARS.size() < 5) {
                more(player.serverLevel(), player);
            }
            LogbookItem.showAll(player);
        }));
        at(t + 20, mc -> shot(mc, "list_01_all"));
        at(t + 21, mc -> mc.setScreen(null));
        at(t + 22, mc -> server(mc, player -> {
            player.getInventory().add(new ItemStack(ModItems.STORAGE_LIFT.get()));
            player.getInventory().add(new ItemStack(ModItems.KEY_RACK.get()));
            player.getInventory().add(new ItemStack(ModItems.LOGBOOK.get()));
            player.getInventory().add(CarKeys.keyFor(CARS.getFirst()));
            player.getInventory().add(CARS.getFirst().toItem());
        }));
        at(t + 25, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 40, mc -> shot(mc, "list_02_icons"));
        at(t + 41, mc -> mc.setScreen(null));
        return t + 45;
    }

    /** What's next to the speed. */
    private static int drive(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                CarEntity car = parked(player.serverLevel(), player, CarType.CONVERTIBLE, 0xD9D4C5, 0.0, -60.0, 40.0);
                history(car, player);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                player.startRiding(car, true);
            });
        });
        at(t + 10, mc -> press(mc, mc.options.keyUp, true));
        at(t + 60, mc -> shot(mc, "drive_01_odometer"));
        at(t + 61, mc -> press(mc, mc.options.keyUp, false));
        return t + 62;
    }

    /** Driving on and off one by hand, with the way it went in the log. */
    private static int on(int t) {
        at(t, mc -> server(mc, player -> {
            BlockPos main = new BlockPos(2, -60, -4);
            ModBlocks.STORAGE_LIFT.get().putUp(player.serverLevel(), main, Direction.SOUTH);
            lift = (StorageLiftBlockEntity) player.serverLevel().getBlockEntity(main);
        }));
        at(t + 25, mc -> server(mc, player -> {
            CarEntity car = ModEntities.car(CarType.SEDAN).create(player.serverLevel());
            car.moveTo(lift.middle().x, -60.0, 7.0, 180.0F, 0.0F);
            car.setFuel(car.tankCapacity() * 0.7);
            car.setColor(0x2E6F9E);
            car.setOwner(player);
            player.serverLevel().addFreshEntity(car);
            CARS.add(car);
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.startRiding(car, true);
        }));
        at(t + 35, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(t + 45, mc -> press(mc, mc.options.keyUp, true));
        at(t + 81, mc -> {
            press(mc, mc.options.keyUp, false);
            press(mc, mc.options.keyJump, true);
        });
        at(t + 98, mc -> press(mc, mc.options.keyJump, false));
        for (int i = 45; i <= 330; i += 3) {
            int when = i;
            at(t + i, mc -> {
                if (mc.player.getVehicle() instanceof CarEntity car) {
                    com.reiko.cars.ReikoCars.LOGGER.info("On the lift: {} at {} {} {}, deck top {}", when, String.format("%.2f", car.getX()), String.format("%.3f", car.getY() + 60.0), String.format("%.2f", car.getZ()),
                            String.format("%.3f", lift.top(0)));
                }
            });
        }
        at(t + 99, mc -> shot(mc, "on_01_parked"));
        at(t + 100, mc -> server(mc, player -> lift.press(player)));
        at(t + 101, mc -> press(mc, mc.options.keyShift, true));
        at(t + 105, mc -> press(mc, mc.options.keyShift, false));
        at(t + 110, mc -> server(mc, player -> com.reiko.cars.ReikoCars.LOGGER.info("On the lift: out at {}, {}", player.position(), player.getVehicle())));
        at(t + 111, mc -> server(mc, player -> lift.press(player)));
        at(t + 200, mc -> shot(mc, "on_02_up"));
        at(t + 201, mc -> com.reiko.cars.ReikoCars.LOGGER.info("On the lift: the player's at {}, the car at {}, stored {}", mc.player.position(), CARS.getLast().position(), CARS.getLast().isStored()));
        at(t + 202, mc -> server(mc, player -> {
            player.teleportTo(4.5, -60.0, 4.5); // (it doesn't come down on anybody)
            lift.press(player);
        }));
        at(t + 280, mc -> server(mc, player -> player.startRiding(CARS.getLast(), true)));
        at(t + 290, mc -> press(mc, mc.options.keyDown, true));
        at(t + 330, mc -> {
            press(mc, mc.options.keyDown, false);
            com.reiko.cars.ReikoCars.LOGGER.info("On the lift: backed off to {}", mc.player.getVehicle() == null ? null : mc.player.getVehicle().position());
            shot(mc, "on_03_off");
        });
        return t + 332;
    }

    /** A garage to be proud of: two lifts, four cars, and their keys on the wall. */
    private static int hero(int t) {
        at(t, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -14; x <= 14; x++) {
                for (int y = 0; y < 13; y++) {
                    Block wall = y == 0 || y > 7 ? Blocks.POLISHED_DEEPSLATE : y == 1 ? Blocks.ORANGE_CONCRETE : Blocks.WHITE_CONCRETE;
                    level.setBlock(new BlockPos(x, -60 + y, -6), (y > 7 && y != 8 ? Blocks.AIR : wall).defaultBlockState(), 2);
                }
                for (int z = -6; z <= 10; z++) {
                    level.setBlock(new BlockPos(x, -61, z), (x == 0 || x == -8 || x == 8 ? Blocks.YELLOW_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE).defaultBlockState(), 2);
                }
            }
            CarType[] up = {CarType.MUSCLE_CAR, CarType.CONVERTIBLE};
            int[] colors = {0xE07A1F, 0xB8322A};
            for (int side = 0; side < 2; side++) {
                BlockPos main = new BlockPos(side == 0 ? -2 : 6, -60, -4);
                ModBlocks.STORAGE_LIFT.get().putUp(level, main, Direction.SOUTH);
                StorageLiftBlockEntity one = (StorageLiftBlockEntity) level.getBlockEntity(main);
                CarEntity car = parked(level, player, up[side], colors[side], one.middle().x, one.middle().y + one.top(0) + 0.05, one.middle().z);
                lift = side == 0 ? one : lift;
                level.getServer().tell(new net.minecraft.server.TickTask(level.getServer().getTickCount() + 12, () -> one.press(player)));
                car.setLivery(new com.reiko.cars.tuning.Livery(0, side == 0 ? 1 + net.minecraft.world.item.DyeColor.BLACK.getId() : 0));
            }
        }));
        at(t + 100, mc -> server(mc, player -> {
            parked(player.serverLevel(), player, CarType.SPORTS_CAR, 0x2355B0, -3.5, -60.0, -0.4);
            CarEntity car = custom(player.serverLevel(), CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME), 4.5, -0.4, 0.0F);
            car.setOwner(player);
            car.setLockCode(CarKeys.newCode());
            CARS.add(car);
            BlockPos at = new BlockPos(0, -59, -5);
            player.serverLevel().setBlock(at, ModBlocks.KEY_RACK.get().defaultBlockState().setValue(KeyRackBlock.FACING, Direction.SOUTH), 3);
            KeyRackBlockEntity rack = (KeyRackBlockEntity) player.serverLevel().getBlockEntity(at);
            rack.setOwner(player);
            for (int i = 0; i < CARS.size(); i++) {
                rack.hang(player, CarKeys.keyFor(CARS.get(i)), i * 7 % 12);
            }
        }));
        at(t + 101, mc -> aim(mc, 0.5, -57.4, -2.0, 0.7, 0.9, 8.6));
        at(t + 120, mc -> shot(mc, "hero_01"));
        at(t + 121, mc -> aim(mc, 0.2, -57.6, -2.4, -3.6, 0.7, 6.4));
        at(t + 135, mc -> shot(mc, "hero_02"));
        return t + 136;
    }
}
