package com.reiko.cars.sheet;

import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** What a panel's worked out of: how heavy it is, against steel, and how far it stretches before it won't any more, in pixels. */
public enum SheetMetal {
    STEEL(1.0F, 4.0F, 1.0F, 0x8E949C, PaintFinish.METALLIC),
    /** It'll go twice as far as anything needs to, and shows every slip of the hand. */
    COPPER(1.18F, 6.0F, 1.35F, 0xB4683C, PaintFinish.METALLIC),
    /** As light as anything, but it tears if it's pulled about. */
    ALLOY(0.42F, 3.0F, 1.15F, 0xC4C9D0, PaintFinish.METALLIC);

    public static final List<SheetMetal> ALL = List.of(values());

    public final float mass;
    public final float reach;
    /** How much it shows of what wasn't done evenly. */
    public final float soft;
    /** What it looks like before it's painted. */
    public final int bare;

    SheetMetal(float mass, float reach, float soft, int rgb, PaintFinish finish) {
        this.mass = mass;
        this.reach = reach;
        this.soft = soft;
        this.bare = Paint.of(rgb, finish, null);
    }

    /** What {@code stack} is a sheet of, or null. */
    @Nullable
    public static SheetMetal of(ItemStack stack) {
        for (SheetMetal metal : ALL) {
            if (stack.is(metal.item())) {
                return metal;
            }
        }
        return null;
    }

    public Item item() {
        return com.reiko.cars.registry.ModItems.SHEETS.get(this).get();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("sheet.reikocars.metal." + id());
    }
}
