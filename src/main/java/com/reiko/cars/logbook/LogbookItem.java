package com.reiko.cars.logbook;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.network.CollectionPayload;
import com.reiko.cars.network.LogbookPayload;
import com.reiko.cars.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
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
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The book for reading what's written down about cars: right-click one with it for its {@link Logbook}, or the air for a list of all your
 * own, wherever they are. One book does for every car: it's the cars that remember.
 */
public final class LogbookItem extends Item {
    /** Set by the client, as there's no opening screens from here. */
    public static Consumer<LogbookPayload> openBook = payload -> {
    };
    public static Consumer<CollectionPayload> openList = payload -> {
    };

    public LogbookItem(Properties properties) {
        super(properties);
    }

    /** Whether {@code player} can look in {@code car}'s glove box: it's theirs, or it isn't locked, or it's for sale. */
    public static boolean canRead(CarEntity car, Player player) {
        return car.isForSale() || car.canBeUsedBy(player) || car.canManage(player);
    }

    /** {@code player}'s right-clicked {@code car} with one. */
    public static InteractionResult useOn(CarEntity car, Player player) {
        if (player instanceof ServerPlayer reader) {
            if (!canRead(car, player)) {
                player.displayClientMessage(Component.translatable("logbook.reikocars.locked"), true);
            } else {
                show(reader, car);
            }
        }
        return InteractionResult.sidedSuccess(car.level().isClientSide);
    }

    /** Opens {@code car}'s logbook for {@code reader}, whether or not they ought to see it. */
    public static void show(ServerPlayer reader, CarEntity car) {
        car.log().look(); // (up to the minute)
        CarRegister.note(car);
        reader.level().playSound(null, reader.getX(), reader.getY(), reader.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.0F);
        PacketDistributor.sendToPlayer(reader, new LogbookPayload(car.getId(), CarRegister.Entry.of(car), car.owner() != null && car.canManage(reader), car.log().book()));
        com.reiko.cars.advancement.CarAdvancements.award(reader, "logbook");
    }

    /** Opens the list of all {@code reader}'s cars. */
    public static void showAll(ServerPlayer reader) {
        List<CollectionPayload.Row> rows = new ArrayList<>();
        for (CarRegister.Entry entry : CarRegister.get(reader.server).collection(reader)) {
            if (rows.size() < CollectionPayload.MOST) {
                rows.add(CollectionPayload.Row.of(entry));
            }
        }
        reader.level().playSound(null, reader.getX(), reader.getY(), reader.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 0.9F);
        PacketDistributor.sendToPlayer(reader, new CollectionPayload(Optional.empty(), "", true, false, rows));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer reader) {
            showAll(reader);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.reikocars.logbook.hint").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.reikocars.logbook.hint2").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** What a picked-up car has written in its logbook, in a line. */
    public static void addTo(List<Component> tooltip, ItemStack car) {
        Logbook book = car.get(ModDataComponents.LOGBOOK.get());
        if (book != null && !book.isBlank()) {
            tooltip.add(Component.translatable(book.owners().size() == 1 ? "item.reikocars.car.logbook.one" : "item.reikocars.car.logbook", miles(book.blocks()), book.owners().size())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    /** {@code blocks} in miles: "12.4", or "1,204" when it's a good many. */
    public static String miles(double blocks) {
        double miles = blocks / CarLog.MILE;
        return String.format(Locale.ROOT, miles < 1_000.0 ? "%.1f" : "%,.0f", Math.floor(miles * 10.0) / 10.0);
    }
}
