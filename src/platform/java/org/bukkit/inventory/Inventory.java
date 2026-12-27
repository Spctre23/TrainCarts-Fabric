package org.bukkit.inventory;

import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;

public interface Inventory extends Iterable<ItemStack> {
    int getSize();

    int getMaxStackSize();

    void setMaxStackSize(int size);

    ItemStack getItem(int index);

    void setItem(int index, ItemStack item);

    HashMap<Integer, ItemStack> addItem(ItemStack... items);

    HashMap<Integer, ItemStack> removeItem(ItemStack... items);

    ItemStack[] getContents();

    void setContents(ItemStack[] items);

    ItemStack[] getStorageContents();

    void setStorageContents(ItemStack[] items);

    boolean contains(Material material);

    boolean contains(ItemStack item);

    boolean contains(Material material, int amount);

    boolean contains(ItemStack item, int amount);

    boolean containsAtLeast(ItemStack item, int amount);

    HashMap<Integer, ? extends ItemStack> all(Material material);

    HashMap<Integer, ? extends ItemStack> all(ItemStack item);

    int first(Material material);

    int first(ItemStack item);

    int firstEmpty();

    boolean isEmpty();

    void remove(Material material);

    void remove(ItemStack item);

    void clear(int index);

    void clear();

    List<HumanEntity> getViewers();

    InventoryType getType();

    InventoryHolder getHolder();

    @Override
    ListIterator<ItemStack> iterator();

    ListIterator<ItemStack> iterator(int index);

    Location getLocation();
}
