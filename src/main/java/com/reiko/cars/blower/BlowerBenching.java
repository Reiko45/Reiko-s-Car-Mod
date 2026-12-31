package com.reiko.cars.blower;

import com.reiko.cars.advancement.CarAdvancements;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/** Work on a Blower Bench: cutting a pair of rotors, or turning a pulley to a size, out of an ingot's worth of new metal; and fitting rotors to each other. */
public final class BlowerBenching {
    /** The gap a pair that nobody could build any better has, at the most, in thousandths: for bragging about. */
    public static final int SNUG = 5;

    private BlowerBenching() {
    }

    /** What's been done to what's in {@code stack}: see {@link RotorCut#setting} and {@link Pulleys}. */
    public static int setting(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SETTING.get(), 0);
    }

    /** Whether there's anything a Blower Bench could do to {@code part}. */
    public static boolean takes(@Nullable CustomPart part) {
        return part != null && BlowerText.isMeasured(part);
    }

    /** Where a pair of rotors is high when {@code player} takes them off the cutter: no two people's are the same, nor any two pairs. */
    public static long seed(Player player, CustomPart rotors, RotorCut cut) {
        return player.getUUID().getLeastSignificantBits() ^ rotors.id().hashCode() * 0x5DEECE66DL ^ cut.fitted(1, RotorCut.Even.DEAD).setting() * 0x2545F4914F6CDD1DL;
    }

    /** What rotors like {@code cut} are like before anybody's fitted them to each other. */
    public static RotorCut rough(Player player, CustomPart rotors, RotorCut cut) {
        return cut.fitted(RotorFit.gap(RotorFit.start(seed(player, rotors, cut), RotorFit.places(cut.lobes().count))), RotorCut.Even.ROUGH);
    }

    /** Why {@code player} can't make what they're holding to {@code setting}, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, int setting) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!takes(part)) {
            return Component.translatable("gui.reikocars.blower_bench.needs");
        }
        if (part.kind() == PartKind.BLOWER_ROTORS) {
            RotorCut to = RotorCut.read(setting);
            RotorCut is = RotorCut.read(setting(held));
            if (to == null || is != null && is.isLike(to) && is.even() == RotorCut.Even.ROUGH) {
                return Component.translatable("gui.reikocars.blower_bench.same_cut");
            }
        } else if (setting < 1 || setting > Pulleys.of(part).count || setting == setting(held)) {
            return Component.translatable("gui.reikocars.blower_bench.same");
        }
        return player.hasInfiniteMaterials() || player.getInventory().contains(stack -> stack.is(Tags.Items.INGOTS_IRON)) ? null : Component.translatable("gui.reikocars.blower_bench.no_metal");
    }

    private static boolean isAt(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.level().getBlockState(pos).is(ModBlocks.BLOWER_BENCH.get()) && player.canInteractWithBlock(pos, 4.0);
    }

    /** Makes one of what's in {@code player}'s hand to {@code setting}, on the bench at {@code pos}. Rotors want fitting to each other after. */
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
        boolean rotors = part.kind() == PartKind.BLOWER_ROTORS;
        if (!player.hasInfiniteMaterials()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(Tags.Items.INGOTS_IRON), 1, player.inventoryMenu.getCraftSlots());
        }
        ItemStack made = held.split(1);
        ItemStack rest = held.copy();
        made.set(ModDataComponents.SETTING.get(), rotors ? rough(player, part, RotorCut.read(setting)).setting() : setting);
        player.setItemInHand(InteractionHand.MAIN_HAND, made); // (it's the one that's wanted next)
        if (!rest.isEmpty()) {
            player.getInventory().placeItemBackInInventory(rest);
        }
        player.level().playSound(null, pos, (rotors ? ModSounds.BLOWER_BENCH_CUT : ModSounds.TURBO_BENCH_CUT).get(), SoundSource.BLOCKS, 0.7F, 0.96F + player.getRandom().nextFloat() * 0.08F);
        player.displayClientMessage(rotors ? Component.translatable("gui.reikocars.blower_bench.cut", part.displayName())
                : Component.translatable("gui.reikocars.blower_bench.turned", part.displayName(), BlowerText.inches(Pulleys.of(part).at(setting))), true);
        CarAdvancements.award(player, rotors ? "own_rotors" : "own_pulley");
    }

    /** Has done with fitting the rotors in {@code player}'s hand to each other, after {@code goes} with the grinder ({@link RotorFit}). */
    public static void fit(ServerPlayer player, BlockPos pos, List<Integer> goes) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        RotorCut cut = part == null || part.kind() != PartKind.BLOWER_ROTORS ? null : RotorCut.read(setting(held));
        if (!isAt(player, pos) || cut == null || held.getCount() != 1 || goes.isEmpty() || goes.size() > RotorFit.MOST) {
            return;
        }
        double[] room = RotorFit.after(seed(player, part, cut), cut, goes);
        RotorCut is = cut.fitted(RotorFit.gap(room), RotorFit.judge(RotorFit.off(room)));
        held.set(ModDataComponents.SETTING.get(), is.setting());
        player.displayClientMessage(Component.translatable("gui.reikocars.blower_bench.fitted", part.displayName(), is.gap(), is.even().displayName()), true);
        if (is.even() == RotorCut.Even.DEAD && is.gap() <= SNUG) {
            CarAdvancements.award(player, "snug_rotors");
        }
    }
}
