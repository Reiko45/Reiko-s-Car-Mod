package com.reiko.cars.client.wrap;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * Any way of drawing, a hair nearer to the eye than it'd be. A wrap's drawn like this right over the paint, from the same faces; so what's
 * over the paint and has to be exactly as far away (its shine) doesn't land on the wrap, and what's over the wrap in the same way lands on nothing
 * else. Whatever goes over both of them (dirt, snow, scrapes) is drawn like this too, on a wrapped car.
 */
final class Over extends RenderType {
    private static final Map<RenderType, RenderType> ALL = new IdentityHashMap<>();

    private Over(RenderType type) {
        super("reikocars_over_" + type, type.format(), type.mode(), type.bufferSize(), type.affectsCrumbling(), type.sortOnUpload(), () -> {
            type.setupRenderState();
            RenderSystem.polygonOffset(0.0F, -3.0F);
            RenderSystem.enablePolygonOffset();
        }, () -> {
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
            type.clearRenderState();
        });
    }

    static RenderType of(RenderType type) {
        if (ALL.size() > 2000) {
            ALL.clear(); // (textures come and go, and each has its own)
        }
        return ALL.computeIfAbsent(type, Over::new);
    }

    static MultiBufferSource of(MultiBufferSource buffers) {
        return type -> buffers.getBuffer(of(type));
    }
}
