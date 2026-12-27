package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

/** Block of which (part of) the metadata is an index into a list of facing directions */
abstract class FacingData extends MaterialData implements Directional {
    private final int mask;
    private final BlockFace[] faces;

    /** @param faces Facing for every metadata value, null if the value is not used */
    FacingData(Material type, byte data, int mask, BlockFace... faces) {
        super(type, data);
        this.mask = mask;
        this.faces = faces;
    }

    @Override
    public BlockFace getFacing() {
        int index = getData() & mask;
        BlockFace face = index < faces.length ? faces[index] : null;
        return face == null ? faces[faces.length - 1] : face;
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        for (int i = 0; i < faces.length; i++) {
            if (faces[i] == face) {
                setData((byte) ((getData() & ~mask) | i));
                return;
            }
        }
    }

    @Override
    public FacingData clone() {
        return (FacingData) super.clone();
    }
}
