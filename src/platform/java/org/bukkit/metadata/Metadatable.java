package org.bukkit.metadata;

import java.util.List;

import org.bukkit.plugin.Plugin;

/** Objects to which plugins can attach (non-persistent) information. By default this is stored in a shared store. */
public interface Metadatable {
    /** Uniquely identifies this object, for as long as it exists */
    Object getMetadataKey();

    default void setMetadata(String metadataKey, MetadataValue newMetadataValue) {
        MetadataStore.set(getMetadataKey(), metadataKey, newMetadataValue);
    }

    default List<MetadataValue> getMetadata(String metadataKey) {
        return MetadataStore.get(getMetadataKey(), metadataKey);
    }

    default boolean hasMetadata(String metadataKey) {
        return !getMetadata(metadataKey).isEmpty();
    }

    default void removeMetadata(String metadataKey, Plugin owningPlugin) {
        MetadataStore.remove(getMetadataKey(), metadataKey, owningPlugin);
    }
}
