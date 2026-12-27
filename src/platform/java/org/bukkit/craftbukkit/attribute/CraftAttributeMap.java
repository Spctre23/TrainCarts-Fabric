package org.bukkit.craftbukkit.attribute;

import net.minecraft.world.entity.ai.attributes.AttributeMap;

/** Refers to the attributes of an entity. BKCommonLib replaces it when resetting the attributes. */
public class CraftAttributeMap {
    private final AttributeMap handle;

    public CraftAttributeMap(AttributeMap handle) {
        this.handle = handle;
    }

    public AttributeMap getHandle() {
        return handle;
    }
}
