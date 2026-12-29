package com.reiko.cars.home;

import com.reiko.cars.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/** What food trucks are for: how filling each thing is. (A steak's 8, and 0.8; a baked potato's 5, and 0.6.) */
public final class Foods {
    public static final FoodProperties BURGER = food(12, 0.9F).build();
    public static final FoodProperties HOT_DOG = food(9, 0.8F).build();
    public static final FoodProperties TACO = food(8, 0.8F).build();
    public static final FoodProperties FRIES = food(6, 0.6F).fast().build();
    public static final FoodProperties PIZZA_SLICE = food(7, 0.7F).build();
    public static final FoodProperties DONUT = food(4, 0.3F).fast().build();
    public static final FoodProperties FISH_AND_CHIPS = food(11, 0.8F).build();
    /** Wakes you up. */
    public static final FoodProperties COFFEE = food(2, 0.2F).alwaysEdible().effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 90 * 20, 0), 1.0F)
            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 90 * 20, 0), 1.0F).build();

    private Foods() {
    }

    private static FoodProperties.Builder food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
    }

    /** Whether a coffee bar makes it quicker than other kitchens. */
    static boolean isBrew(ItemStack stack) {
        return stack.is(ModItems.COFFEE.get());
    }
}
