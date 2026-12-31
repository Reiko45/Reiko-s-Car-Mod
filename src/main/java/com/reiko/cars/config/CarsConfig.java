package com.reiko.cars.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server settings, in {@code serverconfig/reikocars-server.toml} inside the world folder. NeoForge sends them to
 * players when they join, so the driving settings below also apply to the client that steers the car.
 */
public final class CarsConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue FUEL_USE;
    public static final ModConfigSpec.DoubleValue IDLE_FUEL_USE;
    public static final ModConfigSpec.BooleanValue BUCKET_FUELING;
    public static final ModConfigSpec.DoubleValue FALLBACK_FUEL_ENERGY;

    public static final ModConfigSpec.DoubleValue SPEED;
    public static final ModConfigSpec.DoubleValue OFF_ROAD_SPEED;
    public static final ModConfigSpec.BooleanValue DRIFTING;
    /** How far cars sink into mud and the like; whether the air in their tires matters; and whether they climb what's taller than a block. */
    public static final ModConfigSpec.DoubleValue MUD_DEPTH;
    public static final ModConfigSpec.BooleanValue TIRE_PRESSURE;
    public static final ModConfigSpec.BooleanValue ROCK_CRAWLING;
    /** How far off a truck that's a workshop on wheels is of use, in blocks. */
    public static final ModConfigSpec.DoubleValue WORKSHOP_REACH;
    /** Whether a custom car's engine drowns in water that's over its intake. */
    public static final ModConfigSpec.BooleanValue DEEP_WATER;
    public static final ModConfigSpec.DoubleValue ROAD_SPEED;
    public static final ModConfigSpec.DoubleValue RUN_OVER_DAMAGE;
    public static final ModConfigSpec.BooleanValue LOCK_NEW_CARS;
    public static final ModConfigSpec.BooleanValue REQUIRE_KEYS;
    public static final ModConfigSpec.IntValue ALARM_SECONDS;
    public static final ModConfigSpec.EnumValue<com.reiko.cars.security.Theft.Rule> CAR_THEFT;
    public static final ModConfigSpec.BooleanValue SELF_DRIVING;
    public static final ModConfigSpec.IntValue SUMMON_RANGE;
    public static final ModConfigSpec.BooleanValue REAL_HEADLIGHTS;

    public static final ModConfigSpec.DoubleValue DEFAULT_PUMP_PRICE;
    public static final ModConfigSpec.IntValue PUMP_CAPACITY;
    public static final ModConfigSpec.DoubleValue HOSE_LENGTH;

    public static final ModConfigSpec.DoubleValue DEFAULT_CHARGE_PRICE;
    public static final ModConfigSpec.IntValue CHARGER_CAPACITY;
    public static final ModConfigSpec.DoubleValue HOME_CHARGER_SPEED;
    public static final ModConfigSpec.DoubleValue HOME_POWER_PRICE;
    public static final ModConfigSpec.DoubleValue HOME_POWER_NIGHT;
    public static final ModConfigSpec.IntValue WATER_TANK;
    public static final ModConfigSpec.DoubleValue HOSE_REACH;
    public static final ModConfigSpec.IntValue HOSE_FLOW;
    public static final ModConfigSpec.IntValue LADDER_HEIGHT;
    public static final ModConfigSpec.IntValue HYDRANT_CAPACITY;
    public static final ModConfigSpec.BooleanValue ENDLESS_HYDRANTS;
    public static final ModConfigSpec.IntValue PAID_FIRES_PER_DAY;
    public static final ModConfigSpec.BooleanValue LOANS_ENABLED;
    public static final ModConfigSpec.DoubleValue LOAN_DOWN_PAYMENT;
    public static final ModConfigSpec.DoubleValue LOAN_INTEREST;
    public static final ModConfigSpec.IntValue LOAN_DAYS;
    public static final ModConfigSpec.IntValue LOAN_MISSES;
    public static final ModConfigSpec.IntValue LOAN_RECLAIM_DAYS;
    public static final ModConfigSpec.DoubleValue IMPOUND_LOT_RADIUS;
    public static final ModConfigSpec.DoubleValue IMPOUND_FEE;
    public static final ModConfigSpec.DoubleValue RENTAL_LOT_RADIUS;
    public static final ModConfigSpec.DoubleValue RENTAL_PRICE;
    public static final ModConfigSpec.IntValue RENTAL_MAX_DAYS;
    public static final ModConfigSpec.BooleanValue LICENSE_REQUIRED;
    public static final ModConfigSpec.DoubleValue UNLICENSED_FINE;
    public static final ModConfigSpec.IntValue RED_LIGHT_POINTS;
    public static final ModConfigSpec.IntValue SPEEDING_POINTS;
    public static final ModConfigSpec.IntValue MAX_POINTS;
    public static final ModConfigSpec.IntValue POINTS_DAYS;
    public static final ModConfigSpec.IntValue SUSPENSION_DAYS;
    public static final ModConfigSpec.IntValue TEST_MINUTES;
    public static final ModConfigSpec.DoubleValue ROUTE_RADIUS;
    public static final ModConfigSpec.DoubleValue TEST_FEE;
    public static final ModConfigSpec.DoubleValue REPLACE_FEE;
    public static final ModConfigSpec.DoubleValue DMV_REACH;
    public static final ModConfigSpec.DoubleValue CUSTOM_PLATE_PRICE;
    public static final ModConfigSpec.DoubleValue TUNING_REACH;
    public static final ModConfigSpec.DoubleValue DEFAULT_KIT_PRICE;
    public static final ModConfigSpec.DoubleValue TRACK_RADIUS;
    public static final ModConfigSpec.DoubleValue ENTRY_FEE;
    public static final ModConfigSpec.DoubleValue HOUSE_CUT;
    public static final ModConfigSpec.IntValue RACE_LAPS;
    public static final ModConfigSpec.IntValue RACE_MINUTES;

    public static final ModConfigSpec.DoubleValue WEAR;
    public static final ModConfigSpec.DoubleValue CRASH_DAMAGE;
    public static final ModConfigSpec.BooleanValue CRASH_BOTH;
    public static final ModConfigSpec.DoubleValue CRASH_INJURIES;
    public static final ModConfigSpec.BooleanValue CRASH_EJECTS;
    public static final ModConfigSpec.BooleanValue BREAKDOWNS;
    public static final ModConfigSpec.BooleanValue HAND_BODYWORK;
    public static final ModConfigSpec.IntValue FILLER_SECONDS;
    public static final ModConfigSpec.DoubleValue BENCH_REACH;
    public static final ModConfigSpec.DoubleValue DEFAULT_PART_PRICE;

    public static final ModConfigSpec.DoubleValue BUS_FARE;
    public static final ModConfigSpec.DoubleValue TAXI_START;
    public static final ModConfigSpec.DoubleValue TAXI_PER_100;

    public static final ModConfigSpec.DoubleValue DEALERSHIP_REACH;

    public static final ModConfigSpec.DoubleValue PARKING_RATE;
    public static final ModConfigSpec.DoubleValue PARKING_FINE;
    public static final ModConfigSpec.IntValue PARKING_GRACE;
    public static final ModConfigSpec.IntValue PARKING_FINE_EVERY;
    public static final ModConfigSpec.DoubleValue TOLL;
    public static final ModConfigSpec.DoubleValue INSURANCE_PREMIUM;
    public static final ModConfigSpec.DoubleValue INSURANCE_DEDUCTIBLE;
    public static final ModConfigSpec.DoubleValue INSURANCE_LIMIT;
    public static final ModConfigSpec.IntValue INSURANCE_TERM_DAYS;
    public static final ModConfigSpec.DoubleValue INSURANCE_REACH;

    public static final ModConfigSpec.DoubleValue GREEN_SECONDS;
    public static final ModConfigSpec.DoubleValue YELLOW_SECONDS;
    public static final ModConfigSpec.DoubleValue ALL_RED_SECONDS;
    public static final ModConfigSpec.DoubleValue RED_LIGHT_FINE;
    public static final ModConfigSpec.DoubleValue SPEEDING_FINE;

    public static final ModConfigSpec.DoubleValue RAIN_GRIP;
    public static final ModConfigSpec.DoubleValue STORM_GRIP;
    public static final ModConfigSpec.DoubleValue SNOW_GRIP;
    public static final ModConfigSpec.DoubleValue LIGHTNING_PER_HOUR;
    public static final ModConfigSpec.DoubleValue LIGHTNING_DAMAGE;
    public static final ModConfigSpec.BooleanValue WEATHER_HEADLIGHTS;
    public static final ModConfigSpec.BooleanValue SNOW_ON_CARS;
    /** The year, and the winters it brings; what the temperature does to cars; and what else the weather has for them. */
    public static final ModConfigSpec.EnumValue<com.reiko.cars.climate.Season.Rule> SEASONS;
    public static final ModConfigSpec.IntValue SEASON_DAYS;
    public static final ModConfigSpec.BooleanValue WINTER_SNOW;
    public static final ModConfigSpec.DoubleValue TEMPERATURE;
    public static final ModConfigSpec.BooleanValue COOLANT;
    public static final ModConfigSpec.BooleanValue FOGGY_WINDOWS;
    public static final ModConfigSpec.BooleanValue BLACK_ICE;
    public static final ModConfigSpec.DoubleValue CHAIN_WEAR;
    /** With Reiko's Terrain and Weather: whether cars go by it, and what its wind, its tornadoes and its hail do to them. */
    public static final ModConfigSpec.BooleanValue TERRAIN_AND_WEATHER;
    public static final ModConfigSpec.DoubleValue WIND;
    public static final ModConfigSpec.DoubleValue TORNADOES;
    public static final ModConfigSpec.DoubleValue HAIL_DENTS;
    public static final ModConfigSpec.DoubleValue DIRT_RATE;
    public static final ModConfigSpec.DoubleValue FILTHY_BODY_WEAR;
    public static final ModConfigSpec.DoubleValue DIRTY_TRADE_IN_CUT;
    public static final ModConfigSpec.IntValue CURE_SECONDS;
    public static final ModConfigSpec.BooleanValue SPRINGS_BACK;
    public static final ModConfigSpec.BooleanValue DETAILING;
    public static final ModConfigSpec.IntValue WAX_SECONDS;
    public static final ModConfigSpec.DoubleValue WAX_DAYS;
    public static final ModConfigSpec.DoubleValue CERAMIC_DAYS;
    public static final ModConfigSpec.DoubleValue DETAILED_BONUS;
    public static final ModConfigSpec.DoubleValue WASH_PRICE;
    public static final ModConfigSpec.DoubleValue BAY_PRICE;
    public static final ModConfigSpec.IntValue BAY_SECONDS;
    public static final ModConfigSpec.DoubleValue LANCE_REACH;

    public static final ModConfigSpec.BooleanValue GIVE_MANUAL;

    public static final ModConfigSpec.IntValue GARAGE_MAX_WIDTH;
    public static final ModConfigSpec.IntValue GARAGE_MAX_HEIGHT;
    public static final ModConfigSpec.DoubleValue GARAGE_REACH;
    public static final ModConfigSpec.IntValue GARAGE_CLOSE_SECONDS;
    public static final ModConfigSpec.DoubleValue GARAGE_HOUR_PRICE;
    public static final ModConfigSpec.DoubleValue GARAGE_DAY_PRICE;

    public static final ModConfigSpec.DoubleValue PAVING_SPEED;
    public static final ModConfigSpec.DoubleValue PAVER_ASPHALT_PRICE;
    public static final ModConfigSpec.DoubleValue PAVER_PAINT_PRICE;
    public static final ModConfigSpec.DoubleValue PAVER_SLAB_PRICE;
    public static final ModConfigSpec.DoubleValue PAVER_FILL_PRICE;
    public static final ModConfigSpec.DoubleValue PAVER_POLE_PRICE;
    public static final ModConfigSpec.DoubleValue PAVER_LAMP_PRICE;
    public static final ModConfigSpec.DoubleValue PAVER_RAILING_PRICE;
    public static final ModConfigSpec.DoubleValue MACHINE_POWER;
    public static final ModConfigSpec.DoubleValue MACHINE_MAX_HARDNESS;
    public static final ModConfigSpec.DoubleValue MACHINE_DIG_FUEL;
    public static final ModConfigSpec.DoubleValue MACHINE_SLOPE;
    public static final ModConfigSpec.IntValue EXCAVATOR_BUCKET;
    public static final ModConfigSpec.IntValue LOADER_BUCKET;
    public static final ModConfigSpec.IntValue BULLDOZER_BLADE;
    public static final ModConfigSpec.DoubleValue BULLDOZER_SPEED;
    public static final ModConfigSpec.IntValue BULLDOZER_FILL_DEPTH;
    public static final ModConfigSpec.BooleanValue CRANE_LIFTS_BLOCKS;
    public static final ModConfigSpec.DoubleValue LOOSE_PARTS;
    public static final ModConfigSpec.BooleanValue OVERHEATING;
    public static final ModConfigSpec.BooleanValue CAR_BATTERIES;
    /** Whether junkyards, lone wrecks and old barns turn up in the world. */
    public static final ModConfigSpec.BooleanValue WRECK_SITES;
    public static final ModConfigSpec.DoubleValue PARTS_VALUE;
    public static final ModConfigSpec.BooleanValue ENGINE_FAILURES;
    public static final ModConfigSpec.BooleanValue DRIVELINE_FAILURES;
    public static final ModConfigSpec.BooleanValue TURBO_FAILURES;
    public static final ModConfigSpec.BooleanValue SUPERCHARGER_FAILURES;
    public static final ModConfigSpec.BooleanValue NITROUS_FAILURES;
    public static final ModConfigSpec.BooleanValue COOLING_FAILURES;
    public static final ModConfigSpec.BooleanValue SPRING_FAILURES;
    public static final ModConfigSpec.BooleanValue FUEL_LEAKS;
    public static final ModConfigSpec.BooleanValue FUEL_STARVATION;
    public static final ModConfigSpec.BooleanValue RESTOMODS;
    public static final ModConfigSpec.BooleanValue SHOP_TOOLS;
    public static final ModConfigSpec.BooleanValue TRAILER_WEIGHT;
    public static final ModConfigSpec.BooleanValue TRAILER_SPILLS;
    public static final ModConfigSpec.BooleanValue PLOWS;
    public static final ModConfigSpec.BooleanValue FIELD_WORK;
    public static final ModConfigSpec.BooleanValue TRAMPLES;
    public static final ModConfigSpec.BooleanValue HAY_DRIES;
    public static final ModConfigSpec.DoubleValue GRASS_REGROWS;
    public static final ModConfigSpec.BooleanValue BALES_FEED;
    public static final ModConfigSpec.BooleanValue CRUSHING;
    public static final ModConfigSpec.BooleanValue CRUSH_ANYONES;
    public static final ModConfigSpec.BooleanValue JET_BLAST;
    public static final ModConfigSpec.IntValue SOUND_REACH;
    public static final ModConfigSpec.BooleanValue BASS_ALARMS;
    public static final ModConfigSpec.DoubleValue MACHINIST_PRACTICE;
    public static final ModConfigSpec.BooleanValue WELD_FAILURES;
    public static final ModConfigSpec.BooleanValue PAINT_COSTS;
    public static final ModConfigSpec.BooleanValue FUSES_BLOW;
    public static final ModConfigSpec.BooleanValue WHEEL_BALANCE;
    public static final ModConfigSpec.BooleanValue BRAKE_HEAT;
    public static final ModConfigSpec.BooleanValue BRAKE_LOCKING;
    public static final ModConfigSpec.BooleanValue ALIGNMENT;
    public static final ModConfigSpec.BooleanValue SERVICING;
    public static final ModConfigSpec.DoubleValue SERVICE_WEAR;
    public static final ModConfigSpec.DoubleValue FAULTS;
    public static final ModConfigSpec.BooleanValue SIRENS_SCARE;

    public static final ModConfigSpec.DoubleValue STOP_REACH;
    public static final ModConfigSpec.BooleanValue VILLAGER_PASSENGERS;
    public static final ModConfigSpec.DoubleValue VILLAGER_FARE;
    public static final ModConfigSpec.DoubleValue VILLAGER_CHANCE;

    public static final ModConfigSpec.BooleanValue VILLAGER_CUSTOMERS;
    public static final ModConfigSpec.DoubleValue VILLAGER_FOOD_BUDGET;

    public static final ModConfigSpec.DoubleValue POSTAGE;
    public static final ModConfigSpec.DoubleValue MAIL_REACH;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("fuel");
        FUEL_USE = builder
                .comment("Multiplies how much fuel cars burn per block driven. 0.5 doubles every car's range; 0 makes driving free.")
                .defineInRange("consumptionMultiplier", 1.0, 0.0, 100.0);
        IDLE_FUEL_USE = builder
                .comment("MJ burned every tick while someone sits in the driver's seat, even standing still. A bucket of light fuel holds 90,000 MJ.")
                .defineInRange("idleBurnPerTick", 0.5, 0.0, 10_000.0);
        BUCKET_FUELING = builder
                .comment("Lets players pour fuel into a car straight from a bucket or tank item, without a gas pump.")
                .define("allowBucketFueling", true);
        FALLBACK_FUEL_ENERGY = builder
                .comment("MJ per bucket for a fluid in the reikocars:gasoline or reikocars:diesel tag that BuildCraft has no fuel value for.")
                .defineInRange("fallbackEnergyPerBucket", 90_000.0, 1.0, 100_000_000.0);
        builder.pop();

        builder.push("driving");
        SPEED = builder
                .comment("Multiplies every car's top speed and acceleration.")
                .defineInRange("speedMultiplier", 1.0, 0.1, 3.0);
        DRIFTING = builder
                .comment("Whether pulling the handbrake in a turn breaks a car's back wheels loose, so it can be drifted. If not, it only brakes.")
                .define("drifting", true);
        MUD_DEPTH = builder
                .comment("How deep cars sink into mud, sand, deep snow and wet dirt, against how deep those come: 0 and they never sink, nor get stuck.")
                .defineInRange("mudDepth", 1.0, 0.0, 2.0);
        TIRE_PRESSURE = builder
                .comment("Whether letting the air out of a car's tires does anything: more grip off the road, and less speed and more wear on it.")
                .define("tirePressure", true);
        ROCK_CRAWLING = builder
                .comment("Whether cars in low range climb ledges slowly, and taller ones than a block if they're built for it. If not, low range is only slow.")
                .define("rockCrawling", true);
        DEEP_WATER = builder
                .comment("Whether a custom car's engine stalls, and has to dry out, once the water it's driving through is over what it breathes from: the hood, or the top of its snorkel.")
                .define("deepWater", true);
        OFF_ROAD_SPEED = builder
                .comment("Top speed on grass, dirt, sand, snow and the other blocks in the reikocars:off_road tag, as a fraction",
                        "of full speed. The off-roader ignores this. Set to 1.0 to drive everywhere at full speed.")
                .defineInRange("offRoadSpeedFactor", 0.6, 0.05, 1.0);
        ROAD_SPEED = builder
                .comment("Top speed on asphalt (the reikocars:road block tag), as a multiple of full speed. Tires also wear a quarter",
                        "slower there. Set to 1.0 for no speed bonus.")
                .defineInRange("roadSpeedFactor", 1.15, 1.0, 2.0);
        RUN_OVER_DAMAGE = builder
                .comment("Damage a car does to a mob it hits, per block per tick of speed (a sedan at full speed goes about 0.9).",
                        "Players are only hurt when PvP is on. 0 turns it off.")
                .defineInRange("runOverDamage", 6.0, 0.0, 100.0);
        LOCK_NEW_CARS = builder
                .comment("Whether a newly placed car starts locked, so only its owner can get in until they unlock it.")
                .define("lockNewCars", true);
        REQUIRE_KEYS = builder
                .comment("Whether a car needs one of its keys in the driver's inventory to start, even for its owner (who cuts keys",
                        "from Blank Keys). If false, keys only let other players into locked cars and lock them.")
                .define("requireKeys", true);
        ALARM_SECONDS = builder
                .comment("How long a car alarm sounds, in seconds, once someone without a key hits a locked car or tries to get in.",
                        "0 turns car alarms off.")
                .defineInRange("alarmSeconds", 30, 0, 600);
        CAR_THEFT = builder
                .comment("Whose cars can be got into with a Lock Pick Set, and started without their key by hotwiring them, besides one's own:",
                        "NOBODY's, those of an OWNER_ONLINE at the time, or ANYBODY's. (Never one that's impounded, for sale, rented out or shut in a garage.)")
                .defineEnum("carTheft", com.reiko.cars.security.Theft.Rule.NOBODY);
        SELF_DRIVING = builder
                .comment("Whether custom cars may steer themselves: keeping to a lane, parking, and coming when they're called. If false,",
                        "cruise control still holds a speed and a distance, and a lane camera still warns, but nothing turns the wheel.")
                .define("selfDriving", true);
        SUMMON_RANGE = builder
                .comment("From how far away a car may be called, in blocks, whatever its own part would manage. 0 means nobody can call one.")
                .defineInRange("summonRange", 128, 0, 512);
        REAL_HEADLIGHTS = builder
                .comment("Whether headlights light up the road ahead in the dark (and police and ambulance beacons light up",
                        "the car while the siren's on), with invisible light blocks that move along with the car. If false,",
                        "the lights only glow.")
                .define("realHeadlights", true);
        builder.pop();

        builder.push("pumps");
        DEFAULT_PUMP_PRICE = builder
                .comment("Price per bucket a newly placed gas pump starts at. The owner can change it.")
                .defineInRange("defaultPricePerBucket", 4.0, 0.0, 1_000_000.0);
        PUMP_CAPACITY = builder
                .comment("Buckets of fuel a gas pump holds.")
                .defineInRange("capacityBuckets", 16, 1, 1000);
        HOSE_LENGTH = builder
                .comment("How close, in blocks, a car must be to a pump to fill up.")
                .defineInRange("hoseLength", 6.0, 1.0, 32.0);
        builder.pop();

        builder.push("charging");
        DEFAULT_CHARGE_PRICE = builder
                .comment("Price per 1,000 MJ a newly placed charging station starts at. The owner can change it. An electric car's",
                        "battery holds 30,000 to 200,000 MJ.")
                .defineInRange("defaultPricePer1000MJ", 0.05, 0.0, 1_000_000.0);
        CHARGER_CAPACITY = builder
                .comment("MJ a charging station stores, from BuildCraft engines and kinesis pipes (or other mods' energy cables). It",
                        "charges cars from that store, so a few engines can keep it topped up between customers. Cars must be",
                        "within pumps.hoseLength blocks of it to charge.")
                .defineInRange("capacityMJ", 500_000, 1_000, 100_000_000);
        HOME_CHARGER_SPEED = builder
                .comment("How fast home chargers charge. At 1, the plain one puts 15 MJ a tick in a car (18,000 a minute) and the fast one",
                        "60 (72,000 a minute), if the car takes it that fast. Their cables reach as far as pumps.hoseLength.")
                .defineInRange("homeChargerSpeed", 1.0, 0.1, 100.0);
        HOME_POWER_PRICE = builder
                .comment("What the charger's owner's bank pays per 1,000 MJ that a home charger takes off the grid. At 0, it's free. Power from",
                        "BuildCraft engines, pipes or other mods' cables is always free, and is used first.")
                .defineInRange("homePowerPer1000MJ", 0.06, 0.0, 1_000_000.0);
        HOME_POWER_NIGHT = builder
                .comment("What it costs at night, as a share of that.")
                .defineInRange("homePowerAtNight", 0.5, 0.0, 1.0);
        builder.pop();

        builder.push("fireTruck");
        WATER_TANK = builder
                .comment("Buckets of water a fire truck's tank holds.")
                .defineInRange("waterTankBuckets", 10, 1, 100);
        HOSE_REACH = builder
                .comment("How far, in blocks, someone with a fire hose can be from their fire truck and still spray.")
                .defineInRange("hoseLength", 16.0, 2.0, 64.0);
        HOSE_FLOW = builder
                .comment("Millibuckets of water the fire hose sprays a tick (20 ticks a second). At 10, a full tank of 10 buckets",
                        "lasts 50 seconds.")
                .defineInRange("hoseFlow", 10, 1, 1000);
        LADDER_HEIGHT = builder
                .comment("How many blocks up from the ground the fire truck's ladder reaches, fully out. It stops short of anything",
                        "above it.")
                .defineInRange("ladderHeight", 16, 7, 17);
        HYDRANT_CAPACITY = builder
                .comment("Buckets of water a fire hydrant holds, piped in by BuildCraft (or any mod's) pipes from a pump.")
                .defineInRange("hydrantCapacityBuckets", 8, 1, 1000);
        ENDLESS_HYDRANTS = builder
                .comment("Whether fire hydrants never run dry, as if on the water mains, with no pipes needed.")
                .define("endlessHydrants", false);
        PAID_FIRES_PER_DAY = builder
                .comment("How many fires a day (a Minecraft day) the Firefighter job pays each player for putting out. Fires near",
                        "where they lit one themselves in the last ten minutes, and fires that never go out (on netherrack and",
                        "the like), never pay.")
                .defineInRange("paidFiresPerDay", 64, 0, 100_000);
        builder.pop();

        builder.push("loans");
        LOANS_ENABLED = builder
                .comment("Whether cars for sale on a dealership's lot can be bought on finance: a down payment now, the rest a day at a time.")
                .define("enabled", true);
        LOAN_DOWN_PAYMENT = builder
                .comment("The share of the price paid down (0.2 is 20%). Sales tax on the whole price is paid with it.")
                .defineInRange("downPayment", 0.2, 0.0, 1.0);
        LOAN_INTEREST = builder
                .comment("Interest on the rest, all told (0.1 is 10% on top).")
                .defineInRange("interestRate", 0.1, 0.0, 10.0);
        LOAN_DAYS = builder
                .comment("How many daily payments (one a Minecraft day, from the bank account to the dealer) it's paid off in.")
                .defineInRange("days", 10, 1, 1000);
        LOAN_MISSES = builder
                .comment("Missed payments in a row before the car is repossessed: taken to the impound lot nearest the dealership.")
                .defineInRange("missedPaymentsToRepossess", 3, 1, 100);
        LOAN_RECLAIM_DAYS = builder
                .comment("Days a repossessed car's owner has to get it back (paying the missed payments and the lot's fee) before",
                        "it's the dealer's.")
                .defineInRange("reclaimDays", 5, 1, 1000);
        builder.pop();

        builder.push("impound");
        IMPOUND_LOT_RADIUS = builder
                .comment("How far from an impound office its lot reaches, in blocks: a towed car put down within it is impounded.")
                .defineInRange("lotRadius", 10.0, 2.0, 64.0);
        IMPOUND_FEE = builder
                .comment("The release fee a newly placed impound office starts at. Its owner can change it.")
                .defineInRange("defaultReleaseFee", 50.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("rentals");
        RENTAL_LOT_RADIUS = builder
                .comment("How far from a rental desk its lot reaches, in blocks: the owner's cars parked within it are its fleet.")
                .defineInRange("lotRadius", 10.0, 2.0, 64.0);
        RENTAL_PRICE = builder
                .comment("A day's rent for every kind of car at a newly placed rental desk. Its owner can change each.")
                .defineInRange("defaultPricePerDay", 15.0, 0.0, 1_000_000.0);
        RENTAL_MAX_DAYS = builder
                .comment("The most Minecraft days (20 minutes each) a car can be rented for at once.")
                .defineInRange("maxDays", 7, 1, 100);
        builder.pop();

        builder.push("licenses");
        LICENSE_REQUIRED = builder
                .comment("Whether a player needs a valid driver's license (passed at a DMV, not suspended) to drive at all. If false,",
                        "anyone can drive, but cameras and police fine unlicensed drivers (see unlicensedFine).")
                .define("required", false);
        UNLICENSED_FINE = builder
                .comment("The fine for driving without a valid license: added when a red-light or speed camera catches an unlicensed",
                        "driver (paid to the camera's owner), and what a police officer's Ticket Book charges. 0 turns both off.")
                .defineInRange("unlicensedFine", 25.0, 0.0, 1_000_000.0);
        RED_LIGHT_POINTS = builder
                .comment("Penalty points on the driver's license for running a red light caught on camera.")
                .defineInRange("redLightPoints", 3, 0, 100);
        SPEEDING_POINTS = builder
                .comment("Penalty points on the driver's license for speeding caught on camera.")
                .defineInRange("speedingPoints", 2, 0, 100);
        MAX_POINTS = builder
                .comment("Points that suspend a license.")
                .defineInRange("maxPoints", 12, 1, 1000);
        POINTS_DAYS = builder
                .comment("How many Minecraft days (20 minutes each) penalty points stay on a license.")
                .defineInRange("pointsLastDays", 7, 1, 1000);
        SUSPENSION_DAYS = builder
                .comment("How many Minecraft days a suspension lasts.")
                .defineInRange("suspensionDays", 3, 1, 1000);
        TEST_MINUTES = builder
                .comment("Minutes (real time) a driving test allows to get round the DMV's cones.")
                .defineInRange("testMinutes", 5, 1, 60);
        ROUTE_RADIUS = builder
                .comment("How far from a DMV its owner's numbered traffic cones can be and still be on its test route.")
                .defineInRange("routeRadius", 128.0, 8.0, 1024.0);
        TEST_FEE = builder
                .comment("What a newly placed DMV charges for the driving test (the license comes with passing). Its owner can change it.")
                .defineInRange("defaultTestFee", 25.0, 0.0, 1_000_000.0);
        REPLACE_FEE = builder
                .comment("What a newly placed DMV charges for a replacement license card. Its owner can change it.")
                .defineInRange("defaultReplaceFee", 10.0, 0.0, 1_000_000.0);
        DMV_REACH = builder
                .comment("How close to a DMV a car must be parked for its owner to buy it a custom plate there.")
                .defineInRange("dmvReach", 10.0, 2.0, 64.0);
        builder.pop();

        builder.push("tuning");
        TUNING_REACH = builder
                .comment("How close a car must be to a Tuning Bench to be worked on.")
                .defineInRange("benchReach", 6.0, 2.0, 32.0);
        DEFAULT_KIT_PRICE = builder
                .comment("What a newly placed Tuning Bench charges to fit each kind of kit from its stock. Its owner can change each.")
                .defineInRange("defaultKitPrice", 40.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("racing");
        TRACK_RADIUS = builder
                .comment("How far from a Race Control its owner's numbered race flags can be and still be on its track.")
                .defineInRange("trackRadius", 256.0, 16.0, 2048.0);
        ENTRY_FEE = builder
                .comment("A newly placed Race Control's entry fee for a race (it all goes in the pot). Its owner can change it.")
                .defineInRange("defaultEntryFee", 10.0, 0.0, 1_000_000.0);
        HOUSE_CUT = builder
                .comment("The share of a race's pot a newly placed Race Control's owner keeps (0.1 is 10%); the winner gets the rest.")
                .defineInRange("defaultHouseCut", 0.1, 0.0, 1.0);
        RACE_LAPS = builder
                .comment("Laps in a race at a newly placed Race Control. Its owner can change it (1 to 10).")
                .defineInRange("defaultLaps", 3, 1, 10);
        RACE_MINUTES = builder
                .comment("How long a race or time trial can run, in minutes, before whoever hasn't finished is out.")
                .defineInRange("raceMinutes", 10, 1, 60);
        builder.pop();

        builder.push("plates");
        CUSTOM_PLATE_PRICE = builder
                .comment("What a newly placed DMV charges for a custom license plate. Its owner can change it.")
                .defineInRange("defaultCustomPlatePrice", 100.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("wear");
        WEAR = builder
                .comment("Multiplies wear and tear from driving: oil, engine, tires and brakes, cars' and trailers'. At 1, a car needs",
                        "an oil change about every 50,000 blocks, new tires every 80,000 and brakes after about 550 hard stops. 0 turns wear off.")
                .defineInRange("wearMultiplier", 1.0, 0.0, 100.0);
        CRASH_DAMAGE = builder
                .comment("Multiplies the body damage cars take hitting walls, other vehicles and mobs (and trailers in crashes and",
                        "jackknifes). At 1, a sedan driven into a wall at full speed loses 45% of its body. 0 turns crash damage off.")
                .defineInRange("crashDamageMultiplier", 1.0, 0.0, 10.0);
        CRASH_BOTH = builder
                .comment("Whether a car that's run into by another is damaged too (and the people in it hurt), and not only the one that ran into it.")
                .define("crashDamagesBoth", true);
        CRASH_INJURIES = builder
                .comment("Multiplies how badly crashes hurt the people in the car. At 1, running into a wall at 36 mph takes about 5 hearts off somebody",
                        "with no seat belt on, and 1 heart off somebody with one. 0 turns that off: nobody's ever hurt.")
                .defineInRange("crashInjuries", 1.0, 0.0, 10.0);
        CRASH_EJECTS = builder
                .comment("Whether people with no seat belt on can go through the windshield in a hard crash, and riders come off motorcycles, quads and snowmobiles.")
                .define("thrownFromCrashes", true);
        HAND_BODYWORK = builder
                .comment("Whether dents can be taken out by hand, with a body hammer, filler, a sanding block and touch-up paint. (New Body Panels always do.)")
                .define("handBodywork", true);
        FILLER_SECONDS = builder
                .comment("How long body filler takes to set before it can be sanded, in seconds.")
                .defineInRange("fillerSeconds", 10, 0, 600);
        BREAKDOWNS = builder
                .comment("Whether a car with a worn-out part (at 0%) breaks down and won't run until it's repaired (and a trailer can't be towed).",
                        "If false, worn parts only make it slower, thirstier and worse at stopping.")
                .define("breakdowns", true);
        BENCH_REACH = builder
                .comment("How close, in blocks, a car must be to a repair bench to be worked on.")
                .defineInRange("repairBenchReach", 6.0, 1.0, 32.0);
        DEFAULT_PART_PRICE = builder
                .comment("Price per part a newly placed repair bench charges for each kind of part. The owner can change them.")
                .defineInRange("defaultPricePerPart", 20.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("fares");
        BUS_FARE = builder
                .comment("The fare a new city bus charges each passenger who gets on (plus sales tax), paid to the driver. Its owner can change it.")
                .defineInRange("busFare", 2.0, 0.0, 1_000_000.0);
        TAXI_START = builder
                .comment("What a new taxi's meter starts at for a ride. Its owner can change it.")
                .defineInRange("taxiStartingFare", 3.0, 0.0, 1_000_000.0);
        TAXI_PER_100 = builder
                .comment("What a new taxi's meter adds for every 100 blocks driven. Its owner can change it.")
                .defineInRange("taxiFarePer100Blocks", 1.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("busStops");
        STOP_REACH = builder
                .comment("How close a bus has to be to a bus stop for its driver to open the doors there (G), in blocks.")
                .defineInRange("stopReach", 8.0, 2.0, 32.0);
        VILLAGER_PASSENGERS = builder
                .comment("Whether villagers near a stop on a bus's route get on when it opens its doors, ride to another stop on the",
                        "route and pay the driver when they get off there.")
                .define("villagerPassengers", true);
        VILLAGER_FARE = builder
                .comment("What a villager pays the driver when they get off at their stop. It's new money, not taken from anyone. 0 for free.")
                .defineInRange("villagerFare", 1.0, 0.0, 1_000_000.0);
        VILLAGER_CHANCE = builder
                .comment("The chance each villager waiting by a stop gets on (at most three a stop).")
                .defineInRange("villagerChance", 0.5, 0.0, 1.0);
        builder.pop();

        builder.push("foodTrucks");
        VILLAGER_CUSTOMERS = builder
                .comment("Whether villagers near a food truck that's open walk over, buy something and eat it, about once every half a day each.")
                .define("villagerCustomers", true);
        VILLAGER_FOOD_BUDGET = builder
                .comment("The most a villager pays for food, for every half a hunger bar's haunch it fills (a burger fills 12). It's new money, not",
                        "taken from anyone. They won't buy what's dearer than that.")
                .defineInRange("villagerBudget", 0.6, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("sales");
        DEALERSHIP_REACH = builder
                .comment("How close, in blocks, a car must be to a dealership to be on its lot: for sale there, or to trade in.")
                .defineInRange("dealershipReach", 10.0, 2.0, 48.0);
        builder.pop();

        builder.push("parking");
        PARKING_RATE = builder
                .comment("What a new parking meter charges per 10 minutes. Its owner can change it.")
                .defineInRange("ratePer10Minutes", 0.5, 0.0, 1_000_000.0);
        PARKING_FINE = builder
                .comment("A new parking meter's fine for overstaying, taken from the car owner's bank account. Its owner can change it.")
                .defineInRange("fine", 10.0, 0.0, 1_000_000.0);
        PARKING_GRACE = builder
                .comment("Seconds a car can stand at a meter, unpaid or after its time runs out, before it's ticketed.")
                .defineInRange("graceSeconds", 60, 0, 3600);
        PARKING_FINE_EVERY = builder
                .comment("Seconds between further tickets for a car that stays at a meter unpaid.")
                .defineInRange("fineEverySeconds", 900, 30, 86_400);
        builder.pop();

        builder.push("tolls");
        TOLL = builder
                .comment("The toll a new toll booth charges to lift its gates. Its owner can change it.")
                .defineInRange("toll", 2.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("insurance");
        INSURANCE_PREMIUM = builder
                .comment("What a new insurance office charges for one term of cover on a car. Its owner can change it.")
                .defineInRange("premium", 10.0, 0.0, 1_000_000.0);
        INSURANCE_DEDUCTIBLE = builder
                .comment("A new insurance office's deductible: the part of each claim the car's owner pays themselves.")
                .defineInRange("deductible", 10.0, 0.0, 1_000_000.0);
        INSURANCE_LIMIT = builder
                .comment("The most a new insurance office pays out on one claim.")
                .defineInRange("claimLimit", 100.0, 0.0, 1_000_000.0);
        INSURANCE_TERM_DAYS = builder
                .comment("How many Minecraft days one term of cover lasts.")
                .defineInRange("termDays", 7, 1, 365);
        INSURANCE_REACH = builder
                .comment("How close, in blocks, a car must be parked to an insurance office to be insured there.")
                .defineInRange("officeReach", 10.0, 2.0, 64.0);
        builder.pop();

        builder.push("roads");
        GREEN_SECONDS = builder
                .comment("How long a traffic light stays green, in seconds. All lights share one clock: those facing north or south",
                        "are green while those facing east or west are red, and the other way round.")
                .defineInRange("greenSeconds", 10.0, 1.0, 300.0);
        YELLOW_SECONDS = builder
                .comment("How long a traffic light shows yellow before it turns red, in seconds.")
                .defineInRange("yellowSeconds", 3.0, 0.5, 30.0);
        ALL_RED_SECONDS = builder
                .comment("How long every light at a crossing shows red between one way's yellow and the other's green, in seconds.")
                .defineInRange("allRedSeconds", 1.0, 0.0, 30.0);
        RED_LIGHT_FINE = builder
                .comment("A new traffic light's red-light camera fine, paid from the car owner's bank account to the light's owner.",
                        "Its owner can change it, or set 0 to turn the camera off.")
                .defineInRange("redLightFine", 15.0, 0.0, 1_000_000.0);
        SPEEDING_FINE = builder
                .comment("A new speed limit sign's speed camera fine. Its owner can change it, or set 0 to turn the camera off.")
                .defineInRange("speedingFine", 20.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.push("mail");
        POSTAGE = builder
                .comment("Postage for a parcel sent by mail van, paid by the sender (plus sales tax) and earned by whoever delivers it.",
                        "Dropping a parcel into its addressee's own mailbox by hand is always free.")
                .defineInRange("postage", 2.0, 0.0, 1_000_000.0);
        MAIL_REACH = builder
                .comment("How close, in blocks, the mail van must be to a mailbox to collect and deliver its mail.")
                .defineInRange("mailVanReach", 3.0, 1.0, 16.0);
        builder.pop();

        builder.push("weather");
        RAIN_GRIP = builder
                .comment("How much of its grip a car keeps on a wet road, in the rain (0.8 is 80%): less grip means longer stops and",
                        "sliding wide in hard turns. Winter tires win half the loss back, off-road tires a fifth; sport tires lose more.")
                .defineInRange("rainGrip", 0.8, 0.1, 1.0);
        STORM_GRIP = builder
                .comment("How much grip a car keeps in a thunderstorm.")
                .defineInRange("stormGrip", 0.65, 0.1, 1.0);
        SNOW_GRIP = builder
                .comment("How much grip a car keeps in falling snow or on snow. Winter tires win most of the loss back, off-road tires",
                        "a third. Ice is as slippery as its block, though winter tires bite into it.")
                .defineInRange("snowGrip", 0.55, 0.1, 1.0);
        LIGHTNING_PER_HOUR = builder
                .comment("How often, on average, lightning strikes a car out in a thunderstorm, per car per hour. 0 turns it off.")
                .defineInRange("lightningStrikesPerHour", 6.0, 0.0, 3600.0);
        LIGHTNING_DAMAGE = builder
                .comment("How much of its body's condition a car loses to a lightning strike (0.08 is 8%). The people inside are safe.")
                .defineInRange("lightningBodyDamage", 0.08, 0.0, 1.0);
        WEATHER_HEADLIGHTS = builder
                .comment("Whether headlights also light the road in rain, snow and storms, not only in the dark.")
                .define("headlightsInBadWeather", true);
        SNOW_ON_CARS = builder
                .comment("Whether snow builds up on cars parked in falling snow (it blows off once they're driven).")
                .define("snowOnCars", true);
        SEASONS = builder
                .comment("The seasons: CHANGING goes round the year; SPRING, SUMMER, AUTUMN or WINTER is always that one; and OFF has none, so",
                        "it's as warm as the biome is all year. They change how warm it is, for cars, and what falls in winter: see below. With",
                        "Serene Seasons installed the year is that mod's, unless this is OFF.")
                .defineEnum("seasons", com.reiko.cars.climate.Season.Rule.CHANGING);
        SEASON_DAYS = builder
                .comment("How many of Minecraft's days (20 minutes each) a season lasts. A world starts on the first day of spring.")
                .defineInRange("seasonDays", 7, 1, 1000);
        WINTER_SNOW = builder
                .comment("Whether it snows in winter where it'd rain otherwise, all but in the warmest places. That snow's gone again in spring; snow",
                        "that was there anyway stays. Turn this off, or the seasons, if another mod has seasons of its own (all but Serene Seasons, and Reiko's Terrain and",
                        "Weather: with those it's off by itself).")
                .define("winterSnow", true);
        TEMPERATURE = builder
                .comment("How much the temperature matters to cars: the desert's heat makes custom cars' engines run hotter, and tires that aren't for",
                        "the cold go hard in it. 1 is normal, 0 turns it off.")
                .defineInRange("temperature", 1.0, 0.0, 2.0);
        COOLANT = builder
                .comment("Whether custom cars' radiators boil dry when they overheat, and freeze with nothing but water in them.")
                .define("coolant", true);
        FOGGY_WINDOWS = builder
                .comment("Whether cars' windows fog up, frost over and get muddy, till they're cleared.")
                .define("foggyWindows", true);
        BLACK_ICE = builder
                .comment("Whether there's black ice on bridges (a road with air under it) when it's freezing, at night or in the wet.")
                .define("blackIce", true);
        CHAIN_WEAR = builder
                .comment("How fast tire chains wear out: 1 is normal, about 1,200 blocks on a bare road and 10,000 on snow. 0 and they never wear or snap.")
                .defineInRange("chainWear", 1.0, 0.0, 10.0);
        TERRAIN_AND_WEATHER = builder
                .comment("With Reiko's Terrain and Weather installed, whether cars go by it: its seasons, temperature, snow and storms instead of the",
                        "ones above, and its wind, hail and tornadoes. Off, each mod goes its own way.")
                .define("terrainAndWeather", true);
        WIND = builder
                .comment("How hard a gale blows cars sideways, with Reiko's Terrain and Weather: tall and light ones most. 1 is normal, 0 turns it off.")
                .defineInRange("wind", 1.0, 0.0, 5.0);
        TORNADOES = builder
                .comment("How strong its tornadoes are to a car. At 1 a car's dragged about by most, and an EF2 or EF3 picks it up; trucks and buses take",
                        "more. 0 and they leave cars alone.")
                .defineInRange("tornadoes", 1.0, 0.0, 5.0);
        HAIL_DENTS = builder
                .comment("How much its hail dents cars left out in it, and cracks their windows. 1 is normal, 0 turns it off.")
                .defineInRange("hailDents", 1.0, 0.0, 10.0);
        builder.pop();

        builder.push("carWash");
        DIRT_RATE = builder
                .comment("How fast cars get dirty: 1 is normal (a thousand blocks off-road takes a clean car to filthy, mud four times",
                        "as fast, roads hardly at all, rain doubles it), 0 keeps them clean.")
                .defineInRange("dirtRate", 1.0, 0.0, 100.0);
        FILTHY_BODY_WEAR = builder
                .comment("How much of its body's condition a filthy car (three-quarters dirty or worse) loses a Minecraft day, as rust",
                        "sets in (0.03 is 3%). 0 turns it off.")
                .defineInRange("filthyBodyWearPerDay", 0.03, 0.0, 1.0);
        DIRTY_TRADE_IN_CUT = builder
                .comment("How much less a dealership pays for a filthy car than a clean one (0.15 is 15% less), less for one less dirty.")
                .defineInRange("dirtyTradeInCut", 0.15, 0.0, 1.0);
        WASH_PRICE = builder
                .comment("What a newly placed drive-through Car Wash charges a wash. Its owner can change it.")
                .defineInRange("defaultWashPrice", 15.0, 0.0, 1_000_000.0);
        BAY_PRICE = builder
                .comment("What a newly placed Wash Bay charges for its time (see bayTime). Its owner can change it.")
                .defineInRange("defaultBayPrice", 5.0, 0.0, 1_000_000.0);
        BAY_SECONDS = builder
                .comment("How many seconds of spraying a Wash Bay's price buys.")
                .defineInRange("baySeconds", 60, 10, 3600);
        LANCE_REACH = builder
                .comment("How far from its Wash Bay a pressure washer's hose reaches, in blocks.")
                .defineInRange("lanceReach", 8.0, 2.0, 32.0);
        builder.pop();

        builder.push("composites");
        CURE_SECONDS = builder
                .comment("How long carbon fiber and fiberglass take to harden in their mold by themselves, in seconds. (An Autoclave does it at once, and better.)")
                .defineInRange("cureSeconds", 180, 0, 86400);
        SPRINGS_BACK = builder
                .comment("Whether carbon fiber and fiberglass body parts take a crash in their own way: small knocks spring back out, and hard ones crack them. If not, they dent like metal.")
                .define("springsBack", true);
        builder.pop();

        builder.push("detailing");
        DETAILING = builder
                .comment("Whether cars' paint can be looked after by hand, with a clay bar, a polisher, wax and ceramic coating.")
                .define("detailing", true);
        WAX_SECONDS = builder
                .comment("How long wax takes to dry before it can be wiped off, in seconds. (Ceramic coating takes two thirds of that, and has to be wiped off within 40 seconds after.)")
                .defineInRange("waxSeconds", 12, 0, 600);
        WAX_DAYS = builder
                .comment("How many Minecraft days wax lasts, little by little, on a car that isn't in a garage. 0 and it never wears off.")
                .defineInRange("waxDays", 14.0, 0.0, 1000.0);
        CERAMIC_DAYS = builder
                .comment("How many Minecraft days ceramic coating lasts, the same way.")
                .defineInRange("ceramicDays", 90.0, 0.0, 1000.0);
        DETAILED_BONUS = builder
                .comment("How much more a car's worth when it's been polished to a mirror and coated (0.08 is 8% more), less for one that's only half as good.")
                .defineInRange("detailedBonus", 0.08, 0.0, 1.0);
        builder.pop();

        builder.push("guide");
        GIVE_MANUAL = builder
                .comment("Whether every player is given the Car Manual (the mod's guide book, which needs Patchouli) the first time they join.")
                .define("giveOnFirstJoin", true);
        builder.pop();

        builder.push("garages");
        GARAGE_MAX_WIDTH = builder
                .comment("The widest a garage door can be, in panels.")
                .defineInRange("maxWidth", 16, 1, 32);
        GARAGE_MAX_HEIGHT = builder
                .comment("The tallest a garage door can be, in panels.")
                .defineInRange("maxHeight", 10, 1, 16);
        GARAGE_REACH = builder
                .comment("How far from a garage door a car driving up to it opens it, in blocks.")
                .defineInRange("openReach", 8.0, 2.0, 24.0);
        GARAGE_CLOSE_SECONDS = builder
                .comment("How long a garage door a car opened stays open once nothing's going through, in seconds.")
                .defineInRange("closeSeconds", 3, 1, 60);
        GARAGE_HOUR_PRICE = builder
                .comment("What a new parking garage charges for an hour (a Minecraft hour, 50 seconds); its owner can change it.")
                .defineInRange("defaultPricePerHour", 1.0, 0.0, 1.0E6);
        GARAGE_DAY_PRICE = builder
                .comment("What a new parking garage charges for a day (a Minecraft day, 20 minutes); its owner can change it.")
                .defineInRange("defaultPricePerDay", 10.0, 0.0, 1.0E6);
        builder.pop();

        builder.push("roadPaver");
        PAVING_SPEED = builder
                .comment("How fast the road paver goes while it's laying road, in blocks a second.")
                .defineInRange("pavingSpeed", 4.0, 0.5, 8.0);
        PAVER_ASPHALT_PRICE = builder
                .comment("What the road paver pays for a block of asphalt it hasn't got (a slab costs half), from the driver's bank account.")
                .defineInRange("asphaltPrice", 0.10, 0.0, 1.0E6);
        PAVER_PAINT_PRICE = builder
                .comment("What it pays for each block's road marking when it has no Road Paint.")
                .defineInRange("paintPrice", 0.02, 0.0, 1.0E6);
        PAVER_SLAB_PRICE = builder
                .comment("What it pays for a slab of curb or sidewalk it hasn't got.")
                .defineInRange("slabPrice", 0.05, 0.0, 1.0E6);
        PAVER_FILL_PRICE = builder
                .comment("What it pays for a block of fill (earth or stone, to fill dips, and for bridge decks and pillars) it hasn't got.")
                .defineInRange("fillPrice", 0.02, 0.0, 1.0E6);
        PAVER_POLE_PRICE = builder
                .comment("What it pays for a Street Pole it hasn't got (each street lamp stands on four).")
                .defineInRange("polePrice", 0.25, 0.0, 1.0E6);
        PAVER_LAMP_PRICE = builder
                .comment("What it pays for a Street Lamp it hasn't got.")
                .defineInRange("lampPrice", 1.00, 0.0, 1.0E6);
        PAVER_RAILING_PRICE = builder
                .comment("What it pays for a block of wall for a bridge's railing it hasn't got (stone brick wall).")
                .defineInRange("railingPrice", 0.10, 0.0, 1.0E6);
        builder.pop();

        builder.push("construction");
        MACHINE_POWER = builder
                .comment("How fast the excavator, bulldozer and wheel loader dig, against the usual speed.")
                .defineInRange("digSpeed", 1.0, 0.1, 10.0);
        MACHINE_MAX_HARDNESS = builder
                .comment("The hardest block they dig: stone is 1.5, deepslate 3, a block of iron 5, ancient debris 30, obsidian 50.")
                .defineInRange("maxHardness", 10.0, 0.0, 100.0);
        MACHINE_DIG_FUEL = builder
                .comment("Fuel used for each block dug, in MJ (a bucket of diesel is 360,000).")
                .defineInRange("digFuel", 150.0, 0.0, 1.0E6);
        MACHINE_SLOPE = builder
                .comment("How steep a ramp the bulldozer and wheel loader make, in blocks down (or up) for each block along.")
                .defineInRange("rampSlope", 0.34, 0.05, 1.0);
        EXCAVATOR_BUCKET = builder
                .comment("How many blocks the excavator's bucket holds.")
                .defineInRange("excavatorBucket", 64, 1, 576);
        LOADER_BUCKET = builder
                .comment("How many blocks the wheel loader's bucket holds.")
                .defineInRange("loaderBucket", 128, 1, 1152);
        BULLDOZER_BLADE = builder
                .comment("How many blocks the bulldozer pushes in front of its blade before they start to spill off its ends.")
                .defineInRange("bulldozerBlade", 256, 1, 1728);
        BULLDOZER_SPEED = builder
                .comment("How fast the bulldozer goes with its blade down, in blocks a second.")
                .defineInRange("bulldozerSpeed", 3.5, 0.5, 8.0);
        BULLDOZER_FILL_DEPTH = builder
                .comment("How deep a dip it fills, in blocks; it drives down into anything deeper.")
                .defineInRange("fillDepth", 4, 0, 16);
        CRANE_LIFTS_BLOCKS = builder
                .comment("Whether the crane can lift blocks (with what's inside them), as well as vehicles.")
                .define("craneLiftsBlocks", true);
        builder.pop();

        builder.push("customCars");
        LOOSE_PARTS = builder
                .comment("How easily parts with loose bolts fall off a custom car on the road, against the usual (0 and they never do).")
                .defineInRange("looseParts", 1.0, 0.0, 10.0);
        OVERHEATING = builder
                .comment("Whether a custom car's engine overheats if it makes more heat than its radiator gets rid of.")
                .define("overheating", true);
        CAR_BATTERIES = builder
                .comment("Whether a custom car's battery runs down with no alternator (or too small a one) to charge it.")
                .define("batteries", true);
        WRECK_SITES = builder
                .comment("Whether junkyards, lone wrecks and old barns turn up in new parts of the world.")
                .define("wreckSites", true);
        PARTS_VALUE = builder
                .comment("What custom cars' parts are worth when a dealership's offered one, against the usual (which is about what they cost to make).")
                .defineInRange("partsValue", 1.0, 0.0, 1000.0);
        ENGINE_FAILURES = builder
                .comment("Whether an engine making more power than what's in it can take may break. (It wears out fast either way.)")
                .define("engineFailures", true);
        DRIVELINE_FAILURES = builder
                .comment("Whether what's in a gearbox, a driveline or an axle built up by hand may break, with more going through it than it can take. (The ones that come in one piece never do, and a clutch wears either way.)")
                .define("drivelineFailures", true);
        TURBO_FAILURES = builder
                .comment("Whether charge pipes may come off with more boost in them than their hoses hold, and a turbo built up by hand may burst if its wheels are spun too fast.")
                .define("turboFailures", true);
        SUPERCHARGER_FAILURES = builder
                .comment("Whether a supercharger built up by hand may break when it's asked for too much: belts snap, shafts shear, rotors that are fitted too close rub or seize, and an engine that knocks can backfire through it. (The ones that come in one piece never do.)")
                .define("superchargerFailures", true);
        NITROUS_FAILURES = builder
                .comment("Whether nitrous that's built up by hand may break things when there's too much of it: pistons melt, an engine that's hardly turning coughs it all back up, and bottles and lines let go when they get too hot. (Kits that come in one piece never do.)")
                .define("nitrousFailures", true);
        COOLING_FAILURES = builder
                .comment("Whether a radiator that was soldered badly drips, and coolant hoses burst with more pressure in them than they hold. Only for cooling that's built by hand.")
                .define("coolingFailures", true);
        SPRING_FAILURES = builder
                .comment("Whether springs that were wound by hand sag when a car comes down harder than their steel can stand, and snap when it's much harder. (Ready-made ones never do.)")
                .define("springFailures", true);
        FUEL_LEAKS = builder
                .comment("Whether a tank welded up by hand loses fuel through whatever holes were missed, and fuel lines do with more pressure in them than they hold.")
                .define("fuelLeaks", true);
        FUEL_STARVATION = builder
                .comment("Whether an engine stumbles when its fuel slops away from where it's wanted: in a hard corner, with carburetors or a tank built up by hand.")
                .define("fuelStarvation", true);
        RESTOMODS = builder
                .comment("Whether a ready-made car's engine, suspension and wheels can be swapped for custom ones. (Cars that have had it done keep them.)")
                .define("restomods", true);
        WORKSHOP_REACH = builder
                .comment("How far from a truck with a workshop on it a car can be, in blocks, to be welded, started, filled up or worked on with its air tools there. (Its crane goes as far as its boom does.)")
                .defineInRange("workshopReach", 10.0, 2.0, 32.0);
        SHOP_TOOLS = builder
                .comment("Whether that takes an Engine Hoist for the engine, and a Car Lift for the suspension and the wheels.")
                .define("shopTools", true);
        TRAILER_WEIGHT = builder
                .comment("Whether a custom trailer is as hard to pull, and to stop, as what's on it is heavy. (If not, they all pull like a finished one.)")
                .define("trailerWeight", true);
        TRAILER_SPILLS = builder
                .comment("Whether things now and then bounce out of an open custom trailer that's driven fast over rough ground.")
                .define("trailerSpills", true);
        PLOWS = builder
                .comment("Whether a snow plow on a custom truck clears snow, and piles it up beside the road.")
                .define("plows", true);
        CRUSHING = builder
                .comment("Whether monster trucks, and tanks on steel tracks, drive over cars and flatten them. (If not, they run into them, as any car does.)")
                .define("crushing", true);
        CRUSH_ANYONES = builder
                .comment("Whether they may flatten anybody's cars. If not, only their driver's own, and ones nobody owns.")
                .define("crushAnyonesCars", false);
        JET_BLAST = builder
                .comment("Whether a car's jet throws back and burns what's right behind it, and melts snow there. (Players only where they may fight each other.)")
                .define("jetBlast", true);
        SOUND_REACH = builder
                .comment("How far off the loudest sound system in a custom car is heard, at most, in blocks. (A plain car radio's heard from 24.)")
                .defineInRange("soundSystemReach", 64, 8, 128);
        BASS_ALARMS = builder
                .comment("Whether a really loud subwoofer sets off the alarms of locked cars parked near it, for a few seconds.")
                .define("bassSetsOffAlarms", true);
        MACHINIST_PRACTICE = builder
                .comment("How fast players get better at making parts on the lathe and milling machine, against the usual.")
                .defineInRange("machinistPractice", 1.0, 0.0, 100.0);
        WELD_FAILURES = builder
                .comment("Whether a custom car that's been badly welded together may break in two in a hard crash.")
                .define("weldFailures", true);
        PAINT_COSTS = builder
                .comment("Whether a Paint Booth uses up dyes, and what each finish is made with, for the paint it mixes.")
                .define("paintCosts", true);
        FUSES_BLOW = builder
                .comment("Whether a circuit in a custom car that draws too much blows its fuse, or burns its wires if there's too big a fuse in.")
                .define("fusesBlow", true);
        WHEEL_BALANCE = builder
                .comment("Whether wheels put together on a Tire Machine shake a car at speed (and wear their tires out sooner) until they've been balanced, and go out of balance again in crashes.")
                .define("wheelBalance", true);
        BRAKE_HEAT = builder
                .comment("Whether brakes made on a Brake Bench fade when they get too hot, and warp if they're kept that way. (They glow either way, and brakes that come ready made never mind.)")
                .define("brakeHeat", true);
        BRAKE_LOCKING = builder
                .comment("Whether wheels lock when a custom car with brakes of somebody's own, or something to set their balance with, has that set badly and is braked hard.")
                .define("brakeLocking", true);
        ALIGNMENT = builder
                .comment("Whether crashes and long drops knock a custom car's wheels out of line, if they've been set on an Alignment Rack or it's on arms, springs and shocks that were picked one by one, until it's been on a rack again.")
                .define("alignmentKnocks", true);
        SERVICING = builder
                .comment("Whether custom cars want servicing: their spark plugs, belts, filters and each brake pad wear out, and now and then something small goes wrong. (If not, they only wear as ready-made cars do.)")
                .define("servicing", true);
        SERVICE_WEAR = builder
                .comment("How fast spark plugs, belts and filters wear, against the usual (which is on top of the wear setting for all cars).")
                .defineInRange("servicingWear", 1.0, 0.0, 100.0);
        FAULTS = builder
                .comment("How often something goes wrong with a custom car all of a sudden, against the usual, which is about every 30,000 blocks (0 and nothing ever does).")
                .defineInRange("faults", 1.0, 0.0, 100.0);
        SIRENS_SCARE = builder
                .comment("Whether animals and villagers get out of the way of a custom car with its siren on.")
                .define("sirensScare", true);
        builder.pop();

        builder.push("farming");
        FIELD_WORK = builder
                .comment("Whether custom tractors, combines and what they pull work the ground: plow, sow, mow, bale, harvest and dig.")
                .define("fieldWork", true);
        TRAMPLES = builder
                .comment("Whether a tractor's hardest, narrowest wheels (cleated steel ones, and rice tires) break some of the crops they run over.")
                .define("trampling", true);
        HAY_DRIES = builder
                .comment("Whether cut grass left lying in the sun dries into hay by itself. (Raked up, it does at once.)")
                .define("hayDries", true);
        GRASS_REGROWS = builder
                .comment("How long mown grass takes to grow again, in random ticks, on average: 1 is about a minute, 8 about nine.")
                .defineInRange("grassRegrows", 8.0, 1.0, 10000.0);
        BALES_FEED = builder
                .comment("Whether animals near a round bale of hay or wheat eat from it, and have young, until there are 14 of them about.")
                .define("balesFeedAnimals", true);
        builder.pop();

        SPEC = builder.build();
    }

    private CarsConfig() {
    }

    /** A setting's value, or its default before the server config has loaded (in menus, or on a client not yet in a world). */
    public static double get(ModConfigSpec.DoubleValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static com.reiko.cars.security.Theft.Rule theft() {
        return SPEC.isLoaded() ? CAR_THEFT.get() : CAR_THEFT.getDefault();
    }

    public static com.reiko.cars.climate.Season.Rule seasons() {
        return SPEC.isLoaded() ? SEASONS.get() : SEASONS.getDefault();
    }

    public static boolean get(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static int get(ModConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
