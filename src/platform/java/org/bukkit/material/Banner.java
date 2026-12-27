package org.bukkit.material;

import org.bukkit.Material;

public class Banner extends SignData {
    public Banner() {
        this(Material.LEGACY_STANDING_BANNER, (byte) 0);
    }

    public Banner(Material type, byte data) {
        super(type, data);
    }

    @Override
    boolean isOnWall() {
        return getItemType() == Material.LEGACY_WALL_BANNER;
    }

    @Override
    public Banner clone() {
        return (Banner) super.clone();
    }
}
