package org.bukkit.inventory;

import java.util.Map;

import org.bukkit.Material;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.meta.ItemMeta;

/** A stack of items. All information is stored in a Minecraft item stack by {@link CraftItemStack}. */
public class ItemStack implements Cloneable, ConfigurationSerializable {
    /** Stores the item information. Is null when this is a CraftItemStack itself. */
    private CraftItemStack delegate;

    /** Used by CraftItemStack, which overrides all methods */
    protected ItemStack() {
    }

    public ItemStack(Material type) {
        this(type, 1);
    }

    public ItemStack(Material type, int amount) {
        this(type, amount, (short) 0);
    }

    public ItemStack(Material type, int amount, short damage) {
        this.delegate = CraftItemStack.create(type, amount, damage);
    }

    public ItemStack(ItemStack stack) {
        this.delegate = CraftItemStack.asCraftCopy(stack);
    }

    /** CraftItemStack that stores the information of this item */
    public CraftItemStack getCraftItemStack() {
        return delegate;
    }

    public Material getType() {
        return delegate.getType();
    }

    public void setType(Material type) {
        delegate.setType(type);
    }

    public int getAmount() {
        return delegate.getAmount();
    }

    public void setAmount(int amount) {
        delegate.setAmount(amount);
    }

    public void setDurability(short durability) {
        delegate.setDurability(durability);
    }

    public short getDurability() {
        return delegate.getDurability();
    }

    public int getMaxStackSize() {
        return delegate.getMaxStackSize();
    }

    /** Whether the type and components are equal, ignoring the amount */
    public boolean isSimilar(ItemStack stack) {
        return delegate.isSimilar(stack);
    }

    public Map<Enchantment, Integer> getEnchantments() {
        return delegate.getEnchantments();
    }

    public void addEnchantment(Enchantment ench, int level) {
        delegate.addEnchantment(ench, level);
    }

    public void addUnsafeEnchantment(Enchantment ench, int level) {
        delegate.addUnsafeEnchantment(ench, level);
    }

    public ItemMeta getItemMeta() {
        return delegate.getItemMeta();
    }

    public boolean hasItemMeta() {
        return delegate.hasItemMeta();
    }

    public boolean setItemMeta(ItemMeta itemMeta) {
        return delegate.setItemMeta(itemMeta);
    }

    @Override
    public ItemStack clone() {
        try {
            ItemStack clone = (ItemStack) super.clone();
            if (delegate != null) {
                clone.delegate = (CraftItemStack) delegate.clone();
            }
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ItemStack stack && getAmount() == stack.getAmount() && isSimilar(stack);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return "ItemStack{" + getType() + " x " + getAmount() + (hasItemMeta() ? ", " + getItemMeta() : "") + "}";
    }

    @Override
    public Map<String, Object> serialize() {
        return delegate.serialize();
    }

    public static ItemStack deserialize(Map<String, Object> args) {
        return CraftItemStack.deserialize(args);
    }
}
