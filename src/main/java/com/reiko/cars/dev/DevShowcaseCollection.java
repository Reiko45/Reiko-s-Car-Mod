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
import com.reiko.cars.logbook.Logbook.How;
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

/** The storage lift, the key rack and the logbook: ./gradlew runClient -Pshowcase=collection (or collection:lift, rack, book, list, drive). */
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
                player.serverLevel().setDayTime(4000);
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
        at(t + 136, mc -> aim(mc, 1.8, -58.6, 1.0, 1.0, 0.4, 2.2));
        at(t + 150, mc -> shot(mc, "lift_04_controls"));
        at(t + 151, mc -> server(mc, player -> {
            CARS.removeLast().discard();
            lift.press(player); // (it's down before there's another deck on it)
        }));
        at(t + 220, mc -> server(mc, player -> {
            lift.extend();
            lift.extend();
        }));
        at(t + 221, mc -> aim(mc, 0.0, -56.0, -1.0, 7.4, 3.4, 9.4));
        at(t + 240, mc -> {
            shot(mc, "lift_05_three_decks");
            server(mc, player -> lift.press(player));
        });
        at(t + 310, mc -> server(mc, player -> parked(player.serverLevel(), player, CarType.HATCHBACK, 0x2E6F9E, lift.middle().x, lift.middle().y + lift.top(1) + 0.05, lift.middle().z)));
        at(t + 325, mc -> server(mc, player -> lift.press(player)));
        at(t + 380, mc -> shot(mc, "lift_06_stacking"));
        at(t + 400, mc -> server(mc, player -> {
            CarEntity car = custom(player.serverLevel(), CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME), lift.middle().x, lift.middle().z, 0.0F);
            car.moveTo(lift.middle().x, lift.middle().y + lift.top(0) + 0.05, lift.middle().z, 0.0F, 0.0F);
            car.setOwner(player);
            CARS.add(car);
        }));
        at(t + 415, mc -> server(mc, player -> lift.press(player)));
        at(t + 500, mc -> server(mc, player -> parked(player.serverLevel(), player, CarType.PICKUP_TRUCK, 0xE0B13A, lift.middle().x, -60.0, lift.middle().z)));
        at(t + 515, mc -> shot(mc, "lift_07_four_cars"));
        at(t + 516, mc -> aim(mc, 0.0, -54.0, -1.0, 0.6, -4.2, 8.2));
        at(t + 530, mc -> shot(mc, "lift_08_from_below"));
        at(t + 531, mc -> aim(mc, 1.0, -53.0, 1.2, 2.6, 0.8, 3.2));
        at(t + 545, mc -> shot(mc, "lift_09_up_close"));
        return t + 550;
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
        at(t + 46, mc -> server(mc, player -> ((KeyRackBlockEntity) player.serverLevel().getBlockEntity(RACK)).show(player)));
        at(t + 70, mc -> shot(mc, "rack_03_screen"));
        at(t + 71, mc -> {
            mc.setScreen(null);
            mc.options.hideGui = true;
        });
        return t + 75;
    }

    /** A car that's been about a bit. */
    private static void history(CarEntity car, net.minecraft.server.level.ServerPlayer player) {
        CarLog log = car.log();
        log.look();
        car.setPlate("OL BLUE");
        log.drove(player, 480.0);
        log.drove(player, CarLog.MILE * 12.0);
        log.changingHands(How.BOUGHT, 18_500L);
        log.look();
        log.hands(player);
        car.setColor(0x1C6E8C);
        log.look();
        log.drove(player, CarLog.MILE * 95.0);
        log.crashed(0.62, 0.1);
        CarLog.serviced(car, player, Component.literal("Oil change"));
        log.won(player.getGameProfile().getName(), "1:24.31");
        log.drifted(player, 14_250);
        log.burned(61.0);
        log.note(player, "Pulls to the left a bit. New tires before winter!");
        log.ranDry();
        CarLog.serviced(car, player, Component.literal("Four new tires"));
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
        at(t + 1, mc -> aim(mc, 0.0, -58.0, -1.0, 7.4, 3.4, 9.4));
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
}
