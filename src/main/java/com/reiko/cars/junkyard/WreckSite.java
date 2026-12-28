package com.reiko.cars.junkyard;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Wrecks;
import com.reiko.cars.registry.ModWorldgen;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.jetbrains.annotations.Nullable;

/** Somewhere in the world that wrecks are found: a junkyard, a lone wreck, or a shut barn with a car in it ({@link WreckSitePiece} builds it). */
public final class WreckSite extends Structure {
    public static final MapCodec<WreckSite> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Wrecks.Kind.CODEC.fieldOf("site").forGetter(site -> site.kind)
    ).apply(instance, WreckSite::new));

    private final Wrecks.Kind kind;

    public WreckSite(StructureSettings settings, Wrecks.Kind kind) {
        super(settings);
        this.kind = kind;
    }

    /** On fairly level ground, out of the water. */
    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!CarsConfig.get(CarsConfig.WRECK_SITES)) {
            return Optional.empty();
        }
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());
        long seed = context.random().nextLong();
        boolean along = facing.getAxis() == Direction.Axis.Z;
        int wide = along ? WreckSitePiece.width(kind) : WreckSitePiece.depth(kind);
        int deep = along ? WreckSitePiece.depth(kind) : WreckSitePiece.width(kind);
        int x = context.chunkPos().getMiddleBlockX() - wide / 2;
        int z = context.chunkPos().getMiddleBlockZ() - deep / 2;
        int[] heights = new int[9];
        for (int i = 0; i < heights.length; i++) {
            int px = x + i % 3 * (wide - 1) / 2;
            int pz = z + i / 3 * (deep - 1) / 2;
            heights[i] = height(context, px, pz, Heightmap.Types.WORLD_SURFACE_WG);
            if (heights[i] != height(context, px, pz, Heightmap.Types.OCEAN_FLOOR_WG)) {
                return Optional.empty(); // that's water
            }
        }
        Arrays.sort(heights);
        if (heights[8] - heights[0] > (kind == Wrecks.Kind.JUNKYARD ? 7 : 4)) {
            return Optional.empty();
        }
        BlockPos corner = new BlockPos(x, heights[4], z);
        return Optional.of(new GenerationStub(corner.offset(wide / 2, 0, deep / 2),
                builder -> builder.addPiece(new WreckSitePiece(kind, seed, corner, facing))));
    }

    /** The middle of the junkyard whose middle's in {@code chunk}, or null if there isn't one. */
    @Nullable
    public static BlockPos junkyardIn(ChunkAccess chunk) {
        for (Map.Entry<Structure, StructureStart> entry : chunk.getAllStarts().entrySet()) {
            if (entry.getKey() instanceof WreckSite site && site.kind == Wrecks.Kind.JUNKYARD && entry.getValue().isValid()) {
                return chunk.getPos().getMiddleBlockPosition(entry.getValue().getBoundingBox().minY());
            }
        }
        return null;
    }

    /** The first block of air over the ground. */
    private static int height(GenerationContext context, int x, int z, Heightmap.Types over) {
        return context.chunkGenerator().getBaseHeight(x, z, over, context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.WRECK_SITE.get();
    }
}
