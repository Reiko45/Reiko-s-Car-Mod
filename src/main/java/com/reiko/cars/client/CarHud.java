package com.reiko.cars.client;

import java.util.List;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.trailer.TrailerEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The dashboard, bottom right while you're in a car: speed, a fuel gauge running from E to F, whether the car is
 * locked, and a row of warning lights for its oil, engine, tires, brakes and body, which come on amber when a part
 * is worn, orange when it's badly worn, and flash red when it has given out. Towing, a second row shows the
 * trailer's tires, brakes and body. Drawn in code, like the economy mod's screens, so it needs no textures.
 */
public final class CarHud implements LayeredDraw.Layer {
    private static final int WIDTH = 104;
    private static final int HEIGHT = 50;
    /** The warning lights, 9 by 7, in {@link Part} order: an oil can, an engine, a tire, a brake and a car. */
    private static final String[][] LIGHTS = {
            {"..##.....", "...#.....", "######..#", "########.", "######...", "######..#", "........."},
            {"..####...", "...##....", "#######.#", "##....###", "##....#.#", ".######..", "........."},
            {"..#####..", ".##...##.", "##.###.##", "#.##.##.#", "##.###.##", ".##...##.", "..#####.."},
            {".#.###.#.", "#.#...#.#", "#.#.#.#.#", "#.#.#.#.#", "#.#...#.#", "#.#.#.#.#", ".#.###.#."},
            {".........", "..####...", ".#..#.#..", "#########", "#########", ".##...##.", "........."},
    };
    private static final int LIGHT_SPACING = 17;
    /** The check engine light: an engine with a spark in it. */
    private static final String[] CHECK_ENGINE = {"..####...", "...#.....", ".#####.#.", "##..#####", "##.#..###", ".#..###..", ".######.."};
    /** The turn signal arrows, 7 by 7, either side of the warning lights: left, then right. */
    private static final String[] LEFT_ARROW = {"...#...", "..##...", ".######", "#######", ".######", "..##...", "...#..."};
    private static final String[] RIGHT_ARROW = {"...#...", "...##..", "######.", "#######", "######.", "...##..", "...#..."};
    /** A trailer, for the start of the trailer's row of lights. */
    private static final String[] TRAILER = {".........", "#######..", "#######..", "#########", "#######..", ".##.##...", "........."};
    /** The trailer's row of lights adds this much to the dashboard. */
    private static final int TRAILER_ROW = 10;
    /** A fire truck's water gauge, under the fuel gauge, adds this much. */
    private static final int WATER_ROW = 8;
    /** A shovel, for the start of a digger's load gauge (which takes the water gauge's place). */
    private static final String[] SHOVEL = {"#####", "#####", ".###.", "..#..", "..#.."};
    /** A custom car's own gauges (heat, battery and nitrous), under its fuel, add this much. */
    private static final int ENGINE_ROW = 9;
    /** The rev counter and what gear it's in, in one its driver's shifting for themselves, over that. */
    private static final int GEAR_ROW = 11;
    /** What the rev counter goes up to, as a share of the redline. */
    private static final float REVS = 1.2F;
    private static final String[] THERMOMETER = {".#.", ".#.", ".#.", "###", "###", ".#."};
    private static final String[] BATTERY = {".#.#.", "#####", "#...#", "#...#", "#####"};
    private static final String[] BOTTLE = {".#.", "###", "###", "###", "###", "###"};
    /** A turbo, for how far one's spun up. */
    private static final String[] SNAIL = {"...##", ".###.", "##.##", "#...#", "##.##", ".###."};
    /** A drop of water, for the start of the water gauge. */
    private static final String[] DROP = {"..#..", ".###.", "#####", "#####", ".###."};
    private static final int MARGIN = 6;

    /** Off (dim) while good, amber when worn, orange when badly worn, flashing red when gone. */
    private static int lightColor(CarCondition.Level level, boolean flash) {
        return switch (level) {
            case GOOD -> 0x38FFFFFF;
            case LOW -> 0xFFF2C014;
            case CRITICAL -> 0xFFFF7A1A;
            case BROKEN -> flash ? 0xFFFF3B30 : 0x60FF3B30;
        };
    }

    private static void drawLight(GuiGraphics graphics, String[] glyph, int x, int y, int color) {
        for (int row = 0; row < glyph.length; row++) {
            String line = glyph[row];
            for (int col = 0; col < line.length(); col++) {
                if (line.charAt(col) == '#') {
                    graphics.fill(x + col, y + row, x + col + 1, y + row + 1, color);
                }
            }
        }
    }

    /**
     * On a race or time trial: a stopwatch at the top of the screen, with the lap, the next checkpoint and (racing) the
     * place, and a big countdown before the start.
     */
    private static void drawRace(GuiGraphics graphics, Minecraft minecraft, CarEntity car, float partialTick) {
        Font font = minecraft.font;
        com.reiko.cars.racing.RaceInfo info = com.reiko.cars.racing.RaceInfo.unpack(car.raceInfo());
        long start = car.raceStart();
        double now = minecraft.level.getGameTime() + partialTick;
        int mid = graphics.guiWidth() / 2;
        int top = 4;
        String clock;
        if (start < 0) {
            clock = "-:--.--";
        } else {
            clock = com.reiko.cars.racing.RaceService.lapTime((long) Math.max(0, now - start));
            double toGo = start - now;
            if (toGo > -20) {
                // The countdown: 3, 2, 1, GO!
                String big = toGo > 0 ? Integer.toString((int) Math.ceil(toGo / 20.0)) : Component.translatable("hud.reikocars.race_go").getString();
                int color = toGo > 0 ? 0xFFFF5252 : 0xFF69F0AE;
                graphics.pose().pushPose();
                graphics.pose().translate(mid, graphics.guiHeight() / 3.0F, 0);
                graphics.pose().scale(4.0F, 4.0F, 1.0F);
                graphics.drawString(font, big, -font.width(big) / 2, -4, color, true);
                graphics.pose().popPose();
            }
        }
        Component line = info.laps() > 0
                ? Component.translatable("hud.reikocars.race_line", info.lap(), info.laps(), info.checkpoint(), info.checkpoints(), info.place(), info.racers())
                : start < 0 ? Component.translatable("hud.reikocars.trial_waiting")
                : Component.translatable("hud.reikocars.trial_line", info.lap(), info.checkpoint(), info.checkpoints());
        int width = Math.max(font.width(clock) * 2, font.width(line)) + 16;
        graphics.fill(mid - width / 2, top, mid + width / 2, top + 32, 0xA0101010);
        graphics.renderOutline(mid - width / 2, top, width, 32, 0x60FFFFFF);
        graphics.pose().pushPose();
        graphics.pose().translate(mid, top + 4, 0);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);
        graphics.drawString(font, clock, -font.width(clock) / 2, 0, start < 0 ? 0xFF9E9E9E : 0xFFFFFFFF, true);
        graphics.pose().popPose();
        graphics.drawString(font, line, mid - font.width(line) / 2, top + 22, 0xFFFFD54F, false);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.player == null || !(minecraft.player.getVehicle() instanceof CarEntity car)
                || !CarsClientConfig.showHud()) {
            return;
        }
        Font font = minecraft.font;
        if (car.raceStart() != 0) {
            drawRace(graphics, minecraft, car, deltaTracker.getGameTimeDeltaPartialTick(false));
        }
        TrailerEntity towed = car.trailer();
        boolean fireTruck = car.waterCapacity() > 0;
        int bucket = com.reiko.cars.construction.Earthworks.capacity(car.carType()); // how much a digger's bucket holds
        boolean gauge = fireTruck || bucket > 0 || car.waterCapacity() > 0;
        com.reiko.cars.custom.CustomCar custom = car instanceof com.reiko.cars.custom.CustomCar built ? built : null;
        int height = HEIGHT + (towed != null ? TRAILER_ROW : 0) + (gauge ? WATER_ROW : 0) + (custom != null ? ENGINE_ROW : 0) + (custom != null && custom.shiftsByHand() ? GEAR_ROW : 0)
                + com.reiko.cars.client.electric.DriveGauges.height(custom) + com.reiko.cars.client.assist.AssistGauges.height(custom) + com.reiko.cars.client.brakes.BrakeGauges.height(custom);
        int x = graphics.guiWidth() - WIDTH - MARGIN;
        int y;
        boolean atBottom = fitsBesideHotbar(minecraft, graphics.guiWidth());
        if (atBottom) {
            y = graphics.guiHeight() - height - MARGIN;
        } else {
            // Too narrow a screen to sit beside the hotbar: up in the top right corner instead, under any effect icons.
            y = MARGIN + effectRows(minecraft) * 25;
        }
        // Key hints go just above the dashboard, or below it at the top of the screen.
        int hintY = atBottom ? y - 11 : y + height + 3;
        int hintStep = atBottom ? -11 : 11;
        graphics.fill(x, y, x + WIDTH, y + height, 0xA0101010);
        graphics.renderOutline(x, y, WIDTH, height, 0x60FFFFFF);

        // Speed
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        // (Sideways, how fast it's going over the ground.)
        double slip = Math.abs(car.slipAngle());
        boolean sideways = slip > 10.0 && slip < 170.0;
        double pace = sideways ? Math.max(car.groundSpeed(), Math.abs(car.displaySpeed())) : Math.abs(car.displaySpeed());
        int speed = (int) Math.round(pace * unit.perBlockPerTick);
        String number = Integer.toString(speed);
        graphics.pose().pushPose();
        graphics.pose().translate(x + 6, y + 5, 0);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);
        graphics.drawString(font, number, 0, 0, 0xFFFFFF, true);
        graphics.pose().popPose();
        Component unitLabel = Component.translatable(unit.translationKey);
        // Broken down or out of fuel: in red, at the top right, where the unit gives way to it if need be.
        boolean renting = minecraft.player.getUUID().equals(car.renter());
        long rentalLeft = car.rentalUntil() - minecraft.level.getGameTime();
        Component warning = car.isImpounded() ? Component.translatable("hud.reikocars.impounded")
                : car.isBrokenDown() ? Component.translatable("hud.reikocars.broken_down")
                : renting && rentalLeft <= 0 ? Component.translatable("hud.reikocars.rental_over")
                : car.getControllingPassenger() != null && car.unlicensed() ? Component.translatable("hud.reikocars.no_license")
                : car.getControllingPassenger() != null && !car.keyedIn() ? Component.translatable("hud.reikocars.no_key")
                : custom != null && custom.getControllingPassenger() != null && !custom.canRun()
                        ? Component.translatable(custom.stats().canRun() && custom.isBatteryFlat() ? "hud.reikocars.flat_battery" : "hud.reikocars.wont_start")
                : car.fuelFraction() <= 0 && !car.hasFuel() ? Component.translatable(car.isElectric() ? "hud.reikocars.battery_flat" : "hud.reikocars.out_of_fuel")
                : null;
        int unitX = x + 8 + font.width(number) * 2;
        int warningX = warning == null ? x + WIDTH : x + WIDTH - 6 - font.width(warning);
        if (warning != null) {
            graphics.drawString(font, warning, warningX, y + 6, 0xFF5252, true);
        }
        if (unitX + font.width(unitLabel) < warningX - 2 || warning == null) {
            graphics.drawString(font, unitLabel, unitX, y + 12, 0xB0B0B0, false);
        }
        boolean reversing = car.displaySpeed() < -0.01 && !sideways && !car.shiftsByHand() && !car.steerMode().isOnTheSpot();
        if (reversing) {
            graphics.drawString(font, "R", x + WIDTH - 12, y + 6, 0xFFD54F, false);
        }
        if (warning == null && car.valets().line(com.reiko.cars.client.key.KeyWords::speed) instanceof Component held) {
            // What whoever's driving with a valet key is held to.
            graphics.drawString(font, held, x + WIDTH - (reversing ? 16 : 6) - font.width(held), y + 4, 0xFFFFB74D, false);
        }
        long meter = car.meterCents();
        int statusX = x + WIDTH - 6;
        if (renting && rentalLeft > 0) {
            // A rental's time left, where the lock shows otherwise.
            Component left = Component.translatable("hud.reikocars.rental", com.reiko.cars.rental.RentalService.timeLeft(rentalLeft));
            statusX -= font.width(left);
            graphics.drawString(font, left, statusX, y + 16, rentalLeft < 2_400 ? 0xFFFF8A65 : 0xFF81D4FA, false);
        } else if (meter >= 0) {
            // A taxi's meter, where the lock shows otherwise.
            Component fare = Component.translatable("hud.reikocars.fare", com.reiko.economy.api.EconomyApi.get().format(meter));
            statusX -= font.width(fare);
            graphics.drawString(font, fare, statusX, y + 16, 0xFFD54F, false);
        } else if (car.isLocked()) {
            Component locked = Component.translatable("hud.reikocars.locked");
            statusX -= font.width(locked);
            graphics.drawString(font, locked, statusX, y + 16, 0x9E9E9E, false);
        }
        // The road: wet, a storm, snow or ice (nothing on a dry road), beside that.
        com.reiko.cars.weather.RoadWeather.Condition road = com.reiko.cars.weather.RoadWeather.at(car);
        if (road != com.reiko.cars.weather.RoadWeather.Condition.DRY) {
            Component tag = road.displayName();
            int tagX = statusX - font.width(tag) - (statusX < x + WIDTH - 6 ? 5 : 0);
            if (tagX > unitX + font.width(unitLabel) + 2) {
                graphics.drawString(font, tag, tagX, y + 16, road == com.reiko.cars.weather.RoadWeather.Condition.STORM ? 0xFF7986CB
                        : road == com.reiko.cars.weather.RoadWeather.Condition.WET ? 0xFF4FC3F7 : 0xFFE1F5FE, false);
            }
        }

        // How far it's been driven, small, under how fast it's going.
        if (CarsClientConfig.showOdometer()) {
            graphics.pose().pushPose();
            graphics.pose().translate(x + 6, y + 21.5F, 0);
            graphics.pose().scale(0.65F, 0.65F, 1.0F);
            graphics.drawString(font, com.reiko.cars.client.logbook.LogbookScreen.odometer(car.odometer()), 0, 0, 0xFF9FB2BD, false);
            graphics.pose().popPose();
        }

        // Fuel gauge, or an electric car's battery: a battery outline and its charge in percent
        float fuel = car.fuelFraction();
        int barX = x + 14;
        int barY = y + 28;
        int barWidth = WIDTH - 28;
        boolean electric = car.isElectric();
        int color = fuel < 0.15F ? 0xFFE53935 : fuel < 0.35F ? 0xFFFDD835 : electric ? 0xFF29B6F6 : 0xFF43A047;
        if (electric) {
            graphics.fill(x + 4, barY, x + 11, barY + 6, 0xFF9E9E9E);
            graphics.fill(x + 5, barY + 1, x + 10, barY + 5, 0xFF2A2A2A);
            graphics.fill(x + 11, barY + 2, x + 12, barY + 4, 0xFF9E9E9E);
            graphics.fill(x + 6, barY + 2, x + 6 + Math.max(fuel > 0 ? 1 : 0, Math.round(3 * fuel)), barY + 4, color);
            String percent = Math.round(fuel * 100) + "%";
            barWidth = WIDTH - 22 - font.width(percent);
            graphics.drawString(font, percent, x + WIDTH - 5 - font.width(percent), barY - 1, 0xB3E5FC, false);
        } else {
            graphics.drawString(font, "E", x + 5, barY - 1, 0xE57373, false);
            graphics.drawString(font, "F", x + WIDTH - 10, barY - 1, 0xA5D6A7, false);
        }
        graphics.fill(barX, barY, barX + barWidth, barY + 6, 0xFF2A2A2A);
        boolean blink = fuel < 0.15F && (minecraft.player.tickCount / 10) % 2 == 0;
        if (fuel > 0 && !blink) {
            graphics.fill(barX, barY, barX + Math.max(1, Mth.floor(barWidth * fuel)), barY + 6, color);
        }
        for (int quarter = 1; quarter < 4; quarter++) {
            int tick = barX + barWidth * quarter / 4;
            graphics.fill(tick, barY, tick + 1, barY + 6, 0x80000000);
        }
        CarCondition condition = car.condition();
        if (fireTruck) {
            // The water tank, under the fuel: a drop, then a blue bar.
            int waterY = barY + 9;
            float water = car.waterFraction();
            int waterWidth = WIDTH - 28;
            drawLight(graphics, DROP, x + 5, waterY - 1, 0xFF64B5F6);
            graphics.fill(barX, waterY, barX + waterWidth, waterY + 4, 0xFF2A2A2A);
            if (water > 0) {
                graphics.fill(barX, waterY, barX + Math.max(1, Mth.floor(waterWidth * water)), waterY + 4, 0xFF1E88E5);
            }
            for (int quarter = 1; quarter < 4; quarter++) {
                int tick = barX + waterWidth * quarter / 4;
                graphics.fill(tick, waterY, tick + 1, waterY + 4, 0x80000000);
            }
        }

        if (bucket > 0) {
            // What's in its bucket, under the fuel: a shovel, then an earthy bar, and how many blocks.
            int loadY = barY + 9;
            int load = car.machineLoad();
            String count = Integer.toString(load);
            int loadWidth = WIDTH - 22 - font.width(count);
            drawLight(graphics, SHOVEL, x + 5, loadY - 1, 0xFFD7A86E);
            graphics.fill(barX, loadY, barX + loadWidth, loadY + 4, 0xFF2A2A2A);
            if (load > 0) {
                graphics.fill(barX, loadY, barX + Math.max(1, Mth.floor(loadWidth * Math.min(1.0F, (float) load / bucket))), loadY + 4,
                        load >= bucket ? 0xFFFFB300 : 0xFFB07A45);
            }
            graphics.drawString(font, count, x + WIDTH - 5 - font.width(count), loadY - 2, load >= bucket ? 0xFFFFD54F : 0xFFD7CCC8, false);
        }

        if (custom != null) {
            boolean byHand = custom.shiftsByHand();
            int under = barY + 9 + (fireTruck ? WATER_ROW : 0);
            if (byHand) {
                drawRevs(graphics, font, custom, x + 5, under, (minecraft.player.tickCount / 2) % 2 == 0);
            }
            under += byHand ? GEAR_ROW : 0;
            boolean on = (minecraft.player.tickCount / 5) % 2 == 0;
            com.reiko.cars.client.electric.DriveGauges.draw(graphics, font, custom, x + 5, under, WIDTH - 10, on);
            under += com.reiko.cars.client.electric.DriveGauges.height(custom);
            com.reiko.cars.client.assist.AssistGauges.draw(graphics, font, custom, x + 5, under, WIDTH - 10, on);
            under += com.reiko.cars.client.assist.AssistGauges.height(custom);
            com.reiko.cars.client.brakes.BrakeGauges.draw(graphics, font, custom, x + 5, under, WIDTH - 10, on);
            drawEngineGauges(graphics, custom, x + 5, under + com.reiko.cars.client.brakes.BrakeGauges.height(custom), on);
        }

        // Warning lights
        boolean checked = custom != null && !custom.isElectric() && com.reiko.cars.service.Servicing.isOn(); // (one more, for its engine's computer)
        int spacing = checked ? 14 : LIGHT_SPACING;
        int lightsX = x + (WIDTH - (spacing * (LIGHTS.length - (checked ? 0 : 1)) + 9)) / 2;
        int lightsY = y + 38 + (gauge ? WATER_ROW : 0) + (custom != null ? ENGINE_ROW : 0) + (custom != null && custom.shiftsByHand() ? GEAR_ROW : 0)
                + com.reiko.cars.client.electric.DriveGauges.height(custom) + com.reiko.cars.client.assist.AssistGauges.height(custom) + com.reiko.cars.client.brakes.BrakeGauges.height(custom);
        boolean flash = (minecraft.player.tickCount / 5) % 2 == 0;
        for (Part part : Part.WEAR) {
            if (car.hasPart(part)) { // (an electric car has no oil light)
                drawLight(graphics, LIGHTS[part.ordinal()], lightsX + part.ordinal() * spacing, lightsY, lightColor(condition.level(part), flash));
            }
        }
        if (checked) {
            // (It blinks while a cylinder's missing, as a real one does.)
            boolean lit = custom.service().isLit() && !(custom.isEngineRunning() && custom.symptoms().missing() > 0.0 && custom.symptoms().unlit == 0.0 && (minecraft.player.tickCount / 8) % 2 == 0);
            drawLight(graphics, CHECK_ENGINE, lightsX + LIGHTS.length * spacing, lightsY, lit ? 0xFFFFA51E : 0x38FFFFFF);
        }
        // The turn signal arrows, green while they blink.
        drawLight(graphics, LEFT_ARROW, x + 3, lightsY, com.reiko.cars.car.CarSignals.lit(car, true) ? 0xFF5BE35B : 0x38FFFFFF);
        drawLight(graphics, RIGHT_ARROW, x + WIDTH - 10, lightsY, com.reiko.cars.car.CarSignals.lit(car, false) ? 0xFF5BE35B : 0x38FFFFFF);
        if (towed != null) {
            // The trailer's own row: a trailer, then its tires, brakes and body under the car's.
            CarCondition trailerWear = towed.condition();
            drawLight(graphics, TRAILER, lightsX, lightsY + TRAILER_ROW, 0x90FFFFFF);
            for (Part part : Part.WEAR) {
                if (towed.hasPart(part)) {
                    drawLight(graphics, LIGHTS[part.ordinal()], lightsX + part.ordinal() * spacing, lightsY + TRAILER_ROW,
                            lightColor(trailerWear.level(part), flash));
                }
            }
        }

        // Lines over the dashboard (under it, at the top of the screen): a bus's route and its bell, and what the keys do.
        List<Hint> hints = hints(minecraft, car);
        for (int i = 0; i < hints.size(); i++) {
            Hint hint = hints.get(i);
            graphics.drawString(font, hint.text(), x + WIDTH - font.width(hint.text()), hintY + i * hintStep, hint.color(), true);
        }
    }

    /** A custom car's: how hot its engine is, what's left in its battery and its nitrous bottle, and how far its turbo's spun up, for the ones it has. */
    private static void drawEngineGauges(GuiGraphics graphics, com.reiko.cars.custom.CustomCar car, int x, int y, boolean flash) {
        com.reiko.cars.custom.BuildStats stats = car.stats();
        boolean battery = !car.isElectric() && stats.battery > 0.0 && com.reiko.cars.config.CarsConfig.get(com.reiko.cars.config.CarsConfig.CAR_BATTERIES);
        boolean nitrous = stats.nitrous > 0;
        boolean driven = stats.engine.supercharger != null;
        boolean blown = stats.engine.turbo != null || driven; // (one that's been built by hand, and takes its time)
        int gauges = 1 + (battery ? 1 : 0) + (nitrous ? 1 : 0) + (blown ? 1 : 0);
        int each = (WIDTH - 10 + 4) / gauges;
        float heat = car.heat();
        boolean cooking = heat >= com.reiko.cars.custom.CustomCar.OVERHEATED;
        int hot = cooking ? flash ? 0xFFFF3B30 : 0xFF7A1D18 : heat >= com.reiko.cars.custom.CustomCar.HOT ? 0xFFFF7A1A : heat < 55.0F ? 0xFF64B5F6 : 0xFF66BB6A;
        drawGauge(graphics, THERMOMETER, x, y, each - 4, (heat - com.reiko.cars.custom.CustomCar.COLD) / 100.0F, hot);
        if (battery) {
            float charge = car.charge();
            drawGauge(graphics, BATTERY, x + each, y, each - 4, charge, charge < 0.2F ? flash ? 0xFFFF3B30 : 0xFF7A1D18 : 0xFFFDD835);
        }
        if (nitrous) {
            drawGauge(graphics, BOTTLE, x + each * (gauges - (blown ? 2 : 1)), y, each - 4, car.nitrous(), car.isBoosting() && flash ? 0xFFFFFFFF : car.spraying().isOwn() ? pressed(car.spraying().psi()) : 0xFF42A5F5);
        }
        if (blown) {
            float share = (float) (driven ? car.blower().share() : car.turbo().share());
            boolean over = share > 0.8F && (driven ? car.blower().isStraining() : stats.engine.turbo.spin > 1.0); // (faster than its wheels ought to go)
            drawGauge(graphics, SNAIL, x + each * (gauges - 1), y, each - 4, share, over ? flash ? 0xFFFF3B30 : 0xFF7A1D18 : share > 0.85F ? 0xFF4DD0E1 : 0xFF90A4AE);
        }
    }

    /** What color goes with so much pressure in a bottle: pale if it's too cold to be much use, blue if it's right, and orange and red as it gets too hot. */
    private static int pressed(double psi) {
        return psi < 700.0 ? 0xFFB3E5FC : psi < 1150.0 ? 0xFF42A5F5 : psi < 1500.0 ? 0xFFFF9800 : 0xFFFF3B30;
    }

    /** What gear it's in, and its revs: green while they'd pull well, red past the redline, and all of it flashing when it's time to shift up. */
    private static void drawRevs(GuiGraphics graphics, Font font, com.reiko.cars.custom.CustomCar car, int x, int y, boolean flash) {
        com.reiko.cars.custom.Gearbox gearbox = car.gearbox();
        int gear = gearbox.gear();
        String name = gear < 0 ? "R" : gear == 0 ? "N" : Integer.toString(gear);
        graphics.drawString(font, name, x + (8 - font.width(name)) / 2, y, gear == 0 ? 0xFF9E9E9E : gearbox.isClutchIn() ? 0xFFFFD54F : 0xFFFFFFFF, true);
        int left = x + 11;
        int length = WIDTH - 10 - 11;
        float revs = car.electricDrive().isSilent() ? 0.0F : (float) gearbox.revs();
        int redline = left + Math.round(length / REVS);
        graphics.fill(left, y, left + length, y + 7, 0xFF2A2A2A);
        graphics.fill(redline, y, left + length, y + 7, 0xFF5A1C1A);
        if (gearbox.isStalled()) {
            return;
        }
        boolean shift = revs > 0.97F;
        int color = revs > 1.02F || shift && flash ? 0xFFFF3B30 : revs > 0.85F ? 0xFFFFB300 : revs > 0.42F ? 0xFF66BB6A : 0xFF90A4AE;
        int to = left + Math.round(length * Mth.clamp(revs / REVS, 0.0F, 1.0F));
        graphics.fill(left, y, to, y + 7, color);
        for (int i = 1; i < 6; i++) {
            int tick = left + Math.round(length * i / 5.0F / REVS);
            graphics.fill(tick, y + 4, tick + 1, y + 7, 0x90000000);
        }
    }

    private static void drawGauge(GuiGraphics graphics, String[] glyph, int x, int y, int width, float full, int color) {
        drawLight(graphics, glyph, x, y - 1, color);
        int left = x + glyph[0].length() + 2;
        int length = width - glyph[0].length() - 2;
        graphics.fill(left, y, left + length, y + 4, 0xFF2A2A2A);
        if (full > 0.0F) {
            graphics.fill(left, y, left + Math.max(1, Mth.floor(length * Math.min(1.0F, full))), y + 4, color);
        }
    }

    private record Hint(Component text, int color) {
    }

    private static boolean isShowingSwitches(CarEntity car) {
        return car instanceof com.reiko.cars.custom.CustomCar custom && com.reiko.cars.wiring.Wiring.switches(custom) > 0 && com.reiko.cars.client.wiring.WiringClient.isHandy();
    }

    /** How warm it is out, and what the wipers and the heater are set to; and, for the driver, what the weather's up to that they can do something about. */
    private static void weather(Minecraft minecraft, CarEntity car, boolean driving, List<Hint> hints) {
        com.reiko.cars.climate.Glass glass = car.climate().glass();
        float air = car.climate().air();
        if (CarsClientConfig.showTemperature()) {
            net.minecraft.network.chat.MutableComponent line = com.reiko.cars.climate.Air.describe(air).copy();
            Component season = com.reiko.cars.climate.Seasons.name(minecraft.level, car.blockPosition());
            if (season != null) {
                line.append(" ").append(season);
            }
            if (glass.climate() != com.reiko.cars.climate.Glass.Climate.OFF) {
                line.append(" \u00B7 ").append(Component.translatable("hud.reikocars.climate." + glass.climate().name().toLowerCase(java.util.Locale.ROOT)));
            }
            if (car.hasWipers() && glass.wipers() != com.reiko.cars.climate.Glass.WiperSetting.AUTO) {
                line.append(" \u00B7 ").append(Component.translatable("hud.reikocars.wipers." + glass.wipers().name().toLowerCase(java.util.Locale.ROOT)));
            }
            hints.add(new Hint(line, air <= 3.0F ? 0xFFB3E5FC : air >= 35.0F ? 0xFFFFCC80 : 0xFFE0E0E0));
        }
        if (!driving) {
            return;
        }
        if (car.climate().icyAhead()) {
            hints.add(new Hint(Component.translatable("hud.reikocars.bridges_freeze"), 0xFF90CAF9));
        }
        if (car.blown().isGusty() && !car.blown().isAloft()) {
            hints.add(new Hint(Component.translatable("hud.reikocars.crosswind"), 0xFFFFD54F));
        }
        com.reiko.cars.climate.ClimateUnit unit = car.climateUnit();
        if (Math.max(glass.fog(), glass.frost()) > 0.3F && glass.climate() == com.reiko.cars.climate.Glass.Climate.OFF) {
            hints.add(new Hint(Component.translatable(unit.isNone() ? glass.frost() > glass.fog() ? "hud.reikocars.scrape" : "hud.reikocars.wipe" : "hud.reikocars.clear_windows",
                    com.reiko.cars.client.climate.ClimateKeys.CLIMATE.getTranslatedKeyMessage()), 0xFFFFD54F));
        }
        if (glass.mess() > 0.25F && car.hasWipers()) {
            hints.add(new Hint(glass.fluid() > 0.0F ? Component.translatable("hud.reikocars.wash_windshield", com.reiko.cars.client.climate.ClimateKeys.WIPERS.getTranslatedKeyMessage())
                    : Component.translatable("hud.reikocars.no_washer_fluid"), 0xFFFFD54F));
        }
        if (car instanceof com.reiko.cars.custom.CustomCar custom && com.reiko.cars.climate.Coolant.isUsedBy(custom) && custom.coolant() < 0.4F) {
            hints.add(new Hint(Component.translatable("hud.reikocars.coolant_low", Math.round(custom.coolant() * 100)), 0xFFFF8A65));
        }
    }

    /** The lines over the dashboard, nearest it first. */
    private static List<Hint> hints(Minecraft minecraft, CarEntity car) {
        List<Hint> hints = new java.util.ArrayList<>();
        if (isShowingSwitches(car)) {
            return hints; // (they'd be in each other's way)
        }
        boolean driving = car.getControllingPassenger() == minecraft.player;
        if (com.reiko.cars.client.crash.SeatBelts.isReminding(minecraft, car)) {
            hints.add(new Hint(Component.translatable("hud.reikocars.buckle_up", com.reiko.cars.client.crash.SeatBelts.KEY.getTranslatedKeyMessage()),
                    minecraft.level.getGameTime() / 10 % 2 == 0 ? 0xFFFF8A80 : 0xFFFFCDD2));
        }
        weather(minecraft, car, driving, hints);
        if (car.carType().runsRoutes()) {
            int route = car.busRoute();
            if (route > 0) {
                String next = car.nextStopName();
                hints.add(new Hint(next.isEmpty() ? Component.translatable("hud.reikocars.bus_route_only", route)
                        : Component.translatable("hud.reikocars.bus_route", route, next), 0xFF81D4FA));
            }
            if (car.stopRequested()) {
                boolean flash = (minecraft.level.getGameTime() / 8) % 2 == 0;
                hints.add(new Hint(Component.translatable("hud.reikocars.stop_requested"), flash ? 0xFFFF5252 : 0xFFFFCDD2));
            } else if (!driving) {
                hints.add(new Hint(Component.translatable("hud.reikocars.request_stop", ReikoCarsClient.HITCH.getTranslatedKeyMessage()), 0xC0FFFFFF));
            }
        }
        // What the hitch key would do here.
        Hitching.Action action = driving ? Hitching.available(car, minecraft.player) : Hitching.gun(car, minecraft.player);
        if (driving && com.reiko.cars.farm.FarmGear.isTractor(car)) {
            com.reiko.cars.client.farm.FarmKeys.hints(car, ReikoCarsClient.HITCH.getTranslatedKeyMessage(), (text, color) -> hints.add(new Hint(text, color)));
        }
        if (action != null && action != Hitching.Action.TOOL_UP && action != Hitching.Action.TOOL_DOWN) {
            hints.add(new Hint(Component.translatable("hud.reikocars.hitch." + action.name().toLowerCase(java.util.Locale.ROOT),
                    ReikoCarsClient.HITCH.getTranslatedKeyMessage()), 0xFFFFD54F));
        }
        if (com.reiko.cars.client.emergency.DutyKeys.gunning(minecraft) != null) {
            hints.add(new Hint(Component.translatable("hud.reikocars.water_gun", minecraft.options.keyAttack.getTranslatedKeyMessage()), 0xFF81D4FA));
        }
        // What the mouse buttons do, in a machine that's working.
        com.reiko.cars.construction.Machine machine = MachineControls.working(minecraft);
        if (machine != null) {
            String keys = "hud.reikocars.machine." + car.carType().id();
            boolean raised = machine.flag(com.reiko.cars.construction.Machine.RAISED);
            if (car.carType().isCrane()) {
                hints.add(machine.carrying() ? new Hint(Component.translatable(keys + ".set_down", minecraft.options.keyUse.getTranslatedKeyMessage()), 0xFFFFFFFF)
                        : new Hint(Component.translatable(keys + ".pick_up", minecraft.options.keyAttack.getTranslatedKeyMessage()), 0xFFFFFFFF));
            } else {
                hints.add(new Hint(Component.translatable(keys + (raised ? ".secondary_raised" : ".secondary"),
                        minecraft.options.keyUse.getTranslatedKeyMessage()), 0xFFFFFFFF));
                hints.add(new Hint(Component.translatable(keys + (raised ? ".primary_raised" : ".primary"),
                        minecraft.options.keyAttack.getTranslatedKeyMessage()), 0xFFFFFFFF));
            }
        }
        if (driving && car instanceof com.reiko.cars.custom.CustomCar custom && custom.stats().nitrous > 0) {
            com.reiko.cars.nitrous.Spraying spraying = custom.spraying();
            Component doing = spraying.isOwn() && custom.nitrous() > 0.0F ? com.reiko.cars.nitrous.NitrousText.doing(spraying) : null;
            if (spraying.isOwn() && custom.nitrous() > 0.0F) { // (how it stands with it, and what it's up to)
                Component stands = Component.translatable("hud.reikocars.nitrous.stands", Math.round(spraying.psi() / 10.0) * 10L, Math.round(spraying.prime() * 100.0));
                hints.add(new Hint(doing == null ? stands : Component.empty().append(stands).append("  ").append(doing), spraying.isFiring() ? spraying.isSpinning() ? 0xFFFFB74D : 0xFF42A5F5
                        : pressed(spraying.psi())));
            }
            hints.add(!custom.lendsNitrous() ? new Hint(Component.translatable("hud.reikocars.nitrous_valet"), 0xC0FFFFFF) : custom.nitrous() > 0.0F ? new Hint(Component.translatable(spraying.isOwn() && custom.stats().spray.purges ? "hud.reikocars.nitrous.purge" : "hud.reikocars.nitrous", ReikoCarsClient.NITROUS.getTranslatedKeyMessage()),
                    custom.isBoosting() ? 0xFF42A5F5 : 0xC0FFFFFF) : new Hint(Component.translatable("hud.reikocars.nitrous_empty"), 0xC0FFFFFF));
        }
        if (driving && car instanceof com.reiko.cars.custom.CustomCar truck) {
            if (truck.winch().isHooked() && !truck.winch().isHandCranked()) {
                hints.add(new Hint(Component.translatable(truck.isReeling() ? "hud.reikocars.winch_stop" : "hud.reikocars.winch",
                        ReikoCarsClient.WINCH.getTranslatedKeyMessage()), truck.isReeling() ? 0xFFFFD54F : 0xFFFFFFFF));
            }
            if (truck.duty().hasFlashers() || truck.duty().siren() != null) {
                dutyHints(hints, minecraft, truck);
            } else if (truck.build().has(com.reiko.cars.custom.PartSlot.LIGHT_BAR)) {
                hints.add(new Hint(Component.translatable("hud.reikocars.light_bar", ReikoCarsClient.SIREN.getTranslatedKeyMessage()), truck.isBarLit() ? 0xFFFFF176 : 0xC0FFFFFF));
            }
            if (truck.stats().wild.jet != null) {
                hints.add(new Hint(Component.translatable(!truck.isJetLit() ? "hud.reikocars.jet" : truck.jet().spool(1.0F) < 0.98F ? "hud.reikocars.jet_winding"
                        : "hud.reikocars.jet_lit", ReikoCarsClient.JET.getTranslatedKeyMessage(), minecraft.options.keyUp.getTranslatedKeyMessage(),
                        Math.round(truck.jet().spool(1.0F) * 100.0F)), truck.isJetLit() ? 0xFFFFA040 : 0xC0FFFFFF));
            }
            if (com.reiko.cars.wiring.Wiring.switches(truck) > 0) {
                hints.add(new Hint(Component.translatable("hud.reikocars.wired_switches", com.reiko.cars.client.wiring.WiringClient.SWITCHES.getTranslatedKeyMessage(),
                        com.reiko.cars.wiring.Wiring.switches(truck) % 10), 0xC0FFFFFF));
            }
            if (com.reiko.cars.dash.CarDash.hasScreen(truck.build()) && truck.dash().isOn()) {
                hints.add(com.reiko.cars.client.dash.DashClient.isAimedAt()
                        ? new Hint(Component.translatable("hud.reikocars.dash_screen_touch", minecraft.options.keyUse.getTranslatedKeyMessage(), com.reiko.cars.client.dash.DashClient.KEY.getTranslatedKeyMessage()), 0xFF81D4FA)
                        : new Hint(Component.translatable("hud.reikocars.dash_screen", com.reiko.cars.client.dash.DashClient.KEY.getTranslatedKeyMessage()), 0xC0FFFFFF));
            }
            com.reiko.cars.client.assist.AssistGauges.hints(truck, (text, color) -> hints.add(new Hint(text, color)));
            com.reiko.cars.client.brakes.BrakeGauges.hints(truck, (text, color) -> hints.add(new Hint(text, color)));
            shiftingHints(hints, minecraft, truck);
            suspensionHints(hints, minecraft, truck);
            openingHints(hints, truck);
            electricHints(hints, truck);
            axleHints(hints, minecraft, truck);
        }
        // And the siren key, in a police car or ambulance: lit up while they're on.
        if (car.carType().hasSiren() && driving) {
            int sirenColor = car.sirenOn() ? ((minecraft.level.getGameTime() / 4) % 2 == 0 ? 0xFFFF5252 : 0xFF448AFF) : 0xC0FFFFFF;
            hints.add(new Hint(Component.translatable("hud.reikocars.siren", ReikoCarsClient.SIREN.getTranslatedKeyMessage()), sirenColor));
        }
        return hints;
    }

    /** For a police car or the like: its lights and siren are on one key, and with the siren going the horn's its tune. */
    private static void dutyHints(List<Hint> hints, Minecraft minecraft, com.reiko.cars.custom.CustomCar car) {
        com.reiko.cars.emergency.Duty duty = car.duty();
        com.reiko.cars.emergency.Siren siren = duty.siren();
        Component key = ReikoCarsClient.SIREN.getTranslatedKeyMessage();
        boolean beat = (minecraft.level.getGameTime() / 6) % 2 == 0;
        boolean lights = duty.hasFlashers() || car.build().has(com.reiko.cars.custom.PartSlot.LIGHT_BAR);
        if (duty.isSounding() && siren.tunes.size() > 1) {
            hints.add(new Hint(Component.translatable("hud.reikocars.siren_tune", ReikoCarsClient.HORN.getTranslatedKeyMessage(), duty.tune().displayName()), 0xFFFFD54F));
        }
        if (siren != null) {
            hints.add(new Hint(Component.translatable(siren == com.reiko.cars.emergency.Siren.HAND ? "hud.reikocars.siren_crank" : lights ? "hud.reikocars.siren_hold" : "hud.reikocars.siren_only", key),
                    duty.isSounding() ? beat ? 0xFFFF5252 : 0xFF448AFF : 0xC0FFFFFF));
        }
        if (lights) {
            hints.add(new Hint(Component.translatable("hud.reikocars.flashers", key), duty.isFlashing() ? 0xFFFFF176 : 0xC0FFFFFF));
        }
    }

    /** For a manual gearbox: how to shift it, or that it can be. */
    private static void shiftingHints(List<Hint> hints, Minecraft minecraft, com.reiko.cars.custom.CustomCar car) {
        com.reiko.cars.custom.Gearbox gearbox = car.gearbox();
        if (gearbox.gears() == 0) {
            return;
        }
        if (!gearbox.byHand()) {
            if (Math.abs(car.displaySpeed()) < 0.05) { // (standing still: it's no time to be told, driving)
                hints.add(new Hint(Component.translatable("hud.reikocars.shifting", DriverControls.SHIFTING.getTranslatedKeyMessage()), 0xC0FFFFFF));
            }
            return;
        }
        boolean clutch = gearbox.mode() == com.reiko.cars.custom.Gearbox.Mode.CLUTCH;
        if (gearbox.isStalled()) {
            boolean flash = (minecraft.level.getGameTime() / 6) % 2 == 0;
            Component gas = minecraft.options.keyUp.getTranslatedKeyMessage();
            hints.add(new Hint(clutch && gearbox.gear() != 0 ? Component.translatable("hud.reikocars.stalled", DriverControls.CLUTCH.getTranslatedKeyMessage(), gas)
                    : Component.translatable("hud.reikocars.stalled_neutral", gas), flash ? 0xFFFF5252 : 0xFFFFCDD2));
            return;
        }
        hints.add(new Hint(Component.translatable(clutch ? "hud.reikocars.gears_clutch" : "hud.reikocars.gears", DriverControls.SHIFT_UP.getTranslatedKeyMessage(),
                DriverControls.SHIFT_DOWN.getTranslatedKeyMessage(), DriverControls.CLUTCH.getTranslatedKeyMessage()), clutch && gearbox.isClutchIn() ? 0xFFFFD54F : 0xC0FFFFFF));
    }

    /** For one with electric motors, standing still: how to change what they do, and how hard they brake. */
    private static void electricHints(List<Hint> hints, com.reiko.cars.custom.CustomCar car) {
        com.reiko.cars.electric.ElectricDrive drive = car.electricDrive();
        if (Math.abs(car.displaySpeed()) > 0.05) {
            return;
        }
        if (!drive.modes().isEmpty()) {
            hints.add(new Hint(Component.translatable("hud.reikocars.drive_mode", DriverControls.DRIVE_MODE.getTranslatedKeyMessage(), drive.mode().displayName()), 0xC0FFFFFF));
        }
        if (drive.isElectrified()) {
            hints.add(new Hint(Component.translatable("hud.reikocars.regen", DriverControls.REGEN_MORE.getTranslatedKeyMessage(),
                    DriverControls.REGEN_LESS.getTranslatedKeyMessage(), drive.braking().displayName()), 0xC0FFFFFF));
        }
    }

    /** For one whose wheels all turn, or that has an axle it can lift: which way they do now, and how to change it. */
    private static void axleHints(List<Hint> hints, Minecraft minecraft, com.reiko.cars.custom.CustomCar car) {
        com.reiko.cars.axles.SteerMode mode = car.steerMode();
        boolean still = Math.abs(car.displaySpeed()) <= 0.05;
        if (car.stats().axles.hasModes() && (still || mode != com.reiko.cars.axles.SteerMode.ROAD)) {
            hints.add(new Hint(Component.translatable("hud.reikocars.steer_mode", com.reiko.cars.client.axles.AxleKeys.MODE.getTranslatedKeyMessage(), mode.displayName()),
                    mode == com.reiko.cars.axles.SteerMode.ROAD ? 0xC0FFFFFF : 0xFFFFD54F));
            if (mode.isOnTheSpot()) {
                hints.add(new Hint(Component.translatable(mode == com.reiko.cars.axles.SteerMode.SPIN ? "hud.reikocars.spin" : "hud.reikocars.sidle",
                        minecraft.options.keyLeft.getTranslatedKeyMessage(), minecraft.options.keyRight.getTranslatedKeyMessage()), 0xFFFFD54F));
            }
        }
        if (car.stats().axles.lifts() != 0 && still) {
            hints.add(new Hint(Component.translatable("hud.reikocars.lift_axles", com.reiko.cars.client.axles.AxleKeys.LIFT.getTranslatedKeyMessage()), car.liftedAxles() != 0 ? 0xFFFFD54F : 0xC0FFFFFF));
        }
    }

    /** For a top, headlights that hide or a wing that moves, standing still: what works them. */
    private static void openingHints(List<Hint> hints, com.reiko.cars.custom.CustomCar car) {
        if (Math.abs(car.displaySpeed()) > 0.05) {
            return;
        }
        com.reiko.cars.custom.OpenState open = car.openings();
        if (open.has(com.reiko.cars.custom.Leaf.Opens.TOP)) {
            boolean folds = car.build().part(com.reiko.cars.custom.PartSlot.ROOF).isConvertible();
            hints.add(new Hint(Component.translatable(folds ? "hud.reikocars.top" : "hud.reikocars.sunroof", DriverControls.TOP.getTranslatedKeyMessage()), 0xC0FFFFFF));
        }
        if (open.has(com.reiko.cars.custom.Leaf.Opens.LIGHT_L)) {
            hints.add(new Hint(Component.translatable("hud.reikocars.pop_ups", DriverControls.POP_UPS.getTranslatedKeyMessage()), 0xC0FFFFFF));
        }
        if (open.has(com.reiko.cars.custom.Leaf.Opens.WING)) {
            hints.add(new Hint(Component.translatable("hud.reikocars.wing", DriverControls.WING.getTranslatedKeyMessage()), open.isWingHeld() ? 0xFFFFD54F : 0xC0FFFFFF));
        }
    }

    /** For air suspension and hydraulics: the switches, and what they do while they're in hand. */
    private static void suspensionHints(List<Hint> hints, Minecraft minecraft, com.reiko.cars.custom.CustomCar car) {
        if (!car.stance().moves()) {
            return;
        }
        boolean hops = car.stance().hops();
        Component bounce = DriverControls.BOUNCE.getTranslatedKeyMessage();
        if (!DriverControls.isSwitching()) {
            hints.add(new Hint(Component.translatable(hops ? "hud.reikocars.hydraulics" : "hud.reikocars.air", DriverControls.SUSPENSION.getTranslatedKeyMessage(), bounce), 0xC0FFFFFF));
            return;
        }
        if (hops) {
            hints.add(new Hint(Component.translatable("hud.reikocars.switches.hop", bounce), 0xFFFFD54F));
        }
        hints.add(new Hint(Component.translatable("hud.reikocars.switches.drop", bounce), 0xFFFFD54F));
        hints.add(new Hint(Component.translatable("hud.reikocars.switches.raise"), 0xFFFFD54F));
        hints.add(new Hint(Component.translatable("hud.reikocars.switches.lean", minecraft.options.keyUp.getTranslatedKeyMessage(), minecraft.options.keyLeft.getTranslatedKeyMessage(),
                minecraft.options.keyDown.getTranslatedKeyMessage(), minecraft.options.keyRight.getTranslatedKeyMessage()), 0xFFFFD54F));
    }

    /** How far up the action bar goes to clear the lines over the dashboard, when the dashboard sits beside the hotbar. */
    public static int actionBarRaise(Minecraft minecraft, CarEntity car) {
        if (isShowingSwitches(car)) {
            return com.reiko.cars.wiring.Wiring.switches((com.reiko.cars.custom.CustomCar) car) > 5 ? 62 : 36;
        }
        int lines = hints(minecraft, car).size();
        return lines <= 1 ? 14 : 3 + 11 * lines;
    }

    /**
     * Whether the dashboard clears the hotbar, the health and food bars over it, and the hotbar's attack indicator, beside
     * them. (Its key hints sit higher up, above all of those.)
     */
    public static boolean fitsBesideHotbar(Minecraft minecraft, int guiWidth) {
        int hotbarRight = guiWidth / 2 + 91;
        if (minecraft.options.attackIndicator().get() == net.minecraft.client.AttackIndicatorStatus.HOTBAR) {
            hotbarRight += 24;
        }
        return guiWidth - MARGIN - WIDTH > hotbarRight + 2;
    }

    /** How far down the top right corner the game's status effect icons reach, in rows of 25: 0, 1 or 2. */
    private static int effectRows(Minecraft minecraft) {
        boolean good = false;
        boolean bad = false;
        for (net.minecraft.world.effect.MobEffectInstance effect : minecraft.player.getActiveEffects()) {
            if (effect.showIcon()) {
                if (effect.getEffect().value().isBeneficial()) {
                    good = true;
                } else {
                    bad = true;
                }
            }
        }
        return bad ? 2 : good ? 1 : 0; // the game draws harmful ones on the second row even with no beneficial ones
    }
}
