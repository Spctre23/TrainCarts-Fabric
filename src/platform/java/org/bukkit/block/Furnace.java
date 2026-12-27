package org.bukkit.block;

import org.bukkit.inventory.FurnaceInventory;

public interface Furnace extends Container {
    short getBurnTime();

    short getCookTime();

    @Override
    FurnaceInventory getInventory();
}
