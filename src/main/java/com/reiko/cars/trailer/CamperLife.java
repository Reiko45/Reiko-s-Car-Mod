package com.reiko.cars.trailer;

import com.mojang.datafixers.util.Either;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.bus.BenchSeatEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Living in a camper: sitting in its camp chairs, and sleeping in its beds, or in the ones in a semi's sleeper
 * ({@link BedsAboard}).
 *
 * <p>Sleeping is Minecraft's own: the night passes once enough players are asleep (as the {@code playersSleepingPercentage}
 * game rule says), the screen fades, and the sleeper's spawn point is set, to the ground outside the camper's door.
 * Minecraft only lets people sleep in bed blocks, so a camper's sleepers are kept asleep here ({@link #keepAsleep}) and
 * held on the camper's mattress, and when they wake they get up and step outside.
 */
@EventBusSubscriber(modid = ReikoCars.MODID)
public final class CamperLife {
    /** Someone asleep in one: in which bed, since when, and where it stood then. */
    public record Sleeper(int bed, long since, Vec3 camperAt) {
    }

    private CamperLife() {
    }

    // ---- camp chairs ----

    /** Sits {@code player} in camp chair {@code chair}, unless someone's in it. Server side. */
    static void sit(Player player, TrailerEntity camper, int chair) {
        if (player.isPassenger() || player.isSleeping()) {
            return;
        }
        Level level = camper.level();
        Vec3 at = camper.toWorld(CampLayout.chairs(camper.trailerType()).get(chair));
        if (!level.getEntitiesOfClass(BenchSeatEntity.class, new AABB(at, at).inflate(0.4)).isEmpty()) {
            player.displayClientMessage(Component.translatable("trailer.reikocars.camper.chair_taken"), true);
            return;
        }
        BenchSeatEntity seat = BenchSeatEntity.campChair(level, at, camper.getYRot() + 90.0F); // facing out from the camper
        level.addFreshEntity(seat);
        if (!player.startRiding(seat, true)) {
            seat.discard();
            return;
        }
        if (player instanceof ServerPlayer sitter) {
            // Sat down facing out across the camp.
            Vec3 ahead = at.add(camper.right().scale(6.0)).add(0.0, player.getEyeHeight(), 0.0);
            sitter.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, ahead);
        }
    }

    // ---- sleeping ----

    /** The block a sleeper in bed {@code bed} counts as sleeping at, for Minecraft. */
    public static BlockPos bedPos(BedsAboard camper, int bed) {
        return BlockPos.containing(camper.bedSpot(bed));
    }

    /** {@code player} goes to bed in {@code camper}, if they can. Server side. */
    public static <T extends Entity & BedsAboard> void sleep(ServerPlayer player, T camper) {
        sleep(player, camper, 0, camper.beds());
    }

    /** The same, in one of its beds from {@code from} on, before {@code to}. */
    public static <T extends Entity & BedsAboard> void sleep(ServerPlayer player, T camper, int from, int to) {
        if (from >= to || !camper.isAlive()) {
            return;
        }
        if (player.isSleeping() || !player.isAlive()) {
            return;
        }
        if (camper.isRolling()) {
            player.displayClientMessage(Component.translatable(camper.noBed(true, from)), true);
            return;
        }
        if (!player.level().dimensionType().natural()) {
            player.displayClientMessage(Component.translatable("trailer.reikocars.camper.cant_sleep_here"), true);
            return;
        }
        int bed = freeBed(camper, from, to);
        if (bed < 0) {
            player.displayClientMessage(Component.translatable(camper.noBed(false, from)), true);
            return;
        }
        // As with a bed block: trying to sleep sets your spawn, day or night.
        Vec3 door = camper.bedDoor(bed);
        player.setRespawnPosition(player.level().dimension(), BlockPos.containing(door.x, camper.getY() + 0.1, door.z), camper.doorYaw(bed), true, true);
        if (player.level().isDay()) {
            player.displayClientMessage(Player.BedSleepingProblem.NOT_POSSIBLE_NOW.getMessage(), true);
            return;
        }
        if (!player.isCreative()) {
            Vec3 middle = camper.position();
            List<Monster> monsters = player.level().getEntitiesOfClass(Monster.class,
                    new AABB(middle.x - 8.0, middle.y - 5.0, middle.z - 8.0, middle.x + 8.0, middle.y + 5.0, middle.z + 8.0),
                    monster -> monster.isPreventingPlayerRest(player));
            if (!monsters.isEmpty()) {
                player.displayClientMessage(Player.BedSleepingProblem.NOT_SAFE.getMessage(), true);
                return;
            }
        }
        player.closeContainer();
        player.stopRiding();
        // There's no bed block there (it's the camper's), so this skips the bed checks, and sleeps the player as a bed
        // would: the night can pass, phantoms are kept off.
        Either<Player.BedSleepingProblem, Unit> slept = player.startSleepInBed(bedPos(camper, bed));
        slept.ifLeft(problem -> {
            if (problem.getMessage() != null) {
                player.displayClientMessage(problem.getMessage(), true);
            }
        });
        if (slept.right().isPresent()) {
            camper.sleepers().put(player, new Sleeper(bed, camper.level().getGameTime(), camper.position()));
            com.reiko.cars.advancement.CarAdvancements.award(player, camper.nightIn(bed));
        }
    }

    /** The first bed from {@code from} on, before {@code to}, that nobody's asleep in, or -1. */
    private static int freeBed(BedsAboard camper, int from, int to) {
        for (int bed = from; bed < to; bed++) {
            int b = bed;
            if (camper.sleepers().values().stream().noneMatch(sleeper -> sleeper.bed() == b)) {
                return bed;
            }
        }
        return -1;
    }

    /**
     * Each tick, on the server: holds sleepers on the mattress, wakes them if the camper's moved or hitched (or that bed's gone), and
     * gets those who've woken up out of the door.
     */
    public static <T extends Entity & BedsAboard> void tickSleepers(T camper) {
        Map<Player, Sleeper> sleepers = camper.sleepers();
        if (sleepers.isEmpty()) {
            return;
        }
        long now = camper.level().getGameTime();
        for (Map.Entry<Player, Sleeper> entry : new ArrayList<>(sleepers.entrySet())) {
            Player player = entry.getKey();
            Sleeper sleeper = entry.getValue();
            if (player.isRemoved() || player.level() != camper.level()) {
                sleepers.remove(player);
                continue;
            }
            if (player.isSleeping() && (camper.isRolling() || sleeper.bed() >= camper.beds() || camper.position().distanceToSqr(sleeper.camperAt()) > 0.01)) {
                player.stopSleepInBed(true, true); // the camper's being moved: everybody up
            }
            if (!player.isSleeping()) {
                sleepers.remove(player);
                stepOut(player, camper, sleeper.bed());
                continue;
            }
            if (sleeper.bed() >= camper.beds()) {
                continue;
            }
            // Minecraft lays sleepers in the middle of their bed's block; put them on the mattress. Not until the news
            // that they're asleep has gone out (at the end of the tick after they lay down), or the client would get the
            // move first and undo it.
            Vec3 spot = camper.bedSpot(sleeper.bed());
            if (now > sleeper.since() + 1 && player.position().distanceToSqr(spot) > 1.0E-4) {
                player.teleportTo(spot.x, spot.y, spot.z);
            }
        }
    }

    /** Wakes everyone asleep in {@code camper} (it's going away). */
    public static <T extends Entity & BedsAboard> void wakeAll(T camper) {
        for (Map.Entry<Player, Sleeper> entry : new ArrayList<>(camper.sleepers().entrySet())) {
            Player player = entry.getKey();
            if (player.isSleeping()) {
                player.stopSleepInBed(true, true);
            }
            stepOut(player, camper, entry.getValue().bed());
        }
        camper.sleepers().clear();
    }

    /** Puts {@code player}, just up from bed {@code bed}, on the ground outside the door. */
    private static <T extends Entity & BedsAboard> void stepOut(Player player, T camper, int bed) {
        if (player.isRemoved() || player.isPassenger()) {
            return;
        }
        Vec3 door = camper.bedDoor(bed);
        Vec3 at = new Vec3(door.x, camper.getY(), door.z);
        if (!player.level().noCollision(player, player.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(at))) {
            at = camper instanceof TrailerEntity trailer ? trailer.rear().add(trailer.forward().scale(-1.0))
                    : camper.position().add(camper.position().subtract(door).multiply(1.0, 0.0, 1.0)); // (the other side of it)
        }
        player.teleportTo(at.x, at.y, at.z);
    }

    /** What {@code player} is asleep in, if it's a camper or a semi. Server side. */
    @Nullable
    public static BedsAboard camperOf(Player player) {
        if (!player.isSleeping()) {
            return null;
        }
        return near(player).stream().filter(camper -> camper.sleepers().containsKey(player)).findFirst().orElse(null);
    }

    /** Whether {@code who} is in bed in one, out of whatever's going on outside. Server side. */
    public static boolean isAbed(Entity who) {
        return who instanceof Player player && !player.level().isClientSide && player.isSleeping() && camperOf(player) != null;
    }

    /** Everything with beds in it close enough to {@code player} for them to be in one. */
    public static List<BedsAboard> near(Entity player) {
        return player.level().getEntities(player, player.getBoundingBox().inflate(6.0), other -> other instanceof BedsAboard camper && camper.beds() > 0)
                .stream().map(BedsAboard.class::cast).toList();
    }

    /**
     * Minecraft wakes anyone whose sleeping spot isn't a bed; a camper's sleepers stay asleep (until morning, or until
     * something else wakes them).
     */
    @SubscribeEvent
    public static void keepAsleep(CanContinueSleepingEvent event) {
        if (event.getProblem() == Player.BedSleepingProblem.NOT_POSSIBLE_HERE && event.getEntity() instanceof Player player
                && !player.level().isClientSide && camperOf(player) != null) {
            event.setContinueSleeping(true);
        }
    }
}
