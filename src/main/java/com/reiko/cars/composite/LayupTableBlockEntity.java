package com.reiko.cars.composite;

import com.reiko.cars.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** What's lying on a Layup Table while somebody's at it, for everybody to see. It's only a picture of it: the thing itself is on whoever that is. */
public final class LayupTableBlockEntity extends BlockEntity {
    private ItemStack shown = ItemStack.EMPTY;

    public LayupTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAYUP_TABLE.get(), pos, state);
    }

    public ItemStack shown() {
        return shown;
    }

    public void show(ItemStack stack) {
        shown = stack;
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        shown = ItemStack.parseOptional(registries, tag.getCompound("Shown"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("Shown", shown.saveOptional(registries)); // (it isn't saved: nobody's at it once the world's been closed)
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
