package dev.ellireese.wayfarer;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

final class FriendshipNetworking {
    static void send(ServerPlayer player, FriendshipPrompt prompt) {
        PacketDistributor.sendToPlayer(player, prompt);
    }
}
