package org.bukkit.configuration.file;

public class YamlConfigurationOptions {
    private final YamlConfiguration configuration;
    private boolean copyDefaults = false;
    private String header = null;

    protected YamlConfigurationOptions(YamlConfiguration configuration) {
        this.configuration = configuration;
    }

    public YamlConfiguration configuration() {
        return configuration;
    }

    public boolean copyDefaults() {
        return copyDefaults;
    }

    public YamlConfigurationOptions copyDefaults(boolean value) {
        this.copyDefaults = value;
        return this;
    }

    public String header() {
        return header;
    }

    public YamlConfigurationOptions header(String value) {
        this.header = value;
        return this;
    }
}
