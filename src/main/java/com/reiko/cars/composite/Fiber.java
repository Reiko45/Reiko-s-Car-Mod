package com.reiko.cars.composite;

import com.reiko.cars.registry.ModItems;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;

/** What a layer of cloth is spun from. What it weighs and how strong it is are for one layer in resin, against the same panel in steel. */
public enum Fiber {
    /** Cheap, forgiving, and hard enough in the open air. */
    GLASS(0xCBD8C6, 0.100F, 0.17F, 0.5, 0.0F),
    /** Stiff and light, but it wants pressure and heat. */
    CARBON(0xAEB4BD, 0.055F, 0.25F, 2.5, 0.30F),
    /** What bulletproof vests are made of: it bends and tears before it breaks. */
    ARAMID(0xE8BE4A, 0.050F, 0.29F, 2.5, 0.18F),
    /** Carbon one way and aramid the other, in whatever color that's dyed. */
    HYBRID(0xAEB4BD, 0.053F, 0.27F, 3.0, 0.24F);

    public final int rgb;
    final float mass;
    final float strength;
    /** What a sheet of it adds to a part's worth, in dollars. */
    final double value;
    /** How much of what it could be is lost if it's only left to harden by itself. */
    final float wants;

    Fiber(int rgb, float mass, float strength, double value, float wants) {
        this.rgb = rgb;
        this.mass = mass;
        this.strength = strength;
        this.value = value;
        this.wants = wants;
    }

    /** What it comes in. (A hybrid takes a sheet of the one for each of the other.) */
    public List<ItemLike> cloth() {
        return switch (this) {
            case GLASS -> List.of(ModItems.FIBERGLASS_CLOTH.get());
            case CARBON -> List.of(ModItems.CARBON_CLOTH.get());
            case ARAMID -> List.of(ModItems.ARAMID_CLOTH.get());
            case HYBRID -> List.of(ModItems.CARBON_CLOTH.get(), ModItems.ARAMID_CLOTH.get());
        };
    }

    /** What can go behind the layer that shows: anything that's one sort of fiber. */
    public boolean isBacking() {
        return this != HYBRID;
    }

    /** "Carbon", where there's no room for more or it's plain enough. */
    public Component shortName() {
        return Component.translatable("composite.reikocars.fiber." + name().toLowerCase(Locale.ROOT) + ".short");
    }

    public Component displayName() {
        return Component.translatable("composite.reikocars.fiber." + name().toLowerCase(Locale.ROOT));
    }
}
