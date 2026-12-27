package org.bukkit.block;

import org.bukkit.Location;
import org.bukkit.inventory.DoubleChestInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class DoubleChest implements InventoryHolder {
    private final DoubleChestInventory inventory;

    public DoubleChest(DoubleChestInventory chest) {
        inventory = chest;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public InventoryHolder getLeftSide() {
        return inventory.getLeftSide().getHolder();
    }

    public InventoryHolder getRightSide() {
        return inventory.getRightSide().getHolder();
    }

    /** Middle of the two chests */
    public Location getLocation() {
        Location left = inventory.getLeftSide().getLocation();
        Location right = inventory.getRightSide().getLocation();
        return new Location(left.getWorld(), 0.5 * (left.getX() + right.getX()), 0.5 * (left.getY() + right.getY()), 0.5 * (left.getZ() + right.getZ()));
    }
}
