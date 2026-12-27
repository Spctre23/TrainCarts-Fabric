package com.bergerkiller.bukkit.tc.fabric.test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.BundlePacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;

/** Player that is on the server without a client. The packets that would be sent to the client can be checked. */
final class TestPlayer implements AutoCloseable {
    final ServerPlayer handle;
    private final EmbeddedChannel channel;
    private final List<Packet<?>> packets = new ArrayList<>();

    TestPlayer(GameTestHelper helper, String name, double x, double y, double z) {
        var server = helper.getLevel().getServer();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name), false);
        handle = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        channel = new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, handle, cookie);
        handle.setGameMode(GameType.CREATIVE);
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        handle.teleportTo(helper.getLevel(), origin.getX() + x, origin.getY() + y, origin.getZ() + z, java.util.Set.of(), 0.0f, 0.0f, true);
        handle.connection.resetPosition();

        // The server stops sending chunks, and with that entities, when they are not confirmed by the client
        helper.onEachTick(() -> {
            if (!handle.hasDisconnected()) {
                handle.connection.chunkSender.onChunkBatchReceivedByClient(64.0f);
                handle.connection.tick();
            }
        });
    }

    Player bukkit() {
        return (Player) CraftWorld.toBukkit(handle);
    }

    /** Gets all packets sent since the player joined */
    List<Packet<?>> packets() {
        for (Object message; (message = channel.readOutbound()) != null; ) {
            if (message instanceof BundlePacket<?> bundle) {
                bundle.subPackets().forEach(packets::add);
            } else if (message instanceof Packet<?> packet) {
                packets.add(packet);
            }
        }
        return packets;
    }

    <T> List<T> packets(Class<T> type) {
        return packets().stream().filter(type::isInstance).map(type::cast).toList();
    }

    @Override
    public void close() {
        handle.level().getServer().getPlayerList().remove(handle);
    }
}
