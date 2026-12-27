package org.bukkit.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/** Fired when a client declares it can receive custom payloads on a channel */
public class PlayerRegisterChannelEvent extends PlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final String channel;

    public PlayerRegisterChannelEvent(Player player, String channel) {
        super(player);
        this.channel = channel;
    }

    public String getChannel() {
        return channel;
    }
}
