package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.care.Care;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.EngravingPattern;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.Plating.Metal;
import com.reiko.cars.plating.Plating.Sheen;
import com.reiko.cars.setup.Alignment;
import java.util.List;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.DyeColor;

/** DEV ONLY: where the ideas of one round meet, on frames of somebody's own: {@code ./gradlew runClient -Pshowcase=five:mixes}. */
final class DevShowcaseFive {
    private static final Set<PartKind> BRIGHT = Set.of(PartKind.FRONT_BUMPER, PartKind.REAR_BUMPER, PartKind.GRILLE, PartKind.RIM, PartKind.MIRRORS, PartKind.EXHAUST, PartKind.EXHAUST_TIPS,
            PartKind.SUSPENSION, PartKind.SPRINGS, PartKind.SHOCKS, PartKind.SWAY_BAR, PartKind.DIFFERENTIAL, PartKind.COVERS, PartKind.INTAKE, PartKind.CAGE, PartKind.HEADS);

    private DevShowcaseFive() {
    }

    static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                build = build.with(slot, Fitted.tight(part));
            }
        }
        return build;
    }

    /** Its wheels leaning in by {@code camber} at either end, and pointing in or out by {@code toe} in front. */
    static Build lined(Build build, int camber, int toe) {
        for (PartSlot slot : new PartSlot[] {PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION}) {
            Alignment align = Alignment.FACTORY.with(Alignment.What.CAMBER_LEFT, camber).with(Alignment.What.CAMBER_RIGHT, camber);
            build = build.with(slot, build.get(slot).withAlign(slot == PartSlot.FRONT_SUSPENSION ? align.with(Alignment.What.TOE_LEFT, toe).with(Alignment.What.TOE_RIGHT, toe) : align));
        }
        return build;
    }

    /** What usually is bright on it, plated; or, with {@code all}, all there is. */
    static Build plated(Build build, Plating plating, boolean all) {
        for (PartSlot slot : build.slots()) {
            if (Platable.takes(build.part(slot)) && (all || BRIGHT.contains(slot.kind))) {
                build = build.with(slot, build.get(slot).withPlating(plating));
            }
        }
        return build;
    }

    private static Engraving engraved(String pattern, Engraving.Fill fill) {
        return Engraving.PLAIN.withPattern(EngravingPattern.ready(pattern)).withPlace(Engraving.Place.ALL_OVER).withFill(fill, DyeColor.RED).withCut(96);
    }

    private static int mixes(int t) {
        Plating chrome = new Plating(Metal.CHROME, Sheen.MIRROR, 97, 96, null, null);
        Plating gold = new Plating(Metal.GOLD, Sheen.MIRROR, 95, 94, null, null);
        Plating trimmed = new Plating(Metal.BLACK_CHROME, Sheen.MIRROR, 95, 94, Metal.GOLD, engraved("scrolls", Engraving.Fill.GOLD));
        List<Examples.Wild> own = List.of(Examples.own("backdraft"), Examples.own("tall_order"), Examples.own("long_night"), Examples.own("featherweight"));
        List<Build> builds = List.of(
                plated(lined(with(own.get(0).build(), "suspension_arms", "springs_race", "shocks_race", "sway_bar_blade", "steering_ratio"), -30, 0), chrome, false),
                plated(lined(with(own.get(1).build(), "suspension_arms", "springs_long", "shocks_bypass", "sway_bar_front"), 0, 0), gold, false),
                plated(lined(with(own.get(2).build(), "suspension_stance", "springs_soft", "shocks_oil"), -60, 0), trimmed, true),
                plated(lined(with(own.get(3).build(), "suspension_multilink", "springs_sport", "shocks_adjustable", "steering_four_wheel"), -20, 0), chrome, false));
        CustomCar[] cars = new CustomCar[own.size()];
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < cars.length; i++) {
                    cars[i] = custom(player.serverLevel(), own.get(i).type(), builds.get(i), 30.0 + i * 12.0, 0.0, 0.0F);
                    cars[i].setColor(own.get(i).color());
                    CareShowcase.cared(cars[i], 1.0F, Care.Product.CERAMIC, 1.0F);
                }
            });
        });
        for (int i = 0; i < cars.length; i++) {
            double x = 30.0 + i * 12.0;
            String id = own.get(i).id();
            int now = t + 8 + i * 42;
            at(now, mc -> aim(mc, x, -59.4, 0.0, 2.6, 0.7, 3.7));
            at(now + 14, mc -> shot(mc, "five_" + id + "_1"));
            at(now + 15, mc -> aim(mc, x, -59.4, 0.0, -2.8, 1.3, -3.4));
            at(now + 25, mc -> shot(mc, "five_" + id + "_2"));
            at(now + 26, mc -> aim(mc, x, -59.6, 1.4, 1.5, 0.05, 1.7));
            at(now + 36, mc -> shot(mc, "five_" + id + "_3"));
        }
        return t + 8 + cars.length * 42;
    }

    /** Only the frame and what's under it, all of it bright. */
    private static int under(int t) {
        List<Examples.Wild> bare = List.of(Examples.own("backdraft"), Examples.own("tall_order"),
                new Examples.Wild("ready_made", CarType.OFF_ROAD_FRAME, 0xF2B21B, Examples.of(CarType.OFF_ROAD_FRAME), null)); // (the last one's a ready-made frame, to compare)
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < bare.size(); i++) {
                    Examples.Wild one = bare.get(i);
                    Build build = Build.EMPTY.withWork(one.build().work());
                    for (PartSlot slot : one.build().slots()) {
                        if (slot.kind == PartKind.RIM || slot.kind == PartKind.TIRE || slot.kind == PartKind.BRAKE || slot.kind == PartKind.ENGINE) {
                            build = build.with(slot, one.build().get(slot));
                        }
                    }
                    build = lined(with(build, "suspension_arms", "springs_sport", "shocks_race", "sway_bar_blade", "steering_ratio"), -50, 0);
                    CustomCar car = custom(player.serverLevel(), one.type(), plated(build, new Plating(i == 1 ? Metal.COPPER : Metal.CHROME, Sheen.MIRROR, 97, 96, null, null), true), -30.0 - i * 12.0, 0.0, 0.0F);
                    car.setColor(one.color());
                }
            });
        });
        // The same tall one on every sort of suspension there is.
        List<String> sorts = List.of("suspension_stock", "suspension_leaf", "suspension_lift", "suspension_crawler", "suspension_four_link", "suspension_multilink", "suspension_air", "suspension_coilover");
        at(t + 1, mc -> server(mc, player -> {
            for (int i = 0; i < sorts.size(); i++) {
                Examples.Wild one = Examples.own("tall_order");
                Build build = Build.EMPTY.withWork(one.build().work());
                for (PartSlot slot : one.build().slots()) {
                    if (slot.kind == PartKind.RIM || slot.kind == PartKind.BRAKE) {
                        build = build.with(slot, one.build().get(slot));
                    }
                }
                build = with(build, sorts.get(i), "sway_bar_steel", "steering_quick");
                if (build.part(PartSlot.FRONT_SUSPENSION).stat("mounts") > 0.0F) {
                    build = with(build, "springs_touring", "shocks_gas");
                }
                custom(player.serverLevel(), one.type(), build, -30.0 - i * 8.0, 30.0, 0.0F).setColor(one.color());
            }
        }));
        for (int i = 0; i < sorts.size(); i++) {
            double x = -30.0 - i * 8.0;
            String id = sorts.get(i);
            int now = t + 6 + bare.size() * 26 + i * 12;
            at(now, mc -> aim(mc, x, -59.4, 30.0 + 1.2, 1.4, 0.5, 2.3));
            at(now + 10, mc -> shot(mc, "five_ride_" + id));
        }
        for (int i = 0; i < bare.size(); i++) {
            double x = -30.0 - i * 12.0;
            String id = bare.get(i).id();
            at(t + 6 + i * 26, mc -> aim(mc, x, -59.6, 0.0, 2.0, 1.2, 3.0));
            at(t + 18 + i * 26, mc -> shot(mc, "five_under_" + id + "_1"));
            at(t + 19 + i * 26, mc -> aim(mc, x, -59.5, 1.2, 0.6, 0.2, 1.9));
            at(t + 29 + i * 26, mc -> shot(mc, "five_under_" + id + "_2"));
        }
        return t + 6 + bare.size() * 26 + sorts.size() * 12;
    }

    /** Parking sensors, a radar, a camera and a summoning puck, on bodies somebody's drawn. */
    private static int assists(int t) {
        List<Examples.Wild> own = Examples.own();
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < own.size(); i++) {
                    Examples.Wild one = own.get(i);
                    custom(player.serverLevel(), one.type(), with(one.build(), "park_valet", "cruise_radar_long", "lane_keeping", "summon_smart"), 30.0 + i * 12.0, -30.0, 0.0F).setColor(one.color());
                }
            });
        });
        for (int i = 0; i < own.size(); i++) {
            Examples.Wild one = own.get(i);
            double x = 30.0 + i * 12.0;
            double half = com.reiko.cars.custom.FrameKind.of(one.build().work().form().design(), one.type()).length() / 2.0;
            int now = t + 8 + i * 24;
            at(now, mc -> aim(mc, x, -59.3, -30.0 + half - 0.6, 1.6, 1.3, 2.6));
            at(now + 12, mc -> shot(mc, "five_eyes_" + one.id() + "_1"));
            at(now + 13, mc -> aim(mc, x, -59.3, -30.0 - half + 0.6, -1.6, 1.0, -2.4));
            at(now + 23, mc -> shot(mc, "five_eyes_" + one.id() + "_2"));
        }
        return t + 8 + own.size() * 24;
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
        for (String one : only.isEmpty() ? List.of("mixes", "under", "assists") : only) {
            t = switch (one) {
                case "under" -> under(t);
                case "assists" -> assists(t);
                default -> mixes(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }
}
