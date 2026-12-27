package org.bukkit.block.banner;

import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

/** Banner pattern. Only keeps the serialized information. */
@SerializableAs("Pattern")
public class Pattern implements ConfigurationSerializable {
    private final Map<String, Object> values;

    public Pattern(Map<String, Object> map) {
        this.values = new LinkedHashMap<>(map);
        this.values.remove("==");
    }

    @Override
    public Map<String, Object> serialize() {
        return new LinkedHashMap<>(values);
    }
}
