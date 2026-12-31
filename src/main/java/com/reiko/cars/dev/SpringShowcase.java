package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.springs.ClicksScreen;
import com.reiko.cars.client.springs.SpringScreen;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.springs.Clicks;
import com.reiko.cars.springs.Pick;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringPreset;
import com.reiko.cars.springs.SpringWork;
import com.reiko.cars.springs.Steel;
import com.reiko.cars.springs.What;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: springs, shocks and forks made by hand: {@code ./gradlew runClient -Pshowcase=springs:bench}, or screens, make, fill, wall, cars, bikes, ride, spanner. */
final class SpringShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private SpringShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.SPRING_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screens", "make", "fill", "wall", "cars", "bikes", "ride", "spanner") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screens" -> screens(t);
                case "make" -> make(t, SpringPreset.CORNER_CARVER.design, "springs");
                case "fill" -> make(t, SpringPreset.HOT_LAP.design, "shocks");
                case "wall" -> wall(t);
                case "cars" -> cars(t);
                case "bikes" -> bikes(t);
                case "ride" -> ride(t);
                default -> spanner(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "springs_" + name));
    }

    private static void said(String what) {
        com.reiko.cars.ReikoCars.LOGGER.info("[springs] {}", what);
    }

    private static Fitted fitted(SpringDesign design) {
        return Fitted.tight(CustomParts.get(design.part()).with(design));
    }

    private static String low(Enum<?> each) {
        return each.name().toLowerCase(Locale.ROOT);
    }

    // ---- the bench ----

    private static int bench(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.35, 0.5, 0.9, 0.8, 1.7);
        });
        snap(t + 12, "bench");
        at(t + 13, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, true), 3)));
        snap(t + 20, "bench_lit");
        at(t + 21, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, false), 3)));
        return t + 24;
    }

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static void show(int time, SpringDesign design, String name) {
        at(time, mc -> {
            ((SpringScreen) mc.screen).show(design);
            DevShowcase.hover(mc, 1.0, 1.0);
        });
        snap(time + 5, name);
    }

    /** A click on what's called that. */
    private static void press(int time, String key) {
        at(time, mc -> {
            SpringScreen screen = (SpringScreen) mc.screen;
            String name = net.minecraft.network.chat.Component.translatable("gui.reikocars.springs." + key).getString();
            var button = screen.children().stream().filter(each -> each instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible && widget.active && widget.getMessage().getString().equals(name))
                    .map(each -> (net.minecraft.client.gui.components.AbstractWidget) each).findFirst().orElse(null);
            said(key + ": " + (button != null && screen.mouseClicked(button.getX() + 4.0, button.getY() + 4.0, 0)) + ", now " + screen.design());
            screen.mouseReleased(1.0, 1.0, 0);
        });
    }

    private static int screens(int t) {
        at(t, mc -> server(mc, player -> {
            custom(player.serverLevel(), CarType.PICKUP_FRAME, Examples.sprung("bounce_house").build(), 7.0, 2.0, 0.0F).setColor(Examples.sprung("bounce_house").color());
            custom(player.serverLevel(), CarType.CAFE_FRAME, Examples.sprung("spring_chicken").build(), -5.0, 2.0, 0.0F).setColor(Examples.sprung("spring_chicken").color());
        }));
        open(t);
        t += 10;
        show(t, SpringPreset.CORNER_CARVER.design, "screen_springs");
        show(t + 6, SpringPreset.TIPTOE.design, "screen_dual");
        show(t + 12, SpringDesign.plain(What.SPRINGS).with(Pick.WIRE, 24).with(Pick.TURNS, 18).with(Pick.LENGTH, 0), "screen_no_room");
        show(t + 18, SpringDesign.plain(What.SPRINGS).with(Pick.LENGTH, 30).with(Pick.WIDTH, 0).with(Pick.STEEL, Steel.TITANIUM), "screen_bows");
        show(t + 24, SpringPreset.HOT_LAP.design, "screen_shocks");
        show(t + 30, SpringPreset.NOSEBLEED.design, "screen_lopsided");
        show(t + 36, SpringPreset.GOLD_RUSH.design, "screen_fork");
        show(t + 42, SpringPreset.BANANA.design, "screen_bike_shocks");
        at(t + 48, mc -> {
            SpringScreen screen = (SpringScreen) mc.screen;
            double[] on = screen.toClick();
            for (int i = 0; i < 3; i++) {
                String was = screen.design().toString();
                boolean took = screen.mouseClicked(on[0], on[1], 0);
                screen.mouseReleased(on[0], on[1], 0);
                said("clicks at " + (int) on[0] + ", " + (int) on[1] + ": " + took + ", changed " + !was.equals(screen.design().toString()));
            }
        });
        snap(t + 52, "screen_clicked");
        String[] keys = {"undo", "copy", "paste", "tab.springs", "copy", "tab.fork", "paste"};
        for (int i = 0; i < keys.length; i++) {
            press(t + 54 + i * 3, keys[i]);
        }
        snap(t + 54 + keys.length * 3 + 2, "screen_pasted");
        t += 54 + keys.length * 3 + 4;
        at(t, mc -> {
            mc.player.closeContainer();
            server(mc, player -> player.serverLevel().getEntitiesOfClass(CustomCar.class, new AABB(-20, -64, -20, 20, -50, 20)).forEach(CustomCar::discard));
        });
        return t + 4;
    }

    private static int make(int t, SpringDesign design, String what) {
        open(t);
        at(t + 12, mc -> {
            SpringScreen screen = (SpringScreen) mc.screen;
            screen.show(design);
            screen.start(true);
        });
        boolean[] taken = new boolean[8];
        int long_ = design.what.isDry() ? 640 : 460;
        for (int i = 14; i < long_; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof SpringScreen screen) || screen.work() == null || taken[7]) {
                    return;
                }
                SpringWork work = screen.work();
                if (work.isOver()) {
                    taken[7] = true;
                    said(what + ": " + work.score() + " " + work.verdict() + " in " + work.steps());
                    return;
                }
                int hand = work.steady(0.0F);
                screen.hand((hand & SpringWork.DOWN) != 0, (hand & 127) / (float) SpringWork.HIGH);
                int which = work.isPaused() ? -1 : switch (work.stage()) {
                    case WIND -> work.wound() > 0.55F ? 0 : -1;
                    case QUENCH -> work.isDunked() ? work.soaked() > 0.3F ? 2 : -1 : work.glow() < 0.85F ? 1 : -1;
                    case TEMPER -> work.warm() > 0.4F ? 3 : -1;
                    case FILL -> work.side() == 1 && work.level() > 0.4F ? 0 : -1;
                    case BLEED -> work.rod() > 0.5F && work.bled() > 0.2F ? 1 : -1;
                    case GAS -> work.gas() > 0.3F ? 2 : -1;
                    default -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "springs_make_" + what + "_" + (which + 1) + low(work.stage()));
                }
            });
        }
        snap(t + long_ + 4, "make_" + what + "_9done");
        at(t + long_ + 5, mc -> mc.player.closeContainer());
        return t + long_ + 8;
    }

    // ---- what there is to start from ----

    private static int wall(int t) {
        List<SpringPreset> all = List.of(SpringPreset.values());
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int k = 0; k < all.size(); k++) {
                    BlockPos back = new BlockPos(40 + k % 7, -57 - k / 7, 60);
                    level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                    var shown = new net.minecraft.world.entity.Display.ItemDisplay(net.minecraft.world.entity.EntityType.ITEM_DISPLAY, level);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    tag.putString("item_display", "gui");
                    shown.load(tag);
                    shown.getSlot(0).set(CustomPartItem.stack(fitted(all.get(k).design)));
                    shown.moveTo(back.getX() + 0.5, back.getY() + 0.5, 61.6, 180.0F, 0.0F); // (they show their backs otherwise)
                    level.addFreshEntity(shown);
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(40);
            aim(mc, 43.5, -57.5, 61.0, 0.0, 0.0, 6.4);
        });
        snap(t + 20, "wall");
        at(t + 21, mc -> {
            mc.options.fov().set(70);
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < 9; i++) {
                    player.getInventory().setItem(i, CustomPartItem.stack(fitted(all.get(i * 2 + 1).design)));
                }
                player.getInventory().setItem(9, new ItemStack(ModItems.SPRING_BENCH.get()));
                player.getInventory().setItem(10, new ItemStack(ModItems.SHOCK_SPANNER.get()));
            });
            aim(mc, 20.0, -59.0, 61.0, 0.0, 0.0, 4.4);
        });
        at(t + 26, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        for (int i = 0; i < 3; i++) {
            int slot = new int[] {3, 6, 8}[i];
            at(t + 28 + i * 6, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 80.0 + slot * 18.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 52.0));
            snap(t + 33 + i * 6, "carried_" + i);
        }
        at(t + 47, mc -> {
            mc.player.closeContainer();
            DevShowcase.showHand = true;
        });
        snap(t + 54, "in_hand");
        at(t + 55, mc -> {
            DevShowcase.showHand = false;
            server(mc, player -> player.getInventory().clearContent());
        });
        return t + 56;
    }

    // ---- on cars and motorcycles ----

    /** The whole car, and what's behind its front wheel, with that taken off. */
    private static int cars(int t) {
        List<Examples.Wild> all = Examples.sprung().stream().filter(each -> !each.type().id().matches("(adventure|chopper|cafe)_frame")).toList();
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.15, 0.2, 3.6, 1.3, 6.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 40.0 + i * 14.0, 0.0, 0.0F).setColor(all.get(i).color());
                    custom(player.serverLevel(), all.get(i).type(), all.get(i).build().without(PartSlot.TIRES.get(0)).without(PartSlot.RIMS.get(0)).without(PartSlot.TIRES.get(1)).without(PartSlot.RIMS.get(1))
                            .without(PartSlot.FENDERS), 40.0 + i * 14.0, 24.0, 0.0F).setColor(all.get(i).color());
                }
            });
            mc.options.fov().set(38);
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 24 + i * 26;
            at(now, mc -> aim(mc, x, -59.15, 0.2, 3.6, 1.3, each.type().length / 2.0 + 3.6));
            snap(now + 12, "car_" + each.id());
            at(now + 13, mc -> {
                CustomCar car = mc.level.getEntitiesOfClass(CustomCar.class, new AABB(x - 3, -64, 21, x + 3, -50, 27)).getFirst();
                Vec3 spring = car.partPosition(PartSlot.FRONT_SPRINGS);
                aim(mc, x + 0.7, spring.y, spring.z, 1.5, 0.35, 0.7);
            });
            snap(now + 24, "under_" + each.id());
        }
        at(t + 25 + all.size() * 26, mc -> mc.options.fov().set(70));
        return t + 26 + all.size() * 26;
    }

    private static int bikes(int t) {
        List<Examples.Wild> all = Examples.sprung().stream().filter(each -> each.type().id().matches("(adventure|chopper|cafe)_frame")).toList();
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.15, -40.0, 3.6, 1.3, 1.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 40.0 + i * 8.0, -40.0, 0.0F).setColor(all.get(i).color());
                }
            });
            mc.options.fov().set(38);
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 8.0;
            int now = t + 24 + i * 38;
            at(now, mc -> aim(mc, x, -59.3, -40.0, 3.3, 0.7, 1.4));
            snap(now + 12, "bike_" + each.id());
            at(now + 13, mc -> aim(mc, x, -59.35, -39.2, 1.3, 0.35, 1.3));
            snap(now + 22, "fork_" + each.id());
            at(now + 23, mc -> aim(mc, x, -59.3, -40.5, 1.6, 0.45, -1.0));
            snap(now + 34, "back_" + each.id());
        }
        at(t + 25 + all.size() * 38, mc -> mc.options.fov().set(70));
        return t + 26 + all.size() * 38;
    }

    /** From the side: getting away, going along, and stopping hard. */
    private static int ride(int t) {
        for (String id : List.of("spring_chicken", "fork_lift")) {
            Examples.Wild each = Examples.sprung(id);
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(42);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                server(mc, player -> {
                    CustomCar bike = custom(player.serverLevel(), each.type(), each.build(), 0.5, -120.0, 0.0F);
                    bike.setColor(each.color());
                    bike.setOwner(player);
                    player.startRiding(bike, true);
                });
            });
            for (int i = 10; i < 100; i++) {
                int now = i;
                at(t + i, mc -> {
                    mc.player.setYRot(90.0F);
                    mc.player.setXRot(6.0F);
                    mc.player.yRotO = mc.player.getYRot();
                    mc.options.keyUp.setDown(now > 24 && now < 74);
                    mc.options.keyJump.setDown(now >= 76);
                    if (now % 6 == 0 && mc.player.getVehicle() instanceof CustomCar bike) {
                        said(id + " at " + now + ": " + String.format(Locale.ROOT, "%.2f", bike.groundSpeed()) + ", " + bike.stance());
                    }
                });
            }
            at(t + 22, mc -> shot(mc, "springs_ride_" + id + "_0still"));
            at(t + 30, mc -> shot(mc, "springs_ride_" + id + "_1away"));
            at(t + 82, mc -> shot(mc, "springs_ride_" + id + "_2stopping"));
            at(t + 101, mc -> {
                mc.options.keyJump.setDown(false);
                server(mc, player -> {
                    var bike = player.getVehicle();
                    player.stopRiding();
                    bike.discard();
                });
            });
            t += 106;
        }
        at(t, mc -> {
            mc.options.fov().set(70);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        });
        return t + 1;
    }

    /** Clicking them round. */
    private static int spanner(int t) {
        String[] ids = {"spring_chicken", "shock_value", "bounce_house"};
        for (String id : ids) {
            Examples.Wild each = Examples.sprung(id);
            at(t, mc -> {
                mc.options.hideGui = false;
                server(mc, player -> {
                    CustomCar car = custom(player.serverLevel(), each.type(), id.equals("spring_chicken") ? each.build().with(PartSlot.REAR_SHOCKS, Clicks.turned(each.build().get(PartSlot.REAR_SHOCKS), Clicks.Which.PRELOAD, -7)) : each.build(), -40.0, 0.0, 0.0F);
                    car.setColor(each.color());
                    car.setOwner(player);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SHOCK_SPANNER.get()));
                });
                aim(mc, -40.0, -59.3, 0.0, each.type().width / 2.0 + 1.6, 0.9, 0.6);
            });
            snap(t + 14, "spanner_" + id);
            at(t + 15, mc -> ClicksScreen.open(mc.level.getEntitiesOfClass(CustomCar.class, new AABB(-46, -64, -6, -34, -50, 6)).getFirst()));
            snap(t + 20, "clicks_" + id + "_0");
            at(t + 21, mc -> {
                if (mc.screen instanceof ClicksScreen screen) {
                    boolean both = id.equals("bounce_house");
                    screen.turn(!id.equals("spring_chicken"), both ? 3 : id.equals("shock_value") ? 1 : 0, both ? -4 : 5);
                } else {
                    said("the screen's gone: " + mc.screen);
                }
            });
            snap(t + 30, "clicks_" + id + "_1");
            at(t + 31, mc -> {
                mc.setScreen(null);
                server(mc, player -> {
                    player.serverLevel().getEntitiesOfClass(CustomCar.class, new AABB(-46, -64, -6, -34, -50, 6)).forEach(CustomCar::discard);
                    player.getInventory().clearContent();
                });
            });
            t += 36;
        }
        return t;
    }
}
