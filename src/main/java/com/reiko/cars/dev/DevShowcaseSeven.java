package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.client.plan.PlannerScreen;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.guide.BuildSteps;
import com.reiko.cars.guide.FirstBuilds;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.welding.Seams;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/** DEV ONLY: where headers, fuel systems, superchargers, dashboards, more axles, the planner and the first build meet: {@code ./gradlew runClient -Pshowcase=seven:hero}, or seat, plan, guide, lineup. */
final class DevShowcaseSeven {
    private static final Examples.Wild CAR = Examples.together().getFirst();

    private DevShowcaseSeven() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        PlannerScreen.held = null;
        int t = 24;
        for (String one : only.isEmpty() ? List.of("hero", "seat", "plan", "guide") : only) {
            t = switch (one) {
                case "hero" -> hero(t);
                case "seat" -> seat(t);
                case "plan" -> plan(t);
                case "lineup" -> lineup(t);
                default -> guide(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "seven_" + name));
    }

    /** The one with all of it: from three sides, and its engine from both. */
    private static int hero(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), CAR.type(), CAR.build(), 40.0, 0.0, 0.0F);
                mine[0].setColor(CAR.color());
                mine[0].setOwner(player);
            });
            aim(mc, 40.0, -59.35, 0.0, 5.4, 1.5, 6.2);
        });
        t += 50; // (the land's still coming in)
        snap(t + 16, "hero_front");
        at(t + 17, mc -> aim(mc, 40.0, -59.35, 0.0, 8.0, 0.9, 0.3));
        snap(t + 26, "hero_side");
        at(t + 27, mc -> aim(mc, 40.0, -59.35, 0.0, -5.2, 2.0, -6.2));
        snap(t + 36, "hero_rear");
        at(t + 37, mc -> {
            server(mc, player -> mine[0].openings().hood(true));
            aim(mc, 40.0, -59.2, 1.9, 1.9, 1.5, 2.6);
        });
        snap(t + 58, "hero_hood");
        at(t + 59, mc -> aim(mc, 40.0, -59.2, 1.9, -1.9, 1.5, 2.2));
        snap(t + 68, "hero_hood_right");
        at(t + 69, mc -> server(mc, player -> mine[0].setBuild(CAR.build().without(PartSlot.HOOD).without(PartSlot.FRONT_END).without(PartSlot.FENDERS).without(PartSlot.HEADLIGHTS).without(PartSlot.FRONT_BUMPER).without(PartSlot.GRILLE))));
        snap(t + 80, "hero_bare");
        at(t + 82, mc -> {
            mc.options.fov().set(70);
            server(mc, player -> mine[0].discard());
        });
        return t + 86;
    }

    /** One of each, side by side: headers, a fuel system, a supercharger, a dashboard, eight wheels, and all of it at once. */
    private static int lineup(int t) {
        List<Examples.Wild> all = List.of(Examples.axled("eight_legs"), Examples.piped().getFirst(), Examples.fed().getFirst(), CAR, Examples.driven("blowhard"), Examples.dashed().getFirst(), Examples.axled("six_shooter"));
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(30);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild one = all.get(i);
                    CustomCar car = custom(player.serverLevel(), one.type(), one.build(), 40.0 + (i - 3) * 3.4, 160.0 - Math.abs(i - 3) * 0.9, 0.0F);
                    car.setColor(one.color());
                    car.setOwner(player);
                }
            });
            aim(mc, 40.0, -59.2, 159.2, 3.0, 4.6, 25.0);
        });
        snap(t + 70, "lineup");
        at(t + 71, mc -> aim(mc, 40.0, -59.2, 160.0, -13.0, 4.6, 15.0));
        snap(t + 90, "lineup_left");
        at(t + 92, mc -> mc.options.fov().set(70));
        return t + 94;
    }

    /** At the wheel: what's on its dashboard, and what that says with a foot down. */
    private static int seat(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), CAR.type(), CAR.build(), 0.5, 80.0, 0.0F);
                mine[0].setColor(CAR.color());
                mine[0].setOwner(player);
                mine[0].setFuel(1.0E9);
                mine[0].setCharge(1.0F);
                player.startRiding(mine[0], true);
            });
        });
        at(t + 8, mc -> {
            mc.player.setXRot(16.0F);
            mc.player.setYRot(0.0F);
        });
        snap(t + 30, "seat_still");
        at(t + 31, mc -> mc.options.keyUp.setDown(true));
        snap(t + 62, "seat_going");
        at(t + 64, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.hideGui = true;
            server(mc, player -> {
                player.stopRiding();
                mine[0].discard();
            });
        });
        return t + 68;
    }

    private static int screen(int time, String name, Consumer<PlannerScreen> first) {
        at(time, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
            first.accept((PlannerScreen) mc.screen);
        });
        at(time + 12, mc -> shot(mc, "seven_plan_" + name));
        return time + 13;
    }

    /** What's new in the planner: headers that are drawn up already, dashboards, more axles, and a longer frame. */
    private static int plan(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            DevShowcase.hover(mc, 2.0, 2.0);
            PlannerScreen.look(false, 215.0F, 20.0F);
            PlannerScreen.open(null, new Blueprint("All Hands", "", CAR.type(), CAR.build(), CAR.color(), Livery.PLAIN), null);
        });
        t = screen(t + 1, "all_hands", screen -> screen.show(PartSlot.BOOST, null));
        t = screen(t, "headers", screen -> {
            screen.show(PartSlot.HEADERS, null);
            PlannerScreen.held = Planner.ready(CAR.build(), PartKind.HEADERS).getLast();
        });
        t = screen(t, "dash", screen -> {
            screen.show(PartSlot.DASHBOARD, null);
            PlannerScreen.held = Planner.ready(CAR.build(), PartKind.DASHBOARD).get(6);
        });
        t = screen(t, "axle", screen -> {
            screen.show(PartSlot.EXTRA_AXLE_2, null);
            PlannerScreen.held = CustomParts.get("xaxle_tag");
        });
        t = screen(t, "carburetor", screen -> {
            PlannerScreen.held = null;
            screen.show(PartSlot.INTAKE, null);
        });
        at(t, mc -> PlannerScreen.open(null, new Blueprint("Longer", "", com.reiko.cars.car.CarType.PICKUP_FRAME, Examples.of(com.reiko.cars.car.CarType.PICKUP_FRAME), 0xB3261E, Livery.PLAIN), null));
        t = screen(t + 1, "frame", screen -> screen.showFrame(0));
        t = screen(t, "frame_longer", screen -> screen.showFrame(2));
        t = screen(t, "frame_axle", screen -> {
            screen.show(PartSlot.EXTRA_AXLE_1, null);
            PlannerScreen.held = CustomParts.get("xaxle_drive");
        });
        at(t, mc -> {
            PlannerScreen.held = null;
            mc.setScreen(null);
        });
        return t + 2;
    }

    private static int look(int t, String name) {
        snap(t + 14, "guide_" + name);
        return t + 15;
    }

    private static Build upTo(Blueprint plan, int parts) {
        Build build = Build.EMPTY.withWork(plan.build().work());
        for (PartSlot slot : BuildSteps.parts(plan).stream().limit(parts).flatMap(part -> part.slots().stream()).toList()) {
            build = build.with(slot, plan.build().get(slot));
        }
        return build;
    }

    /** What's new in the first build: a frame that's made longer, an engine that's put together on its stand, and what's made at benches of its own. */
    private static int guide(int t) {
        Blueprint plan = new Blueprint("All Hands", "", CAR.type(), CAR.build(), CAR.color(), Livery.PLAIN);
        BlockPos stand = new BlockPos(37, -60, -1);
        CustomCar[] car = new CustomCar[1];
        Metalwork whole = CAR.build().work();
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                FirstBuilds.start(player, plan);
                player.serverLevel().setBlockAndUpdate(new BlockPos(37, -60, -4), ModBlocks.PARTS_BENCH.get().defaultBlockState());
                car[0] = custom(player.serverLevel(), CAR.type(), Build.EMPTY, 40.0, 0.0, 0.0F);
                car[0].setColor(CAR.color());
                car[0].setOwner(player);
                player.getInventory().add(new ItemStack(ModItems.CAR_WRENCH.get()));
                player.getInventory().add(new ItemStack(ModItems.ANGLE_GRINDER.get()));
                player.getInventory().add(new ItemStack(ModItems.BODY_SECTION.get(), 2));
            });
            aim(mc, 39.0, -59.4, 0.0, 3.4, 1.7, 3.6);
        });
        t = look(t + 50, "cut");
        at(t, mc -> server(mc, player -> car[0].setBuild(car[0].build().withWork(car[0].build().work().with(Metalwork.Seam.MIDDLE, Seams.indexes(car[0].frame(), car[0].build(), Metalwork.Seam.MIDDLE), Metalwork.CUT)))));
        t = look(t, "let_in");
        at(t, mc -> server(mc, player -> car[0].setBuild(java.util.Objects.requireNonNull(Planner.longer(car[0].frame(), car[0].build(), whole.form().stretch() / Metalwork.SECTION)))));
        t = look(t, "weld");
        // Its engine, half built up on the stand.
        List<BuildSteps.Part> parts = BuildSteps.parts(plan);
        int engine = 0;
        while (!parts.get(engine).slots().contains(PartSlot.ENGINE)) {
            engine++;
        }
        int before = engine;
        at(t, mc -> server(mc, player -> {
            car[0].setBuild(upTo(plan, before));
            Fitted block = CAR.build().get(PartSlot.ENGINE);
            block.inside().fitted().forEach(each -> player.getInventory().add(CustomPartItem.stack(each)));
            player.getInventory().add(CustomPartItem.stack(block.withInside(Build.EMPTY)));
        }));
        t = look(t, "stand");
        at(t, mc -> {
            server(mc, player -> {
                player.serverLevel().setBlockAndUpdate(stand, ModBlocks.ENGINE_STAND.get().defaultBlockState());
                Fitted block = CAR.build().get(PartSlot.ENGINE);
                Build half = block.inside();
                for (PartSlot slot : List.of(PartSlot.HEADS, PartSlot.VALVETRAIN, PartSlot.COVERS, PartSlot.CAMSHAFT)) {
                    half = half.without(slot);
                }
                ((EngineStandBlockEntity) player.level().getBlockEntity(stand)).put(CustomPartItem.stack(block.withInside(half)));
            });
            aim(mc, 37.5, -59.0, -0.6, 1.6, 1.2, 2.4);
        });
        t = look(t, "fit_in");
        at(t, mc -> {
            server(mc, player -> {
                player.getInventory().clearContent();
                player.getInventory().add(new ItemStack(ModItems.CAR_WRENCH.get()));
                Build build = CAR.build().without(PartSlot.HEADERS).without(PartSlot.HOOD);
                car[0].setBuild(build);
            });
            aim(mc, 39.0, -59.4, 0.0, 3.4, 1.7, 3.6);
        });
        t = look(t, "make_own");
        // And wheels that somebody made.
        Examples.Wild own = Examples.handmade().getFirst();
        Blueprint other = new Blueprint("No Half Measures", "", own.type(), own.build(), own.color(), Livery.PLAIN);
        at(t, mc -> server(mc, player -> {
            car[0].discard();
            FirstBuilds.start(player, other);
            car[0] = custom(player.serverLevel(), own.type(), Build.EMPTY.withWork(Metalwork.of(own.build().work().form().design(), false)), 40.0, 0.0, 0.0F);
            car[0].setColor(own.color());
            car[0].setOwner(player);
        }));
        t = look(t, "joints");
        at(t, mc -> server(mc, player -> {
            Build build = Build.EMPTY.withWork(own.build().work());
            for (BuildSteps.Part part : BuildSteps.parts(other)) {
                if (part.chapter() != BuildSteps.Chapter.GEAR) {
                    break;
                }
                for (PartSlot slot : part.slots()) {
                    build = build.with(slot, own.build().get(slot));
                }
            }
            car[0].setBuild(build);
            for (PartSlot slot : PartSlot.of(PartKind.RIM)) {
                CustomPart rim = own.build().part(slot);
                if (rim != null) {
                    player.getInventory().add(CustomPartItem.stack(own.build().get(slot)));
                    player.getInventory().add(CustomPartItem.stack(own.build().get(slot.wheelmate())));
                }
            }
        }));
        t = look(t, "mount_tire");
        at(t, mc -> server(mc, player -> {
            car[0].discard();
            FirstBuilds.handle(player, new com.reiko.cars.network.FirstBuildPayload(com.reiko.cars.network.FirstBuildPayload.STOP, ""));
            player.setGameMode(GameType.CREATIVE);
        }));
        return t + 4;
    }
}
