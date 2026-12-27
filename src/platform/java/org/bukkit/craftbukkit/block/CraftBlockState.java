package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.legacy.CraftLegacy;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;

public class CraftBlockState implements org.bukkit.block.BlockState {
    // Names of these members are used by BKCommonLib
    private final CraftWorld world;
    private final BlockPos position;
    private net.minecraft.world.level.block.state.BlockState data;
    protected int capturedFlags;

    public CraftBlockState(Block block) {
        CraftBlock craftBlock = (CraftBlock) block;
        this.world = (CraftWorld) block.getWorld();
        this.position = craftBlock.getPosition();
        this.data = craftBlock.getBlockState();
        this.capturedFlags = net.minecraft.world.level.block.Block.UPDATE_ALL;
    }

    public net.minecraft.world.level.block.state.BlockState getHandle() {
        return data;
    }

    public BlockPos getPosition() {
        return position;
    }

    public void setData(net.minecraft.world.level.block.state.BlockState data) {
        this.data = data;
    }

    public void setFlags(int flags) {
        this.capturedFlags = flags;
    }

    @Override
    public Block getBlock() {
        return CraftBlock.at(world.getHandle(), position);
    }

    @Override
    public MaterialData getData() {
        return CraftLegacy.toMaterialData(data);
    }

    @Override
    public BlockData getBlockData() {
        return CraftBlockData.fromData(data);
    }

    @Override
    public Material getType() {
        return CraftMagicNumbers.getMaterial(data.getBlock());
    }

    @Override
    public byte getLightLevel() {
        return getBlock().getLightLevel();
    }

    @Override
    public World getWorld() {
        return world;
    }

    @Override
    public int getX() {
        return position.getX();
    }

    @Override
    public int getY() {
        return position.getY();
    }

    @Override
    public int getZ() {
        return position.getZ();
    }

    @Override
    public Location getLocation() {
        return new Location(world, getX(), getY(), getZ());
    }

    @Override
    public Location getLocation(Location loc) {
        if (loc != null) {
            loc.setWorld(world);
            loc.setX(getX());
            loc.setY(getY());
            loc.setZ(getZ());
            loc.setYaw(0.0f);
            loc.setPitch(0.0f);
        }
        return loc;
    }

    @Override
    public Chunk getChunk() {
        return world.getChunkAt(getX() >> 4, getZ() >> 4);
    }

    @Override
    public void setData(MaterialData data) {
        this.data = CraftLegacy.fromLegacyData(data.getItemType(), data.getData());
    }

    @Override
    public void setBlockData(BlockData data) {
        this.data = ((CraftBlockData) data).getState();
    }

    @Override
    public void setType(Material type) {
        if (type != getType()) {
            net.minecraft.world.level.block.Block block = CraftMagicNumbers.getBlock(type);
            if (block == null) {
                throw new IllegalArgumentException(type + " is not a block");
            }
            this.data = block.defaultBlockState();
        }
    }

    @Override
    public boolean update() {
        return update(false);
    }

    @Override
    public boolean update(boolean force) {
        return update(force, true);
    }

    @Override
    public boolean update(boolean force, boolean applyPhysics) {
        CraftBlock block = (CraftBlock) getBlock();
        net.minecraft.world.level.block.state.BlockState current = block.getBlockState();
        if (!force && current.getBlock() != data.getBlock()) {
            return false;
        }
        block.setState(data, applyPhysics);
        world.getHandle().sendBlockUpdated(position, current, data, net.minecraft.world.level.block.Block.UPDATE_ALL);
        return true;
    }

    @Override
    public byte getRawData() {
        return CraftLegacy.toLegacyData(data);
    }

    @Override
    public void setRawData(byte data) {
        this.data = CraftLegacy.fromLegacyData(getType(), data);
    }

    @Override
    public boolean isPlaced() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        return o != null && o.getClass() == getClass() && ((CraftBlockState) o).world == world
                && ((CraftBlockState) o).position.equals(position) && ((CraftBlockState) o).data == data;
    }

    @Override
    public int hashCode() {
        return position.hashCode() * 31 + data.hashCode();
    }
}
