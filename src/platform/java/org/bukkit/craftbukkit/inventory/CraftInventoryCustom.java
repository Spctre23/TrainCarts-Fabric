package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.SimpleContainer;
import org.bukkit.Location;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;

/** Inventory created by a plugin */
public class CraftInventoryCustom extends CraftInventory {
    private final InventoryHolder owner;
    private final String title;

    public CraftInventoryCustom(InventoryHolder owner, int size, String title) {
        super(new SimpleContainer(size));
        this.owner = owner;
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public InventoryHolder getHolder() {
        return owner;
    }

    @Override
    public InventoryType getType() {
        return InventoryType.CHEST;
    }

    @Override
    public Location getLocation() {
        return null;
    }
}
