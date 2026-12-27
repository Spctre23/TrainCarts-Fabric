package org.bukkit.inventory;

import org.bukkit.entity.Entity;

public interface EntityEquipment {
    void setItem(EquipmentSlot slot, ItemStack item);

    ItemStack getItem(EquipmentSlot slot);

    ItemStack getItemInMainHand();

    void setItemInMainHand(ItemStack item);

    ItemStack getItemInOffHand();

    void setItemInOffHand(ItemStack item);

    ItemStack getHelmet();

    ItemStack getChestplate();

    ItemStack getLeggings();

    ItemStack getBoots();

    Entity getHolder();
}
