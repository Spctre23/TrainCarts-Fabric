package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Diode extends FacingData implements Redstone {
    public Diode(Material type, byte data) {
        super(type, data, 0x3, BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);
    }

    @Override
    public boolean isPowered() {
        return getItemType() == Material.LEGACY_DIODE_BLOCK_ON;
    }

    @Override
    public Diode clone() {
        return (Diode) super.clone();
    }
}
