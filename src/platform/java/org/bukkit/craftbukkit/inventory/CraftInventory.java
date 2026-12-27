package org.bukkit.craftbukkit.inventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/** Inventory view of a container */
public class CraftInventory implements Inventory {
    // Name of this field is used by BKCommonLib
    protected final Container inventory;
    private int maxStackSize = -1;

    public CraftInventory(Container inventory) {
        this.inventory = inventory;
    }

    public Container getInventory() {
        return inventory;
    }

    @Override
    public int getSize() {
        return getInventory().getContainerSize();
    }

    @Override
    public int getMaxStackSize() {
        return maxStackSize == -1 ? getInventory().getMaxStackSize() : maxStackSize;
    }

    @Override
    public void setMaxStackSize(int size) {
        this.maxStackSize = size;
    }

    @Override
    public ItemStack getItem(int index) {
        return CraftItemStack.asInventoryItem(getInventory().getItem(index));
    }

    @Override
    public void setItem(int index, ItemStack item) {
        getInventory().setItem(index, CraftItemStack.asNMSCopy(item));
    }

    @Override
    public ItemStack[] getContents() {
        ItemStack[] items = new ItemStack[getSize()];
        for (int i = 0; i < items.length; i++) {
            items[i] = getItem(i);
        }
        return items;
    }

    @Override
    public void setContents(ItemStack[] items) {
        if (getSize() < items.length) {
            throw new IllegalArgumentException("Invalid inventory size (" + items.length + "); expected " + getSize() + " or less");
        }
        for (int i = 0; i < getSize(); i++) {
            setItem(i, i < items.length ? items[i] : null);
        }
    }

    @Override
    public ItemStack[] getStorageContents() {
        return getContents();
    }

    @Override
    public void setStorageContents(ItemStack[] items) {
        setContents(items);
    }

    /** Limit of the amount of an item in a slot */
    private int limit(ItemStack item) {
        return Math.min(getMaxStackSize(), Math.max(1, item.getMaxStackSize()));
    }

    @Override
    public HashMap<Integer, ItemStack> addItem(ItemStack... items) {
        HashMap<Integer, ItemStack> leftover = new HashMap<>();
        for (int i = 0; i < items.length; i++) {
            ItemStack item = items[i];
            int remaining = item.getAmount();
            ItemStack[] storage = getStorageContents();
            for (int slot = 0; slot < storage.length && remaining > 0; slot++) {
                ItemStack current = storage[slot];
                if (current != null && current.getAmount() < limit(current) && current.isSimilar(item)) {
                    int added = Math.min(remaining, limit(current) - current.getAmount());
                    ItemStack updated = current.clone();
                    updated.setAmount(current.getAmount() + added);
                    setItem(slot, updated);
                    remaining -= added;
                }
            }
            for (int slot = 0; slot < storage.length && remaining > 0; slot++) {
                if (storage[slot] == null) {
                    int added = Math.min(remaining, limit(item));
                    ItemStack updated = item.clone();
                    updated.setAmount(added);
                    setItem(slot, updated);
                    remaining -= added;
                }
            }
            if (remaining > 0) {
                ItemStack rest = item.clone();
                rest.setAmount(remaining);
                leftover.put(i, rest);
            }
        }
        return leftover;
    }

    @Override
    public HashMap<Integer, ItemStack> removeItem(ItemStack... items) {
        HashMap<Integer, ItemStack> leftover = new HashMap<>();
        for (int i = 0; i < items.length; i++) {
            ItemStack item = items[i];
            int remaining = item.getAmount();
            ItemStack[] storage = getStorageContents();
            for (int slot = 0; slot < storage.length && remaining > 0; slot++) {
                ItemStack current = storage[slot];
                if (current != null && current.isSimilar(item)) {
                    int removed = Math.min(remaining, current.getAmount());
                    if (removed == current.getAmount()) {
                        clear(slot);
                    } else {
                        ItemStack updated = current.clone();
                        updated.setAmount(current.getAmount() - removed);
                        setItem(slot, updated);
                    }
                    remaining -= removed;
                }
            }
            if (remaining > 0) {
                ItemStack rest = item.clone();
                rest.setAmount(remaining);
                leftover.put(i, rest);
            }
        }
        return leftover;
    }

    private int count(Predicate<ItemStack> filter) {
        return Arrays.stream(getStorageContents()).filter(item -> item != null && filter.test(item)).mapToInt(ItemStack::getAmount).sum();
    }

    private int find(Predicate<ItemStack> filter) {
        ItemStack[] storage = getStorageContents();
        for (int i = 0; i < storage.length; i++) {
            if (filter.test(storage[i])) {
                return i;
            }
        }
        return -1;
    }

    private HashMap<Integer, ItemStack> findAll(Predicate<ItemStack> filter) {
        HashMap<Integer, ItemStack> result = new HashMap<>();
        ItemStack[] storage = getStorageContents();
        for (int i = 0; i < storage.length; i++) {
            if (storage[i] != null && filter.test(storage[i])) {
                result.put(i, storage[i]);
            }
        }
        return result;
    }

    @Override
    public boolean contains(Material material) {
        return first(material) != -1;
    }

    @Override
    public boolean contains(ItemStack item) {
        return first(item) != -1;
    }

    @Override
    public boolean contains(Material material, int amount) {
        return amount <= 0 || count(item -> item.getType() == material) >= amount;
    }

    /** Whether at least this number of slots hold exactly this item */
    @Override
    public boolean contains(ItemStack item, int amount) {
        return amount <= 0 || (item != null && findAll(item::equals).size() >= amount);
    }

    @Override
    public boolean containsAtLeast(ItemStack item, int amount) {
        return amount <= 0 || (item != null && count(item::isSimilar) >= amount);
    }

    @Override
    public HashMap<Integer, ? extends ItemStack> all(Material material) {
        return findAll(item -> item.getType() == material);
    }

    @Override
    public HashMap<Integer, ? extends ItemStack> all(ItemStack item) {
        return item == null ? new HashMap<>() : findAll(item::equals);
    }

    @Override
    public int first(Material material) {
        return find(item -> item != null && item.getType() == material);
    }

    @Override
    public int first(ItemStack item) {
        return item == null ? -1 : find(item::equals);
    }

    @Override
    public int firstEmpty() {
        return find(item -> item == null);
    }

    @Override
    public boolean isEmpty() {
        return getInventory().isEmpty();
    }

    @Override
    public void remove(Material material) {
        all(material).keySet().forEach(this::clear);
    }

    @Override
    public void remove(ItemStack item) {
        all(item).keySet().forEach(this::clear);
    }

    @Override
    public void clear(int index) {
        setItem(index, null);
    }

    @Override
    public void clear() {
        for (int i = 0; i < getSize(); i++) {
            clear(i);
        }
    }

    /** Players that have a menu open which shows this inventory */
    @Override
    public List<HumanEntity> getViewers() {
        List<HumanEntity> viewers = new ArrayList<>();
        for (ServerPlayer player : ((CraftServer) Bukkit.getServer()).getHandle().getPlayers()) {
            if (player.containerMenu == player.inventoryMenu) {
                continue;
            }
            for (Slot slot : player.containerMenu.slots) {
                if (isPartOf(slot.container)) {
                    viewers.add((HumanEntity) CraftWorld.toBukkit(player));
                    break;
                }
            }
        }
        return viewers;
    }

    private boolean isPartOf(Container container) {
        return container == inventory || (inventory instanceof BlockEntity blockEntity
                && container instanceof net.minecraft.world.CompoundContainer compound && compound.contains((Container) blockEntity));
    }

    @Override
    public InventoryType getType() {
        Container container = getInventory();
        return switch (container) {
            case net.minecraft.world.level.block.entity.DropperBlockEntity c -> InventoryType.DROPPER;
            case net.minecraft.world.level.block.entity.DispenserBlockEntity c -> InventoryType.DISPENSER;
            case net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity c -> InventoryType.BLAST_FURNACE;
            case net.minecraft.world.level.block.entity.SmokerBlockEntity c -> InventoryType.SMOKER;
            case net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity c -> InventoryType.FURNACE;
            case net.minecraft.world.level.block.entity.BrewingStandBlockEntity c -> InventoryType.BREWING;
            case net.minecraft.world.level.block.entity.Hopper c -> InventoryType.HOPPER;
            case net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity c -> InventoryType.SHULKER_BOX;
            case net.minecraft.world.level.block.entity.BarrelBlockEntity c -> InventoryType.BARREL;
            case net.minecraft.world.level.block.entity.CrafterBlockEntity c -> InventoryType.CRAFTER;
            case net.minecraft.world.entity.player.Inventory c -> InventoryType.PLAYER;
            case net.minecraft.world.inventory.PlayerEnderChestContainer c -> InventoryType.ENDER_CHEST;
            case net.minecraft.world.inventory.MerchantContainer c -> InventoryType.MERCHANT;
            case net.minecraft.world.inventory.CraftingContainer c -> c.getContainerSize() == 9 ? InventoryType.WORKBENCH : InventoryType.CRAFTING;
            default -> InventoryType.CHEST;
        };
    }

    @Override
    public InventoryHolder getHolder() {
        Container container = getInventory();
        if (container instanceof BlockEntity blockEntity && blockEntity.getLevel() != null) {
            return CraftBlock.at(blockEntity.getLevel(), blockEntity.getBlockPos()).getState() instanceof InventoryHolder holder ? holder : null;
        } else if (container instanceof net.minecraft.world.entity.Entity entity) {
            return CraftWorld.toBukkit(entity) instanceof InventoryHolder holder ? holder : null;
        } else if (container instanceof net.minecraft.world.entity.player.Inventory playerInventory) {
            return (InventoryHolder) CraftWorld.toBukkit(playerInventory.player);
        }
        return null;
    }

    @Override
    public ListIterator<ItemStack> iterator() {
        return iterator(0);
    }

    @Override
    public ListIterator<ItemStack> iterator(int index) {
        return new SlotIterator(index < 0 ? index + getSize() + 1 : index);
    }

    @Override
    public Location getLocation() {
        Container container = getInventory();
        if (container instanceof BlockEntity blockEntity && blockEntity.getLevel() != null) {
            return CraftBlock.at(blockEntity.getLevel(), blockEntity.getBlockPos()).getLocation();
        } else if (container instanceof net.minecraft.world.entity.Entity entity) {
            return CraftWorld.toBukkit(entity).getLocation();
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftInventory other && other.getInventory().equals(getInventory());
    }

    @Override
    public int hashCode() {
        return getInventory().hashCode();
    }

    private final class SlotIterator implements ListIterator<ItemStack> {
        private int next;
        private int last = -1;

        SlotIterator(int index) {
            this.next = index;
        }

        @Override
        public boolean hasNext() {
            return next < getSize();
        }

        @Override
        public ItemStack next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            last = next++;
            return getItem(last);
        }

        @Override
        public boolean hasPrevious() {
            return next > 0;
        }

        @Override
        public ItemStack previous() {
            if (!hasPrevious()) {
                throw new NoSuchElementException();
            }
            last = --next;
            return getItem(last);
        }

        @Override
        public int nextIndex() {
            return next;
        }

        @Override
        public int previousIndex() {
            return next - 1;
        }

        @Override
        public void set(ItemStack item) {
            if (last == -1) {
                throw new IllegalStateException("No current item");
            }
            setItem(last, item);
        }

        @Override
        public void add(ItemStack item) {
            throw new UnsupportedOperationException("Can't change the size of an inventory");
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("Can't change the size of an inventory");
        }
    }
}
