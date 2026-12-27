package org.bukkit.enchantments;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;

/** Identifies an enchantment. Enchantments are defined by data packs, there is one instance for every key. */
public final class Enchantment implements Keyed {
    private static final Map<NamespacedKey, Enchantment> BY_KEY = new ConcurrentHashMap<>();

    public static final Enchantment KNOCKBACK = getByKey(NamespacedKey.minecraft("knockback"));
    public static final Enchantment ARROW_DAMAGE = getByKey(NamespacedKey.minecraft("power"));
    public static final Enchantment DURABILITY = getByKey(NamespacedKey.minecraft("unbreaking"));

    private final NamespacedKey key;

    private Enchantment(NamespacedKey key) {
        this.key = key;
    }

    @Override
    public NamespacedKey getKey() {
        return key;
    }

    public static Enchantment getByKey(NamespacedKey key) {
        return BY_KEY.computeIfAbsent(key, Enchantment::new);
    }

    @Override
    public String toString() {
        return "Enchantment[" + key + "]";
    }
}
