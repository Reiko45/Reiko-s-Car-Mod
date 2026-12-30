package com.reiko.cars.client.plating;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartMesh;
import java.util.BitSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** The textures of plated parts, and of ones whose weave can be seen, that are drawn by themselves, off a car: a few of them are kept. */
public final class PlateSkins {
    private static final int KEPT = 32;
    private static final Map<PlateArt.Art, Skin> SKINS = new LinkedHashMap<>(32, 0.75F, true);
    private static final PaintShine SHINE = new PaintShine();
    private static int made;

    /** @param faces which of its faces they're for */
    public record Skin(ResourceLocation metal, @Nullable ResourceLocation inlay, BitSet faces) {
    }

    private PlateSkins() {
    }

    /** What {@code fitted} is drawn with, as {@code mesh} has it; null if it's painted. */
    @Nullable
    public static Skin of(PartMesh mesh, @Nullable Fitted fitted, boolean mirrored) {
        if (fitted == null || !fitted.isBare()) {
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

    /**
     * Draws what's plated of {@code mesh}, lying as it is in its own pixels, and says which faces those were: none, if {@code fitted} isn't
     * plated. The rest of it is for whoever asked.
     */
    public static BitSet draw(PartMesh mesh, Fitted fitted, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Skin skin = of(mesh, fitted, false);
        if (skin == null) {
            return new BitSet();
        }
        SHINE.shape((mesh.min[0] + mesh.max[0]) / 2.0F, (mesh.min[1] + mesh.max[1]) / 2.0F, (mesh.min[2] + mesh.max[2]) / 2.0F,
                mesh.max[0] - mesh.min[0], mesh.max[1] - mesh.min[1], mesh.max[2] - mesh.min[2]);
        SHINE.begin(pose.last(), light);
        SHINE.use(fitted.color());
        draw(mesh, skin.faces, pose.last(), SHINE.paint(buffers.getBuffer(RenderType.entityCutoutNoCull(skin.metal))), light, overlay);
        if (skin.inlay != null) {
            draw(mesh, skin.faces, pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(skin.inlay)), light, overlay);
        }
        for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
            if (PaintShine.isOn() && PaintShine.wears(fitted.color(), coat)) {
                draw(mesh, skin.faces, pose.last(), SHINE.coat(coat, buffers.getBuffer(coat.type)), light, overlay);
            }
        }
        return skin.faces;
    }

    private static void draw(PartMesh mesh, BitSet faces, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay) {
        for (int face = faces.nextSetBit(0); face >= 0; face = faces.nextSetBit(face + 1)) {
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                consumer.addVertex(pose, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(-1)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(overlay).setLight(light).setNormal(pose, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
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
