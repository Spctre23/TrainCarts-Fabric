package org.bukkit.craftbukkit;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.entity.Entity;

/** Refers to a chunk by its coordinates */
public class CraftChunk implements Chunk {
    private final ServerLevel level;
    private final int x;
    private final int z;

    public CraftChunk(LevelChunk chunk) {
        this((ServerLevel) chunk.getLevel(), chunk.getPos().x(), chunk.getPos().z());
    }

    public CraftChunk(ServerLevel level, int x, int z) {
        this.level = level;
        this.x = x;
        this.z = z;
    }

    /** Gets the chunk, loads it if needed */
    public ChunkAccess getHandle(ChunkStatus status) {
        LevelChunk loaded = level.getChunkSource().getChunkNow(x, z);
        return loaded != null ? loaded : level.getChunk(x, z, status);
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getZ() {
        return z;
    }

    @Override
    public World getWorld() {
        return CraftWorld.of(level);
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        return new CraftBlock(level, new BlockPos((this.x << 4) | (x & 0xF), y, (this.z << 4) | (z & 0xF)));
    }

    @Override
    public Entity[] getEntities() {
        List<Entity> entities = new ArrayList<>();
        level.entityManager.sectionStorage.getExistingSectionsInChunk(ChunkPos.pack(x, z))
                .flatMap(section -> section.getEntities()).forEach(entity -> entities.add(CraftWorld.toBukkit(entity)));
        return entities.toArray(new Entity[0]);
    }

    @Override
    public boolean isLoaded() {
        return getWorld().isChunkLoaded(x, z);
    }

    @Override
    public boolean isEntitiesLoaded() {
        return level.areEntitiesLoaded(ChunkPos.pack(x, z));
    }

    @Override
    public boolean load() {
        return level.getChunk(x, z) != null;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftChunk other && other.level == level && other.x == x && other.z == z;
    }

    @Override
    public int hashCode() {
        return level.hashCode() * 31 + Long.hashCode(ChunkPos.pack(x, z));
    }

    @Override
    public String toString() {
        return "CraftChunk{x=" + x + ", z=" + z + "}";
    }
}
