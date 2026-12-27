package org.bukkit.metadata;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.plugin.Plugin;

/** Stores the metadata values of all {@link Metadatable} objects */
public final class MetadataStore {
    private static final Map<Object, Map<String, Map<Plugin, MetadataValue>>> VALUES = new HashMap<>();

    private MetadataStore() {
    }

    static synchronized void set(Object owner, String key, MetadataValue value) {
        VALUES.computeIfAbsent(owner, k -> new HashMap<>()).computeIfAbsent(key, k -> new LinkedHashMap<>()).put(value.getOwningPlugin(), value);
    }

    static synchronized List<MetadataValue> get(Object owner, String key) {
        Map<String, Map<Plugin, MetadataValue>> values = VALUES.get(owner);
        Map<Plugin, MetadataValue> byPlugin = values == null ? null : values.get(key);
        return byPlugin == null ? List.of() : List.copyOf(byPlugin.values());
    }

    static synchronized void remove(Object owner, String key, Plugin plugin) {
        Map<String, Map<Plugin, MetadataValue>> values = VALUES.get(owner);
        Map<Plugin, MetadataValue> byPlugin = values == null ? null : values.get(key);
        if (byPlugin != null && byPlugin.remove(plugin) != null && byPlugin.isEmpty()) {
            values.remove(key);
            if (values.isEmpty()) {
                VALUES.remove(owner);
            }
        }
    }

    /** Releases everything stored for an object that ceases to exist */
    public static synchronized void removeAll(Object owner) {
        VALUES.remove(owner);
    }

    public static synchronized void clear() {
        VALUES.clear();
    }
}
