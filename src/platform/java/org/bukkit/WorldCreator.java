package org.bukkit;

public class WorldCreator {
    private final String name;

    public WorldCreator(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    /** Fabric has no API to load additional worlds at runtime. Returns the world if it is already loaded. */
    public World createWorld() {
        return Bukkit.getWorld(name);
    }
}
