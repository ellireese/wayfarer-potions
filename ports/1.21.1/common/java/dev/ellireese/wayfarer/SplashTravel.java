package dev.ellireese.wayfarer;

import dev.ellireese.wayfarer.effect.WanderlustEffect;
import dev.ellireese.wayfarer.effect.WarpEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

public final class SplashTravel {
    private SplashTravel() {}

    public static boolean apply(ThrownPotion projectile, ServerLevel level, ItemStack stack, HitResult hit) {
        var potion = WayfarerConfig.identify(stack);
        if (potion == null || !WayfarerConfig.get(potion).specialSplash()) {
            return false;
        }
        if (!WayfarerConfig.enabled(potion)) {
            return true;
        }
        var impact = projectile.getBoundingBox().move(hit.getLocation().subtract(projectile.position()));
        var players = level.getEntitiesOfClass(ServerPlayer.class, impact.inflate(4, 2, 4),
                player -> player.isAlive() && !player.isSpectator() && player.isAffectedByPotions()
                        && player.distanceToSqr(hit.getLocation()) < 16);
        var thrower = projectile.getOwner() instanceof ServerPlayer player ? player : null;
        switch (potion) {
            case HOME -> WarpEffect.splashHome(thrower, players);
            case WANDERLUST -> WanderlustEffect.splashTogether(level, players);
            case FRIENDSHIP -> {
                if (thrower != null && thrower.serverLevel() == level) {
                    FriendshipRequests.startSplash(thrower, stack, players);
                }
            }
            case RETURNING -> { return false; }
        }
        return true;
    }
}
