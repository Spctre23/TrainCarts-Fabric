package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Torch extends AttachedData {
    public Torch() {
        this(Material.LEGACY_TORCH, (byte) 5);
    }

    public Torch(Material type, byte data) {
        super(type, data, 0x7, BlockFace.UP, BlockFace.EAST, BlockFace.WEST, BlockFace.SOUTH, BlockFace.NORTH, BlockFace.UP);
    }

    @Override
    public Torch clone() {
        return (Torch) super.clone();
    }
}
