package dev.ellireese.wayfarer;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Wayfarer.MOD_ID)
public final class Wayfarer {
    public static final String MOD_ID = "wayfarer";

    public Wayfarer(IEventBus bus) {
        WayfarerConfig.load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get());
        WayfarerAttachments.register(bus);
        WayfarerEffects.register(bus);
        WayfarerPotions.register(bus);
        var items = net.neoforged.neoforge.registries.DeferredRegister.create(
                net.minecraft.core.registries.Registries.ITEM, MOD_ID);
        items.register("friendship", FriendshipPotion::new);
        items.register("splash_friendship", FriendshipSplashPotion::new);
        items.register(bus);
        var recipes = net.neoforged.neoforge.registries.DeferredRegister.create(
                net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, MOD_ID);
        recipes.register("link_friendship", () -> FriendshipLinkRecipe.SERIALIZER);
        recipes.register(bus);
        bus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) ->
                event.registrar("1").playToClient(FriendshipPrompt.TYPE, FriendshipPrompt.CODEC,
                        (payload, context) -> context.enqueueWork(() -> dev.ellireese.wayfarer.client.FriendshipDialogScreen.receive(payload))));
        WayfarerEvents.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
