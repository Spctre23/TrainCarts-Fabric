package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.DropperBlockEntity;
import org.bukkit.block.Block;
import org.bukkit.block.Dropper;

public class CraftDropper extends CraftContainer<DropperBlockEntity> implements Dropper {

    public CraftDropper(Block block, DropperBlockEntity blockEntity) {
        super(block, blockEntity);
    }
}
