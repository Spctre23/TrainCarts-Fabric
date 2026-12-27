package org.bukkit.potion;

import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

/** Potion effect. Only keeps the serialized information. */
@SerializableAs("PotionEffect")
public class PotionEffect implements ConfigurationSerializable {
    private final Map<String, Object> values;

    public PotionEffect(Map<String, Object> map) {
        this.values = new LinkedHashMap<>(map);
        this.values.remove("==");
    }

    @Override
    public Map<String, Object> serialize() {
        return new LinkedHashMap<>(values);
    }
}
