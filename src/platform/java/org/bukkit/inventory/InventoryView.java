package org.bukkit.inventory;

import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;

/** The two inventories shown to a player, and the slots in them. Raw slots number the slots of both inventories. */
public interface InventoryView {
    int OUTSIDE = -999;

    Inventory getTopInventory();

    Inventory getBottomInventory();

    HumanEntity getPlayer();

    InventoryType getType();

    void setItem(int slot, ItemStack item);

    ItemStack getItem(int slot);

    void setCursor(ItemStack item);

    ItemStack getCursor();

    Inventory getInventory(int rawSlot);

    int convertSlot(int rawSlot);

    InventoryType.SlotType getSlotType(int slot);

    void close();

    int countSlots();

    String getTitle();
}
