package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.care.Care;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.LampPreset;
import com.reiko.cars.glass.PanePreset;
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
            double half = FrameKind.of(one.build().work().form().design(), one.type()).length() / 2.0;
            int now = t + 8 + i * 24;
            at(now, mc -> aim(mc, x, -59.3, -30.0 + half - 0.6, 1.6, 1.3, 2.6));
            at(now + 12, mc -> shot(mc, "five_eyes_" + one.id() + "_1"));
            at(now + 13, mc -> aim(mc, x, -59.3, -30.0 - half + 0.6, -1.6, 1.0, -2.4));
            at(now + 23, mc -> shot(mc, "five_eyes_" + one.id() + "_2"));
        }
        return t + 8 + own.size() * 24;
    }

    /** {@code one} with everything there is to a round: its own lights and glass, plated, lined up, and able to see round itself. */
    private static Build whole(Examples.Wild one, Plating plating, LampPreset front, LampPreset rear, PanePreset inRoof, PanePreset inDoor) {
        FrameKind frame = FrameKind.of(one.build().work().form().design(), one.type());
        Build build = one.build().without(PartSlot.ROOF_EXTRA);
        for (LampPreset preset : new LampPreset[] {front, rear}) {
            PartSlot slot = preset.design.rear ? PartSlot.TAILLIGHTS : PartSlot.HEADLIGHTS;
            if (build.has(slot)) {
                build = GlassShowcase.with(build, slot, GlassShowcase.part(preset.design));
            }
        }
        CustomPart hard = CustomParts.get("roof_hard");
        if (build.has(PartSlot.ROOF) && Assembly.refusal(frame, build.without(PartSlot.ROOF), PartSlot.ROOF, hard) == null) {
            build = build.with(PartSlot.ROOF, Fitted.tight(hard).withColor(one.color()));
        }
        build = with(build, "park_valet", "summon_smart", "lane_keeping");
        build = plated(build, plating, false);
        double roof = (frame.bulkhead + frame.cowl) / 2.0 + 4.0;
        double door = frame.cowl + 9.0;
        return GlassShowcase.glazed(frame, build.with(PartSlot.REMOTE_START, Fitted.tight(CustomParts.get("remote_start_long"))), GlassShowcase.Put.top(inRoof, 0.0, roof),
                GlassShowcase.Put.right(inDoor, frame.belt - 5.0, door), GlassShowcase.Put.left(inDoor, frame.belt - 5.0, door));
    }

    /** Lights and glass of somebody's own on every one of those bodies: by day from the side and above, and at dusk with the lights on. */
    private static int glass(int t) {
        List<Examples.Wild> own = Examples.own();
        LampPreset[] front = {LampPreset.SLASHES, LampPreset.HALOS, LampPreset.PIXELS, LampPreset.EVIL_EYES, LampPreset.CLASSIC, LampPreset.LASERS};
        LampPreset[] rear = {LampPreset.AFTERBURNERS, LampPreset.SWEETHEARTS, LampPreset.LIGHT_BLADE, LampPreset.TRICOLOR, LampPreset.BOLTS, LampPreset.SCANNER};
        PanePreset[] roof = {PanePreset.SUNROOF, PanePreset.STARLIGHT, PanePreset.NIGHT_BAT, PanePreset.SUNROOF, PanePreset.ROSE, PanePreset.GLASS_ROOF};
        PanePreset[] door = {PanePreset.PORTHOLE, PanePreset.FIN, PanePreset.PORTHOLE, PanePreset.SWEETHEART, PanePreset.FIN, PanePreset.PORTHOLE};
        Plating chrome = new Plating(Metal.CHROME, Sheen.MIRROR, 97, 96, null, null);
        CustomCar[] cars = new CustomCar[own.size()];
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < cars.length; i++) {
                    Examples.Wild one = own.get(i);
                    cars[i] = custom(player.serverLevel(), one.type(), whole(one, chrome, front[i], rear[i], roof[i], door[i]), 30.0 + i * 12.0, 40.0, 0.0F);
                    cars[i].setColor(one.color());
                }
            });
        });
        at(t + 4, mc -> server(mc, player -> List.of(cars).forEach(car -> car.security().startStop(player))));
        int now = t + 8;
        for (int i = 0; i < cars.length; i++) {
            double x = 30.0 + i * 12.0;
            FrameKind frame = FrameKind.of(own.get(i).build().work().form().design(), own.get(i).type());
            double half = frame.length() / 2.0;
            String name = "five_glass_" + own.get(i).id();
            at(now, mc -> aim(mc, x - 0.5, -59.2, 40.0 + 0.2, -2.6, 1.6, 0.3));
            at(now + 12, mc -> shot(mc, name + "_1"));
            at(now + 13, mc -> aim(mc, x, -59.35, 40.0 + half - 0.3, 0.7, 0.4, 1.9));
            at(now + 23, mc -> shot(mc, name + "_2"));
            at(now + 24, mc -> aim(mc, x, -59.35, 40.0 - half + 0.3, 0.7, 0.4, -1.9));
            at(now + 34, mc -> shot(mc, name + "_3"));
            now += 36;
        }
        return now;
    }

    /** Three of them together at dusk, with all of that on them: to show people. */
    private static int hero(int t) {
        List<Examples.Wild> own = List.of(Examples.own("long_night"), Examples.own("backdraft"), Examples.own("tall_order"));
        CustomCar[] cars = new CustomCar[own.size()];
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.serverLevel().setDayTime(12450);
                List<Build> builds = List.of(
                        whole(own.get(0), new Plating(Metal.GOLD, Sheen.MIRROR, 97, 96, null, null), LampPreset.HALOS, LampPreset.LIGHT_BLADE, PanePreset.STARLIGHT, PanePreset.PORTHOLE),
                        whole(own.get(1), new Plating(Metal.CHROME, Sheen.MIRROR, 97, 96, null, null), LampPreset.SLASHES, LampPreset.AFTERBURNERS, PanePreset.SUNROOF, PanePreset.FIN),
                        whole(own.get(2), new Plating(Metal.COPPER, Sheen.MIRROR, 97, 96, null, null), LampPreset.PIXELS, LampPreset.TRICOLOR, PanePreset.ROSE, PanePreset.SWEETHEART));
                for (int i = 0; i < cars.length; i++) {
                    cars[i] = custom(player.serverLevel(), own.get(i).type(), i == 2 ? builds.get(i) : lined(builds.get(i), -25, 0), 30.0 + i * 3.9, 100.0 + (i == 1 ? 0.8 : -0.6), 0.0F);
                    cars[i].setColor(own.get(i).color());
                    CareShowcase.cared(cars[i], 1.0F, Care.Product.CERAMIC, 1.0F);
                }
            });
        });
        at(t + 4, mc -> server(mc, player -> List.of(cars).forEach(car -> car.security().startStop(player))));
        at(t + 40, mc -> aim(mc, 34.2, -59.2, 101.0, -1.3, 1.5, 5.2));
        at(t + 58, mc -> shot(mc, "five_hero_front"));
        at(t + 59, mc -> aim(mc, 33.8, -59.2, 99.0, 1.4, 1.5, -5.4));
        at(t + 74, mc -> shot(mc, "five_hero_rear"));
        for (int i = 0; i < cars.length; i++) {
            double x = 30.0 + i * 3.9;
            double z = i == 1 ? 102.6 : 101.2;
            String name = "five_hero_" + own.get(i).id();
            at(t + 75 + i * 15, mc -> aim(mc, x, -59.3, z, -1.7, 1.1, 2.9));
            at(t + 88 + i * 15, mc -> shot(mc, name));
        }
        return t + 122;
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
        for (String one : only.isEmpty() ? List.of("mixes", "under", "assists", "glass", "hero") : only) {
            t = switch (one) {
                case "under" -> under(t);
                case "assists" -> assists(t);
                case "glass" -> glass(t);
                case "hero" -> hero(t);
                default -> mixes(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }
}
