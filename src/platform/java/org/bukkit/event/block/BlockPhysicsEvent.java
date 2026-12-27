package org.bukkit.event.block;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

/** Fired when a block is notified of a change of a neighbouring block */
public class BlockPhysicsEvent extends BlockEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final BlockData changed;
    private final Block sourceBlock;
    private boolean cancelled = false;

    public BlockPhysicsEvent(Block block, BlockData changed) {
        this(block, changed, block);
    }

    public BlockPhysicsEvent(Block block, BlockData changed, Block sourceBlock) {
        super(block);
        this.changed = changed;
        this.sourceBlock = sourceBlock;
    }

    public Block getSourceBlock() {
        return sourceBlock;
    }

    /** Data of the block that is notified */
    public BlockData getChangedBlockData() {
        return changed;
    }

    public Material getChangedType() {
        return changed.getMaterial();
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
