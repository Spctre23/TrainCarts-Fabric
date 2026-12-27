package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public class Door extends MaterialData implements Directional {
    public Door() {
        this(Material.LEGACY_WOODEN_DOOR, (byte) 0);
    }

    public Door(Material type, byte data) {
        super(type, data);
    }

    public boolean isTopHalf() {
        return hasBit(0x8);
    }

    public boolean isOpen() {
        return hasBit(0x4);
    }

    public void setOpen(boolean open) {
        setBit(0x4, open);
    }

    @Override
    public BlockFace getFacing() {
        return switch (getData() & 0x3) {
            case 0x0 -> BlockFace.WEST;
            case 0x1 -> BlockFace.NORTH;
            case 0x2 -> BlockFace.EAST;
            default -> BlockFace.SOUTH;
        };
    }

    @Override
    public void setFacingDirection(BlockFace face) {
        int direction = switch (face) {
            case NORTH -> 0x1;
            case EAST -> 0x2;
            case SOUTH -> 0x3;
            default -> 0x0;
        };
        setData((byte) ((getData() & ~0x3) | direction));
    }

    @Override
    public Door clone() {
        return (Door) super.clone();
    }
}
