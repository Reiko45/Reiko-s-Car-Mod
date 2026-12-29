package com.reiko.cars.interior;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/** What an interior can be covered in, and what goes into a roll of it. (In the same order as FABRICS in tools/models/covers.py.) */
public enum Fabric {
    CLOTH("minecraft:wool", 2, null),
    LEATHER("c:leathers", 2, null),
    SUEDE("c:leathers", 2, null),
    VELVET("minecraft:wool", 3, null),
    /** Vinyl with bits of metal in it. */
    FLAKE("c:leathers", 2, "c:nuggets/gold"),
    /** Its checks are in the main color and the insert's. */
    PLAID("minecraft:wool", 2, null),
    FUR("minecraft:wool", 4, null),
    /** Off something that swims, or slithers. */
    SCALES("c:leathers", 2, "c:slime_balls");

    public static final List<Fabric> ALL = List.of(values());

    private final TagKey<Item> stuff;
    private final int count;
    private final TagKey<Item> extra;

    Fabric(String stuff, int count, String extra) {
        this.stuff = tag(stuff);
        this.count = count;
        this.extra = extra == null ? null : tag(extra);
    }

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.parse(id));
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** "Suede". */
    public Component displayName() {
        return Component.translatable("fabric.reikocars." + id());
    }

    /** What it takes to sew one roll: the stuff itself, whatever else is in it, and thread. */
    public List<SizedIngredient> materials() {
        SizedIngredient thread = SizedIngredient.of(tag("c:strings"), 1);
        return extra == null ? List.of(SizedIngredient.of(stuff, count), thread) : List.of(SizedIngredient.of(stuff, count), SizedIngredient.of(extra, 1), thread);
    }

    public static Fabric byId(String id) {
        for (Fabric fabric : ALL) {
            if (fabric.id().equals(id)) {
                return fabric;
            }
        }
        throw new IllegalArgumentException("No fabric called " + id);
    }
}
