package com.bergerkiller.bukkit.tc.fabric;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import net.fabricmc.fabric.api.networking.v1.ClientboundPlayChannelEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerRegisterChannelEvent;

/** Implements the plugin messaging channels, which exchange raw data with client mods such as SmoothCoasters */
public final class PluginChannels {
    private static final Map<String, CustomPacketPayload.Type<RawPayload>> OUTGOING = new ConcurrentHashMap<>();
    private static final Map<String, CustomPacketPayload.Type<RawPayload>> INCOMING = new ConcurrentHashMap<>();

    public record RawPayload(CustomPacketPayload.Type<RawPayload> type, byte[] data) implements CustomPacketPayload {
        static <B extends FriendlyByteBuf> StreamCodec<B, RawPayload> codec(CustomPacketPayload.Type<RawPayload> type) {
            return StreamCodec.of((buf, payload) -> buf.writeBytes(payload.data()), buf -> {
                byte[] data = new byte[buf.readableBytes()];
                buf.readBytes(data);
                return new RawPayload(type, data);
            });
        }
    }

    private PluginChannels() {
    }

    static void init() {
        ClientboundPlayChannelEvents.REGISTER.register((listener, sender, server, channels) -> server.execute(() -> {
            if (Bukkit.getServer() != null) {
                for (Identifier channel : channels) {
                    Bukkit.getPluginManager().callEvent(new PlayerRegisterChannelEvent((Player) CraftWorld.toBukkit(listener.player), channel.toString()));
                }
            }
        }));
    }

    /** Makes it possible to send messages on a channel */
    public static CustomPacketPayload.Type<RawPayload> registerOutgoing(String channel) {
        return OUTGOING.computeIfAbsent(channel, c -> {
            CustomPacketPayload.Type<RawPayload> type = new CustomPacketPayload.Type<>(Identifier.parse(c));
            PayloadTypeRegistry.clientboundPlay().register(type, RawPayload.codec(type));
            return type;
        });
    }

    /** Receives messages on a channel, and tells clients that join about it */
    public static void registerIncoming(String channel) {
        INCOMING.computeIfAbsent(channel, c -> {
            CustomPacketPayload.Type<RawPayload> type = new CustomPacketPayload.Type<>(Identifier.parse(c));
            PayloadTypeRegistry.serverboundPlay().register(type, RawPayload.codec(type));
            ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
                if (Bukkit.getServer() != null) {
                    Bukkit.getMessenger().dispatchIncomingMessage((Player) CraftWorld.toBukkit(context.player()), c, payload.data());
                }
            });
            return type;
        });
    }

    public static ClientboundCustomPayloadPacket createPacket(String channel, byte[] message) {
        return new ClientboundCustomPayloadPacket(new RawPayload(registerOutgoing(channel), message));
    }

    /** Channel of a message, or null if the payload was not created by {@link #createPacket} */
    public static String getChannel(CustomPacketPayload payload) {
        return payload instanceof RawPayload raw ? raw.type().id().toString() : null;
    }

    public static byte[] getMessage(CustomPacketPayload payload) {
        return payload instanceof RawPayload raw ? raw.data() : null;
    }

    public static void send(ServerPlayer player, String channel, byte[] message) {
        if (player.connection != null && !player.hasDisconnected()) {
            player.connection.send(createPacket(channel, message));
        }
    }

    public static Set<String> getListeningChannels(ServerPlayer player) {
        return player.connection == null ? Set.of()
                : ServerPlayNetworking.getSendable(player).stream().map(Identifier::toString).collect(Collectors.toSet());
    }
}
