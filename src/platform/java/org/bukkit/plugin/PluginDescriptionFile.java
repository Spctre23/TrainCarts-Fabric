package org.bukkit.plugin;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/** The information stored in plugin.yml */
public final class PluginDescriptionFile {
    private final Map<?, ?> config;
    private final String name;
    private Map<String, Map<String, Object>> commands;

    @SuppressWarnings("unchecked")
    public PluginDescriptionFile(InputStream stream) {
        this.config = new Yaml(new SafeConstructor(new LoaderOptions())).load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        this.name = config.get("name").toString().replace(' ', '_');
        this.commands = config.get("commands") instanceof Map<?, ?> map ? (Map<String, Map<String, Object>>) map : Collections.emptyMap();
    }

    private List<String> getList(String key) {
        return config.get(key) instanceof List<?> list ? list.stream().map(String::valueOf).toList() : Collections.emptyList();
    }

    private String getString(String key) {
        return config.get(key) == null ? null : config.get(key).toString();
    }

    public String getName() {
        return name;
    }

    public String getFullName() {
        return name + " v" + getVersion();
    }

    public String getVersion() {
        return getString("version");
    }

    public String getMain() {
        return getString("main");
    }

    public String getDescription() {
        return getString("description");
    }

    public String getPrefix() {
        return getString("prefix");
    }

    public List<String> getAuthors() {
        return getList("authors");
    }

    public List<String> getDepend() {
        return getList("depend");
    }

    public List<String> getSoftDepend() {
        return getList("softdepend");
    }

    public List<String> getProvides() {
        return getList("provides");
    }

    public Map<String, Map<String, Object>> getCommands() {
        return commands;
    }
}
