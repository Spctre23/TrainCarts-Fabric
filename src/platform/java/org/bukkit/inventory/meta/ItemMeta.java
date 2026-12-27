package org.bukkit.inventory.meta;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;

/** Copy of the additional properties of an item */
public interface ItemMeta extends Cloneable, ConfigurationSerializable {
    boolean hasDisplayName();

    String getDisplayName();

    void setDisplayName(String name);

    boolean hasLore();

    List<String> getLore();

    void setLore(List<String> lore);

    boolean hasEnchants();

    boolean hasEnchant(Enchantment ench);

    Map<Enchantment, Integer> getEnchants();

    void addItemFlags(ItemFlag... itemFlags);

    void removeItemFlags(ItemFlag... itemFlags);

    Set<ItemFlag> getItemFlags();

    boolean hasItemFlag(ItemFlag flag);

    boolean hasCustomModelData();

    /** @throws IllegalStateException if there is no (number) custom model data */
    int getCustomModelData();

    void setCustomModelData(Integer data);

    ItemMeta clone();
}
