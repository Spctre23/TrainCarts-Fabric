package com.bergerkiller.bukkit.common.conversion.blockstate;

import com.bergerkiller.bukkit.common.utils.CommonUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.block.CraftBlockStates;

/**
 * Replaces the class of BKCommonLib, which creates states using a fake world because CraftBukkit can only
 * create them for blocks in a world.
 */
public class BlockStateConversion_1_13 extends BlockStateConversion {

    @Override
    public Object blockStateToTileEntity(BlockState state) {
        return state instanceof CraftBlockEntityState<?> blockEntityState ? blockEntityState.getBlockEntity()
                : getTileEntityFromWorld(state.getBlock());
    }

    @Override
    public BlockState blockToBlockState(Block block) {
        if (!CommonUtil.isMainThread()) {
            throw new IllegalStateException("Asynchronous access is not permitted");
        }
        return block.getState();
    }

    @Override
    public BlockState tileEntityToBlockState(Chunk chunk, Object nmsTileEntity) {
        if (nmsTileEntity == null) {
            throw new IllegalArgumentException("Tile Entity is null");
        }
        BlockEntity blockEntity = (BlockEntity) nmsTileEntity;
        CraftBlockState state = (CraftBlockState) CraftBlockStates.create(
                CraftBlock.at(blockEntity.getLevel(), blockEntity.getBlockPos()), blockEntity);
        state.setData(blockEntity.getBlockState());
        return state;
    }

    @Override
    public Object getTileEntityFromWorld(Block block) {
        return ((CraftBlock) block).getBlockEntity();
    }
}
