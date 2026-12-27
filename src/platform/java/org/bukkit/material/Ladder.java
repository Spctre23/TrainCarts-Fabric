package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Ladder extends AttachedData {
    public Ladder() {
        this(Material.LEGACY_LADDER, (byte) 2);
    }

    public Ladder(Material type, byte data) {
        super(type, data, 0x7, null, null, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST);
    }

    @Override
    public Ladder clone() {
        return (Ladder) super.clone();
    }
}
