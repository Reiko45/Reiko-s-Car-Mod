package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.service.ScanScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.service.Code;
import com.reiko.cars.service.Fault;
import com.reiko.cars.service.Places;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.Places.What;
import com.reiko.cars.service.Plug;
import com.reiko.cars.service.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** DEV ONLY: custom cars being serviced: {@code ./gradlew runClient -Pshowcase=service}, or service:hoods and some frames' names. */
final class ServiceShowcase {
    private ServiceShowcase() {
    }

    static void script(List<String> only) {
        String one = only.isEmpty() ? "hoods" : only.getFirst();
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        switch (one) {
            case "work" -> work();
            case "scan" -> scan();
            case "drive" -> drive();
            case "engines" -> engines(only.subList(1, only.size()));
            case "bikes" -> bikes();
            case "guide" -> guide();
            default -> hoods(only.size() < 2 ? List.of() : only.subList(1, only.size()));
        }
    }

    // ---------------------------------------------------------------- help

    private static CustomCar nearest(Minecraft mc) {
        CustomCar out = null;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof CustomCar car && (out == null || car.distanceTo(mc.player) < out.distanceTo(mc.player))) {
                out = car;
            }
        }
        return out;
    }

    /** Takes a picture, without the toasts and the chat that may be up. */
    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, name));
    }

    /** Looks at {@code what} of the nearest car, standing on the ground ({@code dx}, {@code dz}) off it. */
    private static void look(int time, What what, int index, double dx, double dz) {
        at(time, mc -> {
            CustomCar car = nearest(mc);
            for (Place place : Places.of(car)) {
                if (place.is(what, index)) {
                    Vec3 at = (what == What.PADS ? car.spot().wheels() : car.spot()).toWorld(new float[] {(float) place.at().x, (float) place.at().y, (float) place.at().z});
                    aim(mc, at.x, at.y, at.z, dx, -60.0 + 1.62 - at.y, dz);
                }
            }
        });
    }

    private static void hold(int time, ItemLike item, int count) {
        at(time, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item, count))));
    }

    private static void press(int from, int to) {
        at(from, mc -> {
            mc.options.keyUse.setDown(true);
            KeyMapping.click(mc.options.keyUse.getKey());
        });
        at(to, mc -> mc.options.keyUse.setDown(false));
    }

    private static void change(int time, Consumer<CustomCar> how) {
        at(time, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(12.0)).stream()
                .min(java.util.Comparator.comparingDouble(player::distanceTo)).ifPresent(how)));
    }

    private static void spawn(int time, CarType type, @Nullable String engine, Service is, CarCondition condition) {
        at(time, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            Build build = Examples.of(type);
            CustomCar car = custom(player.serverLevel(), type, engine == null ? build : build.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get(engine))), 0.0, 0.0, 0.0F);
            car.setColor(Examples.color(type));
            car.setOwner(player);
            car.setCondition(condition);
            car.setService(is);
            car.setHeat(88.0F);
        }));
    }

    // ---------------------------------------------------------------- by hand

    private static final Service NEGLECTED = Service.NEW.withPlug(2, new Plug(Plug.Kind.STOCK, 0.0F)).withPlug(5, new Plug(Plug.Kind.STOCK, 0.1F)).withBelt(0.06F).withOilFilter(0.05F).withAirFilter(0.4F)
            .withFault(Fault.HOSE, true).withFault(Fault.TERMINALS, true);

    private static void work() {
        DevShowcase.showHand = true;
        spawn(22, CarType.PICKUP_FRAME, "engine_v8", NEGLECTED, CarCondition.NEW.with(Part.OIL, 0.3F));
        hold(30, ModItems.SOCKET_WRENCH.get(), 1);
        look(34, What.PLUG, 2, 1.3, 0.35);
        snap(44, "service_work_01_shut");
        press(45, 48);
        snap(62, "service_work_02_open");
        press(66, 96);
        snap(80, "service_work_03_plug");
        snap(94, "service_work_04_out");
        hold(98, ModItems.IRIDIUM_SPARK_PLUG.get(), 8);
        snap(106, "service_work_05_new_plug");
        press(108, 132);
        look(134, What.BELT, 0, 0.6, 0.7);
        hold(134, ModItems.DRIVE_BELT.get(), 1);
        snap(144, "service_work_06_belt");
        hold(146, ModItems.SCAN_TOOL.get(), 1);
        look(146, What.FAULT, Fault.HOSE.ordinal(), 1.1, 0.35);
        press(154, 190);
        snap(170, "service_work_07_probing");
        snap(194, "service_work_08_bad");
        look(196, What.COIL, 2, 1.1, 0.35);
        press(202, 236);
        snap(238, "service_work_09_good");
        // Its oil, from beside it.
        hold(240, ModItems.DRAIN_PAN.get(), 1);
        look(240, What.DRAIN, 0, 2.0, 0.5);
        snap(250, "service_work_10_pan");
        press(252, 268);
        hold(270, ModItems.SOCKET_WRENCH.get(), 1);
        press(276, 316);
        snap(290, "service_work_11_undoing");
        at(318, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.0, -59.7, 1.3, 0.75, 0.02, -1.35);
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
            });
        });
        at(320, mc -> aim(mc, 0.0, -59.7, 1.3, 0.75, 0.02, -1.35));
        snap(330, "service_work_12_draining");
        at(332, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> player.setGameMode(GameType.SURVIVAL));
        });
        look(345, What.OIL_FILTER, 0, -2.0, 0.4);
        hold(345, ModItems.OIL_FILTER.get(), 1);
        snap(354, "service_work_13_filter");
        change(356, car -> car.setService(car.service().withDrain(Service.TIGHT).withOilFilter(1.0F)));
        change(357, car -> car.setCondition(car.condition().with(Part.OIL, 0.0F)));
        hold(358, ModItems.MOTOR_OIL.get(), 3);
        look(358, What.FILLER, 0, 1.2, 0.35);
        press(366, 420);
        snap(390, "service_work_14_pouring");
        snap(424, "service_work_15_poured");
        at(426, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)));
        look(426, What.DIPSTICK, 0, 1.2, 0.35);
        snap(434, "service_work_16_dipstick");
        press(435, 437);
        snap(444, "service_work_17_oil");
        // Its brakes, with a wheel off.
        change(446, car -> {
            car.setBuild(car.build().without(PartSlot.TIRES.get(0)).without(PartSlot.RIMS.get(0)));
            car.setCondition(car.condition().with(Part.BRAKES, 0.15F));
        });
        hold(446, ModItems.BRAKE_PADS.get(), 2);
        look(450, What.PADS, 0, 1.7, 0.9);
        snap(460, "service_work_18_pads");
        at(466, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- the scan tool's screen

    private static void scan() {
        spawn(22, CarType.PICKUP_FRAME, "engine_v8", NEGLECTED.withFault(Fault.SENSOR, true).withCodes(Code.LEAN.bit() | Code.OIL_PRESSURE.bit() | Code.CHARGING.bit(), 1 << 2 | 1 << 5), CarCondition.NEW.with(Part.OIL, 0.15F));
        hold(24, ModItems.SCAN_TOOL.get(), 1);
        at(30, mc -> aim(mc, 0.0, -59.0, 0.6, 2.6, 0.9, 2.2));
        String[] names = {"codes", "live"};
        for (int i = 0; i < 2; i++) {
            boolean live = i == 1;
            String name = names[i];
            at(40 + i * 20, mc -> mc.setScreen(new ScanScreen(nearest(mc), live)));
            snap(50 + i * 20, "service_scan_" + name);
            at(51 + i * 20, mc -> mc.screen.mouseScrolled(0.0, 0.0, 0.0, -20.0));
            snap(55 + i * 20, "service_scan_" + name + "_down");
            at(56 + i * 20, mc -> mc.setScreen(null));
        }
        change(80, car -> car.setService(Service.NEW));
        change(81, car -> car.setCondition(CarCondition.NEW));
        at(88, mc -> mc.setScreen(new ScanScreen(nearest(mc), false)));
        snap(94, "service_scan_well");
        at(95, mc -> mc.setScreen(null));
        change(96, car -> car.setBuild(car.build().with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_diesel_i6")))));
        change(97, car -> car.setService(Service.NEW.withPlug(1, new Plug(Plug.Kind.STOCK, 0.0F)).withPlug(4, new Plug(Plug.Kind.STOCK, 0.0F))));
        change(97, car -> car.setHeat(21.0F));
        at(104, mc -> mc.setScreen(new ScanScreen(nearest(mc), true)));
        snap(110, "service_scan_diesel");
        at(111, mc -> mc.setScreen(null));
        at(112, mc -> server(mc, player -> {
            CarEntity sedan = DevShowcase.spawned(player.serverLevel(), CarType.SEDAN, 8.0, 0.0, 0.0F, 0.8);
            sedan.setCondition(new CarCondition(0.32F, 0.8F, 0.55F, 0.1F, 0.9F));
        }));
        at(122, mc -> {
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity instanceof CarEntity car && car.carType() == CarType.SEDAN) {
                    mc.setScreen(new ScanScreen(car, false));
                }
            }
        });
        snap(128, "service_scan_ready_made");
        at(134, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- at the wheel

    /** The light on the dashboard, and black smoke from behind. */
    private static void drive() {
        spawn(22, CarType.PICKUP_FRAME, "engine_v8", Service.NEW.withFault(Fault.SENSOR, true).withCoil(1, true).withPlug(6, new Plug(Plug.Kind.STOCK, 0.0F)), CarCondition.NEW);
        at(26, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(40.0)).forEach(player::startRiding)));
        at(60, mc -> mc.options.keyUp.setDown(true));
        at(61, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.hideGui = true;
        });
        at(62, mc -> {
            mc.player.setYRot(mc.player.getYRot() + 60.0F);
            mc.player.setXRot(14.0F);
        });
        snap(72, "service_drive_0off");
        snap(88, "service_drive_0off_more");
        at(90, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = false;
            mc.player.setYRot(mc.player.getVehicle().getYRot());
            mc.player.setXRot(0.0F);
        });
        // (The light's blinking, a cylinder's missing: one of the two has it lit.)
        snap(130, "service_drive_1seat");
        snap(138, "service_drive_1seat_blink");
        at(139, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.hideGui = true;
            mc.player.setYRot(mc.player.getYRot() + 75.0F);
            mc.player.setXRot(14.0F);
        });
        snap(150, "service_drive_2smoke");
        at(151, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = false;
            mc.player.setYRot(mc.player.getVehicle().getYRot());
            mc.player.setXRot(0.0F);
        });
        hold(151, ModItems.SCAN_TOOL.get(), 1);
        press(166, 168);
        snap(180, "service_drive_3scan");
        at(186, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- every kind of hood, up

    private static void hoods(List<String> names) {
        List<CarType> types = new ArrayList<>();
        for (CarType type : CarType.values()) {
            if (type.isCustom() && !type.isLittle() && (names.isEmpty() || names.contains(type.name().toLowerCase(Locale.ROOT).replace("_frame", "")))) {
                types.add(type);
            }
        }
        at(22, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < types.size(); i++) {
                    CarType type = types.get(i);
                    CustomCar car = custom(player.serverLevel(), type, Examples.of(type), i * 14.0, 0.0, 0.0F);
                    car.setColor(Examples.color(type));
                    car.openings().hood(true);
                }
            });
        });
        for (int i = 0; i < types.size(); i++) {
            double x = i * 14.0;
            CarType type = types.get(i);
            double nose = type.length / 2.0;
            int t = 40 + i * 22;
            at(t, mc -> aim(mc, x, -60.0 + type.height * 0.5, nose * 0.62, 2.3, 1.25 + type.height * 0.2, 2.5 + nose * 0.25));
            at(t + 10, mc -> shot(mc, "service_hood_" + type.id() + "_1"));
            at(t + 11, mc -> aim(mc, x, -60.0 + type.height * 0.45, nose * 0.6, -1.9, 1.6 + type.height * 0.12, 0.9));
            at(t + 21, mc -> shot(mc, "service_hood_" + type.id() + "_2"));
        }
        at(46 + types.size() * 22, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- engines close up, with what shows on them

    /** Each of {@code ids} (or a few) in a pickup, some plugs out, its battery corroded; from over the fender and from right above. */
    private static void engines(List<String> ids) {
        List<String> all = ids.isEmpty() ? List.of("engine_i4", "engine_i6", "engine_v6", "engine_v8", "engine_flat4", "engine_rotary", "engine_v12", "engine_diesel_i6") : ids;
        at(22, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    CustomPart engine = CustomParts.get(all.get(i)); // (a block_...: one built by hand)
                    Build build = Examples.of(CarType.PICKUP_FRAME).with(PartSlot.ENGINE, all.get(i).startsWith("block_") ? Engines.stock(engine, Grade.STOCK) : Fitted.tight(engine));
                    CustomCar car = custom(player.serverLevel(), CarType.PICKUP_FRAME, build, i * 14.0, 0.0, 0.0F);
                    car.openings().hood(true);
                    car.setService(Service.NEW.withPlug(1, Plug.NONE).withPlug(0, new Plug(Plug.Kind.IRIDIUM, 1.0F)).withFault(Fault.TERMINALS, true));
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            double x = i * 14.0;
            String name = all.get(i);
            int t = 44 + i * 22;
            at(t, mc -> aim(mc, x + 0.1, -58.9, 1.45, 1.15, 0.95, 0.5));
            at(t + 10, mc -> shot(mc, "service_" + name + "_1"));
            at(t + 11, mc -> aim(mc, x, -58.9, 1.45, 0.02, 1.35, 0.5));
            at(t + 21, mc -> shot(mc, "service_" + name + "_2"));
        }
        at(50 + all.size() * 22, mc -> mc.stop());
    }

    // ---------------------------------------------------------------- motorcycles

    /** Every motorcycle there is, a plug out and what a wrench can get at ringed, from its left and its right. */
    private static void bikes() {
        DevShowcase.showHand = true;
        List<CarType> types = java.util.Arrays.stream(CarType.values()).filter(type -> type.isCustom() && type.isBike()).toList();
        at(22, mc -> server(mc, player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SOCKET_WRENCH.get()));
            for (int i = 0; i < types.size(); i++) {
                CustomCar bike = custom(player.serverLevel(), types.get(i), Examples.of(types.get(i)), i * 9.0, 0.0, 0.0F);
                bike.setColor(Examples.color(types.get(i)));
                bike.setOwner(player);
                bike.setService(Service.NEW.withPlug(0, Plug.NONE));
            }
        }));
        for (int i = 0; i < types.size(); i++) {
            double x = i * 9.0;
            String name = types.get(i).id();
            int t = 44 + i * 22;
            at(t, mc -> aim(mc, x, -59.4, 0.1, 1.5, 0.7, 0.2));
            snap(t + 10, "service_" + name + "_1");
            at(t + 11, mc -> aim(mc, x, -59.4, 0.1, -1.5, 0.7, 0.2));
            snap(t + 21, "service_" + name + "_2");
        }
        at(50 + types.size() * 22, mc -> mc.stop());
    }

    /** What the Car Manual says of it, every page. */
    private static void guide() {
        int t = 30;
        for (String entry : List.of("servicing", "diagnosis")) {
            for (int page = 0; page < 12; page += 2) {
                int from = page;
                at(t, mc -> com.reiko.cars.guide.Guide.open("care/" + entry, from));
                at(t + 8, mc -> shot(mc, "service_guide_" + entry + "_" + (char) ('a' + from / 2)));
                t += 10;
            }
        }
        at(t + 4, mc -> mc.stop());
    }
}
