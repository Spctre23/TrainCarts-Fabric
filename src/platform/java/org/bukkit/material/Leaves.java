package org.bukkit.material;

import org.bukkit.Material;

public class Leaves extends Wood {
    public Leaves() {
        this(Material.LEGACY_LEAVES, (byte) 0);
    }

    public Leaves(Material type, byte data) {
        super(type, data);
    }

    @Override
    int getSpeciesMask() {
        return 0x3;
    }

    @Override
    public Leaves clone() {
        return (Leaves) super.clone();
    }
}
