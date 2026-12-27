package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Pumpkin extends FacingData {
    public Pumpkin(Material type, byte data) {
        super(type, data, 0x3, BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);
    }

    @Override
    public Pumpkin clone() {
        return (Pumpkin) super.clone();
    }
}
