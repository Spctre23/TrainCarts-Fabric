package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

/** Rails that store a powered flag, and can not curve */
public abstract class ExtendedRails extends Rails {
    protected ExtendedRails(Material type, byte data) {
        super(type, data);
    }

    @Override
    protected byte getShapeData() {
        return (byte) (getData() & 0x7);
    }

    @Override
    public boolean isCurve() {
        return false;
    }

    @Override
    public void setDirection(BlockFace face, boolean isOnSlope) {
        if (face.getModX() != 0 && face.getModZ() != 0) {
            throw new IllegalArgumentException("Detector rails and powered rails cannot be set on a curve!");
        }
        boolean flag = hasBit(0x8);
        super.setDirection(face, isOnSlope);
        setBit(0x8, flag);
    }

    @Override
    public ExtendedRails clone() {
        return (ExtendedRails) super.clone();
    }
}
