package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.Samples;
import com.reiko.cars.sheet.SheetMetal;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Panels shaped by hand: ./gradlew runClient -Pshowcase=sheets (or sheets:shapes, close, bench). */
final class SheetShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private SheetShowcase() {
    }

    private record One(CarType type, PanelShape hood, PanelShape fenders, int color) {
        Build build() {
            Build build = Examples.of(type);
            return build.with(PartSlot.HOOD, panel(hood, color)).with(PartSlot.FENDERS, panel(fenders, color));
        }
    }

    static Fitted panel(PanelShape shape, int color) {
        return Fitted.tight(CustomParts.get(shape.panel.part)).withShape(shape).withColor(color);
    }

    private static void floor(ServerLevel level) {
        level.setDayTime(5000);
        for (int x = -24; x <= 24; x++) {
            for (int z = -9; z <= 9; z++) {
                level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
            }
        }
    }

    private static int row(int t, List<One> cars, double apart) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                floor(player.serverLevel());
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int i = 0; i < cars.size(); i++) {
                    One one = cars.get(i);
                    CustomCar car = custom(player.serverLevel(), one.type, one.build(), (i - (cars.size() - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setColor(one.color);
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static final int RED = 0xB03A2E;
    private static final int BLUE = 0x2B5FA8;

    /** Every sample, near to. */
    private static int shapes(int t) {
        SheetMetal steel = SheetMetal.STEEL;
        List<One> cars = List.of(new One(CarType.CRUISER_FRAME, Samples.bulge(steel), Samples.flares(steel), RED), new One(CarType.MIDSIZE_FRAME, Samples.spear(steel), Samples.hips(steel), BLUE),
                new One(CarType.PICKUP_FRAME, Samples.shaker(steel), Samples.boxes(steel), 0xD9A21B), new One(CarType.ROADSTER_FRAME, Samples.open(SheetMetal.COPPER), Samples.flares(SheetMetal.COPPER), SheetMetal.COPPER.bare),
                new One(CarType.HIGHBOY_FRAME, Samples.spear(SheetMetal.ALLOY), Samples.hips(SheetMetal.ALLOY), SheetMetal.ALLOY.bare),
                new One(CarType.CRUISER_FRAME, Samples.shaky(Samples.bulge(SheetMetal.COPPER)), Samples.shaky(Samples.flares(SheetMetal.COPPER)), SheetMetal.COPPER.bare));
        t = row(t, cars, 5.0);
        at(t + 20, mc -> aim(mc, 0.0, -59.0, 0.5, -3.0, 4.0, -15.0));
        at(t + 32, mc -> shot(mc, "sheets_01_all"));
        t += 33;
        for (int i = 0; i < cars.size(); i++) {
            double x = (i - (cars.size() - 1) / 2.0) * 5.0;
            int n = i;
            at(t, mc -> aim(mc, x, -59.3, -0.4, -1.9, 1.5, -2.5));
            at(t + 8, mc -> shot(mc, "sheets_02_front_" + n));
            at(t + 9, mc -> aim(mc, x, -59.4, 0.6, 2.4, 1.1, 2.6));
            at(t + 17, mc -> shot(mc, "sheets_03_back_" + n));
            t += 18;
        }
        return t;
    }

    /** One car's fenders, right up close. */
    private static int close(int t) {
        SheetMetal steel = SheetMetal.STEEL;
        t = row(t, List.of(new One(CarType.CRUISER_FRAME, Samples.bulge(steel), Samples.flares(steel), RED), new One(CarType.MIDSIZE_FRAME, Samples.spear(steel), Samples.hips(steel), BLUE),
                new One(CarType.PICKUP_FRAME, Samples.shaker(steel), Samples.boxes(steel), 0xD9A21B)), 5.0);
        for (int i = 0; i < 3; i++) {
            double x = (i - 1) * 5.0;
            int n = i;
            at(t + 10, mc -> aim(mc, x - 0.8, -59.4, -1.0, -1.7, 0.7, -0.8));
            at(t + 20, mc -> shot(mc, "sheets_04_side_" + n));
            at(t + 21, mc -> aim(mc, x - 0.8, -59.4, 1.3, -1.7, 0.7, 0.6));
            at(t + 30, mc -> shot(mc, "sheets_04_rear_" + n));
            at(t + 31, mc -> aim(mc, x, -59.2, -1.0, -0.4, 1.4, -1.0));
            at(t + 40, mc -> shot(mc, "sheets_04_top_" + n));
            t += 41;
        }
        return t;
    }

    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    /** Works the metal on the bench, and shows its screen. */
    private static int bench(int t) {
        t = row(t, List.of(new One(CarType.CRUISER_FRAME, Samples.bulge(SheetMetal.STEEL), Samples.flares(SheetMetal.STEEL), RED)), 5.0);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            CARS.forEach(car -> car.setPos(4.5, car.getY(), 1.5));
            level.setBlockAndUpdate(BENCH, com.reiko.cars.registry.ModBlocks.SHEET_BENCH.get().defaultBlockState());
            player.getInventory().add(new net.minecraft.world.item.ItemStack(SheetMetal.STEEL.item(), 23));
            player.getInventory().add(new net.minecraft.world.item.ItemStack(SheetMetal.COPPER.item(), 3));
            player.getInventory().add(com.reiko.cars.custom.CustomPartItem.stack(panel(Samples.flares(SheetMetal.COPPER), SheetMetal.COPPER.bare)));
        }));
        at(t + 2, mc -> aim(mc, 0.5, -59.3, 0.5, 0.0, 0.9, -2.0));
        at(t + 14, mc -> open(mc));
        at(t + 26, mc -> shot(mc, "sheets_05_pick"));
        at(t + 27, mc -> server(mc, player -> put(player, Samples.spear(SheetMetal.STEEL))));
        at(t + 45, mc -> shot(mc, "sheets_05_hood"));
        at(t + 46, mc -> ((com.reiko.cars.client.sheet.SheetBenchScreen) mc.screen).demo(com.reiko.cars.sheet.SheetTool.WHEEL, new float[] {0.2F, 0.7F}, new float[] {0.24F, 0.5F}, new float[] {0.34F, 0.3F}));
        at(t + 48, mc -> shot(mc, "sheets_05_working"));
        at(t + 49, mc -> server(mc, player -> put(player, Samples.shaker(SheetMetal.ALLOY))));
        at(t + 75, mc -> shot(mc, "sheets_05_shaker"));
        at(t + 76, mc -> server(mc, player -> put(player, Samples.hips(SheetMetal.COPPER))));
        at(t + 96, mc -> shot(mc, "sheets_05_fenders"));
        at(t + 97, mc -> mc.player.closeContainer());
        at(t + 98, mc -> aim(mc, 0.5, -59.2, 0.5, -1.3, 1.0, -1.5));
        at(t + 110, mc -> shot(mc, "sheets_06_fender_on"));
        at(t + 111, mc -> server(mc, player -> put(player, Samples.bulge(SheetMetal.STEEL))));
        at(t + 125, mc -> shot(mc, "sheets_06_hood_on"));
        return t + 126;
    }

    private static void open(net.minecraft.client.Minecraft mc) {
        server(mc, player -> com.reiko.cars.sheet.SheetBenchMenu.open(player, (com.reiko.cars.sheet.SheetBenchBlockEntity) player.level().getBlockEntity(BENCH)));
    }

    private static void put(net.minecraft.server.level.ServerPlayer player, PanelShape shape) {
        com.reiko.cars.sheet.SheetBenchBlockEntity bench = (com.reiko.cars.sheet.SheetBenchBlockEntity) player.level().getBlockEntity(BENCH);
        bench.takeAway();
        bench.put(com.reiko.cars.custom.CustomPartItem.stack(panel(shape, shape.metal.bare)));
    }

    static void script() {
        String what = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1) : "";
        int t = 40;
        for (String one : what.isEmpty() ? new String[] {"shapes"} : what.split(",")) {
            t = switch (one) {
                case "close" -> close(t);
                case "bench" -> bench(t);
                default -> shapes(t);
            };
        }
        at(t + 10, mc -> mc.stop());
    }
}
