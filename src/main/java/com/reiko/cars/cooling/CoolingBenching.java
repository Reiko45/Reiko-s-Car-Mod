package com.reiko.cars.cooling;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Work on a Cooling Bench: cutting a radiator's core, a fan, an impeller, hoses or an oil cooler to a size ({@link CoolSizes}); and soldering a core that's been cut,
 * or one that's split its seams ({@link Soldering}).
 */
public final class CoolingBenching {
    private CoolingBenching() {
    }

    /** What's been done to what's in {@code stack}: see {@link CoolSizes#setting}. */
    public static int setting(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SETTING.get(), 0);
    }

    /** Whether there's anything to be done to {@code part} here. */
    public static boolean takes(@Nullable CustomPart part) {
        return CoolSizes.of(part) != null;
    }

    /** What it takes to make another. */
    public static Item metal(CustomPart part) {
        return part.is("coolhose_rubber") || part.is("coolhose_silicone") ? Items.SLIME_BALL : part.is("radcore_brass") || part.is("coolhose_copper") ? Items.COPPER_INGOT : Items.IRON_INGOT;
    }

    /** How much of that. */
    public static int costs(CustomPart part, int setting) {
        return switch (part.kind()) {
            case RADIATOR -> CoolingSystem.metal(part, setting);
            case FAN -> (int) Math.ceil(CoolSizes.big(part, setting, 0) * Math.max(1.0F, part.stat("fans")) / 45.0);
            case OIL_COOLER -> CoolSizes.big(part, setting, 0) * CoolSizes.big(part, setting, 1) > 500.0 ? 2 : 1;
            default -> 1;
        };
    }

    /** Whether there's something on it already: that has to come off before it's cut. */
    private static boolean isDressed(ItemStack stack) {
        return !stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY).isEmpty();
    }

    /** Whether what's in {@code stack} is a core that wants soldering. */
    public static boolean isLoose(ItemStack stack) {
        return CoolSizes.of(CustomPartItem.of(stack)) == CoolSizes.CORE && CoolSizes.CORE.solder(setting(stack)) == Solder.LEAKS;
    }

    /** What nobody else's hands would leave the same: which tubes came out thicker than others. */
    public static long seed(Player player, CustomPart part, int setting) {
        return player.getUUID().getLeastSignificantBits() ^ part.id().hashCode() * 0x5DEECE66DL ^ CoolSizes.CORE.cut(setting) * 0x2545F4914F6CDD1DL;
    }

    /** Why {@code player} can't make what they're holding like that, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, int setting) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        CoolSizes sizes = CoolSizes.of(part);
        if (sizes == null) {
            return Component.translatable("gui.reikocars.cooling_bench.needs");
        }
        if (isDressed(held)) {
            return Component.translatable("gui.reikocars.cooling_bench.dressed");
        }
        if (!sizes.isRight(setting) || sizes.cut(setting) == sizes.cut(setting(held))) {
            return Component.translatable("gui.reikocars.cooling_bench.same");
        }
        Item metal = metal(part);
        return player.hasInfiniteMaterials() || player.getInventory().countItem(metal) >= costs(part, setting) ? null
                : Component.translatable("gui.reikocars.cooling_bench.no_metal", costs(part, setting), metal.getDescription());
    }

    private static boolean isAt(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.level().getBlockState(pos).is(ModBlocks.COOLING_BENCH.get()) && player.canInteractWithBlock(pos, 4.0);
    }

    /** Makes one of what's in {@code player}'s hand like {@code setting} says, on the bench at {@code pos}. A core's tubes are only tacked in, after that. */
    public static void make(ServerPlayer player, BlockPos pos, int setting) {
        if (!isAt(player, pos)) {
            return;
        }
        Component no = mayNot(player, setting);
        if (no != null) {
            player.displayClientMessage(no, true);
            return;
        }
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        CoolSizes sizes = CoolSizes.of(part);
        if (!player.hasInfiniteMaterials()) {
            Item metal = metal(part);
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(metal), costs(part, setting), player.inventoryMenu.getCraftSlots());
        }
        ItemStack made = held.split(1);
        ItemStack rest = held.copy();
        made.set(ModDataComponents.SETTING.get(), sizes.soldered(sizes.cut(setting), Solder.LEAKS));
        player.setItemInHand(InteractionHand.MAIN_HAND, made); // (it's the one that's wanted next)
        if (!rest.isEmpty()) {
            player.getInventory().placeItemBackInInventory(rest);
        }
        SoundEvent sound = (part.kind() == PartKind.FAN || part.is("coolhose_copper") ? ModSounds.COOLING_BENCH_BEND : ModSounds.COOLING_BENCH_CUT).get();
        player.level().playSound(null, pos, sound, SoundSource.BLOCKS, 0.7F, 0.96F + player.getRandom().nextFloat() * 0.08F);
        player.displayClientMessage(Component.translatable("gui.reikocars.cooling_bench.done", part.displayName(), sizes.text(part, setting)), true);
    }

    /** Has done with soldering the core in {@code player}'s hand, after all of these {@code holds} of the torch. */
    public static void solder(ServerPlayer player, BlockPos pos, List<Integer> holds) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!isAt(player, pos) || !isLoose(held) || held.getCount() != 1 || holds.isEmpty() || holds.size() > Soldering.MOST) {
            return;
        }
        Solder is = Soldering.after(seed(player, part, setting(held)), holds).solder();
        held.set(ModDataComponents.SETTING.get(), CoolSizes.CORE.soldered(setting(held), is));
        player.displayClientMessage(Component.translatable("gui.reikocars.cooling_bench.is_now", part.displayName(), is.displayName()), true);
        if (is == Solder.FINE) {
            CarAdvancements.award(player, "fine_solder");
        }
    }
}
