package com.reiko.cars.client.drift;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.ReikoCarsClient;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.network.TiresPayload;
import com.reiko.cars.offroad.Terrain;
import com.reiko.cars.registry.ModParticles;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.weather.RoadWeather;
import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What a car's tires do as everyone near it sees and hears it, when they're sliding or spinning: the smoke off them, the marks they leave
 * and the noise. It goes by how each car's moving on this client, and by what its driver says its wheels are doing ({@link CarEntity#tires}).
 */
public final class DriftClient {
    /** How far off it's worth doing any of this. */
    private static final double NEAR = 72.0;
    /** Sideways slower than this, in blocks a tick, the tires are holding on. */
    private static final double SLIPS = 0.07;

    /** Where each wheel's hub is, in the layout's pixels: a finished car's, from its model. */
    private static final Map<CarType, float[][]> HUBS = new EnumMap<>(CarType.class);
    private static final Map<CarEntity, ScreechSound> SCREECHES = new WeakHashMap<>();
    private static byte told;
    /** How far round the player's view is from where it'd be if they weren't sliding, in degrees. */
    private static float round;

    private DriftClient() {
    }

    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            SkidMarks.clear();
            told = 0;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        tell(minecraft);
        look(minecraft);
        for (CarEntity car : minecraft.level.getEntitiesOfClass(CarEntity.class, minecraft.player.getBoundingBox().inflate(NEAR), car -> car.isVehicle() && !car.isPassenger())) {
            tick(minecraft, car);
        }
        SkidMarks.tick(minecraft);
    }

    /** Lets the server, and so everyone else, know what our tires are doing. */
    private static void tell(Minecraft minecraft) {
        byte tires = 0;
        if (minecraft.player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == minecraft.player) {
            tires = (byte) car.tires();
            if (tires != told) {
                PacketDistributor.sendToServer(new TiresPayload(tires));
            }
        }
        told = tires;
    }

    /**
     * Turns the player's view round from the car's nose toward the way it's going while it's sideways: from behind it you see it slide, and
     * from its seat, where it'll end up. It goes back as the car straightens out.
     */
    private static void look(Minecraft minecraft) {
        if (!(minecraft.player.getVehicle() instanceof CarEntity car)) {
            round = 0.0F;
            return;
        }
        double slip = car.slipAngle();
        float target = 0.0F;
        if (CarsClientConfig.driftCamera() && Math.abs(slip) > 6.0 && Math.abs(slip) < 110.0 && car.groundSpeed() > 0.2) {
            target = (float) Mth.clamp(slip, -60.0, 60.0) * (minecraft.options.getCameraType().isFirstPerson() ? 0.4F : 0.7F);
        }
        float before = round;
        round += (target - round) * 0.14F;
        if (target == 0.0F && Math.abs(round) < 0.05F) {
            round = 0.0F;
        }
        car.turnView(round - before);
    }

    /** How hard {@code car}'s tires are slipping, 0 to 1. */
    static float slip(CarEntity car) {
        if (!car.onGround() && car.isControlledByLocalInstance() || !car.isVehicle() || !car.isOnTires()) {
            return 0.0F;
        }
        if (car.isBurningRubber()) {
            return 0.85F;
        }
        double side = Math.abs(car.sideSpeed());
        double slip = car.groundSpeed() < 0.1 ? 0.0 : Mth.clamp((side - SLIPS) / 0.35, 0.0, 1.0);
        if ((car.tires() & (CarEntity.TIRES_LOCKED | CarEntity.TIRES_FRONT)) != 0) {
            slip = Math.max(slip, Mth.clamp(car.groundSpeed() / 0.7, 0.25, 0.8));
        }
        return (float) slip;
    }

    /** What the ground makes of a tire sliding on it. */
    private enum Ground {
        /** Asphalt, stone and the like: smoke, and black marks. */
        HARD,
        /** Grass, dirt, sand: ruts, and dirt thrown up. */
        SOFT,
        /** Snow and ice (or nothing to go on). */
        SLICK
    }

    private static void tick(Minecraft minecraft, CarEntity car) {
        float slip = slip(car);
        if (slip <= 0.0F) {
            return;
        }
        boolean burning = car.isBurningRubber();
        boolean locked = (car.tires() & CarEntity.TIRES_LOCKED) != 0;
        boolean spinning = (car.tires() & CarEntity.TIRES_SPINNING) != 0;
        RoadWeather.Condition road = RoadWeather.at(car);
        boolean wet = road == RoadWeather.Condition.WET || road == RoadWeather.Condition.STORM;
        float[][] hubs = hubs(car);
        RandomSource random = car.getRandom();
        boolean any = false;
        for (int wheel = 0; wheel < 4; wheel++) {
            float[] hub = hubs[wheel];
            if (hub == null || wheel % 2 == 1 && hubs[wheel - 1] != null && hubs[wheel - 1][0] == hub[0]) {
                continue; // (one wheel in the middle's only one wheel)
            }
            boolean back = wheel >= 2;
            // The back ones do most of it. The front ones only drag when it's a good way round, or they're what the engine turns.
            boolean nose = (car.tires() & CarEntity.TIRES_FRONT) != 0;
            float hard = nose ? back ? 0.0F : slip : burning ? (back ? car.slideDrive().rear() : car.slideDrive().front()) ? slip : 0.0F
                    : back ? slip : spinning && car.slideDrive().front() ? slip * 0.9F : locked ? slip * 0.35F : slip * 0.55F;
            if (hard < 0.06F) {
                continue;
            }
            Vec3 at = PartPicker.toWorld(car, new float[] {hub[0], 0.0F, hub[2]});
            BlockHitResult hit = minecraft.level.clip(new ClipContext(new Vec3(at.x, car.getY() + 1.05, at.z), new Vec3(at.x, car.getY() - 1.1, at.z),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, car));
            if (hit.getType() != HitResult.Type.BLOCK) {
                continue;
            }
            any = true;
            Vec3 ground = hit.getLocation();
            BlockState state = minecraft.level.getBlockState(hit.getBlockPos());
            BlockState on = minecraft.level.getBlockState(BlockPos.containing(ground.x, ground.y + 0.05, ground.z));
            boolean snowy = on.is(RoadWeather.SNOW_COVER);
            Ground kind = road == RoadWeather.Condition.SNOW || road == RoadWeather.Condition.ICE || road == RoadWeather.Condition.BLACK_ICE || snowy ? Ground.SLICK
                    : state.is(CarEntity.OFF_ROAD) ? Ground.SOFT : Ground.HARD;
            float width = width(car, hub);
            if (kind != Ground.SLICK) {
                SkidMarks.lay(car, wheel, ground, width, kind == Ground.SOFT, hard * (wet ? 0.45F : 1.0F));
            }
            if (kind == Ground.HARD) {
                smoke(minecraft, car, random, ground, wheel, width, hard * (wet ? 0.3F : 1.0F), burning);
            } else {
                boolean mud = state.is(Terrain.MUD) || state.is(Terrain.DEEP); // (it comes up in lumps, not in clouds)
                dirt(minecraft, car, random, ground, snowy ? on : state, mud ? Math.max(1.0F, hard * 1.6F) : hard, burning, !wet && !mud && (kind == Ground.SOFT || snowy));
            }
        }
        if (any) {
            screech(minecraft, car);
        }
    }

    private static void smoke(Minecraft minecraft, CarEntity car, RandomSource random, Vec3 at, int wheel, float width, float hard, boolean burning) {
        // (Going somewhere, it's spread over more road.)
        float some = (burning ? 3.6F : 5.0F + 4.0F * (float) Math.min(1.0, car.groundSpeed())) * hard * (wheel >= 2 ? 1.0F : 0.6F);
        int puffs = (int) some + (random.nextFloat() < some % 1.0F ? 1 : 0);
        Vec3 way = car.position().subtract(car.xo, car.yo, car.zo);
        Vec3 back = car.forward().scale(burning ? -0.07 : -0.02);
        for (int i = 0; i < puffs; i++) {
            // (Spread out along where it's been since the last lot.)
            double ago = (i + random.nextDouble()) / puffs;
            puff(minecraft, 0, at.x - way.x * ago + (random.nextDouble() - 0.5) * width * 1.4, at.y + 0.08 + random.nextDouble() * 0.12,
                    at.z - way.z * ago + (random.nextDouble() - 0.5) * width * 1.4, way.x * 0.12 + back.x + random.nextGaussian() * 0.018, 0.018 + random.nextDouble() * 0.022,
                    way.z * 0.12 + back.z + random.nextGaussian() * 0.018);
        }
    }

    /** One puff, off the tires or (given a color) of the dust they throw up. */
    private static void puff(Minecraft minecraft, int color, double x, double y, double z, double dx, double dy, double dz) {
        ParticleStatus most = minecraft.options.particles().get();
        if (most == ParticleStatus.MINIMAL || most == ParticleStatus.DECREASED && minecraft.level.random.nextInt(3) != 0) {
            return;
        }
        Particle puff = minecraft.particleEngine.createParticle(ModParticles.TIRE_SMOKE.get(), x, y, z, dx, dy, dz);
        if (puff != null && color != 0) {
            float shade = (0.9F + minecraft.level.random.nextFloat() * 0.1F) / 255.0F;
            puff.setColor((color >> 16 & 255) * shade, (color >> 8 & 255) * shade, (color & 255) * shade);
        }
    }

    /** The color of the dust off {@code ground}. */
    private static int dust(Minecraft minecraft, BlockState ground, BlockPos at) {
        if (ground.is(RoadWeather.SNOW_COVER)) {
            return 0xFFFFFF;
        }
        int color = ground.is(BlockTags.DIRT) ? 0x8E7252 : ground.getMapColor(minecraft.level, at).col;
        // (Paler than what it's off, as dust is.)
        return ((color >> 16 & 255) * 3 + 200) / 4 << 16 | ((color >> 8 & 255) * 3 + 192) / 4 << 8 | ((color & 255) * 3 + 178) / 4;
    }

    private static void dirt(Minecraft minecraft, CarEntity car, RandomSource random, Vec3 at, BlockState ground, float hard, boolean burning, boolean dry) {
        Vec3 way = car.position().subtract(car.xo, car.yo, car.zo);
        Vec3 back = car.forward().scale(burning ? -0.16 : -0.06);
        boolean snow = ground.is(RoadWeather.SNOW_COVER);
        ParticleOptions bits = snow ? ParticleTypes.SNOWFLAKE : new BlockParticleOption(ParticleTypes.BLOCK, ground);
        for (int i = 0; i < 1 + (int) (hard * 4.0F); i++) {
            minecraft.level.addParticle(bits, at.x + (random.nextDouble() - 0.5) * 0.4, at.y + 0.1, at.z + (random.nextDouble() - 0.5) * 0.4, way.x * 0.4 + back.x,
                    0.12 + random.nextDouble() * 0.12, way.z * 0.4 + back.z);
        }
        float some = hard * (dry ? 5.0F : 0.0F);
        for (int i = 0; i < (int) (some + random.nextFloat()); i++) {
            double ago = random.nextDouble();
            puff(minecraft, dust(minecraft, ground, BlockPos.containing(at.x, at.y - 0.05, at.z)), at.x - way.x * ago, at.y + 0.1, at.z - way.z * ago,
                    way.x * 0.15 + back.x + random.nextGaussian() * 0.02, 0.012 + random.nextDouble() * 0.02, way.z * 0.15 + back.z + random.nextGaussian() * 0.02);
        }
    }

    private static void screech(Minecraft minecraft, CarEntity car) {
        ScreechSound sound = SCREECHES.get(car);
        if (sound == null || sound.isStopped() || !minecraft.getSoundManager().isActive(sound) && sound.isOld()) {
            sound = new ScreechSound(car);
            SCREECHES.put(car, sound);
            minecraft.getSoundManager().play(sound);
        }
    }

    // ---- its wheels ----

    /** Where {@code car}'s hubs are, in the layout's pixels (x to its right, z to its back): front left, front right, rear left, rear right, null for one it hasn't got. */
    private static float[][] hubs(CarEntity car) {
        if (car instanceof CustomCar custom) {
            float[][] hubs = new float[4][];
            for (int wheel = 0; wheel < 4; wheel++) {
                hubs[wheel] = custom.layout().hub(wheel);
            }
            return hubs;
        }
        return HUBS.computeIfAbsent(car.carType(), type -> {
            float[][] hubs = new float[4][];
            ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(ReikoCarsClient.layer(type));
            String[] names = {"wheel_fl", "wheel_fr", "wheel_rl", "wheel_rr"};
            for (int wheel = 0; wheel < 4; wheel++) {
                ModelPart fork = root.hasChild("fork") && root.getChild("fork").hasChild(names[wheel]) ? root.getChild("fork") : null;
                ModelPart from = fork != null ? fork : root;
                if (from.hasChild(names[wheel])) {
                    ModelPart hub = from.getChild(names[wheel]);
                    // (A model's x goes to its left.)
                    hubs[wheel] = new float[] {-(hub.x + (fork == null ? 0.0F : fork.x)), 0.0F, hub.z + (fork == null ? 0.0F : fork.z)};
                }
            }
            return hubs;
        });
    }

    private static float width(CarEntity car, float[] hub) {
        return car.carType().isBike() ? 0.13F : car.carType().isToy() ? 0.2F : car.wheelRadius() > 0.4 ? 0.32F : 0.24F;
    }

    /** The noise of it: see {@link ScreechSound}. */
    static net.minecraft.sounds.SoundEvent screech() {
        return ModSounds.TIRE_SCREECH.get();
    }
}
