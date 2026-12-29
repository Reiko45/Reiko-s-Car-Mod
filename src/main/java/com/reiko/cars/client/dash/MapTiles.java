package com.reiko.cars.client.dash;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.road.Asphalt;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * The map on a dash screen: what the ground looks like from above, wherever this player's been in a car with one. It's drawn from the chunks
 * their own game has, a few every tick, in squares of {@link #SIZE} blocks that are kept in their game's folder. How see-through each point is
 * says what's there, for finding the way: {@link #ROAD}, {@link #WATER} or {@link #LAND}.
 */
public final class MapTiles {
    static final int SIZE = 256;
    /** A square of what's there, for finding the way, is this many blocks across; and how many of those there are across a tile. */
    static final int CELL = 4;
    static final int CELLS = SIZE / CELL;
    static final byte UNKNOWN = 0;
    static final byte LAND = 1;
    static final byte WATER = 2;
    static final byte ROAD = 3;

    private static final int LAND_ALPHA = 255;
    private static final int WATER_ALPHA = 254;
    private static final int ROAD_ALPHA = 253;
    /** How many chunks are looked at in a tick; how far round, in chunks; and how long till one's looked at again, near and far, in ticks. */
    private static final int A_TICK = 5;
    private static final int ROUND = 12;
    private static final int AGAIN_NEAR = 300;
    private static final int AGAIN = 2400;
    private static final int KEPT = 72;
    private static final int[][] SPIRAL = spiral();

    private static final class Tile {
        final int x;
        final int z;
        final Path file;
        @Nullable
        NativeImage image;
        @Nullable
        DynamicTexture texture;
        @Nullable
        ResourceLocation id;
        @Nullable
        CompletableFuture<NativeImage> loading;
        final byte[] cells = new byte[CELLS * CELLS];
        boolean changed;
        boolean unsaved;
        boolean smooth;
        long used;

        Tile(int x, int z, Path file) {
            this.x = x;
            this.z = z;
            this.file = file;
        }
    }

    private final Path folder;
    private final Map<Long, Tile> tiles = new HashMap<>();
    private final Map<Long, Long> looked = new HashMap<>();
    private final String name;
    private int next;
    private long ticks;

    MapTiles(Path world, ResourceLocation dimension) {
        folder = world.resolve(WorldFolder.tidy(dimension.getNamespace() + "_" + dimension.getPath()));
        name = WorldFolder.tidy(dimension.getPath());
    }

    private static int[][] spiral() {
        List<int[]> out = new ArrayList<>();
        for (int x = -ROUND; x <= ROUND; x++) {
            for (int z = -ROUND; z <= ROUND; z++) {
                if (x * x + z * z <= ROUND * ROUND) {
                    out.add(new int[] {x, z});
                }
            }
        }
        out.sort(java.util.Comparator.comparingInt(at -> at[0] * at[0] + at[1] * at[1]));
        return out.toArray(new int[0][]);
    }

    private static Path file(Path folder, int x, int z) {
        return folder.resolve(x + "_" + z + ".png");
    }

    @Nullable
    private static NativeImage read(Path file) {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try (InputStream in = Files.newInputStream(file)) {
            NativeImage image = NativeImage.read(NativeImage.Format.RGBA, in);
            if (image.getWidth() == SIZE && image.getHeight() == SIZE) {
                return image;
            }
            image.close();
        } catch (IOException e) {
            ReikoCars.LOGGER.warn("Couldn't read part of the dash screen's map, {}", file, e);
        }
        return null;
    }

    private Tile tile(int x, int z) {
        Tile tile = tiles.computeIfAbsent(ChunkPos.asLong(x, z), key -> {
            Tile fresh = new Tile(x, z, file(folder, x, z));
            fresh.loading = CompletableFuture.supplyAsync(() -> read(fresh.file), Util.ioPool());
            return fresh;
        });
        tile.used = ticks;
        if (tile.loading != null && tile.loading.isDone()) {
            tile.image = tile.loading.join();
            tile.loading = null;
            if (tile.image == null) {
                tile.image = new NativeImage(NativeImage.Format.RGBA, SIZE, SIZE, true);
            } else {
                for (int cell = 0; cell < tile.cells.length; cell++) {
                    tile.cells[cell] = cell(tile.image, cell % CELLS, cell / CELLS);
                }
                tile.changed = true;
            }
        }
        return tile;
    }

    /** What most of a cell is; it's a road if there's any there. */
    private static byte cell(NativeImage image, int cx, int cz) {
        int water = 0;
        int known = 0;
        int road = 0;
        for (int x = 0; x < CELL; x++) {
            for (int z = 0; z < CELL; z++) {
                int alpha = image.getPixelRGBA(cx * CELL + x, cz * CELL + z) >>> 24;
                known += alpha > 0 ? 1 : 0;
                water += alpha == WATER_ALPHA ? 1 : 0;
                road += alpha == ROAD_ALPHA ? 1 : 0;
            }
        }
        return road >= 3 ? ROAD : known == 0 ? UNKNOWN : water * 2 > known ? WATER : LAND;
    }

    // ---- looking round ----

    /** Looks at a few more of the chunks round {@code from}. */
    void look(Minecraft minecraft, BlockPos from) {
        ticks++;
        ClientLevel level = minecraft.level;
        int cx = from.getX() >> 4;
        int cz = from.getZ() >> 4;
        int round = Math.min(ROUND, minecraft.options.getEffectiveRenderDistance());
        int done = 0;
        for (int tried = 0; tried < 60 && done < A_TICK; tried++) {
            int[] at = SPIRAL[next % SPIRAL.length];
            next = (next + 1) % SPIRAL.length;
            if (Math.abs(at[0]) > round || Math.abs(at[1]) > round) {
                next = 0;
                continue;
            }
            long key = ChunkPos.asLong(cx + at[0], cz + at[1]);
            Long before = looked.get(key);
            if (before != null && ticks - before < (at[0] * at[0] + at[1] * at[1] <= 4 ? AGAIN_NEAR : AGAIN)) {
                continue;
            }
            LevelChunk chunk = level.getChunkSource().getChunk(cx + at[0], cz + at[1], false);
            if (chunk == null || chunk.isEmpty()) {
                continue;
            }
            Tile tile = tile(chunk.getPos().getMinBlockX() >> 8, chunk.getPos().getMinBlockZ() >> 8);
            if (tile.image == null) {
                next = 0; // (it's still being read: from the start again, so that there's no hole right here)
                break;
            }
            draw(level, chunk, tile, from.getY());
            looked.put(key, ticks);
            done++;
        }
        if (looked.size() > 20000) {
            looked.values().removeIf(when -> ticks - when > AGAIN);
        }
        if (ticks % 10 == 0) {
            upload();
        }
        if (ticks % 600 == 0) {
            save(false);
        }
        if (tiles.size() > KEPT) {
            tiles.values().stream().filter(tile -> tile.loading == null && ticks - tile.used > 200).min(java.util.Comparator.comparingLong(tile -> tile.used)).ifPresent(this::drop);
        }
    }

    private void draw(ClientLevel level, LevelChunk chunk, Tile tile, int eye) {
        boolean roofed = level.dimensionType().hasCeiling();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        LevelChunk north = level.getChunkSource().getChunk(chunk.getPos().x, chunk.getPos().z - 1, false);
        int bx = chunk.getPos().getMinBlockX();
        int bz = chunk.getPos().getMinBlockZ();
        int[] above = new int[16];
        for (int x = 0; x < 16; x++) {
            above[x] = north == null || north.isEmpty() ? Integer.MIN_VALUE : top(level, north, pos, bx + x, bz - 1, roofed, eye);
        }
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int y = top(level, chunk, pos, bx + x, bz + z, roofed, eye);
                tile.image.setPixelRGBA(bx + x & SIZE - 1, bz + z & SIZE - 1, color(level, chunk, pos, y, above[x]));
                above[x] = y;
            }
        }
        for (int cell = 0; cell < 16; cell++) {
            int cx = (bx & SIZE - 1) / CELL + cell % 4;
            int cz = (bz & SIZE - 1) / CELL + cell / 4;
            tile.cells[cz * CELLS + cx] = cell(tile.image, cx, cz);
        }
        tile.changed = true;
        tile.unsaved = true;
    }

    /** How high the ground is there, leaving {@code pos} on it. Under a roof it's the floor that's nearest below {@code eye}. */
    private static int top(ClientLevel level, LevelChunk chunk, BlockPos.MutableBlockPos pos, int x, int z, boolean roofed, int eye) {
        int y = roofed ? Math.min(eye + 6, level.getMaxBuildHeight() - 1) : chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        int least = level.getMinBuildHeight();
        pos.set(x, y, z);
        if (roofed) {
            while (y > least && !chunk.getBlockState(pos).isAir()) {
                pos.setY(--y);
            }
        }
        while (y > least) {
            BlockState state = chunk.getBlockState(pos);
            if (!state.isAir() && state.getMapColor(level, pos) != MapColor.NONE) {
                break;
            }
            pos.setY(--y);
        }
        return y;
    }

    private static int color(ClientLevel level, LevelChunk chunk, BlockPos.MutableBlockPos pos, int y, int north) {
        BlockState state = chunk.getBlockState(pos);
        if (state.getFluidState().is(FluidTags.WATER)) {
            int deep = 0;
            while (deep < 12 && y > level.getMinBuildHeight() && chunk.getBlockState(pos).getFluidState().is(FluidTags.WATER)) {
                pos.setY(--y);
                deep++;
            }
            return pack(Strokes.mix(0xFF4F93D2, 0xFF21518C, deep / 12.0F), 1.0F, WATER_ALPHA);
        }
        boolean road = state.is(Asphalt.ROAD);
        if (!road && (state.is(Blocks.SNOW) || !state.isSolid())) { // (snow on it, or a cone)
            pos.setY(y - 1);
            road = chunk.getBlockState(pos).is(Asphalt.ROAD);
            pos.setY(y);
        }
        float slope = north == Integer.MIN_VALUE || y == north ? 0.93F : y > north ? 1.06F : 0.80F;
        if (road) {
            return pack(0xFFE9ECF0, y < north ? 0.9F : 1.0F, ROAD_ALPHA);
        }
        int color = state.getMapColor(level, pos).col;
        // (A little grayer than a map you'd hold, so that roads and what's drawn over it stand out.)
        int gray = ((color >> 16 & 255) * 3 + (color >> 8 & 255) * 5 + (color & 255) * 2) / 10;
        color = Strokes.mix(0xFF000000 | color, 0xFF000000 | gray * 0x10101, state.is(BlockTags.LEAVES) ? 0.18F : 0.26F);
        return pack(color, slope * 0.92F, LAND_ALPHA);
    }

    /** In the order a picture has them. */
    private static int pack(int rgb, float light, int alpha) {
        int r = Mth.clamp(Math.round((rgb >> 16 & 255) * light), 0, 255);
        int g = Mth.clamp(Math.round((rgb >> 8 & 255) * light), 0, 255);
        int b = Mth.clamp(Math.round((rgb & 255) * light), 0, 255);
        return alpha << 24 | b << 16 | g << 8 | r;
    }

    // ---- keeping it ----

    private void upload() {
        Minecraft minecraft = Minecraft.getInstance();
        for (Tile tile : tiles.values()) {
            if (!tile.changed || tile.image == null) {
                continue;
            }
            tile.changed = false;
            if (tile.texture == null) {
                tile.texture = new DynamicTexture(tile.image);
                tile.id = ReikoCars.id("dynamic/dash_map/" + name + "/" + tile.x + "_" + tile.z);
                minecraft.getTextureManager().register(tile.id, tile.texture);
                tile.texture.bind(); // (or the far side of it would show along its edge)
                com.mojang.blaze3d.platform.GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
                com.mojang.blaze3d.platform.GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
                tile.smooth = false;
            } else {
                tile.texture.upload();
            }
        }
    }

    /** Writes down what's new, off to one side; or, as they leave, here and now. */
    private void save(boolean now) {
        for (Tile tile : tiles.values()) {
            write(tile, now);
        }
    }

    private void write(Tile tile, boolean now) {
        if (!tile.unsaved || tile.image == null) {
            return;
        }
        tile.unsaved = false;
        NativeImage copy = new NativeImage(NativeImage.Format.RGBA, SIZE, SIZE, false);
        copy.copyFrom(tile.image);
        Runnable write = () -> {
            try (copy) {
                Files.createDirectories(tile.file.getParent());
                Path fresh = tile.file.resolveSibling(tile.file.getFileName() + ".new");
                copy.writeToFile(fresh);
                Files.move(fresh, tile.file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                ReikoCars.LOGGER.warn("Couldn't keep part of the dash screen's map, {}", tile.file, e);
            }
        };
        if (now) {
            write.run();
        } else {
            Util.ioPool().execute(write);
        }
    }

    private void drop(Tile tile) {
        write(tile, false);
        release(tile);
        tiles.remove(ChunkPos.asLong(tile.x, tile.z));
    }

    private static void release(Tile tile) {
        if (tile.id != null) {
            Minecraft.getInstance().getTextureManager().release(tile.id); // (that closes the picture too)
        } else if (tile.image != null) {
            tile.image.close();
        }
        tile.image = null;
    }

    /** They've left this world. */
    void close() {
        save(true);
        tiles.values().forEach(MapTiles::release);
        tiles.clear();
    }

    // ---- showing it ----

    /** Draws what's round {@code x, z}, that being at {@code atX, atY}, {@code zoom} points to a block and turned round by {@code turn} degrees, out to {@code reach} points. */
    void show(GuiGraphics graphics, float atX, float atY, double x, double z, float zoom, float turn, float reach, int fine, int tint) {
        graphics.flush();
        float round = reach / zoom;
        boolean smooth = zoom * fine < 1.6F;
        graphics.setColor((tint >> 16 & 255) / 255.0F, (tint >> 8 & 255) / 255.0F, (tint & 255) / 255.0F, 1.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(atX, atY, 0.0F);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(turn));
        for (int tx = Mth.floor((x - round) / SIZE); tx <= Mth.floor((x + round) / SIZE); tx++) {
            for (int tz = Mth.floor((z - round) / SIZE); tz <= Mth.floor((z + round) / SIZE); tz++) {
                Tile tile = tile(tx, tz);
                if (tile.texture == null) {
                    continue;
                }
                if (tile.smooth != smooth) {
                    tile.texture.setFilter(smooth, false);
                    tile.smooth = smooth;
                }
                graphics.pose().pushPose();
                graphics.pose().translate((float) ((tx * (double) SIZE - x) * zoom), (float) ((tz * (double) SIZE - z) * zoom), 0.0F);
                graphics.pose().scale(zoom, zoom, 1.0F);
                graphics.blit(tile.id, 0, 0, 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
                graphics.pose().popPose();
            }
        }
        graphics.pose().popPose();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** What's in each tile that's to hand; and, for the rest, where to read it: for {@link Route} to work from, off to one side. */
    Map<Long, byte[]> cells() {
        Map<Long, byte[]> out = new HashMap<>();
        tiles.forEach((key, tile) -> {
            if (tile.image != null) {
                out.put(key, tile.cells.clone());
            }
        });
        return out;
    }

    /** The same for a tile that's only on the disk; null if it isn't there either. */
    @Nullable
    byte[] readCells(int x, int z) {
        try (NativeImage image = read(file(folder, x, z))) {
            if (image == null) {
                return null;
            }
            byte[] out = new byte[CELLS * CELLS];
            for (int cell = 0; cell < out.length; cell++) {
                out[cell] = cell(image, cell % CELLS, cell / CELLS);
            }
            return out;
        }
    }
}
