package org.bukkit.material;

import org.bukkit.Material;

public class PressurePlate extends MaterialData implements PressureSensor {
    public PressurePlate() {
        this(Material.LEGACY_STONE_PLATE, (byte) 0);
    }

    public PressurePlate(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isPressed() {
        return getData() == 0x1;
    }

    @Override
    public PressurePlate clone() {
        return (PressurePlate) super.clone();
    }
}
