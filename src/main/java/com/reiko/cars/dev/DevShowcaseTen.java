package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarType;
import com.reiko.cars.crash.Hit;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.Samples;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.wheels.BalancerBlockEntity;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.wheels.Size;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Where the ten ideas of December 29 meet: ./gradlew runClient -Pshowcase=ten (or ten:stands,toys,tractors,mixes,bench; and ten:rig): motorcycles' and quads' wheels
 * on the tire machine, quads and buggies that have crashed, and cars with a bit of everything.
 */
final class DevShowcaseTen {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseTen() {
    }

    private record One(CarType type, Build build, int color) {
    }

    /** {@code build} with {@code parts} on it as well, or a note of why not. */
    static Build and(CarType type, Build build, String parts) {
        FrameKind frame = FrameKind.of(type);
        for (String id : parts.split(" ")) {
            CustomPart part = CustomParts.get(id);
            String no = "no place for it";
            for (PartSlot slot : PartSlot.of(part.kind())) {
                Build without = build.without(slot);
                var refusal = Assembly.refusal(frame, without, slot, part);
                if (refusal == null) {
                    build = without.with(slot, Fitted.tight(part));
                    no = null;
                    if (slot.corner() < 0) {
                        break;
                    }
                } else if (no != null) {
                    no = refusal.getString();
                }
            }
            if (no != null) {
                ReikoCars.LOGGER.info("Ten, {} won't take {}: {}", type, id, no);
            }
        }
        return build;
    }

    private static Build panels(Build build, PanelShape hood, PanelShape fenders, int color) {
        return build.with(PartSlot.HOOD, SheetShowcase.panel(hood, color)).with(PartSlot.FENDERS, SheetShowcase.panel(fenders, color));
    }

    private static int row(int t, List<One> cars, double apart) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                CrashShowcase.floor(player.serverLevel());
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(60.0)).forEach(Mob::discard);
                CARS.clear();
                for (int i = 0; i < cars.size(); i++) {
                    One one = cars.get(i);
                    CustomCar car = custom(player.serverLevel(), one.type, one.build, (i - (cars.size() - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setColor(one.color);
                    CARS.add(car);
                }
            });
        });
        at(t + 3, mc -> CARS.forEach(car -> ReikoCars.LOGGER.info("Ten, {}: runs {}, {} hp, problems {}", car.carType(), car.stats().canRun(), Math.round(car.stats().horsepower),
                car.stats().problems.stream().map(problem -> problem.where().getString() + " " + problem.reason()).toList())));
        return t + 4;
    }

    private static int look(int t, String name, int count, double apart, double y, double back) {
        for (int i = 0; i < count; i++) {
            double x = (i - (count - 1) / 2.0) * apart;
            int n = i;
            at(t, mc -> aim(mc, x, y, 0.2, -0.65 * back, 0.35 * back, -back));
            at(t + 8, mc -> shot(mc, "ten_" + name + "_front_" + n));
            at(t + 9, mc -> aim(mc, x, y, 0.8, 0.65 * back, 0.38 * back, back));
            at(t + 17, mc -> shot(mc, "ten_" + name + "_back_" + n));
            t += 18;
        }
        return t;
    }

    private static void sit(ServerLevel level, CustomCar car) {
        for (int i = 0; i < car.seatCount(); i++) {
            Mob mob = EntityType.HUSK.create(level);
            mob.moveTo(car.getX(), -60.0, 6.0, 180.0F, 0.0F);
            mob.setNoAi(true);
            level.addFreshEntity(mob);
            mob.startRiding(car, true);
        }
    }

    /** Off-road toys that have hit something, and who's strapped into them. */
    private static int toys(int t) {
        CarType[] types = {CarType.QUAD_FRAME, CarType.UTILITY_QUAD_FRAME, CarType.KART_FRAME, CarType.CROSSKART_FRAME, CarType.SANDRAIL_FRAME, CarType.BEACH_BUGGY_FRAME, CarType.MOUNTAIN_SLED_FRAME};
        List<One> cars = new ArrayList<>();
        for (CarType type : types) {
            cars.add(new One(type, Examples.of(type), Examples.color(type)));
        }
        t = row(t, cars, 3.5);
        at(t, mc -> server(mc, player -> {
            player.server.setDifficulty(net.minecraft.world.Difficulty.EASY, true); // (or there'd be no husks)
            for (int i = 0; i < CARS.size(); i++) {
                CarDamage hit = i % 2 == 0 ? CarDamage.NONE.dented(Zone.FRONT, 0.7F, Hit.at(Zone.FRONT, 0.4F, 0.3F, 1.0F, 1.0F), 99L)
                        : CarDamage.NONE.dented(Zone.LEFT, 0.7F, Hit.at(Zone.LEFT, 0.5F, 0.2F, 1.0F, 1.0F), 99L).dented(Zone.REAR, 0.5F, Hit.at(Zone.REAR, 0.5F, 1.0F, 1.0F, 1.0F), 7L);
                CARS.get(i).setCondition(new CarCondition(1.0F, 1.0F, 1.0F, 1.0F, 0.6F, hit));
            }
        }));
        t = look(t + 12, "dent", types.length, 3.5, -59.5, 2.0);
        at(t, mc -> server(mc, player -> CARS.forEach(car -> sit(player.serverLevel(), car))));
        t += 8;
        for (int i = 2; i < types.length; i++) {
            double x = (i - (types.length - 1) / 2.0) * 3.5;
            int n = i;
            at(t, mc -> aim(mc, x, -59.2, 0.6, -0.3, 1.0, -1.7));
            at(t + 8, mc -> shot(mc, "ten_belt_" + n));
            t += 9;
        }
        return t;
    }

    /** The same for tractors and a combine. */
    private static int tractors(int t) {
        CarType[] types = {CarType.GARDEN_TRACTOR_FRAME, CarType.ROW_CROP_FRAME, CarType.UTILITY_TRACTOR_FRAME, CarType.FIELD_TRACTOR_FRAME, CarType.COMBINE_FRAME};
        List<One> cars = new ArrayList<>();
        for (CarType type : types) {
            cars.add(new One(type, Examples.of(type), Examples.color(type)));
        }
        t = row(t, cars, 6.0);
        at(t, mc -> server(mc, player -> {
            player.server.setDifficulty(net.minecraft.world.Difficulty.EASY, true);
            for (CustomCar car : CARS) {
                car.setCondition(new CarCondition(1.0F, 1.0F, 1.0F, 1.0F, 0.6F, CarDamage.NONE.dented(Zone.FRONT, 0.7F, Hit.at(Zone.FRONT, 0.4F, 0.3F, 1.0F, 1.0F), 99L)
                        .dented(Zone.LEFT, 0.6F, Hit.at(Zone.LEFT, 0.5F, 0.2F, 1.0F, 1.0F), 9L)));
                sit(player.serverLevel(), car);
            }
        }));
        t = look(t + 14, "tractor", types.length, 6.0, -58.8, 3.4);
        for (int i = 0; i < types.length; i++) {
            int n = i;
            at(t, mc -> {
                var seat = CARS.get(n).position().add(CARS.get(n).seatOffset(0).yRot((float) Math.PI));
                aim(mc, seat.x, seat.y + 0.6, seat.z, -1.1, 0.8, -1.3);
            });
            at(t + 8, mc -> shot(mc, "ten_tractor_belt_" + n));
            t += 9;
        }
        return t;
    }

    /** The Parts Bench, with all its pages, for all it makes things for. */
    private static int bench(int t) {
        BlockPos bench = new BlockPos(0, -60, 40);
        at(t, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState());
            });
        });
        at(t + 5, mc -> aim(mc, 0.5, -59.4, 40.5, 0.0, 0.6, 2.4));
        at(t + 15, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        at(t + 17, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        t += 25;
        for (String id : List.of("gearcase_6", "alarm_pager", "snorkel_ram", "screen_tower", "airbag_curtains", "tire_quad_sand", "farm_loader", "farm_tool_baler_round")) {
            at(t, mc -> {
                DevShowcase.hover(mc, 4.0, 4.0);
                DevShowcase.showPart(mc, id, CustomParts.get(id).group(), com.reiko.cars.custom.Grade.STOCK);
            });
            at(t + 10, mc -> shot(mc, "ten_bench_" + id));
            t += 12;
        }
        at(t, mc -> mc.player.closeContainer());
        return t + 2;
    }

    private static ItemStack wheel(String rim, String tire) {
        return Mounting.wheel(new ItemStack(com.reiko.cars.registry.ModItems.customPart(CustomParts.get(rim))), new ItemStack(com.reiko.cars.registry.ModItems.customPart(CustomParts.get(tire))), 25);
    }

    /** Wheels off a car, a motorcycle and a quad on the Tire Machine and the Wheel Balancer. */
    private static int stands(int t) {
        String[][] wheels = {{"rim_wire", "tire_whitewall"}, {"rim_bike_mag", "tire_bike_street"}, {"rim_quad_beadlock", "tire_quad_mud"}};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                CrashShowcase.floor(level);
                for (int i = 0; i < wheels.length; i++) {
                    for (int row = 0; row < 2; row++) {
                        Block block = row == 0 ? ModBlocks.TIRE_MACHINE.get() : ModBlocks.WHEEL_BALANCER.get();
                        BlockPos pos = new BlockPos(i * 2 - 2, -60, row * -3);
                        level.setBlockAndUpdate(pos, block.defaultBlockState().trySetValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
                        ItemStack held = wheel(wheels[i][0], wheels[i][1]);
                        if (level.getBlockEntity(pos) instanceof BalancerBlockEntity balancer) {
                            balancer.put(held);
                        } else {
                            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
                            var hit = new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), Direction.NORTH, pos, false);
                            level.getBlockState(pos).useItemOn(held, level, player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                        }
                        player.getInventory().clearContent();
                    }
                }
            });
        });
        at(t + 6, mc -> aim(mc, 0.5, -59.2, 0.5, 0.0, 2.0, -2.4));
        at(t + 16, mc -> shot(mc, "ten_stands_machine"));
        at(t + 17, mc -> aim(mc, 0.5, -59.2, -2.5, 0.0, 1.0, -2.8));
        at(t + 26, mc -> shot(mc, "ten_stands_balancer"));
        return t + 27;
    }

    private static final String ALL = "alarm_pager immobilizer_chip remote_start_long locks_deadbolt dashcam_dual screen_tower belts_tension airbag_curtains";

    /** The truck with all of it on (the same as in TogetherGameTests). */
    static One rig() {
        Examples.Wild stump = Examples.geared("stump_puller");
        Build build = and(stump.type(), stump.build(), "roof_ribbed alarm_pager immobilizer_tracker remote_start_long locks_deadbolt dashcam_dual screen_tower belts_tension airbag_curtains "
                + "roofext_wedge snorkel_ram cans_spare water_tank_under drawers_slide");
        return new One(stump.type(), WheelShowcase.wheels(panels(build, Samples.bulge(SheetMetal.ALLOY), Samples.flares(SheetMetal.COPPER), stump.color()),
                RimDesign.PLAIN.withFace(RimDesign.Face.MACHINED).withSize(Size.SMALL), 0x1D1D21, TireDesign.PLAIN.withSize(Size.SMALL).withWidth(3)), stump.color());
    }

    /** The last one's been in a crash, and had to stop for the night where it was. */
    private static int night(int t) {
        at(t, mc -> server(mc, player -> {
            CustomCar last = CARS.getLast();
            last.setCondition(new CarCondition(1.0F, 1.0F, 1.0F, 1.0F, 0.6F, CarDamage.NONE.dented(Zone.FRONT, 0.7F, Hit.at(Zone.FRONT, 0.3F, 0.3F, 1.0F, 1.0F), 99L)
                    .dented(Zone.RIGHT, 0.7F, Hit.at(Zone.RIGHT, 0.3F, 0.2F, 1.0F, 1.0F), 5L).dented(Zone.REAR, 0.6F, Hit.at(Zone.REAR, 0.5F, 1.0F, 1.0F, 1.0F), 7L)));
            last.setOwner(player);
            last.trip().use(player, PartSlot.ROOF_EXTRA, false);
            last.trip().use(player, PartSlot.DRAWERS, false);
        }));
        return t;
    }

    /** Cars with a bit of everything: gears cut by hand, panels and wheels of their own, a computer, an alarm, a screen, belts and airbags. */
    private static int mixes(int t) {
        RimDesign star = RimDesign.PLAIN.withFace(RimDesign.Face.MACHINED);
        TireDesign rain = TireDesign.PLAIN;
        List<One> cars = new ArrayList<>();
        Examples.Wild quick = Examples.geared("quick_shift");
        cars.add(new One(quick.type(), WheelShowcase.wheels(panels(and(quick.type(), quick.build(), ALL), Samples.shaker(SheetMetal.STEEL), Samples.boxes(SheetMetal.STEEL), quick.color()),
                star, 0x1D1D21, rain), quick.color()));
        Examples.Wild legs = Examples.geared("long_legs");
        cars.add(new One(legs.type(), WheelShowcase.wheels(panels(and(legs.type(), legs.build(), ALL), Samples.spear(SheetMetal.COPPER), Samples.hips(SheetMetal.COPPER), SheetMetal.COPPER.bare),
                star.withSize(Size.BIG).withMetal(RimDesign.Metal.GOLD), 0xFFFFFF, rain.withSize(Size.BIG)), legs.color()));
        Examples.Wild stump = Examples.geared("stump_puller");
        cars.add(new One(stump.type(), WheelShowcase.wheels(panels(and(stump.type(), stump.build(), ALL), Samples.bulge(SheetMetal.ALLOY), Samples.flares(SheetMetal.ALLOY), SheetMetal.ALLOY.bare),
                star.withSize(Size.SMALL).withMetal(RimDesign.Metal.STEEL), 0xB02E26, rain.withSize(Size.SMALL).withWidth(3)), stump.color()));
        for (CarType type : new CarType[] {CarType.HIGHBOY_FRAME, CarType.LONG_NOSE_FRAME}) {
            cars.add(new One(type, and(type, Examples.of(type), ALL + " ecu_race remote_start_long"), Examples.color(type)));
        }
        One rig = rig();
        cars.add(rig);
        cars.add(rig);
        t = row(t, cars, 6.0);
        t = look(night(t) + 60, "mix", cars.size(), 6.0, -59.2, 3.6);

        at(t, mc -> server(mc, player -> player.startRiding(CARS.get(0), true)));
        at(t + 12, mc -> {
            mc.player.setXRot(14.0F);
            mc.options.hideGui = false;
        });
        at(t + 24, mc -> shot(mc, "ten_mix_seat"));
        at(t + 25, mc -> mc.player.setXRot(40.0F));
        at(t + 26, mc -> mc.player.setYRot(mc.player.getYRot() + 40.0F));
        at(t + 32, mc -> shot(mc, "ten_mix_foot_0"));
        at(t + 33, mc -> server(mc, player -> player.startRiding(CARS.get(3), true)));
        at(t + 45, mc -> mc.player.setXRot(40.0F));
        at(t + 46, mc -> mc.player.setYRot(mc.player.getYRot() + 40.0F));
        at(t + 54, mc -> shot(mc, "ten_mix_foot_3"));
        return t + 56;
    }

    static void script() {
        String mode = DevShowcase.MODE;
        List<String> only = mode.contains(":") ? List.of(mode.substring(mode.indexOf(':') + 1).split(",")) : List.of("stands", "toys", "tractors", "mixes", "bench");
        int t = 50;
        for (String part : only) {
            t = switch (part) {
                case "stands" -> stands(t);
                case "toys" -> toys(t);
                case "tractors" -> tractors(t);
                case "bench" -> bench(t);
                case "rig" -> look(night(row(t, List.of(rig()), 6.0)) + 60, "rig", 1, 6.0, -59.2, 4.6);
                default -> mixes(t);
            };
        }
        at(t + 4, net.minecraft.client.Minecraft::stop);
    }
}
