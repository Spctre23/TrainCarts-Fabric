package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class DirectionalContainer extends FacingData {
    public DirectionalContainer(Material type, byte data) {
        super(type, data, 0x7, null, null, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST);
    }

    @Override
    public DirectionalContainer clone() {
        return (DirectionalContainer) super.clone();
    }
}
