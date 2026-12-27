package org.bukkit.event;

/** Order in which handlers are called, from first (LOWEST) to last (MONITOR) */
public enum EventPriority {
    LOWEST, LOW, NORMAL, HIGH, HIGHEST, MONITOR;

    public int getSlot() {
        return ordinal();
    }
}
