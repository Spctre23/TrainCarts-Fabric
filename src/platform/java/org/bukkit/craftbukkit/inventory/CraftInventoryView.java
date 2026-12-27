package org.bukkit.craftbukkit.inventory;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

/** Menu that a player has opened */
public class CraftInventoryView implements InventoryView {
    private final AbstractContainerMenu container;
    private final Inventory top;
    private final Player player;
    private String title = "";

    /** @param inventory the inventory that was opened, null to look it up from the slots of the menu */
    public CraftInventoryView(AbstractContainerMenu container, Player player, Inventory inventory) {
        this.container = container;
        this.player = player;
        this.top = inventory == null ? findTop(container) : inventory;
    }

    private static Inventory findTop(AbstractContainerMenu menu) {
        if (menu instanceof AnvilMenu anvil) {
            return new CraftInventoryAnvil(anvil);
        }
        Container result = null;
        for (Slot slot : menu.slots) {
            if (slot.container instanceof net.minecraft.world.entity.player.Inventory) {
                continue;
            }
            if (slot.container instanceof net.minecraft.world.inventory.ResultContainer) {
                result = slot.container;
                continue;
            }
            Container craftResult = result == null ? new SimpleContainer(1) : result;
            return switch (slot.container) {
                case CraftingContainer crafting -> new CraftInventoryCrafting(crafting, craftResult);
                case net.minecraft.world.CompoundContainer compound -> new CraftInventoryDoubleChest(compound);
                case net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace -> new CraftInventoryFurnace(furnace);
                case net.minecraft.world.level.block.entity.BrewingStandBlockEntity brewer -> new CraftInventoryBrewer(brewer);
                case net.minecraft.world.inventory.MerchantContainer merchant -> new CraftInventoryMerchant(merchant.merchant, merchant);
                default -> new CraftInventory(slot.container);
            };
        }
        return new CraftInventory(result == null ? new SimpleContainer(0) : result);
    }

    public AbstractContainerMenu getHandle() {
        return container;
    }

    /** Set when the menu is shown to the player */
    public void setTitle(Component title) {
        this.title = CraftChatMessage.fromComponent(title);
    }

    @Override
    public Inventory getTopInventory() {
        return top;
    }

    @Override
    public Inventory getBottomInventory() {
        return getPlayer().getInventory();
    }

    @Override
    public HumanEntity getPlayer() {
        return (HumanEntity) CraftWorld.toBukkit(player);
    }

    @Override
    public InventoryType getType() {
        InventoryType type = top.getType();
        return type == InventoryType.CRAFTING && player.isCreative() ? InventoryType.CREATIVE : type;
    }

    private Slot slot(int index) {
        return index >= 0 && index < container.slots.size() ? container.getSlot(index) : null;
    }

    @Override
    public void setItem(int slot, ItemStack item) {
        Slot menuSlot = slot(slot);
        if (menuSlot != null) {
            menuSlot.set(CraftItemStack.asNMSCopy(item));
        } else if (slot == OUTSIDE && item != null) {
            player.drop(CraftItemStack.asNMSCopy(item), false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
    }

    @Override
    public ItemStack getItem(int slot) {
        Slot menuSlot = slot(slot);
        return menuSlot == null ? null : CraftItemStack.asInventoryItem(menuSlot.getItem());
    }

    @Override
    public void setCursor(ItemStack item) {
        container.setCarried(CraftItemStack.asNMSCopy(item));
    }

    @Override
    public ItemStack getCursor() {
        return CraftItemStack.asCraftMirror(container.getCarried());
    }

    @Override
    public Inventory getInventory(int rawSlot) {
        Slot slot = slot(rawSlot);
        if (slot == null) {
            return null;
        }
        return slot.container instanceof net.minecraft.world.entity.player.Inventory ? getBottomInventory() : top;
    }

    @Override
    public int convertSlot(int rawSlot) {
        Slot slot = slot(rawSlot);
        if (slot == null) {
            return rawSlot;
        }
        if (slot.container instanceof net.minecraft.world.entity.player.Inventory) {
            return slot.getContainerSlot();
        }
        return rawSlot; // Slots of the top inventory always come first
    }

    @Override
    public InventoryType.SlotType getSlotType(int slot) {
        Slot menuSlot = slot(slot);
        if (menuSlot == null) {
            return InventoryType.SlotType.OUTSIDE;
        }
        if (menuSlot.container instanceof net.minecraft.world.entity.player.Inventory) {
            int index = menuSlot.getContainerSlot();
            return index < 9 ? InventoryType.SlotType.QUICKBAR
                    : index >= 36 && index < 40 && container instanceof InventoryMenu ? InventoryType.SlotType.ARMOR : InventoryType.SlotType.CONTAINER;
        }
        if (!menuSlot.mayPlace(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK)) && isResult(menuSlot)) {
            return InventoryType.SlotType.RESULT;
        }
        return switch (getType()) {
            case FURNACE, BLAST_FURNACE, SMOKER -> slot == 1 ? InventoryType.SlotType.FUEL : InventoryType.SlotType.CRAFTING;
            case WORKBENCH, CRAFTING, CREATIVE, ANVIL, MERCHANT, BREWING, SMITHING, GRINDSTONE, LOOM, CARTOGRAPHY, STONECUTTER ->
                InventoryType.SlotType.CRAFTING;
            default -> InventoryType.SlotType.CONTAINER;
        };
    }

    private boolean isResult(Slot slot) {
        return slot.container instanceof net.minecraft.world.inventory.ResultContainer
                || slot instanceof net.minecraft.world.inventory.FurnaceResultSlot
                || slot instanceof net.minecraft.world.inventory.MerchantResultSlot;
    }

    @Override
    public void close() {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.closeContainer();
        }
    }

    @Override
    public int countSlots() {
        return container.slots.size();
    }

    @Override
    public String getTitle() {
        return title;
    }
}
