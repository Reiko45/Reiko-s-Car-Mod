package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.client.mufflers.MufflerScreen;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.mufflers.MufflerDesign;
import com.reiko.cars.mufflers.MufflerPreset;
import com.reiko.cars.mufflers.MufflerWork;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.sound.Muffling.Kind;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: mufflers made by hand: {@code ./gradlew runClient -Pshowcase=mufflers:bench}, or screens, use, make, wall, fit, repack, guide, cars. */
final class MufflerShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);

    private MufflerShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.MUFFLER_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("bench", "screens", "use", "make", "wall", "fit", "repack", "cars") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screens" -> screens(t);
                case "use" -> use(t);
                case "make" -> make(t);
                case "wall" -> wall(t);
                case "fit" -> fit(t);
                case "repack" -> repack(t);
                case "guide" -> guide(t);
                default -> cars(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "mufflers_" + name));
    }

    private static void said(String what) {
        com.reiko.cars.ReikoCars.LOGGER.info("[mufflers] {}", what);
    }

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    private static Fitted muffler(MufflerDesign design, int coat) {
        Fitted out = Fitted.tight(part(MufflerDesign.PART).with(design));
        return coat == 0 ? out : out.withColor(coat);
    }

    private static int coat(MufflerPreset preset) {
        return preset == MufflerPreset.BULLET ? 0xD8402A : preset == MufflerPreset.FOUR_ROOM ? 0x3F7FBF : 0;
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

    private static int screens(int t) {
        open(t);
        snap(t + 12, "screen_plain");
        MufflerPreset[] presets = MufflerPreset.values();
        String[] engines = {"engine_v8", "engine_i4", "engine_v12", "engine_flat4", "engine_diesel_i6"};
        for (int i = 0; i < presets.length; i++) {
            int which = i;
            at(t + 14 + i * 14, mc -> {
                MufflerScreen screen = (MufflerScreen) mc.screen;
                screen.show(presets[which].design, part(engines[which % engines.length]), which % 2, Math.min(1, presets[which].design.rooms().size() - 1));
                screen.look(false, 130.0F, 20.0F);
            });
            snap(t + 20 + i * 14, "inside_" + presets[i].name().toLowerCase(java.util.Locale.ROOT));
            at(t + 21 + i * 14, mc -> ((MufflerScreen) mc.screen).look(true, 130.0F, 20.0F));
            snap(t + 26 + i * 14, "outside_" + presets[i].name().toLowerCase(java.util.Locale.ROOT));
        }
        // One whose first room swallows just what a V8 drones at.
        int end = t + 14 + presets.length * 14;
        at(end, mc -> {
            MufflerScreen screen = (MufflerScreen) mc.screen;
            screen.show(MufflerPreset.BULLET.design.withShell(MufflerDesign.Shell.OVAL).withSize(9, 5).withRooms(List.of(new MufflerDesign.Room(Kind.RESONATOR, 14, 1), new MufflerDesign.Room(Kind.PACKED, 12, 1))), part("engine_v8"), 1, 0);
            screen.look(false, 130.0F, 20.0F);
        });
        snap(end + 6, "curve");
        at(end + 8, mc -> mc.player.closeContainer());
        return end + 12;
    }

    /** Somebody at it: a wall's dragged, rooms are added and taken away, and every button's pressed. */
    private static int use(int t) {
        open(t);
        double[] at = new double[2];
        at(t + 12, mc -> {
            MufflerScreen screen = (MufflerScreen) mc.screen;
            screen.show(MufflerPreset.DRONE_KILLER.design, part("engine_v8"), 0, 0);
            screen.look(false, 130.0F, 20.0F);
        });
        at(t + 16, mc -> {
            MufflerScreen screen = (MufflerScreen) mc.screen;
            double[] wall = screen.wall(0);
            at[0] = wall[0];
            at[1] = wall[1];
            DevShowcase.hover(mc, at[0], at[1]);
        });
        snap(t + 19, "use_wall");
        at(t + 20, mc -> {
            MufflerScreen screen = (MufflerScreen) mc.screen;
            said("rooms: " + screen.design().rooms());
            said("grabs it: " + screen.mouseClicked(at[0], at[1], 0) + ", " + screen.mouseDragged(at[0] - 14.0, at[1], 0, -14.0, 0.0));
            said("rooms: " + screen.design().rooms());
            DevShowcase.hover(mc, at[0] - 14.0, at[1]);
        });
        snap(t + 23, "use_dragged");
        at(t + 24, mc -> {
            MufflerScreen screen = (MufflerScreen) mc.screen;
            screen.mouseReleased(at[0] - 14.0, at[1], 0);
            double[] last = screen.wall(screen.design().rooms().size() - 1);
            said("its end: " + screen.mouseClicked(last[0], last[1], 0) + ", " + screen.mouseDragged(last[0] + 9.0, last[1], 0, 9.0, 0.0) + ", " + screen.mouseReleased(last[0] + 9.0, last[1], 0) + ", " + screen.design().rooms());
            double[] middle = screen.middle(1);
            said("a room: " + screen.mouseClicked(middle[0], middle[1], 0));
            screen.mouseReleased(middle[0], middle[1], 0);
            DevShowcase.hover(mc, middle[0], middle[1]);
        });
        snap(t + 28, "use_room");
        String[] keys = {"+", "-", "undo", "look", "look", "hear", "burnt", "hush", "copy", "paste", ">", "<"};
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            at(t + 30 + i * 12, mc -> {
                MufflerScreen screen = (MufflerScreen) mc.screen;
                String name = key.length() == 1 ? key : net.minecraft.network.chat.Component.translatable("gui.reikocars.mufflers." + (key.equals("burnt") ? "new" : key)).getString();
                var button = screen.children().stream().filter(each -> each instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible && widget.active && widget.getMessage().getString().equals(name))
                        .map(each -> (net.minecraft.client.gui.components.AbstractWidget) each).findFirst().orElse(null);
                said(key + ": " + (button != null && screen.mouseClicked(button.getX() + 4.0, button.getY() + 4.0, 0)) + ", " + screen.design().rooms() + " " + screen.design().isSound());
                screen.mouseReleased(1.0, 1.0, 0);
            });
        }
        int end = t + 30 + keys.length * 12;
        at(end, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 + 100.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 44.0));
        snap(end + 4, "use_after");
        // Squeezed till there's no room for its pipes.
        at(end + 5, mc -> ((MufflerScreen) mc.screen).show(MufflerPreset.LIBRARY.design.withShell(MufflerDesign.Shell.BOX).withSize(4, 3).withBore(8), part("engine_i4"), 0, 0));
        snap(end + 9, "use_trouble");
        at(end + 10, mc -> mc.player.closeContainer());
        return end + 14;
    }

    private static int make(int t) {
        MufflerDesign design = MufflerPreset.DRONE_KILLER.design;
        open(t);
        at(t + 12, mc -> {
            MufflerScreen screen = (MufflerScreen) mc.screen;
            screen.show(design, part("engine_v8"), 0, 0);
            screen.start();
        });
        boolean[] taken = new boolean[7];
        for (int i = 13; i < 760; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof MufflerScreen screen) || screen.work() == null) {
                    return;
                }
                MufflerWork work = screen.work();
                screen.hand(!work.isOver() && work.expert());
                int which = switch (work.stage()) {
                    case PUNCH -> work.hole() == 4 && work.struck() < 3 ? 0 : work.hole() == work.holes() - 1 ? 1 : -1;
                    case KNOCK -> work.knock() == 0 && work.power() > 0.5F ? 2 : work.knock() == 1 && work.in() > 0.2F ? 3 : -1;
                    case ROLL -> work.run() == 40 ? 4 : work.run() == 130 ? 5 : -1;
                    case OVER -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "mufflers_make_" + (which + 1));
                }
                if (work.isOver() && !taken[6]) {
                    taken[6] = true;
                    said("made: " + work.score() + ", " + work.verdict() + " in " + work.steps() + " steps");
                }
            });
        }
        snap(t + 766, "make_7done");
        at(t + 767, mc -> mc.player.closeContainer());
        return t + 770;
    }

    /** All there are to start from, on a wall, and in the hand. */
    private static int wall(int t) {
        MufflerPreset[] all = MufflerPreset.values();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int i = 0; i < 24; i++) {
                    level.setBlock(new BlockPos(59 + i % 6, -57 - i / 6, 60), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                }
                for (int i = 0; i < 9; i++) {
                    var shown = new net.minecraft.world.entity.Display.ItemDisplay(net.minecraft.world.entity.EntityType.ITEM_DISPLAY, level);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    tag.putString("item_display", "fixed");
                    shown.load(tag);
                    shown.getSlot(0).set(CustomPartItem.stack(muffler(all[i].design, coat(all[i]))));
                    shown.moveTo(60.75 + 1.25 * (i % 3), -56.7 - 0.95 * (i / 3), 61.5, 0.0F, 0.0F);
                    level.addFreshEntity(shown);
                }
            });
            mc.options.fov().set(40);
            aim(mc, 62.0, -57.6, 61.5, 0.0, 0.0, 4.2);
        });
        snap(t + 14, "nine");
        at(t + 15, mc -> {
            mc.options.fov().set(70);
            mc.options.hideGui = false;
            server(mc, player -> {
                for (int i = 0; i < 9; i++) {
                    player.getInventory().setItem(i, CustomPartItem.stack(muffler(all[i].design, coat(all[i]))));
                }
                player.getInventory().setItem(9, CustomPartItem.stack(muffler(all[9].design, 0)));
                player.getInventory().setItem(10, new net.minecraft.world.item.ItemStack(ModItems.MUFFLER_BENCH.get()));
                player.getInventory().setItem(11, new net.minecraft.world.item.ItemStack(ModItems.MUFFLER_PACKING.get(), 4));
            });
            aim(mc, 20.0, -59.0, 61.0, 0.0, 0.0, 4.4);
        });
        at(t + 23, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 25, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 8.0, mc.getWindow().getGuiScaledHeight() / 2.0 + 52.0));
        snap(t + 31, "carried");
        at(t + 32, mc -> mc.player.closeContainer());
        snap(t + 41, "in_hand");
        at(t + 42, mc -> server(mc, player -> player.getInventory().clearContent()));
        return t + 43;
    }

    // ---- on cars ----

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.muffled();
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.35, 0.2, 3.6, 1.1, -6.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild each = all.get(i);
                    custom(player.serverLevel(), each.type(), each.build(), 40.0 + i * 16.0, 0.0, 0.0F).setColor(each.color());
                    // And one up on glass, to look at from under it.
                    for (int block = 0; block < 45; block++) {
                        player.serverLevel().setBlock(new BlockPos(38 + i * 16 + block % 5, -57, 16 + block / 5), Blocks.BARRIER.defaultBlockState(), 3);
                    }
                    custom(player.serverLevel(), each.type(), each.build(), 40.0 + i * 16.0, 20.0, 0.0F).setColor(each.color());
                }
            });
        });
        at(t + 6, mc -> server(mc, player -> {
            for (var car : player.serverLevel().getEntitiesOfClass(com.reiko.cars.custom.CustomCar.class, new net.minecraft.world.phys.AABB(20, -64, 14, 120, -50, 30))) {
                car.moveTo(car.getX(), -56.0, 20.0, 0.0F, 0.0F);
            }
        }));
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 16.0;
            int now = t + 24 + i * 54;
            at(now, mc -> {
                mc.options.fov().set(40);
                aim(mc, x, -59.35, 0.0, 3.4, 1.2, each.type().length / 2.0 + 3.8);
            });
            snap(now + 12, "car_" + each.id() + "_front");
            at(now + 13, mc -> aim(mc, x, -59.35, 0.0, 3.0, 0.9, -each.type().length / 2.0 - 3.6));
            snap(now + 25, "car_" + each.id() + "_back");
            at(now + 26, mc -> {
                Vec3 at = mufflerOf(mc, x, 0.0);
                aim(mc, at.x, at.y, at.z, 1.5, 0.35, -2.4);
            });
            snap(now + 38, "car_" + each.id() + "_near");
            at(now + 39, mc -> {
                Vec3 at = mufflerOf(mc, x, 20.0);
                aim(mc, at.x, at.y, at.z, 1.3, -1.3, -1.7);
            });
            snap(now + 52, "car_" + each.id() + "_under");
        }
        int end = t + 25 + all.size() * 54;
        at(end, mc -> mc.options.fov().set(70));
        return end + 1;
    }

    /** Bare frames with nothing on them but an engine and its pipes, up in the air to be seen from behind and below: one that comes in one piece beside three of people's own, on four exhausts. */
    private static int fit(int t) {
        String[] exhausts = {"exhaust_stock", "exhaust_dual", "exhaust_side", "exhaust_stacks"};
        Fitted[] mufflers = {Fitted.tight(part("muffler_silencer")), muffler(MufflerPreset.LIBRARY.design, 0), muffler(MufflerPreset.TEAKETTLE.design, 0), muffler(MufflerPreset.TWO_FACED.design, 0)};
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -55.0, 60.0, 0.0, 0.0, -9.0);
            server(mc, player -> {
                for (int i = 0; i < 16; i++) {
                    int x = 40 + i % 4 * 6;
                    int z = 60 + i / 4 * 14;
                    for (int block = 0; block < 45; block++) {
                        player.serverLevel().setBlock(new BlockPos(x - 2 + block % 5, -57, z - 4 + block / 5), Blocks.BARRIER.defaultBlockState(), 3);
                    }
                    var type = i / 4 == 3 ? com.reiko.cars.car.CarType.HAULER_FRAME : com.reiko.cars.car.CarType.CRUISER_FRAME;
                    var from = Examples.of(type);
                    var build = com.reiko.cars.custom.Build.EMPTY;
                    for (PartSlot slot : List.of(PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION, PartSlot.TRANSMISSION, PartSlot.DRIVETRAIN, PartSlot.ENGINE)) {
                        build = from.get(slot) == null ? build : build.with(slot, from.get(slot));
                    }
                    build = build.with(PartSlot.EXHAUST, Fitted.tight(part(exhausts[i / 4]))).with(PartSlot.MUFFLER, mufflers[i % 4]);
                    custom(player.serverLevel(), type, build, x, z, 0.0F);
                }
            });
        });
        at(t + 6, mc -> server(mc, player -> {
            for (var car : player.serverLevel().getEntitiesOfClass(com.reiko.cars.custom.CustomCar.class, new net.minecraft.world.phys.AABB(36, -64, 54, 64, -50, 110))) {
                car.moveTo(car.getX(), -56.0, car.getZ(), 0.0F, 0.0F);
            }
        }));
        for (int i = 0; i < 16; i++) {
            int x = 40 + i % 4 * 6;
            int z = 60 + i / 4 * 14;
            boolean up = i / 4 == 3;
            at(t + 20 + i * 12, mc -> {
                mc.options.fov().set(36);
                Vec3 at = mufflerOf(mc, x, z);
                aim(mc, at.x, at.y, at.z, up ? 1.3 : 1.0, up ? 0.4 : 0.9, -2.0);
            });
            snap(t + 31 + i * 12, "fit_" + exhausts[i / 4].substring(8) + "_" + (i % 4));
        }
        at(t + 20 + 16 * 12, mc -> mc.options.fov().set(70));
        return t + 21 + 16 * 12;
    }

    /** A muffler whose packing's all gone, and somebody putting in more. */
    private static int repack(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            aim(mc, 40.0, -59.6, 38.0, 1.4, 0.6, -2.6);
            server(mc, player -> {
                Examples.Wild each = Examples.muffled().get(1);
                var car = custom(player.serverLevel(), each.type(), each.build(), 40.0, 40.0, 0.0F);
                car.setColor(each.color());
                car.setService(car.service().withPacking(0.0F));
                player.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(ModItems.MUFFLER_PACKING.get(), 4));
                player.getInventory().selected = 0;
            });
            mc.player.getInventory().selected = 0;
        });
        at(t + 12, mc -> {
            Vec3 at = mufflerOf(mc, 40.0, 40.0);
            aim(mc, at.x, at.y, at.z, 0.9, 1.1, -2.2);
            said("sounds, burnt out: " + car(mc).note().loudness);
        });
        snap(t + 24, "repack_before");
        at(t + 25, mc -> mc.options.keyUse.setDown(true));
        snap(t + 60, "repack_halfway");
        at(t + 110, mc -> mc.options.keyUse.setDown(false));
        snap(t + 114, "repack_after");
        at(t + 115, mc -> said("and packed again: " + car(mc).note().loudness + ", " + car(mc).service().packing()));
        at(t + 116, mc -> server(mc, player -> player.getInventory().clearContent()));
        return t + 118;
    }

    private static com.reiko.cars.custom.CustomCar car(Minecraft mc) {
        return mc.level.getEntitiesOfClass(com.reiko.cars.custom.CustomCar.class, new net.minecraft.world.phys.AABB(37, -64, 37, 43, -50, 43)).getFirst();
    }

    /** The two entries there are in the Car Manual. */
    private static int guide(int t) {
        int now = t;
        for (String entry : List.of("own_muffler", "muffler_rooms")) {
            for (int spread = 0; spread < 4; spread++) {
                int from = spread * 2;
                at(now, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/" + entry), from));
                snap(now + 6, "guide_" + entry + "_" + spread);
                now += 8;
            }
        }
        at(now, mc -> mc.setScreen(null));
        return now + 2;
    }

    private static Vec3 mufflerOf(Minecraft mc, double x, double z) {
        return mc.level.getEntitiesOfClass(com.reiko.cars.custom.CustomCar.class, new net.minecraft.world.phys.AABB(x - 3, -64, z - 3, x + 3, -50, z + 3)).getFirst().partPosition(PartSlot.MUFFLER);
    }
}
