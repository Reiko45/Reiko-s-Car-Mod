package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.key.KeyScreen;
import com.reiko.cars.client.key.ValetScreen;
import com.reiko.cars.client.security.FobScreen;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.gametest.SteadyHand;
import com.reiko.cars.key.Cutting;
import com.reiko.cars.key.FobButton;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.KeyMenu;
import com.reiko.cars.key.KeyPreset;
import com.reiko.cars.key.KeyThing;
import com.reiko.cars.key.Limits;
import com.reiko.cars.key.Teeth;
import com.reiko.cars.key.Valet;
import com.reiko.cars.keyrack.KeyRackBlock;
import com.reiko.cars.keyrack.KeyRackBlockEntity;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.security.Fob;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: keys people cut and fobs they draw themselves: {@code ./gradlew runClient -Pshowcase=ownkeys:bench}, or screen, make, slots, hand, rack, fobs, valet, drive, ignition, wheels. */
final class KeysShowcase {
    private static final BlockPos BENCH = new BlockPos(0, -60, 0);
    private static final BlockPos RACK = new BlockPos(20, -58, 0);
    private static CustomCar mine;

    private KeysShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(BENCH, ModBlocks.KEY_BENCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
                mine = custom(player.serverLevel(), CarType.ROADSTER_FRAME, Examples.of(CarType.ROADSTER_FRAME), 6.5, 6.0, 30.0F);
                mine.setOwner(player);
                mine.setLockCode(Teeth.lock(Teeth.of(3, 6, 2, 5, 7, 1, 4)));
                CustomCar other = custom(player.serverLevel(), CarType.PICKUP_FRAME, Examples.of(CarType.PICKUP_FRAME), -8.0, 6.0, -30.0F);
                other.setOwner(player);
            });
        });
        int t = 26;
        for (String one : only.isEmpty() ? List.of("bench", "screen", "make", "slots", "hand", "rack", "fobs", "valet", "drive", "ignition") : only) {
            t = switch (one) {
                case "bench" -> bench(t);
                case "screen" -> screen(t);
                case "make" -> make(t);
                case "slots" -> slots(t);
                case "hand" -> hand(t);
                case "rack" -> rack(t);
                case "fobs" -> fobs(t);
                case "valet" -> valet(t);
                case "ignition" -> ignition(t);
                case "wheels" -> wheels(t);
                default -> drive(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "ownkeys_" + name));
    }

    /** A key to {@link #mine}, made as well as anybody could. */
    static ItemStack key(CustomCar car, KeyDesign design) {
        int teeth = Teeth.of(car.lockCode());
        return KeyMenu.key(car, new KeyMenu.Job(design, car.getUUID(), teeth, car.lockCode() == 0L, true, Optional.empty()), new Craft(Workmanship.MASTERPIECE, "Reiko", "Reiko's Garage"), Cutting.profile(teeth), null);
    }

    static ItemStack valetKey(CustomCar car, KeyDesign design, String label, Limits limits) {
        int teeth = Teeth.of(car.lockCode());
        return KeyMenu.key(car, new KeyMenu.Job(design, car.getUUID(), teeth, false, true, Optional.of(new Valet(0L, label, limits, GlobalPos.of(car.level().dimension(), car.blockPosition()), -1L))),
                new Craft(Workmanship.GOOD, "Reiko", ""), Cutting.profile(teeth), null);
    }

    private static int bench(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.1, 0.5, 0.9, 0.8, 1.9);
        });
        snap(t + 12, "bench");
        at(t + 13, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, true), 3)));
        snap(t + 20, "bench_lit");
        at(t + 21, mc -> server(mc, player -> player.serverLevel().setBlock(BENCH, player.serverLevel().getBlockState(BENCH).setValue(BlockStateProperties.LIT, false), 3)));
        return t + 22;
    }

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.3, 0.6, 0.3, 0.9, 1.8);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(BENCH).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(BENCH), Direction.SOUTH, BENCH, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static void on(int time, Consumer<KeyScreen> what) {
        at(time, mc -> {
            if (mc.screen instanceof KeyScreen screen) {
                what.accept(screen);
            }
        });
    }

    private static int first(KeyDesign design, KeyThing.Kind kind) {
        for (int i = 0; i < design.things.size(); i++) {
            if (design.things.get(i).kind() == kind) {
                return i;
            }
        }
        return -1;
    }

    /** Every page of it. */
    private static int screen(int t) {
        open(t);
        snap(t + 14, "screen_0car");
        on(t + 15, screen -> screen.teeth(Teeth.of(5, 2, 7, 3, 1, 6, 4)));
        snap(t + 20, "screen_0teeth");
        on(t + 21, screen -> {
            screen.take(KeyPreset.GRAND_TOURER.design);
            screen.show(KeyScreen.FOB);
        });
        snap(t + 26, "screen_1fob");
        on(t + 27, screen -> screen.pick(first(screen.design(), KeyThing.Kind.BUTTON)));
        snap(t + 32, "screen_1picked");
        on(t + 33, screen -> {
            screen.take(KeyPreset.ROYAL.design);
            screen.show(KeyScreen.LOOK);
        });
        snap(t + 38, "screen_2look");
        on(t + 39, screen -> {
            screen.take(KeyPreset.VALET.design);
            screen.show(KeyScreen.LIMITS);
        });
        snap(t + 44, "screen_3full");
        on(t + 45, screen -> screen.valet(true, "Dana", Limits.ERRAND));
        snap(t + 50, "screen_3limits");
        at(t + 51, mc -> mc.player.closeContainer());
        return t + 54;
    }

    /** Cut by a hand that goes a bit too deep once, brushed, and looked at. */
    private static int make(int t) {
        open(t);
        on(t + 12, screen -> {
            screen.take(KeyPreset.SPORT.design);
            screen.valet(false, "", Limits.PARKING);
            screen.start();
        });
        boolean[] taken = new boolean[4];
        for (int i = 14; i < 560; i++) {
            on(t + i, screen -> {
                Cutting cutting = screen.cutting();
                if (screen.isDone() || cutting.ticks() == 0 && taken[3]) {
                    return;
                }
                float[] next = SteadyHand.next(cutting, 0.0F);
                if (next[1] >= Cutting.BRUSH && !cutting.isBrushing()) {
                    if (!taken[1]) {
                        taken[1] = true;
                        shot(Minecraft.getInstance(), "ownkeys_make_2cut");
                    }
                    screen.brush();
                }
                screen.hand(next[0], next[1] == Cutting.DOWN || next[1] == Cutting.BRUSHING);
                if (cutting.isBiting() && cutting.at() > 50.0F && cutting.down() > 6.0F && !taken[0]) {
                    taken[0] = true;
                    shot(Minecraft.getInstance(), "ownkeys_make_1cutting");
                }
                if (cutting.isBrushing() && cutting.clean() > 0.5F && !taken[2]) {
                    taken[2] = true;
                    shot(Minecraft.getInstance(), "ownkeys_make_3brush");
                }
                if (cutting.isBrushing() && cutting.clean() > 0.97F && !taken[3]) {
                    taken[3] = true;
                    screen.finish();
                }
            });
        }
        snap(t + 580, "make_4done");
        at(t + 581, mc -> mc.player.closeContainer());
        return t + 584;
    }

    /** In the inventory. */
    private static int slots(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                KeyPreset[] all = KeyPreset.values();
                for (int i = 0; i < all.length; i++) {
                    player.getInventory().setItem(i < 9 ? i : i + 9, key(mine, all[i].design));
                }
                player.getInventory().setItem(23, com.reiko.cars.key.CarKeys.keyFor(mine));
                player.getInventory().setItem(25, new ItemStack(ModBlocks.KEY_BENCH.get()));
            });
        });
        at(t + 4, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        snap(t + 16, "slots");
        at(t + 17, mc -> {
            mc.setScreen(null);
            server(mc, player -> player.getInventory().clearContent());
        });
        return t + 19;
    }

    /** In somebody's hand, seen by them and from in front. */
    private static int hand(int t) {
        KeyPreset[] some = {KeyPreset.DAILY, KeyPreset.GRAND_TOURER, KeyPreset.SWEETHEART};
        for (KeyPreset each : some) {
            at(t, mc -> {
                mc.options.hideGui = false;
                DevShowcase.showHand = true;
                aim(mc, 6.5, -59.4, 6.0, 0.5, 1.6, -5.0);
                server(mc, player -> player.getInventory().setItem(0, key(mine, each.design)));
            });
            snap(t + 22, "hand_" + each.name().toLowerCase(Locale.ROOT));
            t += 23;
        }
        at(t, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            mc.player.setXRot(4.0F);
        });
        snap(t + 14, "hand_front");
        at(t + 15, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            DevShowcase.showHand = false;
            server(mc, player -> player.getInventory().clearContent());
        });
        return t + 17;
    }

    /** On a key rack. */
    private static int rack(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.serverLevel().setBlock(RACK.north(), net.minecraft.world.level.block.Blocks.WHITE_TERRACOTTA.defaultBlockState(), 3);
                player.serverLevel().setBlock(RACK, ModBlocks.KEY_RACK.get().defaultBlockState().setValue(KeyRackBlock.FACING, Direction.SOUTH), 3);
                KeyRackBlockEntity rack = (KeyRackBlockEntity) player.serverLevel().getBlockEntity(RACK);
                rack.setOwner(player);
                KeyPreset[] all = KeyPreset.values();
                for (int i = 0; i < KeyRackBlockEntity.HOOKS; i++) {
                    rack.hang(player, i == 3 ? com.reiko.cars.key.CarKeys.keyFor(mine) : key(mine, all[i % all.length].design), i);
                }
            });
        });
        at(t + 2, mc -> aim(mc, 20.5, -57.5, 0.2, 0.25, 0.1, 1.15));
        snap(t + 24, "rack");
        return t + 26;
    }

    private static void hold(ServerPlayer player, ItemStack key) {
        player.getInventory().clearContent();
        player.getInventory().selected = 0;
        player.setItemInHand(InteractionHand.MAIN_HAND, key);
    }

    /** The screens of some keys' buttons. */
    private static int fobs(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            aim(mc, 6.5, -59.4, 6.0, 0.5, 1.6, -7.0);
        });
        for (KeyPreset each : new KeyPreset[] {KeyPreset.DAILY, KeyPreset.GRAND_TOURER, KeyPreset.SPORT, KeyPreset.MIDNIGHT}) {
            at(t + 2, mc -> {
                mc.setScreen(null);
                server(mc, player -> hold(player, key(mine, each.design)));
            });
            at(t + 6, mc -> server(mc, player -> Fob.open(player, InteractionHand.MAIN_HAND)));
            at(t + 14, mc -> {
                if (mc.screen instanceof FobScreen screen) {
                    screen.push(FobButton.LOCK);
                }
            });
            snap(t + 17, "fob_" + each.name().toLowerCase(Locale.ROOT));
            t += 18;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }

    /** A valet key's buttons and limits; and its owner, looking after two of them. */
    private static int valet(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            aim(mc, 6.5, -59.4, 6.0, 0.5, 1.6, -7.0);
            server(mc, player -> hold(player, valetKey(mine, KeyPreset.VALET.design, "Dana", Limits.ERRAND)));
        });
        at(t + 4, mc -> server(mc, player -> Fob.open(player, InteractionHand.MAIN_HAND)));
        snap(t + 14, "valet_fob");
        at(t + 15, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                valetKey(mine, KeyPreset.VALET.design, "Learner", Limits.LEARNER.withOnly("Sam"));
                hold(player, key(mine, KeyPreset.DAILY.design));
            });
        });
        at(t + 18, mc -> server(mc, player -> Fob.open(player, InteractionHand.MAIN_HAND)));
        at(t + 24, mc -> {
            if (mc.screen instanceof FobScreen screen) {
                mc.setScreen(new ValetScreen(screen));
            }
        });
        at(t + 30, mc -> DevShowcase.hover(mc, 1.0, 1.0));
        snap(t + 36, "valet_list");
        at(t + 37, mc -> mc.setScreen(null));
        return t + 39;
    }

    /** The same, next to steering wheels of somebody's own: from where the driver sits, and nearer. */
    private static int wheels(int t) {
        KeyPreset[] presets = {KeyPreset.OLD_TIMER, KeyPreset.SPORT, KeyPreset.SWEETHEART};
        List<Examples.Wild> held = Examples.held();
        int fov = Minecraft.getInstance().options.fov().get();
        for (int i = 0; i < held.size(); i++) {
            Examples.Wild each = held.get(i);
            KeyPreset preset = presets[i % presets.length];
            CustomCar[] its = new CustomCar[1];
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(70);
                server(mc, player -> {
                    player.stopRiding();
                    its[0] = custom(player.serverLevel(), each.type(), each.build(), 0.5, 60.0, 0.0F);
                    its[0].setColor(each.color());
                    its[0].setOwner(player);
                    its[0].setLockCode(Teeth.lock(Teeth.of(3, 6, 2, 5, 7, 1, 4)));
                    hold(player, key(its[0], preset.design));
                    player.startRiding(its[0], true);
                });
            });
            at(t + 14, mc -> {
                mc.player.setYRot(0.0F);
                mc.player.setXRot(34.0F);
            });
            snap(t + 24, "wheels_" + each.id());
            at(t + 25, mc -> {
                mc.options.fov().set(40);
                mc.player.setYRot(13.0F);
                mc.player.setXRot(57.0F);
            });
            snap(t + 32, "wheels_" + each.id() + "_near");
            at(t + 33, mc -> server(mc, player -> {
                player.stopRiding();
                its[0].discard();
            }));
            t += 36;
        }
        at(t, mc -> mc.options.fov().set(fov));
        return t + 2;
    }

    /** At the wheel, looking down at what's in the ignition. */
    private static int ignition(int t) {
        KeyPreset[] presets = {KeyPreset.SWEETHEART, KeyPreset.GRAND_TOURER, KeyPreset.SPORT};
        int fov = Minecraft.getInstance().options.fov().get();
        for (KeyPreset preset : presets) {
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(40);
                server(mc, player -> {
                    player.stopRiding();
                    mine.moveTo(0.5, -60.0, 60.0, 0.0F, 0.0F);
                    hold(player, key(mine, preset.design));
                    player.startRiding(mine, true);
                });
            });
            at(t + 14, mc -> {
                mc.player.setYRot(mine.getYRot() + 13.0F);
                mc.player.setXRot(57.0F);
            });
            snap(t + 24, "ignition_" + preset.name().toLowerCase(java.util.Locale.ROOT));
            t += 28;
        }
        at(t, mc -> {
            mc.options.fov().set(fov);
            mc.player.setXRot(0.0F);
            server(mc, ServerPlayer::stopRiding);
        });
        return t + 3;
    }

    /** Driving on a valet key, with what it says about that. */
    private static int drive(int t) {
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                mine.moveTo(0.5, -60.0, 60.0, 0.0F, 0.0F);
                hold(player, valetKey(mine, KeyPreset.VALET.design, "Dana", Limits.PARKING));
                player.startRiding(mine, true);
            });
        });
        at(t + 10, mc -> mc.options.keyUp.setDown(true));
        snap(t + 80, "drive");
        at(t + 82, mc -> {
            mc.options.keyUp.setDown(false);
            server(mc, ServerPlayer::stopRiding);
        });
        return t + 85;
    }
}
