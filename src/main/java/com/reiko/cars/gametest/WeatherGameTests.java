package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.climate.Air;
import com.reiko.cars.climate.CarClimate;
import com.reiko.cars.climate.Chains;
import com.reiko.cars.climate.ClimateUnit;
import com.reiko.cars.climate.Coolant;
import com.reiko.cars.climate.Glass;
import com.reiko.cars.climate.Season;
import com.reiko.cars.climate.Seasons;
import com.reiko.cars.climate.WinterSnow;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModAttachments;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.weather.Outside;
import com.reiko.cars.weather.RoadWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The weather, and what the year does with it: seasons, tires in the cold, chains, what's on the windows, and what's in the radiator. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class WeatherGameTests {
    private static final String EMPTY = "empty";
    /** (10 blocks wide and 34 long.) */
    private static final String YARD = "yard";

    private WeatherGameTests() {
    }

    /** Does {@code step} with it always being one season, or with whatever {@code rule} says. (Nothing else gets to see it. And it's this mod's year, whoever else has one.) */
    private static void with(Season.Rule rule, Runnable step) {
        Season.Rule before = CarsConfig.SEASONS.get();
        CarsConfig.SEASONS.set(rule);
        try {
            Outside.without(step);
        } finally {
            CarsConfig.SEASONS.set(before);
        }
    }

    /** The same with something coming down. */
    private static void raining(ServerLevel level, Runnable step) {
        float before = level.getRainLevel(1.0F);
        level.setRainLevel(1.0F);
        try {
            Outside.without(step);
        } finally {
            level.setRainLevel(before);
        }
    }

    private static Biome biome(GameTestHelper helper, ResourceKey<Biome> key) {
        return helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(key);
    }

    /** A custom car of the usual sort, with {@code parts} on it instead of what it had. */
    private static CustomCar custom(GameTestHelper helper, CarType type, String... parts) {
        CustomCar car = (CustomCar) CarGameTests.car(helper, type);
        car.setBuild(fitted(Examples.of(type), parts));
        car.setFuel(car.tankCapacity());
        car.setCharge(1.0F);
        return car;
    }

    private static Build fitted(Build build, String... parts) {
        for (String part : parts) {
            var added = CustomParts.get(part);
            for (PartSlot slot : PartSlot.of(added.kind())) {
                build = build.with(slot, Fitted.tight(added));
            }
        }
        return build;
    }

    /** {@code seconds} of what's on its windows, at {@code degrees}. */
    private static void sit(CarEntity car, float degrees, int seconds) {
        car.climate().setAir(degrees, 40);
        for (int i = 0; i < seconds * 2; i++) {
            car.climate().step(0.0);
        }
        car.climate().tick(0.0);
    }

    /** {@code seconds} of hard driving at {@code degrees}. */
    private static void work(CarEntity car, float degrees, int seconds) {
        Vec3 way = car.forward().scale(car.topSpeed());
        for (int i = 0; i < seconds * 20; i++) {
            car.climate().setAir(degrees, 40);
            car.setPos(i % 8 < 4 ? car.position().add(way) : car.position().subtract(way));
            car.setFuel(car.tankCapacity());
            car.tickCount++;
            car.tick();
            if (car instanceof CustomCar custom) {
                custom.setService(com.reiko.cars.service.Service.NEW); // (nothing goes wrong with it meanwhile, but for the weather)
            }
        }
    }

    // ---- the year ----

    /** A week of each, by the world's own days. */
    @GameTest(template = EMPTY)
    public static void theYearGoesRound(GameTestHelper helper) {
        check(helper, Seasons.at(0, 7) == Season.SPRING && Seasons.at(6, 7) == Season.SPRING && Seasons.at(7, 7) == Season.SUMMER, "a week of spring, and it's summer");
        check(helper, Seasons.at(14, 7) == Season.AUTUMN && Seasons.at(21, 7) == Season.WINTER && Seasons.at(28, 7) == Season.SPRING, "and round again");
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        float[] warm = new float[5];
        for (Season.Rule rule : new Season.Rule[] {Season.Rule.SPRING, Season.Rule.SUMMER, Season.Rule.AUTUMN, Season.Rule.WINTER, Season.Rule.OFF}) {
            with(rule, () -> {
                warm[rule.ordinal() - 1] = Air.at(level, pos);
                check(helper, rule == Season.Rule.OFF ? Seasons.of(level) == null : Seasons.of(level) == Season.valueOf(rule.name()), "it's " + rule);
            });
        }
        check(helper, warm[1] > warm[0] && warm[0] > warm[2] && warm[2] > warm[3] && warm[4] == warm[0], "warmest in summer and coldest in winter: " + java.util.Arrays.toString(warm));
        // Biomes from the pole to the desert, as they are in spring.
        near(helper, Air.ofBiome(biome(helper, Biomes.PLAINS).getBaseTemperature()), 18.0, "the plains");
        check(helper, Air.ofBiome(biome(helper, Biomes.DESERT).getBaseTemperature()) == 35.0F && Air.ofBiome(biome(helper, Biomes.SNOWY_PLAINS).getBaseTemperature()) == -6.0F,
                "the desert and the snow");
        with(Season.Rule.WINTER, () -> {
            check(helper, Seasons.snowsIn(level, biome(helper, Biomes.PLAINS)) && Seasons.snowsIn(level, biome(helper, Biomes.FOREST)), "it snows on the plains in winter");
            check(helper, !Seasons.snowsIn(level, biome(helper, Biomes.DESERT)) && !Seasons.snowsIn(level, biome(helper, Biomes.JUNGLE)), "but not in the desert, nor the jungle");
            check(helper, Seasons.precipitation(level, biome(helper, Biomes.PLAINS), Biome.Precipitation.RAIN) == Biome.Precipitation.SNOW, "instead of rain");
            check(helper, Seasons.precipitation(level, biome(helper, Biomes.PLAINS), Biome.Precipitation.NONE) == Biome.Precipitation.NONE, "and not instead of nothing");
        });
        with(Season.Rule.SUMMER, () -> check(helper, !Seasons.snowsIn(level, biome(helper, Biomes.PLAINS)), "nor in summer"));
        helper.succeed();
    }

    /** What falls in winter goes again after it, and what somebody put there stays. */
    @GameTest(template = YARD, skyAccess = true)
    public static void winterSnowComesAndGoes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos fell = new BlockPos(3, 1, 3);
        BlockPos mine = new BlockPos(5, 1, 3);
        BlockPos deep = new BlockPos(7, 1, 3);
        for (int x = 1; x < 9; x++) {
            helper.setBlock(new BlockPos(x, 0, 3), Blocks.STONE);
        }
        helper.setBlock(mine, Blocks.SNOW);
        with(Season.Rule.WINTER, () -> {
            Seasons.weather(level, helper.absolutePos(fell));
            helper.assertBlockNotPresent(Blocks.SNOW, fell);
            raining(level, () -> {
                // (Serene Seasons answers for the game, going by its own year. Out of the tests, it's never this mod's winter with that one there.)
                boolean rain = level.isRainingAt(helper.absolutePos(fell)) && !net.neoforged.fml.ModList.get().isLoaded(Outside.SERENE_SEASONS);
                check(helper, !rain && RoadWeather.snowingAt(level, helper.absolutePos(fell)), "it's snow that's coming down, not rain");
                for (BlockPos pos : new BlockPos[] {fell, mine, deep}) {
                    Seasons.weather(level, helper.absolutePos(pos));
                }
            });
            helper.assertBlockPresent(Blocks.SNOW, fell);
            helper.assertBlockPresent(Blocks.SNOW, deep);
        });
        helper.setBlock(deep, Blocks.SNOW.defaultBlockState().setValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS, 4)); // (somebody's been piling it up)
        with(Season.Rule.SPRING, () -> {
            raining(level, () -> check(helper, level.isRainingAt(helper.absolutePos(new BlockPos(1, 1, 3))), "rain again"));
            for (BlockPos pos : new BlockPos[] {fell, mine, deep}) {
                Seasons.weather(level, helper.absolutePos(pos));
            }
        });
        helper.assertBlockNotPresent(Blocks.SNOW, fell);
        helper.assertBlockPresent(Blocks.SNOW, mine);
        helper.assertBlockPresent(Blocks.SNOW, deep);
        check(helper, !level.getChunkAt(helper.absolutePos(fell)).hasData(ModAttachments.WINTER_SNOW.get())
                || !level.getChunkAt(helper.absolutePos(fell)).getData(ModAttachments.WINTER_SNOW.get()).has(
                        helper.absolutePos(fell).getX() & 15 | (helper.absolutePos(fell).getZ() & 15) << 4), "and the chunk's forgotten about it");
        WinterSnow some = WinterSnow.NONE.with(0, true).with(200, true).with(63, true);
        check(helper, some.has(0) && some.has(200) && some.has(63) && !some.has(64) && !some.with(200, false).has(200), "a bit a column");
        var tag = WinterSnow.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, some).getOrThrow();
        check(helper, WinterSnow.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag).getOrThrow().equals(some), "kept with the chunk");
        helper.succeed();
    }

    // ---- tires ----

    /** Rubber goes hard in the cold: summer tires the worst, and winter ones not at all, but those go soft in the heat. */
    @GameTest(template = EMPTY)
    public static void tiresMindTheCold(GameTestHelper helper) {
        check(helper, CarClimate.lost(Upgrades.Tires.SPORT, -10.0F) > CarClimate.lost(Upgrades.Tires.STOCK, -10.0F)
                && CarClimate.lost(Upgrades.Tires.STOCK, -10.0F) > CarClimate.lost(Upgrades.Tires.OFF_ROAD, -10.0F) && CarClimate.lost(Upgrades.Tires.WINTER, -10.0F) == 0.0, "in the cold");
        for (Upgrades.Tires tires : Upgrades.Tires.values()) {
            check(helper, CarClimate.lost(tires, Air.MILD) == 0.0, "nothing to it in the spring");
        }
        CarEntity sedan = CarGameTests.car(helper, CarType.SEDAN);
        sedan.climate().setAir(-10.0F, 40);
        near(helper, sedan.climate().tires(), 0.88, "a sedan in the snow");
        CustomCar wagon = (CustomCar) CarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        wagon.setBuild(Examples.weathered("snow_wagon").build());
        check(helper, wagon.tireKind() == Upgrades.Tires.WINTER, "on snow tires: " + wagon.tireKind());
        wagon.climate().setAir(-10.0F, 40);
        near(helper, wagon.climate().tires(), 1.0, "which don't mind");
        wagon.climate().setAir(35.0F, 40);
        near(helper, wagon.climate().tires(), 0.88, "till it's hot");
        // What the snow tire's for, and what it isn't.
        Build snow = wagon.build();
        FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
        BuildStats on = new BuildStats(frame, snow);
        BuildStats winter = new BuildStats(frame, fitted(snow, "tire_winter"));
        BuildStats stock = new BuildStats(frame, fitted(snow, "tire_standard"));
        check(helper, CustomCar.weather(RoadWeather.Condition.SNOW, on.wet, on.snow, on.studs) > CustomCar.weather(RoadWeather.Condition.SNOW, stock.wet, stock.snow, stock.studs) + 0.1,
                "it bites into snow");
        check(helper, CustomCar.weather(RoadWeather.Condition.ICE, winter.wet, winter.snow, winter.studs) > CustomCar.weather(RoadWeather.Condition.ICE, on.wet, on.snow, on.studs),
                "though on ice it's studs you want");
        sedan.discard();
        wagon.discard();
        helper.succeed();
    }

    /** On by hand, a pair to an axle, by the end you're standing at; off again, with what's left of them. */
    @GameTest(template = EMPTY)
    public static void chainsGoOnAndOff(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL); // (what's used up is used up)
        run(helper, () -> leave(helper, player), () -> {
            CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
            car.setOwner(player);
            player.setPos(car.position().add(car.forward().scale(3.0)));
            player.setItemInHand(InteractionHand.MAIN_HAND, Chains.stack(500));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, Chains.left(car, true) == 500 && Chains.left(car, false) == 0 && player.getMainHandItem().isEmpty(), "on the front, where they're standing");
            near(helper, Chains.share(car), car.drivetrain().front().isDriven() ? 0.65 : 0.4, "half of it");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TIRE_CHAINS.get(), 1));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, Chains.left(car, false) == Chains.NEW && Chains.share(car) == 1.0, "and then the back");
            check(helper, earned(player, "snowed_in"), "ready for the pass");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TIRE_CHAINS.get()));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, !player.getMainHandItem().isEmpty(), "there's nowhere to put a third pair");

            // They're kept on it, saved and picked up.
            CompoundTag saved = car.saveWithoutId(new CompoundTag());
            CarEntity loaded = CarGameTests.car(helper, CarType.SEDAN);
            loaded.load(saved);
            check(helper, loaded.chains() == car.chains() && loaded.chains() != 0, "saved with them on");
            loaded.discard();
            check(helper, car.toItem().getOrDefault(ModDataComponents.CHAINS.get(), 0) == car.chains(), "and picked up with them on");

            player.getInventory().clearContent();
            player.setShiftKeyDown(true);
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, Chains.left(car, true) == 0 && Chains.left(car, false) == Chains.NEW, "off the front");
            ItemStack off = player.getInventory().getItem(player.getInventory().findSlotMatchingItem(Chains.stack(500)));
            check(helper, off.is(ModItems.TIRE_CHAINS.get()) && off.getDamageValue() == Chains.NEW - 500, "as worn as they were");
            car.discard();

            player.setShiftKeyDown(false);
            CarEntity bike = CarGameTests.car(helper, CarType.CHOPPER_FRAME);
            check(helper, !Chains.fits(bike), "there's no room on a motorcycle");
            bike.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** They wear on a bare road and hardly on snow, and too fast snaps them. */
    @GameTest(template = EMPTY)
    public static void chainsWearAndSnap(GameTestHelper helper) {
        for (RoadWeather.Condition road : RoadWeather.Condition.values()) {
            double with = Chains.grip(1.0, road, 0.4);
            boolean slippery = road == RoadWeather.Condition.SNOW || road == RoadWeather.Condition.ICE || road == RoadWeather.Condition.BLACK_ICE;
            check(helper, slippery ? with >= 0.75 : with < 0.4, road + ": " + with);
        }
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL); // (what's used up is used up)
        run(helper, () -> leave(helper, player), () -> {
            CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
            car.setOwner(player);
            giveKey(player, car);
            player.startRiding(car, true);
            car.setChains(Chains.pack(Chains.NEW, Chains.NEW));
            for (int i = 0; i < 400; i++) {
                car.climate().tick(0.5);
            }
            int bare = Chains.left(car, true);
            check(helper, Math.abs(bare - (Chains.NEW - 200)) < 50, "200 blocks of bare road: " + bare);
            helper.getLevel().setBlockAndUpdate(car.getOnPos(), Blocks.SNOW_BLOCK.defaultBlockState());
            for (int i = 0; i < 400; i++) {
                car.climate().tick(0.5);
            }
            check(helper, bare - Chains.left(car, true) < 60, "and of snow: " + (bare - Chains.left(car, true)));
            for (int i = 0; i < 400 && car.chains() != 0; i++) {
                car.climate().tick(Chains.FASTEST * 1.3);
            }
            check(helper, car.chains() == 0 && earned(player, "weakest_link"), "20 seconds at 45 mph, and they've gone: " + car.chains());
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Across the yard on ice, from standing still: chains get there in half the time. */
    @GameTest(template = YARD, timeoutTicks = 300)
    public static void chainsBiteIntoIce(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.PACKED_ICE);
            }
        }
        CarEntity[] car = {driven(helper, driver, CarType.SEDAN)};
        double from = car[0].getZ();
        double[] without = {0.0};
        for (int i = 1; i <= 80; i++) {
            int tick = i;
            helper.runAfterDelay(i, () -> {
                if (tick == 41) {
                    without[0] = car[0].getZ() - from;
                    car[0].discard();
                    car[0] = driven(helper, driver, CarType.SEDAN);
                    car[0].setChains(Chains.pack(Chains.NEW, Chains.NEW));
                }
                car[0].setInput(true, false, false, false, false);
            });
        }
        helper.runAfterDelay(81, () -> {
            double with = car[0].getZ() - from;
            leave(helper, driver);
            car[0].discard();
            check(helper, without[0] > 0.1 && with > without[0] * 1.7, "in two seconds: " + without[0] + " without them, and " + with + " with");
            helper.succeed();
        });
    }

    /** A car that the server drives, for want of a client. */
    @SuppressWarnings("unchecked")
    private static CarEntity driven(GameTestHelper helper, ServerPlayer driver, CarType type) {
        CarEntity car = new CarEntity((EntityType<? extends CarEntity>) ModEntities.car(type), helper.getLevel(), type) {
            @Override
            public boolean isControlledByLocalInstance() {
                return !isPassenger();
            }
        };
        Vec3 at = helper.absoluteVec(new Vec3(5.0, 1.0, 5.0));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        helper.getLevel().addFreshEntity(car);
        car.setFuel(car.tankCapacity());
        giveKey(driver, car);
        driver.startRiding(car, true);
        return car;
    }

    /** On a bridge there's patches of it, when it's freezing; nowhere else, and not in a thaw. */
    @GameTest(template = YARD, skyAccess = true)
    public static void bridgesFreezeFirst(GameTestHelper helper) {
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                helper.setBlock(new BlockPos(x, z < 17 ? 4 : 0, z), Blocks.STONE);
            }
        }
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        car.setOnGround(true);
        raining(helper.getLevel(), () -> {
            int[] found = new int[3];
            int[] wrong = new int[1];
            for (int x = 1; x < 9; x++) {
                for (int z = 1; z < 32; z++) {
                    if (z > 14 && z < 19) {
                        continue;
                    }
                    Vec3 at = helper.absoluteVec(new Vec3(x + 0.5, z < 17 ? 5.0 : 1.0, z + 0.5));
                    car.setPos(at.x, at.y, at.z);
                    for (float degrees : new float[] {-5.0F, 8.0F}) {
                        car.tickCount++;
                        car.climate().setAir(degrees, 40);
                        boolean ice = car.climate().onBlackIce();
                        if (ice) {
                            found[degrees > 0.0F ? 2 : z < 17 ? 0 : 1]++;
                        }
                        if (z < 17 && degrees < 0.0F && ice != CarClimate.isPatch(Mth.floor(at.x), Mth.floor(at.z))) {
                            wrong[0]++;
                        }
                    }
                }
            }
            // (How many of them there are on one small bridge is up to where in the world it is, so count them over a big one.)
            check(helper, wrong[0] == 0, "it's just where the patches are, but not at " + wrong[0] + " of 112 places on the bridge");
            int patches = 0;
            for (int x = -150; x < 150; x++) {
                for (int z = -150; z < 150; z++) {
                    patches += CarClimate.isPatch(x, z) ? 1 : 0;
                }
            }
            check(helper, patches > 36_000 && patches < 54_000, "and that's about half of 90,000 places: " + patches);
            check(helper, found[1] == 0 && found[2] == 0, "and none on the ground, or in a thaw: " + found[1] + ", " + found[2]);
        });
        check(helper, CustomCar.weather(RoadWeather.Condition.BLACK_ICE, 1.0, 0.0, 0.5) > CustomCar.weather(RoadWeather.Condition.BLACK_ICE, 1.0, 0.0, 0.0), "studs help");
        car.discard();
        helper.succeed();
    }

    // ---- windows ----

    /** Two people breathing in the cold fog it up; the heater clears it once the engine's warm, and the air conditioning straight away. */
    @GameTest(template = EMPTY)
    public static void windowsFogUp(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL); // (what's used up is used up)
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = custom(helper, CarType.MIDSIZE_FRAME, "climate_ac");
            car.setOwner(player);
            giveKey(player, car);
            sit(car, 0.0F, 60);
            check(helper, car.climate().glass().fog() == 0.0F, "nobody in it, no fog");
            player.startRiding(car, true);
            sit(car, Air.MILD, 60);
            check(helper, car.climate().glass().fog() == 0.0F, "nor on a mild day");
            sit(car, 0.0F, 90);
            float fogged = car.climate().glass().fog();
            check(helper, fogged > 0.75F, "a minute and a half in the cold: " + fogged);
            car.setHeat(0.0F);
            car.climate().setClimate(Glass.Climate.WARM);
            sit(car, 0.0F, 2);
            float cold = car.climate().glass().fog();
            car.climate().set(fogged, 0.0F, 0.0F, 0.0F);
            car.setHeat(80.0F);
            sit(car, 0.0F, 2);
            check(helper, car.climate().glass().fog() < cold - 0.1F, "a warm engine clears it, and a cold one doesn't yet: " + car.climate().glass().fog() + " and " + cold);
            sit(car, 0.0F, 8);
            check(helper, car.climate().glass().fog() < 0.1F && earned(player, "clear_view"), "all clear: " + car.climate().glass().fog());
            car.climate().set(1.0F, 0.0F, 0.0F, 0.0F);
            car.climate().setClimate(Glass.Climate.COOL);
            sit(car, 0.0F, 6);
            check(helper, car.climate().glass().fog() < 0.15F, "the air conditioning dries it: " + car.climate().glass().fog());
            check(helper, car.climate().loadsEngine() > 0.0, "though the engine has to drive it");

            // Nothing to do it with? There's always a sleeve.
            car.setBuild(car.build().without(PartSlot.CLIMATE));
            car.climate().set(0.9F, 0.0F, 0.0F, 0.0F);
            car.climate().turnClimate(player);
            check(helper, car.climate().glass().fog() < 0.6F, "wiped: " + car.climate().glass().fog());
            check(helper, car.climate().glass().climate() == Glass.Climate.OFF, "with nothing to turn on");
            player.stopRiding();
            car.discard();
            // With the roof off, there's no fog.
            CustomCar open = custom(helper, CarType.CRUISER_FRAME);
            giveKey(player, open);
            player.startRiding(open, true);
            sit(open, 0.0F, 60);
            check(helper, open.climate().glass().fog() == 0.0F, "in the open air");
            player.stopRiding();
            open.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Left out in the cold it frosts over, and stops the wipers; a scraper gets it off, or the heater, or winter's wipers. */
    @GameTest(template = EMPTY, skyAccess = true)
    public static void frostGetsScraped(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL); // (what's used up is used up)
        run(helper, () -> leave(helper, player), () -> {
            CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
            car.setFuel(car.tankCapacity());
            sit(car, 6.0F, 300);
            check(helper, car.climate().frost() == 0.0F, "not above freezing");
            sit(car, -8.0F, 300);
            float frosted = car.climate().frost();
            check(helper, frosted > 0.9F, "five minutes at -8: " + frosted);
            // Anyone can scrape it.
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ICE_SCRAPER.get()));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.climate().frost() < frosted - 0.3F && player.getMainHandItem().getDamageValue() == 1, "scraped: " + car.climate().frost());
            player.getCooldowns().removeCooldown(ModItems.ICE_SCRAPER.get());
            for (int i = 0; i < 3; i++) {
                car.interact(player, InteractionHand.MAIN_HAND);
                player.getCooldowns().removeCooldown(ModItems.ICE_SCRAPER.get());
            }
            check(helper, car.climate().frost() == 0.0F && earned(player, "early_start"), "off: " + car.climate().frost());
            car.discard();

            CustomCar truck = custom(helper, CarType.PICKUP_FRAME, "wiper_chrome", "climate_heater");
            giveKey(player, truck);
            player.startRiding(truck, true);
            truck.climate().set(0.0F, 0.9F, 0.0F, 0.0F);
            truck.climate().setWipers(Glass.WiperSetting.FAST);
            truck.climate().tick(0.0);
            check(helper, !truck.climate().isWiping(), "frozen to the glass");
            truck.setBuild(fitted(truck.build(), "wiper_winter"));
            check(helper, truck.climate().isWiping(), "not those");
            sit(truck, -8.0F, 15);
            check(helper, truck.climate().frost() < 0.35F, "they break it up: " + truck.climate().frost());
            truck.climate().set(0.0F, 0.9F, 0.0F, 0.0F);
            truck.climate().setWipers(Glass.WiperSetting.OFF);
            truck.climate().setClimate(Glass.Climate.WARM);
            truck.setHeat(85.0F);
            sit(truck, -8.0F, 20);
            check(helper, truck.climate().frost() < 0.05F, "and the heater melts it: " + truck.climate().frost());
            player.stopRiding();
            truck.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Mud on the windshield: dry blades only smear it, the washers get it off, till they run out. */
    @GameTest(template = EMPTY)
    public static void washersAndWipers(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL); // (what's used up is used up)
        run(helper, () -> leave(helper, player), () -> {
            CarEntity car = CarGameTests.car(helper, CarType.OFF_ROADER);
            car.setOwner(player);
            car.setFuel(car.tankCapacity());
            giveKey(player, car);
            player.startRiding(car, true);
            car.climate().splatter(0.2F);
            car.climate().tick(0.0);
            Glass muddy = car.climate().glass();
            check(helper, muddy.mess() > 0.75F && muddy.rest() > 0.75F, "covered: " + muddy);
            check(helper, !car.climate().isWiping(), "they come on by themselves in the rain, and it isn't");
            car.climate().turnWipers(player);
            check(helper, car.climate().glass().wipers() == Glass.WiperSetting.OFF, "off");
            car.climate().turnWipers(player);
            check(helper, car.climate().glass().wipers() == Glass.WiperSetting.SLOW && car.climate().isWiping(), "slow");
            sit(car, Air.MILD, 5);
            check(helper, car.climate().glass().mess() > 0.5F, "smeared: " + car.climate().glass().mess());
            for (int i = 0; i < 80; i++) {
                car.climate().squirt(player);
                car.tickCount++;
                car.climate().tick(0.0);
            }
            Glass washed = car.climate().glass();
            check(helper, washed.mess() < 0.05F && washed.rest() > 0.7F, "clean where they reach, and not where they don't: " + washed);
            check(helper, washed.fluid() < 0.95F && washed.washing(), "that's what the fluid's for: " + washed.fluid());
            car.climate().setFluid(0.0F);
            for (int i = 0; i < 40; i++) {
                car.climate().tick(0.0);
            }
            car.climate().squirt(player);
            check(helper, !car.climate().glass().washing(), "none left");
            player.stopRiding();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WASHER_FLUID.get(), 2));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.climate().glass().fluid() == 1.0F && player.getMainHandItem().getCount() == 1, "filled up");
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, player.getMainHandItem().getCount() == 1, "it doesn't take any more");
            CompoundTag saved = car.saveWithoutId(new CompoundTag());
            CarEntity loaded = CarGameTests.car(helper, CarType.OFF_ROADER);
            loaded.load(saved);
            check(helper, loaded.climate().glass().equals(car.climate().glass()), "and it's all kept: " + loaded.climate().glass());
            loaded.discard();
            car.climate().washed(1.0F, true);
            car.climate().tick(0.0);
            check(helper, car.climate().glass().rest() == 0.0F, "a car wash does the rest");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- the desert ----

    /** The same car, worked hard at 18 degrees and at 45: the one for the desert stands it, and the heater's a help. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void theDesertCooksAnEngine(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL); // (what's used up is used up)
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = custom(helper, CarType.CRUISER_FRAME, "radiator_standard", "climate_heater");
            car.setOwner(player);
            giveKey(player, car);
            player.startRiding(car, true);
            car.setHeat(80.0F);
            work(car, 18.0F, 60);
            float mild = car.heat();
            work(car, 46.0F, 90);
            float hot = car.heat();
            com.mojang.logging.LogUtils.getLogger().info("A cruiser with an ordinary radiator: {} at 18, {} at 46, heat {}", mild, hot, car.stats().heat);
            check(helper, mild < CustomCar.HOT && hot > mild + 12.0F, "worked hard at 18 degrees, and at 46: " + mild + ", " + hot);
            check(helper, hot > CustomCar.OVERHEATED && car.coolant() < 1.0F && earned(player, "boiling_point"), "it boils: " + hot + ", " + car.coolant() + " left");
            // The desert one.
            car.setBuild(fitted(car.build(), "radiator_desert"));
            check(helper, car.coolant() == 1.0F, "a new radiator's full");
            car.setHeat(80.0F);
            work(car, 46.0F, 90);
            check(helper, car.heat() < CustomCar.HOT, "it stands it: " + car.heat());
            player.stopRiding();
            car.discard();

            // An old one, and an old trick.
            CustomCar old = custom(helper, CarType.CRUISER_FRAME, "radiator_standard", "climate_heater");
            giveKey(player, old);
            player.startRiding(old, true);
            old.setHeat(CustomCar.OVERHEATED + 4.0F);
            old.climate().setAir(40.0F, 40);
            double before = old.climate().loadsEngine();
            old.climate().setClimate(Glass.Climate.WARM);
            check(helper, before == 0.0 && old.climate().loadsEngine() < -5.0, "it takes some of the heat");
            old.tickCount = 40 - old.getId() % 20;
            old.climate().step(0.0);
            old.setHeat(CustomCar.HOT - 1.0F);
            old.climate().step(0.0);
            check(helper, earned(player, "hot_stuff"), "into your lap");
            player.stopRiding();
            old.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's in the radiator: boils away, and freezes if it's only water. */
    @GameTest(template = EMPTY)
    public static void radiatorsWantFilling(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL); // (what's used up is used up)
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = custom(helper, CarType.PICKUP_FRAME);
            car.setOwner(player);
            check(helper, Coolant.isUsedBy(car) && car.coolant() == 1.0F && Coolant.heating(car) == 1.0, "full, as it comes");
            car.setCoolant(0.2F, Coolant.MIXED);
            check(helper, Coolant.heating(car) > 1.5, "low, it runs hot: " + Coolant.heating(car));
            // Boiling, it isn't to be opened.
            car.setHeat(CustomCar.OVERHEATED);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.COOLANT.get(), 2));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.coolant() == 0.2F && player.getMainHandItem().getCount() == 2, "it's boiling");
            car.setHeat(CustomCar.COLD);
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, Math.abs(car.coolant() - 0.7F) < 0.01F && player.getMainHandItem().getCount() == 1, "topped up: " + car.coolant());
            check(helper, car.antifreeze() > 0.5F && Coolant.freezesAt(car.antifreeze()) < -36.0F, "good and strong: " + car.antifreeze());
            // Water does, till it freezes.
            car.setCoolant(0.2F, 0.0F);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.coolant() > 0.65F && car.antifreeze() == 0.0F && player.getMainHandItem().is(Items.BUCKET), "water: " + car.coolant());
            car.setHeat(-6.0F);
            car.tickCount = 40 - car.getId() % 20;
            car.climate().step(0.0);
            check(helper, car.coolant() < 0.2F, "it's split a hose: " + car.coolant());
            car.setCoolant(1.0F, Coolant.MIXED);
            car.climate().step(0.0);
            check(helper, car.coolant() == 1.0F, "antifreeze doesn't");
            car.setCoolant(0.6F, 0.3F);
            CompoundTag saved = car.saveWithoutId(new CompoundTag());
            CustomCar loaded = (CustomCar) CarGameTests.car(helper, CarType.PICKUP_FRAME);
            loaded.load(saved);
            check(helper, loaded.coolant() == 0.6F && loaded.antifreeze() == 0.3F, "saved");
            loaded.discard();
            car.discard();
            // Not every engine has one.
            CustomCar buggy = custom(helper, CarType.BUGGY_FRAME);
            CustomCar van = custom(helper, CarType.VAN_FRAME);
            check(helper, !Coolant.isUsedBy(buggy) && !Coolant.isUsedBy(van), "nor one cooled by air, or an electric one");
            buggy.discard();
            van.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- parts ----

    /** What goes where, what each does, and that the cars made for the weather are. */
    @GameTest(template = EMPTY)
    public static void weatherPartsFit(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.CRUISER_FRAME);
        Build cruiser = Examples.of(CarType.CRUISER_FRAME);
        Fitted swamp = Fitted.tight(CustomParts.get("climate_swamp"));
        check(helper, Assembly.refusal(frame, cruiser, PartSlot.CLIMATE, swamp) == null, "in the window");
        check(helper, Assembly.refusal(frame, cruiser.without(PartSlot.DOOR_FR), PartSlot.CLIMATE, swamp) != null, "which takes a door");
        FrameKind sand = FrameKind.of(CarType.BUGGY_FRAME);
        Build buggy = Examples.of(CarType.BUGGY_FRAME);
        check(helper, Assembly.refusal(sand, buggy, PartSlot.WIPERS, Fitted.tight(CustomParts.get("wiper_chrome"))) != null, "nothing to wipe on a low windshield");
        ClimateUnit heater = ClimateUnit.of(fitted(cruiser, "climate_heater"));
        check(helper, heater.has(Glass.Climate.WARM) && !heater.has(Glass.Climate.COOL), "a heater heats");
        ClimateUnit wet = ClimateUnit.of(fitted(cruiser, "climate_swamp"));
        check(helper, wet.has(Glass.Climate.COOL) && wet.dry() && !wet.has(Glass.Climate.WARM), "a swamp cooler cools");
        ClimateUnit auto = ClimateUnit.of(fitted(cruiser, "climate_auto"));
        check(helper, auto.next(Glass.Climate.OFF) == Glass.Climate.AUTO && heater.next(Glass.Climate.WARM) == Glass.Climate.OFF, "and one sees to itself");
        check(helper, ClimateUnit.of(cruiser).isNone(), "none unless it's put in");
        for (Examples.Wild each : Examples.weathered()) {
            BuildStats stats = new BuildStats(FrameKind.of(each.type()), each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty() && each.build().has(PartSlot.CLIMATE) && each.build().has(PartSlot.WIPERS), each.id() + " " + stats.problems);
        }
        // It's all in what the windows are told.
        Glass glass = new Glass(1.0F, 0.0F, 15.0F / 31.0F, 1.0F, 0.4F, true, Glass.WiperSetting.FAST, Glass.Climate.AUTO);
        check(helper, Glass.unpack(glass.pack()).equals(glass), "packed and unpacked: " + Glass.unpack(glass.pack()));
        helper.succeed();
    }
}
