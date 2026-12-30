package dev.ellireese.wayfarer;

import com.mojang.brigadier.CommandDispatcher;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class FriendshipRequests {
    private static final int TIMEOUT_SECONDS = 30;
    private static final long SECOND = 1_000_000_000L;
    private static final Map<ServerPlayer, Request> REQUESTS = new HashMap<>();
    private static final Map<ServerPlayer, Long> RETRY_AFTER = new WeakHashMap<>();

    private record Request(ServerPlayer sender, ServerPlayer recipient, InteractionHand hand,
                           ItemStack potion, List<ServerPlayer> travelers, ServerLevel origin, UUID token, long deadline) {
        boolean isSplash() {
            return hand == null;
        }
    }

    private enum Response { ACCEPT, DECLINE, BLOCK }

    private FriendshipRequests() {}

    static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        var command = Commands.literal("wayfarerfriend");
        for (var response : Response.values()) {
            command.then(Commands.literal(response.name().toLowerCase(java.util.Locale.ROOT))
                    .then(Commands.argument("request", UuidArgument.uuid())
                            .executes(context -> respond(context.getSource().getPlayerOrException(),
                                    UuidArgument.getUuid(context, "request"), response))));
        }
        dispatcher.register(command);
    }

    static void start(ServerPlayer sender, InteractionHand hand) {
        start(sender, hand, sender.getItemInHand(hand), List.of(sender));
    }

    static void startSplash(ServerPlayer sender, ItemStack potion, List<ServerPlayer> travelers) {
        start(sender, null, potion, travelers);
    }

    private static void start(ServerPlayer sender, InteractionHand hand, ItemStack potion, List<ServerPlayer> candidates) {
        var link = FriendshipPotion.Target.from(potion);
        if (!allowedSource(sender)) {
            message(sender, "unavailable");
            return;
        }
        if (link == null) {
            message(sender, "needs_head");
            return;
        }
        var players = sender.serverLevel().getServer().getPlayerList();
        var recipient = link.uuid() == null ? players.getPlayerByName(link.name()) : players.getPlayer(link.uuid());
        if (recipient == null || !recipient.isAlive() || recipient.isSpectator()) {
            message(sender, "offline", link.name());
            return;
        }
        if (recipient == sender) {
            message(sender, "self");
            return;
        }
        var blocks = FriendshipBlocks.in(sender.serverLevel().getServer());
        if (blocks.blocks(recipient.getUUID(), sender.getUUID())) {
            message(sender, "unavailable_target");
            return;
        }
        var travelers = candidates.stream().filter(player -> player != recipient && allowedSource(player)
                        && !blocks.blocks(recipient.getUUID(), player.getUUID()))
                .distinct().toList();
        if (travelers.isEmpty()) {
            message(sender, "no_travelers");
            return;
        }
        var retryAfter = RETRY_AFTER.get(sender);
        if ((retryAfter != null && retryAfter - System.nanoTime() > 0) || REQUESTS.values().stream().anyMatch(request ->
                        involved(request, sender) || involved(request, recipient) || travelers.stream().anyMatch(player -> involved(request, player)))) {
            message(sender, "busy");
            return;
        }
        var request = new Request(sender, recipient, hand, potion, travelers, sender.serverLevel(), UUID.randomUUID(),
                System.nanoTime() + TIMEOUT_SECONDS * SECOND);
        REQUESTS.put(recipient, request);
        FriendshipNetworking.send(recipient, new FriendshipPrompt(request.token().toString(), names(travelers),
                travelers.size(), request.isSplash() ? sender.getGameProfile().getName() : ""));
        showTimer(request, TIMEOUT_SECONDS);
    }

    static void tick(MinecraftServer server) {
        var iterator = REQUESTS.values().iterator();
        while (iterator.hasNext()) {
            var request = iterator.next();
            if (request.sender().serverLevel().getServer() != server) {
                continue;
            }
            long remaining = request.deadline() - System.nanoTime();
            if (remaining <= 0 || !valid(request)) {
                iterator.remove();
                close(request, remaining <= 0 ? "expired" : "cancelled", true);
            } else if (server.getTickCount() % 20 == 0) {
                showTimer(request, (remaining + SECOND - 1) / SECOND);
            }
        }
    }

    static void disconnect(ServerPlayer player) {
        var iterator = REQUESTS.values().iterator();
        while (iterator.hasNext()) {
            var request = iterator.next();
            if (involved(request, player)) {
                iterator.remove();
                close(request, "cancelled", request.recipient() != player);
            }
        }
        RETRY_AFTER.remove(player);
    }

    private static int respond(ServerPlayer recipient, UUID token, Response response) {
        var request = REQUESTS.get(recipient);
        if (request == null || !request.token().equals(token)) {
            message(recipient, "stale");
            return 0;
        }
        REQUESTS.remove(recipient);
        if (request.deadline() - System.nanoTime() <= 0) {
            close(request, "expired", false);
            return 0;
        }
        if (response == Response.BLOCK) {
            FriendshipBlocks.in(recipient.serverLevel().getServer()).block(recipient.getUUID(), request.sender().getUUID());
            close(request, "declined", false);
            message(recipient, "blocked", request.sender().getGameProfile().getName());
            return 1;
        }
        if (response == Response.DECLINE || !valid(request)) {
            close(request, response == Response.ACCEPT ? "cancelled" : "declined", false);
            return 0;
        }
        var level = recipient.serverLevel();
        var landings = new LinkedHashMap<ServerPlayer, Vec3>();
        for (var traveler : request.travelers()) {
            var landing = findLanding(traveler, recipient);
            if (landing == null) {
                close(request, "no_landing", false);
                return 0;
            }
            landings.put(traveler, landing);
        }
        var arrived = landings.entrySet().stream().filter(entry -> {
            var traveler = entry.getKey();
            var landing = entry.getValue();
            if (!traveler.teleportTo(level, landing.x, landing.y, landing.z, java.util.Set.of(),
                    traveler.getYRot(), traveler.getXRot())) {
                return false;
            }
            traveler.resetFallDistance();
            return true;
        }).map(Map.Entry::getKey).toList();
        if (arrived.isEmpty()) {
            close(request, "no_landing", false);
            return 0;
        }
        if (!request.isSplash()) {
            FriendshipPotion.consume(request.sender(), request.hand());
        }
        close(request, arrived.size() == landings.size() ? "arrived" : "partial", false);
        message(recipient, "accepted", names(arrived));
        return 1;
    }

    private static Vec3 findLanding(ServerPlayer sender, ServerPlayer recipient) {
        var level = recipient.serverLevel();
        var origin = recipient.blockPosition();
        for (var center : BlockPos.spiralAround(origin, 3, Direction.EAST, Direction.SOUTH)) {
            if (center.equals(origin)) {
                continue;
            }
            for (int dy : new int[]{0, 1, -1}) {
                var feet = center.above(dy);
                var floor = feet.below();
                var base = level.getBlockState(floor);
                if (!level.getWorldBorder().isWithinBounds(feet) || !base.isFaceSturdy(level, floor, Direction.UP)
                        || base.is(Blocks.MAGMA_BLOCK) || base.is(Blocks.CAMPFIRE) || base.is(Blocks.SOUL_CAMPFIRE)
                        || base.is(Blocks.CACTUS) || !level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above())) {
                    continue;
                }
                var position = Vec3.atBottomCenterOf(feet);
                if (level.noCollision(sender, sender.getBoundingBox().move(position.subtract(sender.position())))) {
                    return position;
                }
            }
        }
        return null;
    }

    private static boolean valid(Request request) {
        var sender = request.sender();
        var recipient = request.recipient();
        var players = sender.serverLevel().getServer().getPlayerList();
        if (players.getPlayer(sender.getUUID()) != sender || players.getPlayer(recipient.getUUID()) != recipient
                || !allowedSource(sender) || !recipient.isAlive() || recipient.isSpectator()) {
            return false;
        }
        if (!request.isSplash()) {
            return sender.getItemInHand(request.hand()) == request.potion() && !request.potion().isEmpty();
        }
        var blocks = FriendshipBlocks.in(request.origin().getServer());
        return sender.serverLevel() == request.origin() && WayfarerConfig.get(WayfarerConfig.Potion.FRIENDSHIP).specialSplash()
                && request.travelers().stream().allMatch(player -> players.getPlayer(player.getUUID()) == player
                        && player.serverLevel() == request.origin() && allowedSource(player)
                        && !blocks.blocks(recipient.getUUID(), player.getUUID()));
    }

    private static boolean allowedSource(ServerPlayer sender) {
        return sender.isAlive() && !sender.isSpectator() && WayfarerConfig.enabled(WayfarerConfig.Potion.FRIENDSHIP)
                && !WayfarerConfig.blockedIn(WayfarerConfig.Potion.FRIENDSHIP, sender.serverLevel());
    }

    private static boolean involved(Request request, ServerPlayer player) {
        return request.sender() == player || request.recipient() == player || request.travelers().contains(player);
    }

    private static void close(Request request, String result, boolean clearDialog) {
        var sender = request.sender();
        RETRY_AFTER.put(sender, System.nanoTime() + 10 * SECOND);
        sender.displayClientMessage(Component.empty(), true);
        message(sender, result);
        for (var traveler : request.travelers()) {
            if (traveler != sender) {
                traveler.displayClientMessage(Component.empty(), true);
                message(traveler, result);
            }
        }
        if (clearDialog) {
            FriendshipNetworking.send(request.recipient(), new FriendshipPrompt(request.token().toString(), "", 0, ""));
            message(request.recipient(), result);
        }
    }

    private static void showTimer(Request request, long seconds) {
        var timer = Component.translatable("wayfarer.friendship.waiting", request.recipient().getGameProfile().getName(), seconds);
        request.sender().displayClientMessage(timer, true);
        for (var traveler : request.travelers()) {
            if (traveler != request.sender()) {
                traveler.displayClientMessage(timer, true);
            }
        }
    }

    private static String names(List<ServerPlayer> players) {
        return players.stream().map(player -> player.getGameProfile().getName()).sorted().collect(Collectors.joining(", "));
    }

    private static void message(ServerPlayer player, String key, Object... arguments) {
        player.sendSystemMessage(Component.translatable("wayfarer.friendship." + key, arguments));
    }
}
