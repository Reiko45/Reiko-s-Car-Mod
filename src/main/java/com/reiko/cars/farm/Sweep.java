package com.reiko.cars.farm;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The ground something goes over as it's pulled along: every block whose middle comes under it, once each time it passes. So a tool three
 * blocks wide does three blocks, whichever way it's going and however fast, and one that sits still does nothing.
 */
public final class Sweep {
    /** How many ticks after it was last under the tool a block can be done again. */
    private static final int FORGETS = 30;
    /** Further than this in a tick and it was moved there, not pulled. */
    private static final double JUMP = 3.0;

    /** One block of ground, and how far to the right of the tool's middle it is. */
    public record Column(int x, int z, double across) {
        /** Which row of a tool {@code width} blocks wide it's in, from the left. */
        public int row(double width) {
            return Mth.clamp(Mth.floor(across + width / 2.0), 0, (int) Math.round(width) - 1);
        }
    }

    private final Long2IntOpenHashMap lately = new Long2IntOpenHashMap();
    @Nullable
    private Vec3 last;
    private double went;

    /** It's been lifted: the next ground it comes down on is new. */
    public void lift() {
        last = null;
        went = 0.0;
        lately.clear();
    }

    /** How far forward it went in the last tick, in blocks: less than nothing for backing up. */
    public double went() {
        return went;
    }

    /** What's come under it since it was last asked: it's {@code width} blocks wide and {@code deep} from front to back, about {@code middle}. From left to right. */
    public List<Column> over(Vec3 middle, Vec3 forward, double width, double deep, int tick) {
        Vec3 way = last == null ? Vec3.ZERO : middle.subtract(last);
        boolean jumped = way.horizontalDistanceSqr() > JUMP * JUMP;
        went = jumped ? 0.0 : way.dot(forward);
        last = middle;
        if (jumped) {
            lately.clear();
        }
        double front = deep / 2.0 + Math.max(0.0, -went);
        double back = -deep / 2.0 - Math.max(0.0, went);
        double half = width / 2.0;
        double rightX = -forward.z;
        double rightZ = forward.x;
        double reach = Math.max(front, -back) + half + 1.0;
        List<Column> out = new ArrayList<>();
        for (int x = Mth.floor(middle.x - reach); x <= middle.x + reach; x++) {
            for (int z = Mth.floor(middle.z - reach); z <= middle.z + reach; z++) {
                double dx = x + 0.5 - middle.x;
                double dz = z + 0.5 - middle.z;
                double along = dx * forward.x + dz * forward.z;
                double across = dx * rightX + dz * rightZ;
                if (along > front || along < back || across <= -half - 1.0E-6 || across > half - 1.0E-6) {
                    continue;
                }
                long key = ChunkPos.asLong(x, z);
                if (!lately.containsKey(key)) {
                    out.add(new Column(x, z, across));
                }
                lately.put(key, tick);
            }
        }
        if (lately.size() > 64) {
            lately.values().removeIf(when -> tick - when > FORGETS);
        }
        out.sort(Comparator.comparingDouble(Column::across));
        return out;
    }
}
