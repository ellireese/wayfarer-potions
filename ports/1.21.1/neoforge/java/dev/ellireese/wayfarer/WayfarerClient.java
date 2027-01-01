package dev.ellireese.wayfarer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = Wayfarer.MOD_ID, dist = Dist.CLIENT)
public final class WayfarerClient {
    public WayfarerClient(IEventBus bus) {
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
                event.enqueueWork(dev.ellireese.wayfarer.client.LegacyPotionSprites::register));
        bus.addListener(WayfarerClient::addPack);
        bus.addListener(WayfarerClient::filterCreativeTab);
        NeoForge.EVENT_BUS.addListener(WayfarerClient::addTooltip);
    }

    private static void addPack(AddPackFindersEvent event) {
        event.addPackFinders(Wayfarer.id("resourcepacks/custom_potion_sprite"), PackType.CLIENT_RESOURCES,
                Component.literal("Custom Wayfarer Potion Sprite"), PackSource.BUILT_IN, false, Pack.Position.TOP);
    }

    private static void filterCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FOOD_AND_DRINKS)) {
            for (String id : java.util.List.of("home", "splash_home", "returning", "splash_returning",
                        "wanderlust", "splash_wanderlust", "friendship", "splash_friendship")) {
                event.accept(BuiltInRegistries.ITEM.get(Wayfarer.id(id)));
            }
        }
        event.getParentEntries().stream().filter(WayfarerPotions::isHiddenVariant).toList()
                .forEach(stack -> event.remove(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY));
        event.getSearchEntries().stream().filter(WayfarerPotions::isHiddenVariant).toList()
                .forEach(stack -> event.remove(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY));
    }

    private static void addTooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (WayfarerConfig.isWayfarerPotion(stack)) event.getToolTip().add(Component.translatable("wayfarer.tooltip.mod_name").withStyle(ChatFormatting.GRAY));
        var potion = WayfarerPotions.fromStack(stack);
        if (!WayfarerPotions.isTravelPotion(potion)) {
            return;
        }
        String key;
        if (WayfarerPotions.isDisabledLingering(stack)) {
            key = "wayfarer.tooltip.lingering_disabled";
        } else if (WayfarerPotions.matches(potion, WayfarerPotions.WANDERLUST)) {
            key = "wayfarer.tooltip.wanderlust";
        } else {
            key = WayfarerPotions.matches(potion, WayfarerPotions.RETURNING)
                    ? "wayfarer.tooltip.returning" : "wayfarer.tooltip.home";
        }
        event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
