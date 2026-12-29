package com.reiko.cars.home;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmokingRecipe;
import org.jetbrains.annotations.Nullable;

/**
 * A car's kitchen, on the server: anything a smoker cooks, on as many burners as its kitchen part has, all over one fire that burns any
 * furnace fuel. It goes on cooking on the road. Left to keep at it, it takes what's raw out of the cupboards by itself, and fuel, and
 * puts what's cooked back in them.
 */
public final class Kitchen {
    /** The most burners any kitchen has. In its container there's what's on each of them, then what's come off each, then the fuel. */
    public static final int MOST = 6;
    public static final int COOKED = MOST;
    public static final int FUEL = 2 * MOST;
    public static final int SLOTS = FUEL + 1;
    /** How far along each thing is, out of this much. */
    public static final int DONE = 1000;

    private final CustomCar car;
    private final SimpleContainer items;
    private final RecipeManager.CachedCheck<SingleRecipeInput, SmokingRecipe> recipes = RecipeManager.createCheck(RecipeType.SMOKING);
    private final float[] cooked = new float[MOST];
    /** Ticks of fire left, and how many there were when that fuel went on. */
    private float lit;
    private float fuel;
    private int minding;

    Kitchen(CustomCar car) {
        this.car = car;
        this.items = new SimpleContainer(SLOTS) {
            @Override
            public boolean stillValid(Player player) {
                return !car.isRemoved() && car.isInReach(player);
            }
        };
    }

    public SimpleContainer items() {
        return items;
    }

    /** Where it is: in the back, or in a drawer over the tailgate. */
    PartSlot slot() {
        return car.build().has(PartSlot.KITCHEN) || !car.build().has(PartSlot.DRAWERS) ? PartSlot.KITCHEN : PartSlot.DRAWERS;
    }

    @Nullable
    private CustomPart part() {
        return car.build().part(slot());
    }

    /** Whether anybody can get at it, and it can be lit: one in a drawer has to be pulled out. */
    public boolean isOut() {
        return slot() == PartSlot.KITCHEN || car.trip().isDrawn();
    }

    private static float stat(@Nullable CustomPart kitchen, String stat) {
        float value = kitchen == null ? 0.0F : kitchen.stat(stat);
        return value <= 0.0F ? 1.0F : value;
    }

    /** How many things it cooks at once: 0 with no kitchen. */
    public int burners() {
        CustomPart kitchen = part();
        return kitchen == null ? 0 : Math.clamp((int) kitchen.stat("burners"), 0, MOST);
    }

    /** How far along what's on burner {@code burner} is, out of {@link #DONE}. */
    public int progress(int burner) {
        return Math.min(DONE, Math.round(cooked[burner]));
    }

    public boolean isLit() {
        return lit > 0.0F;
    }

    /** How much of the fuel that went on last is left, out of {@link #DONE}. */
    public int flame() {
        return fuel <= 0.0F ? 0 : Math.round(Math.min(1.0F, lit / fuel) * DONE);
    }

    /** What {@code food} cooks into, or null if it doesn't. */
    @Nullable
    public SmokingRecipe recipeFor(ItemStack food) {
        return food.isEmpty() ? null : recipes.getRecipeFor(new SingleRecipeInput(food), car.level()).map(RecipeHolder::value).orElse(null);
    }

    /** One tick; {@code minded}: whether it's to help itself from the cupboards. Says whether anything's cooking. */
    boolean tick(boolean minded) {
        int burners = burners();
        if (burners == 0 || !isOut()) {
            lit = 0.0F;
            return false;
        }
        if (minded && --minding <= 0) {
            minding = 10;
            helpItself(burners);
        }
        if (lit > 0.0F) {
            lit--;
        } else if (items.isEmpty()) {
            return false;
        }
        CustomPart kitchen = part();
        boolean cooking = false;
        for (int i = 0; i < burners; i++) {
            ItemStack food = items.getItem(i);
            SmokingRecipe recipe = recipeFor(food);
            ItemStack result = recipe == null ? ItemStack.EMPTY : recipe.assemble(new SingleRecipeInput(food), car.level().registryAccess());
            if (result.isEmpty() || !fits(COOKED + i, result)) {
                cooked[i] = 0.0F;
                continue;
            }
            if (!isLit() && !light(kitchen)) {
                cooked[i] = Math.max(0.0F, cooked[i] - 10.0F); // the fire's out: it cools off
                continue;
            }
            cooking = true;
            float speed = stat(kitchen, "cook") * (kitchen.stat("brews") > 0.0F && Foods.isBrew(result) ? BREWS : 1.0F);
            cooked[i] += speed * DONE / Math.max(1, recipe.getCookingTime());
            if (cooked[i] >= DONE) {
                cooked[i] = 0.0F;
                ItemStack done = items.getItem(COOKED + i);
                if (done.isEmpty()) {
                    items.setItem(COOKED + i, result.copy());
                } else {
                    done.grow(result.getCount());
                }
                food.shrink(1);
                items.setChanged();
                car.home().cooked(result);
            }
        }
        return cooking;
    }

    /** How many times as fast a coffee bar makes coffee. */
    private static final float BREWS = 3.0F;

    /** Puts one more bit of fuel on, if there is any. */
    private boolean light(CustomPart kitchen) {
        ItemStack next = items.getItem(FUEL);
        int burns = next.getBurnTime(RecipeType.SMOKING);
        if (burns <= 0) {
            return false;
        }
        lit = fuel = burns * stat(kitchen, "thrift");
        ItemStack left = next.getCraftingRemainingItem();
        next.shrink(1);
        if (next.isEmpty() && !left.isEmpty()) {
            items.setItem(FUEL, left); // a lava bucket leaves its bucket
        }
        items.setChanged();
        return true;
    }

    private boolean fits(int slot, ItemStack result) {
        ItemStack there = items.getItem(slot);
        return there.isEmpty() || ItemStack.isSameItemSameComponents(there, result)
                && there.getCount() + result.getCount() <= Math.min(there.getMaxStackSize(), items.getMaxStackSize());
    }

    /** Puts what's cooked away in the cupboards, and gets out something raw for every burner that's free, and fuel if it's out of that. */
    private void helpItself(int burners) {
        SimpleContainer cupboards = car.bed();
        int room = car.storageRows() * 9;
        for (int i = 0; i < burners; i++) {
            ItemStack done = items.getItem(COOKED + i);
            if (!done.isEmpty() && putAway(cupboards, room, done)) {
                items.setChanged();
            }
        }
        for (int i = 0; i < burners; i++) {
            if (!items.getItem(i).isEmpty()) {
                continue;
            }
            for (int slot = 0; slot < room; slot++) {
                if (recipeFor(cupboards.getItem(slot)) != null) {
                    items.setItem(i, cupboards.removeItem(slot, 1));
                    break;
                }
            }
        }
        if (items.getItem(FUEL).isEmpty() && !isLit() && needsFire(burners)) {
            for (int slot = 0; slot < room; slot++) {
                ItemStack stack = cupboards.getItem(slot);
                if (isJustFuel(stack)) {
                    items.setItem(FUEL, cupboards.removeItem(slot, 1));
                    break;
                }
            }
        }
    }

    private boolean needsFire(int burners) {
        for (int i = 0; i < burners; i++) {
            if (!items.getItem(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Whether something's kept for burning, and it's not somebody's tools or planks that happen to: coal and the like. */
    private static boolean isJustFuel(ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMOKING) > 0 && (stack.is(net.minecraft.tags.ItemTags.COALS) || stack.is(net.minecraft.world.item.Items.COAL_BLOCK)
                || stack.is(net.minecraft.world.item.Items.DRIED_KELP_BLOCK) || stack.is(net.minecraft.world.item.Items.LAVA_BUCKET)
                || stack.is(net.minecraft.world.item.Items.BLAZE_ROD));
    }

    /** Moves as much of {@code stack} as there's room for into the first {@code room} slots of {@code cupboards}. */
    static boolean putAway(SimpleContainer cupboards, int room, ItemStack stack) {
        int before = stack.getCount();
        for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
            for (int slot = 0; slot < room && !stack.isEmpty(); slot++) {
                ItemStack there = cupboards.getItem(slot);
                if (pass == 0 && !there.isEmpty() && ItemStack.isSameItemSameComponents(there, stack)) {
                    int moved = Math.min(stack.getCount(), there.getMaxStackSize() - there.getCount());
                    if (moved > 0) {
                        there.grow(moved);
                        stack.shrink(moved);
                    }
                } else if (pass == 1 && there.isEmpty()) {
                    cupboards.setItem(slot, stack.copyAndClear());
                }
            }
        }
        if (stack.getCount() != before) {
            cupboards.setChanged();
        }
        return stack.getCount() != before;
    }

    CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (int slot = 0; slot < SLOTS; slot++) {
            if (!items.getItem(slot).isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putByte("Slot", (byte) slot);
                list.add(items.getItem(slot).save(registries, entry));
            }
        }
        tag.put("Items", list);
        tag.putFloat("Lit", lit);
        tag.putFloat("Fuel", fuel);
        ListTag done = new ListTag();
        for (float each : cooked) {
            done.add(net.minecraft.nbt.FloatTag.valueOf(each));
        }
        tag.put("Cooked", done);
        return tag;
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        items.clearContent();
        for (Tag each : tag.getList("Items", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) each;
            int slot = entry.getByte("Slot");
            if (slot >= 0 && slot < SLOTS) {
                ItemStack.parse(registries, entry).ifPresent(stack -> items.setItem(slot, stack));
            }
        }
        lit = tag.getFloat("Lit");
        fuel = tag.getFloat("Fuel");
        ListTag done = tag.getList("Cooked", Tag.TAG_FLOAT);
        for (int i = 0; i < MOST; i++) {
            cooked[i] = done.getFloat(i);
        }
    }
}
