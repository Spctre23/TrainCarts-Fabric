package org.bukkit.event.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/** Fired when a player is about to be teleported by a portal */
public class PlayerPortalEvent extends PlayerTeleportEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public PlayerPortalEvent(Player player, Location from, Location to, TeleportCause cause) {
        super(player, from, to, cause);
    }
}
