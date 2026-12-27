package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Gate extends FacingData {
    public Gate(Material type, byte data) {
        super(type, data, 0x3, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH);
    }

    @Override
    public Gate clone() {
        return (Gate) super.clone();
    }
}
