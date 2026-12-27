package org.bukkit.block.data;

import org.bukkit.Material;

public interface BlockData extends Cloneable {
    Material getMaterial();

    /** Block state in the format used by commands: minecraft:rail[shape=north_south] */
    String getAsString();

    BlockData clone();
}
