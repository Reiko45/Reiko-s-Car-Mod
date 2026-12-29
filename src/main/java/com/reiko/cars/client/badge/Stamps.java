package com.reiko.cars.client.badge;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Stamp;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** What there is to stamp on a badge, read off its pictures: the sheet of shapes and emblems, and the game's own letters. */
public final class Stamps {
    public static final ResourceLocation SHEET = ReikoCars.id("textures/gui/badge_stamps.png");
    private static final ResourceLocation LETTERS = ResourceLocation.withDefaultNamespace("textures/font/ascii.png");

    public final List<Stamp> shapes = new ArrayList<>();
    public final List<Stamp> emblems = new ArrayList<>();
    private final Stamp[] letters = new Stamp[128];

    private Stamps() {
    }

    public static Stamps read() {
        Stamps stamps = new Stamps();
        try (NativeImage sheet = open(SHEET); NativeImage font = open(LETTERS)) {
            for (int i = 0; i < Stamp.SHAPES.length + Stamp.EMBLEMS.length; i++) {
                Stamp stamp = cut(sheet, i % Stamp.COLUMNS * Stamp.CELL, i / Stamp.COLUMNS * Stamp.CELL, Stamp.CELL);
                if (i < Stamp.SHAPES.length) {
                    stamps.shapes.add(stamp);
                } else {
                    stamps.emblems.add(stamp.trimmed());
                }
            }
            int cell = font.getWidth() / 16;
            for (int c = 33; c < 127; c++) {
                Stamp letter = cut(font, c % 16 * cell, c / 16 * cell, cell).trimmed();
                stamps.letters[c] = cell == 8 ? letter : letter.scaled(8.0F / cell); // (a resource pack's may be finer)
            }
        } catch (IOException e) {
            ReikoCars.LOGGER.warn("Couldn't read the Badge Designer's stamps", e);
        }
        return stamps;
    }

    private static NativeImage open(ResourceLocation id) throws IOException {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(id)) {
            return NativeImage.read(in);
        }
    }

    private static Stamp cut(NativeImage from, int x, int y, int size) {
        byte[] pixels = new byte[size * size];
        for (int i = 0; i < pixels.length; i++) {
            int color = from.getPixelRGBA(x + i % size, y + i / size); // alpha, blue, green, red
            pixels[i] = (byte) ((color >>> 24) < 128 ? 0 : (color >> 8 & 255) < 128 ? Stamp.RIM : Stamp.FILL);
        }
        return new Stamp(size, size, pixels);
    }

    /** The letter, digit or sign {@code c}, or null if there's no stamp of it. */
    @Nullable
    public Stamp letter(char c) {
        return c < 128 ? letters[c] : null;
    }
}
