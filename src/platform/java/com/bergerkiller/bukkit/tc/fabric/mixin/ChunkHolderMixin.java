package com.bergerkiller.bukkit.tc.fabric.mixin;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ChunkHolder.class)
public abstract class ChunkHolderMixin {

    /** The chunk, or null if it is not (fully) loaded. Name is that of CraftBukkit, as used by BKCommonLib. */
    public LevelChunk getFullChunkNow() {
        ChunkHolder self = (ChunkHolder) (Object) this;
        return ChunkLevel.fullStatus(self.getTicketLevel()).isOrAfter(FullChunkStatus.FULL)
                && self.getChunkIfPresentUnchecked(ChunkStatus.FULL) instanceof LevelChunk chunk ? chunk : null;
    }
}
