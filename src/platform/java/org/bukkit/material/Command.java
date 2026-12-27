package org.bukkit.material;

import org.bukkit.Material;

public class Command extends MaterialData implements Redstone {
    public Command() {
        this(Material.LEGACY_COMMAND, (byte) 0);
    }

    public Command(Material type, byte data) {
        super(type, data);
    }

    @Override
    public boolean isPowered() {
        return hasBit(0x1);
    }

    @Override
    public Command clone() {
        return (Command) super.clone();
    }
}
