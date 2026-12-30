package com.reiko.cars.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Reads a car's texture back, to find its glass and to make its dirt, snow and scrapes from: from the resource packs, or, for a
 * custom car, from the one that was put together for it out of its parts' (see {@code client.custom.CustomLook}).
 */
public final class CarTextures {
    private CarTextures() {
    }

    @Nullable
    private static NativeImage made(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureManager().getTexture(texture, null) instanceof DynamicTexture dynamic ? dynamic.getPixels() : null;
    }

    /** {@code texture}'s pixels: a copy, for the caller to close. */
    static NativeImage read(ResourceLocation texture) throws IOException {
        NativeImage made = made(texture);
        if (made != null) {
            NativeImage copy = new NativeImage(made.getWidth(), made.getHeight(), false);
            copy.copyFrom(made);
            return copy;
        }
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(texture)) {
            return NativeImage.read(in);
        }
    }

    /**
     * {@code texture}'s pixels to make a layer over it from. A custom car's come at half the size: every one that's different
     * has a set of its own, so they're kept small.
     */
    public static NativeImage readForLayer(ResourceLocation texture) throws IOException {
        NativeImage made = made(texture);
        if (made == null) {
            return read(texture);
        }
        NativeImage half = new NativeImage(made.getWidth() / 2, made.getHeight() / 2, false);
        for (int y = 0; y < half.getHeight(); y++) {
            for (int x = 0; x < half.getWidth(); x++) {
                half.setPixelRGBA(x, y, made.getPixelRGBA(x * 2, y * 2));
            }
        }
        return half;
    }

    static void release(@Nullable ResourceLocation[] textures) {
        if (textures != null) {
            for (ResourceLocation texture : textures) {
                if (texture != null) {
                    Minecraft.getInstance().getTextureManager().release(texture);
                }
            }
        }
    }
}
