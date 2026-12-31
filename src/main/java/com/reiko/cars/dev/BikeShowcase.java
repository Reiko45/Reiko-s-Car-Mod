package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.BarsWork;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.bikeparts.TankWork;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Stance;
import com.reiko.cars.chassis.FrameTableBlock;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.client.bikeparts.BikeBenchScreen;
import com.reiko.cars.client.chassis.FrameTableScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Motorcycles of people's own: ./gradlew runClient -Pshowcase=ownbikes (or ownbikes:screens, ordinary, mixes, bare, bench, parts, make, drawn, ride, looks, weld, hero, guide). */
final class BikeShowcase {
    private static final BlockPos TABLE = new BlockPos(0, -60, 0);
    private static final List<CustomCar> BIKES = new ArrayList<>();

    private BikeShowcase() {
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
                case "screens" -> screens(t);
                case "ordinary" -> ordinary(t);
                case "bare" -> mixes(t, true);
                case "bench" -> bench(t);
                case "parts" -> parts(t);
                case "make" -> make(t);
                case "drawn" -> drawn(t);
                case "ride" -> ride(t);
                case "looks" -> looks(t);
                case "weld" -> weld(t);
                case "hero" -> hero(t);
                case "guide" -> guide(t);
                default -> mixes(t, false);
            };
        }
        at(t + 10, mc -> mc.stop());
    }

    private static void clear() {
        BIKES.forEach(CustomCar::discard);
        BIKES.clear();
    }

    private static CustomCar put(ServerLevel level, CarType type, Build build, int color, double x, double z, float yaw) {
        CustomCar bike = custom(level, type, build, x, z, yaw);
        bike.setColor(color);
        BIKES.add(bike);
        return bike;
    }

    /** Each ordinary one beside one on a frame of somebody's own that stands just the same. */
    private static int ordinary(int t) {
        for (CarType type : FrameDesign.BIKES) {
            FrameTemplate way = FrameTemplate.of(FrameDesign.blank(type)).get(FrameDesign.BIKES.indexOf(type) % 5);
            at(t, mc -> server(mc, player -> {
                clear();
                player.serverLevel().removeBlock(TABLE, false);
                put(player.serverLevel(), type, Examples.of(type), 0x2F6FB0, -1.45, 0.0, 90.0F);
                FrameDesign design = way.on(FrameDesign.blank(type));
                put(player.serverLevel(), type, Examples.over(design, 0x2F6FB0, ""), 0x2F6FB0, 1.45, 0.0, 90.0F);
            }));
            at(t + 2, mc -> aim(mc, 0.0, -59.45, 0.0, 0.0, 1.15, -3.1));
            at(t + 20, mc -> shot(mc, "ownbikes_01_" + type.id()));
            t += 22;
        }
        return t;
    }

    /** One of every kind as different as they come. */
    static List<FrameDesign> odd() {
        List<FrameDesign> out = new ArrayList<>();
        Random random = new Random(11);
        for (CarType type : FrameDesign.BIKES) {
            for (int i = 0; i < 2; i++) {
                FrameDesign shape = FrameDesign.blank(type);
                for (Stance stance : Stance.values()) {
                    int[] range = shape.range(stance);
                    shape = shape.with(stance, stance.isWheel() ? random.nextInt(range[0], range[1] + 1) : Math.round(range[0] * 0.8F + (range[1] - range[0]) * 0.8F * (random.nextFloat() + random.nextFloat()) / 2.0F));
                }
                List<FrameTemplate> ways = FrameTemplate.of(shape);
                out.add(ways.get(random.nextInt(ways.size() - 1)).on(shape.finished(random.nextInt(18))));
            }
        }
        return out;
    }

    private static int mixes(int t, boolean bare) {
        List<FrameDesign> all = odd();
        for (int i = 0; i < all.size(); i += 2) {
            List<FrameDesign> two = all.subList(i, i + 2);
            int which = i / 2;
            at(t, mc -> server(mc, player -> {
                clear();
                player.serverLevel().removeBlock(TABLE, false);
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                for (int j = 0; j < 2; j++) {
                    FrameDesign design = two.get(j);
                    put(player.serverLevel(), design.type(), bare ? Build.EMPTY.withWork(Metalwork.of(design, true)) : Examples.over(design, 0xB3261E, ""), 0xB3261E, j * 3.2 - 1.6, 0.0, 90.0F);
                }
            }));
            at(t + 2, mc -> aim(mc, 0.0, -59.45, 0.0, 0.0, 1.15, -3.1));
            at(t + 20, mc -> shot(mc, "ownbikes_" + (bare ? "03" : "02") + "_" + which));
            t += 22;
        }
        return t;
    }

    /** The Frame Table's screen with a motorcycle on it. */
    private static int screens(int t) {
        at(t, mc -> aim(mc, 0.5, -59.2, 0.5, -1.1, 0.8, -1.5));
        t += 6;
        at(t, mc -> server(mc, player -> {
            clear();
            player.serverLevel().setBlockAndUpdate(TABLE, ModBlocks.FRAME_TABLE.get().defaultBlockState().setValue(FrameTableBlock.FACING, Direction.NORTH));
            for (FrameDesign.Metal metal : FrameDesign.Metal.values()) {
                player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(metal), 48));
            }
            FrameTableMenu.open(player, (FrameTableBlockEntity) player.serverLevel().getBlockEntity(TABLE));
        }));
        t += 14;
        int[][] shown = {{3, 0, 0, 0}, {0, 1, 0, 0}, {3, 2, 0, 0}, {3, 3, 1, 1}, {1, 3, 1, 2}, {2, 0, 2, 0}};
        for (int i = 0; i < shown.length; i++) {
            int[] one = shown[i];
            FrameDesign design = FrameTemplate.of(FrameDesign.blank(CarType.CAFE_FRAME)).get(i % 5).on(FrameDesign.blank(FrameDesign.BIKES.get(i)));
            int which = i;
            at(t, mc -> ((FrameTableScreen) mc.screen).demo(design, one[0], one[1], one[2], one[3]));
            at(t + 4, mc -> shot(mc, "ownbikes_00_" + which));
            t += 5;
        }
        at(t, mc -> mc.player.closeContainer());
        return t + 2;
    }

    // ---- the Motorcycle Bench ----

    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private static void putBench(ServerLevel level, boolean lit) {
        level.setBlockAndUpdate(BENCH, ModBlocks.MOTORCYCLE_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).setValue(BlockStateProperties.LIT, lit));
    }

    private static int bench(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                clear();
                putBench(player.serverLevel(), false);
            });
            aim(mc, 0.5, -59.3, 0.5, 0.9, 0.8, 1.7);
        });
        at(t + 16, mc -> shot(mc, "ownbikes_10_bench"));
        at(t + 17, mc -> server(mc, player -> putBench(player.serverLevel(), true)));
        at(t + 24, mc -> shot(mc, "ownbikes_10_bench_lit"));
        at(t + 25, mc -> server(mc, player -> putBench(player.serverLevel(), false)));
        return t + 27;
    }

    private static void open(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                clear();
                putBench(player.serverLevel(), false);
            });
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(t + 5, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(t + 9, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    /** Its screen: each kind of motorcycle with something to draw on it, looked at from here and there, and a dot that's dragged. */
    private static int parts(int t) {
        open(t);
        t += 12;
        List<BikePartDesign> all = new ArrayList<>();
        for (int i = 0; i < TankDesign.Preset.values().length; i++) {
            all.add(TankDesign.Preset.values()[i].design);
            all.add(BarsDesign.Preset.values()[i].design);
        }
        int[] bikes = {0, 1, 4, 4, 1, 0, 1, 3, 0, 1, 3, 2, 5, 5, 6, 7};
        float[][] looks = {{232.0F, 24.0F}, {270.0F, 0.0F}, {232.0F, 24.0F}, {200.0F, 10.0F}};
        for (int i = 0; i < all.size(); i++) {
            int which = i;
            at(t, mc -> {
                BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                screen.show(all.get(which), bikes[which]);
                float[] look = looks[which / 2 % 2 + which % 2 * 2];
                screen.look(look[0], look[1]);
            });
            at(t + 3, mc -> shot(mc, "ownbikes_11_" + String.format("%02d", which)));
            t += 4;
        }
        // Pulling at it.
        for (int i = 0; i < 4; i++) {
            int which = i;
            int[] dots = {2, 7, 3, 0};
            double[][] by = {{0, -9}, {9, 4}, {8, -14}, {0, -8}};
            at(t, mc -> {
                BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                screen.show(which < 2 ? TankDesign.plain() : BarsDesign.plain(), which);
                screen.look(232.0F, 24.0F);
            });
            at(t + 2, mc -> {
                BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                float[] dot = screen.dotOnScreen(dots[which]);
                boolean took = screen.mouseClicked(dot[0], dot[1], 0);
                screen.mouseDragged(dot[0] + by[which][0], dot[1] + by[which][1], 0, by[which][0], by[which][1]);
                float[] now = screen.dotOnScreen(dots[which]);
                ReikoCars.LOGGER.info("[ownbikes] took {}: it went {}, {} of {}, {}", took, now[0] - dot[0], now[1] - dot[1], by[which][0], by[which][1]);
                DevShowcase.hover(mc, now[0], now[1]);
            });
            at(t + 4, mc -> shot(mc, "ownbikes_12_" + which));
            at(t + 5, mc -> {
                mc.screen.mouseReleased(1.0, 1.0, 0);
                DevShowcase.hover(mc, 1.0, 1.0);
            });
            t += 7;
        }
        at(t, mc -> mc.player.closeContainer());
        return t + 2;
    }

    /** One of each made, with a hand that's not quite steady; the tank's has to look for leaks. */
    private static int make(int t) {
        BikePartDesign[] designs = {TankDesign.plain(), BarsDesign.Preset.APE.design};
        for (int which = 0; which < 2; which++) {
            BikePartDesign design = designs[which];
            String name = "ownbikes_13_" + (which == 0 ? "tank" : "bars") + "_";
            open(t);
            at(t + 12, mc -> {
                BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                screen.show(design, 0);
                screen.start();
            });
            SteadyHand hand = new SteadyHand(5, 0.5F);
            Set<String> taken = new HashSet<>();
            int long_ = which == 0 ? 760 : 560;
            for (int i = 13; i < long_; i++) {
                at(t + i, mc -> {
                    if (!(mc.screen instanceof BikeBenchScreen screen) || screen.work() == null || screen.work().isOver()) {
                        return;
                    }
                    BikeWork work = screen.work();
                    int input = hand.next(work, design);
                    if (work instanceof TankWork tank && tank.stage() == 1 && tank.at() * TankWork.SEAM > 30.0F && tank.at() * TankWork.SEAM < 34.0F && tank.burnt() == 0) {
                        input = BikeWork.input(true, 32.0F / TankWork.SEAM); // (stays too long in one place, to have a hole)
                    }
                    screen.hand((input & BikeWork.DOWN) != 0, (input & 127) / (float) BikeWork.HIGH);
                    String now = null;
                    if (work instanceof TankWork tank) {
                        now = tank.stage() == 0 && tank.steps() > 130 ? "1beat" : tank.stage() == 1 && tank.bead(12) > 0.8F && tank.bead(20) < 0.1F ? "2seam" : tank.stage() == 1 && tank.burnt() > 0 ? "3hole"
                                : tank.stage() == 2 && !tank.isPaused() && tank.leaks().getFirst().closed() > 0.5F ? "4water" : null;
                    } else if (work instanceof BarsWork bars) {
                        now = bars.stage() == 0 ? bars.bent() == 1 && bars.pulled() > 30.0F ? "1bend" : bars.bent() == 2 && bars.isPaused() ? "2bent" : bars.bent() == 3 && bars.pulled() > 40.0F ? "3match" : null
                                : bars.along() > 0.5F ? "4wire" : null;
                    }
                    if (now != null && taken.add(now)) {
                        shot(mc, name + now);
                    }
                });
            }
            at(t + long_ + 4, mc -> shot(mc, name + "5done"));
            at(t + long_ + 5, mc -> mc.player.closeContainer());
            t += long_ + 8;
        }
        return t;
    }

    /** The finished ones, from the side and from in front. */
    private static int drawn(int t) {
        for (Examples.Wild each : Examples.drawn()) {
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(44);
                server(mc, player -> {
                    clear();
                    player.serverLevel().removeBlock(BENCH, false);
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    put(player.serverLevel(), each.type(), each.build(), each.color(), 0.0, 0.0, 90.0F);
                });
            });
            at(t + 2, mc -> aim(mc, 0.0, -59.4, 0.0, 0.0, 0.7, -2.6));
            at(t + 18, mc -> shot(mc, "ownbikes_20_" + each.id() + "_a"));
            at(t + 19, mc -> aim(mc, 0.0, -59.4, 0.0, -2.0, 1.0, -1.9));
            at(t + 24, mc -> shot(mc, "ownbikes_20_" + each.id() + "_b"));
            t += 26;
        }
        at(t, mc -> mc.options.fov().set(70));
        return t + 1;
    }

    /** Somebody on each of them, to see where their hands go: straight ahead, and with the bars turned. */
    private static int ride(int t) {
        for (Examples.Wild each : Examples.drawn()) {
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(50);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                server(mc, player -> {
                    clear();
                    player.serverLevel().removeBlock(BENCH, false);
                    CustomCar bike = put(player.serverLevel(), each.type(), each.build(), each.color(), 0.0, 0.0, 90.0F);
                    bike.setOwner(player);
                    player.startRiding(bike, true);
                });
            });
            for (int i = 0; i < 2; i++) {
                int side = i;
                at(t + 12 + i * 8, mc -> {
                    mc.options.keyLeft.setDown(side == 1);
                    mc.player.setYRot(side == 0 ? 180.0F : 225.0F);
                    mc.player.setXRot(12.0F);
                    mc.player.yRotO = mc.player.getYRot();
                });
                at(t + 18 + i * 8, mc -> shot(mc, "ownbikes_21_" + each.id() + "_" + side));
            }
            at(t + 28, mc -> {
                mc.options.keyLeft.setDown(false);
                server(mc, net.minecraft.server.level.ServerPlayer::stopRiding);
            });
            t += 31;
        }
        at(t, mc -> {
            mc.options.fov().set(70);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        });
        return t + 1;
    }

    /** Whatever goes over paint, on tanks nobody at the factory ever saw: flames, a wrap, a badge, and plating with engraving. */
    private static int looks(int t) {
        String[] ids = {"street_sweeper", "board_walk", "mule", "long_goodbye", "fat_chance", "pocket_rocket"};
        for (int i = 0; i < ids.length; i++) {
            int n = i;
            Examples.Wild one = Examples.drawn(ids[i]);
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(44);
                server(mc, player -> {
                    clear();
                    player.serverLevel().removeBlock(BENCH, false);
                    Build build = one.build();
                    if (n == 3 || n == 4) {
                        Plating plating = n == 3 ? new Plating(Plating.Metal.GOLD, Plating.Sheen.MIRROR, 97, 96, null, PlatingShowcase.engraved("scrolls", Engraving.Place.ALL_OVER, Engraving.Fill.INK, DyeColor.RED, ""))
                                : new Plating(Plating.Metal.COPPER, Plating.Sheen.SATIN, 95, 94, null, null);
                        for (PartSlot slot : List.of(PartSlot.FUEL_TANK, PartSlot.STEERING_WHEEL)) {
                            build = build.with(slot, build.get(slot).withPlating(plating));
                        }
                    }
                    CustomCar bike = put(player.serverLevel(), one.type(), build, n == 0 ? 0x202226 : one.color(), 0.0, 0.0, 90.0F);
                    switch (n) {
                        case 0 -> bike.setLivery(Livery.PLAIN.withFlames(Livery.FIRE, Livery.Flames.LONG));
                        case 1 -> bike.setLivery(Livery.of(27, DyeColor.WHITE));
                        case 2 -> bike.setWrap(DevShowcaseWraps.drawn().get(3));
                        case 5 -> bike.setBadges(com.reiko.cars.badge.Badges.all(DevShowcaseBadges.drawn().get(1)));
                        default -> {
                        }
                    }
                });
            });
            at(t + 2, mc -> aim(mc, 0.0, -59.2, 0.0, 0.5, 0.75, -1.9));
            at(t + 20, mc -> shot(mc, "ownbikes_30_" + n));
            t += 22;
        }
        at(t, mc -> mc.options.fov().set(70));
        return t + 1;
    }

    /** A frame just off the table, with a joint being welded, and what it looks like once they all are. */
    private static int weld(int t) {
        Examples.Wild one = Examples.drawn("street_sweeper");
        FrameDesign design = one.build().work().form().design();
        at(t, mc -> {
            DevShowcase.showHand = true;
            mc.options.hideGui = false;
            mc.options.fov().set(60);
            server(mc, player -> {
                clear();
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                player.serverLevel().removeBlock(BENCH, false);
                player.serverLevel().removeBlock(TABLE, false);
                put(player.serverLevel(), design.type(), Build.EMPTY.withWork(Metalwork.of(design, false)), one.color(), 0.0, 0.0, 90.0F);
                player.getInventory().clearContent();
                player.getInventory().setItem(8, new ItemStack(ModItems.WELDING_ROD.get(), 64));
            });
        });
        FrameShowcase.hold(t + 2, new ItemStack(ModItems.WELDER.get()));
        at(t + 4, mc -> aim(mc, 0.0, -59.5, 0.0, 0.4, 0.8, -1.7));
        at(t + 16, mc -> shot(mc, "ownbikes_31_tacked"));
        at(t + 17, mc -> server(mc, player -> player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()))));
        at(t + 18, mc -> {
            CustomCar bike = (CustomCar) mc.level.getEntity(BIKES.getFirst().getId());
            // Whichever joint's furthest up on this side.
            float[] best = null;
            for (com.reiko.cars.welding.Seams.Cell cell : com.reiko.cars.welding.Seams.of(bike.layout(), Metalwork.Seam.JOINTS)) {
                float[] at = cell.bits().getFirst().at(0.5F);
                best = best == null || at[1] + Math.abs(at[0]) > best[1] + Math.abs(best[0]) ? at : best;
            }
            Vec3 to = com.reiko.cars.custom.PartPicker.Spot.of(bike).toWorld(best);
            aim(mc, to.x, to.y, to.z, 0.3, 0.55, to.z < 0.0 ? -0.8 : 0.8);
        });
        FrameShowcase.press(t + 26, t + 50);
        at(t + 44, mc -> shot(mc, "ownbikes_31_welding"));
        at(t + 58, mc -> shot(mc, "ownbikes_31_welded"));
        at(t + 59, mc -> {
            DevShowcase.showHand = false;
            mc.options.hideGui = true;
            mc.options.fov().set(70);
            server(mc, player -> player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY));
        });
        return t + 60;
    }

    /** Bare frames beside what became of them, and all six together of an evening. */
    private static int hero(int t) {
        for (String id : List.of("street_sweeper", "long_goodbye")) {
            Examples.Wild one = Examples.drawn(id);
            boolean raked = id.startsWith("long");
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(50);
                server(mc, player -> {
                    clear();
                    player.serverLevel().setDayTime(5000);
                    player.serverLevel().removeBlock(BENCH, false);
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    put(player.serverLevel(), one.type(), Build.EMPTY.withWork(one.build().work()), one.color(), raked ? -1.95 : -1.25, 0.0, 90.0F);
                    put(player.serverLevel(), one.type(), one.build(), one.color(), raked ? 1.5 : 1.15, 0.0, 90.0F);
                });
            });
            at(t + 2, mc -> aim(mc, 0.0, -59.45, 0.0, 0.5, 1.1, raked ? -4.4 : -3.7));
            at(t + 22, mc -> shot(mc, "ownbikes_40_" + id));
            t += 24;
        }
        at(t, mc -> server(mc, player -> {
            clear();
            player.serverLevel().setDayTime(11700);
            List<Examples.Wild> all = Examples.drawn();
            for (int i = 0; i < all.size(); i++) {
                Examples.Wild one = all.get(i);
                put(player.serverLevel(), one.type(), one.build(), one.color(), (i - 2.5) * 1.25, Math.abs(i - 2.5) * 0.18, 205.0F);
            }
        }));
        at(t + 2, mc -> aim(mc, 0.0, -59.45, 0.2, 0.3, 1.3, -5.0));
        at(t + 24, mc -> shot(mc, "ownbikes_41_all"));
        at(t + 25, mc -> {
            mc.options.fov().set(70);
            server(mc, player -> player.serverLevel().setDayTime(5000));
        });
        return t + 26;
    }

    /** Their entry in the Car Manual. */
    private static int guide(int t) {
        for (int page = 0; page < 14; page += 2) {
            int from = page;
            at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/own_bikes"), from));
            at(t + 8, mc -> shot(mc, "ownbikes_50_guide_" + from));
            t += 10;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }
}
