package dev.ellireese.wayfarer.effect;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.level.ServerPlayer;

final class ExternalRtp {
    private ExternalRtp() {}

    static boolean run(ServerPlayer player, Commands commands) {
        var source = player.createCommandSourceStack();
        var context = ParseContext.of(source);
        for (String command : List.of("ftbessentials rtp", "rtp")) {
            var result = commands.parseBox().parse(command, context);
            if (result.isEmpty()) {
                continue;
            }
            try {
                result.unpack();
            } catch (CommandSyntaxException ignored) {
                continue;
            }
            commands.performPrefixedCommand(source, command);
            return true;
        }
        return false;
    }
}
