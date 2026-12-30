package dev.ellireese.wayfarer.effect;

import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

final class ExternalRtp {
    private ExternalRtp() {}

    static boolean run(ServerPlayer player, Commands commands) {
        var root = commands.getDispatcher().getRoot();
        var namespace = root.getChild("ftbessentials");
        if (namespace != null && namespace.getChild("rtp") != null) {
            commands.performPrefixedCommand(player.createCommandSourceStack(), "ftbessentials rtp");
        } else if (root.getChild("rtp") != null) {
            commands.performPrefixedCommand(player.createCommandSourceStack(), "rtp");
        } else {
            return false;
        }
        return true;
    }
}
