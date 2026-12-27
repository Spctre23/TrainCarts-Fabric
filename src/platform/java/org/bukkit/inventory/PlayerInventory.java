package org.bukkit.inventory;

import org.bukkit.entity.HumanEntity;

public interface PlayerInventory extends Inventory {
    ItemStack getHelmet();

    ItemStack getChestplate();

    ItemStack getLeggings();

    ItemStack getBoots();

    void setItem(EquipmentSlot slot, ItemStack item);

    ItemStack getItem(EquipmentSlot slot);

    ItemStack getItemInMainHand();

    void setItemInMainHand(ItemStack item);

    ItemStack getItemInOffHand();

    void setItemInOffHand(ItemStack item);

    int getHeldItemSlot();

    @Override
    HumanEntity getHolder();
}
