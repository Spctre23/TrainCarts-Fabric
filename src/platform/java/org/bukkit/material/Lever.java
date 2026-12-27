package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Lever extends AttachedData implements Redstone {
    public Lever() {
        this(Material.LEGACY_LEVER, (byte) 0);
    }

    public Lever(Material type, byte data) {
        super(type, data, 0x7, BlockFace.DOWN, BlockFace.EAST, BlockFace.WEST, BlockFace.SOUTH, BlockFace.NORTH, BlockFace.UP, BlockFace.UP, BlockFace.DOWN);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x8);
    }

    public void setPowered(boolean powered) {
        setBit(0x8, powered);
    }

    @Override
    public Lever clone() {
        return (Lever) super.clone();
    }
}
