package org.bukkit.material;

import org.bukkit.Material;

public class Chest extends DirectionalContainer {
    public Chest() {
        this(Material.LEGACY_CHEST, (byte) 2);
    }

    public Chest(Material type, byte data) {
        super(type, data);
    }

    @Override
    public Chest clone() {
        return (Chest) super.clone();
    }
}
