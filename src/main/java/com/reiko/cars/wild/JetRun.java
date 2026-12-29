package com.reiko.cars.wild;

import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.construction.Earthworks;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A jet, running: how far it's wound up and how far open its throttle is, what it pushes, and what it does to whatever's behind it. */
public final class JetRun {
    /** How much of its thrust it burns fuel for just ticking over. */
    private static final double IDLE = 0.12;
    /** Fuel a tick, for one that's as thirsty as 1. */
    public static final double BURNS = 56.0;

    private final CustomCar car;
    private float spool;
    private float spoolBefore;
    private float open;
    private float openBefore;
    private float turned;
    private float turnedBefore;

    public JetRun(CustomCar car) {
        this.car = car;
    }

    /** Once a tick, on both sides, before the car moves. */
    public void tick() {
        spoolBefore = spool;
        openBefore = open;
        turnedBefore = turned;
        WildStats.Jet jet = car.stats().wild.jet;
        if (jet == null) {
            spool = open = 0.0F;
            return;
        }
        boolean lit = car.isJetLit();
        spool = lit ? Math.min(1.0F, spool + 1.0F / jet.spool()) : Math.max(0.0F, spool - 0.6F / jet.spool() - 0.004F);
        open += ((lit && car.isJetPushing() ? 1.0F : 0.0F) - open) * 0.3F;
        open = open < 0.01F ? 0.0F : open;
        // (Still going round a little in the wind, unlit.)
        turned += spool * (0.8F + 0.6F * open) + (float) Mth.clamp(car.displaySpeed(), 0.0, 1.0) * 0.12F;
    }

    /** How far wound up it is, 0 to 1. */
    public float spool(float partialTick) {
        return Mth.lerp(partialTick, spoolBefore, spool);
    }

    /** How hard it's pushing, 0 to 1: a flame that long comes out of it. */
    public float push(float partialTick) {
        return spool(partialTick) * Mth.lerp(partialTick, openBefore, open);
    }

    /** How far round its fan is, in radians. */
    public float turned(float partialTick) {
        return Mth.lerp(partialTick, turnedBefore, turned);
    }

    /** What it adds to its speed this tick, going at {@code speed} already. On whichever side works out where it goes. */
    public double thrust(double speed) {
        WildStats.Jet jet = car.stats().wild.jet;
        double push = push(1.0F);
        if (jet == null || push <= 0.02) {
            return 0.0;
        }
        double scale = CarsConfig.get(CarsConfig.SPEED);
        double fastest = jet.fastest() * scale;
        return jet.thrust() * scale * push * Mth.clamp((fastest - speed) / (fastest * 0.45), 0.0, 1.0);
    }

    /** Where it blows out of, in the layout's pixels: each nozzle's middle, and how big round it is. */
    public static List<float[]> nozzles(Layout layout) {
        List<float[]> out = new ArrayList<>();
        for (Layout.Piece piece : layout.pieces) {
            if (piece.slot == PartSlot.JET) {
                float[] at = layout.point(piece, 0.0F, 0.0F, piece.mesh.max[2]);
                out.add(new float[] {at[0], at[1], at[2], piece.fitted.part().stat("nozzle")});
            }
        }
        return out;
    }

    // ---- on the server ----

    /** Once a tick, with it lit: burns its fuel, and blows on what's behind it. */
    public void burn() {
        WildStats.Jet jet = car.stats().wild.jet;
        if (jet == null || !car.isJetLit()) {
            return;
        }
        float push = push(1.0F);
        car.setFuel(car.fuel() - BURNS * jet.thirst() * (IDLE + (1.0 - IDLE) * push) * CarsConfig.get(CarsConfig.FUEL_USE));
        if (car.fuel() <= 0.0 || car.getControllingPassenger() == null || car.isBrokenDown()) {
            car.setJet(false);
            return;
        }
        if (push < 0.25F || !(car.level() instanceof ServerLevel level)) {
            return;
        }
        List<float[]> nozzles = nozzles(car.layout());
        if (nozzles.isEmpty()) {
            return;
        }
        float[] at = nozzles.getFirst();
        Vec3 from = PartPicker.toWorld(car, new float[] {0.0F, at[1], at[2]});
        if (car.tickCount % 3 == 0) {
            Vec3 end = from.subtract(car.forward().scale(jet.blast() * 0.6));
            level.sendParticles(ParticleTypes.LARGE_SMOKE, end.x, end.y, end.z, 2, 0.3, 0.2, 0.3, 0.02);
        }
        if (CarsConfig.get(CarsConfig.JET_BLAST)) {
            blow(level, from, jet.blast() * push);
        }
    }

    private void blow(ServerLevel level, Vec3 from, double reach) {
        Vec3 back = car.forward().scale(-1.0);
        LivingEntity driver = car.getControllingPassenger();
        AABB box = new AABB(from, from.add(back.scale(reach))).inflate(1.0);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box, entity -> entity.isAlive() && !entity.isSpectator() && entity.getRootVehicle() != car
                && !(entity.getVehicle() instanceof com.reiko.cars.car.CarEntity))) {
            Vec3 off = entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0).subtract(from);
            double along = off.dot(back);
            if (along < 0.0 || along > reach || off.subtract(back.scale(along)).length() > 0.6 + along * 0.25) {
                continue;
            }
            if (entity instanceof Player player && (player.isCreative() || !level.getServer().isPvpAllowed())
                    || driver != null && entity instanceof OwnableEntity pet && driver.getUUID().equals(pet.getOwnerUUID())) {
                continue;
            }
            double near = 1.0 - along / reach;
            entity.push(back.x * (0.1 + 0.25 * near), 0.05 + 0.05 * near, back.z * (0.1 + 0.25 * near));
            entity.hurtMarked = true;
            if (near > 0.35) {
                entity.igniteForSeconds(3.0F);
                entity.hurt(level.damageSources().inFire(), 2.0F);
            }
        }
        if (car.tickCount % 4 == 0 && driver instanceof ServerPlayer player) {
            // Snow doesn't last behind it.
            for (double along = 0.5; along < reach; along += 0.8) {
                BlockPos at = BlockPos.containing(from.add(back.scale(along)).add((level.random.nextDouble() - 0.5) * 1.6, 0.0, (level.random.nextDouble() - 0.5) * 1.6));
                for (int down = 0; down < 4; down++) {
                    BlockPos pos = at.below(down);
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof SnowLayerBlock && Earthworks.allowed(level, player, pos, state)) {
                        int layers = state.getValue(SnowLayerBlock.LAYERS);
                        level.setBlockAndUpdate(pos, layers > 1 ? state.setValue(SnowLayerBlock.LAYERS, layers - 1) : Blocks.AIR.defaultBlockState());
                        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.02);
                        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.12F, 1.6F);
                    }
                    if (!state.isAir()) {
                        break;
                    }
                }
            }
        }
    }
}
