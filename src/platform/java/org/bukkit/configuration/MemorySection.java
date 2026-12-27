package org.bukkit.configuration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Stores sections as nested maps */
public class MemorySection implements ConfigurationSection {
    protected final Map<String, Object> map = new LinkedHashMap<>();
    private final Map<String, Object> defaults;
    private final String path;

    protected MemorySection() {
        this(new LinkedHashMap<>(), "");
    }

    private MemorySection(Map<String, Object> defaults, String path) {
        this.defaults = defaults;
        this.path = path;
    }

    protected final Map<String, Object> getDefaultValues() {
        return defaults;
    }

    /** Fills this section with the contents of a (nested) map */
    protected final void load(Map<?, ?> values) {
        for (Map.Entry<?, ?> entry : values.entrySet()) {
            String key = String.valueOf(entry.getKey());
            if (entry.getValue() instanceof Map<?, ?> child) {
                MemorySection section = new MemorySection(defaults, path + key + ".");
                section.load(child);
                map.put(key, section);
            } else {
                map.put(key, entry.getValue());
            }
        }
    }

    protected final Map<String, Object> toMap() {
        Map<String, Object> result = new LinkedHashMap<>();
        map.forEach((key, value) -> result.put(key, value instanceof MemorySection section ? section.toMap() : value));
        return result;
    }

    @Override
    public Set<String> getKeys(boolean deep) {
        return new LinkedHashSet<>(getValues(deep).keySet());
    }

    @Override
    public Map<String, Object> getValues(boolean deep) {
        Map<String, Object> result = new LinkedHashMap<>();
        map.forEach((key, value) -> {
            result.put(key, value);
            if (deep && value instanceof MemorySection section) {
                section.getValues(true).forEach((k, v) -> result.put(key + "." + k, v));
            }
        });
        return result;
    }

    @Override
    public boolean contains(String path) {
        return get(path) != null;
    }

    @Override
    public boolean isSet(String path) {
        return find(path) != null;
    }

    private Object find(String path) {
        int index = path.indexOf('.');
        if (index == -1) {
            return map.get(path);
        }
        return map.get(path.substring(0, index)) instanceof MemorySection section ? section.find(path.substring(index + 1)) : null;
    }

    @Override
    public Object get(String path) {
        return get(path, defaults.get(this.path + path));
    }

    @Override
    public Object get(String path, Object def) {
        Object value = find(path);
        return value == null ? def : value;
    }

    @Override
    public void set(String path, Object value) {
        int index = path.indexOf('.');
        if (index != -1) {
            String key = path.substring(0, index);
            if (!(map.get(key) instanceof MemorySection) && value != null) {
                map.put(key, new MemorySection(defaults, this.path + key + "."));
            }
            if (map.get(key) instanceof MemorySection section) {
                section.set(path.substring(index + 1), value);
            }
        } else if (value == null) {
            map.remove(path);
        } else {
            map.put(path, value);
        }
    }

    @Override
    public ConfigurationSection createSection(String path) {
        MemorySection section = new MemorySection(defaults, this.path + path + ".");
        set(path, section);
        return section;
    }

    @Override
    public ConfigurationSection getConfigurationSection(String path) {
        return find(path) instanceof ConfigurationSection section ? section : null;
    }

    @Override
    public void addDefault(String path, Object value) {
        defaults.put(this.path + path, value);
    }

    @Override
    public String getString(String path) {
        Object value = get(path);
        return value == null ? null : value.toString();
    }

    @Override
    public String getString(String path, String def) {
        return get(path, def) instanceof Object value ? value.toString() : null;
    }

    @Override
    public int getInt(String path) {
        return get(path) instanceof Number number ? number.intValue() : 0;
    }

    @Override
    public int getInt(String path, int def) {
        return get(path, def) instanceof Number number ? number.intValue() : def;
    }

    @Override
    public double getDouble(String path, double def) {
        return get(path, def) instanceof Number number ? number.doubleValue() : def;
    }

    @Override
    public boolean getBoolean(String path) {
        return get(path) instanceof Boolean value && value;
    }

    @Override
    public boolean getBoolean(String path, boolean def) {
        return get(path, def) instanceof Boolean value ? value : def;
    }

    @Override
    public List<?> getList(String path) {
        return get(path) instanceof List<?> list ? list : null;
    }

    @Override
    public List<String> getStringList(String path) {
        List<String> result = new ArrayList<>();
        if (get(path) instanceof List<?> list) {
            for (Object value : list) {
                result.add(String.valueOf(value));
            }
        }
        return result;
    }
}
