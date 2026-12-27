package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Dispenser extends FacingData {
    public Dispenser(Material type, byte data) {
        super(type, data, 0x7, BlockFace.DOWN, BlockFace.UP, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST);
    }

    @Override
    public Dispenser clone() {
        return (Dispenser) super.clone();
    }
}
