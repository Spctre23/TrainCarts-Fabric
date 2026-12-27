package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Hopper extends FacingData implements Redstone {
    public Hopper(Material type, byte data) {
        super(type, data, 0x7, BlockFace.DOWN, BlockFace.UP, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x8);
    }

    @Override
    public Hopper clone() {
        return (Hopper) super.clone();
    }
}
