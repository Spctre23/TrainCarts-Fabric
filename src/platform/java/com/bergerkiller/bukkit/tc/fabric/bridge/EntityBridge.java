package com.bergerkiller.bukkit.tc.fabric.bridge;

import org.bukkit.craftbukkit.entity.CraftEntity;

/** Implemented by all entities. The method names are those of CraftBukkit, as used by BKCommonLib. */
public interface EntityBridge {
    CraftEntity getBukkitEntity();

    /** Bukkit entity if it was created already, null otherwise */
    CraftEntity traincarts$getBukkitEntityIfPresent();

    void traincarts$setBukkitEntity(CraftEntity entity);

    /** Sets whether the entity is added to a level */
    void traincarts$setValid(boolean valid);
}
