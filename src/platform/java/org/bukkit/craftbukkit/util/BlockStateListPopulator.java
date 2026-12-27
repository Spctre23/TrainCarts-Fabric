package org.bukkit.craftbukkit.util;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Collects the block changes that are about to be made in a level */
public class BlockStateListPopulator {
    private final ServerLevel world;
    private final Map<BlockPos, BlockState> changes = new LinkedHashMap<>();

    public BlockStateListPopulator(ServerLevel world) {
        this.world = world;
    }

    public ServerLevel getWorld() {
        return world;
    }

    public boolean setBlock(BlockPos pos, BlockState state, int flags) {
        changes.put(pos.immutable(), state);
        return true;
    }

    public Map<BlockPos, BlockState> getChanges() {
        return changes;
    }
}
