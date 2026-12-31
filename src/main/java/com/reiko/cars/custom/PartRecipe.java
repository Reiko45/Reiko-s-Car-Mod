package com.reiko.cars.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModRecipes;
import com.reiko.cars.trailer.TrailerItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * A frame or a part made at the Parts Bench, straight from what the player's carrying. Recipes are data files
 * ({@code data/reikocars/recipe/parts/engine_v8.json} and the rest), so a data pack can change what they cost:
 *
 * <pre>{@code
 * {
 *   "type": "reikocars:part_fabrication",
 *   "materials": [{"tag": "c:ingots/iron", "count": 22}, {"item": "minecraft:piston", "count": 4}],
 *   "result": {"id": "reikocars:engine_v8"}
 * }
 * }</pre>
 *
 * <p>That's what a stock one costs. A mechanical part can be made to another {@link Grade} there too: junk takes half as much, and
 * the good ones take gears of gold and diamond on top.
 */
public final class PartRecipe implements Recipe<RecipeInput> {
    private static final TagKey<Item> GOLD_GEARS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "gears/gold"));
    private static final TagKey<Item> DIAMOND_GEARS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "gears/diamond"));

    private final List<SizedIngredient> materials;
    private final ItemStack result;

    public PartRecipe(List<SizedIngredient> materials, ItemStack result) {
        this.materials = List.copyOf(materials);
        this.result = result;
    }

    /** Every one there is: the frames, then the parts, each in their usual order. The same on both sides, so a number will do for one. */
    public static List<RecipeHolder<PartRecipe>> sorted(RecipeManager recipes) {
        List<RecipeHolder<PartRecipe>> all = new ArrayList<>(recipes.getAllRecipesFor(ModRecipes.PART_FABRICATION.get()));
        all.sort(Comparator.<RecipeHolder<PartRecipe>>comparingInt(holder -> holder.value().order()).thenComparing(holder -> holder.id().toString()));
        return all;
    }

    private int order() {
        CustomPart part = CustomPartItem.of(result);
        return part != null ? 1000 + part.index() : result.getItem() instanceof CarItem car ? car.carType().ordinal()
                : result.getItem() instanceof TrailerItem trailer ? 500 + trailer.trailerType().ordinal() : Integer.MAX_VALUE;
    }

    /** Which of the bench's pages it's on. */
    public PartKind.Group group() {
        CustomPart part = CustomPartItem.of(result);
        return part != null ? part.group() : result.getItem() instanceof TrailerItem trailer && !trailer.trailerType().isImplement() ? PartKind.Group.TRAILER : PartKind.Group.FRAMES;
    }

    /** What the bench makes things for: cars (and what they pull), motorcycles, off-road toys, and tractors (and what they pull). */
    public enum Side {
        CARS, MOTORCYCLES, TOYS, TRACTORS
    }

    /** What it's for; first of all, if it goes on more than one of them. */
    public Side side() {
        CustomPart part = CustomPartItem.of(result);
        if (part != null) {
            return part.isFarm() ? Side.TRACTORS : part.isToyOnly() ? Side.TOYS : part.isBike() || Engines.isForBikes(part) ? Side.MOTORCYCLES : Side.CARS;
        }
        if (result.getItem() instanceof TrailerItem trailer) {
            return trailer.trailerType().isImplement() ? Side.TRACTORS : Side.CARS;
        }
        FrameKind frame = result.getItem() instanceof CarItem car ? FrameKind.of(car.carType()) : null;
        return frame == null ? Side.CARS : frame.farm ? Side.TRACTORS : !frame.bike ? Side.CARS : frame.toy != null ? Side.TOYS : Side.MOTORCYCLES;
    }

    /** Which page it's on of those for {@code side}, or null if it's nothing to do with that. */
    @org.jetbrains.annotations.Nullable
    public PartKind.Group page(Side side) {
        CustomPart part = CustomPartItem.of(result);
        if ((side == Side.MOTORCYCLES || side == Side.TOYS) && part != null && part.group() == PartKind.Group.ENGINE && Engines.goesInBikes(part)) {
            return PartKind.Group.ENGINE; // (most of what goes in their engines goes in cars' as well)
        }
        if (side == Side.MOTORCYCLES && part != null && BikePack.isShared(part)) {
            return PartKind.Group.BIKE; // (and so does what goes in their batteries)
        }
        return side() == side ? group() : side == Side.TOYS && part != null && part.isToy() ? part.toyGroup() : null;
    }

    public boolean isGraded() {
        CustomPart part = CustomPartItem.of(result);
        return part != null && part.kind().graded;
    }

    /** What it takes to make one to {@code grade}. */
    public List<SizedIngredient> materials(Grade grade) {
        if (grade == Grade.STOCK || !isGraded()) {
            return materials;
        }
        int all = materials.stream().mapToInt(SizedIngredient::count).sum();
        List<SizedIngredient> out = new ArrayList<>();
        for (SizedIngredient material : materials) {
            out.add(grade == Grade.JUNK ? new SizedIngredient(material.ingredient(), (material.count() + 1) / 2) : material);
        }
        if (grade == Grade.SPORT || grade == Grade.RACE) {
            add(out, GOLD_GEARS, 1 + all / 16);
        }
        if (grade == Grade.RACE) {
            add(out, DIAMOND_GEARS, 1 + all / 20);
        }
        return out;
    }

    /** Adds {@code count} of {@code gears}, on top of any it takes already. */
    private static void add(List<SizedIngredient> materials, TagKey<Item> gears, int count) {
        for (int i = 0; i < materials.size(); i++) {
            ItemStack[] items = materials.get(i).getItems();
            if (items.length > 0 && java.util.Arrays.stream(items).allMatch(stack -> stack.is(gears))) {
                materials.set(i, new SizedIngredient(materials.get(i).ingredient(), materials.get(i).count() + count));
                return;
            }
        }
        materials.add(SizedIngredient.of(gears, count));
    }

    /** One, made to {@code grade}. */
    public ItemStack result(Grade grade) {
        ItemStack made = result.copy();
        return isGraded() ? CustomPartItem.withGrade(made, grade) : made;
    }

    /** Whether {@code items} hold enough of {@code materials} for {@code times} of them; and takes it out of them, if they do and it's to. */
    public static boolean use(List<ItemStack> items, List<SizedIngredient> materials, int times, boolean take) {
        int[] left = items.stream().mapToInt(ItemStack::getCount).toArray();
        for (SizedIngredient material : materials) {
            int need = material.count() * times;
            for (int i = 0; i < left.length && need > 0; i++) {
                if (left[i] > 0 && material.ingredient().test(items.get(i))) {
                    int used = Math.min(need, left[i]);
                    left[i] -= used;
                    need -= used;
                }
            }
            if (need > 0) {
                return false;
            }
        }
        if (take) {
            for (int i = 0; i < left.length; i++) {
                items.get(i).setCount(left[i]);
            }
        }
        return true;
    }

    // ---- what the game asks of a recipe: it's only ever made by the bench's own menu ----

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> out = NonNullList.create();
        materials.forEach(material -> out.add(material.ingredient()));
        return out;
    }

    @Override
    public boolean isSpecial() {
        return true; // not one for the recipe book
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.PARTS_BENCH.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PART_FABRICATION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.PART_FABRICATION.get();
    }

    public static final class Serializer implements RecipeSerializer<PartRecipe> {
        private static final MapCodec<PartRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                SizedIngredient.FLAT_CODEC.listOf(1, 8).fieldOf("materials").forGetter(recipe -> recipe.materials),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
        ).apply(instance, PartRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, PartRecipe> STREAM_CODEC = StreamCodec.composite(
                SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), recipe -> recipe.materials,
                ItemStack.STREAM_CODEC, recipe -> recipe.result,
                PartRecipe::new);

        @Override
        public MapCodec<PartRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PartRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
