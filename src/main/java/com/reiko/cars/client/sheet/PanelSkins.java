package com.reiko.cars.client.sheet;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.PartMesh;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/** The textures of hand-made panels that are drawn by themselves, off a car: a few of them are kept. */
public final class PanelSkins {
    private static final int KEPT = 24;
    private static final Map<String, ResourceLocation> TEXTURES = new LinkedHashMap<>(32, 0.75F, true);
    private static int made;

    private PanelSkins() {
    }

    /** {@code mesh}'s, with everything that's been done to it. */
    public static ResourceLocation of(PartMesh mesh) {
        ResourceLocation plain = ReikoCars.id(mesh.picture());
        if (mesh.shape() == null || mesh.shape().strokes.isEmpty()) {
            return plain;
        }
        ResourceLocation texture = TEXTURES.get(mesh.toString());
        if (texture == null) {
            texture = make(plain, mesh);
            TEXTURES.put(mesh.toString(), texture);
            if (TEXTURES.size() > KEPT) {
                Iterator<ResourceLocation> oldest = TEXTURES.values().iterator();
                let(oldest.next());
                oldest.remove();
            }
        }
        return texture;
    }

    private static ResourceLocation make(ResourceLocation plain, PartMesh mesh) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(plain)) {
            NativeImage image = NativeImage.read(in);
            // (Red and blue are the other way about in these, which makes no odds to how light it is.)
            int[] texels = PanelPaint.on(mesh, image.getWidth(), image.getHeight(), image.getPixelsRGBA());
            for (int i = 0; i < texels.length; i++) {
                image.setPixelRGBA(i % image.getWidth(), i / image.getWidth(), texels[i]);
            }
            ResourceLocation id = ReikoCars.id("dynamic/panel/" + made++);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
            return id;
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't paint {}", mesh, e);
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
        TEXTURES.values().forEach(PanelSkins::let);
        TEXTURES.clear();
    }
}
