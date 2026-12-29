package com.reiko.cars.trailer;

import java.util.Map;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Something on wheels that people can sleep in: a camper, or a semi with a sleeper behind its cab. See {@link CamperLife}. */
public interface BedsAboard {
    /** How many can sleep in it: 0 if it hasn't any beds. */
    int beds();

    /** Where the sleeper in bed {@code bed}'s head lies, on the pillow. */
    Vec3 bedSpot(int bed);

    /** The way the sleeper in bed {@code bed}'s feet point, flat. */
    Vec3 feetWay(int bed);

    /** How far it is, in blocks, from where {@code bed}'s head lies up to what's over it: not far, with another bed there or a roof. */
    default float headroom(int bed) {
        return 1.0F;
    }

    /** How long somebody lying in it looks, out of how long they are: less in a bed that's shorter than they are. */
    default float bedLength() {
        return 1.0F;
    }

    /** The same for the bed numbered {@code bed}, for something with more than one sort. */
    default float bedLength(int bed) {
        return bedLength();
    }

    /** On the ground outside its door: where sleepers get up, and their spawn point. */
    Vec3 bedDoor();

    /** The same for whoever's in bed {@code bed}, if they don't all get out by one door. */
    default Vec3 bedDoor(int bed) {
        return bedDoor();
    }

    /** The way someone who's just got out of that door is looking, in degrees. */
    float doorYaw();

    default float doorYaw(int bed) {
        return doorYaw();
    }

    /** Whether it's on the move, or could be: nobody goes to bed in it then, and whoever's asleep wakes up. */
    boolean isRolling();

    /** Who's asleep in it. Server side, not saved (sleepers wake when they leave). */
    Map<Player, CamperLife.Sleeper> sleepers();

    /** What to say to somebody who can't sleep in it: it's {@code rolling}, or else all its beds are taken. */
    String noBed(boolean rolling);

    /** The same for somebody who wanted bed {@code bed}, or one after it. */
    default String noBed(boolean rolling, int bed) {
        return noBed(rolling);
    }

    /** The advancement for a night in it. */
    String nightIn();

    default String nightIn(int bed) {
        return nightIn();
    }
}
