package org.bukkit.craftbukkit.block;

import net.minecraft.world.CompoundContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import org.bukkit.inventory.Inventory;

public class CraftChest extends CraftContainer<ChestBlockEntity> implements Chest {

    public CraftChest(Block block, ChestBlockEntity blockEntity) {
        super(block, blockEntity);
    }

    /** Inventory of this chest, or of both chests when it is a double chest */
    @Override
    public Inventory getInventory() {
        Level level = getBlockEntity().getLevel();
        BlockState state = getBlockEntity().getBlockState();
        if (level != null && state.getBlock() instanceof ChestBlock chest) {
            net.minecraft.world.Container container = ChestBlock.getContainer(chest, state, level, getPosition(), true);
            if (container instanceof CompoundContainer compound) {
                return new CraftInventoryDoubleChest(compound);
            }
        }
        return new CraftInventory(getBlockEntity());
    }
}
