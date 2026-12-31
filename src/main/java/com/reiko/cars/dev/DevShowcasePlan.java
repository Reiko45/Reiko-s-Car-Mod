package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.client.plan.PlannerScreen;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tuning.Livery;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** DEV ONLY: the build planner and the first build: {@code ./gradlew runClient -Pshowcase=plan:start}, or parts, list. */
final class DevShowcasePlan {
    private DevShowcasePlan() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        int t = 30;
        PlannerScreen.held = null;
        for (String one : only.isEmpty() ? List.of("start", "parts", "list", "pick", "steps") : only) {
            t = switch (one) {
                case "start" -> start(t);
                case "parts" -> parts(t);
                case "pick" -> pick(t);
                case "hero" -> hero(t);
                case "steps" -> steps(t);
                default -> list(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static int snap(int time, String name, Consumer<PlannerScreen> first) {
        return snap(time, 9, name, first);
    }

    private static int snap(int time, int wait, String name, Consumer<PlannerScreen> first) {
        at(time, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
            first.accept((PlannerScreen) mc.screen);
        });
        at(time + wait, mc -> shot(mc, "plan_" + name));
        return time + wait + 1;
    }

    private static Blueprint plan(Examples.Wild one) {
        return new Blueprint("", "", one.type(), one.build(), one.color(), Livery.PLAIN);
    }

    private static int start(int t) {
        at(t, mc -> PlannerScreen.open(null));
        t = snap(t + 1, 60, "start_cars", screen -> screen.showStart("CARS", false));
        t = snap(t, 60, "start_bare", screen -> screen.showStart("CARS", true));
        t = snap(t, 170, "start_ideas", screen -> screen.showStart("IDEAS", false));
        return snap(t, "start_mine", screen -> screen.showStart("MINE", false));
    }

    private static int parts(int t) {
        at(t, mc -> PlannerScreen.open(null, plan(Examples.rods().getFirst()), null));
        t = snap(t + 1, "parts_paint", screen -> PlannerScreen.look(false, 215.0F, 20.0F));
        t = snap(t, "parts_engine", screen -> screen.show(PartSlot.ENGINE, null));
        t = snap(t, "parts_try", screen -> PlannerScreen.held = CustomParts.get("engine_v8"));
        t = snap(t, "parts_refused", screen -> {
            screen.show(PartSlot.SPOILER, null);
            PlannerScreen.held = CustomParts.of(PartSlot.SPOILER.kind).getLast();
        });
        t = snap(t, "parts_rims", screen -> {
            PlannerScreen.held = null;
            screen.show(PartSlot.RIMS.getFirst(), null);
        });
        // with the mouse: the front door on the picture, then a part, then back again
        at(t, mc -> {
            PlannerScreen.look(false, 215.0F, 20.0F);
            PlannerScreen.held = null;
            for (int[] at : new int[][] {{205, 80}, {170, 100}, {270, 95}, {190, 60}}) {
                mc.screen.mouseClicked(at[0], at[1], 0);
                mc.screen.mouseReleased(at[0], at[1], 0);
                com.reiko.cars.ReikoCars.LOGGER.info("Showcase: at {},{} there's {}", at[0], at[1], ((PlannerScreen) mc.screen).picked());
            }
        });
        t = snap(t + 1, "parts_clicked", screen -> DevShowcase.hover(Minecraft.getInstance(), 190.0, 205.0));
        t = snap(t, "parts_under", screen -> {
            PlannerScreen.look(true, 215.0F, 30.0F);
            screen.show(PartSlot.EXHAUST, null);
        });
        at(t, mc -> PlannerScreen.look(false, 215.0F, 20.0F));
        return t + 1;
    }

    private static int list(int t) {
        at(t, mc -> {
            server(mc, player -> {
                Blueprint plan = plan(Examples.rods().getFirst());
                plan.build().slots().stream().limit(12).forEach(slot -> player.getInventory().add(CustomPartItem.stack(plan.build().get(slot))));
                player.getInventory().add(new ItemStack(com.reiko.cars.registry.ModItems.BLUEPRINT.get(), 3));
            });
            PlannerScreen.open(null, plan(Examples.rods().getFirst()), null);
        });
        t = snap(t + 4, "list_parts", screen -> screen.showList(false));
        return snap(t, "list_materials", screen -> screen.showList(true));
    }

    /** What the pictures in the manual and on the mod's page are cut from. */
    private static int hero(int t) {
        at(t, mc -> {
            DevShowcase.hover(mc, 2.0, 2.0);
            PlannerScreen.look(false, 215.0F, 20.0F);
            PlannerScreen.open(null, com.reiko.cars.guide.Starters.all().get(2).plan("Everyday Compact"), null);
        });
        t = snap(t + 1, "hero_warm", screen -> screen.show(PartSlot.ENGINE, null));
        t = snap(t, "hero_engine", screen -> PlannerScreen.held = CustomParts.get("engine_flat_four"));
        t = snap(t, "hero_boost", screen -> {
            screen.show(PartSlot.BOOST, null);
            PlannerScreen.held = CustomParts.get("turbo_single");
        });
        t = snap(t, "hero_spoiler", screen -> {
            PlannerScreen.look(false, 38.0F, 16.0F);
            screen.show(PartSlot.SPOILER, null);
            PlannerScreen.held = CustomParts.get("spoiler_whale");
        });
        at(t, mc -> {
            PlannerScreen.held = null;
            PlannerScreen.open(null, com.reiko.cars.guide.Starters.all().get(3).plan("First Pickup"), null);
        });
        t = snap(t + 1, "hero_list", screen -> screen.showList(true));
        at(t, mc -> PlannerScreen.look(false, 215.0F, 20.0F));
        return t + 1;
    }

    private static int pick(int t) {
        at(t, mc -> com.reiko.cars.client.guide.FirstBuildScreen.open(null));
        at(t + 30, mc -> shot(mc, "plan_pick"));
        return t + 31;
    }

    /** The first build, at a few places along the way: the panel, and the marks on the car and over the bench. */
    private static int steps(int t) {
        com.reiko.cars.guide.Starters.Starter first = com.reiko.cars.guide.Starters.all().get(1);
        Blueprint plan = first.plan("Little Runabout");
        net.minecraft.core.BlockPos bench = new net.minecraft.core.BlockPos(37, -60, -2);
        com.reiko.cars.custom.CustomCar[] car = new com.reiko.cars.custom.CustomCar[1];
        at(t, mc -> {
            mc.setScreen(null);
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                com.reiko.cars.guide.FirstBuilds.start(player, plan);
            });
            DevShowcase.aim(mc, 40.0, -59.4, 0.4, 2.0, 1.7, 3.2);
        });
        t += 50; // (the land's still coming in)
        t = look(t, "bench");
        at(t, mc -> server(mc, player -> {
            player.serverLevel().setBlockAndUpdate(bench, com.reiko.cars.registry.ModBlocks.PARTS_BENCH.get().defaultBlockState());
            player.getInventory().add(new ItemStack(com.reiko.cars.registry.ModItems.CAR_WRENCH.get()));
            player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 9));
            car[0] = DevShowcase.custom(player.serverLevel(), first.type(), com.reiko.cars.custom.Build.EMPTY, 40.0, 0.0, 0.0F);
            car[0].setColor(first.color());
            car[0].setOwner(player);
        }));
        t = look(t + 1, "make");
        List<com.reiko.cars.guide.BuildSteps.Part> parts = com.reiko.cars.guide.BuildSteps.parts(plan);
        at(t, mc -> server(mc, player -> {
            // As far as the engine, with what that takes in their pockets.
            com.reiko.cars.custom.Build build = com.reiko.cars.custom.Build.EMPTY;
            for (PartSlot slot : parts.stream().limit(2).flatMap(part -> part.slots().stream()).toList()) {
                build = build.with(slot, plan.build().get(slot));
            }
            car[0].setBuild(build);
            parts.get(2).slots().forEach(slot -> player.getInventory().add(CustomPartItem.stack(plan.build().get(slot))));
            player.getInventory().selected = 8;
        }));
        at(t + 1, mc -> mc.player.getInventory().selected = 8);
        t = look(t + 1, "fit");
        at(t, mc -> server(mc, player -> car[0].setBuild(car[0].build().with(PartSlot.ENGINE, plan.build().get(PartSlot.ENGINE).withBolts(2))
                .with(PartSlot.INTAKE, plan.build().get(PartSlot.INTAKE)).with(PartSlot.IGNITION, plan.build().get(PartSlot.IGNITION)).with(PartSlot.BATTERY, plan.build().get(PartSlot.BATTERY))
                .with(PartSlot.ALTERNATOR, plan.build().get(PartSlot.ALTERNATOR)).with(PartSlot.RADIATOR, plan.build().get(PartSlot.RADIATOR)))));
        t = look(t + 1, "tighten");
        at(t, mc -> server(mc, player -> car[0].setBuild(plan.build())));
        t = look(t + 1, "road");
        at(t, mc -> server(mc, player -> car[0].setBuild(com.reiko.cars.custom.Build.EMPTY.with(PartSlot.FRONT_SUSPENSION, plan.build().get(PartSlot.FRONT_SUSPENSION)))));
        at(t + 2, mc -> server(mc, player -> player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, who) -> new com.reiko.cars.custom.PartsBenchMenu(id, inventory,
                net.minecraft.world.inventory.ContainerLevelAccess.create(who.level(), bench)), net.minecraft.network.chat.Component.empty()))));
        at(t + 20, mc -> shot(mc, "plan_step_at_bench"));
        at(t + 21, mc -> mc.player.closeContainer());
        return t + 23;
    }

    private static int look(int t, String name) {
        at(t + 12, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(t + 14, mc -> shot(mc, "plan_step_" + name));
        return t + 15;
    }
}
