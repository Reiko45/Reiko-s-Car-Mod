package com.reiko.cars.client.interior;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.interior.Sewn;
import com.reiko.cars.interior.Upholstery;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Parts' pictures with upholstery on them, for showing a part by itself (on a car, they're all on one picture: see CustomLook). */
public final class Dressed {
    private static final int KEPT = 64;
    private static final Map<String, ResourceLocation> TEXTURES = new LinkedHashMap<>(64, 0.75F, true);
    private static int made;

    private Dressed() {
    }

    /** The texture for {@code mesh} covered in {@code cover}, or its own if none of it is. */
    public static ResourceLocation texture(PartMesh mesh, @Nullable Upholstery cover) {
        boolean made = mesh.isMade();
        ResourceLocation plain = made ? null : ReikoCars.id(mesh.picture());
        if (cover == null && !made) {
            return plain;
        }
        String key = cover == null || made && !mesh.isUpholstered() ? mesh.toString() : mesh + "@" + cover;
        ResourceLocation texture = TEXTURES.get(key);
        if (texture == null) {
            texture = made ? painted(mesh, cover) : make(plain, mesh, cover);
            TEXTURES.put(key, texture);
            if (TEXTURES.size() > KEPT) {
                Iterator<ResourceLocation> oldest = TEXTURES.values().iterator();
                let(oldest.next());
                oldest.remove();
            }
        }
        return texture;
    }

    /** The picture of one that somebody's made, which isn't among the mod's assets: a rim, a tire, or a seat in {@code cover}. */
    private static ResourceLocation painted(PartMesh mesh, @Nullable Upholstery cover) {
        int[] texels = mesh.painted(cover);
        NativeImage image = new NativeImage(mesh.sheetWidth, mesh.sheetHeight, false);
        for (int i = 0; i < texels.length; i++) {
            image.setPixelRGBA(i % mesh.sheetWidth, i / mesh.sheetWidth, texels[i]);
        }
        ResourceLocation id = ReikoCars.id("dynamic/dressed/" + made++);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        return id;
    }

    private static ResourceLocation make(ResourceLocation plain, PartMesh mesh, Upholstery cover) {
        int[] map = Tailor.map(mesh.picture());
        if (map == null) {
            return plain;
        }
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(plain)) {
            NativeImage image = NativeImage.read(in);
            int[] texels = Sewn.dress(image.getPixelsRGBA(), map, cover);
            for (int i = 0; i < texels.length; i++) {
                image.setPixelRGBA(i % image.getWidth(), i / image.getWidth(), texels[i]);
            }
            ResourceLocation id = ReikoCars.id("dynamic/dressed/" + made++);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
            return id;
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't cover {}", mesh, e);
            return plain;
        }
    }

    private static void let(ResourceLocation texture) {
        if (texture.getPath().startsWith("dynamic/")) {
            Minecraft.getInstance().getTextureManager().release(texture);
        }
    }

    /** Lets them all go, for when the resource packs change. */
    public static void forgetAll() {
        TEXTURES.values().forEach(Dressed::let);
        TEXTURES.clear();
    }
}
