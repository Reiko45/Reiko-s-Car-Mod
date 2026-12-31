package com.reiko.cars.client.interior;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/**
 * Finds the maps that say where upholstery goes on parts' pictures: they're beside those ({@code .cover.png}). What's done with one is in {@link com.reiko.cars.interior.Sewn}.
 */
public final class Tailor {
    private Tailor() {
    }

    /** The map that goes with the picture at {@code picture}, as ABGR texels; or null if there's nothing to cover on it. */
    public static int[] map(String picture) {
        ResourceLocation id = ReikoCars.id(picture.substring(0, picture.length() - 4) + ".cover.png");
        var resource = Minecraft.getInstance().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            return null;
        }
        try (InputStream in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
            return image.getPixelsRGBA();
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't read the upholstery map {}", id, e);
            return null;
        }
    }
}
