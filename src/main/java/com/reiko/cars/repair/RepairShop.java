package com.reiko.cars.repair;

import com.reiko.cars.car.CarCondition.Part;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Somewhere that repairs are done, and whose they are: a Repair Bench, or a truck with a welder on it. {@link RepairService} does the
 * work and takes the money.
 */
public interface RepairShop {
    @Nullable
    Level shopLevel();

    /** Where it is. */
    Vec3 middle();

    /** How far off a vehicle can be, in blocks. */
    double reach();

    /** Whether it's gone, or {@code player}'s too far off for its screen to stay up. */
    boolean isInReach(Player player);

    /** A bench's own shelves: null for a truck, which works out of what it's got aboard. */
    @Nullable
    IItemHandler shelves();

    /** How many of {@code part}'s items there are to work with. */
    int count(Part part);

    /** Takes up to {@code count} of {@code part}'s items, and returns how many it took. */
    int take(Part part, int count);

    long price(Part part);

    long[] prices();

    void setPrice(Part part, long cents);

    @Nullable
    UUID owner();

    String ownerName();

    default boolean isOwner(Player player) {
        return player.getUUID().equals(owner());
    }

    /** Whether {@code player} may set its prices. Anyone may if nobody owns it. */
    default boolean canManage(Player player) {
        return owner() == null || isOwner(player) || player.hasPermissions(2);
    }

    long earned();

    int repairs();

    void recordJob(long total);

    /** Which of the vehicles near it come first, whichever's nearest: the lower, the sooner. */
    default int turnOf(Repairable vehicle) {
        return 0;
    }

    /** What's said there, for {@code key}: a truck isn't a bench. */
    default String words(String key) {
        return shelves() == null ? key + ".truck" : key;
    }

    /** One job's done, on {@code vehicle}: whatever else that takes, or shows. */
    default void worked(Repairable vehicle) {
    }
}
