package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModArmor {
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, ReikoCars.MODID);

    /** What a welder's mask is made of: a bit better than leather. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> WELDING_MASK = MATERIALS.register("welding_mask",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 2), 9, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(ReikoCars.id("welding_mask"))), 0.0F, 0.0F));

    private ModArmor() {
    }
}
