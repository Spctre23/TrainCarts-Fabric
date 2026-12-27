package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

/** Directional block that faces away from the block it is attached to */
abstract class AttachedData extends FacingData implements Attachable {
    AttachedData(Material type, byte data, int mask, BlockFace... faces) {
        super(type, data, mask, faces);
    }

    @Override
    public BlockFace getAttachedFace() {
        return getFacing().getOppositeFace();
    }

    @Override
    public AttachedData clone() {
        return (AttachedData) super.clone();
    }
}
