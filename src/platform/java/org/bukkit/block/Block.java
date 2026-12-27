package org.bukkit.block;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.metadata.Metadatable;

/** A block at a fixed position in a World. All getters return the live state. */
public interface Block extends Metadatable {
    byte getData();

    BlockData getBlockData();

    void setBlockData(BlockData data);

    Block getRelative(int modX, int modY, int modZ);

    Block getRelative(BlockFace face);

    Block getRelative(BlockFace face, int distance);

    Material getType();

    void setType(Material type);

    byte getLightLevel();

    World getWorld();

    int getX();

    int getY();

    int getZ();

    Location getLocation();

    Chunk getChunk();

    BlockState getState();

    boolean isBlockPowered();

    boolean isBlockIndirectlyPowered();

    boolean isEmpty();
}
