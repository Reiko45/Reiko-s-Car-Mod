package com.reiko.cars.wheels;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Wheels that have been put together off the car, on a Tire Machine: one's a rim with a tire on it, goes on the car in one go, and
 * comes off it the same way. As an item it's the rim, with the tire in it (and the tire's wear, for the rim has none of its own).
 */
public final class Mounting {
    private Mounting() {
    }

    /** The tire on the rim in {@code stack}, or null if it's bare. */
    @Nullable
    public static Fitted tire(ItemStack stack) {
        CustomPart part = CustomPartItem.of(stack);
        return part == null || part.kind() != PartKind.RIM ? null : stack.get(ModDataComponents.MOUNTED_TIRE.get());
    }

    public static boolean isWheel(ItemStack stack) {
        return tire(stack) != null;
    }

    /** {@code rim} with {@code tire} on it, {@code grams} out of balance. */
    public static ItemStack wheel(ItemStack rim, ItemStack tire, int grams) {
        ItemStack out = rim.copyWithCount(1);
        out.set(ModDataComponents.MOUNTED_TIRE.get(), CustomPartItem.fitted(tire, 0));
        Float worn = tire.get(ModDataComponents.PART_CONDITION.get());
        if (worn != null) {
            out.set(ModDataComponents.PART_CONDITION.get(), worn);
        }
        out.set(ModDataComponents.SETTING.get(), Balance.setting(grams));
        return out;
    }

    /** The rim of a wheel, on its own again. */
    public static ItemStack rim(ItemStack wheel) {
        ItemStack out = wheel.copyWithCount(1);
        out.remove(ModDataComponents.MOUNTED_TIRE.get());
        out.remove(ModDataComponents.PART_CONDITION.get());
        out.remove(ModDataComponents.SETTING.get());
        return out;
    }

    /** And its tire. */
    public static ItemStack tireOf(ItemStack wheel) {
        Fitted tire = tire(wheel);
        if (tire == null) {
            return ItemStack.EMPTY;
        }
        ItemStack out = CustomPartItem.stack(tire);
        Float worn = wheel.get(ModDataComponents.PART_CONDITION.get());
        if (worn != null) {
            out.set(ModDataComponents.PART_CONDITION.get(), worn);
        }
        return out;
    }

    /** How many grams a wheel's out of balance. */
    public static int grams(ItemStack wheel) {
        return isWheel(wheel) ? Math.max(0, wheel.getOrDefault(ModDataComponents.SETTING.get(), 1) - 1) * Balance.STEP : 0;
    }

    public static ItemStack withGrams(ItemStack wheel, int grams) {
        wheel.set(ModDataComponents.SETTING.get(), Balance.setting(grams));
        return wheel;
    }

    /** Why a tire and a rim won't go together, or null if they do. */
    @Nullable
    public static Component refusal(CustomPart rim, CustomPart tire) {
        if (rim.isToyOnly() != tire.isToyOnly() || rim.isToyOnly() && ((int) rim.stat("fits") & (int) tire.stat("fits")) == 0) {
            return Component.translatable("wheels.reikocars.sorts", tire.displayName(), rim.displayName());
        }
        if (rim.isBike() != tire.isBike()) {
            return Component.translatable(rim.isBike() ? "custom.reikocars.for_cars" : "custom.reikocars.for_bikes", tire.displayName());
        }
        return Size.of(rim) == Size.of(tire) ? null
                : Component.translatable("wheels.reikocars.sizes", tire.displayName(), Size.of(tire).displayName(), rim.displayName(), Size.of(rim).displayName());
    }

    /** Why {@code tire} won't go in {@code slot}, on the rim that's there, or null. And a big disc wants a rim with room in it, whichever of them's there first. */
    @Nullable
    public static Component refusal(Build build, PartSlot slot, CustomPart tire) {
        if ((slot.kind == PartKind.BRAKE || slot.kind == PartKind.RIM) && slot.corner() >= 0) {
            CustomPart brake = slot.kind == PartKind.BRAKE ? tire : build.part(PartSlot.ALL_BRAKES.get(slot.corner()));
            CustomPart around = slot.kind == PartKind.RIM ? tire : build.part(PartSlot.ALL_RIMS.get(slot.corner()));
            if (brake != null && around != null && brake.design() instanceof com.reiko.cars.brakes.BrakeDesign disc && !disc.fits(around)) {
                return Component.translatable("brakes.reikocars.too_big", disc.across(), around.displayName());
            }
        }
        PartSlot rim = slot.kind == PartKind.TIRE ? slot.wheelmate() : null;
        return rim == null || !build.has(rim) ? null : refusal(build.part(rim), tire);
    }

    /** Whether a tire goes round it, and it turns: a snowmobile's ski is a rim to the game, but not to a Tire Machine. */
    public static boolean isRound(CustomPart rim) {
        return !rim.id().startsWith("ski_");
    }

    /** What's more for somebody doing it with their hands: a tire they've pressed wants a machine to get it on. */
    @Nullable
    public static Component byHand(Player player, ItemStack held) {
        CustomPart part = CustomPartItem.of(held);
        return part == null || !part.is(WheelDesign.TIRE) || player.hasInfiniteMaterials() ? null : Component.translatable("wheels.reikocars.needs_machine", part.displayName());
    }

    /** Why the tire in {@code slot} can't come off by itself, or null if it can. */
    @Nullable
    public static Component stuck(Build build, PartSlot slot) {
        return slot.kind == PartKind.TIRE && slot.wheelmate() != null && Balance.isMounted(build.get(slot.wheelmate())) ? Component.translatable("wheels.reikocars.off_together") : null;
    }

    /** {@code build} with the tire that came on the rim in {@code held}, now that's in {@code slot}; or as it is, if none did. */
    public static Build withTire(Build build, PartSlot slot, ItemStack held) {
        Fitted tire = slot.kind == PartKind.RIM ? tire(held) : null;
        return tire == null ? build : build.with(slot.wheelmate(), tire);
    }

    /** What's come off when {@code rim} did, its tire first: back in one piece, if that's how they went on. */
    public static List<ItemStack> together(Fitted rim, List<ItemStack> off) {
        if (!Balance.isMounted(rim) || off.size() < 2 || CustomPartItem.of(off.getFirst()) == null || CustomPartItem.of(off.getFirst()).kind() != PartKind.TIRE) {
            return off;
        }
        List<ItemStack> out = new ArrayList<>(off);
        ItemStack tire = out.removeFirst();
        for (int i = 0; i < out.size(); i++) {
            CustomPart part = CustomPartItem.of(out.get(i));
            if (part != null && part.kind() == PartKind.RIM) {
                out.set(i, wheel(out.get(i), tire, Balance.grams(rim)));
                return out;
            }
        }
        return off;
    }
}
