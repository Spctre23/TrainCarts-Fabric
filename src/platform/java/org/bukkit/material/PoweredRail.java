package org.bukkit.material;

import org.bukkit.Material;

public class PoweredRail extends ExtendedRails implements Redstone {
    public PoweredRail() {
        this(Material.LEGACY_POWERED_RAIL, (byte) 0);
    }

    public PoweredRail(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x8);
    }

    public void setPowered(boolean powered) {
        setBit(0x8, powered);
    }

    @Override
    public PoweredRail clone() {
        return (PoweredRail) super.clone();
    }
}
