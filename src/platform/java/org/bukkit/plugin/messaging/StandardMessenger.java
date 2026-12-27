package org.bukkit.plugin.messaging;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class StandardMessenger implements Messenger {
    private final List<PluginMessageListenerRegistration> incoming = new CopyOnWriteArrayList<>();

    @Override
    public void registerOutgoingPluginChannel(Plugin plugin, String channel) {
        com.bergerkiller.bukkit.tc.fabric.PluginChannels.registerOutgoing(channel);
    }

    @Override
    public void unregisterOutgoingPluginChannel(Plugin plugin, String channel) {
    }

    @Override
    public void unregisterOutgoingPluginChannel(Plugin plugin) {
    }

    @Override
    public PluginMessageListenerRegistration registerIncomingPluginChannel(Plugin plugin, String channel, PluginMessageListener listener) {
        PluginMessageListenerRegistration registration = new PluginMessageListenerRegistration(this, plugin, channel, listener);
        incoming.add(registration);
        com.bergerkiller.bukkit.tc.fabric.PluginChannels.registerIncoming(channel);
        return registration;
    }

    @Override
    public void unregisterIncomingPluginChannel(Plugin plugin, String channel, PluginMessageListener listener) {
        incoming.removeIf(r -> r.getPlugin() == plugin && r.getChannel().equals(channel) && r.getListener() == listener);
    }

    @Override
    public void unregisterIncomingPluginChannel(Plugin plugin) {
        incoming.removeIf(r -> r.getPlugin() == plugin);
    }

    @Override
    public Set<String> getIncomingChannels() {
        return incoming.stream().map(PluginMessageListenerRegistration::getChannel).collect(Collectors.toSet());
    }

    @Override
    public void dispatchIncomingMessage(Player source, String channel, byte[] message) {
        for (PluginMessageListenerRegistration registration : incoming) {
            if (registration.getChannel().equals(channel)) {
                try {
                    registration.getListener().onPluginMessageReceived(channel, source, message);
                } catch (Throwable t) {
                    registration.getPlugin().getLogger().log(Level.WARNING, "Failed to handle plugin message on channel " + channel, t);
                }
            }
        }
    }
}
