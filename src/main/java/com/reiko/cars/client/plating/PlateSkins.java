package com.reiko.cars.client.plating;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartMesh;
import java.util.BitSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** The textures of plated parts that are drawn by themselves, off a car: a few of them are kept. */
public final class PlateSkins {
    private static final int KEPT = 32;
    private static final Map<PlateArt.Art, Skin> SKINS = new LinkedHashMap<>(32, 0.75F, true);
    private static int made;

    /** @param faces which of its faces they're for */
    public record Skin(ResourceLocation metal, @Nullable ResourceLocation inlay, BitSet faces) {
    }

    private PlateSkins() {
    }

    /** What {@code fitted} is drawn with, as {@code mesh} has it; null if it isn't plated. */
    @Nullable
    public static Skin of(PartMesh mesh, @Nullable Fitted fitted, boolean mirrored) {
        if (fitted == null || fitted.plating() == null) {
            return null;
        }
        PlateArt.Art art = CustomLook.plated(mesh, fitted, mirrored);
        Skin skin = SKINS.get(art);
        if (skin == null) {
            skin = new Skin(texture(art, art.metal()), art.inlay() == null ? null : texture(art, art.inlay()), art.faces());
            SKINS.put(art, skin);
            if (SKINS.size() > KEPT) {
                Iterator<Skin> oldest = SKINS.values().iterator();
                let(oldest.next());
                oldest.remove();
            }
        }
        return skin;
    }

    private static ResourceLocation texture(PlateArt.Art art, int[] texels) {
        NativeImage image = new NativeImage(art.width(), art.height(), false);
        for (int i = 0; i < texels.length; i++) {
            image.setPixelRGBA(i % art.width(), i / art.width(), texels[i]);
        }
        ResourceLocation id = ReikoCars.id("dynamic/plate/" + made++);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        return id;
    }

    private static void let(Skin skin) {
        Minecraft.getInstance().getTextureManager().release(skin.metal);
        if (skin.inlay != null) {
            Minecraft.getInstance().getTextureManager().release(skin.inlay);
        }
    }

    /** Lets them all go, for when the resource packs change. */
    public static void forgetAll() {
        SKINS.values().forEach(PlateSkins::let);
        SKINS.clear();
    }
}
