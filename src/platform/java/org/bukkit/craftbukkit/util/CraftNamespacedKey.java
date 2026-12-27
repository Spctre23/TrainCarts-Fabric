package org.bukkit.craftbukkit.util;

import net.minecraft.resources.Identifier;
import org.bukkit.NamespacedKey;

public final class CraftNamespacedKey {

    private CraftNamespacedKey() {
    }

    public static NamespacedKey fromMinecraft(Identifier key) {
        return new NamespacedKey(key.getNamespace(), key.getPath());
    }

    public static Identifier toMinecraft(NamespacedKey key) {
        return Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey());
    }
}
