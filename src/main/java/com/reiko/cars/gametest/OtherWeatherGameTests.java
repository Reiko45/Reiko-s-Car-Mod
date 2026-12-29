package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.climate.Air;
import com.reiko.cars.climate.Glass;
import com.reiko.cars.climate.Season;
import com.reiko.cars.climate.Seasons;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.weather.Blown;
import com.reiko.cars.weather.Outside;
import com.reiko.cars.weather.RoadWeather;
import com.reiko.cars.weather.RoadWeather.Condition;
import com.reiko.cars.weather.Sky;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Cars in another mod's weather. The first few are what a gale, hail, sleet and sand do to a car, wherever they come from; the rest only have
 * something to try with Reiko's Terrain and Weather there: {@code ./gradlew runGameTestServer -PweatherMod}.
 */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class OtherWeatherGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    private static final Sky HAIL = new Sky(0.0F, 0.2F, 0.35F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F);
    private static final Sky SLEET = new Sky(0.0F, 0.35F, 0.25F, 0.0F, 0.0F, 0.8F, 0.0F, 0.0F);
    private static final Sky SAND = new Sky(0.0F, 0.82F, 0.9F, 0.0F, 0.0F, 0.0F, 1.2F, 0.0F);
    private static final Sky FOG = new Sky(0.0F, 0.78F, 0.02F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

    private OtherWeatherGameTests() {
    }

    private static Block block(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Outside.TERRAIN_AND_WEATHER, name));
    }

    // ---- what it does, wherever it comes from ----

    /** The lighter it is, and the taller, the more the wind has it; and it takes a stronger tornado to pick up a bus than a hatchback. */
    @GameTest(template = EMPTY)
    public static void theWindMindsWeight(GameTestHelper helper) {
        check(helper, Blown.shove(0.25F, 1500.0, 1.6) == 0.0, "a breeze is nothing to a car");
        double car = Blown.shove(0.75F, 1500.0, 1.6);
        check(helper, car > 0.01 && car < 0.03, "a windy day's a nudge: " + car);
        check(helper, Blown.shove(0.75F, 1500.0, 2.6) > car * 1.4 && Blown.shove(0.75F, 300.0, 1.4) > car * 1.8, "a van and a motorcycle are blown about");
        check(helper, Blown.shove(0.75F, 15_000.0, 3.4) < car * 0.3 && Blown.shove(1.0F, 1500.0, 1.6) > car * 1.4, "a loaded truck isn't, and a hurricane's worse");
        check(helper, Blown.isFelt(car) && Blown.isFelt(Blown.shove(0.75F, 3500.0, 2.6)) && !Blown.isFelt(Blown.shove(0.45F, 1500.0, 1.6))
                && !Blown.isFelt(Blown.shove(0.75F, 15_000.0, 3.4)), "and the dashboard says so, when it matters");
        double[] lifts = {Blown.lifts(250.0), Blown.lifts(1500.0), Blown.lifts(2500.0), Blown.lifts(12_000.0), Blown.lifts(40_000.0)};
        check(helper, lifts[0] < 0.6 && lifts[1] > 1.0 && lifts[1] < 2.0 && lifts[2] > lifts[1] && lifts[3] > 3.0 && lifts[3] < 4.0 && lifts[4] > 4.5,
                "what lifts what: " + java.util.Arrays.toString(lifts));
        helper.succeed();
    }

    /** Hail leaves a car that's out in it pocked, but never wrecked, and one with a roof over it alone. */
    @GameTest(template = YARD, skyAccess = true)
    public static void hailLeavesDents(GameTestHelper helper) {
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        for (int i = 0; i < 300; i++) { // (five minutes of it)
            car.blown().hail(HAIL.hail());
        }
        float body = car.condition().body();
        CarDamage damage = car.condition().damage();
        check(helper, damage.worstDent() > 0.05F && body < 1.0F && body > 0.8F, "dented, not wrecked: " + damage.worstDent() + ", " + body);
        for (int i = 0; i < 6000; i++) {
            car.blown().hail(HAIL.hail());
        }
        damage = car.condition().damage();
        check(helper, damage.worstDent() < 0.25F && car.condition().body() > 0.7F, "there's an end to it: " + damage.worstDent() + ", " + car.condition().body());
        check(helper, damage.damagedWindows() > 0 && damage.window(CarDamage.WINDSHIELD) != CarDamage.SHATTERED, "cracked windows, not smashed ones");
        car.discard();
        CarEntity under = CarGameTests.car(helper, CarType.SEDAN);
        for (int x = 1; x < 8; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, 5, z), Blocks.OAK_PLANKS);
            }
        }
        for (int i = 0; i < 300; i++) {
            under.blown().hail(HAIL.hail());
        }
        check(helper, under.condition().body() == 1.0F && under.condition().damage().isNone(), "not a mark on one under a roof");
        double much = CarsConfig.HAIL_DENTS.get();
        CarsConfig.HAIL_DENTS.set(0.0);
        for (int x = 1; x < 8; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, 5, z), Blocks.AIR);
            }
        }
        for (int i = 0; i < 300; i++) {
            under.blown().hail(HAIL.hail());
        }
        CarsConfig.HAIL_DENTS.set(much);
        check(helper, under.condition().damage().isNone(), "nor with it turned off");
        helper.succeed();
    }

    /** Freezing rain sets on the windshield while it's being driven, where the heater can keep up with it; sand and dust dirty it; and fog gets in. */
    @GameTest(template = YARD, skyAccess = true)
    public static void sleetSandAndFogOnTheGlass(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        car.setFuel(car.tankCapacity());
        player.startRiding(car, true);
        car.climate().setWipers(Glass.WiperSetting.OFF);
        sit(car, SLEET, -2.0F, 90, 5.0);
        float frost = car.climate().frost();
        check(helper, frost > 0.6F, "frozen over at speed, in a minute and a half: " + frost);
        car.climate().set(0.0F, 0.0F, 0.0F, 0.0F);
        sit(car, null, -2.0F, 90, 5.0);
        check(helper, car.climate().frost() < 0.05F, "not without the sleet: " + car.climate().frost());
        sit(car, SLEET, 8.0F, 30, 5.0);
        check(helper, car.climate().frost() < 0.05F, "nor in the warm");
        car.climate().set(0.0F, 0.0F, 0.0F, 0.0F);
        for (int i = 0; i < 60; i++) { // (a minute of a sandstorm)
            car.climate().setSky(SAND, 40);
            car.tickCount = 20 * (i + 1);
            com.reiko.cars.wash.Dirt.tick(car, 0.0, false);
        }
        car.climate().tick(0.0);
        check(helper, car.dirt() > 0.05F && car.climate().glass().mess() > 0.2F, "sand all over it: " + car.dirt() + ", " + car.climate().glass().mess());
        car.climate().set(0.0F, 0.0F, 0.0F, 0.0F);
        sit(car, null, 14.0F, 60, 5.0);
        float before = car.climate().glass().fog();
        sit(car, FOG, 14.0F, 60, 5.0);
        check(helper, car.climate().glass().fog() > before + 0.2F, "fog gets in: " + before + ", " + car.climate().glass().fog());
        car.climate().setSky(FOG, 40);
        check(helper, RoadWeather.wantsLights(car) && !RoadWeather.precipitation(car), "and the lights come on");
        car.climate().setSky(null, 40);
        check(helper, !RoadWeather.wantsLights(car), "and go off");
        leave(helper, player);
        helper.succeed();
    }

    /** {@code seconds} of what's on its windows, under {@code sky}, at {@code degrees}, going {@code moved} blocks each time. */
    private static void sit(CarEntity car, Sky sky, float degrees, int seconds, double moved) {
        for (int i = 0; i < seconds * 2; i++) {
            car.climate().setAir(degrees, 40);
            car.climate().setSky(sky, 40);
            car.climate().step(moved);
        }
        car.climate().tick(0.0);
    }

    // ---- Reiko's Terrain and Weather ----

    /** It's one year and one temperature, whichever mod's asked; unless they've been told to keep to themselves. */
    @GameTest(template = EMPTY, skyAccess = true)
    public static void oneCalendarBetweenThem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        if (!Outside.isInstalled()) {
            check(helper, !Outside.isShared() && Float.isNaN(Outside.air(level, pos)) && Outside.sky(level, pos) == null
                    && (Outside.season(level) == null || Outside.hasYear()), "nobody else's weather");
            helper.succeed();
            return;
        }
        check(helper, Outside.isShared(), "it's the other mod's weather");
        if (net.neoforged.fml.ModList.get().isLoaded(Outside.SERENE_SEASONS)) {
            helper.succeed(); // (then the year's neither's: see SereneSeasonsGameTests)
            return;
        }
        for (Season season : Season.values()) {
            TheOtherMod.in(level, season, () -> {
                check(helper, Seasons.of(level) == season, "it's " + season + " by both of them, not " + Seasons.of(level));
                check(helper, !Seasons.snowsIn(level, level.getBiome(pos).value()), "and the snow's the other's to lay");
                near(helper, Air.at(level, pos), TheOtherMod.air(level, pos), "as warm as the thermometer says");
            });
        }
        float[] year = new float[4];
        for (Season season : Season.values()) {
            TheOtherMod.in(level, season, () -> year[season.ordinal()] = Air.at(level, pos));
        }
        check(helper, year[1] > year[0] && year[0] > year[3] && year[2] > year[3], "warm in summer and cold in winter: " + java.util.Arrays.toString(year));
        CarsConfig.TERRAIN_AND_WEATHER.set(false);
        boolean alone = !Outside.isShared() && Outside.sky(level, pos) == null;
        CarsConfig.TERRAIN_AND_WEATHER.set(true);
        check(helper, alone, "each to its own, turned off");
        helper.succeed();
    }

    /** One of its storms can be over a car while it's dry everywhere else: wet roads, thunder, snow, hail and wind all go by what's overhead. */
    @GameTest(template = YARD, skyAccess = true)
    public static void stormsAreWhereTheyAre(GameTestHelper helper) {
        if (!Outside.isInstalled()) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        car.setOnGround(true);
        BlockPos at = car.blockPosition();
        check(helper, !level.isRaining(), "dry, as the world goes");
        car.climate().setSky(null, 0);
        check(helper, RoadWeather.at(car) == Condition.DRY && !RoadWeather.precipitation(car), "and here");
        TheOtherMod.under(level, at, "THUNDERSTORM", () -> {
            look(car);
            check(helper, RoadWeather.at(car) == Condition.STORM && RoadWeather.precipitation(car) && RoadWeather.isStorming(car), "a storm over it: " + RoadWeather.at(car));
            check(helper, car.climate().sky().wind() > 0.3F && !level.isRaining(), "with wind: " + car.climate().sky());
        });
        TheOtherMod.under(level, at, "RAIN", () -> {
            look(car);
            check(helper, RoadWeather.at(car) == Condition.WET, "only rain: " + RoadWeather.at(car));
        });
        TheOtherMod.under(level, at, "HAIL", () -> {
            look(car);
            check(helper, car.climate().sky().hail() > 0.8F, "hail: " + car.climate().sky());
        });
        TheOtherMod.under(level, at, "ICE_STORM", () -> {
            look(car);
            check(helper, car.climate().sky().sleet() > 0.6F, "freezing rain: " + car.climate().sky());
        });
        TheOtherMod.under(level, at, "VOLCANIC_ASH", () -> {
            look(car);
            check(helper, car.climate().sky().ash() > 0.3F && RoadWeather.wantsLights(car) && RoadWeather.at(car) == Condition.DRY, "ash: " + car.climate().sky());
        });
        TheOtherMod.under(level, at.offset(3000, 0, 0), "THUNDERSTORM", () -> {
            look(car);
            check(helper, RoadWeather.at(car) == Condition.DRY && !RoadWeather.isStorming(car), "a storm somewhere else is somewhere else");
        });
        look(car);
        check(helper, RoadWeather.at(car) == Condition.DRY, "over");
        helper.succeed();
    }

    private static void look(CarEntity car) {
        car.climate().setSky(null, 0); // (look again)
    }

    /** What it leaves on the ground is what it looks like: a road that's glazed over is ice, slush is snow, and its mud's mud. */
    @GameTest(template = YARD, skyAccess = true)
    public static void itsGroundUnderTheWheels(GameTestHelper helper) {
        if (!Outside.isInstalled()) {
            helper.succeed();
            return;
        }
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 12; z++) {
                helper.setBlock(new BlockPos(x, 0, z), ModBlocks.ASPHALT.get());
            }
        }
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        car.setOnGround(true);
        Vec3 stands = car.position();
        Object[][] all = {{"ice_glaze", 1.0 / 16.0, Condition.ICE}, {"frozen_puddle", 1.0 / 16.0, Condition.ICE}, {"puddle", 0.0, Condition.WET}, {"slush", 0.0, Condition.SNOW},
                {"snow_crust", 0.0, Condition.SNOW}, {"dusty_snow", 0.0, Condition.SNOW}, {"hailstones", 0.0, Condition.SNOW}, {"volcanic_ash", 0.0, Condition.DRY}};
        for (Object[] each : all) {
            Block block = block((String) each[0]);
            check(helper, block != Blocks.AIR, "there's " + each[0]);
            for (int x = 1; x < 8; x++) {
                for (int z = 0; z < 5; z++) {
                    helper.getLevel().setBlock(helper.absolutePos(new BlockPos(x, 1, z)), block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
            car.setPos(stands.add(0.0, (double) each[1], 0.0));
            check(helper, RoadWeather.at(car) == each[2], each[0] + " is " + RoadWeather.at(car));
            check(helper, RoadWeather.film(car, 0.6F) > 0.9F == (each[2] == Condition.ICE), "how slippery " + each[0] + " is: " + RoadWeather.film(car, 0.6F));
            check(helper, car.isOnRoad(), "and it's still a road under " + each[0]);
        }
        for (int x = 1; x < 8; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.AIR);
            }
        }
        // What it does under a wheel.
        double[] sinks = new double[4];
        String[] grounds = {"soft_mud", "tar", "quaking_mat", "black_sand"};
        for (int i = 0; i < grounds.length; i++) {
            BlockPos at = helper.absolutePos(new BlockPos(8, 0, 8));
            helper.getLevel().setBlock(at.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            helper.getLevel().setBlock(at, block(grounds[i]).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            sinks[i] = com.reiko.cars.offroad.Terrain.under(helper.getLevel(), Vec3.atBottomCenterOf(at.above()), 0.5, 1.0, com.reiko.cars.offroad.Tread.of(car)).wheel().depth();
        }
        check(helper, sinks[0] > 0.1 && sinks[1] > sinks[0] && sinks[2] > sinks[0] && sinks[3] > 0.0 && sinks[3] < sinks[0], "how deep: " + java.util.Arrays.toString(sinks));
        helper.succeed();
    }

    /** People in a car that's shut are out of the hail, and as warm as it is in there. */
    @GameTest(template = YARD, skyAccess = true)
    public static void aCarIsShelter(GameTestHelper helper) {
        if (!Outside.isInstalled()) {
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        var villager = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 5)); // (somebody who's just joined can't be hurt)
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        CarEntity open = CarGameTests.car(helper, CarType.CONVERTIBLE);
        open.setPos(open.position().add(0.0, 0.0, 8.0));
        TheOtherMod.under(level, car.blockPosition(), "HAIL", () -> {
            float outside = TheOtherMod.hurts(villager, 600);
            check(helper, outside > 0.0F, "hail hurts: " + outside);
            villager.startRiding(car, true);
            check(helper, TheOtherMod.hurts(villager, 600) == 0.0F, "not in a car");
            villager.startRiding(open, true);
            check(helper, TheOtherMod.hurts(villager, 600) > 0.0F, "but it does with the top down");
            villager.discard();
        });
        player.startRiding(car, true);
        car.setFuel(car.tankCapacity());
        long time = level.getDayTime();
        level.setDayTime(0); // (at noon even a blizzard's hardly colder than this, and when a test gets its turn is chance)
        TheOtherMod.under(level, car.blockPosition(), "BLIZZARD", () -> {
            car.climate().setClimate(Glass.Climate.WARM);
            sit(car, null, -15.0F, 240, 0.0);
            float felt = TheOtherMod.felt(player);
            near(helper, felt, car.climate().cabin(), "as warm as the cabin");
            check(helper, felt > 5.0F, "the heater keeps them warm in a blizzard: " + felt);
            player.stopRiding();
            // (At midnight: the sun's worth ten degrees, and other tests leave the clock wherever they like.)
            level.setDayTime(18000);
            float outside = TheOtherMod.felt(player);
            check(helper, outside < felt - 5.0F, "and it's cold out there: " + outside);
        });
        level.setDayTime(time);
        leave(helper, player);
        helper.succeed();
    }

    /** A weak tornado shakes a car; a strong one has it off the ground, and it comes down hard. */
    @GameTest(template = YARD, skyAccess = true)
    public static void tornadoesPickUpWhatTheyCan(GameTestHelper helper) {
        if (!Outside.isInstalled()) {
            helper.succeed();
            return;
        }
        CarEntity sedan = CarGameTests.car(helper, CarType.SEDAN);
        CarEntity bus = CarGameTests.car(helper, CarType.CITY_BUS);
        bus.setPos(bus.position().add(0.0, 0.0, 9.0));
        double[] rose = new double[4];
        CarEntity[] cars = {sedan, sedan, bus, bus};
        int[] ratings = {0, 4, 2, 5};
        for (int i = 0; i < cars.length; i++) {
            CarEntity car = cars[i];
            Vec3 stood = car.position();
            var tornado = TheOtherMod.tornado(helper.getLevel(), stood.add(6.0, 0.0, 0.0), ratings[i]);
            check(helper, TheOtherMod.leavesAlone(tornado, car), "it doesn't throw cars about by itself");
            for (int tick = 0; tick < 30; tick++) {
                car.tick();
                rose[i] = Math.max(rose[i], car.getY() - stood.y);
            }
            check(helper, car.position().distanceTo(stood) > 0.05, "it's moved, by an EF" + ratings[i] + ": " + car.position().distanceTo(stood));
            tornado.discard();
            if (rose[i] > 1.0) {
                check(helper, car.blown().isAloft(), "it's flying");
                float body = car.condition().body();
                for (int tick = 0; tick < 200 && car.blown().isAloft(); tick++) {
                    car.tick();
                }
                check(helper, !car.blown().isAloft() && car.condition().body() < body, "and it comes down hard: " + body + ", " + car.condition().body());
            }
            car.blown().tick();
            car.setPos(stood);
            car.stopDead();
            car.setOnGround(true);
            car.blown().tick();
            check(helper, !car.blown().isAloft(), "and down");
        }
        check(helper, rose[0] < 0.2 && rose[1] > 1.5 && rose[2] < 0.2 && rose[3] > 0.5, "how high: " + java.util.Arrays.toString(rose));
        helper.succeed();
    }
}
