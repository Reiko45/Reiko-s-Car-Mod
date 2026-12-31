package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameTableBlock;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.client.chassis.FrameTableScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Big rigs and buses of people's own: ./gradlew runClient -Pshowcase=ownrigs (or ownrigs:hero, screens, weld, tow, stop, guide, bare, templates, lineup, or any one's id, then + for its frame). */
final class OwnRigShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final List<net.minecraft.world.entity.Entity> TOWED = new ArrayList<>();

    private OwnRigShowcase() {
    }

    static void script(List<String> what) {
        int t = 30;
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                for (int x = -34; x <= 34; x++) {
                    for (int z = -18; z <= 18; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                player.getInventory().clearContent();
            });
        });
        for (String one : what) {
            t = switch (one) {
                case "templates" -> templates(t);
                case "screens" -> screens(t);
                case "bare" -> all(t, true);
                case "hero" -> hero(t);
                case "weld" -> weld(t);
                case "tow" -> tow(t);
                case "stop" -> stop(t);
                case "guide" -> guide(t);
                case "lineup" -> all(t, false);
                default -> one(t, one.replace("+", ""), one.endsWith("+"));
            };
        }
        at(t + 10, mc -> mc.stop());
    }

    private static void clear() {
        CARS.forEach(CustomCar::discard);
        CARS.clear();
        TOWED.forEach(net.minecraft.world.entity.Entity::discard);
        TOWED.clear();
    }

    private static void put(ServerLevel level, Examples.Wild one, boolean bare, double x, double z, float yaw) {
        CustomCar car = custom(level, one.type(), bare ? Build.EMPTY.withWork(one.build().work()) : one.build(), x, z, yaw);
        car.setColor(one.color());
        CARS.add(car);
    }

    private static FrameTableScreen screen(Minecraft mc) {
        return (FrameTableScreen) mc.screen;
    }

    /** The Frame Table with some of them on it; one pulled about by its dots; and every kind there is, by clicking on that. */
    private static int screens(int t) {
        BlockPos table = new BlockPos(0, -60, 0);
        at(t, mc -> server(mc, player -> {
            clear();
            player.moveTo(0.5, -60.0, -1.5);
            for (FrameDesign.Metal metal : FrameDesign.Metal.values()) {
                player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(metal), 64));
            }
            player.serverLevel().setBlockAndUpdate(table, ModBlocks.FRAME_TABLE.get().defaultBlockState().setValue(FrameTableBlock.FACING, Direction.NORTH));
            FrameTableMenu.open(player, (FrameTableBlockEntity) player.serverLevel().getBlockEntity(table));
        }));
        t += 14;
        Object[][] shown = {{"tubes", "mile_eater", 3, 0, 0, 0}, {"lines_side", "mile_eater", 0, 4, 0, 0}, {"lines_top", "streamliner", 1, 4, 0, 0}, {"lines_3d", "night_owl", 3, 4, 0, 0},
                {"sizes", "streamliner", 3, 2, 0, 0}, {"body", "moving_day", 3, 1, 0, 0}, {"twist", "streamliner", 3, 3, 1, 1}, {"load", "mile_eater", 0, 3, 1, 2}};
        for (Object[] one : shown) {
            FrameDesign design = Examples.rig((String) one[1]).build().work().form().design();
            at(t, mc -> screen(mc).demo(design, (int) one[2], (int) one[3], (int) one[4], (int) one[5]));
            at(t + 5, mc -> shot(mc, "ownrigs_3_" + one[0]));
            t += 6;
        }
        FrameDesign plain = FrameDesign.blank(CarType.LONG_NOSE_FRAME);
        at(t, mc -> screen(mc).demo(FrameTemplate.LADDER.on(plain), 0, 4, 0, 0));
        at(t + 4, mc -> {
            screen(mc).demoPull("hood_tip", 0.0, 12.0);
            screen(mc).demoPull("roof_front", 10.0, 6.0);
            screen(mc).demoPull("roof_tail", 0.0, -14.0);
            ReikoCars.LOGGER.info("LOOK pulled to {}", java.util.Arrays.toString(screen(mc).demoDesign().sizes()));
        });
        at(t + 8, mc -> shot(mc, "ownrigs_3_pulled"));
        t += 9;
        for (int i = 0; i < 4; i++) {
            int now = i;
            at(t, mc -> {
                if (now == 0) {
                    screen(mc).demo(FrameTableBlockEntity.fresh(), 3, 1, 0, 0);
                } else {
                    screen(mc).demoStep(0);
                }
            });
            at(t + 5, mc -> shot(mc, "ownrigs_3_kind_" + now));
            t += 6;
        }
        at(t, mc -> mc.player.closeContainer());
        at(t + 1, mc -> server(mc, player -> player.serverLevel().removeBlock(table, false)));
        return t + 2;
    }

    /** All of them side by side, from the front and from behind. */
    private static int all(int t, boolean bare) {
        List<Examples.Wild> all = Examples.rigs();
        at(t, mc -> server(mc, player -> {
            clear();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            for (int i = 0; i < all.size(); i++) {
                put(player.serverLevel(), all.get(i), bare, (i - (all.size() - 1) / 2.0) * 4.2, 0.0, 180.0F);
            }
        }));
        at(t + 1, mc -> aim(mc, 0.0, -58.8, 0.0, -7.0, 5.0, -14.0));
        at(t + 30, mc -> shot(mc, "ownrigs_1_" + (bare ? "bare" : "all") + "_front"));
        at(t + 31, mc -> aim(mc, 0.0, -58.8, 0.0, 8.0, 5.5, 14.0));
        at(t + 41, mc -> shot(mc, "ownrigs_1_" + (bare ? "bare" : "all") + "_back"));
        return t + 42;
    }

    /** One, from three sides. */
    private static int one(int t, String id, boolean bare) {
        Examples.Wild one = Examples.rig(id);
        at(t, mc -> server(mc, player -> {
            clear();
            put(player.serverLevel(), one, bare, 0.0, 0.0, 180.0F);
        }));
        double[][] from = {{-4.6, 1.8, -6.2}, {-8.4, 0.9, 0.0}, {4.4, 2.2, 6.4}};
        at(t + 1, mc -> aim(mc, 0.0, -58.7, 0.0, from[0][0], from[0][1], from[0][2]));
        t += 22;
        for (int i = 0; i < 3; i++) {
            int now = i;
            at(t, mc -> shot(mc, "ownrigs_2_" + id + (bare ? "_bare" : "") + "_" + now));
            if (i < 2) {
                at(t + 1, mc -> aim(mc, 0.0, -58.7, 0.0, from[now + 1][0], from[now + 1][1], from[now + 1][2]));
            }
            t += i < 2 ? 9 : 1;
        }
        return t;
    }

    /** Each way to lay the tubes out, on a long nose's and a school bus's. */
    private static int templates(int t) {
        FrameTemplate[] all = {FrameTemplate.LADDER, FrameTemplate.PERIMETER, FrameTemplate.BACKBONE, FrameTemplate.SPACE, FrameTemplate.CAGED};
        for (CarType type : new CarType[] {CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME}) {
            FrameDesign shape = FrameDesign.of("", FrameDesign.Metal.STEEL, 0, type, type, type, false, new int[0], List.of(), List.of());
            at(t, mc -> server(mc, player -> {
                clear();
                for (int i = 0; i < all.length; i++) {
                    FrameDesign design = all[i].on(shape);
                    CARS.add(custom(player.serverLevel(), design.type(), Build.EMPTY.withWork(Metalwork.of(design, true)), (i - 2.0) * 3.6, 0.0, 180.0F));
                }
            }));
            at(t + 1, mc -> aim(mc, 0.0, -59.2, 0.5, -5.0, 6.0, -8.5));
            at(t + 28, mc -> shot(mc, "ownrigs_0_templates_" + type.id()));
            t += 30;
        }
        return t;
    }

    /** The six of them parked for a picture. */
    private static int hero(int t) {
        double[][] at = {{4.4, -5.0, 222.0}, {-0.6, -3.4, 214.0}, {-5.6, -4.6, 202.0}, {9.0, 0.6, 232.0}, {3.4, 3.4, 226.0}, {-7.6, 3.2, 206.0}};
        String[] ids = {"mile_eater", "night_owl", "recess", "low_profile", "moving_day", "streamliner"};
        at(t, mc -> server(mc, player -> {
            clear();
            for (int i = 0; i < ids.length; i++) {
                put(player.serverLevel(), Examples.rig(ids[i]), false, at[i][0], at[i][1], (float) at[i][2]);
            }
        }));
        at(t + 1, mc -> aim(mc, 0.2, -58.8, -2.2, 0.4, 3.4, -12.6));
        at(t + 40, mc -> shot(mc, "ownrigs_4_hero"));
        return t + 42;
    }

    /** A frame that's only tacked, and somebody at its joints with a welder. */
    private static int weld(int t) {
        Examples.Wild one = Examples.rig("mile_eater");
        FrameDesign design = one.build().work().form().design();
        at(t, mc -> {
            DevShowcase.showHand = true;
            mc.options.hideGui = false;
            server(mc, player -> {
                clear();
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                CARS.add(custom(player.serverLevel(), one.type(), Build.EMPTY.withWork(Metalwork.of(design, false)), 0.0, 0.0, 180.0F));
                player.getInventory().clearContent();
                player.getInventory().setItem(8, new ItemStack(com.reiko.cars.registry.ModItems.WELDING_ROD.get(), 64));
            });
        });
        FrameShowcase.hold(t + 2, new ItemStack(com.reiko.cars.registry.ModItems.WELDER.get()));
        at(t + 3, mc -> {
            for (net.minecraft.world.entity.Entity entity : mc.level.entitiesForRendering()) {
                if (entity instanceof CustomCar frame) {
                    float[] bit = com.reiko.cars.welding.Seams.of(frame.layout(), Metalwork.Seam.JOINTS).getFirst().bits().getFirst().at(0.5F);
                    net.minecraft.world.phys.Vec3 to = com.reiko.cars.custom.PartPicker.Spot.of(frame).toWorld(bit);
                    aim(mc, to.x, to.y, to.z, 1.1, 1.3, -1.5);
                }
            }
        });
        at(t + 24, mc -> shot(mc, "ownrigs_5_tacked"));
        FrameShowcase.press(t + 26, t + 50);
        at(t + 40, mc -> shot(mc, "ownrigs_5_welding"));
        at(t + 58, mc -> {
            DevShowcase.showHand = false;
            mc.options.hideGui = true;
        });
        return t + 60;
    }

    /** Two of them with what they pull. */
    private static int tow(int t) {
        String[][] pairs = {{"night_owl", "reefer"}, {"moving_day", "lowboy"}};
        for (String[] pair : pairs) {
            at(t, mc -> server(mc, player -> {
                clear();
                put(player.serverLevel(), Examples.rig(pair[0]), false, 0.0, -6.0, 180.0F);
                CustomCar rig = CARS.getFirst();
                com.reiko.cars.custom.ExampleTrailers.Example one = com.reiko.cars.custom.ExampleTrailers.get(pair[1]);
                com.reiko.cars.custom.CustomTrailer behind = (com.reiko.cars.custom.CustomTrailer) com.reiko.cars.registry.ModEntities.trailer(one.type()).create(player.serverLevel());
                behind.setBuild(one.build());
                behind.setColor(one.color());
                net.minecraft.world.phys.Vec3 at = rig.hitchPoint(one.type()).subtract(rig.forward().scale(behind.couplerForward()));
                behind.moveTo(at.x, at.y, at.z, rig.getYRot(), 0.0F);
                player.serverLevel().addFreshEntity(behind);
                behind.startRiding(rig, true);
                TOWED.add(behind);
            }));
            at(t + 1, mc -> aim(mc, 0.0, -58.6, -2.0, -8.0, 1.6, -8.6));
            at(t + 34, mc -> shot(mc, "ownrigs_6_" + pair[0]));
            at(t + 35, mc -> aim(mc, 0.0, -59.0, -2.6, -5.0, 1.2, -1.6));
            at(t + 45, mc -> shot(mc, "ownrigs_6_" + pair[0] + "_close"));
            at(t + 46, mc -> server(mc, player -> clear()));
            t += 48;
        }
        return t;
    }

    /** A drawn bus at a stop with its door open, and what's inside. */
    private static int stop(int t) {
        at(t, mc -> server(mc, player -> {
            clear();
            put(player.serverLevel(), Examples.rig("recess"), false, 0.0, 0.0, 180.0F);
            net.minecraft.world.level.block.state.BlockState sign = ModBlocks.BUS_STOP_SIGN.get().defaultBlockState();
            player.serverLevel().setBlockAndUpdate(new BlockPos(-3, -60, -4), sign);
        }));
        at(t + 20, mc -> server(mc, player -> CARS.getFirst().openForRiders()));
        at(t + 21, mc -> aim(mc, -0.6, -58.8, -1.2, -4.8, 1.0, -5.0));
        at(t + 46, mc -> shot(mc, "ownrigs_7_stop"));
        at(t + 47, mc -> server(mc, player -> {
            player.serverLevel().removeBlock(new BlockPos(-3, -60, -4), false);
            clear();
        }));
        return t + 49;
    }

    private static int guide(int t) {
        for (int i = 0; i < 6; i++) {
            int page = i * 2;
            at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(ReikoCars.id("car_manual"), ReikoCars.id("custom/own_rigs"), page));
            at(t + 6, mc -> shot(mc, "ownrigs_8_guide_" + page));
            t += 7;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 1;
    }
}
