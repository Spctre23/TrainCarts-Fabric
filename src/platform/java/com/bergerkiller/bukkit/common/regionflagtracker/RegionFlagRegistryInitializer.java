package com.bergerkiller.bukkit.common.regionflagtracker;

import org.bukkit.entity.Player;

/**
 * Creates the flag registry. Called by {@link RegionFlagRegistry} using reflection.
 * Plugins can register and track flags, but as there is no WorldGuard no flag ever has a value.
 */
class RegionFlagRegistryInitializer {
    static RegionFlagRegistry initialize() {
        return new RegionFlagRegistry() {
            @Override
            public synchronized <T> RegionFlagTracker<T> track(Player player, RegionFlag<T> flag) {
                RegionFlagTracker<T> tracker = super.track(player, flag);
                // The value never changes, so there is no reason to remember the player
                trackers.values().remove(tracker);
                return tracker;
            }

            @Override
            protected void onFlagRegistered(RegisteredRegionFlag<?> flag) {
            }
        };
    }
}
