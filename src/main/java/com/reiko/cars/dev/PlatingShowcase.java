package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.plating.EngravingScreen;
import com.reiko.cars.client.plating.PlatingScreen;
import com.reiko.cars.client.plating.TankScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.plating.Dipping;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.EngravingPattern;
import com.reiko.cars.plating.Graving;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.Plating.Metal;
import com.reiko.cars.plating.Plating.Sheen;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: plated parts and cared-for cars: {@code ./gradlew runClient -Pshowcase=plating:cars}. */
final class PlatingShowcase {
    private static final BlockPos WHEEL = new BlockPos(0, -60, 0);
    private static final BlockPos TANK = new BlockPos(2, -60, 0);
    private static final BlockPos BENCH = new BlockPos(4, -60, 0);

    private PlatingShowcase() {
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState().trySetValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
    }

    /** Stands the player at {@code pos} with some parts, buffed to start with if {@code buffed}, and opens it. */
    private static void open(int t, BlockPos pos, boolean buffed) {
        at(t, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            Plating plating = new Plating(Metal.POLISHED, Sheen.MIRROR, 96, 0, null, null);
            for (CustomPart part : CustomParts.ALL) {
                if (Platable.takes(part) && player.getInventory().getFreeSlot() < 12 && part.index() % 23 == 5) {
                    ItemStack stack = CustomPartItem.fresh(part);
                    if (buffed) {
                        stack.set(ModDataComponents.PLATING.get(), plating);
                    }
                    player.getInventory().add(stack);
                }
            }
            for (var item : List.of(ModItems.POLISHING_COMPOUND.get(), Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.GOLD_NUGGET, Items.QUARTZ, Items.COAL, Items.RED_DYE, Items.BLACK_DYE)) {
                player.getInventory().add(new ItemStack(item, 32));
            }
        }));
        at(t + 2, mc -> aim(mc, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.2, 0.9, 1.6));
        at(t + 8, mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false)));
    }

    private static PlatingScreen screen(Minecraft mc) {
        return (PlatingScreen) mc.screen;
    }

    private static int shop(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 2.5, -59.6, 0.5, 0.6, 1.0, 3.4);
        });
        at(t + 16, mc -> shot(mc, "plating_shop"));
        at(t + 17, mc -> aim(mc, 2.5, -59.6, 0.5, -1.4, 1.6, 1.6));
        at(t + 28, mc -> shot(mc, "plating_shop_close"));
        return t + 30;
    }

    private static int buff(int t) {
        open(t, WHEEL, false);
        at(t + 14, mc -> shot(mc, "buff_pick"));
        at(t + 16, mc -> screen(mc).start(1));
        int from = t + 17;
        for (int i = 0; i < 360; i++) {
            int step = i;
            at(from + i, mc -> {
                if (mc.screen instanceof PlatingScreen screen && screen.isWorking()) {
                    float at = Math.abs(step * 0.045F % 2.0F - 1.0F);
                    DevShowcase.hover(mc, (mc.getWindow().getGuiScaledWidth() - 260) / 2.0 + 260.0 * at, 100);
                    screen.hold(true);
                }
            });
        }
        at(from + 90, mc -> shot(mc, "buff_cut"));
        at(from + 240, mc -> shot(mc, "buff_fine"));
        at(from + 380, mc -> shot(mc, "buff_done"));
        at(from + 382, mc -> mc.player.closeContainer());
        return from + 384;
    }

    private static int tank(int t) {
        open(t, TANK, true);
        at(t + 12, mc -> TankScreen.choose(Metal.BLACK_CHROME, Sheen.MIRROR, Metal.GOLD));
        at(t + 16, mc -> shot(mc, "tank_pick"));
        at(t + 18, mc -> screen(mc).start(1));
        int from = t + 19;
        for (int i = 0; i < 620; i++) {
            at(from + i, mc -> {
                if (mc.screen instanceof TankScreen screen && screen.isWorking() && screen.forming() instanceof Dipping dipping) {
                    screen.hold(dipping.heat() < (dipping.low() + dipping.high()) / 2.0F);
                    if (dipping.isReady()) {
                        screen.lift();
                    }
                }
            });
        }
        at(from + 60, mc -> shot(mc, "tank_copper"));
        at(from + 330, mc -> shot(mc, "tank_chrome"));
        at(from + 622, mc -> shot(mc, "tank_done"));
        at(from + 624, mc -> mc.player.closeContainer());
        return from + 626;
    }

    private static int engrave(int t) {
        open(t, BENCH, true);
        at(t + 12, mc -> ((EngravingScreen) mc.screen).take(engraved("roses", Engraving.Place.ALL_OVER, Engraving.Fill.ENAMEL, DyeColor.RED, "")));
        at(t + 18, mc -> shot(mc, "engrave_pick"));
        at(t + 20, mc -> screen(mc).start(1));
        int from = t + 21;
        for (int i = 0; i < 330; i++) {
            at(from + i, mc -> {
                if (mc.screen instanceof EngravingScreen screen && screen.isWorking() && screen.forming() instanceof Graving graving) {
                    DevShowcase.hover(mc, 200, (mc.getWindow().getGuiScaledHeight() - 222) / 2.0 + 90 + 52 * graving.line(Math.min(1.0F, graving.done() + 0.012F)));
                    screen.hold(true);
                }
            });
        }
        at(from + 120, mc -> shot(mc, "engrave_cut"));
        at(from + 345, mc -> shot(mc, "engrave_done"));
        at(from + 347, mc -> mc.player.closeContainer());
        return from + 349;
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                put(player.serverLevel(), WHEEL, ModBlocks.BUFFING_WHEEL.get());
                put(player.serverLevel(), TANK, ModBlocks.PLATING_TANK.get());
                put(player.serverLevel(), BENCH, ModBlocks.ENGRAVERS_BENCH.get());
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("cars") : only) {
            t = switch (one) {
                case "shop" -> shop(t);
                case "buff" -> buff(t);
                case "tank" -> tank(t);
                case "engrave" -> engrave(t);
                default -> cars(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static Engraving engraved(String pattern, Engraving.Place place, Engraving.Fill fill, DyeColor enamel, String words) {
        return Engraving.PLAIN.withPattern(EngravingPattern.ready(pattern)).withPlace(place).withFill(fill, enamel).withWords(words).withCut(96);
    }

    /** {@code type}'s example with everything that can be plated plated. */
    static Build plated(CarType type, Plating plating) {
        Build build = Examples.of(type);
        for (PartSlot slot : build.slots()) {
            if (Platable.takes(build.part(slot))) {
                build = build.with(slot, build.get(slot).withPlating(plating));
            }
        }
        return build;
    }

    private static int cars(int t) {
        CarType[] types = {CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME, CarType.CHOPPER_FRAME};
        Plating[] platings = {
            new Plating(Metal.CHROME, Sheen.MIRROR, 97, 96, Metal.GOLD, engraved("scrolls", Engraving.Place.ALL_OVER, Engraving.Fill.INK, DyeColor.RED, "")),
            new Plating(Metal.BLACK_CHROME, Sheen.MIRROR, 95, 94, Metal.GOLD, engraved("flames", Engraving.Place.BAND, Engraving.Fill.GOLD, DyeColor.RED, "")),
            new Plating(Metal.GOLD, Sheen.SATIN, 95, 90, null, engraved("web", Engraving.Place.ONCE, Engraving.Fill.ENAMEL, DyeColor.RED, "REIKO")),
            new Plating(Metal.CHROME, Sheen.MIRROR, 97, 97, null, null)};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                for (int i = 0; i < types.length; i++) {
                    custom(player.serverLevel(), types[i], plated(types[i], platings[i]), 30.0 + i * 12.0, 0.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < types.length; i++) {
            double x = 30.0 + i * 12.0;
            int now = t + 6 + i * 24;
            CarType type = types[i];
            at(now, mc -> aim(mc, x, -59.4, 0.0, type.width / 2.0 + 1.5, 0.5, -type.length * 0.5));
            at(now + 11, mc -> shot(mc, "plated_" + type.id()));
            at(now + 12, mc -> aim(mc, x, -59.4, -type.length * 0.3, 0.9, 0.35, -1.7));
            at(now + 22, mc -> shot(mc, "plated_" + type.id() + "_close"));
        }
        return t + 6 + types.length * 24;
    }
}
