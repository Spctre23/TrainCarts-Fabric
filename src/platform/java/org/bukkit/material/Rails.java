package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

/** Rails block. The direction of slopes is upwards, the direction of curves is the corner of the block that is curved around. */
public class Rails extends MaterialData {
    public Rails() {
        this(Material.LEGACY_RAILS);
    }

    public Rails(Material type) {
        super(type);
    }

    public Rails(Material type, byte data) {
        super(type, data);
    }

    /** Metadata without the powered flag of powered types of rails */
    protected byte getShapeData() {
        return getData();
    }

    public boolean isOnSlope() {
        int shape = getShapeData();
        return shape >= 0x2 && shape <= 0x5;
    }

    public boolean isCurve() {
        int shape = getShapeData();
        return shape >= 0x6 && shape <= 0x9;
    }

    public BlockFace getDirection() {
        return switch (getShapeData()) {
            case 0x1, 0x2 -> BlockFace.EAST;
            case 0x3 -> BlockFace.WEST;
            case 0x4 -> BlockFace.NORTH;
            case 0x6 -> BlockFace.NORTH_WEST;
            case 0x7 -> BlockFace.NORTH_EAST;
            case 0x8 -> BlockFace.SOUTH_EAST;
            case 0x9 -> BlockFace.SOUTH_WEST;
            default -> BlockFace.SOUTH;
        };
    }

    public void setDirection(BlockFace face, boolean isOnSlope) {
        int shape = switch (face) {
            case EAST -> isOnSlope ? 0x2 : 0x1;
            case WEST -> isOnSlope ? 0x3 : 0x1;
            case NORTH -> isOnSlope ? 0x4 : 0x0;
            case SOUTH -> isOnSlope ? 0x5 : 0x0;
            case NORTH_WEST -> 0x6;
            case NORTH_EAST -> 0x7;
            case SOUTH_EAST -> 0x8;
            case SOUTH_WEST -> 0x9;
            default -> -1;
        };
        if (shape != -1) {
            setData((byte) shape);
        }
    }

    @Override
    public Rails clone() {
        return (Rails) super.clone();
    }
}
