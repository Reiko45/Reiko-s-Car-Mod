package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.bodyshop.PanelWork.Coat;
import com.reiko.cars.bodyshop.PanelWork.Spot;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.composite.CompositeScreen;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.Fiber;
import com.reiko.cars.composite.Mold;
import com.reiko.cars.composite.Moldable;
import com.reiko.cars.composite.Rolling;
import com.reiko.cars.composite.Samples;
import com.reiko.cars.composite.Weave;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.gametest.SteadyHands;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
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

/** DEV ONLY: light body panels and what they're made with: {@code ./gradlew runClient -Pshowcase=composites:cars} (or shop, mold, layup, bake, trim, weaves, cracks, items). */
final class CompositeShowcase {
    private static final BlockPos TABLE = new BlockPos(0, -60, 0);
    private static final BlockPos OVEN = new BlockPos(2, -60, 0);
    private static SteadyHands hands;

    private CompositeShowcase() {
    }

    private static void put(ServerLevel level, BlockPos pos, Block block, boolean lit) {
        level.setBlock(pos, block.defaultBlockState().trySetValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).trySetValue(BlockStateProperties.LIT, lit), 3);
    }

    /** Stands the player at {@code pos} with {@code things} and everything it takes, and opens it. */
    private static void open(int t, BlockPos pos, ItemStack... things) {
        at(t, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            for (ItemStack thing : things) {
                player.getInventory().add(thing.copy());
            }
            for (var item : List.of(ModItems.CARBON_CLOTH.get(), ModItems.FIBERGLASS_CLOTH.get(), ModItems.ARAMID_CLOTH.get(), ModItems.EPOXY_RESIN.get(), ModItems.HONEYCOMB_CORE.get(), Items.HONEYCOMB, Items.RED_DYE, Items.BLUE_DYE)) {
                player.getInventory().add(new ItemStack(item, 40));
            }
        }));
        at(t + 2, mc -> aim(mc, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.2, 0.9, 1.6));
        at(t + 8, mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false)));
    }

    /** Has somebody who can do it do what's been started, for {@code ticks}. */
    private static void work(int from, int ticks) {
        for (int i = 0; i < ticks; i++) {
            at(from + i, mc -> {
                if (!(mc.screen instanceof CompositeScreen screen) || !screen.isWorking()) {
                    hands = null;
                    return;
                }
                if (hands == null) {
                    hands = new SteadyHands(screen.job());
                }
                hands.next();
                double[] where = screen.job() instanceof com.reiko.cars.composite.Baking ? new double[] {200, 120} : screen.onScreen(hands.x, hands.y);
                screen.hand(where[0], where[1], hands.holds);
                if (hands.presses) {
                    screen.press();
                }
            });
        }
    }

    private static CompositeScreen screen(Minecraft mc) {
        return (CompositeScreen) mc.screen;
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    private static final Mold HOOD = Mold.off(tight("hood_scoop"), 96);

    private static int mold(int t) {
        open(t, TABLE, CustomPartItem.stack(tight("hood_scoop").withColor(0xC2382E)), CustomPartItem.stack(tight("door_plain").withColor(0x2E5EAA)));
        at(t + 16, mc -> shot(mc, "composite_mold_pick"));
        at(t + 18, mc -> screen(mc).start());
        work(t + 20, 420);
        at(t + 90, mc -> shot(mc, "composite_mold_rolling"));
        at(t + 445, mc -> shot(mc, "composite_mold_done"));
        at(t + 447, mc -> mc.player.closeContainer());
        return t + 450;
    }

    private static int layup(int t) {
        open(t, TABLE, HOOD.stack(), Mold.off(tight("spoiler_ducktail"), 88).stack(), CustomPartItem.stack(tight("door_plain").withColor(0x2E5EAA)), Samples.part("roof_hard", Composite.CARBON));
        at(t + 12, mc -> CompositeScreen.choose(Composite.CARBON.withLayers(Fiber.CARBON, 3, true), CompositeScreen.Coat.CLEAR, null));
        at(t + 16, mc -> shot(mc, "composite_layup_pick"));
        at(t + 17, mc -> CompositeScreen.choose(Composite.CARBON.withCloth(Fiber.HYBRID, Weave.TWILL, true).withLayers(Fiber.GLASS, 6, false), CompositeScreen.Coat.CLEAR, DyeColor.RED));
        at(t + 20, mc -> shot(mc, "composite_layup_pick_hybrid"));
        at(t + 21, mc -> CompositeScreen.choose(Composite.CARBON.withLayers(Fiber.CARBON, 3, false), CompositeScreen.Coat.CLEAR, null));
        at(t + 22, mc -> screen(mc).start());
        work(t + 24, 420);
        at(t + 50, mc -> shot(mc, "composite_layup_dry"));
        at(t + 130, mc -> shot(mc, "composite_layup_rolling"));
        at(t + 440, mc -> shot(mc, "composite_layup_done"));
        at(t + 442, mc -> mc.player.closeContainer());
        return t + 446;
    }

    private static Mold wet(boolean baked) {
        return HOOD.with(new Mold.Layup(Composite.CARBON.withWork(97, 96, 0, 96), Optional.empty(), Long.MAX_VALUE / 4, baked));
    }

    private static int bake(int t) {
        open(t, OVEN, wet(false).stack());
        at(t + 16, mc -> shot(mc, "composite_bake_pick"));
        at(t + 18, mc -> screen(mc).start());
        work(t + 20, 540);
        at(t + 170, mc -> shot(mc, "composite_bake_pressure"));
        at(t + 420, mc -> shot(mc, "composite_bake_hot"));
        at(t + 560, mc -> shot(mc, "composite_bake_done"));
        at(t + 562, mc -> mc.player.closeContainer());
        return t + 566;
    }

    private static int trim(int t) {
        open(t, TABLE, wet(true).stack());
        at(t + 16, mc -> shot(mc, "composite_trim_pick"));
        at(t + 18, mc -> screen(mc).start());
        work(t + 20, 280);
        at(t + 110, mc -> shot(mc, "composite_trim_cutting"));
        at(t + 300, mc -> shot(mc, "composite_trim_done"));
        at(t + 302, mc -> mc.player.closeContainer());
        return t + 306;
    }

    /** The two of them in the world, with something on the table. */
    private static int shop(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                put(player.serverLevel(), TABLE, ModBlocks.LAYUP_TABLE.get(), true);
                put(player.serverLevel(), OVEN, ModBlocks.AUTOCLAVE.get(), true);
                if (player.serverLevel().getBlockEntity(TABLE) instanceof com.reiko.cars.composite.LayupTableBlockEntity table) {
                    table.show(wet(true).stack());
                }
            });
            aim(mc, 1.5, -59.3, 0.5, 0.4, 0.9, 1.9);
        });
        at(t + 16, mc -> shot(mc, "composite_shop"));
        at(t + 17, mc -> server(mc, player -> {
            if (player.serverLevel().getBlockEntity(TABLE) instanceof com.reiko.cars.composite.LayupTableBlockEntity table) {
                table.show(Mold.off(tight("door_plain"), 90).stack());
            }
        }));
        at(t + 18, mc -> aim(mc, 0.5, -59.2, 0.5, 0.3, 1.0, 1.2));
        at(t + 28, mc -> shot(mc, "composite_table"));
        at(t + 29, mc -> server(mc, player -> {
            put(player.serverLevel(), TABLE, ModBlocks.LAYUP_TABLE.get(), false);
            put(player.serverLevel(), OVEN, ModBlocks.AUTOCLAVE.get(), false);
        }));
        at(t + 30, mc -> mc.options.hideGui = false);
        return t + 32;
    }

    /** {@code type}'s example with every panel that can be made of cloth made of what {@code of} says. */
    static Build light(CarType type, Function<PartKind, Composite> of) {
        Build build = Examples.of(type);
        for (PartSlot slot : build.slots()) {
            CustomPart part = build.part(slot);
            Composite composite = Moldable.takes(part) ? of.apply(part.kind()) : null;
            if (composite != null) {
                build = build.with(slot, build.get(slot).withComposite(composite));
            }
        }
        return build;
    }

    private static int cars(int t) {
        CarType[] types = {CarType.SPORT_FRAME, CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME};
        List<Function<PartKind, Composite>> of = List.of(
                kind -> kind == PartKind.DOOR || kind == PartKind.REAR ? null : Composite.CARBON,
                kind -> Samples.FORGED,
                kind -> kind == PartKind.HOOD || kind == PartKind.ROOF || kind == PartKind.SPOILER ? Samples.HYBRID : null,
                kind -> kind == PartKind.HOOD ? Samples.CUBES : kind == PartKind.ROOF ? Samples.SPREAD : kind == PartKind.DOOR ? Samples.ARAMID : Composite.CARBON.withCoat(null, true),
                kind -> null);
        int[] colors = {0xE8E8E4, 0xB03A2E, 0x20242A, 0x2E5EAA, 0xE8E8E4};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                for (int i = 0; i < types.length; i++) {
                    custom(player.serverLevel(), types[i], light(types[i], of.get(i)), 30.0 + i * 12.0, 0.0, 0.0F).setColor(colors[i]);
                }
            });
        });
        for (int i = 0; i < types.length; i++) {
            double x = 30.0 + i * 12.0;
            int now = t + 6 + i * 24;
            int n = i;
            CarType type = types[i];
            at(now, mc -> aim(mc, x, -59.4, 0.0, type.width / 2.0 + 0.9, 1.0, type.length * 0.5 + 0.9));
            at(now + 11, mc -> shot(mc, "composite_" + n + "_" + type.id()));
            at(now + 12, mc -> aim(mc, x, -59.25, type.length * 0.3, 0.7, 0.75, 1.1));
            at(now + 22, mc -> shot(mc, "composite_" + n + "_" + type.id() + "_close"));
        }
        return t + 6 + types.length * 24;
    }

    /** One hood in every cloth there is. */
    private static int weaves(int t) {
        List<Composite> all = new ArrayList<>();
        for (Fiber fiber : Fiber.values()) {
            for (Weave weave : Weave.values()) {
                all.add(Composite.CARBON.withCloth(fiber, weave, false).withCoat(fiber == Fiber.HYBRID ? DyeColor.byId(weave.ordinal() * 3 + 1) : null, false));
            }
        }
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                player.getInventory().clearContent();
                for (int i = 0; i < all.size(); i++) {
                    player.getInventory().setItem(9 + i, Samples.part("hood_flat", all.get(i)));
                }
                for (ItemStack stack : Samples.all()) {
                    player.getInventory().add(stack);
                }
                player.getInventory().add(wet(false).stack());
                player.getInventory().add(new ItemStack(ModItems.PATCH_KIT.get()));
            });
        });
        at(t + 6, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 8, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 88 + 9, mc.getWindow().getGuiScaledHeight() / 2.0 + 10));
        at(t + 16, mc -> shot(mc, "composite_items"));
        at(t + 17, mc -> mc.setScreen(null));
        return t + 20;
    }

    /** A crash with a steel nose, and the same with a carbon one; and that patched. */
    private static int cracks(int t) {
        List<CustomCar> cars = new ArrayList<>();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                Fiber[] of = {null, Fiber.CARBON, Fiber.GLASS, Fiber.CARBON};
                for (int i = 0; i < of.length; i++) {
                    Fiber fiber = of[i];
                    CustomCar car = custom(player.serverLevel(), CarType.SPORT_FRAME, fiber == null ? Examples.of(CarType.SPORT_FRAME) : light(CarType.SPORT_FRAME, kind -> Composite.CARBON.withCloth(fiber, Weave.TWILL, false)), 30.0 + i * 8.0, 30.0, 0.0F);
                    car.setColor(0x2E5EAA);
                    car.crash(0.55, 0.0, null);
                    cars.add(car);
                }
            });
        });
        at(t + 4, mc -> server(mc, player -> {
            // The last one's half mended: a patch here, filler sanded there.
            BodyShopShowcase.set(cars.getLast(), CarDamage.Zone.FRONT, n -> switch (PanelWork.column(n)) {
                case 0 -> new Spot(0.0F, 0.03F, 0.1F, Coat.BARE, 0);
                case 1 -> new Spot(0.0F, 0.004F, 0.9F, Coat.BARE, 0);
                default -> null;
            });
        }));
        for (int i = 0; i < 4; i++) {
            double x = 30.0 + i * 8.0;
            int now = t + 8 + i * 12;
            int n = i;
            at(now, mc -> aim(mc, x, -59.5, 30.0 + 1.2, 1.2, 0.8, 1.8));
            at(now + 11, mc -> shot(mc, "composite_crash_" + n));
        }
        return t + 58;
    }

    /** The three there are in the creative menu. */
    private static int hero(int t) {
        List<Examples.Wild> all = Examples.light();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                for (int i = 0; i < all.size(); i++) {
                    custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 30.0 + i * 12.0, -30.0, 0.0F).setColor(all.get(i).color());
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            double x = 30.0 + i * 12.0;
            int now = t + 6 + i * 36;
            Examples.Wild one = all.get(i);
            float wide = one.type().width;
            float half = one.type().length * 0.5F;
            at(now, mc -> aim(mc, x, -59.35, -30.0, wide / 2.0 + 0.8, 0.85, half + 0.7));
            at(now + 11, mc -> shot(mc, "composite_hero_" + one.id()));
            at(now + 12, mc -> aim(mc, x, -59.3, -30.0, wide / 2.0 + 1.3, 0.7, 0.5));
            at(now + 22, mc -> shot(mc, "composite_hero_" + one.id() + "_side"));
            at(now + 23, mc -> aim(mc, x, -59.3, -30.0, -wide / 2.0 - 0.8, 1.0, -half - 0.6));
            at(now + 34, mc -> shot(mc, "composite_hero_" + one.id() + "_back"));
        }
        return t + 8 + all.size() * 36;
    }

    /** The pages of the Car Manual about it. */
    private static int guide(int t) {
        for (int page = 0; page < 16; page += 2) {
            int from = page;
            at(t, mc -> com.reiko.cars.guide.Guide.open("custom/composites", from));
            at(t + 8, mc -> shot(mc, "composite_guide_" + (char) ('a' + from / 2)));
            t += 10;
        }
        return t;
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                put(player.serverLevel(), TABLE, ModBlocks.LAYUP_TABLE.get(), false);
                put(player.serverLevel(), OVEN, ModBlocks.AUTOCLAVE.get(), false);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("cars") : only) {
            t = switch (one) {
                case "shop" -> shop(t);
                case "mold" -> mold(t);
                case "layup" -> layup(t);
                case "bake" -> bake(t);
                case "trim" -> trim(t);
                case "weaves" -> weaves(t);
                case "cracks" -> cracks(t);
                case "hero" -> hero(t);
                case "guide" -> guide(t);
                default -> cars(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }
}
