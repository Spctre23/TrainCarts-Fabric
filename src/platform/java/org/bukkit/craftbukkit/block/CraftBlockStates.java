package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

/** Picks the type of BlockState that fits the block entity of a block */
public final class CraftBlockStates {

    private CraftBlockStates() {
    }

    public static BlockState create(CraftBlock block) {
        return create(block, block.getBlockEntity());
    }

    /** @param blockEntity can be one that isn't part of the world yet */
    public static BlockState create(CraftBlock block, BlockEntity blockEntity) {
        return switch (blockEntity) {
            case null -> new CraftBlockState(block);
            case SignBlockEntity sign -> new CraftSign<>(block, sign);
            case AbstractFurnaceBlockEntity furnace -> new CraftFurnace<>(block, furnace);
            case ChestBlockEntity chest -> new CraftChest(block, chest);
            case DropperBlockEntity dropper -> new CraftDropper(block, dropper);
            case DispenserBlockEntity dispenser -> new CraftDispenser(block, dispenser);
            case BaseContainerBlockEntity container -> new CraftContainer<>(block, container);
            default -> new CraftBlockEntityState<>(block, blockEntity);
        };
    }
}
