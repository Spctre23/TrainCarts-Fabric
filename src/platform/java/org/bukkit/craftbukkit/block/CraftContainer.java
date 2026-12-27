package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;

/** Block with an inventory. The inventory is the live inventory of the block. */
public class CraftContainer<T extends BaseContainerBlockEntity> extends CraftBlockEntityState<T> implements Container {

    public CraftContainer(Block block, T blockEntity) {
        super(block, blockEntity);
    }

    @Override
    public Inventory getInventory() {
        return new CraftInventory(getBlockEntity());
    }
}
