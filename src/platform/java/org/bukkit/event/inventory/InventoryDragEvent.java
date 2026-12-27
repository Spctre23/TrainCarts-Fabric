package org.bukkit.event.inventory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

public class InventoryDragEvent extends InventoryInteractEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final DragType type;
    private final Map<Integer, ItemStack> addedItems;
    private final Set<Integer> containerSlots;
    private final ItemStack oldCursor;
    private ItemStack newCursor;

    public InventoryDragEvent(InventoryView what, ItemStack newCursor, ItemStack oldCursor, boolean right, Map<Integer, ItemStack> slots) {
        super(what);
        this.type = right ? DragType.SINGLE : DragType.EVEN;
        this.newCursor = newCursor;
        this.oldCursor = oldCursor;
        this.addedItems = Collections.unmodifiableMap(slots);
        this.containerSlots = new LinkedHashSet<>();
        for (Integer slot : slots.keySet()) {
            containerSlots.add(what.convertSlot(slot));
        }
    }

    public Map<Integer, ItemStack> getNewItems() {
        return addedItems;
    }

    public Set<Integer> getRawSlots() {
        return addedItems.keySet();
    }

    public Set<Integer> getInventorySlots() {
        return containerSlots;
    }

    public ItemStack getCursor() {
        return newCursor;
    }

    public void setCursor(ItemStack newCursor) {
        this.newCursor = newCursor;
    }

    public ItemStack getOldCursor() {
        return oldCursor.clone();
    }

    public DragType getType() {
        return type;
    }
}
