package com.reiko.cars.gears;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/** Cutting gears on a Gear Cutter: how many teeth, out of an iron ingot's worth of new steel. */
public final class GearCutting {
    private GearCutting() {
    }

    /** The teeth the gear in {@code stack} was cut to, or 0 for one that's as it came. */
    public static int teeth(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SETTING.get(), 0);
    }

    /** Why {@code player} can't cut what they're holding to {@code teeth}, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, int teeth) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (part == null || !Teeth.isGear(part)) {
            return Component.translatable("gui.reikocars.gear_cutter.needs");
        }
        if (teeth < Teeth.fewest(part) || teeth > Teeth.most(part) || teeth == teeth(held)) {
            return Component.translatable("gui.reikocars.gear_cutter.same");
        }
        return player.hasInfiniteMaterials() || player.getInventory().contains(stack -> stack.is(Tags.Items.INGOTS_IRON)) ? null : Component.translatable("gui.reikocars.gear_cutter.no_iron");
    }

    /** Cuts one of the gears in {@code player}'s hand, on the cutter at {@code pos}. */
    public static void cut(ServerPlayer player, BlockPos pos, int teeth) {
        Level level = player.level();
        if (!level.isLoaded(pos) || !level.getBlockState(pos).is(ModBlocks.GEAR_CUTTER.get()) || !player.canInteractWithBlock(pos, 4.0)) {
            return;
        }
        Component no = mayNot(player, teeth);
        if (no != null) {
            player.displayClientMessage(no, true);
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(Tags.Items.INGOTS_IRON), 1, player.inventoryMenu.getCraftSlots());
        }
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        ItemStack cut = held.split(1);
        cut.set(ModDataComponents.SETTING.get(), teeth);
        if (held.isEmpty()) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, cut);
        } else {
            player.getInventory().placeItemBackInInventory(cut); // (which leaves nothing in it)
        }
        level.playSound(null, pos, ModSounds.GEAR_CUT.get(), SoundSource.BLOCKS, 0.7F, 0.96F + level.random.nextFloat() * 0.08F);
        player.displayClientMessage(Component.translatable("gui.reikocars.gear_cutter.done", part.displayName(), Teeth.text(Teeth.ratio(part, teeth))), true);
        CarAdvancements.award(player, part.kind() == PartKind.RING_PINION ? "own_final" : "own_ratio");
    }
}
