package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class CocoaPlant extends AttachedData {
    public CocoaPlant(Material type, byte data) {
        super(type, data, 0x3, BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST);
    }

    @Override
    public CocoaPlant clone() {
        return (CocoaPlant) super.clone();
    }
}
