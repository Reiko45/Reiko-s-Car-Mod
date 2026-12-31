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
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.guide.BuildSteps;
import com.reiko.cars.guide.FirstBuilds;
import com.reiko.cars.key.KeyPreset;
import com.reiko.cars.key.Teeth;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/**
 * DEV ONLY: where keys, steering wheels, engine blocks, grilles, bumpers and spoilers, nitrous and cooling meet, all made by hand:
 * {@code ./gradlew runClient -Pshowcase=byhand:hero}, or seat, plan, guide, lineup.
 */
final class DevShowcaseByHand {
    private static final Examples.Wild CAR = Examples.together().get(1);

    private DevShowcaseByHand() {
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
        for (String one : only.isEmpty() ? List.of("hero", "seat", "plan", "guide", "lineup") : only) {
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
        at(time, mc -> shot(mc, "byhand_" + name));
    }

    /** The one with all of it: from three sides, and under its hood. */
    private static int hero(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.fov().set(38);
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), CAR.type(), CAR.build(), 40.0, 0.0, 0.0F);
                mine[0].setColor(CAR.color());
                mine[0].setOwner(player);
            });
            aim(mc, 40.0, -59.45, 0.2, 4.2, 1.3, 5.2);
        });
        t += 50; // (the land's still coming in)
        snap(t + 16, "hero_front");
        at(t + 17, mc -> aim(mc, 40.0, -59.45, 0.0, 6.6, 0.9, 0.3));
        snap(t + 26, "hero_side");
        at(t + 27, mc -> aim(mc, 40.0, -59.45, -0.2, -4.0, 1.7, -5.2));
        snap(t + 36, "hero_rear");
        at(t + 37, mc -> {
            server(mc, player -> mine[0].openings().hood(true));
            aim(mc, 40.0, -59.3, 1.4, 1.5, 1.7, 2.4);
        });
        snap(t + 58, "hero_hood");
        at(t + 59, mc -> server(mc, player -> mine[0].setBuild(CAR.build().without(PartSlot.HOOD).without(PartSlot.FENDERS))));
        snap(t + 70, "hero_engine");
        at(t + 71, mc -> aim(mc, 40.0, -59.3, 1.4, -1.9, 1.3, 2.0));
        snap(t + 80, "hero_engine_right");
        at(t + 82, mc -> {
            mc.options.fov().set(70);
            server(mc, player -> mine[0].discard());
        });
        return t + 86;
    }

    /** At the wheel, with a key of its own in the ignition: standing still, and going. */
    private static int seat(int t) {
        CustomCar[] mine = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                mine[0] = custom(player.serverLevel(), CAR.type(), CAR.build(), 0.5, 80.0, 0.0F);
                mine[0].setColor(CAR.color());
                mine[0].setOwner(player);
                mine[0].setLockCode(Teeth.lock(Teeth.of(3, 6, 2, 5, 7, 1, 4)));
                mine[0].setFuel(1.0E9);
                mine[0].setCharge(1.0F);
                mine[0].setNitrous(1.0F);
                player.getInventory().setItem(player.getInventory().selected, KeysShowcase.key(mine[0], KeyPreset.GRAND_TOURER.design));
                player.startRiding(mine[0], true);
            });
        });
        at(t + 8, mc -> {
            mc.player.setXRot(26.0F);
            mc.player.setYRot(4.0F);
        });
        snap(t + 30, "seat_still");
        at(t + 31, mc -> mc.options.keyUp.setDown(true));
        snap(t + 70, "seat_going");
        at(t + 72, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.hideGui = true;
            server(mc, player -> {
                player.stopRiding();
                player.getInventory().clearContent();
                mine[0].discard();
            });
        });
        return t + 76;
    }

    private static int screen(int time, String name, Consumer<PlannerScreen> first) {
        at(time, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
            first.accept((PlannerScreen) mc.screen);
        });
        at(time + 12, mc -> shot(mc, "byhand_plan_" + name));
        return time + 13;
    }

    /** What's new in the planner: what people make themselves, those that are drawn up already. */
    private static int plan(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            DevShowcase.hover(mc, 2.0, 2.0);
            PlannerScreen.look(false, 215.0F, 20.0F);
            PlannerScreen.open(null, new Blueprint("Sum of Its Parts", "", CAR.type(), CAR.build(), CAR.color(), Livery.PLAIN), null);
        });
        t++;
        for (PartSlot slot : List.of(PartSlot.ENGINE, PartSlot.GRILLE, PartSlot.SPOILER, PartSlot.STEERING_WHEEL, PartSlot.SHIFTER, PartSlot.NITROUS, PartSlot.RADIATOR)) {
            t = screen(t, slot.name().toLowerCase(java.util.Locale.ROOT), screen -> {
                screen.show(slot, null);
                PlannerScreen.held = Planner.ready(CAR.build(), slot.kind).stream().filter(part -> FrameKind.of(CAR.type()).takes(slot, part)).reduce((a, b) -> b).orElse(null);
            });
        }
        at(t, mc -> {
            PlannerScreen.held = null;
            mc.setScreen(null);
        });
        return t + 2;
    }

    /** What the first build says about each of what's made at a bench of its own, one after the other. */
    private static int guide(int t) {
        Blueprint plan = new Blueprint("Sum of Its Parts", "", CAR.type(), CAR.build(), CAR.color(), Livery.PLAIN);
        CustomCar[] car = new CustomCar[1];
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                FirstBuilds.start(player, plan);
                car[0] = custom(player.serverLevel(), CAR.type(), Build.EMPTY, 40.0, 0.0, 0.0F);
                car[0].setColor(CAR.color());
                car[0].setOwner(player);
                player.getInventory().add(new ItemStack(ModItems.CAR_WRENCH.get()));
            });
            aim(mc, 39.0, -59.4, 0.0, 3.0, 1.6, 3.4);
        });
        t += 50;
        List<BuildSteps.Part> parts = BuildSteps.parts(plan);
        for (PartSlot wanted : List.of(PartSlot.ENGINE, PartSlot.NITROUS, PartSlot.STAGES.getFirst(), PartSlot.GRILLE, PartSlot.STEERING_WHEEL)) {
            at(t, mc -> server(mc, player -> {
                Build build = Build.EMPTY.withWork(plan.build().work());
                for (BuildSteps.Part part : parts) {
                    if (part.slots().contains(wanted)) {
                        break;
                    }
                    for (PartSlot slot : part.slots()) {
                        build = build.with(slot, plan.build().get(slot));
                    }
                }
                car[0].setBuild(build);
            }));
            snap(t + 14, "guide_" + wanted.name().toLowerCase(java.util.Locale.ROOT));
            t += 15;
        }
        at(t, mc -> server(mc, player -> {
            car[0].discard();
            FirstBuilds.handle(player, new com.reiko.cars.network.FirstBuildPayload(com.reiko.cars.network.FirstBuildPayload.STOP, ""));
            player.getInventory().clearContent();
            player.setGameMode(GameType.CREATIVE);
        }));
        return t + 4;
    }

    /** One of each, side by side, with the one that's got all of it in the middle. */
    private static int lineup(int t) {
        List<Examples.Wild> all = List.of(Examples.held("old_flame"), Examples.kitted("all_smiles"), Examples.cast("sweet_sixteen"), CAR, Examples.sprayed("last_laugh"), Examples.kitted("stuck_to_it"), Examples.held("white_knuckles"));
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(30);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild one = all.get(i);
                    CustomCar car = custom(player.serverLevel(), one.type(), one.build(), 40.0 + (i - 3) * 3.2, 160.0 - Math.abs(i - 3) * 0.9, 0.0F);
                    car.setColor(one.color());
                    car.setOwner(player);
                }
            });
            aim(mc, 40.0, -59.2, 159.2, 3.0, 4.6, 25.0);
        });
        snap(t + 70, "lineup");
        at(t + 72, mc -> mc.options.fov().set(70));
        return t + 74;
    }
}
