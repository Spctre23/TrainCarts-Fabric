package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

/** Item of a block that has a block entity */
public class CraftMetaBlockState extends CraftMetaItem implements BlockStateMeta {

    protected CraftMetaBlockState(ItemStack data) {
        super(data);
    }

    @Override
    public boolean hasBlockState() {
        return data.has(DataComponents.BLOCK_ENTITY_DATA) || data.hasNonDefault(DataComponents.CONTAINER);
    }
}
