package org.bukkit;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

public interface Chunk {
    int getX();

    int getZ();

    World getWorld();

    Block getBlock(int x, int y, int z);

    Entity[] getEntities();

    boolean isLoaded();

    boolean isEntitiesLoaded();

    boolean load();
}
