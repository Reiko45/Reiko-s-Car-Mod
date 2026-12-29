package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.climate.Air;
import com.reiko.cars.climate.CarClimate;
import com.reiko.cars.climate.Season;
import com.reiko.cars.climate.Seasons;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.weather.Outside;
import com.reiko.cars.weather.RoadWeather;
import com.reiko.cars.weather.RoadWeather.Condition;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Cars in Serene Seasons' year. There's only something to try with that mod there: {@code ./gradlew runGameTestServer -PsereneSeasons}, and {@code -PweatherMod} too for all three. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SereneSeasonsGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";

    private SereneSeasonsGameTests() {
    }

    private static boolean isAway(GameTestHelper helper) {
        if (net.neoforged.fml.ModList.get().isLoaded(Outside.SERENE_SEASONS)) {
            return false;
        }
        helper.succeed();
        return true;
    }

    private static String key(Component name) {
        return name != null && name.getContents() instanceof TranslatableContents words ? words.getKey() : String.valueOf(name);
    }

    /** Whatever twelfth of the year it's in, cars are in it too, by the name on its calendar; and this mod's own year and snow stand aside. */
    @GameTest(template = EMPTY, skyAccess = true)
    public static void sereneSeasonsHasTheYear(GameTestHelper helper) {
        if (isAway(helper)) {
            return;
        }
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        check(helper, Outside.hasYear(), "it's another mod's year");
        check(helper, TheSereneMod.YEAR.size() == 12, "a year of twelve");
        for (String when : TheSereneMod.YEAR) {
            TheSereneMod.in(level, when, 2.0F, () -> {
                if (!Outside.isShared()) { // (the weather mod only looks at the calendar now and then)
                    check(helper, Seasons.of(level) == Season.valueOf(when.substring(when.indexOf('_') + 1)), when + ", not " + Seasons.of(level));
                }
                check(helper, key(Seasons.name(level, pos)).equals("desc.sereneseasons." + when.toLowerCase(java.util.Locale.ROOT)), "by name: " + Seasons.name(level, pos));
                check(helper, !Seasons.snowsIn(level, level.getBiome(pos).value()), "and the snow's its own to lay");
            });
        }
        Season.Rule before = CarsConfig.SEASONS.get();
        CarsConfig.SEASONS.set(Season.Rule.OFF);
        boolean none = Seasons.of(level) == null && Seasons.name(level, pos) == null && Seasons.warmer(level, pos, 18.0F) == 0.0F;
        CarsConfig.SEASONS.set(before);
        check(helper, none, "and none at all, if that's what the settings say");
        helper.succeed();
    }

    /** Where and when it snows, and ponds freeze, it's freezing by the dashboard; nowhere else, and at no other time. */
    @GameTest(template = EMPTY)
    public static void itsFreezingWhenSerenesPondsFreeze(GameTestHelper helper) {
        if (isAway(helper)) {
            return;
        }
        ServerLevel level = helper.getLevel();
        List<String> not = TheSereneMod.disagreements(level);
        check(helper, not.isEmpty(), "they don't agree about " + not);
        float spring = TheSereneMod.degrees(level, "plains", "MID_SPRING", 2.0F);
        float summer = TheSereneMod.degrees(level, "plains", "MID_SUMMER", 2.0F);
        float fall = TheSereneMod.degrees(level, "plains", "MID_AUTUMN", 2.0F);
        float winter = TheSereneMod.degrees(level, "plains", "MID_WINTER", 2.0F);
        check(helper, summer > spring + 4.0F && spring > fall + 2.0F && fall > winter + 10.0F && winter > -12.0F, "the plains: " + spring + ", " + summer + ", " + fall + ", " + winter);
        float before = TheSereneMod.degrees(level, "plains", "LATE_AUTUMN", 7.9F);
        float turns = TheSereneMod.degrees(level, "plains", "EARLY_WINTER", 0.5F);
        check(helper, turns < before - 3.0F && turns > winter + 3.0F, "it takes a day to turn: " + before + ", " + turns + ", " + winter);
        check(helper, TheSereneMod.degrees(level, "river", "MID_WINTER", 2.0F) < 0.0F, "bridges freeze over rivers that don't");
        check(helper, TheSereneMod.degrees(level, "desert", "MID_WINTER", 2.0F) > 30.0F && TheSereneMod.degrees(level, "jungle", "MID_WINTER", 2.0F) > 20.0F, "there's no winter in the tropics");
        helper.succeed();
    }

    /** What comes down on a car in its winter is snow, on roads and roofs; the same weather in its summer is rain. */
    @GameTest(template = YARD, skyAccess = true)
    public static void carsDriveInSerenesSnow(GameTestHelper helper) {
        if (isAway(helper)) {
            return;
        }
        ServerLevel level = helper.getLevel();
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        car.setOnGround(true);
        BlockPos pos = car.blockPosition().above(2);
        float before = level.getRainLevel(1.0F);
        level.setRainLevel(1.0F);
        try {
            TheSereneMod.in(level, "MID_WINTER", 2.0F, () -> {
                check(helper, Seasons.precipitation(level, pos) == Biome.Precipitation.SNOW && RoadWeather.snowingAt(level, pos) && !RoadWeather.rainingAt(level, pos), "it's snowing");
                check(helper, RoadWeather.at(car) == Condition.SNOW && RoadWeather.precipitation(car), "on the road: " + RoadWeather.at(car));
                float air = Air.at(level, pos);
                check(helper, air <= -1.0F && air > -25.0F, "and freezing: " + air);
                check(helper, CarClimate.lost(Upgrades.Tires.STOCK, air) > 0.05 && CarClimate.lost(Upgrades.Tires.WINTER, air) == 0.0, "which is what winter tires are for");
                check(helper, com.reiko.cars.wash.Dirt.rainedOn(car) == false, "snow doesn't wash it");
            });
            TheSereneMod.in(level, "MID_SUMMER", 2.0F, () -> {
                check(helper, Seasons.precipitation(level, pos) == Biome.Precipitation.RAIN && !RoadWeather.snowingAt(level, pos) && RoadWeather.rainingAt(level, pos), "it's raining");
                Condition road = RoadWeather.at(car);
                check(helper, road == Condition.WET || road == Condition.STORM, "on the road: " + road);
                check(helper, Air.at(level, pos) > 5.0F, "in the warm: " + Air.at(level, pos));
            });
        } finally {
            level.setRainLevel(before);
        }
        car.discard();
        helper.succeed();
    }

    /** With the weather mod as well: a storm of its own that's only over here wets the road, or whitens it; and its winter's as cold as it looks. */
    @GameTest(template = YARD, skyAccess = true)
    public static void allThreeGetOn(GameTestHelper helper) {
        if (isAway(helper)) {
            return;
        }
        if (!Outside.isInstalled()) {
            check(helper, !Outside.isShared() && Float.isNaN(Outside.air(helper.getLevel(), helper.absolutePos(BlockPos.ZERO))), "only the year's another mod's");
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        car.setOnGround(true);
        BlockPos pos = car.blockPosition().above(2);
        check(helper, !level.isRaining(), "dry, as the world goes");
        float[] air = new float[2];
        TheSereneMod.in(level, "MID_SUMMER", 2.0F, () -> air[0] = Air.at(level, pos));
        TheSereneMod.in(level, "MID_WINTER", 2.0F, () -> air[1] = Air.at(level, pos));
        check(helper, air[1] < air[0] - 9.0F, "colder in winter than in summer: " + air[1] + ", " + air[0]);
        TheOtherMod.under(level, car.blockPosition(), "RAIN", () -> {
            TheSereneMod.in(level, "MID_SUMMER", 2.0F, () -> {
                car.climate().setSky(null, 0);
                check(helper, RoadWeather.at(car) == Condition.WET && RoadWeather.precipitation(car), "a shower over it: " + RoadWeather.at(car));
            });
            TheSereneMod.in(level, "MID_WINTER", 2.0F, () -> {
                car.climate().setSky(null, 0);
                check(helper, RoadWeather.at(car) == Condition.SNOW && Air.at(level, pos) <= -1.0F, "a snow shower: " + RoadWeather.at(car) + ", " + Air.at(level, pos));
            });
        });
        car.discard();
        helper.succeed();
    }
}
