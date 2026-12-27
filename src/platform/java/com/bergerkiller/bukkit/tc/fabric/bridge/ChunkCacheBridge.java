package com.bergerkiller.bukkit.tc.fabric.bridge;

import net.minecraft.world.level.chunk.LevelChunk;

/** Added to ServerChunkCache */
public interface ChunkCacheBridge {
    /**
     * Runs an action during which the chunk can be looked up. Minecraft announces that a chunk is loaded before that
     * is the case, so getting the chunk or a block in it would wait forever. When a chunk is unloading, it would be
     * loaded again.
     */
    void traincarts$runWithChunk(LevelChunk chunk, Runnable action);
}
