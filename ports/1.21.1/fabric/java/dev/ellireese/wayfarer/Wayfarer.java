package dev.ellireese.wayfarer;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Wayfarer implements ModInitializer {
    public static final String MOD_ID = "wayfarer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        WayfarerConfig.load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir());
        WayfarerAttachments.init();
        WayfarerEffects.init();
        WayfarerPotions.init();
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
                id("friendship"), new FriendshipPotion());
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
                id("splash_friendship"), new FriendshipSplashPotion());
        net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,
                id("link_friendship"), FriendshipLinkRecipe.SERIALIZER);
        net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper.registerVillagerOffers(
                net.minecraft.world.entity.npc.VillagerProfession.CLERIC, 4, LegacyClericTrades::add);
        FriendshipNetworking.register();
        WayfarerEvents.register();
        LOGGER.info("Wayfarer Potions loaded.");
    }
}
