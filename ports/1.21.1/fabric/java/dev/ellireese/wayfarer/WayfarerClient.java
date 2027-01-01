package dev.ellireese.wayfarer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class WayfarerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        dev.ellireese.wayfarer.client.LegacyPotionSprites.register();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(FriendshipPrompt.TYPE,
                (payload, context) -> dev.ellireese.wayfarer.client.FriendshipDialogScreen.receive(payload));
        var container = FabricLoader.getInstance().getModContainer(Wayfarer.MOD_ID).orElseThrow();
        if (!ResourceManagerHelper.registerBuiltinResourcePack(Wayfarer.id("custom_potion_sprite"), container,
                Component.literal("Custom Wayfarer Potion Sprite"), ResourcePackActivationType.NORMAL)) {
            Wayfarer.LOGGER.warn("Could not register Custom Wayfarer Potion Sprite.");
        }

        ItemGroupEvents.MODIFY_ENTRIES_ALL.register((tab, output) -> {
            output.getDisplayStacks().removeIf(WayfarerPotions::isHiddenVariant);
            output.getSearchTabStacks().removeIf(WayfarerPotions::isHiddenVariant);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
            for (String id : java.util.List.of("home", "splash_home", "returning", "splash_returning",
                        "wanderlust", "splash_wanderlust", "friendship", "splash_friendship")) {
                entries.accept(BuiltInRegistries.ITEM.get(Wayfarer.id(id)));
            }
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, tooltip) -> {
            if (WayfarerConfig.isWayfarerPotion(stack)) tooltip.add(Component.translatable("wayfarer.tooltip.mod_name").withStyle(ChatFormatting.GRAY));
            var potion = WayfarerPotions.fromStack(stack);
            if (!WayfarerPotions.isTravelPotion(potion)) {
                return;
            }
            String key;
            if (WayfarerPotions.isDisabledLingering(stack)) {
                key = "wayfarer.tooltip.lingering_disabled";
            } else if (potion == WayfarerPotions.WANDERLUST) {
                key = "wayfarer.tooltip.wanderlust";
            } else {
                key = potion == WayfarerPotions.RETURNING ? "wayfarer.tooltip.returning" : "wayfarer.tooltip.home";
            }
            tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        });
    }
}
