package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.ReikoCarsClient;
import com.reiko.cars.client.nitrous.NitrousBenchScreen;
import com.reiko.cars.client.nitrous.NitrousKitScreen;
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
import com.reiko.cars.nitrous.BottleShape;
import com.reiko.cars.nitrous.NitrousBenchBlock;
import com.reiko.cars.nitrous.NitrousSpec;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.nitrous.ProofTest;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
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

/** Nitrous built up by hand: ./gradlew runClient -Pshowcase=nitrous (or nitrous:stands, bench, kit, cars, under, purge, parts, frames, dyno, drive). */
final class NitrousShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final BlockPos BENCH = new BlockPos(4, -60, 4);

    private NitrousShowcase() {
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

    /** Going together on the Engine Stand; then every sort there is. */
    private static int stands(int t) {
        t = start(t);
        String[] rows = {"nosbottle_steel", "nosbottle_aluminum bottlewarmer_blanket", "nosbottle_carbon bottlewarmer_heater bottlevalve_highflow", "nosstage_plate", "nosstage_fogger nossolenoid_small", "nosstage_direct nossolenoid_race",
                "nosstage_dry"};
        at(t, mc -> server(mc, player -> {
            Fitted bottle = built("nosbottle_steel", "bottlewarmer_blanket");
            Fitted stage = built("nosstage_plate", "");
            for (int i = 0; i < 6; i++) {
                Fitted whole = i < 3 ? bottle : stage;
                List<PartSlot> order = i < 3 ? List.of(PartSlot.SIPHON, PartSlot.BOTTLE_VALVE) : List.of(PartSlot.NITROUS_SOLENOID, PartSlot.STAGE_FUEL_SOLENOID);
                Build inside = Build.EMPTY;
                for (int k = 0; k < i % 3; k++) {
                    inside = inside.with(order.get(k), whole.inside().get(order.get(k)));
                }
                DevShowcase.stand(player.serverLevel(), i * 2 - 5, 20, whole.withInside(inside));
            }
            for (int i = 0; i < rows.length; i++) {
                String[] words = rows[i].split(" ", 2);
                Fitted made = built(words[0], words.length > 1 ? words[1] : "");
                DevShowcase.stand(player.serverLevel(), i < 3 ? i * 2 - 2 : (i - 3) * 2 - 3, i < 3 ? 26 : 10, i == 1 ? NitrousSystems.rolled(made, 2, 14, 60) : i == 2 ? NitrousSystems.rolled(made, 3, 16, 40) : made);
            }
        }));
        at(t + 1, mc -> {
            mc.options.fov().set(42);
            aim(mc, 0.5, -59.4, 20.5, 1.6, 3.4, 6.8);
        });
        at(t + 20, mc -> shot(mc, "nitrous_01_steps"));
        at(t + 21, mc -> aim(mc, 0.5, -59.2, 26.5, 0.6, 2.2, 4.4));
        at(t + 33, mc -> shot(mc, "nitrous_02_bottles"));
        at(t + 34, mc -> aim(mc, 0.5, -59.2, 10.5, 0.6, 2.4, 4.8));
        at(t + 46, mc -> shot(mc, "nitrous_02_stages"));
        at(t + 47, mc -> mc.options.fov().set(70));
        return t + 49;
    }

    /** The bench, and its screen: rolling a pair of bottles, trying them, and drilling jets and picking a hose. */
    private static int bench(int t) {
        t = start(t);
        Fitted fresh = NitrousSystems.rolled(built("nosbottle_aluminum", ""), 2, 14, 56);
        at(t, mc -> {
            server(mc, player -> player.serverLevel().setBlockAndUpdate(BENCH, ModBlocks.NITROUS_BENCH.get().defaultBlockState().setValue(NitrousBenchBlock.FACING, Direction.NORTH)));
            hold(mc, CustomPartItem.stack(tight("nosbottle_aluminum")));
        });
        at(t + 1, mc -> aim(mc, 4.5, -59.5, 4.5, -0.8, 0.8, -1.3));
        at(t + 24, mc -> shot(mc, "nitrous_03_bench"));
        at(t + 25, mc -> {
            mc.options.hideGui = false;
            NitrousBenchScreen.open(BENCH);
        });
        at(t + 32, mc -> shot(mc, "nitrous_04_roll"));
        at(t + 33, mc -> mc.player.closeContainer());
        // As they come off the rolls, with nobody having tried them: pump them up to the mark, and let go in time.
        at(t + 34, mc -> hold(mc, CustomPartItem.stack(Fitted.tight(fresh.part()).withSetting(BottleShape.of(fresh).tested(BottleShape.Tested.NEVER).setting()))));
        at(t + 40, mc -> NitrousBenchScreen.open(BENCH));
        boolean[] seen = new boolean[1];
        for (int i = 0; i < 150; i++) {
            int n = i;
            at(t + 46 + i, mc -> {
                if (mc.screen instanceof NitrousBenchScreen screen && ProofTest.judge(screen.psi()) == BottleShape.Tested.NEVER) {
                    screen.pump(screen.willBe() < ProofTest.MARK - 14.0 && n % 100 != 99);
                    if (!seen[0] && screen.willBe() > 1200.0) {
                        seen[0] = true;
                        shot(mc, "nitrous_04_pumping");
                    }
                }
            });
        }
        at(t + 197, mc -> shot(mc, "nitrous_04_tried"));
        at(t + 198, mc -> mc.player.closeContainer());
        String[] others = {"nosjets_flared", "nosline_braided", "nosbottle_carbon", "noscontrol_progressive"};
        for (int i = 0; i < others.length; i++) {
            String id = others[i];
            at(t + 200 + i * 14, mc -> hold(mc, CustomPartItem.stack(tight(id))));
            at(t + 206 + i * 14, mc -> NitrousBenchScreen.open(BENCH));
            at(t + 212 + i * 14, mc -> shot(mc, "nitrous_04_" + id));
            at(t + 213 + i * 14, mc -> mc.player.closeContainer());
        }
        return t + 258;
    }

    /** The Jet Kit, over an engine with its hood up: three stages of it, and a lean one. */
    private static int kit(int t) {
        t = start(t, Examples.sprayed("last_laugh"), Examples.sprayed("brain_freeze"));
        at(t, mc -> {
            server(mc, player -> CARS.forEach(car -> car.openings().hood(true)));
            hold(mc, new ItemStack(ModItems.JET_KIT.get()));
            aim(mc, 0.0, -59.3, -1.0, -0.4, 1.6, -1.8);
        });
        at(t + 24, mc -> {
            mc.options.hideGui = false;
            NitrousKitScreen.openKit((CustomCar) mc.level.getEntity(CARS.getFirst().getId()));
        });
        at(t + 32, mc -> shot(mc, "nitrous_05_kit"));
        at(t + 33, mc -> {
            if (mc.screen instanceof NitrousKitScreen screen) {
                screen.turn(0, true, -12);
            }
        });
        at(t + 40, mc -> shot(mc, "nitrous_05_kit_lean"));
        at(t + 41, mc -> mc.player.closeContainer());
        at(t + 43, mc -> NitrousKitScreen.openKit((CustomCar) mc.level.getEntity(CARS.get(1).getId())));
        at(t + 50, mc -> shot(mc, "nitrous_05_kit_ramp"));
        at(t + 51, mc -> { // (in a small window, that's a page of its own)
            if (mc.screen instanceof NitrousKitScreen screen) {
                screen.children().stream().filter(each -> each instanceof net.minecraft.client.gui.components.Button button && button.getMessage().equals(net.minecraft.network.chat.Component.translatable("gui.reikocars.nitrous_kit.controller")))
                        .findFirst().ifPresent(each -> ((net.minecraft.client.gui.components.Button) each).onPress());
            }
        });
        at(t + 58, mc -> shot(mc, "nitrous_05_kit_controller"));
        at(t + 59, mc -> mc.player.closeContainer());
        return t + 61;
    }

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.sprayed();
        t = start(t, all.toArray(Examples.Wild[]::new));
        at(t, mc -> {
            server(mc, player -> CARS.forEach(car -> car.openings().hood(true)));
            mc.options.fov().set(44);
            aim(mc, 0.0, -58.9, 0.5, -2.0, 4.6, -12.5);
        });
        at(t + 26, mc -> {
            shot(mc, "nitrous_06_cars");
            server(mc, player -> CARS.forEach(car -> car.openings().hood(false)));
        });
        for (int i = 0; i < all.size(); i++) {
            double x = (i - (all.size() - 1) / 2.0) * 5.0;
            int n = i;
            boolean big = all.get(i).type() == CarType.HAULER_FRAME;
            at(t + 27 + i * 34, mc -> {
                mc.options.fov().set(60);
                aim(mc, x, -59.2, -0.2, -2.6, 1.6, -3.8);
            });
            at(t + 34 + i * 34, mc -> {
                shot(mc, "nitrous_06_car_" + n);
                server(mc, player -> CARS.get(n).openings().hood(true));
                mc.options.fov().set(30);
                aim(mc, x, big ? -58.9 : -59.3, -1.1, -1.4, 2.4, -1.9);
            });
            at(t + 50 + i * 34, mc -> {
                shot(mc, "nitrous_06_car_" + n + "_hood");
                mc.options.fov().set(44);
                aim(mc, x, -59.2, 1.5, 1.2, 2.0, 2.6);
            });
            at(t + 58 + i * 34, mc -> shot(mc, "nitrous_06_car_" + n + "_back"));
        }
        at(t + 29 + all.size() * 34, mc -> mc.options.fov().set(70));
        return t + 31 + all.size() * 34;
    }

    /** What's left without the body and the seats: from above, from the front, and from underneath. */
    private static Build bones(Build build) {
        for (PartSlot slot : build.slots()) {
            build = switch (slot.kind) {
                case ENGINE, INTAKE, PUMP, FUEL_LINES, TANK, TRANSMISSION, DRIVETRAIN, DIFFERENTIAL, SUSPENSION, RIM, TIRE, BOOST, CHARGE_PIPES, INTERCOOLER, BLOW_OFF, EXHAUST, RADIATOR, IGNITION, ALTERNATOR,
                        NITROUS, NITROUS_LINES, NITROUS_STAGE, NITROUS_CONTROLLER, PURGE, DASHBOARD -> build;
                default -> build.without(slot);
            };
        }
        return build;
    }

    private static int under(int t) {
        for (int i = 0; i < Examples.sprayed().size(); i++) {
            Examples.Wild each = Examples.sprayed().get(i);
            int n = i;
            t = start(t);
            at(t, mc -> server(mc, player -> {
                for (int k = 0; k < 2; k++) {
                    CustomCar car = custom(player.serverLevel(), each.type(), bones(each.build()), k * 6.0 - 3.0, 0.5, 180.0F);
                    car.setNoGravity(true);
                    car.setPos(car.getX(), k == 0 ? -60.0 : -57.2, car.getZ());
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> {
                mc.options.fov().set(34);
                aim(mc, -3.0, -59.5, 0.7, 2.0, 2.4, 2.9);
            });
            at(t + 20, mc -> {
                shot(mc, "nitrous_07_" + n + "_above");
                aim(mc, -3.0, -59.4, -0.9, -1.5, 1.9, -2.0);
            });
            at(t + 27, mc -> {
                shot(mc, "nitrous_07_" + n + "_front");
                aim(mc, 3.0, -56.9, 0.6, 1.8, -2.4, 2.8);
            });
            at(t + 34, mc -> shot(mc, "nitrous_07_" + n + "_under"));
            t += 36;
        }
        at(t, mc -> mc.options.fov().set(70));
        return t + 1;
    }

    /** Clearing the lines: every sort of purge, seen from outside, with somebody's thumb on the button; the lit one at night. */
    private static int purge(int t) {
        Examples.Wild laugh = Examples.sprayed("last_laugh");
        Examples.Wild freeze = Examples.sprayed("brain_freeze");
        Object[][] all = {{laugh, "purge_tower"}, {laugh, "purge_cowl"}, {laugh, "purge_fender"}, {freeze, "purge_lit"}};
        for (int i = 0; i < all.length; i++) {
            Examples.Wild car = (Examples.Wild) all[i][0];
            String id = (String) all[i][1];
            boolean night = id.equals("purge_lit");
            t = start(t, car);
            at(t, mc -> server(mc, player -> {
                player.serverLevel().setDayTime(night ? 14200 : 5000);
                CustomCar put = CARS.getFirst();
                Fitted pipes = tight(id);
                put.setBuild(put.build().with(PartSlot.PURGE, night ? pipes.withColor(0x46A0FF) : pipes));
                put.setNitrous(1.0F);
                put.spraying().setDegrees(NitrousSpec.RIGHT);
                put.setFuel(1.0E6);
                put.setCharge(1.0F);
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player.startRiding(put, true);
            }));
            at(t + 10, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                DevShowcase.turnHead(mc, 215.0F, 14.0F);
            });
            at(t + 40, mc -> ReikoCarsClient.NITROUS.setDown(true));
            at(t + 58, mc -> shot(mc, "nitrous_08_" + id));
            at(t + 59, mc -> ReikoCarsClient.NITROUS.setDown(false));
            t += 64;
        }
        at(t, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> player.serverLevel().setDayTime(5000));
        });
        return t + 1;
    }

    /** One of every sort of stage and bottle on each frame that takes them, with the hood and the fenders off. */
    private static int frames(int t) {
        List<CarType> types = Arrays.stream(CarType.values()).filter(type -> type.isCustom() && FrameKind.of(type).has(PartSlot.NITROUS_LINES)).toList();
        String[] stages = {"nosstage_plate", "nosstage_fogger", "nosstage_direct"};
        String[] engines = {"engine_i4", "engine_v8", "engine_flat4", "engine_v6", "engine_rotary", "engine_i6", "engine_v12", "engine_big_v8"};
        String[] purges = {"purge_cowl", "purge_fender", "purge_tower", "purge_lit"};
        for (int i = 0; i < types.size(); i++) {
            CarType type = types.get(i);
            int n = i;
            t = start(t);
            at(t, mc -> server(mc, player -> {
                for (int k = 0; k < 2; k++) {
                    int c = n * 2 + k;
                    Build build = Examples.of(type);
                    boolean diesel = com.reiko.cars.custom.Engines.isDiesel(build.part(PartSlot.ENGINE)) && type.isHeavyFrame();
                    FrameKind frame = FrameKind.of(type);
                    build = diesel ? build : build.with(PartSlot.ENGINE, tight(engines[c % 8])).without(PartSlot.BOOST).with(PartSlot.INTAKE, tight(c % 3 == 0 ? "intake_carburetors" : "intake_stock"));
                    Fitted bottles = built("nosbottle_" + (c % 3 == 0 ? "steel" : c % 3 == 1 ? "aluminum" : "carbon"), "bottlewarmer_blanket");
                    Fitted two = NitrousSystems.rolled(bottles, 2, 14, 50);
                    build = build.with(PartSlot.NITROUS, BottleShape.of(two).refusal(frame, two.part()) == null ? two : bottles).with(PartSlot.NITROUS_LINES, tight(k == 0 ? "nosline_braided" : "nosline_hard"));
                    for (int s = 0; s < (diesel ? 1 : 1 + c % 3); s++) {
                        build = build.with(PartSlot.STAGES.get(s), built(diesel ? "nosstage_dry" : stages[(c + s) % 3], ""));
                    }
                    build = frame.has(PartSlot.PURGE) ? build.with(PartSlot.PURGE, tight(purges[c % 4])) : build;
                    for (PartSlot off : new PartSlot[] {PartSlot.HOOD, PartSlot.FENDERS, PartSlot.FRONT_END, PartSlot.GRILLE, PartSlot.HEADLIGHTS, PartSlot.FRONT_BUMPER, PartSlot.REAR_BODY, PartSlot.ROOF, PartSlot.REAR_BUMPER, PartSlot.TAILLIGHTS}) {
                        build = build.without(off);
                    }
                    CustomCar car = custom(player.serverLevel(), type, build, k * 5.0 - 2.5, 0.5, 180.0F);
                    car.setOwner(player);
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> {
                mc.options.fov().set(34);
                boolean back = FrameKind.of(type).places("engine").getFirst().turned();
                aim(mc, 0.0, -59.4, back ? 1.6 : -0.8, 1.6, 2.9, back ? 4.6 : -4.6);
            });
            at(t + 16, mc -> {
                shot(mc, "nitrous_09_" + String.format("%02d", n) + "_" + type.id());
                aim(mc, 0.0, -59.4, type.length * 0.25, 1.2, 3.4, 5.4);
            });
            at(t + 23, mc -> shot(mc, "nitrous_09_" + String.format("%02d", n) + "_" + type.id() + "_back"));
            t += 24;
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
        String[] parts = {"nosbottle_steel", "nosstage_fogger", "nosjets_flared", "noscontrol_progressive", "purge_tower"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + i * 14, mc -> {
                DevShowcase.showPart(mc, id, CustomParts.get(id).group(), Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12 + i * 14, mc -> shot(mc, "nitrous_10_" + id));
        }
        at(t + parts.length * 14, mc -> mc.player.closeContainer());
        return t + parts.length * 14 + 4;
    }

    /** On the rollers, without a bottle on it and then with all three stages: the violet line is what it makes with them. */
    private static int dyno(int t) {
        BlockPos console = new BlockPos(3, -60, 3);
        Examples.Wild car = Examples.sprayed("last_laugh");
        t = start(t);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -2; x <= 1; x++) {
                for (int z = -4; z <= 0; z += 4) {
                    level.setBlockAndUpdate(new BlockPos(x, -60, z), ModBlocks.DYNO_ROLLERS.get().defaultBlockState());
                }
            }
            net.minecraft.world.level.block.state.BlockState state = ModBlocks.DYNO.get().defaultBlockState().setValue(com.reiko.cars.dyno.DynoBlock.FACING, Direction.SOUTH);
            level.setBlock(console, state, 3);
            ModBlocks.DYNO.get().setPlacedBy(level, console, state, player, new ItemStack(ModBlocks.DYNO.get()));
            CustomCar put = custom(level, car.type(), car.build().without(PartSlot.NITROUS), 0.2, 0.4 - car.type().length * 0.3, 180.0F);
            put.setOwner(player);
            put.setColor(car.color());
            CARS.add(put);
        }));
        at(t + 16, mc -> aim(mc, 3.5, -58.6, 3.8, 0.3, 0.3, 1.7));
        at(t + 24, mc -> {
            mc.options.hideGui = false;
            DevShowcase.press(mc, mc.options.keyUse, true);
        });
        at(t + 26, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        at(t + 36, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 238, mc -> DevShowcase.hover(mc, 4.0, 4.0));
        at(t + 244, mc -> shot(mc, "nitrous_11_dyno_before"));
        at(t + 245, mc -> server(mc, player -> CARS.getFirst().setBuild(car.build())));
        at(t + 250, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 459, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 10, mc.getWindow().getGuiScaledHeight() / 2.0 - 40));
        at(t + 462, mc -> shot(mc, "nitrous_11_dyno"));
        at(t + 463, mc -> DevShowcase.hover(mc, 4.0, 4.0));
        at(t + 467, mc -> shot(mc, "nitrous_11_dyno_clear"));
        at(t + 468, mc -> mc.player.closeContainer());
        return t + 470;
    }

    /** At the wheel, with it all going in at once. */
    private static int drive(int t) {
        t = start(t, Examples.sprayed("last_laugh"));
        at(t, mc -> server(mc, player -> {
            for (int z = -200; z <= -31; z++) {
                for (int x = -4; x <= 5; x++) {
                    player.serverLevel().setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                }
            }
            CustomCar car = CARS.getFirst();
            car.setNitrous(1.0F);
            car.spraying().setDegrees(NitrousSpec.RIGHT);
            car.setFuel(1.0E6);
            car.setCharge(1.0F);
            player.startRiding(car, true);
        }));
        at(t + 8, mc -> {
            mc.options.hideGui = false;
            DevShowcase.turnHead(mc, 180.0F, 8.0F);
        });
        at(t + 20, mc -> shot(mc, "nitrous_12_hint"));
        at(t + 21, mc -> mc.options.keyUp.setDown(true));
        at(t + 50, mc -> ReikoCarsClient.NITROUS.setDown(true));
        at(t + 58, mc -> shot(mc, "nitrous_12_filling"));
        at(t + 105, mc -> shot(mc, "nitrous_12_spraying"));
        at(t + 106, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            DevShowcase.turnHead(mc, 205.0F, 14.0F);
        });
        at(t + 112, mc -> shot(mc, "nitrous_12_from_behind"));
        at(t + 113, mc -> {
            ReikoCarsClient.NITROUS.setDown(false);
            mc.options.keyUp.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        });
        return t + 120;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1).split(",")) : List.of();
        int t = 20;
        java.util.Map<String, java.util.function.IntUnaryOperator> all = new java.util.LinkedHashMap<>();
        all.put("stands", NitrousShowcase::stands);
        all.put("bench", NitrousShowcase::bench);
        all.put("kit", NitrousShowcase::kit);
        all.put("cars", NitrousShowcase::cars);
        all.put("under", NitrousShowcase::under);
        all.put("purge", NitrousShowcase::purge);
        all.put("parts", NitrousShowcase::parts);
        all.put("frames", NitrousShowcase::frames);
        all.put("dyno", NitrousShowcase::dyno);
        all.put("drive", NitrousShowcase::drive);
        for (var each : all.entrySet()) {
            if (only.isEmpty() || only.contains(each.getKey())) {
                t = each.getValue().applyAsInt(t);
            }
        }
        at(t + 5, mc -> mc.stop());
    }
}
