package org.bukkit.material;

import org.bukkit.Material;

public class DetectorRail extends ExtendedRails implements PressureSensor {
    public DetectorRail() {
        this(Material.LEGACY_DETECTOR_RAIL, (byte) 0);
    }

    public DetectorRail(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isPressed() {
        return hasBit(0x8);
    }

    public void setPressed(boolean pressed) {
        setBit(0x8, pressed);
    }

    @Override
    public DetectorRail clone() {
        return (DetectorRail) super.clone();
    }
}
