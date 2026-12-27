package org.bukkit.inventory;

public interface FurnaceInventory extends Inventory {
    ItemStack getResult();

    ItemStack getFuel();

    ItemStack getSmelting();

    void setResult(ItemStack stack);

    void setFuel(ItemStack stack);

    void setSmelting(ItemStack stack);
}
