package org.bukkit.inventory;

public interface DoubleChestInventory extends Inventory {
    Inventory getLeftSide();

    Inventory getRightSide();
}
