package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
import org.bukkit.inventory.FurnaceInventory;

public class CraftFurnace<T extends AbstractFurnaceBlockEntity> extends CraftContainer<T> implements Furnace {

    public CraftFurnace(Block block, T blockEntity) {
        super(block, blockEntity);
    }

    @Override
    public short getBurnTime() {
        return (short) getBlockEntity().litTimeRemaining;
    }

    @Override
    public short getCookTime() {
        return (short) getBlockEntity().cookingTimer;
    }

    @Override
    public FurnaceInventory getInventory() {
        return new CraftInventoryFurnace(getBlockEntity());
    }
}
