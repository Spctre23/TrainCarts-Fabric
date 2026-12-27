package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class TripwireHook extends AttachedData implements Redstone {
    public TripwireHook(Material type, byte data) {
        super(type, data, 0x3, BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x8);
    }

    @Override
    public TripwireHook clone() {
        return (TripwireHook) super.clone();
    }
}
