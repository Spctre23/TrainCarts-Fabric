package org.bukkit.material;

import org.bukkit.Material;

public class WoodenStep extends Wood {
    public WoodenStep() {
        this(Material.LEGACY_WOOD_STEP, (byte) 0);
    }

    public WoodenStep(Material type, byte data) {
        super(type, data);
    }

    @Override
    public WoodenStep clone() {
        return (WoodenStep) super.clone();
    }
}
