package org.bukkit.material;

import org.bukkit.Material;

public class Furnace extends DirectionalContainer {
    public Furnace() {
        this(Material.LEGACY_FURNACE, (byte) 2);
    }

    public Furnace(Material type, byte data) {
        super(type, data);
    }

    @Override
    public Furnace clone() {
        return (Furnace) super.clone();
    }
}
