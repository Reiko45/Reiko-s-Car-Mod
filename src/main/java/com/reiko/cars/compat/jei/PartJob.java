package com.reiko.cars.compat.jei;

import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

/** One page of the Parts Bench's in JEI: a part, made to one grade. */
record PartJob(RecipeHolder<PartRecipe> holder, Grade grade) {
    static List<PartJob> all(RecipeManager recipes) {
        List<PartJob> out = new ArrayList<>();
        for (RecipeHolder<PartRecipe> holder : PartRecipe.sorted(recipes)) {
            out.add(new PartJob(holder, Grade.STOCK));
            if (holder.value().isGraded()) {
                for (Grade grade : Grade.values()) {
                    if (grade != Grade.STOCK) {
                        out.add(new PartJob(holder, grade));
                    }
                }
            }
        }
        return out;
    }

    ResourceLocation id() {
        return holder.id().withSuffix("/" + grade.getSerializedName());
    }
}
