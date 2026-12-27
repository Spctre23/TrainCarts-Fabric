package org.bukkit.plugin.messaging;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface PluginMessageListener {
    void onPluginMessageReceived(String channel, Player player, byte[] message);
}
