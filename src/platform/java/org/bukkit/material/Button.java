package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Button extends AttachedData implements Redstone {
    public Button() {
        this(Material.LEGACY_STONE_BUTTON, (byte) 0);
    }

    public Button(Material type, byte data) {
        super(type, data, 0x7, BlockFace.DOWN, BlockFace.EAST, BlockFace.WEST, BlockFace.SOUTH, BlockFace.NORTH, BlockFace.UP);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x8);
    }

    public void setPowered(boolean powered) {
        setBit(0x8, powered);
    }

    @Override
    public Button clone() {
        return (Button) super.clone();
    }
}
