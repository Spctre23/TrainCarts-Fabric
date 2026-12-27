package org.bukkit;

public enum WorldType {
    NORMAL, FLAT, LARGE_BIOMES, AMPLIFIED;

    public String getName() {
        return this == NORMAL ? "DEFAULT" : name();
    }
}
