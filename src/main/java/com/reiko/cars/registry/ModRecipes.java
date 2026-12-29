package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.BlueprintCopyRecipe;
import com.reiko.cars.custom.BrushingRecipe;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.workbench.CarAssemblyRecipe;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ReikoCars.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ReikoCars.MODID);

    /** Cars put together at the Car Workbench. */
    public static final Supplier<RecipeType<CarAssemblyRecipe>> CAR_ASSEMBLY = TYPES.register("car_assembly",
            () -> RecipeType.simple(ReikoCars.id("car_assembly")));
    public static final Supplier<RecipeSerializer<CarAssemblyRecipe>> CAR_ASSEMBLY_SERIALIZER = SERIALIZERS.register("car_assembly",
            CarAssemblyRecipe.Serializer::new);

    /** Custom cars' frames and parts, made at the Parts Bench. */
    public static final Supplier<RecipeType<PartRecipe>> PART_FABRICATION = TYPES.register("part_fabrication",
            () -> RecipeType.simple(ReikoCars.id("part_fabrication")));
    public static final Supplier<RecipeSerializer<PartRecipe>> PART_FABRICATION_SERIALIZER = SERIALIZERS.register("part_fabrication",
            PartRecipe.Serializer::new);

    /** A rusty part brushed clean in a crafting grid. */
    public static final Supplier<RecipeSerializer<BrushingRecipe>> BRUSHING_SERIALIZER = SERIALIZERS.register("brushing",
            () -> new SimpleCraftingRecipeSerializer<>(BrushingRecipe::new));
    /** A blueprint and blank ones, crafted into copies. */
    public static final Supplier<RecipeSerializer<BlueprintCopyRecipe>> BLUEPRINT_COPYING_SERIALIZER = SERIALIZERS.register("blueprint_copying",
            () -> new SimpleCraftingRecipeSerializer<>(BlueprintCopyRecipe::new));
    /** A badge and blank ones, crafted into copies. */
    public static final Supplier<RecipeSerializer<com.reiko.cars.badge.BadgeCopyRecipe>> BADGE_COPYING_SERIALIZER = SERIALIZERS.register("badge_copying",
            () -> new SimpleCraftingRecipeSerializer<>(com.reiko.cars.badge.BadgeCopyRecipe::new));

    /** A drawn car wrap and blank ones, crafted into copies. */
    public static final Supplier<RecipeSerializer<com.reiko.cars.wrap.WrapCopyRecipe>> WRAP_COPYING_SERIALIZER = SERIALIZERS.register("wrap_copying",
            () -> new SimpleCraftingRecipeSerializer<>(com.reiko.cars.wrap.WrapCopyRecipe::new));

    private ModRecipes() {
    }
}
