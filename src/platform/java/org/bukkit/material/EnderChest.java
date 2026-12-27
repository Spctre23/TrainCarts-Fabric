package org.bukkit.material;

import org.bukkit.Material;

public class EnderChest extends DirectionalContainer {
    public EnderChest() {
        this(Material.LEGACY_ENDER_CHEST, (byte) 2);
    }

    public EnderChest(Material type, byte data) {
        super(type, data);
    }

    @Override
    public EnderChest clone() {
        return (EnderChest) super.clone();
    }
}
