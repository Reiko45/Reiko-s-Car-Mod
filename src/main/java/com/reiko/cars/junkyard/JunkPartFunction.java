package com.reiko.cars.junkyard;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.custom.Wrecks;
import com.reiko.cars.registry.ModWorldgen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

/** {@code reikocars:junk_part} in a loot table: whatever the item was, it's some part off a wreck instead (see {@link Wrecks#part}). */
public final class JunkPartFunction implements LootItemFunction {
    public static final JunkPartFunction INSTANCE = new JunkPartFunction();
    public static final MapCodec<JunkPartFunction> CODEC = MapCodec.unit(INSTANCE);

    private JunkPartFunction() {
    }

    @Override
    public LootItemFunctionType<JunkPartFunction> getType() {
        return ModWorldgen.JUNK_PART.get();
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        return Wrecks.part(context.getRandom());
    }
}
