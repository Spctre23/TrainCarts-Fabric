package org.bukkit.configuration.file;

import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.representer.Representer;

/** Writes ConfigurationSerializable objects as a map with a '==' key that stores the type */
public class YamlRepresenter extends Representer {
    public YamlRepresenter() {
        this(new DumperOptions());
    }

    public YamlRepresenter(DumperOptions options) {
        super(options);
        this.multiRepresenters.put(ConfigurationSection.class, data -> representData(((ConfigurationSection) data).getValues(false)));
        this.multiRepresenters.put(ConfigurationSerializable.class, this::representSerializable);
        // Enum constants are written as text
        this.multiRepresenters.put(Enum.class, data -> representData(((Enum<?>) data).name()));
    }

    private Node representSerializable(Object data) {
        ConfigurationSerializable serializable = (ConfigurationSerializable) data;
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(ConfigurationSerialization.SERIALIZED_TYPE_KEY, ConfigurationSerialization.getAlias(serializable.getClass()));
        values.putAll(serializable.serialize());
        return representData(values);
    }
}
