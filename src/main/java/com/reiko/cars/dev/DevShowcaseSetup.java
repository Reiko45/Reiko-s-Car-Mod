package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.AlignmentPayload;
import com.reiko.cars.offroad.Terrain;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.setup.Alignment;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** DEV ONLY: suspension and steering set up: {@code ./gradlew runClient -Pshowcase=setup:rack}, or cars, parts, close, drive. */
final class DevShowcaseSetup {
    private static final BlockPos RACK = new BlockPos(-2, -60, -3);

    private DevShowcaseSetup() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("cars", "close", "parts", "drive", "rack") : only) {
            t = switch (one) {
                case "cars" -> cars(t);
                case "close" -> close(t);
                case "parts" -> parts(t);
                case "drive" -> drive(t);
                case "signs" -> signs(t);
                default -> rack(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "setup_" + name));
    }

    private static CustomCar put(ServerPlayer player, String id, double x, double z, float yaw) {
        Examples.Wild each = Examples.setUp(id);
        CustomCar car = custom(player.serverLevel(), each.type(), each.build(), x, z, yaw);
        car.setColor(each.color());
        car.setOwner(player);
        return car;
    }

    // ---- the four of them ----

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.setUp();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    put(player, all.get(i).id(), 40.0 + i * 14.0, 0.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 6 + i * 32;
            at(now, mc -> {
                mc.options.fov().set(38);
                aim(mc, x, -59.35, 0.2, 3.6, 1.1, each.type().length / 2.0 + 3.6);
            });
            snap(now + 12, "car_" + each.id());
            at(now + 13, mc -> aim(mc, x, -59.5, 0.0, 0.0, 0.05, each.type().length / 2.0 + 3.6)); // (straight on: its left side's on the right)
            snap(now + 22, "front_" + each.id());
            at(now + 23, mc -> aim(mc, x, -59.5, 0.0, 0.0, 0.05, -each.type().length / 2.0 - 3.6));
            snap(now + 31, "back_" + each.id());
        }
        at(t + 7 + all.size() * 32, mc -> mc.options.fov().set(70));
        return t + 8 + all.size() * 32;
    }

    /** One corner of a bare chassis, with its spring, its shock and the arms. */
    private static int close(int t) {
        String[][] sets = {{"suspension_arms", "springs_sport", "shocks_race"}, {"suspension_struts", "springs_touring", "shocks_oil"}, {"suspension_multilink", "springs_progressive", "shocks_adjustable"},
                {"suspension_four_link", "springs_long", "shocks_bypass"}, {"suspension_stance", "springs_race", "shocks_gas"}};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < sets.length; i++) {
                    Build build = Build.EMPTY;
                    for (String id : sets[i]) {
                        for (PartSlot slot : PartSlot.of(CustomParts.get(id).kind())) {
                            build = build.with(slot, Fitted.tight(CustomParts.get(id)).withColor(CustomParts.get(id).factoryColor()));
                        }
                    }
                    build = build.with(PartSlot.SWAY_BARS, Fitted.tight(CustomParts.get("sway_bar_blade"))).with(PartSlot.STEERING, Fitted.tight(CustomParts.get(i == 4 ? "steering_four_wheel" : "steering_angle")));
                    custom(player.serverLevel(), CarType.SPORT_FRAME, build, 40.0 + i * 10.0, 30.0, 0.0F);
                }
            });
        });
        for (int i = 0; i < sets.length; i++) {
            double x = 40.0 + i * 10.0;
            at(t + 6 + i * 14, mc -> {
                mc.options.fov().set(40);
                aim(mc, x + 0.55, -59.55, 31.05, 1.3, 0.75, 1.3);
            });
            snap(t + 18 + i * 14, "close_" + sets[i][0]);
        }
        at(t + 19 + sets.length * 14, mc -> mc.options.fov().set(70));
        return t + 20 + sets.length * 14;
    }

    /** The new parts on the ground, in rows. */
    private static int parts(int t) {
        String[][] rows = {{"springs_soft", "springs_touring", "springs_sport", "springs_race", "springs_progressive", "springs_long", "springs_load"},
                {"shocks_oil", "shocks_gas", "shocks_adjustable", "shocks_race", "shocks_bypass", "sway_bar_blade", "steering_ratio"}};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int row = 0; row < rows.length; row++) {
                    for (int i = 0; i < rows[row].length; i++) {
                        BlockPos back = new BlockPos(40 + i, -60 + rows.length - 1 - row, 60);
                        level.setBlock(back, net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
                        var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, back.south(), Direction.SOUTH);
                        frame.setItem(new ItemStack(ModItems.customPart(CustomParts.get(rows[row][i]))), false);
                        frame.setInvisible(true);
                        level.addFreshEntity(frame);
                    }
                }
            });
        });
        at(t + 4, mc -> aim(mc, 43.5, -59.0, 61.0, 0.0, 0.0, 2.9));
        snap(t + 20, "parts");
        return t + 22;
    }

    /** Only wheels, set as far out as they go, from in front and from above: leaning in together at their tops, and pointing apart in front and together behind. */
    private static int signs(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                Build build = Build.EMPTY;
                for (String id : new String[] {"suspension_stance", "springs_sport", "shocks_gas", "rim_steel", "tire_sport"}) {
                    for (PartSlot slot : PartSlot.of(CustomParts.get(id).kind())) {
                        build = build.with(slot, Fitted.tight(CustomParts.get(id)));
                    }
                }
                build = build.with(PartSlot.FRONT_SUSPENSION, build.get(PartSlot.FRONT_SUSPENSION).withAlign(new Alignment(-120, -120, -40, -40, 0, 0, 0, 0, 0)))
                        .with(PartSlot.REAR_SUSPENSION, build.get(PartSlot.REAR_SUSPENSION).withAlign(new Alignment(-120, 0, 40, 40, 0, 0, 0, 0, 0)));
                custom(player.serverLevel(), CarType.SPORT_FRAME, build, 20.0, 30.0, 0.0F);
            });
        });
        at(t + 6, mc -> {
            mc.options.fov().set(40);
            aim(mc, 20.0, -59.5, 30.0, 0.0, 0.1, 4.6);
        });
        snap(t + 18, "signs_front");
        at(t + 19, mc -> aim(mc, 20.0, -59.5, 30.0, 0.0, 0.1, -4.6));
        snap(t + 30, "signs_back");
        at(t + 31, mc -> aim(mc, 20.0, -59.5, 30.0, 0.0, 5.5, -0.05));
        snap(t + 42, "signs_top");
        at(t + 43, mc -> mc.options.fov().set(70));
        return t + 44;
    }

    /** Round a corner on soft springs, and round it on hard ones, seen by somebody who's standing there. */
    private static int drive(int t) {
        String[] springs = {"springs_soft", "springs_race"};
        for (int i = 0; i < springs.length; i++) {
            int now = t + i * 76;
            String id = springs[i];
            CustomCar[] mine = new CustomCar[1];
            at(now, mc -> server(mc, player -> {
                Build build = Examples.of(CarType.MIDSIZE_FRAME);
                for (String part : new String[] {"suspension_arms", id, "shocks_oil"}) {
                    for (PartSlot slot : PartSlot.of(CustomParts.get(part).kind())) {
                        build = build.with(slot, Fitted.tight(CustomParts.get(part)));
                    }
                }
                mine[0] = custom(player.serverLevel(), CarType.MIDSIZE_FRAME, build, 0.5, 80.0, 0.0F);
                mine[0].setOwner(player);
                player.startRiding(mine[0], true);
            }));
            at(now + 8, mc -> {
                mc.options.hideGui = true;
                mc.options.keyUp.setDown(true);
            });
            at(now + 36, mc -> mc.options.keyRight.setDown(true));
            for (int k = 37; k < 68; k++) { // (a camera that keeps in front of it, level)
                at(now + k, mc -> {
                    if (!(mc.player.getVehicle() instanceof CustomCar car)) {
                        return;
                    }
                    net.minecraft.world.entity.Entity eye = mc.getCameraEntity() instanceof net.minecraft.world.entity.Marker marker ? marker : net.minecraft.world.entity.EntityType.MARKER.create(mc.level);
                    Vec3 ahead = Vec3.directionFromRotation(0.0F, car.getYRot()).scale(6.0);
                    Vec3 from = car.position().add(ahead).add(0.0, 0.8, 0.0);
                    eye.moveTo(from.x, from.y, from.z, car.getYRot() + 180.0F, 1.0F);
                    eye.setOldPosAndRot();
                    mc.setCameraEntity(eye);
                });
            }
            at(now + 37, mc -> mc.options.fov().set(40));
            snap(now + 54, "lean_" + id);
            at(now + 55, mc -> {
                mc.options.keyRight.setDown(false);
                mc.options.keyUp.setDown(false);
                mc.options.keyDown.setDown(true);
            });
            at(now + 69, mc -> {
                mc.options.keyDown.setDown(false);
                mc.setCameraEntity(mc.player);
                mc.options.fov().set(70);
                server(mc, player -> {
                    player.stopRiding();
                    mine[0].discard();
                });
            });
        }
        return t + 154;
    }

    // ---- the rack ----

    private static void turn(int time, int action, int value) {
        at(time, mc -> PacketDistributor.sendToServer(new AlignmentPayload(action, value)));
    }

    private static int rack(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.setGameMode(GameType.CREATIVE);
                CustomCar car = put(player, "canyon_carver", 1.0, 0.0, 180.0F);
                for (int wheel = 0; wheel < 2; wheel++) {
                    level.setBlock(BlockPos.containing(Terrain.at(car, Terrain.foot(car, wheel)).add(0.0, 0.2, 0.0)), ModBlocks.TURN_PLATE.get().defaultBlockState(), 3);
                }
                var state = ModBlocks.ALIGNMENT_RACK.get().defaultBlockState().setValue(com.reiko.cars.setup.AlignmentRackBlock.FACING, Direction.SOUTH);
                level.setBlock(RACK, state, 3);
                ModBlocks.ALIGNMENT_RACK.get().setPlacedBy(level, RACK, state, player, new ItemStack(ModBlocks.ALIGNMENT_RACK.get()));
            });
        });
        at(t + 6, mc -> aim(mc, -0.4, -59.4, -1.6, -1.8, 1.1, 3.9));
        snap(t + 24, "rack");
        at(t + 25, mc -> aim(mc, -1.5, -58.9, -2.5, 0.5, 0.2, 1.4));
        snap(t + 36, "rack_close");
        at(t + 37, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> player.serverLevel().getBlockState(RACK).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(RACK), Direction.SOUTH, RACK, false)));
        });
        at(t + 40, mc -> DevShowcase.hover(mc, 1.0, 1.0));
        snap(t + 48, "screen_canyon");
        turn(t + 49, Alignment.What.CAMBER_LEFT.ordinal() + AlignmentPayload.BOTH, -45);
        turn(t + 50, Alignment.What.TOE_LEFT.ordinal() + AlignmentPayload.BOTH, -20);
        turn(t + 51, Alignment.What.TOE_LEFT.ordinal() + AlignmentPayload.REAR, 25);
        snap(t + 60, "screen_odd");
        at(t + 61, mc -> server(mc, player -> {
            CustomCar car = player.serverLevel().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(8.0)).getFirst();
            com.reiko.cars.setup.Knocks.landed(car, 8.0);
        }));
        at(t + 62, mc -> DevShowcase.hover(mc, 1.0, 1.0));
        snap(t + 72, "screen_knocked");
        at(t + 73, mc -> {
            mc.player.closeContainer(); // (so that the server sends what's put in this player's hand)
            mc.options.hideGui = true;
            aim(mc, 1.0, -59.6, -1.2, 0.0, 0.35, -3.0);
        });
        snap(t + 84, "rack_knocked");
        at(t + 85, mc -> {
            mc.options.hideGui = false;
            DevShowcase.showHand = true;
            server(mc, player -> {
                CustomCar car = player.serverLevel().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(8.0)).getFirst();
                car.tireHeat().warm(car, 55.0);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TIRE_PYROMETER.get()));
            });
        });
        at(t + 86, mc -> aim(mc, 1.9, -59.7, -1.1, 1.7, 0.9, -0.8));
        at(t + 104, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        at(t + 106, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        at(t + 124, mc -> shot(mc, "setup_pyrometer"));
        at(t + 125, mc -> DevShowcase.showHand = false);
        return t + 128;
    }
}
