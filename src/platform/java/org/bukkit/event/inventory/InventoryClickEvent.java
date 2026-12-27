package org.bukkit.event.inventory;

import org.bukkit.event.HandlerList;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

public class InventoryClickEvent extends InventoryInteractEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final InventoryType.SlotType slotType;
    private final int rawSlot;
    private final int whichSlot;
    private final ClickType click;
    private final InventoryAction action;
    private final int hotbarKey;

    public InventoryClickEvent(InventoryView view, InventoryType.SlotType type, int slot, ClickType click, InventoryAction action, int key) {
        super(view);
        this.slotType = type;
        this.rawSlot = slot;
        this.whichSlot = view.convertSlot(slot);
        this.click = click;
        this.action = action;
        this.hotbarKey = key;
    }

    public InventoryType.SlotType getSlotType() {
        return slotType;
    }

    public ItemStack getCursor() {
        return getView().getCursor();
    }

    public void setCursor(ItemStack stack) {
        getView().setCursor(stack);
    }

    public ItemStack getCurrentItem() {
        return slotType == InventoryType.SlotType.OUTSIDE ? null : getView().getItem(rawSlot);
    }

    public void setCurrentItem(ItemStack stack) {
        if (slotType != InventoryType.SlotType.OUTSIDE) {
            getView().setItem(rawSlot, stack);
        }
    }

    public Inventory getClickedInventory() {
        return getView().getInventory(rawSlot);
    }

    public int getSlot() {
        return whichSlot;
    }

    public int getRawSlot() {
        return rawSlot;
    }

    public int getHotbarButton() {
        return hotbarKey;
    }

    public InventoryAction getAction() {
        return action;
    }

    public ClickType getClick() {
        return click;
    }

    public boolean isRightClick() {
        return click.isRightClick();
    }

    public boolean isShiftClick() {
        return click.isShiftClick();
    }
}
