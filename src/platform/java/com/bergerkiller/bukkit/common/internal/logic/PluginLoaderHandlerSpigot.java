package com.bergerkiller.bukkit.common.internal.logic;

import java.util.List;

import org.bukkit.plugin.Plugin;

/**
 * Replaces the class of BKCommonLib. There is a single class loader for everything in the mod,
 * so there is no access between class loaders to set up.
 */
class PluginLoaderHandlerSpigot extends PluginLoaderHandler {

    public PluginLoaderHandlerSpigot(Plugin plugin, String pluginConfigText) {
        super(plugin, pluginConfigText);
    }

    @Override
    public void bootstrap() {
    }

    @Override
    public void onPluginLoaded(Plugin plugin) {
    }

    @Override
    public void addAccessToClassloader(Plugin plugin) {
    }

    @Override
    public void addAccessToClassloaders(List<String> pluginNames) {
    }
}
