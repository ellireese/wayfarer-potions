package dev.ellireese.wayfarer.client;

import dev.ellireese.wayfarer.Wayfarer;
import dev.ellireese.wayfarer.WayfarerConfig;
import dev.ellireese.wayfarer.mixin.client.LegacyItemProperties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class LegacyPotionSprites {
    private static final ResourceLocation PACK_TEXTURE =
            Wayfarer.id("textures/item/friendship_potion.png");

    private LegacyPotionSprites() {}

    public static void register() {
        ClampedItemPropertyFunction sprite = (stack, level, entity, seed) -> spriteIndex(stack);
        LegacyItemProperties.wayfarerRegister(Items.POTION, Wayfarer.id("drink_sprite"), sprite);
        LegacyItemProperties.wayfarerRegister(Items.SPLASH_POTION, Wayfarer.id("splash_sprite"), sprite);
    }

    public static boolean customSpritesActive() {
        return Minecraft.getInstance().getResourceManager().getResource(PACK_TEXTURE).isPresent();
    }

    private static float spriteIndex(ItemStack stack) {
        var potion = WayfarerConfig.identify(stack);
        if (potion == null) return 0;
        return switch (potion) {
            case HOME -> 0.25f;
            case RETURNING -> 0.5f;
            case WANDERLUST -> 0.75f;
            case FRIENDSHIP -> 0;
        };
    }
}
