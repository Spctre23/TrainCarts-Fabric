package org.bukkit.configuration.file;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.MemorySection;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

/** Basic YAML configuration. TrainCarts uses the FileConfiguration of BKCommonLib for its own files. */
public class YamlConfiguration extends MemorySection {
    private final YamlConfigurationOptions options = new YamlConfigurationOptions(this);

    public YamlConfiguration() {
    }

    public YamlConfigurationOptions options() {
        return options;
    }

    public void loadFromString(String contents) throws InvalidConfigurationException {
        map.clear();
        try {
            if (new Yaml(new SafeConstructor(new LoaderOptions())).load(contents) instanceof Map<?, ?> values) {
                load(values);
            }
        } catch (YAMLException ex) {
            throw new InvalidConfigurationException("Invalid YAML", ex);
        }
    }

    public void load(File file) throws IOException, InvalidConfigurationException {
        loadFromString(Files.readString(file.toPath(), StandardCharsets.UTF_8));
    }

    public void load(Reader reader) throws IOException, InvalidConfigurationException {
        StringBuilder contents = new StringBuilder();
        char[] buffer = new char[4096];
        for (int count; (count = reader.read(buffer)) != -1;) {
            contents.append(buffer, 0, count);
        }
        loadFromString(contents.toString());
    }

    public String saveToString() {
        Map<String, Object> values = new LinkedHashMap<>();
        if (options.copyDefaults()) {
            YamlConfiguration copy = new YamlConfiguration();
            getDefaultValues().forEach(copy::set);
            getValues(true).forEach((key, value) -> {
                if (!(value instanceof MemorySection)) {
                    copy.set(key, value);
                }
            });
            values.putAll(copy.toMap());
        } else {
            values.putAll(toMap());
        }
        DumperOptions dumperOptions = new DumperOptions();
        dumperOptions.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        String header = options.header() == null ? "" : "# " + options.header().stripTrailing().replace("\n", "\n# ") + "\n";
        return header + (values.isEmpty() ? "" : new Yaml(new YamlRepresenter(dumperOptions), dumperOptions).dump(values));
    }

    public void save(File file) throws IOException {
        if (file.getAbsoluteFile().getParentFile() != null) {
            Files.createDirectories(file.getAbsoluteFile().getParentFile().toPath());
        }
        Files.writeString(file.toPath(), saveToString(), StandardCharsets.UTF_8);
    }

    public static YamlConfiguration loadConfiguration(File file) {
        YamlConfiguration config = new YamlConfiguration();
        if (file.exists()) {
            try {
                config.load(file);
            } catch (IOException | InvalidConfigurationException ex) {
                Bukkit.getLogger().log(Level.SEVERE, "Cannot load " + file, ex);
            }
        }
        return config;
    }
}
