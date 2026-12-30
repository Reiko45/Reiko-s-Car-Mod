package com.reiko.cars.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Per-player settings, in {@code config/reikocars-client.toml}. */
public final class CarsClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<SpeedUnit> SPEED_UNIT;
    public static final ModConfigSpec.BooleanValue SHOW_HUD;
    public static final ModConfigSpec.BooleanValue SHOW_ODOMETER;
    public static final ModConfigSpec.BooleanValue GPS_ON_MINIMAP;
    public static final ModConfigSpec.BooleanValue CARS_ON_MINIMAP;
    public static final ModConfigSpec.IntValue SIREN_VOLUME;
    public static final ModConfigSpec.IntValue ALARM_VOLUME;
    public static final ModConfigSpec.IntValue ENGINE_VOLUME;
    public static final ModConfigSpec.BooleanValue BUILT_ENGINES;
    public static final ModConfigSpec.IntValue BASS_VOLUME;
    public static final ModConfigSpec.BooleanValue BASS_SHAKES;
    public static final ModConfigSpec.BooleanValue WHEELS_SHAKE;
    public static final ModConfigSpec.BooleanValue BODIES_SWAY;
    public static final ModConfigSpec.EnumValue<com.reiko.cars.custom.Gearbox.Mode> SHIFTING;
    public static final ModConfigSpec.BooleanValue PAINT_REFLECTIONS;
    public static final ModConfigSpec.BooleanValue DRAWN_WRAPS;
    public static final ModConfigSpec.BooleanValue SHOW_DRIFT_SCORE;
    public static final ModConfigSpec.BooleanValue SHOW_OFF_ROAD_PANEL;
    public static final ModConfigSpec.IntValue WINDOW_FOG;
    public static final ModConfigSpec.BooleanValue SHOW_TEMPERATURE;
    public static final ModConfigSpec.IntValue SKID_MARK_SECONDS;
    public static final ModConfigSpec.BooleanValue DRIFT_CAMERA;
    public static final ModConfigSpec.BooleanValue BACKUP_CAMERA_PICTURE;
    public static final ModConfigSpec.IntValue BACKUP_CAMERA_PICTURES;
    public static final ModConfigSpec.BooleanValue BACKUP_CAMERA_ON_SCREEN;
    public static final ModConfigSpec.EnumValue<DashOnScreen> DASH_ON_SCREEN;
    public static final ModConfigSpec.IntValue DASHCAM_PICTURES;
    public static final ModConfigSpec.BooleanValue DASHCAM_SAVES_CRASHES;
    public static final ModConfigSpec.BooleanValue CALM_FLASHERS;
    public static final ModConfigSpec.BooleanValue AUTO_BUCKLE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SPEED_UNIT = builder.comment("Speedometer units: MPH or KMH.").defineEnum("speedUnit", SpeedUnit.MPH);
        SHOW_HUD = builder.comment("Show the speedometer and fuel gauge while in a car.").define("showHud", true);
        SHOW_ODOMETER = builder.comment("Show how far the car's been driven, under its speed.").define("showOdometer", true);
        SIREN_VOLUME = builder.comment("How loud police car, ambulance and fire truck sirens are, in percent: 100 is normal,",
                        "200 is about as loud as they were up close before 1.39.3, and 0 silences them. They're also turned down",
                        "with Minecraft's Friendly Creatures volume.")
                .defineInRange("sirenVolume", 100, 0, 200);
        ALARM_VOLUME = builder.comment("How loud car alarms are, in percent: 100 is normal, 200 is about as loud as they were",
                        "up close before 1.39.4, and 0 silences them (the owner is still told in chat). They're also turned",
                        "down with Minecraft's Friendly Creatures volume.")
                .defineInRange("alarmVolume", 100, 0, 200);
        ENGINE_VOLUME = builder.comment("How loud engines and exhausts are, in percent: 100 is normal, and 0 silences them.")
                .defineInRange("engineVolume", 100, 0, 200);
        BUILT_ENGINES = builder.comment("Give every custom car an engine sound of its own, worked out from its engine, camshaft, pipes and muffler.",
                        "Turn it off for the one simple engine sound all the other cars have.")
                .define("builtEngineSounds", true);
        BASS_VOLUME = builder.comment("How loud subwoofers are, in percent: 100 is normal, and 0 leaves only the ordinary radio. They're also turned",
                        "down with Minecraft's Jukebox/Note Blocks volume, as radios are.")
                .defineInRange("bassVolume", 100, 0, 200);
        BASS_SHAKES = builder.comment("Let a big subwoofer shake your view a little when you're close to it.")
                .define("bassShakes", true);
        WHEELS_SHAKE = builder.comment("Let a car's wheels shake your view a little at speed, sitting in it, if they aren't balanced.")
                .define("wheelsShake", true);
        BODIES_SWAY = builder.comment("Show custom cars leaning on their springs in corners, and dipping and squatting as they stop and go, with you in them. It's only to look at.")
                .define("bodiesSway", true);
        SHIFTING = builder.comment("How you shift a custom car with a manual gearbox: AUTOMATIC (it shifts itself), STICK (you shift, and the",
                        "clutch works itself) or CLUTCH (you do both, and can miss a gear or stall). A key at the wheel changes it too.")
                .defineEnum("shifting", com.reiko.cars.custom.Gearbox.Mode.AUTOMATIC);
        PAINT_REFLECTIONS = builder.comment("Draw what shiny paint finishes mirror, and the glitter in them. Turn it off to go easier on a slow computer, or",
                        "if a shader pack doesn't draw them right: the colors still change with where you look from.")
                .define("paintReflections", true);
        DRAWN_WRAPS = builder.comment("Show the wraps players have drawn for their cars. Turn it off to see every car in its own paint instead.")
                .define("drawnWraps", true);
        SHOW_DRIFT_SCORE = builder.comment("Show the score over the middle of the screen while the car you're in is drifting.")
                .define("showDriftScore", true);
        DRIFT_CAMERA = builder.comment("Turn your view some of the way toward where the car's going, rather than where its nose points, while it's sliding.")
                .define("driftCamera", true);
        SHOW_OFF_ROAD_PANEL = builder.comment("Show the off-road panel, bottom left, while you're driving in low range, with a locker on, with soft tires or stuck in",
                        "something: what each wheel's holding on to, the air in the tires, and how far the car's tipped or sunk.")
                .define("showOffRoadPanel", true);
        WINDOW_FOG = builder.comment("How thick the fog, frost and mud on cars' windows look, in percent: 100 is normal, and 0 doesn't draw any.")
                .defineInRange("windowFog", 100, 0, 100);
        SHOW_TEMPERATURE = builder.comment("Show how warm it is outside, the season and what the wipers and the heater are set to, by the dashboard.")
                .define("showTemperature", true);
        SKID_MARK_SECONDS = builder.comment("How long the marks sliding tires leave on the road stay there, in seconds; 0 for none at all.")
                .defineInRange("skidMarkSeconds", 90, 0, 600);
        BACKUP_CAMERA_PICTURE = builder.comment("Show a live picture of what's behind a custom car on its backup camera's screen. The world's drawn again for that,",
                        "small, while the camera's on: turn it off to go easier on a slow computer, and the screen shows the parking sensors",
                        "instead. (It does with a shader pack on, too.)")
                .define("backupCameraPicture", true);
        BACKUP_CAMERA_PICTURES = builder.comment("How many pictures a second a backup camera takes. More is smoother, and slower.")
                .defineInRange("backupCameraPicturesPerSecond", 20, 2, 60);
        BACKUP_CAMERA_ON_SCREEN = builder.comment("Show a backup camera's picture on the left of your screen too, and not only on the car's dash.")
                .define("backupCameraOnScreen", true);
        DASH_ON_SCREEN = builder.comment("Show the car's dash screen on the left of your own screen too: NEVER, OUTSIDE (while you're looking at the car from",
                        "outside, and can't see its dash) or ALWAYS.")
                .defineEnum("dashScreenOnScreen", DashOnScreen.OUTSIDE);
        DASHCAM_PICTURES = builder.comment("How many pictures a second a dashcam takes. The world's drawn again for each, small: fewer is easier on a slow",
                        "computer, and 0 is none, so that there's nothing to save. (There are none with a shader pack on, either.)")
                .defineInRange("dashcamPicturesPerSecond", 5, 0, 15);
        DASHCAM_SAVES_CRASHES = builder.comment("Save the dashcam's last half minute by itself when your car hits something. It's kept in the dashcam folder,",
                        "next to screenshots, as a moving picture (a .gif).")
                .define("dashcamSavesCrashes", true);
        CALM_FLASHERS = builder.comment("Make the lights of police cars, fire engines, ambulances and tow trucks that players build fade slowly from side to side,",
                        "rather than flash. (They do that with Minecraft's Hide Lightning Flashes on too.)")
                .define("calmFlashers", false);
        AUTO_BUCKLE = builder.comment("Do your seat belt up by itself whenever you get into a car. (A key does it up and undoes it too: see Controls.)")
                .define("autoBuckle", false);
        builder.comment("With Xaero's Minimap installed.").push("minimap");
        GPS_ON_MINIMAP = builder.comment("Show where the GPS is taking you as a waypoint on the minimap, in the world and on the world map.")
                .define("gpsDestination", true);
        CARS_ON_MINIMAP = builder.comment("Show your cars (and any you're renting) as waypoints on the minimap and in the world.")
                .define("yourCars", true);
        builder.pop();
        SPEC = builder.build();
    }

    private CarsClientConfig() {
    }

    /** When the dash screen's on the player's own as well. */
    public enum DashOnScreen {
        NEVER, OUTSIDE, ALWAYS
    }

    public enum SpeedUnit {
        MPH(44.7387, "hud.reikocars.mph"),
        KMH(72.0, "hud.reikocars.kmh");

        /** Multiplies blocks per tick (a block is a metre, a tick a twentieth of a second). */
        public final double perBlockPerTick;
        public final String translationKey;

        SpeedUnit(double perBlockPerTick, String translationKey) {
            this.perBlockPerTick = perBlockPerTick;
            this.translationKey = translationKey;
        }
    }

    public static SpeedUnit speedUnit() {
        return SPEC.isLoaded() ? SPEED_UNIT.get() : SpeedUnit.MPH;
    }

    public static com.reiko.cars.custom.Gearbox.Mode shifting() {
        return SPEC.isLoaded() ? SHIFTING.get() : com.reiko.cars.custom.Gearbox.Mode.AUTOMATIC;
    }

    public static void setShifting(com.reiko.cars.custom.Gearbox.Mode mode) {
        if (SPEC.isLoaded()) {
            SHIFTING.set(mode);
            SHIFTING.save();
        }
    }

    public static boolean showHud() {
        return !SPEC.isLoaded() || SHOW_HUD.get();
    }

    public static boolean showOdometer() {
        return !SPEC.isLoaded() || SHOW_ODOMETER.get();
    }

    public static boolean showOffRoadPanel() {
        return !SPEC.isLoaded() || SHOW_OFF_ROAD_PANEL.get();
    }

    public static boolean showDriftScore() {
        return !SPEC.isLoaded() || SHOW_DRIFT_SCORE.get();
    }

    /** 0 to 1. */
    public static float windowFog() {
        return SPEC.isLoaded() ? WINDOW_FOG.get() / 100.0F : 1.0F;
    }

    public static boolean showTemperature() {
        return !SPEC.isLoaded() || SHOW_TEMPERATURE.get();
    }

    public static int skidMarkSeconds() {
        return SPEC.isLoaded() ? SKID_MARK_SECONDS.get() : 90;
    }

    public static boolean driftCamera() {
        return !SPEC.isLoaded() || DRIFT_CAMERA.get();
    }

    public static boolean backupCameraPicture() {
        return !SPEC.isLoaded() || BACKUP_CAMERA_PICTURE.get();
    }

    public static int backupCameraPictures() {
        return SPEC.isLoaded() ? BACKUP_CAMERA_PICTURES.get() : 20;
    }

    public static boolean backupCameraOnScreen() {
        return !SPEC.isLoaded() || BACKUP_CAMERA_ON_SCREEN.get();
    }

    public static DashOnScreen dashOnScreen() {
        return SPEC.isLoaded() ? DASH_ON_SCREEN.get() : DashOnScreen.OUTSIDE;
    }

    public static int dashcamPictures() {
        return SPEC.isLoaded() ? DASHCAM_PICTURES.get() : 5;
    }

    public static boolean dashcamSavesCrashes() {
        return !SPEC.isLoaded() || DASHCAM_SAVES_CRASHES.get();
    }

    public static boolean calmFlashers() {
        return SPEC.isLoaded() && CALM_FLASHERS.get();
    }

    public static boolean autoBuckle() {
        return SPEC.isLoaded() && AUTO_BUCKLE.get();
    }

    public static boolean gpsOnMinimap() {
        return !SPEC.isLoaded() || GPS_ON_MINIMAP.get();
    }

    public static boolean carsOnMinimap() {
        return !SPEC.isLoaded() || CARS_ON_MINIMAP.get();
    }

    public static boolean paintReflections() {
        return !SPEC.isLoaded() || PAINT_REFLECTIONS.get();
    }

    public static boolean drawnWraps() {
        return !SPEC.isLoaded() || DRAWN_WRAPS.get();
    }

    /** 1 at the normal car alarm volume. */
    public static float alarmVolume() {
        return SPEC.isLoaded() ? ALARM_VOLUME.get() / 100.0F : 1.0F;
    }

    /** 1 at the normal volume for engines. */
    public static float engineVolume() {
        return SPEC.isLoaded() ? ENGINE_VOLUME.get() / 100.0F : 1.0F;
    }

    public static boolean builtEngines() {
        return !SPEC.isLoaded() || BUILT_ENGINES.get();
    }

    /** 1 at the normal volume for subwoofers. */
    public static float bassVolume() {
        return SPEC.isLoaded() ? BASS_VOLUME.get() / 100.0F : 1.0F;
    }

    public static boolean wheelsShake() {
        return !SPEC.isLoaded() || WHEELS_SHAKE.get();
    }

    public static boolean bodiesSway() {
        return !SPEC.isLoaded() || BODIES_SWAY.get();
    }

    public static boolean bassShakes() {
        return !SPEC.isLoaded() || BASS_SHAKES.get();
    }

    /** 1 at the normal siren volume. */
    public static float sirenVolume() {
        return SPEC.isLoaded() ? SIREN_VOLUME.get() / 100.0F : 1.0F;
    }
}
