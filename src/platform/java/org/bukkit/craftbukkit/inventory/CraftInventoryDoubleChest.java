package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.CompoundContainer;
import org.bukkit.Location;
import org.bukkit.block.DoubleChest;
import org.bukkit.inventory.DoubleChestInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class CraftInventoryDoubleChest extends CraftInventory implements DoubleChestInventory {
    private final CraftInventory left;
    private final CraftInventory right;

    public CraftInventoryDoubleChest(CompoundContainer container) {
        super(container);
        this.left = new CraftInventory(container.container1);
        this.right = new CraftInventory(container.container2);
    }

    @Override
    public Inventory getLeftSide() {
        return left;
    }

    @Override
    public Inventory getRightSide() {
        return right;
    }

    @Override
    public InventoryHolder getHolder() {
        return new DoubleChest(this);
    }

    @Override
    public Location getLocation() {
        return left.getLocation();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftInventoryDoubleChest other && other.left.equals(left) && other.right.equals(right);
    }

    @Override
    public int hashCode() {
        return left.hashCode() * 31 + right.hashCode();
    }
}
