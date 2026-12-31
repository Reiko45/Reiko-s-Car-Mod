package com.reiko.cars.nitrous;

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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/** Work on a Nitrous Bench: rolling bottles to size and pumping them up to see if they hold ({@link ProofTest}), drilling jets, making up lines, and setting a controller. */
public final class NitrousBenching {
    private NitrousBenching() {
    }

    /** What's been done to what's in {@code stack}. */
    public static int setting(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SETTING.get(), 0);
    }

    /** Whether there's anything to be done to {@code part} here. */
    public static boolean takes(@Nullable CustomPart part) {
        return part != null && NitrousText.isMeasured(part) && (part.kind() != PartKind.NITROUS_CONTROLLER || part.stat("window") > 0.0F);
    }

    /** What it's made of, and so what it takes to make another; or null if it's only a matter of pressing buttons. */
    @Nullable
    public static Item metal(CustomPart part) {
        return part.kind() == PartKind.NITROUS_CONTROLLER ? null : part.is("nosbottle_carbon") ? Items.STRING : part.is("nosline_nylon") ? Items.SLIME_BALL
                : part.kind() == PartKind.STAGE_JETS && !part.is("nosjets_flared") ? Items.COPPER_INGOT : Items.IRON_INGOT;
    }

    /** How much of that it takes. */
    public static int costs(CustomPart part, int setting) {
        return metal(part) == null ? 0 : part.isOwnBottle() ? BottleShape.of(setting).ingots() : 1;
    }

    /** What's the same about two settings, as far as making it goes: how well a bottle's been tested doesn't come into it. */
    private static int cut(CustomPart part, int setting) {
        return part.isOwnBottle() && BottleShape.isSet(setting) ? BottleShape.of(setting).tested(BottleShape.Tested.FACTORY).setting() : setting;
    }

    /** Whether {@code setting} is anything {@code part} could be made to. */
    private static boolean makes(CustomPart part, int setting) {
        return part.isOwnBottle() ? BottleShape.isSet(setting) && setting == BottleShape.of(setting).setting()
                : part.kind() == PartKind.STAGE_JETS ? StageJets.isSet(setting) && setting == StageJets.of(setting).setting()
                : part.kind() == PartKind.NITROUS_LINES ? setting > 0 && setting <= LineSize.count()
                : ShotPlan.isSet(setting) && setting == ShotPlan.of(part, setting).setting();
    }

    /** Whether what's in {@code stack} has been made to just what {@code setting} says. */
    public static boolean is(ItemStack stack, int setting) {
        CustomPart part = CustomPartItem.of(stack);
        return takes(part) && makes(part, setting) && cut(part, setting(stack)) == cut(part, setting);
    }

    /** What makes this bottle, rolled by {@code player}, a little quicker or slower to pump up than the next. */
    public static long seed(Player player, CustomPart part, int setting) {
        return player.getUUID().getLeastSignificantBits() ^ part.id().hashCode() * 0x5DEECE66DL ^ cut(part, setting) * 0x2545F4914F6CDD1DL;
    }

    /** Why {@code player} can't make what they're holding like that, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, int setting) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!takes(part)) {
            return Component.translatable("gui.reikocars.nitrous_bench.needs");
        }
        if (part.isOwnBottle() && !CustomPartItem.fitted(held, 0).inside().isEmpty()) {
            return Component.translatable("gui.reikocars.nitrous_bench.not_empty");
        }
        if (!makes(part, setting) || cut(part, setting) == cut(part, setting(held))) {
            return Component.translatable("gui.reikocars.nitrous_bench.same");
        }
        Item metal = metal(part);
        return metal == null || player.hasInfiniteMaterials() || player.getInventory().countItem(metal) >= costs(part, setting) ? null
                : Component.translatable("gui.reikocars.nitrous_bench.no_metal", costs(part, setting), metal.getDescription());
    }

    private static boolean isAt(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.level().getBlockState(pos).is(ModBlocks.NITROUS_BENCH.get()) && player.canInteractWithBlock(pos, 4.0);
    }

    /** Makes one of what's in {@code player}'s hand like {@code setting} says, on the bench at {@code pos}. Bottles want testing after. */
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
        Item metal = metal(part);
        if (metal != null && !player.hasInfiniteMaterials()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(metal), costs(part, setting), player.inventoryMenu.getCraftSlots());
        }
        ItemStack made = held.split(1);
        ItemStack rest = held.copy();
        made.set(ModDataComponents.SETTING.get(), part.isOwnBottle() ? BottleShape.of(setting).tested(BottleShape.Tested.NEVER).setting() : setting);
        player.setItemInHand(InteractionHand.MAIN_HAND, made); // (it's the one that's wanted next)
        if (!rest.isEmpty()) {
            player.getInventory().placeItemBackInInventory(rest);
        }
        player.level().playSound(null, pos, (part.isOwnBottle() ? ModSounds.NITROUS_BENCH_ROLL : metal == null ? ModSounds.FUEL_BENCH_SCREW : ModSounds.FUEL_BENCH_BORE).get(), SoundSource.BLOCKS, 0.7F,
                0.96F + player.getRandom().nextFloat() * 0.08F);
        player.displayClientMessage(Component.translatable(metal == null ? "gui.reikocars.nitrous_bench.is_set" : "gui.reikocars.nitrous_bench.done", part.displayName()), true);
    }

    /** Has done with pumping up the bottle in {@code player}'s hand, after all these {@code goes} on the pump. */
    public static void test(ServerPlayer player, BlockPos pos, List<Integer> goes) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!isAt(player, pos) || part == null || !part.isOwnBottle() || !BottleShape.isSet(setting(held)) || held.getCount() != 1 || goes.isEmpty() || goes.size() > ProofTest.MOST
                || goes.stream().anyMatch(go -> go < 1 || go > ProofTest.LONGEST)) {
            return;
        }
        BottleShape shape = BottleShape.of(setting(held));
        BottleShape.Tested is = ProofTest.judge(ProofTest.after(seed(player, part, setting(held)), shape.tested(BottleShape.Tested.FACTORY).pounds(), goes));
        if (is.ordinal() <= shape.tested().ordinal()) { // (it's known to be better than that already, or it said nothing)
            return;
        }
        held.set(ModDataComponents.SETTING.get(), shape.tested(is).setting());
        player.displayClientMessage(Component.translatable("gui.reikocars.nitrous_bench.is_now", part.displayName(), is.displayName()), true);
        if (is == BottleShape.Tested.FINE) {
            CarAdvancements.award(player, "proof_tested");
        }
    }
}
