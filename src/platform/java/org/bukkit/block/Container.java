package org.bukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public interface Container extends TileState, InventoryHolder {
    /** Inventory of the block. Is a snapshot when the block is not placed. */
    @Override
    Inventory getInventory();
}
