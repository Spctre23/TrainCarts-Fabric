package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Skull extends FacingData {
    public Skull(Material type, byte data) {
        super(type, data, 0x7, BlockFace.SELF, BlockFace.SELF, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST);
    }

    @Override
    public Skull clone() {
        return (Skull) super.clone();
    }
}
