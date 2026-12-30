package dev.ellireese.wayfarer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

final class FriendshipNetworking {
    static void register() {
        PayloadTypeRegistry.playS2C().register(FriendshipPrompt.TYPE, FriendshipPrompt.CODEC);
    }
    static void send(ServerPlayer player, FriendshipPrompt prompt) {
        if (ServerPlayNetworking.canSend(player, FriendshipPrompt.TYPE)) ServerPlayNetworking.send(player, prompt);
    }
}
