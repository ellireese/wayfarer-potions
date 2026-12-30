package dev.ellireese.wayfarer.mixin.client;

import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemProperties.class)
public interface LegacyItemProperties {
    @Invoker("register")
    static void wayfarerRegister(Item item, ResourceLocation key, ClampedItemPropertyFunction property) {
        throw new AssertionError("Item property invoker was not applied");
    }
}
