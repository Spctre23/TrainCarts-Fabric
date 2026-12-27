package org.bukkit.material;

import org.bukkit.Material;

public class Tripwire extends MaterialData implements Redstone {
    public Tripwire() {
        this(Material.LEGACY_TRIPWIRE, (byte) 0);
    }

    public Tripwire(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x1);
    }

    @Override
    public Tripwire clone() {
        return (Tripwire) super.clone();
    }
}
