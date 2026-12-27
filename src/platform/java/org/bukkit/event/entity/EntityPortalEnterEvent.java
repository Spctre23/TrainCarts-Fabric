package org.bukkit.event.entity;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;

/** Fired every tick that an entity is in contact with a portal block */
public class EntityPortalEnterEvent extends EntityEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final Location location;

    public EntityPortalEnterEvent(Entity entity, Location location) {
        super(entity);
        this.location = location;
    }

    public Location getLocation() {
        return location;
    }
}
