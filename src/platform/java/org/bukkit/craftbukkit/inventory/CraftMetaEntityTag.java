package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;

/** BKCommonLib checks for this type to detect a bug of CraftBukkit. Items on this server never use it. */
public class CraftMetaEntityTag extends CraftMetaItem {
    TypedEntityData<EntityType<?>> entityTag;

    protected CraftMetaEntityTag(ItemStack data) {
        super(data);
    }
}
