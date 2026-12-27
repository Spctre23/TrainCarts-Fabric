package org.bukkit.event.block;

import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.HandlerList;

public class BlockCanBuildEvent extends BlockEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final BlockData blockData;
    private boolean buildable;

    public BlockCanBuildEvent(Block block, BlockData type, boolean canBuild) {
        super(block);
        this.blockData = type;
        this.buildable = canBuild;
    }

    public BlockData getBlockData() {
        return blockData;
    }

    public boolean isBuildable() {
        return buildable;
    }

    public void setBuildable(boolean cancel) {
        this.buildable = cancel;
    }
}
