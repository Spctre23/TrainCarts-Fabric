package org.bukkit.material;

import org.bukkit.block.BlockFace;

public interface Attachable extends Directional {
    /** Face of this block that is attached to another block */
    BlockFace getAttachedFace();
}
