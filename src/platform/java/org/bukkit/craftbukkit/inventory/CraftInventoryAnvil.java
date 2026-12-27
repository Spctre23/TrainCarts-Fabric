package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.AnvilMenu;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;

public class CraftInventoryAnvil extends CraftInventory implements AnvilInventory {
    private final AnvilMenu menu;

    public CraftInventoryAnvil(AnvilMenu menu) {
        super(menu.getSlot(0).container);
        this.menu = menu;
    }

    public AnvilMenu getMenu() {
        return menu;
    }

    private Container resultInventory() {
        return menu.getSlot(2).container;
    }

    @Override
    public int getSize() {
        return 3;
    }

    @Override
    public ItemStack getItem(int index) {
        return index < 2 ? super.getItem(index) : CraftItemStack.asInventoryItem(resultInventory().getItem(0));
    }

    @Override
    public void setItem(int index, ItemStack item) {
        if (index < 2) {
            super.setItem(index, item);
        } else {
            resultInventory().setItem(0, CraftItemStack.asNMSCopy(item));
        }
    }

    @Override
    public InventoryType getType() {
        return InventoryType.ANVIL;
    }
}
