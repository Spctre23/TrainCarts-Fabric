package org.bukkit.plugin.messaging;

import java.util.Set;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Sending and receiving of custom payload packets */
public interface Messenger {
    void registerOutgoingPluginChannel(Plugin plugin, String channel);

    void unregisterOutgoingPluginChannel(Plugin plugin, String channel);

    void unregisterOutgoingPluginChannel(Plugin plugin);

    PluginMessageListenerRegistration registerIncomingPluginChannel(Plugin plugin, String channel, PluginMessageListener listener);

    void unregisterIncomingPluginChannel(Plugin plugin, String channel, PluginMessageListener listener);

    void unregisterIncomingPluginChannel(Plugin plugin);

    Set<String> getIncomingChannels();

    void dispatchIncomingMessage(Player source, String channel, byte[] message);
}
