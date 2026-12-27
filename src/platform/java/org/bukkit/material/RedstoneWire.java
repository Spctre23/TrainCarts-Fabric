package org.bukkit.material;

import org.bukkit.Material;

public class RedstoneWire extends MaterialData implements Redstone {
    public RedstoneWire() {
        this(Material.LEGACY_REDSTONE_WIRE, (byte) 0);
    }

    public RedstoneWire(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isPowered() {
        return getData() > 0;
    }

    @Override
    public RedstoneWire clone() {
        return (RedstoneWire) super.clone();
    }
}
