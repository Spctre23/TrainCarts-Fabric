package org.bukkit.event.entity;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;

/** Fired when a non-player entity is about to be teleported by a portal */
public class EntityPortalEvent extends EntityTeleportEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public EntityPortalEvent(Entity entity, Location from, Location to) {
        super(entity, from, to);
    }
}
