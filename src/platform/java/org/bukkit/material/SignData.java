package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

/** Standing (or hanging from a pole) blocks that can have 16 rotations, and their variant attached to a wall */
abstract class SignData extends MaterialData implements Attachable {
    private static final BlockFace[] ROTATIONS = {
            BlockFace.SOUTH, BlockFace.SOUTH_SOUTH_WEST, BlockFace.SOUTH_WEST, BlockFace.WEST_SOUTH_WEST,
            BlockFace.WEST, BlockFace.WEST_NORTH_WEST, BlockFace.NORTH_WEST, BlockFace.NORTH_NORTH_WEST,
            BlockFace.NORTH, BlockFace.NORTH_NORTH_EAST, BlockFace.NORTH_EAST, BlockFace.EAST_NORTH_EAST,
            BlockFace.EAST, BlockFace.EAST_SOUTH_EAST, BlockFace.SOUTH_EAST, BlockFace.SOUTH_SOUTH_EAST
    };
    private static final BlockFace[] WALL = {null, null, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST};

    SignData(Material type, byte data) {
        super(type, data);
    }

    abstract boolean isOnWall();

    @Override
    public BlockFace getAttachedFace() {
        return isOnWall() ? getFacing().getOppositeFace() : BlockFace.DOWN;
    }

    @Override
    public BlockFace getFacing() {
        if (isOnWall()) {
            int data = getData() & 0x7;
            return data >= 2 && data < WALL.length ? WALL[data] : BlockFace.NORTH;
        }
        return ROTATIONS[getData() & 0xF];
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        BlockFace[] faces = isOnWall() ? WALL : ROTATIONS;
        for (int i = 0; i < faces.length; i++) {
            if (faces[i] == face) {
                setData((byte) i);
                return;
            }
        }
    }
}
