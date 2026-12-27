package org.bukkit.material;

import org.bukkit.Material;

public class RedstoneTorch extends Torch implements Redstone {
    public RedstoneTorch() {
        this(Material.LEGACY_REDSTONE_TORCH_ON, (byte) 5);
    }

    public RedstoneTorch(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isPowered() {
        return getItemType() == Material.LEGACY_REDSTONE_TORCH_ON;
    }

    @Override
    public RedstoneTorch clone() {
        return (RedstoneTorch) super.clone();
    }
}
