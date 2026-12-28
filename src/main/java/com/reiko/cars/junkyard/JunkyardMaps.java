package com.reiko.cars.junkyard;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModWorldgen;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/** Cartographers know where the junkyards are: one that's an Apprentice can sell a Junkyard Map to the nearest that nobody's been to. */
@EventBusSubscriber(modid = ReikoCars.MODID)
public final class JunkyardMaps {
    private static final int PRICE = 6;

    private JunkyardMaps() {
    }

    @SubscribeEvent
    static void onTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CARTOGRAPHER) {
            VillagerTrades.ItemListing map = new VillagerTrades.TreasureMapForEmeralds(PRICE, ModWorldgen.ON_JUNKYARD_MAPS, "filled_map.reikocars.junkyard",
                    MapDecorationTypes.RED_X, 12, 5);
            event.getTrades().get(2).add((trader, random) -> CarsConfig.get(CarsConfig.WRECK_SITES) ? map.getOffer(trader, random) : null);
        }
    }
}
