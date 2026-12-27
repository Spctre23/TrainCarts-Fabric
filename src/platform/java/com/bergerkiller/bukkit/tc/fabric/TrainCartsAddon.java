package com.bergerkiller.bukkit.tc.fabric;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entrypoint of mods that are an add-on of TrainCarts. Is declared in the fabric.mod.json of the add-on:
 * <pre>
 * "entrypoints": { "traincarts-addon": ["com.example.MyAddon"] },
 * "depends": { "traincarts-addon-api": "*" }
 * </pre>
 * All mods share a single namespace for resources. So, the plugin must override
 * {@link JavaPlugin#getPluginConfigName()} with a name for its plugin.yml that no other mod uses.
 */
@FunctionalInterface
public interface TrainCartsAddon {
    String ENTRYPOINT = "traincarts-addon";

    /**
     * Creates the plugin. Called every time a server is started. The onLoad() of the plugin is called before
     * TrainCarts is enabled, and the onEnable() after.
     */
    JavaPlugin createPlugin();
}
