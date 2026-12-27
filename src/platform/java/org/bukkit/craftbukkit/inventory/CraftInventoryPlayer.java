package org.bukkit.craftbukkit.inventory;

import java.util.Arrays;

import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class CraftInventoryPlayer extends CraftInventory implements PlayerInventory {

    public CraftInventoryPlayer(net.minecraft.world.entity.player.Inventory inventory) {
        super(inventory);
    }

    @Override
    public net.minecraft.world.entity.player.Inventory getInventory() {
        return (net.minecraft.world.entity.player.Inventory) inventory;
    }

    @Override
    public ItemStack[] getStorageContents() {
        return Arrays.copyOf(getContents(), getInventory().getNonEquipmentItems().size());
    }

    @Override
    public void setStorageContents(ItemStack[] items) {
        int size = getInventory().getNonEquipmentItems().size();
        if (items.length > size) {
            throw new IllegalArgumentException("Invalid inventory size (" + items.length + "); expected " + size + " or less");
        }
        for (int i = 0; i < size; i++) {
            setItem(i, i < items.length ? items[i] : null);
        }
    }

    @Override
    public ItemStack getHelmet() {
        return getItem(EquipmentSlot.HEAD);
    }

    @Override
    public ItemStack getChestplate() {
        return getItem(EquipmentSlot.CHEST);
    }

    @Override
    public ItemStack getLeggings() {
        return getItem(EquipmentSlot.LEGS);
    }

    @Override
    public ItemStack getBoots() {
        return getItem(EquipmentSlot.FEET);
    }

    @Override
    public void setItem(EquipmentSlot slot, ItemStack item) {
        getInventory().player.setItemSlot(CraftEquipmentSlot.getNMS(slot), CraftItemStack.asNMSCopy(item));
    }

    @Override
    public ItemStack getItem(EquipmentSlot slot) {
        return CraftItemStack.asInventoryItem(getInventory().player.getItemBySlot(CraftEquipmentSlot.getNMS(slot)));
    }

    /** Unlike others, this returns an item of type AIR when the hand is empty */
    @Override
    public ItemStack getItemInMainHand() {
        return CraftItemStack.asCraftMirror(getInventory().getSelectedItem());
    }

    @Override
    public void setItemInMainHand(ItemStack item) {
        setItem(getHeldItemSlot(), item);
    }

    /** Unlike others, this returns an item of type AIR when the hand is empty */
    @Override
    public ItemStack getItemInOffHand() {
        return CraftItemStack.asCraftMirror(getInventory().player.getOffhandItem());
    }

    @Override
    public void setItemInOffHand(ItemStack item) {
        setItem(EquipmentSlot.OFF_HAND, item);
    }

    @Override
    public int getHeldItemSlot() {
        return getInventory().getSelectedSlot();
    }

    @Override
    public HumanEntity getHolder() {
        return (HumanEntity) super.getHolder();
    }
}
