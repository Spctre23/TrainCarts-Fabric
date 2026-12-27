package org.bukkit.craftbukkit.inventory.components;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.component.CustomModelData;
import org.bukkit.Color;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

/** Custom model data as saved in the item meta of Spigot and Paper servers */
@SerializableAs("CustomModelData")
public final class CraftCustomModelDataComponent implements ConfigurationSerializable {
    private final CustomModelData handle;

    public CraftCustomModelDataComponent(Map<String, Object> map) {
        List<Float> floats = new ArrayList<>();
        List<Boolean> flags = new ArrayList<>();
        List<String> strings = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        values(map, "floats").forEach(value -> floats.add(((Number) value).floatValue()));
        values(map, "flags").forEach(value -> flags.add(Boolean.valueOf(value.toString())));
        values(map, "strings").forEach(value -> strings.add(value.toString()));
        values(map, "colors").forEach(value -> colors.add(value instanceof Color color ? color.asRGB() : ((Number) value).intValue()));
        this.handle = new CustomModelData(floats, flags, strings, colors);
    }

    private static List<?> values(Map<String, Object> map, String key) {
        return map.get(key) instanceof List<?> list ? list : List.of();
    }

    public CustomModelData getHandle() {
        return handle;
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("floats", new ArrayList<>(handle.floats()));
        result.put("flags", new ArrayList<>(handle.flags()));
        result.put("strings", new ArrayList<>(handle.strings()));
        result.put("colors", handle.colors().stream().map(Color::fromRGB).toList());
        return result;
    }
}
