package org.bukkit.material;

import org.bukkit.Material;

public class Sign extends SignData {
    public Sign() {
        this(Material.LEGACY_SIGN_POST, (byte) 0);
    }

    public Sign(Material type, byte data) {
        super(type, data);
    }

    public Sign(Material type) {
        super(type, (byte) 0);
    }

    public boolean isWallSign() {
        return getItemType() == Material.LEGACY_WALL_SIGN;
    }

    @Override
    boolean isOnWall() {
        return isWallSign();
    }

    @Override
    public Sign clone() {
        return (Sign) super.clone();
    }
}
