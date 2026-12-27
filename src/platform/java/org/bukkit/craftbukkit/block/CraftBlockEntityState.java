package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.craftbukkit.CraftRegistry;

/** State of a block with a block entity. Changes made to it become active when calling update() */
public class CraftBlockEntityState<T extends BlockEntity> extends CraftBlockState implements TileState {
    // Names of these members are used by BKCommonLib
    private final T blockEntity;
    private final T snapshot;

    public CraftBlockEntityState(Block block, T blockEntity) {
        super(block);
        this.blockEntity = blockEntity;
        this.snapshot = createSnapshot(blockEntity);
        this.load(snapshot);
    }

    /** Copies the state. Only done by types which can modify it, others show the live block entity. */
    protected T createSnapshot(T blockEntity) {
        return blockEntity;
    }

    protected T getSnapshot() {
        return snapshot;
    }

    /** Block entity this state was created of */
    public T getBlockEntity() {
        return blockEntity;
    }

    protected void load(T blockEntity) {
    }

    protected void applyTo(T blockEntity) {
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean update(boolean force, boolean applyPhysics) {
        boolean result = super.update(force, applyPhysics);
        if (result) {
            BlockEntity current = ((CraftBlock) getBlock()).getBlockEntity();
            if (current != null && current.getClass() == blockEntity.getClass()) {
                applyTo((T) current);
                current.setChanged();
            }
        }
        return result;
    }
}
