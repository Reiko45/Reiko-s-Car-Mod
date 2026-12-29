package com.reiko.cars.wheels;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** What a Tire Machine and a Wheel Balancer have in common: something's on them, and somebody may be holding use on them. */
public abstract class WheelStandBlockEntity extends BlockEntity {
    /** How long after the last time it was used somebody's still holding on, in ticks: held down, the use key comes every four. */
    private static final int HOLD = 7;
    /** How long before what they did last stops being one with what they do now. */
    private static final int AGAIN = 12;

    private long heldAt = -100L;
    /** Whether they've let go since it was last ready for something else: so one long press doesn't run on into the next job. */
    private boolean fresh = true;
    @Nullable
    protected Player holder;

    protected WheelStandBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** {@code player} uses it with {@code held}, {@code side} blocks right of its middle, seen from the front. On the server. */
    public final void use(Player player, ItemStack held, double side) {
        long now = now();
        if (holder != player && now - heldAt <= AGAIN && holder != null) {
            say(player, Component.translatable("gui.reikocars.machine.busy", holder.getDisplayName()));
            return;
        }
        boolean again = now - heldAt <= AGAIN;
        if (!again) {
            fresh = true;
        }
        heldAt = now;
        holder = player;
        used(player, held, side, again);
    }

    /** The same: {@code again} if they've been at it, and it's the key being held down. */
    protected abstract void used(Player player, ItemStack held, double side, boolean again);

    /** Everything that's on it, taken off. */
    public abstract List<ItemStack> takeAll();

    /** Whether somebody's holding use on it, for the job that's under way. */
    protected final boolean isHeld() {
        return fresh && now() - heldAt <= HOLD;
    }

    /** That's the end of a job: they've to let go before the next one. */
    protected final void letGo() {
        fresh = false;
    }

    /** Whether they've let go since the last job. */
    protected final boolean isFresh() {
        return fresh;
    }

    protected final long now() {
        return level == null ? 0L : level.getGameTime();
    }

    protected static void say(Player player, Component text) {
        player.displayClientMessage(text, true);
    }

    protected final void give(Player player, ItemStack stack) {
        if (!stack.isEmpty()) {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    protected final void play(SoundEvent sound, float volume, float pitch) {
        if (level != null) {
            level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, pitch);
        }
    }

    public final void tick() {
        if (level == null) {
            return;
        }
        if (level.isClientSide) {
            clientTick();
        } else {
            serverTick();
        }
    }

    protected abstract void serverTick();

    protected abstract void clientTick();

    // ---- saving, and telling clients ----

    protected final void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    public final CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
