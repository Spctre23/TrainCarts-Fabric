package org.bukkit.material;

import org.bukkit.DyeColor;
import org.bukkit.Material;

public class Wool extends MaterialData {
    public Wool() {
        this(Material.LEGACY_WOOL, (byte) 0);
    }

    public Wool(Material type, byte data) {
        super(type, data);
    }

    public DyeColor getColor() {
        return DyeColor.getByWoolData(getData());
    }

    public void setColor(DyeColor color) {
        setData(color.getWoolData());
    }

    @Override
    public Wool clone() {
        return (Wool) super.clone();
    }
}
