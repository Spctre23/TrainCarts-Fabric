package com.bergerkiller.bukkit.common.regionflagtracker;

import org.bukkit.plugin.Plugin;

/**
 * Takes the place of the implementation that stores flags in WorldGuard regions, which
 * is a Bukkit plugin. Flags are never set.
 */
public class RegionFlagRegistryBaseImpl {
    private static final RegionFlagRegistryBaseImpl INSTANCE = new RegionFlagRegistryBaseImpl();

    public static RegionFlagRegistryBaseImpl instance() {
        return INSTANCE;
    }

    public void enable(Plugin plugin) {
    }

    public void disable() {
    }
}
