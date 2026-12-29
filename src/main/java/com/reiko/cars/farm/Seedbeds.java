package com.reiko.cars.farm;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The farmland in a world that a roller's been over, or that's had straw chopped into it, and nothing's been sown in since: what is comes up a stage ahead. */
public final class Seedbeds extends SavedData {
    private static final String NAME = "reikocars_seedbeds";
    /** (Nobody's going to roll more than this and leave it.) */
    private static final int MOST = 200_000;

    private final LongOpenHashSet fine = new LongOpenHashSet();

    public static Seedbeds of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(Seedbeds::new, Seedbeds::load, null), NAME);
    }

    private static Seedbeds load(CompoundTag tag, HolderLookup.Provider registries) {
        Seedbeds out = new Seedbeds();
        for (long pos : tag.getLongArray("Fine")) {
            out.fine.add(pos);
        }
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("Fine", fine.toLongArray());
        return tag;
    }

    public void make(BlockPos ground) {
        if (fine.size() < MOST && fine.add(ground.asLong())) {
            setDirty();
        }
    }

    public boolean isFine(BlockPos ground) {
        return fine.contains(ground.asLong());
    }

    /** Whether it was one; it isn't any more. */
    public boolean use(BlockPos ground) {
        boolean was = fine.remove(ground.asLong());
        if (was) {
            setDirty();
        }
        return was;
    }
}
