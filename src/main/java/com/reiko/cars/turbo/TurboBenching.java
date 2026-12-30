package com.reiko.cars.turbo;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/** Work on a Turbo Bench: making a wheel, a set of charge pipes or an intercooler to a size, out of an ingot's worth of new metal; and balancing a wheel. */
public final class TurboBenching {
    private TurboBenching() {
    }

    /** What's been done to what's in {@code stack}: see {@link Sizes#setting}. */
    public static int setting(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SETTING.get(), 0);
    }

    /** What it takes to make {@code sizes} of thing over again. */
    public static TagKey<Item> takes(Sizes sizes) {
        return sizes == Sizes.CORE ? Tags.Items.INGOTS_COPPER : Tags.Items.INGOTS_IRON;
    }

    /** Which way the heavy side of a wheel is when {@code player} takes it off the lathe: no two people's are the same, nor any two sizes. */
    public static long seed(Player player, CustomPart wheel, int step) {
        return player.getUUID().getLeastSignificantBits() ^ wheel.id().hashCode() * 0x5DEECE66DL ^ step * 0x2545F4914F6CDD1DL;
    }

    /** Why {@code player} can't make what they're holding to size number {@code step}, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, int step) {
        ItemStack held = player.getMainHandItem();
        Sizes sizes = Sizes.of(CustomPartItem.of(held));
        if (sizes == null) {
            return Component.translatable("gui.reikocars.turbo_bench.needs");
        }
        if (step < 1 || step > sizes.count || step == Sizes.step(setting(held))) {
            return Component.translatable("gui.reikocars.turbo_bench.same");
        }
        return player.hasInfiniteMaterials() || player.getInventory().contains(stack -> stack.is(takes(sizes))) ? null
                : Component.translatable("gui.reikocars.turbo_bench.no_metal." + sizes.id());
    }

    private static boolean isAt(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.level().getBlockState(pos).is(ModBlocks.TURBO_BENCH.get()) && player.canInteractWithBlock(pos, 4.0);
    }

    /** Makes one of what's in {@code player}'s hand to size number {@code step}, on the bench at {@code pos}. A wheel wants balancing after. */
    public static void make(ServerPlayer player, BlockPos pos, int step) {
        if (!isAt(player, pos)) {
            return;
        }
        Component no = mayNot(player, step);
        if (no != null) {
            player.displayClientMessage(no, true);
            return;
        }
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        Sizes sizes = Sizes.of(part);
        if (!player.hasInfiniteMaterials()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(takes(sizes)), 1, player.inventoryMenu.getCraftSlots());
        }
        ItemStack made = held.split(1);
        ItemStack rest = held.copy();
        made.set(ModDataComponents.SETTING.get(), Sizes.setting(step, sizes == Sizes.WHEEL ? Sizes.Balanced.ROUGH : Sizes.Balanced.FACTORY));
        player.setItemInHand(InteractionHand.MAIN_HAND, made); // (it's the one that's wanted next)
        if (!rest.isEmpty()) {
            player.getInventory().placeItemBackInInventory(rest);
        }
        player.level().playSound(null, pos, ModSounds.TURBO_BENCH_CUT.get(), SoundSource.BLOCKS, 0.7F, 0.96F + player.getRandom().nextFloat() * 0.08F);
        player.displayClientMessage(Component.translatable("gui.reikocars.turbo_bench.done", part.displayName(), TurboText.big(sizes, sizes.at(step))), true);
        if (sizes == Sizes.WHEEL) {
            CarAdvancements.award(player, "own_wheel");
        }
    }

    /** Has done with balancing the wheel in {@code player}'s hand, after {@code goes} with the grinder ({@link Balancer}). */
    public static void balance(ServerPlayer player, BlockPos pos, List<Integer> goes) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        int step = Sizes.step(setting(held));
        if (!isAt(player, pos) || !Sizes.isWheel(part) || step == 0 || held.getCount() != 1 || goes.isEmpty() || goes.size() > Balancer.MOST) {
            return;
        }
        Sizes.Balanced had = Sizes.balanced(setting(held));
        Sizes.Balanced is = Balancer.judge(Balancer.out(Balancer.after(seed(player, part, step), goes)));
        // (Whoever's made a worse job of it starts again from the marks they left the last time.)
        if (had == Sizes.Balanced.ROUGH || is.ordinal() > had.ordinal()) {
            held.set(ModDataComponents.SETTING.get(), Sizes.setting(step, is));
            had = is;
        }
        player.displayClientMessage(Component.translatable("gui.reikocars.turbo_bench.balanced", part.displayName(), had.displayName()), true);
        if (is == Sizes.Balanced.DEAD) {
            CarAdvancements.award(player, "dead_true");
        }
    }
}
