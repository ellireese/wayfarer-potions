package dev.ellireese.wayfarer.mixin.client;

import dev.ellireese.wayfarer.Wayfarer;
import dev.ellireese.wayfarer.WayfarerConfig;
import dev.ellireese.wayfarer.client.LegacyPotionSprites;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemColors.class)
abstract class LegacyPotionColors {
    @Inject(method = "createDefault", at = @At("RETURN"))
    private static void wayfarerColorBottles(BlockColors blocks, CallbackInfoReturnable<ItemColors> result) {
        var colors = result.getReturnValue();
        colors.register((stack, layer) -> layer == 0
                        && !(WayfarerConfig.identify(stack) != null && LegacyPotionSprites.customSpritesActive())
                        ? stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor() : -1,
                Items.POTION, Items.SPLASH_POTION, BuiltInRegistries.ITEM.get(Wayfarer.id("home")),
                BuiltInRegistries.ITEM.get(Wayfarer.id("splash_home")),
                BuiltInRegistries.ITEM.get(Wayfarer.id("returning")),
                BuiltInRegistries.ITEM.get(Wayfarer.id("splash_returning")),
                BuiltInRegistries.ITEM.get(Wayfarer.id("wanderlust")),
                BuiltInRegistries.ITEM.get(Wayfarer.id("splash_wanderlust")));
        colors.register((stack, layer) -> layer == 0 && !LegacyPotionSprites.customSpritesActive() ? 0xffff6fa8 : -1,
                BuiltInRegistries.ITEM.get(Wayfarer.id("friendship")), BuiltInRegistries.ITEM.get(Wayfarer.id("splash_friendship")));
    }
}
