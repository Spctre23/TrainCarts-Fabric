package org.bukkit.event.world;

import java.util.List;
import org.bukkit.Chunk;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;

/** Fired after the entities of a chunk are loaded, which happens some time after the chunk itself */
public class EntitiesLoadEvent extends ChunkEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final List<Entity> entities;

    public EntitiesLoadEvent(Chunk chunk, List<Entity> entities) {
        super(chunk);
        this.entities = entities;
    }

    public List<Entity> getEntities() {
        return entities;
    }
}
