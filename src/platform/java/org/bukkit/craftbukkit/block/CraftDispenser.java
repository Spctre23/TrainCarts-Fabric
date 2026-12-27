package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.bukkit.block.Block;
import org.bukkit.block.Dispenser;

public class CraftDispenser extends CraftContainer<DispenserBlockEntity> implements Dispenser {

    public CraftDispenser(Block block, DispenserBlockEntity blockEntity) {
        super(block, blockEntity);
    }
}
