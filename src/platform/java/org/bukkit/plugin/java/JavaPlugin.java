package org.bukkit.plugin.java;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Base class of the TrainCarts and BKCommonLib plugins, and of add-ons. There is no class loader per plugin. Files are stored in config/&lt;plugin name&gt;.
 */
public abstract class JavaPlugin implements Plugin {
    private final PluginDescriptionFile description;
    private final File dataFolder;
    private final Logger logger;
    private boolean enabled = false;

    public JavaPlugin() {
        try (InputStream stream = getResource("plugin.yml")) {
            this.description = new PluginDescriptionFile(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read plugin.yml of " + getClass().getName(), e);
        }
        this.dataFolder = FabricLoader.getInstance().getConfigDir().resolve(description.getName()).toFile();
        this.logger = org.bukkit.craftbukkit.util.LoggerBridge.create(description.getName());
    }

    /** Gets the loaded plugin that is an instance of the class */
    public static <T extends JavaPlugin> T getPlugin(Class<T> type) {
        for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            if (type.isInstance(plugin)) {
                return type.cast(plugin);
            }
        }
        throw new IllegalStateException("Plugin " + type.getName() + " is not loaded");
    }

    /**
     * Name of the resource that stores the plugin.yml. The resources of all mods share a single namespace, so
     * add-ons must override this. Is called before the fields of the plugin are initialized.
     */
    protected String getPluginConfigName() {
        return getClass().getName().startsWith("com.bergerkiller.bukkit.common.") ? "bkcommonlib.plugin.yml" : "plugin.yml";
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) {
                onEnable();
            } else {
                onDisable();
            }
        }
    }

    @Override
    public final File getDataFolder() {
        return dataFolder;
    }

    @Override
    public final PluginDescriptionFile getDescription() {
        return description;
    }

    @Override
    public InputStream getResource(String filename) {
        return JavaPlugin.class.getClassLoader().getResourceAsStream(filename.equals("plugin.yml") ? getPluginConfigName() : filename);
    }

    @Override
    public final Server getServer() {
        return Bukkit.getServer();
    }

    @Override
    public final boolean isEnabled() {
        return enabled;
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    @Override
    public final String getName() {
        return description.getName();
    }

    protected final ClassLoader getClassLoader() {
        return getClass().getClassLoader();
    }

    public PluginCommand getCommand(String name) {
        return getServer().getPluginCommand(name);
    }

    @Override
    public void onLoad() {
    }

    @Override
    public void onEnable() {
    }

    @Override
    public void onDisable() {
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public final int hashCode() {
        return getName().hashCode();
    }

    @Override
    public final boolean equals(Object o) {
        return this == o;
    }

    @Override
    public String toString() {
        return description.getFullName();
    }
}
