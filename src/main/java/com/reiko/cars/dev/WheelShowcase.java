package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.wheels.FoundryScreen;
import com.reiko.cars.client.wheels.PressScreen;
import com.reiko.cars.client.wheels.WheelScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.wheels.Balance;
import com.reiko.cars.wheels.BalancerBlockEntity;
import com.reiko.cars.wheels.Curing;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wheels.Pouring;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.RimDesign.Cap;
import com.reiko.cars.wheels.RimDesign.Face;
import com.reiko.cars.wheels.RimDesign.Lip;
import com.reiko.cars.wheels.RimDesign.Metal;
import com.reiko.cars.wheels.RimDesign.Spokes;
import com.reiko.cars.wheels.Size;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.wheels.TireDesign.Rubber;
import com.reiko.cars.wheels.TireDesign.Wall;
import com.reiko.cars.wheels.TireMachineBlockEntity;
import com.reiko.cars.wheels.TreadPattern.Preset;
import com.reiko.cars.wheels.WheelDesign;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** DEV ONLY: wheels made by hand: {@code ./gradlew runClient -Pshowcase=wheels:foundry}, or press, shop, mount, balance, cars. */
final class WheelShowcase {
    private static final BlockPos FOUNDRY = new BlockPos(0, -60, 0);
    private static final BlockPos PRESS = new BlockPos(3, -60, 0);
    private static final BlockPos MACHINE = new BlockPos(6, -60, 0);
    private static final BlockPos BALANCER = new BlockPos(9, -60, 0);

    private static final RimDesign STAR = new RimDesign(Spokes.SPLIT, 5, 2, 2, 0, Size.STANDARD, Lip.POLISHED, Cap.CENTER_LOCK, Metal.ALUMINUM, Face.MACHINED, DyeColor.RED);
    private static final RimDesign MESH = new RimDesign(Spokes.MESH, 10, 1, 3, 1, Size.BIG, Lip.POLISHED, Cap.KNOCK_OFF, Metal.GOLD, Face.POLISHED, DyeColor.BLACK);
    private static final TireDesign GRIPPY = new TireDesign(Preset.RAIN.pattern, Rubber.SOFT, TireDesign.Depth.NORMAL, 2, Size.STANDARD, false, Wall.LETTERS, "SKYHOOK");

    private WheelShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(4200);
                player.getInventory().clearContent();
                put(level, FOUNDRY, ModBlocks.WHEEL_FOUNDRY.get());
                put(level, PRESS, ModBlocks.TIRE_PRESS.get());
                put(level, MACHINE, ModBlocks.TIRE_MACHINE.get());
                put(level, BALANCER, ModBlocks.WHEEL_BALANCER.get());
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("shop") : only) {
            t = switch (one) {
                case "foundry" -> foundry(t);
                case "press" -> press(t);
                case "mount" -> mount(t);
                case "balance" -> balance(t);
                case "cars" -> cars(t);
                case "others" -> others(t);
                case "wall" -> wall(t);
                default -> shop(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState().trySetValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
    }

    private static void snap(int time, String name) {
        at(time - 4, mc -> DevShowcase.hover(mc, 1.0, 1.0));
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "wheels_" + name));
    }

    static CustomPart part(WheelDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    private static void hold(int time, ItemStack stack) {
        at(time, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, stack.copy())));
    }

    private static void press(int from, int to) {
        at(from, mc -> {
            mc.options.keyUse.setDown(true);
            KeyMapping.click(mc.options.keyUse.getKey());
        });
        at(to, mc -> mc.options.keyUse.setDown(false));
    }

    private static void use(int time, BlockPos pos) {
        at(time, mc -> server(mc, player -> player.serverLevel().getBlockState(pos).useWithoutItem(player.serverLevel(), player,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false))));
    }

    /** Stands in front of the machine at {@code pos}. */
    private static void before(int time, BlockPos pos, double up, double side, double away) {
        at(time, mc -> aim(mc, pos.getX() + 0.5, pos.getY() + up, pos.getZ() + 0.6, side, 1.62 - up, away));
    }

    // ---- all four of them ----

    private static int shop(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                if (level.getBlockEntity(MACHINE) instanceof TireMachineBlockEntity machine) {
                    machine.use(player, CustomPartItem.fresh(part(STAR)), 0.0);
                    machine.lay(CustomPartItem.fresh(part(GRIPPY)));
                }
                if (level.getBlockEntity(BALANCER) instanceof BalancerBlockEntity balancer) {
                    balancer.put(Mounting.wheel(CustomPartItem.fresh(part(MESH)), CustomPartItem.fresh(part(GRIPPY.withSize(Size.BIG))), 45));
                    balancer.spin();
                }
            });
        });
        at(t + 2, mc -> aim(mc, 4.6, -59.4, 0.5, -0.6, 1.0, 4.7));
        snap(t + 12, "shop");
        String[] names = {"foundry", "press", "machine", "balancer"};
        for (int i = 0; i < 4; i++) {
            int x = i * 3;
            int now = t + 14 + i * 30;
            at(now, mc -> aim(mc, x + 0.5, -59.3, 0.5, 0.9, 0.7, 1.9));
            if (i < 2) {
                at(now, mc -> server(mc, player -> {
                    ServerLevel level = player.serverLevel();
                    BlockPos pos = x == 0 ? FOUNDRY : PRESS;
                    level.setBlock(pos, level.getBlockState(pos).setValue(BlockStateProperties.LIT, true), 3);
                }));
            }
            snap(now + (i == 3 ? 24 : 10), "shop_" + names[i]);
        }
        at(t + 136, mc -> mc.options.hideGui = false);
        return t + 138;
    }

    // ---- the two screens ----

    private static int foundry(int t) {
        before(t, FOUNDRY, 0.7, 0.3, 1.8);
        use(t + 4, FOUNDRY);
        snap(t + 14, "foundry_1plain");
        at(t + 15, mc -> ((FoundryScreen) mc.screen).show(STAR));
        snap(t + 24, "foundry_2star");
        at(t + 25, mc -> ((FoundryScreen) mc.screen).show(MESH));
        snap(t + 34, "foundry_3mesh");
        at(t + 35, mc -> {
            ((FoundryScreen) mc.screen).show(STAR);
            ((WheelScreen<?>) mc.screen).start(1);
        });
        snap(t + 90, "foundry_4melting");
        String[] shots = {"foundry_5pouring", "foundry_6done"};
        boolean[] taken = new boolean[2];
        for (int i = 36; i < 420; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof FoundryScreen screen) || !(screen.forming() instanceof Pouring metal)) {
                    return;
                }
                if (!metal.isPouring() && metal.heat() < (metal.low() + metal.high()) / 2.0F) {
                    screen.keyPressed(GLFW.GLFW_KEY_SPACE, 0, 0);
                } else if (!metal.isOver()) {
                    screen.keyReleased(GLFW.GLFW_KEY_SPACE, 0, 0);
                    screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
                    float want = metal.done() > 0.985F ? 0.0F : metal.wants(metal.done() + 0.03F);
                    int key = metal.flow() < want ? GLFW.GLFW_KEY_W : GLFW.GLFW_KEY_S;
                    screen.keyReleased(key == GLFW.GLFW_KEY_W ? GLFW.GLFW_KEY_S : GLFW.GLFW_KEY_W, 0, 0);
                    screen.keyPressed(key, 0, 0);
                }
                int which = metal.isOver() ? 1 : metal.done() > 0.55F ? 0 : -1;
                if (which >= 0 && !taken[which] && (which == 0 || screen.getMenu().times() > 0)) {
                    taken[which] = true;
                    if (which == 0) {
                        shot(mc, "wheels_" + shots[0]);
                    }
                }
            });
        }
        snap(t + 424, shots[1]);
        at(t + 425, mc -> mc.player.closeContainer());
        return t + 430;
    }

    private static int press(int t) {
        before(t, PRESS, 0.9, 0.3, 1.8);
        use(t + 4, PRESS);
        snap(t + 14, "press_1plain");
        at(t + 15, mc -> ((PressScreen) mc.screen).show(GRIPPY));
        snap(t + 24, "press_2rain");
        at(t + 25, mc -> ((PressScreen) mc.screen).show(GRIPPY.withTread(Preset.PAWS.pattern).withRubber(Rubber.WINTER).withStuds(true).withWall(Wall.WHITEWALL).withDepth(TireDesign.Depth.DEEP)));
        snap(t + 34, "press_3paws");
        at(t + 35, mc -> ((WheelScreen<?>) mc.screen).start(1));
        boolean[] taken = new boolean[1];
        for (int i = 36; i < 460; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof PressScreen screen) || !(screen.forming() instanceof Curing rubber) || rubber.isOver()) {
                    return;
                }
                if (rubber.heat() + 0.2F * rubber.steam() < (rubber.low() + rubber.high()) / 2.0F) {
                    screen.keyPressed(GLFW.GLFW_KEY_SPACE, 0, 0);
                } else {
                    screen.keyReleased(GLFW.GLFW_KEY_SPACE, 0, 0);
                }
                if (rubber.done() > 0.55F && !taken[0]) {
                    taken[0] = true;
                    shot(mc, "wheels_press_4curing");
                }
                if (rubber.isReady()) {
                    screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
                }
            });
        }
        snap(t + 464, "press_5done");
        at(t + 465, mc -> mc.player.closeContainer());
        return t + 470;
    }

    // ---- the two stands ----

    private static int mount(int t) {
        DevShowcase.showHand = true;
        at(t, mc -> server(mc, player -> player.setGameMode(GameType.SURVIVAL)));
        before(t, MACHINE, 0.8, 0.5, 1.5);
        hold(t, ItemStack.EMPTY);
        at(t, mc -> server(mc, player -> {
            player.getInventory().clearContent();
            put(player.serverLevel(), MACHINE, net.minecraft.world.level.block.Blocks.AIR);
            put(player.serverLevel(), MACHINE, ModBlocks.TIRE_MACHINE.get());
            player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(12.0)).forEach(net.minecraft.world.entity.Entity::discard);
        }));
        snap(t + 12, "mount_1empty");
        hold(t + 13, CustomPartItem.fresh(part(STAR)));
        press(t + 16, t + 17);
        snap(t + 26, "mount_2rim");
        hold(t + 27, CustomPartItem.fresh(part(GRIPPY)));
        press(t + 34, t + 35);
        snap(t + 44, "mount_3tire");
        press(t + 48, t + 124);
        snap(t + 72, "mount_4over");
        snap(t + 100, "mount_5over_more");
        press(t + 136, t + 246);
        snap(t + 200, "mount_6air");
        snap(t + 242, "mount_7air_good");
        snap(t + 268, "mount_8wheel");
        return t + 270;
    }

    private static int balance(int t) {
        DevShowcase.showHand = true;
        at(t, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            put(player.serverLevel(), BALANCER, net.minecraft.world.level.block.Blocks.AIR);
            put(player.serverLevel(), BALANCER, ModBlocks.WHEEL_BALANCER.get());
            player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(12.0)).forEach(net.minecraft.world.entity.Entity::discard);
        }));
        before(t, BALANCER, 0.95, 0.35, 1.7);
        hold(t, Mounting.wheel(CustomPartItem.fresh(part(MESH)), CustomPartItem.fresh(part(GRIPPY.withSize(Size.BIG))), 45));
        snap(t + 12, "balance_1empty");
        press(t + 14, t + 15);
        snap(t + 26, "balance_2on");
        press(t + 30, t + 31);
        snap(t + 60, "balance_3spinning");
        snap(t + 104, "balance_4out");
        at(t + 106, mc -> server(mc, player -> {
            if (player.serverLevel().getBlockEntity(BALANCER) instanceof BalancerBlockEntity balancer) {
                balancer.turn(-balancer.off());
            }
        }));
        hold(t + 107, new ItemStack(ModItems.WHEEL_WEIGHTS.get(), 16));
        snap(t + 122, "balance_5top");
        press(t + 124, t + 125);
        snap(t + 136, "balance_6clipped");
        hold(t + 137, ItemStack.EMPTY);
        press(t + 150, t + 151);
        snap(t + 230, "balance_7good");
        return t + 232;
    }

    // ---- on cars ----

    static Build wheels(Build build, RimDesign rim, int paint, TireDesign tire) {
        for (int i = 0; i < 4; i++) {
            build = build.with(PartSlot.RIMS.get(i), Fitted.tight(part(rim)).withColor(paint).withSetting(Balance.setting(5)));
            build = build.with(PartSlot.TIRES.get(i), Fitted.tight(part(tire)));
        }
        return build;
    }

    private static int cars(int t) {
        CarType[] types = {CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME};
        RimDesign[] rims = {STAR, STAR.withSpokes(Spokes.HOLES).withLip(Lip.BEADLOCK).withSize(Size.SMALL).withMetal(Metal.STEEL).withFace(Face.PAINTED), MESH};
        TireDesign[] tires = {GRIPPY, GRIPPY.withTread(Preset.MUD.pattern).withSize(Size.SMALL).withWidth(3).withDepth(TireDesign.Depth.DEEP), GRIPPY.withSize(Size.BIG).withWall(Wall.RED_LINE)};
        int[] paint = {0x1D1D21, 0xB02E26, 0xFFFFFF};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                for (int i = 0; i < types.length; i++) {
                    custom(player.serverLevel(), types[i], wheels(Examples.of(types[i]), rims[i], paint[i], tires[i]), 30.0 + i * 12.0, 0.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < types.length; i++) {
            double x = 30.0 + i * 12.0;
            int now = t + 6 + i * 24;
            CarType type = types[i];
            at(now, mc -> aim(mc, x, -59.4, 0.0, type.width / 2.0 + 1.6, 0.4, 2.2));
            snap(now + 11, "car_" + type.id());
            at(now + 12, mc -> aim(mc, x + type.width / 2.0, -59.6, type.length * 0.31, 0.75, 0.1, 0.25));
            snap(now + 22, "car_" + type.id() + "_close");
        }
        return t + 6 + types.length * 24;
    }

    /** On a ready-made car, and on a trailer. */
    private static int others(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.setGameMode(GameType.CREATIVE);
                CarEntity sedan = ModEntities.car(CarType.SEDAN).create(level);
                sedan.moveTo(80.0, -60.0, 0.0, 0.0F, 0.0F);
                sedan.restomod().setBuild(wheels(sedan.restomod().build(), MESH.withMetal(Metal.COPPER), 0xFFFFFF, GRIPPY.withSize(Size.BIG).withWall(Wall.WHITEWALL)));
                level.addFreshEntity(sedan);
                ExampleTrailers.Example box = ExampleTrailers.ALL.stream().filter(one -> one.type() == TrailerType.TANDEM_TRAILER_FRAME).findFirst().orElseThrow();
                CustomTrailer trailer = (CustomTrailer) ModEntities.trailer(box.type()).create(level);
                trailer.moveTo(92.0, -60.0, 0.0, 0.0F, 0.0F);
                trailer.setBuild(wheels(box.build(), STAR.withSpokes(Spokes.TURBINE).withCount(9), 0xFFFFFF, GRIPPY));
                trailer.setColor(box.color());
                level.addFreshEntity(trailer);
            });
        });
        at(t + 6, mc -> aim(mc, 80.0, -59.4, 0.0, 2.6, 0.5, 2.6));
        snap(t + 20, "other_sedan");
        at(t + 21, mc -> aim(mc, 92.0, -59.4, 0.0, 3.4, 0.6, 1.6));
        snap(t + 35, "other_trailer");
        return t + 37;
    }

    /** Every kind of spokes there is, three of each. */
    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.setGameMode(GameType.CREATIVE);
                Preset[] treads = {Preset.RAIN, Preset.MUD, Preset.PAWS};
                Metal[] metals = {Metal.ALUMINUM, Metal.GOLD, Metal.STEEL};
                for (Spokes spokes : Spokes.values()) {
                    for (int row = 0; row < 3; row++) {
                        BlockPos back = new BlockPos(110 + spokes.ordinal(), -60 + row, 0);
                        level.setBlock(back, net.minecraft.world.level.block.Blocks.GRAY_CONCRETE.defaultBlockState(), 3);
                        RimDesign rim = RimDesign.PLAIN.withSpokes(spokes).withCount(new int[] {5, 10, 7}[row]).withWidth(new int[] {2, 1, 3}[row]).withDepth(row)
                                .withLip(Lip.values()[(row + 1) % 3]).withCap(Cap.values()[(spokes.ordinal() + row) % 5]).withMetal(metals[row])
                                .withFace(row == 2 ? Face.PAINTED : Face.POLISHED).withAccent(DyeColor.byId(spokes.ordinal() * 3 % 16));
                        ItemStack wheel = Mounting.wheel(CustomPartItem.stack(Fitted.tight(part(rim)).withColor(row == 2 ? DyeColor.byId(spokes.ordinal() * 5 % 15).getTextureDiffuseColor() & 0xFFFFFF : 0xFFFFFF)), CustomPartItem.fresh(part(GRIPPY.withTread(treads[row].pattern).withWall(Wall.values()[row]))), 0);
                        ItemFrame frame = new ItemFrame(level, back.south(), Direction.SOUTH);
                        frame.setItem(wheel, false);
                        frame.setInvisible(true);
                        level.addFreshEntity(frame);
                    }
                }
            });
        });
        at(t + 4, mc -> aim(mc, 114.5, -58.5, 1.0, 0.0, 0.0, 3.6));
        snap(t + 24, "wall");
        return t + 26;
    }
}
