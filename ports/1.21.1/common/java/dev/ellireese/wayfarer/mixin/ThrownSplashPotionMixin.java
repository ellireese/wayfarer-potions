package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.SplashTravel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownPotion.class)
abstract class ThrownSplashPotionMixin {
    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void wayfarerGroupSplash(HitResult hit, CallbackInfo callback) {
        var projectile = (ThrownPotion) (Object) this;
        if (projectile.level() instanceof ServerLevel level && projectile.getItem().getItem() instanceof SplashPotionItem
                && SplashTravel.apply(projectile, level, projectile.getItem(), hit)) {
            level.levelEvent(2002, projectile.blockPosition(), projectile.getItem()
                    .getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS,
                            net.minecraft.world.item.alchemy.PotionContents.EMPTY).getColor());
            projectile.discard();
            callback.cancel();
        }
    }
}
