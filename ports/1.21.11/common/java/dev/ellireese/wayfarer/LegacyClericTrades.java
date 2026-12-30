package dev.ellireese.wayfarer;

import java.util.List;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

final class LegacyClericTrades {
    private LegacyClericTrades() {}

    static void add(List<VillagerTrades.ItemListing> trades) {
        for (var potion : List.of(WayfarerConfig.Potion.HOME, WayfarerConfig.Potion.RETURNING, WayfarerConfig.Potion.WANDERLUST)) {
            if (WayfarerConfig.enabled(potion) && WayfarerConfig.get(potion).clericTradeEnabled()) {
                trades.add((level, merchant, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12),
                        LegacyBrewing.bottle(potion.id), 4, 15, 0.05f));
            }
        }
    }
}
