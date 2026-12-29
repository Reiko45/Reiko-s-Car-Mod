package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

/** The insides of custom cars: ./gradlew runClient -Pshowcase=interior (or interior:seats, gauges, shifters, charms, cages, drive, hands, machine, cabins, rigs, odd, poses). */
final class DevShowcaseInterior {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final double GAP = 5.0;

    private DevShowcaseInterior() {
    }

    /** One of the examples with {@code parts} on it, without any whose name follows a minus, and covered in {@code cover}. */
    private static Build with(CarType type, @Nullable Upholstery cover, String... parts) {
        Build build = Examples.of(type);
        for (String id : parts) {
            if (id.startsWith("-")) {
                build = build.without(PartSlot.valueOf(id.substring(1).toUpperCase(java.util.Locale.ROOT)));
                continue;
            }
            int hash = id.indexOf('#');
            CustomPart part = CustomParts.get(hash < 0 ? id : id.substring(0, hash));
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (FrameKind.of(type).has(slot)) {
                    build = build.with(slot, Fitted.tight(part).withColor(hash >= 0 ? Integer.parseInt(id.substring(hash + 1), 16) : Build.isOwnColor(slot, false) ? part.factoryColor() : Examples.color(type)));
                }
            }
        }
        if (cover != null) {
            for (PartSlot slot : List.copyOf(build.slots())) {
                build = build.with(slot, build.get(slot).withCover(cover));
            }
        }
        return build;
    }

    private static double x(int i, int count) {
        return (i - (count - 1) / 2.0) * GAP;
    }

    private static int row(int t, long time, CarType type, Build... builds) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(time);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -28; x <= 28; x++) {
                    for (int z = -8; z <= 8; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < builds.length; i++) {
                    CARS.add(custom(level, type, builds[i], x(i, builds.length), 0.5, 180.0F));
                }
            });
        });
        return t + 1;
    }

    /** A look at each car in the row from (dx, dy, dz) blocks off (tx, ty, tz), measured from it. */
    private static int round(int t, String name, int count, double tx, double ty, double tz, double dx, double dy, double dz) {
        for (int i = 0; i < count; i++) {
            int n = i;
            at(t + i * 6, mc -> aim(mc, x(n, count) + tx, -60.0 + ty, 0.5 + tz, dx, dy, dz));
            at(t + i * 6 + 5, mc -> shot(mc, "interior_" + name + "_" + (char) ('a' + n)));
        }
        return t + count * 6;
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1) : "";
        List<String> scenes = only.isEmpty() ? List.of("seats", "gauges", "shifters", "charms", "cages", "drive", "hands", "machine", "cabins", "odd", "poses") : List.of(only.split(","));
        int t = 20;
        for (String scene : scenes) {
            t = switch (scene) {
                case "seats" -> seats(t);
                case "gauges" -> gauges(t);
                case "shifters" -> shifters(t);
                case "charms" -> charms(t);
                case "cages" -> cages(t);
                case "drive" -> drive(t);
                case "hands" -> hands(t);
                case "machine" -> machine(t);
                case "cabins" -> cabins(t, CarType.SPORT_FRAME, CarType.HOT_ROD_FRAME, CarType.CRUISER_FRAME, CarType.MIDSIZE_FRAME, CarType.BUGGY_FRAME, CarType.LIMO_FRAME);
                case "rigs" -> cabins(t, CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME, CarType.CABOVER_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME);
                case "odd" -> odd(t);
                case "poses" -> poses(t);
                default -> t;
            };
        }
        at(t + 2, Minecraft::stop);
    }

    private static final String[] SEATS = {"seat_cloth", "seat_leather", "seat_race", "seat_tuck", "seat_crate", "seat_sport", "seat_rally", "seat_lowback", "seat_bomber", "seat_captain"};

    /** Every seat, each in one of the sample covers, in an open car. */
    private static int seats(int t) {
        Build[] builds = new Build[SEATS.length];
        for (int i = 0; i < SEATS.length; i++) {
            builds[i] = with(CarType.MIDSIZE_FRAME, i == 0 || i == 4 ? null : Upholstery.SAMPLES.get(i % Upholstery.SAMPLES.size()), SEATS[i], "windshield_clear", "-roof", "-roof_extra", "-spoiler", "cage_half", "-charm");
        }
        t = row(t, 5000, CarType.MIDSIZE_FRAME, builds);
        return round(t + 24, "seats", SEATS.length, 0.0, 0.75, 0.2, -1.5, 1.3, -1.35);
    }

    /** Every set of gauges, from the driver's seat with the engine running, on the plainest dashboard. */
    private static int gauges(int t) {
        String[] sets = {"gauges_triple", "gauges_tach", "gauges_under", "gauges_led", "gauges_nixie", "gauges_brass", "gauges_pillar"};
        String[] dashes = {"dash_basic", "dash_race", "dash_basic", "dash_digital", "dash_wood", "dash_wood", "dash_race"};
        Build[] builds = new Build[sets.length];
        for (int i = 0; i < sets.length; i++) {
            builds[i] = with(CarType.MIDSIZE_FRAME, null, sets[i], dashes[i], "windshield_clear", "-roof", "-roof_extra", "-charm");
        }
        t = row(t, 5000, CarType.MIDSIZE_FRAME, builds);
        for (int i = 0; i < sets.length; i++) {
            int n = i;
            int now = t + 10 + i * 32;
            at(now, mc -> {
                mc.options.fov().set(70);
                server(mc, player -> player.startRiding(CARS.get(n), true));
            });
            at(now + 3, mc -> DevShowcase.turnHead(mc, 184.0F, 14.0F));
            at(now + 24, mc -> {
                shot(mc, "interior_gauges_" + (char) ('a' + n));
                mc.options.fov().set(34);
                DevShowcase.turnHead(mc, 190.0F, 20.0F);
            });
            at(now + 27, mc -> shot(mc, "interior_gauges_near_" + (char) ('a' + n)));
            at(now + 28, mc -> {
                mc.options.fov().set(70);
                server(mc, player -> player.stopRiding());
            });
        }
        return t + 12 + sets.length * 32;
    }

    private static int shifters(int t) {
        String[] sticks = {"shifter_lever", "shifter_eight", "shifter_pistol", "shifter_gated", "shifter_skull", "shifter_column", "shifter_truck", "shifter_short", "shifter_sword"};
        Build[] builds = new Build[sticks.length];
        for (int i = 0; i < sticks.length; i++) {
            builds[i] = with(CarType.MIDSIZE_FRAME, null, sticks[i], "-roof", "-roof_extra", "-charm");
        }
        t = row(t, 5000, CarType.MIDSIZE_FRAME, builds);
        return round(t + 24, "shifters", sticks.length, 0.0, 0.65, -0.25, 0.35, 0.75, 0.6);
    }

    private static int charms(int t) {
        String[] things = {"charm_dice", "charm_spruce", "charm_catcher", "charm_disco", "charm_skull", "charm_lantern", "charm_creeper", "charm_bee", "charm_horseshoe", "charm_beads", "charm_pearl", "charm_axolotl"};
        Build[] builds = new Build[things.length];
        for (int i = 0; i < things.length; i++) {
            builds[i] = with(CarType.MIDSIZE_FRAME, null, things[i], "windshield_clear", "-roof", "-roof_extra", "cage_bar");
        }
        t = row(t, 5000, CarType.MIDSIZE_FRAME, builds);
        return round(t + 24, "charms", things.length, 0.0, 1.2, -0.55, -0.35, 0.2, 0.9);
    }

    private static int cages(int t) {
        String[] cages = {"cage_bar", "cage_half", "cage_full", "cage_rally#F08A24", "cage_show#C7A24A"};
        Build[] builds = new Build[cages.length];
        for (int i = 0; i < cages.length; i++) {
            builds[i] = with(CarType.MIDSIZE_FRAME, null, cages[i], "-roof", "-roof_extra", "-door_fl", "-door_fr", "-door_rl", "-door_rr", "seat_race");
        }
        t = row(t, 5000, CarType.MIDSIZE_FRAME, builds);
        return round(t + 24, "cages", cages.length, 0.0, 0.8, 0.0, -2.0, 1.1, -1.9);
    }

    /** What's inside a few whole cars, for whoever's sitting in one. */
    private static int cabins(int t, CarType... types) {
        for (CarType type : types) {
            String name = "interior_cabin_" + type.id();
            t = row(t, 5000, type, Examples.of(type));
            at(t + 4, mc -> server(mc, player -> {
                player.startRiding(CARS.getFirst(), true);
            }));
            at(t + 6, mc -> DevShowcase.turnHead(mc, 184.0F, 14.0F));
            at(t + 30, mc -> shot(mc, name + "_driver"));
            at(t + 31, mc -> DevShowcase.turnHead(mc, 215.0F, 40.0F));
            at(t + 36, mc -> shot(mc, name + "_shifter"));
            at(t + 37, mc -> server(mc, player -> player.stopRiding()));
            t += 42;
        }
        return t;
    }

    private static Build cut(Build build, int chop, int stretch) {
        return build.withWork(new Metalwork(new Metalwork.Form(chop, chop, stretch, Metalwork.Half.WHOLE, null), 0L, 0L));
    }

    /** Cars whose insides had to be moved about: chopped, stretched, and too low to sit up in. */
    private static int odd(int t) {
        String[] parts = {"windshield_clear", "charm_dice", "gauges_pillar", "shifter_eight", "cage_bar", "seat_rally"};
        CarType[] types = {CarType.CRUISER_FRAME, CarType.CRUISER_FRAME, CarType.SPORT_FRAME, CarType.MICRO_FRAME};
        Build[] builds = {with(types[0], Upholstery.SAMPLES.get(5), parts), cut(with(types[1], Upholstery.SAMPLES.get(5), parts), 6, 9), with(types[2], Upholstery.SAMPLES.get(4), parts), with(types[3], Upholstery.SAMPLES.get(7), parts)};
        for (int i = 0; i < types.length; i++) {
            String name = "interior_odd_" + (char) ('a' + i);
            t = row(t, 5000, types[i], builds[i]);
            at(t, mc -> aim(mc, -0.1, -58.95, -0.5, 0.25, 0.1, 1.0));
            at(t + 22, mc -> shot(mc, name + "_in"));
            at(t + 23, mc -> aim(mc, 0.0, -59.2, 0.0, -3.0, 0.9, -2.6));
            at(t + 28, mc -> shot(mc, name + "_out"));
            t += 30;
        }
        return t;
    }

    /** Close by, for the Car Manual. */
    private static int poses(int t) {
        CarType type = CarType.CRUISER_FRAME;
        String[] open = {"-roof", "-roof_extra", "windshield_clear", "-spoiler"};
        Upholstery[] covers = {new Upholstery(Fabric.LEATHER, Stitch.BISCUITS, 0x8A4E26, 0xC98A4B, 0xF2E2BE), new Upholstery(Fabric.VELVET, Stitch.BUTTONS, 0x7A1430, 0x7A1430, 0xD8AE4E),
                new Upholstery(Fabric.FLAKE, Stitch.PLEATS, 0x1D5FA8, 0xDCE4EC, 0xF2F4F6)};
        String[] seats = {"seat_tuck", "seat_captain", "seat_lowback"};
        String[] hung = {"charm_dice", "charm_pearl", "charm_axolotl"};
        int[] colors = {0xE8E2D0, 0x17191D, 0xC4252B};
        Build[] builds = new Build[3];
        for (int i = 0; i < 3; i++) {
            builds[i] = with(type, null, open);
            builds[i] = builds[i].painted(colors[i]);
            for (String id : List.of(seats[i], hung[i], i == 0 ? "gauges_brass" : i == 1 ? "gauges_nixie" : "gauges_triple", i == 0 ? "shifter_column" : i == 1 ? "shifter_skull" : "shifter_eight")) {
                CustomPart part = CustomParts.get(id);
                PartSlot slot = PartSlot.of(part.kind()).getFirst();
                builds[i] = builds[i].with(slot, Fitted.tight(part).withColor(part.factoryColor()));
            }
            for (PartSlot slot : List.copyOf(builds[i].slots())) {
                builds[i] = builds[i].with(slot, builds[i].get(slot).withCover(covers[i]));
            }
        }
        t = row(t, 2500, type, builds);
        at(t + 1, mc -> server(mc, player -> {
            for (int i = 0; i < 3; i++) {
                CARS.get(i).setColor(colors[i]);
                CARS.get(i).moveTo((i - 1) * 3.4, -60.0, 0.5, 180.0F, 0.0F);
            }
        }));
        at(t + 4, mc -> aim(mc, -0.2, -59.3, 0.5, 0.0, 4.6, -4.4));
        at(t + 26, mc -> shot(mc, "interior_pose_1_three"));
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 27 + i * 14, mc -> aim(mc, (n - 1) * 3.4 - 0.05, -59.25, 0.2, 1.05, 1.15, 1.0));
            at(t + 33 + i * 14, mc -> shot(mc, "interior_pose_2_front_" + n));
            at(t + 34 + i * 14, mc -> aim(mc, (n - 1) * 3.4, -59.35, 0.75, -0.9, 1.5, -1.5));
            at(t + 40 + i * 14, mc -> shot(mc, "interior_pose_3_seats_" + n));
        }
        return t + 72;
    }

    /** At the wheel: pulling away, through the gears, round a bend and stopping. */
    private static int drive(int t) {
        CarType type = CarType.MIDSIZE_FRAME;
        t = row(t, 5000, type, with(type, Upholstery.SAMPLES.get(1), "seat_sport", "shifter_eight", "gauges_nixie", "charm_dice", "windshield_clear", "-roof", "-roof_extra", "cage_bar"));
        at(t, mc -> server(mc, player -> {
            for (int z = 0; z < 300; z++) {
                for (int x = -8; x <= 40; x++) {
                    if (x >= -3 && x <= 3 || z > 180) {
                        player.serverLevel().setBlockAndUpdate(new BlockPos(x, -61, z), ModBlocks.ASPHALT.get().defaultBlockState());
                    }
                }
            }
            CARS.getFirst().moveTo(0.5, -60.0, 4.5, 0.0F, 0.0F);
        }));
        at(t + 10, mc -> server(mc, player -> player.startRiding(CARS.getFirst(), true)));
        at(t + 14, mc -> DevShowcase.turnHead(mc, 8.0F, 16.0F));
        at(t + 30, mc -> {
            shot(mc, "interior_drive_00");
            mc.options.keyUp.setDown(true);
        });
        for (int i = 1; i <= 24; i++) {
            int n = i;
            at(t + 30 + i * 4, mc -> shot(mc, String.format("interior_drive_%02d", n)));
        }
        at(t + 128, mc -> mc.options.keyLeft.setDown(true));
        at(t + 136, mc -> shot(mc, "interior_drive_25_left"));
        at(t + 138, mc -> {
            mc.options.keyLeft.setDown(false);
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(true);
        });
        for (int i = 0; i < 4; i++) {
            int n = i;
            at(t + 141 + i * 3, mc -> shot(mc, "interior_drive_26_stopping_" + n));
        }
        at(t + 200, mc -> {
            mc.options.keyJump.setDown(false);
            server(mc, player -> player.stopRiding());
        });
        return t + 206;
    }

    /** A roll of upholstery in hand, beside a car: covering a seat, a door, and then all of it. */
    private static int hands(int t) {
        CarType type = CarType.MIDSIZE_FRAME;
        t = row(t, 5000, type, with(type, null, "seat_sport", "-roof", "-roof_extra", "shifter_gated", "charm_bee"));
        at(t, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, UpholsteryItem.roll(Upholstery.SAMPLES.get(2), 12));
        }));
        at(t + 4, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.1, -59.35, 0.9, -1.5, 1.15, -0.4);
        });
        at(t + 24, mc -> {
            shot(mc, "interior_hands_1_seat");
            mc.options.keyUse.setDown(true);
        });
        at(t + 26, mc -> mc.options.keyUse.setDown(false));
        at(t + 36, mc -> {
            shot(mc, "interior_hands_2_covered");
            mc.options.keyShift.setDown(true);
        });
        at(t + 42, mc -> {
            shot(mc, "interior_hands_3_all");
            mc.options.keyUse.setDown(true);
        });
        at(t + 44, mc -> mc.options.keyUse.setDown(false));
        at(t + 56, mc -> {
            shot(mc, "interior_hands_4_all_covered");
            mc.options.keyShift.setDown(false);
            server(mc, player -> player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
        });
        at(t + 67, mc -> server(mc, player -> player.setGameMode(GameType.CREATIVE)));
        return t + 70;
    }

    /** The Sewing Machine, on the floor and in use. */
    private static int machine(int t) {
        CarType type = CarType.MIDSIZE_FRAME;
        BlockPos pos = new BlockPos(3, -60, 1);
        t = row(t, 5000, type, with(type, null, "seat_sport", "-roof", "-roof_extra"));
        at(t, mc -> server(mc, player -> {
            player.serverLevel().setBlockAndUpdate(pos, ModBlocks.SEWING_MACHINE.get().defaultBlockState());
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().add(new ItemStack(Items.LEATHER, 20));
            player.getInventory().add(new ItemStack(Items.WHITE_WOOL, 40));
            player.getInventory().add(new ItemStack(Items.STRING, 9));
            player.getInventory().add(new ItemStack(Items.GOLD_NUGGET, 2));
        }));
        at(t + 2, mc -> aim(mc, 3.5, -59.4, 1.5, 0.9, 0.9, -2.0));
        at(t + 20, mc -> aim(mc, 3.5, -59.3, 1.5, 0.9, 0.9, -1.6));
        at(t + 24, mc -> {
            mc.options.hideGui = false;
            shot(mc, "interior_machine_1");
            mc.options.keyUse.setDown(true);
        });
        at(t + 26, mc -> mc.options.keyUse.setDown(false));
        at(t + 40, mc -> shot(mc, "interior_machine_2_screen"));
        // Another fabric and pattern, a dye for the thread, and a main color of its own.
        at(t + 41, mc -> {
            click(mc, 216 + 15 * 3, 34); // velvet
            click(mc, 216 + 15 * 4, 61); // buttons
            click(mc, 292 + 10, 80); // thread
            click(mc, 216 + 15 * 3, 162); // a dye
            click(mc, 214, 80); // main
            click(mc, 300, 122); // out of the square
            click(mc, 100, 80); // hold of the part
        });
        at(t + 50, mc -> shot(mc, "interior_machine_3_changed"));
        at(t + 51, mc -> click(mc, 60, 196)); // sew one
        at(t + 60, mc -> shot(mc, "interior_machine_4_sewn"));
        at(t + 61, mc -> {
            mc.player.closeContainer();
            server(mc, player -> {
                player.serverLevel().removeBlock(pos, false);
                player.setGameMode(GameType.CREATIVE);
            });
        });
        return t + 64;
    }

    /** A click (x, y) into the Sewing Machine's screen. */
    private static void click(Minecraft mc, int x, int y) {
        if (mc.screen instanceof com.reiko.cars.client.interior.SewingScreen screen) {
            screen.mouseClicked(screen.getGuiLeft() + x, screen.getGuiTop() + y, 0);
            screen.mouseReleased(screen.getGuiLeft() + x, screen.getGuiTop() + y, 0);
        }
    }
}
