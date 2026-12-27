package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Stairs extends FacingData {
    public Stairs(Material type, byte data) {
        super(type, data, 0x3, BlockFace.WEST, BlockFace.EAST, BlockFace.NORTH, BlockFace.SOUTH);
    }

    public BlockFace getAscendingDirection() {
        return getFacing().getOppositeFace();
    }

    @Override
    public Stairs clone() {
        return (Stairs) super.clone();
    }
}
