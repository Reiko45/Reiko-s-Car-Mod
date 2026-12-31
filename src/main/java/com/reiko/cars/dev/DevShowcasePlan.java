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
        for (String one : only.isEmpty() ? List.of("start", "parts", "list") : only) {
            t = switch (one) {
                case "start" -> start(t);
                case "parts" -> parts(t);
                default -> list(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static int snap(int time, String name, Consumer<PlannerScreen> first) {
        at(time, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
            first.accept((PlannerScreen) mc.screen);
        });
        at(time + 9, mc -> shot(mc, "plan_" + name));
        return time + 10;
    }

    private static Blueprint plan(Examples.Wild one) {
        return new Blueprint("", "", one.type(), one.build(), one.color(), Livery.PLAIN);
    }

    private static int start(int t) {
        at(t, mc -> PlannerScreen.open(null));
        t = snap(t + 1, "start_cars", screen -> screen.showStart("CARS", false));
        t = snap(t, "start_bare", screen -> screen.showStart("CARS", true));
        t = snap(t, "start_ideas", screen -> screen.showStart("IDEAS", false));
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
}
