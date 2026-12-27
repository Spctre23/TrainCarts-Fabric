package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

/** The first slot is the result, the others are the ingredients */
public class CraftInventoryCrafting extends CraftInventory implements CraftingInventory {
    private final Container resultInventory;

    public CraftInventoryCrafting(CraftingContainer inventory, Container resultInventory) {
        super(inventory);
        this.resultInventory = resultInventory;
    }

    @Override
    public int getSize() {
        return resultInventory.getContainerSize() + inventory.getContainerSize();
    }

    @Override
    public ItemStack getItem(int index) {
        int results = resultInventory.getContainerSize();
        return CraftItemStack.asInventoryItem(index < results ? resultInventory.getItem(index) : inventory.getItem(index - results));
    }

    @Override
    public void setItem(int index, ItemStack item) {
        int results = resultInventory.getContainerSize();
        if (index < results) {
            resultInventory.setItem(index, CraftItemStack.asNMSCopy(item));
        } else {
            inventory.setItem(index - results, CraftItemStack.asNMSCopy(item));
        }
    }

    @Override
    public boolean isEmpty() {
        return inventory.isEmpty() && resultInventory.isEmpty();
    }
}
