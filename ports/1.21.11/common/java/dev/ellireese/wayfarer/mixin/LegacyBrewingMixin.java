package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.LegacyBrewing;
import dev.ellireese.wayfarer.WayfarerConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
abstract class LegacyBrewingMixin {
    @Inject(method = "isInput", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void wayfarerNeoForgeInput(ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (WayfarerConfig.isWayfarerPotion(stack)) result.setReturnValue(true);
    }

    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private void wayfarerIngredient(ItemStack reagent, CallbackInfoReturnable<Boolean> result) {
        if (LegacyBrewing.isReagent(reagent)) result.setReturnValue(true);
    }

    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private void wayfarerHasMix(ItemStack input, ItemStack reagent, CallbackInfoReturnable<Boolean> result) {
        if (!LegacyBrewing.brew(input, reagent).isEmpty()) result.setReturnValue(true);
        else if (WayfarerConfig.identify(input) != null) result.setReturnValue(false);
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private void wayfarerMix(ItemStack reagent, ItemStack input, CallbackInfoReturnable<ItemStack> result) {
        var brewed = LegacyBrewing.brew(input, reagent);
        if (!brewed.isEmpty()) result.setReturnValue(brewed);
        else if (WayfarerConfig.identify(input) != null) result.setReturnValue(input);
    }
}
