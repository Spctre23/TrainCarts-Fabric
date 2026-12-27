package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.ChunkCacheBridge;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerChunkCache.class)
public abstract class ServerChunkCacheMixin implements ChunkCacheBridge {
    @Shadow
    @Final
    private Thread mainThread;

    /** Chunks for which a load or unload event is being called. Only used on the main thread. */
    @Unique
    private final Long2ObjectMap<LevelChunk> traincarts$eventChunks = new Long2ObjectOpenHashMap<>();

    @Override
    public void traincarts$runWithChunk(LevelChunk chunk, Runnable action) {
        long pos = chunk.getPos().pack();
        LevelChunk previous = traincarts$eventChunks.put(pos, chunk);
        try {
            action.run();
        } finally {
            if (previous == null) {
                traincarts$eventChunks.remove(pos);
            } else {
                traincarts$eventChunks.put(pos, previous);
            }
        }
    }

    @Unique
    private LevelChunk traincarts$getEventChunk(int x, int z) {
        return Thread.currentThread() != mainThread || traincarts$eventChunks.isEmpty() ? null
                : traincarts$eventChunks.get(ChunkPos.pack(x, z));
    }

    @Inject(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;", at = @At("HEAD"), cancellable = true)
    private void traincarts$getChunk(int x, int z, ChunkStatus status, boolean load, CallbackInfoReturnable<ChunkAccess> cir) {
        LevelChunk chunk = traincarts$getEventChunk(x, z);
        if (chunk != null) {
            cir.setReturnValue(chunk);
        }
    }

    @Inject(method = "getChunkNow", at = @At("HEAD"), cancellable = true)
    private void traincarts$getChunkNow(int x, int z, CallbackInfoReturnable<LevelChunk> cir) {
        LevelChunk chunk = traincarts$getEventChunk(x, z);
        if (chunk != null) {
            cir.setReturnValue(chunk);
        }
    }
}
