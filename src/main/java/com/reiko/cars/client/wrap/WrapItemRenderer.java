package com.reiko.cars.client.wrap;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.wrap.View;
import com.reiko.cars.wrap.Wrap;
import com.reiko.cars.wrap.WrapItem;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws a car wrap as an item: a roll of vinyl with some of it hanging down, and on that what the left side of the car will look like. */
public final class WrapItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private WrapItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new WrapItemRenderer();
            }
            return renderer;
        }
    };

    private static final int KEPT = 64;
    private static final int WIDE = View.LEFT.width;
    /** The side of the car, over a strip of plain vinyl, over one of the cardboard inside the roll. */
    private static final int HIGH = View.LEFT.height + 16;
    private static final int VINYL = 0xFFF1EFEC; // blue, green, red
    private static final int LINE = 0xFFDCD2C6;
    private static final int CARD = 0xFF5B7FA3;
    private static final int SIDES = 10;
    private static final float ROLL_Y = 0.83F;
    private static final float ROLL = 0.115F;
    private static final float BOTTOM = 0.09F;

    private static final Map<Wrap, ResourceLocation> PICTURES = new LinkedHashMap<>(16, 0.75F, true);
    private static int made;

    private WrapItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static ResourceLocation picture(Wrap wrap) {
        ResourceLocation there = PICTURES.get(wrap);
        if (there != null) {
            return there;
        }
        NativeImage image = new NativeImage(WIDE, HIGH, false);
        for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < WIDE; x++) {
                int number = y < View.LEFT.height ? wrap.at(View.LEFT.index(x, y)) : Wrap.CLEAR;
                int color = number == Wrap.CLEAR ? 0 : wrap.color(number);
                image.setPixelRGBA(x, y, number != Wrap.CLEAR ? 0xFF000000 | (color & 255) << 16 | color & 0xFF00 | color >> 16 : y >= View.LEFT.height + 8 ? CARD
                        : y < View.LEFT.height && wrap.isBlank() && (x % 16 < 2 || y % 16 < 2) ? LINE : VINYL);
            }
        }
        ResourceLocation id = ReikoCars.id("dynamic/wrap/roll" + made++ + ".png");
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        PICTURES.put(wrap, id);
        if (PICTURES.size() > KEPT) {
            Iterator<ResourceLocation> oldest = PICTURES.values().iterator();
            Minecraft.getInstance().getTextureManager().release(oldest.next());
            oldest.remove();
        }
        return id;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Wrap wrap = WrapItem.of(stack);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(picture(wrap == null ? Wrap.BLANK : wrap)));
        PoseStack.Pose last = pose.last();
        float plain = (View.LEFT.height + 4.0F) / HIGH;
        float card = (View.LEFT.height + 12.0F) / HIGH;
        // What hangs down: its front, and its back.
        float z = 0.5F + ROLL;
        float shown = (float) View.LEFT.height / HIGH;
        float from = ROLL_Y - 0.06F;
        quad(last, consumer, light, overlay, 0.08F, from, z, 0.92F, BOTTOM + 0.03F, z, 0.0F, 0.0F, 1.0F, shown, 0.0F, 0.0F, 1.0F);
        quad(last, consumer, light, overlay, 0.05F, ROLL_Y, z - 0.004F, 0.95F, BOTTOM, z - 0.004F, 0.0F, plain, 1.0F, plain, 0.0F, 0.0F, 1.0F);
        quad(last, consumer, light, overlay, 0.05F, ROLL_Y, z - 0.012F, 0.95F, BOTTOM, z - 0.012F, 0.0F, plain, 1.0F, plain, 0.0F, 0.0F, -1.0F);
        // The roll, and the ends of it.
        for (int i = 0; i < SIDES; i++) {
            float a = (float) (Math.PI * 2.0 * i / SIDES);
            float b = (float) (Math.PI * 2.0 * (i + 1) / SIDES);
            float middle = (a + b) / 2.0F;
            float ya = ROLL_Y + (float) Math.sin(a) * ROLL;
            float za = 0.5F + (float) Math.cos(a) * ROLL;
            float yb = ROLL_Y + (float) Math.sin(b) * ROLL;
            float zb = 0.5F + (float) Math.cos(b) * ROLL;
            quad(last, consumer, light, overlay, 0.05F, yb, zb, 0.95F, ya, za, 0.0F, plain, 1.0F, plain, 0.0F, (float) Math.sin(middle), (float) Math.cos(middle));
            for (float x : new float[] {0.05F, 0.95F}) {
                float way = x < 0.5F ? -1.0F : 1.0F;
                vertex(last, consumer, light, overlay, x, ROLL_Y, 0.5F, 0.5F, card, way);
                vertex(last, consumer, light, overlay, x, ROLL_Y, 0.5F, 0.5F, card, way);
                vertex(last, consumer, light, overlay, x, ya, za, 0.5F, card, way);
                vertex(last, consumer, light, overlay, x, yb, zb, 0.5F, card, way);
            }
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float x, float y, float z, float u, float v, float nx) {
        consumer.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, 0.0F, 0.0F);
    }

    /** A rectangle as wide as from x0 to x1, from a top edge to a bottom one. */
    private static void quad(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float x0, float y0, float z0, float x1, float y1, float z1,
            float u0, float v0, float u1, float v1, float nx, float ny, float nz) {
        consumer.addVertex(pose, x0, y0, z0).setColor(-1).setUv(u0, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x0, y1, z1).setColor(-1).setUv(u0, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x1, y1, z1).setColor(-1).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x1, y0, z0).setColor(-1).setUv(u1, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
