package org.bukkit.metadata;

import org.bukkit.plugin.Plugin;

public class FixedMetadataValue implements MetadataValue {
    private final Plugin owningPlugin;
    private final Object value;

    public FixedMetadataValue(Plugin owningPlugin, Object value) {
        this.owningPlugin = owningPlugin;
        this.value = value;
    }

    @Override
    public Object value() {
        return value;
    }

    @Override
    public Plugin getOwningPlugin() {
        return owningPlugin;
    }

    @Override
    public void invalidate() {
    }
}
