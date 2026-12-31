package com.reiko.cars.custom;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * A blueprint of a custom car or trailer, or a blank one. A blank one used on a car draws it; used anywhere else, it takes a friend's code. A
 * drawn one shows the car and its shopping list, and used on a car, what that still needs.
 */
public final class BlueprintItem extends Item {
    /** Opens a blueprint's screen for the one in this hand, about this car or trailer or none: set on the client. */
    public interface Opener {
        void open(InteractionHand hand, @Nullable Workpiece car);
    }

    public static Opener openScreen = (hand, car) -> {
    };

    public BlueprintItem(Properties properties) {
        super(properties);
    }

    /** What's drawn on {@code stack}, or null if it's blank, or something else. */
    @Nullable
    public static Blueprint of(ItemStack stack) {
        return stack.get(ModDataComponents.BLUEPRINT.get());
    }

    /** Whether {@code stack} is blueprints with nothing on them. */
    public static boolean isBlank(ItemStack stack) {
        return stack.getItem() instanceof BlueprintItem && of(stack) == null;
    }

    public static ItemStack stack(Blueprint blueprint) {
        ItemStack stack = new ItemStack(ModItems.BLUEPRINT.get());
        stack.set(ModDataComponents.BLUEPRINT.get(), blueprint);
        return stack;
    }

    /** The first drawn one {@code player} has, in hand or in a pocket, or null. */
    @Nullable
    public static Blueprint carriedBy(Player player) {
        Blueprint held = of(player.getMainHandItem());
        if (held == null) {
            held = of(player.getOffhandItem());
        }
        for (int i = 0; held == null && i < player.getInventory().items.size(); i++) {
            held = of(player.getInventory().items.get(i));
        }
        return held;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            openScreen.open(hand, null);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** Used on a custom car or trailer: draws it on a blank one, or holds a drawn one up to it. */
    static InteractionResult useOn(Workpiece on, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = player.level().isClientSide;
        if (of(held) != null) {
            if (client) {
                openScreen.open(hand, on);
            }
        } else if (!client) {
            Component no = on instanceof CustomCar car && !car.canManage(player) ? Component.translatable("car.reikocars.not_yours", car.ownerName())
                    : on instanceof CustomTrailer trailer && !trailer.canManage(player) ? Component.translatable("trailer.reikocars.not_yours", trailer.ownerName())
                    : on.build().isEmpty() ? Component.translatable("blueprint.reikocars.bare") : null;
            if (no != null) {
                player.displayClientMessage(no, true);
            } else {
                String by = player.getGameProfile().getName();
                Blueprint blueprint = on instanceof CustomTrailer trailer ? Blueprint.of(trailer, by) : Blueprint.of((CustomCar) on, by);
                swap(player, hand, blueprint);
                if (blueprint.isTrailer() && player instanceof ServerPlayer drafter) {
                    CarAdvancements.award(drafter, "trailer_blueprint");
                }
                player.displayClientMessage(Component.translatable("blueprint.reikocars.drawn", blueprint.title(), blueprint.build().size()), true);
            }
        }
        return InteractionResult.sidedSuccess(client);
    }

    /** Uses up one of the blank ones in {@code hand} for one with {@code blueprint} on it. */
    private static void swap(Player player, InteractionHand hand, Blueprint blueprint) {
        ItemStack held = player.getItemInHand(hand);
        ItemStack drawn = stack(blueprint);
        held.consume(1, player);
        if (held.isEmpty()) {
            player.setItemInHand(hand, drawn);
        } else {
            player.getInventory().placeItemBackInInventory(drawn);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.8F, 1.0F);
        if (player instanceof ServerPlayer drafter) {
            CarAdvancements.award(drafter, "blueprint");
        }
    }

    /** Draws what a friend's {@code code} says on the blank one in {@code hand}. */
    public static boolean draw(ServerPlayer player, InteractionHand hand, String code) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof BlueprintItem) || of(held) != null) {
            return false;
        }
        Blueprint.Reading reading = Blueprint.read(code);
        if (reading.blueprint() == null) {
            player.displayClientMessage(reading.problem(), true);
            return false;
        }
        swap(player, hand, reading.blueprint());
        player.displayClientMessage(Component.translatable("blueprint.reikocars.drawn", reading.blueprint().title(), reading.blueprint().build().size()), true);
        return true;
    }

    /** Draws what {@code player}'s planned on a blank one they have on them; or over the one in {@code over}, if it's that they've been changing. */
    public static boolean plan(ServerPlayer player, @Nullable InteractionHand over, String code) {
        Blueprint blueprint = Blueprint.read(code).blueprint();
        if (blueprint == null) {
            return false;
        }
        if (over != null) {
            ItemStack held = player.getItemInHand(over);
            if (of(held) == null) {
                return false;
            }
            held.set(ModDataComponents.BLUEPRINT.get(), blueprint);
        } else {
            ItemStack blank = java.util.stream.Stream.concat(java.util.stream.Stream.of(player.getMainHandItem(), player.getOffhandItem()), player.getInventory().items.stream())
                    .filter(BlueprintItem::isBlank).findFirst().orElse(ItemStack.EMPTY);
            if (blank.isEmpty() && !player.hasInfiniteMaterials()) {
                return false;
            }
            blank.consume(1, player);
            player.getInventory().placeItemBackInInventory(stack(blueprint));
            CarAdvancements.award(player, "blueprint");
        }
        CarAdvancements.award(player, "planned");
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    /** Writes another name on the one in {@code hand}. */
    public static boolean rename(ServerPlayer player, InteractionHand hand, String name) {
        ItemStack held = player.getItemInHand(hand);
        Blueprint blueprint = of(held);
        if (blueprint == null) {
            return false;
        }
        held.set(ModDataComponents.BLUEPRINT.get(), blueprint.named(name));
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        Blueprint blueprint = of(stack);
        return blueprint == null ? super.getName(stack) : Component.translatable("item.reikocars.blueprint.of", blueprint.title());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Blueprint blueprint = of(stack);
        if (blueprint == null) {
            tooltip.add(Component.translatable("item.reikocars.blueprint.draw").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("item.reikocars.blueprint.paste").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (!blueprint.author().isEmpty()) {
            tooltip.add(Component.translatable("item.reikocars.blueprint.by", blueprint.author()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("item.reikocars.blueprint.parts", blueprint.frameName(),
                blueprint.build().size()).withStyle(ChatFormatting.GRAY));
        tooltip.addAll(blueprint.work());
        blueprint.lines().forEach(line -> tooltip.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
        tooltip.add(Component.translatable("item.reikocars.blueprint.look").withStyle(ChatFormatting.DARK_GRAY));
    }
}
