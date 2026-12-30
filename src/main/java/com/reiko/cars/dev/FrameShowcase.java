package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.chassis.Drafting;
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
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.welding.Seams;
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
import net.minecraft.world.phys.Vec3;

/** Frames of people's own: ./gradlew runClient -Pshowcase=frames (or frames:table, screens, weld, bare, cars, hero). */
final class FrameShowcase {
    private static final BlockPos TABLE = new BlockPos(0, -60, 0);
    private static final List<CustomCar> CARS = new ArrayList<>();

    private FrameShowcase() {
    }

    static void script(List<String> what) {
        int t = 30;
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                for (int x = -24; x <= 24; x++) {
                    for (int z = -14; z <= 14; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                player.getInventory().clearContent();
            });
        });
        for (String one : what) {
            t = switch (one) {
                case "table" -> table(t);
                case "screens" -> screens(t);
                case "weld" -> weld(t);
                case "bare" -> row(t, "bare", true);
                case "hero" -> hero(t);
                default -> row(t, "car", false);
            };
        }
        at(t + 10, mc -> mc.stop());
    }

    private static void clear() {
        CARS.forEach(CustomCar::discard);
        CARS.clear();
    }

    private static FrameTableBlockEntity put(ServerLevel level) {
        level.setBlockAndUpdate(TABLE, ModBlocks.FRAME_TABLE.get().defaultBlockState().setValue(FrameTableBlock.FACING, Direction.NORTH));
        return (FrameTableBlockEntity) level.getBlockEntity(TABLE);
    }

    private static FrameTableScreen screen(Minecraft mc) {
        return (FrameTableScreen) mc.screen;
    }

    /** The table with a model on it. */
    private static int table(int t) {
        at(t, mc -> server(mc, player -> {
            clear();
            FrameTableBlockEntity table = put(player.serverLevel());
            for (FrameDesign.Metal metal : FrameDesign.Metal.values()) {
                player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(metal), 48));
            }
            FrameTableMenu.open(player, table);
        }));
        at(t + 14, mc -> screen(mc).demo(FrameTemplate.CAGED.on(FrameTableBlockEntity.fresh()), 3, 0, 0, 0));
        at(t + 30, mc -> mc.player.closeContainer());
        at(t + 31, mc -> aim(mc, 0.5, -59.2, 0.5, -1.1, 0.8, -1.5));
        at(t + 50, mc -> shot(mc, "frames_01_table"));
        return t + 52;
    }

    /** Its screen, page by page and from all round. */
    private static int screens(int t) {
        at(t, mc -> server(mc, player -> {
            clear();
            for (FrameDesign.Metal metal : FrameDesign.Metal.values()) {
                player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(metal), 48));
            }
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            FrameTableMenu.open(player, put(player.serverLevel()));
        }));
        at(t + 14, mc -> shot(mc, "frames_02_fresh"));
        t += 16;
        Object[][] shown = {
                {"tubes_3d", Examples.own("featherweight"), 3, 0, 0, 0}, {"side", Examples.own("backdraft"), 0, 0, 0, 0}, {"top", Examples.own("backdraft"), 1, 1, 1, 0},
                {"front", Examples.own("tall_order"), 2, 2, 1, 0}, {"sizes", Examples.own("long_night"), 3, 2, 0, 0}, {"twist", Examples.own("featherweight"), 3, 3, 2, 1},
                {"load", Examples.own("workhorse"), 3, 3, 2, 2}, {"caged", Examples.own("tall_order"), 3, 3, 1, 0}};
        for (Object[] one : shown) {
            FrameDesign design = ((Examples.Wild) one[1]).build().work().form().design();
            at(t, mc -> screen(mc).demo(design, (int) one[2], (int) one[3], (int) one[4], (int) one[5]));
            at(t + 4, mc -> shot(mc, "frames_03_" + one[0]));
            t += 5;
        }
        // Something still wrong with it.
        FrameDesign broken = Drafting.rubOut(Drafting.rubOut(FrameTemplate.SPACE.on(FrameTableBlockEntity.fresh()), 0), 3);
        at(t, mc -> screen(mc).demo(broken, 3, 3, 1, 0));
        at(t + 4, mc -> shot(mc, "frames_03_wrong"));
        at(t + 5, mc -> mc.player.closeContainer());
        return t + 6;
    }

    private static void hold(int time, ItemStack stack) {
        at(time, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, stack.copy())));
    }

    private static void press(int from, int to) {
        at(from, mc -> mc.options.keyUse.setDown(true));
        at(from, mc -> net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey()));
        at(to, mc -> mc.options.keyUse.setDown(false));
    }

    private static CustomCar mine(Minecraft mc) {
        for (net.minecraft.world.entity.Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof CustomCar car) {
                return car;
            }
        }
        throw new IllegalStateException("no frame");
    }

    /** Welds up a joint of a frame that's only tacked. */
    private static int weld(int t) {
        FrameDesign design = Examples.own("featherweight").build().work().form().design();
        at(t, mc -> {
            DevShowcase.showHand = true;
            mc.options.hideGui = false;
            server(mc, player -> {
                clear();
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                player.serverLevel().removeBlock(TABLE, false);
                CARS.add(custom(player.serverLevel(), design.type(), Build.EMPTY.withWork(Metalwork.of(design, false)), 0.0, 0.0, 180.0F));
                player.getInventory().clearContent();
                player.getInventory().setItem(8, new ItemStack(ModItems.WELDING_ROD.get(), 64));
            });
        });
        hold(t + 2, new ItemStack(ModItems.WELDER.get()));
        at(t + 4, mc -> aim(mc, 0.0, -59.5, 0.2, 2.1, 1.4, -2.2));
        at(t + 16, mc -> shot(mc, "frames_04_tacked"));
        at(t + 17, mc -> {
            CustomCar car = mine(mc);
            // Whichever joint's furthest up and to the front.
            Seams.Cell best = null;
            for (Seams.Cell cell : Seams.of(car.layout(), Metalwork.Seam.JOINTS)) {
                float[] at = cell.bits().getFirst().at(0.5F);
                best = best == null || at[1] - at[2] * 0.4F > best.bits().getFirst().at(0.5F)[1] - best.bits().getFirst().at(0.5F)[2] * 0.4F ? cell : best;
            }
            float[] bit = best.bits().getFirst().at(0.5F);
            Vec3 to = PartPicker.Spot.of(car).toWorld(bit);
            aim(mc, to.x, to.y, to.z, to.x < 0.0 ? -0.9 : 0.9, 0.55, -0.9);
        });
        at(t + 26, mc -> shot(mc, "frames_05_aimed"));
        press(t + 28, t + 52);
        at(t + 40, mc -> shot(mc, "frames_06_glare"));
        at(t + 53, mc -> server(mc, player -> player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()))));
        press(t + 60, t + 84);
        at(t + 78, mc -> shot(mc, "frames_07_mask"));
        at(t + 92, mc -> shot(mc, "frames_08_welded"));
        at(t + 93, mc -> {
            DevShowcase.showHand = false;
            mc.options.hideGui = true;
            server(mc, player -> player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY));
        });
        return t + 94;
    }

    /** All the examples, in a row and one by one. */
    private static int row(int t, String name, boolean bare) {
        List<Examples.Wild> own = Examples.own();
        at(t, mc -> server(mc, player -> {
            clear();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.serverLevel().removeBlock(TABLE, false);
            for (int i = 0; i < own.size(); i++) {
                Examples.Wild one = own.get(i);
                CustomCar car = custom(player.serverLevel(), one.type(), bare ? Build.EMPTY.withWork(one.build().work()) : one.build(), (i - (own.size() - 1) / 2.0) * 5.0, 0.0, 180.0F);
                car.setColor(one.color());
                CARS.add(car);
            }
        }));
        at(t + 4, mc -> aim(mc, 0.0, -59.0, 0.0, -4.0, 5.0, -16.0));
        at(t + 34, mc -> shot(mc, "frames_10_" + name + "_all"));
        t += 35;
        for (int i = 0; i < own.size(); i++) {
            double x = (i - (own.size() - 1) / 2.0) * 5.0;
            String id = own.get(i).id();
            at(t, mc -> aim(mc, x, -59.3, 0.0, -2.3, 1.7, -3.6));
            at(t + 9, mc -> shot(mc, "frames_11_" + name + "_" + id + "_1"));
            at(t + 10, mc -> aim(mc, x, -59.3, 0.0, 2.6, 1.5, 3.6));
            at(t + 19, mc -> shot(mc, "frames_11_" + name + "_" + id + "_2"));
            t += 20;
        }
        return t;
    }

    /** Each example with its frame beside it, close by. */
    private static int hero(int t) {
        List<Examples.Wild> own = Examples.own();
        for (int i = 0; i < own.size(); i++) {
            Examples.Wild one = own.get(i);
            at(t, mc -> server(mc, player -> {
                clear();
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player.serverLevel().removeBlock(TABLE, false);
                for (int half = 0; half < 2; half++) {
                    CustomCar car = custom(player.serverLevel(), one.type(), half == 0 ? Build.EMPTY.withWork(one.build().work()) : one.build(), half == 0 ? -1.9 : 1.9, half == 0 ? -0.6 : 0.6, 180.0F);
                    car.setColor(one.color());
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> aim(mc, 0.0, -59.35, 0.0, -1.2, 2.2, -5.4));
            at(t + 22, mc -> shot(mc, "frames_12_" + one.id()));
            t += 24;
        }
        return t;
    }
}
