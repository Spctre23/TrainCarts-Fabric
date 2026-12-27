package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Comparator extends FacingData implements Redstone {
    public Comparator(Material type, byte data) {
        super(type, data, 0x3, BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x8);
    }

    public boolean isSubtractionMode() {
        return hasBit(0x4);
    }

    @Override
    public Comparator clone() {
        return (Comparator) super.clone();
    }
}
