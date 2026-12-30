package dev.ellireese.wayfarer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.GameRules;

final class PlayerHeads {
    private PlayerHeads() {}

    static void drop(ServerPlayer victim, DamageSource source) {
        if (!WayfarerConfig.playerHeadDropsEnabled()
                || !(source.getEntity() instanceof ServerPlayer killer) || killer == victim
                || victim.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)
                || victim.getRandom().nextDouble() >= WayfarerConfig.playerHeadDropChance()) {
            return;
        }
        var head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponents.PROFILE, new ResolvableProfile(victim.getGameProfile()));
        head.set(DataComponents.ITEM_NAME, Component.translatable("wayfarer.head", victim.getGameProfile().getName()));
        victim.spawnAtLocation(head);
    }
}
