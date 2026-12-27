package com.bergerkiller.bukkit.tc.fabric.bridge;

import org.bukkit.craftbukkit.CraftWorld;

/** Implemented by server levels. The method names are those of CraftBukkit, as used by BKCommonLib. */
public interface LevelBridge {
    CraftWorld getWorld();
}
