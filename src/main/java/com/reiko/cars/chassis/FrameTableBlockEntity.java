package com.reiko.cars.chassis;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCarItem;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A Frame Table, with the design that's on it: that stays there for whoever comes back to it. */
public final class FrameTableBlockEntity extends BlockEntity {
    /** What's on a new one: something ordinary to start from. */
    private static final int[] AS_THEY_COME = new int[FrameDesign.Size.values().length];

    private FrameDesign design = fresh();
    @Nullable
    private Build shown;
    @Nullable
    private UUID user;

    public FrameTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FRAME_TABLE.get(), pos, state);
    }

    public static FrameDesign fresh() {
        return FrameTemplate.LADDER.on(FrameDesign.of("", FrameDesign.Metal.STEEL, FrameDesign.BARE, CarType.MIDSIZE_FRAME, CarType.MIDSIZE_FRAME, CarType.MIDSIZE_FRAME, false, AS_THEY_COME, List.of(), List.of()));
    }

    public FrameDesign design() {
        return design;
    }

    /** What's drawn up on it as it'd be finished, for the model of it that stands there. */
    public Build shown() {
        if (shown == null || !design.equals(shown.work().form().design())) {
            shown = Build.EMPTY.withWork(Metalwork.of(design, true));
        }
        return shown;
    }

    /** What {@code stack} has a design of on it: a bare frame of somebody's own, or a blueprint of a car on one. */
    @Nullable
    public static FrameDesign of(ItemStack stack) {
        if (stack.getItem() instanceof BlueprintItem) {
            Blueprint blueprint = BlueprintItem.of(stack);
            return blueprint == null ? null : blueprint.build().work().form().design();
        }
        return isBareFrame(stack) ? CustomCarItem.build(stack).work().form().design() : null;
    }

    private static boolean isBareFrame(ItemStack stack) {
        if (!(stack.getItem() instanceof CustomCarItem)) {
            return false;
        }
        Build build = CustomCarItem.build(stack);
        return build.isEmpty() && build.work().form().design() != null && build.work().form().isUncut();
    }

    /** Goes on from what's on {@code held}, {@code found}. A frame's taken apart for that: a tacked one's as good as new tubes, but not all of a welded one is. */
    public void takeUp(ServerPlayer player, ItemStack held, FrameDesign found) {
        if (isBareFrame(held)) {
            Metalwork work = CustomCarItem.build(held).work();
            int all = FrameKind.of(found).test().tubing;
            int back = work.tacked() == work.joints().chars().filter(each -> each != 'a').count() ? all : all * 3 / 4;
            held.shrink(1);
            if (back > 0) {
                player.getInventory().placeItemBackInInventory(new ItemStack(tube(found.metal), back));
            }
            sound(SoundEvents.CHAIN_BREAK, 1.0F, 0.7F);
        }
        set(found);
    }

    public static Item tube(FrameDesign.Metal metal) {
        return ModItems.TUBES.get(metal).get();
    }

    void set(FrameDesign design) {
        if (!design.equals(this.design)) {
            this.design = design;
            changed();
        }
    }

    // ---- who's at it ----

    @Nullable
    private ServerPlayer user() {
        ServerPlayer player = user == null || level == null || level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(user);
        return player != null && player.containerMenu instanceof FrameTableMenu menu && menu.isAt(this) ? player : null;
    }

    /** Why {@code player} has to wait, or null: somebody else is at it. */
    @Nullable
    public Component busy(Player player) {
        ServerPlayer other = user();
        return other == null || other == player ? null : Component.translatable("gui.reikocars.machine.busy", other.getDisplayName());
    }

    void arrive(ServerPlayer player) {
        user = player.getUUID();
    }

    void leave(ServerPlayer player) {
        if (player.getUUID().equals(user)) {
            user = null;
        }
    }

    // ---- cutting it ----

    /** The frame of {@code design}, its tubes cut, notched and tacked together: every joint's still to be welded, unless it's {@code welded}. */
    public static ItemStack frame(FrameDesign design, boolean welded) {
        ItemStack stack = new ItemStack(ModItems.car(design.type()));
        stack.set(ModDataComponents.BUILD.get(), Build.EMPTY.withWork(Metalwork.of(design, welded)));
        return stack;
    }

    /** The same for a trailer's. */
    public static ItemStack frame(TrailerDesign design, boolean welded) {
        ItemStack stack = new ItemStack(ModItems.trailer(design.type()));
        stack.set(ModDataComponents.BUILD.get(), Build.EMPTY.withWork(Metalwork.of(design, welded)));
        return stack;
    }

    /** Cuts the tubes for what's on it, out of what {@code player}'s carrying, and tacks them together. */
    public boolean cut(ServerPlayer player) {
        FrameTest test = FrameKind.of(design).test();
        if (!test.isSound()) {
            return false;
        }
        Item tube = tube(design.metal);
        if (!player.hasInfiniteMaterials()) {
            if (player.getInventory().countItem(tube) < test.tubing) {
                return false;
            }
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(tube), test.tubing, player.inventoryMenu.getCraftSlots());
        }
        ItemStack frame = frame(design, false);
        frame.onCraftedBy(player.level(), player, 1);
        player.getInventory().placeItemBackInInventory(frame);
        CarAdvancements.award(player, "frame_drawn");
        sound(ModSounds.GRIND.get(), 0.7F, 1.0F);
        if (level instanceof ServerLevel server) {
            Vec3 at = Vec3.atBottomCenterOf(worldPosition).add(0.0, 0.95, 0.0);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 24, 0.25, 0.05, 0.25, 0.25);
        }
        return true;
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        if (level != null) {
            level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, pitch);
        }
    }

    // ---- saving, and telling clients ----

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Design", design.code());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        FrameDesign saved = FrameDesign.of(tag.getString("Design"));
        design = saved == null ? fresh() : saved;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
