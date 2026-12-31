package com.reiko.cars.fuel;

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

/**
 * Work on a Fuel Bench: boring, cutting and bending what goes in a fuel system to a size; matching a set of injectors ({@link Matcher}); and cutting a tank out of
 * sheet, and finding what's been missed in its welds ({@link Welder}).
 */
public final class FuelBenching {
    private FuelBenching() {
    }

    /** What's been done to what's in {@code stack}: see {@link FuelSizes#setting} and {@link TankShape#setting}. */
    public static int setting(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SETTING.get(), 0);
    }

    /** Whether there's anything to be done to {@code part} here. */
    public static boolean takes(@Nullable CustomPart part) {
        return part != null && (part.isOwnTank() || FuelSizes.of(part) != null);
    }

    /** What it's made of, and so what it takes to make another; or null if it's only a matter of turning a screw. */
    @Nullable
    public static Item metal(CustomPart part) {
        return part.kind() == PartKind.REGULATOR ? null
                : part.is("fuelline_rubber") || part.is("fuelline_nylon") || part.is("fueltank_plastic") ? Items.SLIME_BALL
                : part.kind() == PartKind.INJECTORS ? Items.COPPER_INGOT : Items.IRON_INGOT;
    }

    /** How much of that it takes. */
    public static int costs(CustomPart part, int setting) {
        return metal(part) == null ? 0 : part.isOwnTank() ? TankShape.of(part, setting).sheets(part) : 1;
    }

    /** What's the same about two settings, as far as cutting goes: how well it's matched or welded doesn't come into it. */
    private static int cut(CustomPart part, int setting) {
        return part.isOwnTank() ? TankShape.isSet(setting) ? TankShape.of(part, setting).welded(TankShape.Weld.FACTORY).setting() : 0 : part.kind() == PartKind.INJECTORS ? setting & 31 : setting;
    }

    /** Whether what's in {@code stack} has been made to just what {@code setting} says. */
    public static boolean is(ItemStack stack, int setting) {
        CustomPart part = CustomPartItem.of(stack);
        return takes(part) && cut(part, setting) != 0 && cut(part, setting(stack)) == cut(part, setting);
    }

    /** What nobody else's hands would leave in just the same place: which tube comes up short, and where the welds have been missed. */
    public static long seed(Player player, CustomPart part, int setting) {
        return player.getUUID().getLeastSignificantBits() ^ part.id().hashCode() * 0x5DEECE66DL ^ cut(part, setting) * 0x2545F4914F6CDD1DL;
    }

    /** The holes in the tank {@code player} has just cut like that. */
    public static List<Welder.Hole> holes(Player player, CustomPart tank, int setting) {
        TankShape shape = TankShape.of(tank, setting);
        return Welder.holes(seed(player, tank, setting), shape.baffles(), tall(tank, setting));
    }

    /** How deep it is, as a share of how wide. */
    public static double tall(CustomPart tank, int setting) {
        TankShape shape = TankShape.of(tank, setting);
        return shape.cm(tank, 2) / (double) shape.cm(tank, 0);
    }

    /** Why {@code player} can't make what they're holding like that, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, int setting) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!takes(part)) {
            return Component.translatable("gui.reikocars.fuel_bench.needs");
        }
        int cut = cut(part, setting);
        if (cut <= 0 || !part.isOwnTank() && cut > FuelSizes.of(part).count() || cut == cut(part, setting(held))) {
            return Component.translatable("gui.reikocars.fuel_bench.same");
        }
        Item metal = metal(part);
        return metal == null || player.hasInfiniteMaterials() || player.getInventory().countItem(metal) >= costs(part, setting) ? null
                : Component.translatable("gui.reikocars.fuel_bench.no_metal", costs(part, setting), metal.getDescription());
    }

    private static boolean isAt(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.level().getBlockState(pos).is(ModBlocks.FUEL_BENCH.get()) && player.canInteractWithBlock(pos, 4.0);
    }

    /** Makes one of what's in {@code player}'s hand like {@code setting} says, on the bench at {@code pos}. Injectors want matching after, and tanks want dunking. */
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
        FuelSizes sizes = FuelSizes.of(part);
        Item metal = metal(part);
        if (metal != null && !player.hasInfiniteMaterials()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(metal), costs(part, setting), player.inventoryMenu.getCraftSlots());
        }
        ItemStack made = held.split(1);
        ItemStack rest = held.copy();
        int cut = cut(part, setting);
        made.set(ModDataComponents.SETTING.get(), part.isOwnTank() ? TankShape.of(part, cut).welded(TankShape.Weld.LEAKS).setting()
                : sizes == FuelSizes.INJECTOR ? FuelSizes.setting(cut, FuelSizes.Matched.ROUGH) : cut);
        player.setItemInHand(InteractionHand.MAIN_HAND, made); // (it's the one that's wanted next)
        if (!rest.isEmpty()) {
            player.getInventory().placeItemBackInInventory(rest);
        }
        player.level().playSound(null, pos, (part.isOwnTank() ? ModSounds.FUEL_BENCH_WELD : sizes == FuelSizes.PRESSURE ? ModSounds.FUEL_BENCH_SCREW : ModSounds.FUEL_BENCH_BORE).get(), SoundSource.BLOCKS, 0.7F,
                0.96F + player.getRandom().nextFloat() * 0.08F);
        player.displayClientMessage(Component.translatable("gui.reikocars.fuel_bench.done", part.displayName(), part.isOwnTank() ? TankShape.of(part, cut).text(part) : sizes.text(sizes.at(cut))), true);
        CarAdvancements.award(player, "made_to_measure");
    }

    /** Has done with matching the injectors in {@code player}'s hand, after all these {@code turns} on them. */
    public static void match(ServerPlayer player, BlockPos pos, List<Integer> turns) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!isAt(player, pos) || part == null || part.kind() != PartKind.INJECTORS || (setting(held) & 31) == 0 || held.getCount() != 1 || turns.isEmpty() || turns.size() > Matcher.MOST) {
            return;
        }
        int step = setting(held) & 31;
        FuelSizes.Matched had = FuelSizes.Matched.values()[setting(held) >> 5 & 3];
        FuelSizes.Matched is = Matcher.judge(Matcher.apart(Matcher.after(seed(player, part, step), turns)));
        // (Whoever's made a worse job of it starts again from where they were the last time.)
        if (had == FuelSizes.Matched.ROUGH || is.ordinal() > had.ordinal()) {
            held.set(ModDataComponents.SETTING.get(), FuelSizes.setting(step, is));
            had = is;
        }
        player.displayClientMessage(Component.translatable("gui.reikocars.fuel_bench.is_now", part.displayName(), had.displayName()), true);
        if (is == FuelSizes.Matched.DEAD) {
            CarAdvancements.award(player, "dead_even");
        }
    }

    /** Has done with the tank in {@code player}'s hand, after {@code dabs} with the torch where it was bubbling. */
    public static void weld(ServerPlayer player, BlockPos pos, List<Integer> dabs) {
        ItemStack held = player.getMainHandItem();
        CustomPart part = CustomPartItem.of(held);
        if (!isAt(player, pos) || part == null || !part.isOwnTank() || !TankShape.isSet(setting(held)) || held.getCount() != 1 || dabs.isEmpty() || dabs.size() > Welder.MOST) {
            return;
        }
        TankShape shape = TankShape.of(part, setting(held));
        if (shape.welded() != TankShape.Weld.LEAKS) {
            return;
        }
        TankShape.Weld is = Welder.judge(holes(player, part, setting(held)), dabs, tall(part, setting(held)));
        held.set(ModDataComponents.SETTING.get(), shape.welded(is).setting());
        player.displayClientMessage(Component.translatable("gui.reikocars.fuel_bench.is_now", part.displayName(), is.displayName()), true);
        if (is == TankShape.Weld.FINE) {
            CarAdvancements.award(player, "not_a_drop");
        }
    }
}
