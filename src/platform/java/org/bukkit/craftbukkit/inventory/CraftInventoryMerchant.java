package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.trading.Merchant;
import org.bukkit.inventory.MerchantInventory;

public class CraftInventoryMerchant extends CraftInventory implements MerchantInventory {
    private final Merchant merchant;

    public CraftInventoryMerchant(Merchant merchant, MerchantContainer inventory) {
        super(inventory);
        this.merchant = merchant;
    }

    public Merchant getMerchant() {
        return merchant;
    }
}
