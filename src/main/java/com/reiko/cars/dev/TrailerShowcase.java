package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.trailer;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameTableBlock;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.chassis.TrailerDesign.Line;
import com.reiko.cars.chassis.TrailerTemplate;
import com.reiko.cars.client.chassis.TrailerTableScreen;
import com.reiko.cars.client.custom.BlueprintScreen;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.welding.Seams;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Trailers of people's own: ./gradlew runClient -Pshowcase=owntrailers (or owntrailers:screens, table, weld, hero, lineup, bare, templates, towed, loaded, paper, guide). */
final class TrailerShowcase {
    private static final BlockPos TABLE = new BlockPos(0, -60, 0);
    private static final List<Entity> THERE = new ArrayList<>();

    private TrailerShowcase() {
    }

    static void script(List<String> what) {
        int t = 60;
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                for (int x = -34; x <= 34; x++) {
                    for (int z = -24; z <= 24; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                player.getInventory().clearContent();
            });
        });
        for (String one : what) {
            t = switch (one) {
                case "screens" -> screens(t);
                case "table" -> table(t);
                case "weld" -> weld(t);
                case "bare" -> each(t, true);
                case "lineup" -> each(t, false);
                case "templates" -> templates(t);
                case "towed" -> towed(t);
                case "loaded" -> loaded(t);
                case "paper" -> paper(t);
                case "guide" -> guide(t);
                default -> hero(t);
            };
        }
        at(t + 10, mc -> mc.stop());
    }

    private static void clear(ServerLevel level) {
        THERE.forEach(Entity::discard);
        THERE.clear();
        level.removeBlock(TABLE, false);
    }

    private static CustomTrailer put(ServerLevel level, ExampleTrailers.Example one, Build build, double x, double z, float yaw) {
        CustomTrailer out = trailer(level, one.type(), build, one.color(), x, z, yaw);
        THERE.add(out);
        return out;
    }

    private static FrameTableBlockEntity table(ServerLevel level) {
        level.setBlockAndUpdate(TABLE, ModBlocks.FRAME_TABLE.get().defaultBlockState().setValue(FrameTableBlock.FACING, Direction.NORTH));
        return (FrameTableBlockEntity) level.getBlockEntity(TABLE);
    }

    private static TrailerDesign own(String id) {
        return ExampleTrailers.get(id).build().work().form().trailer();
    }

    /** The table's screen, page by page and from all round. */
    private static int screens(int t) {
        at(t, mc -> aim(mc, 0.5, -59.5, 0.5, 0.0, 1.5, -2.5)); // (whoever's too far off can't look at it)
        t += 3;
        at(t, mc -> server(mc, player -> {
            clear(player.serverLevel());
            for (FrameDesign.Metal metal : FrameDesign.Metal.values()) {
                player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(metal), 48));
            }
            player.setGameMode(GameType.SURVIVAL);
            FrameTableBlockEntity table = table(player.serverLevel());
            table.takeUp(player, ItemStack.EMPTY, TrailerTemplate.fresh());
            FrameTableMenu.open(player, table);
        }));
        t += 40; // (the server has a floor to lay first)
        at(t, mc -> shot(mc, "owntrailers_00_fresh"));
        t += 2;
        TrailerDesign wrong = TrailerTemplate.TEARDROP.of("", FrameDesign.Metal.STEEL, 0).move(Line.FLOOR, 0, 0, 12).axles(20);
        Object[][] shown = {{own("raindrop"), 0, 0, 0}, {own("raindrop"), 1, 1, 0}, {own("arrowhead"), 3, 0, 0}, {own("arrowhead"), 1, 2, 2}, {own("downhill"), 0, 3, 1}, {own("low_tide"), 0, 1, 2},
                {own("low_tide"), 3, 2, 1}, {own("big_ask"), 0, 2, 3}, {wrong, 0, 3, 2}, {own("slipper"), 2, 0, 1}};
        for (int i = 0; i < shown.length; i++) {
            Object[] one = shown[i];
            int n = i + 1;
            at(t, mc -> ((TrailerTableScreen) mc.screen).demo((TrailerDesign) one[0], (int) one[1], (int) one[2], (int) one[3]));
            at(t + 4, mc -> shot(mc, String.format("owntrailers_%02d_screen", n)));
            t += 5;
        }
        at(t, mc -> mc.player.closeContainer());
        at(t + 1, mc -> server(mc, player -> player.setGameMode(GameType.CREATIVE)));
        return t + 2;
    }

    /** The table with a little model on it. */
    private static int table(int t) {
        at(t, mc -> server(mc, player -> {
            clear(player.serverLevel());
            table(player.serverLevel()).takeUp(player, ItemStack.EMPTY, own("arrowhead"));
        }));
        at(t + 1, mc -> aim(mc, 0.5, -59.2, 0.5, -1.1, 0.8, -1.5));
        at(t + 20, mc -> shot(mc, "owntrailers_20_table"));
        return t + 22;
    }

    /** Welds up a joint of a frame that's only tacked. */
    private static int weld(int t) {
        TrailerDesign design = own("arrowhead");
        at(t, mc -> {
            DevShowcase.showHand = true;
            mc.options.hideGui = false;
            server(mc, player -> {
                clear(player.serverLevel());
                player.setGameMode(GameType.CREATIVE);
                put(player.serverLevel(), ExampleTrailers.get("arrowhead"), Build.EMPTY.withWork(Metalwork.of(design, false)), 0.0, 0.0, 180.0F);
                player.getInventory().clearContent();
                player.getInventory().setItem(8, new ItemStack(ModItems.WELDING_ROD.get(), 64));
            });
        });
        FrameShowcase.hold(t + 2, new ItemStack(ModItems.WELDER.get()));
        at(t + 3, mc -> aim(mc, 0.0, -59.5, -2.0, 2.4, 1.8, -2.8));
        at(t + 18, mc -> shot(mc, "owntrailers_21_tacked"));
        at(t + 19, mc -> {
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity instanceof CustomTrailer frame) {
                    float[] bit = Seams.of(frame.layout(), Metalwork.Seam.JOINTS).getFirst().bits().getFirst().at(0.5F);
                    Vec3 to = PartPicker.Spot.of(frame).toWorld(bit);
                    aim(mc, to.x, to.y, to.z, 0.7, 1.0, -1.1);
                }
            }
        });
        at(t + 28, mc -> shot(mc, "owntrailers_22_aimed"));
        FrameShowcase.press(t + 30, t + 54);
        at(t + 44, mc -> shot(mc, "owntrailers_23_welding"));
        at(t + 62, mc -> shot(mc, "owntrailers_24_welded"));
        at(t + 63, mc -> {
            DevShowcase.showHand = false;
            mc.options.hideGui = true;
        });
        return t + 64;
    }

    /** All of them, one by one, from in front and from behind: finished, or only their frames. */
    private static int each(int t, boolean bare) {
        for (ExampleTrailers.Example one : ExampleTrailers.OWN) {
            float all = one.build().work().form().trailer().length / 16.0F + 2.0F;
            at(t, mc -> server(mc, player -> {
                clear(player.serverLevel());
                put(player.serverLevel(), one, bare ? Build.EMPTY.withWork(one.build().work()) : one.build(), 0.0, 0.0, 180.0F);
            }));
            at(t + 1, mc -> aim(mc, 0.0, -59.2, -0.5, all * 0.55, all * 0.32, -all * 0.62));
            at(t + 20, mc -> shot(mc, "owntrailers_30_" + (bare ? "bare_" : "") + one.id() + "_1"));
            at(t + 21, mc -> aim(mc, 0.0, -59.2, 0.0, -all * 0.55, all * 0.28, all * 0.62));
            at(t + 30, mc -> shot(mc, "owntrailers_30_" + (bare ? "bare_" : "") + one.id() + "_2"));
            t += 31;
        }
        return t;
    }

    /** What there is to start from, dressed alike. */
    private static int templates(int t) {
        for (TrailerTemplate template : TrailerTemplate.values()) {
            TrailerDesign design = template.of("", FrameDesign.Metal.STEEL, 1);
            float all = design.length / 16.0F + 2.0F;
            at(t, mc -> server(mc, player -> {
                clear(player.serverLevel());
                Build build = ExampleTrailers.over(design, 0x2F6FB0, "side_box gate_doors " + (design.outside ? "tfender_round" : "tfender_flaps"));
                THERE.add(trailer(player.serverLevel(), design.type(), build, 0x2F6FB0, 0.0, 0.0, 180.0F));
            }));
            at(t + 1, mc -> aim(mc, 0.0, -59.0, 0.0, all * 0.55, all * 0.3, -all * 0.62));
            at(t + 20, mc -> shot(mc, "owntrailers_31_" + template.id()));
            t += 21;
        }
        return t;
    }

    /** The six of them on one picture. */
    private static int hero(int t) {
        double[][] at = {{4.2, -6.2, 226.0}, {-0.4, -4.2, 222.0}, {-4.2, -7.2, 214.0}, {9.6, -0.6, 236.0}, {3.4, 3.6, 236.0}, {-7.4, 1.8, 222.0}};
        String[] ids = {"raindrop", "arrowhead", "slipper", "low_tide", "downhill", "big_ask"};
        at(t, mc -> server(mc, player -> {
            clear(player.serverLevel());
            for (int i = 0; i < ids.length; i++) {
                ExampleTrailers.Example one = ExampleTrailers.get(ids[i]);
                put(player.serverLevel(), one, one.build(), at[i][0], at[i][1], (float) at[i][2]);
            }
        }));
        at(t + 1, mc -> aim(mc, 0.6, -59.0, -3.0, 0.4, 3.9, -10.0));
        at(t + 34, mc -> shot(mc, "owntrailers_40_hero"));
        return t + 36;
    }

    /** {@code id} behind {@code truck}. */
    private static CustomTrailer hitch(ServerLevel level, String id, CarEntity truck) {
        ExampleTrailers.Example one = ExampleTrailers.get(id);
        CustomTrailer out = put(level, one, one.build(), 0.0, 40.0, truck.getYRot());
        Vec3 at = truck.hitchPoint(one.type()).subtract(truck.forward().scale(out.couplerForward()));
        out.moveTo(at.x, at.y, at.z, truck.getYRot(), 0.0F);
        out.startRiding(truck, true);
        return out;
    }

    private static CarEntity truck(ServerLevel level, CarType type, String more, int color, double x, double z) {
        CarEntity out = custom(level, type, DevShowcase.with(type, more, color), x, z, 180.0F);
        out.setColor(color);
        THERE.add(out);
        return out;
    }

    /** Behind what pulls them: on a ball, up over a bed, and over a fifth wheel. */
    private static int towed(int t) {
        String[] ids = {"arrowhead", "downhill", "low_tide"};
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            at(t, mc -> server(mc, player -> {
                clear(player.serverLevel());
                boolean ball = own(id).hitch == TrailerDesign.Hitch.BALL;
                hitch(player.serverLevel(), id, truck(player.serverLevel(), CarType.PICKUP_FRAME, ball ? "tow_ball" : "tow_fifth", 0x2B3A55, 0.0, -4.0));
            }));
            at(t + 1, mc -> aim(mc, 0.0, -59.0, 0.0, 8.0, 2.6, -5.0));
            at(t + 30, mc -> shot(mc, "owntrailers_50_" + id));
            at(t + 31, mc -> aim(mc, 0.0, -59.3, -1.2, 5.0, 1.0, -0.6));
            at(t + 40, mc -> shot(mc, "owntrailers_51_" + id));
            t += 42;
        }
        return t;
    }

    /** What stands on a floor that isn't level: cars on a slope, animals, and what's in it. */
    private static int loaded(int t) {
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            clear(level);
            CustomTrailer slope = put(level, ExampleTrailers.get("downhill"), ExampleTrailers.get("downhill").build(), 0.0, 0.0, 180.0F);
            CarEntity car = custom(level, CarType.ROADSTER_FRAME, Examples.of(CarType.ROADSTER_FRAME), 0.0, 0.0, 180.0F);
            THERE.add(car);
            car.startRiding(slope, true);
            CustomTrailer low = put(level, ExampleTrailers.get("low_tide"), ExampleTrailers.get("low_tide").build(), 5.0, 1.0, 180.0F);
            for (int i = 0; i < 9; i++) {
                low.cargo().setItem(i, new ItemStack(i % 2 == 0 ? FrameTableBlockEntity.tube(FrameDesign.Metal.STEEL) : Blocks.OAK_LOG.asItem(), 64));
            }
        }));
        at(t + 1, mc -> aim(mc, 0.0, -58.9, 0.0, -5.5, 1.9, 2.0));
        at(t + 34, mc -> shot(mc, "owntrailers_52_slope"));
        at(t + 35, mc -> aim(mc, 5.0, -59.0, 0.5, 5.5, 2.4, 2.5));
        at(t + 45, mc -> shot(mc, "owntrailers_53_cargo"));
        return t + 47;
    }

    /** A blueprint of one, unrolled beside one that's half built. */
    private static int paper(int t) {
        ExampleTrailers.Example one = ExampleTrailers.get("arrowhead");
        at(t, mc -> server(mc, player -> {
            clear(player.serverLevel());
            CustomTrailer whole = put(player.serverLevel(), one, one.build(), 0.0, 0.0, 180.0F);
            Blueprint drawn = Blueprint.of(whole, "Gwen");
            Build half = one.build();
            for (PartSlot slot : one.build().slots()) {
                half = slot.kind.ordinal() % 2 == 0 ? half.without(slot) : half;
            }
            whole.setBuild(half);
            ItemStack stack = new ItemStack(ModItems.BLUEPRINT.get());
            stack.set(ModDataComponents.BLUEPRINT.get(), drawn);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.moveTo(3.0, -60.0, 0.0);
        }));
        at(t + 14, mc -> BlueprintScreen.open(InteractionHand.MAIN_HAND, null));
        at(t + 24, mc -> shot(mc, "owntrailers_54_blueprint"));
        at(t + 25, mc -> mc.setScreen(null));
        at(t + 26, mc -> server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)));
        return t + 27;
    }

    private static int guide(int t) {
        for (int i = 0; i < 5; i++) {
            int page = i * 2;
            at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/own_trailers"), page));
            at(t + 6, mc -> shot(mc, "owntrailers_60_guide_" + page));
            t += 7;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 1;
    }
}
