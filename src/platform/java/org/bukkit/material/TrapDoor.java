package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class TrapDoor extends AttachedData {
    public TrapDoor(Material type, byte data) {
        super(type, data, 0x3, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST);
    }

    public boolean isOpen() {
        return hasBit(0x4);
    }

    public void setOpen(boolean open) {
        setBit(0x4, open);
    }

    @Override
    public TrapDoor clone() {
        return (TrapDoor) super.clone();
    }
}
