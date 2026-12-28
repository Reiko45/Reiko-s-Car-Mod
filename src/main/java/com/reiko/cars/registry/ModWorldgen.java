package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.junkyard.JunkPartFunction;
import com.reiko.cars.junkyard.WreckSite;
import com.reiko.cars.junkyard.WreckSitePiece;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What's found in the world: junkyards and lone wrecks, and what's in their chests. Where and how often is in the mod's data. */
public final class ModWorldgen {
    public static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, ReikoCars.MODID);
    public static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, ReikoCars.MODID);
    public static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, ReikoCars.MODID);

    public static final Supplier<StructureType<WreckSite>> WRECK_SITE = STRUCTURES.register("wreck_site", () -> () -> WreckSite.CODEC);
    public static final Supplier<StructurePieceType> WRECK_SITE_PIECE = PIECES.register("wreck_site",
            () -> (StructurePieceType.ContextlessType) WreckSitePiece::new);
    public static final Supplier<LootItemFunctionType<JunkPartFunction>> JUNK_PART = LOOT_FUNCTIONS.register("junk_part",
            () -> new LootItemFunctionType<>(JunkPartFunction.CODEC));

    /** Where a Junkyard Map can lead. */
    public static final TagKey<Structure> ON_JUNKYARD_MAPS = TagKey.create(Registries.STRUCTURE, ReikoCars.id("on_junkyard_maps"));

    private ModWorldgen() {
    }
}
