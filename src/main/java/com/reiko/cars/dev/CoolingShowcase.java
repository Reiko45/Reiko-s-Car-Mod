package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.cooling.CoolingBenchScreen;
import com.reiko.cars.cooling.CoolSizes;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.cooling.CoolingBenchBlock;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.cooling.Soldering;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Cooling built up by hand: ./gradlew runClient -Pshowcase=cooling (or cooling:stands, bench, cars, under, parts, drive, frames). */
final class CoolingShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final BlockPos BENCH = new BlockPos(4, -60, 4);

    private CoolingShowcase() {
    }

    private static int start(int t, Examples.Wild... which) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(70);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.stopRiding();
                player.setGameMode(GameType.CREATIVE);
                level.setDayTime(5000);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -20; x <= 20; x++) {
                    for (int z = -30; z <= 30; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                        level.setBlockAndUpdate(new BlockPos(x, -60, z), Blocks.AIR.defaultBlockState());
                    }
                }
                for (int i = 0; i < which.length; i++) {
                    CustomCar car = custom(level, which[i].type(), which[i].build(), (i - (which.length - 1) / 2.0) * 5.0, 0.5, 180.0F);
                    car.setColor(which[i].color());
                    car.setOwner(player);
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static void hold(Minecraft mc, ItemStack stack) {
        server(mc, player -> player.getInventory().setItem(player.getInventory().selected, stack));
    }

    private static Fitted tight(String id) {
        return Fitted.tight(CustomParts.get(id));
    }

    private static Fitted built(String body, String parts) {
        return Cases.with(CustomParts.get(body), Grade.STOCK, parts.isEmpty() ? new CustomPart[0] : Arrays.stream(parts.split(" ")).map(CustomParts::get).toArray(CustomPart[]::new));
    }

    private static Fitted radiator(String core, double wide, double tall, int rows, String parts) {
        return CoolingSystem.cored(built(core, parts), wide, tall, rows, 14, Solder.GOOD);
    }

    /** Going together on the Engine Stand; then every sort there is, from behind and from in front. */
    private static int stands(int t) {
        t = start(t);
        Fitted[] rows = {radiator("radcore_brass", 52.5, 35, 3, "radfan_belt shroud_plastic"), radiator("radcore_aluminum", 65, 35, 2, "radfan_twin shroud_aluminum radcap_race overflow_tank"),
                radiator("radcore_heavy", 75, 59, 5, "radfan_clutch shroud_ducted radcap_high overflow_tank"), radiator("radcore_aluminum", 40, 26, 1, "radfan_electric shroud_ducted radcap_low"),
                radiator("radcore_brass", 47.5, 41, 2, "radfan_clutch shroud_aluminum"), built("waterpump_cast", "impeller_stamped"), built("waterpump_billet", "impeller_closed thermostat_cool"),
                built("waterpump_electric", "impeller_cast thermostat_plate"), CoolingSystem.sized(built("waterpump_billet", "impeller_cast"), PartSlot.IMPELLER, 95.0), CoolingSystem.sized(built("waterpump_cast", "impeller_closed"), PartSlot.IMPELLER, 50.0)};
        at(t, mc -> server(mc, player -> {
            Fitted whole = radiator("radcore_aluminum", 60, 35, 2, "radfan_electric shroud_aluminum radcap_plain");
            List<PartSlot> order = List.of(PartSlot.FAN, PartSlot.SHROUD, PartSlot.RADIATOR_CAP, PartSlot.OVERFLOW);
            for (int stage = 0; stage < 5; stage++) {
                Build inside = Build.EMPTY;
                for (int i = 0; i < stage; i++) {
                    inside = inside.with(order.get(i), whole.inside().get(order.get(i)));
                }
                DevShowcase.stand(player.serverLevel(), stage * 2 - 4, 20, whole.withInside(inside));
            }
            for (int i = 0; i < rows.length; i++) {
                DevShowcase.stand(player.serverLevel(), i % 5 * 2 - 4, i < 5 ? 26 : 10, rows[i]);
            }
        }));
        at(t + 1, mc -> {
            mc.options.fov().set(42);
            aim(mc, 0.5, -59.4, 20.5, 1.6, 3.0, 6.4);
        });
        at(t + 20, mc -> {
            shot(mc, "cool_01_stages");
            aim(mc, 0.5, -59.4, 20.5, -1.6, 2.6, -6.4);
        });
        at(t + 30, mc -> shot(mc, "cool_01_stages_front"));
        double[] rowsAt = {26.5, 10.5};
        for (int row = 0; row < 2; row++) {
            int n = row;
            for (int half = 0; half < 2; half++) {
                double x = half == 0 ? -2.5 : 2.5;
                int k = half;
                at(t + 31 + (row * 2 + half) * 12, mc -> aim(mc, x, -59.2, rowsAt[n], 0.4, 1.6, 3.4));
                at(t + 41 + (row * 2 + half) * 12, mc -> shot(mc, "cool_02_row_" + n + (k == 0 ? "a" : "b")));
            }
        }
        at(t + 80, mc -> mc.options.fov().set(70));
        return t + 82;
    }

    /** The bench, and its screen: a core to cut and to solder, and everything else it does, with a car beside it to try them on. */
    private static int bench(int t) {
        t = start(t, Examples.fed("six_appeal"));
        at(t, mc -> {
            server(mc, player -> {
                player.serverLevel().setBlockAndUpdate(BENCH, ModBlocks.COOLING_BENCH.get().defaultBlockState().setValue(CoolingBenchBlock.FACING, Direction.NORTH));
                CARS.getFirst().moveTo(0.0, -60.0, 4.0, 180.0F, 0.0F);
            });
            hold(mc, CustomPartItem.stack(tight("radcore_aluminum")));
        });
        at(t + 1, mc -> aim(mc, 4.5, -59.5, 4.5, -0.9, 0.9, -1.4));
        at(t + 24, mc -> shot(mc, "cool_03_bench"));
        at(t + 25, mc -> {
            mc.options.hideGui = false;
            CoolingBenchScreen.open(BENCH);
        });
        at(t + 32, mc -> {
            if (mc.screen instanceof CoolingBenchScreen screen) {
                screen.set(0, 65);
                screen.set(1, 35);
                screen.set(2, 2);
            }
        });
        at(t + 40, mc -> shot(mc, "cool_04_core"));
        at(t + 41, mc -> {
            if (mc.screen instanceof CoolingBenchScreen screen) {
                screen.make();
            }
        });
        // Then soldered, by somebody with a steady hand; caught in the middle of the fifth.
        int[] order = {0, 2, 4, 6, 1, 3, 5, 7};
        int[] at = {0, 0};
        for (int i = 0; i < 1300; i++) {
            at(t + 50 + i, mc -> {
                if (!(mc.screen instanceof CoolingBenchScreen screen) || at[0] >= order.length) {
                    return;
                }
                double heat = screen.row().heat[order[at[0]]];
                if (at[1] == 0 && heat < 40.0) {
                    screen.hold(order[at[0]]);
                    at[1] = 1;
                } else if (at[1] == 1 && at[0] == 4 && heat > 170.0 && heat < 178.0) {
                    shot(mc, "cool_04_solder");
                } else if (at[1] == 1 && heat >= Soldering.RIGHT - 6.0) {
                    screen.letGo();
                    at[0]++;
                    at[1] = 0;
                    if (at[0] == order.length) {
                        shot(mc, "cool_04_soldered");
                    }
                }
            });
        }
        t += 1360;
        at(t, mc -> mc.player.closeContainer());
        String[] others = {"radcore_brass", "radfan_twin", "radfan_belt", "impeller_closed", "coolhose_silicone", "oilcooler_plate"};
        for (int i = 0; i < others.length; i++) {
            String id = others[i];
            at(t + 1 + i * 14, mc -> hold(mc, CustomPartItem.stack(tight(id))));
            at(t + 7 + i * 14, mc -> CoolingBenchScreen.open(BENCH));
            at(t + 13 + i * 14, mc -> shot(mc, "cool_04_" + id));
            at(t + 14 + i * 14, mc -> mc.player.closeContainer());
        }
        return t + 90;
    }

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.cooled();
        t = start(t, all.toArray(Examples.Wild[]::new));
        at(t, mc -> {
            server(mc, player -> CARS.forEach(car -> car.openings().hood(true)));
            mc.options.fov().set(50);
            aim(mc, 0.0, -58.9, 0.5, -2.0, 5.2, -16.5);
        });
        at(t + 26, mc -> {
            shot(mc, "cool_06_cars");
            server(mc, player -> CARS.forEach(car -> car.openings().hood(false)));
        });
        for (int i = 0; i < all.size(); i++) {
            double x = (i - (all.size() - 1) / 2.0) * 5.0;
            int n = i;
            boolean rig = all.get(i).type().isHeavyFrame();
            at(t + 27 + i * 24, mc -> {
                mc.options.fov().set(60);
                aim(mc, x, -59.2, -0.5, -2.6, 1.6, rig ? -5.6 : -3.8);
            });
            at(t + 34 + i * 24, mc -> {
                shot(mc, "cool_06_car_" + n);
                server(mc, player -> CARS.get(n).openings().hood(true));
                mc.options.fov().set(rig ? 44 : 40);
                aim(mc, x, rig ? -58.7 : -59.35, rig ? -2.6 : -1.2, rig ? -2.6 : -1.5, rig ? 2.4 : 1.5, rig ? -0.9 : -0.5);
            });
            at(t + 50 + i * 24, mc -> shot(mc, "cool_06_car_" + n + "_hood"));
        }
        at(t + 28 + all.size() * 24, mc -> mc.options.fov().set(70));
        return t + 30 + all.size() * 24;
    }

    /** With no more on it than has to do with this: the engine, and what cools it. */
    private static Build bare(Build build) {
        for (PartSlot slot : build.slots()) {
            build = switch (slot.kind) {
                case ENGINE, INTAKE, TRANSMISSION, SUSPENSION, RIM, TIRE, BOOST, CHARGE_PIPES, INTERCOOLER, EXHAUST, RADIATOR, WATER_PUMP, COOLANT_HOSES, OIL_COOLER, IGNITION, ALTERNATOR -> build;
                default -> build.without(slot);
            };
        }
        return build;
    }

    /** Without a body on them: from in front, from the side above, and from underneath. */
    private static int under(int t) {
        for (int i = 0; i < Examples.cooled().size(); i++) {
            Examples.Wild each = Examples.cooled().get(i);
            int n = i;
            boolean rig = each.type().isHeavyFrame();
            double ahead = rig ? -3.2 : -1.3;
            t = start(t);
            at(t, mc -> server(mc, player -> {
                for (int k = 0; k < 2; k++) {
                    CustomCar car = custom(player.serverLevel(), each.type(), bare(each.build()), k * 6.0 - 3.0, 0.5, 180.0F);
                    car.setNoGravity(true);
                    car.setPos(car.getX(), k == 0 ? -60.0 : -57.2, car.getZ());
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> {
                mc.options.fov().set(rig ? 40 : 32);
                aim(mc, -3.0, -59.4, ahead, -1.4, 1.2, -2.0);
            });
            at(t + 20, mc -> {
                shot(mc, "cool_07_" + n + "_front");
                aim(mc, -3.0, -59.4, ahead + 0.3, 1.5, 1.7, 1.0);
            });
            at(t + 27, mc -> {
                shot(mc, "cool_07_" + n + "_behind");
                aim(mc, -3.0, -59.4, ahead + 0.3, -1.6, 1.7, 0.4);
            });
            at(t + 34, mc -> {
                shot(mc, "cool_07_" + n + "_left");
                aim(mc, 3.0, -56.8, ahead + 0.3, 1.0, -1.9, -1.2);
            });
            at(t + 41, mc -> shot(mc, "cool_07_" + n + "_under"));
            t += 43;
        }
        at(t, mc -> mc.options.fov().set(70));
        return t + 1;
    }

    /** What goes on each frame that takes it, two to a picture, with nothing over it. */
    private static int frames(int t) {
        return frames(t, "");
    }

    /** The same, of only the ones with {@code which} in their names. */
    private static int frames(int t, String which) {
        List<CarType> types = Arrays.stream(CarType.values()).filter(type -> type.isCustom() && FrameKind.of(type).has(PartSlot.WATER_PUMP) && type.id().contains(which)).toList();
        String[] engines = {"engine_i4", "engine_v8", "engine_v6", "engine_i6", "engine_rotary", "engine_v12", "engine_big_v8", "engine_i3"};
        String[] cores = {"radcore_brass", "radcore_aluminum", "radcore_heavy"};
        String[] fans = {"radfan_belt", "radfan_electric", "radfan_twin", "radfan_clutch"};
        String[] hoses = {"coolhose_rubber", "coolhose_silicone", "coolhose_braided", "coolhose_copper"};
        for (int i = 0; i < types.size(); i++) {
            CarType type = types.get(i);
            int n = i;
            t = start(t);
            at(t, mc -> server(mc, player -> {
                FrameKind frame = FrameKind.of(type);
                for (int k = 0; k < 2; k++) {
                    int c = n * 2 + k;
                    double[] room = CoolingSystem.room(frame);
                    Build build = bare(Examples.of(type)).without(PartSlot.BOOST).without(PartSlot.INTERCOOLER);
                    build = type.isHeavyFrame() || !frame.takes(PartSlot.ENGINE, CustomParts.get(engines[c % 8])) ? build : build.with(PartSlot.ENGINE, tight(engines[c % 8]));
                    if (com.reiko.cars.custom.Engines.isMotor(build.part(PartSlot.ENGINE))) {
                        build = build.with(PartSlot.ENGINE, tight("engine_i4"));
                    }
                    build = build.with(PartSlot.RADIATOR, CoolingSystem.within(frame, CoolingSystem.cored(built(cores[c % 3], fans[c % 4]), room[0] * (k == 0 ? 0.7 : 1.0), room[1], 2 + k, 14, Solder.GOOD)))
                            .with(PartSlot.WATER_PUMP, built(k == 0 ? "waterpump_cast" : "waterpump_electric", "")).with(PartSlot.COOLANT_HOSES, tight(hoses[c % 4])).with(PartSlot.OIL_COOLER, tight(k == 0 ? "oilcooler_plate" : "oilcooler_tube"));
                    CustomCar car = custom(player.serverLevel(), type, build, k * 5.0 - 2.5, 0.5, 180.0F);
                    car.setOwner(player);
                    CARS.add(car);
                }
            }));
            boolean away = !CoolingSystem.isFacing(FrameKind.of(type)); // (its radiator's a long way from the engine, or beside it)
            for (int k = 0; k < 2; k++) {
                int c = k;
                at(t + (k == 0 ? 1 : 17), mc -> {
                    CustomCar car = CARS.get(c);
                    net.minecraft.world.phys.Vec3 at = car.spot().toWorld(car.layout().middle(PartSlot.RADIATOR, car.build().part(PartSlot.RADIATOR)));
                    double much = type.isHeavyFrame() ? 1.5 : 1.0;
                    mc.options.fov().set(48);
                    aim(mc, at.x, at.y - 0.1, at.z + (away ? 0.0 : 0.35 * much), (c == 0 ? 1.0 : -1.0) * 0.9 * much, 1.05 * much, 1.35 * much);
                });
                at(t + (k == 0 ? 16 : 24), mc -> shot(mc, "cool_08_" + String.format("%02d", n) + "_" + type.id() + (c == 0 ? "" : "_b")));
            }
            t += 8;
            t += 17;
        }
        at(t, mc -> mc.options.fov().set(70));
        return t + 1;
    }

    private static int parts(int t) {
        BlockPos bench = new BlockPos(2, -60, 3);
        t = start(t);
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH));
            });
        });
        at(t + 5, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 20, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        at(t + 22, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        t += 30;
        String[] parts = {"radcore_aluminum", "radfan_twin", "shroud_aluminum", "radcap_high", "waterpump_billet", "impeller_closed", "thermostat_cool", "coolhose_copper", "oilcooler_fan"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + i * 14, mc -> {
                DevShowcase.showPart(mc, id, CustomParts.get(id).group(), Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12 + i * 14, mc -> shot(mc, "cool_09_" + id));
        }
        at(t + parts.length * 14, mc -> mc.player.closeContainer());
        return t + parts.length * 14 + 4;
    }

    /** What the panel says about one that's fine and one that isn't; at the wheel; and one with no fan that's been waiting for the lights to change. */
    private static int drive(int t) {
        t = start(t, Examples.cooled("copper_top"), Examples.cooled("no_loitering"));
        at(t, mc -> {
            mc.options.hideGui = false;
            hold(mc, new ItemStack(com.reiko.cars.registry.ModItems.CAR_WRENCH.get()));
            server(mc, player -> CARS.forEach(car -> car.openings().hood(true)));
        });
        at(t + 14, mc -> aimAt(mc, CARS.getFirst(), PartSlot.WATER_PUMP));
        at(t + 24, mc -> {
            shot(mc, "cool_10_panel");
            aimAt(mc, CARS.getLast(), PartSlot.WATER_PUMP);
        });
        at(t + 40, mc -> shot(mc, "cool_10_panel_hot"));
        // The fan and the pulleys, turned by hand a bit at a time.
        at(t + 41, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(40);
            CustomCar car = CARS.getFirst();
            net.minecraft.world.phys.Vec3 at = car.spot().toWorld(car.layout().middle(PartSlot.RADIATOR, car.build().part(PartSlot.RADIATOR)));
            aim(mc, at.x, at.y, at.z + 0.1, -0.7, 0.75, 0.75);
        });
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 46 + i * 2, mc -> {
                shot(mc, "cool_10_turning_" + n);
                ((CustomCar) mc.level.getEntity(CARS.getFirst().getId())).circuit().turn(1500.0, true);
            });
        }
        at(t + 52, mc -> {
            mc.options.hideGui = false;
            mc.options.fov().set(70);
        });
        t += 14;
        at(t + 41, mc -> server(mc, player -> {
            CustomCar car = CARS.getLast();
            player.getInventory().clearContent();
            car.moveTo(0.5, -60.0, 24.5, 180.0F, 0.0F);
            car.openings().hood(false);
            player.startRiding(car, true);
            car.setHeat(119.0F);
        }));
        at(t + 50, mc -> {
            DevShowcase.turnHead(mc, 180.0F, 10.0F);
            mc.options.keyUp.setDown(true);
        });
        at(t + 53, mc -> mc.options.keyUp.setDown(false));
        at(t + 60, mc -> server(mc, player -> CARS.getLast().setHeat(127.0F)));
        at(t + 90, mc -> {
            shot(mc, "cool_11_boiling");
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            mc.options.hideGui = true;
        });
        at(t + 105, mc -> shot(mc, "cool_11_steam"));
        // A hose goes, with the hood up to see it.
        at(t + 106, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            server(mc, player -> {
                player.stopRiding();
                CARS.getLast().openings().hood(true);
            });
        });
        at(t + 112, mc -> aim(mc, 0.5, -59.2, CARS.getLast().getZ() - 1.2, -1.6, 1.8, -1.0));
        at(t + 126, mc -> server(mc, player -> CARS.getLast().circuit().burst()));
        at(t + 131, mc -> shot(mc, "cool_11_burst"));
        return t + 140;
    }

    /** Looks at what {@code car} has in {@code slot}, from above and in front of that. */
    private static void aimAt(Minecraft mc, CustomCar car, PartSlot slot) {
        net.minecraft.world.phys.Vec3 at = car.spot().toWorld(car.layout().middle(slot, car.build().part(slot)));
        aim(mc, at.x, at.y, at.z, -0.3, 1.25, -0.6);
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(8).split(",")) : List.of();
        int t = 20;
        java.util.Map<String, java.util.function.IntUnaryOperator> all = new java.util.LinkedHashMap<>();
        all.put("stands", CoolingShowcase::stands);
        all.put("bench", CoolingShowcase::bench);
        all.put("cars", CoolingShowcase::cars);
        all.put("under", CoolingShowcase::under);
        all.put("parts", CoolingShowcase::parts);
        all.put("drive", CoolingShowcase::drive);
        all.put("frames", CoolingShowcase::frames);
        all.put("cabover", from -> only.isEmpty() ? from : frames(from, "cabover"));
        for (var each : all.entrySet()) {
            if (only.isEmpty() || only.contains(each.getKey())) {
                t = each.getValue().applyAsInt(t);
            }
        }
        at(t + 5, mc -> mc.stop());
    }
}
