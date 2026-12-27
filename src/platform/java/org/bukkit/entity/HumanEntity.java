package org.bukkit.entity;

import org.bukkit.GameMode;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.inventory.PlayerInventory;

public interface HumanEntity extends LivingEntity, InventoryHolder {
    @Override
    PlayerInventory getInventory();

    MainHand getMainHand();

    InventoryView getOpenInventory();

    InventoryView openInventory(Inventory inventory);

    void closeInventory();

    ItemStack getItemOnCursor();

    void setItemOnCursor(ItemStack item);

    GameMode getGameMode();

    void setGameMode(GameMode mode);
}
