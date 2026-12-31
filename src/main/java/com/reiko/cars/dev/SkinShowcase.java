package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.bikeparts.SaddleWork;
import com.reiko.cars.bikeparts.ShapedDesign;
import com.reiko.cars.bikeparts.SkinWork;
import com.reiko.cars.bikeparts.TailDesign;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.client.bikeparts.BikeBenchScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;

/** Fairings, tails and saddles of people's own: ./gradlew runClient -Pshowcase=skins (or skins:looks, bench, drag, make, bikes, ride, over, drawn, guide, f0, g1, k2). */
final class SkinShowcase {
    private static final List<CustomCar> BIKES = new ArrayList<>();
    private static final int[] COLORS = {0xB3261E, 0x1F4E9E, 0xE9E6DC, 0x2F6B45, 0x24272C, 0xF2C318, 0x7A2A6E, 0xD96A1D, 0x3E4650};

    private SkinShowcase() {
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
                case "looks" -> looks(t, 0, 9);
                case "bench" -> bench(t);
                case "drag" -> drag(t);
                case "bikes" -> bikes(t);
                case "ride" -> ride(t);
                case "over" -> over(t);
                case "drawn" -> drawn(t);
                case "make" -> make(t);
                case "guide" -> guide(t);
                default -> close(t, one);
            };
        }
        at(t + 10, mc -> mc.stop());
    }

    /** What the Car Manual has to say about them. */
    private static int guide(int t) {
        for (int page = 0; page < 12; page += 2) {
            int from = page;
            at(t, mc -> com.reiko.cars.guide.Guide.open("custom/own_bodywork", from));
            at(t + 8, mc -> shot(mc, "skins_60_guide_" + from / 2));
            t += 10;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }

    /** The bench's screen, with one of each to start from on each kind of motorcycle, and every page of what there is to pick. */
    private static int bench(int t) {
        BikeShowcase.open(t);
        t += 12;
        List<ShapedDesign> all = new ArrayList<>();
        for (FairingDesign.Preset each : FairingDesign.Preset.values()) {
            all.add(each.design);
        }
        for (int i = 0; i < 8; i++) {
            all.add(i % 2 == 0 ? TailDesign.Preset.values()[i / 2 * 2].design : SaddleDesign.Preset.values()[i].design);
        }
        int[] bikes = {3, 4, 1, 4, 2, 0, 5, 6, 7, 4, 1, 1, 0, 0, 3, 2, 6};
        for (int i = 0; i < all.size(); i++) {
            int n = i;
            at(t, mc -> {
                BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                screen.show(all.get(n), bikes[n]);
                screen.look(n < 9 ? 232.0F : n % 2 == 0 ? 300.0F : 262.0F, n < 9 ? 14.0F : 20.0F);
                screen.page(n % all.get(n).pages().size());
            });
            at(t + 3, mc -> shot(mc, String.format("skins_10_%02d", n)));
            t += 4;
        }
        at(t, mc -> mc.player.closeContainer());
        return t + 2;
    }

    /** The finished ones, from in front and from behind. */
    private static int bikes(int t) {
        for (Examples.Wild each : Examples.bodied()) {
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(44);
                server(mc, player -> {
                    clear();
                    CustomCar bike = custom(player.serverLevel(), each.type(), each.build(), 0.0, 0.0, 90.0F);
                    bike.setColor(each.color());
                    BIKES.add(bike);
                });
            });
            at(t + 1, mc -> aim(mc, 0.0, -59.45, 0.0, -1.5, 0.75, -1.9));
            at(t + 16, mc -> shot(mc, "skins_20_" + each.id() + "_a"));
            at(t + 17, mc -> aim(mc, 0.0, -59.4, 0.0, 1.5, 1.0, -1.9));
            at(t + 21, mc -> shot(mc, "skins_20_" + each.id() + "_b"));
            t += 23;
        }
        return t;
    }

    /** Somebody on each of them: with the bars straight, and turned. */
    private static int ride(int t) {
        for (Examples.Wild each : Examples.bodied()) {
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(50);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                server(mc, player -> {
                    clear();
                    CustomCar bike = custom(player.serverLevel(), each.type(), each.build(), 0.0, 0.0, 90.0F);
                    bike.setColor(each.color());
                    bike.setOwner(player);
                    BIKES.add(bike);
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
                at(t + 18 + i * 8, mc -> shot(mc, "skins_21_" + each.id() + "_" + side));
            }
            at(t + 28, mc -> {
                mc.options.keyLeft.setDown(false);
                server(mc, net.minecraft.server.level.ServerPlayer::stopRiding);
            });
            t += 31;
        }
        at(t, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        return t + 1;
    }

    /** Whatever goes over paint: flames, a race number and stripes, a wrap, plating with engraving, a badge, and another cover off a roll. */
    private static int over(int t) {
        String[] ids = {"tailwind", "easy_chair", "paper_cut", "bubble_trouble", "bat_out_of_town", "sitting_duck"};
        for (int i = 0; i < ids.length; i++) {
            int n = i;
            Examples.Wild one = Examples.bodied(ids[i]);
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(44);
                server(mc, player -> {
                    clear();
                    Build build = one.build();
                    if (n == 3 || n == 4) {
                        Plating plating = n == 3 ? new Plating(Plating.Metal.GOLD, Plating.Sheen.MIRROR, 97, 96, null, PlatingShowcase.engraved("scrolls", Engraving.Place.ALL_OVER, Engraving.Fill.INK, DyeColor.RED, ""))
                                : new Plating(Plating.Metal.CHROME, Plating.Sheen.MIRROR, 97, 96, null, null);
                        for (PartSlot slot : List.of(PartSlot.FRONT_END, PartSlot.REAR_BODY)) {
                            build = build.with(slot, build.get(slot).withPlating(plating));
                        }
                    }
                    if (n == 5 || n == 1) {
                        build = build.with(PartSlot.SEATS, build.get(PartSlot.SEATS).withCover(new Upholstery(n == 5 ? Fabric.PLAID : Fabric.VELVET, n == 5 ? Stitch.PLAIN : Stitch.DIAMONDS, 0x1F5A38, 0xEDE2C6, 0xF2F3F1)));
                    }
                    CustomCar bike = custom(player.serverLevel(), one.type(), build, 0.0, 0.0, 90.0F);
                    bike.setColor(n == 0 ? 0x202226 : one.color());
                    BIKES.add(bike);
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
            at(t + 1, mc -> aim(mc, 0.0, -59.45, 0.0, -1.5, 0.75, -1.9));
            at(t + 18, mc -> shot(mc, "skins_30_" + n + "_a"));
            at(t + 19, mc -> aim(mc, 0.0, -59.4, 0.0, 1.5, 1.0, -1.9));
            at(t + 23, mc -> shot(mc, "skins_30_" + n + "_b"));
            t += 25;
        }
        return t;
    }

    /** On frames that people have drawn, as different as they come. */
    private static int drawn(int t) {
        List<FrameDesign> all = BikeShowcase.odd();
        for (int i = 0; i < all.size(); i += 2) {
            int first = i;
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(60);
                server(mc, player -> {
                    clear();
                    for (int j = 0; j < 2; j++) {
                        int n = first + j;
                        FrameDesign design = all.get(n);
                        Build build = with(Examples.over(design, COLORS[n % 9], ""), COLORS[n % 9], FairingDesign.Preset.values()[n % 9].design, TailDesign.Preset.values()[(n + 3) % 8].design, SaddleDesign.Preset.values()[(n + 5) % 8].design);
                        CustomCar bike = custom(player.serverLevel(), design.type(), build, j * 3.0 - 1.5, 0.0, 90.0F);
                        bike.setColor(COLORS[n % 9]);
                        BIKES.add(bike);
                    }
                });
            });
            at(t + 2, mc -> aim(mc, 0.0, -59.45, 0.0, -0.3, 1.1, -2.9));
            at(t + 20, mc -> shot(mc, "skins_40_" + (first / 2)));
            t += 22;
        }
        return t;
    }

    /** Pulling at a dot of each: does it go where the mouse goes? */
    private static int drag(int t) {
        BikeShowcase.open(t);
        t += 12;
        ShapedDesign[] all = {FairingDesign.plain(), FairingDesign.Preset.RACE.design, TailDesign.plain(), TailDesign.Preset.VALANCED.design, SaddleDesign.plain(), FairingDesign.Preset.BATWING.design};
        for (int i = 0; i < all.length; i++) {
            int n = i;
            for (int line = 0; line < all[n].lines().size(); line++) {
                int dot = line * all[n].stations() + 1;
                double[] by = line == 0 ? new double[] {2.0, -9.0} : line == 1 ? new double[] {-8.0, 3.0} : new double[] {1.0, 8.0};
                at(t, mc -> {
                    BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                    screen.show(all[n], n == 5 ? 0 : 4);
                    screen.look(232.0F, 20.0F);
                });
                at(t + 2, mc -> {
                    BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                    float[] from = screen.dotOnScreen(dot);
                    boolean took = screen.mouseClicked(from[0], from[1], 0);
                    screen.mouseDragged(from[0] + by[0], from[1] + by[1], 0, by[0], by[1]);
                    float[] now = screen.dotOnScreen(dot);
                    ReikoCars.LOGGER.info("[skins] {} dot {} took {}: it went {}, {} of {}, {}", n, dot, took, now[0] - from[0], now[1] - from[1], by[0], by[1]);
                    DevShowcase.hover(mc, now[0], now[1]);
                });
                if (line == n % 3) {
                    at(t + 4, mc -> shot(mc, "skins_11_" + n));
                }
                at(t + 5, mc -> {
                    mc.screen.mouseReleased(1.0, 1.0, 0);
                    DevShowcase.hover(mc, 1.0, 1.0);
                });
                t += 6;
            }
        }
        at(t, mc -> mc.player.closeContainer());
        return t + 2;
    }

    /** One of each made, with a hand that's not quite steady, and a picture of every step on the way. */
    private static int make(int t) {
        ShapedDesign[] designs = {FairingDesign.Preset.HALF.design, SaddleDesign.plain()};
        for (int which = 0; which < designs.length; which++) {
            ShapedDesign design = designs[which];
            String name = "skins_12_" + which + "_";
            BikeShowcase.open(t);
            at(t + 12, mc -> {
                BikeBenchScreen screen = (BikeBenchScreen) mc.screen;
                screen.show(design, 4);
                screen.start();
            });
            SteadyHand hand = new SteadyHand(5, 0.5F);
            Set<String> taken = new HashSet<>();
            int most = which == 0 ? 540 : 700;
            for (int i = 13; i < most; i++) {
                at(t + i, mc -> {
                    if (!(mc.screen instanceof BikeBenchScreen screen) || screen.work() == null || screen.work().isOver()) {
                        return;
                    }
                    BikeWork work = screen.work();
                    int input = hand.next(work, design);
                    screen.hand((input & BikeWork.DOWN) != 0, (input & 127) / (float) BikeWork.HIGH);
                    String now = null;
                    if (work instanceof SkinWork skin) {
                        now = skin.isPaused() ? "paused" + skin.stage() : skin.stage() == SkinWork.WHEEL && skin.round(12) > 0.45F ? "1roll" : skin.stage() == SkinWork.SNIPS && skin.bites() > 9 ? "2snip"
                                : skin.stage() == SkinWork.HEAT ? skin.dropped() > 0.4F ? "4drops" : skin.warm(7) > 0.5F ? "3heat" : null : skin.stage() == SkinWork.FASTEN && skin.fastened() == 3 && skin.turned() > 50.0F ? "5fasten" : null;
                    } else if (work instanceof SaddleWork saddle) {
                        now = saddle.stage() == SaddleWork.GRIND && saddle.steps() > 220 ? "1grind" : saddle.stage() == SaddleWork.SEW && saddle.sewn() > 80.0F ? "2sew" : saddle.stage() == SaddleWork.TACK && saddle.tacked() == 6 ? "3tack" : null;
                    }
                    if (now != null && taken.add(now)) {
                        shot(mc, name + now);
                    }
                });
            }
            at(t + most + 4, mc -> shot(mc, name + "9done"));
            at(t + most + 5, mc -> mc.player.closeContainer());
            t += most + 8;
        }
        return t;
    }

    private static void clear() {
        BIKES.forEach(CustomCar::discard);
        BIKES.clear();
    }

    static Build with(Build build, int color, ShapedDesign... designs) {
        for (ShapedDesign design : designs) {
            PartSlot slot = design instanceof FairingDesign ? PartSlot.FRONT_END : design instanceof TailDesign ? PartSlot.REAR_BODY : PartSlot.SEATS;
            build = build.with(slot, Fitted.tight(CustomParts.get(design.part()).with(design)).withColor(color));
        }
        return build;
    }

    /** One thing up close, from all round: "f3" is the fourth fairing, "g0" the first tail and "k2" the third saddle; and which motorcycle it's on, if there's a number after that. */
    private static int close(int t, String which) {
        int n = which.charAt(1) - '0';
        ShapedDesign design = which.charAt(0) == 'f' ? FairingDesign.Preset.values()[n].design : which.charAt(0) == 'g' ? TailDesign.Preset.values()[n].design : SaddleDesign.Preset.values()[n].design;
        CarType type = FrameDesign.BIKES.get(which.length() > 2 ? which.charAt(2) - '0' : 4);
        at(t, mc -> {
            mc.options.fov().set(44);
            server(mc, player -> {
                clear();
                CustomCar bike = custom(player.serverLevel(), type, with(Examples.of(type), COLORS[n], design), 0.0, 0.0, 90.0F);
                bike.setColor(COLORS[n]);
                BIKES.add(bike);
            });
        });
        t += 12;
        double x = design instanceof FairingDesign ? -0.5 : 0.45;
        double[][] looks = design instanceof FairingDesign ? new double[][] {{-1.3, 0.25, 0.0}, {-0.95, 0.35, -0.95}, {0.0, 0.1, -1.4}, {0.9, 0.6, -0.8}} : new double[][] {{0.0, 0.2, -1.35}, {0.95, 0.5, -0.85}, {1.35, 0.35, 0.0}, {-0.5, 0.95, -0.8}};
        for (int i = 0; i < looks.length; i++) {
            double[] from = looks[i];
            int side = i;
            at(t, mc -> aim(mc, x, -59.25, 0.0, from[0], from[1], from[2]));
            at(t + 3, mc -> shot(mc, "skins_01_" + which + "_" + side));
            t += 4;
        }
        return t;
    }

    /** Every one to start from, three to a motorcycle, from in front and from behind. */
    private static int looks(int t, int from, int to) {
        for (int i = from; i < to; i++) {
            int n = i;
            CarType type = FrameDesign.BIKES.get(new int[] {3, 4, 1, 4, 2, 0, 5, 6, 7}[i]);
            at(t, mc -> {
                mc.options.fov().set(44);
                server(mc, player -> {
                    clear();
                    Build build = with(Examples.of(type), COLORS[n], FairingDesign.Preset.values()[n].design, TailDesign.Preset.values()[n % 8].design, SaddleDesign.Preset.values()[n % 8].design);
                    CustomCar bike = custom(player.serverLevel(), type, build, 0.0, 0.0, 90.0F);
                    bike.setColor(COLORS[n]);
                    BIKES.add(bike);
                });
            });
            at(t + 1, mc -> aim(mc, 0.0, -59.45, 0.0, -1.5, 0.75, -1.9));
            at(t + 16, mc -> shot(mc, "skins_00_" + n + "_a"));
            at(t + 17, mc -> aim(mc, 0.0, -59.4, 0.0, 1.5, 1.0, -1.9));
            at(t + 21, mc -> shot(mc, "skins_00_" + n + "_b"));
            t += 23;
        }
        return t;
    }
}
