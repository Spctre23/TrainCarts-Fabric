package org.bukkit.craftbukkit;

import net.minecraft.server.level.ServerLevel;
import org.bukkit.Location;
import org.bukkit.WorldBorder;

public class CraftWorldBorder implements WorldBorder {
    private final ServerLevel level;

    public CraftWorldBorder(ServerLevel level) {
        this.level = level;
    }

    @Override
    public Location getCenter() {
        return new Location(CraftWorld.of(level), level.getWorldBorder().getCenterX(), 0.0, level.getWorldBorder().getCenterZ());
    }

    @Override
    public double getSize() {
        return level.getWorldBorder().getSize();
    }
}
