package com.reiko.cars.stripe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.wrap.WrapItem;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * A long soft brush that paints fine lines on a car, by hand: hold the use key on its bodywork and pull. Used in the air, it's dipped in
 * another color.
 */
public final class StripingBrushItem extends Item {
    /** How far off a car a player can be to paint on it, in blocks. */
    public static final double REACH = 8.0;
    /** How many lines it takes to be known for it. */
    private static final int STEADY = 60;

    /** How one's set: what's on it, how wide a line it's held for, whether it's done on both sides at once; or whether there's a rag round its handle. */
    public record Dip(int color, Line.Sort sort, int width, boolean mirrored, boolean rag) {
        public static final Dip NEW = new Dip(0xF4EEE0, Line.Sort.ENAMEL, 10, true, false);
        public static final Codec<Dip> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("color").forGetter(Dip::color),
                Codec.INT.optionalFieldOf("sort", 0).forGetter(dip -> dip.sort.ordinal()),
                Codec.INT.fieldOf("width").forGetter(Dip::width),
                Codec.BOOL.optionalFieldOf("mirrored", false).forGetter(Dip::mirrored),
                Codec.BOOL.optionalFieldOf("rag", false).forGetter(Dip::rag)).apply(instance, Dip::of));
        public static final StreamCodec<ByteBuf, Dip> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, Dip::color, ByteBufCodecs.VAR_INT, dip -> dip.sort.ordinal(),
                ByteBufCodecs.VAR_INT, Dip::width, ByteBufCodecs.BOOL, Dip::mirrored, ByteBufCodecs.BOOL, Dip::rag, Dip::of);

        public Dip {
            color &= 0xFFFFFF;
            width = Mth.clamp(width, Line.THINNEST, Line.WIDEST);
        }

        private static Dip of(int color, int sort, int width, boolean mirrored, boolean rag) {
            return new Dip(color, Line.Sort.ALL.get(Math.floorMod(sort, Line.Sort.ALL.size())), width, mirrored, rag);
        }

        public Dip withWidth(int width) {
            return new Dip(color, sort, width, mirrored, rag);
        }
    }

    /** What the game's client does with one: set there. */
    public interface Hands {
        /** Opens the paint box for the one in {@code hand}. */
        void dip(InteractionHand hand);
    }

    public static Hands hands = hand -> {
    };

    public StripingBrushItem(Properties properties) {
        super(properties);
    }

    public static Dip dip(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STRIPING.get(), Dip.NEW);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            hands.dip(hand);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** (It's the client that knows what it's pointed at, and what's been painted: see {@link #paint}. A press on the car itself does nothing more.) */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    /** Why {@code player} can't paint on {@code car}; or null if they can. */
    @Nullable
    public static Component refusal(Player player, CarEntity car) {
        return !WrapItem.takes(car.carType()) ? Component.translatable("stripe.reikocars.machine")
                : !car.canManage(player) ? Component.translatable("car.reikocars.not_yours", car.ownerName()) : null;
    }

    private static boolean can(ServerPlayer player, CarEntity car, ItemStack held) {
        if (!(held.getItem() instanceof StripingBrushItem) || car.isRemoved() || player.distanceToSqr(car) > REACH * REACH * 2.0) {
            return false;
        }
        Component no = refusal(player, car);
        if (no != null) {
            player.displayClientMessage(no, true);
        }
        return no == null;
    }

    /** From a client: one pull of the brush in {@code hand}, seen from however many sides it went over. */
    public static boolean paint(ServerPlayer player, CarEntity car, InteractionHand hand, List<Line> lines) {
        ItemStack held = player.getItemInHand(hand);
        if (lines.isEmpty() || !can(player, car, held)) {
            return false;
        }
        if (!car.stripes().hasRoomFor(lines)) {
            player.displayClientMessage(Component.translatable("stripe.reikocars.full"), true);
            return false;
        }
        // (It's painted with what the brush has on it, whatever the client says.)
        Dip dip = dip(held);
        List<Line> own = new java.util.ArrayList<>();
        for (Line line : lines) {
            own.add(new Line(line.view, dip.color, dip.sort, line.width, dip.mirrored, !own.isEmpty(), line.points()));
        }
        car.setStripes(car.stripes().with(own));
        held.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        CarAdvancements.award(player, "pinstripes");
        if (car.stripes().pulls() >= STEADY) {
            CarAdvancements.award(player, "steady_hand");
        }
        return true;
    }

    /** From a client: where the rag's been rubbed. */
    public static boolean wipe(ServerPlayer player, CarEntity car, InteractionHand hand, Line rag) {
        if (!can(player, car, player.getItemInHand(hand))) {
            return false;
        }
        Stripes left = car.stripes().wiped(rag);
        if (left == car.stripes()) {
            return false;
        }
        car.setStripes(left);
        car.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.5F, 1.3F);
        return true;
    }

    /** From a client: takes the last pull of the brush off again; or with {@code all}, every one. */
    public static boolean takeOff(ServerPlayer player, CarEntity car, InteractionHand hand, boolean all) {
        if (!can(player, car, player.getItemInHand(hand)) || car.stripes().isNone()) {
            return false;
        }
        car.setStripes(all ? Stripes.NONE : car.stripes().withoutLast());
        car.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.6F, 1.1F);
        return true;
    }

    /** From a client: puts a design somebody's sent them on, over what's there. */
    public static boolean copy(ServerPlayer player, CarEntity car, InteractionHand hand, Stripes stripes) {
        ItemStack held = player.getItemInHand(hand);
        if (stripes.isNone() || !can(player, car, held)) {
            return false;
        }
        if (!car.stripes().hasRoomFor(stripes.lines)) {
            player.displayClientMessage(Component.translatable("stripe.reikocars.full"), true);
            return false;
        }
        car.setStripes(car.stripes().with(stripes.lines));
        held.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        car.level().playSound(null, car.getX(), car.getY() + 0.6, car.getZ(), SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    /** Dips the one in {@code hand} in something else. */
    public static void dip(ServerPlayer player, InteractionHand hand, Dip dip) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof StripingBrushItem && !dip.equals(dip(held))) {
            held.set(ModDataComponents.STRIPING.get(), dip);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Dip dip = dip(stack);
        tooltip.add(Component.literal("\u25A0 ").withColor(dip.color).append(Component.translatable("stripe.reikocars.sort." + dip.sort.id()).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.translatable("item.reikocars.striping_brush.paint").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.reikocars.striping_brush.dip").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}
