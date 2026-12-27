package org.bukkit;

import java.util.Locale;

import org.bukkit.plugin.Plugin;

/** A namespace:key resource name */
public final class NamespacedKey {
    public static final String MINECRAFT = "minecraft";

    private final String namespace;
    private final String key;

    public NamespacedKey(String namespace, String key) {
        if (!isValid(namespace, false) || !isValid(key, true)) {
            throw new IllegalArgumentException("Invalid key: " + namespace + ":" + key);
        }
        this.namespace = namespace;
        this.key = key;
    }

    public NamespacedKey(Plugin plugin, String key) {
        this(plugin.getName().toLowerCase(Locale.ROOT), key.toLowerCase(Locale.ROOT));
    }

    private static boolean isValid(String text, boolean path) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '_' || c == '-' || (path && c == '/'))) {
                return false;
            }
        }
        return !text.isEmpty();
    }

    public String getNamespace() {
        return namespace;
    }

    public String getKey() {
        return key;
    }

    public static NamespacedKey minecraft(String key) {
        return new NamespacedKey(MINECRAFT, key);
    }

    public static NamespacedKey fromString(String string) {
        int index = string.indexOf(':');
        String namespace = index <= 0 ? MINECRAFT : string.substring(0, index);
        String key = string.substring(index + 1);
        return isValid(namespace, false) && isValid(key, true) ? new NamespacedKey(namespace, key) : null;
    }

    @Override
    public int hashCode() {
        return 31 * namespace.hashCode() + key.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof NamespacedKey other && other.namespace.equals(namespace) && other.key.equals(key);
    }

    @Override
    public String toString() {
        return namespace + ":" + key;
    }
}
