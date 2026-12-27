package org.bukkit;

import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

/** Firework effect. Only keeps the serialized information. */
@SerializableAs("Firework")
public final class FireworkEffect implements ConfigurationSerializable {
    private final Map<String, Object> values;

    private FireworkEffect(Map<String, Object> values) {
        this.values = values;
    }

    public static ConfigurationSerializable deserialize(Map<String, Object> map) {
        Map<String, Object> values = new LinkedHashMap<>(map);
        values.remove("==");
        return new FireworkEffect(values);
    }

    @Override
    public Map<String, Object> serialize() {
        return new LinkedHashMap<>(values);
    }
}
