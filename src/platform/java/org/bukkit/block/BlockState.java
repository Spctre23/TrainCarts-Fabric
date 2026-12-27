package org.bukkit.block;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.material.MaterialData;
import org.bukkit.metadata.Metadatable;

/** Captured state of a block, which will not change automatically */
public interface BlockState extends Metadatable {
    Block getBlock();

    MaterialData getData();

    BlockData getBlockData();

    Material getType();

    byte getLightLevel();

    World getWorld();

    int getX();

    int getY();

    int getZ();

    Location getLocation();

    Location getLocation(Location loc);

    Chunk getChunk();

    void setData(MaterialData data);

    void setBlockData(BlockData data);

    void setType(Material type);

    boolean update();

    boolean update(boolean force);

    boolean update(boolean force, boolean applyPhysics);

    byte getRawData();

    void setRawData(byte data);

    boolean isPlaced();

    @Override
    default Object getMetadataKey() {
        return getBlock().getMetadataKey();
    }
}
