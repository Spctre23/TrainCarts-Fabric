package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Bed extends FacingData {
    public Bed(Material type, byte data) {
        super(type, data, 0x3, BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST);
    }

    @Override
    public Bed clone() {
        return (Bed) super.clone();
    }
}
