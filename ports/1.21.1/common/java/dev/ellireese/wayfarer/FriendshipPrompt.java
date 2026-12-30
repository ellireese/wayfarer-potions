package dev.ellireese.wayfarer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FriendshipPrompt(String token, String names, int count, String caster) implements CustomPacketPayload {
    public static final Type<FriendshipPrompt> TYPE = new Type<>(Wayfarer.id("friendship_prompt"));
    public static final StreamCodec<FriendlyByteBuf, FriendshipPrompt> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, FriendshipPrompt::token,
            ByteBufCodecs.STRING_UTF8, FriendshipPrompt::names,
            ByteBufCodecs.VAR_INT, FriendshipPrompt::count,
            ByteBufCodecs.STRING_UTF8, FriendshipPrompt::caster,
            FriendshipPrompt::new);
    @Override public Type<FriendshipPrompt> type() { return TYPE; }
}
