package org.bukkit.event.inventory;

import org.bukkit.event.HandlerList;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

/** Fired when a player in creative mode sets an item in the inventory. The cursor is the item that is set. */
public class InventoryCreativeEvent extends InventoryClickEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private ItemStack item;

    public InventoryCreativeEvent(InventoryView view, InventoryType.SlotType type, int slot, ItemStack newItem) {
        super(view, type, slot, ClickType.CREATIVE, InventoryAction.PLACE_ALL, -1);
        this.item = newItem;
    }

    @Override
    public ItemStack getCursor() {
        return item;
    }

    @Override
    public void setCursor(ItemStack item) {
        this.item = item;
    }
}
