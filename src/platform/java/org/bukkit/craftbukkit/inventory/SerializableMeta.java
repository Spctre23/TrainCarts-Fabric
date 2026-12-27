package org.bukkit.craftbukkit.inventory;

import java.util.Map;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.inventory.meta.ItemMeta;

/** Loads item meta from configuration */
@SerializableAs("ItemMeta")
public final class SerializableMeta implements ConfigurationSerializable {

    private SerializableMeta() {
    }

    public static ItemMeta deserialize(Map<String, Object> map) {
        return CraftMetaItem.deserialize(map);
    }

    @Override
    public Map<String, Object> serialize() {
        throw new UnsupportedOperationException();
    }
}
